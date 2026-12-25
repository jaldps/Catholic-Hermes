package com.example.ui.screens

import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.NestedScrollDispatcher
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import com.example.ui.design.statusBarHeight
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.data.models.AppLanguage
import com.example.data.repository.BibleTopic
import com.example.data.repository.CatholicDataRepository
import com.example.data.repository.ChosenPassage
import com.example.data.repository.PaintingGuide
import com.example.data.repository.StudyGuides
import com.example.data.models.RosaryMysteryType
import com.example.ui.components.ContentLoadNotice
import com.example.ui.components.rememberIoContent
import com.example.ui.design.AppBackHandler
import com.example.ui.design.AppCard
import com.example.ui.design.AppDetailHeader
import com.example.ui.design.AppFilterChips
import com.example.ui.design.AppGrid
import com.example.ui.design.AppImageCard
import com.example.ui.design.AppListGroup
import com.example.ui.design.AppListRow
import com.example.ui.design.AppPrimaryCapsule
import com.example.ui.design.AppSecondaryCapsule
import com.example.ui.design.AppSectionHeader
import com.example.ui.design.appIsLandscapePhone
import com.example.ui.design.appLargeText
import com.example.ui.design.appScreenInsets
import com.example.ui.design.rememberAssetBitmap
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles

private fun AppLanguage.pick(es: String, en: String, pt: String) = when (this) {
    AppLanguage.ES -> es
    AppLanguage.EN -> en
    AppLanguage.PT -> pt
}

/**
 * Where the reader is inside the study tools, as one string: "tool:topics", "tool:topics:hope:3", "tool:art:<id>:2".
 * It travels to the Bible reader and back in the place of a lesson id, so Back returns to the same passage or detail.
 */
internal object StudyTool {
    const val TOPICS = "tool:topics"
    const val ART = "tool:art"
    const val ATLAS = "tool:atlas"
    const val ATLAS_LIST = "tool:atlas:list"
    fun isTool(route: String?) = route != null && route.startsWith("tool:")
    fun parent(route: String): String? = route.split(':').let {
        // A place is a state of the map, not a page above it; only the list of places goes back to the map.
        if (it.size > 2 && (it[1] != "atlas" || route == ATLAS_LIST)) it.take(2).joinToString(":") else null
    }
}

internal typealias OpenStudyBible = (bookId: String, chapter: Int, verse: Int?, returnTo: String) -> Unit

@Composable
internal fun StudyToolScreen(
    route: String,
    repository: CatholicDataRepository,
    language: AppLanguage,
    onRoute: (String?) -> Unit,
    onOpenBible: OpenStudyBible?
) {
    val context = LocalContext.current
    val guides = remember(context) { StudyGuides { context.assets.open(it) } }
    val parts = route.split(':')
    AppBackHandler { onRoute(StudyTool.parent(route)) }
    if (parts[1] == "atlas") {
        AtlasScreen(parts.drop(2), repository, language, onOpenBible, listing = route == StudyTool.ATLAS_LIST, onRoute = onRoute)
        return
    }
    val list = rememberIoContent("study_guides") { guides.topics to guides.paintings }
    val (topics, paintings) = list.data ?: return
    val place = parts.getOrNull(3)?.toIntOrNull() ?: 0
    if (parts[1] == "topics") {
        val topic = topics.topics.firstOrNull { it.id == parts.getOrNull(2) }
        if (topic != null) TopicPassages(topic, place, repository, language, onOpenBible)
        else TopicIndex(topics.groups.map { g -> g.title.get(language) to topics.topics.filter { it.group == g.id } }, language) {
            onRoute("${StudyTool.TOPICS}:${it.id}")
        }
    } else {
        val painting = paintings.firstOrNull { it.id == parts.getOrNull(2) }
        if (painting != null) PaintingView(painting, place, repository, language, onOpenBible)
        else PaintingIndex(paintings, repository, language) { onRoute("${StudyTool.ART}:${it.id}") }
    }
}

@Composable
private fun bottomSpace() = PaddingValues(bottom = appScreenInsets().calculateBottomPadding() + 32.dp)

// ------------------------------------------------------------------ topics

@Composable
private fun TopicIndex(groups: List<Pair<String, List<BibleTopic>>>, language: AppLanguage, onOpen: (BibleTopic) -> Unit) {
    val gutter = LocalAppDesign.current.spacing.gutter
    @Composable
    fun Group(title: String, topics: List<BibleTopic>, modifier: Modifier) = Column(modifier) {
        AppSectionHeader(title)
        AppListGroup {
            topics.forEach { topic ->
                AppListRow(
                    topic.title.get(language),
                    trailingText = "${topic.passages.size}",
                    onClick = { onOpen(topic) },
                    modifier = Modifier.testTag("bible_topic_${topic.id}").semantics {
                        contentDescription = language.pick(
                            "${topic.title.es}, ${topic.passages.size} pasajes", "${topic.title.en}, ${topic.passages.size} passages",
                            "${topic.title.pt}, ${topic.passages.size} passagens"
                        )
                    }
                )
            }
        }
    }
    val wide = appIsLandscapePhone()
    LazyColumn(Modifier.fillMaxSize().testTag("bible_topics"), contentPadding = bottomSpace()) {
        item(key = "head") {
            AppDetailHeader(
                language.pick("Temas de la Biblia", "Bible topics", "Temas da Bíblia"),
                meta = language.pick("Pasajes para leer y rezar", "Passages to read and pray", "Passagens para ler e rezar")
            )
        }
        if (wide) items(groups.chunked(2), key = { it.first().first }) { pair ->
            Row { pair.forEach { (title, topics) -> Group(title, topics, Modifier.weight(1f)) } }
        } else items(groups, key = { it.first }) { (title, topics) -> Group(title, topics, Modifier) }
    }
}

private val StillConnection = object : NestedScrollConnection {}

@Composable
private fun TopicPassages(
    topic: BibleTopic, place: Int, repository: CatholicDataRepository, language: AppLanguage, onOpenBible: OpenStudyBible?
) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val palette = design.palette
    val gutter = Modifier.padding(horizontal = design.spacing.gutter)
    val edition by repository.activeBibleEditionId.collectAsState()
    val passages = rememberIoContent(listOf(topic.id, language, edition)) {
        topic.passages.map { it to repository.chosenPassage(it.refIn(repository.resolvedEditionId(edition, language)), language, edition) }
    }
    // Returning from the Bible lands on the passage it was opened from, among all of them.
    var testament by rememberSaveable(topic.id) { mutableIntStateOf(0) }
    val state = rememberLazyListState()
    val shown = passages.data.orEmpty().withIndex().filter { (_, p) ->
        p.second != null && (testament == 0 || p.first.isNewTestament == (testament == 2))
    }
    val chips = topic.passages.any { !it.isNewTestament }
    val clear = with(LocalDensity.current) { (statusBarHeight() + 72.dp).roundToPx() }
    val jump = remember { NestedScrollDispatcher() }
    var landed by rememberSaveable(topic.id) { mutableStateOf(place <= 0) }
    LaunchedEffect(passages.data != null) {
        if (landed || passages.data == null) return@LaunchedEffect
        landed = true
        // Below the top bar, after the header and the chips; an edition may leave a passage out.
        val at = shown.indexOfFirst { it.index == place }
        if (at >= 0) {
            state.scrollToItem(at + if (chips) 2 else 1, -clear)
            // A jump is not a drag: the page's bar is told that the banner is gone, as in the Bible.
            jump.dispatchPostScroll(Offset(0f, -1_000_000f), Offset.Zero, NestedScrollSource.UserInput)
        }
    }
    LazyColumn(
        Modifier.fillMaxSize().nestedScroll(StillConnection, jump).testTag("bible_topic"), state = state, contentPadding = bottomSpace(),
        verticalArrangement = Arrangement.spacedBy(design.spacing.cardGap)
    ) {
        item(key = "head") {
            AppDetailHeader(topic.title.get(language), meta = language.pick("Pasajes para leer y rezar", "Passages to read and pray", "Passagens para ler e rezar"))
        }
        if (chips) item(key = "testament") {
            AppFilterChips(
                listOf(
                    language.pick("Todos", "All", "Todos"), language.pick("Antiguo Testamento", "Old Testament", "Antigo Testamento"),
                    language.pick("Nuevo Testamento", "New Testament", "Novo Testamento")
                ),
                testament, { testament = it }, tagFor = { "topic_testament_$it" }
            )
        }
        if (passages.failed) item(key = "failed") {
            Column(gutter) { ContentLoadNotice(language, true, passages.retry) }
        }
        items(shown, key = { it.value.first.ref }) { (index, pair) ->
            val passage = pair.second!!
            val open = onOpenBible?.let { go -> { go(passage.bookId, passage.chapter, passage.verse, "${StudyTool.TOPICS}:${topic.id}:$index") } }
            AppCard(gutter.fillMaxWidth().testTag("topic_passage_$index"), onClick = open) {
                Text(rangeDash(passage.label), style = styles.headline, color = palette.textPrimary, modifier = Modifier.semantics { heading() })
                Spacer(Modifier.height(6.dp))
                Text(passage.text, style = styles.reading, color = palette.textPrimary, modifier = Modifier.widthIn(max = design.spacing.readingMaxWidth))
            }
        }
        item(key = "edition") {
            Text(repository.bibleEditionName(edition, language), style = styles.footnote, color = palette.textSecondary, modifier = gutter)
        }
    }
}

// ------------------------------------------------------------------ paintings

private val PaintingSets = listOf(RosaryMysteryType.JOYFUL, RosaryMysteryType.LUMINOUS, RosaryMysteryType.SORROWFUL, RosaryMysteryType.GLORIOUS)

@Composable
private fun PaintingIndex(paintings: List<PaintingGuide>, repository: CatholicDataRepository, language: AppLanguage, onOpen: (PaintingGuide) -> Unit) {
    val large = appLargeText()
    LazyColumn(Modifier.fillMaxSize().testTag("painting_index"), contentPadding = bottomSpace()) {
        item(key = "head") {
            AppDetailHeader(
                language.pick("Mirar para rezar", "Look and pray", "Olhar para rezar"),
                meta = language.pick("Veinte cuadros de los misterios del Rosario", "Twenty paintings of the mysteries of the Rosary", "Vinte quadros dos mistérios do Rosário")
            )
        }
        items(PaintingSets, key = { it.name }) { type ->
            val mystery = repository.getRosaryMystery(type)
            AppSectionHeader(type.displayName.get(language))
            AppGrid(paintings.filter { it.type == type }, columns = if (large) 1 else 2, minCell = 150.dp) { painting, cell ->
                AppImageCard(
                    title = mystery.decades[painting.position].title.get(language),
                    meta = painting.artist.get(language),
                    onClick = { onOpen(painting) }, assetPath = painting.asset, captionVeil = true, modifier = cell,
                    aspectRatio = if (large) 1.3f else 0.85f, tag = "painting_${painting.id}"
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PaintingView(
    painting: PaintingGuide, place: Int, repository: CatholicDataRepository, language: AppLanguage, onOpenBible: OpenStudyBible?
) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val palette = design.palette
    val gutter = design.spacing.gutter
    // 0 is the whole painting; 1..n its details.
    var step by rememberSaveable(painting.id) { mutableIntStateOf(place.coerceIn(0, painting.details.size)) }
    val detail = painting.details.getOrNull(step - 1)
    val edition by repository.activeBibleEditionId.collectAsState()
    val texts = rememberIoContent(listOf(painting.id, language, edition), retainOnReload = true) {
        repository.chosenPassage(painting.passage, language, edition) to painting.details.map { repository.chosenPassage(it.verse, language, edition) }
    }
    val credit = "${painting.artist.get(language)}, ${painting.year.get(language)}"
    val whole = language.pick("El cuadro", "The painting", "O quadro")

    val picture: @Composable (Modifier) -> Unit = { modifier ->
        PaintingFrame(painting, step, modifier.testTag("painting_frame").semantics {
            role = Role.Image
            contentDescription = listOfNotNull(painting.title.get(language), credit, detail?.title?.get(language)).joinToString(". ")
        })
    }
    val steps: @Composable (Modifier) -> Unit = { modifier ->
        AppFilterChips(
            listOf(whole) + painting.details.indices.map { "${it + 1}" }, step, { step = it }, modifier, tagFor = { "painting_step_$it" },
            describe = { i -> painting.details.getOrNull(i - 1)?.let { language.pick("Detalle $i: ", "Detail $i: ", "Detalhe $i: ") + it.title.get(language) } }
        )
    }
    val card: @Composable (Modifier) -> Unit = { modifier ->
        AppCard(modifier.fillMaxWidth().testTag("painting_card")) {
            Text(detail?.title?.get(language) ?: painting.title.get(language), style = styles.title3, color = palette.textPrimary,
                modifier = Modifier.semantics { heading(); liveRegion = LiveRegionMode.Polite })
            Spacer(Modifier.height(6.dp))
            Text(
                detail?.text?.get(language) ?: language.pick(
                    "Mira el cuadro entero, sin prisa. Después, detente en cada detalle.",
                    "Look at the whole painting, unhurried. Then stop at each detail.",
                    "Olhe o quadro inteiro, sem pressa. Depois, detenha-se em cada detalhe."
                ), style = styles.body, color = palette.textPrimary
            )
            texts.data?.second?.getOrNull(step - 1)?.let { verse ->
                Spacer(Modifier.height(12.dp))
                Text(verse.text, style = styles.reading, color = palette.textPrimary)
                Text(rangeDash(verse.label), style = styles.footnote, color = palette.textSecondary, modifier = Modifier.padding(top = 4.dp))
            }
            Spacer(Modifier.height(16.dp))
            val read = texts.data?.first
            val last = step == painting.details.size
            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val readLabel = read?.let { language.pick("Leer ", "Read ", "Ler ") + repository.bookChapterLabel(it, language) }
                val openRead = { if (read != null) onOpenBible?.invoke(read.bookId, read.chapter, read.verse, "${StudyTool.ART}:${painting.id}:$step"); Unit }
                // Walking the painting is the task; reading becomes the gold action once it has been walked.
                if (!last) AppPrimaryCapsule(
                    if (step == 0) language.pick("Empezar", "Begin", "Começar") else language.pick("Siguiente", "Next", "Seguinte"),
                    { step++ }, fillWidth = false, tag = "painting_next"
                )
                if (readLabel != null && onOpenBible != null) {
                    if (last) AppPrimaryCapsule(readLabel, openRead, fillWidth = false, tag = "painting_read")
                    else AppSecondaryCapsule(readLabel, openRead, tag = "painting_read")
                }
            }
        }
    }
    val wide = appIsLandscapePhone()
    LazyColumn(
        Modifier.fillMaxSize().testTag("painting_view"), contentPadding = bottomSpace(),
        verticalArrangement = Arrangement.spacedBy(design.spacing.cardGap)
    ) {
        item(key = "head") {
            AppDetailHeader(repository.getRosaryMystery(painting.type).decades[painting.position].title.get(language), meta = credit)
        }
        if (wide) item(key = "wide") {
            // The chips bring their own side margins; the card takes the same.
            Row(Modifier.padding(start = gutter), verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(0.46f), verticalArrangement = Arrangement.spacedBy(8.dp)) { picture(Modifier.fillMaxWidth()) }
                Column(Modifier.weight(0.54f), verticalArrangement = Arrangement.spacedBy(8.dp)) { steps(Modifier); card(Modifier.padding(horizontal = gutter)) }
            }
        } else {
            item(key = "picture") { picture(Modifier.padding(horizontal = gutter).fillMaxWidth()) }
            item(key = "steps") { steps(Modifier) }
            item(key = "card") { card(Modifier.padding(horizontal = gutter)) }
        }
    }
}

/** The painting in a 4:3 frame: whole and uncut at step 0, then moving close to each detail. Nothing is drawn over it. */
@Composable
private fun PaintingFrame(painting: PaintingGuide, step: Int, modifier: Modifier) {
    val design = LocalAppDesign.current
    val art = rememberAssetBitmap(painting.asset)
    val detail = painting.details.getOrNull(step - 1)
    val motion = tween<Float>(if (design.reduceMotion) 0 else 700)
    // Width of the frame measured in pictures. Whole: as wide as needed for the picture's full height (or width) to fit.
    val ratio = art?.let { it.width.toFloat() / it.height } ?: 1f
    val wholeWidth = maxOf(1f, FrameRatio / ratio)
    val span by animateFloatAsState(detail?.width ?: wholeWidth, motion, label = "span")
    val x by animateFloatAsState(detail?.x ?: 0.5f, motion, label = "x")
    val y by animateFloatAsState(detail?.y ?: 0.5f, motion, label = "y")
    Box(modifier.aspectRatio(FrameRatio).clip(RoundedCornerShape(24.dp)).background(design.palette.sunken)) {
        if (art != null) Canvas(Modifier.fillMaxSize()) {
            val scaledWidth = size.width / span
            val scaledHeight = scaledWidth / ratio
            // Near an edge the view stops at the picture; when the picture is smaller than the frame it is centred.
            fun offset(centre: Float, scaled: Float, frame: Float) =
                if (scaled <= frame) (frame - scaled) / 2 else (frame / 2 - centre * scaled).coerceIn(frame - scaled, 0f)
            drawImage(
                art,
                dstOffset = IntOffset(offset(x, scaledWidth, size.width).toInt(), offset(y, scaledHeight, size.height).toInt()),
                dstSize = IntSize(scaledWidth.toInt(), scaledHeight.toInt()), filterQuality = FilterQuality.High
            )
        }
    }
}

private const val FrameRatio = 4f / 3f
