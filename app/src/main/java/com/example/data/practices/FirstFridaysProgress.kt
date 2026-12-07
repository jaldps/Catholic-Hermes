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

enum class FirstMonthSeriesStatus { NOT_STARTED, ACTIVE, BROKEN, COMPLETE, CLOCK_BEFORE_START }

/**
 * Local calendar bookkeeping only. A mark is the user's own record of a practice,
 * not a judgment about sacramental conditions, grace, or the private revelation.
 * A late start without a completed practice begins the following month.
 * An explicit confirmation of this month's practice records that month at start.
 */
data class FirstMonthSeries(
    val startedOn: LocalDate? = null,
    val completedMonths: Set<YearMonth> = emptySet(),
    val firstMonth: YearMonth? = startedOn?.let(YearMonth::from),
    val previousStart: LocalDate? = null,
) {
    private fun months(practice: FirstMonthPractice): List<YearMonth> =
        firstMonth?.let { start ->
            List(practice.requiredMonths) { start.plusMonths(it.toLong()) }
        }.orEmpty()

    fun completedCount(practice: FirstMonthPractice, today: LocalDate): Int {
        if (startedOn == null || today < startedOn) return 0
        return months(practice).takeWhile {
            it in completedMonths && practice.dateIn(it) <= today
        }.size
    }

    fun status(practice: FirstMonthPractice, today: LocalDate): FirstMonthSeriesStatus {
        if (startedOn == null) return FirstMonthSeriesStatus.NOT_STARTED
        if (today < startedOn) return FirstMonthSeriesStatus.CLOCK_BEFORE_START
        val count = completedCount(practice, today)
        if (count == practice.requiredMonths) return FirstMonthSeriesStatus.COMPLETE
        val pending = months(practice)[count]
        return if (pending < YearMonth.from(today)) FirstMonthSeriesStatus.BROKEN
        else FirstMonthSeriesStatus.ACTIVE
    }

    fun canMark(practice: FirstMonthPractice, today: LocalDate): Boolean {
        val current = YearMonth.from(today)
        val pending = pendingMonth(practice, today) ?: return false
        return current == pending && today >= practice.dateIn(current)
    }

    fun mark(practice: FirstMonthPractice, today: LocalDate): FirstMonthSeries =
        if (canMark(practice, today)) copy(completedMonths = completedMonths + YearMonth.from(today))
        else this

    fun pendingMonth(practice: FirstMonthPractice, today: LocalDate): YearMonth? =
        if (status(practice, today) == FirstMonthSeriesStatus.ACTIVE)
            months(practice).getOrNull(completedCount(practice, today))
        else null

    /** The actual pending date, even after it has passed within the current month. */
    fun nextDate(practice: FirstMonthPractice, today: LocalDate): LocalDate? {
        return pendingMonth(practice, today)?.let(practice::dateIn)
    }

    fun restart(practice: FirstMonthPractice, today: LocalDate, doneThisMonth: Boolean = false): FirstMonthSeries =
        start(practice, today, doneThisMonth).copy(previousStart = if (startedOn == today) previousStart else startedOn)

    companion object {
        fun start(practice: FirstMonthPractice, today: LocalDate, doneThisMonth: Boolean = false): FirstMonthSeries {
            val current = YearMonth.from(today)
            val date = practice.dateIn(current)
            val done = doneThisMonth && today >= date
            return FirstMonthSeries(
                startedOn = today,
                completedMonths = if (done) setOf(current) else emptySet(),
                firstMonth = if (today > date && !done) current.plusMonths(1) else current,
            )
        }
    }
}
