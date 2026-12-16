package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.*
import org.junit.Assert.*
import org.junit.Test

// Exact former-family expectations; current bodies are covered separately.
class NovenaLot70Test {
    private val catalog=historicalR2Catalog(javaClass.classLoader!!)
    private fun parts(raw:String)=raw.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)

    @Test fun furtherWrittenHeadingsAreLiteralAndFailClosed() {
        data class Case(val file:String,val id:String,val langs:List<AppLanguage>,val at:Set<Int>)
        val all=AppLanguage.entries
        val es=listOf(AppLanguage.ES)
        val cases=listOf(
            Case("009.json","novena-a-la-virgen-de-fatima",es,setOf(2,5,9)),
            Case("010.json","novena-a-la-virgen-de-guadalupe",es,setOf(2,3,8)),
            Case("011.json","novena-a-la-virgen-de-la-caridad-de-cobre",es,setOf(4,6,12)),
            Case("059.json","novena-a-san-blas",all,setOf(8,12)),
            Case("070.json","novena-a-san-enrique-ii",all,setOf(23)),
            Case("096.json","novena-a-san-juan-bosco",es,setOf(2,6,12)),
            Case("118.json","novena-a-san-miguel-arcangel",listOf(AppLanguage.PT),setOf(2,5,8)),
            Case("182.json","novena-a-santa-maria-goretti",all,setOf(9)),
            Case("204.json","novena-al-apostol-santiago-el-mayor",es,setOf(2,7))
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
                    assertEquals(key,c.at,reviewedLot70HeadingParagraphs(c.id,lang,p))
                    assertTrue(key,reviewedWrittenHeadingParagraphs(c.id,lang,p).isEmpty())
                    assertEquals(key,raw,novenaNarrationText(c.id,lang,raw))
                    assertTrue(key,novenaCountBlocks(c.id,lang,p).isEmpty())
                    for(i in c.at) {
                        assertTrue(key,p[i].isNotBlank() && i+1<p.size)
                        headings++
                    }
                    for(i in p.indices) assertTrue(key,reviewedLot70HeadingParagraphs(c.id,lang,p.toMutableList().apply{set(i,p[i]+"?")}).isEmpty())
                    assertTrue(key,reviewedLot70HeadingParagraphs(c.id,lang,p+"extra").isEmpty())
                    assertTrue(key,reviewedLot70HeadingParagraphs(c.id,lang,p.dropLast(1)).isEmpty())
                    assertTrue(key,reviewedLot70HeadingParagraphs("other",lang,p).isEmpty())
                    for(other in all.filter{it!=lang}) assertTrue(key,reviewedLot70HeadingParagraphs(c.id,other,p).isEmpty())
                    days++
                }
                println("LOT70_HEADING,"+c.file+","+c.id+","+lang.code+",9,written_heading")
            }
        }
        assertEquals(135,days)
        assertEquals(261,headings)
    }

    @Test fun dymphnaEnglishSourceTargetsTheCitedArticleSection() {
        val id="novena-a-santa-dimpna"
        val n=catalog.preload(id)
        assertEquals((1..9).toList(),n.days.map{it.dayNumber})
        val source="https://www.vatican.va/content/catechism/en/part_three/section_two/chapter_two/article_5/ii_respect_for_the_dignity_of_persons.html"
        for(d in n.days) {
            assertEquals(source,d.editorialSourceFor(AppLanguage.EN))
            assertEquals("https://www.vatican.va/archive/catechism_sp/p3s2c2a5_sp.html",d.editorialSourceFor(AppLanguage.ES))
            assertEquals("https://www.vatican.va/archive/cathechism_po/index_new/p3s2cap2_2196-2557_po.html",d.editorialSourceFor(AppLanguage.PT))
            assertTrue(d.requiresEditorialContext(AppLanguage.EN))
            val raw=d.prayer.en
            val note=d.editorialNote.en
            assertTrue(note.contains("2288"))
            assertFalse(raw.contains(note))
            assertEquals(raw,novenaNarrationText(id,AppLanguage.EN,raw))
            assertEquals("Context\n\n"+note+"\n\n"+source+"\n\n"+raw,novenaSharedPrayerText(raw,"Context",note,source,true))
            assertTrue(novenaCountBlocks(id,AppLanguage.EN,parts(raw)).isEmpty())
        }
        println("LOT70_REFERENCE,152.json,"+id+",en,9,source_destination")
    }
}
