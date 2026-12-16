package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import org.junit.Assert.*
import org.junit.Test

class NovenaPhase3Lot25Test {
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }

    @Test fun helpersRetainLocalPetitionAndRestoreAttestedCommonClause() {
        val n = catalog.preload("novena-a-los-catorce-santos-auxiliadores")
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        for (day in n.days) {
            assertTrue(day.prayer.en.contains("Remember the dangers that surround us in this vale of tears, and intercede for us in all our needs and adversities."))
            assertTrue(day.prayer.es.contains("Recordad los peligros que nos rodean"))
            assertTrue(day.prayer.pt.contains("Lembrai-vos dos perigos que nos cercam"))
            assertEquals(day.prayer, day.meditation)
            assertTrue(AppLanguage.entries.all(day::requiresEditorialContext))
        }
    }

    @Test fun collectAndHistoricalNumberAreRestoredWithoutChangingDuration() {
        val name = catalog.preload("novena-al-santo-nombre-de-jesus")
        for (day in name.days) {
            assertEquals(1, Regex("Señor Jesucristo, que dijiste: pedid y recibiréis").findAll(day.prayer.es).count())
            assertEquals(1, Regex("Senhor Jesus Cristo, que dissestes: pedi e recebereis").findAll(day.prayer.pt).count())
            assertEquals(day.prayer, day.meditation)
        }
        val teresa = catalog.preload("novena-a-santa-teresa-de-calcuta")
        val sixth = teresa.days.single { it.dayNumber == 6 }
        assertTrue(sixth.prayer.es.contains("37 niños"))
        assertTrue(sixth.prayer.en.contains("37 disabled children"))
        assertTrue(sixth.prayer.pt.contains("37 crianças"))
        assertEquals(sixth.prayer, sixth.meditation)
        assertEquals((1..30).toList(), catalog.preload("novena-del-santo-manto-de-san-jose").days.map { it.dayNumber })
    }
}
