package com.example.data.practices

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.TemporalAdjusters

enum class FirstMonthPractice(val weekday: DayOfWeek, val requiredMonths: Int) {
    FIRST_FRIDAYS(DayOfWeek.FRIDAY, 9),
    FIRST_SATURDAYS(DayOfWeek.SATURDAY, 5);

    fun dateIn(month: YearMonth): LocalDate =
        month.atDay(1).with(TemporalAdjusters.firstInMonth(weekday))
}

enum class FirstMonthSeriesStatus { NOT_STARTED, ACTIVE, BROKEN, COMPLETE }

/**
 * Local calendar bookkeeping only. A mark is the user's own record of a practice,
 * not a judgment about sacramental conditions, grace, or the private revelation.
 * Starting during a month permits recording that month from its first Friday or
 * Saturday onward, but never backdating a previous month.
 */
data class FirstMonthSeries(
    val startedOn: LocalDate? = null,
    val completedMonths: Set<YearMonth> = emptySet(),
) {
    private fun months(practice: FirstMonthPractice): List<YearMonth> =
        startedOn?.let { start ->
            List(practice.requiredMonths) { YearMonth.from(start).plusMonths(it.toLong()) }
        }.orEmpty()

    fun completedCount(practice: FirstMonthPractice, today: LocalDate): Int {
        if (startedOn == null || today < startedOn) return 0
        return months(practice).takeWhile {
            it in completedMonths && practice.dateIn(it) <= today
        }.size
    }

    fun status(practice: FirstMonthPractice, today: LocalDate): FirstMonthSeriesStatus {
        if (startedOn == null || today < startedOn) return FirstMonthSeriesStatus.NOT_STARTED
        val count = completedCount(practice, today)
        if (count == practice.requiredMonths) return FirstMonthSeriesStatus.COMPLETE
        val pending = months(practice)[count]
        return if (pending < YearMonth.from(today)) FirstMonthSeriesStatus.BROKEN
        else FirstMonthSeriesStatus.ACTIVE
    }

    fun canMark(practice: FirstMonthPractice, today: LocalDate): Boolean {
        if (status(practice, today) != FirstMonthSeriesStatus.ACTIVE) return false
        val current = YearMonth.from(today)
        val pending = months(practice)[completedCount(practice, today)]
        return current == pending && today >= practice.dateIn(current)
    }

    fun mark(practice: FirstMonthPractice, today: LocalDate): FirstMonthSeries =
        if (canMark(practice, today)) copy(completedMonths = completedMonths + YearMonth.from(today))
        else this

    /** Next scheduled date within an active series, including today if still pending. */
    fun nextDate(practice: FirstMonthPractice, today: LocalDate): LocalDate? {
        if (status(practice, today) != FirstMonthSeriesStatus.ACTIVE) return null
        return months(practice)
            .drop(completedCount(practice, today))
            .map(practice::dateIn)
            .firstOrNull { it >= today }
    }

    fun restart(today: LocalDate): FirstMonthSeries = FirstMonthSeries(startedOn = today)
}
