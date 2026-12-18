# Informe de F2B · Lectura: concordancias y búsqueda

## Identidad

- **Responsable, rama y fecha.** F2B, `ext/perf-lectura`, 2026-12-18.
- **SHA.** Rama sobre `ext/perf-integracion`: fusión de `8d856a2e` (`60b2ea51`) y de `cb50cd4d`, que trae F2A y F2C (`55093f7`). Código ensayado: `2e8b2a9` (CI 50387153437, verde); el código de app es el mismo desde `054737d5` (CI 50373011178, verde). El SHA del informe se comunica aparte.
- **Hipótesis.**
  1. La hoja de versículo, el panel de estudio y la hoja de pasaje leían las concordancias en `remember` durante la composición: el versículo y sus acciones esperaban a la lectura de índices y capítulos.
  2. El mapa del capítulo sin versículo elegido resolvía etiqueta y texto de cada destino (abría capítulos) solo para dibujar arcos.
  3. Una resolución abría el mismo capítulo de destino una vez por referencia que caía en él.
  4. La búsqueda global podía publicar la respuesta de una consulta, idioma o edición anteriores, y una consulta abandonada recorría el índice entero.
- **Archivos.** Código: `ui/screens/CrossReferenceViews.kt`, `data/xref/CrossReferenceTuning.kt` (nuevo), `data/repository/CatholicDataRepository.kt` (solo métodos de referencias y `bibleLine`), `data/search/GlobalSearch.kt`, `data/search/SearchIndex.kt` y `ui/screens/SearchScreen.kt`. Pruebas nuevas: `CrossReferenceLoadTest`, `CrossReferenceAsyncUiTest`, `SearchStaleResultsTest`, `SearchStaleUiTest`. Prueba existente ajustada: `CrossReferencesUiTest` (la forma de abrir Planes desde Más y un mensaje que dice qué espera venció; ver abajo). Además, `ci/pruebas.txt`.
- **Compartidos.** `BibleScreen.kt` (de F1D) no se toca. `SearchScreen.kt` cambia solo en el cálculo del estado de resultados.
- **Aplazado.** El atlas global del estudio apaisado no se carga al abrir una lectura común (lo comprueba el contador `atlasReads`); no se reescribe su construcción. Ranking, normalización y orden de la búsqueda no cambian.
- **Condiciones.** Sin SDK ni teléfono. Compilación y pruebas Robolectric en GitHub Actions (`Perf check`), APK de depuración con clave desechable.

## Qué cambió y por qué

| Punto | Antes | Después | Interruptor en memoria |
|---|---|---|---|
| Hoja de versículo | Concordancias, etiquetas, textos y línea bíblica leídos en composición. | El versículo, copiar y compartir se dibujan enseguida. La línea y los destinos (sin texto) llegan primero, juntos, para que la cabecera no salte; los lugares citados después. Mientras tanto, «Cargando contenido…». Cada lectura pertenece a su selección (repositorio, versículo, idioma, edición): una lectura de un versículo anterior nunca se publica en el siguiente. | `CrossReferenceTuning.asyncViews = false` vuelve a la lectura en composición. |
| Panel de estudio | Igual que la hoja. | Línea, lista y mapa fuera del hilo principal, con la misma regla de selección. | `asyncViews` |
| Hoja de pasaje («ver todos») | Lectura síncrona al pulsar. | Lectura en E/S; si entretanto cambió la cita, la edición o el idioma, la respuesta se descarta. | `asyncViews` |
| Mapa del capítulo sin versículo | Resolvía etiqueta y texto de cada destino (un capítulo abierto por arco). | `chapterCrossReferenceFocus` usa los destinos desnudos: mismos pares, mismo orden, cero capítulos abiertos. | `CrossReferenceTuning.lightFocus = false` |
| Capítulos de destino | Un capítulo abierto por referencia. | Una resolución (versículo o cita) abre cada capítulo de destino una vez. Mismas referencias, orden, límites, votos y destinos. | `CrossReferenceTuning.reuseChapters = false` |
| Línea bíblica | Mapa sin límite y sin sincronización, ahora leído desde varios hilos. | Mapa sincronizado y acotado a 4 líneas (edición × idioma). El índice de concordancias ya era `@Synchronized` y sus tablas son inmutables. | — (estructura interna sin cambio de conducta) |
| Búsqueda global | Publicaba lo que terminase, aunque fuera de una consulta anterior. | `GlobalSearch.answer` publica solo la consulta más reciente, para el idioma del índice y la edición con que se pidió. Una consulta superada corta su recorrido (comprobación cada 256 entradas). Al cambiar idioma o edición, la respuesta anterior se retira en la misma composición, antes de la espera de 250 ms. Las referencias exactas («Jn 3,16») siguen resolviéndose en la primera respuesta. | `SearchTuning.latestOnly = false` vuelve a la conducta anterior en la siguiente consulta. |

Los interruptores se leen en cada llamada; no se guarda nada y no se registra texto, búsquedas ni nombres. Los contadores `chapterReads` y `atlasReads` solo cuentan aperturas para pruebas y diagnóstico local.

## Los tres fallos de la ejecución 50334109431 (sobre `6467c5d`)

1. **`CrossReferencesUiTest.planDayReadingOpens…` y `catechismDaysOfThePlanHaveNoBibleReferences`** (espera de 40 s). No era regresión de F2B: ninguno de esos pasos usa código de esta rama, y fallaban igual con los tres interruptores de concordancias apagados (CI 50365822137, intento 3; los intentos 1 y 2 fallaron al resolver el complemento `foojay-resolver-convention` de Gradle, sin compilar). El recorrido de etiquetas (CI 50369214939) mostró `más → nav_plans → my_path_screen`: el toque en «Planes de lectura» abría «Mi camino». Con las coordenadas (CI 50371565543): tras `performScrollToNode`, el mosaico queda en `(423,1574)–(782,1782)` y su centro `(602.5,1678)` cae dentro de la pestaña «Mi camino» `(486,1640)–(637,1752)` de la barra flotante. Desplazarse solo lleva el mosaico al área de la lista, que pasa por debajo de la barra; una persona lo sube más antes de tocarlo. `MoreScreen`, `MainApp` y la barra no cambian en F2B. **Arreglo en la prueba**, sin tocar aserciones: el mosaico se abre con su propia acción de clic (`SemanticsActions.OnClick`), en `openPlans()`. Los pasos de concordancias (hoja abierta, `passage_xref_0_0`, llegada al lector, vuelta al día del plan) se comprueban igual que antes y pasan 5/5.
2. **`SearchStaleUiTest.aLanguageChange…`** (resultados en español aún visibles). La prueba era la que fallaba. Con el reloj en pausa, el cambio de idioma escrito desde `runOnUiThread` no llegaba al recomponedor: falta la notificación de aplicación de la instantánea global, que la app envía en el siguiente mensaje del hilo principal. Sin recomposición, ninguna pantalla podía retirar nada. Una copia de diagnóstico con `Snapshot.sendApplyNotifications()` y el mismo código de app pasó (CI 50365822137), y la prueba original siguió fallando con la app ya cambiada. **Arreglo en la prueba**: enviar esa notificación al cambiar el idioma; la aserción sigue siendo «ningún resultado anterior antes de que pase la espera» y después «solo resultados de la respuesta en inglés». **Mejora de app añadida**: la retirada ya no depende de que el efecto se relance. En la propia composición, una respuesta pedida en otro idioma o edición se dibuja como «Preparando la búsqueda…», también en el primer fotograma tras el cambio (antes podía verse un fotograma con resultados del idioma anterior). Va detrás de `SearchTuning.latestOnly`.

## Evidencia

| Caso y condición | Antes | Después | Unidad | Errores | Evidencia |
|---|---|---|---|---|---|
| Mapa de capítulos largos sin versículo (uno por idioma incluido) | 1 capítulo abierto por arco | 0 capítulos; mismos pares y orden; 1 a 3 por versículo | capítulos | 0 | `CrossReferenceLoadTest` |
| Un versículo con muchos destinos | 1 apertura por referencia | 1 por capítulo de destino distinto; mismas referencias; total menor | capítulos | 0 | ídem |
| Destinos desnudos frente a lista resuelta | — | mismo orden y límite; 0 aperturas | — | 0 | ídem |
| Hojas de pasaje | — | idénticas, con menos o iguales aperturas | — | 0 | ídem |
| Estudio Juan 3 sin versículo (UI) | arcos = capítulos abiertos | 0; al elegir 3:16, una apertura por capítulo citado | capítulos | 0 | `CrossReferenceAsyncUiTest` |
| Versículo retenido y cambio a otro, 10 cambios rápidos, cambio de idioma, «ver todos» de otra cita | — | solo se ve la última selección; 0 restos | resultados ajenos | 0 | ídem |
| Búsqueda: ids y orden frente a la base | — | idénticos | — | 0 | `SearchStaleResultsTest` |
| Consulta superada, cambio de edición, índice de otro idioma | publicaba | no publica | respuestas | 0 | ídem |
| Cambio de idioma con resultados en pantalla | resultados anteriores hasta la nueva respuesta | retirados antes de la espera; después solo inglés | resultados ajenos | 0 | `SearchStaleUiTest` |
| Primer toque, desplazamiento, mapa y 10 cambios en capítulo largo; construcción, consulta local y bíblica por separado (ms) | pendiente | pendiente | ms | — | requiere teléfono |

Son pruebas Robolectric con un dispositivo simulado. Cuentan trabajo y comprueban identidad de resultados; no son latencias de teléfono.

## Pruebas

- **CI 50387153437 sobre `2e8b2a9`: verde.** 59 clases de `ci/pruebas.txt`, 376 pruebas, 0 fallos, y APK de depuración.
- **CI 50373011178 sobre `054737d5`: verde.** 376 pruebas, 0 fallos. F2B: `CrossReferenceLoadTest` 5/5, `CrossReferenceAsyncUiTest` 6/6, `SearchStaleResultsTest` 8/8, `SearchStaleUiTest` 2/2, `CrossReferenceTest` 6/6, `CrossReferenceEditionTest` 3/3, `PassageCrossReferencesTest` 7/7, `CrossReferencesUiTest` 5/5, `GlobalSearchIndexTest` 14/14, `SearchUiTest` 8/8, `SearchLandscapeL5Test` 1/1, `BibleEditionsTest` 6/6, `BibleReadingJourneyTest` 2/2. Las de F1, F2A, F2C y F4a siguen en verde. También verde 50379141902 (dos intentos) sobre `7f7df4f`.
- **Intermitentes vistos, sin cambio de código de app entre ejecuciones.**
  - `CrossReferencesUiTest.planDayReadingOpens…` venció una espera de 40 s una vez (CI 50375873190 sobre `ba2f2aa`, el mismo código que el verde `054737d5`). En las demás ejecuciones pasó, y en CI 50384582253 una copia temporal repitió seis veces el recorrido completo del día del plan sin fallo: 1 fallo en 11 recorridos. La causa no quedó identificada. Desde `7f7df4f`, `waitFor` dice qué etiqueta esperaba y qué pantallas, hojas y filas del plan había, para que la próxima vez se vea dónde se detiene. Ese recorrido no usa la lectura asíncrona de F2B: la hoja de pasaje ya cargaba con `rememberIoContent` en la base.
  - `AppNavigationTest.tabsSecondaryDestinationsAndSettingsRemainReachable[CATHOLIC1]` (de la lista de F2C) falló una vez en CI 50384582253 al encontrar dos nodos con «Inter». Pasó en las ejecuciones anteriores y posteriores con el mismo código, y F2B no toca Ajustes ni tipografías.
  - `ReadingPlansUiTest.startMarkDoneToggle…` (fuera de la lista, añadida solo para diagnóstico) falló una vez en su línea 81: comprueba «Leído · Deshacer» justo después de esperar al almacén, sin esperar a la recomposición. Queda anotado para quien lleve Planes.
- **Diagnóstico** (clases temporales ya retiradas): 50365822137, 50369214939, 50371565543 y 50384582253.
- `RetainedNavigationTest` sigue fuera de la lista, como en integración (fallo previo a 2.6.15).

## Pendiente de teléfono (procedimiento exacto)

Datos ficticios y el mismo APK de depuración, base (`cb50cd4d`) y candidato (`054737d5`), alternados en el mismo dispositivo; 3 pasadas preliminares y 20 para conclusiones; mediana, P95, máximo y N.

1. **Capítulo largo** (Salmo 119/118 e Isaías 40 en ES, EN y PT). Con `adb shell perfetto … gfx view dalvik --app <paquete>`, medir del toque al primer fotograma con el versículo en la hoja, los fotogramas tardíos al desplazar, la apertura del estudio apaisado sin versículo y diez cambios rápidos de versículo. Comprobar que el texto bíblico nunca espera y que «Cargando contenido…» dura poco.
2. **Búsqueda.** Primera búsqueda tras abrir (construcción del índice), consulta local y búsqueda bíblica, por separado; escribir y borrar rápido, con acentos, cambiar idioma y edición durante una consulta. Ninguna fila de otro idioma o edición; «Jn 3,16» resuelto en la primera respuesta.
3. **Memoria.** PSS antes y después de abrir 10 capítulos con la hoja y el estudio (`adb shell dumpsys meminfo <paquete>`).

## Riesgos, desactivación y recomendación

- **Riesgos.** En la hoja y el estudio aparece «Cargando contenido…» un instante donde antes la pantalla esperaba entera. Las lecturas descartadas por cambio de selección terminan su trabajo en E/S sin publicarlo. La retirada de resultados al cambiar de idioma muestra «Preparando la búsqueda…» hasta la nueva respuesta.
- **Desactivar sin borrar datos.** `CrossReferenceTuning.asyncViews`, `lightFocus` y `reuseChapters` (`false`), `SearchTuning.latestOnly` (`false`). Todos empiezan en `true` y no se guardan. También se pueden revertir los commits de F2B.
- **Recomendación.** Aceptable por código y CI. Las ganancias en milisegundos quedan pendientes de teléfono.
