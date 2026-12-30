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
import kotlin.math.sin
import kotlin.math.sqrt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * One of the ten candles of «Mi oratorio», path-traced beforehand (tools/oratory_scene). Lengths are in the oratory's own
 * units, measured from the foot of the flame: how far each candle reaches to every side.
 */
internal enum class OratoryWax(val left: Float, val top: Float, val right: Float, val bottom: Float) {
    AMBER(-98f, -86f, 98f, 214f),
    IVORY(-62f, -46f, 66f, 205f),
    BEESWAX(-48f, -30f, 48f, 200f),
    VOTIVE(-101f, -46f, 101f, 98f),
    WHITE(-74f, -55f, 74f, 206f),
    PASCHAL(-67f, -49f, 67f, 205f),
    BLUE(-73f, -33f, 73f, 165f),
    CANDLESTICK(-78f, -29f, 78f, 208f),
    CLAY(-18f, -30f, 172f, 58f),
    CRYSTAL(-92f, -46f, 92f, 98f);

    val width get() = right - left
    /** Low enough to be seen whole, standing on something; the others go on below their place. */
    val whole get() = bottom < 110f

    companion object {
        /** What every picture frames, in the same units. */
        const val LEFT = -170f
        const val TOP = -96f
        const val WIDTH = 340f
        const val HEIGHT = 372f
    }
}

/** How the flame burns; the same table as `STYLES` in assets/oratory/flame.js. */
internal enum class FlameStyle(
    val height: Double, val width: Double, val air: Double, val pace: Double,
    val breath: Boolean = false, val dance: Double = 0.0, val sparks: Int = 0
) {
    NATURAL(1.0, 1.0, 1.0, 1.0),
    QUIET(.72, .94, .28, .55),
    BREATH(.94, 1.0, .34, .6, breath = true),
    DANCE(1.03, .97, 1.3, 1.12, dance = 10.0),
    TALL(1.27, 1.09, 1.12, 1.2),
    SPARKS(1.04, 1.02, 1.08, 1.05, sparks = 6);

    /** How high the tip may come above its foot, in the oratory's units, at the tallest moment on [wax]. */
    fun reach(wax: OratoryWax): Float = height.toFloat() * if (wax == OratoryWax.AMBER) 120f else 101f
}

/** A spark: where it is from the middle of the flame's foot, where it was a moment before, and how bright. */
internal class FlameSpark(val x: Float, val y: Float, val dx: Float, val dy: Float, val alpha: Float)

/**
 * The flame of «Mi oratorio», the same one its page draws (assets/oratory/flame.js, `burn`): a column of glowing gas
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
    var sparks = emptyList<FlameSpark>(); private set
    /** How strongly the pictures of the candle lit from each side show; see `layers` in flame.js. */
    val lit: Pair<Float, Float> get() {
        val b = (brightness * 1.12f).coerceIn(0f, 1f)
        val m = smooth(0.5 + center / 22.0).toFloat()
        val right = b * m
        return b * (1 - m) / maxOf(0.001f, 1 - right) to right
    }

    /** [air] is 0 for a flame that keeps still. */
    fun burn(seconds: Double, air: Float, tall: Boolean, style: FlameStyle = FlameStyle.NATURAL) {
        val still = air == 0f
        val t = seconds * style.pace
        val wind = air * style.air
        val eddy = wind * (0.28 + 1.72 * smooth((noise(t * 0.77 + 48) + 0.22) / 1.12))
        val pressure = noise(t * 2.2 + 66) * 0.66 + noise(t * 5.35 + 159) * 0.26 + noise(t * 12.8 + 900) * 0.08
        var pop = 0.0
        if (style.sparks > 0) {
            val thrown = mutableListOf<FlameSpark>()
            if (!still) for (i in 0 until style.sparks) {
                val every = 2.1 + 0.47 * i
                val at = seconds + i * 1.37
                val n = floor(at / every).toInt()
                val age = at - n * every
                val life = 0.55 + 0.35 * abs(hash(n * 31 + i * 977))
                if (hash(n * 57 + i * 331) < -0.15) continue
                pop += 0.10 * exp(-age * 16)
                val side = 58 * hash(n * 7 + i * 191)
                if (age < life) thrown += FlameSpark(
                    (5 * hash(n * 13 + i * 71) + side * age).toFloat(), (58 + (170 + 40 * hash(n * 3 + i * 41)) * age - 70 * age * age).toFloat(),
                    (side * 0.035).toFloat(), ((170 - 140 * age) * 0.035).toFloat(), (1 - age / life).pow(1.5).toFloat()
                )
            }
            sparks = thrown
        }
        val lungs = if (style.breath && !still) breathing(seconds) - 0.5 else 0.0
        val energy = wind * pressure + 0.19 * eddy * noise(t * 8 + 333)
        val h = minOf(149.0, ((if (tall) 105 else 88) + energy * 13 - eddy * 3) * style.height * (1 + 0.34 * lungs))
        val radius = 12.9 * style.width * (1 - energy * 0.086 + 0.045 * noise(t * 4 + 105) * eddy) * (1 + 0.10 * lungs)
        height = h.toFloat()
        brightness = (0.86 * (0.94 + energy * 0.11 + 0.04 * eddy * noise(t * 9) + 0.20 * lungs + pop)).coerceIn(0.0, 1.0).toFloat()
        pixels.fill(0)
        val lines = (h * density).toInt()
        for (row in 0 until lines) {
            val u = row / (h * density)
            val time = t - 0.155 * u
            val swing = if (style.dance > 0 && !still) style.dance * sin(2 * Math.PI * (seconds / 3.4 - 0.30 * u)) * minOf(1.0, air * 1.6) else 0.0
            val sway = wind * (10 * noise(time * 1.39 + 53) + 4 * noise(time * 3.15 + 143)) + swing
            val ripple = eddy * (6 * noise(time * 5.3 + 92) + 2 * noise(time * 12 + 58))
            val x = -1 + u * sway + u * u * (ripple + 1.6)
            if (u < 0.59) center = x.toFloat()
            // Broad at a quarter of its height, then drawn up to a point.
            val w = radius * 1.24 * (1 - u).pow(0.54) * (1 - 0.34 * smooth((u - 0.38) / 0.62)) * smooth((u + 0.012) / 0.30).pow(0.27) *
                (1 + 0.057 * eddy * noise(time * 9 + 106) + 0.032 * noise(time * 4 + 77) * wind)
            if (w < 0.04) continue
            val c = (52 + x) * density
            val width = w * density
            val line = rows - density - row
            if (line !in 0 until rows) continue
            val level = (255 * (u + 0.02 * eddy * noise(time * 7 + 700) * sin(u * Math.PI)).coerceIn(0.0, 1.0)).roundToInt() * 256
            for (k in maxOf(0, floor(c - width * 1.55).toInt())..minOf(columns - 1, ceil(c + width * 1.55).toInt())) {
                val f = abs(k - c) / width
                if (f < 1.55) pixels[line * columns + k] = lut[level + (160 * f).toInt()]
            }
        }
        bitmap.setPixels(pixels, 0, columns, 0, 0, columns, rows)
    }

    companion object {
        private var ready: IntArray? = null
        fun readyLight(): IntArray? = ready

        /** The colour of each height and distance from the axis; explained in `light`, in flame.js. */
        fun light(): IntArray = ready ?: IntArray(256 * 256) { at ->
            val y = (at / 256) / 255.0
            val r = (at % 256) / 160.0
            fun bell(x: Double) = exp(-x * x)
            val depth = sqrt((1 - r * r).coerceAtLeast(0.0))
            val shell = bell((r - 0.86) / 0.15)
            val rise = smooth((y - 0.05) / 0.40)
            val fall = 1 - 0.62 * smooth((y - 0.55) / 0.45)
            val dark = 1 - 0.80 * bell((y - 0.10) / 0.15) * bell(r / 0.62)
            val veil = if (r > 0.92) bell((r - 0.92) / 0.24) else 0.0
            val heat = (2.5 * depth * rise * fall + 0.42 * shell * smooth((y - 0.03) / 0.2) * (1 - 0.8 * y)) * dark + 0.20 * veil * rise * (1 - 0.5 * y)
            val tip = smooth((1 - y) / 0.10)
            val blue = if (r < 1.2) 0.62 * bell((y - 0.055) / 0.060) * (0.22 + 0.78 * shell) * smooth(y / 0.03) else 0.0
            val red = (1 - exp(-heat * 5.2)) * tip + 0.16 * blue
            val green = (1 - exp(-heat * 2.15)) * tip + 0.36 * blue
            val cold = (1 - exp(-heat * 0.62)) * tip + blue
            val a = maxOf(red, green, cold).coerceIn(0.0, 1.0)
            fun channel(v: Double) = (255 * v.coerceIn(0.0, 1.0)).roundToInt()
            if (a < 0.004) 0 else (channel(a) shl 24) or (channel(red / a) shl 16) or (channel(green / a) shl 8) or channel(cold / a)
        }.also { ready = it }

        /** Four seconds in and six out. */
        private fun breathing(t: Double): Double {
            val p = (t / 10) % 1
            return if (p < 0.4) smooth(p / 0.4) else 1 - smooth((p - 0.4) / 0.6)
        }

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
    /** Unlit; and lit, by one picture or by two whose flame leans to each side. */
    internal var body by mutableStateOf<ImageBitmap?>(null)
    internal var lit by mutableStateOf<ImageBitmap?>(null)
    internal var litRight by mutableStateOf<ImageBitmap?>(null)
    internal var flame by mutableStateOf<OratoryFlame?>(null)
    /** Counts the frames, so only the drawing that reads it is repeated. */
    internal var frame by mutableLongStateOf(0L)

    /** Never a flame in the air: it is seen once the candle it lights has been read. */
    private val burning get() = flame.takeIf { body != null && lit != null }

    /** The light the candle sheds around it, to be drawn over what it stands before. */
    fun DrawScope.glow(foot: Offset, unit: Float, radius: Float, strength: Float) {
        frame
        val f = burning ?: return
        val center = Offset(foot.x + f.center * unit, foot.y - f.height * 0.45f * unit)
        val a = (strength * f.brightness / 0.86f).coerceIn(0f, 1f)
        drawCircle(
            Brush.radialGradient(0f to Warm.copy(alpha = a), 0.35f to Warm.copy(alpha = a * 0.35f), 0.7f to Warm.copy(alpha = a * 0.06f),
                1f to Warm.copy(alpha = 0f), center = center, radius = radius),
            radius, center, blendMode = BlendMode.Screen
        )
    }

    /** [foot] is the foot of the flame; [unit], how many pixels one of the oratory's units takes; [power], how much its light reaches. */
    fun DrawScope.candle(foot: Offset, unit: Float, power: Float = 1f) {
        val f = burning
        val at = IntOffset((foot.x + OratoryWax.LEFT * unit).roundToInt(), (foot.y + OratoryWax.TOP * unit).roundToInt())
        val size = IntSize((OratoryWax.WIDTH * unit).roundToInt(), (OratoryWax.HEIGHT * unit).roundToInt())
        fun wax(image: ImageBitmap?, alpha: Float) {
            if (image != null && alpha > 0.004f) drawImage(image, dstOffset = at, dstSize = size, alpha = alpha.coerceAtMost(1f), filterQuality = FilterQuality.Medium)
        }
        wax(body, 1f)
        if (f == null) return
        frame
        // The living flame decides how much light goes through the wax, and from which side.
        val (left, right) = f.lit
        if (litRight == null) wax(lit, (f.brightness * 1.12f).coerceAtMost(1f) * power) else { wax(lit, left * power); wax(litRight, right * power) }
        val middle = Offset(foot.x + f.center * unit, foot.y - 7f * unit - f.height * 0.47f * unit)
        bloom(middle, 17f * unit, 74f * unit, Color(0xFFFFB75A), 0.50f * f.brightness)
        val picture = IntOffset((foot.x - 52 * unit).roundToInt(), (foot.y - 159 * unit).roundToInt())
        val pictureSize = IntSize((104 * unit).roundToInt(), (152 * unit).roundToInt())
        val wick = Path().apply {
            moveTo(foot.x + 0.8f * unit, foot.y + unit)
            quadraticTo(foot.x + 0.9f * unit, foot.y - 8f * unit, foot.x - 0.6f * unit, foot.y - 15f * unit)
            quadraticTo(foot.x - 2f * unit, foot.y - 21f * unit, foot.x - 3.3f * unit, foot.y - 28f * unit)
        }
        val cotton = Stroke(2.7f * unit, cap = StrokeCap.Round)
        drawPath(wick, Char, style = cotton)
        drawImage(f.image, dstOffset = picture, dstSize = pictureSize, filterQuality = FilterQuality.Medium)
        // The charred cotton is seen through the thin foot of the flame; its tip is alive.
        drawPath(wick, Char, alpha = 0.62f, style = cotton)
        val ember = Offset(foot.x - 3.2f * unit, foot.y - 27.7f * unit)
        drawCircle(Brush.radialGradient(0f to Color(0x99FF7A22), 1f to Color(0x00FF3C00), center = ember, radius = 4.6f * unit), 4.6f * unit, ember, blendMode = BlendMode.Plus)
        drawCircle(Color(0xD0FFBE6A), 1.35f * unit, ember)
        for (s in f.sparks) {
            val here = Offset(middle.x + s.x * unit, foot.y - s.y * unit)
            drawLine(Color(0xFFFFB347), here, Offset(here.x - s.dx * unit, here.y + s.dy * unit), 1.1f * unit, StrokeCap.Round, alpha = s.alpha, blendMode = BlendMode.Plus)
            drawCircle(Color(0xFFFFF0C4), 0.95f * unit, here, alpha = s.alpha)
        }
    }

    /** What a lens adds round something this bright: it falls off with the square of the distance. */
    private fun DrawScope.bloom(at: Offset, size: Float, reach: Float, color: Color, strength: Float) {
        val edge = 1 / (1 + (reach / size).pow(2))
        val stops = Array(9) { i ->
            val d = i / 8f
            d to color.copy(alpha = (strength * (1 / (1 + (d * reach / size).pow(2)) - edge)).coerceIn(0f, 1f))
        }
        drawCircle(Brush.radialGradient(*stops, center = at, radius = reach), reach, at, blendMode = BlendMode.Plus)
    }

    private companion object { val Warm = Color(0xFFFFBE5A); val Char = Color(0xFF1A0D08) }
}

/**
 * [sharp] for a candle that fills part of the screen, with the wood it stands on; the small one of the header is the
 * candle alone and needs a quarter of the points.
 */
@Composable
internal fun rememberOratoryCandle(kind: Int, style: Int, lit: Boolean, still: Boolean, sharp: Boolean): OratoryCandlePainter {
    val wax = OratoryWax.entries[kind.coerceIn(0, OratoryWax.entries.lastIndex)]
    val painter = remember(wax) { OratoryCandlePainter(wax) }
    val burning = FlameStyle.entries[style.coerceIn(0, FlameStyle.entries.lastIndex)]
    val picture = "candles/${wax.ordinal}" + if (sharp) "" else "-s"
    painter.body = rememberAssetBitmap("$picture-off.webp", 850)
    painter.lit = rememberAssetBitmap(if (sharp) "$picture-l.webp" else "$picture-on.webp", 850)
    painter.litRight = if (sharp) rememberAssetBitmap("$picture-r.webp", 850) else null
    val calm = still || LocalAppDesign.current.reduceMotion
    LaunchedEffect(painter, burning, lit, calm, sharp) {
        if (!lit) { painter.flame = null; return@LaunchedEffect }
        val light = OratoryFlame.readyLight() ?: withContext(Dispatchers.Default) { OratoryFlame.light() }
        val flame = OratoryFlame(light, if (sharp) 2 else 1)
        val tall = wax == OratoryWax.AMBER
        flame.burn(0.0, 0f, tall, burning)
        painter.flame = flame
        painter.frame++
        // Thirty times a second, as on the oratory's page.
        var last = 0L
        if (!calm) while (true) withInfiniteAnimationFrameMillis { now ->
            if (now - last >= 32) {
                last = now
                flame.burn(now % 10_000_000L / 1000.0, 0.58f, tall, burning)
                painter.frame++
            }
        }
    }
    return painter
}

/** The size at which [wax] is [width] wide, or [most] at the largest. */
internal fun waxUnit(wax: OratoryWax, width: Float, most: Float): Float = minOf(most, width / wax.width)
