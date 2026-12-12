#!/bin/bash
# Reproduce todas las salidas del expediente. Solo lectura sobre r2/ y el repo; escribe en out/expediente.
# Uso: bash run_all.sh   (desde cualquier directorio)
set -euo pipefail
B=/tmp/claude-0/-home-user-catholic-hermes/0a2ceb61-34d3-5c52-ab6a-712dd2b52688/scratchpad/lot43d
O=$B/out/expediente
mkdir -p "$O/work/prev"
# entregas previas P1/P2/CLOSURE: extraccion de solo lectura del commit fbb91ce7 (docs/tasks/novena-coordinador-lot43)
[ -d "$O/work/prev/docs" ] || git -C /home/user/catholic-hermes archive fbb91ce7 docs/tasks/novena-coordinador-lot43 | tar -x -C "$O/work/prev"
cd "$O"
python3 -I scripts/01_conciliar_32.py   "$B/r2" "$B" "$O"
python3 -I scripts/02_candidates_vs_r2.py "$B/r2" "$O/candidatos_vs_R2_docs.csv"
python3 -I scripts/03_recalc_counts.py  "$B/r2" "$O"
python3 -I scripts/04_timeline_cifras.py "$B/r2" "$O/timeline_cifras.csv"
python3 -I scripts/05_critica_expediente.py "$B/r2" "$O"
python3 -I scripts/06_tablas_decision.py "$B/r2" "$O"
