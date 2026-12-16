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
import androidx.compose.ui.test.junit4.createAndroidComposeRule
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
@Config(sdk=[34],qualifiers="w320dp-h640dp-xhdpi")
class NovenaR2PastoralContextUiTest {
    @get:Rule val compose=createAndroidComposeRule<ComponentActivity>()
    private val catalog=NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
    private fun capture(name:String)=compose.runOnIdle {
        val v=compose.activity.window.decorView
        val bitmap=Bitmap.createBitmap(v.width,v.height,Bitmap.Config.ARGB_8888)
        try {
            v.draw(Canvas(bitmap))
            val f=File("build/screenshots/novena-r2/$name.png")
            f.parentFile!!.mkdirs()
            f.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG,100,it) }
        } finally { bitmap.recycle() }
    }

    @Test fun laSaletteContextChangesWithDayAndLanguageAndDoesNotGateUntargetedDay() {
        val n=catalog.preload("novena-a-nuestra-senora-de-la-salette")
        val day=mutableStateOf(3)
        val lang=mutableStateOf(AppLanguage.ES)
        var narrated=""
        var completed=0
        compose.setContent {
            SanctaFidesTheme(designLanguage="CATHOLIC1",darkModeSetting="DARK",highContrast=true,reduceMotion=true,fontScale=1.3f) {
                Box(Modifier.fillMaxSize().background(LocalAppDesign.current.palette.canvas)) {
                    NovenaDayView(n,lang.value,day.value,{day.value=it},emptySet(),null,{text,_->narrated=text},{},{completed++})
                }
            }
        }
        fun verify(name:String) {
            val d=n.days[day.value-1]
            val note=d.editorialNote.get(lang.value)
            compose.onNodeWithTag("novena_day_reader").performScrollToNode(hasTestTag("novena_day_editorial_note"))
            compose.onNodeWithText(note,useUnmergedTree=true).assertExists()
            capture(name)
            compose.onNodeWithTag("novena_listen_button").performClick()
            compose.onNode(hasText(note) and hasAnyAncestor(hasTestTag("novena_context_before_audio")),useUnmergedTree=true).assertExists()
            compose.runOnIdle { assertEquals("",narrated) }
            compose.onNodeWithTag("sheet_close").performClick()
            compose.runOnIdle { assertEquals("",narrated) }
            compose.onNodeWithTag("novena_listen_button").performClick()
            compose.onNodeWithTag("novena_context_listen").performClick()
            compose.runOnIdle { assertEquals(d.prayer.get(lang.value),narrated); assertEquals(0,completed); narrated="" }
        }
        verify("r2-pastoral-salette-es-d3")
        compose.runOnIdle { day.value=8;lang.value=AppLanguage.PT }
        verify("r2-pastoral-salette-pt-d8")
        compose.runOnIdle { day.value=5 }
        compose.onNodeWithTag("novena_listen_button").performClick()
        compose.onNodeWithTag("novena_context_before_audio").assertDoesNotExist()
        compose.runOnIdle { assertEquals(n.days[4].prayer.pt,narrated); assertEquals(0,completed) }
    }

    @Test fun philomenaPriorContextSeparatesDevotionalHopeFromAudioAndCompletion() {
        val n=catalog.preload("novena-a-santa-filomena")
        val d=n.days[1]
        var narrated=""
        var completed=0
        compose.setContent {
            SanctaFidesTheme(designLanguage="CATHOLIC1",darkModeSetting="LIGHT",reduceMotion=true,fontScale=1.3f) {
                Box(Modifier.fillMaxSize().background(LocalAppDesign.current.palette.canvas)) {
                    NovenaDayView(n,AppLanguage.EN,2,{},setOf(1),null,{text,_->narrated=text},{},{completed++})
                }
            }
        }
        compose.onNodeWithTag("novena_day_reader").performScrollToNode(hasTestTag("novena_day_editorial_note"))
        compose.onNodeWithText(d.editorialNote.en,useUnmergedTree=true).assertExists()
        capture("r2-pastoral-philomena-en-d2")
        compose.onNodeWithTag("novena_listen_button").performClick()
        compose.onNode(hasText(d.editorialNote.en) and hasAnyAncestor(hasTestTag("novena_context_before_audio")),useUnmergedTree=true).assertExists()
        compose.runOnIdle { assertEquals("",narrated) }
        compose.onNodeWithTag("novena_context_listen").performClick()
        compose.runOnIdle { assertEquals(d.prayer.en,narrated); assertEquals(0,completed) }
    }
}
