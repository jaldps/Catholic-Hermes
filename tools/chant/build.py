"""Builds app/src/main/assets/chant/chants.json: square notation the app draws and plays itself.

Usage: python3 -I tools/chant/build.py <divinum-officium>/web/www/horas <exsurge.min.js>
Melodies: gabc of Divinum Officium (MIT), from GregoBase. Only the notes of the Vatican edition are kept: the rhythmic
signs added by Solesmes (dots, vertical and horizontal episemas) are removed. Translations: Divinum Officium, except
those of the Salve Regina and the Tantum ergo, which the app already had.
"""
import json, re, subprocess, sys, tempfile
from pathlib import Path

ROOT, DO = Path(__file__).resolve().parents[2], Path(sys.argv[1])
MAJOR, MINOR = "Psalterium/Special/Major Special.txt", "Psalterium/Special/Minor Special.txt"
MARIAN = "Psalterium/Mariaant.txt"
def T(es, en, pt): return {"es": es, "en": en, "pt": pt}
# id, title, when, file, stanzas kept, translation (file, section)
PIECES = [
    ("salve_regina", "Salve Regina", T("Todo el año", "All year", "Todo o ano"), T("Antífona de la Virgen, tono simple", "Antiphon of Our Lady, simple tone", "Antífona de Nossa Senhora, tom simples"),
     "Psalterium/Mariaant/an--salve_regina_simple_tone--solesmes.1", None, None),
    ("tantum_ergo", "Tantum ergo", T("Adoración y bendición", "Adoration and Benediction", "Adoração e bênção"), T("Las dos últimas estrofas del Pange lingua", "The last two stanzas of the Pange lingua", "As duas últimas estrofes do Pange lingua"),
     "Tempora/CorpusChristi/hy--pange_lingua..._corporis--solesmes.1", slice(4, 6), None),
    ("pange_lingua", "Pange lingua", T("Corpus Christi y Jueves Santo", "Corpus Christi and Holy Thursday", "Corpus Christi e Quinta-feira Santa"), T("Himno de santo Tomás de Aquino", "Hymn of Saint Thomas Aquinas", "Hino de São Tomás de Aquino"),
     "Tempora/CorpusChristi/hy--pange_lingua..._corporis--solesmes.1", slice(0, 6), ("Tempora/Pent01-4.txt", "Hymnus Vespera")),
    ("veni_creator", "Veni Creator Spiritus", T("Pentecostés", "Pentecost", "Pentecostes"), T("Himno al Espíritu Santo", "Hymn to the Holy Spirit", "Hino ao Espírito Santo"),
     "Tempora/Pascha/hy--veni_creator_spiritus--solesmes.1", None, (MINOR, "Hymnus Pasc7 Tertia")),
    ("ave_maris_stella", "Ave maris stella", T("Fiestas de la Virgen", "Feasts of Our Lady", "Festas de Nossa Senhora"), T("Himno de Vísperas", "Vespers hymn", "Hino de Vésperas"),
     "Commune/C11/hy--ave_maris_stella--solesmes_1934", None, ("Commune/C11.txt", "Hymnus Vespera")),
    ("te_lucis", "Te lucis ante terminum", T("Cada noche", "Every night", "Todas as noites"), T("Himno de Completas", "Compline hymn", "Hino de Completas"),
     "Psalterium/Feria/hy--te_lucis_ante_terminum_in_fer_et_fest_simpl--solesmes", None, (MINOR, "Hymnus Completorium")),
    ("creator_alme", "Creator alme siderum", T("Adviento", "Advent", "Advento"), T("Himno de Vísperas", "Vespers hymn", "Hino de Vésperas"),
     "Psalterium/Adventu/hy--creator_alme_siderum--solesmes", None, (MAJOR, "Hymnus Adv Vespera")),
    ("alma_redemptoris", "Alma Redemptoris Mater", T("Adviento y Navidad", "Advent and Christmas", "Advento e Natal"), T("Antífona de la Virgen, tono simple", "Antiphon of Our Lady, simple tone", "Antífona de Nossa Senhora, tom simples"),
     "Psalterium/Mariaant/an--alma_redemptoris_simple_tone--solesmes_1961.1", None, (MARIAN, "Advent")),
    ("a_solis_ortus", "A solis ortus cardine", T("Navidad", "Christmas", "Natal"), T("Himno de Laudes", "Lauds hymn", "Hino de Laudes"),
     "Tempora/Nativitatis/hy--a_solis_ortus_cardine--solesmes", None, ("Sancti/12-25.txt", "Hymnus Laudes")),
    ("ave_regina", "Ave Regina caelorum", T("Cuaresma", "Lent", "Quaresma"), T("Antífona de la Virgen, tono simple", "Antiphon of Our Lady, simple tone", "Antífona de Nossa Senhora, tom simples"),
     "Psalterium/Mariaant/an--ave_regina_caelorum_simple_tone--solesmes.1", None, (MARIAN, "Quadragesimae")),
    ("vexilla_regis", "Vexilla Regis", T("Pasión y Semana Santa", "Passiontide and Holy Week", "Paixão e Semana Santa"), T("Himno de Vísperas", "Vespers hymn", "Hino de Vésperas"),
     "Psalterium/Passionis/hy--vexilla_regis_tempus_passionis--solesmes", None, (MAJOR, "Hymnus Quad5 Vespera")),
    ("regina_caeli", "Regina caeli", T("Tiempo pascual", "Eastertide", "Tempo pascal"), T("Antífona de la Virgen, tono simple", "Antiphon of Our Lady, simple tone", "Antífona de Nossa Senhora, tom simples"),
     "Psalterium/Mariaant/an--regina_caeli_simple_tone--solesmes.1", None, (MARIAN, "Paschalis")),
]

def melody(name):
    head, body = (DO / f"Latin-gabc/chants/{name}.gabc").read_text(encoding="utf-8").split("%%")
    meta = dict(l.rstrip(";").split(":", 1) for l in head.splitlines() if ":" in l)
    body = re.sub(r"_?\^.*?\^_?(?=\s)", lambda m: "" if len(m[0]) > 8 else m[0], body, flags=re.S)       # rubrics
    body = re.sub(r"\(Z\)|\^", "", body)
    body = re.sub(r"<sp>'ae</sp>", "ǽ", body)
    body = re.sub(r"</?(?:sc|i|e|nlba)>|[{}]", "", body)
    # rhythmic signs: vertical and horizontal episemas, dots, and the placing of both
    body = re.sub(r"\(([^)]*)\)", lambda m: "(" + re.sub(r"\[[^\]]*\]|_\d*|['.]", "", m[1]) + ")", body)
    body = re.sub(r"([^\s()]*)\(\)", r"\1", body).replace("*", "")
    # one spelling for the whole book: the diphthongs joined, as the chant books print them
    for plain, joined in (("aé", "ǽ"), ("ae", "æ"), ("oe", "œ"), ("Ae", "Æ")): body = re.sub(plain + r"(?![^()]*\))", joined, body)
    body = re.sub(r"(In\([^)]*\))ten(\([^)]*\)de)", r"\1tén\2", body)
    clef, body = re.match(r"\s*\(([cf]\d)\)(.*)", body, re.S).groups()
    body = re.sub(r"\b\d\.\s*", "", body)
    body = re.sub(r"\s+([:;,])", r"\1", body)
    stanzas = [re.sub(r"\s+", " ", s).strip() for s in body.split("(::)")]
    stanzas = [s for s in stanzas if s]
    if "hy--" in name:
        assert re.match(r"\W*A\(\w+\)men", stanzas[-1]), stanzas[-1]
        amen = stanzas.pop()
        stanzas = [s + " (::)" for s in stanzas]; stanzas.append(amen + " (::)")
    else: stanzas = [" (::) ".join(stanzas) + " (::)"]
    return meta, clef, stanzas

def capitals(text):
    """«SAl(c)ve», «CRE(g)A(e')TOR(g)» → «Sal(c)ve», «Cre(g)a(e')tor(g)»: a printed initial takes the next letters with it."""
    first, rest = re.match(r"((?:[^\s()]+\([^)]*\))+)(.*)", text, re.S).groups()
    first = re.sub(r"(^|\))([^()]+)", lambda m: m[1] + m[2].lower(), first)
    return first[0].upper() + first[1:] + rest

SPELLING = {
    "es": {"tambien": "también", "Jesus": "Jesús", "oracion": "oración", "varon": "varón", "crímen": "crimen"},
    "pt": {"saiste": "saíste", "protector": "protetor", "prémio": "prêmio", "Baptista": "Batista", "Unigénito": "Unigênito", "dextra": "destra"},
}
LANGS = {"es": "Espanol", "en": "English", "pt": "Portugues"}
def translation(lang, file, section):
    text = (DO / LANGS[lang] / file).read_text(encoding="utf-8")
    body = re.search(r"^\[" + re.escape(section) + r"\][^\n]*\n(.*?)(?=^\[|\Z)", text, re.S | re.M)[1]
    body = re.sub(r"\{:.*?:\}|/:.*?:/", "", body)
    if file == MARIAN: body = re.split(r"^V\. ", body, flags=re.M)[0]
    lines, skip = [], 0
    for line in body.splitlines():
        line = line.strip()
        if line.startswith("!"): continue
        # the hymn's text changes with the season; ours is Passiontide's, as the melody chosen
        if line.startswith("(sed tempore Passionis"): lines.pop(); continue
        if line.startswith("(sed tempore Paschali"): skip = 1; continue
        if skip: skip = 0; continue
        assert not line.startswith(("(", "@", "$", "&")), line
        lines.append(re.sub(r"^(?:v\.|\*)\s*", "", line))
    # misprints of the source, and the spelling of Portuguese the app uses
    for wrong, right in SPELLING.get(lang, {}).items(): lines = [re.sub(rf"\b{wrong}\b", right, l) for l in lines]
    stanzas = [s.strip() for s in re.split(r"\n_\n|\n{2,}", "\n".join(lines).strip().strip("_").strip())]
    return [s for s in (re.sub(r"^_\n|\n_$|^_$", "", s).strip() for s in stanzas) if s]

pieces, metas = [], {}
for id, title, when, kind, file, keep, tr in PIECES:
    meta, clef, stanzas = melody(file)
    if keep: stanzas = stanzas[:-1][keep] + stanzas[-1:]
    if "hy--" in file: stanzas[-2:] = [stanzas[-2] + " " + stanzas[-1]]
    stanzas[0] = capitals(stanzas[0])
    pieces.append({"id": id, "clef": clef, "stanzas": stanzas}); metas[id] = (meta, clef)

with tempfile.NamedTemporaryFile("w", suffix=".json") as f:
    json.dump(pieces, f); f.flush()
    laid = json.loads(subprocess.run(["node", str(Path(__file__).with_name("layout.js")), sys.argv[2], f.name], check=True, capture_output=True, text=True).stdout)

names = list(laid["glyphs"])
own = json.loads(Path(__file__).with_name("translations.json").read_text(encoding="utf-8"))
chants = []
for (id, title, when, kind, file, keep, tr), done in zip(PIECES, laid["chants"]):
    meta, clef = metas[id]
    for stanza in done["stanzas"]:
        for u in stanza:
            if "g" in u: u["g"] = [[names.index(n), x, y] for n, x, y in u["g"]]
    item = {"id": id, "title": title, "when": when, "kind": kind, "mode": int(meta["mode"]), "clef": clef, "stanzas": done["stanzas"]}
    if tr:
        t = {l: translation(l, *tr) for l in LANGS}
        # one block per stanza of the melody, or a single block for an antiphon
        if len(done["stanzas"]) == 1: t = {l: ["\n".join(v)] for l, v in t.items()}
    else:
        t = {l: [own[id][l]] for l in LANGS}
        if id == "tantum_ergo":
            # the second stanza opens at the doxology
            t = {l: [v[0][:v[0].index(cut)].strip(), v[0][v[0].index(cut):]] for (l, v), cut in zip(t.items(), ("Al Padre y", "To the everlasting", "Ao eterno Pai"))}
    for l, v in t.items(): assert len(v) == len(done["stanzas"]), (id, l, len(v), len(done["stanzas"]))
    item["translation"] = [{l: t[l][i] for l in LANGS} for i in range(len(done["stanzas"]))]
    chants.append(item)
out = ROOT / "app/src/main/assets/chant/chants.json"
out.parent.mkdir(exist_ok=True)
out.write_text(json.dumps({"scale": laid["scale"], "names": names, "glyphs": list(laid["glyphs"].values()), "chants": chants}, ensure_ascii=False, separators=(",", ":")), encoding="utf-8")
print(out.stat().st_size, names)
for c in chants:
    print(c["id"], c["mode"], c["clef"], [sum(len(u.get("n", [])) for u in s) for s in c["stanzas"]], "|", "".join(u["t"] + ("-" if u["h"] else " ") if "t" in u else "/ " for u in c["stanzas"][0])[:400])
