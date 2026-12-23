#!/usr/bin/env python3
"""Builds app/src/main/assets/martyrology/MM.json from the sources in this folder. Run: python3 tools/martyrology/build.py

divinum-officium.json  entries of the 1960 edition in Divinum Officium (MIT), commit 5b0a9d04, in order: la, es, pt, en.
es.tsv                 our own Spanish translation from the Latin (every entry).
en.tsv                 our own English, only for entries Divinum Officium lacks in English.

Output per day: list of entries {la, es, pt, en, do?, own?}: `do` is the Spanish of Divinum Officium when it has the
entry; `own` marks an English text translated here.
"""
import json, pathlib
HERE = pathlib.Path(__file__).parent
OUT = HERE.parent.parent / "app/src/main/assets/martyrology"
# Never shown, in any language. See docs/design/CATHOLIC1.md, «Martirologio».
EXCLUDED = {
    "03-24:Simeonis",      # Simon of Trent: blood libel; cult suppressed by the Church in 1965.
    "11-09:Beryti-Syria",  # Image of Beirut: legend that accuses Jews of crucifying it.
}
FIX_EN = {"07-16:Festum-Carmelo": ("Tomorrow is the Feast", "The Feast")}  # DO words it for the evening before.

def tsv(name):
    return dict(l.split("\t") for l in (HERE / name).read_text("utf-8").splitlines() if l)

src, es, en = json.loads((HERE / "divinum-officium.json").read_text("utf-8")), tsv("es.tsv"), tsv("en.tsv")
months = {}
for key, e in src.items():
    if key in EXCLUDED: continue
    o = {"la": e["la"], "es": es[key], "pt": e["pt"]}
    if "es" in e: o["do"] = e["es"]
    if key in en: o["en"], o["own"] = en[key], True
    else: o["en"] = e["en"].replace(*FIX_EN.get(key, ("", "")))
    months.setdefault(e["day"][:2], {}).setdefault(e["day"][3:], []).append(o)
OUT.mkdir(parents=True, exist_ok=True)
for m, days in sorted(months.items()):
    (OUT / f"{m}.json").write_text(json.dumps(dict(sorted(days.items())), ensure_ascii=False, separators=(",", ":")), "utf-8")
print(sum(len(d) for m in months.values() for d in m.values()), "entries,", sum(len(m) for m in months.values()), "days")
