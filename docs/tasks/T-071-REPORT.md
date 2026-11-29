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
- Validación: :app:assembleDebug correcto en 6m 33s (salida 0, 5 tareas ejecutadas, 34 actualizadas). Capturas específicas preparadas en T071RosaryShotsTest; todavía no generadas ni revisadas. Crítico pendiente antes de integración.
