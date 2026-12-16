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
import androidx.compose.ui.text.font.FontWeight
import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.design.appWindowSize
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
class NovenaLot71UiTest {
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
        } finally {bitmap.recycle()}
    }
    private fun parts(raw:String)=raw.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)
    private fun checkParagraph(expected:String,bold:List<String>,visible:Boolean=true,landscape:Boolean=false) {
        compose.onNodeWithTag("novena_day_reader").performScrollToNode(hasText(expected))
        val node=compose.onNodeWithText(expected,useUnmergedTree=true)
        node.performScrollTo().assert(!SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
        compose.waitForIdle()
        val annotated=node.fetchSemanticsNode().config[SemanticsProperties.Text].single()
        assertEquals(expected,annotated.text)
        assertEquals(bold,annotated.spanStyles.filter{it.item.fontWeight==FontWeight.SemiBold}.map{annotated.text.substring(it.start,it.end)})
        if(visible) {
            node.assertIsDisplayed()
            val b=node.fetchSemanticsNode().boundsInRoot
            if(landscape) {
                val viewport=compose.onNodeWithTag("novena_day_reader").fetchSemanticsNode().boundsInRoot
                assertTrue("paragraph within horizontal reader: $b / $viewport",b.top>=viewport.top-1f&&b.bottom<=viewport.bottom+1f)
            } else {
                val dock=compose.onNodeWithTag("novena_listen_button").fetchSemanticsNode().boundsInRoot
                assertTrue("paragraph visible above dock: $b",b.top>=0f&&b.bottom<=dock.top+1f)
            }
        }
    }

    @Test fun knockResponsesRemainWrittenAndIndependentOfDayCompletion() {
        val n=catalog.preload("novena-a-nuestra-senora-de-knock")
        val lang=mutableStateOf(AppLanguage.EN)
        val day=mutableStateOf(1)
        var narrated=""
        var completions=0
        compose.setContent {
            SanctaFidesTheme(designLanguage="CATHOLIC1",darkModeSetting="DARK",highContrast=true,reduceMotion=true,fontScale=1.8f) {
                Box(Modifier.fillMaxSize().background(LocalAppDesign.current.palette.canvas)) {
                    NovenaDayView(n,lang.value,day.value,{day.value=it},setOf(2),null,{text,_->narrated=text},{},{completions++})
                }
            }
        }
        checkParagraph("Our Lady of Knock: Pray for Us.",listOf("Pray for Us."))
        capture("lot71-knock-en-response")
        compose.runOnIdle{lang.value=AppLanguage.PT;day.value=9}
        checkParagraph("Nossa Senhora de Knock: rogai por nós.",listOf("rogai por nós."))
        capture("lot71-knock-pt-response")
        checkParagraph(parts(n.days[8].prayer.pt)[14],emptyList(),false)
        compose.onNodeWithTag("novena_listen_button").performClick()
        compose.runOnIdle{assertEquals(n.days[8].prayer.pt,narrated);assertEquals(0,completions)}
    }

    @Test fun gorettiTwoResponsesInOneParagraphKeepBothLiteralSpans() {
        val n=catalog.preload("novena-a-santa-maria-goretti")
        compose.setContent {
            SanctaFidesTheme(designLanguage="CATHOLIC1",darkModeSetting="LIGHT",reduceMotion=true,fontScale=1.3f) {
                Box(Modifier.fillMaxSize().background(LocalAppDesign.current.palette.canvas)) {
                    NovenaDayView(n,AppLanguage.EN,9,{},setOf(1),null,{_,_->},{},{})
                }
            }
        }
        val text=parts(n.days[8].prayer.en)[14]
        checkParagraph(text,listOf("have mercy on us.","pray for us."))
        capture("lot71-goretti-en-two-responses")
    }

    @Test
    @Config(sdk=[34],qualifiers="w640dp-h400dp-land-xhdpi")
    fun corpusChristiHorizontalResponseIsNotAHeadingOrNewPrayer() {
        val n=catalog.preload("novena-de-corpus-christi")
        val lang=mutableStateOf(AppLanguage.ES)
        var narrated=""
        var completions=0
        var landscape=false
        compose.setContent {
            SanctaFidesTheme(designLanguage="CATHOLIC1",darkModeSetting="DARK",highContrast=true,reduceMotion=true,fontScale=1.3f) {
                val window=appWindowSize()
                landscape=window.width>window.height
                Box(Modifier.fillMaxSize().background(LocalAppDesign.current.palette.canvas)) {
                    NovenaDayView(n,lang.value,1,{},setOf(2),null,{text,_->narrated=text},{},{completions++})
                }
            }
        }
        compose.runOnIdle{assertTrue("landscape window metrics",landscape)}
        checkParagraph("Les diste pan del cielo,",emptyList(),landscape=true)
        checkParagraph("que contiene en sí todo deleite.",listOf("que contiene en sí todo deleite."),landscape=true)
        capture("lot71-corpus-land-es-response")
        compose.runOnIdle{lang.value=AppLanguage.EN}
        checkParagraph("Having all sweetness within.",listOf("Having all sweetness within."),landscape=true)
        compose.onNodeWithTag("novena_day_reader").performScrollToNode(hasTestTag("novena_listen_button"))
        compose.onNodeWithTag("novena_listen_button").performScrollTo().assertIsDisplayed().performClick()
        compose.runOnIdle{assertEquals(n.days[0].prayer.en,narrated);assertEquals(0,completions)}
    }
}
