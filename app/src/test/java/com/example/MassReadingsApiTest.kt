package com.example

import com.example.data.models.AppLanguage
import com.example.data.news.MassReadingsApi
import com.example.data.news.MassReadingsProvider
import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class MassReadingsApiTest {
    private val sunday = LocalDate.of(2026, 12, 6)

    @Test
    fun englishOnlyLoadsTheRequestedDayAndReadsVerseText() = runTest {
        val english = """
            {
              "2026-12-06": {"title":"Second Sunday of Advent","r":[
                {"l":"Reading 1","c":"Isaiah 40:1-2","b":"ISA","t":[[40,1,"One.","40:1"],[40,2,"Two.","40:2"]]},
                {"l":"Responsorial Psalm","c":"Psalm 85:9","b":"PSA","t":[[85,8,"Psalm.","85:9"]]},
                {"l":"Reading 2","c":"2 Peter 3:8","b":"2PE","t":[[3,8,"Second.","3:8"]]},
                {"l":"Gospel","c":"Mark 1:1","b":"MRK","t":[[1,1,"Gospel.","1:1"]]}
              ]}
            }
        """.trimIndent()
        val client = OkHttpClient.Builder().addInterceptor { chain ->
            val request = chain.request()
            assertEquals("https://ave-daily.vercel.app/data/readings/2026-12.json", request.url.toString())
            Response.Builder().request(request).protocol(Protocol.HTTP_1_1)
                .code(200).message("OK").body(english.toResponseBody()).build()
        }.build()
        val api = MassReadingsApi(client)
        val result = checkNotNull(api.load(AppLanguage.EN, sunday.toString()) { error("unused") })
        assertEquals(MassReadingsProvider.AVE, result.provider)
        assertEquals(sunday.toString(), result.isoDate)
        assertEquals("World English Bible", result.edition)
        assertEquals("https://bible.usccb.org/bible/readings/120626.cfm", result.link)
        assertEquals(listOf("First Reading", "Responsorial Psalm", "Second Reading", "Gospel"), result.sections.map { it.heading })
        assertEquals("One. Two.", result.sections.first().text)
        assertEquals("Psalm 85:9", result.sections[1].citation)
        assertNull(api.load(AppLanguage.EN, sunday.plusDays(1).toString()) { null })
        assertNull(api.load(AppLanguage.EN, "2026-12-32") { null })
    }

    @Test
    fun spanishUsesOnlyTheCitationsFromTheVerifiedDate() {
        val html = """
            <link href="https://lecturasdeldia.org/2026/12/06/" rel="canonical">
            <article data-date="2026-12-06">
              <h1>II Domingo de Adviento</h1>
              <section class="readings">
                ${spanishHeader("primera", "Primera Lectura", "Is 40, 1-5. 9-11")}
                ${spanishHeader("salmo", "Salmo Responsorial", "Sal 84, 9abc y 10 (R.: 8)")}
                ${spanishHeader("segunda", "Segunda Lectura", "2 Pe 3, 8-14")}
                ${spanishHeader("aclamacion", "Aclamación — Aleluya", "")}
                ${spanishHeader("evangelio", "Evangelio", "Mc 1, 1-8")}
              </section>
            </article>
        """.trimIndent()
        val result = checkNotNull(MassReadingsApi.spanish(html, sunday) { citation ->
            if (citation.startsWith("Is")) "Bundled passage." else null
        })
        assertEquals(MassReadingsProvider.LECTURAS_DEL_DIA, result.provider)
        assertEquals(listOf("Primera Lectura", "Salmo Responsorial", "Segunda Lectura", "Evangelio"), result.sections.map { it.heading })
        assertEquals("Sal 84, 9abc y 10 (R.: 8)", result.sections[1].citation)
        assertEquals(listOf("Bundled passage.", "", "", ""), result.sections.map { it.text })
        assertFalse(result.sections.any { "Source passage" in it.text })
        assertNull(MassReadingsApi.spanish(html.replace("data-date=\"2026-12-06\"", "data-date=\"2026-12-07\""), sunday) { null })
        assertNull(MassReadingsApi.spanish(html.replace("/2026/12/06/", "/2026/12/07/"), sunday) { null })
        assertNull(MassReadingsApi.spanish("<html lang=\"en\">$html</html>", sunday) { null })
    }

    @Test
    fun keepsDatedCitationsWhenThePassagesAreUnavailable() = runTest {
        val html = """
            <html lang="es-ES">
                <link rel="canonical" href="https://lecturasdeldia.org/2026/12/06/">
                <article data-date="2026-12-06"><h1>II Domingo de Adviento</h1><section class="readings">
                    ${spanishHeader("primera", "Primera Lectura", "Is 40, 1-5")}
                    ${spanishHeader("salmo", "Salmo Responsorial", "Sal 84, 9-10")}
                    ${spanishHeader("evangelio", "Evangelio", "Mc 1, 1-8")}
                </section></article>
            </html>
        """.trimIndent()
        val client = OkHttpClient.Builder().addInterceptor { chain ->
            Response.Builder().request(chain.request()).protocol(Protocol.HTTP_1_1)
                .code(200).message("OK").body(html.toResponseBody()).build()
        }.build()
        val readings = checkNotNull(MassReadingsApi(client).load(AppLanguage.ES, sunday.toString()) { null })
        assertEquals(sunday.toString(), readings.isoDate)
        assertEquals(listOf("Is 40, 1-5", "Sal 84, 9-10", "Mc 1, 1-8"), readings.sections.map { it.citation })
        assertFalse(readings.sections.any { it.text.isNotBlank() })
    }

    @Test
    fun portugueseKeepsProvidedPsalmTextAndDistinguishesThePalmProcession() {
        val json = """
            {"data":"21/03/2027","liturgia":"Domingo de Ramos da Paixão do Senhor","leituras":{
              "primeiraLeitura":[{"referencia":"Is 50, 4-7","texto":"Primeira."}],
              "segundaLeitura":[{"referencia":"Fl 2, 6-11","texto":"Segunda."}],
              "salmo":[{"referencia":"Sl 21","refrao":"Resposta.","texto":"Salmo."}],
              "evangelho":[
                {"referencia":"Mc 11,1-10 (Entrada em Jerusalém)","texto":"Procissão."},
                {"referencia":"Mc 14,1-15,47 (Paixão do Senhor)","texto":"Paixão."},
                {"referencia":"Mc 15, 1-39 (Paixão do Senhor - Mais breve)","texto":"Forma breve."}
              ],
              "extras":[]
            }}
        """.trimIndent()
        val date = LocalDate.of(2027, 3, 21)
        val result = checkNotNull(MassReadingsApi.portuguese(json, date))
        assertEquals(MassReadingsProvider.LITURGIA_DIARIA, result.provider)
        assertEquals("https://liturgia.up.railway.app/v2/?dia=21&mes=03&ano=2027", result.link)
        assertEquals(listOf("Evangelho da procissão", "Primeira Leitura", "Salmo responsorial", "Segunda Leitura", "Evangelho", "Evangelho"), result.sections.map { it.heading })
        assertEquals("Sl 21", result.sections[2].citation)
        assertEquals("R. Resposta.\n\nSalmo.", result.sections[2].text)
        assertEquals("Mc 15, 1-39 (Paixão do Senhor - Mais breve)", result.sections.last().citation)
        assertNull(MassReadingsApi.portuguese(json, date.plusDays(1)))
    }

    @Test
    fun spanishVigilKeepsInterleavedReadingsAndPutsFinalPsalmAfterTheEpistle() {
        val date = LocalDate.of(2027, 3, 27)
        val html = """
            <link rel="canonical" href="https://lecturasdeldia.org/2027/03/27/">
            <article data-date="2027-03-27">
              <h1>Vigilia Pascual</h1>
              <section class="readings">
                ${spanishHeader("lectura_1", "Lectura 1ª", "Gen 1, 1 — 2, 2")}
                ${spanishHeader("salmo_1", "Salmo Responsorial", "Sal 103, 1")}
                ${spanishHeader("lectura_7", "Lectura 7ª", "Ez 36, 16-17a")}
                ${spanishHeader("salmo_7", "Cántico", "Ex 15, 1b-2")}
                ${spanishHeader("salmo", "Salmo Responsorial", "Sal 117, 1-2")}
                ${spanishHeader("segunda", "Epístola", "Rom 6, 3-11")}
                ${spanishHeader("evangelio", "Evangelio", "Mc 16, 1-7")}
              </section>
            </article>
        """.trimIndent()
        val result = MassReadingsApi.spanish(html, date) { null }
        assertNotNull(result)
        assertEquals(
            listOf("Lectura 1ª", "Salmo Responsorial", "Lectura 7ª", "Cántico", "Epístola", "Salmo Responsorial", "Evangelio"),
            result?.sections?.map { it.heading }
        )
    }

    @Test
    fun portugueseVigilInterleavesTheApiGroupsUsingTheirNamedSlots() {
        fun reading(citation: String, type: String? = null): String {
            val kind = type?.let { ",\"tipo\":\"$it\"" }.orEmpty()
            return """{"referencia":"$citation","texto":"Passage."$kind}"""
        }
        val psalms = (1..8).joinToString(",") { reading("Sl $it") }
        val extras = listOf(
            reading("Rm 6, 3-11", "Epístola"),
            reading("Ez 36, 16-28", "Sétima Leitura"),
            reading("Is 55, 1-11", "Quinta Leitura"),
            reading("Bar 3, 9-15", "Sexta Leitura"),
            reading("Ex 14, 15-31", "Terceira Leitura"),
            reading("Is 54, 5-14", "Quarta Leitura")
        ).joinToString(",")
        val json = """
            {"data":"04/04/2026","liturgia":"Sábado Santo - Vigília Pascal","leituras":{
              "primeiraLeitura":[${reading("Gn 1, 1-2, 2")}],
              "segundaLeitura":[${reading("Gn 22, 1-18")}],
              "salmo":[$psalms],
              "evangelho":[${reading("Mt 28, 1-10")}],
              "extras":[$extras]
            }}
        """.trimIndent()
        val result = checkNotNull(MassReadingsApi.portuguese(json, LocalDate.of(2026, 4, 4)))
        assertEquals(
            listOf("Gn 1, 1-2, 2", "Sl 1", "Gn 22, 1-18", "Sl 2", "Ex 14, 15-31", "Sl 3", "Is 54, 5-14",
                "Sl 4", "Is 55, 1-11", "Sl 5", "Bar 3, 9-15", "Sl 6", "Ez 36, 16-28", "Sl 7", "Rm 6, 3-11",
                "Sl 8", "Mt 28, 1-10"),
            result.sections.map { it.citation }
        )
    }

    private fun spanishHeader(slot: String, label: String, citation: String) = """
        <div class="reading">
          <button class="reading-header" aria-controls="text-$slot">
            <span class="reading-label">$label</span>
            <span class="reading-cita">$citation</span>
          </button>
          <div id="text-$slot" class="reading-text">Source passage.</div>
        </div>
    """.trimIndent()
}
