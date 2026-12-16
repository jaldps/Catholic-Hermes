package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.*
import org.junit.Assert.*
import org.junit.Test

// Exact former-family expectations; current bodies are covered separately.
class NovenaLot71Test {
    private val catalog=historicalR2Catalog(javaClass.classLoader!!)
    private fun parts(raw:String)=raw.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)
    @Test fun writtenResponsesRemainLiteralAndGuardedInEveryDayAndLanguage() {
        val cases=mapOf("029.json" to "novena-a-nuestra-senora-de-knock","161.json" to "novena-a-santa-genoveva","182.json" to "novena-a-santa-maria-goretti","223.json" to "novena-de-corpus-christi")
        var days=0
        var spans=0
        for((file,id) in cases) {
            val n=catalog.preload(id)
            assertEquals((1..9).toList(),n.days.map{it.dayNumber})
            for(lang in AppLanguage.entries) {
                fun pick(es:String,en:String,pt:String)=when(lang){AppLanguage.ES->es;AppLanguage.EN->en;AppLanguage.PT->pt}
                val mercy=pick("ten piedad de nosotros.","have mercy on us.","tende piedade de nós.")
                val hear=pick("óyenos.","hear us.","ouvi-nos.")
                val heed=pick("escúchanos.","graciously hear us.","atendei-nos.")
                val pray=pick("ruega por nosotros.","pray for us.","rogai por nós.")
                val expected=mutableMapOf<Int,List<String>>()
                when(file) {
                    "029.json" -> {
                        for(i in listOf(10,11,15,16,19,20)) expected[i]=listOf(pick(mercy,"Have mercy on us.",mercy))
                        for(i in listOf(12,17,21)) expected[i]=listOf(pick("danos la paz.","Grant us peace.","dai-nos a paz."))
                        for(i in 22..32) expected[i]=listOf(pick(pray,"Pray for Us.",pray))
                    }
                    "161.json" -> {
                        for(i in 11..19) expected[i]=listOf(when(i){14->hear;15->heed;else->mercy})
                        for(i in 20..45) expected[i]=listOf(pray)
                    }
                    "182.json" -> {
                        expected[10]=listOf(mercy,mercy,mercy,hear,heed).map{if(lang==AppLanguage.EN)it.dropLast(1) else it}
                        for(i in 11..14) expected[i]=listOf(mercy)
                        if(lang==AppLanguage.EN)expected[14]=listOf(mercy,pray)
                        val last=if(lang==AppLanguage.EN)62 else 63
                        for(i in 15..last)expected[i]=listOf(pray)
                        expected[last+1]=listOf(pick("perdónanos, Señor.","spare us, O Lord.","perdoai-nos, Senhor."))
                        expected[last+2]=listOf(pick("escúchanos, Señor.","graciously hear us, O Lord.","ouvi-nos, Senhor."))
                        expected[last+3]=listOf(pick("ten misericordia de nosotros.",mercy,mercy))
                    }
                    "223.json" -> expected[18]=listOf(pick("que contiene en sí todo deleite.","Having all sweetness within.","Que contém todo o sabor."))
                }
                for(d in n.days) {
                    val raw=d.prayer.get(lang)
                    val p=parts(raw)
                    val key="$file "+lang.code+" D"+d.dayNumber
                    val actual=reviewedWrittenRefrainRanges(id,lang,p)
                    assertEquals(key,expected.keys,actual.keys)
                    assertEquals(key,expected,actual.mapValues{(i,r)->r.map{p[i].substring(it.first,it.last+1)}})
                    actual.forEach{(i,ranges)->
                        val text=p[i]
                        assertTrue(key,ranges.zipWithNext().all{(a,b)->a.last<b.first})
                        for(r in ranges) {
                            assertTrue(key,r.first==0||text[r.first-1]==' '||text[r.first-1]=='\n')
                            assertTrue(key,r.last==text.lastIndex||text[r.last+1]=='\n'||text[r.last+1]=='\r')
                        }
                    }
                    assertTrue(key,(reviewedWrittenHeadingParagraphs(id,lang,p)+reviewedLot70HeadingParagraphs(id,lang,p)).intersect(actual.keys).isEmpty())
                    assertTrue(key,reviewedWrittenResponseParagraphs(id,lang,p).intersect(actual.keys).isEmpty())
                    assertTrue(key,novenaCountBlocks(id,lang,p).isEmpty())
                    assertEquals(key,raw,novenaNarrationText(id,lang,raw))
                    for(i in p.indices)assertTrue(key,reviewedWrittenRefrainRanges(id,lang,p.toMutableList().apply{set(i,p[i]+"?")}).isEmpty())
                    assertTrue(key,reviewedWrittenRefrainRanges(id,lang,p+"extra").isEmpty())
                    assertTrue(key,reviewedWrittenRefrainRanges(id,lang,p.dropLast(1)).isEmpty())
                    assertTrue(key,reviewedWrittenRefrainRanges("other",lang,p).isEmpty())
                    for(other in AppLanguage.entries.filter{it!=lang})assertTrue(key,reviewedWrittenRefrainRanges(id,other,p).isEmpty())
                    days++
                    spans+=actual.values.sumOf{it.size}
                }
                println("LOT71_REFRAIN,$file,$id,"+lang.code+",9,written_refrain")
            }
        }
        assertEquals(108,days)
        assertEquals(3159,spans)
    }
}
