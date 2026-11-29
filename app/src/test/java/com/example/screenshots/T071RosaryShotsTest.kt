package com.example.screenshots

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.LandscapeRealAppFixture
import com.example.landscapeCapture
import com.example.landscapeViewport
import com.example.data.models.AppLanguage
import com.example.data.models.RosaryMysteryType
import com.example.ui.AppDestination
import com.example.ui.screens.MysterySelection
import com.example.ui.screens.RosarySession
import com.example.ui.screens.RosarySessionStore
import com.example.ui.theme.DesignLanguage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Synthetic prayer sessions, never the user's saved state. Opt-in visual review. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class T071RosaryShotsTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private fun capture(dark: Boolean) {
        if (System.getProperty("shots.only") != "t071rosary") return
        val scale = System.getProperty("shots.scale")?.toFloatOrNull() ?: 1f
        val context = ApplicationProvider.getApplicationContext<android.app.Application>()
        RosarySessionStore.save(context, RosarySession(
            mysterySelection = MysterySelection.Picked(RosaryMysteryType.JOYFUL),
            rosaryStep = 10, mercyStep = 13, instructionsOn = true
        ), RosaryMysteryType.JOYFUL)
        val suffix = "${if (dark) "noche" else "dia"}_${(scale * 100).toInt()}"
        fun shot(name: String) = landscapeCapture(compose, compose.activity, 411, 891,
            File("build/screenshots/t071/rosario/${name}_$suffix.png"))
        LandscapeRealAppFixture(context, AppLanguage.ES).use { fixture ->
            landscapeViewport(compose, compose.activity, 411, 891)
            compose.setContent { fixture.Content(AppDestination.ROSARY, DesignLanguage.CATHOLIC1, scale, dark) }
            compose.waitForIdle()
            shot("rosario_cabecera")
            compose.onNodeWithTag("prayer_text_art", useUnmergedTree = true).performScrollTo()
            shot("rosario_lectura")
            compose.onNodeWithText("Coronilla", useUnmergedTree = true).performScrollTo().performClick()
            compose.waitForIdle()
            shot("coronilla_cabecera")
            compose.onNodeWithTag("prayer_text_art", useUnmergedTree = true).performScrollTo()
            shot("coronilla_lectura")
        }
    }

    @Test fun dia() = capture(false)
    @Test fun noche() = capture(true)
}
