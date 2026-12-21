package com.example

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.example.data.models.AppLanguage
import com.example.data.repository.CatholicDataRepository
import com.example.ui.screens.PrayerGuideEntries
import com.example.ui.theme.SanctaFidesTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowDialog
import java.io.File

internal fun AndroidComposeTestRule<*, ComponentActivity>.captureVida(name: String, sheet: Boolean = false) {
    if (System.getProperty("audit.capture") != "true") return
    waitForIdle()
    runOnIdle {
        val host = activity.window.decorView
        val view = if (sheet) checkNotNull(ShadowDialog.getLatestDialog()?.window).decorView else host
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        try {
            val canvas = Canvas(bitmap)
            if (sheet) host.draw(canvas)
            view.draw(canvas)
            val file = File("build/screenshots/f04v/$name.png")
            file.parentFile!!.mkdirs()
            file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        } finally { bitmap.recycle() }
    }
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w320dp-h640dp-xhdpi")
class VidaVisualTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private fun hours(lang: AppLanguage, dark: Boolean) {
        val repo = CatholicDataRepository(compose.activity.applicationContext)
        val opened = mutableListOf<String>()
        val handler = object : UriHandler { override fun openUri(uri: String) { opened.add(uri) } }
        try {
            compose.setContent {
                SanctaFidesTheme(designLanguage = "CATHOLIC1", darkModeSetting = if (dark) "DARK" else "LIGHT",
                    fontScale = 1.3f, reduceMotion = true) {
                    CompositionLocalProvider(LocalUriHandler provides handler) { PrayerGuideEntries(repo, lang) {} }
                }
            }
            compose.onNodeWithTag("prayer_hours_entry").performClick()
            compose.captureVida("hours_${lang.code}", sheet = true)
            for (id in listOf("lauds", "vespers", "compline")) {
                compose.onNodeWithTag("prayer_hour_$id").performScrollTo().assertIsDisplayed().performClick()
            }
            check(opened.distinct().size == 3 && opened.all { it.startsWith("https://") })
            if (lang == AppLanguage.PT) {
                for (id in listOf("lauds", "vespers", "compline")) {
                    compose.onNodeWithTag("prayer_hour_br_$id").performScrollTo().assertIsDisplayed().performClick()
                }
                check(opened.drop(3) == listOf("laudes", "vesperas", "completas").map {
                    "https://www.vigiliadafe.com.br/liturgia-das-horas?hora=$it"
                })
            }
            compose.captureVida("end_${lang.code}", sheet = true)
            compose.onNodeWithTag("sheet_close").performClick()
            compose.onNodeWithTag("prayer_hours_entry").assertIsDisplayed()
        } finally { repo.close() }
    }

    @Test fun smallSpanish() = hours(AppLanguage.ES, false)
    @Test fun smallPortuguese() = hours(AppLanguage.PT, true)
    @Test @Config(qualifiers = "w800dp-h360dp-land-xhdpi")
    fun landscapeEnglish() = hours(AppLanguage.EN, true)
}
