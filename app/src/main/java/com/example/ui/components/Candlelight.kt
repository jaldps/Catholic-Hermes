package com.example.ui.components

import android.view.accessibility.AccessibilityManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.data.audio.OratoryAmbience
import com.example.data.audio.OratoryCompany
import com.example.data.models.AppLanguage
import com.example.ui.design.AppCandlelightEntry
import com.example.ui.design.AppLayer
import com.example.ui.design.AppSecondaryCapsule
import com.example.ui.design.AppStatusBarGlyphs
import com.example.ui.design.alphaMask
import com.example.ui.design.appSafeInsets
import com.example.ui.design.appTextScale
import com.example.ui.design.lumenPress
import com.example.ui.design.rememberAssetBitmap
import com.example.ui.design.rememberHeroMeta
import com.example.ui.theme.DesignTokens
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.withTransform

/** Whether a prayer screen is being prayed by candlelight. */
@Stable
class CandlelightState internal constructor(open: Boolean) {
    var open by mutableStateOf(open)
        private set
    fun enter() { open = true }
    fun leave() { open = false }

    /** The colour of the image over the prayer, once known; the dark takes it. */
    internal var hue by mutableStateOf<Float?>(null)

    internal companion object { val Saver = Saver<CandlelightState, Boolean>({ it.open }, { CandlelightState(it) }) }
}

/**
 * For a screen that shows a prayer. With [auto], whoever chose candlelight and has the oratory sounding finds the
 * screen already lit by the candle, on entering or as soon as they start the sound; leaving it lasts until they come
 * back to the prayer.
 */
@Composable
fun rememberCandlelight(auto: Boolean = true): CandlelightState {
    val sound by OratoryAmbience.state.collectAsState()
    val company by OratoryAmbience.company.collectAsState()
    val wanted = auto && sound.active && company == OratoryCompany.CANDLELIGHT
    val state = rememberSaveable(saver = CandlelightState.Saver) { CandlelightState(wanted) }
    var hadSound by rememberSaveable { mutableStateOf(sound.active) }
    LaunchedEffect(sound.active) {
        if (wanted && !hadSound) state.enter()
        hadSound = sound.active
    }
    AppCandlelightEntry { state.enter() }
    return state
}

/** A stretch of the prayer: one paragraph, one voice, one count. */
class CandlePart(val key: Any, val content: @Composable () -> Unit)

/** Paragraphs prayed in one breath: a heading goes with what it heads, and a lone «Amén» with what it closes. */
fun candleGroups(texts: List<String>): List<IntRange> {
    val groups = mutableListOf<IntRange>()
    var length = 0
    texts.forEachIndexed { i, text ->
        if (groups.isNotEmpty() && (length < 45 || text.length <= 12)) groups[groups.lastIndex] = groups.last().first..i
        else { groups += i..i; length = 0 }
        length += text.length
    }
    return groups
}

/** The beads of the group in hand: what each one is and, where the devotion gives them one, their colour. */
class CandleBeads(val active: Int, val kinds: List<BeadKind>, val colors: List<Color?> = emptyList()) { val count get() = kinds.size }

/** What candlelight shows at one moment: a step of a rosary, a day of a novena, a part of an office. */
class CandlelightPage(
    /** Changes with the page, so its text starts from the top. */
    val key: Any,
    val artAsset: String?,
    /** «Década 1 de 5», top right. */
    val place: String? = null,
    val kicker: String? = null,
    val title: String? = null,
    val count: String? = null,
    val parts: List<CandlePart>,
    /** A long text goes by paragraphs: the one being prayed is lit, the rest wait in the shade. */
    val byParagraph: Boolean = false,
    /** The part the voice is reading, when it is known. */
    val spoken: Int? = null,
    val beads: CandleBeads? = null,
    val onPrevious: (() -> Unit)? = null,
    val onNext: (() -> Unit)? = null,
    /** Back to the first step of a devotion prayed by steps. */
    val onRestart: (() -> Unit)? = null,
    /** Restarted by mistake: back to where the person was, while the first step is still in hand. */
    val onUndoRestart: (() -> Unit)? = null,
    val listening: Boolean = false,
    val preparing: Boolean = false,
    val onListen: (() -> Unit)? = null,
    val onText: (() -> Unit)? = null,
    val onOptions: (() -> Unit)? = null,
    /** What the last page offers before «Terminar», such as completing the day. */
    val ending: (@Composable () -> Unit)? = null,
    val onFinish: (() -> Unit)? = null
) {
    /** Prayed step by step, as a rosary: its keys stay in sight at both sides of the candle. */
    val bySteps get() = beads != null || (!byParagraph && (onPrevious != null || onNext != null))
}

/** The palette of candlelight for whatever is opened over it, such as the prayer's own options. */
@Composable
fun CandlelightTheme(state: CandlelightState, content: @Composable () -> Unit) {
    val design = LocalAppDesign.current
    val hue = state.hue
    val lit = remember(design, hue) { DesignTokens.candlelight(design, hue) }
    CompositionLocalProvider(LocalAppDesign provides if (state.open) lit else design, content = content)
}

/** The answer of the others, in the gold of the flame. */
@Composable
fun CandleResponse(content: @Composable () -> Unit) {
    val design = LocalAppDesign.current
    CompositionLocalProvider(LocalAppDesign provides design.copy(palette = design.palette.copy(textPrimary = design.palette.accent)), content = content)
}

/** The way in from a prayer's own page. */
@Composable
fun CandlelightButton(language: AppLanguage, state: CandlelightState, modifier: Modifier = Modifier) =
    AppSecondaryCapsule(candlelightLabel(language), state::enter, modifier, fillWidth = true, tag = "candlelight_enter")

/**
 * A prayer lit only by the candle of «Mi oratorio»: its image as an altar above, the text in the middle, the candle
 * below and nothing else. A tap goes on; the candle brings the controls for a few seconds. The page underneath stays
 * composed and keeps the progress, the voice and the beads.
 */
@Composable
fun CandlelightPrayer(state: CandlelightState, language: AppLanguage, page: CandlelightPage) {
    if (!state.open) return
    val context = LocalContext.current
    LaunchedEffect(page.artAsset) { state.hue = page.artAsset?.let { ImageHue.of(context, it) } }
    AppLayer {
        CandlelightTheme(state) {
            val styles = LocalAppTextStyles.current
            // A step larger than on the page, unless the person already reads large.
            val larger = if (LocalDensity.current.fontScale > 1.2f) 1f else 1.16f
            val reading = styles.reading.copy(fontSize = styles.reading.fontSize * larger, lineHeight = styles.reading.lineHeight * (1f + (larger - 1f) * 0.6f))
            CompositionLocalProvider(LocalAppTextStyles provides styles.copy(reading = reading)) { Chapel(state, language, page) }
        }
    }
}

@Composable
private fun Chapel(state: CandlelightState, language: AppLanguage, page: CandlelightPage) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    val density = LocalDensity.current
    val choice = rememberOratoryCandleChoice()
    val light by OratoryAmbience.light.collectAsState()
    val scope = rememberCoroutineScope()
    val now by rememberUpdatedState(page)
    val still = design.reduceMotion || LocalInspectionMode.current
    val candle = rememberOratoryCandle(choice.kind, choice.flame, lit = true, still = choice.still || LocalInspectionMode.current, sharp = true)
    BackHandler { state.leave() }
    AppStatusBarGlyphs(lightGlyphs = true, coversStatusBar = true)
    DarkWindow(keepOn = choice.keepOn)

    // With a screen reader the controls never leave: a tap on the page is not there for it.
    val exploring = rememberTouchExploration()
    var controls by remember { mutableStateOf(false) }
    var attention by remember { mutableIntStateOf(0) }
    val patience = LocalAccessibilityManager.current
    // Whoever has asked Android for more time to act has it here too.
    fun lasting(millis: Long) = patience?.calculateRecommendedTimeoutMillis(millis, containsIcons = true, containsText = true, containsControls = true) ?: millis
    LaunchedEffect(controls, attention) { if (controls) { delay(lasting(6_000)); controls = false } }
    var hint by rememberSaveable { mutableStateOf(true) }
    LaunchedEffect(Unit) { delay(lasting(7_000)); hint = false }

    BoxWithConstraints(
        Modifier.fillMaxSize().background(p.canvas).testTag("candlelight")
            .semantics { paneTitle = candlelightLabel(language) }
    ) {
        val sideways = maxWidth > maxHeight && maxHeight < 600.dp
        val height = maxHeight
        val safe = appSafeInsets()
        // The text has most of the screen; the candle keeps a fifth.
        val zone = if (sideways) height * 0.52f else (height * 0.19f).coerceIn(112.dp, 172.dp) + safe.bottom
        val textStart = if (sideways) safe.start + maxWidth * 0.32f else 0.dp
        // By steps the keys stand at both sides of the candle, as wide as it lets them; it never leaves them too little.
        val half = (if (sideways) textStart - safe.start else minOf(maxWidth, 620.dp)) / 2
        val body = candle.wax.width / 2
        val unit = (if (sideways) 0.62f else (height / 891.dp * 0.74f).coerceIn(0.5f, 0.95f)).let {
            if (page.bySteps) minOf(it, (half - (if (sideways) 80.dp else 116.dp)).value / body).coerceAtLeast(0.3f) else it
        }
        val key = (half - 16.dp - (body * unit).dp).coerceIn(52.dp, 104.dp)
        val aside = (candle.wax.left + candle.wax.right) / 2 * if (page.bySteps) 1f else 0.35f
        val candleX = if (sideways) safe.start + maxWidth * 0.16f else maxWidth / 2
        // The low ones are seen whole; the others always go on below the screen.
        // Whatever the flame, its tip stays below the words and the beads.
        val reach = FlameStyle.entries[choice.flame.coerceIn(0, FlameStyle.entries.lastIndex)].reach(candle.wax)
        val footFromBottom = maxOf(zone - (reach * unit).dp, 32.dp + safe.bottom).let {
            if (candle.wax.whole) minOf(it, ((candle.wax.bottom + 34) * unit).dp + safe.bottom)
            else minOf(it, (candle.wax.bottom * unit - 6).dp)
        }

        // Each page begins at its first word; the image, the candle and the controls stay.
        val scroll = rememberSaveable(page.key, saver = ScrollState.Saver) { ScrollState(0) }
        val held by scroll.interactionSource.collectIsDraggedAsState()
        val places = remember(page.key) { mutableStateListOf<Pair<Int, Int>>() }
        var current by rememberSaveable(page.key) { mutableIntStateOf(0) }
        var lead by remember(page.key) { mutableIntStateOf(0) }
        var byHand by remember(page.key) { mutableStateOf(false) }
        var viewport by remember { mutableIntStateOf(0) }
        val ends = page.onNext == null
        val total = page.parts.size + if (ends) 1 else 0
        // Upright, a prayer by steps has two small keys under «Década 1 de 5»: its words pass below them.
        val crown = if (page.bySteps && !sideways && !exploring) 26.dp else 0.dp
        val shelf = with(density) { (safe.top + crown + if (sideways) 60.dp else 84.dp).roundToPx() }

        suspend fun move(to: Int) { if (still) scroll.scrollTo(to) else scroll.animateScrollTo(to, tween(420)) }
        fun show(part: Int) {
            byHand = false
            current = part
            places.getOrNull(part)?.let { (top, _) -> scope.launch { move((lead + top - shelf).coerceIn(0, scroll.maxValue)) } }
        }
        fun advance() {
            hint = false
            val visible = ((viewport - shelf) * 0.82f).roundToInt()
            val end = places.getOrNull(current)?.let { lead + it.first + it.second } ?: 0
            when {
                // What is being prayed does not fit: first the rest of it.
                now.byParagraph && end - scroll.value > viewport && scroll.value < scroll.maxValue ->
                    scope.launch { move((scroll.value + visible).coerceAtMost(end - viewport + shelf / 2)) }
                now.byParagraph && current < total - 1 -> show(current + 1)
                !now.byParagraph && scroll.value < scroll.maxValue - 4 -> scope.launch { move(scroll.value + visible) }
                else -> now.onNext?.invoke()
            }
        }
        fun back() {
            hint = false
            if (now.byParagraph && current > 0) show(current - 1) else if (scroll.value > 0) scope.launch { move(0) } else now.onPrevious?.invoke()
        }
        LaunchedEffect(page.key, page.spoken) { page.spoken?.let { if (page.byParagraph && it != current) show(it) } }
        // The phone has turned: the paragraph in hand is found again in its new place.
        LaunchedEffect(page.key, sideways) {
            if (page.byParagraph && current > 0) {
                val (top, _) = snapshotFlow { places.getOrNull(current)?.takeIf { it.second > 0 && scroll.maxValue in 1 until Int.MAX_VALUE } }.filterNotNull().first()
                scroll.scrollTo((lead + top - shelf).coerceIn(0, scroll.maxValue))
            }
        }
        // Whoever scrolls by hand takes the light with them.
        LaunchedEffect(held) { if (held) byHand = true }
        LaunchedEffect(page.key, byHand) {
            if (byHand && page.byParagraph) snapshotFlow { scroll.value }.collect { y ->
                val line = y + shelf + (viewport - shelf) / 4
                places.indexOfLast { lead + it.first <= line }.takeIf { it >= 0 }?.let { current = it }
            }
        }
        // A short prayer uses the room it leaves: the same text, larger.
        var larger by remember(page.key) { mutableStateOf(false) }
        // The taps that went through the prayer do not press what closes it.
        var settled by remember { mutableStateOf(false) }
        val atEnd = ends && (!page.byParagraph || current >= total - 1)
        LaunchedEffect(page.key, atEnd) { settled = false; if (atEnd) { delay(700); settled = true } }
        val arrival = remember(page.key) { Animatable(if (still) 1f else 0f) }
        LaunchedEffect(page.key) { arrival.animateTo(1f, tween(320)) }

        val forward by rememberUpdatedState({ advance() })
        val backward by rememberUpdatedState({ back() })
        Box(
            Modifier.fillMaxSize()
                .pointerInput(Unit) { detectTapGestures { if (controls) controls = false else forward() } }
                .pointerInput(Unit) {
                    var way = 0f
                    detectHorizontalDragGestures(onDragStart = { way = 0f }, onDragEnd = {
                        if (abs(way) > 64.dp.toPx()) { if (way < 0) forward() else backward() }
                    }) { _, by -> way += by }
                }
        ) {
            Altar(page, sideways, light, if (sideways) textStart + 56.dp else height * 0.46f,
                // Raised hands stay clear of «Década 1 de 5».
                safe.top + if (page.place != null && !sideways) 34.dp else 8.dp, if (sideways) height * 0.62f else maxOf(height * 0.30f, safe.top + 148.dp) - 4.dp, { lead },
                // The flame lights the image too: hardly more than a breath, and never the text.
                flicker = { candle.frame; 0.92f + 0.08f * (candle.flame?.brightness ?: 0.86f) / 0.86f }) { scroll.value }
            // The candle's light over the darkness, breathing with the flame. It turns with the image.
            val turn = if (still) snap<Color>() else tween(600)
            val near by animateColorAsState(state.hue?.let { DesignTokens.candleDark(it, 0.62f, Color(0xFF6A3E14)) } ?: Color(0xFF6A3E14), turn, label = "near")
            val far by animateColorAsState(state.hue?.let { DesignTokens.candleDark(it, 0.58f, Color(0xFF3A210D)) } ?: Color(0xFF3A210D), turn, label = "far")
            Canvas(Modifier.fillMaxSize().graphicsLayer {}) {
                candle.frame
                val strength = (0.25f + 0.75f * light / 100f) * (candle.flame?.brightness ?: 0.86f) / 0.86f
                val centre = Offset(candleX.toPx(), size.height - footFromBottom.toPx() - 40 * unit.dp.toPx())
                val reach = (size.maxDimension * (0.34f + 0.28f * light / 100f))
                drawCircle(Brush.radialGradient(0f to near.copy(alpha = 0.95f * strength.coerceAtMost(1f)), 0.4f to far.copy(alpha = 0.7f * strength.coerceAtMost(1f)),
                    1f to far.copy(alpha = 0f), center = centre, radius = reach), reach, centre)
            }

            val permanent = exploring
            var panelHeight by remember { mutableIntStateOf(0) }
            val below = if (sideways) safe.bottom + 8.dp else maxOf(zone, if (permanent) with(density) { panelHeight.toDp() } + safe.bottom + 20.dp else 0.dp)
            Column(Modifier.fillMaxSize().padding(start = textStart, end = safe.end, bottom = below)) {
                BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().onSizeChanged { viewport = it.height }.graphicsLayer {}
                    .alphaMask {
                        val h = size.height
                        val top = (safe.top + crown + if (sideways) 20.dp else 40.dp).toPx() / h
                        Brush.verticalGradient(0f to Color.Transparent, (top * 0.6f) to Color.Transparent, (top + 44.dp.toPx() / h) to Color.Black,
                            (1f - 26.dp.toPx() / h) to Color.Black, 1f to Color.Transparent)
                    }
                ) {
                    val room = constraints.maxHeight
                    // The first words leave the image its place; it goes with the first tap.
                    val least = shelf + if (sideways) 0 else with(density) { 64.dp.roundToPx() }
                    val most = with(density) { if (sideways) shelf else maxOf((height * 0.30f).roundToPx(), least) }
                    Box(Modifier.fillMaxSize().verticalScroll(scroll), contentAlignment = Alignment.TopCenter) {
                        key(page.key) { Column(
                            Modifier.widthIn(max = 620.dp).fillMaxWidth()
                                .layout { measurable, c ->
                                    // Short prayers rest near the candle; a long step starts higher. By paragraphs the image shows whole: the text climbs over it.
                                    val text = measurable.measure(c)
                                    if (!page.byParagraph && !larger && text.height * 1.6f < room - most) larger = true
                                    val gap = if (page.byParagraph) most else (room - text.height).coerceIn(least, most)
                                    lead = gap
                                    layout(text.width, text.height + gap) { text.place(0, gap) }
                                }
                                .padding(horizontal = 22.dp).padding(bottom = if (page.byParagraph) with(density) { (room * 0.62f).toDp() } else 18.dp)
                                .graphicsLayer { alpha = arrival.value }
                        ) {
                            Heading(page)
                            val type = if (!larger) styles else styles.copy(reading = styles.reading.copy(
                                fontSize = styles.reading.fontSize * 1.2f, lineHeight = styles.reading.lineHeight * 1.18f))
                            CompositionLocalProvider(LocalAppTextStyles provides type) {
                                page.parts.forEachIndexed { i, part ->
                                    key(part.key) {
                                        Lit(!page.byParagraph || i == current, still, Modifier.padding(bottom = 14.dp).record(places, i)) { part.content() }
                                    }
                                }
                            }
                            if (ends) Lit(!page.byParagraph || current == total - 1, still, Modifier.record(places, page.parts.size)) {
                                Box {
                                    Column(Modifier.fillMaxWidth().padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    page.ending?.invoke()
                                    AppSecondaryCapsule(language.say("Terminar", "Finish", "Terminar"), { page.onFinish?.invoke(); state.leave() }, fillWidth = true, tag = "candlelight_finish")
                                    }
                                    // A tap on it before its turn only takes the person there.
                                    if (!settled) Box(Modifier.matchParentSize().pointerInput(atEnd) { detectTapGestures { if (!atEnd) show(total - 1) } })
                                }
                            }
                        } }
                    }
                }
                page.beads?.takeIf { it.count > 1 }?.let { Strand(it, beside = sideways, glow = { candle.frame; (candle.flame?.brightness ?: 0.86f) / 0.86f }, Modifier.padding(top = 2.dp, bottom = 8.dp)
                    // The controls rise over their place.
                    .graphicsLayer { alpha = if (controls && !permanent) 0f else 1f }) }
            }

            // The controls take its place.
            val candleShown by animateFloatAsState(if (controls || permanent) 0f else 1f, if (still) snap() else tween(200), label = "candleShown")
            Canvas(Modifier.fillMaxSize().graphicsLayer { alpha = candleShown }) {
                val foot = Offset((candleX - (aside * unit).dp).toPx(), size.height - footFromBottom.toPx())
                with(candle) { candle(foot, unit.dp.toPx(), 0.7f + 0.3f * light / 100f) }
            }
            if (!permanent) {
                val label = language.say("Vela. Mostrar los controles", "Candle. Show the controls", "Vela. Mostrar os controles")
                Box(Modifier.align(Alignment.BottomStart).offset(x = candleX - 60.dp).size(120.dp, minOf(zone, footFromBottom + (96 * unit).dp))
                    .lumenPress({ hint = false; controls = true; attention++ }, 1f, shape = RoundedCornerShape(24.dp))
                    .semantics { contentDescription = label }.testTag("candlelight_candle"))
            }

            AnimatedVisibility(page.bySteps && !controls && !permanent,
                Modifier.align(if (sideways) Alignment.BottomStart else Alignment.BottomCenter).padding(start = if (sideways) safe.start else 0.dp, bottom = safe.bottom).width(half * 2),
                enter = if (still) androidx.compose.animation.EnterTransition.None else fadeIn(tween(200)),
                exit = if (still) androidx.compose.animation.ExitTransition.None else fadeOut(tween(200))) {
                StepKeys(language, page, key + 12.dp, Modifier.height(zone - safe.bottom),
                    // By hand nobody is taken past words still below: first the rest of them, then the next step. The voice reads them itself.
                    onNext = when {
                        page.onNext != null && page.listening -> page.onNext
                        page.onNext != null || scroll.canScrollForward -> ({ advance() })
                        else -> null
                    }) { hint = false; it() }
            }

            val panel = Modifier.align(if (sideways) Alignment.BottomStart else Alignment.BottomCenter)
                .padding(start = 14.dp + if (sideways) safe.start else 0.dp, end = 14.dp, bottom = safe.bottom + 12.dp)
                // Lying down, beside the text and never over it.
                .widthIn(max = if (sideways) textStart - safe.start - 28.dp else 400.dp)
            AnimatedVisibility(controls || permanent, panel,
                enter = if (still) androidx.compose.animation.EnterTransition.None else fadeIn(tween(200)),
                exit = if (still) androidx.compose.animation.ExitTransition.None else fadeOut(tween(260))) {
                Controls(language, page, light, choice.musicTrack, sideways, Modifier.onSizeChanged { panelHeight = it.height },
                    onTouch = { attention++ },
                    // The buttons go by prayers; the taps on the page, through its text.
                    onPrevious = { if (page.byParagraph) back() else page.onPrevious?.invoke() },
                    onNext = { if (page.byParagraph) advance() else page.onNext?.invoke() },
                    canPrevious = page.onPrevious != null || (page.byParagraph && current > 0),
                    canNext = page.onNext != null || (page.byParagraph && current < total - 1),
                    // With a screen reader these are the only keys.
                    onRestart = if (permanent && page.onPrevious != null) page.onRestart else null)
            }
            val word = when {
                page.preparing -> preparingVoiceLabel(language)
                hint && page.bySteps -> language.say("Toca la vela: luz y música", "Tap the candle: light and music", "Toque a vela: luz e música")
                hint -> language.say("Toca para seguir · la vela abre los controles", "Tap to go on · the candle opens the controls", "Toque para seguir · a vela abre os controles")
                else -> null
            }
            if (word != null && !controls && !permanent) Text(
                word, style = styles.footnote, color = p.textPrimary, textAlign = TextAlign.Center,
                // Lying down, under the candle and clear of the beads.
                modifier = Modifier.align(if (sideways) Alignment.BottomStart else Alignment.BottomCenter)
                    // By steps, between the keys; lying down there is no room there, and it goes over the flame.
                    .then(if (page.bySteps && !sideways) Modifier.width((half - key - 14.dp) * 2) else if (sideways) Modifier.width(textStart).padding(horizontal = 14.dp) else Modifier.padding(horizontal = 14.dp)).padding(bottom = if (page.bySteps && sideways) zone + 6.dp else safe.bottom + if (page.bySteps) 8.dp else 14.dp)
                    .background(p.groupedSurface.copy(alpha = 0.92f), RoundedCornerShape(18.dp)).padding(horizontal = 14.dp, vertical = 7.dp).testTag("candlelight_hint")
            )
        }

        // Above the text and always in the same place.
        Row(Modifier.fillMaxWidth().padding(top = safe.top + 6.dp, start = safe.start + 14.dp, end = safe.end + 14.dp),
            verticalAlignment = Alignment.CenterVertically) {
            val leave = language.say("Salir de la penumbra", "Leave candlelight", "Sair da penumbra")
            Box(Modifier.size(48.dp).lumenPress(state::leave, 0.94f, shape = CircleShape).background(p.groupedSurface.copy(alpha = 0.82f), CircleShape)
                .semantics { contentDescription = leave }.testTag("candlelight_close"), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Close, null, tint = p.textPrimary, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.weight(1f))
            // Lying down there is no height to spare: they go beside «Década 1 de 5», clear of the image.
            if (sideways && page.bySteps && !controls && !exploring) SmallKeys(language, page)
            page.place?.let {
                Text(it, style = styles.subhead.copy(fontWeight = FontWeight.Medium), color = p.textPrimary,
                    modifier = Modifier.padding(start = 12.dp).background(p.groupedSurface.copy(alpha = 0.82f), CircleShape).padding(horizontal = 14.dp, vertical = 9.dp).testTag("candlelight_place"))
            }
        }
        if (!sideways) AnimatedVisibility(page.bySteps && !controls && !exploring,
            Modifier.align(Alignment.TopEnd).padding(top = safe.top + 52.dp, end = safe.end + 14.dp),
            enter = if (still) androidx.compose.animation.EnterTransition.None else fadeIn(tween(200)),
            exit = if (still) androidx.compose.animation.ExitTransition.None else fadeOut(tween(200))) { SmallKeys(language, page) }
    }
}

private fun Modifier.record(places: MutableList<Pair<Int, Int>>, index: Int) = onPlaced {
    val place = it.positionInParent().y.roundToInt() to it.size.height
    while (places.size <= index) places.add(0 to 0)
    if (places[index] != place) places[index] = place
}

@Composable
private fun Lit(lit: Boolean, still: Boolean, modifier: Modifier, content: @Composable () -> Unit) {
    // Half the light still reads at 5:1 on the dark.
    val shine by animateFloatAsState(if (lit) 1f else 0.56f, if (still) snap() else tween(380), label = "lit")
    Box(modifier.graphicsLayer { alpha = shine }) { content() }
}

@Composable
private fun Heading(page: CandlelightPage) {
    val p = LocalAppDesign.current.palette
    val styles = LocalAppTextStyles.current
    page.kicker?.let { Text(it, style = styles.footnote.copy(fontWeight = FontWeight.Medium), color = p.accent, modifier = Modifier.padding(bottom = 2.dp)) }
    if (page.title != null || page.count != null) Row(verticalAlignment = Alignment.Bottom) {
        Text(page.title.orEmpty(), style = styles.title2, color = p.textPrimary, modifier = Modifier.weight(1f).semantics { heading() }.testTag("candlelight_title"))
        page.count?.let { Text(it, style = styles.footnote, color = p.textSecondary, modifier = Modifier.padding(start = 12.dp, bottom = 3.dp)) }
    }
    Spacer(Modifier.height(8.dp))
}

/**
 * Where a picture goes so that its figure, [subject], is centred and whole between [top] and [line] (px).
 * It is never so small that it leaves more than a narrow dark margin on a phone, nor larger than it can bear.
 */
internal fun altarFrame(picture: IntSize, subject: Rect, width: Float, top: Float, line: Float, phone: Float): Rect {
    val room = line - top
    val cover = width / picture.width
    var scale = minOf(room / (subject.height * picture.height), width * 0.92f / (subject.width * picture.width))
    scale = maxOf(scale, 0.84f * minOf(width, phone) / picture.width)
    if (scale > cover * 0.93f && scale < cover) scale = cover
    scale = minOf(scale, cover * 2.4f)
    val w = picture.width * scale; val h = picture.height * scale
    var x = width / 2 - subject.center.x * w
    // Off-centre in its picture, the figure may leave a dark margin at one side, never half the screen.
    if (w >= width) x = x.coerceIn(width * 0.8f - w, width * 0.2f)
    // A figure taller than its place keeps its head; what is left over fades under the text.
    val y = if (subject.height * h > room + 1f) top - subject.top * h else top + room / 2 - subject.center.y * h
    return Rect(Offset(x, minOf(y, 0f)), Size(w, h))
}

/** Pictures with nobody marked: what is above their middle. */
private val AnySubject = Rect(0.1f, 0.05f, 0.9f, 0.6f)

/** The image of the mystery or the saint, framed above [line] and gone by the first of the [words], and withdrawing as the text climbs. */
@Composable
internal fun Altar(page: CandlelightPage, sideways: Boolean, light: Int, extent: Dp, top: Dp, line: Dp, words: () -> Int, flicker: () -> Float = { 1f }, scrolled: () -> Int) {
    if (page.artAsset == null) return
    val dark = LocalAppDesign.current.palette.canvas
    Box((if (sideways) Modifier.fillMaxHeight().width(extent) else Modifier.fillMaxWidth().height(extent)).graphicsLayer {
        val away = if (sideways) 0f else (scrolled() / (extent.toPx() * 0.55f)).coerceIn(0f, 1f)
        alpha = ((0.62f + 0.38f * light / 100f) * (1f - away) * flicker()).coerceIn(0f, 1f)
    }) {
        Crossfade(page.artAsset, animationSpec = if (LocalAppDesign.current.reduceMotion) snap() else tween(500), label = "altar") { asset ->
            val picture = rememberAssetBitmap(asset, 1080)
            val subject = rememberHeroMeta(asset).subject ?: AnySubject
            Canvas(Modifier.fillMaxSize().clipToBounds().graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }) {
                if (picture == null) return@Canvas
                val place = altarFrame(IntSize(picture.width, picture.height), subject, size.width, top.toPx(), line.toPx(), 440.dp.toPx())
                drawImage(picture, dstOffset = IntOffset(place.left.roundToInt(), place.top.roundToInt()), dstSize = IntSize(place.width.roundToInt(), place.height.roundToInt()), filterQuality = FilterQuality.High)
                // Its edges melt into the dark: no frame, no seam.
                val melt = 72.dp.toPx()
                fun edge(brush: Brush) = drawRect(brush, blendMode = BlendMode.DstIn)
                if (place.left > 1f) edge(Brush.horizontalGradient(*Melt, startX = place.left, endX = place.left + melt))
                if (place.right < size.width - 1f) edge(Brush.horizontalGradient(*Melt, startX = place.right, endX = place.right - melt))
                val end = minOf(place.bottom, size.height)
                edge(Brush.verticalGradient(*Melt, startY = end, endY = end - melt * 1.2f))
                // Wherever this page begins, the picture has gone by its first word.
                val word = words().takeIf { it > 0 }?.toFloat() ?: line.toPx()
                if (!sideways) edge(Brush.verticalGradient(*Melt, startY = word + 30.dp.toPx(), endY = word - 96.dp.toPx()))
            }
        }
        // The status bar and, by the text, the last of the picture.
        if (sideways) Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(0.45f to Color.Transparent, 1f to dark)))
        else Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to dark.copy(alpha = 0.30f), 0.22f to Color.Transparent)))
    }
}

private val Melt = arrayOf(0f to Color.Transparent, 0.25f to Color.Black.copy(alpha = 0.16f), 0.5f to Color.Black.copy(alpha = 0.5f), 0.75f to Color.Black.copy(alpha = 0.84f), 1f to Color.Black)

/** The pictures of `candles/beads.webp`, one row each, in `tools/oratory_scene/pack_beads.py`'s order. */
private enum class BeadArt { SMALL, LARGE, CRUCIFIX, MEDAL, SPACER, KNOT, LINK, BODY, LARGE_BODY, SHINE, LARGE_SHINE }

/** Units of the drawn frame, 48 wide: half of what the piece takes of the thread. */
private fun BeadKind.reach() = when (this) { BeadKind.LARGE -> 15.6f; BeadKind.SMALL -> 11.8f; BeadKind.SEPARATOR -> 8.4f; BeadKind.KNOT -> 4.6f; BeadKind.CRUCIFIX, BeadKind.MEDAL -> 8f }
/** The crucifix and the medal hang by their ring; from it to their foot. */
private val BeadKind.ring get() = when (this) { BeadKind.CRUCIFIX -> 21f; BeadKind.MEDAL -> 17f; else -> 0f }
private val BeadKind.drop get() = when (this) { BeadKind.CRUCIFIX -> 40f; BeadKind.MEDAL -> 32f; else -> 15f }

/**
 * The rosary by candlelight: turned olive wood, brass and chain, path-traced like the candles. The flame is below, or
 * [beside] when the phone lies down, and each bead is seen lit from there. Those prayed have the light; those to come
 * wait in the half-dark; the one in hand is a little nearer.
 */
@Composable
internal fun Strand(beads: CandleBeads, beside: Boolean, glow: () -> Float, modifier: Modifier) {
    val ember = Color(0xFFFF9A3C)
    val still = LocalAppDesign.current.reduceMotion || LocalInspectionMode.current
    val sheet = rememberAssetBitmap("candles/beads.webp", 480)
    // A run longer than a decade shows the beads around the one in hand.
    val shown = 13
    val first = if (beads.count <= shown) 0 else (beads.active - shown / 2).coerceIn(0, beads.count - shown)
    val last = minOf(beads.count, first + shown) - 1
    val along = remember(beads.kinds, first) {
        FloatArray(last - first + 1).also { for (i in 1..it.lastIndex) it[i] = it[i - 1] + beads.kinds[first + i - 1].reach() + 9f + beads.kinds[first + i].reach() }
    }
    val hand = remember(beads.kinds) { Animatable(beads.active.toFloat()) }
    LaunchedEffect(hand, beads.active) {
        if (still || abs(hand.value - beads.active) > 1.5f) hand.snapTo(beads.active.toFloat()) else hand.animateTo(beads.active.toFloat(), tween(420))
    }
    val unit = 0.78f
    val length = along.last()
    val sag = (length * 0.055f).coerceAtMost(15f)
    val low = (first..last).maxOf { i -> beads.kinds[i].drop * 1.2f + if (beads.kinds[i].ring > 0f) sag / 2 else sag }
    Canvas(modifier.fillMaxWidth().height(((18f + low) * unit).dp).clearAndSetSemantics {}.testTag("candlelight_beads")) {
        val u = minOf(unit.dp.toPx(), size.width / (length + 62f))
        val light = glow()
        val top = 18f * u
        fun x(at: Float) = size.width / 2 + (at - length / 2) * u
        fun y(at: Float): Float { val d = (at - length / 2) / (length / 2).coerceAtLeast(1f); return top + sag * u * (1f - d * d) }
        fun tilt(at: Float) = Math.toDegrees(kotlin.math.atan2((y(at + 1f) - y(at - 1f)).toDouble(), (2 * u).toDouble())).toFloat()
        /** A picture with [anchor], in units above its middle, on the thread. */
        fun piece(art: BeadArt, at: Float, scale: Float, strength: Float, turn: Float, alpha: Float = 1f, stain: Color = Color.White, anchor: Float = 0f, add: Boolean = false) {
            if (sheet == null) return
            val cell = sheet.width / 3
            val away = (x(at) - size.width / 2) / density
            val side = if (beside) 2 else if (abs(away) < 18f) 0 else if (abs(away) < 69f) 1 else 2
            val wide = 48f * u * scale
            val centre = Offset(x(at), y(at))
            withTransform({
                translate(centre.x, centre.y)
                rotate(turn, Offset.Zero)
                // Drawn with the flame at their right, as for the left of the thread.
                if (beside || away > 0f) scale(-1f, 1f, Offset.Zero)
            }) {
                drawImage(sheet, IntOffset(side * cell, art.ordinal * cell), IntSize(cell, cell),
                    IntOffset((-wide / 2).roundToInt(), (-wide / 2 + anchor * u * scale).roundToInt()), IntSize(wide.roundToInt(), wide.roundToInt()),
                    alpha = alpha, colorFilter = ColorFilter.lighting(Color(stain.red * strength, stain.green * strength, stain.blue * strength), Color.Black),
                    blendMode = if (add) BlendMode.Plus else BlendMode.SrcOver, filterQuality = FilterQuality.High)
            }
        }
        val told = { i: Float -> (hand.value - i + 1f).coerceIn(0f, 1f) }
        fun lit(share: Float) = (0.42f + 0.52f * share) * (0.88f + 0.12f * light)
        val corded = beads.kinds.any { it == BeadKind.KNOT }
        if (corded) drawPath(Path().apply { moveTo(x(-14f), y(-14f)); for (n in 1..32) { val at = -14f + (length + 28f) * n / 32; lineTo(x(at), y(at)) } },
            Brush.horizontalGradient(0f to Color(0x006B4526), 0.1f to Color(0xFF6B4526), 0.9f to Color(0xFF6B4526), 1f to Color(0x006B4526), startX = x(-14f), endX = x(length + 14f)), style = Stroke(2.2f * u, cap = StrokeCap.Round))
        else {
            for (i in 0 until along.lastIndex) {
                val a = along[i] + beads.kinds[first + i].reach(); val b = along[i + 1] - beads.kinds[first + i + 1].reach()
                piece(BeadArt.LINK, (a + b) / 2, 0.86f, lit(told(first + i + 1f)), tilt((a + b) / 2))
            }
            // Beyond both ends the chain goes on into the dark.
            for (n in 0..1) for (end in 0..1) {
                val kind = beads.kinds[if (end == 0) first else last]
                val out = kind.reach() + 4.5f + 10f * n
                val at = if (end == 0) -out else length + out
                piece(BeadArt.LINK, at, 0.86f, lit(if (end == 0) 1f else 0f), tilt(at), alpha = if (n == 0) 0.6f else 0.22f)
            }
        }
        // The one in hand last: it is nearer than its neighbours.
        for (i in (first..last).sortedBy { it == beads.active }) {
            val at = along[i - first]
            val kind = beads.kinds[i]
            val near = (1f - abs(hand.value - i)).coerceIn(0f, 1f)
            val scale = 1f + 0.22f * near
            val strength = lit(told(i.toFloat())) + 0.20f * near
            val turn = if (kind.ring > 0f) 0f else tilt(at)
            if (near > 0f) {
                val centre = Offset(x(at), y(at) + if (kind.ring > 0f) kind.ring * u else 0f)
                val around = 38f * u
                drawCircle(Brush.radialGradient(0f to ember.copy(alpha = 0.34f * near * light.coerceAtMost(1.2f)), 0.35f to ember.copy(alpha = 0.20f * near), 0.7f to ember.copy(alpha = 0.05f * near), 1f to ember.copy(alpha = 0f), center = centre, radius = around), around, centre)
            }
            val stain = beads.colors.getOrNull(i)
            val big = kind == BeadKind.LARGE
            if (stain != null && kind.ring == 0f) {
                val size = scale * when (kind) { BeadKind.SEPARATOR -> 0.66f; BeadKind.KNOT -> 0.46f; else -> 1f }
                piece(if (big) BeadArt.LARGE_BODY else BeadArt.BODY, at, size, strength, turn, stain = stain)
                piece(if (big) BeadArt.LARGE_SHINE else BeadArt.SHINE, at, size, strength.coerceAtMost(1f), turn, add = true)
            } else piece(when (kind) {
                BeadKind.SMALL -> BeadArt.SMALL; BeadKind.LARGE -> BeadArt.LARGE; BeadKind.CRUCIFIX -> BeadArt.CRUCIFIX
                BeadKind.MEDAL -> BeadArt.MEDAL; BeadKind.SEPARATOR -> BeadArt.SPACER; BeadKind.KNOT -> BeadArt.KNOT
            }, at, scale, strength, turn, anchor = kind.ring)
        }
    }
}

@Composable
private fun Controls(
    language: AppLanguage, page: CandlelightPage, light: Int, musicTrack: String, narrow: Boolean, modifier: Modifier, onTouch: () -> Unit,
    onPrevious: () -> Unit, onNext: () -> Unit, canPrevious: Boolean, canNext: Boolean, onRestart: (() -> Unit)? = null
) {
    val p = LocalAppDesign.current.palette
    val sound by OratoryAmbience.state.collectAsState()
    val shape = RoundedCornerShape(28.dp)
    Column(modifier.fillMaxWidth().background(p.groupedSurface.copy(alpha = 0.96f), shape).border(1.dp, p.hairline, shape)
        .pointerInput(Unit) { detectTapGestures { onTouch() } }.testTag("candlelight_controls").padding(horizontal = if (narrow) 8.dp else 16.dp, vertical = 10.dp)) {
        val text: @Composable () -> Unit = {
            if (page.onText != null) Key(Icons.Outlined.TextFields, language.say("Tamaño y tipo de letra", "Text size and font", "Tamanho e tipo de letra"), "candlelight_text") { onTouch(); page.onText.invoke() }
            else Spacer(Modifier.size(48.dp))
        }
        val options: @Composable () -> Unit = {
            if (page.onOptions != null) Key(Icons.Rounded.Tune, language.say("Opciones", "Options", "Opções"), "candlelight_options") { onTouch(); page.onOptions.invoke() }
            else Spacer(Modifier.size(48.dp))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            if (!narrow) text()
            if (onRestart != null) Key(Icons.Rounded.RestartAlt, language.say("Volver al inicio", "Restart", "Voltar ao início"), "candlelight_restart") { onTouch(); onRestart() }
            Key(Icons.Rounded.SkipPrevious, language.say("Anterior", "Previous", "Anterior"), "candlelight_previous", canPrevious) { onTouch(); onPrevious() }
            val label = if (page.listening) language.say("Detener la voz", "Stop the voice", "Parar a voz") else language.say("Escuchar", "Listen", "Ouvir")
            val waiting = if (page.preparing) preparingVoiceLabel(language) else ""
            if (page.onListen != null) Box(Modifier.size(56.dp).lumenPress({ onTouch(); page.onListen.invoke() }, 0.94f, shape = CircleShape).background(p.action, CircleShape)
                .semantics { contentDescription = label; stateDescription = waiting }.testTag("candlelight_listen"), contentAlignment = Alignment.Center) {
                Icon(if (page.listening) Icons.Rounded.Stop else Icons.Rounded.PlayArrow, null, tint = p.onAction, modifier = Modifier.size(28.dp))
            }
            Key(Icons.Rounded.SkipNext, language.say("Siguiente", "Next", "Seguinte"), "candlelight_next", canNext) { onTouch(); onNext() }
            if (!narrow) options()
        }
        if (narrow && (page.onText != null || page.onOptions != null)) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) { text(); options() }
        LevelRow(Icons.Outlined.LightMode, language.say("Luz", "Light", "Luz"), light, "candlelight_light", narrow) { onTouch(); OratoryAmbience.setLight(it) }
        LevelRow(Icons.Outlined.MusicNote, language.say("Música", "Music", "Música"), if (sound.music.active) sound.music.volume else 0, "candlelight_music", narrow) {
            onTouch(); OratoryAmbience.setVolume("music", it, musicTrack)
        }
    }
}

/** Back at one side of the candle and on at the other: the whole side answers, and what shows is only an arrow, a word and the candle's own light. */
@Composable
private fun StepKeys(language: AppLanguage, page: CandlelightPage, width: Dp, modifier: Modifier, onNext: (() -> Unit)?, press: (() -> Unit) -> Unit) {
    Row(modifier.fillMaxWidth().testTag("candlelight_steps"), horizontalArrangement = Arrangement.SpaceBetween) {
        StepSide(language.say("Anterior", "Previous", "Anterior"), "candlelight_step_previous", width, page.onPrevious != null, forward = false) { page.onPrevious?.let(press) }
        StepSide(language.say("Siguiente", "Next", "Seguinte"), "candlelight_step_next", width, onNext != null, forward = true) { onNext?.let(press) }
    }
}

@Composable
private fun StepSide(label: String, tag: String, width: Dp, enabled: Boolean, forward: Boolean, onClick: () -> Unit) {
    val p = LocalAppDesign.current.palette
    val styles = LocalAppTextStyles.current
    val still = LocalAppDesign.current.reduceMotion
    val touch = remember { MutableInteractionSource() }
    val pressed by touch.collectIsPressedAsState()
    // The light comes to this side at once and leaves it slowly.
    val glow by animateFloatAsState(if (!enabled) 0f else if (pressed) 0.62f else if (forward) 0.22f else 0.10f, if (still) snap() else tween(if (pressed) 90 else 620), label = "side")
    val ink = (if (forward) p.accent else p.textPrimary).copy(alpha = if (enabled) 1f else 0.45f)
    val scale = appTextScale()
    // «Siguiente» whole or not at all; the arrow says it too.
    val style = when { width.value >= 6f + 70f * scale -> styles.subhead; width.value >= 4f + 58f * scale -> styles.footnote; else -> null }
    // At rest it still keeps its taps: the page would take them as «go on».
    Box(Modifier.width(width).fillMaxHeight()
        .drawBehind {
            val centre = center.copy(x = if (forward) size.width * 0.56f else size.width * 0.44f)
            // Past its own edges: the light has none.
            val reach = size.maxDimension * 0.62f
            drawCircle(Brush.radialGradient(0f to p.gold.copy(alpha = glow), 0.45f to p.gold.copy(alpha = glow * 0.36f), 1f to p.gold.copy(alpha = 0f), center = centre, radius = reach), reach, centre)
        }
        .then(if (enabled) Modifier.lumenPress(onClick, 1f, shape = RoundedCornerShape(20.dp), interactions = touch) else Modifier.pointerInput(Unit) { detectTapGestures { } })
        .semantics { contentDescription = label; if (!enabled) { role = Role.Button; disabled() } }.testTag(tag), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // A light, tall stroke, as fine as the thread of beads.
            Canvas(Modifier.padding(bottom = 8.dp).size(14.dp, 28.dp)) {
                val from = if (forward) 0f else size.width
                drawPath(Path().apply { moveTo(from, 0f); lineTo(size.width - from, size.height / 2); lineTo(from, size.height) }, ink,
                    style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
            if (style != null) Text(label, style = style.copy(fontWeight = FontWeight.Medium), color = ink, maxLines = 1, softWrap = false, modifier = Modifier.clearAndSetSemantics {})
        }
    }
}

/** Back to the start, which can be undone, and the voice: small and out of the way. */
@Composable
private fun SmallKeys(language: AppLanguage, page: CandlelightPage) {
    val p = LocalAppDesign.current.palette
    Row(Modifier.background(p.groupedSurface.copy(alpha = 0.82f), CircleShape), verticalAlignment = Alignment.CenterVertically) {
        if (page.onUndoRestart != null) {
            val undo = language.say("Deshacer", "Undo", "Desfazer")
            Row(Modifier.height(48.dp).lumenPress(page.onUndoRestart, 0.95f, shape = CircleShape)
                .semantics { contentDescription = language.say("Deshacer: volver a donde estabas", "Undo: back to where you were", "Desfazer: voltar aonde você estava") }
                .testTag("candlelight_step_undo").padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.AutoMirrored.Rounded.Undo, null, tint = p.accent, modifier = Modifier.size(22.dp))
                Text(undo, style = LocalAppTextStyles.current.footnote.copy(fontWeight = FontWeight.Medium), color = p.accent, maxLines = 1, modifier = Modifier.padding(start = 6.dp).clearAndSetSemantics {})
            }
        } else if (page.onRestart != null) SmallKey(Icons.Rounded.RestartAlt, language.say("Volver al inicio", "Restart", "Voltar ao início"), "candlelight_step_restart", p.textPrimary, page.onPrevious != null, page.onRestart)
        if (page.onListen != null) SmallKey(if (page.listening) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
            if (page.listening) language.say("Detener la voz", "Stop the voice", "Parar a voz") else language.say("Escuchar", "Listen", "Ouvir"), "candlelight_step_listen",
            if (page.listening) p.accent else p.textPrimary, true, page.onListen)
    }
}

@Composable
private fun SmallKey(icon: ImageVector, label: String, tag: String, ink: Color, enabled: Boolean, onClick: () -> Unit) {
    Box(Modifier.size(48.dp).then(if (enabled) Modifier.lumenPress(onClick, 0.92f, shape = CircleShape) else Modifier.pointerInput(Unit) { detectTapGestures { } })
        .semantics { contentDescription = label; if (!enabled) { role = Role.Button; disabled() } }.testTag(tag), contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = ink.copy(alpha = if (enabled) 1f else 0.45f), modifier = Modifier.size(24.dp))
    }
}

/** At the first or the last page it stays in its place, dimmed, as on the prayer's own page. */
@Composable
private fun Key(icon: ImageVector, label: String, tag: String, enabled: Boolean = true, onClick: () -> Unit) {
    Box(Modifier.size(48.dp).then(if (enabled) Modifier.lumenPress(onClick, 0.92f, shape = CircleShape) else Modifier)
        .semantics { contentDescription = label; if (!enabled) { role = Role.Button; disabled() } }.testTag(tag), contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = LocalAppDesign.current.palette.textPrimary.copy(alpha = if (enabled) 1f else 0.38f), modifier = Modifier.size(26.dp))
    }
}

/** Light glyphs on the navigation bar and, if Mi oratorio is set to keep the screen on, the screen on. */
@Composable
private fun DarkWindow(keepOn: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    DisposableEffect(view, keepOn) {
        val window = generateSequence(view.context) { (it as? android.content.ContextWrapper)?.baseContext }.filterIsInstance<android.app.Activity>().firstOrNull()?.window
        val bars = window?.let { androidx.core.view.WindowCompat.getInsetsController(it, view) }
        val before = bars?.isAppearanceLightNavigationBars
        val kept = view.keepScreenOn
        bars?.isAppearanceLightNavigationBars = false
        if (keepOn) view.keepScreenOn = true
        onDispose {
            if (before != null) bars.isAppearanceLightNavigationBars = before
            view.keepScreenOn = kept
        }
    }
}

@Composable
private fun rememberTouchExploration(): Boolean {
    val context = LocalContext.current
    val manager = remember(context) { context.getSystemService(AccessibilityManager::class.java) }
    var on by remember(manager) { mutableStateOf(manager?.isTouchExplorationEnabled == true) }
    DisposableEffect(manager) {
        val listener = AccessibilityManager.TouchExplorationStateChangeListener { on = it }
        manager?.addTouchExplorationStateChangeListener(listener)
        onDispose { manager?.removeTouchExplorationStateChangeListener(listener) }
    }
    return on
}
