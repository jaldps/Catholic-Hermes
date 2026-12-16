package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.*
import org.junit.Assert.*
import org.junit.Test

// Exact former-family expectations; current bodies are covered separately.
class NovenaFurtherReviewedBodiesTest {
    private val catalog = historicalR2Catalog(javaClass.classLoader!!)
    private fun parts(raw: String) = raw.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)
    private val es = AppLanguage.ES
    private val en = AppLanguage.EN
    private val pt = AppLanguage.PT
    private val all = AppLanguage.entries
    private data class Case(val file: String, val id: String, val languages: List<AppLanguage>,
        val size: Int, val indices: List<Int>, val sequences: List<String>, val kind: String = "written_guard")
    private val cases = listOf(
        Case("047.json", "novena-a-san-alberto-magno", listOf(es, pt), 16, listOf(9), listOf("FHG")),
        Case("054.json", "novena-a-san-antonio-maria-claret", listOf(es, pt), 15, listOf(8), listOf("FHG")),
        Case("154.json", "novena-a-santa-elena", listOf(en), 22, listOf(10), listOf("FHG")),
        Case("039.json", "novena-a-nuestra-senora-de-walsingham", all, 58, listOf(2), listOf("FHG")),
        Case("025.json", "novena-a-maria-reina-de-los-apostoles", all, 13, listOf(6), listOf("FHG")),
        Case("151.json", "novena-a-santa-cristina-la-admirable", all, 12, listOf(5), listOf("FHG")),
        Case("213.json", "novena-al-inmaculado-corazon-de-maria", listOf(en), 12, listOf(6), listOf("FHG")),
        Case("213.json", "novena-al-inmaculado-corazon-de-maria", listOf(pt), 17, listOf(6, 10), listOf("HHH", "H")),
        Case("212.json", "novena-al-espiritu-santo-pentecostes", listOf(en), 25, listOf(13), listOf("FHGGGGGGG"), "legacy_guard"),
        Case("217.json", "novena-al-santo-rostro-de-jesus", all, 0, emptyList(), listOf("FHHHG"), "legacy_guard"),
        Case("033.json", "novena-a-nuestra-senora-de-la-paz", all, 15, listOf(8, 10), listOf("FFF", "HHH"), "mixed_guard")
    )

    @Test fun exactReviewedBodiesKeepWrittenAndAbbreviatedRitesDistinct() {
        var checked = 0
        for (c in cases) for (lang in c.languages) {
            val n = catalog.preload(c.id)
            assertEquals((1..9).toList(), n.days.map { it.dayNumber })
            val names = when (lang) {
                es -> mapOf('F' to "Padre nuestro", 'H' to "Avemaría", 'G' to "Gloria")
                en -> mapOf('F' to "Our Father", 'H' to "Hail Mary", 'G' to "Glory Be")
                else -> mapOf('F' to "Pai-Nosso", 'H' to "Ave-Maria", 'G' to "Glória")
            }
            val formulas = mapOf('F' to CommonPrayer.OUR_FATHER, 'H' to CommonPrayer.HAIL_MARY, 'G' to CommonPrayer.GLORY_BE)
                .mapValues { commonPrayerText(it.value, lang) }
            val seenIdentities = mutableSetOf<String>()
            for (day in n.days) {
                val key = "${c.file} ${lang.code} D${day.dayNumber}"
                val raw = day.prayer.get(lang)
                val p = parts(raw)
                val size = if (c.file == "217.json") listOf(18,21,21,23,20,19,24,21,30)[day.dayNumber-1] else c.size
                val indices = if (c.file == "217.json") listOf(size - 4) else c.indices
                assertEquals(key, size, p.size)
                assertEquals(key, raw, day.meditation.get(lang))
                val expected = indices.zip(c.sequences).map { (at, seq) ->
                    NovenaCountBlock(at, seq.map { names.getValue(it) },
                        if (c.kind == "written_guard") (at + 1..at + seq.length).toList() else emptyList())
                }
                val blocks = novenaCountBlocks(c.id, lang, p)
                assertEquals(key, expected, blocks)
                val developed = c.sequences.map { seq -> seq.map { formulas.getValue(it) } }
                when (c.kind) {
                    "written_guard" -> {
                        val written = expected.flatMap { it.writtenParagraphs }
                        val prayers = developed.flatten()
                        assertEquals(key, prayers, written.map { p[it] })
                        assertEquals(key, written, p.indices.filter { p[it] in prayers })
                        assertEquals(key, raw, novenaNarrationText(c.id, lang, raw))
                    }
                    "mixed_guard" -> {
                        // The local full formulas differ from the common formulas:
                        // exactly two additional copies of each, not three.
                        val a = when (lang) {
                            es -> listOf("Padre nuestro (3 veces)", "Dios te salve, María (3 veces)")
                            en -> listOf("Our Father (3 times)", "Hail Mary (3 times)")
                            else -> listOf("Pai-Nosso (3 vezes)", "Ave-Maria (3 vezes)")
                        }
                        assertEquals(key, a, indices.map { p[it] })
                        val father = p[9]
                        val hail = p[11]
                        assertEquals(key, listOf(9,11), p.indices.filter { p[it] == father || p[it] == hail })
                        val invocation = when (lang) {
                            es -> "María, Reina de la Paz, ruega por nosotros."
                            en -> "Mary, Queen of Peace, pray for us."
                            else -> "Maria, Rainha da Paz, rogai por nós."
                        }
                        assertEquals(key, List(3) { invocation }, p[12].lines().map(String::trim))
                        val audio = parts(novenaNarrationText(c.id, lang, raw))
                        assertEquals(key, p.take(8) + List(3) { father } + List(3) { hail } + p.drop(12), audio)
                    }
                    else -> {
                        val at = indices.single()
                        val rubric = if (c.file == "212.json") listOf("Our Father and Hail Mary ONCE.", "Glory be to the Father SEVEN TIMES.")
                        else when(lang) {
                            es -> listOf("Padre nuestro.", "Dios te salve, María. (3 veces)", "Gloria al Padre.")
                            en -> listOf("Our Father", "Hail Mary x3", "Glory Be")
                            else -> listOf("Pai-Nosso.", "Ave-Maria. (3 vezes)", "Glória ao Pai.")
                        }
                        assertEquals(key, rubric, p[at].lines().map(String::trim))
                        val audio = parts(novenaNarrationText(c.id, lang, raw))
                        assertEquals(key, p.take(at) + developed.single() + p.drop(at + 1), audio)
                        if (c.file == "217.json") {
                            val inv = when(lang) {
                                es -> "Oh Rostro ensangrentado, oh Rostro divino, sea para Ti toda adoración."
                                en -> "O Bleeding Face, O Face Divine, be every adoration Thine."
                                else -> "Ó Face ensanguentada, ó Face divina, a Vós toda adoração."
                            }
                            assertEquals(key, List(3) { inv }, p[at + 1].lines().map(String::trim))
                            assertTrue(key, p[2].contains("Pierina De Micheli"))
                            if (day.dayNumber == 9) {
                                assertTrue(key, p[23].startsWith(when(lang) {
                                    es -> "Gloria al Padre, al Hijo"
                                    en -> "Glory be to the Father, and to the Son"
                                    else -> "Glória ao Pai e ao Filho"
                                }))
                                assertEquals(key, p[23], audio[23])
                            }
                        }
                    }
                }
                val note = day.editorialNote.get(lang)
                if (note.isNotBlank()) assertFalse(key, novenaNarrationText(c.id, lang, raw).contains(note))
                val identity = novenaCounterIdentity(c.id, lang, day.dayNumber, raw, blocks)
                assertTrue(key, seenIdentities.add(identity))
                val saved = listOf(identity) + blocks.map { it.steps.size.toString() }
                assertArrayEquals(key, blocks.map { it.steps.size }.toIntArray(), restoreNovenaCounts(saved, identity, blocks))
                assertNull(key, restoreNovenaCounts(saved + "0", identity, blocks))
                assertNull(key, restoreNovenaCounts(saved, novenaCounterIdentity(c.id, lang, day.dayNumber + 1, raw, blocks), blocks))
                assertNull(key, restoreNovenaCounts(saved, novenaCounterIdentity("other", lang, day.dayNumber, raw, blocks), blocks))
                assertNull(key, restoreNovenaCounts(saved, novenaCounterIdentity(c.id, lang, day.dayNumber, raw, blocks.dropLast(1)), blocks))
                for ((j, block) in blocks.withIndex()) {
                    for (bad in listOf("-1", (block.steps.size + 1).toString(), "1.5")) {
                        assertNull(key, restoreNovenaCounts(saved.toMutableList().apply { set(j+1,bad) }, identity, blocks))
                    }
                    val at = block.paragraph
                    val changes = listOf(
                        p.toMutableList().apply { set(0, p[0] + "?") },
                        p.toMutableList().apply { set(at, p[at] + "?") },
                        p.toMutableList().apply { add(at, developed[j].first()) },
                        p.toMutableList().apply { add(at + 1, developed[j].first()) },
                        p.toMutableList().apply { add(at, p[at]) },
                        p.toMutableList().apply { removeAt(at); add(at-1,p[at]) },
                        p.toMutableList().apply { set(at+1, p[at+1] + "?") }
                    )
                    for (changed in changes) {
                        assertTrue(key, novenaCountBlocks(c.id, lang, changed).isEmpty())
                        val changedRaw = changed.joinToString("\n\n")
                        assertEquals(key, changedRaw, novenaNarrationText(c.id, lang, changedRaw))
                    }
                }
                assertTrue(key, novenaCountBlocks("unknown", lang, p).isEmpty())
                for (other in all.filter { it != lang }) {
                    assertTrue(key, novenaCountBlocks(c.id, other, p).isEmpty())
                    assertNull(key, restoreNovenaCounts(saved, novenaCounterIdentity(c.id, other, day.dayNumber, raw, blocks), blocks))
                }
                checked++
            }
            println("FURTHER_GUARD,${c.file},${c.id},${lang.code},9,${c.kind}")
        }
        assertEquals(207, checked)
    }

    @Test fun holyFaceKeepsHistoricalQuoteAndContextBeforeEveryDay() {
        val n = catalog.preload("novena-al-santo-rostro-de-jesus")
        val original = "https://holyface.org.uk/holy-face-devotion/holy-face-novena/"
        assertEquals(original, n.days.first().editorialSourceUrl)
        for (d in n.days) for (lang in all) {
            val raw = d.prayer.get(lang)
            val note = d.editorialNote.get(lang)
            assertTrue(d.requiresEditorialContext(lang))
            assertTrue(note.contains("Pierina De Micheli"))
            assertTrue(note.contains("2735–2741"))
            assertTrue(note.contains(when(lang) { es -> "ni una garantía"; en -> "not a new obligation"; else -> "nem de garantia" }))
            val source = d.editorialSourceFor(lang)
            if (d.dayNumber == 1) assertEquals(original, source) else assertTrue(source!!.contains("vatican.va"))
            assertTrue(raw.contains("Pierina De Micheli"))
            assertFalse(novenaNarrationText(n.id, lang, raw).contains(note))
            val shared = novenaSharedPrayerText(raw,"Context",note,source)
            assertTrue(shared.startsWith(raw) && shared.indexOf(note) > raw.length)
        }
    }
}
