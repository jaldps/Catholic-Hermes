#!/usr/bin/env bash
# Critic's emulator probe. Every number here comes from an x86_64 Android emulator on a GitHub runner with
# software rendering: useful for comparisons between runs and for behaviour, never as phone performance.
set +e
out="$1"; mkdir -p "$out/shots"
PKG=com.aistudio.sanctafides.qvmrpx
ACT=$PKG/com.example.MainActivity
log() { echo "$*" | tee -a "$out/emulator.log"; }
adb wait-for-device
adb shell getprop ro.build.version.sdk > "$out/sdk.txt"
adb shell wm size > "$out/wm.txt"; adb shell wm density >> "$out/wm.txt"
adb install -r -g app/build/outputs/apk/debug/app-debug.apk > "$out/install.txt" 2>&1
adb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk >> "$out/install.txt" 2>&1
adb shell pm revoke $PKG android.permission.RECORD_AUDIO 2>/dev/null

# 1. Audio probe (instrumented test inside the app process).
adb logcat -c
adb shell am instrument -w -e class com.example.ui.screens.OratoryVoiceDeviceProbeTest \
  $PKG.test/androidx.test.runner.AndroidJUnitRunner > "$out/instrument.txt" 2>&1
adb logcat -d -s CRITICO:I > "$out/audio_probe.txt"
log "instrument: $(tail -3 "$out/instrument.txt" | tr '\n' ' ')"
adb shell pm revoke $PKG android.permission.RECORD_AUDIO 2>/dev/null

# 2. Start-up times (am start -W). The first cold start includes first-run work.
: > "$out/startup.tsv"
for i in $(seq 1 8); do
  r=$(adb shell am start -W -S -n $ACT 2>&1)
  printf 'cold\t%s\t%s\t%s\n' "$i" "$(echo "$r" | awk '/TotalTime/{print $2}')" "$(echo "$r" | awk '/LaunchState/{print $2}')" >> "$out/startup.tsv"
  sleep 4
done
for i in $(seq 1 8); do
  adb shell input keyevent KEYCODE_HOME; sleep 2
  r=$(adb shell am start -W -n $ACT 2>&1)
  printf 'warm\t%s\t%s\t%s\n' "$i" "$(echo "$r" | awk '/TotalTime/{print $2}')" "$(echo "$r" | awk '/LaunchState/{print $2}')" >> "$out/startup.tsv"
  sleep 2
done
sleep 10
adb shell dumpsys meminfo $PKG > "$out/meminfo_home.txt"

# 3. Navigation and screenshots with a tiny uiautomator driver.
python3 -I tools/review-272/emu_drive.py "$out" > "$out/drive.log" 2>&1
log "drive exit=$?"

# 4. Permission revoked while the app is open: Android ends the process.
adb shell am start -n $ACT >/dev/null; sleep 3
adb shell pm grant $PKG android.permission.RECORD_AUDIO
before=$(adb shell pidof $PKG)
adb shell pm revoke $PKG android.permission.RECORD_AUDIO
sleep 2
after=$(adb shell pidof $PKG)
log "revoke-while-open: pid before=$before after=${after:-none}"
echo "pid_before=$before pid_after=${after:-none}" > "$out/revoke.txt"

# PRIV-01: install the distributed configuration and ask for run-as (expected: "package not debuggable").
if [ -f "$RUNNER_TEMP/preview.apk" ]; then
  aapt2=$(ls -d "${ANDROID_HOME:-/usr/local/lib/android/sdk}"/build-tools/*/aapt2 | sort -V | tail -1)
  pkg=$("$aapt2" dump badging "$RUNNER_TEMP/preview.apk" 2>/dev/null | sed -n "s/^package: name='\([^']*\)'.*/\1/p" | head -1)
  { echo "package=$pkg"
    adb install -r "$RUNNER_TEMP/preview.apk" 2>&1 | tail -1
    echo "run-as:"; adb shell run-as "$pkg" id 2>&1 | head -2
    adb shell dumpsys package "$pkg" | grep -oE "flags=\[[^]]*\]" | head -1
  } > "$out/preview_runas.txt" 2>&1 || true
fi
exit 0
