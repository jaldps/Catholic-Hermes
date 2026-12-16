"""Extract inputs from Git; write day records without publishing prayer text."""
import base64
import csv
import io
import json
import subprocess
import sys
from collections import Counter
from functools import lru_cache

BASE = "376a53c8479bf85f1172293a3a60d498f6bdd520"
INVENTORY = "docs/tasks/novena-source-evidence/lot71-2026-12-12/residual-followup.csv"


@lru_cache(maxsize=None)
def read_git(path):
    return subprocess.check_output(["git", "show", f"{BASE}:{path}"])


rows = list(csv.DictReader(io.StringIO(read_git(INVENTORY).decode("utf-8-sig"))))
assert len({(row["file"], row["lang"]) for row in rows}) == len(rows) == 157
counts = Counter()
for row in rows + [{"file": "024.json", "lang": lang, "id": "novena-a-maria-desatanudos"} for lang in ("es", "en", "pt")]:
    file, lang = row["file"], row["lang"]
    novena = json.loads(read_git(f"app/src/main/assets/novenas/{file}"))
    for day in novena["days"]:
        body = day.get("prayer", {}).get(lang, "")
        encoded = base64.b64encode(body.encode("utf-8")).decode("ascii")
        print(file, row["id"], lang, day["dayNumber"], encoded, sep="\t")
        counts[file, lang] += 1
assert sum(counts.values()) == 2312
