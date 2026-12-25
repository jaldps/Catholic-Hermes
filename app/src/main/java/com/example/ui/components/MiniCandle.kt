package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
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
import com.example.data.audio.AmbienceState
import com.example.data.audio.CandlePlace
import com.example.data.audio.OratoryAmbience
import com.example.data.models.AppLanguage
import com.example.ui.design.AppPrimaryCapsule
import com.example.ui.design.AppSecondaryCapsule
import com.example.ui.design.AppSheet
import com.example.ui.design.AppToggleRow
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles
import com.example.ui.design.appDockInset
import com.example.ui.design.appSafeInsets
import com.example.ui.screens.openOratory
import kotlin.math.roundToInt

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
    var open by rememberSaveable { mutableStateOf(false) }
    if (shown && sound.active) CandleAtTheEdge(sound, language) { open = true }
    if (open && sound.active) CandleSheet(sound, shown, language) { open = false }
}

@Composable
private fun CandleAtTheEdge(sound: AmbienceState, language: AppLanguage, onOpen: () -> Unit) {
    val design = LocalAppDesign.current
    val place by OratoryAmbience.candlePlace.collectAsState()
    val safe = appSafeInsets()
    val still = design.reduceMotion || LocalInspectionMode.current || !sound.sounding
    val flicker: State<Float> = if (still) remember { mutableFloatStateOf(0f) } else
        rememberInfiniteTransition(label = "mini_candle").animateFloat(
            -1f, 1f, infiniteRepeatable(tween(1700, easing = LinearEasing), RepeatMode.Reverse), label = "flame")
    BoxWithConstraints(Modifier.fillMaxSize().padding(start = safe.start, end = safe.end)) {
        val density = androidx.compose.ui.platform.LocalDensity.current
        val top = with(density) { (safe.top + 56.dp).toPx() }
        val travel = (constraints.maxHeight - top - with(density) { (appDockInset() + TouchHeight + 8.dp).toPx() }).coerceAtLeast(1f)
        val across = constraints.maxWidth - with(density) { TouchWidth.toPx() }
        // While it is dragged, where the finger has it; otherwise null.
        var held by remember { mutableStateOf<Offset?>(null) }
        val rest = Offset(if (place.start) 0f else across, top + travel * place.height)
        val resting by rememberUpdatedState(rest)
        val atStart = held?.let { it.x < across / 2 } ?: place.start
        val paused = language.say("En pausa", "Paused", "Em pausa")
        val playing = language.say("Sonando", "Playing", "Tocando")
        val move = language.say("Pasar al otro lado", "Move to the other side", "Passar para o outro lado")
        val name = language.say("Velita de Mi oratorio", "My oratory candle", "Velinha do Meu oratório")
        val action = language.say("Abrir los controles del sonido", "Open the sound controls", "Abrir os controles do som")
        Box(
            Modifier
                .offset { (held ?: rest).let { IntOffset(it.x.roundToInt(), it.y.roundToInt()) } }
                .size(TouchWidth, TouchHeight)
                .systemGestureExclusion()
                .pointerInput(across, top, travel) {
                    detectDragGestures(
                        onDragStart = { held = resting },
                        onDragCancel = { held = null },
                        onDragEnd = {
                            held?.let { OratoryAmbience.placeCandle(CandlePlace(it.x < across / 2, ((it.y - top) / travel).coerceIn(0f, 1f))) }
                            held = null
                        }
                    ) { change, delta ->
                        change.consume()
                        held = held?.let { Offset((it.x + delta.x).coerceIn(0f, across), (it.y + delta.y).coerceIn(top, top + travel)) }
                    }
                }
                .clickable(remember { MutableInteractionSource() }, null, onClickLabel = action, role = Role.Button, onClick = onOpen)
                .semantics {
                    contentDescription = name
                    stateDescription = if (sound.paused) paused else playing
                    customActions = listOf(CustomAccessibilityAction(move) {
                        OratoryAmbience.placeCandle(place.copy(start = !place.start)); true
                    })
                }
                .testTag("mini_candle"),
            contentAlignment = if (atStart) Alignment.CenterStart else Alignment.CenterEnd
        ) {
            val inset = ((design.spacing.gutter - CandleWidth) / 2).coerceAtLeast(2.dp)
            val outline = if (design.isDark) Color(0xFFB98A2E) else Color(0xFF8A6417)
            Canvas(Modifier.padding(horizontal = inset).size(CandleWidth, 44.dp)) {
                candle(outline, lit = sound.sounding, flicker = flicker.value)
            }
        }
    }
}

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
        Column(Modifier.padding(horizontal = design.spacing.gutter), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                listOf(sound.candle, sound.music).filter { it.active }.joinToString(" · ") { trackName(it.track, language) },
                style = styles.body, color = design.palette.textSecondary
            )
            AppPrimaryCapsule(
                label = if (sound.paused) language.say("Continuar", "Resume", "Continuar") else language.say("Pausar", "Pause", "Pausar"),
                icon = if (sound.paused) Icons.Outlined.PlayArrow else Icons.Outlined.Pause,
                onClick = { if (sound.paused) OratoryAmbience.resume() else OratoryAmbience.pause() },
                tag = "mini_candle_pause"
            )
            AppSecondaryCapsule(
                label = language.say("Apagar el sonido", "Turn off the sound", "Desligar o som"),
                onClick = { onDismiss(); OratoryAmbience.off() }, fillWidth = true, tag = "mini_candle_off"
            )
            AppSecondaryCapsule(
                label = language.say("Abrir Mi oratorio", "Open My oratory", "Abrir Meu oratório"),
                onClick = { onDismiss(); openOratory(context, language) }, fillWidth = true, tag = "mini_candle_open"
            )
            AppToggleRow(
                title = language.say("Mostrar la velita", "Show the candle", "Mostrar a velinha"),
                subtitle = language.say(
                    "Sin ella, el sonido sigue. La recuperas en Mi oratorio, en Ambiente.",
                    "Without it, the sound goes on. Bring it back in My oratory, under Settings.",
                    "Sem ela, o som continua. Você a recupera em Meu oratório, em Ambiente."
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
