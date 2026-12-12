package com.example.ui.screens

import com.example.data.models.AppLanguage
import java.util.Base64

fun main(args: Array<String>) {
    val expandAtocha = args.singleOrNull() == "atocha"
    val verified = mutableMapOf<String, Int>()
    System.`in`.bufferedReader().lineSequence().forEach { line ->
        val (file, code, day, encoded) = line.split('\t')
        val lang = AppLanguage.entries.single { it.code == code }
        val body = String(Base64.getDecoder().decode(encoded), Charsets.UTF_8)
        val paragraphs = body.split(Regex("\\n\\s*\\n")).map(String::trim)
        val id = when (file) {
            "077" -> "novena-a-san-gabriel-arcangel"
            "104" -> "novena-a-san-judas-tadeo"
            "176" -> "novena-a-santa-liduvina"
            "178" -> "novena-a-santa-margarita-de-castello"
            "195" -> "novena-a-santa-teresita-del-nino-jesus"
            "213" -> "novena-al-inmaculado-corazon-de-maria"
            "215" -> "novena-al-santo-nino-de-atocha"
            "255" -> "novena-al-cristo-negro-de-esquipulas"
            else -> error("Unexpected case $file")
        }
        val blocks = novenaCountBlocks(id, lang, paragraphs)
        val spoken = novenaNarrationText(id, lang, body)
        if (file == "215" && expandAtocha && day.toInt() >= 3) {
            val label = listOf("Gloria al Padre.", "Glory Be.", "Glória ao Pai.")[lang.ordinal]
            val at = paragraphs.indexOf(label)
            check(blocks.size == 1 && blocks.single().paragraph == at && blocks.single().steps.size == 1) {
                "$file-$code-$day missing the one explicit doxology"
            }
            check(spoken.split("\n\n") == paragraphs.mapIndexed { i, text ->
                if (i == at) commonPrayerText(CommonPrayer.GLORY_BE, lang) else text
            })
            val changed = paragraphs.toMutableList().apply { this[at] += "?" }
            check(novenaCountBlocks(id, lang, changed).isEmpty())
            check(novenaNarrationText(id, lang, changed.joinToString("\n\n")) == changed.joinToString("\n\n"))
        } else {
            check(blocks.isEmpty()) { "$file-$code-$day created an unrelated counter" }
            check(spoken == body) { "$file-$code-$day changed the literal prayer" }
        }
        if (file == "215") {
            val gloria = listOf("Gloria al Padre.", "Glory Be.", "Glória ao Pai.")[lang.ordinal]
            check(paragraphs.count { it == gloria } == if (day.toInt() >= 3) 1 else 0)
        }
        if (file == "255" && day == "1") {
            val full = listOf("tres Ave Marías", "three Hail Marys", "três Ave-Marias")[lang.ordinal]
            check(paragraphs[7].endsWith("$full."))
        }
        verified[file] = verified.getOrDefault(file, 0) + 1
    }
    check(verified.values.all { it == 27 })
    check(verified.keys == setOf("077", "104", "176", "178", "195", "213", "215", "255"))
    println(verified.toSortedMap())
}
