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

class NovenaHolyCloakRestorationTest {
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
    private fun sha(s: String) = MessageDigest.getInstance("SHA-256")
        .digest(s.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it.toInt() and 255) }
    private fun paragraphs(s: String) = s.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)

    @Test fun allThirtyDaysPreserveTheirPreviousBodiesAndTwentyFourGlorias() {
        val n = catalog.preload("novena-del-santo-manto-de-san-jose")
        assertEquals((1..30).toList(), n.days.map { it.dayNumber })
        val prior = mapOf(
            AppLanguage.ES to "c49bd3c4ccba1706469c8803c3b79e42cbd91986f7c198dd2564d669528fcd11",
            AppLanguage.EN to "8a1749227bbf6cbc730eeae8ac43379f0c6c148fb0bacd45b4197e36408ef236",
            AppLanguage.PT to "2cd330c549f02dd7443f5f4b50a14e59163f583e1d5e5afbad0262aea4fa1315"
        )
        val sorrows = mapOf(
            AppLanguage.ES to "Por tus siete dolores, intercede por nosotros. Por tus siete gozos, consuélanos.",
            AppLanguage.EN to "For your seven sorrows, intercede for us. For your seven joys, console us.",
            AppLanguage.PT to "Pelas vossas sete dores, intercedei por nós. Pelas vossas sete alegrias, consolai-nos."
        )
        for (d in n.days) for (lang in AppLanguage.entries) {
            val key = "${lang.code} D${d.dayNumber}"
            val raw = d.prayer.get(lang)
            assertEquals(key, raw, d.meditation.get(lang))
            val stored = raw.split("\n\n")
            assertEquals(key, 145, stored.size)
            assertTrue(key, stored[34].startsWith("IV. "))
            assertEquals(key, sorrows.getValue(lang), stored[37])
            assertEquals(key, prior.getValue(lang), sha(stored.filterIndexed { i, _ -> i != 34 && i != 37 }.joinToString("\n\n")))
            val p = paragraphs(raw)
            val blocks = novenaCountBlocks(n.id, lang, p)
            assertEquals(key, List(8) { 3 }, blocks.map { it.steps.size })
            assertEquals(key, blocks.map { it.paragraph }.distinct().sorted(), blocks.map { it.paragraph })
            val glory = commonPrayerText(CommonPrayer.GLORY_BE, lang)
            val audio = paragraphs(novenaNarrationText(n.id, lang, raw))
            val expected = p.flatMapIndexed { i, paragraph ->
                when (i) {
                    blocks.first().paragraph -> listOf(paragraph) + List(3) { glory }
                    in blocks.drop(1).map { it.paragraph } -> List(3) { glory }
                    else -> listOf(paragraph)
                }
            }
            assertEquals(key, expected, audio)
            assertEquals(key, 24, audio.count { it == glory } - p.count { it == glory })
            assertEquals(key, 1, audio.count { it == sorrows.getValue(lang) })
            assertTrue(key, d.requiresEditorialContext(lang))
            val note = d.editorialNote.get(lang)
            assertTrue(key, note.contains("2683") && note.contains("2735–2741"))
            assertFalse(key, audio.contains(note))
            if (d.dayNumber == 1) {
                assertTrue(key, d.editorialSourceFor(lang)?.contains("divinemercyforamerica.org") == true)
                assertFalse(key, audio.contains(d.editorialNote.get(lang)))
            }
            val altered = p.toMutableList().apply { removeAt(blocks.last().paragraph) }
            assertTrue(key, novenaCountBlocks(n.id, lang, altered).isEmpty())
        }
    }
}
