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
@Config(sdk = [34], qualifiers = "w320dp-h640dp-xhdpi")
class NovenaDivineChildRepairUiTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun priorContextAndClosingCycleDoNotCompleteTheDay() {
        val n = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }.preload(divineChildRitualId)
        val lang = AppLanguage.EN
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
        compose.onNodeWithTag("novena_day_reader").performScrollToNode(hasTestTag("novena_day_editorial_note"))
        compose.onNodeWithTag("novena_day_editorial_note").assertExists()
        compose.onNodeWithTag("novena_listen_button").performClick()
        compose.onNodeWithTag("novena_context_before_audio").assertIsDisplayed()
        compose.runOnIdle { assertEquals("", narrated) }
        compose.onNodeWithTag("novena_context_listen").assertIsDisplayed().performClick()
        compose.runOnIdle {
            assertEquals(novenaNarrationText(n.id,lang,n.days[3].prayer.en),narrated)
            assertFalse(narrated.contains(n.days[3].editorialNote.en))
            assertTrue(completed.value.isEmpty())
        }
        fun reveal(tag: String): SemanticsNodeInteraction {
            compose.onNodeWithTag("novena_day_reader").performScrollToNode(hasTestTag(tag))
            return compose.revealAboveDock(tag).assertIsDisplayed()
        }
        val counter = "novena_counter_20"
        reveal(counter+"_value").assertTextEquals("0 / 3")
        repeat(2) { reveal(counter+"_add").performClick() }
        restoration.emulateSavedInstanceStateRestore()
        reveal(counter+"_value").assertTextEquals("2 / 3")
        reveal(counter+"_add").performClick().assertIsNotEnabled()
        reveal(counter+"_undo").performClick()
        reveal(counter+"_value").assertTextEquals("2 / 3")
        compose.runOnIdle { assertTrue(completed.value.isEmpty()); day.value = 8 }
        reveal("novena_counter_21_value").assertTextEquals("0 / 3")
        compose.runOnIdle { assertTrue(completed.value.isEmpty()) }
    }
}
