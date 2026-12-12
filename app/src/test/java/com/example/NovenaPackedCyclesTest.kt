package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.*
import org.junit.Assert.*
import org.junit.Test

class NovenaPackedCyclesTest {
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
    private fun parts(text: String) = text.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)

    // Independent list of the reviewed catalog pairs. The tests check the
    // actual catalog, counter and audio rather than just reading the rule map.
    private val all = AppLanguage.entries.toList()
    private val enPt = listOf(AppLanguage.EN, AppLanguage.PT)
    private val es = listOf(AppLanguage.ES)
    private val cases = mapOf(
        "novena-a-san-andres-apostol" to all,
        "novena-a-san-cayetano" to enPt,
        "novena-a-san-charbel" to all,
        "novena-a-san-jose-de-cupertino" to enPt,
        "novena-a-san-jose" to es,
        "novena-a-san-josemaria-escriva" to all,
        "novena-a-san-juan-de-la-cruz" to enPt,
        "novena-a-san-juan-maria-vianney" to all,
        "novena-a-san-nicolas" to all,
        "novena-a-santa-catalina-drexel" to all,
        "novena-a-santa-cecilia" to es,
        "novena-a-santa-gema-galgani" to all,
        "novena-a-santa-josefina-bakhita" to all,
        "novena-al-angel-de-la-guarda" to all,
        "novena-de-la-gracia-a-san-francisco-javier" to es
    )

    private fun anchor(id: String, lang: AppLanguage): String {
        val comma = when (lang) {
            AppLanguage.ES -> "Padre nuestro, Dios te salve, María, Gloria al Padre."
            AppLanguage.EN -> "Our Father, Hail Mary, Glory Be."
            AppLanguage.PT -> "Pai-Nosso, Ave-Maria, Glória ao Pai."
        }
        return when (id) {
            "novena-a-san-jose" -> "Padrenuestro, Avemaría y Gloria."
            "novena-a-san-josemaria-escriva" -> comma
            "novena-a-san-nicolas" -> if (lang == AppLanguage.EN) "Our Father, Hail Mary, Glory be to the Father." else comma
            "novena-a-santa-cecilia" -> "Concluir con un Padrenuestro, Avemaría y Gloria."
            "novena-de-la-gracia-a-san-francisco-javier" -> "Un Padrenuestro, Avemaría y Gloria."
            else -> when (lang) {
                AppLanguage.ES -> "Padre nuestro.\n Dios te salve, María.\n Gloria al Padre."
                AppLanguage.EN -> "Our Father\n Hail Mary\n Glory Be"
                AppLanguage.PT -> "Pai-Nosso.\n Ave-Maria.\n Glória ao Pai."
            }
        }
    }

    @Test fun allReviewedPackedCyclesExpandOnceInPlaceAndBindSavedCounts() {
        assertEquals(15, cases.size)
        assertEquals(36, cases.values.sumOf { it.size })
        var checked = 0
        val fingerprints = mutableSetOf<String>()
        for ((id, languages) in cases) {
            val n = catalog.preload(id)
            assertEquals((1..9).toList(), n.days.map { it.dayNumber })
            for (lang in languages) {
                val identities = mutableSetOf<String>()
                val formulas = listOf(CommonPrayer.OUR_FATHER, CommonPrayer.HAIL_MARY, CommonPrayer.GLORY_BE)
                    .map { commonPrayerText(it, lang) }
                val names = when (lang) {
                    AppLanguage.ES -> listOf("Padre nuestro", "Avemaría", "Gloria")
                    AppLanguage.EN -> listOf("Our Father", "Hail Mary", "Glory Be")
                    AppLanguage.PT -> listOf("Pai-Nosso", "Ave-Maria", "Glória")
                }
                for (d in n.days) {
                    val key = "$id " + lang.code + " D" + d.dayNumber
                    val raw = d.prayer.get(lang)
                    assertEquals(key, raw, d.meditation.get(lang))
                    val p = parts(raw)
                    val label = anchor(id, lang)
                    val at = p.indices.single { p[it] == label }
                    assertEquals(key, p.take(2), p.takeLast(2))
                    assertTrue(key, formulas.none { it in p })
                    assertEquals(key, at, reviewedPackedCycleParagraph(id, lang, p))
                    val blocks = novenaCountBlocks(id, lang, p)
                    assertEquals(key, listOf(NovenaCountBlock(at, names)), blocks)
                    val spoken = parts(novenaNarrationText(id, lang, raw))
                    val expected = if (id == "novena-a-san-josemaria-escriva") {
                        assertEquals(ReviewedEditorialRitual(8, null), reviewedEditorialRitual(id, lang, p))
                        p.take(8) + p.subList(9, at) + formulas + p.drop(at + 1)
                    } else p.take(at) + formulas + p.drop(at + 1)
                    assertEquals(key, expected, spoken)
                    formulas.forEach { assertEquals(key, 1, spoken.count { s -> s == it }) }
                    if (d.editorialNote.get(lang).isNotBlank()) assertFalse(key, spoken.contains(d.editorialNote.get(lang)))
                    val identity = novenaCounterIdentity(id, lang, d.dayNumber, raw, blocks)
                    assertTrue(key, identities.add(identity))
                    assertArrayEquals(key, intArrayOf(2), restoreNovenaCounts(listOf(identity, "2"), identity, blocks))
                    assertNull(key, restoreNovenaCounts(listOf(identity, "4"), identity, blocks))
                    val differentDay = novenaCounterIdentity(id, lang, d.dayNumber + 1, raw, blocks)
                    assertNull(key, restoreNovenaCounts(listOf(identity, "2"), differentDay, blocks))
                    val changes = listOf(
                        p.toMutableList().apply { set(at, label + "?") },
                        p.toMutableList().apply { set(2, p[2] + "?") },
                        p.toMutableList().apply { add(at, formulas.first()) },
                        p.toMutableList().apply { add(at + 1, label) },
                        p.toMutableList().apply { removeAt(at); add(at - 1, label) }
                    )
                    for (changed in changes) {
                        assertNull(key, reviewedPackedCycleParagraph(id, lang, changed))
                        val rejected = novenaCountBlocks(id, lang, changed)
                        assertTrue(key, rejected.isEmpty())
                        val changedText = changed.joinToString("\n\n")
                        assertEquals(key, changedText, novenaNarrationText(id, lang, changedText))
                        val changedIdentity = novenaCounterIdentity(id, lang, d.dayNumber, changedText, rejected)
                        assertNull(key, restoreNovenaCounts(listOf(identity, "2"), changedIdentity, rejected))
                    }
                    assertNull(key, reviewedPackedCycleParagraph("unreviewed", lang, p))
                    fingerprints.add(reviewedBodyFingerprint(p))
                    checked++
                }
                println("PACKED_CYCLE,$id," + lang.code + ",9")
            }
        }
        assertEquals(324, checked)
        assertEquals(268, fingerprints.size)
    }
}
