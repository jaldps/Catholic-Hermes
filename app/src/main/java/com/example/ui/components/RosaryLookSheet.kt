package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.models.AppLanguage
import com.example.ui.design.AppSheet
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles
import com.example.ui.design.appIsLandscapePhone
import com.example.ui.design.appTextScale
import com.example.ui.design.lumenPress

/** «Mi rosario»: whole rosaries to take as they are, and each part to one's own liking. */
@Composable
internal fun RosaryLookSheet(language: AppLanguage, look: RosaryLook, onLook: (RosaryLook) -> Unit, onDismiss: () -> Unit) {
    val design = LocalAppDesign.current
    val p = design.palette
    val gutter = design.spacing.gutter
    // Changing a part of the simple strand begins from the olive one.
    val own = if (look.drawn) RosaryLook.Default else look
    AppSheet(onDismiss = onDismiss, title = language.say("Mi rosario", "My rosary", "Meu terço"), tag = "rosary_look_sheet", wide = true,
        // What is being made stays in view while its parts are chosen.
        pinned = { LookPreview(look, if (appIsLandscapePhone()) Modifier.padding(start = gutter) else Modifier.padding(horizontal = gutter)) }) {
        Part(language.say("Rosarios", "Rosaries", "Terços"), RosaryPreset.entries, RosaryPreset.of(look), language, 116, { onLook(it.look) }, "rosary_preset") { preset ->
            if (preset.look.drawn) null else rosaryPieces(listOf(BeadKind.SMALL, BeadKind.LARGE, BeadKind.SMALL), emptyList(), preset.look)
        }
        fun one(kind: BeadKind, like: RosaryLook) = rosaryPieces(listOf(kind), emptyList(), like)
        Part(language.say("Cuentas pequeñas", "Small beads", "Contas pequenas"), RosarySmall.entries, own.small.takeUnless { look.drawn }, language, 88, { onLook(own.copy(small = it)) }, "rosary_small") {
            if (it == RosarySmall.PEARLS) rosaryPieces(List(3) { BeadKind.SMALL }, emptyList(), own.copy(small = it)) else one(BeadKind.SMALL, own.copy(small = it))
        }
        Part(language.say("Cuentas grandes", "Large beads", "Contas grandes"), RosaryLarge.entries, own.large.takeUnless { look.drawn }, language, 88, { onLook(own.copy(large = it)) }, "rosary_large") {
            if (it == RosaryLarge.GEMS) rosaryPieces(List(3) { BeadKind.LARGE }, emptyList(), own.copy(large = it)) else one(BeadKind.LARGE, own.copy(large = it))
        }
        Part(language.say("Crucifijo", "Crucifix", "Crucifixo"), RosaryCross.entries, own.cross.takeUnless { look.drawn }, language, 104, { onLook(own.copy(cross = it)) }, "rosary_cross") { one(BeadKind.CRUCIFIX, own.copy(cross = it)) }
        Part(language.say("Medalla Milagrosa", "Miraculous Medal", "Medalha Milagrosa"), RosaryMedal.entries, own.medal.takeUnless { look.drawn }, language, 104, { onLook(own.copy(medal = it)) }, "rosary_medal") { one(BeadKind.MEDAL, own.copy(medal = it)) }
        Part(language.say("Metal y cadena", "Metal and chain", "Metal e corrente"), RosaryMetal.entries, own.metal.takeUnless { look.drawn }, language, 104, { onLook(own.copy(metal = it)) }, "rosary_metal") { one(BeadKind.SEPARATOR, own.copy(metal = it)) }
        Text(if (look.drawn) language.say("A la luz de la vela, el minimalista se ve de olivo.", "By candlelight, the minimalist rosary is of olive wood.", "À luz da vela, o minimalista aparece em oliveira.")
            else language.say("Se ve igual en la página y a la luz de la vela. Las coronillas con colores propios conservan los suyos.",
                "It looks the same on the page and by candlelight. Chaplets with their own colours keep them.",
                "Aparece igual na página e à luz da vela. Os terços com cores próprias mantêm as suas."),
            style = LocalAppTextStyles.current.footnote, color = p.textSecondary, modifier = Modifier.padding(horizontal = gutter).padding(top = 16.dp, bottom = 12.dp))
    }
}

/** The rosary's beginning and its large beads, as they are to be. */
@Composable
private fun LookPreview(look: RosaryLook, modifier: Modifier) {
    val rows = remember(look) {
        val kinds = listOf(BeadKind.CRUCIFIX, BeadKind.LARGE) + List(3) { BeadKind.SMALL } + List(5) { listOf(BeadKind.LARGE, BeadKind.SMALL) }.flatten() + BeadKind.MEDAL
        val all = rosaryPieces(kinds, emptyList(), if (look.drawn) RosaryLook.Default else look)
        listOf(all.take(5) + all.last(), all.subList(5, 14).mapIndexed { i, piece -> if (i == 0) plain(piece) else piece })
    }
    val pictures = rememberBeadPictures(rows.flatten())
    val p = LocalAppDesign.current.palette
    val shadow = beadShadow()
    if (look.drawn) {
        BeadReel(listOf(BeadKind.CRUCIFIX, BeadKind.LARGE) + List(3) { BeadKind.SMALL } + BeadKind.LARGE + List(4) { BeadKind.SMALL }, 4, {},
            modifier.background(p.groupedSurface, RoundedCornerShape(20.dp)).padding(vertical = 34.dp).clearAndSetSemantics {}.testTag("rosary_look_preview"), height = 48.dp, flat = true, gestureHaptics = false)
        return
    }
    Canvas(modifier.fillMaxWidth().height(if (appIsLandscapePhone()) 140.dp else 132.dp).background(p.groupedSurface, RoundedCornerShape(20.dp)).clearAndSetSemantics {}.testTag("rosary_look_preview")) {
        rows.forEachIndexed { r, pieces ->
            val thread = BeadThread(pieces)
            val length = thread.along.last() + pieces.first().reach + pieces.last().reach
            val u = minOf((size.width - 32.dp.toPx()) / length, 1.25.dp.toPx())
            val start = (size.width - (thread.along.last()) * u) / 2
            val level = if (r == 0) 20.dp.toPx() else size.height - 32.dp.toPx()
            fun at(place: Float): Offset { val d = place / thread.along.last() * 2 - 1; return Offset(start + place * u, level + (1 - d * d) * 9.dp.toPx() * if (r == 0) 0.4f else 1f) }
            fun tilt(place: Float) = Math.toDegrees(kotlin.math.atan2((at(place + 1f).y - at(place - 1f).y).toDouble(), 2.0 * u)).toFloat()
            for ((i, place) in thread.links) drawBeadPicture(pictures[pieces[i].link], BY_DAY, at(place), u * 0.9f, tilt(place))
            pieces.forEachIndexed { i, piece -> drawBeadByDay(pictures, piece, at(thread.along[i]), u, if (piece.hangs) 0f else tilt(thread.along[i]), shadow = shadow, mirrored = !piece.hangs && i % 2 == 1) }
        }
    }
}

/** The same bead without the medal that hangs before it. */
private fun plain(piece: BeadPiece) = BeadPiece(piece.kind, piece.body, piece.cups, piece.stain, piece.shine, piece.size, piece.ring, piece.drop, piece.reach, piece.radius, piece.link)

@Composable
private fun <T> Part(title: String, options: List<T>, chosen: T?, language: AppLanguage, width: Int, onChoose: (T) -> Unit, tag: String, pieces: (T) -> List<BeadPiece>?) where T : Enum<T>, T : RosaryPart {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    Text(title, style = styles.headline, color = p.textPrimary, modifier = Modifier.padding(horizontal = design.spacing.gutter).padding(top = 20.dp, bottom = 10.dp).semantics { heading() })
    BoxWithConstraints(Modifier.fillMaxWidth()) {
    // As wide as the words need; and when not all of them fit, the next one shows by half, so it is known to be there.
    val gap = 10.dp
    val least = (width * appTextScale().coerceIn(1f, 2f)).dp
    val room = maxWidth - design.spacing.gutter
    val card = if ((least + gap) * options.size - gap <= room - design.spacing.gutter) least else {
        val whole = ((room - least * 0.4f) / (least + gap)).toInt().coerceAtLeast(1)
        ((room - gap * whole) / (whole + 0.42f)).coerceAtLeast(least * 0.9f)
    }
    // The chosen one is always whole in view, with a bit of the next: at the start, and when a whole rosary changes it.
    val index = options.indexOf(chosen)
    val gutter = design.spacing.gutter
    val first = gutter + (card + gap) * index
    val place = if (index < 0) 0.dp else (first + card + (if (index < options.lastIndex) card * 0.3f else gutter) - maxWidth).coerceIn(0.dp, first)
    val (from, to, left) = with(LocalDensity.current) { Triple(place.roundToPx(), first.roundToPx(), (first + card - maxWidth).roundToPx()) }
    val at = rememberScrollState(from)
    LaunchedEffect(index) {
        if (index >= 0 && at.value !in left..to) if (design.reduceMotion) at.scrollTo(from) else at.animateScrollTo(from)
    }
    Row(Modifier.horizontalScroll(at).padding(horizontal = design.spacing.gutter).height(IntrinsicSize.Max).selectableGroup(), horizontalArrangement = Arrangement.spacedBy(gap)) {
        for (option in options) {
            val on = option == chosen
            val shape = RoundedCornerShape(16.dp)
            val label = option.label(language)
            Column(Modifier.width(card).fillMaxHeight().heightIn(min = 96.dp).lumenPress({ onChoose(option) }, 0.96f, role = Role.RadioButton, shape = shape)
                .background(p.groupedSurface, shape).border(if (on) 2.dp else 1.dp, if (on) p.accent else p.hairline, shape)
                .semantics { selected = on; contentDescription = label }.testTag("${tag}_${option.name.lowercase()}").padding(horizontal = 4.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.fillMaxWidth().height(if (tag == "rosary_cross" || tag == "rosary_medal") 72.dp else 48.dp)) {
                    Swatch(remember(option, pieces(option)?.map { it.body to it.cups }) { pieces(option) })
                    if (on) Box(Modifier.align(Alignment.TopEnd).size(20.dp).background(p.accent, CircleShape), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Check, null, tint = p.canvas, modifier = Modifier.size(14.dp))
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(label, style = styles.footnote.copy(fontWeight = if (on) FontWeight.SemiBold else FontWeight.Medium), color = p.textPrimary, textAlign = TextAlign.Center,
                    modifier = Modifier.clearAndSetSemantics {})
            }
        }
    }
    }
}

/** A few pieces side by side, or the simple strand's own beads. */
@Composable
private fun Swatch(pieces: List<BeadPiece>?) {
    val pictures = rememberBeadPictures(pieces)
    val shadow = beadShadow()
    val inks = pearlInks()
    Canvas(Modifier.fillMaxWidth().fillMaxHeight()) {
        if (pieces == null) {
            for (x in listOf(-22f, 22f)) drawCircle(inks.toldFill, 6.dp.toPx(), center + Offset(x.dp.toPx(), 0f))
            drawLargeBead(center, 11.dp.toPx(), inks, null, 1f, 0f, 1f)
            return@Canvas
        }
        val one = pieces.singleOrNull()
        if (one != null) {
            val u = if (one.hangs) size.height / 46f else minOf(1.45.dp.toPx(), size.height / 32f)
            return@Canvas drawBeadByDay(pictures, one, center, u, shadow = shadow, centred = true)
        }
        // Close together, the middle one in front.
        val u = minOf(1.15.dp.toPx(), size.width / (pieces.sumOf { it.radius * 2.0 }.toFloat() + 10f))
        val total = pieces.sumOf { it.radius * 2.0 }.toFloat()
        var x = center.x - total * u / 2
        val spots = pieces.map { piece -> (x + piece.radius * u).also { x += piece.radius * 2 * u } }
        for (i in listOf(0, 2, 1).filter { it < pieces.size }) drawBeadByDay(pictures, pieces[i], Offset(spots[i], center.y), u, shadow = shadow)
    }
}
