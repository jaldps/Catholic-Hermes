package com.example.ui.screens

import com.example.ui.design.AppMenu
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Church
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.FormatListBulleted
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.audio.LiturgicalTtsManager
import com.example.data.local.SanctaFidesDao
import com.example.data.local.ScriptureStudyProgressEntity
import com.example.ui.components.rememberIoContent
import com.example.ui.components.ContentLoadNotice
import com.example.data.models.AppLanguage
import com.example.data.models.ScriptureCourseTrack
import com.example.data.models.ScriptureLesson
import com.example.data.models.StudyCourseLevel
import com.example.data.repository.CatholicDataRepository
import com.example.data.repository.CatechismLabels
import com.example.data.repository.CatechismStructure
import com.example.data.repository.CatechismStructureCatalog
import com.example.ui.design.AppBackHandler
import com.example.ui.design.AppCard
import com.example.ui.design.AppDetailHeader
import com.example.ui.design.appBottomOrKeyboardPadding
import com.example.ui.design.appContentSurface
import com.example.ui.design.softShadow
import com.example.ui.design.AppChevron
import com.example.ui.design.AppEmptyState
import com.example.ui.design.AppGlassSurface
import com.example.ui.design.AppInlineTitle
import com.example.ui.design.AppKitChip
import com.example.ui.design.AppMenuChip
import com.example.ui.design.AppMenuItem
import com.example.ui.design.AppPrimaryCapsule
import com.example.ui.design.AppProgressBar
import com.example.ui.design.AppProgressRing
import com.example.ui.design.AppSecondaryCapsule
import com.example.ui.design.AppSheet
import com.example.ui.design.GroupPosition
import com.example.ui.design.appScreenInsets
import com.example.ui.design.groupedItem
import com.example.ui.design.lumenGlass
import com.example.ui.design.lumenPress
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles
import com.example.data.persistence.PersonalDataCommands
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private fun AppLanguage.pick(es: String, en: String, pt: String): String = when (this) {
    AppLanguage.ES -> es
    AppLanguage.EN -> en
    AppLanguage.PT -> pt
}

/** Verse ranges are set with an en dash, as the Mass readings are («14–17», not «14-17»). */
internal fun rangeDash(label: String): String = label.replace(Regex("""(\d)-(\d)"""), "$1–$2")

/** Legacy course references contain a mix of Catechism and other documents. */
private fun catechismCourseRange(reference: String): IntRange? {
    val match = Regex("""^(?:CIC|CEC|CCC)\s+(\d{1,4})(?:\s*[-–]\s*(\d{1,4}))?$""", RegexOption.IGNORE_CASE)
        .matchEntire(reference.trim()) ?: return null
    val first = match.groupValues[1].toIntOrNull() ?: return null
    val last = match.groupValues[2].toIntOrNull() ?: first
    return if (first in 1..CatechismStructure.TOTAL_PARAGRAPHS && last in first..CatechismStructure.TOTAL_PARAGRAPHS)
        first..last else null
}

private fun catechismCourseLabel(range: IntRange, language: AppLanguage): String =
    listOfNotNull(
        CatechismLabels.rangeLabel(range, language),
        CatechismStructureCatalog.default.structure.articleTitle(range.first, language)
    ).joinToString(" · ")

private fun trackIcon(track: ScriptureCourseTrack): ImageVector = when (track.iconName) {
    "Church" -> Icons.Outlined.Church
    "AutoStories" -> Icons.Outlined.AutoStories
    else -> Icons.AutoMirrored.Outlined.MenuBook
}

/**
 * The guided scripture course, shown as the study tab of [BibleScreen]: the
 * itineraries as cards, the lessons of the selected one, and one lesson read
 * as a lectio divina. Completion and the reader's own notes live in Room.
 */
@Composable
fun ScriptureStudyScreen(
    repository: CatholicDataRepository,
    dao: SanctaFidesDao,
    ttsManager: LiturgicalTtsManager,
    currentLanguage: AppLanguage,
    modifier: Modifier = Modifier,
    /** The host screen's title and view switcher, set as the first rows. */
    header: LazyListScope.() -> Unit = {},
    onOpenCatechism: ((Int) -> Unit)? = null,
    /** Opens this lesson on arrival (the global search); an unknown id shows the course list. */
    initialLessonId: String? = null,
    /** Back from the lesson opened by [initialLessonId] leaves to the caller instead of the course list. */
    onExitContext: (() -> Unit)? = null,
    /**
     * Opens the Bible reader at a verse a lesson's cross-references lead to; [lessonId] is the lesson to come back
     * to. Without it the lessons offer no cross-references.
     */
    onOpenBible: ((bookId: String, chapter: Int, verse: Int?, lessonId: String) -> Unit)? = null
) {
    val tracks = repository.scriptureStudyTracks
    val linked = initialLessonId?.let { id -> tracks.firstOrNull { t -> t.lessons.any { it.id == id } } }
    var selectedTrackIndex by rememberSaveable { mutableIntStateOf(linked?.let { tracks.indexOf(it) } ?: 0) }
    var activeLessonId by rememberSaveable { mutableStateOf<String?>(initialLessonId?.takeIf { linked != null }) }

    // Topics and paintings are screens of their own; the route survives the trip to the Bible reader and back.
    var tool by rememberSaveable { mutableStateOf(initialLessonId?.takeIf(StudyTool::isTool)) }

    val allProgress by dao.getAllScriptureProgress().collectAsState(initial = emptyList())
    val completedLessonIds = remember(allProgress) {
        allProgress.filter { it.isCompleted }.map { it.lessonId }.toSet()
    }
    val lessonState = rememberSaveableStateHolder()
    val writes by PersonalDataCommands.states.collectAsState()
    val bottom = appScreenInsets().calculateBottomPadding() + 32.dp

    // Opening or leaving a lesson starts with the banner whole (the scaffold's bar follows accumulated scroll).
    val pageDispatcher = remember { androidx.compose.ui.input.nestedscroll.NestedScrollDispatcher() }
    val noScroll = remember { object : androidx.compose.ui.input.nestedscroll.NestedScrollConnection {} }
    LaunchedEffect(activeLessonId, tool) {
        pageDispatcher.dispatchPostScroll(
            consumed = androidx.compose.ui.geometry.Offset(0f, 1_000_000f), available = androidx.compose.ui.geometry.Offset.Zero,
            source = androidx.compose.ui.input.nestedscroll.NestedScrollSource.UserInput
        )
    }
    Box(modifier.fillMaxSize().nestedScroll(noScroll, pageDispatcher).testTag("scripture_study_screen")) {
        if (tracks.isEmpty()) {
            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = bottom)) {
                header()
                item {
                    AppEmptyState(
                        title = currentLanguage.pick("Sin itinerarios", "No study tracks", "Sem itinerários"),
                        body = currentLanguage.pick(
                            "El curso bíblico no está disponible en esta edición.",
                            "The scripture course is not available in this edition.",
                            "O curso bíblico não está disponível nesta edição."
                        ),
                        icon = Icons.AutoMirrored.Outlined.MenuBook
                    )
                }
            }
            return@Box
        }
        val currentTrack = tracks.getOrElse(selectedTrackIndex) { tracks.first() }
        val lesson = activeLessonId?.let { id -> tracks.flatMap { it.lessons }.firstOrNull { it.id == id } }
        val openTool = tool
        if (openTool != null) {
            // Each page keeps its own scroll and choices.
            lessonState.SaveableStateProvider(openTool) {
                StudyToolScreen(openTool, repository, currentLanguage, onRoute = { tool = it }, onOpenBible = onOpenBible)
            }
        } else if (lesson == null) {
            TrackOverviewView(
                repository = repository,
                header = header,
                tracks = tracks,
                track = currentTrack,
                selectedTrackIndex = selectedTrackIndex,
                completedLessonIds = completedLessonIds,
                currentLanguage = currentLanguage,
                bottom = bottom,
                onSelectTrack = { selectedTrackIndex = it },
                onOpenCatechism = onOpenCatechism,
                onOpenTool = { tool = it },
                onSelectLesson = {
                    selectedTrackIndex = tracks.indexOfFirst { track -> track.id == it.trackId }.coerceAtLeast(0)
                    activeLessonId = it.id
                }
            )
        } else {
            val passage = rememberIoContent(listOf(repository, lesson.id, currentLanguage)) { repository.studyScriptureText(lesson, currentLanguage) }
            val isLessonDone = completedLessonIds.contains(lesson.id)
            val currentEntity = allProgress.firstOrNull { it.lessonId == lesson.id }
            AppBackHandler {
                if (onExitContext != null && lesson.id == initialLessonId) onExitContext()
                else {
                    selectedTrackIndex = tracks.indexOfFirst { it.id == lesson.trackId }.coerceAtLeast(0)
                    activeLessonId = null
                }
            }
            lessonState.SaveableStateProvider(lesson.id) {
            LessonDetailView(
                repository = repository,
                onOpenBible = onOpenBible?.let { open -> { bookId: String, chapter: Int, verse: Int? -> open(bookId, chapter, verse, lesson.id) } },
                lesson = lesson,
                passage = passage.data.orEmpty(),
                passageLoading = passage.loading,
                passageFailed = passage.failed,
                onRetryPassage = passage.retry,
                edition = if (lesson.scriptureReferences.isNotEmpty()) repository.studyBibleEdition(currentLanguage) else null,
                scriptureLabel = repository.studyLessonReferenceLabel(lesson, currentLanguage),
                onOpenCatechism = onOpenCatechism,
                nextLesson = tracks.first { it.id == lesson.trackId }.lessons.firstOrNull { it.lessonNumber == lesson.lessonNumber + 1 },
                onNextLesson = { activeLessonId = it.id },
                isCompleted = isLessonDone,
                existingNotes = currentEntity?.personalNotes ?: "",
                ttsManager = ttsManager,
                currentLanguage = currentLanguage,
                saveStatus = writes["study:${lesson.id}"]?.status,
                onToggleComplete = { notes ->
                    PersonalDataCommands.submit("study:${lesson.id}") {
                        dao.setScriptureCompletion(lesson.id, lesson.trackId, notes, !isLessonDone)
                    }
                },
                onSaveNotes = { notes ->
                    PersonalDataCommands.submit("study:${lesson.id}") {
                        dao.saveScriptureNotes(lesson.id, lesson.trackId, notes)
                    }
                }
            )
            }
        }
    }
}

// ------------------------------------------------------------------- overview

@Composable
private fun TrackOverviewView(
    repository: CatholicDataRepository,
    header: LazyListScope.() -> Unit,
    tracks: List<ScriptureCourseTrack>,
    track: ScriptureCourseTrack,
    selectedTrackIndex: Int,
    completedLessonIds: Set<String>,
    currentLanguage: AppLanguage,
    bottom: androidx.compose.ui.unit.Dp,
    onSelectTrack: (Int) -> Unit,
    onOpenCatechism: ((Int) -> Unit)?,
    onOpenTool: (String) -> Unit,
    onSelectLesson: (ScriptureLesson) -> Unit
) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current

    val total = track.lessons.size
    val done = track.lessons.count { completedLessonIds.contains(it.id) }
    val fraction = if (total > 0) done.toFloat() / total.toFloat() else 0f
    val progressSummary = currentLanguage.pick(
        "$done de $total lecciones · ${(fraction * 100).toInt()} % del curso",
        "$done of $total lessons · ${(fraction * 100).toInt()}% of the course",
        "$done de $total lições · ${(fraction * 100).toInt()} % do curso"
    )
    val nextLesson = track.lessons.firstOrNull { !completedLessonIds.contains(it.id) }
    // The one featured card (CATHOLIC1.md §5.3): the course under way, begun and not finished.
    val underWay = tracks.firstOrNull { t -> t.lessons.count { completedLessonIds.contains(it.id) }.let { it > 0 && it < t.lessons.size } }

    val twoUp = com.example.ui.design.appIsLandscapePhone()
    LazyColumn(Modifier.fillMaxSize().padding(bottom = bottom - 32.dp).testTag("study_overview_page"), contentPadding = PaddingValues(bottom = 32.dp)) {
        header()

        // Owner, 30-nov: the courses as one handsome dropdown — the chosen course with its ring,
        // and a menu that lists every course with its own progress.
        val picker: @Composable () -> Unit = {
            CoursePicker(
                tracks = tracks,
                selectedIndex = selectedTrackIndex,
                completedLessonIds = completedLessonIds,
                underWayId = underWay?.id,
                currentLanguage = currentLanguage,
                onSelect = onSelectTrack
            )
        }
        val faithPaths: @Composable () -> Unit = {
            FaithPathsEntry(repository, currentLanguage, onOpenCatechism, onOpenLesson = { id ->
                tracks.asSequence().flatMap { it.lessons.asSequence() }
                    .firstOrNull { it.id == id }?.let(onSelectLesson)
            }, onOpenTool = onOpenTool)
        }
        if (twoUp) {
            // Landscape phone: the course picker and the faith paths side by side instead of two 770 dp stretched cards.
            item(key = "study_tracks") {
                Row(Modifier.fillMaxWidth().padding(end = design.spacing.gutter), verticalAlignment = Alignment.Top) {
                    Box(Modifier.weight(1f)) { picker() }
                    Spacer(Modifier.width(4.dp))
                    Box(Modifier.weight(1f).offset(y = -design.spacing.cardGap)) { faithPaths() }
                }
            }
        } else {
            // Owner, 30-nov: the courses as one handsome dropdown — the chosen course with its ring,
            // and a menu that lists every course with its own progress.
            item(key = "study_tracks") { picker() }
            item(key = "study_faith_paths") { faithPaths() }
        }

        item(key = "study_track_head") {
            // Landscape phone: the description holds to about 70 characters a line.
            Column(Modifier.then(if (com.example.ui.design.appIsLandscapePhone()) Modifier.widthIn(max = 560.dp + design.spacing.gutter * 2) else Modifier)
                .padding(horizontal = design.spacing.gutter).padding(top = 20.dp)) {
                Text(track.description.get(currentLanguage), style = styles.callout, color = p.textSecondary)
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.AutoStories, null, tint = p.textSecondary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        currentLanguage.pick(
                            "Contenido editorial · referencias en cada lección",
                            "Editorial content · references in each lesson",
                            "Conteúdo editorial · referências em cada lição"
                        ),
                        style = styles.footnote, color = p.textSecondary
                    )
                }
                Spacer(Modifier.height(14.dp))
                val level = when (track.level) {
                    StudyCourseLevel.FOUNDATION -> currentLanguage.pick("Fundamentos · sin conocimientos previos", "Foundations · no prior knowledge required", "Fundamentos · sem conhecimentos prévios")
                    StudyCourseLevel.INTERMEDIATE -> currentLanguage.pick("Profundización", "Further study", "Aprofundamento")
                    StudyCourseLevel.UNSPECIFIED -> currentLanguage.pick("Aplicación bíblica y vida cristiana", "Biblical application and Christian life", "Aplicação bíblica e vida cristã")
                }
                Text(listOfNotNull(level, track.estimatedMinutes?.let { currentLanguage.pick("$it min orientativos", "About $it min", "$it min sugeridos") }).joinToString(" · "), style = styles.footnote, color = p.textSecondary)
                if (track.objectives.isNotEmpty()) {
                    Spacer(Modifier.height(16.dp))
                    Text(currentLanguage.pick("Qué aprenderás", "What you will learn", "O que vai aprender"), style = styles.headline, color = p.textPrimary)
                    track.objectives.forEach { objective ->
                        Text("• ${objective.get(currentLanguage)}", style = styles.callout, color = p.textPrimary, modifier = Modifier.padding(top = 8.dp))
                    }
                }
                Spacer(Modifier.height(20.dp))
                AppProgressBar(
                    progress = fraction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics {
                            contentDescription = track.title.get(currentLanguage)
                            stateDescription = progressSummary
                        }
                        .testTag("study_course_progress"),
                    height = 4.dp
                )
                Spacer(Modifier.height(8.dp))
                Text(progressSummary, style = styles.footnote, color = p.textSecondary)
                if (track.lessons.isNotEmpty()) {
                    Spacer(Modifier.height(18.dp))
                    AppPrimaryCapsule(
                        label = when {
                            done == 0 -> currentLanguage.pick("Empezar el itinerario", "Begin the course", "Começar o itinerário")
                            nextLesson != null -> currentLanguage.pick(
                                "Continuar · Lección ${nextLesson.lessonNumber}",
                                "Continue · Lesson ${nextLesson.lessonNumber}",
                                "Continuar · Lição ${nextLesson.lessonNumber}"
                            )
                            else -> currentLanguage.pick("Repasar el itinerario", "Review the course", "Rever o itinerário")
                        },
                        onClick = { onSelectLesson(nextLesson ?: track.lessons.first()) },
                        icon = Icons.Filled.PlayArrow,
                        tag = "study_continue_button"
                    )
                }
                Spacer(Modifier.height(28.dp))
                Text(
                    currentLanguage.pick("Lecciones", "Lessons", "Lições"),
                    style = styles.title3, color = p.textPrimary,
                    modifier = Modifier.padding(bottom = 10.dp).semantics { heading() }
                )
            }
        }

        if (track.lessons.isEmpty()) {
            item {
                AppEmptyState(
                    title = currentLanguage.pick("Sin lecciones", "No lessons", "Sem lições"),
                    body = currentLanguage.pick(
                        "Este itinerario aún no tiene lecciones en la edición incluida.",
                        "This track has no lessons in the bundled edition yet.",
                        "Este itinerário ainda não tem lições na edição incluída."
                    ),
                    icon = Icons.AutoMirrored.Outlined.MenuBook
                )
            }
        } else {
            itemsIndexed(track.lessons, key = { _, l -> "lesson_${l.id}" }) { index, lesson ->
                LessonRow(
                    lesson = lesson,
                    referenceLabel = repository.studyLessonReferenceLabel(lesson, currentLanguage),
                    done = completedLessonIds.contains(lesson.id),
                    position = positionOf(index, track.lessons.size),
                    currentLanguage = currentLanguage,
                    onClick = { onSelectLesson(lesson) }
                )
            }
        }
    }
}

@Composable
private fun CoursePicker(
    tracks: List<ScriptureCourseTrack>,
    selectedIndex: Int,
    completedLessonIds: Set<String>,
    underWayId: String?,
    currentLanguage: AppLanguage,
    onSelect: (Int) -> Unit
) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    val density = androidx.compose.ui.platform.LocalDensity.current
    var open by remember { mutableStateOf(false) }
    var width by remember { mutableStateOf(0) }
    val track = tracks.getOrNull(selectedIndex) ?: tracks.firstOrNull() ?: return
    fun read(t: ScriptureCourseTrack) = t.lessons.count { completedLessonIds.contains(it.id) }
    fun fraction(t: ScriptureCourseTrack) = read(t).toFloat() / t.lessons.size.coerceAtLeast(1)
    fun progressLine(t: ScriptureCourseTrack) =
        (if (t.id == underWayId) currentLanguage.pick("En curso · ", "In progress · ", "Em curso · ") else "") +
            currentLanguage.pick("${read(t)} de ${t.lessons.size} lecciones", "${read(t)} of ${t.lessons.size} lessons", "${read(t)} de ${t.lessons.size} lições")
    val featured = track.id == underWayId
    val shape = RoundedCornerShape(24.dp)
    val title = track.title.get(currentLanguage)
    Box(Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter)) {
        Row(
            Modifier
                .fillMaxWidth()
                .onSizeChanged { width = it.width }
                .lumenPress({ open = true }, 0.98f, Role.DropdownList, shape = shape)
                .softShadow(shape, p.shadow, blur = 16.dp, offsetY = 4.dp)
                .appContentSurface(shape, featured)
                .semantics {
                    contentDescription = currentLanguage.pick("Curso: $title. ", "Course: $title. ", "Curso: $title. ") + progressLine(track)
                    stateDescription = currentLanguage.pick("${tracks.size} cursos", "${tracks.size} courses", "${tracks.size} cursos")
                }
                .testTag("study_track_picker")
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppProgressRing(progress = fraction(track), size = 52.dp, stroke = 4.dp) {
                Icon(trackIcon(track), null, tint = if (featured) p.accent else p.textPrimary, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(currentLanguage.pick("Curso", "Course", "Curso"), style = styles.caption, color = p.textSecondary)
                Text(title, style = styles.headline, color = p.textPrimary, maxLines = 2)
                Spacer(Modifier.height(2.dp))
                Text(progressLine(track), style = styles.footnote, color = p.textSecondary)
            }
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Outlined.KeyboardArrowDown, null, tint = p.textSecondary, modifier = Modifier.size(24.dp))
        }
        AppMenu(
            expanded = open,
            onDismiss = { open = false },
            modifier = Modifier.width(with(density) { width.toDp() }),
            items = tracks.mapIndexed { index, t ->
                val chosen = index == selectedIndex
                AppMenuItem(
                    label = t.title.get(currentLanguage),
                    icon = Icons.Outlined.Check.takeIf { chosen },
                    selected = chosen,
                    tag = "track_row_${t.id}",
                    supporting = progressLine(t),
                    leading = {
                        AppProgressRing(progress = fraction(t), size = 36.dp, stroke = 3.dp) {
                            Icon(trackIcon(t), null, tint = if (t.id == underWayId) p.accent else p.textPrimary, modifier = Modifier.size(16.dp))
                        }
                    }
                ) { onSelect(index) }
            }
        )
    }
}

/** A lesson as a step: its number in a glass circle, a check once it is done. */
@Composable
private fun LessonRow(
    lesson: ScriptureLesson,
    referenceLabel: String,
    done: Boolean,
    position: GroupPosition,
    currentLanguage: AppLanguage,
    onClick: () -> Unit
) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    Column(
        Modifier.groupedItem(position)
            .semantics { if (done) stateDescription = currentLanguage.pick("Hecha", "Done", "Feita") }
            .testTag("lesson_row_${lesson.id}")
    ) {
        Row(
            Modifier.fillMaxWidth().lumenPress(onClick, 0.99f).heightIn(min = 64.dp).padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(32.dp).then(
                    if (done) Modifier.clip(CircleShape).background(p.success)
                    else Modifier.clip(CircleShape).background(p.sunken)
                ),
                contentAlignment = Alignment.Center
            ) {
                if (done) Icon(Icons.Filled.Check, null, tint = androidx.compose.ui.graphics.Color.White, modifier = Modifier.size(18.dp))
                else Text("${lesson.lessonNumber}", style = styles.subhead.copy(fontWeight = FontWeight.Medium), color = p.textPrimary)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(lesson.title.get(currentLanguage), style = styles.body, color = p.textPrimary)
                Spacer(Modifier.height(2.dp))
                Text(rangeDash(referenceLabel), style = styles.footnote, color = p.textSecondary)
            }
            Spacer(Modifier.width(10.dp))
            AppChevron()
        }
        if (position == GroupPosition.First || position == GroupPosition.Middle) {
            Box(Modifier.fillMaxWidth().padding(start = 62.dp).height(0.5.dp).background(p.separator))
        }
    }
}

// --------------------------------------------------------------------- lesson

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LessonDetailView(
    repository: CatholicDataRepository,
    onOpenBible: ((bookId: String, chapter: Int, verse: Int?) -> Unit)?,
    lesson: ScriptureLesson,
    passage: String,
    passageLoading: Boolean,
    passageFailed: Boolean,
    onRetryPassage: () -> Unit,
    edition: String?,
    scriptureLabel: String,
    onOpenCatechism: ((Int) -> Unit)?,
    nextLesson: ScriptureLesson?,
    onNextLesson: (ScriptureLesson) -> Unit,
    isCompleted: Boolean,
    existingNotes: String,
    saveStatus: PersonalDataCommands.Status?,
    ttsManager: LiturgicalTtsManager,
    currentLanguage: AppLanguage,
    onToggleComplete: (notes: String) -> Unit,
    onSaveNotes: (notes: String) -> Unit
) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    val insets = appScreenInsets()
    var notesText by rememberSaveable(lesson.id) { mutableStateOf(existingNotes) }
    var notesEdited by rememberSaveable(lesson.id) { mutableStateOf(false) }
    LaunchedEffect(existingNotes) { if (!notesEdited) notesText = existingNotes }
    var savedFlash by remember(lesson.id) { mutableIntStateOf(0) }
    // The citation whose cross-references are open, by position in the lesson's list.
    var xrefIndex by rememberSaveable(lesson.id) { mutableStateOf<Int?>(null) }
    val activeEdition by repository.activeBibleEditionId.collectAsState()
    val xrefEdition = repository.resolvedEditionId(activeEdition, currentLanguage)
    val speaking by ttsManager.currentlySpeaking.collectAsState()
    val playing by ttsManager.isPlaying.collectAsState()
    val readingPassage = playing && speaking == passage
    // Leaving the lesson ends its narration (and notification).
    DisposableEffect(lesson.id) { onDispose { ttsManager.leaveScreen() } }
    // Landscape phone: headings, the passage card and the header share one start edge (the gutter).
    val inset = if (com.example.ui.design.appIsLandscapePhone()) design.spacing.gutter else design.spacing.gutter + 4.dp
    val listState = rememberSaveable(lesson.id, saver = LazyListState.Saver) { LazyListState() }
    val sectionScope = rememberCoroutineScope()
    val sourceIndex = 2 + (if (lesson.historicalContext != null) 1 else 0) + lesson.teachingSections.size
    val reviewIndex = sourceIndex + 1
    val prayerIndex = reviewIndex + lesson.reviewQuestions.size

    AppInlineTitle(lesson.title.get(currentLanguage))
    LaunchedEffect(savedFlash) { if (savedFlash > 0) { delay(1600); savedFlash = 0 } }

    LazyColumn(
        Modifier.fillMaxSize().appBottomOrKeyboardPadding(insets.calculateBottomPadding()).landscapeTopFade(active = listState.canScrollBackward).testTag("study_lesson_page"),
        state = listState,
        contentPadding = PaddingValues(top = 0.dp, bottom = 40.dp)
    ) {
        item(key = "lesson_head") {
            val lessonEyebrow = currentLanguage.pick("Lección ${lesson.lessonNumber}", "Lesson ${lesson.lessonNumber}", "Lição ${lesson.lessonNumber}")
            // The common detail header: portrait under the banner, a phone on its side as eyebrow over title2.
            AppDetailHeader(title = lesson.title.get(currentLanguage), eyebrow = lessonEyebrow, titleTag = "study_lesson_title")
            val phoneLesson = com.example.ui.design.appIsLandscapePhone()
            val toggleButton: @Composable () -> Unit = {
            // Done / not done, one tap either way.
            Row(
                Modifier
                    .heightIn(min = 48.dp)
                    .lumenPress({ onToggleComplete(notesText) }, 0.96f)
                    .then(
                        if (isCompleted) Modifier.clip(RoundedCornerShape(percent = 50)).background(p.success)
                        else Modifier.border(1.5.dp, p.brand, RoundedCornerShape(percent = 50))
                    )
                    .semantics { stateDescription = if (isCompleted) currentLanguage.pick("Completada", "Completed", "Concluída") else "" }
                    .testTag("toggle_lesson_complete_button")
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Filled.Check, null,
                    tint = if (isCompleted) androidx.compose.ui.graphics.Color.White else p.textSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    if (isCompleted) currentLanguage.pick("Completada", "Completed", "Concluída")
                    else currentLanguage.pick("Marcar como hecha", "Mark as done", "Marcar como feita"),
                    style = styles.subhead.copy(fontWeight = FontWeight.Medium),
                    color = if (isCompleted) androidx.compose.ui.graphics.Color.White else p.textPrimary
                )
            }
            }
            val refText = rangeDash(scriptureLabel)
            val minutesText = lesson.estimatedMinutes?.let { minutes ->
                currentLanguage.pick("Unos $minutes minutos, a tu ritmo", "About $minutes minutes, at your pace", "Cerca de $minutes minutos, no seu ritmo")
            }
            val minutesShort = lesson.estimatedMinutes?.let { minutes ->
                currentLanguage.pick("Unos $minutes minutos", "About $minutes minutes", "Cerca de $minutes minutos").replace(' ', '\u00A0')
            }
            Column(Modifier.padding(horizontal = inset).padding(top = 4.dp)) {
                if (!phoneLesson) {
                    Column { toggleButton() }
                    Spacer(Modifier.height(12.dp))
                    Text(refText, style = styles.subhead, color = p.textSecondary)
                    minutesText?.let { Text(it, style = styles.footnote, color = p.textSecondary, modifier = Modifier.padding(top = 8.dp)) }
                    Spacer(Modifier.height(16.dp))
                }
                val lessonLinks = listOfNotNull(
                    Triple("lesson_jump_read", currentLanguage.pick("Leer", "Read", "Ler"), 1) to Icons.AutoMirrored.Outlined.MenuBook,
                    Triple("lesson_jump_understand", currentLanguage.pick("Comprender", "Understand", "Compreender"), if (lesson.historicalContext != null || lesson.teachingSections.isNotEmpty()) 2 else sourceIndex) to Icons.Outlined.Lightbulb,
                    Triple("lesson_jump_sources", currentLanguage.pick("Fuentes", "Sources", "Fontes"), sourceIndex) to Icons.Outlined.AutoStories,
                    if (lesson.reviewQuestions.isNotEmpty()) Triple("lesson_jump_review", currentLanguage.pick("Repasar", "Review", "Rever"), reviewIndex) to Icons.Outlined.Quiz else null,
                    Triple("lesson_jump_pray", currentLanguage.pick("Orar", "Pray", "Rezar"), prayerIndex) to Icons.Outlined.VolunteerActivism,
                    Triple("lesson_jump_notes", currentLanguage.pick("Mis notas", "My notes", "Minhas notas"), prayerIndex + 1) to Icons.Outlined.EditNote
                )
                val contentsChip: @Composable () -> Unit = {
                AppMenuChip(
                        label = currentLanguage.pick("Contenido de la lección", "Lesson contents", "Conteúdo da lição"),
                        icon = Icons.Outlined.FormatListBulleted,
                        tag = "lesson_section_picker",
                        items = lessonLinks.mapIndexed { n, (link, icon) ->
                            val (tag, label, index) = link
                            AppMenuItem(
                                label = "${n + 1} · $label",
                                icon = icon,
                                tag = tag,
                                onClick = { sectionScope.launch { listState.animateScrollToItem(index) } }
                            )
                        }
                    )
                }
                if (phoneLesson) {
                    // Landscape phone: reference and duration on one line, the contents pill beside it, the done toggle trailing.
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(refText, style = styles.subhead, color = p.textSecondary)
                            minutesShort?.let { Text(it, style = styles.subhead, color = p.textSecondary) }
                        }
                        Spacer(Modifier.width(12.dp))
                        contentsChip()
                        Spacer(Modifier.width(12.dp))
                        toggleButton()
                    }
                } else contentsChip()
            }
        }

        // Step 1: the passage, read and heard.
        item(key = "lesson_lectio") {
            LessonSection(
                eyebrow = currentLanguage.pick("Paso 1 · Lectio", "Step 1 · Lectio", "Passo 1 · Lectio"),
                title = currentLanguage.pick("Lectura de la Escritura", "Reading of Scripture", "Leitura da Escritura"),
                sheet = true
            ) {
                edition?.let { Text(it, style = styles.footnote, color = p.textSecondary, modifier = Modifier.padding(bottom = 12.dp)) }
                if (passageLoading || passageFailed) ContentLoadNotice(currentLanguage, passageFailed, onRetryPassage)
                else Text(
                    passage.ifBlank { currentLanguage.pick("El pasaje no está disponible aquí; consulta la referencia en la Biblia incluida.", "The passage is unavailable here; consult the reference in the included Bible.", "A passagem não está disponível aqui; consulte a referência na Bíblia incluída.") }, style = styles.reading, color = p.textPrimary
                )
                Spacer(Modifier.height(16.dp))
                if (passage.isNotBlank()) AppSecondaryCapsule(
                    label = if (readingPassage) currentLanguage.pick("Detener", "Stop", "Parar")
                    else currentLanguage.pick("Escuchar", "Listen", "Ouvir"),
                    onClick = { if (readingPassage) ttsManager.stop() else ttsManager.speakSingle(passage, title = lesson.title.get(currentLanguage)) },
                    icon = if (readingPassage) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                    tag = "lesson_listen_button"
                )
                // Where each cited passage leads, in the Bible the reader has chosen. Never alters the text above.
                if (onOpenBible != null && lesson.scriptureReferences.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        lesson.scriptureReferences.forEachIndexed { index, raw ->
                            CrossReferenceAction(
                                label = repository.studyScriptureLabel(raw, currentLanguage, xrefEdition),
                                currentLanguage = currentLanguage,
                                tag = "lesson_xref_${lesson.id}_$index",
                                onClick = { xrefIndex = index }
                            )
                        }
                    }
                }
            }
        }

        lesson.historicalContext?.let { context ->
            item(key = "lesson_historical_context") {
                LessonSection(currentLanguage.pick("Comprender", "Understand", "Compreender"), currentLanguage.pick("Contexto del pasaje", "Context of the passage", "Contexto da passagem")) {
                    Text(context.get(currentLanguage), style = styles.callout, color = p.textPrimary)
                }
            }
        }
        itemsIndexed(lesson.teachingSections, key = { index, _ -> "teaching_$index" }) { index, section ->
            LessonSection(currentLanguage.pick("Profundizar · ${index + 1}", "Explore · ${index + 1}", "Aprofundar · ${index + 1}"), section.title.get(currentLanguage), sheet = true) {
                Text(section.body.get(currentLanguage), style = styles.reading, color = p.textPrimary, modifier = Modifier.testTag("study_teaching_$index"))
            }
        }

        item(key = "lesson_magisterium") {
            LessonSection(
                eyebrow = currentLanguage.pick("Contexto", "Context", "Contexto"),
                title = currentLanguage.pick(
                    "Comentario editorial y referencias",
                    "Editorial commentary and references",
                    "Comentário editorial e referências"
                )
            ) {
                if (lesson.catechismRefs.isNotEmpty()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        lesson.catechismRefs.forEach { ref ->
                            val range = catechismCourseRange(ref)
                            if (range != null && onOpenCatechism != null) {
                                AppSecondaryCapsule(
                                    label = catechismCourseLabel(range, currentLanguage),
                                    onClick = { onOpenCatechism(range.first) },
                                    tag = "study_catechism_ref_${range.first}"
                                )
                            } else {
                                Box(
                                    Modifier.background(p.sunken, RoundedCornerShape(percent = 50))
                                        .padding(horizontal = 12.dp, vertical = 5.dp)
                                ) { Text(currentLanguage.catechismReference(ref), style = styles.caption, color = p.textPrimary) }
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                }
                Text(
                    lesson.vaticanContext.get(currentLanguage), style = styles.callout, color = p.textPrimary,
                    modifier = Modifier.widthIn(max = design.spacing.readingMaxWidth)
                )
                lesson.sourceReferences.forEach { source ->
                    Spacer(Modifier.height(12.dp))
                    if (source.catechismStart != null && onOpenCatechism != null) {
                        AppSecondaryCapsule(
                            label = catechismCourseLabel(
                                source.catechismStart..(source.catechismEnd ?: source.catechismStart), currentLanguage
                            ),
                            onClick = { onOpenCatechism(source.catechismStart) },
                            tag = "study_source_${source.id}"
                        )
                    } else if (source.url != null && source.url.get(currentLanguage).startsWith("https://")) {
                        // Other documents: the official page opens outside the app, which the arrow signals.
                        val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current
                        AppSecondaryCapsule(
                            label = source.title.get(currentLanguage) + " \u2197",
                            onClick = { runCatching { uriHandler.openUri(source.url.get(currentLanguage)) } },
                            tag = "study_source_${source.id}"
                        )
                    } else Text(source.title.get(currentLanguage), style = styles.footnote, color = p.textSecondary)
                }
            }
        }

        itemsIndexed(lesson.reviewQuestions, key = { index, _ -> "review_$index" }) { index, question ->
            var revealed by rememberSaveable(lesson.id, index) { mutableStateOf(false) }
            LessonSection(currentLanguage.pick("Comprueba tu comprensión · ${index + 1}", "Check your understanding · ${index + 1}", "Confira sua compreensão · ${index + 1}"), question.prompt.get(currentLanguage)) {
                AppSecondaryCapsule(
                    label = if (revealed) currentLanguage.pick("Ocultar explicación", "Hide explanation", "Ocultar explicação") else currentLanguage.pick("Ver explicación", "Show explanation", "Ver explicação"),
                    onClick = { revealed = !revealed }, tag = "study_review_$index"
                )
                if (revealed) Text(question.answer.get(currentLanguage), style = styles.callout, color = p.textPrimary, modifier = Modifier.padding(top = 14.dp).testTag("study_review_answer_$index"))
            }
        }

        item(key = "lesson_guide") {
            LessonSection(
                eyebrow = currentLanguage.pick("Oración", "Prayer", "Oração"),
                title = currentLanguage.pick("Guía de lectio divina", "Guide to lectio divina", "Guia de lectio divina")
            ) {}
            AppGlassSurface(
                Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter),
                contentPadding = PaddingValues(vertical = 6.dp)
            ) {
                Column {
                    val steps = listOf(
                        Triple("Lectio", currentLanguage.pick("¿Qué dice el texto sagrado?", "What does the sacred text say?", "O que diz o texto sagrado?"), lesson.lectioStep),
                        Triple("Meditatio", currentLanguage.pick("¿Qué me dice Dios hoy a mí a través de este pasaje?", "What is God saying to me today through this passage?", "O que Deus me diz hoje através desta passagem?"), lesson.meditatioStep),
                        Triple("Oratio", currentLanguage.pick("¿Qué le respondo a Dios en mi corazón?", "What do I answer God in my heart?", "O que respondo a Deus no meu coração?"), lesson.oratioStep),
                        Triple("Contemplatio", currentLanguage.pick("Permanecer ante Dios en silencio", "Remain quietly before God", "Permanecer diante de Deus em silêncio"), if (lesson.actionStep != null) lesson.contemplatioStep else com.example.data.models.LocalizedText("Quédate un momento en silencio ante Dios, sin exigirte una emoción o una idea nueva.", "Remain quietly before God for a moment, without demanding a feeling or new idea.", "Fique um momento em silêncio diante de Deus, sem exigir uma emoção ou ideia nova.")),
                        Triple("Actio", currentLanguage.pick("Una respuesta concreta", "A practical response", "Uma resposta concreta"), lesson.actionStep ?: lesson.contemplatioStep)
                    )
                    steps.forEachIndexed { i, (name, question, content) ->
                        LectioStep(number = i + 1, name = name, question = question, content = content.get(currentLanguage))
                        if (i < steps.lastIndex) {
                            Box(Modifier.fillMaxWidth().padding(start = 64.dp).height(0.5.dp).background(p.separator))
                        }
                    }
                }
            }
        }

        item(key = "lesson_notes") {
            LessonSection(
                eyebrow = currentLanguage.pick("Fruto", "Fruit", "Fruto"),
                title = currentLanguage.pick("Mis notas y frutos espirituales", "My notes & spiritual fruits", "Minhas notas e frutos espirituais")
            ) {
                Text(
                    currentLanguage.pick(
                        "Escribe una breve resolución o lo que Dios te ha inspirado en esta lección.",
                        "Write a short resolution, or whatever God has inspired in you in this lesson.",
                        "Escreva uma breve resolução ou o que Deus lhe inspirou nesta lição."
                    ),
                    style = styles.footnote, color = p.textSecondary
                )
                Spacer(Modifier.height(12.dp))
                com.example.ui.components.SaveFailureNotice("study:${lesson.id}",currentLanguage)
                NotesField(
                    value = notesText,
                    onValueChange = { notesText = it; notesEdited = true; onSaveNotes(it) },
                    placeholder = currentLanguage.pick("Mi resolución de hoy…", "My resolution for today…", "A minha resolução de hoje…"),
                    modifier = Modifier.testTag("lesson_notes_field")
                )
                Text(
                    when (saveStatus) {
                        PersonalDataCommands.Status.SAVING -> currentLanguage.pick("Guardando notas…", "Saving notes…", "Guardando notas…")
                        PersonalDataCommands.Status.ERROR -> currentLanguage.pick("No se pudieron guardar. Pulsa Guardar para reintentar.", "Could not save. Tap Save to retry.", "Não foi possível guardar. Toque em Guardar para tentar novamente.")
                        else -> currentLanguage.pick("Tus notas se guardan automáticamente.", "Your notes save automatically.", "Suas notas são guardadas automaticamente.")
                    },
                    style = styles.footnote, color = p.textSecondary,
                    modifier = Modifier.padding(top = 8.dp).testTag("study_notes_save_status")
                )
                Spacer(Modifier.height(16.dp))
                AppPrimaryCapsule(
                    label = if (isCompleted) currentLanguage.pick("Guardar cambios", "Save changes", "Guardar alterações")
                    else currentLanguage.pick("Guardar y completar lección", "Save & complete lesson", "Guardar e concluir a lição"),
                    onClick = {
                        if (isCompleted) onSaveNotes(notesText) else onToggleComplete(notesText)
                        savedFlash++
                    },
                    tag = "save_lesson_button"
                )
                AnimatedVisibility(savedFlash > 0 && saveStatus == PersonalDataCommands.Status.SAVED, enter = fadeIn(), exit = fadeOut()) {
                    Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Check, null, tint = p.success, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(currentLanguage.pick("Guardado", "Saved", "Guardado"), style = styles.footnote, color = p.textSecondary)
                    }
                }
                nextLesson?.let { next ->
                    Spacer(Modifier.height(20.dp))
                    AppSecondaryCapsule(
                        label = currentLanguage.pick("Guardar notas y seguir · ${next.lessonNumber}", "Save notes and continue · ${next.lessonNumber}", "Guardar notas e continuar · ${next.lessonNumber}"),
                        onClick = { onSaveNotes(notesText); onNextLesson(next) }, tag = "study_next_lesson"
                    )
                }
            }
        }
    }

    val xrefRaw = xrefIndex?.let { lesson.scriptureReferences.getOrNull(it) }
    if (xrefRaw != null && onOpenBible != null) {
        AppSheet(onDismiss = { xrefIndex = null }, tag = "lesson_xref_sheet") {
            PassageCrossReferences(repository, xrefRaw, currentLanguage) { target ->
                xrefIndex = null
                onOpenBible(target.bookId, target.chapter, target.verse)
            }
        }
    }
}

/** A section of the lesson: a quiet eyebrow, a heading, then its content. */
@Composable
private fun LessonSection(eyebrow: String, title: String, sheet: Boolean = false, content: @Composable () -> Unit) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    Column(Modifier.fillMaxWidth().padding(top = 36.dp, bottom = 12.dp)) {
        val edge = if (com.example.ui.design.appIsLandscapePhone()) design.spacing.gutter else design.spacing.gutter + 4.dp
        Column(Modifier.padding(horizontal = edge)) {
            Text(eyebrow, style = styles.footnote, color = p.textSecondary)
            Spacer(Modifier.height(2.dp))
            Text(title, style = styles.title3, color = p.textPrimary, modifier = Modifier.semantics { heading() })
        }
        Spacer(Modifier.height(14.dp))
        if (sheet) {
            // Scripture and teaching on the opaque reading sheet, held to the reading measure (§3).
            val width = readingSheetWidth()
            Box(Modifier.fillMaxWidth(), contentAlignment = if (com.example.ui.design.appIsLandscapePhone()) Alignment.TopStart else Alignment.TopCenter) {
                AppCard(Modifier.widthIn(max = width).padding(horizontal = design.spacing.gutter)) { content() }
            }
        } else Column(Modifier.padding(horizontal = edge)) { content() }
    }
}

/** One of the four movements: its number, its Latin name, its question, its guidance. */
@Composable
private fun LectioStep(number: Int, name: String, question: String, content: String) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp)) {
        Box(
            Modifier.size(30.dp).background(p.sunken, CircleShape),
            contentAlignment = Alignment.Center
        ) { Text("$number", style = styles.subhead.copy(fontWeight = FontWeight.Medium), color = p.textPrimary) }
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(name, style = styles.headline, color = p.textPrimary)
            Spacer(Modifier.height(4.dp))
            Text(question, style = styles.callout.copy(fontStyle = FontStyle.Italic), color = p.textPrimary)
            Spacer(Modifier.height(6.dp))
            Text(content, style = styles.subhead, color = p.textSecondary)
        }
    }
}

/** The reader's own page: a glass field of several lines. */
@Composable
private fun NotesField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    val shape = RoundedCornerShape(20.dp)
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        textStyle = styles.body.copy(color = p.textPrimary),
        minLines = 4,
        cursorBrush = SolidColor(p.textPrimary),
        decorationBox = { inner ->
            Box(
                Modifier.fillMaxWidth().background(p.sunken, shape).padding(horizontal = 18.dp, vertical = 14.dp)
            ) {
                if (value.isEmpty()) Text(placeholder, style = styles.body, color = p.textSecondary)
                inner()
            }
        }
    )
}
