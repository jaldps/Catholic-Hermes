# Informe de arreglo-lectores · Arreglos de la crítica de fase 2 (lectores, inicio, interfaz)

## Identidad

- **Responsable, rama y fecha.** Agente arreglo-lectores, rama `ext/perf-arreglo-lectores`, 19 de diciembre de 2026.
- **SHA de referencia.** `39b373fe` (`ext/perf-integracion`: F1A–F1D, F2A, F2C, F2D, F3 y preparación de F4b).
- **SHA del código ensayado.** `7b6eb36c31f9d95a2412db380ba59204784d4d78` (Perf check `50413749847`, verde en el
  segundo intento; ver «Pruebas»). El commit de este informe solo añade este archivo.
- **Alcance.** Los cinco hallazgos de la crítica independiente de fase 2 que tocan lectores (F1D), inicio (F2A),
  interfaz (F2C) y la herramienta de F4a. No se tocan los archivos de F2B (`CrossReferenceViews.kt`,
  `SearchScreen.kt`, `GlobalSearch.kt`, `CrossReferenceTuning.kt` ni sus pruebas), que arregla otro agente en paralelo.
- **Hipótesis y señal.** Cada hallazgo es un defecto concreto. Lo confirma una prueba que, con el interruptor
  apagado, reproduce la conducta señalada. Lo corrige la misma prueba con el interruptor encendido. En el punto 3
  la hipótesis era «hay una carrera» y la prueba la descarta.
- **Condiciones.** Sin SDK ni teléfono en esta máquina. Compilación y pruebas Robolectric en GitHub Actions
  (`Perf check`), APK de depuración con clave desechable.

### Archivos

| Archivo | Cambio |
|---|---|
| `ui/components/NarrationReaders.kt` | Interruptores `quietPreparingState` y `generatedAudioOutcome`; ayuda `preparingVoiceState` (semántica común de los tres controles) |
| `ui/design/AppComponents.kt` | **Compartido, mínimo**: `AppReadingBar` usa `preparingVoiceState` (sin región viva) |
| `ui/screens/RosaryScreen.kt` | `CatholicRosaryTransport` usa `preparingVoiceState`; pasa de `private` a `internal` para probarlo |
| `ui/screens/BibleScreen.kt` | El botón Escuchar apaisado de la Misa pasa a `MissalLandscapeListenButton` (`internal`, mismo dibujo, etiqueta y etiqueta de prueba) y usa `preparingVoiceState` |
| `ui/components/OfflineVoiceSettings.kt` | `GeneratedAudioSettings`: línea de fallo y caducidad de la línea de resultado; parámetro `clearAudio` (por omisión `cache.clear()`) para la prueba |
| `data/reminders/ReminderScheduler.kt` | Solo visibilidad: `reconciliation` pasa a `internal` para retener una pasada en la prueba |
| `ui/design/LumenFoundation.kt`, `ui/design/UiPerf.kt` | `HeroCache`: cerrojo por imagen con contador de usuarios, `prefetch`, elevación de prioridad; interruptor `UiPerf.quietDecodeYields` |
| `tools/perf/captura.sh`, `tools/perf/README.md` | `PKG` obligatorio; guardas de `comun.sh` en las órdenes que terminan procesos |
| Pruebas nuevas | `PreparingVoiceQuietTest` (2), `GeneratedAudioOutcomeTest` (5), `AssetDecodePriorityTest` (4); una prueba nueva en `ReminderRescheduleCoalescingTest` |
| `docs/projects/rendimiento/ci/pruebas.txt` | **Compartido**: bloque «Arreglos de la crítica de fase 2 (lectores, inicio, interfaz)» con las 3 clases nuevas; las existentes afectadas ya estaban listadas y se nombran en un comentario |

## Qué cambió, por hallazgo

| # | Hallazgo | Cambio | Interruptor (en memoria, encendido por omisión) | Prueba |
|---|---|---|---|---|
| 1 | IMPORTANTE (F1D). Rosario, barra de lectura y botón Escuchar de la Misa ponían `stateDescription` y además `liveRegion = Polite` cada vez que una espera llegaba a 250 ms. Con el motor frío, TalkBack anunciaba «Pausar, Preparando voz…» en casi cada paso, encima de la voz de la oración | Se quita la región viva. Se conserva la descripción de estado, que TalkBack lee al enfocar el control. No se anuncia nada por sí solo, ni una vez por sesión: la opción más silenciosa de las dos que admitía la crítica. El anillo visible, el texto en la tecla del Rosario y el umbral de 250 ms no cambian | `NarrationReaderSwitches.quietPreparingState`. Apagado, vuelve la región viva educada de F1D | `PreparingVoiceQuietTest`: con los tres controles en preparación, cada uno tiene «Preparando voz…» como estado y ninguna región viva. Al terminar vuelve el estado anterior («Rezando en voz alta» en el Rosario, ninguno en Biblia y Misa). Con el interruptor apagado, los tres tienen `LiveRegionMode.Polite` |
| 2 | MENOR (F1D). Si `cache.clear()` fallaba, `runCatching{}.getOrNull()` no mostraba nada. La línea «borrado» seguía visible aunque luego se generara audio | Línea breve de fallo: «No se pudo borrar el audio generado. Inténtalo de nuevo.» / «Could not delete the generated audio. Try again.» / «Não foi possível apagar o áudio gerado. Tente novamente.» (mismo patrón que «No se pudo eliminar la descarga.»). Tras borrar o fallar se lee el tamaño. La línea de resultado desaparece cuando un tamaño leído después es distinto, pero no con su propia relectura. `CancellationException` se propaga | `NarrationReaderSwitches.generatedAudioOutcome`. Apagado, un fallo no muestra nada y la línea no caduca | `GeneratedAudioOutcomeTest`: fallo en ES (no dice «borrado» y el archivo sigue), PT y EN. La línea «borrado» sigue tras su relectura y desaparece al generarse audio nuevo. La línea de fallo también caduca. Con el interruptor apagado no hay línea de fallo |
| 3 | MENOR (F2A). Faltaba probar una petición que llega cuando una pasada ya leyó el idioma pero aún no ha terminado | Prueba nueva: se retiene la pasada dentro de `scheduleEnabled` (cerrojo `reconciliation`), después de que haya tomado «es». Se pide «pt» y se suelta. **Resultado: no hay defecto.** La petición «pt» no se agrupa en la pasada en curso. Se ejecuta una segunda pasada en «pt», con 0 agrupadas, y las alarmas quedan en «pt». Sin cambio de conducta | — | `ReminderRescheduleCoalescingTest.aRequestWhileAPassHoldsItsLanguageGetsASecondPassInThatLanguage` |
| 4 | MENOR (F2C). `PrepareNextAssetBitmap` tomaba el cerrojo de la imagen con prioridad de fondo, así que una petición de la misma imagen en primer plano esperaba tras un hilo rebajado. El mapa `HeroCache.decoding` crecía sin límite salvo en `evictAll` | (a) Una petición que encuentra el cerrojo ocupado por una preparación devuelve a ese hilo su prioridad propia (`Process.setThreadPriority(tid, …)`) antes de esperar. Orden sin carrera: la preparación rebaja su prioridad, publica su hilo y comprueba si ya hay otra petición. Si la hay, recupera su prioridad ella misma. (b) La preparación no espera el cerrojo: si la imagen ya se está decodificando, no hace nada, porque esa decodificación llenará la caché. (c) Cada cerrojo lleva un contador de usuarios y se elimina del mapa cuando nadie lo tiene ni lo espera. `shareDecodes`, `prefetchNextArt` y `prefetchQuietMillis` conservan su significado | `UiPerf.quietDecodeYields`. Apagado, la preparación rebaja la prioridad y espera el cerrojo como antes, y los cerrojos duran lo que el proceso | `AssetDecodePriorityTest`: antes, prioridad del hilo preparador mientras la petición espera = 10 (fondo). Después = 0 (normal), con 1 sola decodificación y el hilo devuelto a 0 al terminar. La preparación omite una imagen en curso (0 decodificaciones suyas). Cerrojos vivos: 0 tras cuatro decodificaciones, 1 durante una, 0 después, y con el interruptor apagado se quedan (2) |
| 5 | Seguridad (herramienta F4a). `captura.sh` usaba por omisión el paquete personal y `piper-frio` termina un proceso | `PKG` obligatorio, sin valor por omisión, y con formato de identificador comprobado antes de usar adb. `arranque` (`am kill`) y `piper-frio` (`run-as … kill`) rechazan siempre `com.aistudio.sanctafides.qvmrpx.hermespreview` y sus variantes `.*`. Con los identificadores dudosos piden `C1_CONFIRMO_LAB=<paquete>`, como `comun.sh`. `dispositivo`, `traza` y `memoria` solo leen. README actualizado | — | `bash -n` correcto. Probado a mano sin teléfono: sin `PKG`, con `PKG` inválido, con el personal (y `….x`) en `piper-frio`/`arranque`, con un dudoso sin confirmar, y con uno de laboratorio, que llega a «Falta adb». Todos salen con código 1 antes de llamar a adb |

Ninguno de estos cambios toca el texto de las oraciones, las voces, la velocidad, las pausas, el orden V/R, el progreso, los hápticos ni la campanilla. `NarrationTrace` queda intacto.

## Evidencia

### Verificado por CI

| Ejecución | SHA | Resultado |
|---|---|---|
| **50413749847** (intento 2) | **`7b6eb36`** | **Verde.** Compilan la app y las pruebas. 62 clases de `ci/pruebas.txt`, 388 pruebas, 0 fallos, 0 errores, 0 omitidas. APK de depuración ensamblado |
| 50413749847 (intento 1) | `7b6eb36` | Fallo de entorno antes de compilar: Gradle no resolvió el complemento `org.gradle.toolchains.foojay-resolver-convention:1.0.0` desde los repositorios de complementos (`settings.gradle.kts`, línea 15). Se relanzó una vez con `rerun-failed-jobs`, sin cambiar nada |

Detalle de las clases de este encargo: `PreparingVoiceQuietTest` 2/2, `GeneratedAudioOutcomeTest` 5/5,
`AssetDecodePriorityTest` 4/4 y `ReminderRescheduleCoalescingTest` 5/5 (4 previas y la nueva). Siguen en verde,
entre otras, `NarrationReadersUiTest` 5, `NarrationReadersTest` 14, `RosaryInteractionTest` 12,
`LandscapeRotationTest` 18, `BibleReadingJourneyTest` 2, `MassVaticanSourceTest` 7, `VoiceSettingsUiTest` 3,
`AssetDecodeSharingTest` 3, `RosaryArtPrefetchTest` 4, `AssetImageFirstFrameTest` 2, `UiJourneyMeasureTest` 1,
`NarrationBaselineTest` 3 y `RosaryFormulaBaselineTest` 1. Las de F2B de la lista también pasan.

Robolectric guarda las prioridades de hilo sin aplicarlas, así que las cifras del punto 4 son órdenes y cuentas,
no tiempos. Ninguna cifra de este informe es una latencia de teléfono.

| Caso y condición | N | Antes | Después | Unidad | Errores | Evidencia |
|---|---:|---|---|---|---|---|
| Región viva en los 3 controles durante la preparación | 1 | Polite ×3 | ninguna ×3; estado presente ×3 | — | 0 | `PreparingVoiceQuietTest` |
| Borrado de audio que falla | 1 | sin línea | línea de fallo ES/EN/PT | — | 0 | `GeneratedAudioOutcomeTest` |
| Petición «pt» con la pasada «es» retenida | 1 | — | 2 pasadas, la segunda en «pt»; 0 agrupadas | pasadas | 0 | `ReminderRescheduleCoalescingTest` |
| Prioridad del hilo preparador mientras espera una petición | 1 | 10 (fondo) | 0 (normal) | nivel de prioridad | 0 | `AssetDecodePriorityTest` |
| Cerrojos por imagen tras decodificar | 1 | uno por imagen y ancho, para siempre (2 tras 2, interruptor apagado) | 0 tras 4 | entradas | 0 | ídem |
| Recorrido de UI o memoria en teléfono | — | pendiente | pendiente | — | — | sin teléfono |

### Por lectura de código

- Los otros dos usos del indicador (`rememberVoicePreparing` y `appPreparingRing`) no cambian. El anillo y el texto
  de la tecla del Rosario siguen apareciendo igual.
- `MissalLandscapeListenButton` reproduce el bloque anterior línea a línea: 48 dp, `lumenPress` 0.9, etiqueta,
  etiqueta de prueba `missal_listen_button`, anillo con desfase de 4 dp, círculo de 40 dp e icono de 22 dp.
- En la preparación del Rosario, la decodificación ya empezada sigue terminando y solo llena la caché acotada. La
  cancelación al salir o al cambiar de misterio no cambia.
- Carrera residual aceptada en el punto 4. Si una petición eleva un hilo justo cuando la preparación acaba de
  devolverlo y ese hilo de E/S empieza otra preparación, esa segunda preparación corre con prioridad normal. Solo
  se pierde una rebaja, sin espera ni bloqueo.

## Escucha y comportamiento

| Idioma, caso y salida | Voz V/R y velocidad | Claridad A/B | Ritmo A/B | Defecto | Veredicto |
|---|---|---|---|---|---|
| ES | sin cambio de audio | pendiente | pendiente | pendiente | pendiente (sin teléfono) |
| EN | sin cambio de audio | pendiente | pendiente | pendiente | pendiente (sin teléfono) |
| PT | sin cambio de audio | pendiente | pendiente | pendiente | pendiente (sin teléfono) |

### Pendiente de teléfono (procedimiento)

Paquete de laboratorio con datos ficticios, APK de la ejecución `50413749847`.

1. **TalkBack y motor frío.** Con TalkBack activo, `PKG=<laboratorio> tools/perf/captura.sh piper-frio` y rezar
   una decena con voz. Esperado: TalkBack no dice «Preparando voz…» por sí solo en ningún paso. Al enfocar
   Escuchar/Pausar durante una espera dice «Pausar, Preparando voz…». Repetir en Biblia y en Misa, en vertical y
   en horizontal. Comparar con el interruptor apagado para confirmar que antes sí se anunciaba.
2. **Borrar audio con fallo.** No se puede forzar sin depurador. Con el depurador, lanzar una excepción en
   `NarrationAudioCache.clear` y comprobar la línea en ES/EN/PT, con texto grande y modo oscuro.
3. **Imagen siguiente del Rosario.** Traza Perfetto (`sched`) de dos decenas: el hilo de la preparación nunca
   aparece con prioridad de fondo mientras otro hilo espera la misma imagen.

## Riesgos abiertos

- Sin el anuncio automático, una persona con TalkBack que no enfoque el control no sabrá que se está preparando
  la voz. Es la decisión pedida para no interrumpir la oración. El estado sigue disponible al enfocar.
- `CatholicRosaryTransport` pasa a ser `internal` y el botón apaisado de la Misa es ahora una función propia.
  Tienen la misma conducta y no hay más consumidores.

## Cómo desactivar o revertir

`NarrationReaderSwitches.quietPreparingState = false`, `NarrationReaderSwitches.generatedAudioOutcome = false` y
`UiPerf.quietDecodeYields = false` devuelven, cada uno, la conducta integrada en `39b373fe`. No hay datos que migrar.
Para revertir el código, cada hallazgo está en su commit: `7b51383` (1), `9925c77` (2), `28fbb78` (3, solo prueba
y visibilidad), `77a4f94` (4), `f17f555` (5) y `7b6eb36` (lista de CI).

## Recomendación

Integrar con los tres interruptores encendidos. Pendiente: comprobar con TalkBack en teléfono (punto 1 del
procedimiento) y hacer la crítica de interfaz del botón apaisado de la Misa, que no tiene cambios visibles.
