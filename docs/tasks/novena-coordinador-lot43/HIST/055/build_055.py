# -*- coding: utf-8 -*-
# Genera 055-candidate.json. Uso: python3 -I build_055.py <r2_055.json> <salida.json>
import json, sys, os, hashlib
sys.dont_write_bytecode = True
here = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, here)
import build_055_data as D

LANGS = ("es", "en", "pt")

def day_text(lang, i):
    n = i + 1
    parts = [D.SIGN[lang]]
    if n == 1:
        parts += [D.RUBRIC_DAY1[lang], D.FIVE_GRACES[lang], D.ADVERTENCIAS[lang]]
    else:
        parts += [D.RUBRIC_DAYN[lang]]
    parts += [D.CONTRITION[lang], D.PLACID[lang], D.dedic(lang, i), D.DAILY[lang][i], D.PNAMGL_RUBRIC[lang]]
    if n == 1:
        parts += [D.GERTRUDE[lang]]
    h = D.PNAMGL_HEAD[lang]
    parts += [h[0] + "\n\n" + D.PN[lang], h[1] + "\n\n" + D.AM[lang], h[2] + "\n\n" + D.GL[lang]]
    parts += [D.ALLDAYS_RUBRIC[lang], D.ALLDAYS[lang], D.PAUSE_RUBRIC[lang], D.STEPHEN[lang], D.ANT_RUBRIC[lang]]
    for k in range(3):
        parts += [D.ANT_LAT[k], D.ANT_TRANS[lang][k]]
    if n == 9:
        parts += [D.END_RUBRIC[lang], D.HYMN[lang], D.gozos(lang), D.ANT_FINAL_LAT, D.ANT_FINAL_TRANS[lang]]
    parts += [D.SIGN[lang]]
    return "\n\n".join(parts)

def build():
    days = []
    for i in range(9):
        body = {l: day_text(l, i) for l in LANGS}
        theme = {
            "es": "Día %d: %s" % (i + 1, D.THEMES[i][0]),
            "en": "Day %d: %s" % (i + 1, D.THEMES[i][1]),
            "pt": "Dia %d: %s" % (i + 1, D.THEMES[i][2]),
        }
        days.append({
            "dayNumber": i + 1,
            "theme": theme,
            "scripture": "",
            "meditation": dict(body),
            "prayer": dict(body),
            "intentionGuidance": {"es": "", "en": "", "pt": ""},
            "editorialNote": dict(D.EDITORIAL),
            "editorialSourceUrls": {l: D.SOURCE_URL for l in LANGS},
            "editorialNoteBeforePrayerLanguages": ["pt"],
            "editorialSourceUrl": None,
        })
    return {"days": days}

def dumps(obj):
    return json.dumps(obj, ensure_ascii=False, separators=(",", ":")) + "\n"

if __name__ == "__main__":
    src, dst = sys.argv[1], sys.argv[2]
    r2 = json.load(open(src, encoding="utf-8"))
    # el formato debe reproducir byte a byte el vigente
    assert dumps(r2).encode("utf-8") == open(src, "rb").read(), "serializador no reproduce el vigente"
    out = build()
    with open(dst, "wb") as f:
        f.write(dumps(out).encode("utf-8"))
    print(hashlib.sha256(open(dst, "rb").read()).hexdigest())
