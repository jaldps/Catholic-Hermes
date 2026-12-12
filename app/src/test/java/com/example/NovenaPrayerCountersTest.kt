package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.novenaCountBlocks
import com.example.ui.screens.novenaCompleteEdition
import com.example.ui.screens.novenaCounterIdentity
import com.example.ui.screens.restoreNovenaCounts
import org.junit.Assert.*
import org.junit.Test

// Exact former-family expectations; current bodies are covered separately.
class NovenaPrayerCountersTest {
    private val catalog = historicalR2Catalog(javaClass.classLoader!!)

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
        verify("novena-a-san-sebastian", AppLanguage.ES, listOf(10))
        verify("novena-a-san-sebastian", AppLanguage.EN, listOf(10))
        verify("novena-al-corazon-sagrado-de-jesus", AppLanguage.PT, listOf(6))
        verify("novena-al-corazon-sagrado-de-jesus", AppLanguage.EN, listOf(6))
        verify("novena-al-corazon-sagrado-de-jesus", AppLanguage.ES, listOf(6))
        verify("novena-a-san-judas-tadeo", AppLanguage.ES, listOf(3, 3))
        verify("novena-a-san-judas-tadeo", AppLanguage.EN, listOf(3))
    }

    @Test fun longDevotionsRetainTheirOwnCounts() {
        AppLanguage.entries.forEach {
            verify("novena-de-la-cuaresma-de-san-miguel", it, listOf(3, 4))
            verify("novena-de-navidad-de-san-andres", it, listOf(15))
            verify("novena-del-rosario-de-54-dias", it, listOf(3, 13, 13, 13, 13, 13))
            verify("novena-del-acordaos", it, emptyList())
        }
    }

    @Test fun additionalRubricsRespectEveryDayAndLanguage() {
        // These are the counts of the locally attested rubrics, not a claim
        // that the devotional edition itself has been completely restored.
        val three = listOf(3)
        val twoTriples = listOf(3, 3)
        val none = emptyList<Int>()
        val variants = mapOf(
            "novena-a-la-inmaculada-concepcion" to listOf(listOf(1), listOf(1), three),
            "novena-a-la-medalla-milagrosa" to List(3) { twoTriples },
            "novena-a-la-virgen-de-los-dolores" to listOf(three, none, none),
            "novena-a-nuestra-senora-de-la-esperanza" to List(3) { three },
            "novena-a-nuestra-senora-de-la-paz" to List(3) { twoTriples },
            "novena-a-nuestra-senora-del-perpetuo-socorro" to listOf(three, three, listOf(1, 3)),
            // ES: three independent written formulas around the conclusion.
            "novena-a-san-expedito" to listOf(listOf(1, 1, 1), three, three),
            "novena-a-san-felipe-neri" to List(3) { twoTriples },
            "novena-a-san-gerardo-mayela" to List(3) { three },
            "novena-a-san-juan-de-dios" to List(3) { twoTriples },
            "novena-a-san-luis-maria-de-montfort" to List(3) { twoTriples },
            "novena-a-san-maximiliano-kolbe" to List(3) { listOf(5) },
            "novena-a-san-miguel-arcangel" to listOf(listOf(5), none, none),
            "novena-a-san-peregrino" to List(3) { three },
            "novena-a-san-roque" to List(3) { three },
            "novena-a-santa-bernardita" to List(3) { three },
            "novena-a-santa-gianna-beretta-molla" to List(3) { listOf(1, 1, 3) },
            "novena-a-santa-juana-de-arco" to List(3) { listOf(5) },
            "novena-al-inmaculado-corazon-de-maria" to listOf(listOf(5), three, listOf(3, 1)),
            "novena-al-nino-jesus-de-praga" to listOf(none, none, listOf(4)),
            "novena-de-abandono" to List(3) { listOf(10) },
            "novena-del-santo-manto-de-san-jose" to List(3) { List(8) { 3 } },
            "novena-por-el-respeto-a-la-vida" to List(3) { listOf(5) },
            "novena-a-sao-benedito" to List(3) { three }
        )
        for ((id, counts) in variants) {
            listOf(AppLanguage.ES, AppLanguage.EN, AppLanguage.PT).forEachIndexed { i, language ->
                verify(id, language, counts[i])
            }
        }
    }

    @Test fun writtenPrayersHaveAControlAtEachExactParagraph() {
        val editions = listOf("novena-a-san-peregrino" to AppLanguage.entries,
            "novena-a-sao-benedito" to AppLanguage.entries)
        for ((id, languages) in editions) for (language in languages) for (day in catalog.preload(id).days) {
            val paragraphs = day.prayer.get(language).split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)
            val block = novenaCountBlocks(id, language, paragraphs).single()
            assertEquals((block.paragraph + 1..block.paragraph + block.steps.size).toList(), block.writtenParagraphs)
            val truncated = paragraphs.toMutableList().apply { this[block.paragraph + 1] = this[block.paragraph + 1].substringBefore('\n') }
            assertTrue(novenaCountBlocks(id, language, truncated).isEmpty())
            val extra = paragraphs.toMutableList().apply { add(block.writtenParagraphs.last() + 1, this[block.writtenParagraphs.last()]) }
            assertTrue(novenaCountBlocks(id, language, extra).isEmpty())
        }
    }

    @Test fun restoredCountsRequireMatchingEditionDayLanguageAndBounds() {
        val id = "novena-a-nuestra-senora-de-lourdes"
        val language = AppLanguage.PT
        val text = catalog.preload(id).days.first().prayer.pt
        val paragraphs = text.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)
        val blocks = novenaCountBlocks(id, language, paragraphs)
        val identity = novenaCounterIdentity(id, language, 1, text, blocks)
        val saved = listOf(identity, "3")
        assertArrayEquals(intArrayOf(3), restoreNovenaCounts(saved, identity, blocks))
        assertNull(restoreNovenaCounts(listOf(identity, "5"), identity, blocks))
        assertNull(restoreNovenaCounts(listOf(identity, "-1"), identity, blocks))
        assertNull(restoreNovenaCounts(listOf(identity), identity, blocks))
        assertNull(restoreNovenaCounts(saved, novenaCounterIdentity(id, language, 2, text, blocks), blocks))
        assertNull(restoreNovenaCounts(saved, novenaCounterIdentity(id, AppLanguage.EN, 1, text, blocks), blocks))
        assertNull(restoreNovenaCounts(saved, novenaCounterIdentity(id, language, 1, text + "!", blocks), blocks))
        assertNull(restoreNovenaCounts(saved, novenaCounterIdentity(id, language, 1, text, emptyList()), blocks))
    }

    @Test fun additionalCountersKeepRitualOrderAndRejectBrokenSequences() {
        fun blocks(id: String, language: AppLanguage) = novenaCountBlocks(id, language,
            catalog.preload(id).days.first().prayer.get(language).split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty))
        assertEquals(listOf("Padre nuestro", "Avemaría", "Avemaría", "Avemaría", "Gloria"),
            blocks("novena-a-san-miguel-arcangel", AppLanguage.ES).single().steps)
        assertEquals(listOf("Pai-Nosso", "Ave-Maria", "Ave-Maria", "Ave-Maria"),
            blocks("novena-al-nino-jesus-de-praga", AppLanguage.PT).single().steps)
        assertEquals(listOf(List(3) { "Our Father" }, List(3) { "Hail Mary" }),
            blocks("novena-a-nuestra-senora-de-la-paz", AppLanguage.EN).map { it.steps })
        val response = "R. Pray for us who have recourse to thee. (3 times)"
        val verse = "V. O Mary, conceived without sin,"
        assertTrue(novenaCountBlocks("novena-a-la-medalla-milagrosa", AppLanguage.EN,
            listOf(verse, response, "Other text", response)).isEmpty())
        assertTrue(novenaCountBlocks("novena-a-la-medalla-milagrosa", AppLanguage.EN,
            listOf(verse, response)).isEmpty())
        assertTrue(novenaCountBlocks("novena-a-nuestra-senora-de-la-paz", AppLanguage.EN,
            listOf("Hail Mary (3 times)", "Our Father (3 times)")).isEmpty())
        assertTrue(novenaCountBlocks("novena-a-san-felipe-neri", AppLanguage.EN,
            List(2) { "St Philip Neri, Pray for us (repeat 3 times)" }).isEmpty())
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
