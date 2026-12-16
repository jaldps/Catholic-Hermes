package com.example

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

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class NovenaFurtherRitualUiTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
    private fun reveal(tag: String): SemanticsNodeInteraction {
        compose.onNodeWithTag("novena_day_reader").performScrollToNode(hasTestTag(tag))
        return compose.revealAboveDock(tag).assertIsDisplayed()
    }

    @Test fun peaceMixedFormCountersAreIndependentAndAudioKeepsThreeOfEach() {
        val n = catalog.preload("novena-a-nuestra-senora-de-la-paz")
        val lang = AppLanguage.ES
        val day = mutableStateOf(4)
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
        val first = "novena_counter_5_step_"
        val second = "novena_counter_9_step_"
        reveal(first + "1").assertIsNotEnabled()
        reveal(first + "0").performClick()
        reveal(first + "1").performClick()
        reveal(second + "0").performClick()
        restoration.emulateSavedInstanceStateRestore()
        reveal(first + "0").assertIsNotEnabled()
        reveal(first + "1").assertIsEnabled()
        reveal(second + "0").assertIsEnabled()
        reveal(second + "1").assertIsEnabled()
        reveal(first + "2").performClick()
        reveal(first + "1").assertIsNotEnabled()
        reveal(first + "2").performClick()
        reveal(first + "1").assertIsEnabled()
        compose.onNodeWithTag("novena_listen_button").performClick()
        if (n.days[3].requiresEditorialContext(lang)) {
            compose.onNodeWithTag("novena_context_before_audio").assertExists()
            compose.runOnIdle { assertEquals("", narrated) }
            compose.onNodeWithTag("novena_context_listen").performClick()
        }
        compose.runOnIdle {
            val p = n.days[3].prayer.es.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)
            assertEquals(n.days[3].prayer.es, narrated)
            assertTrue(completed.value.isEmpty())
            day.value = 5
        }
        reveal(first + "0").assertIsEnabled(); reveal(first + "1").assertIsNotEnabled()
        reveal(second + "0").assertIsEnabled(); reveal(second + "1").assertIsNotEnabled()
        compose.runOnIdle { assertTrue(completed.value.isEmpty()) }
    }

    @Test fun ritaPortugueseWrittenStepsStayOrderedWithoutDuplicatingAudio() {
        val n = catalog.preload("novena-a-santa-rita")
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
        val first = "novena_counter_4_step_"
        val second = "novena_counter_8_step_0"
        reveal(first + "1").assertIsNotEnabled()
        reveal(first + "0").assertIsEnabled().performClick()
        reveal(first + "1").assertIsEnabled().performClick()
        reveal(second).assertIsEnabled().performClick()
        restoration.emulateSavedInstanceStateRestore()
        reveal(first + "0").assertIsNotEnabled()
        reveal(first + "1").assertIsEnabled()
        reveal(first + "2").assertIsEnabled().performClick()
        reveal(first + "1").assertIsNotEnabled()
        reveal(first + "2").assertIsEnabled().performClick()
        reveal(first + "1").assertIsEnabled()
        reveal(second).assertIsEnabled()
        compose.onNodeWithTag("novena_listen_button").performClick()
        if (n.days.first().requiresEditorialContext(lang)) {
            compose.onNodeWithTag("novena_context_listen").performClick()
        }
        compose.runOnIdle {
            assertEquals(n.days.first().prayer.pt, narrated)
            assertTrue(completed.value.isEmpty())
            day.value = 2
        }
        reveal(first + "0").assertIsEnabled()
        reveal(first + "1").assertIsNotEnabled()
        reveal(second).assertIsEnabled()
        compose.runOnIdle { assertTrue(completed.value.isEmpty()) }
    }
}
