# R2 — Recotejo documental de D05/D16/D17

Fecha 12-XII-2026. Base `9e235bdc453480dcb474db6827caacd25f64a0da`. Recotejo material contra huellas de testigos (no nueva certificación de edición ni adquisición de derechos). Se conserva el original de la matriz en Git.

## Resultados

- Recuperados de audit-staging dos CSV diarios originales de worker6, junto a sus scripts originales; 108 jornadas de 12 pares. No se atribuyen al Coordinador. Los scripts se archivan, no se vuelven a ejecutar desde su nueva ruta. Sus hashes se fijan en ReconcileWitnesses.ps1; el registro original normalizaba solo espacios, no NFC.
- 213 EN: consulta directa de página testigo, URL canónica, idioma y secuencia D1–D9 validados, nueve hashes; igualdad con cuerpo previo a la expansión de fórmulas. Se archiva observación, no se incorpora el texto de la página.
- D16: 45 jornadas de 5 pares, cotejadas con all-days.csv original; NFC y espacios. En 060 ES/EN/PT se reinserta en memoria la atribución exacta en el lugar anterior (27 cuerpos), que permanece en nota separada; en 192 ES se revierten las dos correcciones del lote 63; en 199 EN las dos correcciones de los nueve días.
- Total: 162 jornadas-idioma de 18 pares. Las 162 coinciden al reconstruir el texto previo. 33 cuerpos actuales coinciden directamente (003 ES/EN 18, 037 EN 8, 192 ES 7); 129 diferencias locales se revierten exactamente, sin introducir ni quitar ninguna palabra en el activo. En 90 jornadas de 096 EN/PT, 132 ES/EN, 047 ES/PT, 054 ES/PT, 154 EN y 213 EN se acreditó el desarrollo de fórmulas comunes (10 pares × 9), y los demás cambios corresponden a atribución, errata de 037 y las correcciones del lote 63. No se vuelve a contar ninguna como nueva cobertura ritual.
- 18 filas de matriz ajustadas; en 16 se reemplaza la etiqueta de exactitud vigente por `cotejo_testigo_moderno_diferencias_locales_documentadas_pendiente_derechos`. En las dos de 003 se conserva exactitud. El historial de acción conserva P2 y se añade resultado efectivo. Permisos, certificación, hallazgo, origen, fuentes, hashes de activos y otros campos intactos.
- D08 y D20 no se convierten en igualdades integrales: cuatro variantes reservadas y dos restauraciones parciales de 055/195 ES, nueve propias ausentes en cada una. Los 18+14 impedimentos documentales siguen intactos.

## Reproducción

Desde la raíz de R2, cargar UTF-8 y ejecutar ReconcileWitnesses.ps1 -Verify (reconstrucción de 18 filas y dos CSV) y VerifyDocumentaryReconciliation.ps1 (cadena y alcance). La consulta de 213 fue realizada en sesión 23855; el registro permite reproducir la comparación local sin volver a descargar la fuente. Los registros recuperados se conservan byte por byte. ReconcileWitnesses.ps1 -Apply solo desde base exacta, staging vacío, y sin salida previa. La matriz es el único fichero operativo modificado; los cuerpos, fixture, procedencia, código y pruebas quedan idénticos, por lo que no se lanza Gradle. Se conserva el verificador anterior ejecutado en la base en verify-prior.txt.

## Límites

Intercede es testigo moderno, potencialmente origen común, no prueba independiente de fidelidad histórica. No se adquieren derechos por igualdad. No se interviene en ocho activos excluidos, flags, siete modificaciones ajenas, 212/215/046, 232 o 238 EN/PT. No se resuelven por este recotejo las discrepancias lingüísticas generales, la crítica competente, la validación física ni el cierre de seis fases.
