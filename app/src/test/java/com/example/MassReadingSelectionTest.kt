package com.example

import com.example.data.models.AppLanguage
import com.example.data.news.MassReadingOrigin
import com.example.data.news.MassReadingPreference
import com.example.data.news.MassSection
import com.example.data.news.differentMassGospels
import com.example.data.news.hasCoreMassReadings
import com.example.data.news.massCitationReference
import com.example.data.news.selectMassReadings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MassReadingSelectionTest {
    private val first = MassSection("Lectura", "Isaías 11, 1-10", "A")
    private val psalm = MassSection("Salmo responsorial", "Sal 71, 1-2. 7-8. 12-13. 17 (R.: cf. 7)", "B")
    private val gospel = MassSection("Evangelio", "Lucas 10, 21-24", "C")
    private val sundaySecond = MassSection("Segunda lectura", "Romanos 13, 11-14", "D")
    private val vatican = listOf(first, gospel)
    private val api = listOf(first.copy(citation = "Is 11,1-10"), psalm, gospel.copy(citation = "Lc 10,21-24"))

    @Test fun compatibleProviderSuppliesOnlyMissingReading() {
        assertFalse(hasCoreMassReadings(vatican, includesSecond = false))
        val combined = selectMassReadings(MassReadingPreference.VATICAN, vatican, api, emptyList(), AppLanguage.ES,
            includesSecond = false, calendarMatches = true)
        assertEquals(listOf(first, psalm, gospel), combined.map { it.section })
        assertEquals(listOf(MassReadingOrigin.VATICAN, MassReadingOrigin.API, MassReadingOrigin.VATICAN), combined.map { it.origin })
        assertTrue(hasCoreMassReadings(combined.map { it.section }, includesSecond = false))
    }

    @Test fun knownConflictsOrUnverifiedOverlapKeepTheSelectedCelebration() {
        for ((apiReadings, calendarMatches) in listOf(
            api.dropLast(1).plus(gospel.copy(citation = "Lc 11, 1-4")) to true,
            api.dropLast(1).plus(gospel.copy(citation = "")) to true,
            api to false
        )) {
            val selected = selectMassReadings(MassReadingPreference.VATICAN, vatican, apiReadings, emptyList(),
                AppLanguage.ES, includesSecond = false, calendarMatches = calendarMatches)
            assertEquals(vatican, selected.map { it.section })
        }
    }

    @Test fun wholeApiEditionAndOfflineFallbackRetainTheirOwnOrder() {
        val apiWithShortForm = api + gospel.copy(citation = "Lc 10, 21", heading = "Evangelio · forma breve")
        val direct = selectMassReadings(MassReadingPreference.API, vatican, apiWithShortForm, emptyList(),
            AppLanguage.ES, includesSecond = false, calendarMatches = false)
        assertEquals(apiWithShortForm, direct.map { it.section })
        val fallback = selectMassReadings(MassReadingPreference.API, emptyList(), emptyList(), listOf(first),
            AppLanguage.ES, includesSecond = false, calendarMatches = false)
        assertEquals(MassReadingOrigin.INCLUDED, fallback.single().origin)
    }

    @Test fun responseFromAnotherLiveSourceComesBeforeTheChosenCache() {
        val vaticanEmpty = vatican.map { it.copy(text = "") }
        fun select(
            v: List<MassSection>, other: List<MassSection>, vaticanCached: Boolean = false, apiCached: Boolean = false,
            preference: MassReadingPreference = MassReadingPreference.VATICAN
        ) = selectMassReadings(preference, v, other, listOf(psalm), AppLanguage.ES, false, true, vaticanCached, apiCached)
        assertTrue(select(vaticanEmpty, api).all { it.origin == MassReadingOrigin.API })
        assertTrue(select(vatican, api, vaticanCached = true).all { it.origin == MassReadingOrigin.API })
        assertTrue(select(api, api, apiCached = true, preference = MassReadingPreference.API).all { it.origin == MassReadingOrigin.VATICAN })
        assertTrue(select(vatican, emptyList(), vaticanCached = true).all { it.fromCache })
        assertEquals(MassReadingOrigin.INCLUDED, select(vaticanEmpty, emptyList()).single().origin)
    }

    @Test fun differentCelebrationsAndShortFormsAreDistinguishedByGospel() {
        val shortForm = listOf(gospel.copy(citation = "Lc 10, 21-22"))
        val otherBook = listOf(gospel.copy(citation = "Jn 17, 1-11"))
        val otherVerses = listOf(gospel.copy(citation = "Lc 10, 1-9"))
        assertFalse(differentMassGospels(vatican, shortForm, AppLanguage.ES))
        assertTrue(differentMassGospels(vatican, otherBook, AppLanguage.ES))
        assertTrue(differentMassGospels(vatican, otherVerses, AppLanguage.ES))
        assertFalse(differentMassGospels(vatican, emptyList(), AppLanguage.ES))
    }

    @Test fun sundayRequiresSecondReadingAndCitationsDoNotInventVerseParts() {
        assertFalse(hasCoreMassReadings(api, includesSecond = true))
        assertTrue(hasCoreMassReadings(api.take(2) + sundaySecond + api.last(), includesSecond = true))
        val reference = requireNotNull(massCitationReference(psalm.citation))
        assertEquals("psa", reference.bookId)
        assertEquals(listOf(1, 7, 12, 17), reference.ranges.map { it.verseStart })
        assertNotNull(massCitationReference("1 Cor 1, 3-9"))
        assertNull(massCitationReference("Sl 71(72)"))
        assertNull(massCitationReference("Mt 3,2b-4a"))
        assertEquals(listOf(9, 11), massCitationReference("Psalm 85:9–10,11")?.ranges?.map { it.verseStart })
        assertEquals(19, massCitationReference("Jn 18, 1 — 19, 42", wholeVerses = true)?.endChapter)
    }
}
