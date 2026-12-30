package com.example.data.audio

import com.example.data.models.AppLanguage
import com.example.ui.screens.NarrationFormulaCatalog

/**
 * A prayer printed as a dialogue ("V/. … R/. …") as the turns two people would say.
 *
 * The marks only say whose turn it is: they are never spoken. What carries no mark belongs to the
 * leader, except the "Amen" that closes a "Let us pray", which everyone answers. A prayer given by
 * its first words ("Hail Mary…") is said whole, half and half, and a refrain given only by its mark
 * or its first words is said whole again. The text on the screen is not touched.
 */
internal object WrittenDialogue {
    /** [shown]: the block of the page this turn belongs to, exactly as given (it is what is highlighted). */
    data class Turn(val text: String, val response: Boolean, val shown: String, val halves: Pair<String, String>? = null)

    private val slash = Regex("""(?<!\p{L})([VR])/\.?(?=\s|\z)|([℣℟])\.?""")
    private val bareAtStart = Regex("""(?m)^[ \t]*([VR])[.:](?=\s|\z)""")
    private val bareInside = Regex("""(?<=[.;:,!?…)\]]\s)([VR])\.(?=\s|\z)""")
    private val romanFour = Regex("""(?m)^[ \t]*IV\.(?=\s)""")
    private val letUsPray = Regex("""^(?:Oremos|Oremus|Let us pray)\b""", RegexOption.IGNORE_CASE)
    private val closingAmen = Regex("""^(.*\S)\s+(Am[eé][nm][.!]?)$""")

    private val firstWords = mapOf(
        AppLanguage.ES to mapOf("dios te salve, maría" to NarrationFormula.HAIL_MARY, "gloria al padre" to NarrationFormula.GLORY_BE, "padre nuestro" to NarrationFormula.OUR_FATHER),
        AppLanguage.EN to mapOf("hail mary" to NarrationFormula.HAIL_MARY, "glory be to the father" to NarrationFormula.GLORY_BE, "glory be" to NarrationFormula.GLORY_BE, "our father" to NarrationFormula.OUR_FATHER),
        AppLanguage.PT to mapOf("ave maria" to NarrationFormula.HAIL_MARY, "glória ao pai" to NarrationFormula.GLORY_BE, "pai nosso" to NarrationFormula.OUR_FATHER)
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
        }.distinctBy { it.end }.sortedBy { it.start }
        if (blocks.none { b -> b.lineSequence().any { marks(it).isNotEmpty() } }) return null

        val out = mutableListOf<Turn>()
        val answers = mutableListOf<String>()
        fun say(text: String, response: Boolean, shown: String) {
            val last = out.lastOrNull()
            // Lines of the same voice run on together; a common prayer stays apart (its audio is kept).
            if (last != null && last.response == response && last.shown == shown && last.halves == null)
                out[out.lastIndex] = last.copy(text = last.text + "\n" + text)
            else out += Turn(text, response, shown)
        }
        for (block in blocks) {
            var praying = false
            for (line in block.lineSequence()) {
                val marks = marks(line)
                fun lead(raw: String) {
                    val text = raw.trim()
                    if (text.isEmpty()) return
                    common(text, language)?.let { (leader, response) ->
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
                        val stem = text.removeSuffix("…").removeSuffix("...").removeSuffix("&c.").trim()
                        val whole = when {
                            text.isEmpty() -> answers.lastOrNull()
                            stem != text -> answers.firstOrNull { it.length > text.length && it.startsWith(stem) } ?: text
                            else -> text.also { answers += it }
                        }
                        if (whole != null) say(whole, true, block)
                    }
                }
            }
        }
        return out.takeIf { it.isNotEmpty() }
    }

    /** Both halves of the common prayer [line] stands for ("Dios te salve, María…"), or null. */
    private fun common(line: String, language: AppLanguage): Pair<String, String>? {
        val words = line.removeSuffix("...").trimEnd('…', '.').trim().lowercase()
        if (words.length == line.length) return null
        val formula = firstWords[language]?.get(words) ?: return null
        return NarrationFormulaCatalog.halves(formula, language)?.let { it.leader to it.response }
    }
}
