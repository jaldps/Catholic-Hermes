# Informe de F1A-arreglo · Conexión compartida con `:piper`

## Identidad

- **Responsable, rama y fecha.** Agente F1A-arreglo, rama `ext/perf-voces-arreglo`, 18 de diciembre de 2026.
- **SHA de referencia.** `432f1e2742135668e4755767d41549e7b920c150` (`ext/perf-integracion`: F4a, F1A, F1B y F2D).
- **SHA del código ensayado.** `d98c889a637a80e1e4b0dd5b3809bffb0ead3810`. El commit de este informe solo añade este archivo.
- **Alcance.** Solo `PiperLink` en `data/audio/PiperNarrator.kt` y sus pruebas (`PiperConnectionTest.kt`,
  `PiperTestSupport.kt`). No se tocaron `LiturgicalTtsManager.kt`, la caché, `PiperTtsService.kt` ni
  `docs/projects/rendimiento/ci/pruebas.txt` (sigue con las 20 clases ya listadas; `PiperConnectionTest`
  ya estaba).
- **Condiciones.** Robolectric en `Perf check` con `:piper` simulado (`FakePiper`). Los tiempos son
  virtuales: ninguna cifra es una latencia de teléfono.

## Hallazgos, corrección y prueba

| # | Hallazgo (confirmado leyendo el código base) | Corrección | Prueba nueva |
|---|---|---|---|
| 1 · bloqueante | `withTimeoutOrNull(REQUEST_TIMEOUT_MS)` solo envolvía `answer.await()`; `connect()` esperaba sin plazo. Si `bindService` devolvía `true` y `onServiceConnected` nunca llegaba, `playPiper` quedaba suspendido para siempre (ni Piper ni Android). | Un único `withTimeoutOrNull(REQUEST_TIMEOUT_MS)` envuelve conectar, enviar y esperar: lo gastado al conectar se descuenta de la respuesta, como el plazo único de 2.6.15. Al vencer: `CANCEL` si ya se envió, `release()` (desenlaza y cierra la espera de conexión) y el mismo `IllegalStateException("Piper service unavailable")` de siempre, que `playPiper` convierte en alternativa Android. | `aConnectionThatNeverComesFailsAtTheDeadlineAndIsUndone` (sigue pendiente a 29,99 s, falla a los 30 s virtuales con `IllegalStateException`, un `unbind`, la siguiente reenlaza); `theTimeSpentConnectingIsTakenFromTheTimeToAnswer` (20 s + 15 s falla a los 30 s con `CANCEL`; 20 s + 9 s cabe); `aConnectionThatNeverComesLeavesThePrayerToTheAndroidVoice` (gestor real: el diálogo termina leído por Android, cuenta `c1.n.android.fallback`). |
| 2 · importante | «Sin trabajo» era `pending.isEmpty()`; una petición que esperaba la conexión aún no estaba en `pending`. `releaseWhenIdle` (fin de sesión al detener y volver a pulsar, otra instancia del gestor), `onTrimMemory`/`onLowMemory` o el temporizador de inactividad hacían `connecting?.complete(null)` y la petición fallaba: el resto de la oración pasaba a Android. | Contador `inFlight` (++ al entrar en `request`, -- en el `finally` exterior). `releaseIfIdle()` exige `inFlight == 0 && pending.isEmpty()` y lo usan el `Runnable` de inactividad, el post de `releaseWhenIdle` y, a través de este, los callbacks de memoria. Las liberaciones por error (muerte, rechazo, plazo, envío fallido) siguen siendo inmediatas. | `lettingGoWhileARequestIsConnectingWaitsForIt` (fin de sesión, `TRIM_MEMORY_RUNNING_CRITICAL` y `onLowMemory` durante la conexión: 0 `unbind`, la petición sale bien; luego, inactivo, `sessionEnded` desenlaza); `stoppingAndListeningAgainAtOnceKeepsTheOfflineVoice` (gestor real: `stop()` y `speakSingle` seguidos con conexión de 200 ms → lo dice Piper, 0 alternativas Android). |
| 3 · menor | Si `:piper` moría entre peticiones sin que llegara aún `onServiceDisconnected`, `send` lanzaba `DeadObjectException` y ese fragmento pasaba a Android. | El fallo de envío (nada llegó al servicio) libera y reintenta **una** vez con un enlace nuevo dentro del mismo plazo total. Un segundo fallo propaga la `RemoteException` (alternativa Android, como antes). | `aProcessThatDiedUnnoticedIsBoundAgainOnceForTheSameRequest` (muerte silenciosa → la misma petición sale bien con un enlace nuevo; proceso que sigue muriendo → solo un reintento, `RemoteException`, y la siguiente funciona). `FakePiper` gana `gateway`/`dieQuietly`/`everyBinderDead` (binder por enlace que lanza `DeadObjectException`) y `neverConnect`. |
| 4 · menor | El tramo `NarrationTrace` CONNECT (`opening`) no se cerraba si la liberación llegaba antes de conectar. | El tramo abierto se guarda en el campo `opening` y `release()` lo cierra (`Open.end()` es idempotente). | En la prueba del hallazgo 1, la línea de tiempo tiene `B` y `E` de `c1.piper.connect`. |

Se mantiene: todo el estado en el hilo principal, ids monotónicos distintos de 0, `CANCEL` al servicio
(también al vencer el plazo con la petición enviada), cierre del descriptor por petición, un único
`unbindService` por enlace, el mutex de peticiones y `remove`, y el interruptor
`PiperNarrator.sharedConnection` (con `false` se usa `synthesizeAlone`, intacto: conducta 2.6.15).
`CONNECTION_IDLE_MS` y `REQUEST_TIMEOUT_MS` no cambian. Consecuencia del hallazgo 2: si la sesión
termina con una petición en curso, la conexión se suelta por inactividad (30 s) tras ella, como ya
ocurría cuando la petición estaba en `pending`.

## Evidencia

### Verificado por CI

| Ejecución | SHA | Resultado |
|---|---|---|
| **50220281397** | **`d98c889`** | **Verde**: compila app y pruebas; 20 clases, 133 pruebas, 0 fallos, 0 errores, 0 omitidas; APK debug ensamblado |

`PiperConnectionTest` 17 (11 anteriores sin cambios + 6 nuevas). `NarrationBaselineTest` 3 y
`RosaryFormulaBaselineTest` 1 en verde con sus cotas sin tocar (una conexión por decena, 0/0/0/0 por paso).
Resto: VoiceInventoryTest 9, VoiceEngineLifecycleTest 5, NarrationEntryPointsTest 6, VoiceSelectorTest 8,
PiperVoiceSelectionTest 5, PiperRecoveryTest 2, NarrationPlaybackTest 10, RosaryNarrationTest 19,
RosaryNarrationHolderTest 2, NarrationAvailabilityTest 3, VoiceSettingsUiTest 3, NovenaNarrationTest 7 y
las cinco de F1B.

### Comprobado por lectura de código

- Con el código base, la prueba del hallazgo 1 no termina («request must end»), la del 2 falla (la
  liberación completa `connecting` con `null`) y la del 3 falla en el primer envío. No se ejecutó una
  pasada de control con el código antiguo.
- `playPiper` captura `Exception` y vuelve a lanzar solo `CancellationException`: el error del plazo
  (`IllegalStateException`) y la `RemoteException` del segundo envío llevan a la voz Android.

### Pendiente con teléfono

- Proceso `:piper` que cae al arrancar o reinicio aplazado: comprobar que tras 30 s la oración sigue
  con la voz Android y que la siguiente decena reenlaza (`c1.piper.connect` con `B`/`E`, `c1.n.android.fallback`).
- Detener y volver a pulsar Escuchar enseguida, y abrir una lectura de Doctrina mientras suena el
  Rosario: sin `c1.n.android.fallback` nuevos.
- Matar `:piper` (`adb shell am kill` o `kill` del pid) entre dos peticiones: la siguiente debe sonar
  con Piper (un `c1.piper.connect` más) sin alternativa Android.
  Procedimiento de trazas en `tools/perf/README.md`.

## Riesgos abiertos

- El reintento del hallazgo 3 solo cubre el fallo de envío; una muerte durante la generación sigue
  fallando ese fragmento (no se puede saber si el servicio ya escribió en el WAV).
- Una conexión que vence a los 30 s deja ese fragmento 30 s en silencio antes de la voz Android (igual
  que 2.6.15).

## Cómo desactivar o revertir

`PiperNarrator.sharedConnection = false` vuelve a la conexión por petición de 2.6.15, o `git revert d98c889`
(vuelve al `PiperLink` de F1A). Nada escribe datos ni cambia formatos.
