"""Builds app/src/main/assets/prayers/latin.json: the Latin shown beside a prayer.

Usage: python3 -I tools/latin/build.py <divinum-officium checkout>/web/www
Texts already in the app (extra*.json, «… · latín») are reused as they are. The rest is copied from Divinum Officium
(MIT, commit 5b0a9d04). Nothing is written by hand: a prayer without a Latin text in those sources gets none.
"""
import json, re, sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
PRAYERS = ROOT / "app/src/main/assets/prayers"
DO = Path(sys.argv[1])
extras = {p["id"]: p for f in ("extra", "extra-b") for p in json.loads((PRAYERS / f"{f}.json").read_text())}

def section(file, name):
    text = (DO / file).read_text(encoding="utf-8")
    m = re.search(r"^\[" + re.escape(name) + r"\]\n(.*?)(?=^\[|\Z)", text, re.S | re.M)
    assert m, (file, name)
    return m[1]

def clean(raw):
    raw = re.split(r"^\(sed rubrica", raw, flags=re.M)[0] if "[Te Deum]" not in raw else raw
    raw = re.sub(r"/:.*?:/\s*~?", "", raw)
    raw = re.sub(r"\{:.*?:\}", "", raw)
    raw = re.sub(r"\(.*?\)", "", raw)
    lines = []
    for line in raw.splitlines():
        line = line.strip()
        if line.startswith(("!", "$", "&", "@")): continue
        if line == "_": line = ""
        line = re.sub(r"^v\. ", "", line)
        line = re.sub(r"^([VR])\. ", r"\1/ ", line)
        line = re.sub(r"\s*[*+]+\s*", " ", line).strip()
        lines.append(line)
    text = re.sub(r"\n{3,}", "\n\n", "\n".join(lines)).strip()
    return re.sub(r"  +", " ", text)

def canticle(n):
    lines = (DO / f"horas/Latin/Psalterium/Psalmorum/Psalm{n}.txt").read_text(encoding="utf-8").splitlines()
    return "\n".join(re.sub(r"\s*[*+]+\s*", " ", re.sub(r"^\d+:\d+\s*", "", l)).strip().replace("  ", " ") for l in lines if re.match(r"\d+:", l))

COMMON = "horas/Latin/Psalterium/Common/Prayers.txt"
MARIAN = "horas/Latin/Psalterium/Mariaant.txt"
def dominum(kind): return "\n" + clean(section(COMMON, kind)).replace("r. ", "").replace("R/ Amen.", "Amen.").replace("\n", " ")

out = {}
def add(id, text, source, split=None):
    """[split] opens the part everyone answers, as in the prayer's vernacular text."""
    assert text and id not in out, id
    assert not re.search(r"[*+@$~{}]|/:|:/|\brubrica\b", text), (id, text)
    entry = {"id": id, "latin": text, "source": source}
    if split:
        assert text.count(split) == 1, (id, split)
        i = text.index(split)
        entry["latin"], entry["response"] = text[:i].strip(), text[i:].strip()
    out[id] = entry

def app(id, key, split=None): add(id, extras[key]["leaderText"]["es"], "app:" + key, split)
def do(id, text, file, split=None): add(id, text, "do:" + file, split)

# ---- already in the app
app("our_father", "pater_noster_latin", "Panem nostrum")
app("hail_mary", "ave_maria_latin", "Sancta Maria")
app("glory_be", "gloria_patri_latin", "Sicut erat")
app("creed", "symbolum_apostolorum_latin", "Credo in Spiritum")
app("sign_of_the_cross", "signum_crucis_latin")
app("signarse", "signum_crucis_latin")
app("salve_regina", "salve_regina_latin", "Eia ergo")
app("regina_caeli", "regina_caeli_latin")
app("sub_tuum_praesidium", "sub_tuum_latin")
app("st_michael", "sancte_michael_latin", "Imperet illi")
app("memorare", "memorare_latin", "Ego tali")
app("anima_christi", "anima_christi_latin", "O bone Iesu")
app("guardian_angel", "angele_dei_latin")
app("grace_before_meals", "benedic_domine_latin")

# ---- Divinum Officium
do("eternal_rest", re.sub(r"[VR]/ ", "", "\n".join(clean(section(COMMON, n)) for n in ("Requiem", "Requiescant", "Fidelium animae")))
   .replace("\nAmen.", " Amen."), COMMON, "Fidélium")
do("persignarse", re.search(r"^(Per signum Crucis.*?)(?:;;.*)?$", (DO / "horas/Latin/Sancti/09-14.txt").read_text(encoding="utf-8"), re.M)[1].replace(" * ", " ")
   + " " + extras["signum_crucis_latin"]["leaderText"]["es"], "horas/Latin/Sancti/09-14.txt")

advent = section(MARIAN, "Advent")
parts = clean(advent).split("\n\n")
ave = "Ave María…"
christmas = (DO / "horas/Latin/Sancti/12-25.txt").read_text(encoding="utf-8")
assert "Verbum caro factum est, * Et habitávit in nobis." in christmas
ecce = re.search(r"V\. (Ecce ancílla Dómini\.)\nR\. (Fiat mihi secúndum verbum tuum\.)", (DO / COMMON).read_text(encoding="utf-8"))
post = clean(section(MARIAN, "Postpentecost")).split("\n\n")
grace = next(p for p in parts if p.startswith("Grátiam tuam"))
do("angelus", "\n\n".join([
    parts[1] + "\n" + ave, f"V/ {ecce[1]}\nR/ {ecce[2]}\n{ave}",
    "V/ Verbum caro factum est.\nR/ Et habitávit in nobis.\n" + ave,
    post[1], "Orémus. " + grace]), MARIAN, "Orémus.")
do("alma_missionum", parts[0], MARIAN)
lent = clean(section(MARIAN, "Quadragesimae")).split("\n\n")
do("ave_regina_caelorum", lent[0] + "\n\n" + lent[1], MARIAN, "Gaude, Virgo")

te = section(COMMON, "Te Deum")
te = re.sub(r"\(sed rubrica[^\n]*\)\n[^\n]*\n|/:\(Sequens versus[^\n]*\n", "", te)
do("te_deum", clean(te.replace("(Fit reverentia)", "")), COMMON)
do("magnificat", canticle(232), "horas/Latin/Psalterium/Psalmorum/Psalm232.txt")
do("canticle_of_zechariah", canticle(231), "horas/Latin/Psalterium/Psalmorum/Psalm231.txt")
do("canticle_of_simeon", canticle(233), "horas/Latin/Psalterium/Psalmorum/Psalm233.txt")

MINOR = "horas/Latin/Psalterium/Special/Minor Special.txt"
veni = clean(section(MINOR, "Hymnus Pasc7 Tertia")).split("\n\n")
# The hymn's own doxology there is the Easter one. The prayer ends with the common one, from Prime.
PRIME = "horas/Latin/Psalterium/Special/Prima Special.txt"
doxology = re.search(r"Deo Patri sit glória,\nEjúsque soli Fílio,\n[^\n]*\n[^\n]*", (DO / PRIME).read_text(encoding="utf-8"))[0]
do("veni_creator_spiritus", "\n\n".join(veni[:6]) + "\n\n" + doxology + "\nAmen.", MINOR, "Deo Patri")
CORPUS = "horas/Latin/Tempora/Pent01-4.txt"
corpus = (DO / CORPUS).read_text(encoding="utf-8")
def stanzas(start, end):
    i = corpus.index(start); return clean(corpus[i:corpus.index(end, i) + len(end)])
do("panis_angelicus", stanzas("Panis angélicus", "Amen."), CORPUS)
do("o_salutaris_hostia", stanzas("O salutáris hóstia", "Amen."), CORPUS)
do("o_sacrum_convivium", re.search(r"^(O sacrum convívium.*)$", corpus, re.M)[1].replace(" * ", " ") + "\n" +
   clean(re.search(r"^V\. Panem de cælo præstitísti eis.*\n.*$", corpus, re.M)[0]), CORPUS, "V/ Panem")
do("ave_maris_stella", clean(section("horas/Latin/Commune/C11.txt", "Hymnus Vespera")), "horas/Latin/Commune/C11.txt")

NOVUS = "missa/Latin/Ordo/OrdoN.txt"
novus = (DO / NOVUS).read_text(encoding="utf-8")
do("nicene_creed", clean(re.search(r"^(Credo in unum Deum.*)$", novus, re.M)[1]), NOVUS, "Et in Spíritum")
do("confiteor", clean(re.search(r"^O\. (Confíteor Deo.*)$", novus, re.M)[1]), NOVUS)
PENT = "missa/Latin/Tempora/Pasc7-0.txt"
sequence = clean(section(PENT, "Sequentia"))
do("come_holy_spirit", sequence, PENT); do("veni_sancte_spiritus_sequence", sequence, PENT)
SORROWS = "missa/Latin/Sancti/09-15.txt"
# Slips of the source's typing: a line broken a word too late, a missing accent and two full stops inside a sentence.
stabat = clean(section(SORROWS, "Sequentia")).replace("dulcem\nNatum Moriéndo", "dulcem Natum\nMoriéndo").replace("Crucifixi fige", "Crucifíxi fige")\
    .replace("præclára.\n", "præclára,\n").replace("exíre.\n", "exíre,\n").replace(" Allelúja.", "")
do("stabat_mater", stabat, SORROWS)
do("christmas_prayer", clean(section("missa/Latin/Sancti/12-25m1.txt", "Oratio")) + dominum("Qui tecum"), "missa/Latin/Sancti/12-25m1.txt")
do("easter_prayer", clean(section("missa/Latin/Tempora/Pasc0-0.txt", "Oratio")) + dominum("Per eumdem"), "missa/Latin/Tempora/Pasc0-0.txt")

# ---- the Rosary's own closing
do("rosary_versicle", re.sub(r"^V/ ", "", post[1]).replace("\nR/ ", "\n"), MARIAN, "Ut digni")
do("rosary_collect", "Orémus. " + clean(section("horas/Latin/Sancti/10-07.txt", "Oratio")) + " " + clean(section(COMMON, "Per eumdem Christum")) + "\nAmen.",
   "horas/Latin/Sancti/10-07.txt", "Amen.")

path = PRAYERS / "latin.json"
path.write_text("[\n" + ",\n".join(json.dumps(e, ensure_ascii=False) for e in out.values()) + "\n]\n", encoding="utf-8")
print(len(out), "prayers")
