package com.example.screenshots

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.LandscapeRealAppFixture
import com.example.chapletFileCatalog
import com.example.landscapeCapture
import com.example.landscapeViewport
import com.example.data.models.AppLanguage
import com.example.data.models.RosaryMysteryType
import com.example.data.repository.ChapletCatalog
import com.example.ui.AppDestination
import com.example.ui.screens.ChapletLaunch
import com.example.ui.screens.ChapletPlan
import com.example.ui.screens.RosarySession
import com.example.ui.screens.RosarySessionStore
import com.example.ui.theme.DesignLanguage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class T071ChapletShotsTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private fun capture(dark: Boolean) {
        val revision2 = System.getProperty("shots.only") == "t071revision2"
        if (!revision2 && System.getProperty("shots.only") != "t071chaplet") return
        val scale = System.getProperty("shots.scale")?.toFloatOrNull() ?: 1f
        val context = ApplicationProvider.getApplicationContext<Application>()
        val id = "siete-dolores-corona"
        ChapletCatalog.override = chapletFileCatalog
        ChapletLaunch.isoTodayOverride = 7
        val plan = ChapletPlan(chapletFileCatalog.get(id)!!)
        val target = plan.steps.indexOfFirst { it.section == 2 && it.repetition >= 2 }
            .takeIf { it >= 0 } ?: (plan.stepCount / 3)
        RosarySessionStore.save(context, RosarySession(chapletId = id, chapletStep = target, instructionsOn = true), RosaryMysteryType.JOYFUL)
        ChapletLaunch.request(id)
        val suffix = "${if (dark) "noche" else "dia"}_${(scale * 100).toInt()}"
        val folder = if (revision2) "revision-2/otras-coronillas" else "chaplets"
        fun shot(name: String) = landscapeCapture(compose, compose.activity, 411, 891,
            File("build/screenshots/t071/$folder/${name}_$suffix.png"))
        try {
            LandscapeRealAppFixture(context, AppLanguage.ES).use { fixture ->
                landscapeViewport(compose, compose.activity, 411, 891)
                compose.setContent { fixture.Content(AppDestination.ROSARY, DesignLanguage.CATHOLIC1, scale, dark) }
                compose.waitForIdle()
                shot("siete_dolores_cabecera")
                compose.onNodeWithTag("prayer_text_art", useUnmergedTree = true).performScrollTo()
                shot("siete_dolores_lectura")
                if (revision2) {
                    compose.onNodeWithTag("chaplet_image_credit", useUnmergedTree = true).performScrollTo()
                    shot("siete_dolores_credito")
                }
                compose.onNodeWithTag("other_chaplets_segment").performScrollTo().performClick()
                compose.waitForIdle()
                shot("catalogo")
            }
        } finally {
            ChapletCatalog.override = null
            ChapletLaunch.isoTodayOverride = null
        }
    }

    @Test fun dia() = capture(false)
    @Test fun noche() = capture(true)
}
