package com.example

import com.example.data.liturgy.CalendarDate
import com.example.data.liturgy.CalendarRules
import com.example.data.models.AppLanguage
import com.example.data.news.*
import org.junit.Assert.*
import org.junit.Test

class MassPolicyTest {
    private val ascension = listOf(
        MassSection("Primera lectura", "Hch 1,1-11", "A"),
        MassSection("Salmo", "Sal 46,2-3", "B"),
        MassSection("Segunda lectura", "Ef 1,17-23", "C"),
        MassSection("Evangelio", "Mt 28,16-20", "D")
    )
    private val easter7 = listOf(
        MassSection("Primera lectura", "Hch 1,12-14", "E"),
        MassSection("Evangelio", "Jn 17,1-11", "F")
    )
    private val key = MassSelectionKey(CalendarDate(2026, 5, 17), CalendarRules(ascensionOnSunday = true),
        AppLanguage.ES, "bundled-es", MassReadingPreference.API)

    private fun api(sections: List<MassSection>) = ApiMassReadings(
        MassReadingsProvider.LECTURAS_DEL_DIA, "Test", "", sections, isoDate = key.isoDate)
    private fun feed(sections: List<MassSection>) = VaticanDailyReadings(
        "", "", "", sections, isoDate = key.isoDate, language = AppLanguage.ES)

    @Test fun directApiAndVaticanCannotOverrideATransferEvenFromCache() {
        for (pref in MassReadingPreference.entries) for (cached in listOf(true, false)) {
            val remote = api(easter7).copy(fromCache = cached)
            for (v in listOf(null, feed(easter7).copy(fromCache = cached))) {
                val result = resolveMass(key.copy(preference = pref), v, remote, ascension, false)
                assertTrue(result.rejectedSource)
                assertTrue(result.sections.all { it.origin == MassReadingOrigin.INCLUDED })
                assertEquals("Mt 28,16-20", result.gospel?.citation)
            }
        }
    }

    @Test fun dateAndProviderLanguageApplyEvenWithMatchingPassages() {
        val wrongDay = api(ascension).copy(isoDate = "2026-05-14")
        val wrongLanguage = feed(ascension).copy(language = AppLanguage.PT)
        val selection = resolveMass(key, wrongLanguage, wrongDay, ascension, false)
        assertTrue(selection.rejectedSource)
        assertEquals(MassReadingOrigin.INCLUDED, selection.gospel?.origin)
        assertTrue(resolveMass(key, null, api(ascension).copy(provider = MassReadingsProvider.AVE),
            emptyList(), false).sections.isEmpty())
    }

    @Test fun correctlyTransferredSourceWinsAndVariantsAreKeptTogether() {
        val selected = resolveMass(key, feed(easter7), api(ascension), ascension, false)
        assertEquals(MassReadingOrigin.API, selected.gospel?.origin)
        val variants = ascension + ascension.last().copy(heading = "Evangelio · forma breve", citation = "Mt 28,18-20")
        val result = resolveMass(key, null, api(variants), ascension, false)
        assertEquals(variants, result.sections.map { it.section })
        assertNull(result.gospel)
    }

    @Test fun incompleteSetNeedsTwoExactAgreementsAndAnOrdinaryForm() {
        val normal = key.copy(rules = CalendarRules(), preference = MassReadingPreference.VATICAN)
        val extra = MassSection("Salmo", "Sal 26,1", "B")
        val supplement = api(listOf(easter7.first(), extra, easter7.last()))
        fun choose(candidate: ApiMassReadings) = resolveMass(normal, feed(easter7), candidate, emptyList(), true)
        assertEquals(listOf(easter7.first(), extra, easter7.last()), choose(supplement).sections.map { it.section })
        val vigil = supplement.copy(title = "Vigilia")
        assertEquals(2, choose(vigil).sections.size)
        val direct = resolveMass(normal, null, vigil, emptyList(), true)
        assertEquals("Vigilia", direct.formLabel)
        assertEquals("Vigilia", direct.gospel?.variant)
        val short = supplement.copy(sections = supplement.sections.dropLast(1) + easter7.last().copy(citation = "Jn 17,1-5"))
        assertEquals(2, choose(short).sections.size)
        val fragment = supplement.sections.dropLast(1) + easter7.last().copy(citation = "Jn 17,1-11a")
        assertEquals(2, choose(supplement.copy(sections = fragment)).sections.size)
        val friday = normal.copy(date = CalendarDate(2026, 4, 3))
        val passion = listOf(MassSection("Lectura","Is 52,13-53,12","A"), MassSection("Evangelio","Jn 18,1-19,42","B"))
        val result = resolveMass(friday, feed(passion).copy(isoDate = friday.isoDate),
            api(listOf(passion.first(), extra, passion.last())).copy(isoDate = friday.isoDate), emptyList(), true)
        assertEquals(passion, result.sections.map { it.section })
    }

    @Test fun unknownDateAndPsalmNumberingCannotJustifyMixingEditions() {
        assertEquals("act", massCitationReference("At 1,1-11")?.bookId)
        val undated = resolveMass(key, null, api(ascension).copy(isoDate = null), ascension, false)
        assertEquals(MassEvidence.UNCONFIRMED, undated.evidence)
        assertNull(undated.gospel)
        val otherNumbering = ascension.toMutableList().apply { this[1] = this[1].copy(citation = "Sal 47 (46),2-3") }
        val result = resolveMass(key, null, api(otherNumbering), ascension, false)
        assertEquals(MassEvidence.ALIGNED, result.evidence)
        assertEquals(otherNumbering, result.sections.map { it.section })
    }

    @Test fun unverifiedReferenceOnlyIsAvailableButNotPromoted() {
        val feria = key.copy(date = CalendarDate(2026, 10, 12), rules = CalendarRules())
        val refs = easter7.map { it.copy(text = "") }
        val result = resolveMass(feria, null, api(refs).copy(isoDate = feria.isoDate), emptyList(), true)
        assertEquals(refs, result.sections.map { it.section })
        assertEquals(MassEvidence.UNCONFIRMED, result.evidence)
        assertNull(result.gospel)
    }

    @Test fun gospelAccessIsScopedAndRequiresNoDownload() {
        val store = MassGospelStore()
        val resolved = resolveMass(key, null, null, ascension, false)
        store.publish(resolved.gospel)
        assertEquals("D", store.read(key)?.text)
        assertNull(store.read(key.copy(rules = CalendarRules())))
        assertNull(store.read(key.copy(date = key.date.plusDays(1))))
        assertNull(store.read(key.copy(language = AppLanguage.PT)))
        assertNull(store.read(key.copy(editionId = "other")))
        assertNull(store.read(key.copy(preference = MassReadingPreference.VATICAN)))
        store.publish(null)
        assertNull(store.read(key))
    }
}
