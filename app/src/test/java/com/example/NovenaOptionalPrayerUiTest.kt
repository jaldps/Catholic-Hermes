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

    @Test fun choiceIsExplicitAndChangingLanguageClearsIt() {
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
        fun openChoice() {
            compose.onNodeWithTag("novena_listen_button").performClick()
            if (n.days.first().requiresEditorialContext(AppLanguage.ES)) {
                compose.onNodeWithTag("novena_context_listen").performClick()
            }
        }
        openChoice()
        compose.onNodeWithTag("novena_optional_audio").assertExists()
        compose.runOnIdle { assertEquals("", narrated) }
        capture("r2-optional-238-es-choice")
        compose.onNodeWithTag("sheet_close").performClick()
        compose.runOnIdle { assertEquals("", narrated); assertNull(speaking.value); assertEquals(0, completions) }
        openChoice()
        compose.onNodeWithTag("novena_optional_audio_skip").performClick()
        compose.runOnIdle {
            assertFalse(narrated.contains("Estas oraciones finales"))
            assertFalse(narrated.contains("santificado sea tu nombre"))
            assertTrue(narrated.contains("menciona tu petición"))
            assertEquals(0, completions)
        }
        compose.onNodeWithTag("novena_listen_button").performClick()
        compose.runOnIdle { assertEquals(1, stops); assertNull(speaking.value) }
        openChoice()
        compose.onNodeWithTag("novena_optional_audio_full").performClick()
        compose.runOnIdle { assertEquals(n.days.first().prayer.es, narrated) }
        compose.onNodeWithTag("novena_listen_button").performClick()
        compose.runOnIdle { assertEquals(2, stops) }
        openChoice()
        compose.runOnIdle { language.value = AppLanguage.EN }
        compose.onNodeWithTag("novena_optional_audio").assertDoesNotExist()
        compose.runOnIdle { assertEquals(0, completions) }
    }
}
