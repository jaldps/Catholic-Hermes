package com.example

import com.example.data.models.AppLanguage
import com.example.data.news.MassReadingOrigin
import com.example.data.news.MassReadingPreference
import com.example.data.news.MassSection
import com.example.data.news.differentMassGospels
import com.example.data.news.SourcedMassSection
import com.example.data.news.massBibleLocation
import com.example.data.news.hasCoreMassReadings
import com.example.data.news.massCitationReference
import com.example.data.news.otherFirstReading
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

    @Test fun mixedKeepsVaticanReadingsAndTakesOnlyThePsalmOfTheSameMass() {
        fun mixed(v: List<MassSection>, other: List<MassSection>, vaticanCached: Boolean = false) = selectMassReadings(
            MassReadingPreference.MIXED, v, other, emptyList(), AppLanguage.ES, false, false, vaticanCached)
        fun texts(rows: List<SourcedMassSection>) = rows.map { it.section.text }
        val apiTexts = listOf(first.copy(text = "API 1"), psalm, gospel.copy(citation = "Lc 10,21-24", text = "API 3"))
        val rows = mixed(vatican, apiTexts)
        assertEquals(listOf("A", "B", "C"), texts(rows))
        assertEquals(listOf(MassReadingOrigin.VATICAN, MassReadingOrigin.API, MassReadingOrigin.VATICAN), rows.map { it.origin })
        // A Sunday's second reading stays after the psalm; a cached Vatican edition is still the chosen one.
        assertEquals(listOf("A", "B", "D", "C"), texts(mixed(listOf(first, sundaySecond, gospel), apiTexts, vaticanCached = true)))
        assertEquals(listOf("A", "B", "C"), texts(mixed(listOf(first, psalm.copy(text = "V"), gospel), apiTexts)))
        // December 21: each source offers another first reading of the same Mass.
        val zephaniah = listOf(first.copy(citation = "Sof 3, 14-18a")) + apiTexts.drop(1)
        assertEquals(listOf("A", "B", "C"), texts(mixed(vatican, zephaniah)))
        assertEquals("Sof 3, 14-18a", otherFirstReading(vatican, zephaniah, AppLanguage.ES))
        assertNull(otherFirstReading(vatican, apiTexts, AppLanguage.ES))
        // Another Gospel, no psalm, or several psalms: nothing is joined.
        for (other in listOf(listOf(first, psalm, gospel.copy(citation = "Jn 17, 1-11")), listOf(first, gospel), apiTexts + psalm, emptyList())) {
            assertEquals(listOf("A", "C"), texts(mixed(vatican, other)))
        }
        assertTrue(mixed(emptyList(), apiTexts).all { it.origin == MassReadingOrigin.API })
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

    @Test fun bibleLinksOpenTheFirstCitedVerseEvenWhenTheMassTextIsMissing() {
        fun link(citation: String, language: AppLanguage) =
            massBibleLocation(SourcedMassSection(MassSection("Reading", citation, ""), MassReadingOrigin.API),
                language, "bundled-${language.code}")
        assertEquals(13, link("Is 52, 13 — 53, 12", AppLanguage.ES)?.verseStart)
        assertEquals("1co", link("1 Corinthians 13:1–13", AppLanguage.EN)?.bookId)
        assertEquals("joh", link("Jo 15,9-17", AppLanguage.PT)?.bookId)
        assertEquals("job", link("Jó 38,1.12-21", AppLanguage.PT)?.bookId)
        assertEquals("jos", link("Jos 5,9a.10-12", AppLanguage.PT)?.bookId)
        assertNull(link("Sequência de Pentecostes", AppLanguage.PT))
    }

    @Test fun bibleLinksRespectTheSourceAndEditionPsalmNumbering() {
        fun link(citation: String, language: AppLanguage, edition: String, origin: MassReadingOrigin = MassReadingOrigin.API) =
            massBibleLocation(SourcedMassSection(MassSection("Salmo", citation, ""), origin), language, edition)
        assertEquals(84, link("Psalm 85:9–10,11", AppLanguage.EN, "bundled-en")?.chapter)
        assertNull(link("Psalm 85:9–10,11", AppLanguage.EN, "bundled-en")?.verseStart)
        assertEquals(9, link("Sal 84, 9abc y 10 (R.: 8)", AppLanguage.ES, "bundled-es")?.verseStart)
        assertEquals(25, link("Sl 24(25),4bc-5ab.8-9", AppLanguage.PT, "hebrew-edition")?.chapter)
        assertEquals(21, link("Sl 21", AppLanguage.PT, "bundled-pt")?.chapter)
        assertEquals(71, link("Psalm 71", AppLanguage.EN, "bundled-en", MassReadingOrigin.INCLUDED)?.chapter)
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
