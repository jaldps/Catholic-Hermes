package com.example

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
import com.example.ui.theme.SanctaFidesTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class NovenaEditorialLanguageUiTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun portugueseBenedictUsesItsOwnWitnessAndRequiresContextBeforeAudio() {
        val n = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
            .preload("novena-a-san-benito-de-nursia")
        var opened = ""
        var narrated = ""
        val handler = object : UriHandler {
            override fun openUri(uri: String) { opened = uri }
        }
        compose.setContent {
            SanctaFidesTheme(designLanguage = "CATHOLIC1", darkModeSetting = "LIGHT", reduceMotion = true) {
                CompositionLocalProvider(LocalUriHandler provides handler) {
                    Box(Modifier.fillMaxSize()) {
                        NovenaDayView(n, AppLanguage.PT, 1, {}, emptySet(), null, { text, _ -> narrated = text }, {}, {})
                    }
                }
            }
        }
        val reader = compose.onNodeWithTag("novena_day_reader")
        reader.performScrollToNode(hasTestTag("novena_day_editorial_source"))
        compose.onNodeWithTag("novena_day_editorial_source").assertIsDisplayed().performClick()
        compose.runOnIdle {
            assertEquals("https://sercatolico.es/devocionario/devociones-varias/estampas-de-santos-y-santas/san-benito-abad/novena-san-benito-abad/novena-19/", opened)
        }
        compose.onNodeWithTag("novena_listen_button").performClick()
        compose.onNodeWithTag("novena_context_before_audio").assertExists()
        compose.runOnIdle { assertEquals("", narrated) }
        compose.onNodeWithTag("sheet_close").assertIsDisplayed().performClick()
        compose.runOnIdle { assertEquals("", narrated) }
        compose.onNodeWithTag("novena_context_before_audio").assertDoesNotExist()
        compose.onNodeWithTag("novena_listen_button").performClick()
        compose.onNodeWithTag("novena_context_before_audio").assertExists()
        compose.onNodeWithTag("novena_context_listen").assertIsDisplayed().performClick()
        compose.runOnIdle { assertEquals(n.days.first().prayer.pt, narrated) }
    }
}
