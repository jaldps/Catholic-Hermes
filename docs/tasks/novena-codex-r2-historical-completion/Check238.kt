package com.example.ui.screens

import com.example.data.models.AppLanguage
import java.util.Base64

fun main() {
    val identities = mutableSetOf<String>()
    System.`in`.bufferedReader().lineSequence().forEach { line ->
        val (code, day, encoded) = line.split('\t')
        val lang = AppLanguage.entries.single { it.code == code }
        val body = String(Base64.getDecoder().decode(encoded), Charsets.UTF_8)
        val id = "novena-del-cardenal-burke-a-nuestra-senora-de-guadalupe"
        val p = body.split(Regex("\\n\\s*\\n")).map(String::trim)
        val block = novenaCountBlocks(id, lang, p).single()
        check(block.paragraph == 6 && block.writtenParagraphs == listOf(7, 8, 9)) {
            "$code/$day: expected written controls, got ${block.writtenParagraphs}"
        }
        val formulas = CommonPrayer.entries.map { commonPrayerText(it, lang) }
        check(p.subList(7, 10) == formulas && formulas.all { f -> p.count { it == f } == 1 })
        check(novenaNarrationText(id, lang, body) == body)
        check(novenaCountBlocks("unknown", lang, p).isEmpty())
        for (changed in listOf(p.toMutableList().apply { this[6] += "?" }, p.take(7) + p.drop(10))) {
            check(novenaCountBlocks(id, lang, changed).isEmpty())
            check(novenaNarrationText(id, lang, changed.joinToString("\n\n")) == changed.joinToString("\n\n"))
        }
        val identity = novenaCounterIdentity(id, lang, day.toInt(), body, listOf(block))
        check(identities.add(identity))
        check(restoreNovenaCounts(listOf(identity, "3"), identity, listOf(block))!!.contentEquals(intArrayOf(3)))
    }
    check(identities.size == 825)
    println("825 guarded written cycles and literal narrations, with mutation, wrong ID and count restoration checks")
}
