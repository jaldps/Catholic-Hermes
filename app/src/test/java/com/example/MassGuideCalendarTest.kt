package com.example

import com.example.data.liturgy.CalendarDate
import com.example.data.liturgy.LiturgicalServiceGuidance
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MassGuideCalendarTest {
    @Test fun palmSundayTriduumAndChristmasHaveTheirOwnGuidance() {
        val specialDates = listOf(
            CalendarDate(2026, 3, 29), // Palm Sunday
            CalendarDate(2026, 4, 2),  // Holy Thursday
            CalendarDate(2026, 4, 3),  // Good Friday
            CalendarDate(2026, 4, 4),  // Holy Saturday
            CalendarDate(2026, 12, 25)
        )
        for (date in specialDates) {
            assertNotNull(date.toString(), LiturgicalServiceGuidance.forDate(date))
            assertFalse(date.toString(), LiturgicalServiceGuidance.allowsOrdinaryGuide(date, null, alternatives = false))
        }
    }

    @Test fun goodFridayMovesAndItsNoticeIdentifiesTheCelebrationInThreeLanguages() {
        val first = CalendarDate(2026, 4, 3)
        val next = CalendarDate(2027, 3, 26)
        assertTrue(LiturgicalServiceGuidance.isGoodFriday(first))
        assertTrue(LiturgicalServiceGuidance.isGoodFriday(next))
        assertFalse(LiturgicalServiceGuidance.isGoodFriday(first.plusDays(-1)))
        assertFalse(LiturgicalServiceGuidance.isGoodFriday(first.plusDays(1)))
        val notice = checkNotNull(LiturgicalServiceGuidance.forDate(first))
        assertTrue(notice.es.contains("no se celebra Misa") && notice.es.contains("Celebración de la Pasión del Señor"))
        assertTrue(notice.en.contains("Mass is not celebrated") && notice.en.contains("Celebration of the Passion of the Lord"))
        assertTrue(notice.pt.contains("não se celebra Missa") && notice.pt.contains("Celebração da Paixão do Senhor"))
    }

    @Test fun ordinaryFormsStayAvailableOnSolemnitiesAndChristmasEve() {
        val ordinaryForms = listOf(
            CalendarDate(2026, 4, 5) to "Domingo de Pascua de la Resurrección del Señor",
            CalendarDate(2026, 5, 24) to "Pentecost Sunday – Mass during the Day",
            CalendarDate(2026, 5, 17) to "Ascensão do Senhor",
            CalendarDate(2026, 10, 12) to null,
            CalendarDate(2026, 12, 24) to null
        )
        for ((date, title) in ordinaryForms) {
            assertNull(date.toString(), LiturgicalServiceGuidance.forDate(date))
            assertTrue(date.toString(), LiturgicalServiceGuidance.allowsOrdinaryGuide(date, title, alternatives = false))
        }
    }

    @Test fun vigilAndAlternativeLabelsSuspendTheOrdinaryGuide() {
        val specialForms = listOf(
            CalendarDate(2026, 4, 5) to "Easter Vigil in the Holy Night",
            CalendarDate(2026, 5, 24) to "Missa da Vigília de Pentecostes",
            CalendarDate(2026, 12, 24) to "Misa de la Vigilia de Navidad",
            CalendarDate(2026, 5, 17) to "Evangelio · forma breve"
        )
        for ((date, title) in specialForms) {
            assertFalse(title, LiturgicalServiceGuidance.allowsOrdinaryGuide(date, title, alternatives = false))
        }
        assertFalse(LiturgicalServiceGuidance.allowsOrdinaryGuide(CalendarDate(2026, 5, 17), null, alternatives = true))
    }
}
