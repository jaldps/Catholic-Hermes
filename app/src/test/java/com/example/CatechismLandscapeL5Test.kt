package com.example

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.data.models.AppLanguage
import com.example.data.repository.CatholicDataRepository
import com.example.ui.screens.CatechismScreen
import com.example.ui.theme.SanctaFidesTheme
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Landscape keeps the index and official offline viewer side by side. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "w891dp-h411dp-land-xhdpi")
class CatechismLandscapeL5Test {
    @get:Rule val compose = createComposeRule()
    private lateinit var repository: CatholicDataRepository
    @After fun close() { if (::repository.isInitialized) repository.close() }

    private fun show() {
        repository = CatholicDataRepository(ApplicationProvider.getApplicationContext())
        compose.setContent {
            SanctaFidesTheme(designLanguage = "APPLE", darkModeSetting = "LIGHT", reduceMotion = true) {
                CompositionLocalProvider(LocalInspectionMode provides true) {
                    CatechismScreen(repository, AppLanguage.ES)
                }
            }
        }
        compose.waitForIdle()
    }

    @Test fun catechismUsesTwoPanesWithStickySearch() {
        show()
        compose.onNodeWithTag("two_pane").assertIsDisplayed()
        compose.onNodeWithTag("list_sticky_bar").assertIsDisplayed()
        compose.onNodeWithTag("ccc_search").assertIsDisplayed()
    }

    @Test fun openingANumberKeepsTheTwoPanesAndShowsOfflineViewer() {
        show()
        compose.onAllNodes(SemanticsMatcher("editable search") { node ->
            node.config.contains(SemanticsProperties.EditableText)
        })[0].performTextInput("1324")
        val result = "catechism_search_result_1324"
        compose.onNode(hasScrollToNodeAction() and hasAnyAncestor(hasTestTag("two_pane_list")))
            .performScrollToNode(hasTestTag(result))
        compose.onNodeWithTag(result, useUnmergedTree = true).performClick()
        compose.waitUntil(10_000) { compose.onAllNodesWithTag("catechism_viewer_offline", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithTag("two_pane").assertIsDisplayed()
        compose.onNodeWithTag("two_pane_detail").assertIsDisplayed()
        compose.onNodeWithTag("catechism_viewer_title", useUnmergedTree = true).assertTextEquals("Párrafo 1324")
    }
}
