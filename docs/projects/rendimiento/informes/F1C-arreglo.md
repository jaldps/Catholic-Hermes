# Informe de F1C-arreglo · Pista fallida, descarte previo, callback del reproductor e inventario al volver

## Identidad

- **Responsable, rama y fecha.** Agente F1C-arreglo, rama `ext/perf-cola-arreglo`, 18 de diciembre de 2026.
  Retoma un trabajo interrumpido (un commit de pruebas y cambios sin confirmar), revisado y completado.
- **SHA de referencia.** `074e526f` (integración con F1C, F1D y la crítica de F1C).
- **SHA del código ensayado.** `9cd0bce6d0efd13d8eb1035ff54d653b8857e47c` (Perf check `50314183205`, verde).
  El commit de este informe solo añade este archivo.
- **Hipótesis.** Si una pista anunciada (`upcoming`) que ya falló no se adopta, y una adoptada que falla da paso
  a un intento propio antes de Android, un fallo especulativo de la petición anterior no cambia la voz de la
  siguiente (Rosario, Biblia). Quedaría refutada si una prueba mostrara Android leyendo un paso cuya síntesis
  propia sí funciona.
- **Alcance.** Solo `LiturgicalTtsManager.kt`, `PiperNarrator.kt` y pruebas. Sin teléfono ni escucha.

### Archivos

| Archivo | Cambio |
|---|---|
| `data/audio/LiturgicalTtsManager.kt` | I1, M2 en `queueAhead` (`Ahead.failedAlready`, intento propio tras pista adoptada fallida, descarte antes de iniciar); M3 `recheckInventoryInBackground` en `refreshAvailability` |
| `data/audio/PiperNarrator.kt` | M1 `PiperAudioPlayer.play`: `onStart()` fuera del `try`, en `runCatching` con `AppLog.failure`; M6 `PiperLink.request` reintenta solo ante `DeadObjectException` |
| `test/.../NarrationQueueRecoveryTest.kt` (nuevo) | 9 pruebas |
| `docs/projects/rendimiento/ci/pruebas.txt` | **Compartido**: añade `NarrationQueueRecoveryTest`; no quita ninguna |

### Cambios

- **I1.** La pista anunciada se adopta solo si su clave coincide con el primer fragmento y no ha terminado ya sin
  audio. Si la adoptada devuelve `null` al esperarla (falló durante la campanilla), la petición pide su propio
  audio una vez (`start(key, 0)`) y solo si también falla lo lee Android, como en 2.6.15, donde cada petición
  intentaba la voz sin conexión. Un fallo de síntesis propia sigue pasando a Android sin reintento (2.6.15).
- **M2.** La pista que no coincide (o ya fallida) se descarta antes de lanzar la cola, es decir, antes del
  `start` del primer fragmento: el `CANCEL` al servicio precede a la nueva petición.
- **M1.** Un fallo del callback de inicio ya no corta el audio (antes provocaba que Android lo repitiera) ni escapa
  del callback de `MediaPlayer`; se registra sin texto.
- **M3.** Al volver a la app no se anula la instantánea del inventario: se relee en IO y se sustituye y publica
  solo si cambió (sin lecturas de disco en el hilo principal ni republicación de opciones si nada cambió).
  Las instalaciones/borrados propios siguen usando `invalidateInventory`.
- **M6.** El reintento de envío solo ocurre ante `DeadObjectException`; otro `RemoteException` (p. ej. petición
  demasiado grande) no se repite.
- Sin cambios en pausas 350/900/260, orden V/R, momentos del tracker ni en la ruta con interruptores apagados
  (`queueInTurn`, 2.6.15).

## Evidencia

| Caso y condición | N | Antes | Después | Evidencia |
|---|---:|---|---|---|
| Pista anunciada ya fallida, siguiente paso | 1 | Android lee el paso (crítica F1C) | Piper, V a 350 ms y R a 350+2000+900 ms, 0 caídas a Android | `anAnnouncedChunkThatAlreadyFailed…` |
| Pista adoptada que falla durante la campanilla (`:piper` muere) | 1 | Android | nuevo intento en conexión nueva, V a 450 ms (100 ms de síntesis simulada), 0 caídas | `anAdoptedChunkThatFails…` |
| Pista que no coincide | 1 | descartada tras pedir la nueva | `CANCEL` antes del `SYNTHESIZE` real | `aChunkMadeForAnotherStep…` |
| Primer fragmento falla con campanilla | 1 | — | Android V a 350 ms, R 900 ms tras su fin, sin repetir ni saltar, 2 caídas (una por mitad) | `aFirstChunkThatCannotBeMade…` |
| Caché encendida, `prepareAhead` apagado, R falla | 1 | — | Android lee solo R, orden 2.6.15, sin WAV residuales | `withTheCacheAndWithoutPreparingAhead…` |
| Parada en el hueco de 260 ms con pista en curso | 1 | — | pista cancelada, respuesta tardía no suena | `stoppingInTheReadersGap…` |
| Pausa de notificación en el hueco | 1 | — | nada que interrumpir; el pasaje siguiente usa su audio | `aPauseFromTheNotification…` |
| Callback de inicio que lanza | 2 | corta el audio | suena hasta el final | `aFailingStartCallback…` |
| Volver a la app sin cambios / con voz nueva / voz borrada | 3 | inventario anulado en cada ON_RESUME | 1 reconstrucción (la de idioma, como antes); se publica solo el cambio | `returningToTheApp…` |

Todos los tiempos son de reloj virtual con motor simulado (`FakePiper`), nunca latencia de teléfono.

### CI

- `50309747851` sobre `3bc0829` (código ya corregido): compila; 228 pruebas, 2 fallos, ambos de la propia prueba
  nueva: (1) el texto mostrado de una locución Android dura 0 ms virtuales en Robolectric y el muestreo cada 5 ms
  no lo ve (se comprueba ahora por los tramos `PART`); (2) el `CANCEL` llega al servicio simulado por el bucle
  principal, que la prueba no había avanzado. No cambian la conducta comprobada.
- `50312191540` sobre `12e8962`: 1 fallo de la prueba nueva: esperaba 1 en `ANDROID_FALLBACKS`, pero el contador
  cuenta cada mitad con voz sin conexión leída por Android (así lo define `NarrationTrace` y así cuenta la cola de
  2.6.15): son 2. Se corrigió la expectativa, no el código.
- `50314183205` sobre `9cd0bce`: **verde**. 31 clases de `pruebas.txt`, 228 pruebas, 0 fallos; entre ellas
  `NarrationQueueRecoveryTest` 9/9, `NarrationBaselineTest` 3/3, `RosaryFormulaBaselineTest`, `VoiceInventoryTest` 9/9,
  `NarrationPrepareAheadTest` 16/16, `NarrationReadersTest` 14/14. APK de depuración generado.

## Escucha y comportamiento

- Pendiente de teléfono y escucha: Rosario con anticipación y `:piper` matado a mano (`adb shell am kill` del
  proceso `:piper` durante la campanilla) para confirmar que el paso sigue con la misma voz.
- Privacidad: los registros nuevos (`AppLog.failure`) no llevan texto.
- **Desactivar o revertir.** `LiturgicalTtsManager.prepareAhead = false` vuelve a la cola sin anticipación;
  `inventorySnapshot = false` vuelve a la lectura de inventario directa. Revertir los commits de esta rama no
  toca datos.
- **Riesgos.** El intento propio tras una pista adoptada fallida puede añadir hasta un plazo de petición
  (`REQUEST_TIMEOUT_MS`) antes de caer a Android si el servicio sigue caído, igual que una petición de 2.6.15.
