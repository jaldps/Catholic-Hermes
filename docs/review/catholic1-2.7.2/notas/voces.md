# Voces sin conexión: 6 opciones por idioma (ES, EN, PT-BR) con licencia verificable

Prefijo de hallazgos: **VOZ-**. Auditoría de Catholic1 2.7.2 (commit bb112e6e) + rama sin fusionar `origin/ext/oratorio-bt-latencia` (commit 54b8691, Supertonic 3).
Método: inspección estática del repo (solo lectura) y fuentes externas (Hugging Face vía WebFetch, GitHub raw/releases vía curl). Desde este entorno `curl` a huggingface.co está bloqueado por el proxy (403): las fichas de HF se leyeron con WebFetch, que devuelve un resumen/cita por un modelo auxiliar; las citas abajo son las que devolvió. No he escuchado ninguna muestra: nada de lo que digo sobre expresividad procede de escucha propia. Una revisión de IA no es una revisión jurídica: las conclusiones de licencia deben confirmarse con asesoría si la app se distribuye comercialmente.

---

## 1. Motor actual (inspección estática)

| Pieza | Qué hace hoy | Evidencia |
|---|---|---|
| Dependencia | `com.k2fsa:sherpa-onnx-static-link-onnxruntime:2.0.3@aar` | app/build.gradle.kts:104 |
| Familia de modelo | Solo **VITS/Piper**: `OfflineTtsVitsModelConfig` con `model.onnx` + `tokens.txt`, 2 hilos, un solo motor caliente | PiperNativeSynthesis.kt `engineFor` |
| Fonemas | Programa aparte `libcatholic_phonemize.so` (piper-phonemize + eSpeak NG, GPL) que devuelve códigos IPA; se pasan con `GenerationConfig.phonemeCodepoints` | PiperPhonemes.kt; PiperNativeSynthesis.kt `writeSpeech` |
| Datos eSpeak | `en`, `en-US`, `es`, `es-419`, `pt`, `pt-BR` presentes | `unzip -l app/src/main/assets/piper/espeak-ng-data.zip` |
| Preparación | Lee `model.onnx.json`, escribe `tokens.txt` con alias de uso privado para clusters multi-codepoint y **añade metadatos al final del ONNX** (campo 14) | PiperModelDefinition.kt `prepareSherpaFiles` |
| Catálogo | `enum PiperVoicePack`: idioma, id, título, acento, géneros por `sid`, URL HF fijada a revisión, bytes y SHA-256 de `.onnx` y `.json`, crédito, URL de ficha | PiperVoicePack.kt |
| Instalación | Descarga a `noBackupFilesDir/piper-v1/<model>.partial`, verifica longitud exacta y SHA-256, marca `verified-<sha>.<sha>`, renombrado atómico | PiperVoiceStore.kt `download`/`fetch` |
| Comprobación de locutores | `tts.numSpeakers() != pack.genders.size` → error | PiperNativeSynthesis.kt |
| Impacto APK | Ninguno por voz (todo se descarga); en el APK solo van eSpeak (~0,5 MB) y licencias | assets/piper |

Catálogo actual (11 paquetes): Sharvard (es_ES, M+F), Ald (es_MX, M), Laura (es_MX, F), LJ Speech (en_US, F), Cori (en_GB, F), Norman (en_US, M), John (en_US, M), Miro (pt_BR, M), Cadu (pt_BR, M), Dii (pt_BR, F), Tugão (pt_PT, F).

### Qué familias puede ejecutar sherpa-onnx 2.0.3 (fuente externa)

API Kotlin de la etiqueta v2.0.3 (https://raw.githubusercontent.com/k2-fsa/sherpa-onnx/v2.0.3/sherpa-onnx/kotlin-api/Tts.kt) define `OfflineTtsModelConfig` con: `vits`, `matcha`, `kokoro`, `zipvoice`, `kitten`, `pocket`, `supertonic`. `GenerationConfig` tiene `phonemeCodepoints`, `numSteps`, `extra`, `referenceAudio`.

- **Kokoro**: en 2.0.3 ya no hay eSpeak interno. `offline-tts-kokoro-model-config.cc` (v2.0.3) avisa literalmente: *"--kokoro-data-dir is deprecated and ignored in sherpa-onnx >= v2.0.0. Please use --kokoro-lexicon or GenerationConfig.phoneme_codepoints with an external phonemizer (e.g. piper_phonemize) instead."* y *"--kokoro-lang is deprecated and ignored"*. `offline-tts-kokoro-impl.h` (v2.0.3) tiene la ruta `phoneme_codepoints`. **Conclusión: el fonemizador externo que la app ya tiene es exactamente lo que sherpa recomienda; Kokoro ES/PT es viable con el motor actual añadiendo una rama `kokoro` en `engineFor`.** El lexicón (solo en/zh) descarta palabras fuera de vocabulario (`SHERPA_ONNX_LOGE("OOV word skipped: ...")`, offline-tts-kokoro-impl.h:749-753): también para inglés conviene usar `phonemeCodepoints`, o se perderían nombres bíblicos.
- La doc de sherpa (https://k2-fsa.github.io/sherpa/onnx/tts/pretrained_models/kokoro.html) dice del multi-lang v1.0: *"It is a multi-lingual model, but we only add English and Chinese support for it."* Eso se refiere al lexicón; con códigos IPA externos el modelo acepta cualquier símbolo de su `tokens.txt`.
- `tokens.txt` de `csukuangfj/kokoro-int8-multi-lang-v1_0` (leído por WebFetch) contiene los IPA que eSpeak usa en ES/PT: `ɾ ʎ ɲ β ð ɣ ʝ ɐ ɨ ʊ ŋ` y la tilde combinante U+0303 (id 17), además de `ˈ ˌ ː`. Todos son de un solo codepoint: no hace falta el truco de alias de Piper. Hay que hacer un prototipo para confirmar que la salida de piper-phonemize coincide con la de misaki+eSpeak usada al entrenar (VOICES.md: ES usa *"espeak-ng `es`"* y PT *"espeak-ng `pt-br`"* como fallback).
- **Supertonic 3**: soportado (`OfflineTtsSupertonicModelConfig`), la rama 54b8691 ya lo usa. https://k2-fsa.github.io/sherpa/onnx/tts/supertonic.html: 31 idiomas incluidos inglés, español y portugués.
- **Kitten**: solo inglés (*"KittenTTS is a compact English text-to-speech model."*, https://k2-fsa.github.io/sherpa/onnx/tts/kitten.html).
- **Pocket / ZipVoice**: clonación *zero-shot* con audio de referencia (*"uses a short reference audio clip to clone the target voice"*, https://k2-fsa.github.io/sherpa/onnx/tts/pocket.html). Descartadas: exigen una voz de referencia con derechos propios y abren riesgo de clonación.
- **Matcha**: soportado, pero los modelos publicados en la doc son en/zh; no aporta voces ES/PT.

Tamaños verificados con `curl -I` a las descargas oficiales de https://github.com/k2-fsa/sherpa-onnx/releases/tag/tts-models: `kokoro-int8-multi-lang-v1_0.tar.bz2` 132 353 410 B; `kokoro-multi-lang-v1_0.tar.bz2` 349 886 476 B; `kokoro-int8-multi-lang-v1_1.tar.bz2` 147 052 523 B (la doc lo describe como chino+inglés, 103 locutores, sin tabla publicada: no verifiqué si incluye voces ES/PT, así que uso v1_0); `sherpa-onnx-supertonic-3-tts-int8-2026-05-11.tar.bz2` 128 774 318 B.

---

## 2. Rama 54b8691 (Supertonic 3) y su licencia

**Qué hace la rama.** Añade `Supertonic.kt` con 7 archivos fijados a la revisión `cca5a0e6…` de `csukuangfj2/sherpa-onnx-supertonic-3-tts-int8-2026-05-11`, cada uno con bytes y SHA-256. Total 145 295 768 B (lo recalculé: la suma de las partes da exactamente esa cifra). Una sola descarga compartida (`storageName = "supertonic-3"`) para tres entradas `SUPERTONIC_ES/EN/PT`, con 10 locutores (0-4 F, 5-9 M), 5 pasos, `extra = mapOf("lang" to code)`. Un diálogo exige pulsar "Acepto y descargo" tras leer `supertonic-license.txt`. La rama incluye muestras `es/en/pt.mp3` en docs/projects/rendimiento/escucha/supertonic (fuera del APK).

**Licencia.** `app/src/main/assets/supertonic-license.txt` (rama) es la **BigScience Open RAIL-M License, "dated August 18, 2022"**. La ficha oficial (https://huggingface.co/Supertone/supertonic-3) dice *"License: openrail"* y *"The accompanying model is released under the OpenRAIL-M License."*; el LICENSE de la revisión fijada (https://huggingface.co/Supertone/supertonic-3/blob/3cadd1ee6394adea1bd021217a0e650ede09a323/LICENSE) tiene el mismo título y fecha, con un Anexo A de 13 restricciones (a)-(m), sin cláusula no comercial ni añadidos de Supertone (comparación hecha por WebFetch, no línea a línea).

Lo que permite y exige (citas del archivo de la rama):
- **Uso y redistribución, también comercial:** §2 *"perpetual, worldwide, non-exclusive, no-charge, royalty-free, irrevocable copyright license to reproduce, prepare, publicly display, publicly perform, sublicense, and distribute ... the Model"*. §3 (patentes) incluye *"offer to sell, sell"*. No hay restricción no comercial. **Sí permite integrarlo en una app gratuita y descargarlo.**
- **Condiciones de redistribución (§4):** (a) las restricciones de uso del §5 *"MUST be included as an enforceable provision by You in any type of legal agreement ... governing the use and/or distribution"*, y hay que avisar a los usuarios; (b) entregar copia de la licencia; (c) marcar los archivos modificados; (d) conservar los avisos de copyright y atribución.
- **Restricciones de uso (Anexo A):** las relevantes para la app son (e) no difundir contenido *"without expressly and intelligibly disclaiming that the information and/or content is machine generated"* y (g) no suplantar a nadie (*deepfakes*). Las demás (menores, difamación, decisiones automatizadas, consejo médico…) no chocan con leer oraciones.
- **§7:** el licenciante se reserva *"the right to restrict (remotely or otherwise) usage of the Model in violation of this License"* y pide *"reasonable efforts to use the latest version of the Model"*.
- **§6 (salida):** *"Licensor claims no rights in the Output"*.
- **Atribución:** la ficha muestra *"Copyright (c) 2026 Supertone Inc."*.
- **Datos de entrenamiento:** la ficha no dice nada de su licencia ni del consentimiento de los locutores. Declara *"about 99M parameters"*, *"fixed preset voice styles"* y etiquetas *"`<laugh>`, `<breath>`, and `<sigh>`"*.
- **Voces:** `voice_styles/` de la ficha tiene exactamente F1-F5 y M1-M5 (https://huggingface.co/Supertone/supertonic-3/tree/main/voice_styles). La ficha no define F/M; el orden 0-4 = F, 5-9 = M en `voice.bin` lo afirma la rama y no lo pude verificar.
- **Repo de conversión:** su `LICENSE` es **MIT** (*"Copyright (c) 2025 Supertone Inc."*, https://huggingface.co/csukuangfj2/sherpa-onnx-supertonic-3-tts-int8-2026-05-11/blob/main/LICENSE). Es la licencia del código de ejemplo y no cubre los pesos; la ficha oficial separa ambas. El README de la rama ya lo advierte correctamente.
- **Frecuencia:** la doc de sherpa (supertonic-3-es.html) dice *"24000"*, pero `tts.json` del repo fijado dice `"sample_rate": 44100` (dos veces). La rama usa 44 100 en la identidad de caché y el WAV toma `audio.sampleRate`, así que es coherente. El error está en la doc de sherpa.
- **Acento:** la ficha lista solo `es (Spanish)` y `pt (Portuguese)`; **no documenta si es pt-BR o pt-PT ni la variante del español.** Hay que juzgarlo escuchando `pt.mp3` y `es.mp3` de la rama.

**Veredicto.** Supertonic 3 es "sin regalías con restricciones de uso", no "libre de derechos" en sentido estricto. Puede usarse en la app si se cumplen §4.a y §4.d y se señala la voz como sintética (ver VOZ-02 y VOZ-03). Lo clasifico como **recomendable con condiciones**.

---

## 3. Recomendación: 6 voces por idioma

Leyenda de compatibilidad: **YA** = mismo motor y mismo código (solo una entrada nueva en `PiperVoicePack`). **K** = sherpa 2.0.3 ya lo soporta, pero falta una rama `kokoro` en `engineFor` que reutilice el fonemizador actual (sin runtime nuevo). **S** = Supertonic, código listo en la rama 54b8691.

Paquetes compartidos (una descarga cubre varios idiomas):
- **Kokoro-82M v1.0 int8** (una descarga para EN+ES+PT, 54 locutores): `model.int8.onnx` 114 MB + `voices.bin` 28,2 MB + `tokens.txt` 687 B ≈ **142 MB** (listado de https://huggingface.co/csukuangfj/kokoro-int8-multi-lang-v1_0/tree/main; los lexicones, `dict/` y `espeak-ng-data/` no hacen falta). Licencia **Apache-2.0**: ficha https://huggingface.co/hexgrad/Kokoro-82M, *"License: apache-2.0"*, *"With Apache-licensed weights, Kokoro can be deployed anywhere from production environments to personal projects."*; LICENSE del repo de conversión: *"Apache License, Version 2.0, January 2004"*. Atribución sugerida: «Kokoro-82M · hexgrad · Apache-2.0 (conversión sherpa-onnx: csukuangfj)» y copia de la licencia Apache en assets.
- **Supertonic 3 int8** (una descarga para EN+ES+PT, 10 locutores): 145 295 768 B, OpenRAIL-M, atribución «Supertonic 3 · © 2026 Supertone Inc. · BigScience OpenRAIL-M».

Los `sid` de Kokoro son los de la tabla de kokoro-multi-lang-v1_0 (https://k2-fsa.github.io/sherpa/onnx/tts/pretrained_models/kokoro.html). Para la variante int8 supongo el mismo `voices.bin` (el README del repo dice que se genera *"from the official `Kokoro-82M/voices` directory"*); hay que confirmarlo con `numSpeakers()==54` y una muestra por `sid`. Las notas de calidad de Kokoro son las de VOICES.md (https://huggingface.co/hexgrad/Kokoro-82M/blob/main/VOICES.md): *"Overall Grade"* y rasgos según el autor, no escucha propia. VOICES.md advierte: *"Support for non-English languages may be absent or thin due to weak G2P and/or lack of training data."* y no da nota a las voces ES/PT.

### Español (3 F + 3 M)

| # | Familia | Modelo / locutor | Género | Acento | Calidad | Descarga | Licencia (fuente) | Atribución | Expresividad (documentada) | Compatibilidad | URL oficial |
|---|---|---|---|---|---|---|---|---|---|---|---|
| 1 | Kokoro | `ef_dora` (sid 28) | F (VOICES.md) | "Spanish", variante no documentada; fallback eSpeak `es` (peninsular) | sin nota publicada | paquete Kokoro compartido ≈142 MB | Apache-2.0 (ficha hexgrad) | Kokoro-82M · hexgrad | ninguna documentada para ES | K (eSpeak `es`) | https://huggingface.co/csukuangfj/kokoro-int8-multi-lang-v1_0/tree/main |
| 2 | Supertonic 3 | F (elegir de F1-F5 escuchando es.mp3 de la rama) | F (nombre de archivo) | no documentado | int8, 44,1 kHz | paquete Supertonic compartido 145,3 MB | OpenRAIL-M con restricciones (ficha Supertone) | © 2026 Supertone Inc. | etiquetas `<laugh>`, `<breath>`, `<sigh>` (ficha) | S | https://huggingface.co/csukuangfj2/sherpa-onnx-supertonic-3-tts-int8-2026-05-11/tree/cca5a0e6c96e1d2c720986bf7e75fcc81dee3ae4 |
| 3 | Supertonic 3 | otra F de F1-F5 | F | no documentado | int8 | (mismo paquete) | OpenRAIL-M | ídem | ídem | S | ídem |
| 4 | Kokoro | `em_alex` (sid 29) | M (VOICES.md) | como #1 | sin nota | (paquete Kokoro) | Apache-2.0 | Kokoro-82M · hexgrad | no documentada | K | como #1 |
| 5 | Supertonic 3 | M (elegir de M1-M5) | M | no documentado | int8 | (paquete Supertonic) | OpenRAIL-M | ídem | ídem | S | como #2 |
| 6 | Piper | `es_ES-davefx-medium` | **no documentado** (dataset "dave" de OHF-Voice); confirmar escuchando `samples/` | es_ES | medium, 22,05 kHz | 63,2 MB + 4,82 kB | Dataset CC0: MODEL_CARD *"License: CC0"*; base *"rdh base model (... nl_BE, one Flemish speaker, CC0)"* (https://huggingface.co/rhasspy/piper-voices/blob/main/es/es_ES/davefx/medium/MODEL_CARD) | No obligatoria (CC0); cortesía: «OHF-Voice voice-datasets» | no documentada | **YA** | https://huggingface.co/rhasspy/piper-voices/tree/main/es/es_ES/davefx/medium |

Alternativas limpias para ES: Sharvard F/M (ya en la app, CC BY 3.0 + CC BY 4.0), Ald (ya en la app, Unlicense/CC0), `em_santa` (sid 53, M, Apache-2.0; en inglés la voz análoga `am_santa` tiene nota *"D-"*, probablemente una voz temática). **Respuesta honesta:** solo con licencias sin restricciones de uso (Apache/CC0/CC-BY) el español tiene hoy **2 femeninas** (ef_dora y Sharvard F, que no te gusta); la tercera femenina expresiva solo llega con Supertonic (OpenRAIL-M).

### Inglés (3 F + 3 M, todas Kokoro, Apache-2.0, misma descarga)

| # | Locutor (sid) | Género | Acento | Nota VOICES.md | Rasgos VOICES.md | Compatibilidad |
|---|---|---|---|---|---|---|
| 1 | `af_heart` (3) | F | en-US | **A** | ❤️ | K (eSpeak `en-US`; evitar el lexicón, que descarta palabras fuera de vocabulario) |
| 2 | `af_bella` (2) | F | en-US | **A-** (Target A, "HH hours") | 🔥 | K |
| 3 | `bf_emma` (21) | F | en-GB | **B-** (Target B, "HH hours") | — | K (eSpeak `en`) |
| 4 | `am_fenrir` (14) | M | en-US | C+ | — | K |
| 5 | `am_michael` (16) | M | en-US | C+ | — | K |
| 6 | `am_puck` (18) | M | en-US | C+ | — | K |

Datos comunes: descarga compartida ≈142 MB; licencia Apache-2.0 (https://huggingface.co/hexgrad/Kokoro-82M); atribución «Kokoro-82M · hexgrad»; URL https://huggingface.co/csukuangfj/kokoro-int8-multi-lang-v1_0/tree/main (o el archivo oficial https://github.com/k2-fsa/sherpa-onnx/releases/download/tts-models/kokoro-int8-multi-lang-v1_0.tar.bz2, 132 353 410 B). Suplentes: `af_nicole` (6, F, B-, 🎧), `bm_george` (26, M, en-GB, C), `bm_fable` (25, M, en-GB, C). VOICES.md pone las masculinas por debajo de las femeninas (ninguna pasa de C+). Si se buscan masculinas más naturales, la alternativa son las M1-M5 de Supertonic (OpenRAIL-M).

### Portugués de Brasil (3 F + 3 M)

| # | Familia | Modelo / locutor | Género | Acento | Calidad | Descarga | Licencia (fuente) | Atribución | Expresividad | Compatibilidad | URL oficial |
|---|---|---|---|---|---|---|---|---|---|---|---|
| 1 | Kokoro | `pf_dora` (sid 42) | F | **pt-BR** (VOICES.md: "Brazilian Portuguese", eSpeak `pt-br`) | sin nota | paquete Kokoro | Apache-2.0 | Kokoro-82M · hexgrad | no documentada | K (eSpeak `pt-BR`) | como ES#1 |
| 2 | Supertonic 3 | F de F1-F5 | F | **"Portuguese", variante no documentada** (comprobar en pt.mp3 que suena brasileña) | int8 | paquete Supertonic | OpenRAIL-M | © 2026 Supertone Inc. | etiquetas no verbales (ficha) | S | como ES#2 |
| 3 | Supertonic 3 | otra F | F | ídem | int8 | ídem | OpenRAIL-M | ídem | ídem | S | ídem |
| 4 | Kokoro | `pm_alex` (sid 43) | M | pt-BR | sin nota | paquete Kokoro | Apache-2.0 | ídem | no documentada | K | ídem |
| 5 | Supertonic 3 | M de M1-M5 | M | no documentado | int8 | ídem | OpenRAIL-M | ídem | ídem | S | ídem |
| 6 | Piper | `pt_BR-faber-medium` | **no documentado** en la ficha ni en OHF-Voice; confirmar escuchando | pt_BR | medium | 63,2 MB + 6,26 kB | Dataset *"License: CC0"*; base *"U.S. English hifi_tts_92 ... (the voice of Cori Samuel, Hi-Fi TTS reader 92)"* (https://huggingface.co/rhasspy/piper-voices/blob/main/pt/pt_BR/faber/medium/MODEL_CARD); Hi-Fi TTS es CC BY 4.0 según el NOTICE de la app | «Hi-Fi TTS (NVIDIA), lectora 92 Cori Samuel · CC BY 4.0» (la misma que ya lleva Tugão) | no documentada | **YA** | https://huggingface.co/rhasspy/piper-voices/tree/main/pt/pt_BR/faber/medium |

Alternativas limpias para PT-BR: `pt_BR-jeff-medium` (CC0, base rdh CC0, género no documentado), `pm_santa` (sid 44, M), Cadu (ya en la app). **Respuesta honesta:** con licencias sin restricciones de uso solo hay **1 femenina pt-BR** (pf_dora). Las demás femeninas pt-BR verificables son Dii (no comercial, sin derivados, ver VOZ-01) o Supertonic (OpenRAIL-M, acento sin documentar). La calidad de pf_dora/pm_alex no tiene nota publicada y su fonética depende de eSpeak.

**Nota del encargo:** `pt_BR-faber` **no es multilocutor** (MODEL_CARD: *"Speakers: 1"*). `es_ES-sharvard` sí tiene 2 locutores (ya en la app); `en_US-libritts_r` tiene *"Speakers: 904"* y `en_GB-vctk` *"Speakers: 109"*, pero esos dos quedan en "condicionadas" por su linaje (abajo).

---

## 4. Descartadas o condicionadas (motivo y fuente)

| Voz | Motivo | Cita / fuente |
|---|---|---|
| es_MX **Laura** (en el catálogo actual) | No comercial | *"License: cc-by-nc-4.0"*; *"No se permite el uso comercial"* (https://huggingface.co/HirCoir/Piper-TTS-Laura) |
| pt_BR **Dii** y pt_BR/es_ES/pt_PT **Miro** (Dii y Miro pt_BR en el catálogo actual) | No comercial y sin derivados | Dii: *"License: cc-by-nc-nd-4.0"*, *"You may use and share this model for non-commercial purposes only."* (https://huggingface.co/Phoonnx/pipertts_pt-BR_dii); Miro es_ES: *"License: cc-by-nc-nd-4.0"*, dataset llamado *"tts-train-synthetic-miro_es-ES"* (https://huggingface.co/OpenVoiceOS/pipertts_es-ES_miro) |
| Meta **MMS** (vits-mms-spa/por/eng) | No comercial | *"License: cc-by-nc-4.0"* (https://huggingface.co/facebook/mms-tts) |
| en_US **hfc_female / hfc_male** | Dataset no comercial | *"License: https://creativecommons.org/licenses/by-nc-sa/4.0/deed.en"* (MODEL_CARD hfc_female) |
| en_US **ryan** | Dataset no comercial | *"License: CC BY-NC-SA 4.0"* (MODEL_CARD ryan/high) |
| en_US **lessac** | Dataset solo para investigación | Licencia Blizzard 2013: *"to use the Materials exclusively for Research Purposes only"*; excluye *"any commercial purpose, including the development ... of voice synthesis"* (https://www.cstr.ed.ac.uk/projects/blizzard/2013/lessac_blizzard2013/license.html) |
| **Linaje lessac** (condicionadas): en_US **libritts_r** (*"Fine-tuned from English lessac medium on train-clean-360."*), en_GB **vctk** (*"Finetuned from U.S. English lessac voice (medium quality)."*), es_AR **daniela** (*"Finetuned from U.S. English lessac voice (high quality)."*, además CC BY-SA 4.0) | El dataset propio es CC BY 4.0 / BY-SA, pero los pesos parten de un modelo entrenado con datos solo para investigación. No sé si esa restricción se hereda; no recomendables sin opinión jurídica | MODEL_CARDs en rhasspy/piper-voices (main) |
| pt_BR **edresson** (low) | Calidad low (16 kHz) y base `ryan` low (dataset NC-SA) | *"Finetuned from U.S. English Ryan voice (low quality)."*, *"16,000Hz"* |
| es_MX **claude** (high) | Procedencia no verificable: la ficha dice Apache-2.0 y remite a un Space que no declara licencia ni origen de las grabaciones | *"License: apache-2.0"* (MODEL_CARD), Space HirCoir/Piper-TTS-Spanish sin licencia |
| es_ES **glados** | Imita a un personaje de videojuego comercial. No verifiqué su ficha; la descarto por precaución (derechos de imagen y voz) | listado sherpa Spanish |
| es_ES **carlfm** (x_low) | Licencia limpia (*"License: Public domain"*), pero calidad x_low; no sirve como voz "expresiva" | MODEL_CARD carlfm |
| **Pocket TTS / ZipVoice** | Clonación con audio de referencia; inglés/chino | doc sherpa |
| **Kitten** | Solo inglés; licencia no verificada en esta sesión | doc sherpa |

---

## 5. Integración en el catálogo actual

1. **Piper limpias (davefx, faber, jeff):** una entrada más en `PiperVoicePack` con `upstream` fijado a una revisión inmutable de rhasspy/piper-voices (la app usa `670c4b32…`; confirmar que esas voces existen en esa revisión o fijar una nueva), `modelBytes`/`modelSha256`/`configBytes`/`configSha256` calculados en una máquina con acceso a HF (**BLOQUEADO aquí**: el proxy rechaza huggingface.co), `genders` de un elemento y crédito. Cadu ya demuestra que las fichas OHF ("Requires Piper 1.5 or higher") funcionan con `PiperModelDefinition`.
2. **Kokoro (nuevo, sin runtime nuevo):**
   - Generalizar la descarga multiparte de la rama Supertonic (`Supertonic.parts`) a "paquete compartido por partes": `model.int8.onnx`, `voices.bin`, `tokens.txt`, cada uno con bytes y SHA-256 y revisión fijada de `csukuangfj/kokoro-int8-multi-lang-v1_0`. Desde aquí no pude calcular los SHA-256 (BLOQUEADO).
   - En `engineFor` añadir `model.kokoro = OfflineTtsKokoroModelConfig(model, voices, tokens)` sin `lexicon`, `lang` ni `dataDir`.
   - En `writeSpeech` pasar `phonemeCodepoints` de `PiperPhonemes.convert(context, voz, text)` con la voz eSpeak por idioma (`es`, `pt-BR`, `en-US`/`en`), sin los alias de Piper, que no hacen falta.
   - Ajustar la comprobación `numSpeakers() == genders.size` (54 locutores) a un mapa `sid → (idioma, género, nombre)` que exponga solo los 12-15 elegidos.
   - Nueva identidad de caché (`engine = "sherpa-onnx-2.0.3/kokoro-v1_0-int8/phonemes-1"`) en `NarrationAudioIdentity`.
   - Añadir el NOTICE y una copia de Apache-2.0 en assets.
3. **Supertonic:** la rama ya lo integra. Faltan los puntos de VOZ-02/03.
4. **APK:** sin impacto (todo se descarga). Disco del usuario: ≈142 MB (Kokoro) + 145 MB (Supertonic) + 63 MB por Piper. RAM: la regla de "un solo motor" de F1A sigue valiendo; el tamaño de archivo no mide la RAM: hay que medir PSS en el teléfono (**HARDWARE REQUIRED**).
5. **Selección automática:** `choosePiperSpeakers` asume locutores alternos dentro del paquete; para Kokoro conviene emparejar guía F con respuesta M del mismo idioma, como hace la rama con Supertonic (`(id + 5) % 10`).

### Riesgos
- **Datos de entrenamiento de Kokoro:** la ficha declara *"Synthetic audio[1] generated by closed[2] TTS models from large providers"* (nota [2]: *"No synthetic audio from open TTS models or "custom voice clones""*). Los pesos son Apache-2.0, pero parte del entrenamiento usa salidas de servicios cerrados cuyos términos no conozco. Es un riesgo reputacional y contractual bajo, no de licencia de los pesos.
- **Supertonic:** licencia de los datos y consentimiento de los locutores no documentados; §7 (restricción remota, "usar la última versión"); acento pt no documentado.
- **Clonación:** ninguna voz recomendada clona a una persona concreta a partir de audio del usuario. Pocket y ZipVoice quedan descartadas por eso. No ofrecer el Voice Builder de Supertone.
- **Calidad en portugués y español de Kokoro:** sin nota oficial; G2P de eSpeak; hay que probar nombres bíblicos y lecturas largas (**HARDWARE REQUIRED**: escucha en el teléfono).
- **Género de davefx, faber y jeff** no documentado: no etiquetarlo en la UI hasta confirmarlo escuchando.

---

## 6. Hallazgos

### VOZ-01
1 ID: VOZ-01
2 Severidad: P2
3 Pantalla: Ajustes → Voz de lectura → Voces sin conexión
4 Ruta: Ajustes → Voz de lectura → selector de paquete (ES: Laura; PT: Miro, Dii)
5 Pasos: abrir el selector en ES y en PT; ver créditos.
6 Esperado: catálogo "libre de derechos" usable en cualquier distribución (Play Store) sin restricción no comercial ni de derivados.
7 Observado: tres paquetes son no comerciales (Laura CC BY-NC 4.0; Miro y Dii CC BY-NC-ND 4.0). Dii prohíbe alterar el modelo, y la app añade metadatos al final del `.onnx` descargado (`weights.appendBytes(buildMetadata(metadata))`).
8 Evidencia: PiperVoicePack.kt (LAURA, MIRO, DII: crédito "CC BY-NC 4.0" / "CC BY-NC-ND 4.0"); assets/piper/NOTICE.txt; PiperModelDefinition.kt `prepareSherpaFiles`; fichas HF citadas en §4.
9 Archivo y líneas: app/src/main/java/com/example/data/audio/PiperVoicePack.kt (entradas MIRO, LAURA, DII); PiperModelDefinition.kt `prepareSherpaFiles`.
10 Causa probable: se priorizó la calidad sobre la licencia al elegir voces pt-BR y es-MX femeninas.
11 Solución: sustituirlas por las opciones de §3 (pf_dora, ef_dora, Supertonic F), o marcarlas como "uso no comercial" y retirarlas si la app llega a tener ingresos. Para paquetes ND, no modificar el `.onnx` (escribir los metadatos en otra copia no distribuida, o no ofrecer el paquete).
12 Riesgo de regresión: usuarios con esas voces elegidas perderían la preferencia; migrar a la alternativa del mismo género o al automático.
13 Esfuerzo: S (retirar) / M (sustituir con Kokoro).
14 Dependencias: integración de Kokoro o fusión de Supertonic.
15 Prueba de aceptación: `PROPUESTA DE PRUEBA: VoiceLicencePolicyTest` pasa; ninguna entrada de `PiperVoicePack` cita "NC" ni "ND".

### VOZ-02
1 ID: VOZ-02
2 Severidad: P3
3 Pantalla: Voces sin conexión → Supertonic 3 (rama 54b8691)
4 Ruta: selector de paquete → Supertonic 3 → Descargar → diálogo de licencia
5 Pasos: abrir el diálogo, aceptar, usar la voz en el Rosario.
6 Esperado: OpenRAIL-M §4.a exige que las restricciones del §5/Anexo A figuren *"as an enforceable provision ... in any type of legal agreement ... governing the use"* y que se avise a los usuarios; el Anexo A(e) pide declarar que el contenido difundido es generado por máquina.
7 Observado: la rama muestra la licencia y un botón "Acepto y descargo" (sí avisa), pero la descripción del paquete no dice "voz sintética"; la app solo usa esa etiqueta en los cantos latinos. No hay términos de uso de la app que incorporen el Anexo A.
8 Evidencia: `git show 54b8691 -- …/OfflineVoiceSettings.kt` (textos "Sin regalías, con restricciones de uso", `supertonic_accept`); `git grep -i 'sintétic' 54b8691` → solo SpiritualLifeScreen.kt:1900/1907.
9 Archivo y líneas: OfflineVoiceSettings.kt (rama), bloque `if (pack.supertonic)`.
10 Causa probable: se trató la licencia como un clic de aceptación, no como cláusula de los términos de la app.
11 Solución: añadir «Voz sintética generada por IA» a la descripción de Supertonic (y, por coherencia, de todas las voces sin conexión), y una línea en los términos/avisos de la app que remita al Anexo A. Es un cambio de texto de UI, no de contenido religioso.
12 Riesgo de regresión: bajo (solo texto).
13 Esfuerzo: S
14 Dependencias: fusión de la rama.
15 Prueba de aceptación: test de UI (VoiceSettingsUiTest) que encuentre el texto "voz sintética" en la tarjeta Supertonic en los 3 idiomas.

### VOZ-03
1 ID: VOZ-03
2 Severidad: P3
3 Pantalla: Avisos de licencias (NOTICE)
4 Ruta: Ajustes → Licencias / avisos de voces
5 Pasos: leer assets/piper/NOTICE.txt en la rama.
6 Esperado: §4.d *"retain all copyright, patent, trademark, and attribution notices"*: el aviso de copyright de Supertone y la procedencia de la conversión INT8 en el NOTICE de voces.
7 Observado: la rama no modifica NOTICE.txt; solo el crédito corto "Supertone · INT8 · OpenRAIL-M". El repo de conversión del que descarga la app incluye un LICENSE **MIT** (código de ejemplo) y no la OpenRAIL-M.
8 Evidencia: `git show 54b8691 --stat` (NOTICE.txt ausente); `git show 54b8691:app/src/main/assets/piper/NOTICE.txt | grep -i supert` → vacío; ficha Supertone *"Copyright (c) 2026 Supertone Inc."*; LICENSE del repo csukuangfj2 citado en §2.
9 Archivo y líneas: app/src/main/assets/piper/NOTICE.txt.
10 Causa probable: la licencia se añadió como archivo aparte y no se actualizó el aviso común.
11 Solución: añadir al NOTICE un párrafo «Supertonic 3 · © 2026 Supertone Inc. · BigScience OpenRAIL-M (texto íntegro en supertonic-license.txt). Pesos INT8 convertidos para sherpa-onnx por csukuangfj; la licencia MIT de ese repositorio cubre solo código, no los pesos.» con las dos URL fijadas.
12 Riesgo de regresión: nulo.
13 Esfuerzo: S
14 Dependencias: fusión de la rama.
15 Prueba de aceptación: test que lea NOTICE.txt y compruebe que contiene "Supertone" y "OpenRAIL-M".

### VOZ-04
1 ID: VOZ-04
2 Severidad: P3
3 Pantalla: Voces sin conexión (futuro paquete Kokoro)
4 Ruta: n/a (riesgo de diseño para la integración)
5 Pasos: integrar Kokoro con el lexicón inglés de sherpa en vez de con fonemas externos.
6 Esperado: cada palabra del texto litúrgico se pronuncia.
7 Observado (fuente externa): en sherpa 2.0.3 la ruta de lexicón omite las palabras desconocidas (`"OOV word skipped"`), así que nombres bíblicos poco comunes desaparecerían en silencio.
8 Evidencia: https://raw.githubusercontent.com/k2-fsa/sherpa-onnx/v2.0.3/sherpa-onnx/csrc/offline-tts-kokoro-impl.h líneas 726-753.
9 Archivo y líneas: PiperNativeSynthesis.kt `writeSpeech` (donde se añadiría la rama Kokoro).
10 Causa: diseño del lexicón de sherpa.
11 Solución: usar siempre `phonemeCodepoints` del fonemizador eSpeak de la app (como recomienda el propio aviso de sherpa), también para inglés.
12 Riesgo de regresión: n/a.
13 Esfuerzo: S (decisión de diseño).
14 Dependencias: integración de Kokoro.
15 Prueba de aceptación: en el teléfono, leer «Nabucodonosor, Melquisedec, Zorobabel» con af_heart y ef_dora; todas las palabras audibles (HARDWARE REQUIRED).

```kotlin
// PROPUESTA DE PRUEBA: VoiceLicencePolicyTest
package com.example

import com.example.data.audio.PiperVoicePack
import org.junit.Assert.assertTrue
import org.junit.Test

/** Offline voices must be redistributable without non-commercial or no-derivatives terms. */
class VoiceLicencePolicyTest {
    @Test
    fun noPackIsNonCommercialOrNoDerivatives() {
        val restricted = PiperVoicePack.entries.filter { pack ->
            Regex("""\bNC\b|\bND\b|non-?commercial""", RegexOption.IGNORE_CASE).containsMatchIn(pack.credit)
        }
        assertTrue("Restricted voice licences: ${restricted.map { it.model }}", restricted.isEmpty())
    }
}
```
(Hoy falla con LAURA, MIRO y DII; así demuestra VOZ-01.)

---

## Comprobaciones

| Área | Comprobación | Método | Resultado | Evidencia |
|---|---|---|---|---|
| Motor | sherpa-onnx 2.0.3, solo VITS en la rama principal | inspección estática | PASS | build.gradle.kts:104; PiperNativeSynthesis.kt |
| Motor | 2.0.3 expone Kokoro, Matcha, Kitten, Pocket, ZipVoice, Supertonic | fuente externa | PASS | Tts.kt v2.0.3 (GitHub raw) |
| Motor | Kokoro acepta `phoneme_codepoints` externos en 2.0.3 | fuente externa | PASS | offline-tts-kokoro-impl.h:329; kokoro-model-config.cc aviso |
| Motor | `tokens.txt` de Kokoro cubre los IPA de ES/PT | fuente externa | PARTIAL (lista revisada; falta prototipo) | tokens.txt csukuangfj (WebFetch) |
| Motor | Calidad real de Kokoro ES/PT con piper-phonemize | — | HARDWARE REQUIRED | — |
| Catálogo | Descargas verificadas por longitud + SHA-256 y renombrado atómico | inspección estática | PASS | PiperVoiceStore.kt `fetch` |
| Catálogo | Voces del catálogo libres de NC/ND | inspección estática + fuente externa | FAIL (VOZ-01) | PiperVoicePack.kt; fichas HF |
| Rama | Licencia Supertonic = BigScience OpenRAIL-M 18-ago-2022 | inspección estática + fuente externa | PASS | supertonic-license.txt; LICENSE HF 3cadd1ee |
| Rama | OpenRAIL-M permite uso comercial y redistribución sin regalías | fuente externa | PASS (con condiciones §4/§5) | §2, §3, §4 |
| Rama | Suma de partes = 145 295 768 B | cálculo | PASS | Supertonic.kt (rama) |
| Rama | Frecuencia 44 100 Hz coherente con tts.json | fuente externa | PASS (la doc sherpa dice 24000 por error) | tts.json HF |
| Rama | Orden F1-F5/M1-M5 en voice.bin | — | BLOCKED (afirmado en la rama, no verificable aquí) | Supertonic.kt comentario |
| Rama | Acento pt de Supertonic (BR o PT) | fuente externa | PARTIAL (no documentado) | ficha Supertone |
| Rama | Aviso "voz sintética" y NOTICE | inspección estática | FAIL (VOZ-02, VOZ-03) | git grep rama |
| Licencias | Kokoro-82M Apache-2.0 | fuente externa | PASS | ficha hexgrad; LICENSE csukuangfj |
| Licencias | Piper davefx, faber, jeff, cadu: dataset CC0 | fuente externa | PASS | MODEL_CARDs + README OHF-Voice |
| Licencias | Linaje lessac (libritts_r, vctk, daniela) | fuente externa | PARTIAL (riesgo) | MODEL_CARDs; licencia Blizzard 2013 |
| Tamaños | Archivos de release sherpa (Kokoro int8 v1_0, Supertonic) | fuente externa (HEAD) | PASS | curl -I github releases |
| Integración | SHA-256 de nuevos archivos Kokoro/Piper | — | BLOCKED (proxy bloquea huggingface.co) | error 403 |
| APK | Impacto de nuevas voces en el APK | inspección estática | PASS (0 B, todo descargable) | PiperVoiceStore |
