package com.example

import com.example.data.liturgy.CalendarDate
import com.example.data.liturgy.CalendarRules
import com.example.data.models.AppLanguage
import com.example.data.news.MassGospelStore
import com.example.data.news.MassReadingOrigin
import com.example.data.news.MassReadingPreference
import com.example.data.news.MassSection
import com.example.data.news.MassSelectionKey
import com.example.data.news.ResolvedGospel
import com.example.data.news.resolveMass
import com.example.data.repository.PrayerAndNovenaData
import com.example.data.repository.PrayerDetailsCatalog
import com.example.data.repository.PrayerOccasionsCatalog
import com.example.ui.screens.AccompanimentNeed
import com.example.ui.screens.NeedStep
import com.example.ui.screens.confirmedDayGospel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** A03: the needs link only verified prayers in ES/EN/PT, and the Gospel of the day is only the one M01 confirmed. */
class PrayerAccompanimentPilotsTest {
    private val prayers = PrayerDetailsCatalog.default.mergeInto(PrayerAndNovenaData.vaticanOfficialPrayers)
    private val occasions = PrayerOccasionsCatalog.default

    @Test fun everyNeedLinksOnlyPrayersOfTheCatalogueInTheThreeLanguages() {
        AccompanimentNeed.entries.forEach { need ->
            need.prayerIds.forEach { id ->
                val prayer = prayers.firstOrNull { it.id == id }
                assertNotNull("${need.tag}: $id is in the catalogue", prayer)
                listOf(prayer!!.title, prayer.leaderText).forEach { text ->
                    assertTrue("${need.tag}: $id in es/en/pt", text.es.isNotBlank() && text.en.isNotBlank() && text.pt.isNotBlank())
                }
            }
        }
    }

    @Test fun everyNeedOpensItsOccasionAndItsMainPrayerBelongsToIt() {
        AccompanimentNeed.entries.forEach { need ->
            val occasion = occasions.byKey(need.occasionKey)
            assertNotNull("${need.tag}: occasion ${need.occasionKey}", occasion)
            (need.main as? NeedStep.Prayer)?.let { assertTrue("${need.tag}: ${it.id} in ${need.occasionKey}", it.id in occasion!!.prayerIds) }
        }
        assertEquals(listOf("health", "dead", "family", "forgiveness", "difficult"), AccompanimentNeed.entries.map { it.occasionKey })
    }

    @Test fun labelsAndGuidanceAreTrilingualAndTheTableIsCovered() {
        AccompanimentNeed.entries.forEach { need ->
            listOfNotNull(need.title, need.subtitle, need.guidance).forEach { text ->
                assertTrue("${need.tag} labelled in es/en/pt", text.es.isNotBlank() && text.en.isNotBlank() && text.pt.isNotBlank())
            }
            assertTrue("${need.tag}: a main step and a different alternative", need.main != need.alternative)
        }
        // The sick: when to call a priest, citing the canons the plan names. The dead never lead to the prayer for the sick.
        val sick = AccompanimentNeed.SICK.guidance!!
        listOf("998–1007", "921–922").forEach { assertTrue(sick.es.contains(it) && sick.en.contains(it) && sick.pt.contains(it)) }
        assertTrue(AccompanimentNeed.DEAD.prayerIds.none { it in AccompanimentNeed.SICK.prayerIds })
        assertTrue("Family prays with the existing night ritual if it wishes", AccompanimentNeed.FAMILY.offersNightRitual)
        assertEquals(NeedStep.Confession, AccompanimentNeed.RETURNING.main)
        assertEquals(NeedStep.TemptationGuides, AccompanimentNeed.RETURNING.alternative)
    }

    @Test fun noNeedDuplicatesTheFourExistingEntries() {
        val existing = setOf("our_father", "magnificat", "eternal_rest")
        assertFalse("«Estoy de duelo» opens the dead, without a second row", AccompanimentNeed.DEAD.listed)
        AccompanimentNeed.entries.filter { it.listed }.forEach { need ->
            assertTrue("${need.tag} does not repeat an entry", need.prayerIds.none { it in existing })
        }
    }

    private val key = MassSelectionKey(CalendarDate(2026, 12, 20), CalendarRules(), AppLanguage.ES, null, MassReadingPreference.VATICAN)

    @Test fun aGospelConfirmedByASourceIsTheDaysForThatKeyOnly() {
        val store = MassGospelStore()
        store.publish(ResolvedGospel(key, "Mt 1,18-24", "Texto", "Santo Evangelio", MassReadingOrigin.VATICAN))
        assertEquals("Mt 1,18-24", confirmedDayGospel(store, key)?.citation)
        assertNull("another language", confirmedDayGospel(store, key.copy(language = AppLanguage.EN)))
        assertNull("another date", confirmedDayGospel(store, key.copy(date = CalendarDate(2026, 12, 21))))
        assertNull("another preference", confirmedDayGospel(store, key.copy(preference = MassReadingPreference.API)))
        store.publish(ResolvedGospel(key, "Mt 1,18-24", "Texto", "Santo Evangelio", MassReadingOrigin.API))
        assertNotNull("the API is a source too", confirmedDayGospel(store, key))
        store.publish(ResolvedGospel(key, "Mt 1,18-24", "", "Santo Evangelio", MassReadingOrigin.API))
        assertNull("no text, no passage", confirmedDayGospel(store, key))
    }

    /** V01 lote 4: while the sources load, and when they fail, the bundled Gospel is published as confirmed. */
    @Test fun theBundledGospelOfANetworkFailureIsNeverTheDaysGospel() {
        assertNotNull("the bundled table has this Sunday", key.entry)
        val included = listOf(
            MassSection("Primera lectura", "Is 7,10-14", "Primera"),
            MassSection("Salmo responsorial", "Sal 23", "Salmo"),
            MassSection("Segunda lectura", "Rom 1,1-7", "Segunda"),
            MassSection("Santo Evangelio", "Mt 1,18-24", "Evangelio incluido")
        )
        val offline = resolveMass(key, vatican = null, api = null, included = included, calendarMatches = true)
        val store = MassGospelStore().apply { publish(offline.gospel) }
        assertEquals(MassReadingOrigin.INCLUDED, store.read(key)?.origin)
        assertNull(confirmedDayGospel(store, key))
        assertNull("an empty store, as on most weekdays", confirmedDayGospel(MassGospelStore(), key))
    }
}
