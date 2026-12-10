package com.example

import com.example.data.repository.NovenaCatalog
import com.example.data.repository.dayNumbers
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class NovenaCatalogLoadingTest {
    @Test fun indexAndProgressChecksDoNotLoadAnyPrayerBody() {
        val opened=mutableListOf<String>()
        val catalog=NovenaCatalog { name -> opened += name
            NovenaCatalogLoadingTest::class.java.classLoader!!.getResourceAsStream(name)!! }
        val entries=catalog.allNovenas
        assertEquals(264,entries.size)
        assertEquals(3224,entries.sumOf {it.dayNumbers().size})
        assertTrue(entries.all {it.days.size == it.dayNumbers().size})
        assertEquals(listOf("index.json"),opened.filterNot { it.startsWith("provenance/") })
        val selected=catalog.preload(entries.first().id)
        assertEquals(2,opened.filterNot { it.startsWith("provenance/") }.size)
        assertTrue(selected.days.first().prayer.es.isNotBlank())
        assertEquals(1,catalog.cachedBodyCount())
        // The reader owns its snapshot even if the catalog later evicts its body.
        val prayer=selected.days.first().prayer
        catalog.preload(entries.last().id)
        assertEquals(prayer,selected.days.first().prayer)
    }

    /** Every bundled novena body must parse with the app's model (270 and 272 once shipped `scripture` as an object). */
    @Test fun everyNovenaBodyOpens() {
        val catalog=NovenaCatalog { name -> NovenaCatalogLoadingTest::class.java.classLoader!!.getResourceAsStream(name)!! }
        val failures=catalog.allNovenas.mapNotNull { n ->
            runCatching { catalog.preload(n.id).days.also { d -> assertTrue(n.id, d.isNotEmpty() && d.all { if ("editorial_suspended" in n.tags) it.prayer.es.isBlank() && it.prayer.en.isBlank() && it.prayer.pt.isBlank() else it.prayer.es.isNotBlank() }) } }
                .exceptionOrNull()?.let { "${n.id}: ${it::class.simpleName}" }
        }
        assertEquals(emptyList<String>(),failures)
    }
}
