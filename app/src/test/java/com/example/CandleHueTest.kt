package com.example

import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.example.ui.components.ImageHue
import com.example.ui.theme.DesignLanguage
import com.example.ui.theme.DesignTokens
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** By candlelight the dark takes the colour of the image, and the text reads the same on all of them. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34])
class CandleHueTest {
    private fun picture(sides: Int, middle: Int) = Bitmap.createBitmap(50, 50, Bitmap.Config.ARGB_8888).apply {
        for (x in 0 until 50) for (y in 0 until 50) setPixel(x, y, if (x in 15 until 35) middle else sides)
    }

    @Test fun theSidesLeadAndBlackAndWhiteKeepsTheCandleBrown() {
        assertEquals(230f, ImageHue.lead(picture(Color.rgb(40, 60, 160), Color.rgb(160, 60, 40)))!!, 5f)
        assertNull(ImageHue.lead(picture(Color.GRAY, Color.WHITE)))
    }

    @Test fun textStaysReadableOverEveryHue() {
        val base = DesignTokens.of(DesignLanguage.CATHOLIC1, true)
        fun contrast(a: androidx.compose.ui.graphics.Color, b: androidx.compose.ui.graphics.Color) =
            (maxOf(a.luminance(), b.luminance()) + 0.05f) / (minOf(a.luminance(), b.luminance()) + 0.05f)
        for (hue in 0..359 step 5) {
            val p = DesignTokens.candlelight(base, hue.toFloat()).palette
            for (dark in listOf(p.canvas, p.groupedSurface, p.raised)) {
                assertTrue("$hue text", contrast(p.textPrimary, dark) >= 7f)
                assertTrue("$hue secondary", contrast(p.textSecondary, dark) >= 4.5f)
                assertTrue("$hue gold", contrast(p.accent, dark) >= 4.5f)
            }
        }
    }
}
