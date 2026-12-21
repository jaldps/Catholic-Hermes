package com.example

import com.example.data.local.NovenaDaySnapshotRow
import com.example.data.models.LocalizedText
import com.example.data.models.Novena
import com.example.data.models.NovenaDay
import com.example.data.repository.PlanProgress
import com.example.data.repository.ReadingPlan
import com.example.data.repository.ReadingPlanDay
import com.example.ui.screens.MyPathSummaryMath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

class MyPathSummaryTest {
    private val today = LocalDate.of(2026, 11, 17)
    private fun key(daysAgo: Int) = today.minusDays(daysAgo.toLong()).toString()

    @Test fun streakCountsBackFromTodayAndDoesNotBreakOnAnOpenDay() {
        assertEquals(0, MyPathSummaryMath.fidelityStreak(emptyMap(), today))
        assertEquals(3, MyPathSummaryMath.fidelityStreak(mapOf(key(0) to 2, key(1) to 1, key(2) to 5), today))
        // Nothing kept yet today: the run so far still counts.
        assertEquals(2, MyPathSummaryMath.fidelityStreak(mapOf(key(1) to 1, key(2) to 1), today))
        // A gap ends the run; older days do not count.
        assertEquals(1, MyPathSummaryMath.fidelityStreak(mapOf(key(0) to 1, key(2) to 4, key(3) to 4), today))
        assertEquals(0, MyPathSummaryMath.fidelityStreak(mapOf(key(2) to 1), today))
    }

    @Test fun habitsTodaySplitsDoneFromPendingInRuleOrder() {
        val result = MyPathSummaryMath.habitsToday(listOf("a", "b", "c"), setOf("b", "legacy_non_rule"))
        assertEquals(1, result.done); assertEquals(3, result.total); assertEquals(listOf("a", "c"), result.pendingIds)
    }

    @Test fun onlyStartedUnfinishedPlansAreInProgress() {
        fun plan(id: String, days: Int) = ReadingPlan(id, LocalizedText("a", "a", "a"), LocalizedText("b", "b", "b"),
            (1..days).map { ReadingPlanDay(it, listOf("Gen 1")) })
        val plans = listOf(plan("one", 5), plan("two", 5), plan("three", 5))
        val progress = mapOf(
            "one" to PlanProgress(100L, setOf(1)),
            "two" to PlanProgress(100L, setOf(1, 2, 3, 4, 5)),
            "three" to PlanProgress(null, emptySet())
        )
        val result = MyPathSummaryMath.plansInProgress(plans, progress, 102L)
        assertEquals(listOf("one"), result.map { it.plan.id })
        assertEquals(3, result.single().day); assertEquals(20, result.single().percent)
        assertTrue(MyPathSummaryMath.plansInProgress(plans, emptyMap(), 102L).isEmpty())
    }

    // ---- A02 · one calculation for every novena in progress (Mi camino, the novena notice, the widgets).

    private val zone = ZoneId.of("America/Sao_Paulo")
    private fun at(day: LocalDate, hour: Int = 9) = LocalDateTime.of(day, java.time.LocalTime.of(hour, 0)).atZone(zone).toInstant().toEpochMilli()
    private val blank = LocalizedText("", "", "")
    private fun novena(id: String, days: List<Int> = (1..9).toList(), tags: List<String> = emptyList()) =
        Novena(id, LocalizedText(id, id, id), blank, blank, blank, blank, blank,
            days.map { NovenaDay(it, blank, "", blank, blank, blank) }, tags = tags)
    private fun summary(
        novenas: List<Novena>, prayed: Map<String, Set<Int>>, times: Map<String, Map<Int, Long>> = emptyMap(),
        started: Map<String, Long> = emptyMap(), on: LocalDate = today
    ) = MyPathSummaryMath.novenasInProgress(novenas, prayed, started, times, on, zone)

    @Test fun dayThreeMarkedTodayIsRecognisedAndDayFourWaitsForTomorrow() {
        val joseph = novena("jose")
        val prayed = mapOf("jose" to setOf(1, 2, 3))
        val times = mapOf("jose" to mapOf(1 to at(today.minusDays(2)), 2 to at(today.minusDays(1)), 3 to at(today, 8)))
        val now = summary(listOf(joseph), prayed, times).single()
        assertEquals(3, now.prayedToday); assertEquals(3, now.prayedTodayPosition); assertTrue(now.doneForToday)
        // Continuing is possible: the next day is there to open, but nothing asks for it today.
        assertEquals(4, now.nextDay); assertEquals(4, now.position); assertEquals(3, now.prayed); assertEquals(9, now.total)
        // Tomorrow the same records ask for day 4.
        val tomorrow = summary(listOf(joseph), prayed, times, on = today.plusDays(1)).single()
        assertNull(tomorrow.prayedToday); assertFalse(tomorrow.doneForToday); assertEquals(4, tomorrow.nextDay)
        // Praying day 4 today as well keeps «today» on the latest one.
        val more = summary(listOf(joseph), prayed + ("jose" to setOf(1, 2, 3, 4)),
            mapOf("jose" to times.getValue("jose") + (4 to at(today, 21)))).single()
        assertEquals(4, more.prayedToday); assertEquals(5, more.nextDay)
    }

    @Test fun aNovenaPrayedTodayDoesNotMonopoliseTheLead() {
        val heart = novena("heart"); val joseph = novena("jose")
        val prayed = mapOf("heart" to setOf(1, 2), "jose" to setOf(1))
        val times = mapOf("heart" to mapOf(1 to at(today.minusDays(1)), 2 to at(today)), "jose" to mapOf(1 to at(today.minusDays(1))))
        // «heart» was started last, so it comes first; it was prayed today, so «jose» leads.
        val both = summary(listOf(joseph, heart), prayed, times, started = mapOf("heart" to 200L, "jose" to 100L))
        assertEquals(listOf("heart", "jose"), both.map { it.id })
        assertEquals("jose", MyPathSummaryMath.leadingNovena(both)!!.id)
        // Both prayed today: the first leads and says so.
        val done = summary(listOf(joseph, heart), prayed, times + ("jose" to mapOf(1 to at(today))),
            started = mapOf("heart" to 200L, "jose" to 100L))
        assertTrue(done.all { it.doneForToday })
        assertEquals("heart", MyPathSummaryMath.leadingNovena(done)!!.id)
        assertNull(MyPathSummaryMath.leadingNovena(emptyList()))
    }

    @Test fun threeActiveNovenasAreAllListedAndASuspendedOneKeepsItsDaysUnoffered() {
        val catalog = listOf(novena("a"), novena("b"), novena("suspended", tags = listOf("editorial_suspended")), novena("c"))
        val prayed = mapOf("a" to setOf(1), "b" to setOf(1, 2), "suspended" to setOf(1, 2, 3), "c" to setOf(5))
        val list = summary(catalog, prayed)
        // Same (unknown) start: the catalogue's order, every time.
        assertEquals(listOf("a", "b", "c"), list.map { it.id })
        // Praying more days of one of them does not move it.
        assertEquals(listOf("a", "b", "c"), summary(catalog, prayed + ("c" to setOf(5, 1, 2))).map { it.id })
        // The suspended novena's stored days are untouched; it is simply not offered.
        assertEquals(setOf(1, 2, 3), prayed["suspended"])
    }

    @Test fun irregularDaysGapsAndUndatedCompletionsUseTheRealNumbers() {
        // A novena whose days are numbered 0 (preparation) to 9, and one whose days are not consecutive.
        val withZero = novena("zero", (0..9).toList())
        val sparse = novena("sparse", listOf(10, 20, 30, 40))
        val prayed = mapOf("zero" to setOf(0, 1, 3, 99), "sparse" to setOf(10, 30))
        // Imported days carry no date (completedAt = 0): they count as prayed, never as prayed today.
        val times = mapOf("zero" to mapOf(0 to 0L, 1 to 0L, 3 to 0L), "sparse" to mapOf(10 to 0L, 30 to at(today)))
        val list = summary(listOf(withZero, sparse), prayed, times).associateBy { it.id }
        val zero = list.getValue("zero")
        // The gap is the next day; the link uses its number (2), the ordinal only says how far along (3 of 10).
        assertEquals(2, zero.nextDay); assertEquals(3, zero.position); assertEquals(10, zero.total)
        // A stray stored number (99) is not one of this novena's days: ignored, not deleted.
        assertEquals(3, zero.prayed); assertNull(zero.prayedToday)
        val s = list.getValue("sparse")
        assertEquals(20, s.nextDay); assertEquals(2, s.position); assertEquals(30, s.prayedToday); assertEquals(3, s.prayedTodayPosition)
        assertNull(MyPathSummaryMath.completionDay(0L, zone)); assertNull(MyPathSummaryMath.completionDay(null, zone))
        // Without a date for «today» (a caller that does not ask) nothing is today.
        assertNull(MyPathSummaryMath.novenasInProgress(listOf(sparse), prayed, emptyMap(), times).single().prayedToday)
    }

    @Test fun unmarkingFinishingAndReopeningRecalculateFromTheRecords() {
        val joseph = novena("jose")
        val times = mapOf("jose" to (1..9).associateWith { at(today.minusDays(3L - it)) })
        // Unmark today's day 3 (its instant may still be in hand): today asks for day 3 again.
        val unmarked = summary(listOf(joseph), mapOf("jose" to setOf(1, 2)), times).single()
        assertNull(unmarked.prayedToday); assertEquals(3, unmarked.nextDay)
        // Every day prayed: the novena is finished, no longer in progress.
        assertTrue(summary(listOf(joseph), mapOf("jose" to (1..9).toSet()), times).isEmpty())
        // «Terminar novena» clears the days; reopening starts again from day 1.
        assertTrue(summary(listOf(joseph), mapOf("jose" to emptySet()), emptyMap()).isEmpty())
        val reopened = summary(listOf(joseph), mapOf("jose" to setOf(1)), mapOf("jose" to mapOf(1 to at(today))))
        assertEquals(1, reopened.single().prayedToday); assertEquals(2, reopened.single().nextDay)
    }

    @Test fun theDayOfACompletionIsReadInThePhonesCurrentZone() {
        // Marked at 22:30 in São Paulo: still that day there, already the next day in Lisbon.
        val late = LocalDateTime.of(today, java.time.LocalTime.of(22, 30)).atZone(zone).toInstant().toEpochMilli()
        assertEquals(today, MyPathSummaryMath.completionDay(late, zone))
        assertEquals(today.plusDays(1), MyPathSummaryMath.completionDay(late, ZoneId.of("Europe/Lisbon")))
        // The stored days and their order never change with the zone; only «today» moves.
        val joseph = novena("jose")
        val lisbon = MyPathSummaryMath.novenasInProgress(listOf(joseph), mapOf("jose" to setOf(1)), emptyMap(),
            mapOf("jose" to mapOf(1 to late)), today, ZoneId.of("Europe/Lisbon")).single()
        assertNull(lisbon.prayedToday); assertEquals(2, lisbon.nextDay); assertEquals(1, lisbon.prayed)
    }

    @Test fun completionTimesComeFromTheSnapshotWithoutTheMarkerRow() {
        val rows = listOf(
            NovenaDaySnapshotRow("novena-days-v1", null, null, null),
            NovenaDaySnapshotRow("novena-days-v1", "jose", 1, 0L),
            NovenaDaySnapshotRow("novena-days-v1", "jose", 2, 1_700_000_000_000L)
        )
        assertEquals(mapOf("jose" to mapOf(1 to 0L, 2 to 1_700_000_000_000L)), MyPathSummaryMath.completionTimes(rows))
        assertTrue(MyPathSummaryMath.completionTimes(rows.take(1)).isEmpty())
    }
}
