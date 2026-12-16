package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.CommonPrayer
import com.example.ui.screens.commonPrayerText
import com.example.ui.screens.novenaCompleteEdition
import com.example.ui.screens.novenaCountBlocks
import com.example.ui.screens.novenaNarrationText
import org.junit.Assert.*
import org.junit.Test
import java.security.MessageDigest

// Exact former-family expectations; current bodies are covered separately.
class NovenaPhase3Lot18Test {
    private val catalog = historicalR2Catalog(javaClass.classLoader!!)
    private fun paragraphs(text: String) =
        text.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)

    @Test fun writtenCommonPrayersDoNotDuplicateNarrationOrChangeRepeatedForm() {
        val cases = listOf(
            Triple("novena-a-maria-reina-de-los-apostoles", (7..9).toList(), AppLanguage.EN),
            Triple("novena-a-santa-cristina-la-admirable", (6..8).toList(), AppLanguage.ES)
        )
        for ((id, indices, sourceLanguage) in cases) {
            val n = catalog.preload(id)
            assertEquals((1..9).toList(), n.days.map { it.dayNumber })
            for (lang in AppLanguage.entries) {
                assertEquals(1, n.days.map { it.prayer.get(lang) }.distinct().size)
                val cycle = listOf(CommonPrayer.OUR_FATHER, CommonPrayer.HAIL_MARY, CommonPrayer.GLORY_BE)
                    .map { commonPrayerText(it, lang) }
                for (d in n.days) {
                    assertEquals(d.prayer, d.meditation)
                    val raw = d.prayer.get(lang)
                    val p = paragraphs(raw)
                    assertEquals(indices, novenaCountBlocks(id, lang, p).single().writtenParagraphs)
                    assertEquals(cycle, indices.map { p[it] })
                    assertTrue(cycle.all { f -> p.count { it == f } == 1 })
                    assertEquals(raw, novenaNarrationText(id, lang, raw))
                    assertEquals(sourceLanguage, novenaCompleteEdition(n, lang, d.dayNumber)?.language)
                    val extra = p.toMutableList().apply { add(indices.last() + 1, cycle.last()) }
                    assertTrue(novenaCountBlocks(id, lang, extra).isEmpty())
                    val moved = p.toMutableList().apply { swapAdjacentPrayerOrder(indices.first()) }
                    assertTrue(novenaCountBlocks(id, lang, moved).isEmpty())
                    if (id.endsWith("cristina-la-admirable")) assertTrue(d.editorialNoteBeforePrayer)
                }
                assertNull(novenaCompleteEdition(n, lang, 10))
            }
        }
    }

    private fun MutableList<String>.swapAdjacentPrayerOrder(start: Int) {
        val first = this[start]
        this[start] = this[start + 1]
        this[start + 1] = first
    }

    @Test fun carmeliteVariantRemainsAbridgedAndRightsBlockedLitanyIsUnmodified() {
        val carmel = catalog.preload("novena-a-la-virgen-del-carmen")
        assertEquals(9, carmel.days.map { it.prayer.es }.distinct().size)
        assertEquals(9, carmel.days.map { it.prayer.en }.distinct().size)
        assertEquals(1, carmel.days.map { it.prayer.pt }.distinct().size)
        for (day in carmel.days) {
            assertTrue(day.editorialNote.pt.contains("Forma portuguesa incompleta"))
            assertTrue(day.prayer.pt.contains("Reza-se três Pai-Nossos, Ave-Marias e Glórias ao Pai."))
            assertEquals(day.prayer, day.meditation)
            assertNull(novenaCompleteEdition(carmel, AppLanguage.PT, day.dayNumber))
        }
        val bytes = javaClass.classLoader!!.getResourceAsStream("202.json")!!.use { it.readBytes() }
        val hash = MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
        assertEquals("9b83380872947ae041ae506f90671f50e9e27f42d13d47d9f20d961eea87d6f9", hash)
        val more = catalog.preload("novena-a-santo-tomas-moro")
        assertEquals((1..9).toList(), more.days.map { it.dayNumber })
        assertNull(novenaCompleteEdition(more, AppLanguage.EN, 1))
    }
}
