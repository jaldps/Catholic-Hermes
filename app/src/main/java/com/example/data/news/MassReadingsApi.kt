package com.example.data.news

import com.example.data.diagnostics.AppLog
import com.example.data.diagnostics.LogEvent
import com.example.data.models.AppLanguage
import com.example.data.network.awaitText
import com.squareup.moshi.JsonDataException
import com.squareup.moshi.JsonReader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okio.Buffer
import java.io.IOException
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

internal enum class MassReadingsProvider(val language: AppLanguage) {
    AVE(AppLanguage.EN), LECTURAS_DEL_DIA(AppLanguage.ES), LITURGIA_DIARIA(AppLanguage.PT);

    companion object {
        fun forLanguage(language: AppLanguage): MassReadingsProvider = entries.first { it.language == language }
    }
}

internal data class ApiMassReadings(
    val provider: MassReadingsProvider,
    val title: String,
    val link: String,
    val sections: List<MassSection>,
    val edition: String? = null,
    val fromCache: Boolean = false,
    val isoDate: String? = null
)

internal class MassReadingsApi(
    private val client: OkHttpClient = VaticanNewsFetcher.defaultClient(),
    private val cache: VaticanReadingsCache? = null
) {
    /** Provider calendars, keyed by the requested civil date in the selected language. */
    suspend fun load(
        language: AppLanguage,
        date: String,
        resolvePassage: (String) -> String?
    ): ApiMassReadings? = withContext(Dispatchers.IO) {
        if (!ISO_DATE.matches(date)) return@withContext null
        val day = try {
            LocalDate.parse(date)
        } catch (_: DateTimeParseException) {
            return@withContext null
        }
        val provider = MassReadingsProvider.forLanguage(language)
        val url = when (provider) {
            MassReadingsProvider.AVE -> "https://ave-daily.vercel.app/data/readings/${date.take(7)}.json"
            MassReadingsProvider.LECTURAS_DEL_DIA -> spanishPage(date)
            MassReadingsProvider.LITURGIA_DIARIA -> portugueseEndpoint(day)
        }
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "SanctaFides/1.0 (Catholic companion app)")
            .build()
        fun parse(body: String): ApiMassReadings? = try {
            when (provider) {
                MassReadingsProvider.AVE -> english(body, day)
                MassReadingsProvider.LECTURAS_DEL_DIA -> spanish(body, day, resolvePassage)
                MassReadingsProvider.LITURGIA_DIARIA -> portuguese(body, day)
            }
        } catch (error: IOException) {
            AppLog.failure(LogEvent.READINGS_PARSE, error)
            null
        } catch (error: JsonDataException) {
            AppLog.failure(LogEvent.READINGS_PARSE, error)
            null
        }
        val body = client.awaitText(request)
        val live = body?.let(::parse)
        val cached = if (live?.sections?.any { it.text.isNotBlank() } == true) null
        else cache?.readApi(language, date)?.let(::parse)?.copy(fromCache = true)
        currentCoroutineContext().ensureActive()
        if (cached?.sections?.any { it.text.isNotBlank() } == true) return@withContext cached
        if (body != null && live != null) cache?.writeApi(language, date, body)
        live ?: cached
    }

    companion object {
        private val ISO_DATE = Regex("""\d{4}-\d{2}-\d{2}""")
        private val PORTUGUESE_DATE = DateTimeFormatter.ofPattern("dd/MM/uuuu", Locale.ROOT)
        private val HTML = Regex("""<html\b([^>]*)>""", RegexOption.IGNORE_CASE)
        private val LINK = Regex("""<link\b([^>]*)>""", RegexOption.IGNORE_CASE)
        private val ARTICLE = element("article")
        private val SECTION = element("section")
        private val BUTTON = element("button")
        private val SPAN = element("span")
        private val H1 = element("h1")
        private val TAG = Regex("<[^>]*>")
        private val ENTITY = Regex("""&(#\d+|#[xX][0-9a-fA-F]+|amp|quot|apos|nbsp|lt|gt);""")
        private val SPACES = Regex("""[\s\u00a0]+""")
        private val SPANISH_ORDINAL = Regex("""text-lectura_[1-7]""")
        private val SPANISH_PSALM = Regex("""text-salmo(?:_[1-7])?""")
        private val PORTUGUESE_VIGIL_LESSONS = listOf(
            "Terceira Leitura", "Quarta Leitura", "Quinta Leitura", "Sexta Leitura", "Sétima Leitura", "Epístola"
        )

        private fun spanishPage(date: String) =
            "https://lecturasdeldia.org/${date.replace('-', '/')}/"

        private fun portugueseEndpoint(date: LocalDate): String {
            val (day, month, year) = date.format(PORTUGUESE_DATE).split('/')
            return "https://liturgia.up.railway.app/v2/?dia=$day&mes=$month&ano=$year"
        }

        internal fun english(json: String, date: LocalDate): ApiMassReadings? {
            val day = jsonObject(json)?.get(date.toString()) as? Map<*, *> ?: return null
            val title = day.string("title") ?: return null
            val readings = day["r"] as? List<*> ?: return null
            val sections = mutableListOf<MassSection>()
            for (reading in readings) {
                val item = reading as? Map<*, *> ?: return null
                val label = item.string("l") ?: return null
                val citation = item.string("c") ?: return null
                val heading = when (label) {
                    "Reading", "Reading 1" -> "First Reading"
                    "Reading 2" -> "Second Reading"
                    "Responsorial Psalm" -> {
                        val book = item.string("b")
                        if (book == null || book == "PSA") label else "Canticle"
                    }
                    else -> label
                }
                sections += MassSection(heading, citation, englishPassage(item["t"]))
            }
            if (sections.firstOrNull()?.heading != "First Reading" ||
                sections.none { it.heading == "Responsorial Psalm" || it.heading == "Canticle" } ||
                sections.none { it.heading == "Gospel" }) return null
            // This is the dated calendar link Ave uses beside its World English Bible text.
            val (year, month, dayOfMonth) = date.toString().split('-')
            val link = "https://bible.usccb.org/bible/readings/$month$dayOfMonth${year.takeLast(2)}.cfm"
            return ApiMassReadings(
                MassReadingsProvider.AVE, title, link, sections, "World English Bible", isoDate = date.toString()
            )
        }

        private fun englishPassage(rawVerses: Any?): String {
            val verses = rawVerses as? List<*> ?: return ""
            val passage = verses.map { entry ->
                val verse = entry as? List<*> ?: return ""
                if (verse.getOrNull(0) !is Number || verse.getOrNull(1) !is Number) return ""
                (verse.getOrNull(2) as? String)?.trim()?.takeIf { it.isNotEmpty() } ?: return ""
            }
            return passage.joinToString(" ")
        }

        internal fun spanish(
            html: String,
            date: LocalDate,
            resolvePassage: (String) -> String?
        ): ApiMassReadings? {
            val url = spanishPage(date.toString())
            val language = HTML.find(html)?.attribute("lang")?.trim()?.takeIf { it.isNotEmpty() }
            if (language != null && Locale.forLanguageTag(language).language != AppLanguage.ES.code) return null
            val canonical = LINK.findAll(html).firstOrNull { it.attribute("rel") == "canonical" }
            if (canonical?.attribute("href") != url) return null
            val article = ARTICLE.findAll(html).firstOrNull { it.attribute("data-date") == date.toString() }
                ?.contents ?: return null
            val title = H1.find(article)?.contents?.plainHtml()?.takeIf { it.isNotBlank() } ?: return null
            val body = SECTION.findAll(article).firstOrNull { it.hasClass("readings") }?.contents ?: return null

            // Read the headers with references. The site's reading bodies are CEE text.
            val citations = BUTTON.findAll(body).filter { it.hasClass("reading-header") }.mapNotNull { button ->
                val slot = button.attribute("aria-controls") ?: return@mapNotNull null
                val spans = SPAN.findAll(button.contents).toList()
                val label = spans.firstOrNull { it.hasClass("reading-label") }?.contents?.plainHtml()
                    ?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                val citation = spans.firstOrNull { it.hasClass("reading-cita") }?.contents?.plainHtml()
                    ?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                // On some days the response is a canticle (1 Sam 2, Lk 1, Is 12): the site still calls it a psalm.
                val canticle = SPANISH_PSALM.matches(slot) &&
                    massCitationReference(citation, wholeVerses = true)?.let { it.bookId != "psa" } == true
                slot to MassSection(if (canticle) "Cántico" else label, citation, resolvePassage(citation).orEmpty())
            }.toMutableList()
            if (citations.none { (slot) -> slot == "text-primera" || SPANISH_ORDINAL.matches(slot) } ||
                citations.none { (slot) -> SPANISH_PSALM.matches(slot) } ||
                citations.none { (slot) -> slot == "text-evangelio" }) return null
            if (citations.any { (slot) -> slot == "text-lectura_7" }) {
                // The unnumbered Psalm 117 is the response to the Epistle at the Easter Vigil.
                val psalm = citations.indexOfFirst { (slot) -> slot == "text-salmo" }
                val epistle = citations.indexOfFirst { (slot) -> slot == "text-segunda" }
                if (psalm in 0 until epistle) citations.add(epistle, citations.removeAt(psalm))
            }
            return ApiMassReadings(
                MassReadingsProvider.LECTURAS_DEL_DIA, title, url, citations.map { it.second }, "Biblia Platense",
                isoDate = date.toString()
            )
        }

        internal fun portuguese(json: String, date: LocalDate): ApiMassReadings? {
            val root = jsonObject(json) ?: return null
            if (root.string("data") != date.format(PORTUGUESE_DATE)) return null
            val title = root.string("liturgia") ?: return null
            val readings = root["leituras"] as? Map<*, *> ?: return null
            val first = readings.portugueseSections("primeiraLeitura", "Primeira Leitura")
            val psalms = readings.portugueseSections("salmo", "Salmo responsorial").map {
                if (it.citation.startsWith("Sl ", ignoreCase = true)) it else it.copy(heading = "Cântico")
            }
            val second = readings.portugueseSections("segundaLeitura", "Segunda Leitura")
            val gospel = readings.portugueseSections("evangelho", "Evangelho")
            val extras = readings.portugueseSections("extras", null)
            if (first.isEmpty() || psalms.isEmpty() || gospel.isEmpty()) return null

            val sections = if (title.contains("Vigília Pascal", ignoreCase = true)) {
                orderPortugueseVigil(first, psalms, second, gospel, extras) ?: return null
            } else {
                val (procession, massGospel) = gospel.partition {
                    it.citation.contains("Entrada em Jerusal", ignoreCase = true)
                }
                if (massGospel.isEmpty()) return null
                val (announcements, other) = extras.partition {
                    it.heading.startsWith("Anúncio", ignoreCase = true)
                }
                announcements + procession.map { it.copy(heading = "Evangelho da procissão") } +
                    first.markAlternativeReadings() + psalms + second.markAlternativeReadings() +
                    other + massGospel.markAlternativeReadings()
            }
            return ApiMassReadings(
                MassReadingsProvider.LITURGIA_DIARIA, title, portugueseEndpoint(date), sections, isoDate = date.toString()
            )
        }

        private fun orderPortugueseVigil(
            first: List<MassSection>,
            psalms: List<MassSection>,
            second: List<MassSection>,
            gospel: List<MassSection>,
            extras: List<MassSection>
        ): List<MassSection>? {
            // v2 groups the seven Old Testament readings and the Epistle under separate keys.
            val (proclamation, other) = extras.partition { it.citation.isEmpty() }
            if (second.isEmpty() || psalms.size != 8) return null
            val lessons = PORTUGUESE_VIGIL_LESSONS.map { heading ->
                other.singleOrNull { it.heading == heading } ?: return null
            }
            return buildList {
                addAll(proclamation)
                addAll(first)
                add(psalms[0])
                addAll(second)
                add(psalms[1])
                lessons.dropLast(1).forEachIndexed { index, lesson ->
                    add(lesson)
                    add(psalms[index + 2])
                }
                add(lessons.last())
                add(psalms[7])
                addAll(gospel)
            }
        }

        private fun Map<*, *>.portugueseSections(key: String, heading: String?): List<MassSection> =
            (get(key) as? List<*>).orEmpty().mapNotNull { row ->
                val reading = row as? Map<*, *> ?: return@mapNotNull null
                val title = heading ?: reading.string("tipo") ?: reading.string("titulo") ?: return@mapNotNull null
                val citation = reading.string("referencia").orEmpty()
                if (heading != null && citation.isEmpty()) return@mapNotNull null
                val text = reading.string("texto").orEmpty()
                val refrain = reading.string("refrao")
                val passage = if (text.isNotEmpty() && refrain != null) "R. $refrain\n\n$text" else text
                MassSection(title, citation, passage)
            }

        private fun List<MassSection>.markAlternativeReadings(): List<MassSection> =
            mapIndexed { index, section ->
                if (index == 0 || section.citation.endsWith(')')) section
                else section.copy(heading = "${section.heading} — alternativa")
            }

        private fun jsonObject(text: String): Map<*, *>? =
            JsonReader.of(Buffer().writeUtf8(text)).use { reader ->
                val value = reader.readJsonValue() as? Map<*, *>
                value.takeIf { reader.peek() == JsonReader.Token.END_DOCUMENT }
            }

        private fun Map<*, *>.string(key: String): String? =
            (get(key) as? String)?.trim()?.takeIf { it.isNotEmpty() }

        private fun element(name: String) =
            Regex("""<$name\b([^>]*)>(.*?)</$name\s*>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))

        private val ATTRIBUTES = Regex("""([^\s=]+)\s*=\s*(?:"([^"]*)"|'([^']*)'|([^\s"'`=<>]+))""")
        private fun MatchResult.attribute(name: String): String? =
            ATTRIBUTES.findAll(groupValues[1]).firstOrNull { it.groupValues[1].equals(name, ignoreCase = true) }
                ?.let { it.groups[2]?.value ?: it.groups[3]?.value ?: it.groups[4]?.value }

        private val MatchResult.contents: String get() = groupValues[2]
        private fun MatchResult.hasClass(name: String): Boolean =
            attribute("class")?.split(SPACES)?.contains(name) == true

        private fun String.plainHtml(): String = replace(TAG, "").replace(ENTITY) { match ->
            val entity = match.groupValues[1]
            when (entity) {
                "amp" -> "&"
                "quot" -> "\""
                "apos" -> "'"
                "nbsp" -> " "
                "lt" -> "<"
                "gt" -> ">"
                else -> {
                    val code = if (entity.startsWith("#x", ignoreCase = true)) entity.drop(2).toIntOrNull(16)
                    else entity.drop(1).toIntOrNull()
                    if (code != null && Character.isValidCodePoint(code)) String(Character.toChars(code))
                    else match.value
                }
            }
        }.replace(SPACES, " ").trim()
    }
}
