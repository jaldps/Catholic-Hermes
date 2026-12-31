package com.example.ui.components

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.focusable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.input.key.*
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalAppDesign
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlinx.coroutines.flow.first
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

// -----------------------------------------------------------------------------
// The rosary drawn as the thing itself, for the Rosary and the Divine Mercy
// chaplet: the bead reel on the practice screen and the whole-rosary map in
// the parts sheet. Pearls are drawn, not iconised, in Lumen tokens.
// -----------------------------------------------------------------------------

/** One physical bead on a rosary. */
enum class BeadKind { CRUCIFIX, LARGE, SMALL, MEDAL,
    /** Chaplets only: a spacer bead and a knot, drawn as small pearls. */
    SEPARATOR, KNOT }

/**
 * How a chaplet's string differs from the plain rosary: [colors] tints beads (null keeps the
 * default material) and [dimmed] marks beads of the instrument the devotion does not pray on, which are
 * drawn pale and skipped by tap, drag and the accessibility actions. The default changes nothing.
 */
@androidx.compose.runtime.Immutable
class BeadStyle(val colors: List<Color?> = emptyList(), val dimmed: Set<Int> = emptySet()) {
    fun color(i: Int): Color? = colors.getOrNull(i)
    /** The nearest selectable bead to [i], looking first on the side of [direction] (+1 / -1; 0 = the closer one). */
    fun nearest(i: Int, lastIndex: Int, direction: Int = 0): Int {
        val start = i.coerceIn(0, lastIndex)
        if (start !in dimmed) return start
        fun scan(d: Int): Int? {
            var j = start + d
            while (j in 0..lastIndex) { if (j !in dimmed) return j; j += d }
            return null
        }
        val up = scan(1); val down = scan(-1)
        return when {
            direction > 0 -> up ?: down
            direction < 0 -> down ?: up
            up != null && down != null -> if (up - start <= start - down) up else down
            else -> up ?: down
        } ?: start
    }
    /** The next selectable bead after [i] in [direction], or [i] if none. */
    fun step(i: Int, direction: Int, lastIndex: Int): Int {
        var j = i + direction
        while (j in 0..lastIndex && j in dimmed) j += direction
        return if (j in 0..lastIndex) j else i
    }
    companion object { val Plain = BeadStyle() }
}

private fun isLight(c: Color) = (0.299f * c.red + 0.587f * c.green + 0.114f * c.blue) > 0.86f

/** The colours of a strand, from the Lumen palette. */
internal class PearlInks(
    val todoFill: Color,
    val todoHighlight: Color,
    val todoEdge: Color,
    val toldFill: Color,
    val currentFill: Color,
    val ring: Color,
    val shadow: Color,
    val thread: Color,
    val toldThread: Color,
    val corpus: Color,
    val pip: Color,
    val pipOn: Color,
    val rubyTodo: Color,
    val rubyTold: Color,
    val rubyCurrent: Color,
)

@Composable
internal fun pearlInks(): PearlInks {
    val design = LocalAppDesign.current
    val p = design.palette
    return if (design.isDark) {
        PearlInks(
            todoFill = p.textPrimary.copy(alpha = 0.10f),
            todoHighlight = p.textPrimary.copy(alpha = 0.22f),
            todoEdge = p.textPrimary.copy(alpha = 0.22f),
            toldFill = p.textPrimary.copy(alpha = 0.58f),
            currentFill = p.textPrimary,
            ring = p.accent,
            shadow = Color.Transparent,
            thread = p.textPrimary.copy(alpha = 0.16f),
            toldThread = p.textPrimary.copy(alpha = 0.42f),
            corpus = p.canvasTop,
            pip = p.textPrimary.copy(alpha = 0.22f),
            pipOn = p.textPrimary,
            rubyTodo = Color(0xFF78374C),
            rubyTold = Color(0xFF9C465D),
            rubyCurrent = Color(0xFFB94A65),
        )
    } else {
        PearlInks(
            todoFill = lerp(p.glassStrong.copy(alpha = 1f), p.canvasBottom, 0.35f),
            todoHighlight = p.glassStrong.copy(alpha = 1f),
            todoEdge = p.textPrimary.copy(alpha = 0.18f),
            toldFill = p.textSecondary,
            currentFill = p.action,
            ring = p.accent,
            shadow = p.shadow.copy(alpha = (p.shadow.alpha * 2.2f).coerceAtMost(0.3f)),
            thread = p.textPrimary.copy(alpha = 0.16f),
            toldThread = p.textSecondary.copy(alpha = 0.7f),
            corpus = p.canvasTop,
            pip = p.textPrimary.copy(alpha = 0.16f),
            pipOn = p.textPrimary,
            rubyTodo = Color(0xFFAA596C),
            rubyTold = Color(0xFF752139),
            rubyCurrent = Color(0xFF9F2B46),
        )
    }
}

/** A large bead has a diamond cut with restrained facets lit from the upper left. */
internal fun DrawScope.drawLargeBead(
    centre: Offset,
    radius: Float,
    inks: PearlInks,
    tint: Color?,
    told: Float,
    emphasis: Float,
    alpha: Float,
) {
    if (alpha <= 0f) return
    val fill = if (tint == null) {
        lerp(lerp(inks.rubyTodo, inks.rubyTold, told), inks.rubyCurrent, emphasis)
    } else {
        lerp(lerp(inks.corpus, tint, 0.5f), tint, maxOf(told, emphasis))
    }
    val top = centre + Offset(0f, -radius)
    val right = centre + Offset(radius, 0f)
    val bottom = centre + Offset(0f, radius)
    val left = centre + Offset(-radius, 0f)
    val diamond = Path().apply {
        moveTo(top.x, top.y)
        lineTo(right.x, right.y)
        lineTo(bottom.x, bottom.y)
        lineTo(left.x, left.y)
        close()
    }
    val lit = lerp(fill, Color(0xFFFFDEC9), 0.25f)
    val shade = lerp(fill, Color(0xFF281A29), 0.25f)
    drawPath(diamond, fill, alpha = alpha)
    val crown = centre + Offset(-radius * 0.16f, -radius * 0.16f)
    val pavilion = centre + Offset(radius * 0.26f, radius * 0.20f)
    val upperFacet = Path().apply {
        moveTo(left.x, left.y)
        lineTo(top.x, top.y)
        lineTo(crown.x, crown.y)
        close()
    }
    val lowerFacet = Path().apply {
        moveTo(bottom.x, bottom.y)
        lineTo(right.x, right.y)
        lineTo(pavilion.x, pavilion.y)
        close()
    }
    drawPath(upperFacet, lit, alpha = alpha)
    drawPath(lowerFacet, shade, alpha = alpha)
}

/**
 * A pearl: soft contact shadow, body, lit edge (to-come beads) and a
 * highlight up and to the left, so it reads as a bead, not a dot.
 */
private fun DrawScope.drawPearl(centre: Offset, r: Float, fill: Color, inks: PearlInks, todo: Boolean, a: Float = 1f) {
    if (inks.shadow.alpha > 0f) {
        drawCircle(inks.shadow, radius = r * 1.02f, center = centre + Offset(0f, r * 0.22f), alpha = a)
    }
    drawCircle(fill, radius = r, center = centre, alpha = a)
    if (todo) {
        drawCircle(
            Brush.radialGradient(
                0f to inks.todoHighlight,
                1f to inks.todoHighlight.copy(alpha = 0f),
                center = centre + Offset(-r * 0.32f, -r * 0.38f),
                radius = r * 0.95f
            ),
            radius = r, center = centre, alpha = a
        )
        drawCircle(inks.todoEdge, radius = r - 0.5f, center = centre, style = Stroke(1f.coerceAtLeast(r * 0.07f)), alpha = a)
    } else {
        drawCircle(
            Brush.radialGradient(
                0f to Color.White.copy(alpha = 0.42f),
                1f to Color.White.copy(alpha = 0f),
                center = centre + Offset(-r * 0.32f, -r * 0.38f),
                radius = r * 0.7f
            ),
            radius = r, center = centre, alpha = a
        )
    }
}

/** The centre medal: a rounded lozenge with a small cross struck on it. */
private fun DrawScope.drawMedal(centre: Offset, r: Float, fill: Color, inks: PearlInks, todo: Boolean, a: Float = 1f) {
    val lozenge = Path().apply {
        moveTo(centre.x, centre.y - r)
        quadraticBezierTo(centre.x + r * 0.15f, centre.y - r * 0.15f, centre.x + r * 0.78f, centre.y)
        quadraticBezierTo(centre.x + r * 0.15f, centre.y + r * 0.15f, centre.x, centre.y + r)
        quadraticBezierTo(centre.x - r * 0.15f, centre.y + r * 0.15f, centre.x - r * 0.78f, centre.y)
        quadraticBezierTo(centre.x - r * 0.15f, centre.y - r * 0.15f, centre.x, centre.y - r)
        close()
    }
    if (inks.shadow.alpha > 0f) {
        drawPath(lozenge, inks.shadow, alpha = a)
    }
    drawPath(lozenge, fill, alpha = a)
    if (todo) drawPath(lozenge, inks.todoEdge, style = Stroke(r * 0.08f, join = StrokeJoin.Round), alpha = a)
    val c = r * 0.36f
    val ink = if (todo) inks.toldFill else inks.corpus
    drawLine(ink, Offset(centre.x, centre.y - c), Offset(centre.x, centre.y + c), r * 0.11f, StrokeCap.Round, alpha = a)
    drawLine(ink, Offset(centre.x - c * 0.62f, centre.y - c * 0.22f), Offset(centre.x + c * 0.62f, centre.y - c * 0.22f), r * 0.11f, StrokeCap.Round, alpha = a)
}

/**
 * The crucifix on the strand: a 1.5dp-class outline Latin cross in ink, drawn
 * like the Rosary tab's glyph (same proportions, round caps), not a budded
 * filled cross.
 */
private fun DrawScope.drawCrucifix(centre: Offset, height: Float, inkIn: Color, a: Float = 1f) {
    val ink = inkIn.copy(alpha = inkIn.alpha * a)
    val top = centre.y - height / 2
    val bottom = centre.y + height / 2
    val barY = top + height * 0.30f
    val half = height * 0.30f
    val stroke = (height * 0.075f).coerceAtLeast(1.5f * density)
    drawLine(ink, Offset(centre.x, top), Offset(centre.x, bottom), stroke, StrokeCap.Round)
    drawLine(ink, Offset(centre.x - half, barY), Offset(centre.x + half, barY), stroke, StrokeCap.Round)
}

/**
 * The Our Father beads stand out from the Hail Marys (owner, 30-nov-2026): besides being larger, every
 * large bead still ahead carries a fine gold ring, so the next one can be seen coming. Prayed beads drop
 * it. The bead in hand has its own stronger indicator.
 */
private fun DrawScope.drawLargeBeadRing(centre: Offset, r: Float, gold: Color, a: Float) {
    if (a <= 0f) return
    drawCircle(gold, r + 1.5f * density, centre, alpha = a, style = Stroke(1.1f * density))
}

/** Half the drawn extent of a bead along the strand, in dp. */
private fun halfExtent(kind: BeadKind): Float = when (kind) {
    BeadKind.CRUCIFIX -> 13f
    BeadKind.LARGE -> 10.5f
    BeadKind.SMALL -> 7f
    BeadKind.MEDAL -> 12f
    BeadKind.SEPARATOR -> 8f
    BeadKind.KNOT -> 5f
}

/** Radius (or half height) of a bead at rest, in dp. */
private fun restRadius(kind: BeadKind): Float = when (kind) {
    BeadKind.CRUCIFIX -> 12f
    BeadKind.LARGE -> 10f
    BeadKind.SMALL -> 7f
    BeadKind.MEDAL -> 11f
    BeadKind.SEPARATOR -> 8f
    BeadKind.KNOT -> 5f
}

/** Of a made strand on the page: dp for each unit of its pictures. */
private const val MadeUnit = 0.74f

/** A shallow parabola that keeps the bead in hand at the same centre. */
private fun strandOffset(position: Float, length: Float, depth: Float): Float {
    val distance = (2f * position / length.coerceAtLeast(1f) - 1f).coerceIn(-1f, 1f)
    return -depth * distance * distance
}

/**
 * The reel's gesture decisions as pure functions (no Compose, no Android),
 * so what a tap or the end of a drag means can be tested on the JVM.
 *
 * The reel is always in one of three phases: resting on its bead, being
 * dragged (the strand is ahead of the bead in hand), or settling (animating
 * to it). A drag always ends in exactly one of two ways: the strand lands on
 * another bead and the parent is asked to go there ([DragEnd.Select]), or it
 * is pulled back to the bead in hand ([DragEnd.SnapBack]).
 */
internal object ReelGesture {
    sealed interface DragEnd {
        data class Select(val bead: Int) : DragEnd
        object SnapBack : DragEnd
    }

    /** The bead the strand is nearest to at [position]. */
    fun landed(position: Float, lastIndex: Int): Int = position.roundToInt().coerceIn(0, lastIndex)

    fun onDragEnd(position: Float, target: Int, lastIndex: Int): DragEnd {
        val landed = landed(position, lastIndex)
        return if (landed != target) DragEnd.Select(landed) else DragEnd.SnapBack
    }

    /**
     * The bead under a tap at [tapX] (px), or null when none is within
     * [slopDp]. [along] are bead offsets in dp along the strand; the strand
     * is centred on [centreAlong] at the middle of [widthPx].
     */
    fun hit(along: FloatArray, centreAlong: Float, density: Float, widthPx: Float, tapX: Float, slopDp: Float = 22f): Int? {
        if (along.isEmpty()) return null
        fun dx(i: Int) = abs((along[i] - centreAlong) * density + widthPx / 2f - tapX)
        val hit = along.indices.minByOrNull(::dx) ?: return null
        return hit.takeIf { dx(it) <= slopDp * density }
    }
}

/**
 * The bead reel: the whole rosary strung on one gently sagging thread, with
 * the bead in hand always at the centre, larger, and ringed in the liturgical
 * accent. Prayed beads (left) are "told" — filled; beads to come (right) are
 * pale pearls. It slides one bead per step, like beads passing through the
 * fingers; tap a bead to go to it, or drag the strand to scrub bead by bead.
 *
 * [subStepCount]/[subStepIndex] draw small pips under the current bead when
 * several prayers are said on it (the medal carries eight).
 */
@Composable
fun BeadReel(
    beads: List<BeadKind>,
    activeBead: Int,
    onSelectBead: (Int) -> Unit,
    modifier: Modifier = Modifier,
    subStepCount: Int = 1,
    subStepIndex: Int = 0,
    height: Dp = 70.dp,
    orientation: Orientation = Orientation.Horizontal,
    style: BeadStyle = BeadStyle.Plain,
    flat: Boolean = false,
    gestureHaptics: Boolean = true,
    /** Vertical only: bead spacing, and whether the strand is drawn whole from the top instead of centring the bead in hand. */
    pitch: Dp = 24.dp,
    fitAll: Boolean = false,
    /** What each bead is made of, one for one with [beads]; without it they are drawn plainly. */
    pieces: List<BeadPiece>? = null
) {
    if (orientation == Orientation.Vertical) {
        VerticalBeadReel(beads, activeBead, onSelectBead, modifier, subStepCount, subStepIndex, style, gestureHaptics, pitch, fitAll, pieces?.takeIf { it.size == beads.size })
        return
    }
    if (beads.isEmpty()) return
    val inks = pearlInks()
    val palette = LocalAppDesign.current.palette
    val night = LocalAppDesign.current.isDark
    val density = LocalDensity.current
    val view = LocalView.current
    val still = LocalInspectionMode.current || LocalAppDesign.current.reduceMotion
    val scope = rememberCoroutineScope()
    val select by rememberUpdatedState(onSelectBead)
    val gestureStyle by rememberUpdatedState(style)
    val target = activeBead.coerceIn(0, beads.lastIndex)
    // The gesture handlers outlive a step change (their keys leave the target out on the classic
    // reel): they read the bead in hand through this, never a copy captured when the drag began.
    val inHand by rememberUpdatedState(target)

    val made = pieces?.takeIf { flat && it.size == beads.size }
    val pictures = rememberBeadPictures(made)
    val thread = remember(made) { made?.let(::BeadThread) }
    // Bead positions along the strand (dp from the first bead's centre).
    val along = remember(beads, flat, thread) {
        if (thread != null) return@remember FloatArray(beads.size) { thread.along[it] * MadeUnit }
        val xs = FloatArray(beads.size)
        for (i in 1 until beads.size) {
            if (flat) {
                xs[i] = xs[i - 1] + 24f
                continue
            }
            val a = beads[i - 1]
            val b = beads[i]
            var gap = 15f
            // The Our Father bead hangs apart on its own length of chain.
            if (a == BeadKind.LARGE || b == BeadKind.LARGE) gap += 7f
            if (a == BeadKind.CRUCIFIX || b == BeadKind.CRUCIFIX || a == BeadKind.MEDAL || b == BeadKind.MEDAL) gap += 8f
            xs[i] = xs[i - 1] + halfExtent(a) + gap + halfExtent(b)
        }
        xs
    }
    fun alongAt(pos: Float): Float {
        val lo = pos.toInt().coerceIn(0, beads.lastIndex)
        val hi = (lo + 1).coerceAtMost(beads.lastIndex)
        val t = (pos - lo).coerceIn(0f, 1f)
        return along[lo] + (along[hi] - along[lo]) * t
    }

    val position = remember { Animatable(target.toFloat()) }
    LaunchedEffect(target) {
        if (still || abs(position.value - target) > 14f) {
            position.snapTo(target.toFloat())
        } else {
            position.animateTo(target.toFloat(), spring(dampingRatio = 0.82f, stiffness = 260f))
        }
    }

    // What hangs from a made strand swings as it goes by, whether a finger or the step draws it.
    val motion = remember(along) { StrandMotion(alongAt(position.value)) }
    LaunchedEffect(motion, still, made != null) {
        if (made == null) return@LaunchedEffect
        if (still) { snapshotFlow { alongAt(position.value) }.collect { motion.rest(it) }; return@LaunchedEffect }
        while (true) {
            snapshotFlow { alongAt(position.value) }.first { it != motion.at }
            var before = withFrameNanos { it }
            do { val now = withFrameNanos { it }; val on = motion.follow(alongAt(position.value), (now - before) / 1e9f); before = now } while (on)
        }
    }
    val lie by animateFloatAsState(if (made?.get(target)?.hangs == true) 1f else 0f, if (still) snap() else tween(320), label = "lie")
    val shadow = beadShadow()
    val rim = beadRim()

    BoxWithConstraints(modifier.fillMaxWidth().height(height)) {
        val widthPx = with(density) { maxWidth.toPx() }
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(height)
                .pointerInput(along, widthPx, flat, gestureHaptics) {
                    detectTapGestures { tap ->
                        val hit = ReelGesture.hit(along, alongAt(position.value), density.density, widthPx, tap.x)
                        if (hit != null && hit !in gestureStyle.dimmed) {
                            if (gestureHaptics) view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                            select(hit)
                        }
                    }
                }
                .pointerInput(along, widthPx, flat, if (flat) target else 0, gestureHaptics) {
                    var lastTick = inHand
                    detectHorizontalDragGestures(
                        onDragStart = { lastTick = position.value.roundToInt() },
                        onDragEnd = {
                            val landed = gestureStyle.nearest(ReelGesture.landed(position.value, beads.lastIndex), beads.lastIndex)
                            when (val end = ReelGesture.onDragEnd(landed.toFloat(), inHand, beads.lastIndex)) {
                                is ReelGesture.DragEnd.Select -> select(end.bead)
                                ReelGesture.DragEnd.SnapBack ->
                                    scope.launch { position.animateTo(inHand.toFloat(), spring(0.82f, 300f)) }
                            }
                        },
                        onDragCancel = {
                            scope.launch { position.animateTo(inHand.toFloat(), spring(0.82f, 300f)) }
                        }
                    ) { change, dragAmount ->
                        change.consume()
                        val pitchPx = (if (made != null) 24.1f else if (flat) 24f else 30f) * density.density
                        val next = (position.value - dragAmount / pitchPx).coerceIn(0f, beads.lastIndex.toFloat())
                        scope.launch { position.snapTo(next) }
                        val r = next.roundToInt()
                        if (gestureHaptics && r != lastTick) {
                            lastTick = r
                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        }
                    }
                }
        ) {
            val dpx = density.density
            val w = size.width
            val half = w / 2f
            val pos = position.value
            val centreAlong = alongAt(pos)
            if (made != null && thread != null) {
                val u = MadeUnit * dpx
                // A bead goes through the middle; the thread climbs for a crucifix or a medal in hand to hang whole.
                val level = size.height * (0.46f - 0.27f * lie)
                val depth = minOf(8f * dpx, w * 0.03f) * (1f - 0.55f * lie) + motion.dip * 0.4f * dpx
                fun x(place: Float) = place * u - centreAlong * dpx + half
                fun y(x: Float) = level + strandOffset(x, w, depth)
                fun tilt(x: Float) = Math.toDegrees(kotlin.math.atan2((y(x + u) - y(x - u)).toDouble(), (2 * u).toDouble())).toFloat()
                fun edge(x: Float): Float { val t = (minOf(x, w - x) / (44f * dpx)).coerceIn(0f, 1f); return t * t * (3f - 2f * t) }
                fun out(x: Float) = x < -20f * dpx || x > w + 20f * dpx
                if (made.any { it.kind == BeadKind.KNOT }) {
                    val a = x(thread.along.first() - 8f).coerceAtLeast(0f); val b = x(thread.along.last() + 8f).coerceAtMost(w)
                    if (b > a) drawPath(Path().apply { moveTo(a, y(a)); for (n in 1..24) (a + (b - a) * n / 24).let { lineTo(it, y(it)) } }, Color(0xFF8A6038), style = Stroke(1.6f * u, cap = StrokeCap.Round))
                } else for ((i, place) in thread.links) x(place).let { x ->
                    if (!out(x)) drawBeadPicture(pictures[made[i].link], BY_DAY, Offset(x, y(x)), u * 0.9f, tilt(x), alpha = edge(x) * beadPresence((pos - i + 1f).coerceIn(0f, 1f), 0f))
                }
                val near = made.indices.filter { !out(x(thread.along[it])) }.sortedByDescending { abs(it - pos) }
                for (i in made.indices) thread.joinAt(i)?.let(::x)?.let { x ->
                    if (!out(x)) drawBeadByDay(pictures, made[i].before!!, Offset(x, y(x)), u, motion.swing, edge(x) * beadPresence((pos - i + 1f).coerceIn(0f, 1f), 0f), shadow)
                }
                for (i in near) {
                    val piece = made[i]
                    val x = x(thread.along[i])
                    val at = Offset(x, y(x))
                    val inHand = (1f - abs(i - pos)).coerceIn(0f, 1f)
                    val dimmed = i in style.dimmed
                    val alpha = edge(x) * if (dimmed) 0.24f else beadPresence((pos - i).coerceIn(0f, 1f), inHand, piece.kind == BeadKind.LARGE)
                    if (inHand > 0f && !dimmed) {
                        val centre = at + Offset(0f, piece.ring * u)
                        val r = (if (piece.hangs) 26f else piece.radius + 11f) * u
                        drawCircle(Brush.radialGradient(0f to palette.gold.copy(alpha = 0.55f), 0.55f to palette.gold.copy(alpha = 0.34f), 1f to palette.gold.copy(alpha = 0f), center = centre, radius = r), r, centre, alpha = inHand)
                    }
                    val turn = when { piece.hangs -> motion.swing; piece.kind == BeadKind.LARGE -> tilt(x) + motion.rock; else -> tilt(x) + motion.rock * 0.35f }
                    drawBeadByDay(pictures, piece, at, u * (1f + 0.24f * inHand), turn, alpha, shadow, mirrored = !piece.hangs && i % 2 == 1, rim = rim)
                }
                return@Canvas
            }
            if (flat) {
                // Catholic1's compact strand drapes toward the bead in hand.
                // The primary-axis positions still drive taps and scrubbing.
                val depth = minOf(10f * dpx, w * 0.03f, size.height * 0.24f)
                fun yOf(x: Float) = size.height / 2f + strandOffset(x, w, depth)
                fun xOf(i: Int) = (along[i] - centreAlong) * dpx + half
                val fadeWidth = minOf(48f * dpx, half).coerceAtLeast(1f)
                fun edge(x: Float): Float {
                    val t = (minOf(x, w - x) / fadeWidth).coerceIn(0f, 1f)
                    return t * t * (3f - 2f * t)
                }
                val startX = xOf(0).coerceAtLeast(0f)
                val endX = xOf(beads.lastIndex).coerceAtMost(w)
                if (w > 0f && endX > startX) {
                    val stop = (fadeWidth / w).coerceIn(0f, 0.5f)
                    val thread = palette.hairline
                    val startY = yOf(startX)
                    val endY = yOf(endX)
                    val midX = (startX + endX) / 2f
                    // Fit the quadratic to the visible span, including when
                    // the first or last bead ends the cord inside the viewport.
                    val cord = Path().apply {
                        moveTo(startX, startY)
                        quadraticTo(midX, 2f * yOf(midX) - (startY + endY) / 2f, endX, endY)
                    }
                    drawPath(cord, brush = Brush.horizontalGradient(
                        0f to thread.copy(alpha = 0f),
                        stop to thread,
                        1f - stop to thread,
                        1f to thread.copy(alpha = 0f),
                        startX = 0f, endX = w
                    ), style = Stroke(1.5f * dpx, cap = StrokeCap.Round))
                }
                beads.indices.forEach { i ->
                    val x = xOf(i)
                    if (x < -16f * dpx || x > w + 16f * dpx) return@forEach
                    val y = yOf(x)
                    val centre = Offset(x, y)
                    val emphasis = (1f - abs(i - pos)).coerceIn(0f, 1f)
                    val told = (pos - i).coerceIn(0f, 1f)
                    val ink = lerp(lerp(palette.hairline, palette.brand, told),
                        if (night) palette.brand else palette.accent, emphasis)
                    val dimmed = i in style.dimmed
                    val opacity = edge(x) * if (dimmed) 0.3f else 1f
                    val radius = when (beads[i]) {
                        BeadKind.CRUCIFIX -> 10f
                        BeadKind.LARGE -> 9.5f
                        BeadKind.MEDAL -> 8f
                        BeadKind.SMALL -> 6f
                        BeadKind.SEPARATOR -> 4.5f
                        BeadKind.KNOT -> 3.5f
                    } * dpx
                    if (emphasis > 0f && !dimmed) {
                        if (night) drawCircle(palette.accent, radius + 2f * dpx, centre,
                            alpha = opacity * emphasis, style = Stroke(1.75f * dpx))
                        else drawCircle(palette.accent, radius + 4f * dpx, centre,
                            alpha = opacity * emphasis * 0.22f)
                    }
                    when (beads[i]) {
                        BeadKind.CRUCIFIX -> drawCrucifix(centre, radius * 2f, ink, opacity)
                        BeadKind.LARGE -> drawLargeBead(centre, radius, inks, style.color(i), told, emphasis, opacity)
                        BeadKind.MEDAL -> {
                            val diamond = Path().apply {
                                moveTo(x, y - radius)
                                lineTo(x + radius, y)
                                lineTo(x, y + radius)
                                lineTo(x - radius, y)
                                close()
                            }
                            drawPath(diamond, ink, alpha = opacity)
                        }
                        else -> drawCircle(ink, radius, centre, alpha = opacity)
                    }
                    if (beads[i] == BeadKind.LARGE) drawLargeBeadRing(centre, radius, palette.accent, opacity * (1f - emphasis) * (1f - told))
                }
                // The step counter already includes every prayer on a bead.
                return@Canvas
            }
            val baseY = size.height * 0.37f
            val sag = 9f * dpx

            fun xOf(i: Int) = (along[i] - centreAlong) * dpx + half
            fun yOf(x: Float): Float {
                val d = ((x - half) / half).coerceIn(-1.4f, 1.4f)
                return baseY + sag * (1f - d * d)
            }
            // The strand dissolves into the canvas at both gutters: each bead and
            // each run of thread fades by its distance from the edge, so no
            // offscreen mask is needed.
            val fadeW = 52f * dpx
            fun edge(x: Float): Float {
                val t = (minOf(x, w - x) / fadeW).coerceIn(0f, 1f)
                return t * t * (3f - 2f * t)
            }
            fun falloff(x: Float): Float {
                val d = (abs(x - half) / half).coerceIn(0f, 1.3f)
                return 1f - 0.26f * d.toDouble().pow(1.6).toFloat()
            }

            val visible = beads.indices.filter { val x = xOf(it); x > -40f * dpx && x < w + 40f * dpx }

            // The thread, as short runs between visible neighbours.
            for (k in 0 until visible.size - 1) {
                val i = visible[k]
                val j = visible[k + 1]
                if (j != i + 1) continue
                val x1 = xOf(i); val x2 = xOf(j)
                val r1 = restRadius(beads[i]) * dpx * falloff(x1)
                val r2 = restRadius(beads[j]) * dpx * falloff(x2)
                if (x2 - x1 <= r1 + r2) continue
                val prayed = j <= pos + 0.001f
                val steps = 6
                var prev = Offset(x1 + r1, yOf(x1 + r1))
                for (s in 1..steps) {
                    val x = x1 + r1 + (x2 - r2 - (x1 + r1)) * s / steps
                    val pt = Offset(x, yOf(x))
                    drawLine(
                        if (prayed) inks.toldThread else inks.thread, prev, pt,
                        strokeWidth = (if (prayed) 1.6f else 1.2f) * dpx, cap = StrokeCap.Round,
                        alpha = edge((prev.x + pt.x) / 2f)
                    )
                    prev = pt
                }
            }

            // The beads.
            visible.forEach { i ->
                val x = xOf(i)
                val emphasis = (1f - abs(i - pos)).coerceIn(0f, 1f)
                val told = (pos - i).coerceIn(0f, 1f)
                val scale = falloff(x) * (1f + 0.42f * emphasis)
                val r = restRadius(beads[i]) * dpx * scale
                val c = Offset(x, yOf(x))
                val a = edge(x)
                val todo = told < 0.5f && emphasis < 0.5f
                var fill = lerp(lerp(inks.todoFill, inks.toldFill, told), inks.currentFill, emphasis)
                val tint = style.color(i)
                if (tint != null) fill = lerp(tint.copy(alpha = 0.42f), tint, maxOf(told, emphasis))
                val shade = if (i in style.dimmed) a * 0.3f else a
                val pale = todo || (tint != null && isLight(tint))
                when (beads[i]) {
                    BeadKind.CRUCIFIX -> drawCrucifix(
                        c, r * 2f,
                        lerp(inks.toldFill, inks.currentFill, emphasis),
                        shade
                    )
                    BeadKind.MEDAL -> drawMedal(c, r, fill, inks, pale, shade)
                    BeadKind.LARGE -> drawLargeBead(c, r, inks, tint, told, emphasis, shade)
                    else -> drawPearl(c, r, fill, inks, pale, shade)
                }
                if (beads[i] == BeadKind.LARGE) drawLargeBeadRing(c, r, inks.ring, shade * (1f - emphasis) * (1f - told))
                if (emphasis > 0.02f) {
                    val ringR = r + (if (beads[i] == BeadKind.CRUCIFIX) 5f else 4.5f) * dpx
                    if (i !in style.dimmed) drawCircle(
                        inks.ring.copy(alpha = inks.ring.alpha * emphasis * a),
                        radius = ringR, center = c,
                        style = Stroke(2f * dpx)
                    )
                }
            }

            // Pips: how many prayers are said on the bead in hand.
            if (subStepCount > 1) {
                val pitch = (if (subStepCount > 12) 5f else 8f) * dpx
                val total = pitch * (subStepCount - 1)
                val y = size.height - 4.5f * dpx
                for (k in 0 until subStepCount) {
                    val cx = half - total / 2f + k * pitch
                    drawCircle(
                        if (k == subStepIndex) inks.pipOn else inks.pip,
                        radius = (if (k == subStepIndex) 2.4f else 2f) * dpx,
                        center = Offset(cx, y)
                    )
                }
            }
        }
    }
}

// --------------------------------------------------------- whole-rosary map

/**
 * Where every bead of the whole rosary sits: the loop carries the decades
 * clockwise from beside the medal; the pendant hangs from the medal to the
 * crucifix.
 */
private class LoopGeometry(
    val centres: List<Offset>,
    val angles: Map<Int, Float>,
    val loopRuns: List<Pair<Int, Int>>,
    val pendantRuns: List<Pair<Int, Int>>,
    val kinds: List<BeadKind>,
    val centre: Offset,
    val radius: Float,
    val small: Float,
    val large: Float,
    val medal: Float,
    val crucifixHeight: Float,
    val height: Float,
    /** Half of what a large bead takes of the thread. */
    val largeReach: Float = large
) {
    fun reach(index: Int): Float = when (kinds[index]) {
        BeadKind.CRUCIFIX -> crucifixHeight / 2
        BeadKind.LARGE -> largeReach
        BeadKind.SMALL -> small
        BeadKind.MEDAL -> medal
        BeadKind.SEPARATOR -> small * 1.3f
        BeadKind.KNOT -> small * 0.8f
    } + small * 0.4f

    companion object {
        /**
         * Any other chaplet: the whole strand closed in one ring, from the bottom, clockwise. Beads shrink
         * together when the strand is long, so a hundred beads still fit.
         */
        private fun ringLayout(beads: List<BeadKind>, width: Float, density: Density, top: Float, radius: Float, centre: Offset, long: Float): LoopGeometry = with(density) {
            val circumference = (2 * PI).toFloat() * radius
            fun base(kind: BeadKind) = when (kind) {
                BeadKind.LARGE -> 6.4.dp.toPx() * long
                BeadKind.MEDAL -> 8.5.dp.toPx()
                BeadKind.CRUCIFIX -> 15.dp.toPx()
                BeadKind.SMALL -> 4.4.dp.toPx()
                BeadKind.SEPARATOR -> 5.6.dp.toPx()
                BeadKind.KNOT -> 3.5.dp.toPx()
            }
            val total = beads.sumOf { 2.0 * base(it) }.toFloat()
            val k = minOf(1f, 0.82f * circumference / total.coerceAtLeast(1f))
            val small = 4.4.dp.toPx() * k
            val large = 6.4.dp.toPx() * k
            val medal = 8.5.dp.toPx() * k
            val crucifixHeight = 30.dp.toPx() * k
            fun r(i: Int) = base(beads[i]) * k
            val spacing = (circumference - beads.indices.sumOf { 2.0 * r(it) }.toFloat()) / beads.size.coerceAtLeast(1)
            val centres = MutableList(beads.size) { Offset.Zero }
            val angles = mutableMapOf<Int, Float>()
            var run = 0f
            val bottom = (PI / 2).toFloat()
            beads.indices.forEach { i ->
                val angle = bottom + (run + r(i)) / radius
                angles[i] = angle
                centres[i] = Offset(centre.x + radius * cos(angle), centre.y + radius * sin(angle))
                run += 2 * r(i) + spacing
            }
            val runs = beads.indices.zipWithNext().toMutableList()
            if (beads.size > 2) runs += beads.lastIndex to 0
            LoopGeometry(
                centres, angles, runs, emptyList(), beads, centre, radius,
                small, large, medal, crucifixHeight, top + 2 * radius + 14.dp.toPx(), large * long
            )
        }

        fun layout(beads: List<BeadKind>, width: Float, density: Density, ring: Boolean = false, long: Float = 1f): LoopGeometry = with(density) {
            val top = 10.dp.toPx()
            val radius = minOf(width / 2 - 14.dp.toPx(), 104.dp.toPx())
            val small = 4.4.dp.toPx()
            val large = 6.4.dp.toPx()
            val medal = 8.5.dp.toPx()
            val crucifixHeight = 30.dp.toPx()
            val centre = Offset(width / 2, top + radius)
            if (ring) return@with ringLayout(beads, width, density, top, radius, centre, long)
            val medalIndex = beads.indexOfLast { it == BeadKind.MEDAL }
            // The pendant is everything before the first decade's large bead
            // after the opening (crucifix, its large bead, its small beads).
            val firstLoop = beads.indices.drop(2).firstOrNull { beads[it] == BeadKind.LARGE } ?: beads.size
            val pendant = (0 until firstLoop).toList()
            val loop = (firstLoop until beads.size).filter { it != medalIndex }

            fun r(i: Int) = when (beads[i]) {
                BeadKind.LARGE -> large * long
                BeadKind.MEDAL -> medal
                BeadKind.CRUCIFIX -> crucifixHeight / 2
                BeadKind.SMALL -> small
                BeadKind.SEPARATOR -> small * 1.3f
                BeadKind.KNOT -> small * 0.8f
            }

            val centres = MutableList(beads.size) { Offset.Zero }
            val angles = mutableMapOf<Int, Float>()
            val bottom = (PI / 2).toFloat()
            val gap = (medal + small * 3.2f) / radius
            val start = bottom + gap
            val end = bottom + (2 * PI).toFloat() - gap
            val arc = (end - start) * radius
            val diameters = loop.sumOf { 2.0 * r(it) }.toFloat()
            val spacing = if (loop.size > 1) (arc - diameters) / (loop.size - 1) else 0f
            var run = 0f
            loop.forEach { i ->
                val angle = start + (run + r(i)) / radius
                angles[i] = angle
                centres[i] = Offset(centre.x + radius * cos(angle), centre.y + radius * sin(angle))
                run += 2 * r(i) + spacing
            }
            var y = centre.y + radius
            if (medalIndex >= 0) {
                angles[medalIndex] = bottom
                centres[medalIndex] = Offset(centre.x, y)
            }
            val pitch = 8.dp.toPx()
            var previous = if (medalIndex >= 0) medal else 0f
            val pendantRuns = mutableListOf<Pair<Int, Int>>()
            var upper: Int? = medalIndex.takeIf { it >= 0 }
            pendant.reversed().forEach { i ->
                y += previous + pitch + r(i)
                centres[i] = Offset(centre.x, y)
                previous = r(i)
                upper?.let { pendantRuns += it to i }
                upper = i
            }
            val ring = buildList { if (medalIndex >= 0) add(medalIndex); addAll(loop) }
            val loopRuns = ring.zipWithNext().toMutableList()
            if (medalIndex >= 0 && loop.isNotEmpty()) loopRuns += loop.last() to medalIndex
            LoopGeometry(
                centres, angles, loopRuns, pendantRuns, beads, centre, radius,
                small, large, medal, crucifixHeight, y + previous + 10.dp.toPx(), large * long
            )
        }
    }
}

/**
 * The whole rosary as a map: loop, medal, pendant and crucifix, prayed beads
 * told, the bead in hand ringed. Tap a bead to go to it.
 */
@Composable
fun RosaryLoopMap(
    beads: List<BeadKind>,
    activeBead: Int,
    onSelectBead: (Int) -> Unit,
    modifier: Modifier = Modifier,
    style: BeadStyle = BeadStyle.Plain,
    /** The rosary's own shape (loop, medal, pendant) or, for other chaplets, one closed ring. */
    ring: Boolean = false,
    gestureHaptics: Boolean = true,
    pieces: List<BeadPiece>? = null
) {
    if (beads.isEmpty()) return
    val made = pieces?.takeIf { it.size == beads.size }
    val pictures = rememberBeadPictures(made)
    val shadow = beadShadow()
    val rim = beadRim()
    val gold = LocalAppDesign.current.palette.gold
    val inks = pearlInks()
    val density = LocalDensity.current
    val view = LocalView.current
    val select by rememberUpdatedState(onSelectBead)
    val gestureStyle by rememberUpdatedState(style)
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val widthPx = with(density) { maxWidth.toPx() }
        val g = remember(beads, widthPx, ring, made != null) { LoopGeometry.layout(beads, widthPx, density, ring, if (made != null) 1.36f else 1f) }
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(with(density) { g.height.toDp() })
                .pointerInput(g, gestureHaptics) {
                    detectTapGestures { tap ->
                        val hit = g.centres.indices.minByOrNull { (g.centres[it] - tap).getDistance() }
                        if (hit != null && hit !in gestureStyle.dimmed && (g.centres[hit] - tap).getDistance() <= 20.dp.toPx()) {
                            if (gestureHaptics) view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                            select(hit)
                        }
                    }
                }
        ) {
            val stroke = 1.3.dp.toPx()
            g.loopRuns.forEach { (from, to) ->
                val fa = g.angles.getValue(from)
                var ta = g.angles.getValue(to)
                if (ta <= fa) ta += (2 * PI).toFloat()
                val a = fa + g.reach(from) / g.radius
                val b = ta - g.reach(to) / g.radius
                if (b > a) {
                    val prayed = maxOf(from, to) <= activeBead
                    drawArc(
                        if (prayed) inks.toldThread else inks.thread,
                        Math.toDegrees(a.toDouble()).toFloat(), Math.toDegrees((b - a).toDouble()).toFloat(),
                        false, Offset(g.centre.x - g.radius, g.centre.y - g.radius), Size(g.radius * 2, g.radius * 2),
                        style = Stroke(stroke, cap = StrokeCap.Round)
                    )
                }
            }
            g.pendantRuns.forEach { (upper, lower) ->
                val t = g.centres[upper].y + g.reach(upper)
                val b = g.centres[lower].y - g.reach(lower)
                if (b > t) {
                    val prayed = maxOf(upper, lower) <= activeBead
                    drawLine(if (prayed) inks.toldThread else inks.thread, Offset(g.centre.x, t), Offset(g.centre.x, b), stroke, StrokeCap.Round)
                }
            }
            if (made != null) {
                // The medal that joins the first beads to the decades is passed when the first decade begins, though it is prayed on at the end.
                val passed = made.indices.any { it <= activeBead && made[it].before != null }
                made.forEachIndexed { i, piece ->
                    val c = g.centres[i]
                    val u = when (piece.kind) { BeadKind.CRUCIFIX -> g.crucifixHeight / 41f; BeadKind.MEDAL -> g.medal / 11f; BeadKind.LARGE -> if (piece.hangs) g.large / 11f else g.large / piece.radius; else -> g.small / 10f }
                    val current = i == activeBead
                    if (current) {
                        val r = piece.radius * u + 9.dp.toPx()
                        drawCircle(Brush.radialGradient(0f to gold.copy(alpha = 0.6f), 0.6f to gold.copy(alpha = 0.4f), 1f to gold.copy(alpha = 0f), center = c, radius = r), r, c)
                    }
                    // Along the ring, or down the pendant, as the thread goes through it.
                    val turn = if (piece.hangs) 0f else g.angles[i]?.let { Math.toDegrees(it.toDouble()).toFloat() + 90f } ?: 90f
                    drawBeadByDay(pictures, piece, c, u * if (current) 1.2f else 1f, turn, if (i in style.dimmed) 0.24f else beadPresence(if (i < activeBead || i == made.lastIndex && piece.kind == BeadKind.MEDAL && passed) 1f else 0f, if (current) 1f else 0f, piece.kind == BeadKind.LARGE), shadow, centred = true, rim = rim)
                }
            } else beads.forEachIndexed { i, kind ->
                val c = g.centres[i]
                val current = i == activeBead
                val told = i < activeBead
                val tint = style.color(i)
                val dim = if (i in style.dimmed) 0.3f else 1f
                var fill = when { current -> inks.currentFill; told -> inks.toldFill; else -> inks.todoFill }
                if (tint != null) fill = if (told || current) tint else tint.copy(alpha = 0.42f)
                val todo = (!current && !told) || (tint != null && isLight(tint))
                when (kind) {
                    BeadKind.CRUCIFIX -> drawCrucifix(c, g.crucifixHeight, if (current) inks.currentFill else inks.toldFill, dim)
                    BeadKind.MEDAL -> drawMedal(c, g.medal, fill, inks, todo, dim)
                    BeadKind.LARGE -> {
                        drawLargeBead(c, g.large, inks, tint, if (told) 1f else 0f, if (current) 1f else 0f, dim)
                        if (!current && !told) drawLargeBeadRing(c, g.large, inks.ring, dim)
                    }
                    BeadKind.SMALL -> drawPearl(c, g.small, fill, inks, todo, dim)
                    BeadKind.SEPARATOR -> drawPearl(c, g.small * 1.3f, fill, inks, todo, dim)
                    BeadKind.KNOT -> drawPearl(c, g.small * 0.8f, fill, inks, todo, dim)
                }
                if (current) {
                    val rr = when (kind) {
                        BeadKind.CRUCIFIX -> g.crucifixHeight * 0.62f
                        BeadKind.LARGE -> g.large + 4.dp.toPx()
                        BeadKind.MEDAL -> g.medal + 4.dp.toPx()
                        BeadKind.SMALL -> g.small + 4.dp.toPx()
                        BeadKind.SEPARATOR -> g.small * 1.3f + 4.dp.toPx()
                        BeadKind.KNOT -> g.small * 0.8f + 4.dp.toPx()
                    }
                    drawCircle(inks.ring, rr, c, style = Stroke(2.dp.toPx()))
                }
            }
        }
    }
}

/** A single adjustable control; the drawn 24 dp beads are not separate tap targets. */
@Composable
private fun VerticalBeadReel(beads: List<BeadKind>, active: Int, onSelect: (Int) -> Unit,
    modifier: Modifier, subSteps: Int, subIndex: Int, style: BeadStyle, gestureHaptics: Boolean, pitchDp: Dp = 24.dp, fitAll: Boolean = false, pieces: List<BeadPiece>? = null) {
    if (beads.isEmpty()) return
    val inks = pearlInks()
    val inkOutline = LocalAppDesign.current.palette.textPrimary.copy(alpha = 0.55f)
    val lightDay = !LocalAppDesign.current.isDark
    val pictures = rememberBeadPictures(pieces)
    val shadow = beadShadow()
    val rim = beadRim()
    val gold = LocalAppDesign.current.palette.gold
    val view = LocalView.current
    val select by rememberUpdatedState(onSelect)
    val gestureStyle by rememberUpdatedState(style)
    val target = active.coerceIn(beads.indices)
    val current by rememberUpdatedState(target)
    var position by remember { mutableFloatStateOf(target.toFloat()) }
    LaunchedEffect(target) { position = target.toFloat() }
    val focus = remember { MutableInteractionSource() }
    Canvas(modifier.fillMaxSize().clipToBounds()
        .indication(focus, com.example.ui.design.appFocusRing(focus, androidx.compose.foundation.shape.RoundedCornerShape(8.dp)))
        .onKeyEvent { key ->
            if (key.type != KeyEventType.KeyDown) false else when (key.key) {
                Key.DirectionUp -> { select(style.step(current, 1, beads.lastIndex)); true }
                Key.DirectionDown -> { select(style.step(current, -1, beads.lastIndex)); true }
                else -> false
            }
        }.semantics {
        progressBarRangeInfo = ProgressBarRangeInfo(target.toFloat(), 0f..beads.lastIndex.toFloat(), (beads.size - 2).coerceAtLeast(0))
        setProgress { requested ->
            if (!requested.isFinite()) false else { select(style.nearest(requested.roundToInt().coerceIn(beads.indices), beads.lastIndex)); true }
        }
    }.focusable(interactionSource = focus).pointerInput(beads, gestureHaptics) {
        val pitch = pitchDp.toPx()
        val halfTarget = 22.dp.toPx()
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            val origin = current.toFloat()
            var dragging = false
            var cancelled = false
            var tick = current
            var pressed = true
            while (pressed) {
                val event = awaitPointerEvent()
                val change = event.changes.firstOrNull { it.id == down.id }
                if (change == null || (change.isConsumed && !dragging)) { cancelled = true; break }
                val distance = change.position.y - down.position.y
                if (kotlin.math.abs(distance) > viewConfiguration.touchSlop) dragging = true
                if (dragging) {
                    change.consume()
                    position = (origin - distance / pitch).coerceIn(0f, beads.lastIndex.toFloat())
                    val nextTick = position.roundToInt()
                    if (gestureHaptics && nextTick != tick) {
                        // One tick for every crossed bead, even in a fast drag; a large bead is a firm one.
                        val crossed = if (nextTick > tick) (tick + 1)..nextTick else (nextTick..tick - 1)
                        for (k in crossed) {
                            view.performHapticFeedback(
                                if (beads.getOrNull(k) == BeadKind.LARGE) {
                                    if (android.os.Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.CONFIRM else HapticFeedbackConstants.LONG_PRESS
                                } else HapticFeedbackConstants.CLOCK_TICK
                            )
                        }
                        tick = nextTick
                    }
                }
                pressed = change.pressed
            }
            if (!cancelled) {
                val destination = if (dragging) gestureStyle.nearest(position.roundToInt().coerceIn(beads.indices), beads.lastIndex, if (position > current) 1 else -1) else when {
                    down.position.y < size.height / 2f - halfTarget -> gestureStyle.step(current, -1, beads.lastIndex)
                    down.position.y > size.height / 2f + halfTarget -> gestureStyle.step(current, 1, beads.lastIndex)
                    else -> current
                }.coerceIn(beads.indices)
                position = destination.toFloat()
                if (destination != current) {
                    if (gestureHaptics && !dragging) view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                    select(destination)
                }
            } else position = current.toFloat()
        }
    }) {
        val pitch = pitchDp.toPx()
        val centreX = maxOf(size.width / 2f - 3.dp.toPx(), 15.dp.toPx())
        val centre = size.height / 2f
        val depth = minOf(4.5.dp.toPx(), size.width * 0.11f, size.height * 0.045f)
        fun xOf(y: Float) = centreX + strandOffset(y, size.height, depth)
        // A whole decade drawn from the top keeps its first bead's ring (about 14 dp above the centre) inside the clip, and needs no edge fade.
        val topInset = if (fitAll) (15.dp.toPx() - pitch / 2f).coerceAtLeast(0f) else 0f
        fun y(i: Int) = if (fitAll) topInset + (i + 0.5f) * pitch else centre + (i - position) * pitch
        fun opacity(y: Float) = if (fitAll) 1f else (minOf(y, size.height - y) / 20.dp.toPx()).coerceIn(0f, 1f)
        if (pieces != null) {
            // Upright, the beads of a decade are strung closer: what they are made of shrinks with their spacing.
            val u = minOf(pitch / 31f, 0.8.dp.toPx())
            // The pictures lie along the thread and have the window at their left: turned over, they still have it there.
            fun lean(y: Float) = -90f - Math.toDegrees(kotlin.math.atan2((xOf(y + 1f) - xOf(y - 1f)).toDouble(), 2.0)).toFloat()
            for (i in 0 until beads.lastIndex) {
                fun BeadPiece.end() = (if (hangs) radius else reach) * u
                val a = y(i) + pieces[i].end(); val b = y(i + 1) - pieces[i + 1].end()
                val mid = (a + b) / 2
                if (b <= a || b < 0 || a > size.height) continue
                drawBeadPicture(pictures[pieces[i].link], BY_DAY, Offset(xOf(mid), mid), u * 0.8f, lean(mid), mirrored = true, alpha = opacity(mid) * beadPresence((position - i).coerceIn(0f, 1f), 0f))
            }
            for (i in beads.indices.sortedByDescending { abs(it - position) }) {
                val y = y(i)
                if (y < -20.dp.toPx() || y > size.height + 20.dp.toPx()) continue
                val piece = pieces[i]
                val at = Offset(xOf(y), y)
                val inHand = (1f - abs(i - position)).coerceIn(0f, 1f)
                val dimmed = i in style.dimmed
                if (inHand > 0f && !dimmed) {
                    val r = (if (piece.hangs) 22f else piece.radius + 10f) * u
                    drawCircle(Brush.radialGradient(0f to gold.copy(alpha = 0.55f), 0.55f to gold.copy(alpha = 0.34f), 1f to gold.copy(alpha = 0f), center = at, radius = r), r, at, alpha = inHand * opacity(y))
                }
                val scale = (if (piece.hangs) 0.74f else 1f) * (1f + 0.2f * inHand)
                drawBeadByDay(pictures, piece, at, u * scale, if (piece.hangs) 0f else lean(y), opacity(y) * if (dimmed) 0.24f else beadPresence((position - i).coerceIn(0f, 1f), inHand, piece.kind == BeadKind.LARGE), shadow, mirrored = !piece.hangs, centred = true, rim = rim)
            }
        }
        if (pieces == null) for (i in 0 until beads.lastIndex) {
            val a = y(i); val b = y(i + 1)
            if (b < 0 || a > size.height) continue
            drawLine(if (i < position) inks.toldThread else inks.thread,
                Offset(xOf(a), a), Offset(xOf(b), b), 1.dp.toPx(), StrokeCap.Round)
        }
        if (pieces == null) beads.indices.forEach { i ->
            val y = y(i)
            if (y < -20.dp.toPx() || y > size.height + 20.dp.toPx()) return@forEach
            val emphasis = (1f - abs(i - position)).coerceIn(0f, 1f)
            val told = (position - i).coerceIn(0f, 1f)
            val todo = i > position
            var fill = if (emphasis > .5f) inks.currentFill else if (todo) inks.todoFill else inks.toldFill
            val tint = style.color(i)
            if (tint != null) fill = if (todo && emphasis <= .5f) tint.copy(alpha = 0.42f) else tint
            val pale = todo || (tint != null && isLight(tint))
            val radius = (if (beads[i] == BeadKind.SMALL || beads[i] == BeadKind.KNOT) 5f else 7f).dp.toPx() * (1f + .35f * emphasis)
            val c = Offset(xOf(y), y)
            val a = if (i in style.dimmed) opacity(y) * 0.3f else opacity(y)
            when (beads[i]) {
                BeadKind.CRUCIFIX -> drawCrucifix(c, radius * 2f, fill, a)
                BeadKind.MEDAL -> drawMedal(c, radius, fill, inks, pale, a)
                BeadKind.LARGE -> drawLargeBead(c, radius, inks, tint, told, emphasis, a)
                else -> drawPearl(c, radius, fill, inks, pale, a)
            }
            // Day: an upcoming bead keeps a clear outline (3:1 against the card) so the whole decade reads.
            if (todo && (tint == null || !lightDay) && beads[i] != BeadKind.LARGE && beads[i] != BeadKind.CRUCIFIX && emphasis <= .5f)
                drawCircle(inkOutline, radius - 0.75.dp.toPx(), c, style = Stroke(1.5.dp.toPx()), alpha = a)
            if (beads[i] == BeadKind.LARGE && todo) drawLargeBeadRing(c, radius, inks.ring, a * (1f - emphasis))
            if (emphasis > 0f && i !in style.dimmed) drawCircle(inks.ring, radius + 3.dp.toPx(), c,
                style = Stroke(2.dp.toPx()), alpha = emphasis * a)
        }
        if (subSteps > 1) {
            // The medal carries eight; a long run (a chaplet's refrain) draws at most 8 and shows its share.
            val shown = minOf(subSteps, 8)
            val lit = if (subSteps > 8) ((subIndex + 1f) / subSteps * shown).roundToInt().coerceIn(1, shown) - 1 else subIndex
            repeat(shown) { i ->
                drawCircle(if (i <= lit) inks.pipOn else inks.pip, 1.5.dp.toPx(),
                    Offset(size.width - 3.dp.toPx(), centre + (i - (shown - 1) / 2f) * 6.dp.toPx()))
            }
        }
    }
}
