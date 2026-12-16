package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.*
import org.junit.Assert.*
import org.junit.Test

class NovenaLot62SequencesTest {
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
    private val es = AppLanguage.ES
    private val en = AppLanguage.EN
    private val pt = AppLanguage.PT
    private val all = AppLanguage.entries
    private fun parts(text: String) = text.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)
    private fun words(text: String) = text.lowercase().split(Regex("[^\\p{L}]+")).filter(String::isNotEmpty)
    private data class Case(val file: String, val id: String, val langs: List<AppLanguage>)
    private val cases = listOf(
        Case("013.json","novena-a-la-virgen-de-los-desamparados",listOf(es)),
        Case("041.json","novena-a-nuestra-senora-del-buen-remedio",all),
        Case("063.json","novena-a-san-cayetano",listOf(es)),
        Case("072.json","novena-a-san-expedito",listOf(es)),
        Case("078.json","novena-a-san-gabriel-de-la-dolorosa",listOf(es)),
        Case("088.json","novena-a-san-jose-de-cupertino",listOf(es)),
        Case("103.json","novena-a-san-juan-pablo-ii",all),
        Case("125.json","novena-a-san-pedro-y-san-pablo",listOf(es)),
        Case("133.json","novena-a-san-valentin",listOf(es))
    )

    @Test fun exactEndpointsAndOptionalInstructionOnEveryReviewedDay() {
        var total=0
        for(c in cases) {
            val n=catalog.preload(c.id)
            assertEquals((1..9).toList(),n.days.map{it.dayNumber})
            for(lang in c.langs) {
                val names=when(lang) {
                    es -> listOf("Padre nuestro","Avemaría","Gloria")
                    en -> listOf("Our Father","Hail Mary","Glory Be")
                    else -> listOf("Pai-Nosso","Ave-Maria","Glória")
                }
                val nameMap="FHG".toList().zip(names).toMap()
                val formulas="FHG".toList().zip(listOf(CommonPrayer.OUR_FATHER,CommonPrayer.HAIL_MARY,CommonPrayer.GLORY_BE).map{commonPrayerText(it,lang)}).toMap()
                val first=parts(n.days.first().prayer.get(lang))
                val identities=mutableSetOf<String>()
                for(d in n.days) {
                    val key=listOf(c.file,lang.code,d.dayNumber).joinToString(" ")
                    val raw=d.prayer.get(lang)
                    val p=parts(raw)
                    if(c.file=="072.json") assertTrue(key,d.meditation.get(lang).isBlank())
                    else assertEquals(key,raw,d.meditation.get(lang))
                    fun block(at:Int,codes:String,vararg written:Int)=NovenaCountBlock(at,codes.map{nameMap.getValue(it)},written.toList())
                    fun formula(code:Char,from:Int,to:Int) {
                        val local=p.subList(from,to+1).joinToString(" ")
                        val actual=words(local)
                        assertTrue(key,actual.size >= 15)
                        val prefix=when(lang) {
                            es -> when(code){'F'->"Padre nuestro que estás en el cielo";'H'->"Dios te salve María llena eres de gracia";else->"Gloria al Padre"}
                            en -> when(code){'F'->"Our Father who art in heaven";'H'->"Hail Mary full of grace";else->"Glory be to the Father"}
                            else -> when(code){'F'->"Pai nosso que estais nos céus";'H'->"Ave Maria cheia de graça";else->"Glória ao Pai"}
                        }
                        val opening=words(prefix)
                        assertEquals(key,opening,actual.take(opening.size))
                        assertEquals(key,when(lang){es->"amén";en->"amen";else->"amém"},actual.last())
                        // The local wording is retained; Spanish split verses
                        // are the same complete three formulas, not 21 steps.
                        if(lang==es && to>from) {
                            val expectedFormula=when(code) {
                                'G' -> "Gloria al Padre, al Hijo y al Espíritu Santo. Como era en el principio, ahora y siempre, por los siglos de los siglos. Amén."
                                'F' -> formulas.getValue(code).replace("en la tentación", "en tentación")
                                else -> formulas.getValue(code)
                            }
                            assertEquals(key,words(expectedFormula),actual)
                        }
                    }
                    fun split(start:Int):NovenaCountBlock {
                        formula('F',start,start+9)
                        formula('H',start+10,start+17)
                        formula('G',start+18,start+20)
                        return block(start-1,"FHG",start+9,start+17,start+20)
                    }
                    fun whole(start:Int):NovenaCountBlock {
                        "FHG".forEachIndexed{i,code->formula(code,start+i,start+i)}
                        return block(start-1,"FHG",start,start+1,start+2)
                    }
                    var expectedAudio=raw
                    val expected=when(c.file) {
                        "013.json"->{assertEquals(key,46,p.size);listOf(split(22))}
                        "041.json"->{
                            assertEquals(key,if(lang==es)40 else 22,p.size)
                            val hail=listOf(4,7,11,13).map{at->
                                formula('H',at,at)
                                assertEquals(key,p[4],p[at])
                                block(at-1,"H",at)
                            }
                            assertEquals(key,if(lang==es)4 else 5,p.count{it==p[4]})
                            hail+if(lang==es)split(16) else whole(16)
                        }
                        "063.json"->{
                            assertEquals(key,listOf(18,17,18,18,17,18,18,18,18)[d.dayNumber-1],p.size)
                            assertEquals(key,first.subList(12,18),p.takeLast(6))
                            listOf(whole(p.size-6))
                        }
                        "072.json"->{
                            assertEquals(key,35,p.size)
                            assertEquals(key,"Padre Nuestro",p[23]);assertEquals(key,"Ave María",p[25])
                            assertEquals(key,"Oración de conclusión",p[27]);assertEquals(key,"Gloria",p[33])
                            assertEquals(key,first.subList(23,35),p.subList(23,35))
                            formula('F',24,24);formula('H',26,26);formula('G',34,34)
                            listOf(block(23,"F",24),block(25,"H",26),block(33,"G",34))
                        }
                        "078.json"->{assertEquals(key,32,p.size);listOf(split(9))}
                        "088.json"->{assertEquals(key,13,p.size);listOf(whole(7))}
                        "103.json"->{
                            assertEquals(key,11,p.size)
                            val labels=when(lang) {
                                es -> listOf("Padre nuestro."," Dios te salve, María."," Gloria al Padre."," (Opcional) Coronilla de la Divina Misericordia")
                                en -> listOf("Our Father"," Hail Mary"," Glory Be"," (Optional) Divine Mercy Chaplet")
                                else -> listOf("Pai-Nosso."," Ave-Maria."," Glória ao Pai."," (Opcional) Terço da Divina Misericórdia")
                            }
                            assertEquals(key,labels.joinToString("\n"),p[8])
                            expectedAudio=(p.take(8)+"FHG".map{formulas.getValue(it)}+labels.last()+p.drop(9)).joinToString("\n\n")
                            listOf(block(8,"FHG"))
                        }
                        "125.json"->{assertEquals(key,32,p.size);listOf(split(6))}
                        "133.json"->{assertEquals(key,30,p.size);listOf(split(7))}
                        else->error(key)
                    }
                    assertEquals(key,expected,novenaCountBlocks(c.id,lang,p))
                    assertEquals(key,expectedAudio,novenaNarrationText(c.id,lang,raw))
                    val identity=novenaCounterIdentity(c.id,lang,d.dayNumber,raw,expected)
                    assertTrue(key,identities.add(identity))
                    val full=expected.map{it.steps.size}.toIntArray()
                    val saved=listOf(identity)+full.map{it.toString()}
                    assertArrayEquals(key,full,restoreNovenaCounts(saved,identity,expected))
                    assertNull(key,restoreNovenaCounts(saved,novenaCounterIdentity(c.id,lang,d.dayNumber+1,raw,expected),expected))
                    assertNull(key,restoreNovenaCounts(saved,novenaCounterIdentity("other",lang,d.dayNumber,raw,expected),expected))
                    assertNull(key,restoreNovenaCounts(saved,novenaCounterIdentity(c.id,lang,d.dayNumber,raw,emptyList()),expected))
                    assertNull(key,restoreNovenaCounts(saved+"0",identity,expected))
                    fun rejects(v:List<String>) {
                        assertTrue(key,novenaCountBlocks(c.id,lang,v).isEmpty())
                        val changed=v.joinToString("\n\n")
                        assertEquals(key,changed,novenaNarrationText(c.id,lang,changed))
                    }
                    rejects(p.toMutableList().apply{set(0,p[0]+"?")})
                    for((i,b) in expected.withIndex()) {
                        for(k in 0..b.steps.size) {
                            val state=saved.toMutableList().apply{set(i+1,k.toString())}
                            assertArrayEquals(key,full.copyOf().apply{set(i,k)},restoreNovenaCounts(state,identity,expected))
                        }
                        for(bad in listOf("-1",(b.steps.size+1).toString(),"1.5"))
                            assertNull(key,restoreNovenaCounts(saved.toMutableList().apply{set(i+1,bad)},identity,expected))
                        rejects(p.toMutableList().apply{set(b.paragraph,p[b.paragraph]+"?")})
                        rejects(p.toMutableList().apply{add(b.paragraph,p[b.paragraph])})
                        for(w in b.writtenParagraphs) rejects(p.toMutableList().apply{set(w,p[w]+"?")})
                        if(b.writtenParagraphs.size==3 && b.writtenParagraphs.last()-b.writtenParagraphs.first()>2)
                            rejects(p.toMutableList().apply{set(b.writtenParagraphs.first()-1,p[b.writtenParagraphs.first()-1]+"?")})
                    }
                    for(other in all.filter{it!=lang}) {
                        assertTrue(key,novenaCountBlocks(c.id,other,p).isEmpty())
                        assertEquals(key,raw,novenaNarrationText(c.id,other,raw))
                        assertNull(key,restoreNovenaCounts(saved,novenaCounterIdentity(c.id,other,d.dayNumber,raw,expected),expected))
                    }
                    assertTrue(key,novenaCountBlocks("unreviewed",lang,p).isEmpty())
                    assertEquals(key,raw,novenaNarrationText("unreviewed",lang,raw))
                    total++
                }
                println(listOf("LOT62_SEQUENCE",c.file,c.id,lang.code,9,if(c.file=="103.json")"new_explicit" else "written_guard").joinToString(","))
            }
        }
        assertEquals(117,total)
    }
}
