package com.example.data.news

import com.example.data.diagnostics.LogEvent
import com.example.data.diagnostics.AppLog
import com.example.data.models.AppLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader
import java.time.LocalDate
import kotlinx.coroutines.CancellationException

/** One reading of the day: its heading, its citation, and its text. */
data class MassSection(
    val heading: String,
    val citation: String,
    val text: String
)

/** The readings Vatican News publishes for one day. */
data class VaticanDailyReadings(
    val title: String,
    val publishedAt: String,
    val link: String,
    val sections: List<MassSection>,
    /** The Pope's words that follow the Gospel, with their attribution; shown apart from Scripture. */
    val commentary: String? = null
)

sealed interface ReadingsResult {
    data class Success(val readings: VaticanDailyReadings) : ReadingsResult
    data class Failure(val reason: String) : ReadingsResult
}

/**
 * Reads the day's Mass readings from the Vatican's own feed.
 *
 * The readings page itself fills its content in with JavaScript and shows a
 * cookie banner that covers half the screen and cannot be dismissed from a
 * WebView, so the page is not used. The same text is published per language as
 * an RSS feed, one item per day, which is read and rendered natively instead.
 */
class VaticanGospelFetcher(
    private val client: OkHttpClient = VaticanNewsFetcher.defaultClient(),
    private val cache: VaticanReadingsCache? = null,
    /** Replaces the HTTP request (tests); returns the raw feed or throws. */
    private val rawLoader: ((AppLanguage) -> String)? = null
) {

    companion object {
        private const val TIMEOUT_MS = 20_000L

        fun feedUrl(language: AppLanguage): String = when (language) {
            AppLanguage.ES -> "https://www.vaticannews.va/content/vaticannews/es/evangelio-de-hoy.rss.xml"
            AppLanguage.EN -> "https://www.vaticannews.va/content/vaticannews/en/word-of-the-day.rss.xml"
            AppLanguage.PT -> "https://www.vaticannews.va/content/vaticannews/pt/palavra-do-dia.rss.xml"
        }

        /** The day's readings page, for opening in a browser. */
        fun pageUrl(language: AppLanguage): String = when (language) {
            AppLanguage.ES -> "https://www.vaticannews.va/es/evangelio-de-hoy.html"
            AppLanguage.EN -> "https://www.vaticannews.va/en/word-of-the-day.html"
            AppLanguage.PT -> "https://www.vaticannews.va/pt/palavra-do-dia.html"
        }

        // How each language opens a reading. Spanish then gives the citation a
        // line of its own; English and Portuguese end the heading with it.
        private val HEADING = Regex(
            "^(Lectura|Lecturas|Salmo|Evangelio|Aleluya|Secuencia" +
                "|(Primera|Segunda|Tercera)\\s+lectura|(Comienzo|Principio)\\s+del\\s+(libro|santo\\s+evangelio|evangelio)" +
                "|A reading|Reading|(First|Second|Third)\\s+Reading|The beginning of|From the Gospel|The Gospel|Responsorial|Psalm|Alleluia" +
                "|Leitura|(Primeira|Segunda|Terceira)\\s+Leitura|(Início|Começo|Princípio)\\s+do\\s+(livro|santo\\s+Evangelho|Evangelho)" +
                "|Proclamação|Evangelho|Salmo responsorial)\\b",
            RegexOption.IGNORE_CASE
        )

        // "Filipenses 1, 18-26", "Lucas 14, 1. 7-11", "1 Juan 3, 1-2".
        private val CITATION = Regex("^[1-3]?\\s?\\p{L}[\\p{L} .]{1,30}\\s\\d{1,3}[,:].{0,40}$")

        /**
         * Splits one day's HTML description into readings. Exposed so the
         * parsing can be tested against a captured feed without the network.
         */
        fun sectionsFrom(descriptionHtml: String, language: AppLanguage = AppLanguage.ES): List<MassSection> =
            split(descriptionHtml, language).first

        // "(Papa Francisco, Ángelus, 28 de noviembre de 2021)", "(Pope Leo XIV, Homily, 15 July 2025)".
        private val ATTRIBUTION = Regex("\\([^()]{3,200}\\d{4}\\)\\s*\\.?$")

        /**
         * The readings, and apart from them the Pope's words that close the day's item.
         * In the feed every Scripture paragraph follows a line break, while the commentary is
         * glued to the end of the Gospel ("</p><p>") and ends with its attribution and year.
         * Without both signs nothing is split off.
         */
        fun split(descriptionHtml: String, language: AppLanguage = AppLanguage.ES): Pair<List<MassSection>, String?> {
            data class Para(val text: String, val glued: Boolean)
            val all = Regex("<p[^>]*>(.*?)</p>", RegexOption.DOT_MATCHES_ALL)
                .findAll(descriptionHtml)
                .map { m -> Para(m.groupValues[1].stripHtml(), m.range.first >= 4 && descriptionHtml.startsWith("</p>", m.range.first - 4)) }
                .filter { it.text.isNotBlank() }
                .toList()
            fun isLabel(t: String) = t.length < 160 && (HEADING.containsMatchIn(t) || (t.length < 60 && CITATION.matches(t)))
            // The first glued paragraph after the Gospel's own heading or citation.
            val lastLabel = all.indexOfLast { isLabel(it.text) }
            val start = all.indices.firstOrNull { it > lastLabel && all[it].glued } ?: -1
            val commentaryAt = start.takeIf {
                it > 0 && ATTRIBUTION.containsMatchIn(all.last().text) && !isLabel(all[it].text) &&
                    // The Gospel itself has a body before the commentary begins.
                    all.subList(0, it).let { before -> before.isNotEmpty() && !isLabel(before.last().text) }
            }
            val paragraphs = (if (commentaryAt != null) all.subList(0, commentaryAt) else all).map { it.text }
            val commentary = commentaryAt?.let { all.subList(it, all.size).joinToString("\n\n") { p -> p.text } }

            val sections = mutableListOf<MassSection>()
            var heading: String? = null
            var citation = ""
            val body = StringBuilder()

            fun flush() {
                val h = heading ?: return
                sections += MassSection(h, citation, body.toString().trim())
                body.clear()
                citation = ""
            }

            for (p in paragraphs) {
                when {
                    HEADING.containsMatchIn(p) && p.length < 160 -> {
                        flush()
                        heading = p
                    }
                    // Some days (30-nov-2026 in Spanish) omit the "Lectura de…" line and open each
                    // reading with its citation alone: start the reading there with a plain label.
                    p.length < 60 && CITATION.matches(p) && (heading == null || (citation.isNotEmpty() && body.isNotEmpty())) -> {
                        flush()
                        heading = impliedHeading(p, language)
                        citation = p
                    }
                    heading != null && citation.isEmpty() && body.isEmpty() &&
                        p.length < 60 && CITATION.matches(p) -> citation = p
                    heading != null -> {
                        if (body.isNotEmpty()) body.append("\n\n")
                        body.append(p)
                    }
                }
            }
            flush()
            return sections.filter { it.text.isNotBlank() } to commentary
        }

        // Full names and the usual abbreviations, optionally after "San / São / St." ("Jo" never matches "Job 1").
        private val GOSPEL_BOOK = Regex(
            "^((San|São|Sao|St\\.?|Saint)\\s+)?(Mateo|Marcos|Lucas|Juan|Matthew|Mark|Luke|John|Mateus|João|Joao|Mt|Mc|Mk|Lc|Lk|Jn|Jo)\\.?\\s+\\d",
            RegexOption.IGNORE_CASE
        )
        private val PSALM_BOOK = Regex("^(Salmo|Sal|Psalm|Ps|Sl)\\.?\\s+\\d", RegexOption.IGNORE_CASE)

        private fun impliedHeading(citation: String, language: AppLanguage): String {
            val c = citation.trim()
            val gospel = GOSPEL_BOOK.containsMatchIn(c)
            val psalm = !gospel && PSALM_BOOK.containsMatchIn(c)
            return when (language) {
                AppLanguage.ES -> if (gospel) "Evangelio" else if (psalm) "Salmo responsorial" else "Lectura"
                AppLanguage.EN -> if (gospel) "Gospel" else if (psalm) "Responsorial Psalm" else "Reading"
                AppLanguage.PT -> if (gospel) "Evangelho" else if (psalm) "Salmo responsorial" else "Leitura"
            }
        }

        private fun String.stripHtml(): String =
            replace(Regex("<[^>]*>"), " ")
                .replace("&nbsp;", " ")
                .replace(Regex("&([a-zA-Z]+|#\\d+|#[xX][0-9a-fA-F]+);")) { decode(it.value) }
                .replace(Regex("\\s+"), " ")
                .trim()

        // The feed escapes accented letters as named entities (&aacute;). This
        // covers every one Spanish and Portuguese text uses, plus numeric forms,
        // without relying on android.text.Html.
        private val NAMED = mapOf(
            "amp" to "&", "quot" to "\"", "apos" to "'", "lt" to "<", "gt" to ">",
            "nbsp" to " ", "laquo" to "«", "raquo" to "»", "ldquo" to "“", "rdquo" to "”",
            "lsquo" to "‘", "rsquo" to "’", "mdash" to "—", "ndash" to "–", "hellip" to "…",
            "iexcl" to "¡", "iquest" to "¿", "ordf" to "ª", "ordm" to "º", "middot" to "·",
            "aacute" to "á", "eacute" to "é", "iacute" to "í", "oacute" to "ó", "uacute" to "ú",
            "Aacute" to "Á", "Eacute" to "É", "Iacute" to "Í", "Oacute" to "Ó", "Uacute" to "Ú",
            "agrave" to "à", "egrave" to "è", "Agrave" to "À",
            "acirc" to "â", "ecirc" to "ê", "ocirc" to "ô", "Acirc" to "Â", "Ecirc" to "Ê", "Ocirc" to "Ô",
            "atilde" to "ã", "otilde" to "õ", "Atilde" to "Ã", "Otilde" to "Õ",
            "ntilde" to "ñ", "Ntilde" to "Ñ", "ccedil" to "ç", "Ccedil" to "Ç",
            "uuml" to "ü", "Uuml" to "Ü", "iuml" to "ï"
        )

        private fun decode(entity: String): String {
            val name = entity.substring(1, entity.length - 1)
            return when {
                name.startsWith("#x") || name.startsWith("#X") ->
                    name.substring(2).toIntOrNull(16)?.let { String(Character.toChars(it)) } ?: entity
                name.startsWith("#") ->
                    name.substring(1).toIntOrNull()?.let { String(Character.toChars(it)) } ?: entity
                else -> NAMED[name] ?: entity
            }
        }
    }

    /** Readings for the requested civil date; an absent day is unavailable. */
    suspend fun today(language: AppLanguage, isoDate: String): ReadingsResult =
        withContext(Dispatchers.IO) {
            withTimeoutOrNull(TIMEOUT_MS) { fetch(language, isoDate) }
                ?: ReadingsResult.Failure("timed out")
        }

    /** Network first, then the cache for that date; the caller falls back to bundled text. */
    private fun fetch(language: AppLanguage, isoDate: String): ReadingsResult {
        val live = fetchLive(language, isoDate)
        if (live is ReadingsResult.Success) return live
        val cached = cache?.read(language, isoDate)?.let { parse(it, isoDate, language) }
        return if (cached is ReadingsResult.Success) cached else live
    }

    private fun fetchLive(language: AppLanguage, isoDate: String): ReadingsResult = runCatching {
        val body = rawLoader?.invoke(language) ?: run {
            val request = Request.Builder()
                .url(feedUrl(language))
                .header("User-Agent", "SanctaFides/1.0 (Catholic companion app)")
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@runCatching ReadingsResult.Failure("HTTP ${response.code}")
                response.body?.string() ?: return@runCatching ReadingsResult.Failure("empty response")
            }
        }
        parse(body, isoDate, language).also { if (it is ReadingsResult.Success) cache?.write(language, isoDate, body) }
    }.getOrElse {
        if (it is CancellationException) throw it
        AppLog.failure(LogEvent.READINGS_FEED,it)
        ReadingsResult.Failure(it.message ?: it::class.java.simpleName)
    }

    /** The dated link identifies the liturgical day; publication time may differ. */
    fun parse(xml: String, isoDate: String, language: AppLanguage = AppLanguage.ES): ReadingsResult {
        val date = runCatching { LocalDate.parse(isoDate) }.getOrNull()
            ?: return ReadingsResult.Failure("invalid requested date")
        val items = runCatching { items(xml) }.getOrElse {
            AppLog.failure(LogEvent.READINGS_PARSE,it)
            return ReadingsResult.Failure("invalid readings feed")
        }
        if (items.isEmpty()) return ReadingsResult.Failure("no readings in feed")
        val datePath = date.toString().replace('-', '/')
        val datedPath = Regex("/" + Regex.escape(datePath) + "(?:\\.html)?(?:[?#].*)?$")
        val chosen = items.firstOrNull { datedPath.containsMatchIn(it.link) }
            ?: return ReadingsResult.Failure("readings unavailable for $isoDate")
        val (sections, commentary) = split(chosen.description, language)
        if (sections.isEmpty()) {
            // A change in the feed's layout should show up in the error report.
            AppLog.failure(LogEvent.READINGS_PARSE, level = com.example.data.diagnostics.LogLevel.WARN)
            return ReadingsResult.Failure("no readings in item")
        }
        return ReadingsResult.Success(
            VaticanDailyReadings(chosen.title, chosen.date, chosen.link, sections, commentary)
        )
    }

    private data class RawItem(val title: String, val date: String, val link: String, val description: String)

    private fun items(xml: String): List<RawItem> {
        val parser = XmlPullParserFactory.newInstance().newPullParser()
        parser.setInput(StringReader(xml))
        val out = mutableListOf<RawItem>()
        var inItem = false
        var current = ""
        var title = ""; var date = ""; var link = ""; var description = ""
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> {
                    current = parser.name.orEmpty()
                    if (current.equals("item", true)) {
                        inItem = true
                        title = ""; date = ""; link = ""; description = ""
                    }
                }
                XmlPullParser.TEXT, XmlPullParser.CDSECT -> if (inItem) {
                    val t = parser.text.orEmpty()
                    when {
                        current.equals("title", true) -> title += t
                        current.equals("pubDate", true) -> date += t
                        current.equals("link", true) -> link += t
                        current.equals("description", true) -> description += t
                    }
                }
                XmlPullParser.END_TAG -> {
                    if (parser.name.equals("item", true)) {
                        inItem = false
                        out += RawItem(title.trim(), date.trim(), link.trim(), description)
                    }
                    current = ""
                }
            }
            event = parser.next()
        }
        return out
    }
}
