"""Generate the proposed 238 asset from the pinned R2 tree.

Print the new JSON to stdout from the repository root. The Kotlin formulas
are the prayers already shipped by Catholic1.
"""
import json
import re
import subprocess

BASE = "fee2bfd7cbe6ce079650f4557c3fed9ae70d52f0"
LANGS = ("es", "en", "pt")
MARKERS = (
    "Rezar el Padrenuestro, el Avemaría y el Gloria al Padre.",
    "Pray the Our Father, Hail Mary and Glory Be.",
    "Rezar o Pai-Nosso, a Ave-Maria e o Glória ao Pai.",
)
NOTE_CHANGES = (
    ("se deben rezar, por sus nombres;", "se rezan en este orden y se muestran aquí completas;"),
    ("directs that they be prayed, by name;", "directs that they be prayed in this order and prints them here in full;"),
    ("devem ser rezadas, pelos nomes;", "rezam-se nessa ordem e são aqui apresentadas na íntegra;"),
)


def source(path):
    return subprocess.check_output(["git", "show", f"{BASE}:{path}"]).decode("utf-8")


def formulas():
    kotlin = source("app/src/main/java/com/example/ui/screens/RosaryScreen.kt")
    packs = []
    for name in ("ourFather", "hailMary", "gloryBe"):
        start = kotlin.index(f"private fun {name}(lang:")
        end = kotlin.index("\n)", start)
        literals = re.findall(r'"([^"\\]+)"', kotlin[start:end])
        assert len(literals) == 6, name
        packs.append([literals[i] + " " + literals[i + 3] for i in range(3)])
    return packs


def main():
    data = json.loads(source("app/src/main/assets/novenas/238.json"))
    prayers = formulas()
    assert [d["dayNumber"] for d in data["days"]] == list(range(1, 276))
    for day in data["days"]:
        for i, (lang, marker, (old, new)) in enumerate(zip(LANGS, MARKERS, NOTE_CHANGES)):
            body = day["prayer"][lang]
            assert day["meditation"][lang] == body
            p = body.split("\n\n")
            assert len(p) == 11 and p[6] == marker and p.count(marker) == 1
            full = "\n\n".join(p[:7] + [parts[i] for parts in prayers] + p[7:])
            day["prayer"][lang] = day["meditation"][lang] = full
            note = day["editorialNote"][lang]
            assert note.count(old) == 1
            day["editorialNote"][lang] = note.replace(old, new)
    print(json.dumps(data, ensure_ascii=False, separators=(",", ":")))


if __name__ == "__main__":
    main()
