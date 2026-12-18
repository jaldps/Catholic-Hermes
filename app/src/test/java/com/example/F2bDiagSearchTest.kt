package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.data.models.AppLanguage
import com.example.data.repository.CatholicDataRepository
import com.example.data.search.GlobalSearch
import com.example.data.search.SearchIndexHolder
import com.example.data.search.SearchSources
import com.example.ui.screens.SearchScreen
import com.example.ui.theme.SanctaFidesTheme
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Temporary: the language change delivered to the recomposer before the frames advance. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class F2bDiagSearchTest {
    @get:Rule val compose = createComposeRule()
    private val repo = CatholicDataRepository(ApplicationProvider.getApplicationContext())
    private var language by mutableStateOf(AppLanguage.ES)

    @Before fun open() {
        SearchIndexHolder.reset()
        val search = GlobalSearch(repo, emptyList())
        compose.setContent { SanctaFidesTheme(reduceMotion = true) { SearchScreen(language, search) {} } }
        compose.waitForIdle()
    }

    @After fun close() { SearchIndexHolder.reset(); repo.close() }

    private val result = SemanticsMatcher("a search result") {
        it.config.contains(SemanticsProperties.TestTag) && it.config[SemanticsProperties.TestTag].startsWith("search_result_")
    }
    private fun shown(): List<String> =
        compose.onAllNodes(result).fetchSemanticsNodes().map { it.config[SemanticsProperties.TestTag] }
    private fun has(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
    private fun type(query: String) = compose.onNodeWithTag("search_field").performTextReplacement(query)
    private fun waitForAnswer() = compose.waitUntil(40_000) { !has("search_loading") && (shown().isNotEmpty() || has("search_empty")) }

    /** Every result tag the screen could show for [query] in [language], from that language's own index. */
    private fun expectedTags(query: String, language: AppLanguage): Set<String> = runBlocking {
        val search = GlobalSearch(repo, emptyList())
        val index = SearchSources.build(repo, language, emptyList())
        val answer = search.answer(query, language, index)!!
        (listOfNotNull(answer.reference?.let { "search_result_reference_${it.id}" }) +
            answer.groups.flatMap { g -> g.results.map { "search_result_${g.type.tag}_${it.id}" } }).toSet()
    }

    @Test fun aLanguageChangeWithdrawsTheResultsAtOnceAndShowsOnlyTheNewLanguage() {
        type("misericordia")
        waitForAnswer()
        assertTrue(shown().isNotEmpty())
        compose.mainClock.autoAdvance = false
        compose.runOnUiThread { language = AppLanguage.EN; androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications() }
        repeat(3) { compose.mainClock.advanceTimeByFrame() }
        // Before the debounce is over, nothing of the Spanish answer is left on screen.
        assertEquals(emptyList<String>(), shown())
        compose.mainClock.autoAdvance = true
        waitForAnswer()
        Thread.sleep(300); compose.waitForIdle()
        val english = expectedTags("misericordia", AppLanguage.EN)
        val stray = shown().filter { it !in english }
        assertEquals("results not in the English answer: $stray", emptyList<String>(), stray)
    }
}
