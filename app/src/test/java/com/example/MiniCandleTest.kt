package com.example

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.data.audio.AmbienceChannel
import com.example.data.audio.CandlePlace
import com.example.data.audio.OratoryAmbience
import com.example.data.models.AppLanguage
import com.example.ui.components.MiniCandle
import com.example.ui.components.miniCandleTouch
import com.example.ui.theme.SanctaFidesTheme
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** The candle must not get in the way of the page it rests on. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class MiniCandleTest {
    @get:Rule val compose = createComposeRule()
    private val scroll = ScrollState(0)
    private var rowTaps = 0

    @Before fun show() {
        OratoryAmbience.audible = false
        OratoryAmbience.placeCandle(CandlePlace())
        OratoryAmbience.set("music", AmbienceChannel("vidi", 45, true))
        compose.setContent {
            SanctaFidesTheme(designLanguage = "LUMEN", darkModeSetting = "LIGHT", reduceMotion = true) {
                val touch = androidx.compose.runtime.remember { com.example.ui.components.MiniCandleTouch() }
                Box(Modifier.fillMaxSize().miniCandleTouch(touch)) {
                    Column(Modifier.fillMaxSize().verticalScroll(scroll)) {
                        repeat(40) { Box(Modifier.fillMaxWidth().height(80.dp).clickable { rowTaps++ }) }
                    }
                    MiniCandle(AppLanguage.ES, touch)
                }
            }
        }
    }

    @After fun silence() { OratoryAmbience.off(); OratoryAmbience.placeCandle(CandlePlace()) }

    @Test fun aScrollThatBeginsOnTheCandleMovesThePage() {
        compose.onNodeWithTag("mini_candle").performTouchInput { swipe(center, center - Offset(0f, 500f), 200) }
        compose.waitForIdle()
        assertTrue("scroll ${scroll.value}", scroll.value > 200)
        assertEquals(CandlePlace(), OratoryAmbience.candlePlace.value)
        compose.onNodeWithTag("mini_candle_sheet").assertDoesNotExist()
        assertEquals(0, rowTaps)
    }

    @Test fun aTapElsewhereStillReachesThePage() {
        compose.onRoot().performTouchInput { click(Offset(100f, 300f)) }
        compose.waitForIdle()
        assertEquals(1, rowTaps)
    }

    @Test fun aTapOpensOnlyItsControls() {
        compose.onNodeWithTag("mini_candle").performTouchInput { click() }
        compose.waitForIdle()
        compose.onNodeWithTag("mini_candle_pause").assertExists()
        assertEquals(0, rowTaps)
    }

    @Test fun aLongPressCarriesItToTheOtherSide() {
        compose.onNodeWithTag("mini_candle").performTouchInput {
            down(center); advanceEventTime(900); moveBy(Offset(-300f, -100f)); moveBy(Offset(-400f, -100f)); up()
        }
        compose.waitForIdle()
        assertTrue(OratoryAmbience.candlePlace.value.start)
        assertTrue(OratoryAmbience.candlePlace.value.height < 0.7f)
        assertEquals(0, scroll.value); assertEquals(0, rowTaps)
        compose.onNodeWithTag("mini_candle_sheet").assertDoesNotExist()
    }
}
