# T-071 · Catholic1: oraciones y lectores

Rama ext/T-071; worktree independiente t071. Base ext/T-073 80755a5f, actualizada mediante fast-forward a origin/CatholicGPT 1e768e84 según el buzón del 29-nov (~03:00 UTC).

## Previo · T-073 iconos

M3 (halo cerrado), M4 (libro propio simétrico, 1,75 dp y relleno) y BIBLE_VERSIONS en Licencias. Detalle en T-073-REPORT.md. :app:assembleDebug correcto en 8m 49s (salida 0). Revisión visual independiente pendiente. Sin suite larga ni teléfono.

## Orden de entrega

Rosario y Coronilla verticales; otras coronillas; Orar; lector de oración; día de novena; Noche. Biblia y Catecismo quedan fuera del lote. Aún no se entrega ninguna de estas pantallas ni capturas: este commit corresponde solo al requisito previo de iconos del coordinador.

### Shared fix · Etiquetas de segmentos

El segmentado común no permitía asignar un testTag a una opción individual. Se añade el parámetro opcional optionTags al wrapper, a AppKit y a LumenKit (incluida su variante de panel). Los otros consumidores conservan su API y comportamiento. Es necesario para mantener other_chaplets_segment sobre la opción real «Otras ▾», no sobre toda la pista. Commit separado; se validará con Rosario.
