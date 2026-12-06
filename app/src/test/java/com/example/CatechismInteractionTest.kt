package com.example

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import com.example.data.models.AppLanguage
import com.example.data.prefs.UserPreferencesStore
import com.example.data.repository.CatechismSourceCatalog
import com.example.data.repository.CatholicDataRepository
import com.example.ui.design.LocalPreferencesStore
import com.example.ui.screens.CatechismScreen
import com.example.ui.theme.SanctaFidesTheme
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Index, numeric navigation and the deterministic offline viewer; no network or WebView is created. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class CatechismInteractionTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val context get() = ApplicationProvider.getApplicationContext<Application>()
    private lateinit var repository: CatholicDataRepository

    @Before fun reset() { context.getSharedPreferences("catechism_reader", 0).edit().clear().commit() }
    @After fun close() {
        compose.runOnUiThread { compose.activity.setContent {} }; compose.waitForIdle()
        if (::repository.isInitialized) repository.close()
    }

    private fun show(initialParagraph: Int? = null) {
        repository = CatholicDataRepository(context).apply { setLanguage(AppLanguage.EN) }
        val store = UserPreferencesStore(context)
        compose.setContent {
            SanctaFidesTheme(designLanguage = "APPLE", darkModeSetting = "LIGHT", reduceMotion = true) {
                CompositionLocalProvider(LocalInspectionMode provides true, LocalPreferencesStore provides store) {
                    CatechismScreen(repository, AppLanguage.EN, initialParagraph)
                }
            }
        }
        compose.waitForIdle()
    }

    private fun tag(t: String) = compose.onNodeWithTag(t, useUnmergedTree = true)
    private fun waitForTag(t: String) = compose.waitUntil(10_000) {
        compose.onAllNodesWithTag(t, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
    }
    private fun click(t: String) {
        if (compose.onAllNodesWithTag(t, useUnmergedTree = true).fetchSemanticsNodes().isEmpty()) {
            compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasTestTag(t))
        }
        runCatching { tag(t).performScrollTo() }
        tag(t).performClick(); compose.waitForIdle()
    }
    private fun back() {
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()
    }
    private fun viewer(number: Int) {
        waitForTag("catechism_viewer_offline")
        tag("catechism_viewer_title").assertTextEquals("Paragraph $number")
        tag("catechism_viewer_open_browser").assertIsEnabled()
    }

    @Test fun opensOnTheIndex() {
        show()
        tag("catechism_screen").assertIsDisplayed()
        tag("catechism_hero_photo").assertExists()
        tag("ccc_search_input").assertExists()
        tag("catechism_viewer").assertDoesNotExist()
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasTestTag("ccc_index"))
        tag("catechism_part_1").assertExists()
    }

    @Test fun paragraphNumberAndTitleSearchOpenTheViewer() {
        show()
        tag("ccc_search_input").performTextInput("§1324")
        click("catechism_search_result_1324")
        viewer(1324)
        back()
        tag("ccc_search_input").performTextReplacement("Eucharist")
        click("catechism_search_result_1322")
        viewer(1322)
    }

    @Test fun unknownTitleShowsEmptyStateAndClearRestoresIndex() {
        show()
        tag("ccc_search_input").performTextInput("zzqxv")
        compose.onNodeWithText("No index results", useUnmergedTree = true).assertExists()
        click("search_clear_button")
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasTestTag("ccc_index"))
        tag("catechism_part_1").assertExists()
    }

    @Test fun goToValidatesTheNumberAndOpensExactParagraph() {
        show()
        click("catechism_goto_open")
        waitForTag("catechism_goto_sheet")
        tag("catechism_goto_input").performTextInput("9999")
        click("catechism_goto_button")
        compose.onNodeWithText("Number outside the range 1–2865.", useUnmergedTree = true).assertExists()
        tag("catechism_goto_input").performTextReplacement("2000")
        click("catechism_goto_button")
        viewer(2000)
        tag("catechism_goto_sheet").assertDoesNotExist()
    }

    @Test fun offlineRetryKeepsTheTargetAndOfficialAttribution() {
        show(initialParagraph = 1324)
        viewer(1324)
        compose.onNodeWithText("You need a connection to read the official text", useUnmergedTree = true).assertExists()
        compose.onNodeWithText("Text: Libreria Editrice Vaticana\u00A0· vatican.va", useUnmergedTree = true).assertExists()
        click("catechism_viewer_retry")
        viewer(1324)
        tag("catechism_viewer_retry_status").assertExists()
    }

    @Test fun previousAndNextFollowSourcePagesAndContinueSavesNumber() {
        show(initialParagraph = 1)
        viewer(1)
        tag("catechism_viewer_prev").assertIsNotEnabled()
        val next = CatechismSourceCatalog.bundled(context).adjacent(AppLanguage.EN, 1, true)!!.from
        click("catechism_viewer_next")
        viewer(next)
        click("catechism_viewer_prev")
        viewer(1)
        back()
        click("catechism_continue")
        viewer(1)
    }

    @Test fun lastParagraphDisablesNextPage() {
        show(initialParagraph = 2865)
        viewer(2865)
        tag("catechism_viewer_next").assertIsNotEnabled()
        tag("catechism_viewer_prev").assertIsEnabled()
    }

    @Test fun backReturnsToExpandedPartThenIndex() {
        show()
        click("catechism_part_2")
        click("ccc_node_p2s2")
        click("ccc_read_p2s2")
        viewer(1210)
        back()
        waitForTag("ccc_read_p2s2")
        back()
        click("catechism_part_2")
        waitForTag("ccc_read_p2s2")
    }
}
