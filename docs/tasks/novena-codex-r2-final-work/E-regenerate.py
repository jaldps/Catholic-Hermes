"""Produce an index from a pinned Git revision while preserving old evidence."""
import argparse
import csv
from collections import Counter
import hashlib
import io
import json
import subprocess
import sys

ASSETS = "app/src/main/assets/novenas/"
TASKS = "docs/tasks/"
EVIDENCE = TASKS + "novena-source-evidence/"
LANGUAGES = ("es", "en", "pt")
EXCLUDED = {"012", "262", "263", "267", "268", "269", "271", "276"}


def git(*args):
    return subprocess.check_output(["git", *args])


def require(condition, message):
    if not condition:
        raise ValueError(message)


def unique(rows, key):
    result = {}
    for row in rows:
        k = key(row)
        require(k not in result, f"Duplicate {k}")
        result[k] = row
    return result


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("ref", help="Git revision to validate")
    args = parser.parse_args()
    ref = git("rev-parse", "--verify", f"{args.ref}^{{commit}}").decode().strip()

    def blob(path):
        return git("show", f"{ref}:{path}")

    def records(path):
        return list(csv.DictReader(io.StringIO(blob(path).decode("utf-8-sig"))))

    snapshot = records(EVIDENCE + "r2-closeout-index-2026-12-12/entry-index.csv")
    catalog = unique(json.loads(blob(ASSETS + "index.json")), lambda r: r["bodyFile"])
    fixture = unique(json.loads(blob("app/src/test/resources/novena-body-hashes.json")), lambda r: r["file"])
    matrix = unique(records(TASKS + "NOVENA-PHASE2-SOURCE-MATRIX.csv"), lambda r: (r["archivo"], r["idioma"]))
    require(len(catalog) == len(fixture) == len(snapshot) == 264, "Historical catalog/fixture/snapshot")
    require(catalog.keys() == fixture.keys() == {r["archivo"] for r in snapshot}, "Historical index keys")
    require(len(matrix) == 792 and matrix.keys() == {(f, l) for f in catalog for l in LANGUAGES}, "Matrix keys")
    decisions = records(EVIDENCE + "r2-consolidation-2026-12-12/documentary-auxiliary/current-32-decisions.csv")
    unique(decisions, lambda r: (r["file"], r["lang"]))
    require(Counter(r["origin"] for r in decisions) == {"original_omission": 13,
            "later_documented_omission": 5, "linked_abbreviated_form": 14}, "Documentary reservation partition")
    require(all(r["permission"] == "no_inspeccionado" and r["certification"] == "no_certificado"
                for r in decisions), "Historical evidence changed")
    credited = records(EVIDENCE + "lot68-2026-12-12/duration-coverage.csv")
    verified = Counter()
    reserved = set()
    for row in unique(credited, lambda r: (r["file"], r["lang"])).values():
        require(row["id"] == catalog[row["file"]]["id"], "Coverage ID")
        require(int(row["actual_days"]) == len(catalog[row["file"]]["dayNumbers"]),
                f"Coverage duration: {row['file']} {row['lang']}")
        if row["status"] == "verified":
            verified[row["duration"]] += 1
            verified["days_" + row["duration"]] += int(row["actual_days"])
        elif row["status"] == "reserved":
            require(int(row["actual_days"]) == 275, "Reserved duration")
            reserved.add((row["file"], row["lang"]))
        elif row["status"] not in {"outside_counter_inventory", "contextual_link_verified"}:
            raise ValueError(f"Unrecognized coverage status: {row['status']}")
    require(verified == {"ordinary": 591, "days_ordinary": 5319, "special": 18, "days_special": 1302}, str(verified))
    require(reserved == {("238.json", "en"), ("238.json", "pt")}, str(reserved))
    provenance_rows = []
    for path in git("ls-tree", "-r", "--name-only", ref, ASSETS + "provenance").decode().splitlines():
        provenance_rows.extend(json.loads(blob(path)))
    provenance = unique(provenance_rows, lambda r: r["id"])
    require(provenance.keys() <= {r["id"] for r in catalog.values()}, "Unknown provenance ID")
    historical_days = 0
    changed = []
    for row in snapshot:
        file = row["archivo"]
        entry = catalog[file]
        body = blob(ASSETS + file)
        days = json.loads(body)["days"]
        ids = [d["dayNumber"] for d in days]
        require(ids == entry["dayNumbers"], f"Day numbers: {file}")
        require(row["id"] == entry["id"] and int(row["jornadas_historicas"]) == len(days), f"Historical identity: {file}")
        require((row["alcance"] != "R2") == (file[:3] in EXCLUDED), f"Exclusion: {file}")
        historical_days += len(days)
        sha = hashlib.sha256(body).hexdigest()
        require(fixture[file]["sha256"] == sha, f"Fixture mismatch: {file}")
        if row["sha256_matriz"] != sha:
            changed.append(file)
        for language in LANGUAGES:
            m = matrix[file, language]
            texts = [d["prayer"].get(language, "").strip() for d in days]
            stats = len(days), sum(bool(t) for t in texts), len(set(texts) - {""})
            require(m["id"] == entry["id"] and m["titulo"] == entry["title"][language], f"Identity/title mismatch: {file} {language}")
            require(tuple(int(m[k]) for k in ("jornadas", "prayer_no_vacios", "prayer_distintos")) == stats,
                    f"Body counts mismatch: {file} {language}")
            require(m["sha256_candidato"] == sha, f"Matrix hash: {file} {language}")
            row["estado_" + language] = m["estado_trabajo"]
            row["accion_" + language] = m["accion_siguiente"]
        if file == "232.json":
            require(len(days) == 144 and "editorial_suspended" in entry["tags"], "232 suspension")
            require(all(not any(day["prayer"].values()) for day in days), "232 historical body")
        if file == "143.json":
            require("editorial_suspended" not in entry["tags"], "143 active")
        row["titulo_es"] = entry["title"]["es"]
        row["sha256_matriz"] = sha
        row["git_ref"] = ref
        row["estado_procedencia_actual"] = provenance.get(entry["id"], {}).get("status", "")
    require(historical_days == 3224, f"Historical day count: {historical_days}")
    fields = tuple(snapshot[0])
    writer = csv.DictWriter(sys.stdout, fields, lineterminator="\n")
    writer.writeheader()
    writer.writerows(snapshot)
    print(f"{ref}: {len(snapshot)} entries, {historical_days} days, {len(matrix)} matrix rows, {len(provenance)} provenance IDs, {len(changed)} body hashes advanced: {changed}", file=sys.stderr)


if __name__ == "__main__":
    main()
