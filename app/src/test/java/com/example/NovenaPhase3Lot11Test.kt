package com.example

import com.example.data.repository.NovenaCatalog
import org.junit.Assert.*
import org.junit.Test

// Exact former-family expectations; current bodies are covered separately.
class NovenaPhase3Lot11Test {
    private val catalog = historicalR2Catalog(javaClass.classLoader!!)

    @Test fun motherhoodPetitionIsRestoredInAllLanguages() {
        val n = catalog.preload("novena-a-nuestra-senora-de-la-leche")
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        for (d in n.days) {
            assertEquals(d.prayer, d.meditation)
            assertTrue(d.prayer.es.contains("pueda ser madre de otros hijos"))
            assertTrue(d.prayer.en.contains("I may become the mother of other children"))
            assertTrue(d.prayer.pt.contains("eu possa ser mãe de outros filhos"))
            assertTrue(d.prayer.en.indexOf("sacred privilege") < d.prayer.en.indexOf("I may become the mother"))
            assertEquals(2, d.prayer.en.split("(mention request here…)").size - 1)
        }
        assertTrue(n.days.first().editorialNote.en.contains("do not guarantee pregnancy"))
    }

    @Test fun germaineInvocationsAndSafeguards() {
        val n = catalog.preload("novena-a-santa-germana-cousin")
        assertEquals(9, n.days.size)
        for (d in n.days) {
            assertEquals(d.prayer, d.meditation)
            assertTrue(d.prayer.en.contains("O Saint Germaine, look down from Heaven"))
            assertTrue(d.prayer.en.contains("Intercede for children with disabilities and their parents."))
            assertTrue(d.prayer.es.contains("niños con discapacidad y sus padres"))
            assertTrue(d.prayer.pt.contains("crianças com deficiência e por seus pais"))
            assertTrue(d.prayer.en.indexOf("look down from Heaven") < d.prayer.en.indexOf("Help them"))
            assertTrue(d.prayer.en.indexOf("children with disabilities") < d.prayer.en.indexOf("(mention request here…)"))
        }
        assertTrue(n.days.first().editorialNote.en.contains("no child should endure abuse"))
    }

    @Test fun causeCreditsAreNotNarratedAsPrayer() {
        val sheen = catalog.preload("novena-al-beato-fulton-sheen")
        val mcgivney = catalog.preload("novena-al-beato-michael-mcgivney")
        for (n in listOf(sheen, mcgivney)) {
            assertEquals(9, n.days.size)
            for (d in n.days) {
                assertEquals(d.prayer, d.meditation)
                for (p in listOf(d.prayer.es, d.prayer.en, d.prayer.pt)) {
                    assertFalse(p.contains("IMPRIMATUR", ignoreCase = true))
                    assertFalse(p.contains("Jenky"))
                    assertFalse(p.contains("email"))
                    assertFalse(p.contains("Columbus Plaza"))
                }
            }
        }
        assertTrue(sheen.days.first().editorialNote.en.contains("Daniel R. Jenky"))
        assertTrue(mcgivney.days.first().editorialNote.en.contains("Father McGivney Guild"))
        assertTrue(mcgivney.days.first().editorialNote.en.contains("not required"))
        assertEquals(2, mcgivney.days.first().prayer.en.split("(mention request here…)").size - 1)
    }

    @Test fun proEnglishRepeatsTheActualOpeningOnlyInTheAttestedEdition() {
        val n = catalog.preload("novena-al-beato-miguel-pro")
        assertEquals(9, n.days.size)
        for (d in n.days) {
            assertEquals(d.prayer, d.meditation)
            val blocks = d.prayer.en.split("\n\n")
            assertEquals(2, blocks.count { it == blocks[2] })
            assertEquals(2, blocks.count { it == blocks[3] })
            assertEquals(2, blocks.count { it == "(mention request here…)" })
            assertFalse(d.prayer.en.contains("Pray the Introduction Prayer above."))
            assertEquals(1, d.prayer.es.split("(menciona tu petición aquí…)").size - 1)
            assertEquals(1, d.prayer.pt.split("(mencione o pedido aqui…)").size - 1)
        }
    }

    @Test fun josephPortugueseCorrectsReversedMeaning() {
        val n = catalog.preload("novena-a-san-jose")
        assertTrue(n.days[1].prayer.pt.contains("peço-vos, poderoso São José,"))
        assertTrue(n.days[1].prayer.pt.contains("Intercedei por nós junto a Jesus"))
        assertTrue(n.days[4].prayer.pt.contains("nunca deixe perder a menor gota"))
        assertFalse(n.days[4].prayer.pt.contains("nunca deixe de perder"))
        assertTrue(n.days[6].prayer.pt.contains("eu vos acompanhe na viagem"))
        assertTrue(n.days[4].editorialNote.pt.isNotBlank())
    }

    @Test fun incompleteApostlesEditionIsDisclosedWithoutInventedParagraphs() {
        val n = catalog.preload("novena-a-maria-reina-de-los-apostoles")
        assertEquals(9, n.days.size)
        assertTrue(n.days.first().editorialNote.en.contains("Abridged local edition"))
        assertTrue(n.days.first().editorialNote.en.contains("have not been imported"))
        assertEquals("https://catholicnovenaapp.com/novenas/mary-queen-of-the-apostles-novena/", n.days.first().editorialSourceUrl)
    }
}
