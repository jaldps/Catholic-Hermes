package com.example

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.example.data.models.AppLanguage
import com.example.ui.components.NarrationReaderSwitches
import com.example.ui.design.AppReadingBar
import com.example.ui.screens.CatholicRosaryTransport
import com.example.ui.screens.DevotionSpec
import com.example.ui.screens.MissalLandscapeListenButton
import com.example.ui.theme.SanctaFidesTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Critique of phase 2 (F1D). «Preparing voice…» was a polite live region on the three listen controls
 * (Rosary transport, reading bar of the Bible and the Mass, Mass landscape button): with a cold voice,
 * TalkBack announced it at almost every step of a prayer, over the prayer voice. Now it is only the
 * control's state, read when the control is focused; the switch off gives the live region back.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class PreparingVoiceQuietTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private var preparing by mutableStateOf(false)

    @After fun restore() { NarrationReaderSwitches.quietPreparingState = true }

    private val label = "Preparando voz…"
    private val controls = listOf(READING, DevotionSpec.Rosary.audioTag, MISSAL)

    private fun show() {
        compose.setContent {
            SanctaFidesTheme(designLanguage = "CATHOLIC1", darkModeSetting = "LIGHT", fontScale = 1f, reduceMotion = true) {
                Column {
                    AppReadingBar(
                        textLabel = "Texto", onText = {}, onListen = {}, listening = true,
                        listenLabel = "Escuchar el capítulo", pauseLabel = "Pausar la lectura", listenTag = READING,
                        fadeAbove = false, listenPreparing = if (preparing) label else null
                    )
                    CatholicRosaryTransport(
                        AppLanguage.ES, DevotionSpec.Rosary, playing = true, canPrevious = true, canNext = true,
                        onPrevious = {}, onNext = {}, onAudio = {}, onOptions = {}, onRestart = {},
                        preparing = preparing
                    )
                    MissalLandscapeListenButton("Pausar", listening = true, preparingLabel = if (preparing) label else null, onClick = {})
                }
            }
        }
        compose.waitForIdle()
    }

    private fun state(tag: String) = compose.onNodeWithTag(tag).fetchSemanticsNode().config.getOrNull(SemanticsProperties.StateDescription)
    private fun live(tag: String) = compose.onNodeWithTag(tag).fetchSemanticsNode().config.getOrNull(SemanticsProperties.LiveRegion)

    @Test fun whilePreparingTheStateIsReadOnFocusAndNeverAnnounced() {
        show()
        assertEquals("Rezando en voz alta", state(DevotionSpec.Rosary.audioTag))
        controls.forEach { assertNull("$it: no live region before", live(it)) }
        preparing = true
        compose.waitForIdle()
        controls.forEach { tag ->
            assertEquals("$tag keeps the state", label, state(tag))
            assertNull("$tag: no polite live region while preparing", live(tag))
        }
        preparing = false
        compose.waitForIdle()
        assertEquals("Rezando en voz alta", state(DevotionSpec.Rosary.audioTag))
        assertNull(state(READING))
        assertNull(state(MISSAL))
    }

    @Test fun switchedOffTheStateIsAnnouncedAsFirstDelivered() {
        NarrationReaderSwitches.quietPreparingState = false
        preparing = true
        show()
        controls.forEach { tag ->
            assertEquals(label, state(tag))
            assertEquals("$tag: polite live region, as before", LiveRegionMode.Polite, live(tag))
        }
    }

    private companion object {
        const val READING = "reading_listen"
        const val MISSAL = "missal_listen_button"
    }
}
