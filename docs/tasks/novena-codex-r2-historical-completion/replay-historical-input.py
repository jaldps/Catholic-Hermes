"""Read candidate assets for 077/104/176/178/195/213 and preserved R2 assets for 215/255."""
import base64
import json
from pathlib import Path
import subprocess
import sys

root = Path(sys.argv[1])
for file in ("077", "104", "176", "178", "195", "213", "215", "255"):
    if file in {"077", "104", "176", "178", "195", "213"}:
        raw = (root / (file + ".json")).read_bytes()
    else:
        raw = subprocess.check_output(["git", "show", f"fee2bfd7:app/src/main/assets/novenas/{file}.json"])
    for day in json.loads(raw)["days"]:
        for code, text in day["prayer"].items():
            print(file, code, day["dayNumber"], base64.b64encode(text.encode()).decode(), sep="\t")
