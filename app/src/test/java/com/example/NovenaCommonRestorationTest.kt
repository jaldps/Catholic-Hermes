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

class NovenaCommonRestorationTest {
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
    private val diego = "novena-a-san-juan-diego"
    private val martin = "novena-a-san-martin-de-tours"
    private fun paragraphs(raw: String) = raw.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)
    private fun sha(s: String) = MessageDigest.getInstance("SHA-256").digest(s.toByteArray(Charsets.UTF_8))
        .joinToString("") { "%02x".format(it.toInt() and 255) }

    @Test fun restoredFormsPreserveTheReviewedBodiesAndDays() {
        val digests = mapOf(
            diego to listOf("4caf5dc294be24e219f0b749caebd76dfb23daf3353b45d4016deb9b8d565494", "14a86820b2ca71791a2f1254b8f227cc4984804175ba402b819bc46e508000bc", "d2eb37ccd4fc502b10e663cbff892ec74fdbae8f9588112828e0eb01303abb4f"),
            martin to listOf("f2492c9494761254f9c08a99c61eab4e75ae84f3cb294f16217fe832b2abd2de", "9ffa6fb7ad20c41969a7a88389734827d7057b4b2d6ab2993ac0d3d8946f10c0", "bcd7c7b2306f6dd3ae2543d06511c4d202f9399755c8d381979fcdcd3f85744b")
        )
        for ((id, hashes) in digests) {
            val n = catalog.preload(id)
            assertEquals((1..9).toList(), n.days.map { it.dayNumber })
            for ((i, lang) in AppLanguage.entries.withIndex()) {
                assertTrue(n.provenance!!.origin.get(lang).contains("2024"))
                for (d in n.days) {
                    assertEquals(hashes[i], sha(d.prayer.get(lang)))
                    assertEquals(d.prayer.get(lang), d.meditation.get(lang))
                    assertTrue(d.requiresEditorialContext(lang))
                    if (d.dayNumber == 1) {
                        assertTrue(d.editorialSourceFor(lang)?.contains("saintmichaelusa.org") == true)
                    } else {
                        assertNull(d.editorialSourceFor(lang))
                    }
                    assertFalse(d.prayer.get(lang).contains(d.editorialNote.get(lang)))
                }
            }
        }
    }

    @Test fun bothFormsExpandExactlyOneCycleAndRejectChangedOrDuplicatedLabels() {
        for (id in listOf(diego, martin)) for (d in catalog.preload(id).days) for (lang in AppLanguage.entries) {
            val raw = d.prayer.get(lang)
            val p = paragraphs(raw)
            val start = if (id == diego) 10 else 11
            val block = novenaCountBlocks(id, lang, p).single()
            assertEquals(start + 2, block.paragraph)
            assertEquals(3, block.steps.size)
            val formulas = listOf(CommonPrayer.OUR_FATHER, CommonPrayer.HAIL_MARY, CommonPrayer.GLORY_BE).map { commonPrayerText(it, lang) }
            val audio = paragraphs(novenaNarrationText(id, lang, raw))
            assertEquals(p.take(start) + formulas + p.drop(start + 3), audio)
            val bad = p.toMutableList().apply { add(start, formulas.first()) }
            assertTrue(novenaCountBlocks(id, lang, bad).isEmpty())
            val changed = bad.joinToString("\n\n")
            assertEquals(changed, novenaNarrationText(id, lang, changed))
            val wrong = p.toMutableList().apply { set(start, p[start] + "?") }
            assertTrue(novenaCountBlocks(id, lang, wrong).isEmpty())
        }
    }
}
