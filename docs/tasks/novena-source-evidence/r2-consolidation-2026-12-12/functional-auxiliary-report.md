## RESULT

Revisé los **157 pares del residual del lote 71**, con prioridad para los **82 sin marcas de seguimiento posterior en ese CSV**. El cribado cubrió 2.285 jornadas‑idioma en 64 fichas. Las 82 prioritarias aportaron 939 jornadas y 291 cuerpos distintos por par. Encontré dos oportunidades funcionales reproducibles y preparé diffs independientes:

- **002 EN/PT, D1–D9.** La narración lee la indicación del Padre Nuestro y el Ave María de apertura de la Coronilla y pasa al Credo sin recitar las dos fórmulas. El candidato desarrolla ambas en su lugar.
- **255 ES/EN/PT, D1.** El cuerpo prescribe tres Padrenuestros y tres Avemarías. El lector deja ambas cantidades sin ayuda de registro. El candidato presenta dos contadores voluntarios independientes, de modo que el lector no decide el orden de recitación.

Son **cinco pares con propuestas parciales**, con 18 jornadas de apertura narrada y tres de registro manual. El resultado acreditado sigue siendo **591/591 ordinarios, 18/20 especiales, 609/611 rituales y 6.621 jornadas**. La base del examen fue `5eae56ef4961b83884107887fba56885b4c0e5a8`. Durante el trabajo, la rama avanzó a `376a53c8479bf85f1172293a3a60d498f6bdd520`, que añadió dos documentos de coordinación. Comprobé identidad de blobs con la base para 76 archivos relevantes. [Residual del lote 71](docs/tasks/novena-source-evidence/lot71-2026-12-12/residual-followup.csv) · [Expediente del lote 71](docs/tasks/novena-source-evidence/lot71-2026-12-12/README.md)

### Disposición de los 157 pares

En la tabla, los números corresponden al archivo del activo y `trilingüe` significa ES/EN/PT. Los párrafos se numeran desde 1.

| Pares | Disposición |
|---|---|
| **73 prioritarios** | Sin intervención funcional sustentada. **64** contienen súplicas, fórmulas o respuestas escritas, o alusiones a devociones. **9** corresponden a 218, 219 y 237 trilingües y tienen la disposición específica de duración que se detalla abajo. |
| **1 prioritario** | **192 ES** tiene una rúbrica real de cierre. Queda reservada por cardinalidad compartida y orden. |
| **8 prioritarios** | **034/157 trilingües** quedan en el encargo pastoral correspondiente. **046 ES/PT** conservan su candidato editorial separado. |
| **20 con revisión contextual previa** | **002 EN/PT** es el candidato A. **002 ES** y los otros 17 conservan su disposición por fórmula escrita, mención, identidad o secuencia insuficientemente determinada. Incluye las reservas de **009 EN, 015 PT, 055 PT, 082 ES y 099 ES**. |
| **41 `lexical_scan_only` con seguimiento posterior** | **255 trilingüe** es el candidato B para D1. **010 ES** y **096 ES** quedan reservados por los motivos indicados abajo. Los otros **36**, incluido **009 ES**, conservan la disposición funcional del cuerpo vigente. |
| **2 contextuales** | **016 EN/PT** ya tienen acceso al Rosario guiado. Se contabilizan como acceso contextual. |
| **12 históricos** | **212 ES/PT, 215 trilingüe, 232 trilingüe, 238 ES y 265 trilingüe** conservan su disposición histórica. **238 EN/PT** son las dos reservas especiales del inventario, fuera de estas 157 filas. |

**Casos que fijan el límite del cribado**

- **Texto ya escrito.** 014 PT D1 p8–9 trae el *Lembrai‑Vos* y su conclusión. 148 EN D1 p7 contiene «Pray for us, Saint Clare. That we may be made worthy of the promises of Christ» y p8 desarrolla la colecta. 038 EN D1 p10 trae el estribillo «Ave, ave, ave Maria…» escrito. En 237, D10 p3 manda rezar el *Memorare*, *Acordaos* o *Lembrai‑vos* en acción de gracias y p4 trae la fórmula completa en cada idioma. Estos bloques ya se pueden leer y escuchar. [014](app/src/main/assets/novenas/014.json) · [148](app/src/main/assets/novenas/148.json) · [038](app/src/main/assets/novenas/038.json) · [237](app/src/main/assets/novenas/237.json)
- **Mención o exhortación.** 199 trilingüe D1 p13 invoca a la Reina del Rosario dentro de la oración. 187 EN D5 p5 dice «Our Father’s loving forgiveness» en la intención del día. 264 ES D2 p1 manda considerar la Natividad de la Virgen y p2 ofrece la oración propia. Ninguno fija una secuencia de fórmulas comunes. [199](app/src/main/assets/novenas/199.json) · [187](app/src/main/assets/novenas/187.json) · [264](app/src/main/assets/novenas/264.json)
- **Duración, navegación y restauración.** El índice y los cuerpos coinciden en **218 D1–30, 219 D1–54 y 237 D1–10**, con texto en las tres lenguas. En 219 el cuerpo repite la consagración y declara los 54 días. El lector obtiene las jornadas del activo, conserva la identidad ID/día del marcador y entrega al DAO el conjunto completo de jornadas requeridas. El almacenamiento de completados admite D32 y D54 y la prueba transaccional existente cubre importación, desmarcado y reinicio. El cotejo estático respalda estas rutas y deja pendiente la comprobación de un recorrido Compose con los activos reales. [Catálogo](app/src/main/java/com/example/data/repository/NovenaCatalog.kt#L108) · [Lector y progreso](app/src/main/java/com/example/ui/screens/PrayersAndNovenasScreen.kt#L354) · [Prueba transaccional](app/src/test/java/com/example/AtomicPersonalProgressTest.kt#L41)
- **192 ES, D1–D9.** «Terminar con tres Padrenuestros, Avemarías y Glorias a la Santísima Trinidad». Está en p8 de D1, D4, D7 y D9, y en p7 de D2, D3, D5, D6 y D8. Es una obligación de la edición. La frase deja abierto el alcance de «tres» y si se reza por familias o por ternas. EN/PT tienen otra recensión y un ciclo único ya acreditado. El requisito para desarrollar ES es un testigo de la misma familia que desambigüe ambos puntos. [Activo 192](app/src/main/assets/novenas/192.json) · [Guarda EN/PT](app/src/main/java/com/example/ui/screens/NovenaReviewedCountedRubrics.kt#L53) · [Decisión del lote 63](docs/tasks/novena-source-evidence/lot63-2026-12-12/README.md)
- **010 ES, D1–D9.** P8 tiene la única oración variable y termina en «Rezar un Padre Nuestro, un Ave María y un Gloria». P9 dice «Oración Final» y p10 manda «Rece cuatro Ave Marías […] y luego rece la oración de cada día». Las cantidades están escritas. Para mover las cuatro Avemarías en la narración hace falta resolver cómo se relaciona esa remisión final con la oración ya presentada en p8. **096 ES** mantiene su propia duda en p12, «Se reza un Padrenuestro, Avemaría, Dios te Salve y Gloria», sobre si las dos denominaciones marianas representan dos recitaciones. [Activo 010](app/src/main/assets/novenas/010.json) · [Activo 096](app/src/main/assets/novenas/096.json)

## CHANGES

### A. 002 EN/PT — apertura de la Coronilla en la narración

ID `novena-a-la-divina-misericordia`. La rúbrica está en **p15**, salvo **D7 p16**, en ambas lenguas. EN dice «one Our Father / one Hail Mary and / The Apostles Creed». PT dice «um Pai‑Nosso, / uma Ave‑Maria e / o Credo». El párrafo siguiente comienza el Credo escrito. El lector actual pasa ese cuerpo a `novenaNarrationText`, que devuelve el texto literal para este ID. En ES, D1 p7–8 ya trae las dos fórmulas completas. Las cinco decenas y las oraciones opcionales corresponden a sus instrucciones y al recorrido de Coronilla existente. El diff abarca exclusivamente la abertura narrada EN/PT. [Activo 002](app/src/main/assets/novenas/002.json) · [Narración](app/src/main/java/com/example/ui/screens/NovenaNarration.kt#L10) · [Fórmulas comunes](app/src/main/java/com/example/ui/screens/RosaryScreen.kt#L284)

```diff
diff --git a/app/src/main/java/com/example/ui/screens/NovenaNarration.kt b/app/src/main/java/com/example/ui/screens/NovenaNarration.kt
--- a/app/src/main/java/com/example/ui/screens/NovenaNarration.kt
+++ b/app/src/main/java/com/example/ui/screens/NovenaNarration.kt
@@ -10,7 +10,8 @@
 internal fun novenaNarrationText(id: String, language: AppLanguage, text: String): String {
     // The local edition only supplies two Rosary rubrics, not the mysteries
     // or their spoken formulas. The manual decade counters never expand audio.
     if (id == KNOTS_NOVENA_ID) return text
     val paragraphs = text.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)
+    if (id == mercyNovenaId) return mercyNovenaOpening(language, paragraphs, text)
     val blocks = novenaCountBlocks(id, language, paragraphs)
     if (id == divineChildRitualId) {
@@ -357,4 +358,46 @@
     }
     return paragraphs.mapIndexed { i, paragraph -> edits[i] ?: paragraph }
         .filter(String::isNotEmpty).joinToString("\n\n")
 }
+
+private const val mercyNovenaId = "novena-a-la-divina-misericordia"
+private val mercyOpeningEn = setOf(
+    "de8d2791c1059304c929760a7e4b8c69c780d6e5f6601a752e0ace1e8162e200",
+    "890ce90fa4ed4299118f72363ff77e08b54656a9ae9ea4287a266c8ff62129e4",
+    "e855e77f1ab1b30463279831dec8298ef6ced98bf63d0f7f43cffc4f37d57d49",
+    "dd0dd0560412e9f456e83a8dd5d50daabcef9836e06363c342dd616ee8d63db4",
+    "b43b044999bc05d3cb61fa9633d3a58efee9faabb03adef48ec1dbf1966c65fd",
+    "f1d86cf57cad88edb8763926b36e8bb3818800323629f2fb69abaded74a87854",
+    "d25046df2aedc9074ef3d5d2f7de8ed8e8e50b6b467abc2901c187b6bf7ae581",
+    "a64b80faac859aa0e8792b1292e5690fc6998d5ee1746b8fc1928b85c585ee85",
+    "caa3e211d5a89a0261a6fc758e103b1021952eee96f987f809d784bc40ff43c4",
+)
+private val mercyOpeningPt = setOf(
+    "9e4d01abeb7b27d6a71f4617466210992f31d260967c743fffedd7b9ae5920f7",
+    "454dd43e8776a4fced305c3bb13f6a2f8f20328bc315f0bc44742b7db42ed2dc",
+    "91d631ee39130b909554de9dc0cd3538f9db0e944c781df6176fe436ee965875",
+    "eb21742a384f21dede95ba27f207730df297ca01551878d7f7cbf1e6182f82d5",
+    "8b794f83729a882c3b611ec61f254055715f8710bafcba74dfd5e6eb14e1bf59",
+    "35e1b7bb8372c256ec060f5297410abb43f327a7522c693554f3d617ec24ca89",
+    "149bc093aaf8b924550adfb9c418476b2d7313b4c8f25a6fd2bd122364e54ca5",
+    "cb0423da85b58cb5626ee6821fe2736a41ca97c16de0ee056887d31406f71e7d",
+    "cfc07839c5620ed1dbeccf7ac10aad46e51f49b5aebb911bdfbc88d6e22e8c8d",
+)
+
+private fun mercyNovenaOpening(language: AppLanguage, paragraphs: List<String>, text: String): String {
+    val (opening, fingerprints) = when (language) {
+        AppLanguage.EN -> "Then on the first beads above the crucifix pray\n one Our Father\n one Hail Mary and \n The Apostles Creed" to mercyOpeningEn
+        AppLanguage.PT -> "Depois, nas primeiras contas acima do crucifixo, reze\n um Pai-Nosso,\n uma Ave-Maria e\n o Credo" to mercyOpeningPt
+        AppLanguage.ES -> return text
+    }
+    val at = paragraphs.indexOf(opening)
+    if (at !in 14..15 || paragraphs.lastIndexOf(opening) != at ||
+        paragraphs.joinToString("\n\n") != text || reviewedBodyFingerprint(paragraphs) !in fingerprints) return text
+    val developed = listOf(
+        opening.substringBefore('\n'),
+        commonPrayerText(CommonPrayer.OUR_FATHER, language),
+        commonPrayerText(CommonPrayer.HAIL_MARY, language),
+        opening.substringAfterLast('\n').trim()
+    )
+    return (paragraphs.take(at) + developed + paragraphs.drop(at + 1)).joinToString("\n\n")
+}
```

### B. 255 ES/EN/PT — dos registros voluntarios en D1 p8

ID `novena-al-cristo-negro-de-esquipulas`. D1 p8 dice «tres Padre nuestro y tres Ave Marías» / «three Our Fathers and three Hail Marys» / «três Pai‑Nossos e três Ave‑Marias». D2–D9 p8 incluyen «tres Padre nuestros &c.» / «three Our Fathers, etc.» / «três Pai‑Nossos, etc.». Esas **24 jornadas tienen una abreviatura real**. Para ofrecer el mismo registro en ellas hace falta acreditar la remisión completa de la edición. El candidato aplica solo a D1, guarda ambas cuentas por separado y devuelve el audio literal. [Activo 255](app/src/main/assets/novenas/255.json) · [Contadores](app/src/main/java/com/example/ui/screens/NovenaPrayerCounters.kt#L26) · [Anclaje en el lector](app/src/main/java/com/example/ui/screens/PrayersAndNovenasScreen.kt#L2671)

```diff
diff --git a/app/src/main/java/com/example/ui/screens/NovenaPrayerCounters.kt b/app/src/main/java/com/example/ui/screens/NovenaPrayerCounters.kt
--- a/app/src/main/java/com/example/ui/screens/NovenaPrayerCounters.kt
+++ b/app/src/main/java/com/example/ui/screens/NovenaPrayerCounters.kt
@@ -295,6 +295,18 @@
             if (groups.map { paragraphs.getOrNull(it.paragraph + 1) } == angels) abbreviated(groups) else emptyList()
         }
+        "novena-al-cristo-negro-de-esquipulas" -> {
+            val (rubric, fingerprint) = when (language) {
+                AppLanguage.ES -> "Saludemos el Cuerpo de nuestro Redentor con tres Padre nuestro y tres Ave Mar\u00edas." to
+                    "8be3e9b729984ab8bc268bd82139775ea04ee5a63587528318efbc10cbaf54ab"
+                AppLanguage.EN -> "Let us greet our Redeemer\u2019s body with three Our Fathers and three Hail Marys." to
+                    "b6f769a26106f38151856ba35b2678487a4175f422484794dc081de37a90337d"
+                AppLanguage.PT -> "Saudemos o corpo de nosso Redentor com tr\u00eas Pai-Nossos e tr\u00eas Ave-Marias." to
+                    "9cc39386763b1abfa33802c9dbd3a8cf24c1c250abc03aad51d532f7a9299f80"
+            }
+            if (paragraphs.getOrNull(7) != rubric || reviewedBodyFingerprint(paragraphs) != fingerprint) emptyList()
+            else listOf(NovenaCountBlock(7, List(3) { pn }), NovenaCountBlock(7, List(3) { am }))
+        }
         "novena-a-santa-teresa-de-avila", "novena-a-san-rafael-arcangel" ->
             reviewedCountedRubric(id, language, paragraphs, pn, am, gl)
         "novena-al-espiritu-santo-pentecostes" -> if (language == AppLanguage.EN) {
@@ -819,9 +831,8 @@
 @Composable
 internal fun NovenaCountControl(block: NovenaCountBlock, count: Int, language: AppLanguage, ordinal: Int = 1,
-    showStepOrdinal: Boolean = true, onChange: (Int) -> Unit) {
-    val design = LocalAppDesign.current
-    val styles = LocalAppTextStyles.current
-    val total = block.steps.size
-    val tag = "novena_counter_${block.paragraph}"
+    showStepOrdinal: Boolean = true, tag: String = "novena_counter_${block.paragraph}", onChange: (Int) -> Unit) {
+    val design = LocalAppDesign.current
+    val styles = LocalAppTextStyles.current
+    val total = block.steps.size
     val completed = count.coerceIn(0, total)
     fun tr(es: String, en: String, pt: String) = LocalizedText(es, en, pt).get(language)
diff --git a/app/src/main/java/com/example/ui/screens/PrayersAndNovenasScreen.kt b/app/src/main/java/com/example/ui/screens/PrayersAndNovenasScreen.kt
--- a/app/src/main/java/com/example/ui/screens/PrayersAndNovenasScreen.kt
+++ b/app/src/main/java/com/example/ui/screens/PrayersAndNovenasScreen.kt
@@ -2668,7 +2668,10 @@
     val writtenRefrainRanges = remember(novena.id, currentLanguage, prayerText) {
         reviewedWrittenRefrainRanges(novena.id, currentLanguage, paragraphs)
     }
-    val blockIndices = remember(countBlocks) { countBlocks.withIndex().filter { it.value.writtenParagraphs.isEmpty() }.associate { it.value.paragraph to it.index } }
+    val blockIndices = remember(countBlocks) {
+        countBlocks.withIndex().filter { it.value.writtenParagraphs.isEmpty() }
+            .groupBy({ it.value.paragraph }, { it.index })
+    }
     val writtenIndices = remember(countBlocks) {
         countBlocks.flatMapIndexed { index, block -> block.writtenParagraphs.mapIndexed { step, paragraph -> paragraph to (index to step) } }.toMap()
     }
@@ -2681,11 +2684,13 @@
     var repetitionCounts by rememberSaveable(counterIdentity, stateSaver = counterSaver) {
         mutableStateOf(IntArray(countBlocks.size))
     }
     val paragraphCounter: @Composable (Int) -> Unit = { i ->
-        blockIndices[i]?.let { index ->
-            NovenaCountControl(countBlocks[index], repetitionCounts.getOrElse(index) { 0 }, currentLanguage,
-                ordinal = index + 1, showStepOrdinal = !segmentedRosary) { count ->
+        val indices = blockIndices[i].orEmpty()
+        indices.forEachIndexed { slot, index ->
+            val tag = if (indices.size == 1) "novena_counter_$i" else "novena_counter_${i}_${slot + 1}"
+            NovenaCountControl(countBlocks[index], repetitionCounts.getOrElse(index) { 0 }, currentLanguage,
+                ordinal = index + 1, showStepOrdinal = !segmentedRosary, tag = tag) { count ->
                 repetitionCounts = repetitionCounts.copyOf(countBlocks.size).apply { this[index] = count }
             }
         }
         writtenIndices[i]?.let { (index, step) ->
diff --git a/app/src/main/java/com/example/ui/screens/NovenaNarration.kt b/app/src/main/java/com/example/ui/screens/NovenaNarration.kt
--- a/app/src/main/java/com/example/ui/screens/NovenaNarration.kt
+++ b/app/src/main/java/com/example/ui/screens/NovenaNarration.kt
@@ -346,8 +346,9 @@
             edits[i] = if (retainRubric) paragraphs[i] + "\n\n" + words else words
         }
+        "novena-al-cristo-negro-de-esquipulas" -> return text
         else -> {
             // The counter has already verified the entire approved local body.
             // Do not infer an expansion for any unreviewed ID/language.
             if (!hasReviewedClosingCycle(id, language)) return text
             val i = blocks.singleOrNull()?.paragraph ?: return text
             edits[i - 2] = pn
```

## VALIDATION

**Ejecutada en solo lectura.** Concilié cada fila con el ID, idioma y orden del índice y del cuerpo. Los 432 campos de oración vacíos del residual corresponden a **232**, que conserva sus 144 jornadas históricas en los tres idiomas. Verifiqué los 264 SHA‑256 del fixture y las 792 filas de la matriz. El SHA‑256 del CSV residual es `3fe342e1740f5759bd24e499c69c1ce3900518232b1b0528275c5b36854904ae`. Para reproducir las huellas del diff, usar UTF‑8 sobre `days[n].prayer[idioma]`, con párrafos separados por `\n\n`. Para los cuerpos seleccionados, esa reconstrucción coincide byte por byte con el campo original. `git apply --check` aceptó los dos diffs, por separado y juntos.

También ejecuté una comprobación independiente en memoria sobre los activos. **A** aceptó 18 cuerpos, conservó los nueve controles ES y rechazó 506 mutaciones o inserciones, 36 cruces de idioma y 18 de ID. **B** aceptó los tres cuerpos de D1 y rechazó los 24 de D2–D9, 42 mutaciones, seis cruces de idioma y tres de ID. Estas comprobaciones ejercitaron las guardas y el resultado esperado en un modelo en memoria. La compilación de Kotlin y el comportamiento de Compose siguen pendientes.

**Pruebas dirigidas para integrar con cada diff**

| Candidato | Prueba independiente y expectativa |
|---|---|
| **A · cuerpo y audio** | En `NovenaLot63ContextTest.mercyLocutionsRemainPrayerAndContextIsSeparate`, sustituir la igualdad global de audio de la línea 32 solo para EN/PT. En los nueve días por lengua, verificar la secuencia `[indicación, Padre Nuestro completo, Ave María completa, rótulo del Credo]` en índice cero `14` o `15` para D7, con las dos oraciones exactamente una vez. Comparar prefijo y sufijo con el cuerpo bruto, incluida la totalidad del Credo. Mutar cada párrafo por turno, cruzar ID e idioma e insertar una fórmula ya escrita. Cada variante debe devolver su entrada literal. ES conserva su aserción de igualdad completa. |
| **A · ruta del lector** | En `NovenaLot63ContextUiTest.mercyPriorContextAndNarrationPreserveHistory`, reemplazar las dos comparaciones PT con el cuerpo bruto por comparaciones del resultado narrado. D8 PT debe requerir confirmar el contexto, y D6 PT debe iniciar directamente. Comprobar el contenido del callback contra la expectativa de la prueba anterior y conservar el conjunto de completados `{1,3,7}`. |
| **B · regla y literalidad** | En `NovenaLot68Test.newPastoralNotesPrecedeReadingButRemainSeparateFromBodies`, sustituir la expectativa de cero bloques de 255 en D1 por dos `NovenaCountBlock(7, ...)` con tres etiquetas localizadas de cada fórmula. D2–D9 conservan cero bloques. Mantener las comparaciones byte a byte de audio y de texto compartido, y probar las mutaciones y cruces de identidad anteriores. En `NovenaLot69Test.writtenHeadingsAreGuardedAndNeverNewPrayers`, acotar la misma excepción a **255 D1** y conservar las aserciones independientes de encabezados y audio. |
| **B · accesibilidad y restauración** | Con el activo 255 en `NovenaLot68UiTest`, desplazar hasta `novena_counter_7_2_add`, registrar una Avemaría antes del primer Padrenuestro y comprobar `0/3` y `1/3` por separado. Registrar un Padrenuestro, restaurar la composición, comprobar `1/3` en ambos y deshacer uno solo. Cambiar a D2 y verificar la ausencia de ambos controles. Usar 320 dp/180 % y un recorrido horizontal, con toque real simulado, límites visibles sobre el dock y comprobación de ambos nombres y estados semánticos. El callback de completar jornada debe seguir en cero. |
| **Regresión compartida** | `NovenaReaderDockRegressionTest`, `NovenaPrayerCounterUiTest` y `NovenaRosaryGuideJourneyTest` cubren los controles y tags anteriores, las decenas independientes de 024 y el regreso contextual de 016. Para el recorrido largo pendiente, abrir 237 D10 y 219 D31/D32/D54 desde la ficha real, guardar y restaurar un marcador, completar y desmarcar D54, y verificar el primer día pendiente contra Room. |

[Pruebas de contexto 63](app/src/test/java/com/example/NovenaLot63ContextTest.kt#L16) · [Ruta de audio 63](app/src/test/java/com/example/NovenaLot63ContextUiTest.kt#L34) · [Literalidad 68](app/src/test/java/com/example/NovenaLot68Test.kt#L106) · [Regresión 69](app/src/test/java/com/example/NovenaLot69Test.kt#L13)

## BLOCKERS

- **Rúbricas y recensiones.** Quedan identificados los requisitos concretos de **192 ES, 010 ES, 096 ES y 255 D2–D9**, además de las reservas previas de secuencia e identidad. El cierre del cribado admite reabrir esos casos cuando aparezca evidencia que resuelva su impedimento concreto.
- **Frentes separados.** Los expedientes de restauración, fuentes, lengua y pastoral de las fases 1–4 corresponden a sus encargos. Esto incluye 034/157, las 18 omisiones, los 14 enlaces y las decisiones reservadas de 212, 215, 238 EN/PT, 265 y 046 ES/PT. En el índice verificado, **143 está activo y 232 suspendido**. [Proyecto original](docs/tasks/NOVENA-EXCELLENCE-PROJECT.md) · [Reparto de cierre R2](docs/tasks/NOVENA-COORDINATOR-REQUEST-R2-CLOSURE.md)
- **Aceptación.** El prime dispone de dos diffs aplicables y de las expectativas de prueba para integrarlos selectivamente. La fase 5 queda pendiente de compilación y verificación dirigida de los candidatos. La fase 6 requiere la revisión independiente, la validación física y el expediente de integración y publicación. Esta entrega se hizo en solo lectura, con los siete archivos ajenos observados y sin operaciones de escritura, Gradle o dispositivo.