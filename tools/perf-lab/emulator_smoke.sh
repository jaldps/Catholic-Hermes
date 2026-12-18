#!/usr/bin/env bash
# Humo funcional de los candidatos A/B/C de F3 en el emulador de GitHub Actions.
# No mide rendimiento: el emulador no es el teléfono. Instala cada APK de laboratorio
# (paquete .perflab, clave desechable), lo abre, recorre secciones que leen catálogos con Moshi,
# abre Mi oratorio, lanza el receptor de arranque y los widgets, y compara con A:
#   - ningún cierre inesperado del paquete de laboratorio (buffer crash de logcat);
#   - ningún evento de diagnóstico nuevo frente a A (catálogo ilegible, etc.), sin contar red.
# Uso: tools/perf-lab/emulator_smoke.sh DIR_CON_APKS DIR_SALIDA
set -u
apks=$1; out=$2; mkdir -p "$out"
pkg=com.aistudio.sanctafides.qvmrpx.perflab
main=com.example.MainActivity
sections="HOME ROSARY PRAYERS SAINTS STUDY_ORDERS CONFESSION PLANS QUESTIONS CATECHISM STUDY_DOCTRINE STUDY_MARY_JESUS BEGINNER PILGRIMAGE_HABITS FIRST_FRIDAYS"
widgets="LiturgicalDayWidget MyPathWidget PracticesWidget TemptationsWidget ClockWidget ObservancesClockWidget"

adb root >/dev/null 2>&1; sleep 3; adb wait-for-device
adb shell settings put global window_animation_scale 0
adb shell settings put global transition_animation_scale 0
adb shell settings put global animator_duration_scale 0

texts() { # number of non-empty text nodes on screen (orientative)
  for _ in 1 2; do
    if adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1; then
      adb shell cat /sdcard/ui.xml | grep -o 'text="[^"]\+' | wc -l; return
    fi
    sleep 2
  done
  echo na
}

for c in A B C; do
  d="$out/$c"; mkdir -p "$d"
  echo "::group::Emulador · candidato $c"
  adb uninstall "$pkg" >/dev/null 2>&1
  adb install -r -t "$apks/$c.apk" | tail -1
  adb shell dumpsys package "$pkg" | grep -E 'versionCode|pkgFlags|privateFlags' | sed 's/^ *//' | sort -u | tee "$d/package.txt"
  adb logcat -b all -c
  # Tres arranques en frío (proceso detenido); cifra orientativa de emulador, no del teléfono.
  for i in 1 2 3; do
    adb shell am force-stop "$pkg"; sleep 2
    adb shell am start -W -n "$pkg/$main" | grep -E 'Status|TotalTime' | tr -d '\r' | tee -a "$d/start.txt"
    sleep 6
  done
  sleep 10
  : > "$d/sections.txt"
  for s in $sections; do
    adb shell am start -n "$pkg/$main" -a com.example.action.OPEN_REMINDER --es reminder_id "notice:lab:$s" >/dev/null
    sleep 6
    echo "$s $(texts)" | tee -a "$d/sections.txt"
  done
  for r in morning_prayer night_prayer coronilla; do
    adb shell am start -n "$pkg/$main" -a com.example.action.OPEN_REMINDER --es reminder_id "$r" >/dev/null
    sleep 5
    echo "$r $(texts)" | tee -a "$d/sections.txt"
  done
  # Componentes no exportados: el emulador google_apis permite root.
  adb shell am start -W -n "$pkg/com.example.ui.screens.OratoryActivity" | grep -E 'Status' | tr -d '\r'
  sleep 10
  echo "oratory $(texts)" >> "$d/sections.txt"
  adb shell input keyevent KEYCODE_BACK; sleep 2
  adb shell am broadcast -n "$pkg/com.example.data.reminders.ReminderBootReceiver" -a android.intent.action.MY_PACKAGE_REPLACED | tail -1
  for w in $widgets; do
    adb shell am broadcast -n "$pkg/com.example.widget.$w" -a android.appwidget.action.APPWIDGET_UPDATE --eia appWidgetIds 1 | tail -1
  done
  sleep 8
  if adb shell pidof "$pkg" >/dev/null; then echo "process alive" | tee "$d/alive.txt"; else echo "process gone" | tee "$d/alive.txt"; fi
  adb logcat -b crash -d > "$d/crash.txt"
  adb logcat -d -v brief AndroidRuntime:E '*:S' > "$d/androidruntime.txt"
  # Diagnóstico propio de la app: solo eventos fijos y nombres de clase, sin textos de usuario.
  adb shell cat "/data/data/$pkg/files/diagnostics/current.log" 2>/dev/null > "$d/diagnostics.log"
  echo "crash lines for package: $(grep -c "$pkg" "$d/crash.txt")"
  sed -n '1,60p' "$d/diagnostics.log"
  echo "::endgroup::"
done

python3 -I - "$out" <<'PY'
import os, re, sys
out = sys.argv[1]
ignored = {'[Network]', '[Cache]', '[Update]'}
def events(c):
    path = os.path.join(out, c, 'diagnostics.log')
    found = set()
    for line in open(path, encoding='utf-8', errors='replace') if os.path.exists(path) else []:
        m = re.match(r'\S+ (WARN|ERROR) (\[[^\]]+\]) ([^;\n]+)(; (\S+))?', line)
        if m and m.group(2) not in ignored:
            found.add(f'{m.group(2)} {m.group(3).strip()}' + (f' ({m.group(5)})' if m.group(5) else ''))
    return found
def crashes(c):
    return sum('com.aistudio.sanctafides.qvmrpx.perflab' in l for l in open(os.path.join(out, c, 'crash.txt'), errors='replace'))
def sections(c):
    return dict(l.split()[:2] for l in open(os.path.join(out, c, 'sections.txt')) if len(l.split()) >= 2)
def starts(c):
    v = [int(x) for x in re.findall(r'TotalTime: (\d+)', open(os.path.join(out, c, 'start.txt')).read())]
    return sorted(v)[len(v) // 2] if v else 'na'
rows, bad = [], []
base = events('A')
lines = ['', '## Humo en emulador (CI, no es medida de teléfono)', '',
         '| Candidato | Cierres | Proceso | Eventos de diagnóstico (sin red) | Nuevos frente a A | Arranque am start, mediana de 3 (ms, orientativo) |',
         '|---|---:|---|---:|---|---:|']
for c in 'ABC':
    ev, cr = events(c), crashes(c)
    alive = open(os.path.join(out, c, 'alive.txt')).read().strip()
    new = sorted(ev - base) if c != 'A' else []
    lines.append(f'| {c} | {cr} | {alive} | {len(ev)} | {"; ".join(new) or "ninguno"} | {starts(c)} |')
    if cr: bad.append(f'{c}: cierre inesperado')
    if new: bad.append(f'{c}: eventos nuevos {new}')
    if alive != 'process alive': bad.append(f'{c}: el proceso no sigue vivo')
lines += ['', '| Sección (nodos de texto en pantalla, orientativo) | A | B | C |', '|---|---:|---:|---:|']
sa, sb, sc = sections('A'), sections('B'), sections('C')
for k in sa:
    lines.append(f'| {k} | {sa.get(k)} | {sb.get(k)} | {sc.get(k)} |')
    if sa.get(k, 'na').isdigit() and int(sa[k]) > 5 and sc.get(k) == '0':
        bad.append(f'C: la sección {k} queda vacía')
if base:
    lines += ['', 'Eventos de A (referencia): ' + '; '.join(sorted(base))]
lines += ['', ('**FALLO** ' + ' · '.join(bad)) if bad else 'Sin cierres ni eventos nuevos en B y C frente a A.']
text = '\n'.join(lines)
print(text)
summary = os.environ.get('GITHUB_STEP_SUMMARY')
if summary:
    open(summary, 'a', encoding='utf-8').write(text + '\n')
sys.exit(1 if bad else 0)
PY
