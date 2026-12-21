package com.example

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.data.models.AppLanguage
import com.example.data.news.ReadingsResult
import com.example.data.news.VaticanGospelFetcher
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * The daily missal now reads the Vatican's own feed. These check the parser
 * against real captures of all three language feeds from 31 October 2026.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class VaticanGospelTest {

    private fun feed(lang: String) =
        javaClass.classLoader!!.getResourceAsStream("vaticangospel_$lang.rss.xml")!!
            .bufferedReader().use { it.readText() }

    private fun readings(lang: String) =
        (VaticanGospelFetcher().parse(feed(lang), "2026-10-31") as ReadingsResult.Success).readings

    @Test
    fun picksTheItemForTheRequestedDay() {
        val es = readings("es")
        assertTrue(es.link, es.link.endsWith("/2026/10/31.html"))
        assertTrue(es.title, es.title.contains("31 octubre 2026"))
        assertEquals("2026-10-31", es.isoDate)
        assertEquals(AppLanguage.ES, es.language)
        assertEquals(AppLanguage.EN, readings("en").language)
        assertEquals(AppLanguage.PT, readings("pt").language)
    }

    @Test
    fun splitsSpanishIntoReadingsWithCitations() {
        val sections = readings("es").sections
        assertEquals(2, sections.size)
        assertTrue(sections[0].heading, sections[0].heading.startsWith("Lectura de la carta"))
        assertEquals("Filipenses 1, 18-26", sections[0].citation)
        assertTrue(sections[0].text, sections[0].text.startsWith("Hermanos:"))
        assertTrue(sections[1].heading, sections[1].heading.contains("evangelio"))
        assertEquals("Lucas 14, 1. 7-11", sections[1].citation)
        assertTrue(sections[1].text.contains("banquete de bodas"))
    }

    @Test
    fun splitsEnglishAndPortuguese() {
        val en = readings("en").sections
        assertEquals(2, en.size)
        assertTrue(en[1].heading, en[1].heading.startsWith("From the Gospel according to Luke"))
        assertTrue(en[1].text.isNotBlank())

        val pt = readings("pt").sections
        assertEquals(2, pt.size)
        assertTrue(pt[0].heading, pt[0].heading.startsWith("Leitura da Carta"))
        assertTrue(pt[1].heading, pt[1].heading.startsWith("Proclamação do Evangelho"))
    }

    @Test
    fun noMarkupOrEntitiesSurvive() {
        for (lang in listOf("es", "en", "pt")) {
            for (s in readings(lang).sections) {
                assertTrue("$lang markup: ${s.text.take(80)}", !s.text.contains("<"))
                assertTrue("$lang entity: ${s.text.take(80)}", !Regex("&[a-z]+;").containsMatchIn(s.text))
            }
        }
        // Accents must be decoded, not left as &aacute;.
        assertTrue(readings("es").sections[0].text.contains("me seguirá alegrando"))
    }

    @Test
    fun absentRequestedDayIsUnavailableInsteadOfRelabelingNewestItem() {
        val r = VaticanGospelFetcher().parse(feed("es"), "1999-01-01")
        assertTrue(r is ReadingsResult.Failure)
        assertTrue((r as ReadingsResult.Failure).reason.contains("1999-01-01"))
    }
    @Test
    fun malformedFeedOrDateIsReportedAsFailure() {
        val fetcher = VaticanGospelFetcher()
        assertTrue(fetcher.parse("<rss><item>", "2026-10-31") is ReadingsResult.Failure)
        assertTrue(fetcher.parse(feed("en"), "2026-02-30") is ReadingsResult.Failure)
    }

    @Test
    fun dateMustBeTheDatedItemPathNotAnUnrelatedSubstring() {
        val wrongPath = feed("es").replace("/2026/10/31.html", "/2026/10/31.html/other")
        assertTrue(VaticanGospelFetcher().parse(wrongPath, "2026-10-31") is ReadingsResult.Failure)
    }

    @Test
    fun exactDayFromAnotherLanguageCannotSatisfyTheRequestedLanguage() = runBlocking {
        val fetcher = VaticanGospelFetcher(rawLoader = { feed("en") })
        assertTrue(fetcher.today(AppLanguage.ES, "2026-10-31") is ReadingsResult.Failure)
        val mislabelled = feed("en").replace("/en/word-of-the-day/", "/es/evangelio-de-hoy/")
        assertTrue(fetcher.parse(mislabelled, "2026-10-31", AppLanguage.ES) is ReadingsResult.Failure)
    }

    private val requestedDay = "2026-12-01"
    private val datedUrl = "https://www.vaticannews.va/es/evangelio-de-hoy/2026/12/01.html"

    @Test
    fun preservesReferencesWhenNoTextIsProvided() {
        val xml = """
            <rss><channel><item><link>$datedUrl</link><description><![CDATA[
                <p>Isaías 11, 1-10</p>
                <p>Lucas 10, 21-24</p>
            ]]></description></item></channel></rss>
        """.trimIndent()
        val result = VaticanGospelFetcher().parse(xml, requestedDay) as ReadingsResult.Success
        assertEquals(listOf("Isaías 11, 1-10", "Lucas 10, 21-24"), result.readings.sections.map { it.citation })
        assertTrue(result.readings.sections.all { it.text.isEmpty() })
    }

    @Test
    fun preservesTextlessReferencesWithinAReadingHeading() {
        val (sections, _) = VaticanGospelFetcher.split(
            "<p>A reading from the Letter of Saint Paul to the Philippians<br />1:18b-26</p>",
            AppLanguage.EN
        )
        assertTrue(sections.single().heading.endsWith("1:18b-26"))
        assertTrue(sections.single().text.isEmpty())
    }

    private fun page(canonical: String) = """
        <link rel="canonical" href="$canonical">
        <section class="section section--evidence"><h2>Lectura del Día</h2><p>Escritura.</p></section>
        <section class="section section--evidence"><h2>Las palabras de los Papas</h2>
            <p>Una oraci&oacute;n de confianza.</p><p><i>Papa Benedicto XVI, 7 de diciembre de 2011</i></p>
        </section>
    """.trimIndent()

    @Test
    fun recoversVaticanCommentaryWhenTheFeedFails() = runBlocking {
        val fetcher = VaticanGospelFetcher(
            rawLoader = { error("feed unavailable") },
            htmlLoader = { language, date ->
                assertEquals(AppLanguage.ES, language)
                assertEquals(requestedDay, date)
                page(datedUrl)
            }
        )
        val result = fetcher.today(AppLanguage.ES, requestedDay) as ReadingsResult.Success
        assertTrue(result.readings.sections.isEmpty())
        assertEquals(datedUrl, result.readings.link)
        assertEquals(requestedDay, result.readings.isoDate)
        assertEquals(AppLanguage.ES, result.readings.language)
        assertEquals("Una oración de confianza.\n\nPapa Benedicto XVI, 7 de diciembre de 2011", result.readings.commentary)
    }

    @Test
    fun keepsFeedReadingsWhenPageCanonicalDateOrHostIsWrong() = runBlocking {
        val xml = """
            <rss><channel><item><link>$datedUrl</link><description><![CDATA[
                <p>Lucas 10, 21-24</p>
                <p>Texto del Evangelio.</p>
            ]]></description></item></channel></rss>
        """.trimIndent()
        for (canonical in listOf(datedUrl.replace("/01.html", "/02.html"), datedUrl.replace("www.vaticannews.va", "example.org"))) {
            val fetcher = VaticanGospelFetcher(rawLoader = { xml }, htmlLoader = { _, _ -> page(canonical) })
            val result = fetcher.today(AppLanguage.ES, requestedDay) as ReadingsResult.Success
            assertEquals("Texto del Evangelio.", result.readings.sections.single().text)
            assertEquals(null, result.readings.commentary)
        }
    }
}
