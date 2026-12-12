package com.example

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.NovenaDayView
import com.example.ui.screens.novenaNarrationText
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.SanctaFidesTheme
import org.junit.Assert.assertEquals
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
class NovenaR2ReaderCaptureTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun frassatiPortugueseEnd() = captureEnd("novena-a-san-pier-giorgio-frassati", "frassati")
    @Test fun sebastianPortugueseEnd() = captureEnd("novena-a-san-sebastian", "sebastian-parish")
    @Test fun suyapaPortugueseEnd() = captureEnd("novena-a-nuestra-senora-de-suyapa", "suyapa-composite")

    @Test fun anneContextPrecedesListeningAtLargeText() = captureEnd("novena-a-santa-ana", "anne")

    @Test fun ritaFifthDayLinksPortugueseWitnessWithoutRecordingProgress() {
        val n = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }.preload("novena-a-santa-rita")
        var opened = ""
        var narrated = ""
        val prayed = mutableStateOf(emptySet<Int>())
        val handler = object : UriHandler {
            override fun openUri(uri: String) { opened = uri }
        }
        compose.setContent {
            SanctaFidesTheme(designLanguage = "CATHOLIC1", darkModeSetting = "LIGHT", reduceMotion = true, fontScale = 1.3f) {
                CompositionLocalProvider(LocalUriHandler provides handler) {
                    Box(Modifier.fillMaxSize().background(LocalAppDesign.current.palette.canvas)) {
                        NovenaDayView(n, AppLanguage.PT, 5, {}, prayed.value, null, { text, _ -> narrated = text }, {}, {
                            prayed.value = prayed.value + it
                        })
                    }
                }
            }
        }
        val reader = compose.onNodeWithTag("novena_day_reader")
        reader.performScrollToNode(hasTestTag("novena_complete_external_edition"))
        compose.onNodeWithText("Ler edição completa (em português)").assertIsDisplayed()
        capture("rita-external-d5-pt-130")
        compose.onNodeWithTag("novena_complete_external_edition").performClick()
        compose.runOnIdle {
            assertEquals(n.days.first().editorialSourceFor(AppLanguage.PT), opened)
            assertEquals(emptySet<Int>(), prayed.value)
            assertEquals("", narrated)
        }
    }

    private fun captureEnd(id: String, name: String) {
        val n = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }.preload(id)
        var narrated = ""
        val prayed = mutableStateOf(emptySet<Int>())
        compose.setContent {
            SanctaFidesTheme(designLanguage = "CATHOLIC1", darkModeSetting = "LIGHT", reduceMotion = true, fontScale = 1.3f) {
                Box(Modifier.fillMaxSize().background(LocalAppDesign.current.palette.canvas)) {
                    NovenaDayView(n, AppLanguage.PT, 1, {}, prayed.value, null, { text, _ -> narrated = text }, {}, {
                        prayed.value = if (it in prayed.value) prayed.value - it else prayed.value + it
                    })
                }
            }
        }
        val reader = compose.onNodeWithTag("novena_day_reader")
        reader.performScrollToNode(hasTestTag("novena_day_editorial_note"))
        compose.onNodeWithTag("novena_day_editorial_note").assertExists()
        capture("$name-note-pt-130")
        reader.performScrollToNode(hasTestTag("complete_novena_day_button"))
        compose.onNodeWithTag("complete_novena_day_button").assertIsDisplayed()
        capture("$name-end-pt-130")
        compose.onNodeWithTag("complete_novena_day_button").performClick()
        compose.runOnIdle { assertEquals(setOf(1), prayed.value) }
        reader.performScrollToNode(hasTestTag("complete_novena_day_button"))
        compose.onNodeWithTag("complete_novena_day_button").performClick()
        compose.runOnIdle { assertEquals(emptySet<Int>(), prayed.value) }
        compose.onNodeWithTag("novena_listen_button").performClick()
        if (n.days.first().requiresEditorialContext(AppLanguage.PT)) {
            compose.onNodeWithTag("novena_context_before_audio").assertExists()
            compose.runOnIdle { assertEquals("", narrated) }
            compose.onNodeWithTag("novena_context_listen").assertIsDisplayed().performClick()
        } else {
            compose.onNodeWithTag("novena_context_before_audio").assertDoesNotExist()
        }
        compose.runOnIdle { assertEquals(novenaNarrationText(n.id, AppLanguage.PT, n.days.first().prayer.pt), narrated) }
    }

    private fun capture(name: String) = compose.runOnIdle {
        val view = compose.activity.window.decorView
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        try {
            view.draw(Canvas(bitmap))
            val file = File("build/screenshots/novena-r2/$name.png")
            file.parentFile!!.mkdirs()
            file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        } finally { bitmap.recycle() }
    }
}
