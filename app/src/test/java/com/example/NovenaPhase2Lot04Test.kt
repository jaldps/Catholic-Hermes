package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import org.junit.Assert.*
import org.junit.Test

class NovenaPhase2Lot04Test {
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }

    @Test fun holyFaceHasAllPsalmHeadingsAndDocumentedAttribution() {
        val n = catalog.preload("novena-al-santo-rostro-de-jesus")
        val ranges = listOf("3-4", "5-6a", "6b-7", "8-9", "10-11", "12-13", "14-15", "16-17", "18-21")
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        n.days.forEach { day ->
            assertEquals(day.prayer, day.meditation)
            for (lang in AppLanguage.entries) {
                val p = day.prayer.get(lang)
                val label = if (lang == AppLanguage.EN) "Psalm" else "Salmo"
                val heading = "$label 51, ${ranges[day.dayNumber - 1]}."
                assertEquals(1, p.split("\n\n").count { it == heading })
                assertTrue(p.indexOf("Pierina De Micheli") in 0 until p.indexOf(heading))
                assertFalse(p.contains("https://"))
            }
        }
        assertEquals("https://holyface.org.uk/holy-face-devotion/holy-face-novena/", n.days.first().editorialSourceUrl)
        assertTrue(n.days.last().editorialNote.en.contains("does not guarantee"))
    }

    @Test fun expeditusTriduumHasThreeDistinctDaysInEveryLanguage() {
        val n = catalog.preload("triduo-a-san-expedito")
        assertEquals((1..3).toList(), n.days.map { it.dayNumber })
        for (lang in AppLanguage.entries) {
            assertEquals(3, n.days.map { it.prayer.get(lang) }.distinct().size)
            assertTrue(n.days.all { it.theme.get(lang).isNotBlank() && it.meditation.get(lang).isBlank() })
        }
        n.days.forEach { day ->
            assertCommonPrayers(day.prayer.en, day.prayer.pt)
        }
        assertTrue(n.days.first().editorialNote.en.contains("not a literal transcription"))
    }

    @Test fun expeditusLitanyRetainsEveryInvocationAndNineIdenticalDays() {
        val n = catalog.preload("novena-a-san-expedito-letanias")
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        for (lang in AppLanguage.entries) {
            assertEquals(1, n.days.map { it.prayer.get(lang) }.distinct().size)
            assertTrue(n.days.all { it.theme.get(lang).isNotBlank() && it.meditation.get(lang).isBlank() })
        }
        n.days.forEach { day ->
            assertCommonPrayers(day.prayer.en, day.prayer.pt)
            val es = day.prayer.es.substringBefore("\n\nPadre Nuestro").lines()
            val en = day.prayer.en.substringBefore("\n\nOur Father").lines()
            val pt = day.prayer.pt.substringBefore("\n\nPai-Nosso").lines()
            assertEquals(es.size, en.size)
            assertEquals(es.size, pt.size)
            assertEquals(es.count { it.startsWith("San Expedito,") }, en.count { it.startsWith("St. Expeditus,") })
            assertEquals(es.count { it.startsWith("San Expedito,") }, pt.count { it.startsWith("Santo Expedito,") })
            assertEquals(3, en.count { it.startsWith("Jesus, Lamb of God") })
            assertEquals(3, pt.count { it.startsWith("Jesus, Cordeiro de Deus") })
        }
        assertTrue(n.days.first().editorialNote.pt.contains("fornecida pelo usuário"))
    }

    @Test fun everyActiveNovenaHasAllThreePrayerLanguagesWithoutUnsuspendingHistoricalEntries() {
        val entries = catalog.allNovenas
        val active = entries.filterNot { "editorial_suspended" in it.tags }
        assertEquals(262, active.size)
        assertEquals(3071, active.sumOf { it.days.size })
        for (entry in entries) {
            val loaded = catalog.preload(entry.id)
            val suspended = "editorial_suspended" in loaded.tags
            for (day in loaded.days) {
                for (lang in AppLanguage.entries) {
                    assertEquals("${entry.id}/${day.dayNumber}/$lang", suspended, day.prayer.get(lang).isBlank())
                }
            }
        }
    }

    private fun assertCommonPrayers(en: String, pt: String) {
        listOf("Our Father, who art", "Hail Mary, full of grace", "Glory be to the Father").forEach {
            assertEquals(1, Regex(Regex.escape(it)).findAll(en).count())
        }
        listOf("Pai nosso que estais", "Ave Maria, cheia de graça", "Glória ao Pai").forEach {
            assertEquals(1, Regex(Regex.escape(it)).findAll(pt).count())
        }
    }
}
