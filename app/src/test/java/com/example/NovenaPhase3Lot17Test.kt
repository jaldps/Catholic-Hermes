package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.CommonPrayer
import com.example.ui.screens.commonPrayerText
import com.example.ui.screens.novenaCountBlocks
import com.example.ui.screens.novenaNarrationText
import org.junit.Assert.*
import org.junit.Test

class NovenaPhase3Lot17Test {
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
    private fun paragraphs(text: String) = text.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)

    @Test fun restoredWrittenCyclesRemainInPlaceWithoutAudioDuplication() {
        val cases = listOf(
            Triple("novena-a-la-virgen-de-la-caridad-de-cobre", listOf(AppLanguage.EN, AppLanguage.PT), (12..14).toList()),
            Triple("novena-a-la-virgen-del-rosario", listOf(AppLanguage.ES), (10..18).toList()),
            Triple("novena-a-nuestra-senora-de-walsingham", AppLanguage.entries.toList(), (3..5).toList())
        )
        for ((id, languages, positions) in cases) {
            val n = catalog.preload(id)
            assertEquals((1..9).toList(), n.days.map { it.dayNumber })
            for (day in n.days) {
                assertEquals(day.prayer, day.meditation)
                for (lang in AppLanguage.entries) {
                    val raw = day.prayer.get(lang)
                    val p = paragraphs(raw)
                    val blocks = novenaCountBlocks(id, lang, p)
                    if (lang !in languages) {
                        assertTrue(blocks.isEmpty())
                    } else {
                        val formulas = listOf(CommonPrayer.OUR_FATHER, CommonPrayer.HAIL_MARY, CommonPrayer.GLORY_BE)
                            .map { commonPrayerText(it, lang) }
                        val repeat = positions.size / 3
                        assertEquals(positions, blocks.single().writtenParagraphs)
                        assertEquals(formulas.flatMap { f -> List(repeat) { f } }, positions.map { p[it] })
                        assertTrue(formulas.all { f -> p.count { it == f } == repeat })
                        val extra = p.toMutableList().apply { add(positions.last() + 1, formulas.last()) }
                        assertTrue(novenaCountBlocks(id, lang, extra).isEmpty())
                    }
                    assertEquals(raw, novenaNarrationText(id, lang, raw))
                }
            }
        }
    }

    @Test fun rosaryGuideIsNotMisrepresentedAsCompleteRecitation() {
        val n = catalog.preload("novena-a-la-virgen-del-rosario")
        for (day in n.days) {
            assertTrue(day.prayer.es.contains("Se sugiere también rezar el Santo Rosario o al menos una decena"))
            assertTrue(day.prayer.en.contains("Repeat for decades 2 through 5."))
            assertTrue(day.prayer.pt.contains("Repita para as dezenas da segunda à quinta."))
            assertTrue(day.editorialNoteBeforePrayer)
        }
    }

    @Test fun walsinghamRetainsFortyTwoLitanyUnitsAndRestoredHistoricalEnding() {
        val n = catalog.preload("novena-a-nuestra-senora-de-walsingham")
        for (day in n.days) for (lang in AppLanguage.entries) {
            val p = paragraphs(day.prayer.get(lang))
            assertEquals(58, p.size)
            assertEquals(42, p.subList(8, 50).size)
            assertEquals(6, p.subList(8, 14).count { it.startsWith("Kyrie") || it.startsWith("Christe") })
            assertTrue(p[52].startsWith("("))
            assertTrue(p[53].startsWith(when (lang) {
                AppLanguage.ES -> "Por ti nos fue dado Cristo"
                AppLanguage.EN -> "By thee it was that Jesus"
                AppLanguage.PT -> "Por vós nos foi dado Cristo"
            }))
            assertTrue(day.editorialNoteBeforePrayer)
        }
    }
}
