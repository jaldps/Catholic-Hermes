package com.example.data.location

import android.text.Html
import java.text.Normalizer
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.util.Locale
import okhttp3.FormBody
import okhttp3.Request

internal const val CanoasDirectoryUrl = "https://www.arquipoa.com/paroquias"

internal data class ParishPoint(val latitude: Double, val longitude: Double)

internal data class ParishVisit(
    val id: String,
    val name: String,
    val address: String,
    val phone: String,
    val position: ParishPoint? = null,
    val masses: List<LocalTime> = emptyList(),
    val publishedServices: String? = null,
    val sourceUrl: String? = null,
    val massSchedule: String? = null
)

internal val Canoas = GeocodedPlace("Canoas, Rio Grande do Sul, Brasil", -29.9216045, -51.1799525)

internal fun GeocodedPlace.isCanoas(): Boolean =
    foldParishText(displayName.substringBefore(',')) == "canoas" && displayName.contains("Rio Grande do Sul", true)

internal fun foldParishText(text: String): String = Normalizer.normalize(text, Normalizer.Form.NFD)
    .replace(Regex("\\p{M}+"), "").lowercase(Locale.ROOT).trim()

internal fun parishNameKey(name: String): String = foldParishText(name)
    .replace(Regex("^(paroquia|igreja|matriz) (matriz )?(de )?"), "")

internal fun canoasDirectoryRequest(): Request = Request.Builder()
    .url("https://www.arquipoa.com/pages/filterCity")
    .header("User-Agent", ParishUserAgent)
    .post(FormBody.Builder().add("value", "4").build())
    .build()

private val parishHeading = Regex("""<h6\b[^>]*>(.*?)</h6>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
private val telephone = Regex("""href=["']tel:([+\d -]+)["']""", RegexOption.IGNORE_CASE)
private val dayWords = Regex("""(?:segunda|terca|quarta|quinta|sexta)(?:s)?(?:-feiras?)?|sabados?|domingos?""")
private val dayList = Regex("""(?:${dayWords.pattern})(?:(?:\s*,\s*|\s+(?:e|a)\s+)(?:${dayWords.pattern}))*""")
private val timeMarker = Regex("""\b(\d{1,2})(?:\s*h\s*(\d{2})?|:(\d{2}))\b""")
private val days = DayOfWeek.entries
private val indexedDays = listOf("segunda", "terca", "quarta", "quinta", "sexta", "sabado", "domingo")

private val verifiedCanoasPoints = mapOf(
    "nossa senhora do rosario" to ParishPoint(-29.9187975, -51.1705246),
    "nossa senhora aparecida" to ParishPoint(-29.9016127, -51.1411544),
    "nossa senhora das gracas" to ParishPoint(-29.9309905, -51.1683980)
)

internal fun parseCanoasDirectory(html: String, day: DayOfWeek): List<ParishVisit> {
    val headings = parishHeading.findAll(html).toList()
    return headings.mapIndexedNotNull { i, heading ->
        val name = cleanHtml(heading.groupValues[1])
        val info = html.substring(heading.range.last + 1, headings.getOrNull(i + 1)?.range?.first ?: html.length)
            .substringBefore("<hr")
        val lines = cleanHtml(info).lineSequence().map(String::trim).filter(String::isNotEmpty).toList()
        val address = lines.firstOrNull() ?: return@mapIndexedNotNull null
        val scheduleIndex = lines.indexOfFirst { foldParishText(it) in setOf("horario de missa", "horarios de missa", "horarios das missas") }
        val times = if (scheduleIndex < 0) emptyList() else lines.drop(scheduleIndex + 1)
            .takeWhile { !foldParishText(it).startsWith("comunidade") }
            .flatMap { weeklyMasses(it, day) }.distinct().sorted()
        ParishVisit(
            id = "canoas-$i",
            name = name,
            address = "$address, Canoas – RS",
            phone = telephone.find(info)?.groupValues?.get(1).orEmpty(),
            position = verifiedCanoasPoints[parishNameKey(name)],
            masses = times,
            sourceUrl = CanoasDirectoryUrl
        )
    }
}

internal fun canoasToday(): DayOfWeek = LocalDate.now(ZoneId.of("America/Sao_Paulo")).dayOfWeek

private fun cleanHtml(value: String): String = Html.fromHtml(value, Html.FROM_HTML_MODE_COMPACT)
    .toString().replace('\u00a0', ' ').trim()

/** Only an explicit, recurring weekday and time. Special dates and chapel schedules are kept at the source. */
private fun weeklyMasses(line: String, day: DayOfWeek): List<LocalTime> {
    val text = foldParishText(line)
    val first = timeMarker.find(text) ?: return emptyList()
    val prefix = text.substring(0, first.range.first).trim().trimEnd(':').trim().removeSuffix(" as").trim()
    if (!dayList.matches(prefix)) return emptyList()
    val selected = dayWords.findAll(prefix).mapNotNull { match ->
        indexedDays.indexOfFirst { match.value.startsWith(it) }.takeIf { it >= 0 }?.let(days::get)
    }.toList()
    val applies = if (" a " in prefix && selected.size == 2 && selected[0] <= selected[1]) day in selected[0]..selected[1]
        else day in selected
    if (!applies) return emptyList()
    val timeText = text.substring(first.range.first)
    val tokens = timeMarker.findAll(timeText).toList()
    if (timeMarker.replace(timeText, "").replace(Regex("""\b(e|as)\b|[\s,.;]+"""), "").isNotEmpty()) return emptyList()
    return tokens.mapNotNull { match ->
        val hour = match.groupValues[1].toInt()
        val minute = (match.groupValues[2].ifEmpty { match.groupValues[3] }).toIntOrNull() ?: 0
        if (hour in 0..23 && minute in 0..59) LocalTime.of(hour, minute) else null
    }
}
