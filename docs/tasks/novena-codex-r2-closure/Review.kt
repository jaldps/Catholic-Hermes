package com.example.ui.screens

import com.example.data.models.AppLanguage
import java.util.Base64

fun main() {
    val seen = mutableSetOf<String>()
    System.`in`.bufferedReader().lineSequence().forEach { line ->
        val (file,id,lang,day,body) = line.split('\t')
        val language = AppLanguage.entries.single { it.code == lang }
        val raw = String(Base64.getDecoder().decode(body), Charsets.UTF_8)
        val parts = raw.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)
        val blocks = novenaCountBlocks(id, language, parts)
        val same = novenaNarrationText(id,language,raw) == raw
        val guide = novenaRosaryGuideAnchor(id,language,parts)
        if (file == "024.json") {
            check(blocks.map { it.steps.size } == listOf(3, 2))
            check(blocks.map { it.paragraph } == listOf(4, 6))
            check(guide == null && same && parts[5].isNotBlank())
            val key = novenaCounterIdentity(id, language, day.toInt(), raw, blocks)
            check(seen.add(key))
            check(restoreNovenaCounts(listOf(key,"1","2"),key,blocks)!!.contentEquals(intArrayOf(1,2)))
            val next = novenaCounterIdentity(id, language, day.toInt()+1, raw, blocks)
            check(restoreNovenaCounts(listOf(key,"1","2"),next,blocks) == null)
            check(novenaCountBlocks(id, language, parts.toMutableList().apply { this[5] += "?" }).isEmpty())
        }
        if (file == "016.json") {
            check(guide == 12 && blocks.isEmpty() && same)
            check(novenaRosaryGuideAnchor(id,language,parts.toMutableList().apply{this[12] += "?"}) == null)
        }
        val headings = (reviewedWrittenHeadingParagraphs(id,language,parts) + reviewedLot70HeadingParagraphs(id,language,parts)).size
        val responses = reviewedWrittenResponseParagraphs(id,language,parts).size
        val refrains = reviewedWrittenRefrainRanges(id,language,parts).values.sumOf { it.size }
        if (file == "238.json" && lang == "es") {
            val short = reviewedOptionalNovenaNarration(id,language,raw)
            check(short == (parts.take(6) + parts.drop(28)).joinToString("\n\n"))
            check(reviewedOptionalNovenaNarration(id,language,raw+"…") == null)
            check(reviewedOptionalNovenaNarration(id,AppLanguage.EN,raw) == null)
            check(reviewedOptionalNovenaNarration("unknown",language,raw) == null)
        }
        println(listOf(file,id,lang,day,parts.size,reviewedBodyFingerprint(parts),blocks.size,same,guide ?: "",headings,responses,refrains).joinToString("\t"))
    }
    check(seen.size == 27)
}
