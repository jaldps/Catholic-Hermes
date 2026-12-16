#!/usr/bin/env python3
"""Fails when user-facing content carries traces of the editors' internal process.

The app shows notes, sources, histories and descriptions to the person praying. Words that
only make sense inside the editing workflow (agent names, task or fix ids, commit hashes,
dated review logs, batch numbers, file paths) must never reach those fields.

Fields the app never displays are skipped (chaplet `notes`, image-credit `note`).

Usage: python3 docs/tasks/tools/validate_no_internal_notes.py
Exit code 0 = clean.
"""
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[3]
ASSETS = ROOT / "app/src/main/assets"
DIRS = ["prayers", "chaplets", "devotions", "novenas", "orders", "saints"]

PATTERNS = [
    (re.compile(r"\b(?:Hermes|Codex|Claude Code|ChatGPT|Chaty)\b"), "agent or tool name"),
    (re.compile(r"\b(?:FIX|T|TASK)-\d+\b"), "task or fix id"),
    (re.compile(r"(?<!Wellcome )\b(?=[0-9a-f]*[a-f])(?=[0-9a-f]*\d)[0-9a-f]{7,40}\b"), "commit or blob hash"),
    (re.compile(r"\b(?:Revisi[oó]n|Revis[aã]o|Review)(?: interna| internal)? \d{4}-\d{2}-\d{2}\b"), "dated review log"),
    (re.compile(r"\b(?:Revisi[oó]n|Revis[aã]o) interna \d{1,2}-[IVXL]+-\d{4}\b"), "dated review log"),
    (re.compile(r"\bInternal review \d{1,2} \w+ \d{4}\b"), "dated review log"),
    (re.compile(r"\b(?:Lote|Lot) \d+\b"), "batch number"),
    (re.compile(r"\b\w+\.(?:kt|md|py)\b"), "source file name"),
    (re.compile(r"\b(?:pull request|GitHub)\b", re.I), "repository workflow"),
    (re.compile(r"(?:por decisi[oó]n editorial de|aportadas? por) Jose\b"), "editor's name"),
    (re.compile(r"\bRegistro previo\b"), "internal changelog"),
]

SKIP_KEYS = {"notes", "note"}
# Real names and titles that only look like a marker.
# Wellcome Collection catalogue numbers (b + 8 digits) are real library citations.
ALLOW = [re.compile(p) for p in (r"Claude Bernard", r"\bb\d{8}\b")]


def walk(node, path, out):
    if isinstance(node, dict):
        for k, v in node.items():
            if k in SKIP_KEYS:
                continue
            walk(v, f"{path}.{k}", out)
    elif isinstance(node, list):
        for i, v in enumerate(node):
            walk(v, f"{path}[{i}]", out)
    elif isinstance(node, str):
        text = node
        for a in ALLOW:
            text = a.sub("", text)
        if text.startswith(("http://", "https://")):
            return
        for pattern, label in PATTERNS:
            m = pattern.search(re.sub(r"https?://\S+", "", text))
            if m:
                out.append((path, label, m.group(0)))


def main() -> int:
    problems = []
    for d in DIRS:
        for f in sorted((ASSETS / d).rglob("*.json")):
            if f.name == "credits.json":
                continue
            data = json.loads(f.read_text(encoding="utf-8"))
            found = []
            walk(data, "", found)
            problems += [(f.relative_to(ASSETS), *x) for x in found]
    for f, path, label, hit in problems:
        print(f"ERROR {f}{path}: {label} «{hit}»")
    print(f"{len(problems)} problems")
    return 1 if problems else 0


if __name__ == "__main__":
    sys.exit(main())
