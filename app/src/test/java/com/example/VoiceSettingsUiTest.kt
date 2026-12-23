package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.audio.LiturgicalTtsManager
import com.example.data.audio.PiperVoicePack
import com.example.data.models.AppLanguage
import com.example.data.prefs.UserPreferences
import com.example.data.prefs.UserPreferencesStore
import com.example.ui.components.GuiCustomizerModal
import com.example.ui.theme.SanctaFidesTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowDialog
import java.io.File
import java.io.RandomAccessFile

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class VoiceSettingsUiTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private fun show(design: String) {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = UserPreferences(AppLanguage.ES, design, "LITURGICAL_DYNAMIC", "LIGHT", "IDENTITY_DEFAULT", 1f, 1f, "bundled", false, true)
        compose.setContent {
            SanctaFidesTheme(designLanguage = design, darkModeSetting = "LIGHT", fontScale = 1f, reduceMotion = true) {
                GuiCustomizerModal(UserPreferencesStore(context), prefs, AppLanguage.ES) {}
            }
        }
    }

    private fun check() {
        compose.onNodeWithText("Voz de lectura").performScrollTo().assertIsDisplayed()
        listOf("voice_leader_picker", "voice_response_picker", "voice_leader_preview",
            "voice_response_preview", "voice_get_more").forEach {
            compose.onNodeWithTag(it).performScrollTo().assertIsDisplayed()
        }
        compose.onNodeWithTag("voice_leader_picker").assertIsDisplayed()
        compose.onNodeWithText("Automática (recomendada)", substring = true, useUnmergedTree = true)
    }

    @Test fun lumenShowsVoiceSection() { show("LUMEN"); check() }
    @Test fun sanctuaryShowsVoiceSection() { show("SANCTUARY"); check() }

    @Test fun offlineVoicePackCard() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = UserPreferencesStore(context)
        val prefs = UserPreferences(AppLanguage.ES, "CATHOLIC1", "LITURGICAL_DYNAMIC", "LIGHT", "IDENTITY_DEFAULT", 1f, 1f, "bundled", false, true)
        val manager = LiturgicalTtsManager(context)
        val installedPacks = listOf(PiperVoicePack.SHARVARD, PiperVoicePack.ALD)
        try {
            // Fixture only. Native synthesis is covered separately with the upstream models.
            for (pack in installedPacks) {
                val install = manager.piperVoices.directory(pack)
                install.mkdirs()
                RandomAccessFile(File(install, "model.onnx"), "rw").use { it.setLength(pack.modelBytes + 1) }
                RandomAccessFile(File(install, "model.json"), "rw").use { it.setLength(pack.configBytes) }
                File(install, "tokens.txt").writeText("fixture")
                File(install, pack.verificationMarker).createNewFile()
            }
            manager.setLanguage(AppLanguage.ES)
            compose.setContent {
                SanctaFidesTheme(designLanguage = "CATHOLIC1", darkModeSetting = "LIGHT", fontScale = 1f, reduceMotion = true) {
                    GuiCustomizerModal(store, prefs, AppLanguage.ES, manager) {}
                }
            }
            compose.onNodeWithTag("offline_voice_pack").performScrollTo().assertIsDisplayed()
            compose.onNodeWithText("Disponible sin conexión").assertIsDisplayed()
            compose.onNodeWithTag("offline_voice_remove").assertIsDisplayed()
            compose.onNodeWithTag("offline_voice_language").performClick()
            compose.onNodeWithText("Português").performClick()
            compose.onNodeWithTag("offline_voice_picker").performClick()
            compose.onNodeWithTag("offline_voice_tugao").performClick()
            compose.onNodeWithTag("offline_voice_download").performScrollTo().assertIsDisplayed()
            compose.onNodeWithText("Portugal · Femenina").assertIsDisplayed()
            compose.runOnIdle {
                System.getenv("CATHOLIC_PIPER_CAPTURE")?.let { path ->
                    val view = checkNotNull(ShadowDialog.getLatestDialog()?.window).decorView
                    val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
                    view.draw(Canvas(bitmap))
                    File(path).outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
                    bitmap.recycle()
                }
            }
            compose.onNodeWithTag("offline_voice_picker").performScrollTo().performClick()
            compose.onNodeWithTag("offline_voice_supertonic_pt").performClick()
            compose.onNodeWithTag("offline_voice_download").performScrollTo().performClick()
            compose.onNodeWithTag("supertonic_accept").assertIsDisplayed()
            // OpenRAIL-M: the synthetic-voice notice and Supertone's copyright show before agreeing.
            compose.onNodeWithTag("supertonic_notice").performScrollTo().assertIsDisplayed()
            compose.onNodeWithText("© 2026 Supertone Inc.", substring = true).assertExists()
            compose.onNodeWithText("Cerrar").performClick()
            compose.onNodeWithTag("voice_response_picker").performScrollTo().performClick()
            compose.onNodeWithText("Sharvard · Masculina").assertIsDisplayed()
            compose.onNodeWithText("Sharvard · Femenina").assertIsDisplayed()
            compose.onNodeWithText("Ald · Masculina").assertIsDisplayed()
        } finally {
            manager.release()
            installedPacks.forEach { manager.piperVoices.directory(it).deleteRecursively() }
        }
    }
}
