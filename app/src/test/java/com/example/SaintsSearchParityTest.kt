package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.data.models.AppLanguage
import com.example.data.repository.CatholicDataRepository
import com.example.data.repository.SaintsCatalog
import com.example.data.search.SearchSection
import com.example.data.search.SearchSources
import com.example.data.search.SearchType
import com.example.ui.screens.SaintsSearchScope
import com.example.ui.screens.saintCelebrations
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * F03: the search in Santos and the global search find the same person for the same documented words
 * (name, country, biography, observance, patronages), with accents, other name forms and each language.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SaintsSearchParityTest {
    private val app get() = ApplicationProvider.getApplicationContext<Application>()
    private val repos = ArrayList<CatholicDataRepository>()

    @After fun close() { repos.forEach { it.close() } }

    private class Found(val santos: Set<String>, val global: Set<String>)

    private val cache = HashMap<AppLanguage, Pair<SaintsSearchScope, com.example.data.search.SearchIndex>>()

    private fun find(query: String, language: AppLanguage = AppLanguage.ES): Found {
        val (scope, index) = cache.getOrPut(language) {
            val repo = CatholicDataRepository(app).apply { setLanguage(language) }.also { repos += it }
            val catalog = SaintsCatalog.default
            SaintsSearchScope(language, saintCelebrations(), catalog.byKey, catalog.world) to
                SearchSources.build(repo, language, listOf(SearchSection("SAINTS", "Santos")))
        }
        val profiles = SaintsCatalog.default.byKey
        // Only a celebration with a profile has a page; that is what the global search can open.
        val santos = scope.general(query).map { it.key }.filter { it in profiles } + scope.world(query).map { it.key }
        val global = index.search(query, perTypeCap = 10_000).firstOrNull { it.type == SearchType.SAINT }?.results?.map { it.id }.orEmpty()
        return Found(santos.toSet(), global.toSet())
    }

    private fun assertBoth(query: String, key: String, language: AppLanguage = AppLanguage.ES) {
        val f = find(query, language)
        assertTrue("Santos should find $key for '$query' ($language); got ${f.santos}", key in f.santos)
        assertTrue("Global search should find $key for '$query' ($language); got ${f.global}", key in f.global)
        assertEquals("'$query' ($language) should find the same saints in both", f.global, f.santos)
    }

    @Test fun aPatronageAlreadyDocumentedFindsTheSamePersonInBoth() {
        assertBoth("periodistas", "francis_de_sales_bishop")
        assertBoth("estudiantes", "thomas_aquinas_priest")
        assertBoth("estudiantes", "john_bosco_priest")
        assertBoth("hospitales", "john_of_god_duarte_cidade_religious")
        assertBoth("hospitales", "camillus_de_lellis_priest")
        assertBoth("moribundos", "joseph_spouse_of_mary")
        assertBoth("causas imposibles", "rita_of_cascia_religious")
    }

    @Test fun accentsAndCaseDoNotMatter() {
        assertBoth("ESTUDIANTES", "thomas_aquinas_priest")
        assertBoth("Perú", "turibius_of_mogrovejo_bishop")
        assertBoth("peru", "turibius_of_mogrovejo_bishop")
    }

    @Test fun otherFormsOfTheNameFindTheSamePerson() {
        assertBoth("tomas aquino", "thomas_aquinas_priest")
        assertBoth("Aquino", "thomas_aquinas_priest")
        assertBoth("san judas", "simon_and_jude_apostles")
        assertBoth("jose gregorio", "w_jose_gregorio_hernandez")
        assertBoth("Calungsod", "w_pedro_calungsod")
    }

    @Test fun eachLanguageFindsItsOwnWords() {
        assertBoth("journalists", "francis_de_sales_bishop", AppLanguage.EN)
        assertBoth("jornalistas", "francis_de_sales_bishop", AppLanguage.PT)
        assertBoth("Philippines", "w_pedro_calungsod", AppLanguage.EN)
        assertBoth("Filipinas", "w_pedro_calungsod", AppLanguage.PT)
        assertBoth("the dying", "joseph_spouse_of_mary", AppLanguage.EN)
        assertBoth("doentes", "camillus_de_lellis_priest", AppLanguage.PT)
    }

    @Test fun aQueryWithoutResultsIsEmptyInBoth() {
        for (lang in AppLanguage.values()) {
            val f = find("zzqx noexiste", lang)
            assertTrue("Santos should find nothing ($lang): ${f.santos}", f.santos.isEmpty())
            assertTrue("Global should find nothing ($lang): ${f.global}", f.global.isEmpty())
        }
    }

    @Test fun theNameIsFoundWhenOptionalFieldsAreMissing() {
        val catalog = SaintsCatalog.default
        val all = saintCelebrations()
        val agnes = all.first { it.key == "agnes_of_rome_virgin" }
        // Without its profile (no biography, no patronages) the celebration is still found by name and date.
        val scope = SaintsSearchScope(AppLanguage.ES, all, catalog.byKey - agnes.key, catalog.world)
        assertTrue(scope.general("Inés").any { it.key == agnes.key })
        assertTrue(scope.general("21 de enero").any { it.key == agnes.key })
        assertTrue(scope.general("vírgenes").none { it.key == agnes.key })
        // A saint of the world with no patronages is found by name and country.
        val pedro = catalog.world.first { it.key == "w_pedro_calungsod" }
        assertTrue(pedro.profile.patronages.es.isEmpty())
        assertTrue(scope.world("Pedro Calungsod").any { it.key == pedro.key })
        assertTrue(scope.world("Guam").any { it.key == pedro.key })
    }

    @Test fun broadQueriesFindTheSameSaintsInBoth() {
        val queries = mapOf(
            AppLanguage.ES to listOf("mártir", "Europa", "virgen", "obispo de", "India", "Polonia", "misiones"),
            AppLanguage.EN to listOf("martyr", "Europe", "bishop of", "nurses", "missions"),
            AppLanguage.PT to listOf("mártir", "Europa", "bispo", "missões", "enfermagem")
        )
        for ((lang, qs) in queries) for (q in qs) {
            val f = find(q, lang)
            assertTrue("'$q' ($lang) should find something", f.global.isNotEmpty())
            assertEquals("'$q' ($lang) should find the same saints in both", f.global, f.santos)
        }
    }

    @Test fun theFormOfAddressIsOptional() {
        for (query in listOf("Santa Rita", "Sta. Rita", "rita")) assertBoth(query, "rita_of_cascia_religious")
        // The calendar names him «José, Esposo de María», without «San».
        assertBoth("San José", "joseph_spouse_of_mary")
        assertBoth("Santo Tomás de Aquino", "thomas_aquinas_priest")
        assertBoth("Saint Rita", "rita_of_cascia_religious", AppLanguage.EN)
        assertBoth("São Tomás de Aquino", "thomas_aquinas_priest", AppLanguage.PT)
    }
}
