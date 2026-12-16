package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.CommonPrayer
import com.example.ui.screens.commonPrayerText
import com.example.ui.screens.novenaCountBlocks
import com.example.ui.screens.novenaNarrationText
import org.junit.Assert.*
import org.junit.Test

// Exact former-family expectations; current bodies are covered separately.
class NovenaPhase3Lot20And21Test {
    private val catalog = historicalR2Catalog(javaClass.classLoader!!)
    private fun paragraphs(text: String) = text.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)

    @Test fun writtenCyclesAreRecognizedOnlyForReviewedFamilies() {
        val cases = listOf(
            Triple("novena-a-san-alberto-magno", listOf(AppLanguage.ES, AppLanguage.PT), 10),
            Triple("novena-a-san-antonio-maria-claret", listOf(AppLanguage.ES, AppLanguage.PT), 9),
            Triple("novena-a-santa-elena", listOf(AppLanguage.EN), 11),
            Triple("novena-a-san-juan-bosco", listOf(AppLanguage.EN, AppLanguage.PT), 6),
            Triple("novena-a-san-sebastian", listOf(AppLanguage.ES, AppLanguage.EN), 7)
        )
        for ((id, languages, first) in cases) {
            val n = catalog.preload(id)
            assertEquals((1..9).toList(), n.days.map { it.dayNumber })
            for (d in n.days) for (lang in AppLanguage.entries) {
                val raw = d.prayer.get(lang)
                val p = paragraphs(raw)
                assertEquals(d.prayer, d.meditation)
                if (lang !in languages) {
                    // Lot 42 reviewed the literal common-prayer labels in these
                    // complementary languages, not the written-out formulas.
                    val supplemental = id in setOf("novena-a-san-alberto-magno", "novena-a-san-antonio-maria-claret", "novena-a-santa-elena")
                    if (supplemental) {
                        val block = novenaCountBlocks(id, lang, p).single()
                        assertTrue(block.writtenParagraphs.isEmpty())
                        assertEquals(3, block.steps.size)
                        assertNotEquals(raw, novenaNarrationText(id, lang, raw))
                    } else if (id != "novena-a-san-sebastian") {
                        assertTrue(novenaCountBlocks(id, lang, p).isEmpty())
                    }
                    continue
                }
                val historical = id == "novena-a-san-sebastian"
                val cycle = (if (historical) listOf(CommonPrayer.OUR_FATHER, CommonPrayer.HAIL_MARY)
                    else listOf(CommonPrayer.OUR_FATHER, CommonPrayer.HAIL_MARY, CommonPrayer.GLORY_BE))
                    .map { commonPrayerText(it, lang) }
                val repetitions = if (historical) 5 else 1
                val written = List(repetitions) { cycle }.flatten()
                assertEquals("$id $lang day ${d.dayNumber}", (first until first+written.size).toList(), novenaCountBlocks(id, lang, p).single().writtenParagraphs)
                assertEquals(written, p.subList(first, first+written.size))
                assertTrue(cycle.all { f -> p.count { it == f } == repetitions })
                assertEquals(raw, novenaNarrationText(id, lang, raw))
                assertTrue(novenaCountBlocks(id, lang, p + cycle.last()).isEmpty())
                val reordered = p.toMutableList().apply {
                    this[first] = cycle[1]
                    this[first+1] = cycle[0]
                }
                assertTrue(novenaCountBlocks(id, lang, reordered).isEmpty())
            }
        }
    }

    @Test fun lourdesAndImmaculateConceptionKeepTheirDifferentLegitimateForms() {
        val lourdes = catalog.preload("novena-a-nuestra-senora-de-lourdes")
        assertEquals(9, lourdes.days.map { it.prayer.en }.distinct().size)
        for (d in lourdes.days) {
            val p = paragraphs(d.prayer.en)
            assertEquals(13, p.size)
            assertEquals("(mention request here…)", p[5])
            assertTrue(p[6].startsWith("Through gratitude for favors"))
            assertFalse(d.prayer.en.contains("in in our needs"))
            assertTrue(d.editorialNoteBeforePrayer)
            assertTrue(novenaCountBlocks(lourdes.id, AppLanguage.EN, p).isEmpty())
        }
        val immaculate = catalog.preload("novena-a-la-inmaculada-concepcion")
        assertEquals(1, immaculate.days.map { it.prayer.es }.distinct().size)
        assertEquals(1, immaculate.days.map { it.prayer.en }.distinct().size)
        assertEquals(9, immaculate.days.map { it.prayer.pt }.distinct().size)
        for (d in immaculate.days) {
            assertTrue(d.editorialNoteBeforePrayer)
            assertEquals(9, paragraphs(d.prayer.en).size)
            assertEquals(9, paragraphs(d.prayer.es).size)
        }
    }
}
