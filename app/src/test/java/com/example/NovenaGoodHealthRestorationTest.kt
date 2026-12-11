package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.CommonPrayer
import com.example.ui.screens.commonPrayerText
import com.example.ui.screens.novenaCountBlocks
import com.example.ui.screens.novenaNarrationText
import java.security.MessageDigest
import org.junit.Assert.*
import org.junit.Test

class NovenaGoodHealthRestorationTest {
    private val id = "novena-a-nuestra-senora-de-la-buena-salud"
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
    private val restored = "Relying on the infinite mercies of your Divine Son, trusting in his promise that those who ask should receive, and filled with confidence in your powerful prayers, I most humbly entreat you to intercede for me."
    private fun paragraphs(text: String) = text.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)
    private fun sha(text: String) = MessageDigest.getInstance("SHA-256").digest(text.toByteArray(Charsets.UTF_8))
        .joinToString("") { "%02x".format(it.toInt() and 255) }

    @Test fun recoveredPetitionAndReviewedCycleInAllThreeLanguages() {
        val n = catalog.preload(id)
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        for (d in n.days) for (lang in AppLanguage.entries) {
            val raw = d.prayer.get(lang)
            val p = paragraphs(raw)
            assertEquals(raw, d.meditation.get(lang))
            assertEquals(23, p.size)
            assertEquals(when (lang) {
                AppLanguage.ES -> "f2b2e5703e585c7fa38db413021abc110eeea4e6988c993b8b17e41c490d558a"
                AppLanguage.EN -> "c5e7d506ade249e48151107852fd6d6a4e0c248cf0483904fd8162d216ec3833"
                AppLanguage.PT -> "9d61dbf8e4ba1cff1f9da881f4f7a31b4a7988623d1a50e367d9ad7060a36b35"
            }, sha(raw))
            if (lang == AppLanguage.EN) assertEquals(restored, p[7])
            assertTrue(d.requiresEditorialContext(lang))
            if (d.dayNumber == 1) assertTrue(d.editorialSourceFor(lang)?.contains("The_Daily_Companion") == true)
            else assertNull(d.editorialSourceFor(lang))
            val formulas = listOf(CommonPrayer.OUR_FATHER, CommonPrayer.HAIL_MARY, CommonPrayer.GLORY_BE).map { commonPrayerText(it, lang) }
            val block = novenaCountBlocks(id, lang, p).single()
            assertEquals(20, block.paragraph)
            assertEquals(3, block.steps.size)
            assertTrue(block.writtenParagraphs.isEmpty())
            val audio = paragraphs(novenaNarrationText(id, lang, raw))
            assertEquals(p.take(18) + formulas + p.drop(21), audio)
            formulas.forEach { f -> assertEquals(1, audio.count { it == f }) }
            assertFalse(audio.contains(d.editorialNote.get(lang)))
            for (changed in listOf(
                p.toMutableList().apply { set(17, p[17] + "?") },
                p.toMutableList().apply { add(18, formulas.first()) },
                p.toMutableList().apply { set(2, formulas[1]) },
                p.toMutableList().apply { set(19, p[19] + "?") }
            )) {
                val text = changed.joinToString("\n\n")
                assertTrue(novenaCountBlocks(id, lang, changed).isEmpty())
                assertEquals(text, novenaNarrationText(id, lang, text))
            }
        }
    }
}
