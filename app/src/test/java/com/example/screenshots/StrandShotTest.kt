package com.example.screenshots

import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.ui.components.BeadKind
import com.example.ui.components.BeadKind.*
import com.example.ui.components.CandleBeads
import com.example.ui.components.Strand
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
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
class StrandShotTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun strands() {
        val ten = List(10) { SMALL }
        fun stained(kinds: List<BeadKind>, color: Long) = CandleBeads(4, kinds, kinds.map { Color(color) })
        compose.setContent {
            SanctaFidesTheme(designLanguage = "CATHOLIC1", darkModeSetting = "DARK", reduceMotion = true) {
                Column(Modifier.width(411.dp).background(Color(0xFF24160B)).padding(horizontal = 22.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        CandleBeads(5, listOf(LARGE) + ten), CandleBeads(0, listOf(CRUCIFIX, LARGE, SMALL, SMALL, SMALL)), CandleBeads(5, listOf(LARGE, SMALL, SMALL, SMALL, LARGE, MEDAL)),
                        stained(listOf(LARGE) + ten, 0xFFFFFFFF), stained(listOf(LARGE) + ten, 0xFF6A3D9A), stained(List(9) { SMALL }, 0xFFB22222),
                        CandleBeads(20, List(33) { SMALL }), CandleBeads(3, List(5) { SEPARATOR } + LARGE), CandleBeads(3, List(9) { KNOT })
                    ).forEach { Strand(it, beside = false, glow = { 1f }, Modifier) }
                    Strand(CandleBeads(5, listOf(LARGE) + ten), beside = true, glow = { 1f }, Modifier)
                }
            }
        }
        val end = System.currentTimeMillis() + 6000
        while (System.currentTimeMillis() < end) { compose.waitForIdle(); Thread.sleep(50) }
        val out = File("build/screenshots/strand.png").apply { parentFile!!.mkdirs() }
        val image = compose.runOnIdle {
            val root = compose.activity.window.decorView
            Bitmap.createBitmap(root.width, root.height, Bitmap.Config.ARGB_8888).also { root.draw(android.graphics.Canvas(it)) }
        }
        out.outputStream().use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
