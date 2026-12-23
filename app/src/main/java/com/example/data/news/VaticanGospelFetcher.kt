package com.example.data.news

import com.example.data.diagnostics.LogEvent
import com.example.data.diagnostics.AppLog
import com.example.data.models.AppLanguage
import com.example.data.network.awaitText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.OkHttpClient
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Request
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader
import java.time.LocalDate
import java.util.Locale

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
    val commentary: String? = null,
    val commentaryFromPapalSection: Boolean = false,
    val fromCache: Boolean = false,
    /** The commentary's feed sections when they differ from the displayed feed readings. */
    val commentarySections: List<MassSection>? = null,
    val isoDate: String? = null,
    val language: AppLanguage? = null
)

sealed interface ReadingsResult {
    data class Success(val readings: VaticanDailyReadings) : ReadingsResult
    data class Failure(val reason: String) : ReadingsResult
}

/**
 * Reads the day's Mass readings from the Vatican's feed, and checks the dated
 * Vatican News page when the feed lacks the Pope's words.
 */
class VaticanGospelFetcher(
    private val client: OkHttpClient = VaticanNewsFetcher.defaultClient(),
    private val cache: VaticanReadingsCache? = null,
    /** Replaces the HTTP request (tests); returns the raw feed or throws. */
    private val rawLoader: ((AppLanguage) -> String)? = null,
    /** Replaces the dated Vatican News page request in tests. */
    private val htmlLoader: ((AppLanguage, String) -> String)? = null
) {
    private val vaticanClient by lazy { client.newBuilder().followRedirects(false).build() }

    companion object {
        private const val TIMEOUT_MS = 20_000L
        private const val PAGE_TIMEOUT_MS = 4_000L

        fun feedUrl(language: AppLanguage): String = when (language) {
            AppLanguage.ES -> "https://www.vaticannews.va/es/evangelio-de-hoy.rss.xml"
            AppLanguage.EN -> "https://www.vaticannews.va/en/word-of-the-day.rss.xml"
            AppLanguage.PT -> "https://www.vaticannews.va/pt/palavra-do-dia.rss.xml"
        }

        /** The day's readings page, for opening in a browser. */
        fun pageUrl(language: AppLanguage): String = when (language) {
            AppLanguage.ES -> "https://www.vaticannews.va/es/evangelio-de-hoy.html"
            AppLanguage.EN -> "https://www.vaticannews.va/en/word-of-the-day.html"
            AppLanguage.PT -> "https://www.vaticannews.va/pt/palavra-do-dia.html"
        }

        /** Exact-date Vatican News page for attribution and browser links. */
        fun pageUrl(language: AppLanguage, date: LocalDate): String =
            pageUrl(language).removeSuffix(".html") + "/" + date.toString().replace('-', '/') + ".html"

        private val LINK_TAG = Regex("<link\\b[^>]*>", RegexOption.IGNORE_CASE)
        private val CANONICAL_REL = Regex("""\brel=["']canonical["']""", RegexOption.IGNORE_CASE)
        private val HREF = Regex("""\bhref=["']([^"']+)["']""", RegexOption.IGNORE_CASE)
        private val HTML_LANGUAGE = Regex("""<html\b[^>]*\s+lang\s*=\s*["']([^"']+)["']""", RegexOption.IGNORE_CASE)
        private val EVIDENCE_SECTION =
            Regex("""<section\b[^>]*\bclass=["'][^"']*\bsection--evidence\b[^"']*["'][^>]*>(.*?)</section>""", RegexOption.DOT_MATCHES_ALL)
        private val SECTION_HEADING = Regex("<h2[^>]*>(.*?)</h2>", RegexOption.DOT_MATCHES_ALL)
        private val PARAGRAPH = Regex("<p[^>]*>(.*?)</p>", RegexOption.DOT_MATCHES_ALL)

        private fun commentaryFromPage(html: String, language: AppLanguage, url: String): String? {
            val declaredLanguage = HTML_LANGUAGE.find(html)?.groupValues?.get(1)
            if (declaredLanguage != null && !language.matchesTag(declaredLanguage)) return null
            val canonical = LINK_TAG.findAll(html).firstOrNull { CANONICAL_REL.containsMatchIn(it.value) }
                ?.let { HREF.find(it.value)?.groupValues?.get(1) }
            if (canonical != url) return null
            // Vatican News has used both singular and plural headings in each language.
            val headings = when (language) {
                AppLanguage.ES -> setOf("Las palabras de los Papas", "Palabras del Santo Padre", "Las palabras del Santo Padre")
                AppLanguage.EN -> setOf("The words of the Popes", "Words of the Holy Father", "The words of the Holy Father")
                AppLanguage.PT -> setOf("As palavras dos Papas", "Palavras do Santo Padre", "As palavras do Santo Padre")
            }
            val section = EVIDENCE_SECTION.findAll(html).map { it.groupValues[1] }.firstOrNull {
                val heading = SECTION_HEADING.find(it)?.groupValues?.get(1)?.stripHtml()
                headings.any { label -> label.equals(heading, ignoreCase = true) }
            } ?: return null
            return PARAGRAPH.findAll(section).map { it.groupValues[1].stripHtml() }
                .filter { it.isNotBlank() }.joinToString("\n\n").takeIf { it.isNotBlank() }
        }

        private fun AppLanguage.matchesTag(tag: String): Boolean = Locale.forLanguageTag(tag.trim()).language == code

        // How each language opens a reading. «Comienzo de la carta…» and «Início da Segunda Carta…» open a reading
        // too (MISA-02: without them the Portuguese first reading was lost). Spanish then gives the citation a
        // line of its own; English and Portuguese end the heading with it.
        private val HEADING = Regex(
            "^(Lectura|Lecturas|Salmo|Evangelio|Aleluya|Secuencia" +
                "|(Primera|Segunda|Tercera)\\s+lectura|(Comienzo|Principio)\\s+(del|de\\s+la|de\\s+los)\\s+(libro|santo\\s+evangelio|evangelio|carta|primera|segunda|tercera|profecía|lamentaciones|hechos)" +
                "|A reading|Reading|(First|Second|Third)\\s+Reading|The beginning of|From the Gospel|The Gospel|Responsorial|Psalm|Alleluia" +
                "|Leitura|(Primeira|Segunda|Terceira)\\s+Leitura|(Início|Começo|Princípio)\\s+(do|da|dos)\\s+(livro|santo\\s+Evangelho|Evangelho|carta|primeira|segunda|terceira|profecia|lamentações|atos)" +
                "|Proclamação|Evangelho|Salmo responsorial)\\b",
            RegexOption.IGNORE_CASE
        )

        // "Filipenses 1, 18-26", "Lucas 14, 1. 7-11", "1 Juan 3, 1-2".
        private val CITATION = Regex("^[1-3]?\\s?\\p{L}[\\p{L} .]{1,30}\\s\\d{1,3}[,:].{0,40}$")
        private val BARE_CITATION = Regex("""(?<!\S)\d{1,3}\s*[:,]\s*\d[0-9a-e\s,;:.\-–—]{0,40}$""")

        /**
         * Splits one day's HTML description into readings. Exposed so the
         * parsing can be tested against a captured feed without the network.
         */
        fun sectionsFrom(descriptionHtml: String, language: AppLanguage = AppLanguage.ES): List<MassSection> =
            split(descriptionHtml, language).first

        // Vatican News uses both a parenthesized signature and a separate italic line.
        private val ATTRIBUTION = Regex("""\(([^()\n]{3,200}\d{4})\s*\)\s*\.?\s*$""")
        private val ATTRIBUTION_LINE = Regex(
            """(?:^|\n)\s*((?:Pope|Papa)\s+\p{L}[^\n]{2,200}\d{4})\.?\s*$""",
            RegexOption.IGNORE_CASE
        )

        internal fun splitCommentarySource(text: String): Pair<String, String?> {
            val source = ATTRIBUTION.find(text) ?: ATTRIBUTION_LINE.find(text) ?: return text to null
            return text.substring(0, source.range.first).trimEnd() to source.groupValues[1].trim()
        }

        /**
         * The readings, and apart from them the Pope's words that close the day's item.
         * In the feed every Scripture paragraph follows a line break, while the commentary is
         * glued to the end of the Gospel ("</p><p>") and ends with its attribution and year.
         * Without both signs nothing is split off.
         */
        fun split(descriptionHtml: String, language: AppLanguage = AppLanguage.ES): Pair<List<MassSection>, String?> {
            data class Para(val text: String, val glued: Boolean)
            val all = PARAGRAPH
                .findAll(descriptionHtml)
                .map { m -> Para(m.groupValues[1].stripHtml(), m.range.first >= 4 && descriptionHtml.startsWith("</p>", m.range.first - 4)) }
                .filter { it.text.isNotBlank() }
                .toList()
            fun isLabel(t: String) = t.length < 160 && (HEADING.containsMatchIn(t) || (t.length < 60 && CITATION.matches(t)))
            // The first glued paragraph after the Gospel's own heading or citation.
            val lastLabel = all.indexOfLast { isLabel(it.text) }
            val start = all.indices.firstOrNull { it > lastLabel && all[it].glued } ?: -1
            val commentaryAt = start.takeIf {
                it > 0 && splitCommentarySource(all.last().text).second != null && !isLabel(all[it].text) &&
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
                    p.length < 60 && CITATION.matches(p) && (heading == null || citation.isNotEmpty()) -> {
                        flush()
                        heading = impliedHeading(p, language)
                        citation = p
                    }
                    heading != null && citation.isEmpty() && body.isEmpty() &&
                        p.length < 60 && (CITATION.matches(p) || BARE_CITATION.matches(p)) -> citation = p
                    heading != null -> {
                        if (body.isNotEmpty()) body.append("\n\n")
                        body.append(p)
                    }
                }
            }
            flush()
            return sections.filter {
                it.text.isNotBlank() || it.citation.isNotBlank() ||
                    BARE_CITATION.containsMatchIn(it.heading) || CITATION.matches(it.heading)
            } to commentary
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
                // The Spanish feed types some citations with a Greek accented iota («Isa\u03afas»), which no book name has.
                .replace('\u03af', 'í')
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
        withContext(Dispatchers.IO) { fetch(language, isoDate) }

    private suspend fun fetch(language: AppLanguage, isoDate: String): ReadingsResult {
        val date = runCatching { LocalDate.parse(isoDate) }.getOrNull()
            ?: return ReadingsResult.Failure("invalid requested date")
        val live = withTimeoutOrNull(TIMEOUT_MS) { fetchLive(language, isoDate) }
            ?: ReadingsResult.Failure("timed out")
        val feed = if (live is ReadingsResult.Success && live.readings.sections.any { it.text.isNotBlank() }) live else {
            val cached = cache?.read(language, isoDate)?.let { parse(it, isoDate, language) }
            if (cached is ReadingsResult.Success && cached.readings.sections.any { it.text.isNotBlank() }) {
                val liveCommentary = (live as? ReadingsResult.Success)?.readings?.takeIf { it.commentary != null }
                ReadingsResult.Success(cached.readings.copy(
                    fromCache = true,
                    commentary = liveCommentary?.commentary ?: cached.readings.commentary,
                    commentarySections = liveCommentary?.sections
                ))
            } else if (live is ReadingsResult.Failure && cached is ReadingsResult.Success) {
                ReadingsResult.Success(cached.readings.copy(fromCache = true))
            } else live
        }
        val readings = (feed as? ReadingsResult.Success)?.readings
        if (readings?.commentary != null || (rawLoader != null && htmlLoader == null)) return feed
        val url = pageUrl(language, date)
        val commentary = withTimeoutOrNull(PAGE_TIMEOUT_MS) {
            fetchPageCommentary(language, isoDate, url)
        } ?: return feed
        return ReadingsResult.Success(
            readings?.copy(commentary = commentary, commentaryFromPapalSection = true, commentarySections = emptyList())
                ?: VaticanDailyReadings(
                    "", "", url, emptyList(), commentary, commentaryFromPapalSection = true,
                    isoDate = isoDate, language = language
                )
        )
    }

    private fun request(url: String): Request =
        Request.Builder().url(url)
            .header("User-Agent", "SanctaFides/1.0 (Catholic companion app)")
            .build()

    private suspend fun fetchPageCommentary(language: AppLanguage, isoDate: String, url: String): String? = runCatching {
        val html = htmlLoader?.invoke(language, isoDate) ?: vaticanClient.awaitText(request(url))
        html?.let { commentaryFromPage(it, language, url) }
    }.getOrElse {
        if (it is CancellationException) throw it
        AppLog.failure(LogEvent.READINGS_FEED, it)
        null
    }

    private suspend fun fetchLive(language: AppLanguage, isoDate: String): ReadingsResult = runCatching {
        val body = rawLoader?.invoke(language) ?: vaticanClient.awaitText(request(feedUrl(language)))
            ?: return@runCatching ReadingsResult.Failure("readings feed unavailable")
        parse(body, isoDate, language).also {
            currentCoroutineContext().ensureActive()
            if (it is ReadingsResult.Success && it.readings.sections.any { section -> section.text.isNotBlank() }) {
                cache?.write(language, isoDate, body)
            }
        }
    }.getOrElse {
        if (it is CancellationException) throw it
        AppLog.failure(LogEvent.READINGS_FEED,it)
        ReadingsResult.Failure(it.message ?: it::class.java.simpleName)
    }

    /** The dated link identifies the liturgical day; publication time may differ. */
    fun parse(xml: String, isoDate: String, language: AppLanguage? = null): ReadingsResult {
        val date = runCatching { LocalDate.parse(isoDate) }.getOrNull()
            ?: return ReadingsResult.Failure("invalid requested date")
        val feed = runCatching { readFeed(xml) }.getOrElse {
            AppLog.failure(LogEvent.READINGS_PARSE,it)
            return ReadingsResult.Failure("invalid readings feed")
        }
        if (feed.items.isEmpty()) return ReadingsResult.Failure("no readings in feed")
        val datedUrls = (language?.let { listOf(it) } ?: AppLanguage.entries)
            .filter { candidate -> feed.declaredLanguages.all { candidate.matchesTag(it) } }
            .associateBy { pageUrl(it, date) }
        val (chosen, itemLanguage) = feed.items.firstNotNullOfOrNull { item ->
            val url = item.link.toHttpUrlOrNull()?.newBuilder()?.query(null)?.fragment(null)?.build()?.toString()
                ?: return@firstNotNullOfOrNull null
            datedUrls[url]?.let { item to it }
        } ?: return ReadingsResult.Failure("readings unavailable for $isoDate")
        val (sections, commentary) = split(chosen.description, itemLanguage)
        if (sections.isEmpty() && commentary == null) {
            // A change in the feed's layout should show up in the error report.
            AppLog.failure(LogEvent.READINGS_PARSE, level = com.example.data.diagnostics.LogLevel.WARN)
            return ReadingsResult.Failure("no readings in item")
        }
        return ReadingsResult.Success(
            VaticanDailyReadings(chosen.title, chosen.date, chosen.link, sections, commentary, isoDate = isoDate, language = itemLanguage)
        )
    }

    private data class RawItem(val title: String, val date: String, val link: String, val description: String)
    private data class RawFeed(val items: List<RawItem>, val declaredLanguages: Set<String>)

    private fun readFeed(xml: String): RawFeed {
        val parser = XmlPullParserFactory.newInstance().newPullParser()
        parser.setInput(StringReader(xml))
        val out = mutableListOf<RawItem>()
        val languages = mutableSetOf<String>()
        var inItem = false
        var current = ""
        var title = ""; var date = ""; var link = ""; var description = ""
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> {
                    current = parser.name.orEmpty()
                    if (parser.depth == 1) {
                        parser.getAttributeValue(null, "xml:lang")?.takeIf { it.isNotBlank() }?.let(languages::add)
                    }
                    if (parser.depth == 3 && !inItem && current.equals("language", true)) {
                        parser.nextText().takeIf { it.isNotBlank() }?.let(languages::add)
                    }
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
        return RawFeed(out, languages)
    }
}
