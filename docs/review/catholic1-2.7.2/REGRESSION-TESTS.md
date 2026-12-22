# Pruebas ejecutadas

Todas se ejecutaron en GitHub Actions con el flujo propio de esta rama (`.github/workflows/critico-check.yml`), porque en el
entorno de trabajo no se podía descargar el SDK de Android (`dl.google.com` bloqueado). Runner `ubuntu-latest`, Java 21,
Android SDK 36.1, Robolectric 4.16.1, emulador Android 14 x86_64 con KVM. Sin suite completa (AGENTS.md): solo listas dirigidas.
Cada ejecución deja sus XML, registros y archivos en `evidence/ci/run-<id>/` y un `RUN.md` con el enlace a GitHub.

Clasificación: PASS comprobada · FAIL fallo reproducido · BLOCKED impedimento técnico. Las pruebas de reproducción se
escribieron para demostrar un hallazgo estático: que **fallen** en 2.7.2 confirma el hallazgo.

## Sobre 2.7.2 (código de `bb112e6e`)

| Lote | Qué es | Ejecutadas | PASS | FAIL | BLOCKED | Ejecución |
|---|---|---|---|---|---|---|
| Regresión dirigida | Unión de las 100 entradas de `docs/projects/vida-catolica/ci/pruebas/*.txt` (87 clases) | 535 | 534 | 1 | 0 | [run-51165967724](evidence/ci/run-51165967724/RUN.md) |
| Capturas | 15 tandas de la matriz visual (ver VISUAL-AUDIT.md) | 135 | 134 | 0 | 1 | ídem |
| Amplificador · simulación | `OratoryVoiceSimulationTest` (14 escenarios) | 14 | 12 | 2 | 0 | [run-51174183854](evidence/ci/run-51174183854/RUN.md) |
| Amplificador · procesado | `OratoryVoiceDspAuditTest` (curva, THD, coste) | 3 | 3 | 0 | 0 | ídem |
| Mi oratorio · reglas | `OratoryMediaTest` | 6 | 6 | 0 | 0 | ídem |
| Reproducción de hallazgos | `MassHeadingSlotTest` (3), `VaticanInicioHeadingTest` (2), `SaintsHonorificSearchTest` (1), `TheologyEditorialConsistencyTest` (2), `VoiceLicencePolicyTest` (1) | 9 | 0 | 9 | 0 | ídem |
| Emulador · instrumentadas | `OratoryVoiceDeviceProbeTest` (parámetros de audio; sin auriculares no se abre el micrófono) | 2 | 2 | 0 | 0 | [run-51171494410](evidence/ci/run-51171494410/RUN.md) |
| Emulador · permiso | revocar RECORD_AUDIO con la app abierta termina el proceso | 1 | 1 | 0 | 0 | ídem |
| Contraste | `DesignContrastTest` (1), `CompactBandContrastTest` (6), pruebas existentes del proyecto | 7 | 7 | 0 | 0 | [run-51183077026](evidence/ci/run-51183077026/RUN.md) |
| **Total** | | **712** | **699** | **12** | **1** | |

Repetición: el lote de auditoría completo (37 pruebas) se volvió a ejecutar en run-51183077026 junto con las de contraste,
con los mismos resultados; en particular, el mismo caso de `SuggestionGospelJumpTest` falló en las dos ejecuciones:
el fallo es reproducible, no intermitente. Las repeticiones no se suman al total.

Además, sin contar como pruebas: 16 arranques medidos en dos ejecuciones de emulador, 18 pantallas navegadas y volcadas con
uiautomator por ejecución, y muestras de voz con sus huellas SHA-256 (VOICES.md).

### Fallos

| Prueba | Resultado | Hallazgo |
|---|---|---|
| `SuggestionGospelJumpTest.aRequestOpensTheGospelOnceAndANewRequestOpensItAgain` | la primera lectura no está visible arriba al abrir Misa (línea 166) | VIS-01 (regresión de 2.7.2) |
| `OratoryVoiceSimulationTest.aCallThatStartsWhileListeningStopsTheMonitor` | el micrófono sigue abierto 1,5 s después de pasar a `MODE_IN_CALL` | VOZA-01 |
| `OratoryVoiceSimulationTest.monitorRequestsAudioFocus` | no se pide foco de audio | VOZA-03 (decisión a mantener) |
| `MassHeadingSlotTest` (3 casos) | «segunda carta», «Second Book», «Cântico dos Cânticos» mal clasificados | MISA-01, MISA-03 |
| `VaticanInicioHeadingTest` (2 casos) | «Início da …» y «Comienzo de la …» no se reconocen: 1 sección en vez de 2 | MISA-02 |
| `SaintsHonorificSearchTest` | en PT, «Santo Tomás de Aquino» devuelve a san Alberto Magno | CAL-03 |
| `TheologyEditorialConsistencyTest` (2 casos) | «CIC» en las lecciones heredadas en ES; marca «Catholic Hermes» en la pregunta 66 | TEO-03, TEO-11 |
| `VoiceLicencePolicyTest` | `pt_BR-miro-high`, `es_MX-laura-high`, `pt_BR-dii` con licencia NC o ND | VOZ-01 |

BLOCKED: `FullAppScreenshotTest.sanctuaryLight` en PT a 380 dp, por un error del arnés de Robolectric
(`performMeasureAndLayout called during measure layout`) en una identidad retirada; el resto de capturas de esa tanda sí se generó.

## Resultados de la simulación del amplificador en 2.7.2

| Escenario | Resultado | Dato observado |
|---|---|---|
| Cable: silencio antes de la voz, todo a los auriculares, liberación | PASS | 1 bloque de silencio antes de la voz; 0 bloques audibles tras parar; receptores 11 → 11 |
| Sin auriculares | PASS | estado «headset», micrófono no iniciado, 0 escrituras |
| Auriculares sin micrófono | PASS | ídem |
| Solo A2DP | PASS | no usa el micrófono del teléfono; modo normal |
| Ruta al altavoz durante el uso | PASS | 0 bloques con voz escritos hacia el altavoz |
| Retirada del dispositivo | PASS | 0 bloques audibles tras la retirada |
| `BECOMING_NOISY` | PASS | 0 bloques audibles tras el aviso |
| 20 ciclos de activar y parar | PASS | 20 activos, 20 iniciados, 20 liberados |
| Arrancar durante una llamada | PASS | «busy», micrófono no iniciado |
| Llamada mientras se escucha | **FAIL** | micrófono sin liberar a los 1,5 s |
| Foco de audio | **FAIL** | ninguna petición |
| Bluetooth SCO: ruta de comunicación y restauración | PASS | modo 3 durante, 0 después; 16 kHz; bloques de 160 |
| Bluetooth que cae al auricular del teléfono | PASS | 0 bloques con voz en el auricular |
| Tiempo de parada | PASS | mediana 5,3 ms hasta liberar el micrófono (en simulación) |

## Sobre el candidato `ext/critico-272-oratorio-bt`

Ver la sección del candidato en [AUDIO-LATENCY.md](AUDIO-LATENCY.md) y sus ejecuciones en esa rama.
