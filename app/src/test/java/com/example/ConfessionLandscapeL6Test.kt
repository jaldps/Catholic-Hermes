package com.example

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.semantics.SemanticsActions
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.data.models.AppLanguage
import com.example.ui.confession.ConfessionScreen
import com.example.ui.theme.SanctaFidesTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Confession presents the same three working destinations in landscape. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "w891dp-h411dp-land-xhdpi")
class ConfessionLandscapeL6Test {
    @get:Rule val compose = createComposeRule()

    @Test fun tabsShowThePrivateListWithEraseAndTheSacramentGuide() {
        compose.setContent {
            SanctaFidesTheme(darkModeSetting = "LIGHT", reduceMotion = true) {
                ConfessionScreen(AppLanguage.ES)
            }
        }
        val screen = compose.onNodeWithTag("confession_screen")
        fun selectTab(label: String) {
            screen.performScrollToNode(hasTestTag("confession_tabs"))
            compose.onNode(hasText(label) and hasClickAction())
                .performSemanticsAction(SemanticsActions.OnClick)
                .assertIsSelected()
        }
        compose.waitUntil(15_000) {
            runCatching { screen.performScrollToNode(hasTestTag("confession_section_c1")) }.isSuccess
        }
        val group = hasTestTag("confession_section_c1")
        compose.onNode((group or hasAnyAncestor(group)) and hasClickAction(), useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.OnClick)
        val question = hasTestTag("confession_question_single:c1:0")
        screen.performScrollToNode(question)
        compose.onNode(question).performSemanticsAction(SemanticsActions.OnClick)
        selectTab("Mi lista")
        compose.onNodeWithTag("confession_finish_erase").assertIsDisplayed()
        screen.performScrollToNode(hasTestTag("confession_selected_single:c1:0"))
        compose.onNodeWithTag("confession_selected_single:c1:0").assertIsDisplayed()
        selectTab("Sacramento")
        screen.performScrollToNode(hasTestTag("confession_guide"))
        compose.onNodeWithTag("confession_guide").assertIsDisplayed()
    }
}
