package com.example

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.foundation.clickable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.focus.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.data.audio.AmbienceChannel
import com.example.data.audio.OratoryAmbience
import com.example.data.audio.OratoryCompany
import com.example.data.models.AppLanguage
import com.example.ui.components.*
import com.example.ui.design.AppDetailHeader
import com.example.ui.design.AppScaffold
import com.example.ui.design.LocalHeaderGuest
import com.example.ui.theme.SanctaFidesTheme
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** The two ways «Mi oratorio» accompanies a prayer: the candle in the header, and candlelight. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class MiniCandleTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private var step by mutableIntStateOf(0)
    private var there by mutableStateOf(true)
    private var paragraphs = 1
    private var tall = 60
    private var from by mutableStateOf<Int?>(null)
    private lateinit var focus: FocusManager
    private lateinit var input: InputModeManager
    private var pageFocused = false

    @Before fun sound() {
        OratoryAmbience.audible = false
        OratoryAmbience.chooseCompany(OratoryCompany.HEADER)
        OratoryAmbience.showMiniCandle(true)
        OratoryAmbience.set("music", AmbienceChannel("vidi", 45, true))
    }

    @After fun silence() { OratoryAmbience.off(); OratoryAmbience.chooseCompany(OratoryCompany.HEADER) }

    private fun show() = compose.setContent { Prayer() }

    @Composable private fun Prayer() {
        focus = LocalFocusManager.current; input = LocalInputModeManager.current
        SanctaFidesTheme(designLanguage = "CATHOLIC1", darkModeSetting = "LIGHT", reduceMotion = true) {
            val companion = rememberOratoryCompanion()
            CompositionLocalProvider(LocalHeaderGuest provides rememberHeaderCandle(AppLanguage.ES, companion)) {
                AppScaffold(title = "Oración", navItems = emptyList(), selectedNavIndex = 0, onNavSelected = {}, onBack = {}) {
                    if (there) {
                        val candle = rememberCandlelight()
                        Column(Modifier.fillMaxSize()) { AppDetailHeader(title = "Oración"); Text("Página", Modifier.testTag("page").onFocusChanged { pageFocused = it.isFocused }.clickable { }) }
                        CandlelightPrayer(candle, AppLanguage.ES, CandlelightPage(
                            key = step, artAsset = null, title = "Paso $step", byParagraph = paragraphs > 1,
                            parts = List(paragraphs) { i -> CandlePart(i) { Text("Párrafo $i", Modifier.height(tall.dp)) } },
                            onPrevious = if (step > 0) ({ step-- }) else null, onNext = if (step < 2) ({ step++ }) else null, onRestart = { from = step; step = 0 }, onUndoRestart = from?.takeIf { step == 0 }?.let { { step = it; from = null } },
                            onListen = {}
                        ))
                    }
                    OratoryCompanionLayer(AppLanguage.ES, companion)
                }
            }
        }
    }

    private fun tapText() { compose.onNodeWithTag("candlelight").performTouchInput { click(Offset(centerX, height * 0.5f)) }; compose.waitForIdle() }

    @Test fun theCandleInTheHeaderOpensItsCardAndTheCardKeepsTheChoice() {
        show()
        compose.onNodeWithTag("candlelight").assertDoesNotExist()
        compose.onNodeWithTag("mini_candle").assertHeightIsAtLeast(48.dp).performClick()
        compose.onNodeWithTag("mini_candle_pause").performClick()
        assertFalse(OratoryAmbience.state.value.sounding)
        // Choosing candlelight on a prayer shows it at once.
        compose.onNodeWithTag("oratory_company_candlelight").performClick()
        compose.waitForIdle()
        assertEquals(OratoryCompany.CANDLELIGHT, OratoryAmbience.company.value)
        compose.onNodeWithTag("candlelight").assertExists()
        compose.onNodeWithTag("mini_candle_sheet").assertDoesNotExist()
        // The page is behind, out of reach.
        compose.onNodeWithTag("page").assertDoesNotExist()
    }

    @Test fun outsideTheCardClosesItAndTurningOffTakesTheCandleAway() {
        show()
        compose.onNodeWithTag("mini_candle").performClick()
        compose.onNodeWithTag("mini_candle_sheet").performTouchInput { click(Offset(centerX, height - 20f)) }
        compose.waitForIdle()
        compose.onNodeWithTag("mini_candle_sheet").assertDoesNotExist()
        compose.onNodeWithTag("mini_candle").performClick()
        compose.onNodeWithTag("mini_candle_off").performClick()
        compose.waitForIdle()
        assertFalse(OratoryAmbience.state.value.active)
        compose.onNodeWithTag("mini_candle").assertDoesNotExist()
    }

    @Test fun whoeverChoseCandlelightEntersThePrayerInItAndCanLeave() {
        OratoryAmbience.chooseCompany(OratoryCompany.CANDLELIGHT)
        show()
        compose.onNodeWithTag("candlelight").assertExists()
        compose.onNodeWithTag("candlelight_close").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("candlelight").assertDoesNotExist()
        compose.onNodeWithTag("page").assertExists()
        // Coming back to a prayer lights it again.
        there = false; compose.waitForIdle(); there = true; compose.waitForIdle()
        compose.onNodeWithTag("candlelight").assertExists()
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()
        compose.onNodeWithTag("candlelight").assertDoesNotExist()
    }

    @Test fun aTapGoesOnThroughTheParagraphsThenTheStepsAndNeverPastTheEnd() {
        paragraphs = 3
        OratoryAmbience.chooseCompany(OratoryCompany.CANDLELIGHT)
        show()
        repeat(2) { tapText() }
        assertEquals(0, step)
        tapText()
        assertEquals(1, step)
        repeat(12) { tapText() }
        assertEquals(2, step)
        compose.mainClock.advanceTimeBy(1_000)
        compose.onNodeWithTag("candlelight_finish").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("candlelight").assertDoesNotExist()
    }

    @OptIn(ExperimentalComposeUiApi::class)
    @Test fun theKeyboardStaysInTheCandlelight() {
        show()
        compose.runOnUiThread { input.requestInputMode(InputMode.Keyboard) }
        fun walk(): Boolean { var seen = false; repeat(12) { compose.runOnUiThread { focus.moveFocus(FocusDirection.Next) }; compose.waitForIdle(); seen = seen || pageFocused }; return seen }
        assertTrue(walk())
        compose.onNodeWithTag("mini_candle").performClick()
        compose.onNodeWithTag("oratory_company_candlelight").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("candlelight").assertExists()
        assertFalse(walk())
        compose.onNodeWithTag("candlelight_close").assertExists()
    }

    @Test fun turningThePhoneKeepsTheParagraphInHand() {
        paragraphs = 12
        OratoryAmbience.chooseCompany(OratoryCompany.CANDLELIGHT)
        val turn = StateRestorationTester(compose)
        turn.setContent { Prayer() }
        fun place() = compose.onNodeWithText("Párrafo 6").getUnclippedBoundsInRoot().top.value
        repeat(6) { tapText() }
        val before = place()
        turn.emulateSavedInstanceStateRestore()
        compose.waitForIdle()
        compose.onNodeWithTag("candlelight").assertExists()
        assertEquals(before, place(), 2f)
    }

    @Test @Config(qualifiers = "w800dp-h360dp-land-xhdpi") fun lyingDownTheControlsStayBesideTheText() {
        OratoryAmbience.chooseCompany(OratoryCompany.CANDLELIGHT)
        show()
        compose.mainClock.autoAdvance = false
        compose.onNodeWithTag("candlelight_candle").performClick()
        compose.mainClock.advanceTimeBy(500)
        val controls = compose.onNodeWithTag("candlelight_controls").getUnclippedBoundsInRoot()
        assertTrue(controls.right < compose.onNodeWithText("Párrafo 0").getUnclippedBoundsInRoot().left)
        assertTrue(controls.top > 40.dp)
        for (key in listOf("candlelight_previous", "candlelight_listen", "candlelight_next")) compose.onNodeWithTag(key).assertWidthIsAtLeast(48.dp)
        // The first page has nothing before it: the button waits, dimmed.
        compose.onNodeWithTag("candlelight_previous").assertIsNotEnabled()
    }

    @Test fun byStepsTheKeysStayInSightAndDoWhatTheySay() {
        OratoryAmbience.chooseCompany(OratoryCompany.CANDLELIGHT)
        show()
        for (key in listOf("restart", "previous", "next", "listen")) compose.onNodeWithTag("candlelight_step_$key").assertWidthIsAtLeast(48.dp).assertHeightIsAtLeast(48.dp)
        // Nothing before the first step: a tap there does not go on either.
        compose.onNodeWithTag("candlelight_step_previous").assertIsNotEnabled().performTouchInput { click() }
        assertEquals(0, step)
        repeat(2) { compose.onNodeWithTag("candlelight_step_next").performClick() }
        assertEquals(2, step)
        compose.onNodeWithTag("candlelight_step_previous").performClick()
        assertEquals(1, step)
        compose.onNodeWithTag("candlelight_step_restart").performClick()
        assertEquals(0, step)
        // Pressed by mistake, it is undone in the same place.
        compose.onNodeWithTag("candlelight_step_undo").performClick()
        assertEquals(1, step)
        compose.onNodeWithTag("candlelight_step_restart").assertExists()
        // The candle's own controls take their place.
        compose.mainClock.autoAdvance = false
        compose.onNodeWithTag("candlelight_candle").performClick()
        compose.mainClock.advanceTimeBy(500)
        compose.onNodeWithTag("candlelight_steps").assertDoesNotExist()
    }

    @Test fun nextNeverSkipsWhatIsStillBelow() {
        tall = 1100
        OratoryAmbience.chooseCompany(OratoryCompany.CANDLELIGHT)
        show()
        step = 1
        compose.waitForIdle()
        compose.onNodeWithTag("candlelight_step_next").performClick()
        compose.waitForIdle()
        assertEquals(1, step)
        var taps = 0
        while (step == 1 && taps++ < 5) { compose.onNodeWithTag("candlelight_step_next").performClick(); compose.waitForIdle() }
        assertEquals(2, step)
        // On the last step it still brings what closes the prayer, and only then rests.
        compose.onNodeWithTag("candlelight_step_next").assertIsEnabled()
        repeat(6) { compose.onNodeWithTag("candlelight_step_next").performClick(); compose.waitForIdle() }
        compose.onNodeWithTag("candlelight_step_next").assertIsNotEnabled()
        compose.onNodeWithTag("candlelight_finish").assertIsDisplayed()
    }

    @Test fun theCandleBringsTheControls() {
        OratoryAmbience.chooseCompany(OratoryCompany.CANDLELIGHT)
        show()
        compose.mainClock.autoAdvance = false
        compose.onNodeWithTag("candlelight_controls").assertDoesNotExist()
        compose.onNodeWithTag("candlelight_candle").performClick()
        compose.mainClock.advanceTimeBy(500)
        compose.onNodeWithTag("candlelight_controls").assertExists()
        compose.onNodeWithTag("candlelight_next").performClick()
        compose.mainClock.advanceTimeBy(500)
        assertEquals(1, step)
        compose.mainClock.advanceTimeBy(7_000)
        compose.onNodeWithTag("candlelight_controls").assertDoesNotExist()
    }
}
