# Auditoría previa a publicación · A · Oración y liturgia

Base revisada: `CatholicGPT` en `473d169e`. Auditoría de código, textos y fuentes, con un sondeo del calendario y pruebas dirigidas. Las fechas se expresan en el calendario civil. **Avance 1** cubre calendario, preceptos y lecturas. La revisión devocional sigue en el siguiente avance.

## Calendario y días de precepto

| Celebración | 2026 | 2027 | 2028 |
|---|---|---|---|
| Ceniza | 18 feb | 10 feb | 1 mar |
| Pascua | 5 abr | 28 mar | 16 abr |
| Ascensión, jueves / domingo | 14 / 17 may | 6 / 9 may | 25 / 28 may |
| Pentecostés | 24 may | 16 may | 4 jun |
| Corpus, jueves / domingo | 4 / 7 jun | 27 / 30 may | 15 / 18 jun |
| Sagrado Corazón | 12 jun | 4 jun | 23 jun |
| Cristo Rey | 22 nov | 21 nov | 26 nov |
| I Adviento | 29 nov | 28 nov | 3 dic |
| Bautismo del Señor | 11 ene | 10 ene | 9 ene |
| Ciclo al comienzo del año civil → a partir de I Adviento | A/II → B/I | B/I → C/II | C/II → A/I |
| Gaudete / Laetare | 13 dic / 15 mar | 12 dic / 7 mar | 17 dic / 26 mar |

Las fechas y los ciclos de la tabla coinciden con la combinación aplicable de las normas universales y los calendarios publicados. El Bautismo coincide con y sin traslado de Epifanía en los tres años probados. El motor admite violeta o rosado para Gaudete y Laetare. El 8 de diciembre cae en lunes en 2025, martes en 2026 y lunes en 2031. El sondeo dio Inmaculada los tres días. El 8 de diciembre de 2024, un domingo fuera de las fechas pedidas, sirve de control histórico del traslado. En el sondeo, el III Domingo de Cuaresma precedió a San José el 19 de marzo de 2028 y la Anunciación del Jueves Santo de 2027 pasó al lunes 5 de abril, una vez terminada la octava. Para 2031 apliqué las normas universales al cálculo, a falta de un calendario particular aprobado para ese año. [Normas universales §§5–7, 24–25, 59–60](https://www.liturgyoffice.org.uk/Calendar/Info/GNLY.pdf) · [IGMR 346](https://www.usccb.org/prayer-and-worship/the-mass/general-instruction-of-the-roman-missal/girm-chapter-6) · Calendarios USCCB [2025](https://www.usccb.org/resources/2025cal.pdf), [2026](https://www.usccb.org/resources/2026cal.pdf), [2027](https://www.usccb.org/resources/2027cal.pdf) y [2028](https://www.usccb.org/resources/2028cal.pdf).

Contrasté las diez opciones y sus rótulos ES/EN/PT con el canon 1246 §1. Coinciden Navidad, Epifanía, Ascensión, Corpus Christi, Santa María Madre de Dios, Inmaculada, Asunción, San José, San Pedro y San Pablo, y Todos los Santos. Sin selección, el aviso de precepto queda vacío. Los domingos tienen aviso propio y un traslado ferial queda fuera del aviso de precepto. El encargo pide evitar una jurisdicción por defecto. La última exclusión es conservadora, pero puede omitir un aviso en lugares que mantengan la obligación en la fecha trasladada. [CIC, cánones 1246–1248](https://www.vatican.va/archive/cod-iuris-canonici/eng/documents/cic_lib4-cann1244-1253_en.html).

## Lecturas de la Misa y palabras del Papa

| Fecha de 2026 | Vatican News, ES/EN/PT | API española / Ave / API brasileña |
|---|---|---|
| 5 abr · Pascua | Jn 20,1–9. Palabras de los Papas disponible en los tres idiomas. | ES 404 y Ave abril 404. PT ofrece Hch 10, Sal 117(118), Col 3 o 1 Cor 5 y Jn 20 o Lc 24, con variantes. |
| 14 may · Ascensión en jueves | Hch 1,1–11 y Mt 28,16–20. Hay comentario sobre la Ascensión. | ES 404 y Ave mayo 404. PT celebra san Matías, con Hch 1,15–17.20–26 y Jn 15,9–17. USCCB distingue la Ascensión y san Matías en el mismo día. |
| 17 may · Ascensión trasladada | VII Domingo de Pascua. Hch 1,12–14 y Jn 17,1–11a. El comentario acompaña esas lecturas. | ES 404 y Ave mayo 404. PT celebra la Ascensión, con Hch 1,1–11 y Mt 28,16–20. |
| 6 dic · II Adviento | Is 40, 2 Pe 3 y Mc 1, con palabras de León XIV tomadas del Ángelus del 18 de enero de 2026. | Las tres API publican las referencias de Adviento, con Sal 84(85). Ave sirve WEB y el lector ES resuelve las referencias con Biblia Platense. |
| 8 dic · Inmaculada | Gn 3, Ef 1 y Lc 1, con palabras de León XIV tomadas del Ángelus del 8 de diciembre de 2025. | Las tres API publican la solemnidad, con Sal 97(98). |

Los códigos HTTP registran la consulta desde este entorno. Se verificaron las quince páginas fechadas de Vatican News y los cinco documentos JSON brasileños, junto con las dos respuestas ES y Ave de diciembre. Los 404 de mayo y abril impidieron contrastar los textos históricos de las dos API. Las pruebas con ejemplos locales sí cubrieron el parser español, la Vigilia y las citas. La pantalla acredita el proveedor y, si el adaptador la declara, la edición. Lecturas del Día aporta las citas de España y la Biblia Platense el cuerpo en español. Ave aporta su edición WEB y el enlace a USCCB permite consultar el leccionario de su jurisdicción. El comentario se solicita también cuando se elige API y se presenta aparte.

Fuentes de la muestra: Vatican News, [5 abr](https://www.vaticannews.va/es/evangelio-de-hoy/2026/04/05.html), [14 may](https://www.vaticannews.va/es/evangelio-de-hoy/2026/05/14.html), [17 may](https://www.vaticannews.va/es/evangelio-de-hoy/2026/05/17.html), [6 dic](https://www.vaticannews.va/es/evangelio-de-hoy/2026/12/06.html) y [8 dic](https://www.vaticannews.va/es/evangelio-de-hoy/2026/12/08.html), y sus equivalentes `en/word-of-the-day` y `pt/palavra-do-dia`. [Lecturas del Día, 6 dic](https://lecturasdeldia.org/2026/12/06/) · [Ave, diciembre](https://ave-daily.vercel.app/data/readings/2026-12.json) · [Ave, documentación de WEB](https://github.com/ccscroggin/ave/blob/main/AGENTS.md) · [API de Liturgia Diária para el 17 may](https://liturgia.up.railway.app/v2/?dia=17&mes=05&ano=2026) · [USCCB, 14 may](https://bible.usccb.org/bible/readings/051426.cfm).

## Hallazgos confirmados

| id | Gravedad | Archivo y clave | Problema | Evidencia | Propuesta |
|---|---|---|---|---|---|
| A-01 | M | `BibleScreen.kt`, `DailyMissalView` y `pope_words`; `CatholicDataRepository.kt`, `vaticanCalendarMatches` | Con fuente API brasileña el 17-05-2026 se leen las lecturas de Ascensión, seguidas de palabras del Papa que Vatican News publicó con el evangelio del VII Domingo de Pascua. La tarjeta acredita Vatican News pero omite la celebración o el evangelio al que corresponde el comentario. El aviso de diferencia depende de que se usen lecturas del Vaticano y no cubre el camino API. | [Vatican News PT, 17 may](https://www.vaticannews.va/pt/palavra-do-dia/2026/05/17.html), Jn 17. [Liturgia Diária, 17 may](https://liturgia.up.railway.app/v2/?dia=17&mes=05&ano=2026), Mt 28. | Mantener las palabras del Papa en ambas fuentes y rotular la celebración o referencia de origen cuando difiera. Enlazar la página fechada de Vatican News desde la tarjeta. |
| A-02 | M | `MassReadingsApi.kt`, `load`; `VaticanGospelFetcher.kt`, `fetch` | Cinco fechas bastan para mostrar dos huecos históricos: Lecturas del Día devuelve 404 en tres, Ave en los dos meses históricos. Cuando el RSS tampoco incluye el día, la página fechada se consulta para extraer el comentario, aunque allí estén las lecturas. | [Lecturas del Día, 5 abr](https://lecturasdeldia.org/2026/04/05/), [Ave, mayo](https://ave-daily.vercel.app/data/readings/2026-05.json), [Vatican News, 5 abr](https://www.vaticannews.va/es/evangelio-de-hoy/2026/04/05.html). | Si se ofrece una fecha pasada, mostrar la cobertura disponible y un enlace directo fechado cuando falten lecturas. Valorar un respaldo de citas con jurisdicción identificada. |
| A-03 | M | `NoticeSelector.kt`, `ObligationDays.on` | Una celebración marcada por el usuario que se traslada a lunes queda excluida por comparar el día con la fecha nominal. En jurisdicciones que confirman obligación en la fecha trasladada, la persona carece de modo de programar ese día desde este selector. | [Canon 1246 §2](https://www.vatican.va/archive/cod-iuris-canonici/eng/documents/cic_lib4-cann1244-1253_en.html), [USCCB, calendario 2025, notas y 9-XII-2024](https://www.usccb.org/resources/2025cal.pdf). El alcance actual está documentado en el código. | Mantener la selección voluntaria. Permitir configurar una fecha excepcional o enlazar el decreto local al mostrar la fecha trasladada. |

## Comprobaciones dirigidas

37 pruebas pasaron, con cero fallos, repartidas en `LiturgicalCalendarTest`, `LiturgicalRegressionTest`, `MassReadingsApiTest`, `MassBundledReadingsTest` y `NoticeSelectorTest`. El sondeo ejecutó el Kotlin del calendario y comprobó las fechas, rangos, colores y ciclos indicados arriba. No se usó teléfono.
