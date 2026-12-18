#!/usr/bin/env bash
# U02/U03 · Fotogramas del paquete de LABORATORIO con «dumpsys gfxinfo».
#   PKG=<lab> validacion/scripts/fotogramas.sh reiniciar
#   (recorre el caso en el teléfono)
#   PKG=<lab> validacion/scripts/fotogramas.sh recoger CASO
# «reiniciar» solo pone a cero los contadores de fotogramas del sistema para ese paquete.
# «recoger» guarda el resumen (fotogramas tardíos, percentiles) y framestats en CSV.
set -euo pipefail
. "$(dirname "$0")/comun.sh"
c1_preparar
accion="${1:-}"
case "$accion" in
  reiniciar)
    adb shell dumpsys gfxinfo "$PKG" reset >/dev/null
    echo "Contadores de fotogramas a cero para $PKG. Haz el recorrido y luego: fotogramas.sh recoger CASO" ;;
  recoger)
    caso="${2:?Indica el caso, por ejemplo U03-santos}"
    base="$SALIDA/gfx-${caso}-$(c1_sello)"
    adb shell dumpsys gfxinfo "$PKG" | tr -d '\r' > "$base-resumen.txt"
    adb shell dumpsys gfxinfo "$PKG" framestats | tr -d '\r' \
      | awk '/---PROFILEDATA---/{f=!f; next} f' > "$base-framestats.csv"
    grep -E 'Total frames rendered|Janky frames|50th percentile|90th percentile|95th percentile|99th percentile|Number Missed Vsync|Number Slow UI thread|Number Slow bitmap uploads|Number Frame deadline missed' "$base-resumen.txt" || true
    hz="$(adb shell dumpsys display | grep -o 'fps=[0-9.]*' | sort -u | tr '\n' ' ')"
    echo "Frecuencias de pantalla vistas: $hz (plazo: 16,67 ms a 60 Hz, 8,33 ms a 120 Hz)"
    if command -v python3 >/dev/null 2>&1 && [ -s "$base-framestats.csv" ]; then
      python3 - "$base-framestats.csv" <<'PY'
import sys, csv, math
rows=list(csv.reader(open(sys.argv[1])))
if not rows: sys.exit()
h=rows[0]; idx={k:i for i,k in enumerate(h)}
need=('Flags','IntendedVsync','FrameCompleted')
if not all(k in idx for k in need): print("framestats sin columnas esperadas"); sys.exit()
d=[]
for r in rows[1:]:
    try:
        if int(r[idx['Flags']])!=0: continue
        d.append((int(r[idx['FrameCompleted']])-int(r[idx['IntendedVsync']]))/1e6)
    except (ValueError, IndexError): pass
if not d: print("Sin fotogramas válidos en framestats"); sys.exit()
d.sort(); p=lambda q: d[min(len(d)-1, math.ceil(q*len(d))-1)]
for plazo,nombre in ((16.67,'60 Hz'),(8.33,'120 Hz')):
    fuera=sum(1 for x in d if x>plazo)
    print(f"framestats N={len(d)} fuera de plazo a {nombre}: {fuera} ({100*fuera/len(d):.1f} %)")
print(f"P50={p(0.5):.2f} ms P95={p(0.95):.2f} ms máx={d[-1]:.2f} ms (IntendedVsync→FrameCompleted)")
PY
    fi
    echo "Guardado en $base-*.txt/csv" ;;
  *) sed -n '2,8p' "$0"; exit 1 ;;
esac
