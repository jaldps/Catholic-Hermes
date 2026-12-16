# G1 H1–H3: retorno conservador a familias anteriores (11-12-2026)

Decisión editorial de trabajo propia, no ratificación de publicación: recuperar las formas abreviadas de las familias anteriores, sin incorporar propias modernas ausentes ni sustituirlas por otra novena. Base de la intervención 6068c072. Las alternativas previas permanecen exactamente recuperables en 6068c072:app/src/main/assets/novenas/{096,132,210}.json, con índice y procedencia de ese commit.

| ID/idioma | Testigo | Límite | SHA-256 nuevo |
|---|---|---|---|
| 096 ES | blob anterior 37eede327e6a8a8682cef47322d178b5b6f2976d | nueve propias ausentes; forma salesiana abreviada | 298f25a720fa1b852b868bb07632433b2fce7e8d5d2af75668f6e238cb800e95 |
| 132 PT | blob anterior 10ce43a6c99fda33a3af026e3437b0da5b017a4e | D1 repetido, ocho propias ausentes; forma parroquial | 05c622e175ef9656250dfaab05b95ed852d4dafd2cca5d807ff26420e9706873 |
| 210 PT | blob anterior 4ac92c18cf74a8425231bb7f20073dd8816f9c62 | ocho meditaciones ausentes; serie CNP/Oremus | 0586be11d2b7832e8ab74d315b3bff05365e4c3db47e82753b280839c7e4b5d6 |

Integrate.ps1 y hashes.csv: 81 pares cotejados, 27 pares objetivo iguales a testigo Git, 54 restantes conservados, reversión semántica de campos protegidos. Primer dry run 56599 falló por comparación de notas editoriales objetivo; sin escritura. Corregido dry run 89958 y aplicación 67310, ambos exit 0. Matriz nueve filas modificadas, 792 claves, SHA a6a746f4f275d9ecc6f32279fd9d7e766eee4b1bf1a5931f8cca58b69c610c89. 35 combinaciones de omisión en 16 IDs, 24 excluidas, ninguna certificada integralmente.

Enlaces diarios a edición externa del idioma correspondiente mediante comprobación de nota D1. 096: no expandir automáticamente fórmula ambigua "Avemaría, Dios te Salve". 132 PT: PN/AM/Gloria una vez en párrafo 11; 210 PT: una vez en párrafo 7. Reglas con ancla exacta y rechazo de duplicación. No cambiar contadores de otros idiomas. Contexto doctrinal previo PT preservado. Notas D1 localizadas; D2–9 EN/PT de 096 conservan lenguaje repetitivo de auditoría, ajuste M3 pendiente. Cartaya cierre y lectura M6/L4 y margen p.353 de Vilariño quedan pendientes en alternativas, no en la forma activa. H4/122 requiere propia reutilizable. No se afirma resolución integral G1. Sin cambios 012, 232, 274 activo ni siete activos ajenos. Sin nuevos permisos, sin delegación, sin publicación.

Validación final lote 28: sesión 82328 exit 0, BUILD SUCCESSFUL 9m36s, assembleDebug correcto; XML: 36/36 pruebas dirigidas, diez clases, cero fallos/errores/omitidas, incluida integridad de activos. Excepción secundaria AWT/KSP no impidió compilación ni pruebas. Sin prueba física ni suite general nueva. Checkpoint de cambios 481e1545 publicado en rama de trabajo, no rama oficial.
