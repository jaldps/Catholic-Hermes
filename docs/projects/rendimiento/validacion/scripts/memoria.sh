#!/usr/bin/env bash
# Memoria del paquete de LABORATORIO y de su proceso :piper con «dumpsys meminfo».
#   PKG=<lab> validacion/scripts/memoria.sh CASO [REPETIR_CADA_S] [VECES]
# Ejemplo tras una decena y su estabilización: memoria.sh V02-tras-decena 10 4
# Solo lee contadores del sistema; no vuelca el heap ni copia archivos.
set -euo pipefail
. "$(dirname "$0")/comun.sh"
c1_preparar
caso="${1:?Indica el caso}"; cada="${2:-0}"; veces="${3:-1}"
case "$cada$veces" in *[!0-9]*) c1_die "REPETIR_CADA_S y VECES deben ser números." ;; esac
f="$SALIDA/memoria-${caso}-$(c1_sello).tsv"
printf 'muestra\thora\tproceso\tpid\tTOTAL_PSS_KB\tTOTAL_RSS_KB\tNative_Heap_PSS_KB\tDalvik_Heap_PSS_KB\tGraphics_KB\n' > "$f"
for m in $(seq 1 "$veces"); do
  for proc in "$PKG" "$PKG:piper"; do
    pid="$(c1_pid "$proc")"
    if [ -z "$pid" ]; then printf '%s\t%s\t%s\t-\tno activo\t\t\t\t\n' "$m" "$(date +%T)" "$proc" >> "$f"; continue; fi
    mi="$(adb shell dumpsys meminfo "$pid" | tr -d '\r')"
    pss="$(echo "$mi" | awk '/^ *TOTAL +[0-9]/{print $2; exit}')"
    rss="$(echo "$mi" | awk '{for(i=1;i<=NF;i++) if($i=="RSS:"){print $(i+1); exit}}' | head -1)"
    nat="$(echo "$mi" | awk '/^ *Native Heap /{print $3; exit}')"
    dal="$(echo "$mi" | awk '/^ *Dalvik Heap /{print $3; exit}')"
    gfx="$(echo "$mi" | awk '/^ *Graphics:/{print $2; exit}')"
    printf '%s\t%s\t%s\t%s\t%s\t%s\t%s\t%s\t%s\n' "$m" "$(date +%T)" "$proc" "$pid" "${pss:-?}" "${rss:-?}" "${nat:-?}" "${dal:-?}" "${gfx:-?}" >> "$f"
  done
  if [ "$m" -lt "$veces" ]; then sleep "$cada"; fi
done
column -t -s $'\t' "$f" 2>/dev/null || cat "$f"
echo "Guardado en $f"
