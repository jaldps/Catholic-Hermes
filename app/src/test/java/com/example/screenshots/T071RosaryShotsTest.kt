package com.example.screenshots

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.semantics.SemanticsActions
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
        val revision2 = System.getProperty("shots.only") == "t071revision2"
        val revision = revision2 || System.getProperty("shots.only") == "t071revision"
        if (!revision && System.getProperty("shots.only") != "t071rosary") return
        val scale = System.getProperty("shots.scale")?.toFloatOrNull() ?: 1f
        val width = System.getProperty("shots.width")?.toIntOrNull() ?: 411
        val height = System.getProperty("shots.height")?.toIntOrNull() ?: 891
        val lang = AppLanguage.fromCode(System.getProperty("shots.lang") ?: "es")
        val scene = System.getProperty("shots.zone") ?: "normal"
        val context = ApplicationProvider.getApplicationContext<android.app.Application>()
        RosarySessionStore.save(context, RosarySession(
            mysterySelection = MysterySelection.Picked(RosaryMysteryType.JOYFUL),
            rosaryStep = when (scene) { "inicio" -> 0; "fin" -> 84; "medalla" -> 77; else -> 10 },
            mercyStep = 13, instructionsOn = scene != "sin_guia"
        ), RosaryMysteryType.JOYFUL)
        val variant = if (revision) "_${width}x${height}_${lang.code}" else ""
        val suffix = "${if (dark) "noche" else "dia"}_${(scale * 100).toInt()}$variant"
        val folder = if (revision2) "revision-2/rosario" else if (revision) "revision-1/rosario" else "rosario"
        fun shot(name: String) = landscapeCapture(compose, compose.activity, width, height,
            File("build/screenshots/t071/$folder/${name}_$suffix.png"))
        LandscapeRealAppFixture(context, lang).use { fixture ->
            landscapeViewport(compose, compose.activity, width, height)
            compose.setContent { fixture.Content(AppDestination.ROSARY, DesignLanguage.CATHOLIC1, scale, dark) }
            compose.waitForIdle()
            if (scene != "normal") {
                shot("rosario_$scene")
                compose.onNodeWithTag("prayer_text_art", useUnmergedTree = true).performScrollTo()
                if (scene == "fin") compose.onNodeWithTag("next_bead_button").assertIsNotEnabled()
                shot("rosario_${scene}_lectura")
                return
            }
            shot("rosario_cabecera")
            compose.onNodeWithTag("prayer_text_art", useUnmergedTree = true).performScrollTo()
            shot("rosario_lectura")
            if (revision) {
                compose.onNodeWithTag(if (revision2) "rosary_image_credit" else "rosary_hero_photo", useUnmergedTree = true).performScrollTo()
                shot("rosario_arte")
            }
            val mercyLabel = when (lang) { AppLanguage.ES -> "Coronilla"; AppLanguage.EN -> "Chaplet"; AppLanguage.PT -> "Coroinha" }
            // Invoke the actual tab action, not a pixel tap potentially covered by the
            // compact header after a programmatic scroll on the narrow viewport.
            val mercyTab = compose.onNode(hasText(mercyLabel) and hasClickAction())
            mercyTab.performSemanticsAction(SemanticsActions.OnClick)
            compose.waitForIdle()
            mercyTab.assertIsSelected()
            shot("coronilla_cabecera")
            compose.onNodeWithTag("prayer_text_art", useUnmergedTree = true).performScrollTo()
            shot("coronilla_lectura")
            if (revision) {
                compose.onNodeWithTag(if (revision2) "rosary_image_credit" else "rosary_hero_photo", useUnmergedTree = true).performScrollTo()
                shot("coronilla_arte")
            }
        }
    }

    @Test fun dia() = capture(false)
    @Test fun noche() = capture(true)
}
