package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.*
import org.junit.Assert.*
import org.junit.Test

class NovenaCountedRubricsTest {
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
    private fun parts(text: String) = text.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)
    private data class Case(val id: String, val lang: AppLanguage, val at: Int, val anchor: String, val prayers: List<CommonPrayer>)
    @Test fun sixReviewedRubricsExpandInPlaceAndRejectAlteredBodies() {
        val hail = List(3) { CommonPrayer.HAIL_MARY }
        val cycle = listOf(CommonPrayer.OUR_FATHER, CommonPrayer.HAIL_MARY, CommonPrayer.GLORY_BE)
        val cases = listOf(
            Case("novena-a-la-inmaculada-concepcion", AppLanguage.PT, 14, "Rezar três Ave-Marias.", hail),
            Case("novena-a-la-virgen-de-los-dolores", AppLanguage.ES, 12, "Rezar tres avemarías.", hail),
            Case("novena-a-nuestra-senora-de-las-gracias", AppLanguage.PT, 7, "Rezar três Ave-Marias.", hail),
            Case("novena-a-san-rafael-arcangel", AppLanguage.ES, 8, "Aquí se rezan tres Padre nuestros y tres Ave Marías.", List(3) { CommonPrayer.OUR_FATHER } + hail),
            Case("novena-a-santa-teresa-de-avila", AppLanguage.EN, 4, "Say one Our Father, Hail Mary and Glory be.", cycle),
            Case("novena-a-santa-teresa-de-avila", AppLanguage.PT, 4, "Reze um Pai-Nosso, uma Ave-Maria e um Glória ao Pai.", cycle)
        )
        var checked = 0
        for (c in cases) {
            val n = catalog.preload(c.id)
            assertEquals((1..9).toList(), n.days.map { it.dayNumber })
            val names = c.prayers.map { prayer ->
                when (prayer) {
                    CommonPrayer.OUR_FATHER -> when(c.lang) { AppLanguage.ES -> "Padre nuestro"; AppLanguage.EN -> "Our Father"; AppLanguage.PT -> "Pai-Nosso" }
                    CommonPrayer.HAIL_MARY -> when(c.lang) { AppLanguage.ES -> "Avemaría"; AppLanguage.EN -> "Hail Mary"; AppLanguage.PT -> "Ave-Maria" }
                    CommonPrayer.GLORY_BE -> when(c.lang) { AppLanguage.ES -> "Gloria"; AppLanguage.EN -> "Glory Be"; AppLanguage.PT -> "Glória" }
                    else -> error("Unexpected prayer")
                }
            }
            val formulas = c.prayers.map { commonPrayerText(it, c.lang) }
            val identities = mutableSetOf<String>()
            for (d in n.days) {
                val key = c.id + " " + c.lang + " D" + d.dayNumber
                val raw = d.prayer.get(c.lang)
                val p = parts(raw)
                assertEquals(key, raw, d.meditation.get(c.lang))
                assertEquals(key, c.at, p.indices.single { p[it] == c.anchor })
                assertTrue(key, formulas.none { it in p })
                val blocks = novenaCountBlocks(c.id, c.lang, p)
                assertEquals(key, listOf(NovenaCountBlock(c.at, names)), blocks)
                val audio = parts(novenaNarrationText(c.id, c.lang, raw))
                assertEquals(key, p.take(c.at) + formulas + p.drop(c.at+1), audio)
                for (f in formulas.distinct()) assertEquals(key, formulas.count { it == f }, audio.count { it == f })
                if (d.editorialNote.get(c.lang).isNotBlank()) assertFalse(key, audio.contains(d.editorialNote.get(c.lang)))
                val identity = novenaCounterIdentity(c.id, c.lang, d.dayNumber, raw, blocks)
                assertTrue(key, identities.add(identity))
                assertArrayEquals(key, intArrayOf(names.size), restoreNovenaCounts(listOf(identity, names.size.toString()), identity, blocks))
                assertNull(key, restoreNovenaCounts(listOf(identity, (names.size+1).toString()), identity, blocks))
                assertNull(key, restoreNovenaCounts(listOf(identity, "2", "0"), identity, blocks))
                assertNull(key, restoreNovenaCounts(listOf(identity, "2"), novenaCounterIdentity(c.id, c.lang, d.dayNumber+1, raw, blocks), blocks))
                val altered = listOf(
                    p.toMutableList().apply { set(c.at, c.anchor+"?") },
                    p.toMutableList().apply { set(0, p[0]+"?") },
                    p.toMutableList().apply { add(c.at, formulas.first()) },
                    p.toMutableList().apply { add(c.at, c.anchor) },
                    p.toMutableList().apply { removeAt(c.at); add(c.at-1,c.anchor) }
                )
                for (changed in altered) {
                    assertTrue(key, novenaCountBlocks(c.id, c.lang, changed).isEmpty())
                    val text = changed.joinToString("\n\n")
                    assertEquals(key, text, novenaNarrationText(c.id, c.lang, text))
                }
                assertTrue(key, novenaCountBlocks("unreviewed", c.lang, p).isEmpty())
                assertEquals(key, raw, novenaNarrationText("unreviewed", c.lang, raw))
                for (other in AppLanguage.entries.filter { it != c.lang }) {
                    assertTrue(key, novenaCountBlocks(c.id, other, p).isEmpty())
                    assertEquals(key, raw, novenaNarrationText(c.id, other, raw))
                }
                checked++
            }
            println("COUNTED_RUBRIC," + c.id + "," + c.lang.code + ",9")
        }
        assertEquals(54, checked)
    }
    @Test fun unresolvedSharedQuantifierDoesNotGenerateUnattestedOrder() {
        for (id in listOf("novena-a-san-ignacio-de-loyola", "novena-a-san-juan-de-la-cruz")) {
            val n = catalog.preload(id)
            assertEquals(9, n.days.size)
            for (d in n.days) {
                assertTrue(d.prayer.es.contains("tres Padrenuestros y Avemarías"))
                assertTrue(novenaCountBlocks(id, AppLanguage.ES, parts(d.prayer.es)).isEmpty())
                assertEquals(d.prayer.es, novenaNarrationText(id, AppLanguage.ES, d.prayer.es))
            }
        }
    }
}
