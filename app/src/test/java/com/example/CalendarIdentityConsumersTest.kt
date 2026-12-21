package com.example

import com.example.data.liturgy.CalendarDate
import com.example.data.models.isOmitted
import com.example.data.repository.CatholicDataRepository
import com.example.data.repository.PrayerOccasionsCatalog
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * C02 of docs/projects/vida-catolica: highlighted days, the saint of the day and «También hoy» follow the
 * celebration the calendar resolved (identity, transfers, rules), never a raw date, a title or a local feast.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CalendarIdentityConsumersTest {
    private val catalog = PrayerOccasionsCatalog.default

    @Test fun annunciationMovedOutOfHolyWeekIsHighlightedOnItsObservedDate() {
        // 2024: 25-III is Monday of Holy Week; the Annunciation is kept on 8-IV.
        assertTrue(catalog.highlights(CalendarDate(2024, 3, 24)).none { it.occasion.key == "annunciation" })
        val april = catalog.highlights(CalendarDate(2024, 4, 1)).first { it.occasion.key == "annunciation" }
        assertEquals(CalendarDate(2024, 4, 8), april.date)
        assertEquals(7, april.daysAway)
        assertEquals(CalendarDate(2024, 4, 8), catalog.nextFeastDates(CalendarDate(2024, 3, 24))["annunciation"]?.first())
    }

    @Test fun immaculateConceptionOnAdventSundayIsHighlightedForMonday() {
        val h = catalog.highlights(CalendarDate(2024, 12, 8))
        assertEquals("advent", h.first().occasion.key)
        val immaculate = h.first { it.occasion.key == "immaculate" }
        assertEquals(CalendarDate(2024, 12, 9), immaculate.date)
        assertEquals(1, immaculate.daysAway)
    }

    @Test fun localFeastsStaySearchableButAreNeverHighlightedOrDated() {
        val aparecida = catalog.byKey("aparecida")
        assertNotNull(aparecida)
        assertTrue(aparecida!!.calendar.isEmpty())
        assertTrue(aparecida.prayerIds.isNotEmpty())
        for (d in 5..12) assertTrue(catalog.highlights(CalendarDate(2026, 10, d)).none { it.occasion.key == "aparecida" })
        assertNull(catalog.nextFeastDates(CalendarDate(2026, 10, 1))["aparecida"])
        // Every listed identity exists in the calendar for some day of 2024–2026 (a celebration can be impeded in one year,
        // as the Visitation is by Trinity Sunday in 2026).
        val seen = HashSet<String>()
        var date = CalendarDate(2024, 1, 1)
        while (date.year <= 2026) {
            seen += com.example.data.liturgy.LiturgicalCalendar.celebrationIdsOf(com.example.data.liturgy.LiturgicalCalendar.dayInfo(date))
            date = date.plusDays(1)
        }
        catalog.occasions.flatMap { o -> o.calendar.map { o.key to it } }.forEach { (key, id) -> assertTrue("$key: $id", id in seen) }
    }

    @Test fun transferRulesMoveTheHighlight() {
        val rules = com.example.data.liturgy.CalendarRules(corpusChristiOnSunday = true)
        val thursday = catalog.highlights(CalendarDate(2026, 6, 1)).first { it.occasion.key == "adoration" }
        assertEquals(CalendarDate(2026, 6, 4), thursday.date)
        val sunday = catalog.highlights(CalendarDate(2026, 6, 1), rules = rules).first { it.occasion.key == "adoration" }
        assertEquals(CalendarDate(2026, 6, 7), sunday.date)
    }

    @Test fun generalSaintsComeFromIdentityNotTitles() {
        fun keys(y: Int, m: Int, d: Int): List<String> {
            val repo = CatholicDataRepository(dateProvider = { CalendarDate(y, m, d) }, saintsCatalog = saintsFixtureCatalog("[]"))
            return try { repo.generalSaintsFor(CalendarDate(y, m, d)).map { it.key } } finally { repo.close() }
        }
        assertEquals(listOf("thomas_aquinas_priest"), keys(2026, 1, 28))
        // A native solemnity reaches its saint through the explicit alias, not by comparing titles.
        assertEquals(listOf("joseph_spouse_of_mary"), keys(2026, 3, 19))
        assertEquals(setOf("fabian_i_pope", "sebastian_of_milan_martyr"), keys(2026, 1, 20).toSet())
        // A feria (Aparecida's day) and a feast of the Lord have no saint.
        assertTrue(keys(2026, 10, 12).isEmpty())
        assertTrue(keys(2026, 8, 6).isEmpty())
    }

    @Test fun withoutAGeneralSaintTheRowIsOmitted(): Unit = runBlocking {
        val repo = CatholicDataRepository(dateProvider = { CalendarDate(2026, 10, 12) }, saintsCatalog = saintsFixtureCatalog("[]"))
        try {
            repo.applyPersistedLanguage(com.example.data.models.AppLanguage.ES)
            withTimeout(10_000) { repo.saintOfTheDayFlow.first { it.isOmitted } }
        } finally { repo.close() }
    }

    @Test fun alsoTodayNeedsAnAccreditedGeneralCorrespondence() {
        val world = """[
 {"key":"w_without","name":{"es":"Sin correspondencia","en":"Without","pt":"Sem"},"region":"asia","country":{"es":"X","en":"X","pt":"X"},"month":1,"day":28},
 {"key":"w_with","name":{"es":"Con correspondencia","en":"With","pt":"Com"},"region":"asia","country":{"es":"Y","en":"Y","pt":"Y"},"month":1,"day":27,"general":"thomas_aquinas_priest"}
]"""
        val c = worldFixtureCatalog(world)
        val ids = com.example.data.liturgy.LiturgicalCalendar.celebrationIdsOf(
            com.example.data.liturgy.LiturgicalCalendar.dayInfo(CalendarDate(2026, 1, 28)))
        // The local date alone (w_without on 28-I) does not promote the page; the accredited correspondence does.
        assertEquals(listOf("w_with"), c.alsoToday(ids).map { it.key })
        assertFalse(c.worldOn(1, 28).isEmpty())
        assertTrue(c.alsoToday(com.example.data.liturgy.LiturgicalCalendar.celebrationIdsOf(
            com.example.data.liturgy.LiturgicalCalendar.dayInfo(CalendarDate(2026, 10, 12)))).isEmpty())
    }
    @Test fun aDateImpededThisYearShowsNextYearsDate() {
        // 31-V-2026 is Trinity Sunday, so the Visitation is not kept that year; the occasion still shows 31-V-2027.
        assertEquals(CalendarDate(2027, 5, 31), catalog.nextFeastDates(CalendarDate(2026, 5, 1))["visitation"]?.first())
    }

    @Test fun aGeneralSaintEnrichedFromTheEnglishFeedKeepsTextInEveryLanguage() {
        val repo = CatholicDataRepository(scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Job().apply { cancel() }))
        try {
            val title = com.example.data.models.LocalizedText("Santo Tomás de Aquino", "Saint Thomas Aquinas", "São Tomás de Aquino")
            val empty = com.example.data.models.LocalizedText("", "", "")
            val bundled = repo.saintOfTheDay.copy(id = "saint_general_thomas_aquinas_priest_2026-01-28", name = title,
                biography = empty, intercessionPrayer = empty, patronages = empty)
            val feed = com.example.data.news.DailySaintsDay("01-28", "January 28", listOf(com.example.data.news.DailySaint(
                "Thomas Aquinas", "January 28", "Thirteenth century", emptyList(), null, "A biography", null, null)))
            val s = repo.mapDailySaints(feed, bundled)
            assertEquals("Santo Tomás de Aquino", s.name.es)
            assertEquals("A biography", s.biography.es)
            assertEquals("A biography", s.biography.pt)
            assertTrue(s.intercessionPrayer.es.isNotBlank())
        } finally { repo.close() }
    }
}
