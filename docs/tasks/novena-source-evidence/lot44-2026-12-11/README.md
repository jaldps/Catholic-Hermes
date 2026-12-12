# Lote 44 — variantes literales y auditoría de cobertura

Base aaf332356c084433e03d2d9c9fc4e2ae8a2ead3e, rama ext/novena-restoration-r2. No cambios de activos, matriz, fechas, intenciones, IDs, progreso, signing o versión. Siete archivos ajenos permanecen fuera de staging; 012 también excluido.

Ocho pares en siete IDs, 72 jornadas/idioma, 24 huellas normalizadas distintas: 084 ES, 085 EN, 111 ES, 125 EN, 139 EN/PT (nueve cuerpos distintos en cada idioma), 177 PT y 233 EN. 006 EN ya cubierto, no se cuenta de nuevo. Las guardas exigen texto completo revisado y etiquetas únicas consecutivas, no expansión general. Pruebas de audio exacto, contador, identidad por día y rechazo de seis mutaciones en cada jornada; no se modificaron activos. 42799 exit 0, assembleDebug y 40/40 métodos en nueve clases, 5m33s; excepción secundaria AWT/KSP y avisos de compilación no impidieron el éxito. XML y rama comprobados en sesión 3490. Inventario reproducible 88567: 277 pares exactos en tablas, 66 fuera, ocho variantes, cinco reservados (060 ES/EN/PT, 238 EN/PT); 351/356 verificados. Tablas ampliadas: 285 pares/97 IDs/2565 jornadas; cola original lot37: 280/285 (distinta métrica). No certifica otras rúbricas ni integridad textual. [Evidencia](novena-source-evidence/lot44-2026-12-11/README.md). P1 recibido 58ffb453; no se asignan nuevos encargos por decisión del propietario. Seis fases abiertas; revisión independiente, derechos, G2 y prueba física pendientes; no integración oficial ni publicación.

## Reproducción

- GenerateVariantCycles.ps1: ejecutar sin -Apply para comprobar las huellas congeladas (72 filas, 24 cuerpos distintos). No regenerar automáticamente ante discrepancias. Apply original: 74702, dry 79332.
- variant-cycles.csv SHA-256 9db552b5550f0a33761913aca6856bc340f83f475defbd110ac8492bce11b12e.
- NovenaReviewedVariantCycles.kt SHA-256 e692b1aa82ee0e7ebd3fae87dad3a54521541bc1f61c1e79da5dbdeacc823498.
- InventoryRuntimeCoverage.ps1 cruza tablas lot38/40 y variantes con las 71 filas EXACT_CYCLE emitidas por la prueba dirigida, valida ausencia de claves duplicadas y cruza los 285 pares de ritual-queue.csv. Los registros históricos de 200 se complementan con reviewed-cycle-updates.csv del lote41. No se usa una búsqueda de menciones de IDs como evidencia.
- runtime-coverage.csv SHA-256 f910e96273aaaed2735a7a687701bf8217e385c4b13bc959d6ce05cf15cdba61; test-results.csv SHA-256 1197d07c210a6bf1da5c483f39acd896b2b9c6e2ce41f40bf7b4eadd726a338c. Este último recoge timestamp y SHA de cada XML original, no reproduce el XML completo.
- Ejecución original bajo Global\\CatholicHermesGradle: :app:assembleDebug :app:testDebugUnitTest con los nueve filtros de clase de test-results.csv; --console=plain. Recuperada sesión 42799, sin repetir.
- El estado guardado del contador se verifica en unit tests; no se acredita restauración en dispositivo físico. La familia histórica ES de 139 se conserva, no se infiere una Gloria adicional.
- El informe de coordinador P1 confirma que 122 D8 es puntuación y no un corte; 033 y 077 son candidatos no adoptados; 210 tiene reserva expresa de términos CNP. No se da permiso por ausencia de aviso.
