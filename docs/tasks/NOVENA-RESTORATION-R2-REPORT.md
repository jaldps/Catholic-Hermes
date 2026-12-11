# Restauración R2 — informe de primera ejecución (10-12-2026)

## Mensaje actual para el coordinador · 11-12-2026

Jose pide que el coordinador colabore activamente en el proyecto integral. El encargo y reparto de responsabilidades están en [NOVENA-COORDINATOR-REQUEST-2026-12-11.md](NOVENA-COORDINATOR-REQUEST-2026-12-11.md). La rama contiene los lotes 23–25 y la revisión de alcance de 60 filas (`3b055e27`); solicitar crítica independiente, resolver exclusiones y decisiones editoriales, y gestionar evidencia de permisos. Chaty continúa el cotejo residual de 16 idiomas y las regresiones funcionales. No se solicita un merge automático ni publicación.

**Proyecto:** [Novenas: fidelidad y excelencia integral](NOVENA-EXCELLENCE-PROJECT.md).
**Base:** origin/CatholicGPT 8f116b712867bb95a05a71bad284e2ebfcb2d1f2 (2.6.11, más instrucciones de coordinación). **Rama:** ext/novena-restoration-r2.
**Estado:** R2 abierto. Las secciones de primera ejecución que siguen son el registro histórico de la investigación inicial, no el estado actual del código. Véase la actualización al final para los candidatos ya integrados en la rama de revisión, las restauraciones aún incompletas y la validación. No es una revisión aprobada por Gemini ni una publicación APK.

## Alcance comprobado

Lectura local de los seis activos: cada uno tiene nueve jornadas. Recuento de valores prayer distintos por idioma (no confundir con integridad: la repetición puede ser legítima).

| ID | ES | EN | PT | Trabajo asignado |
| --- | ---: | ---: | ---: | --- |
| 096 | 1 | 1 | 1 | Restaurar particulares de la familia salesiana ES |
| 122 | 1 | 1 | 1 | Restaurar novena de Calungsod EN y traducciones ES/PT |
| 127 | 1 | 1 | 1 | Restaurar las bienaventuranzas ES/EN; PT intacto |
| 132 | 1 | 1 | 1 | Restaurar formulario de Afonso Cláudio PT |
| 210 | 9 | 1 | 1 | Restaurar meditaciones PT; ES/EN intactos |
| 215 | 1 | 1 | 1 | Investigación complementaria; excluido de R2 por coordinador |

## Hallazgos y acciones por novena

### 096 — San Juan Bosco

Los nueve particulares de la familia extensa se localizan en [EWTN ES](https://www.ewtn.com/es/oracion/novena-a-san-juan-bosco), con el testigo de [Salesianos Paraguay, 22-01-2017](https://www.salesianos.org.py/2017/01/iniciamos-la-novena-san-juan-bosco.html). Hallazgo nuevo: [Il Giovane Provveduto, cap. XI §2](https://www.donboscoland.it/it/page/il-giovane-provveduto), revisión salesiana con nulla osta de 03-08-1940, recoge los nueve particulares italianos en la misma familia. Su §3 distingue la oración breve. La edición de Maccono de 1929 está identificada bibliográficamente, pero no se consiguió su facsímil. No atribuir a Don Bosco toda la compilación ni confundir la oración final propuesta por el rector mayor Pascual Chávez con el autor de la novena.

Candidato alternativo local de forma breve auténtica: 096-alternative.json, nueve días con una oración reiterada legítimamente, traducción ES de la forma EN/PT del activo existente; EN/PT y metadatos conservados. SHA-256 C880F17B87E7C1EB8DD5EB8EBFA9056BC66ECA654F5A64A5411B102D1DFBC7E0; 27 pares prayer/meditation iguales, 18 campos ES preparados. No sustituye la familia extensa asignada. **No integrar como restauración R2.** Para cerrar: disponer del texto completo utilizable de la edición extensa ES o del ejemplar histórico que permita traducción fiel, y preservar la rúbrica.

### 122 — San Pedro Calungsod

[Basílica del Santo Niño de Cebú](https://santoninodecebubasilica.org/pray/9-days-novena-to-st-pedro-calungsod/): el cierre ahora sí consta en la página, frente a la incertidumbre de la auditoría previa; el sitio declara derechos reservados. Nuevo testigo secundario: [Blessed Pedro Calungsod: Novena and Devotional Prayers, Manila 2012](https://pdfcoffee.com/novena-pedro-calungsod-pdf-free.html), pp. 2, 6, 7–22, 62. Acredita, según esa copia, traducción inglesa de Ildebrando Jesus Alino Leyson, nihil obstat de Genaro O. Diwa e imprimatur de Luis Antonio G. Tagle. Día 5 lleva título Promoting Peace y el día 8 termina con puntuación de cierre. La organización impresa difiere de la versión web: no mezclar himnos, lecturas ni fórmulas de distintas ediciones.

Para cerrar: ejemplar completo utilizable de la versión de la Basílica asignada (EN) o decisión explícita del coordinador sobre el folleto; traducciones ES/PT del mismo testigo, sin reconstruir lagunas de memoria. No se verificó independientemente el ejemplar primario del folleto. No se cambió el activo 122.

### 127 — San Pier Giorgio Frassati

[FrassatiUSA](https://www.frassatiusa.org/novena-prayers) identifica al Rev. Timothy Deeter y los derechos de Associazione Pier Giorgio Frassati. Se localizaron ediciones completas ES/EN de 2025 y el imprimatur de Joseph A. Galante de 1994 referido por la fuente. No se localizó PT íntegro de la misma familia. El activo actual contiene una forma breve repetida; faltan particulares, citas y letanía. No eliminar ni reinterpretar el prefacio o la letanía.

Candidato de transparencia en staging: nota de procedencia D1 en los tres idiomas, URL separada y descriptor de procedencia. Comparación de los 27 prayer confirma cero cambios. **Es una anotación, no una restauración.** Para cerrar: disponer de los ejemplares ES/EN íntegros autorizados de Deeter, trasladar sus propios días y respetar la estructura; no cambiar PT.

### 132 — San Sebastián

[Paróquia São Sebastião, Afonso Cláudio](https://www.paroquiasaosebastiao.org.br/site/novena-de-sao-sebastiao/): los nueve formularios propios confirman que el PT actual repite el primero. El testigo parroquial incluye reflexiones, oraciones, lecturas e invocaciones. Se necesita la versión utilizable completa y la identificación de la edición bíblica. ES/EN corresponden a otra forma breve, fuera del encargo.

Candidato de transparencia: nota PT D1 y URL separada; cero modificaciones de prayer en los tres idiomas. No se integra como restauración.
Nuevo testigo histórico alternativo: [Universidad de Sevilla, Francisco de Paula Cartaya y Barco, siglo XVIII](https://idus.us.es/items/3bb179bd-e034-44d2-a160-d1f0d9cf1206). PDF local de 630981 bytes. El agente cotejó visualmente portada y páginas impresas 3–13 (PDF 5–15): contrición, oración común, cinco Padrenuestros y cinco Avemarías en honor de las llagas, nueve particulares y colecta diaria. Es una familia histórica diferente, no un parche para Afonso Cláudio. La traducción PT completa está preparada: nueve particulares distintos, cinco Padrenuestros y cinco Avemarías por día, un marcador de intención declarado como adición funcional, notas pastorales separadas, ES/EN y restantes campos preservados. SHA-256 735B3E445C7A019DBFE455B39F6368FA2892F89FAAC492C44351AFD685A59F8A. Queda pendiente revisión lingüística independiente y decisión editorial sobre adopción.

### 210 — Sagrado Corazón de Jesús

[Christo Nihil Praeponere, 2021](https://padrepauloricardo.org/blog/novena-em-honra-ao-sagrado-coracao-de-jesus) y [Oremus](https://oremus.com.br/novena-ao-sagrado-coracao-de-jesus/) contienen las nueve meditaciones. El activo PT repite la meditación D1 sobre la Trinidad. Se ha identificado un antecedente: Manual do Coração de Jesus, edición digitalizada de 1964, sección Meditação para a Novena do Coração de Jesus ([testigo digital](https://pt.scribd.com/document/448251382/Manual-do-Coracao-de-Jesus-Apostolado-da-Oracao-pdf)). Comparte los temas y fórmulas esenciales de la serie, con variantes verbales; no se ha establecido una identidad literal ni la primera edición/autoría. No atribuir su composición a Padre Paulo Ricardo solo por la publicación digital.

Restauración concreta: conservar apertura, Lembrai-vos, intención, rúbrica y conclusiones de la familia PT; insertar encabezamiento y meditación propia de D1–D9 de un único testigo utilizable. Temas sucesivos: Trinidad, Eucaristía, Pasión, caridad, paraíso, gracias, piedad, amor y vida eterna. No se han alterado los cuerpos ES/EN/PT. El antecedente de 1964 ayuda a identificar la familia, pero no demuestra por sí solo que la edición de 2021 pueda reproducirse íntegramente.

### 215 — Santo Niño de Atocha (fuera de R2)

Se obtuvieron dos materiales nuevos para el siguiente lote:
- [Novena y Triduo Dedicados al Milagrosísimo Niño de Atocha](https://archive.org/details/atocha-novena), OCR local 56782 bytes. El impreso es una variante de la familia buscada, con errores de OCR y fecha editorial no determinada. Requiere comprobación del facsímil y correspondencia con la forma actual.
- [Interesante novena para todo católico, colección Vanegas Arroyo](https://biblio.colsan.edu.mx/coleccion_VAyP/col_vayp/z_lib_fc/i_novena.pdf): PDF local 2890964 bytes, SHA-256 F973D316A077384BE6125CF1FB1B31FD634B692CD24B892B73E95C7A7B477A04. Catalogación [UNAM](https://lacipi.humanidades.unam.mx/ipm/w/%C3%8Dndice%3AInteresante_novena_para_todo_cat%C3%B3lico.djvu). La versión contiene jaculatorias, narraciones y particulares; sus fórmulas comunes difieren de las del activo. No se ha hecho cotejo visual completo del PDF. No insertar fragmentos en la edición actual ni equiparar fecha de la tradición con autoría o fecha de impresión.

## Entrega y siguiente operación

Se reutilizan las declaraciones del propietario sobre permisos; no se afirma que no tenga derechos ni se exige tramitar un permiso nuevo para todos los textos. Falta disponer de los textos completos de las ediciones concretas, en una forma que podamos trasladar íntegramente (originales proporcionados por el propietario/autorizados o edición histórica reproducible). Solicitud operativa de fuentes: salesiana extensa ES; Calungsod Basílica EN; Deeter 2025 ES/EN; Afonso Cláudio PT y referencia bíblica; serie CNP 2021 PT. No es necesario repetir la investigación ni realizar contactos si esos materiales ya existen en el archivo del propietario. No se incorporan grandes extractos de publicaciones modernas a partir de búsquedas web. Las alternativas históricas solo se adoptan con decisión explícita sobre el cambio de familia.

Materiales locales en audit-staging/excellence-phase1-A, -B y -C (fuera del repositorio); informes de fuentes [A](NOVENA-RESTORATION-R2-SOURCES-A.md) y [B](NOVENA-RESTORATION-R2-SOURCES-B.md) adjuntos. Las dos alternativas de familias distintas quedan preservadas para revisión en novena-restoration-r2-candidates/; no son activos publicables. Se preservan IDs, numeración, textos de idiomas no afectados y los siete archivos de estado local preexistente. No se actualizan hashes del catálogo, tracker de restauración ni versión APK al no haber restauraciones activas. No se ejecutó Gradle: no cambió código ni activo. Gemini no ha recibido aún un candidato restaurado que aprobar; el coordinador puede usar este informe de avance y el expediente de fuentes para continuar R2. Se mantiene pendiente la validación estática completa, la prueba de lector, la crítica y el cierre de los cinco casos.

## Actualización de estado — continuación del 10-12-2026

Tras comunicar Jose que no disponía de los ejemplares y que se continuase, se prepararon candidatos alternativos identificados como tales. Posteriormente Jose aportó el testigo brasileño de Frassati y pidió actualizar las invocaciones al tratamiento de santo; autorizó también iniciar Fase 2 antes de cerrar Fase 1. Esta actualización prevalece sobre los estados históricos de las secciones anteriores. No se considera aprobada una sustitución de familia por el mero hecho de estar implementada en R2.

| ID | Estado efectivo en R2 | Pendiente para integración definitiva |
| --- | --- | --- |
| 096 | Commit local 553a9644: forma breve ES, traducida de EN/PT locales, con notas de distinción y referencia a EWTN. | Decisión del coordinador sobre alternativa frente a la familia salesiana extensa asignada; cotejo de las rúbricas. No se restauraron las nueve particulares de la familia extensa. |
| 122 | Cambios locales: guía de los nueve temas, enlace a la edición inglesa de la Basílica de Cebú y aviso de texto abreviado en el lector. Cuerpos de oración/meditación sin ampliación. | La restauración integrada y sin conexión, incluida la continuación común y las particulares, sigue pendiente. No se presenta el enlace como restauración completa. |
| 127 | Cambios locales: nueve bienaventuranzas, citas, particulares y peticiones en ES/EN/PT a partir de la variante brasileña aportada por Jose; traducciones ES/EN propias. | Revisión independiente de fidelidad/lingüística, alcance de autorización y captura. No es la edición extensa de Deeter 2025. Véase [expediente Frassati BR](NOVENA-RESTORATION-R2-FRASSATI-BR.md). |
| 132 | Commit local a505a219: traducción PT de Francisco de Paula Cartaya y Barco, siglo XVIII, Universidad de Sevilla; nueve particulares, cinco PN y cinco AM por día. | Decisión sobre cambio de familia respecto de Afonso Cláudio, crítica independiente y captura PT. |
| 210 | Cambios locales: traducción PT de Remigio Vilariño, S.J., Devocionario completo, 5.ª ed., Bilbao, 1923, pp. 349–354; signación p. 9 y contrición pp. 11–12. ES/EN conservados. | No es la serie meditativa CNP 2021. Cotejo independiente y decisión del coordinador. D3 conserva reticencias del impreso; se puede valorar desarrollo del remate común cotejado, sin inventarlo. |
| 215 | Sin cambio de activo. Identificada edición anónima de Antonio Vanegas Arroyo (c. 1898–1908 por dirección de imprenta), con nueve jaculatorias, relatos y particulares; 26 imágenes locales del facsímil. | Transcripción y traducción completa no terminadas. Permanece fuera de R2; no presentar candidato inexistente. |

Fuente 210 PT: [facsímil de Vilariño](https://archive.org/details/el-caballero-cristiano-devocionario_compress/page/n349/mode/1up), con imágenes locales p349–p354 y OCR contrastado en audit-staging/excellence-phase1-E. D3 y D7 tienen notas editoriales sobre reticencias y palabras atribuidas al Padre eterno respectivamente. SHA-256 del activo actual: 089f31a747e6854612f609cd2c16f06e7a4860cc14f81a810813f71753a73e43.

127: comprobación directa de las 27 oraciones y meditaciones, nueve días distintos por idioma; dos invocaciones San/Saint/São Pier Giorgio por día e idioma (54), ninguna de beato en el cuerpo, título bibliográfico histórico conservado en nota D1. SHA-256 959bc4f7ea2740122c3be54a84b47e43be8c87166660e7a77309d069b5810f9e. El archivo de bloques PT del agente es un testigo de trabajo con tratamiento histórico, no el activo de producción; su hash no sustituye el del activo.

Fase 2: véase [informe de lotes](NOVENA-PHASE2-REPORT.md), [matriz de 792 combinaciones](NOVENA-PHASE2-SOURCE-MATRIX.csv) y [recuperación de procedencia](NOVENA-PHASE2-PROVENANCE-RECOVERY.csv). Se repararon 28 registros con 110 referencias previamente mal serializadas, y se implementaron omisiones puntuales en 047/054/062/111/185/158/168/174/204. Son trabajos adicionales al alcance R2 original; deben revisarse e integrarse de forma explícita.

Validación: sesión 57059, Gradle exitoso, 14/14 pruebas enfocadas, incluido cargador real y Calungsod. Tras lote 03, validación estática 264 hashes exactos y 264 procedencias válidas; ejecución focalizada nueva iniciada, no declarada pasada en esta actualización. Pendiente crítica, capturas 127/132 y ronda UI. No se han publicado los cambios locales: HEAD a505a219, remoto R2 d6fd6b62, rama oficial 8f116b71, según verificación de esta continuación. Se conservan las siete diferencias ajenas y el staging parcial previo de 122 (índice y hashes); no hacer commit parcial inconsistente. Sin nueva APK ni cambio de versión.

Resultado posterior: Gradle sesión 60726, BUILD SUCCESSFUL en 4m 13s, código 0. 19/19 pruebas focalizadas (seis clases, XML 15:09:25 local), incluidos los ocho casos de omisiones y cuatro de alternativas. Crítica parcial de los pasajes de Fase 2 recibida; véase informe de Fase 2. Sigue pendiente revisión integral, atribuciones puntuales, capturas y coordinación. Sin publicación.

## Entrega de candidatos y validación acumulada

Se recuperó la crítica independiente favorable de 127 y 132 (comparación de los nueve particulares de Frassati, 54 invocaciones de santo, notas y fuente, y GO anterior de Cartaya contra su facsímil). También GO de las nueve reposiciones puntuales de Fase 2. La crítica independiente nueva de 210 no se pudo obtener: dos reactivaciones y un nuevo agente no iniciaron correctamente en el conector. El coordinador debe tratar 210 como candidato pendiente de crítica. Verificación propia adicional del facsímil local pp. 349, 350 y 352 confirma el esquema, la rúbrica y las reticencias de D3; no sustituye revisión independiente completa. La decisión de conservar variantes históricas alternativas respecto al encargo original está expresamente abierta al coordinador. Calungsod sigue abreviada localmente. 215 sigue excluido y sin transcripción completa.

Commits de entrega: 553a9644 (096), a505a219 (132), 3e002f23 (nueve omisiones y procedencia), 09dd57df (122), cb4e2fd5 (127), cc6d8670 (210). Se reconstruyeron las instantáneas de índice/manifiesto por novena y se verificó el árbol Git después de los commits: 264 cuerpos de bytes idénticos a los SHA-256 registrados y 264 fichas de procedencia válidas, sin alterar ni incluir los siete archivos ajenos. 23 combinaciones con reposiciones puntuales criticadas favorablemente; no cotejo integral de catálogo. Ver informe Fase 2.

Sesión 59911, Gradle 9m45s, exit 0, 35/35 pruebas focalizadas, 0 fallos/errores/omitidas (11 clases, XML 15:24:15 local). Incluye lector Calungsod (abre fuente externa, narración del cuerpo), lector de 127 y 132 PT D1 (nota separada, acción completar visible, narración del cuerpo), EditorialReliability y restauraciones previas. Las cinco capturas generadas están en app/build/screenshots/novena-r2; lámina [evidencia funcional](NOVENA-R2-shots/_contact.png). Capturas Robolectric 320×640 dp, 130%, modo día, arnés aislado: se observa fondo oscuro detrás de tarjetas blancas porque no se monta el lienzo de producción, y arte no cargado en una captura de Frassati. Por ello NO se declara aprobada visualmente la interfaz ni contraste; repetir con scaffold real y crítica visual independiente. Nota larga de D1 Frassati ocupa varias pantallas al 130%. No se ha comprobado en teléfono físico ni se ha verificado instalación, progreso real o audio TTS de dispositivo. No se publica APK, no se cambia versión ni se integra rama oficial. Entrega para decisión de Gemini/coordinador.

## Actualización de 215 y lector

215: [transcripción histórica ES](NOVENA-215-ATOCHA-TRANSCRIPTION.md), [traducción EN](NOVENA-215-ATOCHA-TRANSLATION-EN.md) y [traducción PT](NOVENA-215-ATOCHA-TRANSLATION-PT.md). El segundo lector cotejó las 26 imágenes del testigo Vanegas Arroyo y ambos textos traducidos: nueve jaculatorias de ocho versos, nueve relatos, nueve propias y cuatro bloques comunes/contrición, sin omisiones sustantivas. GO documental con ajustes aplicados; NO GO de activación. D3 contiene explícitamente un Gloria; el vínculo de la rúbrica p. 7 con la oración común p. 8 es claro, no la colocación relativa de p. 24. Pendientes el orden ritual, las aclaraciones de uso diario, la terminología histórica puntual y la decisión de familia. Se mantiene el activo y hash de 215. Continúa fuera de R2 por el buzón, no fuera del proyecto integral.

Fase 5: véase [informe](NOVENA-PHASE5-REPORT.md), commits bf2e76fe y 386d905a. Nuevas capturas de 127/132 PT con fondo correcto, finalización reversible y narración del texto original; permanece una tarjeta de arte vacía en Frassati, posible carrera de carga del arnés aún por demostrar. 23/23 pruebas dirigidas del último lote funcional. 33 devociones con algún contador, no cobertura de todas las rúbricas; crítica funcional recibida con cambios pendientes. El acceso a la edición extensa de Calungsod no reemplaza la restauración completa en la app.


## Crítica de 210 y estructuración de 215

210 PT: segundo lector cotejó nueve propias y estructura de 23 párrafos por jornada contra Vilariño 1923 pp.349–354; tres PN/tres AM, petición, oración final, antífona, V/R y colecta. Se desarrolla la abreviatura D3 con el final común atestiguado en los demás días; se ajustan D7 y D8 por fidelidad lingüística. Nota PT diaria distingue el corazón humano del Verbo encarnado de una criatura independiente y recuerda que no existe garantía de resultados temporales; ES/EN permanecen intactos. Margen derecho recortado p.353 impide certificar terminaciones completas. SHA-256 nuevo f0fabbbf62a1c3670949671731c9344919b04cc1fb1275499d9a2b27c45ed3a5. Sigue siendo alternativa histórica distinta de CNP2021, pendiente de aprobación de familia. Sesión 71082, 25/25 dirigidas, incluidas cuatro R2Alternative y una integridad; no prueba física.

215: candidato documental estructurado [215-vanegas-fragments.json](novena-restoration-r2-candidates/215-vanegas-fragments.json), commit edccb7d9; 27 conjuntos día/idioma, 216 versos, nueve relatos y propias por lengua, doce bloques comunes. SHA-256 3C8889E7C6C9E2ABA4DE0D295579B9134781567742F19C44AF8B6C3BA5C6028D. Orden propuesto sujeto a ratificación: 3 PN/3 AM y Gloria D3–9 (D3 explícito, D4–9 inferencia); ninguna adición de Gloria D1–2; petición antes de nueve AM, común p.8 y ofrecimiento p.24, sin duplicar las nueve AM. No se añade signación ausente de la fuente. Activo 215 intacto; no activación ni aprobación ritual.


## Recepción de apoyo coordinado y respuesta inicial G1 (11-12-2026)

Recibida la respuesta oficial 2d11103e: NOVENA-RESTORATION-R2-REVIEW.md, CRITICA-R2-G1.md y NOVENA-EXCLUSIONES-COTEJO.md. Gracias por la crítica independiente (Gemini no disponible). Aceptamos investigar las cuatro H y ajustes M/L antes de GO, no como restauraciones terminadas. Se preparan candidatos de retorno a la familia original 096 ES, 132 PT, 210 PT, conservando alternativas históricas, y precisiones de 127/143; 122 requiere fuente reutilizable, no importar texto reservado. Los agentes revisan fuentes y metadatos. Se pide añadir al bloque de búsqueda del coordinador 189 EN D4/D8/D9 y PT D5 (ver residual B), elevando el total a 32 combinaciones en 13 IDs. La entrega de las exclusiones se examinará sobre blobs oficiales: no ejecutar checkout global ni renormalizar; mantener 012/D8 y los siete activos intactos. No se ha comprobado permiso documental. La respuesta no equivale a GO ni permite publicación. Evidencia nueva: novena-source-evidence/residual-2026-12-11/README.md, 22/22 tests y 144 cotejos; 792 no certificadas.


## Lote 26 verificado; recepción G2 y fuentes

Jose confirma sustitución de Gemini por agente del coordinador. Recibidos CRITICA-R2-G2.md (b06fa756) y NOVENA-OMISIONES-FUENTES.md (38b25de2). Se acepta investigar M1/M2/L1/L2/L3, no ocultar fallos de pruebas; dos AppNavigationTest se reproducen en base. Lote 26: 122 notas de alcance y 189 contexto pastoral localizado; 54 pares intactos; 1306 20/20 dirigidas, BUILD SUCCESSFUL. Informes de los dos lectores sobre G1 archivados en novena-source-evidence/pastoral-g1-2026-12-11; candidatos aún no activos. Ningún permiso inspeccionado ni nuevo cuerpo protegido importado. No repetir búsqueda general del coordinador; gestionar decisiones y enlaces, dos omisiones nuevas 189. Sin merge ni APK.

## Entrega técnica G2 y permisos (11-12-2026)

Base de cambios c658337d; registro de 32 omisiones / 13 fichas y candidato 143 L7 depurado publicados en 2b8d7a2a. Se recibe crítica G2 b06fa756 y búsqueda 38b25de2. Correcciones G2 implementadas:
- M1: pruebas Lourdes PT y Cartaya PT confirman hoja de contexto y luego audio; prueba Benedict PT añade confirmación tras cierre/reapertura. El flujo de contexto se conserva.
- M2: para novena larga conocida con agregado histórico true, prefijo representable completo y ninguna fila posterior al día 31, se conserva flag sin inventar días ni fechas. Si existen filas explícitas posteriores, se evalúa el conjunto requerido. No se crea nueva bandera ni se modifica esquema; no extrapolar historial perdido. Pruebas sintéticas de backup antiguo v3, previsualización, reemplazo, fusión, reexportación y casos negativos.
- L1: conservar startDate > 0 cuando se registra primer día de padre restaurado; prueba de fecha e intención.
- L2: calendario libre muestra días transcurridos en neutro, día presente como acción, texto accesible de fechas y advertencia de no registrar oración; prueba de antes del inicio, D1, D9, D10, cierre explícito.
- L3: cobertura horizontal dirigida y nueva captura de apariencia real en vertical a 130%, sin cambiar AppSheet en este lote.

Validación en curso al registrar esta entrada: sesión Gradle 53095 (mutex Global CatholicHermesGradle); compilación principal y de tests completadas, ejecución testDebugUnitTest aún sin exit. Ya observados fallos LandscapeFoundationsTest.aHeaderWithoutArtKeepsItsNaturalTitleBlock y cuatro casos LandscapeModalTest de SANCTUARY 891x411/800x360 (apariencia y teclado). No se afirma que sean preexistentes sin prueba comparativa, ni que los casos propios estén verdes hasta XML final. No se modifica la rama oficial, no GO ni APK. Los siete activos ajenos y 012 se preservan. La decisión M2 es conservación conservadora de agregado legado, no una certificación de recitación ni reconstrucción de filas.

G1: 127 candidato solo notas D1/D2 vuelto a verificar (sesión 82804, seis notas, 27 pares de oración/meditación y demás campos intactos por reversión exacta); sigue en staging, no aplicado a assets durante prueba. 096 propuesta de retorno a familia salesiana requiere integración coherente de cuerpo, rótulo, procedencia y enlaces, no nuevas propias modernas. 132/210 requieren decisión de familia, revisión de cierre/traducción y consistencia de contador. Agentes 11 y 12 fallaron al iniciar; no aportaron crítica. Se cubrió directamente búsqueda de 189 y cola de permisos; falta segunda lectura de Cartaya. G3 a cargo del agente designado por coordinador. Mantener 67% provisional hasta cerrar resultados técnicos; 792 no certificados, 24 excluidos sin alterar.
