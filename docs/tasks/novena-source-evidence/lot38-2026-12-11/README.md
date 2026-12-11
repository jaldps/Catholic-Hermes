# Lote 38 — cierres rituales revisados (11-12-2026)

Base 611f2bb0; encargo separado al coordinador 329f041e (176/178/200), recepción pendiente. Rama ext/novena-restoration-r2, sin integración oficial.

De las 285 filas de la cola del lote 37, se revisan las 170 estables de 59 IDs: nueve cuerpos normalizados iguales por idioma, tres etiquetas consecutivas únicas, posición, apertura y cierre, invocación posterior cuando existe, ancla precedente y ausencia de fórmulas desarrolladas o instrucciones adicionales que alteren el ciclo. Las coincidencias de nombres en prosa y el verso de 044 EN no constituyen otra recitación. Siete pares ID/idioma de esos IDs no habilitados. Ningún activo cambia.

`GenerateReviewedClosings.ps1`: ensayo 59092 y aplicación 72822, exit 0. Verifica SHA de cola y activos, excluye IDs ya tratados y protegidos, genera tabla explícita ID/idioma/posición/huella SHA-256 del cuerpo normalizado. El contador valida la tabla; la narración utiliza el bloque validado y desarrolla solamente un PN/AM/Gloria. Una edición de oración diferente, incluso una errata corregida, exige revisión de huella: decisión conservadora de implementación, no heurística global. Las reglas anteriores y la identidad de contador se conservan.

- `reviewed-closings.csv`: 170 pares, SHA 481a06d467ca13ec299c04c05f2660ef8103b9c2317ac04672e7f2de05f803a8.
- `ritual-queue-residual.csv`: 115 pares / 44 IDs, SHA 622508251c35f7640326c32f38abeb6fff2f6ac182444f4225373e43e0eaba62. 113 otros contextos y dos parciales/no nueve días. Resta exacta de la cola anterior por par, no inventario exhaustivo: todavía faltan variantes de IDs tratados y otras rúbricas.
- Verificación estática 65907 exit 0: 256 activos no excluidos, 264 fixture, 792 filas de matriz; 0 certificados y 0 permisos individuales inspeccionados. Matriz intacta 785c2ed908819afee2d45ec837be927257ca07ee09886cd5cd9df1a2ed7ddd8f. Cola textual sin cambios (23 omisiones + 14 enlaces).

Gradle 36918 exit 0, BUILD SUCCESSFUL in 2m48s, assembleDebug y 24/24 pruebas en siete clases: NovenaAssetIntegrityTest 1, NovenaClosingCycleLot37Test 2, NovenaCommonRestorationTest 2, NovenaNarrationTest 7, NovenaPrayerCountersTest 9, NovenaReviewedClosingCyclesTest 1, NovenaSuyapaEditionTest 2. XML 63498, cero fallos/errores/omitidas. El test nuevo recorre 1530 jornadas/idioma, comprueba secuencia completa de audio, recitación única, contador, rechazo de alteraciones y 63 jornadas de idiomas no habilitados; no equivale a 1530 métodos JUnit. No prueba física, captura nueva, suite general ni release.

Pendientes: otros contextos, variantes de IDs cubiertos y resto de rúbricas; seis fallos horizontales G2 sin resolver. No se cambia la estimación global provisional de 68% ni se cierra fase alguna.
