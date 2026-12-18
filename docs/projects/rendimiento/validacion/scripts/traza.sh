#!/usr/bin/env bash
# Traza Perfetto del paquete de LABORATORIO con la configuración perfetto-c1.pbtx.
#   PKG=<lab> validacion/scripts/traza.sh CASO [SEGUNDOS=30]
# La configuración no captura texto: sin logcat, sin volcados de heap, sin capturas de
# pantalla ni contenido de vistas. Solo planificación, Binder, frecuencia, memoria,
# fotogramas y las secciones c1.* (nombres constantes y números).
# Copia al ordenador solo la traza que el propio script creó y la borra del teléfono.
set -euo pipefail
dir="$(dirname "$0")"
. "$dir/comun.sh"
c1_preparar
caso="${1:?Indica el caso, por ejemplo V02-decena}"; seg="${2:-30}"
case "$seg" in ''|*[!0-9]*) c1_die "SEGUNDOS debe ser un número." ;; esac
case "$caso" in *[!A-Za-z0-9._-]*) c1_die "CASO solo admite letras, números, punto, guion y guion bajo." ;; esac
nombre="c1-${caso}-$(c1_sello)"
remoto="/data/misc/perfetto-traces/${nombre}.perfetto-trace"
cfg="$SALIDA/${nombre}.pbtx"
sed -e "s/@DURACION_MS@/$((seg * 1000))/" -e "s/@PKG@/$PKG/g" "$dir/perfetto-c1.pbtx" > "$cfg"
if grep -qE 'android\.log|heapprofd|java_hprof|android\.packages_list' "$cfg"; then
  c1_die "La configuración contiene una fuente con posible texto o volcado: no se usa."
fi
adb push "$cfg" /data/local/tmp/c1-validacion.pbtx >/dev/null
echo "Grabando $seg s para $caso con $PKG. Empieza el caso ahora; anota la hora del toque si usas referencia externa."
adb shell "cat /data/local/tmp/c1-validacion.pbtx | perfetto --txt -c - -o $remoto"
adb pull "$remoto" "$SALIDA/${nombre}.perfetto-trace" >/dev/null
adb shell rm -f "$remoto" /data/local/tmp/c1-validacion.pbtx
echo "Traza en $SALIDA/${nombre}.perfetto-trace. Resumen: python3 tools/perf/resumen.py $SALIDA/${nombre}.perfetto-trace"
echo "Guárdala fuera de Git y publica solo cifras."
