package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.*
import org.junit.Assert.*
import org.junit.Test

class NovenaDivineChildRepairTest {
    private val n = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }.preload(divineChildRitualId)
    private fun parts(text: String) = text.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)

    @Test fun correctedBodiesAndTerminalCyclePreserveEveryOtherParagraph() {
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        for (lang in AppLanguage.entries) {
            val labels = when (lang.code) {
                "es" -> listOf("Padre nuestro", "Avemaría", "Gloria")
                "en" -> listOf("Our Father", "Hail Mary", "Glory Be")
                else -> listOf("Pai-Nosso", "Ave-Maria", "Glória")
            }
            val formulas = listOf(CommonPrayer.OUR_FATHER, CommonPrayer.HAIL_MARY, CommonPrayer.GLORY_BE)
                .map { commonPrayerText(it, lang) }
            val amen = when (lang.code) { "es" -> "Amén."; "en" -> "Amen."; else -> "Amém." }
            val identities = mutableSetOf<String>()
            for (d in n.days) {
                val key = "${lang.code} D${d.dayNumber}"
                val raw = d.prayer.get(lang)
                val p = parts(raw)
                assertEquals(key, if (d.dayNumber == 8) 22 else 21, p.size)
                assertTrue(key, d.meditation.get(lang).isBlank())
                assertTrue(key, d.intentionGuidance.get(lang).isBlank())
                val prior = d.dayNumber in listOf(4,5,8,9)
                assertEquals(key, prior, d.editorialNoteBeforePrayer)
                assertEquals(key, prior, d.editorialNote.get(lang).isNotBlank())
                if (lang.code != "es") {
                    val es = parts(d.prayer.es)
                    assertNotEquals(key, es[es.size - 9], p[p.size - 9])
                    assertNotEquals(key, es[es.size - 2], p[p.size - 2])
                }
                if (d.dayNumber == 7) assertTrue(key, p[6].contains(if (lang.code == "en") "18:1-4" else "18, 1-4") || p[6].contains("18,1-4"))
                val expected = listOf(NovenaCountBlock(p.lastIndex, labels))
                assertEquals(key, expected, novenaCountBlocks(n.id,lang,p))
                val audio = novenaNarrationText(n.id,lang,raw)
                assertEquals(key, p.dropLast(1) + formulas + amen, parts(audio))
                if (prior) assertFalse(key, audio.contains(d.editorialNote.get(lang)))
                val identity = novenaCounterIdentity(n.id,lang,d.dayNumber,raw,expected)
                assertTrue(key, identities.add(identity))
                for (count in 0..3) assertArrayEquals(key,intArrayOf(count),restoreNovenaCounts(listOf(identity,count.toString()),identity,expected))
                for (bad in listOf("-1","4","1.5")) assertNull(key,restoreNovenaCounts(listOf(identity,bad),identity,expected))
                assertNull(key,restoreNovenaCounts(listOf(identity,"2"),novenaCounterIdentity(n.id,lang,d.dayNumber+1,raw,expected),expected))
                fun rejects(v: List<String>) {
                    val changed = v.joinToString("\n\n")
                    assertTrue(key,novenaCountBlocks(n.id,lang,v).isEmpty())
                    assertEquals(key,changed,novenaNarrationText(n.id,lang,changed))
                }
                rejects(p.toMutableList().apply { set(0,p[0]+"?") })
                rejects(p.toMutableList().apply { set(lastIndex,last()+"?") })
                rejects(p+p.last())
                rejects(p.dropLast(1)+formulas+p.last())
                for (other in AppLanguage.entries.filter { it != lang }) {
                    assertTrue(key,novenaCountBlocks(n.id,other,p).isEmpty())
                    assertEquals(key,raw,novenaNarrationText(n.id,other,raw))
                }
                assertTrue(key,novenaCountBlocks("unreviewed",lang,p).isEmpty())
            }
            println("DIVINE_CHILD_RITUAL,272.json,${n.id},${lang.code},9,new_explicit")
        }
    }
}
