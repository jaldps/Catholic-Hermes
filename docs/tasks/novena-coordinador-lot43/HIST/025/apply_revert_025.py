#!/usr/bin/env python3
# Apply / revert / check the historical candidate for novena 025 against an R2 checkout.
# Run with:  python3 -I apply_revert_025.py check|apply|revert --target <path>/app/src/main/assets/novenas/025.json
# Reads  025-r2-original.json  and  025-candidate.json  from the same folder as this script.
# Only the target file is written. apply requires the target to equal the R2 original (parsed JSON);
# revert requires it to equal the candidate (parsed JSON) and restores the R2 original BYTES.
import hashlib, json, os, sys
HERE = os.path.dirname(os.path.abspath(__file__))
ORIG_SHA256 = "43b56b7eb56be9c828fb88c520e89f40fbeaff29658ac993376459118a50f3ac"      # sha256 of 025-r2-original.json (exact bytes of R2 fee2bfd7)
CAND_SHA256 = "2bbfe2c318709fb3c7623baf8f5ef16af253264dfebd37da9e3a574184909b01"      # sha256 of 025-candidate.json (2-space pretty form, LF)
WRITE_SHA256 = "ff135a34cdd91a8dfb0d22ba3dd771d270dcee1294e8334df31798597c155e4e"    # sha256 of the compact bytes that apply writes (R2 serialisation style)

def sha(b): return hashlib.sha256(b).hexdigest()
def read(p):
    with open(p, 'rb') as f: return f.read()
def canon(b): return json.dumps(json.loads(b), sort_keys=True, ensure_ascii=False)

def main(argv):
    if len(argv) != 4 or argv[1] not in ('check', 'apply', 'revert') or argv[2] != '--target':
        print(__doc__ if __doc__ else 'usage: check|apply|revert --target FILE'); print('usage: apply_revert.py check|apply|revert --target FILE'); return 2
    mode, target = argv[1], argv[3]
    orig = read(os.path.join(HERE, '025-r2-original.json'))
    cand = read(os.path.join(HERE, '025-candidate.json'))
    if sha(orig) != ORIG_SHA256 or sha(cand) != CAND_SHA256:
        print('ERROR: companion files do not match the hashes embedded in this script'); return 3
    compact = json.dumps(json.loads(cand), separators=(',', ':'), ensure_ascii=False).encode('utf-8') + b'\n'
    if sha(compact) != WRITE_SHA256:
        print('ERROR: compact form hash mismatch'); return 3
    cur = read(target)
    is_orig = canon(cur) == canon(orig)
    is_cand = canon(cur) == canon(cand)
    if mode == 'check':
        print('target sha256:', sha(cur)); print('state:', 'R2-original' if is_orig else 'candidate' if is_cand else 'UNKNOWN (neither)'); return 0
    if mode == 'apply':
        if is_cand: print('already applied (no change)'); return 0
        if not is_orig: print('ERROR: target is not the R2 original; refusing'); return 4
        with open(target, 'wb') as f: f.write(compact)
        print('applied; sha256', sha(compact)); return 0
    if mode == 'revert':
        if is_orig: print('already original (no change)'); return 0
        if not is_cand: print('ERROR: target is not the candidate; refusing'); return 4
        with open(target, 'wb') as f: f.write(orig)
        print('reverted; sha256', sha(orig)); return 0
sys.exit(main(sys.argv))
