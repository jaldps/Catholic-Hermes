package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.CommonPrayer
import com.example.ui.screens.commonPrayerText
import com.example.ui.screens.novenaCountBlocks
import com.example.ui.screens.novenaCounterIdentity
import com.example.ui.screens.novenaNarrationText
import com.example.ui.screens.reviewedOptionalNovenaNarration
import com.example.ui.screens.restoreNovenaCounts
import org.junit.Assert.*
import org.junit.Test

class NovenaOptionalPrayerTest {
    private val id = "novena-del-cardenal-burke-a-nuestra-senora-de-guadalupe"
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }

    @Test fun requiredWrittenPrayersAreCountedAndNarratedOnce() {
        val days = catalog.preload(id).days
        assertEquals((1..275).toList(), days.map { it.dayNumber })
        val identities = mutableSetOf<String>()
        for (day in days) for (lang in AppLanguage.entries) {
            val body = day.prayer.get(lang)
            val paragraphs = body.split(Regex("\\n\\s*\\n")).map(String::trim)
            assertEquals(14, paragraphs.size)
            val formulas = CommonPrayer.entries.map { commonPrayerText(it, lang) }
            assertEquals(formulas, paragraphs.subList(7, 10))
            formulas.forEach { formula -> assertEquals(1, paragraphs.count { it == formula }) }
            assertEquals(body, novenaNarrationText(id, lang, body))
            val block = novenaCountBlocks(id, lang, paragraphs).single()
            assertEquals(6, block.paragraph)
            assertEquals(when(lang) {
                AppLanguage.ES -> listOf("Padre nuestro", "Avemaría", "Gloria")
                AppLanguage.EN -> listOf("Our Father", "Hail Mary", "Glory Be")
                AppLanguage.PT -> listOf("Pai-Nosso", "Ave-Maria", "Glória")
            }, block.steps)
            assertEquals(listOf(7, 8, 9), block.writtenParagraphs)
            val previousBody = paragraphs.take(7) + paragraphs.drop(10)
            assertTrue(novenaCountBlocks(id, lang, previousBody).isEmpty())
            assertEquals(previousBody.joinToString("\n\n"), novenaNarrationText(id, lang, previousBody.joinToString("\n\n")))
            assertNull(reviewedOptionalNovenaNarration(id, lang, body))
            assertTrue(novenaCountBlocks(id, lang, paragraphs.toMutableList().apply { set(6, paragraphs[6]+"?") }).isEmpty())
            assertTrue(novenaCountBlocks("unknown", lang, paragraphs).isEmpty())
            assertTrue(day.editorialNote.get(lang).contains("Jose"))
            val identity = novenaCounterIdentity(id, lang, day.dayNumber, body, listOf(block))
            assertTrue(identities.add(identity))
            assertArrayEquals(intArrayOf(0), restoreNovenaCounts(listOf(identity, "0"), identity, listOf(block)))
            assertArrayEquals(intArrayOf(3), restoreNovenaCounts(listOf(identity, "3"), identity, listOf(block)))
            assertNull(restoreNovenaCounts(listOf(identity, "3"), novenaCounterIdentity(id, lang, day.dayNumber + 1, body, listOf(block)), listOf(block)))
        }
        assertEquals(825, identities.size)
        for (lang in AppLanguage.entries) println("R2_OWNER,238,${lang.code},275,required_written_literal_audio")
    }
}
