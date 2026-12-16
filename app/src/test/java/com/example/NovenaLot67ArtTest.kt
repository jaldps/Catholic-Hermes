package com.example

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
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

/** Controlled missing image, never a live HTTP dependency. Check the actual reader art pixels. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w320dp-h640dp-xhdpi")
class NovenaLot67ArtTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }

    private fun artColors(name: String? = null): Int {
        val bounds = compose.onNodeWithTag("novena_day_art").fetchSemanticsNode().boundsInWindow
        return compose.runOnIdle {
            val view = compose.activity.window.decorView
            val location = IntArray(2)
            view.getLocationInWindow(location)
            val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            try {
                view.draw(Canvas(bitmap))
                if (name != null) {
                    val file = File("build/screenshots/novena-r2/$name.png")
                    file.parentFile!!.mkdirs()
                    file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG,100,it) }
                }
                // Ignore the edges, border and corners of the art card.
                val left = (bounds.left-location[0]+bounds.width*0.15f).toInt().coerceIn(0,bitmap.width-1)
                val right = (bounds.right-location[0]-bounds.width*0.15f).toInt().coerceIn(left+1,bitmap.width)
                val top = (bounds.top-location[1]+bounds.height*0.15f).toInt().coerceIn(0,bitmap.height-1)
                val bottom = (bounds.bottom-location[1]-bounds.height*0.15f).toInt().coerceIn(top+1,bitmap.height)
                val colors = mutableSetOf<Int>()
                for (y in top until bottom step 4) for (x in left until right step 4) {
                    colors.add(bitmap.getPixel(x,y) and 0x00f0f0f0)
                }
                colors.size
            } finally { bitmap.recycle() }
        }
    }

    @Test fun bundledMaryArtAppearsInPortugueseRosaryReaderWhenTheRequestedImageFails() {
        val original = catalog.preload("novena-a-la-virgen-del-rosario")
        assertEquals("https://catholicnovenaapp.com/assets/images/our-lady-of-the-rosary-novena.png",original.imageUrl)
        val fallback = compose.activity.assets.open("heroes/lumen/mary.jpg").use { BitmapFactory.decodeStream(it) }
        assertNotNull("Bundled fallback cannot decode",fallback)
        fallback!!.recycle()
        val n = original.copy(imageUrl="file:///android_asset/heroes/lumen/lot67-deliberately-missing.jpg")
        assertTrue(runCatching { compose.activity.assets.open("heroes/lumen/lot67-deliberately-missing.jpg").close() }.isFailure)
        compose.setContent {
            SanctaFidesTheme(designLanguage="CATHOLIC1",darkModeSetting="DARK",reduceMotion=true,fontScale=1.8f) {
                Box(Modifier.fillMaxSize().background(LocalAppDesign.current.palette.canvas)) {
                    NovenaDayView(n,AppLanguage.PT,1,{},emptySet(),null,{_,_->},{},{})
                }
            }
        }
        compose.onNodeWithTag("novena_day_reader").performScrollToNode(hasTestTag("novena_day_art"))
        compose.onNodeWithTag("novena_day_art").performScrollTo().assertIsDisplayed()
        val initial = artColors("lot67-art-initial")
        var settled = initial
        try {
            compose.waitUntil(timeoutMillis=15000) {
                settled = artColors()
                settled > 24
            }
        } finally {
            settled = artColors("lot67-art-settled")
            println("LOT67_ART initial_colors=$initial settled_colors=$settled")
        }
        assertTrue("Expected varied art pixels, not a flat card: $settled",settled > 24)
    }
}
