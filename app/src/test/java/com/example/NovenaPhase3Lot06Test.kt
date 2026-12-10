package com.example

import com.example.data.repository.NovenaCatalog
import org.junit.Assert.*
import org.junit.Test

class NovenaPhase3Lot06Test {
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }

    @Test fun charitySpanishIntentionFollowsTheDailyPrayerAndRubric() {
        val n = catalog.preload("novena-a-la-virgen-de-la-caridad-de-cobre")
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        assertEquals(9, n.days.map { it.prayer.es }.distinct().size)
        n.days.forEach { d ->
            val p = d.prayer.es
            assertTrue(p.contains("intercedáis por mí ante"))
            assertTrue(p.contains("Madre de las vírgenes"))
            assertFalse(p.contains("de tí") || p.contains("a tí"))
            val rubric = p.indexOf("Pídase el favor que se desea conseguir.")
            val intention = p.indexOf("(menciona tu petición aquí…)")
            val closing = p.indexOf("Oración final para recitar todos los días:\n\nOh,")
            assertTrue(rubric >= 0 && intention > rubric && closing > intention)
            assertEquals(1, Regex("menciona tu petición aquí").findAll(p).count())
            assertEquals(d.prayer, d.meditation)
        }
    }

    @Test fun rosaryCommonEnglishPrayersUseCorrectPronounsWithoutChangingWeekdayRubrics() {
        val n = catalog.preload("novena-a-la-virgen-del-rosario")
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        n.days.forEach { d ->
            val p = d.prayer.en
            assertTrue(p.contains("Thy will be done"))
            assertTrue(p.contains("fruit of thy womb"))
            assertTrue(p.contains("Thy mercy"))
            assertFalse(p.contains("They will be done") || p.contains("fruit of they womb") || p.contains("They mercy"))
            assertTrue(p.contains("Monday, Saturday: Joyful mysteries"))
            assertTrue(p.contains("Thursday: Luminous mysteries"))
            assertTrue(p.contains("Repeat for decades 2 through 5."))
            assertEquals(d.prayer, d.meditation)
        }
    }

    @Test fun evangelistAndCatherineRetainTheMeaningConfirmedByTheirWitnesses() {
        val john = catalog.preload("novena-a-san-juan-apostol")
        val catherine = catalog.preload("novena-a-santa-catalina-de-siena")
        assertTrue(john.days.first().editorialNote.en.contains("1910"))
        assertTrue(catherine.days.first().editorialNote.en.contains("Norwood"))
        john.days.forEach { d ->
            assertTrue(d.prayer.en.contains("earthly affections"))
            assertFalse(d.prayer.en.contains("earthly afflictions"))
            assertEquals(d.prayer, d.meditation)
        }
        catherine.days.forEach { d ->
            assertTrue(d.prayer.en.contains("dark night of our times"))
            assertFalse(d.prayer.en.contains("dark night of your times"))
            assertEquals(d.prayer, d.meditation)
        }
    }

    @Test fun scholasticaAndMonicaHaveCorrectRegistersAndNoLostDailyIntercessions() {
        val scholastica = catalog.preload("novena-a-santa-escolastica")
        val monica = catalog.preload("novena-a-santa-monica")
        scholastica.days.forEach { d ->
            assertTrue(d.prayer.en.contains("Thou didst cause"))
            assertTrue(d.prayer.en.contains("Thou didst robe"))
            assertFalse(d.prayer.en.contains('\uFEFF'))
            assertEquals(3, Regex("R. Hear us, O Lord.", RegexOption.LITERAL).findAll(d.prayer.en).count())
            assertEquals(d.prayer, d.meditation)
        }
        assertEquals(9, monica.days.map { it.prayer.en }.distinct().size)
        assertEquals(9, monica.days.map { it.prayer.es }.distinct().size)
        monica.days.forEach { d ->
            assertTrue(d.prayer.en.contains("perseveringly pursued"))
            assertTrue(d.prayer.es.contains("buscaste con perseverancia"))
            assertFalse(d.prayer.en.contains("perserveringly"))
            assertEquals(d.prayer, d.meditation)
        }
    }

    @Test fun helenaRestoredOpeningPrecedesTheTreasureInEveryLanguage() {
        val n = catalog.preload("novena-a-santa-elena")
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        n.days.forEach { d ->
            val texts = listOf(d.prayer.es, d.prayer.en, d.prayer.pt)
            val first = listOf("Santa Elena, que al abrir", "Saint Helena, who upon opening", "Santa Helena, que abristes")
            val second = listOf("Tú encontraste el tesoro", "You found the treasure", "Encontrastes o tesouro")
            texts.indices.forEach { i ->
                assertTrue(texts[i].indexOf(first[i]) in 0 until texts[i].indexOf(second[i]))
                assertEquals(1, Regex(Regex.escape(first[i])).findAll(texts[i]).count())
            }
            assertEquals(d.prayer, d.meditation)
        }
        assertTrue(n.days.first().editorialNote.en.contains("English text already in Catholic1"))
    }
}
