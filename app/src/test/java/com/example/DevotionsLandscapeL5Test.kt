package com.example

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.SemanticsMatcher
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.data.models.AppLanguage
import com.example.data.repository.CatholicDataRepository
import com.example.ui.screens.DoctrineAndHistoryScreen
import com.example.ui.theme.SanctaFidesTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** L5 3/7: María y Jesús in landscape phone: left column plus image grid, detail in the right pane. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "w891dp-h411dp-land-xhdpi")
class DevotionsLandscapeL5Test {
    @get:Rule val compose = createComposeRule()

    private fun setContent() {
        val repository = CatholicDataRepository(ApplicationProvider.getApplicationContext())
        compose.setContent {
            SanctaFidesTheme(designLanguage = "LUMEN", darkModeSetting = "LIGHT", reduceMotion = true) {
                DoctrineAndHistoryScreen(repository, AppLanguage.ES, initialTopTab = 1)
            }
        }
        compose.waitForIdle()
    }

    private fun cards() = compose.onAllNodes(SemanticsMatcher("a devotion card") { node ->
        node.config.contains(SemanticsProperties.TestTag) &&
            node.config[SemanticsProperties.TestTag].startsWith("devotion_card_")
    })

    @Test fun devotionsShowLeftColumnAndImageGrid() {
        setContent()
        compose.onNodeWithTag("devotions_explorer_screen").assertIsDisplayed()
        compose.onNodeWithTag("devotions_category_picker").assertIsDisplayed()
        compose.onNodeWithTag("devotions_search").assertIsDisplayed()
        compose.onNodeWithTag("devotions_region_picker").assertIsDisplayed()
        compose.onNodeWithTag("devotions_region_ALL").assertIsDisplayed()
        compose.onNodeWithTag("devotions_image_grid").assertIsDisplayed()
        cards()[0].assertIsDisplayed()
        compose.onNodeWithTag("two_pane").assertDoesNotExist()
    }

    @Test fun selectingADevotionOpensDetailInRightPaneAndRegionReturnsToGrid() {
        setContent()
        cards()[0].performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("devotions_explorer_screen").assertIsDisplayed()
        compose.onNodeWithTag("devotions_search").assertIsDisplayed()
        compose.onNodeWithTag("devotions_image_grid").assertDoesNotExist()
        compose.onNode(hasTestTag("doctrine_entry_page") or hasTestTagPrefix("devotion_detail_")).assertIsDisplayed()
        compose.onNodeWithTag("devotions_region_ALL").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("devotions_image_grid").assertIsDisplayed()
    }

    private fun hasTestTagPrefix(prefix: String) = SemanticsMatcher("tag starts with $prefix") { node ->
        node.config.contains(SemanticsProperties.TestTag) &&
            node.config[SemanticsProperties.TestTag].startsWith(prefix)
    }
}
