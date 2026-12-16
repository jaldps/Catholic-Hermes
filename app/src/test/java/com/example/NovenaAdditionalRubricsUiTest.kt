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
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class NovenaAdditionalRubricsUiTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
    private fun reveal(tag: String) {
        compose.onNodeWithTag("novena_day_reader").performScrollToNode(hasTestTag(tag))
        compose.onNodeWithTag(tag).performScrollTo().assertIsDisplayed()
    }

    @Test fun fatimaDecadeIsManualAndContextPrecedesAudio() {
        val n = catalog.preload("novena-a-la-virgen-de-fatima")
        val lang = AppLanguage.PT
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
        val counter = "novena_counter_6"
        reveal(counter + "_add")
        compose.onNodeWithTag(counter + "_value").assertTextEquals("0 / 10")
        repeat(9) {
            reveal(counter + "_add")
            compose.onNodeWithTag(counter + "_add").performClick()
        }
        restoration.emulateSavedInstanceStateRestore()
        reveal(counter + "_add")
        compose.onNodeWithTag(counter + "_value").assertTextEquals("9 / 10")
        capture("fatima-counter-pt-130")
        compose.onNodeWithTag(counter + "_add").performClick().assertIsNotEnabled()
        compose.onNodeWithTag(counter + "_value").assertTextEquals("10 / 10")
        reveal(counter + "_undo")
        compose.onNodeWithTag(counter + "_undo").performClick()
        compose.onNodeWithTag(counter + "_value").assertTextEquals("9 / 10")
        compose.runOnIdle { assertTrue(completed.value.isEmpty()) }
        compose.onNodeWithTag("novena_listen_button").performClick()
        compose.onNodeWithTag("novena_context_before_audio").assertExists()
        compose.runOnIdle { assertEquals("", narrated) }
        capture("fatima-context-pt-130")
        compose.onNodeWithTag("novena_context_listen").performClick()
        compose.runOnIdle {
            val raw = n.days.first().prayer.pt
            val p = raw.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)
            val formula = commonPrayerText(CommonPrayer.HAIL_MARY, lang)
            assertEquals((p.take(7) + List(10) { formula } + p.drop(7)).joinToString("\n\n"), narrated)
            assertFalse(narrated.contains(n.days.first().editorialNote.pt))
            assertTrue(completed.value.isEmpty())
            day.value = 2
        }
        reveal(counter + "_add")
        compose.onNodeWithTag(counter + "_value").assertTextEquals("0 / 10")
        compose.runOnIdle { assertTrue(completed.value.isEmpty()) }
    }

    @Test fun miguelProThreeDistinctCountersPreserveLitanyAndRestoreIndependently() {
        val n = catalog.preload("novena-al-beato-miguel-pro")
        val lang = AppLanguage.EN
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
        for (at in listOf(6, 9, 11)) {
            reveal("novena_counter_${at}_add")
            compose.onNodeWithTag("novena_counter_${at}_value").assertTextEquals("0 / 1")
        }
        reveal("novena_counter_9_add")
        compose.onNodeWithTag("novena_counter_9_add").performClick().assertIsNotEnabled()
        restoration.emulateSavedInstanceStateRestore()
        reveal("novena_counter_9_value")
        compose.onNodeWithTag("novena_counter_9_value").assertTextEquals("1 / 1")
        capture("miguel-pro-father-en-130")
        for (at in listOf(6, 11)) {
            reveal("novena_counter_${at}_add")
            compose.onNodeWithTag("novena_counter_${at}_value").assertTextEquals("0 / 1")
            compose.onNodeWithTag("novena_counter_${at}_add").performClick().assertIsNotEnabled()
        }
        compose.runOnIdle { assertTrue(completed.value.isEmpty()) }
        compose.onNodeWithTag("novena_listen_button").performClick()
        if (n.days.first().requiresEditorialContext(lang)) {
            compose.onNodeWithTag("novena_context_listen").performClick()
        }
        compose.runOnIdle {
            val p = n.days.first().prayer.en.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)
            val expected = p.mapIndexed { i, paragraph -> when (i) {
                6 -> commonPrayerText(CommonPrayer.GLORY_BE, lang)
                9 -> commonPrayerText(CommonPrayer.OUR_FATHER, lang)
                11 -> commonPrayerText(CommonPrayer.HAIL_MARY, lang)
                else -> paragraph
            } }.joinToString("\n\n")
            assertEquals(expected, narrated)
            assertTrue(completed.value.isEmpty())
            day.value = 2
        }
        for (at in listOf(6, 9, 11)) {
            reveal("novena_counter_${at}_add")
            compose.onNodeWithTag("novena_counter_${at}_value").assertTextEquals("0 / 1")
        }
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
