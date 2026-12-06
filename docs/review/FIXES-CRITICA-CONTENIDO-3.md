# Crítica de contenido 3 · `integ/fixes3`

Comparé `wt-fix` (`67411f70`) con `origin/CatholicGPT`. Trabajé en modo de solo lectura: no ejecuté Gradle ni edité nada.

Fuentes que descargué hoy: el Compendio, apéndice A, en ES y PT, de vatican.va, y las 27 URL del lote de santos, todas con respuesta 200 salvo una.

Los hashes de `012.json` y `222.json` coinciden con `app/src/test/resources/novena-body-hashes.json`.

## Veredictos

| Entrega | Veredicto |
|---|---|
| 1 · Codex, contenido de la revisión 2 | APROBADO CON CAMBIOS (1 M, 4 L) |
| 2 · Unificación CEC/CIC | APROBADO CON CAMBIOS (2 M, 3 L) |
| 3 · Chaty, santos de América, lote 1 | APROBADO CON CAMBIOS (1 M, 5 L) |

## 1 · Codex: contenido de la revisión 2

**Salve, título ES: RESUELTO.** `PrayerAndNovenaData.kt:573` dice «Salve».

**Fuentes de la Salve y el Regina Caeli: RESUELTO.** `details-a.json:537` y `:566` citan en ES «Compendio del Catecismo, apéndice A.».
- **L.** El `source` ES de la Salve ya no menciona la Liturgia de las Horas ni el Enchiridion (17 §2, 3°), y EN y PT sí. El `approval` conserva el Enchiridion, así que no se pierde el respaldo, pero se rompe la paridad. Propuesta: «Compendio…, apéndice A; Liturgia de las Horas, Completas; Enchiridion 1999, conc. 17 §2, 3°».
- **L, preexistente.** El `approval` ES del Regina Caeli dice «Concesión parcial del Enchiridion». Debe decir «Indulgencia parcial», como EN y PT.

**Credo ES: RESUELTO.** Comparé `PrayerAndNovenaData.kt:887-888` con el Compendio ES y la coincidencia es exacta (`==` True). Incluye «de todo lo visible y lo invisible» y «Confieso que hay un solo Bautismo».

**Credo PT: NO RESUELTO, M.** `:887-888` corrigió «Professo», «que há de vir» y «Por Ele todas as coisas foram feitas». Aun así, el texto no es ninguno publicado. Frente al Compendio PT quedan unas diez diferencias que no son solo de ortografía:

| App | Compendio PT |
|---|---|
| «Por nós, homens, e por nossa salvação» | «E por nós homens e para nossa salvação» |
| «E por obra do Espírito Santo se encarnou no seio» | «E encarnou pelo Espírito Santo, no seio» |
| «Foi crucificado por nós» | «Também por nós foi crucificado» |
| «segundo as Escrituras» | «conforme» |
| «subiu ao céu; está sentado» | «subiu aos Céus, onde está sentado» |
| «Com o Pai… e falou pelos profetas» | «e com o Pai… Ele que falou» |
| «Igreja, uma» | «Igreja una» |
| «para remissão» | «para a remissão» |
| «Espero» | «E espero» |

El problema de fondo es la etiqueta. `details-a.json:858` da como fuente el Compendio y a la vez dice «formulação devocional em português brasileiro». Es contradictorio, porque presenta un texto propio como si viniera del Compendio, y choca con la regla de usar solo textos reales.
- Corrección propuesta: el texto literal del Compendio con ortografía brasileña («Unigênito», «há de vir», «Batismo», «Amém»), etiquetado «Compêndio, apêndice A (ortografia brasileira)».
- Alternativa: el texto del Missal Romano de la CNBB, citado como tal.

**L, preexistente.** El Credo EN no es el texto del Missal ICEL: por ejemplo, «the almighty Father… of everything visible and invisible» o «I await». Sin embargo, `details-a.json:857` dice «Roman Missal». Hay que etiquetarlo como versión propia o sustituirlo por un texto publicado.

**Teresita: RESUELTO, con una L.**
- `teresita-24-glorias.json:72-79` añade `historicalNote` en tres idiomas, con su fuente.
- `ChapletCatalog.kt:203` la carga, y `ChapletUi.kt:349-353` la muestra en la hoja de información.
- **L.** El encabezado que se muestra es «Nota histórica», aunque la nota no es histórica: explica el formato.
- **L.** La nota no dice que el lector omite las invocaciones ni dónde encontrarlas. Las `notes` internas sí lo decían. Propuesta: añadir «Las invocaciones no se incluyen; consúltalas en el tríptico» en los tres idiomas.

**Aguinaldos 222: RESUELTO.** En `index.json`, el patrono ES es «Navidad». En los 9 días de `222.json`, el PT cambia «Gozos» por «Alegrias», y es el único cambio. El hash coincide.

**MercyPracticeGuide: RESUELTO.**
- `:58-60`: la referencia «($diary 1209–1229)» va ahora tras «reza la novena», y la Coronilla queda sin cita.
- `:89-91`: el Diario 796 sigue en el bloque de la Coronilla («Para la novena de coronillas…») y se identifica como revelación privada en los tres idiomas.

**Fuera de esta entrega:** el día 8 de la novena 012 en PT ya reproduce el texto oficial del n.º 2697 («frequente despertador»).

## 2 · Unificación CEC/CIC

Revisé las 638 sustituciones «CIC→CEC» del diff, una por una y con su contexto. **No encontré ningún canon convertido en CEC.** Comprobé los números ambiguos:
- 915–916: consejos evangélicos;
- 1250–1252 y 1255–1257: bautismo de niños;
- 1324–1327: la Eucaristía;
- 1233 y 1244, junto a «Código…, can. 97 §2»;
- 1454–1460, junto a «can. 988»;
- 907, junto a «canon 212 §3». CEC 907 cita ese canon, así que es correcto.

Los cánones quedan bien etiquetados en ES:
- `FridayPenance.kt:23,29,34` («CIC 1245, 1252», «1251–1252», «1253»);
- `BeginnerJourneyScreen.kt:222-223` («CIC cc. 844 §1, 916», «cc. 916, 988 §1»);
- `CatholicQuestionsData.kt` (c. 916, 919, 1085, 1141…).

Los campos neutros (`basis` de Confesión, `sources` de Profundizar y de procedencia, `catechismRefs`) se escriben «CEC» y se localizan al pintarlos con `AppLanguage.catechismReference` (`Language.kt:18`). Los usos están en `ConfessionScreen.kt:81`, `DoctrineQuestions.kt:1101`, `PrayersAndNovenasScreen.kt:2519` y `ScriptureStudyScreen.kt:761`. Funciona.

**NO RESUELTO, M.** `TemptationGuidesPartB2.kt:21` (ES): «…obligación de justicia y caridad (CIC 2443-2449)». Es el Catecismo y debe decir CEC. Ese archivo tiene 6 CEC frente a 8 CIC; los demás tienen 7 y 7.

**NUEVO PROBLEMA (preexistente, sin tocar), M.** `novenas/provenance/p4.json:2372` (EN): «(CCC 1438; CCC can. 1251)». Atribuye un canon al Catecismo. Debe decir «CCC 1438; Code of Canon Law, can. 1251».

**L.** `p4.json:2371` (ES) dice «CDC 1251» y debería decir «CIC, c. 1251». `:2373` (PT) dice «CDC 1251» y debería decir «Código de Direito Canônico, cân. 1251».

**L.** `DoctrineQuestions.kt:893,895,903,905`: el texto visible del nivel de fundamentación dice «(CCC)» en ES y en PT. Debe usar CEC en ES y CIC en PT. Además, el PT dice «detetada», que es la grafía europea; en Brasil se escribe «detectada».

**L, informativo.** En ES, `CatechismScreen.kt:176` y `ScriptureStudyScreen.kt:132` siguen aceptando «CIC n» como búsqueda en el Catecismo. Se hace por compatibilidad, pero ahora un «CIC 916» en ES (canon) abriría el CEC 916.

**L, preexistente.** Algunas fuentes neutras están en español: por ejemplo, `p1.json:56` dice «Catecismo de la Iglesia Católica (CEC) 668–672». En EN se mostraría «Catecismo de la Iglesia Católica (CCC)».

Comprobé también PT y EN: no hay «CEC» en PT ni «CIC» o «CEC» en EN, salvo los casos anteriores. En PT, los cánones van como «cân.» o con «Código de Direito Canônico» escrito completo.

## 3 · Chaty: santos de América, lote 1 (`sa/saints-world-americas.json`)

Contrasté cada ficha con causesanti.va, la homilía o el decreto de vatican.va y el calendario propio de cada país.

| Santo | Canonización | Fecha | Biografía | Estado |
|---|---|---|---|---|
| Acutis | León XIV, 7-9-2025 ✓ | 12 oct, memoria del Dicasterio ✓ | ✓ (Londres 1991, leucemia 2006) | OK |
| Frassati | León XIV, 7-9-2025 ✓ | 4 jul ✓ | ✓ (laico dominico, †1925) | OK |
| J. G. Hernández | León XIV, 19-10-2025 ✓ | 26 oct, Dicasterio ✓ | ✓ | ver M y L |
| Rendiles | León XIV, 19-10-2025 ✓ | 9 may, Dicasterio y CEV ✓ | ✓ (sin brazo izquierdo; separación en 1965) | L |
| Troncatti | León XIV, 19-10-2025 ✓ | 25 ago, Dicasterio ✓ | ✓ | ver M |
| Mama Antula | Francisco, 11-2-2024 ✓ | 7 mar, Dicasterio ✓ | ✓ | L |
| Brochero | Francisco, 16-10-2016 ✓ | 16 mar, fiesta argentina según la CEA ✓ | ✓ (lepra, ceguera, †26-1-1914) | OK |
| Hurtado | Benedicto XVI, 23-10-2005 ✓ | 18 ago, Chile ✓ | ✓ | L |
| Teresa de los Andes | Juan Pablo II, 21-3-1993 ✓ | 13 jul, fiesta del calendario propio de Chile ✓ (el Dicasterio da el 12 abr) | ✓ | OK |
| Laura Montoya | Francisco, 12-5-2013 ✓ | 21 oct, memoria obligatoria en Colombia ✓ (verificado en cec.org.co) | ✓ («pedagogía que respetaba su cultura», homilía) | L |

En ninguna ficha hay citas, patronazgos ni milagros inventados: `quote: null` y patronazgos vacíos. Ninguno de los 10 está repetido en `saints-q1..q4` ni en el lote AAO.

**M.** El `observance` de Hernández (`:99-103`) y Troncatti (`:183-187`) no dice dónde se celebra ni que no es memoria universal. Solo dice «fecha indicada por el Dicasterio», que puede leerse como si fuera una memoria universal, y el plan exige decirlo siempre. Propuesta:
- Hernández: «Memoria en Venezuela el 26 de octubre (fecha del Dicasterio); no figura en el Calendario Romano General».
- Troncatti: lo mismo, con Ecuador.

**L.** Rendiles (`:142`), Mama Antula (`:225`) y Hurtado (`:310`) nombran el país, pero no dicen que no sean universales. Conviene añadir la misma coletilla que Acutis y Frassati.

**L.** `:419`: `mail.cec.org.co` no responde (código 000). La misma página funciona en `https://www.cec.org.co/…`.

**L.** Mama Antula (`:232`, `:246`):
- usa `press.vatican.va/content/…`, cuando la URL canónica es `www.vatican.va/content/francesco/es/homilies/2024/…`;
- su tercera fuente, el encuentro de Quilmes, solo menciona de pasada la fecha del 7 de marzo. Basta con el Dicasterio.

**L.** Hurtado no cita una fuente para el 18 de agosto. Hay que añadir `iglesia.cl/795-calendario-propio-de-chile.htm`, que lo recoge como memoria. Es una página antigua y todavía dice «Beato», pero la fecha es válida.

**L.** Hernández:
- «Exploró la posibilidad de una vocación religiosa» se queda corto: según el Dicasterio, ingresó en 1908 en la Cartuja de Farneta, como fray Marcelo, y salió a los nueve meses por motivos de salud. Propuesta: «Ingresó en la Cartuja de Farneta (1908), pero volvió por motivos de salud».
- Paridad: EN (`:111`) y PT (`:112`) añaden una frase final que no está en ES («never be reduced to… an ability to pay»).

## Cambios que pido

- **Codex:** Credo PT, literal y bien etiquetado (M); fuente ES completa de la Salve, «Indulgencia parcial» en el Regina Caeli, etiqueta del Credo EN, y encabezado y aviso de omisión en Teresita (L).
- **CEC/CIC:** `TemptationGuidesPartB2.kt:21` (M); `p4.json:2371-2373` (M en EN, L en ES y PT); `DoctrineQuestions.kt:893-905` (L).
- **Chaty:**
  - `observance` de Hernández y Troncatti (M), y coletilla de no universal en tres fichas más (L);
  - URL de cec.org.co (L);
  - fuentes de Mama Antula y Hurtado (L);
  - Cartuja de Hernández y paridad de su biografía (L).
