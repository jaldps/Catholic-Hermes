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
        if (parts.size != 5 || parts[0] != "1" || !dateShape.matches(parts[1]) ||
            !monthShape.matches(parts[2]) || !parts[4].startsWith("prev=")) return null
        val start = parseDate(parts[1]) ?: return null
        val startMonth = runCatching { YearMonth.parse(parts[2]) }.getOrNull() ?: return null
        val current = YearMonth.from(start)
        if (startMonth != current && startMonth != current.plusMonths(1)) return null
        if (startMonth.plusMonths(practice.requiredMonths.toLong() - 1).year > 9999) return null
        val tokens = if (parts[3].isEmpty()) emptyList() else parts[3].split(',')
        if (tokens.size > practice.requiredMonths || tokens.any { !monthShape.matches(it) }) return null
        val months = tokens.map { runCatching { YearMonth.parse(it) }.getOrNull() ?: return null }
        val expected = List(months.size) { startMonth.plusMonths(it.toLong()) }
        if (months != expected) return null
        if (startMonth == current && start > practice.dateIn(current) && months.isEmpty()) return null
        if (startMonth != current && start <= practice.dateIn(current)) return null
        val prevRaw = parts[4].removePrefix("prev=")
        val prev = if (prevRaw.isEmpty()) null else parseDate(prevRaw) ?: return null
        if (prev == start) return null
        return FirstMonthSeries(start, months.toSet(), startMonth, prev)
    }

    private fun parseDate(raw: String): LocalDate? =
        if (!dateShape.matches(raw)) null else runCatching { LocalDate.parse(raw) }.getOrNull()
            ?.takeIf { it.year in 1..9999 }

    fun encode(practice: FirstMonthPractice, series: FirstMonthSeries): String {
        val start = requireNotNull(series.startedOn)
        val raw = "1|$start|${requireNotNull(series.firstMonth)}|" +
            series.completedMonths.sorted().joinToString(",") + "|prev=" + series.previousStart.orEmptyDate()
        require(decode(practice, raw) == series)
        return raw
    }

    private fun LocalDate?.orEmptyDate() = this?.toString().orEmpty()

    /** Explicit replacement wins. Independent runs are ranked, never unioned. */
    fun merge(practice: FirstMonthPractice, local: String, incoming: String, today: LocalDate = LocalDate.now()): String {
        val a = decode(practice, local) ?: return incoming
        val b = requireNotNull(decode(practice, incoming))
        val startA = requireNotNull(a.startedOn)
        val startB = requireNotNull(b.startedOn)
        val replacesA = b.previousStart == startA && startA != startB
        val replacesB = a.previousStart == startB && startA != startB
        fun rank(series: FirstMonthSeries): Int = when (series.status(practice, today)) {
            FirstMonthSeriesStatus.ACTIVE, FirstMonthSeriesStatus.COMPLETE -> 2
            FirstMonthSeriesStatus.CLOCK_BEFORE_START -> 1
            else -> 0
        }
        val countA = a.completedCount(practice, today)
        val countB = b.completedCount(practice, today)
        return when {
            replacesA && !replacesB -> incoming
            replacesB && !replacesA -> local
            rank(a) > rank(b) -> local
            rank(b) > rank(a) -> incoming
            countA > countB -> local
            countB > countA -> incoming
            a.completedMonths.size > b.completedMonths.size -> local
            b.completedMonths.size > a.completedMonths.size -> incoming
            startA > startB -> local
            startB > startA -> incoming
            else -> maxOf(local, incoming)
        }
    }
}

internal data class FirstMonthSeriesSnapshot(
    val storageAvailable: Boolean,
    val series: Map<FirstMonthPractice, FirstMonthSeries>,
    val invalidPractices: Set<FirstMonthPractice> = emptySet(),
) {
    fun available(practice: FirstMonthPractice) = storageAvailable && practice !in invalidPractices
    operator fun get(practice: FirstMonthPractice): FirstMonthSeries =
        series[practice] ?: FirstMonthSeries()
}
