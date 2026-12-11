package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.CommonPrayer
import com.example.ui.screens.commonPrayerText
import com.example.ui.screens.novenaCountBlocks
import com.example.ui.screens.novenaNarrationText
import org.junit.Assert.*
import org.junit.Test

class NovenaPhase5Lot05Test {
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
    private fun paragraphs(raw: String) = raw.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)

    @Test fun explicitCyclesAreDevelopedAtTheirOriginalLocations() {
        val all = AppLanguage.entries.toSet()
        val enPt = setOf(AppLanguage.EN, AppLanguage.PT)
        val specs = listOf(
            Triple("novena-a-nuestra-senora-del-buen-suceso", all, listOf("FHG", "FHG", "FHG")),
            Triple("novena-a-santa-teresa-de-avila", enPt, listOf("FHG")),
            Triple("novena-al-espiritu-santo-pentecostes", setOf(AppLanguage.EN), listOf("FHGGGGGGG")),
            Triple("novena-al-santo-rostro-de-jesus", all, listOf("FHHHG")),
            Triple("novena-de-alguinaldos", all, listOf("GGG", "HHHHHHHHH", "FHG")),
            Triple("novena-de-la-presentacion-de-la-virgen-maria", all, listOf("H", "H", "H", "FHG"))
        )
        for ((id, languages, expectedGroups) in specs) {
            val novena = catalog.preload(id)
            for (day in novena.days) for (language in all) {
                val context = "$id D${day.dayNumber} $language"
                val raw = day.prayer.get(language)
                val p = paragraphs(raw)
                val blocks = novenaCountBlocks(id, language, p)
                val audio = novenaNarrationText(id, language, raw)
                if (language !in languages) {
                    assertTrue(context, blocks.isEmpty())
                    assertEquals(context, raw, audio)
                    continue
                }
                assertEquals(context, expectedGroups.map(String::length), blocks.map { it.steps.size })
                val formulas = mapOf('F' to commonPrayerText(CommonPrayer.OUR_FATHER, language),
                    'H' to commonPrayerText(CommonPrayer.HAIL_MARY, language),
                    'G' to commonPrayerText(CommonPrayer.GLORY_BE, language))
                val edits = mutableMapOf<Int, String>()
                for ((index, block) in blocks.withIndex()) {
                    val words = expectedGroups[index].map { formulas.getValue(it) }
                    assertTrue(context, block.writtenParagraphs.isEmpty())
                    if (id == "novena-de-la-presentacion-de-la-virgen-maria" && index == blocks.lastIndex) {
                        words.forEachIndexed { offset, text -> edits[block.paragraph - 2 + offset] = text }
                    } else if (id == "novena-de-alguinaldos" && language == AppLanguage.ES) {
                        edits[block.paragraph] = p[block.paragraph].substringBeforeLast('\n') + "\n\n" + words.joinToString("\n\n")
                    } else edits[block.paragraph] = words.joinToString("\n\n")
                    val duplicated = p.toMutableList().apply { add(block.paragraph + 1, words.first()) }.joinToString("\n\n")
                    assertEquals(context, duplicated, novenaNarrationText(id, language, duplicated))
                    val start = if (id == "novena-de-la-presentacion-de-la-virgen-maria" && index == blocks.lastIndex)
                        block.paragraph - 2 else block.paragraph
                    val preceding = p.toMutableList().apply { add(start, words.first()) }.joinToString("\n\n")
                    assertTrue(context, novenaCountBlocks(id, language, paragraphs(preceding)).isEmpty())
                    assertEquals(context, preceding, novenaNarrationText(id, language, preceding))
                }
                assertEquals(context, p.mapIndexed { i, text -> edits[i] ?: text }.joinToString("\n\n"), audio)
                val malformed = p.toMutableList().apply { this[blocks.first().paragraph] += " Extra" }.joinToString("\n\n")
                assertTrue(context, novenaCountBlocks(id, language, paragraphs(malformed)).isEmpty())
                assertEquals(context, malformed, novenaNarrationText(id, language, malformed))
            }
        }
    }

    @Test fun embeddedSpanishRubricsRejectAlreadyWrittenFormulasInsideTheirParagraph() {
        val n = catalog.preload("novena-de-alguinaldos")
        val lang = AppLanguage.ES
        for (day in n.days) {
            val p = paragraphs(day.prayer.es)
            val blocks = novenaCountBlocks(n.id, lang, p)
            assertEquals(3, blocks.size)
            for (block in blocks) {
                for (formula in listOf(CommonPrayer.OUR_FATHER, CommonPrayer.HAIL_MARY, CommonPrayer.GLORY_BE)) {
                    val written = commonPrayerText(formula, lang)
                    val modified = p.toMutableList()
                    val original = p[block.paragraph]
                    modified[block.paragraph] = original.substringBeforeLast('\n') + "\n" +
                        written.uppercase().replace(",", ";") + "\n" + original.substringAfterLast('\n')
                    val raw = modified.joinToString("\n\n")
                    assertTrue("D${day.dayNumber} ${block.paragraph} $formula",
                        novenaCountBlocks(n.id, lang, paragraphs(raw)).isEmpty())
                    assertEquals(raw, novenaNarrationText(n.id, lang, raw))
                }
            }
        }
    }

    @Test fun distinctAngelAndChristmasGroupsFailClosedWhenReordered() {
        val goodSuccess = catalog.preload("novena-a-nuestra-senora-del-buen-suceso")
        val christmas = catalog.preload("novena-de-alguinaldos")
        val lang = AppLanguage.EN
        for (novena in listOf(goodSuccess, christmas)) {
            val p = paragraphs(novena.days.first().prayer.en).toMutableList()
            val blocks = novenaCountBlocks(novena.id, lang, p)
            val a = blocks.first().paragraph + 1
            val b = blocks[1].paragraph + 1
            val first = p[a]
            p[a] = p[b]
            p[b] = first
            assertTrue(novenaCountBlocks(novena.id, lang, p).isEmpty())
            val raw = p.joinToString("\n\n")
            assertEquals(raw, novenaNarrationText(novena.id, lang, raw))
        }
    }
}
