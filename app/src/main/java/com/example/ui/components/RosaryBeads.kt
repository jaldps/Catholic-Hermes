package com.example.ui.components

import android.content.Context
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.data.models.AppLanguage
import com.example.ui.theme.LocalAppDesign
import java.util.Random
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// ---------------------------------------------------------------------------------------------------------------------
// The person's own rosary: what its beads, crucifix, medal and chain are made of. The pieces are modelled and path-traced
// in `tools/oratory_scene/beads.py`, each in four lights: three by the candle's flame and one by day. The prayer's page,
// the whole-rosary map and candlelight all string the same pieces.
// ---------------------------------------------------------------------------------------------------------------------

/** A choice for one part of the rosary, with its name. */
internal interface RosaryPart {
    val es: String; val en: String; val pt: String
    fun label(language: AppLanguage) = when (language) { AppLanguage.EN -> en; AppLanguage.PT -> pt; else -> es }
}

internal enum class RosarySmall(override val es: String, override val en: String, override val pt: String) : RosaryPart {
    OLIVE("Olivo", "Olive wood", "Oliveira"), EBONY("Ébano", "Ebony", "Ébano"), PEARL("Perla blanca", "White pearl", "Pérola branca"),
    PEARLS("Perlas variadas", "Assorted pearls", "Pérolas variadas"), LAPIS("Lapislázuli", "Lapis lazuli", "Lápis-lazúli"), ROSE("Cuarzo rosa", "Rose quartz", "Quartzo rosa")
}

/** Long instead of round, and banded or worked in metal: the eye and the finger tell them from the small ones. */
internal enum class RosaryLarge(override val es: String, override val en: String, override val pt: String) : RosaryPart {
    FLUTED("Metal estriado", "Fluted metal", "Metal estriado"), FILIGREE("Filigrana", "Filigree", "Filigrana"), GEMS("Piedras preciosas", "Precious stones", "Pedras preciosas"),
    LAPIS("Lapislázuli", "Lapis lazuli", "Lápis-lazúli"), PEARL("Perla", "Pearl", "Pérola"), OLIVE("Olivo", "Olive wood", "Oliveira"), EBONY("Ébano", "Ebony", "Ébano")
}

internal enum class RosaryCross(override val es: String, override val en: String, override val pt: String) : RosaryPart {
    OLIVE("Olivo y latón", "Olive and brass", "Oliveira e latão"), EBONY("Ébano y plata", "Ebony and silver", "Ébano e prata"), RUBY("Oro y rubíes", "Gold and rubies", "Ouro e rubis")
}

internal enum class RosaryMedal(override val es: String, override val en: String, override val pt: String) : RosaryPart {
    PLAIN("Metal acuñado", "Struck metal", "Metal cunhado"), ENAMEL("Esmalte azul", "Blue enamel", "Esmalte azul")
}

internal enum class RosaryMetal(override val es: String, override val en: String, override val pt: String) : RosaryPart {
    GOLD("Dorado", "Gold", "Dourado"), SILVER("Plateado", "Silver", "Prateado")
}

@Immutable
internal data class RosaryLook(
    val small: RosarySmall = RosarySmall.OLIVE, val large: RosaryLarge = RosaryLarge.FLUTED, val cross: RosaryCross = RosaryCross.OLIVE,
    val medal: RosaryMedal = RosaryMedal.PLAIN, val metal: RosaryMetal = RosaryMetal.GOLD,
    /** The plain strand of drawn beads; by candlelight it is the olive one. */
    val drawn: Boolean = false
) {
    val stored get() = if (drawn) DRAWN else listOf(small, large, cross, medal, metal).joinToString(",") { it.name }

    companion object {
        private const val DRAWN = "DRAWN"
        val Default = RosaryLook()
        val Drawn = RosaryLook(drawn = true)

        /** Whatever is not understood is as it comes at first. */
        fun fromStored(value: String?): RosaryLook {
            if (value == DRAWN) return Drawn
            val parts = value.orEmpty().split(",")
            fun <T : Enum<T>> List<T>.at(i: Int, other: T) = firstOrNull { it.name == parts.getOrNull(i) } ?: other
            return RosaryLook(RosarySmall.entries.at(0, Default.small), RosaryLarge.entries.at(1, Default.large), RosaryCross.entries.at(2, Default.cross),
                RosaryMedal.entries.at(3, Default.medal), RosaryMetal.entries.at(4, Default.metal))
        }
    }
}

/** Whole rosaries to choose at once; any part of them can be changed afterwards. */
internal enum class RosaryPreset(override val es: String, override val en: String, override val pt: String, val look: RosaryLook) : RosaryPart {
    OLIVE("Olivo", "Olive wood", "Oliveira", RosaryLook.Default),
    JEWELS("Joyas", "Jewels", "Joias", RosaryLook(RosarySmall.PEARLS, RosaryLarge.GEMS, RosaryCross.RUBY, RosaryMedal.ENAMEL, RosaryMetal.GOLD)),
    EBONY("Ébano y plata", "Ebony and silver", "Ébano e prata", RosaryLook(RosarySmall.EBONY, RosaryLarge.FILIGREE, RosaryCross.EBONY, RosaryMedal.PLAIN, RosaryMetal.SILVER)),
    PEARL("Nácar", "Mother-of-pearl", "Madrepérola", RosaryLook(RosarySmall.PEARL, RosaryLarge.LAPIS, RosaryCross.EBONY, RosaryMedal.ENAMEL, RosaryMetal.SILVER)),
    LAPIS("Lapislázuli", "Lapis lazuli", "Lápis-lazúli", RosaryLook(RosarySmall.LAPIS, RosaryLarge.FILIGREE, RosaryCross.OLIVE, RosaryMedal.ENAMEL, RosaryMetal.GOLD)),
    DRAWN("Minimalista", "Minimalist", "Minimalista", RosaryLook.Drawn);

    companion object { fun of(look: RosaryLook) = entries.firstOrNull { it.look == look } }
}

/** One piece on the thread: its pictures, one over another, and how it sits. Lengths are the picture's units, 48 across. */
@Immutable
class BeadPiece internal constructor(
    val kind: BeadKind, val body: String, val cups: String? = null,
    /** A clear bead stained with the devotion's own colour, and the shine added over it. */
    val stain: Color? = null, val shine: String? = null, val size: Float = 1f,
    /** From the thread to the middle of what hangs from it, and to its foot. */
    val ring: Float = 0f, val drop: Float = 15f,
    /** Half of what it takes of the thread, and half of its height. */
    val reach: Float, val radius: Float,
    val link: String,
    /** Hangs from the thread just before this one, and is not prayed on: the medal that joins the first beads to the decades. */
    val before: BeadPiece? = null
) {
    val hangs get() = ring > 0f
    val pictures get() = listOfNotNull(body, cups, shine, link)
    /** As light as the page by day, or as dark as it by night: there it needs an edge to be seen. */
    internal val pale = !hangs && if (body == "clear" || body == "bigclear") (stain?.luminance() ?: 1f) > 0.55f else body in listOf("pearl1", "pearl5", "bigpearl")
    internal val deep = !hangs && if (body == "clear" || body == "bigclear") (stain?.luminance() ?: 1f) < 0.10f else body in listOf("ebony", "bigebony", "lapis", "biglapis", "pearl4")
}

private val Stones = listOf("diamond", "ruby", "emerald", "topaz", "amethyst")

/** The pieces for [kinds] made as [look] says; a bead that has a colour of its own in the devotion keeps it. */
internal fun rosaryPieces(kinds: List<BeadKind>, colors: List<Color?>, look: RosaryLook): List<BeadPiece> {
    val metal = if (look.metal == RosaryMetal.GOLD) "gold" else "silver"
    val link = "link$metal"
    val chance = Random(11)
    var lastPearl = 0
    var stones = 0
    val joined = kinds.size > 6 && kinds.first() == BeadKind.CRUCIFIX && kinds[1] == BeadKind.LARGE && kinds.last() == BeadKind.MEDAL
    val firstDecade = if (joined) kinds.indices.drop(2).firstOrNull { kinds[it] == BeadKind.LARGE } else null
    fun medal(back: Boolean, kind: BeadKind = BeadKind.MEDAL): BeadPiece {
        val name = when { look.medal == RosaryMedal.PLAIN -> "medal$metal"; metal == "gold" -> "medalblue"; else -> "medalsea" }
        return BeadPiece(kind, if (back) name + "back" else name, ring = 17.2f, drop = 32f, reach = 12f, radius = 15f, link = link)
    }
    return kinds.mapIndexed { i, kind ->
        val stain = colors.getOrNull(i)
        val join = if (i == firstDecade) medal(back = true) else null
        when (kind) {
            BeadKind.CRUCIFIX -> when (look.cross) {
                RosaryCross.OLIVE -> BeadPiece(kind, "crossolive", ring = 21f, drop = 40f, reach = 13.5f, radius = 20f, link = link)
                RosaryCross.EBONY -> BeadPiece(kind, "crosssilver", ring = 21f, drop = 40f, reach = 13.5f, radius = 20f, link = link)
                RosaryCross.RUBY -> BeadPiece(kind, "crossruby", ring = 21.6f, drop = 41f, reach = 13.5f, radius = 20f, link = link)
            }
            BeadKind.MEDAL -> medal(back = true)
            BeadKind.LARGE -> when {
                stain != null -> BeadPiece(kind, "bigclear", "bigcaps$metal", stain, "bigshine", reach = 18.2f, radius = 13f, link = link, before = join)
                look.large == RosaryLarge.GEMS && joined && i == 1 -> medal(back = false, kind = kind)
                look.large == RosaryLarge.GEMS -> BeadPiece(kind, Stones[stones++ % Stones.size], reach = 19.6f, radius = 12.6f, link = link, before = join)
                else -> BeadPiece(kind, when (look.large) {
                    RosaryLarge.EBONY -> "bigebony"; RosaryLarge.PEARL -> "bigpearl"; RosaryLarge.LAPIS -> "biglapis"; RosaryLarge.OLIVE -> "bigolive"
                    RosaryLarge.FILIGREE -> "filigree$metal"; else -> "fluted$metal"
                }, "bigcaps$metal".takeIf { look.large != RosaryLarge.FILIGREE && look.large != RosaryLarge.FLUTED }, reach = 18.2f, radius = 13f, link = link, before = join)
            }
            BeadKind.KNOT -> if (stain != null) BeadPiece(kind, "clear", stain = stain, shine = "shine", size = 0.46f, reach = 4.6f, radius = 5f, link = link)
                else BeadPiece(kind, "knot", reach = 4.6f, radius = 5f, link = link)
            BeadKind.SEPARATOR -> if (stain != null) BeadPiece(kind, "clear", "caps$metal", stain, "shine", 0.66f, reach = 8.4f, radius = 6.6f, link = link)
                else BeadPiece(kind, "spacer$metal", reach = 8.4f, radius = 6.6f, link = link)
            BeadKind.SMALL -> if (stain != null) BeadPiece(kind, "clear", "caps$metal", stain, "shine", reach = 11.8f, radius = 10f, link = link)
                else BeadPiece(kind, when (look.small) {
                    RosarySmall.EBONY -> "ebony"; RosarySmall.PEARL -> "pearl1"; RosarySmall.LAPIS -> "lapis"; RosarySmall.ROSE -> "rose"; RosarySmall.OLIVE -> "olive"
                    // Never two alike together.
                    RosarySmall.PEARLS -> { lastPearl = (lastPearl + chance.nextInt(4)) % 5 + 1; "pearl$lastPearl" }
                }, "caps$metal", reach = 11.8f, radius = 10f, link = link)
        }
    }
}

/** Where each piece is on the thread, in units from the first, and the medals that hang between two of them. */
internal class BeadThread(val pieces: List<BeadPiece>, private val gap: Float = 9f) {
    val along = FloatArray(pieces.size).also {
        for (i in 1..it.lastIndex) it[i] = it[i - 1] + pieces[i - 1].reach + gap + (pieces[i].before?.let { b -> 2 * b.reach + gap } ?: 0f) + pieces[i].reach
    }
    /** What hangs before the piece [i]. */
    fun joinAt(i: Int): Float? = pieces[i].before?.let { along[i] - pieces[i].reach - gap - it.reach }

    /** Every pair of links of the chain: the piece it leads to and its middle. What hangs has the chain up to its ring. */
    val links = buildList {
        fun span(to: Int, from: Float, end: Float) { val n = maxOf(1, ((end - from) / 11f).roundToInt()); for (k in 0 until n) add(to to from + (end - from) * (k + 0.5f) / n) }
        fun BeadPiece.edge() = if (hangs) 2.6f else reach
        for (i in 1..pieces.lastIndex) {
            val a = along[i - 1] + pieces[i - 1].edge(); val b = along[i] - pieces[i].edge()
            val join = joinAt(i)
            if (join == null) span(i, a, b) else { span(i, a, join - 2.6f); span(i, join + 2.6f, b) }
        }
    }
}

/** The pictures of the pieces, kept while they are in use and a while after. */
internal object BeadPictures {
    private val kept = object : LruCache<String, ImageBitmap>(40) {}
    fun peek(name: String): ImageBitmap? = kept.get(name)
    fun load(context: Context, name: String): ImageBitmap? = kept.get(name) ?: runCatching {
        context.assets.open("beads/$name.webp").use { BitmapFactory.decodeStream(it) }?.asImageBitmap()
    }.getOrNull()?.also { kept.put(name, it) }
}

/** The pictures [pieces] need, by name; empty until all of them are there. */
@Composable
internal fun rememberBeadPictures(pieces: List<BeadPiece>?): Map<String, ImageBitmap> {
    val context = LocalContext.current
    val names = remember(pieces) { pieces.orEmpty().flatMap { it.pictures + it.before?.pictures.orEmpty() }.distinct() }
    fun ready() = names.mapNotNull { n -> BeadPictures.peek(n)?.let { n to it } }.takeIf { it.size == names.size }?.toMap()
    val pictures by produceState(remember(names) { ready() ?: emptyMap() }, names) {
        value = ready() ?: withContext(Dispatchers.IO) { names.mapNotNull { n -> BeadPictures.load(context, n)?.let { n to it } }.toMap() }
    }
    return pictures
}

/** The light a piece is seen in: a column of its picture. */
internal const val BY_DAY = 3

/**
 * One picture of a piece at [at], where the thread passes. [turn] is about that point, so what hangs swings from its ring;
 * [unit] is one of the picture's units, in pixels.
 */
internal fun DrawScope.drawBeadPicture(sheet: ImageBitmap?, light: Int, at: Offset, unit: Float, turn: Float = 0f, ring: Float = 0f, mirrored: Boolean = false,
    alpha: Float = 1f, filter: ColorFilter? = null, add: Boolean = false) {
    if (sheet == null || alpha <= 0.01f) return
    val cell = sheet.width / 4
    val wide = (48f * unit).roundToInt()
    withTransform({
        translate(at.x, at.y)
        rotate(turn, Offset.Zero)
        if (mirrored) scale(-1f, 1f, Offset.Zero)
    }) {
        drawImage(sheet, IntOffset(light * cell, 0), IntSize(cell, cell), IntOffset(-wide / 2, (-24f * unit + ring * unit).roundToInt()), IntSize(wide, wide),
            alpha = alpha, colorFilter = filter, blendMode = if (add) BlendMode.Plus else BlendMode.SrcOver, filterQuality = FilterQuality.High)
    }
}

/** A piece by day, whole, with its soft shadow on the page. */
internal fun DrawScope.drawBeadByDay(pictures: Map<String, ImageBitmap>, piece: BeadPiece, at: Offset, unit: Float, turn: Float = 0f, alpha: Float = 1f,
    shadow: Float = 0.26f, mirrored: Boolean = false, centred: Boolean = false, rim: Color = Color.Unspecified) {
    val u = unit * piece.size
    val ring = if (centred) 0f else piece.ring
    val lie = if (centred && piece.hangs) at + Offset(0f, -unit * 2f) else at
    // What is flat throws its own shape; a bead, a soft round.
    if (shadow > 0f && piece.hangs) drawBeadPicture(pictures[piece.body], BY_DAY, lie + Offset(unit * 1.3f, unit * 2f), u, turn, ring, false, shadow * 1.1f * alpha, ColorFilter.tint(Color.Black))
    else if (shadow > 0f) {
        val centre = lie + Offset(unit * 1.4f, unit * 3.2f)
        val r = piece.radius * unit * 1.22f
        drawCircle(Brush.radialGradient(0f to Color.Black.copy(alpha = shadow * alpha), 0.62f to Color.Black.copy(alpha = shadow * 0.7f * alpha), 1f to Color.Transparent, center = centre, radius = r), r, centre)
    }
    fun picture(name: String, filter: ColorFilter? = null, add: Boolean = false) = drawBeadPicture(pictures[name], BY_DAY, lie, u, turn, ring, mirrored, alpha, filter, add)
    picture(piece.body, piece.stain?.let { ColorFilter.lighting(it, Color.Black) })
    piece.shine?.let { picture(it, add = true) }
    // The edge is firm in what is told and faint in what is to come, where the picture alone would not say it.
    if (rim != Color.Unspecified && (if (rim.luminance() < 0.5f) piece.pale else piece.deep)) withTransform({ translate(lie.x, lie.y); rotate(turn, Offset.Zero) }) {
        val half = Size((if (piece.kind == BeadKind.LARGE) 15.5f else 10f) * u, (if (piece.kind == BeadKind.LARGE) 12.2f else 9.8f) * u)
        drawOval(rim.copy(alpha = 0.62f * alpha * alpha), Offset(-half.width, -half.height), Size(half.width * 2, half.height * 2), style = Stroke(maxOf(1.1f * u, 0.8f * density)))
    }
    piece.cups?.let { picture(it) }
}

/** Told beads are whole; those to come wait, paler, and the large ones less so, to be seen coming. */
internal fun beadPresence(told: Float, inHand: Float, large: Boolean = false): Float { val least = if (large) 0.72f else 0.46f; return least + (1f - least) * maxOf(told, inHand) }

/** The ink of the edges, over the page. */
@Composable
internal fun beadRim() = LocalAppDesign.current.palette.textPrimary

@Composable
internal fun beadShadow() = if (LocalAppDesign.current.isDark) 0.42f else 0.24f
