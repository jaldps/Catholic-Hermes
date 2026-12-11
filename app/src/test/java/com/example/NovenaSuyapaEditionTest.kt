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

class NovenaSuyapaEditionTest {
    private val id = "novena-a-nuestra-senora-de-suyapa"
    private val n = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }.preload(id)
    private fun paragraphs(s: String) = s.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)
    private fun sha(s: String) = MessageDigest.getInstance("SHA-256").digest(s.toByteArray(Charsets.UTF_8))
        .joinToString("") { "%02x".format(it.toInt() and 255) }

    @Test fun adoptedEditionPreservesAllTwentySevenApprovedBodiesAndDayNumbers() {
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        val digests = listOf("ded4bc4f958ecc27d6e68a201c42c4ab2a64513f2a0a25298ef9079db7f595ec",
            "ea5eb9ec26fc5c6098214d9a152d6bcca1c7869a68aaa77cdcd1f5c4c73fa390",
            "d8e1738ec485e36e56e44693cfeb6a7b382e19e29bd6a90d7c78379246ad259b")
        val preparatory = listOf("d1b8b2e121ad661d3ca725438e68eaaf4e6708f89196c86ddaae34c5edae7451",
            "4270b96a10adbf7880d226778d851f16a41930124f1ff480b1f1d02ce5dfd484",
            "b9a7de20fad5884e1ef2b6f432a687b7398dfd5b5c7f39a1c130989ec5012978")
        for ((i, lang) in AppLanguage.entries.withIndex()) {
            assertEquals(digests[i], sha(n.days.joinToString("\u0000") { it.prayer.get(lang) }))
            assertEquals(9, n.days.map { it.prayer.get(lang) }.distinct().size)
            assertTrue(n.description.get(lang).contains("2025") && n.description.get(lang).contains("2026"))
            assertTrue(n.provenance!!.origin.get(lang).contains("2025") && n.provenance!!.origin.get(lang).contains("2026"))
            val first = paragraphs(n.days.first().prayer.get(lang))
            for (d in n.days) {
                val p = paragraphs(d.prayer.get(lang))
                assertEquals(preparatory[i], sha(p.subList(5, 10).joinToString("\n\n")))
                assertEquals(first.take(10), p.take(10))
                assertEquals(first.takeLast(11), p.takeLast(11))
                assertTrue(d.requiresEditorialContext(lang))
                assertTrue(d.meditation.get(lang).isEmpty())
                assertFalse(d.prayer.get(lang).contains(d.editorialNote.get(lang)))
            }
        }
    }

    @Test fun allDaysNarrateTheThreeCommonPrayersOnceAndRejectChangedRubrics() {
        for (lang in AppLanguage.entries) for (d in n.days) {
            val raw = d.prayer.get(lang)
            val p = paragraphs(raw)
            val block = novenaCountBlocks(id, lang, p).single()
            assertEquals(3, block.steps.size)
            assertTrue(block.writtenParagraphs.isEmpty())
            val formulas = listOf(CommonPrayer.OUR_FATHER, CommonPrayer.HAIL_MARY, CommonPrayer.GLORY_BE)
                .map { commonPrayerText(it, lang) }
            val audio = paragraphs(novenaNarrationText(id, lang, raw))
            assertEquals(p.take(block.paragraph) + formulas + p.drop(block.paragraph + 1), audio)
            formulas.forEach { assertEquals(1, audio.count { v -> v == it }) }
            val duplicated = p.toMutableList().apply { add(block.paragraph + 1, formulas.first()) }
            assertTrue(novenaCountBlocks(id, lang, duplicated).isEmpty())
            val alreadyWritten = duplicated.joinToString("\n\n")
            assertEquals(alreadyWritten, novenaNarrationText(id, lang, alreadyWritten))
            val wrong = p.toMutableList().apply { set(block.paragraph, p[block.paragraph] + "?") }
            assertTrue(novenaCountBlocks(id, lang, wrong).isEmpty())
        }
    }
}
