package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.novenaSharedPrayerText
import org.junit.Assert.*
import org.junit.Test

class NovenaR2CitationClarityTest {
    @Test fun suyapaIdentifiesTheOmittedContextBeforeReadingOrSharing() {
        val n = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
            .preload("novena-a-nuestra-senora-de-suyapa")
        val refs = mapOf(4 to "22", 5 to "28", 7 to "38")
        var checked = 0
        for (lang in AppLanguage.entries) {
            val suffix = when (lang.code) {
                "es" -> "_sp.html"
                "en" -> "_en.html"
                "pt" -> "_po.html"
                else -> error("Unexpected language")
            }
            for (d in n.days) {
                val key = "${lang.code} D${d.dayNumber}"
                assertTrue(key, d.requiresEditorialContext(lang))
                if (d.dayNumber !in refs) continue
                val raw = d.prayer.get(lang)
                val note = d.editorialNote.get(lang)
                val source = d.editorialSourceFor(lang)
                assertNotNull(key, source)
                assertTrue(key, source!!.endsWith("rc_ddf_doc_20251104_mater-populi-fidelis" + suffix))
                assertTrue(key, note.contains("Mater Populi fidelis"))
                assertTrue(key, note.contains(refs.getValue(d.dayNumber)))
                assertFalse(key, raw.contains(note))
                if (d.dayNumber == 4) {
                    val title = if (lang.code == "en") "Co-redemptrix" else "Corredentora"
                    assertTrue(key, note.contains(title))
                    assertFalse(key, raw.split("\n\n")[16].contains(title))
                }
                assertEquals(key, listOf("Context\n\n" + note, source, raw).joinToString("\n\n"),
                    novenaSharedPrayerText(raw, "Context", note, source, true))
                checked++
            }
            println("R2_CITATION,270,${lang.code},3,prior_context")
        }
        assertEquals(9, checked)
    }
}
