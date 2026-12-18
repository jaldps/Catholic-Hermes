#!/usr/bin/env bash
# Guardas comunes de los scripts de validación F4b. Se cargan con «source».
# Estos scripts solo LEEN del teléfono: nunca instalan, desinstalan, borran datos,
# fuerzan la detención ni copian archivos de la app al ordenador.
#
# Uso: export PKG=<paquete de laboratorio>  (obligatorio, sin valor por defecto)
#
# Paquetes que nunca se miden con estos scripts:
#   com.aistudio.sanctafides.qvmrpx.hermespreview   app personal (rechazo absoluto)
# Paquetes que pueden ser una instalación personal y exigen confirmación expresa
# (C1_CONFIRMO_LAB igual al paquete) de que en ESTE teléfono son una instalación de laboratorio:
#   com.aistudio.sanctafides.qvmrpx                 identificador de producción (APK de Perf check)
#   com.aistudio.sanctafides.qvmrpx.catholicgpt     otras vistas previas históricas
#   com.aistudio.sanctafides.qvmrpx.qualitypreview

C1_PERSONAL="com.aistudio.sanctafides.qvmrpx.hermespreview"
C1_DUDOSOS="com.aistudio.sanctafides.qvmrpx com.aistudio.sanctafides.qvmrpx.catholicgpt com.aistudio.sanctafides.qvmrpx.qualitypreview"
C1_ACTIVIDAD="com.example.MainActivity"

c1_die() { echo "ERROR: $*" >&2; exit 2; }
c1_sello() { date +%Y%m%d-%H%M%S; }

# Comprueba el paquete ANTES de hablar con adb. Separada para poder probarla sin teléfono.
c1_validar_paquete() {
  local pkg="${1:-}"
  [ -n "$pkg" ] || c1_die "Define PKG con el paquete de laboratorio (no hay valor por defecto)."
  case "$pkg" in
    *[!A-Za-z0-9._]*) c1_die "PKG «$pkg» no es un identificador de paquete válido." ;;
  esac
  # Rechazo absoluto de la app personal y de cualquier variante que empiece por su id.
  case "$pkg" in
    "$C1_PERSONAL"|"$C1_PERSONAL".*)
      c1_die "PKG es la app personal ($C1_PERSONAL). Estos scripts nunca la miden. Usa el paquete de laboratorio." ;;
  esac
  local d
  for d in $C1_DUDOSOS; do
    if [ "$pkg" = "$d" ] && [ "${C1_CONFIRMO_LAB:-}" != "$pkg" ]; then
      c1_die "PKG=$pkg puede ser una instalación personal. Si en este teléfono es SOLO de laboratorio con datos ficticios, repite con C1_CONFIRMO_LAB=$pkg."
    fi
  done
  return 0
}

# Comprueba adb, el teléfono y que el paquete ya esté instalado (no instala nada).
c1_preparar() {
  c1_validar_paquete "${PKG:-}"
  command -v adb >/dev/null 2>&1 || c1_die "Falta adb en el PATH."
  [ "$(adb get-state 2>/dev/null)" = "device" ] || c1_die "No hay un teléfono autorizado conectado por adb."
  if [ "$(adb devices | grep -c 'device$')" -gt 1 ] && [ -z "${ANDROID_SERIAL:-}" ]; then
    c1_die "Hay varios dispositivos: define ANDROID_SERIAL."
  fi
  adb shell pm list packages "$PKG" | tr -d '\r' | grep -qx "package:$PKG" \
    || c1_die "El paquete $PKG no está instalado. Estos scripts no instalan nada."
  SALIDA="${SALIDA:-validacion-datos}"
  mkdir -p "$SALIDA"
}

c1_pid() { adb shell pidof "$1" 2>/dev/null | tr -d '\r' || true; }
