package com.example

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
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
class NovenaLot68UiTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }

    private fun capture(name:String) = compose.runOnIdle {
        val v=compose.activity.window.decorView
        val bitmap=Bitmap.createBitmap(v.width,v.height,Bitmap.Config.ARGB_8888)
        try {
            v.draw(Canvas(bitmap))
            val file=File("build/screenshots/novena-r2/"+name+".png")
            file.parentFile!!.mkdirs()
            file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG,100,it) }
        } finally { bitmap.recycle() }
    }
    private fun reveal(tag:String):SemanticsNodeInteraction {
        compose.onNodeWithTag("novena_day_reader").performScrollToNode(hasTestTag(tag))
        return compose.revealAboveDock(tag).assertIsDisplayed()
    }
    private fun touch(tag:String) {
        val n=reveal(tag).assertIsEnabled()
        val dock=compose.onNodeWithTag("novena_listen_button").fetchSemanticsNode().boundsInRoot
        assertTrue(n.fetchSemanticsNode().boundsInRoot.bottom<=dock.top+1f)
        n.performTouchInput { click(center) }
    }

    @Test fun writtenHailMaryRestoresWithoutCompletingTheDay() {
        val n=catalog.preload(IMMACULATE_WRITTEN_ID)
        val day=mutableStateOf(1)
        val completed=mutableStateOf(setOf(9))
        var narrated=""
        val restore=StateRestorationTester(compose)
        restore.setContent {
            SanctaFidesTheme(designLanguage="CATHOLIC1",darkModeSetting="LIGHT",reduceMotion=true,fontScale=1.3f) {
                Box(Modifier.fillMaxSize().background(LocalAppDesign.current.palette.canvas)) {
                    NovenaDayView(n,AppLanguage.ES,day.value,{day.value=it},completed.value,null,
                        {text,_->narrated=text},{},{completed.value=completed.value+it})
                }
            }
        }
        val tag="novena_counter_5_step_0"
        reveal(tag).assertTextContains("Registrar: Avemaría · 1 / 1")
        touch(tag)
        reveal(tag).assertTextContains("Rezado: Avemaría · 1 / 1")
        restore.emulateSavedInstanceStateRestore()
        reveal(tag).assertTextContains("Rezado: Avemaría · 1 / 1")
        capture("lot68-immaculate-es-written")
        touch(tag)
        reveal(tag).assertTextContains("Registrar: Avemaría · 1 / 1")
        touch(tag)
        compose.onNodeWithTag("novena_listen_button").performClick()
        if(n.days.first().requiresEditorialContext(AppLanguage.ES)) compose.onNodeWithTag("novena_context_listen").performClick()
        compose.runOnIdle {
            assertEquals(n.days.first().prayer.es,narrated)
            assertEquals(setOf(9),completed.value)
            day.value=2
        }
        reveal(tag).assertTextContains("Registrar: Avemaría · 1 / 1")
        compose.runOnIdle { assertEquals(setOf(9),completed.value) }
    }

    @Test fun knotsForgivenessAndDeliveranceContextsDoNotChangeSegments() {
        val n=catalog.preload(KNOTS_NOVENA_ID)
        val day=mutableStateOf(3)
        val lang=mutableStateOf(AppLanguage.ES)
        var narrated=""
        var completions=0
        var guide=0
        compose.setContent {
            SanctaFidesTheme(designLanguage="CATHOLIC1",darkModeSetting="LIGHT",reduceMotion=true,fontScale=1.3f) {
                Box(Modifier.fillMaxSize().background(LocalAppDesign.current.palette.canvas)) {
                    NovenaDayView(n,lang.value,day.value,{day.value=it},setOf(9),null,
                        {text,_->narrated=text},{},{completions++},onOpenRosary={guide++})
                }
            }
        }
        compose.onNodeWithTag("novena_day_reader").performScrollToNode(hasTestTag("novena_day_editorial_note"))
        compose.onNodeWithText(n.days[2].editorialNote.es,useUnmergedTree=true).assertExists()
        capture("lot68-knots-es-d3-context")
        compose.onNodeWithTag("novena_listen_button").performClick()
        compose.onNode(hasText(n.days[2].editorialNote.es) and hasAnyAncestor(hasTestTag("novena_context_before_audio")),useUnmergedTree=true).assertExists()
        compose.runOnIdle { assertEquals("",narrated) }
        compose.onNodeWithTag("sheet_close").performClick()
        compose.runOnIdle { assertEquals("",narrated) }
        touch("novena_counter_4_add")
        reveal("novena_counter_6_value").assertTextEquals("0 / 2")
        compose.runOnIdle { day.value=7;lang.value=AppLanguage.PT }
        reveal("novena_counter_4_value").assertTextEquals("0 / 3")
        compose.onNodeWithTag("novena_listen_button").performClick()
        compose.onNode(hasText(n.days[6].editorialNote.pt) and hasAnyAncestor(hasTestTag("novena_context_before_audio")),useUnmergedTree=true).assertExists()
        compose.onNodeWithTag("novena_context_listen").performClick()
        compose.runOnIdle {
            assertEquals(n.days[6].prayer.pt,narrated)
            assertEquals(0,completions)
            assertEquals(0,guide)
        }
    }

    @Test fun esquipulasHistoricalContextAndLiteralResponseAtLargeText() {
        val n=catalog.preload("novena-al-cristo-negro-de-esquipulas")
        var narrated=""
        var completed=0
        val day=n.days.first()
        compose.setContent {
            SanctaFidesTheme(designLanguage="CATHOLIC1",darkModeSetting="DARK",highContrast=true,reduceMotion=true,fontScale=1.8f) {
                Box(Modifier.fillMaxSize().background(LocalAppDesign.current.palette.canvas)) {
                    NovenaDayView(n,AppLanguage.EN,1,{},setOf(9),null,{text,_->narrated=text},{},{completed++})
                }
            }
        }
        compose.onNodeWithTag("novena_day_reader").performScrollToNode(hasTestTag("novena_day_editorial_note"))
        compose.onNodeWithText(day.editorialNote.en,useUnmergedTree=true).assertExists()
        capture("lot68-esquipulas-en-context")
        compose.onNodeWithTag("novena_listen_button").performClick()
        compose.onNode(hasText(day.editorialNote.en) and hasAnyAncestor(hasTestTag("novena_context_before_audio")),useUnmergedTree=true).assertExists()
        compose.runOnIdle { assertEquals("",narrated) }
        compose.onNodeWithTag("novena_context_listen").performClick()
        compose.runOnIdle { assertEquals(day.prayer.en,narrated);assertEquals(0,completed) }
        val response=day.prayer.en.split(Regex("\\n\\s*\\n"))[10].trim()
        compose.onNodeWithTag("novena_day_reader").performScrollToNode(hasText(response))
        val rendered=compose.onNodeWithText(response,useUnmergedTree=true)
        rendered.performScrollTo().assertIsDisplayed()
        compose.waitForIdle()
        val responseBounds=rendered.fetchSemanticsNode().boundsInRoot
        val dockBounds=compose.onNodeWithTag("novena_listen_button").fetchSemanticsNode().boundsInRoot
        assertTrue(responseBounds.top>=0f && responseBounds.bottom<=dockBounds.top+1f)
        val annotated=rendered.fetchSemanticsNode().config[SemanticsProperties.Text].single()
        assertEquals(response,annotated.text)
        assertTrue(annotated.spanStyles.any{annotated.text.substring(it.start,it.end)=="R/"})
        capture("lot68-esquipulas-en-response")
    }
}
