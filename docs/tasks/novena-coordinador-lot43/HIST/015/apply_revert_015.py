#!/usr/bin/env python3
# Apply / revert / check the historical candidate for novena 015 against an R2 checkout.
# Run with:  python3 -I apply_revert_015.py check|apply|revert --target <path>/app/src/main/assets/novenas/015.json
# Reads  015-r2-original.json  and  015-candidate.json  from the same folder as this script.
# Only the target file is written. apply requires the target to equal the R2 original (parsed JSON);
# revert requires it to equal the candidate (parsed JSON) and restores the R2 original BYTES.
import hashlib, json, os, sys
HERE = os.path.dirname(os.path.abspath(__file__))
ORIG_SHA256 = "5ab2f464af4c604828cc18297f08970feea55c0ee893bcdcf777e339bea8d95f"      # sha256 of 015-r2-original.json (exact bytes of R2 fee2bfd7)
CAND_SHA256 = "f2c9cb922ec534a48de22f1cc5e622a0b25c72ca921e65631c8d20c1217c0bcb"      # sha256 of 015-candidate.json (2-space pretty form, LF)
WRITE_SHA256 = "d44a7e5ef35f003a95abfa6ceb17a784684b5b160f774436cdf20ebac7d63cb5"    # sha256 of the compact bytes that apply writes (R2 serialisation style)

def sha(b): return hashlib.sha256(b).hexdigest()
def read(p):
    with open(p, 'rb') as f: return f.read()
def canon(b): return json.dumps(json.loads(b), sort_keys=True, ensure_ascii=False)

def main(argv):
    if len(argv) != 4 or argv[1] not in ('check', 'apply', 'revert') or argv[2] != '--target':
        print(__doc__ if __doc__ else 'usage: check|apply|revert --target FILE'); print('usage: apply_revert.py check|apply|revert --target FILE'); return 2
    mode, target = argv[1], argv[3]
    orig = read(os.path.join(HERE, '015-r2-original.json'))
    cand = read(os.path.join(HERE, '015-candidate.json'))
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
