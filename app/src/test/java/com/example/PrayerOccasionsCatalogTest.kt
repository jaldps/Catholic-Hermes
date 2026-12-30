package com.example

import com.example.data.liturgy.CalendarDate
import com.example.data.repository.OccasionGroup
import com.example.data.repository.PrayerAndNovenaData
import com.example.data.repository.PrayerDetailsCatalog
import com.example.data.repository.PrayerOccasionsCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The "¿Por qué quieres rezar?" map (phase 3): every occasion points at real prayers, and dates highlight the right ones. */
class PrayerOccasionsCatalogTest {
    private val catalog = PrayerOccasionsCatalog.default
    private val prayers = PrayerDetailsCatalog.default.mergeInto(PrayerAndNovenaData.vaticanOfficialPrayers)

    @Test fun everyOccasionListsKnownPrayers() {
        val occasions = catalog.occasions
        assertTrue("occasions loaded", occasions.size >= 60)
        assertEquals(occasions.size, occasions.map { it.key }.toSet().size)
        OccasionGroup.entries.forEach { g -> assertTrue("group $g", occasions.any { it.group == g }) }
        val ids = prayers.map { it.id }.toSet()
        occasions.forEach { o ->
            assertTrue("${o.key} has prayers", o.prayerIds.isNotEmpty())
            o.prayerIds.forEach { assertTrue("${o.key}: $it exists", it in ids) }
            listOf(o.title, o.subtitle).forEach { t ->
                assertTrue("${o.key} labelled in es/en/pt", t.es.isNotBlank() && t.en.isNotBlank() && t.pt.isNotBlank())
            }
        }
    }

    @Test fun theAntiphonOfAdventIsNotAPrayerForMissions() {
        val raw = com.example.data.repository.PrayerAndNovenaData.vaticanOfficialPrayers.single { it.id == "alma_missionum" }
        assertEquals("Alma Redemptoris Mater", raw.latinTitle)
        assertEquals(listOf("marian", "daily_routine"), raw.thematicTags)
        assertEquals("the entry and its reviewed text agree", raw,
            com.example.data.repository.PrayerDetailsCatalog.default.mergeInto(listOf(raw)).first { it.id == raw.id })
    }

    @Test fun everyPrayerHasAnOccasion() {
        prayers.forEach { p -> assertTrue("${p.id} is tagged", catalog.occasionsFor(p.id).isNotEmpty()) }
        assertTrue(catalog.occasionsFor("memorare").any { it.key == "help" })
    }

    @Test fun immaculateConceptionDayHighlightsAdventAndTheFeast() {
        val h = catalog.highlights(CalendarDate(2026, 12, 8))
        assertEquals("advent", h.first().occasion.key)
        assertEquals(0, h.first { it.occasion.key == "immaculate" }.daysAway)
        assertEquals(4, h.first { it.occasion.key == "guadalupe" }.daysAway)
        assertTrue("Ambrose was yesterday", h.none { it.occasion.key == "st_ambrose" })
    }

    @Test fun movableCelebrationsAreFound() {
        // Pentecost 2027 is 16 May.
        val h = catalog.highlights(CalendarDate(2027, 5, 12))
        assertEquals(4, h.first { it.occasion.key == "pentecost" }.daysAway)
        assertTrue("Easter season", h.any { it.occasion.key == "easter" && it.daysAway == 0 })
    }
}
