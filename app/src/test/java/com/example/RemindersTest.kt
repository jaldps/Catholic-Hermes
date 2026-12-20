package com.example

import com.example.data.reminders.NovenaState
import com.example.data.reminders.ReminderCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class RemindersTest {

    @Test
    fun catalogHasEightDailyDevotionsWithTrilingualText() {
        assertEquals(8, ReminderCatalog.DEFAULTS.size)
        for (r in ReminderCatalog.DEFAULTS) {
            assertTrue(r.id.isNotBlank())
            assertTrue(r.titleEs.isNotBlank())
            assertTrue(r.titleEn.isNotBlank())
            assertTrue(r.titlePt.isNotBlank())
            assertTrue(r.defaultHour in 0..23)
            assertTrue(r.defaultMinute in 0..59)
        }
        assertEquals(
            setOf("angelus_morning", "angelus_midday", "angelus_evening", "coronilla", "morning_prayer", "night_prayer", "rosary", "daily_reading"),
            ReminderCatalog.DEFAULTS.map { it.id }.toSet(),
        )
    }

    @Test
    fun novenaStartsAtDayOne() {
        val today = LocalDate.now().toEpochDay()
        val novena = NovenaState("San Judas", today)
        assertEquals(1, novena.dayNumber(today))
        assertFalse(novena.isComplete(today))
    }

    @Test
    fun novenaRemainsActiveThroughDayNineAndEndsOnDayTen() {
        val start = LocalDate.of(2026, 11, 12).toEpochDay()
        val novena = NovenaState("San Judas", start)
        assertEquals(0, novena.elapsedDays(start - 1))
        assertEquals(0, novena.elapsedDays(start))
        assertEquals(8, novena.elapsedDays(start + 8))
        assertEquals(9, novena.elapsedDays(start + 9))
        assertEquals(9, novena.elapsedDays(start + 30))
        assertFalse(novena.isActive(start - 1))
        assertEquals(8, novena.dayNumber(start + 7))
        assertTrue(novena.isActive(start + 7))
        assertEquals(9, novena.dayNumber(start + 8))
        assertTrue(novena.isActive(start + 8))
        assertFalse(novena.isComplete(start + 8))
        assertEquals(9, novena.dayNumber(start + 9))
        assertFalse(novena.isActive(start + 9))
        assertTrue(novena.isComplete(start + 9))
    }

    @Test
    fun novenaClampsAfterCompletion() {
        val today = LocalDate.now().toEpochDay()
        val novena = NovenaState("San Judas", today - 30)
        assertEquals(9, novena.dayNumber(today))
        assertTrue(novena.isComplete(today))
    }
}
