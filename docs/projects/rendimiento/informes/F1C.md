# Informe de F1C · Preparar antes de reproducir y caché conectada

## Identidad

- **Responsable, rama y fecha.** Agente F1C, rama `ext/perf-cola`, 18 de diciembre de 2026.
- **SHA de referencia.** `432f1e2742135668e4755767d41549e7b920c150` (`ext/perf-integracion`: base 2.6.15 + plan + CI + F4a + F1A + F1B + F2D).
- **SHA del código ensayado.** `eead88da7b04830eb6179c7a115a9a14ae9bb3cf` (Perf check `50224854255`, ver «Evidencia»).
- **Dependencias.** F1A (conexión compartida, `PiperLink`, inventario) y F1B (caché). No toca la parte
  `PiperLink` de `PiperNarrator.kt` ni los lectores (`RosaryScreen`, `RosaryNarration`, `BibleScreen`, Ajustes).
- **Hipótesis.** Si el audio Piper de un fragmento se prepara durante la campanilla y el del siguiente
  mientras suena el actual (una síntesis a la vez, como mucho un fragmento por delante), el tiempo añadido
  a las pausas litúrgicas desaparece cuando la síntesis cabe en el audio anterior, sin cambiar texto, voz,
  orden ni pausas; y con la caché F1B conectada, las mitades repetidas de las fórmulas no se vuelven a
  sintetizar. Quedaría refutada si una prueba mostrara V antes de 350 ms, una respiración por debajo de
  900 ms contados desde el final real de V, dos síntesis a la vez, un evento de una generación descartada,
  una parte repetida o saltada al caer a Android, o un audio de caché servido para una clave distinta.
- **Alcance.** Gestor de narración y su cola Piper, conexión de la caché, correcciones de la revisión de F1B,
  menores de inventario, pruebas Robolectric con reloj virtual. Sin teléfono ni escucha.

### Archivos

| Archivo | Cambio |
|---|---|
| `app/src/main/java/com/example/data/audio/LiturgicalTtsManager.kt` | Cola con preparación anticipada (`queueAhead`), cola 2.6.15 conservada (`queueInTurn`, `playPiperTemporary`), conexión a la caché, `NarrationPhase`, `UpcomingSpeech`, interruptores `prepareAhead` y `audioCache`, menores de inventario |
| `app/src/main/java/com/example/data/audio/NarrationAudioCache.kt` | Revisión F1B: espera que no reproduce tras fallo, `fd.sync()` antes del renombrado, borrado en IO al devolver, `has()` |
| `app/src/main/java/com/example/data/audio/NarrationAudioIdentity.kt` | Revisión F1B: campo `build` en la identidad y `NarrationAppBuild` |
| `app/src/main/java/com/example/data/audio/PiperVoiceStore.kt` | **Compartido (F1A)**: `invalidate()` al instalar/reparar/eliminar y `forget(pack)` al eliminar |
| `app/src/main/java/com/example/data/audio/PiperNativeSynthesis.kt` | **Compartido (F1A)**: usa `PiperSynthesisProfile.SILENCE_SCALE` (mismo 0,65) |
| `app/src/main/java/com/example/data/audio/PiperNarrator.kt` | **Compartido**: solo `PiperAudioPlayer.play(wav, onStart)`; `PiperLink` intacto |
| `app/src/main/java/com/example/data/audio/SpeechTracker.kt` | **Compartido**: `knows(id)` |
| `app/src/main/java/com/example/data/diagnostics/NarrationTrace.kt` | **Compartido**: `Span.PREPARE`, `Span.AUDIO_WAIT`, `Count.PREPARE_DISCARDED` |
| `app/src/test/java/com/example/PiperTestSupport.kt` | **Compartido (F1A)**: `FakePiper` escribe un WAV válido al responder; `useInlineAudio()` |
| `app/src/test/java/com/example/NarrationBaselineTest.kt` | **Compartido (F4a)**: el motor simulado escribe un WAV válido y usa caché en línea; aserciones intactas |
| `app/src/test/java/com/example/VoiceInventoryTest.kt` | **Compartido (F1A)**: caché en línea y dos ajustes justificados (ver «Pruebas») |
| `app/src/test/java/com/example/PiperRecoveryTest.kt` | **Compartido**: caché en línea (la caída a Android sigue viéndose al instante) |
| `app/src/test/java/com/example/NarrationAudio{Cache,CacheRosary,Identity}Test.kt`, `NarrationAudioTestSupport.kt` | Revisión F1B (campo `build`, fallo compartido, borrado en IO) |
| `app/src/test/java/com/example/NarrationPrepareAheadTest.kt` | Nuevo (16 pruebas) |
| `app/src/test/java/com/example/NarrationCachePlaybackTest.kt` | Nuevo (2 pruebas) |
| `docs/projects/rendimiento/ci/pruebas.txt` | **Compartido**: añade las 2 clases nuevas, no quita ninguna |

### Decisiones deliberadas

- **Dos colas, no una con banderas.** Con `prepareAhead` apagado se ejecuta la cola de 2.6.15 tal cual
  (`queueInTurn`); con `audioCache` también apagado, cada fragmento usa el archivo temporal de 2.6.15
  (`playPiperTemporary`, código original). Así «todo apagado = comportamiento actual exacto» no depende de
  ramas dentro de la cola nueva.
- **El plan se fija al aceptar la petición.** Partes, textos, voces (instantánea de `currentChoice()`),
  generación y cortes (`chunk` con el límite de Piper mientras se use Piper, el de Android después, igual que
  2.6.15). La clave del audio preparado (`AudioKey`) es el texto exacto que recibe Piper, voz, velocidad,
  idioma, papel y mitades: si al llegar su turno la clave no coincide (cambió la velocidad, por ejemplo), lo
  preparado se descarta y se hace de nuevo.
- **Nada se adelanta.** `tracker.register/onStart` (resaltado, `currentlySpeaking`, notificación, contador,
  temporizador de reposo) ocurren en los mismos puntos que en 2.6.15: al empezar el turno del fragmento, no
  cuando su audio está listo. La preparación solo produce audio.
- **Pausas en su propietario.** La campanilla (350 ms) y la respiración (900 ms) siguen siendo `delay` con
  `NarrationTrace.pause` en la cola; la respiración empieza cuando termina de verdad el audio de V
  (`MediaPlayer` completado o `onDone` de Android). Después solo se espera lo que falte del audio de R. Los
  260 ms de `SpeechQueue` siguen en `BibleScreen` (F1D), que espera `isPlaying == false`: ese contrato no cambia.
- **Una síntesis a la vez.** El siguiente fragmento se pide en el `onStart` del actual (Piper:
  `MediaPlayer.start`; Android: `onStart` del utterance), cuando la síntesis del actual ya terminó. El
  anunciado con `UpcomingSpeech` se pide solo tras empezar el último fragmento de la petición.
- **Sin `PREPARE` redundante.** En la cola nueva la síntesis del primer fragmento empieza durante la
  campanilla, así que `PiperNarrator.prepareOnIntent` no aporta nada y no se envía. En la cola 2.6.15 con
  caché, si la primera mitad ya está guardada (`has()`), tampoco se envía (nota de F1A).
- **Fallos.** Una preparación que falla devuelve `null` sin cortar lo que suena; en su turno ese fragmento y
  los restantes de la petición los lee Android, igual que 2.6.15, sin repetir lo oído ni saltar nada.
- **Identidad y actualizaciones (revisión F1B).** Se eligió `versionCode/versionName/buildType/lastUpdateTime`
  de `PackageInfo`: cualquier actualización o reinstalación retira el audio guardado (cambia la clave), aunque
  el `.so` del fonemizador o `phonemeCodepoints` no se puedan leer desde el proceso de la app.

## Contrato para F1D

- **Pedir.** `speakSingle(text, isFemaleVoice, title, upcoming)` y `speakDialogue(leader, response, title, upcoming)`;
  `upcoming: UpcomingSpeech?` es opcional (por defecto `null` = comportamiento sin anticipación entre pasos).
  `UpcomingSpeech.single(text, isFemaleVoice)` o `UpcomingSpeech.dialogue(leader, response)` describen la
  siguiente petición que hará el lector. Es una pista: no dice nada por sí misma; se usa solo si la siguiente
  petición empieza exactamente así (mismo texto, voz, velocidad, idioma); se descarta al parar, pausar,
  saltar, terminar la sesión o pedir otra cosa. El lector solo debe pasarla con la narración activa y nunca
  debe avanzar por anticipado.
- **Estados.** `phase: StateFlow<NarrationPhase>` (hilo principal):
  `IDLE` (nada aceptado, terminado o parado), `ACCEPTED` (aceptada y a tiempo: campanilla, respiración,
  instante entre fragmentos), `PREPARING` (ya debería sonar una voz y su audio aún se está haciendo; sin pausa
  litúrgica pendiente), `AUDIBLE` (suena una voz), `PAUSED` (interrumpida; `resume()` continúa).
  «Preparando voz…» se muestra solo si `PREPARING` dura ≥ 250 ms; nunca durante `ACCEPTED`.
- **Sin cambios.** `isPlaying` (verdadero desde la petición aceptada hasta el final real del último audio),
  `currentlySpeaking`, `interrupted`, `stop()`, `pauseNarration()`, `resume()`.
- **Ajustes.** `NarrationAudioCache.get(context).usage()` → `Usage(storedBytes, storedFiles, filesInUse,
  pendingDeletionBytes)` y `.clear()` → `Cleared(deletedBytes, deferredFiles)`, ambos `suspend`; borrar el
  audio generado no toca las voces instaladas.

## Evidencia

Todas las cifras son de reloj virtual con motor simulado (`FakePiper`): miden lo que añade la cola, no la
latencia de un teléfono. Reproductor con preparación de 0 ms (40 ms en la fila F4a) y 2 s por WAV.

| Caso y condición | N | Antes (2.6.15) | Después (F1C) | Evidencia |
|---|---:|---|---|---|
| V con síntesis de 100 ms y campanilla | 1 | 450 ms | **350 ms** | `audioReadyDuringTheChimeStartsWhenTheChimeEnds` |
| V con síntesis de 600 ms y campanilla | 1 | 950 ms | **600 ms** | `audioSlowerThanTheChimeStartsWhenReadyWithoutAddingTheChime` |
| R lista antes del final de V | 1 | 900 + síntesis | **+900 ms** | `theBreathCountsFromTheRealEndOfTheLeader` |
| R lista 1 200 ms tras el final de V | 1 | 900 + síntesis | **+1 200 ms** | ídem |
| Motor simulado de F4a (400 / 40 ms): V | 1 | 790 ms | **440 ms** | `theBaselineFiguresWithTheEngineOfF4a` |
| Motor simulado de F4a: fin de V a inicio de R | 1 | 1 340 ms | **940 ms** | ídem |
| Motor simulado de F4a: anuncio, primer sonido / huecos | 1 | 440 / 440 ms | **440 / 40 ms** | ídem |
| Decena (12 fórmulas, 24 mitades), primera pasada | 1 | 24 síntesis | **6 síntesis, 18 aciertos** | `aDecadeMakesEachFormulaOnceAndStoredHalvesStartAtTheChime` |
| Mitad guardada: V / respiración | 9 | 350 + síntesis / 900 + síntesis | **350 / 900 ms** | ídem |
| Misma decena otra vez | 1 | 24 síntesis | **0 síntesis, 24 aciertos** | ídem |
| Ambos interruptores apagados | 1 | 750 / 1 300 ms | **750 / 1 300 ms** (idéntico) | `withBothSwitchesOffTheQueueIsThatOf2615` |

Comportamiento comprobado en CI (aserciones exactas): pausa a mitad de preparación (descarta, su respuesta
tardía no suena, `resume()` repite la parte con síntesis nueva); cinco saltos rápidos (solo suena el último,
4 descartes, ningún evento `B` de una generación anterior tras la última petición); parar durante la
preparación; fallo del segundo fragmento (el primero suena entero, Android lee el resto una vez, 1 caída);
Android puro sin cambios (0 conexiones, 0 preparaciones); Piper V + Android R y Android V + Piper R con la
respiración exacta de 900 ms; nunca dos `PREPARE` ni dos `PIPER_REQUEST` abiertos a la vez; la siguiente
petición anunciada se pide solo tras empezar el último fragmento y su V empieza a 350 ms; otra petición o
`stop()` la descartan.

- **CI.** Perf check `50224854255` sobre `eead88da7b04830eb6179c7a115a9a14ae9bb3cf`: 22 clases de `ci/pruebas.txt`, 147 pruebas, 0 fallos.
  Incluye `NarrationBaselineTest` y `RosaryFormulaBaselineTest` en verde.
- **Por lectura de código.** El orden y los puntos de `tracker` son los de 2.6.15; el `MediaPlayer` real
  llama a `onStart` justo tras `start()`; las trazas `Span.PLAYBACK`, `Span.CACHE`, `Count.CACHE_HITS/MISSES` y
  `NarrationTrace.pause` se conservan.
- **Pendiente de teléfono.** Latencia real de síntesis y de `MediaPlayer.prepare`, carga del modelo en frío,
  memoria del audio preparado (un WAV de ~2-10 s por delante), escucha A/B de una decena y de un capítulo.

## Escucha y comportamiento

| Idioma, caso y salida | Voz V/R y velocidad | Claridad A/B | Ritmo A/B | Defecto | Veredicto |
|---|---|---|---|---|---|
| ES | pendiente | pendiente | pendiente | pendiente | pendiente (sin teléfono) |
| EN | pendiente | pendiente | pendiente | pendiente | pendiente (sin teléfono) |
| PT | pendiente | pendiente | pendiente | pendiente | pendiente (sin teléfono) |

El audio no se modifica: la caché guarda el WAV de Piper byte a byte y la síntesis usa los mismos parámetros
(`SILENCE_SCALE` es la misma constante 0,65).

### Pruebas

- Nuevas: `NarrationPrepareAheadTest` (16) y `NarrationCachePlaybackTest` (2), añadidas a `ci/pruebas.txt`.
- `FakePiper` y el motor simulado de F4a escriben ahora un WAV válido al responder (la caché valida el
  archivo; antes devolvían «listo» sin escribir nada). Las pruebas de Piper usan `useInlineAudio()`: la caché
  hace su trabajo de disco en el hilo que llama para que el reloj virtual mida solo motor y reproductor; en
  producción va a IO.
- `VoiceInventoryTest.downloadProgressRebuildsNothing…`: el inicio de una descarga (sin estado → descargando)
  es un cambio de tipo de estado y ahora relee el inventario una vez en segundo plano, como pide el encargo;
  la prueba lo afirma (exactamente una reconstrucción) y sigue afirmando cero lecturas durante el progreso.
- `VoiceInventoryTest.preparingDuringTheChime…`: la expectativa `[PREPARE, SYNTH, SYNTH]` se mantiene para la
  cola 2.6.15 (`prepareAhead = false`) y se añade que con F1C activo no se envía `PREPARE`.

## Riesgos abiertos

- La memoria y el disco del fragmento preparado no se han medido en teléfono (uno como máximo; el efímero se
  borra al devolverse).
- `NarrationAppBuild` usa `lastUpdateTime`: una restauración del sistema que conserve la versión pero cambie
  la fecha retira el audio guardado (solo cuesta resintetizar).
- Si un lector pasara `UpcomingSpeech` con un texto que luego no pide, se sintetiza un fragmento de más y se
  descarta (`PREPARE_DISCARDED`).

## Cómo desactivar o revertir

Interruptores en memoria, sin datos que migrar: `LiturgicalTtsManager.prepareAhead = false` (cola de
2.6.15), `LiturgicalTtsManager.audioCache = false` (archivo temporal de 2.6.15), `NarrationAudioCache.enabled
= false` (todo efímero). Con `prepareAhead` y `audioCache` apagados el comportamiento es el de 2.6.15
(`withBothSwitchesOffTheQueueIsThatOf2615`). Revertir los commits de la rama no deja datos: la caché vive en
`cacheDir`.

## Recomendación

Integrar tras la escucha A/B en teléfono. F1D puede cablear `UpcomingSpeech` en Rosario y coronillas,
`phase` para el indicador y `usage()/clear()` en Ajustes sin tocar la cola.
