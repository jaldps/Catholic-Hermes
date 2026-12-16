package com.example

import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.example.data.audio.LiturgicalTtsManager
import com.example.data.audio.RecitationVoiceMode
import com.example.data.models.AppLanguage
import com.example.data.repository.CatholicDataRepository
import com.example.ui.screens.RosaryScreen
import com.example.ui.theme.SanctaFidesTheme
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w891dp-h411dp-land-xhdpi")
class RosaryLandscapeSheetTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private var voice: LiturgicalTtsManager? = null
    private var repository: CatholicDataRepository? = null
    @After fun close() { voice?.release(); repository?.close() }
    private fun launch(width: Int = 891, height: Int = 411, scale: Float = 1f, identity: String = "CATHOLIC1") {
        landscapeViewport(compose, compose.activity, width, height)
        val repo = CatholicDataRepository(compose.activity).also { repository = it }
        val audio = LiturgicalTtsManager(compose.activity).also { voice = it }
        compose.activity.getSharedPreferences("unfinished_prayer_session", 0).edit().clear().putInt("rosary_step", 10).apply()
        compose.setContent { SanctaFidesTheme(designLanguage = identity, fontScale = scale, reduceMotion = true) {
            CompositionLocalProvider(LocalInspectionMode provides true) { RosaryScreen(repo, audio, AppLanguage.ES) }
        } }
        compose.runOnUiThread { LandscapeInsetsHarness.dispatch(compose.activity, height) }; compose.waitForIdle()
    }
    @Test fun optionsAreWideAndVoicesAreThreeAccessibleVerticalRows() {
        launch()
        compose.onNodeWithTag("rosary_options_button").performClick()
        compose.runOnUiThread { LandscapeInsetsHarness.dispatch(compose.activity, 411) }; compose.waitForIdle()
        val box = compose.onNodeWithTag("rosary_options_sheet").getUnclippedBoundsInRoot()
        assertEquals(891f * .66f, (box.right - box.left).value, 1f)
        compose.onNodeWithTag("rosary_voice_mode_picker").assertIsDisplayed()
        val rows = compose.onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton)).fetchSemanticsNodes()
        assertEquals(3, rows.size)
        rows.forEach { assertTrue(it.size.height / compose.density.density >= 44f) }
        repeat(3) { i ->
            compose.onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton))[i]
                .assertIsDisplayed().assertHasClickAction()
        }
        compose.onNodeWithText("Respuesta").performClick()
        compose.runOnIdle { assertEquals(RecitationVoiceMode.FEMALE, voice!!.voiceMode.value) }
        compose.onNodeWithTag("rosary_large_bead_feedback").performScrollTo().assertIsDisplayed()
        val instructions = compose.onNodeWithTag("prayer_instructions_toggle").performScrollTo().assertIsDisplayed()
        val before = instructions.fetchSemanticsNode().config[SemanticsProperties.ToggleableState]
        instructions.performTouchInput { click() }
        instructions.assert(SemanticsMatcher.expectValue(SemanticsProperties.ToggleableState,
            if (before == ToggleableState.On) ToggleableState.Off else ToggleableState.On))
        compose.onNodeWithTag("rosary_reading_settings").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("other_chaplets_segment").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("sheet_close").performClick()
        compose.onNodeWithTag("rosary_options_sheet").assertDoesNotExist()
        compose.onNodeWithTag("next_bead_button").assertIsDisplayed()
    }
    @Test fun optionsViewportAt891x411() = checkIndependentColumns(891, 411, 1f, "CATHOLIC1")

    @Test fun optionsViewportAt800x360WithLargeTextAndLegacyTheme() =
        checkIndependentColumns(800, 360, 1.3f, "SANCTUARY")

    @Test fun portraitOptionsKeepTheirOrdinaryScrollingBody() {
        launch(411, 891)
        compose.onNodeWithTag("rosary_options_button").performClick()
        compose.onNodeWithTag("rosary_options_voice_viewport").assertDoesNotExist()
        compose.onNodeWithTag("rosary_voice_mode_picker").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("sheet_close").performClick()
        compose.onNodeWithTag("next_bead_button").assertIsDisplayed()
    }

    private fun checkIndependentColumns(width: Int, height: Int, scale: Float, identity: String) {
        launch(width, height, scale, identity)
        val title = compose.onNodeWithTag("current_prayer_title").fetchSemanticsNode().config[SemanticsProperties.Text]
        compose.onNodeWithTag("rosary_options_button").performClick()
        compose.runOnUiThread { LandscapeInsetsHarness.dispatch(compose.activity, height) }
        compose.waitForIdle()

        val panel = compose.onNodeWithTag("rosary_options_sheet").getUnclippedBoundsInRoot()
        val scrollable = hasAnyAncestor(hasTestTag("rosary_options_sheet")) and
            SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange)
        compose.onAllNodes(scrollable, useUnmergedTree = true).assertCountEquals(2)

        val viewport = compose.onNodeWithTag("rosary_options_voice_viewport", useUnmergedTree = true)
            .getUnclippedBoundsInRoot()
        val picker = compose.onNodeWithTag("rosary_voice_mode_picker", useUnmergedTree = true)
            .getUnclippedBoundsInRoot()
        assertTrue(picker.left >= viewport.left && picker.right <= viewport.right)
        assertTrue(picker.top >= viewport.top && picker.bottom <= viewport.bottom)
        assertEquals(panel.top.value + 56f, viewport.top.value, 1f)
        assertEquals(panel.bottom.value, viewport.bottom.value, 1f)

        val options = compose.onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton))
        options.assertCountEquals(3)
        repeat(3) { options[it].assertHasClickAction().assertIsDisplayed() }
        run {
            val dir = File("build/screenshots/novena-r2-final")
            val label = "rosary_options_${width}x${height}_s$scale"
            fun coords(rect: androidx.compose.ui.unit.DpRect) =
                listOf(rect.left.value, rect.top.value, rect.right.value, rect.bottom.value)
            dir.mkdirs()
            File(dir, "$label.csv").writeText(
                "element,left_dp,top_dp,right_dp,bottom_dp\n" +
                    listOf("panel" to panel, "viewport" to viewport, "picker" to picker).joinToString("\n", postfix = "\n") { (tag, rect) ->
                        "$tag,${coords(rect).joinToString(",")}"
                    }
            )
            landscapeCapture(compose, compose.activity, width, height, File(dir, "$label.png"))
        }
        options[2].performClick().assertIsSelected()
        compose.onNodeWithTag("rosary_reading_settings").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("sheet_close").performClick()
        compose.onNodeWithTag("current_prayer_title")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Text, title))
    }

    @Test fun mysteriesStayNormalAndTheFullMysteryUsesTheWideSheet() {
        launch()
        compose.onNodeWithTag("rosary_mystery_picker").performScrollTo().performClick()
        val normal = compose.onNodeWithTag("rosary_mysteries_sheet").getUnclippedBoundsInRoot()
        assertEquals(445.5f, (normal.right - normal.left).value, 1f)
        compose.onNodeWithTag("sheet_close").performClick()
        compose.onNodeWithTag("rosary_view_mystery").performScrollTo().performClick()
        val wide = compose.onNodeWithTag("rosary_mystery_sheet").getUnclippedBoundsInRoot()
        assertEquals(588.06f, (wide.right - wide.left).value, 1f)
        compose.onNodeWithTag("sheet_close").assertIsDisplayed().performClick()
        compose.onNodeWithTag("next_bead_button").assertIsDisplayed()
    }
}
