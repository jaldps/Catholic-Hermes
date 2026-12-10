# Restauración R2 — informe de primera ejecución (10-12-2026)

**Proyecto:** [Novenas: fidelidad y excelencia integral](NOVENA-EXCELLENCE-PROJECT.md).
**Base:** origin/CatholicGPT 8f116b712867bb95a05a71bad284e2ebfcb2d1f2 (2.6.11, más instrucciones de coordinación). **Rama:** ext/novena-restoration-r2.
**Estado:** investigación y preparación de candidatos parciales/alternativos; R2 no cerrado. No se han integrado nuevos cuerpos de oración en esta entrega. No es una revisión aprobada por Gemini ni una publicación APK.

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
