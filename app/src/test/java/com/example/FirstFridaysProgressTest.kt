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
        val series = FirstMonthSeries.start(friday, LocalDate.of(2026, 1, 1))
        assertFalse(series.canMark(friday, LocalDate.of(2026, 1, 1)))
        assertTrue(series.canMark(friday, LocalDate.of(2026, 1, 2)))
        assertTrue(series.canMark(friday, LocalDate.of(2026, 1, 31)))
        assertEquals(LocalDate.of(2026, 1, 2), series.nextDate(friday, LocalDate.of(2026, 1, 31)))
        assertEquals(YearMonth.of(2026, 1), series.pendingMonth(friday, LocalDate.of(2026, 1, 31)))
        assertEquals(FirstMonthSeriesStatus.BROKEN, series.status(friday, LocalDate.of(2026, 2, 1)))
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
        val series = FirstMonthSeries.start(saturday, start).mark(saturday, LocalDate.of(2026, 12, 5))
        val february = LocalDate.of(2027, 2, 1)
        assertEquals(FirstMonthSeriesStatus.BROKEN, series.status(saturday, february))
        assertNull(series.nextDate(saturday, february))
        assertFalse(series.canMark(saturday, february))
        assertTrue(series.restart(saturday, february).completedMonths.isEmpty())
        assertEquals(start, series.restart(saturday, february).previousStart)
    }

    @Test
    fun bothSeriesCompleteAtTheirOwnLengthAcrossYearBoundary() {
        for (practice in FirstMonthPractice.entries) {
            val start = YearMonth.of(2026, 10)
            var series = FirstMonthSeries.start(practice, start.atDay(1))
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
    fun lateStartWithoutCompletionWaitsForNextMonth() {
        val start = LocalDate.of(2026, 1, 20)
        val series = FirstMonthSeries.start(friday, start)
        assertFalse(series.canMark(friday, start.minusDays(1)))
        assertEquals(FirstMonthSeriesStatus.CLOCK_BEFORE_START, series.status(friday, start.minusDays(1)))
        assertFalse(series.canMark(friday, start))
        assertEquals(YearMonth.of(2026, 2), series.firstMonth)
        assertEquals(FirstMonthSeriesStatus.ACTIVE, series.status(friday, LocalDate.of(2026, 2, 1)))
        assertFalse(series.canMark(friday, LocalDate.of(2026, 2, 1)))
        assertTrue(series.canMark(friday, LocalDate.of(2026, 2, 6)))
        assertEquals(LocalDate.of(2026, 2, 6), series.nextDate(friday, start))
        assertEquals(FirstMonthSeriesStatus.NOT_STARTED, FirstMonthSeries().status(friday, start))
    }

    @Test
    fun lateStartWithExplicitCompletionRecordsCurrentMonthAndEarlyStartCannotPremark() {
        val start = LocalDate.of(2026, 1, 20)
        for (practice in FirstMonthPractice.entries) {
            val series = FirstMonthSeries.start(practice, start, doneThisMonth = true)
            assertEquals(YearMonth.of(2026, 1), series.firstMonth)
            assertEquals(1, series.completedCount(practice, start))
            assertFalse(series.canMark(practice, start))
            assertEquals(FirstMonthSeriesStatus.ACTIVE, series.status(practice, LocalDate.of(2026, 2, 1)))
            val early = FirstMonthSeries.start(practice, LocalDate.of(2026, 1, 1), doneThisMonth = true)
            assertTrue(early.completedMonths.isEmpty())
            val firstDate = practice.dateIn(YearMonth.of(2026, 1))
            assertTrue(FirstMonthSeries.start(practice, firstDate).canMark(practice, firstDate))
        }
    }

    @Test
    fun finalPendingDateStaysVisibleThroughLastDayThenSeriesBreaks() {
        for (practice in FirstMonthPractice.entries) {
            val first = YearMonth.of(2026, 1)
            var series = FirstMonthSeries.start(practice, first.atDay(1))
            for (offset in 0 until practice.requiredMonths - 1) {
                series = series.mark(practice, practice.dateIn(first.plusMonths(offset.toLong())))
            }
            val last = first.plusMonths(practice.requiredMonths.toLong() - 1)
            assertEquals(practice.dateIn(last), series.nextDate(practice, last.atEndOfMonth()))
            assertTrue(series.canMark(practice, last.atEndOfMonth()))
            assertEquals(FirstMonthSeriesStatus.COMPLETE, series.mark(practice, last.atEndOfMonth()).status(practice, last.atEndOfMonth()))
            assertEquals(FirstMonthSeriesStatus.BROKEN, series.status(practice, last.plusMonths(1).atDay(1)))
        }
    }

    @Test
    fun codecRoundTripAndStrictMonthPrefix() {
        val started = FirstMonthSeries(startedOn = LocalDate.of(2026, 12, 4))
        val marked = started.mark(friday, LocalDate.of(2026, 12, 4))
            .mark(friday, LocalDate.of(2027, 1, 1))
        assertEquals("1|2026-12-04|2026-12||prev=", FirstMonthSeriesCodec.encode(friday, started))
        val encoded = "1|2026-12-04|2026-12|2026-12,2027-01|prev="
        assertEquals(encoded, FirstMonthSeriesCodec.encode(friday, marked))
        assertEquals(marked, FirstMonthSeriesCodec.decode(friday, encoded))
        assertEquals(friday, FirstMonthSeriesCodec.practiceForKey("first_month_series_fridays"))
        assertNull(FirstMonthSeriesCodec.practiceForKey("first_month_series_other"))
        for (invalid in listOf(
            "1|2026-02-30|2026-02||prev=", "1|2026-12-04|2026-12|2027-01|prev=",
            "1|2026-12-04|2026-12|2026-12,2027-02|prev=",
            "1|2026-12-04|2026-12|2026-12,2026-12|prev=", "1|2026-12-04|2026-12|2026-12,|prev=",
            "2|2026-12-04|2026-12||prev=", "1|2026-12-20|2026-12||prev=",
            "1|2026-12-04|2027-01||prev=", "1|2026-12-04|2026-12||prev=2026-12-04",
            "1|2026-01-01|2026-01|2026-01,2026-02,2026-03,2026-04,2026-05,2026-06|prev=",
        )) assertNull(invalid, FirstMonthSeriesCodec.decode(saturday, invalid))
        val late = FirstMonthSeries.start(friday, LocalDate.of(2026, 12, 20))
        assertEquals(late, FirstMonthSeriesCodec.decode(friday, FirstMonthSeriesCodec.encode(friday, late)))
    }

    @Test
    fun codecMergeKeepsProgressOnlyWithinSameRun() {
        val short = "1|2026-01-02|2026-01|2026-01|prev="
        val longer = "1|2026-01-02|2026-01|2026-01,2026-02|prev="
        val restarted = "1|2026-03-06|2026-03||prev=2026-01-02"
        val today = LocalDate.of(2026, 3, 6)
        assertEquals(longer, FirstMonthSeriesCodec.merge(friday, short, longer, today))
        assertEquals(longer, FirstMonthSeriesCodec.merge(friday, longer, short, today))
        assertEquals(restarted, FirstMonthSeriesCodec.merge(friday, longer, restarted, today))
        assertEquals(restarted, FirstMonthSeriesCodec.merge(friday, restarted, longer, today))
        assertEquals(longer, FirstMonthSeriesCodec.merge(friday, "basura", longer, today))
    }

    @Test
    fun independentPhonesKeepUnbrokenThenMoreAdvancedSeries() {
        val january = "1|2026-01-02|2026-01|2026-01,2026-02,2026-03,2026-04,2026-05|prev="
        val april = "1|2026-04-03|2026-04|2026-04,2026-05|prev="
        val may = LocalDate.of(2026, 5, 15)
        assertEquals(january, FirstMonthSeriesCodec.merge(friday, january, april, may))
        assertEquals(january, FirstMonthSeriesCodec.merge(friday, april, january, may))
        val broken = "1|2026-01-02|2026-01|2026-01,2026-02,2026-03|prev="
        assertEquals(april, FirstMonthSeriesCodec.merge(friday, broken, april, may))
        assertEquals(april, FirstMonthSeriesCodec.merge(friday, april, broken, may))
    }
}
