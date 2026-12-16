package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.novenaNarrationText
import org.junit.Assert.*
import org.junit.Test

// Exact former-family expectations; current bodies are covered separately.
class NovenaLot48EditorialTest {
    private val catalog = historicalR2Catalog(javaClass.classLoader!!)

    @Test fun guadalupeHasLocalizedContextBeforeEveryPrayerAndOutsideAudio() {
        val n = catalog.preload("novena-a-la-virgen-de-guadalupe")
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        for (lang in AppLanguage.entries) for (d in n.days) {
            val note = d.editorialNote.get(lang)
            assertTrue(d.requiresEditorialContext(lang))
            assertTrue(note.contains("970, 2288, 2735–2741"))
            assertEquals(note, n.provenance!!.pastoralNote.get(lang))
            assertTrue(d.editorialSourceFor(lang)!!.startsWith("https://www.vatican.va/"))
            assertFalse(novenaNarrationText(n.id, lang, d.prayer.get(lang)).contains(note))
        }
    }

    @Test fun thereseInstitutionalWitnessDocumentsOmissionWithoutRestoringIt() {
        val n = catalog.preload("novena-a-santa-teresita-del-nino-jesus")
        val url = "https://carmelitestudies.catholic.edu/uncategorized/feast-day-novena-prayer/"
        assertEquals(9, n.days.size)
        for (d in n.days) {
            assertTrue(d.editorialNote.en.contains("first two lines of the second prayer"))
            assertFalse(novenaNarrationText(n.id, AppLanguage.EN, d.prayer.en).contains(d.editorialNote.en))
        }
        val note = n.days.first().editorialNote.en
        assertTrue(note.contains("silent intention"))
        assertTrue(note.contains("reserves rights"))
        assertTrue(note.contains(url))
    }

    @Test fun frassatiIndependentAdaptationDoesNotClaimModernLicense() {
        val n = catalog.preload("novena-a-san-pier-giorgio-frassati")
        val origin = n.provenance!!.origin
        assertTrue(origin.es.contains("1839"))
        assertTrue(origin.en.contains("does not reproduce the modern text"))
        assertTrue(origin.pt.contains("Não é uma novena histórica"))
        assertEquals(9, n.days.size)
    }
}
