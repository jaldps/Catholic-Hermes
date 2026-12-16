package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.*
import org.junit.Assert.*
import org.junit.Test

class NovenaGiannaRitualTest {
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
    private val id = "novena-a-santa-gianna-beretta-molla"
    private fun parts(raw: String) = raw.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)

    @Test fun twoAbbreviatedDoxologiesUseTheWrittenLocalFormulaAndKeepTheThreeAves() {
        val n = catalog.preload(id)
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        for (lang in AppLanguage.entries) {
            val es = lang == AppLanguage.ES
            val gl = when (lang) {
                AppLanguage.ES -> "Gloria"
                AppLanguage.EN -> "Glory Be"
                AppLanguage.PT -> "Glória"
            }
            val am = when (lang) {
                AppLanguage.ES -> "Avemaría"
                AppLanguage.EN -> "Hail Mary"
                AppLanguage.PT -> "Ave-Maria"
            }
            val localGlory = when (lang) {
                AppLanguage.ES -> listOf("Gloria al Padre, al Hijo y al Espíritu Santo.",
                    "Como era en el principio, ahora y siempre, por los siglos de los siglos.", "Amén.")
                AppLanguage.EN -> listOf("Glory be to the Father and to the Son and to the Holy Spirit, as it was in the beginning, is now and ever shall be world without end. Amen.")
                AppLanguage.PT -> listOf("Glória ao Pai e ao Filho e ao Espírito Santo. Como era no princípio, agora e sempre. Amém.")
            }
            val gloryRubric = when (lang) {
                AppLanguage.ES -> "Gloria al Padre…"
                AppLanguage.EN -> "Glory be…"
                AppLanguage.PT -> "Glória ao Pai…"
            }
            val hailRubric = when (lang) {
                AppLanguage.ES -> "Dios te salve, María (3 veces)… Amén."
                AppLanguage.EN -> "3 Hail Marys… Amen."
                AppLanguage.PT -> "Ave-Maria (3 vezes)… Amém."
            }
            val positions = if (es) listOf(10, 13, 18) else listOf(8, 11, 16)
            val h = commonPrayerText(CommonPrayer.HAIL_MARY, lang)
            val firstGlory = if (es) 4..6 else 4..4
            val ids = mutableSetOf<String>()
            for (day in n.days) {
                val key = lang.code + " D" + day.dayNumber
                val raw = day.prayer.get(lang)
                val p = parts(raw)
                assertEquals(key, raw, day.meditation.get(lang))
                assertEquals(key, if (es) 21 else 19, p.size)
                assertEquals(key, localGlory, firstGlory.map { p[it] })
                assertEquals(key, listOf(gloryRubric, gloryRubric, hailRubric), positions.map { p[it] })
                assertEquals(key, positions.take(2), p.indices.filter { p[it] == gloryRubric })
                assertEquals(key, listOf(positions.last()), p.indices.filter { p[it] == hailRubric })
                assertEquals(key, 1, p.windowed(localGlory.size).count { it == localGlory })
                assertFalse(key, p.contains(h))
                val expected = listOf(NovenaCountBlock(positions[0], listOf(gl)),
                    NovenaCountBlock(positions[1], listOf(gl)), NovenaCountBlock(positions[2], List(3) { am }))
                val blocks = novenaCountBlocks(id, lang, p)
                assertEquals(key, expected, blocks)
                val expectedAudio = p.flatMapIndexed { i, v ->
                    when (i) {
                        in positions.take(2) -> localGlory
                        positions.last() -> List(3) { h }
                        else -> listOf(v)
                    }
                }
                val audio = parts(novenaNarrationText(id, lang, raw))
                assertEquals(key, expectedAudio, audio)
                assertEquals(key, 3, audio.windowed(localGlory.size).count { it == localGlory })
                assertEquals(key, 3, audio.count { it == h })
                assertFalse(key, audio.contains(gloryRubric) || audio.contains(hailRubric))
                assertEquals(key, p.takeLast(2), audio.takeLast(2))
                assertTrue(key, day.requiresEditorialContext(lang))
                assertTrue(key, day.editorialNote.get(lang).contains("2288"))
                assertTrue(key, day.editorialSourceFor(lang)!!.contains("vatican.va"))
                assertFalse(key, audio.any { it.contains(day.editorialNote.get(lang)) })
                val note = day.editorialNote.get(lang)
                val shared = novenaSharedPrayerText(raw, "Context", note, day.editorialSourceFor(lang))
                assertTrue(key, shared.startsWith(raw) && shared.indexOf(note) > raw.length)
                val identity = novenaCounterIdentity(id, lang, day.dayNumber, raw, blocks)
                assertTrue(key, ids.add(identity))
                for (a in 0..1) for (b in 0..1) for (c in 0..3) {
                    val saved = listOf(identity, a.toString(), b.toString(), c.toString())
                    assertArrayEquals(key, intArrayOf(a,b,c), restoreNovenaCounts(saved, identity, blocks))
                }
                val saved = listOf(identity, "1", "0", "2")
                assertNull(key, restoreNovenaCounts(saved + "0", identity, blocks))
                assertNull(key, restoreNovenaCounts(saved, novenaCounterIdentity(id, lang, day.dayNumber + 1, raw, blocks), blocks))
                assertNull(key, restoreNovenaCounts(saved, novenaCounterIdentity("other", lang, day.dayNumber, raw, blocks), blocks))
                val oldBlocks = listOf(blocks.last())
                val oldIdentity = novenaCounterIdentity(id, lang, day.dayNumber, raw, oldBlocks)
                assertNull(key, restoreNovenaCounts(listOf(oldIdentity,"2"), identity, blocks))
                for ((j, block) in blocks.withIndex()) {
                    for (bad in listOf("-1",(block.steps.size+1).toString(),"1.5")) {
                        assertNull(key, restoreNovenaCounts(saved.toMutableList().apply { set(j+1,bad) }, identity, blocks))
                    }
                    val at = block.paragraph
                    val changes = listOf(
                        p.toMutableList().apply { set(0,p[0]+"?") },
                        p.toMutableList().apply { set(firstGlory.first,p[firstGlory.first]+"?") },
                        p.toMutableList().apply { set(at,p[at]+"?") },
                        p.toMutableList().apply { add(at,p[at]) },
                        p.toMutableList().apply { removeAt(at); add(at-1,p[at]) },
                        p.toMutableList().apply { addAll(at+1,localGlory) },
                        p.toMutableList().apply { set(at,h) }
                    )
                    for (changed in changes) {
                        val changedRaw = changed.joinToString("\n\n")
                        assertTrue(key, novenaCountBlocks(id, lang, changed).isEmpty())
                        assertEquals(key, changedRaw, novenaNarrationText(id, lang, changedRaw))
                    }
                }
                for (other in AppLanguage.entries.filter { it != lang }) {
                    assertTrue(key, novenaCountBlocks(id, other, p).isEmpty())
                    assertEquals(key, raw, novenaNarrationText(id, other, raw))
                    assertNull(key, restoreNovenaCounts(saved, novenaCounterIdentity(id, other, day.dayNumber, raw, blocks), blocks))
                }
                assertTrue(key, novenaCountBlocks("unreviewed", lang, p).isEmpty())
            }
            println(listOf("GIANNA_RITUAL","164.json",id,lang.code,"9","expanded_legacy_cycle").joinToString(","))
        }
    }
}
