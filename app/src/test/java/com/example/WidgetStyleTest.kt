package com.example

import android.app.Application
import android.graphics.Color
import androidx.core.graphics.ColorUtils
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class WidgetStyleTest {
    @Test fun widgetTypographyUsesBundledInter() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        for ((style, font) in listOf(
            R.style.Catholic1WidgetTitle to R.font.inter_bold,
            R.style.Catholic1WidgetLabel to R.font.inter_medium,
            R.style.Catholic1WidgetBody to R.font.inter_regular,
            R.style.Catholic1WidgetStrong to R.font.inter_semibold
        )) {
            val attributes = app.obtainStyledAttributes(style, intArrayOf(android.R.attr.fontFamily))
            try { assertEquals(font, attributes.getResourceId(0, 0)) }
            finally { attributes.recycle() }
        }
    }

    @Test fun translucentWidgetPaletteKeepsReadableInkOverExtremeWallpapers() {
        try {
            for (night in listOf(false, true)) {
                RuntimeEnvironment.setQualifiers(if (night) "+night" else "+notnight")
                val app = ApplicationProvider.getApplicationContext<Application>()
                for (background in listOf(R.color.widget_glass_top, R.color.widget_glass_bottom)) {
                    val glass = app.getColor(background)
                    assertTrue("Keep translucent surfaces", Color.alpha(glass) in 1..254)
                    for (wallpaper in listOf(Color.BLACK, Color.WHITE)) {
                        val surface = ColorUtils.compositeColors(glass, wallpaper)
                        for (ink in listOf(R.color.widget_ink, R.color.widget_ink_secondary)) {
                            val ratio = ColorUtils.calculateContrast(app.getColor(ink), surface)
                            assertTrue("night=$night, background=$background, contrast=$ratio", ratio >= 4.5)
                        }
                    }
                }
            }
        } finally { RuntimeEnvironment.setQualifiers("+notnight") }
    }
}
