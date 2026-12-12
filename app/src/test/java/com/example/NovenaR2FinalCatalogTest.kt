package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import org.junit.Assert.*
import org.junit.Test

class NovenaR2FinalCatalogTest {
    @Test fun catalogPresentsThreeDevotionalIntentionsWithoutInventingPatronage() {
        val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
        val expected = mapOf(
            "novena-a-santa-catalina-drexel" to listOf(
                "Por la justicia y la dignidad de las personas pobres y oprimidas",
                "For justice and the dignity of the poor and oppressed",
                "Pela justiça e pela dignidade das pessoas pobres e oprimidas"
            ),
            "novena-a-santa-corona" to listOf(
                "Por los enfermos y durante epidemias y pandemias",
                "For the sick and during epidemics and pandemics",
                "Pelos doentes e durante epidemias e pandemias"
            ),
            "novena-de-los-siete-dolores-y-gozos-de-san-jose" to listOf(
                "Con san José, por la confianza en medio de la ansiedad y el temor",
                "With St. Joseph, for trust amid anxiety and fear",
                "Com São José, pela confiança em meio à ansiedade e ao medo"
            )
        )
        assertEquals(264, catalog.allNovenas.size)
        assertEquals(264, catalog.allNovenas.map { it.id }.distinct().size)
        for ((id, labels) in expected) {
            val entry = catalog.preload(id)
            assertEquals((1..9).toList(), entry.days.map { it.dayNumber })
            for (lang in AppLanguage.entries) {
                val i = listOf("es", "en", "pt").indexOf(lang.code)
                assertTrue(i >= 0)
                assertEquals(labels[i], entry.patron.get(lang))
                assertTrue(entry.days.all { it.prayer.get(lang).isNotBlank() })
            }
        }
        println("R2_RECEIPT,146-150-234,all,9,metadata_only")
    }
}
