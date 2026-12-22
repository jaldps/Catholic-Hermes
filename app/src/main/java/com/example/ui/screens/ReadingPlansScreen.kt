package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.data.models.AppLanguage
import com.example.data.xref.VerseRef
import com.example.data.prefs.UserPreferencesStore
import com.example.data.repository.CatechismStructureCatalog
import com.example.data.repository.CatholicDataRepository
import com.example.data.repository.PlanProgress
import com.example.data.repository.PlanBibleTarget
import com.example.data.repository.PlanProgressMath
import com.example.data.repository.ReadingPlan
import com.example.data.repository.ReadingPlanLinks
import com.example.data.repository.ReadingPlansCatalog
import com.example.ui.design.AppBackHandler
import com.example.ui.design.AppIconSlot
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import com.example.ui.design.AppIcons
import com.example.ui.design.AppProgressRing
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.example.ui.design.AppBanner
import com.example.ui.design.AppCard
import com.example.ui.design.AppChip
import com.example.ui.design.AppConfirmDialog
import com.example.ui.design.AppDetailHeader
import com.example.ui.design.AppEdgeToEdge
import com.example.ui.design.rememberAppListDetailState
import com.example.ui.design.AppWindowClass
import com.example.ui.design.appIsTwoPane
import com.example.ui.design.appWindowClass
import com.example.ui.design.appIsLandscapePhone
import com.example.ui.design.AppTwoPane
import com.example.ui.design.AppEmptyState
import com.example.ui.design.AppHeroHeader
import com.example.ui.design.AppListGroup
import com.example.ui.design.AppListRow
import com.example.ui.design.AppPrimaryButton
import com.example.ui.design.AppProgressBar
import com.example.ui.design.AppSecondaryButton
import com.example.ui.design.AppSectionHeader
import com.example.ui.design.AppSheet
import com.example.ui.design.appDockInset
import com.example.ui.design.appScreenInsets
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Wires the screen to the stored progress, the Bible edition being read and the app's two reader destinations. */
@Composable
fun ReadingPlansRoute(
    store: UserPreferencesStore,
    repository: CatholicDataRepository,
    language: AppLanguage,
    onOpenBible: (bookId: String, chapter: Int, verseStart: Int?) -> Unit,
    onOpenCatechism: (paragraph: Int) -> Unit,
    /** Opens this plan's page on arrival (the global search). */
    initialPlanId: String? = null,
    /** Back from the plan opened by [initialPlanId] leaves to the caller (the global search) instead of the list. */
    onExitContext: (() -> Unit)? = null
) {
    val scope = rememberCoroutineScope()
    val progress by store.planProgress.collectAsState(initial = emptyMap())
    val date by repository.currentDate.collectAsState()
    val activeEdition by repository.activeBibleEditionId.collectAsState()
    val edition = repository.resolvedEditionId(activeEdition, language)
    fun save(block: suspend () -> Unit) { scope.launch {
        try { block() } catch (e: CancellationException) { throw e } catch (_: Exception) { /* the preferences recovery sheet reports failed writes */ }
    } }
    ReadingPlansScreen(
        language = language,
        progress = progress,
        todayEpochDay = date.toEpochDay(),
        bibleLabel = { raw -> repository.studyScriptureLabel(raw, language, edition) },
        bibleTarget = { raw -> ReadingPlanLinks.bibleTarget(raw, edition) },
        onStart = { id -> save { store.setPlanStart(id, date.toEpochDay()) } },
        onToggleDone = { id, day, done -> save { store.setPlanDayDone(id, day, done) } },
        onRebase = { id, total -> save { store.rebasePlan(id, date.toEpochDay(), total) } },
        onRestart = { id -> save { store.restartPlan(id) } },
        onOpenBibleReading = { raw -> ReadingPlanLinks.bibleTarget(raw, edition)?.let { onOpenBible(it.bookId, it.chapter, it.verse) } },
        onOpenCatechism = onOpenCatechism,
        repository = repository,
        onOpenCrossReference = { target -> onOpenBible(target.bookId, target.chapter, target.verse) },
        initialPlanId = initialPlanId,
        onExitContext = onExitContext
    )
}

@Composable
fun ReadingPlansScreen(
    language: AppLanguage,
    progress: Map<String, PlanProgress>,
    todayEpochDay: Long,
    bibleLabel: (String) -> String,
    onStart: (planId: String) -> Unit,
    onToggleDone: (planId: String, day: Int, done: Boolean) -> Unit,
    onRebase: (planId: String, totalDays: Int) -> Unit,
    onRestart: (planId: String) -> Unit,
    onOpenBibleReading: (raw: String) -> Unit,
    onOpenCatechism: (paragraph: Int) -> Unit,
    initialPlanId: String? = null,
    onExitContext: (() -> Unit)? = null,
    /** Where the cross-references of a day's Bible readings come from; without it the readings offer none. */
    repository: CatholicDataRepository? = null,
    onOpenCrossReference: (VerseRef) -> Unit = {},
    bibleTarget: (String) -> PlanBibleTarget? = { raw -> ReadingPlanLinks.bibleTarget(raw, null) }
) {
    AppEdgeToEdge()
    fun tr(es: String, en: String, pt: String) = when (language) { AppLanguage.ES -> es; AppLanguage.EN -> en; AppLanguage.PT -> pt }
    val catalog = remember { ReadingPlansCatalog.default }
    var retry by remember { mutableIntStateOf(0) }
    var loading by remember { mutableStateOf(true) }
    var plans by remember { mutableStateOf<List<ReadingPlan>?>(null) }
    LaunchedEffect(catalog, retry) {
        loading = true
        plans = withContext(Dispatchers.IO) { catalog.load() }
        loading = false
    }
    var selectedId by rememberSaveable { mutableStateOf<String?>(initialPlanId) }
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    val gutter = Modifier.padding(horizontal = design.spacing.gutter)
    val loaded = plans
    val selected = loaded?.firstOrNull { it.id == selectedId }
    AppBackHandler(enabled = selected != null) {
        if (onExitContext != null && selectedId == initialPlanId) onExitContext() else selectedId = null
    }
    val title = tr("Planes de lectura", "Reading plans", "Planos de leitura")

    fun progressLine(plan: ReadingPlan): String {
        val state = progress[plan.id]
        val start = state?.startEpochDay
            ?: return tr("Sin empezar · ${plan.totalDays} días", "Not started · ${plan.totalDays} days", "Não iniciado · ${plan.totalDays} dias")
        val day = PlanProgressMath.dayIndex(start, todayEpochDay, plan.totalDays)
        val percent = PlanProgressMath.percent(state.done, plan.totalDays)
        return tr("Día $day de ${plan.totalDays} · $percent %", "Day $day of ${plan.totalDays} · $percent%", "Dia $day de ${plan.totalDays} · $percent %")
    }

    val twoPane = appWindowClass() == AppWindowClass.LandscapePhone
    if (twoPane) {
        val planKeys = remember(loaded) { loaded?.map { it.id } ?: emptyList() }
        val paneState = rememberAppListDetailState(planKeys, initialKey = selectedId ?: planKeys.firstOrNull(), key = "plans_list_detail")
        LaunchedEffect(paneState.selectedKey, paneState.explicit) {
            if (paneState.explicit) selectedId = paneState.selectedKey
        }
        AppTwoPane(
            state = paneState,
            list = {
                LazyColumn(
                    Modifier.fillMaxSize().testTag("plans_screen"),
                    contentPadding = PaddingValues(bottom = 32.dp), verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item("header") { AppHeroHeader("heroes/lumen/bible.jpg", title,
                        eyebrow = tr("Un día a la vez", "One day at a time", "Um dia de cada vez")) }
                    if (loading) item("loading") { AppBanner(tr("Cargando…", "Loading…", "Carregando…")) }
                    else if (loaded == null) item("failure") {
                        Column {
                            AppEmptyState(tr("No se pudo abrir el contenido", "Content could not be opened", "Não foi possível abrir o conteúdo"))
                            AppSecondaryButton(tr("Reintentar", "Try again", "Tentar novamente"), { retry++ }, modifier = gutter.fillMaxWidth())
                        }
                    } else items(loaded, key = { it.id }) { plan ->
                        AppCard(onClick = { selectedId = plan.id; paneState.select(plan.id) },
                            modifier = Modifier.padding(horizontal = design.spacing.gutter).testTag("plan_card_${plan.id}")) {
                            Text(plan.title.get(language), style = styles.headline, color = p.textPrimary, modifier = Modifier.semantics { heading() })
                            Spacer(Modifier.height(6.dp))
                            Text(plan.description.get(language), style = styles.subhead, color = p.textSecondary)
                            Spacer(Modifier.height(10.dp))
                            Text(progressLine(plan), style = styles.subhead, color = p.textPrimary, modifier = Modifier.testTag("plan_progress_${plan.id}"))
                        }
                    }
                }
            },
            detail = {
                val chosen = loaded?.firstOrNull { it.id == paneState.selectedKey }
                if (chosen != null) PlanDetail(
                    plan = chosen, state = progress[chosen.id] ?: PlanProgress(), todayEpochDay = todayEpochDay, language = language,
                    progressLine = progressLine(chosen), bibleLabel = bibleLabel, eyebrow = title,
                    onStart = { onStart(chosen.id) },
                    onToggleDone = { day, done -> onToggleDone(chosen.id, day, done) },
                    onRebase = { onRebase(chosen.id, chosen.totalDays) },
                    onRestart = { onRestart(chosen.id) },
                    onOpenBibleReading = onOpenBibleReading, onOpenCatechism = onOpenCatechism,
                    repository = repository, onOpenCrossReference = onOpenCrossReference, bibleTarget = bibleTarget
                ) else AppEmptyState(tr("Elige un plan de la lista", "Choose a plan from the list", "Escolha um plano da lista"))
            }
        )
    } else     Column(Modifier.fillMaxSize().padding(bottom = appDockInset())) {
        if (selected == null) {
            LazyColumn(
                Modifier.weight(1f).fillMaxWidth().testTag("plans_screen"),
                contentPadding = PaddingValues(bottom = 32.dp), verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item("header") { AppHeroHeader("heroes/lumen/bible.jpg", title,
                    eyebrow = tr("Un día a la vez", "One day at a time", "Um dia de cada vez")) }
                if (loading) item("loading") { AppBanner(tr("Cargando…", "Loading…", "Carregando…")) }
                else if (loaded == null) item("failure") {
                    Column {
                        AppEmptyState(tr("No se pudo abrir el contenido", "Content could not be opened", "Não foi possível abrir o conteúdo"))
                        AppSecondaryButton(tr("Reintentar", "Try again", "Tentar novamente"), { retry++ }, modifier = gutter.fillMaxWidth())
                    }
                } else {
                    // The plan under way is the view's one featured card, with the ring of §5.9.
                    val current = loaded.firstOrNull { progress[it.id]?.started == true }
                    items(loaded, key = { it.id }) { plan ->
                    val state = progress[plan.id]
                    val featured = plan.id == current?.id
                    AppCard(onClick = { selectedId = plan.id }, featured = featured,
                        modifier = Modifier.padding(horizontal = design.spacing.gutter).testTag("plan_card_${plan.id}")) {
                        if (featured && state != null) {
                            Text(tr("Plan en curso", "Plan in progress", "Plano em curso"), style = styles.footnote, color = p.textSecondary)
                            Spacer(Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(plan.title.get(language), style = styles.headline, color = p.textPrimary, modifier = Modifier.semantics { heading() })
                                    Spacer(Modifier.height(6.dp))
                                    Text(progressLine(plan), style = styles.subhead, color = p.textPrimary, modifier = Modifier.testTag("plan_progress_${plan.id}"))
                                }
                                Spacer(Modifier.width(14.dp))
                                PlanRing(state, plan.totalDays, language)
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(plan.description.get(language), style = styles.subhead, color = p.textSecondary)
                        } else {
                            Text(plan.title.get(language), style = styles.headline, color = p.textPrimary, modifier = Modifier.semantics { heading() })
                            Spacer(Modifier.height(6.dp))
                            Text(plan.description.get(language), style = styles.subhead, color = p.textSecondary)
                            Spacer(Modifier.height(10.dp))
                            Text(progressLine(plan), style = styles.subhead, color = p.textPrimary, modifier = Modifier.testTag("plan_progress_${plan.id}"))
                            if (state?.started == true) {
                                Spacer(Modifier.height(8.dp))
                                AppProgressBar(PlanProgressMath.percent(state.done, plan.totalDays) / 100f)
                            }
                        }
                    }
                    }
                }
            }
        } else {
            PlanDetail(
                plan = selected, state = progress[selected.id] ?: PlanProgress(), todayEpochDay = todayEpochDay, language = language,
                progressLine = progressLine(selected), bibleLabel = bibleLabel, eyebrow = title,
                onStart = { onStart(selected.id) },
                onToggleDone = { day, done -> onToggleDone(selected.id, day, done) },
                onRebase = { onRebase(selected.id, selected.totalDays) },
                onRestart = { onRestart(selected.id) },
                onOpenBibleReading = onOpenBibleReading, onOpenCatechism = onOpenCatechism,
                repository = repository, onOpenCrossReference = onOpenCrossReference,
                bibleTarget = bibleTarget
            )
        }
    }
}

@Composable
private fun PlanDetail(
    plan: ReadingPlan,
    state: PlanProgress,
    todayEpochDay: Long,
    language: AppLanguage,
    progressLine: String,
    bibleLabel: (String) -> String,
    eyebrow: String,
    onStart: () -> Unit,
    onToggleDone: (day: Int, done: Boolean) -> Unit,
    onRebase: () -> Unit,
    onRestart: () -> Unit,
    onOpenBibleReading: (String) -> Unit,
    onOpenCatechism: (Int) -> Unit,
    repository: CatholicDataRepository?,
    onOpenCrossReference: (VerseRef) -> Unit,
    bibleTarget: (String) -> PlanBibleTarget?
) {
    fun tr(es: String, en: String, pt: String) = when (language) { AppLanguage.ES -> es; AppLanguage.EN -> en; AppLanguage.PT -> pt }
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    val gutter = Modifier.padding(horizontal = design.spacing.gutter)
    val total = plan.totalDays
    val start = state.startEpochDay
    val today = if (start == null) 1 else PlanProgressMath.dayIndex(start, todayEpochDay, total)
    val pending = if (start == null) emptyList() else PlanProgressMath.pending(state.done, today)
    // 0 = follow today; otherwise the day the reader picked.
    var picked by rememberSaveable(plan.id) { mutableIntStateOf(0) }
    val viewDay = if (picked in 1..total) picked else today
    var confirmRestart by rememberSaveable(plan.id) { mutableStateOf(false) }
    val day = plan.day(viewDay)
    val isDone = viewDay in state.done
    // Index 0 is the Today chip; the numbered days start at index 1.
    val chips = rememberLazyListState(initialFirstVisibleItemIndex = viewDay)
    LaunchedEffect(viewDay, design.reduceMotion) {
        // Do not animate an already visible selection (including direct chip taps).
        if (chips.layoutInfo.visibleItemsInfo.none { it.key == viewDay }) {
            if (design.reduceMotion) chips.scrollToItem(viewDay)
            else chips.animateScrollToItem(viewDay)
        }
    }
    val catechismStructure = remember { CatechismStructureCatalog.default.structure }
    // The reading whose cross-references are open, by position in the day.
    var xrefIndex by rememberSaveable(plan.id, viewDay) { mutableStateOf<Int?>(null) }

    val detailState = rememberLazyListState()
    // Selecting a day should reveal its readings and action above the dock.
    val dayScope = rememberCoroutineScope()
    fun selectDay(number: Int) {
        picked = number
        // Header, progress and optional catch-up/completion banner precede day_title.
        val dayIndex = if (pending.isNotEmpty() || state.done.size >= total) 3 else 2
        dayScope.launch { detailState.scrollToItem(dayIndex) }
    }
    LazyColumn(
        Modifier.fillMaxSize().testTag("plan_detail_screen"), state = detailState,
        contentPadding = PaddingValues(bottom = 32.dp), verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item("header") { AppDetailHeader(plan.title.get(language),
            assetPath = if (plan.isCatechism) "heroes/lumen/catechism.jpg" else "heroes/lumen/bible.jpg", eyebrow = eyebrow) }
        if (start == null) {
            item("intro") { Column(gutter, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(plan.description.get(language), style = styles.body, color = p.textSecondary)
                AppPrimaryButton(tr("Empezar hoy", "Start today", "Começar hoje"), onStart, modifier = Modifier.fillMaxWidth().testTag("plan_start"))
            } }
        } else {
            item("progress") {
                // The plan under way: a featured card with the progress ring (CATHOLIC1.md §5.9).
                AppCard(featured = true, modifier = gutter) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PlanRing(state, total, language)
                        Spacer(Modifier.width(16.dp))
                        Text(progressLine, style = styles.headline, color = p.textPrimary,
                            modifier = Modifier.weight(1f).testTag("plan_progress"))
                    }
                }
            }
            if (pending.isNotEmpty()) item("catch_up") { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val n = pending.size
                AppBanner(
                    tr(if (n == 1) "Llevas 1 día pendiente" else "Llevas $n días pendientes",
                        if (n == 1) "You have 1 day to catch up on" else "You have $n days to catch up on",
                        if (n == 1) "Você tem 1 dia pendente" else "Você tem $n dias pendentes"),
                    tr("Puedes leer a tu ritmo o continuar desde hoy.", "Read at your own pace, or carry on from today.",
                        "Você pode ler no seu ritmo ou continuar a partir de hoje."),
                    modifier = Modifier.testTag("plan_catch_up")
                )
                // Side by side, so the day's own action stays above the dock.
                Row(gutter, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AppSecondaryButton(tr("Ver pendientes", "See pending", "Ver pendentes"), { selectDay(pending.first()) },
                        modifier = Modifier.weight(1f).testTag("plan_view_pending"))
                    AppSecondaryButton(tr("Reajustar", "Adjust plan", "Reajustar"), { picked = 0; onRebase(); dayScope.launch { detailState.scrollToItem(0) } },
                        modifier = Modifier.weight(1f).testTag("plan_rebase"))
                }
            } }
            else if (state.done.size >= total) item("complete") {
                AppBanner(tr("Plan completado", "Plan completed", "Plano concluído"),
                    tr("Has leído los ${total} días. Gracias a Dios.", "You have read all $total days. Thanks be to God.", "Você leu os $total dias. Graças a Deus."))
            }
            item("day_title") { AppSectionHeader(
                if (viewDay == today) tr("Hoy · Día $viewDay", "Today · Day $viewDay", "Hoje · Dia $viewDay") else tr("Día $viewDay", "Day $viewDay", "Dia $viewDay"),
                if (isDone) tr("Leído", "Read", "Lido") else null, Modifier.testTag("plan_day_title")) }
            if (day != null) item("readings") {
                // «Leído» is said in words and with a check, never by colour alone.
                val readMark = if (isDone) tr("Leído", "Read", "Lido") else null
                val doneIcon = Icons.Filled.CheckCircle
                AppListGroup {
                    if (day.paragraphs != null) {
                        val paragraphs = day.paragraphs
                        val where = listOfNotNull(
                            catechismStructure.articleTitle(paragraphs.first, language),
                            catechismStructure.articleTitle(paragraphs.last, language)
                        ).distinct().joinToString(" · ").ifBlank { null }
                            ?: tr("Catecismo de la Iglesia Católica", "Catechism of the Catholic Church", "Catecismo da Igreja Católica")
                        val range = if (paragraphs.first == paragraphs.last) "${paragraphs.first}" else "${paragraphs.first}–${paragraphs.last}"
                        val label = if (paragraphs.first == paragraphs.last) tr("Párrafo $range", "Paragraph $range", "Parágrafo $range")
                            else tr("Párrafos $range", "Paragraphs $range", "Parágrafos $range")
                        AppListRow(label,
                            subtitle = listOfNotNull(readMark, where).joinToString(" · "),
                            trailingText = tr("Leer", "Read", "Ler"),
                            leadingIcon = if (isDone) doneIcon else AppIcons.pair(AppIconSlot.CATECHISM).first,
                            onClick = { onOpenCatechism(paragraphs.first) }, modifier = Modifier.testTag("plan_reading_0"))
                    } else day.readings.forEachIndexed { index, raw ->
                        val target = bibleTarget(raw)
                        val continuation = if (target?.continuesInAnotherChapter == true) tr(
                            "Continúa en el capítulo siguiente", "Continues in the next chapter", "Continua no próximo capítulo"
                        ) else null
                        val portion = if (target != null && !target.continuesInAnotherChapter && target.verse != null && target.endVerse != null) {
                            val range = "${target.chapter}:${target.verse}–${target.endVerse}"
                            tr("Leer $range", "Read $range", "Ler $range")
                        } else null
                        AppListRow(bibleLabel(raw), subtitle = listOfNotNull(readMark, continuation, portion).joinToString(" · ").ifBlank { null },
                            leadingIcon = if (isDone) doneIcon else AppIcons.pair(AppIconSlot.BIBLE).first,
                            onClick = { onOpenBibleReading(raw) }, modifier = Modifier.testTag("plan_reading_$index"))
                    }
                }
            }
            // What opens offline and what needs a connection, said before opening (F04). Opening a reading never
            // marks the day: only «Marcar como leído» does.
            if (day != null) item("access") {
                Text(
                    if (day.paragraphs != null) tr(
                        "Abre el texto oficial en vatican.va: necesita conexión.",
                        "Opens the official text on vatican.va: needs a connection.",
                        "Abre o texto oficial no vatican.va: precisa de conexão."
                    ) else tr(
                        "Se abre en la Biblia de la app, sin conexión.",
                        "Opens in the app’s Bible, offline.",
                        "Abre na Bíblia do app, sem conexão."
                    ),
                    style = styles.footnote, color = p.textSecondary,
                    modifier = gutter.testTag("plan_reading_access")
                )
            }
            item("mark") {
                if (isDone) AppSecondaryButton(tr("Leído · Deshacer", "Read · Undo", "Lido · Desfazer"), { onToggleDone(viewDay, false) },
                    modifier = gutter.fillMaxWidth().testTag("plan_mark_done"))
                else AppPrimaryButton(tr("Marcar como leído", "Mark as read", "Marcar como lido"), { onToggleDone(viewDay, true) },
                    modifier = gutter.fillMaxWidth().testTag("plan_mark_done"))
            }
            // Each Bible reading, a chapter, opens the places its verses are cross-referenced; below the
            // day's own action so that "mark as read" stays where it was.
            if (repository != null && day != null && day.paragraphs == null) item("xrefs") {
                Column(
                    Modifier.padding(horizontal = design.spacing.gutter + 4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    day.readings.forEachIndexed { index, raw ->
                        CrossReferenceAction(bibleLabel(raw), language, "plan_xref_$index", { xrefIndex = index })
                    }
                }
            }
            item("other_days") { AppSectionHeader(tr("Otros días", "Other days", "Outros dias")) }
            item("day_nav") { Row(gutter, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AppSecondaryButton(tr("Anterior", "Previous", "Anterior"), { selectDay(viewDay - 1) }, enabled = viewDay > 1,
                    modifier = Modifier.weight(1f).testTag("plan_prev_day"))
                AppSecondaryButton(tr("Siguiente", "Next", "Seguinte"), { selectDay(viewDay + 1) }, enabled = viewDay < total,
                    modifier = Modifier.weight(1f).testTag("plan_next_day"))
            } }
            item("day_picker") {
                LazyRow(state = chips, modifier = Modifier.testTag("plan_day_picker"),
                    contentPadding = PaddingValues(horizontal = design.spacing.gutter), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item("today") { AppChip(tr("Hoy", "Today", "Hoje"), selected = false, onClick = { selectDay(0) }, modifier = Modifier.testTag("plan_today")) }
                    items((1..total).toList(), key = { it }) { n ->
                        AppChip(if (n in state.done) "$n ✓" else "$n", selected = n == viewDay, onClick = { selectDay(n) },
                            modifier = Modifier.testTag("plan_day_$n"))
                    }
                }
            }
            item("restart") { AppSecondaryButton(tr("Reiniciar plan", "Restart plan", "Reiniciar plano"), { confirmRestart = true },
                modifier = gutter.fillMaxWidth().testTag("plan_restart")) }
        }
    }
    val xrefRaw = xrefIndex?.let { day?.readings?.getOrNull(it) }
    if (repository != null && xrefRaw != null) AppSheet(onDismiss = { xrefIndex = null }, tag = "plan_xref_sheet") {
        PassageCrossReferences(repository, xrefRaw, language) { target -> xrefIndex = null; onOpenCrossReference(target) }
    }
    if (confirmRestart) AppConfirmDialog(
        tr("¿Reiniciar este plan?", "Restart this plan?", "Reiniciar este plano?"),
        tr("Se borrarán la fecha de inicio y los días marcados como leídos.", "The start date and the days marked as read will be cleared.",
            "A data de início e os dias marcados como lidos serão apagados."),
        confirmLabel = tr("Reiniciar", "Restart", "Reiniciar"), dismissLabel = tr("Cancelar", "Cancel", "Cancelar"),
        onConfirm = { confirmRestart = false; picked = 0; onRestart() }, onDismiss = { confirmRestart = false },
        destructive = true, tag = "plan_restart_dialog"
    )
}

/** The ring of CATHOLIC1.md §5.9: 72 dp, a `line` track and an `accent` arc; the days read in `title1` over their unit. */
@Composable
private fun PlanRing(state: PlanProgress, totalDays: Int, language: AppLanguage) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    val read = state.done.size
    // The progress line beside it already says the same in words; the ring is not read twice.
    AppProgressRing(
        progress = PlanProgressMath.percent(state.done, totalDays) / 100f,
        size = 72.dp, stroke = 6.dp,
        modifier = Modifier.clearAndSetSemantics { }
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$read", style = styles.title1, color = p.textPrimary)
            Text(
                when (language) {
                    // Days read, not the day the plan is on: «0 leídos» beside «Día 1 de 365» never contradicts it.
                    AppLanguage.ES -> if (read == 1) "leído" else "leídos"
                    AppLanguage.EN -> "read"
                    AppLanguage.PT -> if (read == 1) "lido" else "lidos"
                },
                style = styles.footnote, color = p.textSecondary
            )
        }
    }
}
