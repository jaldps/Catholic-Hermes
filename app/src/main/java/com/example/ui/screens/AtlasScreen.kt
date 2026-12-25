package com.example.ui.screens

import androidx.compose.animation.core.animate
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.example.data.models.AppLanguage
import com.example.data.repository.AtlasMap
import com.example.data.repository.AtlasPlace
import com.example.data.repository.BibleAtlas
import com.example.data.repository.CatholicDataRepository
import com.example.data.repository.JourneyStop
import com.example.data.repository.PlaceCertainty
import com.example.ui.components.ContentLoadNotice
import com.example.ui.components.rememberIoContent
import com.example.ui.design.AppCard
import com.example.ui.design.AppDetailHeader
import com.example.ui.design.AppEmptyState
import com.example.ui.design.AppFilterChips
import com.example.ui.design.AppListRow
import com.example.ui.design.AppPrimaryCapsule
import com.example.ui.design.AppSearchField
import com.example.ui.design.AppSecondaryCapsule
import com.example.ui.design.AppSheet
import com.example.ui.design.AppGlassIconButton
import com.example.ui.design.AppListGroup
import com.example.ui.design.appIsLandscapePhone
import com.example.ui.design.appScreenInsets
import com.example.ui.design.lumenPress
import com.example.ui.design.statusBarHeight
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles
import java.text.Normalizer
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

private fun AppLanguage.pick(es: String, en: String, pt: String) = when (this) {
    AppLanguage.ES -> es
    AppLanguage.EN -> en
    AppLanguage.PT -> pt
}

private const val GOSPELS = 0
private const val PAUL = 1

/** The first place shown by each filter. */
private const val CANA = "a031bda"

/**
 * The places our Bibles name, on a map the reader can move, each with a passage and how sure its site is. Only the
 * journeys of Saint Paul carry a route. [selected] is the open place, then its journey and stop, so Back from the Bible returns to it.
 */
@Composable
internal fun AtlasScreen(
    selected: List<String>, repository: CatholicDataRepository, language: AppLanguage, onOpenBible: OpenStudyBible?, listing: Boolean, onRoute: (String) -> Unit
) {
    val context = LocalContext.current
    val content = rememberIoContent("bible_atlas") { BibleAtlas.read { context.assets.open(it) } }
    val atlas = content.data
    if (atlas == null) {
        LazyColumn(Modifier.fillMaxSize()) {
            item { AtlasHeader(language) }
            if (content.failed) item { ContentLoadNotice(language, true, content.retry) }
        }
        return
    }
    if (listing) AtlasIndex(atlas, language) { onRoute("${StudyTool.ATLAS}:${it.id}") }
    else AtlasMapPage(atlas, selected, repository, language, onOpenBible, onRoute)
}

@Composable
private fun AtlasHeader(language: AppLanguage) = AppDetailHeader(
    language.pick("Atlas bíblico", "Bible atlas", "Atlas bíblico"),
    meta = language.pick("Los lugares y sus pasajes", "The places and their passages", "Os lugares e as suas passagens")
)

@Composable
private fun AtlasMapPage(
    atlas: BibleAtlas, selected: List<String>, repository: CatholicDataRepository, language: AppLanguage, onOpenBible: OpenStudyBible?, onRoute: (String) -> Unit
) {
    val design = LocalAppDesign.current
    val gutter = Modifier.padding(horizontal = design.spacing.gutter)
    val opened = atlas.byId[selected.firstOrNull()]
    val from = selected.drop(1).mapNotNull { it.toIntOrNull() }.takeIf { it.size == 2 }
    // A place opened from the list may be outside the Gospels: then every place is shown.
    var filter by rememberSaveable { mutableIntStateOf(if (from != null) PAUL else if (opened == null || opened.gospel) GOSPELS else 2) }
    var journey by rememberSaveable { mutableIntStateOf(from?.get(0) ?: 0) }
    var stop by rememberSaveable { mutableIntStateOf(from?.get(1) ?: 0) }
    var placeId by rememberSaveable { mutableStateOf(opened?.id ?: CANA) }
    val route = atlas.journeys.getOrNull(journey)?.takeIf { filter == PAUL }
    val currentStop = route?.stops?.getOrNull(stop)
    val place = atlas.byId[currentStop?.place ?: placeId] ?: atlas.places.first()
    val shown = remember(filter, journey) {
        when (filter) {
            GOSPELS -> atlas.places.filter { it.gospel }
            PAUL -> route?.stops.orEmpty().mapNotNull { atlas.byId[it.place] }.distinct()
            else -> atlas.places
        }
    }
    fun select(next: AtlasPlace) {
        placeId = next.id
        val at = route?.stops?.indexOfFirst { it.place == next.id } ?: -1
        if (at >= 0) stop = at
    }
    val chips: @Composable () -> Unit = {
        AppFilterChips(
            listOf(
                language.pick("Evangelios", "Gospels", "Evangelhos"), language.pick("Viajes de Pablo", "Paul's journeys", "Viagens de Paulo"),
                language.pick("Todos", "All", "Todos")
            ),
            filter,
            {
                if (it == GOSPELS && atlas.byId[placeId]?.gospel != true) placeId = CANA
                filter = it; stop = 0
            },
            tagFor = { "atlas_filter_$it" }
        )
        if (filter == PAUL) AppFilterChips(
            listOf(
                language.pick("Primero", "First", "Primeira"), language.pick("Segundo", "Second", "Segunda"),
                language.pick("Tercero", "Third", "Terceira"), language.pick("A Roma", "To Rome", "A Roma")
            ),
            journey, { journey = it; stop = 0 }, tagFor = { "atlas_journey_$it" }
        )
    }
    val map: @Composable (Modifier) -> Unit = { modifier ->
        AtlasCanvas(atlas, shown, place, route?.lines.orEmpty(), "$filter:$journey", language, ::select, !appIsLandscapePhone(), modifier)
    }
    val card: @Composable (Modifier) -> Unit = { modifier ->
        val back = "${StudyTool.ATLAS}:${place.id}" + if (route != null) ":$journey:$stop" else ""
        PlaceCard(place, currentStop, route?.stops?.size ?: 0, stop, { stop = it }, back, repository, language, onOpenBible, modifier)
    }
    val search: @Composable (Modifier) -> Unit = { modifier ->
        AppListGroup(modifier) {
            AppListRow(
                language.pick("Buscar un lugar", "Find a place", "Procurar um lugar"),
                subtitle = language.pick("${atlas.places.size} lugares de la Biblia", "${atlas.places.size} places in the Bible", "${atlas.places.size} lugares da Bíblia"),
                leadingIcon = Icons.Outlined.Search, onClick = { onRoute(StudyTool.ATLAS_LIST) }, modifier = Modifier.testTag("atlas_search")
            )
        }
    }
    if (appIsLandscapePhone()) Row(Modifier.fillMaxSize().testTag("bible_atlas")) {
        map(Modifier.weight(0.52f).padding(start = design.spacing.gutter, top = statusBarHeight() + 12.dp, bottom = appScreenInsets().calculateBottomPadding() + 12.dp).fillMaxSize())
        LazyColumn(Modifier.weight(0.48f).testTag("atlas_page"), contentPadding = PaddingValues(bottom = appScreenInsets().calculateBottomPadding() + 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item(key = "head") { AtlasHeader(language) }
            item(key = "chips") { Column { chips() } }
            item(key = "place") { card(gutter) }
            item(key = "legend") { Legend(language, filter == PAUL, gutter) }
            item(key = "search") { search(Modifier) }
        }
    } else LazyColumn(
        Modifier.fillMaxSize().testTag("atlas_page"), contentPadding = PaddingValues(bottom = appScreenInsets().calculateBottomPadding() + 32.dp),
        verticalArrangement = Arrangement.spacedBy(design.spacing.cardGap)
    ) {
        item(key = "head") { AtlasHeader(language) }
        item(key = "chips") { Column { chips() } }
        item(key = "map") { map(gutter.fillMaxWidth().height(300.dp)) }
        item(key = "place") { card(gutter) }
        item(key = "legend") { Legend(language, filter == PAUL, gutter) }
        item(key = "search") { search(Modifier) }
    }
}

// ------------------------------------------------------------------ the map

private class MapInk(night: Boolean) {
    val sea = if (night) Color(0xFF0B2140) else Color(0xFFBFD3E3)
    val land = if (night) Color(0xFF263A55) else Color(0xFFEFE6CF)
    val shore = if (night) Color(0xFF6D8DB0) else Color(0xFF6B8CA8)
    val ink = if (night) Color(0xFFF7F1E1) else Color(0xFF10294F)
    val waterInk = if (night) Color(0xFFB9D0E8) else Color(0xFF2C5478)
    val route = if (night) Color(0xFFE6BC63) else Color(0xFF8A5A12)
    val gold = Color(0xFFDDA83A)
}

private fun outline(lines: List<FloatArray>, closed: Boolean, into: Path = Path()): Path = into.apply {
    lines.forEach { line ->
        for (i in line.indices step 2) {
            val y = AtlasMap.mercator(line[i + 1].toDouble())
            if (i == 0) moveTo(line[i], y) else lineTo(line[i], y)
        }
        if (closed) close()
    }
}

/** Seas and lakes that are places of the Bible already carry their own name; these only help to find one's bearings. */
private val Waters = listOf(
    Triple(18.5, 34.6, Triple("Mar Mediterráneo", "Mediterranean Sea", "Mar Mediterrâneo")), Triple(33.4, 32.5, Triple("Mar Mediterráneo", "Mediterranean Sea", "Mar Mediterrâneo")),
    Triple(35.0, 43.2, Triple("Mar Negro", "Black Sea", "Mar Negro")), Triple(25.1, 38.6, Triple("Mar Egeo", "Aegean Sea", "Mar Egeu")),
    Triple(50.8, 28.2, Triple("Golfo Pérsico", "Persian Gulf", "Golfo Pérsico"))
)

/**
 * Moves and zooms the map. Inside the page's list, one finger going up or down belongs to the list: the map takes it once
 * it goes sideways, and always takes two fingers.
 */
private suspend fun PointerInputScope.mapGestures(inList: Boolean, onMove: (Offset, Offset, Float) -> Unit) = awaitEachGesture {
    awaitFirstDown(requireUnconsumed = false)
    var walked = Offset.Zero
    var ours = false
    while (true) {
        val event = awaitPointerEvent()
        val down = event.changes.count { it.pressed }
        if (down == 0 || event.changes.any { it.isConsumed }) break
        val pan = event.calculatePan()
        if (!ours) {
            walked += pan
            ours = down > 1 || walked.getDistance() > viewConfiguration.touchSlop && (!inList || kotlin.math.abs(walked.x) > kotlin.math.abs(walked.y))
        }
        if (ours) {
            val zoom = event.calculateZoom()
            if (pan != Offset.Zero || zoom != 1f) onMove(event.calculateCentroid(useCurrent = false), pan, zoom)
            event.changes.forEach { if (it.positionChanged()) it.consume() }
        }
    }
}

@Composable
private fun AtlasCanvas(
    atlas: BibleAtlas, places: List<AtlasPlace>, selected: AtlasPlace, route: List<FloatArray>, frame: String, language: AppLanguage,
    onSelect: (AtlasPlace) -> Unit, inList: Boolean, modifier: Modifier
) {
    val design = LocalAppDesign.current
    val palette = design.palette
    val styles = LocalAppTextStyles.current
    val ink = remember(palette) { MapInk(palette.textPrimary.luminance() > 0.5f) }
    val land = remember(atlas) { outline(atlas.map.land + atlas.map.holes, true).apply { fillType = PathFillType.EvenOdd } }
    val lakes = remember(atlas) { outline(atlas.map.lakes, true) }
    val rivers = remember(atlas) { outline(atlas.map.rivers, false) }
    val way = remember(route) { outline(route, false) }
    val measurer = rememberTextMeasurer(256)
    val label = styles.footnote.copy(color = ink.ink, fontWeight = FontWeight.Medium)
    val region = styles.footnote.copy(color = ink.ink.copy(alpha = 0.85f), fontStyle = FontStyle.Italic)
    val water = styles.footnote.copy(color = ink.waterInk, fontStyle = FontStyle.Italic)
    val shape = RoundedCornerShape(18.dp)
    val summary = language.pick(
        "Mapa con ${places.size} lugares. Señalado: ${selected.name.es}.", "Map with ${places.size} places. Marked: ${selected.name.en}.",
        "Mapa com ${places.size} lugares. Marcado: ${selected.name.pt}."
    )
    BoxWithConstraints(modifier.clip(shape).background(ink.sea).border(1.dp, palette.separator, shape).testTag("atlas_map")) {
        val density = LocalDensity.current
        val w = with(density) { maxWidth.toPx() }
        val h = with(density) { maxHeight.toPx() }
        val dp = density.density
        // Pixels per degree. From the whole biblical world to a single valley.
        val least = min(w / 62f, h / 44f)
        val most = 1600f * dp
        var scale by rememberSaveable(frame, w, h) { mutableFloatStateOf(0f) }
        var cx by rememberSaveable(frame, w, h) { mutableFloatStateOf(0f) }
        var cy by rememberSaveable(frame, w, h) { mutableFloatStateOf(0f) }
        var framed by rememberSaveable(frame, w, h) { mutableStateOf(selected.id) }
        fun hold() { cx = cx.coerceIn(-9f, 68f); cy = cy.coerceIn(AtlasMap.mercator(46.0), AtlasMap.mercator(10.0)) }
        if (scale == 0f) {
            if (route.isNotEmpty()) {
                val xs = places.map { it.x }; val ys = places.map { it.y }
                // The whole journey fits beside the zoom buttons.
                val free = w - 62f * dp
                scale = min(free * 0.88f / (xs.max() - xs.min()), h * 0.72f / (ys.max() - ys.min())).coerceIn(least, most)
                cx = (xs.max() + xs.min()) / 2 + 31f * dp / scale; cy = (ys.max() + ys.min()) / 2
            } else {
                scale = (if (selected.certainty == PlaceCertainty.REGION) 60f else 260f) * dp
                cx = selected.x; cy = selected.y
            }
        }
        // A place chosen elsewhere comes into view, without changing how near the map is.
        LaunchedEffect(selected.id, frame) {
            if (framed == selected.id) return@LaunchedEffect
            framed = selected.id
            val sx = (selected.x - cx) * scale; val sy = (selected.y - cy) * scale
            if (kotlin.math.abs(sx) < w * 0.36f && kotlin.math.abs(sy) < h * 0.34f) return@LaunchedEffect
            val fx = cx; val fy = cy
            if (design.reduceMotion) { cx = selected.x; cy = selected.y } else animate(0f, 1f) { t, _ ->
                cx = fx + (selected.x - fx) * t; cy = fy + (selected.y - fy) * t
            }
        }
        val at = { p: AtlasPlace -> Offset(w / 2 + (p.x - cx) * scale, h / 2 + (p.y - cy) * scale) }

        // The marked place first, then the most named; whatever would touch one already placed waits for more zoom.
        data class Mark(val place: AtlasPlace, val centre: Offset, val text: TextLayoutResult?, val corner: Offset)
        val marks = remember(places, selected.id, scale, cx, cy, w, h, label, ink) {
            // The zoom buttons cover this corner.
            val taken = arrayListOf(Rect(w - 62f * dp, h - 118f * dp, w, h))
            val dots = ArrayList<Offset>()
            val result = ArrayList<Mark>()
            val gap = 4f * dp
            // With few places, a name also keeps away from the dots of the others, named or not.
            val all = if (places.size <= 60) places.map(at) else emptyList()
            for (p in listOf(selected) + places) {
                if (result.size >= 70) break
                if (p.id == selected.id && result.isNotEmpty()) continue
                val c = at(p)
                if (c.x < 0 || c.y < 0 || c.x > w || c.y > h) continue
                val dotless = (p.certainty == PlaceCertainty.REGION || p.water) && p.id != selected.id
                val r = if (p.id == selected.id) 11f * dp else 7f * dp
                if (!dotless && (dots.any { hypot(it.x - c.x, it.y - c.y) < r + 9f * dp } || taken.any { it.inflate(r * 0.7f).contains(c) })) continue
                val text = measurer.measure(p.name.get(language), if (p.water) water else if (p.certainty == PlaceCertainty.REGION) region else label, maxLines = 1)
                val tw = text.size.width.toFloat(); val th = text.size.height.toFloat()
                val spots = if (dotless) listOf(Offset(c.x - tw / 2, c.y - th / 2)) else listOf(
                    Offset(c.x + r + gap, c.y - th / 2), Offset(c.x - r - gap - tw, c.y - th / 2),
                    Offset(c.x - tw / 2, c.y + r), Offset(c.x - tw / 2, c.y - r - th)
                )
                val free = spots.filter { s ->
                    val box = Rect(s, Size(tw, th))
                    box.left >= gap && box.top >= gap && box.right <= w - gap && box.bottom <= h - gap && taken.none { it.overlaps(box.inflate(gap)) } &&
                        dots.none { box.inflate(6f * dp).contains(it) }
                }
                val corner = free.firstOrNull { s -> all.none { it != c && Rect(s, Size(tw, th)).inflate(12f * dp).contains(it) } } ?: free.firstOrNull()
                if (corner == null && dotless) continue
                if (!dotless) dots += c
                corner?.let { taken += Rect(it, Size(tw, th)) }
                result += Mark(p, c, text.takeIf { corner != null }, corner ?: Offset.Zero)
            }
            result
        }
        Canvas(
            Modifier.fillMaxSize()
                .semantics { contentDescription = summary }
                .pointerInput(frame, w, h, inList) {
                    mapGestures(inList) { centroid, pan, zoom ->
                        val next = (scale * zoom).coerceIn(least, most)
                        // The point under the fingers stays under them.
                        val gx = cx + (centroid.x - w / 2) / scale; val gy = cy + (centroid.y - h / 2) / scale
                        cx = gx - (centroid.x + pan.x - w / 2) / next; cy = gy - (centroid.y + pan.y - h / 2) / next
                        scale = next; hold()
                    }
                }
                .pointerInput(marks) {
                    detectTapGestures { tap ->
                        marks.minByOrNull { m ->
                            val box = m.text?.let { Rect(m.corner, Size(it.size.width.toFloat(), it.size.height.toFloat())) }
                            if (box?.contains(tap) == true) 0f else hypot(m.centre.x - tap.x, m.centre.y - tap.y)
                        }?.takeIf { m ->
                            hypot(m.centre.x - tap.x, m.centre.y - tap.y) < 28f * dp ||
                                m.text?.let { Rect(m.corner, Size(it.size.width.toFloat(), it.size.height.toFloat())).inflate(8f * dp).contains(tap) } == true
                        }?.let { onSelect(it.place) }
                    }
                }
        ) {
            withTransform({ translate(w / 2 - cx * scale, h / 2 - cy * scale); scale(scale, scale, Offset.Zero) }) {
                val hair = 1f * dp / scale
                drawPath(land, ink.land)
                drawPath(land, ink.shore, style = Stroke(hair, join = StrokeJoin.Round))
                drawPath(lakes, ink.sea)
                drawPath(lakes, ink.shore, style = Stroke(hair, join = StrokeJoin.Round))
                drawPath(rivers, ink.shore, style = Stroke(hair * 1.4f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                if (route.isNotEmpty()) drawPath(way, ink.route, style = Stroke(hair * 2.2f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
            Waters.forEach { (lon, lat, names) ->
                val c = Offset(w / 2 + (lon.toFloat() - cx) * scale, h / 2 + (AtlasMap.mercator(lat) - cy) * scale)
                if (scale > (if (lon == 33.4) 60f else 9f) * dp && scale < (if (lon == 33.4) 900f else 60f) * dp) {
                    val text = measurer.measure(language.pick(names.first, names.second, names.third), water, maxLines = 1)
                    val box = Rect(Offset(c.x - text.size.width / 2, c.y - text.size.height / 2), Size(text.size.width.toFloat(), text.size.height.toFloat()))
                    if (box.left > 0 && box.top > 0 && box.right < w && box.bottom < h && marks.none { m ->
                            m.text?.let { Rect(m.corner, Size(it.size.width.toFloat(), it.size.height.toFloat())).overlaps(box) } == true || box.inflate(8f * dp).contains(m.centre)
                        }) drawText(text, topLeft = box.topLeft)
                }
            }
            marks.asReversed().forEach { m ->
                if (m.place.id == selected.id) {
                    drawCircle(ink.land, 11f * dp, m.centre); drawCircle(ink.gold, 9f * dp, m.centre)
                    drawCircle(ink.ink, 9f * dp, m.centre, style = Stroke(1.5f * dp))
                } else if (m.place.certainty != PlaceCertainty.REGION && !m.place.water) drawMark(m.place.certainty, m.centre, ink, dp)
                m.text?.let {
                    // A halo keeps the name legible over coasts, rivers and routes.
                    if (!m.place.water) drawText(it, color = ink.land.copy(alpha = 0.9f), topLeft = m.corner, drawStyle = Stroke(3f * dp, join = StrokeJoin.Round))
                    // The style is named again: the paint of the halo is shared.
                    drawText(it, color = if (m.place.water) ink.waterInk else ink.ink, topLeft = m.corner, drawStyle = Fill)
                }
            }
        }
        Column(Modifier.align(Alignment.BottomEnd).padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            MapButton(Icons.Outlined.Add, language.pick("Acercar", "Zoom in", "Aproximar"), "atlas_zoom_in") { scale = min(scale * 1.7f, most) }
            MapButton(Icons.Outlined.Remove, language.pick("Alejar", "Zoom out", "Afastar"), "atlas_zoom_out") { scale = max(scale / 1.7f, least); hold() }
        }
    }
}

/** Filled where the site is known, a ring where it is probable, a dotted ring where it is disputed. */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawMark(certainty: PlaceCertainty, centre: Offset, ink: MapInk, dp: Float) {
    drawCircle(ink.land, 7f * dp, centre)
    when (certainty) {
        PlaceCertainty.SURE -> drawCircle(ink.ink, 5f * dp, centre)
        PlaceCertainty.LIKELY -> drawCircle(ink.ink, 4.2f * dp, centre, style = Stroke(2.4f * dp))
        else -> drawCircle(ink.ink, 4.6f * dp, centre, style = Stroke(1.6f * dp, pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.4f * dp, 2.4f * dp))))
    }
}

@Composable
private fun MapButton(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, tag: String, onClick: () -> Unit) {
    val palette = LocalAppDesign.current.palette
    val ink = remember(palette) { MapInk(palette.textPrimary.luminance() > 0.5f) }
    Box(
        Modifier.size(48.dp).lumenPress(onClick, 0.94f, Role.Button, shape = CircleShape).clip(CircleShape).background(ink.land)
            .border(1.dp, ink.shore, CircleShape).semantics { contentDescription = label }.testTag(tag),
        contentAlignment = Alignment.Center
    ) { Icon(icon, null, tint = ink.ink) }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Legend(language: AppLanguage, route: Boolean, modifier: Modifier) {
    val palette = LocalAppDesign.current.palette
    val styles = LocalAppTextStyles.current
    val ink = remember(palette) { MapInk(palette.textPrimary.luminance() > 0.5f) }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(PlaceCertainty.SURE, PlaceCertainty.LIKELY, PlaceCertainty.UNSURE).forEach { c ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val dp = LocalDensity.current.density
                    Canvas(Modifier.size(16.dp).clearAndSetSemantics { }) { drawMark(c, center, ink, dp) }
                    Text(when (c) {
                        PlaceCertainty.SURE -> language.pick("Conocida", "Known", "Conhecida")
                        PlaceCertainty.LIKELY -> language.pick("Probable", "Probable", "Provável")
                        else -> language.pick("Discutida", "Disputed", "Discutida")
                    }, style = styles.footnote, color = palette.textSecondary)
                }
            }
        }
        if (route) Text(
            language.pick("La línea es aproximada: los Hechos dicen adónde fue Pablo, no siempre por dónde.", "The line is approximate: Acts says where Paul went, not always by which road.",
                "A linha é aproximada: os Atos dizem aonde Paulo foi, nem sempre por onde."),
            style = styles.footnote, color = palette.textSecondary
        )
        Text(language.pick("Datos: Christian Pure y OpenBible.info (CC BY 4.0)", "Data: Christian Pure and OpenBible.info (CC BY 4.0)", "Dados: Christian Pure e OpenBible.info (CC BY 4.0)"),
            style = styles.footnote, color = palette.textSecondary)
    }
}

// ------------------------------------------------------------------ the place

internal fun certaintyLine(place: AtlasPlace, language: AppLanguage): String {
    val word = when (place.certainty) {
        PlaceCertainty.SURE -> language.pick("Ubicación conocida", "Known location", "Localização conhecida")
        PlaceCertainty.LIKELY -> language.pick("Ubicación probable", "Probable location", "Localização provável")
        PlaceCertainty.UNSURE -> language.pick("Ubicación discutida", "Disputed location", "Localização discutida")
        PlaceCertainty.REGION -> language.pick("Región, señalada de forma aproximada", "Region, marked approximately", "Região, marcada de forma aproximada")
    }
    return place.site?.let { "$word: ${it.get(language)}" } ?: word
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlaceCard(
    place: AtlasPlace, stop: JourneyStop?, stops: Int, index: Int, onStop: (Int) -> Unit, back: String, repository: CatholicDataRepository, language: AppLanguage,
    onOpenBible: OpenStudyBible?, modifier: Modifier
) {
    val styles = LocalAppTextStyles.current
    val palette = LocalAppDesign.current.palette
    val edition = repository.resolvedEditionId(language = language)
    val verse = stop?.verse ?: place.verses[place.key]
    val passage = rememberIoContent("atlas:$edition:$language:$verse") {
        // A few editions join verses or leave one out: then the next passage of the place.
        (listOf(verse) + if (stop == null) place.verses else emptyList()).firstNotNullOfOrNull { v ->
            repository.chosenPassage(AtlasPlace.passage(v).refIn(edition), language, edition)?.takeIf { it.text.isNotBlank() }
        }
    }
    var more by rememberSaveable(place.id) { mutableStateOf(false) }
    AppCard(modifier.fillMaxWidth().testTag("atlas_place")) {
        if (stop != null) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                language.pick("Escala ${index + 1} de $stops", "Stop ${index + 1} of $stops", "Escala ${index + 1} de $stops"),
                style = styles.subhead, color = palette.textSecondary, modifier = Modifier.weight(1f)
            )
            if (index > 0) AppGlassIconButton(Icons.AutoMirrored.Outlined.KeyboardArrowLeft, language.pick("Escala anterior", "Previous stop", "Escala anterior"), { onStop(index - 1) }, tag = "atlas_previous")
            if (index < stops - 1) AppGlassIconButton(Icons.AutoMirrored.Outlined.KeyboardArrowRight, language.pick("Siguiente escala", "Next stop", "Próxima escala"), { onStop(index + 1) }, tag = "atlas_next")
        }
        Text(place.name.get(language), style = styles.title2, color = palette.textPrimary, modifier = Modifier.semantics { heading(); liveRegion = LiveRegionMode.Polite })
        Text(certaintyLine(place, language), style = styles.footnote, color = palette.textSecondary, modifier = Modifier.padding(top = 2.dp))
        place.otherName(language)?.let {
            val bible = repository.bibleEditionName("bundled-${language.code}", language)
            Text(language.pick("En la $bible: $it", "In the $bible: $it", "Na $bible: $it"), style = styles.footnote, color = palette.textSecondary)
        }
        if (place.other.isNotEmpty()) Text(
            language.pick("También se propone: ", "Also proposed: ", "Também se propõe: ") + place.other.joinToString(", ") { it.get(language) },
            style = styles.footnote, color = palette.textSecondary
        )
        if (stop?.reading == true) Text(
            language.pick("El texto no nombra este lugar; es la lectura más común.", "The text does not name this place; it is the usual reading.", "O texto não nomeia este lugar; é a leitura mais comum."),
            style = styles.footnote, color = palette.textSecondary
        )
        val found = passage.data
        if (found != null) {
            Text(found.text, style = styles.reading, color = palette.textPrimary, modifier = Modifier.padding(top = 10.dp))
            Text(rangeDash(found.label), style = styles.footnote, color = palette.textSecondary, modifier = Modifier.padding(top = 4.dp))
        }
        FlowRow(Modifier.padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (found != null && onOpenBible != null) AppPrimaryCapsule(
                language.pick("Leer el pasaje", "Read the passage", "Ler a passagem"), { onOpenBible(found.bookId, found.chapter, found.verse, back) }, fillWidth = false, tag = "atlas_read"
            )
            if (stop == null && place.verses.size > 1) AppSecondaryCapsule(language.pick("Más pasajes", "More passages", "Mais passagens"), { more = true }, tag = "atlas_more")
        }
    }
    if (more) AppSheet({ more = false }, title = place.name.get(language), tag = "atlas_passages") {
        if (place.total > place.verses.size) Text(
            language.pick("${place.verses.size} de los ${place.total} versículos que lo nombran", "${place.verses.size} of the ${place.total} verses that name it",
                "${place.verses.size} dos ${place.total} versículos que o nomeiam"),
            style = styles.footnote, color = palette.textSecondary, modifier = Modifier.padding(horizontal = LocalAppDesign.current.spacing.gutter)
        )
        val texts = rememberIoContent("atlas_all:$edition:$language:${place.id}") {
            place.verses.mapNotNull { repository.chosenPassage(AtlasPlace.passage(it).refIn(edition), language, edition) }.filter { it.text.isNotBlank() }
        }
        texts.data?.forEachIndexed { i, p ->
            AppListRow(p.label, subtitle = p.text, onClick = onOpenBible?.let { go -> { more = false; go(p.bookId, p.chapter, p.verse, back) } }, modifier = Modifier.testTag("atlas_passage_$i"))
        }
    }
}

// ------------------------------------------------------------------ the list

private fun plain(text: String) = Normalizer.normalize(text.lowercase(), Normalizer.Form.NFD).replace(Regex("[^a-z0-9 ]"), "")

@Composable
private fun AtlasIndex(atlas: BibleAtlas, language: AppLanguage, onOpen: (AtlasPlace) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    val sorted = remember(atlas, language) { atlas.places.sortedBy { plain(it.name.get(language)) } }
    val keys = remember(atlas) {
        atlas.places.associate { p -> p.id to plain((listOf(p.name.es, p.name.en, p.name.pt) + p.also.values + listOfNotNull(p.site?.get(language))).joinToString(" ")) }
    }
    val wanted = plain(query).trim()
    val found = remember(wanted, sorted) {
        if (wanted.isEmpty()) sorted else sorted.filter { wanted in keys.getValue(it.id) }.sortedByDescending { plain(it.name.get(language)).startsWith(wanted) }
    }
    LazyColumn(Modifier.fillMaxSize().testTag("atlas_index"), contentPadding = PaddingValues(bottom = appScreenInsets().calculateBottomPadding() + 32.dp)) {
        item(key = "head") {
            AppDetailHeader(
                language.pick("Lugares de la Biblia", "Places in the Bible", "Lugares da Bíblia"),
                meta = language.pick("${atlas.places.size} lugares", "${atlas.places.size} places", "${atlas.places.size} lugares")
            )
        }
        item(key = "field") {
            AppSearchField(query, { query = it }, language.pick("Buscar un lugar", "Find a place", "Procurar um lugar"), Modifier.padding(bottom = 8.dp).testTag("atlas_query"))
        }
        if (found.isEmpty()) item(key = "none") {
            AppEmptyState(language.pick("Ningún lugar con ese nombre", "No place with that name", "Nenhum lugar com esse nome"),
                language.pick("Prueba con otra forma, como Betel o Bethel.", "Try another spelling, such as Bethel or Betel.", "Tente outra forma, como Betel ou Bethel."))
        }
        items(found, key = { it.id }) { p -> AppListRow(p.name.get(language), subtitle = certaintyLine(p, language), onClick = { onOpen(p) }, modifier = Modifier.testTag("atlas_row_${p.id}")) }
    }
}
