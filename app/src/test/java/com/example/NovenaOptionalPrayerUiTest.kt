package com.example

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.NovenaDayView
import com.example.ui.theme.SanctaFidesTheme
import java.io.File
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w320dp-h640dp-xhdpi")
class NovenaOptionalPrayerUiTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private fun capture(name: String) = compose.runOnIdle {
        val view = compose.activity.window.decorView
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        try {
            view.draw(Canvas(bitmap))
            val f = File("build/screenshots/novena-r2/$name.png")
            f.parentFile!!.mkdirs()
            f.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        } finally { bitmap.recycle() }
    }

    @Test fun writtenPrayersRemainInAudioWithoutAnOmissionOption() {
        val n = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
            .preload("novena-del-cardenal-burke-a-nuestra-senora-de-guadalupe")
        val language = mutableStateOf(AppLanguage.ES)
        val speaking = mutableStateOf<String?>(null)
        var narrated = ""
        var completions = 0
        var stops = 0
        compose.setContent {
            SanctaFidesTheme(designLanguage = "CATHOLIC1", darkModeSetting = "DARK", highContrast = true, reduceMotion = true, fontScale = 1.3f) {
                NovenaDayView(
                    n, language.value, 1, {}, setOf(9), speaking.value,
                    { text, title -> narrated = text; speaking.value = title }, { stops++; speaking.value = null }, { completions++ }
                )
            }
        }
        for ((index, lang) in AppLanguage.entries.withIndex()) {
            compose.runOnIdle { language.value = lang }
            compose.onNodeWithTag("novena_listen_button").performClick()
            if (n.days.first().requiresEditorialContext(lang)) {
                compose.onNodeWithTag("sheet_close").performClick()
                compose.runOnIdle { assertNull(speaking.value); assertEquals(0, completions) }
                compose.onNodeWithTag("novena_listen_button").performClick()
                compose.onNodeWithTag("novena_context_listen").performClick()
            }
            compose.onNodeWithTag("novena_optional_audio").assertDoesNotExist()
            compose.runOnIdle {
                assertEquals(n.days.first().prayer.get(lang), narrated)
                assertEquals(0, completions)
            }
            capture("r2-owner-238-${lang.code}-written-prayers")
            compose.onNodeWithTag("novena_listen_button").performClick()
            compose.runOnIdle { assertEquals(index + 1, stops); assertNull(speaking.value) }
        }
    }
}
