#!/usr/bin/env python3
# Run as: python3 -I apply_revert_151.py {check|apply|revert} /path/to/app/src/main/assets/novenas/151.json
# Reversible: apply requires the target to be byte-identical to the R2 base; revert requires it to be byte-identical to the candidate.
# Only the one body file is touched. It does NOT update index.json, provenance, matrix or fixtures (see BLOCKERS).
import hashlib, os, sys
HERE = os.path.dirname(os.path.abspath(__file__))
BASE = os.path.join(HERE, '151-base-r2.json'); CAND = os.path.join(HERE, '151-candidate.json')
def rd(p):
    with open(p, 'rb') as f: return f.read()
def sha(b): return hashlib.sha256(b).hexdigest()
def main(argv):
    if len(argv) != 3 or argv[1] not in ('check', 'apply', 'revert'):
        print(__doc__); return 2
    mode, target = argv[1], argv[2]
    base, cand, cur = rd(BASE), rd(CAND), rd(target)
    print('base      ', sha(base)); print('candidate ', sha(cand)); print('target    ', sha(cur))
    state = 'base' if cur == base else 'candidate' if cur == cand else 'unknown'
    print('target state:', state)
    if mode == 'check': return 0 if state != 'unknown' else 1
    if mode == 'apply':
        if state != 'base': print('refused: target is not the R2 base'); return 1
        new = cand
    else:
        if state != 'candidate': print('refused: target is not the candidate'); return 1
        new = base
    tmp = target + '.tmp'
    with open(tmp, 'wb') as f: f.write(new)
    os.replace(tmp, target); print(mode, 'done ->', sha(new)); return 0
sys.exit(main(sys.argv))
