package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import org.junit.Assert.*
import org.junit.Test

class NovenaPhase3Lot23Test {
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }

    @Test fun leoRetainsHistoricalPaschalTextAndCorrectedVerbForms() {
        val n = catalog.preload("novena-a-san-leon-magno")
        val restored = listOf("Thou chargedst Peter", "thou conferredst on", "thou badest Peter feed",
            "thou worthily representedst Peter", "thou reignest,", "thou wast called",
            "Thou triumphedst over", "thou gavest them")
        for (d in n.days) {
            restored.forEach { assertEquals(it, 1, Regex(Regex.escape(it)).findAll(d.prayer.en).count()) }
            assertTrue(d.prayer.en.contains("These days of Paschal Time"))
            assertTrue(d.prayer.en.contains("who have this Easter"))
            assertEquals(2, Regex("mention request here").findAll(d.prayer.en).count())
            assertEquals(d.prayer, d.meditation)
            assertTrue(d.requiresEditorialContext(AppLanguage.EN))
        }
    }

    @Test fun epiphanyCorrectsSunWithoutReplacingCompilation() {
        val n = catalog.preload("novena-de-los-santos-reyes-magos")
        for (d in n.days) {
            assertEquals(1, Regex("true Sun of justice").findAll(d.prayer.en).count())
            assertFalse(d.prayer.en.contains("true Son of justice"))
            assertEquals(d.prayer, d.meditation)
            assertEquals(2, Regex("mention request here").findAll(d.prayer.en).count())
        }
        assertTrue(n.days.first().editorialSourceFor(AppLanguage.EN)!!.endsWith("n1014.jpg"))
        assertNull(n.days.first().editorialSourceFor(AppLanguage.ES))
    }

    @Test fun documentedVariantsRetainTheirDurationsAndProperPrayers() {
        val knots = catalog.preload("novena-a-maria-desatanudos")
        assertEquals((1..9).toList(), knots.days.map { it.dayNumber })
        AppLanguage.entries.forEach { lang ->
            assertEquals(9, knots.days.map { it.prayer.get(lang) }.distinct().size)
            assertTrue(knots.days.all { it.requiresEditorialContext(lang) })
        }
        val christmas = catalog.preload("novena-de-navidad-de-san-andres")
        assertEquals((1..26).toList(), christmas.days.map { it.dayNumber })
        assertTrue(christmas.days.all { it.meditation.pt.isBlank() })
        assertEquals((1..3).toList(), catalog.preload("triduo-a-san-expedito").days.map { it.dayNumber })
        assertEquals((1..9).toList(), catalog.preload("novena-a-san-expedito-letanias").days.map { it.dayNumber })
    }
}
