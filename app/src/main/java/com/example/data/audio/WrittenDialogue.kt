package com.example.data.audio

import com.example.data.models.AppLanguage
import com.example.ui.screens.NarrationFormulaCatalog

/**
 * A prayer printed as a dialogue ("V/. … R/. …") as the turns two people would say.
 *
 * The marks only say whose turn it is: they are never spoken. What carries no mark belongs to the
 * leader, except the "Amen" that closes a "Let us pray", which everyone answers, and the second half
 * of the common prayers. One given by its first words ("Hail Mary…") is said whole, and a refrain given
 * only by its mark or its first words is said whole again. The text on the screen is not touched.
 */
internal object WrittenDialogue {
    /** [shown]: the block of the page this turn belongs to, exactly as given (it is what is highlighted). */
    data class Turn(val text: String, val response: Boolean, val shown: String, val halves: Pair<String, String>? = null)

    private val slash = Regex("""(?<!\p{L})([VR])/\.?(?=\s|\z)|([℣℟])\.?""")
    private val bareAtStart = Regex("""(?m)^[ \t]*([VR])[.:](?=\s|\z)""")
    private val bareInside = Regex("""(?<=[.;:,!?…)\]]\s)([VR])\.(?=\s|\z)""")
    private val bareAtEnd = Regex("""(?<=[.;:,!?…)\]]\s)R\.(?=\s*\z)""")
    private val prayerInside = Regex("""(?<=[.!?)]\s)(?:Oremos|Oremus|Let us pray)\b""", RegexOption.IGNORE_CASE)
    private val romanFour = Regex("""(?m)^[ \t]*IV\.(?=\s)""")
    private val letUsPray = Regex("""^(?:Oremos|Oremus|Let us pray)\b""", RegexOption.IGNORE_CASE)
    private val closingAmen = Regex("""^(.*\S)\s+(Am[eé][nm][.!]?)$""")

    private val firstWords = mapOf(
        AppLanguage.ES to mapOf("dios te salve, maría" to NarrationFormula.HAIL_MARY, "ave maría" to NarrationFormula.HAIL_MARY, "gloria al padre" to NarrationFormula.GLORY_BE, "padre nuestro" to NarrationFormula.OUR_FATHER),
        AppLanguage.EN to mapOf("hail mary" to NarrationFormula.HAIL_MARY, "glory be to the father" to NarrationFormula.GLORY_BE, "glory be" to NarrationFormula.GLORY_BE, "our father" to NarrationFormula.OUR_FATHER),
        AppLanguage.PT to mapOf("ave maria" to NarrationFormula.HAIL_MARY, "glória ao pai" to NarrationFormula.GLORY_BE, "pai nosso" to NarrationFormula.OUR_FATHER)
    )

    /** Where everyone comes in, in a common prayer printed whole. */
    private val answers = mapOf(
        AppLanguage.ES to mapOf(NarrationFormula.HAIL_MARY to "santa maría, madre de dios", NarrationFormula.GLORY_BE to "como era en el principio", NarrationFormula.OUR_FATHER to "danos hoy"),
        AppLanguage.EN to mapOf(NarrationFormula.HAIL_MARY to "holy mary, mother of god", NarrationFormula.GLORY_BE to "as it was in the beginning", NarrationFormula.OUR_FATHER to "give us this day"),
        AppLanguage.PT to mapOf(NarrationFormula.HAIL_MARY to "santa maria, mãe de deus", NarrationFormula.GLORY_BE to "como era no princípio", NarrationFormula.OUR_FATHER to "o pão nosso")
    )

    private class Mark(val start: Int, val end: Int, val response: Boolean)

    /** The turns of the prayer, or null when nothing in it is marked (it is read as it always was). */
    fun turns(leaderText: String, responseText: String, language: AppLanguage): List<Turn>? {
        val blocks = listOf(leaderText, responseText).filter { it.isNotBlank() }
        if (blocks.none { slash.containsMatchIn(it) || bareAtStart.containsMatchIn(it) }) return null
        val starts = blocks.flatMap { b -> bareAtStart.findAll(b).map { it.groupValues[1] } }
        // "V." may also be a five in a list of Roman numerals.
        val bare = "R" in starts || ("V" in starts && blocks.none { romanFour.containsMatchIn(it) })
        val inside = bare && "V" in starts
        fun marks(line: String): List<Mark> = buildList {
            slash.findAll(line).forEach { add(Mark(it.range.first, it.range.last + 1, it.value[0] == 'R' || it.value[0] == '℟')) }
            if (bare) bareAtStart.find(line)?.let { add(Mark(it.range.first, it.range.last + 1, it.groupValues[1] == "R")) }
            if (inside) bareInside.findAll(line).forEach { add(Mark(it.range.first, it.range.last + 1, it.groupValues[1] == "R")) }
            if ("R" in starts) bareAtEnd.find(line)?.let { add(Mark(it.range.first, it.range.last + 1, true)) }
        }.distinctBy { it.end }.sortedBy { it.start }
        if (blocks.none { b -> b.lineSequence().any { marks(it).isNotEmpty() } }) return null

        val out = mutableListOf<Turn>()
        val refrains = mutableListOf<String>()
        fun say(text: String, response: Boolean, shown: String) {
            val last = out.lastOrNull()
            // Lines of the same voice run on together; a common prayer stays apart (its audio is kept).
            if (last != null && last.response == response && last.shown == shown && last.halves == null)
                out[out.lastIndex] = last.copy(text = last.text + "\n" + text)
            else out += Turn(text, response, shown)
        }
        for (block in blocks) {
            var praying = false
            // The answer that is still to come of a common prayer printed on two lines.
            var due: String? = null
            val lines = block.lines()
            lines.forEachIndexed { at, line ->
                val marks = marks(line)
                fun lead(raw: String) {
                    val text = raw.trim()
                    if (text.isEmpty()) return
                    val opening = opening(text, language)
                    val answer = opening?.let { answers.getValue(language).getValue(it) }
                    val came = due
                    due = null
                    if (came != null && spoken(text).startsWith(came)) { say(text, true, block); return }
                    val split = answer?.let { spoken(text).indexOf(it) } ?: -1
                    if (split > 0) {
                        say(text.substring(0, split).trim(), false, block)
                        say(text.substring(split), true, block)
                        return
                    }
                    // A title over the prayer itself is not the prayer.
                    val follows = lines.drop(at + 1).firstOrNull { it.isNotBlank() }.orEmpty()
                    if (opening != null) due = answer
                    val title = opening != null && opening(follows, language) == opening && common(follows, language) == null
                    if (!title) common(text, language)?.let { (leader, response) ->
                        due = null
                        out += Turn(leader, false, block, leader to response)
                        out += Turn(response, true, block, leader to response)
                        return
                    }
                    if (letUsPray.containsMatchIn(text)) praying = true
                    val amen = if (praying) closingAmen.find(text) else null
                    if (amen == null) { say(text, false, block); return }
                    praying = false
                    say(amen.groupValues[1], false, block)
                    say(amen.groupValues[2], true, block)
                }
                lead(line.substring(0, marks.firstOrNull()?.start ?: line.length))
                marks.forEachIndexed { i, mark ->
                    val text = line.substring(mark.end, marks.getOrNull(i + 1)?.start ?: line.length).trim()
                    if (!mark.response) lead(text)
                    else {
                        praying = false
                        due = null
                        // "R. … Oremos. …" on one line: the collect goes back to the leader.
                        val collect = prayerInside.find(text)?.range?.first ?: text.length
                        val reply = text.substring(0, collect).trim()
                        val stem = reply.removeSuffix("…").removeSuffix("...").removeSuffix("&c.").trim()
                        val whole = when {
                            reply.isEmpty() -> refrains.lastOrNull()
                            stem != reply -> refrains.firstOrNull { it.length > stem.length && it.startsWith(stem) } ?: stem.trimEnd(',')
                            else -> reply.also { refrains += it }
                        }
                        if (whole != null) say(whole, true, block)
                        lead(text.substring(collect))
                    }
                }
            }
        }
        return out.takeIf { it.isNotEmpty() }
    }

    /** Same length as [text], so places found in one hold in the other. */
    private fun spoken(text: String) = String(CharArray(text.length) { i -> text[i].let { if (it == '-') ' ' else it.lowercaseChar() } })

    /** The common prayer [line] begins with, whole or abbreviated, or null. */
    private fun opening(line: String, language: AppLanguage): NarrationFormula? =
        firstWords[language]?.entries?.firstOrNull { spoken(line.trim()).startsWith(it.key) }?.value

    /** Both halves of the common prayer [line] stands for ("Dios te salve, María…"), or null. */
    private fun common(line: String, language: AppLanguage): Pair<String, String>? {
        val formula = firstWords[language]?.get(spoken(line).removeSuffix("...").trimEnd('…', '.').trim()) ?: return null
        return NarrationFormulaCatalog.halves(formula, language)?.let { it.leader to it.response }
    }
}
