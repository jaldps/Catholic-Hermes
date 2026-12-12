package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.CommonPrayer
import com.example.ui.screens.commonPrayerText
import com.example.ui.screens.novenaCountBlocks
import com.example.ui.screens.novenaNarrationText
import org.junit.Assert.*
import org.junit.Test

// Exact former-family expectations; current bodies are covered separately.
class NovenaNarrationTest {
    private val catalog = historicalR2Catalog(javaClass.classLoader!!)
    private fun paragraphs(text: String) = text.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)
    private fun occurrences(text: String, literal: String) = Regex(Regex.escape(literal)).findAll(text).count()

    @Test fun everySupportedDayExpandsOnlyReviewedRubrics() {
        val ids = listOf(
            "novena-a-la-inmaculada-concepcion", "novena-a-la-medalla-milagrosa",
            "novena-a-la-virgen-de-los-dolores", "novena-a-nuestra-senora-de-la-esperanza",
            "novena-a-nuestra-senora-de-la-paz", "novena-a-nuestra-senora-de-las-gracias",
            "novena-a-nuestra-senora-de-lourdes", "novena-a-nuestra-senora-del-perpetuo-socorro",
            "novena-a-san-andres-avelino", "novena-a-san-expedito", "novena-a-san-felipe-neri",
            "novena-a-san-gerardo-mayela", "novena-a-san-juan-de-dios", "novena-a-san-judas-tadeo",
            "novena-a-san-luis-maria-de-montfort", "novena-a-san-maximiliano-kolbe",
            "novena-a-san-miguel-arcangel", "novena-a-san-roque", "novena-a-santa-bernardita",
            "novena-a-santa-gianna-beretta-molla", "novena-a-santa-juana-de-arco",
            "novena-al-corazon-sagrado-de-jesus", "novena-al-inmaculado-corazon-de-maria",
            "novena-al-nino-jesus-de-praga", "novena-de-abandono",
            "novena-de-la-cuaresma-de-san-miguel", "novena-del-rosario-de-54-dias",
            "novena-del-santo-manto-de-san-jose", "novena-por-el-respeto-a-la-vida",
            "novena-a-san-peregrino", "novena-a-san-sebastian", "novena-a-sao-benedito",
            "novena-de-navidad-de-san-andres", "novena-a-la-virgen-del-carmen", "novena-a-padre-pio")
        for (id in ids) for (day in catalog.preload(id).days) for (language in AppLanguage.entries) {
            val raw = day.prayer.get(language)
            val blocks = novenaCountBlocks(id, language, paragraphs(raw))
            val audio = novenaNarrationText(id, language, raw)
            val unchanged = blocks.isEmpty() || blocks.any { it.writtenParagraphs.isNotEmpty() }
            val context = "$id $language D${day.dayNumber}"
            if (unchanged) assertEquals(context, raw, audio)
            else {
                assertNotEquals(context, raw, audio)
                assertTrue(context, audio.length > raw.length)
                assertEquals(context, paragraphs(raw).first(), paragraphs(audio).first())
                assertEquals(context, paragraphs(raw).last(), paragraphs(audio).last())
            }
        }
    }

    @Test fun peaceRepeatsTheExistingFormulaThreeNotFourTimes() {
        val n = catalog.preload("novena-a-nuestra-senora-de-la-paz")
        for (day in n.days) for (language in AppLanguage.entries) {
            val raw = day.prayer.get(language)
            val p = paragraphs(raw)
            val blocks = novenaCountBlocks(n.id, language, p)
            val audio = novenaNarrationText(n.id, language, raw)
            for (block in blocks) {
                val local = p[block.paragraph + 1]
                assertEquals(occurrences(raw, local) + 2, occurrences(audio, local))
                assertFalse(audio.contains(p[block.paragraph]))
                val extra = p.toMutableList().apply { add(block.paragraph + 2, local) }.joinToString("\n\n")
                assertEquals(extra, novenaNarrationText(n.id, language, extra))
            }
        }
    }

    @Test fun invocationAndVerseResponseKeepExactCardinality() {
        val surrender = catalog.preload("novena-de-abandono")
        val medal = catalog.preload("novena-a-la-medalla-milagrosa")
        for (language in AppLanguage.entries) {
            for (day in surrender.days) {
                val raw = day.prayer.get(language)
                val rubric = paragraphs(raw)[novenaCountBlocks(surrender.id, language, paragraphs(raw)).single().paragraph]
                val invocation = rubric.substringBeforeLast(" (")
                assertEquals(10, occurrences(novenaNarrationText(surrender.id, language, raw), invocation))
            }
            for (day in medal.days) {
                val raw = day.prayer.get(language)
                val p = paragraphs(raw)
                val block = novenaCountBlocks(medal.id, language, p).first()
                val pair = p[block.paragraph - 1].removePrefix("V. ") + " " +
                    p[block.paragraph].removePrefix("R. ").substringBeforeLast(" (")
                assertEquals(6, occurrences(novenaNarrationText(medal.id, language, raw), pair))
            }
        }
    }

    @Test fun rosaryRetainsLocalAveAndFatimaAndAllFiveMysteries() {
        val n = catalog.preload("novena-del-rosario-de-54-dias")
        for (day in n.days) for (language in AppLanguage.entries) {
            val raw = day.prayer.get(language)
            val p = paragraphs(raw)
            val blocks = novenaCountBlocks(n.id, language, p)
            val localHail = p[blocks.first().paragraph].lines().drop(1).joinToString("\n") { it.trim() }
            val localFatima = p[blocks[1].paragraph].lines().last().trim()
            val audio = novenaNarrationText(n.id, language, raw)
            assertEquals(53, occurrences(audio, localHail))
            assertEquals(5, occurrences(audio, localFatima))
            assertEquals(5, occurrences(audio, commonPrayerText(CommonPrayer.OUR_FATHER, language)))
            assertEquals(5, occurrences(audio, commonPrayerText(CommonPrayer.GLORY_BE, language)))
            val intro = blocks.first().paragraph
            assertEquals(1, occurrences(audio, p[intro - 1])) // the local initial Our Father
            assertEquals(1, occurrences(audio, p[intro + 1])) // the local initial Glory Be
            for (block in blocks.drop(1)) {
                assertTrue(audio.contains(p[block.paragraph - 1] + "\n\n" + commonPrayerText(CommonPrayer.OUR_FATHER, language)))
            }
            val malformed = p.toMutableList().apply { this[blocks[1].paragraph] += "\nExtra" }.joinToString("\n\n")
            assertEquals(malformed, novenaNarrationText(n.id, language, malformed))
        }
    }

    @Test fun lourdesKeepsPetitionAfterPrayersAndLeavesUnknownTextUntouched() {
        val n = catalog.preload("novena-a-nuestra-senora-de-lourdes")
        for (language in listOf(AppLanguage.ES, AppLanguage.PT)) for (day in n.days) {
            val raw = day.prayer.get(language)
            val p = paragraphs(raw)
            val block = novenaCountBlocks(n.id, language, p).single()
            val expected = (List(3) { commonPrayerText(CommonPrayer.HAIL_MARY, language) } +
                commonPrayerText(CommonPrayer.GLORY_BE, language) + p[block.paragraph].substringAfter(". ")).joinToString("\n\n")
            assertEquals(p.toMutableList().apply { this[block.paragraph] = expected }.joinToString("\n\n"),
                novenaNarrationText(n.id, language, raw))
            assertEquals(raw, novenaNarrationText("unknown", language, raw))
        }
    }

    @Test fun adventRepeatsOnlyTheActualPrayerFifteenTimes() {
        val n = catalog.preload("novena-de-navidad-de-san-andres")
        for (day in n.days) for (language in AppLanguage.entries) {
            val raw = day.prayer.get(language)
            val p = paragraphs(raw)
            val block = novenaCountBlocks(n.id, language, p).single()
            val body = p.subList(2, block.paragraph).joinToString("\n\n")
            val audio = novenaNarrationText(n.id, language, raw)
            assertEquals(15, occurrences(audio, body))
            assertEquals(occurrences(raw, p[0]), occurrences(audio, p[0]))
            assertEquals(1, occurrences(audio, p[block.paragraph]))
            val malformed = p.toMutableList().apply { add(3, "Extra paragraph") }.joinToString("\n\n")
            assertEquals(malformed, novenaNarrationText(n.id, language, malformed))
            val changed = p.toMutableList().apply { this[2] += " Extra" }.joinToString("\n\n")
            assertEquals(changed, novenaNarrationText(n.id, language, changed))
        }
    }

    @Test fun newlyWrittenCommonPrayersDoNotGetExpandedTwice() {
        for (id in listOf("novena-a-nuestra-senora-de-lourdes", "novena-a-san-miguel-arcangel")) {
            val raw = catalog.preload(id).days.first().prayer.es
            val p = paragraphs(raw)
            val block = novenaCountBlocks(id, AppLanguage.ES, p).single()
            val ave = commonPrayerText(CommonPrayer.HAIL_MARY, AppLanguage.ES).replace(";", ",")
            val restored = p.toMutableList().apply { add(block.paragraph + 1, ave) }.joinToString("\n\n")
            assertEquals(restored, novenaNarrationText(id, AppLanguage.ES, restored))
        }
    }
}
