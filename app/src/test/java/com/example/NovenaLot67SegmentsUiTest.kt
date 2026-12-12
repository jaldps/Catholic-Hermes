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
import com.example.ui.screens.KNOTS_NOVENA_ID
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
class NovenaLot67SegmentsUiTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }

    private fun capture(name:String) = compose.runOnIdle {
        val v=compose.activity.window.decorView
        val bitmap=Bitmap.createBitmap(v.width,v.height,Bitmap.Config.ARGB_8888)
        try {
            v.draw(Canvas(bitmap))
            val file=File("build/screenshots/novena-r2/$name.png")
            file.parentFile!!.mkdirs()
            file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG,100,it) }
        } finally { bitmap.recycle() }
    }

    private fun reveal(tag: String): SemanticsNodeInteraction {
        compose.onNodeWithTag("novena_day_reader").performScrollToNode(hasTestTag(tag))
        return compose.onNodeWithTag(tag).performScrollTo().assertIsDisplayed()
    }

    private fun touch(tag: String) {
        val action = reveal(tag).assertIsEnabled()
        val bar = compose.onNodeWithTag("novena_listen_button").fetchSemanticsNode().boundsInRoot
        val bounds = action.fetchSemanticsNode().boundsInRoot
        assertTrue("$tag overlaps the dock: $bounds / $bar", bounds.bottom <= bar.top - with(compose.density){8.dp.toPx()} + 1f)
        action.performTouchInput { click(center) }
    }

    private fun heading(index: Int) {
        compose.onNodeWithTag("novena_segment_heading_$index").assertIsDisplayed()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Heading, Unit))
    }

    private fun value(index: Int, value: String) {
        reveal("novena_counter_" + index + "_value").assertTextEquals(value)
    }

    @Test fun twoSegmentsNavigateAndRestoreWithoutCompletingTheDayOrOtherSegment() {
        val n = catalog.preload(KNOTS_NOVENA_ID)
        val lang = mutableStateOf(AppLanguage.ES)
        val day = mutableStateOf(1)
        val completed = mutableStateOf(setOf(9))
        var guided = 0
        var narrated = ""
        val restore = StateRestorationTester(compose)
        restore.setContent {
            SanctaFidesTheme(designLanguage="CATHOLIC1", darkModeSetting="LIGHT", reduceMotion=true, fontScale=1.3f) {
                Box(Modifier.fillMaxSize().background(LocalAppDesign.current.palette.canvas)) {
                    NovenaDayView(n,lang.value,day.value,{day.value=it},completed.value,null,
                        {text,_->narrated=text},{},{completed.value=completed.value+it},onOpenRosary={guided++})
                }
            }
        }
        reveal("novena_counter_4_add").assertTextContains("Registrar: Decena 1")
        touch("novena_counter_4_add")
        value(4,"1 / 3")
        value(6,"0 / 2")
        touch("novena_segment_4_to_5")
        heading(5)
        capture("lot67-knots-es-proper")
        val proper = n.days.first().prayer.es.split(Regex("\\n\\s*\\n"))[5].trim()
        compose.onNodeWithText(proper,useUnmergedTree=true).assertExists()
        touch("novena_segment_5_to_6")
        heading(6)
        reveal("novena_counter_6_add").assertTextContains("Registrar: Decena 4")
        capture("lot67-knots-es-second")
        touch("novena_counter_6_add")
        value(6,"1 / 2")
        value(4,"1 / 3")
        restore.emulateSavedInstanceStateRestore()
        value(4,"1 / 3")
        value(6,"1 / 2")
        reveal("novena_counter_6_add").assertTextContains("Registrar: Decena 5")
        touch("novena_counter_6_add")
        value(6,"2 / 2")
        reveal("novena_counter_6_add").assertIsNotEnabled()
        touch("novena_segment_6_to_5")
        heading(5)
        touch("novena_segment_5_to_4")
        heading(4)
        value(4,"1 / 3")
        touch("novena_counter_4_undo")
        value(4,"0 / 3")
        value(6,"2 / 2")
        compose.onNodeWithTag("novena_open_guided_rosary").assertDoesNotExist()
        compose.onNodeWithTag("novena_listen_button").performClick()
        compose.onNodeWithTag("novena_context_before_audio").assertIsDisplayed()
        compose.runOnIdle { assertEquals("",narrated) }
        compose.onNodeWithTag("novena_context_listen").performClick()
        compose.runOnIdle {
            assertEquals(n.days[0].prayer.es,narrated)
            assertEquals(setOf(9),completed.value)
            assertEquals(0,guided)
            day.value=2
        }
        value(4,"0 / 3")
        value(6,"0 / 2")
        touch("novena_counter_6_add")
        compose.runOnIdle { lang.value=AppLanguage.EN }
        value(6,"0 / 2")
        reveal("novena_counter_4_add").assertTextContains("Count: Decade 1")
        reveal("novena_counter_6_add").assertTextContains("Count: Decade 4")
        compose.runOnIdle { lang.value=AppLanguage.PT }
        value(4,"0 / 3")
        value(6,"0 / 2")
        reveal("novena_counter_4_add").assertTextContains("Registrar: Mistério 1 do Terço")
        reveal("novena_counter_6_add").assertTextContains("Registrar: Mistério 4 do Terço")
        touch("novena_counter_6_add")
        value(6,"1 / 2")
        value(4,"0 / 3")
        compose.runOnIdle { assertEquals(setOf(9),completed.value); assertEquals(0,guided) }
    }

    @Test fun largePortugueseTextKeepsNavigationAndManualDayCompletionOptional() {
        val n = catalog.preload(KNOTS_NOVENA_ID)
        var completed = 0
        var guided = 0
        compose.setContent {
            SanctaFidesTheme(designLanguage="CATHOLIC1", darkModeSetting="DARK", reduceMotion=true, fontScale=1.8f) {
                Box(Modifier.fillMaxSize().background(LocalAppDesign.current.palette.canvas)) {
                    NovenaDayView(n,AppLanguage.PT,9,{},emptySet(),null,{_,_->},{},{completed++},onOpenRosary={guided++})
                }
            }
        }
        touch("novena_segment_4_to_5")
        heading(5)
        touch("novena_segment_5_to_6")
        heading(6)
        reveal("novena_counter_6_add").assertTextContains("Registrar: Mistério 4 do Terço")
        capture("lot67-knots-pt-180")
        touch("novena_counter_6_add")
        value(6,"1 / 2")
        value(4,"0 / 3")
        compose.runOnIdle { assertEquals(0,completed); assertEquals(0,guided) }
        touch("complete_novena_day_button")
        compose.runOnIdle { assertEquals(1,completed); assertEquals(0,guided) }
    }
}
