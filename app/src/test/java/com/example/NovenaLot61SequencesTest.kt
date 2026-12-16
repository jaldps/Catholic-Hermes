package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.*
import org.junit.Assert.*
import org.junit.Test

// Exact former-family expectations; current bodies are covered separately.
class NovenaLot61SequencesTest {
    private val catalog = historicalR2Catalog(javaClass.classLoader!!)
    private val es = AppLanguage.ES
    private val en = AppLanguage.EN
    private val pt = AppLanguage.PT
    private val all = AppLanguage.entries
    private fun parts(text: String) = text.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)
    private data class Case(val file: String, val id: String, val langs: List<AppLanguage>)
    private val cases = listOf(
        Case("055.json", "novena-a-san-benito-de-nursia", listOf(pt)),
        Case("082.json", "novena-a-san-ignacio-de-loyola", listOf(en,pt)),
        Case("096.json", "novena-a-san-juan-bosco", listOf(en,pt)),
        Case("132.json", "novena-a-san-sebastian", all),
        Case("176.json", "novena-a-santa-liduvina", all),
        Case("178.json", "novena-a-santa-margarita-de-castello", all),
        Case("210.json", "novena-al-corazon-sagrado-de-jesus", listOf(pt)),
        Case("234.json", "novena-de-los-siete-dolores-y-gozos-de-san-jose", all),
        Case("275.json", "novena-a-sao-benedito", listOf(pt))
    )

    @Test fun everyDayHasIndependentExactLocalBlocksAndFailClosedNarration() {
        var total = 0
        for (c in cases) {
            val n = catalog.preload(c.id)
            assertEquals(c.file, (1..9).toList(), n.days.map { it.dayNumber })
            for (lang in c.langs) {
                val names = when(lang) {
                    es -> listOf("Padre nuestro","Avemaría","Gloria")
                    en -> listOf("Our Father","Hail Mary","Glory Be")
                    else -> listOf("Pai-Nosso","Ave-Maria","Glória")
                }
                val nameMap = "FHG".toList().zip(names).toMap()
                val formulas = "FHG".toList().zip(listOf(CommonPrayer.OUR_FATHER,CommonPrayer.HAIL_MARY,CommonPrayer.GLORY_BE)
                    .map { commonPrayerText(it,lang) }).toMap()
                val identities = mutableSetOf<String>()
                val first = parts(n.days.first().prayer.get(lang))
                val kind = when {
                    c.file == "082.json" -> "new_explicit"
                    c.file == "210.json" || c.file == "132.json" -> "historical_written_guard"
                    else -> "written_guard"
                }
                for (d in n.days) {
                    val key = "${c.file} ${lang.code} D${d.dayNumber}"
                    val raw = d.prayer.get(lang)
                    val p = parts(raw)
                    if(c.file == "275.json") assertTrue(key,d.meditation.get(lang).isBlank())
                    else assertEquals(key,raw,d.meditation.get(lang))
                    val edits = mutableMapOf<Int,List<String>>()
                    fun written(at:Int,codes:String): NovenaCountBlock =
                        NovenaCountBlock(at,codes.map{nameMap.getValue(it)},(at+1..at+codes.length).toList())
                    fun expand(at:Int,codes:String,literal:String): NovenaCountBlock {
                        assertEquals(key,literal,p[at])
                        assertEquals(key,1,p.count{it==literal})
                        edits[at] = codes.map{formulas.getValue(it)}
                        return NovenaCountBlock(at,codes.map{nameMap.getValue(it)})
                    }
                    val expected = when(c.file) {
                        "055.json" -> {
                            assertEquals(key,16,p.size)
                            assertEquals(key,List(3){formulas.getValue('H')},p.subList(6,9))
                            assertEquals(key,"FHG".map{formulas.getValue(it)},p.subList(11,14))
                            listOf(written(5,"HHH"),written(10,"FHG"))
                        }
                        "082.json" -> {
                            assertEquals(key,12,p.size)
                            listOf(expand(2,"F",if(lang==en)"Our Father…" else "Pai-Nosso…"))
                        }
                        "096.json" -> {
                            assertEquals(key,11,p.size)
                            assertEquals(key,listOf('F','H','G').map{formulas.getValue(it)},p.subList(6,9))
                            listOf(written(5,"FHG"))
                        }
                        "132.json" -> {
                            assertEquals(key,if(d.dayNumber==7)22 else 21,p.size)
                            val rubric = when(lang) {
                                es -> "Se rezarán cinco Padres nuestros y cinco Aves Marías"
                                en -> "Five Our Fathers and five Hail Marys"
                                else -> "Rezar-se-ão cinco Pais-Nossos e cinco Ave-Marias"
                            }
                            assertTrue(key,p[6].startsWith(rubric))
                            val pair = if(lang==pt) {
                                assertTrue(key,p[7].startsWith("Pai nosso que estais nos céus,"))
                                assertTrue(key,p[8].startsWith("Ave Maria, cheia de graça,"))
                                first.subList(7,9)
                            } else listOf(formulas.getValue('F'),formulas.getValue('H'))
                            assertEquals(key,List(5){pair}.flatten(),p.subList(7,17))
                            assertEquals(key,5,p.count{it==pair[0]})
                            assertEquals(key,5,p.count{it==pair[1]})
                            listOf(written(6,"FHFHFHFHFH"))
                        }
                        "176.json","178.json" -> {
                            assertEquals(key,14,p.size)
                            assertEquals(key,listOf('F','H','G').map{formulas.getValue(it)},p.subList(8,11))
                            listOf(written(7,"FHG"))
                        }
                        "210.json" -> {
                            assertTrue(key,p[7].startsWith("Três Pais-Nossos e três Ave-Marias"))
                            assertEquals(key,3,p.subList(8,14).count { it.startsWith("Pai nosso que estais nos céus,") })
                            assertEquals(key,3,p.subList(8,14).count { it.startsWith("Ave Maria, cheia de graça,") })
                            listOf(written(7,"FHFHFH"))
                        }
                        "234.json" -> {
                            assertEquals(key,if(lang==en)43 else 42,p.size)
                            val anchors = if(lang==en) listOf(4,9,14,19,25,30,35) else listOf(4,9,14,19,24,29,34)
                            if(lang==en) assertEquals(key,"Pray all seven sorrows and joys of St. Joseph.",p[23])
                            assertEquals(key,7,p.windowed(3).count{it==first.subList(5,8)})
                            for(at in anchors) {
                                assertEquals(key,first[at-1],p[at-1])
                                assertEquals(key,first.subList(5,8),p.subList(at+1,at+4))
                            }
                            anchors.map{written(it,"FHG")}
                        }
                        "275.json" -> {
                            val sizes = listOf(23,22,23,26,23,22,22,23,22)
                            assertEquals(key,sizes[d.dayNumber-1],p.size)
                            val at = p.size-13
                            assertEquals(key,"Oferecemos três Pais-Nossos à Santíssima Trindade para alcançar, por meio de São Benedito, a graça especial que pedimos nesta Novena.",p[at])
                            assertEquals(key,3,p.count{it==first[11]})
                            assertEquals(key,List(3){first[11]},p.subList(at+1,at+4))
                            listOf(written(at,"FFF"))
                        }
                        else -> error(key)
                    }
                    assertEquals(key,expected,novenaCountBlocks(c.id,lang,p))
                    val audio = novenaNarrationText(c.id,lang,raw)
                    if(edits.isEmpty()) assertEquals(key,raw,audio)
                    else assertEquals(key,p.flatMapIndexed{i,v->edits[i]?:listOf(v)},parts(audio))
                    val note = d.editorialNote.get(lang)
                    if(note.isNotBlank()) assertFalse(key,audio.contains(note))
                    val identity = novenaCounterIdentity(c.id,lang,d.dayNumber,raw,expected)
                    assertTrue(key,identities.add(identity))
                    val saved = listOf(identity)+expected.map{it.steps.size.toString()}
                    val full = expected.map{it.steps.size}.toIntArray()
                    assertArrayEquals(key,full,restoreNovenaCounts(saved,identity,expected))
                    assertNull(key,restoreNovenaCounts(saved,novenaCounterIdentity(c.id,lang,d.dayNumber+1,raw,expected),expected))
                    assertNull(key,restoreNovenaCounts(saved,novenaCounterIdentity("other",lang,d.dayNumber,raw,expected),expected))
                    assertNull(key,restoreNovenaCounts(saved,novenaCounterIdentity(c.id,lang,d.dayNumber,raw,emptyList()),expected))
                    assertNull(key,restoreNovenaCounts(saved+"0",identity,expected))
                    fun rejects(v:List<String>) {
                        assertTrue(key,novenaCountBlocks(c.id,lang,v).isEmpty())
                        val changed = v.joinToString("\n\n")
                        assertEquals(key,changed,novenaNarrationText(c.id,lang,changed))
                    }
                    rejects(p.toMutableList().apply{set(0,p[0]+"?")})
                    for((j,b) in expected.withIndex()) {
                        for(count in 0..b.steps.size) {
                            val values=saved.toMutableList().apply{set(j+1,count.toString())}
                            assertArrayEquals(key,expected.mapIndexed{i,v->if(i==j)count else v.steps.size}.toIntArray(),
                                restoreNovenaCounts(values,identity,expected))
                        }
                        for(bad in listOf("-1",(b.steps.size+1).toString(),"1.5"))
                            assertNull(key,restoreNovenaCounts(saved.toMutableList().apply{set(j+1,bad)},identity,expected))
                        rejects(p.toMutableList().apply{set(b.paragraph,p[b.paragraph]+"?")})
                        rejects(p.toMutableList().apply{add(b.paragraph,p[b.paragraph])})
                        rejects(p.toMutableList().apply{add(b.paragraph+1,formulas.getValue('H'))})
                        for(w in b.writtenParagraphs) rejects(p.toMutableList().apply{set(w,p[w]+"?")})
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
                println(listOf("LOT61_SEQUENCE",c.file,c.id,lang.code,9,kind).joinToString(","))
            }
        }
        assertEquals(171,total)
    }

    @Test fun reservedSharedQuantifierAndIdentityDoNotBecomeRituals() {
        for((id,lang) in listOf(
            "novena-a-san-juan-bosco" to es,
            "novena-a-san-ignacio-de-loyola" to es,
            "novena-a-san-juan-de-la-cruz" to es
        )) for(d in catalog.preload(id).days) {
            val raw=d.prayer.get(lang)
            assertTrue(novenaCountBlocks(id,lang,parts(raw)).isEmpty())
            assertEquals(raw,novenaNarrationText(id,lang,raw))
        }
    }
}
