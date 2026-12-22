package com.example

import com.example.data.liturgy.CalendarDate
import com.example.data.liturgy.CalendarRules
import com.example.data.models.AppLanguage
import com.example.data.news.*
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test

class WeekdayGospelTest {
    private val key = MassSelectionKey(CalendarDate(2026, 10, 12), CalendarRules(), AppLanguage.ES, "test", MassReadingPreference.VATICAN)
    private val readings = listOf(MassSection("Primera lectura", "Hch 1,1-11", "A"), MassSection("Evangelio", "Mc 1,1-8", "B"))
    private val v = VaticanDailyReadings("", "", "", readings, isoDate = key.isoDate, language = key.language)
    private val a = ApiMassReadings(MassReadingsProvider.LECTURAS_DEL_DIA, "", "", readings, isoDate = key.isoDate)

    @Test fun agreementIsNotAUniversalCalendarMatchAndNeverSplicesSources() {
        assertTrue(key.compareWeekday)
        for (pref in MassReadingPreference.entries) {
            val other = a.copy(sections = listOf(readings.first(), MassSection("Salmo", "Sal 1,1", "S"),
                readings.last().copy(citation = "Mc 1:1–8", text = "C")))
            val result = resolveMass(key.copy(preference = pref), v, other, emptyList(), true)
            assertEquals(MassEvidence.CORROBORATED, result.evidence)
            assertTrue(result.gospel!!.corroborated)
            assertEquals(if (pref == MassReadingPreference.API) "C" else "B", result.gospel.text)
            // Only the explicit mixed choice joins the sources, and only for the psalm.
            assertEquals(if (pref == MassReadingPreference.MIXED) listOf("A", "S", "B") else if (pref == MassReadingPreference.API) listOf("A", "S", "C")
                else listOf("A", "B"), result.sections.map { it.section.text })
        }
    }

    @Test fun exactPairsAcrossLanguages() {
        for ((lang, refs) in mapOf(AppLanguage.EN to ("Acts 1:1-11" to "John 1:1-8"),
            AppLanguage.PT to ("At 1,1-11" to "Jo 1,1-8"), AppLanguage.ES to ("Hch 1,1-11" to "Jn 1,1-8"))) {
            val rows = listOf(MassSection("Reading", refs.first, "A"), MassSection("Gospel", refs.second, "B"))
            val r = resolveMass(key.copy(language = lang), v.copy(language = lang, sections = rows),
                a.copy(provider = MassReadingsProvider.forLanguage(lang), sections = rows), emptyList(), true)
            assertEquals(lang.name, MassEvidence.CORROBORATED, r.evidence)
        }
    }

    @Test fun ambiguousReadingsMissingMetadataAndTransfersStayUnconfirmed() {
        val cases = listOf(a.copy(isoDate = null), a.copy(isoDate = "2026-10-11"), a.copy(title = "Vigilia"),
            a.copy(provider = MassReadingsProvider.AVE), a.copy(sections = readings.takeLast(1)),
            a.copy(sections = readings + readings.last()), a.copy(sections = listOf(readings.first().copy(citation = "Hch 1,1-9"), readings.last())),
            *listOf("Mc 1,1-8a", "Mc 1,1-7", "Mc 1,1-8 (forma breve)", "Lc 1,1-8", "").map {
                a.copy(sections = listOf(readings.first(), readings.last().copy(citation = it)))
            }.toTypedArray())
        for (candidate in cases) assertNull(resolveMass(key, v, candidate, emptyList(), true).gospel)
        assertNull(resolveMass(key, v, a, emptyList(), false).gospel)
        assertNull(resolveMass(key, v.copy(language = null), a, emptyList(), true).gospel)
        assertNull(resolveMass(key, null, a, emptyList(), true).gospel)
        assertFalse(key.copy(date = CalendarDate(2026, 4, 3)).compareWeekday)
        assertFalse(key.copy(date = CalendarDate(2026, 10, 11)).compareWeekday)
    }

    @Test fun concurrentRequestsShareSuccessButNotErrorsStaleKeysOrRetries() = runBlocking {
        var now = 0L
        val feed = RecentMassFeed<Int> { now }
        var calls = 0
        suspend fun load(k: MassSelectionKey = key, retry: Boolean = false, ok: Boolean = true) =
            feed.load(k, retry, { ok }) { yield(); ++calls }
        assertEquals(listOf(1, 1), listOf(async { load() }, async { load() }).awaitAll())
        assertEquals(2, load(retry = true))
        now += 121_000_000_000L
        assertEquals(3, load())
        assertEquals(4, load(key.copy(editionId = "other")))
        assertEquals(5, load(ok = false))
        assertEquals(6, load())
    }
}
