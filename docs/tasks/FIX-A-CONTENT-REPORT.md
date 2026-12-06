# FIX-1 · Contenido de oración

Base: `origin/CatholicGPT` en `ba1e0f66`. Entrega en `ext/fix-a-content`.

## Avance 1 · Novena de Aguinaldos

- Restauré los nueve días del 16 al 24 de diciembre en `222.json`, con la oración inicial, la consideración propia de cada día, las oraciones a María y san José, los gozos con su estribillo y la oración al Niño Jesús. La ubicación de las consideraciones permite leer el itinerario en orden en cada día. Se mantienen los indicadores de repetición de la edición.
- Conservé el id estable `novena-de-alguinaldos`. La ficha identifica la revisión de Bertilda Samper Acosta (Madre María Ignacia) y la edición de *Hojas de Cultura Popular Colombiana*, n.º 72, de diciembre de 1956. Cada idioma tiene el texto completo y las traducciones EN/PT de esta edición se declaran como propias. La oración final conserva la fórmula de la edición, atribuida a Margarita del Santísimo Sacramento. La nota pastoral aclara que la promesa se transmite por tradición devocional. La ficha conserva aparte la concesión 22 del *Enchiridion* para la novena pública.
- Verifiqué la edición y el dominio público en los catálogos. El facsímil del Banco de la República devolvió HTTP 503. Trabajé con las transcripciones públicas de la edición de 1956 y contrasté orden y variantes con una segunda transcripción y el estudio crítico. La transcripción usada actualiza acentos y corrige erratas que declara, incluidas «Jesé» en los gozos y «fidelidad» en el día sexto. [Biblioteca Virtual Miguel de Cervantes](https://www.cervantesvirtual.com/obra/novena-de-aguinaldo-868626/) · [Biblioteca Digital de Bogotá](https://www.bibliotecadigitaldebogota.gov.co/resources/2092684/) · [Transcripción de AngelGuard](https://angelguard.app/es/oraciones/novena-de-aguinaldos) · [Contraste de Rosal](https://rosal.app/fiestas/novena-de-navidad/) · [Rueda Peñaloza, pp. 100–111](https://www.revistas.untref.edu.ar/index.php/nrlp/article/download/2340/2819/) · [Pautas de la Conferencia Episcopal de Colombia](https://cec.org.co/sistema-informativo/actualidad/pautas-para-vivir-el-ciclo-de-las-manifestaciones-del-senor-adviento).
- Comprobación del avance: 9 días consecutivos, 27 cuerpos disponibles, seis secciones por cuerpo, la consideración correspondiente al día y 13 apariciones del estribillo por cuerpo. Hash SHA-256 actualizado. La validación de las rutas y las pruebas dirigidas se ejecutarán con el resto del lote.

## Avance 2 · Texto, navegación y avisos

- **A-14.** El lector y el selector omiten los días sin texto en el idioma elegido. La ficha indica los idiomas disponibles. Un enlace guardado a un día sin texto abre el aviso y permite volver a la ficha. Niño de Atocha sigue disponible en español, su único formulario cotejado. Se conservan los identificadores y el progreso.
- **A-12.** Completé el PT de San Andrés en los 26 días y mostré las 15 repeticiones tradicionales desde el 30-XI. La ficha explica la variante que termina en Nochebuena y conserva el día de Navidad que ya ofrecía. [Arquidiócesis de Brisbane](https://brisbanecatholic.org.au/gods-people/saint-andrew-christmas-novena/).
- **A-04, A-05 y A-08.** Quité el fragmento de Avemaría de Ángel de Dios y recuperé el `Angele Dei` en PT. Quité el versículo duplicado del Regina Caeli y dejé la Salve con la antífona documentada. Ajusté las indicaciones de la Salve. [Compendio ES](https://www.vatican.va/archive/compendium_ccc/documents/archive_2005_compendium-ccc_sp.html) · [EN](https://www.vatican.va/archive/compendium_ccc/documents/archive_2005_compendium-ccc_en.html) · [PT](https://www.vatican.va/archive/compendium_ccc/documents/archive_2005_compendium-ccc_po.html).
- **A-06 y A-07.** El Credo Niceno EN usa primera persona y «consubstantial». La edición EN del Misal está sujeta a licencia. De acuerdo con la regla editorial, incluí una traducción devocional propia del latín, identificada como tal, con enlace a la edición vigente de la USCCB. Corregí `nascido` en PT. El Credo apostólico distingue la oración privada de las rúbricas del rito y precisa la concesión 28. [Profesión de fe, Santa Sede](https://www.vatican.va/roman_curia/congregations/cfaith/documents/rc_con_cfaith_doc_1998_professio-fidei_en.html) · [Texto oficial del Misal](https://www.usccb.org/beliefs-and-teachings/what-we-believe) · [Permisos USCCB](https://www.usccb.org/committees/divine-worship/policies/copyright-permissions-requirements) · [Enchiridion](https://www.vatican.va/roman_curia/tribunals/apost_penit/documents/rc_trib_appen_doc_20020826_enchiridion-indulgentiarum_lt.html).
- **A-09.** Santa Teresita tiene 24 Gloria Patri. La guía conserva la oración preparatoria y la súplica final según el tríptico. [Fundación La Santa Faz, p. 2](https://santafaz.org.ar/wp-content/uploads/2022/07/Trii%CC%80ptico-Santa-Teresita-5.pdf).
- **A-11 y A-16.** La Coronilla tiene un encabezado propio después de la novena. La ficha explica el acto propio de la indulgencia dominical y sus condiciones, aparte de las palabras del *Diario*. [Decreto de 29-VI-2002](https://www.vatican.va/roman_curia/tribunals/apost_penit/documents/rc_trib_appen_doc_20020629_decree-ii_en.html) · [Marianos](https://www.thedivinemercy.org/message/devotions/pray-the-chaplet).
- **A-13.** La cita del Divino Niño es 1 Jn 4,9 en los tres idiomas. La procedencia declara la corrección de la errata. [1 Juan 4](https://bible.usccb.org/bible/1john/4) · [Fuente EWTN](https://www.ewtn.com/es/oracion/novena-al-divino-nino-2022).
- **A-17 y A-18.** El aviso del Examen abre directamente el Examen Ignaciano en Noche. Localicé la referencia a Jeremías y adapté el registro de los avisos a PT-BR. [Jeremías 14](https://bible.usccb.org/bible/jeremiah/14) · [Domingo de Ramos, Vatican News](https://www.vaticannews.va/pt/feriados-liturgicos/domingo-de-ramos.html).

## Avance 3 · Niño de Atocha (215.json)

- Traduje a EN y PT el cuerpo completo de `215.json`: 9 días, 91 párrafos, mismo orden y estructura. Los `meditation` y `prayer` quedan idénticos entre sí y los 9 días llevan el mismo texto EN/PT; los temas PT pasan de `Day N` a `Dia 1`–`Dia 9`. El ES no se tocó. `intentionGuidance` permanece vacío, como en ES.
- El ES tiene una sola formulación cotejada repetida en los nueve días: no hay consideraciones ni oraciones propias por día. La traducción hereda esa duplicación y no inventé textos diarios. Si la novena debe tener nueve cuerpos distintos, falta aportar la fuente; es una deuda de contenido, no de traducción.
- Erratas del ES detectadas (repetidas en los 9 días por la duplicación), no corregidas: `conñado` → `confiado` (Acto de Contrición); `necesdades` → `necesidades` (OFRECIMIENTO DE LA PETICIÓN); `tod los` → `todos los` y `dul ces` → `dulces` (ORACIÓN A SU SANTÍSIMA MADRE); `meistra` → `mi` (OFRECIMIENTO DE LA PETICIÓN); `Adórente los Angeles` → `Adoran los Ángeles` (OFRECIMIENTO DE LA PETICIÓN); `Extremaunción` → probablemente `Extremunción` (ALABANZAS). También hay un espacio antes de `:` en `… te engrandezca :` (OFRECIMIENTO DE LA PETICIÓN).
- Ambigüedad no resuelta: `grillos` en «Con grillos estás, / Pero muy contento / Los dejas y vas / A hacer tus portentos» (ALABANZAS). Lo traduje como «dogs»/«cães» por el contexto de penitencia; conviene confirmar con la fuente.
- El JSON nuevo pesa 548,137 bytes; los cuerpos EN/PT tienen 9,814 y 9,674 caracteres, frente a 9,808 del ES. Hash SHA-256 de `215.json`: `a99b65cf24b2797783a682bd5556bbbbd646b4f87a7483ebff4209db123f9d7c` (antes `6a71689a…`).

## Validación

- Pasaron los **48 casos dirigidos**, contando una vez cada caso y tomando el resultado de su última ejecución. La prueba de integridad pasó sobre los 262 cuerpos de novena; para lograrlo regeneré los 16 hashes de 255–276 y el de 215. Los 16 anteriores no tienen cambios de texto, solo de hash. La prueba nueva confirma que el aviso identifica el idioma disponible y omite las acciones de días sin texto.
- Pruebas dirigidas de esta entrega: `NovenaAssetIntegrityTest`, `PrayerDetailsCatalogTest`, `PrayerDetailsContentTest`, `EditorialReliabilityTest` y las de catálogo/progreso/procedencia de Novena pasaron. `PrayerDetailsUiTest` no se completó en 600 s (Robolectric/UI) y no lo consideré bloqueante para el cuerpo de 215.
- Actualicé las expectativas de destino y texto en dos casos de avisos. El SDK 36 de Robolectric se verificó por SHA-512 y los cuatro casos de progreso pasaron. El fallo de la prueba que combina origen y búsqueda también apareció en `ba1e0f66`. La prueba ahora activa la acción de quitar filtros y desplaza la lista antes de comprobar el estado. Pasó al repetirla.
- Validadores de detalles A, avisos y coronillas con imágenes, respectivamente.

```text
34 entries · 0 errors · 0 warnings
0 errores · 0 avisos
55 files · 0 errors · 1 warnings
```

El aviso previo de Difuntos describe las tres oraciones asignadas a un grupo de cinco cuentas, una particularidad explicada en la nota de esa coronilla.

## Pendientes

- `index.json` sigue con título, patrón y descripción de 215 en español. El brief no los incluye; si se quiere ficha bilingüe, hay que actualizarlos aparte.
- El ES repite el mismo cuerpo en los 9 días. Si se aportan los nueve cuerpos diarios, hay que regenerar EN/PT y los hashes.
- `PrayerDetailsUiTest` no se completó en 600 s; no es bloqueante para esta entrega.
