# Informe de F4a · Medición inicial

## Identidad

- **Responsable, rama y fecha.** Agente F4a, rama `ext/perf-base`, 18 de diciembre de 2026.
- **SHA de referencia congelado.** CatholicGPT 2.6.15, código 96, `c7983e842e4d6275e7c2b05b4d6d68a4bd323ff7`.
  Rama creada desde `f6fd7db20c5e0b96b2156d6263332459ec0695a3` (integración: base + plan + flujo `Perf check`).
- **SHA del código ensayado (referencia instrumentada).** `939334db78cbf54e49a011d91f9a7c475634081f`.
  Es la base sin cambio de conducta más la instrumentación y las pruebas de este encargo. Es la
  referencia con la que deben compararse F1A, F1B y los demás candidatos.
- **Hipótesis.** La instrumentación local no altera tiempos ni texto de la oración y permite
  contar, por etapa, lo que 01-voces.md diagnostica. Se refutaría si una prueba existente de narración
  cambiara de resultado o si las invariantes de orden, texto y pausas no se cumplieran en la base.
- **Alcance.** Instrumentación, pruebas automáticas de referencia, procedimiento de teléfono y hoja
  de escucha. Sin teléfono en esta máquina: toda medida física queda pendiente.

### Configuración de compilación (leída, sin modificar)

- `app/build.gradle.kts`: `applicationId com.aistudio.sanctafides.qvmrpx`, minSdk 24, targetSdk 36,
  compileSdk 36.1, release sin minificar, debug firmado con `debugConfig`, `useLegacyPackaging` en JNI,
  pruebas unitarias con recursos y `forkEvery = 1`.
- `tools/hermes-preview.gradle`: la distribución es **assembleDebug** con sufijo `.hermespreview`,
  versión 2.6.15 / 96 y comprobación de la huella de firma `b634b6b8…83d9`. Paquete instalado de
  referencia `com.aistudio.sanctafides.qvmrpx.hermespreview`, depurable.
- La comprobación `Perf check` compila `assembleDebug` **sin** `hermes-preview.gradle` (paquete sin
  sufijo, clave desechable). Ese APK no es comparable a la distribución en firma ni en paquete y no
  debe instalarse en el teléfono personal.

### Archivos

| Archivo | Cambio |
|---|---|
| `data/diagnostics/NarrationTrace.kt` | Nuevo. API de medición |
| `data/audio/LiturgicalTtsManager.kt` | Puntos de medida de una línea (+23 −10), sin cambio de lógica |
| `data/audio/PiperNarrator.kt` | Petición, conexión, preparación y reproducción |
| `data/audio/PiperNativeSynthesis.kt`, `PiperPhonemes.kt`, `PiperTtsService.kt` | Etapas en `:piper` |
| `data/audio/PiperVoiceStore.kt` | Comprobación de instalación |
| `ui/screens/BibleScreen.kt` | **Compartido** (F1D/F2B): una línea alrededor de `delay(260)` de `SpeechQueue` y su import |
| `test/.../NarrationBaselineTest.kt`, `RosaryFormulaBaselineTest.kt` | Nuevos |
| `docs/projects/rendimiento/ci/pruebas.txt` | **Compartido**: lista de referencia |
| `tools/perf/` | Nuevo: `captura.sh`, `README.md`, `c1-etapas.sql`, `c1-contadores.sql`, `resumen.py` |
| `docs/projects/rendimiento/escucha/plantilla-escucha.md` | Nuevo |

`RosaryScreen.kt` no se tocó: sus llamadas a `setLanguage` ya quedan contadas dentro del gestor.

## API de instrumentación para F1A, F1B, F1C y F1D

Objeto `com.example.data.diagnostics.NarrationTrace` (interno). Una copia por proceso: lo que ocurre
en `:piper` solo se ve en Perfetto, no en los contadores de la app.

- `NarrationTrace.span(Span, session = NONE, part = NONE) { … }`: mide un bloque, que puede
  suspenderse y cambiar de hilo (sección asíncrona de `android.os.Trace`, API 29+).
- `NarrationTrace.begin(Span, session, part): Open` y `Open.end()` (idempotente) para etapas que
  terminan en un callback.
- `NarrationTrace.count(Count, session, part, by = 1)` y `NarrationTrace.pause(ms, session)`.
- Lectura en pruebas: `calls(Span)`, `totalNanos(Span)`, `value(Count)`, `snapshot()`,
  `timeline()` (si `timelineEnabled = true`, búfer de 512 eventos en memoria) y `reset()`.
- Reloj `SystemClock.elapsedRealtimeNanos` (`System.nanoTime` en pruebas JVM puras). `session` es la
  generación efímera del gestor y `part` el índice de la parte (0 = V, 1 = R). Nunca texto, voces,
  nombres, rutas ni nada personal. Sin disco, sin logcat, sin red. Sin dependencias ni reflexión.
- Coste sin trazar: un incremento atómico y una comprobación `Trace.isEnabled()` por punto; la línea
  de tiempo está apagada por defecto.

| Sección (`Span`) | Nombre Perfetto | Proceso | Dónde |
|---|---|---|---|
| LANGUAGE | `c1.voice.language` | app | `applyLanguage`: `TextToSpeech.setLanguage` |
| INVENTORY | `c1.voice.inventory` | app | `refreshVoices`: `getVoices` |
| VOICE_OPTIONS | `c1.voice.options` | app | `updateVoiceOptions` completo |
| INSTALL_CHECK | `c1.voice.installed` | ambos | `PiperVoiceStore.isInstalled(pack, dir)` |
| CACHE | `c1.voice.cache` | app | **reservado F1B** (consulta de caché) |
| CHIME_WAIT | `c1.voice.chime` | app | 350 ms tras la campanilla, cola Piper |
| PART | `c1.voice.part` | app | un fragmento de una parte en la cola Piper (síntesis + reproducción o Android) |
| BREATH_WAIT | `c1.voice.breath` | app | 900 ms entre V y R, cola Piper |
| ANDROID_UTTERANCE | `c1.android.utterance` | app | voz Android dentro de la cola Piper, de encolado a fin |
| QUEUE_GAP | `c1.queue.gap` | app | 260 ms de `SpeechQueue` entre pasajes |
| PIPER_REQUEST | `c1.piper.request` | app | `PiperNarrator.synthesize` completo |
| CONNECT | `c1.piper.connect` | app | `bindService` hasta conectado o fallo |
| PLAYER_PREPARE | `c1.player.prepare` | app | `MediaPlayer` nuevo hasta `onPrepared` |
| PLAYBACK | `c1.player.play` | app | `start()` hasta fin o parada (aproximación del primer sonido) |
| SERVICE | `c1.piper.service` | `:piper` | petición recibida hasta respuesta |
| MODEL_LOAD | `c1.piper.model` | `:piper` | creación de `OfflineTts` (carga real de ONNX) |
| PHONEME_DATA | `c1.piper.phonemedata` | `:piper` | comprobación o extracción de datos fonéticos |
| PHONEMES | `c1.piper.phonemes` | `:piper` | fonemizador de un fragmento (incluye la anterior) |
| INFERENCE | `c1.piper.inference` | `:piper` | `generateWithConfig` |
| WAV | `c1.piper.wav` | `:piper` | escritura PCM16 al descriptor |

| Contador (`Count`) | Nombre Perfetto | Significado |
|---|---|---|
| REQUESTS | `c1.n.request` | `speakSingle`, `speakDialogue` o `preview` aceptados |
| LANGUAGE_REQUESTS | `c1.n.setlanguage` | llamadas públicas a `setLanguage`, aplicadas o no |
| ANDROID_QUEUED / STARTED / DONE | `c1.n.android.queued/start/done` | utterances Android y sus callbacks |
| ANDROID_FALLBACKS | `c1.n.android.fallback` | parte con voz Piper leída por Android |
| PAUSES / PAUSE_MS | `c1.n.pause`, `c1.n.pause.ms` | pausas litúrgicas programadas y su suma |
| CANCELS | `c1.n.cancel` | parada con algo sonando |
| DISCARDED | `c1.n.discard` | callback tardío de una generación anterior ignorado |
| ERRORS | `c1.n.error` | fallo de reproducción comunicado |
| MODEL_REUSED / MODEL_RELEASED | `c1.n.model.reuse/release` | `:piper` reutiliza o libera el modelo |
| CACHE_HITS / CACHE_MISSES | `c1.n.cache.hit/miss` | **reservados F1B** |

**Contrato para los candidatos.** Conservar estos nombres. Toda pausa litúrgica programada, en el
motor que sea, se registra con `NarrationTrace.pause(ms, session)`; `NarrationBaselineTest` lo exige
(350/900 en diálogo Android). La reproducción Piper debe seguir emitiendo `c1.player.play` (o la
sección que la sustituya con el mismo nombre). F1B usa `CACHE`, `CACHE_HITS` y `CACHE_MISSES`.
F1C puede añadir secciones nuevas (por ejemplo, preparación anticipada) con prefijo `c1.`.

## Evidencia

### Verificado por CI

| Ejecución | SHA | Resultado |
|---|---|---|
| 50206425066 | `e600be35` | Compila. 10 clases: mis dos clases y las existentes en verde; `NovenaNarrationTest` 7/7 en rojo por entorno (ver abajo) |
| 50207699858 | `0a064a6` | Sonda: las cuatro pruebas de referencia fallan a propósito con sus cifras en el mensaje (el registro de CI solo muestra mensajes de fallo y los artefactos no se pueden descargar desde aquí); el resto en verde |
| 50208931163 | `939334db` | **Verde**: las 9 clases de `ci/pruebas.txt` y el APK debug |
| pendiente de anotar | commit de este informe | Mismo código, con `tools/perf` y documentación |

Clases en `ci/pruebas.txt`: NarrationBaselineTest, RosaryFormulaBaselineTest, PiperVoiceSelectionTest,
PiperRecoveryTest, NarrationPlaybackTest, RosaryNarrationTest, RosaryNarrationHolderTest,
NarrationAvailabilityTest, VoiceSettingsUiTest.

**NovenaNarrationTest, fallo previo de entorno.** Lee con `git show 7838a114…:app/src/main/assets/novenas/index.json`
el corte histórico R2 (`NovenaHistoricalR2Replay.kt`). `actions/checkout` clona con profundidad 1, así
que el commit no existe y la prueba falla antes de ejecutar nada de narración
(`R2 base blob unavailable … not in '7838a114…'`). No depende de este cambio. La retiro de la lista;
para incluirla habría que traer ese commit en `perf-check.yml` (`fetch-depth: 0` o un `git fetch` del
SHA), decisión del coordinador. NarrationAvailabilityTest falló una vez al descargar Robolectric y pasó
en el reintento del propio flujo.

### Tabla base automática (Robolectric, motor simulado; no son latencias de teléfono)

| Caso y condición | N | Base | Unidad | Errores | Evidencia |
|---|---:|---|---|---|---|
| Apertura del Rosario (efecto de idioma) | 1 | 1 idioma, 1 inventario, 1 opciones, 3 comprobaciones | llamadas | 0 | 50207699858 |
| Decena, voz Android, paso en diálogo | 12 | 1 idioma, 1 inventario, 1 opciones, 6 comprobaciones, 2 utterances, pausas 350 y 900 | llamadas, ms | 0 | ídem |
| Decena, voz Android, paso de una voz (anuncio, Fátima) | 2 | 1 / 1 / 1 / 6, 1 utterance, sin pausas | llamadas | 0 | ídem |
| Decena completa, voz Android | 14 + apertura | 15 aplicaciones de idioma, 15 lecturas de inventario, 15 reconstrucciones, 87 comprobaciones de archivos | llamadas | 0 | ídem |
| Cinco Siguiente seguidos | 5 | 4 cancelaciones, 8 callbacks descartados, 5 idiomas, 5 inventarios, 10 utterances; solo suena el último paso | llamadas | 0 | ídem |
| Decena Piper simulada (Sharvard 0 y 1) | 14 | 27 peticiones, 27 conexiones (una por petición), mismo número de desconexiones | llamadas | 0 | ídem |
| Petición a V, diálogo Piper simulado | 12 | 790 = 350 campanilla + 400 síntesis + 40 preparación | ms virtuales | 0 | ídem |
| Fin de V a inicio de R | 12 | 1 340 = 900 + 400 + 40 (440 adicionales a la respiración) | ms virtuales | 0 | ídem |
| Anuncio con reflexión (Piper, 2 fragmentos) | 1 | primer sonido 440, hueco entre fragmentos 440 | ms virtuales | 0 | ídem |
| Caso F1B, Rosario de cinco misterios, ES/EN/PT y los cuatro misterios | 1 por combinación | Avemaría 53, Padrenuestro 6, Gloria 6: 130 peticiones teóricas, 6 claves | repeticiones | 0 | ídem |
| Longitud de cada mitad (V/R) | 18 | ES Padrenuestro 141/177, Avemaría 149/102, Gloria 48/78; EN 116/174, 123/86, 63/79; PT 144/182, 127/89, 44/71. Máximo 182 ≤ 260 | caracteres | 0 | ídem |

El caso cuantitativo de F1B coincide exactamente con el plan (53/6/6, 130, 6). Ninguna mitad se
fragmenta con el límite de 260.

### Medidas físicas

| Caso y condición | Estado | Motivo |
|---|---|---|
| Primer uso, motor frío, motor activo, acierto en caché (V01) | pendiente | Sin teléfono. Extracción y descarga solo en paquete de laboratorio (F3) |
| Pausa entre voces audible y latencia al primer sonido (V02) | pendiente | Sin teléfono ni referencia externa sincronizada |
| Lectura bíblica, Misa y novena (V06) | pendiente | Sin teléfono |
| Inicio en frío y retorno (U01) | pendiente | Sin teléfono |
| Memoria de app y `:piper` (PSS, nativa) | pendiente | Sin teléfono |
| Lista de dispositivos | pendiente | Solo el teléfono del propietario está previsto; ficha con `captura.sh dispositivo` |

Procedimiento exacto en `tools/perf/README.md`. La app personal se puede trazar ya sin instalar nada
(solo eventos del sistema). La referencia instrumentada necesita un paquete de laboratorio con
identificador propio, que corresponde a F3; nunca se instala encima de la app personal.

## Diagnóstico de 01-voces.md contrastado con el código

| Punto (símbolo) | ¿Sigue presente? | Comprobación |
|---|---|---|
| `RosaryScreen.narrate` llama a `setLanguage` en cada paso, además de `LaunchedEffect(lang)` | Sí | Código: primera línea de `narrate` y efecto por idioma. Prueba: 1 aplicación por paso y 1 en la apertura |
| `LiturgicalTtsManager.setLanguage` reaplica idioma, lee voces y reordena opciones; la selección comprueba archivos | Sí | Código: `setLanguage` → `applyLanguage` sin comprobar si ya está aplicado → `refreshVoices` → `updateVoiceOptions` → `installedPacks`; `currentChoice` → `chooseVoices` → `installedPacks` otra vez. Prueba: 1/1/1 y 6 comprobaciones (3 paquetes ES × 2) por paso, en el hilo principal. `setLanguage` y `getVoices` son llamadas Binder al motor |
| `queueMixed` y `playPiper`: espera, sintetiza un WAV temporal, lo reproduce entero y lo borra antes del siguiente | Sí | Código y prueba Piper simulada: la síntesis de R empieza tras los 900 ms, por lo que el hueco real es 900 + síntesis + preparación (1 340 ms con 400 + 40) |
| `PiperNarrator`: mutex, conexión por petición, descriptor, espera de hasta 30 s, desconexión; `MediaPlayer` nuevo por WAV | Sí | Código. Prueba: 27 conexiones para 27 peticiones, una preparación por WAV |
| `PiperNativeSynthesis.engineFor` retiene el motor del mismo paquete y libera al cambiar | Sí | Código. Contadores `c1.n.model.reuse/release` en `:piper`, solo visibles en Perfetto (pendiente de teléfono) |
| `PiperPhonemes` ejecuta el fonemizador por fragmento y reutiliza la extracción completa | Sí | Código: `ProcessBuilder` por llamada; `pronunciationData` vuelve en cuanto existen `phondata` y `es-419` |
| `SpeechQueue`: el siguiente pasaje se pide tras el fin y 260 ms | Sí | Código de `rememberSpeechQueue`: espera `isPlaying == false` y `delay(260)`, ahora sección `c1.queue.gap` |
| No vuelve a descargar la voz al pulsar Escuchar | Confirmado | La descarga solo existe en `PiperVoiceStore.download`, iniciada desde Ajustes |

## Escucha y comportamiento

| Idioma, caso y salida | Voz V/R y velocidad | Claridad y pronunciación | Ritmo y naturalidad | Defecto | Veredicto |
|---|---|---|---|---|---|
| ES | pendiente | pendiente | pendiente | pendiente | pendiente: sin oyente ni teléfono |
| EN | pendiente | pendiente | pendiente | pendiente | pendiente |
| PT | pendiente | pendiente | pendiente | pendiente | pendiente |

Hoja lista en `docs/projects/rendimiento/escucha/plantilla-escucha.md` para la escucha de control de
la base (app personal 2.6.15) antes de comparar F1.

- **Invariantes que fijan las pruebas** (deben seguir verdes en cada candidato): orden V → R; texto
  completo de cada parte (sin recorte ni duplicado); campanilla 350 ms y respiración 900 ms
  programadas en diálogo Android; en Piper, cada mitad suena una sola vez, V antes de R, la voz
  nunca empieza antes de 350 ms y R nunca invade los 900 ms; anuncio largo troceado a ≤ 260
  caracteres sin perder texto; tras cinco Siguiente seguidos solo suena el último paso y no hay error.
- **Cotas «no peor que la base»**: por paso ≤ 1 idioma, ≤ 1 inventario, ≤ 1 reconstrucción,
  ≤ 6 comprobaciones; en Piper simulado ≤ 790 ms a V, ≤ 1 340 ms entre V y R, ≤ 440 ms al primer
  fragmento sin campanilla; conexiones ≤ peticiones. Admiten la caché (una mitad en caché puede no
  pedir síntesis, pero sí debe sonar) y la conexión compartida.
- **Privacidad**: ningún punto registra texto, voz, ruta ni identificador personal; la línea de
  tiempo solo guarda nombres constantes, números y tiempos, en memoria y apagada por defecto.
- **Datos**: ningún cambio toca almacenamiento, preferencias, Room, voces ni copias de seguridad.

## Riesgos abiertos

- `Trace.beginAsyncSection`/`setCounter` solo existen desde API 29: en Android 7 a 9 no hay secciones
  en Perfetto (los contadores en memoria siguen funcionando).
- `resumen.py` y las consultas SQL no se han ensayado con una traza real (no hay teléfono); la lógica
  de percentiles sí se comprobó con datos ficticios.
- Los tiempos de la prueba Piper son de un motor simulado: describen la estructura de esperas de la
  base, no la latencia del teléfono.
- El APK de `Perf check` usa el identificador de producción: instalarlo en el teléfono personal
  requeriría decisión expresa.

## Cómo desactivar o revertir

La instrumentación no tiene conducta propia: sin Perfetto activo solo incrementa contadores en
memoria. Para retirarla basta revertir `dae5481` (código) y los commits de pruebas; no hay datos que
migrar ni borrar.

## Requisitos para el siguiente agente

- F1A parte de `939334db` (o del commit de este informe). Debe mantener verdes las clases de
  `ci/pruebas.txt` y bajar las cifras de idioma, inventario y comprobaciones por paso.
- F1B usa `Span.CACHE`, `Count.CACHE_HITS` y `Count.CACHE_MISSES`; el recuento 53/6/6 queda fijado en
  `RosaryFormulaBaselineTest`.
- F1C conserva `NarrationTrace.pause` en el propietario de cada pausa y la sección `c1.player.play`.
- F3 prepara el paquete de laboratorio que permite instalar la referencia instrumentada.
- Dictamen independiente: pendiente (F4b).
