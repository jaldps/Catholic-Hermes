package com.example

import com.example.data.repository.NovenaCatalog
import com.example.data.models.AppLanguage
import org.junit.Assert.*
import org.junit.Test

class NovenaSourceClarificationsTest {
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
    private val langs = listOf(AppLanguage.ES, AppLanguage.EN, AppLanguage.PT)

    @Test fun authorshipAndAdaptationRemainDistinct() {
        val work = catalog.preload("novena-a-san-josemaria-escriva")
        val p = work.provenance!!
        assertTrue(p.sources.any { it.contains("escriva.org/es/forja/749") })
        assertTrue(p.sources.any { it.contains("four-novenas-to-st-josemaria") })
        for (lang in langs) {
            assertTrue(p.origin.get(lang).contains("Francisco Faus"))
            assertTrue(p.pastoralNote.get(lang).contains("D6"))
            assertTrue(work.days.all { !it.prayer.get(lang).contains(p.pastoralNote.get(lang)) })
        }
        val c = catalog.preload("novena-a-nuestra-senora-de-chiquinquira").provenance!!
        assertTrue(c.sources.any { it.contains("19790125_prayer-guadalupe.html") })
        for (lang in langs) assertTrue(c.origin.get(lang).contains("Guadalupe"))
    }

    @Test fun calungsodVariantsAreEditorialNotRestoredPrayer() {
        val days = catalog.preload("novena-a-san-pedro-calungsod").days
        assertEquals(9, days.size)
        for (lang in langs) {
            for (day in listOf(days[4], days[7])) {
                val note = day.editorialNote.get(lang)
                assertTrue(note.contains("2012"))
                assertFalse(day.prayer.get(lang).contains(note))
                assertTrue(day.editorialSourceFor(lang)!!.contains("santoninodecebubasilica.org"))
            }
        }
        assertTrue(days[7].editorialNote.es.contains("Se conserva el pronombre"))
        assertTrue(days[7].editorialNote.en.contains("The supplied pronoun is retained"))
        assertTrue(days[7].editorialNote.pt.contains("Conserva-se o pronome"))
        assertTrue(days[7].prayer.en.contains("our joy"))
        assertFalse(days[7].prayer.en.contains("your joy"))
    }
}
