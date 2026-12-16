package com.example

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.junit4.StateRestorationTester
import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.*
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.SanctaFidesTheme
import java.io.File
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowDialog

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w320dp-h640dp-xhdpi")
class NovenaGiannaRitualUiTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private fun reveal(tag: String): SemanticsNodeInteraction {
        compose.onNodeWithTag("novena_day_reader").performScrollToNode(hasTestTag(tag))
        return compose.revealAboveDock(tag).assertIsDisplayed()
    }

    @Test fun threeSeparateCountersRestoreAndContextPrecedesNarration() {
        val n = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
            .preload("novena-a-santa-gianna-beretta-molla")
        val lang = AppLanguage.ES
        val day = mutableStateOf(1)
        val completed = mutableStateOf(emptySet<Int>())
        var narrated = ""
        val restoration = StateRestorationTester(compose)
        restoration.setContent {
            SanctaFidesTheme(designLanguage = "CATHOLIC1", darkModeSetting = "LIGHT", reduceMotion = true, fontScale = 1.3f) {
                Box(Modifier.fillMaxSize().background(LocalAppDesign.current.palette.canvas)) {
                    NovenaDayView(n, lang, day.value, { day.value = it }, completed.value, null,
                        { text, _ -> narrated = text }, {}, { completed.value = completed.value + it })
                }
            }
        }
        compose.onNodeWithTag("novena_day_reader").performScrollToNode(hasTestTag("novena_day_editorial_note"))
        compose.onNodeWithTag("novena_day_editorial_note").assertExists()
        compose.onNodeWithTag("novena_listen_button").performClick()
        compose.onNodeWithTag("novena_context_before_audio").assertIsDisplayed()
        compose.onNodeWithTag("novena_context_listen").assertIsDisplayed().assertHasClickAction()
        compose.runOnIdle { assertEquals("", narrated); assertTrue(completed.value.isEmpty()) }
        capture("gianna-context-d1-es-130", true)
        val scroll = compose.onNode(hasAnyAncestor(hasTestTag("novena_context_before_audio")) and hasScrollAction(), useUnmergedTree = true)
        val range = scroll.fetchSemanticsNode().config[SemanticsProperties.VerticalScrollAxisRange]
        assertTrue("Long note must be scrollable", range.maxValue() > 0f)
        scroll.performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, range.maxValue()) }
        compose.waitForIdle()
        val end = scroll.fetchSemanticsNode().config[SemanticsProperties.VerticalScrollAxisRange]
        assertEquals(end.maxValue(), end.value(), 1f)
        compose.onNodeWithTag("novena_context_listen").assertIsDisplayed().assertHasClickAction()
        capture("gianna-context-d1-es-130-end", true)
        compose.runOnIdle { assertEquals("", narrated); assertTrue(completed.value.isEmpty()) }
        compose.onNodeWithTag("novena_context_listen").performClick()
        compose.runOnIdle {
            assertEquals(novenaNarrationText(n.id, lang, n.days.first().prayer.es), narrated)
            assertFalse(narrated.contains(n.days.first().editorialNote.es))
            assertTrue(completed.value.isEmpty())
        }

        val first = "novena_counter_10"
        val second = "novena_counter_13"
        val third = "novena_counter_18"
        reveal(first + "_value").assertTextEquals("0 / 1")
        reveal(first + "_add").performClick().assertIsNotEnabled()
        reveal(second + "_value").assertTextEquals("0 / 1")
        repeat(2) { reveal(third + "_add").performClick() }
        restoration.emulateSavedInstanceStateRestore()
        reveal(first + "_value").assertTextEquals("1 / 1")
        reveal(second + "_value").assertTextEquals("0 / 1")
        reveal(third + "_value").assertTextEquals("2 / 3")
        reveal(second + "_add").performClick().assertIsNotEnabled()
        reveal(first + "_undo").performClick()
        reveal(first + "_value").assertTextEquals("0 / 1")
        reveal(second + "_value").assertTextEquals("1 / 1")
        reveal(third + "_value").assertTextEquals("2 / 3")
        reveal(third + "_add").performClick().assertIsNotEnabled()
        reveal(third + "_value").assertTextEquals("3 / 3")
        reveal(third + "_undo").performClick()
        reveal(third + "_value").assertTextEquals("2 / 3")
        compose.runOnIdle {
            assertTrue(completed.value.isEmpty())
            day.value = 2
        }
        reveal(first + "_value").assertTextEquals("0 / 1")
        reveal(second + "_value").assertTextEquals("0 / 1")
        reveal(third + "_value").assertTextEquals("0 / 3")
        compose.runOnIdle { assertTrue(completed.value.isEmpty()) }
    }

    private fun capture(name: String, dialog: Boolean) = compose.runOnIdle {
        val view = if (dialog) checkNotNull(ShadowDialog.getLatestDialog()?.window).decorView else compose.activity.window.decorView
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        try {
            val canvas = Canvas(bitmap)
            if (dialog) compose.activity.window.decorView.draw(canvas)
            view.draw(canvas)
            val file = File("build/screenshots/novena-r2/$name.png")
            file.parentFile!!.mkdirs()
            file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        } finally { bitmap.recycle() }
    }
}
