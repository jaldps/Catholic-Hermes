# Corrección editorial y pastoral — candidato Catholic1 2.6.9

**Estado histórico:** la publicación automática de 2.6.9 falló al resolver el plugin Foojay de Gradle en GitHub Actions (run 48458627509). El candidato posterior 2.6.10 y el nuevo criterio de fidelidad del propietario se documentan en [NOVENA-RESTORATION-4-REPORT.md](NOVENA-RESTORATION-4-REPORT.md). En ese candidato se restauran 053, 113, 126 y 139, y se revierte la reformulación de 275 en favor de una nota externa al cuerpo. Los estados de este informe describen exclusivamente el lote de 2.6.9.

Base: 2.6.8 y auditoría de 264 devociones (27 tandas). Decisión del propietario: no condicionar una entrega incremental al cotejo palabra por palabra ni a la confirmación de cada contacto de permisos; preferir ediciones históricas completas identificables y la práctica católica. Los permisos declarados por el propietario no equivalen a inspección de licencias. No se han inventado oraciones particulares ni se ha afirmado una aprobación eclesiástica nueva.

## Cambios efectivos

| Archivo | Intervención |
| --- | --- |
| 002 | ES: erratas del Credo y verbo «veneran» del día 7. Diario de santa Faustina 1209–1229; testigo https://www.faustyna.eu/ES/Novena.html. |
| 078, 097, 098, 173, 208 | Restauración de pasajes omitidos mediante traducción propia del pasaje correspondiente ya conservado en otra lengua de la misma edición del catálogo. No se certifica traducción oficial. |
| 128 | ES: nueve jornadas del impreso mexicano Murguía 1882, facsímil Wellcome/IA b2930037x, ortografía normalizada. EN/PT preservan otra forma breve; rúbricas de repetición preservadas. Ver NOVENA-CORRECTION-P1-B.md. |
| 189 | ES: forma breve de Santa Rita, cuatro grupos completos de Padrenuestro, Avemaría y Gloria, asociados a sus cuatro invocaciones; una petición. |
| 212 | PT: retirada del apéndice inglés intruso, conservado cierre propio. |
| 224 | Ángelus: tres Avemarías completas en ES/EN/PT. |
| 228 | Milicia Angélica: quince Avemarías completas por jornada, ES/EN/PT. |
| 234 | Siete Dolores y Gozos de San José: siete grupos completos de Padrenuestro, Avemaría y Gloria por jornada, ES/EN/PT. |
| 239 | Rosario de 54 días: cinco decenas y oraciones particulares intercaladas; conserva ciclo 27+27 y seis formularios en cada idioma. Las decenas siguen indicadas mediante rúbricas, no se expanden cincuenta Avemarías. |
| 255, 264, 265, 266, 270, 272, 273, 274, 275 | Orden del lector: integrar bloques ya conservados en el cuerpo narrable, sin repetir consideraciones ni tratar rúbricas como intención privada. 264 y 265 siguen siendo selecciones declaradas, no la edición íntegra. 265 conserva referencia bíblica sin incorporar texto nuevo. 275 D1: ajuste editorial explícito del contraste racial injustificado. |
| 143 | Suspensión editorial de la edición de Santa Brígida por atribuciones colectivas contrarias a Catecismo 597–598 y Nostra aetate 4, sin censurar la veneración de la santa. |
| 232 | Retirada del uso activo de la edición de maldiciones ancestrales: Catecismo 405, distinción entre culpa personal y consecuencias familiares, nota CEE 2024. |

143 y 232 preservan ID, metadatos históricos y dayNumbers (9 y 144). Los cuerpos vacíos evitan que la edición rechazada siga accesible desde lector o audio; el progreso previo no se modifica ni borra. Se muestra ficha informativa y se excluyen de actividad/completado. Ver NOVENA-CORRECTION-PASTORAL.md. Esta decisión editorial no constituye juicio canónico sobre todas las devociones o ediciones posibles.

## Alcance comprobado y pendientes reales

Se modificaron 22 cuerpos activos y se suspendieron 2; quedan 264 registros y 3224 jornadas históricas, 262 devociones activas y 3071 jornadas activas. De 9672 campos posibles, 9189 contienen oración (459 vacíos por suspensión, 24 vacíos por los dos textos solo ES). Se cotejaron estáticamente los 264 hashes, correspondencia de dayNumbers, 264 procedencias únicas, cinco registros de índice modificados y 24 registros de procedencia modificados; preservados los demás. Los hashes no garantizan la literalidad de un original.

La auditoría estructural está completa, pero **la corrección textual no es integral**. Siguen abiertas omisiones importantes en 053, 113, 126, 139, 096, 122, 127, 132 y 210 PT, entre otras. No se ha reconstruido una oración perdida de memoria, ni copiado indiscriminadamente ediciones modernas sin identificar. Se conserva la investigación de las ediciones candidatas en los informes P1-A y P1-B. En 113 una edición del beato atribuida a E. Pérez Hermida se sitúa en Palencia 1948 en https://laverdadcatolica9.wordpress.com/2024/10/22/novena-en-honor-al-bienaventurado-martin-de-porres/ (testigo secundario; no certifica la identidad con la revisión posterior a la canonización). En 053 permanece la diferencia entre el devocionario de nueve días y la novena de los martes de Rufino Bombín. No se presentan esas entradas como completas ni se confunde el permiso declarado con la disponibilidad de un original completo.

Quedan asimismo contadores/calendarios especiales 226, 235, 237, otras omisiones documentadas y ediciones o atribuciones no identificadas. El rastreo de contactos y el cotejo exhaustivo no son condición de publicación según el propietario; no se desmarca un defecto confirmado solo por esa decisión. No se declara revisión de voz real o instalación física sin prueba.

## Validación de la entrega

El estado de compilación, pruebas dirigidas, crítica independiente y publicación se registra con resultados efectivamente obtenidos. No se afirma disponibilidad de APK 2.6.9 hasta comprobar su asset oficial.

### Resultado del candidato 427316a9

- Revisión independiente de cuerpos: favorable estática; 22 cuerpos y hashes, contadores y conservación de bloques. Revisión independiente de UI/rutas: favorable estática; suspensión y progreso sin bypass identificado. No son aprobaciones eclesiásticas ni cotejo de facsímiles completo.
- Gradle dirigido: primera ejecución compiló y 12/13 pruebas pasaron; fallo byte-exacto por CRLF del checkout en siete cuerpos sin cambios semánticos. Normalizados localmente según .gitattributes; los 264 hashes coinciden byte por byte.
- Repetición: assembleDebug y 13/13 tests, 0 fallos, 0 errores, BUILD SUCCESSFUL. Test de UI de aviso suspendido ES LUMEN fuente 130% pasó; captura de fixture, sin fondo del contenedor real, no certifica contraste ni variantes PT/EN/día/noche. No instalación física ni voz real probada.
- El propietario autoriza una publicación práctica sin condicionar al cotejo exhaustivo o contactos; permanecen los defectos no resueltos enumerados arriba.

## Lote 60 — corrección y contexto pastoral de 272 (2026-12-12)

Base fcd5005b. Divino Niño Jesús del 20 de Julio: 36 oraciones comunitarias/finales EN/PT traducidas del español local, 14 reflexiones D3–D9 EN/PT reasignadas/traducidas; correcciones puntuales D3/D6/D7 y cuatro notas previas trilingües D4/D5/D8/D9. Recensión EWTN conservada; tres filas de procedencia/matriz y un hash de fixture actualizados sin acreditar permiso ni certificación. Rúbrica final FHG en 27 jornadas con guarda íntegra y Amén escrito preservado. 77620 exit 0: assembleDebug, 31/31 métodos de nueve clases, nueve XML originales, tres marcadores y regresión de lector/nota/restauración. 26223 exit 0: 256 activos, 264 fixture, 792 matriz, cola 18+14, 549/551 ordinarias y 18/18 especiales sin duplicidades. Pistas 161 (facsímil histórico distinto), 189 PT (variante vocacional con cantidades diferentes y PDF no inspeccionable visualmente); ninguna restitución ni cambio de estado documental. [Expediente](novena-source-evidence/lot60-2026-12-12/README.md). Seis fases abiertas; sin hardware, crítica independiente ni integración oficial.
