# -*- coding: utf-8 -*-
"""Aplica o revierte el candidato 055 frente a R2 (solo toca <root>/app/src/main/assets/novenas/055.json).

Uso (python3 -I):
  python3 -I 055-apply.py status <root>
  python3 -I 055-apply.py apply  <root>     # R2 -> candidato (exige SHA R2 conocido)
  python3 -I 055-apply.py revert <root>     # candidato -> R2 (exige SHA candidato)
  python3 -I 055-apply.py selftest          # copia temporal: apply, revert, igualdad byte a byte
No toca index.json, provenance ni la matriz; no ejecuta Gradle ni git.
"""
import hashlib, json, os, shutil, sys, tempfile

HERE = os.path.dirname(os.path.abspath(__file__))
CAND = os.path.join(HERE, "055-candidate.json")
ORIG = os.path.join(HERE, "055-r2-original.json")
REL = os.path.join("app", "src", "main", "assets", "novenas", "055.json")

def sha(p):
    return hashlib.sha256(open(p, "rb").read()).hexdigest()

def target(root):
    return os.path.join(root, REL)

def state(root):
    t = target(root)
    if not os.path.isfile(t):
        return "missing"
    s = sha(t)
    if s == sha(ORIG):
        return "r2"
    if s == sha(CAND):
        return "candidate"
    return "other"

def check_candidate():
    d = json.load(open(CAND, encoding="utf-8"))["days"]
    assert len(d) == 9 and [x["dayNumber"] for x in d] == list(range(1, 10))
    for x in d:
        for k in ("theme", "meditation", "prayer"):
            assert set(x[k]) == {"es", "en", "pt"} and all(x[k][l] for l in x[k])
    raw = open(CAND, "rb").read()
    assert raw.endswith(b"\n") and b"\r" not in raw

def main(argv):
    if len(argv) < 2:
        print(__doc__); return 2
    cmd = argv[1]
    if cmd == "selftest":
        check_candidate()
        tmp = tempfile.mkdtemp(prefix="055-selftest-")
        try:
            t = target(tmp)
            os.makedirs(os.path.dirname(t))
            shutil.copyfile(ORIG, t)
            assert main([argv[0], "apply", tmp]) == 0 and state(tmp) == "candidate"
            assert main([argv[0], "revert", tmp]) == 0 and state(tmp) == "r2"
            assert open(t, "rb").read() == open(ORIG, "rb").read()
            print("selftest OK (apply/revert byte a byte)")
            return 0
        finally:
            shutil.rmtree(tmp, ignore_errors=True)
    root = argv[2]
    st = state(root)
    if cmd == "status":
        print(st); return 0
    if cmd == "apply":
        if st == "candidate":
            print("ya aplicado"); return 0
        if st != "r2":
            print("abortado: el destino no es el 055 de R2 conocido (estado: %s)" % st); return 1
        check_candidate()
        shutil.copyfile(CAND, target(root)); print("aplicado: " + sha(target(root))); return 0
    if cmd == "revert":
        if st == "r2":
            print("ya revertido"); return 0
        if st != "candidate":
            print("abortado: el destino no es el candidato (estado: %s)" % st); return 1
        shutil.copyfile(ORIG, target(root)); print("revertido: " + sha(target(root))); return 0
    print(__doc__); return 2

if __name__ == "__main__":
    sys.exit(main(sys.argv))
