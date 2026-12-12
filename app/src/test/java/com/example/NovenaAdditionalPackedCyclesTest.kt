package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.*
import org.junit.Assert.*
import org.junit.Test

// Exact former-family expectations; current bodies are covered separately.
class NovenaAdditionalPackedCyclesTest {
    private val catalog = historicalR2Catalog(javaClass.classLoader!!)
    private fun parts(text: String) = text.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)
    private val all = AppLanguage.entries.toList()
    private val cases = mapOf(
        "novena-a-la-virgen-de-guadalupe" to listOf(AppLanguage.EN, AppLanguage.PT),
        "novena-a-santa-rita" to listOf(AppLanguage.PT),
        "novena-por-las-elecciones" to all,
        "novena-a-santa-eduviges" to all
    )

    private fun anchor(id: String, lang: AppLanguage): String = when (id) {
        "novena-a-santa-rita" -> "Reza-se 1 Pai Nosso; 1 Ave-Maria e 1 Glória ao Pai."
        "novena-a-santa-eduviges" -> when (lang) {
            AppLanguage.ES -> "Se reza: 1 Padre Nuestro; 1 Avemaría y 1 Gloria al Padre."
            AppLanguage.EN -> "One Our Father, one Hail Mary and one Glory Be are said."
            AppLanguage.PT -> "Reza-se: 1 Pai Nosso; 1 Ave-Maria e 1 Glória ao Pai."
        }
        else -> when (lang) {
            AppLanguage.ES -> "Padre nuestro.\n Dios te salve, María.\n Gloria al Padre."
            AppLanguage.EN -> "Our Father\n Hail Mary\n Glory Be"
            AppLanguage.PT -> "Pai-Nosso.\n Ave-Maria.\n Glória ao Pai."
        }
    }

    @Test fun reviewedAdditionalRubricsPreserveAllOtherParagraphsAndBindCounts() {
        var checked = 0
        val fingerprints = mutableSetOf<String>()
        for ((id, languages) in cases) {
            val n = catalog.preload(id)
            assertEquals((1..9).toList(), n.days.map { it.dayNumber })
            for (lang in languages) {
                val formulas = listOf(CommonPrayer.OUR_FATHER, CommonPrayer.HAIL_MARY, CommonPrayer.GLORY_BE)
                    .map { commonPrayerText(it, lang) }
                val names = when (lang) {
                    AppLanguage.ES -> listOf("Padre nuestro", "Avemaría", "Gloria")
                    AppLanguage.EN -> listOf("Our Father", "Hail Mary", "Glory Be")
                    AppLanguage.PT -> listOf("Pai-Nosso", "Ave-Maria", "Glória")
                }
                val identities = mutableSetOf<String>()
                for (d in n.days) {
                    val key = "$id " + lang.code + " D" + d.dayNumber
                    val raw = d.prayer.get(lang)
                    val p = parts(raw)
                    val label = anchor(id, lang)
                    val at = p.indices.single { p[it] == label }
                    if (id == "novena-a-santa-eduviges") {
                        assertTrue(key, d.meditation.get(lang).isEmpty())
                        assertEquals(key, p.lastIndex - 1, at)
                        assertEquals(key, when (lang) {
                            AppLanguage.ES -> "¡Santa Eduviges, ruega por nosotros!"
                            AppLanguage.EN -> "Saint Hedwig, pray for us!"
                            AppLanguage.PT -> "Santa Edwiges, rogai por nós!"
                        }, p.last())
                    } else {
                        assertEquals(key, raw, d.meditation.get(lang))
                        assertEquals(key, p.take(2), p.takeLast(2))
                    }
                    assertTrue(key, formulas.none { it in p })
                    assertNull(key, reviewedPackedCycleParagraph(id, lang, p))
                    assertEquals(key, at, reviewedAdditionalPackedCycleParagraph(id, lang, p))
                    val blocks = novenaCountBlocks(id, lang, p)
                    assertEquals(key, listOf(NovenaCountBlock(at, names)), blocks)
                    val spoken = parts(novenaNarrationText(id, lang, raw))
                    assertEquals(key, p.take(at) + formulas + p.drop(at + 1), spoken)
                    formulas.forEach { assertEquals(key, 1, spoken.count { s -> s == it }) }
                    if (d.editorialNote.get(lang).isNotBlank()) assertFalse(key, spoken.contains(d.editorialNote.get(lang)))
                    val identity = novenaCounterIdentity(id, lang, d.dayNumber, raw, blocks)
                    assertTrue(key, identities.add(identity))
                    assertArrayEquals(key, intArrayOf(2), restoreNovenaCounts(listOf(identity, "2"), identity, blocks))
                    assertNull(key, restoreNovenaCounts(listOf(identity, "4"), identity, blocks))
                    assertNull(key, restoreNovenaCounts(listOf(identity, "2", "0"), identity, blocks))
                    assertNull(key, restoreNovenaCounts(listOf(identity, "2"),
                        novenaCounterIdentity(id, lang, d.dayNumber + 1, raw, blocks), blocks))
                    for (other in AppLanguage.entries.filter { it != lang }) {
                        assertNull(key, reviewedAdditionalPackedCycleParagraph(id, other, p))
                    }
                    val changes = listOf(
                        p.toMutableList().apply { set(at, label + "?") },
                        p.toMutableList().apply { set(0, p[0] + "?") },
                        p.toMutableList().apply { add(at, formulas.first()) },
                        p.toMutableList().apply { add(at + 1, label) },
                        p.toMutableList().apply { removeAt(at); add(at - 1, label) }
                    )
                    for (changed in changes) {
                        assertNull(key, reviewedAdditionalPackedCycleParagraph(id, lang, changed))
                        val rejected = novenaCountBlocks(id, lang, changed)
                        assertTrue(key, rejected.isEmpty())
                        val changedText = changed.joinToString("\n\n")
                        assertEquals(key, changedText, novenaNarrationText(id, lang, changedText))
                        assertNull(key, restoreNovenaCounts(listOf(identity, "2"),
                            novenaCounterIdentity(id, lang, d.dayNumber, changedText, rejected), rejected))
                    }
                    assertNull(key, reviewedAdditionalPackedCycleParagraph("unreviewed", lang, p))
                    assertTrue(key, novenaCountBlocks("unreviewed", lang, p).isEmpty())
                    assertEquals(key, raw, novenaNarrationText("unreviewed", lang, raw))
                    fingerprints.add(reviewedBodyFingerprint(p))
                    checked++
                }
                println("ADDITIONAL_PACKED_CYCLE,$id," + lang.code + ",9")
            }
        }
        assertEquals(81, checked)
        assertEquals(81, fingerprints.size)
    }
}
