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
import androidx.compose.ui.unit.dp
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
class NovenaReaderDockRegressionTest {
    @get:Rule val compose=createAndroidComposeRule<ComponentActivity>()
    private val catalog=NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }

    private fun capture(name:String) = compose.runOnIdle {
        val v=compose.activity.window.decorView
        val bitmap=Bitmap.createBitmap(v.width,v.height,Bitmap.Config.ARGB_8888)
        try {
            v.draw(Canvas(bitmap))
            val file=File("build/screenshots/novena-r2/$name.png")
            file.parentFile!!.mkdirs()
            file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG,100,it) }
        } finally {bitmap.recycle()}
    }

    // No artificial revealAboveDock offset. Normal scroll-to must expose the entire action.
    private fun reveal(tag:String,shot:String):SemanticsNodeInteraction {
        val reader=compose.onNodeWithTag("novena_day_reader")
        reader.performScrollToNode(hasTestTag(tag))
        val action=compose.onNodeWithTag(tag).performScrollTo().assertIsDisplayed()
        val bar=compose.onNodeWithTag("novena_listen_button").fetchSemanticsNode().boundsInRoot
        val bounds=action.fetchSemanticsNode().boundsInRoot
        capture(shot)
        val inset=with(compose.density){8.dp.toPx()}
        assertTrue("$tag overlaps reading dock: action=$bounds listen=$bar",
            bounds.bottom<=bar.top-inset+1f)
        return action
    }

    @Test fun carmenWrittenControlsAreTouchableWithoutExtraScrollAndRestore() {
        val n=catalog.preload("novena-a-la-virgen-del-carmen")
        val day=mutableStateOf(1)
        val completed=mutableStateOf(setOf(9))
        val restore=StateRestorationTester(compose)
        restore.setContent {
            SanctaFidesTheme(designLanguage="CATHOLIC1",darkModeSetting="LIGHT",reduceMotion=true,fontScale=1.3f) {
                Box(Modifier.fillMaxSize().background(LocalAppDesign.current.palette.canvas)) {
                    NovenaDayView(n,AppLanguage.ES,day.value,{day.value=it},completed.value,null,{_,_->},{},{completed.value=completed.value+it})
                }
            }
        }
        for(i in 0..2) {
            val tag="novena_counter_5_step_$i"
            val node=reveal(tag,"lot66-dock-carmen-step$i")
            node.assertIsEnabled().performTouchInput { click(center) }
            node.assertTextContains("Rezado:",substring=true)
        }
        restore.emulateSavedInstanceStateRestore()
        reveal("novena_counter_5_step_2","lot66-dock-carmen-restored").assertTextContains("Rezado:",substring=true)
            .performTouchInput { click(center) }
        reveal("novena_counter_5_step_2","lot66-dock-carmen-undo").assertTextContains("Registrar:",substring=true)
        compose.runOnIdle{assertEquals(setOf(9),completed.value);day.value=2}
        reveal("novena_counter_5_step_0","lot66-dock-carmen-d2").assertTextContains("Registrar:",substring=true)
    }

    @Test fun rosaryLinkAndCompletionClearReadingBarAtLargeText() {
        val n=catalog.preload("novena-a-la-virgen-del-rosario")
        var opened=0
        var completed=0
        compose.setContent {
            SanctaFidesTheme(designLanguage="CATHOLIC1",darkModeSetting="DARK",reduceMotion=true,fontScale=1.8f) {
                Box(Modifier.fillMaxSize().background(LocalAppDesign.current.palette.canvas)) {
                    NovenaDayView(n,AppLanguage.PT,1,{},emptySet(),null,{_,_->},{},{completed++},onOpenRosary={opened++})
                }
            }
        }
        reveal("novena_open_guided_rosary","lot66-dock-rosary-pt-180").performTouchInput { click(center) }
        compose.runOnIdle{assertEquals(1,opened);assertEquals(0,completed)}
        reveal("complete_novena_day_button","lot66-dock-complete-pt-180").performTouchInput { click(center) }
        compose.runOnIdle{assertEquals(1,completed)}
        reveal("novena_open_guided_rosary","lot66-dock-rosary-return").assertIsDisplayed()
    }
}
