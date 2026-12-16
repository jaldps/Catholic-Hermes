package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.*
import org.junit.Assert.*
import org.junit.Test

// Exact former-family expectations; current bodies are covered separately.
class NovenaLot64SequencesTest {
    private val catalog = historicalR2Catalog(javaClass.classLoader!!)
    private val es = AppLanguage.ES
    private val en = AppLanguage.EN
    private val pt = AppLanguage.PT
    private val all = AppLanguage.entries
    private fun parts(text: String) = text.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)
    private fun words(text: String) = text.lowercase().split(Regex("[^\\p{L}]+")).filter(String::isNotEmpty)
    private data class Case(val file: String, val id: String, val langs: List<AppLanguage>)
    private val cases = listOf(
        Case("003.json","novena-a-la-inmaculada-concepcion",listOf(en)),
        Case("015.json","novena-a-la-virgen-del-carmen",listOf(en)),
        Case("139.json","novena-a-santa-ana",listOf(es)),
        Case("273.json","novena-a-san-pancracio",all)
    )

    @Test fun exactWrittenEndpointsAndTrinityInvocationsOnEveryReviewedDay() {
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
                    if(c.file=="273.json") assertTrue(key,d.meditation.get(lang).isBlank())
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
                    var expectedAudio=raw
                    val expected=when(c.file) {
                        "003.json" -> {
                            assertEquals(key,9,p.size)
                            formula('H',6,6)
                            assertEquals(key,first[6],p[6])
                            listOf(block(5,"H",6))
                        }
                        "015.json" -> {
                            assertEquals(key,16,p.size)
                            "FHG".forEachIndexed{i,c->formula(c,10+i,10+i)}
                            assertEquals(key,first.subList(10,16),p.subList(10,16))
                            listOf(block(9,"FHG",10,11,12))
                        }
                        "139.json" -> {
                            assertEquals(key,listOf(24,24,23,21,23,24,22,22,23)[d.dayNumber-1],p.size)
                            val at=p.size-8
                            formula('F',at,at);formula('H',at+1,at+1)
                            assertEquals(key,first.subList(16,18),p.subList(at,at+2))
                            assertTrue(key,p[at+3].startsWith("Práctica:"))
                            assertTrue(key,p[at+4].startsWith("Jaculatoria:"))
                            listOf(block(at-1,"FH",at,at+1))
                        }
                        "273.json" -> {
                            assertEquals(key,8,p.size)
                            val suffix=when(lang){
                                AppLanguage.ES -> " Padrenuestro, Avemaría, Gloria."
                                AppLanguage.EN -> " Our Father, Hail Mary, Glory Be."
                                AppLanguage.PT -> " Pai-Nosso, Ave-Maria, Glória."
                            }
                            val prefixes=(4..6).map{at->
                                assertEquals(key,first[at],p[at])
                                assertTrue(key,p[at].endsWith(suffix))
                                p[at].removeSuffix(suffix)
                            }
                            assertEquals(key,3,prefixes.distinct().size)
                            expectedAudio=(p.take(4)+prefixes.flatMap{listOf(it)+"FHG".map{c->formulas.getValue(c)}}+p.last()).joinToString("\n\n")
                            (4..6).map{block(it,"FHG")}
                        }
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
                println(listOf("LOT64_SEQUENCE",c.file,c.id,lang.code,9,if(c.file=="273.json")"new_explicit" else "written_guard").joinToString(","))
            }
        }
        assertEquals(54,total)
    }
}
