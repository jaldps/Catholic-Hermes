package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.*
import org.junit.Assert.*
import org.junit.Test

// Exact former-family expectations; current bodies are covered separately.
class NovenaReviewedSequencesTest {
    private val catalog = historicalR2Catalog(javaClass.classLoader!!)
    private val all = AppLanguage.entries
    private val es = AppLanguage.ES
    private val en = AppLanguage.EN
    private val pt = AppLanguage.PT
    private fun parts(text: String) = text.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)
    private data class Case(val file: String, val id: String, val languages: List<AppLanguage>, val days: Int = 9,
        val kind: String = "written_guard")
    private val cases = listOf(
        Case("026.json", "novena-a-maria-reina", all, kind = "new_explicit"),
        Case("035.json", "novena-a-nuestra-senora-de-las-gracias", listOf(es,en), kind = "new_explicit"),
        Case("104.json", "novena-a-san-judas-tadeo", listOf(pt), kind = "new_explicit"),
        Case("053.json", "novena-a-san-antonio-de-padua", all),
        Case("113.json", "novena-a-san-martin-de-porres", all),
        Case("224.json", "novena-de-la-anunciacion", all),
        Case("228.json", "novena-de-la-milicia-angelica", all),
        Case("220.json", "novena-de-9-meses-de-la-anunciacion", all, 275, "new_explicit"),
        Case("277.json", "triduo-a-san-expedito", all, 3),
        Case("278.json", "novena-a-san-expedito-letanias", all),
        Case("147.json", "novena-a-santa-cecilia", listOf(en,pt), kind = "responses"),
        Case("216.json", "novena-al-santo-nombre-de-jesus", all, kind = "responses")
    )

    @Test fun allDaysPreserveExactSequencesAndRestoreOnlyCompatibleCounts() {
        var total = 0
        for (c in cases) {
            val n = catalog.preload(c.id)
            assertEquals(c.file, (1..c.days).toList(), n.days.map { it.dayNumber })
            for (lang in c.languages) {
                val names = when(lang) {
                    es -> listOf("Padre nuestro","Avemaría","Gloria")
                    en -> listOf("Our Father","Hail Mary","Glory Be")
                    else -> listOf("Pai-Nosso","Ave-Maria","Glória")
                }
                val nameMap = "FHG".toList().zip(names).toMap()
                val formulas = "FHG".toList().zip(listOf(CommonPrayer.OUR_FATHER, CommonPrayer.HAIL_MARY, CommonPrayer.GLORY_BE)
                    .map { commonPrayerText(it, lang) }).toMap()
                val identities = mutableSetOf<String>()
                for (d in n.days) {
                    val key = "${c.file} ${lang.code} D${d.dayNumber}"
                    val raw = d.prayer.get(lang)
                    val p = parts(raw)
                    if (c.file in listOf("277.json","278.json")) assertTrue(key, d.meditation.get(lang).isBlank())
                    else assertEquals(key, raw, d.meditation.get(lang))
                    val replacements = mutableMapOf<Int,List<String>>()
                    fun block(at: Int, codes: String, written: List<Int> = emptyList()): NovenaCountBlock =
                        NovenaCountBlock(at,codes.map { nameMap.getValue(it) },written)
                    fun expand(at: Int,codes: String): NovenaCountBlock {
                        replacements[at] = codes.map { formulas.getValue(it) }
                        return block(at,codes)
                    }
                    fun response(at: Int, first: Int, last: Int, instruction: String, phrase: String, prior: Boolean): NovenaCountBlock {
                        assertTrue(key,p[at].endsWith(instruction))
                        val anchor = p[at].removeSuffix(instruction)
                        if (prior) { assertEquals(key,phrase,anchor); replacements[at] = listOf(anchor) }
                        for (i in first..last) replacements[i] = listOf(if(i==at) anchor else p[i],phrase)
                        return NovenaCountBlock(at,List(last-first+1){phrase})
                    }
                    val expected = when(c.file) {
                        "026.json" -> {
                            assertEquals(key,48,p.size)
                            assertEquals(key,when(lang){es->"Gloria al Padre…";en->"Glory to the Father…";else->"Glória ao Pai…"},p[3])
                            listOf(expand(3,"G"),expand(5,"H"),expand(7,"H"),expand(9,"H"))
                        }
                        "035.json" -> {
                            assertEquals(key,23,p.size)
                            listOf(3,5,7).map { at ->
                                assertEquals(key,if(lang==es)"Dios te salve, María." else "Hail Mary",p[at])
                                expand(at,"H")
                            }
                        }
                        "104.json" -> {
                            assertEquals(key,17,p.size);assertEquals(key,"(Pai-Nosso, Ave-Maria)",p[14])
                            listOf(expand(14,"FH"))
                        }
                        "053.json" -> {
                            assertEquals(key,if(lang==pt)95 else 29,p.size)
                            // Preserve the short local doxology and all four responsory refrains.
                            val refrain = if(lang==pt) p.subList(16,20) else listOf(p[13])
                            assertEquals(key,4,p.windowed(refrain.size).count{it==refrain})
                            listOf(block(5,"FHG",listOf(6,7,8)))
                        }
                        "113.json" -> {
                            val size = if(d.dayNumber in listOf(2,6))17 else 15
                            assertEquals(key,size,p.size)
                            assertEquals(key,3,p.count{it==p[size-6]})
                            listOf(block(size-8,"FHHHG",(size-7..size-3).toList()))
                        }
                        "224.json" -> {
                            assertEquals(key,45,p.size)
                            val ave = p.subList(15,22)
                            assertEquals(key,3,p.windowed(7).count{it==ave})
                            listOf(14,23,32).map{block(it,"H",listOf(it+7))}
                        }
                        "228.json" -> {
                            assertEquals(key,45,p.size);assertEquals(key,15,p.count{it==p[14]})
                            (13..41 step 2).map { block(it,"H",listOf(it+1)) }
                        }
                        "220.json" -> {
                            assertEquals(key,42,p.size)
                            assertEquals(key,3,p.count{it==p[9]})
                            assertEquals(key,3,p.windowed(7).count{it==p.subList(2,9)})
                            assertEquals(key,when(lang){es->"Dios te salve, María…";en->"Hail Mary…";else->"Ave-Maria…"},p[38])
                            listOf(expand(38,"H"))
                        }
                        "277.json" -> { assertEquals(key,7,p.size); listOf(block(0,"FHG",listOf(2,4,6))) }
                        "278.json" -> { assertEquals(key,8,p.size); listOf(block(1,"FHG",listOf(3,5,7))) }
                        "147.json" -> {
                            assertEquals(key,33,p.size)
                            val phrase = if(lang==en)"Pray for us." else "rogai por nós."
                            val instruction = if(lang==en)" (repeat “pray for us” after each line)" else " (repita “rogai por nós” depois de cada invocação)"
                            listOf(response(9,10,24,instruction,phrase,true))
                        }
                        "216.json" -> {
                            assertEquals(key,101,p.size)
                            val first = when(lang){
                                es -> " (después de cada invocación se responde: ten piedad de nosotros)." to "Ten piedad de nosotros."
                                en -> " (repeat, have mercy on us after each line)." to "Have mercy on us."
                                else -> " (repita “tende piedade de nós” após cada linha)." to "Tende piedade de nós."
                            }
                            val second = when(lang){
                                es -> " (después de cada invocación se responde: líbranos, Jesús)." to "Líbranos, Jesús."
                                en -> " (repeat deliver us, O Jesus, after each line)" to "Deliver us, O Jesus."
                                else -> " (repita “livrai-nos, Jesus” após cada linha)." to "Livrai-nos, Jesus."
                            }
                            listOf(response(27,27,62,first.first,first.second,false),response(67,67,85,second.first,second.second,false))
                        }
                        else -> error(key)
                    }
                    assertEquals(key,expected,novenaCountBlocks(c.id,lang,p))
                    val audio = novenaNarrationText(c.id,lang,raw)
                    if(replacements.isEmpty()) assertEquals(key,raw,audio)
                    else assertEquals(key,p.flatMapIndexed { i,v -> replacements[i] ?: listOf(v) },parts(audio))
                    val note = d.editorialNote.get(lang)
                    if(note.isNotBlank()) assertFalse(key,audio.contains(note))
                    val identity = novenaCounterIdentity(c.id,lang,d.dayNumber,raw,expected)
                    assertTrue(key,identities.add(identity))
                    val saved = listOf(identity) + expected.map{it.steps.size.toString()}
                    assertArrayEquals(key,expected.map{it.steps.size}.toIntArray(),restoreNovenaCounts(saved,identity,expected))
                    assertNull(key,restoreNovenaCounts(saved,novenaCounterIdentity(c.id,lang,d.dayNumber+1,raw,expected),expected))
                    assertNull(key,restoreNovenaCounts(saved,novenaCounterIdentity("other",lang,d.dayNumber,raw,expected),expected))
                    assertNull(key,restoreNovenaCounts(saved,novenaCounterIdentity(c.id,lang,d.dayNumber,raw,emptyList()),expected))
                    assertNull(key,restoreNovenaCounts(saved+"0",identity,expected))
                    fun rejects(v: List<String>) {
                        assertTrue(key,novenaCountBlocks(c.id,lang,v).isEmpty())
                        val text = v.joinToString("\n\n")
                        assertEquals(key,text,novenaNarrationText(c.id,lang,text))
                    }
                    rejects(p.toMutableList().apply{set(0,p[0]+"?")})
                    for((j,b) in expected.withIndex()){
                        for(count in 0..b.steps.size){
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
                    for(other in all.filter{it!=lang}){
                        assertTrue(key,novenaCountBlocks(c.id,other,p).isEmpty())
                        assertEquals(key,raw,novenaNarrationText(c.id,other,raw))
                        assertNull(key,restoreNovenaCounts(saved,novenaCounterIdentity(c.id,other,d.dayNumber,raw,expected),expected))
                    }
                    assertTrue(key,novenaCountBlocks("unreviewed",lang,p).isEmpty())
                    total++
                }
                println(listOf("REVIEWED_SEQUENCE",c.file,c.id,lang.code,c.days,c.kind).joinToString(","))
            }
        }
        assertEquals(1068,total)
    }
}
