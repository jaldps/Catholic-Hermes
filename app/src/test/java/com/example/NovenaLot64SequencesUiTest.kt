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
class NovenaLot64SequencesUiTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private fun reveal(tag:String):SemanticsNodeInteraction {
        compose.onNodeWithTag("novena_day_reader").performScrollToNode(hasTestTag(tag))
        return compose.revealAboveDock(tag).assertIsDisplayed()
    }
    private fun capture(name:String) {
        compose.runOnIdle {
            val view=compose.activity.window.decorView
            val bitmap=Bitmap.createBitmap(view.width,view.height,Bitmap.Config.ARGB_8888)
            try {
                view.draw(Canvas(bitmap))
                val file=File("build/screenshots/novena-r2/$name")
                file.parentFile!!.mkdirs()
                file.outputStream().use{bitmap.compress(Bitmap.CompressFormat.PNG,100,it)}
            } finally {bitmap.recycle()}
        }
    }
    @Test fun threeTrinityCyclesStayIndependentAndRestoreWithoutProgress() {
        val n=NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
            .preload("novena-a-san-pancracio")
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
        repeat(3){reveal("novena_counter_4_add").performClick()}
        reveal("novena_counter_4_value").assertTextEquals("3 / 3")
        reveal("novena_counter_4_add").assertIsNotEnabled()
        reveal("novena_counter_5_add").performClick()
        reveal("novena_counter_6_value").assertTextEquals("0 / 3")
        restoration.emulateSavedInstanceStateRestore()
        reveal("novena_counter_4_value").assertTextEquals("3 / 3")
        reveal("novena_counter_5_value").assertTextEquals("1 / 3")
        reveal("novena_counter_6_value").assertTextEquals("0 / 3")
        capture("lot64-pancras-en-130.png")
        reveal("novena_counter_5_undo").performClick()
        reveal("novena_counter_5_value").assertTextEquals("0 / 3")
        reveal("novena_counter_4_value").assertTextEquals("3 / 3")
        compose.onNodeWithTag("novena_listen_button").performClick()
        if(n.days.first().requiresEditorialContext(lang)) compose.onNodeWithTag("novena_context_listen").performClick()
        compose.runOnIdle {
            val raw=n.days.first().prayer.en
            assertEquals(novenaNarrationText(n.id,lang,raw),narrated)
            assertTrue(narrated.contains("Prayer to the Eternal Father."))
            assertTrue(narrated.contains("Prayer to the Son of God."))
            assertTrue(narrated.contains("Prayer to the Holy Spirit."))
            assertEquals(setOf(9),completed.value)
            day.value=2
        }
        for(at in 4..6) reveal("novena_counter_${at}_value").assertTextEquals("0 / 3")
        compose.runOnIdle{assertEquals(setOf(9),completed.value)}
    }
}