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

## Pendientes de entrega

- Orar raíz, lector de oración, día de novena y Noche: pendientes de compilar, capturar y publicar. No forman parte de la entrega de coronillas.
