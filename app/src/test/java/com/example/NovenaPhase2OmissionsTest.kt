package com.example

import com.example.data.repository.NovenaCatalog
import org.junit.Assert.*
import org.junit.Test

class NovenaPhase2OmissionsTest {
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }

    @Test fun cabriniClosingInvocationCompletesTheDependentClause() {
        val n = catalog.preload("novena-a-santa-francisca-javier-cabrini")
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        n.days.forEach { d ->
            assertTrue(d.prayer.es.contains("intercede por nosotros para que se nos conceda el favor"))
            assertTrue(d.prayer.en.contains("intercede for us that the favor we now ask may be granted."))
            assertTrue(d.prayer.pt.contains("intercedei por nós para que nos seja concedida a graça"))
            assertEquals(d.prayer, d.meditation)
        }
    }

    @Test fun elizabethAndJulianaIntercessionsPrecedeTheExistingIntention() {
        val cases = listOf(
            "novena-a-santa-isabel-de-la-trinidad" to listOf("intercede ante Él", "intercede with Him", "intercedei junto dele"),
            "novena-a-santa-juliana-falconieri" to listOf("Intercede por mí ante el trono", "Intercede for me before the throne", "Intercedei por mim diante do trono")
        )
        val markers = listOf("(menciona tu petición aquí…)", "(mention request here…)", "(mencione o pedido aqui…)")
        cases.forEach { (id, anchors) ->
            val n = catalog.preload(id)
            assertEquals((1..9).toList(), n.days.map { it.dayNumber })
            n.days.forEach { d ->
                val texts = listOf(d.prayer.es, d.prayer.en, d.prayer.pt)
                texts.indices.forEach { i ->
                    assertTrue(texts[i].indexOf(anchors[i]) in 0 until texts[i].indexOf(markers[i]))
                    assertEquals(1, Regex(Regex.escape(markers[i])).findAll(texts[i]).count())
                }
                assertEquals(d.prayer, d.meditation)
            }
        }
    }

    @Test fun jamesRetainsTwoFamiliesAndRestoresEachMissingPetition() {
        val n = catalog.preload("novena-al-apostol-santiago-el-mayor")
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        n.days.forEach { d ->
            assertTrue(d.prayer.es.indexOf("Interceded por mí ante el Todopoderoso") in 0 until d.prayer.es.indexOf("Dios suplicámoste"))
            assertTrue(d.prayer.en.contains("Intercede for me also in this petition (mention request here…)\n\nAmen.\n\nOur Father"))
            assertTrue(d.prayer.pt.contains("Intercedei também por mim neste pedido (mencione o pedido aqui…)\n\nAmém.\n\nPai-Nosso."))
            assertEquals(1, Regex("menciona tu petición aquí").findAll(d.prayer.es).count())
            assertEquals(1, Regex("mention request here").findAll(d.prayer.en).count())
            assertEquals(1, Regex("mencione o pedido aqui").findAll(d.prayer.pt).count())
            assertEquals(d.prayer, d.meditation)
        }
        assertTrue(n.days.first().editorialNote.es.contains("forma abreviada"))
    }

    @Test fun historicalBorromeoIntercessionReturnsInAllThreeLanguages() {
        val n = catalog.preload("novena-a-san-carlos-borromeo")
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        n.days.forEach { d ->
            val texts = listOf(d.prayer.es, d.prayer.en, d.prayer.pt)
            val anchors = listOf("¡Oh gran prelado!", "O great Prelate!", "Ó grande prelado!")
            val intentions = listOf("menciona tu petición aquí", "mention request here", "mencione o pedido aqui")
            val following = listOf("Tú eres, oh gran San Carlos,", "You are, O great St. Charles,", "Vós sois, ó grande São Carlos,")
            texts.indices.forEach { i ->
                val p = texts[i]
                assertTrue(p.indexOf(anchors[i]) >= 0)
                assertTrue(p.indexOf(intentions[i]) > p.indexOf(anchors[i]))
                assertTrue(p.indexOf(following[i]) > p.indexOf(intentions[i]))
                assertEquals(1, Regex(intentions[i]).findAll(p).count())
            }
            assertEquals(d.prayer, d.meditation)
        }
        assertTrue(n.days.first().editorialNote.es.contains("1851"))
    }

    @Test fun louisOpeningAndLitanyResponsesAreReadableInAllLanguages() {
        val n = catalog.preload("novena-a-san-luis-rey-de-francia")
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        n.days.forEach { d ->
            assertTrue(d.prayer.es.indexOf("Oh santo rey San Luis") in 0 until d.prayer.es.indexOf("Alcánzame la gracia"))
            assertTrue(d.prayer.en.indexOf("O holy King St. Louis") in 0 until d.prayer.en.indexOf("Obtain for me the grace"))
            assertTrue(d.prayer.pt.indexOf("Ó santo rei São Luís") in 0 until d.prayer.pt.indexOf("Alcançai-me a graça"))
            assertTrue(d.prayer.es.contains("Santa Madre de Dios, ruega por nosotros."))
            assertTrue(d.prayer.en.contains("Holy Mother of God, pray for us."))
            assertTrue(d.prayer.pt.contains("Santa Mãe de Deus, rogai por nós."))
            assertFalse(d.prayer.es.contains('*') || d.prayer.en.contains('*'))
            assertEquals(d.prayer, d.meditation)
        }
    }

    @Test fun magdaleneLitanyHasItsVersicleBeforeItsResponse() {
        val n = catalog.preload("novena-a-santa-maria-magdalena")
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        n.days.forEach { d ->
            assertTrue(d.prayer.es.contains("V. Santa María Magdalena, intercede fervorosamente por nosotros ante tu divino Maestro.\n\nR. Para que compartamos tu felicidad"))
            assertTrue(d.prayer.en.contains("V. Saint Mary Magdalene, earnestly intercede for us with thy Divine Master,\n\nR. That we may share thy happiness"))
            assertTrue(d.prayer.pt.contains("V. Santa Maria Madalena, intercedei fervorosamente por nós junto do vosso divino Mestre.\n\nR. Para que participemos"))
            assertEquals(d.prayer, d.meditation)
        }
    }

    @Test fun albertMarianPetitionIsRestoredInAllNineEnglishDays() {
        val n = catalog.preload("novena-a-san-alberto-magno")
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        n.days.forEach { d ->
            val p = d.prayer.en
            val before = p.indexOf("come to our assistance")
            val restored = p.indexOf("We ask the Blessed Virgin Mary to intercede for us")
            val after = p.indexOf("May our knowledge")
            assertTrue(before >= 0 && restored > before && after > restored)
            assertEquals(1, Regex("mention request here").findAll(p).count())
            assertEquals(d.prayer, d.meditation)
        }
        assertTrue(n.days.first().editorialNote.en.contains("faithful translation"))
    }

    @Test fun claretIntercessionAndIntentionAreRestoredInAllNineEnglishDays() {
        val n = catalog.preload("novena-a-san-antonio-maria-claret")
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        n.days.forEach { d ->
            val p = d.prayer.en
            val before = p.indexOf("compassion for the sick and sinful")
            val restored = p.indexOf("I humbly ask you to intercede for me in my needs")
            val after = p.indexOf("and grant my prayer, if such be the will of God")
            assertTrue(before >= 0 && restored > before && after > restored)
            assertEquals(1, Regex("mention request here").findAll(p).count())
            assertEquals(d.prayer, d.meditation)
        }
        assertTrue(n.days.first().editorialNote.en.contains("faithful translation"))
    }
}
