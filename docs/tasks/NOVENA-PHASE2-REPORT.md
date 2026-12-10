# Catholic1 · Fase 2 — fuentes e integridad, lote 01

**Inicio autorizado por Jose, 10-12-2026.** Fase 2 abierta en la copia de trabajo `ext/novena-restoration-r2`; HEAD `a505a219`. La Fase 1 sigue abierta para revisión, validación y las restauraciones pendientes. No se repite la auditoría de 264 entradas ni se declara aprobado el lote R2. No se cambia la rama oficial ni se publica una APK.

## 1. Inventario operativo

`NOVENA-PHASE2-SOURCE-MATRIX.csv` registra 792 combinaciones ID/idioma, incluidos los dos formularios suspendidos y las cuatro combinaciones sin texto (277/278 EN/PT). La matriz une el inventario actual y los dos trackers históricos, sin sobrescribirlos. Incluye jornadas, textos no vacíos/distintos, hallazgo, testigos de auditoría, procedencia actualmente registrada, derechos/permiso documental previamente registrados, SHA-256 y acción siguiente. Las prioridades son orientativas, derivadas de los hallazgos existentes, no una nueva evaluación de la gravedad o de la fidelidad de cada idioma. El campo `verificado_integral` es `no_certificado` en toda la matriz; ni los hashes ni la existencia de una fuente acreditan por sí solos integridad textual.

| Estado de trabajo | Combinaciones ID/idioma |
| --- | ---: |
| Pendiente cotejo de fuente | 690 |
| Corrección previa; revisar alcance | 63 |
| Restauración previa con límites documentados | 15 |
| Candidatos R2 pendientes de aprobación | 6 |
| Calungsod: enlace a fuente completa, texto local abreviado | 3 |
| Atocha: testigo histórico, transcripción pendiente | 3 |
| Suspendidas (143/232) | 6 |
| Sin texto (277/278 EN/PT) | 4 |
| Omisión restaurada localmente, pendiente de revisión (047/054 EN) | 2 |
| Total | 792 |

## 2. Recuperación de procedencia: defecto transversal

Se comprobó que 28 fichas de los archivos `provenance/*.json` contenían objetos `{"Length":N}` en lugar de cadenas en `sources`. El patrón corresponde a la serialización PowerShell de valores envueltos por `Select-Object -Unique` en los scripts antiguos de integración. Moshi esperaba cadenas: un registro incompatible podía hacer que `loadProvenance` omitiera toda una colección. Esto explica un riesgo real de fichas de procedencia ausentes y es compatible con el NPE observado en la prueba de Calungsod del turno anterior (el resto de aquella ronda había pasado; no se considera revalidada).

Se reconstruyeron las 110 referencias de las 28 fichas a partir de `d4d433b8` y las adiciones literales conservadas en `Integrate-CorrectionProvenance.ps1`, `Integrate-RestoredNovenas.ps1` y los candidatos previos de suspensión. Se exigió coincidencia exacta de cantidad, orden y longitud de cada referencia con los objetos corruptos. Se conservaron todos los demás campos de cada registro, incluidas las decisiones pastorales de suspensión. Se preservaron también las nuevas referencias R2. `NOVENA-PHASE2-PROVENANCE-RECOVERY.csv` documenta cada ficha recuperada, archivo, número de referencias y longitudes comprobadas. No se utilizaron longitudes como único mecanismo de reconstrucción: los textos provienen de esos materiales históricos. No se realizó una nueva verificación web de todas las referencias.

## 3. Primeras dos restauraciones de omisiones

| ID | Corrección | Evidencia |
| --- | --- | --- |
| 047 — San Alberto Magno | EN D1–D9: restituida la súplica mariana entre el ruego por los estudios y el uso del conocimiento al servicio de Dios. | Texto equivalente conservado en ES/PT locales; NOVENA-AUDIT-TANDA-07.md, §047; publicación de referencia CatholicNovenaApp. |
| 054 — San Antonio María Claret | EN D1–D9: restituida la súplica de intercesión y el lugar de intención antes de la petición condicionada a la voluntad de Dios. | Texto equivalente conservado en ES/PT locales; NOVENA-AUDIT-TANDA-07.md, §054; publicación de referencia Missionary Society of St. Columban. |

Ambas son traducciones propias de pasajes ya presentes en la edición paralela local, no transcripciones nuevas de una edición moderna externa. En cada día se mantienen los textos ES/PT, día e identificador, el resto de EN, el orden y el único marcador de petición. `prayer` y `meditation` ingleses se actualizan juntos. D1 lleva nota editorial en EN y enlace al testigo de publicación. No se presenta ninguna como traducción oficial ni como cotejo integral. Los hashes actualizados corresponden a los dos archivos. Se conserva el carácter común de estas novenas; no se inventan particulares.

## 4. Validación y pendientes

Comprobación estática: 264 IDs únicos de índice y procedencia, 264 fuentes no vacías de tipo correcto por ficha (cada ficha contiene una o varias cadenas), 3224 jornadas con identidad exacta respecto al índice, 264 SHA-256 coincidentes por bytes sin normalización en esta ejecución, 792 filas únicas en la matriz. Se verificaron las 18 oraciones EN modificadas, sus 18 campos de meditación correspondientes y la invariancia de los textos ES/PT. Se reforzó `NovenaProvenanceTest` para exigir carga real de cada ficha y tipos correctos de fuentes, evitando que una comprobación de IDs crudos oculte un fallo de carga; se añadió `NovenaPhase2OmissionsTest` para las dos restauraciones. Pruebas Android y revisión independiente de esta entrega pendientes; no se afirma que hayan pasado.

Siguientes lotes: priorizar omisiones comunes confirmadas (062 histórico; 077/111/158/161/168/174/176/178/185/202/204 y demás hallazgos de la matriz), después los testigos históricos y equivalencias de 072/277/278; distinguir falta de traducción de variante legítima. Resolver por pasaje y edición, sin fabricar oraciones ni reabrir automáticamente las restauraciones anteriores. 122 y 215 permanecen pendientes de restauración; los candidatos 096/127/132/210 necesitan revisión y coordinación R2. El lote nuevo no supone cierre de Fase 1 ni de Fase 2. Se mantiene el índice staged previo de Calungsod, sin mezclarlo con un commit nuevo. Los cambios y documentos de este turno están locales, sin push, sin APK ni modificación de versión.

## Lote 02 — omisiones comunes trilingües

| ID | Intervención | Testigo y alcance |
| --- | --- | --- |
| 062 | Párrafo de intercesión y lugar de petición restablecidos antes de «Tú eres, oh gran San Carlos» y equivalentes EN/PT. | [The Ursuline Manual, 1851, pp. 536–538](https://manualistpress.com/novenas/a-novena-to-st-charles-borromeo-ursuline-manual-1851/), transcripción del impreso histórico. EN con puntuación normalizada; traducciones propias ES/PT. Se conserva la forma breve del catálogo, sin incorporar la letanía de la edición extensa. |
| 111 | Invocación inicial recuperada en ES/EN/PT; se desarrollan las respuestas ya indicadas por asteriscos en ES/EN. PT conserva sus respuestas. | [CatholicNovenaApp, St Louis King of France Novena](https://catholicnovenaapp.com/novenas/st-louis-king-of-france-novena/), testigo de la forma adaptada, no la versión franciscana de otra edición. Autor original desconocido. |
| 185 | Versículo de intercesión inmediatamente antes de la respuesta de la letanía, en ES/EN/PT. | [Catholic Culture, Litany of Saint Mary Magdalene](https://www.catholicculture.org/culture/liturgicalyear/prayers/view.cfm?id=1095) y [CatholicNovenaApp](https://catholicnovenaapp.com/novenas/st-mary-magdalene-novena/). Se conserva la compilación local; no se pretende restablecer otra letanía histórica completa. |

Las tres reparaciones afectan 81 campos prayer (27 por novena) y sus respectivos campos meditation. Se mantienen los 27 días, IDs y resto del formulario, con notas y fuentes fuera del cuerpo. Los dos lotes suman 99 campos prayer corregidos en cinco novenas. No se acredita cotejo integral de ninguna de ellas. La edición española de 077 y las demás omisiones comunes quedan pendientes de localizar un pasaje exacto recuperable, sin mezclar familias ni completar por memoria.

Validación estática de lote 02: 264 hashes exactos, 264 IDs únicos de procedencia, fuentes de tipo cadena no vacías, 792 filas de matriz. 11 combinaciones novena/idioma ya tienen omisiones restauradas localmente pendientes de crítica. Se añadieron tres pruebas dirigidas a `NovenaPhase2OmissionsTest`. La validación Android acumulada se inició con el lock; el resultado se registra separadamente al concluir. La rama y el índice staged anterior no se han alterado mediante commit o push. La revisión independiente no se pudo iniciar en este intento por transferencia de sesión del conector (`PRIME_TRANSFER_IN_PROGRESS`); queda pendiente.

## Continuación — validación de lotes 01–02 y cotejo de fuentes (10-12-2026)

Se recuperó la sesión Gradle 57059, exit code 0, BUILD SUCCESSFUL (3m 57s). Los XML de testDebugUnitTest fechados localmente a las 14:49:20 del 10-12-2026 registran 14 pruebas sin fallos ni errores: NovenaAssetIntegrityTest (1), NovenaCalungsodSourceTest (1), NovenaCatalogLoadingTest (2), NovenaPhase2OmissionsTest (5), NovenaProvenanceTest (3), NovenaR2AlternativeTest (2). Queda comprobada la carga de procedencia por Moshi y resuelto el fallo previo de Calungsod en esta ronda. No incluye la nueva ronda UI ni certifica fidelidad integral.

Cotejo directo de los pasajes y de las referencias previamente citadas:

- 047: CatholicNovenaApp, D1, contiene la súplica mariana en la misma posición; la restauración EN es traducción del paralelo local ES/PT, no copia literal de la traducción del sitio.
- 054: [CatholicNovenaApp, D1](https://catholicnovenaapp.com/novenas/st-anthony-mary-claret-novena/) confirma la omisión y el lugar de intención. La publicación de Columban es testigo de una fórmula relacionada, no idéntica a toda la forma local ni fuente de la traducción propia.
- 062: Manualist Press, D1 y ficha de fuente, confirma la intercesión entre la descripción de la vida de San Carlos y el párrafo «Thou art, O great St. Charles!». Declara The Ursuline Manual, E. Dunigan and Brother, 1851, pp. 536–538, y remite a las hojas 550–552 de Internet Archive. La reposición conserva el sentido y orden, con puntuación modernizada; la forma EN local conserva tratamientos históricos y modernos preexistentes. Se conserva el formulario abreviado, no se afirma cotejo facsimilar integral.
- 111: CatholicNovenaApp, D1, confirma literalmente la invocación inicial antes de «Obtain for me the grace». El desarrollo de respuestas de la letanía es intervención funcional a partir de la propia rúbrica local.
- 185: Catholic Culture (id=1095) y CatholicNovenaApp, D1, atestiguan el versículo y la respuesta en el orden restaurado. El segundo testigo coincide también en la puntuación de la versión EN local. No se acredita aquí la edición histórica completa de la letanía.

## Lote 03 — cuatro omisiones puntuales

| ID | Intervención | Testigo, alcance y límites |
| --- | --- | --- |
| 158 | Invocación a Madre Cabrini ante la frase subordinada de la súplica final, en ES/EN/PT. | [CatholicNovenaApp](https://catholicnovenaapp.com/novenas/st-frances-xavier-cabrini-novena/), D1, y [St. Emily Parish](https://www.stemily.org/st-frances-xavier-cabrini-novena), fórmula concordante. No atribuir autoría ni edición original no identificada. |
| 168 | Petición de intercesión ante el Señor antes de la intención existente, en ES/EN/PT. | [CatholicNovenaApp](https://catholicnovenaapp.com/novenas/st-elizabeth-of-the-trinity-novena/), D1, y [Carmelite Quotes](https://carmelitequotes.blog/2025/10/31/sabethnov25/), fórmula concordante. No atribuir la oración a Santa Isabel. |
| 174 | Petición antes del marcador, conservando la condición de la voluntad divina, en ES/EN/PT. | [CatholicNovenaApp](https://catholicnovenaapp.com/novenas/st-juliana-falconieri-novena/), D1. Nota separada distingue tradición devocional eucarística. Autor/edición no identificados. |
| 204 | ES: súplica final antes de la colecta, con ortografía modernizada. EN/PT: petición explícita y marcador antes del Amén de la oración breve. | [ES](https://catholicnovenaapp.com/es/novenas/novena-al-apostol-santiago-el-mayor/), [EN](https://catholicnovenaapp.com/novenas/st-james-the-greater-novena/) y [PT](https://catholicnovenaapp.com/pt/novenas/novena-a-sao-tiago-maior/), D1. Catholic.net atestigua la forma ES abreviada; el Monasterio del Socorro atestigua una familia extensa con nueve propias, no importadas. Church of Saint James, Basking Ridge, atestigua la oración breve EN sin la petición añadida por el formulario de novena. No mezclar familias. |

Se recuperan únicamente las fórmulas devocionales breves omitidas y se conservan los formularios existentes. ES/PT de 158/168/174 son traducciones propias; se consultaron los testigos indicados, sin reproducir sus materiales extensos. No se afirma verificación documental individual de permisos de las compilaciones ni traducciones. Las cuatro novenas tienen 9 jornadas y tres textos comunes repetidos legítimamente. Se modificaron 108 campos prayer y sus 108 campos meditation equivalentes. D1 lleva notas y fuente separadas; los identificadores y números de día permanecen. Se añadió cobertura focalizada de invocaciones, orden, intención y continuidad de las dos familias de 204. La matriz refleja 23 combinaciones novena/idioma de nueve novenas con omisión restaurada localmente pendiente de crítica (207 campos prayer acumulados); 669 combinaciones pendientes de cotejo, no equivalentes a 669 novenas.

Validación estática posterior: 264 SHA-256 exactos, 264 IDs únicos de procedencia, fuentes no vacías de tipo cadena, 792 filas de matriz, git diff --check y git diff --cached --check sin errores (advertencias de finales de línea). La ronda Gradle nueva se inició después de añadir cobertura de este lote y de 127/210. Resultado pendiente al escribir esta sección. La revisión independiente de 062/111/185 y los siguientes casos fue solicitada de nuevo; el conector informó inicialmente fallos de reactivación de workers, y no se da por obtenida una crítica hasta recibirla. Se mantienen pendientes 077, 161, 176, 178 y 202, así como los demás casos del inventario. Sin commit, push, nueva versión ni APK en esta continuación.

### Omisiones siguientes: fuentes identificadas sin insertar textos extensos

El informe del agente en audit-staging/phase2-omissions-worker3/REPORT.md localizó testigos y anclas exactas de las cinco omisiones restantes de esta ronda. No se halló paralelo local que conserve los pasajes. No se altera el cuerpo por conjetura.

- **077 ES:** [texto de la primera oración a San Gabriel](https://diosnosemuda.com/texto-de-la-primera-oracion-a-san-gabriel-arcangel/), publicación del sitio de Mons. Osvaldo D. Santagada, 7-4-2022. Identifica a Santagada como compositor, una adición del cardenal Antonio Quarracino y la aprobación de la oración (no de toda la novena) del 8-8-1993. Cierre omitido tras «obedientes a nuestro Buen Pastor», antes de «Invocaciones finales». El sitio reserva derechos; no se ha comprobado el alcance de la autorización particular declarada por Jose. No mezclar EN/PT ni presentar como recuperadas las lecturas de la familia extensa.
- **202 ES/EN/PT:** [Letanía de Santo Tomás Moro, p. 1](https://thomasmorestudies.org/wp-content/uploads/2020/08/More_Litany.pdf), verificada visualmente. Copyright expreso Catholic Diocese of Wilmington. La conclusión omitida pide intercesión por responsables públicos y defensa de la dignidad de la vida humana, seguida de la conclusión en Cristo. La letanía original incluye además una primera invocación ausente de la compilación local. No se ha comprobado el alcance de permiso específico. No se inserta ni se presenta como restaurada.
- **161:** [parroquia Sainte-Geneviève](https://stgen.info/wp/prayer-to-saint-genevieve/) y [archidiócesis de Los Ángeles](https://lacatholics.org/saints-intercession-amidst-wildfires/) atestiguan una fórmula afín. La edición de 1859 localizada contiene otra oración; no sirve como testigo literal del párrafo omitido.
- **176:** [Catholic Doors](https://www.catholicdoors.com/prayers/novenas/p04077.htm), variante afín con rúbrica diferente; reserva de derechos y edición original no identificada. No combinar sus contadores con los de Catholic1.
- **178:** [CatholicNovenaApp](https://catholicnovenaapp.com/novenas/st-margaret-of-castello-novena/) y [Novena Regina](https://novenaregina.com/novena/st-margaret-of-castello) confirman la invocación ausente; autor y edición original no establecidos. Revisar con especial atención las notas sobre discapacidad, sufrimiento y la petición histórica de glorificación.

La matriz señala la identificación de fuentes de 077 ES y 202 en sus tres idiomas. Se mantienen como pendientes, no como restauraciones. Los textos de 077/161/176/178/202 permanecen intactos.

### Resultado de validación del lote 03

Gradle sesión 60726: BUILD SUCCESSFUL, código 0, 4m 13s. Los seis XML del 10-12-2026, 15:09:25 local, registran 19 pruebas, cero fallos, errores u omitidas: AssetIntegrity 1, CalungsodSource 1, CatalogLoading 2, Phase2Omissions 8, Provenance 3, R2Alternative 4. No incluye pruebas UI ni suite completa.

Crítica independiente parcial recibida de worker-4: cotejo directo favorable para las reposiciones de 062/111/185/158/168/174, sin objeción sustantiva de traducción. Confirma que Columban (054) es testigo relacionado, no exacto; propone sustituir enlace principal por CatholicNovenaApp D1, dejando Columban como referencia secundaria. Catholic Culture identifica la fuente impresa de 185 como Benjamin Francis Musser OFM, Kyrie Eleison — Two Hundred Litanies, Magnificat Press, 1944; no implica dominio público. Incorporar ajustes de acreditación en la siguiente revisión de activos y hashes. Crítica de 204, variantes R2 y conjunto de entrega no cerrada. Se conserva la edición local probada, sin commit/push ni publicación.

## Cierre de la crítica puntual y entrega a R2

El crítico independiente worker-4 emitió GO para las nueve reposiciones 047/054/062/111/185/158/168/174/204, verificó las fuentes y su posición, traducciones, paridad prayer/meditation, nueve jornadas, identificadores y metadatos invariantes. También GO para las candidaturas 127 y 132 como variantes, no para publicación. Se incorporaron sus recomendaciones: 054 enlace primario a la forma coincidente CatholicNovenaApp (Columban como testigo relacionado); 168 acreditación secundaria al Carmelo de Dijon-Flavignerot según Carmelite Quotes; 185 referencia impresa Benjamin Francis Musser OFM, Kyrie Eleison—Two Hundred Litanies, Magnificat Press 1944; 111 errata inglesa evidente help God > help of God, anotada. Sin nueva oración ni cambio de familia. 204 conserva enlace D1 ES y enlaces propios en notas EN/PT. No se declara permiso documental individual ni certificación integral.

23 combinaciones de nueve novenas pasan a omision_restaurada_critica_favorable; el resto conserva su estado. Se mantiene 792 filas y 669 pendientes de cotejo. Commit 3e002f23 incorpora las nueve reparaciones y la reparación transversal de procedencia (28 fichas, 110 referencias), hashes y tests. La revisión del código confirmado en Git verifica 264 cuerpos exactos y 264 procedencias válidas; los siete archivos ajenos no se incluyeron.

Validación final de esta ronda: Gradle sesión 59911, BUILD SUCCESSFUL, exit 0, 9m 45s, XML de 10-12-2026 15:24:15 local: 35 tests, 0 fallos/errores/omitidos en 11 clases (EditorialReliability 3, AssetIntegrity 1, CalungsodSource 1, CalungsodSourceUi 1, CatalogLoading 2, EditorialCorrection 4, Phase2Omissions 8, Provenance 3, R2Alternative 4, R2ReaderCapture 2, RestoredEditions 6). No suite completa. Capturas y límites en informe R2. Entrega para crítico/coordinador, no APK.

Siguiente caso localizado (sin modificar): 217, Santo Rostro. Los dos testigos https://holyface.org.uk/holy-face-devotion/holy-face-novena/ y https://www.poorclaresofjoliet.org/holy-face-devotion identifican la cita de apertura como atribuida a sor/beata María Pierina, no María de San Pedro; distinguen la tradición de Tours de esa cita. Encabezados faltantes en los tres idiomas D4–D9 confirmados por contenido y ambos testigos: Sal 51,8–9; 10–11; 12–13; 14–15; 16–17; 18–21. D1–3 ya llevan encabezados, conservar. Corregir solo referencias y atribución documental (no afirmar autenticación de la locución; fuente primaria no localizada), conservar textos bíblicos y oraciones, nota separada. No se incorporó una traducción bíblica distinta. No cambiar la historia de Tours por atribución de toda la novena a Pierina. La revisión de este siguiente lote sigue abierta.

## Lote 04 — referencias, atribución y cobertura lingüística activa

Base remota R2 8013ea14; buzón oficial 8f116b71 sin cambio. Trabajo adicional de Fase 2, no aprobación de las variantes R2 pendientes.

| ID | Intervención | Límites |
|---|---|---|
| 217 ES/EN/PT | Corrige las 27 atribuciones de la cita introductoria a la beata María Pierina De Micheli y restituye los 18 encabezados del Salmo 51 D4–9 según Holy Face Devotion y las Clarisas de Joliet. | D1 distingue testigos de publicación de autenticación de revelación; D9 nota pastoral sobre confianza y voluntad de Dios. No se cambia la tradición histórica de Tours, el texto bíblico, la oración ni su traducción. Compilador, edición bíblica y fuente primaria de la locución aún no identificados. |
| 277 EN/PT | Traducción propia de las tres jornadas de la adaptación española existente, con títulos diarios y oraciones comunes tradicionales. | Fuente de la adaptación: Orando a San Expedito, junio 2012. No transcripción literal del blog; no inventar seis días. ES intacto. |
| 278 EN/PT | Traducción propia del texto español facilitado por Jose, incluidos todos los versículos, respuestas y oraciones comunes; nueve repeticiones legítimas. | Autor y edición impresa no identificados. No atribuir autoría al facilitador. Nota sobre intercesión, tradición martirial y ausencia de garantía de curación o plazo. ES intacto. |

Comparación inversa con Git: 217 conserva exactamente los 27 cuerpos al retirar los encabezados añadidos y revertir la atribución; prayer/meditation iguales. 277 y 278 conservan todos los cuerpos y títulos ES, IDs y números de día. Se rellenan los últimos 24 campos prayer activos que estaban vacíos (6 de 277 y 18 de 278). No se duplican en meditation. El recuento actual del catálogo cargable es 264 entradas y 3224 jornadas históricas, 262 entradas activas y 3071 jornadas activas: 9213/9213 campos prayer activos completos en ES/EN/PT. Los restantes 459 campos vacíos corresponden exclusivamente a las 153 jornadas suspendidas de 143/232; se mantienen vacíos y no se reactivan. El antiguo total 9648 de la auditoría estructural corresponde al estado histórico anterior, no a los cuerpos activos actuales. La matriz tiene 792 filas y coincide con el recuento real de todos los cuerpos. Cuatro combinaciones previamente sin texto pasan a traduccion_local_completa_pendiente_critica; tres a referencias_y_atribucion_corregidas_pendiente_critica. No se promueven a cotejo integral certificado.

Validación estática: 264 SHA-256 exactos, tres hashes modificados únicamente, procedencias ampliadas en p2/p4, índice intacto, git diff --check sin errores. Siete diferencias CRLF ajenas excluidas. Se añade NovenaPhase2Lot04Test con cuatro regresiones: encabezados/atribución, triduo trilingüe de tres días, letanía trilingüe de nueve días con igualdad de número de invocaciones y oraciones comunes, y completitud de todas las lenguas activas sin reactivar suspendidas.

La crítica lingüística independiente de este lote queda pendiente; los agentes anteriores no están operativos. El texto y sus traducciones son candidatos para revisión, no aprobación eclesiástica. La regla de preservar los cuerpos originales se ha aplicado a la atribución y encabezados documentales, no a reformular la cita. No se altera la rama oficial ni se publica APK.

Resultado Gradle sesión 56921: BUILD SUCCESSFUL, código 0, 2m57s. XML del 10-12-2026 16:53:41 local: 18 pruebas en cinco clases, 0 fallos, 0 errores, 0 omitidas (AssetIntegrity 1, CatalogLoading 2, Phase2Lot04 4, Phase2Omissions 8, Provenance 3). No suite completa ni nueva prueba de interfaz o dispositivo. Se entrega lote separado de los candidatos R2 para revisión del coordinador.
