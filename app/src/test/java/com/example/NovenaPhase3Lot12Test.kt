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
class NovenaPhase3Lot12Test {
    private val catalog = historicalR2Catalog(javaClass.classLoader!!)
    private fun paragraphs(raw: String) = raw.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)

    @Test fun carmelSpanishHasThreeWrittenAvesAndCompleteSalveBeforePetition() {
        val n = catalog.preload("novena-a-la-virgen-del-carmen")
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        val daily = mutableSetOf<String>()
        for (day in n.days) {
            assertEquals(day.prayer, day.meditation)
            val raw = day.prayer.es
            val p = paragraphs(raw)
            val ave = commonPrayerText(CommonPrayer.HAIL_MARY, AppLanguage.ES)
            val block = novenaCountBlocks(n.id, AppLanguage.ES, p).single()
            assertEquals(List(3) { ave }, block.writtenParagraphs.map { p[it] })
            assertEquals(3, p.count { it == ave })
            val salve = p.indexOfFirst { it.startsWith("Dios te salve, Reina y Madre de misericordia") }
            assertTrue(salve > block.writtenParagraphs.last() + 1)
            assertTrue(p[salve].endsWith("¡Oh, clementísima, oh piadosa, oh dulce Virgen María!"))
            assertEquals("(menciona tu petición aquí…)", p[salve + 1])
            assertEquals(1, p.count { it == "(menciona tu petición aquí…)" })
            assertEquals("ORACIÓN FINAL PARA TODOS LOS DÍAS", p[salve + 2])
            assertFalse(raw.contains("Dios te Salve, Reina y Madre de misericordia, etc."))
            daily.add(p[salve - 1])
            assertEquals(raw, novenaNarrationText(n.id, AppLanguage.ES, raw))
        }
        assertEquals(9, daily.size)
        assertEquals(9, n.days.map { it.prayer.en }.distinct().size)
        assertEquals(1, n.days.map { it.prayer.pt }.distinct().size)
        assertTrue(n.days.first().editorialNote.pt.contains("PT continua abreviado"))
    }

    @Test fun padrePioShortAndChapletFormsKeepDistinctExactCycles() {
        val n = catalog.preload("novena-a-padre-pio")
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        for (day in n.days) for (language in AppLanguage.entries) {
            val raw = day.prayer.get(language)
            val p = paragraphs(raw)
            val blocks = novenaCountBlocks(n.id, language, p)
            assertEquals(day.prayer, day.meditation)
            val gl = commonPrayerText(CommonPrayer.GLORY_BE, language)
            assertEquals(3, p.count { it == gl })
            if (language == AppLanguage.PT) {
                val cycle = listOf(CommonPrayer.OUR_FATHER, CommonPrayer.HAIL_MARY, CommonPrayer.GLORY_BE)
                    .map { commonPrayerText(it, language) }
                assertEquals(3, blocks.size)
                for (block in blocks) {
                    assertEquals(cycle, block.writtenParagraphs.map { p[it] })
                    assertEquals("(mencione o pedido aqui…)", p[block.paragraph - 1])
                    assertEquals("Sagrado Coração de Jesus, eu confio e espero em Vós.", p[block.writtenParagraphs.last() + 1])
                }
                assertEquals(3, p.count { it == "(mencione o pedido aqui…)" })
                assertTrue(p[blocks.first().paragraph - 2].startsWith("Ó meu Jesus, que dissestes: «Pedi e recebereis"))
                val joseph = p.indexOfFirst { it.startsWith("São José, pai adotivo") }
                assertTrue(p[joseph + 1].startsWith("Salve, Rainha, Mãe de misericórdia"))
            } else {
                val block = blocks.single()
                assertEquals(List(3) { gl }, block.writtenParagraphs.map { p[it] })
                val invocation = if (language == AppLanguage.ES) "San Pío de Pietrelcina, ruega por nosotros."
                    else "St. Padre Pio, pray for us!"
                assertEquals(invocation, p[block.writtenParagraphs.last() + 1])
            }
            assertEquals(raw, novenaNarrationText(n.id, language, raw))
            val extra = p.toMutableList().apply {
                val i = blocks.last().writtenParagraphs.last()
                add(i + 1, this[i])
            }
            assertTrue(novenaCountBlocks(n.id, language, extra).isEmpty())
        }
        assertTrue(n.days.first().editorialNote.pt.contains("sem as outras oito"))
        assertEquals(1, n.days.map { it.prayer.pt }.distinct().size)
    }
}
