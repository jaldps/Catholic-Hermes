package com.example

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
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
@Config(sdk=[34],qualifiers="w320dp-h640dp-xhdpi")
class NovenaLot70UiTest {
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

    @Test fun litanyHeadingIsAccessibleWithoutChangingTheWrittenInvocation() {
        val n=catalog.preload("novena-a-santa-maria-goretti")
        val day=mutableStateOf(1)
        val lang=mutableStateOf(AppLanguage.ES)
        var narrated=""
        var completions=0
        compose.setContent {
            SanctaFidesTheme(designLanguage="CATHOLIC1",darkModeSetting="DARK",highContrast=true,reduceMotion=true,fontScale=1.8f) {
                Box(Modifier.fillMaxSize().background(LocalAppDesign.current.palette.canvas)) {
                    NovenaDayView(n,lang.value,day.value,{day.value=it},setOf(2),null,{text,_->narrated=text},{},{completions++})
                }
            }
        }
        val reader=compose.onNodeWithTag("novena_day_reader")
        fun checkHeading(expected:String) {
            reader.performScrollToNode(hasText(expected))
            val node=compose.onNodeWithText(expected,useUnmergedTree=true)
            node.performScrollTo().assertIsDisplayed().assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
            compose.waitForIdle()
            val bounds=node.fetchSemanticsNode().boundsInRoot
            val dock=compose.onNodeWithTag("novena_listen_button").fetchSemanticsNode().boundsInRoot
            assertTrue(bounds.top>=0f && bounds.bottom<=dock.top+1f)
            assertEquals(expected,node.fetchSemanticsNode().config[SemanticsProperties.Text].single().text)
        }
        checkHeading("Reza la Letanía de la Santísima Virgen María")
        capture("lot70-goretti-es-litany-heading")
        compose.runOnIdle{day.value=9;lang.value=AppLanguage.PT}
        checkHeading("Reze a Ladainha de Nossa Senhora")
        capture("lot70-goretti-pt-litany-heading")
        val invocation=n.days[8].prayer.pt.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)[10]
        reader.performScrollToNode(hasText(invocation))
        compose.onNodeWithText(invocation,useUnmergedTree=true).assertExists().assert(!SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
        compose.onNodeWithTag("novena_listen_button").performClick()
        compose.onNodeWithTag("novena_context_listen").performClick()
        compose.runOnIdle{assertEquals(n.days[8].prayer.pt,narrated);assertEquals(0,completions)}
    }

    @Test fun correctedDymphnaSourceOpensTheExactDestinationWithoutAudioOrCompletion() {
        val n=catalog.preload("novena-a-santa-dimpna")
        val lang=mutableStateOf(AppLanguage.EN)
        var opened=""
        var narrated=""
        var completions=0
        val uri=object:UriHandler { override fun openUri(uri:String){opened=uri} }
        compose.setContent {
            SanctaFidesTheme(designLanguage="CATHOLIC1",darkModeSetting="LIGHT",reduceMotion=true,fontScale=1.3f) {
                CompositionLocalProvider(LocalUriHandler provides uri) {
                    Box(Modifier.fillMaxSize().background(LocalAppDesign.current.palette.canvas)) {
                        NovenaDayView(n,lang.value,9,{},setOf(1),null,{text,_->narrated=text},{},{completions++})
                    }
                }
            }
        }
        val reader=compose.onNodeWithTag("novena_day_reader")
        reader.performScrollToNode(hasTestTag("novena_day_editorial_source"))
        compose.revealAboveDock("novena_day_editorial_source").assertHasClickAction().performClick()
        compose.runOnIdle {
            assertEquals("https://www.vatican.va/content/catechism/en/part_three/section_two/chapter_two/article_5/ii_respect_for_the_dignity_of_persons.html",opened)
            assertEquals("",narrated)
            assertEquals(0,completions)
        }
        capture("lot70-dymphna-en-source")
        compose.runOnIdle{lang.value=AppLanguage.PT;opened=""}
        reader.performScrollToNode(hasTestTag("novena_day_editorial_source"))
        compose.revealAboveDock("novena_day_editorial_source").assertHasClickAction().performClick()
        compose.runOnIdle {
            assertEquals("https://www.vatican.va/archive/cathechism_po/index_new/p3s2cap2_2196-2557_po.html",opened)
            assertEquals("",narrated)
            assertEquals(0,completions)
        }
    }
}
