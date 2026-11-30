# T-071 · Catholic1: oraciones y lectores

Rama ext/T-071; worktree independiente t071. Base ext/T-073 80755a5f, actualizada mediante fast-forward a origin/CatholicGPT 1e768e84 según el buzón del 29-nov (~03:00 UTC).

## Previo · T-073 iconos

M3 (halo cerrado), M4 (libro propio simétrico, 1,75 dp y relleno) y BIBLE_VERSIONS en Licencias. Detalle en T-073-REPORT.md. :app:assembleDebug correcto en 8m 49s (salida 0). Revisión visual independiente pendiente. Sin suite larga ni teléfono.

## Orden de entrega

Rosario y Coronilla verticales; otras coronillas; Orar; lector de oración; día de novena; Noche. Biblia y Catecismo quedan fuera del lote.

### Shared fix · Etiquetas de segmentos

El segmentado común no permitía asignar un testTag a una opción individual. Se añade el parámetro opcional optionTags al wrapper, a AppKit y a LumenKit (incluida su variante de panel). Los otros consumidores conservan su API y comportamiento. Es necesario para mantener other_chaplets_segment sobre la opción real «Otras ▾», no sobre toda la pista. Commit separado 74805db6; compilado con Rosario.

## 1 · Rosario y Coronilla (vertical)

- Banner común y título de la sección/misterio; arte separado en tarjeta 16:9 con crédito. Durante la apertura y el cierre del Rosario se prioriza la oración y se deja la pintura después del texto.
- Segmentado único Rosario / Coronilla / Otras ▾; selector de misterio, hoja de catálogo y opciones conservados.
- Hilo plano optativo, paso de arrastre de 24 dp, desvanecido lateral, pendientes en hairline, rezadas en brand, actual en accent con halo de 4 dp, medallas en rombo. En vertical se priorizan los colores de avance de Catholic1 sobre los tintes particulares de cuentas; se conservan formas, posiciones y cuentas no activables. El hilo anterior queda para horizontal y mapas.
- Un contador exacto de pasos, accesible, con entrada al mapa; oración sobre AppCard opaca, medida tipográfica aproximada de 70 caracteres, V/R en accent y negrita, guía en footnote.
- Transporte fijo: Siguiente 64 dp dorado, Anterior/Escuchar con contorno, etiquetas de una línea. Barra secundaria Guía / Aa / Avance: Aa usa los ajustes persistentes de lectura; Avance abre las opciones reales (mapa y voces). No se inventa una acción de marcador: el Rosario ya guarda el paso automáticamente. Se conserva Escuchar en el transporte para no duplicarlo.
- Se mantienen sesiones, voces, acciones TalkBack, salto opcional y etiquetas operativas. La disposición horizontal no se rediseña. La nueva hoja de lectura se reutiliza de Orar.
- Validación: :app:assembleDebug correcto en 6m 33s (salida 0, 5 tareas ejecutadas, 34 actualizadas). T071RosaryShotsTest, solo para capturas, ejecutado al 100 % (4m 39s) y 130 % (1m 27s), ambos correctos. Sin suite general ni teléfono.
- Capturas: `docs/tasks/T-071-shots/rosario/{rosario,coronilla}_{cabecera,lectura}_{dia,noche}_{100,130}.png` (16 PNG, 493×1069 px, al 60 % de 822×1782). Inspeccionadas las 16: lectura V/R, créditos completos, selector y transporte legibles también al 130 %, sin solapamiento del texto con las acciones. La cabecera completa requiere desplazar para llegar al hilo y a la oración; se incluye la vista desplazada de lectura. El contador local de decena se conserva por su significado en la oración, no como otra barra de progreso.
- Observación para el crítico/capa compartida: en la captura de Coronilla inmediatamente tras cambiar de pestaña, permanece la barra compacta con el título del destino Rosario sobre el banner. No se altera el scaffold compartido en este lote. Revisar con la versión de cabecera 2.0.2, posterior a la base de estas capturas (1e768e84). Crítico independiente pendiente antes de integrar.

## 2 · Otras coronillas

- Después de publicar Rosario, merge sin conflictos de origin/CatholicGPT 291402f9 (base de cabecera 2.0.2). Se mantienen los cambios del coordinador.
- Catálogo en AppSheet con grupos opacos AppListGroup, miniaturas de 48 dp, título SemiBold, descripción «cuándo» en subhead sin límite artificial de dos líneas y encabezados title3 con espaciado de sección. Indicador de selección en brand. Se conservan búsqueda común, orden de grupos, «Para hoy» solo si hay sugerencias, IDs, variables, fuentes y textos religiosos.
- La lectura de otra coronilla utiliza la migración vertical del bloque 1 y su hilo propio, con crédito completo. No se modifica el motor del plan ni el catálogo de datos.
- Validación: `:app:assembleDebug` completado correctamente (5m 56s, 39 tareas: 7 ejecutadas y 32 actualizadas). `T071ChapletShotsTest`, exclusivamente capturas, correcto al 100 % (4m 37s) y al 130 % (1m 55s).
- Capturas: `docs/tasks/T-071-shots/otras-coronillas/{catalogo,siete_dolores_cabecera,siete_dolores_lectura}_{dia,noche}_{100,130}.png`: 12 PNG al 60 %, 493×1069 px. Inspeccionadas las 12: título, búsqueda, miniaturas y descripciones completas dentro de las filas visibles; el catálogo continúa por desplazamiento. Sesión sintética de Siete Dolores: paso 13 de 64, segunda de siete cuentas pequeñas, atribución completa, V/R y transporte legibles en ambos tamaños. La cabecera usa ya la base 2.0.2. La barra compacta en lectura sigue identificando el destino Rosario; se conserva el destino y se deja al crítico la observación del bloque 1. No se han probado en teléfono ni ejecutado suites largas.

## Revisión 1 · Rosario y Coronilla (29-nov)

Base del crítico: a472385b. Se leyó T-071-REVIEW y T-071-CRITICA-1 y se incorporó origin/CatholicGPT ed841e04 sin conflictos (merge 974b691a). Catálogo y optionTags aprobados; iconos aprobados con M7. H2 queda expresamente para el coordinador, sin cambios del scaffold por Chaty.

| Punto | Cambio | Commit |
|---|---|---|
| H1 | Imagen 16:9 después de la oración, enlace de detalle bajo título y selector de misterios en el antetítulo. No reiniciar scroll por sección. | 20afb773 |
| M1 | Descontar status bar + 52 + 8 dp al recolocar la oración. | c9a5c735 |
| M2 | AppInlineTitle de la devoción activa, ES/EN/PT. | 571dead7 |
| M3 | Paso N de M informativo (con rango semántico), una sola entrada Opciones. | 39f03989 |
| M4 | Guía como Switch y estado, Aa con nombre accesible, Otras sin lectura del triángulo. | 98fae423 |
| M5 | Guía/Aa/Opciones en caption, iconos 20 dp en textSecondary, área mínima 44 dp. Guía activa con documento relleno. | 350d3f54 |
| M6 | Noche: cuenta actual marfil con anillo fino accent, V/R como texto, un solo relleno de acción. | 96a7bff2 |
| M7 | Libro de Leer con contorno idéntico y 1,75 dp en ambos estados, relleno con canal central; halo cerrado con ry exterior 1,8 y centro 3,6, cabeza en 11. | 142440e7 |
| L | Ancho común V/R medido, remember de medida, crédito footnote, título de oración también en Coronilla, orden de lectura de la tira, recorte de imágenes verticales arriba. | 6ce42195 |

- Shared fixes separados: ba1e617a (enlace opcional del antetítulo de AppDetailHeader, solo Catholic1) y a654b192 (optionDescriptions opcional, compatible con consumidores existentes). Se solicita revisión de ambos por el coordinador; H2 permanece ajeno a estos cambios.
- M7: el límite superior geométrico del halo es y=1,8 (0,2 unidades menos que el margen nominal de 2; se respeta ry=1,8 y centro=3,6 sin que un trazo exterior amplíe el límite). El libro histórico de Guía vuelve a 1,5 dp para no alterar horizontal (L10); Guía vertical usa documento y Leer tiene su propio vector. El halo no toca la cabeza.
- L5 conserva hairline por especificación; L7 se deja el catálogo aprobado, incluyendo la sugerencia «Para hoy» y su pertenencia al grupo. L8 desaparece con el chevron eliminado; L4 resuelto por enlace a la derecha. T-076 asigna los marcadores reales al coordinador; no se simula un marcador en T-071.
- Validación: primer assembleDebug falló únicamente por FontWeight sin calificar en el nuevo antetítulo; corregido en 27e57728. M1 ajustado en 2fca419f para aplicar el límite seguro al entrar en la tarjeta. Segundo :app:assembleDebug correcto (9m 40s, salida 0, 5 tareas ejecutadas, 34 actualizadas). Capturas dirigidas T071RosaryShotsTest y T071IconRevisionShotsTest al 100 % correctas (4m 38s); T071RosaryShotsTest al 130 % correcto (1m 19s). Sin suite general ni teléfono.
- 28 PNG nuevos al 60 %, inspeccionados: `docs/tasks/T-071-shots/revision-1/rosario/` (24, 493×1069 px; cabecera, lectura y arte de Rosario/Coronilla, Día/Noche, 100/130 %) e `iconos/` (4, 493×768 px; dock real con Leer activo/inactivo y fila de Santos, vectores a 24/48 dp). Se verifica el orden oración → pintura, títulos de devoción, etiquetas del transporte, V/R alineadas y cuenta actual marfil con anillo nocturno. Las imágenes de arte llegan hasta el borde inferior de la pintura; el crédito queda fuera de ese encuadre, no se declara comprobado en esta nueva matriz. Las 28 imágenes anteriores son referencia histórica, no evidencia de estas correcciones.
- H2 sigue visible después del desplazamiento programático y del cambio de devoción; queda para el coordinador. L12 adicional (inicio, final, medalla, guía desactivada, audio, 320 dp y EN/PT) no ejecutado en esta entrega; los casos de captura preparados no equivalen a verificación. No se ha verificado TalkBack en dispositivo ni el salto entre decenas de manera interactiva; el crítico revisará el lote.

## 3 · Orar (raíz)

- Un solo AppListGroup para Otras coronillas y Ayúdame a orar, con pozos de icono del catálogo común y las etiquetas de navegación existentes. Espacios de las tarjetas, búsquedas y mosaicos mediante cardGap/sectionGap. Manos en Básicas y corazón en Intenciones, con el color de texto del tema.
- :app:assembleDebug correcto (6m 4s, 39 tareas, 5 ejecutadas). T071OrarShotsTest correcto al 100 % (3m 56s) y 130 % (1m 12s). Cuatro PNG al 60 % (493×1069 px) inspeccionados, en `docs/tasks/T-071-shots/orar/`: `orar_{dia,noche}_{100,130}_411x891.png`. Las dos filas quedan completas y legibles en ambas escalas, los primeros mosaicos visibles al 100 %; al 130 % el mosaico continúa debajo del dock y requiere desplazamiento. El título adaptativo Oraciones/Orar y el dock Mi camino/Ruta son comportamiento preexistente. Sin suite general, teléfono ni verificación interactiva. Crítico pendiente del coordinador.

## Revisión 2 · seguimiento sobre Catholic1 2.2.0

- Nueva rama ext/T-071b y worktree independiente t071b desde origin/CatholicGPT 3aaf74e7 (la entrega anterior e8f3282 está integrada y aprobada con cambios). La corrección H2 y la Virgen grande son del coordinador.
- Básicas: cruz latina de contorno de 1,75 dp, común a mosaico y categoría; las manos juntas quedan reservadas al destino Orar.
- Enlaces de misterio/coronilla con altura mínima 48 dp, peso Medium igual al antetítulo y 8 dp antes del selector. Se conserva la acción real. Etiqueta de acción «Cambiar misterios» localizada ES/EN/PT, sin sustituir el texto visible; ampliación opcional de AppDetailHeader en Shared fix separado.
- Guía mantiene Role.Switch y ToggleableState sin descripción de expansión; Opciones usa la devoción correspondiente. 8 dp de aire sobre el transporte y anillo nocturno de 1,75 dp. Sin cambios en textos ni motor, horizontal o teléfono.
- :app:assembleDebug correcto (4m 1s, 39 tareas: 20 ejecutadas y 19 desde caché). Se conserva el histórico de revisión 1.
- Capturas dirigidas de revisión 2: T071RosaryShotsTest y T071ChapletShotsTest al 100 % (2m 6s) y 130 % (59s); Rosario a 320 dp / 130 % repetido correctamente (1m 51s), último paso (40s), Orar con viewport alto para mostrar Básicas (42s). Todas estas ejecuciones finalizaron con código 0. En la primera pasada a 320 dp, el toque sintético de cambio de pestaña no seleccionó Coronilla; se sustituyó por la acción semántica del segmento y se añadió la aserción de selección, descartando las imágenes erróneas.
- 58 PNG inspeccionados y reducidos al 60 % en `docs/tasks/T-071-shots/revision-2/`: Rosario y Coronilla (40; cabecera, lectura, crédito, último paso; 411×891 y 320×740 dp), otras coronillas (16; cabecera, lectura, crédito y catálogo), Orar (2; 411×1100 dp, 100 %, cruz y manos del dock diferenciadas). Se ve H2 resuelto al cambiar a Coronilla; título compacto de Siete Dolores correcto aunque el espacio compartido lo elide, y a 320 dp Coronilla se abrevia a «Coro…». Créditos completos al desplazar, incluso a 320 dp. Último paso 85/85 con Siguiente desactivado, probado también semánticamente. A 320 dp el selector es desplazable y el triángulo de Otras queda fuera del primer encuadre; los controles inferiores caben y la lectura requiere scroll. No se ha comprobado TalkBack real ni gestos en teléfono; revisión independiente pendiente.

## 4 · Lector de oración

- Vertical: banner de detalle común, título fuera de la pintura; oración y respuesta en AppCard opaca con selección de texto, estilo reading y appReadingMeasure (muestra real de 66 caracteres). Rúbricas en accent y resaltado de narración en sunken. Se mantiene el contenido, las notas y detalles de oración y el horizontal existente.
- AppReadingBar de T-074: Compartir conserva su acción y etiqueta; Escuchar es el único relleno dorado; Aa usa la hoja persistente común. Se mantiene el dock para conservar el recorrido de navegación probado por RetainedNavigationTest; la barra de lectura se sitúa por encima. Slot third libre para T-076, sin marcador simulado.
- :app:assembleDebug correcto (7m 31s, 39 tareas: 5 ejecutadas y 34 actualizadas). T071bReaderShotsTest dirigido a t071prayer: 100 % (3m 39s), 130 % (1m 15s), repetición al 130 % con preferencia de tamaño inicializada (6m 41s), todos código 0.
- Ocho capturas inspeccionadas, al 60 % (493×1069 px), en `docs/tasks/T-071-shots/lector-oracion/`: Padre Nuestro y hoja Texto, Día/Noche, 100/130 %. El selector de tamaño muestra el valor correcto tras ajustar el fixture. Al 130 % la marca de tipografía predeterminada pasa a una segunda línea en la hoja común; no se modifica ese componente compartido. No se ha comprobado reproducción de audio real, teléfono ni suite completa.

## 5 · Día de novena

- En vertical: cabecera de detalle común, título del día y antetítulo de novena; selector de días con selección brand, meditación y oración en tarjeta opaca, medida de lectura compartida y selección de texto. Se conservan el progreso, el texto, las indicaciones, las acciones reales de completar/deshacer y compartir, y la presentación horizontal anterior. La imagen de contenido, cuando existe URL, pasa a una tarjeta 16:9.
- AppReadingBar con Escuchar y Aa; completar el día usa un botón secundario de contorno. Slot third libre para T-076. Sin cambios en datos ni en el motor de novena.
- `:app:assembleDebug`: correcto, 11m 25s (39 tareas, 5 ejecutadas y 34 actualizadas). Primera ejecución de capturas: se obtuvo el Día 1 en tema Día al 100 %, pero el desplazamiento extra al botón de completar bloqueó el worker de Robolectric en espera de inactividad de Espresso. Se interrumpió únicamente ese worker y se retiró el desplazamiento adicional del fixture. No es un fallo de compilación. Repetición de T071bReaderShotsTest (t071novena): 100 % en 3m 30s y 130 % en 1m 11s, ambos código 0.
- Cuatro capturas inspeccionadas, reducidas al 60 % (493×1069 px), en `docs/tasks/T-071-shots/dia-novena/`: Día 1 de Novena a Cristo Rey, Día/Noche al 100/130 %. Lectura, selector de días desplazable y barra inferior visibles. El final y el botón de completar no tienen captura por el bloqueo del fixture; no se ha validado la acción de completar ni audio real en teléfono.

## Revisión 3 · Lectores y T-076

- Buzón actualizado y crítica 3 leídos tras el fetch. Merge de origin/CatholicGPT e87d6380 (Catholic1 2.3.0, T-076 integrado) sin conflictos, a11508ed.
- M1: se elimina el centrado global de las listas de oración y novena. Las hojas se centran explícitamente, con tema, contexto pastoral, selector, intención y botones alineados a la medida de lectura en vertical; el texto mantiene su alineación natural.
- M3: el lector de oración vertical oculta el dock con AppHideTabBar, como novena. RetainedNavigationTest se adapta al contrato: sin dock dentro del lector, volver y cambiar de pestaña desde Orar. Horizontal en pausa.
- L: título «Día N de M», meta «Rezado» si corresponde, Compartir en el start de la barra en vertical, Aa con etiqueta «Texto: tamaño y tipo de letra», meditación por párrafos y medida calculada una vez por lector. Herramientas del Rosario con objetivo de 48 dp y 6 dp adicionales de separación.
- T-076: ReadingBookmarkButton en third de ambas barras, con ReadingReference.Prayer(id) y ReadingReference.Novena(id, día). Sin cambios en almacenamiento ni rutas del coordinador.
- No hay crédito de arte en el modelo Novena (solo imageUrl); no se inventa. Se conserva la tarjeta 16:9 y su fallback. Solicitudes de capa compartida de la crítica 3 (título compacto truncado, check de Texto al 130 %, glifo Pausa para detener) quedan para el coordinador.
- :app:assembleDebug correcto (9m 15s, 39 tareas: 7 ejecutadas y 32 actualizadas, salida 0). T071bReaderShotsTest: t071novena al 100 % (7m 51s) y 130 % (3m 13s), t071novena266 (2m 16s y 1m 22s), t071prayer (1m 13s y 1m 16s): las seis ejecuciones correctas. Acceso directo al día y desplazamiento por índice, sin el bloqueo anterior de performScrollToNode.
- 24 PNG inspeccionados al 60 % en `docs/tasks/T-071-shots/revision-3/`: lector-oracion (8: Padre Nuestro y Texto), dia-novena (16: entrada, final, rezado de Cristo Rey y Chiquinquirá 266, ambos temas y escalas). Chiquinquirá usa viewport alto 411×1800 dp; tema alineado a izquierda, meditación por párrafos e intención visibles. El botón Completar día es de contorno y su pulsación real en el fixture muestra Día 1 rezado y Deshacer día. Compartir, Escuchar, Aa y Marcar visibles sin dock. La tarjeta artística 16:9 muestra el respaldo local en ambos temas al 130 %; al 100 % queda vacía intermitentemente en Robolectric pese a esperar la decodificación. Se conservan esas capturas como evidencia del final y estado rezado, no como prueba de carga de arte. No se atribuye el fallo al teléfono sin verificar. El check de tipografía predeterminada aún salta de línea al 130 %.
- No se ejecutó RetainedNavigationTest por separado ni suite general. El fixture de oración comprueba ausencia del dock; no se probó la persistencia del marcador, TalkBack, audio ni teléfono. Los cambios en Rosario de 48 dp y separación se compilaron, sin nueva captura estrecha en esta revisión.

## 6 · Noche (Completas, Examen y oración tradicional)

- Vertical: banner de detalle común, título fuera de la imagen, hojas AppCard opacas con selección de texto, estilo reading, medida compartida calculada una vez por lector. En Completas se mantienen las partes, el aviso de selección devocional abreviada, el latín optativo y la antífona mariana seleccionable; números de versículo en accent, rúbricas V/R en accent y negrita.
- AppReadingBar fija con Escuchar/Detener real y Texto (Aa), sin dock. Los lectores guiados conservan Anterior/Siguiente, selección de paso, progreso, completar/deshacer y las etiquetas de transporte; al cambiar de paso en vertical se detiene la narración anterior. Selección de paso y latín activo en brand; completar en contorno. Un solo relleno dorado, Escuchar. La acción secundaria de audio de la antífona permanece.
- No se añade un marcador simulado: T-076 define referencias para Biblia, Catecismo, oración individual y día de novena, pero no para las oficinas de Noche. El hueco third permanece disponible. No se modifica data ni se crea un tipo de referencia nuevo.
- Sin rediseñar horizontal ni cambiar textos, recursos, persistencia o capa compartida. :app:assembleDebug correcto (7m 43s, 39 tareas: 5 ejecutadas y 34 actualizadas, salida 0). T071bReaderShotsTest en modo t071night: 100 % (4m 16s) y 130 % (1m 54s), ambos salida 0.
- 12 PNG inspeccionados y reducidos al 60 % (493×1069 px) en `docs/tasks/T-071-shots/noche/`: completas, examen y tradicional, Día/Noche al 100/130 %. Banner común, hojas opacas, rúbricas de la invocación en accent, botón de latín visible, progreso de los lectores guiados y Anterior deshabilitado en el primer paso. Escuchar es el único relleno dorado, la barra fija cabe en las cuatro combinaciones. Al 130 % hay que desplazar para leer la oración completa y alcanzar la acción de completar. En Completas se conserva el aviso abreviado original, cuya primera frase se repite en la meta; se señala esta redundancia y el espacio previo a la invocación para el crítico.
- Las capturas muestran los tres lectores en su estado inicial. No se comprobó visualmente el salmo, el latín desplegado, la antífona, el último paso o la finalización; tampoco se ejecutó navegación entre pasos, audio, TalkBack, pruebas en teléfono, horizontal ni la suite general. La barra común sigue pintando Pausa para Detener, cuestión de capa compartida ya comunicada.

## Revisión 4 · Pulido T-071c

- T-071b aprobado con cambios e integrado por el coordinador en Catholic1 2.4.0. Rama corta ext/T-071c desde origin/CatholicGPT 0f1032b8, con la firma nueva de los marcadores, el glifo Detener y los arreglos de cabecera y Texto ya incorporados.
- M2: centro de AppReadingBar en Examen y Tradicional con etiqueta no interactiva «Paso n de N» localizada en ES/EN/PT y vinculada al paso activo. Se reserva altura adicional de lectura cuando la barra compartida apila el contador; se conservan acciones y tags de transporte.
- L: en Completas vertical, meta nula, 20 dp menos entre el aviso íntegro y la primera parte, sin estado de narración redundante en el contenedor. En los lectores guiados verticales, «Hecho» en vez de «Marcar como hecho»; el estado hecho sigue permitiendo deshacer. Encabezados de las partes, aviso, selector mariano y progreso acotados a sheetWidth en vertical. Novena: BiasAlignment(0f, -0.4f) para la tarjeta 16:9. Horizontal y contenido religioso intactos.
- Por decisión del coordinador, no hay marcador en Noche. No se modifica la capa compartida, datos ni tipos de referencia.
- M1: T071bReaderShotsTest en modo t071revision4, 100 % (2m 20s, 32 tareas: 9 ejecutadas, 1 desde caché, 22 actualizadas) y 130 % (1m 3s, 32 tareas: 1 ejecutada, 31 actualizadas), ambos salida 0. Se abren el latín de la primera parte y el salmo 91; se llega a la antífona con su selector visible. El Examen se completa pulsando Hecho cinco veces en el fixture real y se comprueba el contador de cada paso y la existencia de la tarjeta final. Al avanzar mediante Siguiente se comprueba «Paso 2 de 5» en tableta y 320 dp.
- 64 PNG inspeccionados (incluida revisión comparativa de las cuatro variantes por encuadre) y reducidos al 60 % en `docs/tasks/T-071-shots/revision-4/`: noche (32, 411×1800 dp: completas, latin, salmo, antifona, examen, pasos, examen_completado, tradicional); tableta (16, 800×1280 dp); estrecho (12, 320×740 dp); dia-novena (4, 411×891 dp). En todos los grupos, Día/Noche al 100/130 %. Se ven latín abierto, números de versículo en accent, Salve Regina completa y acción secundaria de audio, lista de pasos, Examen completado 5/5 y Deshacer. La barra muestra el paso activo sin truncar, en una fila a 411 dp y dos a 320 dp; Anterior deshabilitado al inicio y Siguiente al final. En tableta, encabezados de partes y progreso alineados a las hojas; el botón Hecho y la lista siguen usando el ancho general, y se conserva el riel lateral.
- Encuadre de novena: rostro del Ecce Homo visible al 130 % en ambos temas. Al 100 % reaparece la tarjeta vacía en Robolectric; se incluyen esas dos capturas para documentar la incidencia, no como validación del arte. Falta comprobación en teléfono. En desplazamientos programáticos lejanos se observa el botón Atrás flotante sobre texto, ya informado a la capa compartida. En el riel de tableta al 130 % «Mi camino» puede quedar recortado; no se altera el riel en este encargo.
- No se ejecutó la suite general, RetainedNavigationTest, audio real, TalkBack, teléfono ni horizontal. Se deja al coordinador la decisión de cobertura horizontal de RetainedNavigationTest; la firma nueva de marcadores y glifo Detener permanecen intactos.

## Pendientes de entrega

- Revisión 4: :app:assembleDebug correcto (3m 30s, 39 tareas: 20 ejecutadas y 19 desde caché, salida 0). M1 y M2 y menores solicitados resueltos en código y con evidencia visual; encuadre al 130 % comprobado, pendiente de teléfono al 100 %. Entrega de Chaty lista para revisión independiente del coordinador.
