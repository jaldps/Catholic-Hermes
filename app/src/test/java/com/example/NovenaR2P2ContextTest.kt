package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.novenaSharedPrayerText
import org.junit.Assert.*
import org.junit.Test

class NovenaR2P2ContextTest {
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }

    @Test fun protectionPrecedesEveryAffectedDayAndKeepsPrayerSeparate() {
        val cases = mapOf(
            "novena-a-san-cayetano" to setOf(5,7),
            "novena-a-san-juan-de-dios" to (1..9).toSet(),
            "novena-a-santa-germana-cousin" to (1..9).toSet(),
            "novena-a-santa-brigida-de-suecia" to (1..9).toSet()
        )
        var checked = 0
        for ((id,days) in cases) {
            val n = catalog.preload(id)
            assertEquals((1..9).toList(), n.days.map { it.dayNumber })
            for (lang in AppLanguage.entries) {
                for (d in n.days) {
                    val key = "$id ${lang.code} D${d.dayNumber}"
                    assertEquals(key, d.dayNumber in days, d.requiresEditorialContext(lang))
                    if (d.dayNumber !in days) continue
                    val raw = d.prayer.get(lang)
                    val note = d.editorialNote.get(lang)
                    val source = d.editorialSourceFor(lang)
                    if (id == "novena-a-santa-brigida-de-suecia" && d.dayNumber > 1) {
                        assertNull(key, source) // the historical witness remains linked on D1
                    } else {
                        assertNotNull(key, source)
                    }
                    assertFalse(key, note.isBlank())
                    assertFalse(key, raw.contains(note))
                    val ref = when (id) {
                        "novena-a-santa-germana-cousin" -> "Amoris laetitia 45, 197, 241"
                        "novena-a-santa-brigida-de-suecia" -> "1037"
                        else -> "2288"
                    }
                    assertTrue(key, note.contains(ref))
                    if (id == "novena-a-santa-brigida-de-suecia") assertTrue(key, note.contains("Nostra aetate 4"))
                    assertEquals(key, listOfNotNull("Context\n\n"+note,source,raw).joinToString("\n\n"),
                        novenaSharedPrayerText(raw,"Context",note,source,true))
                    checked++
                }
                println("R2_P2_CONTEXT,$id,${lang.code},${days.size},prior_protection")
            }
        }
        assertEquals(87, checked)
    }

    @Test fun frassatiKeepsDifficultReadingButDisclosesSourceLimits() {
        val n = catalog.preload("novena-a-san-pier-giorgio-frassati")
        for (lang in AppLanguage.entries) {
            val d1 = n.days[0].editorialNote.get(lang)
            val d2 = n.days[1].editorialNote.get(lang)
            val d9 = n.days[8].editorialNote.get(lang)
            assertTrue(d1.contains("Timothy Deeter"))
            assertTrue(d2.contains("emergir na dor presente"))
            assertTrue(d2.contains("imergir"))
            assertTrue(d9.contains("2026"))
            assertFalse(n.days[1].requiresEditorialContext(lang))
            println("R2_P2_CONTEXT,novena-a-san-pier-giorgio-frassati,${lang.code},3,documentary")
        }
    }
}
