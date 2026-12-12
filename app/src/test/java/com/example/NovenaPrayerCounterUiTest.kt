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
import com.example.ui.screens.NovenaDayView
import com.example.ui.screens.novenaCountBlocks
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
import java.io.File

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class NovenaPrayerCounterUiTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun lourdesCounterIsManualBoundedAndDoesNotCompleteTheDayOrShortenAudio() {
        val n = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
            .preload("novena-a-nuestra-senora-de-lourdes")
        val language = AppLanguage.PT
        val day = mutableStateOf(1)
        val completed = mutableStateOf(emptySet<Int>())
        var narrated = ""
        fun tag(number: Int): String {
            val paragraphs = n.days.first { it.dayNumber == number }.prayer.get(language)
                .split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)
            return "novena_counter_${novenaCountBlocks(n.id, language, paragraphs).single().paragraph}"
        }
        val restoration = StateRestorationTester(compose)
        restoration.setContent {
            SanctaFidesTheme(designLanguage = "CATHOLIC1", darkModeSetting = "LIGHT", reduceMotion = true, fontScale = 1.3f) {
                Box(Modifier.fillMaxSize().background(LocalAppDesign.current.palette.canvas)) {
                    NovenaDayView(n, language, day.value, { day.value = it }, completed.value, null,
                        { text, _ -> narrated = text }, {}, {
                            completed.value = if (it in completed.value) completed.value - it else completed.value + it
                        })
                }
            }
        }
        val reader = compose.onNodeWithTag("novena_day_reader")
        val counter = tag(1)
        fun reveal(node: String) {
            reader.performScrollToNode(hasTestTag(node))
            compose.onNodeWithTag(node).performScrollTo().assertIsDisplayed()
        }
        reveal(counter + "_add")
        compose.onNodeWithTag(counter + "_value").assertTextEquals("0 / 4")
        repeat(3) {
            reveal(counter + "_add")
            compose.onNodeWithTag(counter + "_add").performClick()
        }
        compose.onNodeWithTag(counter + "_value").assertTextEquals("3 / 4")
        restoration.emulateSavedInstanceStateRestore()
        reveal(counter + "_add")
        compose.onNodeWithTag(counter + "_value").assertTextEquals("3 / 4")
        reveal(counter + "_undo")
        reader.performTouchInput { swipeUp(startY = height * 0.72f, endY = height * 0.36f) }
        capture("lourdes-counter-pt-130")
        reveal(counter + "_add")
        compose.onNodeWithTag(counter + "_add").performClick().assertIsNotEnabled()
        compose.onNodeWithTag(counter + "_value").assertTextEquals("4 / 4")
        compose.runOnIdle { assertTrue(completed.value.isEmpty()) }
        reveal(counter + "_undo")
        compose.onNodeWithTag(counter + "_undo").performClick()
        compose.onNodeWithTag(counter + "_value").assertTextEquals("3 / 4")
        compose.onNodeWithTag("novena_listen_button").assertIsDisplayed().performClick()
        compose.onNodeWithTag("novena_context_before_audio").assertExists()
        compose.runOnIdle { assertEquals("", narrated) }
        compose.onNodeWithTag("novena_context_listen").assertIsDisplayed().performClick()
        compose.runOnIdle {
            assertEquals(novenaNarrationText(n.id, language, n.days.first().prayer.pt), narrated)
            assertNotEquals(n.days.first().prayer.pt, narrated)
        }
        reveal("complete_novena_day_button")
        compose.onNodeWithTag("complete_novena_day_button").performClick()
        compose.runOnIdle {
            assertEquals(setOf(1), completed.value)
            day.value = 2
        }
        reveal(tag(2) + "_add")
        compose.onNodeWithTag(tag(2) + "_value").assertTextEquals("0 / 4")
        compose.runOnIdle { assertEquals(setOf(1), completed.value) }
    }

    @Test fun guadalupePackedCounterRestoresAndContextPrecedesAudio() {
        val n = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
            .preload("novena-a-la-virgen-de-guadalupe")
        val language = AppLanguage.PT
        val day = mutableStateOf(1)
        val completed = mutableStateOf(emptySet<Int>())
        var narrated = ""
        fun tag(number: Int): String {
            val paragraphs = n.days.first { it.dayNumber == number }.prayer.get(language)
                .split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)
            return "novena_counter_${novenaCountBlocks(n.id, language, paragraphs).single().paragraph}"
        }
        val restoration = StateRestorationTester(compose)
        restoration.setContent {
            SanctaFidesTheme(designLanguage = "CATHOLIC1", darkModeSetting = "LIGHT", reduceMotion = true, fontScale = 1.3f) {
                Box(Modifier.fillMaxSize().background(LocalAppDesign.current.palette.canvas)) {
                    NovenaDayView(n, language, day.value, { day.value = it }, completed.value, null,
                        { text, _ -> narrated = text }, {}, {
                            completed.value = if (it in completed.value) completed.value - it else completed.value + it
                        })
                }
            }
        }
        val reader = compose.onNodeWithTag("novena_day_reader")
        val counter = tag(1)
        fun reveal(node: String) {
            reader.performScrollToNode(hasTestTag(node))
            compose.onNodeWithTag(node).performScrollTo().assertIsDisplayed()
        }
        reveal(counter + "_add")
        compose.onNodeWithTag(counter + "_value").assertTextEquals("0 / 3")
        repeat(2) {
            reveal(counter + "_add")
            compose.onNodeWithTag(counter + "_add").performClick()
        }
        restoration.emulateSavedInstanceStateRestore()
        reveal(counter + "_add")
        compose.onNodeWithTag(counter + "_value").assertTextEquals("2 / 3")
        capture("guadalupe-counter-pt-130")
        compose.onNodeWithTag(counter + "_add").performClick().assertIsNotEnabled()
        compose.onNodeWithTag(counter + "_value").assertTextEquals("3 / 3")
        compose.runOnIdle { assertTrue(completed.value.isEmpty()) }
        compose.onNodeWithTag("novena_listen_button").assertIsDisplayed().performClick()
        compose.onNodeWithTag("novena_context_before_audio").assertExists()
        compose.runOnIdle { assertEquals("", narrated) }
        capture("guadalupe-context-pt-130")
        compose.onNodeWithTag("novena_context_listen").assertIsDisplayed().performClick()
        compose.runOnIdle {
            assertEquals(novenaNarrationText(n.id, language, n.days.first().prayer.pt), narrated)
            assertNotEquals(n.days.first().prayer.pt, narrated)
            assertTrue(completed.value.isEmpty())
            day.value = 2
        }
        reveal(tag(2) + "_add")
        compose.onNodeWithTag(tag(2) + "_value").assertTextEquals("0 / 3")
        compose.runOnIdle { assertTrue(completed.value.isEmpty()) }
    }

    @Test fun chiquinquiraDayNineAttributionRemainsReadableAndCounterRestores() {
        val n = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
            .preload("novena-a-nuestra-senora-de-chiquinquira")
        val lang = AppLanguage.ES
        val day = mutableStateOf(9)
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
        val reader = compose.onNodeWithTag("novena_day_reader")
        val credit = "Beato Juan Pablo II, México, 1979."
        reader.performScrollToNode(hasText(credit))
        compose.onNodeWithText(credit).performScrollTo().assertIsDisplayed()
        reader.performTouchInput { swipeUp(startY = height * 0.75f, endY = height * 0.35f) }
        compose.waitForIdle()
        compose.onNodeWithText(credit).assertIsDisplayed()
        capture("chiquinquira-d9-attribution-es-130")
        fun reveal(tag: String) {
            reader.performScrollToNode(hasTestTag(tag))
            compose.onNodeWithTag(tag).performScrollTo().assertIsDisplayed()
        }
        val counter = "novena_counter_19"
        reveal(counter + "_add")
        compose.onNodeWithTag(counter + "_value").assertTextEquals("0 / 3")
        repeat(2) {
            reveal(counter + "_add")
            compose.onNodeWithTag(counter + "_add").performClick()
        }
        restoration.emulateSavedInstanceStateRestore()
        reveal(counter + "_add")
        compose.onNodeWithTag(counter + "_value").assertTextEquals("2 / 3")
        reader.performTouchInput { swipeUp(startY = height * 0.72f, endY = height * 0.36f) }
        capture("chiquinquira-d9-counter-es-130")
        reveal(counter + "_add")
        compose.onNodeWithTag(counter + "_add").performClick().assertIsNotEnabled()
        compose.onNodeWithTag(counter + "_value").assertTextEquals("3 / 3")
        compose.onNodeWithTag("novena_listen_button").performClick()
        if (n.days.last().requiresEditorialContext(lang)) {
            compose.onNodeWithTag("novena_context_listen").performClick()
        }
        compose.runOnIdle {
            assertEquals(novenaNarrationText(n.id, lang, n.days.last().prayer.es), narrated)
            assertFalse(narrated.contains(credit))
            assertTrue(completed.value.isEmpty())
            day.value = 8
        }
        reveal("novena_counter_16_add")
        compose.onNodeWithTag("novena_counter_16_value").assertTextEquals("0 / 3")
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
