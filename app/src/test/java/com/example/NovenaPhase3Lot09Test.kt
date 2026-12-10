package com.example

import com.example.data.repository.NovenaCatalog
import org.junit.Assert.*
import org.junit.Test

class NovenaPhase3Lot09Test {
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }

    @Test fun queenshipRestoresInvocationBeforeTheFirstOfThreeHailMarys() {
        val n = catalog.preload("novena-a-maria-reina")
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        for (d in n.days) {
            val es = d.prayer.es.split("\n\n")
            val en = d.prayer.en.split("\n\n")
            val pt = d.prayer.pt.split("\n\n")
            assertTrue(es[4].startsWith("Virgen María, nobilísima Reina del mundo"))
            assertTrue(en[4].startsWith("Virgin Mary, most noble Queen"))
            assertTrue(pt[4].startsWith("Virgem Maria, nobilíssima Rainha do mundo"))
            assertEquals("Dios te salve, María…", es[5])
            assertEquals("Ave-Maria…", pt[5])
            assertEquals(3, es.count { it == "Dios te salve, María…" })
            assertEquals(3, pt.count { it == "Ave-Maria…" })
            assertEquals(d.prayer, d.meditation)
        }
        assertTrue(n.days.first().editorialNote.en.contains("Christ alone is the Redeemer"))
    }

    @Test fun christopherUsesTheCommonHistoricalPreparatoryPrayerWithoutBorrowingBlaiseInvocations() {
        val n = catalog.preload("novena-a-san-cristobal")
        val blaise = catalog.preload("novena-a-san-blas")
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        for ((i, d) in n.days.withIndex()) {
            val es = d.prayer.es.split("\n\n")
            val en = d.prayer.en.split("\n\n")
            val pt = d.prayer.pt.split("\n\n")
            val other = blaise.days[i]
            assertEquals(other.prayer.es.split("\n\n").subList(2, 4), es.subList(2, 4))
            assertEquals(other.prayer.pt.split("\n\n").subList(2, 4), pt.subList(2, 4))
            assertEquals(other.prayer.en.split("\n\n").subList(2, 4)
                .map { it.replace("Thy", "Your").replace("Thee", "You") }, en.subList(2, 4))
            assertTrue(es[4].contains("San Cristóbal"))
            assertTrue(en[4].contains("St Christopher"))
            assertTrue(pt[4].contains("São Cristóvão"))
            assertFalse(d.prayer.es.contains("San Blas"))
            assertFalse(d.prayer.pt.contains("São Brás"))
            assertEquals("(mention request here…)", en[5])
            assertTrue(d.prayer.en.contains("Our Father\n\nHail Mary\n\nGlory Be"))
            assertEquals(d.prayer, d.meditation)
        }
        assertTrue(n.days.first().editorialNote.en.contains("1909"))
    }

    @Test fun infantOfPragueRestoresFirstSpanishPetitionAndRetainsAllThreeRequests() {
        val n = catalog.preload("novena-al-nino-jesus-de-praga")
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        assertEquals(9, n.days.map { it.prayer.pt }.distinct().size)
        for (d in n.days) {
            val es = d.prayer.es.split("\n\n")
            assertTrue(es[2].contains("Pedid y recibiréis, buscad y hallaréis, llamad y se os abrirá"))
            assertEquals("(menciona tu petición aquí…)", es[3])
            assertEquals(3, es.count { it == "(menciona tu petición aquí…)" })
            assertEquals(3, d.prayer.en.split("\n\n").count { it == "(mention request here…)" })
            assertEquals(d.prayer, d.meditation)
        }
        assertTrue(n.days.first().editorialNote.en.contains("not guaranteed prosperity"))
    }

    @Test fun lourdesRestoresCommonPrayersAndCorrectOrderWithoutReplacingTheNineDailyPrayers() {
        val n = catalog.preload("novena-a-nuestra-senora-de-lourdes")
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        assertEquals(9, n.days.map { it.prayer.es }.distinct().size)
        assertEquals(9, n.days.map { it.prayer.pt }.distinct().size)
        assertEquals(9, n.days.map { it.prayer.en }.distinct().size)
        for (d in n.days) {
            val es = d.prayer.es.split("\n\n")
            val pt = d.prayer.pt.split("\n\n")
            assertTrue(es[4].endsWith("Amén."))
            assertTrue(es[5].startsWith("Tres Avemarías y un Gloria."))
            assertEquals("(menciona tu petición aquí…)", es[6])
            assertEquals("Oración de Conclusión", es[7])
            assertTrue(es[8].contains("no despreciéis"))
            assertTrue(pt[4].endsWith("Amém."))
            assertTrue(pt[5].startsWith("Três Ave-Marias e um Glória."))
            assertEquals("(mencione o pedido aqui…)", pt[6])
            assertTrue(pt[7].startsWith("Ó Deus eterno e compassivo!"))
            assertTrue(pt[8].startsWith("Debaixo de vosso amparo"))
            assertFalse(d.prayer.pt.contains("meu trabalhos"))
            assertEquals(1, pt.count { it == "(mencione o pedido aqui…)" })
            assertEquals(d.prayer, d.meditation)
        }
        assertTrue(n.days.first().prayer.pt.contains("como majestosa Senhora"))
        assertTrue(n.days.first().editorialNote.en.contains("does not guarantee an outcome"))
    }
}
