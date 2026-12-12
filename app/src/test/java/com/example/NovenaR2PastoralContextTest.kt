package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.*
import org.junit.Assert.*
import org.junit.Test

class NovenaR2PastoralContextTest {
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
    private fun parts(raw:String) = raw.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)

    @Test fun targetedPriorContextDoesNotRewriteDevotionOrCreateRitual() {
        val cases = listOf(
            Triple("034.json","novena-a-nuestra-senora-de-la-salette",setOf(1,2,3,6,7,8,9)),
            Triple("157.json","novena-a-santa-filomena",(1..9).toSet())
        )
        var total = 0
        for ((file,id,days) in cases) {
            val n = catalog.preload(id)
            assertEquals((1..9).toList(),n.days.map { it.dayNumber })
            for (lang in AppLanguage.entries) {
                for (d in n.days) {
                    val raw = d.prayer.get(lang)
                    val note = d.editorialNote.get(lang)
                    val key = "$file ${lang.code} D${d.dayNumber}"
                    assertEquals(key,d.dayNumber in days,d.requiresEditorialContext(lang))
                    assertEquals(key,raw,novenaNarrationText(id,lang,raw))
                    assertTrue(key,novenaCountBlocks(id,lang,parts(raw)).isEmpty())
                    if (d.dayNumber !in days) {
                        assertTrue(key,note.isBlank())
                        assertNull(key,d.editorialSourceFor(lang))
                        continue
                    }
                    val source = d.editorialSourceFor(lang)!!
                    val refs = if(file=="157.json") {
                        if(d.dayNumber==8) listOf("2735","1508","2288")
                        else if(d.dayNumber in setOf(2,7)) listOf("2735","2288")
                        else listOf("2735","67")
                    } else when(d.dayNumber) {
                        1,6 -> listOf("2735")
                        2,9 -> listOf("2007")
                        3,8 -> listOf("2288","311")
                        7 -> listOf("970","Mater Populi fidelis")
                        else -> error(key)
                    }
                    for (ref in refs) assertTrue(key,note.contains(ref))
                    assertTrue(key,source.startsWith("https://www.vatican.va/"))
                    assertFalse(key,raw.contains(note))
                    assertEquals(key,"Context\n\n"+note+"\n\n"+source+"\n\n"+raw,
                        novenaSharedPrayerText(raw,"Context",note,source,true))
                    total++
                }
                println("R2_CONTEXT,$file,$id,${lang.code},${days.size},prior_protection")
            }
        }
        assertEquals(48,total)
    }
}
