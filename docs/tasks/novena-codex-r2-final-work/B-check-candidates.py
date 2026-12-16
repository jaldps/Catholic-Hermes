"""Check the proposed editorial replacements against the exact Git base in memory."""
import copy
import hashlib
import json
from pathlib import Path
import subprocess
import sys

proposal = json.loads(Path(__file__).with_name("B-candidates.json").read_text(encoding="utf-8"))
ref = sys.argv[1] if len(sys.argv) == 2 else proposal["base"]
for file, group in proposal["files"].items():
    raw = subprocess.check_output(["git", "show", f"{ref}:app/src/main/assets/novenas/{file}"])
    assert hashlib.sha256(raw).hexdigest() == group["sha256"], file
    source = json.loads(raw)
    candidate = copy.deepcopy(source)
    for edit in group["edits"]:
        if file == "index.json":
            nodes = [item for item in candidate if item["bodyFile"] == edit["entry"]]
        else:
            nodes = [day for day in candidate["days"] if day["dayNumber"] in edit["days"]]
            assert len(nodes) == len(edit["days"])
        for node in nodes:
            for field in edit["fields"]:
                language = edit["language"]
                before, after = edit["before"], edit["after"]
                text = node[field][language]
                assert text.count(before) == 1 and after not in text, (file, field, edit.get("days"))
                node[field][language] = text.replace(before, after, 1)
    for edit in reversed(group["edits"]):
        if file == "index.json":
            nodes = [item for item in candidate if item["bodyFile"] == edit["entry"]]
        else:
            nodes = [day for day in candidate["days"] if day["dayNumber"] in edit["days"]]
        for node in nodes:
            for field in edit["fields"]:
                lang = edit["language"]
                node[field][lang] = node[field][lang].replace(edit["after"], edit["before"], 1)
    assert candidate == source, file
    print(f"{file}: {len(group['edits'])} anchors, positive checks and exact semantic reversal")
