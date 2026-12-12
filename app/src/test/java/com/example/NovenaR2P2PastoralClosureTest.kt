package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.novenaSharedPrayerText
import org.junit.Assert.*
import org.junit.Test

class NovenaR2P2PastoralClosureTest {
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }

    @Test fun affectedDaysRequireContextWithoutReplacingPrayer() {
        val cases = mapOf(
            "novena-a-san-peregrino" to setOf(1,7,8),
            "novena-a-santa-agueda" to (1..9).toSet(),
            "novena-a-santa-bernardita" to (1..9).toSet(),
            "novena-a-santa-gema-galgani" to setOf(3,7),
            "novena-a-santa-rosa-de-lima" to (1..9).toSet(),
            "novena-de-abandono" to (1..9).toSet(),
            "novena-a-sao-benedito" to setOf(1,3,9)
        )
        var checked = 0
        for ((id, days) in cases) {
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
                    assertFalse(key, note.isBlank())
                    assertFalse(key, raw.contains(note))
                    val gate = id == "novena-a-san-peregrino" || (id == "novena-a-sao-benedito" && d.dayNumber == 1)
                    if (!gate) {
                        assertNotNull(key, source)
                        val refs = when (id) {
                            "novena-a-santa-agueda" -> listOf("2356", "2288")
                            "novena-a-santa-bernardita" -> listOf("1508", "1509", "2288")
                            "novena-a-santa-gema-galgani" -> listOf("618", "2288")
                            "novena-a-santa-rosa-de-lima" -> listOf("1434", "2288")
                            "novena-de-abandono" -> listOf("67", "305–307", "1508", "2111", "2288")
                            else -> if (d.dayNumber == 3) listOf("1934–1935") else listOf("1674", "2111", "2288")
                        }
                        refs.forEach { assertTrue("$key reference $it", note.contains(it)) }
                    }
                    assertEquals(key, listOfNotNull("Context\n\n"+note,source,raw).joinToString("\n\n"),
                        novenaSharedPrayerText(raw,"Context",note,source,true))
                    checked++
                }
                println("R2_P2_CLOSURE,$id,${lang.code},${days.size},prior_protection")
            }
        }
        assertEquals(132, checked)
    }
}
