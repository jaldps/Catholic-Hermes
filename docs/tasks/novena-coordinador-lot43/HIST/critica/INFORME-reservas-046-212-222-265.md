# Retirada de reservas editoriales ratificadas (046, 212, 222, 265; y matriz de 127, 132, 210, 215, 238)

Hallazgo (EJECUTADO, leyendo r2): en 046, 212 y 265 las notas lectoras están vacías; la reserva vive solo en la matriz (`estado_trabajo` `*_pendiente_critica`, «Revisión independiente pendiente», «ratificacion … pendientes», «Jose ratificó …»). En 222 el lector ve la etiqueta interna «FIX-1» (campo `editorialNote` y una entrada de `sources`). En 127, 132, 210, 215, 238 la reserva está además en `editorialNote` y `origin`/`history` de provenance (ver informes por ID).

Propuesta concreta:
- Matriz: cambiar `*_pendiente_critica` por `*_critica_independiente_lot43d`; sustituir «Revisión independiente pendiente» por «Crítica independiente LOT43d realizada (propia, no eclesial)»; «Jose ratificó» por «Decisión editorial de Catholic1». NO tocar `derechos_previo`.
- 265: el estado `orden_lector_corregido_pendiente_cotejo_edicion` es reserva de FUENTE, no editorial; se mantiene. Solo se retira el nombre propio.
- 222: quitar «FIX-1 3b05d579; NOVENA-TRANSLATIONS-HERMES.md» de la lista visible de fuentes y de las notas; el hash queda en expediente.
- Autorización editorial no es derecho: ninguna fila declara licencia. Revisión propia, sin aprobación eclesial.

| id | día | idioma | campo | clase |
|---|---|---|---|---|
| 222 | 1-9 | es | editorialNote | R |
| 222 | 1-9 | en | editorialNote | R |
| 222 | 1-9 | pt | editorialNote | R |
| 222 | provenance | es | sources[última entrada] | B/R |
| 046 | matriz | es | NOVENA-PHASE2-SOURCE-MATRIX.csv: estado_trabajo | accion_siguiente | R (retirada de reserva editori |
| 046 | matriz | pt | NOVENA-PHASE2-SOURCE-MATRIX.csv: estado_trabajo | accion_siguiente | R (retirada de reserva editori |
| 212 | matriz | es | NOVENA-PHASE2-SOURCE-MATRIX.csv: estado_trabajo | accion_siguiente | R (retirada de reserva editori |
| 212 | matriz | en | NOVENA-PHASE2-SOURCE-MATRIX.csv: estado_trabajo | accion_siguiente | R (retirada de reserva editori |
| 212 | matriz | pt | NOVENA-PHASE2-SOURCE-MATRIX.csv: estado_trabajo | accion_siguiente | R (retirada de reserva editori |
| 222 | matriz | en | NOVENA-PHASE2-SOURCE-MATRIX.csv: estado_trabajo | accion_siguiente | R (retirada de reserva editori |
| 222 | matriz | pt | NOVENA-PHASE2-SOURCE-MATRIX.csv: estado_trabajo | accion_siguiente | R (retirada de reserva editori |
| 265 | matriz | es | NOVENA-PHASE2-SOURCE-MATRIX.csv: estado_trabajo | accion_siguiente | R (retirada de reserva editori |
| 265 | matriz | en | NOVENA-PHASE2-SOURCE-MATRIX.csv: estado_trabajo | accion_siguiente | R (retirada de reserva editori |
| 265 | matriz | pt | NOVENA-PHASE2-SOURCE-MATRIX.csv: estado_trabajo | accion_siguiente | R (retirada de reserva editori |
