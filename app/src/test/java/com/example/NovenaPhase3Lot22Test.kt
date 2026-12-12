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
class NovenaPhase3Lot22Test {
    private val catalog = historicalR2Catalog(javaClass.classLoader!!)
    private fun paragraphs(raw: String) = raw.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)
    private fun cycle(lang: AppLanguage) = listOf(CommonPrayer.OUR_FATHER, CommonPrayer.HAIL_MARY, CommonPrayer.GLORY_BE)
        .map { commonPrayerText(it, lang) }

    @Test fun writtenCyclesRespectWitnessedPositionsAndRejectChangedOrder() {
        val cases = listOf(
            Triple("novena-a-la-virgen-del-carmen", AppLanguage.EN, 10),
            Triple("novena-a-san-francisco-de-asis", AppLanguage.ES, 8),
            Triple("novena-a-san-francisco-de-asis", AppLanguage.PT, 28),
            Triple("novena-al-inmaculado-corazon-de-maria", AppLanguage.EN, 7)
        )
        for ((id, lang, first) in cases) {
            val n = catalog.preload(id)
            assertEquals((1..9).toList(), n.days.map { it.dayNumber })
            val copies = if (id == "novena-a-san-francisco-de-asis" && lang == AppLanguage.PT) 3 else 1
            val formulas = cycle(lang).flatMap { formula -> List(copies) { formula } }
            for (d in n.days) {
                val raw = d.prayer.get(lang)
                val p = paragraphs(raw)
                assertEquals(d.prayer, d.meditation)
                val block = novenaCountBlocks(id, lang, p).single()
                assertEquals((first until first + formulas.size).toList(), block.writtenParagraphs)
                assertEquals(formulas, block.writtenParagraphs.map { p[it] })
                assertTrue(cycle(lang).all { f -> p.count { it == f } == copies })
                assertEquals(raw, novenaNarrationText(id, lang, raw))
                assertTrue(novenaCountBlocks(id, lang, p + formulas.last()).isEmpty())
                val changed = p.toMutableList().apply {
                    this[first] = formulas[copies]
                    this[first + copies] = formulas[0]
                }
                assertTrue(novenaCountBlocks(id, lang, changed).isEmpty())
            }
        }
    }

    @Test fun fourPortugueseAvesSurroundTheProperPrayerNotTheIntention() {
        val n = catalog.preload("novena-al-inmaculado-corazon-de-maria")
        val ave = cycle(AppLanguage.PT)[1]
        val propers = mutableSetOf<String>()
        for (d in n.days) {
            val p = paragraphs(d.prayer.pt)
            val blocks = novenaCountBlocks(n.id, AppLanguage.PT, p)
            assertEquals(listOf(3, 1), blocks.map { it.steps.size })
            assertEquals(listOf(listOf(7, 8, 9), listOf(11)), blocks.map { it.writtenParagraphs })
            assertEquals(4, p.count { it == ave })
            assertEquals("(mencione o pedido aqui…)", p[3])
            assertEquals(1, p.count { it == p[3] })
            assertTrue(p[10].endsWith(" Amém."))
            propers.add(p[10])
            assertFalse(d.prayer.pt.contains("Três Ave-Marias."))
            assertFalse(d.prayer.pt.contains("Amém. Ave-Maria."))
            assertEquals(d.prayer.pt, novenaNarrationText(n.id, AppLanguage.PT, d.prayer.pt))
            assertTrue(novenaCountBlocks(n.id, AppLanguage.PT, p.filterIndexed { i, _ -> i != 11 }).isEmpty())
            val moved = p.toMutableList().apply { add(10, removeAt(11)) }
            assertTrue(novenaCountBlocks(n.id, AppLanguage.PT, moved).isEmpty())
            assertTrue(novenaCountBlocks(n.id, AppLanguage.PT, p + ave).isEmpty())
        }
        assertEquals(9, propers.size)
        assertTrue(n.days[3].editorialNote.pt.contains("Corredentora/Medianeira"))
    }

    @Test fun sacredHeartHistoricalEditionRestoresWitnessedCommonBlocksAndOneIntention() {
        val n = catalog.preload("novena-al-corazon-sagrado-de-jesus")
        val propers = mutableSetOf<String>()
        for (d in n.days) {
            val p = paragraphs(d.prayer.es)
            val block = novenaCountBlocks(n.id, AppLanguage.ES, p).single()
            assertEquals((8..13).toList(), block.writtenParagraphs)
            assertEquals(List(3) { listOf("Padre nuestro", "Avemaría") }.flatten(), block.steps)
            assertEquals(3, p.count { it.startsWith("Padre nuestro, que estás en el cielo,") })
            assertEquals(3, p.count { it.startsWith("Dios te salve, María, llena eres de gracia,") })
            assertEquals("(menciona tu petición aquí…)", p[17])
            assertTrue(p[20].startsWith("Antífona."))
            assertTrue(p[21].contains("R. Y hallaréis paz"))
            assertTrue(p[22].startsWith("Oración. Señor nuestro Jesucristo,"))
            propers.add(p[6])
            assertEquals(d.prayer.es, novenaNarrationText(n.id, AppLanguage.ES, d.prayer.es))
            assertTrue(novenaCountBlocks(n.id, AppLanguage.ES, p + p[8]).isEmpty())
            val moved = p.toMutableList().apply { this[8] = p[9]; this[9] = p[8] }
            assertTrue(novenaCountBlocks(n.id, AppLanguage.ES, moved).isEmpty())
            assertEquals(1, Regex("mention request here").findAll(d.prayer.en).count())
            assertTrue(d.editorialNote.es.contains("Verbo encarnado"))
        }
        assertEquals(9, propers.size)
    }

    @Test fun unresolvedIdentityAndModernOmissionAreNotPresentedAsRestored() {
        val benedict = catalog.preload("novena-a-san-benito-de-nursia")
        val therese = catalog.preload("novena-a-santa-teresita-del-nino-jesus")
        for (d in benedict.days) {
            assertTrue(d.editorialNote.pt.contains("São Benedito de Palermo"))
            assertTrue(d.editorialNote.pt.contains("faltam as nove próprias"))
            assertEquals(listOf(3,3), novenaCountBlocks(benedict.id, AppLanguage.PT, paragraphs(d.prayer.pt)).map { it.steps.size })
        }
        for (d in therese.days) assertTrue(d.editorialNote.en.contains("has not been restored"))
    }
}
