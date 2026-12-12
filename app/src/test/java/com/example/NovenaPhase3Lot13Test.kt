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
class NovenaPhase3Lot13Test {
    private val catalog = historicalR2Catalog(javaClass.classLoader!!)
    private fun paragraphs(raw: String) = raw.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)

    @Test fun christKingAndChiaraUseOneCommonPrayerCycleInItsPlace() {
        for (id in listOf("novena-a-cristo-rey", "novena-a-la-beata-chiara-badano")) {
            val n = catalog.preload(id)
            for (day in n.days) for (language in AppLanguage.entries) {
                val raw = day.prayer.get(language)
                val p = paragraphs(raw)
                val block = novenaCountBlocks(id, language, p).single()
                assertEquals(3, block.steps.size)
                val cycle = CommonPrayer.entries.map { commonPrayerText(it, language) }.joinToString("\n\n")
                val audio = novenaNarrationText(id, language, raw)
                assertEquals(1, Regex(Regex.escape(cycle)).findAll(audio).count())
                val index = audio.indexOf(cycle)
                if (id == "novena-a-la-beata-chiara-badano") {
                    assertTrue(index > audio.indexOf(p[2]))
                    assertTrue(index < audio.indexOf(p[block.paragraph + 1]))
                    val marker = when (language) {
                        AppLanguage.ES -> "(menciona tu petición aquí…)"
                        AppLanguage.EN -> "(mention request here…)"
                        AppLanguage.PT -> "(mencione o pedido aqui…)"
                    }
                    assertEquals(if (day.dayNumber == 9) 2 else 1, p.count { it == marker })
                    if (day.dayNumber == 9) {
                        assertTrue(raw.contains(if (language == AppLanguage.EN) "Mt 28:19-20" else "Mt 28,19-20"))
                        if (language == AppLanguage.EN) assertTrue(raw.contains("so that they can accept"))
                    }
                }
                val duplicate = p.toMutableList().apply { add(block.paragraph + 1, commonPrayerText(CommonPrayer.OUR_FATHER, language)) }.joinToString("\n\n")
                assertEquals(duplicate, novenaNarrationText(id, language, duplicate))
            }
        }
    }

    @Test fun medalEnglishRemovesOnlyRedundantInstruction() {
        val n = catalog.preload("novena-a-la-medalla-milagrosa")
        for (day in n.days) {
            val raw = day.prayer.en
            assertFalse(raw.contains("Pray the Novena Prayer and Concluding Prayer"))
            assertFalse(raw.contains("our selves"))
            assertTrue(raw.contains("consecrate ourselves"))
            val blocks = novenaCountBlocks(n.id, AppLanguage.EN, paragraphs(raw))
            assertEquals(listOf(3, 3), blocks.map { it.steps.size })
            assertEquals(day.prayer, day.meditation)
        }
    }

    @Test fun antonyPortugueseLitanyIsCompleteEveryDay() {
        val n = catalog.preload("novena-a-san-antonio-de-padua")
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        for (day in n.days) {
            val p = paragraphs(day.prayer.pt)
            val start = p.indexOf("Ladainha") + 1
            val end = p.indexOf("Rogai por nós, Santo Antônio.")
            val litany = p.subList(start, end)
            assertEquals(48, litany.size)
            assertEquals(36, litany.count { it.endsWith(", rogai por nós.") })
            assertEquals(8, litany.count { it.endsWith("tende piedade de nós.") })
            assertEquals(3, litany.count { it.startsWith("Cordeiro de Deus, que tirais o pecado do mundo,") })
            assertEquals(4, p.count { it == "Recupera-se o perdido," })
            assertTrue(day.prayer.pt.contains("Glória ao Pai e ao Filho e ao Espírito Santo.\nComo era no princípio, agora e sempre, pelos séculos dos séculos.\nAmém."))
            assertTrue(p.contains("Glória ao Pai, e ao Filho e ao Espírito Santo."))
            assertEquals(day.prayer, day.meditation)
        }
    }

    @Test fun peaceDayFourRestoredFromHistoricalWitness() {
        val n = catalog.preload("novena-a-nuestra-senora-de-la-paz")
        assertNotEquals(n.days[3].prayer, n.days[4].prayer)
        for (language in AppLanguage.entries) {
            assertEquals(9, n.days.map { it.prayer.get(language) }.distinct().size)
            assertTrue(n.days[3].editorialNote.get(language).isNotBlank())
        }
        assertTrue(n.days[3].editorialNote.es.contains("1899"))
        assertTrue(n.days[3].editorialSourceUrl.orEmpty().startsWith("https://archive.org/"))
    }
}
