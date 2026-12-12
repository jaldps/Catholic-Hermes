"""Build isolated, reviewable Android body assets from transcribed witnesses."""
import argparse
from copy import deepcopy
from hashlib import sha256
import json
from pathlib import Path
import subprocess

BASE = "fee2bfd7cbe6ce079650f4557c3fed9ae70d52f0"
LANGS = ("es", "en", "pt")
HERE = Path(__file__).resolve().parent
FRAMES = {
    "es": ("En el nombre del Padre, y del Hijo, y del Espíritu Santo.", "Amén.", "(menciona tu petición aquí…)"),
    "en": ("In the Name of the Father, and of the Son, and of the Holy Spirit.", "Amen.", "(mention request here…)"),
    "pt": ("Em nome do Pai, do Filho e do Espírito Santo.", "Amém.", "(mencione o pedido aqui…)"),
}


def build(code, witness):
    original = subprocess.check_output(["git", "show", f"{BASE}:app/src/main/assets/novenas/{code}.json"])
    baseline = json.loads(original)
    result = deepcopy(baseline)
    assert [d["dayNumber"] for d in result["days"]] == list(range(1, 10)), code
    for day in result["days"]:
        for lang in LANGS:
            cross, amen, petition = FRAMES[lang]
            paragraphs = witness["paragraphs"][lang]
            assert paragraphs and all(p.strip() for p in paragraphs)
            text = "\n\n".join([cross, amen, petition, *paragraphs, cross, amen])
            day["prayer"][lang] = day["meditation"][lang] = text
        day["editorialNote"] = witness["note"]
        day["editorialNoteBeforePrayer"] = True
        day["editorialSourceUrl"] = witness["source"]
        day["editorialSourceUrls"] = {lang: witness["source"] for lang in LANGS}
    assert result.keys() == baseline.keys()
    for old, new in zip(baseline["days"], result["days"]):
        for field in old.keys() - {"prayer", "meditation", "editorialNote", "editorialNoteBeforePrayer",
                                   "editorialSourceUrl", "editorialSourceUrls"}:
            assert old[field] == new[field], (code, field)
    return (json.dumps(result, ensure_ascii=False, separators=(",", ":")) + "\n").encode()


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--output", type=Path, required=True)
    parser.add_argument("--verify", action="store_true")
    args = parser.parse_args()
    witnesses = json.loads((HERE / "historical-texts.json").read_text(encoding="utf-8"))
    for code, witness in witnesses.items():
        path = args.output / f"{code}.json"
        body = build(code, witness)
        if args.verify:
            assert path.read_bytes() == body, path
        else:
            path.write_bytes(body)
        print(code, sha256(body).hexdigest(), "9 days, 27 language-days")


if __name__ == "__main__":
    main()
