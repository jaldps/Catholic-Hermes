package com.example.ui.screens

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.models.AppLanguage
import com.example.data.repository.CatechismLabels
import com.example.data.repository.CatechismNode
import com.example.data.repository.CatechismNodeKind
import com.example.data.repository.CatechismSourceCatalog
import com.example.data.repository.CatechismStructure
import com.example.data.repository.CatechismStructureCatalog
import com.example.data.repository.CatholicDataRepository
import com.example.ui.design.*
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles
import java.text.Normalizer

/**
 * The locally available index leads to numbered pages on the official Vatican website.
 * The app keeps the chosen number and the open divisions, never the paragraph text.
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun CatechismScreen(
    repository: CatholicDataRepository,
    currentLanguage: AppLanguage,
    initialParagraph: Int? = null,
    modifier: Modifier = Modifier,
    onExitContext: (() -> Unit)? = null,
    onOpenBible: ((bookId: String, chapter: Int, verse: Int?) -> Unit)? = null
) {
    val context = LocalContext.current
    val lang = currentLanguage
    val insets = AppEdgeToEdge()
    val structure = remember { CatechismStructureCatalog.default.structure }
    val catalog = remember(context.applicationContext) { CatechismSourceCatalog.bundled(context) }
    val initial = initialParagraph?.takeIf { it in 1..CatechismStructure.TOTAL_PARAGRAPHS }
    var paragraph by rememberSaveable(initial) { mutableStateOf(initial) }
    var part by rememberSaveable(initial) { mutableStateOf<Int?>(null) }
    var expandedRaw by rememberSaveable { mutableStateOf("") }
    val expanded = remember(expandedRaw) { expandedRaw.split(',').filter { it.isNotEmpty() }.toSet() }
    val indexState = rememberLazyListState()
    val partStates = remember { mutableMapOf<Int, LazyListState>() }
    var query by rememberSaveable { mutableStateOf("") }
    var lastRead by remember { mutableStateOf(readLastParagraph(context)) }
    var gotoOpen by rememberSaveable { mutableStateOf(false) }

    fun openParagraph(number: Int) {
        if (number in 1..CatechismStructure.TOTAL_PARAGRAPHS) {
            paragraph = number
            gotoOpen = false
        }
    }
    fun openPart(index: Int) {
        paragraph = null
        part = index
    }
    fun back() {
        if (paragraph != null) {
            if (initial != null && part == null && onExitContext != null) onExitContext()
            else paragraph = null
        } else part = null
    }
    LaunchedEffect(paragraph) {
        paragraph?.let { number ->
            saveLastParagraph(context, number)
            lastRead = number
        }
    }
    AppBackHandler(enabled = paragraph != null || part != null) { back() }

    val rootPage: @Composable (Boolean) -> Unit = { showSearch ->
        CccIndexPage(
            lang = lang,
            insets = insets,
            listState = indexState,
            query = query,
            onQueryChange = { query = it },
            lastRead = lastRead,
            structure = structure,
            onOpenReader = { number ->
                part = null
                openParagraph(number)
            },
            onOpenPart = ::openPart,
            onGoTo = { gotoOpen = true },
            showSearch = showSearch
        )
    }
    val detail: @Composable () -> Unit = {
        val number = paragraph
        val selectedPart = part
        when {
            number != null -> CatechismWebViewer(number, lang, structure, catalog, ::openParagraph)
            selectedPart != null -> CccPartPage(
                structure = structure,
                lang = lang,
                insets = insets,
                part = selectedPart,
                lastRead = lastRead,
                expanded = expanded,
                listState = partStates.getOrPut(selectedPart) { LazyListState() },
                onToggle = { id ->
                    expandedRaw = (if (id in expanded) expanded - id else expanded + id).joinToString(",")
                },
                onOpenNode = { openParagraph(it.first) }
            )
            else -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(lang.pick("Elige una parte o un número", "Choose a part or a number", "Escolha uma parte ou um número"),
                    style = LocalAppTextStyles.current.subhead, color = LocalAppDesign.current.palette.textSecondary,
                    modifier = Modifier.padding(24.dp), textAlign = TextAlign.Center)
            }
        }
    }
    Box(modifier.fillMaxSize().testTag("catechism_screen")) {
        if (appWindowClass() == AppWindowClass.LandscapePhone) {
            val keys = remember(structure) { structure.all.map { "ccc:" + it.id } }
            val paneState = rememberAppListDetailState(keys, initialKey = keys.firstOrNull(), key = "catechism_list_detail")
            AppTwoPane(
                state = paneState,
                // Title first, the search under it on the same left edge: both live in the list (see CccIndexPage).
                list = { rootPage(true) },
                detail = { detail() }
            )
        } else if (paragraph != null || part != null) detail()
        else rootPage(true)
    }

    if (gotoOpen) CccGoToSheet(lang, { gotoOpen = false }, {
        part = null
        openParagraph(it)
    })
}

private const val TOTAL = CatechismStructure.TOTAL_PARAGRAPHS

/** "1324", "§1324", "#1324" and "CEC 1324" resolve to a number, not a text search. */
internal fun parseParagraphQuery(query: String, lang: AppLanguage? = null): Int? {
    // «CIC n» is the Code of Canon Law in Spanish and English: not a paragraph number there.
    if (lang != null && lang != AppLanguage.PT && Regex("^CIC(?![a-z])", RegexOption.IGNORE_CASE).containsMatchIn(query.trim())) return null
    val digits = query.trim().replace(Regex("^(?:CIC|CEC|CCC)\\s*", RegexOption.IGNORE_CASE), "")
        .trimStart('§', '#', ' ').trim()
    if (digits.isEmpty() || digits.length > 6 || !digits.all(Char::isDigit)) return null
    return digits.toIntOrNull()
}

private fun cccFold(text: String): String =
    Normalizer.normalize(text.lowercase(), Normalizer.Form.NFD).replace(Regex("""\p{Mn}+"""), "")

internal fun searchCatechismIndex(structure: CatechismStructure, query: String, lang: AppLanguage): List<CatechismNode> {
    val terms = cccFold(query).split(Regex("""[^\p{L}\p{N}]+""")).filter { it.isNotEmpty() }
    if (terms.isEmpty()) return emptyList()
    return structure.all.filter { node ->
        val title = cccFold(node.title.get(lang))
        terms.all { term -> title.contains(term) }
    }.distinctBy { it.first }
}

@Composable
private fun CccGoToSheet(lang: AppLanguage, onDismiss: () -> Unit, onOpen: (Int) -> Unit) {
    var value by rememberSaveable { mutableStateOf("") }
    var invalid by rememberSaveable { mutableStateOf(false) }
    val styles = LocalAppTextStyles.current
    val design = LocalAppDesign.current
    val focus = LocalFocusManager.current
    fun submit() {
        val number = parseParagraphQuery(value, lang)
        if (number != null && number in 1..TOTAL) {
            focus.clearFocus()
            onOpen(number)
        } else invalid = true
    }
    AppSheet(onDismiss = onDismiss, title = lang.pick("Ir al número", "Go to paragraph", "Ir ao número"),
        tag = "catechism_goto_sheet") {
        Column(Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter, vertical = 12.dp)) {
            Text(lang.pick("Introduce un número del 1 al 2865.", "Enter a number from 1 to 2865.", "Digite um número de 1 a 2865."),
                style = styles.subhead, color = design.palette.textSecondary)
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = value,
                onValueChange = { input ->
                    value = input.filter(Char::isDigit).take(6)
                    invalid = false
                },
                modifier = Modifier.fillMaxWidth().testTag("catechism_goto_input"),
                label = { Text(lang.pick("Párrafo", "Paragraph", "Parágrafo")) },
                singleLine = true, isError = invalid,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(onGo = { submit() })
            )
            if (invalid) Text(lang.pick("Número fuera del intervalo 1–2865.", "Number outside the range 1–2865.", "Número fora do intervalo 1–2865."),
                style = styles.footnote, color = design.palette.textSecondary,
                modifier = Modifier.padding(top = 8.dp))
            Spacer(Modifier.height(16.dp))
            AppPrimaryCapsule(lang.pick("Leer", "Read", "Ler"), ::submit, tag = "catechism_goto_button")
        }
    }
}

@Composable
private fun CccIndexPage(
    lang: AppLanguage,
    insets: PaddingValues,
    listState: LazyListState,
    query: String,
    onQueryChange: (String) -> Unit,
    lastRead: Int?,
    structure: CatechismStructure,
    onOpenReader: (Int) -> Unit,
    onOpenPart: (Int) -> Unit,
    onGoTo: () -> Unit,
    showSearch: Boolean = true
) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    val focus = LocalFocusManager.current
    val number = remember(query, lang) { parseParagraphQuery(query, lang) }
    val matches = remember(query, lang, structure) {
        if (number == null && query.isNotBlank()) searchCatechismIndex(structure, query, lang) else emptyList()
    }

    LazyColumn(state = listState, modifier = Modifier.fillMaxSize().landscapeTopFade(false, listState.canScrollBackward),
        contentPadding = PaddingValues(bottom = insets.calculateBottomPadding() + 24.dp)) {
        item(key = "catechism_hero") {
            if (appIsLandscapePhone()) {
                // Landscape phone: the shared detail header, eyebrow over title2. The pane already sits below the status bar.
                Column(Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter).padding(top = 4.dp, bottom = 8.dp)
                    .testTag("catechism_hero_photo")) {
                    Text(lang.pick("de la Iglesia Católica", "of the Catholic Church", "da Igreja Católica"),
                        style = styles.subhead, color = p.textSecondary)
                    Text(lang.pick("Catecismo", "Catechism", "Catecismo"), style = styles.title2, color = p.textPrimary,
                        modifier = Modifier.semantics { heading() })
                }
            } else AppDetailHeader(
                title = lang.pick("Catecismo", "Catechism", "Catecismo"),
                assetPath = "heroes/lumen/catechism.jpg",
                meta = lang.pick("de la Iglesia Católica", "of the Catholic Church", "da Igreja Católica"),
                root = true,
                modifier = Modifier.testTag("catechism_hero_photo")
            )
        }
        if (showSearch) item(key = "ccc_search_row") {
            Column(if (appIsLandscapePhone()) Modifier.testTag("ccc_search") else Modifier) {
                Spacer(Modifier.height(if (appIsLandscapePhone()) 4.dp else 20.dp))
                CatSearchField(
                    query, onQueryChange,
                    lang.pick("Buscar en el índice", "Search the index", "Pesquisar no índice"),
                    lang.pick("Borrar", "Clear", "Limpar"), "ccc_search_input"
                )
            }
        }
        item(key = "catechism_goto_open") {
            AppSecondaryCapsule(
                label = lang.pick("Ir al número", "Go to paragraph", "Ir ao número"),
                onClick = { focus.clearFocus(); onGoTo() },
                modifier = Modifier.padding(horizontal = design.spacing.gutter, vertical = 12.dp),
                tag = "catechism_goto_open"
            )
        }

        if (query.isNotBlank()) {
            if (number != null && number in 1..TOTAL) item(key = "number_hit") {
                AppListGroup(Modifier.testTag("catechism_search_paragraph_numbers")) {
                    CatRow(
                        title = lang.pick("Ir al § $number", "Go to § $number", "Ir para § $number"),
                        subtitle = structure.articleTitle(number, lang),
                        modifier = Modifier.testTag("catechism_search_result_$number"),
                        divider = false, onClick = { focus.clearFocus(); onOpenReader(number) }
                    )
                }
            } else if (number != null) item(key = "number_invalid") {
                Text(lang.pick("Los párrafos van del 1 al 2865.", "Paragraphs run from 1 to 2865.", "Os parágrafos vão de 1 a 2865."),
                    style = styles.subhead, color = p.textSecondary,
                    modifier = Modifier.padding(design.spacing.gutter))
            } else if (matches.isEmpty()) item(key = "search_empty") {
                AppEmptyState(
                    title = lang.pick("No hay resultados en el índice", "No index results", "Nenhum resultado no índice"),
                    body = lang.pick("Prueba con otro título o un número.", "Try another title or number.", "Tente outro título ou número."),
                    icon = Icons.Outlined.Search,
                    illustration = R.drawable.ill_empty_search,
                    modifier = Modifier.testTag("ccc_search_empty")
                )
            } else {
                item(key = "search_count") {
                    Text(lang.pick("${matches.size} resultados en el índice", "${matches.size} index results", "${matches.size} resultados no índice"),
                        style = styles.footnote, color = p.textSecondary,
                        modifier = Modifier.padding(horizontal = design.spacing.gutter, vertical = 8.dp)
                            .testTag("catechism_search_count"))
                }
                item(key = "search_results") {
                    AppListGroup(Modifier.testTag("catechism_search_paragraph_numbers")) {
                        matches.forEachIndexed { index, node ->
                            CatRow(title = node.title.get(lang), subtitle = CatechismLabels.rangeLabel(node.range, lang),
                                modifier = Modifier.testTag("catechism_search_result_${node.first}"),
                                divider = index < matches.lastIndex, minHeight = 64.dp,
                                onClick = { focus.clearFocus(); onOpenReader(node.first) })
                        }
                    }
                }
            }
        } else {
            if (lastRead != null) item(key = "catechism_continue") {
                AppCard(
                    modifier = Modifier.padding(horizontal = design.spacing.gutter).testTag("catechism_continue"),
                    featured = true, onClick = { onOpenReader(lastRead) }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AppIconWell(Icons.Outlined.MenuBook, tint = p.accent)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(lang.pick("Continuar la lectura", "Continue reading", "Continuar a leitura"),
                                style = styles.footnote, color = p.textSecondary)
                            Text(structure.articleTitle(lastRead, lang).orEmpty(), style = styles.headline, color = p.textPrimary)
                            Text("§ $lastRead", style = styles.footnote, color = p.textSecondary)
                        }
                        AppChevron()
                    }
                }
            }
            item(key = "contents_header") {
                Spacer(Modifier.height(28.dp))
                CatSectionHeader(lang.pick("Contenido", "Contents", "Conteúdo"))
            }
            item(key = "contents_group") {
                val lastPart = lastRead?.let { n -> structure.nodes.indexOfFirst { n in it.range } }
                AppListGroup(Modifier.testTag("ccc_index")) {
                    structure.nodes.forEachIndexed { index, node ->
                        val label = CatechismLabels.label(node, lang)
                        val range = CatechismLabels.rangeLabel(node.range, lang)
                        Box(Modifier.testTag("ccc_node_${node.id}")) {
                            CatRow(title = node.title.get(lang), subtitle = if (label != null) "$label · $range" else range,
                                leading = { NumeralWell(PartNumerals.getOrElse(index) { "" }) },
                                leadingWidth = 62.dp, minHeight = 64.dp, divider = index < structure.nodes.lastIndex,
                                trailing = if (lastPart == index) ({ AppSeasonDot(p.accent, size = 8.dp) }) else null,
                                onClick = { if (node.children.isEmpty()) onOpenReader(node.first) else onOpenPart(index) },
                                modifier = Modifier.testTag("catechism_part_$index"))
                        }
                    }
                }
            }
            item(key = "official_note") {
                Column(Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter).padding(top = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(lang.pick(
                        "Índice disponible sin conexión. El texto oficial de los 2865 párrafos se lee en vatican.va.",
                        "The index is available offline. Read the official text of all 2865 paragraphs at vatican.va.",
                        "Índice disponível sem conexão. Leia o texto oficial dos 2865 parágrafos em vatican.va."),
                        style = styles.footnote, color = p.textSecondary, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(8.dp))
                    Text(lang.pick("Ilustración: «La disputa del Santísimo Sacramento», Rafael (1509–1510).",
                        "Illustration: “Disputation of the Holy Sacrament,” Raphael (1509–1510).",
                        "Ilustração: «A Disputa do Santíssimo Sacramento», Rafael (1509–1510)."),
                        style = styles.caption, color = p.textSecondary, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

@Composable
private fun CccPartPage(
    structure: CatechismStructure,
    lang: AppLanguage,
    insets: PaddingValues,
    part: Int,
    lastRead: Int?,
    expanded: Set<String>,
    listState: LazyListState,
    onToggle: (String) -> Unit,
    onOpenNode: (CatechismNode) -> Unit
) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    val root = structure.nodes.getOrNull(part) ?: return
    val title = root.title.get(lang)
    AppInlineTitle(title)
    val rows = remember(root, expanded) { cccTreeRows(root, expanded) }
    LazyColumn(Modifier.fillMaxSize(), state = listState, contentPadding = PaddingValues(
        top = insets.calculateTopPadding() + 4.dp, bottom = insets.calculateBottomPadding() + 24.dp)) {
        item(key = "part_title") {
            MeasureColumn {
                Column(Modifier.padding(horizontal = design.spacing.gutter)) {
                    Text(listOfNotNull(CatechismLabels.label(root, lang), CatechismLabels.rangeLabel(root.range, lang)).joinToString(" · "),
                        style = styles.eyebrow, color = p.textSecondary)
                    Spacer(Modifier.height(6.dp))
                    Text(title, style = styles.title1, color = p.textPrimary, modifier = Modifier.semantics { heading() })
                }
            }
        }
        item(key = "part_tree") {
            Spacer(Modifier.height(28.dp))
            CatSectionHeader(lang.pick("Contenido", "Contents", "Conteúdo"))
            AppListGroup(Modifier.testTag("ccc_tree")) {
                rows.forEachIndexed { i, row ->
                    CccTreeRowView(row, lang, lastRead, row.node.id in expanded, i < rows.lastIndex, onToggle, onOpenNode)
                }
            }
        }
    }
}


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

@Composable
private fun CatSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    clearLabel: String,
    fieldTag: String,
    modifier: Modifier = Modifier
) {
    val focus = LocalFocusManager.current
    com.example.ui.design.AppSearchBar(
        value = value,
        onValueChange = onValueChange,
        placeholder = placeholder,
        modifier = modifier,
        onSubmit = { focus.clearFocus() },
        tag = fieldTag,
        clearLabel = clearLabel,
        clearTag = "search_clear_button"
    )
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
    val opensArticle = node.kind == CatechismNodeKind.ARTICLE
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
                    if (opensArticle) AppActionBarItem(
                        icon = if (open) Icons.Outlined.KeyboardArrowUp else Icons.Outlined.KeyboardArrowDown,
                        contentDescription = if (open) lang.pick("Plegar", "Collapse", "Recolher") else lang.pick("Desplegar", "Expand", "Expandir"),
                        onClick = { onToggle(node.id) },
                        tag = "ccc_expand_${node.id}", targetSize = 48.dp
                    ) else Icon(
                        if (open) Icons.Outlined.KeyboardArrowUp else Icons.Outlined.KeyboardArrowDown,
                        null,
                        tint = p.textSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }) else null,
        onClick = { if (expandable && !opensArticle) onToggle(node.id) else onOpenNode(node) },
        modifier = Modifier
            .testTag("ccc_node_${node.id}")
            .then(if (expandable) Modifier.semantics { stateDescription = stateText } else Modifier)
    )
}
