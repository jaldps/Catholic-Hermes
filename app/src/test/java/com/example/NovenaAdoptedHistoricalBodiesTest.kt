package com.example

import com.example.data.models.AppLanguage
import com.example.data.models.NovenaStatus
import com.example.data.models.PromiseKind
import com.example.data.repository.NovenaCatalog
import com.example.data.repository.PrayerAndNovenaData
import com.example.ui.screens.*
import org.junit.Assert.*
import org.junit.Test

/** Active families, not credit in the historical comparable inventory. */
class NovenaAdoptedHistoricalBodiesTest {
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
    private fun parts(s: String) = s.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)
    private val families = linkedMapOf(
        "novena-a-la-virgen-del-carmen" to "HHHS",
        "novena-a-maria-reina-de-los-apostoles" to "FHG",
        "novena-a-nuestra-senora-de-la-paz" to "FFF+HHH",
        "novena-a-san-benito-de-nursia" to "FFF+HHH+G",
        "novena-a-san-francisco-de-asis" to "G+G+G",
        "novena-a-san-juan-bosco" to "FHGFHGFHG",
        "novena-a-san-judas-tadeo" to "",
        "novena-a-san-pedro-calungsod" to "FHG",
        "novena-a-santa-cristina-la-admirable" to "FHG",
        "novena-a-santa-genoveva" to "FHG",
        "novena-a-santa-liduvina" to "FHG",
        "novena-a-santa-margarita-de-castello" to "FHG",
        "novena-a-santa-rita" to "HHH+HHHH+HHHHHHHHHHHHHHH",
        "novena-a-santa-teresita-del-nino-jesus" to "FHG",
        "novena-al-inmaculado-corazon-de-maria" to "",
        "novena-al-divino-nino-jesus-del-20-de-julio" to "FHG",
        "novena-a-santa-eduviges" to "FFFHHH"
    )

    @Test fun all459CurrentDayLanguagesHaveExactWrittenBlocksLiteralAudioAndPriorContext() {
        var count = 0
        for ((id, codes) in families) {
            val n = catalog.preload(id)
            assertEquals((1..9).toList(), n.days.map { it.dayNumber })
            assertEquals(NovenaStatus.PASTORAL_REVIEW, n.provenance!!.status)
            assertEquals(PromiseKind.NONE, n.provenance!!.promise.kind)
            for (lang in AppLanguage.entries) {
                val names = when (lang) {
                    AppLanguage.ES -> listOf("Padre nuestro", "Avemaría", "Gloria", "Salve Reina", "Credo")
                    AppLanguage.EN -> listOf("Our Father", "Hail Mary", "Glory Be", "Hail, Holy Queen", "Creed")
                    AppLanguage.PT -> listOf("Pai-Nosso", "Ave-Maria", "Glória", "Salve Rainha", "Credo")
                }
                val labelCodes = names.zip("FHGSC".toList()).toMap()
                val formulas = "FHG".toList().zip(CommonPrayer.entries.map { commonPrayerText(it, lang) }).toMap()
                val distinct = n.days.map { it.prayer.get(lang) }.toSet().size
                if (id in setOf("novena-a-la-virgen-del-carmen","novena-a-san-benito-de-nursia","novena-a-san-pedro-calungsod","novena-a-santa-cristina-la-admirable","novena-a-santa-genoveva","novena-a-santa-rita","novena-a-nuestra-senora-de-la-paz","novena-al-divino-nino-jesus-del-20-de-julio")) assertEquals(id, 9, distinct)
                for (d in n.days) {
                    val msg = "$id|${lang.code}|${d.dayNumber}"
                    val raw = d.prayer.get(lang)
                    val p = parts(raw)
                    assertTrue(msg, p.isNotEmpty())
                    assertEquals(msg, raw, d.meditation.get(lang))
                    assertTrue(msg, d.requiresEditorialContext(lang))
                    assertTrue(msg, d.editorialNote.get(lang).isNotBlank())
                    assertTrue(msg, d.editorialSourceFor(lang)?.startsWith("https://") == true)
                    val blocks = novenaCountBlocks(id, lang, p)
                    assertEquals(msg, blocks, adoptedHistoricalBlocks(id, lang, p))
                    val expected = codes + if (id == "novena-a-santa-rita" && d.dayNumber == 9) "+C+FH" else ""
                    val actual = blocks.joinToString("+") { b -> b.steps.map { labelCodes.getValue(it) }.joinToString("") }
                    assertEquals(msg, expected, actual)
                    val seen = mutableSetOf<Int>()
                    for (b in blocks) {
                        assertTrue(msg, b.paragraph in p.indices)
                        assertEquals(msg, b.steps.size, b.writtenParagraphs.size)
                        b.steps.zip(b.writtenParagraphs).forEach { (label, at) ->
                            assertTrue(msg, at in p.indices && at > b.paragraph && seen.add(at))
                            formulas[labelCodes.getValue(label)]?.let { assertEquals(msg, it, p[at]) }
                            if (labelCodes[label] == 'C') {
                                val creed = PrayerAndNovenaData.vaticanOfficialPrayers.single { it.id == "creed" }
                                assertEquals(msg, creed.leaderText.get(lang) + " " + requireNotNull(creed.responseText).get(lang), p[at])
                            }
                        }
                    }
                    assertEquals(msg, raw, novenaNarrationText(id, lang, raw))
                    val altered = p.toMutableList().apply { this[0] += " [altered]" }
                    assertTrue(msg, novenaCountBlocks(id, lang, altered).isEmpty())
                    assertEquals(msg, altered.joinToString("\n\n"), novenaNarrationText(id, lang, altered.joinToString("\n\n")))
                    val identity = novenaCounterIdentity(id, lang, d.dayNumber, raw, blocks)
                    val saved = listOf(identity) + blocks.map { it.steps.size.toString() }
                    assertArrayEquals(blocks.map { it.steps.size }.toIntArray(), restoreNovenaCounts(saved, identity, blocks))
                    assertNull(restoreNovenaCounts(saved, novenaCounterIdentity(id, lang, d.dayNumber + 1, raw, blocks), blocks))
                    if (blocks.isNotEmpty()) assertNull(restoreNovenaCounts(listOf(identity, "-1") + saved.drop(2), identity, blocks))
                    count++
                }
            }
        }
        assertEquals(459, count)
    }

    @Test fun suppliedCalungsodPropersAndSebastianClosingArePreservedAndRitaHasNineDistinctDays() {
        val old = historicalR2Catalog(javaClass.classLoader!!)
        val id = "novena-a-san-pedro-calungsod"
        val current = catalog.preload(id)
        val before = old.preload(id)
        for (lang in AppLanguage.entries) for (i in 0..8) {
            val former = parts(before.days[i].prayer.get(lang))
            val now = parts(current.days[i].prayer.get(lang))
            assertEquals(former.subList(9, former.size - 7), now.subList(5, 5 + former.size - 16))
        }
        assertTrue(current.days[7].prayer.en.contains("our joy"))
        val seb = "novena-a-san-sebastian"
        for (lang in AppLanguage.entries) {
            val previous = old.preload(seb).days
            val active = catalog.preload(seb).days
            for (i in 0..7) assertEquals(previous[i].prayer.get(lang), active[i].prayer.get(lang))
            val end = parts(active[8].prayer.get(lang))
            val prefix = parts(previous[8].prayer.get(lang))
            assertEquals(prefix, end.take(prefix.size))
            assertEquals(prefix.size + 3, end.size)
            assertEquals(10, novenaCountBlocks(seb, lang, end).sumOf { it.steps.size })
        }
        val rita = catalog.preload("novena-a-santa-rita")
        assertTrue(rita.days[4].prayer.es.contains("Principados"))
        assertTrue(rita.days[4].prayer.es.contains("Súplica vocacional editorial"))
        assertTrue(rita.days[8].prayer.es.contains("serafines"))
    }
}
