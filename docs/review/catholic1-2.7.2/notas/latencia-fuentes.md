# Amplificador de voz (Mi oratorio): latencia, Bluetooth y desconexión. Fuentes oficiales

Prefijo de hallazgos: **LAT**. Fecha: 2026-12-22. Autor: subagente de investigación (IA). Esto no es una revisión humana ni una medición en dispositivo.

Código revisado (solo lectura):
- `app/src/main/java/com/example/ui/screens/OratoryVoice.kt` en bb112e6 (187 líneas, leído completo).
- Rama sin fusionar `origin/ext/oratorio-bt-latencia` (commit ac365b8 «Reduce Bluetooth monitoring blocks and adapt playback depth on underruns»): cambios en `OratoryVoice.kt` y el nuevo `VoiceBuffer.kt` (`VoiceBuffer`, `BluetoothQueue`). Con `git diff bb112e6 origin/ext/oratorio-bt-latencia -- app/src/main/java/com/example/ui/screens/`.
- Contexto: `OratoryActivity.kt` (líneas 60-90 y 202-213), `assets/oratory/oratory.js` (líneas 470-573), `docs/projects/mi-oratorio/voz.md` y `app/build.gradle.kts`.

Método: inspección estática del código y fuentes externas oficiales. No se ha compilado, ejecutado ni medido nada. Todas las cifras proceden de la fuente citada junto a ellas. Donde no hay fuente se indica **«no documentado»** o **«estimación»**.

## 0. Limitaciones de esta investigación (BLOCKED)

- **CDD de Android 16/17 (sección 5.6/5.10):** la herramienta de lectura corta las páginas a 120 000 caracteres, y `source.android.com` está bloqueado para curl por el proxy de esta sesión. Por eso las cifras normativas proceden del **código fuente del CDD en AOSP (Android 9)** y del **PDF del CDD de Android 12 (sección 2.2.1)**. Hay que comprobar los valores vigentes en https://source.android.com/docs/compatibility/16/android-16-cdd (secciones 5.6 y 5.10).
- **GitHub (google/oboe):** el servicio de lectura llegó a su límite de visitas (no es un rechazo del sitio). No se pudieron leer `wiki/TechNote_Disconnect` ni `docs/AndroidAudioHistory.md`. La página de muestras (`tree/main/samples`) está excluida por robots. Lo relativo a Oboe se apoya en `docs/FullGuide.md`, `docs/GettingStarted.md`, `wiki/Using-FullDuplexStream-for-Synchronized-IO`, `apps/OboeTester/docs/Usage.md` y las páginas espejo de developer.android.com.
- **Referencias de API en developer.android.com** (`AudioTrack`, `AudioManager`, `BluetoothHeadset`): llegan truncadas al índice de navegación. Se citó en su lugar el javadoc del código fuente AOSP (`android.googlesource.com`).
- **BAP (Bluetooth LE Audio):** la especificación HTML es demasiado larga para la herramienta. No se obtuvieron los valores de Presentation_Delay ni de Max_Transport_Latency (secciones 7.1, 7.2 y 5.6.2 según el índice). **No se citan cifras de BAP.**
- **HFP:** no se pudo leer el texto normativo con las frecuencias de CVSD y mSBC. Solo están verificados los nombres de los códecs, LC3 en lugar de mSBC y las frecuencias de banda de LC3 (ver §3).

---

## 1. Fundamentos de latencia en Android

### 1.1 Qué contribuye
- AOSP enumera como factores superficiales la aplicación, el número total de buffers del pipeline, el tamaño de cada buffer y la latencia adicional tras el procesador (DSP, etc.). Añade que el tamaño y número de buffers son más efecto que causa, porque se agrandan para ocultar underruns. Causas raíz: planificación CFS frente a SCHED_FIFO (los hilos de audio usan prioridad 2-3), inversión de prioridad, una latencia de planificación de más de 2 ms (que «causa problemas»), interrupciones y gestión de energía y térmica. Fuente: https://source.android.com/docs/core/audio/latency/contrib
- **FastMixer frente a mezclador normal:** el periodo recomendado del fast mixer es de 2-3 ms, o 5 ms si hace falta estabilidad, para una latencia total «del orden de 10 ms». El mezclador normal usa el primer múltiplo del periodo rápido que sea ≥ 20 ms. El fast mixer **omite** la conversión de frecuencia por pista y los efectos por pista y por mezcla, y admite hasta 7 pistas rápidas de cliente. La petición `AUDIO_OUTPUT_FLAG_FAST` es «a hint. There's no guarantee». El cliente o AudioFlinger pueden denegarla según la frecuencia de la pista, el tamaño de buffer, la presencia de hilo de callback y los slots libres. Fuente: https://source.android.com/docs/core/audio/latency/design
- **MMAP/NOIRQ (AAudio):** introducido para dispositivos con HAL y driver compatibles a partir de Android O MR1 (8.1). En modo EXCLUSIVE el cliente escribe en un buffer mapeado compartido con el driver ALSA y «the latency is significantly less because the data bypasses the mixer». En modo SHARED, un mezclador en AudioServer usa el buffer MMAP. Si el dispositivo no admite MMAP, AAudio vuelve a la ruta clásica (política AUTO). No da cifras. Fuente: https://source.android.com/docs/core/audio/aaudio
- **Calentamiento:** la primera vez que se encola audio el circuito tarda en calentarse. Se evita encolando silencio. «Constantly outputting audio incurs significant power consumption». Fuentes: https://developer.android.com/ndk/guides/audio/audio-latency y https://source.android.com/docs/core/audio/warmup (sin valores típicos).
- No existe una API para medir la latencia en tiempo de ejecución: «There is currently no API to determine audio latency over any path on an Android device at runtime». Fuente: https://developer.android.com/ndk/guides/audio/audio-latency

### 1.2 Cómo obtener la ruta rápida con AudioTrack
- Javadoc AOSP de `PERFORMANCE_MODE_LOW_LATENCY` (API 26): «If the device supports it, this mode enables a lower latency path… Effects may no longer work with such an AudioTrack and **the sample rate must match that of the output sink**». También recomienda especificar un buffer «fairly large» al crearla. Fuente: https://android.googlesource.com/platform/prebuilts/fullsdk/sources/android-31/+/refs/heads/main/android/media/AudioTrack.java
- Frecuencia óptima: se lee con `AudioManager.getProperty(PROPERTY_OUTPUT_SAMPLE_RATE)`, y hay que estar preparado para 44 100 y 48 000 Hz. Buffers en **múltiplos exactos** de `PROPERTY_OUTPUT_FRAMES_PER_BUFFER`, con callbacks a intervalos regulares y menos jitter. Tamaños típicos: 96, 128, 160, 192, 240, 256 o 512 frames. Hay que usar la API y no valores fijos, porque el HAL varía según el dispositivo y la versión. Fuente: https://developer.android.com/ndk/guides/audio/audio-latency
- AOSP, para apps Java: usar el modo de baja latencia de AudioTrack y la misma frecuencia y tamaño de buffer en la entrada. Fuente: https://source.android.com/docs/core/audio/latency/app
- Ajuste de buffer: en AAudio se recomienda empezar con un buffer grande y bajarlo hasta que aparezcan underruns, o empezar pequeño y subir una ráfaga (burst) por cada underrun. «There is no advantage to using this technique… for an input stream». Fuente: https://developer.android.com/ndk/guides/audio/aaudio/aaudio
- Para verificar si una pista es rápida: `adb shell dumpsys media.audio_flinger`, buscando una «F» en la columna Name. Fuente: https://developer.android.com/ndk/guides/audio/audio-latency
- Captura rápida con AudioRecord: **no encontré documentación pública** de las condiciones de captura rápida (AudioRecord no expone un modo de rendimiento público en las fuentes revisadas). AOSP solo recomienda «Use the same buffer size and sample rate for input» (https://source.android.com/docs/core/audio/latency/app). Pendiente: revisar el código de AudioFlinger.

### 1.3 Fuentes de entrada y preprocesado
- `VOICE_RECOGNITION`: el CDD (5.4.2) exige desactivar por defecto la reducción de ruido [C-1-2] y el AGC [C-1-3], y grabar a 44 100 o 48 000 [C-1-1]. Fuente: https://android.googlesource.com/platform/compatibility/cdd/+/refs/tags/android-mainline-12.0.0_r98/5_multimedia/5_4_audio-recording.md. AOSP: «For the VOICE_RECOGNITION use case, don't enable the noise suppression preprocessing effect», con efectos y preprocesado desactivados por defecto. Fuente: https://source.android.com/docs/core/audio/implement-pre-processing. La NDK también lo recomienda para monitorizar: «using the VOICE_RECOGNITION preset». Fuente: https://developer.android.com/ndk/guides/audio/audio-latency
- `VOICE_COMMUNICATION`: «take advantage of echo cancellation or automatic gain control if available» (javadoc). La configuración de ejemplo de AOSP activa `aec` y `ns`. Desde Android 10 «should provide an AEC». Fuentes: https://android.googlesource.com/platform/prebuilts/fullsdk/sources/android-31/+/refs/heads/main/android/media/MediaRecorder.java y https://source.android.com/docs/core/audio/implement-pre-processing
- `UNPROCESSED` (valor 9): «tuned for unprocessed (raw) sound if available, behaves like DEFAULT otherwise». El CDD 5.11 [C-1-1] exige anunciarlo con `PROPERTY_SUPPORT_AUDIO_SOURCE_UNPROCESSED`. [C-1-8]: cualquier procesado debe desactivarse e introducir «zero delay or extra latency». [C-2-1]: devolver `null` si no se admite. Fuente: https://android.googlesource.com/platform/compatibility/cdd/+/refs/tags/android-mainline-12.0.0_r98/5_multimedia/5_11_unprocessed-audio.md
- `VOICE_PERFORMANCE` (valor 10, presente en la rama `android10-release`, es decir, Android 10 / API 29): «Source for capturing audio meant to be processed in real time and played back for live performance (e.g karaoke). **The capture path will minimize latency and coupling with playback path.**» Fuente: https://android.googlesource.com/platform/frameworks/base/+/refs/heads/android10-release/media/java/android/media/MediaRecorder.java
- En Oboe la entrada por defecto es VoiceRecognition, «optimized for low latency». Fuente: https://github.com/google/oboe/blob/main/docs/FullGuide.md

### 1.4 Requisitos de latencia del CDD (cifras exactas, versión indicada)
- **CDD Android 9, §5.6** (todos [C-SR], es decir, muy recomendados): latencia de salida en frío ≤ **100 ms**; salida continua ≤ **45 ms**; entrada en frío ≤ **100 ms**; entrada continua ≤ **30 ms**; **ida y vuelta continua ≤ 50 ms**. Las marcas de tiempo de `AudioTrack.getTimestamp`/`AAudioStream_getTimestamp` deben tener una precisión de ±1 ms. La ida y vuelta continua se define como «entrada continua + salida continua + un periodo de buffer». [C-1-1]: no se debe declarar baja latencia si no se cumple con OpenSL ES y AAudio. Fuente: https://android.googlesource.com/platform/compatibility/cdd/+/refs/tags/android-9.0.0_r30/5_multimedia/5_6_audio-latency.md
- **CDD Android 9, §5.10 Pro Audio:** [C-1-2] ida y vuelta continua ≤ **20 ms**, y SHOULD ≤ 10 ms en al menos una ruta. [C-2-1] ≤ 20 ms por el jack de 3,5 mm (SHOULD ≤ 10 ms). [C-3-2] ≤ 20 ms por USB host (SHOULD ≤ 10 ms). Fuente: https://android.googlesource.com/platform/compatibility/cdd/+/android-cts-9.0_r3/5_multimedia/5_10_professional-audio.md
- **CDD Android 12, §2.2.1 (handheld):** [5.6/H-1-1] media de la ida y vuelta continua ≤ **800 ms** en 5 medidas, con desviación media absoluta < 100 ms en al menos una ruta. Media Performance Class R/S: tap-to-tone < **100 ms** medido con OboeTester o CTS Verifier. Fuente: https://source.android.com/docs/compatibility/android-cdd.pdf
- Banderas: `android.hardware.audio.low_latency` indica una salida continua ≤ 45 ms. `android.hardware.audio.pro` indica una ida y vuelta continua ≤ 20 ms. La NDK añade: «even though musicians generally require 10 ms». Fuente: https://developer.android.com/ndk/guides/audio/audio-latency
- En el CDD de Android 16/17, la sección 2.2.1 remite a «the RTL and TTL requirements in section 5.6» y los requisitos MPC remiten a la página de medidas de MPC. **No leído (BLOCKED, §0).**

---

## 2. AAudio y Oboe

- **Modo de baja latencia:** «you must use the `AAUDIO_PERFORMANCE_MODE_LOW_LATENCY` performance mode along with a high-priority callback». Fuente: https://developer.android.com/ndk/guides/audio/aaudio/aaudio
- **EXCLUSIVE/MMAP:** el modo EXCLUSIVE puede no concederse si el dispositivo está en uso. Esos flujos tienen «likely… lower latency, but they are also more likely to get disconnected», y conviene cerrarlos pronto. Fuente: la misma guía. Oboe: Exclusive está disponible en API 26+ y «might not be possible». Fuente: https://github.com/google/oboe/blob/main/docs/FullGuide.md. MMAP desde 8.1 según AOSP: https://source.android.com/docs/core/audio/aaudio
- **Selección AAudio/OpenSL ES:** «Oboe… calls AAudio on Android 8.1 (API level 27) or higher. On earlier Android versions, Oboe uses OpenSL ES». También incluye un QuirksManager. Fuente: https://developer.android.com/games/sdk/oboe/low-latency-audio. Por tanto, con minSdk 24 la app usaría OpenSL ES en API 24-26. `deviceId` «is respected when the underlying API is AAudio (API level >=28), but not when it is OpenSLES». Fuente: FullGuide.md. **Implicación:** en API 24-27 Oboe no puede forzar el dispositivo (auriculares concretos).
- **Medidas publicadas (OboeTester, dispositivo no especificado, «Results can vary greatly between different devices»):** ida y vuelta siguiendo todas las recomendaciones, **20 ms**; sin modo de baja latencia, 205 ms; SHARED, 26 ms; 44 100 Hz con AAudio, 160 ms; 44 100 Hz con SRC de Oboe, 23 ms; sin callback con MMAP, 21 ms; **sin callback y sin MMAP, 62 ms**; buffer al máximo, 53 ms. Oboe fija el buffer por defecto en dos ráfagas («double buffer»). Fuente: https://developer.android.com/games/sdk/oboe/low-latency-audio
- **FullDuplexStream:** es un callback que se adjunta al flujo de salida y hace lecturas bloqueantes de la entrada. Se recomienda abrir primero la salida y dar a la entrada su misma frecuencia, con una capacidad de entrada del doble («crucial for stability»). `setNumInputBurstsCushion(0)` da la mínima latencia con más riesgo de fallos. En caso de error, Oboe cierra la salida y la entrada hay que cerrarla a mano. Fuente: https://github.com/google/oboe/wiki/Using-FullDuplexStream-for-Synchronized-IO. La muestra LiveEffect usa FullDuplexStream (https://github.com/google/oboe/blob/57cf274e08c853ace09715454878d2b76b46bd12/samples/LiveEffect/src/main/cpp/FullDuplexStream.h). No pude leer su README (§0).
- **OboeTester:** su prueba «Round Trip Latency» funciona con adaptador loopback o con altavoces (más latencia). «Tap to Tone» «works well for measuring the output latency of Bluetooth headsets». Fuente: https://github.com/google/oboe/blob/main/apps/OboeTester/docs/Usage.md. AOSP explica cómo medir con OboeTester y el campo `latency.msec`: https://source.android.com/docs/core/audio/latency/measure
- **Desconexión:** en un flujo desconectado, write y las demás llamadas devuelven `Result::ErrorDisconnected`. Con un callback de error, Oboe cierra el flujo en otro hilo. En `onErrorAfterClose` no se debe tocar el flujo, pero sí es válido abrir uno nuevo, «especially if the error received is Error::Disconnected». Fuente: FullGuide.md. AAudio: el flujo pasa a «Disconnected» si se desenchufa el dispositivo, si hay un error interno o si **«An audio device is no longer the primary audio device»**. Hay que pararlo y cerrarlo siempre, y desde otro hilo si el aviso llega en el callback de error. El nuevo flujo puede tener otros parámetros. La guía no describe un re-enrutado automático. Fuente: https://developer.android.com/ndk/guides/audio/aaudio/aaudio
- **Integración:** paquete Prefab en Google Maven `com.google.oboe:oboe:X.X.X` con `buildFeatures { prefab true }`, CMake (`find_package(oboe REQUIRED CONFIG)`) y **STL compartida `-DANDROID_STL=c++_shared`**. Requiere Android Studio 4.0+ para Prefab. Fuente: https://github.com/google/oboe/blob/main/docs/GettingStarted.md. AGP 4.1.0+ y Gradle 6.5.0+. El ejemplo cita la 1.5.0 («replace with the latest stable»). Fuente: https://developer.android.com/games/sdk/oboe/update-build-settings. **Hace falta el NDK y CMake**: esta app no tiene hoy `externalNativeBuild` (`app/build.gradle.kts`); solo trae `.so` precompiladas en `jniLibs`.
- **Tamaño:** **no documentado** en las fuentes leídas, que no dan tamaños de `liboboe.so` ni de `libc++_shared.so`. La única nota cualitativa es que el enlace estático del Game SDK da «a much smaller code footprint». Dato verificado en el repo: la app empaqueta 4 ABI (arm64-v8a, armeabi-v7a, x86, x86_64; `libcatholic_phonemize.so` ocupa entre 0,78 y 1,05 MB por ABI) con `useLegacyPackaging = true`, y `libcatholic_phonemize.so` **no** depende de `libc++_shared.so` (`readelf`: solo liblog, libm, libdl y libc). Por tanto, Oboe compartido añadiría `liboboe.so` y `libc++_shared.so` ×4 ABI. Cifra: **estimación pendiente de medir con APK Analyzer**. No la invento.

---

## 3. Bluetooth

- **Perfiles:** «A2DP for music, SCO for telephony». Fuente: https://source.android.com/docs/core/audio/terminology. A2DP es de un solo sentido: define la «streaming of audio data from the SRC to the SNK(s)». No hay micrófono en A2DP. Reconoce «certain delay between the SRC and the SNK» (radio, buffering, codificación). Fuente: https://www.bluetooth.com/wp-content/uploads/Files/Specification/HTML/a2dp_v1-4-1_1752513648/A2DP_v1.4.1/out/en/index-en.html
- **HFP/SCO:** «HFP concentrates on low latency, bidirectional, mono voice transmission» (guía de LE Audio alojada por el Bluetooth SIG, p. 18; guía divulgativa, no normativa). Fuente: https://www.bluetooth.com/wp-content/uploads/2025/01/Introduction-to-LE-Audio-2.0.pdf. Códecs HFP «cvsd», «msbc» y «lc3swb», definidos en «HFP v1.9 Appendix B». Fuente: https://fuchsia.dev/reference/assembly/HfpCodecId (documentación oficial de Google Fuchsia, no del SIG). Frecuencias de banda de LC3: NB a 8 kHz, WB a 16 kHz, SWB a 32 kHz. Fuente: https://www.bluetooth.com/wp-content/uploads/2023/07/LC3Characterization_WP.pdf (p. 6). **Las frecuencias de CVSD (8 kHz) y mSBC (16 kHz) en HFP no están verificadas en una fuente primaria en esta sesión.** Android: «Bluetooth classic lowers audio quality when using Bluetooth microphones», y LC3 sustituye a SBC (A2DP) y a mSBC (HFP) en LE Audio. Fuente: https://developer.android.com/develop/connectivity/bluetooth/ble-audio/overview
- **LE Audio:** soporte integrado desde Android 13 (API 33). Entrada y salida «can reach 32 kHz». Existe `TYPE_BLE_HEADSET`. Fuente: la misma página. Para grabar desde un auricular LE Audio: `setPreferredDevice` en un AudioRecord con fuente MIC, **32 000 Hz** y mono o estéreo según `getChannelCounts()`, válido «for nearly all use cases, excluding phone calls». Esa guía **no usa** `setCommunicationDevice` ni MODE_IN_COMMUNICATION. Fuente: https://developer.android.com/develop/connectivity/bluetooth/ble-audio/audio-recording. LC3 usa tramas de 7,5 y 10 ms y está «designed with focus on low latency». La única cifra de sistema es «a total system delay close to 30 ms or less» en un caso de juego con GMAP (pp. 9-10 y 40). Fuente: LC3Characterization_WP.pdf. **Presentation Delay de BAP: no obtenido (§0).**
- **Cifras de latencia A2DP:** no hay cifras normativas en las fuentes leídas. La guía del SIG dice: «A2DP latency will normally dominate» (p. 25); «30 – 40 milliseconds is a much tighter latency than most existing A2DP solutions can provide»; y si el retardo entre dos señales supera mucho los 30-40 ms «it begins to be perceived as echo» (p. 35). Fuente: Introduction-to-LE-Audio-2.0.pdf. Esto último es relevante porque el usuario oye a la vez su voz por conducción ósea y la amplificada.
- **setCommunicationDevice:** `getAvailableCommunicationDevices`, `clearCommunicationDevice`, `addOnCommunicationDeviceChangedListener` y `addOnModeChangedListener` se añadieron en API 31 (índice de altas de API 31; `setCommunicationDevice` cae en la parte truncada). Fuente: https://developer.android.com/sdk/api_diff/31/changes/methods_index_additions. Desde Android 13 las apps «must migrate from startBluetoothSco/setBluetoothScoOn to setCommunicationDevice» para LE Audio, de forma compatible con HFP. La guía indica: «After you set a communication device, **wait a maximum of 30 seconds**. Unless an error occurs, AudioDeviceCallback is called within 30 seconds». Fuente: https://developer.android.com/develop/connectivity/bluetooth/ble-audio/audio-manager
- **Efectos de la ruta de comunicación sobre los medios:** en Android 17+ el framework gestiona el SCO. Se inicia con `setCommunicationDevice` cuando «The audio mode is set, and a patch to a SCO device exists», y el framework «prevents an A2DP device from having a concurrent patch» cuando se cumplen los criterios de SCO. Fuente: https://source.android.com/docs/core/audio/sco-audio-mgmt. Por tanto, la música y la vela del WebView no pueden ir por A2DP mientras el SCO está activo. La propia app ya avisa: «Puede haber retardo o bajar la calidad de la música» (`oratory.js:470`).
- **¿Micrófono del teléfono y salida A2DP?** Técnicamente las APIs permiten elegir entrada y salida por separado (`setPreferredDevice` en AudioRecord y AudioTrack, ver https://android.googlesource.com/platform/frameworks/base/+/refs/heads/main/media/java/android/media/AudioRouting.java). No encontré una fuente oficial que lo prohíba ni que lo documente como caso de uso. Implicaciones con fuente: la latencia de A2DP «will normally dominate» y suele superar 30-40 ms, umbral a partir del cual se percibe eco (SIG, arriba). Además se capta la sala y no la boca, y el diseño actual lo excluye a propósito: «Never switch to the phone mic or speaker» (`OratoryVoice.kt:69`).
- **Por qué la app no puede eliminar la latencia de Bluetooth:** el retardo sale de la radio, el buffering y la codificación/decodificación entre SRC y SNK (A2DP, arriba), de la cadena del auricular y del controlador, y de los parámetros que negocia la pila (códec, QoS), no la app. Ninguna API pública revisada (AudioTrack, AAudio, setCommunicationDevice) permite fijar los parámetros del enlace. El modo EXCLUSIVE/MMAP solo actúa sobre la ruta interna (AOSP no da cifras para Bluetooth; §1.1). Lo que la app sí controla es su propio buffer y su planificación. Sobre esto último, AOSP indica que una latencia de planificación de más de 2 ms ya causa problemas.

---

## 4. Monitorización directa / sidetone

- AOSP define sidetone como «Audible feedback from the local microphone into the local earpiece». Fuente: https://source.android.com/docs/core/audio/terminology
- En el HAL de referencia de Qualcomm en AOSP (`hal/voice.c`), el sidetone se activa y desactiva **dentro del caso de uso de llamada de voz** (`voice_start_usecase`/`voice_stop_usecase`), para auricular de mano y auriculares, y no hay ninguna clave de parámetro para controlarlo. Fuente: https://android.googlesource.com/platform/hardware/qcom/audio/+/refs/heads/n-iot-preview-4/hal/voice.c. **No encontré ninguna API pública para que una app active el sidetone del hardware** en las fuentes revisadas (AudioManager, AudioDeviceInfo y guías de LE Audio). Es una ausencia observada, no una prueba exhaustiva.
- USB: «There are no APIs specific to USB digital audio». Android 5.0+ admite un subconjunto de UAC1 (8-48 kHz, 1-2 canales), con «additional latency from the USB controllers». Fuente: https://source.android.com/docs/core/audio/usb. Android 14 añade `AudioMixerAttributes`/preferred mixer attributes, solo para dispositivos USB y reproducción (el ejemplo usa USAGE_MEDIA), con «lower-latency audio playback» (sin cifras). Fuentes: https://source.android.com/docs/core/audio/preferred-mixer-attr y https://developer.android.com/media/platform/improve-audio-playback. Las especificaciones de auriculares USB para Android no mencionan sidetone ni monitorización (https://source.android.com/docs/core/interaction/accessories/headset/usb-headset-spec). **Inferencia sin fuente:** si un auricular o interfaz USB implementa su propia monitorización de hardware, Android no la ve ni la controla, así que la app solo podría recomendarla, no detectarla.

---

## 5. Seguridad ante desconexión, foco y captura concurrente

- **ACTION_AUDIO_BECOMING_NOISY:** «When a headset is unplugged or a Bluetooth device disconnected, the audio stream automatically reroutes to the built-in speaker». «When audio output switches back to the built-in speaker the system broadcasts an ACTION_AUDIO_BECOMING_NOISY intent». **La documentación no garantiza que el broadcast llegue antes del re-enrutado.** Fuente: https://developer.android.com/media/platform/output
- **setPreferredDevice / getRoutedDevice:** javadoc: «If deviceInfo is null, default routing is restored». `getPreferredDevice` «is not guaranteed to correspond to the actual device being used». `getRoutedDevice` «is only valid if the AudioTrack/AudioRecord is currently playing». `addOnRoutingChangedListener(listener, handler)` usa el Looper principal si handler es null. **El javadoc no dice qué ocurre si el dispositivo preferido desaparece.** Fuente: https://android.googlesource.com/platform/frameworks/base/+/refs/heads/main/media/java/android/media/AudioRouting.java. A nivel de estrategia (API de sistema), si no están presentes los dispositivos preferidos se aplican las reglas de la política: «the last connected removable device is chosen» o las reglas por defecto. Fuente: https://source.android.com/devices/audio/combined-audio-routing?hl=da. Junto con lo anterior sobre los medios, apunta a que AudioTrack/AudioRecord sí se re-enrutan, pero para la pista concreta está **no documentado (HARDWARE REQUIRED)**.
- **AAudio:** al desconectarse, el flujo queda «Disconnected» y hay que pararlo, cerrarlo y reabrirlo (no se describe ningún re-enrutado automático). Fuente: https://developer.android.com/ndk/guides/audio/aaudio/aaudio. Es más seguro para la privacidad que la ruta Java, porque el audio no «salta» al altavoz.
- **Foco de audio:** en Android 12+ el sistema hace un fundido de las apps USAGE_MEDIA/GAME que pidieron AUDIOFOCUS_GAIN y no son CONTENT_TYPE_SPEECH, y **silencia la reproducción al entrar una llamada** («If an app continues playing during the call, its playback is muted until the call ends»). En Android 15+ (targetSdk 35+), solo se puede pedir foco desde la app en primer plano o un servicio en primer plano. Antes de Android 12 el foco es cooperativo. Fuente: https://developer.android.com/media/optimize/audio-focus
- **Captura concurrente:** con una llamada activa (`getMode()` igual a MODE_IN_CALL o MODE_IN_COMMUNICATION) «The call always receives audio», y una app normal recibe silencio. Dos apps normales nunca capturan a la vez. VOICE_COMMUNICATION y CAMCORDER son sensibles a la privacidad. `setPrivacySensitive()` (Android 11) impide incluso al Asistente capturar a la vez («VOICE_COMMUNICATION is private by default but UNPROCESSED is not»). `registerAudioRecordingCallback()` debe registrarse antes de iniciar, y `isClientSilenced()` indica si la captura está silenciada. Android 9: solo captura en primer plano; Android ≤ 9: el primero que llega se queda el micrófono y `startRecording()` falla después. Fuente: https://developer.android.com/media/platform/sharing-audio-input. El CDD 5.4.5 [C-1-3] exige silenciar al resto de apps salvo el servicio de accesibilidad y el Asistente. Fuente: https://android.googlesource.com/platform/compatibility/cdd/+/refs/tags/android-mainline-12.0.0_r98/5_multimedia/5_4_audio-recording.md

---

## 6. Hallazgos (15 campos)

### LAT-01 · P2 · Frecuencia fija con LOW_LATENCY sin comprobar la frecuencia del sink
1. ID: LAT-01
2. Severidad: P2 (rendimiento)
3. Pantalla: Mi oratorio → Ambiente → Sonido → Amplificador de voz
4. Ruta: Mi camino → Mi oratorio → Ambiente → Sonido → «Escuchar mi voz»
5. Pasos: activar el amplificador con auriculares de cable en un dispositivo cuya `PROPERTY_OUTPUT_SAMPLE_RATE` sea 44100, o por Bluetooth.
6. Esperado: AudioTrack en ruta rápida (marca «F» en `dumpsys media.audio_flinger`).
7. Observado (estático): la frecuencia es fija (48000 con cable, 16000 con Bluetooth) y se pide `PERFORMANCE_MODE_LOW_LATENCY` sin consultar la frecuencia nativa. El javadoc exige que «the sample rate must match that of the output sink». La guía de Oboe mide 160 ms frente a 20 ms cuando la frecuencia no es la nativa (AAudio, dispositivo no especificado).
8. Evidencia: `OratoryVoice.kt:95` `val rate = if (bluetooth) 16000 else 48000`; `:110` `setPerformanceMode(AudioTrack.PERFORMANCE_MODE_LOW_LATENCY)`. Fuentes: AudioTrack.java (android-31) en googlesource, https://developer.android.com/ndk/guides/audio/audio-latency y https://developer.android.com/games/sdk/oboe/low-latency-audio
9. Archivo: `OratoryVoice.kt:95-110` (en la rama Codex: `VoiceBuffer.BT_RATE`)
10. Causa probable: se supone que 48 kHz es universal y que el sink de comunicación es de 16 kHz.
11. Solución: en la ruta de cable, usar `AudioTrack.getNativeOutputSampleRate(AudioManager.STREAM_MUSIC)` o `getProperty(PROPERTY_OUTPUT_SAMPLE_RATE)`, con 48000 como fallback, para AudioRecord y AudioTrack. En Bluetooth, registrar en un log de depuración si la pista obtuvo la ruta rápida (comprobación con dumpsys durante la prueba de hardware).
12. Riesgo de regresión: bajo. Cambia el tamaño del bloque (rate/100).
13. Esfuerzo: S
14. Dependencias: LAT-02
15. Aceptación: en 2 dispositivos (uno a 44,1 kHz si existe), `dumpsys media.audio_flinger` muestra «F» en la pista del amplificador. HARDWARE REQUIRED.
Resultado: PARTIAL (inspección estática + fuente externa).

### LAT-02 · P2 · Bloques y colas que no son múltiplo de PROPERTY_OUTPUT_FRAMES_PER_BUFFER
1. LAT-02 · 2. P2 · 3-4. Igual que LAT-01
5. Activar el amplificador con cable.
6. Esperado: buffers múltiplos exactos del tamaño del HAL («callbacks occur at regular intervals, which reduces jitter»).
7. Observado: bloque fijo de 480 frames (10 ms a 48 kHz). En la rama Codex, 80 frames (5 ms a 16 kHz) en Bluetooth y una cola objetivo de 160 frames. 480 no es múltiplo de 128, 192, 256 ni 512 (tamaños típicos citados por la NDK). La cola de reproducción usa `getMinBufferSize` y no se ajusta a la ráfaga del HAL.
8. Evidencia: `OratoryVoice.kt:96` `ShortArray(rate / 100)`; rama Codex `VoiceBuffer.kt` `BT_BLOCK = BT_RATE / 200`, `BT_TARGET = BT_BLOCK * 2`, `block(...) = ... else 480`. Fuente: https://developer.android.com/ndk/guides/audio/audio-latency
9. `OratoryVoice.kt:96,104,109`; `VoiceBuffer.kt` (rama)
10. Tamaños fijados a mano.
11. Leer `PROPERTY_OUTPUT_FRAMES_PER_BUFFER` (fallback a 256 según la NDK) y usar múltiplos en la ruta de cable. En Bluetooth no hay una propiedad específica: mantener el ajuste por underruns (método recomendado en la guía de AAudio).
12. Riesgo: bajo o medio (más underruns si el múltiplo es demasiado pequeño).
13. S · 14. LAT-01
15. Aceptación: `getUnderrunCount()` estable y una latencia medida con OboeTester Tap-to-Tone o un loopback que no empeore. HARDWARE REQUIRED.
Resultado: PARTIAL.

### LAT-03 · P2 · Tiempo de espera de setCommunicationDevice de 3 s frente a los 30 s documentados
1. LAT-03 · 2. P2 (Bluetooth puede fallar con «headset» en equipos lentos) · 3-4. Igual que LAT-01, con auricular Bluetooth HFP o LE Audio
5. Activar con un auricular Bluetooth que tarde más de 3 s en abrir el SCO o el enlace LE.
6. Esperado: esperar a que `communicationDevice` coincida, hasta 30 s según la guía oficial.
7. Observado: bb112e6 espera 60×50 ms = 3 s y la rama Codex 150×20 ms = 3 s; después devuelve «headset» como si no hubiera auriculares.
8. Evidencia: `OratoryVoice.kt:74-79` (bb112e6); rama: `repeat(150)` + `Thread.sleep(20) // Same 3 s budget`. Fuente: «wait a maximum of 30 seconds. Unless an error occurs, AudioDeviceCallback is called within 30 seconds» (https://developer.android.com/develop/connectivity/bluetooth/ble-audio/audio-manager).
9. `OratoryVoice.kt:72-83`
10. Plazo elegido sin referencia.
11. Usar `addOnCommunicationDeviceChangedListener` (API 31) con un tiempo de espera más largo (10-30 s), mostrar el estado «conectando» y permitir cancelar con `stop()`. Mantener `clearCommunicationDevice` en `finally`.
12. Riesgo: medio (más tiempo en MODE_IN_COMMUNICATION, que afecta a la música; debe poder cancelarse).
13. M · 14. Ninguna
15. Aceptación: con un auricular de conexión lenta, el estado pasa a «bluetooth» sin falso «headset». Al cancelar durante la espera se restaura MODE_NORMAL. HARDWARE REQUIRED.
Resultado: FAIL respecto a la guía (inspección estática + fuente externa).

### LAT-04 · P2 · Sin escucha de cambios de modo ni de captura silenciada durante la sesión
1. LAT-04 · 2. P2 · 3-4. Igual que LAT-01
5. Con el amplificador activo por cable, recibir una llamada o iniciar una VoIP en otra app.
6. Esperado: el amplificador se detiene, informa y libera el micrófono.
7. Observado: el modo solo se comprueba al iniciar (`audio.mode != MODE_NORMAL`). Durante la llamada «The call always receives audio» y la app recibe silencio, pero el bucle sigue leyendo y escribiendo con la sesión «activa». No hay `addOnModeChangedListener` (API 31), `registerAudioRecordingCallback` ni `isClientSilenced()` (API 29), ni foco de audio. En Android 12+ la reproducción que continúa durante una llamada «is muted until the call ends».
8. Evidencia: `OratoryVoice.kt:60` y bucle `:146-163`. Fuentes: https://developer.android.com/media/platform/sharing-audio-input y https://developer.android.com/media/optimize/audio-focus
9. `OratoryVoice.kt:58-175`
10. Diseño centrado en la desconexión física.
11. API 31+: `addOnModeChangedListener`, que llama a `stop()` + `report("busy")` si el modo cambia por causa ajena (ignorando el MODE_IN_COMMUNICATION que pone la propia app en Bluetooth). API 29+: `recorder.registerAudioRecordingCallback(...)` antes de `startRecording()`, deteniendo si `isClientSilenced()`. Opcional: AudioFocusRequest GAIN_TRANSIENT con CONTENT_TYPE_SPEECH, evaluando su efecto sobre la música del WebView (riesgo).
12. Riesgo: medio (cortes falsos si el listener reacciona al cambio de modo de la propia app).
13. M · 14. Ninguna
15. Aceptación: al entrar una llamada el estado pasa a «busy» en menos de 1 s y no se reactiva al colgar. HARDWARE REQUIRED.
Resultado: FAIL (inspección estática; el comportamiento del sistema procede de una fuente externa).

### LAT-05 · P3 · El comentario sobre BECOMING_NOISY afirma un orden que la documentación no garantiza
1. LAT-05 · 2. P3 · 3-4. Igual que LAT-01
5. Desconectar físicamente los auriculares durante el uso.
6. Esperado: ningún bloque de voz llega al altavoz.
7. Observado: el comentario dice «Android sends this before it moves the sound to the speaker». La guía oficial solo dice que se emite «When audio output switches back to the built-in speaker». El bucle sí comprueba `routedDevice` antes de escribir cada bloque, lo que limita la exposición a lo ya encolado (la propia `voz.md` reconoce que «Android controla el audio ya encolado»).
8. Evidencia: `OratoryVoice.kt:120`; https://developer.android.com/media/platform/output
9. `OratoryVoice.kt:120-128,150`
10. Suposición sin fuente.
11. Corregir el comentario. Añadir `player.addOnRoutingChangedListener` (API 24) que llame a `setVolume(0f)`/`pause()`/`flush()` en cuanto el `routedDevice` deje de ser el esperado (la notificación es independiente del bucle de lectura bloqueante).
12. Riesgo: bajo
13. S · 14. Ninguna
15. Aceptación: desconectar 20 veces con un tono de prueba a volumen bajo y comprobar que no se oye en el altavoz. HARDWARE REQUIRED.
Resultado: PARTIAL.

### LAT-06 · P3 · LE Audio forzado a la ruta de comunicación a 16 kHz
1. LAT-06 · 2. P3 · 3-4. Igual que LAT-01, con auricular LE Audio (Android 13+)
5. Activar con un auricular `TYPE_BLE_HEADSET`.
6. Esperado (según la guía de grabación LE Audio): AudioRecord con `setPreferredDevice` a 32 kHz, sin modo de llamada, «for nearly all use cases, excluding phone calls».
7. Observado: LE Audio recibe el mismo trato que SCO: MODE_IN_COMMUNICATION, `setCommunicationDevice`, 16 kHz, USAGE_VOICE_COMMUNICATION.
8. Evidencia: `OratoryVoice.kt:66-72,95,108`; https://developer.android.com/develop/connectivity/bluetooth/ble-audio/audio-recording y https://developer.android.com/develop/connectivity/bluetooth/ble-audio/overview (32 kHz).
9. `OratoryVoice.kt:66-108`
10. Un único camino para todos los Bluetooth.
11. Probar en hardware una rama LE Audio: entrada con `setPreferredDevice` a 32 kHz y salida al mismo `TYPE_BLE_HEADSET`. Comparar calidad, latencia (OboeTester Tap-to-Tone) y efecto sobre la música. La guía no cubre la reproducción simultánea, así que el resultado no es predecible desde las fuentes.
12. Riesgo: medio (comportamiento por fabricante).
13. M · 14. Hardware LE Audio
15. Aceptación: medida de latencia y escucha comparativa documentadas. HARDWARE REQUIRED.
Resultado: HARDWARE REQUIRED.

### LAT-07 · P3 · La captura VOICE_RECOGNITION no se marca como sensible a la privacidad
1. LAT-07 · 2. P3 · 3-4. Igual que LAT-01
5. Usar el amplificador en Android 11+ con el Asistente activo en segundo plano.
6. Esperado (producto de oración): la captura es privada.
7. Observado: no se llama a `setPrivacySensitive(true)`. Según la documentación, el Asistente puede recibir audio a la vez cuando está en segundo plano y la otra app no usa una fuente sensible a la privacidad. VOICE_RECOGNITION no figura como fuente sensible por defecto (solo VOICE_COMMUNICATION y CAMCORDER).
8. Evidencia: `OratoryVoice.kt:102-104`; https://developer.android.com/media/platform/sharing-audio-input
9. `OratoryVoice.kt:102`
10. Opción no contemplada.
11. `if (SDK_INT >= 30) builder.setPrivacySensitive(true)`.
12. Riesgo: bajo (el Asistente no podrá escuchar a la vez, lo que es coherente con el producto).
13. S · 14. Ninguna
15. Aceptación: con la app capturando, `AudioManager.getActiveRecordingConfigurations()` muestra la captura como sensible. Prueba JVM/Robolectric limitada; HARDWARE REQUIRED para el efecto real.
Resultado: PARTIAL.

### LAT-08 · P3 · Rama Codex: ajuste de cola correcto pero acotado a la latencia propia de la app
1. LAT-08 · 2. P3 (informativo, para el orquestador) · 3-4. Igual que LAT-01, en Bluetooth con Android 12+
5. Revisar `BluetoothQueue`.
6. Esperado: aplicar la técnica documentada (empezar con un buffer pequeño y crecer por underrun) sin perder muestras.
7. Observado: arranca con 160 frames (10 ms a 16 kHz) mediante `setBufferSizeInFrames`, sube 1-2 bloques de 80 frames por cada aumento de `underrunCount` (revisado cada 250 ms) hasta la capacidad original, nunca reduce una pista viva, captura la `UnsupportedOperationException` y vuelve al tamaño original si se rechaza el cambio. Coincide con la guía de AAudio («start with a small buffer size and if that produces underruns, increase…»). Diferencias: crece por bloque de la app, no por ráfaga del HAL (AudioTrack no expone la ráfaga). Solo reduce la parte de la app, no la del enlace Bluetooth (§3). La captura de 40 ms es capacidad, no retardo, si se lee a tiempo (la guía dice que ajustar la entrada no aporta ventaja). Requisitos de API: `setBufferSizeInFrames` (API 23) y `getUnderrunCount` (API 24) son compatibles con minSdk 24 (los niveles de API proceden de conocimiento general; no pude leer la referencia, §0).
8. Evidencia: `VoiceBuffer.kt` (rama ac365b8); https://developer.android.com/ndk/guides/audio/aaudio/aaudio
9. `VoiceBuffer.kt`, `OratoryVoice.kt` (rama) `queue?.start/observe/due`
10. —
11. Fusionar solo tras la prueba de hardware. Añadir telemetría local (log de depuración) de `bufferSizeInFrames` y `underrunCount` finales para la prueba.
12. Riesgo: bajo o medio (más underruns iniciales audibles en equipos con planificación irregular. La rama limita el ajuste a API 31+).
13. S · 14. LAT-02
15. Aceptación: en 2 auriculares HFP, sin chasquidos tras 5 min y con una latencia Tap-to-Tone no peor que en bb112e6. HARDWARE REQUIRED.
Resultado: PASS por método (inspección estática); efecto HARDWARE REQUIRED.

---

## 7. Comparación de opciones (solo con lo documentado)

Contexto común: el WebView reproduce música y vela con Web Audio a la vez (`oratory.js`), y además puede usar `getUserMedia` con su propio AudioContext (`oratory.js:531-543`; detección de soplidos, que `voz.md` dice que se suspende con la voz). Las fuentes no documentan la captura concurrente dentro de la misma app (dos clientes de captura). La app empaqueta 4 ABI y no tiene build nativo.

| Opción | Beneficio esperado (con fuente) | Límites físicos | Compatibilidad | Complejidad | APK | Batería | Privacidad | Riesgo para música y vela | Riesgo de regresión |
|---|---|---|---|---|---|---|---|---|---|
| **A) Optimizar la ruta Kotlin AudioRecord/AudioTrack** (frecuencia nativa, múltiplos de PROPERTY_OUTPUT_FRAMES_PER_BUFFER, ajuste por underrun ya hecho en la rama Codex, VOICE_PERFORMANCE en API 29+ con cable, routing listener, mode listener) | Más probabilidad de ruta FAST (el javadoc exige que coincida la frecuencia del sink); menos jitter (NDK); VOICE_PERFORMANCE «will minimize latency and coupling with playback path». Sin cifra para AudioTrack Java en las fuentes. | No toca MMAP ni la latencia del enlace Bluetooth. La lectura y escritura bloqueantes siguen (en AAudio sin MMAP, Oboe mide 62 ms frente a 20 ms con callback, en otro dispositivo y otra API: no extrapolar). | minSdk 24 sin cambios; VOICE_PERFORMANCE solo en API 29+; los listeners de modo y comunicación en API 31+. | Baja (S-M) | ~0 | Sin cambio documentado | Mejora con setPrivacySensitive (API 30) y el routing listener | Bajo con cable (USAGE_MEDIA). En Bluetooth sigue la ruta de comunicación (la música sin A2DP, según AOSP sco-audio-mgmt) | Bajo |
| **B) Migrar solo el amplificador a Oboe/AAudio** (LowLatency + Exclusive + callback/FullDuplexStream) | La configuración recomendada midió 20 ms de ida y vuelta en un dispositivo no especificado (developer.android.com/games). MMAP «significantly less» latencia (AOSP). Desconexión con estado «Disconnected» y cierre, sin salto silencioso al altavoz. | Exclusive puede no concederse y se desconecta con más facilidad. El enlace Bluetooth no cambia. MMAP depende del HAL. | AAudio solo en 8.1+ (API 27). En 24-26 usa OpenSL ES y `deviceId` no se respeta por debajo de API 28: no se pueden elegir los auriculares en 24-27. Exige NDK, CMake, Prefab, c++_shared, AGP 4.1+. | Alta (L): JNI, hilos de error, cierre y reapertura, pruebas | `liboboe.so` + `libc++_shared.so` ×4 ABI: **no documentado, medir** | No documentado. Exclusive bloquea el endpoint para otras apps (cerrarlo pronto) | La desconexión obliga a reabrir (más seguro). Las mismas reglas de captura | Exclusive salta el mezclador: si se concede en la salida, el resto del audio de la app va por otro camino. Efecto real sobre el WebView **no documentado** | Medio-alto (nuevo código nativo, crashes de cierre en desconexión documentados como riesgo en FullGuide) |
| **C) Monitorización directa cuando se admita** | Latencia mínima (en el hardware, sin pasar por la app) | Sin API pública: el sidetone del HAL de referencia solo funciona en llamada de voz; USB sin API específica | Solo si el propio auricular lo ofrece; la app no puede detectarlo ni activarlo | Muy baja (texto o ayuda) o inviable | 0 | 0 en la app | La app no captura | Ninguno | Ninguno; no sustituye a A/B |
| **D) Micrófono y reproducción separados** (micrófono del teléfono + salida por cable o A2DP) | Con A2DP evita SCO/MODE_IN_COMMUNICATION, de modo que la música mantiene la calidad del perfil de medios (deducción a partir de sco-audio-mgmt) | Latencia de A2DP: «will normally dominate» y suele superar 30-40 ms (umbral de eco percibido; guía del SIG). El micrófono del teléfono capta la sala, no el susurro cercano. | Técnicamente posible con setPreferredDevice por separado (sin fuente que lo documente como caso de uso) | Media | ~0 | Sin cifra | Peor: capta el entorno. Contradice la regla actual «Never switch to the phone mic» | Bajo para la calidad de la música; alto para la experiencia (eco) | Medio (rompe la regla de producto y las pruebas de exclusión) |
| **E) Estrategia por hardware** (cable/USB: A con frecuencia nativa y quizá B; HFP: rama Codex + tiempo de espera de 30 s; LE Audio: probar 32 kHz con setPreferredDevice; A2DP solo: no soportado o advertencia) | Aprovecha lo documentado por ruta: 32 kHz LE (developer.android.com), ajuste por underrun (AAudio), FAST por frecuencia nativa | Bluetooth conserva su latencia de enlace; las cifras de BAP no se obtuvieron | La más amplia, pero con más ramas: API 24/26/29/30/31/33 | Media-alta | ~0 (sin B) | — | Igual que A + setPrivacySensitive | En HFP y LE con comunicación la música se degrada (aviso existente) | Medio (más caminos que probar; requiere una matriz de hardware) |

Notas para el orquestador (sin conclusión final):
- El mayor componente de latencia en Bluetooth no lo controla la app (§3). Ninguna opción A, B o E lo elimina.
- Todas las afirmaciones de mejora cuantitativa proceden de mediciones de Google en dispositivos no especificados o del CDD como umbral de conformidad, no de este caso. Hay que medir con OboeTester Tap-to-Tone (salida Bluetooth) o Round Trip con loopback (cable/USB) en el hardware del propietario.
- La rama Codex (LAT-08) es coherente con la guía. No resuelve LAT-01, LAT-03 ni LAT-04.

## 8. Comprobaciones

| Área | Comprobación | Método | Resultado | Evidencia |
|---|---|---|---|---|
| Fuente de captura | VOICE_RECOGNITION desactiva NS/AGC por defecto, adecuada para monitorizar | fuente externa + inspección estática | PASS | `OratoryVoice.kt:102`; CDD 5.4.2 [C-1-2]/[C-1-3]; NDK audio-latency |
| Calentamiento | Silencio inicial antes de enviar el micrófono | inspección estática + fuente externa | PASS | `OratoryVoice.kt:139-140`; NDK «enqueue buffers of audio data containing silence» |
| Prioridad | Hilo con THREAD_PRIORITY_AUDIO | inspección estática | PASS | `OratoryVoice.kt:46` |
| Ruta | Comprueba routedDevice de entrada y salida antes de cada bloque | inspección estática | PASS | `OratoryVoice.kt:150` |
| Desconexión | AudioDeviceCallback + BECOMING_NOISY registrados y anulados en finally | inspección estática | PASS | `OratoryVoice.kt:112-133,168-169` |
| Comentario NOISY | Orden «antes del altavoz» | fuente externa | FAIL (comentario) | LAT-05 |
| Bluetooth API | setCommunicationDevice solo en API 31+ con clear en finally y MODE_NORMAL restaurado | inspección estática + fuente externa | PASS | `OratoryVoice.kt:65-86`; api_diff 31 |
| Plazo Bluetooth | Espera de 3 s frente a 30 s de la guía | fuente externa | FAIL | LAT-03 |
| Frecuencia FAST | Frecuencia fija con LOW_LATENCY | fuente externa | PARTIAL | LAT-01 |
| Tamaño de bloque | Múltiplo de frames del HAL | cálculo | PARTIAL | LAT-02 (480 no es múltiplo de 128/192/256) |
| Llamadas | Modo y captura silenciada durante la sesión | fuente externa | FAIL | LAT-04 |
| Privacidad | setPrivacySensitive | fuente externa | PARTIAL | LAT-07 |
| Rama Codex | Ajuste de cola por underruns según la guía de AAudio | inspección estática + fuente externa | PASS | LAT-08 |
| LE Audio | 32 kHz con setPreferredDevice | fuente externa | HARDWARE REQUIRED | LAT-06 |
| Latencia extremo a extremo | Medición real | — | HARDWARE REQUIRED | Requiere OboeTester en dispositivo |
| CDD 16/17 §5.6 | Cifras vigentes | fuente externa | BLOCKED | Truncado por la herramienta y proxy (§0) |
| BAP Presentation Delay | Cifras | fuente externa | BLOCKED | §0 |
| Tamaño de Oboe | Bytes por ABI | — | BLOCKED (no documentado) | §2 |

Recuento: PASS 7 · FAIL 4 (incluido el comentario) · PARTIAL 4 · BLOCKED 3 · HARDWARE REQUIRED 2.

Elementos para memoria: ninguno nuevo sobre el usuario.
