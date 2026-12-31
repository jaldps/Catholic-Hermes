package com.example.screenshots

import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.ui.components.*
import com.example.ui.components.BeadKind.*
import com.example.ui.theme.SanctaFidesTheme
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** A picture of the rosary by candlelight alone: every piece, some colours, upright and lying down. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class StrandShotTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val decade = listOf(LARGE) + List(10) { SMALL }
    private val rosary = listOf(CRUCIFIX, LARGE, SMALL, SMALL, SMALL) + List(5) { decade }.flatten() + MEDAL

    private fun picture(): Bitmap = compose.runOnUiThread {
        val root = compose.activity.window.decorView
        Bitmap.createBitmap(root.width, root.height, Bitmap.Config.ARGB_8888).also { root.draw(android.graphics.Canvas(it)) }
    }

    private fun shoot(name: String, dark: Boolean, content: @Composable () -> Unit) {
        for (file in compose.activity.assets.list("beads")!!) BeadPictures.load(compose.activity, file.removeSuffix(".webp"))
        compose.setContent { SanctaFidesTheme(designLanguage = "CATHOLIC1", darkModeSetting = if (dark) "DARK" else "LIGHT", reduceMotion = true) { content() } }
        compose.waitForIdle()
        File("build/screenshots/$name.png").apply { parentFile!!.mkdirs() }.outputStream().use { picture().compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test fun byCandlelight() = shoot("strand_candle", dark = true) {
        fun made(kinds: List<BeadKind>, look: RosaryLook = RosaryLook.Default, color: Long? = null) = rosaryPieces(kinds, kinds.map { color?.let { Color(it) } }, look)
        Column(Modifier.width(411.dp).background(Color(0xFF24160B)).padding(horizontal = 22.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(CandleBeads(0, made(rosary)), CandleBeads(1, made(rosary, RosaryPreset.JEWELS.look)), CandleBeads(5, made(rosary, RosaryPreset.JEWELS.look)), CandleBeads(18, made(rosary, RosaryPreset.JEWELS.look)),
                CandleBeads(10, made(rosary, RosaryPreset.EBONY.look)), CandleBeads(4, made(decade, color = 0xFF6A3D9A)), CandleBeads(4, made(decade, color = 0xFFFFFFFF)), CandleBeads(3, made(List(9) { KNOT }))
            ).forEach { Strand(it, beside = false, glow = { 1f }, Modifier) }
            Strand(CandleBeads(5, made(decade)), beside = true, glow = { 1f }, Modifier)
        }
    }

    @Test fun byDay() = page("strand_day", dark = false)
    @Test fun byNight() = page("strand_night", dark = true)

    private fun page(name: String, dark: Boolean) = shoot(name, dark) {
        Column(Modifier.width(411.dp).fillMaxHeight().background(com.example.ui.theme.LocalAppDesign.current.palette.canvas)) {
            for ((at, preset) in listOf(0 to RosaryPreset.OLIVE, 9 to RosaryPreset.OLIVE, 0 to RosaryPreset.JEWELS, 5 to RosaryPreset.JEWELS, 22 to RosaryPreset.JEWELS, 60 to RosaryPreset.JEWELS, 16 to RosaryPreset.EBONY, 7 to RosaryPreset.PEARL, 7 to RosaryPreset.LAPIS))
                BeadReel(rosary, at, {}, Modifier, height = 62.dp, flat = true, pieces = rosaryPieces(rosary, emptyList(), preset.look))
            for (color in listOf(0xFF6A3D9A, 0xFFFFFFFF)) decade.map { Color(color) }.let { BeadReel(decade, 4, {}, Modifier, height = 62.dp, flat = true, style = BeadStyle(it), pieces = rosaryPieces(decade, it, RosaryLook.Default)) }
            BeadReel(rosary, 9, {}, Modifier, height = 48.dp, flat = true)
        }
    }

    /** Frames of the string going by, thirty a second, for a film: only with -Pshots.details=film. */
    @Test fun film() {
        org.junit.Assume.assumeTrue("film" in System.getProperty("shots.details").orEmpty())
        val looks = listOf(RosaryPreset.OLIVE.look, RosaryPreset.JEWELS.look)
        var at by mutableIntStateOf(0)
        for (file in compose.activity.assets.list("beads")!!) BeadPictures.load(compose.activity, file.removeSuffix(".webp"))
        compose.mainClock.autoAdvance = false
        compose.setContent {
            SanctaFidesTheme(designLanguage = "CATHOLIC1", darkModeSetting = "LIGHT", reduceMotion = false) {
                Column(Modifier.width(411.dp).background(com.example.ui.theme.LocalAppDesign.current.palette.canvas)) {
                    for (look in looks) BeadReel(rosary, at, {}, Modifier.padding(vertical = 14.dp), height = 62.dp, flat = true, pieces = remember { rosaryPieces(rosary, emptyList(), look) })
                    Column(Modifier.background(Color(0xFF24160B)).padding(horizontal = 22.dp, vertical = 12.dp).height(170.dp)) {
                        for (look in looks) Strand(CandleBeads(at, remember { rosaryPieces(rosary, emptyList(), look) }), beside = false, glow = { 1f }, Modifier.requiredHeight(80.dp))
                    }
                }
            }
        }
        val folder = File("build/screenshots/film").apply { deleteRecursively(); mkdirs() }
        var n = 0
        fun run(frames: Int) = repeat(frames) {
            compose.mainClock.advanceTimeBy(33)
            val image = picture()
            File(folder, "%04d.jpg".format(n++)).outputStream().use { image.compress(Bitmap.CompressFormat.JPEG, 94, it) }
            image.recycle()
        }
        run(20)
        // Down the first beads, back to the crucifix, and on into the first decade.
        for (next in listOf(1, 2, 3, 2, 1, 0, 1, 2, 3, 4, 5, 6, 7, 8, 9)) {
            compose.runOnUiThread { at = next }
            run(if (next < 2) 66 else if (rosary[next] == LARGE) 36 else 24)
        }
    }
}
