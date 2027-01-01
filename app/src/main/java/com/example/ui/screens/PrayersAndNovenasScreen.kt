package com.example.ui.screens

import com.example.ui.AppDestination
import android.content.Context
import android.content.Intent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.AllInclusive
import androidx.compose.material.icons.outlined.Anchor
import androidx.compose.material.icons.outlined.Church
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Work
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.LocalFlorist
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.AltRoute
import androidx.compose.material.icons.outlined.Healing
import androidx.compose.material.icons.outlined.Flight
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.outlined.SentimentDissatisfied
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.produceState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.audio.LiturgicalTtsManager
import com.example.data.liturgy.CalendarDate
import com.example.data.notices.MercyNovenaInvitation
import com.example.data.liturgy.CalendarRules
import com.example.data.liturgy.LiturgicalCalendar
import com.example.data.liturgy.LiturgicalDayInfo
import com.example.data.liturgy.LiturgicalSeason
import com.example.data.local.NovenaProgressEntity
import com.example.data.local.SanctaFidesDao
import com.example.data.models.AppLanguage
import com.example.data.bookmarks.ReadingReference
import com.example.data.models.Novena
import com.example.data.models.NovenaProvenance
import com.example.data.models.NovenaStatus
import com.example.data.models.PromiseKind
import com.example.data.models.PrayerCategory
import com.example.data.models.VaticanPrayer
import com.example.data.prefs.UserPreferences
import com.example.data.repository.DevotionImageCredits
import com.example.data.repository.CatholicDataRepository
import com.example.data.repository.ChapletCatalog
import com.example.data.repository.ChapletGroup
import com.example.data.repository.ChapletPurpose
import com.example.data.repository.PrayerDetailsCatalog
import com.example.data.repository.LatinPrayers
import com.example.data.repository.OccasionGroup
import com.example.data.repository.OccasionHighlight
import com.example.data.repository.PrayerOccasion
import com.example.data.repository.PrayerOccasionsCatalog
import com.example.data.models.PrayerDetails
import com.example.data.models.NovenaPromise
import com.example.ui.components.CandlePart
import com.example.ui.components.CandleResponse
import com.example.ui.components.CandlelightButton
import com.example.ui.components.CandlelightPage
import com.example.ui.components.CandlelightPrayer
import com.example.ui.components.CandlelightTheme
import com.example.ui.components.candleGroups
import com.example.ui.components.candlelightLabel
import com.example.ui.components.rememberCandlelight
import com.example.ui.components.LatinText
import com.example.ui.components.LatinToggle
import com.example.ui.components.rememberLatinChoice
import com.example.ui.design.AppSheet
import com.example.ui.design.AppListRow
import com.example.ui.design.AppListGroup
import com.example.ui.design.AppActionBar
import com.example.ui.design.AppBanner
import com.example.ui.design.AppCard
import com.example.ui.design.AppSectionHeader
import com.example.ui.design.AppActionBarItem
import com.example.ui.design.AppBackHandler
import com.example.ui.design.AppCategoryTile
import com.example.ui.design.AppCheckRow
import com.example.ui.design.AppConfirmDialog
import com.example.ui.design.AppDetailHeader
import com.example.ui.design.AppEdgeToEdge
import com.example.ui.design.AppGlassIconButton
import com.example.ui.design.AppHeroHeader
import com.example.ui.design.AppGlassSurface
import com.example.ui.design.AppEmptyState
import com.example.ui.design.AppStateIllustration
import com.example.R
import com.example.ui.design.AppGrid
import com.example.ui.design.AppGroupedRow
import com.example.ui.design.AppHideTabBar
import com.example.ui.design.AppImageCard
import com.example.ui.design.AppGuidedPrayerCard
import com.example.ui.design.AppInlineTitle
import com.example.ui.design.AppKitChip
import com.example.ui.design.AppLargeTitleHeader
import com.example.ui.design.AppMenuChip
import com.example.ui.design.AppMenuItem
import com.example.ui.design.AppPrimaryCapsule
import com.example.ui.design.AppProgressBar
import com.example.ui.design.AppReadingSettingsSheet
import com.example.ui.design.AppReadingBar
import com.example.ui.design.AppRemoteImage
import com.example.ui.design.AppRoundPlayButton
import com.example.ui.design.AppSearchBar
import com.example.ui.design.AppSeasonDot
import com.example.ui.design.AppSecondaryCapsule
import com.example.ui.design.AppSegmentedTabs
import com.example.ui.design.GroupPosition
import com.example.ui.design.LocalPreferencesStore
import com.example.ui.design.ReadingSheetLabels
import com.example.ui.design.appDockInset
import com.example.ui.design.appReadingMeasure
import com.example.ui.design.appWindowSize
import com.example.ui.design.appScreenInsets
import com.example.ui.design.groupedItem
import com.example.ui.design.lumenGlass
import com.example.ui.design.lumenLiturgicalColor
import com.example.ui.design.lumenPress
import com.example.ui.design.rememberFirstAsset
import com.example.ui.design.statusBarHeight
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles
import java.text.DateFormat
import java.util.Date
import java.util.Locale
import com.example.data.persistence.PersonalDataCommands
import com.example.ui.components.SaveFailureNotice
import com.example.data.repository.dayNumbers
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.ensureActive
import kotlin.math.roundToInt

/*
 * Prayers, novenas and the night office — Lumen.
 *
 * One tab, four segments. Each segment is a calm root (large title, the
 * segmented control, then what you came for) and every deeper page is an
 * in-screen detail whose back is the scaffold's single glass back button
 * ([AppBackHandler]). Long prayer text is set in the reader font
 * (`styles.reading`) and the "Aa" action opens the shared reading sheet.
 */

/** Image cards (DESIGN.md: image card radius 22). */
private val ImageCardShape = RoundedCornerShape(22.dp)

/** Art used across the area: Lumen PD art first, older bundled photo second. */
private const val ArtLily = "heroes/lumen/prayers_lily.jpg"
private const val ArtMary = "heroes/lumen/mary.jpg"
private const val ArtMaryJesus = "heroes/lumen/mary_jesus.jpg"
private const val ArtChrist = "heroes/lumen/christ_thorns.jpg"
private const val ArtAngelus = "heroes/lumen/angelus.jpg"
private const val ArtMass = "heroes/lumen/mass.jpg"
private const val ArtNight = "heroes/lumen/night.jpg"
private const val ArtMorning = "heroes/lumen/habits.jpg"
private const val ArtMeadow = "heroes/lumen/explore.jpg"
private const val ArtSaints = "heroes/lumen/orders.jpg"
private const val ArtChurch = "heroes/lumen/doctrine.jpg"
private const val ArtSunrise = "heroes/lumen/questions.jpg"
private const val ArtDivineMercy = "heroes/mysteries/divine_mercy.jpg"
private const val ArtAnnunciation = "heroes/mysteries/joyful_1_annunciation.jpg"
private const val ArtNativity = "heroes/mysteries/joyful_3_nativity.jpg"
private const val ArtResurrection = "heroes/mysteries/glorious_1_resurrection.jpg"
private const val ArtPentecost = "heroes/mysteries/glorious_3_pentecost.jpg"
private const val ArtCarrying = "heroes/mysteries/sorrowful_4_carrying.jpg"

/** Routes inside the Prayers / Novenas segments. */
private sealed interface PrayersRoute {
    data object Landing : PrayersRoute
    data class Category(val key: String) : PrayersRoute
    data object HowTo : PrayersRoute
    /** "¿Por qué quieres rezar?": every occasion, with today's highlighted. */
    data object Occasions : PrayersRoute
    /** The prayers for one occasion. */
    data class Occasion(val key: String) : PrayersRoute
    /** A prayer reader; [fromMorning] when it was opened from the Morning segment (Laudes), whose back returns there. */
    data class Prayer(val id: String, val fromMorning: Boolean = false) : PrayersRoute
    data object NovenaIndex : PrayersRoute
    data class NovenaOverview(val id: String) : PrayersRoute
    data class NovenaDay(val id: String, val day: Int) : PrayersRoute
    data object ChapletIndex : PrayersRoute
    data class ChapletOverview(val id: String) : PrayersRoute
    data object Morning : PrayersRoute
    data object Night : PrayersRoute
}

/** The five segments of Orar, in order. */
internal object PrayersSegment {
    const val PRAYERS = 0
    const val NOVENAS = 1
    const val CHAPLETS = 2
    const val MORNING = 3
    const val NIGHT = 4
}

/**
 * The Vatican devotional, the official novenas, the morning ritual with
 * Laudes and the night office, behind one segmented control.
 */
@Composable
fun PrayersAndNovenasScreen(
    repository: CatholicDataRepository,
    ttsManager: LiturgicalTtsManager,
    currentLanguage: AppLanguage,
    modifier: Modifier = Modifier,
    dao: SanctaFidesDao? = null,
    initialPrayerId: String? = null,
    /** Opens this novena's overview on arrival (the global search); an unknown id is ignored. */
    initialNovenaId: String? = null,
    /** Segment opened on arrival ([PrayersSegment]: 0 = Prayers, 1 = Novenas, 2 = Chaplets, 3 = Morning, 4 = Night). */
    initialTab: Int = 0,
    /** Night office opened on arrival when [initialTab] is [PrayersSegment.NIGHT]. */
    initialNightOfficeTab: Int = 0,
    onOpenRosary: () -> Unit = {},
    /** Opens the guided Divine Mercy chaplet. */
    onOpenGuidedChaplet: () -> Unit = {},
    /** Opens the guided reader on one chaplet of the catalogue. */
    onOpenChapletById: (String) -> Unit = {},
    /** Optional day when a saved reading location opens this novena. */
    initialNovenaDay: Int? = null,
    /** Back from the prayer or novena opened by a deep link leaves to the caller rather than the list. */
    onExitContext: (() -> Unit)? = null,
    onOpenNovenaRosary: (() -> Unit)? = null,
    onOpenNovenaChaplet: (() -> Unit)? = null,
    /** A03: «Acompañar una necesidad» opens Confession and the temptation guides where the host offers them. */
    onOpenConfession: (() -> Unit)? = null,
    onOpenTemptationGuides: (() -> Unit)? = null
) {
    val insets = AppEdgeToEdge()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var selectedTab by rememberSaveable { mutableIntStateOf(initialTab.coerceIn(PrayersSegment.PRAYERS, PrayersSegment.NIGHT)) }

    // ---- Prayers segment
    var prayerSearchQuery by rememberSaveable { mutableStateOf("") }
    var prayerSearchOpen by rememberSaveable { mutableStateOf(false) }
    var openPrayerId by rememberSaveable { mutableStateOf<String?>(null) }
    // The Morning segment's own reader (Laudes), kept apart from the Prayers segment's.
    var morningPrayerId by rememberSaveable { mutableStateOf<String?>(null) }
    var categoryKey by rememberSaveable { mutableStateOf<String?>(null) }
    var showHowTo by rememberSaveable { mutableStateOf(false) }
    var showOccasions by rememberSaveable { mutableStateOf(false) }
    var mercyDay by rememberSaveable { mutableIntStateOf(0) }
    var occasionKey by rememberSaveable { mutableStateOf<String?>(null) }
    // The Corona de San Miguel row opens its chaplet; its prayer page stays reachable (search, deep links).
    val openFromList: (VaticanPrayer) -> Unit = {
        if (it.id == "chaplet_of_st_michael") onOpenChapletById(com.example.data.repository.StMichaelChapletId) else openPrayerId = it.id
    }

    // A deep link opens its prayer once per arrival; an unknown id is ignored.
    var consumedPrayerLink by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(initialPrayerId) {
        if (initialPrayerId != null && initialPrayerId != consumedPrayerLink &&
            repository.vaticanPrayers.any { it.id == initialPrayerId }
        ) {
            consumedPrayerLink = initialPrayerId
            selectedTab = 0
            openPrayerId = initialPrayerId
        }
    }

    // ---- Novenas segment
    var novenaId by rememberSaveable { mutableStateOf<String?>(null) }
    var novenaReaderDay by rememberSaveable { mutableIntStateOf(0) } // 0 = overview
    var novenaSearchQuery by rememberSaveable { mutableStateOf("") }
    var novenaSearchOpen by rememberSaveable { mutableStateOf(false) }
    var novenaKind by rememberSaveable { mutableStateOf(NovenaKind.ALL.name) }
    var selectedNovenaTag by rememberSaveable { mutableStateOf<String?>(null) }
    var novenaOrigin by rememberSaveable { mutableStateOf(NovenaOrigin.ALL.name) }

    // ---- Chaplets segment
    var chapletId by rememberSaveable { mutableStateOf<String?>(null) }
    var chapletSearchQuery by rememberSaveable { mutableStateOf("") }
    var chapletSearchOpen by rememberSaveable { mutableStateOf(false) }
    var chapletGroup by rememberSaveable { mutableStateOf<String?>(null) }
    var chapletPurpose by rememberSaveable { mutableStateOf<String?>(null) }

    // ---- Night segment: a deep link opens its office's reader directly.
    var nightOffice by rememberSaveable {
        mutableIntStateOf(if (initialTab == PrayersSegment.NIGHT) initialNightOfficeTab.coerceIn(0, 2) else -1)
    }

    val catalog by repository.novenaCatalog.collectAsState()
    val catalogError by repository.novenaCatalogError.collectAsState()
    val novenas = catalog.orEmpty()
    // A deep link opens its novena once per arrival, as soon as the catalogue has loaded it.
    var consumedNovenaLink by rememberSaveable { mutableStateOf<String?>(null) }
    val novenaLink = initialNovenaId?.let { "$it:${initialNovenaDay ?: 0}" }
    LaunchedEffect(novenaLink, novenas.size) {
        if (initialNovenaId != null && novenaLink != consumedNovenaLink && novenas.any { it.id == initialNovenaId }) {
            consumedNovenaLink = novenaLink
            selectedTab = 1
            novenaId = initialNovenaId
            novenaReaderDay = initialNovenaDay ?: 0
        }
    }

    // One Room source of truth; old preferences are read only for the idempotent import.
    val extraStore = remember(context) { NovenaExtraDaysStore(context.applicationContext) }
    val legacyExtras = remember { extraStore.all() }
    val persistedProgress by remember(dao) { dao?.getAllNovenaProgress() ?: flowOf(emptyList()) }.collectAsState(initial = emptyList())
    val daySnapshot by remember(dao) { dao?.novenaDaySnapshot() ?: flowOf(emptyList()) }.collectAsState(initial = emptyList())
    val imported = daySnapshot.isNotEmpty()
    LaunchedEffect(dao) {
        if (dao != null) PersonalDataCommands.submit("novena-import") { dao.importLegacyNovenaDays(legacyExtras) }
    }
    val startedOn = remember(persistedProgress) { persistedProgress.filter { it.startDate > 0L }.associate { it.novenaId to it.startDate } }
    val daysPrayed = remember(persistedProgress, daySnapshot, imported) { novenaDaysPrayed(persistedProgress, daySnapshot, legacyExtras) }
    fun toggleNovenaDay(novena: Novena, day: Int) {
        if (novena.editoriallySuspended()) return
        val target = dao ?: return
        val id = novena.id
        val required = novena.dayNumbers().toSet()
        val complete = day !in daysPrayed[id].orEmpty()
        val app = context.applicationContext
        PersonalDataCommands.submit("novena:$id") {
            target.importLegacyNovenaDays(legacyExtras)
            target.setNovenaDay(id,day,complete,required)
            // A02: a novena notice already in the shade no longer asks for a day prayed today.
            runCatching { com.example.data.notices.NoticeScheduler.refreshPostedNovenaNotice(app) }
        }
    }
    fun resetNovena(novena: Novena) {
        if (novena.editoriallySuspended()) return
        val target = dao ?: return
        val id = novena.id
        val app = context.applicationContext
        val required = novena.dayNumbers().toSet()
        val message = currentLanguage.pick("Novena terminada", "Novena finished", "Novena encerrada")
        PersonalDataCommands.submit("novena:$id") {
            target.importLegacyNovenaDays(legacyExtras)
            target.finishNovena(id, required)
            android.os.Handler(android.os.Looper.getMainLooper()).post {
                android.widget.Toast.makeText(app, message, android.widget.Toast.LENGTH_SHORT).show()
            }
        }
    }

    val currentlySpeaking by ttsManager.currentlySpeaking.collectAsState()

    val route: PrayersRoute = when (selectedTab) {
        0 -> when {
            openPrayerId != null && repository.vaticanPrayers.any { it.id == openPrayerId } ->
                PrayersRoute.Prayer(openPrayerId!!)
            mercyDay > 0 && occasionKey == MercyNovenaInvitation.OCCASION_KEY &&
                novenas.any { it.id == MercyNovenaInvitation.NOVENA_ID && !it.editoriallySuspended() } ->
                PrayersRoute.NovenaDay(MercyNovenaInvitation.NOVENA_ID, mercyDay)
            showHowTo -> PrayersRoute.HowTo
            occasionKey != null && PrayerOccasionsCatalog.default.byKey(occasionKey!!) != null ->
                PrayersRoute.Occasion(occasionKey!!)
            showOccasions -> PrayersRoute.Occasions
            categoryKey != null -> PrayersRoute.Category(categoryKey!!)
            else -> PrayersRoute.Landing
        }
        1 -> {
            val id = novenaId
            when {
                id == null || novenas.none { it.id == id } -> PrayersRoute.NovenaIndex
                novenaReaderDay > 0 && novenas.none { it.id == id && it.editoriallySuspended() } -> PrayersRoute.NovenaDay(id, novenaReaderDay)
                else -> PrayersRoute.NovenaOverview(id)
            }
        }
        PrayersSegment.CHAPLETS -> chapletId?.takeIf { ChapletCatalog.default.get(it) != null }
            ?.let { PrayersRoute.ChapletOverview(it) } ?: PrayersRoute.ChapletIndex
        // Laudes opens from the Morning segment, and back returns there.
        PrayersSegment.MORNING -> morningPrayerId?.takeIf { id -> repository.vaticanPrayers.any { it.id == id } }
            ?.let { PrayersRoute.Prayer(it, fromMorning = true) } ?: PrayersRoute.Morning
        else -> PrayersRoute.Night
    }
    // Opening another page or leaving the screen ends the narration (and its notification).
    DisposableEffect(route) { onDispose { ttsManager.leaveScreen() } }

    // The tab root's title and view switcher, as the first rows of each list.
    val header: LazyListScope.() -> Unit = {
        item(key = "prayers_screen_title") {
            AppHeroHeader(
                assetPath = "heroes/lumen/prayers_lily.jpg",
                title = AppDestination.PRAYERS.title(currentLanguage),
                eyebrow = currentLanguage.pick("Ora sin cesar", "Pray without ceasing", "Orai sem cessar"),
                height = 260.dp,
                titleTag = "prayers_title"
            ) {
                if (selectedTab in PrayersSegment.PRAYERS..PrayersSegment.CHAPLETS) {
                    val open = when (selectedTab) {
                        PrayersSegment.PRAYERS -> prayerSearchOpen
                        PrayersSegment.NOVENAS -> novenaSearchOpen
                        else -> chapletSearchOpen
                    }
                    AppGlassIconButton(
                        icon = Icons.Outlined.Search,
                        contentDescription = currentLanguage.pick("Buscar", "Search", "Buscar"),
                        onClick = {
                            if (selectedTab == 0) {
                                prayerSearchOpen = !open
                                if (open) prayerSearchQuery = ""
                            } else if (selectedTab == PrayersSegment.CHAPLETS) {
                                chapletSearchOpen = !open
                                if (open) chapletSearchQuery = ""
                            } else {
                                novenaSearchOpen = !open
                                if (open) novenaSearchQuery = ""
                            }
                        },
                        onImage = true,
                        tag = "prayers_search_toggle"
                    )
                }
            }
        }
        item(key = "prayers_screen_tabs") {
            AppSegmentedTabs(
                options = listOf(
                    currentLanguage.pick("Oraciones", "Prayers", "Orações"),
                    currentLanguage.pick("Novenas", "Novenas", "Novenas"),
                    currentLanguage.pick("Coronillas", "Chaplets", "Terços"),
                    currentLanguage.pick("Mañana", "Morning", "Manhã"),
                    currentLanguage.pick("Noche", "Night", "Noite")
                ),
                selectedIndex = selectedTab,
                onSelect = { selectedTab = it },
                modifier = Modifier.testTag("prayers_segments"),
                optionTags = listOf("prayers_segment_prayers", "prayers_segment_novenas", "prayers_segment_chaplets",
                    "prayers_segment_morning", "prayers_segment_night"),
                // Owner, 4-dic: where the five full words cannot share the bar, clear shorter words, never a scroll.
                compactOptions = listOf(
                    currentLanguage.pick("Oración", "Prayers", "Orações"),
                    currentLanguage.pick("Novenas", "Novenas", "Novenas"),
                    currentLanguage.pick("Coronillas", "Chaplets", "Terços"),
                    currentLanguage.pick("Mañana", "Morning", "Manhã"),
                    currentLanguage.pick("Noche", "Night", "Noite")
                )
            )
        }
        if (selectedTab == 0 && (prayerSearchOpen || prayerSearchQuery.isNotEmpty())) {
            item(key = "prayer_search") {
                Spacer(Modifier.height(LocalAppDesign.current.spacing.cardGap))
                AppSearchBar(
                    value = prayerSearchQuery,
                    onValueChange = { prayerSearchQuery = it },
                    placeholder = currentLanguage.pick("Buscar una oración", "Search prayers", "Buscar uma oração"),
                    tag = "prayer_search_input"
                )
            }
        }
        if (selectedTab == 1 && (novenaSearchOpen || novenaSearchQuery.isNotEmpty())) {
            item(key = "novena_search") {
                Spacer(Modifier.height(LocalAppDesign.current.spacing.cardGap))
                AppSearchBar(
                    value = novenaSearchQuery,
                    onValueChange = { novenaSearchQuery = it },
                    placeholder = currentLanguage.pick("Buscar novena", "Search novenas", "Buscar novena"),
                    tag = "novena_search_input"
                )
            }
        }
        if (selectedTab == PrayersSegment.CHAPLETS && (chapletSearchOpen || chapletSearchQuery.isNotEmpty())) {
            item(key = "chaplet_search") {
                Spacer(Modifier.height(LocalAppDesign.current.spacing.cardGap))
                AppSearchBar(
                    value = chapletSearchQuery,
                    onValueChange = { chapletSearchQuery = it },
                    placeholder = currentLanguage.pick("Buscar coronilla", "Search chaplets", "Buscar terço"),
                    tag = "chaplet_search_input"
                )
            }
        }
        // Guided prayers sit below the segmented control so the control keeps
        // the same position on every segment (Prayers, Novenas, Night).
        if (selectedTab == 0) item(key = "pray_start_here") {
            val spacing = LocalAppDesign.current.spacing
            Spacer(Modifier.height(spacing.cardGap))
            val width = LocalConfiguration.current.screenWidthDp
            val twoColumns = width >= 360 && LocalDensity.current.fontScale < 1.4f &&
                (width >= 400 || !com.example.ui.design.appLargeText())
            data class Guide(val title: String, val asset: String, val action: () -> Unit, val tag: String)
            val guides = listOf(
                Guide(currentLanguage.pick("Rosario", "Rosary", "Terço"), ArtMary, onOpenRosary, "nav_rosary"),
                Guide(currentLanguage.pick("Coronilla de la Divina Misericordia", "Chaplet of Divine Mercy", "Terço da Divina Misericórdia"), ArtDivineMercy, onOpenGuidedChaplet, "open_chaplet_row")
            )
            AppGrid(guides, columns = if (twoColumns) 2 else 1, spacing = spacing.cardGap, modifier = Modifier.testTag("pray_primary_guides")) { guide, cell ->
                AppGuidedPrayerCard(
                    title = guide.title,
                    meta = currentLanguage.pick("Oración guiada", "Guided prayer", "Oração guiada"),
                    assetPath = guide.asset,
                    onClick = guide.action,
                    aspectRatio = if (twoColumns) 0.95f else 16f / 9f,
                    modifier = cell,
                    tag = guide.tag
                )
            }
            Spacer(Modifier.height(spacing.cardGap))
            com.example.ui.design.AppListGroup {
                Column(Modifier.testTag("pray_beginner_start")) {
                    com.example.ui.design.AppListRow(
                        currentLanguage.pick("Ayúdame a orar", "Help me pray", "Ajude-me a rezar"),
                        subtitle = currentLanguage.pick("Una guía sencilla para empezar", "A simple guide to begin", "Um guia simples para começar"),
                        leadingIcon = com.example.ui.design.AppIcons.pair(com.example.ui.design.AppIconSlot.BEGINNER).first,
                        onClick = { showHowTo = true },
                        modifier = Modifier.testTag("how_to_pray_toggle")
                    )
                }
            }
        }
    }

    val bottomPadding = insets.calculateBottomPadding() + 32.dp

    Box(
        modifier
            .fillMaxSize()
            .testTag("prayers_and_novenas_screen")
    ) {
        Crossfade(targetState = route, animationSpec = tween(240), label = "prayersRoute") { r ->
            when (r) {
                PrayersRoute.Landing -> PrayersLanding(
                    header = header,
                    repository = repository,
                    currentLanguage = currentLanguage,
                    searchQuery = prayerSearchQuery,
                    onClearSearch = { prayerSearchQuery = "" },
                    currentlySpeaking = currentlySpeaking,
                    onListen = { p ->
                        if (currentlySpeaking != null) ttsManager.stop()
                        else ttsManager.speakDialogue(
                            p.leaderText.get(currentLanguage),
                            p.responseText?.get(currentLanguage) ?: "",
                            p.title.get(currentLanguage)
                        )
                    },
                    onOpenPrayer = { openFromList(it) },
                    onOpenCategory = { categoryKey = it },
                    onOpenOccasions = { showOccasions = true },
                    onOpenOccasion = { occasionKey = it },
                    onOpenConfession = onOpenConfession,
                    onOpenTemptationGuides = onOpenTemptationGuides,
                    onOpenNightRitual = { nightOffice = 2; selectedTab = PrayersSegment.NIGHT },
                    bottomPadding = bottomPadding
                )

                PrayersRoute.Occasions -> {
                    AppBackHandler { showOccasions = false }
                    PrayerOccasionsPage(
                        repository = repository,
                        currentLanguage = currentLanguage,
                        onOpenOccasion = { occasionKey = it },
                        bottomPadding = bottomPadding
                    )
                }

                is PrayersRoute.Occasion -> {
                    AppBackHandler { occasionKey = null }
                    PrayerOccasionPage(
                        key = r.key,
                        onOpenChaplet = onOpenGuidedChaplet,
                        onPrayBoth = { today ->
                            mercyDay = mercyIntentionDay(today, daysPrayed[MercyNovenaInvitation.NOVENA_ID].orEmpty())
                        },
                        repository = repository,
                        currentLanguage = currentLanguage,
                        onOpenPrayer = { openFromList(it) },
                        onOpenNovena = { id -> selectedTab = PrayersSegment.NOVENAS; novenaId = id; novenaReaderDay = 0 },
                        bottomPadding = bottomPadding
                    )
                }

                is PrayersRoute.Category -> {
                    AppBackHandler { categoryKey = null }
                    PrayerCategoryPage(
                        key = r.key,
                        repository = repository,
                        currentLanguage = currentLanguage,
                        onOpenPrayer = { openFromList(it) },
                        bottomPadding = bottomPadding
                    )
                }

                PrayersRoute.HowTo -> {
                    AppBackHandler { showHowTo = false }
                    HowToPrayPage(currentLanguage = currentLanguage, bottomPadding = bottomPadding)
                }

                is PrayersRoute.Prayer -> {
                    val prayer = repository.vaticanPrayers.first { it.id == r.id }
                    AppBackHandler {
                        if (r.fromMorning) morningPrayerId = null
                        else if (onExitContext != null && openPrayerId == consumedPrayerLink) onExitContext() else openPrayerId = null
                    }
                    PrayerDetailView(
                        prayer = prayer,
                        currentLanguage = currentLanguage,
                        currentlySpeaking = currentlySpeaking,
                        onPlayAudio = {
                            ttsManager.speakDialogue(
                                prayer.leaderText.get(currentLanguage),
                                prayer.responseText?.get(currentLanguage) ?: "",
                                prayer.title.get(currentLanguage)
                            )
                        },
                        onStopAudio = { ttsManager.stop() },
                        bottomPadding = bottomPadding
                    )
                }

                PrayersRoute.NovenaIndex -> {
                    AppBackHandler(enabled = novenaKind != NovenaKind.ALL.name || selectedNovenaTag != null || novenaOrigin != NovenaOrigin.ALL.name || novenaSearchOpen || novenaSearchQuery.isNotEmpty()) {
                        novenaKind = NovenaKind.ALL.name; selectedNovenaTag = null; novenaOrigin = NovenaOrigin.ALL.name
                        novenaSearchOpen = false; novenaSearchQuery = ""
                    }
                    NovenaIndexView(
                    header = header,
                    novenas = novenas,
                    currentLanguage = currentLanguage,
                    searchQuery = novenaSearchQuery,
                    onSearchQueryChange = { novenaSearchQuery = it },
                    kind = NovenaKind.valueOf(novenaKind),
                    onKind = { novenaKind = it.name },
                    selectedTag = selectedNovenaTag,
                    onSelectTag = { selectedNovenaTag = it },
                    origin = NovenaOrigin.valueOf(novenaOrigin),
                    onOrigin = { novenaOrigin = it.name },
                    daysPrayed = daysPrayed,
                    startedOn = startedOn,
                    onOpenNovena = {
                        novenaId = it.id
                        novenaReaderDay = 0
                    },
                    bottomPadding = bottomPadding,
                    isLoading = catalog == null && !catalogError,
                    hasError = catalogError,
                    onRetry = repository::reloadNovenas
                )
                }

                is PrayersRoute.NovenaOverview -> {
                    AppBackHandler { if (onExitContext != null && novenaId == initialNovenaId && consumedNovenaLink == novenaLink) onExitContext() else novenaId = null }
                    NovenaBodyContent(repository, r.id, currentLanguage) { novena ->
                    NovenaOverviewView(
                        novena = novena,
                        currentLanguage = currentLanguage,
                        daysPrayed = daysPrayed[novena.id].orEmpty(),
                        startedOn = startedOn[novena.id],
                        onOpenDay = { novenaReaderDay = it },
                        onToggleDay = { toggleNovenaDay(novena, it) },
                        onReset = { resetNovena(novena) },
                        bottomPadding = bottomPadding
                    )
                    }
                }

                is PrayersRoute.NovenaDay -> {
                    val combined = selectedTab == PrayersSegment.PRAYERS && r.id == MercyNovenaInvitation.NOVENA_ID
                    AppBackHandler {
                        if (combined) mercyDay = 0
                        else if (r.id == initialNovenaId && initialNovenaDay != null && onExitContext != null) onExitContext()
                        else novenaReaderDay = 0
                    }
                    NovenaBodyContent(repository, r.id, currentLanguage) { novena ->
                    NovenaDayView(
                        novena = novena,
                        currentLanguage = currentLanguage,
                        activeDay = r.day,
                        onSelectDay = { if (combined) mercyDay = it else novenaReaderDay = it },
                        onContinueChaplet = if (combined) onOpenNovenaChaplet ?: onOpenGuidedChaplet else null,
                        daysPrayed = daysPrayed[novena.id].orEmpty(),
                        currentlySpeaking = currentlySpeaking,
                        onListen = { text, title -> ttsManager.speakSingle(text, title = title) },
                        onStop = { ttsManager.stop() },
                        onToggleDay = { toggleNovenaDay(novena, it) },
                        onOpenRosary = onOpenNovenaRosary
                    )
                    }
                }

                PrayersRoute.ChapletIndex -> {
                    // Back undoes a choice or a search before it leaves the section.
                    AppBackHandler(enabled = chapletPurpose != null || chapletGroup != null || chapletSearchOpen || chapletSearchQuery.isNotEmpty()) {
                        chapletPurpose = null; chapletGroup = null; chapletSearchOpen = false; chapletSearchQuery = ""
                    }
                    ChapletIndexView(
                    header = header,
                    currentLanguage = currentLanguage,
                    searchQuery = chapletSearchQuery,
                    onSearchQueryChange = { chapletSearchQuery = it },
                    group = ChapletGroup.parse(chapletGroup),
                    onGroup = { chapletGroup = it?.key },
                    purpose = ChapletPurpose.parse(chapletPurpose),
                    onPurpose = { chapletPurpose = it?.key },
                    onOpenChaplet = { chapletId = it.id },
                    onOpenDivineMercy = onOpenGuidedChaplet,
                    bottomPadding = bottomPadding
                )
                }

                is PrayersRoute.ChapletOverview -> {
                    AppBackHandler { chapletId = null }
                    ChapletOverviewView(
                        chaplet = ChapletCatalog.default.get(r.id)!!,
                        repository = repository,
                        currentLanguage = currentLanguage,
                        onPray = { onOpenChapletById(r.id) },
                        onOpenPurpose = { chapletPurpose = it.key; chapletGroup = null; chapletSearchQuery = ""; chapletId = null },
                        bottomPadding = bottomPadding
                    )
                }

                PrayersRoute.Morning -> MorningPrayersPage(
                    header = header,
                    repository = repository,
                    currentLanguage = currentLanguage,
                    onOpenLaudes = { morningPrayerId = "laudes" },
                    bottomPadding = bottomPadding
                )

                PrayersRoute.Night -> NightPrayersScreen(
                    repository = repository,
                    ttsManager = ttsManager,
                    currentLanguage = currentLanguage,
                    header = header,
                    openOffice = nightOffice,
                    onOpenOffice = { nightOffice = it }
                )
            }
        }
    }
}

// =================================================================== landing

/** One prayer-category tile: a thematic tag or a [PrayerCategory]; "all" carries neither. */
private data class PrayerCategoryTile(
    val key: String,
    val label: String,
    val icon: ImageVector,
    val tag: String?,
    val category: PrayerCategory?
)

private val basicPrayerCross by lazy {
    ImageVector.Builder("BasicPrayerCross", 24.dp, 24.dp, 24f, 24f).apply {
        path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.75f, strokeLineCap = StrokeCap.Round) {
            moveTo(12f, 3f); lineTo(12f, 21f)
            moveTo(5f, 9f); lineTo(19f, 9f)
        }
    }.build()
}

private fun prayerTiles(language: AppLanguage): List<PrayerCategoryTile> = listOf(
    PrayerCategoryTile("basic", language.pick("Básicas", "Basics", "Básicas"), basicPrayerCross, null, PrayerCategory.BASIC),
    PrayerCategoryTile("all", language.pick("Intenciones", "Intentions", "Intenções"), Icons.Outlined.FavoriteBorder, null, null),
    PrayerCategoryTile("family", language.pick("Familia", "Family", "Família"), Icons.Outlined.People, "family", null),
    PrayerCategoryTile("protection", language.pick("Protección", "Protection", "Proteção"), Icons.Outlined.Shield, "protection", null),
    PrayerCategoryTile("health", language.pick("Sanación", "Healing", "Cura"), Icons.Outlined.AutoAwesome, "health", null),
    PrayerCategoryTile("forgiveness", language.pick("Perdón", "Forgiveness", "Perdão"), Icons.Outlined.AllInclusive, "forgiveness", null)
)

/** The Church's first prayers, in the order a child learns them. */
private val FundamentalOrder = listOf("sign_of_the_cross", "our_father", "hail_mary", "glory_be", "creed")

/** Seasonal prayers: id → season they belong to. */
private val SeasonalPrayers = listOf(
    "advent_antiphons" to LiturgicalSeason.ADVENT,
    "christmas_prayer" to LiturgicalSeason.CHRISTMAS,
    "lenten_prayer" to LiturgicalSeason.LENT,
    "easter_prayer" to LiturgicalSeason.EASTER,
    "regina_caeli" to LiturgicalSeason.EASTER
)

private fun seasonDot(season: LiturgicalSeason): Color = when (season) {
    LiturgicalSeason.ADVENT, LiturgicalSeason.LENT, LiturgicalSeason.HOLY_WEEK -> lumenLiturgicalColor("violet")
    LiturgicalSeason.CHRISTMAS, LiturgicalSeason.EASTER -> lumenLiturgicalColor("white")
    LiturgicalSeason.TRIDUUM -> lumenLiturgicalColor("red")
    LiturgicalSeason.ORDINARY_TIME -> lumenLiturgicalColor("green")
}

private fun categoryIcon(category: PrayerCategory): ImageVector = when (category) {
    PrayerCategory.BASIC -> basicPrayerCross
    PrayerCategory.MORNING_NIGHT -> Icons.Outlined.WbTwilight
    PrayerCategory.MARIAN -> Icons.Outlined.LocalFlorist
    PrayerCategory.EUCHARISTIC -> Icons.Outlined.WbSunny
    PrayerCategory.HOLY_SPIRIT -> Icons.Outlined.LocalFireDepartment
    PrayerCategory.PROTECTION -> Icons.Outlined.Shield
    PrayerCategory.INTERCESSION -> Icons.Outlined.VolunteerActivism
    PrayerCategory.ANGELUS -> Icons.Outlined.NotificationsNone
}

private fun prayerGroupPosition(index: Int, size: Int): GroupPosition = when {
    size == 1 -> GroupPosition.Single
    index == 0 -> GroupPosition.First
    index == size - 1 -> GroupPosition.Last
    else -> GroupPosition.Middle
}

@Composable
private fun PrayersLanding(
    header: LazyListScope.() -> Unit,
    repository: CatholicDataRepository,
    currentLanguage: AppLanguage,
    searchQuery: String,
    onClearSearch: () -> Unit,
    currentlySpeaking: String?,
    onListen: (VaticanPrayer) -> Unit,
    onOpenPrayer: (VaticanPrayer) -> Unit,
    onOpenCategory: (String) -> Unit,
    onOpenOccasions: () -> Unit,
    onOpenOccasion: (String) -> Unit,
    onOpenConfession: (() -> Unit)? = null,
    onOpenTemptationGuides: (() -> Unit)? = null,
    onOpenNightRitual: (() -> Unit)? = null,
    bottomPadding: Dp
) {
    val design = LocalAppDesign.current
    val all = repository.vaticanPrayers
    val today by repository.currentDate.collectAsState()
    val rules by repository.calendarRules.collectAsState()
    val dayInfo = remember(today, rules) { LiturgicalCalendar.dayInfo(today, rules) }
    val occasionHighlights = remember(all, today, rules) { occasionHighlightsOn(all, today, rules) }
    val seasonPrayer = remember(all, dayInfo) {
        val id = seasonPrayerId(dayInfo)
        all.firstOrNull { it.id == id } ?: all.firstOrNull { it.id == "our_father" } ?: all.firstOrNull()
    }

    LazyColumn(Modifier.fillMaxSize().testTag("prayers_landing"), contentPadding = PaddingValues(bottom = bottomPadding)) {
        header()

        if (searchQuery.isNotBlank()) {
            val results = repository.searchPrayers(query = searchQuery)
            item(key = "results_header") {
                PrayerSectionHeader(
                    title = currentLanguage.pick("Resultados", "Results", "Resultados"),
                    trailing = "${results.size}"
                )
            }
            if (results.isEmpty()) {
                item(key = "results_empty") {
                    EmptyCard(
                        title = currentLanguage.pick("Ninguna oración coincide", "No matching prayers", "Nenhuma oração corresponde"),
                        body = currentLanguage.pick(
                            "Prueba otra palabra o elige otra intención.",
                            "Try another word or choose another intention.",
                            "Tente outra palavra ou escolha outra intenção."
                        ),
                        actionLabel = currentLanguage.pick("Ver todas", "Show all prayers", "Ver todas"),
                        actionTag = "prayer_clear_filters",
                        onAction = onClearSearch
                    )
                }
            } else {
                itemsIndexed(results, key = { _, p -> "result_${p.id}" }) { index, prayer ->
                    AppGroupedRow(
                        title = prayer.title.get(currentLanguage),
                        subtitle = prayer.category.title.get(currentLanguage),
                        position = prayerGroupPosition(index, results.size),
                        onClick = { onOpenPrayer(prayer) },
                        tag = "prayer_row_${prayer.id}"
                    )
                }
            }
            return@LazyColumn
        }

        item(key = "tiles") {
            Spacer(Modifier.height(design.spacing.sectionGap))
            AppGrid(
                items = prayerTiles(currentLanguage),
                columns = 3,
                spacing = design.spacing.cardGap,
                modifier = Modifier.testTag("prayer_theme_picker")
            ) { tile, m ->
                AppCategoryTile(
                    label = tile.label,
                    icon = tile.icon,
                    onClick = { onOpenCategory(tile.key) },
                    modifier = m,
                    tag = "prayer_category_tile_${tile.key}"
                )
            }
        }

        if (PrayerOccasionsCatalog.default.occasions.isNotEmpty()) {
            item(key = "occasions") {
                PrayerSectionHeader(currentLanguage.pick("¿Por qué quieres rezar?", "What are you praying for?", "Por que você quer rezar?"))
                val shown = occasionHighlights.take(3)
                Column(Modifier.testTag("prayer_occasions_entry")) {
                    val rows = shown.size + 1
                    shown.forEachIndexed { i, h ->
                        OccasionHighlightRow(h, currentLanguage, prayerGroupPosition(i, rows)) { onOpenOccasion(h.occasion.key) }
                    }
                    AppGroupedRow(
                        title = currentLanguage.pick("Ver todas las ocasiones", "See all occasions", "Ver todas as ocasiões"),
                        subtitle = currentLanguage.pick(
                            "Pedir, agradecer, calma, trabajo, santos, la Virgen…",
                            "Asking, thanks, calm, work, saints, Our Lady…",
                            "Pedir, agradecer, calma, trabalho, santos, Nossa Senhora…"
                        ),
                        leadingIcon = Icons.Outlined.Explore,
                        position = if (rows == 1) GroupPosition.Single else GroupPosition.Last,
                        onClick = onOpenOccasions,
                        tag = "prayer_occasions_all"
                    )
                }
            }
        }

        if (seasonPrayer != null) {
            item(key = "season_prayer") {
                PrayerSectionHeader(currentLanguage.pick("Para este tiempo", "For this season", "Para este tempo"))
                SeasonPrayerCard(
                    prayer = seasonPrayer,
                    dayInfo = dayInfo,
                    currentLanguage = currentLanguage,
                    speaking = currentlySpeaking != null,
                    onOpen = { onOpenPrayer(seasonPrayer) },
                    onListen = { onListen(seasonPrayer) }
                )
            }
        }

        item(key = "prayer_guides") {
            PrayerGuideEntries(
                repository, currentLanguage,
                onOpenOccasion = onOpenOccasion,
                onOpenConfession = onOpenConfession,
                onOpenTemptationGuides = onOpenTemptationGuides,
                onOpenNightRitual = onOpenNightRitual
            ) { id ->
                all.firstOrNull { it.id == id }?.let(onOpenPrayer)
            }
        }

        item(key = "fundamentals") {
            val fundamentals = FundamentalOrder.mapNotNull { id -> all.firstOrNull { it.id == id } }
            val basicCount = all.count { it.category == PrayerCategory.BASIC }
            PrayerSectionHeader(currentLanguage.pick("Fundamentales", "Fundamentals", "Fundamentais"))
            Column {
                val rows = fundamentals.size + 1
                fundamentals.forEachIndexed { i, prayer ->
                    AppGroupedRow(
                        title = prayer.title.get(currentLanguage),
                        position = prayerGroupPosition(i, rows),
                        onClick = { onOpenPrayer(prayer) },
                        tag = "prayer_row_${prayer.id}"
                    )
                }
                AppGroupedRow(
                    title = currentLanguage.pick("Ver todas", "See all", "Ver todas"),
                    trailingText = "$basicCount",
                    position = GroupPosition.Last,
                    onClick = { onOpenCategory("basic") },
                    tag = "prayer_fundamentals_all"
                )
            }
        }

        item(key = "seasons") {
            val rows = SeasonalPrayers.mapNotNull { (id, season) -> all.firstOrNull { it.id == id }?.let { it to season } }
            if (rows.isNotEmpty()) {
                PrayerSectionHeader(currentLanguage.pick("Tiempos litúrgicos", "Liturgical seasons", "Tempos litúrgicos"))
                Column {
                    rows.forEachIndexed { i, (prayer, season) ->
                        val now = season == dayInfo.season ||
                            (season == LiturgicalSeason.LENT && dayInfo.season == LiturgicalSeason.HOLY_WEEK)
                        DotRow(
                            title = prayer.title.get(currentLanguage),
                            subtitle = season.displayName.get(currentLanguage),
                            dot = seasonDot(season),
                            trailingText = if (now) currentLanguage.pick("Ahora", "Now", "Agora") else null,
                            position = prayerGroupPosition(i, rows.size),
                            onClick = { onOpenPrayer(prayer) },
                            tag = "prayer_row_${prayer.id}"
                        )
                    }
                }
            }
        }

        item(key = "devotions") {
            val cats = PrayerCategory.entries.filter { it != PrayerCategory.BASIC }
                .map { c -> c to all.count { it.category == c } }
                .filter { it.second > 0 }
            PrayerSectionHeader(currentLanguage.pick("Más devociones", "More devotions", "Mais devoções"))
            Column {
                cats.forEachIndexed { i, (category, count) ->
                    AppGroupedRow(
                        title = categoryShortTitle(category, currentLanguage),
                        leadingIcon = categoryIcon(category),
                        trailingText = "$count",
                        position = prayerGroupPosition(i, cats.size),
                        onClick = { onOpenCategory("cat_${category.name}") },
                        tag = "prayer_devotion_${category.name.lowercase()}"
                    )
                }
            }
        }
    }
}

// =================================================================== morning

/**
 * Orar › Mañana: the owner's morning ritual, open from the start, and Laudes (the bundled selection
 * and today's full office on iBreviary). Showing it counts as opening the ritual today, which Home's
 * «Oración del momento» reads.
 */
@Composable
private fun MorningPrayersPage(
    header: LazyListScope.() -> Unit,
    repository: CatholicDataRepository,
    currentLanguage: AppLanguage,
    onOpenLaudes: () -> Unit,
    bottomPadding: Dp
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val today = rememberToday()
    // Only a morning visit (04:00–11:59) counts as having opened the ritual today.
    val clock = rememberLifecycleClock()
    val countsNow = morningRitualCountsAt(clock.hour)
    LaunchedEffect(today, countsNow) { if (countsNow) MorningRitualLog.markOpened(context, today) }
    val all = repository.vaticanPrayers
    var ritualExpanded by rememberSaveable { mutableStateOf(true) }
    var browserFailed by rememberSaveable { mutableStateOf(false) }
    val laudes = remember(all) { all.firstOrNull { it.id == "laudes" } }
    val candle = rememberCandlelight(auto = false)
    MorningCandlelight(candle, all, currentLanguage)
    LazyColumn(Modifier.fillMaxSize().testTag("prayers_morning"), contentPadding = PaddingValues(bottom = bottomPadding)) {
        header()
        item(key = "morning_lead") { Spacer(Modifier.height(LocalAppDesign.current.spacing.cardGap)) }
        morningRitual(all, currentLanguage, ritualExpanded) { ritualExpanded = !ritualExpanded }
        item(key = "morning_candlelight") {
            CandlelightButton(currentLanguage, candle, Modifier.padding(horizontal = LocalAppDesign.current.spacing.gutter))
        }
        item(key = "morning_laudes") {
            PrayerSectionHeader(currentLanguage.pick("Laudes", "Lauds", "Laudes"))
            com.example.ui.design.AppListGroup {
                if (laudes != null) com.example.ui.design.AppListRow(
                    currentLanguage.pick("Guía de Laudes", "Guide to Lauds", "Guia de Laudes"),
                    subtitle = currentLanguage.pick("Para rezar al amanecer", "To pray at daybreak", "Para rezar ao amanhecer"),
                    leadingIcon = Icons.Outlined.WbSunny,
                    onClick = onOpenLaudes,
                    modifier = Modifier.testTag("morning_segment_laudes")
                )
                com.example.ui.design.AppListRow(
                    currentLanguage.pick("Oficio completo de hoy", "Today’s full office", "Ofício completo de hoje"),
                    subtitle = currentLanguage.pick("En iBreviary, en el navegador", "On iBreviary, in the browser", "No iBreviary, no navegador"),
                    leadingIcon = Icons.AutoMirrored.Outlined.OpenInNew,
                    showsNavigationAffordance = false,
                    onClick = { browserFailed = runCatching { uriHandler.openUri(laudsUrl(currentLanguage, today)) }.isFailure },
                    modifier = Modifier.testTag("morning_segment_laudes_ibreviary")
                )
            }
            if (browserFailed) Text(
                currentLanguage.pick(
                    "No se pudo abrir el navegador. Comprueba si tienes uno disponible.",
                    "The browser could not open. Check that one is available.",
                    "Não foi possível abrir o navegador. Confira se há um disponível."
                ),
                style = LocalAppTextStyles.current.footnote,
                color = LocalAppDesign.current.palette.textSecondary,
                modifier = Modifier.padding(horizontal = LocalAppDesign.current.spacing.gutter, vertical = 8.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite }
            )
        }
    }
}

private fun categoryShortTitle(category: PrayerCategory, language: AppLanguage): String = when (category) {
    PrayerCategory.BASIC -> language.pick("Fundamentales", "Fundamentals", "Fundamentais")
    PrayerCategory.MORNING_NIGHT -> language.pick("Mañana y noche", "Morning and night", "Manhã e noite")
    PrayerCategory.MARIAN -> language.pick("Devoción mariana", "Marian devotion", "Devoção mariana")
    PrayerCategory.EUCHARISTIC -> language.pick("Eucaristía y adoración", "Eucharist and adoration", "Eucaristia e adoração")
    PrayerCategory.HOLY_SPIRIT -> language.pick("Al Espíritu Santo", "To the Holy Spirit", "Ao Espírito Santo")
    PrayerCategory.PROTECTION -> language.pick("Protección y sanación", "Protection and healing", "Proteção e cura")
    PrayerCategory.INTERCESSION -> language.pick("Santos y peticiones", "Saints and petitions", "Santos e pedidos")
    PrayerCategory.ANGELUS -> language.pick("Ángelus y Regina Caeli", "Angelus and Regina Caeli", "Angelus e Regina Caeli")
}

/** The season's prayer: dot + season eyebrow, title, a two-line excerpt, listen. */
@Composable
private fun SeasonPrayerCard(
    prayer: VaticanPrayer,
    dayInfo: LiturgicalDayInfo,
    currentLanguage: AppLanguage,
    speaking: Boolean,
    onOpen: () -> Unit,
    onListen: () -> Unit
) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    val season = dayInfo.season.displayName.get(currentLanguage)
    val week = if (dayInfo.weekOfSeason > 0) {
        currentLanguage.pick("Semana ${dayInfo.weekOfSeason}", "Week ${dayInfo.weekOfSeason}", "Semana ${dayInfo.weekOfSeason}")
    } else null
    AppGlassSurface(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = design.spacing.gutter)
            .testTag("season_prayer"),
        onClick = onOpen,
        contentPadding = PaddingValues(design.spacing.cardPadding)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AppSeasonDot(lumenLiturgicalColor(dayInfo.color.name, dayInfo.color.hex), size = 9.dp)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        listOfNotNull(season, week).joinToString(" · "),
                        style = styles.footnote,
                        color = p.textSecondary,
                        maxLines = com.example.ui.design.appMaxLines(1),
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(prayer.title.get(currentLanguage), style = styles.title2, color = p.textPrimary)
                Spacer(Modifier.height(6.dp))
                Text(
                    plainPrayerText(prayer.leaderText.get(currentLanguage)),
                    style = styles.callout,
                    color = p.textSecondary,
                    maxLines = com.example.ui.design.appMaxLines(2),
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(12.dp))
            AppRoundPlayButton(
                playing = speaking,
                onClick = onListen,
                contentDescription = if (speaking) currentLanguage.pick("Detener", "Stop", "Parar")
                else currentLanguage.pick("Escuchar", "Listen", "Ouvir"),
                tag = "season_prayer_listen"
            )
        }
    }
}

/** A grouped row led by a liturgical colour dot. */
@Composable
private fun DotRow(
    title: String,
    subtitle: String?,
    dot: Color,
    trailingText: String?,
    position: GroupPosition,
    onClick: () -> Unit,
    tag: String
) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    Column(Modifier.groupedItem(position).testTag(tag)) {
        Row(
            Modifier
                .fillMaxWidth()
                .lumenPress(onClick, 0.99f)
                .heightIn(min = design.spacing.rowMinHeight)
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.width(22.dp), contentAlignment = Alignment.Center) { AppSeasonDot(dot, size = 10.dp) }
            Spacer(Modifier.width(16.dp))
            val stacked = com.example.ui.design.appLargeText() && !trailingText.isNullOrBlank()
            Column(Modifier.weight(1f)) {
                Text(title, style = styles.body, color = p.textPrimary)
                val second = if (stacked) listOfNotNull(subtitle, trailingText).joinToString(" · ") else subtitle
                if (second != null) {
                    Spacer(Modifier.height(2.dp))
                    Text(second, style = styles.footnote, color = p.textSecondary)
                }
            }
            if (trailingText != null && !stacked) {
                Spacer(Modifier.width(10.dp))
                Text(trailingText, style = styles.subhead, color = p.textSecondary, maxLines = com.example.ui.design.appMaxLines(1))
            }
            Spacer(Modifier.width(10.dp))
            com.example.ui.design.AppChevron()
        }
        if (position == GroupPosition.First || position == GroupPosition.Middle) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(start = 56.dp)
                    .height(0.5.dp)
                    .background(p.separator)
            )
        }
    }
}

/** Section title (title3) with optional trailing count, on the 28dp section rhythm. */
@Composable
internal fun PrayerSectionHeader(title: String, trailing: String? = null, modifier: Modifier = Modifier) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    Row(
        modifier
            .fillMaxWidth()
            .padding(horizontal = design.spacing.gutter)
            .padding(top = design.spacing.sectionGap, bottom = design.spacing.cardGap),
        verticalAlignment = Alignment.Bottom
    ) {
        Text(
            title,
            style = styles.title3,
            color = design.palette.textPrimary,
            modifier = Modifier
                .weight(1f)
                .semantics { heading() }
        )
        if (trailing != null) {
            Text(trailing, style = styles.subhead, color = design.palette.textSecondary)
        }
    }
}

/** A designed empty state: glass card, outline glyph, copy and a way back. */
@Composable
private fun EmptyCard(
    title: String,
    body: String,
    actionLabel: String,
    actionTag: String,
    onAction: () -> Unit
) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    AppGlassSurface(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = design.spacing.gutter),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 28.dp)
    ) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            AppStateIllustration(R.drawable.ill_empty_search)
            Spacer(Modifier.height(12.dp))
            Text(title, style = styles.headline, color = p.textPrimary, textAlign = TextAlign.Center, modifier = Modifier.semantics { heading() })
            Spacer(Modifier.height(4.dp))
            Text(body, style = styles.subhead, color = p.textSecondary, textAlign = TextAlign.Center)
            Spacer(Modifier.height(18.dp))
            AppSecondaryCapsule(label = actionLabel, onClick = onAction, tag = actionTag)
        }
    }
}

/**
 * Lectionary keys of the Marian solemnities/feasts in the General Calendar:
 * on these, the season prayer yields to a Marian prayer.
 */
private val MarianSeasonKeys = setOf(
    "mary_mother_of_god",
    "annunciation",
    "assumption",
    "immaculate_conception"
)

/** The season prayer's id, resolved by stable data ids. */
private fun seasonPrayerId(info: LiturgicalDayInfo): String = when {
    info.lectionaryKey in MarianSeasonKeys -> "memorare"
    info.season == LiturgicalSeason.LENT ||
        info.season == LiturgicalSeason.HOLY_WEEK ||
        info.season == LiturgicalSeason.TRIDUUM -> "act_of_contrition"
    info.season == LiturgicalSeason.ADVENT -> "advent_antiphons"
    info.season == LiturgicalSeason.EASTER -> "easter_prayer"
    info.season == LiturgicalSeason.CHRISTMAS -> "christmas_prayer"
    else -> "our_father"
}

// ============================================================ category page

private val IntentionChipTags = listOf("impossible", "peace", "work", "faith", "mercy", "trust", "mission")

private fun intentionLabel(tag: String, language: AppLanguage): String = when (tag) {
    "peace" -> language.pick("Paz", "Peace", "Paz")
    "work" -> language.pick("Trabajo", "Work", "Trabalho")
    "faith" -> language.pick("Fe", "Faith", "Fé")
    "mercy" -> language.pick("Misericordia", "Mercy", "Misericórdia")
    "trust" -> language.pick("Confianza", "Trust", "Confiança")
    "mission" -> language.pick("Misiones", "Missions", "Missões")
    "impossible" -> language.pick("Casos imposibles/difíciles", "Impossible/difficult cases", "Casos impossíveis/difíceis")
    else -> tag
}

private fun prayerIntentionIcon(tag: String): ImageVector = when (tag) {
    "peace" -> Icons.Outlined.WbTwilight
    "work" -> Icons.Outlined.Work
    "faith" -> Icons.Outlined.Church
    "mercy" -> Icons.Outlined.VolunteerActivism
    "trust" -> Icons.Outlined.Anchor
    "mission" -> Icons.Outlined.Public
    "impossible" -> Icons.Outlined.Shield
    else -> Icons.Outlined.LocalFlorist
}

private fun categoryArt(key: String): String = when (key) {
    "basic" -> ArtLily
    "all" -> ArtMeadow
    "family" -> ArtMaryJesus
    "protection" -> ArtChurch
    "health" -> ArtChrist
    "forgiveness" -> ArtCarrying
    "cat_MORNING_NIGHT" -> ArtMorning
    "cat_MARIAN" -> ArtMary
    "cat_EUCHARISTIC" -> ArtMass
    "cat_HOLY_SPIRIT" -> ArtPentecost
    "cat_PROTECTION" -> ArtChurch
    "cat_INTERCESSION" -> ArtSaints
    "cat_ANGELUS" -> ArtAngelus
    else -> ArtLily
}

@Composable
private fun PrayerCategoryPage(
    key: String,
    repository: CatholicDataRepository,
    currentLanguage: AppLanguage,
    onOpenPrayer: (VaticanPrayer) -> Unit,
    bottomPadding: Dp
) {
    val tile = prayerTiles(currentLanguage).firstOrNull { it.key == key }
    val devotion = PrayerCategory.entries.firstOrNull { "cat_${it.name}" == key }
    var intention by rememberSaveable(key) { mutableStateOf<String?>(null) }
    val title = tile?.label ?: devotion?.let { categoryShortTitle(it, currentLanguage) } ?: ""
    AppInlineTitle(title)

    val prayers = when {
        devotion != null -> repository.searchPrayers(query = "", category = devotion)
        tile != null && key == "all" -> repository.searchPrayers(query = "", tag = intention)
        tile != null -> repository.searchPrayers(query = "", category = tile.category, tag = tile.tag)
        else -> emptyList()
    }
    // "Intenciones" lists every prayer, grouped by its category.
    val groups: List<Pair<String?, List<VaticanPrayer>>> = if (key == "all") {
        PrayerCategory.entries.map { c -> categoryShortTitle(c, currentLanguage) to prayers.filter { it.category == c } }
            .filter { it.second.isNotEmpty() }
    } else listOf(null to prayers)

    LazyColumn(
        Modifier
            .fillMaxSize()
            .testTag("prayer_category_page_$key"),
        contentPadding = PaddingValues(bottom = bottomPadding)
    ) {
        item(key = "header") {
            AppDetailHeader(
                title = title,
                assetPath = rememberFirstAsset(categoryArt(key), ArtLily),
                meta = currentLanguage.pick("${prayers.size} oraciones", "${prayers.size} prayers", "${prayers.size} orações"),
                imageHeight = 230.dp
            )
        }
        if (key == "all") {
            item(key = "chips") {
                val options = IntentionChipTags.filter { t ->
                    repository.vaticanPrayers.any { t in it.thematicTags }
                }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = LocalAppDesign.current.spacing.gutter, vertical = 4.dp)
                        .testTag("prayer_intention_chips")
                ) {
                    AppMenuChip(
                        label = intention?.let { intentionLabel(it, currentLanguage) }
                            ?: currentLanguage.pick("Intención", "Intention", "Intenção"),
                        icon = intention?.let { prayerIntentionIcon(it) },
                        tag = "prayer_intention_picker",
                        items = listOf(
                            AppMenuItem(
                                label = currentLanguage.pick("Todas las intenciones", "All intentions", "Todas as intenções"),
                                selected = intention == null,
                                icon = if (intention == null) Icons.Filled.Check else null,
                                tag = "prayer_intention_all"
                            ) { intention = null }
                        ) + options.map { t ->
                            AppMenuItem(
                                label = intentionLabel(t, currentLanguage),
                                icon = if (intention == t) Icons.Filled.Check else prayerIntentionIcon(t),
                                selected = intention == t,
                                tag = "prayer_intention_$t"
                            ) { intention = t }
                        }
                    )
                }
            }
        }
        groups.forEachIndexed { gi, (label, entries) ->
            item(key = "group_$gi") {
                if (label != null) PrayerSectionHeader(label) else Spacer(Modifier.height(8.dp))
            }
            itemsIndexed(entries, key = { _, p -> "g${gi}_${p.id}" }) { i, prayer ->
                AppGroupedRow(
                    title = prayer.title.get(currentLanguage),
                    position = prayerGroupPosition(i, entries.size),
                    onClick = { onOpenPrayer(prayer) },
                    tag = "prayer_row_${prayer.id}"
                )
            }
        }
    }
}

// ============================================================ occasions ("¿Por qué quieres rezar?")

/**
 * The occasions of [today] whose prayers the app has: the season, then the celebrations of the next days,
 * as the calendar resolves them with the user's [rules] (C02).
 */
private fun occasionHighlightsOn(all: List<VaticanPrayer>, today: CalendarDate, rules: CalendarRules): List<OccasionHighlight> {
    val ids = all.mapTo(HashSet()) { it.id }
    return PrayerOccasionsCatalog.default.highlights(today, rules = rules)
        .filter { h -> h.occasion.prayerIds.any { it in ids } }
}

private fun occasionIcon(occasion: PrayerOccasion): ImageVector = when (occasion.icon) {
    "daily" -> Icons.Outlined.Today
    "help" -> Icons.Outlined.VolunteerActivism
    "difficult" -> Icons.Outlined.Bolt
    "thanks" -> Icons.Outlined.StarOutline
    "calm" -> Icons.Outlined.SelfImprovement
    "trust" -> Icons.Outlined.Anchor
    "lonely" -> Icons.Outlined.SentimentDissatisfied
    "hope" -> Icons.Outlined.WbTwilight
    "faith" -> Icons.Outlined.Church
    "work" -> Icons.Outlined.Work
    "study" -> Icons.Outlined.School
    "decisions" -> Icons.Outlined.AltRoute
    "love" -> Icons.Outlined.Favorite
    "family" -> Icons.Outlined.People
    "health" -> Icons.Outlined.Healing
    "forgiveness" -> Icons.Outlined.AllInclusive
    "protection", "temptation" -> Icons.Outlined.Shield
    "dead" -> Icons.Outlined.Spa
    "travel" -> Icons.Outlined.Flight
    "morning" -> Icons.Outlined.WbSunny
    "night" -> Icons.Outlined.Bedtime
    "meals" -> Icons.Outlined.Restaurant
    "church" -> Icons.Outlined.Public
    "latin" -> Icons.Outlined.Translate
    "mass", "adoration" -> Icons.Outlined.WbSunny
    "heart" -> Icons.Outlined.FavoriteBorder
    "mercy" -> Icons.Outlined.VolunteerActivism
    "blood" -> Icons.Outlined.WaterDrop
    "cross", "name", "trinity" -> basicPrayerCross
    "mary" -> Icons.Outlined.LocalFlorist
    "angel" -> Icons.Outlined.AutoAwesome
    "saint" -> Icons.Outlined.Star
    "season" -> Icons.Outlined.Event
    else -> Icons.Outlined.LocalFlorist
}

private fun occasionArt(occasion: PrayerOccasion): String = when {
    occasion.key == "advent" || occasion.key == "annunciation" -> ArtAnnunciation
    occasion.key == "christmas" -> ArtNativity
    occasion.key == "lent" || occasion.key == "holy_week" || occasion.key == "holy_cross" -> ArtCarrying
    occasion.key == "easter" -> ArtResurrection
    occasion.key == "pentecost" || occasion.key == "decisions" || occasion.key == "study" -> ArtPentecost
    occasion.key == "divine_mercy" || occasion.key == "precious_blood" -> ArtDivineMercy
    occasion.key == "mass" || occasion.key == "adoration" -> ArtMass
    occasion.key == "family" || occasion.key == "love" -> ArtMaryJesus
    occasion.key == "morning" -> ArtMorning
    occasion.key == "night" || occasion.key == "dead" -> ArtNight
    occasion.key == "protection" || occasion.key == "temptation" || occasion.key == "church" -> ArtChurch
    occasion.key == "forgiveness" || occasion.key == "health" || occasion.key == "sacred_heart" -> ArtChrist
    occasion.icon == "angel" -> ArtAngelus
    occasion.group == OccasionGroup.MARIAN -> ArtMary
    occasion.group == OccasionGroup.SAINT -> ArtSaints
    occasion.group == OccasionGroup.SEASON -> ArtLily
    else -> ArtMeadow
}

private fun occasionGroupTitle(group: OccasionGroup, language: AppLanguage): String = when (group) {
    OccasionGroup.NEED -> language.pick("Lo que necesitas", "What you need", "O que você precisa")
    OccasionGroup.JESUS -> language.pick("Jesucristo", "Jesus Christ", "Jesus Cristo")
    OccasionGroup.MARIAN -> language.pick("La Virgen María", "The Virgin Mary", "A Virgem Maria")
    OccasionGroup.SAINT -> language.pick("Santos y ángeles", "Saints and angels", "Santos e anjos")
    OccasionGroup.SEASON -> language.pick("Tiempos del año", "Seasons of the year", "Tempos do ano")
}

/** "19 mar", "Mar 19", "19 mar" for a fixed feast. */
internal fun feastLabel(month: Int, day: Int, language: AppLanguage): String {
    val es = listOf("ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sep", "oct", "nov", "dic")
    val en = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    val pt = listOf("jan", "fev", "mar", "abr", "mai", "jun", "jul", "ago", "set", "out", "nov", "dez")
    val i = (month - 1).coerceIn(0, 11)
    return language.pick("$day ${es[i]}", "${en[i]} $day", "$day ${pt[i]}")
}

/** The next observed dates of an occasion's fixed-date celebrations (C02); none for an occasion kept for consultation. */
private fun occasionFeasts(dates: List<CalendarDate>?, language: AppLanguage): String? =
    dates?.takeIf { it.isNotEmpty() }?.joinToString(", ") { feastLabel(it.month, it.day, language) }

private fun occasionWhen(h: OccasionHighlight, language: AppLanguage): String = when {
    h.daysAway == 0 && h.occasion.group == OccasionGroup.SEASON -> language.pick("Ahora", "Now", "Agora")
    h.daysAway == 0 -> language.pick("Hoy", "Today", "Hoje")
    h.daysAway == 1 -> language.pick("Mañana", "Tomorrow", "Amanhã")
    else -> feastLabel(h.date.month, h.date.day, language)
}

/** The first sentence of a "when to pray" note, so a row stays short. */
private fun whenToPraySummary(text: String): String? {
    val t = text.trim().ifBlank { return null }
    val end = Regex("[.;:!?](\\s|$)").find(t)?.range?.first
    return if (end != null && end < t.length - 1) t.substring(0, end + 1) else t
}

@Composable
private fun OccasionHighlightRow(h: OccasionHighlight, language: AppLanguage, position: GroupPosition, onClick: () -> Unit) {
    AppGroupedRow(
        title = h.occasion.title.get(language),
        subtitle = h.occasion.subtitle.get(language),
        leadingIcon = occasionIcon(h.occasion),
        trailingText = occasionWhen(h, language),
        position = position,
        onClick = onClick,
        tag = "prayer_occasion_today_${h.occasion.key}"
    )
}

@Composable
private fun PrayerOccasionsPage(
    repository: CatholicDataRepository,
    currentLanguage: AppLanguage,
    onOpenOccasion: (String) -> Unit,
    bottomPadding: Dp
) {
    val all = repository.vaticanPrayers
    val ids = remember(all) { all.mapTo(HashSet()) { it.id } }
    val occasions = remember(ids) {
        PrayerOccasionsCatalog.default.occasions.filter { o -> o.prayerIds.any { it in ids } }
    }
    val today by repository.currentDate.collectAsState()
    val rules by repository.calendarRules.collectAsState()
    val highlights = remember(all, today, rules) { occasionHighlightsOn(all, today, rules) }
    val feastDates = remember(today, rules) { PrayerOccasionsCatalog.default.nextFeastDates(today, rules) }
    val title = currentLanguage.pick("¿Por qué quieres rezar?", "What are you praying for?", "Por que você quer rezar?")
    AppInlineTitle(title)
    LazyColumn(
        Modifier
            .fillMaxSize()
            .testTag("prayer_occasions_page"),
        contentPadding = PaddingValues(bottom = bottomPadding)
    ) {
        item(key = "header") {
            AppDetailHeader(
                title = title,
                assetPath = rememberFirstAsset(ArtMeadow, ArtLily),
                meta = currentLanguage.pick("${occasions.size} ocasiones", "${occasions.size} occasions", "${occasions.size} ocasiões"),
                imageHeight = 230.dp
            )
        }
        if (highlights.isNotEmpty()) {
            item(key = "today") {
                PrayerSectionHeader(currentLanguage.pick("Hoy y estos días", "Today and coming days", "Hoje e nestes dias"))
                Column(Modifier.testTag("prayer_occasions_today")) {
                    highlights.forEachIndexed { i, h ->
                        OccasionHighlightRow(h, currentLanguage, prayerGroupPosition(i, highlights.size)) { onOpenOccasion(h.occasion.key) }
                    }
                }
            }
        }
        OccasionGroup.entries.forEach { group ->
            val rows = occasions.filter { it.group == group }
            if (rows.isEmpty()) return@forEach
            item(key = "group_${group.name}") {
                PrayerSectionHeader(occasionGroupTitle(group, currentLanguage))
                Column(Modifier.testTag("prayer_occasion_group_${group.name.lowercase()}")) {
                    rows.forEachIndexed { i, o ->
                        val count = o.prayerIds.count { it in ids }
                        AppGroupedRow(
                            title = o.title.get(currentLanguage),
                            subtitle = listOfNotNull(o.subtitle.get(currentLanguage), occasionFeasts(feastDates[o.key], currentLanguage))
                                .joinToString(" · "),
                            leadingIcon = occasionIcon(o),
                            trailingText = "$count",
                            position = prayerGroupPosition(i, rows.size),
                            onClick = { onOpenOccasion(o.key) },
                            tag = "prayer_occasion_${o.key}"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PrayerOccasionPage(
    onPrayBoth: (CalendarDate) -> Unit,
    onOpenChaplet: () -> Unit,
    key: String,
    repository: CatholicDataRepository,
    currentLanguage: AppLanguage,
    onOpenPrayer: (VaticanPrayer) -> Unit,
    bottomPadding: Dp,
    /** A05: opens a novena's overview (never marks a day). */
    onOpenNovena: (String) -> Unit = {}
) {
    val occasion = PrayerOccasionsCatalog.default.byKey(key) ?: return
    val all = repository.vaticanPrayers
    val prayers = remember(all, key) { occasion.prayerIds.mapNotNull { id -> all.firstOrNull { it.id == id } } }
    val today by repository.currentDate.collectAsState()
    val rules by repository.calendarRules.collectAsState()
    val feastDates = remember(today, rules, key) { PrayerOccasionsCatalog.default.nextFeastDates(today, rules)[key] }
    val title = occasion.title.get(currentLanguage)
    AppInlineTitle(title)
    LazyColumn(
        Modifier
            .fillMaxSize()
            .testTag("prayer_occasion_page_$key"),
        contentPadding = PaddingValues(bottom = bottomPadding)
    ) {
        item(key = "header") {
            AppDetailHeader(
                title = title,
                assetPath = rememberFirstAsset(occasionArt(occasion), ArtLily),
                eyebrow = occasion.subtitle.get(currentLanguage),
                meta = listOfNotNull(
                    occasionFeasts(feastDates, currentLanguage),
                    currentLanguage.pick("${prayers.size} oraciones", "${prayers.size} prayers", "${prayers.size} orações")
                ).joinToString(" · "),
                imageHeight = 230.dp
            )
        }
        item(key = "spacer") { Spacer(Modifier.height(8.dp)) }
        itemsIndexed(prayers, key = { _, p -> "occ_${p.id}" }) { i, prayer ->
            AppGroupedRow(
                title = prayer.title.get(currentLanguage),
                subtitle = whenToPraySummary(prayer.whenToPray.get(currentLanguage)),
                position = prayerGroupPosition(i, prayers.size),
                onClick = { onOpenPrayer(prayer) },
                tag = "prayer_row_${prayer.id}"
            )
        }
        // A05 pilot: the one private preparation invitation, on the Divine Mercy page only.
        if (key == MercyNovenaInvitation.OCCASION_KEY) item(key = "mercy_invitation") {
            val catalog by repository.novenaCatalog.collectAsState()
            val novenaTitle = catalog?.firstOrNull { it.id == MercyNovenaInvitation.NOVENA_ID }
                ?.title?.get(currentLanguage) ?: MercyNovenaInvitation.notificationTitle.get(currentLanguage)
            MercyNovenaInvitationSection(
                onPrayBoth = if (catalog.orEmpty().any {
                    it.id == MercyNovenaInvitation.NOVENA_ID && !it.editoriallySuspended()
                }) ({ onPrayBoth(today) }) else null,
                onOpenChaplet = onOpenChaplet,
                today = today,
                language = currentLanguage,
                novenaTitle = novenaTitle,
                onOpenNovena = { onOpenNovena(MercyNovenaInvitation.NOVENA_ID) },
                modifier = Modifier.padding(top = 12.dp)
            )
        }
    }
}


// ============================================================ prayer detail

/** Lumen art for a prayer, by stable id first, then by category. */
private fun prayerArt(prayer: VaticanPrayer): String = when {
    prayer.id == "advent_antiphons" -> ArtAnnunciation
    prayer.id == "christmas_prayer" -> ArtNativity
    prayer.id == "easter_prayer" || prayer.id == "regina_caeli" -> ArtResurrection
    prayer.id == "lenten_prayer" -> ArtCarrying
    prayer.id == "angelus" -> ArtAngelus
    prayer.id == "immaculate_conception" || prayer.id == "bendita_sea_tu_pureza" -> ArtMaryJesus
    prayer.id.startsWith("divine_mercy") || prayer.id == "eternal_father" || prayer.id == "holy_god" -> ArtDivineMercy
    prayer.category == PrayerCategory.HOLY_SPIRIT -> ArtPentecost
    prayer.category == PrayerCategory.MARIAN || prayer.id == "hail_mary" -> ArtMary
    prayer.category == PrayerCategory.EUCHARISTIC -> ArtMass
    prayer.id in setOf("prayer_before_crucifix", "jesus_prayer", "act_of_contrition", "confiteor") -> ArtChrist
    "morning" in prayer.thematicTags || prayer.id == "morning_offering" -> ArtMorning
    "evening" in prayer.thematicTags || prayer.id in setOf("evening_prayer", "stay_with_me_lord") -> ArtNight
    prayer.category == PrayerCategory.MORNING_NIGHT -> ArtMeadow
    prayer.category == PrayerCategory.PROTECTION -> ArtChurch
    prayer.category == PrayerCategory.INTERCESSION -> ArtSaints
    else -> ArtLily
}

/** A prayer as its own page: art, title, the text to be prayed, actions, notes. */
@Composable
internal fun PrayerDetailView(
    prayer: VaticanPrayer,
    currentLanguage: AppLanguage,
    currentlySpeaking: String?,
    onPlayAudio: () -> Unit,
    onStopAudio: () -> Unit,
    bottomPadding: Dp,
    details: PrayerDetails? = remember(prayer.id) { PrayerDetailsCatalog.default.detailsById[prayer.id] }
) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    val context = LocalContext.current
    var showReading by rememberSaveable { mutableStateOf(false) }
    val title = prayer.title.get(currentLanguage)
    AppInlineTitle(title)
    val leader = prayer.leaderText.get(currentLanguage)
    val response = prayer.responseText?.get(currentLanguage)?.takeIf { it.isNotBlank() }
    val speaking = currentlySpeaking != null
    val meta = listOfNotNull(
        prayer.latinTitle?.takeIf { it.isNotBlank() && !it.equals(title, ignoreCase = true) },
        prayer.category.title.get(currentLanguage)
    ).joinToString(" · ")
    val window = appWindowSize()
    val portrait = window.height >= window.width
    AppHideTabBar(hidden = portrait)
    val dockInset = appDockInset()
    val measure = appReadingMeasure(currentLanguage)
    val latin = remember(prayer.id) { LatinPrayers.default[prayer.id] }
    val latinChoice = rememberLatinChoice()
    val shownLatin = latin?.takeIf { latinChoice.shown }

    Box(Modifier.fillMaxSize()) {
    LazyColumn(
        Modifier
            .fillMaxSize()
            .testTag("prayer_detail_${prayer.id}"),
        contentPadding = PaddingValues(bottom = if (portrait) dockInset + 104.dp else bottomPadding)
    ) {
        item(key = "header") {
            AppDetailHeader(
                title = title,
                assetPath = if (portrait) null else rememberFirstAsset(prayerArt(prayer), ArtLily),
                meta = meta,
                imageHeight = 300.dp,
                titleTag = "prayer_detail_title"
            )
        }
        if (latin != null) item(key = "latin_toggle") {
            Row(Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter).padding(bottom = 12.dp)) {
                LatinToggle(latinChoice, currentLanguage, "prayer_latin")
            }
        }
        item(key = "text") {
            // Upright, the Latin goes under each part. Sideways there is room for two columns.
            @Composable
            fun Part(text: String, latinText: String?) {
                if (latinText == null) PrayerReadingText(text, highlighted = currentlySpeaking == text, measured = portrait, readingMeasure = measure)
                else if (portrait) {
                    PrayerReadingText(text, highlighted = currentlySpeaking == text, measured = true, readingMeasure = measure)
                    Spacer(Modifier.height(8.dp))
                    LatinText(latinText, Modifier.testTag("prayer_latin_text"))
                } else Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    PrayerReadingText(text, highlighted = currentlySpeaking == text, modifier = Modifier.weight(1f))
                    LatinText(latinText, Modifier.weight(1f).testTag("prayer_latin_text"))
                }
            }
            val body: @Composable () -> Unit = {
                Part(leader, if (response == null) shownLatin?.whole else shownLatin?.latin)
                if (response != null) {
                    Spacer(Modifier.height(if (portrait) design.spacing.cardGap else 16.dp))
                    Part(response, shownLatin?.response)
                }
            }
            if (portrait) Box(Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter), contentAlignment = Alignment.TopCenter) {
                AppCard(Modifier.widthIn(max = measure + design.spacing.cardPadding * 2)) {
                    SelectionContainer { Column { body() } }
                }
            } else Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = design.spacing.gutter)
                    .padding(top = 2.dp)
            ) {
                body()
            }
        }
        if (!portrait) item(key = "actions") {
            Box(Modifier.fillMaxWidth().padding(top = 32.dp), contentAlignment = Alignment.Center) {
                AppActionBar(Modifier.widthIn(min = 220.dp)) {
                    AppActionBarItem(
                        icon = Icons.Outlined.Share,
                        contentDescription = currentLanguage.pick("Compartir", "Share", "Compartilhar"),
                        onClick = {
                            sharePrayerText(context, title, listOfNotNull(leader, response).joinToString("\n\n"))
                        },
                        tag = "share_prayer_${prayer.id}"
                    )
                    AppActionBarItem(
                        icon = if (speaking) Icons.Filled.Stop else Icons.Outlined.Headphones,
                        contentDescription = if (speaking) currentLanguage.pick("Detener", "Stop", "Parar")
                        else currentLanguage.pick("Escuchar", "Listen", "Ouvir"),
                        onClick = if (speaking) onStopAudio else onPlayAudio,
                        tag = "play_prayer_audio_${prayer.id}",
                        active = speaking
                    )
                    AppActionBarItem(
                        icon = Icons.Outlined.TextFields,
                        contentDescription = currentLanguage.pick("Tamaño del texto", "Text size", "Tamanho do texto"),
                        onClick = { showReading = true },
                        tag = "prayer_text_settings"
                    )
                }
            }
        }
        if (details != null) item(key = "details") { PrayerDetailsSections(details, currentLanguage) }
        item(key = "about") {
            PrayerSectionHeader(currentLanguage.pick("Acerca de esta oración", "About this prayer", "Sobre esta oração"))
            Column {
                val notes = listOfNotNull(
                    currentLanguage.pick("Cuándo rezarla", "When to pray it", "Quando rezá-la") to
                        prayer.whenToPray.get(currentLanguage),
                    prayer.indulgenceNote?.let {
                        currentLanguage.pick("Indulgencia", "Indulgence", "Indulgência") to it.get(currentLanguage)
                    }
                ).filter { it.second.isNotBlank() }
                notes.forEachIndexed { i, (label, text) ->
                    NoteRow(label, text, prayerGroupPosition(i, notes.size))
                }
            }
        }
    }
    if (portrait) AppReadingBar(
        textLabel = currentLanguage.pick("Texto: tamaño y tipo de letra", "Text: size and font", "Texto: tamanho e tipo de letra"),
        onText = { showReading = true },
        textTag = "prayer_text_settings",
        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = dockInset + 12.dp),
        onListen = if (speaking) onStopAudio else onPlayAudio,
        listening = speaking,
        listenLabel = currentLanguage.pick("Escuchar", "Listen", "Ouvir"),
        pauseLabel = currentLanguage.pick("Detener", "Stop", "Parar"),
        listeningStops = true,
        listenTag = "play_prayer_audio_${prayer.id}",
        start = {
            AppActionBarItem(Icons.Outlined.Share,
                currentLanguage.pick("Compartir", "Share", "Compartilhar"),
                onClick = { sharePrayerText(context, title, listOfNotNull(leader, response).joinToString("\n\n")) },
                tag = "share_prayer_${prayer.id}")
        },
        third = { ReadingBookmarkButton(ReadingReference.Prayer(prayer.id), title, title, currentLanguage) }
    )
    }

    val candle = rememberCandlelight()
    val parts = remember(leader) { prayerParagraphs(leader) }
    val answers = remember(response) { response?.let(::prayerParagraphs).orEmpty() }
    val leaderGroups = remember(parts) { candleGroups(parts) }
    val answerGroups = remember(answers) { candleGroups(answers) }
    CandlelightPrayer(candle, currentLanguage, CandlelightPage(
        key = prayer.id,
        artAsset = rememberFirstAsset(prayerArt(prayer), ArtLily),
        place = prayer.category.title.get(currentLanguage),
        title = title,
        byParagraph = shownLatin == null && leaderGroups.size + answerGroups.size > 1,
        parts = if (shownLatin != null) listOfNotNull(
            // The Latin goes under the whole of each voice, as on the page.
            CandlePart("leader") {
                Column { PrayerReadingText(leader, highlighted = false); Spacer(Modifier.height(8.dp)); (if (response == null) shownLatin.whole else shownLatin.latin)?.let { LatinText(it) } }
            },
            response?.let { said -> CandlePart("response") {
                Column { CandleResponse { PrayerReadingText(said, highlighted = false) }; shownLatin.response?.let { Spacer(Modifier.height(8.dp)); LatinText(it) } }
            } }
        ) else leaderGroups.map { group -> CandlePart("leader_${group.first}") { PrayerReadingText(parts.slice(group).joinToString("\n\n"), highlighted = false) } } +
            answerGroups.map { group -> CandlePart("response_${group.first}") { CandleResponse { PrayerReadingText(answers.slice(group).joinToString("\n\n"), highlighted = false) } } },
        spoken = when (currentlySpeaking) { null -> null; leader -> 0; response -> leaderGroups.size; else -> null },
        listening = speaking,
        onListen = if (speaking) onStopAudio else onPlayAudio,
        onText = { showReading = true }
    ))
    if (showReading) CandlelightTheme(candle) {
        PrayerReadingSheet(currentLanguage, onCandlelight = if (candle.open) null else candle::enter) { showReading = false }
    }
}

private fun prayerParagraphs(text: String): List<String> = text.split(Regex("\\n\\s*\\n")).map { it.trim() }.filter { it.isNotEmpty() }

/** A grouped note: footnote label over callout text. */
@Composable
private fun NoteRow(label: String, text: String, position: GroupPosition) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    Column(Modifier.groupedItem(position)) {
        Column(Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
            Text(label, style = styles.footnote, color = p.textSecondary)
            Spacer(Modifier.height(4.dp))
            Text(text, style = styles.callout, color = p.textPrimary)
        }
        if (position == GroupPosition.First || position == GroupPosition.Middle) {
            Box(Modifier.fillMaxWidth().padding(start = 18.dp).height(0.5.dp).background(p.separator))
        }
    }
}

// ============================================================== how to pray

private data class HowToPrayStep(val title: String, val body: String)

private fun howToPraySteps(currentLanguage: AppLanguage) = listOf(
    HowToPrayStep(
        title = currentLanguage.pick("Qué hacer", "What to do", "O que fazer"),
        body = currentLanguage.pick(
            "Busca un lugar tranquilo, siéntate o arrodíllate con el cuerpo atento, y comienza con la señal de la cruz: en el nombre del Padre, y del Hijo, y del Espíritu Santo.",
            "Find a quiet place, sit or kneel with an attentive body, and begin with the sign of the cross: in the name of the Father, and of the Son, and of the Holy Spirit.",
            "Procura um lugar tranquilo, senta-te ou ajoelha-te com o corpo atento e começa com o sinal da cruz: em nome do Pai, e do Filho, e do Espírito Santo."
        )
    ),
    HowToPrayStep(
        title = currentLanguage.pick("Qué decir", "What to say", "O que dizer"),
        body = currentLanguage.pick(
            "Reza con el corazón: lee la Escritura en voz baja, usa las palabras de la Iglesia o habla con tus propias palabras, sin prisa.",
            "Pray from the heart: read Scripture quietly, use the words of the Church or speak in your own words, without haste.",
            "Reza com o coração: lê a Escritura em voz baixa, usa as palavras da Igreja ou fala com as tuas próprias palavras, sem pressa."
        )
    ),
    HowToPrayStep(
        title = currentLanguage.pick("Cómo pedir", "How to ask", "Como pedir"),
        body = currentLanguage.pick(
            "Pide con confianza y humildad: nombra tu intención, confía en la voluntad de Dios y pide también por los demás.",
            "Ask with trust and humility: name your intention, trust God's will, and pray for others too.",
            "Pede com confiança e humildade: nomeia a tua intenção, confia na vontade de Deus e pede também pelos outros."
        )
    ),
    HowToPrayStep(
        title = currentLanguage.pick("Dar gracias", "Give thanks", "Dar graças"),
        body = currentLanguage.pick(
            "Da gracias por lo recibido y por lo que aún esperas: nombra los dones concretos de hoy, aunque sean pequeños.",
            "Give thanks for what you have received and what you still await: name today's concrete gifts, however small.",
            "Dá graças pelo que recebeste e pelo que ainda esperas: nomeia os dons concretos de hoje, por menores que sejam."
        )
    ),
    HowToPrayStep(
        title = currentLanguage.pick("Silencio y escucha", "Silence and listening", "Silêncio e escuta"),
        body = currentLanguage.pick(
            "Termina quedándote en silencio: escucha sin exigir respuesta y deja que la Palabra resuene en tu corazón.",
            "End by remaining in silence: listen without demanding an answer, and let the Word echo in your heart.",
            "Termina ficando em silêncio: escuta sem exigir resposta e deixa que a Palavra ressoe no teu coração."
        )
    )
)

@Composable
private fun HowToPrayPage(currentLanguage: AppLanguage, bottomPadding: Dp) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    val title = currentLanguage.pick("Cómo orar", "How to pray", "Como orar")
    AppInlineTitle(title)
    val steps = howToPraySteps(currentLanguage)
    LazyColumn(
        Modifier
            .fillMaxSize()
            .testTag("how_to_pray_page"),
        contentPadding = PaddingValues(bottom = bottomPadding)
    ) {
        item(key = "header") {
            AppDetailHeader(
                title = title,
                assetPath = rememberFirstAsset(ArtSunrise, "heroes/sunrise_mountains.jpg"),
                meta = currentLanguage.pick(
                    "Cinco pasos para una oración más profunda.",
                    "Five steps to a deeper prayer.",
                    "Cinco passos para uma oração mais profunda."
                )
            )
            Spacer(Modifier.height(16.dp))
        }
        itemsIndexed(steps, key = { i, _ -> "step_$i" }) { index, step ->
            PrayerNumberedStep(
                number = index + 1,
                title = step.title,
                body = step.body,
                modifier = Modifier.testTag("how_to_pray_step_$index")
            )
        }
    }
}

/** A numbered glass circle beside a step title and its body. */
@Composable
internal fun PrayerNumberedStep(
    number: Int,
    title: String,
    body: String?,
    modifier: Modifier = Modifier,
    done: Boolean = false,
    current: Boolean = false,
    quietSelection: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    Row(
        modifier
            .fillMaxWidth()
            .lumenPress(onClick, 0.99f)
            .padding(horizontal = design.spacing.gutter, vertical = 10.dp)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.Top
    ) {
        val circle = Modifier.size(36.dp)
        Box(
            when {
                done -> circle.background(p.success, CircleShape)
                current -> circle.background(if (quietSelection) p.brand else p.action, CircleShape)
                else -> circle.lumenGlass(CircleShape, lifted = false)
            },
            contentAlignment = Alignment.Center
        ) {
            if (done) Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(18.dp))
            else Text("$number", style = styles.subhead, color = if (current) {
                if (quietSelection) p.onBrand else p.onAction
            } else p.textPrimary)
        }
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f).padding(top = 6.dp)) {
            Text(title, style = styles.headline, color = p.textPrimary)
            if (!body.isNullOrBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(body, style = styles.callout, color = p.textSecondary)
            }
        }
    }
}

// ============================================================ novena index

/** Kinds the index filters by, derived from the stable id slug. */
private enum class NovenaKind { ALL, POPULAR, MARY, JESUS, SAINTS }

/**
 * Where a novena text comes from, grouped for the list: the catalogue's four
 * provenance statuses read as three origins (HISTORICAL and TRADITIONAL are
 * both "Tradicional"). [ALL] is only a filter value, never a badge.
 */
internal enum class NovenaOrigin { ALL, TRADITIONAL, MODERN, PASTORAL_REVIEW;
    fun matches(status: NovenaStatus?): Boolean = this == ALL || novenaOriginOf(status) == this
}

/** No provenance, no origin: such a novena shows no badge. */
internal fun novenaOriginOf(status: NovenaStatus?): NovenaOrigin? = when (status) {
    null -> null
    NovenaStatus.HISTORICAL, NovenaStatus.TRADITIONAL -> NovenaOrigin.TRADITIONAL
    NovenaStatus.MODERN -> NovenaOrigin.MODERN
    NovenaStatus.PASTORAL_REVIEW -> NovenaOrigin.PASTORAL_REVIEW
}

/** Text of the quiet badge on a novena row; null when the novena has no provenance. */
internal fun novenaOriginBadgeLabel(status: NovenaStatus?, language: AppLanguage): String? = when (novenaOriginOf(status)) {
    null, NovenaOrigin.ALL -> null
    NovenaOrigin.TRADITIONAL -> language.pick("Tradicional", "Traditional", "Tradicional")
    NovenaOrigin.MODERN -> language.pick("Moderna", "Modern", "Moderna")
    NovenaOrigin.PASTORAL_REVIEW -> language.pick("En revisión pastoral", "Under pastoral review", "Em revisão pastoral")
}

/** Item label of the «Origen» menu (plural: it names a set of novenas). */
internal fun novenaOriginFilterLabel(origin: NovenaOrigin, language: AppLanguage): String = when (origin) {
    NovenaOrigin.ALL -> language.pick("Todas", "All", "Todas")
    NovenaOrigin.TRADITIONAL -> language.pick("Tradicionales", "Traditional", "Tradicionais")
    NovenaOrigin.MODERN -> language.pick("Modernas", "Modern", "Modernas")
    NovenaOrigin.PASTORAL_REVIEW -> language.pick("En revisión", "Under review", "Em revisão")
}

internal fun novenaOriginPrefix(language: AppLanguage): String = language.pick("Origen", "Origin", "Origem")

/** The most-prayed novenas, in the order they lead the "Populares" filter. */
private val PopularNovenaIds = listOf(
    "novena-a-la-divina-misericordia",
    "novena-a-san-judas-tadeo",
    "novena-a-san-jose",
    "novena-al-corazon-sagrado-de-jesus",
    "novena-al-espiritu-santo-pentecostes",
    "novena-a-la-virgen-de-guadalupe",
    "novena-a-la-inmaculada-concepcion",
    "novena-a-la-medalla-milagrosa",
    "novena-a-maria-desatanudos",
    "novena-a-san-miguel-arcangel",
    "novena-a-san-antonio-de-padua",
    "novena-a-santa-teresita-del-nino-jesus",
    "novena-a-santa-rita",
    "novena-a-padre-pio",
    "novena-a-cristo-rey",
    "novena-a-nuestra-senora-del-perpetuo-socorro",
    "novena-a-la-virgen-del-carmen",
    "novena-a-nuestra-senora-de-lourdes",
    "novena-a-la-virgen-de-fatima",
    "novena-a-san-charbel",
    "novena-del-acordaos",
    "novena-al-nino-jesus-de-praga",
    "novena-por-las-almas-del-purgatorio"
)

private val JesusSpecific = Regex("misericordia|santo-nombre|santo-rostro|sagrado|corazon|espiritu-santo|cristo|divino|nino-jesus-de-praga|preciosa-sangre")
private val SaintPattern = Regex("-san-|-santa-|-santo-|-santos-|-santas-|beato|beata|arcangel|padre-pio|-papa-|martires|apostol")
private val MaryPattern = Regex("maria|virgen|senora|inmaculada|guadalupe|fatima|lourdes|medalla|rosario|dolores|madre|asuncion|anunciacion|acordaos|desatanudos|carmen|socorro")
private val JesusGeneric = Regex("jesus|cruz|pasion|eucar|trinidad|navidad|adviento|nino")

private fun novenaKindOf(novena: Novena): NovenaKind {
    val id = novena.id.lowercase()
    return when {
        JesusSpecific.containsMatchIn(id) -> NovenaKind.JESUS
        SaintPattern.containsMatchIn(id) -> NovenaKind.SAINTS
        MaryPattern.containsMatchIn(id) -> NovenaKind.MARY
        JesusGeneric.containsMatchIn(id) -> NovenaKind.JESUS
        else -> NovenaKind.ALL
    }
}

/** The novena's own bundled picture, or the art of its kind. */
private fun novenaArt(novena: Novena): String = novena.image ?: when {
    novena.id.contains("misericordia") -> ArtDivineMercy
    novena.id.contains("espiritu-santo") -> ArtPentecost
    novena.id.contains("navidad") || novena.id.contains("aguinaldo") || novena.id.contains("nino") -> ArtNativity
    else -> when (novenaKindOf(novena)) {
        NovenaKind.MARY -> ArtMary
        NovenaKind.JESUS -> ArtChrist
        NovenaKind.SAINTS -> ArtSaints
        else -> ArtLily
    }
}

private fun kindIcon(kind: NovenaKind): ImageVector = when (kind) {
    NovenaKind.ALL -> Icons.Outlined.AllInclusive
    NovenaKind.POPULAR -> Icons.Outlined.StarOutline
    NovenaKind.MARY -> Icons.Outlined.LocalFlorist
    NovenaKind.JESUS -> Icons.Outlined.FavoriteBorder
    NovenaKind.SAINTS -> Icons.Outlined.Groups
}

private fun intentionIcon(tag: String?): ImageVector = when (tag) {
    "impossible" -> Icons.Outlined.Shield
    "blessings" -> Icons.Outlined.AutoAwesome
    "love" -> Icons.Outlined.FavoriteBorder
    "health" -> Icons.Outlined.Spa
    "family" -> Icons.Outlined.People
    "peace" -> Icons.Outlined.WbTwilight
    "comfort" -> Icons.Outlined.VolunteerActivism
    "money" -> Icons.Outlined.Savings
    else -> Icons.Outlined.LocalFlorist
}

@Composable
private fun NovenaIndexView(
    header: LazyListScope.() -> Unit,
    novenas: List<Novena>,
    currentLanguage: AppLanguage,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    kind: NovenaKind,
    onKind: (NovenaKind) -> Unit,
    selectedTag: String?,
    onSelectTag: (String?) -> Unit,
    origin: NovenaOrigin,
    onOrigin: (NovenaOrigin) -> Unit,
    daysPrayed: Map<String, Set<Int>>,
    startedOn: Map<String, Long>,
    onOpenNovena: (Novena) -> Unit,
    bottomPadding: Dp,
    isLoading: Boolean,
    hasError: Boolean,
    onRetry: () -> Unit
) {
    val design = LocalAppDesign.current

    // Drawn from the whole catalogue: what someone is praying never hides
    // behind a search that is still typed in.
    val begun = novenas.filter { daysPrayed[it.id].orEmpty().isNotEmpty() }
    val inProgress = begun.filterNot { it.editoriallySuspended() || isNovenaFinished(it, daysPrayed[it.id].orEmpty()) }
        .sortedByDescending { startedOn[it.id] ?: 0L }
    val finished = begun.filter { !it.editoriallySuspended() && isNovenaFinished(it, daysPrayed[it.id].orEmpty()) }
        .sortedByDescending { startedOn[it.id] ?: 0L }
    var showAllFinished by rememberSaveable { mutableStateOf(false) }

    val tagLabels = mapOf(
        "impossible" to currentLanguage.pick("Casos imposibles/difíciles", "Impossible/difficult cases", "Casos impossíveis/difíceis"),
        "blessings" to currentLanguage.pick("Bendiciones", "Blessings", "Bênçãos"),
        "love" to currentLanguage.pick("Amor", "Love", "Amor"),
        "money" to currentLanguage.pick("Dinero/Trabajo", "Money/Work", "Dinheiro/Trabalho"),
        "comfort" to currentLanguage.pick("Consuelo", "Comfort", "Consolo"),
        "health" to currentLanguage.pick("Salud/Cura", "Health/Healing", "Saúde/Cura"),
        "family" to currentLanguage.pick("Familia", "Family", "Família"),
        "peace" to currentLanguage.pick("Paz", "Peace", "Paz")
    )
    val availableTags = remember(novenas.size) {
        listOf("impossible", "blessings", "love", "money", "comfort", "health", "family", "peace")
            .filter { tag -> novenas.any { it.tags.contains(tag) } }
    }
    val kinds = remember(novenas.size) { novenas.associate { it.id to novenaKindOf(it) } }

    val searchResult by androidx.compose.runtime.key(novenas.size, searchQuery, selectedTag, kind, origin, currentLanguage) {
        produceState<List<Novena>?>(null) {
            if (searchQuery.isNotBlank()) kotlinx.coroutines.delay(180)
            value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        val base = novenas.filter { novena ->
            kotlinx.coroutines.currentCoroutineContext().ensureActive()
            // Cheap filters first: the text search may load novena bodies, so it only runs on what is left.
            val matchesSearch = { searchQuery.isBlank() || listOf(
                novena.title.get(currentLanguage),
                novena.patron.get(currentLanguage),
                novena.description.get(currentLanguage)
            ).any { it.contains(searchQuery, ignoreCase = true) } ||
                // A body that cannot be read (novenas 270 and 272 ship `scripture` as an object) only drops out of the text search.
                (!novena.editoriallySuspended() && runCatching {
                    novena.days.any {
                        it.prayer.get(currentLanguage).contains(searchQuery, ignoreCase = true) ||
                            it.meditation.get(currentLanguage).contains(searchQuery, ignoreCase = true)
                    }
                }.getOrDefault(false)) }
            val matchesTag = selectedTag == null || novena.tags.contains(selectedTag)
            val matchesKind = when (kind) {
                NovenaKind.ALL -> true
                NovenaKind.POPULAR -> "pastoral_review" !in novena.tags && novena.id in PopularNovenaIds
                else -> kinds[novena.id] == kind
            }
            matchesTag && matchesKind && origin.matches(novena.provenance?.status) && matchesSearch()
        }
        if (kind == NovenaKind.POPULAR) base.sortedBy { PopularNovenaIds.indexOf(it.id) } else base
            }
        }
    }
    val filtered = searchResult.orEmpty()

    val filtering = searchQuery.isNotBlank() || selectedTag != null || kind != NovenaKind.ALL || origin != NovenaOrigin.ALL
    val grid = novenaGridSpec()

    LazyColumn(Modifier.fillMaxSize().testTag("novena_index"), contentPadding = PaddingValues(bottom = bottomPadding)) {
        header()
        item(key = "novena_import_status") { SaveFailureNotice("novena-import",currentLanguage) }

        if (isLoading || hasError || searchResult == null) item(key = "novena_loading") {
            AppEmptyState(
                title = if (hasError) currentLanguage.pick("No se pudo cargar la biblioteca", "Could not load library", "Não foi possível carregar a biblioteca")
                    else currentLanguage.pick("Cargando novenas…", "Loading novenas…", "Carregando novenas…")
            )
            if (hasError) Box(Modifier.padding(horizontal = design.spacing.gutter)) {
                AppSecondaryCapsule(currentLanguage.pick("Reintentar", "Retry", "Tentar novamente"),onRetry)
            }
        }

        item(key = "novena_filters") {
            Spacer(Modifier.height(16.dp))
            com.example.ui.design.AppThreeFilterRow("novena_filter_chips") {
                val kindLabels = listOf(
                    NovenaKind.ALL to currentLanguage.pick("Todas", "All", "Todas"),
                    NovenaKind.POPULAR to currentLanguage.pick("Populares", "Popular", "Populares"),
                    NovenaKind.MARY to currentLanguage.pick("María", "Mary", "Maria"),
                    NovenaKind.JESUS to currentLanguage.pick("Jesús", "Jesus", "Jesus"),
                    NovenaKind.SAINTS to currentLanguage.pick("Santos", "Saints", "Santos")
                )
                val kindPrefix = currentLanguage.pick("A quién", "To whom", "A quem")
                val kindValue = kindLabels.first { it.first == kind }.second
                val intention = currentLanguage.pick("Intención", "Intention", "Intenção")
                val intentionValue = selectedTag?.let { tagLabels[it] ?: it }
                val originPrefix = novenaOriginPrefix(currentLanguage)
                val originValue = novenaOriginFilterLabel(origin, currentLanguage)
                AppMenuChip(
                    label = if (kind == NovenaKind.ALL) kindPrefix else kindValue,
                    spokenLabel = "$kindPrefix: $kindValue",
                    modifier = Modifier.weight(1f), compact = true, selected = kind != NovenaKind.ALL,
                    tag = "novena_kind_picker",
                    items = kindLabels.map { (k, label) ->
                        AppMenuItem(
                            label = label,
                            icon = if (kind == k) Icons.Filled.Check else kindIcon(k),
                            selected = kind == k,
                            tag = "novena_filter_${k.name.lowercase()}"
                        ) { onKind(k) }
                    }
                )
                AppMenuChip(
                    label = intentionValue ?: intention,
                    spokenLabel = "$intention: ${intentionValue ?: currentLanguage.pick("Todas", "All", "Todas")}",
                    modifier = Modifier.weight(1f), compact = true, selected = selectedTag != null,
                    tag = "novena_intention_picker",
                    items = listOf(
                        AppMenuItem(
                            label = currentLanguage.pick("Todas las intenciones", "All intentions", "Todas as intenções"),
                            selected = selectedTag == null,
                            icon = if (selectedTag == null) Icons.Filled.Check else null,
                            tag = "novena_intention_all"
                        ) { onSelectTag(null) }
                    ) + availableTags.map { t ->
                        AppMenuItem(
                            label = tagLabels[t] ?: t,
                            icon = if (selectedTag == t) Icons.Filled.Check else intentionIcon(t),
                            selected = selectedTag == t,
                            tag = "novena_intention_$t"
                        ) { onSelectTag(t) }
                    }
                )
                AppMenuChip(
                    label = if (origin == NovenaOrigin.ALL) originPrefix else originValue,
                    spokenLabel = "$originPrefix: ${if (origin == NovenaOrigin.ALL) currentLanguage.pick("Todos", "All", "Todos") else originValue}",
                    modifier = Modifier.weight(1f), compact = true, selected = origin != NovenaOrigin.ALL,
                    tag = "novena_origin_picker",
                    items = NovenaOrigin.entries.map { o ->
                        AppMenuItem(
                            label = novenaOriginFilterLabel(o, currentLanguage),
                            icon = if (origin == o) Icons.Filled.Check else null,
                            selected = origin == o,
                            tag = "novena_origin_${o.name.lowercase()}"
                        ) { onOrigin(o) }
                    }
                )
            }
        }

        if (inProgress.isNotEmpty()) {
            item(key = "in_progress_header") {
                PrayerSectionHeader(currentLanguage.pick("En curso", "In progress", "Em andamento"), "${inProgress.size}")
            }
            item(key = "in_progress") {
                NovenaGrid(
                    novenas = inProgress,
                    currentLanguage = currentLanguage,
                    daysPrayed = daysPrayed,
                    onOpen = onOpenNovena,
                    modifier = Modifier.testTag("novenas_in_progress")
                )
            }
        }

        if (finished.isNotEmpty()) {
            item(key = "finished_header") {
                PrayerSectionHeader(currentLanguage.pick("Completadas", "Completed", "Concluídas"), "${finished.size}")
            }
            item(key = "finished") {
                Column(Modifier.testTag("novenas_completed")) {
                    NovenaGrid(
                        novenas = if (showAllFinished) finished else finished.take(4),
                        currentLanguage = currentLanguage,
                        daysPrayed = daysPrayed,
                        onOpen = onOpenNovena
                    )
                    if (finished.size > 4) {
                        Spacer(Modifier.height(12.dp))
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            AppSecondaryCapsule(
                                label = if (showAllFinished) currentLanguage.pick("Ver menos", "Show less", "Ver menos")
                                else currentLanguage.pick("Ver todas", "Show all", "Ver todas"),
                                onClick = { showAllFinished = !showAllFinished }
                            )
                        }
                    }
                }
            }
        }

        item(key = "all_header") {
            PrayerSectionHeader(
                currentLanguage.pick("Todas las novenas", "All novenas", "Todas as novenas"),
                trailing = if (filtering) currentLanguage.pick(
                    "${filtered.size} de ${novenas.size}",
                    "${filtered.size} of ${novenas.size}",
                    "${filtered.size} de ${novenas.size}"
                ) else "${novenas.size}"
            )
        }

        if (filtered.isEmpty() && searchResult != null && !isLoading && !hasError) {
            item(key = "novena_empty") {
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AppEmptyState(
                        title = currentLanguage.pick("Ninguna novena coincide", "No novena matches", "Nenhuma novena corresponde"),
                        body = currentLanguage.pick("Prueba con otro filtro.", "Try another filter.", "Tente outro filtro."),
                        modifier = Modifier.testTag("novena_filter_empty"),
                        illustration = R.drawable.ill_empty_search
                    )
                    AppSecondaryCapsule(
                        label = currentLanguage.pick("Quitar filtros", "Clear filters", "Limpar filtros"),
                        onClick = {
                            onSearchQueryChange("")
                            onSelectTag(null)
                            onKind(NovenaKind.ALL)
                            onOrigin(NovenaOrigin.ALL)
                        },
                        tag = "novena_clear_filters"
                    )
                    // contentPadding already uses appDockInset(); no extra dock spacer here.
                }
            }
        } else {
            // Equal-size cards, as many per row as [novenaGridSpec] allows (two in portrait, one with large text or on a
            // very narrow phone, 3 to 5 on a landscape phone); each row is one lazy item.
            items(
                items = filtered.chunked(grid.perRow),
                key = { group -> "row_" + group.first().id + "_" + group.last().id }
            ) { pair ->
                NovenaCardRow(
                    novenas = pair,
                    grid = grid,
                    currentLanguage = currentLanguage,
                    daysPrayed = daysPrayed,
                    onOpen = onOpenNovena,
                    modifier = Modifier.padding(horizontal = design.spacing.gutter).padding(bottom = 12.dp)
                )
            }
        }
    }
}

@Composable
private fun NovenaGrid(
    novenas: List<Novena>,
    currentLanguage: AppLanguage,
    daysPrayed: Map<String, Set<Int>>,
    onOpen: (Novena) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier.fillMaxWidth().padding(horizontal = LocalAppDesign.current.spacing.gutter),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val grid = novenaGridSpec()
        novenas.chunked(grid.perRow).forEach { NovenaCardRow(it, currentLanguage, daysPrayed, onOpen, grid = grid) }
    }
}

/** How many novena cards share a row, and the art ratio each card keeps as its minimum height. */
internal data class NovenaGridSpec(val perRow: Int, val aspectRatio: Float)

/**
 * Portrait: two cards per row, but one when large text or a very narrow phone would leave each title a sliver of
 * width. Landscape phone: the list spans the whole width beside the rail, so two portrait cards would each be taller
 * than the screen; the row takes as many cards as fit at about the portrait card width (3 to 5), with a slightly
 * shorter art ratio, and large text gets wide cards two or three to a row.
 */
@Composable
internal fun novenaGridSpec(): NovenaGridSpec {
    val largeText = com.example.ui.design.appLargeText()
    val width = LocalConfiguration.current.screenWidthDp
    if (com.example.ui.design.appIsLandscapePhone()) {
        // The rail, the safe insets and the gutters take about 128 dp of the window.
        val available = (width - 128).coerceAtLeast(320)
        return if (largeText) NovenaGridSpec((available / 300).coerceIn(2, 3), 1.5f)
        else NovenaGridSpec((available / 170).coerceIn(3, 5), 0.9f)
    }
    return if (largeText || width < 340) NovenaGridSpec(1, 1.5f) else NovenaGridSpec(2, 0.8f)
}

/** Equal-height cards in a row; with large text they all grow to the tallest one. */
@Composable
private fun NovenaCardRow(
    novenas: List<Novena>,
    currentLanguage: AppLanguage,
    daysPrayed: Map<String, Set<Int>>,
    onOpen: (Novena) -> Unit,
    modifier: Modifier = Modifier,
    grid: NovenaGridSpec = NovenaGridSpec(2, 0.8f)
) {
    Row(
        modifier.fillMaxWidth().height(IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        novenas.forEach { novena ->
            NovenaCard(
                novena = novena,
                currentLanguage = currentLanguage,
                prayed = daysPrayed[novena.id].orEmpty(),
                onOpen = { onOpen(novena) },
                aspectRatio = grid.aspectRatio,
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }
        // A short last row keeps every card the same width as the full rows above it.
        repeat((grid.perRow - novenas.size).coerceAtLeast(0)) { Spacer(Modifier.weight(1f)) }
    }
}

/** "Novena a la" over "Divina Misericordia": the patron leads, the form whispers. */
private data class SplitTitle(val eyebrow: String?, val subject: String)

private val EsPtPrefix = Regex(
    "^(Novena (?:a la|a los|a las|a|al|de la|de los|de las|del|de|por la|por los|por las|por el|por|para|à|ao|aos|às|da|do|dos|das|pela|pelo|pelas|pelos|em honra de|em honra da|em honra do))\\s+(.+)$",
    RegexOption.IGNORE_CASE
)
private val EnPrefix = Regex("^(Novena (?:to the|to|for the|for|of the|of|in honor of))\\s+(.+)$", RegexOption.IGNORE_CASE)

private fun splitNovenaTitle(title: String, language: AppLanguage): SplitTitle {
    val t = title.trim()
    val m = (if (language == AppLanguage.EN) EnPrefix else EsPtPrefix).find(t)
    if (m != null) {
        return SplitTitle(m.groupValues[1], m.groupValues[2].replaceFirstChar { it.uppercaseChar() })
    }
    if (language == AppLanguage.EN) {
        val i = t.indexOf(" Novena")
        if (i > 0) {
            val subject = (t.substring(0, i) + t.substring(i + " Novena".length)).trim()
            if (subject.isNotBlank()) return SplitTitle("Novena", subject)
        }
    }
    return SplitTitle(null, t)
}

private fun novenaProgressLabel(novena: Novena, prayed: Set<Int>, language: AppLanguage): String {
    if (novena.editoriallySuspended()) return language.pick("Suspendida", "Suspended", "Suspensa")
    val total = novena.days.size
    return when {
        prayed.isEmpty() -> language.pick("$total días", "$total days", "$total dias")
        isNovenaFinished(novena, prayed) -> language.pick("Completada", "Completed", "Concluída")
        else -> novenaDayOf(language, nextNovenaDay(novena, prayed), total)
    }
}

/** One novena in the grid: its own art, full-bleed, with the title over a scrim. */
@Composable
private fun NovenaCard(
    novena: Novena,
    currentLanguage: AppLanguage,
    prayed: Set<Int>,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
    aspectRatio: Float = 0.8f
) {
    val split = splitNovenaTitle(novena.title.get(currentLanguage), currentLanguage)
    val finished = !novena.editoriallySuspended() && isNovenaFinished(novena, prayed)
    val label = novenaProgressLabel(novena, prayed, currentLanguage)
    val origin = novenaOriginBadgeLabel(novena.provenance?.status, currentLanguage)
    RemoteArtCard(
        title = split.subject,
        eyebrow = split.eyebrow,
        meta = label,
        imageUrl = null,
        fallbackAsset = rememberFirstAsset(novenaArt(novena), ArtLily),
        progress = if (!novena.editoriallySuspended() && prayed.isNotEmpty() && !finished) prayed.size.toFloat() / novena.days.size.coerceAtLeast(1) else null,
        done = finished,
        aspectRatio = aspectRatio,
        onClick = onOpen,
        tag = "novena_card_${novena.id}",
        description = listOfNotNull(novena.title.get(currentLanguage), label, origin).joinToString(", "),
        badge = origin,
        badgeTag = "novena_badge_${novena.id}",
        modifier = modifier
    )
}

/**
 * Art-led card for remote art with a bundled fallback (the kit's
 * [AppImageCard] has no fallback under a remote image).
 */
@Composable
internal fun RemoteArtCard(
    title: String,
    eyebrow: String?,
    meta: String?,
    imageUrl: String?,
    fallbackAsset: String?,
    aspectRatio: Float,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier,
    progress: Float? = null,
    done: Boolean = false,
    description: String? = null,
    badge: String? = null,
    badgeTag: String? = null
) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    Box(
        modifier
            .fillMaxWidth()
            // The art ratio is a minimum: with large text the card grows instead of squeezing the title or the badge.
            .layout { measurable, c ->
                val minHeight = if (c.hasBoundedWidth) (c.maxWidth / aspectRatio).roundToInt().coerceAtMost(c.maxHeight) else 0
                val placeable = measurable.measure(c.copy(minHeight = maxOf(c.minHeight, minHeight)))
                // maxOf: an intrinsic probe ignores minHeight, and the row must still see the art ratio.
                layout(placeable.width, maxOf(placeable.height, minHeight)) { placeable.place(0, 0) }
            }
            .lumenPress(onClick, 0.97f)
            .clip(ImageCardShape)
            .background(p.raised)
            .testTag(tag)
            .semantics(mergeDescendants = true) { if (description != null) contentDescription = description }
    ) {
        AppRemoteImage(
            imageUrl = imageUrl,
            fallbackAssetPath = fallbackAsset,
            modifier = Modifier.matchParentSize(),
            alignment = Alignment.TopCenter
        )
        // Mist: the art belongs to the canvas, then a scrim for white type.
        Box(Modifier.matchParentSize().background(if (design.isDark) Color.Black.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.06f)))
        Box(
            Modifier.matchParentSize().background(
                Brush.verticalGradient(
                    0f to Color.Transparent,
                    0.38f to Color.Transparent,
                    0.7f to Color.Black.copy(alpha = 0.38f),
                    1f to Color.Black.copy(alpha = 0.72f)
                )
            )
        )
        Box(Modifier.matchParentSize().border(1.dp, Color.White.copy(alpha = if (design.isDark) 0.08f else 0.3f), ImageCardShape))
        Column(Modifier.align(Alignment.BottomStart).padding(14.dp)) {
            if (eyebrow != null) {
                Text(eyebrow, style = styles.caption, color = Color.White.copy(alpha = 0.86f), maxLines = com.example.ui.design.appMaxLines(1), overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(1.dp))
            }
            Text(
                title,
                style = styles.headline.copy(fontWeight = FontWeight.Medium),
                color = Color.White,
                maxLines = com.example.ui.design.appMaxLines(3),
                overflow = TextOverflow.Ellipsis
            )
            if (meta != null || badge != null) {
                Spacer(Modifier.height(5.dp))
                // The badge sits beside the subtitle and wraps under it when the width runs out.
                @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
                androidx.compose.foundation.layout.FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (meta != null) Row(verticalAlignment = Alignment.CenterVertically) {
                        if (done) {
                            Box(
                                Modifier.size(15.dp).background(p.success, CircleShape),
                                contentAlignment = Alignment.Center
                            ) { Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(11.dp)) }
                            Spacer(Modifier.width(6.dp))
                        }
                        Text(meta, style = styles.caption, color = Color.White.copy(alpha = 0.9f), maxLines = com.example.ui.design.appMaxLines(1))
                    }
                    if (badge != null) NovenaOriginBadge(badge, badgeTag)
                }
            }
            if (progress != null) {
                Spacer(Modifier.height(8.dp))
                AppProgressBar(progress, color = Color.White, track = Color.White.copy(alpha = 0.3f), height = 3.dp)
            }
        }
    }
}

/**
 * The quiet provenance tag: readable text in a hairline capsule, drawn in the
 * card's own white-on-scrim idiom so it holds in every identity and appearance.
 */
@Composable
private fun NovenaOriginBadge(label: String, tag: String?) {
    val styles = LocalAppTextStyles.current
    val shape = RoundedCornerShape(percent = 50)
    Text(
        label,
        style = styles.caption.copy(fontWeight = FontWeight.Medium),
        color = Color.White,
        maxLines = com.example.ui.design.appMaxLines(2),
        modifier = Modifier
            .then(if (tag != null) Modifier.testTag(tag) else Modifier)
            .clip(shape)
            .background(Color.White.copy(alpha = 0.16f))
            .border(0.5.dp, Color.White.copy(alpha = 0.38f), shape)
            .padding(horizontal = 8.dp, vertical = 2.dp)
    )
}

// ========================================================== novena overview

/** Header for remote art (with bundled fallback): the shared detail header. */
@Composable
internal fun RemoteArtHeader(
    title: String,
    imageUrl: String?,
    fallbackAsset: String?,
    eyebrow: String? = null,
    meta: String? = null,
    metaIcon: ImageVector? = null,
    titleTag: String? = null,
    actions: @Composable () -> Unit = {}
) {
    AppDetailHeader(
        title = title,
        assetPath = fallbackAsset,
        imageUrl = imageUrl?.takeIf { it.isNotBlank() },
        eyebrow = eyebrow,
        meta = meta,
        metaIcon = metaIcon,
        titleTag = titleTag
    ) { actions() }
}

private val GenericDayTheme = Regex("^(D[ií]a|Day)\\s*\\d+$", RegexOption.IGNORE_CASE)

private fun dayTitle(language: AppLanguage, day: Int) = language.pick("Día $day", "Day $day", "Dia $day")

@Composable
internal fun NovenaOverviewView(
    novena: Novena,
    currentLanguage: AppLanguage,
    daysPrayed: Set<Int>,
    startedOn: Long?,
    onOpenDay: (Int) -> Unit,
    onToggleDay: (Int) -> Unit,
    onReset: () -> Unit,
    bottomPadding: Dp
) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    val context = LocalContext.current
    var showMercyGuide by rememberSaveable(novena.id) { mutableStateOf(false) }
    val isMercyNovena = novena.id == "novena-a-la-divina-misericordia"
    var confirmFinish by remember(novena.id) { mutableStateOf(false) }
    val title = novena.title.get(currentLanguage)
    AppInlineTitle(title)
    if (novena.editoriallySuspended()) {
        SuspendedNovenaNotice(novena, currentLanguage, daysPrayed, bottomPadding)
        return
    }
    val days = remember(novena, currentLanguage) { novena.availableDays(currentLanguage) }
    val prayedCount = days.count { it.dayNumber in daysPrayed }
    val total = days.size
    val finished = total > 0 && prayedCount == total
    val next = days.firstOrNull { it.dayNumber !in daysPrayed }?.dayNumber ?: days.firstOrNull()?.dayNumber
    val dateFormat = remember(currentLanguage) { DateFormat.getDateInstance(DateFormat.MEDIUM, Locale(currentLanguage.code)) }
    val started = startedOn?.takeIf { daysPrayed.isNotEmpty() }?.let { dateFormat.format(Date(it)) }
    val description = novena.description.get(currentLanguage)
    val patron = novena.patron.get(currentLanguage).takeIf {
        it.isNotBlank() && !it.equals(title, ignoreCase = true) && !title.contains(it, ignoreCase = true)
    }
    val promises = novena.promises.get(currentLanguage)
    val history = novena.miraculousHistory.get(currentLanguage)

    LazyColumn(
        Modifier
            .fillMaxSize()
            .testTag("novena_detail_${novena.id}"),
        contentPadding = PaddingValues(bottom = bottomPadding)
    ) {
        item(key = "hero") {
            RemoteArtHeader(
                title = title,
                imageUrl = null,
                fallbackAsset = rememberFirstAsset(novenaArt(novena), ArtLily),
                meta = listOfNotNull(
                    days.takeIf { it.isNotEmpty() }?.let { currentLanguage.pick("$total días", "$total days", "$total dias") },
                    started?.let { currentLanguage.pick("comenzada el $it", "started $it", "iniciada em $it") }
                ).joinToString(" · "),
                metaIcon = Icons.Outlined.CalendarMonth,
                titleTag = "novena_title"
            ) {
                AppGlassIconButton(
                    icon = Icons.Outlined.Share,
                    contentDescription = currentLanguage.pick("Compartir", "Share", "Compartilhar"),
                    onClick = { sharePrayerText(context, title, listOf(title, description).filter { it.isNotBlank() }.joinToString("\n\n")) },
                    onImage = true,
                    tag = "share_novena"
                )
            }
        }
        item(key = "intro") {
            Column(Modifier.padding(horizontal = design.spacing.gutter).padding(top = 6.dp)) {
                if (patron != null) {
                    Text(patron, style = styles.footnote, color = p.textSecondary)
                    Spacer(Modifier.height(12.dp))
                }
                if (description.isNotBlank()) {
                    Text(description, style = styles.callout, color = p.textPrimary)
                    Spacer(Modifier.height(22.dp))
                }
                if (prayedCount > 0) {
                    val progressText = currentLanguage.pick(
                        "$prayedCount de $total días rezados",
                        "$prayedCount of $total days prayed",
                        "$prayedCount de $total dias rezados"
                    )
                    AppProgressBar(
                        prayedCount.toFloat() / total,
                        color = if (finished) p.success else null,
                        modifier = Modifier.semantics { stateDescription = progressText }
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(progressText, style = styles.footnote, color = p.textSecondary)
                    Spacer(Modifier.height(20.dp))
                }
                if (days.size < novena.days.size) NovenaLanguageNotice(novena, currentLanguage, days.isEmpty())
                if (next != null) AppPrimaryCapsule(
                    label = when {
                        prayedCount == 0 -> currentLanguage.pick("Comenzar novena", "Begin novena", "Começar novena")
                        finished -> currentLanguage.pick("Rezar de nuevo", "Pray again", "Rezar de novo")
                        else -> currentLanguage.pick("Continuar · Día $next", "Continue · Day $next", "Continuar · Dia $next")
                    },
                    onClick = { onOpenDay(next) },
                    icon = Icons.Filled.PlayArrow,
                    tag = "novena_start_button"
                )
                if (daysPrayed.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    AppSecondaryCapsule(
                        label = currentLanguage.pick("Terminar novena", "Finish novena", "Encerrar novena"),
                        onClick = { confirmFinish = true },
                        fillWidth = true,
                        tag = "finish_novena_button"
                    )
                }
            }
        }
        if (isMercyNovena) item(key = "mercy_guide") {
            AppListGroup {
                AppListRow(title = mercyPracticeTitle.get(currentLanguage),
                    subtitle = currentLanguage.pick("El calendario y las nueve intenciones", "When to begin and the nine intentions",
                        "Quando começar e as nove intenções"),
                    onClick = { showMercyGuide = true }, modifier = Modifier.testTag("open_mercy_novena_guide"))
            }
        }
        if (days.isNotEmpty()) item(key = "days_header") {
            PrayerSectionHeader(
                currentLanguage.pick("Días", "Days", "Dias"),
                trailing = "$prayedCount/$total"
            )
        }
        itemsIndexed(days, key = { _, d -> "day_${d.dayNumber}" }) { index, day ->
            val position = prayerGroupPosition(index, days.size)
            val prayed = day.dayNumber in daysPrayed
            val theme = day.theme.get(currentLanguage).trim()
            val label = dayTitle(currentLanguage, day.dayNumber)
            val subtitle = listOfNotNull(
                theme.takeIf { it.isNotBlank() && !GenericDayTheme.matches(it) },
                day.scripture.takeIf { it.isNotBlank() }
            ).joinToString(" · ").ifBlank { null }
            Box(Modifier.groupedItem(position)) {
                AppCheckRow(
                    label = label,
                    checked = prayed,
                    onToggle = { onToggleDay(day.dayNumber) },
                    subtitle = subtitle,
                    trailingText = if (!finished && prayedCount > 0 && day.dayNumber == next)
                        currentLanguage.pick("Siguiente", "Next", "Próximo") else null,
                    onOpen = { onOpenDay(day.dayNumber) },
                    showDivider = position == GroupPosition.First || position == GroupPosition.Middle,
                    tag = "novena_day_${day.dayNumber}",
                    checkTag = "novena_day_check_${day.dayNumber}",
                    modifier = Modifier.semantics {
                        stateDescription = if (prayed) currentLanguage.pick("Rezado", "Prayed", "Rezado")
                        else currentLanguage.pick("Pendiente", "Pending", "Pendente")
                    }
                )
            }
        }
        novena.image?.let { path ->
            item(key = "image_credit") {
                val credit = remember(path) { DevotionImageCredits.install(context); DevotionImageCredits.forAsset(path) }
                val links = LocalUriHandler.current
                val url = credit?.safeUrl
                if (credit != null) Text(imageCreditLine(credit, currentLanguage), style = styles.footnote, color = p.textSecondary,
                    modifier = Modifier.fillMaxWidth()
                        .then(if (url != null) Modifier.clickable(role = Role.Button) { runCatching { links.openUri(url) } } else Modifier)
                        .padding(horizontal = design.spacing.gutter, vertical = 16.dp).testTag("novena_image_credit"))
            }
        }
        val provenance = novena.provenance
        if (provenance != null) {
            item(key = "provenance") { NovenaProvenanceSections(provenance, currentLanguage) }
        } else {
            if (promises.isNotBlank() || history.isNotBlank()) {
                item(key = "promises") {
                    PrayerSectionHeader(
                        currentLanguage.pick("Promesas y milagros registrados", "Recorded promises and miracles", "Promessas e milagres registrados")
                    )
                    Column(Modifier.padding(horizontal = design.spacing.gutter)) {
                        if (promises.isNotBlank()) PrayerReadingParagraphs(promises)
                        if (promises.isNotBlank() && history.isNotBlank()) Spacer(Modifier.height(16.dp))
                        if (history.isNotBlank()) Text(history, style = styles.callout, color = p.textSecondary)
                    }
                }
            }
        }
    }

    if (showMercyGuide && isMercyNovena) {
        AppSheet(onDismiss = { showMercyGuide = false }, title = mercyPracticeTitle.get(currentLanguage),
            tag = "mercy_novena_guide_sheet") {
            MercyPracticeGuide(currentLanguage, MercyPractice.NOVENA, Modifier.padding(horizontal = design.spacing.gutter))
        }
    }

    if (confirmFinish && daysPrayed.isNotEmpty()) {
        val n = daysPrayed.size
        AppConfirmDialog(
            title = currentLanguage.pick("¿Terminar la novena?", "Finish this novena?", "Encerrar a novena?"),
            message = if (n == 1) currentLanguage.pick(
                "Saldrá de En curso y se desmarcará su único día rezado. Puedes empezarla otra vez cuando quieras.",
                "It will leave In progress and its one prayed day will be unmarked. You can begin it again any time.",
                "Ela sairá de Em andamento e seu único dia rezado será desmarcado. Você pode começá-la de novo quando quiser."
            ) else currentLanguage.pick(
                "Saldrá de En curso y se desmarcarán sus $n días. Puedes empezarla otra vez cuando quieras.",
                "It will leave In progress and its $n days will be unmarked. You can begin it again any time.",
                "Ela sairá de Em andamento e seus $n dias serão desmarcados. Você pode começá-la de novo quando quiser."
            ),
            confirmLabel = currentLanguage.pick("Terminar", "Finish", "Encerrar"),
            dismissLabel = currentLanguage.pick("Cancelar", "Cancel", "Cancelar"),
            onConfirm = {
                confirmFinish = false
                onReset()
            },
            onDismiss = { confirmFinish = false },
            destructive = false,
            tag = "finish_novena_dialog"
        )
    }
}

internal fun Novena.editoriallySuspended() = "editorial_suspended" in tags
private fun Novena.availableDays(language: AppLanguage) = if (editoriallySuspended()) emptyList() else days.filter { it.prayer.get(language).isNotBlank() }

@Composable
private fun SuspendedNovenaNotice(novena: Novena, language: AppLanguage, prayed: Set<Int>, bottomPadding: Dp = 24.dp) {
    val total = novena.dayNumbers().size
    val count = novena.dayNumbers().count { it in prayed }
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val status = language.pick("Edición no disponible", "Edition unavailable", "Edição indisponível")
    LazyColumn(Modifier.fillMaxSize().testTag("novena_detail_${novena.id}"), contentPadding = PaddingValues(bottom = bottomPadding)) {
        item(key = "hero") {
            AppDetailHeader(title = novena.title.get(language), meta = status, titleTag = "novena_title")
        }
        item(key = "suspended") {
            Column(Modifier.fillMaxWidth().padding(design.spacing.gutter).testTag("novena_editorial_suspended")) {
                Text(novena.description.get(language), style = styles.callout, color = design.palette.textPrimary)
                Spacer(Modifier.height(12.dp))
                Text(language.pick("Registro histórico: $count de $total días. No se ha borrado tu progreso.", "Historical record: $count of $total days. Your progress has not been erased.", "Registro histórico: $count de $total dias. Seu progresso não foi apagado."), style = styles.footnote, color = design.palette.textSecondary)
            }
        }
    }
}

@Composable
private fun NovenaLanguageNotice(novena: Novena, language: AppLanguage, allDaysMissing: Boolean) {
    val available = remember(novena) {
        AppLanguage.entries.filter { candidate -> novena.days.any { it.prayer.get(candidate).isNotBlank() } }
            .joinToString(" · ") { it.displayName }
    }
    val text = if (available.isBlank()) language.pick(
        "Esta novena todavía no tiene un texto disponible.",
        "This novena's text is unavailable.",
        "O texto desta novena ainda não está disponível."
    ) else if (allDaysMissing) language.pick(
        "Esta novena está disponible en $available. Puedes cambiar el idioma en Ajustes.",
        "This novena is available in $available. You can change the language in Settings.",
        "Esta novena está disponível em $available. Você pode alterar o idioma nos Ajustes."
    ) else language.pick(
        "Algunos días todavía no están disponibles en este idioma.",
        "Some days are unavailable in this language.",
        "Alguns dias ainda não estão disponíveis neste idioma."
    )
    Text(
        text,
        Modifier.testTag("novena_language_notice"),
        style = LocalAppTextStyles.current.callout,
        color = LocalAppDesign.current.palette.textSecondary
    )
    Spacer(Modifier.height(16.dp))
}

@Composable
private fun NovenaProvenanceSections(provenance: NovenaProvenance, language: AppLanguage) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    val gutter = Modifier.padding(horizontal = design.spacing.gutter)
    @Composable fun Labelled(label: String, value: String) {
        if (value.isNotBlank()) Column(Modifier.fillMaxWidth().padding(top = 10.dp)) {
            Text(label, style = styles.footnote, color = p.textSecondary)
            Text(value, style = styles.callout, color = p.textPrimary)
        }
    }
    Column(Modifier.fillMaxWidth().testTag("novena_history")) {
        AppSectionHeader(language.pick("Historia", "History", "História"))
        Column(gutter) {
            PrayerReadingParagraphs(provenance.history.get(language))
            provenance.origin.get(language).takeIf { it.isNotBlank() }?.let {
                Text(it, style = styles.footnote, color = p.textSecondary, modifier = Modifier.padding(top = 12.dp))
            }
            provenance.approval.get(language).takeIf { it.isNotBlank() }?.let {
                Text(
                    language.pick("Aprobación", "Approval", "Aprovação") + ": " + it,
                    style = styles.footnote, color = p.textSecondary, modifier = Modifier.padding(top = 8.dp)
                )
            }
            provenance.sources.forEach {
                Text(language.catechismReference(it), style = styles.footnote, color = p.textSecondary, modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
    Column(Modifier.fillMaxWidth().testTag("novena_promise")) {
        AppSectionHeader(language.pick("Promesa", "Promise", "Promessa"))
        Column(gutter) { PromiseCard(provenance.promise, language) }
    }
    provenance.commercialAdditions.get(language).takeIf { it.isNotBlank() }?.let {
        Spacer(Modifier.height(design.spacing.sectionGap))
        AppBanner(
            title = language.pick(
                "Añadidos que no forman parte de la devoción",
                "Additions that are not part of the devotion",
                "Acréscimos que não fazem parte da devoção"
            ),
            body = it,
            accentColorHex = 0xFFB26A00,
            modifier = Modifier.padding(horizontal = design.spacing.gutter).testTag("novena_commercial_warning")
        )
    }
    provenance.pastoralNote.get(language).takeIf { it.isNotBlank() }?.let {
        Spacer(Modifier.height(design.spacing.sectionGap))
        Column(gutter.testTag("novena_pastoral_note")) {
            AppCard(Modifier.fillMaxWidth()) {
                Text(language.pick("Nota pastoral", "Pastoral note", "Nota pastoral"), style = styles.footnote, color = p.textSecondary)
                Text(it, style = styles.callout, color = p.textPrimary, modifier = Modifier.padding(top = 6.dp))
            }
        }
    }
}

// ============================================================ novena day

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun NovenaDayView(
    novena: Novena,
    currentLanguage: AppLanguage,
    activeDay: Int,
    onSelectDay: (Int) -> Unit,
    daysPrayed: Set<Int>,
    currentlySpeaking: String?,
    onListen: (text: String, title: String) -> Unit,
    onStop: () -> Unit,
    onToggleDay: (Int) -> Unit,
    onOpenRosary: (() -> Unit)? = null,
    onContinueChaplet: (() -> Unit)? = null
) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    val context = LocalContext.current
    var showReading by rememberSaveable { mutableStateOf(false) }
    AppHideTabBar()
    if (novena.editoriallySuspended()) {
        AppInlineTitle(novena.title.get(currentLanguage))
        SuspendedNovenaNotice(novena, currentLanguage, daysPrayed)
        return
    }

    val days = remember(novena, currentLanguage) { novena.availableDays(currentLanguage) }
    val dayData = days.firstOrNull { it.dayNumber == activeDay }
    if (dayData == null) {
        AppInlineTitle(novena.title.get(currentLanguage))
        Column(Modifier.fillMaxWidth().padding(design.spacing.gutter)) {
            NovenaLanguageNotice(novena, currentLanguage, days.isEmpty())
            AppSecondaryCapsule(
                label = currentLanguage.pick("Ver la ficha de la novena", "Open the novena overview", "Ver a ficha da novena"),
                onClick = { onSelectDay(0) },
                tag = "novena_unavailable_overview"
            )
        }
        return
    }
    val fullPrayer = dayData.prayer.get(currentLanguage)
    val continueChaplet = onContinueChaplet?.takeIf { novena.id == MercyNovenaInvitation.NOVENA_ID }
    val prayerText = if (continueChaplet != null) mercyIntentionText(fullPrayer, currentLanguage) ?: fullPrayer else fullPrayer
    val editorialNote = dayData.editorialNote.get(currentLanguage).trim()
    val editorialSource = dayData.editorialSourceFor(currentLanguage)
    // Notes are footnotes: they always follow the prayer, never precede it.
    val editorialLabel = currentLanguage.pick("Nota editorial y pastoral", "Editorial and pastoral note", "Nota editorial e pastoral")
    val sharedPrayer = novenaSharedPrayerText(fullPrayer, editorialLabel, editorialNote, editorialSource)
    // The source stores each day's prayer in both fields: the meditation is
    // shown only when it says something the prayer does not.
    val meditation = dayData.meditation.get(currentLanguage).takeUnless { it.trim() == fullPrayer.trim() }.orEmpty()
    val guidance = dayData.intentionGuidance.get(currentLanguage)
    val theme = dayData.theme.get(currentLanguage).trim().takeIf { it.isNotBlank() && !GenericDayTheme.matches(it) }
    val prayed = dayData.dayNumber in daysPrayed
    val speaking = currentlySpeaking != null
    val total = novena.days.size
    val dayLabel = dayTitle(currentLanguage, dayData.dayNumber)
    val fullDayLabel = currentLanguage.pick("$dayLabel de $total", "$dayLabel of $total", "$dayLabel de $total")
    val listenTitle = "$dayLabel · ${splitNovenaTitle(novena.title.get(currentLanguage), currentLanguage).subject}"
    AppInlineTitle(listenTitle)
    val paragraphs = remember(prayerText) { prayerText.split(Regex("\\n\\s*\\n")).map { it.trim() }.filter { it.isNotEmpty() } }
    val narrationText = remember(novena.id, currentLanguage, prayerText) {
        withoutCatechismUrls(novenaNarrationText(novena.id, currentLanguage, prayerText))
    }
    val optionalNarration = remember(novena.id, currentLanguage, prayerText) {
        reviewedOptionalNovenaNarration(novena.id, currentLanguage, prayerText)?.let(::withoutCatechismUrls)
    }
    var showOptionalAudio by remember(novena.id, activeDay, currentLanguage, prayerText) { mutableStateOf(false) }
    val listenConfirmed: () -> Unit = {
        if (optionalNarration == null) onListen(narrationText, listenTitle)
        else showOptionalAudio = true
    }
    val listenAction: () -> Unit = {
        if (speaking) onStop()
        else listenConfirmed()
    }
    val countBlocks = remember(novena.id, currentLanguage, prayerText) {
        novenaCountBlocks(novena.id, currentLanguage, paragraphs)
    }
    val segmentedRosary = novena.id == KNOTS_NOVENA_ID && countBlocks.map { it.paragraph } == listOf(4, 6)
    val writtenResponseParagraphs = remember(novena.id, currentLanguage, prayerText) {
        reviewedWrittenResponseParagraphs(novena.id, currentLanguage, paragraphs)
    }
    val writtenHeadingParagraphs = remember(novena.id, currentLanguage, prayerText) {
        reviewedWrittenHeadingParagraphs(novena.id, currentLanguage, paragraphs) +
            reviewedLot70HeadingParagraphs(novena.id, currentLanguage, paragraphs)
    }
    val writtenRefrainRanges = remember(novena.id, currentLanguage, prayerText) {
        reviewedWrittenRefrainRanges(novena.id, currentLanguage, paragraphs)
    }
    val blockIndices = remember(countBlocks) { countBlocks.withIndex().filter { it.value.writtenParagraphs.isEmpty() }.associate { it.value.paragraph to it.index } }
    val writtenIndices = remember(countBlocks) {
        countBlocks.flatMapIndexed { index, block -> block.writtenParagraphs.mapIndexed { step, paragraph -> paragraph to (index to step) } }.toMap()
    }
    // Repetitions are a voluntary aid, independent of persisted day completion.
    // Keep them across scrolling and configuration changes within the current day.
    val counterIdentity = remember(novena.id, currentLanguage, activeDay, prayerText, countBlocks) {
        novenaCounterIdentity(novena.id, currentLanguage, activeDay, prayerText, countBlocks)
    }
    val counterSaver = remember(counterIdentity) { novenaCounterSaver(counterIdentity, countBlocks) }
    var repetitionCounts by rememberSaveable(counterIdentity, stateSaver = counterSaver) {
        mutableStateOf(IntArray(countBlocks.size))
    }
    val paragraphCounter: @Composable (Int) -> Unit = { i ->
        blockIndices[i]?.let { index ->
            NovenaCountControl(countBlocks[index], repetitionCounts.getOrElse(index) { 0 }, currentLanguage,
                ordinal = index + 1, showStepOrdinal = !segmentedRosary) { count ->
                repetitionCounts = repetitionCounts.copyOf(countBlocks.size).apply { this[index] = count }
            }
        }
        writtenIndices[i]?.let { (index, step) ->
            NovenaWrittenStepControl(countBlocks[index], index + 1, step, repetitionCounts.getOrElse(index) { 0 }, currentLanguage) { count ->
                repetitionCounts = repetitionCounts.copyOf(countBlocks.size).apply { this[index] = count }
            }
        }
    }
    val rosaryAnchor = remember(novena.id, currentLanguage, prayerText) {
        novenaRosaryGuideAnchor(novena.id, currentLanguage, paragraphs)
    }
    val rosaryAction: @Composable (Int) -> Unit = { index ->
        // Read where it is drawn: candlelight has its own.
        val p = LocalAppDesign.current.palette
        if (index == rosaryAnchor && onOpenRosary != null) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(currentLanguage.pick(
                    "El Rosario guiado permite rezar las cinco decenas en lugar de seguir las instrucciones de abajo. Elige los misterios de hoy y, si hay una sesión anterior, reiníciala cuando corresponda. Al volver, registra la jornada manualmente.",
                    "Use the guided Rosary to pray all five decades instead of following the instructions below. Choose today's mysteries and restart any previous session if appropriate. Mark the novena day manually on return.",
                    "Use o Rosário guiado para rezar as cinco dezenas em vez de seguir as instruções abaixo. Escolha os mistérios de hoje e reinicie a sessão anterior, se for o caso. Ao voltar, marque a jornada manualmente."
                ), style = styles.callout, color = p.textSecondary)
                AppSecondaryCapsule(
                    label = currentLanguage.pick("Abrir Rosario guiado", "Open guided Rosary", "Abrir Rosário guiado"),
                    onClick = { if (speaking) onStop(); onOpenRosary() },
                    fillWidth = true,
                    tag = "novena_open_guided_rosary"
                )
            }
        }
    }
    val completeEdition = remember(novena, currentLanguage, activeDay) {
        novenaCompleteEdition(novena, currentLanguage, activeDay)
    }
    val window = appWindowSize()
    val portrait = window.height >= window.width
    val dockInset = appDockInset()
    val measure = appReadingMeasure(currentLanguage)
    val sheetWidth = measure + design.spacing.cardPadding * 2
    // The three destinations are within this one reading sheet. These actions
    // move the viewport only: they do not record a decade, a prayer, or a day.
    val segmentAnchors = remember(counterIdentity) { if (segmentedRosary) List(3) { BringIntoViewRequester() } else emptyList() }
    val segmentScope = rememberCoroutineScope()
    val segmentHeading: @Composable (Int) -> Unit = { index ->
        val p = LocalAppDesign.current.palette
        if (segmentedRosary && index in 4..6) {
            val label = when (index) {
                4 -> currentLanguage.pick("Rosario · decenas 1–3", "Rosary · decades 1–3", "Terço · mistérios 1–3")
                5 -> currentLanguage.pick("Oración propia del día", "Prayer for this day", "Oração própria do dia")
                else -> currentLanguage.pick("Rosario · decenas 4–5", "Rosary · decades 4–5", "Terço · mistérios 4–5")
            }
            Text(label, style = styles.headline, color = p.textPrimary,
                modifier = Modifier.bringIntoViewRequester(segmentAnchors[index - 4])
                    .testTag("novena_segment_heading_$index").semantics { heading() })
            if (index != 5) Text(currentLanguage.pick(
                "Registro voluntario de las decenas ya rezadas.",
                "Optional record of decades already prayed.",
                "Registro facultativo dos mistérios já rezados."
            ), style = styles.callout, color = p.textSecondary)
        }
    }
    val segmentNavigation: @Composable (Int) -> Unit = { index ->
        if (segmentedRosary && index in 4..6) {
            val go: (Int) -> Unit = { target ->
                segmentScope.launch { segmentAnchors[target - 4].bringIntoView() }
            }
            if (index == 5) AppSecondaryCapsule(
                label = currentLanguage.pick("Volver a las primeras tres decenas", "Return to the first three decades", "Voltar aos três primeiros mistérios"),
                onClick = { go(4) }, fillWidth = true, tag = "novena_segment_5_to_4")
            AppSecondaryCapsule(
                label = when (index) {
                    4 -> currentLanguage.pick("Ir a la oración propia", "Go to the daily prayer", "Ir à oração própria")
                    5 -> currentLanguage.pick("Ir a las últimas dos decenas", "Go to the last two decades", "Ir aos dois últimos mistérios")
                    else -> currentLanguage.pick("Volver a la oración propia", "Return to the daily prayer", "Voltar à oração própria")
                },
                onClick = { go(if (index == 5) 6 else 5) }, fillWidth = true,
                tag = "novena_segment_${index}_to_${if (index == 5) 6 else 5}")
        }
    }

    fun LazyListScope.dayEditorialNoteItem() {
        if (editorialNote.isNotEmpty()) item(key = "day_editorial_note") {
            Spacer(Modifier.height(design.spacing.cardGap))
            Box(Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter), contentAlignment = Alignment.TopCenter) {
                AppCard(Modifier.then(if (portrait) Modifier.widthIn(max = sheetWidth) else Modifier).fillMaxWidth().testTag("novena_day_editorial_note")) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(editorialLabel, style = styles.headline, color = p.textPrimary,
                            modifier = Modifier.semantics { heading() })
                        SelectionContainer {
                            Text(editorialNote, style = styles.callout, color = p.textPrimary)
                        }
                    }
                }
            }
        }
    }

    fun LazyListScope.dayEditorialSourceItem() {
        if (editorialNote.isNotEmpty() && editorialSource != null && editorialSource != completeEdition?.url) {
            item(key = "day_editorial_source") {
                Box(Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter, vertical = 8.dp), contentAlignment = Alignment.TopCenter) {
                    Column(Modifier.then(if (portrait) Modifier.widthIn(max = sheetWidth) else Modifier).fillMaxWidth()) {
                        if (editorialSource != null && editorialSource != completeEdition?.url) {
                            val uriHandler = LocalUriHandler.current
                            var browserFailed by remember(editorialSource) { mutableStateOf(false) }
                            AppSecondaryCapsule(
                                label = currentLanguage.pick("Consultar la fuente", "View the source", "Consultar a fonte"),
                                onClick = { browserFailed = runCatching { uriHandler.openUri(editorialSource) }.isFailure },
                                modifier = Modifier.semantics {
                                    stateDescription = currentLanguage.pick("Se abre en el navegador", "Opens in browser", "Abre no navegador")
                                },
                                icon = Icons.AutoMirrored.Outlined.OpenInNew,
                                fillWidth = true,
                                tag = "novena_day_editorial_source"
                            )
                            if (browserFailed) Text(
                                currentLanguage.pick("No se pudo abrir el navegador.", "Could not open the browser.", "Não foi possível abrir o navegador."),
                                style = styles.footnote, color = p.textSecondary,
                                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                            )
                        }
                    }
                }
            }
        }
    }

    /** Footnotes after the prayer: editorial note, its source, the complete edition and pastoral context. */
    fun LazyListScope.dayFooterItems() {
        dayEditorialNoteItem()
        dayEditorialSourceItem()
        if (completeEdition != null) {
            item(key = "complete_edition_link") {
                Spacer(Modifier.height(design.spacing.cardGap))
                Box(Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter), contentAlignment = Alignment.TopCenter) {
                    AppCard(Modifier.then(if (portrait) Modifier.widthIn(max = sheetWidth) else Modifier).fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(currentLanguage.pick("El texto de la app está abreviado.", "The text in the app is abridged.", "O texto do aplicativo está abreviado."),
                                style = styles.callout, color = p.textPrimary)
                            val uriHandler = LocalUriHandler.current
                            var browserFailed by remember(completeEdition.url) { mutableStateOf(false) }
                            AppSecondaryCapsule(
                                label = completeEdition.label(currentLanguage),
                                onClick = { browserFailed = runCatching { uriHandler.openUri(completeEdition.url) }.isFailure },
                                modifier = Modifier.semantics {
                                    stateDescription = currentLanguage.pick("Se abre en el navegador", "Opens in browser", "Abre no navegador")
                                },
                                icon = Icons.AutoMirrored.Outlined.OpenInNew,
                                fillWidth = true,
                                tag = "novena_complete_external_edition"
                            )
                            if (browserFailed) Text(
                                currentLanguage.pick("No se pudo abrir el navegador.", "Could not open the browser.", "Não foi possível abrir o navegador."),
                                style = styles.footnote, color = p.textSecondary,
                                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                            )
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
            }
        }
        if ("pastoral_review" in novena.tags) item(key = "pastoral_context") {
            Box(Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter), contentAlignment = Alignment.TopCenter) {
            Column(Modifier.then(if (portrait) Modifier.widthIn(max = sheetWidth) else Modifier).fillMaxWidth().padding(vertical = 16.dp)) {
                Text(currentLanguage.pick("Nota pastoral", "Pastoral note", "Nota pastoral"), style = styles.headline, color = p.textPrimary)
                Spacer(Modifier.height(8.dp))
                Text(novena.description.get(currentLanguage), style = styles.callout, color = p.textSecondary)
            }
            }
        }
    }

    // Reserve the actual measured reading bar instead of overlaying interactive prayer controls.
    Column(Modifier.fillMaxSize()) {
    LazyColumn(
        Modifier
            .weight(1f)
            .fillMaxWidth()
            .testTag("novena_day_reader"),
        contentPadding = PaddingValues(bottom = if (portrait) 24.dp else dockInset + 40.dp)
    ) {
        item(key = "hero") {
            if (portrait) AppDetailHeader(
                title = fullDayLabel,
                eyebrow = novena.title.get(currentLanguage),
                meta = if (prayed) currentLanguage.pick("Rezado", "Prayed", "Rezado") else null,
                titleTag = "novena_day_title"
            ) else RemoteArtHeader(
                title = dayLabel,
                eyebrow = novena.title.get(currentLanguage),
                imageUrl = null,
                fallbackAsset = rememberFirstAsset(novenaArt(novena), ArtLily),
                meta = if (prayed) currentLanguage.pick("de $total · Rezado", "of $total · Prayed", "de $total · Rezado")
                else currentLanguage.pick("de $total", "of $total", "de $total"),
                titleTag = "novena_day_title"
            ) {
                AppGlassIconButton(
                    icon = if (speaking) Icons.Filled.Stop else Icons.Outlined.Headphones,
                    contentDescription = if (speaking) currentLanguage.pick("Detener", "Stop", "Parar")
                    else currentLanguage.pick("Escuchar", "Listen", "Ouvir"),
                    onClick = listenAction,
                    onImage = true,
                    tag = "novena_listen_button"
                )
                AppGlassIconButton(
                    icon = Icons.Outlined.TextFields,
                    contentDescription = currentLanguage.pick("Tamaño del texto", "Text size", "Tamanho do texto"),
                    onClick = { showReading = true },
                    onImage = true,
                    tag = "novena_text_settings"
                )
            }
        }
        item(key = "strip") {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            Column(Modifier.then(if (portrait) Modifier.widthIn(max = sheetWidth + design.spacing.gutter * 2) else Modifier).fillMaxWidth()) {
            DayStrip(
                days = days.map { it.dayNumber },
                activeDay = dayData.dayNumber,
                prayed = daysPrayed,
                onSelect = onSelectDay,
                currentLanguage = currentLanguage,
                quietSelection = portrait
            )
            Spacer(Modifier.height(22.dp))
            }
            }
        }
        if (theme != null) {
            item(key = "theme") {
                Box(Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter), contentAlignment = Alignment.TopCenter) {
                    Text(theme, style = styles.title2, color = p.textPrimary,
                        modifier = Modifier.then(if (portrait) Modifier.widthIn(max = sheetWidth) else Modifier).fillMaxWidth())
                }
                Spacer(Modifier.height(14.dp))
            }
        }
        if (meditation.isNotBlank()) {
            item(key = "meditation") {
                if (portrait) Box(Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter), contentAlignment = Alignment.TopCenter) {
                    AppCard(Modifier.widthIn(max = sheetWidth)) {
                        SelectionContainer { PrayerReadingParagraphs(meditation, measured = true, readingMeasure = measure) }
                    }
                } else Column(Modifier.padding(horizontal = design.spacing.gutter)) { PrayerReadingParagraphs(meditation) }
                Spacer(Modifier.height(20.dp))
            }
        }
        if (guidance.isNotBlank()) {
            item(key = "guidance") {
                Box(Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter), contentAlignment = Alignment.TopCenter) {
                    AppGlassSurface(Modifier.then(if (portrait) Modifier.widthIn(max = sheetWidth) else Modifier).fillMaxWidth(), contentPadding = PaddingValues(18.dp)) {
                        Column {
                            Text(currentLanguage.pick("Tu intención", "Your intention", "Sua intenção"), style = styles.footnote, color = p.textSecondary)
                            Spacer(Modifier.height(4.dp))
                            Text(guidance, style = styles.callout, color = p.textPrimary)
                        }
                    }
                }
                Spacer(Modifier.height(22.dp))
            }
        }
        if (portrait) item(key = "reading_sheet") {
            Box(Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter), contentAlignment = Alignment.TopCenter) {
            AppCard(Modifier.widthIn(max = sheetWidth)) {
                SelectionContainer {
                    Column(verticalArrangement = Arrangement.spacedBy(design.spacing.cardGap)) {
                        paragraphs.forEachIndexed { i, text ->
                            segmentHeading(i)
                            PrayerReadingText(text, highlighted = false, measured = true, readingMeasure = measure,
                                literalResponseSigla = i in writtenResponseParagraphs, sectionHeading = i in writtenHeadingParagraphs,
                                literalRefrainRanges = writtenRefrainRanges[i].orEmpty())
                            paragraphCounter(i)
                            rosaryAction(i)
                            segmentNavigation(i)
                        }
                    }
                }
            }
            }
        } else if (segmentedRosary) item(key = "reading_sheet") {
            // Keep all three contextual destinations composed in landscape too.
            Column(Modifier.padding(horizontal = design.spacing.gutter).padding(bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                paragraphs.forEachIndexed { i, para ->
                    segmentHeading(i)
                    PrayerReadingText(para, highlighted = false, literalResponseSigla = i in writtenResponseParagraphs,
                        sectionHeading = i in writtenHeadingParagraphs, literalRefrainRanges = writtenRefrainRanges[i].orEmpty())
                    paragraphCounter(i)
                    segmentNavigation(i)
                }
            }
        } else itemsIndexed(paragraphs, key = { i, _ -> "para_$i" }) { i, para ->
            Column(Modifier.padding(horizontal = design.spacing.gutter).padding(bottom = 14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PrayerReadingText(para, highlighted = false, literalResponseSigla = i in writtenResponseParagraphs,
                    sectionHeading = i in writtenHeadingParagraphs, literalRefrainRanges = writtenRefrainRanges[i].orEmpty())
                paragraphCounter(i)
                rosaryAction(i)
            }
        }
        if (continueChaplet != null) item(key = "mercy_continue") {
            Box(Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter, vertical = 12.dp),
                contentAlignment = Alignment.TopCenter) {
                AppPrimaryCapsule(
                    label = currentLanguage.pick("Continuar con la Coronilla", "Continue with the Chaplet", "Continuar com o Terço"),
                    modifier = if (portrait) Modifier.widthIn(max = sheetWidth) else Modifier,
                    onClick = { if (speaking) onStop(); continueChaplet() },
                    tag = "mercy_continue_chaplet"
                )
            }
        }
        dayFooterItems()
        item(key = "complete") {
            Box(Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter), contentAlignment = Alignment.TopCenter) {
            Column(
                Modifier
                    .then(if (portrait) Modifier.widthIn(max = sheetWidth) else Modifier)
                    .fillMaxWidth()
                    .padding(top = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (!prayed) {
                    val completeLabel = currentLanguage.pick("Completar día ${dayData.dayNumber}", "Complete day ${dayData.dayNumber}", "Completar dia ${dayData.dayNumber}")
                    if (portrait) AppSecondaryCapsule(
                        label = completeLabel,
                        onClick = { onToggleDay(dayData.dayNumber) },
                        icon = Icons.Filled.Check,
                        fillWidth = true,
                        tag = "complete_novena_day_button"
                    ) else AppPrimaryCapsule(
                        label = currentLanguage.pick("Completar día ${dayData.dayNumber}", "Complete day ${dayData.dayNumber}", "Completar dia ${dayData.dayNumber}"),
                        onClick = { onToggleDay(dayData.dayNumber) },
                        icon = Icons.Filled.Check,
                        tag = "complete_novena_day_button"
                    )
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(22.dp).background(p.success, CircleShape), contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(15.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            currentLanguage.pick("Día ${dayData.dayNumber} rezado", "Day ${dayData.dayNumber} prayed", "Dia ${dayData.dayNumber} rezado"),
                            style = styles.headline,
                            color = p.textPrimary
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    AppSecondaryCapsule(
                        label = currentLanguage.pick("Deshacer día", "Undo day", "Desfazer dia"),
                        onClick = { onToggleDay(dayData.dayNumber) },
                        fillWidth = true,
                        tag = "complete_novena_day_button"
                    )
                }
                if (!portrait) {
                Spacer(Modifier.height(18.dp))
                AppSecondaryCapsule(
                    label = currentLanguage.pick("Compartir", "Share", "Compartilhar"),
                    icon = Icons.Outlined.Share,
                    onClick = { sharePrayerText(context, "${novena.title.get(currentLanguage)} · $dayLabel", sharedPrayer) },
                    tag = "share_novena_day"
                )
                }
            }
            }
        }
        if (portrait && novena.image != null) item(key = "day_art") {
            Spacer(Modifier.height(design.spacing.cardGap))
            Box(Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter), contentAlignment = Alignment.TopCenter) {
            AppCard(Modifier.widthIn(max = sheetWidth)) {
                AppRemoteImage(
                    imageUrl = null,
                    fallbackAssetPath = rememberFirstAsset(novenaArt(novena), ArtLily),
                    modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(design.shapes.card).testTag("novena_day_art"),
                    alignment = if (novena.id == MercyNovenaInvitation.NOVENA_ID) Alignment.TopCenter else BiasAlignment(0f, -0.4f)
                )
            }
            }
        }
    }
    if (portrait) AppReadingBar(
        textLabel = currentLanguage.pick("Texto: tamaño y tipo de letra", "Text: size and font", "Texto: tamanho e tipo de letra"),
        onText = { showReading = true },
        textTag = "novena_text_settings",
        modifier = Modifier.padding(bottom = dockInset + 12.dp),
        fadeAbove = false,
        onListen = listenAction,
        listening = speaking,
        listenLabel = currentLanguage.pick("Escuchar", "Listen", "Ouvir"),
        pauseLabel = currentLanguage.pick("Detener", "Stop", "Parar"),
        listeningStops = true,
        listenTag = "novena_listen_button",
        quietListen = continueChaplet != null,
        start = {
            AppActionBarItem(Icons.Outlined.Share,
                currentLanguage.pick("Compartir", "Share", "Compartilhar"),
                onClick = { sharePrayerText(context, "${novena.title.get(currentLanguage)} · $dayLabel", sharedPrayer) },
                tag = "share_novena_day")
        },
        third = { ReadingBookmarkButton(ReadingReference.Novena(novena.id, dayData.dayNumber), listenTitle, listenTitle, currentLanguage) }
    )
    }

    if (showOptionalAudio && optionalNarration != null) {
        AppSheet(
            onDismiss = { showOptionalAudio = false },
            title = currentLanguage.pick("Oraciones opcionales", "Optional prayers", "Orações opcionais"),
            tag = "novena_optional_audio"
        ) {
            Column(Modifier.padding(horizontal = design.spacing.gutter), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AppSecondaryCapsule(
                    label = currentLanguage.pick("Escuchar texto completo", "Listen to complete text", "Ouvir o texto completo"),
                    onClick = { showOptionalAudio = false; onListen(narrationText, listenTitle) },
                    fillWidth = true, tag = "novena_optional_audio_full"
                )
                AppSecondaryCapsule(
                    label = currentLanguage.pick("Escuchar sin las oraciones opcionales", "Listen without the optional prayers", "Ouvir sem as orações opcionais"),
                    onClick = { showOptionalAudio = false; onListen(optionalNarration, listenTitle) },
                    fillWidth = true, tag = "novena_optional_audio_skip"
                )
            }
        }
    }
    val candle = rememberCandlelight()
    val meditationParagraphs = remember(meditation) { prayerParagraphs(meditation) }
    val meditationGroups = remember(meditationParagraphs) { candleGroups(meditationParagraphs) }
    val paragraphGroups = remember(paragraphs) { candleGroups(paragraphs) }
    // Candlelight is drawn in another composition: what changes within the day reaches its parts only as state.
    val prayedNow by rememberUpdatedState(prayed)
    val speakingNow by rememberUpdatedState(speaking)
    CandlelightPrayer(candle, currentLanguage, CandlelightPage(
        key = "${novena.id}/${dayData.dayNumber}",
        artAsset = rememberFirstAsset(novenaArt(novena), ArtLily),
        place = fullDayLabel,
        kicker = novena.title.get(currentLanguage).takeIf { theme != null },
        title = theme ?: novena.title.get(currentLanguage),
        byParagraph = true,
        parts = meditationGroups.map { group -> CandlePart("meditation_${group.first}") { PrayerReadingText(meditationParagraphs.slice(group).joinToString("\n\n"), highlighted = false) } } +
            listOfNotNull(guidance.takeIf { it.isNotBlank() }?.let { text -> CandlePart("guidance") {
                val ink = LocalAppDesign.current.palette
                Column {
                    Text(currentLanguage.pick("Tu intención", "Your intention", "Sua intenção"), style = styles.footnote, color = ink.accent)
                    Text(text, style = styles.callout, color = ink.textPrimary)
                }
            } }) +
            paragraphGroups.map { group -> CandlePart("prayer_${group.first}") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) { group.forEach { i ->
                    segmentHeading(i)
                    PrayerReadingText(paragraphs[i], highlighted = false, literalResponseSigla = i in writtenResponseParagraphs,
                        sectionHeading = i in writtenHeadingParagraphs, literalRefrainRanges = writtenRefrainRanges[i].orEmpty())
                    paragraphCounter(i)
                    rosaryAction(i)
                } }
            } },
        listening = speaking,
        onListen = listenAction,
        onText = { showReading = true },
        ending = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (continueChaplet != null) AppSecondaryCapsule(
                    label = currentLanguage.pick("Continuar con la Coronilla", "Continue with the Chaplet", "Continuar com o Terço"),
                    onClick = { if (speakingNow) onStop(); continueChaplet() }, fillWidth = true, tag = "candlelight_continue_chaplet"
                )
                if (prayedNow) Text(currentLanguage.pick("Día ${dayData.dayNumber} rezado", "Day ${dayData.dayNumber} prayed", "Dia ${dayData.dayNumber} rezado"),
                    style = styles.headline, color = LocalAppDesign.current.palette.textPrimary)
                else AppPrimaryCapsule(
                    label = currentLanguage.pick("Completar día ${dayData.dayNumber}", "Complete day ${dayData.dayNumber}", "Completar dia ${dayData.dayNumber}"),
                    onClick = { onToggleDay(dayData.dayNumber) }, icon = Icons.Filled.Check,
                    modifier = Modifier.fillMaxWidth(), tag = "candlelight_complete_day"
                )
            }
        }
    ))
    if (showReading) CandlelightTheme(candle) {
        PrayerReadingSheet(currentLanguage, onCandlelight = if (candle.open) null else candle::enter) { showReading = false }
    }
}

/** Sharing preserves the historical body; any editorial note follows it as a footnote. */
internal fun novenaSharedPrayerText(prayer: String, label: String, note: String, source: String?): String {
    if (note.isBlank()) return prayer
    return listOfNotNull(prayer, "$label\n\n$note", source).joinToString("\n\n")
}

/** Every day of the novena as a numbered circle; scrolls for 30–275-day novenas. */
@Composable
private fun DayStrip(
    days: List<Int>,
    activeDay: Int,
    prayed: Set<Int>,
    onSelect: (Int) -> Unit,
    currentLanguage: AppLanguage,
    quietSelection: Boolean = false
) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    val state = rememberLazyListState()
    LaunchedEffect(activeDay) {
        val index = days.indexOf(activeDay).coerceAtLeast(0)
        state.animateScrollToItem((index - 3).coerceAtLeast(0))
    }
    LazyRow(
        state = state,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("novena_day_strip"),
        contentPadding = PaddingValues(horizontal = design.spacing.gutter),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        items(days, key = { it }) { day ->
            val active = day == activeDay
            val done = day in prayed
            Box(
                Modifier
                    .size(44.dp)
                    .lumenPress({ onSelect(day) }, 0.9f)
                    .semantics {
                        contentDescription = dayTitle(currentLanguage, day)
                        selected = active
                        stateDescription = if (done) currentLanguage.pick("Rezado", "Prayed", "Rezado")
                        else currentLanguage.pick("Pendiente", "Pending", "Pendente")
                    }
                    .testTag("novena_day_pill_$day"),
                contentAlignment = Alignment.Center
            ) {
                val circle = Modifier.size(38.dp)
                Box(
                    when {
                        active -> circle.background(if (quietSelection) p.brand else p.action, CircleShape)
                        done -> circle.background(p.success, CircleShape)
                        else -> circle.lumenGlass(CircleShape, lifted = false)
                    },
                    contentAlignment = Alignment.Center
                ) {
                    if (done && !active) Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(17.dp))
                    else Text("$day", style = styles.subhead, color = if (active) {
                        if (quietSelection) p.onBrand else p.onAction
                    } else p.textPrimary)
                }
            }
        }
    }
}

// ========================================================== shared pieces

private val officialCatechismUrlLine =
    Regex("""^\s*(https://www\.vatican\.va/archive/(?:catechism_sp|ENG0015|cathechism_po)/\S+)\s*$""")

/** Removes lines that hold only an official Catechism URL and pairs each with the reference line above it. */
internal fun catechismReferenceLinks(text: String): Pair<String, List<Pair<String, String>>> {
    if (!text.contains("https://www.vatican.va/archive/")) return text to emptyList()
    val kept = mutableListOf<String>()
    val links = mutableListOf<Pair<String, String>>()
    text.split('\n').forEach { line ->
        val url = officialCatechismUrlLine.matchEntire(line)?.groupValues?.get(1)
        val label = kept.lastOrNull()?.trim().orEmpty()
        if (url != null && com.example.data.repository.CatechismWebPolicy.isOfficial(url) && label.isNotEmpty()) {
            links += label to url
        } else kept += line
    }
    return kept.joinToString("\n") to links
}

/** Text for narration: the official URL lines are not read aloud. */
internal fun withoutCatechismUrls(text: String): String = catechismReferenceLinks(text).first

/** Prayer text in the reader font; a soft glass wash while it is being read aloud. */
@Composable
internal fun PrayerReadingText(text: String, highlighted: Boolean, modifier: Modifier = Modifier, measured: Boolean = false, readingMeasure: Dp? = null, literalResponseSigla: Boolean = false, sectionHeading: Boolean = false, literalRefrainRanges: List<IntRange> = emptyList()) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    val wash by animateColorAsState(if (highlighted) {
        if (measured) p.sunken else p.glassStrong
    } else Color.Transparent, tween(300), label = "wash")
    // A line that is only an official Catechism URL is not shown or read aloud: the reference
    // line just above it ("CEC 2697") becomes the link. No links from devotional prose.
    val catechismLinks = remember(text) { catechismReferenceLinks(text) }
    val sigilStyle = if (measured) rubricSigil() else prayerQuietSigil()
    val reading = if (literalResponseSigla) withLiteralResponseSigla(catechismLinks.first, sigilStyle)
        else withLiturgicalSigla(catechismLinks.first, sigilStyle)
    val linkStyle = TextLinkStyles(
        style = SpanStyle(color = p.textSecondary, textDecoration = TextDecoration.Underline),
        focusedStyle = SpanStyle(color = p.textPrimary, textDecoration = TextDecoration.Underline),
        pressedStyle = SpanStyle(color = p.textPrimary, textDecoration = TextDecoration.Underline)
    )
    val linkedReading = buildAnnotatedString {
        append(reading)
        // Reviewed offsets apply only to the exact literal text, never to transformed text.
        if (reading.text == text && literalRefrainRanges.all { !it.isEmpty() && it.first >= 0 && it.last < text.length }) {
            literalRefrainRanges.forEach { range ->
                addStyle(SpanStyle(fontWeight = FontWeight.SemiBold), range.first, range.last + 1)
            }
        }
        var from = 0
        catechismLinks.second.forEach { (label, url) ->
            val at = reading.text.indexOf(label, from)
            if (at >= 0) {
                addLink(LinkAnnotation.Url(url, linkStyle), at, at + label.length)
                from = at + label.length
            }
        }
    }
    Text(
        text = linkedReading,
        style = if (sectionHeading) styles.reading.copy(fontWeight = FontWeight.SemiBold) else styles.reading,
        color = p.textPrimary,
        modifier = modifier
            .then(if (sectionHeading) Modifier.semantics { heading() } else Modifier)
            .then(if (measured) Modifier.widthIn(max = readingMeasure ?: appReadingMeasure()) else Modifier)
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(wash)
            .then(if (!measured) Modifier.widthIn(max = design.spacing.readingMaxWidth) else Modifier)
    )
}

/** Paragraphs separated by blank lines, in the reader font. */
@Composable
internal fun PrayerReadingParagraphs(text: String, measured: Boolean = false, readingMeasure: Dp? = null) {
    val paragraphs = text.split(Regex("\\n\\s*\\n")).map { it.trim() }.filter { it.isNotEmpty() }
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        paragraphs.forEach { PrayerReadingText(it, highlighted = false, measured = measured, readingMeasure = readingMeasure) }
    }
}

/** The calm sigla style for Lumen pages: secondary ink, semibold. */
@Composable
internal fun prayerQuietSigil(): SpanStyle = SpanStyle(
    color = LocalAppDesign.current.palette.textSecondary,
    fontWeight = FontWeight.SemiBold
)

/** The shared "Aa" sheet, fed with the current preferences. */
@Composable
internal fun PrayerReadingSheet(currentLanguage: AppLanguage, onCandlelight: (() -> Unit)? = null, onDismiss: () -> Unit) {
    val store = LocalPreferencesStore.current
    val prefs by remember(store) { store?.preferences ?: flowOf(null) }.collectAsState(initial = null as UserPreferences?)
    AppReadingSettingsSheet(
        currentScale = prefs?.fontSizeScale ?: 1f,
        currentFontId = prefs?.fontFamilyChoice ?: "",
        onDismiss = onDismiss,
        labels = ReadingSheetLabels(
            title = currentLanguage.pick("Texto", "Text", "Texto"),
            size = currentLanguage.pick("Tamaño", "Size", "Tamanho"),
            font = currentLanguage.pick("Tipografía", "Typeface", "Tipografia"),
            defaultFont = currentLanguage.pick("Predeterminada", "Default", "Padrão")
        ),
        lead = onCandlelight?.let { open -> {
            com.example.ui.design.AppListGroup {
                com.example.ui.design.AppListRow(candlelightLabel(currentLanguage), leadingIcon = Icons.Outlined.LocalFireDepartment,
                    onClick = { onDismiss(); open() }, modifier = Modifier.testTag("reading_candlelight"))
            }
        } }
    )
}

/** Shares plain text through the system share sheet. */
internal fun sharePrayerText(context: Context, subject: String, text: String) {
    runCatching {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, "$subject\n\n$text")
        }
        context.startActivity(Intent.createChooser(send, subject).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}

/** Strips the typed sigla for one-line excerpts. */
private fun plainPrayerText(text: String): String =
    text.replace(SiglaPattern, "").replace(Regex("\\s+"), " ").trim()

/** ℣ — the versicle, as the liturgical books print it. */
internal const val VersicleSign = "℣"

/** ℟ — the response. */
internal const val ResponseSign = "℟"

/** The typed-out sigla ("V/." and "R/.") the bundled texts carry. */
internal val SiglaPattern = Regex("""(?<!\p{L})([VR])/\.""")

/** The sigla's rubric: the identity's accent (used by the Bible's lessons). */
@Composable
internal fun rubricSigil(): SpanStyle = SpanStyle(
    color = LocalAppDesign.current.palette.accent,
    fontWeight = FontWeight.SemiBold
)

/**
 * The text with each typed-out "V/." and "R/." set as ℣ and ℟ in [rubric], at
 * render time, so the bundled data and the text-to-speech feed stay as they are.
 */
internal fun withLiturgicalSigla(text: String, rubric: SpanStyle): AnnotatedString =
    buildAnnotatedString {
        var last = 0
        SiglaPattern.findAll(text).forEach { match ->
            append(text.substring(last, match.range.first))
            withStyle(rubric) {
                append(if (match.groupValues[1] == "V") VersicleSign else ResponseSign)
            }
            last = match.range.last + 1
        }
        append(text.substring(last))
    }

/** Emphasize reviewed written roles without replacing a single character. */
internal fun withLiteralResponseSigla(text: String, style: SpanStyle): AnnotatedString = buildAnnotatedString {
    append(text)
    Regex("(?m)^[ \\t]*([VR](?:\\.|/))(?=\\s|$)").findAll(text).forEach { match ->
        val range = match.groups[1]!!.range
        addStyle(style, range.first, range.last + 1)
    }
}

private fun AppLanguage.pick(es: String, en: String, pt: String): String = when (this) {
    AppLanguage.ES -> es
    AppLanguage.EN -> en
    AppLanguage.PT -> pt
}

// ------------------------------------------------------- novena progress

/*
 * `NovenaProgressEntity.currentDay` is a bitmask of the days prayed: bit
 * (n - 1) set means day n is done, for days 1..31. Days beyond 31 (the 54-
 * to 275-day novenas) live in [NovenaExtraDaysStore], a parallel store, so
 * no schema change is needed and no existing progress is touched.
 */
internal fun encodeNovenaDays(days: Set<Int>): Int =
    days.filter { it in 1..31 }.fold(0) { mask, day -> mask or (1 shl (day - 1)) }

internal fun decodeNovenaDays(mask: Int): Set<Int> =
    (1..31).filterTo(mutableSetOf()) { mask and (1 shl (it - 1)) != 0 }

/**
 * Days prayed per novena. Once the legacy import has run (the snapshot carries its marker row) the day table is the
 * only source; before that, the old bitmask and the long-novena preferences are read.
 */
internal fun novenaDaysPrayed(
    persisted: List<NovenaProgressEntity>,
    snapshot: List<com.example.data.local.NovenaDaySnapshotRow>,
    legacyExtras: Map<String, Set<Int>>
): Map<String, Set<Int>> =
    if (snapshot.isNotEmpty()) snapshot.filter { it.novenaId != null && it.dayNumber != null }
        .groupBy { it.novenaId!! }.mapValues { (_, days) -> days.map { it.dayNumber!! }.toSet() }
    else {
        val first = persisted.associate { it.novenaId to decodeNovenaDays(it.currentDay) }
        (first.keys + legacyExtras.keys).associateWith { first[it].orEmpty() + legacyExtras[it].orEmpty() }
    }

/** Days > 31 of long novenas, keyed by novena id ("32,33,40"). */
internal class NovenaExtraDaysStore(context: Context) {
    private val prefs = context.getSharedPreferences("novena_extra_days", Context.MODE_PRIVATE)

    fun all(): Map<String, Set<Int>> = prefs.all.mapNotNull { (key, value) ->
        val days = (value as? String).orEmpty().split(',').mapNotNull { it.trim().toIntOrNull() }.toSet()
        if (days.isEmpty()) null else key to days
    }.toMap()

    fun put(novenaId: String, days: Set<Int>) {
        val extra = days.filter { it > 31 }.sorted()
        prefs.edit().apply {
            if (extra.isEmpty()) remove(novenaId) else putString(novenaId, extra.joinToString(","))
        }.apply()
    }
}

private fun isNovenaFinished(novena: Novena, prayed: Set<Int>): Boolean =
    novena.dayNumbers().isNotEmpty() && novena.dayNumbers().all { it in prayed }

/** The first day not yet prayed, or the first day once the novena is finished. */
private fun nextNovenaDay(novena: Novena, prayed: Set<Int>): Int =
    novena.dayNumbers().firstOrNull { it !in prayed } ?: novena.dayNumbers().firstOrNull()
        ?: 1

private fun novenaDayOf(language: AppLanguage, day: Int, of: Int): String = language.pick(
    "Día $day de $of",
    "Day $day of $of",
    "Dia $day de $of"
)


@Composable
private fun NovenaBodyContent(
    repository: CatholicDataRepository,
    id: String,
    language: AppLanguage,
    content: @Composable (Novena) -> Unit
) {
    var attempt by remember(id) { mutableIntStateOf(0) }
    val loaded by androidx.compose.runtime.key(id, attempt) {
        produceState<Result<Novena>?>(null) {
            value = try { Result.success(repository.loadNovena(id)) }
                catch (cancelled: kotlinx.coroutines.CancellationException) { throw cancelled }
                catch (error: Exception) { Result.failure(error) }
        }
    }
    val result = loaded
    if (result?.isSuccess == true) Column(Modifier.fillMaxSize()) {
        SaveFailureNotice("novena:$id",language)
        Box(Modifier.weight(1f)) { content(result.getOrThrow()) }
    }
    else Column(Modifier.fillMaxWidth().padding(24.dp)) {
        AppEmptyState(if (result == null) language.pick("Cargando oración…", "Loading prayer…", "Carregando oração…")
            else language.pick("No se pudo abrir la oración", "Could not open prayer", "Não foi possível abrir a oração"))
        if (result != null) AppSecondaryCapsule(language.pick("Reintentar", "Retry", "Tentar novamente"), { attempt++ })
    }
}

@Composable
internal fun PromiseCard(promise: NovenaPromise, language: AppLanguage) {
    val styles = LocalAppTextStyles.current
    val p = LocalAppDesign.current.palette
    @Composable fun Labelled(label: String, value: String) {
        if (value.isNotBlank()) Column(Modifier.fillMaxWidth().padding(top = 10.dp)) {
            Text(label, style = styles.footnote, color = p.textSecondary)
            Text(value, style = styles.callout, color = p.textPrimary)
        }
    }
    AppCard(Modifier.fillMaxWidth()) {
        val kindLabel = when (promise.kind) {
            PromiseKind.SOURCED -> language.pick("Promesa con fuente", "Sourced promise", "Promessa com fonte")
            PromiseKind.ECCLESIAL_GRANT -> language.pick("Concesión de la Iglesia", "Church grant", "Concessão da Igreja")
            PromiseKind.TRADITIONAL -> language.pick("Tradición popular", "Popular tradition", "Tradição popular")
            PromiseKind.NONE -> language.pick("Sin promesa asociada", "No associated promise", "Sem promessa associada")
        }
        Text(kindLabel, style = styles.footnote, color = p.accent, modifier = Modifier.testTag("novena_promise_kind"))
        if (promise.kind == PromiseKind.NONE) {
            Text(
                language.pick(
                    "Esta novena no tiene una promesa atribuida: se reza con confianza, sin esperar resultados automáticos.",
                    "This novena has no attributed promise: pray it with trust, not expecting automatic results.",
                    "Esta novena não tem promessa atribuída: reze-a com confiança, sem esperar resultados automáticos."
                ),
                style = styles.callout, color = p.textPrimary, modifier = Modifier.padding(top = 8.dp)
            )
        } else {
            Text(promise.text.get(language), style = styles.callout, color = p.textPrimary, modifier = Modifier.padding(top = 8.dp))
            Labelled(language.pick("Atribución", "Attribution", "Atribuição"), promise.attribution.get(language))
            Labelled(language.pick("Fuente", "Source", "Fonte"), promise.source.get(language))
            Labelled(language.pick("Condiciones", "Conditions", "Condições"), promise.conditions.get(language))
        }
    }
}

/** Instructions, history, approval and promise of a prayer; blank fields are skipped. */
@Composable
private fun PrayerDetailsSections(details: PrayerDetails, language: AppLanguage) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    val gutter = Modifier.padding(horizontal = design.spacing.gutter)
    val instructions = details.instructions.get(language)
    val history = details.history.get(language)
    val approval = details.approval.get(language)
    val source = details.source.get(language)
    val note = details.textNote.get(language)
    Column(Modifier.fillMaxWidth()) {
        if (instructions.isNotBlank()) Column(Modifier.fillMaxWidth().testTag("prayer_instructions")) {
            AppSectionHeader(language.pick("Cómo rezarla", "How to pray it", "Como rezá-la"))
            Column(gutter) { PrayerReadingParagraphs(instructions) }
        }
        if (history.isNotBlank()) Column(Modifier.fillMaxWidth().testTag("prayer_history")) {
            AppSectionHeader(language.pick("Historia", "History", "História"))
            Column(gutter) {
                PrayerReadingParagraphs(history)
                if (source.isNotBlank()) Text(source, style = styles.footnote, color = p.textSecondary, modifier = Modifier.padding(top = 12.dp))
                if (note.isNotBlank()) Text(note, style = styles.footnote, color = p.textSecondary, modifier = Modifier.padding(top = 4.dp))
                if (details.prayerId == "nicene_creed" && language == AppLanguage.EN) {
                    val uriHandler = LocalUriHandler.current
                    AppSecondaryCapsule(
                        label = "Roman Missal text (USCCB)",
                        onClick = { uriHandler.openUri("https://www.usccb.org/beliefs-and-teachings/what-we-believe") },
                        modifier = Modifier.padding(top = 12.dp),
                        icon = Icons.AutoMirrored.Outlined.OpenInNew,
                        tag = "nicene_creed_missal"
                    )
                }
                if (details.prayerId == "immaculate_conception_supplication") {
                    val uriHandler = LocalUriHandler.current
                    var browserFailed by rememberSaveable { mutableStateOf(false) }
                    AppSecondaryCapsule(
                        label = language.pick("Texto completo en italiano (vatican.va)", "Full text in Italian (vatican.va)", "Texto completo em italiano (vatican.va)"),
                        onClick = {
                            browserFailed = runCatching {
                                uriHandler.openUri("https://www.vatican.va/content/pius-xii/it/prayers/documents/hf_p-xii_19531121_prayer-immacolata.html")
                            }.isFailure
                        },
                        modifier = Modifier.padding(top = 12.dp),
                        icon = Icons.AutoMirrored.Outlined.OpenInNew,
                        fillWidth = true,
                        tag = "prayer_full_text_vatican"
                    )
                    Text(language.pick("Original italiano: © Dicastero per la Comunicazione – Libreria Editrice Vaticana", "Italian original: © Dicastero per la Comunicazione – Libreria Editrice Vaticana", "Original italiano: © Dicastero per la Comunicazione – Libreria Editrice Vaticana"), style = styles.footnote, color = p.textSecondary, modifier = Modifier.padding(top = 4.dp))
                    if (browserFailed) Text(
                        language.pick(
                            "No se pudo abrir el navegador. Comprueba si tienes uno disponible.",
                            "The browser could not open. Check that one is available.",
                            "Não foi possível abrir o navegador. Confira se há um disponível."
                        ),
                        style = styles.footnote, color = p.textSecondary,
                        modifier = Modifier.padding(top = 4.dp).semantics { liveRegion = LiveRegionMode.Polite }
                    )
                }
            }
        }
        if (approval.isNotBlank()) Column(Modifier.fillMaxWidth().testTag("prayer_approval")) {
            AppSectionHeader(language.pick("Aprobación", "Approval", "Aprovação"))
            Column(gutter) { PrayerReadingParagraphs(approval) }
        }
        details.promise?.let { promise ->
            Column(Modifier.fillMaxWidth().testTag("prayer_promise")) {
                AppSectionHeader(language.pick("Promesa", "Promise", "Promessa"))
                Column(gutter) { PromiseCard(promise, language) }
            }
        }
    }
}
