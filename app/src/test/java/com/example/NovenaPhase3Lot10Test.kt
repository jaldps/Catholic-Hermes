package com.example

import com.example.data.repository.NovenaCatalog
import org.junit.Assert.*
import org.junit.Test

class NovenaPhase3Lot10Test {
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }

    @Test fun avellinoRestoresThreeCyclesAndTheHistoricalVersicleDivision() {
        val n = catalog.preload("novena-a-san-andres-avelino")
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        for (d in n.days) {
            assertEquals(d.prayer, d.meditation)
            val es = d.prayer.es.split("\n\n")
            val en = d.prayer.en.split("\n\n")
            val pt = d.prayer.pt.split("\n\n")
            for ((blocks, cycle) in listOf(
                es to listOf("Padre nuestro.", "Dios te salve, María.", "Gloria al Padre."),
                en to listOf("Our Father", "Hail Mary", "Glory Be"),
                pt to listOf("Pai-Nosso.", "Ave-Maria.", "Glória ao Pai.")
            )) {
                for (prayer in cycle) assertEquals(3, blocks.count { it == prayer })
                for (start in listOf(3, 9, 15)) {
                    assertEquals(cycle, blocks.subList(start, start + 3))
                    assertTrue(blocks[start + 3].startsWith("V. "))
                    assertTrue(blocks[start + 4].startsWith("R. "))
                }
            }
            assertEquals(1, es.count { it == "(menciona tu petición aquí…)" })
            assertEquals(1, en.count { it == "(mention request here…)" })
            assertEquals(1, pt.count { it == "(mencione o pedido aqui…)" })
            assertEquals(3, en.count { it == "St Andrew," })
            assertTrue(d.prayer.en.contains("any fatal illness"))
            assertTrue(d.prayer.en.contains("R. From a sudden and unprovided death deliver us"))
        }
        assertTrue(n.days.first().editorialNote.en.contains("does not prescribe nine days"))
        assertTrue(n.days.first().editorialNote.en.contains("immediate emergency medical care"))
    }

    @Test fun josephRestoresSpecialPetitionAndCorrectCollectInSpanish() {
        val n = catalog.preload("novena-a-san-jose")
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        assertEquals(9, n.days.map { it.prayer.es }.distinct().size)
        for (d in n.days) {
            val es = d.prayer.es.split("\n\n")
            assertEquals(d.prayer, d.meditation)
            assertTrue(es[4].endsWith("Concédenos además la gracia especial que te pedimos cada uno en esta novena."))
            assertEquals("(menciona tu petición aquí…)", es[5])
            assertEquals(1, es.count { it == "(menciona tu petición aquí…)" })
            assertTrue(es[14].contains("al que veneramos como protector en la tierra"))
            assertTrue(es[14].contains("intercesor en los cielos"))
            assertFalse(es[14].contains("al veneremos"))
        }
        assertTrue(n.days.first().editorialNote.pt.contains("opiniões piedosas, não dogmas"))
        assertTrue(n.days[7].editorialNote.en.contains("Gospels do not recount his death"))
    }

    @Test fun patrickRecoversThreeHistoricalLinesAndRetainsTrinitarianRepetition() {
        val n = catalog.preload("novena-a-san-patricio")
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        assertEquals(8, n.days.map { it.prayer.es }.distinct().size)
        assertEquals(8, n.days.map { it.prayer.pt }.distinct().size)
        assertEquals(n.days[0].prayer.es, n.days[7].prayer.es)
        assertEquals(n.days[0].prayer.pt, n.days[7].prayer.pt)
        assertTrue(n.days[2].prayer.es.contains("predicciones de los profetas"))
        assertTrue(n.days[2].prayer.en.contains("In predictions of prophets"))
        assertTrue(n.days[2].prayer.pt.contains("predições dos profetas"))
        assertTrue(n.days[3].prayer.es.contains("resplandor de la luna"))
        assertTrue(n.days[3].prayer.en.contains("Radiance of the moon"))
        assertTrue(n.days[3].prayer.pt.contains("resplendor da lua"))
        assertTrue(n.days[6].prayer.es.contains("Cristo cuando me levanto"))
        assertTrue(n.days[6].prayer.en.contains("Christ when I arise"))
        assertTrue(n.days[6].prayer.pt.contains("Cristo quando me levanto"))
        assertTrue(n.days[4].prayer.en.contains("Alone or in a multitude."))
        assertFalse(n.days[4].prayer.en.contains("mulitude"))
        for (d in n.days) {
            assertEquals(d.prayer, d.meditation)
            assertEquals("(mention request here…)", d.prayer.en.split("\n\n")[5])
        }
        assertTrue(n.days[8].prayer.en.contains("thank you for your prayers"))
        assertTrue(n.days.first().editorialNote.en.contains("1911"))
        assertTrue(n.days[5].editorialNote.en.contains("not permission to harass"))
    }
}
