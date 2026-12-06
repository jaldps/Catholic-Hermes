package com.example.data.practices

import java.time.LocalDate
import java.time.YearMonth

/** One portable preference per series: ISO start date and its contiguous completed months.
 * No sacramental details, intentions, notes, or times are recorded. */
internal object FirstMonthSeriesCodec {
    const val PREFIX = "first_month_series_"
    private val dateShape = Regex("[0-9]{4}-[0-9]{2}-[0-9]{2}")
    private val monthShape = Regex("[0-9]{4}-[0-9]{2}")

    fun key(practice: FirstMonthPractice): String = PREFIX + when (practice) {
        FirstMonthPractice.FIRST_FRIDAYS -> "fridays"
        FirstMonthPractice.FIRST_SATURDAYS -> "saturdays"
    }

    fun practiceForKey(preferenceKey: String): FirstMonthPractice? =
        FirstMonthPractice.entries.firstOrNull { key(it) == preferenceKey }

    fun decode(practice: FirstMonthPractice, raw: String): FirstMonthSeries? {
        if (raw.length > 128) return null
        val parts = raw.split('|')
        if (parts.size != 2 || !dateShape.matches(parts[0])) return null
        val start = runCatching { LocalDate.parse(parts[0]) }.getOrNull()
            ?.takeIf { it.year in 1..9999 } ?: return null
        val startMonth = YearMonth.from(start)
        if (startMonth.plusMonths(practice.requiredMonths.toLong() - 1).year > 9999) return null
        val tokens = if (parts[1].isEmpty()) emptyList() else parts[1].split(',')
        if (tokens.size > practice.requiredMonths || tokens.any { !monthShape.matches(it) }) return null
        val months = tokens.map { runCatching { YearMonth.parse(it) }.getOrNull() ?: return null }
        val expected = List(months.size) { startMonth.plusMonths(it.toLong()) }
        if (months != expected) return null
        return FirstMonthSeries(start, months.toSet())
    }

    fun encode(practice: FirstMonthPractice, series: FirstMonthSeries): String {
        val start = requireNotNull(series.startedOn)
        val raw = start.toString() + "|" + series.completedMonths.sorted().joinToString(",")
        require(decode(practice, raw) == series)
        return raw
    }

    /** Never combine two different runs. For an identical start keep the longer prefix;
     * otherwise keep the more recent start (a deliberate later restart). */
    fun merge(practice: FirstMonthPractice, local: String, incoming: String): String {
        val a = requireNotNull(decode(practice, local))
        val b = requireNotNull(decode(practice, incoming))
        val startA = requireNotNull(a.startedOn)
        val startB = requireNotNull(b.startedOn)
        return when {
            startA > startB -> local
            startB > startA -> incoming
            a.completedMonths.size >= b.completedMonths.size -> local
            else -> incoming
        }
    }
}

internal data class FirstMonthSeriesSnapshot(
    val storageAvailable: Boolean,
    val series: Map<FirstMonthPractice, FirstMonthSeries>,
) {
    operator fun get(practice: FirstMonthPractice): FirstMonthSeries =
        series[practice] ?: FirstMonthSeries()
}
