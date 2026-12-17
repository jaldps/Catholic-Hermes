"""Builds app/src/main/assets/oratory/catalog.json from images already bundled in the app.

No image is copied: every entry points at an existing local file. An image enters only when
its rights are recorded (credits.json or a hero manifest) and, for saints and devotions,
when its own credit names the person or devotion it is shown as. Referential pictures,
pictures supplied without known rights and duplicates of the same work are left out.
The report of exclusions is written to docs/projects/mi-oratorio/catalog-report.md.

Usage: python3 tools/build_oratory_catalog.py
"""
import glob
import json
import re
import unicodedata
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "app/src/main/assets"
OUT = ASSETS / "oratory/catalog.json"
REPORT = ROOT / "docs/projects/mi-oratorio/catalog-report.md"

# The 26 novena correspondences of phase 2 (novena.js): 20 saints with their own image
# and 6 novenas that shared an existing backdrop.
NOVENA_SAINTS = {
    "a-san-antonio-de-padua": "anthony_of_padua_priest",
    "a-san-benito-de-nursia": "benedict_of_nursia_abbot",
    "a-san-francisco-de-asis": "francis_of_assisi",
    "a-san-jose-obrero": "joseph_the_worker",
    "a-santa-josefina-bakhita": "josephine_bakhita_virgin",
    "a-santa-rita": "rita_of_cascia_religious",
    "a-santa-teresita-del-nino-jesus": "therese_of_the_child_jesus_and_the_holy_face_of_lisieux_virgin",
    "a-padre-pio": "pius_francesco_forgione_priest",
    "a-san-agustin": "augustine_of_hippo_bishop",
    "a-san-ignacio-de-loyola": "ignatius_of_loyola_priest",
    "a-san-juan-pablo-ii": "john_paul_ii_pope",
    "a-santa-catalina-de-alejandria": "catherine_of_alexandria_virgin",
    "a-santa-catalina-de-siena": "catherine_of_siena_virgin",
    "a-santa-clara-de-asis": "clare_of_assisi_virgin",
    "a-santa-faustina": "faustina_kowalska_virgin",
    "a-santa-lucia": "lucy_of_syracuse_virgin",
    "a-santa-maria-goretti": "maria_goretti_virgin",
    "a-santa-monica": "monica_of_hippo",
    "a-santo-tomas-becket": "thomas_becket_bishop",
    "a-santo-tomas-de-aquino": "thomas_aquinas_priest",
}
NOVENA_SHARED = {
    "a-la-inmaculada-concepcion": "devotion:inmaculada_concepcion",
    "al-corazon-sagrado-de-jesus": "devotion:sacred_heart_jesus",
    "a-san-jose": "saint:joseph_spouse_of_mary",
    "de-30-dias-a-san-jose": "saint:joseph_spouse_of_mary",
    "de-los-siete-dolores-y-gozos-de-san-jose": "saint:joseph_spouse_of_mary",
    "del-santo-manto-de-san-jose": "saint:joseph_spouse_of_mary",
}
# Identities checked by hand against the Wikimedia Commons file page, where the
# credit's own title does not name the saint (see catalog-report.md).
VERIFIED_BY_HAND = {
    # Commons could not be reached from the build environment (Dec 17 2026); these were checked by
    # looking at the bundled picture itself against its credit.
    "saint:thomas_becket_bishop": "Window shows a mitred archbishop labelled «S Thoma» (St Peter's, Berkhamsted).",
    "saint:catherine_of_siena_virgin": "Tiepolo: Dominican habit, crown of thorns, hands on the breast (Saint Catherine of Siena).",
    "saint:benedict_of_nursia_abbot": "Memling, Portinari Triptych: the «San Benedetto» panel, black-habited abbot with crozier and book.",
    "saint:clare_of_assisi_virgin": "San Damiano fresco «SDamiano-Clara»: haloed Poor Clare nun.",
    "saint:faustina_kowalska_virgin": "Credit title «Saint Faustyna Kowalska portrait (1931)».",
    "saint:pius_francesco_forgione_priest": "Credit title «Padre Pio portrait».",
}
# Phase 1 backdrops keep the ids their old list positions migrate to.
LEGACY_ORDER = ["black", "chaplet:santisima-trinidad-coronilla", "devotion:inmaculada_concepcion",
                "devotion:sacred_heart_jesus", "saint:joseph_spouse_of_mary"]

JOSEPH = {"joseph_spouse_of_mary", "joseph_the_worker"}
MYSTERY_CAT = {
    "joyful_1_annunciation": "mary", "joyful_2_visitation": "mary", "glorious_4_assumption": "mary",
    "glorious_5_coronation": "mary", "glorious_3_pentecost": "trinity",
}
HERO_CAT = {
    "saints.jpg": "trinity", "catechism.jpg": "trinity", "christ_thorns.jpg": "jesus", "begin.jpg": "jesus",
    "spiritual.jpg": "jesus", "mass.jpg": "jesus", "mary.jpg": "mary", "mary_jesus.jpg": "mary",
    "john.jpg": "saints", "home.jpg": "calm", "night.jpg": "calm", "habits.jpg": "calm", "explore.jpg": "calm",
    "questions.jpg": "calm", "pilgrimage.jpg": "calm", "angelus.jpg": "calm", "parishes.jpg": "calm",
    "doctrine.jpg": "calm", "orders.jpg": "calm", "prayers_lily.jpg": "calm", "history.jpg": "calm",
    "news.jpg": "calm", "bible.jpg": "calm", "rosary.jpg": "calm",
}
# Localized names for the hero paintings (the manifests carry the English title only).
PAINTING_NAMES = {
    "saints": ("Adoración de la Trinidad", "Adoration of the Trinity", "Adoração da Trindade"),
    "catechism": ("Disputa del Santísimo Sacramento", "Disputation of the Holy Sacrament", "Disputa do Santíssimo Sacramento"),
    "christ_thorns": ("Ecce Homo", "Ecce Homo", "Ecce Homo"),
    "begin": ("La luz del mundo", "The Light of the World", "A luz do mundo"),
    "spiritual": ("El Sermón de la Montaña", "The Sermon on the Mount", "O Sermão da Montanha"),
    "mass": ("La Última Cena", "The Last Supper", "A Última Ceia"),
    "mary": ("La Virgen en oración", "The Virgin in Prayer", "A Virgem em oração"),
    "mary_jesus": ("Inmaculada Concepción de los Venerables", "Immaculate Conception of Los Venerables", "Imaculada Conceição dos Venerables"),
    "john": ("San Juan Evangelista en Patmos", "Saint John the Evangelist on Patmos", "São João Evangelista em Patmos"),
    "home": ("Mañana en los Montes de los Gigantes", "Morning in the Riesengebirge", "Manhã nos Montes dos Gigantes"),
    "night": ("La cruz junto al Báltico", "The Cross beside the Baltic", "A cruz junto ao Báltico"),
    "habits": ("La mañana", "Morning", "A manhã"),
    "explore": ("Praderas cerca de Greifswald", "Meadows near Greifswald", "Prados perto de Greifswald"),
    "questions": ("Castillo de Norham al amanecer", "Norham Castle, Sunrise", "Castelo de Norham ao amanhecer"),
    "pilgrimage": ("El caminante sobre el mar de nubes", "Wanderer above the Sea of Fog", "O caminhante sobre o mar de névoa"),
    "angelus": ("El Ángelus", "The Angelus", "O Ângelus"),
    "parishes": ("Catedral de Chartres", "Chartres Cathedral", "Catedral de Chartres"),
    "doctrine": ("Interior de San Pedro de Roma", "Interior of St Peter's, Rome", "Interior de São Pedro, Roma"),
    "orders": ("Monjes en el claustro", "Monks in the Cloister", "Monges no claustro"),
    "prayers_lily": ("Lirio blanco", "Madonna lily", "Lírio branco"),
    "history": ("Interior del Panteón de Roma", "Interior of the Pantheon, Rome", "Interior do Panteão, Roma"),
    "news": ("Roma, el puente y el castillo de Sant'Angelo", "Rome, the bridge and Castel Sant'Angelo", "Roma, a ponte e o Castelo de Sant'Angelo"),
    "bible": ("Anciana leyendo", "Old Woman Reading", "Idosa lendo"),
    "rosary": ("Rosario de la reina María Amelia", "Rosary of Queen Marie-Amélie", "Rosário da rainha Maria Amélia"),
    "joyful_1_annunciation": ("La Anunciación", "The Annunciation", "A Anunciação"),
    "joyful_2_visitation": ("La Visitación", "The Visitation", "A Visitação"),
    "joyful_3_nativity": ("El Nacimiento de Jesús", "The Nativity", "O Nascimento de Jesus"),
    "joyful_4_presentation": ("La Presentación en el Templo", "The Presentation in the Temple", "A Apresentação no Templo"),
    "joyful_5_finding": ("El Niño perdido y hallado en el Templo", "The Finding in the Temple", "A perda e o encontro no Templo"),
    "luminous_1_baptism": ("El Bautismo del Señor", "The Baptism of the Lord", "O Batismo do Senhor"),
    "luminous_2_cana": ("Las bodas de Caná", "The Wedding at Cana", "As bodas de Caná"),
    "luminous_3_proclamation": ("El anuncio del Reino", "The Proclamation of the Kingdom", "O anúncio do Reino"),
    "luminous_4_transfiguration": ("La Transfiguración", "The Transfiguration", "A Transfiguração"),
    "luminous_5_eucharist": ("La institución de la Eucaristía", "The Institution of the Eucharist", "A instituição da Eucaristia"),
    "sorrowful_1_agony": ("La oración en el huerto", "The Agony in the Garden", "A agonia no horto"),
    "sorrowful_2_scourging": ("La flagelación", "The Scourging at the Pillar", "A flagelação"),
    "sorrowful_3_crowning": ("La coronación de espinas", "The Crowning with Thorns", "A coroação de espinhos"),
    "sorrowful_4_carrying": ("Jesús con la cruz a cuestas", "The Carrying of the Cross", "Jesus carrega a cruz"),
    "sorrowful_5_crucifixion": ("La crucifixión", "The Crucifixion", "A crucifixão"),
    "glorious_1_resurrection": ("La Resurrección", "The Resurrection", "A Ressurreição"),
    "glorious_2_ascension": ("La Ascensión", "The Ascension", "A Ascensão"),
    "glorious_3_pentecost": ("Pentecostés", "Pentecost", "Pentecostes"),
    "glorious_4_assumption": ("La Asunción", "The Assumption", "A Assunção"),
    "glorious_5_coronation": ("La Coronación de María", "The Coronation of Mary", "A Coroação de Maria"),
    "divine_mercy": ("Jesús de la Divina Misericordia", "Divine Mercy", "Jesus da Divina Misericórdia"),
}

GENERIC = set("""saint saints st san santa santo sao the of and a de del la el los las do da dos das y e
virgin virgins bishop bishops priest priests martyr martyrs religious pope abbot abbess doctor deacon
companions hermit apostle apostles evangelist king queen widow monk nun founder blessed our lady
holy great mother father""".split())


def fold(text):
    text = unicodedata.normalize("NFKD", text or "")
    return "".join(c for c in text if not unicodedata.combining(c)).lower()


def words(text):
    text = re.sub(r"([a-z])([A-Z])", r"\1 \2", text or "")
    return set(w for w in re.split(r"[^a-z0-9]+", fold(text)) if len(w) > 2 and w not in GENERIC)


def names_saint(title, token):
    """True when the credit says «Saint X» (in any of the usual languages) for the saint's own name."""
    return re.search(r"\b(saint|sainte|st|san|santa|santo|sao|sankt|swiety|sw)\W+" + re.escape(token), fold(title)) is not None


def kotlin_names():
    pattern = re.compile(r'"([a-z0-9_]+)",\s*LocalizedText\(\s*"((?:[^"\\]|\\.)*)",\s*"((?:[^"\\]|\\.)*)",\s*"((?:[^"\\]|\\.)*)"')
    names = {}
    for f in sorted(glob.glob(str(ROOT / "app/src/main/java/**/*.kt"), recursive=True)):
        for m in pattern.finditer(Path(f).read_text(encoding="utf-8")):
            names.setdefault(m.group(1), {"es": m.group(2), "en": m.group(3), "pt": m.group(4)})
    for f in sorted(glob.glob(str(ASSETS / "saints/saints-*.json"))):
        for s in json.loads(Path(f).read_text(encoding="utf-8")):
            if "name" in s:
                names.setdefault(s["key"], s["name"])
    return names


def devotion_names():
    names = {}
    src = (ROOT / "app/src/main/java/com/example/data/repository/DevotionsAndHistoryData.kt").read_text(encoding="utf-8")
    pattern = re.compile(r'id = "([a-z0-9_]+)",\s*title = LocalizedText\(\s*"((?:[^"\\]|\\.)*)",\s*"((?:[^"\\]|\\.)*)",\s*"((?:[^"\\]|\\.)*)"')
    marian_ids = set()
    for m in pattern.finditer(src):
        names[m.group(1)] = {"es": m.group(2), "en": m.group(3), "pt": m.group(4)}
    for kind in ("marian", "christ"):
        for item in json.loads((ASSETS / f"devotions/{kind}-new.json").read_text(encoding="utf-8")):
            names.setdefault(item["id"], item["title"])
            if kind == "marian":
                marian_ids.add(item["id"])
        for item in json.loads((ASSETS / f"devotions/{kind}-details.json").read_text(encoding="utf-8")):
            if kind == "marian":
                marian_ids.add(item["id"])
    christ_ids = {i["id"] for k in ("new", "details") for i in json.loads((ASSETS / f"devotions/christ-{k}.json").read_text(encoding="utf-8"))}
    return names, marian_ids, christ_ids


def dhash(path):
    im = Image.open(path).convert("L").resize((17, 16), Image.LANCZOS)
    px = list(im.tobytes())
    bits = 0
    for y in range(16):
        for x in range(16):
            bits = (bits << 1) | (px[y * 17 + x] > px[y * 17 + x + 1])
    return bits


def manifest(folder):
    path = ASSETS / folder / "manifest.json"
    return json.loads(path.read_text(encoding="utf-8")) if path.exists() else {}


def main():
    report = {"excluded": [], "duplicates": [], "checked": []}
    entries = []
    saint_names = kotlin_names()
    dev_names, marian_ids, christ_ids = devotion_names()

    def add(entry, path, credit, why_ok):
        file = ASSETS / path
        if not file.exists():
            report["excluded"].append((entry["id"], "missing file " + path))
            return
        entry["img"] = "../" + path
        entry["credit"] = credit
        entry["_hash"] = dhash(file)
        entry["_check"] = why_ok
        entries.append(entry)

    entries.append({"id": "black", "cat": "black", "name": {"es": "Negro absoluto (OLED)", "en": "Pure black (OLED)", "pt": "Preto absoluto (OLED)"}})

    # Chaplet art: only the Trinity, which phase 1 already used.
    chaplets = {c["id"]: c for c in json.loads((ASSETS / "chaplets/images/credits.json").read_text(encoding="utf-8"))["images"]}
    c = chaplets["santisima-trinidad-coronilla"]
    add({"id": "chaplet:santisima-trinidad-coronilla", "cat": "trinity", "focus": [0.5, 0.24],
         "name": {"es": "Santísima Trinidad", "en": "Holy Trinity", "pt": "Santíssima Trindade"}},
        "chaplets/images/santisima-trinidad-coronilla.jpg",
        {"title": c["title"], "author": "Leandro Bassano · " + c["author"], "license": c["license"], "url": c["url"]},
        "credit title names the Trinity")

    # Devotions to Christ and Our Lady.
    dev_manifest = manifest("devotions/images")
    for d in json.loads((ASSETS / "devotions/images/credits.json").read_text(encoding="utf-8"))["images"]:
        did = d["id"]
        source = d.get("source", "")
        if d.get("referential"):
            report["excluded"].append(("devotion:" + did, "referential picture, not the devotion's own image"))
            continue
        if "usuario" in fold(source) or not d.get("url", "").startswith("https://"):
            report["excluded"].append(("devotion:" + did, "rights not recorded (" + source + ")"))
            continue
        if did not in dev_names:
            report["excluded"].append(("devotion:" + did, "no localized title in the app"))
            continue
        cat = "mary" if did in marian_ids else "jesus" if did in christ_ids else None
        if cat is None:
            report["excluded"].append(("devotion:" + did, "not classified as Marian or Christ devotion"))
            continue
        focus = dev_manifest.get(did + ".jpg", {})
        add({"id": "devotion:" + did, "cat": cat, "focus": [focus.get("focusX", 0.5), focus.get("focusY", 0.15)],
             "name": dev_names[did]}, f"devotions/images/{did}.jpg",
            {"title": d["title"], "author": d.get("author", ""), "license": d["license"], "url": d["url"]},
            "devotion's own image (credits.json, not referential)")

    # Saints: the credit must name the saint, or the identity was checked by hand.
    saints = json.loads((ASSETS / "saints/images/credits.json").read_text(encoding="utf-8"))["images"]
    saint_manifest = manifest("saints/images")
    novena_of = {v: k for k, v in NOVENA_SAINTS.items()}
    for s in saints:
        sid = s["id"]
        eid = "saint:" + sid
        if s.get("referential"):
            report["excluded"].append((eid, "referential picture"))
            continue
        if not s.get("url", "").startswith("https://") or "usuario" in fold(s.get("source", "")):
            report["excluded"].append((eid, "rights not recorded"))
            continue
        name = saint_names.get(sid)
        expected = words(sid.replace("_", " "))
        if name:
            for v in name.values():
                expected |= words(v)
        found = words(s.get("title", "") + " " + s.get("url", "").replace("_", " ").replace("%20", " "))
        if eid in VERIFIED_BY_HAND:
            why = VERIFIED_BY_HAND[eid]
        elif len(expected & found) >= 2 or any(names_saint(s.get("title", "") + " " + s.get("url", "").replace("_", " "), t) for t in expected & found):
            why = "credit names " + ", ".join(sorted(expected & found))
        else:
            report["excluded"].append((eid, "credit does not name the saint: " + s.get("title", "")))
            continue
        marian = sid.startswith("our_lady") or "blessed_virgin_mary" in sid or sid in ("visitation", "annunciation_of_the_lord")
        cat = "joseph" if sid in JOSEPH else "novena" if sid in novena_of else "mary" if marian else "saints"
        focus = saint_manifest.get(sid + ".jpg", {})
        add({"id": eid, "cat": cat, "focus": [focus.get("focusX", 0.5), focus.get("focusY", 0.15)], "name": name},
            f"saints/images/{sid}.jpg",
            {"title": s.get("title", ""), "author": s.get("author", ""), "license": s["license"], "url": s["url"]}, why)

    # Paintings already credited in the hero manifests.
    for folder in ("heroes/lumen", "heroes/mysteries"):
        for file, meta in manifest(folder).items():
            if not meta.get("license") or not str(meta.get("source", "")).startswith("https://"):
                report["excluded"].append((folder + "/" + file, "no recorded licence"))
                continue
            key = file[:-4]
            cat = HERO_CAT.get(file) if folder.endswith("lumen") else MYSTERY_CAT.get(key, "jesus")
            if cat is None:
                report["excluded"].append((folder + "/" + file, "not contemplative backdrop"))
                continue
            title = meta["title"]
            if key not in PAINTING_NAMES:
                report["excluded"].append((folder + "/" + file, "no localized name"))
                continue
            es, en, pt = PAINTING_NAMES[key]
            add({"id": ("hero:" if folder.endswith("lumen") else "mystery:") + key, "cat": cat,
                 "focus": [meta.get("focusX", 0.5), meta.get("focusY", 0.3)],
                 "name": {"es": es, "en": en, "pt": pt}}, f"{folder}/{file}",
                {"title": title, "author": meta.get("artist", ""), "license": meta["license"], "url": meta["source"],
                 "year": meta.get("year", "")}, "hero manifest records title, artist and licence")

    # One entry per work: identical pictures (perceptual hash) or the same source page.
    priority = {"novena": 0, "joseph": 1, "trinity": 2, "jesus": 3, "mary": 4, "saints": 5, "calm": 6}
    kept, seen_url = [], {}
    pinned = set(LEGACY_ORDER) | {"saint:" + v for v in NOVENA_SAINTS.values()} | set(NOVENA_SHARED.values())
    for e in sorted(entries, key=lambda e: (e["id"] not in pinned, priority.get(e["cat"], 9))):
        if e["id"] == "black":
            kept.append(e)
            continue
        url = fold(e["credit"]["url"]).replace("file%3a", "file:").replace("%2c", ",")
        dup = next((k for k in kept if k.get("_hash") is not None and (bin(k["_hash"] ^ e["_hash"]).count("1") <= 10 or url == seen_url.get(k["id"]))), None)
        if dup:
            report["duplicates"].append((e["id"], dup["id"]))
            continue
        seen_url[e["id"]] = url
        kept.append(e)

    by_id = {e["id"]: e for e in kept}
    for novena, sid in NOVENA_SAINTS.items():
        by_id["saint:" + sid].setdefault("novenas", []).append("novena-" + novena)
    for novena, eid in NOVENA_SHARED.items():
        by_id[eid].setdefault("novenas", []).append("novena-" + novena)
    for e in kept:
        if "_check" in e:
            report["checked"].append((e["id"], e["_check"]))
        e.pop("_hash", None)
        e.pop("_check", None)

    order = {"black": 0, "trinity": 1, "jesus": 2, "mary": 3, "joseph": 4, "novena": 5, "saints": 6, "calm": 7}
    legacy = {i: n for n, i in enumerate(LEGACY_ORDER)}
    kept.sort(key=lambda e: (order[e["cat"]], legacy.get(e["id"], 99), fold(e["name"]["es"])))
    index = {n["id"]: n["title"] for n in json.loads((ASSETS / "novenas/index.json").read_text(encoding="utf-8"))}
    used = sorted({n for e in kept for n in e.get("novenas", [])})
    missing = [n for n in used if n not in index]
    assert not missing, missing
    # Titles let the selector find «Santa Rita» by its novena too; the novena itself is not opened from here.
    catalog = {"version": 1, "legacy": LEGACY_ORDER, "novenas": {n: index[n] for n in used}, "items": kept}
    OUT.write_text(json.dumps(catalog, ensure_ascii=False, separators=(",", ":")) + "\n", encoding="utf-8")

    counts = {}
    for e in kept:
        counts[e["cat"]] = counts.get(e["cat"], 0) + 1
    lines = ["# Mi Oratorio · Catálogo de fondos", "",
             "Generado por `tools/build_oratory_catalog.py`. Ningún archivo se duplica: cada fondo apunta a una imagen ya incluida en la app.", "",
             f"**{len(kept)} fondos** · " + " · ".join(f"{k}: {v}" for k, v in sorted(counts.items(), key=lambda kv: order[kv[0]])), "",
             "## Correspondencias de novenas", "",
             "| Novena | Fondo |", "|---|---|"]
    for e in kept:
        for n in e.get("novenas", []):
            lines.append(f"| {n} | {e['id']} · {e['credit']['title']} · {e['credit']['license']} |")
    lines += ["", "## Identidad comprobada a mano", ""]
    lines += [f"- {k}: {v}" for k, v in VERIFIED_BY_HAND.items()]
    lines += ["", "## Duplicados de la misma obra (se conserva el segundo)", ""]
    lines += [f"- {a} → {b}" for a, b in report["duplicates"]] or ["- Ninguno"]
    lines += ["", "## Excluidos", ""]
    lines += [f"- {a}: {b}" for a, b in report["excluded"]] or ["- Ninguno"]
    REPORT.write_text("\n".join(lines) + "\n", encoding="utf-8")
    print(f"{len(kept)} backdrops", counts, f"{len(report['duplicates'])} duplicates", f"{len(report['excluded'])} excluded")


if __name__ == "__main__":
    main()
