package com.example.screenshots

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.assertIsDisplayed
import com.example.data.models.AppLanguage
import com.example.data.update.AppRelease
import com.example.data.update.AppUpdater
import com.example.data.update.UpdateFailure
import com.example.data.update.UpdateState
import com.example.ui.theme.SanctaFidesTheme
import com.example.ui.update.AppUpdateSheet
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowDialog
import java.io.File

/** Images only (no assertions beyond visibility): the Updates sheet in its main states, by day and by night. */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class AppUpdateSheetShotTest(private val dark: Boolean) {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val release = AppRelease("2.5.0", 58, "https://github.com/jaldps/Catholic-Hermes/releases/download/v2.5.0/Catholic1-2.5.0.apk",
        "Catholic1-2.5.0.apk", 111_539_569, "0".repeat(64), "https://github.com/jaldps/Catholic-Hermes/releases/tag/v2.5.0")

    @After fun close() {
        compose.runOnUiThread { compose.activity.setContent {} }
        compose.waitForIdle()
        AppUpdater.showForCapture(UpdateState.Idle)
    }

    private fun capture(kind: String) {
        compose.waitForIdle()
        compose.runOnIdle {
            val view = requireNotNull(requireNotNull(ShadowDialog.getLatestDialog()).window).decorView
            val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            view.draw(Canvas(bitmap))
            val file = File("build/screenshots/update/${kind}_${if (dark) "dark" else "light"}.png")
            file.parentFile!!.mkdirs()
            file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    @Test fun captureUpdateSheetStates() {
        val states = listOf(
            "available" to UpdateState.Available(release),
            "downloading" to UpdateState.Downloading(release, 0.42f),
            "permission" to UpdateState.NeedsPermission(release),
            "installing" to UpdateState.Installing(release),
            "confirm" to UpdateState.Confirm(release, android.content.Intent()),
            "failed_verify" to UpdateState.Failed(release, UpdateFailure.VERIFY),
            "failed_signature" to UpdateState.Failed(release, UpdateFailure.SIGNATURE)
        )
        AppUpdater.showForCapture(states.first().second)
        compose.setContent {
            SanctaFidesTheme(designLanguage = "CATHOLIC1", darkModeSetting = if (dark) "DARK" else "LIGHT", reduceMotion = true) {
                AppUpdateSheet(AppLanguage.ES) {}
            }
        }
        for ((kind, state) in states) {
            compose.runOnUiThread { AppUpdater.showForCapture(state) }
            compose.onNodeWithTag("app_update_sheet").assertIsDisplayed()
            capture(kind)
        }
    }

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "dark={0}")
        fun modes(): List<Array<Any>> = listOf(arrayOf<Any>(false), arrayOf<Any>(true))
    }
}
