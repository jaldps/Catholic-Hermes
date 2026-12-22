# Auditoría TEO · Revisión teológica y lingüística · Catholic1 2.7.2 (bb112e6e)

> **Aviso.** Esta es una **revisión asistida por IA** (Claude, solo lectura). **No es una aprobación eclesiástica** (no equivale a *nihil obstat* ni a *imprimatur*) **ni una revisión teológica humana**. Todas las observaciones deben pasar por un teólogo o catequista designado por el propietario y, en PT, por un editor brasileño nativo.
>
> Método: inspección estática del código y de los recursos (`ScriptureStudyData.kt`, `FaithPaths.kt`, `FaithPathsSheet.kt`, `CatholicQuestionsData.kt`, `assets/questions/deeper-*.json`, `Language.kt`, `SearchSources.kt`), cotejo con fuentes externas en vatican.va (URL en cada punto). No se ha compilado ni ejecutado nada (no hay Android SDK). Nunca se propone tocar el texto bíblico, las traducciones, las oraciones auténticas ni las citas literales del Catecismo: solo los comentarios propios de la app y las cadenas de la interfaz.

## Resumen

- Las **15 lecciones heredadas** (Sacramentos 6, Parábolas 6, Enseñanza apostólica 3) están, en lo doctrinal, **en buen estado**: comprobé cada número del Catecismo que citan los comentarios contra lo que afirman (unas 60 referencias). No encontré ningún error doctrinal ni ninguna atribución falsa. La corrección 733/1820 de F02T es correcta (1820 alude a Rm 5,5, «esperanza que no defrauda»). Las incidencias de las lecciones son de forma: la abreviatura del Catecismo en ES (TEO-03) y la ortografía EN (TEO-13).
- **Itinerarios de fe:** contenido pastoral sano. «Conciencia, dudas y escrúpulos» remite a un confesor estable y a un profesional de salud, sin autodiagnóstico, de acuerdo con CIC 1785 y con las reglas editoriales §4. Los defectos son de navegación (TEO-04) y de pertinencia de las lecciones relacionadas (TEO-12).
- **101 preguntas:** revisé 33 (1/3, 10, 31, 34-37, 40-42, 45, 51-54, 57-59, 61-63, 66-68, 70-72, 74, 76-77, 81-84, 87, 93, 98), con prioridad a los temas sensibles. **No encontré ningún P0.** Hay un **P1**: la aclaración de la 52 rebaja a «interpretación teológica» la doctrina definida del sacrificio de la Misa y contradice a su propio «Profundizar». Hay un P2 (la analogía de la 53) y varios P3 de precisión.

Recuento de comprobaciones: **PASS 34 · FAIL 10 · PARTIAL 4 · BLOCKED 1 · HARDWARE REQUIRED 2**. Hallazgos: 14 (P0 0 · P1 1 · P2 3 · P3 10).

---

## Hallazgos

### TEO-01 · P1 · Pregunta 52: la aclaración presenta el carácter sacrificial de la Misa como «interpretación teológica»
1. **ID:** TEO-01
2. **Severidad:** P1. Es una imprecisión doctrinal importante en una respuesta sensible. No es P0 porque la frase principal de la respuesta («hace sacramentalmente presente ese mismo sacrificio») es correcta.
3. **Pantalla:** Doctrina → 101 preguntas → pregunta 52 («Si Jesús murió una sola vez, ¿por qué la Misa es un sacrificio?»).
4. **Ruta:** Más → Doctrina → Preguntas → 52 (también aparece como pregunta del día en Inicio).
5. **Pasos:** abrir la pregunta 52 en ES, EN o PT y leer «Aclaración» y la analogía de la respuesta.
6. **Esperado:** la app debe presentar como doctrina de fe que la Misa es un verdadero sacrificio, el mismo de la cruz, y que solo cambia el modo de ofrecer (Trento, sesión XXII, recogido en CIC 1366-1367). El memorial debe hacer presente el sacrificio mismo, no solo su significado.
7. **Observado:**
   - La aclaración dice: «La afirmación de que la Misa hace presente sacramentalmente el sacrificio de Cristo pertenece a la interpretación teológica católica». EN dice «belongs to Catholic theological interpretation»; PT, «pertence à interpretação teológica católica».
   - La respuesta define el memorial como «actualizar ritualmente su significado».
   - La analogía es la de unos esposos que renuevan sus votos.
   - El bloque «Profundizar» de la misma pantalla dice lo contrario: «Es doctrina católica, no mera comparación literaria» (deeper-b.json, n. 52, `magisterium`).
8. **Evidencia:**
   - `CatholicQuestionsData.kt:1369-1394`, con la objeción en la l. 1377 y la aclaración en la l. 1387.
   - CIC 1366-1367 («un único sacrificio… solo es diferente el modo de ofrecer», DS 1743): https://www.vatican.va/archive/catechism_sp/p2s2c1a3_sp.html · EN https://www.vatican.va/archive/ENG0015/__P41.HTM
   - CIC 1363-1364: el memorial hace presentes los acontecimientos, en la misma página.
9. **Archivo y líneas:** `app/src/main/java/com/example/data/repository/CatholicQuestionsData.kt` 1369-1394, en los tres idiomas.
10. **Causa probable:** el patrón de «límites honestos» (separar lo que prueba la Escritura sola de lo que añade la Tradición) se aplicó a la afirmación dogmática en sí, no solo al argumento bíblico.
11. **Solución recomendada:** reescribir solo la aclaración y la frase del memorial, sin tocar citas literales:
   - Aclaración, por ejemplo: «Que la Misa sea verdadero sacrificio, el mismo de la cruz ofrecido de modo sacramental, es doctrina de fe (CEC 1366-1367). Lo que la Escritura sola no zanja es la discusión con otras confesiones».
   - Memorial: «hace presente el único sacrificio» (CEC 1364).
   - Matizar la analogía de los votos con su límite: en la Misa no se renueva un compromiso, se hace presente la ofrenda misma.
12. **Riesgo de regresión:** bajo. Solo cambia texto. Mantener la coherencia con deeper-b n. 52.
13. **Esfuerzo:** S.
14. **Dependencias:** revisión humana teológica y traducción EN y PT.
15. **Prueba de aceptación:** en los tres idiomas, ni la respuesta ni la aclaración de la 52 describen el carácter sacrificial como «interpretación» u opinión, y la pantalla no se contradice con «Profundizar».

### TEO-02 · P2 · Pregunta 53: la analogía del embajador sugiere un cambio de representación, no de sustancia
1. **ID:** TEO-02
2. **Severidad:** P2.
3. **Pantalla:** Preguntas → 53 («¿Cómo puede el pan convertirse en Cristo si sigue pareciendo pan?»).
4. **Ruta:** Doctrina → Preguntas → 53.
5. **Pasos:** leer el segundo párrafo de la respuesta.
6. **Esperado:** una imagen que no reduzca la transustanciación a un cambio de significado o de función. Pablo VI advierte contra presentarla como mera «transignificación» o «transfinalización» (Mysterium fidei 11 y 46). El Catecismo la llama cambio «de toda la sustancia» (1376).
7. **Observado:** «Piensa en un embajador: exteriormente es un hombre como cualquier otro, pero jurídicamente representa a su país…». La imagen describe un cambio jurídico y representativo, es decir, de significado, que es justo la lectura que el Magisterio declara insuficiente. La cláusula «no demuestra el misterio» no corrige ese sentido. La misma imagen del embajador se repite en las preguntas 42 y 54.
8. **Evidencia:**
   - `CatholicQuestionsData.kt:1401`.
   - Mysterium fidei 11 y 46: https://www.vatican.va/content/paul-vi/en/encyclicals/documents/hf_p-vi_enc_03091965_mysterium.html
   - CIC 1374-1376: https://www.vatican.va/archive/catechism_sp/p2s2c1a3_sp.html
9. **Archivo y líneas:** `CatholicQuestionsData.kt` ~1395-1420 (respuesta de la 53, ES/EN/PT).
10. **Causa probable:** se reutilizó una analogía pensada para la autoridad delegada (preguntas 42 y 54).
11. **Solución recomendada:** sustituir la analogía o declarar su límite de forma explícita: «a diferencia del embajador, aquí no cambia lo que el pan significa o representa, sino lo que es (CEC 1376; MF 46)». Mantener el resto.
12. **Riesgo de regresión:** bajo.
13. **Esfuerzo:** S.
14. **Dependencias:** revisión humana.
15. **Prueba de aceptación:** la respuesta de la 53 no presenta el cambio eucarístico mediante una imagen de representación jurídica sin declarar ese límite.

### TEO-03 · P2 · ES: las lecciones heredadas abrevian el Catecismo como «CIC», sigla que la propia app trata en español como el Código de Derecho Canónico
1. **ID:** TEO-03
2. **Severidad:** P2, presentación y búsqueda.
3. **Pantalla:** Estudio → lecciones de Sacramentos, Parábolas y Enseñanza apostólica (texto y fichas de fuentes); Itinerarios de fe; Buscar.
4. **Ruta:** Estudio → curso Sacramentos → Bautismo; Estudio → Itinerarios de fe → cualquier tema; Buscar «CIC 1213».
5. **Pasos:**
   - Con la app en ES, abrir sac_1: el texto dice «(CIC 1213)» y las fichas «CIC §§1213–1216».
   - Abrir un tema de Itinerarios: el botón dice «CEC 464».
   - Buscar «CIC 1213»: no aparece el resultado del Catecismo, porque `isCatechismLabel("cic")` es falso en ES.
6. **Esperado:** una sola sigla en ES en toda la app.
7. **Observado:**
   - `AppLanguage.catechismAbbreviation` = «CEC» en ES. Language.kt:23 documenta: «"CIC" is the Catechism only in Portuguese; in Spanish and English it is the Code of Canon Law».
   - `catechismReference()` solo traduce «CEC».
   - Las 15 lecciones usan «CIC» 66 veces en la prosa ES, más el título de cada ficha (`ScriptureStudyData.kt:24-25`).
   - Los cursos JSON nuevos escriben «Catecismo» y los «Profundizar», «CEC».
   - `EDITORIAL-RULES-1.8.md:35` prescribe «Catecismo ES «CIC 1822»», en contra del código.
   - En la pregunta 76 conviven «c. 1153» (canon) y «CEC 2383», lo que confirma el uso CEC en ES.
8. **Evidencia:**
   - `app/src/main/java/com/example/data/models/Language.kt:10-28`
   - `app/src/main/java/com/example/data/search/SearchSources.kt:153-156`
   - `ScriptureStudyData.kt:24-25`
   - `ScriptureScreen` usa `catechismReference(ref)` (`ScriptureStudyScreen.kt:795`)
   - `docs/content/EDITORIAL-RULES-1.8.md:35`
9. **Archivo y líneas:** las indicadas.
10. **Causa probable:** F02 aplicó la regla editorial 1.8, que es anterior a la decisión del código CEC/CIC.
11. **Solución recomendada:**
   - Que el propietario decida la sigla. El código, la búsqueda y unas 340 referencias de «Profundizar» ya usan **CEC**.
   - Corregir la regla editorial §3 en consecuencia.
   - Cambiar en la prosa ES de `ScriptureStudyData.kt` «CIC n» por «CEC n» (son comentarios editoriales, no citas literales) y en las fichas `t("CEC §…", …)`.
12. **Riesgo de regresión:** bajo. Revisar `StudyCourseIntegrityTest` si compara títulos de fichas.
13. **Esfuerzo:** S.
14. **Dependencias:** decisión del propietario sobre la regla editorial.
15. **Prueba de aceptación:** la `PROPUESTA DE PRUEBA: TheologyEditorialConsistencyTest` (abajo) pasa; buscar el número que muestra una lección en ES abre el Catecismo.

### TEO-04 · P2 · Itinerarios de fe: «Atrás» y los enlaces cierran todo el itinerario; no se vuelve al tema
1. **ID:** TEO-04
2. **Severidad:** P2, usabilidad.
3. **Pantalla:** Estudio → Itinerarios de fe (panel `study_faith_paths_sheet`).
4. **Ruta:** Itinerarios → Vida en Cristo → Conciencia, dudas y escrúpulos.
5. **Pasos:**
   - (a) Dentro del tema, pulsar el botón Atrás del sistema.
   - (b) Pulsar «CEC 1785…» o «Lección relacionada» y después volver.
6. **Esperado:** (a) Atrás sube un nivel, del tema a la lista y de la lista a los pilares. (b) Al volver del Catecismo o de la lección se recupera el tema.
7. **Observado:**
   - `AppSheet` es un `Dialog` cuyo `onDismissRequest` es `::close`, que anula `expanded`, `pillar` y `topicId`. Atrás cierra todo.
   - Los dos enlaces llaman `close()` antes de navegar, así que el contexto se pierde.
   - «Volver a los temas» solo está arriba del contenido. Con texto grande hay que desplazarse hacia arriba.
   - Inspección estática; sin verificar en dispositivo.
8. **Evidencia:** `FaithPathsSheet.kt:41-45` (`close`), `:63` (`onDismiss = ::close`), `:68-71`, `:83`, `:91`; `LumenExtras.kt:653-654` (`Dialog(onDismissRequest = onDismiss)`).
9. **Archivo y líneas:** `app/src/main/java/com/example/ui/screens/FaithPathsSheet.kt` 36-120.
10. **Causa probable:** la navegación de tres niveles se implementó dentro de un único diálogo con un solo cierre.
11. **Solución recomendada:**
   - Pasar a `onDismiss` una función que retroceda un nivel cuando `topicId` o `pillar` no son nulos.
   - En los enlaces, conservar `pillar` y `topicId` (no llamar `close()`; cerrar solo `expanded`) para reabrir el tema al volver.
   - Repetir «Volver a los temas» al pie.
12. **Riesgo de regresión:** medio-bajo. Mantener los tags `faith_pillar_*` y `faith_topic_*` y la captura `PrayerAndFormationCaptureTest`.
13. **Esfuerzo:** S-M.
14. **Dependencias:** ninguna.
15. **Prueba de aceptación:** prueba Compose: abrir un tema → `Espresso.pressBack()` → se ve la lista del pilar, no se cierra el panel.

### TEO-05 · P3 · Pregunta 57: «La Iglesia responde que no» va más allá del Magisterio sobre los niños sin bautismo
1. **ID:** TEO-05
2. **Severidad:** P3.
3. **Pantalla:** Preguntas → 57.
4. **Ruta:** Doctrina → Preguntas → 57.
5. **Pasos:** leer la objeción de la respuesta.
6. **Esperado:** esperanza fundada, sin certeza. El Catecismo «permite esperar» (CIC 1261). La CTI (2007) dice que la Iglesia «no tiene conocimiento seguro» (§79) y que el limbo sigue siendo «una opinión teológica posible» (§41).
7. **Observado:** «¿no están condenados?» → «La Iglesia responde que no…». Además, afirma que «sería incorrecto enseñar que esos niños están condenados». El primer párrafo y el «Profundizar» están bien calibrados («no impone una condenación ni una hipótesis como certeza»).
8. **Evidencia:**
   - `CatholicQuestionsData.kt:1531`.
   - CTI: https://www.vatican.va/roman_curia/congregations/cfaith/cti_documents/rc_con_cfaith_doc_20070419_un-baptised-infants_en.html
   - CIC 1261: https://www.vatican.va/archive/catechism_sp/p2s2c1a1_sp.html
9. **Archivo y líneas:** `CatholicQuestionsData.kt` 1523-1545 (ES/EN/PT).
10. **Causa probable:** simplificación retórica.
11. **Solución recomendada:** «La Iglesia no afirma su condenación: los confía a la misericordia de Dios y espera su salvación (CEC 1261); el limbo es una hipótesis teológica, no un dogma (CTI 2007, 41)».
12. **Riesgo:** bajo.
13. **Esfuerzo:** S.
14. **Dependencias:** revisión humana.
15. **Aceptación:** la respuesta no presenta como enseñanza cierta lo que el Magisterio formula como esperanza.

### TEO-06 · P3 · Pregunta 87: el cambio sobre la pena de muerte se presenta sin la precisión de continuidad de la CDF
1. **ID:** TEO-06
2. **Severidad:** P3.
3. **Pantalla:** Preguntas → 87.
4. **Ruta:** Doctrina → Preguntas → 87.
5. **Pasos:** leer la analogía de la regla escolar.
6. **Esperado:** recoger que la nueva formulación de 2267 es «desarrollo auténtico de la doctrina», no en contradicción con el Magisterio anterior (CDF, Carta a los obispos, 1-8-2018, n. 8).
7. **Observado:** «…muestra cómo una norma puede cambiar sin que la Iglesia afirme que siempre enseñó lo mismo». Sugiere ruptura y omite la tesis oficial de continuidad (la respuesta sí menciona un «desarrollo doctrinal»).
8. **Evidencia:**
   - `CatholicQuestionsData.kt:2213`.
   - https://www.vatican.va/roman_curia/congregations/cfaith/documents/rc_con_cfaith_doc_20180801_lettera-vescovi-penadimorte_en.html
   - CIC 2267: https://www.vatican.va/archive/catechism_sp/p3s2c2a5_sp.html
9. **Archivo y líneas:** `CatholicQuestionsData.kt` ~2205-2230.
10. **Causa probable:** la intención de honestidad sobre el cambio de formulación borró la tesis de continuidad.
11. **Solución recomendada:** añadir una frase con la carta de la CDF y su n. 8, y añadirla a «fundamento».
12. **Riesgo:** bajo.
13. **Esfuerzo:** S.
14. **Dependencias:** revisión humana.
15. **Aceptación:** la respuesta cita la explicación oficial de desarrollo sin contradicción.

### TEO-07 · P3 · Preguntas 71 y 72: la respuesta breve no da el porqué que pide la pregunta
1. **ID:** TEO-07
2. **Severidad:** P3. El «Profundizar» completa el contenido, pero la respuesta breve se comparte y aparece en la búsqueda.
3. **Pantalla:** Preguntas → 71 y 72.
4. **Ruta:** Doctrina → Preguntas.
5. **Pasos:** leer la respuesta y la aclaración.
6. **Esperado:**
   - 71: las razones de CIC 2357 (contrarios a la ley natural, cerrados al don de la vida, sin complementariedad afectiva y sexual verdadera) y la llamada a la castidad (2359), junto al respeto (2358).
   - 72: que la Iglesia entiende ya el matrimonio natural como alianza de hombre y mujer (CIC 1601 y 1603), no solo el sacramento.
7. **Observado:**
   - 71 habla de «juicio moral tradicional» y de la dimensión unitiva y procreativa, sin las razones del 2357 ni la castidad.
   - 72 limita el argumento al «matrimonio sacramental» y en la aclaración separa un «debate jurídico sobre el matrimonio civil».
   - Es un PARTIAL, no un error.
8. **Evidencia:**
   - `CatholicQuestionsData.kt:1852` (71) y `:1866` (72).
   - CIC 2357-2359: https://www.vatican.va/archive/ENG0015/__P85.HTM
   - CIC 1601 y 1603: https://www.vatican.va/archive/catechism_sp/p2s2c3a7_sp.html
9. **Archivo y líneas:** `CatholicQuestionsData.kt` 1852-1890.
10. **Causa probable:** la respuesta se suavizó por tono pastoral.
11. **Solución recomendada:** una frase por respuesta con los números citados, en el tono respetuoso actual. En 71, cambiar «tradicional» por «la enseñanza de la Iglesia».
12. **Riesgo:** bajo.
13. **Esfuerzo:** S.
14. **Dependencias:** revisión humana.
15. **Aceptación:** cada respuesta contiene el motivo doctrinal con su número del Catecismo.

### TEO-08 · P3 · Pregunta 61: «con la culpa ya perdonada» es impreciso sobre el purgatorio
1. **ID:** TEO-08
2. **Severidad:** P3.
3. **Pantalla:** Preguntas → 61.
4. **Ruta:** Doctrina → Preguntas → 61.
5. **Pasos:** leer el último párrafo.
6. **Esperado:** «quienes mueren en gracia y amistad de Dios, pero imperfectamente purificados» (CIC 1030). El 1031 recoge a san Gregorio: ciertas faltas «pueden ser perdonadas en el siglo futuro».
7. **Observado:** «corresponde solo a quienes mueren en amistad con Dios, con la culpa ya perdonada».
8. **Evidencia:** `CatholicQuestionsData.kt:1661`; CIC 1030-1031: https://www.vatican.va/archive/ENG0015/__P2N.HTM
9. **Archivo y líneas:** `CatholicQuestionsData.kt` 1655-1665 (ES/EN/PT).
10. **Causa probable:** confusión con la doctrina de la pena temporal (indulgencias).
11. **Solución recomendada:** «…en gracia y amistad de Dios, aunque imperfectamente purificados (CEC 1030)».
12. **Riesgo:** bajo.
13. **Esfuerzo:** S.
14. **Dependencias:** ninguna.
15. **Aceptación:** el texto coincide en sustancia con CIC 1030.

### TEO-09 · P3 · Divorcio y nueva unión: ninguna de las 101 respuestas lo trata, aunque la 77 cita 1644-1651
1. **ID:** TEO-09
2. **Severidad:** P3, laguna.
3. **Pantalla:** Preguntas → 77 (y 59, sobre quién puede comulgar).
4. **Ruta:** Doctrina → Preguntas.
5. **Pasos:** buscar en las respuestas y en «Profundizar» de 59, 76 y 77 «nueva unión», «vueltos a casar» o 1650.
6. **Esperado:** la pregunta más frecuente sobre indisolubilidad es qué pasa si un divorciado se vuelve a casar civilmente. Bastaría una frase con CIC 1650 y 1651 y con el acompañamiento de Amoris laetitia.
7. **Observado:** no hay ninguna mención. La 77 remite a «evitar respuestas automáticas» y su «Profundizar» cita 1651, pero no 1650. PARTIAL.
8. **Evidencia:** `CatholicQuestionsData.kt:1953-1975`; deeper-b n. 77 `sources`; CIC 1650: https://www.vatican.va/archive/catechism_sp/p2s2c3a7_sp.html («no pueden acceder a la comunión eucarística mientras persista esta situación»).
9. **Archivo y líneas:** ídem.
10. **Causa probable:** alcance de la pregunta.
11. **Solución recomendada:** añadir a la aclaración de la 77 una o dos frases con 1650 y 1651: la situación objetiva, el acompañamiento, la vía de la nulidad (c. 1085 ya citado en la 76) y que siguen siendo miembros de la Iglesia.
12. **Riesgo:** bajo.
13. **Esfuerzo:** S.
14. **Dependencias:** revisión humana; tema pastoralmente delicado.
15. **Aceptación:** una respuesta de las 101 trata la nueva unión civil con su número del Catecismo.

### TEO-10 · P3 · Errata ES en la pregunta 77: «ayuda professional»
1. **ID:** TEO-10
2. **Severidad:** P3.
3. **Pantalla:** Preguntas → 77.
4. **Ruta:** Doctrina → Preguntas → 77.
5. **Pasos:** leer el segundo párrafo.
6. **Esperado:** «ayuda profesional».
7. **Observado:** «busca ayuda professional».
8. **Evidencia:** `CatholicQuestionsData.kt:1959`.
9. **Archivo y líneas:** `CatholicQuestionsData.kt:1959`.
10. **Causa probable:** calco del inglés.
11. **Solución recomendada:** corregir.
12. **Riesgo:** nulo.
13. **Esfuerzo:** S.
14. **Dependencias:** ninguna.
15. **Aceptación:** `grep "professional"` no encuentra coincidencias en las cadenas ES.

### TEO-11 · P3 · La marca retirada «Catholic Hermes» aparece en contenido visible
1. **ID:** TEO-11
2. **Severidad:** P3.
3. **Pantalla:** Preguntas → 66 (aclaración, ES/EN/PT); Inicio → compartir la pregunta del día.
4. **Ruta:** Doctrina → Preguntas → 66; Inicio → tarjeta de la pregunta del día → Compartir.
5. **Pasos:** leer la aclaración de la 66 y compartir la pregunta del día.
6. **Esperado:** la identidad única es Catholic1 (AGENTS.md). En la aclaración, mejor «esta app» o «nadie».
7. **Observado:**
   - La aclaración dice «Tampoco corresponde a Catholic Hermes determinar…», en los tres idiomas.
   - El texto compartido termina con «Catholic Hermes».
   - Otras apariciones en diagnósticos (`AppLog.kt:135`, `ErrorReportShare.kt:15`) quedan fuera de mi área.
8. **Evidencia:** `CatholicQuestionsData.kt:1781`; `HomeScreen.kt:262`.
9. **Archivo y líneas:** los indicados.
10. **Causa probable:** cambio de marca incompleto.
11. **Solución recomendada:** sustituir por «Catholic1», o en la 66 por «a esta app».
12. **Riesgo:** bajo. Revisar pruebas que comparen el texto compartido.
13. **Esfuerzo:** S.
14. **Dependencias:** decisión de marca.
15. **Aceptación:** la segunda prueba de la propuesta pasa.

### TEO-12 · P3 · Itinerarios: las lecciones relacionadas de «Trabajo y dignidad» y «La fe en casa» no corresponden al tema
1. **ID:** TEO-12
2. **Severidad:** P3.
3. **Pantalla:** Itinerarios → Vida en Cristo → Trabajo y dignidad / La fe en casa.
4. **Ruta:** Estudio → Itinerarios de fe → Vida en Cristo.
5. **Pasos:** abrir cada tema y mirar «Lección relacionada».
6. **Esperado:** una lección sobre el tema, o ninguna.
7. **Observado:**
   - «Trabajo y dignidad» (St 5,4-6; CEC 2428) enlaza con `paul_4_greatest_love`, sobre 1 Co 13.
   - «La fe en casa» (CEC 2204) enlaza con `apo_2_charity`, otra lección sobre 1 Co 13.
   - Los dos temas llevan a lecciones distintas sobre el mismo capítulo. No existe una lección sobre el trabajo: busqué en los cursos JSON sin encontrarla.
   - PARTIAL: los identificadores existen y abren, pero la pertinencia es baja.
8. **Evidencia:** `FaithPaths.kt:110-131`; `assets/courses/track_paul_life_in_christ.json` (`paul_4_greatest_love`, `scriptureReferences` ["1co 13:1-13"]).
9. **Archivo y líneas:** `FaithPaths.kt` 108-132.
10. **Causa probable:** el campo `lessonId` no es opcional.
11. **Solución recomendada:** hacer `lessonId` opcional (`String?`) y omitir la fila en «Trabajo», o enlazar una lección afín cuando exista. En «La fe en casa», la conexión con Col 3 o Ef 5 (sac_6) es más directa.
12. **Riesgo:** bajo.
13. **Esfuerzo:** S.
14. **Dependencias:** ninguna.
15. **Aceptación:** cada lección relacionada comparte pasaje o tema con su itinerario.

### TEO-13 · P3 · EN: ortografía mixta británica y estadounidense en las lecciones heredadas
1. **ID:** TEO-13
2. **Severidad:** P3.
3. **Pantalla:** Estudio (EN) → Baptism; Reconciliation; Wheat and Tares.
4. **Ruta:** Estudio → curso → lección.
5. **Pasos:** leer en EN.
6. **Esperado:** ortografía estadounidense uniforme, como F02 declaró («baptized, neighbor») y como el CCC de EE. UU. («judgment», «offense»).
7. **Observado:**
   - «Sent to baptise and to teach» y «baptising» (l. 106-108).
   - «offence» (l. 334).
   - «judgement» cuatro veces (l. 827, 838, 843, 863).
   - Frente a «baptized» (11), «neighbor» (18) y «center» (3).
8. **Evidencia:** `ScriptureStudyData.kt:106,108,334,827,838,843,863`.
9. **Archivo y líneas:** las indicadas.
10. **Causa probable:** redacción en varias pasadas.
11. **Solución recomendada:** baptize, baptizing, offense, judgment.
12. **Riesgo:** nulo.
13. **Esfuerzo:** S.
14. **Dependencias:** ninguna.
15. **Aceptación:** `grep -E "baptis|offence|judgement"` en las cadenas EN no da resultados.

### TEO-14 · P3 · Pregunta 36: la respuesta breve omite el argumento propio del Catecismo (CIC 500) sobre los «hermanos» de Jesús
1. **ID:** TEO-14
2. **Severidad:** P3.
3. **Pantalla:** Preguntas → 36.
4. **Ruta:** Doctrina → Preguntas → 36.
5. **Pasos:** leer la respuesta.
6. **Esperado:** el dato textual del CIC 500. Santiago y José, «hermanos de Jesús», son hijos de otra María (Mt 13,55; Mt 27,56; Mc 15,40). La virginidad perpetua es doctrina confesada («virginidad real y perpetua», 499).
7. **Observado:**
   - Usa la analogía de los monjes que se llaman «hermanos», que habla de parentesco espiritual, no de familia extensa.
   - Afirma que «adelphoi normalmente significa hermanos carnales» sin dar el argumento del Catecismo.
   - El «Profundizar» sí cita 500. PARTIAL.
8. **Evidencia:** `CatholicQuestionsData.kt:888` y siguientes (pregunta 36); CIC 499-500: https://www.vatican.va/archive/catechism_sp/p1s2a3p2_sp.html · EN https://www.vatican.va/archive/ENG0015/__P1K.HTM (URL tomadas del mapa oficial `assets/catechism/source-pages.json`); deeper-a n. 36 `magisterium`.
9. **Archivo y líneas:** `CatholicQuestionsData.kt` 888-912.
10. **Causa probable:** brevedad.
11. **Solución recomendada:** añadir a la respuesta una frase con Mt 27,56 y CEC 500, y dejar la analogía en segundo plano o sustituirla por la de la familia extensa.
12. **Riesgo:** bajo.
13. **Esfuerzo:** S.
14. **Dependencias:** revisión humana.
15. **Aceptación:** la respuesta breve contiene el argumento del CIC 500.

---

## Comprobaciones

| Área | Comprobación | Método | Resultado | Evidencia |
|---|---|---|---|---|
| Sacramentos | sac_1: 1213, 1215 (cita), 1262-1265, 1272-1273, 1223, 1276 dicen lo afirmado | fuente externa / estática | PASS | p2s2c1a1_sp.html; `ScriptureStudyData.kt:89-161` |
| Sacramentos | sac_2: 1285, 1287-1289, 1302-1304, 1831 (siete dones, «inteligencia») | fuente externa | PASS | l. 166-238 |
| Eucaristía | sac_3: presencia real (1374), transustanciación (1376), sacrificio y memorial (1323), 1336, 1338, 1341, 1384-1387, 1418; LG 11 «fuente y culmen» | fuente externa | PASS | l. 243-315; p2s2c1a3_sp.html |
| Reconciliación | sac_4: 1439-1442, 1445 (reconciliación con Dios y con la Iglesia), 1446, 1458, 1461, 1468, 1485; ministro: obispos y presbíteros | fuente externa | PASS | l. 320-399 |
| Unción | sac_5: 1506, 1508, 1510-1511, 1513-1515, 1520-1521, 1527; SC 73; no se promete curación | fuente externa | PASS | l. 401-475 |
| Orden y Matrimonio | sac_6: 1534 (al servicio de la comunión), 1536 (tres grados), 1539, 1544-1547, 1601, 1616, 1641, 1659; «son siete» explícito | fuente externa | PASS | l. 481-553 |
| Parábolas | Sembrador: 543, 546 (espejos), DV 21; se distingue texto e interpretación | fuente externa | PASS | l. 578-652 |
| Parábolas | Samaritano: DCE 15, FT 80-81, CIC 1825, 1932, 2447 | fuente externa | PASS | l. 658-734 |
| Parábolas | Hijo pródigo: 1439, 545, 2839, MV 9 («núcleo del Evangelio») | fuente externa | PASS | l. 741-817 |
| Parábolas | Trigo y cizaña: 681-682, 827 + LG 8; distingue «el campo es el mundo» (v. 38) de la aplicación eclesial | fuente externa | PASS | l. 823-898 |
| Parábolas | Tesoro y perla: 546, 2544-2547; desprendimiento según vocación | fuente externa | PASS | l. 903-976 |
| Parábolas | Fariseo y publicano: 2559, 2613, 2631, 2667 (fórmula literal ES verificada) | fuente externa | PASS | p4s1c2a2_sp.html |
| Justificación | apo_1: 1987, 1989 (Trento: remisión + santificación), 1992, 1993, 1996; sin Declaración conjunta | fuente externa | PASS | l. 1077-1150 |
| Esperanza | 733 (amor derramado, Rm 5,5) y 1820 («esperanza que no defrauda», nota a Rm 5,5): corrección F02T correcta | fuente externa | PASS | __P24.HTM, __P66.HTM |
| Caridad | apo_2: 1822, 1825, 1826, 1827, 1829 | fuente externa | PASS | l. 1154-1227 |
| Combate espiritual | apo_3: GE 158 y 162 (cita Ef 6,11.16 y enumera las armas), CIC 407-409, 2015, 2742, 2851, 2853; Is 59,17 | fuente externa | PASS | vatican.va GE (offset 100000) |
| Referencias | Las 15 lecciones: cada número citado en la prosa está dentro de `sources` | estática | PASS | parser sobre `ScriptureStudyData.kt` |
| Referencias | Abreviatura del Catecismo ES coherente con la app | estática | FAIL | TEO-03 |
| Paráfrasis | Ninguna paráfrasis va entre comillas como cita, salvo las literales declaradas (1215, 1324, 2667) | estática | PASS | F02T; revisión de comillas |
| PT-BR | «você» uniforme (sin tu/teu/ti), «sacrário», «Santíssimo Sacramento», «Missa», «joio», «crismado», «presbíteros», «Unção dos Enfermos» | estática | PASS | scan de las cadenas PT |
| PT-BR | «Confirmação» frente a «Crisma» (uso brasileño frecuente) | estática | PASS (nota: valorar «Confirmação (Crisma)» una vez) | l. 166 |
| EN | Ortografía uniforme | estática | FAIL | TEO-13 |
| EN | «priests» en St 5 y CIC 1461, coherente con DRB y CCC (EE. UU.) | estática | PASS | l. 401-475 |
| Itinerarios | Los 12 números del Catecismo (464, 655, 1265, 1364, 1451, 1785, 2447, 2204, 2428, 2708, 2731, 1788) son pertinentes | fuente externa / estática | PASS | `FaithPaths.kt` |
| Itinerarios | Pastoral de escrúpulos: confesor estable y profesional de salud; sin autodiagnóstico (CIC 1785; reglas §4) | estática | PASS | `FaithPaths.kt:95-107` |
| Itinerarios | Las 12 lecciones relacionadas existen | estática | PASS | grep de ids |
| Itinerarios | Pertinencia de las lecciones relacionadas | estática | PARTIAL | TEO-12 |
| Itinerarios | Atrás y regreso al tema | estática | FAIL | TEO-04 |
| Itinerarios | Giro: estado en `rememberSaveable` | estática | PASS | `FaithPathsSheet.kt:38-40` |
| Itinerarios | Texto grande: `AppSheet` con `verticalScroll` | estática | PASS | `LumenExtras.kt:710` |
| Itinerarios | Giro y texto grande en dispositivo, y TalkBack | — | HARDWARE REQUIRED | sin ADB |
| Preguntas | Infierno (3, 67), salvación de no creyentes (10 + LG 16 en «Profundizar»), 68, otros cristianos (45, CIC 838) | fuente externa / estática | PASS | CIC 846-848, 1033-1037 |
| Preguntas | María (34, 35 dogma de 1854, 37 dogma de 1950), apariciones (40, CIC 67) | estática | PASS | CIC 495, 490-493, 966 |
| Preguntas | Primado e infalibilidad (41, 42), Ordinatio sacerdotalis «definitivamente» (93) | estática | PASS | CIC 880-892, 1577 |
| Preguntas | Indulgencias (70: definición CIC 1471, condiciones Enchiridion n. 20) | estática | PASS | CIC 1471-1479 |
| Preguntas | Comunión y cc. 844, 912-919 (59); contrición perfecta 1452 (54); precepto dominical (58) | estática | PASS | |
| Preguntas | Anticoncepción (74), aborto (81-83), eutanasia (84), violencia conyugal (76: c. 1153, CIC 2383, seguridad) | estática | PASS | CIC 2270-2279, 2366-2370 |
| Preguntas | Sacrificio de la Misa (52) | fuente externa | FAIL | TEO-01 |
| Preguntas | Transustanciación (53) | fuente externa | FAIL | TEO-02 |
| Preguntas | Niños sin bautismo (57), purgatorio (61), pena de muerte (87) | fuente externa | FAIL (P3) | TEO-05, TEO-08, TEO-06 |
| Preguntas | Homosexualidad y matrimonio (71-72), divorcio (77), hermanos de Jesús (36) | fuente externa | PARTIAL | TEO-07, TEO-09, TEO-14 |
| Preguntas | `deeper-a/b.json`: 101 entradas, numeradas del 1 al 101 | estática | PASS | parser |
| Preguntas | Marca y erratas | estática | FAIL | TEO-10, TEO-11 |
| Pruebas | Ejecutar `StudyCourseIntegrityTest` y la propuesta | — | BLOCKED | sin Android SDK |

(Las filas «FAIL (P3)» y «PARTIAL» agregadas cuentan una vez por hallazgo en el recuento del resumen.)

---

## PROPUESTA DE PRUEBA: TheologyEditorialConsistencyTest

Prueba JVM pura (sin Robolectric). La primera prueba demuestra TEO-03 y la segunda TEO-11 (parte de las preguntas). Las dos **fallan** en bb112e6e.

```kotlin
package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.CatholicQuestionsData
import com.example.data.repository.ScriptureStudyData
import org.junit.Assert.assertTrue
import org.junit.Test

class TheologyEditorialConsistencyTest {

    /** Spanish editorial strings of the 15 earlier lessons, with the lesson id. */
    private fun spanishLessonTexts(): List<Pair<String, String>> =
        ScriptureStudyData.tracks.flatMap { it.lessons }.flatMap { l ->
            buildList {
                add(l.id to l.vaticanContext.es)
                l.historicalContext?.let { add(l.id to it.es) }
                l.teachingSections.forEach { add(l.id to it.body.es) }
                l.reviewQuestions.forEach { add(l.id to it.answer.es) }
                l.sourceReferences.forEach { add(l.id to it.title.es) }
            }
        }

    @Test fun spanishCatechismReferencesUseTheAppAbbreviation() {
        // In Spanish the app reads «CIC» as the Code of Canon Law (AppLanguage.isCatechismLabel).
        assertTrue(!AppLanguage.ES.isCatechismLabel("CIC"))
        val offenders = spanishLessonTexts()
            .filter { Regex("""\bCIC\b""").containsMatchIn(it.second) }
            .map { it.first }.distinct()
        assertTrue(
            "Lecciones con «CIC» en ES; usar ${AppLanguage.ES.catechismAbbreviation}: $offenders",
            offenders.isEmpty()
        )
    }

    @Test fun questionsDoNotNameTheRetiredBrand() {
        val hits = CatholicQuestionsData.questions.filter { q ->
            listOf(q.answer, q.foundation, q.clarification)
                .any { t -> listOf(t.es, t.en, t.pt).any { "Catholic Hermes" in it } }
        }.map { it.number }
        assertTrue("Marca retirada en preguntas: $hits", hits.isEmpty())
    }
}
```

## Nota para memoria (sugerencia al coordinador)

Nada nuevo que guardar en la memoria del usuario. El dato relevante de este proyecto es la contradicción entre `EDITORIAL-RULES-1.8.md` §3 (ES «CIC») y el código (ES «CEC»). Su sitio es el repositorio, no la memoria.
