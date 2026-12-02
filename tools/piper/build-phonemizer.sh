#!/usr/bin/env bash
set -euo pipefail

# Rebuild the standalone phonemizer. Pass the LLVM prebuilt directory of NDK
# r28c, e.g. .../android-ndk-r28c/toolchains/llvm/prebuilt/linux-x86_64.
llvm=${1:?Pass the Android NDK LLVM prebuilt directory}
script_dir=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
app_src=$(cd "$script_dir/../../app/src/main" && pwd)
scratch=$(mktemp -d)
trap 'rm -rf "$scratch"' EXIT

fetch() {
  local file=$1 digest=$2
  curl --http1.1 --fail --location --silent --show-error --retry 3 \
    "https://github.com/csukuangfj/piper-phonemize/releases/download/v1.6.1/$file" -o "$scratch/$file"
  printf '%s  %s\n' "$digest" "$scratch/$file" | sha256sum --check --status
}
lib=piper-phonemize-v1.6.1-android-static-lib.tar.bz2
aar=piper-phonemize-1.6.1.aar
fetch "$lib" 9c9baf4d8a01d117d9a8f88c3c7e7b0becbb2f083dec857a01bb6074b70d653d
fetch "$aar" e8cf1b31c85a199f3258144bc5c4c23b1ce942c3e5ed7fea7dd0d4227980e285
tar -xjf "$scratch/$lib" -C "$scratch"

# Keep the executable (whose .so suffix allows APK native executable
# extraction) separate from the app and the synthesis library. No JNI.
abis=(arm64-v8a armeabi-v7a x86 x86_64)
targets=(aarch64-linux-android armv7a-linux-androideabi i686-linux-android x86_64-linux-android)
for i in "${!abis[@]}"; do
  abi=${abis[$i]}
  mkdir -p "$app_src/jniLibs/$abi"
  out="$app_src/jniLibs/$abi/libcatholic_phonemize.so"
  libs="$scratch/libs/$abi"
  "$llvm/bin/clang++" --target="${targets[$i]}24" -std=c++17 -O2 -static-libstdc++ \
    -Wl,-z,max-page-size=16384 -I "$scratch/include" "$script_dir/phonemize.cc" \
    -Wl,--start-group "$libs/libpiper_phonemize_cxx_api.a" "$libs/libpiper_phonemize_core.a" \
    "$libs/libespeak-ng.a" "$libs/libucd.a" -Wl,--end-group -llog -lm -o "$out"
  "$llvm/bin/llvm-strip" --strip-unneeded "$out"
done

# Keep only the pronunciation data for the three supported language families.
mkdir -p "$app_src/assets/piper"
python3 "$script_dir/select-phoneme-data.py" "$scratch/$aar" "$app_src/assets/piper/espeak-ng-data.zip"
