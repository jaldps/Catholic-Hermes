package com.example.screenshots

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.LandscapeRealAppFixture
import com.example.landscapeCapture
import com.example.landscapeViewport
import com.example.data.models.AppLanguage
import com.example.ui.AppDestination
import com.example.ui.theme.DesignLanguage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Capture the real prayer root, not a mock; optional taller viewport for lower rows. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class T071OrarShotsTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private fun capture(dark: Boolean) {
        if (System.getProperty("shots.only") != "t071orar") return
        val scale = System.getProperty("shots.scale")?.toFloatOrNull() ?: 1f
        val width = 411
        val height = System.getProperty("shots.height")?.toIntOrNull() ?: 891
        val context = ApplicationProvider.getApplicationContext<android.app.Application>()
        LandscapeRealAppFixture(context, AppLanguage.ES).use { fixture ->
            landscapeViewport(compose, compose.activity, width, height)
            compose.setContent { fixture.Content(AppDestination.PRAYERS, DesignLanguage.CATHOLIC1, scale, dark) }
            compose.waitForIdle()
            val suffix = "${if (dark) "noche" else "dia"}_${(scale * 100).toInt()}_${width}x$height"
            landscapeCapture(compose, compose.activity, width, height,
                File("build/screenshots/t071/orar/orar_$suffix.png"))
        }
    }

    @Test fun dia() = capture(false)
    @Test fun noche() = capture(true)
}
