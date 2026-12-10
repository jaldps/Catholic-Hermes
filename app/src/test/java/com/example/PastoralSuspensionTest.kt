package com.example

import com.example.data.repository.NovenaCatalog
import com.example.data.repository.dayNumbers
import com.example.ui.screens.MyPathSummaryMath
import org.junit.Assert.*
import org.junit.Test

class PastoralSuspensionTest {
    @Test fun suspendedRecordsKeepIdentityAndDaysButNoDevotionalContent() {
        val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
        val entries = catalog.allNovenas
        val expected = mapOf("novena-a-santa-brigida-de-suecia" to 9, "novena-de-liberacion-de-maldiciones-ancestrales" to 144)
        assertEquals(expected.keys, entries.filter { "editorial_suspended" in it.tags }.map { it.id }.toSet())
        expected.forEach { (id, count) ->
            val n = catalog.preload(id)
            assertEquals((1..count).toList(), n.dayNumbers())
            assertTrue(n.days.all { d ->
                listOf(d.theme,d.prayer,d.meditation,d.intentionGuidance).all { it.es.isBlank() && it.en.isBlank() && it.pt.isBlank() } && d.scripture.isBlank()
            })
        }
        val progress = mapOf(expected.keys.first() to setOf(1,3), expected.keys.last() to setOf(1,32,144))
        assertTrue(MyPathSummaryMath.novenasInProgress(entries, progress, emptyMap()).isEmpty())
        assertEquals(264, entries.size)
        assertEquals(3224, entries.sumOf { it.dayNumbers().size })
    }
}
