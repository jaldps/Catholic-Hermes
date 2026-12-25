package com.example.ui.screens

import com.example.ui.AppDestination
import com.example.data.liturgy.LiturgicalServiceGuidance
import com.example.data.news.hasMassVariants
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.view.accessibility.AccessibilityManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import com.example.ui.design.appIsLandscapePhone
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowBackIos
import androidx.compose.material.icons.automirrored.outlined.ArrowForwardIos
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.sp
import com.example.data.diagnostics.NarrationTrace
import com.example.data.audio.LiturgicalTtsManager
import com.example.data.liturgy.LiturgicalCalendar
import com.example.data.local.SanctaFidesDao
import com.example.ui.components.rememberIoContent
import com.example.ui.components.ContentLoadNotice
import com.example.data.bookmarks.ReadingReference
import com.example.data.models.AppLanguage
import com.example.data.models.BibleBook
import com.example.data.models.BibleVerse
import com.example.data.models.BibleVersionInfo
import com.example.data.models.DailyMassReading
import com.example.data.models.Testament
import com.example.data.news.ReadingsResult
import com.example.data.news.MassReadingOrigin
import com.example.data.news.SourcedMassSection
import com.example.data.liturgy.PlatenseVersification
import com.example.data.news.massBibleLocation
import com.example.data.news.otherFirstReading
import com.example.data.news.usesModernSpanishEdition
import com.example.data.news.MassReadingPreference
import com.example.data.news.MassReadingsProvider
import com.example.data.news.differentMassGospels
import com.example.data.news.MassSection
import com.example.data.news.VaticanGospelFetcher
import com.example.data.news.hasCoreMassReadings
import com.example.data.news.isFor
import com.example.data.news.MassSelectionKey
import com.example.data.news.MassEvidence
import com.example.data.news.MassGospelStore
import com.example.data.news.massGospelIndex
import com.example.data.prefs.ReadingPosition
import com.example.data.repository.BibleData
import com.example.data.repository.BibleEdition
import com.example.data.repository.BibleEditionCatalog
import com.example.data.repository.CatholicDataRepository
import com.example.data.xref.VerseRef
import com.example.ui.design.AppPrimaryCapsule
import com.example.ui.design.AppBackHandler
import com.example.ui.design.AppEdgeToEdge
import com.example.ui.design.AppEmptyState
import com.example.R
import com.example.ui.design.AppGlassIconButton
import com.example.ui.design.AppGlassSurface
import com.example.ui.design.AppGroupedRow
import com.example.ui.design.AppHideTabBar
import com.example.ui.design.AppInlineTitle
import com.example.ui.design.AppDetailHeader
import com.example.ui.design.AppLargeTitleHeader
import com.example.ui.design.AppCard
import com.example.ui.design.AppIcons
import com.example.ui.design.AppIconSlot
import com.example.ui.design.LocalPreferencesStore
import com.example.ui.design.AppTextButton
import com.example.ui.design.AppListGroup
import com.example.ui.design.AppListRow
import com.example.ui.design.AppMenuChip
import com.example.ui.design.AppMenuItem
import com.example.ui.design.AppProgressBar
import com.example.ui.design.AppProgressRing
import com.example.ui.design.AppSearchBar
import com.example.ui.design.AppSecondaryCapsule
import com.example.ui.design.AppSeasonDot
import com.example.ui.design.AppSegmentedTabs
import com.example.ui.design.AppSheet
import com.example.ui.design.AppKitChip
import com.example.ui.design.GroupPosition
import com.example.ui.design.appDockInset
import com.example.ui.design.appPreparingRing
import com.example.ui.components.preparingVoiceState
import com.example.ui.design.appScreenInsets
import com.example.ui.design.groupedItem
import com.example.ui.design.lumenGlass
import com.example.ui.design.lumenLiturgicalColor
import com.example.ui.design.lumenPress
import com.example.ui.design.rememberAssetBitmap
import com.example.ui.design.rememberFirstAsset
import com.example.ui.design.rememberHeroMeta
import com.example.ui.design.softShadow
import com.example.ui.design.appContentSurface
import com.example.ui.design.AppChevron
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles
import com.example.ui.theme.ReaderFontChoice
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private fun AppLanguage.pick(es: String, en: String, pt: String): String = when (this) {
    AppLanguage.ES -> es
    AppLanguage.EN -> en
    AppLanguage.PT -> pt
}

/** Reader type size: the bounds and step the two size buttons move between. */
private const val MinFontScale = 0.85f
private const val MaxFontScale = 1.45f
private const val FontScaleStep = 0.15f

/** Verse search only runs once the query is long enough to mean something. */
private const val MinSearchLength = 3

/** Leer's own pages beyond its three segments (0 Bible · 1 Mass · 2 versions · 3 study). */
private const val LeerPlansTab = 4
private const val LeerCatechismTab = 5

/** The tab root's title and segmented control, the first rows of every list. */
internal const val BibleHeaderItems = 2

/** Keys of the daily missal's rows; the list paints them and the jump chips find the readings by them. */
internal const val MissalGuidanceKey = "liturgical_service_guidance"
internal const val MissalCardKey = "mass_card"
internal const val MissalLessonListKey = "missal_lesson_list"
internal const val MissalExtrasKey = "mass_card_extras"
internal fun missalLessonKey(index: Int) = "lesson_$index"

/**
 * The rows the daily missal paints before its first reading, after the screen's own header, in order.
 * Pane 0 is the whole page (portrait, tablet), 1 the landscape phone's celebration column, 2 its reading.
 */
internal fun missalLeadingKeys(pane: Int, hasGuidance: Boolean, showsLessonList: Boolean): List<String> = buildList {
    if (pane == 2) return@buildList
    if (hasGuidance) add(MissalGuidanceKey)
    add(MissalCardKey)
    if (pane == 1 && showsLessonList) add(MissalLessonListKey)
    add(MissalExtrasKey)
}

/** Index of `lesson_0` in the whole-page list: the header rows, then every leading row of [missalLeadingKeys]. */
internal fun missalLessonsStart(headerItems: Int, hasGuidance: Boolean): Int =
    headerItems + missalLeadingKeys(pane = 0, hasGuidance = hasGuidance, showsLessonList = false).size

/** Text inset of the reading column; a little wider than the 20dp gutter, as a book's margin. */
private val ReadingInset = 24.dp

/**
 * Landscape phone: scrolling content softens over 16 dp as it reaches the status strip, instead of
 * leaving half a line cut hard under it. Portrait and tablet are untouched.
 */
@Composable
internal fun Modifier.landscapeTopFade(fromScreenTop: Boolean = true, active: Boolean = true, fadeLength: Dp = 16.dp): Modifier {
    if (!appIsLandscapePhone() || !active) return this
    val density = LocalDensity.current
    val start = if (fromScreenTop) with(density) { appScreenInsets().calculateTopPadding().toPx() } else 0f
    val fade = with(density) { fadeLength.toPx() }
    return this
        .graphicsLayer { compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen }
        .drawWithContent {
            drawContent()
            drawRect(
                androidx.compose.ui.graphics.Brush.verticalGradient(
                    0f to Color.Transparent, (if (fadeLength > 16.dp) 0.4f else 0f) to Color.Transparent, 1f to Color.Black, startY = start, endY = start + fade
                ),
                size = androidx.compose.ui.geometry.Size(size.width, start + fade),
                blendMode = androidx.compose.ui.graphics.BlendMode.DstIn
            )
        }
}

/** Inner margin of the opaque reading sheet. */
internal val SheetInset = 20.dp

/**
 * The full width of a reading sheet in the gutter: its text column held to the 60–75 character
 * measure of the reading face (CATHOLIC1.md §3), never a fixed 640 dp. On a phone the screen is
 * narrower than the measure and the sheet simply fills the gutter.
 */
@Composable
internal fun readingSheetWidth(): Dp =
    com.example.ui.design.appReadingMeasure() + SheetInset * 2 + LocalAppDesign.current.spacing.gutter * 2

/** Spanish and Portuguese cite 3,16; English 3:16. */
internal fun citationOf(bookName: String, chapter: Int, verse: Int, language: AppLanguage): String =
    "$bookName $chapter${if (language == AppLanguage.EN) ":" else ","}$verse"

/** A book's name without its parenthetical alias ("Sirácida (Eclesiástico)" → "Sirácida"). */
private fun BibleBook.shortName(language: AppLanguage): String =
    name.get(language).substringBefore(" (").trim()

// ------------------------------------------------------------ reader settings

/**
 * The reader's own text settings: size on top of the app's text scale, the
 * reading face and the line spacing. Persisted on the device, so the Bible,
 * the Mass readings and the study passages always open the way they were left.
 */
internal data class ReaderSettings(
    val scale: Float = 1f,
    val font: ReaderFontChoice = ReaderFontChoice.FOLLOW_APP,
    /** 0 compact · 1 normal · 2 airy. */
    val spacing: Int = 1
) {
    val lineFactor: Float get() = when (spacing) { 0 -> 0.92f; 2 -> 1.14f; else -> 1f }
}

/** Device-local store for [ReaderSettings] and the exact verse the reader stopped at. */
private object BibleReaderStore {
    private const val FILE = "bible_reader"

    fun load(context: Context): ReaderSettings = runCatching {
        val p = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
        ReaderSettings(
            scale = p.getFloat("scale", 1f).coerceIn(MinFontScale, MaxFontScale),
            font = runCatching { ReaderFontChoice.valueOf(p.getString("font", null) ?: "") }
                .getOrDefault(ReaderFontChoice.FOLLOW_APP),
            spacing = p.getInt("spacing", 1).coerceIn(0, 2)
        )
    }.getOrDefault(ReaderSettings())

    fun save(context: Context, s: ReaderSettings) {
        runCatching {
            context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit()
                .putFloat("scale", s.scale).putString("font", s.font.name).putInt("spacing", s.spacing).apply()
        }
    }

    fun saveVerse(context: Context, bookId: String, chapter: Int, verse: Int) {
        runCatching {
            context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit()
                .putString("place", "$bookId:$chapter:$verse").apply()
        }
    }

    /** The verse last at the top of the page, if it belongs to [bookId] [chapter]. */
    fun loadVerse(context: Context, bookId: String, chapter: Int): Int? = runCatching {
        val parts = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .getString("place", null)?.split(':') ?: return null
        if (parts.size == 3 && parts[0] == bookId && parts[1].toIntOrNull() == chapter) parts[2].toIntOrNull() else null
    }.getOrNull()
}

private fun TextUnit.scaledBy(factor: Float): TextUnit = if (isSpecified) this * factor else this

private fun TextStyle.asReading(family: FontFamily?, scale: Float, line: Float): TextStyle = copy(
    fontFamily = family ?: fontFamily,
    fontSize = fontSize.scaledBy(scale),
    lineHeight = lineHeight.scaledBy(scale * line)
)

/**
 * Re-cuts the reading styles for the reader's own size, face and spacing, so
 * every passage in the Bible area (chapters, the Mass readings, study texts,
 * a verse in its sheet) follows the one "Aa" choice. The chrome is untouched.
 */
@Composable
internal fun ReadingTypography(settings: ReaderSettings, content: @Composable () -> Unit) {
    val language = LocalAppDesign.current.language
    val base = LocalAppTextStyles.current
    val styles = remember(base, settings, language) {
        val family = settings.font.family(base.reading.fontFamily, language)
        base.copy(
            reading = base.reading.asReading(family, settings.scale, settings.lineFactor),
            scripture = base.scripture.asReading(settings.font.family(base.scripture.fontFamily, language), settings.scale, settings.lineFactor),
            quote = base.quote.asReading(settings.font.family(base.quote.fontFamily, language), settings.scale, settings.lineFactor),
            verseNumber = base.verseNumber.asReading(null, settings.scale, 1f)
        )
    }
    CompositionLocalProvider(LocalAppTextStyles provides styles, content = content)
}

// ------------------------------------------------------------------ speech

/**
 * Reads a list of passages aloud one after another on the shared
 * [LiturgicalTtsManager], exposing which one is being read so the page can
 * follow it. Built on the manager's public API: each passage is spoken with
 * `speakSingle`, and the next starts when `isPlaying` falls back to false.
 */
@Stable
internal class SpeechQueue(val tts: LiturgicalTtsManager?) {
    var segments by mutableStateOf<List<String>>(emptyList())
    var index by mutableStateOf<Int?>(null)
    var active by mutableStateOf(false)
    /** Identifies what is queued (a chapter, today's Mass) so a page knows it is the one playing. */
    var owner by mutableStateOf<String?>(null)
    /** Names what is queued in the notification and lock screen («Génesis 1»). */
    var title by mutableStateOf<String?>(null)
    val available: Boolean get() = tts != null

    fun play(owner: String, list: List<String>, from: Int = 0, title: String? = null) {
        if (tts == null || list.isEmpty() || !tts.requestPlayback()) return
        this.owner = owner
        this.title = title
        segments = list
        index = from.coerceIn(0, list.lastIndex)
        active = true
    }

    fun pause() {
        active = false
        tts?.stop()
    }

    fun stop() {
        active = false
        index = null
        owner = null
        title = null
        tts?.stop()
    }

    fun isPlaying(owner: String) = active && this.owner == owner

    /** The stop count when the screen was recreated with this queue playing; null otherwise. The voice never stopped. */
    internal var carriedStops: Int? = null
    /** Until the recreated page has its texts again: a list still loading is not a change of what is read. */
    internal var settling = false
}

/**
 * The hint for the passage after [index] of a listening queue (performance plan, F1D): the queue
 * reads its list in order, so the next request is exactly that passage. Null at the end of the
 * list or with [com.example.ui.components.NarrationReaderSwitches.readingUpcoming] off. Changing
 * chapter, day or language stops the queue and drops the hint; so do a pause, a stop and any other
 * request. The hint is always the queue's own next passage, so it is never audio for other text.
 */
internal fun upcomingPassage(
    segments: List<String>, index: Int,
    enabled: Boolean = com.example.ui.components.NarrationReaderSwitches.readingUpcoming
): com.example.data.audio.UpcomingSpeech? {
    if (!enabled) return null
    val next = segments.getOrNull(index + 1)?.takeIf { it.isNotBlank() } ?: return null
    return com.example.data.audio.UpcomingSpeech.single(next)
}

@Composable
internal fun rememberSpeechQueue(tts: LiturgicalTtsManager?): SpeechQueue {
    val queue = remember(tts) { (tts?.takeCarriedQueue() as? SpeechQueue) ?: SpeechQueue(tts) }
    LaunchedEffect(queue, queue.active, queue.index, queue.segments) {
        val engine = queue.tts ?: return@LaunchedEffect
        val i = queue.index ?: return@LaunchedEffect
        if (!queue.active) return@LaunchedEffect
        if (i !in queue.segments.indices) {
            queue.stop()
            return@LaunchedEffect
        }
        val carriedStops = queue.carriedStops
        queue.carriedStops = null
        val stopsBefore = carriedStops ?: engine.stopCount.value
        // The next passage of this queue is known: its voice can be made while this one is heard.
        // The queue still moves on only when this passage has really ended, as before.
        // After a recreation (rotation) this very passage is still being heard, or has just ended: never read it again.
        if (carriedStops == null) engine.speakSingle(queue.segments[i], title = queue.title, upcoming = upcomingPassage(queue.segments, i))
        // The engine was not ready (or the text was blank): stop rather than
        // racing through the queue in silence.
        if (carriedStops == null && !engine.isPlaying.value) {
            queue.active = false
            return@LaunchedEffect
        }
        engine.isPlaying.first { !it }
        // Interrupted by a call, other audio or headphones unplugged: wait for
        // «Continuar» (which re-reads this passage) instead of moving on.
        while (engine.interrupted.value) {
            combine(engine.isPlaying, engine.interrupted) { playing, paused -> playing || !paused }.first { it }
            if (!engine.isPlaying.value) { queue.active = false; return@LaunchedEffect }
            engine.isPlaying.first { !it }
        }
        // Stopped from the notification or the sleep timer: keep the place, don't advance.
        if (engine.stopCount.value != stopsBefore) { queue.active = false; return@LaunchedEffect }
        NarrationTrace.span(NarrationTrace.Span.QUEUE_GAP) { NarrationTrace.pause(260); delay(260) }
        if (queue.active && queue.index == i) queue.index = i + 1
    }
    DisposableEffect(queue) {
        onDispose {
            val engine = queue.tts
            if (queue.active && engine != null) {
                if (engine.recreating()) {
                    queue.carriedStops = engine.stopCount.value
                    queue.settling = true
                    engine.carryQueue(queue)
                } else engine.stop()
            }
        }
    }
    return queue
}

// ------------------------------------------------------------------ screen

internal fun verseIndexForVisibleItem(itemIndex: Int, headerCount: Int, verseCount: Int): Int? =
    if (verseCount <= 0) null else (itemIndex - headerCount).coerceIn(0, verseCount - 1)

private val LocalBibleEditionLabel = staticCompositionLocalOf { "" }
/** Opens the Bible chooser from anywhere in the reader. */
private val LocalOpenBibleChooser = staticCompositionLocalOf<() -> Unit> { {} }

@Composable
fun BibleScreen(
    repository: CatholicDataRepository,
    currentLanguage: AppLanguage,
    dao: SanctaFidesDao? = null,
    ttsManager: LiturgicalTtsManager? = null,
    /** 0 reader · 1 missal · 2 versions · 3 study. */
    initialMainTab: Int = 0,
    /** Deep-link: preselected book id (e.g. "gen"), or null for the directory. */
    initialBookId: String? = null,
    /** Deep-link: preselected chapter (1-based), or null for chapter 1. */
    initialChapter: Int? = null,
    /** Deep-link: verse to highlight/scroll to on open, or null for none. */
    initialVerseStart: Int? = null,
    modifier: Modifier = Modifier,
    onExitContext: (() -> Unit)? = null,
    onOpenCatechism: ((Int) -> Unit)? = null,
    /** Study tab: opens this lesson on arrival (the global search). */
    initialLessonId: String? = null,
    /** A welcome suggestion's request (0 = none) to open the Mass page at the day's Gospel; each number is honoured once. */
    gospelRequest: Int = 0,
    onOpenBookmarks: (() -> Unit)? = null
) {
    var pendingListen by remember { mutableStateOf<Triple<BibleBook, Int, Int?>?>(null) }
    val context = LocalContext.current
    val insets = AppEdgeToEdge()
    val activeEdition by repository.activeBibleEditionId.collectAsState()
    val currentDate by repository.currentDate.collectAsState()
    val dailyContent by repository.dailyContent.collectAsState()
    val calendarRules by repository.calendarRules.collectAsState()

    var selectedMainTab by rememberSaveable(initialMainTab) { mutableIntStateOf(initialMainTab) }
    // Deep-link state is keyed so a new link re-preselects, while ordinary
    // in-screen navigation is untouched; all of it survives rotation.
    var selectedBookId by rememberSaveable(initialBookId, initialChapter) {
        mutableStateOf(initialBookId?.takeIf { id -> BibleData.catholicCanonBooks.any { it.id == id } })
    }
    var selectedChapterNumber by rememberSaveable(initialBookId, initialChapter) {
        mutableIntStateOf((initialChapter ?: 1).coerceAtLeast(1))
    }
    var focusVerse by rememberSaveable(initialBookId, initialChapter, initialVerseStart) { mutableStateOf(initialVerseStart) }
    var studyVerse by rememberSaveable(initialBookId, initialChapter, initialVerseStart) { mutableStateOf(initialVerseStart) }
    var scrollVerse by rememberSaveable { mutableStateOf<Int?>(null) }
    // The trail of followed references, "book:chapter:verse;…", newest last.
    var trail by rememberSaveable { mutableStateOf("") }
    // The study lesson a cross-reference was followed from: leaving the reader comes back to it.
    var studyResumeLesson by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(selectedMainTab, studyResumeLesson) {
        // The study tab has picked it up on arrival; it must not reopen the lesson on a later visit.
        if (selectedMainTab == 3 && studyResumeLesson != null) studyResumeLesson = null
    }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedFilter by rememberSaveable { mutableIntStateOf(0) }
    var settings by remember { mutableStateOf(BibleReaderStore.load(context)) }
    val updateSettings: (ReaderSettings) -> Unit = {
        settings = it
        BibleReaderStore.save(context, it)
    }
    val speech = rememberSpeechQueue(ttsManager)
    LaunchedEffect(pendingListen, currentLanguage, activeEdition, selectedBookId, selectedChapterNumber, selectedMainTab) {
        val (target, requestedChapter, requestedVerse) = pendingListen ?: return@LaunchedEffect
        if (selectedMainTab != 0 || selectedBookId != target.id || selectedChapterNumber != requestedChapter) {
            pendingListen = null
            return@LaunchedEffect
        }
        try {
            val verses = withContext(Dispatchers.IO) { repository.getChapter(target.id, requestedChapter, currentLanguage, activeEdition).verses }
            val from = requestedVerse?.let { verse -> verses.indexOfFirst { it.number == verse }.coerceAtLeast(0) } ?: 0
            speech.play("${target.id}:$requestedChapter", verses.map { it.text.get(currentLanguage) }, from, "${target.name.get(currentLanguage)} $requestedChapter")
        } catch (cancelled: kotlinx.coroutines.CancellationException) { throw cancelled }
        catch (_: Exception) {
            android.widget.Toast.makeText(context, currentLanguage.pick("No se pudo cargar el capítulo para escucharlo. Inténtalo de nuevo.", "The chapter could not load for narration. Try again.", "Não foi possível carregar o capítulo para ouvir. Tente novamente."), android.widget.Toast.LENGTH_LONG).show()
        }
        pendingListen = null
    }


    val plansStore = LocalPreferencesStore.current
    val plansState = androidx.compose.runtime.saveable.rememberSaveableStateHolder()
    var returnToPlans by rememberSaveable { mutableStateOf(false) }
    var returnToMissal by rememberSaveable { mutableStateOf(false) }
    // The Catechism inside Leer: the paragraph a plan opened it at, whether Back returns to that plan,
    // and whether the reader returns to the Catechism (a citation followed from it).
    var catechismParagraph by rememberSaveable { mutableStateOf<Int?>(null) }
    var catechismFromPlans by rememberSaveable { mutableStateOf(false) }
    var returnToCatechism by rememberSaveable { mutableStateOf(false) }
    val leaveCatechism: () -> Unit = {
        selectedMainTab = if (catechismFromPlans) LeerPlansTab else 0
        catechismFromPlans = false
        catechismParagraph = null
    }
    val selectedBook = selectedBookId?.let { id -> BibleData.catholicCanonBooks.firstOrNull { it.id == id } }

    val openBook: (BibleBook, Int, Int?, Int?) -> Unit = { book, chapter, focus, scroll ->
        studyResumeLesson = null
        returnToPlans = false
        returnToMissal = false
        returnToCatechism = false
        trail = ""
        selectedBookId = book.id
        selectedChapterNumber = chapter.coerceAtLeast(1)
        focusVerse = focus
        studyVerse = focus
        scrollVerse = scroll
        selectedMainTab = 0
    }

    val title = AppDestination.BIBLE.title(currentLanguage)
    val liturgyTab = if (remember(currentDate) { LiturgicalServiceGuidance.isGoodFriday(currentDate) })
        currentLanguage.pick("Pasión", "Passion", "Paixão") else currentLanguage.pick("Misa", "Mass", "Missa")
    val landscapeHeader = appIsLandscapePhone()
    val header: LazyListScope.() -> Unit = {
        item(key = "bible_title") {
            // Landscape phone: the title stays top-aligned like every root's; the segments and the versions button
            // float at the trailing end of the same row instead of centring the title against their height.
            val statusTop = com.example.ui.design.statusBarHeight()
            Box(if (landscapeHeader) Modifier.heightIn(min = statusTop + 4.dp + 60.dp) else Modifier) {
                AppDetailHeader(title = title, assetPath = "heroes/lumen/bible.jpg", root = true, titleTag = "bible_title") {
                    if (!landscapeHeader) BibleVersionsButton(currentLanguage) { selectedMainTab = 2 }
                }
                if (landscapeHeader) Row(
                    Modifier.align(Alignment.TopEnd).padding(top = statusTop + 4.dp, end = LocalAppDesign.current.spacing.gutter),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppSegmentedTabs(
                        options = listOf(
                            currentLanguage.pick("Biblia", "Bible", "Bíblia"),
                            liturgyTab,
                            currentLanguage.pick("Estudio", "Study", "Estudo")
                        ),
                        selectedIndex = when (selectedMainTab) { 1 -> 1; 3 -> 2; else -> 0 },
                        onSelect = { selectedMainTab = if (it == 2) 3 else it },
                        modifier = Modifier.width(340.dp).padding(end = 12.dp)
                    )
                    BibleVersionsButton(currentLanguage) { selectedMainTab = 2 }
                }
            }
        }
        if (!landscapeHeader) item(key = "bible_screen_tabs") {
            AppSegmentedTabs(
                options = listOf(
                    currentLanguage.pick("Biblia", "Bible", "Bíblia"),
                    liturgyTab,
                    currentLanguage.pick("Estudio", "Study", "Estudo")
                ),
                selectedIndex = when (selectedMainTab) { 1 -> 1; 3 -> 2; else -> 0 },
                onSelect = { selectedMainTab = if (it == 2) 3 else it },
                modifier = Modifier.padding(bottom = 24.dp)
            )
        }
    }
    val listBottom = PaddingValues(bottom = insets.calculateBottomPadding() + 32.dp)

    val resolvedEdition = repository.resolvedEditionId(activeEdition, currentLanguage)
    val editionLabel = repository.bibleEditions?.edition(resolvedEdition)?.let { "${it.name} · ${editionLanguageName(it.language, currentLanguage)}" }
        ?: when(currentLanguage) { AppLanguage.ES -> "Biblia Platense · Español"; AppLanguage.EN -> "Douay-Rheims-Challoner · English"; AppLanguage.PT -> "Matos Soares · Português" }
    var chooserOpen by rememberSaveable { mutableStateOf(false) }
    val defaults by repository.bibleDefaultEditions.collectAsState()
    val openChooser = remember { { chooserOpen = true } }
    if (chooserOpen) {
        repository.bibleEditions?.let { catalog ->
            AppSheet(
                onDismiss = { chooserOpen = false },
                title = currentLanguage.pick("Elegir Biblia", "Choose a Bible", "Escolher Bíblia"),
                tag = "bible_edition_picker"
            ) {
                BibleEditionChooser(
                    catalog = catalog, currentLanguage = currentLanguage, activeEditionId = resolvedEdition, defaults = defaults,
                    onSelect = { repository.requestBibleEdition(it); chooserOpen = false },
                    onSetDefault = { language, id -> repository.setDefaultBibleEdition(language, id) }
                )
            }
        }
    }
    // A new page (reader, chapter, segment) opens with the banner whole: the scaffold's compact bar
    // follows accumulated scroll, so it is reset to this page's top, as the Catechism does.
    val pageDispatcher = remember { androidx.compose.ui.input.nestedscroll.NestedScrollDispatcher() }
    val noScroll = remember { object : NestedScrollConnection {} }
    LaunchedEffect(selectedMainTab, selectedBookId, selectedChapterNumber) {
        pageDispatcher.dispatchPostScroll(consumed = Offset(0f, 1_000_000f), available = Offset.Zero, source = NestedScrollSource.UserInput)
    }
    CompositionLocalProvider(LocalBibleEditionLabel provides editionLabel, LocalOpenBibleChooser provides openChooser) {
    ReadingTypography(settings) {
        Box(modifier.fillMaxSize().nestedScroll(noScroll, pageDispatcher).testTag("bible_screen")) {
            val book = selectedBook
            when {
                selectedMainTab == LeerPlansTab && plansStore != null -> {
                    AppBackHandler { selectedMainTab = 0 }
                    plansState.SaveableStateProvider("bible_plans") {
                        ReadingPlansRoute(
                            store = plansStore, repository = repository, language = currentLanguage,
                            onOpenBible = { id, chapter, verse ->
                                BibleData.catholicCanonBooks.firstOrNull { it.id == id }?.let {
                                    openBook(it, chapter, verse, null)
                                    returnToPlans = true
                                }
                            },
                            // A plan opened in Leer keeps its Catechism readings in Leer too (the dock stays on Leer).
                            onOpenCatechism = { paragraph ->
                                plansState.removeState("bible_catechism:$paragraph")
                                catechismParagraph = paragraph
                                catechismFromPlans = true
                                selectedMainTab = LeerCatechismTab
                            }
                        )
                    }
                }

                selectedMainTab == LeerCatechismTab -> {
                    AppBackHandler(onBack = leaveCatechism)
                    plansState.SaveableStateProvider("bible_catechism:${catechismParagraph ?: 0}") {
                        CatechismScreen(
                            repository, currentLanguage,
                            initialParagraph = catechismParagraph,
                            onExitContext = leaveCatechism,
                            onOpenBible = { id, chapter, verse ->
                                BibleData.catholicCanonBooks.firstOrNull { it.id == id }?.let {
                                    openBook(it, chapter, verse, null)
                                    returnToCatechism = true
                                }
                            }
                        )
                    }
                }

                selectedMainTab == 2 -> VersionsView(
                    catalog = repository.bibleEditions,
                    currentLanguage = currentLanguage,
                    onBack = {
                        if (initialMainTab == 2 && onExitContext != null) onExitContext()
                        else selectedMainTab = 0
                    },
                    activeEditionId = resolvedEdition,
                    defaults = defaults,
                    onSelectEdition = { repository.requestBibleEdition(it) },
                    onSetDefault = { language, id -> repository.setDefaultBibleEdition(language, id) }
                )

                selectedMainTab == 0 && book != null -> ReaderHost(
                    repository = repository,
                    book = book,
                    chapterRequest = selectedChapterNumber,
                    currentLanguage = currentLanguage,
                    settings = settings,
                    onSettingsChange = updateSettings,
                    speech = speech,
                    focusVerse = focusVerse,
                    studyVerse = studyVerse,
                    scrollVerse = scrollVerse,
                    onStudyVerse = { studyVerse = it },
                    onNavigate = { target, chapter ->
                        speech.stop()
                        selectedBookId = target.id
                        selectedChapterNumber = chapter
                        focusVerse = null
                        studyVerse = null
                        scrollVerse = null
                    },
                    onFollow = { from, target ->
                        trail = (trail.split(';').filter { it.isNotBlank() } +
                            "${from.bookId}:${from.chapter}:${from.verse}").joinToString(";")
                        speech.stop()
                        selectedBookId = target.bookId
                        selectedChapterNumber = target.chapter
                        focusVerse = target.verse
                        studyVerse = target.verse
                        scrollVerse = null
                    },
                    onBack = {
                        val steps = trail.split(';').filter { it.isNotBlank() }
                        val previous = steps.lastOrNull()?.split(':')
                        speech.stop()
                        if (previous != null && previous.size == 3) {
                            trail = steps.dropLast(1).joinToString(";")
                            selectedBookId = previous[0]
                            selectedChapterNumber = previous[1].toIntOrNull() ?: 1
                            focusVerse = previous[2].toIntOrNull()
                            studyVerse = focusVerse
                            scrollVerse = null
                        } else if (studyResumeLesson != null) {
                            selectedBookId = null
                            selectedMainTab = 3
                        } else if (returnToCatechism) {
                            returnToCatechism = false
                            selectedBookId = null
                            selectedMainTab = LeerCatechismTab
                        } else if (returnToMissal) {
                            returnToMissal = false
                            selectedBookId = null
                            selectedMainTab = 1
                        } else if (returnToPlans) {
                            returnToPlans = false
                            selectedBookId = null
                            selectedMainTab = LeerPlansTab
                        } else if (onExitContext != null) {
                            onExitContext()
                        } else {
                            trail = ""
                            selectedBookId = null
                        }
                    }
                )

                else -> Crossfade(
                    targetState = if (selectedMainTab == 3) 3 else if (selectedMainTab == 1) 1 else 0,
                    animationSpec = tween(220),
                    label = "bible_segment"
                ) { segment ->
                    when (segment) {
                        1 -> plansState.SaveableStateProvider("daily_missal") {
                            // MISA-05: the next day's readings, only while the person looks at them; at midnight it is today again.
                            var tomorrowOf by rememberSaveable { mutableStateOf<Long?>(null) }
                            val showsTomorrow = tomorrowOf == currentDate.toEpochDay()
                            var gospelSeen by rememberSaveable { mutableIntStateOf(0) }
                            // «Evangelio de hoy» is always today's.
                            LaunchedEffect(gospelRequest) { if (gospelRequest != gospelSeen) { gospelSeen = gospelRequest; tomorrowOf = null } }
                            AppBackHandler(enabled = showsTomorrow) { tomorrowOf = null }
                            val massDate = if (showsTomorrow) currentDate.plusDays(1) else currentDate
                            val tomorrowReading by produceState<Pair<com.example.data.liturgy.CalendarDate, com.example.data.models.DailyMassReading>?>(
                                null, showsTomorrow, massDate, currentLanguage, calendarRules
                            ) {
                                value = null
                                if (showsTomorrow) value = massDate to withContext(Dispatchers.IO) { repository.getMassReading(massDate) }
                            }
                            val dayReading = if (showsTomorrow) tomorrowReading?.takeIf { it.first == massDate }?.second
                                else dailyContent?.takeIf { it.date == currentDate && it.language == currentLanguage && it.rules == calendarRules }?.reading
                            DailyMissalView(
                                header = header,
                                reading = dayReading ?: repository.emptyMassReading(massDate),
                                readingReady = dayReading != null,
                                date = massDate,
                                onShowTomorrow = if (showsTomorrow) null else ({ tomorrowOf = currentDate.toEpochDay() }),
                                onShowToday = if (showsTomorrow) ({ tomorrowOf = null }) else null,
                                calendarMatches = repository.vaticanCalendarMatches(massDate, calendarRules),
                                rules = calendarRules,
                                gospelStore = repository.massGospels,
                                guidePrayers = { repository.vaticanPrayers },
                                currentLanguage = currentLanguage,
                                speech = speech,
                                contentPadding = listBottom,
                                resolvePassage = { repository.massPassage(it, currentLanguage) },
                                headerItems = BibleHeaderItems,
                                bibleEditionId = resolvedEdition,
                                // A request for today's Gospel waits for today's page; tomorrow's must not spend it.
                                gospelRequest = if (showsTomorrow) 0 else gospelRequest,
                                onOpenBible = { reference ->
                                    BibleData.catholicCanonBooks.firstOrNull { it.id == reference.bookId }?.let { target ->
                                        speech.stop()
                                        openBook(target, reference.chapter, reference.verseStart, null)
                                        returnToMissal = true
                                    }
                                }
                            )
                        }

                        3 -> if (dao != null && ttsManager != null) {
                            ScriptureStudyScreen(
                                header = header,
                                repository = repository,
                                dao = dao,
                                ttsManager = ttsManager,
                                currentLanguage = currentLanguage,
                                onOpenCatechism = onOpenCatechism,
                                initialLessonId = studyResumeLesson ?: initialLessonId,
                                onExitContext = onExitContext,
                                onOpenBible = { bookId, chapter, verse, lessonId ->
                                    BibleData.catholicCanonBooks.firstOrNull { it.id == bookId }?.let { target ->
                                        openBook(target, chapter, verse, null)
                                        studyResumeLesson = lessonId
                                    }
                                }
                            )
                        } else {
                            LazyColumn(Modifier.fillMaxSize(), contentPadding = listBottom) {
                                header()
                                item {
                                    AppEmptyState(
                                        title = currentLanguage.pick("Estudio Bíblico", "Scripture Study", "Estudo Bíblico"),
                                        body = currentLanguage.pick(
                                            "Los itinerarios de estudio necesitan el almacenamiento local del dispositivo.",
                                            "The study tracks need the device's local storage.",
                                            "Os itinerários de estudo precisam do armazenamento local do dispositivo."
                                        ),
                                        icon = Icons.AutoMirrored.Outlined.MenuBook
                                    )
                                }
                            }
                        }

                        else -> BookDirectory(
                            header = header,
                            repository = repository,
                            currentLanguage = currentLanguage,
                            searchQuery = searchQuery,
                            onSearchQueryChange = { searchQuery = it },
                            selectedFilter = selectedFilter,
                            onFilterChange = { selectedFilter = it },
                            contentPadding = listBottom,
                            onOpenCatechism = { catechismParagraph = null; catechismFromPlans = false; selectedMainTab = LeerCatechismTab },
                            onOpenPlans = if (plansStore != null) ({ selectedMainTab = LeerPlansTab }) else null,
                            onOpenBookmarks = onOpenBookmarks,
                            onOpenBook = openBook,
                            onListen = { b, chapter, verse ->
                                openBook(b, chapter, null, verse)
                                pendingListen = Triple(b, chapter, verse)
                            }
                        )
                    }
                }
            }
        }
    }
    }
}

// ------------------------------------------------------------------ directory

@Composable
private fun BookDirectory(
    header: LazyListScope.() -> Unit,
    repository: CatholicDataRepository,
    currentLanguage: AppLanguage,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedFilter: Int,
    onFilterChange: (Int) -> Unit,
    contentPadding: PaddingValues,
    onOpenCatechism: () -> Unit,
    onOpenPlans: (() -> Unit)?,
    onOpenBookmarks: (() -> Unit)?,
    onOpenBook: (BibleBook, Int, Int?, Int?) -> Unit,
    onListen: (BibleBook, Int, Int?) -> Unit
) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    val context = LocalContext.current

    // The declared chapter count and the one actually present in the assets can
    // differ, so the directory reports what the repaired data really holds.
    val activeEdition by repository.activeBibleEditionId.collectAsState()
    val counts = rememberIoContent(listOf(repository, currentLanguage, activeEdition)) {
        repository.catholicBooks.associate { it.id to repository.getChapterCount(it.id, currentLanguage, activeEdition) }
    }
    val chapterCounts = counts.data.orEmpty()
    val booksById = remember { repository.catholicBooks.associateBy { it.id } }
    val lastPosition = remember { ReadingPosition.load(context) }
    val resume = lastPosition?.let { pos -> booksById[pos.bookId]?.let { it to pos.chapter } }
    val resumeVerse = remember(resume) { resume?.let { BibleReaderStore.loadVerse(context, it.first.id, it.second) } }

    val query = searchQuery.trim()
    val searching = query.isNotEmpty()
    val filteredBooks = remember(query, selectedFilter, currentLanguage, activeEdition, chapterCounts) {
        repository.catholicBooks.filter { book ->
            val testamentName = if (book.testament == Testament.OLD) {
                currentLanguage.pick("Antiguo Testamento", "Old Testament", "Antigo Testamento")
            } else {
                currentLanguage.pick("Nuevo Testamento", "New Testament", "Novo Testamento")
            }
            val matchesSearch = query.isEmpty() ||
                book.name.get(currentLanguage).contains(query, ignoreCase = true) ||
                book.category.displayName.get(currentLanguage).contains(query, ignoreCase = true) ||
                testamentName.contains(query, ignoreCase = true) ||
                (book.isDeuterocanonical && query.length >= 4 &&
                    currentLanguage.pick("deuterocanónico", "deuterocanonical", "deuterocanônico")
                        .contains(query, ignoreCase = true))
            val matchesTab = when (selectedFilter) {
                1 -> book.testament == Testament.OLD
                2 -> book.testament == Testament.NEW
                3 -> book.isDeuterocanonical
                else -> true
            }
            matchesSearch && matchesTab && (chapterCounts[book.id] ?: 0) > 0
        }
    }

    // Full-text search runs off the composition thread: it walks the whole
    // bundled bible and would otherwise stall every keystroke.
    var searchLimit by remember(query, currentLanguage, activeEdition) { mutableIntStateOf(20) }
    val matches = rememberIoContent(listOf(repository, query, currentLanguage, activeEdition), searchLimit, retainOnReload = true) {
        if (query.length < MinSearchLength) emptyList<Triple<String, Int, BibleVerse>>()
        else {
            delay(220)
            repository.searchBible(query, searchLimit + 1, currentLanguage, activeEdition)
        }
    }
    val verseMatches = matches.data.orEmpty().take(searchLimit)
    val versesLoading = matches.loading && query.length >= MinSearchLength
    val moreMatches = matches.data.orEmpty().size > searchLimit

    val chaptersLabel: (Int) -> String = { n ->
        if (n == 1) currentLanguage.pick("1 capítulo", "1 chapter", "1 capítulo")
        else currentLanguage.pick("$n capítulos", "$n chapters", "$n capítulos")
    }
    val deuteroLabel = currentLanguage.pick("Deuterocanónico", "Deuterocanonical", "Deuterocanônico")

    val landscapeDirectory = appIsLandscapePhone()
    val leadItems: LazyListScope.() -> Unit = {
        if (!searching) {
            item(key = "bible_continue") {
                ContinueReadingCard(
                    book = resume?.first ?: booksById["joh"],
                    chapter = resume?.second ?: 1,
                    chapterCount = resume?.first?.let { chapterCounts[it.id] } ?: chapterCounts["joh"] ?: 21,
                    firstRun = resume == null,
                    currentLanguage = currentLanguage,
                    onOpen = { b, ch -> onOpenBook(b, ch, null, if (resume != null) resumeVerse else null) },
                    onListen = { b, ch -> onListen(b, ch, if (resume != null) resumeVerse else null) }
                )
                Spacer(Modifier.height(20.dp))
            }
        }

        if (!searching && onOpenBookmarks != null) {
            item(key = "bible_bookmarks") {
                AppListGroup { ReadingBookmarksEntry(currentLanguage, onOpenBookmarks) }
                Spacer(Modifier.height(16.dp))
            }
        }

    }
    val mainItems: LazyListScope.() -> Unit = {
        item(key = "bible_search") {
            AppSearchBar(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = currentLanguage.pick(
                    "Buscar libros y versículos",
                    "Search books and verses",
                    "Buscar livros e versículos"
                ),
                tag = "bible_search_input",
                clearLabel = currentLanguage.pick("Borrar", "Clear", "Limpar")
            )
            if (versesLoading) {
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter + 18.dp)
                        .padding(top = 12.dp).testTag("bible_verses_loading")
                ) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth().height(2.dp).clip(RoundedCornerShape(percent = 50)),
                        color = p.textSecondary,
                        trackColor = p.separator
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        currentLanguage.pick("Buscando en la Biblia…", "Searching the Bible…", "Buscando na Bíblia…"),
                        style = styles.footnote, color = p.textSecondary
                    )
                }
            }
        }

        // The canon filter already identifies the directory.
        item(key = "bible_books_row") {
            val canonOptions = listOf(
                currentLanguage.pick("Todos los libros", "All books", "Todos os livros"),
                currentLanguage.pick("Antiguo Testamento", "Old Testament", "Antigo Testamento"),
                currentLanguage.pick("Nuevo Testamento", "New Testament", "Novo Testamento"),
                currentLanguage.pick("Deuterocanónicos", "Deuterocanon", "Deuterocanônicos")
            )
            val selectedCanon = canonOptions.getOrElse(selectedFilter) { canonOptions.first() }
            val canonChip: @Composable () -> Unit = {
                AppMenuChip(
                    label = selectedCanon,
                    items = canonOptions.mapIndexed { index, label ->
                        AppMenuItem(
                            label = label,
                            icon = if (index == selectedFilter) Icons.Outlined.CheckCircle else null,
                            selected = index == selectedFilter,
                            tag = "bible_canon_$index"
                        ) { onFilterChange(index) }
                    },
                    modifier = Modifier.semantics {
                        contentDescription = currentLanguage.pick("Filtrar libros", "Filter books", "Filtrar livros")
                        stateDescription = selectedCanon
                    },
                    tag = "bible_canon_filter"
                )
            }
            Box(Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter, vertical = 12.dp)) { canonChip() }
        }

        if (counts.loading || counts.failed || (matches.failed && query.length >= MinSearchLength)) {
            item(key = "bible_load_state") { ContentLoadNotice(currentLanguage, counts.failed || matches.failed) { if (counts.failed) counts.retry() else matches.retry() } }
        }
        if (filteredBooks.isEmpty() && verseMatches.isEmpty() && !versesLoading && !counts.loading && !counts.failed && !matches.failed) {
            item(key = "bible_empty") {
                AppEmptyState(
                    title = currentLanguage.pick("Sin resultados", "Nothing found", "Sem resultados"),
                    body = currentLanguage.pick(
                        "Ningún libro ni versículo coincide con «$searchQuery».",
                        "No book or verse matches “$searchQuery”.",
                        "Nenhum livro ou versículo corresponde a “$searchQuery”."
                    ),
                    icon = Icons.Outlined.SearchOff,
                    illustration = R.drawable.ill_empty_search
                )
                if (searching) {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        AppSecondaryCapsule(
                            label = currentLanguage.pick("Borrar la búsqueda", "Clear search", "Limpar a busca"),
                            onClick = { onSearchQueryChange("") },
                            tag = "bible_clear_search"
                        )
                    }
                }
            }
        }

        val bookRow: LazyListScope.(List<BibleBook>) -> Unit = { books ->
            itemsIndexed(books, key = { _, b -> "book_${b.id}" }) { index, book ->
                val chapters = chapterCounts[book.id] ?: book.chaptersCount
                AppGroupedRow(
                    title = book.name.get(currentLanguage),
                    position = positionOf(index, books.size),
                    subtitle = if (book.isDeuterocanonical) deuteroLabel else null,
                    trailingText = chaptersLabel(chapters),
                    onClick = { onOpenBook(book, 1, null, null) },
                    tag = "book_item_${book.id}"
                )
            }
        }

        if (searching) {
            if (filteredBooks.isNotEmpty()) bookRow(filteredBooks)
        } else {
            // The canon in its two Testaments, each in its traditional sections.
            filteredBooks.groupBy { it.testament }.forEach { (testament, books) ->
                item(key = "testament_${testament.name}") {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter)
                            .padding(top = 12.dp, bottom = 2.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            if (testament == Testament.OLD) currentLanguage.pick("Antiguo Testamento", "Old Testament", "Antigo Testamento")
                            else currentLanguage.pick("Nuevo Testamento", "New Testament", "Novo Testamento"),
                            style = styles.title3,
                            color = p.textPrimary,
                            modifier = Modifier.weight(1f).semantics { heading() }
                        )
                        Text(
                            currentLanguage.pick("${books.size} libros", "${books.size} books", "${books.size} livros"),
                            style = styles.footnote,
                            color = p.textSecondary
                        )
                    }
                }
                books.groupBy { it.category }.forEach { (category, inCategory) ->
                    item(key = "category_${testament.name}_${category.name}") {
                        Text(
                            category.displayName.get(currentLanguage),
                            style = styles.footnote,
                            color = p.textSecondary,
                            modifier = Modifier.padding(start = design.spacing.gutter + 18.dp, top = 18.dp, bottom = 8.dp)
                        )
                    }
                    bookRow(inCategory)
                }
                item(key = "testament_gap_${testament.name}") { Spacer(Modifier.height(20.dp)) }
            }
        }

    }
    val formationItems: LazyListScope.() -> Unit = {
        if (!searching) item(key = "bible_formation_links") {
            AppListGroup {
                AppListRow(currentLanguage.pick("Catecismo", "Catechism", "Catecismo"),
                    leadingIcon = AppIcons.pair(AppIconSlot.CATECHISM).first, onClick = onOpenCatechism,
                    modifier = Modifier.testTag("bible_catechism_entry"))
                if (onOpenPlans != null) AppListRow(currentLanguage.pick("Planes de lectura", "Reading plans", "Planos de leitura"),
                    leadingIcon = AppIcons.pair(AppIconSlot.PLANS).first, onClick = onOpenPlans,
                    modifier = Modifier.testTag("bible_plans_entry"))
            }
        }

    }
    val verseItems: LazyListScope.() -> Unit = {
        if (verseMatches.isNotEmpty()) {
            item(key = "verses_header") {
                Text(
                    currentLanguage.pick("Versículos", "Verses", "Versículos"),
                    style = styles.title3,
                    color = p.textPrimary,
                    modifier = Modifier.padding(horizontal = design.spacing.gutter).padding(top = 28.dp, bottom = 10.dp)
                        .semantics { heading() }
                )
            }
            itemsIndexed(verseMatches, key = { _, m -> "verse_${m.first}_${m.second}_${m.third.number}" }) { index, (bookId, chapter, verse) ->
                val book = booksById[bookId] ?: return@itemsIndexed
                val text = verse.text.get(currentLanguage).let { if (it.length > 160) it.take(160).trimEnd() + "…" else it }
                VerseResultRow(
                    citation = citationOf(book.name.get(currentLanguage), chapter, verse.number, currentLanguage),
                    snippet = text,
                    query = query,
                    position = positionOf(index, verseMatches.size),
                    onClick = { onOpenBook(book, chapter, verse.number, null) },
                    tag = "bible_verse_result_$index"
                )
            }
            if (moreMatches) item(key = "bible_more_results") {
                Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                    AppSecondaryCapsule(
                        label = if (versesLoading) currentLanguage.pick("Cargando…", "Loading…", "Carregando…") else currentLanguage.pick("Ver más versículos", "Load more verses", "Ver mais versículos"),
                        onClick = { if (!versesLoading) searchLimit += 20 },
                        tag = "bible_load_more_results"
                    )
                }
            }
        }
    }
    if (landscapeDirectory) {
        // Landscape phone (LANDSCAPE-B L1): the title and tabs span the top; the continue card and the
        // formation links on the left, the search, canon filter and books on the right, each scrolling alone.
        Column(Modifier.fillMaxSize()) {
            LazyColumn(Modifier.fillMaxWidth().heightIn(max = 160.dp)) { header() }
            val sideState = rememberLazyListState()
            val mainState = rememberLazyListState()
            Row(Modifier.weight(1f).fillMaxWidth()) {
                if (!searching) LazyColumn(state = sideState, modifier = Modifier.weight(0.44f).fillMaxHeight().landscapeTopFade(false, sideState.canScrollBackward).landscapeSeam(false).testTag("bible_directory_side"), contentPadding = contentPadding) {
                    leadItems()
                    formationItems()
                }
                LazyColumn(state = mainState, modifier = Modifier.weight(if (searching) 1f else 0.56f).fillMaxHeight().landscapeTopFade(false, mainState.canScrollBackward, fadeLength = 32.dp).then(if (searching) Modifier else Modifier.landscapeSeam(true)).testTag("bible_book_directory"), contentPadding = contentPadding) {
                    mainItems()
                    verseItems()
                }
            }
        }
    } else {
        LazyColumn(Modifier.fillMaxSize().testTag("bible_book_directory"), contentPadding = contentPadding) {
            header()
            leadItems()
            mainItems()
            formationItems()
            verseItems()
        }
    }
}

internal fun positionOf(index: Int, size: Int): GroupPosition = when {
    size <= 1 -> GroupPosition.Single
    index == 0 -> GroupPosition.First
    index == size - 1 -> GroupPosition.Last
    else -> GroupPosition.Middle
}

/** One verse found by search: its citation, then the words, the match in ink. */
@Composable
private fun VerseResultRow(
    citation: String,
    snippet: String,
    query: String,
    position: GroupPosition,
    onClick: () -> Unit,
    tag: String
) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    val emphasised = remember(snippet, query, p) {
        buildAnnotatedString {
            append(snippet)
            if (query.isNotBlank()) {
                var from = 0
                while (true) {
                    val at = snippet.indexOf(query, from, ignoreCase = true)
                    if (at < 0) break
                    addStyle(SpanStyle(color = p.textPrimary, fontWeight = FontWeight.SemiBold), at, at + query.length)
                    from = at + query.length
                }
            }
        }
    }
    Column(Modifier.groupedItem(position).testTag(tag)) {
        Row(
            Modifier.fillMaxWidth().lumenPress(onClick, 0.99f).heightIn(min = design.spacing.rowMinHeight)
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(citation, style = styles.body, color = p.textPrimary)
                Spacer(Modifier.height(3.dp))
                Text(emphasised, style = styles.subhead, color = p.textSecondary, maxLines = com.example.ui.design.appMaxLines(3), overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.width(10.dp))
            AppChevron()
        }
        if (position == GroupPosition.First || position == GroupPosition.Middle) {
            Box(Modifier.fillMaxWidth().padding(start = 18.dp).height(0.5.dp).background(p.separator))
        }
    }
}

/**
 * The art-led invitation at the top of the Bible: where you stopped, with the
 * chapter's progress through its book, or — the first time — where to begin.
 */
@Composable
private fun ContinueReadingCard(
    book: BibleBook?,
    chapter: Int,
    chapterCount: Int,
    firstRun: Boolean,
    currentLanguage: AppLanguage,
    onOpen: (BibleBook, Int) -> Unit,
    onListen: (BibleBook, Int) -> Unit
) {
    book ?: return
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    val art = rememberFirstAsset("heroes/lumen/john.jpg", "heroes/lumen/bible.jpg", "heroes/church_window_light.jpg")
    val bitmap = rememberAssetBitmap(art, 900)
    val title = if (firstRun) {
        currentLanguage.pick("Evangelio según San Juan", "The Gospel of John", "Evangelho segundo São João")
    } else "${book.shortName(currentLanguage)} $chapter"
    AppCard(
        modifier = Modifier.padding(horizontal = design.spacing.gutter).testTag("bible_continue_reading"),
        onClick = { onOpen(book, chapter) },
        featured = true
    ) {
        if (bitmap != null) {
            Box(Modifier.fillMaxWidth().height(if (appIsLandscapePhone()) 92.dp else 112.dp).clip(design.shapes.thumbnail)) {
                Image(bitmap, null, modifier = Modifier.matchParentSize().testTag("bible_hero_photo"),
                    contentScale = ContentScale.Crop, alignment = Alignment.TopCenter)
                Box(Modifier.align(Alignment.BottomEnd).padding(8.dp).size(48.dp)
                    .lumenPress({ onListen(book, chapter) }, shape = CircleShape)
                    .semantics {
                        contentDescription = currentLanguage.pick("Escuchar el capítulo", "Listen to the chapter", "Ouvir o capítulo")
                    }.testTag("bible_continue_listen").background(p.brand, CircleShape),
                    contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.PlayArrow, null, tint = p.onBrand, modifier = Modifier.size(24.dp))
                }
            }
            Spacer(Modifier.height(12.dp))
        }
        Text(
            if (firstRun) currentLanguage.pick("Comienza aquí", "Start here", "Comece aqui")
            else currentLanguage.pick("Continuar la lectura", "Continue reading", "Continuar a leitura"),
            style = styles.footnote, color = p.textSecondary
        )
        // The chevron says the card opens the chapter; the disc only plays it.
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, style = if (appIsLandscapePhone()) styles.title2.copy(lineBreak = androidx.compose.ui.text.style.LineBreak.Heading) else styles.title2, color = p.textPrimary, modifier = Modifier.weight(1f).testTag("bible_continue_title"))
            Spacer(Modifier.width(10.dp))
            AppChevron()
        }
        Text(currentLanguage.pick("Capítulo $chapter de $chapterCount", "Chapter $chapter of $chapterCount", "Capítulo $chapter de $chapterCount"),
            style = styles.footnote, color = p.textSecondary)
        if (bitmap == null) {
            Spacer(Modifier.height(12.dp))
            AppSecondaryCapsule(currentLanguage.pick("Escuchar el capítulo", "Listen to the chapter", "Ouvir o capítulo"),
                { onListen(book, chapter) }, icon = Icons.Filled.PlayArrow, tag = "bible_continue_listen")
        }
        if (!firstRun) {
            Spacer(Modifier.height(10.dp))
            AppProgressBar(chapter.toFloat() / chapterCount.coerceAtLeast(1), color = p.accent, track = p.separator, height = 3.dp)
        }
    }
}

// --------------------------------------------------------------------- reader

/** Where the reader is and what it can move to: the whole canon, in order. */
private fun neighbour(book: BibleBook, chapter: Int, chapterCount: Int, step: Int, countOf: (String) -> Int): Pair<BibleBook, Int>? {
    val canon = BibleData.catholicCanonBooks
    val target = chapter + step
    if (target in 1..chapterCount) return book to target
    val i = canon.indexOfFirst { it.id == book.id }
    val other = canon.getOrNull(i + step) ?: return null
    return if (step > 0) other to 1 else other to countOf(other.id).coerceAtLeast(1)
}

@Composable
private fun ReaderHost(
    repository: CatholicDataRepository,
    book: BibleBook,
    chapterRequest: Int,
    currentLanguage: AppLanguage,
    settings: ReaderSettings,
    onSettingsChange: (ReaderSettings) -> Unit,
    speech: SpeechQueue,
    focusVerse: Int?,
    studyVerse: Int?,
    scrollVerse: Int?,
    onStudyVerse: (Int) -> Unit,
    onNavigate: (BibleBook, Int) -> Unit,
    onFollow: (VerseRef, VerseRef) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val activeEdition by repository.activeBibleEditionId.collectAsState()
    val counts = rememberIoContent(listOf(repository, currentLanguage, activeEdition)) {
        repository.catholicBooks.associate { it.id to repository.getChapterCount(it.id, currentLanguage, activeEdition) }
    }
    if (counts.data == null) {
        AppBackHandler(onBack = onBack)
        ContentLoadNotice(currentLanguage, counts.failed, counts.retry)
        return
    }
    val countOf: (String) -> Int = { id -> counts.data[id] ?: 0 }
    val availableChapters = countOf(book.id)
    if (availableChapters == 0) {
        AppBackHandler(onBack = onBack)
        Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(currentLanguage.pick("Libro no disponible en esta edición", "Book unavailable in this edition", "Livro indisponível nesta edição"), style = LocalAppTextStyles.current.title2, color = LocalAppDesign.current.palette.textPrimary)
            Text(currentLanguage.pick("Esta edición no contiene este libro. Elige la Biblia católica incluida para leerlo.", "This edition does not contain this book. Choose the included Catholic Bible to read it.", "Esta edição não contém este livro. Escolha a Bíblia católica incluída para lê-lo."), style = LocalAppTextStyles.current.callout, color = LocalAppDesign.current.palette.textSecondary)
            AppPrimaryCapsule(currentLanguage.pick("Usar Biblia incluida", "Use included Bible", "Usar Bíblia incluída"), onClick = { repository.requestBibleEdition(BibleEditionCatalog.initialDefault(currentLanguage)) }, tag = "bible_use_bundled")
            AppSecondaryCapsule(currentLanguage.pick("Volver", "Back", "Voltar"), onClick = onBack)
        }
        return
    }
    val chapterCount = availableChapters
    val chapterNumber = chapterRequest.coerceIn(1, chapterCount)
    val chapter = rememberIoContent(listOf(repository, book.id, chapterNumber, currentLanguage, activeEdition)) {
        repository.getChapter(book.id, chapterNumber, currentLanguage, activeEdition).verses
    }
    if (chapter.data == null) {
        AppBackHandler(onBack = onBack)
        ContentLoadNotice(currentLanguage, chapter.failed, chapter.retry)
        return
    }
    val verses = chapter.data
    var verseForSheet by remember { mutableStateOf<BibleVerse?>(null) }
    var showChapters by rememberSaveable { mutableStateOf(false) }
    var showText by rememberSaveable { mutableStateOf(false) }

    AppHideTabBar(true)
    AppInlineTitle("${book.shortName(currentLanguage)} $chapterNumber")
    // Back first retraces followed references, then leaves the book.
    AppBackHandler(onBack = onBack)
    LaunchedEffect(book.id, chapterNumber) { ReadingPosition.save(context, book.id, chapterNumber) }

    val previous = remember(book.id, chapterNumber, chapterCount) { neighbour(book, chapterNumber, chapterCount, -1, countOf) }
    val next = remember(book.id, chapterNumber, chapterCount) { neighbour(book, chapterNumber, chapterCount, +1, countOf) }
    val follow: (VerseRef) -> Unit = { target ->
        verseForSheet = null
        onFollow(VerseRef(book.id, chapterNumber, studyVerse ?: focusVerse ?: 1), target)
    }

    val reader: @Composable (Modifier) -> Unit = { m ->
        key(book.id, chapterNumber, activeEdition) {
            ChapterReader(
                book = book,
                chapterNumber = chapterNumber,
                chapterCount = chapterCount,
                verses = verses,
                currentLanguage = currentLanguage,
                speech = speech,
                focusVerse = focusVerse,
                selectedVerse = if (landscape) studyVerse else null,
                scrollVerse = scrollVerse,
                previous = previous,
                next = next,
                onNavigate = onNavigate,
                onChooseChapter = { showChapters = true },
                onOpenText = { showText = true },
                onVerseClick = { if (landscape) onStudyVerse(it.number) else verseForSheet = it },
                // Portrait carries the common detail banner; the landscape study keeps its compact column.
                showHeader = !landscape,
                modifier = m
            )
        }
    }

    if (landscape) {
        // Turned on its side, the reader becomes a study: the text on the
        // left, the whole Bible's web of references on the right. On a wide
        // window it uses the whole width instead of the reading column.
        com.example.ui.design.AppFullWidth()
        val phoneStudy = appIsLandscapePhone()
        Row(Modifier.fillMaxSize()) {
            // Landscape phone (LANDSCAPE-B L1): the reading column takes what is left, a 286 dp references panel on the right.
            reader(Modifier.weight(if (phoneStudy) 1f else 0.46f))
            CrossReferenceStudy(
                repository = repository,
                book = book,
                chapterNumber = chapterNumber,
                verse = studyVerse,
                currentLanguage = currentLanguage,
                onFollow = follow,
                compact = phoneStudy,
                summary = if (phoneStudy && chapterNumber == 1) book.summary.get(currentLanguage) else null,
                modifier = if (phoneStudy) Modifier.width(286.dp).fillMaxHeight() else Modifier.weight(0.54f).fillMaxHeight()
            )
        }
    } else {
        reader(Modifier.fillMaxSize())
    }

    verseForSheet?.let { verse ->
        AppSheet(onDismiss = { verseForSheet = null }) {
            VerseSheet(
                repository = repository,
                book = book,
                chapterNumber = chapterNumber,
                verse = verse,
                currentLanguage = currentLanguage,
                onListen = if (speech.available) ({
                    speech.play(
                        "verse", listOf(verse.text.get(currentLanguage)),
                        title = citationOf(book.name.get(currentLanguage), chapterNumber, verse.number, currentLanguage)
                    )
                }) else null,
                onFollow = follow
            )
        }
    }
    if (showChapters) {
        ChapterSheet(
            book = book,
            chapterNumber = chapterNumber,
            currentLanguage = currentLanguage,
            countOf = countOf,
            onSelect = { b, ch ->
                showChapters = false
                onNavigate(b, ch)
            },
            onDismiss = { showChapters = false }
        )
    }
    if (showText) {
        TextSettingsSheet(
            settings = settings,
            currentLanguage = currentLanguage,
            onChange = onSettingsChange,
            onDismiss = { showText = false }
        )
    }
}

@Composable
private fun ChapterReader(
    book: BibleBook,
    chapterNumber: Int,
    chapterCount: Int,
    verses: List<BibleVerse>,
    currentLanguage: AppLanguage,
    speech: SpeechQueue,
    focusVerse: Int?,
    selectedVerse: Int?,
    scrollVerse: Int?,
    previous: Pair<BibleBook, Int>?,
    next: Pair<BibleBook, Int>?,
    onNavigate: (BibleBook, Int) -> Unit,
    onChooseChapter: () -> Unit,
    onOpenText: () -> Unit,
    onVerseClick: (BibleVerse) -> Unit,
    showHeader: Boolean = true,
    modifier: Modifier = Modifier
) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    val context = LocalContext.current
    val density = LocalDensity.current
    val listState = rememberLazyListState()
    // The reading sheet: at most 60–75 characters of the reading face per line (CATHOLIC1.md §3).
    val sheetWidth = readingSheetWidth()
    val jumpDispatcher = remember { androidx.compose.ui.input.nestedscroll.NestedScrollDispatcher() }
    val top = appScreenInsets().calculateTopPadding()
    val bottomInset = appDockInset()
    var readerBarHeight by remember { mutableStateOf(bottomInset + 88.dp) }
    val owner = "${book.id}:$chapterNumber"
    val playingIndex = if (speech.owner == owner) speech.index else null
    val listening = speech.isPlaying(owner)
    // Opening block first, then one item per verse.
    val leading = 1

    LaunchedEffect(focusVerse, scrollVerse, verses) {
        val target = focusVerse ?: scrollVerse ?: return@LaunchedEffect
        val i = verses.indexOfFirst { it.number == target }
        // Under the banner the list starts beneath the compact bar: clear it as the Catechism does.
        if (i >= 0) {
            listState.scrollToItem(leading + i, -with(density) { (if (showHeader) top + 72.dp else 96.dp).roundToPx() })
            // A jump is not a drag: tell the scaffold the banner is gone so its compact bar shows.
            if (showHeader) jumpDispatcher.dispatchPostScroll(consumed = Offset(0f, -1_000_000f), available = Offset.Zero, source = NestedScrollSource.UserInput)
        }
    }
    // The page follows the verse being read.
    LaunchedEffect(playingIndex) {
        val i = playingIndex ?: return@LaunchedEffect
        if (i in verses.indices) listState.animateScrollToItem(leading + i, -with(density) { 140.dp.roundToPx() })
    }
    // Remember the exact verse at the top of the page for "Continue reading".
    LaunchedEffect(listState, verses) {
        snapshotFlow { listState.firstVisibleItemIndex }.collect { index ->
            val verse = verses.getOrNull(verseIndexForVisibleItem(index, leading, verses.size) ?: return@collect) ?: return@collect
            BibleReaderStore.saveVerse(context, book.id, chapterNumber, verse.number)
        }
    }

    // Chrome steps aside while reading down and returns on the way up, at the
    // ends of the chapter, while listening, and always for TalkBack users.
    val touchExploration = remember {
        (context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager)?.isTouchExplorationEnabled == true
    }
    var chromeShown by remember { mutableStateOf(true) }
    val connection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y < -8f) chromeShown = false else if (available.y > 8f) chromeShown = true
                return Offset.Zero
            }
        }
    }
    val atEnd by remember { derivedStateOf { !listState.canScrollForward } }
    val atTop by remember { derivedStateOf { listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset < 40 } }
    val showChrome = chromeShown || atEnd || atTop || touchExploration || listening
    val progress by remember(chapterNumber, chapterCount) {
        derivedStateOf {
            val info = listState.layoutInfo
            val total = info.totalItemsCount.coerceAtLeast(1)
            val within = if (!listState.canScrollForward) 1f else {
                val first = info.visibleItemsInfo.firstOrNull()
                val partial = if (first != null && first.size > 0) listState.firstVisibleItemScrollOffset.toFloat() / first.size else 0f
                ((listState.firstVisibleItemIndex + partial) / total).coerceIn(0f, 1f)
            }
            ((chapterNumber - 1) + within) / chapterCount
        }
    }

    Box(modifier.fillMaxSize().nestedScroll(connection, jumpDispatcher)) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().landscapeTopFade(active = listState.canScrollBackward).testTag("bible_reader"),
            contentPadding = PaddingValues(top = if (showHeader || appIsLandscapePhone()) 0.dp else top + 4.dp, bottom = readerBarHeight + 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item(key = "opening") {
                val edition = LocalBibleEditionLabel.current
                val openChooser = LocalOpenBibleChooser.current
                if (showHeader) {
                    AppDetailHeader(
                        title = "${book.shortName(currentLanguage)} $chapterNumber",
                        titleTag = "bible_reader_title"
                    )
                }
                if (appIsLandscapePhone() && !showHeader) {
                    // Landscape phone: the shared detail header (eyebrow over title2), the edition chooser at its end.
                    // The book summary lives in the references panel beside the text.
                    AppDetailHeader(
                        title = currentLanguage.pick("Capítulo $chapterNumber", "Chapter $chapterNumber", "Capítulo $chapterNumber"),
                        eyebrow = book.name.get(currentLanguage),
                        titleTag = "bible_reader_title",
                        actions = {
                            Row(
                                Modifier
                                    .clickable(role = Role.Button, onClickLabel = currentLanguage.pick("Elegir Biblia", "Choose a Bible", "Escolher Bíblia"), onClick = openChooser)
                                    .testTag("bible_active_edition")
                                    .heightIn(min = 48.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(edition, style = styles.footnote, color = p.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.widthIn(max = 200.dp))
                                Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = null, tint = p.textSecondary, modifier = Modifier.size(18.dp))
                            }
                        }
                    )
                    if (chapterNumber == 1 && book.isDeuterocanonical) Column(Modifier.widthIn(max = sheetWidth).fillMaxWidth().padding(horizontal = ReadingInset, vertical = 4.dp)) { DeuteroNote(currentLanguage) }
                } else {
                    Row(Modifier.widthIn(max = sheetWidth).fillMaxWidth().padding(horizontal = ReadingInset), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            edition, style = styles.footnote, color = p.textSecondary,
                            // The touch target is the whole 48 dp band: click and tag come before the sizing that centres the text.
                            modifier = Modifier
                                .clickable(role = Role.Button, onClickLabel = currentLanguage.pick("Elegir Biblia", "Choose a Bible", "Escolher Bíblia"), onClick = openChooser)
                                .testTag("bible_active_edition")
                                .heightIn(min = 48.dp).wrapContentHeight(Alignment.CenterVertically)
                        )
                        Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = null, tint = p.textSecondary, modifier = Modifier.size(18.dp))
                    }
                    ChapterOpening(book, chapterNumber, chapterCount, currentLanguage, titled = !showHeader, maxWidth = sheetWidth)
                }
            }
            if (verses.isEmpty()) {
                item(key = "empty") {
                    AppEmptyState(
                        title = currentLanguage.pick("Capítulo no disponible", "Chapter unavailable", "Capítulo não disponível"),
                        body = currentLanguage.pick(
                            "Este capítulo no está disponible en la edición seleccionada.",
                            "This chapter is not available in the selected edition.",
                            "Este capítulo não está disponível na edição selecionada."
                        ),
                        icon = Icons.Outlined.AutoStories
                    )
                    if (next != null) {
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            AppSecondaryCapsule(
                                label = currentLanguage.pick("Capítulo siguiente", "Next chapter", "Próximo capítulo"),
                                onClick = { onNavigate(next.first, next.second) }
                            )
                        }
                    }
                }
            } else {
                itemsIndexed(verses, key = { _, v -> v.number }) { index, verse ->
                    ReaderVerse(
                        verse = verse,
                        position = positionOf(index, verses.size),
                        sheetWidth = sheetWidth,
                        text = verse.text.get(currentLanguage),
                        marked = verse.number == focusVerse || verse.number == selectedVerse,
                        reading = index == playingIndex,
                        currentLanguage = currentLanguage,
                        onClick = { onVerseClick(verse) }
                    )
                }
                item(key = "end") {
                    Text(
                        currentLanguage.pick(
                            "${book.shortName(currentLanguage)} $chapterNumber · ${verses.size} versículos",
                            "${book.shortName(currentLanguage)} $chapterNumber · ${verses.size} verses",
                            "${book.shortName(currentLanguage)} $chapterNumber · ${verses.size} versículos"
                        ),
                        style = styles.footnote,
                        color = p.textSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(top = 28.dp, bottom = 8.dp)
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = showChrome,
            enter = slideInVertically(tween(260)) { it / 2 } + fadeIn(tween(220)),
            exit = slideOutVertically(tween(260)) { it / 2 } + fadeOut(tween(200)),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            ReaderBar(
                book = book,
                chapterNumber = chapterNumber,
                chapterCount = chapterCount,
                progress = progress,
                currentLanguage = currentLanguage,
                listening = listening,
                preparing = com.example.ui.components.rememberVoicePreparing(speech.tts, listening),
                canListen = speech.available && verses.isNotEmpty(),
                previous = previous,
                next = next,
                pulseNext = atEnd && next != null && verses.isNotEmpty(),
                onPrevious = { previous?.let { onNavigate(it.first, it.second) } },
                onNext = { next?.let { onNavigate(it.first, it.second) } },
                onListen = {
                    if (listening) speech.pause()
                    else {
                        val firstVisible = (listState.firstVisibleItemIndex - leading).coerceAtLeast(0)
                        val from = if (speech.owner == owner) speech.index ?: firstVisible else firstVisible
                        speech.play(
                            owner, verses.map { it.text.get(currentLanguage) }, from.coerceAtMost(verses.lastIndex),
                            "${book.name.get(currentLanguage)} $chapterNumber"
                        )
                    }
                },
                onChooseChapter = onChooseChapter,
                onOpenText = onOpenText,
                bookmarkVerse = { verses.getOrNull(listState.firstVisibleItemIndex - leading)?.number },
                modifier = Modifier
                    .onSizeChanged { readerBarHeight = with(density) { it.height.toDp() } }
                    .padding(bottom = bottomInset + 12.dp)
            )
        }
    }
}

/** The head of a chapter: book, chapter, and on the first chapter what the book is. */
@Composable
private fun ChapterOpening(
    book: BibleBook,
    chapterNumber: Int,
    chapterCount: Int,
    currentLanguage: AppLanguage,
    /** False under the common banner, which already carries the title. */
    titled: Boolean = true,
    maxWidth: Dp = Dp.Unspecified
) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    val phone = appIsLandscapePhone()
    Column(
        Modifier.widthIn(max = maxWidth).fillMaxWidth()
            .padding(horizontal = ReadingInset).padding(top = if (titled && !phone) 12.dp else 4.dp, bottom = if (phone) 12.dp else if (titled) 22.dp else 16.dp)
    ) {
        if (titled) {
            Text(book.name.get(currentLanguage), style = styles.eyebrow, color = p.textSecondary)
            Spacer(Modifier.height(2.dp))
            Text(
                currentLanguage.pick("Capítulo $chapterNumber", "Chapter $chapterNumber", "Capítulo $chapterNumber"),
                style = if (phone) styles.title2 else styles.title1,
                color = p.textPrimary,
                modifier = Modifier.semantics { heading() }
            )
        }
        if (chapterNumber == 1) {
            Spacer(Modifier.height(if (phone) 6.dp else if (titled) 12.dp else 4.dp))
            Text(book.summary.get(currentLanguage), style = if (phone) styles.footnote else styles.callout, color = p.textSecondary)
            if (book.isDeuterocanonical) {
                Spacer(Modifier.height(12.dp))
                DeuteroNote(currentLanguage)
            }
        }
    }
}

@Composable
private fun DeuteroNote(currentLanguage: AppLanguage) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    Column {
        Box(
            Modifier.background(p.sunken, RoundedCornerShape(percent = 50))
                .padding(horizontal = 10.dp, vertical = 3.dp)
        ) {
            Text(
                currentLanguage.pick("Libro deuterocanónico", "Deuterocanonical book", "Livro deuterocanônico"),
                style = styles.caption, color = p.textPrimary
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            currentLanguage.pick(
                "Conservado en el canon católico desde los Concilios de Roma (382) e Hipona (393).",
                "Preserved in the Catholic Canon since the Councils of Rome (382) & Hippo (393).",
                "Conservado no cânon católico desde os Concílios de Roma (382) e Hipona (393)."
            ),
            style = styles.footnote, color = p.textSecondary
        )
    }
}

/**
 * One verse at reading measure: the number a quiet superscript, the text in
 * the reader's face. A verse with a patristic gloss carries a small season
 * dot in the margin; a marked verse (followed, searched, being read) a soft
 * wash behind it.
 */
@Composable
private fun ReaderVerse(
    verse: BibleVerse,
    position: GroupPosition,
    sheetWidth: Dp,
    text: String,
    marked: Boolean,
    reading: Boolean,
    currentLanguage: AppLanguage,
    onClick: () -> Unit
) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    val density = LocalDensity.current
    val season = p.accent
    val base = styles.reading
    val body = remember(verse.number, text, base, p) {
        buildAnnotatedString {
            withStyle(
                SpanStyle(
                    fontSize = base.fontSize * 0.6f,
                    baselineShift = BaselineShift.Superscript,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.Default,
                    letterSpacing = 0.sp,
                    color = p.accent
                )
            ) { append(verse.number.toString()) }
            append(" ")
            append(text)
        }
    }
    val wash = when {
        reading -> p.textPrimary.copy(alpha = if (design.isDark) 0.10f else 0.07f)
        marked -> p.textPrimary.copy(alpha = if (design.isDark) 0.08f else 0.055f)
        else -> Color.Transparent
    }
    val hasGloss = verse.commentary != null
    // One opaque reading sheet across the chapter: each verse is a slice of it.
    val first = position == GroupPosition.First || position == GroupPosition.Single
    val last = position == GroupPosition.Last || position == GroupPosition.Single
    Box(
        Modifier
            .widthIn(max = sheetWidth)
            .groupedItem(position)
            .padding(horizontal = SheetInset - 10.dp)
            .padding(top = if (first) (if (appIsLandscapePhone()) 4.dp else 18.dp) else 0.dp, bottom = if (last) 18.dp else 0.dp)
    ) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(wash)
            .clickable(
                onClickLabel = currentLanguage.pick("Referencias y comentario", "References and commentary", "Referências e comentário"),
                role = Role.Button,
                onClick = onClick
            )
            .semantics {
                if (hasGloss) stateDescription = currentLanguage.pick("Con comentario patrístico", "Has patristic commentary", "Com comentário patrístico")
            }
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .testTag("verse_${verse.number}")
    ) {
        Text(text = body, style = base, color = p.textPrimary)
        if (hasGloss) {
            val firstLine = with(density) { (base.lineHeight.takeIf { it.isSpecified } ?: base.fontSize).toDp() }
            AppSeasonDot(
                season,
                Modifier.offset(x = (-8).dp, y = firstLine / 2 - 2.5.dp),
                size = 5.dp
            )
        }
    }
    }
}

/**
 * The reader's controls on one glass capsule within thumb reach: previous,
 * the chapter (with the book's progress under it), listen, text, next.
 */
@Composable
private fun ReaderBar(
    book: BibleBook,
    chapterNumber: Int,
    chapterCount: Int,
    progress: Float,
    currentLanguage: AppLanguage,
    listening: Boolean,
    canListen: Boolean,
    previous: Pair<BibleBook, Int>?,
    next: Pair<BibleBook, Int>?,
    pulseNext: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onListen: () -> Unit,
    onChooseChapter: () -> Unit,
    onOpenText: () -> Unit,
    bookmarkVerse: () -> Int?,
    modifier: Modifier = Modifier,
    /** A voice has been awaited for 250 ms: Listen says «Preparing voice…» and still pauses at once. */
    preparing: Boolean = false
) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    val shape = RoundedCornerShape(percent = 50)
    val pulse = remember { Animatable(1f) }
    LaunchedEffect(pulseNext, design.reduceMotion) {
        pulse.snapTo(1f)
        if (pulseNext && !design.reduceMotion) {
            pulse.animateTo(1.14f, tween(160))
            pulse.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = 500f))
        }
    }
    val chapterLabel = currentLanguage.pick("Cap. $chapterNumber / $chapterCount", "Ch. $chapterNumber / $chapterCount", "Cap. $chapterNumber / $chapterCount")
    fun place(target: Pair<BibleBook, Int>?) = target?.let { "${it.first.shortName(currentLanguage)} ${it.second}" } ?: ""

    // The shared readers' bar (AppReadingBar): Escuchar in gold, Aa, and the chapter controls on either side.
    val inlineInsets = if (LocalConfiguration.current.screenWidthDp <= 380) 2.dp else 8.dp
    com.example.ui.design.AppReadingBar(
        textLabel = currentLanguage.pick("Texto: tamaño y tipo de letra", "Text: size and typeface", "Texto: tamanho e tipo de letra"),
        onText = onOpenText,
        modifier = modifier,
        textTag = "bible_reader_text_button",
        onListen = if (canListen) onListen else null,
        listening = listening,
        listenLabel = currentLanguage.pick("Escuchar el capítulo", "Listen to the chapter", "Ouvir o capítulo"),
        pauseLabel = currentLanguage.pick("Pausar la lectura", "Pause reading", "Pausar a leitura"),
        listenTag = "bible_reader_listen",
        listenPreparing = if (preparing && listening) com.example.ui.components.preparingVoiceLabel(currentLanguage) else null,
        third = {
            val bookName = book.name.get(currentLanguage)
            fun title(verse: Int?) = verse?.let { citationOf(bookName, chapterNumber, it, currentLanguage) }
                ?: "$bookName $chapterNumber"
            val latestVerse by rememberUpdatedState(bookmarkVerse)
            val targetVerse by remember { derivedStateOf { latestVerse() } }
            ReadingBookmarkButton(
                ReadingReference.Bible(book.id, chapterNumber), title(targetVerse), title(null), currentLanguage,
                savedTargetLabel = { title((it as? ReadingReference.Bible)?.verse) },
                bookmarkAtTap = {
                    val verse = bookmarkVerse()
                    ReadingReference.Bible(book.id, chapterNumber, verse) to title(verse)
                }
            )
        },
        start = {
            BarGlyph(
                onClick = onPrevious,
                enabled = previous != null,
                description = currentLanguage.pick("Capítulo anterior: ", "Previous chapter: ", "Capítulo anterior: ") + place(previous),
                tag = "prev_chapter_button"
            ) { tint -> Icon(Icons.AutoMirrored.Outlined.ArrowBackIos, null, tint = tint, modifier = Modifier.size(18.dp).offset(x = 3.dp)) }
        },
        center = {
            // The chapter, which opens the chapter sheet, over the book's progress.
            Column(
                Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(role = Role.Button, onClick = onChooseChapter)
                    .semantics {
                        contentDescription = currentLanguage.pick(
                            "Elegir capítulo. ${book.name.get(currentLanguage)}, capítulo $chapterNumber de $chapterCount",
                            "Choose chapter. ${book.name.get(currentLanguage)}, chapter $chapterNumber of $chapterCount",
                            "Escolher capítulo. ${book.name.get(currentLanguage)}, capítulo $chapterNumber de $chapterCount"
                        )
                    }
                    .testTag("choose_chapter_header_button")
                    .padding(horizontal = inlineInsets),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FittedPlace(
                        full = "${book.shortName(currentLanguage)} $chapterNumber",
                        short = "${book.abbreviation} $chapterNumber",
                        style = styles.subhead.copy(fontWeight = FontWeight.SemiBold),
                        compactStyle = styles.footnote.copy(fontWeight = FontWeight.SemiBold),
                        color = p.textPrimary,
                        modifier = Modifier.weight(1f, fill = false).testTag("bible_reader_chapter_title")
                    )
                    Spacer(Modifier.width(2.dp))
                    Icon(Icons.Outlined.KeyboardArrowDown, null, tint = p.textSecondary, modifier = Modifier.size(16.dp))
                }
                Spacer(Modifier.height(6.dp))
                AppProgressBar(
                    progress = progress,
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .semantics {
                            contentDescription = chapterLabel
                            stateDescription = currentLanguage.pick("Progreso en el libro", "Progress through the book", "Progresso no livro")
                        }
                        .testTag("bible_reader_progress"),
                    color = p.accent,
                    track = p.separator,
                    height = 3.dp
                )
            }
        },
        end = {
            Box(Modifier.graphicsLayer { scaleX = pulse.value; scaleY = pulse.value }) {
                BarGlyph(
                    onClick = onNext,
                    enabled = next != null,
                    description = currentLanguage.pick("Capítulo siguiente: ", "Next chapter: ", "Próximo capítulo: ") + place(next),
                    tag = "next_chapter_button"
                ) { tint -> Icon(Icons.AutoMirrored.Outlined.ArrowForwardIos, null, tint = tint, modifier = Modifier.size(18.dp)) }
            }
        }
    )
}

@Composable
private fun BarGlyph(
    onClick: () -> Unit,
    enabled: Boolean,
    description: String,
    tag: String,
    content: @Composable (Color) -> Unit
) {
    val p = LocalAppDesign.current.palette
    Box(
        Modifier
            .size(48.dp)
            .lumenPress(onClick, 0.9f, enabled = enabled)
            .semantics { contentDescription = description }
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        content(if (enabled) p.textPrimary else p.inkQuiet.copy(alpha = 0.6f))
    }
}

/** A full title when it fits, then the abbreviation, with compact type for long chapter numbers. */
@Composable
private fun FittedPlace(full: String, short: String, style: TextStyle, compactStyle: TextStyle, color: Color, modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer()
    BoxWithConstraints(modifier) {
        val (label, labelStyle) = remember(measurer, full, short, style, compactStyle, constraints.maxWidth) {
            fun fits(label: String) = measurer.measure(label, style, maxLines = 1).size.width <= constraints.maxWidth
            when {
                fits(full) -> full to style
                fits(short) -> short to style
                else -> short to compactStyle
            }
        }
        Text(label, style = labelStyle, color = color, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/**
 * The chapter sheet: every chapter of the book one tap away, and the whole
 * canon under "Libros", so moving from Génesis 3 to Mateo 5 never leaves the
 * reader.
 */
@Composable
private fun ChapterSheet(
    book: BibleBook,
    chapterNumber: Int,
    currentLanguage: AppLanguage,
    countOf: (String) -> Int,
    onSelect: (BibleBook, Int) -> Unit,
    onDismiss: () -> Unit
) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    var pickerBook by remember { mutableStateOf(book) }
    var tab by remember { mutableIntStateOf(0) }
    val count = remember(pickerBook.id) { countOf(pickerBook.id).coerceAtLeast(1) }
    val counts = remember {
        BibleData.catholicCanonBooks.mapNotNull { b -> countOf(b.id).takeIf { it > 0 }?.let { b.id to it } }.toMap()
    }

    AppSheet(onDismiss = onDismiss, tag = "bible_chapter_sheet") {
        Column(Modifier.padding(horizontal = 24.dp)) {
            Text(pickerBook.name.get(currentLanguage), style = styles.title2, color = p.textPrimary)
            Spacer(Modifier.height(2.dp))
            Text(
                currentLanguage.pick("$count capítulos", "$count chapters", "$count capítulos") +
                    if (pickerBook.isDeuterocanonical) " · " + currentLanguage.pick("Deuterocanónico", "Deuterocanonical", "Deuterocanônico") else "",
                style = styles.footnote, color = p.textSecondary
            )
            Spacer(Modifier.height(8.dp))
            Text(pickerBook.summary.get(currentLanguage), style = styles.subhead, color = p.textSecondary)
        }
        Spacer(Modifier.height(18.dp))
        AppSegmentedTabs(
            options = listOf(
                currentLanguage.pick("Capítulos", "Chapters", "Capítulos"),
                currentLanguage.pick("Libros", "Books", "Livros")
            ),
            selectedIndex = tab,
            onSelect = { tab = it }
        )
        Spacer(Modifier.height(18.dp))
        if (tab == 0) {
            val columns = 6
            val sheetBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 24.dp
            Column(Modifier.padding(start = design.spacing.gutter, end = design.spacing.gutter, bottom = sheetBottom), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                (1..count).chunked(columns).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        row.forEach { n ->
                            val current = pickerBook.id == book.id && n == chapterNumber
                            Box(
                                Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .then(
                                        if (current) Modifier.clip(CircleShape).background(p.brand)
                                        else Modifier.lumenGlass(CircleShape, lifted = false)
                                    )
                                    .clip(CircleShape)
                                    .clickable(role = Role.Button) { onSelect(pickerBook, n) }
                                    .semantics {
                                        contentDescription = currentLanguage.pick("Capítulo $n", "Chapter $n", "Capítulo $n")
                                        selected = current
                                    }
                                    .testTag("chapter_cell_$n"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "$n",
                                    style = styles.subhead.copy(fontWeight = if (current) FontWeight.SemiBold else FontWeight.Medium),
                                    color = if (current) p.onBrand else p.textPrimary
                                )
                            }
                        }
                        repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        } else {
            BibleData.catholicCanonBooks.groupBy { it.testament }.forEach { (testament, books) ->
                Text(
                    if (testament == Testament.OLD) currentLanguage.pick("Antiguo Testamento", "Old Testament", "Antigo Testamento")
                    else currentLanguage.pick("Nuevo Testamento", "New Testament", "Novo Testamento"),
                    style = styles.footnote, color = p.textSecondary,
                    modifier = Modifier.padding(start = design.spacing.gutter + 18.dp, top = 8.dp, bottom = 8.dp)
                )
                AppListGroup {
                    books.forEach { b ->
                        AppListRow(
                            title = b.name.get(currentLanguage),
                            trailingText = "${counts[b.id] ?: b.chaptersCount}",
                            selected = b.id == pickerBook.id,
                            onClick = {
                                pickerBook = b
                                tab = 0
                            },
                            modifier = Modifier.testTag("sheet_book_${b.id}")
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
            Spacer(Modifier.height(WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 24.dp))
        }
        Spacer(Modifier.height(12.dp))
    }
}

/** "Aa": the reader's size, face and line spacing, applied live behind the sheet. */
@Composable
private fun TextSettingsSheet(
    settings: ReaderSettings,
    currentLanguage: AppLanguage,
    onChange: (ReaderSettings) -> Unit,
    onDismiss: () -> Unit
) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    val base = LocalAppTextStyles.current.reading
    val capsule = RoundedCornerShape(percent = 50)
    val steps = ((MaxFontScale - MinFontScale) / FontScaleStep).toInt() + 1
    val step = ((settings.scale - MinFontScale) / FontScaleStep).let { kotlin.math.round(it).toInt() }.coerceIn(0, steps - 1)

    AppSheet(
        onDismiss = onDismiss,
        title = currentLanguage.pick("Texto", "Text", "Texto"),
        tag = "bible_reader_text_sheet"
    ) {
        SheetLabel(currentLanguage.pick("Tamaño", "Size", "Tamanho"))
        Row(Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            val smaller = settings.scale > MinFontScale + 0.01f
            val larger = settings.scale < MaxFontScale - 0.01f
            Box(
                Modifier.weight(1f).height(52.dp)
                    .lumenGlass(capsule, lifted = false)
                    .lumenPress({ if (smaller) onChange(settings.copy(scale = (settings.scale - FontScaleStep).coerceAtLeast(MinFontScale))) }, 0.96f, enabled = smaller)
                    .semantics { contentDescription = currentLanguage.pick("Reducir el tamaño del texto", "Decrease text size", "Diminuir o tamanho do texto") }
                    .testTag("bible_reader_font_smaller"),
                contentAlignment = Alignment.Center
            ) { Text("A", style = styles.callout, color = if (smaller) p.textPrimary else p.inkQuiet) }
            Box(
                Modifier.weight(1f).height(52.dp)
                    .lumenGlass(capsule, lifted = false)
                    .lumenPress({ if (larger) onChange(settings.copy(scale = (settings.scale + FontScaleStep).coerceAtMost(MaxFontScale))) }, 0.96f, enabled = larger)
                    .semantics { contentDescription = currentLanguage.pick("Aumentar el tamaño del texto", "Increase text size", "Aumentar o tamanho do texto") }
                    .testTag("bible_reader_font_larger"),
                contentAlignment = Alignment.Center
            ) { Text("A", style = styles.title2, color = if (larger) p.textPrimary else p.inkQuiet) }
        }
        Spacer(Modifier.height(12.dp))
        Row(
            Modifier.fillMaxWidth().semantics { contentDescription = "${(settings.scale * 100).toInt()} %" },
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
        ) {
            repeat(steps) { i ->
                Box(Modifier.size(6.dp).clip(CircleShape).background(if (i <= step) p.textPrimary else p.separator))
            }
        }

        Spacer(Modifier.height(22.dp))
        SheetLabel(currentLanguage.pick("Tipo de letra", "Typeface", "Tipo de letra"))
        Row(
            Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter).testTag("bible_reader_font_choice"),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ReaderFontChoice.entries.forEach { choice ->
                val selectedChoice = choice == settings.font
                val family = choice.family(base.fontFamily, design.language)
                val tile = RoundedCornerShape(20.dp)
                Column(
                    Modifier.weight(1f).height(88.dp)
                        .then(if (selectedChoice) Modifier.clip(tile).background(p.brand) else Modifier.lumenGlass(tile, lifted = false))
                        .clip(tile)
                        .clickable(role = Role.RadioButton) { onChange(settings.copy(font = choice)) }
                        .semantics { selected = selectedChoice }
                        .testTag("bible_reader_font_${choice.name}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("Aa", style = styles.title1.copy(fontFamily = family), color = if (selectedChoice) p.onBrand else p.textPrimary)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        choice.label(currentLanguage),
                        style = styles.caption,
                        color = if (selectedChoice) p.onBrand else p.textSecondary,
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(Modifier.height(22.dp))
        SheetLabel(currentLanguage.pick("Interlineado", "Line spacing", "Entrelinha"))
        AppSegmentedTabs(
            options = listOf(
                currentLanguage.pick("Compacto", "Compact", "Compacto"),
                currentLanguage.pick("Normal", "Normal", "Normal"),
                currentLanguage.pick("Amplio", "Relaxed", "Amplo")
            ),
            selectedIndex = settings.spacing,
            onSelect = { onChange(settings.copy(spacing = it)) },
            modifier = Modifier.testTag("bible_reader_spacing")
        )
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun SheetLabel(text: String) {
    val design = LocalAppDesign.current
    Text(
        text,
        style = LocalAppTextStyles.current.footnote,
        color = design.palette.textSecondary,
        modifier = Modifier.padding(start = design.spacing.gutter + 18.dp, end = design.spacing.gutter, bottom = 8.dp)
    )
}

// --------------------------------------------------------------- daily missal

/** A short name for a lesson, for the jump chips; long Vatican headings stay in the body. */
private fun shortLessonLabel(heading: String, readingOrdinal: Int, language: AppLanguage): String {
    val h = heading.lowercase()
    return when {
        "evangel" in h || "gospel" in h -> language.pick("Evangelio", "Gospel", "Evangelho")
        "salmo" in h || "psalm" in h || "responsorial" in h -> language.pick("Salmo", "Psalm", "Salmo")
        "cántico" in h || "canticle" in h || "cântico" in h -> language.pick("Cántico", "Canticle", "Cântico")
        "aleluya" in h || "alleluia" in h || "aleluia" in h || "aclamaci" in h || "acclamation" in h ->
            language.pick("Aleluya", "Alleluia", "Aleluia")
        "secuencia" in h || "sequence" in h || "sequência" in h -> language.pick("Secuencia", "Sequence", "Sequência")
        readingOrdinal == 1 -> language.pick("1.ª lectura", "1st reading", "1.ª leitura")
        readingOrdinal == 2 -> language.pick("2.ª lectura", "2nd reading", "2.ª leitura")
        else -> heading.split(' ').take(2).joinToString(" ")
    }
}

private fun MassReadingsProvider.label(language: AppLanguage): String = when (this) {
    MassReadingsProvider.LECTURAS_DEL_DIA -> language.pick("Lecturas del Día · España (CEE)", "Lecturas del Día · Spain (CEE)", "Lecturas del Día · Espanha (CEE)")
    MassReadingsProvider.AVE -> language.pick("Ave · Estados Unidos", "Ave · United States", "Ave · Estados Unidos")
    MassReadingsProvider.LITURGIA_DIARIA -> language.pick("Liturgia Diária · Brasil", "Liturgia Diária · Brazil", "Liturgia Diária · Brasil")
}

@Composable
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
internal fun DailyMissalView(
    header: LazyListScope.() -> Unit,
    reading: DailyMassReading,
    date: com.example.data.liturgy.CalendarDate,
    calendarMatches: Boolean,
    currentLanguage: AppLanguage,
    speech: SpeechQueue,
    contentPadding: PaddingValues,
    resolvePassage: ((String) -> String?)? = null,
    headerItems: Int = 0,
    rules: com.example.data.liturgy.CalendarRules = com.example.data.liturgy.CalendarRules(),
    gospelStore: MassGospelStore? = null,
    guidePrayers: () -> List<com.example.data.models.VaticanPrayer> = { emptyList() },
    bibleEditionId: String? = null,
    /** See `BibleScreen`: a request number (0 = none) to open at the Gospel once the readings have settled. */
    gospelRequest: Int = 0,
    /** False while [reading] is still the placeholder of a day whose bundled readings are loading. */
    readingReady: Boolean = true,
    /** MISA-05: today's evening Mass is already the next day's; opens those readings. Null shows no note. */
    onShowTomorrow: (() -> Unit)? = null,
    /** Set while [date] is the next day's: back to today's readings. */
    onShowToday: (() -> Unit)? = null,
    onOpenBible: ((com.example.data.liturgy.ScriptureReference) -> Unit)? = null
) {
    // A01 requests are consumed once, even across midnight. The reader and its sheet, however,
    // belong to one liturgical date: do not reuse a lazy row, scroll position or dialog from yesterday.
    var gospelHandled by rememberSaveable { mutableIntStateOf(0) }
    androidx.compose.runtime.key(date) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    val context = LocalContext.current
    val listState = rememberLazyListState()

    val isoToday = "%04d-%02d-%02d".format(java.util.Locale.ROOT, date.year, date.month, date.day)
    val scope = rememberCoroutineScope()
    val localDate = java.time.LocalDate.of(date.year, date.month, date.day)
    val store = LocalPreferencesStore.current
    var previewPreference by rememberSaveable { mutableStateOf(MassReadingPreference.VATICAN) }
    val storedPreference = store?.massReadingPreference?.collectAsState(null)?.value
    val preference = storedPreference ?: if (store == null) previewPreference else MassReadingPreference.VATICAN
    val preferenceKnown = store == null || storedPreference != null
    val selectionKey = remember(date, rules, currentLanguage, bibleEditionId, preference) {
        MassSelectionKey(date, rules, currentLanguage, bibleEditionId, preference)
    }
    var attempt by remember(currentLanguage, isoToday) { mutableIntStateOf(0) }
    val requiresSecond = date.isSunday || !reading.secondReadingRef.isNullOrBlank()
    var showLocalSelection by rememberSaveable(isoToday) { mutableStateOf(false) }

    val bundledLessons = listOf(
        MassSection(currentLanguage.pick("Primera lectura", "First Reading", "Primeira Leitura"), reading.firstReadingRef, reading.firstReadingText.get(currentLanguage)),
        MassSection(currentLanguage.pick("Salmo para la lectura personal", "Psalm for personal reading", "Salmo para leitura pessoal"),
            reading.responsorialPsalmRef, reading.responsorialPsalmText.get(currentLanguage)),
        MassSection(currentLanguage.pick("Segunda lectura", "Second Reading", "Segunda Leitura"), reading.secondReadingRef.orEmpty(), reading.secondReadingText?.get(currentLanguage).orEmpty()),
        MassSection(currentLanguage.pick("Santo Evangelio", "Holy Gospel", "Santo Evangelho"), reading.gospelRef, reading.gospelText.get(currentLanguage))
    ).filter { it.citation.isNotBlank() || it.text.isNotBlank() }
    val feeds = rememberMassFeeds(selectionKey, calendarMatches, requiresSecond, bundledLessons, gospelStore, attempt, resolvePassage)
    val vaticanResult = feeds.vaticanResult
    val vatican = (vaticanResult as? ReadingsResult.Success)?.readings?.takeIf { it.isFor(selectionKey) }
    val vaticanSections = vatican?.sections.orEmpty()
    val api = feeds.api
    val resolution = feeds.resolution
    val sourced = resolution.sections
    val origins = sourced.map { it.origin }.toSet()
    val usesApi = MassReadingOrigin.API in origins
    val usesVatican = MassReadingOrigin.VATICAN in origins
    val online = usesApi || usesVatican
    val showLocalNote = online && resolution.evidence == MassEvidence.UNCONFIRMED
    val waiting = feeds.waiting
    val loading = waiting && sourced.isEmpty()
    val offline = !waiting && !online && !resolution.rejectedSource
    val lessons = sourced.map { it.section }
    val readInBible = currentLanguage.pick("Leer en la Biblia", "Read in the Bible", "Ler na Bíblia")
    fun bibleAction(section: SourcedMassSection): (() -> Unit)? {
        val open = onOpenBible ?: return null
        val target = massBibleLocation(section, currentLanguage, bibleEditionId) ?: return null
        return { open(target) }
    }
    val provider = api?.provider
    val providerName = provider?.label(currentLanguage)
    val vaticanPage = vatican?.link ?: VaticanGospelFetcher.pageUrl(currentLanguage, localDate)
    val romanCalendarLabel = currentLanguage.pick("Calendario romano general", "General Roman Calendar", "Calendário Romano Geral")
    val localCalendarLabel = currentLanguage.pick("Calendario de tu país (traslados elegidos)",
        "Your country's calendar (selected transfers)", "Calendário do seu país (transferências escolhidas)")
    val includedSourceName = currentLanguage.pick("Selecciones bíblicas incluidas", "Bundled Scripture selections", "Seleções bíblicas incluídas")
    val cachedLabel = currentLanguage.pick("caché del día", "cached for this date", "cache do dia")
    val commentaryReadings = vatican?.commentarySections ?: vaticanSections
    val mismatch = remember(lessons, commentaryReadings, currentLanguage, usesVatican, calendarMatches) {
        (!usesVatican && (!calendarMatches || commentaryReadings.isEmpty())) ||
            differentMassGospels(lessons, commentaryReadings, currentLanguage)
    }
    fun openPage(url: String) {
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
    }
    val shortLabels = remember(lessons, currentLanguage) {
        var ordinal = 0
        lessons.map { l ->
            val h = l.heading.lowercase()
            val isReading = listOf("evangel", "gospel", "salmo", "psalm", "responsorial", "alelu", "allelu", "aclam", "acclam", "secuencia", "sequence", "sequência", "canticle", "cántico", "cântico")
                .none { it in h }
            if (isReading) ordinal++
            shortLessonLabel(l.heading, if (isReading) ordinal else 0, currentLanguage)
        }
    }

    val owner = "mass:$isoToday:${currentLanguage.code}:${selectionKey.day.celebration.id}:${selectionKey.day.sundayCycle}:$bibleEditionId:$preference"
    val speechSegments = lessons.map { listOf(it.heading, it.citation, it.text).filter(String::isNotBlank).joinToString(". ") }
    LaunchedEffect(owner, preference, speechSegments, waiting, readingReady, preferenceKnown) {
        // Recreated while reading: wait for the same list to be back before judging that it changed.
        if (speech.settling && (!preferenceKnown || speech.owner == owner && (waiting || !readingReady))) return@LaunchedEffect
        speech.settling = false
        if (speech.owner?.startsWith("mass:") == true && (speech.owner != owner || speech.segments != speechSegments)) speech.stop()
    }
    val listening = speech.isPlaying(owner)
    val massPreparing = com.example.ui.components.rememberVoicePreparing(speech.tts, listening)
    val playingLesson = if (speech.owner == owner) speech.index else null
    val seasonColor = lumenLiturgicalColor(reading.liturgicalSeason.get(AppLanguage.EN), reading.liturgicalColorHex)
    // The liturgical colour stays on the season dot; the rubric (℟) takes the accent, as every reader's numbers do.
    val rubric = SpanStyle(color = p.accent, fontWeight = FontWeight.SemiBold)
    val sheetWidth = readingSheetWidth()

    // The jump chips scroll to a reading by index: derive it from the rows the list paints before lesson_0.
    val serviceGuidance = remember(date) { LiturgicalServiceGuidance.forDate(date) }
    val goodFriday = remember(date) { LiturgicalServiceGuidance.isGoodFriday(date) }
    val holySaturday = selectionKey.day.lectionaryKey == "holy_saturday_no_daytime_mass"
    val celebrationHeading = when {
        goodFriday -> currentLanguage.pick("Celebración de la Pasión del Señor", "Celebration of the Passion of the Lord", "Celebração da Paixão do Senhor")
        holySaturday -> currentLanguage.pick("Sábado Santo", "Holy Saturday", "Sábado Santo")
        onShowToday != null && date.isSunday -> currentLanguage.pick("Misa del domingo", "Sunday Mass", "Missa do domingo")
        onShowToday != null -> currentLanguage.pick("Misa de mañana", "Tomorrow's Mass", "Missa de amanhã")
        else -> currentLanguage.pick("Misa de hoy", "Today's Mass", "Missa de hoje")
    }
    val audioTitle = if (goodFriday || holySaturday) celebrationHeading
        else currentLanguage.pick("Lecturas de la Misa", "Mass readings", "Leituras da Missa")
    val ordinaryGuide = remember(date, resolution.formLabel, lessons) {
        LiturgicalServiceGuidance.allowsOrdinaryGuide(date, resolution.formLabel, hasMassVariants(lessons))
    }
    val guide = remember(date, selectionKey.day.celebration.id, resolution.formLabel, ordinaryGuide) { MassGuideSession() }
    AppBackHandler(enabled = guide.inReading) { guide.open() }
    val lessonsStart = missalLessonsStart(headerItems, serviceGuidance != null)
    // A short final reading may not reach the top because the list ends.
    // Keep that explicit selection only while its clamped scroll position holds.
    val showMassBar = !loading && lessons.isNotEmpty() && (speech.available || lessons.size > 1 || guide.inReading)
    val bottomInset = appDockInset()
    val density = LocalDensity.current
    var massBarHeight by remember(bottomInset) { mutableStateOf(bottomInset + 88.dp) }
    fun lessonVisible(index: Int): Boolean {
        val layout = listState.layoutInfo
        val obscured = if (showMassBar) with(density) { massBarHeight.roundToPx() } else 0
        return layout.visibleItemsInfo.any {
            it.key == missalLessonKey(index) && it.offset + it.size > layout.viewportStartOffset &&
                it.offset < layout.viewportEndOffset - obscured
        }
    }
    var clampedJump by remember(owner, preference, sourced, lessonsStart, loading) { mutableStateOf<Triple<Int, Int, Int>?>(null) }
    var requestedJump by remember(owner, preference, sourced, lessonsStart, loading) { mutableStateOf<Pair<Int, Int>?>(null) }
    val reduceMotion = design.reduceMotion
    LaunchedEffect(owner, preference, sourced, lessonsStart, loading, requestedJump) {
        val request = requestedJump ?: return@LaunchedEffect
        val i = request.first
        clampedJump = null
        val target = lessonsStart + i
        if (reduceMotion) listState.scrollToItem(target) else listState.animateScrollToItem(target)
        if (listState.firstVisibleItemIndex != target && lessonVisible(i)) {
            clampedJump = Triple(i, listState.firstVisibleItemIndex, listState.firstVisibleItemScrollOffset)
        }
    }
    LaunchedEffect(owner, preference, sourced, lessonsStart, loading, clampedJump, massBarHeight, density) {
        val anchor = clampedJump ?: return@LaunchedEffect
        snapshotFlow { listState.firstVisibleItemIndex == anchor.second &&
            listState.firstVisibleItemScrollOffset == anchor.third && lessonVisible(anchor.first) }
            .collect { valid ->
                if (!valid && clampedJump == anchor) clampedJump = null
            }
    }
    val currentLesson by remember(owner, preference, sourced, lessonsStart, loading, massBarHeight, density) {
        derivedStateOf {
            val first = listState.firstVisibleItemIndex
            val anchor = clampedJump
            if (anchor != null && first == anchor.second &&
                listState.firstVisibleItemScrollOffset == anchor.third && lessonVisible(anchor.first)) anchor.first
            else lessons.indices.lastOrNull { lessonsStart + it <= first } ?: 0
        }
    }

    val massPadding = if (showMassBar) object : PaddingValues by contentPadding {
        override fun calculateBottomPadding() = maxOf(contentPadding.calculateBottomPadding(), massBarHeight + 32.dp)
    } else contentPadding
    val landscapeMissal = appIsLandscapePhone()
    var selectedLesson by rememberSaveable(isoToday) { mutableIntStateOf(0) }
    val shownLesson = if (landscapeMissal) selectedLesson.coerceIn(0, (lessons.size - 1).coerceAtLeast(0)) else currentLesson
    // Narration moves the selection to the lesson being read.
    LaunchedEffect(landscapeMissal, playingLesson) { if (landscapeMissal && playingLesson != null) selectedLesson = playingLesson }
    if (guide.visible && !goodFriday) {
        MassBeginnerGuide(
            currentLanguage, guide, ordinaryGuide, serviceGuidance?.get(currentLanguage),
            // As for A01, never jump to a provisional row that a late provider can replace.
            if (waiting || !readingReady) null else lessons.mapIndexed { i, lesson -> shortLabels[i] to lesson.citation },
            guidePrayers
        ) { i ->
            guide.read()
            if (landscapeMissal) selectedLesson = i
            else requestedJump = i to ((requestedJump?.second ?: 0) + 1)
        }
    }
    val rightState = rememberLazyListState()
    LaunchedEffect(shownLesson, sourced) { if (landscapeMissal) rightState.scrollToItem(0) }
    // Rotating keeps the same reading: portrait's selection follows the reading at the top, and on returning
    // from landscape the whole page jumps to the reading chosen there.
    var returningFromLandscape by remember { mutableStateOf(false) }
    LaunchedEffect(landscapeMissal) { if (landscapeMissal) returningFromLandscape = true }
    LaunchedEffect(landscapeMissal, loading, lessons.size) {
        if (landscapeMissal || loading || lessons.isEmpty()) return@LaunchedEffect
        val chosen = selectedLesson
        if (returningFromLandscape && chosen in lessons.indices && chosen != currentLesson) {
            requestedJump = chosen to ((requestedJump?.second ?: 0) + 1)
        }
        returningFromLandscape = false
        snapshotFlow { currentLesson }.collect { selectedLesson = it }
    }
    // A suggestion's «Evangelio de hoy»: once the readings have settled, the Gospel the page shows (whatever source it
    // came from) is brought to the top, or selected on a landscape phone; a day without one stays at the top of the day.
    // The request number handled is saved with the page, so rotating or coming back never repeats the jump.
    // V01 (with M01): the page now shows the bundled readings while the online sources load, so the jump also waits
    // until no source is pending; otherwise it would land on a provisional list and never correct itself.
    LaunchedEffect(gospelRequest, waiting, readingReady, sourced) {
        if (gospelRequest == 0 || gospelRequest == gospelHandled || waiting || !readingReady) return@LaunchedEffect
        gospelHandled = gospelRequest
        val gospel = massGospelIndex(lessons)
        when {
            gospel == null -> { selectedLesson = 0; listState.scrollToItem(0) }
            landscapeMissal -> selectedLesson = gospel
            else -> requestedJump = gospel to ((requestedJump?.second ?: 0) + 1)
        }
    }
    // Pane 0: the whole page (portrait, tablet); 1: the celebration and its readings; 2: the selected reading (landscape phone).
    val missalItems: LazyListScope.(Int) -> Unit = { pane ->
        if (pane == 0) header()
        // The leading rows come from missalLeadingKeys, the same list that places lesson_0 for the jump chips.
        missalLeadingKeys(pane, hasGuidance = serviceGuidance != null, showsLessonList = !loading && lessons.isNotEmpty())
            .forEach { key ->
                when (key) {
                    MissalGuidanceKey -> serviceGuidance?.let { guidance ->
                        item(key = key) {
                            Text(guidance.get(currentLanguage), style = styles.callout, color = p.textPrimary,
                                modifier = Modifier.padding(horizontal = design.spacing.gutter, vertical = 16.dp).testTag("liturgical_service_guidance"))
                        }
                    }
                    MissalCardKey -> item(key = key) {
                        TodayMassCard(reading, currentLanguage, seasonColor, isoToday, celebrationHeading, goodFriday || holySaturday,
                            showsPicture = serviceGuidance == null)
                    }
                    // Landscape phone: the day's readings, selectable; the chosen one is read on the right.
                    MissalLessonListKey -> item(key = key) {
                        AppListGroup(Modifier.padding(top = 16.dp).testTag("missal_lesson_list")) {
                            lessons.forEachIndexed { i, lesson ->
                                AppListRow(
                                    title = shortLabels[i],
                                    subtitle = lesson.citation.ifBlank { lesson.heading },
                                    showsNavigationAffordance = false,
                                    selected = i == shownLesson,
                                    onClick = { selectedLesson = i },
                                    modifier = Modifier.testTag("missal_lesson_row_$i")
                                )
                            }
                        }
                    }
                    MissalExtrasKey -> item(key = key) {
                        // VIS-01: the guide goes right under the day, where the reading bar never covers it on opening.
                        if (!goodFriday) AppPrimaryCapsule(
                            massBeginnerGuideTitle(currentLanguage), { guide.open() },
                            Modifier.padding(horizontal = design.spacing.gutter).padding(top = 14.dp),
                            icon = Icons.Outlined.AutoStories, tag = "open_mass_beginner_guide"
                        )
                        val anticipated = remember(date, rules) { LiturgicalServiceGuidance.anticipatedMass(date, rules) }
                        if (onShowTomorrow != null && anticipated != null) {
                            AppListGroup(Modifier.padding(top = 12.dp).testTag("mass_anticipated_note")) {
                                AppListRow(
                                    title = if (date.plusDays(1).isSunday) currentLanguage.pick("Ver lecturas del domingo", "See Sunday's readings", "Ver leituras do domingo")
                                        else currentLanguage.pick("Ver lecturas de mañana", "See tomorrow's readings", "Ver leituras de amanhã"),
                                    subtitle = anticipated.get(currentLanguage),
                                    onClick = onShowTomorrow,
                                    modifier = Modifier.testTag("mass_show_tomorrow")
                                )
                            }
                        }
                        if (onShowToday != null) AppListGroup(Modifier.padding(top = 12.dp)) {
                            AppListRow(
                                title = currentLanguage.pick("Volver a las lecturas de hoy", "Back to today's readings", "Voltar às leituras de hoje"),
                                leadingIcon = Icons.AutoMirrored.Outlined.ArrowBack,
                                showsNavigationAffordance = false,
                                onClick = onShowToday,
                                modifier = Modifier.testTag("mass_show_today")
                            )
                        }
                        androidx.compose.foundation.layout.FlowRow(
                            Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter).padding(top = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            val vaticanLabel = currentLanguage.pick("Vaticano", "Vatican", "Vaticano")
                            val sourceTitle = currentLanguage.pick("Fuente", "Source", "Fonte")
                            fun optionLabel(option: MassReadingPreference) = when (option) {
                                MassReadingPreference.VATICAN -> vaticanLabel
                                MassReadingPreference.API -> "API"
                                MassReadingPreference.MIXED -> currentLanguage.pick("Mixta", "Mixed", "Mista")
                            }
                            AppMenuChip(
                                label = "$sourceTitle · ${optionLabel(preference)}",
                                items = MassReadingPreference.entries.map { option ->
                                    AppMenuItem(
                                        label = optionLabel(option),
                                        icon = if (option == preference) Icons.Outlined.CheckCircle else null,
                                        supporting = when (option) {
                                            MassReadingPreference.VATICAN -> "Vatican News"
                                            MassReadingPreference.API -> MassReadingsProvider.forLanguage(currentLanguage).label(currentLanguage)
                                            MassReadingPreference.MIXED -> currentLanguage.pick(
                                                "Vatican News con el salmo de la API", "Vatican News with the API's psalm", "Vatican News com o salmo da API")
                                        },
                                        selected = option == preference,
                                        tag = "mass_source_${option.name.lowercase(java.util.Locale.ROOT)}",
                                        onClick = {
                                            if (store == null) previewPreference = option
                                            else scope.launch { store.setMassReadingPreference(option) }
                                        }
                                    )
                                },
                                tag = "mass_source_selector"
                            )
                        }
                        resolution.formLabel?.let { form ->
                            Text(currentLanguage.pick("Formulario de la fuente · $form", "Source form · $form", "Formulário da fonte · $form"),
                                style = styles.footnote, color = p.textSecondary,
                                modifier = Modifier.padding(horizontal = design.spacing.gutter + 4.dp).testTag("mass_form_label"))
                        }
                        if (resolution.rejectedSource && !waiting) {
                            Text(currentLanguage.pick(
                                "Una fuente no coincide con la fecha, el idioma o la celebración. Se ha omitido.",
                                "One source did not match the date, language or celebration and was omitted.",
                                "Uma fonte não corresponde à data, ao idioma ou à celebração e foi omitida."
                            ), style = styles.footnote, color = p.textSecondary,
                                modifier = Modifier.padding(horizontal = design.spacing.gutter + 4.dp).testTag("mass_conflict"))
                        }
                        if (!online && sourced.isNotEmpty()) {
                            Text(currentLanguage.pick(
                                "Selección bíblica para la lectura personal. El salmo puede no incluir la respuesta litúrgica.",
                                "Scripture for personal reading. The psalm may omit the liturgical response.",
                                "Seleção bíblica para leitura pessoal. O salmo pode não incluir a resposta litúrgica."
                            ), style = styles.footnote, color = p.textSecondary,
                                modifier = Modifier.padding(horizontal = design.spacing.gutter + 4.dp))
                        }
                        if (!waiting && (!online || sourced.any { it.fromCache || it.section.text.isBlank() } ||
                                vaticanResult is ReadingsResult.Failure || feeds.apiMissing)) {
                            AppTextButton(currentLanguage.pick("Reintentar", "Retry", "Tentar novamente"),
                                { attempt++ }, Modifier.padding(horizontal = design.spacing.gutter).testTag("mass_retry"),
                                trailingIcon = Icons.Outlined.Refresh)
                        }
                        if (offline && sourced.isNotEmpty()) {
                            Text(
                                currentLanguage.pick(
                                    "Lecturas en línea no disponibles · selecciones bíblicas incluidas",
                                    "Online readings unavailable · bundled Scripture selections",
                                    "Leituras online indisponíveis · seleções bíblicas incluídas"
                                ),
                                style = styles.footnote, color = p.textSecondary,
                                modifier = Modifier.padding(horizontal = design.spacing.gutter + 4.dp).padding(top = 10.dp)
                            )
                        }
                        if (online && !waiting && !hasCoreMassReadings(lessons, requiresSecond)) {
                            Text(
                                currentLanguage.pick(
                                    "Aquí pueden faltar lecturas. Consulta el misal de tu parroquia o prueba la otra fuente.",
                                    "Some readings may be missing here. Check your parish missal or try the other source.",
                                    "Podem faltar leituras aqui. Consulte o missal da sua paróquia ou experimente a outra fonte."
                                ),
                                style = styles.footnote, color = p.textSecondary,
                                modifier = Modifier.padding(horizontal = design.spacing.gutter + 4.dp).padding(top = 8.dp)
                            )
                        }
                        if (!waiting && !resolution.rejectedSource && preference != MassReadingPreference.API && usesApi && !usesVatican) {
                            Text(currentLanguage.pick(
                                "Sin lecturas nuevas de Vatican News. Se muestra $providerName.",
                                "No fresh readings from Vatican News. Showing $providerName.",
                                "Sem novas leituras do Vatican News. Mostrando $providerName."
                            ), style = styles.footnote, color = p.textSecondary,
                                modifier = Modifier.padding(horizontal = design.spacing.gutter + 4.dp).testTag("mass_vatican_fallback"))
                        }
                        if (!waiting && !resolution.rejectedSource && preference == MassReadingPreference.API && !usesApi && usesVatican) {
                            Text(
                                currentLanguage.pick(
                                    "API no disponible. Mostrando las lecturas de Vatican News.",
                                    "API unavailable. Showing the Vatican News readings.",
                                    "API indisponível. Exibindo as leituras do Vatican News."
                                ),
                                style = styles.footnote, color = p.textSecondary,
                                modifier = Modifier.padding(horizontal = design.spacing.gutter + 4.dp).padding(top = 8.dp)
                                    .testTag("mass_api_fallback")
                            )
                        }
                        if (!waiting && preference == MassReadingPreference.MIXED && usesVatican && !usesApi) {
                            val psalmSource = MassReadingsProvider.forLanguage(currentLanguage).label(currentLanguage)
                            Text(
                                if (api == null) currentLanguage.pick(
                                    "No se pudo cargar el salmo de $psalmSource.",
                                    "The psalm from $psalmSource could not be loaded.",
                                    "Não foi possível carregar o salmo de $psalmSource."
                                ) else currentLanguage.pick(
                                    "Sin salmo de $psalmSource: no se pudo confirmar que sea de la misma Misa.",
                                    "No psalm from $psalmSource: it could not be confirmed as the same Mass.",
                                    "Sem salmo de $psalmSource: não foi possível confirmar que seja da mesma Missa."
                                ),
                                style = styles.footnote, color = p.textSecondary,
                                modifier = Modifier.padding(horizontal = design.spacing.gutter + 4.dp).padding(top = 8.dp)
                                    .testTag("mass_mixed_no_psalm")
                            )
                        }
                        if (resolution.evidence == MassEvidence.CORROBORATED) {
                            Text(currentLanguage.pick(
                                "Ambas fuentes indican las mismas citas bíblicas para la primera lectura y el Evangelio.",
                                "Both sources list the same Scripture references for the first reading and the Gospel.",
                                "As duas fontes indicam as mesmas referências bíblicas para a primeira leitura e o Evangelho."
                            ), style = styles.footnote, color = p.textSecondary,
                                modifier = Modifier.padding(horizontal = design.spacing.gutter + 4.dp).testTag("mass_agreement"))
                        }
                        if (showLocalNote && !waiting) {
                            val title = reading.feastTitle.get(currentLanguage)
                            Text(
                                currentLanguage.pick(
                                    "Consulta de la fuente. Comprueba las lecturas de $title con tu parroquia.",
                                    "For reference. Check the readings for $title with your parish.",
                                    "Para consulta. Confirme as leituras de $title com sua paróquia."
                                ),
                                style = styles.footnote, color = p.textSecondary,
                                modifier = Modifier.padding(horizontal = design.spacing.gutter + 4.dp).padding(top = 10.dp).testTag("mass_local_note")
                            )
                            if (bundledLessons.isNotEmpty()) Box(Modifier.padding(horizontal = design.spacing.gutter).padding(top = 10.dp)) {
                                AppSecondaryCapsule(
                                    label = if (showLocalSelection) currentLanguage.pick("Ocultar selección local", "Hide local selection", "Ocultar seleção local")
                                    else currentLanguage.pick("Ver selección de esta celebración", "See this celebration's selection", "Ver seleção desta celebração"),
                                    onClick = { showLocalSelection = !showLocalSelection },
                                    tag = "mass_local_selection"
                                )
                            }
                        }
                    }
                    else -> Unit
                }
            }
        if (pane == 1) Unit else if (loading) {
            item(key = "mass_loading") { MissalSkeleton(currentLanguage) }
        } else if (lessons.isEmpty()) {
            item(key = "mass_empty") {
                AppEmptyState(
                    title = currentLanguage.pick("Lecturas de hoy no disponibles aquí", "Today's readings are unavailable here", "Leituras de hoje indisponíveis aqui"),
                    body = currentLanguage.pick(
                        "No hemos podido cargar las lecturas de hoy y no hay una selección incluida para esta fecha. Consulta el misal de tu comunidad o una fuente litúrgica oficial.",
                        "Today's readings could not be loaded and no bundled selection is available for this date. Consult your community's missal or an official liturgical source.",
                        "Não foi possível carregar as leituras de hoje e não há uma seleção incluída para esta data. Consulte o missal de sua comunidade ou uma fonte litúrgica oficial."
                    ),
                    icon = Icons.AutoMirrored.Outlined.MenuBook
                )
            }
        } else {
            lessons.forEachIndexed { i, lesson ->
                if (pane == 0 || i == shownLesson) item(key = missalLessonKey(i)) {
                    val fromApi = sourced[i].origin == MassReadingOrigin.API
                    val openBible = remember(sourced[i], currentLanguage, bibleEditionId, onOpenBible) {
                        bibleAction(sourced[i])
                    }
                    MissalLesson(
                        shortLabel = shortLabels[i],
                        lesson = lesson,
                        rubric = rubric,
                        accent = p.accent,
                        beingRead = playingLesson == i,
                        sheetWidth = sheetWidth,
                        nowLabel = currentLanguage.pick("Leyendo ahora", "Reading now", "Lendo agora"),
                        extraSource = listOfNotNull(
                            providerName?.takeIf { fromApi && usesVatican },
                            // The Platense numbers these verses differently: say which Bible is being read.
                            PlatenseVersification.MODERN_EDITION_NAME.takeIf {
                                fromApi && currentLanguage == AppLanguage.ES && lesson.text.isNotBlank() && usesModernSpanishEdition(lesson.citation)
                            }
                        ).joinToString(" · ").ifBlank { null },
                        note = listOfNotNull(
                            if (shortLabels[i] == currentLanguage.pick("Cántico", "Canticle", "Cântico")) currentLanguage.pick(
                                "Hoy este cántico bíblico ocupa el lugar del salmo.",
                                "Today this biblical canticle takes the place of the psalm.",
                                "Hoje este cântico bíblico ocupa o lugar do salmo."
                            ) else null,
                            if (fromApi && preference == MassReadingPreference.MIXED && usesVatican)
                                otherFirstReading(vaticanSections, api?.sections.orEmpty(), currentLanguage)?.let { citation ->
                                    currentLanguage.pick(
                                        "La API lo propone con otra primera lectura: $citation.",
                                        "The API gives it with another first reading: $citation.",
                                        "A API o propõe com outra primeira leitura: $citation."
                                    )
                                } else null
                        ).joinToString(" ").ifBlank { null },
                        missingText = if (lesson.text.isBlank()) currentLanguage.pick(
                            "Lee el texto en la fuente", "Read the text at the source", "Leia o texto na fonte"
                        ) else null,
                        openSource = when (sourced[i].origin) {
                            MassReadingOrigin.API -> api?.link?.let { url -> { openPage(url) } }
                            MassReadingOrigin.VATICAN -> ({ openPage(vaticanPage) })
                            MassReadingOrigin.INCLUDED -> null
                        },
                        bibleLabel = readInBible,
                        openBible = openBible
                    )
                }
            }
        }

        if (pane != 1 && !loading && sourced.isNotEmpty()) item(key = "mass_reading_origin") {
            Column(Modifier.padding(horizontal = design.spacing.gutter + 4.dp).padding(top = 8.dp).testTag("mass_source_note")) {
                sourced.distinctBy { it.origin }.forEach { section ->
                    val source = when (section.origin) {
                        MassReadingOrigin.VATICAN -> "$romanCalendarLabel · Vatican News"
                        MassReadingOrigin.API -> when (provider) {
                            MassReadingsProvider.LECTURAS_DEL_DIA -> currentLanguage.pick("Calendario de España · Lecturas del Día", "Calendar of Spain · Lecturas del Día", "Calendário da Espanha · Lecturas del Día")
                            MassReadingsProvider.AVE -> currentLanguage.pick("Calendario de Estados Unidos · Ave", "United States calendar · Ave", "Calendário dos Estados Unidos · Ave")
                            MassReadingsProvider.LITURGIA_DIARIA -> currentLanguage.pick("Calendario de Brasil · Liturgia Diária", "Calendar of Brazil · Liturgia Diária", "Calendário do Brasil · Liturgia Diária")
                            null -> "API"
                        }
                        MassReadingOrigin.INCLUDED -> "${if (calendarMatches) romanCalendarLabel else localCalendarLabel} · $includedSourceName"
                    }
                    Text(if (section.fromCache) "$source · $cachedLabel" else source,
                        style = styles.footnote, color = p.textSecondary)
                }
                // Which translation each source reads: here, by the sources, so the readings open the page.
                if (usesVatican) Text(currentLanguage.pick(
                    "Vatican News usa su propia traducción. Tu Biblia puede decirlo con otras palabras.",
                    "Vatican News uses its own translation. Your Bible may word it differently.",
                    "O Vatican News usa sua própria tradução. Sua Bíblia pode dizer o mesmo com outras palavras."
                ), style = styles.footnote, color = p.textSecondary, modifier = Modifier.padding(top = 6.dp).testTag("mass_translation_note"))
                if (usesApi && provider == MassReadingsProvider.LECTURAS_DEL_DIA && currentLanguage == AppLanguage.ES) Text(
                    "La API da las citas; el texto es de la Biblia Platense de la app. Si una cita indica una fracción, se muestra el versículo entero.",
                    style = styles.footnote, color = p.textSecondary, modifier = Modifier.padding(top = 6.dp))
            }
        }

        // The Pope's words after the Gospel stand apart from Scripture (owner, 30-nov).
        val commentary = vatican?.commentary?.takeIf { it.isNotBlank() }
        if (pane == 1) Unit else if (commentary != null) {
            val (words, source) = VaticanGospelFetcher.splitCommentarySource(commentary)
            val byPope = vatican?.commentaryFromPapalSection == true || (source != null &&
                Regex("Papa|Pope|Benedict|Benedicto|Bento|Juan Pablo|João Paulo|John Paul", RegexOption.IGNORE_CASE)
                    .containsMatchIn(source))
            item(key = "pope_words") {
                Column(Modifier.padding(top = 36.dp).testTag("mass_pope_words")) {
                    Text(
                        if (byPope) currentLanguage.pick("Palabras del Papa", "The Pope's words", "Palavras do Papa")
                        else currentLanguage.pick("Comentario", "Commentary", "Comentário"),
                        style = styles.eyebrow, color = p.textSecondary,
                        modifier = Modifier.padding(horizontal = design.spacing.gutter + 4.dp, vertical = 8.dp).semantics { heading() }
                    )
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                        AppCard(Modifier.widthIn(max = sheetWidth).padding(horizontal = design.spacing.gutter)) {
                            if (mismatch) {
                                val celebration = "Vatican News · $isoToday"
                                Text(currentLanguage.pick("El comentario corresponde a $celebration. Puede referirse a otro Evangelio.",
                                    "Commentary from $celebration. It may refer to another Gospel.", "O comentário é de $celebration. Pode referir-se a outro Evangelho."),
                                    style = styles.footnote, color = p.textSecondary, modifier = Modifier.testTag("mass_commentary_celebration"))
                                Spacer(Modifier.height(8.dp))
                            }
                            Text(words, style = styles.body, color = p.textPrimary)
                            if (source != null) {
                                Spacer(Modifier.height(12.dp))
                                Text("— $source", style = styles.footnote, color = p.textSecondary,
                                    modifier = Modifier.testTag("mass_pope_words_source"))
                            }
                            Spacer(Modifier.height(8.dp))
                            Text("Vatican News", style = styles.footnote, color = p.textSecondary)
                        }
                    }
                }
            }
        } else if (vaticanResult != null) {
            item(key = "pope_words_unavailable") {
                Column(Modifier.padding(horizontal = design.spacing.gutter + 4.dp).padding(top = 28.dp).testTag("mass_pope_words_unavailable")) {
                    Text(currentLanguage.pick("Palabras del Papa", "The Pope's words", "Palavras do Papa"),
                        style = styles.eyebrow, color = p.textSecondary, modifier = Modifier.semantics { heading() })
                    Spacer(Modifier.height(6.dp))
                    Text(
                        currentLanguage.pick(
                            "El comentario de Vatican News no está disponible aquí para esta fecha.",
                            "The Vatican News commentary is unavailable here for this date.",
                            "O comentário do Vatican News não está disponível aqui para esta data."
                        ),
                        style = styles.footnote, color = p.textSecondary
                    )
                }
            }
        }

        if (pane != 1 && showLocalNote && showLocalSelection) {
            bundledLessons.forEachIndexed { i, lesson ->
                item(key = "local_lesson_$i") {
                    MissalLesson(
                        shortLabel = lesson.heading,
                        lesson = lesson,
                        rubric = rubric,
                        accent = p.accent,
                        beingRead = false,
                        sheetWidth = sheetWidth,
                        bibleLabel = readInBible,
                        openBible = bibleAction(SourcedMassSection(lesson, MassReadingOrigin.INCLUDED))
                    )
                }
            }
        }

        if (pane != 1 && offline && reading.homilyReflection.get(currentLanguage).isNotBlank()) item(key = "homily") {
            Column(Modifier.padding(top = 36.dp)) {
                Text(
                    currentLanguage.pick("Reflexión homilética", "Homiletic reflection", "Reflexão homilética"),
                    style = styles.eyebrow, color = p.textSecondary,
                    modifier = Modifier.padding(horizontal = design.spacing.gutter + 4.dp, vertical = 8.dp)
                )
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                    AppCard(Modifier.widthIn(max = sheetWidth).padding(horizontal = design.spacing.gutter)) {
                        Text(reading.homilyReflection.get(currentLanguage), style = styles.reading, color = p.textPrimary)
                    }
                }
            }
        }

        // Opens in the phone's own browser rather than an in-app WebView: the
        // site's cookie banner cannot be dismissed there.
        if (pane != 1) item(key = "mass_source") {
            Column(
                Modifier.fillMaxWidth().padding(top = 40.dp, start = design.spacing.gutter, end = design.spacing.gutter),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val attribution = when {
                    usesApi && usesVatican -> listOfNotNull("Vatican News", providerName, api?.edition).joinToString(" · ")
                    usesApi -> listOfNotNull(providerName, api?.edition).joinToString(" · ")
                    usesVatican -> "Vatican News · vaticannews.va"
                    else -> reading.sourceName
                }
                Text(attribution, style = styles.footnote, color = p.textSecondary, textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("mass_source_attribution"))
                if (usesApi || resolution.rejectedSource) api?.let { alternative ->
                    AppTextButton(
                        currentLanguage.pick("Abrir fuente alternativa", "Open alternative source", "Abrir fonte alternativa"),
                        { openPage(alternative.link) },
                        Modifier.testTag("missal_open_api")
                    )
                }
                Spacer(Modifier.height(12.dp))
                AppSecondaryCapsule(
                    label = currentLanguage.pick("Abrir en Vatican News", "Open on Vatican News", "Abrir no Vatican News"),
                    onClick = { openPage(vaticanPage) },
                    icon = Icons.AutoMirrored.Outlined.OpenInNew,
                    tag = "missal_open_vatican"
                )
            }
        }
    }
    val returnToGuide: @Composable (Modifier) -> Unit = { modifier ->
        AppTextButton(currentLanguage.pick("Volver a la guía", "Back to guide", "Voltar ao guia"),
            { guide.open() }, modifier.testTag("mass_guide_return"))
    }
    val massBar: @Composable BoxScope.() -> Unit = {
    if (showMassBar && landscapeMissal) {
        // Landscape phone: label and Play only, so the bar is one 48 dp capsule.
        val pill = RoundedCornerShape(percent = 50)
        val listenLabel = if (listening) currentLanguage.pick("Pausar", "Pause", "Pausar") else currentLanguage.pick("Escuchar las lecturas", "Listen to the readings", "Ouvir as leituras")
        Box(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .testTag("missal_reading_bar")
                .onSizeChanged { massBarHeight = with(density) { it.height.toDp() } }
                .background(androidx.compose.ui.graphics.Brush.verticalGradient(0f to Color.Transparent, 0.35f to p.canvas, 1f to p.canvas))
                .padding(bottom = bottomInset + 8.dp, top = 12.dp)
                .padding(horizontal = design.spacing.gutter)
        ) {
            Row(
                Modifier.fillMaxWidth().height(48.dp)
                    .softShadow(pill, p.shadow, blur = 12.dp, offsetY = 3.dp)
                    .appContentSurface(pill)
                    .padding(start = 20.dp, end = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (guide.inReading) returnToGuide(Modifier.weight(1f))
                else Text(shortLabels.getOrElse(shownLesson) { shortLabels.first() }, style = styles.subhead, color = p.textPrimary,
                    maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                if (speech.available) MissalLandscapeListenButton(
                    listenLabel = listenLabel,
                    listening = listening,
                    preparingLabel = if (massPreparing) com.example.ui.components.preparingVoiceLabel(currentLanguage) else null,
                    onClick = {
                        if (listening) speech.pause()
                        else speech.play(
                            owner, speechSegments,
                            if (speech.owner == owner) speech.index ?: 0 else 0,
                            audioTitle
                        )
                    }
                )
            }
        }
    } else
    if (showMassBar) {
        val jumpLabel = currentLanguage.pick("Ir a la lectura", "Jump to reading", "Ir à leitura")
        com.example.ui.design.AppReadingBar(
            textLabel = "",
            onText = null,
            modifier = Modifier.align(Alignment.BottomCenter)
                .testTag("missal_reading_bar")
                .onSizeChanged { massBarHeight = with(density) { it.height.toDp() } }
                .padding(bottom = bottomInset + 12.dp),
            onListen = if (speech.available) ({
                if (listening) speech.pause()
                else speech.play(
                    owner,
                    speechSegments,
                    if (speech.owner == owner) speech.index ?: 0 else 0,
                    audioTitle
                )
            }) else null,
            listening = listening,
            listenPreparing = if (massPreparing) com.example.ui.components.preparingVoiceLabel(currentLanguage) else null,
            listenLabel = currentLanguage.pick("Escuchar las lecturas", "Listen to the readings", "Ouvir as leituras"),
            pauseLabel = currentLanguage.pick("Pausar", "Pause", "Pausar"),
            listenTag = "missal_listen_button",
            center = {
                Box(Modifier.weight(1f).padding(horizontal = 4.dp), contentAlignment = Alignment.Center) {
                    if (guide.inReading) returnToGuide(Modifier)
                    else if (lessons.size > 1 && !landscapeMissal) AppMenuChip(
                        label = shortLabels.getOrElse(shownLesson) { jumpLabel },
                        icon = Icons.Outlined.AutoStories,
                        spokenLabel = "$jumpLabel · ${shortLabels.getOrElse(shownLesson) { "" }}",
                        tag = "missal_jump_picker",
                        items = shortLabels.mapIndexed { i, label ->
                            AppMenuItem(
                                label = label,
                                icon = Icons.Outlined.AutoStories,
                                selected = i == shownLesson,
                                tag = "missal_jump_$i",
                                onClick = {
                                    requestedJump = i to ((requestedJump?.second ?: 0) + 1)
                                }
                            )
                        }
                    ) else Text(shortLabels.getOrElse(shownLesson) { shortLabels.first() }, style = styles.subhead, color = p.textPrimary)
                }
            }
        )
    }
    }
    if (landscapeMissal) {
        // Landscape phone (LANDSCAPE-B L1): the celebration and its readings on the left, the selected reading on the right.
        Column(Modifier.fillMaxSize()) {
            LazyColumn(Modifier.fillMaxWidth().heightIn(max = 160.dp)) { header() }
            val missalSideState = rememberLazyListState()
            Row(Modifier.weight(1f).fillMaxWidth()) {
                LazyColumn(state = missalSideState, modifier = Modifier.weight(0.4f).fillMaxHeight().landscapeTopFade(false, missalSideState.canScrollBackward).landscapeSeam(false).testTag("missal_side"), contentPadding = contentPadding) { missalItems(1) }
                Box(Modifier.weight(0.6f).fillMaxHeight().landscapeSeam(true)) {
                    LazyColumn(state = rightState, modifier = Modifier.fillMaxSize().landscapeTopFade(false, rightState.canScrollBackward).testTag("daily_missal_screen"), contentPadding = massPadding) { missalItems(2) }
                    massBar()
                }
            }
        }
    } else Box(Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().testTag("daily_missal_screen"),
            contentPadding = massPadding
        ) { missalItems(0) }
        massBar()
    }
    }
}

/** The date as Home writes it: «Domingo, 25 de octubre» / «Sunday, October 25». Null when [iso] is not a date. */
private fun inicioDateLine(iso: String, language: AppLanguage): String? = runCatching {
    val locale = when (language) {
        AppLanguage.ES -> java.util.Locale("es", "ES")
        AppLanguage.EN -> java.util.Locale.US
        AppLanguage.PT -> java.util.Locale("pt", "BR")
    }
    val pattern = if (language == AppLanguage.EN) "EEEE, MMMM d" else "EEEE, d 'de' MMMM"
    java.time.LocalDate.parse(iso).format(java.time.format.DateTimeFormatter.ofPattern(pattern, locale))
        .replaceFirstChar { it.titlecase(locale) }
}.getOrNull()

/**
 * Today's Mass at a glance: the Last Supper, then the day, its season as a
 * coloured dot, and the feast.
 */
@Composable
private fun TodayMassCard(
    reading: DailyMassReading, currentLanguage: AppLanguage, seasonColor: Color, isoDate: String,
    celebrationHeading: String, solemnService: Boolean,
    /** Off on days with their own notice above the card, which already takes that room. */
    showsPicture: Boolean = true
) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    val serviceIcon = AppIcons.pair(if (solemnService) AppIconSlot.BIBLE else AppIconSlot.MASS).first
    // A plain card: the Last Supper is content, framed and clipped inside it (CATHOLIC1.md §1.4).
    AppCard(Modifier.padding(horizontal = design.spacing.gutter).testTag("missal_today_card")) {
        // With very large text the picture gives its place to the words and to the guide below the card.
        // On a short window (360 × 800 dp and the like) too: the guide below must open whole above the reading bar.
        if (showsPicture && com.example.ui.design.appWindowSize().height >= 860.dp && !solemnService && !appIsLandscapePhone() && styles.body.fontSize.value * LocalDensity.current.fontScale < 22f) {
            val art = rememberFirstAsset("heroes/lumen/mass.jpg", "heroes/cathedral_dome.jpg")
            val bitmap = rememberAssetBitmap(art, 1080)
            val meta = rememberHeroMeta(art)
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alignment = meta.alignment,
                    modifier = Modifier.fillMaxWidth().height(96.dp).clip(design.shapes.thumbnail)
                )
                Spacer(Modifier.height(14.dp))
            }
        }
        if (appIsLandscapePhone()) {
            // Landscape phone: one compact block, so the readings list starts above the fold.
            Row(verticalAlignment = Alignment.CenterVertically) {
                com.example.ui.design.AppIconWell(serviceIcon)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    // Same line as Inicio: «Domingo, 25 de octubre», on one line.
                    val dayLine = remember(isoDate, currentLanguage, reading.dateDisplay) { inicioDateLine(isoDate, currentLanguage) ?: reading.dateDisplay }
                    Text(dayLine, style = styles.footnote, color = p.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        celebrationHeading,
                        style = styles.title3, color = p.textPrimary,
                        modifier = Modifier.semantics { heading() }
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            val feastLine = reading.feastTitle.get(currentLanguage)
            Row(verticalAlignment = Alignment.CenterVertically) {
                AppSeasonDot(seasonColor, size = 9.dp)
                Spacer(Modifier.width(8.dp))
                Text(reading.liturgicalSeason.get(currentLanguage), style = styles.subhead.copy(fontWeight = FontWeight.Medium), color = p.textPrimary, maxLines = 1)
            }
            if (!solemnService && feastLine.isNotBlank()) Text(feastLine, style = styles.footnote, color = p.textSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp))
            return@AppCard
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            // The Mass's own glyph, the chalice (AppIconSlot.MASS), in the well of §5.3.
            com.example.ui.design.AppIconWell(serviceIcon)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(reading.dateDisplay, style = styles.footnote, color = p.textSecondary)
                Spacer(Modifier.height(2.dp))
                Text(
                    celebrationHeading,
                    style = styles.title2, color = p.textPrimary,
                    modifier = Modifier.semantics { heading() }
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(
            Modifier.background(p.sunken, RoundedCornerShape(percent = 50))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppSeasonDot(seasonColor, size = 9.dp)
            Spacer(Modifier.width(8.dp))
            Text(reading.liturgicalSeason.get(currentLanguage), style = styles.subhead.copy(fontWeight = FontWeight.Medium), color = p.textPrimary)
        }
        val feast = reading.feastTitle.get(currentLanguage)
        if (!solemnService && feast.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            Text(feast, style = styles.subhead, color = p.textSecondary)
        }
    }
}

/** One lesson: its rubric, its citation, then the text at reading measure. */
@Composable
private fun MissalLesson(
    shortLabel: String,
    lesson: MassSection,
    rubric: SpanStyle,
    accent: Color,
    beingRead: Boolean,
    sheetWidth: Dp,
    nowLabel: String = "",
    extraSource: String? = null,
    note: String? = null,
    missingText: String? = null,
    openSource: (() -> Unit)? = null,
    bibleLabel: String,
    openBible: (() -> Unit)? = null
) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    // Each lesson on its own opaque reading sheet, held to the reading measure.
    val phone = appIsLandscapePhone()
    Box(Modifier.fillMaxWidth().padding(top = if (phone) 0.dp else 16.dp), contentAlignment = Alignment.TopCenter) {
        AppCard(Modifier.widthIn(max = sheetWidth).padding(horizontal = design.spacing.gutter)) {
            // Landscape phone: label, reference and heading are one block, the Bible link a tonal chip at its end.
            Row(verticalAlignment = Alignment.Top) {
              Column(Modifier.weight(1f)) {
                Text(shortLabel, style = styles.footnote, color = p.textSecondary)
                Spacer(Modifier.height(2.dp))
                Text(
                    lesson.citation.ifBlank { lesson.heading },
                    style = styles.title3, color = p.textPrimary,
                    modifier = Modifier.semantics { heading() }
                )
                val ordinalRepeat = phone && Regex("(primera|segunda|first|second|primeira)\\s+(lectura|reading|leitura)", RegexOption.IGNORE_CASE).matches(lesson.heading.trim())
                if (lesson.citation.isNotBlank() && !ordinalRepeat && !lesson.heading.equals(shortLabel, ignoreCase = true)) {
                    Spacer(Modifier.height(4.dp))
                    Text(lesson.heading, style = styles.footnote, color = p.textSecondary)
                }
              }
              if (phone && openBible != null) {
                Spacer(Modifier.width(8.dp))
                Row(
                    Modifier.clip(RoundedCornerShape(percent = 50)).background(p.sunken)
                        .clickable(role = Role.Button, onClick = openBible)
                        .heightIn(min = 36.dp).padding(start = 12.dp, end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(bibleLabel, style = styles.subhead.copy(fontWeight = FontWeight.Medium), color = p.textPrimary, maxLines = 1)
                    Spacer(Modifier.width(2.dp))
                    com.example.ui.design.AppChevron(Modifier.size(12.dp))
                }
              }
            }
            if (note != null) {
                Spacer(Modifier.height(4.dp))
                Text(note, style = styles.footnote, color = p.textSecondary, modifier = Modifier.testTag("mass_canticle_note"))
            }
            if (!phone && openBible != null) AppTextButton(bibleLabel, openBible)
            if (lesson.text.isNotBlank()) {
                Spacer(Modifier.height(14.dp))
                Row(Modifier.semantics {
                    if (beingRead) stateDescription = nowLabel
                }) {
                    if (beingRead) {
                        Box(Modifier.padding(top = 4.dp).width(3.dp).height(48.dp).clip(RoundedCornerShape(percent = 50)).background(accent))
                        Spacer(Modifier.width(11.dp))
                    }
                    Text(
                        // The psalm's refrain is printed with ℟ in the accent ink.
                        text = withLiturgicalSigla(lesson.text, rubric),
                        style = styles.reading,
                        color = p.textPrimary
                    )
                }
            }
            if (missingText != null && openSource != null) AppTextButton(missingText, openSource)
            if (extraSource != null) {
                Spacer(Modifier.height(10.dp))
                Text(extraSource, style = styles.footnote, color = p.textSecondary)
            }
        }
    }
}

/** Calm placeholder lines while the chosen source answers. */
@Composable
private fun MissalSkeleton(currentLanguage: AppLanguage) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    val still = LocalInspectionMode.current
    val alpha = if (still) 0.65f else {
        val t = rememberInfiniteTransition(label = "skeleton")
        val a by t.animateFloat(0.45f, 0.85f, infiniteRepeatable(tween(1200), RepeatMode.Reverse), label = "skeletonAlpha")
        a
    }
    Column(
        Modifier.fillMaxWidth().padding(horizontal = ReadingInset).padding(top = 28.dp).testTag("daily_missal_loading")
    ) {
        repeat(2) { block ->
            Box(Modifier.fillMaxWidth(0.32f).height(12.dp).graphicsLayer { this.alpha = alpha }.clip(RoundedCornerShape(percent = 50)).background(p.sunken))
            Spacer(Modifier.height(10.dp))
            Box(Modifier.fillMaxWidth(0.55f).height(20.dp).graphicsLayer { this.alpha = alpha }.clip(RoundedCornerShape(percent = 50)).background(p.sunken))
            Spacer(Modifier.height(16.dp))
            listOf(1f, 0.94f, 0.97f, 0.6f).forEach { w ->
                Box(Modifier.fillMaxWidth(w).height(12.dp).graphicsLayer { this.alpha = alpha }.clip(RoundedCornerShape(percent = 50)).background(p.sunken))
                Spacer(Modifier.height(12.dp))
            }
            if (block == 0) Spacer(Modifier.height(20.dp))
        }
        Text(
            currentLanguage.pick(
                "Cargando las lecturas de hoy…",
                "Loading today's readings…",
                "A carregar as leituras de hoje…"
            ),
            style = styles.footnote, color = p.textSecondary
        )
    }
}

// ------------------------------------------------------------------- versions

internal fun editionLanguageName(code: String, ui: AppLanguage): String = when (code) {
    "es" -> "Español"
    "en" -> "English"
    "pt" -> "Português"
    else -> ui.pick("Latín", "Latin", "Latim")
}

/** "Leer → Versiones": every installed Bible, choose one to read and set the default for each language. */
@Composable
private fun VersionsView(
    catalog: BibleEditionCatalog?,
    currentLanguage: AppLanguage,
    onBack: () -> Unit,
    activeEditionId: String,
    defaults: Map<String, String>,
    onSelectEdition: (String) -> Unit,
    onSetDefault: (AppLanguage, String) -> Unit
) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    val insets = appScreenInsets()
    val title = currentLanguage.pick("Versiones", "Versions", "Versões")
    AppBackHandler(onBack = onBack)
    AppInlineTitle(title)

    LazyColumn(
        Modifier.fillMaxSize().testTag("bible_versions_screen"),
        contentPadding = PaddingValues(bottom = insets.calculateBottomPadding() + 32.dp)
    ) {
        item(key = "versions_title") {
            AppDetailHeader(title = title, assetPath = "heroes/lumen/bible.jpg", titleTag = "bible_versions_title")
            Column(Modifier.padding(horizontal = design.spacing.gutter).padding(bottom = 16.dp)) {
                Text(
                    currentLanguage.pick(
                        "Diez Biblias católicas (73 libros), incluidas en la app y disponibles sin conexión.",
                        "Ten Catholic Bibles (73 books), included in the app and available offline.",
                        "Dez Bíblias católicas (73 livros), incluídas no app e disponíveis offline."
                    ),
                    style = styles.callout, color = p.textSecondary
                )
            }
        }
        if (catalog != null) item(key = "editions") {
            BibleEditionChooser(catalog, currentLanguage, activeEditionId, defaults, onSelectEdition, onSetDefault)
        }
    }
}

/**
 * Installed editions grouped by language (tags bible_edition_group_<lang>, bible_edition_<id>) and, for the edition
 * being read, the "use as default for <language>" controls (bible_edition_default_<lang>).
 */
@Composable
fun BibleEditionChooser(
    catalog: BibleEditionCatalog,
    currentLanguage: AppLanguage,
    activeEditionId: String,
    defaults: Map<String, String>,
    onSelect: (String) -> Unit,
    onSetDefault: (AppLanguage, String) -> Unit
) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    val active = catalog.edition(activeEditionId)
    fun defaultLabel(language: AppLanguage): String? {
        val ids = defaults[language.code] ?: BibleEditionCatalog.initialDefault(language)
        return catalog.edition(ids)?.name
    }

    Column(Modifier.fillMaxWidth().padding(bottom = 8.dp).testTag("bible_edition_list")) {
        catalog.groups().forEach { (lang, list) ->
            Text(
                when (lang) {
                    "la" -> currentLanguage.pick("Latín · Nova Vulgata", "Latin · Nova Vulgata", "Latim · Nova Vulgata")
                    else -> editionLanguageName(lang, currentLanguage)
                },
                style = styles.headline, color = p.textPrimary,
                modifier = Modifier.padding(horizontal = design.spacing.gutter).padding(top = 12.dp, bottom = 8.dp)
                    .testTag("bible_edition_group_$lang").semantics { heading() }
            )
            AppListGroup {
                list.forEach { edition ->
                    val defaultFor = AppLanguage.entries.filter { (defaults[it.code] ?: BibleEditionCatalog.initialDefault(it)) == edition.id }
                    AppListRow(
                        edition.name,
                        subtitle = edition.description(currentLanguage) + if (defaultFor.isEmpty()) "" else
                            " · " + currentLanguage.pick("Predeterminada", "Default", "Padrão") + " " + defaultFor.joinToString("/") { it.code.uppercase() },
                        showsNavigationAffordance = false,
                        selected = edition.id == activeEditionId,
                        onClick = { onSelect(edition.id) },
                        modifier = Modifier.testTag("bible_edition_${edition.id}"),
                        selectedContainerColor = p.sunken.takeIf { design.isDark }
                    )
                }
            }
        }
        if (active != null) {
            Text(
                currentLanguage.pick("Predeterminada para cada idioma", "Default for each language", "Padrão para cada idioma"),
                style = styles.headline, color = p.textPrimary,
                modifier = Modifier.padding(horizontal = design.spacing.gutter).padding(top = 20.dp, bottom = 4.dp).semantics { heading() }
            )
            Text(
                currentLanguage.pick("Al cambiar el idioma de la app se abre su Biblia predeterminada.", "Changing the app language opens its default Bible.", "Ao mudar o idioma do app abre-se a sua Bíblia padrão."),
                style = styles.footnote, color = p.textSecondary,
                modifier = Modifier.padding(horizontal = design.spacing.gutter).padding(bottom = 8.dp)
            )
            AppListGroup {
                AppLanguage.entries.forEach { language ->
                    val lname = editionLanguageName(language.code, currentLanguage)
                    AppListRow(
                        currentLanguage.pick("Usar como predeterminada para $lname", "Use as default for $lname", "Usar como padrão para $lname"),
                        subtitle = active.name + " · " + currentLanguage.pick("ahora", "now", "agora") + ": " + (defaultLabel(language) ?: ""),
                        showsNavigationAffordance = false,
                        selected = (defaults[language.code] ?: BibleEditionCatalog.initialDefault(language)) == active.id,
                        onClick = { onSetDefault(language, active.id) },
                        modifier = Modifier.testTag("bible_edition_default_${language.code}")
                    )
                }
            }
        }
    }
}

@Composable
private fun BibleVersionsButton(currentLanguage: AppLanguage, onClick: () -> Unit) {
    AppGlassIconButton(
        icon = Icons.Outlined.Translate,
        contentDescription = currentLanguage.pick(
            "Versiones, traducciones y descargas",
            "Versions, translations and downloads",
            "Versões, traduções e downloads"
        ),
        onClick = onClick,
        tag = "bible_versions_row"
    )
}

/**
 * Play/Pause of the Mass readings in the landscape capsule. While a voice is awaited
 * ([preparingLabel] not null) a ring surrounds it and its state says so, read on focus.
 */
@Composable
internal fun MissalLandscapeListenButton(
    listenLabel: String, listening: Boolean, preparingLabel: String?, onClick: () -> Unit
) {
    val p = LocalAppDesign.current.palette
    Box(
        Modifier.size(48.dp)
            .lumenPress(onClick, 0.9f, shape = androidx.compose.foundation.shape.CircleShape)
            .semantics {
                contentDescription = listenLabel
                if (preparingLabel != null) preparingVoiceState(preparingLabel)
            }
            .testTag("missal_listen_button"),
        contentAlignment = Alignment.Center
    ) {
        Box(Modifier.size(40.dp).appPreparingRing(preparingLabel != null, p.accent, outset = 4.dp)
            .background(p.action, androidx.compose.foundation.shape.CircleShape), contentAlignment = Alignment.Center) {
            Icon(if (listening) Icons.Filled.Pause else Icons.Filled.PlayArrow, null, tint = p.onAction, modifier = Modifier.size(22.dp))
        }
    }
}
