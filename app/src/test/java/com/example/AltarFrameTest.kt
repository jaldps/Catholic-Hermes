package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.ui.components.Altar
import com.example.ui.components.CandlelightPage
import com.example.ui.components.altarFrame
import com.example.ui.design.decodeAssetForTest
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.SanctaFidesTheme
import java.io.File
import kotlin.math.abs
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The pictures of Orar are the app's own, and by candlelight their figure is centred above the first word. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-mdpi")
class AltarFrameTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val context get() = ApplicationProvider.getApplicationContext<Context>()
    private fun read(path: String) = context.assets.open(path).bufferedReader().use { it.readText() }
    private val frames by lazy {
        val all = JSONObject(read("image_frames.json"))
        all.keys().asSequence().associateWith { k -> all.getJSONArray(k).let { b -> Rect(b.getInt(0) / 100f, b.getInt(1) / 100f, b.getInt(2) / 100f, b.getInt(3) / 100f) } }
    }

    @Test fun everyNovenaPictureIsBundledCreditedAndMarked() {
        val text = read("novenas/index.json")
        assertEquals("a picture from the network", false, Regex("\"image\"\\s*:\\s*\"http|imageUrl|catholicnovenaapp\\.com/wp").containsMatchIn(text))
        val pictures = Regex("\"image\"\\s*:\\s*\"([^\"]+)\"").findAll(text).map { it.groupValues[1] }.toSet()
        assertEquals("not marked", emptyList<String>(), pictures.filter { it !in frames })
        assertEquals("missing", emptyList<String>(), frames.keys.filter { runCatching { context.assets.open(it).close() }.isFailure })
        // The heroes carry theirs in the Rosary's own credits page.
        com.example.data.repository.DevotionImageCredits.install(context)
        assertEquals("no credit", emptyList<String>(), pictures.filter { !it.startsWith("heroes/") && com.example.data.repository.DevotionImageCredits.forAsset(it) == null })
    }

    @Test fun everyFigureIsCentredAboveTheText() {
        val off = mutableListOf<String>()
        for ((asset, subject) in frames) {
            val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.assets.open(asset).use { BitmapFactory.decodeStream(it, null, o) }
            for ((width, height) in listOf(360f to 640f, 411f to 891f, 800f to 1280f)) {
                val top = 32f; val line = maxOf(height * 0.30f, 172f) - 4f
                val r = altarFrame(IntSize(o.outWidth, o.outHeight), subject, width, top, line, 440f)
                val x = r.left + subject.center.x * r.width
                val head = r.top + subject.top * r.height
                if (abs(x - width / 2) > width * 0.09f) off += "$asset $width: figure at ${(x / width * 100).toInt()} %"
                if (head < -1f || head > line * 0.62f) off += "$asset $width: head at ${head.toInt()} of ${line.toInt()}"
            }
        }
        assertEquals(off.joinToString("\n"), 0, off.size)
    }

    /** `-Pshots.details=altar`: draws every picture as the app frames it, for the eye. */
    @Test fun drawEveryAltar() {
        assumeTrue(System.getProperty("shots.details").orEmpty().contains("altar"))
        val out = File("build/screenshots/altar").apply { deleteRecursively(); mkdirs() }
        var page by mutableStateOf<CandlelightPage?>(null)
        compose.setContent {
            SanctaFidesTheme(designLanguage = "CATHOLIC1", darkModeSetting = "DARK", reduceMotion = true) {
                Box(Modifier.fillMaxWidth().height(410.dp).background(LocalAppDesign.current.palette.canvas)) {
                    page?.let { Altar(it, false, 70, 410.dp, 32.dp, 263.dp, { 267 }) { 0 } }
                }
            }
        }
        for (asset in frames.keys) {
            decodeAssetForTest(context, asset, 1080)
            page = CandlelightPage(key = asset, artAsset = asset, parts = emptyList())
            compose.waitForIdle()
            val picture = Bitmap.createBitmap(411, 410, Bitmap.Config.ARGB_8888)
            compose.runOnUiThread { compose.activity.window.decorView.draw(android.graphics.Canvas(picture)) }
            File(out, asset.replace('/', '~').substringBeforeLast('.') + ".png").outputStream().use { picture.compress(Bitmap.CompressFormat.PNG, 90, it) }
        }
    }
}
