# Offline voice sources

The voice catalog pins the publisher revision, SHA-256 and length of each original ONNX file and JSON configuration. Catholic1 fetches them directly from the publisher when a user installs a voice. Its adapter appends the metadata needed by Sherpa and generates the token table on the device. The APK contains the licenses and attributions in `assets/piper/`.

- **Sharvard.** The [pinned card](https://huggingface.co/rhasspy/piper-voices/blob/670c4b326e8dfbdbbe6c14a9c5f56d4bb93dcd05/es/es_ES/sharvard/medium/MODEL_CARD) identifies the newer Hi-Fi TTS fine-tune. The [Sharvard Corpus](https://datashare.ed.ac.uk/handle/10283/574) is by Vincent Aubanel, Maria Luisa Garcia Lecumberri and Martin Cooke under [CC BY 3.0](https://creativecommons.org/licenses/by/3.0/). The base uses Cori Samuel's recordings in NVIDIA Corporation's [Hi-Fi TTS](https://www.openslr.org/109/) under [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/). Speaker IDs 0 and 1 are the male and female voices.
- **LJ Speech.** Bryce Beattie trained the [pinned model](https://huggingface.co/rhasspy/piper-voices/blob/670c4b326e8dfbdbbe6c14a9c5f56d4bb93dcd05/en/en_US/ljspeech/medium/MODEL_CARD) on the [public-domain LJ Speech recordings](https://keithito.com/LJ-Speech-Dataset/).
- **Miro (pt-BR).** TigreGotico Lda publishes the [pinned original](https://huggingface.co/Phoonnx/pipertts_pt-BR_miro/blob/bb3c79a323d3538b528df60508343cfdf37f3def/README.md) under [CC BY-NC-ND 4.0](https://creativecommons.org/licenses/by-nc-nd/4.0/). The catalog uses this voice for the free, noncommercial edition.

## Corresponding source for the standalone phonemizer

The Android app invokes the executable as a text filter over standard input and output. The filter receives plain UTF-8 text and writes Unicode IPA codepoints. Sherpa-ONNX [2.0.3](https://github.com/k2-fsa/sherpa-onnx/tree/v2.0.3) handles synthesis and stays in the main app.

The executable `libcatholic_phonemize.so` is packaged for the four Android ABIs. It and the eSpeak NG pronunciation data are distributed under [GPL-3.0-or-later](COPYING). The matching sources and build scripts are available here and in the pinned upstream repositories.

- [Command-line entry point](phonemize.cc)
- [Piper Phonemize v1.6.1 source archive](https://github.com/csukuangfj/piper-phonemize/archive/5f92f0be450da6d26bf0321f814411b1369f1e49.tar.gz), including its bundled dependencies and build configuration
- [eSpeak NG fork source archive](https://github.com/csukuangfj/espeak-ng/archive/ed530aa113046142eb5115cf2fc9157854d0ffe1.tar.gz), including pronunciation dictionaries and data sources
- [Android build script](build-phonemizer.sh) and [pronunciation data selection](select-phoneme-data.py)

To reproduce the packaged executables and data on Linux, install Android NDK r28c and run:

```sh
tools/piper/build-phonemizer.sh /path/to/android-ndk-r28c/toolchains/llvm/prebuilt/linux-x86_64
```

The script verifies the official upstream prebuilt inputs before linking and copies the needed pronunciation data from the upstream AAR.
