package com.example

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.data.models.AppLanguage
import com.example.data.models.BibleVerse
import com.example.data.models.LocalizedText
import com.example.data.repository.BibleData
import com.example.data.repository.CatholicDataRepository
import com.example.data.search.GlobalSearch
import com.example.data.search.SearchIndexHolder
import com.example.data.search.SearchSources
import com.example.data.search.SearchTuning
import com.example.data.xref.CrossReferenceTuning
import com.example.data.xref.VerseRef
import com.example.ui.screens.CrossReferenceStudy
import com.example.ui.screens.PassageCrossReferences
import com.example.ui.screens.SearchGroupPreview
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.VerseSheet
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
import org.robolectric.annotation.GraphicsMode
import java.util.Collections

/**
 * Every switch of the phase-2 reading work, turned off, gives back what 2.6.15 showed for a fixed verse,
 * passage, chapter and search: the same words in the same order, read the 2.6.15 way (during composition,
 * so the first frame already holds them and nothing is read off the main thread). The expected words come
 * from the repository the way 2.6.15 asked for them, and the same screen with the switches on must show
 * the same once its reads arrive.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class ReadingSwitchesOffUiTest {
    @get:Rule val compose = createComposeRule()
    private val repo = CatholicDataRepository(ApplicationProvider.getApplicationContext())
    private val john = BibleData.catholicCanonBooks.first { it.id == "joh" }
    private val offThread = Collections.synchronizedList(ArrayList<List<Any?>>())

    @Before fun off() {
        CrossReferenceTuning.restoreDefaults()
        CrossReferenceTuning.asyncViews = false
        CrossReferenceTuning.lightFocus = false
        CrossReferenceTuning.reuseChapters = false
        SearchTuning.latestOnly = false
        // Any read off the main thread would pass through here; with the switches off, none may.
        CrossReferenceTuning.readHook = { offThread += it }
    }

    @After fun restore() {
        CrossReferenceTuning.restoreDefaults()
        SearchTuning.latestOnly = true
        SearchIndexHolder.reset()
        repo.close()
    }

    private fun on() {
        CrossReferenceTuning.restoreDefaults()
        SearchTuning.latestOnly = true
    }

    private fun verse(number: Int): BibleVerse {
        val text = repo.getChapter("joh", 3, AppLanguage.ES).verses.first { it.number == number }.text
        return BibleVerse(number = number, text = LocalizedText(text.es, text.en, text.pt))
    }

    /** Every word on screen under [tag], in tree order. */
    private fun words(tag: String): List<String> = compose.onAllNodes(
        hasAnyAncestor(hasTestTag(tag)) and SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true
    ).fetchSemanticsNodes().flatMap { node -> node.config[SemanticsProperties.Text].map { it.text } }

    private fun has(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    /** [first] composed now, then, once [flip] is called, [second] in its own place (fresh state). */
    private fun twoScreens(first: @Composable () -> Unit, second: @Composable () -> Unit): () -> Unit {
        var showSecond by mutableStateOf(false)
        compose.setContent {
            SanctaFidesTheme(reduceMotion = true) {
                Box(Modifier.fillMaxSize().testTag("screen")) { if (showSecond) second() else first() }
            }
        }
        return { showSecond = true }
    }

    private fun scrolling(content: @Composable () -> Unit): @Composable () -> Unit = {
        Column(Modifier.verticalScroll(rememberScrollState())) { content() }
    }

    @Test fun verseSheetWithTheSwitchOffShowsWhat2615ShowedInItsFirstFrame() {
        val v = verse(16)
        val references = repo.crossReferences("joh", 3, 16, AppLanguage.ES, editionId = "bundled")
        assertTrue(references.size > 12)
        val flip = twoScreens(
            scrolling { VerseSheet(repo, john, 3, v, AppLanguage.ES) {} },
            scrolling { VerseSheet(repo, john, 3, v, AppLanguage.ES) {} }
        )
        compose.waitForIdle()
        // Read during composition, as 2.6.15 did: no loading notice, nothing read off the main thread.
        assertTrue(has("cross_reference_list"))
        assertTrue(!has("cross_reference_loading"))
        assertEquals(emptyList<List<Any?>>(), offThread.toList())
        val off = words("verse_sheet")
        assertTrue(off.any { it.startsWith("${references.size} lugares ·") })
        // The list of 2.6.15: the first twelve places, strongest first.
        val listed = references.take(12).map { it.label }
        val shownList = words("cross_reference_list").filter { it in listed }
        assertEquals(listed, shownList)

        on()
        flip()
        compose.waitUntil(30_000) { has("cross_reference_list") && !has("cross_reference_loading") }
        assertEquals(off, words("verse_sheet"))
    }

    @Test fun passageSheetWithTheSwitchOffExpandsAtOnceAsIn2615() {
        val raw = "joh 3:16-18"
        val flip = twoScreens(
            scrolling { PassageCrossReferences(repo, raw, AppLanguage.ES) {} },
            scrolling { PassageCrossReferences(repo, raw, AppLanguage.ES) {} }
        )
        // The passage itself was already read off the main thread in 2.6.15; only "show all" changed.
        compose.waitUntil(30_000) { has("passage_xref_more_0") }
        compose.onNodeWithTag("passage_xref_more_0").performScrollTo().performClick()
        compose.waitForIdle()
        // 2.6.15 read the whole list in the click itself: it is there in the next frame, with no notice.
        assertTrue(has("passage_xref_0_3"))
        assertTrue(!has("passage_xref_loading_0"))
        assertEquals(emptyList<List<Any?>>(), offThread.toList())
        val all = repo.crossReferences("joh", 3, 16, AppLanguage.ES, editionId = "bundled-es")
        val off = words("passage_xref_sheet")
        assertEquals(all.map { it.label }, words("passage_xref_list_0").filter { w -> all.any { it.label == w } })

        on()
        flip()
        compose.waitUntil(30_000) { has("passage_xref_more_0") }
        compose.onNodeWithTag("passage_xref_more_0").performScrollTo().performClick()
        compose.waitUntil(30_000) { has("passage_xref_0_3") && !has("passage_xref_loading_0") }
        assertEquals(off, words("passage_xref_sheet"))
    }

    @Test @Config(qualifiers = "w891dp-h411dp-land-xhdpi")
    fun studyWithTheSwitchesOffReadsAndShowsAs2615() {
        // 2.6.15 quoted every target of the chapter web: one chapter opened per arc.
        val arcs = repo.chapterCrossReferenceFocus("joh", 3, AppLanguage.ES, "bundled").size
        CrossReferenceTuning.resetCounters()
        var verse by mutableStateOf<Int?>(null)
        val flip = twoScreens(
            { Row(Modifier.fillMaxSize()) { CrossReferenceStudy(repo, john, 3, verse, AppLanguage.ES, {}, Modifier.fillMaxSize()) } },
            { Row(Modifier.fillMaxSize()) { CrossReferenceStudy(repo, john, 3, verse, AppLanguage.ES, {}, Modifier.fillMaxSize()) } }
        )
        compose.waitForIdle()
        assertEquals(arcs, CrossReferenceTuning.chapterReads.get())
        assertTrue(!has("cross_reference_loading"))
        val places = repo.crossReferences("joh", 3, 16, AppLanguage.ES, editionId = "bundled")
        verse = 16
        compose.waitForIdle()
        // The verse's places in the first frame after the tap, strongest first.
        assertTrue(!has("cross_reference_loading"))
        val off = words("cross_reference_study")
        assertEquals(places.first().label, off.first { w -> places.any { it.label == w } })
        assertEquals(emptyList<List<Any?>>(), offThread.toList())

        on()
        flip()
        compose.waitUntil(30_000) {
            !has("cross_reference_loading") && words("cross_reference_study").contains(places.first().label)
        }
        assertEquals(off, words("cross_reference_study"))
    }

    @Test fun searchWithTheSwitchOffShowsWhat2615Showed() {
        SearchIndexHolder.reset()
        val search = GlobalSearch(repo, emptyList())
        val query = "misericordia"
        val result = SemanticsMatcher("a search result") {
            it.config.contains(SemanticsProperties.TestTag) && it.config[SemanticsProperties.TestTag].startsWith("search_result_")
        }
        fun shown() = compose.onAllNodes(result).fetchSemanticsNodes().map { it.config[SemanticsProperties.TestTag] }
        fun answered() = !has("search_loading") && shown().isNotEmpty()
        // What 2.6.15 published, asked the way it asked: the reference, the index groups, the Bible verses.
        val expected = runBlocking {
            val index = SearchSources.build(repo, AppLanguage.ES, emptyList())
            val reference = search.reference(query, AppLanguage.ES)
            val groups = index.search(query) + listOfNotNull(search.bible(query, AppLanguage.ES))
            listOfNotNull(reference?.let { "search_result_reference_${it.id}" }) +
                groups.flatMap { g -> g.results.take(SearchGroupPreview).map { "search_result_${g.type.tag}_${it.id}" } }
        }
        val flip = twoScreens({ SearchScreen(AppLanguage.ES, search) {} }, { SearchScreen(AppLanguage.ES, search) {} })
        compose.waitForIdle()
        compose.onNodeWithTag("search_field").performTextReplacement(query)
        compose.waitUntil(40_000) { answered() }
        Thread.sleep(300); compose.waitForIdle()
        val off = shown()
        assertTrue(off.isNotEmpty())
        // In the order 2.6.15 gave them (the screen lists only the rows in view).
        assertEquals(expected.filter { it in off }, off)

        on()
        flip()
        compose.waitForIdle()
        compose.onNodeWithTag("search_field").performTextReplacement(query)
        compose.waitUntil(40_000) { answered() }
        Thread.sleep(300); compose.waitForIdle()
        assertEquals(off, shown())
    }
}
