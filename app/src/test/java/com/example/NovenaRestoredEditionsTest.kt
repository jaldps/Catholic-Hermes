package com.example

import com.example.data.repository.NovenaCatalog
import org.junit.Assert.*
import org.junit.Test

class NovenaRestoredEditionsTest {
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
    private val ids = listOf("novena-a-san-antonio-de-padua", "novena-a-san-martin-de-porres", "novena-a-san-peregrino", "novena-a-santa-ana")

    @Test fun restoredCyclesHaveNineDistinctDaysInEveryLanguage() {
        ids.forEach { id ->
            val days = catalog.preload(id).days
            assertEquals(id, 9, days.size)
            listOf(days.map { it.prayer.es }, days.map { it.prayer.en }, days.map { it.prayer.pt }).forEach { texts ->
                assertTrue(id, texts.all { it.isNotBlank() })
                assertEquals(id, 9, texts.distinct().size)
            }
            assertTrue(id, days.all { it.prayer == it.meditation })
        }
    }

    @Test fun antonioRetainsTraditionalSections() {
        val days = catalog.preload(ids[0]).days
        assertTrue(days.all { d -> listOf("Acordaos", "Responsorio", "Letanía").all { d.prayer.es.contains(it) } })
        assertTrue(days.last().prayer.es.contains("porque ellos verán a Dios"))
        assertTrue(days.last().editorialNote.es.contains("Mt 5,9"))
    }

    @Test fun martinAndPeregrinoWriteOutThreeHailMarys() {
        ids.subList(1, 3).forEach { id ->
            catalog.preload(id).days.forEach { d ->
                assertEquals(id, 3, Regex("Dios te salve, María, llena eres de gracia").findAll(d.prayer.es).count())
                assertEquals(id, 3, Regex("Hail Mary, full of grace").findAll(d.prayer.en).count())
                assertEquals(id, 3, Regex("Ave Maria, cheia de graça").findAll(d.prayer.pt).count())
            }
        }
    }

    @Test fun peregrinoAndAnaIdentifyHistoricalForms() {
        val peregrino = catalog.preload(ids[2])
        assertTrue(peregrino.title.es.contains("1752"))
        val headings = listOf("DÍA PRIMERO", "DÍA SEGUNDO", "DÍA TERCERO", "DÍA CUARTO", "DÍA QUINTO", "DÍA SEXTO", "DÍA SÉPTIMO", "DÍA OCTAVO", "DÍA NOVENO")
        peregrino.days.forEachIndexed { i, d ->
            assertTrue("Missing historical day ${i + 1}", d.prayer.es.contains(headings[i]))
            assertTrue(d.prayer.es.contains("ORACIÓN PARTICULAR"))
            assertTrue(d.prayer.es.contains("MODO Y PRÁCTICA DE HACER ESTA NOVENA"))
            assertTrue(d.prayer.es.contains("ANTÍFONA AL SANTO"))
            assertTrue(d.prayer.es.contains("OREMOS"))
            assertTrue(d.prayer.es.length > 7000)
        }
        val ana = catalog.preload(ids[3])
        assertTrue(ana.title.es.contains("1919"))
        ana.days.forEach { d ->
            assertEquals(1, Regex("Práctica:").findAll(d.prayer.es).count())
            assertEquals(1, Regex("Jaculatoria:").findAll(d.prayer.es).count())
        }
    }

    @Test fun historicalNotesAndOriginalLinkAreSeparateFromDevotionalText() {
        val peregrino = catalog.preload(ids[2])
        val original = "https://idus.us.es/bitstreams/fc7bf0dc-cdd3-4b00-80af-f6793e1f7e7b/download"
        assertEquals(original, peregrino.days.first().editorialSourceUrl)
        assertTrue(peregrino.days.first().prayer.es.contains("PRÓLOGO AL LECTOR"))
        assertTrue(peregrino.days.first().prayer.es.contains("divino Peregrino"))
        assertTrue(peregrino.days[7].prayer.es.contains("PENITENCIA DEL SANTO"))
        peregrino.days.forEach { day ->
            val notes = listOf(day.editorialNote.es, day.editorialNote.en, day.editorialNote.pt)
            val prayers = listOf(day.prayer.es, day.prayer.en, day.prayer.pt)
            assertTrue(prayers.none { it.contains(original) })
            if (day.dayNumber in setOf(1, 7, 8, 9)) {
                assertTrue(notes.all { it.isNotBlank() })
                notes.zip(prayers).forEach { (note, prayer) -> assertFalse(prayer.contains(note)) }
            } else assertTrue(notes.all { it.isBlank() })
            if (day.dayNumber != 1) assertNull(day.editorialSourceUrl)
        }
        val anne = catalog.preload(ids[3])
        assertEquals("https://archive.org/details/prayersongbookin00unse", anne.days.first().editorialSourceUrl)
        assertEquals("https://archive.org/details/prayersongbookin00unse", anne.days.first().editorialSourceFor(com.example.data.models.AppLanguage.ES))
        assertTrue(anne.days.all { it.editorialNote.es.isNotBlank() })
        for (day in anne.days) for (lang in listOf(com.example.data.models.AppLanguage.EN, com.example.data.models.AppLanguage.PT)) {
            val note = day.editorialNote.get(lang)
            assertTrue(day.requiresEditorialContext(lang))
            assertTrue(note.contains("2634–2636, 2683, 2735–2741"))
            assertTrue(day.editorialSourceFor(lang)!!.startsWith("https://www.vatican.va/"))
            assertFalse(day.prayer.get(lang).contains(note))
            assertFalse(com.example.ui.screens.novenaNarrationText(anne.id, lang, day.prayer.get(lang)).contains(note))
            assertEquals(3, com.example.ui.screens.novenaCountBlocks(anne.id, lang, day.prayer.get(lang).split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)).single().steps.size)
        }
    }

    @Test fun benedictRetainsWitnessAndWritesOutPrescribedPrayers() {
        val n = catalog.preload("novena-a-sao-benedito")
        assertTrue(n.days.first().prayer.es.contains("de padres negros pero cristianos"))
        assertTrue(n.days.first().editorialNote.es.contains("igual dignidad"))
        n.days.forEach { d ->
            assertEquals(3, Regex("Padre nuestro, que estás en el cielo").findAll(d.prayer.es).count())
            assertEquals(3, Regex("Our Father, Who art in Heaven").findAll(d.prayer.en).count())
            assertEquals(3, Regex("Pai nosso que estais nos céus").findAll(d.prayer.pt).count())
        }
    }
}
