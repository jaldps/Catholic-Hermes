package com.example

import com.example.data.repository.NovenaCatalog
import org.junit.Assert.*
import org.junit.Test

// Exact former-family expectations; current bodies are covered separately.
class NovenaPhase3Lot08Test {
    private val catalog = historicalR2Catalog(javaClass.classLoader!!)

    @Test fun fatimaPetitionReflectsTheCanonisationWithoutLosingTheLitany() {
        val n = catalog.preload("novena-a-san-francisco-y-santa-jacinta-marto")
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        for (d in n.days) {
            assertEquals(d.prayer, d.meditation)
            assertTrue(d.prayer.es.contains("que nos concedas por intercesión de san Francisco y santa Jacinta"))
            assertTrue(d.prayer.en.contains("to grant us through the intercession of Saints Francisco and Jacinta"))
            assertTrue(d.prayer.pt.contains("que nos concedais, pela intercessão de São Francisco e Santa Jacinta"))
            assertFalse(d.prayer.es.contains("glorifiques ante tu Santa Iglesia"))
            assertFalse(d.prayer.en.contains("to glorify in the sight"))
            assertFalse(d.prayer.pt.contains("glorifiqueis diante"))
            assertTrue(d.prayer.en.contains("Saint Jacinta Marto,"))
            assertTrue(d.prayer.en.contains("Saint Francisco Marto,"))
            assertTrue(d.prayer.pt.contains("sarças ardentes"))
            assertTrue(d.prayer.es.contains("Zarzas ardientes del Altísimo"))
        }
        assertTrue(n.days[0].editorialNote.en.contains("13 May 2017"))
        assertTrue(n.days[0].editorialNote.en.contains("Minimal local adaptation"))
        assertTrue(n.days[0].editorialNote.en.contains("never requires a child to harm"))
    }

    @Test fun maryHelpOfChristiansKeepsTheCommonFormAndCorrectRegister() {
        val n = catalog.preload("novena-a-maria-auxiliadora")
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        assertEquals(1, n.days.map { it.prayer.en }.distinct().size)
        for (d in n.days) {
            assertEquals(d.prayer, d.meditation)
            assertTrue(d.prayer.en.contains("how canst thou, the most loving of all mothers, forget me?"))
            assertFalse(d.prayer.en.contains("how can thou"))
            assertTrue(d.prayer.en.contains("Our Father\n\nHail Mary\n\nGlory Be"))
        }
        assertTrue(n.days.first().editorialNote.en.contains("not his authorship of the whole"))
    }

    @Test fun expeditusRetainsReadingsAndPraisesWithTransparentPastoralNotes() {
        val n = catalog.preload("novena-a-san-expedito")
        val refs = listOf("1, 9-13.17-19.20b", "2, 1-5.7", "2, 8-9.10-11",
            "2, 12-14.16-17", "2, 18-20.26-29", "3, 1-6", "3, 7-8.10-13",
            "3, 14-22", "22, 16-17.20-21")
        assertEquals(9, n.days.size)
        n.days.forEachIndexed { i, d ->
            assertEquals(i + 1, d.dayNumber)
            assertTrue(d.prayer.es.contains("Lectura bíblica · Ap " + refs[i]))
            assertEquals(6, Regex("Acudimos hacia ti").findAll(d.prayer.es).count())
            assertTrue(d.meditation.es.isEmpty())
        }
        assertTrue(n.days[4].prayer.es.contains("le daré autoridad"))
        assertTrue(n.days[2].editorialNote.es.contains("Ap 2,9b"))
        assertTrue(n.days[2].editorialNote.es.contains("ni antisemitismo"))
        assertTrue(n.days[3].editorialNote.es.contains("Ap 2,16"))
        assertTrue(n.days[0].editorialNote.es.contains("meditaciones/compromisos adaptados"))
    }

    @Test fun judeLinksFullSpanishEditionWithoutClaimingHistoricAlternativeIsSameText() {
        val n = catalog.preload("novena-a-san-judas-tadeo")
        assertEquals(9, n.days.size)
        assertEquals(1, n.days.map { it.prayer.es }.distinct().size)
        val first = n.days.first()
        assertTrue(first.editorialNote.es.contains("está abreviada"))
        assertTrue(first.editorialNote.es.contains("No se han incorporado"))
        assertTrue(first.editorialNote.es.contains("Antonio Ovando"))
        assertEquals("https://www.sanjudastadeo.org/", first.editorialSourceFor(com.example.data.models.AppLanguage.ES))
        assertEquals("https://www.sanjudastadeo.org/st-jude-novena.html", first.editorialSourceFor(com.example.data.models.AppLanguage.EN))
    }
}
