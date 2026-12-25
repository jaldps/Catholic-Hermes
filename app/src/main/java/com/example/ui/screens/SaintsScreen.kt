package com.example.ui.screens

import com.example.data.repository.DevotionImageCredits
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.foundation.Image
import com.example.ui.design.rememberAssetBitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import com.example.data.audio.LiturgicalTtsManager
import com.example.ui.design.AppSecondaryCapsule
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.example.ui.design.AppBackHandler
import com.example.ui.design.AppDetailHeader
import com.example.ui.design.AppEdgeToEdge
import com.example.ui.design.appScreenInsets
import com.example.ui.design.appDockInset
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.data.liturgy.GeneralCelebration
import com.example.data.liturgy.GeneralRomanSanctoral
import com.example.data.liturgy.saintDateLabel
import com.example.data.liturgy.saintMonthName
import com.example.data.liturgy.worldSaintSubtitle
import com.example.data.models.AppLanguage
import com.example.data.models.SaintProfile
import com.example.data.models.VaticanPrayer
import com.example.data.repository.PrayerOccasionsCatalog
import com.example.data.repository.OccasionGroup
import com.example.data.liturgy.LiturgicalCalendar
import com.example.ui.design.AppIcons
import com.example.ui.design.AppIconSlot
import com.example.data.models.LocalizedText
import com.example.data.models.WorldRegion
import com.example.data.models.WorldSaint
import com.example.ui.design.AppSegmentedTabs
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Stable
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.foundation.layout.offset
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import com.example.ui.design.AppTextButton
import com.example.data.repository.SaintsCatalog
import com.example.ui.design.AppCard
import com.example.ui.design.AppTwoPane
import com.example.ui.design.rememberAppListDetailState
import com.example.ui.design.AppSheet
import com.example.ui.design.AppWindowClass
import com.example.ui.design.appIsTwoPane
import com.example.ui.design.appIsLandscapePhone
import com.example.ui.design.appWindowClass
import com.example.ui.design.AppChip
import com.example.ui.design.AppDivider
import com.example.ui.design.AppEmptyState
import com.example.R
import com.example.ui.design.AppListGroup
import com.example.ui.design.AppListRow
import com.example.ui.design.AppMenuChip
import com.example.ui.design.AppMenuItem
import com.example.ui.design.AppScreenTitle
import com.example.ui.design.AppSearchField
import com.example.ui.design.AppSecondaryButton
import com.example.data.search.SaintSearch
import com.example.ui.design.AppSectionHeader
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles

/** Non-Lord celebrations of the General Roman Calendar, in calendar order. */
internal fun saintCelebrations(): List<GeneralCelebration> =
    GeneralRomanSanctoral.fixed.filter { !it.isLordFeast }.sortedWith(compareBy({ it.month }, { it.day }, { it.rank.ordinal }))

private fun tr(language: AppLanguage, es: String, en: String, pt: String) = when (language) { AppLanguage.ES -> es; AppLanguage.EN -> en; AppLanguage.PT -> pt }

/** What a saint page shows: a celebration of the General Roman Calendar, or a saint of the world. */
private class SaintPage(
    val key: String,
    val title: LocalizedText,
    val eyebrow: (AppLanguage) -> String,
    val profile: SaintProfile?,
    val world: WorldSaint?
)

private fun saintPage(key: String?, all: List<GeneralCelebration>, profiles: Map<String, SaintProfile>, world: List<WorldSaint>): SaintPage? {
    if (key == null) return null
    all.firstOrNull { it.key == key }?.let { c ->
        return SaintPage(c.key, c.title, { l -> saintDateLabel(c.month, c.day, l) + " · " + c.rank.displayName.get(l) }, profiles[c.key], null)
    }
    return world.firstOrNull { it.key == key }?.let { w -> SaintPage(w.key, w.name, { l -> worldSaintSubtitle(w, l) }, w.profile, w) }
}

/** Search, month, scope and region of the saints list; saved per layout (portrait and landscape keep their own). */
@Stable
private class SaintsFilters(query: String, month: Int, monthBeforeSearch: Int, profilesOnly: Boolean, world: Boolean, region: String) {
    var query by mutableStateOf(query)
    var month by mutableIntStateOf(month)
    private var monthBeforeSearch by mutableIntStateOf(monthBeforeSearch)
    var profilesOnly by mutableStateOf(profilesOnly)
    /** False: General Roman Calendar; true: saints of the world. */
    var world by mutableStateOf(world)
    /** A [WorldRegion.id], or [ALL_REGIONS]. */
    var region by mutableStateOf(region)

    /** Searching covers the whole year; clearing the search goes back to the month that was shown. */
    fun onQuery(value: String) {
        if (query.isBlank() && value.isNotBlank()) { monthBeforeSearch = month; month = 0 }
        else if (query.isNotBlank() && value.isBlank() && month == 0) month = monthBeforeSearch
        query = value
    }

    fun clear() { query = ""; month = 0; monthBeforeSearch = 0; profilesOnly = false; region = ALL_REGIONS }

    companion object {
        const val ALL_REGIONS = "all"
        val Saver = listSaver<SaintsFilters, Any>(
            save = { listOf(it.query, it.month, it.monthBeforeSearch, it.profilesOnly, it.world, it.region) },
            restore = { SaintsFilters(it[0] as String, it[1] as Int, it[2] as Int, it[3] as Boolean, it[4] as Boolean, it[5] as String) }
        )
    }
}

/** Test hook: the month the list opens on (0 = the whole year); null is the current month. */
@androidx.annotation.VisibleForTesting
internal var saintsStartMonthForTests: Int? = null

@androidx.annotation.VisibleForTesting
internal var saintsStartDateForTests: java.time.LocalDate? = null

/** Anchor to today's fixed celebration, or the nearest later day in the month.
 * If the month has ended its celebrations, retain the last one rather than an empty screen. */
internal fun saintsDayAnchor(entries: List<GeneralCelebration>, today: java.time.LocalDate): Int? {
    val days = entries.filter { it.month == today.monthValue }.map { it.day }
    return days.firstOrNull { it >= today.dayOfMonth } ?: days.lastOrNull()
}

/**
 * The list opens on the current month, or on the month of the saint it was opened for, so
 * that saint's row is in view; a saint of the world opens the world list.
 */
@Composable
private fun rememberSaintsFilters(key: String, openedFor: SaintPage? = null): SaintsFilters = rememberSaveable(key = key, saver = SaintsFilters.Saver) {
    val general = openedFor != null && openedFor.world == null
    val month = when {
        general -> openedFor!!.profile?.month?.takeIf { it in 1..12 } ?: 0
        else -> saintsStartMonthForTests ?: (saintsStartDateForTests ?: java.time.LocalDate.now()).monthValue
    }
    SaintsFilters("", month, month, profilesOnly = false, world = openedFor?.world != null, region = SaintsFilters.ALL_REGIONS)
}

/**
 * F03: what a search finds in Santos. It reads the same fields as the global search and matches them the same
 * way ([SaintSearch]): every word must start a word of the name, the row's subtitle, the biography, the
 * observance or the patronages, ignoring accents and case. A celebration without a profile is found by its
 * name and date. Results keep calendar order.
 */
internal class SaintsSearchScope(
    language: AppLanguage,
    all: List<GeneralCelebration>,
    profiles: Map<String, SaintProfile>,
    world: List<WorldSaint>
) {
    private val general = all.map { it to SaintSearch.general(it, profiles[it.key], language) }
    private val worldFields = world.map { it to SaintSearch.world(it, language) }

    fun general(query: String): List<GeneralCelebration> = SaintSearch.tokens(query).let { t -> general.filter { it.second.matches(t) }.map { it.first } }
    fun world(query: String): List<WorldSaint> = SaintSearch.tokens(query).let { t -> worldFields.filter { it.second.matches(t) }.map { it.first } }
}

/** «Calendario general» / «Santos del mundo», above the list. Hidden while searching, which covers both. */
@Composable
private fun SaintsScopeTabs(filters: SaintsFilters, language: AppLanguage) {
    AppSegmentedTabs(
        options = listOf(
            tr(language, "Calendario general", "General calendar", "Calendário geral"),
            tr(language, "Santos del mundo", "Saints of the world", "Santos do mundo")
        ),
        compactOptions = listOf(tr(language, "General", "General", "Geral"), tr(language, "Del mundo", "World", "Do mundo")),
        selectedIndex = if (filters.world) 1 else 0,
        onSelect = { filters.world = it == 1 },
        optionTags = listOf("saints_scope_general", "saints_scope_world"),
        modifier = Modifier.testTag("saints_scope_tabs")
    )
}

@Composable
private fun SaintsRegionChips(filters: SaintsFilters, regions: List<WorldRegion>, language: AppLanguage) {
    val gutter = LocalAppDesign.current.spacing.gutter
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = gutter),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppChip(
            label = tr(language, "Todas", "All", "Todas"),
            selected = filters.region == SaintsFilters.ALL_REGIONS,
            onClick = { filters.region = SaintsFilters.ALL_REGIONS },
            modifier = Modifier.testTag("saints_region_all")
        )
        regions.forEach { r ->
            AppChip(
                label = worldRegionLabel(r, language),
                selected = filters.region == r.id,
                onClick = { filters.region = if (filters.region == r.id) SaintsFilters.ALL_REGIONS else r.id },
                modifier = Modifier.testTag("saints_region_${r.id}")
            )
        }
    }
}

@Composable
private fun SaintsMonthChips(filters: SaintsFilters, hasProfiles: Boolean, language: AppLanguage) {
    val gutter = LocalAppDesign.current.spacing.gutter
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = gutter),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppMenuChip(
            label = if (filters.month == 0) tr(language, "Todos los meses", "All months", "Todos os meses") else saintMonthName(filters.month, language),
            tag = "saints_month_picker",
            items = listOf(AppMenuItem(tr(language, "Todos los meses", "All months", "Todos os meses"), selected = filters.month == 0, tag = "saints_month_0") { filters.month = 0 }) +
                (1..12).map { m -> AppMenuItem(saintMonthName(m, language), selected = filters.month == m, tag = "saints_month_$m") { filters.month = m } }
        )
        if (hasProfiles) {
            AppChip(
                label = tr(language, "Solo con ficha", "With profile only", "Só com ficha"),
                selected = filters.profilesOnly,
                onClick = { filters.profilesOnly = !filters.profilesOnly },
                modifier = Modifier.testTag("saints_profiles_only")
            )
        }
    }
}

/** What the list shows for the current filters: General Roman Calendar rows and world rows. */
private class SaintsVisible(val general: List<GeneralCelebration>, val world: List<WorldSaint>, val searching: Boolean)

@Composable
private fun rememberSaintsVisible(
    filters: SaintsFilters,
    language: AppLanguage,
    all: List<GeneralCelebration>,
    profiles: Map<String, SaintProfile>,
    world: List<WorldSaint>
): SaintsVisible {
    val query = filters.query
    val scope = remember(language, all, profiles, world) { SaintsSearchScope(language, all, profiles, world) }
    val tokens = SaintSearch.tokens(query)
    return remember(tokens, filters.month, filters.profilesOnly, filters.world, filters.region, scope) {
        val searching = tokens.isNotEmpty()
        // A search covers the whole year and both lists; the month and profile chips are hidden meanwhile.
        val general = when {
            searching -> scope.general(query)
            filters.world -> emptyList()
            else -> all.filter { c -> (filters.month == 0 || c.month == filters.month) && (!filters.profilesOnly || c.key in profiles) }
        }
        val worldRows = when {
            searching -> scope.world(query)
            filters.world -> world.filter { filters.region == SaintsFilters.ALL_REGIONS || it.region.id == filters.region }
            else -> emptyList()
        }
        SaintsVisible(general, worldRows, searching)
    }
}

/**
 * The list under the header, shared by every layout: scope tabs, then the General Roman
 * Calendar by month, the saints of the world by region, or, while searching, both scopes
 * under their own heading. [monthChips] puts the month filter inline (portrait); the
 * landscape layout keeps it in its filter sheet.
 */
private fun LazyListScope.saintsListItems(
    filters: SaintsFilters,
    language: AppLanguage,
    visible: SaintsVisible,
    profiles: Map<String, SaintProfile>,
    world: List<WorldSaint>,
    selectedKey: String?,
    markSelection: Boolean,
    onOpen: (String) -> Unit,
    monthChips: Boolean,
    gutter: androidx.compose.ui.unit.Dp,
    cardGap: androidx.compose.ui.unit.Dp,
    dayAnchor: Int? = null
) {
    val searching = visible.searching
    val regions = worldRegionOrder.filter { r -> world.any { it.region == r } }
    if (world.isNotEmpty() && !searching) item(key = "scope") {
        SaintsScopeTabs(filters, language)
        Spacer(Modifier.height(10.dp))
    }
    if (filters.world && !searching) {
        if (regions.size > 1) item(key = "regions") { SaintsRegionChips(filters, regions, language); Spacer(Modifier.height(6.dp)) }
    } else if (monthChips && !searching) item(key = "months") {
        SaintsMonthChips(filters, profiles.isNotEmpty(), language)
        Spacer(Modifier.height(6.dp))
    }

    fun generalRow(c: GeneralCelebration): @Composable () -> Unit = {
        val has = c.key in profiles
        AppListRow(
            title = c.title.get(language),
            subtitle = saintDateLabel(c.month, c.day, language) + " · " + c.rank.displayName.get(language),
            showsNavigationAffordance = has,
            selected = c.key == selectedKey,
            onClick = if (has) ({ onOpen(c.key) }) else null,
            modifier = Modifier.testTag("saint_row_${c.key}")
                .then(if (markSelection) Modifier.semantics { selected = c.key == selectedKey } else Modifier)
        )
    }
    fun worldRow(w: WorldSaint): @Composable () -> Unit = {
        AppListRow(
            title = w.name.get(language),
            subtitle = worldSaintSubtitle(w, language),
            selected = w.key == selectedKey,
            onClick = { onOpen(w.key) },
            modifier = Modifier.testTag("saint_row_${w.key}")
                .then(if (markSelection) Modifier.semantics { selected = w.key == selectedKey } else Modifier)
        )
    }
    fun group(key: String, header: String?, headerTag: String, rows: List<@Composable () -> Unit>) {
        if (header != null && headerTag.isNotEmpty()) item(key = "h_$key") { AppSectionHeader(title = header, modifier = Modifier.testTag(headerTag)) }
        item(key = "g_$key") {
            AppListGroup { rows.forEach { it() } }
            Spacer(Modifier.height(cardGap))
        }
    }

    val generalVisible = visible.general
    val worldVisible = visible.world

    if (generalVisible.isEmpty() && worldVisible.isEmpty()) {
        item(key = "empty") {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = gutter, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AppEmptyState(
                    title = tr(language, "Nada coincide", "Nothing matches", "Nada corresponde"),
                    body = tr(language, "Prueba con otra búsqueda o quita los filtros.", "Try another search or clear the filters.", "Tente outra busca ou limpe os filtros."),
                    modifier = Modifier.testTag("list_empty"),
                    illustration = R.drawable.ill_empty_search
                )
                AppSecondaryCapsule(
                    label = tr(language, "Quitar filtros", "Clear filters", "Limpar filtros"),
                    onClick = { filters.clear() },
                    tag = "saints_clear_filters"
                )
            }
        }
    } else if (searching) {
        // Each result says which list it belongs to.
        if (generalVisible.isNotEmpty()) {
            item(key = "h_general") {
                AppSectionHeader(title = tr(language, "Calendario general", "General calendar", "Calendário geral"), modifier = Modifier.testTag("saints_results_general"))
            }
            generalVisible.groupBy { it.month }.forEach { (m, entries) -> group("search_month_$m", null, "", entries.map { generalRow(it) }) }
        }
        if (worldVisible.isNotEmpty()) group("world", tr(language, "Santos del mundo", "Saints of the world", "Santos do mundo"), "saints_results_world", worldVisible.map { worldRow(it) })
    } else if (filters.world) {
        // One region chosen: its chip already names it, so no heading repeats it.
        val single = filters.region != SaintsFilters.ALL_REGIONS
        worldVisible.groupBy { it.region }.toSortedMap(compareBy { worldRegionOrder.indexOf(it) }).forEach { (r, entries) ->
            group("region_${r.id}", if (single) null else worldRegionLabel(r, language), "saints_region_header_${r.id}", entries.map { worldRow(it) })
        }
    } else {
        // One month chosen: the month chip already names it, so no heading repeats it (N3).
        val single = filters.month != 0
        generalVisible.groupBy { it.month }.forEach { (m, entries) ->
            if (single && dayAnchor != null) {
                val (earlier, current) = entries.partition { it.day < dayAnchor }
                if (earlier.isNotEmpty()) group("month_${m}_earlier", null, "", earlier.map { generalRow(it) })
                if (current.isNotEmpty()) group("month_$m", null, "", current.map { generalRow(it) })
            } else group("month_$m", if (single) null else saintMonthName(m, language), "saints_month_header_$m", entries.map { generalRow(it) })
        }
    }
}

/**
 * Saints of the General Roman Calendar and saints of the world, for the landscape phone.
 * Every celebration is listed; those with an editorial profile open a detail page.
 */
@Composable
fun SaintsScreenLandscape(
    currentLanguage: AppLanguage,
    modifier: Modifier = Modifier,
    ttsManager: LiturgicalTtsManager? = null,
    initialKey: String? = null,
    onExitContext: (() -> Unit)? = null,
    prayers: List<VaticanPrayer> = emptyList(),
    onOpenPrayer: ((String) -> Unit)? = null
) {
    val catalog = remember { SaintsCatalog.default }
    val profiles = catalog.byKey
    val world = catalog.world
    val all = remember { saintCelebrations() }
    val keys = remember(all, profiles, world) { all.filter { it.key in profiles }.map { it.key } + world.map { it.key } }
    val state = rememberAppListDetailState(keys, initialKey, key = "saints_list_detail")
    val filters = rememberSaintsFilters("saints_filters_landscape", saintPage(initialKey, all, profiles, world))
    var filtersOpen by rememberSaveable(key = "saints_filters_open") { mutableStateOf(false) }
    val language = currentLanguage
    val searching = filters.query.isNotBlank()

    if (onExitContext != null && state.explicit && state.selectedKey == initialKey) AppBackHandler { onExitContext() }
    AppTwoPane(
        state = state,
        modifier = modifier,
        listHeader = {
            AppDetailHeader(
                assetPath = "heroes/lumen/saints.jpg",
                title = tr(language, "Santos", "Saints", "Santos"),
                eyebrow = if (world.isEmpty()) tr(language, "Calendario Romano General", "General Roman Calendar", "Calendário Romano Geral") else null
            )
        },
        search = {
            AppSearchField(
                value = filters.query,
                onValueChange = { filters.onQuery(it) },
                placeholder = tr(language, "Buscar un santo", "Search for a saint", "Buscar um santo"),
                modifier = Modifier.fillMaxWidth().testTag("saints_search")
            )
        },
        // The month filter belongs to the General Roman Calendar; the world list filters by region inline.
        onOpenFilters = if (filters.world || searching) null else ({ filtersOpen = true }),
        filterLabel = tr(language, "Filtros", "Filters", "Filtros"),
        activeFilters = {
            if (!filters.world && !searching) {
                if (filters.month != 0) AppChip(label = saintMonthName(filters.month, language), selected = true, onClick = { filters.month = 0 }, modifier = Modifier.testTag("saints_month_chip"))
                if (filters.profilesOnly) AppChip(
                    label = tr(language, "Solo con ficha", "With profile only", "Só com ficha"),
                    selected = true,
                    onClick = { filters.profilesOnly = false },
                    modifier = Modifier.testTag("saints_profiles_chip")
                )
            }
        },
        list = { headerItem ->
            val design = LocalAppDesign.current
            val visible = rememberSaintsVisible(filters, language, all, profiles, world)
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(bottom = appDockInset()).testTag("saints_screen"),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                item(key = "title") { headerItem(); Spacer(Modifier.height(6.dp)) }
                saintsListItems(
                    filters, language, visible, profiles, world, state.selectedKey, markSelection = state.selectedKey != null,
                    onOpen = { state.select(it) }, monthChips = false, gutter = design.spacing.gutter, cardGap = design.spacing.cardGap
                )
            }
        },
        detail = { key ->
            val page = saintPage(key, all, profiles, world)
            if (page != null) {
                androidx.compose.runtime.key(page.key) {
                    SaintDetail(page, language, { state.showList() }, Modifier, ttsManager, prayers, onOpenPrayer, showBack = !appIsTwoPane())
                }
            } else {
                AppEmptyState(
                    title = tr(language, "Selecciona un santo", "Select a saint", "Selecione um santo"),
                    body = tr(language, "Elige una entrada de la lista para ver su ficha.", "Choose an entry from the list to see its profile.", "Escolha uma entrada da lista para ver o perfil."),
                    modifier = Modifier.testTag("list_empty").padding(16.dp)
                )
            }
        }
    )
    if (filtersOpen) {
        AppSheet(
            onDismiss = { filtersOpen = false },
            title = tr(language, "Filtros", "Filters", "Filtros"),
            tag = "saints_filter_sheet"
        ) {
            AppMenuChip(
                label = if (filters.month == 0) tr(language, "Todos los meses", "All months", "Todos os meses") else saintMonthName(filters.month, language),
                tag = "saints_month_picker",
                items = listOf(AppMenuItem(tr(language, "Todos los meses", "All months", "Todos os meses"), selected = filters.month == 0, tag = "saints_month_0") { filters.month = 0 }) +
                    (1..12).map { m -> AppMenuItem(saintMonthName(m, language), selected = filters.month == m, tag = "saints_month_$m") { filters.month = m } }
            )
            if (profiles.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                AppChip(
                    label = tr(language, "Solo con ficha", "With profile only", "Só com ficha"),
                    selected = filters.profilesOnly,
                    onClick = { filters.profilesOnly = !filters.profilesOnly },
                    modifier = Modifier.testTag("saints_profiles_only")
                )
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

/** C02 links a prayer occasion to a celebration. A joint feast can have prayers
 * for only one of its saints, so always show the actual prayer title in the reader. */
internal fun prayersForSaint(key: String, language: AppLanguage, prayers: List<VaticanPrayer>): List<VaticanPrayer> {
    val ids = PrayerOccasionsCatalog.default.occasions.asSequence()
        .filter { occasion -> occasion.group == OccasionGroup.SAINT &&
            occasion.calendar.any { it == key || LiturgicalCalendar.sanctoralAliases[it] == key } }
        .flatMap { it.prayerIds.asSequence() }.distinct().toList()
    if (ids.isEmpty()) return emptyList()
    val byId = prayers.associateBy { it.id }
    return ids.mapNotNull(byId::get).filter {
        it.title.get(language).isNotBlank() && it.leaderText.get(language).isNotBlank()
    }
}

@Composable
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
private fun SaintDetail(
    page: SaintPage,
    language: AppLanguage,
    onBack: () -> Unit,
    modifier: Modifier,
    ttsManager: LiturgicalTtsManager?,
    prayers: List<VaticanPrayer>,
    onOpenPrayer: ((String) -> Unit)?,
    /** False in the two-pane layout, where the list is always on screen and there is nothing to go back to. */
    showBack: Boolean = true
) {
    AppEdgeToEdge()
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val palette = design.palette
    val profile = page.profile
    val bio = profile?.bio?.get(language).orEmpty()
    val patronages = profile?.patronages?.get(language).orEmpty()
    val quote = profile?.quote
    val quoteText = quote?.text?.get(language).orEmpty()

    // Read aloud: the name, then the biography, through the shared narrator.
    val saintTitle = page.title.get(language)
    val speakText = if (bio.isBlank()) "" else "$saintTitle.\n\n$bio"
    val narrating by (ttsManager?.currentlySpeaking ?: remember { kotlinx.coroutines.flow.MutableStateFlow<String?>(null) }).collectAsState()
    val listening = speakText.isNotEmpty() && narrating == speakText
    DisposableEffect(page.key, ttsManager) { onDispose { if (ttsManager != null && narrating == speakText) ttsManager.leaveScreen() } }

    if (showBack) AppBackHandler(onBack = onBack)
    val hideContentImageInWide = appIsTwoPane() || appIsLandscapePhone()
    val gutter = design.spacing.gutter
    val card = Modifier.fillMaxWidth().padding(horizontal = gutter).widthIn(max = design.spacing.readingMaxWidth + gutter * 2)
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val images = remember(context) { DevotionImageCredits.install(context); DevotionImageCredits.saints }
    // Saints of the world have no portrait yet: the generic art stands in, never another saint's image.
    val imagePath = remember(images, page.key) { if (page.world != null) null else images.imagePath(page.key) }
    val credit = remember(images, imagePath) { imagePath?.let { images.credit(page.key) } }
    val choices = remember(page.key, language, prayers) {
        if (page.world == null && profile != null && prayers.isNotEmpty()) prayersForSaint(page.key, language, prayers)
        else emptyList()
    }
    var choosingFor by rememberSaveable { mutableStateOf<String?>(null) }
    val pray = tr(language, "Rezar", "Pray", "Rezar")
    if (choosingFor == page.key && choices.isNotEmpty() && onOpenPrayer != null) {
        AppSheet(title = saintTitle, tag = "saint_prayer_choices", onDismiss = { choosingFor = null }) {
            AppListGroup(Modifier.padding(horizontal = gutter)) {
                choices.forEach { prayer ->
                    AppListRow(title = prayer.title.get(language), modifier = Modifier.testTag("saint_prayer_${prayer.id}"),
                        onClick = { choosingFor = null; onOpenPrayer(prayer.id) })
                }
            }
        }
    }
    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("saint_detail"),
        contentPadding = PaddingValues(bottom = appDockInset() + 32.dp),
        verticalArrangement = Arrangement.spacedBy(design.spacing.cardGap)
    ) {
        item {
            AppDetailHeader(
                title = saintTitle,
                assetPath = imagePath ?: "heroes/lumen/saints.jpg",
                eyebrow = page.eyebrow(language)
            )
            val listen = ttsManager != null && speakText.isNotEmpty()
            if (listen || choices.isNotEmpty()) {
                androidx.compose.foundation.layout.FlowRow(
                    Modifier.padding(horizontal = gutter).padding(top = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (choices.isNotEmpty() && onOpenPrayer != null) AppSecondaryCapsule(
                        label = pray,
                        icon = AppIcons.pair(AppIconSlot.PRAYERS).first,
                        onClick = {
                            if (listening) ttsManager?.stop()
                            if (choices.size == 1) onOpenPrayer(choices.single().id) else choosingFor = page.key
                        },
                        tag = "saint_pray"
                    )
                    if (ttsManager != null && listen) AppSecondaryCapsule(
                        label = if (listening) tr(language, "Detener", "Stop", "Parar") else tr(language, "Escuchar", "Listen", "Ouvir"),
                        icon = if (listening) Icons.Outlined.Stop else Icons.Outlined.VolumeUp,
                        onClick = {
                            if (listening) ttsManager.stop()
                            else { ttsManager.setLanguage(language); ttsManager.speakSingle(speakText, title = saintTitle) }
                        },
                        tag = "saint_listen_button"
                    )
                }
            }
        }
        // Saints of the world: where the day is kept, and who canonized them.
        val world = page.world
        val observance = world?.observance?.get(language).orEmpty()
        val canonized = world?.canonized
        if (world != null && (observance.isNotBlank() || canonized != null)) item(key = "observance") {
            AppCard(card) {
                if (observance.isNotBlank()) {
                    Text(observance, style = styles.callout, color = palette.textPrimary, modifier = Modifier.testTag("saint_observance"))
                }
                if (canonized != null) {
                    if (observance.isNotBlank()) Spacer(Modifier.height(10.dp))
                    val line = canonizationLine(canonized, language)
                    val url = canonized.source
                    if (url != null) {
                        AppTextButton(
                            label = line,
                            onClick = { runCatching { uriHandler.openUri(url) } },
                            trailingIcon = Icons.AutoMirrored.Outlined.OpenInNew,
                            externalDestinationDescription = opensInBrowser(language),
                            modifier = Modifier.offset(x = (-12).dp).testTag("saint_canonized")
                        )
                    } else {
                        Text(line, style = styles.footnote, color = palette.textSecondary, modifier = Modifier.testTag("saint_canonized"))
                    }
                }
            }
        }
        if (imagePath != null && !hideContentImageInWide) item(key = "content_image") {
            Box(Modifier.fillMaxWidth().padding(horizontal = gutter).aspectRatio(4f / 5f).clip(design.shapes.card).background(palette.sunken).testTag("saint_content_image_card")) {
                val portrait = rememberAssetBitmap(imagePath, 900)
                if (portrait != null) Image(
                    bitmap = portrait,
                    contentDescription = tr(language, "Imagen de ", "Image of ", "Imagem de ") + saintTitle,
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    alignment = androidx.compose.ui.Alignment.TopCenter,
                    modifier = Modifier.fillMaxWidth().aspectRatio(4f / 5f).testTag("saint_portrait")
                )
            }
            if (credit != null) {
                Spacer(Modifier.height(6.dp))
                val url = credit.safeUrl
                Text(imageCreditLine(credit, language), style = styles.footnote, color = palette.textSecondary,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = gutter)
                        .then(if (url != null) Modifier.clickable(role = Role.Button) { runCatching { uriHandler.openUri(url) } } else Modifier)
                        .testTag("saint_image_credit"))
            }
        }
        if (bio.isNotBlank()) item {
            AppCard(card) { Text(bio, style = styles.body, color = palette.textPrimary) }
        }
        if (patronages.isNotEmpty()) item {
            AppCard(card) {
                Text(tr(language, "Patronazgos", "Patronage", "Padroados"), style = styles.headline, color = palette.textPrimary, modifier = Modifier.semantics { heading() })
                Spacer(Modifier.height(6.dp))
                Text(patronages.joinToString(" · "), style = styles.callout, color = palette.textSecondary, modifier = Modifier.testTag("saint_patronages"))
            }
        }
        if (quote != null && quoteText.isNotBlank()) item {
            AppCard(card.testTag("saint_quote")) {
                Text("\u201C", style = styles.display, color = palette.accent, modifier = Modifier.height(34.dp).clearAndSetSemantics { })
                Text(quoteText, style = styles.quote, color = palette.textPrimary)
                Spacer(Modifier.height(10.dp))
                Text(quote.source, style = styles.footnote, color = palette.textSecondary)
            }
        }
        val sources = profile?.sources.orEmpty()
        if (sources.isNotEmpty()) item {
            Column(Modifier.padding(horizontal = gutter + 4.dp).padding(top = 6.dp).widthIn(max = design.spacing.readingMaxWidth)) {
                Text(tr(language, "Fuentes", "Sources", "Fontes"), style = styles.eyebrow, color = palette.textSecondary, modifier = Modifier.semantics { heading() })
                Spacer(Modifier.height(6.dp))
                Column(Modifier.testTag("saint_sources"), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    sourceLabels(sources).forEach { (label, url) ->
                        if (url == null) Text(label, style = styles.footnote, color = palette.textSecondary)
                        else AppTextButton(
                            label = label,
                            onClick = { runCatching { uriHandler.openUri(url) } },
                            trailingIcon = Icons.AutoMirrored.Outlined.OpenInNew,
                            externalDestinationDescription = opensInBrowser(language),
                            modifier = Modifier.offset(x = (-12).dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SaintsScreenBase(
    currentLanguage: AppLanguage,
    modifier: Modifier = Modifier,
    /** The app's narrator: the profile can be read aloud (notification, focus, sleep timer). */
    ttsManager: LiturgicalTtsManager? = null,
    /** Opens this saint's profile on arrival (global search, «También hoy»); an unknown key shows the list. */
    initialKey: String? = null,
    /** Back from the profile opened by [initialKey] leaves to the caller instead of the list. */
    onExitContext: (() -> Unit)? = null,
    prayers: List<VaticanPrayer> = emptyList(),
    onOpenPrayer: ((String) -> Unit)? = null
) {
    val catalog = remember { SaintsCatalog.default }
    val profiles = catalog.byKey
    val world = catalog.world
    val all = remember { saintCelebrations() }
    var selectedKey by rememberSaveable { mutableStateOf<String?>(initialKey?.takeIf { k -> k in profiles || world.any { it.key == k } }) }
    val selected = saintPage(selectedKey, all, profiles, world)
    val filters = rememberSaintsFilters("saints_filters", saintPage(initialKey, all, profiles, world))

    if (appIsTwoPane()) {
        // Wide windows: the list stays on the left and the profile is on the right, so
        // choosing another saint changes the right pane instead of pushing a page.
        // With nothing chosen, the first profile of the month on show, so its row is in the list.
        val firstKey = if (filters.world) world.firstOrNull { filters.region == SaintsFilters.ALL_REGIONS || it.region.id == filters.region }?.key
            else all.firstOrNull { it.key in profiles && (filters.month == 0 || it.month == filters.month) }?.key
                ?: all.firstOrNull { it.key in profiles }?.key
        val shown = selected ?: saintPage(firstKey, all, profiles, world)
        // Only a profile opened from outside has somewhere to go back to.
        if (onExitContext != null && selectedKey == initialKey) AppBackHandler { onExitContext() }
        AppTwoPane(
            modifier = modifier,
            list = { SaintsList(filters, profiles, world, all, currentLanguage, { selectedKey = it }, Modifier, selectedRowKey = shown?.key) },
            detail = {
                if (shown != null) {
                    androidx.compose.runtime.key(shown.key) {
                        SaintDetail(shown, currentLanguage, {}, Modifier, ttsManager, prayers, onOpenPrayer, showBack = false)
                    }
                }
            }
        )
    } else if (selected != null) {
        val back = { if (onExitContext != null && selectedKey == initialKey) onExitContext() else selectedKey = null }
        AppBackHandler { back() }
        SaintDetail(selected, currentLanguage, { back() }, modifier, ttsManager, prayers, onOpenPrayer)
    } else {
        SaintsList(filters, profiles, world, all, currentLanguage, { selectedKey = it }, modifier,
            startAtToday = initialKey == null && (saintsStartMonthForTests == null || saintsStartDateForTests != null))
    }
}

@Composable
fun SaintsScreen(
    currentLanguage: AppLanguage,
    modifier: Modifier = Modifier,
    ttsManager: com.example.data.audio.LiturgicalTtsManager? = null,
    initialKey: String? = null,
    onExitContext: (() -> Unit)? = null,
    prayers: List<VaticanPrayer> = emptyList(),
    onOpenPrayer: ((String) -> Unit)? = null
) {
    if (appWindowClass() == AppWindowClass.LandscapePhone) {
        SaintsScreenLandscape(currentLanguage, modifier, ttsManager, initialKey, onExitContext, prayers, onOpenPrayer)
    } else {
        SaintsScreenBase(currentLanguage, modifier, ttsManager, initialKey, onExitContext, prayers, onOpenPrayer)
    }
}

@Composable
private fun SaintsList(
    filters: SaintsFilters,
    profiles: Map<String, SaintProfile>,
    world: List<WorldSaint>,
    all: List<GeneralCelebration>,
    language: AppLanguage,
    onOpen: (String) -> Unit,
    modifier: Modifier,
    /** The saint shown in the detail pane of a two-pane layout; its row is marked selected. */
    selectedRowKey: String? = null,
    startAtToday: Boolean = false
) {
    AppEdgeToEdge()
    val design = LocalAppDesign.current
    val searching = filters.query.isNotBlank()
    val visible = rememberSaintsVisible(filters, language, all, profiles, world)
    val today = remember { saintsStartDateForTests ?: java.time.LocalDate.now() }
    val anchor = if (startAtToday && !searching && !filters.world && filters.month == today.monthValue)
        saintsDayAnchor(visible.general, today) else null
    // Keep chronological order and access to earlier days. Splitting the current
    // month's group gives the lazy list a stable item at today's celebration.
    val initialIndex = if (anchor != null) 3 + (if (world.isNotEmpty()) 1 else 0) +
        (if (visible.general.any { it.day < anchor }) 1 else 0) else 0
    // The global back control floats above the edge-to-edge list. Leave the
    // anchored celebration below it, retaining access to the preceding dates.
    val backClearance = com.example.ui.design.appSafeInsets().top + 64.dp
    val clearancePx = with(androidx.compose.ui.platform.LocalDensity.current) { backClearance.roundToPx() }
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = initialIndex,
        initialFirstVisibleItemScrollOffset = if (anchor != null) -clearancePx else 0
    )

    val scrolledPastHeader by remember(listState) { androidx.compose.runtime.derivedStateOf { listState.firstVisibleItemIndex > 0 } }
    Box(modifier.fillMaxSize()) {
    LazyColumn(
        // The header reaches the top edge; scroll-to and keyboard focus stop
        // above the floating dock, where rows can be tapped.
        modifier = Modifier.fillMaxSize().padding(bottom = appDockInset()).testTag("saints_screen"),
        state = listState,
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item(key = "title") {
            AppDetailHeader(
                assetPath = "heroes/lumen/saints.jpg",
                title = tr(language, "Santos", "Saints", "Santos"),
                eyebrow = if (world.isEmpty()) tr(language, "Calendario Romano General", "General Roman Calendar", "Calendário Romano Geral") else null
            )
            Spacer(Modifier.height(6.dp))
        }
        item(key = "search") {
            AppSearchField(
                value = filters.query,
                onValueChange = { filters.onQuery(it) },
                placeholder = tr(language, "Buscar un santo", "Search for a saint", "Buscar um santo"),
                modifier = Modifier.fillMaxWidth().testTag("saints_search")
            )
            Spacer(Modifier.height(10.dp))
        }
        saintsListItems(
            filters, language, visible, profiles, world, selectedRowKey, markSelection = selectedRowKey != null,
            onOpen = onOpen, monthChips = true, gutter = design.spacing.gutter, cardGap = design.spacing.cardGap,
            dayAnchor = anchor
        )
    }
    // Names scrolling under the floating back control fade out before they reach it.
    // A landscape phone keeps that control in the side rail, so there is nothing to clear.
    if (scrolledPastHeader && !com.example.ui.design.appHasCompactHeight()) Box(
        Modifier.fillMaxWidth().height(backClearance).background(
            Brush.verticalGradient(0f to design.palette.canvasTop, 0.8f to design.palette.canvasTop, 1f to design.palette.canvasTop.copy(alpha = 0f))
        )
    )
    }
}

private fun opensInBrowser(language: AppLanguage) = tr(language, "Se abre en el navegador", "Opens in the browser", "Abre no navegador")

/**
 * Sources as shown: a citation stays text; a web address becomes a link named by its site
 * («vatican.va»), numbered when one site is cited more than once.
 */
internal fun sourceLabels(sources: List<String>): List<Pair<String, String?>> {
    fun host(s: String) = s.takeIf { it.startsWith("https://") }
        ?.let { runCatching { java.net.URI(it.trim()).host }.getOrNull() }?.removePrefix("www.")?.takeIf { it.isNotBlank() }
    val hosts = sources.map { host(it) }
    val totals = hosts.filterNotNull().groupingBy { it }.eachCount()
    val seen = HashMap<String, Int>()
    return sources.mapIndexed { i, s ->
        val h = hosts[i] ?: return@mapIndexed s to null
        val n = seen.merge(h, 1, Int::plus)!!
        (if (totals.getValue(h) > 1) "$h ($n)" else h) to s.trim()
    }
}
