package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.*
import org.junit.Assert.*
import org.junit.Test

class NovenaExtendedReviewedBodiesTest {
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
    private fun parts(raw: String) = raw.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)
    private data class Case(val file: String, val id: String, val days: Int, val languages: List<AppLanguage>)
    private val all = AppLanguage.entries.toList()
    private val cases = listOf(
        Case("043.json", "novena-a-nuestra-senora-del-perpetuo-socorro", 9, all),
        Case("143.json", "novena-a-santa-brigida-de-suecia", 9, all),
        Case("210.json", "novena-al-corazon-sagrado-de-jesus", 9, listOf(AppLanguage.ES, AppLanguage.EN)),
        Case("222.json", "novena-de-alguinaldos", 9, listOf(AppLanguage.ES)),
        Case("226.json", "novena-de-la-cuaresma-de-san-miguel", 46, all),
        Case("235.json", "novena-de-navidad-de-san-andres", 26, all),
        Case("239.json", "novena-del-rosario-de-54-dias", 54, all),
        Case("240.json", "novena-del-santo-manto-de-san-jose", 30, all)
    )

    @Test fun allDaysOfEachReviewedEditionKeepTheirExactRitualAndRejectOtherBodies() {
        var ordinaryDays = 0
        var specialDays = 0
        for (c in cases) for (lang in c.languages) {
            val n = catalog.preload(c.id)
            assertEquals((1..c.days).toList(), n.days.map { it.dayNumber })
            val es = lang == AppLanguage.ES
            val pt = lang == AppLanguage.PT
            val names = when (lang) {
                AppLanguage.ES -> listOf("Padre nuestro", "Avemaría", "Gloria", "Invocación", "Oración", "Oración de Fátima")
                AppLanguage.EN -> listOf("Our Father", "Hail Mary", "Glory Be", "Invocation", "Prayer", "Fatima Prayer")
                AppLanguage.PT -> listOf("Pai-Nosso", "Ave-Maria", "Glória", "Invocação", "Oração", "Oração de Fátima")
            }
            val (fn, hn, gn, inv, prayer) = names
            val fatima = names[5]
            val f = commonPrayerText(CommonPrayer.OUR_FATHER, lang)
            val h = commonPrayerText(CommonPrayer.HAIL_MARY, lang)
            val g = commonPrayerText(CommonPrayer.GLORY_BE, lang)
            val identities = mutableSetOf<String>()
            for (day in n.days) {
                val key = c.file + " " + lang.code + " D" + day.dayNumber
                val raw = day.prayer.get(lang)
                val p = parts(raw)
                val med = if (c.file == "222.json" || c.file == "235.json" && pt) "" else raw
                assertEquals(key, med, day.meditation.get(lang))
                val edits = mutableMapOf<Int, List<String>>()
                val expected = mutableListOf<NovenaCountBlock>()
                fun add(at: Int, steps: List<String>, words: List<String>) {
                    expected += NovenaCountBlock(at, steps)
                    edits[at] = words
                }
                when (c.file) {
                    "043.json" -> {
                        assertEquals(key, if (pt) if (day.dayNumber in listOf(4,8)) 76 else 77 else 141, p.size)
                        if (pt) {
                            assertEquals(key, "Pai Nosso 1x", p[7])
                            assertEquals(key, "Ave Maria 3x", p[8])
                            add(7,listOf(fn),listOf(f))
                            add(8,List(3){hn},List(3){h})
                        } else {
                            assertEquals(key, if (es) "(Dios te salve, María, tres veces)" else "(Hail Mary three times)", p[138])
                            add(138,List(3){hn},List(3){h})
                        }
                    }
                    "143.json" -> {
                        assertEquals(key,65,p.size)
                        val label = when (lang) {
                            AppLanguage.ES -> "Padre nuestro. Dios te salve, María."
                            AppLanguage.EN -> "Our Father - Hail Mary"
                            AppLanguage.PT -> "Pai-Nosso. Ave-Maria."
                        }
                        val anchors = listOf(3,11,14,18,22,26,30,34,37,41,44,47,50,54,57)
                        assertEquals(key, anchors, p.indices.filter { p[it] == label })
                        anchors.forEach { add(it,listOf(fn,hn),listOf(f,h)) }
                    }
                    "210.json" -> if (es) {
                        assertEquals(key,22,p.size)
                        val localFather = "Padre nuestro, que estás en el cielo, santificado sea tu Nombre; venga a nosotros tu reino; hágase tu voluntad en la tierra como en el cielo. Danos hoy nuestro pan de cada día; perdona nuestras ofensas, como también nosotros perdonamos a los que nos ofenden; no nos dejes caer en la tentación, y líbranos del mal. Amén."
                        val localHail = "Dios te salve, María, llena eres de gracia, el Señor es contigo. Bendita tú eres entre todas las mujeres, y bendito es el fruto de tu vientre, Jesús. Santa María, Madre de Dios, ruega por nosotros, pecadores, ahora y en la hora de nuestra muerte. Amén."
                        assertEquals(key, List(3){listOf(localFather,localHail)}.flatten(), p.subList(8,14))
                        assertEquals(key,(8..13).toList(),p.indices.filter { p[it] in listOf(localFather,localHail) })
                        expected += NovenaCountBlock(7,List(3){listOf(fn,hn)}.flatten(),(8..13).toList())
                    } else {
                        assertEquals(key,19,p.size)
                        val anchors = listOf(4,8,12)
                        assertEquals(key,anchors,p.indices.filter { p[it].lines().map(String::trim)==listOf("Our Father","Hail Mary","Glory Be") })
                        anchors.forEach { add(it,listOf(fn,hn,gn),listOf(f,h,g)) }
                    }
                    "222.json" -> {
                        val size = when(day.dayNumber) {1 -> 26; 5 -> 28; else -> 27}
                        assertEquals(key,size,p.size)
                        val anchors = listOf(1,size-20,size-18)
                        val suffixes = listOf("(Se reza tres veces el Gloria Patri).","(Nueve veces el Avemaría).","(Padrenuestro, Avemaría y Gloria).")
                        val steps = listOf(List(3){gn},List(9){hn},listOf(fn,hn,gn))
                        val words = listOf(List(3){g},List(9){h},listOf(f,h,g))
                        for (j in anchors.indices) {
                            val at=anchors[j];val suffix="\n"+suffixes[j]
                            assertTrue(key,p[at].endsWith(suffix))
                            assertEquals(key,1,p.count { it.contains(suffixes[j]) })
                            add(at,steps[j],listOf(p[at].removeSuffix(suffix))+words[j])
                        }
                    }
                    "226.json" -> {
                        assertEquals(key,60,p.size)
                        val suffix=if(es || pt) " (3 veces)" else " (x3)"
                        val actualSuffix=if(pt) " (3 vezes)" else suffix
                        val local=p[4].removeSuffix(actualSuffix)
                        assertNotEquals(key,p[4],local)
                        add(4,List(3){inv},List(3){local})
                        val angels=when(lang){
                            AppLanguage.ES -> listOf("San Miguel,","San Gabriel,","San Rafael,","tu Ángel de la Guarda.")
                            AppLanguage.EN -> listOf("St Michael,","St Gabriel,","St Raphael","Your Guardian Angel")
                            AppLanguage.PT -> listOf("São Miguel,","São Gabriel,","São Rafael,","o seu Anjo da Guarda.")
                        }
                        assertEquals(key,angels,p.subList(45,49))
                        expected += NovenaCountBlock(48,angels.map { fn+" · "+it.trimEnd(',','.') })
                        for(i in 45..48) edits[i]=listOf(p[i],f)
                    }
                    "235.json" -> {
                        val at=if(pt) 4 else 5
                        assertEquals(key,if(pt) 5 else 8,p.size)
                        assertEquals(key, if(pt) "(Tradicionalmente, esta oração é rezada quinze vezes ao dia a partir de 30 de novembro, festa de Santo André.)"
                            else if(es) "(Ten en cuenta que, tradicionalmente, esta oración se repetía 15 veces al día durante el Adviento.)"
                            else "(Note that traditionally this prayer was repeated 15 times per day during Advent.)",p[at])
                        expected += NovenaCountBlock(at,List(15){prayer})
                        edits[2]=List(15){p.subList(2,at)}.flatten()
                        for(i in 3 until at) edits[i]=emptyList()
                    }
                    "239.json" -> {
                        assertEquals(key,41,p.size)
                        val localHail=p[10].lines().drop(1).joinToString("\n"){it.trim()}
                        val localFatima=when(lang){
                            AppLanguage.ES -> "Oh Jesús mío, perdona nuestros pecados, líbranos del fuego del infierno, lleva al cielo a todas las almas, especialmente a las más necesitadas de tu misericordia."
                            AppLanguage.EN -> "Oh my Jesus, forgive us our sins, save us from the fires of hell, and lead all souls to Heaven, especially those in most need of Thy mercy."
                            AppLanguage.PT -> "Ó meu Jesus, perdoai-nos, livrai-nos do fogo do inferno; levai as almas todas para o céu e socorrei principalmente as que mais precisarem."
                        }
                        assertTrue(key,localHail.contains("\n"))
                        add(10,List(3){hn},List(3){localHail})
                        for(at in listOf(14,17,20,23,26)){
                            assertEquals(key,localFatima,p[at].lines().last().trim())
                            add(at,listOf(fn)+List(10){hn}+listOf(gn,fatima),listOf(f)+List(10){localHail}+listOf(g,localFatima))
                        }
                    }
                    "240.json" -> {
                        assertEquals(key,145,p.size)
                        val anchors=listOf(3,20,24,33,40,44,48,81)
                        val label=when(lang){AppLanguage.ES -> "Gloria al Padre (3 veces).";AppLanguage.EN -> "Glory Be x3";AppLanguage.PT -> "Glória ao Pai (3 vezes)"}
                        assertEquals(key,anchors.drop(1),p.indices.filter { p[it]==label })
                        add(3,List(3){gn},listOf(p[3])+List(3){g})
                        anchors.drop(1).forEach{add(it,List(3){gn},List(3){g})}
                    }
                    else -> error("Unreviewed case")
                }
                val blocks=novenaCountBlocks(c.id,lang,p)
                assertEquals(key,expected,blocks)
                val audio=novenaNarrationText(c.id,lang,raw)
                if (c.file=="210.json" && es) assertEquals(key,raw,audio)
                else assertEquals(key,p.flatMapIndexed { i,v -> edits[i]?:listOf(v) },parts(audio))
                if(c.file=="239.json"){
                    val local=p[10].lines().drop(1).joinToString("\n"){it.trim()}
                    assertEquals(key,53,parts(audio).count{it==local})
                    assertEquals(key,1,parts(audio).count{it==p[9]})
                    assertEquals(key,1,parts(audio).count{it==p[11]})
                }
                val note=day.editorialNote.get(lang)
                if(note.isNotBlank()) assertFalse(key,audio.contains(note))
                val identity=novenaCounterIdentity(c.id,lang,day.dayNumber,raw,blocks)
                assertTrue(key,identities.add(identity))
                val saved=listOf(identity)+blocks.map{it.steps.size.toString()}
                assertArrayEquals(key,blocks.map{it.steps.size}.toIntArray(),restoreNovenaCounts(saved,identity,blocks))
                assertNull(key,restoreNovenaCounts(saved+"0",identity,blocks))
                assertNull(key,restoreNovenaCounts(saved,novenaCounterIdentity(c.id,lang,day.dayNumber+1,raw,blocks),blocks))
                assertNull(key,restoreNovenaCounts(saved,novenaCounterIdentity("other",lang,day.dayNumber,raw,blocks),blocks))
                assertNull(key,restoreNovenaCounts(saved,novenaCounterIdentity(c.id,lang,day.dayNumber,raw,blocks.dropLast(1)),blocks))
                for((j,block) in blocks.withIndex()){
                    for(count in 0..block.steps.size){
                        val values=saved.toMutableList().apply{set(j+1,count.toString())}
                        val restored=restoreNovenaCounts(values,identity,blocks)
                        assertArrayEquals(key,blocks.mapIndexed { i,b -> if(i==j) count else b.steps.size }.toIntArray(),restored)
                    }
                    for(bad in listOf("-1",(block.steps.size+1).toString(),"1.5"))
                        assertNull(key,restoreNovenaCounts(saved.toMutableList().apply{set(j+1,bad)},identity,blocks))
                }
                val at=blocks.first().paragraph
                val variants=listOf(
                    p.toMutableList().apply{set(0,p[0]+"?")},
                    p.toMutableList().apply{set(at,p[at]+"?")},
                    p.toMutableList().apply{add(at,p[at])},
                    p.toMutableList().apply{removeAt(at);add(at-1,p[at])},
                    p.toMutableList().apply{add(at+1,h)},
                    p.toMutableList().apply{set(lastIndex,last()+"?")}
                )
                for(v in variants){
                    val changed=v.joinToString("\n\n")
                    assertTrue(key,novenaCountBlocks(c.id,lang,v).isEmpty())
                    assertEquals(key,changed,novenaNarrationText(c.id,lang,changed))
                }
                for(other in all.filter{it!=lang}){
                    assertTrue(key,novenaCountBlocks(c.id,other,p).isEmpty())
                    assertNull(key,restoreNovenaCounts(saved,novenaCounterIdentity(c.id,other,day.dayNumber,raw,blocks),blocks))
                }
                assertTrue(key,novenaCountBlocks("unreviewed",lang,p).isEmpty())
                if(c.days==9) ordinaryDays++ else specialDays++
            }
            println(listOf("EXTENDED_GUARD",c.file,c.id,lang.code,c.days.toString(),
                if(c.file=="210.json" && es) "written_guard" else "legacy_guard").joinToString(","))
        }
        assertEquals(81,ordinaryDays)
        assertEquals(468,specialDays)
    }
}
