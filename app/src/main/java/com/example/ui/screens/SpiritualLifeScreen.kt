package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.audio.LiturgicalTtsManager
import com.example.data.local.JournalEntryEntity
import com.example.data.local.SanctaFidesDao
import com.example.data.models.AppLanguage
import com.example.data.models.GregorianChantItem
import com.example.data.models.TriviaQuestion
import com.example.data.models.ViaCrucisStation
import com.example.data.repository.CatholicDataRepository
import com.example.ui.components.TextFormat
import com.example.ui.components.SecureWindow
import com.example.ui.design.AppBackHandler
import com.example.ui.design.AppChevron
import com.example.ui.design.AppConfirmDialog
import com.example.ui.design.AppContentCard
import com.example.ui.design.AppDetailHeader
import com.example.ui.design.AppEdgeToEdge
import com.example.ui.design.AppEmptyState
import com.example.ui.design.AppStateIllustration
import com.example.R
import com.example.ui.design.AppFilterChips
import com.example.ui.design.AppFilterMenu
import com.example.ui.design.AppGlassIconButton
import com.example.ui.design.AppGlassSurface
import com.example.ui.design.AppInlineTitle
import com.example.ui.design.AppSectionHeader
import com.example.ui.design.AppCard
import com.example.ui.design.AppListRow
import com.example.ui.design.AppGroupedRow
import com.example.ui.design.AppHeroHeader
import com.example.ui.design.appIsLandscapePhone
import com.example.ui.design.AppPageLayout
import com.example.ui.design.AppPageKind
import com.example.ui.design.AppLargeTitleHeader
import com.example.ui.design.AppListGroup
import com.example.ui.design.AppMenu
import com.example.ui.design.AppMenuItem
import com.example.ui.design.AppPrimaryCapsule
import com.example.ui.design.AppProgressBar
import com.example.ui.design.AppRoundPlayButton
import com.example.ui.design.LumenGlyphs
import com.example.ui.design.appDockInset
import com.example.ui.design.lumenCanvas
import com.example.ui.design.lumenGlass
import com.example.ui.design.lumenPress
import com.example.ui.design.rememberFirstAsset
import com.example.ui.design.softShadow
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar

private fun AppLanguage.pick(es: String, en: String, pt: String): String = when (this) {
    AppLanguage.ES -> es
    AppLanguage.EN -> en
    AppLanguage.PT -> pt
}

// ------------------------------------------------------------------- journal

/**
 * A journal category as it is stored and as it is read.
 *
 * [key] is what Room holds and has always held — Spanish — so entries written
 * before the app spoke three languages keep matching their category. Only the
 * label is translated.
 */
private data class JournalCategory(
    val key: String,
    val es: String,
    val en: String,
    val pt: String,
    val pluralEs: String,
    val pluralEn: String,
    val pluralPt: String
)

private val JournalCategories = listOf(
    JournalCategory("Intención", "Intención", "Intention", "Intenção", "Intenciones", "Intentions", "Intenções"),
    JournalCategory("Agradecimiento", "Agradecimiento", "Gratitude", "Agradecimento", "Agradecimientos", "Gratitude", "Agradecimentos"),
    JournalCategory("Examen", "Examen", "Examen", "Exame", "Exámenes", "Examens", "Exames"),
    JournalCategory("Gracia", "Gracia", "Grace", "Graça", "Gracias", "Graces", "Graças")
)

/** A04 step 4: the key of the one category whose entries can be marked as granted. */
private const val JournalIntentionKey = "Intención"

/**
 * A04 step 4: «Concedida» belongs to intentions. An entry of another category keeps a mark it already has
 * (historical marks are neither reinterpreted nor erased) and can still unmark it, but cannot gain a new one.
 */
internal fun journalShowsGranted(category: String, isAnswered: Boolean): Boolean =
    category == JournalIntentionKey || isAnswered

/** Falls back to the stored value, so a category from an older build still reads. */
private fun journalCategoryLabel(key: String, language: AppLanguage): String =
    JournalCategories.firstOrNull { it.key == key }
        ?.let { language.pick(it.es, it.en, it.pt) }
        ?: key

private val MonthsEs = listOf("enero", "febrero", "marzo", "abril", "mayo", "junio", "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre")
private val MonthsEn = listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December")
private val MonthsPt = listOf("janeiro", "fevereiro", "março", "abril", "maio", "junho", "julho", "agosto", "setembro", "outubro", "novembro", "dezembro")

/** "Hoy", "Ayer", "3 de noviembre" (with the year when it is not this one). */
private fun relativeDate(timestamp: Long, language: AppLanguage): String {
    val then = Calendar.getInstance().apply { timeInMillis = timestamp }
    val now = Calendar.getInstance()
    fun dayStart(c: Calendar) = (c.clone() as Calendar).apply {
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    val days = ((dayStart(now) - dayStart(then)) / 86_400_000L).toInt()
    if (days == 0) return language.pick("Hoy", "Today", "Hoje")
    if (days == 1) return language.pick("Ayer", "Yesterday", "Ontem")
    val m = then.get(Calendar.MONTH)
    val d = then.get(Calendar.DAY_OF_MONTH)
    val y = then.get(Calendar.YEAR)
    val sameYear = y == now.get(Calendar.YEAR)
    return language.pick(
        "$d de ${MonthsEs[m]}" + if (sameYear) "" else " de $y",
        "${MonthsEn[m]} $d" + if (sameYear) "" else ", $y",
        "$d de ${MonthsPt[m]}" + if (sameYear) "" else " de $y"
    )
}

/** The title without a trailing "(Canto Gregoriano Simple)" style parenthetical. */
private fun chantDisplayTitle(title: String): String =
    title.replace(Regex("""\s*\([^)]*\)\s*$"""), "").ifBlank { title }

/** "I Estación: Jesús es condenado" → "Jesús es condenado" (the page numbers it). */
private fun stationDisplayTitle(title: String): String =
    if (": " in title) title.substringAfter(": ").ifBlank { title } else title

private const val PAGE_HUB = 0
private const val PAGE_QUIZ = 1
private const val PAGE_STATIONS = 2
private const val PAGE_CHANT = 3

/**
 * Which part of the inner life the hub page shows. [ALL] is the whole screen as it has always been;
 * «Mi camino» shows the journal ([JOURNAL]) and the practices ([PRACTICES]) as two sections of its own.
 */
enum class SpiritualFocus { ALL, JOURNAL, PRACTICES }

/**
 * The inner life: a journal, with the Way of the Cross, a faith quiz and
 * Gregorian chant one tap away.
 *
 * [initialTab] keeps its meaning for the deep links: 0 the hub (journal),
 * 1 the quiz (Home's "Trivia"), 2 the Way of the Cross, 3 the chant. A page
 * opened by a deep link returns to where the reader came from; one opened from
 * the hub returns to the hub.
 */
@Composable
fun SpiritualLifeScreen(
    repository: CatholicDataRepository,
    dao: SanctaFidesDao,
    ttsManager: LiturgicalTtsManager,
    currentLanguage: AppLanguage,
    initialTab: Int = 0,
    modifier: Modifier = Modifier,
    onOpenConfession: () -> Unit = {},
    focus: SpiritualFocus = SpiritualFocus.ALL,
    onOpenFirstFridays: (() -> Unit)? = null
) {
    AppEdgeToEdge()
    val design = LocalAppDesign.current
    val scope = rememberCoroutineScope()
    // A04: only a view that shows the journal observes its full text. «Prácticas» never loads it.
    val journalShown = focus != SpiritualFocus.PRACTICES
    val journal by produceState<List<JournalEntryEntity>?>(initialValue = null, dao, journalShown) {
        if (journalShown) dao.getAllJournalEntries().collect { value = it } else value = null
    }

    var page by rememberSaveable(initialTab) { mutableStateOf(initialTab.coerceIn(PAGE_HUB, PAGE_CHANT)) }
    AppBackHandler(enabled = page != PAGE_HUB && initialTab == PAGE_HUB) { page = PAGE_HUB }
    // The journal (and its composer, below) hides from screenshots and Recents only while it is on screen.
    SecureWindow(enabled = journalShown && page == PAGE_HUB)

    // Composer draft: session memory only (see JournalDraftHolder). Kept when the sheet is closed, cleared once saved.
    val draft = rememberJournalDraft()
    // Whether the sheet is open is not private: it may follow the screen's saved state as before.
    var showComposer by rememberSaveable { mutableStateOf(false) }
    var entryToDelete by remember { mutableStateOf<JournalEntryEntity?>(null) }
    var leavePrompt by remember { mutableStateOf(false) }
    var leaveAfterDiscard by remember { mutableStateOf(false) }
    // Leaving the journal with an unsaved draft asks first: open it to save, or discard it.
    AppBackHandler(enabled = journalShown && page == PAGE_HUB && !showComposer && draft.hasChanges) { leavePrompt = true }
    val backDispatcher = androidx.activity.compose.LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
    LaunchedEffect(leaveAfterDiscard) {
        if (leaveAfterDiscard) {
            leaveAfterDiscard = false
            backDispatcher?.onBackPressed()
        }
    }
    var filterIndex by rememberSaveable { mutableStateOf(0) }

    // Quiz progress.
    val triviaList = repository.triviaQuestions
    var triviaIndex by rememberSaveable { mutableStateOf(0) }
    var selectedOption by rememberSaveable { mutableStateOf(-1) }
    var triviaScore by rememberSaveable { mutableStateOf(0) }
    var hasAnswered by rememberSaveable { mutableStateOf(false) }

    // Audio: the voice is global, but each page shows "stop" only for what it started.
    val isPlayingAudio by ttsManager.isPlaying.collectAsState()
    var playingSource by remember { mutableStateOf<String?>(null) }
    var selectedChantId by rememberSaveable { mutableStateOf(repository.gregorianChants.firstOrNull()?.id) }
    // Another page or leaving the screen ends the narration (and its notification).
    DisposableEffect(page) { onDispose { ttsManager.stop() } }

    val hubListState = rememberLazyListState()

    Box(
        modifier
            .fillMaxSize()
            .testTag("spiritual_life_screen")
    ) {
        AnimatedContent(
            targetState = page,
            transitionSpec = {
                val forward = targetState != PAGE_HUB
                val dir = if (forward) 1 else -1
                (slideInHorizontally(tween(if (design.reduceMotion) 0 else 300)) { dir * it / 3 } + fadeIn(tween(if (design.reduceMotion) 0 else 300))) togetherWith
                    (slideOutHorizontally(tween(if (design.reduceMotion) 0 else 300)) { -dir * it / 3 } + fadeOut(tween(if (design.reduceMotion) 0 else 200)))
            },
            label = "spiritualPage"
        ) { shown ->
            when (shown) {
                PAGE_QUIZ -> QuizPage(
                    questions = triviaList,
                    index = triviaIndex,
                    score = triviaScore,
                    selectedOption = selectedOption.takeIf { it >= 0 },
                    hasAnswered = hasAnswered,
                    language = currentLanguage,
                    onAnswer = { option ->
                        selectedOption = option
                        hasAnswered = true
                        val correct = triviaList[triviaIndex.coerceIn(triviaList.indices)].correctIndex
                        if (option == correct) triviaScore += 10
                    },
                    onNext = {
                        selectedOption = -1
                        hasAnswered = false
                        if (triviaList.isNotEmpty()) triviaIndex = (triviaIndex + 1) % triviaList.size
                    }
                )

                PAGE_STATIONS -> StationsPage(
                    stations = repository.viaCrucisStations,
                    language = currentLanguage,
                    isPlaying = isPlayingAudio && playingSource == "station",
                    onPlayPause = { station ->
                        if (isPlayingAudio && playingSource == "station") {
                            ttsManager.stop()
                        } else {
                            if (isPlayingAudio) ttsManager.stop()
                            playingSource = "station"
                            ttsManager.speakDialogue(
                                station.meditation.get(currentLanguage),
                                station.prayer.get(currentLanguage),
                                currentLanguage.pick("Vía Crucis", "Stations of the Cross", "Via Sacra") +
                                    " · " + station.title.get(currentLanguage)
                            )
                        }
                    }
                )

                PAGE_CHANT -> ChantPage(
                    chants = repository.gregorianChants,
                    selectedChantId = selectedChantId,
                    playingChantId = if (isPlayingAudio) playingSource?.removePrefix("chant:")
                        ?.takeIf { playingSource?.startsWith("chant:") == true } else null,
                    language = currentLanguage,
                    onSelect = { chant ->
                        selectedChantId = if (selectedChantId == chant.id) null else chant.id
                    },
                    onTogglePlayback = { chant ->
                        selectedChantId = chant.id
                        if (isPlayingAudio && playingSource == "chant:${chant.id}") {
                            ttsManager.stop()
                        } else {
                            if (isPlayingAudio) ttsManager.stop()
                            playingSource = "chant:${chant.id}"
                            ttsManager.speakSingle(chant.latinLyrics, title = chant.title)
                        }
                    }
                )

                else -> SpiritualHub(
                    listState = hubListState,
                    focus = focus,
                    entries = journal,
                    filterIndex = filterIndex,
                    onFilter = { filterIndex = it },
                    language = currentLanguage,
                    onOpenPage = { page = it },
                    onOpenConfession = onOpenConfession,
                    onOpenFirstFridays = onOpenFirstFridays,
                    onToggleAnswered = { entry ->
                        scope.launch { dao.updateJournalEntry(entry.copy(isAnswered = !entry.isAnswered)) }
                    },
                    onRequestDelete = { entryToDelete = it },
                    onEdit = { draft.startEdit(it) },
                    onCompose = { prompt, category ->
                        // A suggested prompt never overwrites unsaved writing.
                        if (!draft.hasChanges) {
                            if (prompt != null) draft.title = prompt
                            if (category != null) draft.category = category
                        }
                        showComposer = true
                    }
                )
            }
        }
    }

    if (showComposer) {
        JournalComposer(
            language = currentLanguage,
            title = draft.title,
            onTitleChange = { draft.title = it },
            category = draft.category,
            onCategoryChange = { draft.category = it },
            content = draft.content,
            onContentChange = { draft.content = it },
            onSave = {
                if (draft.title.isNotBlank()) {
                    val entry = JournalEntryEntity(
                        title = draft.title.trim(),
                        category = draft.category,
                        content = draft.content
                    )
                    scope.launch {
                        dao.insertJournalEntry(entry)
                        draft.clearText()
                        showComposer = false
                    }
                }
            },
            onDismiss = { showComposer = false }
        )
    }

    draft.editing?.let { original ->
        JournalComposer(
            language = currentLanguage,
            title = draft.editTitle,
            onTitleChange = { draft.editTitle = it },
            category = draft.editCategory,
            onCategoryChange = { draft.editCategory = it },
            content = draft.editContent,
            onContentChange = { draft.editContent = it },
            onSave = {
                if (draft.editTitle.isNotBlank()) {
                    // Same id, date, mark and notes: only the writer's text and category change.
                    val corrected = original.copy(title = draft.editTitle.trim(), content = draft.editContent, category = draft.editCategory)
                    scope.launch {
                        runCatching { dao.updateJournalEntry(corrected) }
                            .onSuccess { draft.endEdit() }
                            .onFailure { draft.editFailed = true }
                    }
                }
            },
            onDismiss = { draft.endEdit() },
            editing = true,
            saveFailed = draft.editFailed
        )
    }

    if (leavePrompt) {
        AppConfirmDialog(
            title = currentLanguage.pick("¿Descartar el borrador?", "Discard the draft?", "Descartar o rascunho?"),
            message = currentLanguage.pick(
                "Aún no está guardado. Ábrelo para guardarlo o descártalo. Si la app se cierra, el borrador se pierde.",
                "It isn't saved yet. Open it to save it, or discard it. If the app closes, the draft is lost.",
                "Ainda não está salvo. Abra-o para salvar ou descarte-o. Se o app fechar, o rascunho se perde."
            ),
            confirmLabel = currentLanguage.pick("Descartar", "Discard", "Descartar"),
            dismissLabel = currentLanguage.pick("Abrir borrador", "Open draft", "Abrir rascunho"),
            destructive = true,
            tag = "journal_leave_dialog",
            onConfirm = {
                draft.clearText()
                leavePrompt = false
                leaveAfterDiscard = true
            },
            onDismiss = {
                leavePrompt = false
                showComposer = true
            },
            // Back or a tap outside only closes the question; the draft stays and the question returns on the next exit.
            onDismissRequest = { leavePrompt = false }
        )
    }

    entryToDelete?.let { entry ->
        AppConfirmDialog(
            title = currentLanguage.pick("¿Eliminar esta entrada?", "Delete this entry?", "Excluir esta entrada?"),
            message = currentLanguage.pick("No se puede deshacer.", "This can't be undone.", "Isso não pode ser desfeito."),
            confirmLabel = currentLanguage.pick("Eliminar", "Delete", "Excluir"),
            dismissLabel = currentLanguage.pick("Cancelar", "Cancel", "Cancelar"),
            destructive = true,
            tag = "journal_delete_dialog",
            onConfirm = {
                scope.launch { dao.deleteJournalEntry(entry) }
                entryToDelete = null
            },
            onDismiss = { entryToDelete = null }
        )
    }
}

// ----------------------------------------------------------------------- hub

private data class Practice(val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector, val page: Int, val subtitle: String)

@Composable
private fun SpiritualHub(
    listState: androidx.compose.foundation.lazy.LazyListState,
    focus: SpiritualFocus,
    entries: List<JournalEntryEntity>?,
    filterIndex: Int,
    onFilter: (Int) -> Unit,
    language: AppLanguage,
    onOpenPage: (Int) -> Unit,
    onOpenConfession: () -> Unit,
    onOpenFirstFridays: (() -> Unit)?,
    onToggleAnswered: (JournalEntryEntity) -> Unit,
    onRequestDelete: (JournalEntryEntity) -> Unit,
    onEdit: (JournalEntryEntity) -> Unit,
    onCompose: (prompt: String?, category: String?) -> Unit
) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    val dock = appDockInset()
    val hero = rememberFirstAsset("heroes/lumen/spiritual.jpg", "heroes/sunrise_mountains.jpg")
    val practices = listOf(
        Practice(language.pick("Vía Crucis", "Stations of the Cross", "Via-Sacra"), LumenGlyphs.cross, PAGE_STATIONS,
            language.pick("Las estaciones, con meditación y oración", "The stations, with meditation and prayer", "As estações, com meditação e oração")),
        Practice(language.pick("Preguntas de fe", "Faith quiz", "Perguntas de fé"), Icons.Outlined.Quiz, PAGE_QUIZ,
            language.pick("Preguntas para repasar la fe", "Questions to review the faith", "Perguntas para rever a fé")),
        Practice(language.pick("Canto gregoriano", "Gregorian chant", "Canto gregoriano"), Icons.Outlined.MusicNote, PAGE_CHANT,
            language.pick("Cantos para escuchar", "Chants to listen to", "Cantos para ouvir"))
    )

    val showJournal = focus != SpiritualFocus.PRACTICES
    val showPractices = focus != SpiritualFocus.JOURNAL

    if (appIsLandscapePhone()) {
        // The scaffold keeps Back (the spine shows it): a plain detail title above two panes, no side panel.
        com.example.ui.design.AppFullWidth()
        AppEdgeToEdge()
        Column(Modifier.fillMaxSize()) {
                AppDetailHeader(
                    title = language.pick("Vida espiritual", "Spiritual life", "Vida espiritual"),
                    assetPath = hero,
                    root = false,
                    titleTag = "spiritual_life_title"
                )
                // Each pane scrolls on its own (LANDSCAPE-B.md L1), so a long journal never pushes the practices away.
                Row(Modifier.weight(1f).fillMaxWidth()) {
                    val both = showJournal && showPractices
                    // One section alone is capped at 560 dp and left-aligned; two share the width with the 24 dp seam.
                    val paneMod = if (both) Modifier.weight(1f) else Modifier.widthIn(max = 576.dp)
                    if (showJournal) Column(
                        paneMod.fillMaxHeight().verticalScroll(rememberScrollState())
                            .padding(start = 8.dp, end = if (both) 0.dp else 8.dp).padding(bottom = 12.dp)
                    ) {
                      com.example.ui.screens.LandscapeGutter {
                        val gutter = LocalAppDesign.current.spacing.gutter
                        val granted = entries?.count { it.isAnswered } ?: 0
                        // The title, its count and «Nueva entrada» share one row: portrait's floating button
                        // would cover half the pane here.
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            AppSectionHeader(
                                language.pick("Diario", "Journal", "Diário"),
                                if (!entries.isNullOrEmpty()) journalCountLine(entries.size, granted, language, entries.any { journalShowsGranted(it.category, it.isAnswered) }) else null,
                                Modifier.weight(1f)
                            )
                            if (!entries.isNullOrEmpty()) AppPrimaryCapsule(
                                label = language.pick("Nueva entrada", "New entry", "Nova entrada"),
                                onClick = { onCompose(null, null) },
                                icon = Icons.Outlined.Add,
                                fillWidth = false,
                                tag = "add_journal_entry_landscape",
                                modifier = Modifier.padding(end = gutter, top = 6.dp)
                            )
                        }
                        when {
                            entries == null -> repeat(2) { JournalSkeleton() }
                            entries.isEmpty() -> Box(Modifier.testTag("journal_landscape_list")) { JournalEmptyCard(language, onCompose) }
                            else -> Column(Modifier.testTag("journal_landscape_list")) {
                                // The same entry cards as portrait: the text, «Gracia concedida» and delete stay in reach.
                                val showFilters = entries.size >= 6
                                if (showFilters) {
                                    val labels = listOf(language.pick("Todas", "All", "Todas")) +
                                        JournalCategories.map { language.pick(it.pluralEs, it.pluralEn, it.pluralPt) } +
                                        language.pick("Concedidas", "Granted", "Concedidas")
                                    AppFilterMenu(language.pick("Mostrar", "Show", "Mostrar"), labels, filterIndex, onFilter, tag = "journal_filter_menu")
                                    Spacer(Modifier.height(8.dp))
                                }
                                val effectiveFilter = if (showFilters) filterIndex else 0
                                val shown = entries.filter { entry ->
                                    when (effectiveFilter) {
                                        0 -> true
                                        in 1..JournalCategories.size -> entry.category == JournalCategories[effectiveFilter - 1].key
                                        else -> entry.isAnswered
                                    }
                                }
                                if (shown.isEmpty()) Text(
                                    language.pick("Nada en esta categoría todavía.", "Nothing in this category yet.", "Nada nesta categoria ainda."),
                                    style = styles.subhead,
                                    color = p.textSecondary,
                                    modifier = Modifier.padding(horizontal = gutter + 4.dp, vertical = 12.dp)
                                )
                                shown.forEach { entry ->
                                    androidx.compose.runtime.key(entry.id) {
                                        JournalEntryCard(
                                            entry = entry,
                                            language = language,
                                            onToggleAnswered = { onToggleAnswered(entry) },
                                            onDelete = { onRequestDelete(entry) },
                                            onEdit = { onEdit(entry) },
                                            modifier = Modifier.padding(horizontal = gutter).padding(bottom = 12.dp)
                                                .testTag("journal_entry_${entry.id}")
                                        )
                                    }
                                }
                            }
                        }
                      }
                    }
                    if (showPractices) Column(
                        paneMod.fillMaxHeight().verticalScroll(rememberScrollState())
                            .padding(start = if (both) 0.dp else 8.dp, end = 8.dp).padding(bottom = 12.dp)
                    ) {
                      com.example.ui.screens.LandscapeGutter {
                        AppSectionHeader(language.pick("Prácticas", "Practices", "Práticas"), null)
                        AppListGroup(Modifier.testTag("practices_landscape_list")) {
                            practices.forEach { practice ->
                                AppListRow(
                                    title = practice.label,
                                    subtitle = practice.subtitle,
                                    leadingIcon = practice.icon,
                                    onClick = { onOpenPage(practice.page) },
                                    modifier = Modifier.testTag("practice_${practice.page}")
                                )
                            }
                            if (onOpenFirstFridays != null) AppListRow(
                                title = firstFridaysTitle(language),
                                subtitle = language.pick("Seguimiento mensual", "Monthly tracking", "Acompanhamento mensal"),
                                leadingIcon = com.example.ui.design.AppIcons.pair(com.example.ui.design.AppIconSlot.PILGRIMAGE).first,
                                onClick = onOpenFirstFridays,
                                modifier = Modifier.testTag("practice_first_fridays")
                            )
                            AppListRow(
                                title = language.pick("Tentaciones y victorias", "Temptations and victories", "Tentações e vitórias"),
                                subtitle = language.pick("Calendario y registro", "Calendar and record", "Calendário e registro"),
                                onClick = onOpenConfession,
                                modifier = Modifier.testTag("open_temptation_landscape")
                            )
                        }
                      }
                    }
                }
        }
        return
    }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize(),
            state = listState,
            contentPadding = PaddingValues(bottom = dock + 110.dp)
        ) {
            item(key = "life_header") {
                AppDetailHeader(
                    title = when (focus) {
                        SpiritualFocus.JOURNAL -> language.pick("Diario", "Journal", "Diário")
                        SpiritualFocus.PRACTICES -> language.pick("Prácticas", "Practices", "Práticas")
                        SpiritualFocus.ALL -> language.pick("Vida espiritual", "Spiritual life", "Vida espiritual")
                    },
                    assetPath = hero,
                    root = focus == SpiritualFocus.ALL
                )
            }
            if (showPractices) item(key = "life_practices") {
                Column {
                    if (focus == SpiritualFocus.ALL) SectionTitle(language.pick("Prácticas", "Practices", "Práticas"), top = 0.dp)
                    Box(Modifier.testTag("spiritual_life_learn_picker")) {
                        AppListGroup {
                            practices.forEach { practice ->
                                AppListRow(
                                    title = practice.label,
                                    subtitle = practice.subtitle,
                                    leadingIcon = practice.icon,
                                    onClick = { onOpenPage(practice.page) },
                                    modifier = Modifier.testTag("practice_${practice.page}")
                                )
                            }
                            if (onOpenFirstFridays != null) AppListRow(
                                title = firstFridaysTitle(language),
                                subtitle = language.pick("Seguimiento mensual", "Monthly tracking", "Acompanhamento mensal"),
                                leadingIcon = com.example.ui.design.AppIcons.pair(com.example.ui.design.AppIconSlot.PILGRIMAGE).first,
                                onClick = onOpenFirstFridays,
                                modifier = Modifier.testTag("practice_first_fridays")
                            )
                        }
                    }
                }
            }

            if (showJournal) item(key = "journal_title") {
                val granted = entries?.count { it.isAnswered } ?: 0
                Column(
                    Modifier
                        .padding(horizontal = design.spacing.gutter)
                        .padding(top = design.spacing.sectionGap)
                ) {
                    // Inside «Mi camino» the header already says «Diario».
                    if (focus == SpiritualFocus.ALL) Text(language.pick("Diario", "Journal", "Diário"), style = styles.headline, color = p.textPrimary)
                    if (!entries.isNullOrEmpty()) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            journalCountLine(entries.size, granted, language, entries.any { journalShowsGranted(it.category, it.isAnswered) }),
                            style = styles.footnote,
                            color = p.textSecondary
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }

            if (showJournal) when {
                entries == null -> {
                    items(2, key = { "journal_skeleton_$it" }) { JournalSkeleton() }
                }

                entries.isEmpty() -> item(key = "journal_empty") {
                    JournalEmptyCard(language, onCompose)
                }

                else -> {
                    val showFilters = entries.size >= 6
                    if (showFilters) {
                        item(key = "journal_filters") {
                            val labels = listOf(language.pick("Todas", "All", "Todas")) +
                                JournalCategories.map { language.pick(it.pluralEs, it.pluralEn, it.pluralPt) } +
                                language.pick("Concedidas", "Granted", "Concedidas")
                            AppFilterMenu(language.pick("Mostrar", "Show", "Mostrar"), labels, filterIndex, onFilter, tag = "journal_filter_menu")
                            Spacer(Modifier.height(8.dp))
                        }
                    }
                    val effectiveFilter = if (showFilters) filterIndex else 0
                    val shown = entries.filter { entry ->
                        when (effectiveFilter) {
                            0 -> true
                            in 1..JournalCategories.size -> entry.category == JournalCategories[effectiveFilter - 1].key
                            else -> entry.isAnswered
                        }
                    }
                    if (shown.isEmpty()) {
                        item(key = "journal_filtered_empty") {
                            Text(
                                language.pick("Nada en esta categoría todavía.", "Nothing in this category yet.", "Nada nesta categoria ainda."),
                                style = styles.subhead,
                                color = p.textSecondary,
                                modifier = Modifier.padding(horizontal = design.spacing.gutter + 4.dp, vertical = 12.dp)
                            )
                        }
                    }
                    items(shown, key = { it.id }) { entry ->
                        JournalEntryCard(
                            entry = entry,
                            language = language,
                            onToggleAnswered = { onToggleAnswered(entry) },
                            onDelete = { onRequestDelete(entry) },
                                            onEdit = { onEdit(entry) },
                            modifier = Modifier.padding(horizontal = design.spacing.gutter).padding(bottom = 12.dp)
                        )
                    }
                }
            }
            if (showJournal) item(key = "confession_entry") {
                Spacer(Modifier.height(12.dp))
                com.example.ui.design.AppSecondaryButton(
                    language.pick("Confesión", "Confession", "Confissão"), onOpenConfession,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter).testTag("spiritual_confession_entry")
                )
            }

        }

        if (showJournal && !entries.isNullOrEmpty()) {
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, p.canvasBottom.copy(alpha = 0.92f))))
                    .padding(top = 28.dp, bottom = dock + 12.dp),
                contentAlignment = Alignment.Center
            ) {
                AppPrimaryCapsule(
                    label = language.pick("Nueva entrada", "New entry", "Nova entrada"),
                    onClick = { onCompose(null, null) },
                    icon = Icons.Outlined.Add,
                    fillWidth = false,
                    tag = "add_journal_entry_fab"
                )
            }
        }
    }
}

private fun journalCountLine(count: Int, granted: Int, language: AppLanguage, showGranted: Boolean = true): String =
    if (!showGranted) language.pick(
        "$count ${if (count == 1) "entrada" else "entradas"}",
        "$count ${if (count == 1) "entry" else "entries"}",
        "$count ${if (count == 1) "entrada" else "entradas"}"
    ) else journalCountLineWithGranted(count, granted, language)

private fun journalCountLineWithGranted(count: Int, granted: Int, language: AppLanguage): String = language.pick(
    "$count ${if (count == 1) "entrada" else "entradas"} · $granted ${if (granted == 1) "gracia concedida" else "gracias concedidas"}",
    "$count ${if (count == 1) "entry" else "entries"} · $granted ${if (granted == 1) "grace granted" else "graces granted"}",
    "$count ${if (count == 1) "entrada" else "entradas"} · $granted ${if (granted == 1) "graça concedida" else "graças concedidas"}"
)

@Composable
private fun SectionTitle(text: String, top: androidx.compose.ui.unit.Dp = LocalAppDesign.current.spacing.sectionGap) {
    val design = LocalAppDesign.current
    Text(
        text,
        style = LocalAppTextStyles.current.title3,
        color = design.palette.textPrimary,
        modifier = Modifier
            .padding(horizontal = design.spacing.gutter)
            .padding(top = top, bottom = 12.dp)
    )
}

@Composable
private fun JournalSkeleton() {
    val design = LocalAppDesign.current
    val p = design.palette
    AppGlassSurface(
        Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter).padding(bottom = 12.dp),
        contentPadding = PaddingValues(design.spacing.cardPadding)
    ) {
        Column {
            Box(Modifier.width(110.dp).height(11.dp).clip(RoundedCornerShape(6.dp)).background(p.textPrimary.copy(alpha = 0.06f)))
            Spacer(Modifier.height(14.dp))
            Box(Modifier.fillMaxWidth(0.6f).height(16.dp).clip(RoundedCornerShape(8.dp)).background(p.textPrimary.copy(alpha = 0.08f)))
            Spacer(Modifier.height(14.dp))
            Box(Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp)).background(p.textPrimary.copy(alpha = 0.05f)))
            Spacer(Modifier.height(8.dp))
            Box(Modifier.fillMaxWidth(0.8f).height(12.dp).clip(RoundedCornerShape(6.dp)).background(p.textPrimary.copy(alpha = 0.05f)))
        }
    }
}

@Composable
private fun JournalEmptyCard(language: AppLanguage, onCompose: (String?, String?) -> Unit) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    data class Prompt(val text: String, val icon: androidx.compose.ui.graphics.vector.ImageVector, val category: String)
    val prompts = listOf(
        Prompt(language.pick("Una gracia recibida hoy", "A grace received today", "Uma graça recebida hoje"), Icons.Outlined.AutoAwesome, "Gracia"),
        Prompt(language.pick("Una intención para rezar", "An intention to pray for", "Uma intenção para rezar"), Icons.Outlined.VolunteerActivism, "Intención"),
        Prompt(language.pick("Algo por lo que dar gracias", "Something to give thanks for", "Algo por que agradecer"), Icons.Outlined.FavoriteBorder, "Agradecimiento")
    )
    AppCard(Modifier.padding(horizontal = design.spacing.gutter)) {
        AppStateIllustration(R.drawable.ill_empty_journal)
        Spacer(Modifier.height(14.dp))
        Text(language.pick("Tu diario está vacío", "Your journal is empty", "Seu diário está vazio"), style = styles.headline, color = p.textPrimary, modifier = Modifier.semantics { heading() })
        Spacer(Modifier.height(4.dp))
        Text(
            language.pick(
                "Anota intenciones, agradecimientos y gracias recibidas.",
                "Keep your intentions, thanksgivings and the graces you receive.",
                "Anote intenções, agradecimentos e graças recebidas."
            ),
            style = styles.subhead,
            color = p.textSecondary
        )
        Spacer(Modifier.height(10.dp))
        prompts.forEach { prompt ->
            AppListRow(
                title = prompt.text,
                leadingIcon = prompt.icon,
                onClick = { onCompose(prompt.text, prompt.category) }
            )
        }
        Spacer(Modifier.height(16.dp))
        AppPrimaryCapsule(
            label = language.pick("Escribir la primera entrada", "Write your first entry", "Escrever a primeira entrada"),
            onClick = { onCompose(null, null) },
            icon = Icons.Outlined.Add,
            tag = "add_first_journal_entry"
        )
    }
}

@Composable
private fun JournalEntryCard(
    entry: JournalEntryEntity,
    language: AppLanguage,
    onToggleAnswered: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    onEdit: () -> Unit = {}
) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    var expanded by rememberSaveable(entry.id) { mutableStateOf(false) }
    var overflows by remember { mutableStateOf(false) }
    val canExpand = overflows || expanded
    val meta = journalCategoryLabel(entry.category, language) + " · " + relativeDate(entry.timestamp, language)
    val deleteLabel = language.pick("Eliminar entrada", "Delete entry", "Excluir entrada")

    AppGlassSurface(
        modifier = modifier.fillMaxWidth(),
        onClick = if (canExpand) ({ expanded = !expanded }) else null,
        contentPadding = PaddingValues(design.spacing.cardPadding)
    ) {
        Column(
            Modifier.semantics {
                if (canExpand) {
                    stateDescription = if (expanded) language.pick("Expandida", "Expanded", "Expandida")
                    else language.pick("Contraída", "Collapsed", "Recolhida")
                }
            }
        ) {
            Text(meta, style = styles.footnote, color = p.textSecondary)
            Spacer(Modifier.height(6.dp))
            Text(entry.title, style = styles.headline, color = p.textPrimary)
            if (entry.content.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    entry.content,
                    style = styles.reading,
                    color = p.textPrimary,
                    maxLines = if (expanded) Int.MAX_VALUE else 6,
                    overflow = TextOverflow.Ellipsis,
                    onTextLayout = { if (!expanded) overflows = it.hasVisualOverflow },
                    modifier = Modifier.widthIn(max = design.spacing.readingMaxWidth)
                )
                if (overflows && !expanded) {
                    Spacer(Modifier.height(6.dp))
                    Text(language.pick("Leer más", "Read more", "Ler mais"), style = styles.footnote, color = p.textSecondary)
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (journalShowsGranted(entry.category, entry.isAnswered)) {
                    GrantedToggle(entry.isAnswered, language, onToggleAnswered, Modifier.weight(1f).testTag("journal_granted_${entry.id}"))
                } else Spacer(Modifier.weight(1f))
                AppGlassIconButton(
                    icon = Icons.Outlined.Edit,
                    contentDescription = language.pick("Corregir entrada", "Edit entry", "Corrigir entrada"),
                    onClick = onEdit,
                    tag = "journal_edit_${entry.id}"
                )
                AppGlassIconButton(
                    icon = Icons.Outlined.Delete,
                    contentDescription = deleteLabel,
                    onClick = onDelete
                )
            }
        }
    }
}

@Composable
private fun GrantedToggle(granted: Boolean, language: AppLanguage, onToggle: () -> Unit, modifier: Modifier = Modifier) {
    val p = LocalAppDesign.current.palette
    val styles = LocalAppTextStyles.current
    val label = if (granted) language.pick("Gracia concedida", "Grace granted", "Graça concedida")
    else language.pick("Marcar como concedida", "Mark as granted", "Marcar como concedida")
    Row(
        modifier
            .heightIn(min = 44.dp)
            .lumenPress(onToggle, 0.98f, Role.Checkbox)
            .semantics {
                selected = granted
                stateDescription = if (granted) language.pick("Concedida", "Granted", "Concedida") else ""
            },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(if (granted) p.action else Color.Transparent)
                .border(1.5.dp, if (granted) p.success else p.textSecondary, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (granted) Icon(Icons.Filled.Check, null, tint = p.onAction, modifier = Modifier.size(16.dp))
        }
        Spacer(Modifier.width(10.dp))
        Text(label, style = styles.subhead, color = p.textPrimary)
    }
}

// ------------------------------------------------------------------ composer

/**
 * The journal composer's unsaved draft, held in this process's memory only (A04).
 *
 * A ViewModel of the activity keeps it across recreation (rotation, theme or locale change) and while the reader
 * moves around the app, but it is never written to Android's saved-state Bundle, preferences, logs, Room or a
 * backup. Process death loses it by design: there is no auto-persistence.
 */
internal class JournalDraftHolder : androidx.lifecycle.ViewModel() {
    var title by mutableStateOf("")
    var content by mutableStateOf("")
    var category by mutableStateOf(JournalCategories.first().key)
    val hasChanges: Boolean get() = title.isNotBlank() || content.isNotBlank()

    fun clearText() {
        title = ""
        content = ""
    }

    /** A04 step 4: the entry being corrected and its edited text, in session memory only, like the draft. */
    var editing by mutableStateOf<JournalEntryEntity?>(null)
    var editTitle by mutableStateOf("")
    var editContent by mutableStateOf("")
    var editCategory by mutableStateOf(JournalCategories.first().key)
    var editFailed by mutableStateOf(false)

    fun startEdit(entry: JournalEntryEntity) {
        editing = entry; editTitle = entry.title; editContent = entry.content; editCategory = entry.category; editFailed = false
    }

    fun endEdit() {
        editing = null; editTitle = ""; editContent = ""; editFailed = false
    }

    // Never print the private text, should a holder ever reach a log.
    override fun toString(): String = "JournalDraftHolder(hasChanges=$hasChanges)"
}

@Composable
private fun rememberJournalDraft(): JournalDraftHolder {
    val context = LocalContext.current
    val activity = remember(context) {
        generateSequence(context) { (it as? android.content.ContextWrapper)?.baseContext }
            .filterIsInstance<androidx.activity.ComponentActivity>().firstOrNull()
    }
    return remember(activity) {
        if (activity == null) JournalDraftHolder()
        else androidx.lifecycle.ViewModelProvider(activity)[JournalDraftHolder::class.java]
    }
}

@Composable
private fun JournalComposer(
    language: AppLanguage,
    title: String,
    onTitleChange: (String) -> Unit,
    category: String,
    onCategoryChange: (String) -> Unit,
    content: String,
    onContentChange: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
    editing: Boolean = false,
    saveFailed: Boolean = false
) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    val titleFocus = remember { FocusRequester() }
    val bodyFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(200)
        runCatching { if (title.isBlank()) titleFocus.requestFocus() else bodyFocus.requestFocus() }
    }
    val canSave = title.isNotBlank()
    val shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        // The sheet is a window of its own: protect it too while the draft is visible.
        SecureWindow()
        Box(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = if (design.isDark) 0.5f else 0.28f))
                .clickable(remember { MutableInteractionSource() }, null) { onDismiss() }
                .clearAndSetSemantics {}
        )
        Box(Modifier.fillMaxSize().statusBarsPadding().imePadding(), contentAlignment = Alignment.BottomCenter) {
            // Landscape phone: the keyboard leaves a short window, so the sheet is a centred column of reading width and
            // everything under its header (category, title, text) scrolls as one; in portrait only the text scrolls.
            val landscape = appIsLandscapePhone()
            val titleField: @Composable () -> Unit = {
                Box(Modifier.padding(horizontal = design.spacing.gutter)) {
                    if (title.isEmpty()) {
                        Text(language.pick("Título", "Title", "Título"), style = styles.title2, color = p.textTertiary)
                    }
                    BasicTextField(
                        value = title,
                        onValueChange = onTitleChange,
                        textStyle = styles.title2.copy(color = p.textPrimary),
                        cursorBrush = SolidColor(p.textPrimary),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        keyboardActions = KeyboardActions(onNext = { runCatching { bodyFocus.requestFocus() } }),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(titleFocus)
                            .semantics { contentDescription = language.pick("Título", "Title", "Título") }
                            .testTag("journal_title_field")
                    )
                }
            }
            val bodyField: @Composable (Modifier) -> Unit = { boxModifier ->
                Box(boxModifier.padding(horizontal = design.spacing.gutter, vertical = 16.dp)) {
                    if (content.isEmpty()) {
                        Text(
                            language.pick(
                                "Escribe tus palabras al Señor…",
                                "Write your words to the Lord…",
                                "Escreva suas palavras ao Senhor…"
                            ),
                            style = styles.reading,
                            color = p.textTertiary
                        )
                    }
                    BasicTextField(
                        value = content,
                        onValueChange = onContentChange,
                        textStyle = styles.reading.copy(color = p.textPrimary),
                        cursorBrush = SolidColor(p.textPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = if (landscape) 120.dp else 240.dp)
                            .focusRequester(bodyFocus)
                            .semantics { contentDescription = language.pick("Tu escrito", "Your writing", "Seu texto") }
                            .testTag("journal_body_field")
                    )
                }
            }
            Column(
                Modifier
                    .then(if (landscape) Modifier.widthIn(max = 640.dp) else Modifier)
                    .fillMaxWidth()
                    .fillMaxHeight(0.94f)
                    .clip(shape)
                    .background(Brush.verticalGradient(listOf(p.canvasTop, p.canvasBottom)))
                    .border(1.dp, Brush.verticalGradient(listOf(p.glassEdgeTop, Color.Transparent)), shape)
                    .clickable(remember { MutableInteractionSource() }, null) { }
                    .navigationBarsPadding()
                    .testTag("journal_composer")
            ) {
                JournalComposerHeader(language, canSave, onSave, onDismiss, editing)
                if (saveFailed) Text(
                    language.pick("No se pudo guardar el cambio. Tu texto sigue aquí; inténtalo de nuevo.",
                        "The change couldn't be saved. Your text is still here; try again.",
                        "Não foi possível salvar a alteração. Seu texto continua aqui; tente de novo."),
                    style = styles.footnote,
                    color = p.textPrimary,
                    modifier = Modifier.padding(horizontal = design.spacing.gutter, vertical = 4.dp).testTag("journal_save_error")
                )
                if (landscape) {
                    Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())) {
                        JournalCategoryDropdown(language, category, onCategoryChange)
                        Spacer(Modifier.height(8.dp))
                        titleField()
                        Spacer(Modifier.height(8.dp))
                        Box(Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter).height(0.5.dp).background(p.separator))
                        bodyField(Modifier.fillMaxWidth())
                    }
                } else {
                    JournalCategoryDropdown(language, category, onCategoryChange)
                    Spacer(Modifier.height(12.dp))
                    titleField()
                    Spacer(Modifier.height(12.dp))
                    Box(Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter).height(0.5.dp).background(p.separator))
                    bodyField(
                        Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                    )
                }
            }
        }
        }
    }
}

/** Large text gets its own title row and whole-width actions, never squeezed labels. */
@Composable
private fun JournalComposerHeader(language: AppLanguage, canSave: Boolean, onSave: () -> Unit, onDismiss: () -> Unit, editing: Boolean = false) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    BoxWithConstraints(Modifier.fillMaxWidth().testTag("journal_composer_header")) {
        val stacked = maxWidth < 360.dp || styles.body.fontSize.value * LocalDensity.current.fontScale > 22f
        val headingLabel = if (editing) language.pick("Corregir entrada", "Edit entry", "Corrigir entrada")
            else language.pick("Nueva entrada", "New entry", "Nova entrada")
        val cancelLabel = language.pick("Cancelar", "Cancel", "Cancelar")
        val saveLabel = language.pick("Guardar", "Save", "Salvar")
        if (stacked) {
            Column(Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter, vertical = 8.dp)) {
                Text(
                    headingLabel,
                    style = styles.headline,
                    color = p.textPrimary,
                    modifier = Modifier.fillMaxWidth().semantics { heading() }.testTag("journal_composer_heading")
                )
                JournalComposerAction(cancelLabel, "journal_cancel", onDismiss, modifier = Modifier.fillMaxWidth())
                JournalComposerAction(saveLabel, "journal_save", onSave, enabled = canSave, prominent = true, modifier = Modifier.fillMaxWidth())
            }
        } else {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp).heightIn(min = 56.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                JournalComposerAction(cancelLabel, "journal_cancel", onDismiss)
                Text(
                    headingLabel,
                    style = styles.headline,
                    color = p.textPrimary,
                    maxLines = com.example.ui.design.appMaxLines(1),
                    overflow = TextOverflow.Ellipsis,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.weight(1f).semantics { heading() }.testTag("journal_composer_heading")
                )
                JournalComposerAction(saveLabel, "journal_save", onSave, enabled = canSave, prominent = true)
            }
        }
    }
}

@Composable
private fun JournalComposerAction(
    label: String,
    tagPrefix: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    prominent: Boolean = false,
    modifier: Modifier = Modifier
) {
    val p = LocalAppDesign.current.palette
    val styles = LocalAppTextStyles.current
    Box(
        modifier.heightIn(min = 48.dp).testTag("${tagPrefix}_button")
            .lumenPress(onClick, 0.96f, enabled = enabled).padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = if (prominent) Alignment.CenterEnd else Alignment.CenterStart,
        // Whole-width stacked actions also give their labels the available width.
        // Otherwise a no-wrap paragraph can retain the wide constraint while its
        // Text measures to the natural label width, reporting visual overflow.
        propagateMinConstraints = true
    ) {
        Text(
            label,
            style = if (prominent) styles.headline else styles.body,
            color = if (enabled) p.textPrimary else p.inkQuiet,
            softWrap = false,
            textAlign = if (prominent) androidx.compose.ui.text.style.TextAlign.End else androidx.compose.ui.text.style.TextAlign.Start,
            modifier = Modifier.testTag("${tagPrefix}_label")
        )
    }
}

/** One labelled, wrapping field; category keys stay unchanged in Room. */
@Composable
private fun JournalCategoryDropdown(language: AppLanguage, category: String, onSelect: (String) -> Unit) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    var expanded by rememberSaveable { mutableStateOf(false) }
    val label = language.pick("Categoría", "Category", "Categoria")
    val current = journalCategoryLabel(category, language)
    Box(Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter, vertical = 4.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .clip(design.shapes.card)
                .background(p.raised)
                .border(1.dp, p.separator, design.shapes.card)
                .clickable(role = Role.Button) { expanded = true }
                .heightIn(min = 56.dp)
                .semantics {
                    stateDescription = current + ", " + if (expanded) {
                        language.pick("Expandida", "Expanded", "Expandida")
                    } else {
                        language.pick("Contraída", "Collapsed", "Recolhida")
                    }
                }
                .testTag("journal_category_dropdown")
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(label, style = styles.footnote, color = p.textSecondary)
                Text(current, style = styles.body, color = p.textPrimary, modifier = Modifier.testTag("journal_category_value"))
            }
            Spacer(Modifier.width(12.dp))
            AppChevron(Modifier.graphicsLayer { rotationZ = if (expanded) 270f else 90f })
        }
        // Retain an unknown legacy value until the writer explicitly chooses another.
        val options = JournalCategories.map { option ->
            AppMenuItem(
                label = language.pick(option.es, option.en, option.pt),
                selected = category == option.key,
                tag = "journal_category_${option.key}"
            ) { onSelect(option.key) }
        } + if (JournalCategories.none { it.key == category }) {
            listOf(AppMenuItem(current, selected = true) { onSelect(category) })
        } else emptyList()
        AppMenu(expanded, { expanded = false }, options)
    }
}

// ---------------------------------------------------------------------- quiz

private enum class OptionVisual { Idle, Correct, Wrong, Dimmed }

@Composable
private fun QuizPage(
    questions: List<TriviaQuestion>,
    index: Int,
    score: Int,
    selectedOption: Int?,
    hasAnswered: Boolean,
    language: AppLanguage,
    onAnswer: (Int) -> Unit,
    onNext: () -> Unit
) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    val dock = appDockInset()
    val listState = rememberLazyListState()
    val scoreText = language.pick("$score puntos", "$score points", "$score pontos")
    val title = language.pick("Preguntas de fe", "Faith quiz", "Perguntas de fé")

    val question = questions.getOrNull(index.coerceIn(0, (questions.size - 1).coerceAtLeast(0)))
    // New question: back to the top. Answered: bring the verdict and the
    // button into view together with the options.
    LaunchedEffect(index) { listState.scrollToItem(0) }
    LaunchedEffect(hasAnswered) { if (hasAnswered) listState.animateScrollToItem(2) }

    LazyColumn(Modifier.fillMaxSize(), state = listState, contentPadding = PaddingValues(bottom = dock + 24.dp)) {
        item(key = "quiz_header") {
            AppDetailHeader(title = title, assetPath = "heroes/lumen/spiritual.jpg") {
                if (questions.isNotEmpty()) {
                    Box(
                        Modifier
                            .lumenGlass(RoundedCornerShape(percent = 50), strong = true)
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .semantics { contentDescription = scoreText }
                    ) {
                        Text(scoreText, style = styles.caption, color = p.textPrimary)
                    }
                }
            }
        }

        if (question == null) {
            item(key = "quiz_empty") {
                AppEmptyState(
                    title = language.pick("Sin preguntas", "No questions", "Sem perguntas"),
                    body = language.pick(
                        "El cuestionario no tiene preguntas disponibles.",
                        "The quiz has no questions available.",
                        "O questionário não tem perguntas disponíveis."
                    ),
                    icon = Icons.Outlined.Lightbulb
                )
            }
            return@LazyColumn
        }

        item(key = "quiz_meta") {
            val progressLabel = language.pick(
                "Pregunta ${index + 1} de ${questions.size}",
                "Question ${index + 1} of ${questions.size}",
                "Pergunta ${index + 1} de ${questions.size}"
            )
            Column(Modifier.padding(horizontal = design.spacing.gutter)) {
                Text(
                    progressLabel + " · " + question.category.get(language),
                    style = styles.footnote,
                    color = p.textSecondary
                )
                Spacer(Modifier.height(10.dp))
                Box(
                    Modifier
                        .semantics { stateDescription = progressLabel }
                        .testTag("trivia_progress")
                ) {
                    AppProgressBar((index + 1).toFloat() / questions.size, height = 3.dp)
                }
            }
        }

        item(key = "quiz_question") {
            Text(
                question.question.get(language),
                style = styles.title2,
                color = p.textPrimary,
                modifier = Modifier
                    .padding(horizontal = design.spacing.gutter)
                    .padding(top = 22.dp, bottom = 20.dp)
                    .widthIn(max = design.spacing.readingMaxWidth)
            )
        }

        item(key = "quiz_options") {
            AppListGroup {
                question.options.forEachIndexed { optionIndex, option ->
                    val chosen = selectedOption == optionIndex
                    val isCorrect = optionIndex == question.correctIndex
                    // The verdict as text, not only as the mark: a wrong
                    // choice is neither the selected row nor the right one.
                    val stateLabel = when {
                        !hasAnswered && chosen -> language.pick("Seleccionada", "Selected", "Selecionada")
                        hasAnswered && isCorrect -> language.pick("Respuesta correcta", "Correct answer", "Resposta correta")
                        hasAnswered && chosen -> language.pick("Respuesta incorrecta", "Incorrect answer", "Resposta incorreta")
                        else -> null
                    }
                    val visual = when {
                        !hasAnswered -> OptionVisual.Idle
                        isCorrect -> OptionVisual.Correct
                        chosen -> OptionVisual.Wrong
                        else -> OptionVisual.Dimmed
                    }
                    QuizOptionRow(
                        text = option.get(language),
                        visual = visual,
                        stateLabel = stateLabel,
                        onClick = if (hasAnswered) null else ({ onAnswer(optionIndex) })
                    )
                }
            }
        }

        if (hasAnswered) {
            val correct = selectedOption == question.correctIndex
            item(key = "quiz_verdict") {
                AppContentCard(
                    title = if (correct) language.pick("Correcto", "Correct", "Correto")
                    else language.pick("Doctrina católica", "Catholic doctrine", "Doutrina católica"),
                    icon = if (correct) Icons.Outlined.CheckCircle else Icons.Outlined.MenuBook,
                    modifier = Modifier
                        .padding(horizontal = design.spacing.gutter)
                        .padding(top = 20.dp)
                ) {
                    Text(
                        question.doctrinalExplanation.get(language),
                        style = styles.reading,
                        color = p.textPrimary
                    )
                }
            }
            item(key = "quiz_next") {
                AppPrimaryCapsule(
                    label = language.pick("Siguiente pregunta", "Next question", "Próxima pergunta"),
                    onClick = onNext,
                    modifier = Modifier
                        .padding(horizontal = design.spacing.gutter)
                        .padding(top = 16.dp),
                    tag = "next_trivia_question_button"
                )
            }
        }
    }
}

@Composable
private fun QuizOptionRow(text: String, visual: OptionVisual, stateLabel: String?, onClick: (() -> Unit)?) {
    val p = LocalAppDesign.current.palette
    val styles = LocalAppTextStyles.current
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .lumenPress(onClick, 0.99f)
                .heightIn(min = 56.dp)
                .semantics { if (stateLabel != null) stateDescription = stateLabel }
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(if (visual == OptionVisual.Correct) p.action else Color.Transparent)
                    .border(
                        1.5.dp,
                        when (visual) {
                            OptionVisual.Correct -> p.success
                            OptionVisual.Wrong -> p.textPrimary
                            OptionVisual.Dimmed -> p.inkQuiet.copy(alpha = 0.5f)
                            OptionVisual.Idle -> p.inkQuiet
                        },
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                when (visual) {
                    OptionVisual.Correct -> Icon(Icons.Filled.Check, null, tint = p.onAction, modifier = Modifier.size(16.dp))
                    OptionVisual.Wrong -> Icon(Icons.Outlined.Close, null, tint = p.textPrimary, modifier = Modifier.size(14.dp))
                    else -> Unit
                }
            }
            Spacer(Modifier.width(14.dp))
            Text(
                text,
                style = styles.body,
                color = if (visual == OptionVisual.Dimmed) p.textSecondary else p.textPrimary,
                modifier = Modifier.weight(1f)
            )
        }
        Box(Modifier.fillMaxWidth().padding(start = 56.dp).height(0.5.dp).background(p.separator))
    }
}

// ------------------------------------------------------------ way of the cross

@Composable
private fun StationsPage(
    stations: List<ViaCrucisStation>,
    language: AppLanguage,
    isPlaying: Boolean,
    onPlayPause: (ViaCrucisStation) -> Unit
) {
    val design = LocalAppDesign.current
    val p = design.palette
    val dock = appDockInset()
    val hero = rememberFirstAsset("heroes/lumen/via_crucis.jpg", "heroes/lumen/christ_thorns.jpg", "heroes/lumen/spiritual.jpg")
    val label = language.pick("Vía Crucis", "Stations of the Cross", "Via-Sacra")
    AppInlineTitle(label)

    if (stations.isEmpty()) {
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = dock + 24.dp)) {
            item {
                AppDetailHeader(title = label, assetPath = hero, imageHeight = 180.dp)
            }
            item {
                AppEmptyState(
                    title = language.pick("Sin estaciones", "No stations", "Sem estações"),
                    body = language.pick(
                        "El Vía Crucis no está disponible.",
                        "The Stations of the Cross are not available.",
                        "A Via-Sacra não está disponível."
                    )
                )
            }
        }
        return
    }

    val pager = rememberPagerState { stations.size }
    val scope = rememberCoroutineScope()
    val current = pager.currentPage.coerceIn(stations.indices)
    val landscape = com.example.ui.design.appIsLandscapePhone()

    Box(Modifier.fillMaxSize()) {
        HorizontalPager(
            state = pager,
            modifier = Modifier.fillMaxSize(),
            key = { stations[it].stationNumber }
        ) { pageIndex ->
            StationPage(
                station = stations[pageIndex],
                total = stations.size,
                label = label,
                hero = hero,
                language = language,
                bottomPadding = if (landscape) dock + 24.dp else dock + 140.dp,
                landscape = landscape
            )
        }
        Box(
            if (landscape) {
                // Landscape phone: the controls sit at the foot of the station's image, so no veil covers the text.
                Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth(0.46f)
                    .padding(bottom = dock + 20.dp)
            } else Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color.Transparent, p.canvasBottom.copy(alpha = 0.94f))))
                .padding(top = 36.dp, bottom = dock + 12.dp),
            contentAlignment = Alignment.Center
        ) {
            StationTransport(
                isPlaying = isPlaying,
                canPrevious = current > 0,
                canNext = current < stations.size - 1,
                onPrevious = { scope.launch { pager.animateScrollToPage(current - 1) } },
                onNext = { scope.launch { pager.animateScrollToPage(current + 1) } },
                onPlayPause = { onPlayPause(stations[current]) },
                previousLabel = language.pick("Estación anterior", "Previous station", "Estação anterior"),
                nextLabel = language.pick("Estación siguiente", "Next station", "Estação seguinte"),
                playLabel = language.pick("Rezar estación", "Pray this station", "Rezar estação"),
                stopLabel = language.pick("Detener", "Stop", "Parar")
            )
        }
    }
}

@Composable
private fun StationPage(
    station: ViaCrucisStation,
    total: Int,
    label: String,
    hero: String?,
    language: AppLanguage,
    bottomPadding: androidx.compose.ui.unit.Dp,
    landscape: Boolean = false
) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    val progress = language.pick(
        "Estación ${station.stationNumber} de $total",
        "Station ${station.stationNumber} of $total",
        "Estação ${station.stationNumber} de $total"
    )
    val roman = language.pick(
        "Estación ${TextFormat.roman(station.stationNumber)} de ${TextFormat.roman(total)}",
        "Station ${TextFormat.roman(station.stationNumber)} of ${TextFormat.roman(total)}",
        "Estação ${TextFormat.roman(station.stationNumber)} de ${TextFormat.roman(total)}"
    )
    val stationArt = rememberFirstAsset(
        "heroes/viacrucis/station_%02d.jpg".format(station.stationNumber),
        *listOfNotNull(hero).toTypedArray()
    )
    if (landscape) {
        // Landscape phone: the landscape header draws no art, so the station's image gets the left column (with the
        // controls at its foot) and the text scrolls on its own on the right.
        val statusTop = com.example.ui.design.statusBarHeight()
        val art = com.example.ui.design.rememberAssetBitmap(stationArt, 720)
        Row(Modifier.fillMaxSize().testTag("via_crucis_station_landscape")) {
            Box(
                Modifier.weight(0.46f).fillMaxHeight()
                    .padding(start = design.spacing.gutter, end = 12.dp, top = statusTop + 8.dp, bottom = 12.dp)
                    .clip(design.shapes.card)
                    .background(p.separator)
            ) {
                if (art != null) androidx.compose.foundation.Image(
                    bitmap = art,
                    contentDescription = null,
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    alignment = Alignment.TopCenter,
                    modifier = Modifier.matchParentSize()
                )
            }
            LazyColumn(Modifier.weight(0.54f).fillMaxHeight(), contentPadding = PaddingValues(bottom = bottomPadding)) {
                item {
                    AppDetailHeader(
                        title = stationDisplayTitle(station.title.get(language)),
                        eyebrow = label
                    )
                }
                item { StationText(station, total, language, roman, progress) }
            }
        }
        return
    }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = bottomPadding)) {
        item {
            AppDetailHeader(
                title = stationDisplayTitle(station.title.get(language)),
                assetPath = stationArt,
                eyebrow = label,
                imageHeight = 200.dp
            )
        }
        item { StationText(station, total, language, roman, progress) }
    }
}

/** The station's numbering, Scripture, meditation and prayer: the same in both orientations. */
@Composable
private fun StationText(station: ViaCrucisStation, total: Int, language: AppLanguage, roman: String, progress: String) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    Column(Modifier.padding(horizontal = design.spacing.gutter)) {
        Text(roman, style = styles.footnote, color = p.textSecondary)
        Spacer(Modifier.height(8.dp))
        Box(Modifier.semantics { stateDescription = progress }) {
            AppProgressBar(station.stationNumber.toFloat() / total, height = 2.dp)
        }
        Spacer(Modifier.height(design.spacing.sectionGap))
        Column(
            Modifier.widthIn(max = design.spacing.readingMaxWidth),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            Text(
                station.scripture.get(language),
                style = styles.reading.copy(fontStyle = FontStyle.Italic),
                color = p.textSecondary
            )
            Text(station.meditation.get(language), style = styles.reading, color = p.textPrimary)
        }
        Spacer(Modifier.height(design.spacing.sectionGap - 4.dp))
        AppGlassSurface(
            Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(design.spacing.cardPadding)
        ) {
            Column {
                Text(language.pick("Oración", "Prayer", "Oração"), style = styles.eyebrow, color = p.textSecondary)
                Spacer(Modifier.height(8.dp))
                Text(station.prayer.get(language), style = styles.reading, color = p.textPrimary)
            }
        }
    }
}

/** The tags the old buttons carried, on a glass transport capsule. */
@Composable
private fun StationTransport(
    isPlaying: Boolean,
    canPrevious: Boolean,
    canNext: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onPlayPause: () -> Unit,
    previousLabel: String,
    nextLabel: String,
    playLabel: String,
    stopLabel: String
) {
    val p = LocalAppDesign.current.palette
    val shape = RoundedCornerShape(percent = 50)
    Row(
        Modifier.lumenGlass(shape).padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        TransportGlyph(Icons.Filled.SkipPrevious, previousLabel, if (canPrevious) onPrevious else null, "via_crucis_previous_button")
        Box(
            Modifier
                .size(60.dp)
                .lumenPress(onPlayPause, 0.92f)
                .semantics {
                    contentDescription = if (isPlaying) stopLabel else playLabel
                    stateDescription = if (isPlaying) stopLabel else ""
                }
                .testTag("via_crucis_narrate_button")
                .softShadow(CircleShape, p.shadow, 18.dp, 6.dp)
                .background(p.glassStrong, CircleShape)
                .border(1.dp, Brush.verticalGradient(listOf(p.glassEdgeTop, p.glassEdgeBottom)), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                null,
                tint = p.textPrimary,
                modifier = Modifier.size(30.dp)
            )
        }
        TransportGlyph(Icons.Filled.SkipNext, nextLabel, if (canNext) onNext else null, "via_crucis_next_button")
    }
}

@Composable
private fun TransportGlyph(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: (() -> Unit)?,
    tag: String
) {
    val p = LocalAppDesign.current.palette
    Box(
        Modifier
            .size(48.dp)
            .lumenPress(onClick ?: {}, 0.9f, enabled = onClick != null)
            .semantics { contentDescription = label }
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, null, tint = if (onClick != null) p.textPrimary else p.inkQuiet, modifier = Modifier.size(26.dp))
    }
}

// --------------------------------------------------------------------- chant

@Composable
private fun ChantPage(
    chants: List<GregorianChantItem>,
    selectedChantId: String?,
    playingChantId: String?,
    language: AppLanguage,
    onSelect: (GregorianChantItem) -> Unit,
    onTogglePlayback: (GregorianChantItem) -> Unit
) {
    val design = LocalAppDesign.current
    val dock = appDockInset()
    val hero = rememberFirstAsset("heroes/lumen/chant.jpg", "heroes/lumen/spiritual.jpg")
    val title = language.pick("Canto gregoriano", "Gregorian chant", "Canto gregoriano")
    AppInlineTitle(title)

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = dock + 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "chant_header") {
            AppDetailHeader(
                title = title,
                assetPath = hero,
                meta = if (chants.isEmpty()) null else language.pick(
                    "${chants.size} ${if (chants.size == 1) "canto" else "cantos"}",
                    "${chants.size} ${if (chants.size == 1) "chant" else "chants"}",
                    "${chants.size} ${if (chants.size == 1) "canto" else "cantos"}"
                ),
                imageHeight = 180.dp
            )
        }
        if (chants.isEmpty()) {
            item(key = "chant_empty") {
                AppEmptyState(
                    title = language.pick("Sin cantos", "No chants", "Sem cantos"),
                    body = language.pick(
                        "El repertorio no está disponible.",
                        "The repertoire is not available.",
                        "O repertório não está disponível."
                    ),
                    icon = Icons.Outlined.MusicNote
                )
            }
        } else {
            items(chants, key = { it.id }) { chant ->
                ChantCard(
                    chant = chant,
                    expanded = chant.id == selectedChantId,
                    playing = chant.id == playingChantId,
                    language = language,
                    onSelect = { onSelect(chant) },
                    onTogglePlayback = { onTogglePlayback(chant) },
                    modifier = Modifier.padding(horizontal = design.spacing.gutter)
                )
            }
        }
    }
}

@Composable
private fun ChantCard(
    chant: GregorianChantItem,
    expanded: Boolean,
    playing: Boolean,
    language: AppLanguage,
    onSelect: () -> Unit,
    onTogglePlayback: () -> Unit,
    modifier: Modifier = Modifier
) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    val name = chantDisplayTitle(chant.title)
    val turn = if (expanded) 90f else 0f
    AppGlassSurface(
        modifier = modifier.fillMaxWidth(),
        onClick = onSelect,
        contentPadding = PaddingValues(design.spacing.cardPadding)
    ) {
        Column(
            Modifier.semantics {
                stateDescription = if (expanded) language.pick("Expandida", "Expanded", "Expandida")
                else language.pick("Contraída", "Collapsed", "Recolhida")
            }
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.MusicNote, null, tint = p.textPrimary, modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(name, style = styles.headline, color = p.textPrimary)
                    Spacer(Modifier.height(2.dp))
                    Text(chant.liturgicalSeason.get(language), style = styles.footnote, color = p.textSecondary)
                }
                Spacer(Modifier.width(12.dp))
                AppRoundPlayButton(
                    playing = playing,
                    onClick = onTogglePlayback,
                    contentDescription = if (playing) language.pick("Detener", "Stop", "Parar")
                    else language.pick("Leer letra latina de $name · voz sintética", "Read Latin lyrics of $name · synthetic voice", "Ler letra latina de $name · voz sintética")
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(chant.description.get(language), style = styles.subhead, color = p.textSecondary)
            Spacer(Modifier.height(8.dp))
            Text(
                language.pick("Lectura de la letra latina con voz sintética; no es canto grabado.", "Latin lyrics read by a synthetic voice; this is not recorded singing.", "Leitura da letra latina com voz sintética; não é canto gravado."),
                style = styles.footnote,
                color = p.textSecondary
            )
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    language.pick("Letra y traducción", "Lyrics and translation", "Letra e tradução"),
                    style = styles.footnote.copy(fontWeight = FontWeight.Medium),
                    color = p.textPrimary,
                    modifier = Modifier.weight(1f)
                )
                AppChevron(Modifier.graphicsLayer { rotationZ = turn })
            }
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(tween(design.motion.mediumMillis)) + fadeIn(tween(design.motion.mediumMillis)),
                exit = shrinkVertically(tween(design.motion.fastMillis)) + fadeOut(tween(design.motion.fastMillis))
            ) {
                Column(Modifier.padding(top = 16.dp)) {
                    Text(language.pick("Latín", "Latin", "Latim"), style = styles.eyebrow, color = p.textSecondary)
                    Spacer(Modifier.height(6.dp))
                    Text(chant.latinLyrics, style = styles.reading, color = p.textPrimary)
                    Spacer(Modifier.height(18.dp))
                    Text(language.pick("Traducción", "Translation", "Tradução"), style = styles.eyebrow, color = p.textSecondary)
                    Spacer(Modifier.height(6.dp))
                    Text(chant.translatedLyrics.get(language), style = styles.reading, color = p.textSecondary)
                }
            }
        }
    }
}
