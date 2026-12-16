package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.CommonPrayer
import com.example.ui.screens.commonPrayerText
import com.example.ui.screens.novenaCountBlocks
import com.example.ui.screens.novenaNarrationText
import com.example.ui.screens.novenaSharedPrayerText
import org.junit.Assert.*
import org.junit.Test
import java.security.MessageDigest

class NovenaPhase3Lot14Test {
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
    private fun paragraphs(text: String) = text.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)
    private fun digest(texts: List<String>): String = MessageDigest.getInstance("SHA-256")
        .digest(texts.joinToString("\u0000").toByteArray(Charsets.UTF_8))
        .joinToString("") { "%02x".format(it.toInt() and 255) }

    @Test fun immaculateConceptionPortugueseRestoresNineProperPrayersWithoutReplacingOtherEditions() {
        val n = catalog.preload("novena-a-la-inmaculada-concepcion")
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        assertEquals("b1f066bdf4ce6820afad38785ecb9de66b076210ba36ca267ec4d7149eb11649", digest(n.days.map { it.prayer.es }))
        assertEquals("95bc35b86d496a0f55501ff2db43867c78a3b93414fc61f4a342fa4fe49e3a4a", digest(n.days.map { it.prayer.en }))
        val proper = n.days.map { day ->
            val p = paragraphs(day.prayer.pt)
            assertEquals(20, p.size)
            assertTrue(p.first().startsWith("Pelo sinal da santa Cruz"))
            assertEquals("Ato de contrição", p[1])
            assertEquals("(mencione o pedido aqui…)", p[7])
            assertEquals("Oração particular do dia", p[8])
            assertEquals("Oração final para todos os dias", p[10])
            assertEquals("Rezar três Ave-Marias.", p[14])
            assertTrue(p[17].endsWith("Pelo mesmo Jesus Cristo, Senhor nosso. Amém."))
            assertEquals(day.prayer, day.meditation)
            assertTrue(day.editorialNoteBeforePrayer)
            assertTrue(day.editorialNote.pt.contains("único Redentor"))
            assertTrue(day.editorialNote.es.isNotEmpty() && day.editorialNote.en.isNotEmpty())
            val block = novenaCountBlocks(n.id, AppLanguage.PT, p).single()
            assertEquals(14, block.paragraph)
            assertEquals(3, block.steps.size)
            val ave = commonPrayerText(CommonPrayer.HAIL_MARY, AppLanguage.PT)
            val expected = p.toMutableList().apply { this[14] = List(3) { ave }.joinToString("\n\n") }.joinToString("\n\n")
            assertEquals(expected, novenaNarrationText(n.id, AppLanguage.PT, day.prayer.pt))
            p[9]
        }
        assertEquals(9, proper.distinct().size)
        assertTrue(proper[6].contains("razão pela qual é chamada Virgem das virgens"))
        assertTrue(proper[8].contains("e cheguemos ao céu"))
        assertTrue(n.days.first().editorialSourceUrl.orEmpty().endsWith("/page/n380/mode/1up"))
    }

    @Test fun nativityKeepsHistoricalBodyWithExplicitContextOnTwoDays() {
        val n = catalog.preload("novena-a-la-natividad-de-la-virgen-maria")
        assertEquals("b7a505863a2e27be557bb2828125b71a728fe9dd183d37660765275999f5cda1", digest(n.days.map { it.prayer.es }))
        assertEquals("30874b3023dee0e789c8b4aea8a83211de5bdb276ce94953ffd423cd774c7720", digest(n.days.map { it.prayer.en }))
        assertEquals("d5529d03151f0dd64324256387fcbe76c874bcdd3532f64fc5f169b93963dc78", digest(n.days.map { it.prayer.pt }))
        assertEquals(listOf(4, 9), n.days.filter { it.editorialNoteBeforePrayer }.map { it.dayNumber })
        for (day in n.days) {
            assertEquals(day.prayer, day.meditation)
            if (day.editorialNoteBeforePrayer) for (lang in AppLanguage.entries) {
                val note = day.editorialNote.get(lang)
                val prayer = day.prayer.get(lang)
                assertTrue(note.contains("Mater Populi fidelis"))
                assertTrue(day.editorialSourceUrl.orEmpty().startsWith("https://www.vatican.va/"))
                // Lot 58 verifies the single local Hail Mary rubric, not a
                // change to the historical prayer or its separate pastoral note.
                val body = paragraphs(prayer)
                assertEquals(16, body.size)
                assertEquals(when (lang) {
                    AppLanguage.ES -> "Dios te salve, María. (1 vez)"
                    AppLanguage.EN -> "Hail Mary x1"
                    AppLanguage.PT -> "Ave-Maria."
                }, body[9])
                val hail = commonPrayerText(CommonPrayer.HAIL_MARY, lang)
                val expected = body.toMutableList().apply { this[9] = hail }
                val audio = novenaNarrationText(n.id, lang, prayer)
                assertEquals(expected.joinToString("\n\n"), audio)
                assertEquals(1, paragraphs(audio).count { it == hail })
                assertFalse(audio.contains(note))
                val shared = novenaSharedPrayerText(prayer, "Context", note, day.editorialSourceUrl, true)
                assertTrue(shared.startsWith("Context\n\n$note"))
                assertTrue(shared.endsWith(prayer))
            }
        }
    }
}
