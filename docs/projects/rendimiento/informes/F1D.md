# Informe de F1D · Lectores y experiencia

## Identidad

- **Responsable, rama y fecha.** Agente F1D, rama `ext/perf-lectores`, 18 de diciembre de 2026. Retoma un
  trabajo interrumpido de otro agente (cambios sin confirmar, revisados uno a uno; ver «Revisión del trabajo
  anterior»).
- **SHA de referencia.** `d29fbf5eb29830a3b3d823d1c5b84d09ed435f70` (`ext/perf-integracion`: base 2.6.15 + plan +
  CI + F4a + F1A con su arreglo + F1B + F1C + F2D + arreglo de pruebas de conexión).
- **SHA del código ensayado.** `4f623b7ab733e3c30740300973cc176796a4b472` (Perf check `50266359662`, verde).
  El commit de este informe solo añade este archivo.
- **Dependencias.** Contrato de F1C sin cambios: `speakSingle`/`speakDialogue(..., upcoming)`, `phase`,
  `NarrationAudioCache.usage()/clear()`. No se toca `LiturgicalTtsManager`, `PiperNarrator`, la caché ni la cola.
- **Hipótesis.** Si cada lector anuncia su siguiente petición previsible (solo mientras narra), el audio de esa
  petición se hace mientras suena la actual y la siguiente empieza sin esperar a la síntesis, sin cambiar texto,
  voz, orden, pausas ni el momento en que cambian paso, contador, resaltado, vibración o notificación. Quedaría
  refutada si una prueba mostrara un paso o pasaje dicho sin que lo pida el lector, una pista enviada en silencio,
  una pista con palabras distintas de las de la petición real, o el indicador visible durante la campanilla o la
  respiración o con menos de 250 ms de espera.
- **Alcance.** Lectores (Rosario y coronillas, Biblia y Misa), indicador «Preparando voz…», Ajustes → Voz de
  lectura. Sin teléfono ni escucha.

### Archivos

| Archivo | Cambio |
|---|---|
| `ui/components/NarrationReaders.kt` (nuevo) | Interruptores `NarrationReaderSwitches`, umbral de 250 ms (`preparingVisible`), `rememberVoicePreparing`, textos del indicador |
| `ui/design/AppPreparingRing.kt` (nuevo) | Anillo dibujado fuera del control; quieto con movimiento reducido |
| `ui/design/AppComponents.kt` | **Compartido, mínimo**: `AppReadingBar(listenPreparing)`, parámetro opcional (por defecto, igual que antes) |
| `ui/screens/RosaryNarration.kt` | `StepSpeech`, `stepSpeech`, `upcomingStepSpeech`, `speakStep` |
| `ui/screens/RosaryScreen.kt` | `narrate` usa `speakStep`; indicador en la tecla Escuchar/Pausar |
| `ui/screens/BibleScreen.kt` | `upcomingPassage` en la cola `SpeechQueue`; indicador en Biblia y Misa (barra y botón apaisado) |
| `ui/components/OfflineVoiceSettings.kt` | «Borrar audio generado» (`GeneratedAudioSettings`, `megabytes`); voces instaladas comprobadas una vez por estado |
| `test/.../NarrationReadersTest.kt`, `NarrationReadersUiTest.kt` (nuevos) | 14 + 5 pruebas |
| `docs/projects/rendimiento/ci/pruebas.txt` | **Compartido**: añade mis 2 clases y 6 existentes afectadas; no quita ninguna |

No se tocó `GuiCustomizerModal.kt`: la acción vive en su componente de voces (`OfflineVoiceSettings`).

### Revisión del trabajo anterior

Se conservó lo que era correcto y seguía la ficha y se corrigió el resto:

- **Conservado.** Extracción de lo que dice cada paso (`stepSpeech`, idéntica a `narrate` de 2.6.15), pista de
  pasaje en `SpeechQueue`, umbral con `transformLatest` (cualquier cambio de fase reinicia la espera), anillo fuera
  del layout, descripción de estado con región viva educada, mismos textos ES/EN/PT pedidos.
- **Corregido.** `BibleScreen.kt` no compilaba (faltaban los imports de `appPreparingRing` y `liveRegion`). La
  pista del Rosario se calcula ahora a partir del paso recibido y del siguiente de la guía (`speakStep(step, next…)`)
  en vez de un índice aparte. Faltaban Ajustes, la nota de F1A, las pruebas, `pruebas.txt` y el informe; el
  interruptor `installedOncePerState` estaba declarado pero sin uso.

### Decisiones deliberadas

- **Rosario: el siguiente paso previsible es el de «Siguiente».** El Rosario no avanza solo (2.6.15): cada paso
  se dice cuando la persona llega a él. La pista del paso `i+1` acompaña la petición del paso `i` solo en modo
  «rezar en voz alta» (`narrate` solo se llama desde la máquina de estados en `Speaking`, y `speakStep` lo vuelve
  a comprobar). Si la persona va atrás, salta, cambia misterio, idioma, voz o devoción, la petición no coincide y
  F1C descarta lo preparado. Si espera más de 4 s, el fin de sesión de F1C también lo descarta; las mitades de
  las fórmulas públicas quedan, aun así, en la caché F1B.
- **Biblia y Misa: el siguiente pasaje de la propia cola.** La cola lee su lista en orden; la pista es
  exactamente su siguiente elemento, con la misma voz (`isFemaleVoice = false`). Cambiar de capítulo
  (`onNavigate`, `onFollow`, `onBack`) o de día y fuente en Misa (`speech.segments != speechSegments`) ya
  detenían la cola: `stop()` descarta lo preparado. **No se cambió** que, en 2.6.15, cambiar de edición o de
  idioma con un capítulo sonando deja que la cola termine su lista anterior: la pista sigue siendo el texto que
  la cola va a leer, así que nunca se prepara audio de otro texto. Cambiarlo sería alterar el comportamiento
  manual; queda señalado como riesgo.
- **Otros consumidores sin pista.** Novenas, doctrina, santos, Oración nocturna, estudio, hábitos, canto y
  muestras de voz hacen peticiones sueltas a demanda: su siguiente texto no es determinista y siguen llamando sin
  `upcoming` (valor por defecto `null`, comportamiento de F1C). Verificado por lectura (`grep speakSingle|speakDialogue`).
- **Indicador.** Solo con fase `PREPARING` continua ≥ 250 ms; `ACCEPTED` (campanilla, respiración, instante entre
  fragmentos), `IDLE` (los 260 ms entre pasajes), `AUDIBLE` y `PAUSED` lo ocultan al instante. En el Rosario la
  tecla Escuchar/Pausar muestra «Preparando voz…» como texto (si hay sitio para etiquetas) y su estado para
  TalkBack; la acción leída sigue siendo «Pausar». En Biblia y Misa el anillo rodea Escuchar y el estado lo dice
  TalkBack. Pulsar el mismo control para al instante, como antes. Ningún cambio de tamaño, foco ni posición: el
  anillo se dibuja detrás y fuera de los límites. Con movimiento reducido el anillo es fijo.
- **Textos.** La app no usa `strings.xml` para su interfaz (solo los widgets); sus textos ES/EN/PT están en el
  código con el mismo patrón (`t(es, en, pt)` / `pick`). Se siguió ese mecanismo existente.
- **Ajustes.** «Audio generado» dentro de la tarjeta «Voces sin conexión», tras «Créditos de la voz»: título,
  explicación en lenguaje natural, tamaño ocupado y un botón de texto «Borrar audio generado» (no el botón
  secundario de «Eliminar descarga»). Borra solo `NarrationAudioCache.clear()`; si algo suena, lo dice: «Lo que
  está sonando ahora se borrará al terminar.». Desactivado si no hay audio guardado.
- **Nota de F1A confirmada y corregida.** `OfflineVoiceSettings` comprobaba 4 archivos del paquete elegido en
  cada recomposición, y los de cada paquete del menú, también en cada porcentaje de descarga. Ahora se comprueban
  una vez por estado de instalación de cada paquete (descargando, instalando, eliminando, fallo, ninguno).

## Evidencia

### Verificado por CI

| Ejecución | SHA | Resultado |
|---|---|---|
| **50266359662** | **`4f623b7`** | **Verde.** Compilan app y pruebas; 30 clases de `ci/pruebas.txt`, 219 pruebas, 0 fallos, 0 omitidas; APK debug ensamblado. En el primer intento tres clases con otro SDK de Robolectric (`BibleEditionPickerTest`, `BibleReadingJourneyTest`, `LandscapeRotationTest`) fallaron al descargar su `android-all` (`MavenArtifactFetcher`, IOException); el reintento previsto en el flujo las pasó. Fallo de entorno, no del código |

Detalle (segundo intento): NarrationReadersTest 14, NarrationReadersUiTest 5, RosaryInteractionTest 12,
RosaryBeadHapticsTest 6, LandscapeRotationTest 18, BibleReadingJourneyTest 2, BibleEditionPickerTest 2,
MassVaticanSourceTest 7, VoiceSettingsUiTest 3, NarrationEntryPointsTest 6, RosaryNarrationTest 19,
NarrationPrepareAheadTest 16, NarrationBaselineTest 3, RosaryFormulaBaselineTest 1 y el resto de F4a/F1A/F1B/F1C, todas en verde.

### Cifras con motor simulado (reloj virtual)

`FakePiper` y reproductor simulado (preparación 0 ms, 2 s por WAV): miden lo que añade o ahorra el lector, no la
latencia de un teléfono.

| Caso y condición | N | Sin pista (F1C solo) | Con pista (F1D) | Evidencia |
|---|---:|---|---|---|
| Rosario, paso siguiente (síntesis 600 ms): primera voz tras la petición | 1 | 600 ms | **350 ms** (fin de la campanilla) | `prayingAloudMakesTheNextStepAheadButNeverSpeaksItOrMovesOn` |
| Rosario, respuesta del paso siguiente | 1 | +900 ms tras V | **+900 ms tras V** (sin cambio) | ídem |
| Rosario en silencio o interruptor apagado | 1 | 600 / 600 + 2 000 + 900 ms | **igual**, 0 síntesis de más | `silentOrSwitchedOffTheStepIsSpokenAsBeforeWithNoHint` |
| Capítulo (síntesis 600 ms): primer sonido de los pasajes 1, 2, 3 | 3 | 600, 600, 600 ms | **600, 0, 0 ms** | `aChapterMakesTheNextPassageWhileTheCurrentOneIsHeard` / `withTheReadingSwitchOff…` |
| Pista no usada (ir atrás, parar) | 1 | — | 1 descarte, nada suena del paso descartado | `goingBackInsteadOfOn…`, `stoppingTheQueueDropsTheNextPassage` |
| Indicador, audio listo en la campanilla (100 ms) | 1 | — | **nunca visible** | `audioReadyDuringTheChimeNeverFlashesTheIndicator` |
| Indicador, espera de 240 ms tras la campanilla (590 ms) | 1 | — | **nunca visible** | `aWaitJustUnder250msAfterTheChimeShowsNothing` |
| Indicador, espera larga (1 000 ms) | 1 | — | **visible de 600 a 1 000 ms**, una vez | `aLongWaitShowsTheIndicatorFrom600msUntilTheVoiceIsHeard` |

Comportamiento comprobado (aserciones exactas): lo que dice cada paso de un Rosario completo en ES/EN/PT es lo de
2.6.15 y su pista son exactamente las palabras del paso siguiente (ninguna tras el último); sin narración activa
o con el interruptor apagado no hay pista; tras el paso actual el narrador queda en silencio, con una sola
petición, y no dice el siguiente hasta que se le pide; la secuencia de fases campanilla → espera de 249 ms → voz
→ respiración → esperas cortas encadenadas no muestra nada, y solo una espera continua de 250 ms lo muestra hasta
que la voz suena; el control conserva tamaño y posición, su acción para TalkBack («Pausar la lectura») y pausa
desde el mismo toque; «Borrar audio generado» deja 0 archivos guardados, conserva hasta su fin el que suena y lo
borra al cerrarse, y la voz Sharvard sigue instalada con los mismos archivos y tamaños; con el interruptor
apagado Ajustes no muestra la acción.

- **Por lectura de código.** El paso, contador, resaltado (`currentlySpeaking`), vibraciones (efecto por
  `index`/`bead`), notificación (título igual), rotación (estado en `RosaryNarrationHolder`) y orden de lecturas
  no dependen de la pista. Las reflexiones, anuncios y jaculatorias forman parte del texto del paso, que no cambia.
  `NarrationTrace` intacto (no se movió ningún punto de medida).
- **Pendiente de teléfono.** Ver abajo.

| Caso y condición (teléfono) | N | Antes P50 / P95 | Después P50 / P95 | Máximo | Errores | Evidencia |
|---|---:|---|---|---|---|---|
| Primer uso | — | pendiente | pendiente | — | — | Sin teléfono |
| Motor frío | — | pendiente | pendiente | — | — | Sin teléfono |
| Motor activo (paso siguiente del Rosario) | — | pendiente | pendiente | — | — | Sin teléfono |
| Acierto en caché | — | pendiente | pendiente | — | — | Sin teléfono |
| Pausa entre voces / entre versículos | — | pendiente | pendiente | — | — | Simulado arriba; real pendiente |
| Indicador visible (frecuencia, duración) | — | pendiente | pendiente | — | — | Sin teléfono |

## Escucha y comportamiento

| Idioma, caso y salida | Voz V/R y velocidad | Claridad A/B | Ritmo A/B | Defecto | Veredicto |
|---|---|---|---|---|---|
| ES | pendiente | pendiente | pendiente | pendiente | pendiente (sin teléfono) |
| EN | pendiente | pendiente | pendiente | pendiente | pendiente (sin teléfono) |
| PT | pendiente | pendiente | pendiente | pendiente | pendiente (sin teléfono) |

El audio no cambia: mismas palabras, voces y pausas; solo cambia cuándo se fabrica.

## Entrega de F1

### Escenarios pendientes de teléfono

Paquete de laboratorio de F3 con datos ficticios, alternando `ext/perf-integracion` en `d29fbf5` (F1C) y esta rama;
procedimiento y herramientas en `tools/perf/README.md`. Mismo volumen, ruta de audio y velocidad.

1. **V02 decena (ES, Sharvard 0/1).** `captura.sh traza V02-decena 300`; pulsar Siguiente al terminar cada
   respuesta. Por paso: tiempo de la petición a `c1.player.play` de V (esperado ≈ 350 ms sin `c1.voice.wait` a partir del
   segundo paso), `c1.voice.prepare` del paso siguiente durante R, `c1.n.prepare.discard` = 0 si se avanza en
   orden, hueco V→R nunca por debajo de 900 ms. Repetir con Siguiente tras más de 4 s (descarta la pista; las
   fórmulas siguen saliendo de la caché).
2. **V05 coronillas.** Divina Misericordia y otra coronilla: saltar adelante, atrás, cambiar misterio y rotar.
   Esperado: cero doble voz, paso fantasma o progreso desplazado; `c1.n.prepare.discard` sube al saltar y nada
   suena del paso descartado.
3. **V06 capítulo y Misa.** `captura.sh traza V06-biblia 180` y `V06-misa 240`: del final de un versículo al
   inicio del siguiente debe quedar `c1.queue.gap` (260 ms) sin `c1.voice.wait`; cambiar de capítulo y de día a
   mitad: la lectura para y no queda audio sonando.
4. **Indicador.** Con motor frío (`captura.sh piper-frio`) en Rosario y en Biblia: «Preparando voz…» aparece
   solo tras 250 ms de espera, desaparece al sonar la voz, nunca en la campanilla ni la respiración; pulsar la
   tecla durante la espera para al instante. Revisar con TalkBack, texto grande, modo oscuro, apaisado y
   movimiento reducido.
5. **V10 Ajustes.** Con audio guardado, abrir Ajustes → Voz de lectura: tamaño correcto; borrar con una decena
   sonando: sigue sonando, el archivo desaparece al terminar, las voces siguen instaladas y la siguiente decena
   vuelve a sintetizar. Revisar con poco ancho, fuentes grandes y modo oscuro.
6. **Memoria.** `captura.sh memoria` tras la decena y tras un capítulo: un WAV preparado por delante como máximo.

### Protocolo de escucha (una decena seguida y un capítulo)

- **Decena.** Mismo misterio, ES, Sharvard V/R, velocidad 1×, altavoz y auriculares. Orden A/B oculto si hay
  otro revisor (A = `d29fbf5`, B = esta rama). Rezar respondiendo en voz alta, pulsando Siguiente tras cada
  respuesta. Puntuar 1–5 claridad, naturalidad, respiración, equilibrio de voces y comodidad al responder;
  preguntar «¿pude responder con calma sin que la voz se me adelantara?». Atender a si el paso siguiente
  empieza demasiado pronto tras pulsar (debe esperar la campanilla) y al «Amén».
- **Capítulo.** Un capítulo largo con nombres propios (Génesis 10 o Mateo 1) en la edición habitual, desde el
  primer versículo. Puntuar igual; atender al hueco entre versículos (que no se acorte ni se alargue), a los
  nombres propios y a que no haya palabras repetidas o saltadas. Repetir en EN y PT con sus paquetes.
- Bloquea la aceptación: voz que se adelanta, paso o versículo dicho sin pedirlo, palabra perdida o repetida,
  indicador que parpadea en silencios, o Ajustes que borre una voz.

## Riesgos abiertos

- La pista del Rosario se fabrica aunque la persona no vaya a pulsar Siguiente (un fragmento de más por paso
  como máximo, descartado al salir; las fórmulas públicas quedan en caché). Coste real de CPU y batería sin medir.
- Si el paso siguiente contiene la intención escrita por la persona (coronillas con variables), su audio se
  prepara antes, como archivo efímero que nunca se guarda (la caché F1B no lo admite); igual que cuando se pulsa
  Siguiente, solo antes.
- Cambiar de edición o idioma con un capítulo sonando sigue leyendo la lista anterior (comportamiento de 2.6.15,
  no modificado); la pista es coherente con esa lista.
- El texto «Preparando voz…» en la tecla del Rosario puede cortarse con puntos suspensivos en anchos justos (el
  estado completo lo dice TalkBack). Pendiente de crítica de interfaz con capturas.
- `GeneratedAudioSettings` lee el tamaño al abrir Ajustes y tras cada operación de voz; no se actualiza en vivo
  si se reza con Ajustes abierto.

## Cómo desactivar o revertir

Interruptores en memoria (`NarrationReaderSwitches`, `@Volatile var`, sin datos que migrar):
`rosaryUpcoming` (Rosario y coronillas), `readingUpcoming` (Biblia y Misa), `preparingIndicator`
(indicador), `generatedAudioControl` (acción de Ajustes), `installedOncePerState` (comprobación de voces).
Todos en `false` devuelven los lectores de F1C. `git revert` de los cuatro commits de la rama, en orden inverso,
no deja datos: borrar el audio generado solo vacía `cacheDir`.

## Recomendación

Integrar tras la escucha A/B de una decena y un capítulo en teléfono y la crítica de interfaz con capturas del
indicador y de Ajustes (ES/EN/PT, día/noche, texto grande, apaisado).
