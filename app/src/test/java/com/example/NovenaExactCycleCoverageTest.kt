package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.CommonPrayer
import com.example.ui.screens.commonPrayerText
import com.example.ui.screens.hasReviewedClosingCycle
import com.example.ui.screens.novenaCountBlocks
import com.example.ui.screens.novenaNarrationText
import com.squareup.moshi.Moshi
import org.junit.Assert.*
import org.junit.Test

/** Coverage inventory, not a certificate for other rubrics or source integrity. */
class NovenaExactCycleCoverageTest {
    private val loader = javaClass.classLoader!!
    private val catalog = NovenaCatalog { loader.getResourceAsStream(it)!! }
    private fun paragraphs(s: String) = s.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)
    private fun labels(lang: AppLanguage) = when (lang) {
        AppLanguage.ES -> listOf("Padre nuestro.", "Dios te salve, María.", "Gloria al Padre.")
        AppLanguage.EN -> listOf("Our Father", "Hail Mary", "Glory Be")
        AppLanguage.PT -> listOf("Pai-Nosso.", "Ave-Maria.", "Glória ao Pai.")
    }
    private fun formulas(lang: AppLanguage) = listOf(CommonPrayer.OUR_FATHER, CommonPrayer.HAIL_MARY, CommonPrayer.GLORY_BE)
        .map { commonPrayerText(it, lang) }
    @Test fun inventoryExactTriplesOutsideReviewedTables() {
        val excluded = setOf("012.json", "232.json", "262.json", "263.json", "267.json", "268.json", "269.json", "271.json", "276.json")
        val entries = loader.getResourceAsStream("index.json")!!.bufferedReader().use {
            Moshi.Builder().build().adapter(List::class.java).fromJson(it.readText())!!
        }
        var pairs = 0
        for (entry in entries) {
            val m = entry as Map<*, *>
            val file = m["bodyFile"] as String
            if (file in excluded) continue
            val id = m["id"] as String
            val n = catalog.preload(id)
            for (lang in AppLanguage.entries) {
                if (hasReviewedClosingCycle(id, lang)) continue
                val names = labels(lang)
                val full = formulas(lang)
                var cycles = 0
                var counted = 0
                var narratedDays = 0
                var days = 0
                for (d in n.days) {
                    val raw = d.prayer.get(lang)
                    val p = paragraphs(raw)
                    val starts = p.indices.filter { p.drop(it).take(3) == names }
                    if (starts.isEmpty()) continue
                    days++
                    cycles += starts.size
                    val blocks = novenaCountBlocks(id, lang, p)
                    counted += starts.count { start ->
                        blocks.any { it.paragraph == start + 2 && it.writtenParagraphs.isEmpty() && it.steps.size == 3 }
                    }
                    val audio = paragraphs(novenaNarrationText(id, lang, raw))
                    val developed = audio.indices.count { audio.drop(it).take(3) == full }
                    val already = p.indices.count { p.drop(it).take(3) == full }
                    if (developed - already == starts.size && audio.indices.none { audio.drop(it).take(3) == names }) narratedDays++
                }
                if (cycles == 0) continue
                pairs++
                println("EXACT_CYCLE,$file,$id,${lang.code},$days,$cycles,$counted,$narratedDays")
            }
        }
        assertEquals(71, pairs)
    }

    @Test fun becketRestorationPreservesAllReviewedBodiesAndRitual() {
        val n = catalog.preload("novena-a-santo-tomas-becket")
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        for (lang in AppLanguage.entries) for (d in n.days) {
            val raw = d.prayer.get(lang)
            val p = paragraphs(raw)
            assertEquals(raw, d.meditation.get(lang))
            assertEquals(18, p.size)
            assertEquals(when (lang) {
                AppLanguage.ES -> listOf("Rezamos por los vivos y por los difuntos:", "(nombres)")
                AppLanguage.EN -> listOf("We pray for the living and the dead:", "(Names)")
                AppLanguage.PT -> listOf("Rezamos pelos vivos e pelos defuntos:", "(nomes)")
            }, p.subList(7, 9))
            assertEquals(labels(lang), p.subList(12, 15))
            assertTrue(d.requiresEditorialContext(lang))
            if (d.dayNumber == 1) assertTrue(d.editorialSourceFor(lang)?.contains("1229-St-Thomas-Becket") == true)
            else assertNull(d.editorialSourceFor(lang))
            val block = novenaCountBlocks(n.id, lang, p).single()
            assertEquals(14, block.paragraph)
            assertEquals(3, block.steps.size)
            val audio = paragraphs(novenaNarrationText(n.id, lang, raw))
            assertEquals(p.take(12) + formulas(lang) + p.drop(15), audio)
            assertFalse(audio.contains(d.editorialNote.get(lang)))
            val preRestoration = p.take(7) + p.drop(10)
            assertTrue(novenaCountBlocks(n.id, lang, preRestoration).isEmpty())
        }
    }
}
