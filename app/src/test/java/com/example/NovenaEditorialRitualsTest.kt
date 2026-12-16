package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.*
import org.junit.Assert.*
import org.junit.Test

class NovenaEditorialRitualsTest {
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
    private fun parts(text: String) = text.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)

    @Test fun chiquinquiraPreservesAttributionInReaderAndDevelopsOnlyThreeHailMarys() {
        val n = catalog.preload("novena-a-nuestra-senora-de-chiquinquira")
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        val positions = listOf(18,17,19,15,17,17,17,16,19)
        for (lang in AppLanguage.entries) {
            val identities = mutableSetOf<String>()
            val formula = commonPrayerText(CommonPrayer.HAIL_MARY, lang)
            val name = when (lang) {
                AppLanguage.ES -> "Avemaría"
                AppLanguage.EN -> "Hail Mary"
                AppLanguage.PT -> "Ave-Maria"
            }
            for (d in n.days) {
                val key = lang.code + " D" + d.dayNumber
                val raw = d.prayer.get(lang)
                val p = parts(raw)
                val at = positions[d.dayNumber - 1]
                val attribution = when (lang) {
                    AppLanguage.ES -> if (d.dayNumber == 9) "Beato Juan Pablo II, México, 1979." else "De la Oración y Homilía del Beato Juan Pablo II, Chiquinquirá julio de 1986."
                    AppLanguage.EN -> if (d.dayNumber == 9) "Blessed John Paul II, Mexico, 1979." else "From the Prayer and Homily of Blessed John Paul II, Chiquinquirá, July 1986."
                    AppLanguage.PT -> if (d.dayNumber == 9) "Beato João Paulo II, México, 1979." else "Da Oração e Homilia do Beato João Paulo II, Chiquinquirá, julho de 1986."
                }
                val directive = when (lang) {
                    AppLanguage.ES -> "Luego procede al rezo de los Misterios Gozos. Se concluye con la oración final."
                    AppLanguage.EN -> "Then proceed to the recitation of the “Misterios Gozos.” Conclude with the final prayer."
                    AppLanguage.PT -> "Em seguida, passa-se à recitação dos “Misterios Gozos”. Conclui-se com a oração final."
                }
                assertEquals(key, attribution, p[13])
                assertTrue(key, p[at].endsWith(directive))
                assertTrue(key, d.meditation.get(lang).isBlank())
                assertTrue(key, d.intentionGuidance.get(lang).isBlank())
                assertEquals(key, ReviewedEditorialRitual(13, at), reviewedEditorialRitual(n.id, lang, p))
                assertFalse(key, p.contains(formula))
                val blocks = novenaCountBlocks(n.id, lang, p)
                assertEquals(key, listOf(NovenaCountBlock(at, List(3) { name })), blocks)
                val expected = p.take(13) + p.subList(14, at) + List(3) { formula } + directive + p.drop(at + 1)
                val spoken = parts(novenaNarrationText(n.id, lang, raw))
                assertEquals(key, expected, spoken)
                assertEquals(key, 3, spoken.count { it == formula })
                assertFalse(key, spoken.contains(attribution))
                if (d.editorialNote.get(lang).isNotBlank()) assertFalse(key, spoken.contains(d.editorialNote.get(lang)))
                val identity = novenaCounterIdentity(n.id, lang, d.dayNumber, raw, blocks)
                assertTrue(key, identities.add(identity))
                assertArrayEquals(key, intArrayOf(3), restoreNovenaCounts(listOf(identity, "3"), identity, blocks))
                assertNull(key, restoreNovenaCounts(listOf(identity, "4"), identity, blocks))
                assertNull(key, restoreNovenaCounts(listOf(identity, "-1"), identity, blocks))
                assertNull(key, restoreNovenaCounts(listOf(identity, "1", "2"), identity, blocks))
                assertNull(key, restoreNovenaCounts(listOf(identity, "2"),
                    novenaCounterIdentity(n.id, lang, d.dayNumber+1, raw, blocks), blocks))
                for (changed in listOf(
                    p.toMutableList().apply { set(13, attribution + "?") },
                    p.toMutableList().apply { set(at, p[at] + "?") },
                    p.toMutableList().apply { add(at, formula) },
                    p.toMutableList().apply { add(13, attribution) },
                    p.toMutableList().apply { set(14, p[14] + "?") }
                )) {
                    assertNull(key, reviewedEditorialRitual(n.id, lang, changed))
                    assertTrue(key, novenaCountBlocks(n.id, lang, changed).isEmpty())
                    val text = changed.joinToString("\n\n")
                    assertEquals(key, text, novenaNarrationText(n.id, lang, text))
                }
                for (other in AppLanguage.entries.filter { it != lang }) {
                    assertNull(key, reviewedEditorialRitual(n.id, other, p))
                    assertEquals(key, raw, novenaNarrationText(n.id, other, raw))
                }
                assertNull(key, reviewedEditorialRitual("unreviewed", lang, p))
                assertEquals(key, raw, novenaNarrationText("unreviewed", lang, raw))
            }
            println("EXPLICIT_HAIL_RITUAL," + n.id + "," + lang.code + ",9")
        }
    }

    @Test fun escrivaAttributionIsRemovedOnlyForReviewedBodies() {
        val n = catalog.preload("novena-a-san-josemaria-escriva")
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        for (lang in AppLanguage.entries) {
            for (d in n.days) {
                val raw = d.prayer.get(lang)
                val p = parts(raw)
                assertEquals(ReviewedEditorialRitual(8, null), reviewedEditorialRitual(n.id, lang, p))
                val at = reviewedPackedCycleParagraph(n.id, lang, p)!!
                val formulas = listOf(CommonPrayer.OUR_FATHER, CommonPrayer.HAIL_MARY, CommonPrayer.GLORY_BE)
                    .map { commonPrayerText(it, lang) }
                assertEquals(p.take(8) + p.subList(9, at) + formulas + p.drop(at+1),
                    parts(novenaNarrationText(n.id, lang, raw)))
                assertEquals(raw, d.meditation.get(lang))
                val changed = p.toMutableList().apply { set(8, p[8] + "?") }
                assertNull(reviewedEditorialRitual(n.id, lang, changed))
                assertEquals(changed.joinToString("\n\n"), novenaNarrationText(n.id, lang, changed.joinToString("\n\n")))
            }
            println("EDITORIAL_ATTRIBUTION," + n.id + "," + lang.code + ",9")
        }
    }
}
