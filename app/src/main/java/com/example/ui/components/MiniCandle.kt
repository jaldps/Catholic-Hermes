package com.example.ui.components

import android.widget.Toast
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.withResumed
import com.example.data.audio.AmbienceState
import com.example.data.audio.CandlePlace
import com.example.data.audio.OratoryAmbience
import com.example.data.models.AppLanguage
import com.example.ui.design.AppPrimaryCapsule
import com.example.ui.design.AppSecondaryCapsule
import com.example.ui.design.AppSheet
import com.example.ui.design.AppToggleRow
import com.example.ui.design.appDockInset
import com.example.ui.design.appIsLandscapePhone
import com.example.ui.design.appSafeInsets
import com.example.ui.screens.openOratory
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private fun AppLanguage.say(es: String, en: String, pt: String) = when (this) {
    AppLanguage.ES -> es; AppLanguage.EN -> en; AppLanguage.PT -> pt
}

/**
 * The small candle that accompanies the person while the sound of «Mi oratorio» goes on. It rests in the page's
 * side margin, so it covers no text; it can be dragged along either edge. A tap opens its controls.
 */
@Composable
fun MiniCandle(language: AppLanguage) {
    val sound by OratoryAmbience.state.collectAsState()
    val shown by OratoryAmbience.miniCandle.collectAsState()
    val failed by OratoryAmbience.failed.collectAsState()
    val context = LocalContext.current
    var open by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(sound.active) { if (!sound.active) open = false }
    // The oratory tells it on its own page; its screen covers this one.
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(failed) {
        if (failed != null) lifecycle.withResumed {
            Toast.makeText(context, language.say("No se pudo reproducir el sonido.", "The sound could not be played.", "Não foi possível tocar o som."), Toast.LENGTH_LONG).show()
            OratoryAmbience.failureTold()
        }
    }
    if (shown && sound.active) CandleAtTheEdge(sound, language) { open = true }
    if (open && sound.active) CandleSheet(sound, shown, language) { open = false }
}

/** An uneven sway between -1 and 1, some twelve times a second: enough for a flame this small. */
@Composable
private fun rememberFlicker(still: Boolean): State<Float> = produceState(0f, still) {
    value = 0f
    if (!still) while (true) {
        delay(80)
        val t = withFrameMillis { it } / 1000.0
        value = (0.6 * sin(t * 2.3) + 0.4 * sin(t * 5.7)).toFloat()
    }
}

@Composable
private fun CandleAtTheEdge(sound: AmbienceState, language: AppLanguage, onOpen: () -> Unit) {
    val design = LocalAppDesign.current
    val place by OratoryAmbience.candlePlace.collectAsState()
    val safe = appSafeInsets()
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val flicker = rememberFlicker(design.reduceMotion || LocalInspectionMode.current || !sound.sounding)
    BoxWithConstraints(Modifier.fillMaxSize().padding(start = safe.start, end = safe.end)) {
        val density = LocalDensity.current
        // Below the banner and its buttons; above the dock, or above a prayer's own bar where there is no dock.
        val highest = if (appIsLandscapePhone()) safe.top + 8.dp else BannerHeight + 8.dp
        val lowest = maxOf(appDockInset(), safe.bottom + PrayerBar) + TouchHeight + 8.dp
        val top = with(density) { highest.toPx() }
        val travel = (constraints.maxHeight - top - with(density) { lowest.toPx() }).coerceAtLeast(1f)
        val across = constraints.maxWidth - with(density) { TouchWidth.toPx() }
        // Where the finger has it, or its way back to the edge; otherwise null.
        var held by remember { mutableStateOf<Offset?>(null) }
        val rest = Offset(if (place.start) 0f else across, top + travel * place.height)
        val resting by rememberUpdatedState(rest)
        val atLeft = held?.let { it.x < across / 2 } ?: place.start
        val still by rememberUpdatedState(design.reduceMotion)
        val touch = remember { MutableInteractionSource() }
        val pressed by touch.collectIsPressedAsState()
        val focused by touch.collectIsFocusedAsState()
        val paused = language.say("En pausa", "Paused", "Em pausa")
        val playing = language.say("Sonando", "Playing", "Tocando")
        val name = language.say("Velita de Mi oratorio", "My oratory candle", "Velinha do Meu oratório")
        val action = language.say("Abrir los controles del sonido", "Open the sound controls", "Abrir os controles do som")
        val across1 = language.say("Pasar al otro lado", "Move to the other side", "Passar para o outro lado")
        val up = language.say("Subir", "Move up", "Subir")
        val down = language.say("Bajar", "Move down", "Descer")
        fun settle(from: Offset) {
            OratoryAmbience.placeCandle(CandlePlace(from.x < across / 2, ((from.y - top) / travel).coerceIn(0f, 1f)))
            if (still) { held = null; return }
            scope.launch {
                val to = if (from.x < across / 2) 0f else across
                animate(from.x, to, animationSpec = spring(dampingRatio = 0.85f, stiffness = 500f)) { x, _ -> held = Offset(x.coerceIn(0f, across), from.y) }
                held = null
            }
        }
        Box(
            Modifier
                .absoluteOffset { (held ?: rest).let { IntOffset(it.x.roundToInt(), it.y.roundToInt()) } }
                .size(TouchWidth, TouchHeight)
                .then(if (focused) Modifier.border(2.dp, design.palette.textPrimary, RoundedCornerShape(8.dp)) else Modifier)
                .clickable(touch, null, onClickLabel = action, role = Role.Button, onClick = onOpen)
                // After a long press only, so a scroll or the back gesture that begins here still works.
                .pointerInput(across, top, travel) {
                    detectDragGesturesAfterLongPress(
                        onDragStart = { haptics.performHapticFeedback(HapticFeedbackType.LongPress); held = resting },
                        onDragCancel = { held = null },
                        onDragEnd = { held?.let(::settle) }
                    ) { change, delta ->
                        change.consume()
                        held = held?.let { Offset((it.x + delta.x).coerceIn(0f, across), (it.y + delta.y).coerceIn(top, top + travel)) }
                    }
                }
                .semantics {
                    contentDescription = name
                    stateDescription = if (sound.sounding) playing else paused
                    fun move(label: String, to: () -> CandlePlace) = CustomAccessibilityAction(label) { OratoryAmbience.placeCandle(to()); true }
                    customActions = listOf(
                        move(across1) { place.copy(start = !place.start) },
                        move(up) { place.copy(height = (place.height - 0.2f).coerceIn(0f, 1f)) },
                        move(down) { place.copy(height = (place.height + 0.2f).coerceIn(0f, 1f)) }
                    )
                }
                .testTag("mini_candle"),
            contentAlignment = if (atLeft) AbsoluteAlignment.CenterLeft else AbsoluteAlignment.CenterRight
        ) {
            val inset = ((design.spacing.gutter - CandleWidth) / 2).coerceAtLeast(2.dp)
            val outline = if (design.isDark) Color(0xFFB98A2E) else Color(0xFF8A6417)
            val scale = if (pressed || held != null) 1.15f else 1f
            Canvas(Modifier.padding(horizontal = inset).size(CandleWidth, 44.dp).graphicsLayer { scaleX = scale; scaleY = scale }) {
                candle(outline, lit = sound.sounding, flicker = flicker.value)
            }
        }
    }
}

private val BannerHeight = 176.dp
private val PrayerBar = 80.dp
private val CandleWidth = 12.dp
// Narrow on purpose: it must not take the taps of the rows beside it. Its height makes up for it.
private val TouchWidth = 32.dp
private val TouchHeight = 64.dp

private fun DrawScope.candle(outline: Color, lit: Boolean, flicker: Float) {
    val line = 1.dp.toPx()
    val wax = Size(8.dp.toPx(), 24.dp.toPx())
    val left = (size.width - wax.width) / 2
    val top = size.height - wax.height - 3.dp.toPx()
    val middle = size.width / 2
    // Wax, then the saucer it stands on.
    drawRoundRect(Brush.horizontalGradient(listOf(Color(0xFFFFF6E0), Color(0xFFEBD3A0)), left, left + wax.width),
        Offset(left, top), wax, CornerRadius(2.dp.toPx()))
    drawRoundRect(outline, Offset(left, top), wax, CornerRadius(2.dp.toPx()), style = Stroke(line))
    drawRoundRect(outline, Offset(0f, size.height - 4.dp.toPx()), Size(size.width, 3.dp.toPx()), CornerRadius(1.5.dp.toPx()))
    drawLine(outline, Offset(middle, top), Offset(middle, top - 3.dp.toPx()), line * 1.2f)
    if (!lit) return
    val base = top - 1.5.dp.toPx()
    val height = 12.dp.toPx() * (1f + 0.06f * flicker)
    val lean = 0.8.dp.toPx() * flicker
    val center = Offset(middle, base - height * 0.4f)
    drawCircle(Brush.radialGradient(listOf(Color(0x66FFC34D), Color(0x00FFC34D)), center, 11.dp.toPx()), 11.dp.toPx(), center)
    fun flame(w: Float, h: Float) = Path().apply {
        moveTo(middle + lean, base - h)
        cubicTo(middle + w * 0.4f + lean, base - h * 0.65f, middle + w, base - h * 0.4f, middle + w * 0.55f, base - h * 0.08f)
        quadraticTo(middle, base + h * 0.08f, middle - w * 0.55f, base - h * 0.08f)
        cubicTo(middle - w, base - h * 0.4f, middle - w * 0.4f + lean, base - h * 0.65f, middle + lean, base - h)
        close()
    }
    drawPath(flame(4.dp.toPx(), height), Color(0xFFF39A1E))
    drawPath(flame(2.2.dp.toPx(), height * 0.6f), Color(0xFFFFE9A6))
}

@Composable
private fun CandleSheet(sound: AmbienceState, shown: Boolean, language: AppLanguage, onDismiss: () -> Unit) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val context = LocalContext.current
    AppSheet(onDismiss, title = language.say("Sonido de Mi oratorio", "My oratory sound", "Som do Meu oratório"), tag = "mini_candle_sheet") {
        val side = Modifier.padding(horizontal = design.spacing.gutter)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                listOf(sound.candle, sound.music).filter { it.active }.joinToString(" · ") { trackName(it.track, language) },
                side, style = styles.body, color = design.palette.textSecondary
            )
            AppPrimaryCapsule(
                label = if (!sound.sounding) language.say("Continuar", "Resume", "Continuar") else language.say("Pausar", "Pause", "Pausar"),
                modifier = side,
                icon = if (!sound.sounding) Icons.Outlined.PlayArrow else Icons.Outlined.Pause,
                onClick = { if (!sound.sounding) OratoryAmbience.resume() else OratoryAmbience.pause() },
                tag = "mini_candle_pause"
            )
            val off = @Composable { modifier: Modifier ->
                AppSecondaryCapsule(
                    label = language.say("Apagar el sonido", "Turn off sound", "Desligar o som"), modifier = modifier,
                    onClick = { onDismiss(); OratoryAmbience.off() }, fillWidth = true, tag = "mini_candle_off"
                )
            }
            val oratory = @Composable { modifier: Modifier ->
                AppSecondaryCapsule(
                    label = language.say("Abrir Mi oratorio", "Open My oratory", "Abrir Meu oratório"), modifier = modifier,
                    onClick = { onDismiss(); openOratory(context, language) }, fillWidth = true, tag = "mini_candle_open"
                )
            }
            if (appIsLandscapePhone()) Row(side, horizontalArrangement = Arrangement.spacedBy(8.dp)) { off(Modifier.weight(1f)); oratory(Modifier.weight(1f)) }
            else { off(side); oratory(side) }
            AppToggleRow(
                title = language.say("Mostrar la velita", "Show the candle", "Mostrar a velinha"),
                subtitle = language.say(
                    "Mantenla pulsada para moverla. Si la ocultas, el sonido sigue; vuelve a mostrarla en Mi oratorio, en Ambiente.",
                    "Press and hold to move it. Hidden, the sound goes on; show it again in My oratory, under Settings.",
                    "Mantenha-a pressionada para movê-la. Se a ocultar, o som continua; para mostrá-la de novo, abra Meu oratório e toque em Ambiente."
                ),
                checked = shown, onCheckedChange = { OratoryAmbience.showMiniCandle(it) }, showDivider = false, switchTag = "mini_candle_show"
            )
        }
    }
}

private fun trackName(track: String, language: AppLanguage): String = when (track) {
    "candle" -> language.say("Vela encendida", "Burning candle", "Vela acesa")
    "embers" -> language.say("Brasas suaves", "Soft embers", "Brasas suaves")
    "vidi" -> "Vidi aquam"
    "sicut" -> "Sicut cervus"
    "organ" -> language.say("Órgano sereno", "Serene organ", "Órgão sereno")
    "drone" -> language.say("Bordón contemplativo", "Contemplative drone", "Bordão contemplativo")
    else -> language.say("Salmodia modal", "Modal psalmody", "Salmodia modal")
}
