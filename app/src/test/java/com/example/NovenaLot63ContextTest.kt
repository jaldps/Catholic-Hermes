package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.*
import org.junit.Assert.*
import org.junit.Test

class NovenaLot63ContextTest {
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
    private fun parts(text: String) = text.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)
    private val es = AppLanguage.ES
    private val en = AppLanguage.EN
    private val pt = AppLanguage.PT

    @Test fun mercyLocutionsRemainPrayerAndContextIsSeparate() {
        val n = catalog.preload("novena-a-la-divina-misericordia")
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        for (lang in AppLanguage.entries) {
            for (d in n.days) {
                val key = "$lang D${d.dayNumber}"
                val raw = d.prayer.get(lang)
                assertEquals(key, raw, d.meditation.get(lang))
                assertTrue(key, raw.isNotBlank())
                val note = d.editorialNote.get(lang)
                val required = d.dayNumber in setOf(1, 7, 8, 9)
                assertEquals(key, required, note.isNotBlank())
                assertEquals(key, required, d.requiresEditorialContext(lang))
                assertEquals(key, required, d.editorialSourceFor(lang)?.startsWith("https://www.vatican.va/") == true)
                val audio = novenaNarrationText(n.id, lang, raw)
                if (required) assertFalse(key, audio.contains(note))
                assertEquals(key, raw, audio)
                val first = parts(raw)[3]
                when (d.dayNumber) {
                    1 -> assertTrue(note.contains("67"))
                    7 -> {
                        assertTrue(note.contains("2091–2092"))
                        assertTrue(note.contains("2111"))
                        assertTrue(first.contains(when (lang) {
                            AppLanguage.ES -> "Ninguna de ellas ira al fuego del infierno"
                            AppLanguage.EN -> "Not one of them will go into the fire of hell"
                            AppLanguage.PT -> "Nenhuma delas irá para o fogo do inferno"
                        }, ignoreCase = true))
                    }
                    8 -> {
                        assertTrue(note.contains("1030–1032"))
                        assertTrue(note.contains("1471–1479"))
                        assertTrue(first.contains(when (lang) {
                            AppLanguage.ES -> "purgatorio"; AppLanguage.EN -> "Purgatory"; AppLanguage.PT -> "Purgatório"
                        }, ignoreCase = true))
                    }
                    9 -> assertTrue(note.contains("2091–2092"))
                }
            }
            println("LOT63_CONTEXT,002.json,${n.id},${lang.code},9,4,0")
        }
    }

    @Test fun dominicRetainsAllNineDaysAndCorrectsOnlyEnglishGrammar() {
        val n = catalog.preload("novena-a-santo-domingo")
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        for (lang in AppLanguage.entries) {
            for (d in n.days) {
                val raw = d.prayer.get(lang)
                val p = parts(raw)
                assertEquals(16, p.size)
                assertEquals(raw, d.meditation.get(lang))
                assertTrue(d.requiresEditorialContext(lang))
                val note = d.editorialNote.get(lang)
                assertTrue(note.contains("311–312"))
                assertTrue(d.editorialSourceFor(lang)!!.startsWith("https://www.vatican.va/"))
                assertFalse(novenaNarrationText(n.id,lang,raw).contains(note))
                assertEquals(raw, novenaNarrationText(n.id,lang,raw))
                if (lang == en) {
                    assertTrue(p[10].contains("Benefactor, to implore for me"))
                    assertTrue(p[12].contains("and wert most tenderly loved"))
                    assertFalse(raw.contains("Benefactor, implore for me"))
                    assertFalse(raw.contains("and were most tenderly loved"))
                }
            }
            println("LOT63_CONTEXT,199.json,${n.id},${lang.code},9,9,${if(lang==en)18 else 0}")
        }
    }

    @Test fun teresaSpanishContextDoesNotLeakIntoDistinctEnglishAndPortugueseRecensions() {
        val n = catalog.preload("novena-a-santa-teresa-de-avila")
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        for (lang in AppLanguage.entries) {
            for (d in n.days) {
                val raw = d.prayer.get(lang)
                val p = parts(raw)
                assertEquals(raw,d.meditation.get(lang))
                val required = lang == es && d.dayNumber in setOf(2,6)
                assertEquals(required,d.requiresEditorialContext(lang))
                assertEquals(required,d.editorialNote.get(lang).isNotBlank())
                assertEquals(required,d.editorialSourceFor(lang)!=null)
                val audio = novenaNarrationText(n.id,lang,raw)
                if (lang == es) {
                    if (d.dayNumber == 2) {
                        assertTrue(p[5].contains("por todas las criaturas"))
                        assertFalse(p[5].contains("por toda las criaturas"))
                        assertTrue(d.editorialNote.es.contains("1700–1706"))
                    }
                    if (d.dayNumber == 6) {
                        assertTrue(p[5].contains("Divina Santa Teresa de Jesús"))
                        assertTrue(p[5].contains("vuestra santa gracia"))
                        assertTrue(d.editorialNote.es.contains("956, 1996"))
                    }
                    if (d.dayNumber == 9) assertTrue(p[6].contains("pidáis por mí a vuestro esposo"))
                    assertTrue(raw.contains("Terminar con tres Padrenuestros, Avemarías y Glorias"))
                    assertTrue(novenaCountBlocks(n.id,lang,p).isEmpty())
                    assertEquals(raw,audio)
                } else {
                    val blocks = novenaCountBlocks(n.id,lang,p)
                    val labels = if(lang==en) listOf("Our Father","Hail Mary","Glory Be") else listOf("Pai-Nosso","Ave-Maria","Glória")
                    assertEquals(listOf(NovenaCountBlock(4,labels)),blocks)
                    val formulas = listOf(CommonPrayer.OUR_FATHER,CommonPrayer.HAIL_MARY,CommonPrayer.GLORY_BE)
                        .map { commonPrayerText(it,lang) }
                    assertEquals(p.take(4)+formulas+p.drop(5),parts(audio))
                }
                if(required) assertFalse(audio.contains(d.editorialNote.get(lang)))
            }
            println("LOT63_CONTEXT,192.json,${n.id},${lang.code},9,${if(lang==es)2 else 0},${if(lang==es)2 else 0}")
        }
    }
}
