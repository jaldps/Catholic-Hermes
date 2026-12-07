# Cierre de contenido PT y mecánico · Chaty en sustitución de Hermes

Jose autorizó completar los pendientes y aplicar las recomendaciones del crítico independiente para preparar Catholic1 2.6.2. Rama de trabajo `ext/fix-cierre-contenido-chaty`, base `8ca67b2d`. No es una entrega aprobada todavía. La prueba en teléfono queda a cargo de Jose después de publicar.

## Checkpoint

- Atocha: erratas auditadas de transcripción en los 18 campos ES; ajustes EN/PT L1–L4; nota de procedencia y L5–L6; hash de cuerpo regenerado con los bytes LF del repositorio. Se conservan IDs, número de días y estructura. No se añaden oraciones inventadas.
- Avisos: nueve cadenas PT-BR auditadas, sin cambiar el calendario ni las acciones.
- Confesión: cuatro correcciones idiomáticas PT-BR (partilho en dos ubicaciones), sin alterar doctrina ni IDs.
- Terço da Divina Misericórdia: unificación de las cadenas de recordatorios, Hábitos, Inicio y catálogo de oraciones. Al combinar con cierre interfaz se conservará la preferencia de 12/24h y los textos sin horas rígidas.
- Pendientes: revisión de nombres de las demás coronillas, 211 descripciones PT del índice, comprobación y entrega de fuente de Atocha, pruebas dirigidas y crítico independiente de esta rama.

## Investigación de fuente de Atocha

Búsquedas realizadas: «hermosísimo Niño de Atocha» + «Jaculatoria» + Plateros; «Calixto Aguirre» + novena + biblioteca digital/libros/archivo. La transcripción [Miles Christi, marzo de 2022](https://wwwmileschristi.blogspot.com/2022/03/novena-al-santo-nino-de-atocha.html) reproduce el comienzo del acto de contrición y la rúbrica de la versión actual; presenta jaculatorias y oraciones distintas por día y atribuye la composición a Calixto Aguirre en 1841. La coincidencia de erratas como «conñado» y «miestra» sugiere una misma familia textual. Hay otra [transcripción digital de enero de 2024](https://laverdadcatolica9.wordpress.com/2024/01/11/novena-al-santo-nino-de-atocha/) que también atribuye la novena a Aguirre y contiene oraciones diarias. Esas páginas son fuentes secundarias, no prueba de la edición impresa exacta.

Se encontró asimismo el facsímil [Interesante novena, Biblioteca de El Colegio de San Luis](https://biblio.colsan.edu.mx/coleccion_VAyP/col_vayp/z_lib_fc/i_novena.pdf), con variantes en las jaculatorias y oraciones (por ejemplo, el comienzo de la oración del segundo día es distinto). El visor textual permitió leer parte del facsímil, pero no se pudo recuperar la imagen de las páginas. No se ha cotejado una edición impresa idéntica ni elegido entre las variantes. No se incorpora texto de estas páginas ni se inventan las partes ausentes; se mantiene la nota de la fuente disponible en la app. Falta resolver la fuente de las partes diarias antes de afirmar que la novena está completa.

## Retoma integral por Chaty · 7-dic

Jose pidió rehacer la tarea de Hermes desde cero tras un bucle del agente. No se tomó ningún cambio suyo ni se modificaron sus worktrees. Al recuperar `1081d5a5`, el índice tenía 262 entradas y 211 descripciones PT genéricas.

- Ocho lotes: `13219b25`, `0b3347fb`, `932a1bb6`, `f060cd35`, `09915422`, `e79ffa67`, `01ab92ca`, `0c36f82c`. Traducción directa de la descripción ES en cada fila, por bodyFile, 30 por lote y 1 al final. Comprobación acumulada contra el índice base: 211 campos PT modificados, 51 descripciones intactas, restantes 0; todos los otros campos y orden idénticos. Verificación estructural, no certificación lingüística independiente.
- Detectados 35 textos ES de marketing ajeno a la devoción («Recordatorios diarios + intenciones + oraciones grupales»): 33 en el conjunto de 211, 2 ya tenían PT distinto (028 y 102). En el commit separado `d7949564` se reemplazan por descripciones concisas ES/EN/PT basadas exclusivamente en la ficha de procedencia existente de la misma novena, preservando cautelas sobre tradiciones y atribuciones. No se anuncian funciones inexistentes. Además, 213 tenía la descripción EN duplicada en ES: se traduce ese campo al español. Es una corrección editorial adicional, no parte del recuento de 211, sujeta a la revisión del crítico. También debe revisar las afirmaciones devocionales heredadas (p.ej. 024 «Infalible», 228 y 231) y las adaptaciones de términos históricos; no se afirma que esas promesas estén verificadas.
- `3fd5043f`: 45 títulos PT de coronillas y cinco textos PT del instrumento; comparación JSON antes/después confirma que no cambian oraciones, pasos, IDs, fuentes, cuentas ni rúbricas. Se usan «Terço» o «Coroinha» cuando se documenta la denominación de la misma forma devocional; «Coroa» como fallback cuando no se comprobó otro uso. Corrección de Santo Antônio, Sagrada Face y Via-Sacra. La variante de Santa Gertrudes se denomina «Terço», con uso atestiguado en [Prayla](https://prayla.app/pt/prayers/chaplets/chaplet-st-gertrude); la denominación Coroa de Santa Filomena está atestiguada [aquí](https://editoradomusaurea.com.br/santafilomena/) como Coroinha para las 3+13 cuentas. No se añaden textos ni promesas de las fuentes externas.

### Fuentes de denominación PT

- [Hozana · Terço de São José](https://hozana.org/pt/oracao/terco/sao-jose): tríadas moradas y cuentas blancas, coinciden con la forma de la ficha actual.
- [Canção Nova · Terço da Libertação](https://blog.cancaonova.com/livresdetodomal/como-rezar-o-terco-da-libertacao/): Credo, invocaciones de liberación, salvación y curación y Salve Rainha.
- [Hozana · Terço das Santas Chagas](https://hozana.org/pt/oracao/terco/santas-chagas): misma forma de la devoción de Maria Marta Chambon.
- [Hozana · Terço do Santíssimo Sacramento](https://hozana.org/pt/oracao/terco/santissimo-sacramento): distingue meditación eucarística con cinco decenas y Terço da Eucaristia de 33 cuentas, dos fichas distintas en la app.
- [Oratório Digital · Terço das Lágrimas](https://www.oratoriodigital.com/oracao/terco-lagrimas-nossa-senhora/): siete grupos de siete e invocaciones a Jesús por las lágrimas de María.
- [Santuário Menino Jesus de Praga, Campinas](https://meninojesuscampinas.com.br/oracao-da-coroinha-do-menino-jesus-de-praga-aprenda-a-rezar/): Coroinha de 3 Padrenuestros y 12 Avemarías.
- Para las demás fichas no se ha confirmado exhaustivamente la denominación habitual brasileña; se aplica el fallback «Coroa» indicado por la auditoría, sin fingir comprobación de cada nombre.

### Atocha: cotejo ampliado de ediciones

Se verificaron los enlaces de las dos transcripciones de 16-mar-2022 y 11-ene-2024. Ambas atribuyen el texto a Calixto Aguirre (1841), reimpreso por Casa Pérez Ruiz, Guadalajara, sin fecha conocida, y enlazan al mismo ejemplar en [Internet Archive, atocha-novena](https://archive.org/details/atocha-novena/mode/2up). El acto de contrición y la rúbrica de la transcripción de 2022 coinciden con los pasajes del asset (incluida la errata «conñado» antes de corregirla); allí aparecen jaculatorias y oraciones propias. Pero el [PDF escaneado de Internet Archive](https://archive.org/download/atocha-novena/Santo%20Ni%C3%B1o%20de%20Atocha%20Novena_text.pdf), titulado Novena y Triduo, es de 40 páginas, y su OCR muestra diferencias: en el acto de contrición, amor infinito frente a valor infinito; la rúbrica incluye el milagro de cada día; la primera jaculatoria empieza con el diminutivo Niñito. La oración del primer día está en pp. impresas 8–9 (índices PDF 7–8). La imagen de las páginas 1, 3, 6 y 8 no pudo recuperarse mediante el visor; no se certifica una transcripción paleográfica ni que sea una edición idéntica.

El [catálogo LACIPI-UNAM, colección Chávez-Cedeño](https://lacipi.humanidades.unam.mx/ipm/w/%C3%8Dndice%3AInteresante_novena_para_todo_cat%C3%B3lico.djvu) identifica otra edición: México, imprenta Antonio Vanegas Arroyo, año no declarado, 24 páginas impresas, 26 folios digitalizados, nueve jaculatorias, nueve milagros y nueve oraciones; los folios no están transcritos íntegramente. El PDF de El Colegio de San Luis también tiene variantes (primer milagro con María Esparza en vez de Maximina; jaculatoria primera distinta). La edición reformada en Colombia en 1938, con licencia de Bucaramanga de 1948 y edición de 1949, descrita [aquí](https://apostoladopiedadpopular.blogspot.com/2023/12/novena-al-santo-nino-de-atocha.html), tiene otro inicio del acto de contrición. Por tanto no se elige ni se amalgama ninguna de estas versiones. Se ofrece la de Casa Pérez Ruiz como candidata más cercana para cotejo editorial independiente; no se afirma que se haya identificado la edición exacta del asset ni que se hayan recuperado/transcrito fielmente las 9 oraciones de un original verificable. Se conserva el cuerpo de 215 tras las erratas auditadas y la advertencia de partes diarias ausentes.

## Validación

Pendiente de ejecución de los tests de contenido y compilación. `git diff --check` y lectura de JSON mediante PowerShell; no se afirma prueba de Android ni validación por los scripts Python en esta ronda (Python no instalado en el host).
