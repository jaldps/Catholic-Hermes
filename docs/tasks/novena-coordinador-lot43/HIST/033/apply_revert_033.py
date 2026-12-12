#!/usr/bin/env python3
# Apply / revert / check the historical candidate for novena 033 against an R2 checkout.
# Run with:  python3 -I apply_revert_033.py check|apply|revert --target <path>/app/src/main/assets/novenas/033.json
# Reads  033-r2-original.json  and  033-candidate.json  from the same folder as this script.
# Only the target file is written. apply requires the target to equal the R2 original (parsed JSON);
# revert requires it to equal the candidate (parsed JSON) and restores the R2 original BYTES.
import hashlib, json, os, sys
HERE = os.path.dirname(os.path.abspath(__file__))
ORIG_SHA256 = "45a42ae4154c6596bafb853fedd0b8108c5fbc0870f205b8a18a65932d59d642"      # sha256 of 033-r2-original.json (exact bytes of R2 fee2bfd7)
CAND_SHA256 = "25808b5ceed6b1bfa48ec0bebb0be154dbfe7b2ddfd3f7f5d872bf5f4bb26b2c"      # sha256 of 033-candidate.json (2-space pretty form, LF)
WRITE_SHA256 = "5b297f7a24b7b21a754a5dc2f198437b7acddee237d76fbde65bebcb195192e3"    # sha256 of the compact bytes that apply writes (R2 serialisation style)

def sha(b): return hashlib.sha256(b).hexdigest()
def read(p):
    with open(p, 'rb') as f: return f.read()
def canon(b): return json.dumps(json.loads(b), sort_keys=True, ensure_ascii=False)

def main(argv):
    if len(argv) != 4 or argv[1] not in ('check', 'apply', 'revert') or argv[2] != '--target':
        print(__doc__ if __doc__ else 'usage: check|apply|revert --target FILE'); print('usage: apply_revert.py check|apply|revert --target FILE'); return 2
    mode, target = argv[1], argv[3]
    orig = read(os.path.join(HERE, '033-r2-original.json'))
    cand = read(os.path.join(HERE, '033-candidate.json'))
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
