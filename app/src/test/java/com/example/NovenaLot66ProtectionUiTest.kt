package com.example

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.NovenaDayView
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
class NovenaLot66ProtectionUiTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }

    private fun capture(name:String) = compose.runOnIdle {
        val view = compose.activity.window.decorView
        val bitmap = Bitmap.createBitmap(view.width,view.height,Bitmap.Config.ARGB_8888)
        try {
            view.draw(Canvas(bitmap))
            val file = File("build/screenshots/novena-r2/$name.png")
            file.parentFile!!.mkdirs()
            file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG,100,it) }
        } finally { bitmap.recycle() }
    }

    @Test fun gorettiDailyContextIsAccessibleAndPrecedesNarrationAndSharing() {
        val n = catalog.preload("novena-a-santa-maria-goretti")
        val lang = mutableStateOf(AppLanguage.ES)
        val day = mutableStateOf(2)
        val completed = mutableStateOf(setOf(1,9))
        var narrated = ""
        var opened = ""
        val uri = object : UriHandler { override fun openUri(uri:String) { opened=uri } }
        compose.setContent {
            SanctaFidesTheme(designLanguage="CATHOLIC1",darkModeSetting="LIGHT",reduceMotion=true,fontScale=1.3f) {
                CompositionLocalProvider(LocalUriHandler provides uri) {
                    Box(Modifier.fillMaxSize().background(LocalAppDesign.current.palette.canvas)) {
                        NovenaDayView(n,lang.value,day.value,{day.value=it},completed.value,null,
                            {text,_->narrated=text},{},{completed.value=completed.value+it})
                    }
                }
            }
        }
        val reader=compose.onNodeWithTag("novena_day_reader")
        reader.performScrollToNode(hasTestTag("novena_day_editorial_note"))
        compose.onNodeWithText("Antes de rezar · nota editorial y pastoral",useUnmergedTree=true)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Heading,Unit))
        compose.onNodeWithText(n.days[1].editorialNote.es,useUnmergedTree=true).assertExists()
        reader.performScrollToNode(hasTestTag("novena_day_editorial_source"))
        compose.revealAboveDock("novena_day_editorial_source").assertHasClickAction().performClick()
        compose.runOnIdle { assertEquals(n.days[1].editorialSourceFor(AppLanguage.ES),opened) }
        reader.performScrollToNode(hasTestTag("novena_day_editorial_note"))
        capture("lot66-goretti-d2-es-130")
        compose.onNodeWithTag("novena_listen_button").performClick()
        compose.onNodeWithTag("novena_context_before_audio").assertIsDisplayed()
        compose.runOnIdle { assertEquals("",narrated) }
        compose.onNode(hasText(n.days[1].editorialNote.es) and hasAnyAncestor(hasTestTag("novena_context_before_audio")),useUnmergedTree=true).assertExists()
        compose.onNodeWithTag("sheet_close").performClick()
        compose.runOnIdle { assertEquals("",narrated) }
        compose.onNodeWithTag("novena_listen_button").performClick()
        compose.onNodeWithTag("novena_context_listen").assertIsDisplayed().performClick()
        compose.runOnIdle {
            assertEquals(n.days[1].prayer.es,narrated)
            assertEquals(setOf(1,9),completed.value)
            lang.value=AppLanguage.PT
            day.value=8
            narrated=""
        }
        compose.onNodeWithTag("novena_listen_button").performClick()
        compose.onNode(hasText(n.days[7].editorialNote.pt) and hasAnyAncestor(hasTestTag("novena_context_before_audio")),useUnmergedTree=true).assertExists()
        compose.onNodeWithTag("novena_context_listen").assertIsDisplayed().performClick()
        compose.runOnIdle {
            assertEquals(n.days[7].prayer.pt,narrated)
            assertEquals(setOf(1,9),completed.value)
        }
    }

    @Test fun savioLargerTextShowsContextAndNeverCompletesDayFromAudio() {
        val n=catalog.preload("novena-a-santo-domingo-savio")
        val lang=AppLanguage.EN
        var narrated=""
        var completions=0
        compose.setContent {
            SanctaFidesTheme(designLanguage="CATHOLIC1",darkModeSetting="DARK",highContrast=true,reduceMotion=true,fontScale=1.8f) {
                Box(Modifier.fillMaxSize().background(LocalAppDesign.current.palette.canvas)) {
                    NovenaDayView(n,lang,9,{},setOf(2),null,{text,_->narrated=text},{},{completions++})
                }
            }
        }
        compose.onNodeWithTag("novena_day_reader").performScrollToNode(hasTestTag("novena_day_editorial_note"))
        compose.onNodeWithText(n.days[8].editorialNote.en,useUnmergedTree=true).assertExists()
        capture("lot66-savio-d9-en-180")
        compose.onNodeWithTag("novena_listen_button").performClick()
        compose.onNodeWithTag("novena_context_before_audio").assertIsDisplayed()
        compose.runOnIdle{assertEquals("",narrated)}
        compose.onNodeWithTag("novena_context_listen").assertIsDisplayed().performClick()
        compose.runOnIdle{
            assertEquals(n.days[8].prayer.en,narrated)
            assertEquals(0,completions)
        }
    }
}
