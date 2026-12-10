# Corrección P1-B — entrega de staging

## Resultado y alcance

Único JSON candidato: **128.json**, ES. Los otros cinco ID quedan sin cambios deliberadamente y no se exportan copias de sustitución. Se considera autorización de José declarada, pero no se utiliza para copiar en bloque textos modernos de web con derechos reservados, conforme a su restricción explícita. No se ha modificado el repo, índice, tracker, progreso, código ni APK; no git ni Gradle. Los cambios se limitan a este directorio.

## 128 — novena-a-san-rafael-arcangel

**Procedencia propuesta para registrar en el tracker/provenance (no se ha editado):** Novena al glorioso príncipe y sagrado arcángel San Rafael: médico y medicina de los dolientes, guía y defensa de los caminantes, abogado y protector de los pretendientes, consuelo y alivio de los afligidos. México, Antigua Imp. de Murguía, 1882, anónima en portada. Wellcome Library / Internet Archive, b2930037x. Facsímil https://upload.wikimedia.org/wikipedia/commons/4/4e/(IA_b2930037x).pdf ; descripción y Public Domain Mark explícita https://commons.wikimedia.org/wiki/File:(IA_b2930037x).pdf ; identificación alternativa https://archive.org/details/b2930037x. Consultado 2026-12-09. Fuente de cuerpo ES: pp. impresas 11–26 (PDF páginas 17–32, numeración humana), portada p. PDF 7. Se visualizaron todas esas páginas y se realizó transcripción manual, con acentos/ortografía usual y unión de palabras partidas por maquetación. No se atribuye autoría ni se reutiliza la adaptación moderna de Reza Conmigo. EN/PT mantienen íntegramente el contenido local, procedencia previa sin resolver.

**Decisión editorial:** adoptar una sola edición histórica completa para el cuerpo de oración ES, en lugar de insertar particulares de un testigo distinto en los comunes abreviados de la app. La edición de 1882 prescribe acto de contrición sin imprimirlo, por lo que se mantiene exactamente el acto que ya existe en repo. Se mantiene la cruz trinitaria inicial/final y la interfaz de petición actual; no se atribuyen estas concreciones al impreso. La rúbrica común de petición de pp.14–15 queda representada por el marcador digital ya existente. Los preliminares históricos y advertencias (pp. 2–10) y plegaria independiente opcional tras p.26 no forman parte de los nueve cuerpos diarios: no se han incluido. No se ha añadido letanía ni otra familia de oración. El texto histórico contiene expresiones devocionales propias de su época; verificar pastoralmente, sin afirmar aprobación moderna ni modificarlo en silencio.

### Cambios exactos

- En cada D1–9: sustituir los comunes ES abreviados por los comunes de pp.11–18 de la edición de 1882, manteniendo prefijo local del acto de contrición, la cruz y el marcador. La inicial condicional ahora concluye con Amén y conserva la referencia a salud (no vida).
- La oración del coro angélico se coloca ANTES de los tres PN / tres AM. Según rúbrica p.18 se sustituye esa oración cada día, no se duplica la D1. Se normaliza la rúbrica de repetición (tres de cada una).
- Restaurar oración común al arcángel tras esa rúbrica (pp.13–14). Mover el marcador a continuación de la oración común, conforme a la rúbrica pp.14–15.
- Reemplazar la oración final mariana de la variante abreviada por la propia de la edición de 1882 (pp.15–17). Restaurar conmemoración/antífona, V/R y colecta (pp.17–18).
- Cambiar sólo 18 valores: days[0..8].prayer.es y days[0..8].meditation.es. Sin cambios en theme, scripture, dayNumber, intentionGuidance, campos EN/PT, estructura de objeto o metadatos/índice. Rótulos diarios en cuerpo ES; theme permanece intacto.

| Día | Particular de 1882 | Páginas impresas | Modificación |
|---|---|---|---|
| 1 | Ángeles, guarda y protección | 12 | Sustituido por lectura de facsímil |
| 2 | Negocios y obligaciones | 18–19 | Restaurado; conservar “ángeles” del impreso (no corregir a arcángeles) |
| 3 | Príncipes, luz e instrucción | 19–20 | Restaurado |
| 4 | Potestades, pureza | 20–21 | Restaurado |
| 5 | Virtudes, prodigios | 21–22 | Restaurado |
| 6 | Dominaciones, obediencia | 22–23 | Restaurado |
| 7 | Tronos, providencia | 23–24 | Restaurado |
| 8 | Querubines, sabiduría | 24–25 | Restaurado; conservar redacción particular del impreso |
| 9 | Serafines, caridad | 25–26 | Restaurado |

No es una edición diplomática carácter por carácter. Se mantienen lecturas peculiares del impreso en vez de completar o corregir por analogía (por ejemplo D2 “ángeles”, D7 “ofrecimientos”, D8 sólo méritos de Rafael). La oración final mariana propia de 1882 incluye lenguaje histórico confesional; revisión pastoral recomendada. No se afirma que EN/PT correspondan a la misma edición.

## Sin cambios — estado y provenance propuestas

| Archivo / idioma investigado | Motivo específico | Fuente candidata / siguiente paso |
|---|---|---|
| 096 ES | Edición completa salesiana moderna; oración final con reformulación del Rector Mayor. No se hallaron los nueve particulares íntegros en repo ni edición PD equivalente. | Salesianos Paraguay 22-01-2017, EWTN novena completa; usar edición autorizada facilitada por José, resolver rúbrica. No traducir ES sobre EN/PT. |
| 122 EN | Fuente basilical completa publicada en web moderna; D5 título discordante y D8 truncado. No reconstruir el final. | https://santoninodecebubasilica.org/pray/9-days-novena-to-st-pedro-calungsod/ ; solicitar copia íntegra autorizada/archivo fuente. |
| 127 ES/EN/PT | Deeter, copyright explícito Associazione Pier Giorgio Frassati; PDFs de 2025 autorizados para el editor, no una licencia abierta para su reproducción aquí. | https://www.frassatiusa.org/novena-prayers ; edición de 1994, versión 2025 EN/ES. Usar copia autorizada proporcionada por José; PT completo pendiente. |
| 132 PT | Edición parroquial reciente, autor y traducción bíblica pendientes; no hay nueve particulares locales completos. No corregir aisladamente el marcador simulando edición completa. | https://www.paroquiasaosebastiao.org.br/site/novena-de-sao-sebastiao/ ; solicitar material autorizado, incluidas lecturas. |
| 210 PT | La edición 2021 revisada por Christo Nihil Praeponere está completa pero web con derechos reservados; original de dominio público no acreditado. Hallado testigo impreso de 1964 con las meditaciones y variantes, sin prueba suficiente de autor/PD ni acceso fiable al original. | https://padrepauloricardo.org/blog/novena-em-honra-ao-sagrado-coracao-de-jesus ; https://pt.scribd.com/document/424110142/Manual-de-oracoes-do-coracao-de-Jesus (pp.150ss, corroboración histórica, no licencia ni fuente de transcripción); procurar ejemplar PD o material autorizado. ES/EN fuera de alcance. |

Se exploraron assets de novenas, devociones y oraciones y las herramientas locales de importación. El exportador histórico requiere git, excluido expresamente; no se ejecutó. No se hallaron los particulares ausentes en materiales locales consultados. La ausencia de una copia en esa búsqueda no prueba que no exista otra fuente. No se copiaron cuerpos modernos desde web.

## Pruebas estáticas ejecutadas

Parseo de JSON de las seis entradas (staging sólo para 128), correspondencia única de bodyFile a ID en index, dayNumber exactamente 1..9, campos no vacíos, igualdad prayer/meditation para ES/EN/PT de cada día, comparación de todos los campos diarios y lenguas ajenas a los cambios, unicidad sensible a mayúsculas. Para 128: orden de secciones comprobado en los nueve cuerpos ES, exactamente un marcador digital y una rúbrica explícita 3 PN + 3 AM por día. No se verificó reconocimiento de la rúbrica por contador UI, ejecución, render, TTS ni APK; comprobarlo al integrar. No se ha alterado la persistencia de progreso.

| ID/archivo | Staged | Días | Únicos ES/EN/PT | Campos modificados | Resultado |
|---|---|---:|---|---:|---|
| 096 | no | 9 | 1/1/1 | 0 | Original parsea, repetición pendiente |
| 122 | no | 9 | 1/1/1 | 0 | Original parsea, repetición pendiente |
| 127 | no | 9 | 1/1/1 | 0 | Original parsea, repetición pendiente |
| 128 | sí | 9 | 9/1/1 | 18 | PASS ES, resto preservado |
| 132 | no | 9 | 1/1/1 | 0 | Original parsea, repetición pendiente |
| 210 | no | 9 | 9/1/1 | 0 | Original parsea, repetición PT pendiente |

SHA256 del original 128: B92195C8C2F6BE7199981D0B6BAF8E73BE5BA2BC61984DA5DE70175A70444301.
SHA256 de staging 128: C756BC54591E034C0CF4CC8C10F86BF95FF4B08FCB23B0750413C221DA5D7804.
Codificación UTF-8 sin BOM; JSON completo serializado compacto. 142957 bytes. Resultado de comparación estructural no equivale a prueba de UI ni certificación de permisos de las entradas aplazadas.
