package com.example

import androidx.activity.ComponentActivity
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.NovenaDayView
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
@Config(sdk = [34], qualifiers = "w360dp-h740dp-xhdpi")
class NovenaOptionalPrayerUiTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun choiceIsExplicitAndChangingLanguageClearsIt() {
        val n = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
            .preload("novena-del-cardenal-burke-a-nuestra-senora-de-guadalupe")
        val language = mutableStateOf(AppLanguage.ES)
        var narrated = ""
        var completions = 0
        compose.setContent {
            SanctaFidesTheme(designLanguage = "CATHOLIC1", reduceMotion = true) {
                NovenaDayView(
                    n, language.value, 1, {}, setOf(9), null,
                    { text, _ -> narrated = text }, {}, { completions++ }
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
        compose.onNodeWithTag("novena_optional_audio_skip").performClick()
        compose.runOnIdle {
            assertFalse(narrated.contains("Estas oraciones finales"))
            assertFalse(narrated.contains("santificado sea tu nombre"))
            assertTrue(narrated.contains("menciona tu petición"))
            assertEquals(0, completions)
        }
        openChoice()
        compose.onNodeWithTag("novena_optional_audio_full").performClick()
        compose.runOnIdle { assertEquals(n.days.first().prayer.es, narrated) }
        openChoice()
        compose.runOnIdle { language.value = AppLanguage.EN }
        compose.onNodeWithTag("novena_optional_audio").assertDoesNotExist()
        compose.runOnIdle { assertEquals(0, completions) }
    }
}
