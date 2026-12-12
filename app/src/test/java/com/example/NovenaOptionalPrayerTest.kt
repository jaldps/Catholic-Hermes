package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.novenaCountBlocks
import com.example.ui.screens.novenaNarrationText
import com.example.ui.screens.reviewedOptionalNovenaNarration
import org.junit.Assert.*
import org.junit.Test

class NovenaOptionalPrayerTest {
    private val id = "novena-del-cardenal-burke-a-nuestra-senora-de-guadalupe"
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }

    @Test fun onlyExplicitlyRequestedAudioOmitsTheOptionalClosingPrayers() {
        val days = catalog.preload(id).days
        assertEquals((1..275).toList(), days.map { it.dayNumber })
        for (day in days) {
            val body = day.prayer.es
            val paragraphs = body.split(Regex("\\n\\s*\\n"))
            assertEquals(body, novenaNarrationText(id, AppLanguage.ES, body))
            assertTrue(novenaCountBlocks(id, AppLanguage.ES, paragraphs.map(String::trim)).isEmpty())
            val short = reviewedOptionalNovenaNarration(id, AppLanguage.ES, body)
            assertEquals((paragraphs.take(6) + paragraphs.drop(28)).joinToString("\n\n"), short)
            assertTrue(short!!.contains("Cardenal Raymond Leo Burke"))
            assertTrue(short.contains("menciona tu petición"))
            assertNull(reviewedOptionalNovenaNarration("unknown", AppLanguage.ES, body))
            assertNull(reviewedOptionalNovenaNarration(id, AppLanguage.ES, body + "…"))
            assertNull(reviewedOptionalNovenaNarration(id, AppLanguage.EN, day.prayer.en))
            assertNull(reviewedOptionalNovenaNarration(id, AppLanguage.PT, day.prayer.pt))
        }
    }
}
