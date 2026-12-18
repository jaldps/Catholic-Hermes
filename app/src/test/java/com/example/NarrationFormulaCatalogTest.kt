package com.example

import com.example.data.audio.NarrationFormula
import com.example.data.audio.NarrationRole
import com.example.data.audio.PiperTtsService
import com.example.data.models.AppLanguage
import com.example.data.models.RosaryMysteryType
import com.example.data.repository.PrayerAndNovenaData
import com.example.ui.screens.CommonPrayer
import com.example.ui.screens.NarrationFormulaCatalog
import com.example.ui.screens.Said
import com.example.ui.screens.buildMercyGuide
import com.example.ui.screens.buildRosaryGuide
import com.example.ui.screens.commonPrayerText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The formulas the generated-audio cache may keep (performance plan, F1B), checked against
 * the guides the Rosary screen reads: every half is the exact text spoken there, every
 * repetition is recognised, and nothing else is. Pure JVM.
 */
class NarrationFormulaCatalogTest {
    private val creed = Said("Creo", "Amén.")

    private fun mysteries(type: RosaryMysteryType) = PrayerAndNovenaData.run {
        when (type) {
            RosaryMysteryType.JOYFUL -> joyfulMysteries
            RosaryMysteryType.SORROWFUL -> sorrowfulMysteries
            RosaryMysteryType.GLORIOUS -> gloriousMysteries
            RosaryMysteryType.LUMINOUS -> luminousMysteries
        }
    }

    @Test fun stableIds() {
        assertEquals(
            listOf("common.our_father", "common.hail_mary", "common.glory_be", "mercy.eternal_father", "mercy.sorrowful_passion", "mercy.holy_god"),
            NarrationFormula.entries.map { it.id }
        )
    }

    @Test fun everyFormulaIsListedInEveryLanguageWithinThePiperLimit() {
        for (lang in AppLanguage.entries) {
            assertEquals("$lang", NarrationFormula.entries.toSet(), NarrationFormulaCatalog.forLanguage(lang).keys)
            NarrationFormula.entries.forEach { formula ->
                NarrationRole.entries.forEach { role ->
                    val text = NarrationFormulaCatalog.text(formula, role, lang)
                    assertNotNull("$lang $formula $role", text)
                    assertTrue("$lang $formula $role", text!!.isNotBlank() && text.length <= PiperTtsService.MAX_TEXT)
                }
            }
        }
    }

    @Test fun theRosaryFormulasAreTheExactCommonPrayerTexts() {
        val pairs = mapOf(
            NarrationFormula.OUR_FATHER to CommonPrayer.OUR_FATHER,
            NarrationFormula.HAIL_MARY to CommonPrayer.HAIL_MARY,
            NarrationFormula.GLORY_BE to CommonPrayer.GLORY_BE
        )
        for (lang in AppLanguage.entries) pairs.forEach { (formula, prayer) ->
            val said = NarrationFormulaCatalog.halves(formula, lang)!!
            assertEquals("$lang $formula", commonPrayerText(prayer, lang), "${said.leader} ${said.response}")
        }
        // Punctuation and accents are kept as spoken, never normalised.
        val ave = NarrationFormulaCatalog.halves(NarrationFormula.HAIL_MARY, AppLanguage.ES)!!
        assertTrue(ave.leader.startsWith("Dios te salve, María,"))
        assertTrue(ave.response.endsWith("Amén."))
        assertTrue(NarrationFormulaCatalog.halves(NarrationFormula.HAIL_MARY, AppLanguage.PT)!!.response.endsWith("Amém."))
    }

    @Test fun aFullRosaryIsRecognisedStepByStepAndNothingElseIs() {
        for (lang in AppLanguage.entries) for (type in RosaryMysteryType.entries) {
            val steps = buildRosaryGuide(mysteries(type), creed, lang).steps
            val matched = steps.associateWith { NarrationFormulaCatalog.match(it.leader, it.response, lang) }
            val counts = matched.values.filterNotNull().groupingBy { it }.eachCount()
            assertEquals(
                "$lang $type",
                mapOf(NarrationFormula.OUR_FATHER to 6, NarrationFormula.HAIL_MARY to 53, NarrationFormula.GLORY_BE to 6),
                counts
            )
            // Sign of the Cross, Creed, announcements, Fatima, Hail Holy Queen, litany, collect: never.
            matched.filterValues { it == null }.keys.forEach { step ->
                NarrationFormula.entries.forEach { formula ->
                    val said = NarrationFormulaCatalog.halves(formula, lang)!!
                    assertTrue("${step.name}", !(said.leader == step.leader && said.response == step.response))
                }
            }
        }
    }

    @Test fun theDivineMercyChapletIsRecognisedStepByStep() {
        for (lang in AppLanguage.entries) {
            val opening = PrayerAndNovenaData.divineMercySequence.firstOrNull { it.stepIndex == 1 }
                ?.let { Said(it.leaderText.get(lang), it.responseText.get(lang)) }
            val steps = buildMercyGuide(creed, opening, lang).steps
            val counts = steps.mapNotNull { NarrationFormulaCatalog.match(it.leader, it.response, lang) }.groupingBy { it }.eachCount()
            assertEquals(
                "$lang",
                mapOf(
                    NarrationFormula.OUR_FATHER to 1, NarrationFormula.HAIL_MARY to 1,
                    NarrationFormula.MERCY_ETERNAL_FATHER to 5, NarrationFormula.MERCY_SORROWFUL_PASSION to 50,
                    NarrationFormula.MERCY_HOLY_GOD to 3
                ),
                counts
            )
        }
    }

    @Test fun aChangedOrExtendedHalfIsNotAFormula() {
        val ave = NarrationFormulaCatalog.halves(NarrationFormula.HAIL_MARY, AppLanguage.ES)!!
        assertNull(NarrationFormulaCatalog.match(ave.leader, ave.response + " Por Ana, mi intención.", AppLanguage.ES))
        assertNull(NarrationFormulaCatalog.match(ave.leader.trim() + " ", ave.response, AppLanguage.ES))
        assertNull(NarrationFormulaCatalog.match(ave.leader, ave.response, AppLanguage.EN))
        assertNull(NarrationFormulaCatalog.match(ave.leader, "", AppLanguage.ES))
    }
}
