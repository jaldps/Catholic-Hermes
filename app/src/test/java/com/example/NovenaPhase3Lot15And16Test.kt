package com.example

import com.example.data.models.AppLanguage
import com.example.data.models.Novena
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.CommonPrayer
import com.example.ui.screens.commonPrayerText
import com.example.ui.screens.novenaCountBlocks
import com.example.ui.screens.novenaNarrationText
import org.junit.Assert.*
import org.junit.Test
import java.security.MessageDigest

class NovenaPhase3Lot15And16Test {
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
    private fun paragraphs(text: String) = text.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)
    private fun digest(texts: List<String>): String = MessageDigest.getInstance("SHA-256")
        .digest(texts.joinToString("\u0000").toByteArray(Charsets.UTF_8))
        .joinToString("") { "%02x".format(it.toInt() and 255) }
    private fun unchanged(n: Novena, language: AppLanguage, expected: String) {
        assertEquals("${n.id} $language", expected, digest(n.days.map { it.prayer.get(language) }))
    }
    private fun read(id: String): Novena = catalog.preload(id).also { n ->
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        n.days.forEach { assertEquals(it.prayer, it.meditation) }
    }

    @Test fun francisHasThreeWrittenGloriasInTheirHistoricalPlaces() {
        val n = read("novena-a-san-francisco-de-asis")
        val esCycle = listOf(CommonPrayer.OUR_FATHER, CommonPrayer.HAIL_MARY, CommonPrayer.GLORY_BE)
            .joinToString("\n\n") { commonPrayerText(it, AppLanguage.ES) }
        val ptCycle = listOf(CommonPrayer.OUR_FATHER, CommonPrayer.HAIL_MARY, CommonPrayer.GLORY_BE)
            .flatMap { formula -> List(3) { commonPrayerText(formula, AppLanguage.PT) } }.joinToString("\n\n")
        // Lot 22 develops only the rubrics and corrects two witnessed PT words.
        // Reverse those specific changes to check the previously protected bodies.
        assertEquals("3a89b5c32a64dde30e92be61f55125342cb558e2d610f55575b50ae43a1f8878",
            digest(n.days.map { it.prayer.es.replace(esCycle, "Padrenuestro, Avemaría y Gloria") }))
        assertEquals("f6905a18b763c04335cfc5224b878cbf23ce49715d547b889303eb860fc9be00",
            digest(n.days.map { it.prayer.pt.replace(ptCycle, "Rezar 3 Pai-Nossos, 3 Ave-Marias, 3 Glórias ao Pai.")
                .replace("Absorvei, Senhor", "Absolvei, Senhor").replace("desafeiçoai-me", "desfeiçoai-me") }))
        val gl = commonPrayerText(CommonPrayer.GLORY_BE, AppLanguage.EN)
        for (day in n.days) {
            val p = paragraphs(day.prayer.en)
            val b = novenaCountBlocks(n.id, AppLanguage.EN, p).single()
            assertEquals(3, b.steps.size)
            assertEquals(List(3) { gl }, b.writtenParagraphs.map { p[it] })
            assertEquals(3, p.count { it == gl })
            assertTrue(day.prayer.en.contains("solid and unfailing"))
            assertTrue(day.editorialNoteBeforePrayer)
            assertEquals(day.prayer.en, novenaNarrationText(n.id, AppLanguage.EN, day.prayer.en))
            val extra = p.toMutableList().apply { add(b.writtenParagraphs.last() + 1, gl) }
            assertTrue(novenaCountBlocks(n.id, AppLanguage.EN, extra).isEmpty())
        }
    }

    @Test fun purgatoryRestoresNineConsiderationsAndKeepsSevenInvocationsSixResponses() {
        val n = read("novena-por-las-almas-del-purgatorio")
        // Documentary record of the removed, unsubstantiated paratext, not a recitation.
        val claim = "(El Señor le dijo a Santa Gertrudis, vidente del Sagrado Corazón de Jesús, que cada vez que rezara esta oración, pudiese librar 1000 almas del purgatorio)."
        val heading = "Oración para las almas del purgatorio"
        assertEquals("265efcba3b7b1287c7a1f623fda25b553b16926a750f0c9ab585071ba31bc1c1", digest(n.days.map {
            assertFalse(it.prayer.es.contains(claim))
            assertTrue(it.editorialNote.es.contains("mil almas"))
            it.prayer.es.replace("$heading\n\n", "$heading\n\n$claim\n\n")
        }))
        for (lang in listOf(AppLanguage.EN, AppLanguage.PT)) {
            val considerations = mutableSetOf<String>()
            val own = mutableSetOf<String>()
            val formulas = listOf(CommonPrayer.OUR_FATHER, CommonPrayer.HAIL_MARY).map { commonPrayerText(it, lang) }
            for (day in n.days) {
                val raw = day.prayer.get(lang)
                val p = paragraphs(raw)
                assertEquals(if (lang == AppLanguage.EN) "Consideration for the day" else "Consideração do dia", p[3])
                considerations.add(p[4])
                own.add(p[6])
                assertEquals(formulas, p.subList(7, 9))
                assertEquals(7, p.count { it.startsWith("V. ") })
                assertEquals(6, p.count { it.startsWith("R. ") })
                val v = p.indexOfLast { it.startsWith("V. ") }
                assertFalse(p[v + 1].startsWith("R. "))
                assertEquals(1, p.count { it == if (lang == AppLanguage.EN) "(mention request here…)" else "(mencione o pedido aqui…)" })
                assertTrue(day.editorialNoteBeforePrayer)
                val block = novenaCountBlocks(n.id, lang, p).single()
                assertEquals(listOf(7, 8), block.writtenParagraphs)
                assertEquals(raw, novenaNarrationText(n.id, lang, raw))
            }
            assertEquals(9, considerations.size)
            assertEquals(9, own.size)
        }
    }

    @Test fun benedictAndThereseRestoreOnlyTheAttestedCommonPrayers() {
        val benedict = read("novena-a-san-benito-de-nursia")
        unchanged(benedict, AppLanguage.EN, "03eb8c96bd399414816f36a3e2cebfa6508b8a40d395c8df17a5112cfcdd62f5")
        for (day in benedict.days) {
            assertTrue(day.editorialNote.pt.contains("São Bento de Núrsia"))
            assertEquals(listOf(3,3), novenaCountBlocks(benedict.id, AppLanguage.PT, paragraphs(day.prayer.pt)).map { it.steps.size })
        }
        val therese = read("novena-a-santa-teresita-del-nino-jesus")
        unchanged(therese, AppLanguage.EN, "bac0408f6b67366f1a71774a2da721876c1fd9c7df311755ac962e8c536c3b18")
        unchanged(therese, AppLanguage.PT, "429d7176a6e49de52d9e61f032ed2d0653597ce8851ba1afcc9d43dc9e40536e")
        val ave = commonPrayerText(CommonPrayer.HAIL_MARY, AppLanguage.ES)
        val cycle = listOf(CommonPrayer.OUR_FATHER, CommonPrayer.HAIL_MARY, CommonPrayer.GLORY_BE).map { commonPrayerText(it, AppLanguage.ES) }
        for (n in listOf(benedict, therese)) {
            assertEquals(1, n.days.map { it.prayer.es }.distinct().size)
            for (day in n.days) {
                val p = paragraphs(day.prayer.es)
                val blocks = novenaCountBlocks(n.id, AppLanguage.ES, p)
                assertEquals(if (n == benedict) listOf(3, 3) else listOf(3), blocks.map { it.steps.size })
                assertEquals(List(3) { ave }, blocks.first().writtenParagraphs.map { p[it] })
                if (n == benedict) {
                    assertEquals(cycle, blocks.last().writtenParagraphs.map { p[it] })
                    assertEquals(4, p.count { it == ave })
                    assertFalse(day.prayer.es.contains("todas la gracias"))
                } else {
                    assertEquals(3, p.count { it == ave })
                    assertTrue(day.prayer.es.contains("cual tú"))
                    assertTrue(day.editorialNoteBeforePrayer)
                    assertTrue(day.editorialNote.pt.contains("não garante"))
                    val pt = paragraphs(day.prayer.pt)
                    val b = novenaCountBlocks(n.id, AppLanguage.PT, pt).single()
                    assertEquals(3, b.steps.size)
                    val expected = listOf(CommonPrayer.OUR_FATHER, CommonPrayer.HAIL_MARY, CommonPrayer.GLORY_BE)
                        .joinToString("\n\n") { commonPrayerText(it, AppLanguage.PT) }
                    assertEquals(pt.toMutableList().apply { this[b.paragraph] = expected }.joinToString("\n\n"),
                        novenaNarrationText(n.id, AppLanguage.PT, day.prayer.pt))
                }
                assertEquals(day.prayer.es, novenaNarrationText(n.id, AppLanguage.ES, day.prayer.es))
                assertTrue(day.editorialNote.es.contains("nueve propios"))
            }
        }
    }

    @Test fun gabrielNotesAndFatimaRubricDoNotInventTheMissingModernTexts() {
        val gabriel = read("novena-a-san-gabriel-arcangel")
        unchanged(gabriel, AppLanguage.ES, "247c78415c7d93a81b6f1aad179d0fc0c6b964d1a7ad3f003219fc2b2b47adc2")
        unchanged(gabriel, AppLanguage.EN, "5b7546058ba133b504333d311ae3c94260a6ed2a337677313e26df3f779857e7")
        unchanged(gabriel, AppLanguage.PT, "fe29b42ee046de272b033a71c9d736ad98969bd001281bdd72fbf9be5690da73")
        assertTrue(gabriel.days.all { it.editorialNote.es.contains("segundo párrafo") })
        for (day in gabriel.days) {
            assertTrue(day.editorialNote.es.contains("no el conjunto"))
            assertTrue(day.editorialNote.en.contains("has not been restored"))
            assertTrue(day.editorialNote.pt.contains("não foi restituída"))
            assertEquals("https://catholicnovenaapp.com/es/novenas/novena-a-san-gabriel-arcangel/", day.editorialSourceFor(AppLanguage.ES))
            assertEquals("https://catholicnovenaapp.com/novenas/st-gabriel-archangel-novena/", day.editorialSourceFor(AppLanguage.EN))
            assertEquals("https://catholicnovenaapp.com/pt/novenas/novena-a-sao-gabriel-arcanjo/", day.editorialSourceFor(AppLanguage.PT))
        }
        val fatima = read("novena-al-inmaculado-corazon-de-maria")
        val enCycle = listOf(CommonPrayer.OUR_FATHER, CommonPrayer.HAIL_MARY, CommonPrayer.GLORY_BE)
            .joinToString("\n\n") { commonPrayerText(it, AppLanguage.EN) }
        assertEquals("14aab5f12f2e5111499d2c629dd55369a025860e9f744229339d860fad8d0439",
            digest(fatima.days.map { it.prayer.en.replace(enCycle, "Our Father\n\nHail Mary\n\nGlory Be") }))
        val ptAve = commonPrayerText(CommonPrayer.HAIL_MARY, AppLanguage.PT)
        assertEquals("4583db520a36c98d9705803124e77d7c32ecbf776a48a5102436f8681bc81993",
            digest(fatima.days.map {
                val p = it.prayer.pt.split("\n\n")
                assertEquals(17, p.size)
                assertEquals(List(3) { ptAve }, p.subList(7, 10))
                assertEquals(ptAve, p[11])
                (p.take(2) + (p[2] + " (pede-se a graça).") + p.subList(4, 7) +
                    "Três Ave-Marias." + p[3] + (p[10] + " Ave-Maria.") + p.drop(12)).joinToString("\n\n")
            }))
        val ave = commonPrayerText(CommonPrayer.HAIL_MARY, AppLanguage.ES)
        for (day in fatima.days) {
            val p = paragraphs(day.prayer.es)
            assertEquals("(menciona tu petición aquí…)", p[6])
            assertEquals("Para alcanzarlas, rezar cinco Avemarías al Inmaculado Corazón de María.", p[7])
            assertFalse(day.prayer.es.contains("Después de la meditación propia del día"))
            assertEquals(5, p.count { it == "Oh dulce Corazón de María, sed la salvación mía." })
            val b = novenaCountBlocks(fatima.id, AppLanguage.ES, p).single()
            assertEquals(5, b.steps.size)
            assertEquals(p.toMutableList().apply { this[7] += "\n\n" + List(5) { ave }.joinToString("\n\n") }.joinToString("\n\n"),
                novenaNarrationText(fatima.id, AppLanguage.ES, day.prayer.es))
            assertTrue(day.editorialNoteBeforePrayer)
            assertTrue(day.editorialNote.es.contains("faltan las nueve meditaciones"))
        }
    }
}
