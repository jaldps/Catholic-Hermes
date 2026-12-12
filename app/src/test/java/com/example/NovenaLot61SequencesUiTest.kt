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
class NovenaLot61SequencesUiTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private fun reveal(tag:String):SemanticsNodeInteraction {
        compose.onNodeWithTag("novena_day_reader").performScrollToNode(hasTestTag(tag))
        return compose.revealAboveDock(tag).assertIsDisplayed()
    }

    @Test fun sevenWrittenCyclesKeepIndependentProgressAcrossRestorationAndDayChange() {
        val n=NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
            .preload("novena-de-los-siete-dolores-y-gozos-de-san-jose")
        val lang=AppLanguage.EN
        val day=mutableStateOf(1)
        val completed=mutableStateOf(setOf(9))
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
        val first="novena_counter_4_step_0"
        val fifth="novena_counter_25_step_0"
        val last="novena_counter_35_step_0"
        reveal(first).performClick()
        reveal(fifth).assertTextContains("Count:",substring=true)
        reveal(last).performClick()
        restoration.emulateSavedInstanceStateRestore()
        reveal(first).assertTextContains("Prayed",substring=true)
        reveal(fifth).assertTextContains("Count:",substring=true)
        reveal(last).assertTextContains("Prayed",substring=true)
        compose.runOnIdle {
            val view=compose.activity.window.decorView
            val bitmap=Bitmap.createBitmap(view.width,view.height,Bitmap.Config.ARGB_8888)
            try {
                view.draw(Canvas(bitmap))
                val file=File("build/screenshots/novena-r2/lot61-joseph-seven-en-130.png")
                file.parentFile!!.mkdirs()
                file.outputStream().use{bitmap.compress(Bitmap.CompressFormat.PNG,100,it)}
            } finally {bitmap.recycle()}
        }
        reveal(first).performClick()
        reveal(last).assertTextContains("Prayed",substring=true)
        compose.onNodeWithTag("novena_listen_button").performClick()
        if(n.days.first().requiresEditorialContext(lang)) compose.onNodeWithTag("novena_context_listen").performClick()
        compose.runOnIdle {
            assertEquals(n.days.first().prayer.en,narrated)
            assertEquals(setOf(9),completed.value)
            day.value=2
        }
        reveal(first).assertTextContains("Count:",substring=true)
        reveal(last).assertTextContains("Count:",substring=true)
        compose.runOnIdle {assertEquals(setOf(9),completed.value)}
    }
}
