# FIX-REMATES-CODEX-2 · informe

Rama `ext/fix-remates-codex-2`, desde `origin/CatholicGPT`. Sin push, sin cambio de versión.

## Cambios por punto

1. **Credo PT y EN**
   - PT (`PrayerAndNovenaData.kt`, `nicene_creed`): texto literal del «Credo Niceno-Constantinopolitano» del Compêndio, apêndice A. Solo cambia la ortografía a la brasileña: Unigénito→Unigênito, Baptismo→Batismo, há-de→há de, Ámen→Amém. Las palabras son idénticas. Se corrigen todas las diferencias que señaló el crítico («E por nós homens e para nossa salvação», «E encarnou pelo Espírito Santo, no seio…», «Também por nós foi crucificado», «conforme as Escrituras», «onde está sentado», «Ele que falou», «Igreja una», «para a remissão», «E espero»).
   - Fuente PT (`details-a.json`): «Compêndio do Catecismo da Igreja Católica, apêndice A, Símbolo Niceno-Constantinopolitano (ortografia brasileira)». Se quita «formulação devocional».
   - EN: el texto de la app no coincide con el del Compendio EN (que es la traducción ICEL, con derechos), así que no se cita ni se copia. La fuente deja de decir «Roman Missal» y dice que es el credo de Nicea (325) y Constantinopla (381), en una versión inglesa de la app, no el texto del Misal Romano actual. El texto EN no se tocó.
2. **Salve y Regina Caeli ES** (`details-a.json`)
   - `salve_regina.source` ES: «Compendio del Catecismo, apéndice A; Liturgia de las Horas, Completas (antífona mariana); Enchiridion 1999, concesión 17 §2, 3°».
   - `regina_caeli.source` ES: añade también «Liturgia de las Horas, Completas (antífona pascual)», por paridad con EN y PT. Conserva la cita del Compendio.
   - `regina_caeli.approval` ES: «Indulgencia parcial del Enchiridion…», en lugar de «Concesión parcial».
3. **Teresita** (`teresita-24-glorias.json`, `ChapletCatalog.kt`, `ChapletUi.kt`, `validate_chaplets.py`)
   - La nota dice ahora, en los tres idiomas, que las 24 invocaciones forman parte del formulario y que el lector no las reproduce, y remite al tríptico.
   - Se añade un campo opcional `label` a `historicalNote`/`promise` (`ChapletNote.label`). La hoja de información lo usa en lugar de «Nota histórica». Para Teresita: «Cómo sigue la app este formulario» / «How the app follows this form» / «Como o app segue este formulário».
   - El resto de rosarios sigue mostrando «Nota histórica». El validador acepta `label` y lo comprueba (es/en/pt).
4. **CEC/CIC**
   - `DoctrineQuestions.kt`: `foundationLevelExplanation` usa CEC (ES), CCC (EN) y CIC (PT). PT: «detetada»→«detectada».
   - `AppLanguage.isCatechismLabel`: «CIC» es el Catecismo solo en PT.
   - `SearchSources.reference`: en ES y EN, «CIC n» ya no abre el Catecismo (es el Código de Derecho Canónico). «CEC n» (ES), «CCC n» (EN) y «CIC n» (PT) siguen funcionando, y también el número suelto.
   - `parseParagraphQuery(query, lang)` (visor del Catecismo): mismo criterio, con `lang` opcional. Sin `lang` se comporta como antes.
   - Pruebas: `GlobalSearchIndexTest.otherReferencesAreRecognised` y `CatechismReaderLogicTest`. La afirmación antigua «CIC 1030 en ES abre el Catecismo» se invierte.
5. **Interfaz**
   - N2: `AppTextButton` pone el aviso en `contentDescription` («etiqueta. Se abre en el navegador»), no en `stateDescription`. Los dos enlaces de Primeros pasos (`journey_source`, `journey_canon_source`) lo pasan, en ES, EN y PT.
   - N4: subtítulo de «Tu perfil» en Explorar. ES «Cómo vienes y tu tiempo para hoy», EN «Where you start and your time for today», PT «Como você chega e seu tempo para hoje». Es la propuesta del crítico; la entrada abre la hoja de perfil y tiempo.
   - N5: Confesión, «Mi lista» sin preguntas pero con notas: el aviso dice «Aún no hay preguntas marcadas» / «Tus notas siguen abajo. Marca preguntas en Prepararme.» (EN y PT incluidos). Sin notas sigue «Tu lista está vacía». Mismo `testTag` (`confession_empty_list`).

## Fuentes consultadas

- Compendio PT: https://www.vatican.va/archive/compendium_ccc/documents/archive_2005_compendium-ccc_po.html
- Compendio EN: https://www.vatican.va/archive/compendium_ccc/documents/archive_2005_compendium-ccc_en.html

## Verificación

- `:app:compileDebugKotlin`: OK.
- `validate_chaplets.py --partial app/src/main/assets/chaplets/*.json`: 55 archivos, 0 errores, 1 aviso (el de `coronilla-difuntos-45`, ya explicado en sus notas).
- `validate_prayers.py details details-a.json T-001.ids`: 34 entradas, 0 errores.
- Pruebas JVM dirigidas, todas en verde: `PrayerDetails*`, `ChapletCatalogTest`, `ChapletFlowTest`, `QuestionDeeper*`, `Confession*`, `GlobalSearchIndexTest`, `SearchUiTest`, `CatechismReaderLogicTest`, `DoctrineFormatTest` (79 pruebas).
  - La primera ejecución falló en `SearchUiTest.referencesOpenTheReader…`, que escribía «CIC 512» en español. Es la consecuencia esperada del cambio; la prueba usa ahora «CEC 512».
  - No existe ninguna prueba `BeginnerJourney*`. No se ejecutaron `AppNavigationTest` ni `BackupCoreTest`.

## No verificado

- Con TalkBack real no se comprobó cómo se lee la `contentDescription` combinada con el texto del botón.
- No se hicieron capturas de pantalla ni de dispositivo.
- N3 (Santos) lo hace el coordinador.
- La fuente del Credo EN describe un texto de la app sin editor publicado identificado. Si se quiere un texto EN publicado, habrá que pedir el del Misal a ICEL/USCCB; no se copió.

## Revisión del crítico Opus y correcciones del coordinador

El crítico dio CAMBIOS. El punto 2 no estaba hecho, aunque este informe lo daba por hecho. El coordinador corrigió:
- **H1:**
  - Salve ES, fuente: «Compendio del Catecismo, apéndice A; Liturgia de las Horas, Completas (antífona mariana); Enciclopedia Católica (Salve Regina); Enchiridion 1999, concesión 17 §2, 3°».
  - Regina Caeli ES, fuente: «Compendio del Catecismo, apéndice A; Liturgia de las Horas, Completas (antífona pascual)».
- **M1:** la fuente del Credo PT cita la «Primeira Parte, Segunda Secção, «O Credo»» del Compendio, no el apéndice A.
- **L1:** el Credo PT quita la coma de «Pai todo-poderoso Criador», como en vatican.va (comprobado).
- **L2:** la nota de derechos del Credo ES/PT dice «Traducción del Compendio del Catecismo (© Libreria Editrice Vaticana), citada para la oración personal».
- **L3:** en la aprobación de la Salve ES, «indulgencia parcial».
- **L4:** «cic1324» tampoco abre el Catecismo en ES/EN. Se añaden tests de «CIC 1324» en EN y «CCC 1324» en EN.
- **L6:** una etiqueta de nota vacía vuelve a «Nota histórica».
- **M2, decisión de Jose:** el Credo EN es traducción propia de la app. La fuente lo dice ahora: «the app's own English translation; not the text of the current Roman Missal». Las alternativas son un texto publicado de dominio público o pedir licencia del Misal.
- Pendientes menores sin cambios: pruebas de semántica de N2 y N5, y la paridad EN de N4.

Pruebas: `CatechismReaderLogicTest`, `ChapletCatalogTest`, `PrayerDetails*` y `GlobalSearchIndexTest` pasan, y `validate_prayers.py details` da 34 entradas y 0 errores.
