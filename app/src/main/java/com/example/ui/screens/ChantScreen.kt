package com.example.ui.screens

import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.Lifecycle
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.audio.ChantMelodyPlayer
import com.example.data.models.AppLanguage
import com.example.data.repository.Chant
import com.example.data.repository.ChantBook
import com.example.data.repository.ChantUnit
import com.example.ui.components.ContentLoadNotice
import com.example.ui.components.rememberIoContent
import com.example.ui.design.AppBackHandler
import com.example.ui.design.AppCard
import com.example.ui.design.AppDetailHeader
import com.example.ui.design.AppFilterChips
import com.example.ui.design.AppListGroup
import com.example.ui.design.AppListRow
import com.example.ui.design.AppPrimaryCapsule
import com.example.ui.design.AppSecondaryCapsule
import com.example.ui.design.appScreenInsets
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles
import kotlin.math.max
import kotlin.math.min

private fun AppLanguage.pick(es: String, en: String, pt: String) = when (this) {
    AppLanguage.ES -> es
    AppLanguage.EN -> en
    AppLanguage.PT -> pt
}

/**
 * Gregorian chant: a list, and for each piece its square notation, a guide melody made by the app, the words read by the
 * voice of the app ([onRead], shown as active in [readingId]) and the translation under each stanza.
 */
@Composable
internal fun ChantScreen(language: AppLanguage, readingId: String?, onRead: (Chant) -> Unit, onStopReading: () -> Unit) {
    val context = LocalContext.current
    val content = rememberIoContent("chants") { ChantBook.read { context.assets.open(it) } }
    var open by rememberSaveable { mutableStateOf<String?>(null) }
    val design = LocalAppDesign.current
    val title = language.pick("Canto gregoriano", "Gregorian chant", "Canto gregoriano")
    val book = content.data
    val chant = book?.chants?.firstOrNull { it.id == open }
    if (book != null && chant != null) {
        AppBackHandler {
            if (readingId == chant.id) onStopReading()
            open = null
        }
        ChantPage(book, chant, language, readingId == chant.id, { onRead(chant) }, onStopReading)
        return
    }
    LazyColumn(Modifier.fillMaxSize().testTag("chant_list"), contentPadding = PaddingValues(bottom = appScreenInsets().calculateBottomPadding() + 32.dp)) {
        item(key = "head") {
            AppDetailHeader(title, meta = book?.let { language.pick("${it.chants.size} cantos con partitura", "${it.chants.size} chants with notation", "${it.chants.size} cantos com partitura") })
        }
        if (content.failed) item(key = "failed") { ContentLoadNotice(language, true, content.retry) }
        if (book != null) item(key = "rows") {
            AppListGroup {
                book.chants.forEach { c ->
                    AppListRow(c.title, subtitle = "${c.season.get(language)} · ${c.kind.get(language)}", onClick = { open = c.id }, modifier = Modifier.testTag("chant_${c.id}"))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChantPage(book: ChantBook, chant: Chant, language: AppLanguage, reading: Boolean, onRead: () -> Unit, onStopReading: () -> Unit) {
    val design = LocalAppDesign.current
    val palette = design.palette
    val styles = LocalAppTextStyles.current
    val gutter = Modifier.padding(horizontal = design.spacing.gutter)
    val context = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    val player = remember(chant.id) { ChantMelodyPlayer(context, scope) }
    // The melody has no notification to stop it from, so it ends when the app leaves the screen.
    val owner = LocalLifecycleOwner.current
    DisposableEffect(player, owner) {
        val observer = LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_STOP) player.stop() }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer); player.stop() }
    }
    val playing by player.playing.collectAsState()
    val active by player.active.collectAsState()
    var high by rememberSaveable { mutableStateOf(false) }
    val glyphs = remember(book) {
        book.glyphs.map { PathParser().parsePathString(it).toPath().apply { fillType = PathFillType.EvenOdd } }
    }
    LazyColumn(Modifier.fillMaxSize().testTag("chant_page"), contentPadding = PaddingValues(bottom = appScreenInsets().calculateBottomPadding() + 32.dp)) {
        item(key = "head") {
            AppDetailHeader(chant.title, meta = "${chant.season.get(language)} · ${language.pick("Modo", "Mode", "Modo")} ${roman(chant.mode)}")
        }
        item(key = "controls") {
            Column(Modifier.padding(bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FlowRow(gutter, horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppPrimaryCapsule(
                        if (playing != null) language.pick("Detener la melodía", "Stop the melody", "Parar a melodia") else language.pick("Escuchar la melodía", "Hear the melody", "Ouvir a melodia"),
                        { if (playing != null) player.stop() else { onStopReading(); player.play(chant, high) } }, fillWidth = false, tag = "chant_melody"
                    )
                    AppSecondaryCapsule(
                        if (reading) language.pick("Detener la lectura", "Stop reading", "Parar a leitura") else language.pick("Leer la letra", "Read the words", "Ler a letra"),
                        { if (reading) onStopReading() else { player.stop(); onRead() } }, tag = "chant_read"
                    )
                }
                AppFilterChips(
                    listOf(language.pick("Tono grave", "Low pitch", "Tom grave"), language.pick("Tono agudo", "High pitch", "Tom agudo")), if (high) 1 else 0,
                    { high = it == 1; if (playing != null) player.play(chant, high) }, tagFor = { "chant_pitch_$it" }
                )
                Text(
                    language.pick(
                        "La app toca la melodía con notas iguales, como guía para aprenderla. No es canto grabado.", "The app plays the melody in even notes, as a guide to learn it. It is not recorded singing.",
                        "O app toca a melodia com notas iguais, como guia para aprendê-la. Não é canto gravado."
                    ), style = styles.footnote, color = palette.textSecondary, modifier = gutter
                )
            }
        }
        itemsIndexed(chant.stanzas, key = { i, _ -> "stanza_$i" }) { i, stanza ->
            AppCard(gutter.fillMaxWidth().padding(bottom = design.spacing.cardGap).testTag("chant_stanza_$i")) {
                ChantScore(book, glyphs, chant.clef, stanza, active?.takeIf { it.first == i }?.second, chant.words(i), first = i == 0)
                Text(chant.translation[i].get(language), style = styles.reading, color = palette.textSecondary, modifier = Modifier.padding(top = 14.dp))
            }
        }
        item(key = "credit") {
            Text(
                language.pick(
                    "Melodía de la edición vaticana, sin signos rítmicos. Transcripción: GregoBase y Divinum Officium.", "Melody of the Vatican edition, without rhythmic signs. Transcription: GregoBase and Divinum Officium.",
                    "Melodia da edição vaticana, sem sinais rítmicos. Transcrição: GregoBase e Divinum Officium."
                ), style = styles.footnote, color = palette.textSecondary, modifier = gutter.padding(top = 4.dp)
            )
        }
    }
}

private fun roman(mode: Int) = listOf("I", "II", "III", "IV", "V", "VI", "VII", "VIII")[mode - 1]

// ------------------------------------------------------------------ the score

/** A syllable or bar placed on a line, in pixels from the line's left edge. */
private class Placed(val index: Int, val unit: ChantUnit, val text: TextLayoutResult?, val notesX: Float, val textX: Float) {
    fun moved(by: Float) = Placed(index, unit, text, notesX + by, textX + by)
}
private class ScoreLine(val items: List<Placed>, val next: Int?)

private val Vowels = "aeiouyáéíóúýæœǽAEIOUYÁÉÍÓÚÝÆŒǼ".toSet()

/** Where the first note stands over [text]: the middle of its vowel, as in the chant books. */
private fun vowelCentre(text: String, layout: TextLayoutResult): Float {
    var i = text.indexOfFirst { it in Vowels }
    if (i < 0) return layout.size.width / 2f
    // «qu» and the i of «ja», «ius» sound as consonants.
    if (text[i] in "uU" && i > 0 && text[i - 1] in "qQ" && i + 1 < text.length && text[i + 1] in Vowels) i++
    val box = layout.getBoundingBox(i)
    return (box.left + box.right) / 2
}

/** Breaks the stanza into lines between words, and spreads each full line to the right edge. */
private fun layoutLines(units: List<ChantUnit>, width: Float, start: Float, px: Float, measurer: TextMeasurer, style: TextStyle): List<ScoreLine> {
    val space = measurer.measure(" ", style).size.width * 1.4f
    val dash = measurer.measure("-", style).size.width * 1.25f
    val words = ArrayList<MutableList<Int>>()
    units.forEachIndexed { i, u ->
        val inside = i > 0 && (u.bar > 0 || units[i - 1].hyphen)
        if (inside && words.isNotEmpty()) words.last() += i else words += mutableListOf(i)
    }
    val texts = units.map { u -> if (u.text.isEmpty()) null else measurer.measure(u.text, style, maxLines = 1, softWrap = false) }
    val lines = ArrayList<ScoreLine>()
    var line = ArrayList<Placed>()
    var notesEnd = start; var textEnd = 0f
    fun place(i: Int): Placed {
        val u = units[i]
        val sameWord = i > 0 && units[i - 1].hyphen
        if (u.bar > 0) {
            val x = max(notesEnd, line.lastOrNull()?.let { notesEnd } ?: notesEnd) + 7f * px
            notesEnd = x + 7f * px
            return Placed(i, u, null, x, x)
        }
        val text = texts[i]
        val anchor = u.notes.firstOrNull()?.let { u.glyphs.firstOrNull()?.get(1) } ?: 0f
        val over = text?.let { vowelCentre(u.text, it) - anchor * px } ?: 0f
        val fromText = if (line.isEmpty()) max(0f, start - over).let { 0f } else textEnd + if (sameWord) 0f else space
        val fromNotes = notesEnd + if (line.isEmpty()) 0f else (if (sameWord) 5f else 8f) * px
        // notesX = textX + over
        var textX = max(fromText, fromNotes - over)
        // Syllables of a word touch, or stand apart by a whole hyphen; nothing in between.
        if (sameWord && line.isNotEmpty() && textX > textEnd + 0.5f) textX = max(textX, textEnd + dash)
        val notesX = textX + over
        notesEnd = notesX + u.width * px
        textEnd = textX + (text?.size?.width ?: 0)
        return Placed(i, u, text, notesX, textX)
    }
    fun close(next: Int?) {
        val used = max(notesEnd, textEnd)
        val spare = width - 13f * px - used
        // Only the gaps between words and around bars grow, so no word comes apart.
        val gaps = line.indices.count { it > 0 && !line[it - 1].unit.hyphen }
        val spread = if (next != null && gaps > 0 && spare > 0) min(spare / gaps, 22f * px) else 0f
        var moved = 0f
        lines += ScoreLine(line.mapIndexed { k, p -> if (k > 0 && !line[k - 1].unit.hyphen) moved += spread; p.moved(moved) }, next)
        line = ArrayList(); notesEnd = start; textEnd = 0f
    }
    words.forEach { word ->
        val before = Triple(ArrayList(line), notesEnd, textEnd)
        word.forEach { line += place(it) }
        if (max(notesEnd, textEnd) > width - 13f * px && before.first.isNotEmpty()) {
            line = before.first; notesEnd = before.second; textEnd = before.third
            close(word.first())
            word.forEach { line += place(it) }
        }
    }
    if (line.isNotEmpty()) close(null)
    return lines
}

@Composable
private fun ChantScore(book: ChantBook, glyphs: List<Path>, clef: String, units: List<ChantUnit>, active: Int?, words: String, first: Boolean) {
    val palette = LocalAppDesign.current.palette
    val styles = LocalAppTextStyles.current
    val style = styles.reading.copy(color = palette.textPrimary, textAlign = TextAlign.Start)
    val measurer = rememberTextMeasurer(512)
    val density = LocalDensity.current
    BoxWithConstraints(Modifier.fillMaxWidth().semantics(mergeDescendants = true) { contentDescription = words }) {
        val width = with(density) { maxWidth.toPx() }
        // The notes grow with the text, so that syllables and neumes keep their proportion.
        val px = density.density * 0.98f * density.fontScale.coerceIn(1f, 1.7f)
        val start = 17f * px
        val lines = remember(units, width, px, style) { layoutLines(units, width, start, px, measurer, style) }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            lines.forEach { line -> ScoreLineView(book, glyphs, clef, units, line, active, px, width, measurer, style) }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ScoreLineView(
    book: ChantBook, glyphs: List<Path>, clef: String, units: List<ChantUnit>, line: ScoreLine, active: Int?, px: Float, width: Float, measurer: TextMeasurer, style: TextStyle
) {
    val palette = LocalAppDesign.current.palette
    val density = LocalDensity.current
    val step = ChantBook.STEP
    val places = line.items.flatMap { p -> p.unit.notes.map { it[1] } }
    val textHeight = line.items.maxOfOrNull { it.text?.size?.height ?: 0 } ?: 0
    // Zero of the notation is one step under the lowest line; the top leaves room for the stems and the clef.
    val top = (max(9, (places.maxOrNull() ?: 7) + 1) * step + 2f) * px
    val lyrics = top + (if ((places.minOrNull() ?: 1) < 1) 7f else 1f) * px
    val height = lyrics + textHeight
    val sounding = active != null && line.items.any { it.index == active }
    val view = remember { BringIntoViewRequester() }
    LaunchedEffect(sounding) { if (sounding) view.bringIntoView() }
    val ink = palette.textPrimary
    val lineInk = palette.textPrimary.copy(alpha = 0.55f)
    val mark = palette.accent.copy(alpha = 0.28f)
    val hyphen = remember(style) { measurer.measure("-", style) }
    Canvas(Modifier.fillMaxWidth().height(with(density) { height.toDp() }).bringIntoViewRequester(view)) {
        fun y(units: Float) = top + units * px
        fun glyph(index: Int, x: Float, y: Float) = withTransform({ translate(x, y); scale(book.scale * px, book.scale * px, Offset.Zero) }) { drawPath(glyphs[index], ink) }
        line.items.firstOrNull { it.index == active }?.let { p ->
            val left = min(p.notesX, p.textX) - 3 * px
            val right = max(p.notesX + p.unit.width * px, p.textX + (p.text?.size?.width ?: 0)) + 3 * px
            drawRoundRect(mark, Offset(left, 0f), Size(right - left, size.height), CornerRadius(6 * px))
        }
        listOf(1, 3, 5, 7).forEach { drawRect(lineInk, Offset(0f, y(-it * step) - 0.4f * px), Size(width, 0.8f * px)) }
        glyph(book.names.indexOf(if (clef[0] == 'c') "DoClef" else "FaClef"), 2f * px, y(-(clef[1].digitToInt() * 2 - 1) * step))
        line.items.forEachIndexed { k, p ->
            if (p.unit.bar > 0) {
                val (from, to) = when (p.unit.bar) { 1 -> 8 to 6; 2 -> 8 to 6; 3 -> 6 to 2; else -> 7 to 1 }
                val w = 0.9f * px
                drawRect(ink, Offset(p.notesX, y(-from * step)), Size(w, (from - to) * step * px))
                if (p.unit.bar == 5) drawRect(ink, Offset(p.notesX + 3.2f * px, y(-from * step)), Size(w, (from - to) * step * px))
            }
            p.unit.strokes.forEach { (x, yy, w, h) -> drawRect(ink, Offset(p.notesX + x * px, y(yy)), Size(w * px, h * px)) }
            p.unit.glyphs.forEach { (g, x, yy) -> glyph(g.toInt(), p.notesX + x * px, y(yy)) }
            p.text?.let { text ->
                drawText(text, topLeft = Offset(p.textX, lyrics))
                val next = line.items.getOrNull(k + 1)
                if (p.unit.hyphen && next?.text != null) {
                    val gap = next.textX - (p.textX + text.size.width)
                    if (gap >= hyphen.size.width) drawText(hyphen, topLeft = Offset(p.textX + text.size.width + (gap - hyphen.size.width) / 2, lyrics))
                }
            }
        }
        // The custos: the first note of the next line.
        line.next?.let { n -> units.drop(n).firstOrNull { it.notes.isNotEmpty() } }?.let {
            glyph(book.names.indexOf("CustosShort"), width - 5f * px, y(-it.notes.first()[1] * step))
        }
    }
}
