#!/usr/bin/env python3
"""Validator for the prayer occasions map (phase 3, "¿Por qué quieres rezar?").

Usage (from the repository root):
  python3 docs/tasks/tools/validate_occasions.py

Checks app/src/main/assets/prayers/occasions.json against every prayer id in
PrayerAndNovenaData.kt, extra.json and extra-b.json. Exit code 0 = valid.
"""
import json, re, sys, pathlib

ROOT = pathlib.Path(__file__).resolve().parents[3]
PRAYERS = ROOT / "app/src/main/assets/prayers"
KOTLIN = ROOT / "app/src/main/java/com/example/data/repository/PrayerAndNovenaData.kt"
LANGS = ("es", "en", "pt")
GROUPS = ("need", "jesus", "marian", "saint", "season")
SEASONS = {"ADVENT", "CHRISTMAS", "LENT", "HOLY_WEEK", "TRIDUUM", "EASTER", "ORDINARY_TIME"}
CELEBRATIONS = {"easter_sunday", "good_friday", "ash_wednesday", "divine_mercy", "ascension", "pentecost", "trinity",
                "corpus_christi", "sacred_heart", "mary_mother_of_church", "immaculate_heart", "christ_the_king",
                "holy_family", "baptism_of_the_lord"}
DAYS = [31, 29, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31]
errors, warns = [], []

def known_ids():
    ids = set()
    block = KOTLIN.read_text(encoding="utf-8")
    start = block.find("vaticanOfficialPrayers")
    ids |= set(re.findall(r'VaticanPrayer\(\s*id\s*=\s*"([a-z0-9_]+)"', block[start:]))
    for f in ("extra.json", "extra-b.json"):
        p = PRAYERS / f
        if p.exists():
            ids |= {e["id"] for e in json.loads(p.read_text(encoding="utf-8"))}
    return ids

def lt(obj, where):
    if not isinstance(obj, dict) or set(obj) != set(LANGS):
        errors.append(f"{where}: must have exactly es/en/pt"); return
    for l in LANGS:
        if not isinstance(obj[l], str) or not obj[l].strip(): errors.append(f"{where}.{l}: empty")
        elif re.search(r"https?://", obj[l]): errors.append(f"{where}.{l}: no links")

def main():
    data = json.loads((PRAYERS / "occasions.json").read_text(encoding="utf-8"))
    ids = known_ids()
    if not ids: errors.append("no prayer ids found")
    seen, covered = set(), set()
    for i, o in enumerate(data.get("occasions", [])):
        key = o.get("key", f"#{i}")
        w = f"occasion {key}"
        if not re.fullmatch(r"[a-z][a-z0-9_]*", key): errors.append(f"{w}: bad key")
        if key in seen: errors.append(f"{w}: duplicate key")
        seen.add(key)
        if o.get("group") not in GROUPS: errors.append(f"{w}: group must be one of {GROUPS}")
        lt(o.get("title"), f"{w}.title"); lt(o.get("subtitle"), f"{w}.subtitle")
        if not o.get("icon"): errors.append(f"{w}: icon missing")
        for f in o.get("feasts", []):
            m = re.fullmatch(r"(\d\d)-(\d\d)", f)
            if not m or not (1 <= int(m[1]) <= 12 and 1 <= int(m[2]) <= DAYS[int(m[1]) - 1]):
                errors.append(f"{w}: bad feast date {f}")
        for c in o.get("celebrations", []):
            if c not in CELEBRATIONS: errors.append(f"{w}: unknown celebration {c}")
        for s in o.get("seasons", []):
            if s not in SEASONS: errors.append(f"{w}: unknown season {s}")
        if o.get("group") == "season" and not (o.get("seasons") or o.get("celebrations")):
            errors.append(f"{w}: a season needs seasons or celebrations")
        if o.get("group") in ("saint", "marian") and key != "mary" and not o.get("feasts"):
            warns.append(f"{w}: no feast date")
        ps = o.get("prayers", [])
        if not ps: errors.append(f"{w}: no prayers")
        if len(ps) != len(set(ps)): errors.append(f"{w}: duplicate prayer")
        for p in ps:
            if p not in ids: errors.append(f"{w}: unknown prayer {p}")
            covered.add(p)
    for p in sorted(ids - covered): warns.append(f"prayer {p}: in no occasion")
    for m in warns: print("WARN ", m)
    for m in errors: print("ERROR", m)
    print(f"{len(seen)} occasions, {len(covered)}/{len(ids)} prayers covered, {len(errors)} errors, {len(warns)} warnings")
    sys.exit(1 if errors else 0)

main()
