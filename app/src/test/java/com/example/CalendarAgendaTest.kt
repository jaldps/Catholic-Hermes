package com.example

import com.example.data.liturgy.CalendarDate
import com.example.data.liturgy.CalendarRules
import com.example.data.notices.FridayPenance
import com.example.data.repository.CatholicDataRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** C03 of docs/projects/vida-catolica: the four-week agenda carries its dates and the same discipline as the reminders. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CalendarAgendaTest {
    private fun <T> withRepo(today: CalendarDate, block: (CatholicDataRepository) -> T): T {
        val repo = CatholicDataRepository(dateProvider = { today }, saintsCatalog = saintsFixtureCatalog("[]"))
        return try { block(repo) } finally { repo.close() }
    }

    @Test fun everyRowCarriesItsDateInOrderAcrossYearAndLeapDay() {
        for (start in listOf(CalendarDate(2026, 12, 20), CalendarDate(2028, 2, 20))) withRepo(start) { repo ->
            val days = repo.calendarAgenda(start)
            assertEquals(start, days.first().date)
            val dates = days.map { requireNotNull(it.date) }
            assertEquals(dates, dates.sortedBy { it.toEpochDay() })
            assertEquals(dates.size, dates.toSet().size)
            days.forEach { assertEquals(it.date!!.day, it.dayOfMonth) }
            assertTrue(dates.all { it.toEpochDay() - start.toEpochDay() in 0..27 })
        }
        // The year boundary and 29-II are reached with their own dates.
        withRepo(CalendarDate(2026, 12, 20)) { repo -> assertTrue(repo.calendarAgenda().any { it.date == CalendarDate(2027, 1, 1) }) }
        withRepo(CalendarDate(2028, 2, 20)) { repo -> assertTrue(repo.calendarAgenda().any { it.date == CalendarDate(2028, 2, 27) }) }
    }

    @Test fun lentenFridayIsListedWithItsDiscipline() = withRepo(CalendarDate(2026, 3, 5)) { repo ->
        val friday = repo.calendarAgenda().firstOrNull { it.date == CalendarDate(2026, 3, 6) }
        assertNotNull("6-III-2026 is a Friday of Lent", friday)
        assertTrue(friday!!.isFastOrAbstinence)
        assertNotNull(friday.fastingRule)
        // The agenda does not resolve passage texts for every row.
        assertNull(friday.missalMeditation)
    }

    @Test fun solemnityOnFridayCarriesNoAbstinenceAndOrdinaryFridaysFollowTheReadersChoice() = withRepo(CalendarDate(2026, 6, 8)) { repo ->
        val off = repo.calendarAgenda(fridayPenance = FridayPenance.OFF)
        val heart = off.first { it.date == CalendarDate(2026, 6, 12) }
        assertFalse("Sacred Heart is a solemnity", heart.isFastOrAbstinence)
        assertNull(off.firstOrNull { it.date == CalendarDate(2026, 6, 19) })
        val meat = repo.calendarAgenda(fridayPenance = FridayPenance.MEAT)
        val ordinary = meat.first { it.date == CalendarDate(2026, 6, 19) }
        assertTrue(ordinary.isFastOrAbstinence)
        assertFalse(meat.first { it.date == CalendarDate(2026, 6, 12) }.isFastOrAbstinence)
    }

    @Test fun ashWednesdayAndGoodFridayAreFastDaysAndRulesMoveTheAgenda() {
        withRepo(CalendarDate(2026, 2, 16)) { repo ->
            val ash = repo.calendarAgenda().first { it.date == CalendarDate(2026, 2, 18) }
            assertTrue(ash.isFastOrAbstinence)
        }
        withRepo(CalendarDate(2026, 3, 30)) { repo ->
            assertTrue(repo.calendarAgenda().first { it.date == CalendarDate(2026, 4, 3) }.isFastOrAbstinence)
        }
        withRepo(CalendarDate(2026, 5, 11)) { repo ->
            val title = { d: CalendarDate, r: CalendarRules -> repo.calendarAgenda(rules = r).firstOrNull { it.date == d }?.celebrationTitle?.en }
            assertTrue(title(CalendarDate(2026, 5, 14), CalendarRules())!!.contains("Ascension"))
            assertTrue(title(CalendarDate(2026, 5, 17), CalendarRules(ascensionOnSunday = true))!!.contains("Ascension"))
        }
    }

    /**
     * C03 single table: for each date and setting, the agenda row and Home/clock observances (one source,
     * [com.example.data.notices.todayObservances]) agree on discipline, and Sunday never adds a precept line.
     */
    @Test fun agendaAndObservancesAgreeOnEveryCase() {
        data class Case(val date: CalendarDate, val rules: CalendarRules, val friday: FridayPenance, val penance: Boolean)
        val cases = listOf(
            Case(CalendarDate(2026, 2, 18), CalendarRules(), FridayPenance.OFF, true),   // Ash Wednesday
            Case(CalendarDate(2026, 3, 6), CalendarRules(), FridayPenance.OFF, true),    // Friday of Lent
            Case(CalendarDate(2026, 4, 3), CalendarRules(), FridayPenance.OFF, true),    // Good Friday
            Case(CalendarDate(2026, 6, 12), CalendarRules(), FridayPenance.MEAT, false), // Sacred Heart, solemnity on Friday
            Case(CalendarDate(2026, 6, 19), CalendarRules(), FridayPenance.OFF, false),  // ordinary Friday, no choice made
            Case(CalendarDate(2026, 6, 19), CalendarRules(), FridayPenance.MEAT, true),  // ordinary Friday, abstinence chosen
            Case(CalendarDate(2026, 6, 19), CalendarRules(), FridayPenance.OTHER, true), // ordinary Friday, local penance
            Case(CalendarDate(2026, 12, 25), CalendarRules(), FridayPenance.MEAT, false),// Christmas on Friday
            Case(CalendarDate(2026, 5, 17), CalendarRules(ascensionOnSunday = true), FridayPenance.OFF, false) // Sunday with solemnity
        )
        for (c in cases) withRepo(c.date) { repo ->
            val row = repo.calendarAgenda(c.date, c.rules, c.friday).first()
            assertEquals(c.date, row.date)
            assertEquals("${c.date} ${c.friday}", c.penance, row.isFastOrAbstinence)
            val observances = com.example.data.notices.todayObservances(c.date,
                com.example.data.notices.NoticeContext(rules = c.rules, fridayPenance = c.friday), com.example.data.models.AppLanguage.ES)
            val penanceLines = observances.count { it.destination == "HOME" }
            assertEquals("${c.date} ${c.friday}", if (c.penance) 1 else 0, penanceLines)
            if (c.date.isSunday) {
                assertTrue(observances.any { it.title.contains("Misa dominical") })
                assertFalse(observances.any { it.title.contains("precepto") })
            }
        }
    }
}
