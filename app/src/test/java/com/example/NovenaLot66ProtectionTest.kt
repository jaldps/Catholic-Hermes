package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.*
import org.junit.Assert.*
import org.junit.Test

class NovenaLot66ProtectionTest {
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }

    @Test fun allDailyContextsAreSeparateAndPreservePrayerAndNarration() {
        val cases = listOf(
            "182.json" to "novena-a-santa-maria-goretti",
            "198.json" to "novena-a-santo-domingo-savio"
        )
        val gorettiRefs = listOf("2263–2265", "2217", "1996", "2269", "1931", "2473", "2288", "2356", "2280–2283")
        for ((file,id) in cases) {
            val n = catalog.preload(id)
            assertEquals((1..9).toList(), n.days.map { it.dayNumber })
            for (lang in AppLanguage.entries) {
                val notes = mutableSetOf<String>()
                for (d in n.days) {
                    val key = "$file ${lang.code} D${d.dayNumber}"
                    val raw = d.prayer.get(lang)
                    val note = d.editorialNote.get(lang)
                    val source = d.editorialSourceFor(lang)
                    assertEquals(key, raw, d.meditation.get(lang))
                    assertTrue(key, d.requiresEditorialContext(lang))
                    assertTrue(key, source!!.startsWith("https://www.vatican.va/"))
                    assertFalse(key, raw.contains(note))
                    assertEquals(key, raw, novenaNarrationText(id,lang,raw))
                    val parts = raw.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)
                    assertTrue(key, novenaCountBlocks(id,lang,parts).isEmpty())
                    if(file == "182.json") {
                        assertTrue(key, note.contains("2356"))
                        assertTrue(key, note.contains(gorettiRefs[d.dayNumber-1]))
                        assertTrue(key, n.provenance!!.pastoralNote.get(lang).contains("2356"))
                    } else {
                        assertTrue(key, note.contains("2280–2283"))
                        assertTrue(key, note.contains("2222–2223"))
                    }
                    notes.add(note)
                    val shared = novenaSharedPrayerText(raw,"Context",note,source,true)
                    assertEquals(key, "Context\n\n$note\n\n$source\n\n$raw",shared)
                }
                assertEquals(if(file=="182.json")9 else 1,notes.size)
                println("LOT66_CONTEXT,$file,$id,${lang.code},9,prior_protection")
            }
        }
    }
}
