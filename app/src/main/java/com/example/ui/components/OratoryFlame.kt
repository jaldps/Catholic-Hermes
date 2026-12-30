package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.animation.core.withInfiniteAnimationFrameMillis
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.ui.design.rememberAssetBitmap
import com.example.ui.theme.LocalAppDesign
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * One of the five photographed candles of «Mi oratorio». Lengths are in the oratory's own units, measured from the
 * foot of the flame: [left], [top], [right] and [bottom] frame the wax in assets/candles/<kind>.webp.
 */
internal enum class OratoryWax(val left: Float, val top: Float, val right: Float, val bottom: Float) {
    AMBER(-97f, -87f, 95f, 167f),
    IVORY(-56f, -40f, 77f, 205f),
    BEESWAX(-43f, -30f, 50f, 181f),
    /** The only one in a glass: it is seen whole, standing on something. */
    VOTIVE(-128f, -98f, 126f, 66f),
    WHITE(-70f, -57f, 72f, 202f);

    val width get() = right - left
}

/**
 * The flame of «Mi oratorio», the same one its page draws (assets/oratory/oratory.js, `frame`): a column of hot gas
 * whose tip remembers the air that moved its foot a moment before.
 */
internal class OratoryFlame(private val lut: IntArray, private val density: Int) {
    private val columns = 104 * density
    private val rows = 152 * density
    private val pixels = IntArray(columns * rows)
    private val bitmap = Bitmap.createBitmap(columns, rows, Bitmap.Config.ARGB_8888)
    val image: ImageBitmap = bitmap.asImageBitmap()
    /** Where the middle of the flame leans, its height, and how bright it burns. */
    var center = 0f; private set
    var height = 88f; private set
    var brightness = 0.86f; private set

    fun burn(seconds: Double, air: Float, tall: Boolean) {
        val t = seconds
        val eddy = air * (0.28 + 1.72 * smooth((noise(t * 0.77 + 48) + 0.22) / 1.12))
        val pressure = noise(t * 2.2 + 66) * 0.66 + noise(t * 5.35 + 159) * 0.26 + noise(t * 12.8 + 900) * 0.08
        val energy = air * pressure + 0.19 * eddy * noise(t * 8 + 333)
        val h = (if (tall) 105 else 88) + energy * 13 - eddy * 3
        val radius = 12.9 * (1 - energy * 0.086 + 0.045 * noise(t * 4 + 105) * eddy)
        height = h.toFloat()
        brightness = (0.86 * (0.94 + energy * 0.11 + 0.04 * eddy * noise(t * 9))).coerceIn(0.0, 1.0).toFloat()
        pixels.fill(0)
        val lines = (h * density).toInt()
        for (row in 0 until lines) {
            val u = row / (h * density)
            val time = t - 0.155 * u
            val sway = air * (10 * noise(time * 1.39 + 53) + 4 * noise(time * 3.15 + 143))
            val ripple = eddy * (6 * noise(time * 5.3 + 92) + 2 * noise(time * 12 + 58))
            val x = -1 + u * sway + u * u * (ripple + 1.6)
            if (u < 0.59) center = x.toFloat()
            val w = radius * (1 - u).pow(0.82) * smooth(u / 0.29).pow(0.205) * 1.23 *
                (1 + 0.057 * eddy * noise(time * 9 + 106) + 0.032 * noise(time * 4 + 77) * air)
            if (w < 0.04) continue
            val c = (52 + x) * density
            val width = w * density
            val line = rows - density - row
            if (line !in 0 until rows) continue
            val level = (255 * (u + 0.012 * eddy * noise(time * 7 + 700) * kotlin.math.sin(u * Math.PI)).coerceIn(0.0, 1.0)).roundToInt() * 256
            for (k in maxOf(0, floor(c - width * 1.1).toInt())..minOf(columns - 1, ceil(c + width * 1.1).toInt())) {
                val f = abs(k - c) / width
                if (f < 1.1) pixels[line * columns + k] = lut[level + (160 * f).toInt()]
            }
        }
        bitmap.setPixels(pixels, 0, columns, 0, 0, columns, rows)
    }

    companion object {
        private var ready: IntArray? = null
        fun readyLight(): IntArray? = ready

        /** Light gathered through the flame's shell: a dark cone rich in fuel, a blue zone below, amber at the edge. */
        fun light(): IntArray = ready ?: IntArray(256 * 256) { at ->
            val y = (at / 256) / 255.0
            val r = (at % 256) / 160.0
            val shell = exp(-((r - 0.84).pow(2)) / 0.048)
            val edge = smooth((1.09 - r) / 0.24)
            val depth = sqrt((1 - r * r).coerceAtLeast(0.0))
            val tip = smooth((1 - y) / 0.112)
            val burning = smooth((y - 0.038) / 0.19)
            val core = smooth((y + 0.18 * r * r - 0.139) / 0.186)
            val blue = exp(-((y - 0.074).pow(2)) / 0.0065) * (0.16 + 0.84 * shell) * smooth(y / 0.06)
            val heat = burning * (0.04 + 0.96 * core) * (depth + shell * 0.16) * tip
            val amber = burning * (0.13 + core * 0.87) * (0.25 + shell * 0.75) * tip
            fun channel(v: Double) = (255 * v.coerceIn(0.0, 1.0)).roundToInt()
            (channel(edge * (0.56 * blue + heat * 3 + amber * 1.1)) shl 24) or
                (channel(heat * 4.2 + amber * 1.6 + blue * 0.25) shl 16) or
                (channel(heat * 1.17 + amber * 0.30 + blue * 0.48) shl 8) or
                channel(heat.pow(2.5) * 0.90 + amber * 0.11 + blue * 0.93)
        }.also { ready = it }

        private fun smooth(x: Double): Double { val v = x.coerceIn(0.0, 1.0); return v * v * (3 - 2 * v) }

        private fun hash(n: Int): Double {
            var x = (n xor (n ushr 16)) * 0x7feb352d
            x = (x xor (x ushr 15)) * 0x846ca68b.toInt()
            return ((x xor (x ushr 16)).toLong() and 0xffffffffL) / 2147483648.0 - 1
        }

        private fun noise(t: Double): Double {
            val i = floor(t).toInt()
            val a = hash(i)
            return a + (hash(i + 1) - a) * smooth(t - i)
        }
    }
}

/** A candle ready to be drawn anywhere: its wax and, while it is lit, its flame. */
@Stable
internal class OratoryCandlePainter(val wax: OratoryWax) {
    internal var body by mutableStateOf<ImageBitmap?>(null)
    internal var flame by mutableStateOf<OratoryFlame?>(null)
    /** Counts the frames, so only the drawing that reads it is repeated. */
    internal var frame by mutableLongStateOf(0L)

    /** The light the candle sheds around it, to be drawn over what it stands before. */
    fun DrawScope.glow(foot: Offset, unit: Float, radius: Float, strength: Float) {
        frame
        val f = flame ?: return
        val center = Offset(foot.x + f.center * unit, foot.y - f.height * 0.45f * unit)
        val a = (strength * f.brightness / 0.86f).coerceIn(0f, 1f)
        drawCircle(
            Brush.radialGradient(0f to Warm.copy(alpha = a), 0.35f to Warm.copy(alpha = a * 0.35f), 0.7f to Warm.copy(alpha = a * 0.06f),
                1f to Warm.copy(alpha = 0f), center = center, radius = radius),
            radius, center, blendMode = BlendMode.Screen
        )
    }

    /** [foot] is the foot of the flame; [unit], how many pixels one of the oratory's units takes. */
    fun DrawScope.candle(foot: Offset, unit: Float, dim: Float = 1f) {
        val f = flame
        body?.let {
            val shade = if (f == null) 0.5f * dim else dim
            drawImage(it, dstOffset = IntOffset((foot.x + wax.left * unit).roundToInt(), (foot.y + wax.top * unit).roundToInt()),
                dstSize = IntSize((wax.width * unit).roundToInt(), ((wax.bottom - wax.top) * unit).roundToInt()),
                colorFilter = if (shade < 1f) ColorFilter.tint(Color(shade, shade, shade), BlendMode.Modulate) else null,
                filterQuality = FilterQuality.Medium)
        }
        if (f == null) return
        frame
        val x = foot.x + f.center * unit
        // Light that passes through the wax and shines on its melted pool.
        val span = (if (wax == OratoryWax.AMBER) 94f else 74f) * unit
        val pool = Offset(foot.x + f.center * 0.9f * unit, foot.y - 9f * unit)
        drawCircle(Brush.radialGradient(0f to Color(1f, 0.655f, 0.259f, 0.35f * f.brightness), 0.52f to Color(0.984f, 0.541f, 0.071f, 0.10f * f.brightness),
            1f to Color(1f, 0.369f, 0f, 0f), center = pool, radius = span), span, pool, blendMode = BlendMode.Plus)
        val halo = f.height * 0.65f * unit
        val middle = Offset(x, foot.y - 8f * unit - f.height * 0.45f * unit)
        drawCircle(Brush.radialGradient(0f to Color(1f, 0.725f, 0.239f, 0.42f * f.brightness), 0.53f to Color(1f, 0.51f, 0.055f, 0.13f * f.brightness),
            1f to Color(1f, 0.4f, 0f, 0f), center = middle, radius = halo), halo, middle, blendMode = BlendMode.Plus)
        drawImage(f.image, dstOffset = IntOffset((foot.x - 52 * unit).roundToInt(), (foot.y - 159 * unit).roundToInt()),
            dstSize = IntSize((104 * unit).roundToInt(), (152 * unit).roundToInt()), filterQuality = FilterQuality.Medium)
        // The charred wick and its live tip.
        val wick = Path().apply {
            moveTo(foot.x + 1f * unit, foot.y)
            quadraticTo(foot.x, foot.y - 14f * unit, foot.x - 3f * unit, foot.y - 21f * unit)
            quadraticTo(foot.x - 4f * unit, foot.y - 25f * unit, foot.x - 2f * unit, foot.y - 28f * unit)
        }
        drawPath(wick, Color(0xFF251613), style = Stroke(2.8f * unit, cap = StrokeCap.Round))
        drawLine(Color(0xFFE5480C), Offset(foot.x - 3.1f * unit, foot.y - 21f * unit), Offset(foot.x - 2f * unit, foot.y - 28f * unit), 2.6f * unit, StrokeCap.Round)
        drawCircle(Color(0xFFFFCB71), 1.3f * unit, Offset(foot.x - 2.1f * unit, foot.y - 28f * unit))
    }

    private companion object { val Warm = Color(0xFFFFBE5A) }
}

/** [sharp] for a candle that fills part of the screen; the one in the header needs a quarter of the points. */
@Composable
internal fun rememberOratoryCandle(kind: Int, lit: Boolean, still: Boolean, sharp: Boolean): OratoryCandlePainter {
    val wax = OratoryWax.entries[kind.coerceIn(0, OratoryWax.entries.lastIndex)]
    val painter = remember(wax) { OratoryCandlePainter(wax) }
    painter.body = rememberAssetBitmap("candles/${wax.ordinal}.webp", 520)
    val calm = still || LocalAppDesign.current.reduceMotion
    LaunchedEffect(painter, lit, calm, sharp) {
        if (!lit) { painter.flame = null; return@LaunchedEffect }
        val light = OratoryFlame.readyLight() ?: withContext(Dispatchers.Default) { OratoryFlame.light() }
        val flame = OratoryFlame(light, if (sharp) 2 else 1)
        val tall = wax == OratoryWax.AMBER
        flame.burn(0.0, 0f, tall)
        painter.flame = flame
        painter.frame++
        // Thirty times a second, as on the oratory's page.
        var last = 0L
        if (!calm) while (true) withInfiniteAnimationFrameMillis { now ->
            if (now - last >= 32) {
                last = now
                flame.burn(now % 10_000_000L / 1000.0, 0.58f, tall)
                painter.frame++
            }
        }
    }
    return painter
}

/** The size at which [wax] is [width] wide, or [most] at the largest. */
internal fun waxUnit(wax: OratoryWax, width: Float, most: Float): Float = minOf(most, width / wax.width)
