package com.example

import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.room.Room
import com.example.data.audio.LiturgicalTtsManager
import com.example.data.local.SanctaFidesDatabase
import com.example.data.models.AppLanguage
import com.example.data.prefs.UserPreferences
import com.example.data.prefs.UserPreferencesStore
import com.example.data.repository.CatholicDataRepository
import com.example.ui.AppDestination
import com.example.ui.MainApp
import com.example.ui.theme.DesignLanguage
import com.example.ui.theme.SanctaFidesTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Back undoes one step at a time in Coronillas, and the tutorial opens what its topic explains. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class TutorialAndChapletBackTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private fun launch(start: AppDestination) {
        val context = compose.activity.applicationContext
        val repository = CatholicDataRepository(context).apply { setLanguage(AppLanguage.ES) }
        val db = Room.inMemoryDatabaseBuilder(context, SanctaFidesDatabase::class.java).allowMainThreadQueries().build()
        val preferences = UserPreferences(
            language = AppLanguage.ES, designLanguage = DesignLanguage.CATHOLIC1.id, themePreset = UserPreferences.DEFAULT_THEME_PRESET,
            darkModeSetting = "LIGHT", fontFamilyChoice = UserPreferences.DEFAULT_FONT_FAMILY, fontSizeScale = 1f, audioNarrationSpeed = 1f,
            activeBibleTranslationId = "", isFullCccDownloaded = false, hasChosenLanguage = true, reduceMotion = true
        )
        compose.setContent {
            SanctaFidesTheme(designLanguage = preferences.designLanguage, darkModeSetting = "LIGHT", reduceMotion = true) {
                CompositionLocalProvider(LocalInspectionMode provides true) {
                    MainApp(repository, db.dao(), LiturgicalTtsManager(context), UserPreferencesStore(context), preferences, initialDestination = start)
                }
            }
        }
        compose.waitForIdle()
    }

    private fun back() { compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }; compose.waitForIdle() }

    private fun reach(tag: String) { compose.onNodeWithTag("chaplet_index").performScrollToNode(hasTestTag(tag)); compose.waitForIdle() }

    private fun waitFor(tag: String) = compose.waitUntil(10_000) { compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty() }

    @Test fun backFromAPurposeReturnsToThePurposes() {
        launch(AppDestination.PRAYERS)
        waitFor("prayers_segment_chaplets")
        compose.onNodeWithTag("prayers_segment_chaplets").performClick()
        waitFor("chaplet_index")
        reach("chaplet_purpose_healing")
        compose.onNodeWithTag("chaplet_purpose_healing").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("chaplet_purpose_healing").assertDoesNotExist()
        back()
        reach("chaplet_purpose_healing")
    }

    /** The bars are known to the screen, not to the lesson's own window: the buttons still clear them. */
    @Test fun theLessonButtonsStayAboveTheNavigationBar() {
        launch(AppDestination.TUTORIAL_GUIDED)
        com.example.LandscapeInsetsHarness.dispatch(compose.activity, 891)
        compose.waitForIdle()
        waitFor("tutorial_continue")
        compose.onNodeWithTag("tutorial_continue").performClick()
        waitFor("tutorial_step_next")
        compose.onNodeWithTag("tutorial_step_next").performClick()
        compose.waitForIdle()
        for (tag in listOf("tutorial_previous", "tutorial_step_next")) {
            val bottom = compose.onNodeWithTag(tag).fetchSemanticsNode().boundsInWindow.bottom / compose.density.density
            assertTrue("$tag ends at $bottom dp of 891", bottom <= 891 - 44)
        }
    }

    @Test fun aSettingOpensItsOwnSheetFromTheTutorial() {
        launch(AppDestination.TUTORIAL_TEXT)
        waitFor("tutorial_topic_tabs")
        compose.onNode(hasScrollToNodeAction() and hasAnyAncestor(hasTestTag("tutorial_text_screen"))).performScrollToNode(hasTestTag("tutorial_topic_appearance"))
        compose.onNodeWithTag("tutorial_topic_appearance").performClick()
        waitFor("tutorial_page_appearance")
        compose.onNodeWithTag("tutorial_page_appearance").performScrollToNode(hasTestTag("tutorial_next"))
        compose.onNodeWithTag("tutorial_open").assertIsDisplayed().performClick()
        waitFor("gui_customizer_sheet")
    }
}
