package com.example

import com.example.data.repository.NovenaCatalog
import org.junit.Assert.*
import org.junit.Test

// Exact former-family expectations; current bodies are covered separately.
class NovenaPhase3Lot07Test {
    private val catalog = historicalR2Catalog(javaClass.classLoader!!)

    @Test fun gracesRetainsTwoWitnessedFormsAndAllNinePortugueseMeditations() {
        val n = catalog.preload("novena-a-nuestra-senora-de-las-gracias")
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        assertEquals(1, n.days.map { it.prayer.es }.distinct().size)
        assertEquals(1, n.days.map { it.prayer.en }.distinct().size)
        assertEquals(9, n.days.map { it.prayer.pt }.distinct().size)
        assertTrue(n.days[1].prayer.pt.contains("seria ultrajado, a cruz escarnecida"))
        assertTrue(n.days[4].prayer.pt.contains("no-las alcançará"))
        assertTrue(n.days[6].prayer.pt.contains("Rainha excelsa, Imaculada Senhora"))
        assertTrue(n.days[7].prayer.pt.contains("abrasem meu coração com vivos sentimentos"))
        n.days.forEach { d ->
            assertEquals(d.prayer, d.meditation)
            assertEquals(3, d.prayer.es.split("\n\n").count { it == "Dios te salve, María." })
            assertEquals(3, d.prayer.en.split("\n\n").count { it == "Hail Mary" })
            assertTrue(d.prayer.pt.contains("Rezar três Ave-Marias."))
            assertTrue(d.prayer.pt.contains("(mencione o pedido aqui…)"))
        }
        assertTrue(n.days[0].editorialNote.es.contains("no posee omnipotencia divina"))
        assertTrue(n.days[0].editorialNote.pt.contains("Filhas da Caridade"))
        assertTrue(n.days[5].editorialNote.pt.contains("não garantia de segurança física"))
    }

    @Test fun perpetualHelpPreservesExcelsiorAndDoesNotInventDailyTexts() {
        val n = catalog.preload("novena-a-nuestra-senora-del-perpetuo-socorro")
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        assertEquals(1, n.days.map { it.prayer.es }.distinct().size)
        assertEquals(1, n.days.map { it.prayer.en }.distinct().size)
        assertEquals(8, n.days.map { it.prayer.pt }.distinct().size)
        val common = n.days[3].prayer.pt
        assertEquals(common, n.days[7].prayer.pt)
        val commonBlocks = common.split("\n\n")
        for (d in n.days) {
            val p = d.prayer.pt
            assertEquals(d.prayer, d.meditation)
            assertFalse(p.contains("confia.,") || p.contains("pecadores;,") || p.contains(",,"))
            assertFalse(p.contains("aVós") || p.contains("dos vossas filhos"))
            assertTrue(p.contains("penhor de minha salvação eterna."))
            assertTrue(p.contains("novos sócios-missionários"))
            assertTrue(p.contains("Pai Nosso 1x"))
            assertTrue(p.contains("Ave Maria 3x"))
            assertTrue(p.contains("ORAÇÃO PELA FAMÍLIA EXCELSIOR"))
            val blocks = p.split("\n\n")
            val extra = blocks.filterNot { it in commonBlocks }
            if (d.dayNumber == 4 || d.dayNumber == 8) assertTrue(extra.isEmpty())
            else assertEquals(1, extra.size)
        }
        assertTrue(n.days.last().prayer.pt.contains("Alcançai para mim"))
        assertTrue(n.days[0].editorialNote.pt.contains("não reprodução integral"))
        assertTrue(n.days[0].editorialNote.pt.contains("D4/D8"))
        assertTrue(n.days[3].editorialNote.en.contains("No unsupported daily prayer"))
        assertTrue(n.days[0].editorialSourceUrl.orEmpty().contains("fundacaodomavelar.com.br"))
    }

    @Test fun judeRestoresBothPetitionsBeforeIntentionWithoutChangingTheLongForm() {
        val n = catalog.preload("novena-a-san-judas-tadeo")
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        assertEquals(1, n.days.map { it.prayer.es }.distinct().size)
        assertEquals(1, n.days.map { it.prayer.en }.distinct().size)
        assertEquals(1, n.days.map { it.prayer.pt }.distinct().size)
        for (d in n.days) {
            assertEquals(d.prayer, d.meditation)
            val en = d.prayer.en
            val pt = d.prayer.pt
            assertTrue(en.contains("Make use, I implore you, of that special privilege"))
            assertTrue(pt.contains("Fazei uso, eu vos suplico, desse privilégio especial"))
            assertTrue(en.indexOf("Come to my aid in this great need") in 0 until en.indexOf("(mention request here…)"))
            assertTrue(pt.indexOf("Vinde em meu auxílio nesta grande necessidade") in 0 until pt.indexOf("(mencione o pedido aqui…)"))
            assertEquals(1, en.split("\n\n").count { it == "(mention request here…)" })
            assertEquals(1, pt.split("\n\n").count { it == "(mencione o pedido aqui…)" })
            assertTrue(en.contains("Our Father\n\nHail Mary\n\nGlory Be"))
            assertTrue(pt.contains("(Pai-Nosso, Ave-Maria)"))
            assertTrue(d.prayer.es.contains("Oración Final"))
        }
        assertTrue(n.days[0].editorialNote.en.contains("1929"))
        assertTrue(n.days[0].editorialNote.en.contains("guarantees neither a result nor a deadline"))
    }
}
