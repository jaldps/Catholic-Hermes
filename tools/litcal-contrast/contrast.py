#!/usr/bin/env python3
"""C04 (docs/projects/vida-catolica): manual, development-only contrast of Catholic1's calendar with LitCal.

Never part of the APK and never run by Gradle or CI. Standard library only. Run it by hand, with an explicit
civil year, before each new liturgical year and whenever tools/import-general-roman.py changes:

    python3 -I tools/litcal-contrast/contrast.py --anio 2027 --kotlin-lib /opt/gradle/lib \\
        --salida /tmp/c04-2027.md --tsv /tmp/c04-2027.tsv

It asks LitCal for the *general* Roman calendar only (no national or diocesan parameter), in its default
language, with year_type=CIVIL. Only identifiers, grades and civil dates are read from the answer: names,
readings, colours as text and images are never copied (05-verificacion.md, «Datos, fidelidad y derechos»).

Status of the contrast:
  * «sin verificar»: HTTP other than 200, a body that is not JSON or is truncated, a metadata.version that is not
    in KNOWN_VERSIONS, settings that are not the requested civil year, a national or diocesan calendar, transfer
    options that differ from the app's rules, missing fields, or a civil date with no event. No table is produced.
  * «verificable»: the comparison runs and every difference is listed, grouped by date, never discarded.

Each row is classified as one of:
  * diferencia de configuración: both systems model the day differently by design (rank label of a privileged
    day, Sunday, All Souls, a transfer option) or a setting differs.
  * falta de correspondencia: a key of one system has no reviewed counterpart in mapa.tsv.
  * defecto real: a mapped celebration with another date or rank. When an authority is known (AUTHORITIES), the
    side that departs from it is named; otherwise the authority is «pendiente» and a human decides.
(The fourth class, fallo de consulta, is the «sin verificar» status of the whole run.)

Exit codes: 0 verificable without differences, 1 verificable with differences, 2 sin verificar, 3 usage error.
"""
from __future__ import annotations

import argparse
import datetime as dt
import json
import os
import subprocess
import sys
import tempfile
import urllib.error
import urllib.request
from dataclasses import dataclass, field

API = "https://litcal.johnromanodorazio.com/api/v5/calendar/{year}"
USER_AGENT = "liturgical-qa-dev-tool/1.0"
# Versions whose shape was checked by hand (evidencia.md, 20-XII-2026: 5.7). Extend only after reviewing a new one.
KNOWN_VERSIONS = {"5.7"}
HERE = os.path.dirname(os.path.abspath(__file__))
REPO = os.path.dirname(os.path.dirname(HERE))

# LitCal grades (0 weekday ... 7 higher solemnity) and Catholic1 ranks, normalised to one scale.
LITCAL_CLASS = {0: "feria", 1: "opcional", 2: "opcional", 3: "memoria", 4: "fiesta", 5: "fiesta", 6: "solemnidad", 7: "solemnidad"}
APP_CLASS = {"SOLEMNITY": "solemnidad", "FEAST": "fiesta", "COMMEMORATION": "conmemoración", "MEMORIAL": "memoria",
             "OPTIONAL_MEMORIAL": "feria+opciones", "SUNDAY": "domingo", "FERIAL": "feria"}

# Catholic1 ids whose rank label differs from LitCal's grade by design: a difference here is reported as a
# configuration (model) difference, never hidden.
MODEL_RANK = {
    "ash_wednesday": "día privilegiado (NUALC 16, tabla de precedencia I.2) con rango de feria",
    "all_souls": "Conmemoración de los fieles difuntos, clase propia ordenada con las solemnidades",
    "divine_mercy": "II domingo de Pascua con rango de domingo",
    "holy_thursday_evening": "Triduo pascual (NUALC 18–19)",
    "good_friday": "Triduo pascual (NUALC 18–19)",
    "holy_saturday_no_daytime_mass": "Triduo pascual (NUALC 18–19)",
    "palm_sunday": "Domingo de Ramos",
}
MODEL_RANK_PREFIXES = {
    "easter_octave_day": "octava de Pascua (NUALC 24)",
    "holy_week_": "feria de Semana Santa (tabla de precedencia I.2)",
}
# Celebrations that move with the transfer options (CalendarRules ↔ LitCal settings).
TRANSFER_IDS = {"epiphany", "baptism_of_the_lord", "ascension", "corpus_christi"}

# Known authorities: Catholic1 id -> (expected class, authority). From the C01 inventory and evidencia.md.
AUTHORITIES = {
    "mary_magdalene": ("fiesta", "Decreto de la Congregación para el Culto Divino, 3-VI-2016"),
    "mary_mother_of_church": ("memoria", "Decreto de 11-II-2018"),
    "martha_of_bethany_mary_of_bethany_and_lazarus_of_bethany": ("memoria", "Decreto de 26-I-2021"),
    "paul_vi_pope": ("opcional", "Decreto de 25-I-2019"),
    "our_lady_of_loreto": ("opcional", "Decreto de 7-X-2019"),
    "faustina_kowalska_virgin": ("opcional", "Decreto de 18-V-2020"),
    "gregory_of_narek_abbot": ("opcional", "Decreto de 25-I-2021"),
    "john_of_avila_priest": ("opcional", "Decreto de 25-I-2021"),
    "hildegard_of_bingen_abbess": ("opcional", "Decreto de 25-I-2021"),
    "teresa_of_calcutta_virgin": ("opcional", "Decreto de 24-XII-2024, Prot. N. 703/24"),
    "john_henry_newman_priest": ("opcional", "Decreto de 9-XI-2025"),
}
MARY_MAGDALENE_APP = "mary_magdalene"


class Unverified(Exception):
    """The contrast cannot be trusted: the run is «sin verificar»."""


@dataclass
class AppDay:
    date: str
    celebration: str
    source: str
    sanctoral: str
    rank: str
    options: list[str]
    transferred_from: str
    lectionary: str
    sunday: bool

    @property
    def ids(self) -> set[str]:
        return {i for i in [self.celebration, self.sanctoral, *self.options] if i}


@dataclass
class LitDay:
    date: str
    events: list[dict] = field(default_factory=list)
    vigils: list[dict] = field(default_factory=list)

    @property
    def principal(self) -> dict:
        return max(self.events, key=lambda e: e["grade"])

    @property
    def options(self) -> list[dict]:
        return [e for e in self.events if e["grade"] in (1, 2)] if self.principal["grade"] <= 2 else []


@dataclass
class Row:
    date: str
    litcal: str
    app: str
    kind: str
    criterion: str
    authority: str = "pendiente"
    decision: str = "pendiente"


# ---------------------------------------------------------------- LitCal

def litcal_url(year: int, epiphany_sunday: bool, ascension_sunday: bool, corpus_sunday: bool) -> str:
    params = ["year_type=CIVIL"]
    # The defaults (6-I, Thursday, Thursday) are those observed in evidencia.md; only non-defaults are sent.
    if epiphany_sunday:
        params.append("epiphany=SUNDAY_JAN2_JAN8")
    if ascension_sunday:
        params.append("ascension=SUNDAY")
    if corpus_sunday:
        params.append("corpus_christi=SUNDAY")
    return API.format(year=year) + "?" + "&".join(params)


def fetch(url: str, timeout: int = 60) -> tuple[int, str, bytes]:
    req = urllib.request.Request(url, headers={"User-Agent": USER_AGENT, "Accept": "application/json"})
    try:
        with urllib.request.urlopen(req, timeout=timeout) as r:
            return r.status, r.headers.get("Content-Type", ""), r.read()
    except urllib.error.HTTPError as e:
        return e.code, e.headers.get("Content-Type", "") if e.headers else "", b""
    except (urllib.error.URLError, TimeoutError, OSError) as e:
        reason = getattr(e, "reason", "") or e
        raise Unverified(f"fallo de consulta: {type(e).__name__} ({str(reason)[:120]})") from e


def parse_litcal(status: int, content_type: str, body: bytes, year: int, rules: tuple[bool, bool, bool],
                 known_versions: set[str]) -> tuple[dict[str, LitDay], dict]:
    if status != 200:
        raise Unverified(f"fallo de consulta: HTTP {status}")
    if "json" not in content_type.lower():
        raise Unverified(f"fallo de consulta: tipo de contenido {content_type or 'ausente'}")
    try:
        data = json.loads(body.decode("utf-8"))
    except (UnicodeDecodeError, json.JSONDecodeError) as e:
        raise Unverified(f"fallo de consulta: JSON inválido o truncado ({e.__class__.__name__})") from e
    if not isinstance(data, dict) or not isinstance(data.get("litcal"), list):
        raise Unverified("fallo de consulta: falta la lista «litcal»")
    meta, settings = data.get("metadata") or {}, data.get("settings") or {}
    version = str(meta.get("version", ""))
    if version not in known_versions:
        raise Unverified(f"versión desconocida: «{version or 'ausente'}»")
    if str(settings.get("year_type", "")).upper() != "CIVIL":
        raise Unverified(f"año litúrgico incorrecto: year_type={settings.get('year_type')!r}, se pidió CIVIL")
    if str(settings.get("year", "")) != str(year):
        raise Unverified(f"año litúrgico incorrecto: year={settings.get('year')!r}, se pidió {year}")
    for k in ("national_calendar", "diocesan_calendar"):
        if settings.get(k):
            raise Unverified(f"diferencia de configuración: {k}={settings.get(k)!r}, se pidió el calendario general")
    want = {"epiphany": "SUNDAY_JAN2_JAN8" if rules[0] else "JAN6",
            "ascension": "SUNDAY" if rules[1] else "THURSDAY",
            "corpus_christi": "SUNDAY" if rules[2] else "THURSDAY"}
    for k, v in want.items():
        if str(settings.get(k, "")).upper() != v:
            raise Unverified(f"diferencia de configuración: {k}={settings.get(k)!r}, la app usa {v}")
    days: dict[str, LitDay] = {}
    for e in data["litcal"]:
        try:
            key, grade = str(e["event_key"]), int(e["grade"])
            date = dt.date(int(e["year"]), int(e["month"]), int(e["day"])).isoformat()  # civil date, no UTC shift
            vigil = bool(e.get("is_vigil_mass", False))
        except (KeyError, TypeError, ValueError) as err:
            raise Unverified(f"fallo de consulta: evento incompleto ({err.__class__.__name__})") from err
        if grade not in LITCAL_CLASS:
            raise Unverified(f"fallo de consulta: grado desconocido {grade} en {key}")
        if not date.startswith(f"{year}-"):
            if vigil:
                continue  # e.g. the vigil of 1-I on 31-XII of the year before
            raise Unverified(f"año litúrgico incorrecto: evento {key} el {date}")
        day = days.setdefault(date, LitDay(date))
        (day.vigils if vigil else day.events).append({"key": key, "grade": grade})
    missing = [d.isoformat() for d in civil_days(year) if d.isoformat() not in days or not days[d.isoformat()].events]
    if missing:
        raise Unverified(f"fallo de consulta: respuesta incompleta, {len(missing)} fechas sin evento (p. ej. {missing[0]})")
    return days, {"version": version, "settings": {k: settings.get(k) for k in ("year", "year_type", "epiphany", "ascension", "corpus_christi", "locale")}}


def civil_days(year: int):
    d = dt.date(year, 1, 1)
    while d.year == year:
        yield d
        d += dt.timedelta(days=1)


# ---------------------------------------------------------------- Catholic1

def read_app_tsv(path: str, year: int, rules: tuple[bool, bool, bool]) -> dict[str, AppDay]:
    with open(path, encoding="utf-8") as f:
        lines = [l.rstrip("\n") for l in f if l.strip()]
    head = lines[0].split("\t")
    if head[:3] != ["#catholic1-dump", "v1", str(year)] or tuple(h == "true" for h in head[3:6]) != rules:
        raise SystemExit(f"{path}: the dump is not for year {year} with rules {rules}: {head}")
    out = {}
    for l in lines[1:]:
        c = l.split("\t")
        out[c[0]] = AppDay(c[0], c[1], c[2], c[3], c[4], [o for o in c[5].split("|") if o], c[6], c[7], c[8] == "1")
    if len(out) != sum(1 for _ in civil_days(year)):
        raise SystemExit(f"{path}: {len(out)} days, expected the whole civil year")
    return out


def dump_app(kotlin_lib: str, year: int, rules: tuple[bool, bool, bool]) -> str:
    """Compiles the engine with tools/litcal-contrast/AppCalendarDump.kt (no Gradle, no Android) and dumps the year."""
    k = os.path.join(REPO, "app/src/main/java/com/example")
    stdlib = next((os.path.join(kotlin_lib, n) for n in sorted(os.listdir(kotlin_lib)) if n.startswith("kotlin-stdlib-") and n.endswith(".jar") and n.count("-") == 2), None)
    if not stdlib:
        raise SystemExit(f"no kotlin-stdlib-<version>.jar in {kotlin_lib}")
    tmp = tempfile.mkdtemp(prefix="c04-")
    jar = os.path.join(tmp, "dump.jar")
    subprocess.run(["java", "-cp", os.path.join(kotlin_lib, "*"), "org.jetbrains.kotlin.cli.jvm.K2JVMCompiler",
                    "-no-stdlib", "-no-reflect", "-nowarn", "-cp", stdlib,
                    f"{k}/data/models/Language.kt", f"{k}/data/liturgy/LiturgicalCalendar.kt",
                    f"{k}/data/liturgy/GeneralRomanSanctoral.kt", os.path.join(HERE, "AppCalendarDump.kt"), "-d", jar],
                   check=True)
    out = os.path.join(tmp, f"catholic1-{year}.tsv")
    with open(out, "w", encoding="utf-8") as f:
        subprocess.run(["java", "-cp", f"{jar}{os.pathsep}{stdlib}", "AppCalendarDumpKt", str(year),
                        *("true" if r else "false" for r in rules)], check=True, stdout=f)
    return out


# ---------------------------------------------------------------- mapping

def read_map(path: str) -> dict[str, str]:
    m: dict[str, str] = {}
    with open(path, encoding="utf-8") as f:
        for l in f:
            if not l.strip() or l.startswith("#"):
                continue
            c = l.rstrip("\n").split("\t")
            if c[0] == "litcal_key":
                continue
            if c[0] in m:
                raise SystemExit(f"{path}: {c[0]} mapped twice")
            m[c[0]] = c[1]
    return m


def model_note(app_id: str) -> str | None:
    if app_id in MODEL_RANK:
        return MODEL_RANK[app_id]
    return next((v for p, v in MODEL_RANK_PREFIXES.items() if app_id.startswith(p)), None)


def sunday_matches(app: AppDay, event: dict) -> bool:
    if not app.sunday:
        return False
    if event["grade"] != 5:
        return event["grade"] in (0, 6, 7)
    # LitCal v5 also uses grade 5 for Christmas II and Ordinary Sundays.
    # Do not mask a displaced Sunday, a Lord's feast or a different week.
    if event["key"] == "Christmas2":
        return app.lectionary == "christmas_0_sunday" and 2 <= int(app.date[-2:]) <= 5 and app.date[5:7] == "01"
    week = event["key"].removeprefix("OrdSunday")
    return event["key"].startswith("OrdSunday") and week.isdecimal() and app.lectionary == f"ot_{week}_sunday"


def compatible(app: AppDay, lit: LitDay) -> bool:
    a, p = APP_CLASS[app.rank], lit.principal
    lc = LITCAL_CLASS[p["grade"]]
    if a == "feria+opciones":
        return lc in ("feria", "opcional") and bool(lit.options)
    if a == "feria":
        return lc == "feria" and not lit.options
    if a == "domingo":
        return sunday_matches(app, p)
    if a == "conmemoración":
        return lc == "solemnidad"
    return a == lc


# ---------------------------------------------------------------- comparison

def compare(app: dict[str, AppDay], lit: dict[str, LitDay], mapping: dict[str, str]) -> tuple[list[Row], dict]:
    rows: list[Row] = []
    reverse: dict[str, str] = {v: k for k, v in mapping.items()}
    where_app: dict[str, list[str]] = {}
    for d, a in app.items():
        for i in a.ids:
            where_app.setdefault(i, []).append(d)
    where_lit: dict[str, list[str]] = {}
    for d, l in lit.items():
        for e in l.events:
            where_lit.setdefault(e["key"], []).append(d)
    reported_dates: set[tuple[str, str]] = set()
    mm = {"estado": "no comprobada", "detalle": ""}

    for date in sorted(app):
        a, l = app[date], lit[date]
        p = l.principal
        app_desc = f"`{a.celebration}` · {a.rank}" + (f" · opciones {', '.join('`'+o+'`' for o in a.options)}" if a.options else "")
        lit_desc = f"`{p['key']}` · {p['grade']}" + (f" · opciones {', '.join('`'+o['key']+'`·'+str(o['grade']) for o in l.options)}" if l.options else "")
        explained = False
        # Identity layer: every non-weekday LitCal event must meet its mapped Catholic1 id on the same date.
        for e in l.events:
            if e["grade"] == 0 or (a.rank == "SUNDAY" and e is p and e["key"] not in mapping):
                continue
            target = mapping.get(e["key"])
            if target is None:
                rows.append(Row(date, f"`{e['key']}` · {e['grade']}", app_desc, "falta de correspondencia",
                                "Clave de LitCal sin correspondencia revisada en mapa.tsv"))
                explained = True
                continue
            if target not in a.ids:
                elsewhere = where_app.get(target, [])
                key = (target, date)
                if key in reported_dates:
                    continue
                reported_dates.add(key)
                transfer = target in TRANSFER_IDS
                rows.append(Row(date, f"`{e['key']}` · {e['grade']}", f"`{target}` el {', '.join(elsewhere) or 'ningún día'}",
                                "diferencia de configuración" if transfer else "defecto real",
                                "Celebración trasladable: revisar opciones" if transfer else "Misma celebración en otra fecha",
                                AUTHORITIES.get(target, (None, "pendiente"))[1]))
                explained = True
                continue
            # Same celebration on the same date: compare its class.
            lit_class = LITCAL_CLASS[e["grade"]]
            if target in a.options:
                app_class = "opcional"
            elif target in (a.celebration, a.sanctoral):
                app_class = APP_CLASS[a.rank]
            else:
                app_class = "?"
            same = app_class == lit_class or (app_class == "conmemoración" and lit_class == "solemnidad") \
                or (app_class == "domingo" and sunday_matches(a, e))
            if target == MARY_MAGDALENE_APP:
                mm = {"estado": "presente" if lit_class != "fiesta" else "resuelta en LitCal",
                      "detalle": f"{date}: LitCal `{e['key']}` grado {e['grade']} ({lit_class}); Catholic1 `{target}` {a.rank}"}
            if same:
                continue
            explained = True
            note = model_note(target)
            if note:
                rows.append(Row(date, f"`{e['key']}` · {e['grade']}", app_desc, "diferencia de configuración",
                                f"Modelo de rango: {note}", "Normas universales del año litúrgico", "pendiente"))
                continue
            expected, authority = AUTHORITIES.get(target, (None, "pendiente"))
            if expected:
                side = "LitCal" if lit_class != expected else "Catholic1"
                crit = f"Rango distinto; la autoridad dice {expected}: se aparta {side}"
                decision = "pendiente (propuesta: mantener Catholic1)" if side == "LitCal" else "pendiente (propuesta: corregir Catholic1)"
            else:
                crit, decision = f"Rango distinto ({app_class} / {lit_class}); falta autoridad", "pendiente"
            rows.append(Row(date, f"`{e['key']}` · {e['grade']}", app_desc, "defecto real", crit, authority, decision))
        # App side: celebrations with no reviewed counterpart.
        for i in [a.celebration] + a.options if a.source != "SEASON" else a.options:
            ids = {i} | ({a.sanctoral} if i == a.celebration and a.sanctoral else set())
            if not any(x in reverse for x in ids):
                rows.append(Row(date, lit_desc, f"`{i}`", "falta de correspondencia",
                                "Id de Catholic1 sin correspondencia revisada en mapa.tsv"))
                explained = True
            else:
                lk = next(reverse[x] for x in ids if x in reverse)
                if lk not in {e["key"] for e in l.events} and (i, date) not in reported_dates:
                    reported_dates.add((i, date))
                    transfer = i in TRANSFER_IDS
                    rows.append(Row(date, f"`{lk}` el {', '.join(where_lit.get(lk, [])) or 'ningún día'}", f"`{i}` · {a.rank}",
                                    "diferencia de configuración" if transfer else "defecto real",
                                    "Celebración trasladable: revisar opciones" if transfer else "Misma celebración en otra fecha",
                                    AUTHORITIES.get(i, (None, "pendiente"))[1]))
                    explained = True
        # Rank layer, independent of the mapping: the day as a whole.
        if not explained and not compatible(a, l):
            note = model_note(a.celebration)
            rows.append(Row(date, lit_desc, app_desc, "diferencia de configuración" if note else "defecto real",
                            f"Modelo de rango: {note}" if note else f"Clase del día distinta ({APP_CLASS[a.rank]} / {LITCAL_CLASS[p['grade']]})",
                            "Normas universales del año litúrgico" if note else "pendiente"))
    # Mary Magdalene, even without mapping: 22-VII by date.
    if mm["estado"] == "no comprobada":
        d = next((x for x in where_app.get(MARY_MAGDALENE_APP, [])), None)
        if d and d in lit:
            p = lit[d].principal
            mm = {"estado": "presente (por fecha, sin correspondencia)" if p["grade"] != 4 else "resuelta en LitCal (por fecha)",
                  "detalle": f"{d}: LitCal `{p['key']}` grado {p['grade']}; Catholic1 `{MARY_MAGDALENE_APP}` {app[d].rank}"}
    return rows, mm


def propose_map(app: dict[str, AppDay], lit: dict[str, LitDay], mapping: dict[str, str]) -> list[tuple[str, str, str]]:
    """One-to-one same-date pairs of unmapped keys with compatible classes. A proposal, never applied by itself."""
    mapped_app = set(mapping.values())
    out = []
    for date in sorted(app):
        a, l = app[date], lit[date]
        lk = [e for e in l.events if e["grade"] > 0 and e["key"] not in mapping]
        principal = [] if a.source == "SEASON" else [(a.sanctoral or a.celebration, APP_CLASS[a.rank])]
        ak = [(i, c) for i, c in principal + [(o, "opcional") for o in a.options] if i not in mapped_app]
        for i, c in ak:
            cands = [e for e in lk if LITCAL_CLASS[e["grade"]] == c or (c == "conmemoración" and e["grade"] >= 6)]
            if len(cands) == 1 and sum(1 for _, c2 in ak if c2 == c) == 1:
                out.append((cands[0]["key"], i, f"propuesta {date}, revisar"))
    seen, uniq = set(), []
    for t in out:
        if t[0] not in seen:
            seen.add(t[0])
            uniq.append(t)
    return uniq


# ---------------------------------------------------------------- report

def report(year: int, url: str, status: str, reasons: list[str], meta: dict | None, rows: list[Row], mm: dict,
           lit: dict[str, LitDay] | None, app: dict[str, AppDay] | None) -> str:
    now = dt.datetime.now(dt.timezone.utc).strftime("%Y-%m-%d %H:%M UTC")
    out = [f"# Contraste C04 · año civil {year}", "",
           f"Consulta: `{url}` · {now} · herramienta `tools/litcal-contrast/contrast.py`.", "",
           f"**Estado: «{status}»**"]
    if reasons:
        out += [""] + [f"- {r}" for r in reasons]
    if meta:
        out += ["", f"Versión LitCal `{meta['version']}` · ajustes `{json.dumps(meta['settings'], ensure_ascii=False)}`."]
    out += ["", f"**María Magdalena** · {mm['estado']}" + (f" · {mm['detalle']}" if mm.get("detalle") else "")]
    if status != "verificable":
        return "\n".join(out) + "\n"
    kinds: dict[str, int] = {}
    for r in rows:
        kinds[r.kind] = kinds.get(r.kind, 0) + 1
    out += ["", "Resumen: " + (", ".join(f"{k} {v}" for k, v in sorted(kinds.items())) or "sin diferencias") + ".", "",
            "| Fecha | LitCal (clave · grado) | Catholic1 (id · rango) | Tipo | Criterio | Autoridad | Decisión humana |",
            "|---|---|---|---|---|---|---|"]
    out += [f"| {r.date} | {r.litcal} | {r.app} | {r.kind} | {r.criterion} | {r.authority} | {r.decision} |" for r in rows]
    vig = sorted((d, v["key"]) for d, l in (lit or {}).items() for v in l.vigils)
    out += ["", f"## Vigilias (separadas, no comparadas) · {len(vig)}", ""] + [f"- {d} `{k}`" for d, k in vig]
    tr = sorted((d, a.celebration, a.transferred_from) for d, a in (app or {}).items() if a.transferred_from)
    out += ["", f"## Celebraciones trasladadas en Catholic1 · {len(tr)}", ""] + [f"- {d} `{i}` (habitual {f})" for d, i, f in tr]
    alt = sorted((d, a.options, [o["key"] for o in (lit or {})[d].options]) for d, a in (app or {}).items() if a.options or (lit or {})[d].options)
    out += ["", f"## Días con alternativas · {len(alt)}", "", "| Fecha | Catholic1 | LitCal |", "|---|---|---|"]
    out += [f"| {d} | {', '.join(a) or '—'} | {', '.join(b) or '—'} |" for d, a, b in alt]
    return "\n".join(out) + "\n"


def main(argv: list[str] | None = None) -> int:
    ap = argparse.ArgumentParser(description=__doc__.split("\n")[0])
    ap.add_argument("--anio", type=int, required=True, help="explicit civil year")
    src = ap.add_mutually_exclusive_group(required=True)
    src.add_argument("--app-tsv", help="Catholic1 dump made with AppCalendarDump.kt")
    src.add_argument("--kotlin-lib", help="directory with the Kotlin compiler and kotlin-stdlib jars (e.g. Gradle's lib)")
    ap.add_argument("--litcal-json", help="re-check a saved LitCal answer instead of asking the service")
    ap.add_argument("--epifania-domingo", action="store_true")
    ap.add_argument("--ascension-domingo", action="store_true")
    ap.add_argument("--corpus-domingo", action="store_true")
    ap.add_argument("--mapa", default=os.path.join(HERE, "mapa.tsv"))
    ap.add_argument("--version-conocida", action="append", default=[], help="accept another reviewed LitCal version")
    ap.add_argument("--salida", help="Markdown report (default: stdout)")
    ap.add_argument("--tsv", help="discrepancy table as TSV")
    ap.add_argument("--guardar-json", help="save the raw LitCal answer (stays outside the repository)")
    ap.add_argument("--proponer-mapa", help="write same-date mapping proposals to this TSV for human review")
    args = ap.parse_args(argv)
    if not 1970 <= args.anio <= 2100:
        ap.error("--anio must be a civil year between 1970 and 2100")
    rules = (args.epifania_domingo, args.ascension_domingo, args.corpus_domingo)
    url = litcal_url(args.anio, *rules)

    app_path = args.app_tsv or dump_app(args.kotlin_lib, args.anio, rules)
    app = read_app_tsv(app_path, args.anio, rules)
    mapping = read_map(args.mapa)
    rows: list[Row] = []
    mm = {"estado": "sin verificar", "detalle": ""}
    meta, lit, reasons = None, None, []
    try:
        if args.litcal_json:
            with open(args.litcal_json, "rb") as f:
                status_code, ctype, body = 200, "application/json", f.read()
        else:
            status_code, ctype, body = fetch(url)
            if args.guardar_json and body:
                with open(args.guardar_json, "wb") as f:
                    f.write(body)
        lit, meta = parse_litcal(status_code, ctype, body, args.anio, rules, KNOWN_VERSIONS | set(args.version_conocida))
        rows, mm = compare(app, lit, mapping)
        status = "verificable"
    except Unverified as e:
        status, reasons = "sin verificar", [str(e)]
    text = report(args.anio, url, status, reasons, meta, rows, mm, lit, app)
    if args.salida:
        with open(args.salida, "w", encoding="utf-8") as f:
            f.write(text)
    else:
        sys.stdout.write(text)
    if args.tsv:
        with open(args.tsv, "w", encoding="utf-8") as f:
            f.write("fecha\tlitcal\tcatholic1\ttipo\tcriterio\tautoridad\tdecision_humana\n")
            for r in rows:
                f.write("\t".join([r.date, r.litcal, r.app, r.kind, r.criterion, r.authority, r.decision]).replace("`", "") + "\n")
    if args.proponer_mapa and lit:
        with open(args.proponer_mapa, "w", encoding="utf-8") as f:
            f.write("litcal_key\tcatholic1_id\tnota\n")
            for t in propose_map(app, lit, mapping):
                f.write("\t".join(t) + "\n")
    if status != "verificable":
        return 2
    return 1 if rows else 0


if __name__ == "__main__":
    sys.exit(main())
