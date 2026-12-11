package com.example

import com.example.data.repository.NovenaCatalog
import org.junit.Assert.*
import org.junit.Test

/** Alternate editions have explicit identities; legitimate repeated prayers are not treated as omissions. */
class NovenaR2AlternativeTest {
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }

    @Test fun frassatiBrazilianEditionRetainsNineParticularsAndSaintInvocations() {
        val n = catalog.preload("novena-a-san-pier-giorgio-frassati")
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        assertEquals(9, n.days.map { it.prayer.es }.distinct().size)
        assertEquals(9, n.days.map { it.prayer.en }.distinct().size)
        assertEquals(9, n.days.map { it.prayer.pt }.distinct().size)
        val titles = listOf("San Pier Giorgio", "Saint Pier Giorgio", "São Pier Giorgio")
        val sections = listOf(listOf("Jesús dijo", "Pier Giorgio responde", "Oremos:"), listOf("Jesus said", "Pier Giorgio replies", "Let us pray:"), listOf("Jesus disse", "Pier Giorgio responde", "Oremos:"))
        n.days.forEach { d ->
            assertEquals(d.prayer, d.meditation)
            val texts = listOf(d.prayer.es, d.prayer.en, d.prayer.pt)
            texts.indices.forEach { i ->
                val p = texts[i]
                assertEquals(2, Regex(titles[i]).findAll(p).count())
                assertFalse(Regex("(?:Beato|Bienaventurado|Blessed|Bem-aventurado) Pier Giorgio").containsMatchIn(p))
                val headings = if (d.dayNumber == 9)
                    sections[i].take(2) + listOf("Oración:", "Prayer:", "Oração:")[i]
                else sections[i]
                val positions = headings.map { p.indexOf(it) }
                assertTrue(positions.all { it >= 0 } && positions.zipWithNext().all { it.first < it.second })
                assertFalse(p.contains("https://"))
            }
        }
        assertTrue(n.days.first().editorialNote.pt.contains("Novena ao Beato Pier Giorgio Frassati"))
        assertTrue(n.days.first().editorialNote.en.contains("7 September 2025"))
        assertEquals("https://www.piergiorgio.com.br/?p=167", n.days.first().editorialSourceUrl)
    }

    @Test fun vilariñoPortugueseVariantKeepsNineParticularsAndOrderedCommonPrayers() {
        val n = catalog.preload("novena-al-corazon-sagrado-de-jesus")
        assertTrue(n.title.pt.contains("1923"))
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        assertEquals(9, n.days.map { it.prayer.pt }.distinct().size)
        assertEquals(1, n.days.map { it.prayer.en }.distinct().size)
        n.days.forEach { d ->
            val p = d.prayer.pt
            assertEquals(d.prayer, d.meditation)
            val sections = listOf("Ato de contrição", "Oração para começar todos os dias", "Oração particular do dia", "Três Pais-Nossos", "Oração de todos os dias ao Pai eterno", "Oração final para todos os dias", "Antífona.")
            val positions = sections.map { p.indexOf(it) }
            assertTrue("Day ${d.dayNumber}: $positions", positions.all { it >= 0 } && positions.zipWithNext().all { it.first < it.second })
            assertEquals(3, Regex("Pai nosso que estais nos céus").findAll(p).count())
            assertEquals(3, Regex("Ave Maria, cheia de graça").findAll(p).count())
            assertEquals(1, Regex("mencione o pedido aqui").findAll(p).count())
            assertTrue(d.editorialNote.es.contains("Reposición parcial"))
            assertTrue(d.editorialNote.en.contains("National Centre for Padre Pio"))
        }
        assertTrue(n.days.first().editorialNote.pt.contains("Vilariño"))
        assertTrue(n.days[2].editorialNote.pt.contains("reticências"))
        assertTrue(n.days[2].prayer.pt.contains("se for para maior glória de Deus, vosso culto e bem da minha alma. Amém."))
        assertFalse(n.days[2].prayer.pt.contains("glória de Deus…"))
        assertTrue(n.days.all { it.editorialNote.pt.contains("Verbo") })
        assertTrue(n.days[6].editorialNote.pt.contains("não são uma citação bíblica"))
        assertTrue(n.days.first().editorialSourceUrl.orEmpty().startsWith("https://archive.org/"))
    }

    @Test fun boscoShortFormIsExplicitlyIdentifiedAndRetainsNineDays() {
        val n = catalog.preload("novena-a-san-juan-bosco")
        assertTrue(n.title.es.contains("breve"))
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        assertEquals(1, n.days.map { it.prayer.es }.distinct().size)
        assertEquals(1, n.days.map { it.prayer.en }.distinct().size)
        assertEquals(1, n.days.map { it.prayer.pt }.distinct().size)
        n.days.forEach { d ->
            assertEquals(d.prayer, d.meditation)
            assertTrue(d.prayer.es.contains("en mi necesidad de ayuda especial"))
            assertTrue(d.prayer.es.contains("María Auxiliadora"))
            assertEquals(1, Regex("menciona tu petición aquí").findAll(d.prayer.es).count())
        }
        assertTrue(n.days.first().editorialNote.es.contains("Distinta", ignoreCase = true))
        assertEquals("https://www.ewtn.com/catholicism/devotions/novena-in-honor-of-st-john-bosco-289", n.days.first().editorialSourceUrl)
        assertTrue(n.days.drop(1).all { it.editorialSourceUrl == null })
    }

    @Test fun cartayaPortugueseCyclePreservesNineParticularsAndPrescribedPrayers() {
        val n = catalog.preload("novena-a-san-sebastian")
        assertTrue(n.title.pt.contains("século XVIII"))
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        assertEquals(9, n.days.map { it.prayer.pt }.distinct().size)
        assertEquals(1, n.days.map { it.prayer.es }.distinct().size)
        assertEquals(1, n.days.map { it.prayer.en }.distinct().size)
        n.days.forEach { d ->
            val p = d.prayer.pt
            assertEquals(d.prayer, d.meditation)
            assertEquals(5, Regex("Pai nosso que estais nos céus").findAll(p).count())
            assertEquals(5, Regex("Ave Maria, cheia de graça").findAll(p).count())
            assertEquals(1, Regex("mencione o pedido aqui").findAll(p).count())
            val sections = listOf("Ato de contrição", "Oração para todos os dias", "Rezar-se-ão cinco", "Oração particular do dia", "Oração com que se hão de concluir")
            val positions = sections.map { p.indexOf(it) }
            assertTrue("Day ${d.dayNumber}: $positions", positions.all { it >= 0 } && positions.zipWithNext().all { it.first < it.second })
            assertFalse(p.contains("https://"))
            assertTrue(d.editorialNote.es.isNotBlank() && d.editorialNote.en.isNotBlank())
            assertTrue(d.editorialNoteBeforePrayer)
            if (d.editorialNote.pt.isNotBlank()) assertFalse(p.contains(d.editorialNote.pt))
        }
        assertTrue(n.days.first().editorialNote.pt.contains("Cartaya"))
        assertTrue(n.days.first().editorialSourceUrl.orEmpty().startsWith("https://idus.us.es/"))
        assertTrue(n.days.drop(1).all { it.editorialSourceUrl == null })
    }
}
