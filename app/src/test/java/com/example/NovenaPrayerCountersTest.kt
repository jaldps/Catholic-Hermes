package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.novenaCountBlocks
import com.example.ui.screens.novenaCompleteEdition
import org.junit.Assert.*
import org.junit.Test

class NovenaPrayerCountersTest {
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }

    private fun verify(id: String, language: AppLanguage, expected: List<Int>) {
        val n = catalog.preload(id)
        for (d in n.days) {
            val paragraphs = d.prayer.get(language).split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)
            val blocks = novenaCountBlocks(id, language, paragraphs)
            assertEquals("$id $language D${d.dayNumber}", expected, blocks.map { it.steps.size })
            assertEquals(blocks.map { it.paragraph }.distinct().sorted(), blocks.map { it.paragraph })
            assertTrue(blocks.all { it.paragraph in paragraphs.indices })
        }
    }

    @Test fun avellinoHasThreeIndependentCycles() {
        AppLanguage.entries.forEach { verify("novena-a-san-andres-avelino", it, listOf(3, 3, 3)) }
    }

    @Test fun rubricsRespectLocalLanguageVariants() {
        verify("novena-a-nuestra-senora-de-lourdes", AppLanguage.ES, listOf(4))
        verify("novena-a-nuestra-senora-de-lourdes", AppLanguage.PT, listOf(4))
        verify("novena-a-nuestra-senora-de-lourdes", AppLanguage.EN, emptyList())
        verify("novena-a-nuestra-senora-de-las-gracias", AppLanguage.PT, listOf(3))
        verify("novena-a-san-sebastian", AppLanguage.PT, listOf(10))
        verify("novena-a-san-sebastian", AppLanguage.ES, emptyList())
        verify("novena-al-corazon-sagrado-de-jesus", AppLanguage.PT, listOf(6))
        verify("novena-al-corazon-sagrado-de-jesus", AppLanguage.EN, listOf(3, 3, 3))
        verify("novena-a-san-judas-tadeo", AppLanguage.ES, listOf(3, 3))
        verify("novena-a-san-judas-tadeo", AppLanguage.EN, emptyList())
    }

    @Test fun longDevotionsRetainTheirOwnCounts() {
        AppLanguage.entries.forEach {
            verify("novena-de-la-cuaresma-de-san-miguel", it, listOf(3, 4))
            verify("novena-de-navidad-de-san-andres", it, listOf(15))
            verify("novena-del-rosario-de-54-dias", it, listOf(3, 13, 13, 13, 13, 13))
            verify("novena-del-acordaos", it, emptyList())
        }
    }

    @Test fun unknownOrChangedRubricsAreNotGuessed() {
        assertTrue(novenaCountBlocks("unreviewed", AppLanguage.EN, listOf("Ten Hail Marys", "John 3:16")).isEmpty())
        assertTrue(novenaCountBlocks("novena-a-nuestra-senora-de-lourdes", AppLanguage.ES,
            listOf("Tres Avemarías y dos Glorias.")).isEmpty())
        assertTrue(novenaCountBlocks("novena-a-san-andres-avelino", AppLanguage.EN,
            listOf("Our Father", "Hail Mary", "Glory Be")).isEmpty())
    }

    @Test fun completeEditionLinksAreLanguageSpecificAndAvailableEveryDay() {
        val apostles = catalog.preload("novena-a-maria-reina-de-los-apostoles")
        val jude = catalog.preload("novena-a-san-judas-tadeo")
        val calungsod = catalog.preload("novena-a-san-pedro-calungsod")
        for (day in 1..9) {
            AppLanguage.entries.forEach {
                assertEquals(AppLanguage.EN, novenaCompleteEdition(apostles, it, day)?.language)
                assertEquals(AppLanguage.EN, novenaCompleteEdition(calungsod, it, day)?.language)
            }
            assertEquals(AppLanguage.ES, novenaCompleteEdition(jude, AppLanguage.ES, day)?.language)
            assertNull(novenaCompleteEdition(jude, AppLanguage.EN, day))
            assertNull(novenaCompleteEdition(jude, AppLanguage.PT, day))
        }
        assertNull(novenaCompleteEdition(apostles, AppLanguage.EN, 10))
    }
}
