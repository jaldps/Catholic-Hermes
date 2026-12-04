package com.example

import com.example.data.liturgy.CalendarDate
import com.example.data.liturgy.LiturgicalCalendar
import com.example.data.liturgy.LiturgicalSeason
import com.example.data.models.AppLanguage
import com.example.ui.screens.HomePrayerSlot
import com.example.ui.screens.HomePrayerSlot.ANGELUS_EVENING
import com.example.ui.screens.HomePrayerSlot.ANGELUS_MORNING
import com.example.ui.screens.HomePrayerSlot.ANGELUS_NOON
import com.example.ui.screens.HomePrayerSlot.CHAPLET
import com.example.ui.screens.HomePrayerSlot.MORNING_RITUAL
import com.example.ui.screens.HomePrayerSlot.NIGHT_RITUAL
import com.example.ui.screens.homePrayerMoment
import com.example.ui.screens.homePrayerTitle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

/** Home's «Oración del momento» schedule (owner, 4 December 2026), hour by hour. */
class HomePrayerScheduleTest {
    private fun expected(hour: Int, ritualOpened: Boolean): Pair<HomePrayerSlot, HomePrayerSlot> = when (hour) {
        0, 1, 2, 3 -> NIGHT_RITUAL to MORNING_RITUAL
        4, 5 -> MORNING_RITUAL to ANGELUS_MORNING
        6, 7, 8, 9, 10, 11 -> ANGELUS_MORNING to (if (ritualOpened) ANGELUS_NOON else MORNING_RITUAL)
        12, 13, 14 -> ANGELUS_NOON to CHAPLET
        15, 16, 17 -> CHAPLET to ANGELUS_EVENING
        18, 19 -> ANGELUS_EVENING to NIGHT_RITUAL
        else -> NIGHT_RITUAL to MORNING_RITUAL
    }

    @Test fun everyHourWithAndWithoutTheMorningRitual() {
        for (opened in listOf(false, true)) for (hour in 0..23) {
            val moment = homePrayerMoment(hour, opened)
            assertEquals("$hour:00, ritual opened = $opened", expected(hour, opened), moment.now to moment.next)
            assertNotEquals("Now and next differ at $hour:00", moment.now, moment.next)
            assertNotEquals("Row tags stay unique at $hour:00", moment.now.testTag, moment.nextTag)
            assertEquals("Only the morning ritual still due after the Angelus is «Pendiente hoy» ($hour:00)",
                hour in 6..11 && !opened, moment.nextPendingToday)
        }
    }

    @Test fun clockTimesAndTagsOfEachSlot() {
        assertEquals(listOf(4, 6, 12, 15, 18, 20), HomePrayerSlot.entries.map { it.clockHour })
        assertEquals("home_morning_prayers_tile", MORNING_RITUAL.testTag)
        assertEquals("home_angelus_tile", ANGELUS_MORNING.testTag)
        assertEquals("home_chaplet_tile", CHAPLET.testTag)
        assertEquals("home_night_prayers_tile", NIGHT_RITUAL.testTag)
        // 06:00–11:59 once the ritual is open: two Angelus rows, the second one tagged apart.
        assertEquals("home_angelus_tile_next", homePrayerMoment(8, true).nextTag)
        // Laudes is no longer part of Home's sequence.
        assertEquals(setOf(MORNING_RITUAL, ANGELUS_MORNING, ANGELUS_NOON, CHAPLET, ANGELUS_EVENING, NIGHT_RITUAL),
            (0..23).flatMap { h -> listOf(true, false).flatMap { homePrayerMoment(h, it).let { m -> listOf(m.now, m.next) } } }.toSet())
    }

    @Test fun theRitualCountsAsOpenedOnlyInTheMorning() {
        assertEquals((4..11).toList(), (0..23).filter { com.example.ui.screens.morningRitualCountsAt(it) })
    }

    @Test fun angelusTitleFollowsTheSeason() {
        val eastertide = CalendarDate(2026, 4, 12)
        val advent = CalendarDate(2026, 12, 4)
        assertEquals(LiturgicalSeason.EASTER, LiturgicalCalendar.seasonOf(eastertide))
        assertNotEquals(LiturgicalSeason.EASTER, LiturgicalCalendar.seasonOf(advent))
        for (slot in listOf(ANGELUS_MORNING, ANGELUS_NOON, ANGELUS_EVENING)) {
            assertEquals("Regina Caeli", homePrayerTitle(slot, eastertide, AppLanguage.ES))
            assertEquals("El Ángelus", homePrayerTitle(slot, advent, AppLanguage.ES))
            assertEquals("The Angelus", homePrayerTitle(slot, advent, AppLanguage.EN))
            assertEquals("O Angelus", homePrayerTitle(slot, advent, AppLanguage.PT))
        }
        assertEquals("Ritual de la mañana", homePrayerTitle(MORNING_RITUAL, advent, AppLanguage.ES))
        assertEquals("Ritual de la noche", homePrayerTitle(NIGHT_RITUAL, eastertide, AppLanguage.ES))
        assertEquals("Coronilla de la Misericordia", homePrayerTitle(CHAPLET, eastertide, AppLanguage.ES))
    }
}
