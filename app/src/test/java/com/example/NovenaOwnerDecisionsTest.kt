package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.CommonPrayer
import com.example.ui.screens.commonPrayerText
import com.example.ui.screens.novenaCountBlocks
import com.example.ui.screens.novenaNarrationText
import org.junit.Assert.*
import org.junit.Test

// Exact former-family expectations; current bodies are covered separately.
class NovenaOwnerDecisionsTest {
    private val catalog = historicalR2Catalog(javaClass.classLoader!!)
    private fun parts(s: String) = s.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)

    @Test fun atochaHasNineHistoricalProperDaysAndCommonClosingInTheRatifiedOrder() {
        val n = catalog.preload("novena-al-santo-nino-de-atocha")
        val headings = listOf(
            listOf("Oración común inicial", "Oración propia del día", "Oración común final", "Ofrecimiento mariano"),
            listOf("Common opening prayer", "Proper prayer for the day", "Common closing prayer", "Marian offering"),
            listOf("Oração comum inicial", "Oração própria do dia", "Oração comum final", "Oferecimento mariano")
        )
        val gloria = listOf("Gloria al Padre.", "Glory Be.", "Glória ao Pai.")
        val finalRubric = listOf("nueve Ave Marías", "nine Hail Marys", "nove Ave-Marias")
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        for ((i, l) in AppLanguage.entries.withIndex()) {
            assertEquals(9, n.days.map { it.prayer.get(l) }.distinct().size)
            for (d in n.days) {
                val raw = d.prayer.get(l)
                val p = parts(raw)
                val at = headings[i].map(p::indexOf)
                assertTrue(at.all { it >= 0 } && at.zipWithNext().all { it.first < it.second })
                assertEquals(1, p.count { it.contains(finalRubric[i]) && it.contains(when(l) {
                    AppLanguage.ES -> "ofrecimiento"
                    AppLanguage.EN -> "offering"
                    AppLanguage.PT -> "oferecimento"
                }) })
                assertEquals(if (d.dayNumber >= 3) 1 else 0, p.count { it == gloria[i] })
                assertEquals(raw, d.meditation.get(l))
                assertTrue(d.requiresEditorialContext(l))
                val audio = novenaNarrationText(n.id, l, raw)
                val blocks = novenaCountBlocks(n.id, l, p)
                if (d.dayNumber <= 2) {
                    assertEquals(raw, audio)
                    assertTrue(blocks.isEmpty())
                } else {
                    val anchor = p.indexOf(gloria[i])
                    assertEquals(anchor, blocks.single().paragraph)
                    assertEquals(1, blocks.single().steps.size)
                    val full = commonPrayerText(CommonPrayer.GLORY_BE, l)
                    assertEquals(p.mapIndexed { ix, text -> if (ix == anchor) full else text }, parts(audio))
                    val changed = p.toMutableList().apply { this[anchor] += "?" }
                    assertTrue(novenaCountBlocks(n.id, l, changed).isEmpty())
                    assertEquals(changed.joinToString("\n\n"), novenaNarrationText(n.id, l, changed.joinToString("\n\n")))
                }
            }
        }
        println("R2_OWNER,215,es/en/pt,27,historical_body")
    }

    @Test fun ratifiedGrammaticalCorrectionsKeepTheExistingLanguageStructure() {
        val augustine = catalog.preload("novena-a-san-agustin")
        for (d in augustine.days) {
            assertTrue(d.prayer.es.contains("las heridas del pasado para que las sanes."))
            assertTrue(d.prayer.pt.contains("as feridas do passado para que as cureis."))
            assertEquals(d.prayer,d.meditation)
        }
        val pentecost = catalog.preload("novena-al-espiritu-santo-pentecostes")
        for (d in pentecost.days) {
            assertTrue(d.prayer.es.contains("cosas terrenas"))
            assertTrue(d.prayer.es.contains("por tu don de Sabiduría"))
        }
        assertTrue(pentecost.days.first().prayer.en.contains("forgiveness of all sins"))
        val christmas = catalog.preload("novena-de-alguinaldos")
        assertTrue(christmas.days.first().prayer.en.contains("It was not because anything was lacking"))
        assertTrue(christmas.days.first().prayer.pt.contains("Não era porque"))
        for (d in christmas.days) {
            assertTrue(d.prayer.en.contains("Like sacred rain!"))
            assertFalse(d.prayer.en.contains("Like holy water!"))
            assertTrue(d.meditation.en.isBlank() && d.meditation.pt.isBlank())
        }
    }

    @Test fun altagraciaOffersWrittenCanticleWithoutCountingOrEmbeddingMusic() {
        val n = catalog.preload("novena-a-nuestra-senora-de-la-altagracia")
        for ((i,l) in AppLanguage.entries.withIndex()) for (d in n.days) {
            val raw=d.prayer.get(l)
            val p=parts(raw)
            val start=listOf("Proclama mi alma la grandeza del Señor","My soul doth magnify the Lord","A minha alma glorifica ao Senhor")[i]
            val end=listOf("Padre nuestro. Ave María.","Our Father. Hail Mary.","Pai-Nosso. Ave-Maria.")[i]
            assertEquals(1,p.count { it.startsWith(start) })
            assertEquals(end,p.last())
            assertTrue(novenaCountBlocks(n.id,l,p).isEmpty())
            assertEquals(raw,novenaNarrationText(n.id,l,raw))
            assertFalse(raw.contains("https://"))
            if(d.dayNumber==1) assertEquals("https://accueil.ch/phonotheque/schola-antienne-magnificat/",d.editorialSourceFor(l))
        }
    }

    @Test fun genevieveRestoresParishClauseInAllLanguagesWithoutChangingLitany() {
        val n=catalog.preload("novena-a-santa-genoveva")
        val phrases=listOf("por los corazones cristianos devotos","for the devoted Christian hearts","pelos corações cristãos devotos")
        for ((i,l) in AppLanguage.entries.withIndex()) for(d in n.days) {
            val raw=d.prayer.get(l)
            assertTrue(parts(raw)[2].contains(phrases[i]))
            assertEquals(raw,d.meditation.get(l))
            if(d.dayNumber==1) assertEquals("https://stgen.info/wp/prayer-to-saint-genevieve/",d.editorialSourceFor(l))
        }
    }
}
