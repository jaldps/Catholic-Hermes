package com.example.ui.screens

import com.example.data.audio.NarrationFormula
import com.example.data.audio.NarrationRole
import com.example.data.models.AppLanguage
import com.example.data.repository.PrayerAndNovenaData
import java.util.EnumMap
import java.util.concurrent.ConcurrentHashMap

/**
 * The exact halves of the public formulas whose narration may be kept (performance plan,
 * F1B), taken from the guides the Rosary screen itself reads, so nothing is copied by hand
 * and a change of wording simply changes the text (and the cache key) everywhere at once.
 *
 * - Our Father, Hail Mary and Glory Be: the steps of [buildRosaryGuide] whose two halves,
 *   joined, are exactly [commonPrayerText] (the same rule the baseline count uses).
 * - Divine Mercy chaplet ([buildMercyGuide]): the Eternal Father (first step of each decade),
 *   «For the sake of His sorrowful Passion» (the ten repetitions of a decade) and Holy God
 *   (the three repetitions at the medal).
 *
 * A formula is listed only when its source yields exactly one non-blank pair; otherwise it
 * is left out and nothing of it is cached (fail closed). Catalogue chaplets, intentions,
 * announcements, reflections and anything a person writes are never listed.
 */
internal object NarrationFormulaCatalog {
    private val byLanguage = ConcurrentHashMap<AppLanguage, Map<NarrationFormula, Said>>()

    /** Both halves of [formula] in [language], exactly as the guide speaks them, or null. */
    fun halves(formula: NarrationFormula, language: AppLanguage): Said? = forLanguage(language)[formula]

    /** One half, exactly as spoken, or null. This is what the cache admits, character for character. */
    fun text(formula: NarrationFormula, role: NarrationRole, language: AppLanguage): String? =
        halves(formula, language)?.let { if (role == NarrationRole.LEADER) it.leader else it.response }

    /**
     * The formula whose two halves are exactly [leader] and [response], or null. Meant for the
     * steps of the Rosary and Divine Mercy guides only (never a catalogue chaplet or a text a
     * person can edit); the cache checks every half again before keeping it.
     */
    fun match(leader: String, response: String, language: AppLanguage): NarrationFormula? =
        forLanguage(language).entries.firstOrNull { (_, said) -> said.leader == leader && said.response == response }?.key

    fun forLanguage(language: AppLanguage): Map<NarrationFormula, Said> =
        byLanguage.getOrPut(language) { runCatching { derive(language) }.getOrDefault(emptyMap()) }

    private fun derive(language: AppLanguage): Map<NarrationFormula, Said> {
        val out = EnumMap<NarrationFormula, Said>(NarrationFormula::class.java)
        val nothing = Said("", "")

        val rosary = buildRosaryGuide(PrayerAndNovenaData.joyfulMysteries, nothing, language).steps
        listOf(
            NarrationFormula.OUR_FATHER to CommonPrayer.OUR_FATHER,
            NarrationFormula.HAIL_MARY to CommonPrayer.HAIL_MARY,
            NarrationFormula.GLORY_BE to CommonPrayer.GLORY_BE
        ).forEach { (formula, prayer) ->
            val whole = commonPrayerText(prayer, language)
            single(rosary.filter { it.response.isNotBlank() && "${it.leader} ${it.response}" == whole })?.let { out[formula] = it }
        }

        val mercy = buildMercyGuide(nothing, null, language)
        val decades = 1..mercy.decadeCount
        val decadeSteps = mercy.steps.filter { it.section in decades }
        single(decadeSteps.filter { it.count == 1 && it.response.isNotBlank() })
            ?.let { out[NarrationFormula.MERCY_ETERNAL_FATHER] = it }
        single(decadeSteps.filter { it.count == 10 && it.response.isNotBlank() })
            ?.let { out[NarrationFormula.MERCY_SORROWFUL_PASSION] = it }
        single(mercy.steps.filter { it.section == mercy.decadeCount + 1 && it.count == 3 && it.response.isNotBlank() })
            ?.let { out[NarrationFormula.MERCY_HOLY_GOD] = it }
        // In English the Passion and Holy God share their response; the formula id keeps them apart.
        return out
    }

    private fun single(steps: List<GuideStep>): Said? =
        steps.map { Said(it.leader, it.response) }.distinct().singleOrNull()
            ?.takeIf { it.leader.isNotBlank() && it.response.isNotBlank() }
}
