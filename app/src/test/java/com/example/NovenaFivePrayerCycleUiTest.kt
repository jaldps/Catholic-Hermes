package com.example

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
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

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class NovenaFivePrayerCycleUiTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private fun reveal(tag: String): SemanticsNodeInteraction {
        compose.onNodeWithTag("novena_day_reader").performScrollToNode(hasTestTag(tag))
        return compose.revealAboveDock(tag).assertIsDisplayed()
    }

    @Test fun kolbeFiveManualStepsRestoreAndDoNotCompleteTheDay() {
        val n = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
            .preload("novena-a-san-maximiliano-kolbe")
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
        val base = "novena_counter_11"
        reveal(base + "_value").assertTextEquals("0 / 5")
        capture("kolbe-five-cycle-initial-es-130")
        repeat(4) { reveal(base + "_add").performClick() }
        restoration.emulateSavedInstanceStateRestore()
        reveal(base + "_value").assertTextEquals("4 / 5")
        capture("kolbe-five-cycle-four-es-130")
        reveal(base + "_add").performClick().assertIsNotEnabled()
        reveal(base + "_value").assertTextEquals("5 / 5")
        reveal(base + "_undo").performClick()
        reveal(base + "_value").assertTextEquals("4 / 5")
        compose.onNodeWithTag("novena_listen_button").performClick()
        if (n.days.first().requiresEditorialContext(lang)) {
            compose.onNodeWithTag("novena_context_before_audio").assertExists()
            compose.runOnIdle { assertEquals("", narrated) }
            compose.onNodeWithTag("novena_context_listen").performClick()
        }
        compose.runOnIdle {
            val p = n.days.first().prayer.es.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)
            val f = commonPrayerText(CommonPrayer.OUR_FATHER, lang)
            val h = commonPrayerText(CommonPrayer.HAIL_MARY, lang)
            val g = commonPrayerText(CommonPrayer.GLORY_BE, lang)
            assertEquals((p.take(9) + listOf(f, h, h, h, g) + p.drop(12)).joinToString("\n\n"), narrated)
            assertTrue(completed.value.isEmpty())
            day.value = 2
        }
        reveal(base + "_value").assertTextEquals("0 / 5")
        compose.runOnIdle { assertTrue(completed.value.isEmpty()) }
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
