#!/usr/bin/env bash
# Medición local de Catholic1 en un teléfono conectado por adb (plan de rendimiento, F4a).
# Solo lee: nunca desinstala, borra datos, fuerza la detención (cancelaría recordatorios)
# ni toca la cuenta. Las trazas se guardan en este ordenador y no se envían a ningún sitio.
#
#   tools/perf/captura.sh dispositivo                 ficha del teléfono (sin número de serie)
#   tools/perf/captura.sh traza CASO [SEGUNDOS]       traza Perfetto mientras se ejecuta el caso
#   tools/perf/captura.sh arranque [N]                N arranques en frío medidos con am start -W
#   tools/perf/captura.sh piper-frio                  termina solo el proceso :piper (motor frío)
#   tools/perf/captura.sh memoria CASO                PSS de la app y de :piper en este momento
#
# Variables: PKG (obligatorio, sin valor por defecto), SALIDA (carpeta local), C1_CONFIRMO_LAB.
# «arranque» y «piper-frio» terminan procesos: nunca aceptan la app personal y, con un paquete
# que puede ser una instalación personal, exigen C1_CONFIRMO_LAB igual al paquete (mismas
# guardas que docs/projects/rendimiento/validacion/scripts/comun.sh).
set -euo pipefail

PKG="${PKG:-}"
SALIDA="${SALIDA:-perf-trazas}"
C1_PERSONAL="com.aistudio.sanctafides.qvmrpx.hermespreview"
C1_DUDOSOS="com.aistudio.sanctafides.qvmrpx com.aistudio.sanctafides.qvmrpx.catholicgpt com.aistudio.sanctafides.qvmrpx.qualitypreview"
ACTIVITY="com.example.MainActivity"
die() { echo "$*" >&2; exit 1; }
sello() { date +%Y%m%d-%H%M%S; }

# Comprueba PKG antes de hablar con adb. Con «termina» (órdenes que terminan procesos) rechaza
# la app personal y pide confirmación expresa para los paquetes dudosos.
validar_paquete() {
  local modo="${1:-lee}"
  [ -n "$PKG" ] || die "Define PKG con el paquete que quieres medir (no hay valor por defecto)."
  case "$PKG" in
    *[!A-Za-z0-9._]*) die "PKG «$PKG» no es un identificador de paquete válido." ;;
  esac
  [ "$modo" = "termina" ] || return 0
  case "$PKG" in
    "$C1_PERSONAL"|"$C1_PERSONAL".*)
      die "PKG es la app personal ($C1_PERSONAL). Esta orden termina procesos y nunca se usa con ella. Usa el paquete de laboratorio." ;;
  esac
  local d
  for d in $C1_DUDOSOS; do
    if [ "$PKG" = "$d" ] && [ "${C1_CONFIRMO_LAB:-}" != "$PKG" ]; then
      die "PKG=$PKG puede ser una instalación personal. Si en este teléfono es SOLO de laboratorio con datos ficticios, repite con C1_CONFIRMO_LAB=$PKG."
    fi
  done
  return 0
}

comprobar() {
  validar_paquete "${1:-lee}"
  mkdir -p "$SALIDA"
  command -v adb >/dev/null || die "Falta adb en el PATH."
  [ "$(adb get-state 2>/dev/null)" = "device" ] || die "No hay un teléfono autorizado conectado por adb."
  adb shell pm list packages "$PKG" | grep -qx "package:$PKG" || die "El paquete $PKG no está instalado. No instales ni desinstales nada para esto."
}

dispositivo() {
  local f="$SALIDA/dispositivo-$(sello).txt"
  {
    echo "fecha: $(date -Iseconds)"
    echo "modelo: $(adb shell getprop ro.product.model | tr -d '\r')"
    echo "android_api: $(adb shell getprop ro.build.version.sdk | tr -d '\r')"
    echo "procesador: $(adb shell getprop ro.soc.model | tr -d '\r') $(adb shell getprop ro.board.platform | tr -d '\r')"
    echo "ram_total: $(adb shell cat /proc/meminfo | grep -m1 MemTotal | tr -s ' ' | tr -d '\r')"
    echo "pantalla_hz: $(adb shell dumpsys display | grep -o 'fps=[0-9.]*' | sort -u | tr '\n' ' ')"
    echo "webview: $(adb shell dumpsys package com.google.android.webview | grep -m1 versionName | tr -d ' \r')"
    echo "motor_tts: $(adb shell settings get secure tts_default_synth | tr -d '\r')"
    local tts; tts="$(adb shell settings get secure tts_default_synth | tr -d '\r')"
    [ -n "$tts" ] && [ "$tts" != "null" ] && echo "motor_tts_version: $(adb shell dumpsys package "$tts" | grep -m1 versionName | tr -d ' \r')"
    echo "app: $PKG $(adb shell dumpsys package "$PKG" | grep -m1 versionName | tr -d ' \r') $(adb shell dumpsys package "$PKG" | grep -m1 versionCode | tr -s ' ' | tr -d '\r')"
    echo "bateria: $(adb shell dumpsys battery | grep -E 'level|temperature|AC powered|USB powered' | tr -s ' ' | tr '\n' ';' | tr -d '\r')"
    echo "ahorro_energia: $(adb shell settings get global low_power | tr -d '\r')"
    echo "termico: $(adb shell dumpsys thermalservice 2>/dev/null | grep -m1 'Thermal Status' | tr -d '\r')"
    echo "audio_salida: anotar a mano (altavoz, auriculares con cable o Bluetooth) y volumen"
  } > "$f"
  echo "Ficha guardada en $f"
}

config() {
  local ms="$1"
  cat <<CFG
buffers { size_kb: 98304 fill_policy: RING_BUFFER }
buffers { size_kb: 4096 fill_policy: RING_BUFFER }
duration_ms: $ms
data_sources { config { name: "linux.ftrace" target_buffer: 0 ftrace_config {
  ftrace_events: "sched/sched_switch"
  ftrace_events: "sched/sched_wakeup"
  ftrace_events: "sched/sched_waking"
  ftrace_events: "sched/sched_process_exit"
  ftrace_events: "sched/sched_process_free"
  ftrace_events: "task/task_newtask"
  ftrace_events: "task/task_rename"
  ftrace_events: "power/cpu_frequency"
  ftrace_events: "power/cpu_idle"
  ftrace_events: "binder/binder_transaction"
  ftrace_events: "binder/binder_transaction_received"
  ftrace_events: "binder/binder_set_priority"
  ftrace_events: "mm_event/mm_event_record"
  ftrace_events: "kmem/rss_stat"
  ftrace_events: "lowmemorykiller/lowmemory_kill"
  atrace_categories: "am"
  atrace_categories: "wm"
  atrace_categories: "gfx"
  atrace_categories: "view"
  atrace_categories: "input"
  atrace_categories: "audio"
  atrace_categories: "dalvik"
  atrace_categories: "binder_driver"
  atrace_categories: "aidl"
  atrace_categories: "res"
  atrace_categories: "disk"
  atrace_apps: "$PKG"
  atrace_apps: "$PKG:piper"
  buffer_size_kb: 8192
  drain_period_ms: 250
} } }
data_sources { config { name: "linux.process_stats" target_buffer: 1 process_stats_config {
  scan_all_processes_on_start: true
  proc_stats_poll_ms: 1000
} } }
data_sources { config { name: "linux.sys_stats" target_buffer: 1 sys_stats_config {
  meminfo_period_ms: 1000
} } }
data_sources { config { name: "android.surfaceflinger.frametimeline" target_buffer: 0 } }
CFG
}

traza() {
  local caso="${1:?Indica el caso, por ejemplo V02}" seg="${2:-30}"
  local nombre="c1-${caso}-$(sello)"
  local remoto="/data/misc/perfetto-traces/${nombre}.perfetto-trace"
  config "$((seg * 1000))" > "$SALIDA/${nombre}.pbtx"
  adb push "$SALIDA/${nombre}.pbtx" /data/local/tmp/c1-perf.pbtx >/dev/null
  echo "Grabando $seg s para $caso. Empieza el caso cuando aparezca «Grabando…» en el teléfono o al pulsar Intro."
  echo "Anota la hora exacta del toque si mides con referencia externa."
  # Leer la configuración por la entrada estándar funciona también en Android 9 a 11.
  adb shell "cat /data/local/tmp/c1-perf.pbtx | perfetto --txt -c - -o $remoto"
  adb pull "$remoto" "$SALIDA/${nombre}.perfetto-trace" >/dev/null
  # Solo se borran la traza y la configuración que este script dejó en el teléfono.
  adb shell rm -f "$remoto" /data/local/tmp/c1-perf.pbtx
  echo "Traza guardada en $SALIDA/${nombre}.perfetto-trace (ábrela en ui.perfetto.dev o con resumen.py)."
}

arranque() {
  local n="${1:-5}" f="$SALIDA/arranque-$(sello).txt"
  echo "caso U01 · $n arranques · $PKG" > "$f"
  for i in $(seq 1 "$n"); do
    # Inicio en frío sin force-stop: llevar la app a segundo plano y pedir al sistema que
    # termine sus procesos en segundo plano (no cancela alarmas ni recordatorios).
    adb shell input keyevent KEYCODE_HOME
    sleep 2
    adb shell am kill "$PKG"
    sleep 2
    local out; out="$(adb shell am start -W -n "$PKG/$ACTIVITY" | tr -d '\r')"
    echo "pasada $i: $(echo "$out" | grep -E 'LaunchState|TotalTime|WaitTime' | tr '\n' ' ')" | tee -a "$f"
    sleep 5
  done
  echo "Resultados en $f. Si LaunchState no es COLD, el sistema conservó el proceso: repite la pasada."
}

piper_frio() {
  # La versión Hermes Preview es depurable: run-as permite terminar solo :piper, sin tocar datos.
  local pid; pid="$(adb shell pidof "$PKG:piper" | tr -d '\r' || true)"
  if [ -z "$pid" ]; then echo "El proceso :piper no está activo: el motor ya está frío."; return; fi
  adb shell run-as "$PKG" kill "$pid" && echo "Proceso :piper ($pid) terminado. La próxima voz Piper cargará el modelo en frío."
}

memoria() {
  local caso="${1:?Indica el caso}" f="$SALIDA/memoria-${1}-$(sello).txt"
  {
    echo "caso $caso · $(date -Iseconds)"
    for proc in "$PKG" "$PKG:piper"; do
      local pid; pid="$(adb shell pidof "$proc" | tr -d '\r' || true)"
      if [ -z "$pid" ]; then echo "$proc: no activo"; continue; fi
      echo "$proc:"
      adb shell dumpsys meminfo "$pid" | grep -E 'TOTAL PSS|TOTAL RSS|Native Heap|Dalvik Heap|TOTAL SWAP' | tr -s ' ' | tr -d '\r'
    done
  } > "$f"
  cat "$f"
}

cmd="${1:-}"; shift || true
case "$cmd" in
  dispositivo) comprobar; dispositivo ;;
  traza) comprobar; traza "$@" ;;
  arranque) comprobar termina; arranque "$@" ;;
  piper-frio) comprobar termina; piper_frio ;;
  memoria) comprobar; memoria "$@" ;;
  *) sed -n '2,16p' "$0"; exit 1 ;;
esac
