package com.example

import com.example.data.repository.NovenaCatalog
import org.junit.Assert.*
import org.junit.Test

// Exact former-family expectations; current bodies are covered separately.
class NovenaCalungsodSourceTest {
    @Test fun completeWitnessIsLinkedOnEveryDayWithoutClaimingRestoration() {
        val catalog = historicalR2Catalog(javaClass.classLoader!!)
        val novena = catalog.preload("novena-a-san-pedro-calungsod")
        val source = "https://santoninodecebubasilica.org/pray/9-days-novena-to-st-pedro-calungsod/"
        assertEquals((1..9).toList(), novena.days.map { it.dayNumber })
        assertTrue("external_complete_edition_en" in novena.tags)
        assertTrue(novena.description.es.contains("Forma ampliada"))
        assertTrue(novena.description.en.contains("Expanded form"))
        assertTrue(novena.description.pt.contains("Forma ampliada"))
        assertEquals(9, novena.days.map { it.theme.es }.distinct().size)
        assertEquals(9, novena.days.map { it.theme.en }.distinct().size)
        assertEquals(9, novena.days.map { it.theme.pt }.distinct().size)
        assertEquals(9, novena.days.map { it.prayer.es }.distinct().size)
        assertEquals(9, novena.days.map { it.prayer.en }.distinct().size)
        assertEquals(9, novena.days.map { it.prayer.pt }.distinct().size)
        novena.days.forEach { day ->
            assertEquals(day.prayer, day.meditation)
            assertEquals(source, day.editorialSourceUrl)
            assertTrue(day.editorialNote.es.isNotBlank() && day.editorialNote.en.isNotBlank() && day.editorialNote.pt.isNotBlank())
            assertFalse(day.prayer.es.contains(source))
            assertFalse(day.prayer.en.contains(source))
            assertFalse(day.prayer.pt.contains(source))
        }
        assertEquals("La paz", novena.days[4].theme.es)
        assertTrue(novena.days[4].editorialNote.es.contains("2012"))
        assertTrue(novena.days[7].editorialNote.es.contains("coma"))
        assertTrue(novena.provenance!!.origin.es.contains("Jose"))
        assertTrue(source in novena.provenance!!.sources)
    }
}
