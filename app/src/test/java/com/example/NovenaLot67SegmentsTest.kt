package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.*
import org.junit.Assert.*
import org.junit.Test

class NovenaLot67SegmentsTest {
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
    private fun parts(raw: String) = raw.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)

    @Test fun allTwentySevenBodiesKeepTwoIndependentSegmentsAroundTheProperPrayer() {
        val n = catalog.preload(KNOTS_NOVENA_ID)
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        val identities = mutableSetOf<String>()
        for (lang in AppLanguage.entries) {
            val (first, last) = when (lang) {
                AppLanguage.ES -> "Reza las primeras 3 decenas del Rosario." to "Reza las últimas 2 decenas del Rosario."
                AppLanguage.EN -> "Say the first 3 decades of the Rosary." to "Say the last 2 decades of the rosary"
                AppLanguage.PT -> "Reze os três primeiros mistérios do Terço." to "Reze os dois últimos mistérios do Terço"
            }
            fun decade(i: Int) = when (lang) {
                AppLanguage.ES -> "Decena $i"
                AppLanguage.EN -> "Decade $i"
                AppLanguage.PT -> "Mistério $i do Terço"
            }
            val expected = listOf(NovenaCountBlock(4, (1..3).map(::decade)), NovenaCountBlock(6, (4..5).map(::decade)))
            val propers = mutableSetOf<String>()
            for (d in n.days) {
                val raw = d.prayer.get(lang)
                val p = parts(raw)
                assertEquals(raw, d.meditation.get(lang))
                assertTrue(d.requiresEditorialContext(lang))
                assertEquals(17, p.size)
                assertEquals(first, p[4])
                assertEquals(last, p[6])
                assertTrue(propers.add(p[5]))
                assertEquals(expected, novenaCountBlocks(n.id, lang, p))
                assertNull(novenaRosaryGuideAnchor(n.id, lang, p))
                assertEquals(raw, novenaNarrationText(n.id, lang, raw))
                val identity = novenaCounterIdentity(n.id, lang, d.dayNumber, raw, expected)
                assertTrue(identities.add(identity))
                for (a in 0..3) for (b in 0..2) {
                    assertArrayEquals(intArrayOf(a, b), restoreNovenaCounts(listOf(identity, "$a", "$b"), identity, expected))
                }
                for (bad in listOf(listOf(identity), listOf(identity,"0"), listOf(identity,"4","0"),
                    listOf(identity,"0","3"), listOf(identity,"-1","0"), listOf(identity,"0","-1"),
                    listOf(identity,"1","1.5"), listOf(identity,"1","1","0"))) {
                    assertNull(restoreNovenaCounts(bad, identity, expected))
                }
                val saved = listOf(identity,"1","2")
                assertNull(restoreNovenaCounts(saved, novenaCounterIdentity(n.id,lang,d.dayNumber+1,raw,expected), expected))
                assertNull(restoreNovenaCounts(saved, novenaCounterIdentity("other",lang,d.dayNumber,raw,expected), expected))
                assertNull(restoreNovenaCounts(saved, novenaCounterIdentity(n.id,lang,d.dayNumber,raw+"?",expected), expected))
                assertNull(restoreNovenaCounts(saved, novenaCounterIdentity(n.id,lang,d.dayNumber,raw,expected.reversed()), expected))
                fun rejects(changed: List<String>) {
                    assertFalse(acceptsKnotsRosaryBody(n.id, lang, changed))
                    assertTrue(novenaCountBlocks(n.id, lang, changed).isEmpty())
                    val body = changed.joinToString("\n\n")
                    assertEquals(body, novenaNarrationText(n.id, lang, body))
                }
                for (i in p.indices) rejects(p.toMutableList().apply { set(i,p[i]+"?") })
                for (i in 4..6) rejects(p.toMutableList().apply { add(i,p[i]) })
                rejects(p.toMutableList().apply { removeAt(5) })
                rejects(p.toMutableList().apply { set(4,p[6]); set(6,p[4]) })
                rejects(p.dropLast(1))
                assertFalse(acceptsKnotsRosaryBody("other",lang,p))
                assertTrue(novenaCountBlocks("other",lang,p).isEmpty())
                for (other in AppLanguage.entries.filter { it != lang }) {
                    assertFalse(acceptsKnotsRosaryBody(n.id,other,p))
                    assertTrue(novenaCountBlocks(n.id,other,p).isEmpty())
                    assertNull(restoreNovenaCounts(saved,novenaCounterIdentity(n.id,other,d.dayNumber,raw,expected),expected))
                }
            }
            assertEquals(9,propers.size)
            println("LOT67_SEGMENTS,024.json," + n.id + "," + lang.code + ",9,manual_segmented_decades")
        }
        assertEquals(27, identities.size)
    }
}
