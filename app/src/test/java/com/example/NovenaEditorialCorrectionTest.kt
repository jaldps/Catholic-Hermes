package com.example

import com.example.data.repository.NovenaCatalog
import org.junit.Assert.*
import org.junit.Test

// Exact former-family expectations; current bodies are covered separately.
class NovenaEditorialCorrectionTest {
    private val catalog = historicalR2Catalog(javaClass.classLoader!!)

    @Test fun historicalRafaelHasNineDistinctSpanishDays() {
        val n = catalog.preload("novena-a-san-rafael-arcangel")
        assertEquals(9, n.days.size)
        assertEquals(9, n.days.map { it.prayer.es }.distinct().size)
        assertTrue(n.title.es.contains("1882"))
        assertTrue(n.days.all { it.prayer.es.contains("ACTO DE CONTRICIÓN") })
    }

    @Test fun repeatedTraditionalPrayersAreWrittenOut() {
        val cases = mapOf("novena-a-santa-rita" to 4, "novena-de-la-anunciacion" to 3,
            "novena-de-la-milicia-angelica" to 15, "novena-de-los-siete-dolores-y-gozos-de-san-jose" to 7)
        cases.forEach { (id, count) ->
            catalog.preload(id).days.forEach { d ->
                assertEquals(id, count, Regex("Dios te salve, María, llena eres de gracia", RegexOption.IGNORE_CASE).findAll(d.prayer.es).count())
            }
        }
    }

    @Test fun rosaryRetainsFiftyFourDaysAndSixForms() {
        val n = catalog.preload("novena-del-rosario-de-54-dias")
        assertEquals(54, n.days.size)
        assertEquals(6, n.days.map { it.prayer.es }.distinct().size)
        assertEquals(6, n.days.map { it.prayer.en }.distinct().size)
        assertEquals(6, n.days.map { it.prayer.pt }.distinct().size)
    }

    @Test fun combinedReaderDoesNotRepeatChiquinquiraSections() {
        val n = catalog.preload("novena-a-nuestra-senora-de-chiquinquira")
        n.days.forEach { d ->
            assertTrue(d.prayer.es.isNotBlank())
            assertTrue(listOf(d.meditation,d.intentionGuidance).all { it.es.isBlank() && it.en.isBlank() && it.pt.isBlank() })
        }
    }
}
