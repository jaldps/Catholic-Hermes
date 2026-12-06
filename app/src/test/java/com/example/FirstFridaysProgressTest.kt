package com.example

import com.example.data.practices.FirstMonthPractice
import com.example.data.practices.FirstMonthSeries
import com.example.data.practices.FirstMonthSeriesCodec
import com.example.data.practices.FirstMonthSeriesStatus
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class FirstFridaysProgressTest {
    private val friday = FirstMonthPractice.FIRST_FRIDAYS
    private val saturday = FirstMonthPractice.FIRST_SATURDAYS

    @Test
    fun firstWeekdaysForAllMonths2026To2028() {
        for (year in 2026..2028) for (monthNumber in 1..12) {
            val month = YearMonth.of(year, monthNumber)
            for (practice in FirstMonthPractice.entries) {
                val expected = (1..7).map(month::atDay).first { it.dayOfWeek == practice.weekday }
                assertEquals(expected, practice.dateIn(month))
            }
        }
    }

    @Test
    fun markOnlyFromFirstWeekdayThroughEndOfMonth() {
        val series = FirstMonthSeries().restart(LocalDate.of(2026, 1, 1))
        assertFalse(series.canMark(friday, LocalDate.of(2026, 1, 1)))
        assertTrue(series.canMark(friday, LocalDate.of(2026, 1, 2)))
        assertTrue(series.canMark(friday, LocalDate.of(2026, 1, 31)))
        assertFalse(series.canMark(friday, LocalDate.of(2026, 2, 6)))
        assertEquals(series, series.mark(friday, LocalDate.of(2026, 2, 6)))
        val marked = series.mark(friday, LocalDate.of(2026, 1, 31))
        assertEquals(1, marked.completedCount(friday, LocalDate.of(2026, 1, 31)))
        assertEquals(marked, marked.mark(friday, LocalDate.of(2026, 1, 31)))
        assertEquals(LocalDate.of(2026, 2, 6), marked.nextDate(friday, LocalDate.of(2026, 1, 31)))
    }

    @Test
    fun skippedMonthBreaksSeriesAndRestartClearsMarks() {
        val start = LocalDate.of(2026, 12, 1)
        val series = FirstMonthSeries().restart(start).mark(saturday, LocalDate.of(2026, 12, 5))
        val february = LocalDate.of(2027, 2, 1)
        assertEquals(FirstMonthSeriesStatus.BROKEN, series.status(saturday, february))
        assertNull(series.nextDate(saturday, february))
        assertFalse(series.canMark(saturday, february))
        assertTrue(series.restart(february).completedMonths.isEmpty())
    }

    @Test
    fun bothSeriesCompleteAtTheirOwnLengthAcrossYearBoundary() {
        for (practice in FirstMonthPractice.entries) {
            val start = YearMonth.of(2026, 10)
            var series = FirstMonthSeries().restart(start.atDay(1))
            for (offset in 0 until practice.requiredMonths) {
                val day = practice.dateIn(start.plusMonths(offset.toLong()))
                assertTrue(series.canMark(practice, day))
                series = series.mark(practice, day)
                assertEquals(offset + 1, series.completedCount(practice, day))
            }
            val later = start.plusMonths(practice.requiredMonths.toLong()).atDay(1)
            assertEquals(FirstMonthSeriesStatus.COMPLETE, series.status(practice, later))
            assertFalse(series.canMark(practice, later))
            assertNull(series.nextDate(practice, later))
        }
    }

    @Test
    fun noMarkBeforeStartAndLateStartCanRecordCurrentMonth() {
        val start = LocalDate.of(2026, 1, 20)
        val series = FirstMonthSeries().restart(start)
        assertFalse(series.canMark(friday, start.minusDays(1)))
        assertTrue(series.canMark(friday, start))
        assertEquals(FirstMonthSeriesStatus.NOT_STARTED, FirstMonthSeries().status(friday, start))
    }

    @Test
    fun codecRoundTripAndStrictMonthPrefix() {
        val started = FirstMonthSeries(startedOn = LocalDate.of(2026, 12, 4))
        val marked = started.mark(friday, LocalDate.of(2026, 12, 4))
            .mark(friday, LocalDate.of(2027, 1, 1))
        assertEquals("2026-12-04|", FirstMonthSeriesCodec.encode(friday, started))
        val encoded = "2026-12-04|2026-12,2027-01"
        assertEquals(encoded, FirstMonthSeriesCodec.encode(friday, marked))
        assertEquals(marked, FirstMonthSeriesCodec.decode(friday, encoded))
        assertEquals(friday, FirstMonthSeriesCodec.practiceForKey("first_month_series_fridays"))
        assertNull(FirstMonthSeriesCodec.practiceForKey("first_month_series_other"))
        for (invalid in listOf(
            "2026-02-30|", "2026-12-04|2027-01", "2026-12-04|2026-12,2027-02",
            "2026-12-04|2026-12,2026-12", "2026-12-04|2026-12,", "2026-12-04||",
            "2026-01-01|2026-01,2026-02,2026-03,2026-04,2026-05,2026-06",
        )) assertNull(invalid, FirstMonthSeriesCodec.decode(saturday, invalid))
    }

    @Test
    fun codecMergeKeepsProgressOnlyWithinSameRun() {
        val short = "2026-01-02|2026-01"
        val longer = "2026-01-02|2026-01,2026-02"
        val restarted = "2026-03-06|"
        assertEquals(longer, FirstMonthSeriesCodec.merge(friday, short, longer))
        assertEquals(longer, FirstMonthSeriesCodec.merge(friday, longer, short))
        assertEquals(restarted, FirstMonthSeriesCodec.merge(friday, longer, restarted))
        assertEquals(restarted, FirstMonthSeriesCodec.merge(friday, restarted, longer))
    }
}
