package com.example.ui.screens

import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBackIos
import androidx.compose.material.icons.automirrored.outlined.FormatListBulleted
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.QuestionAnswer
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollDispatcher
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.models.AppLanguage
import com.example.data.models.LocalizedText
import com.example.data.prefs.UserPreferences
import com.example.data.repository.CatechismData
import com.example.data.repository.CatechismLabels
import com.example.data.repository.CatechismNode
import com.example.data.repository.CatechismNodeKind
import com.example.data.repository.CatechismOutlineSection
import com.example.data.repository.CatechismStructure
import com.example.data.repository.CatechismStructureCatalog
import com.example.data.repository.CatholicDataRepository
import com.example.data.repository.CatechismCompendiumData
import com.example.data.repository.CompendiumQA
import com.example.ui.components.InAppBrowserDialog
import com.example.ui.design.AppActionBar
import com.example.ui.design.rememberAppListDetailState
import com.example.ui.design.AppWindowClass
import com.example.ui.design.appIsTwoPane
import com.example.ui.design.appWindowClass
import com.example.ui.design.appIsLandscapePhone
import com.example.ui.design.AppTwoPane
import com.example.ui.design.AppSearchField
import com.example.ui.design.AppActionBarItem
import com.example.ui.design.AppBackHandler
import com.example.ui.design.AppChevron
import com.example.ui.design.AppCard
import com.example.ui.design.AppIconWell
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.example.ui.design.AppDetailHeader
import com.example.ui.design.AppEdgeToEdge
import com.example.ui.design.AppEmptyState
import com.example.R
import com.example.ui.design.AppFilterChips
import com.example.ui.design.AppFilterMenu
import com.example.ui.design.AppGlassSurface
import com.example.ui.design.AppHideTabBar
import com.example.ui.design.AppInlineTitle
import com.example.ui.design.AppListGroup
import com.example.ui.design.AppProgressBar
import com.example.ui.design.AppReadingSettingsSheet
import com.example.ui.design.AppSecondaryCapsule
import com.example.ui.design.AppSeasonDot
import com.example.ui.design.AppSheet
import com.example.ui.design.GroupPosition
import com.example.ui.design.LocalPreferencesStore
import com.example.ui.design.ReadingSheetLabels
import com.example.ui.design.appDockInset
import com.example.ui.design.groupedItem
import com.example.ui.design.lumenGlass
import com.example.ui.design.lumenPress
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.withContext
import java.text.Normalizer

/**
 * The Catechism of the Catholic Church, set as a book.
 *
 * It opens on the book itself: a cover (Raphael's *Disputation*), one search
 * field that takes a topic or a paragraph number, "Continue reading", and the
 * contents. Every paragraph is two taps away, or one search. The reader is one
 * calm column with the § numbers set inline as the printed text sets them,
 * citations in a quieter ink, and nothing on the page that is not the text.
 *
 * Pages live on a small stack kept inside this screen (saved across rotation);
 * the scaffold's glass back button and the system back both pop it, and at the
 * root they leave the screen, returning to whoever opened the Catechism.
 */
@Composable
fun CatechismScreen(
    repository: CatholicDataRepository,
    currentLanguage: AppLanguage,
    /** Deep link: a CCC paragraph (§) to open on entry, or null for the book's cover. */
    initialParagraph: Int? = null,
    modifier: Modifier = Modifier,
    onExitContext: (() -> Unit)? = null,
    /** Opens the Bible at a citation tapped in a paragraph or in «Escritura clave»; null leaves citations as text. */
    onOpenBible: ((bookId: String, chapter: Int, verse: Int?) -> Unit)? = null
) {
    val insets = AppEdgeToEdge()
    val design = LocalAppDesign.current
    val context = LocalContext.current
    val lang = currentLanguage

    var stack by rememberSaveable(initialParagraph) {
        mutableStateOf(initialStack(initialParagraph, repository))
    }
    val pages = remember(stack) { decodeStack(stack) }
    val top: CccPage = pages.lastOrNull() ?: CccPage.Index

    fun push(page: CccPage) { stack = encodeStack(pages + page) }
    fun pop() { stack = encodeStack(pages.dropLast(1)) }
    fun replaceTop(page: CccPage) { stack = encodeStack(pages.dropLast(1) + page) }
    fun backToIndex() { stack = "" }
    fun openReader(section: CatechismOutlineSection, focus: Int?) =
        push(CccPage.Reader(section.firstNumber, focus ?: -1, section.lastNumber))
    fun openNode(node: CatechismNode) = push(CccPage.Reader(node.first, -1, node.last))

    // The reviewed hierarchy of the book; the hand-written outline stands in if its asset cannot be read.
    val structure = remember { CatechismStructureCatalog.default.structure }
    // Which tree rows are open survives leaving the page for a reader and coming back.
    var expandedRaw by rememberSaveable { mutableStateOf("") }
    val expanded = remember(expandedRaw) { expandedRaw.split(',').filter { it.isNotEmpty() }.toSet() }
    fun toggleNode(id: String) {
        expandedRaw = (if (id in expanded) expanded - id else expanded + id).joinToString(",")
    }
    val partStates = remember { mutableMapOf<Int, LazyListState>() }

    // The page being left keeps its state: the contents list, the queries and
    // the Compendium filters live here, above the page switch.
    val indexState = rememberLazyListState()
    var query by rememberSaveable { mutableStateOf("") }
    var compendiumQuery by rememberSaveable { mutableStateOf("") }
    var compendiumPart by rememberSaveable { mutableIntStateOf(0) }
    var lastRead by remember { mutableStateOf(readLastParagraph(context)) }
    LaunchedEffect(stack) { lastRead = readLastParagraph(context) }
    var webUrl by remember { mutableStateOf<String?>(null) }

    AppBackHandler(enabled = pages.isNotEmpty()) {
        if (onExitContext != null && initialParagraph != null && stack == initialStack(initialParagraph, repository)) onExitContext()
        else pop()
    }

    // The scaffold's scroll-edge bar follows accumulated scroll; reset it to
    // the new page's own position whenever a page is pushed or popped.
    val dispatcher = remember { NestedScrollDispatcher() }
    val noScroll = remember { object : NestedScrollConnection {} }
    LaunchedEffect(stack) {
        val scrolledRoot = top == CccPage.Index &&
            (indexState.firstVisibleItemIndex > 1 || indexState.firstVisibleItemScrollOffset > 600)
        dispatcher.dispatchPostScroll(
            consumed = Offset(0f, if (scrolledRoot) -1_000_000f else 1_000_000f),
            available = Offset.Zero,
            source = NestedScrollSource.UserInput
        )
    }

    Box(
        modifier
            .fillMaxSize()
            .nestedScroll(noScroll, dispatcher)
            .testTag("catechism_screen")
    ) {
    val pageContent: @Composable (CccPage) -> Unit = { page ->
        when (page) {
            CccPage.Index -> CccIndexPage(
                repository = repository,
                lang = lang,
                insets = insets,
                listState = indexState,
                query = query,
                onQueryChange = { query = it },
                lastRead = lastRead,
                structure = structure,
                onOpenReader = { section, focus -> openReader(section, focus) },
                onOpenPart = { push(CccPage.Part(it)) },
                onOpenCompendium = { push(CccPage.Compendium) },
                onOpenFormulas = { push(CccPage.Formulas) },
                onOpenUrl = { webUrl = it }
            )

            is CccPage.Part -> CccPartPage(
                repository = repository,
                structure = structure,
                lang = lang,
                insets = insets,
                part = page.part,
                lastRead = lastRead,
                expanded = expanded,
                listState = partStates.getOrPut(page.part) { LazyListState() },
                onToggle = { toggleNode(it) },
                onOpenNode = { node ->
                    val outlineHit = repository.catechismOutline
                        .firstOrNull { it.firstNumber == node.first && it.lastNumber == node.last }
                    if (outlineHit != null) openReader(outlineHit, null) else openNode(node)
                },
                onOpenReader = { section, focus -> openReader(section, focus) }
            )

            is CccPage.Reader -> {
                val section = resolveSection(repository, structure, page.section, page.last)
                CccReaderPage(
                    repository = repository,
                    structure = structure,
                    lang = lang,
                    insets = insets,
                    section = section,
                    focus = page.focus.takeIf { it > 0 },
                    onOpenSection = { next, focus ->
                        replaceTop(CccPage.Reader(next.firstNumber, focus ?: -1, next.lastNumber))
                    },
                    onOpenPart = { part, path ->
                        // The index opens with the reader's own place unfolded.
                        expandedRaw = (expanded + path).joinToString(",")
                        replaceTop(CccPage.Part(part))
                    },
                    onIndex = { backToIndex() },
                    onOpenBible = onOpenBible
                )
            }

            CccPage.Compendium -> CccCompendiumPage(
                repository = repository,
                lang = lang,
                insets = insets,
                query = compendiumQuery,
                onQueryChange = { compendiumQuery = it },
                partFilter = compendiumPart,
                onPartFilter = { compendiumPart = it },
                onOpenAnswer = { push(CccPage.Answer(it)) }
            )

            is CccPage.Answer -> CccAnswerPage(
                repository = repository,
                lang = lang,
                insets = insets,
                first = page.first,
                onOpenAnswer = { replaceTop(CccPage.Answer(it)) },
                onOpenParagraph = { n ->
                    repository.catechismSectionFor(n)?.let { openReader(it, n) }
                }
            )

            CccPage.Formulas -> CccFormulasPage(
                repository = repository,
                lang = lang,
                insets = insets
            )
        }
    }
    val twoPaneLists = appWindowClass() == AppWindowClass.LandscapePhone
    if (twoPaneLists) {
        val cccKeys = remember(structure) { structure.all.map { "ccc:${it.id}" } }
        val paneState = rememberAppListDetailState(cccKeys, initialKey = cccKeys.firstOrNull(), key = "catechism_list_detail")
        AppTwoPane(
            state = paneState,
            search = {
                AppSearchField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = lang.tr("Buscar un tema o número", "Search a topic or number", "Buscar um tema ou número"),
                    modifier = Modifier.fillMaxWidth().testTag("ccc_search")
                )
            },
            filterLabel = lang.tr("Filtros", "Filters", "Filtros"),
            list = {
                CccIndexPage(
                    repository = repository,
                    lang = lang,
                    insets = insets,
                    listState = indexState,
                    query = query,
                    onQueryChange = { query = it },
                    lastRead = lastRead,
                    structure = structure,
                    onOpenReader = { section, focus ->
                        paneState.select("ccc:${section.firstNumber}")
                        openReader(section, focus)
                    },
                    onOpenPart = { push(CccPage.Part(it)) },
                    onOpenCompendium = { push(CccPage.Compendium) },
                    onOpenFormulas = { push(CccPage.Formulas) },
                    onOpenUrl = { webUrl = it },
                    showSearch = false
                )
            },
            detail = {
                AnimatedContent(
                    targetState = top,
                    transitionSpec = { fadeIn(tween(if (design.reduceMotion) 0 else 250)) togetherWith fadeOut(tween(if (design.reduceMotion) 0 else 180)) },
                    label = "catechismDetailPane"
                ) { page -> pageContent(page) }
            }
        )
    } else AnimatedContent(
        targetState = top,
        transitionSpec = { fadeIn(tween(if (design.reduceMotion) 0 else 250)) togetherWith fadeOut(tween(if (design.reduceMotion) 0 else 180)) },
        label = "catechismPage"
    ) { page -> pageContent(page) }
    }

    webUrl?.let { url ->
        InAppBrowserDialog(url = url, onDismiss = { webUrl = null }, currentLanguage = lang)
    }
}

// ----------------------------------------------------------------- pages

private sealed interface CccPage {
    data object Index : CccPage
    data class Part(val part: Int) : CccPage
    /** [last] is the end of the range read; -1 (old saved state) means "the outline section that starts at [section]". */
    data class Reader(val section: Int, val focus: Int, val last: Int = -1) : CccPage
    data object Compendium : CccPage
    data class Answer(val first: Int) : CccPage
    data object Formulas : CccPage
}

private fun encodePage(page: CccPage): String = when (page) {
    CccPage.Index -> "i"
    is CccPage.Part -> "p:${page.part}"
    is CccPage.Reader -> "r:${page.section}:${page.focus}:${page.last}"
    CccPage.Compendium -> "c"
    is CccPage.Answer -> "a:${page.first}"
    CccPage.Formulas -> "f"
}

private fun decodePage(token: String): CccPage? {
    val parts = token.split(':')
    return when (parts[0]) {
        "p" -> parts.getOrNull(1)?.toIntOrNull()?.let { CccPage.Part(it) }
        "r" -> {
            val s = parts.getOrNull(1)?.toIntOrNull() ?: return null
            CccPage.Reader(s, parts.getOrNull(2)?.toIntOrNull() ?: -1, parts.getOrNull(3)?.toIntOrNull() ?: -1)
        }
        "c" -> CccPage.Compendium
        "a" -> parts.getOrNull(1)?.toIntOrNull()?.let { CccPage.Answer(it) }
        "f" -> CccPage.Formulas
        else -> null
    }
}

private fun encodeStack(pages: List<CccPage>): String = pages.joinToString("|") { encodePage(it) }

private fun decodeStack(stack: String): List<CccPage> =
    stack.split('|').filter { it.isNotEmpty() }.mapNotNull { decodePage(it) }

private fun initialStack(initialParagraph: Int?, repository: CatholicDataRepository): String {
    val n = initialParagraph?.takeIf { it in 1..2865 } ?: return ""
    val section = repository.catechismSectionFor(n) ?: return ""
    return encodePage(CccPage.Reader(section.firstNumber, n, section.lastNumber))
}

/**
 * What the reader shows for a stretch of the book: the hand-written outline section when it is one, else
 * a section-shaped value built from the hierarchy node that spans exactly that range (or the one holding
 * its first paragraph). This is how the reader takes any [first]..[last].
 */
private fun resolveSection(
    repository: CatholicDataRepository,
    structure: CatechismStructure,
    first: Int,
    last: Int
): CatechismOutlineSection {
    val outline = repository.catechismOutline
    outline.firstOrNull { it.firstNumber == first && (last < first || it.lastNumber == last) }?.let { return it }
    if (last < first) return outline.first()
    val node = structure.nodeForRange(first, last) ?: structure.deepestNode(first)
    val top = structure.breadcrumb(first).firstOrNull()
    val fallback = LocalizedText("§§ $first–$last", "§§ $first–$last", "§§ $first–$last")
    return CatechismOutlineSection(
        partTitle = top?.title ?: fallback,
        title = node?.title ?: fallback,
        firstNumber = first,
        lastNumber = last,
        biblicalReferences = ""
    )
}

/** The reading that follows or precedes [section]: its outline neighbour, or the neighbouring division of the tree. */
private fun neighbourSection(
    repository: CatholicDataRepository,
    structure: CatechismStructure,
    section: CatechismOutlineSection,
    forward: Boolean
): CatechismOutlineSection? {
    val outline = repository.catechismOutline
    val index = outline.indexOf(section)
    if (index >= 0) return outline.getOrNull(index + if (forward) 1 else -1)
    val range = structure.adjacent(section.firstNumber, section.lastNumber, forward) ?: return null
    return resolveSection(repository, structure, range.first, range.last)
}

// ------------------------------------------------------- book structure

/** One division of the real CCC (the outline sections nest inside these). */
internal data class CccBookSection(val part: Int, val first: Int, val last: Int, val title: LocalizedText)

/**
 * The Catechism's own structure, which the data's outline lacks: Prologue and
 * the four parts, each part in two sections. Titles are in sentence case.
 */
internal object CccStructure {
    val sections: List<CccBookSection> = listOf(
        CccBookSection(0, 1, 25, LocalizedText("Prólogo", "Prologue", "Prólogo")),
        CccBookSection(
            1, 26, 184,
            LocalizedText("«Creo» — «Creemos»", "“I believe” — “We believe”", "«Eu creio» — «Nós cremos»")
        ),
        CccBookSection(
            1, 185, 1065,
            LocalizedText(
                "La profesión de la fe cristiana",
                "The profession of the Christian faith",
                "A profissão da fé cristã"
            )
        ),
        CccBookSection(
            2, 1066, 1209,
            LocalizedText("La economía sacramental", "The sacramental economy", "A economia sacramental")
        ),
        CccBookSection(
            2, 1210, 1690,
            LocalizedText(
                "Los siete sacramentos de la Iglesia",
                "The seven sacraments of the Church",
                "Os sete sacramentos da Igreja"
            )
        ),
        CccBookSection(
            3, 1691, 2051,
            LocalizedText(
                "La vocación del hombre: la vida en el Espíritu",
                "Man’s vocation: life in the Spirit",
                "A vocação do homem: a vida no Espírito"
            )
        ),
        CccBookSection(
            3, 2052, 2557,
            LocalizedText("Los diez mandamientos", "The Ten Commandments", "Os dez mandamentos")
        ),
        CccBookSection(
            4, 2558, 2758,
            LocalizedText(
                "La oración en la vida cristiana",
                "Prayer in the Christian life",
                "A oração na vida cristã"
            )
        ),
        CccBookSection(
            4, 2759, 2865,
            LocalizedText(
                "La oración del Señor: «Padre nuestro»",
                "The Lord’s Prayer: “Our Father”",
                "A oração do Senhor: «Pai nosso»"
            )
        )
    )

    /** Part 0 is the Prologue; 1..4 are the four parts. */
    val partTitles: List<LocalizedText> = listOf(
        LocalizedText("Prólogo", "Prologue", "Prólogo"),
        LocalizedText("La profesión de la fe", "The profession of faith", "A profissão da fé"),
        LocalizedText(
            "La celebración del misterio cristiano",
            "The celebration of the Christian mystery",
            "A celebração do mistério cristão"
        ),
        LocalizedText("La vida en Cristo", "Life in Christ", "A vida em Cristo"),
        LocalizedText("La oración cristiana", "Christian prayer", "A oração cristã")
    )

    private val ordinals = listOf(
        LocalizedText("Prólogo", "Prologue", "Prólogo"),
        LocalizedText("Primera parte", "Part One", "Primeira parte"),
        LocalizedText("Segunda parte", "Part Two", "Segunda parte"),
        LocalizedText("Tercera parte", "Part Three", "Terceira parte"),
        LocalizedText("Cuarta parte", "Part Four", "Quarta parte")
    )

    private val sectionOrdinals = listOf(
        LocalizedText("Sección primera", "Section One", "Primeira secção"),
        LocalizedText("Sección segunda", "Section Two", "Segunda secção")
    )

    fun ordinal(part: Int, lang: AppLanguage): String = ordinals[part.coerceIn(0, 4)].get(lang)
    fun sectionOrdinal(index: Int, lang: AppLanguage): String = sectionOrdinals[index.coerceIn(0, 1)].get(lang)

    fun sectionFor(number: Int): CccBookSection? = sections.firstOrNull { number in it.first..it.last }

    fun sectionsOfPart(part: Int): List<CccBookSection> = sections.filter { it.part == part }

    fun partRange(part: Int): IntRange {
        val list = sectionsOfPart(part)
        return list.first().first..list.last().last
    }
}

// ------------------------------------------------------ text for display

private val HARD_WRAP = Regex("""[\r\n]+""")
private val MANY_SPACES = Regex("""[ \t ]{2,}""")
private val STRAY_OPEN = Regex("""\(\s+""")
private val STRAY_CLOSE = Regex("""\s+\)""")
private val SPACE_BEFORE_PUNCT = Regex("""\s+([,;])""")
private val SPACE_AFTER_CLOSER = Regex("""(?<=[)»”"])\s+([.,;:])""")
private val PT_NOTE_MARKER = Regex("""\s?\(\d{1,3}\)""")
private val FOOTNOTE_DIGITS = Regex("""((?:["”’)][.,;:!?]?|[.!?]["”’)]?))\s*(\d{1,3})(?=\s+[A-Za-z]|\s*$)""")
private val ABBREVIATION_BEFORE = Regex("""(?i)(?:^|[\s(])(?:cf|st|sts|no|nos|n|nn|art|arts|vol|p|pp|ch|chap|sess|sec|ibid)\.$""")
private val NOTES_START = Regex("""\s1\.\s+(?=\p{Lu})""")
private val NOTE_NUMBER = Regex("""\s\d{1,3}\.\s""")

/**
 * The text of one paragraph as it is set on the page.
 *
 * The bundled text is hard-wrapped at ~72 characters (so a line break is never
 * a real break), carries the printed footnote numbers as dangling digits (EN)
 * or "(n)" markers (PT), stray spaces inside parentheses, and for the last
 * paragraph of a section, the whole footnote apparatus of the section appended
 * (PT). All of that is cleaned here, at display time; the data is untouched.
 */
internal fun cccDisplayText(raw: String, language: AppLanguage): String {
    var t = stripAppendedNotes(HARD_WRAP.replace(raw, " ")).trim()
    t = MANY_SPACES.replace(t, " ")
    if (language == AppLanguage.EN) t = removeFootnoteDigits(t)
    if (language == AppLanguage.PT) t = PT_NOTE_MARKER.replace(t, "")
    t = STRAY_OPEN.replace(t, "(")
    t = STRAY_CLOSE.replace(t, ")")
    t = SPACE_AFTER_CLOSER.replace(t) { it.groupValues[1] }
    t = SPACE_BEFORE_PUNCT.replace(t) { it.groupValues[1] }
    return MANY_SPACES.replace(t, " ").trim()
}

private fun removeFootnoteDigits(text: String): String =
    FOOTNOTE_DIGITS.replace(text) { m ->
        val closer = m.groupValues[1]
        val before = text.substring(0, m.range.first + closer.length)
        if (closer.startsWith(".") && ABBREVIATION_BEFORE.containsMatchIn(before)) m.value else closer
    }

/** A section's last paragraph may carry its notes ("1. Cf. …  2. …"); cut them. */
private fun stripAppendedNotes(text: String): String {
    val start = NOTES_START.find(text) ?: return text
    val at = start.range.first
    val tail = text.substring(at)
    return if (at > 80 && tail.length > 300 && NOTE_NUMBER.findAll(tail).count() >= 6) {
        text.substring(0, at).trimEnd()
    } else {
        text
    }
}

private val CITATION = Regex("""\(([^()]{1,100})\)""")

/**
 * "1324 text…": the § number as a quiet inline lead-in, then the paragraph with
 * its parenthetical citations (those that contain a digit) in the quieter ink.
 */
internal fun buildParagraphText(
    number: Int,
    text: String,
    numberStyle: SpanStyle,
    citationStyle: SpanStyle,
    links: CitationLinks? = null
): AnnotatedString = buildAnnotatedString {
    withStyle(numberStyle) { append(number.toString()) }
    append(" ")
    var last = 0
    for (m in CITATION.findAll(text)) {
        if (m.groupValues[1].none(Char::isDigit)) continue
        append(text.substring(last, m.range.first))
        withStyle(citationStyle) {
            append("(")
            appendCitation(m.groupValues[1], links)
            append(")")
        }
        last = m.range.last + 1
    }
    append(text.substring(last))
}

/** How a Bible citation becomes a link: the parser for the reader's books, the link's look and where it goes. */
internal class CitationLinks(
    val resolve: (String) -> com.example.data.liturgy.ScriptureReference?,
    val styles: androidx.compose.ui.text.TextLinkStyles,
    val open: (com.example.data.liturgy.ScriptureReference) -> Unit
)

private val CITATION_PREFIX = Regex("""^\s*(?:(?:cf|cfr)\.\s*)?""", RegexOption.IGNORE_CASE)

/**
 * Appends a citation's inner text («cf. Jn 17,3; 1 Tim 2,4»); each part that reads as a Bible reference
 * becomes a link to it, anything else (a council document, a Father) stays plain text, unchanged.
 */
internal fun AnnotatedString.Builder.appendCitation(inner: String, links: CitationLinks?) {
    if (links == null) { append(inner); return }
    inner.split(';').forEachIndexed { i, part ->
        if (i > 0) append(";")
        val lead = CITATION_PREFIX.find(part)?.value.orEmpty()
        val body = part.substring(lead.length).trimEnd()
        val tail = part.substring(lead.length + body.length)
        val reference = body.takeIf { it.isNotBlank() }?.let(links.resolve)
        append(lead)
        if (reference != null) {
            withLink(androidx.compose.ui.text.LinkAnnotation.Clickable("ccc_bible_ref", links.styles) { links.open(reference) }) { append(body) }
        } else append(body)
        append(tail)
    }
}

/** The citation links of this reader, or null when nothing can open the Bible. */
@Composable
private fun rememberCitationLinks(onOpenBible: ((bookId: String, chapter: Int, verse: Int?) -> Unit)?): CitationLinks? {
    if (onOpenBible == null) return null
    val accent = LocalAppDesign.current.palette.accent
    val parser = remember { com.example.data.liturgy.BibleReferenceQuery(com.example.data.repository.BibleData.catholicCanonBooks) }
    val open by rememberUpdatedState(onOpenBible)
    return remember(parser, accent) {
        CitationLinks(
            resolve = { parser.parse(it) },
            // The link ink of CATHOLIC1.md §2.2 (gold on light, 5.5:1), underlined so it is not colour alone.
            styles = androidx.compose.ui.text.TextLinkStyles(
                SpanStyle(color = accent, textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline)
            ),
            open = { ref -> open(ref.bookId, ref.chapter, ref.verseStart) }
        )
    }
}

/** Lower-case, accent-free form used to match query words against text. */
internal fun cccFold(text: String): String =
    COMBINING_MARKS.replace(Normalizer.normalize(text.lowercase(), Normalizer.Form.NFD), "")

private val COMBINING_MARKS = Regex("""\p{Mn}+""")
private val NON_WORD = Regex("""[^\p{L}\p{N}]+""")

internal data class SearchSnippet(val text: String, val highlights: List<IntRange>)

private val WORD = Regex("""[\p{L}\p{N}][\p{L}\p{N}'’-]*""")

/** About [maxChars] of [clean] around the first matching word, matches marked. */
internal fun buildSnippet(clean: String, queryTokens: List<String>, maxChars: Int = 170): SearchSnippet {
    val matches = WORD.findAll(clean).filter { w ->
        val folded = cccFold(w.value)
        queryTokens.any { t -> folded == t || (t.length >= 3 && folded.startsWith(t)) }
    }.toList()
    var start = 0
    if (matches.isNotEmpty()) {
        val first = matches.first().range.first
        start = (first - 55).coerceAtLeast(0)
        if (start > 0) {
            val space = clean.indexOf(' ', start)
            if (space in 0 until first) start = space + 1
        }
    }
    var end = (start + maxChars).coerceAtMost(clean.length)
    if (end < clean.length) {
        val space = clean.lastIndexOf(' ', end)
        if (space > start + maxChars / 2) end = space
    }
    val prefix = if (start > 0) "…" else ""
    val suffix = if (end < clean.length) "…" else ""
    val text = prefix + clean.substring(start, end) + suffix
    val highlights = matches
        .filter { it.range.first >= start && it.range.last < end }
        .map { (it.range.first - start + prefix.length)..(it.range.last - start + prefix.length) }
    return SearchSnippet(text, highlights)
}

internal fun queryTokens(query: String): List<String> =
    cccFold(query).split(NON_WORD).filter { it.length >= 2 }.distinct()

/** "1324", "§1324" or "#1324" → 1324; anything else → null. */
internal fun parseParagraphQuery(query: String): Int? {
    val digits = query.trim().trimStart('§', '#', ' ').trim()
    if (digits.isEmpty() || digits.length > 6 || !digits.all(Char::isDigit)) return null
    return digits.toIntOrNull()
}

// ------------------------------------------------------------ compendium

internal data class CompendiumGroup(val first: Int, val last: Int, val entry: CompendiumQA) {
    val size: Int get() = last - first + 1
}

private val QUESTION_PREFIX = Regex("""^(?:Pregunta|Question|Pergunta)\s+\d+:\s*""")

internal fun String.withoutQuestionPrefix(): String = replaceFirst(QUESTION_PREFIX, "")

/**
 * The Compendium as the data really is: consecutive numbers that carry the
 * same question and answer are one entry, so 51 identical cards become one row
 * "50–100". Every number 1..598 remains in exactly one group.
 */
internal fun compendiumGroups(entries: List<CompendiumQA>): List<CompendiumGroup> {
    val out = ArrayList<CompendiumGroup>()
    var current: CompendiumGroup? = null
    var currentKey = ""
    for (e in entries.distinctBy { it.number }.sortedBy { it.number }) {
        val key = "${e.part}|${e.question.es.withoutQuestionPrefix()}|${e.answer.es}|${e.cccReference}"
        val c = current
        if (c != null && key == currentKey && e.number == c.last + 1) {
            current = c.copy(last = e.number)
        } else {
            if (c != null) out += c
            current = CompendiumGroup(e.number, e.number, e)
            currentKey = key
        }
    }
    current?.let { out += it }
    return out
}

/** The first CCC range in a reference such as "CCC 31-36, 46-47" → (31, 36). */
internal fun firstCccRange(reference: String): Pair<Int, Int?>? {
    val m = Regex("""(\d{1,4})(?:\s*[-–]\s*(\d{1,4}))?""").find(reference) ?: return null
    val a = m.groupValues[1].toInt()
    if (a !in 1..2865) return null
    val b = m.groupValues[2].toIntOrNull()?.takeIf { it in a..2865 }
    return a to b
}

private fun compendiumMatches(group: CompendiumGroup, query: String): Boolean {
    val q = query.trim().lowercase()
    if (q.isEmpty()) return true
    val number = q.toIntOrNull()
    val e = group.entry
    return (number != null && number in group.first..group.last) ||
        e.cccReference.lowercase().contains(q) ||
        listOf(e.question.es, e.question.en, e.question.pt, e.answer.es, e.answer.en, e.answer.pt,
            e.section.es, e.section.en, e.section.pt).any { it.withoutQuestionPrefix().lowercase().contains(q) }
}

private fun rangeLabel(first: Int, last: Int): String = if (last > first) "$first–$last" else "$first"

// ---------------------------------------------------------- last position

private const val READER_PREFS = "catechism_reader"
private const val KEY_LAST = "last_paragraph"

private fun readLastParagraph(context: Context): Int? =
    runCatching {
        context.getSharedPreferences(READER_PREFS, Context.MODE_PRIVATE).getInt(KEY_LAST, 0)
    }.getOrDefault(0).takeIf { it in 1..2865 }

private fun saveLastParagraph(context: Context, number: Int) {
    runCatching {
        context.getSharedPreferences(READER_PREFS, Context.MODE_PRIVATE).edit().putInt(KEY_LAST, number).apply()
    }
}

// ------------------------------------------------------------------ copy

private fun AppLanguage.pick(es: String, en: String, pt: String): String = when (this) {
    AppLanguage.ES -> es
    AppLanguage.EN -> en
    AppLanguage.PT -> pt
}

private fun Int.paragraphs(lang: AppLanguage): String = lang.pick("$this párrafos", "$this paragraphs", "$this parágrafos")

// ---------------------------------------------------------------- pieces

/** Long-form text is held to the reading measure and centred on wide screens. */
@Composable
private fun MeasureColumn(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val design = LocalAppDesign.current
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier
                .widthIn(max = design.spacing.readingMaxWidth + design.spacing.gutter * 2)
                .fillMaxWidth(),
            content = content
        )
    }
}

/** A section header: `title3` like every other screen, with an optional quiet eyebrow line above it. */
@Composable
private fun CatSectionHeader(text: String, modifier: Modifier = Modifier, eyebrow: String? = null) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    Column(
        modifier
            .fillMaxWidth()
            .padding(horizontal = design.spacing.gutter)
            .padding(bottom = 12.dp)
    ) {
        if (eyebrow != null) {
            Text(eyebrow, style = styles.footnote, color = p.textSecondary)
            Spacer(Modifier.height(2.dp))
        }
        Text(text, style = styles.title3, color = p.textPrimary, modifier = Modifier.semantics { heading() })
    }
}

/**
 * The shell of one row inside a glass group (the group supplies the glass and
 * the rounded corners): [content] on the left, optional leading and trailing
 * pieces, a chevron, and an inset hairline.
 */
@Composable
private fun CatRowShell(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    leadingIcon: ImageVector? = null,
    leading: (@Composable () -> Unit)? = null,
    leadingWidth: Dp = 0.dp,
    trailing: (@Composable () -> Unit)? = null,
    chevron: Boolean = true,
    divider: Boolean = true,
    minHeight: Dp? = null,
    /** Extra start inset for rows nested in the contents tree; the hairline follows it. */
    indent: Dp = 0.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val design = LocalAppDesign.current
    val p = design.palette
    // Large text: a number range in a fixed-width lead would wrap digit by digit, so it sits above the title instead.
    val stackLeading = com.example.ui.design.appLargeText() && leading != null && leadingIcon == null
    Column(modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .lumenPress(onClick, 0.99f)
                .heightIn(min = minHeight ?: design.spacing.rowMinHeight)
                .padding(start = 18.dp + indent, end = 18.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leadingIcon != null) {
                // CATHOLIC1.md §5.3: the row's glyph in a 48 dp sunken well.
                AppIconWell(leadingIcon)
                Spacer(Modifier.width(14.dp))
            } else if (leading != null && !stackLeading) {
                Box(Modifier.width(leadingWidth), contentAlignment = Alignment.CenterStart) { leading() }
            }
            Column(Modifier.weight(1f)) {
                if (stackLeading) {
                    leading!!()
                    Spacer(Modifier.height(2.dp))
                }
                content()
            }
            if (trailing != null) {
                Spacer(Modifier.width(10.dp))
                trailing()
            }
            if (chevron && onClick != null) {
                Spacer(Modifier.width(10.dp))
                AppChevron()
            }
        }
        if (divider) {
            val inset = 18.dp + indent + when {
                leadingIcon != null -> 62.dp
                leading != null && !stackLeading -> leadingWidth
                else -> 0.dp
            }
            Box(Modifier.fillMaxWidth().padding(start = inset).height(0.5.dp).background(p.separator))
        }
    }
}

/** A two-line row: `body` title that wraps in full, `footnote` subtitle. */
@Composable
private fun CatRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onClick: (() -> Unit)? = null,
    leadingIcon: ImageVector? = null,
    leading: (@Composable () -> Unit)? = null,
    leadingWidth: Dp = 0.dp,
    trailingText: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    chevron: Boolean = true,
    divider: Boolean = true,
    minHeight: Dp? = null,
    indent: Dp = 0.dp
) {
    val styles = LocalAppTextStyles.current
    val p = LocalAppDesign.current.palette
    // Large text: a trailing value joins the second line rather than leaving the title a sliver of width.
    val stackTrailing = com.example.ui.design.appLargeText() && trailing == null && !trailingText.isNullOrBlank()
    CatRowShell(
        modifier = modifier,
        onClick = onClick,
        leadingIcon = leadingIcon,
        leading = leading,
        leadingWidth = leadingWidth,
        trailing = when {
            trailing != null -> trailing
            trailingText != null && !stackTrailing -> ({
                Text(trailingText, style = styles.subhead, color = p.textSecondary, maxLines = com.example.ui.design.appMaxLines(1))
            })
            else -> null
        },
        chevron = chevron,
        divider = divider,
        minHeight = minHeight,
        indent = indent
    ) {
        Text(title, style = styles.body, color = p.textPrimary)
        val second = if (stackTrailing) listOfNotNull(subtitle, trailingText).joinToString(" · ") else subtitle
        if (second != null) {
            Spacer(Modifier.height(2.dp))
            Text(second, style = styles.footnote, color = p.textSecondary)
        }
    }
}

/** Rows of a glass group split across lazy items: glass, corners, no shadow. */
private fun catGroupPosition(index: Int, count: Int): GroupPosition = when {
    count <= 1 -> GroupPosition.Single
    index == 0 -> GroupPosition.First
    index == count - 1 -> GroupPosition.Last
    else -> GroupPosition.Middle
}

/** The search capsule. Same glass as the kit's, with the Catechism's tags and spoken names. */
@Composable
private fun CatSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    clearLabel: String,
    fieldTag: String,
    modifier: Modifier = Modifier
) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    val focus = LocalFocusManager.current
    val shape = design.shapes.field
    Row(
        modifier
            .fillMaxWidth()
            .padding(horizontal = design.spacing.gutter)
            .heightIn(min = 48.dp)
            .lumenGlass(shape, lifted = false)
            .semantics { contentDescription = placeholder }
            .padding(start = 16.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Outlined.Search, null, tint = p.textSecondary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Box(Modifier.weight(1f)) {
            if (value.isEmpty()) {
                Text(
                    placeholder,
                    style = styles.body,
                    color = p.textSecondary,
                    maxLines = com.example.ui.design.appMaxLines(1),
                    overflow = TextOverflow.Ellipsis
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = styles.body.copy(color = p.textPrimary),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focus.clearFocus() }),
                modifier = Modifier.fillMaxWidth().testTag(fieldTag)
            )
        }
        if (value.isNotEmpty()) {
            Box(
                Modifier
                    .size(48.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        role = Role.Button,
                        onClickLabel = clearLabel
                    ) { onValueChange("") }
                    .semantics { contentDescription = clearLabel }
                    .testTag("search_clear_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Cancel, null, tint = p.inkQuiet, modifier = Modifier.size(18.dp))
            }
        } else {
            Spacer(Modifier.width(12.dp))
        }
    }
}

// ----------------------------------------------------------------- index

private sealed interface CccSearch {
    data object Idle : CccSearch
    data object Busy : CccSearch
    data class Number(val n: Int) : CccSearch
    data object OutOfRange : CccSearch
    data class Results(val total: Int, val numbers: List<Int>) : CccSearch
}

private const val SEARCH_SHOWN = 50

@Composable
private fun CccIndexPage(
    repository: CatholicDataRepository,
    lang: AppLanguage,
    insets: PaddingValues,
    listState: LazyListState,
    query: String,
    onQueryChange: (String) -> Unit,
    lastRead: Int?,
    structure: CatechismStructure,
    onOpenReader: (CatechismOutlineSection, Int?) -> Unit,
    onOpenPart: (Int) -> Unit,
    onOpenCompendium: () -> Unit,
    onOpenFormulas: () -> Unit,
    onOpenUrl: (String) -> Unit,
    showSearch: Boolean = true
) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    val focus = LocalFocusManager.current
    val density = LocalDensity.current
    val topInset = insets.calculateTopPadding()
    val outline = repository.catechismOutline

    // Debounced, and off the main thread: the first query builds the trilingual
    // index, which would otherwise stall typing.
    val search by produceState<CccSearch>(CccSearch.Idle, query) {
        val q = query.trim()
        val number = parseParagraphQuery(q)
        when {
            q.isEmpty() -> value = CccSearch.Idle
            number != null -> value = if (number in 1..2865) CccSearch.Number(number) else CccSearch.OutOfRange
            else -> {
                delay(200)
                if (value is CccSearch.Idle || value is CccSearch.Number || value is CccSearch.OutOfRange) {
                    value = CccSearch.Busy
                }
                val scored = withContext(Dispatchers.Default) {
                    CatechismData.searchCatechismHybrid(q, cap = Int.MAX_VALUE)
                }
                value = CccSearch.Results(scored.size, scored.take(SEARCH_SHOWN).map { it.number })
            }
        }
    }

    // Typing the first letter brings the field to the top of the page, under
    // the bar, so the results have the room.
    val searching = query.isNotBlank()
    LaunchedEffect(searching) {
        if (searching && listState.firstVisibleItemIndex < 1) {
            listState.animateScrollToItem(1, -with(density) { (topInset + 8.dp).roundToPx() })
        }
    }

    val bottomPad = insets.calculateBottomPadding() + 24.dp
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = bottomPad)
    ) {
        item(key = "catechism_hero") {
            AppDetailHeader(
                title = lang.pick("Catecismo", "Catechism", "Catecismo"),
                assetPath = "heroes/lumen/catechism.jpg",
                meta = lang.pick("de la Iglesia Católica", "of the Catholic Church", "da Igreja Católica"),
                root = true,
                modifier = Modifier.testTag("catechism_hero_photo")
            )
        }
        if (showSearch) item(key = "ccc_search_row") {
            Column {
                Spacer(Modifier.height(20.dp))
                CatSearchField(
                    value = query,
                    onValueChange = onQueryChange,
                    placeholder = lang.pick(
                        "Buscar un tema o un número",
                        "Search a topic or number",
                        "Pesquisar tema ou número"
                    ),
                    clearLabel = lang.pick("Limpiar", "Clear", "Limpar"),
                    fieldTag = "ccc_search_input"
                )
            }
        }

        if (searching) {
            when (val s = search) {
                CccSearch.Idle -> Unit
                CccSearch.Busy -> item(key = "ccc_searching") {
                    Column(
                        Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            lang.pick("Buscando…", "Searching…", "A pesquisar…"),
                            style = styles.subhead,
                            color = p.textSecondary
                        )
                        Spacer(Modifier.height(12.dp))
                        AppProgressBar(0.35f, Modifier.widthIn(max = 120.dp), height = 3.dp)
                    }
                }

                is CccSearch.Number -> item(key = "ccc_search_number") {
                    Column(Modifier.padding(top = 20.dp)) {
                        NumberHitCard(repository, lang, s.n) { section ->
                            focus.clearFocus()
                            onOpenReader(section, s.n)
                        }
                    }
                }

                CccSearch.OutOfRange -> item(key = "ccc_search_range") {
                    EmptyHint(
                        title = lang.pick(
                            "Los párrafos van del 1 al 2865.",
                            "Paragraphs run from 1 to 2865.",
                            "Os parágrafos vão de 1 a 2865."
                        ),
                        body = null
                    )
                }

                is CccSearch.Results -> {
                    if (s.total == 0) {
                        item(key = "ccc_search_empty") {
                            AppEmptyState(
                                title = lang.pick(
                                    "Sin resultados para «${query.trim()}»",
                                    "No results for “${query.trim()}”",
                                    "Sem resultados para «${query.trim()}»"
                                ),
                                body = lang.pick(
                                    "Prueba con otra palabra o con un número del 1 al 2865.",
                                    "Try another word, or a number from 1 to 2865.",
                                    "Tente outra palavra ou um número de 1 a 2865."
                                ),
                                icon = Icons.Outlined.Search,
                                modifier = Modifier.testTag("ccc_search_empty"),
                                illustration = R.drawable.ill_empty_search
                            )
                        }
                    } else {
                        item(key = "ccc_search_results_header") {
                            val shown = s.numbers.size
                            val label = if (s.total > shown) {
                                lang.pick(
                                    "${s.total} resultados · se muestran $shown",
                                    "${s.total} results · showing $shown",
                                    "${s.total} resultados · mostrando $shown"
                                )
                            } else {
                                lang.pick(
                                    "${s.total} ${if (s.total == 1) "resultado" else "resultados"}",
                                    "${s.total} ${if (s.total == 1) "result" else "results"}",
                                    "${s.total} ${if (s.total == 1) "resultado" else "resultados"}"
                                )
                            }
                            Text(
                                label,
                                style = styles.footnote,
                                color = p.textSecondary,
                                modifier = Modifier
                                    .padding(horizontal = design.spacing.gutter)
                                    .padding(top = 20.dp, bottom = 10.dp)
                                    .testTag("catechism_search_count")
                            )
                        }
                        item(key = "ccc_search_paragraph_numbers") {
                            val tokens = remember(query) { queryTokens(query) }
                            AppListGroup(Modifier.testTag("catechism_search_paragraph_numbers")) {
                                s.numbers.forEachIndexed { i, n ->
                                    SearchResultRow(
                                        repository = repository,
                                        lang = lang,
                                        number = n,
                                        tokens = tokens,
                                        divider = i < s.numbers.lastIndex,
                                        onClick = {
                                            focus.clearFocus()
                                            repository.catechismSectionFor(n)?.let { onOpenReader(it, n) }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // ---- continue reading
            val last = lastRead?.let { n -> repository.catechismSectionFor(n)?.let { n to it } }
            if (last != null) {
                item(key = "catechism_continue") {
                    Column(Modifier.padding(top = 28.dp)) {
                        ContinueCard(lang, last.first, last.second) { onOpenReader(last.second, last.first) }
                    }
                }
            }

            // ---- contents
            item(key = "contents_header") {
                Spacer(Modifier.height(28.dp))
                CatSectionHeader(lang.pick("Contenido", "Contents", "Conteúdo"))
            }
            item(key = "contents_group") {
                val lastPart = lastRead?.let { n -> structure.nodes.indexOfFirst { n in it.range } }
                // Level 0 of the hierarchy: the Prologue and the four Parts. Each Part opens its own page, where
                // sections, chapters and articles unfold.
                AppListGroup(Modifier.testTag("ccc_index")) {
                    structure.nodes.forEachIndexed { part, node ->
                        val label = CatechismLabels.label(node, lang)
                        val range = CatechismLabels.rangeLabel(node.range, lang)
                        Box(Modifier.testTag("ccc_node_${node.id}")) {
                            CatRow(
                                title = node.title.get(lang),
                                subtitle = if (label != null) "$label · $range" else range,
                                leading = { NumeralWell(PartNumerals.getOrElse(part) { "" }) },
                                leadingWidth = 62.dp,
                                minHeight = 64.dp,
                                divider = part < structure.nodes.lastIndex,
                                trailing = if (lastPart == part) ({
                                    AppSeasonDot(p.accent, size = 8.dp)
                                }) else null,
                                onClick = {
                                    if (part == 0) onOpenReader(outline.first(), null) else onOpenPart(part)
                                },
                                modifier = Modifier.testTag("catechism_part_$part")
                            )
                        }
                    }
                }
            }

            // ---- compendium and formulas
            item(key = "study_header") {
                Spacer(Modifier.height(28.dp))
                CatSectionHeader(
                    lang.pick("Compendio y fórmulas", "Compendium and formulas", "Compêndio e fórmulas")
                )
            }
            item(key = "study_group") {
                AppListGroup {
                    CatRow(
                        title = CatechismCompendiumData.editorialTitle.get(lang),
                        subtitle = lang.pick("Resúmenes editoriales", "Editorial summaries", "Resumos editoriais"),
                        leadingIcon = Icons.Outlined.QuestionAnswer,
                        minHeight = 64.dp,
                        onClick = onOpenCompendium,
                        modifier = Modifier.testTag("catechism_open_compendium")
                    )
                    CatRow(
                        title = lang.pick(
                            "Fórmulas de la doctrina católica",
                            "Formulas of Catholic doctrine",
                            "Fórmulas da doutrina católica"
                        ),
                        subtitle = lang.pick(
                            "Mandamientos, preceptos, dones, virtudes, obras de misericordia",
                            "Commandments, precepts, gifts, virtues, works of mercy",
                            "Mandamentos, preceitos, dons, virtudes, obras de misericórdia"
                        ),
                        leadingIcon = Icons.Outlined.Checklist,
                        minHeight = 64.dp,
                        divider = false,
                        onClick = onOpenFormulas,
                        modifier = Modifier.testTag("catechism_open_formulas")
                    )
                }
            }

            // ---- official text
            item(key = "official_header") {
                Spacer(Modifier.height(28.dp))
                CatSectionHeader(lang.pick("Texto oficial", "Official text", "Texto oficial"))
            }
            item(key = "official_group") {
                OfficialTexts(repository, lang, onOpenUrl)
            }

            item(key = "offline_note") {
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter).padding(top = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        lang.pick(
                            "Texto íntegro de los 2865 párrafos, disponible sin conexión.",
                            "The complete text of all 2865 paragraphs, available offline.",
                            "Texto integral dos 2865 parágrafos, disponível offline."
                        ),
                        style = styles.footnote,
                        color = p.textSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        lang.pick(
                            "Ilustración: «La disputa del Santísimo Sacramento», Rafael (1509–1510).",
                            "Illustration: “Disputation of the Holy Sacrament,” Raphael (1509–1510).",
                            "Ilustração: «A Disputa do Santíssimo Sacramento», Rafael (1509–1510)."
                        ),
                        style = styles.caption,
                        color = p.textSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyHint(title: String, body: String?) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    Column(
        Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, style = styles.subhead, color = p.textSecondary, textAlign = TextAlign.Center)
        if (body != null) {
            Spacer(Modifier.height(6.dp))
            Text(body, style = styles.footnote, color = p.textSecondary, textAlign = TextAlign.Center)
        }
    }
}

/** The paragraph text for a § in the reader's language, as displayed. */
private fun cleanParagraph(repository: CatholicDataRepository, number: Int, lang: AppLanguage): String? =
    repository.catechismParagraphText(number, lang)?.let { cccDisplayText(it, lang) }?.takeIf { it.isNotBlank() }

@Composable
private fun NumberHitCard(
    repository: CatholicDataRepository,
    lang: AppLanguage,
    number: Int,
    onOpen: (CatechismOutlineSection) -> Unit
) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    val section = repository.catechismSectionFor(number) ?: return
    val snippet = remember(number, lang) {
        cleanParagraph(repository, number, lang)?.let { buildSnippet(it, emptyList(), 130).text }
    }
    AppGlassSurface(
        Modifier
            .padding(horizontal = design.spacing.gutter)
            .fillMaxWidth()
            .testTag("catechism_search_result_$number"),
        onClick = { onOpen(section) },
        contentPadding = PaddingValues(design.spacing.cardPadding)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    lang.pick("Ir al § $number", "Go to § $number", "Ir para § $number"),
                    style = styles.headline,
                    color = p.textPrimary
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    section.title.get(lang) + " · " + section.partTitle.get(lang),
                    style = styles.footnote,
                    color = p.textSecondary
                )
                if (snippet != null) {
                    Spacer(Modifier.height(10.dp))
                    Text(snippet, style = styles.callout, color = p.textSecondary, maxLines = com.example.ui.design.appMaxLines(2), overflow = TextOverflow.Ellipsis)
                }
            }
            Spacer(Modifier.width(12.dp))
            AppChevron()
        }
    }
}

@Composable
private fun SearchResultRow(
    repository: CatholicDataRepository,
    lang: AppLanguage,
    number: Int,
    tokens: List<String>,
    divider: Boolean,
    onClick: () -> Unit
) {
    val styles = LocalAppTextStyles.current
    val p = LocalAppDesign.current.palette
    val section = repository.catechismSectionFor(number)
    val snippet = remember(number, lang, tokens) {
        cleanParagraph(repository, number, lang)?.let { buildSnippet(it, tokens) }
    }
    val inkStyle = SpanStyle(color = p.textPrimary, fontWeight = FontWeight.SemiBold)
    val text = remember(snippet, p.textPrimary) {
        snippet?.let { s ->
            buildAnnotatedString {
                append(s.text)
                s.highlights.forEach { addStyle(inkStyle, it.first, it.last + 1) }
            }
        }
    }
    CatRowShell(
        onClick = onClick,
        divider = divider,
        minHeight = 64.dp,
        modifier = Modifier.testTag("catechism_search_result_$number")
    ) {
        Text(
            buildString {
                append("§ $number")
                if (section != null) append(" · ").append(section.title.get(lang))
            },
            style = styles.caption,
            color = p.textSecondary,
            maxLines = com.example.ui.design.appMaxLines(1),
            overflow = TextOverflow.Ellipsis
        )
        if (text != null) {
            Spacer(Modifier.height(4.dp))
            Text(text, style = styles.callout, color = p.textSecondary, maxLines = com.example.ui.design.appMaxLines(4), overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun ContinueCard(
    lang: AppLanguage,
    number: Int,
    section: CatechismOutlineSection,
    onClick: () -> Unit
) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    val part = CccStructure.sectionFor(number)?.part ?: 0
    val progress = (number - section.firstNumber + 1f) / section.paragraphCount.coerceAtLeast(1)
    // The index's one featured card (CATHOLIC1.md §5.3).
    AppCard(
        modifier = Modifier.padding(horizontal = design.spacing.gutter).testTag("catechism_continue"),
        onClick = onClick,
        featured = true
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppIconWell(Icons.Outlined.MenuBook, tint = p.accent)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    lang.pick("Continuar la lectura", "Continue reading", "Continuar a leitura"),
                    style = styles.footnote,
                    color = p.textSecondary
                )
                Spacer(Modifier.height(2.dp))
                Text(section.title.get(lang), style = styles.headline, color = p.textPrimary, modifier = Modifier.semantics { heading() })
                Spacer(Modifier.height(2.dp))
                Text(
                    "§ $number · " + CccStructure.ordinal(part, lang),
                    style = styles.footnote,
                    color = p.textSecondary
                )
                Spacer(Modifier.height(12.dp))
                AppProgressBar(progress, color = p.accent, height = 3.dp)
            }
            Spacer(Modifier.width(12.dp))
            AppChevron()
        }
    }
}

/** The Prologue and the four Parts, as the printed book numbers them. */
private val PartNumerals = listOf("P", "I", "II", "III", "IV")

/** A 48 dp sunken well holding a part's numeral, the same well as the rows' icons (§5.3). */
@Composable
private fun NumeralWell(numeral: String) {
    val design = LocalAppDesign.current
    val p = design.palette
    Box(
        Modifier.size(48.dp).background(p.sunken, RoundedCornerShape(16.dp)).clearAndSetSemantics { },
        contentAlignment = Alignment.Center
    ) {
        Text(numeral, style = LocalAppTextStyles.current.headline, color = if (design.isDark) p.textPrimary else p.brand)
    }
}

@Composable
private fun OfficialTexts(
    repository: CatholicDataRepository,
    lang: AppLanguage,
    onOpenUrl: (String) -> Unit
) {
    val p = LocalAppDesign.current.palette
    val ownName = lang.pick("Español", "English", "Português")
    val links = repository.officialVaticanLinks
    val own = links.firstOrNull { it.language == ownName } ?: links.firstOrNull() ?: return
    val others = links.filter { it !== own }
    var expanded by rememberSaveable { mutableStateOf(false) }
    val outward: @Composable () -> Unit = {
        Icon(Icons.AutoMirrored.Outlined.OpenInNew, null, tint = p.textSecondary, modifier = Modifier.size(18.dp))
    }
    AppListGroup {
        CatRow(
            title = lang.pick("Catecismo en vatican.va", "Catechism on vatican.va", "Catecismo em vatican.va"),
            subtitle = lang.pick("Texto completo · §§ 1–2865", "Complete text · §§ 1–2865", "Texto completo · §§ 1–2865"),
            trailing = outward,
            chevron = false,
            onClick = { onOpenUrl(own.catechismUrl) },
            modifier = Modifier.testTag("catechism_source_ccc")
        )
        CatRow(
            title = lang.pick("Compendio en vatican.va", "Compendium on vatican.va", "Compêndio em vatican.va"),
            subtitle = lang.pick(
                "598 preguntas y respuestas",
                "598 questions and answers",
                "598 perguntas e respostas"
            ),
            trailing = outward,
            chevron = false,
            onClick = { onOpenUrl(own.compendiumUrl) },
            modifier = Modifier.testTag("catechism_source_compendium")
        )
        CatRow(
            title = lang.pick("Otros idiomas", "Other languages", "Outros idiomas"),
            trailing = {
                Icon(
                    if (expanded) Icons.Outlined.KeyboardArrowUp else Icons.Outlined.KeyboardArrowDown,
                    null,
                    tint = p.textSecondary,
                    modifier = Modifier.size(22.dp)
                )
            },
            chevron = false,
            divider = expanded,
            onClick = { expanded = !expanded },
            modifier = Modifier.testTag("catechism_source_languages")
        )
        if (expanded) {
            others.forEachIndexed { i, link ->
                val code = when (link.language) {
                    "Español" -> "es"
                    "English" -> "en"
                    else -> "pt"
                }
                CatRow(
                    title = link.language,
                    subtitle = lang.pick(
                        "Catecismo, texto completo",
                        "Catechism, complete text",
                        "Catecismo, texto completo"
                    ),
                    trailing = outward,
                    chevron = false,
                    divider = i < others.lastIndex,
                    onClick = { onOpenUrl(link.catechismUrl) },
                    modifier = Modifier.testTag("catechism_source_lang_$code")
                )
            }
        }
    }
}

// ------------------------------------------------------------------ part

/** One visible row of a part's tree: a node, or the "Read" entry that opens a node's whole range. */
private data class CccTreeRow(val node: CatechismNode, val level: Int, val read: Boolean = false)

/**
 * The rows showing now: the part's own "Read" entry, then its sections; a node that is open lists its own
 * "Read" entry and then its children, one step further in.
 */
private fun cccTreeRows(root: CatechismNode, expanded: Set<String>): List<CccTreeRow> = buildList {
    add(CccTreeRow(root, 0, read = true))
    fun walk(parent: CatechismNode, level: Int) {
        for (child in parent.children) {
            add(CccTreeRow(child, level))
            if (child.children.isNotEmpty() && child.id in expanded) {
                add(CccTreeRow(child, level + 1, read = true))
                walk(child, level + 1)
            }
        }
    }
    walk(root, 1)
}

@Composable
private fun CccPartPage(
    repository: CatholicDataRepository,
    structure: CatechismStructure,
    lang: AppLanguage,
    insets: PaddingValues,
    part: Int,
    lastRead: Int?,
    expanded: Set<String>,
    listState: LazyListState,
    onToggle: (String) -> Unit,
    onOpenNode: (CatechismNode) -> Unit,
    onOpenReader: (CatechismOutlineSection, Int?) -> Unit
) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    val safePart = part.coerceIn(1, 4)
    val root = structure.nodes.getOrNull(safePart) ?: structure.nodes.last()
    val title = root.title.get(lang)
    AppInlineTitle(title)

    val description = repository.catechismParts.getOrNull(safePart - 1)?.description?.get(lang)
    val key = remember(safePart) {
        repository.catechismParts.getOrNull(safePart - 1)
            ?.sections?.flatMap { it.chapters }?.flatMap { it.articles }.orEmpty()
    }
    val rows = remember(root, expanded) { cccTreeRows(root, expanded) }

    LazyColumn(
        Modifier.fillMaxSize(),
        state = listState,
        contentPadding = PaddingValues(
            top = insets.calculateTopPadding() + 4.dp,
            bottom = insets.calculateBottomPadding() + 24.dp
        )
    ) {
        item(key = "part_title") {
            MeasureColumn {
                Column(Modifier.padding(horizontal = design.spacing.gutter)) {
                    Text(
                        listOfNotNull(CatechismLabels.label(root, lang), CatechismLabels.rangeLabel(root.range, lang))
                            .joinToString(" · "),
                        style = styles.eyebrow,
                        color = p.textSecondary
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        title,
                        style = styles.title1,
                        color = p.textPrimary,
                        modifier = Modifier.semantics { heading() }
                    )
                    if (!description.isNullOrBlank()) {
                        Spacer(Modifier.height(12.dp))
                        Text(description, style = styles.callout, color = p.textSecondary)
                    }
                }
            }
        }

        item(key = "part_tree") {
            Spacer(Modifier.height(28.dp))
            CatSectionHeader(lang.pick("Contenido", "Contents", "Conteúdo"))
            AppListGroup(Modifier.testTag("ccc_tree")) {
                rows.forEachIndexed { i, row ->
                    CccTreeRowView(
                        row = row,
                        lang = lang,
                        lastRead = lastRead,
                        open = row.node.id in expanded,
                        divider = i < rows.lastIndex,
                        onToggle = onToggle,
                        onOpenNode = onOpenNode
                    )
                }
            }
        }

        if (key.isNotEmpty()) {
            item(key = "key_paragraphs") {
                Spacer(Modifier.height(32.dp))
                CatSectionHeader(lang.pick("Párrafos clave", "Key paragraphs", "Parágrafos-chave"))
                AppListGroup {
                    key.forEachIndexed { i, article ->
                        val n = article.cccNumber
                        val opening = remember(n, lang) {
                            cleanParagraph(repository, n, lang)?.let { buildSnippet(it, emptyList(), 90).text }
                        }
                        CatRow(
                            title = article.title.get(lang),
                            subtitle = "§ $n" + (opening?.let { " · $it" } ?: ""),
                            minHeight = 64.dp,
                            divider = i < key.lastIndex,
                            onClick = {
                                repository.catechismSectionFor(n)?.let { onOpenReader(it, n) }
                            },
                            modifier = Modifier.testTag("catechism_key_$n")
                        )
                    }
                }
            }
        }
    }
}

/** A row of the contents tree: opens/closes when the node has children, reads when it is a leaf or a "Read" entry. */
@Composable
private fun CccTreeRowView(
    row: CccTreeRow,
    lang: AppLanguage,
    lastRead: Int?,
    open: Boolean,
    divider: Boolean,
    onToggle: (String) -> Unit,
    onOpenNode: (CatechismNode) -> Unit
) {
    val p = LocalAppDesign.current.palette
    val node = row.node
    val indent = ((row.level - 1).coerceAtLeast(0) * 14).dp
    val range = CatechismLabels.rangeLabel(node.range, lang)
    if (row.read) {
        CatRow(
            title = lang.pick("Leer", "Read", "Ler"),
            subtitle = range + " · " + node.paragraphCount.paragraphs(lang),
            leadingIcon = Icons.Outlined.MenuBook,
            minHeight = 52.dp,
            divider = divider,
            indent = indent,
            onClick = { onOpenNode(node) },
            modifier = Modifier.testTag("ccc_read_${node.id}")
        )
        return
    }
    val label = CatechismLabels.label(node, lang)
    val expandable = node.children.isNotEmpty()
    val here = lastRead != null && lastRead in node.range && !(expandable && open)
    val stateText = lang.pick(
        if (open) "Desplegado" else "Plegado",
        if (open) "Expanded" else "Collapsed",
        if (open) "Expandido" else "Recolhido"
    )
    CatRow(
        title = node.title.get(lang),
        subtitle = if (label != null) "$label · $range" else range,
        minHeight = 64.dp,
        divider = divider,
        indent = indent,
        chevron = !expandable,
        trailing = if (expandable || here) ({
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (here) {
                    AppSeasonDot(p.accent, size = 8.dp)
                    Spacer(Modifier.width(8.dp))
                }
                if (expandable) {
                    Icon(
                        if (open) Icons.Outlined.KeyboardArrowUp else Icons.Outlined.KeyboardArrowDown,
                        null,
                        tint = p.textSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }) else null,
        onClick = { if (expandable) onToggle(node.id) else onOpenNode(node) },
        modifier = Modifier
            .testTag("ccc_node_${node.id}")
            .then(if (expandable) Modifier.semantics { stateDescription = stateText } else Modifier)
    )
}

// ---------------------------------------------------------------- reader

@Composable
private fun CccReaderPage(
    repository: CatholicDataRepository,
    structure: CatechismStructure,
    lang: AppLanguage,
    insets: PaddingValues,
    section: CatechismOutlineSection,
    focus: Int?,
    onOpenSection: (CatechismOutlineSection, Int?) -> Unit,
    onOpenPart: (part: Int, path: List<String>) -> Unit,
    onIndex: () -> Unit,
    onOpenBible: ((bookId: String, chapter: Int, verse: Int?) -> Unit)? = null
) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    val context = LocalContext.current
    val density = LocalDensity.current
    val book = CccStructure.sectionFor(section.firstNumber)
    val count = section.paragraphCount
    // A range that is not one of the outline's sections was opened from the tree: its own label heads it.
    val fromTree = remember(section) { repository.catechismOutline.none { it == section } }
    val previous = remember(section) { neighbourSection(repository, structure, section, forward = false) }
    val next = remember(section) { neighbourSection(repository, structure, section, forward = true) }
    val sectionTitle = section.title.get(lang)

    AppHideTabBar(true)
    AppInlineTitle(sectionTitle)

    val listState = rememberLazyListState()
    var ready by remember(section.firstNumber, focus) { mutableStateOf(focus == null) }
    LaunchedEffect(section.firstNumber, focus) {
        if (focus != null && focus in section.numbers) {
            listState.scrollToItem(focus - section.firstNumber + 1)
            // Clear the compact bar and the pinned place line above the text.
            listState.scrollBy(-with(density) { (insets.calculateTopPadding() + 72.dp).toPx() })
        }
        ready = true
    }

    // Item 0 is the section header; paragraphs are items 1..count.
    val currentNumber by remember(section.firstNumber) {
        derivedStateOf {
            (section.firstNumber + listState.firstVisibleItemIndex - 1)
                .coerceIn(section.firstNumber, section.lastNumber)
        }
    }

    // The place of the paragraph at the top of the page; only a change of division recomposes the strip.
    // The first paragraph whose middle is on the page, so a paragraph that only peeks in at the top is not "it".
    val crumbNumber by remember(section.firstNumber) {
        derivedStateOf {
            val info = listState.layoutInfo
            val hit = info.visibleItemsInfo.firstOrNull {
                it.index in 1..count && it.offset + it.size / 2 >= info.viewportStartOffset
            }
            hit?.let { section.firstNumber + it.index - 1 } ?: currentNumber
        }
    }
    val deepestId by remember(structure) { derivedStateOf { structure.deepestNode(crumbNumber)?.id } }
    val path = remember(deepestId) { structure.breadcrumb(crumbNumber) }

    // Where the reader is, kept for "Continue reading": a second after it
    // settles, and at once on leaving.
    val latestNumber by rememberUpdatedState(currentNumber)
    LaunchedEffect(currentNumber) {
        delay(1000)
        saveLastParagraph(context, currentNumber)
    }
    DisposableEffect(section.firstNumber) {
        onDispose { saveLastParagraph(context, latestNumber) }
    }

    var sheet by remember { mutableIntStateOf(0) }
    val dockInset = appDockInset()
    val topInset = insets.calculateTopPadding()

    val progressLabel = "§ $currentNumber · " + lang.pick(
        "${currentNumber - section.firstNumber + 1} de $count · §§ ${section.firstNumber}–${section.lastNumber}",
        "${currentNumber - section.firstNumber + 1} of $count · §§ ${section.firstNumber}–${section.lastNumber}",
        "${currentNumber - section.firstNumber + 1} de $count · §§ ${section.firstNumber}–${section.lastNumber}"
    )
    val progressState = lang.pick("Progreso de la lectura", "Reading progress", "Progresso da leitura")
    val barVisible by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 300 }
    }

    val breadcrumb: @Composable () -> Unit = {
        CccBreadcrumb(
            path = path,
            lang = lang,
            onOpenPart = {
                val part = structure.nodes.indexOf(path.first())
                onOpenPart(part, path.map { it.id })
            }
        )
    }
    // Under the common banner the place in the book reads with the title; once the banner has
    // scrolled away it pins under the compact bar, on the canvas, with the reading line.
    val pinned by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 } }
    val sheetWidth = readingSheetWidth()

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().testTag("catechism_reader_scroll").graphicsLayer { alpha = if (ready) 1f else 0f },
            contentPadding = PaddingValues(top = 0.dp, bottom = dockInset + 104.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item(key = "paragraph_range_title") {
                ReaderHeader(
                    lang = lang,
                    section = section,
                    book = book,
                    treeLabel = if (fromTree) structure.nodeForRange(section.firstNumber, section.lastNumber)
                        ?.let { CatechismLabels.label(it, lang) } else null,
                    breadcrumb = breadcrumb,
                    hasBreadcrumb = path.isNotEmpty(),
                    onOpenBible = onOpenBible
                )
            }
            items(count, key = { "paragraph_${section.firstNumber + it}" }) { offset ->
                val number = section.firstNumber + offset
                ParagraphBlock(
                    repository = repository,
                    lang = lang,
                    number = number,
                    focused = focus == number,
                    position = catGroupPosition(offset, count),
                    sheetWidth = sheetWidth,
                    onOpenBible = onOpenBible
                )
            }
            item(key = "paragraph_navigation") {
                ReaderFooter(
                    lang = lang,
                    previous = previous,
                    next = next,
                    onOpenSection = { onOpenSection(it, null) },
                    onIndex = onIndex
                )
            }
        }
      Column(Modifier.fillMaxWidth().padding(top = topInset).then(if (pinned) Modifier.background(p.canvas) else Modifier)) {
        if (pinned) breadcrumb()
        // The reading line, under the breadcrumb, once the page has scrolled.
        Box(
            Modifier
                .fillMaxWidth()
                .height(2.dp)
                .graphicsLayer { alpha = if (barVisible) 1f else 0f }
                .semantics {
                    contentDescription = progressLabel
                    stateDescription = progressState
                }
                .testTag("catechism_reading_progress")
                .background(p.separator)
        ) {
            Box(
                Modifier
                    .fillMaxWidth(((currentNumber - section.firstNumber + 1f) / count).coerceIn(0f, 1f))
                    .height(2.dp)
                    .background(p.accent)
                    .testTag("catechism_chapter_progress")
            )
        }
      }

        AppActionBar(
            Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = dockInset + 12.dp)
        ) {
            AppActionBarItem(
                icon = Icons.AutoMirrored.Outlined.FormatListBulleted,
                contentDescription = lang.pick("Contenido", "Contents", "Conteúdo"),
                onClick = { sheet = 1 },
                tag = "catechism_contents_button"
            )
            AppActionBarItem(
                icon = Icons.Outlined.TextFields,
                contentDescription = lang.pick("Tamaño del texto", "Text size", "Tamanho do texto"),
                onClick = { sheet = 2 },
                tag = "catechism_appearance_button"
            )
        }
    }

    when (sheet) {
        1 -> ContentsSheet(
            repository = repository,
            lang = lang,
            current = section,
            onDismiss = { sheet = 0 },
            onOpenSection = { sheet = 0; onOpenSection(it, null) },
            onGoTo = { n ->
                sheet = 0
                repository.catechismSectionFor(n)?.let { onOpenSection(it, n) }
            },
            onIndex = { sheet = 0; onIndex() }
        )

        2 -> ReaderAppearanceSheet(lang) { sheet = 0 }
    }
}

/**
 * Where the paragraph at the top of the page sits in the book: "Parte 2 › Sección 2 › Capítulo 1 › Artículo 1"
 * and, under it, the title of that division. It follows the scroll; tapping it opens the part's index, unfolded
 * to this place.
 */
@Composable
private fun CccBreadcrumb(
    path: List<CatechismNode>,
    lang: AppLanguage,
    onOpenPart: (CatechismNode) -> Unit
) {
    if (path.isEmpty()) return
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    val last = path.last()
    val segments = path.map { CatechismLabels.shortLabel(it, lang) ?: it.title.get(lang) }
    val trail = remember(segments, p.textPrimary) {
        buildAnnotatedString {
            segments.forEachIndexed { i, text ->
                if (i > 0) append(" › ")
                if (i == segments.lastIndex) withStyle(SpanStyle(color = p.textPrimary, fontWeight = FontWeight.SemiBold)) { append(text) }
                else append(text)
            }
        }
    }
    val title = last.title.get(lang).takeIf { CatechismLabels.shortLabel(last, lang) != null }
    val spoken = lang.pick("Ubicación", "Location", "Localização") + ": " +
        segments.joinToString(", ") + (title?.let { " · $it" } ?: "")
    val canOpen = path.first().kind == CatechismNodeKind.PART
    Box(
        Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { contentDescription = spoken }
            .testTag("ccc_breadcrumb"),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            Modifier
                .widthIn(max = design.spacing.readingMaxWidth + design.spacing.gutter * 2)
                .fillMaxWidth()
                .then(
                    if (canOpen) Modifier
                        .heightIn(min = 44.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Button,
                            onClickLabel = lang.pick(
                                "Volver al índice del Catecismo",
                                "Back to the Catechism index",
                                "Voltar ao índice do Catecismo"
                            )
                        ) { onOpenPart(path.first()) }
                        .testTag("back_to_catechism_outline")
                    else Modifier
                )
                .padding(horizontal = design.spacing.gutter, vertical = 6.dp)
        ) {
            Text(trail, style = styles.caption, color = p.textSecondary, maxLines = com.example.ui.design.appMaxLines(2), overflow = TextOverflow.Ellipsis)
            if (title != null) {
                Text(title, style = styles.footnote, color = p.textSecondary, maxLines = com.example.ui.design.appMaxLines(2), overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

/** The title block that scrolls with the text: the common detail banner, the title in `title1` under it, then the place. */
@Composable
private fun ReaderHeader(
    lang: AppLanguage,
    section: CatechismOutlineSection,
    book: CccBookSection?,
    /** "Artículo 1", "Capítulo segundo"… when the range is a node of the tree; replaces the part line. */
    treeLabel: String?,
    breadcrumb: @Composable () -> Unit,
    hasBreadcrumb: Boolean = true,
    onOpenBible: ((bookId: String, chapter: Int, verse: Int?) -> Unit)? = null
) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    val part = book?.part ?: 0
    val crumb = treeLabel ?: buildString {
        append(CccStructure.ordinal(part, lang))
        if (book != null && part != 0) append(" · ").append(book.title.get(lang))
    }
    val refsLabel = lang.pick("Referencias cruzadas", "Cross-references", "Referências cruzadas")
    Column(Modifier.fillMaxWidth()) {
        // The breadcrumb under the title already names the place; the part line only stands in without one.
        AppDetailHeader(title = section.title.get(lang), eyebrow = if (hasBreadcrumb) null else crumb, titleTag = "catechism_reader_title")
        MeasureColumn {
            breadcrumb()
            Column(Modifier.padding(horizontal = design.spacing.gutter).padding(top = 2.dp, bottom = 20.dp)) {
                Text(
                    "§§ ${section.firstNumber}–${section.lastNumber} · " + section.paragraphCount.paragraphs(lang),
                    style = styles.footnote,
                    color = p.textSecondary
                )
                if (section.biblicalReferences.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Box(Modifier.testTag("catechism_cross_references_${section.firstNumber}")) {
                        val links = rememberCitationLinks(onOpenBible)
                        val keyScripture = remember(section.biblicalReferences, lang, links) {
                            buildAnnotatedString {
                                append(lang.pick("Escritura clave: ", "Key Scripture: ", "Escritura-chave: "))
                                appendCitation(section.biblicalReferences, links)
                            }
                        }
                        Text(
                            keyScripture,
                            style = styles.footnote,
                            color = p.textSecondary,
                            modifier = Modifier
                                .semantics {
                                    contentDescription = "$refsLabel: ${section.biblicalReferences}"
                                }
                                .testTag("catechism_cross_references")
                        )
                    }
                }
            }
        }
    }
}

/**
 * One paragraph: the § number set inline as a lead-in, the text in the
 * reader's font, citations in the quieter ink. The focused paragraph (deep
 * link, search hit) carries an accent bar in the gutter and a wash that fades.
 */
@Composable
private fun ParagraphBlock(
    repository: CatholicDataRepository,
    lang: AppLanguage,
    number: Int,
    focused: Boolean,
    position: GroupPosition = GroupPosition.Single,
    sheetWidth: Dp = Dp.Unspecified,
    onOpenBible: ((bookId: String, chapter: Int, verse: Int?) -> Unit)? = null
) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    val density = LocalDensity.current
    val accent = p.accent
    val wash = remember(number) { Animatable(if (focused) 1f else 0f) }
    LaunchedEffect(focused) {
        if (focused) {
            delay(1200)
            wash.animateTo(0f, tween(if (design.reduceMotion) 0 else 300))
        }
    }
    val clean = remember(number, lang) { cleanParagraph(repository, number, lang) }
    val numberStyle = SpanStyle(
        fontSize = styles.footnote.fontSize,
        fontWeight = FontWeight.SemiBold,
        color = p.accent,
        fontFeatureSettings = "tnum"
    )
    val citationStyle = SpanStyle(color = p.textSecondary)
    val links = rememberCitationLinks(onOpenBible)
    val text = remember(clean, p.textSecondary, p.accent, styles.footnote.fontSize, links) {
        clean?.let { buildParagraphText(number, it, numberStyle, citationStyle, links) }
    }
    val currentLabel = lang.pick(
        "Párrafo actual § $number",
        "Current paragraph § $number",
        "Parágrafo atual § $number"
    )
    // One opaque reading sheet across the section: each paragraph is a slice of it.
    val first = position == GroupPosition.First || position == GroupPosition.Single
    val last = position == GroupPosition.Last || position == GroupPosition.Single
    Box(
        Modifier
            .widthIn(max = sheetWidth)
            .groupedItem(position)
            .padding(top = if (first) 12.dp else 0.dp, bottom = if (last) 12.dp else 0.dp)
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .drawBehind {
                    if (focused) {
                        val a = wash.value
                        if (a > 0f) {
                            drawRoundRect(
                                color = p.textPrimary.copy(alpha = 0.07f * a),
                                topLeft = Offset(8.dp.toPx(), 2.dp.toPx()),
                                size = Size(size.width - 16.dp.toPx(), size.height - 4.dp.toPx()),
                                cornerRadius = CornerRadius(14.dp.toPx())
                            )
                        }
                        drawRoundRect(
                            color = accent,
                            topLeft = Offset(6.dp.toPx(), 8.dp.toPx()),
                            size = Size(3.dp.toPx(), size.height - 16.dp.toPx()),
                            cornerRadius = CornerRadius(1.5.dp.toPx())
                        )
                    }
                }
                .semantics { if (focused) contentDescription = currentLabel }
                .testTag("catechism_article_$number")
                .padding(horizontal = SheetInset, vertical = 8.dp)
        ) {
            if (text != null) {
                Text(text, style = styles.reading, color = p.textPrimary)
            } else {
                Text(
                    "§ $number · " + lang.pick(
                        "Texto no disponible en este idioma",
                        "Text not available in this language",
                        "Texto não disponível neste idioma"
                    ),
                    style = styles.footnote,
                    color = p.textSecondary
                )
            }
        }
    }
}

/** Previous and next section, like the end of a chapter in a book. */
@Composable
private fun ReaderFooter(
    lang: AppLanguage,
    previous: CatechismOutlineSection?,
    next: CatechismOutlineSection?,
    onOpenSection: (CatechismOutlineSection) -> Unit,
    onIndex: () -> Unit
) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    MeasureColumn {
        Column(Modifier.padding(horizontal = design.spacing.gutter).padding(top = 28.dp)) {
            if (previous != null) {
                val label = lang.pick("Anterior", "Previous", "Anterior") + ": " + previous.title.get(lang)
                Row(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp)
                        .lumenPress({ onOpenSection(previous) }, 0.98f)
                        .semantics {
                            contentDescription = lang.pick(
                                "Ir a la sección anterior: ${previous.title.get(lang)}",
                                "Go to the previous section: ${previous.title.get(lang)}",
                                "Ir para a secção anterior: ${previous.title.get(lang)}"
                            )
                        }
                        .testTag("paragraph_prev_button"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.AutoMirrored.Outlined.ArrowBackIos,
                        null,
                        tint = p.textSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(label, style = styles.subhead, color = p.textSecondary, modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(12.dp))
            }
            if (next != null) {
                AppGlassSurface(
                    Modifier
                        .fillMaxWidth()
                        .semantics {
                            contentDescription = lang.pick(
                                "Ir a la sección siguiente: ${next.title.get(lang)}",
                                "Go to the next section: ${next.title.get(lang)}",
                                "Ir para a secção seguinte: ${next.title.get(lang)}"
                            )
                        }
                        .testTag("paragraph_next_button"),
                    onClick = { onOpenSection(next) },
                    contentPadding = PaddingValues(design.spacing.cardPadding)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                lang.pick("Siguiente", "Next", "Seguinte"),
                                style = styles.caption,
                                color = p.textSecondary
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(next.title.get(lang), style = styles.headline, color = p.textPrimary, modifier = Modifier.semantics { heading() })
                            Spacer(Modifier.height(2.dp))
                            Text(
                                "§§ ${next.firstNumber}–${next.lastNumber}",
                                style = styles.footnote,
                                color = p.textSecondary
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        AppChevron()
                    }
                }
            } else {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        lang.pick("Fin del Catecismo", "End of the Catechism", "Fim do Catecismo"),
                        style = styles.headline,
                        color = p.textPrimary
                    )
                    Spacer(Modifier.height(14.dp))
                    AppSecondaryCapsule(
                        label = lang.pick("Volver al índice", "Back to the index", "Voltar ao índice"),
                        onClick = onIndex,
                        tag = "catechism_back_to_index"
                    )
                }
            }
        }
    }
}

/** The shared "Aa" sheet (size and font), fed with the stored preferences. */
@Composable
private fun ReaderAppearanceSheet(lang: AppLanguage, onDismiss: () -> Unit) {
    val store = LocalPreferencesStore.current
    val prefs by remember(store) { store?.preferences ?: flowOf(null) }
        .collectAsState(initial = null as UserPreferences?)
    AppReadingSettingsSheet(
        currentScale = prefs?.fontSizeScale ?: 1f,
        currentFontId = prefs?.fontFamilyChoice ?: "",
        onDismiss = onDismiss,
        labels = ReadingSheetLabels(
            title = lang.pick("Texto", "Text", "Texto"),
            size = lang.pick("Tamaño", "Size", "Tamanho"),
            font = lang.pick("Tipografía", "Typeface", "Tipografia"),
            defaultFont = lang.pick("Predeterminada", "Default", "Padrão")
        )
    )
}

/** Contents of the book: a part at a time, plus "go to §". */
@Composable
private fun ContentsSheet(
    repository: CatholicDataRepository,
    lang: AppLanguage,
    current: CatechismOutlineSection,
    onDismiss: () -> Unit,
    onOpenSection: (CatechismOutlineSection) -> Unit,
    onGoTo: (Int) -> Unit,
    onIndex: () -> Unit
) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    val currentPart = CccStructure.sectionFor(current.firstNumber)?.part ?: 0
    var chosen by remember { mutableIntStateOf(currentPart) }
    var goTo by remember { mutableStateOf("") }
    var invalid by remember { mutableStateOf(false) }
    val sections = repository.catechismOutline.filter {
        (CccStructure.sectionFor(it.firstNumber)?.part ?: 0) == chosen
    }
    fun submit() {
        val n = goTo.toIntOrNull()
        if (n != null && n in 1..2865) onGoTo(n) else invalid = true
    }

    AppSheet(
        onDismiss = onDismiss,
        title = lang.pick("Contenido", "Contents", "Conteúdo"),
        tag = "catechism_contents_sheet"
    ) {
        AppFilterChips(
            options = listOf(lang.pick("Prólogo", "Prologue", "Prólogo"), "I", "II", "III", "IV"),
            selectedIndex = chosen,
            onSelect = { chosen = it }
        )
        Spacer(Modifier.height(10.dp))
        if (chosen != 0) {
            Text(
                CccStructure.partTitles[chosen].get(lang),
                style = styles.footnote,
                color = p.textSecondary,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
            )
        }
        AppListGroup {
            sections.forEachIndexed { i, section ->
                val isCurrent = section.firstNumber == current.firstNumber
                CatRow(
                    title = section.title.get(lang),
                    subtitle = "§§ ${section.firstNumber}–${section.lastNumber}",
                    chevron = false,
                    divider = i < sections.lastIndex,
                    trailing = if (isCurrent) ({
                        Icon(Icons.Filled.Check, null, tint = p.textPrimary, modifier = Modifier.size(18.dp))
                    }) else null,
                    onClick = { onOpenSection(section) },
                    modifier = Modifier.testTag("catechism_contents_${section.firstNumber}")
                )
            }
        }
        Spacer(Modifier.height(20.dp))
        Text(
            lang.pick("Ir al §", "Go to §", "Ir ao §"),
            style = styles.footnote,
            color = p.textSecondary,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp)
        )
        Row(
            Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val shape = RoundedCornerShape(percent = 50)
            Box(
                Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .lumenGlass(shape, lifted = false)
                    .padding(horizontal = 18.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (goTo.isEmpty()) {
                    Text("1–2865", style = styles.body, color = p.textSecondary)
                }
                BasicTextField(
                    value = goTo,
                    onValueChange = { v ->
                        goTo = v.filter(Char::isDigit).take(4)
                        invalid = false
                    },
                    singleLine = true,
                    textStyle = styles.body.copy(color = p.textPrimary),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Go),
                    keyboardActions = KeyboardActions(onGo = { submit() }),
                    modifier = Modifier.fillMaxWidth().testTag("catechism_goto_input")
                )
            }
            AppSecondaryCapsule(
                label = lang.pick("Ir", "Go", "Ir"),
                onClick = { submit() },
                tag = "catechism_goto_button"
            )
        }
        if (invalid) {
            Text(
                lang.pick("Del 1 al 2865", "From 1 to 2865", "De 1 a 2865"),
                style = styles.footnote,
                color = p.textSecondary,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
            )
        }
        Spacer(Modifier.height(20.dp))
        AppListGroup {
            CatRow(
                title = lang.pick("Índice completo", "Full index", "Índice completo"),
                chevron = true,
                divider = false,
                onClick = onIndex,
                modifier = Modifier
                    .semantics {
                        contentDescription = lang.pick(
                            "Volver al índice del Catecismo",
                            "Back to the Catechism index",
                            "Voltar ao índice do Catecismo"
                        )
                    }
                    .testTag("back_to_catechism_index")
            )
        }
        Spacer(Modifier.height(8.dp))
    }
}

// ------------------------------------------------------------ compendium

private fun compendiumPartChips(lang: AppLanguage): List<String> = when (lang) {
    AppLanguage.ES -> listOf("Todas", "Credo", "Sacramentos", "Vida en Cristo", "Oración")
    AppLanguage.EN -> listOf("All", "Creed", "Sacraments", "Life in Christ", "Prayer")
    AppLanguage.PT -> listOf("Todas", "Credo", "Sacramentos", "Vida em Cristo", "Oração")
}

@Composable
private fun CccCompendiumPage(
    repository: CatholicDataRepository,
    lang: AppLanguage,
    insets: PaddingValues,
    query: String,
    onQueryChange: (String) -> Unit,
    partFilter: Int,
    onPartFilter: (Int) -> Unit,
    onOpenAnswer: (Int) -> Unit
) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    AppInlineTitle(CatechismCompendiumData.editorialTitle.get(lang))

    val groups = remember(repository) { compendiumGroups(repository.compendiumQAEntries) }
    val totalNumbers = remember(groups) { groups.sumOf { it.size } }
    // A search runs over every question in every language; the part chips
    // narrow only when nothing is being searched, so a stale chip never hides
    // a match.
    val shown = remember(groups, query, partFilter) {
        if (query.isNotBlank()) groups.filter { compendiumMatches(it, query) }
        else if (partFilter in 1..4) groups.filter { it.entry.part == partFilter }
        else groups
    }
    val shownNumbers = shown.sumOf { it.size }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = insets.calculateTopPadding() + 4.dp,
            bottom = insets.calculateBottomPadding() + 24.dp
        )
    ) {
        item(key = "compendium_title") {
            MeasureColumn {
                Column(Modifier.padding(horizontal = design.spacing.gutter)) {
                    Text(
                        CatechismCompendiumData.editorialTitle.get(lang),
                        style = styles.title1,
                        color = p.textPrimary,
                        modifier = Modifier.semantics { heading() }
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        CatechismCompendiumData.editorialNotice.get(lang),
                        style = styles.subhead,
                        color = p.textSecondary
                    )
                }
            }
        }
        item(key = "compendium_search_row") {
            Column {
                Spacer(Modifier.height(20.dp))
                CatSearchField(
                    value = query,
                    onValueChange = onQueryChange,
                    placeholder = lang.pick(
                        "Buscar en el Compendio",
                        "Search the Compendium",
                        "Pesquisar no Compêndio"
                    ),
                    clearLabel = lang.pick("Limpiar", "Clear", "Limpar"),
                    fieldTag = "compendium_search_input"
                )
                Spacer(Modifier.height(10.dp))
            }
        }
        item(key = "compendium_filters") {
            AppFilterMenu(
                prefix = lang.pick("Parte", "Part", "Parte"),
                options = compendiumPartChips(lang),
                selectedIndex = partFilter,
                onSelect = onPartFilter,
                tag = "compendium_part_picker"
            )
        }
        item(key = "compendium_count") {
            Text(
                if (query.isNotBlank()) {
                    lang.pick(
                        "$shownNumbers preguntas coinciden",
                        "$shownNumbers questions match",
                        "$shownNumbers perguntas correspondem"
                    )
                } else if (partFilter in 1..4) {
                    lang.pick("$shownNumbers preguntas", "$shownNumbers questions", "$shownNumbers perguntas")
                } else {
                    lang.pick("$totalNumbers preguntas", "$totalNumbers questions", "$totalNumbers perguntas")
                },
                style = styles.footnote,
                color = p.textSecondary,
                modifier = Modifier
                    .padding(horizontal = design.spacing.gutter)
                    .padding(top = 14.dp, bottom = 12.dp)
                    .testTag("compendium_count")
            )
        }

        if (shown.isEmpty()) {
            item(key = "compendium_empty") {
                AppEmptyState(
                    title = lang.pick("Sin resultados", "No results", "Sem resultados"),
                    body = lang.pick(
                        "Ninguna pregunta coincide con esa búsqueda. Prueba un número del 1 al 598 o otra palabra.",
                        "No question matches that search. Try a number from 1 to 598, or another word.",
                        "Nenhuma pergunta corresponde a essa pesquisa. Tente um número de 1 a 598 ou outra palavra."
                    ),
                    icon = Icons.Outlined.Search,
                    illustration = R.drawable.ill_empty_search
                )
            }
        } else {
            val byPart = shown.groupBy { it.entry.part }
            val withHeaders = partFilter !in 1..4 || query.isNotBlank()
            byPart.forEach { (part, list) ->
                if (withHeaders) {
                    item(key = "compendium_part_$part") {
                        Spacer(Modifier.height(16.dp))
                        CatSectionHeader(
                            text = CccStructure.partTitles[part.coerceIn(1, 4)].get(lang),
                            eyebrow = CccStructure.ordinal(part.coerceIn(1, 4), lang)
                        )
                    }
                }
                items(list, key = { "compendium_q_${it.first}" }) { group ->
                    val index = list.indexOf(group)
                    val position = catGroupPosition(index, list.size)
                    Box(Modifier.groupedItem(position)) {
                        CatRow(
                            title = group.entry.question.get(lang).withoutQuestionPrefix(),
                            leading = {
                                Text(
                                    rangeLabel(group.first, group.last),
                                    style = styles.footnote.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = p.textSecondary,
                                    maxLines = com.example.ui.design.appMaxLines(1)
                                )
                            },
                            leadingWidth = 64.dp,
                            minHeight = 56.dp,
                            divider = position == GroupPosition.First || position == GroupPosition.Middle,
                            onClick = { onOpenAnswer(group.first) },
                            modifier = Modifier.testTag("compendium_q_${group.first}")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CccAnswerPage(
    repository: CatholicDataRepository,
    lang: AppLanguage,
    insets: PaddingValues,
    first: Int,
    onOpenAnswer: (Int) -> Unit,
    onOpenParagraph: (Int) -> Unit
) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    val groups = remember(repository) { compendiumGroups(repository.compendiumQAEntries) }
    val index = groups.indexOfFirst { first in it.first..it.last }.coerceAtLeast(0)
    val group = groups.getOrNull(index)
    val question = group?.entry?.question?.get(lang)?.withoutQuestionPrefix().orEmpty()
    AppInlineTitle(CatechismCompendiumData.editorialTitle.get(lang))

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = insets.calculateTopPadding() + 4.dp,
            bottom = insets.calculateBottomPadding() + 24.dp
        )
    ) {
        if (group == null) return@LazyColumn
        val entry = group.entry
        val ref = firstCccRange(entry.cccReference)
        item(key = "answer") {
            MeasureColumn {
                Column(Modifier.padding(horizontal = design.spacing.gutter)) {
                    Text(
                        CatechismCompendiumData.editorialTitle.get(lang) + " · " +
                            if (group.size > 1) {
                                lang.pick("Preguntas", "Questions", "Perguntas") + " " + rangeLabel(group.first, group.last)
                            } else {
                                lang.pick("Pregunta", "Question", "Pergunta") + " ${group.first}"
                            },
                        style = styles.eyebrow,
                        color = p.textSecondary
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        question,
                        style = styles.title2,
                        color = p.textPrimary,
                        modifier = Modifier.semantics { heading() }
                    )
                    Spacer(Modifier.height(18.dp))
                    Text(entry.answer.get(lang), style = styles.reading, color = p.textPrimary)
                    Spacer(Modifier.height(18.dp))
                    Text(CatechismCompendiumData.editorialNotice.get(lang), style = styles.footnote, color = p.textSecondary)
                    Spacer(Modifier.height(18.dp))
                    Text(
                        CccStructure.ordinal(entry.part.coerceIn(1, 4), lang) + " · " +
                            CccStructure.partTitles[entry.part.coerceIn(1, 4)].get(lang),
                        style = styles.footnote,
                        color = p.textSecondary
                    )
                    if (ref != null) {
                        Spacer(Modifier.height(20.dp))
                        val (a, b) = ref
                        AppSecondaryCapsule(
                            label = lang.pick("Leer en el Catecismo", "Read in the Catechism", "Ler no Catecismo") +
                                " · " + (if (b != null) "§§ $a–$b" else "§ $a"),
                            onClick = { onOpenParagraph(a) },
                            tag = "compendium_open_ccc_$a"
                        )
                    }
                }
            }
        }
        groups.getOrNull(index + 1)?.let { next ->
            item(key = "answer_next") {
                MeasureColumn {
                    AppGlassSurface(
                        Modifier
                            .padding(horizontal = design.spacing.gutter)
                            .padding(top = 32.dp)
                            .fillMaxWidth()
                            .testTag("compendium_next_question"),
                        onClick = { onOpenAnswer(next.first) },
                        contentPadding = PaddingValues(design.spacing.cardPadding)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    lang.pick("Siguiente pregunta", "Next question", "Pergunta seguinte"),
                                    style = styles.caption,
                                    color = p.textSecondary
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    next.entry.question.get(lang).withoutQuestionPrefix(),
                                    style = styles.headline,
                                    color = p.textPrimary
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            AppChevron()
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------- formulas

private val NUMBERED_ITEM = Regex("""^(\d{1,2})\.\s+(.*)$""", RegexOption.DOT_MATCHES_ALL)
private val LABELLED_ITEM = Regex("""^([^:]{1,40}):\s+(.*)$""", RegexOption.DOT_MATCHES_ALL)

@Composable
private fun CccFormulasPage(
    repository: CatholicDataRepository,
    lang: AppLanguage,
    insets: PaddingValues
) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    AppInlineTitle(lang.pick("Fórmulas de la doctrina", "Formulas of doctrine", "Fórmulas da doutrina"))
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = insets.calculateTopPadding() + 4.dp,
            bottom = insets.calculateBottomPadding() + 24.dp
        )
    ) {
        item(key = "formulas_title") {
            MeasureColumn {
                Text(
                    lang.pick(
                        "Fórmulas de la doctrina católica",
                        "Formulas of Catholic doctrine",
                        "Fórmulas da doutrina católica"
                    ),
                    style = styles.title1,
                    color = p.textPrimary,
                    modifier = Modifier
                        .padding(horizontal = design.spacing.gutter)
                        .padding(bottom = 8.dp)
                        .semantics { heading() }
                        .testTag("catechism_formulas_title")
                )
            }
        }
        items(repository.doctrineFormulas, key = { it.title.es }) { formula ->
            MeasureColumn {
                Column(Modifier.padding(top = 24.dp)) {
                    CatSectionHeader(formula.title.get(lang))
                    AppGlassSurface(
                        Modifier.padding(horizontal = design.spacing.gutter).fillMaxWidth(),
                        contentPadding = PaddingValues(design.spacing.cardPadding)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            formula.items.forEach { item ->
                                FormulaItem(item.get(lang))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FormulaItem(text: String) {
    val styles = LocalAppTextStyles.current
    val p = LocalAppDesign.current.palette
    val numbered = NUMBERED_ITEM.find(text)
    val labelled = if (numbered == null) LABELLED_ITEM.find(text) else null
    when {
        numbered != null -> Row(Modifier.fillMaxWidth()) {
            Text(
                numbered.groupValues[1],
                style = styles.subhead.copy(fontWeight = FontWeight.SemiBold, fontFeatureSettings = "tnum"),
                color = p.textSecondary,
                modifier = Modifier.width(30.dp).padding(top = 2.dp)
            )
            Text(numbered.groupValues[2], style = styles.reading, color = p.textPrimary, modifier = Modifier.weight(1f))
        }

        labelled != null -> Text(
            buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append(labelled.groupValues[1]) }
                append(": ")
                append(labelled.groupValues[2])
            },
            style = styles.reading,
            color = p.textPrimary
        )

        else -> Text(text, style = styles.reading, color = p.textPrimary)
    }
}
