#!/usr/bin/env python3
"""Verify the Catechism link-only distribution offline.

FIX-5 retired the former HTML importer and generated Kotlin corpus.
No network access, downloading, extraction or corpus generation is supported.
Historical source hashes and paragraph mappings remain in the provenance file.
"""
from __future__ import annotations

import argparse
import json
from pathlib import Path
from urllib.parse import urlsplit

REPO = Path(__file__).resolve().parents[2]
DATA = REPO / "app/src/main/java/com/example/data/repository"
MODELS = REPO / "app/src/main/java/com/example/data/models"
PROVENANCE = REPO / "docs/content/catechism-provenance.json"
ASSETS = REPO / "app/src/main/assets/catechism"
LANGS = ("es", "en", "pt")
TOTAL = 2865


def require(condition, message):
    if not condition:
        raise ValueError(message)


def official_url(url):
    parsed = urlsplit(url)
    return (
        parsed.scheme == "https"
        and parsed.hostname == "www.vatican.va"
        and parsed.username is None
        and parsed.password is None
        and parsed.port in (None, 443)
        and parsed.path.startswith("/")
        and not parsed.fragment
    )


def verify():
    provenance = json.loads(PROVENANCE.read_text(encoding="utf-8"))
    distribution = provenance["distribution"]
    require(distribution["mode"] == "official-links-only", "Not a link-only distribution")
    require(distribution["bundledText"] is False, "Catechism text distribution enabled")
    require(distribution["bundledCompendiumText"] is False, "Compendium text distribution enabled")
    require(not list(DATA.glob("CatechismFullData*.kt")), "Retired Catechism corpus exists")
    for path in (DATA / "CatechismData.kt", DATA / "CatechismCompendiumData.kt",
                 MODELS / "CatechismModels.kt"):
        require(not path.exists(), f"Retired Catechism data exists: {path}")

    source_pages = json.loads((ASSETS / "source-pages.json").read_text(encoding="utf-8"))
    pages = source_pages["pages"]
    require(set(pages) == set(LANGS), "Incorrect source-page languages")
    expected_counts = {"es": 107, "en": 368, "pt": 27}
    for lang in LANGS:
        # Compare each numeric mapping with the reviewed source-page provenance.
        expected = {}
        for source in provenance["sources"]:
            if source["language"] != lang:
                continue
            for number in source["paragraphs"]:
                require(number not in expected, f"Duplicate provenance paragraph {lang}/{number}")
                expected[number] = source["url"]
        require(set(expected) == set(range(1, TOTAL + 1)), f"Provenance coverage {lang}")
        require(len(pages[lang]) == expected_counts[lang], f"Page count {lang}")
        next_number = 1
        urls = set()
        for page in pages[lang]:
            require(set(page) == {"from", "to", "url"}, f"Unexpected page fields {lang}")
            start, end, url = page["from"], page["to"], page["url"]
            require(start == next_number and start <= end <= TOTAL, f"Gap or overlap {lang}/{start}")
            require(official_url(url) and url not in urls, f"Invalid or repeated page URL {lang}")
            urls.add(url)
            require(all(expected[n] == url for n in range(start, end + 1)),
                    f"Source mapping drift {lang}/{start}")
            next_number = end + 1
        require(next_number == TOTAL + 1, f"Incomplete page coverage {lang}")

    tree = json.loads((ASSETS / "structure.json").read_text(encoding="utf-8"))
    ids = set()

    def check_node(node, parent_range):
        require(set(node) == {"id", "kind", "title", "range", "children"},
                f"Unexpected index fields: {node.get('id')}")
        require(node["id"] not in ids, f"Duplicate index id {node['id']}")
        ids.add(node["id"])
        first, last = node["range"]
        require(parent_range[0] <= first <= last <= parent_range[1],
                f"Invalid index range: {node['id']}")
        require(set(node["title"]) == set(LANGS) and
                all(isinstance(v, str) and v.strip() for v in node["title"].values()),
                f"Missing index title: {node['id']}")
        prior = first - 1
        for child in node["children"]:
            require(child["range"][0] > prior, f"Overlapping children: {node['id']}")
            check_node(child, (first, last))
            prior = child["range"][1]

    next_number = 1
    for node in tree["nodes"]:
        require(node["range"][0] == next_number, f"Root range gap: {node['id']}")
        check_node(node, (1, TOTAL))
        next_number = node["range"][1] + 1
    require(next_number == TOTAL + 1, "Incomplete index coverage")
    print("PASS: link-only Catechism; 2,865 paragraph mappings in ES/EN/PT; structural index; no retired corpus sources.")

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--verify", action="store_true", help="Verify link metadata offline (default)")
    parser.add_argument("--rebuild", action="store_true", help="Retired: rebuilding the corpus is disabled")
    parser.add_argument("--cache", type=Path, help=argparse.SUPPRESS)
    args = parser.parse_args()
    if args.rebuild:
        parser.error("The Catechism corpus importer is retired; the app links to vatican.va only.")
    verify()


if __name__ == "__main__":
    main()
