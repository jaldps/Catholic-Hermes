package com.example

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollToNode
import com.example.data.models.AppLanguage
import com.example.ui.design.AppIconSlot
import com.example.ui.moreSections
import com.example.ui.screens.MoreEntry
import com.example.ui.screens.MoreScreen
import com.example.ui.screens.MoreSection
import com.example.ui.theme.SanctaFidesTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class MoreEntriesTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun suppliedEntriesCanBeRevealedInPortrait() = checkEntries("more_screen")

    @Test
    @Config(qualifiers = "w891dp-h411dp-land-xhdpi")
    fun suppliedEntriesCanBeRevealedInLandscape() = checkEntries("more_sections_grid")

    private fun checkEntries(scrollTag: String) {
        val language = AppLanguage.ES
        // Keep the production entries and verify the fallback for caller-defined destinations.
        val sections = moreSections(language) {} + MoreSection(
            "Otros recursos",
            listOf(MoreEntry("Recurso de ejemplo", AppIconSlot.MORE, "more_test_resource", onOpen = {}))
        )
        compose.setContent { SanctaFidesTheme(reduceMotion = true) { MoreScreen(language, sections) } }
        val list = compose.onNodeWithTag(scrollTag)
        for (entry in sections.flatMap { it.entries }) {
            if (entry.tag != "nav_search" || scrollTag == "more_screen") {
                list.performScrollToNode(hasTestTag(entry.tag))
            }
            compose.onNodeWithTag(entry.tag).assertIsDisplayed().assertHasClickAction()
        }
    }
}
