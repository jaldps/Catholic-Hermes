package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.models.AppLanguage
import com.example.data.news.NewsResult
import com.example.data.news.VaticanNewsFetcher
import com.example.data.repository.CatholicDataRepository
import com.example.ui.design.AppBackHandler
import com.example.ui.design.AppChip
import com.example.ui.design.AppFilterMenu
import com.example.ui.design.AppDetailHeader
import com.example.ui.design.AppEdgeToEdge
import com.example.ui.design.AppInlineTitle
import com.example.ui.design.AppSearchField
import com.example.ui.design.AppSegmentedTabs
import com.example.ui.design.AppSheet
import com.example.ui.design.AppTwoPane
import com.example.ui.design.appIsLandscapePhone
import com.example.ui.design.AppWindowClass
import com.example.ui.design.appIsTwoPane
import com.example.ui.design.appWindowClass
import com.example.ui.design.rememberAppListDetailState

private val defaultNewsLoader: suspend (AppLanguage) -> NewsResult =
    { VaticanNewsFetcher().latest(it, limit = 25) }

/** The list tabs that show their list and the chosen entry side by side on a wide window: Mary & Jesus (devotions) and Orders. */
private val TWO_PANE_TABS = setOf(0, 1, 2, 3, 4)

/** What a destination's list page is called and pictured as. */
internal data class RootSpec(val asset: String, val title: String, val eyebrow: String)

internal fun rootSpec(topTab: Int, language: AppLanguage, repository: CatholicDataRepository): RootSpec = when (topTab) {
    1 -> RootSpec(
        "heroes/lumen/mary_jesus.jpg",
        language.tr("María y Jesús", "Mary & Jesus", "Maria e Jesus"),
        language.tr(
            "${repository.marianApparitions.size} advocaciones · ${repository.christManifestations.size} devociones",
            "${repository.marianApparitions.size} titles of Our Lady · ${repository.christManifestations.size} devotions",
            "${repository.marianApparitions.size} advocações · ${repository.christManifestations.size} devoções"
        )
    )
    2 -> RootSpec(
        "heroes/lumen/history.jpg",
        language.tr("Historia", "History", "História"),
        language.tr("Veinte siglos de la Iglesia", "Twenty centuries of the Church", "Vinte séculos da Igreja")
    )
    3 -> RootSpec(
        "heroes/lumen/questions.jpg",
        language.tr("101 preguntas sobre la fe católica", "101 Questions on the Catholic Faith", "101 Perguntas sobre a fé católica"),
        language.tr("11 temas · respuestas con fuentes", "11 themes · sourced answers", "11 temas · respostas com fontes")
    )
    4 -> RootSpec(
        "heroes/lumen/orders.jpg",
        language.tr("Órdenes y oficios", "Orders & Offices", "Ordens e ofícios"),
        language.tr(
            "${repository.religiousOrders.size} órdenes · ${repository.churchOffices.size} oficios",
            "${repository.religiousOrders.size} orders · ${repository.churchOffices.size} offices",
            "${repository.religiousOrders.size} ordens · ${repository.churchOffices.size} ofícios"
        )
    )
    5 -> RootSpec(
        "heroes/lumen/news.jpg",
        language.tr("Noticias", "News", "Notícias"),
        language.tr("Vatican News", "Vatican News", "Vatican News")
    )
    else -> RootSpec(
        "heroes/lumen/doctrine.jpg",
        language.tr("Doctrina", "Doctrine", "Doutrina"),
        language.tr("La enseñanza moral de la Iglesia", "The Church's moral teaching", "O ensino moral da Igreja")
    )
}

/** The list page's art header, with the destination's own title. */
@Composable
internal fun RootHeader(spec: RootSpec) {
    Box(Modifier.testTag("doctrine_hero_photo")) {
        AppDetailHeader(
            title = spec.title,
            assetPath = spec.asset,
            eyebrow = spec.eyebrow,
            root = true,
            titleTag = "doctrine_title"
        )
    }
}

/**
 * Doctrine, Mary & Jesus, History, 101 Questions, Orders and the Churches &
 * News feed. One screen, seven destinations: [initialTopTab] says which list
 * page this one opens on (0 doctrine, 1 Mary & Jesus, 2 history, 3 questions,
 * 4 orders, 5 churches & news). Entries (a commandment, a question, an order…)
 * open as reading pages on an in-screen stack that survives rotation; the
 * single glass back button and system back pop it, and the destination's own
 * back leaves the area.
 */
@Composable
fun DoctrineAndHistoryScreen(
    repository: CatholicDataRepository,
    currentLanguage: AppLanguage,
    initialTopTab: Int = 0,
    @Suppress("UNUSED_PARAMETER") showTabs: Boolean = false,
    modifier: Modifier = Modifier,
    onOpenBible: (bookId: String, chapter: Int, verseStart: Int?) -> Unit = { _, _, _ -> },
    onOpenCatechism: (paragraph: Int) -> Unit = {},
    onOpenPrayer: (prayerId: String) -> Unit = {},
    /**
     * 0-based index into the 101 questions (the same index Home's "Pregunta
     * del día" uses). When set, the screen opens on that answer.
     */
    initialQuestionIndex: Int? = null,
    /** Kept for source compatibility; the church directory tab was removed (Parishes opens Google Maps). */
    @Suppress("UNUSED_PARAMETER") initialChurchesSection: Int = 0,
    /** Opens straight on an entry such as "qa:12" (deep links, previews, tests). */
    initialEntry: String? = null,
    newsLoader: suspend (AppLanguage) -> NewsResult = defaultNewsLoader,
    /** The app's narrator; readers speak through it (notification, focus, sleep timer). */
    ttsManager: com.example.data.audio.LiturgicalTtsManager? = null,
    onOpenFirstFridays: (() -> Unit)? = null
) {
    val insets = AppEdgeToEdge()
    val context = LocalContext.current

    // One speech engine for the whole area, created when a reader first needs it.
    val voice = remember(ttsManager) { ReaderVoice(context, ttsManager) }
    voice.language = currentLanguage
    DisposableEffect(voice) { onDispose { voice.release() } }

    val deepIndex = initialQuestionIndex?.takeIf { it in repository.catholicQuestions.indices }
    var stack by rememberSaveable { mutableStateOf(initialEntry ?: deepIndex?.let { "qa:$it" } ?: "") }
    var handledDeepLink by rememberSaveable { mutableStateOf<Int?>(deepIndex) }
    LaunchedEffect(deepIndex) {
        if (deepIndex != null && deepIndex != handledDeepLink) {
            stack = "qa:$deepIndex"
            handledDeepLink = deepIndex
        }
    }

    val entries = stack.split('|').filter { it.isNotEmpty() }
    val top = entries.lastOrNull()
    // A contextual entry (for example Habits → Sin and Confession) returns
    // to its caller. Entries opened from inside that reader still pop first.
    // On a two-pane window the first entry is the selection beside the list, not a page
    // over it: back only unwinds what was opened from inside that page.
    val twoPane = (appWindowClass() == AppWindowClass.LandscapePhone && initialTopTab in TWO_PANE_TABS) ||
        (appIsTwoPane() && initialTopTab in setOf(1, 4))
    AppBackHandler(enabled = if (twoPane) entries.size > 1 else entries.isNotEmpty() && (initialEntry == null || entries.size > 1)) {
        stack = stack.split('|').filter { it.isNotEmpty() }.dropLast(1).joinToString("|")
    }
    // Another page silences the previous one; the same page recreated (rotation) goes on being read.
    var voicePage by rememberSaveable { mutableStateOf(top) }
    LaunchedEffect(top) { if (top != voicePage) { voicePage = top; voice.stop() } }

    val nav = DoctrineNav(
        open = { stack = if (stack.isEmpty()) it else "$stack|$it" },
        replace = { stack = (stack.split('|').filter { e -> e.isNotEmpty() }.dropLast(1) + it).joinToString("|") },
        openBible = onOpenBible,
        openCatechism = onOpenCatechism,
        openPrayer = onOpenPrayer,
        voice = voice,
        openFirstFridays = onOpenFirstFridays
    )

    val saveable = rememberSaveableStateHolder()
    val spec = rootSpec(initialTopTab, currentLanguage, repository)
    // Choosing a row of the list replaces the page beside it instead of stacking another.
    val listNav = DoctrineNav(
        open = { stack = it }, replace = { stack = it },
        openBible = onOpenBible, openCatechism = onOpenCatechism, openPrayer = onOpenPrayer, voice = voice,
        openFirstFridays = onOpenFirstFridays
    )
    // Until something is chosen, the detail pane shows the first entry of the list.
    val defaultEntry = if (!twoPane) null else when (initialTopTab) {
        0 -> if (repository.theTenCommandments.isNotEmpty()) "cmd:0" else null
        1 -> repository.marianApparitions.firstOrNull()?.let { "devotion:${it.id}" }
        2 -> if (repository.churchHistoryEpochs.isNotEmpty()) "epoch:0" else null
        // 101 preguntas used to fall through to the first religious order here, so an order opened beside the questions.
        3 -> if (repository.catholicQuestions.isNotEmpty()) "qa:0" else null
        else -> if (repository.religiousOrders.isNotEmpty()) "order:0" else null
    }

    CompositionLocalProvider(
        LocalBottomPad provides maxOf(insets.calculateBottomPadding(), com.example.ui.design.appDockInset()) + 40.dp,
        LocalReaderArt provides spec.asset
    ) {
        Box(modifier.fillMaxSize().testTag("doctrine_and_history_screen")) {
            if (twoPane) {
                val shown = top ?: defaultEntry
                var ordersQuery by rememberSaveable(key = "orders_query") { mutableStateOf("") }
                var ordersSegment by rememberSaveable(key = "orders_segment") { mutableStateOf(0) }
                var ordersFiltersOpen by rememberSaveable(key = "orders_filters_open") { mutableStateOf(false) }
                val orderKeys = remember(repository) {
                    (0 until repository.religiousOrders.size).map { "order:$it" } +
                        (0 until repository.churchOffices.size).map { "office:$it" }
                }
                val orderState = rememberAppListDetailState(
                    orderKeys,
                    initialKey = top?.takeIf { it in orderKeys } ?: defaultEntry,
                    key = "orders_list_detail"
                )
                LaunchedEffect(orderState.selectedKey, orderState.explicit) {
                    if (initialTopTab == 4 && orderState.explicit) stack = orderState.selectedKey.orEmpty()
                }
                LaunchedEffect(top) {
                    if (initialTopTab == 4 && top != null && top in orderKeys && top != orderState.selectedKey) orderState.select(top)
                }
                CompositionLocalProvider(LocalOpenEntry provides shown) {
                    if (initialTopTab == 4) {
                        AppTwoPane(
                            state = orderState,
                            listHeader = { RootHeader(spec) },
                            search = {
                                AppSearchField(
                                    value = ordersQuery,
                                    onValueChange = { ordersQuery = it },
                                    placeholder = currentLanguage.tr("Buscar una orden", "Search orders", "Buscar uma ordem"),
                                    modifier = Modifier.fillMaxWidth().testTag("orders_search")
                                )
                            },
                            onOpenFilters = { ordersFiltersOpen = true },
                            filterLabel = currentLanguage.tr("Filtros", "Filters", "Filtros"),
                            activeFilters = {
                                if (ordersSegment != 0) AppChip(
                                    label = currentLanguage.tr("Oficios", "Offices", "Ofícios"),
                                    selected = true,
                                    onClick = { ordersSegment = 0 },
                                    modifier = Modifier.testTag("orders_segment_chip")
                                )
                            },
                            list = { headerItem ->
                                saveable.SaveableStateProvider(key = "two_pane_list") {
                                    OrdersRoot(
                                        repository, currentLanguage, listNav, spec,
                                        searchQuery = ordersQuery,
                                        segmentIndex = ordersSegment,
                                        headerItem = headerItem,
                                        onSelect = { orderState.select(it) }
                                    )
                                }
                            },
                            detail = {
                                AnimatedContent(
                                    targetState = stack,
                                    transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(120)) },
                                    label = "doctrineDetailPane"
                                ) { s ->
                                    saveable.SaveableStateProvider(key = "two_pane_detail:$s") {
                                        val entry = s.substringAfterLast('|').takeIf { it.isNotEmpty() } ?: defaultEntry
                                        if (entry != null) {
                                            EntryPage(entry, repository, currentLanguage, nav) {
                                                stack = stack.split('|').filter { e -> e.isNotEmpty() }.dropLast(1).joinToString("|")
                                            }
                                        }
                                    }
                                }
                            }
                        )
                        if (ordersFiltersOpen) {
                            AppSheet(
                                onDismiss = { ordersFiltersOpen = false },
                                title = currentLanguage.tr("Filtros", "Filters", "Filtros"),
                                tag = "orders_filter_sheet"
                            ) {
                                AppSegmentedTabs(
                                    options = listOf(
                                        currentLanguage.tr("Órdenes", "Orders", "Ordens"),
                                        currentLanguage.tr("Oficios", "Offices", "Ofícios")
                                    ),
                                    selectedIndex = ordersSegment,
                                    onSelect = { ordersSegment = it },
                                    modifier = Modifier.testTag("orders_offices_tabs")
                                )
                            }
                        }
                    } else if (initialTopTab == 1) {
                        var devotionsQuery by rememberSaveable(key = "devotions_query") { mutableStateOf("") }
                        var devotionsCategory by rememberSaveable(key = "devotions_category") { mutableStateOf(0) }
                        var devotionsRegion by rememberSaveable(key = "devotions_region") { mutableStateOf("ALL") }
                        var devotionsFiltersOpen by rememberSaveable(key = "devotions_filters_open") { mutableStateOf(false) }
                        val devotionKeys = remember(repository) {
                            repository.marianApparitions.map { "devotion:${it.id}" } +
                                repository.christManifestations.map { "devotion:${it.id}" }
                        }
                        val devotionState = rememberAppListDetailState(
                            devotionKeys,
                            initialKey = top?.takeIf { it in devotionKeys } ?: defaultEntry.takeIf { !appIsLandscapePhone() },
                            key = "devotions_list_detail"
                        )
                        LaunchedEffect(devotionState.selectedKey, devotionState.explicit) {
                            if (devotionState.explicit) stack = devotionState.selectedKey.orEmpty()
                        }
                        LaunchedEffect(top) {
                            if (top != null && top in devotionKeys && top != devotionState.selectedKey) devotionState.select(top)
                        }
                        val regionKeys = listOf("ALL", "Americas", "Europe", "Asia_Africa", "Universal")
                        if (appIsLandscapePhone()) {
                            MaryJesusLandscape(
                                repository, currentLanguage, spec,
                                shown = top?.takeIf { it in devotionKeys },
                                onOpen = { stack = it },
                                onBackToGrid = { stack = stack.split('|').filter { e -> e.isNotEmpty() }.dropLast(1).joinToString("|") },
                                detail = { entry ->
                                    EntryPage(entry, repository, currentLanguage, nav) {
                                        stack = stack.split('|').filter { e -> e.isNotEmpty() }.dropLast(1).joinToString("|")
                                    }
                                }
                            )
                        } else
                        AppTwoPane(
                            state = devotionState,
                            listHeader = { RootHeader(spec) },
                            search = {
                                AppSearchField(
                                    value = devotionsQuery,
                                    onValueChange = { devotionsQuery = it },
                                    placeholder = currentLanguage.tr("Nombre, país o santuario", "Name, country or shrine", "Nome, país ou santuário"),
                                    modifier = Modifier.fillMaxWidth().testTag("devotions_search")
                                )
                            },
                            onOpenFilters = { devotionsFiltersOpen = true },
                            filterLabel = currentLanguage.tr("Filtros", "Filters", "Filtros"),
                            activeFilters = {
                                if (devotionsCategory != 0) AppChip(
                                    label = currentLanguage.tr("Cristo", "Christ", "Cristo"),
                                    selected = true,
                                    onClick = { devotionsCategory = 0 },
                                    modifier = Modifier.testTag("devotions_category_chip")
                                )
                                if (devotionsRegion != "ALL") AppChip(
                                    label = currentLanguage.tr("Región", "Region", "Região"),
                                    selected = true,
                                    onClick = { devotionsRegion = "ALL" },
                                    modifier = Modifier.testTag("devotions_region_chip")
                                )
                            },
                            list = { headerItem ->
                                saveable.SaveableStateProvider(key = "two_pane_list") {
                                    DevotionsExplorerScreen(
                                        repository, currentLanguage, listNav, spec,
                                        searchQuery = devotionsQuery,
                                        categoryIndex = devotionsCategory,
                                        regionFilter = devotionsRegion,
                                        headerItem = headerItem,
                                        onSelect = { devotionState.select(it) }
                                    )
                                }
                            },
                            detail = {
                                AnimatedContent(
                                    targetState = stack,
                                    transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(120)) },
                                    label = "doctrineDetailPane"
                                ) { s ->
                                    saveable.SaveableStateProvider(key = "two_pane_detail:$s") {
                                        val entry = s.substringAfterLast('|').takeIf { it.isNotEmpty() } ?: defaultEntry
                                        if (entry != null) {
                                            EntryPage(entry, repository, currentLanguage, nav) {
                                                stack = stack.split('|').filter { e -> e.isNotEmpty() }.dropLast(1).joinToString("|")
                                            }
                                        }
                                    }
                                }
                            }
                        )
                        if (devotionsFiltersOpen) {
                            AppSheet(
                                onDismiss = { devotionsFiltersOpen = false },
                                title = currentLanguage.tr("Filtros", "Filters", "Filtros"),
                                tag = "devotions_filter_sheet"
                            ) {
                                AppSegmentedTabs(
                                    options = listOf(
                                        currentLanguage.tr("Nuestra Señora", "Our Lady", "Nossa Senhora"),
                                        currentLanguage.tr("Cristo", "Christ", "Cristo")
                                    ),
                                    selectedIndex = devotionsCategory,
                                    onSelect = { devotionsCategory = it },
                                    modifier = Modifier.testTag("devotions_category_picker")
                                )
                                Spacer(Modifier.height(16.dp))
                                AppFilterMenu(
                                    prefix = currentLanguage.tr("Región", "Region", "Região"),
                                    options = listOf(
                                        currentLanguage.tr("Todas", "All", "Todas"),
                                        currentLanguage.tr("Américas", "Americas", "Américas"),
                                        currentLanguage.tr("Europa", "Europe", "Europa"),
                                        currentLanguage.tr("Asia y África", "Asia & Africa", "Ásia e África"),
                                        currentLanguage.tr("Universales", "Universal", "Universais")
                                    ),
                                    selectedIndex = regionKeys.indexOf(devotionsRegion).coerceAtLeast(0),
                                    onSelect = { devotionsRegion = regionKeys[it] },
                                    tag = "devotions_region_picker"
                                )
                            }
                        }
                    } else if (initialTopTab == 3) {
                        var questionsQuery by rememberSaveable(key = "questions_query") { mutableStateOf("") }
                        var questionsSection by rememberSaveable(key = "questions_section") { mutableStateOf("") }
                        var questionsFiltersOpen by rememberSaveable(key = "questions_filters_open") { mutableStateOf(false) }
                        val questionKeys = remember(repository) { (0 until repository.catholicQuestions.size).map { "qa:$it" } }
                        val questionState = rememberAppListDetailState(
                            questionKeys,
                            initialKey = top?.takeIf { it in questionKeys } ?: defaultEntry,
                            key = "questions_list_detail"
                        )
                        LaunchedEffect(questionState.selectedKey, questionState.explicit) {
                            if (questionState.explicit) stack = questionState.selectedKey.orEmpty()
                        }
                        LaunchedEffect(top) {
                            if (top != null && top in questionKeys && top != questionState.selectedKey) questionState.select(top)
                        }
                        val sections = remember(repository, currentLanguage) {
                            repository.catholicQuestions.map { it.section.get(currentLanguage) }.distinct()
                        }
                        AppTwoPane(
                            state = questionState,
                            listHeader = { RootHeader(spec) },
                            search = {
                                AppSearchField(
                                    value = questionsQuery,
                                    onValueChange = { questionsQuery = it },
                                    placeholder = currentLanguage.tr("Buscar entre las 101 preguntas", "Search the 101 questions", "Buscar nas 101 perguntas"),
                                    modifier = Modifier.fillMaxWidth().testTag("questions_search")
                                )
                            },
                            onOpenFilters = { questionsFiltersOpen = true },
                            filterLabel = currentLanguage.tr("Filtros", "Filters", "Filtros"),
                            activeFilters = {
                                if (questionsSection.isNotEmpty()) AppChip(
                                    label = questionsSection,
                                    selected = true,
                                    onClick = { questionsSection = "" },
                                    modifier = Modifier.testTag("questions_section_chip")
                                )
                            },
                            list = { headerItem ->
                                saveable.SaveableStateProvider(key = "two_pane_list") {
                                    QuestionsRoot(
                                        repository, currentLanguage, listNav, spec,
                                        searchQuery = questionsQuery,
                                        sectionFilter = questionsSection.ifEmpty { null },
                                        headerItem = headerItem,
                                        onSelect = { questionState.select(it) }
                                    )
                                }
                            },
                            detail = {
                                AnimatedContent(
                                    targetState = stack,
                                    transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(120)) },
                                    label = "doctrineDetailPane"
                                ) { s ->
                                    saveable.SaveableStateProvider(key = "two_pane_detail:$s") {
                                        val entry = s.substringAfterLast('|').takeIf { it.isNotEmpty() } ?: defaultEntry
                                        if (entry != null) {
                                            EntryPage(entry, repository, currentLanguage, nav) {
                                                stack = stack.split('|').filter { e -> e.isNotEmpty() }.dropLast(1).joinToString("|")
                                            }
                                        }
                                    }
                                }
                            }
                        )
                        if (questionsFiltersOpen) {
                            AppSheet(
                                onDismiss = { questionsFiltersOpen = false },
                                title = currentLanguage.tr("Filtros", "Filters", "Filtros"),
                                tag = "questions_filter_sheet"
                            ) {
                                AppFilterMenu(
                                    prefix = currentLanguage.tr("Tema", "Topic", "Tema"),
                                    options = listOf(currentLanguage.tr("Todos", "All", "Todos")) + sections,
                                    selectedIndex = sections.indexOf(questionsSection) + 1,
                                    onSelect = { questionsSection = if (it == 0) "" else sections[it - 1] },
                                    tag = "questions_section_picker"
                                )
                            }
                        }
                    } else if (initialTopTab == 0 || initialTopTab == 2) {
                        // Landscape phone: Doctrina and Historia keep their list beside the entry, like the other tabs.
                        val listKeys = remember(repository, initialTopTab) {
                            if (initialTopTab == 0) {
                                repository.theTenCommandments.indices.map { "cmd:$it" } +
                                    repository.churchPrecepts.indices.map { "prc:$it" } +
                                    repository.capitalSinsVsVirtues.indices.map { "vice:$it" } +
                                    gravityTitles(currentLanguage).indices.map { "grav:$it" } +
                                    "didache_toc:0"
                            } else {
                                repository.churchHistoryEpochs.indices.map { "epoch:$it" } +
                                    repository.churchSchisms.indices.map { "schism:$it" }
                            }
                        }
                        val listState = rememberAppListDetailState(
                            listKeys,
                            initialKey = top?.takeIf { it in listKeys } ?: defaultEntry,
                            key = "doctrine_list_detail_$initialTopTab"
                        )
                        LaunchedEffect(listState.selectedKey, listState.explicit) {
                            if (listState.explicit) stack = listState.selectedKey.orEmpty()
                        }
                        LaunchedEffect(top) {
                            if (top != null && top in listKeys && top != listState.selectedKey) listState.select(top)
                        }
                        AppTwoPane(
                            state = listState,
                            listHeader = { RootHeader(spec) },
                            list = { headerItem ->
                                saveable.SaveableStateProvider(key = "two_pane_list") {
                                    if (initialTopTab == 0) {
                                        MoralDoctrineRoot(
                                            repository, currentLanguage, listNav, spec,
                                            headerItem = headerItem,
                                            onSelect = { listState.select(it) }
                                        )
                                    } else {
                                        HistoryRoot(
                                            repository, currentLanguage, listNav, spec,
                                            headerItem = headerItem,
                                            onSelect = { listState.select(it) }
                                        )
                                    }
                                }
                            },
                            detail = {
                                AnimatedContent(
                                    targetState = stack,
                                    transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(120)) },
                                    label = "doctrineDetailPane"
                                ) { s ->
                                    saveable.SaveableStateProvider(key = "two_pane_detail:$s") {
                                        val entry = s.substringAfterLast('|').takeIf { it.isNotEmpty() } ?: defaultEntry
                                        if (entry != null) {
                                            EntryPage(entry, repository, currentLanguage, nav) {
                                                stack = stack.split('|').filter { e -> e.isNotEmpty() }.dropLast(1).joinToString("|")
                                            }
                                        }
                                    }
                                }
                            }
                        )
                    } else AppTwoPane(
                        list = {
                            saveable.SaveableStateProvider(key = "two_pane_list") {
                                OrdersRoot(repository, currentLanguage, listNav, spec)
                            }
                        },
                        detail = {
                            AnimatedContent(
                                targetState = stack,
                                transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(120)) },
                                label = "doctrineDetailPane"
                            ) { s ->
                                saveable.SaveableStateProvider(key = "two_pane_detail:$s") {
                                    val entry = s.substringAfterLast('|').takeIf { it.isNotEmpty() } ?: defaultEntry
                                    if (entry != null) {
                                        EntryPage(entry, repository, currentLanguage, nav) {
                                            stack = stack.split('|').filter { e -> e.isNotEmpty() }.dropLast(1).joinToString("|")
                                        }
                                    }
                                }
                            }
                        }
                    )
                }
            } else AnimatedContent(
                targetState = stack,
                transitionSpec = {
                    val deeper = targetState.count { it == '|' } + (if (targetState.isEmpty()) 0 else 1) >=
                        initialState.count { it == '|' } + (if (initialState.isEmpty()) 0 else 1)
                    val dx = if (deeper) 1 else -1
                    (fadeIn(tween(250)) + slideInHorizontally(tween(250)) { dx * it / 8 }) togetherWith
                        fadeOut(tween(150))
                },
                label = "doctrinePage"
            ) { s ->
                saveable.SaveableStateProvider(key = s) {
                    val entry = s.substringAfterLast('|').takeIf { it.isNotEmpty() }
                    if (entry == null) {
                        AppInlineTitle(spec.title)
                        when (initialTopTab) {
                            0 -> MoralDoctrineRoot(repository, currentLanguage, nav, spec)
                            1 -> DevotionsExplorerScreen(repository, currentLanguage, nav, spec)
                            2 -> HistoryRoot(repository, currentLanguage, nav, spec)
                            3 -> QuestionsRoot(repository, currentLanguage, nav, spec)
                            4 -> OrdersRoot(repository, currentLanguage, nav, spec)
                            else -> ChurchesNewsRoot(
                                currentLanguage, spec, newsLoader
                            )
                        }
                    } else {
                        EntryPage(entry, repository, currentLanguage, nav) {
                            stack = stack.split('|').filter { e -> e.isNotEmpty() }.dropLast(1).joinToString("|")
                        }
                    }
                }
            }
        }
    }
}

/** Routes "kind:argument" to the page that reads it. */
@Composable
private fun EntryPage(
    entry: String,
    repository: CatholicDataRepository,
    language: AppLanguage,
    nav: DoctrineNav,
    pop: () -> Unit
) {
    val kind = entry.substringBefore(':')
    val arg = entry.substringAfter(':', "")
    val index = arg.toIntOrNull() ?: 0
    when (kind) {
        "cmd", "prc", "vice", "grav", "didache_toc", "didache" -> MoralEntry(kind, index, repository, language, nav)
        "epoch", "schism" -> HistoryEntry(kind, index, repository, language, nav)
        "theme", "qa", "sources" -> QuestionsEntry(kind, index, repository, language, nav)
        "order", "office" -> OrdersEntry(kind, index, repository, language, nav)
        "devotion" -> DevotionDetail(arg, repository, language, nav)
        "parish" -> ParishDetail(arg, repository, language)
        else -> LaunchedEffect(entry) { pop() }
    }
}
