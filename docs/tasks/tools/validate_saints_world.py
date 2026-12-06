#!/usr/bin/env python3
"""Validate a 'Santos del mundo' file (docs/tasks/SAINTS-WORLD-PLAN.md).

Usage:
  python3 docs/tasks/tools/validate_saints_world.py app/src/main/assets/saints/saints-world-americas.json [--partial]
"""
import glob, json, os, re, sys, unicodedata

LANGS = ["es", "en", "pt"]
KEYS = ["key", "name", "region", "country", "month", "day", "observance", "canonized", "bio", "patronages", "quote", "sources"]
REGIONS = {"americas", "brazil", "asia", "africa", "oceania", "europe"}
BANNED = [r"nunca falla", r"never fails", r"nunca falha", r"wikipedia\.org"]
ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", "..", ".."))


def words(s): return len(re.findall(r"\w+", s))


def norm(s):
    s = unicodedata.normalize("NFKD", s).encode("ascii", "ignore").decode().lower()
    return re.sub(r"[^a-z ]", " ", s)


def calendar_names():
    """Names already in the General Roman Calendar files, to catch repeats."""
    names = set()
    for f in glob.glob(os.path.join(ROOT, "app/src/main/assets/saints/saints-q*.json")):
        for e in json.load(open(f, encoding="utf-8")):
            names.add(e["key"].replace("_", " "))
    return names


def tri(v): return isinstance(v, dict) and set(v) == set(LANGS) and all(isinstance(v[l], str) and v[l].strip() for l in LANGS)


def main():
    if len(sys.argv) < 2: sys.exit(__doc__)
    partial = "--partial" in sys.argv
    data = json.load(open(sys.argv[1], encoding="utf-8"))
    errors, warns = [], []
    if not isinstance(data, list) or not data: sys.exit("file must be a non-empty JSON list")
    seen = set()
    known = calendar_names()
    for e in data:
        k = e.get("key", "?")
        # Optional "alsoOn" (other days the same page is listed under «También hoy») goes right after "day".
        keys_ok = list(e.keys()) == KEYS or list(e.keys()) == KEYS[:6] + ["alsoOn"] + KEYS[6:]
        if not keys_ok: errors.append(f"{k}: keys must be exactly {KEYS} in that order (optional alsoOn after day)")
        if "alsoOn" in e:
            a = e["alsoOn"]
            if not (isinstance(a, list) and a and all(isinstance(x, dict) and set(x) == {"month", "day"} and isinstance(x["month"], int)
                    and 1 <= x["month"] <= 12 and isinstance(x["day"], int) and 1 <= x["day"] <= 31 for x in a)):
                errors.append(f"{k}.alsoOn: non-empty list of {{month, day}}")
            elif any((x["month"], x["day"]) == (e.get("month"), e.get("day")) for x in a) or len({(x["month"], x["day"]) for x in a}) != len(a):
                errors.append(f"{k}.alsoOn: dates must differ from month/day and from each other")
        if not re.fullmatch(r"w_[a-z0-9_]+", str(k)): errors.append(f"{k}: key must match w_[a-z0-9_]+")
        if k in seen: errors.append(f"{k}: duplicate key")
        seen.add(k)
        for f in ("name", "country", "observance"):
            if not tri(e.get(f)): errors.append(f"{k}.{f}: es/en/pt non-empty strings")
        if tri(e.get("name")):
            n = norm(e["name"]["en"]).split()
            for cal in known:
                c = cal.split()
                if len(n) >= 2 and all(w in c for w in n[-2:]): warns.append(f"{k}: name looks like calendar entry '{cal}' — check it is not a repeat")
        if e.get("region") not in REGIONS: errors.append(f"{k}.region: one of {sorted(REGIONS)}")
        m, d = e.get("month"), e.get("day")
        if not (isinstance(m, int) and 1 <= m <= 12 and isinstance(d, int) and 1 <= d <= 31): errors.append(f"{k}: month/day")
        c = e.get("canonized")
        if not isinstance(c, dict) or set(c) != {"year", "pope", "source"}: errors.append(f"{k}.canonized: {{year, pope, source}}")
        else:
            if not (isinstance(c["year"], int) and 1588 <= c["year"] <= 2026): errors.append(f"{k}.canonized.year")
            if "vatican.va" not in str(c["source"]) and "vaticannews.va" not in str(c["source"]): warns.append(f"{k}.canonized.source: prefer the vatican.va homily or decree")
        bio = e.get("bio")
        if not tri(bio): errors.append(f"{k}.bio: es/en/pt required")
        else:
            for l in LANGS:
                if not 100 <= words(bio[l]) <= 240: warns.append(f"{k}.bio.{l}: {words(bio[l])} words (target 120-200)")
                for b in BANNED:
                    if re.search(b, bio[l], re.I): errors.append(f"{k}.bio.{l}: banned pattern /{b}/")
            if len({bio[l].strip() for l in LANGS}) < 3: warns.append(f"{k}.bio: identical text in two languages")
        p = e.get("patronages")
        if not isinstance(p, dict) or set(p) != set(LANGS) or not all(isinstance(p[l], list) for l in LANGS): errors.append(f"{k}.patronages: object with es/en/pt lists")
        elif len({len(p[l]) for l in LANGS}) > 1: errors.append(f"{k}.patronages: different number of items per language")
        q = e.get("quote")
        if q is not None:
            if not isinstance(q, dict) or set(q) != {"text", "source"} or not tri(q.get("text")): errors.append(f"{k}.quote: null or {{text:{{es,en,pt}}, source}}")
            elif not re.search(r"\d|[IVXL]+", str(q["source"])): errors.append(f"{k}.quote.source: needs work and exact place")
        s = e.get("sources")
        if not isinstance(s, list) or not 2 <= len(s) <= 5 or not all(isinstance(x, str) and x.strip() for x in s): errors.append(f"{k}.sources: 2-5 strings")
        elif all("wikipedia" in x.lower() for x in s): errors.append(f"{k}.sources: Wikipedia cannot be the only source")
    if partial: warns.append(f"partial delivery: {len(data)} entries")
    for w in warns: print("WARN ", w)
    for x in errors: print("ERROR", x)
    print(f"{len(data)} entries, {len(errors)} errors, {len(warns)} warnings")
    sys.exit(1 if errors else 0)


if __name__ == "__main__":
    main()
