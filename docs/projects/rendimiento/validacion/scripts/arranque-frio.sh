#!/usr/bin/env bash
# U01 · N arranques en frío del paquete de LABORATORIO con «am start -W».
# Para que el arranque sea frío se lleva la app a segundo plano y se pide al sistema que
# termine sus procesos en segundo plano («am kill»): no fuerza la detención, no cancela
# alarmas y no borra datos. Nunca usa «am start -S».
#   PKG=<lab> validacion/scripts/arranque-frio.sh [N=20] [ETIQUETA=sin-etiqueta]
set -euo pipefail
. "$(dirname "$0")/comun.sh"
c1_preparar
n="${1:-20}"; etiqueta="${2:-sin-etiqueta}"
case "$n" in ''|*[!0-9]*) c1_die "N debe ser un número." ;; esac
f="$SALIDA/arranque-${etiqueta}-$(c1_sello).tsv"
printf 'pasada\tLaunchState\tTotalTime_ms\tWaitTime_ms\n' > "$f"
for i in $(seq 1 "$n"); do
  adb shell input keyevent KEYCODE_HOME
  sleep 2
  adb shell am kill "$PKG"
  sleep 2
  out="$(adb shell am start -W -n "$PKG/$C1_ACTIVIDAD" | tr -d '\r')"
  ls_="$(echo "$out" | sed -n 's/^LaunchState: //p')"
  tt="$(echo "$out" | sed -n 's/^TotalTime: //p')"
  wt="$(echo "$out" | sed -n 's/^WaitTime: //p')"
  printf '%s\t%s\t%s\t%s\n' "$i" "${ls_:-?}" "${tt:-?}" "${wt:-?}" | tee -a "$f"
  sleep 5
done
echo "Guardado en $f. Descarta las pasadas cuyo LaunchState no sea COLD y repítelas."
if command -v python3 >/dev/null 2>&1; then
  python3 - "$f" <<'PY'
import sys, math
rows=[l.rstrip('\n').split('\t') for l in open(sys.argv[1])][1:]
v=sorted(int(r[2]) for r in rows if r[1]=='COLD' and r[2].isdigit())
if not v: print("Sin pasadas COLD válidas."); sys.exit()
p=lambda q: v[min(len(v)-1, math.ceil(q*len(v))-1)]
print(f"COLD N={len(v)} P50={p(0.5)} ms P95(rango superior)={p(0.95)} ms máx={v[-1]} ms")
PY
fi
