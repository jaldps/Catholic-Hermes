#!/usr/bin/env python3
"""Restore punctuation the scanner misread in the bundled Portuguese Bible.

Source of truth: page images of the 1956 Matos Soares edition (archive.org,
sagradasescriturasbibliasagradape.matossoares). Worn commas had been read as
full stops in the middle of a sentence. Every row of pt_misread_commas.tsv was
checked on the page and against the 1927-1950 edition. Rows are applied only
if the old text is there exactly once, so a second run changes nothing.

    python3 -I tools/bibles/fix_pt_misread_commas.py [--check]
"""
import json
import pathlib
import sys

HERE = pathlib.Path(__file__).resolve().parent
BIBLE = HERE.parents[1] / "app/src/main/assets/bible/bible_pt.json"
ROWS = HERE / "pt_misread_commas.tsv"


def main():
    bible = json.loads(BIBLE.read_text(encoding="utf-8"))
    done = pending = 0
    for line in ROWS.read_text(encoding="utf-8").splitlines()[1:]:
        ref, old, new = line.split("\t")
        book, chapter, verse = ref.split(".")
        verses = bible[book][chapter]
        text = verses[int(verse) - 1]
        if text.count(old) == 1:
            verses[int(verse) - 1] = text.replace(old, new)
            pending += 1
        elif text.count(new) == 1:
            done += 1
        else:
            sys.exit(f"{ref}: neither the old nor the new text is there once")
    if "--check" not in sys.argv and pending:
        BIBLE.write_text(json.dumps(bible, ensure_ascii=False, separators=(",", ":")), encoding="utf-8")
    print(f"already right {done}, {'to change' if '--check' in sys.argv else 'changed'} {pending}")


if __name__ == "__main__":
    main()
