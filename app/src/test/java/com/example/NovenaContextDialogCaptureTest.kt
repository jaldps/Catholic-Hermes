package com.example

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.NovenaDayView
import com.example.ui.screens.novenaNarrationText
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.SanctaFidesTheme
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowDialog
import java.io.File

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w320dp-h640dp-xhdpi")
class NovenaContextDialogCaptureTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun louisEighthDayShowsContextBeforeAudioAtLargeText() =
        exercise("novena-a-san-luis-rey-de-francia", AppLanguage.EN, 8, "louis-context-d8-en-130")

    @Test fun fatimaActualDialogIsCapturedNotOnlyTheActivity() =
        exercise("novena-a-la-virgen-de-fatima", AppLanguage.PT, 1, "fatima-context-dialog-pt-130")

    private fun exercise(id: String, language: AppLanguage, day: Int, name: String) {
        val n = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }.preload(id)
        val d = n.days.single { it.dayNumber == day }
        var narrated = ""
        var completed = 0
        compose.setContent {
            SanctaFidesTheme(designLanguage = "CATHOLIC1", darkModeSetting = "LIGHT", reduceMotion = true, fontScale = 1.3f) {
                Box(Modifier.fillMaxSize().background(LocalAppDesign.current.palette.canvas)) {
                    NovenaDayView(n, language, day, {}, emptySet(), null, { text, _ -> narrated = text }, {}, { completed++ })
                }
            }
        }
        compose.onNodeWithTag("novena_day_reader").performScrollToNode(hasTestTag("novena_day_editorial_note"))
        compose.onNodeWithTag("novena_day_editorial_note").assertExists()
        compose.onNodeWithTag("novena_listen_button").performClick()
        compose.onNodeWithTag("novena_context_before_audio").assertIsDisplayed()
        compose.onNodeWithTag("novena_context_listen").assertIsDisplayed().assertHasClickAction()
        compose.waitForIdle()
        compose.runOnIdle { assertEquals("", narrated); assertEquals(0, completed) }
        capture(name)
        val scroll = compose.onNode(hasAnyAncestor(hasTestTag("novena_context_before_audio")) and hasScrollAction(), useUnmergedTree = true)
        val range = scroll.fetchSemanticsNode().config[SemanticsProperties.VerticalScrollAxisRange]
        assertTrue("Long note must be scrollable", range.maxValue() > 0f)
        scroll.performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, range.maxValue()) }
        compose.waitForIdle()
        val end = scroll.fetchSemanticsNode().config[SemanticsProperties.VerticalScrollAxisRange]
        assertEquals(end.maxValue(), end.value(), 1f)
        compose.onNodeWithTag("novena_context_listen").assertIsDisplayed().assertHasClickAction()
        capture(name + "-end")
        compose.runOnIdle { assertEquals("", narrated); assertEquals(0, completed) }
        compose.onNodeWithTag("novena_context_listen").performClick()
        compose.runOnIdle {
            assertEquals(novenaNarrationText(n.id, language, d.prayer.get(language)), narrated)
            assertFalse(narrated.contains(d.editorialNote.get(language)))
            assertEquals(0, completed)
        }
    }

    private fun capture(name: String) {
        compose.runOnIdle {
            val view = checkNotNull(ShadowDialog.getLatestDialog()?.window).decorView
            val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            try {
                val canvas = Canvas(bitmap)
                compose.activity.window.decorView.draw(canvas)
                view.draw(canvas)
                val file = File("build/screenshots/novena-r2/$name.png")
                file.parentFile!!.mkdirs()
                file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
            } finally { bitmap.recycle() }
        }
    }
}
