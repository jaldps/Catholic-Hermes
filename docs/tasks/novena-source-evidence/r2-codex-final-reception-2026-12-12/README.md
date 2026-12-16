# Recepción final de Codex y conciliación R2 — 12-XII-2026

Base R2 `ca64b9eb4758bbe7709d53b31e96155f3a160c26`. Entrega A–E `6bb1b99de878ffd82f996cf47dfe4942977fe1ca` de Codex, archivada íntegra en [su expediente](../../novena-codex-r2-final-work/REPORT.md). Coordinador LOT43 P2 `85d3ddd190571361b318363620efbe4c69bb6f5e`; recepción anterior `ff130845d4015eb076a33b59c9a711039e906c5b`. No nueva tarea al Coordinador; el segundo encargo de Codex ya publicado en `e596b90b`.

## Resultados

- Corrección D exacta de dos archivos de producción: dos scrolls independientes limitados al viewport del diálogo horizontal, sin cambiar el comportamiento ordinario de AppSheet. Baseline: dos fallos reales por tres nodos scrollables; final 19/19 en tres clases, assembleDebug. Ambas capturas de diálogo inspeccionadas personalmente, 891×411 y 800×360 con fuente 130% y alias Sanctuary. Tres voces visibles; continuidad del scroll comprobada por prueba.
- C: prueba de Acordaos D10 aprobada sobre la implementación preexistente (1/1), sin crédito ritual nuevo. Corrección previa de callbacks de voz `ca64b9eb`, 29/29, preservada; no repetida.
- B: nueve campos de intención del catálogo, 146/150/234 ES/EN/PT, aceptados tras cotejar cuerpo y descripción. Reversión semántica exacta de todos los demás campos, 3/3 métodos, assembleDebug. Sin modificación de cuerpos, fixture, procedencia ni matriz.
- A/B: [decisiones editoriales y rituales](editorial-decisions.md), [85 indicios conciliados](B-reconciliation.csv); ninguna otra corrección material suficientemente fundada y autorizada en esta entrega. 222 separado para crítica/ratificación; nuevas vías 055 PT/096 ES y testigo histórico 255 D1 examinados sin inventar restituciones.
- E: [índice de 264 entradas](entry-index.csv) regenerado nativamente en PowerShell porque Python no está instalado en este entorno. El original de Codex no se altera. Los deltas 210 y 270 respecto al índice histórico quedan conciliados. [Seis fases y reservas](phase-closeout.md).

## Reproducción y límites

Desde la raíz del checkout R2, ejecutar `VerifyFinalReception.ps1` en PowerShell (si la política local no admite scripts, invocar como scriptblock con Get-Content -Raw -Encoding UTF8, sin modificar la política). Encadena el resultado previo exacto, reconstrucción del índice, reversión de catálogo, hashes de los ocho XML originales, evidencia visual y cuatro blobs de código/prueba de Codex. Los fallos iniciales y ajustes del verificador están en `static-attempts.txt`; no se debilitan expectativas históricas. Los comandos Gradle con mutex Global\CatholicHermesGradle, max-workers=1 y clases explícitas están en los tres registros. No se repiten las compilaciones anteriores.

No se acredita hardware, TalkBack físico, audio audible, revisión independiente, permisos, ratificación, integración oficial ni APK firmada/publicada. El trabajo material identificado en esta recepción queda resuelto o individualizado; no equivale a certificación integral. Se preservan 8 activos protegidos y los 7 cambios ajenos.
