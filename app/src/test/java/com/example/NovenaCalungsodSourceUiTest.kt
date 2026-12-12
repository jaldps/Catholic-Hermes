package com.example

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.NovenaDayView
import com.example.ui.screens.CommonPrayer
import com.example.ui.screens.commonPrayerText
import com.example.ui.theme.SanctaFidesTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w320dp-h640dp-xhdpi")
class NovenaCalungsodSourceUiTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun fifthDayOpensCompleteExternalEditionAndKeepsNotesSeparate() {
        val n = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }.preload("novena-a-san-pedro-calungsod")
        var opened = ""
        var narrated = ""
        val handler = object : UriHandler {
            override fun openUri(uri: String) { opened = uri }
        }
        compose.setContent {
            SanctaFidesTheme(designLanguage = "CATHOLIC1", darkModeSetting = "LIGHT", reduceMotion = true, fontScale = 1.3f) {
                CompositionLocalProvider(LocalUriHandler provides handler) {
                    Box(Modifier.fillMaxSize()) {
                        NovenaDayView(n, AppLanguage.ES, 5, {}, emptySet(), null, { text, _ -> narrated = text }, {}, {})
                    }
                }
            }
        }
        val reader = compose.onNodeWithTag("novena_day_reader")
        reader.performScrollToNode(hasTestTag("novena_complete_external_edition"))
        compose.onNodeWithTag("novena_complete_external_edition").assertIsDisplayed().performClick()
        compose.runOnIdle { assertEquals(n.days[4].editorialSourceUrl, opened) }
        compose.runOnIdle {
            val view = compose.activity.window.decorView
            val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            try {
                view.draw(Canvas(bitmap))
                val file = File("build/screenshots/novena-r2/calungsod-source-es-130.png")
                file.parentFile!!.mkdirs()
                file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
            } finally { bitmap.recycle() }
        }
        reader.performScrollToNode(hasTestTag("novena_day_editorial_note"))
        compose.onNodeWithTag("novena_day_editorial_source").assertDoesNotExist()
        compose.onNodeWithTag("novena_listen_button").performClick()
        compose.onNodeWithTag("novena_context_listen").assertIsDisplayed().performClick()
        compose.runOnIdle {
            val raw = n.days[4].prayer.es
            val labels = listOf("Padre nuestro.", "Dios te salve, María.", "Gloria al Padre.")
            val paragraphs = raw.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)
            val starts = paragraphs.indices.filter { paragraphs.drop(it).take(3) == labels }
            assertEquals(1, starts.size)
            val start = starts.single()
            val formulas = listOf(CommonPrayer.OUR_FATHER, CommonPrayer.HAIL_MARY, CommonPrayer.GLORY_BE)
                .map { commonPrayerText(it, AppLanguage.ES) }
            val expected = (paragraphs.take(start) + formulas + paragraphs.drop(start + 3)).joinToString("\n\n")
            assertEquals(expected, narrated)
            assertFalse(narrated.contains(n.days[4].editorialNote.es))
        }
    }
}
