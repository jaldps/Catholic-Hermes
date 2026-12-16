#!/usr/bin/env bash
set -euo pipefail

# Run from the repository root. Export KOTLIN_LIB (2.2.21 compiler lib
# directory, including kotlin-compiler-embeddable and runtime dependencies)
# and ANNOTATIONS_JAR (JetBrains annotations), then run via bash.
here=$(cd -- "$(dirname -- "$0")" && pwd)
scratch=$(mktemp -d)
trap 'rm -rf -- "$scratch"' EXIT
base=376a53c8479bf85f1172293a3a60d498f6bdd520
candidate=ddc700aedbb6b030c0f9cd06de5f9eb45359a382
src=app/src/main/java/com/example/ui/screens
stdlib="${KOTLIN_LIB:?}/kotlin-stdlib-2.2.21.jar"
java_bin="${JAVA_BIN:-java}"

git show "$base:app/src/main/java/com/example/data/models/Language.kt" > "$scratch/Language.kt"
git show "$base:$src/RosaryScreen.kt" | awk 'BEGIN{print "package com.example.ui.screens\nimport com.example.data.models.AppLanguage"} NR>=160&&NR<=164 || NR>=270&&NR<=333' > "$scratch/Common.kt"
while IFS= read -r path; do
    file=${path##*/}
    case "$file" in
        NovenaCatalog.kt|NovenaCompleteEdition.kt) continue ;;
        NovenaPrayerCounters.kt)
            git show "$base:$path" | awk '/^import androidx|^import com.example.ui.design|^import com.example.ui.theme/{next} /^internal fun novenaCounterSaver/{skip=1} skip&&/^\)/{skip=0;next} skip{next} /^@Composable/{exit} {print}' > "$scratch/$file"
            ;;
        Novena*.kt) git show "$base:$path" > "$scratch/$file" ;;
    esac
done < <(git ls-tree -r --name-only "$base" "$src")
git show "$candidate:$src/NovenaOptionalPrayer.kt" > "$scratch/NovenaOptionalPrayer.kt"
cp "$here/Review.kt" "$scratch/Review.kt"

python3 "$here/replay.py" > "$scratch/input.tsv"
"$java_bin" -cp "$KOTLIN_LIB/*:${ANNOTATIONS_JAR:?}" org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
    -no-stdlib -no-reflect -classpath "$stdlib" -d "$scratch/model.jar" "$scratch/"*.kt
"$java_bin" -cp "$scratch/model.jar:$stdlib" com.example.ui.screens.ReviewKt < "$scratch/input.tsv" > "$scratch/observations.tsv"
# Input order is immaterial to the checks. Normalize it for the published evidence.
LC_ALL=C sort "$scratch/observations.tsv"
