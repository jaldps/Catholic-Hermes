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
@Config(sdk = [34], qualifiers = "w320dp-h640dp-xhdpi")
class NovenaLot63ContextUiTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }

    @Test fun mercyPriorContextAndNarrationPreserveHistory() {
        val n = catalog.preload("novena-a-la-divina-misericordia")
        val lang = AppLanguage.PT
        val day = mutableStateOf(8)
        val completed = mutableStateOf(setOf(1,3,7))
        var narrated = ""
        compose.setContent {
            SanctaFidesTheme(designLanguage="CATHOLIC1", darkModeSetting="LIGHT", reduceMotion=true, fontScale=1.3f) {
                Box(Modifier.fillMaxSize().background(LocalAppDesign.current.palette.canvas)) {
                    NovenaDayView(n,lang,day.value,{day.value=it},completed.value,null,
                        {text,_ -> narrated=text},{},{completed.value=completed.value+it})
                }
            }
        }
        compose.onNodeWithTag("novena_day_reader").performScrollToNode(hasTestTag("novena_day_editorial_note"))
        compose.onNodeWithTag("novena_day_editorial_note").assertExists()
        compose.onNodeWithTag("novena_listen_button").performClick()
        compose.onNodeWithTag("novena_context_before_audio").assertIsDisplayed()
        compose.runOnIdle { assertEquals("",narrated) }
        compose.onNodeWithTag("novena_context_listen").assertIsDisplayed().performClick()
        compose.runOnIdle {
            assertEquals(n.days[7].prayer.pt,narrated)
            assertFalse(narrated.contains(n.days[7].editorialNote.pt))
            assertEquals(setOf(1,3,7),completed.value)
        }
        compose.onNodeWithTag("novena_day_reader").performScrollToNode(hasTestTag("novena_day_editorial_note"))
        compose.runOnIdle {
            val view=compose.activity.window.decorView
            val bitmap=Bitmap.createBitmap(view.width,view.height,Bitmap.Config.ARGB_8888)
            try {
                view.draw(Canvas(bitmap))
                val file=File("build/screenshots/novena-r2/lot63-mercy-d8-pt-130.png")
                file.parentFile!!.mkdirs()
                file.outputStream().use{bitmap.compress(Bitmap.CompressFormat.PNG,100,it)}
            } finally {bitmap.recycle()}
            day.value=6
            narrated=""
        }
        compose.onNodeWithTag("novena_listen_button").performClick()
        compose.onNodeWithTag("novena_context_before_audio").assertDoesNotExist()
        compose.runOnIdle {
            assertEquals(n.days[5].prayer.pt,narrated)
            assertEquals(setOf(1,3,7),completed.value)
        }
    }

    @Test fun teresaSpanishGateDoesNotAffectPortugueseReading() {
        val n = catalog.preload("novena-a-santa-teresa-de-avila")
        val lang = mutableStateOf(AppLanguage.ES)
        var narrated=""
        var completions=0
        compose.setContent {
            SanctaFidesTheme(designLanguage="CATHOLIC1", darkModeSetting="LIGHT", reduceMotion=true, fontScale=1.3f) {
                Box(Modifier.fillMaxSize().background(LocalAppDesign.current.palette.canvas)) {
                    NovenaDayView(n,lang.value,6,{},emptySet(),null,{text,_ -> narrated=text},{},{completions++})
                }
            }
        }
        compose.onNodeWithTag("novena_listen_button").performClick()
        compose.onNodeWithTag("novena_context_before_audio").assertIsDisplayed()
        compose.runOnIdle { assertEquals("",narrated) }
        compose.onNodeWithTag("novena_context_listen").performClick()
        compose.runOnIdle {
            assertEquals(n.days[5].prayer.es,narrated)
            assertEquals(0,completions)
            lang.value=AppLanguage.PT
            narrated=""
        }
        compose.onNodeWithTag("novena_listen_button").performClick()
        compose.onNodeWithTag("novena_context_before_audio").assertDoesNotExist()
        compose.runOnIdle {
            assertEquals(novenaNarrationText(n.id,lang.value,n.days[5].prayer.pt),narrated)
            assertFalse(narrated.contains(n.days[5].editorialNote.es))
            assertEquals(0,completions)
        }
    }
}
