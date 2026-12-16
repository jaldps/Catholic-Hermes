# Lote 49 — atribuciones, rúbricas y contexto pastoral (2026-12-11)

Base sincronizada: dc48ebd642a38757f5963fa0c2bce56de02d69ff; rama ext/novena-restoration-r2.
No se modifica la rama oficial ni se delega trabajo.

## Implementación y alcance

- 093 ES/EN/PT: nueve días por idioma; referencia bibliográfica del párrafo 8 excluida únicamente de la narración mediante huella exacta. El crédito impreso, el cuerpo y el ciclo ya existente se conservan.
- 266 ES/EN/PT: nueve días por idioma; atribución de 1986 en D1–8 y México 1979 en D9; tres Avemarías, conservando la indicación restante de gozos y oración final. 54 huellas entre 093 y 266, sin sumar 093 como nuevo ciclo.
- 128 ES: tres Padrenuestros seguidos de tres Avemarías según rúbrica; no se añade Gloria. 003 PT, 014 ES, 035 PT y 192 EN/PT: cinco reglas previas consolidadas con guardas completas del cuerpo, no nuevos ciclos.
- 139 EN/PT: contexto diario previo a la oración (intercesión en Cristo, confianza sin garantía de perdón/salvación/beneficio, conversión, sacramentos y responsabilidad; presentación de María como tradición). Se mantienen notas ES y enlace histórico de D1; las 27 combinaciones de cuerpos, meditaciones e intenciones permanecen idénticas.
- 082/099 ES: cuantificador compartido ambiguo; no se infiere distribución u orden. 238, 103, 096 y San Benito PT siguen reservados. Los casos fuera del inventario no se cuentan como cobertura ni como parte de su denominador.
- Pruebas positivas y negativas de cuerpo/posición/idioma/ID, duplicación, narración, contador manual, límites, restauración y día. Contrato Catholic1: única identidad seleccionable y alias históricos convergentes, sin cambios de navegación de producción.

## Evidencia ejecutada

| Sesión | Resultado | Alcance |
|---|---|---|
| 83582 | exit 0, 2m45s, 26/26 | assembleDebug y siete clases; seis marcadores de atribución/rúbrica |
| 40920 | exit 0, 3m27s, 36/36 | assembleDebug final y once clases; doce marcadores |
| 80062 | exit 0, 2m02s, 6/6 | identidad, restauración UI, intención/progreso, backup, índice y Rosario horizontal |

Todos los Gradle bajo Global\CatholicHermesGradle, filtros dirigidos, sin suite general. Los CSV conservan resultados y marcadores de los XML antes de sobrescribirlos. No son 68 métodos distintos: hay regresiones repetidas. 49412 falló al interpretar comillas tipográficas en PowerShell; corregido con códigos de caracteres (8055). 41475 falló por un separador de línea incorrecto en el script de comprobación; corregido (4739). No hubo fallo JUnit en estas tres ejecuciones.

Capturas locales app/build/screenshots/novena-r2: chiquinquira-d9-counter-es-130.png (d643ad8b8480e212479cd9699e4f3ab1eed80e809bec51faf23f7df9c842f224) muestra contador 2/3, acción, deshacer y gozos; chiquinquira-d9-attribution-es-130.png (72d776389184fe4c5ea567dedee5cb780e6aa0c2f9b36001a3dcd5c85a2010a0) muestra crédito parcialmente recortado arriba tras corregir desplazamiento; su presencia se acredita también semánticamente. anne-note-pt-130.png (bd99318e7922444f40f456ac89d3d553140466125cda5c80617ccc371a356ed7) muestra contexto separado y legible, con continuación desplazable. No equivalen a prueba física ni crítica independiente.

## Inventario e integridad

408/410 combinaciones del inventario limitado: 346 exactas, 8 variantes literales, 45 agrupadas, 4 expansiones nuevas, 5 reglas legacy con guardas reforzadas; 2 reservadas. Base 399/401; 81 jornadas incorporadas al inventario, más 27 casos bibliográficos sin doble cómputo. 108 huellas exactas de cuerpo revisadas. runtime-coverage.csv SHA256 6192def4caccac9a2787b1daf3b75ddc149774db44ad36901d88e9f5e51f8cee.

Verificación: 256 activos no excluidos, 264 entradas de fixture, 792 filas de matriz, 27 filas de Santa Ana preservadas. Ninguna acreditación individual de permiso ni certificación integral nueva. Matriz SHA256 75133c9d77b9f6afcd206e99ebc0f5e1372dc5f97ca4dceced240f82995d0c9f. Cola 18 omisiones +14 enlaces, sin cierre ficticio; acciones-32.csv SHA256 082944882f0504a77b3446ed3fe063a21f698a4a5d2e237cf4c9da5fb27e6f55.

## Fuentes y límites de adopción

122: transcripción secundaria HTML del folleto Manila 2012 (https://pdfcoffee.com/novena-pedro-calungsod-pdf-free.html), no facsímil: atribuye su traducción inglesa a Ildebrando Jesus Alino Leyson, D5 tema paz, D8 punto y variante «your joy». No atribuir por ello la traducción local ni corregir por conjetura. El testigo de la basílica presenta coma y «our joy». Pista de álbum de canonización ISBN 9789715390385, no inspeccionado.
033 D4: catálogo archivístico Notre Dame https://archivesspace.library.nd.edu/repositories/2/top_containers/59223 (Larkin 1997), catálogo https://cbi.pcpbooks.net/books.php (1956/1960); no pasaje inspeccionado ni permiso.
189 EN D8: https://www.casciahall.com/list-detail?pk=163370 corrobora petición; D2 https://www.casciahall.com/list-detail?pk=163079 presenta adaptación; no adopción integral ni derechos.
195 EN: https://www.ccjc3.org/all-about-the-st-therese-novena-prayer/ distingue oración festiva; archivo carmelita de bula de 1925 menciona novena sin fórmula. No identifica edición exacta ni permiso. Los expedientes de lotes 41/43 y 48 siguen vigentes. No se ha copiado nuevo texto devocional de estas fuentes. 127 ES/EN revisado en lote 48, sin reabrir sin nueva evidencia. 210 PT y otros bloqueos se mantienen.

## Reproducción

Desde la base indicada, inspeccionar los scripts GenerateEditorialRituals.ps1, GenerateCountedRubrics.ps1, ContextAnne.ps1 y UpdateWitnessRegister.ps1: ejecutar primero en modo comprobación y después con -Apply según su interfaz, en ese orden. VerifyFinalAssets.ps1 verifica el estado final. BuildRuntimeCoverage.ps1 usa los CSV de ejecución preservados, con hashes congelados y rechazo de duplicados. Consultar los CSV para resultados de clases y sesiones. No ejecutar los scripts de aplicación sobre otro estado sin revisar sus precondiciones.

Pendientes: acceso legítimo a fuentes completas, permisos documentados, cotejos restantes y rúbricas ambiguas, crítica pastoral y visual independiente, prueba física autorizada, integración oficial/versionado/firma/publicación por responsables. No se declara ninguna fase cerrada.
