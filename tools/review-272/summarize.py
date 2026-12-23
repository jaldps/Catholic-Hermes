"""Prints a Markdown summary of JUnit XML results and writes summary.json into the output folder."""
import glob, json, os, sys, xml.etree.ElementTree as ET
root, out, part = sys.argv[1], sys.argv[2], sys.argv[3]
rows, failed = [], []
for f in sorted(glob.glob(os.path.join(out, part, '**', '*.xml'), recursive=True)):
    try:
        s = ET.parse(f).getroot()
    except ET.ParseError:
        continue
    rows.append(dict(cls=s.get('name'), tests=int(s.get('tests', 0)), failures=int(s.get('failures', 0)),
                     errors=int(s.get('errors', 0)), skipped=int(s.get('skipped', 0)), time=float(s.get('time', 0) or 0),
                     file=os.path.relpath(f, out)))
    for c in s.iter('testcase'):
        for bad in list(c.findall('failure')) + list(c.findall('error')):
            failed.append(dict(cls=s.get('name'), test=c.get('name'), message=(bad.get('message') or '')[:600]))
tot = {k: sum(r[k] for r in rows) for k in ('tests', 'failures', 'errors', 'skipped')}
json.dump(dict(part=part, totals=tot, classes=rows, failed=failed), open(os.path.join(out, part, 'summary.json'), 'w'), indent=1)
print(f"## {part}: {tot['tests']} tests, {tot['failures']} failures, {tot['errors']} errors, {tot['skipped']} skipped\n")
print('| Class | Tests | F | E | S | s |\n|---|---|---|---|---|---|')
for r in rows:
    print(f"| {r['cls']} | {r['tests']} | {r['failures']} | {r['errors']} | {r['skipped']} | {r['time']:.1f} |")
for f in failed:
    print(f"\n- FAILED {f['cls']}.{f['test']}: {f['message'][:300]}")
