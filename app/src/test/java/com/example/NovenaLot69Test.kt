package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.*
import org.junit.Assert.*
import org.junit.Test

// Exact former-family expectations; current bodies are covered separately.
class NovenaLot69Test {
    private val catalog = historicalR2Catalog(javaClass.classLoader!!)
    private fun parts(raw:String)=raw.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)

    @Test fun writtenHeadingsAreGuardedAndNeverNewPrayers() {
        data class Case(val file:String,val id:String,val langs:List<AppLanguage>,val at:Set<Int>)
        val all=AppLanguage.entries
        val cases=listOf(
            Case("018.json","novena-a-los-martires-de-norteamerica",all,setOf(19,23)),
            Case("091.json","novena-a-san-jose-obrero",all,setOf(13)),
            Case("161.json","novena-a-santa-genoveva",all,setOf(10)),
            Case("193.json","novena-a-santa-teresa-de-calcuta",all,setOf(5)),
            Case("242.json","novena-por-la-fertilidad-para-concebir-un-bebe",all,setOf(4,7,10,15,17)),
            Case("243.json","novena-por-las-almas-del-purgatorio",listOf(AppLanguage.ES),setOf(2,12,19,21,23,26)),
            Case("255.json","novena-al-cristo-negro-de-esquipulas",all,setOf(0,2,4,8,12))
        )
        var days=0
        var headings=0
        for(c in cases) {
            val n=catalog.preload(c.id)
            assertEquals((1..9).toList(),n.days.map{it.dayNumber})
            for(lang in c.langs) {
                for(d in n.days) {
                    val raw=d.prayer.get(lang)
                    val p=parts(raw)
                    val key=c.file+" "+lang.code+" D"+d.dayNumber
                    assertEquals(key,c.at,reviewedWrittenHeadingParagraphs(c.id,lang,p))
                    assertEquals(key,raw,novenaNarrationText(c.id,lang,raw))
                    assertTrue(key,novenaCountBlocks(c.id,lang,p).isEmpty())
                    for(i in c.at) {
                        assertTrue(key,p[i].isNotBlank() && i+1<p.size)
                        headings++
                    }
                    for(i in p.indices) assertTrue(key,reviewedWrittenHeadingParagraphs(c.id,lang,p.toMutableList().apply{set(i,p[i]+"?")}).isEmpty())
                    assertTrue(key,reviewedWrittenHeadingParagraphs(c.id,lang,p+"extra").isEmpty())
                    assertTrue(key,reviewedWrittenHeadingParagraphs(c.id,lang,p.dropLast(1)).isEmpty())
                    assertTrue(key,reviewedWrittenHeadingParagraphs("other",lang,p).isEmpty())
                    for(other in all.filter{it!=lang}) assertTrue(key,reviewedWrittenHeadingParagraphs(c.id,other,p).isEmpty())
                    days++
                }
                println("LOT69_HEADING,"+c.file+","+c.id+","+lang.code+",9,written_heading")
            }
        }
        assertEquals(171,days)
        assertEquals(459,headings)
    }

    @Test fun contextForHealthAndFertilityIsSeparateAndPriorToAudio() {
        for((file,id,refs) in listOf(
            Triple("152.json","novena-a-santa-dimpna",listOf("1508","2288")),
            Triple("242.json","novena-por-la-fertilidad-para-concebir-un-bebe",listOf("2374"))
        )) {
            val n=catalog.preload(id)
            assertEquals((1..9).toList(),n.days.map{it.dayNumber})
            for(lang in AppLanguage.entries) {
                for(d in n.days) {
                    val raw=d.prayer.get(lang)
                    val note=d.editorialNote.get(lang)
                    val source=d.editorialSourceFor(lang)!!
                    assertTrue(d.requiresEditorialContext(lang))
                    assertTrue(source.startsWith("https://www.vatican.va/"))
                    for(ref in refs) assertTrue(note,note.contains(ref))
                    assertFalse(raw.contains(note))
                    assertEquals(raw,novenaNarrationText(id,lang,raw))
                    assertEquals("Context\n\n"+note+"\n\n"+source+"\n\n"+raw,novenaSharedPrayerText(raw,"Context",note,source,true))
                    assertTrue(novenaCountBlocks(id,lang,parts(raw)).isEmpty())
                }
                println("LOT69_CONTEXT,"+file+","+id+","+lang.code+",9,prior_protection")
            }
        }
    }
}
