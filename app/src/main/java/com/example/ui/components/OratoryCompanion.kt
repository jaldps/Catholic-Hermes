package com.example.ui.components

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.dismiss
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.withResumed
import com.example.data.audio.AmbienceState
import com.example.data.audio.OratoryAmbience
import com.example.data.audio.OratoryCompany
import com.example.data.models.AppLanguage
import com.example.data.prefs.OratoryCandleChoice
import com.example.ui.design.AppKitChip
import com.example.ui.design.AppLayer
import com.example.ui.design.AppSecondaryCapsule
import com.example.ui.design.AppSheet
import com.example.ui.design.BannerSky
import com.example.ui.design.HeaderGuest
import com.example.ui.design.LocalChrome
import com.example.ui.design.LocalPreferencesStore
import com.example.ui.design.appIsLandscapePhone
import com.example.ui.design.appSafeInsets
import com.example.ui.design.appWindowSize
import com.example.ui.design.candlelightPrayer
import com.example.ui.design.lumenPress
import com.example.ui.design.statusBarHeight
import com.example.ui.screens.openOratory
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flowOf

internal fun AppLanguage.say(es: String, en: String, pt: String) = when (this) {
    AppLanguage.ES -> es; AppLanguage.EN -> en; AppLanguage.PT -> pt
}

/** Whether the candle's card is open, and under what: the x of the candle in the banner, or null from the compact bar. */
@Stable
class OratoryCompanion internal constructor() {
    internal var open by mutableStateOf(false)
    internal var under by mutableStateOf<Dp?>(null)
}

@Composable
internal fun rememberOratoryCandleChoice(): OratoryCandleChoice {
    val store = LocalPreferencesStore.current
    val choice by remember(store) { store?.oratoryCandle ?: flowOf(OratoryCandleChoice()) }.collectAsState(OratoryCandleChoice())
    return choice
}

@Composable
fun rememberOratoryCompanion(): OratoryCompanion = remember { OratoryCompanion() }

/**
 * The candle of «Mi oratorio» that accompanies the person while its sound goes on, for the header to place; null when
 * there is no sound or the person has hidden it. The same candle they chose there, with the same flame.
 */
@Composable
fun rememberHeaderCandle(language: AppLanguage, companion: OratoryCompanion): HeaderGuest? {
    val sound by OratoryAmbience.state.collectAsState()
    val shown by OratoryAmbience.miniCandle.collectAsState()
    if (!shown || !(sound.active || companion.open)) return null
    return remember(language, companion) {
        HeaderGuest(
            banner = { sky -> BannerCandle(sky, language) { x -> companion.under = x; companion.open = true } },
            bar = { BarCandle(language) { companion.under = null; companion.open = true } },
            rail = { RailCandle(language) { companion.under = null; companion.open = true } }
        )
    }
}

@Composable
private fun Modifier.candleButton(language: AppLanguage, sound: AmbienceState, onOpen: () -> Unit): Modifier {
    val name = language.say("Vela de Mi oratorio", "My oratory candle", "Vela do Meu oratório")
    val action = language.say("Abrir los controles del sonido", "Open the sound controls", "Abrir os controles do som")
    val state = if (sound.sounding) language.say("Sonando", "Playing", "Tocando") else language.say("En pausa", "Paused", "Em pausa")
    return semantics { contentDescription = name; stateDescription = state; onClick(action, null) }
        .lumenPress(onOpen, 1f, shape = RoundedCornerShape(12.dp))
        .testTag("mini_candle")
}

/** The candle on the altar of the banner: its foot behind the gold wave, its light on the Virgin's face. */
@Composable
private fun BoxScope.BannerCandle(sky: BannerSky, language: AppLanguage, onOpen: (Dp) -> Unit) {
    val sound by OratoryAmbience.state.collectAsState()
    val choice = rememberOratoryCandleChoice()
    val covered = LocalChrome.current?.layers?.isNotEmpty() == true
    val candle = rememberOratoryCandle(choice.kind, choice.flame, lit = sound.sounding, still = choice.still || covered || LocalInspectionMode.current, sharp = false)
    val wax = candle.wax
    val free = (sky.end - sky.start).coerceAtLeast(40.dp)
    // As large as the sky allows, never so large that it rivals the Virgin.
    val unit = waxUnit(wax, free.value - 8f, 0.5f)
    val bodyMiddle = (wax.left + wax.right) / 2 * unit
    val centre = (sky.end - 34.dp - (wax.width * unit / 2).dp).coerceIn(sky.start + free / 2, maxOf(sky.start + free / 2, sky.start + 110.dp))
    val footX = centre - bodyMiddle.dp
    // A tall candle hides its foot behind the wave; a low one stands on it.
    val half = (wax.width * unit * 0.4f).dp
    val ground = if (wax.whole) minOf(sky.wave(centre - half), sky.wave(centre + half)) + 3.dp else sky.wave(centre) + 7.dp
    val footY = maxOf(100.dp - (176.dp - sky.height), ground - (wax.bottom * unit).dp)
    val virgin = sky.end + 52.dp
    Canvas(Modifier.matchParentSize()) {
        val foot = Offset(footX.toPx(), footY.toPx())
        val scale = unit.dp.toPx()
        with(candle) {
            glow(foot, scale, 150.dp.toPx(), 0.58f)
            // What reaches her face.
            glow(Offset(virgin.toPx(), foot.y - 12.dp.toPx()), scale, 84.dp.toPx(), 0.22f)
            candle(foot, scale)
        }
    }
    val touch = maxOf(56.dp, (wax.width * unit).dp)
    val top = (footY - (100 * unit).dp).coerceAtLeast(0.dp)
    Box(Modifier.offset(x = centre - touch / 2, y = top).size(touch, (sky.wave(centre) - top).coerceAtLeast(48.dp))
        .candleButton(language, sound) { onOpen(centre) })
}

/** With the banner scrolled away, the candle waits beside the title with its pause at hand. */
@Composable
private fun BarCandle(language: AppLanguage, onOpen: () -> Unit) {
    val sound by OratoryAmbience.state.collectAsState()
    val p = LocalAppDesign.current.palette
    Box(contentAlignment = Alignment.Center) {
        Box(Modifier.size(96.dp, 40.dp).background(p.accentMuted, CircleShape))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(48.dp).candleButton(language, sound, onOpen), contentAlignment = Alignment.Center) {
                SmallCandle(sound.sounding, Modifier.size(36.dp, 38.dp))
            }
            val label = if (sound.sounding) language.say("Pausar el sonido", "Pause the sound", "Pausar o som")
            else language.say("Continuar el sonido", "Resume the sound", "Continuar o som")
            Box(
                Modifier.size(48.dp).lumenPress({ toggleSound(sound) }, 0.92f, shape = CircleShape)
                    .semantics { contentDescription = label }.testTag("mini_candle_bar_pause"),
                contentAlignment = Alignment.Center
            ) {
                Icon(if (sound.sounding) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null, tint = p.textPrimary, modifier = Modifier.size(22.dp))
            }
        }
    }
}

@Composable
private fun RailCandle(language: AppLanguage, onOpen: () -> Unit) {
    val sound by OratoryAmbience.state.collectAsState()
    Box(Modifier.size(48.dp).candleButton(language, sound, onOpen), contentAlignment = Alignment.Center) {
        SmallCandle(sound.sounding, Modifier.size(44.dp))
    }
}

@Composable
private fun SmallCandle(lit: Boolean, modifier: Modifier) {
    val covered = LocalChrome.current?.layers?.isNotEmpty() == true
    val choice = rememberOratoryCandleChoice()
    val candle = rememberOratoryCandle(choice.kind, choice.flame, lit, still = choice.still || covered || LocalInspectionMode.current, sharp = false)
    Canvas(modifier.clip(RoundedCornerShape(10.dp)).graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }) {
        val unit = waxUnit(candle.wax, size.width * 0.72f, 0.2.dp.toPx())
        val middle = size.width / 2 - (candle.wax.left + candle.wax.right) / 2 * unit
        with(candle) { candle(Offset(middle, minOf(size.height - 4.dp.toPx() - unit * minOf(candle.wax.bottom, 60f), size.height * 0.62f)), unit) }
        // It goes on below its place: it fades, it is not cut.
        drawRect(Brush.verticalGradient(0.68f to Color.Black, 1f to Color.Transparent), blendMode = BlendMode.DstIn)
    }
}

private fun toggleSound(sound: AmbienceState) = if (sound.sounding) OratoryAmbience.pause() else OratoryAmbience.resume()

/** The candle's card, and the word when a sound could not be played. Goes inside the scaffold's content. */
@Composable
fun OratoryCompanionLayer(language: AppLanguage, companion: OratoryCompanion) {
    val failed by OratoryAmbience.failed.collectAsState()
    val context = LocalContext.current
    // The oratory tells it on its own page; its screen covers this one.
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(failed) {
        if (failed != null) lifecycle.withResumed {
            Toast.makeText(context, language.say("No se pudo reproducir el sonido.", "The sound could not be played.", "Não foi possível tocar o som."), Toast.LENGTH_LONG).show()
            OratoryAmbience.failureTold()
        }
    }
    if (!companion.open) return
    val close = { companion.open = false }
    val title = language.say("Sonido de Mi oratorio", "My oratory sound", "Som do Meu oratório")
    val window = appWindowSize()
    // Little height or very large text: the app's own sheet, which has the whole screen to unfold.
    if (appIsLandscapePhone() || window.height < 640.dp || LocalDensity.current.fontScale > 1.4f) {
        AppSheet(close, title = title, tag = "mini_candle_sheet") {
            OratoryControls(language, close, Modifier.padding(horizontal = LocalAppDesign.current.spacing.gutter))
        }
    } else AppLayer { OratoryCard(language, companion.under, title, close) }
}

@Composable
private fun OratoryCard(language: AppLanguage, under: Dp?, title: String, onDismiss: () -> Unit) {
    val design = LocalAppDesign.current
    val p = design.palette
    BackHandler { onDismiss() }
    var there by remember { mutableStateOf(design.reduceMotion) }
    LaunchedEffect(Unit) { there = true }
    val arrival by animateFloatAsState(if (there) 1f else 0f, if (design.reduceMotion) snap() else tween(design.motion.fastMillis), label = "candleCard")
    BoxWithConstraints(
        Modifier.fillMaxSize().pointerInput(Unit) { detectTapGestures { onDismiss() } }
            .testTag("mini_candle_sheet")
            .semantics { paneTitle = title; dismiss { onDismiss(); true } }
    ) {
        val cardWidth = minOf(maxWidth - 32.dp, 420.dp)
        val anchor = under ?: (maxWidth - 60.dp)
        val left = (anchor - cardWidth / 2).coerceIn(16.dp, maxWidth - 16.dp - cardWidth)
        val top = if (under != null) 166.dp else statusBarHeight() + 60.dp
        val outline = p.hairline
        Box(Modifier.offset(x = left, y = top).width(cardWidth).graphicsLayer {
            alpha = arrival
            val scale = 0.96f + 0.04f * arrival
            scaleX = scale; scaleY = scale
            transformOrigin = TransformOrigin(((anchor - left) / cardWidth).coerceIn(0f, 1f), 0f)
        }) {
            // The point that joins the card to the candle.
            Box(Modifier.offset(x = anchor - left - 9.dp, y = (-8).dp).size(18.dp).rotate(45f)
                .background(p.groupedSurface, RoundedCornerShape(3.dp)).border(1.dp, outline, RoundedCornerShape(3.dp)))
            Column(
                Modifier.fillMaxWidth()
                    .heightIn(max = this@BoxWithConstraints.maxHeight - top - appSafeInsets().bottom - 16.dp)
                    .shadow(18.dp, RoundedCornerShape(24.dp), ambientColor = Color(0x400C2848), spotColor = Color(0x590C2848))
                    .background(p.groupedSurface, RoundedCornerShape(24.dp)).border(1.dp, outline, RoundedCornerShape(24.dp))
                    .pointerInput(Unit) { detectTapGestures { } }
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 16.dp)
            ) { OratoryControls(language, onDismiss) }
        }
    }
}

private val MusicTracks = listOf("vidi", "sicut", "organ", "drone", "psalm", "incense", "harp", "cloister", "bells", "lamp")
/** In a major key, to pray in thanksgiving. */
private val ThanksTracks = listOf("thanks", "gladness", "morning")

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OratoryControls(language: AppLanguage, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    val p = LocalAppDesign.current.palette
    val styles = LocalAppTextStyles.current
    val context = LocalContext.current
    val sound by OratoryAmbience.state.collectAsState()
    val company by OratoryAmbience.company.collectAsState()
    val choice = rememberOratoryCandleChoice()
    val prayer = LocalChrome.current?.candlelightPrayer
    var choosing by rememberSaveable { mutableStateOf(false) }
    var minutes by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) { while (true) { minutes = (OratoryAmbience.timeLeft + 59_999) / 60_000; delay(5_000) } }
    Column(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f)) {
                val main = if (sound.music.active) sound.music else sound.candle
                Text(if (main.active) trackName(main.track, language) else language.say("En silencio", "In silence", "Em silêncio"),
                    style = styles.headline, color = p.textPrimary, modifier = Modifier.semantics { heading() })
                val more = listOfNotNull(
                    if (sound.music.active && sound.candle.active) trackName(sound.candle.track, language) else null,
                    if (sound.active && !sound.sounding) language.say("En pausa", "Paused", "Em pausa") else null,
                    if (minutes > 0) language.say("quedan $minutes min", "$minutes min left", "restam $minutes min") else null
                ).joinToString(" · ")
                if (more.isNotEmpty()) Text(more, style = styles.footnote, color = p.textSecondary)
            }
            val label = if (sound.sounding) language.say("Pausar", "Pause", "Pausar") else language.say("Continuar", "Resume", "Continuar")
            if (sound.active) Box(
                Modifier.size(48.dp).lumenPress({ toggleSound(sound) }, 0.94f, shape = CircleShape).background(p.action, CircleShape)
                    .semantics { contentDescription = label }.testTag("mini_candle_pause"),
                contentAlignment = Alignment.Center
            ) { Icon(if (sound.sounding) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null, tint = p.onAction, modifier = Modifier.size(26.dp)) }
        }
        LevelRow(Icons.Outlined.LocalFireDepartment, language.say("Vela", "Candle", "Vela"), if (sound.candle.active) sound.candle.volume else 0, "mini_candle_volume") {
            OratoryAmbience.setVolume("candle", it, choice.candleTrack)
        }
        LevelRow(Icons.Outlined.MusicNote, language.say("Música", "Music", "Música"), if (sound.music.active) sound.music.volume else 0, "mini_candle_music_volume") {
            OratoryAmbience.setVolume("music", it, choice.musicTrack)
        }
        if (choosing) Column(Modifier.padding(vertical = 4.dp).testTag("mini_candle_tracks")) {
            listOf(null to MusicTracks, language.say("Para dar gracias", "For giving thanks", "Para dar graças") to ThanksTracks).forEach { (name, tracks) ->
                if (name != null) Text(name, style = styles.footnote, color = p.textSecondary, modifier = Modifier.padding(top = 10.dp, bottom = 6.dp).semantics { heading() })
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    tracks.forEach { track ->
                        AppKitChip(trackName(track, language), selected = sound.music.active && sound.music.track == track, onClick = {
                            OratoryAmbience.set("music", com.example.data.audio.AmbienceChannel(track, sound.music.volume.takeIf { it > 0 } ?: 45, true))
                        }, modifier = Modifier.testTag("mini_candle_track_$track"))
                    }
                }
            }
        }
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            LinkText(if (choosing) language.say("Ocultar música", "Hide music", "Ocultar música") else language.say("Cambiar música", "Change music", "Mudar música"),
                "mini_candle_change") { choosing = !choosing }
            LinkText(language.say("Mi oratorio", "My oratory", "Meu oratório"), "mini_candle_open") { onDismiss(); openOratory(context, language) }
            LinkText(language.say("Apagar", "Turn off", "Apagar"), "mini_candle_off") { onDismiss(); OratoryAmbience.off() }
        }
        Box(Modifier.fillMaxWidth().padding(top = 4.dp).height(1.dp).background(p.separator))
        Text(language.say("Al rezar", "When praying", "Ao rezar"), style = styles.footnote, color = p.textSecondary,
            modifier = Modifier.padding(top = 12.dp, bottom = 6.dp).semantics { heading() })
        OratoryCompanyPicker(language, company) { chosen ->
            val changed = company != chosen
            OratoryAmbience.chooseCompany(chosen)
            // On a prayer the choice is seen at once.
            if (changed && chosen == OratoryCompany.CANDLELIGHT && prayer != null) { onDismiss(); prayer() }
        }
        if (company == OratoryCompany.CANDLELIGHT && prayer != null) AppSecondaryCapsule(
            label = candlelightLabel(language), onClick = { onDismiss(); prayer() }, fillWidth = true,
            modifier = Modifier.padding(top = 12.dp), tag = "mini_candle_candlelight"
        )
    }
}

internal fun candlelightLabel(language: AppLanguage) =
    language.say("Rezar a la luz de la vela", "Pray by candlelight", "Rezar à luz da vela")

/** The two ways the oratory accompanies a prayer, as radio rows with what each one does. */
@Composable
internal fun OratoryCompanyPicker(language: AppLanguage, chosen: OratoryCompany, onChoose: (OratoryCompany) -> Unit) {
    val p = LocalAppDesign.current.palette
    val styles = LocalAppTextStyles.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(
            Triple(OratoryCompany.HEADER, language.say("Vela en el encabezado", "Candle in the header", "Vela no cabeçalho"),
                language.say("La oración queda como siempre.", "The prayer stays as usual.", "A oração fica como sempre.")),
            Triple(OratoryCompany.CANDLELIGHT, language.say("A la luz de la vela", "By candlelight", "À luz da vela"),
                language.say("Pantalla en penumbra: la imagen, la vela y el texto.", "A darkened screen: the image, the candle and the text.", "Tela na penumbra: a imagem, a vela e o texto."))
        ).forEach { (company, name, note) ->
            val active = company == chosen
            val shape = RoundedCornerShape(16.dp)
            Row(
                Modifier.fillMaxWidth().heightIn(min = 56.dp)
                    .lumenPress({ onChoose(company) }, 0.98f, Role.RadioButton, shape = shape)
                    .background(if (active) p.accentMuted else Color.Transparent, shape)
                    .border(if (active) 1.5.dp else 1.dp, if (active) p.accent else p.hairline, shape)
                    .semantics { selected = active }.testTag("oratory_company_${company.name.lowercase()}")
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(name, style = styles.subhead.copy(fontWeight = FontWeight.SemiBold), color = p.textPrimary)
                    Text(note, style = styles.footnote, color = p.textSecondary)
                }
            }
        }
    }
}

@Composable
private fun LinkText(label: String, tag: String, onClick: () -> Unit) {
    val p = LocalAppDesign.current.palette
    Box(Modifier.heightIn(min = 48.dp).lumenPress(onClick, 0.97f, shape = RoundedCornerShape(8.dp)).testTag(tag), contentAlignment = Alignment.Center) {
        Text(label, style = LocalAppTextStyles.current.subhead.copy(fontWeight = FontWeight.SemiBold), color = p.accent)
    }
}

/** An icon, its name and a level from 0 to 100. */
@Composable
internal fun LevelRow(icon: ImageVector, label: String, level: Int, tag: String, narrow: Boolean = false, onLevel: (Int) -> Unit) {
    val p = LocalAppDesign.current.palette
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = p.textPrimary, modifier = Modifier.size(22.dp))
        // Room for the word at any text size; without it the icon speaks for itself.
        if (narrow) Spacer(Modifier.width(8.dp)) else Text(label, style = LocalAppTextStyles.current.subhead.copy(fontWeight = FontWeight.Medium), color = p.textPrimary, maxLines = 1,
            modifier = Modifier.padding(start = 12.dp).width(with(LocalDensity.current) { 72.dp * fontScale.coerceIn(1f, 1.6f) }).clearAndSetSemantics {})
        Slider(
            level / 100f, { onLevel((it * 100).roundToInt()) },
            Modifier.weight(1f).height(48.dp).semantics { contentDescription = label }.testTag(tag),
            colors = SliderDefaults.colors(thumbColor = p.action, activeTrackColor = p.action, inactiveTrackColor = p.separator)
        )
    }
}

internal fun trackName(track: String, language: AppLanguage): String = when (track) {
    "candle" -> language.say("Vela encendida", "Burning candle", "Vela acesa")
    "embers" -> language.say("Brasas suaves", "Soft embers", "Brasas suaves")
    "vidi" -> "Vidi aquam"
    "sicut" -> "Sicut cervus"
    "organ" -> language.say("Órgano sereno", "Serene organ", "Órgão sereno")
    "drone" -> language.say("Bordón contemplativo", "Contemplative drone", "Bordão contemplativo")
    "incense" -> language.say("Incienso", "Incense", "Incenso")
    "harp" -> language.say("El arpa del salmista", "The psalmist’s harp", "A harpa do salmista")
    "cloister" -> language.say("Claustro", "Cloister", "Claustro")
    "bells" -> language.say("Campanas lejanas", "Distant bells", "Sinos distantes")
    "lamp" -> language.say("La lámpara del Sagrario", "Sanctuary lamp", "A lâmpada do Sacrário")
    "thanks" -> language.say("Gracias, Señor", "Thank you, Lord", "Graças, Senhor")
    "gladness" -> language.say("Alegría serena", "Quiet joy", "Alegria serena")
    "morning" -> language.say("Cántico de la mañana", "Morning canticle", "Cântico da manhã")
    else -> language.say("Salmodia modal", "Modal psalmody", "Salmodia modal")
}
