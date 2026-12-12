package com.example

import com.example.data.models.AppLanguage
import com.example.data.models.PromiseKind
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.CommonPrayer
import com.example.ui.screens.commonPrayerText
import com.example.ui.screens.novenaCountBlocks
import com.example.ui.screens.novenaNarrationText
import java.security.MessageDigest
import org.junit.Assert.*
import org.junit.Test

class NovenaPhase3Lot27Test {
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
    private val id = "novena-a-santa-brigida-de-suecia"
    private val positions = listOf(3, 11, 14, 18, 22, 26, 30, 34, 37, 41, 44, 47, 50, 54, 57)
    private fun parts(raw: String) = raw.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)

    @Test fun bridgetRestoresExactPriorBodiesAndRequiresDoctrinalContextEveryDay() {
        val n = catalog.preload(id)
        assertFalse("editorial_suspended" in n.tags)
        assertEquals(PromiseKind.NONE, n.provenance!!.promise.kind)
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        val expected = listOf(
            "d0c4e6fd561e24523a506ec52f92fd3f22ba8104a7e991392a63435672def693",
            "f7864d2286f31cf8f587476717d42ca873b254a1953740b08cbcfb7f6542aff2",
            "8d9f2113daff2171e9acc7ce98765c096bba17e1880172506cfbcc323affbba3")
        AppLanguage.entries.forEachIndexed { i, lang ->
            val body = n.days.joinToString("\u0000") { it.prayer.get(lang) }
            val hash = MessageDigest.getInstance("SHA-256").digest(body.toByteArray(Charsets.UTF_8))
                .joinToString("") { "%02x".format(it.toInt() and 255) }
            assertEquals(lang.name, expected[i], hash)
            assertEquals(1, n.days.map { it.prayer.get(lang) }.distinct().size)
            for (d in n.days) {
                assertEquals(d.prayer, d.meditation)
                assertTrue(d.requiresEditorialContext(lang))
                val note = d.editorialNote.get(lang)
                assertTrue(note.contains("Nostra aetate 4"))
                assertTrue(note.contains("597–598"))
                assertFalse(novenaNarrationText(id, lang, d.prayer.get(lang)).contains(note))
                assertEquals(if (d.dayNumber == 1) "https://archive.org/details/fifteenosotherpr00caxtuoft" else null,
                    d.editorialSourceFor(lang))
            }
        }
        assertTrue(n.days.first().editorialNote.es.contains("práctica anual"))
        assertTrue(n.days.first().editorialNote.en.contains("exact edition and translators"))
        assertTrue(n.days.first().editorialNote.pt.contains("Monitum"))
    }

    @Test fun fifteenPairsExpandExactlyAtTheirRubricsWithoutChangingStoredPrayer() {
        val n = catalog.preload(id)
        for (d in n.days) for (lang in AppLanguage.entries) {
            val raw = d.prayer.get(lang)
            val p = parts(raw)
            val cycle = listOf(CommonPrayer.OUR_FATHER, CommonPrayer.HAIL_MARY).map { commonPrayerText(it, lang) }
            val blocks = novenaCountBlocks(id, lang, p)
            assertEquals("$lang day ${d.dayNumber}", positions, blocks.map { it.paragraph })
            assertTrue(blocks.all { it.steps.size == 2 && it.writtenParagraphs.isEmpty() })
            val spoken = novenaNarrationText(id, lang, raw)
            assertEquals(p.flatMapIndexed { index, text -> if (index in positions) cycle else listOf(text) }, parts(spoken))
            val moved = p.toMutableList().apply { this[2] = p[10]; this[10] = p[2] }
            assertTrue(novenaCountBlocks(id, lang, moved).isEmpty())
            for (formula in cycle) {
                val embedded = p.toMutableList().apply { this[4] += " $formula" }
                assertTrue(novenaCountBlocks(id, lang, embedded).isEmpty())
                assertEquals(embedded.joinToString("\n\n"), novenaNarrationText(id, lang, embedded.joinToString("\n\n")))
            }
        }
    }

    @Test fun frassatiEditorialNotesDescribeBibleTranslationAndErrata() {
        val n = catalog.preload("novena-a-san-pier-giorgio-frassati")
        assertTrue(n.days[0].editorialNote.en.contains("not quoted from an identified Bible edition"))
        assertTrue(n.days[0].editorialNote.es.contains("indicaciones editoriales"))
        assertTrue(n.days[0].editorialNote.pt.contains("alternância de tratamento"))
        assertTrue(n.days[1].editorialNote.pt.contains("cumulada"))
        assertTrue(n.days.all { it.prayer == it.meditation })
        assertEquals("Santo padroeiro dos estudantes, dos jovens católicos, dos montanhistas, dos grupos de jovens, da Ação Católica, dos terceiros dominicanos e da Jornada Mundial da Juventude", n.patron.pt)
        for (lang in AppLanguage.entries) {
            assertEquals(9, n.days.map { it.prayer.get(lang) }.distinct().size)
        }
    }
}
