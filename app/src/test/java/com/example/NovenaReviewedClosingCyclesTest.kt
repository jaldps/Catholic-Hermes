package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.CommonPrayer
import com.example.ui.screens.commonPrayerText
import com.example.ui.screens.hasReviewedClosingCycle
import com.example.ui.screens.novenaCountBlocks
import com.example.ui.screens.novenaCounterIdentity
import com.example.ui.screens.novenaNarrationText
import com.example.ui.screens.restoreNovenaCounts
import org.junit.Assert.*
import org.junit.Test

class NovenaReviewedClosingCyclesTest {
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
    private fun paragraphs(text: String) = text.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)
    private fun labels(id: String, lang: AppLanguage) = when ("$id|${lang.code}") {
        "novena-a-san-isidro-labrador|es" -> listOf("Padre Nuestro", "Dios te salve, María", "Gloria al Padre")
        "novena-a-san-luis-rey-de-francia|es" -> listOf("Padre nuestro.", "Ave María.", "Gloria al Padre.")
        "novena-a-san-joaquin-y-santa-ana|en", "novena-a-san-pedro-y-san-pablo|en",
        "novena-de-los-santos-reyes-magos|en" -> listOf("Our Father", "Hail Mary", "Glory be")
        "novena-a-santa-ana|en" -> listOf("Our Father", "Hail Mary", "Glory be to the Father")
        "novena-a-santa-ana|pt", "novena-a-santa-lucia|pt" -> listOf("Pai-Nosso", "Ave-Maria", "Glória ao Pai")
        else -> standardLabels(lang)
    }

    private fun standardLabels(lang: AppLanguage) = when (lang) {
        AppLanguage.ES -> listOf("Padre nuestro.", "Dios te salve, María.", "Gloria al Padre.")
        AppLanguage.EN -> listOf("Our Father", "Hail Mary", "Glory Be")
        AppLanguage.PT -> listOf("Pai-Nosso.", "Ave-Maria.", "Glória ao Pai.")
    }

    @Test fun allReviewedDaysReciteExactlyOneCycleWithoutChangingOtherParagraphs() {
        var pairs = 0
        var days = 0
        var ids = 0
        var excludedLanguages = 0
        for (entry in catalog.allNovenas) {
            val approved = AppLanguage.entries.filter { hasReviewedClosingCycle(entry.id, it) }
            if (approved.isEmpty()) continue
            ids++
            val n = catalog.preload(entry.id)
            assertEquals((1..9).toList(), n.days.map { it.dayNumber })
            for (lang in AppLanguage.entries) {
                if (lang !in approved) {
                    // Lot 47 independently validates the Spanish packed rubric
                    // of this same ID. Do not classify it as an unreviewed language.
                    if (n.id == "novena-de-la-gracia-a-san-francisco-javier" && lang == AppLanguage.ES) {
                        for (d in n.days) {
                            val raw = d.prayer.get(lang)
                            val p = paragraphs(raw)
                            val at = p.indices.single { p[it] == "Un Padrenuestro, Avemaría y Gloria." }
                            val blocks = novenaCountBlocks(n.id, lang, p)
                            assertEquals(at, blocks.single().paragraph)
                            assertEquals(3, blocks.single().steps.size)
                            val cycle = listOf(CommonPrayer.OUR_FATHER, CommonPrayer.HAIL_MARY, CommonPrayer.GLORY_BE)
                                .map { commonPrayerText(it, lang) }
                            assertEquals(p.take(at) + cycle + p.drop(at + 1), paragraphs(novenaNarrationText(n.id, lang, raw)))
                        }
                        continue
                    }
                    val independentlyReviewed = mapOf(
                        "novena-a-san-gabriel-de-la-dolorosa" to listOf(8,18,26,29),
                        "novena-a-san-pedro-y-san-pablo" to listOf(5,15,23,26),
                        "novena-a-san-valentin" to listOf(6,16,24,27),
                        "novena-a-santa-ana" to listOf(-9,-8,-7)
                    )[n.id]
                    if (independentlyReviewed != null && lang == AppLanguage.ES) {
                        for (d in n.days) {
                            val raw = d.prayer.es
                            val p = paragraphs(raw)
                            val block = novenaCountBlocks(n.id, lang, p).single()
                            val indices = independentlyReviewed.map { if (it < 0) p.size + it else it }
                            assertEquals(indices.first(), block.paragraph)
                            assertEquals(listOf("Padre nuestro", "Avemaría", "Gloria").take(indices.size - 1), block.steps)
                            assertEquals(indices.drop(1), block.writtenParagraphs)
                            assertEquals(raw, novenaNarrationText(n.id, lang, raw))
                        }
                        continue
                    }
                    excludedLanguages++
                    for (d in n.days) {
                        val raw = d.prayer.get(lang)
                        assertTrue(n.id, novenaCountBlocks(n.id, lang, paragraphs(raw)).isEmpty())
                        assertEquals(n.id, raw, novenaNarrationText(n.id, lang, raw))
                    }
                    continue
                }
                pairs++
                val names = labels(n.id, lang)
                val formulas = listOf(CommonPrayer.OUR_FATHER, CommonPrayer.HAIL_MARY, CommonPrayer.GLORY_BE)
                    .map { commonPrayerText(it, lang) }
                for (d in n.days) {
                    val key = "${n.id} ${lang.code} D${d.dayNumber}"
                    val raw = d.prayer.get(lang)
                    val p = paragraphs(raw)
                    val start = p.indices.single { p.drop(it).take(3) == names }
                    val blocks = novenaCountBlocks(n.id, lang, p)
                    assertEquals(key, 1, blocks.size)
                    assertEquals(key, start + 2, blocks.single().paragraph)
                    assertEquals(key, 3, blocks.single().steps.size)
                    assertTrue(key, blocks.single().writtenParagraphs.isEmpty())
                    val audio = paragraphs(novenaNarrationText(n.id, lang, raw))
                    assertEquals(key, p.take(start) + formulas + p.drop(start + 3), audio)
                    formulas.forEach { assertEquals(key, 1, audio.count { f -> f == it }) }
                    if (d.editorialNote.get(lang).isNotBlank()) {
                        assertFalse(key, audio.contains(d.editorialNote.get(lang)))
                    }
                    days++
                    if (d.dayNumber != 1) continue
                    val identity = novenaCounterIdentity(n.id, lang, d.dayNumber, raw, blocks)
                    assertArrayEquals(intArrayOf(2), restoreNovenaCounts(listOf(identity, "2"), identity, blocks))
                    for (changed in listOf(
                        p.toMutableList().apply { set(start + 1, names[1] + "?") },
                        p.toMutableList().apply { set(lastIndex, p.last() + "?") },
                        p.toMutableList().apply { add(start, formulas.first()) },
                        p.toMutableList().apply { set(2, names.first()) },
                        p.toMutableList().apply { set(2, formulas.first()) },
                        p.toMutableList().apply { set(2, p[2] + " " + formulas[1]) },
                        p.toMutableList().apply { set(2, p[2] + "?") }
                    )) {
                        val text = changed.joinToString("\n\n")
                        val rejected = novenaCountBlocks(n.id, lang, changed)
                        assertTrue(key, rejected.isEmpty())
                        assertEquals(key, text, novenaNarrationText(n.id, lang, text))
                        val nextIdentity = novenaCounterIdentity(n.id, lang, d.dayNumber, text, rejected)
                        assertNull(key, restoreNovenaCounts(listOf(identity, "2"), nextIdentity, rejected))
                    }
                    assertTrue(key, novenaCountBlocks("unreviewed-id", lang, p).isEmpty())
                    assertEquals(key, raw, novenaNarrationText("unreviewed-id", lang, raw))
                }
            }
        }
        assertEquals(98, ids)
        assertEquals(288, pairs)
        assertEquals(2592, days)
        assertEquals(1, excludedLanguages)
    }

    @Test fun guadalupeRequiredWrittenPrayersRemainLiteralInAudio() {
        // Brendan's legacy body with the embedded source credit is covered separately.
        for (id in listOf("novena-del-cardenal-burke-a-nuestra-senora-de-guadalupe")) {
            val n = catalog.preload(id)
            assertTrue(n.days.isNotEmpty())
            for (lang in AppLanguage.entries) for (d in n.days) {
                val raw = d.prayer.get(lang)
                assertFalse(hasReviewedClosingCycle(id, lang))
                val blocks = novenaCountBlocks(id, lang, paragraphs(raw))
                assertEquals(1, blocks.size)
                assertEquals(6, blocks.single().paragraph)
                assertEquals(3, blocks.single().steps.size)
                assertEquals(listOf(7, 8, 9), blocks.single().writtenParagraphs)
                assertEquals(raw, novenaNarrationText(id, lang, raw))
            }
        }
    }
}
