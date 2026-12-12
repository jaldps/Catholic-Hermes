#!/usr/bin/env bash
set -euo pipefail
base=fee2bfd7cbe6ce079650f4557c3fed9ae70d52f0
revision=${1:?Pass Git revision}
asset=${2:?Pass candidate asset file or directory}
mode=${3:-238}
here=$(cd -- "$(dirname -- "$0")" && pwd)
scratch=$(mktemp -d)
trap 'rm -rf -- "$scratch"' EXIT
src=app/src/main/java/com/example/ui/screens
lib=${KOTLIN_LIB:?Pass Kotlin 2.2.21 compiler library directory}
java_bin=${JAVA_BIN:-java}
git show "$base:app/src/main/java/com/example/data/models/Language.kt" > "$scratch/Language.kt"
git show "$base:$src/RosaryScreen.kt" | awk 'BEGIN{print "package com.example.ui.screens\nimport com.example.data.models.AppLanguage"} NR>=160&&NR<=165 || NR>=271&&NR<=334' > "$scratch/Common.kt"
while IFS= read -r path; do
    file=${path##*/}
    case "$file" in
        NovenaCatalog.kt|NovenaCompleteEdition.kt) continue ;;
        NovenaPrayerCounters.kt)
            git show "$base:$path" | awk '/^import androidx|^import com.example.ui.design|^import com.example.ui.theme/{next} /^internal fun novenaCounterSaver/{skip=1} skip&&/^\)/{skip=0;next} skip{next} /^@Composable/{exit} {print}' > "$scratch/$file"
            ;;
        NovenaLot61Sequences.kt) git show "$revision:$path" > "$scratch/$file" ;;
        Novena*.kt) git show "$base:$path" > "$scratch/$file" ;;
    esac
done < <(git ls-tree -r --name-only "$base" "$src")
if [[ "$mode" == historical || "$mode" == atocha ]]; then
    cp "$here/CheckHistoricalRituals.kt" "$scratch/"
else
    cp "$here/Check238.kt" "$scratch/"
fi
"$java_bin" -cp "$lib/*:${ANNOTATIONS_JAR:?}" org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
    -no-stdlib -no-reflect -classpath "$lib/kotlin-stdlib-2.2.21.jar" -d "$scratch/model.jar" "$scratch/"*.kt
if [[ "$mode" == historical || "$mode" == atocha ]]; then
    python3 "$here/replay-historical-input.py" "$asset" |
        "$java_bin" -cp "$scratch/model.jar:$lib/kotlin-stdlib-2.2.21.jar" com.example.ui.screens.CheckHistoricalRitualsKt "$mode"
    exit
fi
python3 -c 'import base64,json,sys
for d in json.load(open(sys.argv[1]))["days"]:
    for l,b in d["prayer"].items():
        print(l,d["dayNumber"],base64.b64encode(b.encode()).decode(),sep="\t")' "$asset" |
    "$java_bin" -cp "$scratch/model.jar:$lib/kotlin-stdlib-2.2.21.jar" com.example.ui.screens.Check238Kt
