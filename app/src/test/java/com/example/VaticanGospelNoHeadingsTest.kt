package com.example

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.data.models.AppLanguage
import com.example.data.news.ReadingsResult
import com.example.data.news.VaticanGospelFetcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * The Spanish feed captured on 30-nov-2026 (days 16–30): some days open a reading with its
 * citation only, some with «Primera/Segunda lectura», one with «Comienzo del libro…».
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class VaticanGospelNoHeadingsTest {
    private val feed by lazy { javaClass.classLoader!!.getResourceAsStream("vaticangospel_es_20261130.rss.xml")!!.bufferedReader().readText() }
    private fun day(d: Int) = (VaticanGospelFetcher().parse(feed, "2026-11-%02d".format(d), AppLanguage.ES) as ReadingsResult.Success).readings.sections
    private val label = Regex("^(Primera|Segunda|Tercera) lectura$|^Evangelio del día$|^Lectura de", RegexOption.IGNORE_CASE)

    @Test fun everyDayParsesWithCleanReadings() {
        for (d in 16..30) {
            val r = VaticanGospelFetcher().parse(feed, "2026-11-%02d".format(d), AppLanguage.ES)
            assertTrue("day $d: $r", r is ReadingsResult.Success)
            for (s in (r as ReadingsResult.Success).readings.sections) {
                assertTrue("day $d ${s.heading}: empty", s.text.isNotBlank())
                val lines = s.text.split("\n\n")
                assertFalse("day $d ${s.heading}: a heading line leaked into the text: ${lines.last()}", lines.any { label.containsMatchIn(it.trim()) && it.length < 80 })
            }
            assertTrue("day $d ends with the Gospel", r.readings.sections.last().citation.matches(Regex("^(Mateo|Marcos|Lucas|Juan) .*")))
        }
    }

    @Test fun citationOnlyDays() {
        assertEquals(listOf("Lectura", "Evangelio"), day(30).map { it.heading })
        assertEquals(listOf("Romanos 10, 9-18", "Mateo 4, 18-22"), day(30).map { it.citation })
        assertTrue(day(30)[0].text.startsWith("Hermanos: Basta que cada uno declare"))
        assertTrue(day(30)[1].text.startsWith("Una vez que Jesús caminaba"))
        assertEquals(listOf("Lectura", "Evangelio"), day(21).map { it.heading })
    }

    @Test fun sundayWithNumberedReadings() {
        assertEquals(listOf("Primera lectura", "Segunda lectura", "Evangelio"), day(29).map { it.heading })
        assertEquals("1 Corintios 1, 3-9", day(29)[1].citation)
        assertEquals("Ezequiel 34, 11-12. 15-17", day(22)[0].citation)
        assertEquals(3, day(22).size)
    }

    @Test fun headedDaysAreUnchanged() {
        assertEquals(listOf("Lectura del libro del Apocalipsis", "Lectura del santo evangelio según san Lucas"), day(28).map { it.heading })
        assertEquals(listOf("Apocalipsis 22, 1-7", "Lucas 21, 34-36"), day(28).map { it.citation })
        assertEquals("Comienzo del libro del Apocalipsis", day(16)[0].heading)
    }

    private fun feedOf(lang: String) = javaClass.classLoader!!.getResourceAsStream("vaticangospel_${lang}_20261130.rss.xml")!!.bufferedReader().readText()

    @Test fun popesWordsStandApartFromTheGospelInEveryLanguage() {
        val attribution = Regex("\\d{4}\\)\\s*\\.?$")
        for ((code, language) in listOf("es" to AppLanguage.ES, "en" to AppLanguage.EN, "pt" to AppLanguage.PT)) {
            val xml = feedOf(code)
            for (d in 16..30) {
                val r = VaticanGospelFetcher().parse(xml, "2026-11-%02d".format(d), language) as ReadingsResult.Success
                val words = r.readings.commentary
                assertTrue("$code day $d: no commentary", words != null && attribution.containsMatchIn(words))
                val gospel = r.readings.sections.last().text
                assertFalse("$code day $d: the Pope's words are still in the Gospel", attribution.containsMatchIn(gospel))
            }
        }
        val es30 = VaticanGospelFetcher().parse(feedOf("es"), "2026-11-30", AppLanguage.ES) as ReadingsResult.Success
        assertTrue(es30.readings.sections.last().text.endsWith("lo siguieron."))
        assertTrue(es30.readings.commentary!!.startsWith("¿A quién comenzó Jesús a hablar?"))
        val pt27 = VaticanGospelFetcher().parse(feedOf("pt"), "2026-11-27", AppLanguage.PT) as ReadingsResult.Success
        assertTrue(pt27.readings.commentary!!.startsWith("Em algumas circunstâncias"))
        assertTrue(pt27.readings.sections.last().text.endsWith("passar\"."))
    }

    @Test fun aTwoParagraphReflectionIsCutAtItsFirstParagraph() {
        val html = "<p>Lucas 21, 1-4</p> \n<p>En aquel tiempo, Jesús vio a una viuda pobre.</p> \n<p>Y dijo: esta viuda ha dado más que todos.</p>" +
            "<p>Primer párrafo de la reflexión, largo y sin cita al principio.</p><p>Segundo párrafo. (Papa Francisco, Ángelus, 7 de noviembre de 2021)</p>"
        val (sections, words) = VaticanGospelFetcher.split(html, AppLanguage.ES)
        assertEquals(listOf("Evangelio"), sections.map { it.heading })
        assertTrue(sections.single().text.endsWith("más que todos."))
        assertTrue(words!!.startsWith("Primer párrafo de la reflexión"))
    }

    @Test fun withoutAttributionNothingIsCut() {
        val html = "<p>Lucas 21, 1-4</p> \n<p>En aquel tiempo, Jesús vio a una viuda pobre.</p><p>Y dijo: esta viuda ha dado más que todos.</p>"
        val (sections, words) = VaticanGospelFetcher.split(html, AppLanguage.ES)
        assertEquals(null, words)
        assertTrue(sections.single().text.endsWith("más que todos."))
    }

    @Test fun standaloneEnglishAndSpacedPortugueseSignaturesDoNotBecomeScripture() {
        val cases = listOf(
            Triple(AppLanguage.EN, "From the Gospel according to Luke", "<i>Pope Benedict XVI, General Audience, December 7, 2011</i>"),
            Triple(AppLanguage.PT, "Proclamação do Evangelho de Jesus Cristo segundo Lucas", "(<i> Papa Bento XVI, Catequese de 7 de dezembro de 2011 </i>)")
        )
        for ((language, heading, signature) in cases) {
            val html = "<p>$heading</p>\n<p>10,21-24</p>\n<p>End of the Gospel.</p>" +
                "<p>First paragraph of the commentary.</p><p>Another paragraph.</p><p>$signature</p>"
            val (sections, commentary) = VaticanGospelFetcher.split(html, language)
            assertEquals("10,21-24", sections.single().citation)
            assertEquals("End of the Gospel.", sections.single().text)
            val (words, source) = VaticanGospelFetcher.splitCommentarySource(requireNotNull(commentary))
            assertEquals("First paragraph of the commentary.\n\nAnother paragraph.", words)
            assertTrue(source?.endsWith("2011") == true)
        }
    }
}
