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
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.design.appWindowSize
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
@Config(sdk=[34],qualifiers="w320dp-h640dp-xhdpi")
class NovenaLot69UiTest {
    @get:Rule val compose=createAndroidComposeRule<ComponentActivity>()
    private val catalog=NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
    private fun capture(name:String)=compose.runOnIdle {
        val v=compose.activity.window.decorView
        val bitmap=Bitmap.createBitmap(v.width,v.height,Bitmap.Config.ARGB_8888)
        try {
            v.draw(Canvas(bitmap))
            val file=File("build/screenshots/novena-r2/"+name+".png")
            file.parentFile!!.mkdirs()
            file.outputStream().use{bitmap.compress(Bitmap.CompressFormat.PNG,100,it)}
        } finally { bitmap.recycle() }
    }

    @Test fun fertilityContextAndWrittenHeadingAtLargeText() {
        val n=catalog.preload("novena-por-la-fertilidad-para-concebir-un-bebe")
        val d=n.days[8]
        var narrated=""
        var completed=0
        compose.setContent {
            SanctaFidesTheme(designLanguage="CATHOLIC1",darkModeSetting="DARK",highContrast=true,reduceMotion=true,fontScale=1.8f) {
                Box(Modifier.fillMaxSize().background(LocalAppDesign.current.palette.canvas)) {
                    NovenaDayView(n,AppLanguage.PT,9,{},setOf(1),null,{text,_->narrated=text},{},{completed++})
                }
            }
        }
        compose.onNodeWithTag("novena_day_reader").performScrollToNode(hasTestTag("novena_day_editorial_note"))
        compose.onNodeWithText(d.editorialNote.pt,useUnmergedTree=true).assertExists()
        capture("lot69-fertility-pt-context")
        compose.onNodeWithTag("novena_listen_button").performClick()
        compose.onNode(hasText(d.editorialNote.pt) and hasAnyAncestor(hasTestTag("novena_context_before_audio")),useUnmergedTree=true).assertExists()
        compose.runOnIdle{assertEquals("",narrated)}
        compose.onNodeWithTag("sheet_close").performClick()
        compose.runOnIdle{assertEquals("",narrated)}
        compose.onNodeWithTag("novena_listen_button").performClick()
        compose.onNodeWithTag("novena_context_listen").performClick()
        compose.runOnIdle{assertEquals(d.prayer.pt,narrated);assertEquals(0,completed)}
        val p=d.prayer.pt.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)
        val heading=p[4]
        compose.onNodeWithTag("novena_day_reader").performScrollToNode(hasText(heading))
        val rendered=compose.onNodeWithText(heading,useUnmergedTree=true)
        rendered.performScrollTo().assertIsDisplayed().assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
        compose.waitForIdle()
        val bounds=rendered.fetchSemanticsNode().boundsInRoot
        val dock=compose.onNodeWithTag("novena_listen_button").fetchSemanticsNode().boundsInRoot
        assertTrue(bounds.top>=0f && bounds.bottom<=dock.top+1f)
        assertEquals(heading,rendered.fetchSemanticsNode().config[SemanticsProperties.Text].single().text)
        capture("lot69-fertility-pt-heading")
        compose.onNodeWithTag("novena_day_reader").performScrollToNode(hasText(p[5]))
        val prose=compose.onNodeWithText(p[5],useUnmergedTree=true)
        prose.assertExists().assert(!SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
    }

    @Test fun dymphnaContextDoesNotChangePrayerOrCompleteDay() {
        val n=catalog.preload("novena-a-santa-dimpna")
        val d=n.days.first()
        var narrated=""
        var completed=0
        compose.setContent {
            SanctaFidesTheme(designLanguage="CATHOLIC1",darkModeSetting="LIGHT",reduceMotion=true,fontScale=1.3f) {
                Box(Modifier.fillMaxSize().background(LocalAppDesign.current.palette.canvas)) {
                    NovenaDayView(n,AppLanguage.EN,1,{},emptySet(),null,{text,_->narrated=text},{},{completed++})
                }
            }
        }
        compose.onNodeWithTag("novena_day_reader").performScrollToNode(hasTestTag("novena_day_editorial_note"))
        compose.onNodeWithText(d.editorialNote.en,useUnmergedTree=true).assertExists()
        capture("lot69-dymphna-en-context")
        compose.onNodeWithTag("novena_listen_button").performClick()
        compose.onNode(hasText(d.editorialNote.en) and hasAnyAncestor(hasTestTag("novena_context_before_audio")),useUnmergedTree=true).assertExists()
        compose.runOnIdle{assertEquals("",narrated)}
        compose.onNodeWithTag("novena_context_listen").performClick()
        compose.runOnIdle{assertEquals(d.prayer.en,narrated);assertEquals(0,completed)}
    }

    @Test
    @Config(sdk=[34],qualifiers="w640dp-h400dp-land-xhdpi")
    fun landscapeHeadingsFollowDayAndLanguageWithoutChangingResponseRoles() {
        val n=catalog.preload("novena-al-cristo-negro-de-esquipulas")
        val day=mutableStateOf(1)
        val lang=mutableStateOf(AppLanguage.EN)
        var landscape=false
        var completed=0
        compose.setContent {
            SanctaFidesTheme(designLanguage="CATHOLIC1",darkModeSetting="DARK",highContrast=true,reduceMotion=true,fontScale=1.3f) {
                val window=appWindowSize()
                landscape=window.width>window.height
                Box(Modifier.fillMaxSize().background(LocalAppDesign.current.palette.canvas)) {
                    NovenaDayView(n,lang.value,day.value,{day.value=it},setOf(1),null,{_,_->},{},{completed++})
                }
            }
        }
        compose.runOnIdle { assertTrue("landscape window metrics",landscape) }
        val reader=compose.onNodeWithTag("novena_day_reader")
        fun verifyHeading(expected:String) {
            reader.performScrollToNode(hasText(expected))
            val node=compose.onNodeWithText(expected,useUnmergedTree=true)
            node.performScrollTo().assertIsDisplayed().assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
            compose.waitForIdle()
            assertEquals(expected,node.fetchSemanticsNode().config[SemanticsProperties.Text].single().text)
            val bounds=node.fetchSemanticsNode().boundsInRoot
            val viewport=reader.fetchSemanticsNode().boundsInRoot
            assertTrue(bounds.top>=viewport.top-1f && bounds.bottom<=viewport.bottom+1f)
        }
        verifyHeading("First Song.")
        capture("lot69-esquipulas-land-en-d1")
        compose.runOnIdle { day.value=9;lang.value=AppLanguage.PT }
        verifyHeading("Nono Canto.")
        compose.onNodeWithText("First Song.",useUnmergedTree=true).assertDoesNotExist()
        capture("lot69-esquipulas-land-pt-d9")
        val p=n.days[8].prayer.pt.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)
        val response=p[10]
        reader.performScrollToNode(hasText(response))
        val node=compose.onNodeWithText(response,useUnmergedTree=true)
        node.performScrollTo().assertIsDisplayed().assert(!SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
        val annotated=node.fetchSemanticsNode().config[SemanticsProperties.Text].single()
        assertEquals(response,annotated.text)
        assertTrue(annotated.spanStyles.any { annotated.text.substring(it.start,it.end)=="R/" })
        compose.runOnIdle { assertEquals(0,completed) }
    }
}
