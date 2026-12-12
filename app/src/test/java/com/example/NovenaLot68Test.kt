package com.example

import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.*
import org.junit.Assert.*
import org.junit.Test

class NovenaLot68Test {
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
    private fun parts(raw: String) = raw.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)

    @Test fun spanishImmaculateHailMaryIsAlreadyWrittenAndNeverExpanded() {
        val id = IMMACULATE_WRITTEN_ID
        val lang = AppLanguage.ES
        val n = catalog.preload(id)
        val expected = listOf(NovenaCountBlock(5, listOf("Avemaría"), listOf(6)))
        val identities = mutableSetOf<String>()
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        for (d in n.days) {
            val raw = d.prayer.es
            val p = parts(raw)
            assertEquals(raw, d.meditation.es)
            assertEquals(9, p.size)
            assertEquals("Dios te salve, María, llena eres de gracia, el Señor es contigo. Bendita tú eres entre todas las mujeres, y bendito es el fruto de tu vientre, Jesús. Santa María, Madre de Dios, ruega por nosotros, pecadores, ahora y en la hora de nuestra muerte. Amén.", p[6])
            assertEquals(1, p.count { it == p[6] })
            assertEquals(expected, novenaCountBlocks(id, lang, p))
            assertEquals(raw, novenaNarrationText(id, lang, raw))
            val identity = novenaCounterIdentity(id, lang, d.dayNumber, raw, expected)
            assertTrue(identities.add(identity))
            for (k in 0..1) assertArrayEquals(intArrayOf(k), restoreNovenaCounts(listOf(identity, k.toString()), identity, expected))
            for (bad in listOf("-1", "2", "1.5")) assertNull(restoreNovenaCounts(listOf(identity, bad), identity, expected))
            val saved = listOf(identity,"1")
            assertNull(restoreNovenaCounts(saved+"0",identity,expected))
            assertNull(restoreNovenaCounts(saved,novenaCounterIdentity(id,lang,d.dayNumber+1,raw,expected),expected))
            assertNull(restoreNovenaCounts(saved,novenaCounterIdentity("other",lang,d.dayNumber,raw,expected),expected))
            assertNull(restoreNovenaCounts(saved,novenaCounterIdentity(id,AppLanguage.EN,d.dayNumber,raw,expected),expected))
            assertNull(restoreNovenaCounts(saved,novenaCounterIdentity(id,lang,d.dayNumber,raw,emptyList()),expected))
            fun rejects(changed: List<String>) {
                assertTrue(novenaCountBlocks(id,lang,changed).isEmpty())
                val body = changed.joinToString("\n\n")
                assertEquals(body,novenaNarrationText(id,lang,body))
            }
            for (i in p.indices) rejects(p.toMutableList().apply { set(i,p[i]+"?") })
            rejects(p.toMutableList().apply { add(6,p[6]) })
            rejects(p.toMutableList().apply { set(5,p[6]);set(6,p[5]) })
            rejects(p.dropLast(1))
            assertTrue(novenaCountBlocks("other",lang,p).isEmpty())
            for (other in listOf(AppLanguage.EN,AppLanguage.PT)) {
                assertFalse(acceptsImmaculateWrittenBody(id,other,p))
                assertTrue(novenaCountBlocks(id,other,p).isEmpty())
            }
        }
        println("LOT68_WRITTEN,003.json,"+id+",es,9,written_guard")
    }

    @Test fun literalVersiclesRemainExactlyWrittenAndAreNeverNewRecitations() {
        data class Case(val file:String,val id:String,val langs:List<AppLanguage>,val anchors:Map<Int,List<String>>)
        val all = AppLanguage.entries
        val cases = listOf(
            Case("077.json","novena-a-san-gabriel-arcangel",listOf(AppLanguage.ES),mapOf(47 to listOf("V."),48 to listOf("R."),52 to listOf("V."),53 to listOf("R."))),
            Case("121.json","novena-a-san-patricio",all,mapOf(7 to listOf("V.","R."))),
            Case("148.json","novena-a-santa-clara-de-asis",listOf(AppLanguage.PT),mapOf(6 to listOf("V."),7 to listOf("R."))),
            Case("185.json","novena-a-santa-maria-magdalena",all,mapOf(24 to listOf("V."),25 to listOf("R."))),
            Case("255.json","novena-al-cristo-negro-de-esquipulas",all,mapOf(10 to listOf("R/")))
        )
        val style = SpanStyle(fontWeight=FontWeight.SemiBold)
        var days=0
        var paragraphs=0
        for(c in cases) {
            val n=catalog.preload(c.id)
            for(lang in c.langs) {
                for(d in n.days) {
                    val raw=d.prayer.get(lang)
                    val p=parts(raw)
                    val key=c.file+" "+lang.code+" D"+d.dayNumber
                    assertEquals(key,c.anchors.keys,reviewedWrittenResponseParagraphs(c.id,lang,p))
                    assertTrue(key,novenaCountBlocks(c.id,lang,p).isEmpty())
                    assertEquals(key,raw,novenaNarrationText(c.id,lang,raw))
                    for((at,roles) in c.anchors) {
                        val annotated=withLiteralResponseSigla(p[at],style)
                        assertEquals(key,p[at],annotated.text)
                        assertEquals(key,roles,annotated.spanStyles.map{p[at].substring(it.start,it.end)})
                        assertTrue(key,annotated.spanStyles.all{it.item==style})
                        paragraphs++
                    }
                    for(i in p.indices) assertTrue(key,reviewedWrittenResponseParagraphs(c.id,lang,p.toMutableList().apply{set(i,p[i]+"?")}).isEmpty())
                    assertTrue(key,reviewedWrittenResponseParagraphs(c.id,lang,p+"extra").isEmpty())
                    assertTrue(key,reviewedWrittenResponseParagraphs(c.id,lang,p.dropLast(1)).isEmpty())
                    assertTrue(key,reviewedWrittenResponseParagraphs("other",lang,p).isEmpty())
                    for(other in all.filter{it!=lang}) assertTrue(key,reviewedWrittenResponseParagraphs(c.id,other,p).isEmpty())
                    days++
                }
                println("LOT68_READING,"+c.file+","+c.id+","+lang.code+",9,literal_roles")
            }
        }
        assertEquals(99,days)
        assertEquals(162,paragraphs)
        val prose="A V. within prose; R. is also inline."
        assertEquals(prose,withLiteralResponseSigla(prose,style).text)
        assertTrue(withLiteralResponseSigla(prose,style).spanStyles.isEmpty())
    }

    @Test fun newPastoralNotesPrecedeReadingButRemainSeparateFromBodies() {
        for((file,id,days) in listOf(
            Triple("024.json",KNOTS_NOVENA_ID,listOf(3,7)),
            Triple("255.json","novena-al-cristo-negro-de-esquipulas",(1..9).toList())
        )) {
            val n=catalog.preload(id)
            for(lang in AppLanguage.entries) {
                for(d in n.days.filter{it.dayNumber in days}) {
                    val raw=d.prayer.get(lang)
                    val note=d.editorialNote.get(lang)
                    val source=d.editorialSourceFor(lang)!!
                    assertTrue(d.requiresEditorialContext(lang))
                    assertTrue(source.startsWith("https://www.vatican.va/"))
                    assertFalse(raw.contains(note))
                    assertEquals(raw,novenaNarrationText(id,lang,raw))
                    assertEquals("Context\n\n"+note+"\n\n"+source+"\n\n"+raw,novenaSharedPrayerText(raw,"Context",note,source,true))
                    if(file=="024.json") {
                        assertTrue(note.startsWith(n.days.first().editorialNote.get(lang)))
                        assertTrue(note.contains(if(d.dayNumber==3)"2843" else "1673"))
                        assertEquals(listOf(3,2),novenaCountBlocks(id,lang,parts(raw)).map{it.steps.size})
                        assertNull(novenaRosaryGuideAnchor(id,lang,parts(raw)))
                    } else {
                        for(ref in listOf("2280–2288","1508–1509","1934–1935")) assertTrue(note.contains(ref))
                        assertTrue(novenaCountBlocks(id,lang,parts(raw)).isEmpty())
                    }
                }
                println("LOT68_CONTEXT,"+file+","+id+","+lang.code+","+days.size+",prior_protection")
            }
        }
    }
}
