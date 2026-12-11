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

class NovenaClosingCycleLot37Test {
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
    private val starts = linkedMapOf(
        "novena-a-la-preciosa-sangre" to 13,
        "novena-a-la-santa-cruz" to 7,
        "novena-a-la-virgen-de-los-desamparados" to 22,
        "novena-a-los-martires-ingleses" to 11,
        "novena-a-los-santos-cosme-y-damian" to 11,
        "novena-a-los-santos-felipe-y-santiago" to 12,
        "novena-a-los-santos-inocentes" to 12,
        "novena-a-maria-auxiliadora" to 17,
        "novena-a-nuestra-senora-de-champion" to 9,
        "novena-a-nuestra-senora-de-czestochowa" to 23,
        "novena-a-san-esteban" to 7,
        "novena-a-san-vicente-ferrer" to 10
    )
    private fun paragraphs(raw: String) = raw.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)
    private fun sha(s: String) = MessageDigest.getInstance("SHA-256").digest(s.toByteArray(Charsets.UTF_8))
        .joinToString("") { "%02x".format(it.toInt() and 255) }

    @Test fun all315ReviewedDailyLanguageFormsReciteTheCycleOnceInPlace() {
        var count = 0
        for ((id, start) in starts) {
            val novena = catalog.preload(id)
            assertEquals((1..9).toList(), novena.days.map { it.dayNumber })
            for (d in novena.days) for (lang in AppLanguage.entries) {
                val raw = d.prayer.get(lang)
                val p = paragraphs(raw)
                val key = "$id ${lang.code} day ${d.dayNumber}"
                if (id == "novena-a-la-virgen-de-los-desamparados" && lang == AppLanguage.ES) {
                    assertTrue(key, novenaCountBlocks(id, lang, p).isEmpty())
                    assertEquals(key, raw, novenaNarrationText(id, lang, raw))
                    continue
                }
                val blocks = novenaCountBlocks(id, lang, p)
                assertEquals(key, 1, blocks.size)
                val block = blocks.single()
                assertEquals(key, start + 2, block.paragraph)
                assertEquals(key, 3, block.steps.size)
                assertTrue(key, block.writtenParagraphs.isEmpty())
                val formulas = listOf(CommonPrayer.OUR_FATHER, CommonPrayer.HAIL_MARY, CommonPrayer.GLORY_BE)
                    .map { commonPrayerText(it, lang) }
                val audio = paragraphs(novenaNarrationText(id, lang, raw))
                assertEquals(key, p.take(start) + formulas + p.drop(start + 3), audio)
                formulas.forEach { f -> assertEquals(key, 1, audio.count { it == f }) }
                for (bad in listOf(
                    p.toMutableList().apply { add(start, formulas.first()) },
                    p.toMutableList().apply { set(start + 1, p[start + 1] + "?") },
                    p.toMutableList().apply { set(lastIndex, p.last() + "?") },
                    p.toMutableList().apply { set(2, p[start]) },
                    p.toMutableList().apply { set(2, formulas.first()) }
                )) {
                    val changed = bad.joinToString("\n\n")
                    assertTrue(key, novenaCountBlocks(id, lang, bad).isEmpty())
                    assertEquals(key, changed, novenaNarrationText(id, lang, changed))
                }
                count++
            }
        }
        assertEquals(315, count)
    }

    @Test fun restoredStephenAndVincentHaveExactReviewedBodiesAndSeparatePastoralContext() {
        val hashes = mapOf(
            "novena-a-san-esteban" to listOf("ea2175d2671555543cb696ae47e8275d36eb47d9b124dc89804722d24eab3551", "8cd3658c88ac4fbb2f7dd71a90321e18f5e75498d42c405590019f3a6130bbc1", "7daba179d0e963497d585efccacc736c00af76a3df3bd0a95878f0936a56cc70"),
            "novena-a-san-vicente-ferrer" to listOf("0d9728bc404b70c087f8a3f650e377627a30787e6402c51ab95ebaf0f635276b", "978b35a4f7a347c659b6e2c90ccea33f5459251f236f85e91558edfc9492d1e4", "f6e06d0560936bc0e5485522c0f62811511d3f88b1fb8a012bf5941ec569bddc")
        )
        for ((id, digests) in hashes) {
            val n = catalog.preload(id)
            for ((i, lang) in AppLanguage.entries.withIndex()) {
                val year = if (id == "novena-a-san-esteban") "2025" else "2026"
                assertTrue(n.provenance!!.origin.get(lang).contains(year))
                for (d in n.days) {
                    val raw = d.prayer.get(lang)
                    assertEquals(digests[i], sha(raw))
                    assertEquals(raw, d.meditation.get(lang))
                    assertTrue(d.requiresEditorialContext(lang))
                    if (d.dayNumber == 1) assertTrue(d.editorialSourceFor(lang)?.endsWith(".pdf") == true)
                    else assertNull(d.editorialSourceFor(lang))
                    assertFalse(novenaNarrationText(id, lang, raw).contains(d.editorialNote.get(lang)))
                }
            }
        }
    }
}
