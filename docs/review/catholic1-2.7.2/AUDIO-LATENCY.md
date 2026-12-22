# Amplificador de voz · auditoría de seguridad, privacidad y latencia

Ruta: Mi camino → Mi oratorio → Ambiente → Sonido → Amplificador de voz.
Código auditado: `OratoryVoice.kt` y `OratoryActivity.kt` en CatholicGPT `bb112e6e` (2.7.2), la rama sin integrar de Codex
`ext/oratorio-bt-latencia` (`ac365b8`) y mi candidato `ext/critico-272-oratorio-bt`.

Métodos, siempre indicados en cada fila:

- **Inspección estática** del Kotlin, del JavaScript de la escena y del puente WebView.
- **Simulación ejecutada** en GitHub Actions con Robolectric (`OratoryVoiceSimulationTest`): dispositivos sintéticos,
  micrófono sintético y un «altavoz» que registra cada bloque escrito con la ruta activa. Prueba el código, no la acústica.
- **Cálculo** a partir de los parámetros reales del código.
- **Prueba ejecutada en emulador** Android 14 x86_64 (`OratoryVoiceDeviceProbeTest`). Valores del emulador, no de un teléfono.
- **Fuentes oficiales** (Android, AOSP, Oboe, Bluetooth SIG) en [notas/latencia-fuentes.md](notas/latencia-fuentes.md), con URL en cada dato.

No hubo medición física de latencia ni prueba con auriculares reales: eso queda en [HARDWARE-PENDING.md](HARDWARE-PENDING.md).

## 1. Recorrido de la señal en 2.7.2 (inspección estática y cálculo)

| Tramo | Cable / USB | Bluetooth (Android 12+) |
|---|---|---|
| API de captura | `AudioRecord`, fuente `VOICE_RECOGNITION`, PCM16 mono | igual, en `MODE_IN_COMMUNICATION` con `setCommunicationDevice` (SCO o LE Audio) |
| API de reproducción | `AudioTrack`, `USAGE_MEDIA`, `CONTENT_TYPE_SPEECH`, `PERFORMANCE_MODE_LOW_LATENCY` | `USAGE_VOICE_COMMUNICATION`, mismo modo |
| Frecuencia | 48 000 Hz fija | 16 000 Hz fija |
| Bloque de lectura y escritura | 480 frames = **10,0 ms** | 160 frames = **10,0 ms** |
| Reserva de captura | max(1920 frames = 40 ms, mínimo del sistema) | max(640 frames = 40 ms, mínimo) |
| Búfer de reproducción | max(960 frames = **20 ms**, mínimo del sistema) | max(320 frames = **20 ms**, mínimo) |
| Procesado | `amplify()`: ganancia entera 1–8 y compresor instantáneo x·16384/(16384+|x|) | igual |
| Conversiones | ninguna en la app; Android remuestrea si 48 kHz no es la frecuencia del dispositivo | Android remuestrea entre 16 kHz y el códec del enlace |
| Hilo | un hilo con `THREAD_PRIORITY_AUDIO`, lecturas y escrituras bloqueantes | igual |
| Asignaciones en el bucle | ninguna (el bloque se reutiliza); un `main.post` solo al confirmar la ruta | igual |
| Efectos que añaden latencia | ninguno pedido; `VOICE_RECOGNITION` desactiva AGC y supresión de ruido por CDD | en modo comunicación el fabricante puede aplicar procesado de llamada |

**Duración teórica de la parte que controla la app** (no es latencia de extremo a extremo): un bloque de captura (10 ms)
más la ocupación de la cola de reproducción, que con escrituras bloqueantes puede llegar al búfer de 20 ms o al mínimo
del sistema si es mayor. Es decir, **entre 10 y unos 30 ms antes de que intervengan el HAL, el mezclador y los auriculares**.
En el emulador, Android 14 dio un mínimo de 4360 frames a 48 kHz (**90,8 ms**) y 1464 a 16 kHz (**91,5 ms**), y no concedió el
modo de baja latencia (`performanceMode=0`, `FEATURE_AUDIO_LOW_LATENCY=false`)
([evidencia](evidence/ci/run-51171494410/out-emulator/emulator/audio_probe.txt)). Como la app usa el máximo entre su valor y el mínimo,
en un dispositivo así la cola podría llegar a 90 ms. En un teléfono con ruta rápida el mínimo suele ser mucho menor, pero
la app no lo comprueba ni lo limita.

Coste del procesado medido en la JVM del runner: **entre 0,8 y 1,4 µs por bloque de 10 ms** según la ejecución ([dsp_cost.txt](evidence/ci/run-51174183854/out-audit/audit/files/voice/dsp_cost.txt)).
El procesado no es un factor de latencia.

### 1.1 Comportamiento del limitador (cálculo ejecutado con la función real)

`amplify()` no es una ganancia lineal con un limitador aparte: es una curva continua. Datos de
[dsp_transfer.csv](evidence/ci/run-51174183854/out-audit/audit/files/voice/dsp_transfer.csv) y [dsp_thd.csv](evidence/ci/run-51174183854/out-audit/audit/files/voice/dsp_thd.csv):

- La salida se acerca a 16 384 (−6 dBFS) sin alcanzarlo: el máximo medido con entrada a fondo y 8× es 15 420 (−6,55 dBFS). No hay saturación digital.
- La ganancia efectiva baja con el nivel: con una entrada a −30 dBFS, «8×» da 5,31× y «2×» da 1,775×. El control «8×» no significa 8× para una voz normal.
- Al ser instantáneo, el compresor genera distorsión armónica en niveles medios y altos. Con 8×: 2,5 % a −40 dBFS, 6,76 % a −30 dBFS y 14,9 % a −20 dBFS. Con 2× a −30 dBFS: 2,0 %.
  Para susurros es inaudible; para una voz normal con ganancia alta puede notarse como aspereza.

Esto es coherente con la documentación («Es una ganancia de señal, no una medida de volumen acústico»), pero la etiqueta
del control promete más de lo que da con voz normal (hallazgo VOZA-07).

## 2. Seguridad y privacidad

Resultados de la simulación ejecutada: ver la tabla de la sección 5. Resumen por requisito:

| Requisito | 2.7.2 | Método | Resultado |
|---|---|---|---|
| Sin auriculares no se abre el micrófono ni se reproduce nada | se responde «headset» antes de crear AudioRecord | simulación + emulador | **PASS** (emulador: `noHeadset status=headset activeRecordingsAfter=0`) |
| Auriculares sin micrófono (cable o A2DP) | rechazados; nunca se combina el micrófono del teléfono con otra salida | simulación | **PASS** |
| Nunca se usa el altavoz como alternativa | se comprueba `routedDevice` de entrada y salida antes de cada escritura | simulación | **PASS** en el código; los bloques ya encolados dependen de Android (**HARDWARE REQUIRED**) |
| Desconexión durante el uso | `ACTION_AUDIO_BECOMING_NOISY` y `AudioDeviceCallback`, ambos entregados en el hilo principal | simulación + estática | PASS con retraso posible (VOZA-02) |
| Cambio de ruta | detectado en la siguiente lectura (≤ 1 bloque) | simulación | PASS; sin escucha inmediata (VOZA-02) |
| Llamada que entra mientras se escucha | solo se mira el modo al arrancar | simulación | **FAIL** (VOZA-01) |
| Foco de audio | no se pide ni se escucha | simulación + estática | FAIL documentado como decisión (VOZA-03) |
| Micrófono abierto al salir, girar, bloquear o ir a segundo plano | `onPause` llama a `stop()`; el hilo libera AudioRecord tras la lectura en curso | estática + simulación (`stopReleasesTheMicrophoneQuickly`) | PASS |
| Revocar el permiso con la app abierta | Android termina el proceso | **emulador**: `pid before=8628 after=none` | PASS |
| Persistencia accidental de la activación | los ambientes no guardan la voz; al volver no se reactiva | estática (`oratory.js`, `voz.md`) | PASS |
| Sin almacenamiento, red ni registros de la voz | ningún archivo, log ni envío; el bloque se pone a cero al terminar | estática | PASS |
| Captura compartida con otra app | no se marca como sensible (`setPrivacySensitive`) | estática | FAIL menor (VOZA-05) |
| Condiciones de carrera al detener | `generation` se incrementa en el hilo principal; `stop()` pausa y vacía bajo cerrojo | estática + 20 ciclos simulados | PASS |
| Liberación de AudioRecord, AudioTrack, receptor y callback | en `finally` | simulación (20 ciclos, receptores antes = después) | PASS |

Conclusión de seguridad: **no encontré ningún camino en el código por el que la voz capturada se envíe al altavoz,
se guarde o salga del teléfono.** El riesgo que queda es el audio ya entregado a Android en el instante de la desconexión
(hasta el tamaño de la cola), que solo se puede medir con un teléfono.

## 3. Hallazgos del amplificador

Formato completo de 15 campos. Los hallazgos LAT-01 a LAT-08 de [notas/latencia-fuentes.md](notas/latencia-fuentes.md)
quedan absorbidos aquí cuando coinciden.

### VOZA-01 · P1 · Una llamada que entra mientras se escucha no detiene el amplificador
1. ID: VOZA-01 (incluye LAT-04)
2. Severidad: P1
3. Pantalla: Mi oratorio, panel Sonido
4. Ruta: Mi camino → Mi oratorio → Ambiente → Sonido → Escuchar mi voz
5. Pasos: activar con auriculares; recibir una llamada que se contesta desde la notificación (la actividad no pasa por `onPause`).
6. Esperado: el amplificador se detiene, libera el micrófono e informa.
7. Observado: solo se comprueba `audio.mode` al arrancar. Durante la sesión no hay `OnModeChangedListener`, ni sondeo, ni
   `AudioRecordingCallback`. Android silencia la captura de la app durante la llamada
   (https://developer.android.com/media/platform/sharing-audio-input), así que no hay fuga de voz, pero el micrófono sigue
   abierto (indicador verde) y la escena dice «Te escuchas en los auriculares».
8. Evidencia: simulación `aCallThatStartsWhileListeningStopsTheMonitor` (FAIL en 2.7.2) y `OratoryVoice.kt:60`.
9. Archivo: `app/src/main/java/com/example/ui/screens/OratoryVoice.kt:58-60, 146-163`
10. Causa: el modo solo se valida en `monitor()`.
11. Solución: escuchar `OnModeChangedListener` (API 31+), sondear el modo cada 250 ms (todas las versiones) y
    `registerAudioRecordingCallback` con `isClientSilenced` (API 29+). Implementado en el candidato.
12. Riesgo de regresión: bajo; un falso positivo solo apaga el amplificador.
13. Esfuerzo: S
14. Dependencias: ninguna
15. Aceptación: la simulación pasa; en teléfono, con una llamada real el indicador de micrófono se apaga en menos de 1 s.

### VOZA-02 · P2 · Las alarmas de desconexión llegan por el hilo principal y el cambio de ruta se detecta solo en la siguiente lectura
1. ID: VOZA-02 (incluye LAT-05)
2. Severidad: P2 (privacidad, sin fuga demostrada)
3–4. Igual que VOZA-01
5. Pasos: escuchando, desenchufar el cable con la interfaz ocupada (por ejemplo, durante una animación pesada de la vela).
6. Esperado: silencio inmediato, sin depender del hilo de interfaz.
7. Observado: `AudioDeviceCallback` y el receptor `BECOMING_NOISY` se entregan en el `Looper` principal. Si el hilo principal
   está ocupado, la orden de parar llega tarde. La comprobación de ruta del bucle protege los bloques siguientes, pero no hay
   `addOnRoutingChangedListener`, y el comentario afirma un orden («Android sends this before it moves the sound to the
   speaker») que la documentación no garantiza (https://developer.android.com/media/platform/output).
8. Evidencia: `OratoryVoice.kt:120-131`; simulación `headsetRemovalCallbackStopsAndSilencesTheTrack` y
   `routeMovingToTheLoudspeakerStopsBeforeAnyVoiceReachesIt`.
9. Archivo: `OratoryVoice.kt:112-133`
10. Causa: todo se registra con `main`.
11. Solución: hilo propio para las alarmas, `OnRoutingChangedListener` en AudioTrack y AudioRecord que silencia y vacía al
    instante, y cola corta (VOZA-04) para reducir lo ya entregado. Implementado en el candidato.
12. Riesgo: bajo.
13. Esfuerzo: S
14. Dependencias: VOZA-04 reduce el audio en vuelo.
15. Aceptación: en teléfono, a volumen bajo y con palabras de prueba, nadie oye la voz por el altavoz al desconectar (10 intentos por tipo de auricular).

### VOZA-03 · P2 · No participa en el foco de audio
1. ID: VOZA-03
2. Severidad: P2
3–4. Igual
5. Pasos: escuchando, abrir otra app de audio o una nota de voz.
6. Esperado según el encargo: «pérdida de foco de audio» gestionada.
7. Observado: no se pide foco. Decisión que recomiendo mantener: pedir foco pausaría la música y la vela del WebView, que el
   dueño quiere oír a la vez. La protección correcta es la de VOZA-01 (modo y captura silenciada), no el foco.
8. Evidencia: simulación `monitorRequestsAudioFocus` (FAIL esperado en ambas ramas).
9. Archivo: `OratoryVoice.kt`
10. Causa: decisión de diseño no documentada.
11. Solución: documentarlo en `voz.md` y cubrirlo con VOZA-01.
   **Decisión del propietario (22 de diciembre de 2026):** la voz se mezcla encima de la música y los efectos, «como
   llevarse la mano al oído», sin pedir foco. En el candidato la prueba pasa a vigilar eso (`monitorLeavesMusicAndEffectsPlaying`)
   y `voz.md` lo documenta.
12. Riesgo: ninguno.
13. Esfuerzo: S
14. Dependencias: VOZA-01
15. Aceptación: texto en `voz.md` y prueba de llamada en teléfono.

### VOZA-04 · P2 · Frecuencia y bloques fijos, y cola de reproducción sin límite propio
1. ID: VOZA-04 (incluye LAT-01, LAT-02 y LAT-08)
2. Severidad: P2 (rendimiento; es la causa principal de latencia controlable por la app)
3–4. Igual
5. Pasos: escuchar con cable en un teléfono cuya frecuencia nativa sea 44,1 kHz o cuyo búfer mínimo sea grande.
6. Esperado: ruta rápida y cola de 2 bloques.
7. Observado: 48 kHz fijos con `PERFORMANCE_MODE_LOW_LATENCY`, cuyo javadoc exige que la frecuencia coincida con la de salida;
   bloques de 480 frames que no son múltiplo de `PROPERTY_OUTPUT_FRAMES_PER_BUFFER`; y búfer igual al mínimo del sistema, que
   en el emulador fue de 90,8 ms. Codex redujo la cola solo en Bluetooth (`ext/oratorio-bt-latencia`).
8. Evidencia: sonda del emulador; fuentes en notas/latencia-fuentes.md §1.2.
9. Archivo: `OratoryVoice.kt:95-111`
10. Causa: parámetros fijos.
11. Solución: frecuencia nativa, bloques de unos 5 ms en ráfagas enteras del HAL y cola que empieza en 2 bloques y crece
    con cada underrun hasta el tamaño original. Implementado en el candidato (`VoiceBuffer.wired`, `MonitorQueue`).
12. Riesgo: medio (más despertares del hilo; cubierto por el crecimiento automático de la cola).
13. Esfuerzo: M
14. Dependencias: ninguna
15. Aceptación: `VoicePlanTest`; en teléfono, `dumpsys media.audio_flinger` muestra la pista marcada «F» y OboeTester o un
    bucle de cable da una latencia menor que 2.7.2 en el mismo equipo.

### VOZA-05 · P3 · La captura no se marca como sensible a la privacidad
1. ID: VOZA-05 (LAT-07)
2. Severidad: P3
3–4. Igual
5. Pasos: escuchando, invocar el Asistente.
6. Esperado: nadie más captura a la vez (Android 11+ con `setPrivacySensitive(true)`).
7. Observado: `VOICE_RECOGNITION` no es privada por defecto (https://developer.android.com/media/platform/sharing-audio-input).
8. Evidencia: `OratoryVoice.kt:102`
9. Archivo: `OratoryVoice.kt:102-104`
10. Causa: no se llama al método.
11. Solución: `setPrivacySensitive(true)` en API 30+. Implementado en el candidato.
12. Riesgo: ninguno.
13. Esfuerzo: S
14. Dependencias: ninguna
15. Aceptación: revisión de código; en teléfono, el Asistente no recibe audio mientras el amplificador está activo.

### VOZA-06 · P2 · Bluetooth: espera de 3 s para la ruta de comunicación y 16 kHz forzados en LE Audio
1. ID: VOZA-06 (LAT-03 y LAT-06)
2. Severidad: P2
3–4. Igual
5. Pasos: activar con unos auriculares Bluetooth que tardan en abrir el perfil de llamada.
6. Esperado: esperar lo que Android documenta («wait a maximum of 30 seconds»,
   https://developer.android.com/develop/connectivity/bluetooth/ble-audio/audio-manager) mostrando «Conectando…».
7. Observado: 60 × 50 ms (2.7.2) o 150 × 20 ms (Codex) y después «Conecta auriculares con micrófono», mensaje engañoso
   cuando los auriculares sí están conectados. En LE Audio se fuerza 16 kHz aunque el dispositivo admita 32 kHz.
8. Evidencia: `OratoryVoice.kt:74-80`
9. Archivo: igual
10. Causa: plazo corto y frecuencia fija.
11. Solución: 10 s cancelables cada 20 ms y 32 kHz cuando micrófono y salida LE Audio lo anuncian. Implementado en el candidato.
12. Riesgo: bajo.
13. Esfuerzo: S
14. Dependencias: ninguna
15. Aceptación: en teléfono con LE Audio, la escena llega a «Bluetooth activo».

### VOZA-07 · P3 · La etiqueta «8×» no describe la ganancia real con voz normal
1. ID: VOZA-07
2. Severidad: P3
3–4. Igual
5. Pasos: comparar en dsp_transfer.csv la ganancia efectiva a −20 dBFS con 8×.
6. Esperado: que el control no prometa más de lo que hace.
7. Observado: a −30 dBFS, «8×» da 5,31× con un 6,76 % de distorsión armónica; a −20 dBFS la distorsión llega al 14,9 %.
8. Evidencia: [dsp_transfer.csv](evidence/ci/run-51174183854/out-audit/audit/files/voice/dsp_transfer.csv)
9. Archivo: `OratoryVoice.kt:181-185`, `oratory.js:503-507`
10. Causa: compresor instantáneo.
11. Solución: separar ganancia lineal y limitador con envolvente (hecho en el candidato: 0,005 % de distorsión a −30 dBFS con 8×, pico ≤ 16 384), o cambiar el texto a «Nivel 1–8». No publicar sin escucha.
12. Riesgo: bajo.
13. Esfuerzo: S
14. Dependencias: prueba de escucha
15. Aceptación: prueba de escucha del dueño.

### VOZA-08 · P3 · El mensaje de permiso pide ir a Ajustes pero no ofrece el botón
1. ID: VOZA-08
2. Severidad: P3
3–4. Igual
5. Pasos: denegar el permiso dos veces («No volver a preguntar») y tocar «Escuchar mi voz».
6. Esperado: un enlace a los ajustes de la app.
7. Observado: solo el texto «Permite el micrófono en Ajustes…». La lógica de permiso es correcta (una petición por visita,
   nunca se activa al volver de la ventana de permiso).
8. Evidencia: `oratory.js:471`, `OratoryActivity.kt:64-90`
9. Archivo: igual
10. Causa: falta una dirección `oratory://settings`.
11. Solución: acción que abra `Settings.ACTION_APPLICATION_DETAILS_SETTINGS`.
12. Riesgo: bajo.
13. Esfuerzo: S
14. Dependencias: ninguna
15. Aceptación: con permiso denegado permanentemente, el enlace abre los ajustes de Catholic1.

## 4. Investigación de latencia y recomendación

Datos con fuente (todos en [notas/latencia-fuentes.md](notas/latencia-fuentes.md)):

- Android recomienda para la ruta rápida la frecuencia nativa y búferes en múltiplos de `PROPERTY_OUTPUT_FRAMES_PER_BUFFER`.
  `VOICE_PERFORMANCE` (API 29) es la fuente pensada para reproducir en directo lo captado: «The capture path will minimize
  latency and coupling with playback path».
- CDD de Android 9: ida y vuelta continua recomendada ≤ 50 ms; Pro Audio ≤ 20 ms. Muchos teléfonos no son Pro Audio.
- Oboe publica, para un dispositivo no identificado, 20 ms de ida y vuelta siguiendo todas las recomendaciones (callback,
  MMAP) y 62 ms con escritura bloqueante sin MMAP, que es el patrón de la app.
- Bluetooth: con SCO activo Android no permite A2DP a la vez, así que la música baja de calidad. El Bluetooth SIG señala que
  por encima de 30–40 ms se percibe eco, y que la latencia de A2DP suele dominar. La latencia del enlace no la controla la app.
- No hay API pública de sidetone o monitorización directa por hardware para apps.

### Alternativas

| | Beneficio esperado | Límites físicos | Compatibilidad | Complejidad | APK | Batería | Privacidad | Música y vela | Regresión |
|---|---|---|---|---|---|---|---|---|---|
| **A. Optimizar el Kotlin actual** (candidato) | Quita la parte evitable de la app: cola de 2 bloques, ruta rápida, `VOICE_PERFORMANCE` | HAL y enlace Bluetooth intactos | API 24+ | Baja | 0 | Igual o algo más por bloques de 5 ms | Mejora (paradas inmediatas, privacidad de captura) | Sin cambio | Baja–media |
| **B. Migrar solo el amplificador a Oboe/AAudio** | Callback de alta prioridad y MMAP exclusivo donde exista: el único camino documentado hacia ~20 ms en cable | MMAP depende del fabricante; en API 24–27 Oboe usa OpenSL ES y no respeta `deviceId` | Útil de verdad en API 27–28+ | Alta: NDK, CMake, C++ y nueva superficie de errores | `liboboe.so` + `libc++_shared.so` × 4 ABI; no documentado, hay que medirlo | Similar | AAudio desconecta en vez de reenrutar: más seguro | Sin cambio | Media–alta |
| **C. Monitorización directa** | Latencia casi nula | Sin API pública; solo auriculares o interfaces USB con monitorización propia | Depende del hardware | — | 0 | — | Excelente | — | — |
| **D. Micrófono del teléfono + auriculares** | Permite auriculares solo de música (A2DP) | A2DP suele superar el umbral de eco; capta la sala | Amplia | Media | 0 | — | Peor: micrófono lejano, más ruido | A2DP conserva la música | Media; contradice el diseño actual |
| **E. Estrategias por hardware** | Cada ruta con su mejor ajuste | — | Amplia | Media | 0 | — | Igual | — | Media |

### Recomendación

1. **Ahora: A, con E como forma** (el candidato ya lo hace: cable/USB con frecuencia nativa y cola corta; SCO con el ajuste
   de Codex; LE Audio a 32 kHz cuando el equipo lo ofrece). Es el único cambio que no añade dependencias ni riesgo a la música.
2. **Después de medir A en el teléfono del dueño:** si con cable sigue por encima de unos 30 ms, prototipar B solo para la
   ruta de cable/USB en API 28+, detrás de un interruptor, conservando A como alternativa.
3. **Bluetooth:** no prometer menos de lo que da el enlace. Con auriculares clásicos (SCO) la cola de la app puede bajar a
   ~10 ms, pero el enlace añade su propia latencia, que puede hacer que la voz se perciba como eco. LE Audio (Android 13+)
   es la mejor opción inalámbrica. Recomiendo que la escena diga que con Bluetooth puede notarse retraso y que con cable es
   más natural (ya lo dice en parte).
4. **D no**: obligaría a usar el micrófono del teléfono y A2DP, con más retraso y peor privacidad.

Objetivos del encargo: < 20 ms solo parece alcanzable con cable en teléfonos con ruta rápida y probablemente con B;
20–40 ms es un objetivo razonable para A con cable; en Bluetooth el objetivo es «la menor latencia estable», sin cifra
prometida. **Nada de esto está medido**: ver el protocolo de medición en HARDWARE-PENDING.md.

### Plan por fases

| Fase | Contenido | Estado |
|---|---|---|
| 1 | Candidato A+E (`ext/critico-272-oratorio-bt`): ráfagas del HAL, cola adaptativa en ambas rutas, paradas inmediatas por ruta, modo y captura silenciada, `VOICE_PERFORMANCE`, privacidad, espera BT de 10 s, LE Audio a 32 kHz | Hecho, en revisión, sin APK |
| 2 | Prueba del dueño en teléfono (cable, USB, SCO, LE Audio) con el protocolo de HARDWARE-PENDING.md, y `dumpsys media.audio_flinger` | Pendiente de hardware |
| 3 | Si hace falta: prototipo Oboe solo para cable/USB en API 28+, detrás de un interruptor | Condicionado a la fase 2 |
| 4 | Textos de la escena: «Nivel» en lugar de «×», enlace a ajustes, aviso de Bluetooth | Propuesta (VOZA-07, VOZA-08) |

## 5. Pruebas ejecutadas

Todo lo de esta sección es **simulación ejecutada** (Robolectric con sombras propias de `AudioRecord` y `AudioTrack` que
registran cada escritura, su ruta y su estado) o **ejecución en emulador**. No hay ninguna medición física de latencia:
eso exige un teléfono y auriculares reales (HARDWARE-PENDING.md).

### 5.1 Versión 2.7.2 (ejecución 51174183854)

| Escenario | Resultado | Dato observado |
|---|---|---|
| Cable: silencio inicial, voz solo a los auriculares, liberación | PASS | bloque de 480 muestras (10 ms) a 48 kHz; 1 bloque de silencio antes de la voz; 0 bloques audibles tras parar |
| Sin auriculares · auriculares sin micrófono · solo A2DP | PASS | micrófono sin abrir; estado «headset» |
| Ruta al altavoz · retirada del dispositivo · `BECOMING_NOISY` · Bluetooth que cae al auricular del teléfono | PASS | 0 bloques con voz hacia el altavoz o el auricular |
| Bluetooth SCO | PASS | modo 3 (comunicación) durante el uso y 0 al terminar; 16 kHz, 160 muestras |
| 20 ciclos de activar y parar | PASS | 20/20/20; receptores registrados 11 → 11 |
| Arrancar durante una llamada | PASS | «busy», micrófono no iniciado |
| Llamada que entra mientras se escucha | **FAIL** | micrófono sin liberar a los 1,5 s (VOZA-01) |
| Foco de audio | **FAIL** | no se pide (VOZA-03) |
| Tiempo de parar a liberar | PASS | mediana 5,3 ms, máximo 5,6 ms (incluye el sondeo de 5 ms de la prueba) |
| Ganancia efectiva a 2× con entrada 1000 | dato | 1,782× |

Archivos: [evidence/ci/run-51174183854/out-audit/audit/files/voice/](evidence/ci/run-51174183854/out-audit/audit/files/voice/). Emulador (sin auriculares): micrófono no abierto, 0 grabaciones activas; revocar el permiso con
la app abierta termina el proceso, como hace Android.

### 5.2 Candidato `ext/critico-272-oratorio-bt`

Construido sobre el trabajo de Codex encontrado en `ext/oratorio-bt-latencia` (commit `ac365b8`, cola adaptativa para
Bluetooth). Su segundo commit, `54b8691` (voces Supertonic 3), no se incluye: es otra decisión (VOICES.md).

Qué añade sobre Codex:

1. **Bloques a la medida del dispositivo.** Con cable, la frecuencia nativa (44,1 o 48 kHz) y bloques de unos 5 ms en
   ráfagas enteras del HAL (240 muestras en el emulador) en lugar de 10 ms fijos. Con Bluetooth, 16 kHz y 80 muestras;
   32 kHz solo si es LE Audio y ambos sentidos declaran esa frecuencia.
2. **Cola adaptativa en las dos rutas** (la de Codex era solo para Bluetooth): empieza en dos bloques, crece un bloque
   por cada subdesbordamiento hasta el máximo del dispositivo, nunca encoge ni descarta muestras.
3. **Paradas inmediatas** en un hilo propio (`oratory-voice-route`): cambio de ruta de la pista o del micrófono, cambio
   de modo de audio (API 31+) y una comprobación del modo cada 250 ms en todas las versiones, captura silenciada por el
   sistema (API 29+), retirada del dispositivo y `BECOMING_NOISY`. Cierra VOZA-01 y VOZA-02.
4. **`VOICE_PERFORMANCE`** en API 29+ con cable (vuelve a `VOICE_RECOGNITION` si el dispositivo la rechaza) y
   `setPrivacySensitive(true)` en API 30+ (VOZA-05).
5. **Espera de la ruta Bluetooth de 10 s** en lugar de 3 s (VOZA-06).
6. **Ganancia lineal con limitador de picos** (ataque instantáneo, liberación de 150 ms, mismo techo de −6 dBFS) en lugar
   de la curva instantánea: a −30 dBFS con 8× la distorsión baja del 6,76 % al **0,005 %** y la ganancia real es la
   indicada ([comparación](https://github.com/jaldps/Catholic-Hermes/blob/ext/critico-272-oratorio-bt/docs/review/catholic1-2.7.2/evidence/ci/run-51175311068/out-audit/audit/files/voice/limiter_vs_2_7_2.csv), en la rama del candidato) (VOZA-07).

Resultados del candidato (cada ejecución deja su evidencia en la rama del candidato, misma ruta `evidence/ci/run-<id>/`):

| Ejecución | Commit | Pruebas | FAIL | Qué cambió |
|---|---|---|---|---|
| 51174041176 | `ec33a69e` | 32 | 4 | primera versión: Bluetooth «unavailable» (2), `BECOMING_NOISY` (2 escrituras), foco |
| 51175311068 | `0952a541` | 34 | 3 | limitador; la llamada mientras se escucha ya pasa («busy», micrófono liberado); quedan Bluetooth (2) y foco |
| 51176597869 | `8333d275` | 34 | 2 | lectura defensiva de frecuencias LE: **Bluetooth SCO pasa** (modo 3 durante y 0 después, 16 kHz, 80 muestras, cola 160 → 512) y la caída al auricular pasa (0 escrituras con voz); fallan `BECOMING_NOISY` (2 escrituras de 5 ms, contadas como bloques) y foco |
| 51183737765 | `e5daae7b` | 34 | 1 | la prueba de `BECOMING_NOISY` mide ahora milisegundos en vez de bloques (el candidato escribe bloques de 5 ms y 2.7.2 de 10 ms; el margen sigue siendo 10 ms): pasa con 10,0 ms. Solo falla el foco de audio |
| 51189416247 | `c4e52de9` | 34 | 0 | decisión del propietario: sin foco de audio; la prueba comprueba ahora que la música y los efectos siguen sonando |

Emulador con el candidato (51176597869): las 2 pruebas instrumentadas pasan, `VOICE_PERFORMANCE` disponible (valor 10),
revocar el permiso termina el proceso, sin micrófono abierto sin auriculares.

**Lo que sigue sin demostrar:** que la latencia real baje. La simulación demuestra el orden de las operaciones, las
paradas y la ausencia de fugas al altavoz; no mide milisegundos de extremo a extremo. Eso es la prueba 1–4 de
HARDWARE-PENDING.md, con `adb shell dumpsys media.audio_flinger` para confirmar si la pista obtuvo la ruta rápida.
