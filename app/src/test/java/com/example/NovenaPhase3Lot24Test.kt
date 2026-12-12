package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.novenaCountBlocks
import org.junit.Assert.*
import org.junit.Test
import java.security.MessageDigest

// Exact former-family expectations; current bodies are covered separately.
class NovenaPhase3Lot24Test {
    private val catalog = historicalR2Catalog(javaClass.classLoader!!)

    @Test fun aguinaldosPreservesSpanishWitnessAndDistinctConsiderations() {
        val n = catalog.preload("novena-de-alguinaldos")
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(n.days.joinToString("\n---\n") { it.prayer.es }.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
        assertEquals("03f98b4938873e429951f7c056129c83b1ef15f3dfa1a0a8ca0f7b929790c0c8", digest)
        val refrains = mapOf(AppLanguage.ES to "¡Ven a nuestras almas!\n¡Ven, no tardes tanto!",
            AppLanguage.EN to "Come into our souls!\nCome, delay no longer!",
            AppLanguage.PT to "Vinde às nossas almas!\nVinde, não tardeis tanto!")
        for (language in AppLanguage.entries) {
            assertEquals(9, n.days.map { it.prayer.get(language) }.distinct().size)
            for (day in n.days) {
                val raw = day.prayer.get(language)
                assertTrue(day.meditation.get(language).isBlank())
                assertEquals(13, Regex(Regex.escape(refrains.getValue(language))).findAll(raw).count())
                assertEquals(listOf(3, 9, 3), novenaCountBlocks(n.id, language,
                    raw.split(Regex("\\n\\s*\\n")).map(String::trim)).map { it.steps.size })
                assertTrue(day.requiresEditorialContext(language))
            }
        }
    }

    @Test fun historicalRestorationsKeepPetitionsAndLitany() {
        val robert = catalog.preload("novena-a-san-roberto-belarmino")
        for (day in robert.days) {
            assertTrue(day.prayer.pt.contains("amante da lei divina, intercedei por nós junto do Filho de Deus, especialmente por\n\n(mencione o pedido aqui…)"))
            assertEquals(day.prayer, day.meditation)
        }
        val valentine = catalog.preload("novena-a-san-valentin")
        for (day in valentine.days) {
            assertTrue(day.prayer.en.contains("Pray, then, O holy Martyr"))
            assertTrue(day.prayer.en.contains("the Great Judge"))
            assertEquals(1, Regex("mention request here").findAll(day.prayer.en).count())
            assertEquals(day.prayer, day.meditation)
        }
        val genevieve = catalog.preload("novena-a-santa-genoveva")
        for (day in genevieve.days) {
            assertEquals(26, day.prayer.en.lineSequence().count { it.startsWith("St. Genevieve,") && it.endsWith("pray for us.") })
            assertTrue(day.prayer.en.contains("St. Germanus of Auxerre"))
            assertEquals(day.prayer, day.meditation)
        }
    }
}
