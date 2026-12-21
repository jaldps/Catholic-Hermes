package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.data.models.AppLanguage
import com.example.data.repository.CatholicDataRepository
import com.example.data.repository.NovenaCatalog
import com.example.data.search.SearchGroup
import com.example.data.search.SearchIndex
import com.example.data.search.SearchSection
import com.example.data.search.SearchSources
import com.example.data.search.SearchTarget
import com.example.data.search.SearchText
import com.example.data.search.SearchType
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The global search index: one query per kind of content, accents, references and the build cost. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class GlobalSearchIndexTest {
    private val app get() = ApplicationProvider.getApplicationContext<Application>()
    private var repo: CatholicDataRepository? = null
    private val sections = listOf(
        SearchSection("CONFESSION", "Confesión"), SearchSection("PLANS", "Planes de lectura"), SearchSection("ROSARY", "Rosario")
    )

    @After fun close() { repo?.close() }

    private fun repository(language: AppLanguage = AppLanguage.ES) =
        CatholicDataRepository(app).apply { setLanguage(language) }.also { repo = it }

    private fun build(language: AppLanguage = AppLanguage.ES, titles: List<SearchSection> = sections): SearchIndex =
        SearchSources.build(repository(language), language, titles)

    private fun List<SearchGroup>.group(type: SearchType) = firstOrNull { it.type == type }
    private fun List<SearchGroup>.ids(type: SearchType) = group(type)?.results?.map { it.id }.orEmpty()

    @Test fun oneQueryPerTypeFindsItsItem() {
        val index = build()
        fun find(query: String, type: SearchType, id: String? = null) {
            val groups = index.search(query)
            val group = groups.group(type)
            assertNotNull("'$query' should have a $type group; got ${groups.map { it.type }}", group)
            if (id != null) assertTrue("'$query' should list $type $id; got ${group!!.results.map { it.id }}", id in group.results.map { it.id })
        }
        find("padre nuestro", SearchType.PRAYER, "our_father")
        find("misericordia", SearchType.NOVENA, "novena-a-la-divina-misericordia")
        find("Inés", SearchType.SAINT, "agnes_of_rome_virgin")
        find("guadalupe", SearchType.DEVOTION)
        find("compañía de jesús", SearchType.ORDER)
        find("sufrimiento inocente", SearchType.QUESTION, "1")
        find("lectio divina", SearchType.COURSE)
        find("eucaristia", SearchType.CATECHISM, "p2s2c1a3")
        find("Biblia en un año", SearchType.PLAN, "bible_year")
        find("confesion", SearchType.SECTION, "confession")
    }

    @Test fun generalCalendarSaintsKeepTheirDatesTogetherInSearch() {
        val index = build()
        val agnes = index.search("Inés").group(SearchType.SAINT)!!.results.first { it.id == "agnes_of_rome_virgin" }
        assertTrue(agnes.subtitle.orEmpty().startsWith("21\u00A0de\u00A0enero · "))
        val dateMatches = index.search("21 de enero").ids(SearchType.SAINT)
        assertTrue(agnes.id in dateMatches)
    }

    @Test fun englishGeneralCalendarSaintsKeepTheirDatesTogetherInSearch() {
        val index = build(AppLanguage.EN)
        val agnes = index.search("Agnes").group(SearchType.SAINT)!!.results.first { it.id == "agnes_of_rome_virgin" }
        assertTrue(agnes.subtitle.orEmpty().startsWith("January\u00A021 · "))
    }

    @Test fun phraseWithNonBreakingSpacesMatchesTheExactFoldedDate() {
        val source = "21\u00A0de\u202Fenero"
        val folded = SearchText.fold(source)
        assertEquals("21 de enero", folded)
        assertEquals(source.length, folded.length)
        assertTrue(SearchText.containsWordFolded(source, "21 de enero"))
        assertEquals(listOf("21", "de", "enero"), SearchText.tokens(folded))
    }

    @Test fun saintsOfTheWorldAreSaintsWithTheirCountry() {
        val saints = build().search("Calungsod").group(SearchType.SAINT)
        val pedro = saints?.results?.firstOrNull { it.id == "w_pedro_calungsod" }
        assertNotNull("Pedro Calungsod should be found among the saints; got ${saints?.results?.map { it.id }}", pedro)
        assertEquals("Filipinas y Guam", pedro!!.subtitle) // C02: no local date in search
        assertEquals(com.example.data.search.SearchTarget.Saint("w_pedro_calungsod"), pedro.target)
    }

    @Test fun mariaMatchesMariaWithAccentsAndAnyCase() {
        val index = build()
        val plain = index.search("maria")
        assertTrue(plain.isNotEmpty())
        val titles = plain.flatMap { it.results }.map { it.title }
        assertTrue("some title contains María: ${titles.take(8)}", titles.any { it.contains("María") })
        assertEquals(plain.map { it.type to it.total }, index.search("MARÍA").map { it.type to it.total })
        assertEquals(plain.map { it.type to it.total }, index.search("  María ").map { it.type to it.total })
    }

    @Test fun wordsMatchFromTheirStartNotInTheMiddle() {
        assertFalse(SearchText.containsWord(SearchText.fold("la perfumaría"), "maria"))
        assertTrue(SearchText.containsWord(SearchText.fold("la Virgen María"), "maria"))
        assertTrue(SearchText.containsWord(SearchText.fold("la Virgen María"), "mar"))
        assertTrue(SearchText.containsWordFolded("«María», madre", "maria"))
        assertFalse(SearchText.containsWordFolded("perfumaría", "maria"))
        // Whole Bible: every hit has the word at its start (Exodus 37:29 mentions "perfumaria", not María).
        val verses = repository().searchBibleText(listOf("maria"), 400, AppLanguage.PT, "bundled-pt")
        assertTrue(verses.isNotEmpty())
        assertTrue(verses.all { (_, _, v) -> SearchText.containsWord(SearchText.fold(v.text.pt), "maria") })
    }

    @Test fun catechismMatchesOnlyIndexHeadingsAndHasNoBodySnippet() {
        val index = build()
        val prayers = index.search("ave maria").group(SearchType.PRAYER)!!
        assertTrue(prayers.results.first().title.contains("Ave María", ignoreCase = true))
        val catechism = index.search("eucaristia").group(SearchType.CATECHISM)!!
        assertTrue(catechism.results.all { it.snippet == null })
        val article = catechism.results.first { it.id == "p2s2c1a3" }
        assertEquals(SearchTarget.Catechism(1322), article.target)
        assertTrue(article.title.contains("Eucaristía"))
        assertNull(index.search("pecado original").group(SearchType.CATECHISM))
    }

    @Test fun shortQueriesFindNothingAndEachGroupIsCapped() {
        val index = build()
        assertTrue(index.search("a").isEmpty())
        assertTrue(index.search(" ").isEmpty())
        assertTrue(index.search("dios").all { it.results.size <= SearchIndex.DEFAULT_CAP })
        assertTrue(index.search("zzzxqv").isEmpty())
    }

    @Test fun psalmReferenceResolvesToTheVulgateChapterOfTheBundledEdition() {
        val r = SearchSources.reference("Sal 23", AppLanguage.ES, "bundled-es")!!
        assertEquals(SearchType.REFERENCE, r.type)
        assertEquals(SearchTarget.Bible("psa", 22, null), r.target)
        assertTrue(r.title, r.title.contains("23") && r.title.contains("22"))
        // A Hebrew-numbered edition keeps the typed number.
        assertEquals(SearchTarget.Bible("psa", 23, null), SearchSources.reference("Salmo 23", AppLanguage.ES, "en.web")!!.target)
        assertEquals(SearchTarget.Bible("psa", 22, 1), SearchSources.reference("Ps 23:1", AppLanguage.EN, "bundled-en")!!.target)
    }

    @Test fun otherReferencesAreRecognised() {
        fun target(q: String, lang: AppLanguage = AppLanguage.ES) = SearchSources.reference(q, lang, "bundled-es")?.target
        assertEquals(SearchTarget.Bible("joh", 3, 16), target("Jn 3,16"))
        assertEquals(SearchTarget.Bible("joh", 3, 16), target("juan 3:16-18"))
        assertEquals(SearchTarget.Bible("luk", 1, 1), target("Luke 1:1-4", AppLanguage.EN))
        assertEquals(SearchTarget.Bible("gen", 1, null), target("gen 1"))
        assertEquals(SearchTarget.Bible("1co", 13, null), target("1 Cor 13"))
        assertEquals(SearchTarget.Catechism(1030), target("CEC 1030"))
        assertNull(target("CIC 1030")) // Spanish: Code of Canon Law, not the Catechism
        assertNull(target("CIC 1030", AppLanguage.EN))
        assertEquals(SearchTarget.Catechism(1030), target("CIC 1030", AppLanguage.PT))
        assertEquals("CIC 1030", SearchSources.reference("cic 1030", AppLanguage.PT, "bundled-pt")!!.title)
        assertEquals("CEC 1030", SearchSources.reference("CEC 1030", AppLanguage.ES, "bundled-es")!!.title)
        assertEquals(SearchTarget.Catechism(1030), target("ccc 1030", AppLanguage.EN))
        assertEquals(SearchTarget.Catechism(2865), target("2865"))
        assertNull(target("Sal 151"))
        assertNull(target("CIC 9999"))
        assertNull(target("maria"))
        assertNull(target("padre nuestro"))
    }

    @Test fun bibleTextSearchIsAccentInsensitiveAndLimited() {
        val repository = repository()
        val group = SearchSources.bibleText(repository, "principio creo dios", AppLanguage.ES, "bundled-es", limit = 50)!!
        assertEquals(SearchType.BIBLE, group.type)
        assertTrue(group.results.size in 1..50)
        assertEquals(SearchTarget.Bible("gen", 1, 1), group.results.first().target)
        assertTrue(group.results.first().snippet!!.contains("creó", ignoreCase = true))
        val many = SearchSources.bibleText(repository, "dios", AppLanguage.ES, "bundled-es", limit = 50)!!
        assertEquals(50, many.results.size)
        assertTrue(many.capped)
        assertNull(SearchSources.bibleText(repository, "zzzxqv", AppLanguage.ES, "bundled-es"))
    }

    @Test fun indexIsBuiltInOtherLanguagesAndNeverLoadsNovenaBodies() {
        val en = build(AppLanguage.EN)
        assertTrue(en.search("our father").ids(SearchType.PRAYER).contains("our_father"))
        assertTrue(en.search("eucharist").ids(SearchType.CATECHISM).contains("p2s2c1a3"))
        assertEquals(SearchTarget.Catechism(1322),
            en.search("eucharist").group(SearchType.CATECHISM)!!.results.first { it.id == "p2s2c1a3" }.target)
        val pt = build(AppLanguage.PT, listOf(SearchSection("CONFESSION", "Confissão")))
        assertTrue(pt.search("confissao").ids(SearchType.SECTION).contains("confession"))
        assertTrue(pt.search("pai nosso").group(SearchType.PRAYER) != null)
        assertEquals(0, NovenaCatalog.default.cachedBodyCount())
    }

    @Test fun buildTimeIsReported() {
        val first = build()
        println("T-030 search index: ${first.size} entries in ${first.buildMillis} ms (ES, Robolectric JVM)")
        val counts = SearchType.entries.associateWith { first.countOf(it) }.filterValues { it > 0 }
        println("T-030 entries by type: $counts")
        assertEquals(123, first.countOf(SearchType.CATECHISM))
        assertTrue(first.size > 123)
        val started = System.nanoTime()
        repeat(20) { first.search("misericordia de dios") }
        println("T-030 search: ${(System.nanoTime() - started) / 20 / 1_000_000.0} ms per query")
    }
}
