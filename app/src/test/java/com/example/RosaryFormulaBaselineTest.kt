package com.example

import com.example.data.audio.PiperTtsService
import com.example.data.models.AppLanguage
import com.example.data.models.RosaryMysteryType
import com.example.data.repository.PrayerAndNovenaData
import com.example.ui.screens.CommonPrayer
import com.example.ui.screens.Said
import com.example.ui.screens.buildRosaryGuide
import com.example.ui.screens.commonPrayerText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The quantitative case of the generated-audio cache (performance plan, F1B), counted
 * on the app's own Rosary: five mysteries, three opening Hail Marys, a full pass with
 * no skips, dialogue with both halves voiced. Pure JVM, no engine.
 */
class RosaryFormulaBaselineTest {
    private val creed = Said("Creo", "Amén.")

    private fun mysteries(type: RosaryMysteryType) = PrayerAndNovenaData.run {
        when (type) {
            RosaryMysteryType.JOYFUL -> joyfulMysteries
            RosaryMysteryType.SORROWFUL -> sorrowfulMysteries
            RosaryMysteryType.GLORIOUS -> gloriousMysteries
            RosaryMysteryType.LUMINOUS -> luminousMysteries
        }
    }

    private val lengths = mutableListOf<String>()

    @Test fun aFullRosaryRepeatsSixHalvesOfThreeFormulasThatFitThePiperLimit() {
        for (lang in AppLanguage.entries) for (type in RosaryMysteryType.entries) {
            val steps = buildRosaryGuide(mysteries(type), creed, lang).steps
            // A step is one of the three formulas when its two halves are exactly that prayer.
            val formula = steps.associateWith { s ->
                CommonPrayer.entries.firstOrNull { "${s.leader} ${s.response}" == commonPrayerText(it, lang) }
            }
            val repetitions = CommonPrayer.entries.associateWith { p -> formula.values.count { it == p } }
            assertEquals("$lang $type", mapOf(CommonPrayer.HAIL_MARY to 53, CommonPrayer.OUR_FATHER to 6, CommonPrayer.GLORY_BE to 6), repetitions)

            // Dialogue in two voices: each saying is two requests, V and R.
            val halves = formula.filterValues { it != null }.keys.flatMap { listOf("V" to it.leader, "R" to it.response) }
            assertEquals(130, halves.size)
            assertEquals(6, halves.toSet().size)
            halves.forEach { (role, text) ->
                assertTrue("$lang $role ${text.length}", text.isNotBlank() && text.length <= PiperTtsService.MAX_TEXT)
            }
            if (type == RosaryMysteryType.JOYFUL) {
                val lengths = halves.toSet().joinToString(" ") { (role, text) -> "$role${text.length}" }
                println("BASE|formulas|$lang|repeticiones=$repetitions|peticiones=${halves.size}|claves=${halves.toSet().size}|longitudes=$lengths|limite=${PiperTtsService.MAX_TEXT}")
                this.lengths += "$lang $lengths"
            }
        }
        reportBaseline("formulas ${this.lengths}")
    }
}
