package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.*
import org.junit.Assert.*
import org.junit.Test

class NovenaFivePrayerCyclesTest {
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
    private fun parts(raw: String) = raw.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)
    private data class Case(val file: String, val id: String, val start: Int)
    private val cases = listOf(
        Case("117.json", "novena-a-san-maximiliano-kolbe", 9),
        Case("172.json", "novena-a-santa-juana-de-arco", 8),
        Case("241.json", "novena-por-el-respeto-a-la-vida", 7)
    )

    @Test fun completeFivePrayerCyclesPreserveEveryOtherParagraphAndRejectChangedBodies() {
        var checked = 0
        for (c in cases) for (lang in AppLanguage.entries) {
            val n = catalog.preload(c.id)
            assertEquals((1..9).toList(), n.days.map { it.dayNumber })
            val labels = when (lang) {
                AppLanguage.ES -> listOf("Padre nuestro.", "Dios te salve, María. (3 veces)", "Gloria al Padre.")
                AppLanguage.EN -> listOf("Our Father", if (c.start == 7) "3 Hail Marys" else "Hail Mary x3",
                    if (c.start == 8) "Glory be" else "Glory Be")
                AppLanguage.PT -> listOf("Pai-Nosso.", if (c.start == 9) "Ave-Maria (3 vezes)." else "Ave-Maria. (3 vezes)", "Glória ao Pai.")
            }
            val names = when (lang) {
                AppLanguage.ES -> listOf("Padre nuestro", "Avemaría", "Gloria")
                AppLanguage.EN -> listOf("Our Father", "Hail Mary", "Glory Be")
                AppLanguage.PT -> listOf("Pai-Nosso", "Ave-Maria", "Glória")
            }
            val formulas = listOf(CommonPrayer.OUR_FATHER, CommonPrayer.HAIL_MARY, CommonPrayer.GLORY_BE)
                .map { commonPrayerText(it, lang) }
            val sequence = listOf(formulas[0], formulas[1], formulas[1], formulas[1], formulas[2])
            val steps = listOf(names[0], names[1], names[1], names[1], names[2])
            val identities = mutableSetOf<String>()
            for (day in n.days) {
                val raw = day.prayer.get(lang)
                val p = parts(raw)
                val i = c.start
                val key = c.file + " " + lang + " D" + day.dayNumber
                assertEquals(key, raw, day.meditation.get(lang))
                assertEquals(key, i + 5, p.size)
                assertEquals(key, labels, p.subList(i, i + 3))
                assertTrue(key, formulas.none { it in p })
                val blocks = novenaCountBlocks(c.id, lang, p)
                assertEquals(key, listOf(NovenaCountBlock(i + 2, steps)), blocks)
                val audio = parts(novenaNarrationText(c.id, lang, raw))
                assertEquals(key, p.take(i) + sequence + p.drop(i + 3), audio)
                assertEquals(key, listOf(1, 3, 1), formulas.map { f -> audio.count { it == f } })
                val identity = novenaCounterIdentity(c.id, lang, day.dayNumber, raw, blocks)
                assertTrue(key, identities.add(identity))
                for (count in 0..5) assertArrayEquals(intArrayOf(count), restoreNovenaCounts(listOf(identity, count.toString()), identity, blocks))
                assertNull(restoreNovenaCounts(listOf(identity, "6"), identity, blocks))
                assertNull(restoreNovenaCounts(listOf(identity, "-1"), identity, blocks))
                assertNull(restoreNovenaCounts(listOf(identity, "2", "1"), identity, blocks))
                val old = listOf(NovenaCountBlock(i + 1, List(3) { names[1] }))
                val oldIdentity = novenaCounterIdentity(c.id, lang, day.dayNumber, raw, old)
                assertNull(restoreNovenaCounts(listOf(oldIdentity, "2"), identity, blocks))
                assertNull(restoreNovenaCounts(listOf(identity, "2"),
                    novenaCounterIdentity(c.id, lang, day.dayNumber + 1, raw, blocks), blocks))
                val variants = listOf(
                    p.toMutableList().apply { this[2] += "!" },
                    p.toMutableList().apply { add(i, labels.first()) },
                    p.toMutableList().apply { this[i] = formulas[0] },
                    p.toMutableList().apply { add(i + 3, formulas[2]) },
                    p.toMutableList().apply { removeAt(i + 2) }
                )
                for (changed in variants) {
                    val altered = changed.joinToString("\n\n")
                    assertTrue(key, novenaCountBlocks(c.id, lang, changed).isEmpty())
                    assertEquals(key, altered, novenaNarrationText(c.id, lang, altered))
                }
                val other = AppLanguage.entries.first { it != lang }
                assertTrue(key, novenaCountBlocks(c.id, other, p).isEmpty())
                for (different in cases.filter { it.id != c.id }) {
                    assertTrue(key, novenaCountBlocks(different.id, lang, p).isEmpty())
                }
                checked++
            }
            println(listOf("FIVE_PRAYER_CYCLE", c.file, c.id, lang.code, "9", "expanded_legacy_cycle").joinToString(","))
        }
        assertEquals(81, checked)
    }
}
