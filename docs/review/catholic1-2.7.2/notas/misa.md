# MISA · Auditoría crítica Catholic1 2.7.2 (Leer → Misa, guía paso a paso, Evangelio para orar, Liturgia de las Horas)

Revisor: subagente crítico (IA). Checkout de solo lectura `/home/claude/catholic-hermes` (commit de auditoría f752aa4 sobre bb112e6e).
Método: inspección estática del código Kotlin, lectura de pruebas existentes y consulta de fuentes web oficiales o de los
proveedores que usa la app. No se compiló ni se ejecutó ninguna prueba: no hay SDK de Android aquí y `kotlinc` no está.
`curl` hacia vaticannews.va está bloqueado por el proxy; las páginas se leyeron con WebFetch, que resume el contenido con un
modelo pequeño. Por eso las citas web son extractos devueltos por esa herramienta, no copias en bruto. Una revisión por IA
no es una aprobación eclesiástica ni una revisión teológica humana.

Leyenda: PASS · FAIL · PARTIAL · BLOCKED · HW (hardware requerido). Métodos: inspección estática / cálculo / fuente externa.

## Evidencia web obtenida (fuente externa)

| # | URL consultada | Qué devolvió (resumen de WebFetch) |
|---|---|---|
| W1 | https://www.vaticannews.va/en/word-of-the-day.rss.xml (copia del 21-dic 22:45 UTC) | Ítems del 7 al 21-dic. 20-dic: «A reading from the Second Book of Samuel» (7:1-5, 8b-12, 14a, 16); «A reading from the Letter of St. Paul to the Romans» (16:25-27); Lucas 1:26-38. El 21-dic no trae comentario papal. Todavía no hay ítem del 22-dic. |
| W2 | https://www.vaticannews.va/es/evangelio-de-hoy.rss.xml (copia del 22-dic 19:52 UTC) | 22-dic: «Lectura del primer libro de Samuel» 1 Samuel 1, 24-28 y Lucas 1, 46-56. 21-dic: Cantar 2, 8-14 (EN trae Sofonías 3,14-18a). 20-dic: «Lectura del segundo libro de Samuel…», «Segunda lectura» Romanos 16, 25-27. |
| W3 | https://www.vaticannews.va/es/evangelio-de-hoy/2026/06/03.html | «Lectura de la segunda carta del apóstol san Pablo a Timoteo» · 2 Timoteo 1, 1-3. 6-12 · Marcos 12, 18-27 |
| W4 | https://www.vaticannews.va/en/word-of-the-day/2026/06/03.html | «A reading from the Second Letter of St. Paul to Timothy 1:1-3, 6-12» · «The words of the Popes» |
| W5 | https://www.vaticannews.va/pt/palavra-do-dia/2026/06/03.html | «Início da Segunda Carta de São Paulo a Timóteo» · cita «1,1-3.6-12» · «Proclamação do Evangelho de Jesus Cristo segundo Marcos» «12,18-27» |
| W6 | https://www.vaticannews.va/pt/palavra-do-dia/2026/12/21.html | Primera lectura «Leitura do Cântico dos Cânticos 2,8-14» · Lucas 1,39-45 |
| W7 | https://www.vaticannews.va/es/evangelio-de-hoy/2025/12/25.html | Navidad: una sola Misa, la del día. Isaías 52, 7-10; Hebreos 1, 1-6; Gospel «Juan 1, 1-18 o 1, 1-5. 9-14» |
| W8 | https://www.vaticannews.va/es/evangelio-de-hoy/2026/04/04.html | Sábado Santo 2026: Hb 4,1-16 y Mt 27, 62-66. No son lecturas de la Vigilia. |
| W9 | https://www.vaticannews.va/es/evangelio-de-hoy/2026/05/14.html y /en/word-of-the-day/2026/05/14.html | La Ascensión, el jueves 14-may-2026 (Hch 1,1-11; Ef 1,17-23; Mt 28,16-20). Coincide con `CalendarRules()` por defecto (`ascensionOnSunday=false`). |
| W10 | https://lecturasdeldia.org/2026/12/22/ | «Feria del 17-24 de Diciembre (22 dic)»: Primera Lectura 1 Sam 1, 24-28; «Salmo Responsorial» 1 Sam 2, 1. 4-5. 6-7. 8abcd (R.: cf. 1a); Aclamación; Evangelio Lc 1, 46-56; canonical correcto. (La URL de 2026/07/25 dio error de cliente.) |
| W11 | https://ave-daily.vercel.app/data/readings/2026-12.json | 20-dic: 2 Sam 7 / Ps 89 / Rom 16 / Lk 1:26-38. 22-dic: «Responsorial Psalm» con c «1 Samuel 2:1…», b «1SA». 25-dic: solo la Misa del día (4 entradas). Archivo de 2027-03: Ramos sin Evangelio de la procesión. |
| W12 | https://liturgia.up.railway.app/v2/?dia=22&mes=12&ano=2026 | «3ª feira da 4ª Semana do Advento»; primeiraLeitura 1Sm 1,24-28; **salmo referencia "Sl 1Sm 2"**; evangelho Lc 1,46-56 |
| W13 | https://bible.usccb.org/bible/readings/122726.cfm | Sagrada Familia 2026: lectura 1 Sir 3 **o** Gen 15; salmo 128 **o** 105; un mismo Evangelio, Lc 2:22-40 (o la forma breve) |
| W14 | iBreviary `breviario.php?lang=es&s=lodi&date=2026-12-25` | Laudes con el invitatorio de Navidad «A Cristo, que por nosotros ha nacido…». La página no muestra la fecha. |
| W15 | iBreviary `lang=es/en/pt&s=vespri&date=2026-12-22` | Vísperas con la antífona del Magníficat «Oh Rey de las naciones…», «O King of all the nations», «Ó Rei das nações…». El texto en PT es de Portugal. |
| W16 | iBreviary `lang=es&s=compieta&date=2026-12-22` | Completas con el Sal 142, 1-11 y la lectura 1 Pe 5, 8-9, propios del martes. El 22-dic-2026 es martes. |
| W17 | iBreviary `lang=es&s=lodi&date=2026-12-22` | Laudes. Invitatorio «Hoy sabréis que vendrá el Señor…» y antífona del Benedictus «En cuanto tu saludo llegó…». No se pudo contrastar con la LH oficial. |
| W18 | https://www.vigiliadafe.com.br/liturgia-das-horas?hora=laudes | Laudes del «4ª Semana do Advento — Terça-feira (22 de dezembro)», sin muro de pago. No se confirma que el parámetro `hora` sirva para algo. |
| W19 | IGMR ES, vatican.va (URL de la guía) | Es la IGMR, con el cap. II (nn. 27-90). En el n. 43 se pide arrodillarse durante la consagración salvo causa razonable. |
| W20 | https://liturgia.pt/docs/igmr_21.php (URL PT de la guía) | **BLOCKED**: error de cliente desde este entorno. |
| W21 | https://www.catholicculture.org/culture/library/view.cfm?recnum=10842 | Normas Universales sobre el Año Litúrgico, n. 3: «the celebration of Sunday and of Solemnities begins already on the evening of the previous day». |
| W22 | https://www.usccb.org/prayers/o-antiphons-advent (resultado de búsqueda) | Referencia de las antífonas «O» (22-dic: O Rex Gentium). |

Un código HTTP 200 no prueba que el contenido sea correcto. Por eso arriba se describe lo que muestra cada página.

---

## Hallazgos (priorizados)

### MISA-01 · P1 · El encabezado «segunda carta / Second Letter / Second Book / tercera carta» clasifica la 1.ª lectura como 2.ª o como variante
1. **ID:** MISA-01
2. **Severidad:** P1
3. **Pantalla:** Leer → Misa (las tres fuentes); también Orar → Quiero rezar con el Evangelio
4. **Ruta:** Leer → Misa → Fuente · Vaticano / Mixta
5. **Pasos:** abrir la Misa el 3-jun-2026 (ES, EN o PT) o el 20-dic-2026 (EN), con Vatican News disponible.
6. **Esperado:** la 2 Tim (o 2 Sam) es la *primera* lectura. En Mixta se añade el salmo de la API. No aparece el aviso de lecturas que faltan. En una feria corroborada, el Evangelio se confirma para la oración.
7. **Observado (por código):** `slots()` asigna `Slot.SECOND` a cualquier encabezado que *contenga* «segunda», «second» o «reading 2», y `null` a los que contienen «tercera», «terceira» o «third». Consecuencias:
   - 3-jun ES/EN/PT: los roles quedan `[SECOND, GOSPEL]`, sin FIRST.
     - `hasCoreMassReadings` da false y aparece «Aquí pueden faltar lecturas…».
     - En Mixta, `apiPsalmFor` exige FIRST: no se añade el salmo y aparece «Sin salmo de …: no se pudo confirmar que sea de la misma Misa».
     - `sameWeekdayReadings` devuelve null si hay SECOND, así que no hay CORROBORATED ni `ResolvedGospel`, y la oración con el Evangelio cae al pasaje estable.
   - 20-dic-2026 EN (IV domingo de Adviento): los roles quedan `[SECOND, null, GOSPEL]`.
     - `hasMassVariants` da true, así que `allowsOrdinaryGuide` da false. En un domingo ordinario desaparece «Seguir paso a paso» y se muestra el aviso especial.
     - La evidencia queda UNCONFIRMED: aparece el aviso local y el Evangelio no se confirma.
   - Afecta también a «Third Letter of John» / «tercera carta de san Juan» (sábado de la semana 32 del T.O., año II) y a los libros 2 Re/2 Sam/2 Cr/2 Mac en EN.
8. **Evidencia:** `MassReadingSelection.kt:41-50`: `listOf("tercera", "terceira", "third").any(heading::contains) -> null` y `listOf("segunda", "second", "reading 2").any(heading::contains) -> Slot.SECOND`. Encabezados reales en W1, W3, W4 y W5. Las líneas 65-68 (`hasCoreMassReadings`), 272-275 (`hasMassVariants`), 315 y 453 dependen de esa clasificación.
9. **Archivo y líneas:** `app/src/main/java/com/example/data/news/MassReadingSelection.kt:33-53`. Efectos en `BibleScreen.kt:2453-2455` (guía ordinaria) y 2665-2674 (aviso).
10. **Causa probable:** se detecta el ordinal de la *lectura* por subcadena, y confunde el ordinal del *libro* o la *carta*.
11. **Solución:** clasificar SECOND o «tercera» solo con etiquetas litúrgicas ancladas al inicio, por ejemplo `^(segunda lectura|second reading|segunda leitura|reading 2)\b` y `^(tercera lectura|third reading|terceira leitura)\b`. El resto debe ir por orden de aparición.
12. **Riesgo de regresión:** medio. Afecta a la fusión, a la evidencia, a la Vigilia y a la guía. Hay que repasar `MassPolicyTest`, `MassVaticanSourceTest`, `MassGuideJourneyTest` y la Vigilia pascual PT/ES.
13. **Esfuerzo:** S
14. **Dependencias:** ninguna
15. **Prueba de aceptación:** ver `PROPUESTA DE PRUEBA: MassHeadingSlotTest`. Además: el 20-dic EN se ofrece «Follow step by step» y no aparece `mass_local_note`.

### MISA-02 · P1 · PT «Início da … Carta» (y ES «Comienzo de la …») no se reconoce como encabezado: en PT se pierde la 1.ª lectura entera
1. **ID:** MISA-02
2. **Severidad:** P1 (solo PT, en los días en que un libro empieza con el femenino «da»)
3. **Pantalla:** Leer → Misa, PT
4. **Ruta:** Leer → Misa → Fuente · Vaticano
5. **Pasos:** idioma PT, fecha 3-jun-2026 (W5) o cualquier día cuyo encabezado sea «Início da (Primeira/Segunda) Carta…» o «Início da Profecia…».
6. **Esperado:** dos secciones, la 1.ª lectura (cita «1,1-3.6-12») y el Evangelio.
7. **Observado (por código):**
   - `HEADING` solo acepta `(Início|Começo|Princípio)\s+do\s+(livro|…Evangelho)`. «Início **da** Segunda Carta…» no coincide.
   - Tampoco cumple `CITATION`, porque tiene más de 30 letras antes del número.
   - Como `heading == null`, se descartan esa línea, la cita aislada «1,1-3.6-12» (`BARE_CITATION` exige un encabezado previo) y todo el cuerpo de la lectura hasta «Proclamação do Evangelho…».
   - En ES, «Comienzo de la carta…» tampoco coincide, pero se salva porque la línea siguiente trae el nombre del libro («Filipenses 1, 1-11», recurso `vaticangospel_es.rss.xml:51-52`).
8. **Evidencia:**
   - `VaticanGospelFetcher.kt:118-125` y 187-207.
   - W5: encabezado PT real y cita sin libro.
   - Formato PT del feed, con el encabezado en su propio `<p>` y la cita aislada («10,9-18»), en `app/src/test/resources/vaticangospel_pt_20261130.rss.xml:37-38`.
   - Limitación: el ítem RSS del 3-jun ya no está en el feed; la estructura se infiere de la página y del formato documentado en el recurso.
9. **Archivo y líneas:** `app/src/main/java/com/example/data/news/VaticanGospelFetcher.kt:118-125`
10. **Causa probable:** la expresión regular solo cubre el masculino «do/del».
11. **Solución:** `(Comienzo|Principio)\s+de(l|\s+la)\s+…`, `(Início|Começo|Princípio)\s+d[oa]\s+…`, o aceptar cualquier `^(Início|Começo|Princípio|Comienzo|Principio)\s+d(o|a|el|e la)\b`.
12. **Riesgo de regresión:** bajo
13. **Esfuerzo:** S
14. **Dependencias:** ninguna
15. **Prueba de aceptación:** ver `PROPUESTA DE PRUEBA: VaticanInicioHeadingTest`.

### MISA-03 · P2 · PT: «Leitura do Cântico dos Cânticos» se trata como salmo o cántico responsorial
1. **ID:** MISA-03
2. **Severidad:** P2
3. **Pantalla:** Leer → Misa, PT
4. **Ruta:** Leer → Misa
5. **Pasos:** PT, 21-dic-2026 (W6). También el 22-jul (Santa María Magdalena), cuya 1.ª lectura puede ser Ct 3,1-4a.
6. **Esperado:** la etiqueta corta es «1.ª leitura» y no aparece ninguna nota de cántico.
7. **Observado (por código):**
   - `slots()` asigna `Slot.PSALM` porque el encabezado contiene «cântico».
   - `shortLessonLabel` devuelve «Cântico», y bajo la *primera lectura* aparece «Hoje este cântico bíblico ocupa o lugar do salmo.».
   - `hasCoreMassReadings` da false, con lo que aparece el aviso de faltantes. En Mixta no se añade salmo, porque no hay FIRST.
8. **Evidencia:** `MassReadingSelection.kt:41` (`"cântico"` en la lista de PSALM); `BibleScreen.kt:2315` y 2775-2779 (la nota); W6.
9. **Archivo y líneas:** `MassReadingSelection.kt:41`; `BibleScreen.kt:2310-2323` y 2775-2779
10. **Causa probable:** detección por subcadena; en PT, el nombre del libro contiene la palabra.
11. **Solución:** excluir «cântico dos cânticos» y «cantar de los cantares», o anclar la detección a los encabezados de respuesta («Salmo», «Cântico» al inicio).
12. **Riesgo de regresión:** bajo
13. **Esfuerzo:** S
14. **Dependencias:** MISA-01 (el mismo arreglo de `slots`)
15. **Prueba de aceptación:** `hasCoreMassReadings([Ct, Salmo, Evangelho]) == true` y la etiqueta es «1.ª leitura» (incluido en la propuesta de prueba 1).

### MISA-04 · P2 · Mixta: el salmo de la API se añade con una coincidencia parcial del Evangelio, sin comprobar celebración ni primera lectura
1. **ID:** MISA-04
2. **Severidad:** P2. Incumple el requisito explícito del dueño: concordancia de celebración **y** de lecturas.
3. **Pantalla:** Leer → Misa → Fuente · Mixta
4. **Ruta:** Leer → Misa → Fuente → Mixta
5. **Pasos:** un día con primeras lecturas alternativas y un mismo Evangelio, por ejemplo la Sagrada Familia del 27-dic-2026 (W13), o un calendario nacional que eleva la celebración a solemnidad con primera lectura propia. Vatican News da una opción y la API la otra.
6. **Esperado:** el salmo solo se añade si coinciden la celebración (o `calendarMatches`) **y** la primera lectura y el Evangelio (y la 2.ª en domingo). Si no, Vatican queda sin salmo y aparece la nota.
7. **Observado (por código):**
   - `apiPsalmFor` solo exige que *algún* rango del Evangelio se solape y que la API tenga un único salmo.
   - En la rama MIXED de `selectMassReadings` no se usan `calendarMatches` ni `allowJoin`, ni la evidencia (UNCONFIRMED pasa), ni `key.special`, ni los títulos.
   - Si la primera lectura difiere, el salmo se añade igualmente y solo se muestra la nota «La API lo propone con otra primera lectura».
   - La prueba existente fija ese comportamiento: `MassReadingSelectionTest.kt:84-87`, caso del 21 de diciembre.
8. **Evidencia:** `MassReadingSelection.kt:401-408` y 450-455; `BibleScreen.kt:2788-2796`; W13 (salmo 128 **o** 105 con el mismo Lc 2:22-40).
9. **Archivo y líneas:** `MassReadingSelection.kt:401-408, 442-460`
10. **Causa probable:** se eligió el Evangelio como identidad suficiente de «la misma Misa».
11. **Solución:**
    - Exigir `sharePassage(FIRST) == true` además del Evangelio.
    - Pasar `calendarMatches` y la evidencia de `resolveMass` (exigir `ve`/`ae` != CONFLICT y `!key.special` o formulario idéntico).
    - Si no se cumple, mantener la nota actual sin insertar el salmo.
    - Cambiar la prueba del 21-dic. Es una decisión de producto: el 21-dic el salmo es el mismo para las dos lecturas, pero eso no se puede verificar en general.
12. **Riesgo de regresión:** medio (habrá menos días con salmo en Mixta)
13. **Esfuerzo:** S-M
14. **Dependencias:** decisión del dueño sobre el caso del 21-dic; MISA-01
15. **Prueba de aceptación:** Mixta con Vatican = [Sir 3, Col 3, Lc 2] y API = [Gen 15, Sal 104(105), Heb 11, Lc 2] devuelve las 3 de Vatican y la nota, sin salmo.

### MISA-05 · P2 · No se avisa de que la Misa vespertina del sábado (o de la víspera de una solemnidad, incluida la Vigilia de Navidad del 24-dic) usa las lecturas del día siguiente
1. **ID:** MISA-05
2. **Severidad:** P2 (usabilidad crítica para quien va por primera vez a la Misa del sábado por la tarde)
3. **Pantalla:** Leer → Misa y la guía «Cómo seguir la Misa»
4. **Ruta:** Leer → Misa (sábado por la tarde o 24-dic por la tarde)
5. **Pasos:** abrir la Misa un sábado a las 19:00.
6. **Esperado:** un aviso breve: «Si vas a la Misa vespertina, se celebra la del domingo; ver lecturas de mañana».
7. **Observado:**
   - La selección va solo por la fecha civil (`MassSelectionKey.isoDate`).
   - `LiturgicalServiceGuidance.forDate` no contempla el sábado ni el 24-dic.
   - El aviso de Navidad solo aparece el 25.
   - No hay ningún texto que diga «anticipada» o «vespertina del sábado» (grep sin resultados).
8. **Evidencia:** `LiturgicalServiceGuidance.kt:18-47`; `MassReadingSelection.kt:224`; norma en W21 (NUAL n. 3).
9. **Archivo y líneas:** `data/liturgy/LiturgicalServiceGuidance.kt`; `BibleScreen.kt:2447-2453`
10. **Causa probable:** el diseño ata la página al día civil (una regla correcta para la fuente), sin una ayuda de navegación.
11. **Solución:** una línea informativa sábados y vísperas de solemnidad, más un botón «Ver lecturas de mañana» que abra la misma vista con la fecha siguiente, sin cambiar la clave de hoy.
12. **Riesgo de regresión:** bajo
13. **Esfuerzo:** M
14. **Dependencias:** decisión del dueño (UX)
15. **Prueba de aceptación:** el sábado aparece la línea con el tag `mass_anticipated_note`; otros días no.

### MISA-06 · P3 · PT API: el cántico del 22-dic llega como «Sl 1Sm 2» y se muestra como «Salmo responsorial»
1. **ID:** MISA-06
2. **Severidad:** P3
3. **Pantalla:** Leer → Misa, PT, fuente API o Mixta
4. **Ruta:** Leer → Misa → Fuente · API
5. **Pasos:** PT, 22-dic-2026.
6. **Esperado:** etiqueta «Cântico» y nota de cántico.
7. **Observado:** `portuguese()` solo cambia la etiqueta a «Cântico» si la referencia no empieza por «Sl ». El proveedor devuelve «Sl 1Sm 2» (W12), así que queda «Salmo responsorial», con una cita anómala y sin versículos. No se ha comprobado a dónde lleva «Ler na Bíblia» con esa cita (PARTIAL).
8. **Evidencia:** `MassReadingsApi.kt:206-208`; W12
9. **Archivo y líneas:** `MassReadingsApi.kt:206-208`
10. **Causa probable:** dato del proveedor no contemplado
11. **Solución:** tratar `^Sl\s+\d?\p{L}{2}` (un libro tras «Sl») como cántico y quitar «Sl ».
12. **Riesgo de regresión:** bajo
13. **Esfuerzo:** S
14. **Dependencias:** ninguna
15. **Prueba de aceptación:** `MassReadingsApi.portuguese` con «Sl 1Sm 2» da el encabezado «Cântico».

### MISA-07 · P3 · La guía para principiantes no dice nada de posturas en la plegaria eucarística (arrodillarse en la consagración) ni de las respuestas del pueblo
1. **ID:** MISA-07
2. **Severidad:** P3
3. **Pantalla:** Cómo seguir la Misa → Seguir paso a paso → Liturgia eucarística
4. **Ruta:** Leer → Misa → botón dorado → Seguir paso a paso → Paso 3/4
5. **Pasos:** leer los pasos 1 a 4.
6. **Esperado:** quien va por primera vez sabe cuándo arrodillarse o inclinarse (IGMR 43, con la salvedad local) y que hay respuestas sencillas (por ejemplo, «Amén»).
7. **Observado:**
   - `eucharistBody` y `massParts[2]` no mencionan la postura. Sí se mencionan estar de pie en la entrada y en el Evangelio, y sentarse en la homilía.
   - No se citan respuestas, aunque se remite a la hoja parroquial.
   - Sí hay una advertencia correcta de variación local: «Los textos y las posturas pueden variar».
8. **Evidencia:** `MassGuideCopy.kt:63-73`; `MassBeginnerGuide.kt:358-365`; W19 (IGMR n. 43)
9. **Archivo y líneas:** `ui/screens/MassGuideCopy.kt:57-73`
10. **Causa probable:** brevedad editorial
11. **Solución:** añadir una frase de la app (no un texto litúrgico): «En muchos lugares los fieles se arrodillan durante la consagración; si no es posible, se inclinan (IGMR 43). Sigue a la asamblea.»
12. **Riesgo de regresión:** nulo
13. **Esfuerzo:** S
14. **Dependencias:** revisión editorial humana
15. **Prueba de aceptación:** el paso EUCHARIST contiene la mención en los tres idiomas.

### MISA-08 · P3 · El estado de la guía (paso, panel, oración abierta) usa `remember`, no `rememberSaveable`
1. **ID:** MISA-08
2. **Severidad:** P3
3. **Pantalla:** guía «Cómo seguir la Misa»
4. **Ruta:** guía abierta en el paso 3 → cambiar Día/Noche del sistema, o que el sistema mate el proceso
5. **Pasos:** abrir el paso 3; activar el modo oscuro del sistema (`uiMode` no está en `configChanges`).
6. **Esperado:** se vuelve al paso 3.
7. **Observado (por código):**
   - `MassGuideSession` está en `remember(...)` (`BibleScreen.kt:2456`). `index`, `prayer` y `expanded` también están en `remember` (`MassBeginnerGuide.kt:87-89`).
   - Al recrearse la actividad se pierden el panel y el paso.
   - El giro sí se conserva, porque el manifiesto declara `orientation|screenSize` (`AndroidManifest.xml:61`): PASS para el giro.
   - Además, la sesión se recrea si cambian `resolution.formLabel` u `ordinaryGuide` al llegar una fuente tarde, y entonces se cierra la guía abierta. Con MISA-01 esto ocurre en EN el 20-dic.
8. **Evidencia:** las líneas citadas
9. **Archivo y líneas:** `BibleScreen.kt:2453-2457`; `MassBeginnerGuide.kt:53-67, 87-89`
10. **Causa probable:** estado no guardable
11. **Solución:** guardar `step`, `visible` e `inReading` con un `Saver` y `rememberSaveable(date)`. Recrear la sesión solo si cambia la fecha o la celebración, no el formulario.
12. **Riesgo de regresión:** bajo
13. **Esfuerzo:** S
14. **Dependencias:** ninguna
15. **Prueba de aceptación:** `StateRestorationTester`: paso 3 → restaurar → paso 3 visible.

### MISA-09 · P3 · El ítem de Vatican News del día no existe hasta la medianoche de Roma; al este de Roma no se reintenta solo
1. **ID:** MISA-09
2. **Severidad:** P3
3. **Pantalla:** Leer → Misa
4. **Ruta:** Leer → Misa con la zona horaria del teléfono en UTC+2…+14, poco después de la medianoche local
5. **Pasos:** abrir la Misa a las 06:00 en Manila.
6. **Esperado:** cuando Vatican publique, la página se actualiza o lo sugiere.
7. **Observado:**
   - `parse` busca el enlace con la fecha exacta. En la copia del feed EN de las 22:45 UTC del 21-dic no había ítem del 22 (W1).
   - La app cae a la API o a la selección incluida con aviso: es correcto.
   - Pero el fallo no se memoriza y solo se recarga al tocar «Reintentar» o al volver a entrar. No hay un reintento programado.
8. **Evidencia:** `VaticanGospelFetcher.kt:346-353`; `MassFeeds.kt:38-48`; W1
9. **Archivo y líneas:** `MassFeeds.kt`
10. **Causa probable:** no se planificó para zonas horarias al este de Roma
11. **Solución:** si el resultado es «readings unavailable for date» y la hora de Roma es anterior a la del día pedido, reintentar con un retardo (por ejemplo, cada 15 min mientras la página esté visible).
12. **Riesgo de regresión:** bajo
13. **Esfuerzo:** S
14. **Dependencias:** ninguna
15. **Prueba de aceptación:** un loader falso que falla y luego responde se resuelve sin interacción.

### MISA-10 · P3 · Sábado Santo: los textos que publica Vatican (Hb 4; Mt 27,62-66) se presentan con el formato de lecturas de Misa y el aviso de lecturas faltantes
1. **ID:** MISA-10
2. **Severidad:** P3
3. **Pantalla:** Leer → Misa (pestaña «Misa»), Sábado Santo
4. **Ruta:** Leer → Misa
5. **Pasos:** fecha de Pascua − 1.
6. **Esperado:**
   - Encabezado «Sábado Santo» y aviso de que no hay Misa: ya existe.
   - Los dos textos aparecen como «Lecturas para meditar» y sin el aviso «Aquí pueden faltar lecturas».
7. **Observado (por código):**
   - Etiquetas «1.ª lectura» y «Evangelio».
   - `hasCoreMassReadings` da false, así que aparece «Aquí pueden faltar lecturas. Consulta el misal…» (`BibleScreen.kt:2665-2674`) en un día sin Misa.
   - El título de audio sí es «Sábado Santo».
8. **Evidencia:** W8; `BibleScreen.kt:2447-2452, 2665`
9. **Archivo y líneas:** `BibleScreen.kt:2665-2674`
10. **Causa probable:** el aviso de faltantes no excluye `holySaturday` ni `goodFriday`
11. **Solución:** `if (online && !waiting && !holySaturday && …)`
12. **Riesgo de regresión:** nulo
13. **Esfuerzo:** S
14. **Dependencias:** ninguna
15. **Prueba de aceptación:** en Sábado Santo no aparece la nota de faltantes.

### MISA-11 · P3 · La narración lee la cita en bruto («Sal 71, 1-2. 7-8 (R.: cf. 7)») y el carácter ℟
1. **ID:** MISA-11
2. **Severidad:** P3
3. **Pantalla:** Leer → Misa → Escuchar las lecturas
4. **Ruta:** barra de audio de la Misa
5. **Pasos:** reproducir el salmo de la API ES.
6. **Esperado:** se dice «Salmo 71» o se omite la cita; el ℟ se lee como «Respuesta» o se omite.
7. **Observado (por código):** `speechSegments = heading, citation, text`. No se ha encontrado ninguna normalización del ℟ ni de «(R.: …)» antes del TTS. Cómo suena depende del motor: **HW REQUIRED**.
8. **Evidencia:** `BibleScreen.kt:2423`; `CatholicDataRepository.kt:272-273` (prefijo «℟.»)
9. **Archivo y líneas:** `BibleScreen.kt:2423`
10. **Causa probable:** no hay capa de texto hablado
11. **Solución:** una función `spokenMassSegment()` que quite paréntesis y cifras de versículo y sustituya ℟ por «Respuesta» o «Response».
12. **Riesgo de regresión:** bajo
13. **Esfuerzo:** S
14. **Dependencias:** ninguna
15. **Prueba de aceptación:** una prueba unitaria del segmento hablado sin «(R.:» ni «℟».

### MISA-12 · P3 · La preferencia de fuente empieza en VATICAN hasta que DataStore emite: se lanza una carga inútil y la página parpadea
1. **ID:** MISA-12
2. **Severidad:** P3
3. **Pantalla:** Leer → Misa (y Evangelio para orar)
4. **Ruta:** Leer → Misa, con Mixta o API guardada
5. **Pasos:** arranque en frío con API guardada.
6. **Esperado:** la primera carga ya usa la preferencia guardada.
7. **Observado (por código):** `collectAsState(MassReadingPreference.VATICAN)` crea una clave VATICAN, lanza la carga y la cancela en cuanto llega la preferencia real. El estado intermedio puede mostrar avisos de la otra fuente.
8. **Evidencia:** `BibleScreen.kt:2367`; `PrayerGuides.kt:262-263`
9. **Archivo y líneas:** los mismos
10. **Causa probable:** valor inicial fijo
11. **Solución:** `collectAsState(null)` y no construir la clave hasta tener el valor; o exponer un `StateFlow` precargado.
12. **Riesgo de regresión:** bajo
13. **Esfuerzo:** S
14. **Dependencias:** ninguna
15. **Prueba de aceptación:** un loader contador registra 1 llamada (no 2) al arrancar con API.

### MISA-13 · P3 · Orar con el Evangelio: a medianoche se sustituye el pasaje que se está rezando
1. **ID:** MISA-13
2. **Severidad:** P3
3. **Pantalla:** Orar → ¿Qué puedo rezar hoy? → Quiero rezar con el Evangelio
4. **Ruta:** la de la pantalla
5. **Pasos:** rezar a las 23:59 y esperar al cambio de día (el sondeo es cada 30 s).
6. **Esperado:** se conserva el pasaje abierto, con una invitación a ver el del nuevo día.
7. **Observado (por código):** la `key` incluye `today`. Al cambiar el día se reinician `stableChosen` y `existing`, y se lanza una nueva carga («Consultando…»): el texto que se leía desaparece.
8. **Evidencia:** `PrayerGuides.kt:265-276`
9. **Archivo y líneas:** `PrayerGuides.kt:256-300`
10. **Causa probable:** la oración se ata a la fecha viva
11. **Solución:** fijar la fecha al abrir el panel (`rememberSaveable { today }`) y ofrecer «Evangelio de hoy» si ha cambiado.
12. **Riesgo de regresión:** bajo
13. **Esfuerzo:** S
14. **Dependencias:** ninguna
15. **Prueba de aceptación:** con un reloj simulado, tras pasar la medianoche el pasaje mostrado no cambia.

---

## Comprobaciones

| Área | Comprobación | Método | Resultado | Evidencia |
|---|---|---|---|---|
| Misa A | Clave de fecha: zona del dispositivo, sondeo cada 30 s, `key(date)` reinicia el lector | inspección estática | PASS | `LiturgicalCalendar.kt:900-908`; `CatholicDataRepository.kt:463-479`; `BibleScreen.kt:2356` |
| Misa A | Cambio de fecha o idioma durante la descarga: cancelación + `ensureActive` + `isFor(key)` impiden que una respuesta vieja sobrescriba la nueva | inspección estática | PASS | `MassFeeds.kt:28-79`; `RecentMassFeed.kt:20-34`; `MassReadingSelection.kt:303-307, 334-346`; prueba de cambio ES→EN en `MassVaticanSourceTest:138-148` |
| Misa A | Feed de Vatican: ítem elegido por el enlace con fecha exacta e idioma declarado | inspección estática + fuente externa | PASS | `VaticanGospelFetcher.kt:338-363`; W1, W2 |
| Misa A | Primera lectura y Evangelio en ES/EN/PT (formato normal) | inspección estática + fuente externa | PASS | W2 (22-dic ES); pruebas `VaticanGospelTest`, `VaticanGospelNoHeadingsTest` |
| Misa A | 1.ª lectura de «segunda/tercera carta», «Second Book» | inspección estática + fuente externa | FAIL | MISA-01 |
| Misa A | Encabezado PT «Início da …» | inspección estática + fuente externa | FAIL | MISA-02 |
| Misa A | Cantar de los Cantares (PT) | inspección estática + fuente externa | FAIL | MISA-03 |
| Misa A | Salmo responsorial: Vatican no lo publica; viene de la API (con «℟» y la respuesta) | fuente externa + inspección | PASS | W1/W2 sin salmo; `CatholicDataRepository.kt:260-274` |
| Misa A | Cánticos bíblicos: ES (1 Sam 2 → «Cántico», con nota) y EN Ave (b≠PSA → «Canticle») | inspección + fuente externa | PASS | `MassReadingsApi.kt:128-131, 180-183`; W10, W11 |
| Misa A | Cántico PT «Sl 1Sm 2» | fuente externa | FAIL (P3) | MISA-06 |
| Misa A | Segunda lectura exigida en domingo o si la entrada la tiene | inspección | PASS | `BibleScreen.kt:2372`; `MassReadingSelectionTest:129-131` |
| Misa A | Palabras del Papa: del feed o de la página con fecha (con canonical e idioma); comentario separado de la Escritura; aviso si el Evangelio difiere | inspección + fuente externa | PASS | `VaticanGospelFetcher.kt:94-112, 294-305`; `BibleScreen.kt:2835-2874`; W1 (21-dic sin comentario en el feed) |
| Misa A | Información de fuente y de traducción (Vatican: traducción propia; ES API: Platense; EN API: «World English Bible» en la atribución) | inspección | PASS | `BibleScreen.kt:2817-2833, 2933-2938` |
| Misa A | Texto de la Biblia incluida (Platense) y paso a «La Santa Biblia (San Pablo)» donde la versificación difiere, con aviso | inspección | PASS | `PlatenseVersification.kt`; `BibleScreen.kt:2769-2772` |
| Misa A | Numeración de salmos de la Platense: Hebreo con títulos (Sal 50,3 = «Ten compasión»; Sal 21,2 = «Dios mío…»), casos 66/113/115/147 | cálculo sobre el asset | PASS | `assets/bible/bible_es.json` (Sal 50 v1-2 títulos; Sal 147 con 9 vv); `MassReadingSelection.kt:178-198` |
| Misa A | Referencias complejas «Is 52,13–53,12», «Jn 18,1–19,42», letras a/b, «Sl 24(25)», «Sal 113 A» | pruebas existentes (no ejecutadas) | PASS (estático) | `MassReadingSelectionTest:106-140`; `MassBundledReadingsTest:93` |
| Misa A | Evangelio de Navidad «Juan 1, 1-18 o 1, 1-5. 9-14» (alternativa con «o») | inspección | PARTIAL | `verseConjunction` solo cubre y/e (l. 75); no se comprobó con ejecución si `parseFoundation` lo resuelve; de eso depende la confirmación del Evangelio el 25-dic |
| Misa A | Sal 9B (Hebreo 10) en citas CEE | inspección | PARTIAL | Solo existe el caso especial del 113 A/B. No se encontró ninguna cita «9 B» del CEE para comprobarlo. |
| Misa A | Acceso a TTS (barra, título, pausa) | inspección | PASS / HW | `BibleScreen.kt:2944-2990`; cómo suena: HW |
| Misa A | Cambio de fuente persistido en DataStore | inspección | PASS | `UserPreferencesStore.kt:184-191` |
| Misa A | Caché: un archivo por fuente, idioma y fecha civil; escritura atómica; poda a 7 días; cuerpo vivo antes que caché; «caché del día» visible | inspección | PASS | `VaticanReadingsCache.kt`; `BibleScreen.kt:2814-2815` |
| Misa A | Errores HTTP (no-2xx → null), tiempos de espera de 8/12/15 s + 20 s y 4 s, Reintentar | inspección | PASS | `HttpText.kt:29`; `VaticanNewsFetcher.kt:54-58`; `BibleScreen.kt:2645-2650` |
| Misa A | Sin conexión: selección incluida con etiqueta «lectura personal» y estado vacío honesto | inspección | PASS | `BibleScreen.kt:2638-2664, 2694-2706` |
| Misa A | Ítem de Vatican aún no publicado al este de Roma | fuente externa | PARTIAL | MISA-09 |
| Misa A | Ascensión en jueves (calendario general) = Vatican News | fuente externa | PASS | W9 |
| Misa A | Navidad: Vatican y Ave publican solo la Misa del día; la app avisa de los 4 formularios | fuente externa + inspección | PASS | W7, W11; `LiturgicalServiceGuidance.kt:41-45` |
| Misa A | Domingo de Ramos: Evangelio de la procesión + Pasión; el último Evangelio es el de la Misa | inspección | PASS | `massGospelIndex` l. 55-63; `MassReadingsApi.kt:217-226` |
| Misa A | Jueves Santo: aviso (Misa Crismal en otra fecha) | inspección | PASS | `LiturgicalServiceGuidance.kt:26-30` |
| Misa A | Viernes Santo: «Pasión» en la pestaña, sin Misa, sin guía | inspección + pruebas | PASS | `BibleScreen.kt:613-614, 2533`; `MassGuideJourneyTest:272` |
| Misa A | Vigilia pascual: orden PT (8 salmos) y ES (salmo de la epístola) | inspección | PASS | `MassReadingsApi.kt:188-193, 233-260` |
| Misa A | Sábado Santo (textos de Vatican que no son de la Vigilia) | fuente externa | FAIL (P3) | MISA-10 |
| Misa A | Mixta: el salmo solo si hay concordancia de celebración **y** de lecturas | inspección + fuente externa | FAIL | MISA-04 |
| Misa A | Mixta: no se añade si los Evangelios difieren o hay varios salmos | inspección | PASS | `MassReadingSelection.kt:450-455`; prueba l. 89-92 |
| Misa A | Mixta: 22-dic ES (Vatican + cántico CEE con el mismo Lc 1,46-56) | cálculo sobre W2 y W10 | PASS | se inserta el «Cántico» tras 1 Sam |
| Misa A | Vatican = «Calendario romano general» | fuente externa | PASS | W9 (Ascensión en jueves) |
| Misa B | El botón dorado aparece salvo en Viernes Santo y está separado del selector de fuente | inspección | PASS | `BibleScreen.kt:2589-2624` (chip de menú) y 2625-2629 (cápsula aparte) |
| Misa B | Resumen de la estructura, enlaces oficiales (IGMR ES vatican.va correcta; Compendio) | inspección + fuente externa | PASS | W19; `MassBeginnerGuide.kt:385-405` |
| Misa B | Enlace PT liturgia.pt/igmr_21 | fuente externa | BLOCKED | W20 |
| Misa B | Abrir/cerrar el panel; índice; anterior/siguiente; terminar | inspección | PASS | `MassBeginnerGuide.kt:104-131, 148-161` |
| Misa B | Saltar a una lectura o al salmo y volver al mismo paso (Atrás o «Volver a la guía») | inspección + pruebas | PASS | `BibleScreen.kt:2526-2538, 2958-2961`; `MassGuideJourneyTest:110` |
| Misa B | Sin saltos a filas provisionales mientras se espera | inspección | PASS | `BibleScreen.kt:2530` |
| Misa B | Oraciones antes y después de la comunión; comunión espiritual; textos presentes en los 3 idiomas | inspección + pruebas | PASS | `MassGuideJourneyTest:157-166` |
| Misa B | Si no se comulga: quedarse y rezar, comunión espiritual; c. 916 y c. 919 bien resumidos; no se inventa el gesto de bendición | inspección | PASS | `MassGuideCopy.kt:87-115` |
| Misa B | Posturas en la consagración / respuestas | fuente externa | FAIL (P3) | MISA-07 |
| Misa B | No se presenta como misal oficial («guía breve… pueden variar según el lugar») | inspección | PASS | `MassBeginnerGuide.kt:332-339`; `MassGuideCopy.kt:12-22` |
| Misa B | Giro (configChanges) | inspección | PASS | `AndroidManifest.xml:61` |
| Misa B | Recreación de la actividad o muerte del proceso | inspección | FAIL (P3) | MISA-08 |
| Misa B | Celebraciones especiales: solo el resumen y el aviso (Ramos, Jueves y Sábado Santo, Navidad, variantes) | inspección + pruebas | PASS | `LiturgicalServiceGuidance.kt:15-16`; `MassGuideCalendarTest` |
| Misa B | Domingo ordinario EN con «Second Book» → guía especial por error | inspección + fuente externa | FAIL | MISA-01 |
| Misa B | Misa vespertina del sábado / Vigilia de Navidad | inspección + fuente externa | FAIL (P2) | MISA-05 |
| Misa B | ¿Puede seguirla quien va por primera vez? | juicio | PARTIAL | Se orienta en el orden y en qué hacer en la comunión. Le faltan las posturas, las respuestas y el aviso del sábado por la tarde. |
| Orar C | Evangelio para orar = `ResolvedGospel` de la misma `MassSelectionKey` (fecha, reglas, idioma, edición, preferencia); solo ALIGNED o CORROBORATED | inspección | PASS | `PrayerGuides.kt:249-276`; `MassReadingSelection.kt:366-371` |
| Orar C | Pasaje alternativo Jn 15,9-12 rotulado «No es el Evangelio de hoy» | inspección | PASS | `PrayerGuides.kt:287-294` |
| Orar C | Sin conexión o sin confirmar → pasaje estable; durante la espera, opción de pasaje estable | inspección | PASS | `PrayerGuides.kt:274-282` |
| Orar C | Respuestas tardías / cambio de clave | inspección | PASS | la misma maquinaria `rememberMassFeeds` + `store.read(key)` |
| Orar C | Cambio de fecha mientras se reza | inspección | FAIL (P3) | MISA-13 |
| Orar C | Días con «segunda carta» → no se confirma el Evangelio | inspección | FAIL | MISA-01 |
| Orar C | Diferencias de traducción: el texto es el de la fuente de Misa | inspección | PASS | `DayGospelPassage` con `origin` |
| Orar C | Rutas: duelo, enfermo, familia, volver a la fe y tentaciones, confesión, causa difícil; todos los ids de oración existen | inspección + pruebas | PASS | `PrayerAccompaniment.kt:50-101`; ids en `PrayerAndNovenaData.kt` y `assets/prayers/extra*.json`; `PrayerAccompanimentUiTest:102` |
| Horas D | Enlaces de iBreviary: idioma, hora (lodi/vespri/compieta) y la fecha del teléfono (ISO) | inspección + pruebas | PASS | `PrayerGuides.kt:53-61`; `HoursLinksTest` |
| Horas D | ¿iBreviary respeta `date`? | fuente externa | PASS | W14 (25-dic → invitatorio de Navidad); W15 (22-dic Vísperas «O Rex Gentium» en ES/EN/PT, cf. W22); W16 (Completas de martes) |
| Horas D | Laudes del 22-dic: el contenido coincide con el día | fuente externa | PARTIAL | W17: el invitatorio devuelto parece el del 24-dic; no se pudo contrastar con la LH oficial (puede ser cosa del sitio o del resumen) |
| Horas D | PT = edición de Portugal, y la app lo dice | fuente externa + inspección | PASS | W15; `PrayerGuides.kt:208-212` |
| Horas D | Alternativa brasileña (Vigília da Fé): muestra el día de hoy sin recibir fecha y la app lo dice | fuente externa + inspección | PASS | W18; `PrayerGuides.kt:225-233` |
| Horas D | ¿El parámetro `hora` de Vigília da Fé selecciona la hora? | fuente externa | PARTIAL | W18: no se pudo confirmar |
| Horas D | Volver a la app (navegador externo, sin WebView); sin navegador → mensaje y la sesión sigue | inspección + pruebas | PASS | `PrayerGuides.kt:191-195, 235-239`; `HoursLinksTest:131-142` |
| Horas D | Sin conexión: se avisa «Necesita conexión», y el error de red lo resuelve el navegador | inspección | PASS | `PrayerGuides.kt:204-212` |
| Horas D | Etiqueta «BENEDICTUS Lc 2,29-32» en Completas de iBreviary | fuente externa | n/a (es del sitio, no de la app) | W16 |

Recuento de filas de la tabla: **PASS 48 (una de ellas con HW para la escucha) · FAIL 12 filas (13 hallazgos MISA-01…13) · PARTIAL 6 · BLOCKED 1 · HW 1 (MISA-11 y la fila de TTS)**.

---

## PROPUESTA DE PRUEBA: MassHeadingSlotTest

Las citas son datos ficticios de prueba (no textos bíblicos) y solo sirven para clasificar roles.

```kotlin
package com.example

import com.example.data.models.AppLanguage
import com.example.data.news.MassReadingPreference
import com.example.data.news.MassSection
import com.example.data.news.hasCoreMassReadings
import com.example.data.news.hasMassVariants
import com.example.data.news.selectMassReadings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** MISA-01/03: the ordinal of a book or letter («segunda carta», «Second Book», «Cântico dos Cânticos») is not the reading's role. */
class MassHeadingSlotTest {
    private val psalm = MassSection("Salmo responsorial", "Sal 1, 1-2", "P")
    private val gospel = MassSection("Lectura del santo evangelio según san Marcos", "Marcos 12, 18-27", "G")

    @Test fun aFirstReadingFromASecondLetterIsTheFirstReading() {
        val first = MassSection("Lectura de la segunda carta del apóstol san Pablo a Timoteo", "2 Timoteo 1, 1-3. 6-12", "A")
        assertTrue(hasCoreMassReadings(listOf(first, psalm, gospel), includesSecond = false))
        val api = listOf(first.copy(heading = "Primera Lectura"), psalm, gospel)
        val mixed = selectMassReadings(MassReadingPreference.MIXED, listOf(first, gospel), api, emptyList(),
            AppLanguage.ES, includesSecond = false, calendarMatches = true)
        assertEquals(listOf("A", "P", "G"), mixed.map { it.section.text })
    }

    @Test fun englishSundayWithTheSecondBookOfSamuelIsNotAVariant() {
        val sunday = listOf(
            MassSection("A reading from the Second Book of Samuel 7:1-5, 8b-12, 14a, 16", "", "A"),
            MassSection("A reading from the Letter of St. Paul to the Romans 16:25-27", "", "B"),
            MassSection("From the Gospel according to Luke 1:26-38", "", "C")
        )
        assertFalse(hasMassVariants(sunday))
    }

    @Test fun songOfSongsIsAReadingNotThePsalm() {
        val first = MassSection("Leitura do Cântico dos Cânticos", "2,8-14", "A")
        val g = MassSection("Proclamação do Evangelho de Jesus Cristo segundo Lucas", "1,39-45", "G")
        assertTrue(hasCoreMassReadings(listOf(first, psalm, g), includesSecond = false))
    }
}
```

## PROPUESTA DE PRUEBA: VaticanInicioHeadingTest

```kotlin
package com.example

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.data.models.AppLanguage
import com.example.data.news.VaticanGospelFetcher
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** MISA-02: «Início da …» / «Comienzo de la …» open a reading like «Início do livro…» does (placeholder bodies). */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class VaticanInicioHeadingTest {
    @Test fun portugueseFeminineOpeningKeepsTheFirstReading() {
        val html = "<p>Início da Segunda Carta de São Paulo a Timóteo</p>\n<p>1,1-3.6-12</p>\n<p>Corpo A.</p>" +
            "<p>Proclamação do Evangelho de Jesus Cristo segundo Marcos</p>\n<p>12,18-27</p>\n<p>Corpo B.</p>"
        val sections = VaticanGospelFetcher.sectionsFrom(html, AppLanguage.PT)
        assertEquals(2, sections.size)
        assertEquals("1,1-3.6-12", sections[0].citation)
        assertEquals("Corpo A.", sections[0].text)
    }

    @Test fun spanishFeminineOpeningIsAHeading() {
        val html = "<p>Comienzo de la carta del apóstol Santiago</p>\n<p>1, 1-11</p>\n<p>Cuerpo A.</p>" +
            "<p>Lectura del santo evangelio según san Marcos</p>\n<p>Marcos 8, 11-13</p>\n<p>Cuerpo B.</p>"
        val sections = VaticanGospelFetcher.sectionsFrom(html, AppLanguage.ES)
        assertEquals(2, sections.size)
        assertEquals("Cuerpo A.", sections[0].text)
    }
}
```

(La segunda prueba ES no ha sido ejecutada. La línea «1, 1-11» sin libro reproduce el riesgo PT en español. Si Vatican siempre pone el libro en ES, el caso solo sirve de cobertura.)

## Notas finales
- No se propone ningún cambio en textos bíblicos, traducciones ni oraciones. Las soluciones afectan solo a la clasificación, a los avisos y a textos propios de la app.
- Las conclusiones «por código» no están verificadas en ejecución, porque no hay SDK. Las dos pruebas propuestas permitirían comprobar MISA-01/02/03 en CI.
