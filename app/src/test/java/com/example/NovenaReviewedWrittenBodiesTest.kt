package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.*
import org.junit.Assert.*
import org.junit.Test

class NovenaReviewedWrittenBodiesTest {
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
    private fun paragraphs(raw: String) = raw.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)
    private data class Case(val file: String, val id: String, val lang: AppLanguage, val anchor: String, val steps: List<String>)
    private val es = AppLanguage.ES
    private val en = AppLanguage.EN
    private val pt = AppLanguage.PT
    private val cases = listOf(
        Case("045.json", "novena-a-padre-pio", es, "Amén. Reza el Gloria tres veces.", List(3) { "Gloria" }),
        Case("045.json", "novena-a-padre-pio", en, "Amen. Pray the Glory Be three times.", List(3) { "Glory Be" }),
        Case("045.json", "novena-a-padre-pio", pt, "Pai-nosso, Ave-Maria e Glória.", listOf("Pai-Nosso", "Ave-Maria", "Glória")),
        Case("126.json", "novena-a-san-peregrino", es, "Ahora se rezarán tres Avemarías en memoria de las lágrimas que vertió esta soberana Reina, y después se dirá:", List(3) { "Avemaría" }),
        Case("126.json", "novena-a-san-peregrino", en, "Now pray three Hail Marys in memory of the tears shed by this sovereign Queen, and then say:", List(3) { "Hail Mary" }),
        Case("126.json", "novena-a-san-peregrino", pt, "Agora rezem-se três Ave-Marias em memória das lágrimas derramadas por esta soberana Rainha, e depois diga-se:", List(3) { "Ave-Maria" }),
        Case("275.json", "novena-a-sao-benedito", es, "Ofrecemos tres Padres Nuestros a la Santísima Trinidad para alcanzar por medio de San Benito la gracia especial que pedimos en esta Novena.", List(3) { "Padre nuestro" }),
        Case("275.json", "novena-a-sao-benedito", en, "We offer three Our Fathers to the Most Holy Trinity to obtain, through Saint Benedict, the special grace we ask in this Novena.", List(3) { "Our Father" })
    )

    @Test fun everyReviewedWrittenFormulaIsCountedAtItsOwnParagraphWithoutNarrationDuplication() {
        var checked = 0
        for (c in cases) {
            val n = catalog.preload(c.id)
            assertEquals((1..9).toList(), n.days.map { it.dayNumber })
            for (day in n.days) {
                val key = "${c.file} ${c.lang} D${day.dayNumber}"
                val raw = day.prayer.get(c.lang)
                val p = paragraphs(raw)
                val at = when (c.file) {
                    "045.json" -> if (c.lang == pt) listOf(6, 13, 20) else listOf(8)
                    "126.json" -> listOf(if (day.dayNumber == 1) 19 else 14)
                    else -> listOf(listOf(10, 9, 10, 13, 10, 9, 9, 10, 9)[day.dayNumber - 1])
                }
                val size = when (c.file) {
                    "045.json" -> if (c.lang == pt) 30 else 15
                    "126.json" -> if (day.dayNumber == 1) 36 else 31
                    else -> at.single() + 13
                }
                assertEquals(key, size, p.size)
                assertEquals(key, c.file != "275.json", raw == day.meditation.get(c.lang))
                assertEquals(key, at, p.indices.filter { p[it] == c.anchor })
                val expected = at.map { NovenaCountBlock(it, c.steps, (it + 1..it + 3).toList()) }
                val blocks = novenaCountBlocks(c.id, c.lang, p)
                assertEquals(key, expected, blocks)
                val written = expected.flatMap { it.writtenParagraphs }
                val formulas = written.map { p[it] }
                assertEquals(key, written, p.indices.filter { p[it] in formulas })
                if (at.size == 3) {
                    assertEquals(key, 3, formulas.distinct().size)
                    assertEquals(key, formulas.take(3), formulas.drop(3).take(3))
                    assertEquals(key, formulas.take(3), formulas.takeLast(3))
                } else assertEquals(key, 1, formulas.distinct().size)
                // Already-written prayers, headings, invocations and rubrics are the audio verbatim.
                assertEquals(key, raw, novenaNarrationText(c.id, c.lang, raw))
                val identity = novenaCounterIdentity(c.id, c.lang, day.dayNumber, raw, blocks)
                val saved = listOf(identity) + List(blocks.size) { "3" }
                assertArrayEquals(key, IntArray(blocks.size) { 3 }, restoreNovenaCounts(saved, identity, blocks))
                assertNull(key, restoreNovenaCounts(saved + "0", identity, blocks))
                assertNull(key, restoreNovenaCounts(saved, novenaCounterIdentity(c.id, c.lang, day.dayNumber + 1, raw, blocks), blocks))
                assertNull(key, restoreNovenaCounts(saved, novenaCounterIdentity("other", c.lang, day.dayNumber, raw, blocks), blocks))
                assertNull(key, restoreNovenaCounts(saved, novenaCounterIdentity(c.id, c.lang, day.dayNumber, raw, blocks.dropLast(1)), blocks))
                for (i in blocks.indices) {
                    for (bad in listOf("-1", "4", "1.5")) {
                        assertNull(key, restoreNovenaCounts(saved.toMutableList().apply { set(i + 1, bad) }, identity, blocks))
                    }
                    val pos = at[i]
                    val variations = listOf(
                        p.toMutableList().apply { set(0, p[0] + "?") },
                        p.toMutableList().apply { set(pos, c.anchor + "?") },
                        p.toMutableList().apply { set(pos + 1, p[pos + 1] + "?") },
                        p.toMutableList().apply { removeAt(pos + 2) },
                        p.toMutableList().apply { add(pos + 4, p[pos + 3]) },
                        p.toMutableList().apply { add(1, p[pos + 1]) },
                        p.toMutableList().apply { removeAt(pos); add(pos - 1, c.anchor) }
                    )
                    for (changed in variations) {
                        assertTrue(key, novenaCountBlocks(c.id, c.lang, changed).isEmpty())
                        val text = changed.joinToString("\n\n")
                        assertEquals(key, text, novenaNarrationText(c.id, c.lang, text))
                    }
                }
                assertTrue(key, novenaCountBlocks("unknown", c.lang, p).isEmpty())
                for (other in AppLanguage.entries.filter { it != c.lang }) {
                    assertTrue(key, novenaCountBlocks(c.id, other, p).isEmpty())
                    assertNull(key, restoreNovenaCounts(saved, novenaCounterIdentity(c.id, other, day.dayNumber, raw, blocks), blocks))
                }
                checked++
            }
            println("WRITTEN_GUARD,${c.file},${c.id},${c.lang.code},9,written_guard")
        }
        assertEquals(72, checked)
    }

    @Test fun louisPreservesTheReviewedLitanyAndShowsContextBeforeEveryDay() {
        val n = catalog.preload("novena-a-san-luis-rey-de-francia")
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        val original = "https://catholicnovenaapp.com/novenas/st-louis-king-of-france-novena/"
        assertEquals(original, n.days.first().editorialSourceUrl)
        for (day in n.days) for (lang in AppLanguage.entries) {
            val raw = day.prayer.get(lang)
            val note = day.editorialNote.get(lang)
            assertEquals(raw, day.meditation.get(lang))
            assertEquals(n.days.first().prayer.get(lang), raw)
            assertTrue(day.requiresEditorialContext(lang))
            assertTrue(note.contains("Nostra aetate 3–5"))
            assertTrue(note.contains("1508–1509"))
            assertTrue(note.contains(when (lang) { es -> "conversión forzada"; en -> "forced conversion"; else -> "conversão forçada" }))
            assertTrue(note.contains(when (lang) { es -> "no garantiza curación"; en -> "does not guarantee healing"; else -> "não garante a cura" }))
            val source = day.editorialSourceFor(lang)
            if (day.dayNumber == 1) assertEquals(original, source)
            else assertTrue(source!!.contains("nostra-aetate_"))
            assertFalse(raw.contains(note))
            assertFalse(novenaNarrationText(n.id, lang, raw).contains(note))
            assertEquals(3, novenaCountBlocks(n.id, lang, paragraphs(raw)).single().steps.size)
            val shared = novenaSharedPrayerText(raw, "Context", note, source)
            assertTrue(shared.startsWith(raw) && shared.indexOf(note) > raw.length)
        }
    }
}
