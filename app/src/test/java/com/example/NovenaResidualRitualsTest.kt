package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.*
import org.junit.Assert.*
import org.junit.Test

// Exact former-family expectations; current bodies are covered separately.
class NovenaResidualRitualsTest {
    private val catalog = historicalR2Catalog(javaClass.classLoader!!)
    private fun parts(raw: String) = raw.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)
    private data class Case(val file: String, val id: String, val lang: AppLanguage, val size: Int,
        val anchors: List<Int>, val codes: List<String>, val written: List<List<Int>> = emptyList())
    private val es = AppLanguage.ES
    private val en = AppLanguage.EN
    private val pt = AppLanguage.PT
    private val cases = AppLanguage.entries.map {
        Case("005.json", "novena-a-la-natividad-de-la-virgen-maria", it, 16, listOf(9), listOf("H"))
    } + listOf(es, pt).map {
        Case("208.json", "novena-al-beato-miguel-pro", it, 52, listOf(6,9,11), listOf("G","F","H"))
    } + listOf(
        Case("189.json", "novena-a-santa-rita", es, 31, listOf(7,11,15,19),
            List(4){"FHG"}, listOf(listOf(8,9,10),listOf(12,13,14),listOf(16,17,18),listOf(20,21,22))),
        Case("231.json", "novena-de-las-tres-avemarias", es, 39, listOf(5,16,28),
            List(3){"H"}, listOf(listOf(13),listOf(24),listOf(36))),
        Case("231.json", "novena-de-las-tres-avemarias", en, 24, listOf(5,11,18),
            List(3){"H"}, listOf(listOf(8),listOf(14),listOf(21))),
        Case("231.json", "novena-de-las-tres-avemarias", pt, 36, listOf(5,15,26),
            List(3){"H"}, listOf(listOf(12),listOf(22),listOf(33)))
    )

    @Test fun exactLocalRitualsPreserveWrittenPrayersAndRejectAlterations() {
        var checked = 0
        for (c in cases) {
            val n = catalog.preload(c.id)
            val lang = c.lang
            assertEquals((1..9).toList(), n.days.map { it.dayNumber })
            val names = when(lang) {
                es -> listOf("Padre nuestro","Avemaría","Gloria")
                en -> listOf("Our Father","Hail Mary","Glory Be")
                else -> listOf("Pai-Nosso","Ave-Maria","Glória")
            }
            val formulas = "FHG".toList().zip(listOf(CommonPrayer.OUR_FATHER,CommonPrayer.HAIL_MARY,CommonPrayer.GLORY_BE)
                .map { commonPrayerText(it,lang) }).toMap()
            val nameMap = "FHG".toList().zip(names).toMap()
            val identities = mutableSetOf<String>()
            for (d in n.days) {
                val key = c.file+" "+lang.code+" D"+d.dayNumber
                val raw = d.prayer.get(lang)
                val p = parts(raw)
                assertEquals(key, raw,d.meditation.get(lang))
                assertEquals(key,c.size,p.size)
                val expected = c.anchors.mapIndexed { j, at ->
                    NovenaCountBlock(at,c.codes[j].map { nameMap.getValue(it) },c.written.getOrElse(j){emptyList()})
                }
                assertEquals(key,expected,novenaCountBlocks(c.id,lang,p))
                val audio = novenaNarrationText(c.id,lang,raw)
                if(c.written.isEmpty()){
                    val edits = c.anchors.zip(c.codes).toMap()
                    assertEquals(key,p.flatMapIndexed { i,v -> edits[i]?.map{formulas.getValue(it)}?:listOf(v) },parts(audio))
                    for((j, at) in c.anchors.withIndex()) {
                        assertEquals(key,1,p.count{it==p[at]})
                        assertEquals(key,1,parts(audio).count{it==formulas.getValue(c.codes[j].single())})
                    }
                    if(c.file=="005.json"){
                        assertTrue(key,p[4].startsWith("V. "))
                        assertTrue(key,p[5].startsWith("R. "))
                        assertEquals(key,p[4],parts(audio)[4])
                        assertEquals(key,p[5],parts(audio)[5])
                    }
                    if(c.file=="208.json"){
                        assertEquals(key,11,p.count{it=="Viva Cristo Rey."})
                        assertEquals(key,11,parts(audio).count{it=="Viva Cristo Rey."})
                        assertEquals(key,p.subList(12,52),parts(audio).subList(12,52))
                    }
                }else{
                    assertEquals(key,raw,audio)
                    if(c.file=="189.json"){
                        val local = p.subList(8,11)
                        assertTrue(key,local[0].startsWith("Padre nuestro que estás"))
                        assertTrue(key,local[1].startsWith("Dios te salve, María, llena"))
                        assertTrue(key,local[2].startsWith("Gloria al Padre"))
                        c.written.forEach{assertEquals(key,local,it.map{p[it]})}
                        local.forEach{word->assertEquals(key,4,p.count{it==word})}
                    }else{
                        val formula = p.subList(c.anchors[0]+1,c.written[0].single()+1)
                        assertTrue(key,formula.first().contains(when(lang){es->"llena eres";en->"Full of Grace";else->"cheia de graça"}))
                        assertEquals(key,when(lang){en->"Amen.";else->if(lang==pt)"Amém." else "Amén."},formula.last())
                        for(j in c.anchors.indices){
                            assertEquals(key,formula,p.subList(c.anchors[j]+1,c.written[j].single()+1))
                        }
                        assertEquals(key,3,p.windowed(formula.size).count{it==formula})
                    }
                }
                val note = d.editorialNote.get(lang)
                if(note.isNotBlank()) assertFalse(key,audio.contains(note))
                val identity = novenaCounterIdentity(c.id,lang,d.dayNumber,raw,expected)
                assertTrue(key,identities.add(identity))
                val saved = listOf(identity)+expected.map{it.steps.size.toString()}
                assertArrayEquals(key,expected.map{it.steps.size}.toIntArray(),restoreNovenaCounts(saved,identity,expected))
                assertNull(key,restoreNovenaCounts(saved+"0",identity,expected))
                assertNull(key,restoreNovenaCounts(saved,novenaCounterIdentity(c.id,lang,d.dayNumber+1,raw,expected),expected))
                assertNull(key,restoreNovenaCounts(saved,novenaCounterIdentity("other",lang,d.dayNumber,raw,expected),expected))
                assertNull(key,restoreNovenaCounts(saved,novenaCounterIdentity(c.id,lang,d.dayNumber,raw,emptyList()),expected))
                for((j,block) in expected.withIndex()){
                    for(count in 0..block.steps.size){
                        val values=saved.toMutableList().apply{set(j+1,count.toString())}
                        assertArrayEquals(key,expected.mapIndexed{i,b->if(i==j)count else b.steps.size}.toIntArray(),
                            restoreNovenaCounts(values,identity,expected))
                    }
                    for(bad in listOf("-1",(block.steps.size+1).toString(),"1.5"))
                        assertNull(key,restoreNovenaCounts(saved.toMutableList().apply{set(j+1,bad)},identity,expected))
                    val at=block.paragraph
                    val variants=listOf(
                        p.toMutableList().apply{set(0,p[0]+"?")},
                        p.toMutableList().apply{set(at,p[at]+"?")},
                        p.toMutableList().apply{add(at,p[at])},
                        p.toMutableList().apply{removeAt(at);add(at-1,p[at])},
                        p.toMutableList().apply{add(at+1,formulas.getValue('H'))},
                        p.toMutableList().apply{set(at+1,p[at+1]+"?")}
                    )+block.writtenParagraphs.map{w->p.toMutableList().apply{set(w,p[w]+"?")}}
                    for(v in variants){
                        val altered=v.joinToString("\n\n")
                        assertTrue(key,novenaCountBlocks(c.id,lang,v).isEmpty())
                        assertEquals(key,altered,novenaNarrationText(c.id,lang,altered))
                    }
                }
                for(other in AppLanguage.entries.filter{it!=lang}){
                    assertTrue(key,novenaCountBlocks(c.id,other,p).isEmpty())
                    assertEquals(key,raw,novenaNarrationText(c.id,other,raw))
                    assertNull(key,restoreNovenaCounts(saved,novenaCounterIdentity(c.id,other,d.dayNumber,raw,expected),expected))
                }
                assertTrue(key,novenaCountBlocks("unreviewed",lang,p).isEmpty())
                checked++
            }
            println(listOf("RESIDUAL_RITUAL",c.file,c.id,lang.code,"9",if(c.written.isEmpty())"new_explicit" else "written_guard").joinToString(","))
        }
        assertEquals(81,checked)
    }
}
