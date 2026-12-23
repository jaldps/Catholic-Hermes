#!/usr/bin/env bash
# Runs one part of the critic's CI: audit | regression | shots. Never runs the whole suite.
set -uo pipefail
part="$1"; out="$2"; mkdir -p "$out/$part"
G="./gradlew $GRADLE_COMMON"
list() { grep -v '^\s*#' "$1" 2>/dev/null | grep -v '^\s*$' | sort -u; }
tests_from() {
  local args; args=$(list "$1" | sed 's/^/--tests /' | tr '\n' ' ')
  [ -z "$args" ] && { echo "no tests in $1"; return 0; }
  local start; start=$(date +%s)
  $G :app:testDebugUnitTest $args 2>&1 | tail -n 400 > "$out/$part/gradle.log"
  local code=${PIPESTATUS[0]}
  echo "exit=$code seconds=$(( $(date +%s) - start ))" > "$out/$part/status.txt"
  mkdir -p "$out/$part/xml"; cp app/build/test-results/testDebugUnitTest/*.xml "$out/$part/xml/" 2>/dev/null || true
  # Evidence files written by the audit tests themselves.
  if [ -d app/build/critico ]; then cp -r app/build/critico "$out/$part/files"; fi
  return 0
}
case "$part" in
  audit) tests_from tools/review-272/ci/auditoria.txt ;;
  regression) tests_from tools/review-272/ci/regresion.txt ;;
  shots)
    : > "$out/shots/index.tsv"
    while IFS= read -r line; do
      case "$line" in ''|\#*) continue ;; esac
      label=${line%% *}; rest=${line#* }
      cls=${rest%% *}; props=${rest#* }; [ "$props" = "$rest" ] && props=""
      rm -rf app/build/screenshots
      start=$(date +%s)
      $G :app:testDebugUnitTest --tests "$cls" $props > "$out/shots/$label.log" 2>&1
      code=$?
      tail -n 120 "$out/shots/$label.log" > "$out/shots/$label.tail.log"; rm -f "$out/shots/$label.log"
      mkdir -p "$out/shots/$label"
      if [ -d app/build/screenshots ]; then cp -r app/build/screenshots/. "$out/shots/$label/"; fi
      n=$(find "$out/shots/$label" -name '*.png' | wc -l)
      printf '%s\t%s\t%s\t%s\t%s\n' "$label" "$code" "$(( $(date +%s) - start ))" "$n" "$cls $props" >> "$out/shots/index.tsv"
      mkdir -p "$out/shots/xml/$label"; cp app/build/test-results/testDebugUnitTest/*.xml "$out/shots/xml/$label/" 2>/dev/null || true
    done < tools/review-272/ci/shots.txt
    ;;
esac
exit 0
