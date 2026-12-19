# Informe de arreglo-busqueda · Arreglos de la crítica de fase 2 (Biblia y búsqueda)

## Identidad

- **Responsable, rama y fecha.** arreglo-busqueda, `ext/perf-arreglo-busqueda`, 2026-12-19.
- **SHA.** Base `39b373fe` (`ext/perf-integracion`, con F2B integrada). Código ensayado: `a9c9e1d` (mismo código de app y pruebas que `c2425f2`; los dos commits intermedios solo añadían y quitaban una clase de diagnóstico). Referencia de comparación: 2.6.15, `c7983e84`. El SHA del informe se comunica aparte.
- **Origen.** Crítica independiente de F2B (concordancias fuera del hilo principal, referencias ligeras, búsqueda sin resultados obsoletos): dos hallazgos importantes, dos menores y dos de pruebas.
- **Archivos.** Código: `ui/screens/CrossReferenceViews.kt`, `ui/screens/SearchScreen.kt`, `data/search/GlobalSearch.kt`, `data/xref/CrossReferenceTuning.kt` (un gancho de prueba). Pruebas: `ReadingSwitchesOffUiTest` (nueva), `CrossReferenceAsyncUiTest`, `SearchStaleUiTest`, `CrossReferencesUiTest`; `ci/pruebas.txt`.
- **No tocados.** Los archivos del encargo paralelo (`RosaryScreen.kt`, `AppComponents.kt`, `BibleScreen.kt`, `OfflineVoiceSettings.kt`, `ReminderScheduler`, `LumenFoundation.kt`, `tools/perf/captura.sh`), `ESTADO.md`, versión, firma, flujos y `dist/`.
- **Condiciones.** Sin SDK ni teléfono. Compilación y Robolectric en GitHub Actions (`Perf check`).

## Qué cambió y por qué

| Hallazgo | Antes (F2B) | Después |
|---|---|---|
| 1 · Interruptores apagados ≠ 2.6.15 (importante) | Con `asyncViews = false`, `PassageCrossReferences` guardaba `expanded` y `shownVerses` por cita, edición e idioma, y `VerseSheet` hacía dos lecturas en composición (`head` y `resolved`). Ninguna prueba apagaba los interruptores. | Con `asyncViews` apagado, cada vista ejecuta el código de 2.6.15: la hoja de versículo, una sola lectura de referencias y la línea en composición con sus claves (`source, idioma, edición` y `idioma, edición`); la hoja de pasaje, `remember(raw)` y «ver todos» síncrono; el estudio, sus `remember` de línea, recuentos, referencias y mapa (con `lightFocus` apagado, el mapa de 2.6.15 tal cual). Con `SearchTuning.latestOnly` apagado, la pantalla usa el productor de 2.6.15 (sin clave de edición ni retirada). `reuseChapters` y `lightFocus` apagados ya eran el cálculo de 2.6.15 en el repositorio. |
| 2 · Respuesta nula deja la anterior (importante) | Si `GlobalSearch.answer` devolvía `null` y el productor no se relanzaba, quedaba en pantalla el valor anterior, incluso el `Ready` de la consulta previa bajo el texto nuevo. Casos: la edición resuelta cambia y vuelve sin que cambie el id observado, o dos consumidores comparten la única puerta del servicio. | Cada pantalla trae su propia puerta (`SearchRequestGate`), así que otra búsqueda del mismo servicio no la sustituye. Si aun así la respuesta llega nula y el productor sigue vivo (ninguna petición más nueva de la pantalla), se muestra «Preparando la búsqueda…» y se pregunta una vez más. Si esa segunda también es nula, queda «Preparando…», nunca la respuesta anterior. |
| 3 · «Ver todos» sin aviso (menor) | Sin indicador mientras cargaba; un fallo se tragaba (`null`). | Mientras se lee la lista completa, `ContentLoadNotice` («Cargando contenido…») bajo ese versículo, en lugar del botón; si falla, «No se pudo cargar el contenido.» con «Reintentar». Las tres referencias más fuertes siguen visibles. |
| 4 · Arcos que parpadean (menor) | `focusRead.data ?: emptyList()`: en cada cambio de versículo el mapa quedaba vacío un instante. | La lectura de arcos usa la retención existente de `rememberIoContent` (`retainOnReload`): la clave es libro, capítulo, idioma y edición, y el versículo es la revisión. Dentro del capítulo, los arcos en pantalla siguen hasta que llegan los del versículo nuevo. La lista de lugares no se retiene (mostraría lugares de otro versículo); sigue mostrando el aviso de carga. |
| 5 · Pruebas (menor) | El «solo inglés» podía pasar con pantalla vacía; `openPlans` tocaba el mosaico con `OnClick` sin comprobar si una persona podía tocarlo. | `assertTrue(english.isNotEmpty() && shown().isNotEmpty())`. `openPlans` desplaza la lista hasta que el mosaico queda por encima de la barra flotante, lo **afirma** (`tile.bottom <= barTop`) y lo toca de verdad (`performClick`). |

Los interruptores siguen en memoria, empiezan en `true` y no se guardan. No hay textos nuevos: el aviso y «Reintentar» son los de `ContentLoadNotice`, ya en ES, EN y PT.

## Evidencia

| Caso y condición | Resultado | Evidencia |
|---|---|---|
| Hoja de versículo (Juan 3,16), `asyncViews` apagado | Primer fotograma con la lista, sin aviso ni lecturas fuera del hilo; «N lugares» y las 12 primeras etiquetas en el orden de `crossReferences` (lo que leía 2.6.15); las mismas palabras que con el interruptor encendido una vez cargado | `ReadingSwitchesOffUiTest` |
| Hoja de pasaje (Juan 3,16-18), «ver todos» con el interruptor apagado | La lista completa en el fotograma siguiente al toque, sin aviso; mismas palabras que encendido | ídem |
| Estudio de Juan 3, los tres interruptores apagados | Sin versículo: un capítulo abierto por arco (el coste de 2.6.15); con 3,16, lugares en el primer fotograma; mismas palabras que encendido | ídem |
| Búsqueda «misericordia», `latestOnly` apagado | Resultados en el orden de referencia + índice + Biblia de 2.6.15; idénticos a los de la pantalla con el interruptor encendido | ídem |
| La edición cae a otra durante la respuesta | Ningún resultado de la consulta anterior; al final, solo resultados de la nueva | `SearchStaleUiTest.anEditionFallbackDuring…` |
| Otra búsqueda del mismo servicio a la vez | La pantalla publica su respuesta | `SearchStaleUiTest.anotherSearchOnTheSameService…` |
| «Ver todos» retenido y con fallo | Aviso mientras carga; «Reintentar» tras el fallo; lista completa tras reintentar | `CrossReferenceAsyncUiTest.showAllSays…` |
| Cambio de versículo en el estudio | Nunca se dibuja un mapa vacío; se conservan los arcos de 3,16 hasta que llegan los del siguiente | `CrossReferenceAsyncUiTest.theStudyKeeps…` (gancho de prueba `focusDrawn`) |
| Primer toque, desplazamiento, mapa y búsqueda en milisegundos | pendiente | requiere teléfono (procedimiento de F2B) |

Las pruebas son Robolectric con dispositivo simulado: comprueban palabras, orden y conducta; no son latencias de teléfono. La comparación con 2.6.15 se hace contra el cálculo de 2.6.15 en el repositorio y contra la misma pantalla encendida, no contra un APK 2.6.15 ejecutado.

## Pruebas

- **CI 50414143879 sobre `b2e4223`: verde.** Código de `c2425f2` más la clase temporal de diagnóstico: 61 clases, 398 pruebas, 0 fallos.
- **CI 50416383466 sobre `e9821d1`: verde.** Igual, con 60 recorridos de diagnóstico.
- **CI 50418669967 sobre `a9c9e1d` (código final): verde en el intento 1 y en el intento 2** (repetición completa, por el intermitente conocido). 60 clases de `ci/pruebas.txt`, 384 pruebas, 0 fallos, y APK de depuración.
- Nuevas o ampliadas: `ReadingSwitchesOffUiTest` 4/4, `CrossReferenceAsyncUiTest` 8/8, `SearchStaleUiTest` 4/4, `CrossReferencesUiTest` 5/5. Las de F1, F2A, F2B, F2C y F4a siguen en verde.

## Intermitente de `CrossReferencesUiTest.planDayReading…` (CI 50375873190)

- **Qué se sabe.** Venció una espera de 40 s (línea 63 de entonces, `waitFor`), sin decir cuál; el artefacto con el XML no se puede descargar desde esta máquina (el almacén de artefactos está fuera de la red permitida) y el resumen del flujo solo da el mensaje genérico.
- **Qué se hizo.** Una clase temporal repitió y cronometró paso a paso el recorrido completo (abrir Más, Planes, el plan, la lectura, la hoja, el lugar, el lector, Atrás): 14 recorridos en CI 50414143879 y 60 en CI 50416383466, la mitad tocando el mosaico con `OnClick` como en la ejecución que falló y la mitad con el toque real nuevo. 74 de 74 pasaron, cada uno en menos de un segundo y medio por recorrido, sin ningún paso por encima de 8 s. Con los 30 recorridos sin fallo de F2B, van 104 aciertos frente a 1 fallo.
- **Lectura de código.** El recorrido depende de cargas en E/S que no esperan las esperas de Compose (catálogo de planes, progreso del almacén, pasaje de la hoja) y, al volver del lector, `ReadingPlansScreen` vuelve a cargar el catálogo y el progreso empieza vacío. Eso puede cambiar el orden de aparición, pero no explica una espera de 40 s: cualquier orden termina en la pantalla esperada en los recorridos medidos.
- **Conclusión.** **Causa no identificada** con un esfuerzo razonable. No se subió ningún plazo ni se tocó ninguna aserción. Desde `7f7df4f`, si vuelve a fallar, el mensaje dice qué etiqueta esperaba y qué pantallas, hojas y filas había.

## Riesgos, desactivación y recomendación

- **Riesgos.** Al volver a preguntar tras una respuesta nula, la búsqueda puede tardar el doble en ese caso raro. Los arcos del versículo anterior pueden verse un instante bajo la etiqueta del nuevo (es lo que pidió la crítica; antes desaparecían). Con un interruptor apagado se recupera también la conducta de 2.6.15 con sus límites (lectura en composición).
- **Desactivar sin borrar datos.** `CrossReferenceTuning.asyncViews`, `lightFocus`, `reuseChapters` y `SearchTuning.latestOnly` a `false`; o revertir `c2425f2`.
- **Recomendación.** Aceptable por código y CI. Pendientes de teléfono, las mismas medidas de F2B.
