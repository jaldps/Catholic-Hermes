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
class NovenaPhase3Lot19Test {
    private val catalog = historicalR2Catalog(javaClass.classLoader!!)
    private fun paragraphs(text: String) = text.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)

    @Test fun historicallyAttestedClauseAndOldIndulgenceRubricAreDistinguished() {
        val n = catalog.preload("novena-a-santa-isabel-de-hungria")
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        for (d in n.days) {
            assertTrue(d.editorialNoteBeforePrayer)
            assertEquals(d.prayer, d.meditation)
            assertTrue(d.prayer.en.contains("do thou, dear St. Elizabeth, bless us still"))
            assertTrue(d.prayer.es.contains("bendícenos también, querida Santa Isabel"))
            assertTrue(d.prayer.pt.contains("abençoai-nos também, querida Santa Isabel"))
            assertFalse(d.prayer.en.contains("do thou bless them"))
            for (l in AppLanguage.entries) {
                assertFalse(d.prayer.get(l).contains("300"))
                assertTrue(d.editorialNote.get(l).contains("300"))
                assertTrue(d.editorialNote.get(l).contains("1880"))
                assertTrue(novenaCountBlocks(n.id, l, paragraphs(d.prayer.get(l))).isEmpty())
            }
        }
    }

    @Test fun pazziKeepsItsExistingSingleCycleVariantWithPriorContext() {
        val n = catalog.preload("novena-a-santa-maria-magdalena-de-pazzi")
        for (d in n.days) for (lang in AppLanguage.entries) {
            val p = paragraphs(d.prayer.get(lang))
            assertEquals(21, p.size)
            assertTrue(d.editorialNoteBeforePrayer)
            assertTrue(d.editorialNote.get(lang).isNotBlank())
            assertEquals(d.prayer, d.meditation)
            // Lot 40 accredited the exact existing single cycle, not a longer
            // modern recension. Keep the pastoral context and test its actual
            // ritual structure instead of the pre-lot-40 absence of a control.
            val block = novenaCountBlocks(n.id, lang, p).single()
            assertEquals(17, block.paragraph)
            assertEquals(3, block.steps.size)
            assertTrue(block.writtenParagraphs.isEmpty())
            val formulas = listOf(CommonPrayer.OUR_FATHER, CommonPrayer.HAIL_MARY, CommonPrayer.GLORY_BE)
                .map { commonPrayerText(it, lang) }
            assertEquals(p.take(15) + formulas + p.drop(18),
                paragraphs(novenaNarrationText(n.id, lang, d.prayer.get(lang))))
            val changed = p.toMutableList().apply { this[0] += "?" }
            assertTrue(novenaCountBlocks(n.id, lang, changed).isEmpty())
            val altered = changed.joinToString("\n\n")
            assertEquals(altered, novenaNarrationText(n.id, lang, altered))
        }
    }

    @Test fun writtenCyclesRetainOrderAndNarrationWithoutFillingModernOmissions() {
        val cases = mapOf(
            "novena-a-santa-liduvina" to listOf((8..10).toList()),
            "novena-a-santa-margarita-de-castello" to listOf((8..10).toList())
        )
        for ((id, indices) in cases) {
            val n = catalog.preload(id)
            assertEquals((1..9).toList(), n.days.map { it.dayNumber })
            for (lang in AppLanguage.entries) {
                val cycle = listOf(CommonPrayer.OUR_FATHER, CommonPrayer.HAIL_MARY, CommonPrayer.GLORY_BE).map { commonPrayerText(it, lang) }
                assertEquals(1, n.days.map { it.prayer.get(lang) }.distinct().size)
                for (d in n.days) {
                    val raw = d.prayer.get(lang)
                    val p = paragraphs(raw)
                    assertTrue(d.editorialNoteBeforePrayer)
                    assertEquals(d.prayer, d.meditation)
                    assertEquals(indices, novenaCountBlocks(id, lang, p).map { it.writtenParagraphs })
                    assertTrue(cycle.all { f -> p.count { it == f } == indices.size })
                    assertEquals(cycle, indices.first().map { p[it] })
                    assertEquals(raw, novenaNarrationText(id, lang, raw))
                    val extra = p.toMutableList().apply { add(indices.first().last() + 1, cycle.last()) }
                    assertTrue(novenaCountBlocks(id, lang, extra).isEmpty())
                    val moved = p.toMutableList().apply {
                        val i = indices.first().first()
                        val f = this[i]
                        this[i] = this[i + 1]
                        this[i + 1] = f
                    }
                    assertTrue(novenaCountBlocks(id, lang, moved).isEmpty())
                }
            }
        }
    }
}
