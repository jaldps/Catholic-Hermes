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
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.NovenaDayView
import com.example.ui.screens.novenaNarrationText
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
class NovenaReviewedSequencesUiTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
    private fun reveal(tag: String): SemanticsNodeInteraction {
        compose.onNodeWithTag("novena_day_reader").performScrollToNode(hasTestTag(tag))
        return compose.revealAboveDock(tag).assertIsDisplayed()
    }

    @Test fun angelusWrittenEndpointsAreIndependentAndRestoreAtLargeText() {
        val n = catalog.preload("novena-de-la-anunciacion")
        val lang = AppLanguage.PT
        val day = mutableStateOf(1)
        val completed = mutableStateOf(setOf(9))
        var narrated = ""
        val restoration = StateRestorationTester(compose)
        restoration.setContent {
            SanctaFidesTheme(designLanguage = "CATHOLIC1", darkModeSetting = "LIGHT", reduceMotion = true, fontScale = 1.3f) {
                Box(Modifier.fillMaxSize().background(LocalAppDesign.current.palette.canvas)) {
                    NovenaDayView(n,lang,day.value,{day.value=it},completed.value,null,
                        { text, _ -> narrated=text },{},{completed.value=completed.value+it})
                }
            }
        }
        val first="novena_counter_14_step_0"
        val second="novena_counter_23_step_0"
        val third="novena_counter_32_step_0"
        reveal(first).assertTextContains("Registrar:",substring=true).performClick()
        reveal(second).assertTextContains("Registrar:",substring=true)
        reveal(third).assertTextContains("Registrar:",substring=true).performClick()
        restoration.emulateSavedInstanceStateRestore()
        reveal(first).assertTextContains("Rezado:",substring=true)
        reveal(second).assertTextContains("Registrar:",substring=true)
        reveal(third).assertTextContains("Rezado:",substring=true)
        capture("lot59-angelus-written-pt-130")
        reveal(first).performClick().assertTextContains("Registrar:",substring=true)
        reveal(third).assertTextContains("Rezado:",substring=true)
        compose.onNodeWithTag("novena_listen_button").performClick()
        if(n.days.first().requiresEditorialContext(lang)) compose.onNodeWithTag("novena_context_listen").performClick()
        compose.runOnIdle {
            assertEquals(n.days.first().prayer.pt,narrated)
            assertEquals(setOf(9),completed.value)
            day.value=2
        }
        reveal(first).assertTextContains("Registrar:",substring=true)
        reveal(third).assertTextContains("Registrar:",substring=true)
        compose.runOnIdle { assertEquals(setOf(9),completed.value) }
    }

    @Test fun longDevotionAtDay275PreservesHistoryAndResetsOnlyCurrentCounter() {
        val n=catalog.preload("novena-de-9-meses-de-la-anunciacion")
        val lang=AppLanguage.EN
        val day=mutableStateOf(275)
        val completed=mutableStateOf(setOf(2,32,274))
        var narrated=""
        val restoration=StateRestorationTester(compose)
        restoration.setContent {
            SanctaFidesTheme(designLanguage="CATHOLIC1",darkModeSetting="LIGHT",reduceMotion=true,fontScale=1.3f) {
                Box(Modifier.fillMaxSize().background(LocalAppDesign.current.palette.canvas)) {
                    NovenaDayView(n,lang,day.value,{day.value=it},completed.value,null,
                        {text,_->narrated=text},{},{completed.value=completed.value+it})
                }
            }
        }
        val counter="novena_counter_38"
        reveal(counter+"_value").assertTextEquals("0 / 1")
        reveal(counter+"_add").performClick().assertIsNotEnabled()
        restoration.emulateSavedInstanceStateRestore()
        reveal(counter+"_value").assertTextEquals("1 / 1")
        capture("lot59-annunciation-d275-en-130")
        compose.onNodeWithTag("novena_listen_button").performClick()
        if(n.days.last().requiresEditorialContext(lang)) compose.onNodeWithTag("novena_context_listen").performClick()
        compose.runOnIdle {
            assertEquals(novenaNarrationText(n.id,lang,n.days.last().prayer.en),narrated)
            assertEquals(setOf(2,32,274),completed.value)
        }
        reveal("novena_day_strip").performScrollToIndex(273)
        compose.onNodeWithTag("novena_day_pill_274").assertIsDisplayed().performClick()
        compose.runOnIdle { assertEquals(274,day.value) }
        reveal(counter+"_value").assertTextEquals("0 / 1")
        compose.runOnIdle { assertEquals(setOf(2,32,274),completed.value) }
    }

    private fun capture(name:String)=compose.runOnIdle {
        val view=compose.activity.window.decorView
        val bitmap=Bitmap.createBitmap(view.width,view.height,Bitmap.Config.ARGB_8888)
        try {
            view.draw(Canvas(bitmap))
            val file=File("build/screenshots/novena-r2/$name.png")
            file.parentFile!!.mkdirs()
            file.outputStream().use{bitmap.compress(Bitmap.CompressFormat.PNG,100,it)}
        } finally { bitmap.recycle() }
    }
}
