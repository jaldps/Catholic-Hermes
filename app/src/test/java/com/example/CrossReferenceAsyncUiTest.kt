package com.example

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.data.models.AppLanguage
import com.example.data.models.BibleVerse
import com.example.data.models.LocalizedText
import com.example.data.repository.BibleData
import com.example.data.repository.CatholicDataRepository
import com.example.data.xref.CrossReferenceTuning
import com.example.data.xref.VerseRef
import com.example.ui.screens.CrossReferenceStudy
import com.example.ui.screens.PassageCrossReferences
import com.example.ui.screens.VerseSheet
import com.example.ui.theme.SanctaFidesTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.util.Collections
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

/**
 * The verse sheet, the landscape study and the passage sheet read their references off the main thread:
 * the verse is there while they load, a read held back for an earlier verse, language or citation never
 * shows in the later one, and the study's chapter web opens no chapter to draw its arcs.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class CrossReferenceAsyncUiTest {
    @get:Rule val compose = createComposeRule()
    private val repo = CatholicDataRepository(ApplicationProvider.getApplicationContext())
    private val john = BibleData.catholicCanonBooks.first { it.id == "joh" }
    private val held = CountDownLatch(1)

    @Before fun defaults() = CrossReferenceTuning.restoreDefaults()
    @After fun close() {
        held.countDown()
        CrossReferenceTuning.restoreDefaults()
        repo.close()
    }

    /** Holds back every read whose selection matches [hold] until [held] is released. */
    private fun holdReads(hold: (List<Any?>) -> Boolean) {
        CrossReferenceTuning.readHook = { key -> if (hold(key)) held.await(30, TimeUnit.SECONDS) }
    }

    private fun verse(number: Int, language: AppLanguage = AppLanguage.ES): BibleVerse {
        val text = repo.getChapter("joh", 3, language).verses.first { it.number == number }.text
        return BibleVerse(number = number, text = LocalizedText(text.es, text.en, text.pt))
    }

    private fun sheet(content: @androidx.compose.runtime.Composable () -> Unit) = compose.setContent {
        SanctaFidesTheme(reduceMotion = true) { Column(Modifier.verticalScroll(rememberScrollState())) { content() } }
    }

    private fun waitFor(tag: String) = compose.waitUntil(30_000) { compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty() }
    private fun waitForText(text: String) = compose.waitUntil(30_000) {
        compose.onAllNodesWithText(text, substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
    }
    private fun count(text: String) = compose.onAllNodesWithText(text, substring = true, useUnmergedTree = true).fetchSemanticsNodes().size

    /** Lets a released read finish, so a stale answer would have had every chance to show. */
    private fun settle() {
        repeat(3) { Thread.sleep(200); compose.waitForIdle() }
    }

    @Test fun theVerseAndItsActionsAreThereWhileItsReferencesLoad() {
        holdReads { VerseRef("joh", 3, 16) in it }
        val v = verse(16)
        sheet { VerseSheet(repo, john, 3, v, AppLanguage.ES) {} }
        compose.waitForIdle()
        compose.onNodeWithText(v.text.es.take(40), substring = true).assertExists()
        compose.onNodeWithTag("verse_copy").assertExists()
        compose.onNodeWithTag("verse_share").assertExists()
        assertEquals(1, count("Cargando contenido"))
        compose.onNodeWithTag("cross_reference_list").assertDoesNotExist()
        held.countDown()
        waitFor("cross_reference_list")
        assertEquals(0, count("Cargando contenido"))
        val n = repo.crossReferenceTargets("joh", 3, 16, AppLanguage.ES, editionId = "bundled").size
        assertEquals(1, count("$n lugares ·"))
        // A verse sheet never asks for the whole-Bible web.
        assertEquals(0, CrossReferenceTuning.atlasReads.get())
    }

    @Test fun aReadHeldForAnEarlierVerseNeverShowsInTheNextOne() {
        fun size(v: Int) = repo.crossReferenceTargets("joh", 3, v, AppLanguage.ES, editionId = "bundled").size
        val next = (17..21).first { size(it) != size(16) && size(it) > 0 }
        val expected = repo.crossReferences("joh", 3, next, AppLanguage.ES, editionId = "bundled")
        holdReads { VerseRef("joh", 3, 16) in it }
        var shown by mutableStateOf(16)
        sheet { VerseSheet(repo, john, 3, verse(shown), AppLanguage.ES) {} }
        compose.waitForIdle()
        shown = next
        waitFor("cross_reference_list")
        held.countDown()
        settle()
        assertNotEquals(size(16), size(next))
        assertEquals(0, count("${size(16)} lugares ·"))
        assertEquals(1, count("${size(next)} lugares ·"))
        assertEquals(1, count(expected.first().label))
    }

    @Test fun tenQuickVerseChangesShowOnlyTheLastVerse() {
        fun size(v: Int) = repo.crossReferenceTargets("joh", 3, v, AppLanguage.ES, editionId = "bundled").size
        val visited = (7..16).toList()
        val last = visited.last()
        // Every read but the last verse's is held until all ten changes are made, then released at once.
        holdReads { key -> key.any { it is VerseRef && it.verse != last } }
        var shown by mutableStateOf(visited.first())
        sheet { VerseSheet(repo, john, 3, verse(shown), AppLanguage.ES) {} }
        for (v in visited.drop(1)) {
            shown = v
            compose.waitForIdle()
        }
        waitFor("cross_reference_list")
        held.countDown()
        settle()
        assertEquals(1, count("${size(last)} lugares ·"))
        for (v in visited.dropLast(1).filter { size(it) != size(last) }) assertEquals("joh 3:$v", 0, count("${size(v)} lugares ·"))
        val expected = repo.crossReferences("joh", 3, last, AppLanguage.ES, editionId = "bundled")
        assertTrue(count(expected.first().label) >= 1)
        assertEquals(0, count("Cargando contenido"))
    }

    @Test fun aLanguageChangeDuringTheReadShowsOnlyTheNewLanguage() {
        holdReads { AppLanguage.ES in it }
        var language by mutableStateOf(AppLanguage.ES)
        val v = verse(16)
        sheet { VerseSheet(repo, john, 3, v, language) {} }
        compose.waitForIdle()
        language = AppLanguage.EN
        waitFor("cross_reference_list")
        held.countDown()
        settle()
        assertEquals(0, count("lugares ·"))
        assertEquals(1, count("places ·"))
        // English labels use a colon; no Spanish label ("Romanos 5,8") is left in the list.
        assertEquals(0, count("Romanos"))
    }

    @Test @Config(qualifiers = "w891dp-h411dp-land-xhdpi")
    fun theStudyChapterWebOpensNoChapterBeforeAVerseIsChosen() {
        val started = Collections.synchronizedList(ArrayList<List<Any?>>())
        CrossReferenceTuning.readHook = { started += it }
        // The base, for comparison: the same web resolved with every target's text.
        CrossReferenceTuning.lightFocus = false
        CrossReferenceTuning.reuseChapters = false
        val arcs = repo.chapterCrossReferenceFocus("joh", 3, AppLanguage.ES, "bundled").size
        CrossReferenceTuning.resetCounters()
        var verse by mutableStateOf<Int?>(null)
        var light by mutableStateOf(false)
        compose.setContent {
            SanctaFidesTheme(reduceMotion = true) {
                Row(Modifier.fillMaxSize()) {
                    // A new panel each time the switch flips, as when the study is opened again.
                    if (light) CrossReferenceStudy(repo, john, 3, verse, AppLanguage.ES, {}, Modifier.fillMaxSize())
                    else CrossReferenceStudy(repo, john, 3, verse, AppLanguage.ES, {}, Modifier.fillMaxSize())
                }
            }
        }
        compose.waitUntil(30_000) { CrossReferenceTuning.chapterReads.get() == arcs }
        settle()
        val before = CrossReferenceTuning.chapterReads.get()
        println("F2B-MEDIDA estudio Juan 3 sin versiculo (UI): capitulos abiertos antes=$before")

        CrossReferenceTuning.restoreDefaults()
        CrossReferenceTuning.readHook = { started += it }
        started.clear()
        light = true
        waitForText("Cada arco une")
        compose.waitUntil(30_000) { started.any { "focus" in it } }
        settle()
        val after = CrossReferenceTuning.chapterReads.get()
        println("F2B-MEDIDA estudio Juan 3 sin versiculo (UI): capitulos abiertos despues=$after (arcos=$arcs)")
        assertEquals(arcs, before)
        assertEquals(0, after)

        // Choosing a verse opens only the chapters its listed places are quoted from, each once.
        val places = repo.crossReferences("joh", 3, 16, AppLanguage.ES, editionId = "bundled")
        CrossReferenceTuning.resetCounters()
        verse = 16
        waitForText(places.first().label)
        settle()
        assertEquals(places.map { it.reference.target.bookId to it.reference.target.chapter }.distinct().size, CrossReferenceTuning.chapterReads.get())
    }

    @Test fun showAllAskedForAnEarlierCitationNeverExpandsTheNextOne() {
        holdReads { VerseRef("joh", 3, 16) in it }
        var raw by mutableStateOf("joh 3:16-18")
        sheet { PassageCrossReferences(repo, raw, AppLanguage.ES) {} }
        waitFor("passage_xref_more_0")
        compose.onNodeWithTag("passage_xref_more_0").performScrollTo().performClick()
        compose.waitForIdle()
        val label = repo.passageCrossReferences("rom 8:28-30", AppLanguage.ES, "bundled-es").label
        raw = "rom 8:28-30"
        waitForText(label)
        waitFor("passage_xref_0_0")
        held.countDown()
        settle()
        // The new citation's first verse still lists its strongest three, not John 3:16's whole list.
        compose.onAllNodesWithTag("passage_xref_0_3").assertCountEquals(0)
        compose.onNodeWithTag("passage_xref_0_2").assertExists()
    }
    @Test fun showAllSaysItIsLoadingAndOffersARetryWhenItFails() {
        val failing = AtomicBoolean(true)
        // Only the full list of John 3:16 passes here (the passage itself is read without the hook).
        CrossReferenceTuning.readHook = { key ->
            if (VerseRef("joh", 3, 16) in key) {
                held.await(30, TimeUnit.SECONDS)
                if (failing.get()) throw IllegalStateException("read failed in the test")
            }
        }
        sheet { PassageCrossReferences(repo, "joh 3:16-18", AppLanguage.ES) {} }
        waitFor("passage_xref_more_0")
        compose.onNodeWithTag("passage_xref_more_0").performScrollTo().performClick()
        compose.waitForIdle()
        // While it loads: the notice under the verse, in place of "show all".
        compose.onNodeWithTag("passage_xref_loading_0").assertExists()
        assertEquals(1, count("Cargando contenido"))
        compose.onNodeWithTag("passage_xref_more_0").assertDoesNotExist()
        held.countDown()
        waitForText("No se pudo cargar")
        compose.onNodeWithTag("passage_xref_0_3").assertDoesNotExist()
        // The strongest three are still listed while the retry is offered.
        compose.onNodeWithTag("passage_xref_0_2").assertExists()
        failing.set(false)
        compose.onNode(hasText("Reintentar") and hasAnyAncestor(hasTestTag("passage_xref_loading_0")), useUnmergedTree = true)
            .performScrollTo().performClick()
        waitFor("passage_xref_0_3")
        settle()
        compose.onNodeWithTag("passage_xref_loading_0").assertDoesNotExist()
        assertEquals(0, count("No se pudo cargar"))
        // The whole list, down to its last place.
        val all = repo.crossReferences("joh", 3, 16, AppLanguage.ES, editionId = "bundled-es")
        compose.onNodeWithTag("passage_xref_0_${all.size - 1}").assertExists()
        compose.onNodeWithTag("passage_xref_0_${all.size}").assertDoesNotExist()
    }

    @Test @Config(qualifiers = "w891dp-h411dp-land-xhdpi")
    fun theStudyKeepsTheArcsOnScreenUntilTheNextVersesArrive() {
        fun arcs(v: Int) = repo.crossReferenceTargets("joh", 3, v, AppLanguage.ES, editionId = "bundled").map { VerseRef("joh", 3, v) to it.target }
        val first = arcs(16)
        val next = (17..21).first { arcs(it).isNotEmpty() && arcs(it) != first }
        val drawn = Collections.synchronizedList(ArrayList<List<Pair<VerseRef, VerseRef>>>())
        CrossReferenceTuning.focusDrawn = { drawn += it }
        var verse by mutableStateOf(16)
        compose.setContent {
            SanctaFidesTheme(reduceMotion = true) {
                Row(Modifier.fillMaxSize()) { CrossReferenceStudy(repo, john, 3, verse, AppLanguage.ES, {}, Modifier.fillMaxSize()) }
            }
        }
        compose.waitUntil(30_000) { drawn.lastOrNull() == first }
        // The next verse's arcs are held back; meanwhile the panel keeps the arcs it had, never none.
        holdReads { key -> "focus" in key && key.last() == next }
        drawn.clear()
        verse = next
        compose.waitForIdle()
        settle()
        assertTrue(drawn.isNotEmpty())
        assertEquals(emptyList<Int>(), drawn.filter { it.isEmpty() }.map { it.size })
        assertEquals(first, drawn.last())
        held.countDown()
        compose.waitUntil(30_000) { drawn.lastOrNull() == arcs(next) }
        assertEquals(emptyList<Int>(), drawn.filter { it.isEmpty() }.map { it.size })
    }
}
