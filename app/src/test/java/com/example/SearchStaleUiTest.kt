package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.util.concurrent.atomic.AtomicBoolean

/** The search screen never leaves up results of a previous query, language or erased text. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class SearchStaleUiTest {
    @get:Rule val compose = createComposeRule()
    private val repo = CatholicDataRepository(ApplicationProvider.getApplicationContext())
    private var language by mutableStateOf(AppLanguage.ES)
    private val search = GlobalSearch(repo, emptyList())

    @Before fun open() {
        SearchIndexHolder.reset()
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
        // With the clock paused, a write made outside composition reaches the recomposer only once the
        // snapshot's apply notification is sent, which the app's main loop would do before the next frame.
        compose.runOnUiThread { language = AppLanguage.EN; Snapshot.sendApplyNotifications() }
        repeat(3) { compose.mainClock.advanceTimeByFrame() }
        // Before the debounce is over, nothing of the Spanish answer is left on screen.
        assertEquals(emptyList<String>(), shown())
        compose.mainClock.autoAdvance = true
        waitForAnswer()
        Thread.sleep(300); compose.waitForIdle()
        val english = expectedTags("misericordia", AppLanguage.EN)
        // Neither side empty, so "only English" cannot pass with nothing on screen.
        assertTrue(english.isNotEmpty() && shown().isNotEmpty())
        val stray = shown().filter { it !in english }
        assertEquals("results not in the English answer: $stray", emptyList<String>(), stray)
    }

    /**
     * The edition falls back while the answer runs (the chosen edition id stays the same, so nothing restarts
     * the search): that answer is not published, and the previous query's results must not stay up under the
     * new text; the screen asks again and shows the new query's answer.
     */
    @Test fun anEditionFallbackDuringTheAnswerLeavesNoEarlierQueryOnScreen() {
        type("misericordia")
        waitForAnswer()
        val before = shown().toSet()
        val ines = expectedTags("Inés", AppLanguage.ES)
        assertTrue(before.isNotEmpty() && ines.isNotEmpty())
        assertTrue("the two queries must differ on screen", before.any { it !in ines })
        val armed = AtomicBoolean(false)
        val fellBack = AtomicBoolean(false)
        // One check, right after the local search of the first answer for "Inés", sees another edition.
        search.editionHook = { _, resolved -> if (fellBack.getAndSet(false)) "$resolved-fallback" else resolved }
        search.afterLocal = { if (armed.compareAndSet(false, true)) fellBack.set(true) }
        type("Inés")
        compose.waitUntil(40_000) { armed.get() && !has("search_loading") && shown().isNotEmpty() && shown().all { it in ines } }
        Thread.sleep(300); compose.waitForIdle()
        val stray = shown().filter { it !in ines }
        assertEquals("results not in the answer for the new text: $stray", emptyList<String>(), stray)
        assertTrue(shown().isNotEmpty())
    }

    /** Another caller of the same search service, asking meanwhile, does not leave this screen without its answer. */
    @Test fun anotherSearchOnTheSameServiceDoesNotSupersedeThisScreen() {
        type("misericordia")
        waitForAnswer()
        val before = shown().toSet()
        val ines = expectedTags("Inés", AppLanguage.ES)
        assertTrue(before.any { it !in ines })
        val asked = AtomicBoolean(false)
        search.afterLocal = {
            if (asked.compareAndSet(false, true)) {
                val index = search.index(AppLanguage.ES)
                assertNotNull(search.answer("rosario", AppLanguage.ES, index))
            }
        }
        type("Inés")
        compose.waitUntil(40_000) { asked.get() && !has("search_loading") && shown().isNotEmpty() && shown().all { it in ines } }
        Thread.sleep(300); compose.waitForIdle()
        assertEquals(emptyList<String>(), shown().filter { it !in ines })
    }

    @Test fun erasingOrFindingNothingLeavesNoEarlierResult() {
        type("Inés")
        waitForAnswer()
        assertTrue(shown().isNotEmpty())
        // Erased to one letter: the hint, at once.
        compose.mainClock.autoAdvance = false
        type("I")
        repeat(2) { compose.mainClock.advanceTimeByFrame() }
        assertEquals(emptyList<String>(), shown())
        compose.mainClock.autoAdvance = true
        compose.waitUntil(10_000) { has("search_hint") }
        // A query with no match ends empty, with nothing of the earlier one.
        type("Inés")
        waitForAnswer()
        type("qqxzvw")
        compose.waitUntil(40_000) { has("search_empty") }
        assertEquals(emptyList<String>(), shown())
        // Accents and case give the same answer as before.
        type("ines")
        compose.waitUntil(40_000) { shown().isNotEmpty() }
        Thread.sleep(300); compose.waitForIdle()
        val folded = shown().toSet()
        assertEquals(expectedTags("Inés", AppLanguage.ES).filter { it in folded }.toSet(), folded)
    }
}
