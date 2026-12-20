package com.example

import com.example.data.liturgy.CalendarDate
import com.example.data.liturgy.CalendarRules
import com.example.data.liturgy.CelebrationRank
import com.example.data.liturgy.CelebrationSource
import com.example.data.liturgy.GeneralRomanSanctoral
import com.example.data.liturgy.LiturgicalCalendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * C01 of docs/projects/vida-catolica: every day carries the identity of what is celebrated, separate from its
 * title and from the key of its readings, with transfers shown once on the observed date.
 */
class CelebrationIdentityTest {

    private fun d(y: Int, m: Int, day: Int) = CalendarDate(y, m, day)

    /** The eight combinations of the three transfer choices. */
    private val allRules = (0 until 8).map { CalendarRules(it and 1 != 0, it and 2 != 0, it and 4 != 0) }

    private fun daysOf(year: Int): Sequence<CalendarDate> =
        generateSequence(d(year, 1, 1)) { it.plusDays(1) }.takeWhile { it.year == year }

    @Test
    fun memorialIsIdentifiedByItsKeyNotByTheFerialReadings() {
        val info = LiturgicalCalendar.dayInfo(d(2026, 1, 28))
        assertEquals("ot_3_day3", info.lectionaryKey)
        assertEquals("thomas_aquinas_priest", info.celebration.id)
        assertEquals(CelebrationSource.GENERAL_ROMAN, info.celebration.source)
        assertEquals("thomas_aquinas_priest", info.celebration.sanctoralKey)
    }

    @Test
    fun twoOptionalMemorialsKeepTheFeriaAndBothIds() {
        val info = LiturgicalCalendar.dayInfo(d(2026, 1, 20))
        assertEquals(CelebrationRank.OPTIONAL_MEMORIAL, info.rank)
        assertEquals(CelebrationSource.SEASON, info.celebration.source)
        assertEquals(info.lectionaryKey, info.celebration.id)
        assertNull(info.celebration.sanctoralKey)
        assertEquals(listOf("fabian_i_pope", "sebastian_of_milan_martyr"), info.optionalCelebrationIds)
        assertEquals(info.optionalCelebrations.size, info.optionalCelebrationIds.size)
    }

    @Test
    fun immaculateHeartWithAnotherMemorialIsTwoOptionsOverTheFeria() {
        val info = LiturgicalCalendar.dayInfo(d(2026, 6, 13))
        assertEquals(CelebrationSource.SEASON, info.celebration.source)
        assertEquals(listOf("immaculate_heart", "anthony_of_padua_priest"), info.optionalCelebrationIds)
    }

    @Test
    fun feriaHasASeasonalIdentityWithoutSaint() {
        val info = LiturgicalCalendar.dayInfo(d(2026, 10, 12))
        assertEquals(CelebrationSource.SEASON, info.celebration.source)
        assertEquals(info.lectionaryKey, info.celebration.id)
        assertNull(info.celebration.sanctoralKey)
        assertTrue(info.optionalCelebrationIds.isEmpty())
    }

    @Test
    fun coincidingSolemnitiesMoveOnceToTheObservedDate() {
        // 2024: the Annunciation falls in Holy Week and moves after the Easter octave.
        val usual = LiturgicalCalendar.dayInfo(d(2024, 3, 25))
        assertFalse(usual.celebration.id == "annunciation")
        val moved = LiturgicalCalendar.dayInfo(d(2024, 4, 8))
        assertEquals("annunciation", moved.celebration.id)
        assertEquals(d(2024, 3, 25), moved.transferredFrom)
        assertEquals("annunciation_of_the_lord", moved.celebration.sanctoralKey)
        // 2024: the Immaculate Conception falls on the Second Sunday of Advent and moves to Monday.
        assertEquals("advent_2_sunday", LiturgicalCalendar.dayInfo(d(2024, 12, 8)).celebration.id)
        val immaculate = LiturgicalCalendar.dayInfo(d(2024, 12, 9))
        assertEquals("immaculate_conception", immaculate.celebration.id)
        assertEquals(d(2024, 12, 8), immaculate.transferredFrom)
    }

    @Test
    fun userTransfersRecordTheUsualThursday() {
        val sunday = CalendarRules(ascensionOnSunday = true, corpusChristiOnSunday = true)
        val ascension = LiturgicalCalendar.dayInfo(d(2026, 5, 17), sunday)
        assertEquals("ascension", ascension.celebration.id)
        assertEquals(d(2026, 5, 14), ascension.transferredFrom)
        val corpus = LiturgicalCalendar.dayInfo(d(2026, 6, 7), sunday)
        assertEquals("corpus_christi", corpus.celebration.id)
        assertEquals(d(2026, 6, 4), corpus.transferredFrom)
        // By default nothing is transferred.
        assertNull(LiturgicalCalendar.dayInfo(d(2026, 5, 14)).transferredFrom)
    }

    @Test
    fun baptismFollowsAnEpiphanyMovedToTheSeventhOrEighth() {
        val rules = CalendarRules(epiphanyOnSunday = true)
        for (year in 2024..2030) {
            val epiphany = LiturgicalCalendar.epiphany(year, rules)
            val info = LiturgicalCalendar.dayInfo(epiphany, rules)
            assertEquals("$year", "epiphany", info.celebration.id)
            if (epiphany != d(year, 1, 6)) assertEquals("$year", d(year, 1, 6), info.transferredFrom)
            val baptismDays = daysOf(year).filter { it.month == 1 }
                .filter { LiturgicalCalendar.dayInfo(it, rules).celebration.id == "baptism_of_the_lord" }.toList()
            assertEquals("$year", 1, baptismDays.size)
            if (epiphany.day >= 7) assertEquals("$year", epiphany.plusDays(1), baptismDays.single())
        }
    }

    @Test
    fun everyCelebrationAppearsAtMostOncePerYearUnderEveryRuleCombination() {
        for (rules in allRules) for (year in 2024..2030) {
            val seen = HashMap<String, CalendarDate>()
            for (date in daysOf(year)) {
                val info = LiturgicalCalendar.dayInfo(date, rules)
                info.transferredFrom?.let { assertTrue("$rules $date", it != date) }
                if (info.celebration.source == CelebrationSource.SEASON) continue
                val earlier = seen.put(info.celebration.id, date)
                assertNull("$rules ${info.celebration.id} on $earlier and $date", earlier)
            }
        }
    }

    @Test
    fun identitiesAreTheSameInEveryLanguageAndPointToKnownKeys() {
        val sanctoral = GeneralRomanSanctoral.fixed.map { it.key }.toSet()
        for (alias in LiturgicalCalendar.sanctoralAliases.values) assertTrue(alias, alias in sanctoral)
        for (rules in allRules) for (date in daysOf(2026)) {
            val info = LiturgicalCalendar.dayInfo(date, rules)
            info.celebration.sanctoralKey?.let { assertTrue("$date $it", it in sanctoral) }
            if (info.celebration.source == CelebrationSource.GENERAL_ROMAN) assertTrue(info.celebration.id in sanctoral)
            // Ids carry no translated text: an optional memorial never replaces the feria.
            assertFalse(date.toString(), info.celebration.id.contains(' '))
            if (info.optionalCelebrationIds.isNotEmpty()) assertEquals(CelebrationSource.SEASON, info.celebration.source)
            for (id in info.optionalCelebrationIds) assertNotNull(id)
        }
    }

    @Test
    fun correctedTitlesAtTheSanctoralSource() {
        val thomas = GeneralRomanSanctoral.fixed.single { it.key == "thomas_aquinas_priest" }.title
        assertTrue(thomas.es, thomas.es.contains("presbítero") && !thomas.es.contains("obispo"))
        val fabian = GeneralRomanSanctoral.fixed.single { it.key == "fabian_i_pope" }.title
        assertTrue(fabian.pt, fabian.pt.contains("papa e mártir"))
    }

    @Test
    fun recentInscriptionsStartInTheYearTheirDecreeWasPublished() {
        fun ids(date: CalendarDate) = LiturgicalCalendar.dayInfo(date).let { it.optionalCelebrationIds + it.celebration.id }
        assertFalse("teresa_of_calcutta_virgin" in ids(d(2024, 9, 5)))
        assertTrue("teresa_of_calcutta_virgin" in ids(d(2025, 9, 5)))
        assertFalse("john_henry_newman_priest" in ids(d(2025, 10, 9)))
        assertTrue("john_henry_newman_priest" in ids(d(2026, 10, 9)))
        // The catalog of the sanctoral keeps both rows for every year.
        assertTrue(GeneralRomanSanctoral.fixed.any { it.key == "teresa_of_calcutta_virgin" })
        assertTrue(GeneralRomanSanctoral.fixed.any { it.key == "john_henry_newman_priest" })
    }
}
