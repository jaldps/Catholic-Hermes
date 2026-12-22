# CAL · Calendario, Divina Misericordia, Santos y oraciones — auditoría crítica Catholic1 2.7.2

Fuente auditada: `/home/claude/catholic-hermes` (bb112e6e, solo lectura). Métodos: inspección estática del Kotlin y de los assets; cálculo (Python `-I` de solo lectura, que reproduce `SearchText.fold`, `SearchIndex.score` y el algoritmo de Pascua); fuente externa (cada una con su URL). No se compiló ni se ejecutó ninguna prueba Android: el SDK no está disponible. Las capturas citadas son las del repositorio.

**Aviso:** esta es una revisión hecha por IA. No es una aprobación eclesiástica ni una revisión teológica humana. Ningún hallazgo propone cambiar oraciones auténticas, textos del Diario ni documentos magisteriales. Solo afectan a la cita, al comentario o a la interfaz de la app.

Recuento (tabla de comprobaciones): **PASS 47 · FAIL 6 · PARTIAL 4 · BLOCKED 1 · HARDWARE REQUIRED 2**. Hallazgos: 10 (P2: 3, P3: 7).

---

## Hallazgos (prioridad descendente)

### CAL-01 · P2 · Un recordatorio elegido para el Viernes Santo se pierde por un ciclo de la novena antiguo y sin terminar
1. ID: CAL-01
2. Severidad: P2 (una función que la persona eligió no ocurre, y no recibe ningún aviso)
3. Pantalla: Divina Misericordia → Preparación opcional → «Recordármelo el Viernes Santo»
4. Ruta: Orar → Ver todas las ocasiones → Divina Misericordia → Preparación opcional
5. Pasos: en 2026 marcar los días 1–3 de la «Novena a la Divina Misericordia» y no terminarla. En 2027, antes del 26-III, pulsar «Recordármelo el Viernes Santo». Esperar al 26-III-2027 a las 9:00.
6. Esperado: la notificación del Viernes Santo de 2027, o al menos que la tarjeta avise de que no sonará mientras haya un ciclo abierto.
7. Observado: `onFire` no publica nada y borra la elección. Cuenta como «en curso» cualquier progreso parcial, sin límite de fecha.
8. Evidencia: `MercyNovenaInvitation.kt:164-167` (`val running = … inProgress(app)`, `shouldPost(... !novenaInProgress)`) → `novenaInProgress` = `NoticeProgress.load(app).novenas.any { it.id == NOVENA_ID }` (l. 194-195) → `MyPathSummaryMath.novenasInProgress` (MyPathSummary.kt:97-116) solo exige `prayed.isNotEmpty()` y un día pendiente. No filtra por `startDate`. La tarjeta (`MercyNovenaInvitationCard.kt:130-151`) ofrece el recordatorio sin mirar el progreso.
9. Archivos: `app/src/main/java/com/example/data/notices/MercyNovenaInvitation.kt:152-195`; `app/src/main/java/com/example/ui/screens/MyPathSummary.kt:97-116`
10. Causa probable: la regla «no pedir que empiece de nuevo» (prueba `existingProgressIsLeftAsItIsAndNobodyIsAskedToStartAgain`) no distingue un ciclo de este año de uno abandonado hace un año.
11. Solución: considerar «en curso» solo un ciclo con `startDate` (o el último `completedAt`) dentro de los 9 días anteriores a `window.start`. Como alternativa, al elegir el recordatorio, mostrar «Tienes la novena empezada el {fecha}: no te avisaremos mientras siga abierta».
12. Riesgo de regresión: bajo. La función solo la usa este aviso.
13. Esfuerzo: S
14. Dependencias: `NovenaProgressEntity.startDate`; prueba existente MercyNovenaInvitationTest.
15. Prueba de aceptación: con los días 1–3 marcados y `startDate` en abril de 2026, `onFire(2027-03-26 09:00)` publica la notificación. Con los días marcados el 25-III-2027, no la publica (comportamiento actual).

### CAL-02 · P2 · La promesa de la Coronilla (Diario 811) se cita sin su cláusula «en la hora de la muerte», lo que la amplía más allá de lo que dice el texto
1. ID: CAL-02
2. Severidad: P2 (presentación doctrinal: una promesa de revelación privada generalizada)
3. Pantalla: Coronilla guiada → primer paso → tarjeta «Promesas de la Divina Misericordia»
4. Ruta: Orar → Coronilla de la Divina Misericordia (o Rosario → Coronilla) → primer paso
5. Pasos: abrir la Coronilla guiada en ES, EN o PT y leer la segunda cita.
6. Esperado: el texto de 811 sin cortes que alteren el sentido: «At the hour of their death, I defend as My own glory every soul that will say this chaplet» (Diario 811).
7. Observado: «Quienquiera que la rece recibirá gran misericordia a la hora de la muerte […] Defenderé como Mi propia gloria a cada alma que rece esta coronilla». La elipsis une 687 con 811 y suprime «En la hora de su muerte», que en 811 limita la promesa. Leída así, la defensa parece incondicional y para toda la vida.
8. Evidencia: `RosaryScreen.kt:1895-1900` (`chapletQuote`, fuente «687 y 811»). Fuentes: [NACN, Divine Mercy Chaplet Promises (PDF)](https://nacn-usa.org/wp-content/uploads/Divine-Mercy-Chaplet-Promises.pdf), «(811): At the hour of their death, I defend as My own glory every soul that will say this chaplet». [Marians of the Immaculate Conception](https://www.thedivinemercy.org/node/100007359), entrada del 10-XII-1936: «At the hour of death I defend as My glory every soul that will recite this Chaplet». La edición autorizada en polaco o en inglés de las Hermanas (saint-faustina.org) no se pudo leer como texto. Las dos fuentes, una de ellas la de los Marianos, que editan el Diario en inglés, coinciden.
9. Archivo: `app/src/main/java/com/example/ui/screens/RosaryScreen.kt:1880-1923`
10. Causa probable: se mantuvo «la cita de siempre» (comentario de la l. 1894) y se marcó el hueco con «[…]», pero el hueco cae justo sobre la condición temporal.
11. Solución: no tocar ningún texto del Diario. Cambiar solo la selección de la cita para que conserve la cláusula: «[…] En la hora de su muerte defenderé como Mi propia gloria a cada alma que rece esta coronilla» (traducción oficial de cada idioma) y poner cada número de Diario junto a su frase. Pedir revisión humana de la traducción ES/PT antes de publicar.
12. Riesgo de regresión: bajo (texto y etiqueta `mercy_chaplet_promise_source`).
13. Esfuerzo: S
14. Dependencias: revisión de la traducción autorizada en ES y PT (Misericordia Publications / Hermanas).
15. Prueba de aceptación: en los tres idiomas, la cita atribuida a 811 contiene la cláusula de la hora de la muerte. Una prueba de cadena sobre `MercyHourPromise` lo comprueba.

### CAL-03 · P2 · En PT, «Santo Tomás de Aquino» no encuentra a santo Tomás y sí a san Alberto Magno. Un tratamiento distinto anula la búsqueda
1. ID: CAL-03
2. Severidad: P2
3. Pantalla: Santos (buscador) y búsqueda global
4. Ruta: Más → Santos → «Buscar un santo», o el icono de búsqueda global
5. Pasos: con la app en PT, buscar «Santo Tomás de Aquino», «Santo Tomás» o «San Tomás de Aquino». En ES, buscar «São Judas Tadeu» o «Santo Rita».
6. Esperado: santo Tomás de Aquino como primer resultado. «Santo Tomás de Aquino» es una forma habitual en portugués junto a «São Tomás».
7. Observado (cálculo con el algoritmo real): PT «Santo Tomás de Aquino» → solo `albert_the_great_bishop` (puntuación 620). PT «Santo Tomas» → Fisher/More y Alberto, sin ningún Tomás de Aquino. PT «San Tomas de Aquino» → solo Alberto. ES «São Judas Tadeu» → 0. ES y PT «Santo Rita» → 0. Todo token debe aparecer (`score` devuelve 0 en cuanto falta uno), y el tratamiento «santo/são/san/saint» del título varía por idioma y por santo.
8. Evidencia: `SearchIndex.kt:78-88` (`else -> return 0`); `SaintSearch.kt:24-26` (`tokens.all { … }`); título PT `"São Tomás de Aquino, presbítero e doutor da Igreja"` (GeneralRomanSanctoral.kt:29). Simulación: `/tmp/sim_saints.py`, réplica de `SearchText.fold`/`indexOfWord`/`score` sobre GeneralRomanSanctoral.kt y `assets/saints/*.json`.
9. Archivos: `app/src/main/java/com/example/data/search/SaintSearch.kt:44-46`, `SearchIndex.kt:52-101`
10. Causa probable: no hay sinónimos para los tratamientos.
11. Solución puntual: en `SaintSearch.tokens` y en el `search` global, cuando la consulta tiene al menos otro token, descartar los tratamientos (`san, santo, santa, santos, sao, saint, st, st., beato, beata, blessed, bem-aventurado`) o tratarlos como opcionales. Ordenar por el resto de los tokens.
12. Riesgo de regresión: medio-bajo. «Santa Rita» y «Santo Tomás» deben seguir dando el mismo primer resultado. Hay que revisar SaintsSearchParityTest.
13. Esfuerzo: S
14. Dependencias: ninguna
15. Prueba de aceptación: ver la PROPUESTA DE PRUEBA `SaintsHonorificSearchTest`.

### CAL-04 · P3 · «Rezar ambas» reanuda un ciclo parcial de un año anterior en lugar de seguir el calendario
1. ID: CAL-04 · 2. P3 · 3. Divina Misericordia → «Rezar ambas» · 4. Orar → Ocasiones → Divina Misericordia
5. Con los días 1–4 marcados en 2026 y sin terminar, pulsar «Rezar ambas» el Viernes Santo de 2027 (26-III).
6. Esperado: el día 1 del ciclo de 2027, o una pregunta: «¿Continuar el ciclo de 2026 o empezar hoy?».
7. Observado: abre el día 5. `mercyIntentionDay` toma el primer día pendiente de cualquier ciclo parcial sin mirar su fecha.
8. Evidencia: `MercyNovenaInvitationCard.kt:175-181`; `PrayersAndNovenasScreen.kt:629-631` pasa solo `daysPrayed`, sin `startedOn`; `novenaDaysPrayed` (l. 3771-3781) no filtra por fecha. La prueba `combinedDayFollowsCalendarUnlessThereIsAnUnfinishedCycle` no cubre el caso de otro año.
9. Archivos: los indicados en el punto 8. 10. Causa: falta la dimensión temporal del ciclo (es la misma raíz que CAL-01).
11. Solución: pasar `startedOn[NOVENA_ID]` y considerar caducado un ciclo iniciado antes de `windowFor(today).start − 9 días`. Nunca borrar el progreso, solo dejar de proponerlo. 12. Riesgo: bajo. 13. S. 14. CAL-01.
15. Aceptación: `mercyIntentionDay(2027-03-26, {1,2,3,4}, startedOn = 2026-04-03)` = 1, y con `startedOn = 2027-03-26` = 5.

### CAL-05 · P3 · La evidencia visual A05C muestra la imagen de la Divina Misericordia sin rostro; el código posterior la corrige, pero la captura no se ha regenerado
1. ID: CAL-05 · 2. P3 · 3. Día de la novena (modo combinado), tarjeta de imagen · 4. Rezar ambas → Día 3
5. Abrir `docs/projects/vida-catolica/informes/A05C/continuar-es.png`.
6. Esperado: la imagen con el rostro de Jesús visible (alineación superior en un recorte 16:9).
7. Observado: la captura recorta desde el cuello hasta la cintura, es decir, la alineación antigua `BiasAlignment(0f,-0.4f)`. En bb112e6 el código ya usa `Alignment.TopCenter` para esta novena (PrayersAndNovenasScreen.kt:3462). Cálculo sobre el asset `heroes/mysteries/divine_mercy.jpg` (830×1400 px, retrato): con TopCenter y 16:9 se ve el 0–33 % superior, que incluye la aureola, el rostro y las manos (PASS por cálculo). Además, `AppRemoteImage` aplica `alignment` solo en la ruta `AsyncImage`. Con `imageUrl` en blanco usa la alineación del manifiesto (focusY 0.02), que también es correcta.
8. Evidencia: `git log -S` sitúa TopCenter en bb112e6, y la captura procede de 5764bfc.
9. Archivos: `docs/projects/vida-catolica/informes/A05C/continuar-es.png`; `LumenExtras.kt:1067-1076`. 10. Causa: la evidencia no se regeneró tras el cambio.
11. Solución: regenerar la captura con `FullAppScreenshotTest` y, a ser posible, sobre la imagen remota `divine-mercy-teaser.png`, cuya composición no se ha comprobado aquí. 12. Ninguno. 13. S. 14. Gradle/Robolectric (BLOCKED aquí).
15. Aceptación: la nueva captura muestra el rostro completo y la aureola dentro del marco.

### CAL-06 · P3 · Título litúrgico incompleto: «Domingo de la Divina Misericordia» omite «II Domingo de Pascua»
1. CAL-06 · 2. P3 · 3. Inicio, Calendario, widgets y avisos del 2.º domingo de Pascua · 4. Inicio / Calendario
5. Abrir el día 4-IV-2027. 6. Esperado: «II Domingo de Pascua o de la Divina Misericordia», como en la denominación de la Iglesia. El decreto de la Penitenciaría (2002) dice «Second Sunday of Easter or Divine Mercy Sunday» ([vatican.va](https://www.vatican.va/roman_curia/tribunals/apost_penit/documents/rc_trib_appen_doc_20020629_decree-ii_en.html)).
7. Observado: `LocalizedText("Domingo de la Divina Misericordia", "Divine Mercy Sunday", "Domingo da Divina Misericórdia")`.
8. Evidencia: `LiturgicalCalendar.kt:765-767`. 9. El mismo archivo. 10. Se acortó el título. 11. Usar «II Domingo de Pascua o de la Divina Misericordia» / «Second Sunday of Easter (Divine Mercy Sunday)» / «II Domingo da Páscoa ou da Divina Misericórdia». Es una cadena de la interfaz, no un texto litúrgico. 12. Bajo; hay que revisar las pruebas que comparan el título. 13. S. 14. Ninguna. 15. `dayInfo(2027-04-04).title.es` contiene «II Domingo de Pascua».

### CAL-07 · P3 · Coincidencias futuras entre solemnidades móviles y fijas sin regla de traslado (Corpus Thu = 24-VI-2038; Sagrado Corazón = 29-VI-2057/2068)
1. CAL-07 · 2. P3 (lejano, pero el motor calcula cualquier año) · 3. Calendario · 4. Calendario → 24-VI-2038
5. `dayInfo(2038-06-24)` y `dayInfo(2057-06-29)`.
6. Esperado: que ninguna solemnidad desaparezca. La que tenga menor precedencia se traslada según las Normas Universales del Año Litúrgico, n. 60. Como no hay decreto específico, al menos hay que señalarlo.
7. Observado (estático): `movableFor` devuelve Corpus/Sagrado Corazón antes de mirar la fija, y `fixedTransfers` solo trata el 24-VI frente al Sagrado Corazón. La Natividad de san Juan Bautista (2038) y san Pedro y san Pablo (2057, 2068) no se muestran ni se trasladan. Cálculo de colisiones entre 2026 y 2100: corpusThu 2038-06-24; sacredHeart 2033-06-24, 2044-06-24 (cubiertos), 2057-06-29 y 2068-06-29 (sin cubrir).
8. Evidencia: `LiturgicalCalendar.kt:402-428` y 594-604. 9. El mismo archivo. 10. Se implementó solo la regla del decreto del 24-VI.
11. Solución: en `fixedTransfers`, si el 24-VI o el 29-VI coincide con `corpusChristi(year, rules)` o con `sacredHeart(year)`, trasladar la fija al primer día libre siguiente (NULA 60). Documentarlo como provisional a falta de decreto. 12. Bajo. 13. S. 14. Validación humana con el Ordo de esos años. 15. `dayInfo(2038-06-25).celebration.id == "nativity_of_john_the_baptist"` (o la decisión que se adopte).

### CAL-08 · P3 · Copias editoriales de la novena que amplían promesas o tienen errores
1. CAL-08 · 2. P3 · 3. Ficha «Novena a la Divina Misericordia» · 4. Orar → Novenas → Divina Misericordia
7. EN: «…experience the ocean of grace poured out for all souls». Atribuye a rezar la novena la imagen de Diario 699, que se refiere a la Fiesta y a quienes se acercan a la fuente de la misericordia con confesión y comunión ([Hermanas, Feast of Mercy](https://www.saint-faustina.org/feast-of-mercy/)). ES: «para prepararla para la Fiesta» (el pronombre debería ser «prepararse»).
8. Evidencia: `assets/novenas/index.json`, entrada `novena-a-la-divina-misericordia`, campo `description`. Es una descripción editorial, no texto de la oración.
11. Solución: EN «Pray the nine-day novena St Faustina recorded (Diary 1209–1229) to prepare for the Feast of Mercy, bringing a different group of souls each day.» ES «…para prepararse para la Fiesta…». 12. Ninguno. 13. S. 14. Ninguna. 15. La descripción no promete gracias por rezar la novena.
(Campos 5, 6, 9 y 10: los del punto 7; la causa es un texto heredado de la fuente catholicnovenaapp.)

### CAL-09 · P3 · La ficha de san Francisco de Sales afirma que es patrón de periodistas sin citar la fuente primaria
1. CAL-09 · 2. P3 · 3. Santos → San Francisco de Sales · 4. Santos → 24 enero
7. La ficha dice: «Es patrón de los escritores, de los periodistas y de la prensa católica». Fuentes listadas: Martirologio, Catholic Encyclopedia e Introducción a la vida devota.
8. Pío XI, *Rerum omnium perturbationem* (26-I-1923), n. 34: «St. Francis de Sales … to be the Heavenly Patron of all Writers» ([vatican.va](https://www.vatican.va/content/pius-xi/en/encyclicals/documents/hf_p-xi_enc_26011923_rerum-omnium-perturbationem.html)). El patronazgo es correcto y la encíclica se dirige en especial a los periodistas católicos, pero esa fuente no figura.
9. `app/src/main/assets/saints/saints-q1.json` (clave `francis_de_sales_bishop`, `sources`). 11. Añadir la encíclica a `sources`. 12. Ninguno. 13. S. 15. Las fuentes del perfil incluyen la URL de vatican.va.
(Campos 5, 6, 10 y 14 no aplican.)

### CAL-10 · P3 · Santo Sepulcro presentado como basílica menor apoyándose solo en una fuente secundaria
1. CAL-10 · 2. P3 · 3. Santuarios → Santo Sepulcro → Indulgencia · 4. Más → Santuarios
7. Se aplica el § 1, 2.º de la concesión 33 (basílica menor) sobre la base de GCatholic. El propio informe F01 reconoce: «ninguna segunda fuente dice "basílica menor" para el Santo Sepulcro ni para Santiago» (F01.md:61).
8. `PilgrimageAndHabitsData.kt:104-108` (`listOf(Clause.MINOR_BASILICA, Clause.SANCTUARY)`); `docs/projects/vida-catolica/informes/F01.md:23,61`.
11. Hasta confirmarlo con la Custodia de Tierra Santa o con el Patriarcado, mostrar solo el § 1, 4.º (santuario) para el Santo Sepulcro, o marcar el 2.º como «por confirmar». 12. Bajo. 13. S. 14. Confirmación humana. 15. La ficha no afirma el § 1, 2.º sin una fuente primaria.

---

## Comprobaciones

| Área | Comprobación | Método | Resultado | Evidencia |
|---|---|---|---|---|
| Misericordia | Ventana: Viernes Santo (E−2) al sábado de la octava (E+6). 2027: 26-III→3-IV. 2028: 14-IV→22-IV | cálculo + estática | PASS | MercyNovenaInvitation.kt:52-55 |
| Misericordia | Inicio el Viernes Santo con la Pasión en primer lugar (tarjeta y notificación) | estática | PASS | Card.kt:110-118; Invitation.kt:82-86 |
| Misericordia | «Rezar la Coronilla» y «Novena con intenciones» separados; «Rezar ambas» solo si la novena no está suspendida | estática | PASS | Card.kt:153-169; Screen.kt:1673-1675 |
| Misericordia | Abre el día correcto (calendario o primer pendiente) | estática + prueba existente | PASS (salvo CAL-04) | Card.kt:176-181 |
| Misericordia | Corte de la intención antes de «Coronilla…» en 9 días × 3 idiomas (27/27) | cálculo | PASS | assets/novenas/002.json |
| Misericordia | Continuar → Coronilla detiene la narración y vuelve al mismo día; Atrás regresa a la ocasión | estática | PASS | Screen.kt:719-737, 3387-3396 |
| Misericordia | Ningún día se completa solo; la selección del día es manual (tira) | estática | PASS | Screen.kt:730-734, 3398-3440 |
| Misericordia | Recordatorio opcional, único, cancelable; nunca suena tarde | estática + pruebas | PASS | Invitation.kt:104-149 |
| Misericordia | Recordatorio con progreso parcial antiguo | estática | FAIL | CAL-01 |
| Misericordia | Progreso parcial en «Rezar ambas» (años distintos) | estática | FAIL | CAL-04 |
| Misericordia | Encuadre del rostro: TopCenter / focusY 0.02 sobre un retrato de 830×1400 | cálculo | PASS | Screen.kt:3462; heroes/mysteries/manifest.json |
| Misericordia | Captura de la evidencia actualizada | estática | PARTIAL | CAL-05 |
| Misericordia | Jerarquía: «Continuar con la Coronilla» primario y «Completar día» secundario; la reproducción en la barra inferior | estática + captura | PASS (con dos llenos dorados en pantalla; pendiente revisión visual en dispositivo) | Screen.kt:3387-3420 |
| Misericordia | Distinción: novena de coronillas = Diario 796; novena con intenciones = 1209–1229 | fuente externa | PASS | Card.kt:105-128; [saint-faustina.org/feast-of-mercy](https://www.saint-faustina.org/feast-of-mercy/) |
| Misericordia | Cita de 796 «toda clase de gracias» limitada a la novena de coronillas y marcada como revelación privada | fuente externa | PASS | MercyPracticeGuide.kt:88-92 |
| Misericordia | La promesa de 1209 no se generaliza; 1541 no se cita en ningún sitio | estática (grep) | PASS | sin apariciones de 1541 |
| Misericordia | Promesas 687/811 en la Coronilla | fuente externa | FAIL | CAL-02 |
| Misericordia | Guía de la Coronilla (476, 475–476, 1320, 1572) | estática | PASS | MercyPracticeGuide.kt:72-85 |
| Misericordia | Indulgencia del domingo según el decreto de 2002 (lugar, oraciones, desapego, tres condiciones, impedidos, cláusula de imposibilidad) | fuente externa | PASS | MercyPracticeGuide.kt:99-116; [decreto 2002](https://www.vatican.va/roman_curia/tribunals/apost_penit/documents/rc_trib_appen_doc_20020629_decree-ii_en.html) |
| Misericordia | Nota pastoral: rezar no garantiza automáticamente (día 7) | estática | PASS | 002.json days[6].editorialNote |
| Misericordia | Descripción editorial EN/ES | fuente externa | FAIL (P3) | CAL-08 |
| Misericordia | Escucha, TalkBack, teléfono | — | HARDWARE REQUIRED | — |
| Santos | «Periodistas»/«Periodista» → Francisco de Sales (ES); «journalists» (EN), «jornalistas» (PT) | cálculo | PASS | sim_saints.py |
| Santos | Patronazgo de periodistas y escritores (Pío XI 1923, n. 34) | fuente externa | PASS (fuente no citada: CAL-09) | vatican.va |
| Santos | «Tomas Aquino» sin tildes → Tomás de Aquino primero (ES/PT; 993/994) | cálculo | PASS | SearchText.kt:15-34 |
| Santos | «Santo Tomás de Aquino» ES → único resultado | cálculo | PASS | — |
| Santos | «Santo Tomás de Aquino» PT | cálculo | FAIL | CAL-03 |
| Santos | «Santa Rita» ES/PT → Rita de Cascia (1298/1297) | cálculo | PASS | — |
| Santos | «San Judas Tadeo» ES → Simón y Judas (640, por «Tadeo» en la biografía); PT «São Judas Tadeu» → 1095 | cálculo | PASS | — |
| Santos | Normalización de tildes y mayúsculas idéntica en Santos y en la búsqueda global | estática + prueba | PASS | SaintSearch.kt; SaintsSearchParityTest |
| Santos | Correspondencia de oraciones por ID de calendario (`occasion.calendar`), no por nombre | estática | PASS | SaintsScreen.kt:535-545; prayers/occasions.json |
| Santos | Botón Rezar: una oración la abre directamente (Rita → `prayer_to_st_rita`; Judas → `st_jude_thaddeus`); varias abren un selector (Tomás de Aquino: 8) | estática | PASS | SaintsScreen.kt:591-627 |
| Santos | Perfil sin oración enlazada (Francisco de Sales): el botón se oculta | estática | PASS | SaintsScreen.kt:621 |
| Santos | Volver al mismo perfil tras rezar; búsqueda conservada (`SaintsFilters.Saver`, SaveableStateProvider) | estática | PASS | MainApp.kt:1113-1128; SaintsScreen.kt:154-158 |
| Santos | Favoritos de santos | estática | PARTIAL (la app no tiene favoritos de santos; no aplica) | grep sin resultados |
| Calendario | Pascua 2027 = 28-III; 2028 = 16-IV (algoritmo Meeus igual al de Kotlin; pruebas l. 47) | cálculo | PASS | LiturgicalCalendar.kt:168-185 |
| Calendario | Ceniza 2027 = 10-II, 2028 = 1-III; Pentecostés 2027 = 16-V, 2028 = 4-VI; Ascensión jueves 2027 = 6-V (domingo 9-V); Corpus 27-V (domingo 30-V); Adviento 2027 = 28-XI | cálculo + fuente externa (LitCal: Ceniza 10-II, Pascua 28-III, Divina Misericordia 4-IV, Bautismo 10-I) | PASS | LitCal API 2027; C04V |
| Calendario | Traslados: Epifanía (domingo 2–8 I; 2027 = 3-I), Bautismo en lunes si 7–8 I | cálculo | PASS | l. 199-211 |
| Calendario | San José: en Semana Santa → sábado previo; en domingo → lunes (2028 → 20-III) | cálculo | PASS | l. 406-413; Regression l. 43-44 |
| Calendario | Anunciación en Semana Santa u octava → lunes tras la octava (2027 → 5-IV) | cálculo | PASS | l. 414-420; revision.tsv |
| Calendario | Inmaculada en domingo → lunes; Juan Bautista frente al Sagrado Corazón → 23-VI | estática | PASS | l. 421-426 |
| Calendario | Otras coincidencias de solemnidades (2038, 2057, 2068) | cálculo | FAIL (P3) | CAL-07 |
| Calendario | Inmaculado Corazón frente a otra memoria obligatoria: ambas opcionales (2026: san Antonio; 2027: san Bonifacio) | estática | PASS | l. 580-592 |
| Calendario | Memoria movible frente a solemnidad o fiesta: se omite (Inmaculado Corazón 24-VI-2028) | estática | PASS | l. 593-595 |
| Calendario | Ciclo dominical B y ferial I en el año litúrgico 2027 | cálculo | PASS | l. 242-253 |
| Calendario | Fiestas del Señor y Letrán sustituyen el domingo del Tiempo Ordinario; santos no | estática | PASS | l. 609-617; GRS.kt:201 |
| Calendario | Diez días de precepto universales (c. 1246 § 1) y aviso opcional del traslado | estática | PASS | l. 278-330, 771-783; NoticeSelector.kt:99-124 |
| Calendario | Ayuno: Ceniza y Viernes Santo; abstinencia todos los viernes salvo solemnidad (c. 1251), incluida la octava de Pascua y el Sagrado Corazón | estática | PASS | l. 641, 701-702, 756-763 |
| Calendario | María Magdalena con grado de fiesta (decreto 3-VI-2016) aunque LitCal dé memoria | fuente externa | PASS | [decreto](https://www.vatican.va/roman_curia/congregations/ccdds/documents/sanctae-m-magdalenae-decretum_sp.pdf) |
| Calendario | Inscripciones recientes con año (Teresa de Calcuta 2025, Newman 2026) | fuente externa | PASS | [Sala Stampa 2025-02-11](https://press.vatican.va/content/salastampa/en/bollettino/pubblico/2025/02/11/250211b.html); [decreto Newman](https://www.vatican.va/content/romancuria/en/dicasteri/dicastero-culto-divino-e-disciplina-sacramenti/documenti/20251109-decreto-iscrizione-newman.html) |
| Calendario | 219 entradas de GeneralRomanSanctoral revisadas: ninguna celebración local presentada como universal (Guadalupe, Juan Diego, Fátima, Loreto y Rita son memorias opcionales del Calendario General) | estática | PASS | GeneralRomanSanctoral.kt |
| Calendario | 159 candidatas de C04V: identificador y fecha coherentes con el santo y con el calendario general; las 4 que cambian con los traslados son correctas | estática + cálculo | PARTIAL (requiere validación humana una a una, como dice C04V; aquí no se vio ninguna colisión) | C04V/revision.tsv |
| Calendario | Respuesta completa de LitCal 2027 descargada | — | BLOCKED (curl 403 del proxy; WebFetch truncó la respuesta en marzo) | — |
| Calendario | Años bisiestos: ningún santo el 29-II; el ancla de la lista cae en el 27-II | estática | PASS | GRS.kt:44-45; SaintsScreen.kt:172-175 |
| Calendario | Zona horaria, medianoche y cambio de año: `today()` usa el reloj del dispositivo, Inicio se recalcula cada minuto, widgets con alarma de medianoche y TIME_SET/TIMEZONE_CHANGED | estática | PASS | LiturgicalCalendar.kt:901-908; AppWidgets.kt:56-146; Manifest:109-110 |
| Calendario | Inicio y widgets usan las mismas `prefs.calendarRules` y `dayInfo` | estática | PASS | AppWidgets.kt:205-211; WidgetContent.kt:101-102 |
| Calendario | Widget en dispositivo real a medianoche | — | HARDWARE REQUIRED | — |
| Indulgencias | Concesión 33, 4.ª ed. 1999: 1.º basílicas patriarcales; 2.º basílica menor (Pedro y Pablo, titular, 2-VIII, un día al año); 3.º catedral (sin «un día al año»); 4.º santuario (titular, un día al año, peregrinación en grupo); § 2 estacional | fuente externa | PASS | PilgrimageAndHabitsData.kt:28-46; [IntraText LAT0754 _P17](https://www.intratext.com/IXT/LAT0754/_P17.HTM) |
| Indulgencias | La app separa la obra y las condiciones de una promesa automática («La visita por sí sola no garantiza…») | estática | PASS | PilgrimageAndHabitsData.kt:14-18 |
| Indulgencias | Estatus canónico de cada santuario | fuente externa | PARTIAL | CAL-10 |

---

## PROPUESTA DE PRUEBA: SaintsHonorificSearchTest

```kotlin
package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.data.models.AppLanguage
import com.example.data.repository.CatholicDataRepository
import com.example.data.repository.SaintsCatalog
import com.example.data.search.SearchSection
import com.example.data.search.SearchSources
import com.example.data.search.SearchType
import com.example.ui.screens.SaintsSearchScope
import com.example.ui.screens.saintCelebrations
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** CAL-03: a different honorific (Santo/São/San/Saint) must not hide the saint the other words name. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SaintsHonorificSearchTest {
    private val app get() = ApplicationProvider.getApplicationContext<Application>()
    private val repos = ArrayList<CatholicDataRepository>()
    @After fun close() { repos.forEach { it.close() } }

    private fun first(query: String, language: AppLanguage): Pair<String?, String?> {
        val repo = CatholicDataRepository(app).apply { setLanguage(language) }.also { repos += it }
        val catalog = SaintsCatalog.default
        val scope = SaintsSearchScope(language, saintCelebrations(), catalog.byKey, catalog.world)
        val index = SearchSources.build(repo, language, listOf(SearchSection("SAINTS", "Santos")))
        val global = index.search(query).firstOrNull { it.type == SearchType.SAINT }?.results?.firstOrNull()?.id
        val santos = scope.general(query).map { it.key }.firstOrNull { it == "thomas_aquinas_priest" || it == "rita_of_cascia_religious" || it == "simon_and_jude_apostles" }
        return santos to global
    }

    @Test fun honorificsInAnotherFormStillFindTheSaint() {
        assertEquals("thomas_aquinas_priest" to "thomas_aquinas_priest", first("Santo Tomás de Aquino", AppLanguage.PT))
        assertEquals("thomas_aquinas_priest" to "thomas_aquinas_priest", first("San Tomas de Aquino", AppLanguage.PT))
        assertEquals("simon_and_jude_apostles" to "simon_and_jude_apostles", first("São Judas Tadeu", AppLanguage.ES))
        assertEquals("rita_of_cascia_religious" to "rita_of_cascia_religious", first("Santo Rita", AppLanguage.ES))
        // Unchanged today:
        assertEquals("rita_of_cascia_religious" to "rita_of_cascia_religious", first("Santa Rita", AppLanguage.ES))
    }
}
```

## PROPUESTA DE PRUEBA: MercyReminderStaleCycleTest

```kotlin
package com.example

import com.example.data.liturgy.CalendarDate
import com.example.ui.screens.mercyIntentionDay
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * CAL-01/CAL-04: an unfinished cycle from a previous year is not this year's novena. It must not move «Rezar ambas»
 * off the calendar day (and, with the same rule in onFire, must not silence the reminder the person chose).
 * Expects the fix to add the cycle's start to mercyIntentionDay (epoch day; null = unknown).
 */
class MercyReminderStaleCycleTest {
    private fun d(y: Int, m: Int, day: Int) = CalendarDate(y, m, day)

    @Test fun aCycleFromLastYearDoesNotLeadThisYearsDay() {
        val lastYear = d(2026, 4, 3).toEpochDay()
        val thisYear = d(2027, 3, 26).toEpochDay()
        assertEquals(1, mercyIntentionDay(d(2027, 3, 26), setOf(1, 2, 3, 4), startedOnEpochDay = lastYear))
        assertEquals(5, mercyIntentionDay(d(2027, 3, 30), setOf(1, 2, 3, 4), startedOnEpochDay = thisYear))
    }
}
```

## Notas para la memoria del coordinador
- No hay datos nuevos sobre la persona en esta tarea.
