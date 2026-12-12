package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.CommonPrayer
import com.example.ui.screens.commonPrayerText
import com.example.ui.screens.hasReviewedVariantCycle
import com.example.ui.screens.novenaCountBlocks
import com.example.ui.screens.novenaCounterIdentity
import com.example.ui.screens.novenaNarrationText
import com.example.ui.screens.restoreNovenaCounts
import org.junit.Assert.*
import org.junit.Test

class NovenaVariantCyclesTest {
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
    private fun paragraphs(text: String) = text.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)

    @Test fun everyReviewedVariantKeepsTheOriginalSequenceAndIsBoundToItsBody() {
        val cases = listOf(
            Triple("novena-a-san-isidro-labrador", AppLanguage.ES, 14),
            Triple("novena-a-san-joaquin-y-santa-ana", AppLanguage.EN, 13),
            Triple("novena-a-san-luis-rey-de-francia", AppLanguage.ES, 70),
            Triple("novena-a-san-pedro-y-san-pablo", AppLanguage.EN, 6),
            Triple("novena-a-santa-ana", AppLanguage.EN, 7),
            Triple("novena-a-santa-ana", AppLanguage.PT, 7),
            Triple("novena-a-santa-lucia", AppLanguage.PT, 8),
            Triple("novena-de-los-santos-reyes-magos", AppLanguage.EN, 22)
        )
        var checked = 0
        for ((id, lang, at) in cases) {
            val n = catalog.preload(id)
            assertTrue(hasReviewedVariantCycle(id, lang))
            assertEquals((1..9).toList(), n.days.map { it.dayNumber })
            val formulas = listOf(CommonPrayer.OUR_FATHER, CommonPrayer.HAIL_MARY, CommonPrayer.GLORY_BE)
                .map { commonPrayerText(it, lang) }
            val identities = mutableSetOf<String>()
            for (d in n.days) {
                val key = "$id ${lang.code} D${d.dayNumber}"
                val raw = d.prayer.get(lang)
                val p = paragraphs(raw)
                assertEquals(key, raw, d.meditation.get(lang))
                val blocks = novenaCountBlocks(id, lang, p)
                assertEquals(key, 1, blocks.size)
                assertEquals(key, at + 2, blocks.single().paragraph)
                assertEquals(key, 3, blocks.single().steps.size)
                assertTrue(key, blocks.single().writtenParagraphs.isEmpty())
                val audio = paragraphs(novenaNarrationText(id, lang, raw))
                assertEquals(key, p.take(at) + formulas + p.drop(at + 3), audio)
                formulas.forEach { assertEquals(key, 1, audio.count { f -> f == it }) }
                val identity = novenaCounterIdentity(id, lang, d.dayNumber, raw, blocks)
                assertTrue(key, identities.add(identity))
                assertArrayEquals(intArrayOf(2), restoreNovenaCounts(listOf(identity, "2"), identity, blocks))
                for (changed in listOf(
                    p.toMutableList().apply { set(at + 2, p[at + 2] + ".") },
                    p.toMutableList().apply { set(2, p[2] + "?") },
                    p.toMutableList().apply { add(at, formulas.first()) },
                    p.toMutableList().apply { set(2, p[at]) },
                    p.toMutableList().apply { set(2, formulas.last()) },
                    p.toMutableList().apply { add(at, removeAt(at + 1)) }
                )) {
                    val text = changed.joinToString("\n\n")
                    val rejected = novenaCountBlocks(id, lang, changed)
                    assertTrue(key, rejected.isEmpty())
                    assertEquals(key, text, novenaNarrationText(id, lang, text))
                    val changedIdentity = novenaCounterIdentity(id, lang, d.dayNumber, text, rejected)
                    assertNull(key, restoreNovenaCounts(listOf(identity, "2"), changedIdentity, rejected))
                }
                val otherDay = if (d.dayNumber == 9) 1 else d.dayNumber + 1
                val otherIdentity = novenaCounterIdentity(id, lang, otherDay, raw, blocks)
                assertNull(key, restoreNovenaCounts(listOf(identity, "2"), otherIdentity, blocks))
                assertTrue(key, novenaCountBlocks("unknown", lang, p).isEmpty())
                checked++
            }
            assertEquals(if (id == "novena-a-santa-ana") 9 else 1, n.days.map { it.prayer.get(lang) }.distinct().size)
        }
        assertEquals(72, checked)
    }
}
