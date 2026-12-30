package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.LazyListScope
import com.example.ui.design.appIsLandscapePhone
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.outlined.Church
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import com.example.data.liturgy.CalendarRules
import com.example.data.notices.FridayPenance
import com.example.data.notices.NoticeContext
import com.example.data.notices.todayObservances
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.fidelity.FidelityStore
import com.example.data.liturgy.LiturgicalCalendar
import com.example.data.local.SanctaFidesDao
import com.example.data.local.SinOvercomeLogEntity
import com.example.data.models.ApologeticsQuestion
import com.example.data.models.AppLanguage
import com.example.data.models.isOmitted
import com.example.data.models.DailyMassReading
import com.example.data.models.LiturgicalCalendarDay
import com.example.data.models.SaintOfTheDay
import com.example.data.models.VerseOfTheDay
import com.example.data.prefs.ReadingPosition
import com.example.data.repository.BibleData
import com.example.data.repository.BibleEditionCatalog
import com.example.data.repository.ReadingPlanLinks
import com.example.data.repository.PilgrimageAndHabitsData
import com.example.data.repository.OnboardingSuggestion
import com.example.data.temptation.TemptationStore
import com.example.data.verse.DailyVerseRotation
import com.example.ui.components.ContentLoadNotice
import com.example.ui.components.TextFormat
import com.example.ui.design.AppCard
import com.example.ui.design.AppChevron
import com.example.ui.design.AppDivider
import com.example.ui.AppDestination
import com.example.ui.design.AppEdgeToEdge
import com.example.ui.design.AppIconSlot
import com.example.ui.design.AppIcons
import com.example.ui.design.AppGlassIconButton
import com.example.ui.design.AppGlassSurface
import com.example.ui.design.AppHeroHeader
import com.example.ui.design.AppHeroImage
import com.example.ui.design.AppListGroup
import com.example.ui.design.AppListRow
import com.example.ui.design.AppPrimaryCapsule
import com.example.ui.design.AppProgressRing
import com.example.ui.design.AppRoundPlayButton
import com.example.ui.design.AppSeasonCard
import com.example.ui.design.AppSecondaryCapsule
import com.example.ui.design.AppSectionHeader
import com.example.ui.design.DevotionalGlyphs
import com.example.ui.design.lumenLiturgicalColor
import com.example.ui.design.rememberFirstAsset
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppFontScale
import com.example.ui.theme.LocalAppTextStyles
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** Space before a section header; the header adds 10dp more, so sections sit 32dp apart. */
private val SectionLead = 22.dp

/** Gap between sibling cards in one cluster. */
private val ClusterGap = 12.dp
/** Each item carries its own gutter, so two columns would sit 2 gutters apart; pull them to ~16 dp. */
private val HomeColumnOverlap = (-16).dp

/**
 * The app's front door (Hoy): a misted sacred-art hero with the date and
 * "Hoy", the liturgical day riding over its fade, the Mass of the day built
 * around the Word (Gospel in reading type, one primary action), the verse, the
 * prayer of the hour, today's fidelity, the saint, the question and the
 * gateways to the rest of the app.
 */
@Composable
fun HomeScreen(
    dailyReading: DailyMassReading,
    verseOfTheDay: VerseOfTheDay,
    saintOfTheDay: SaintOfTheDay,
    currentLanguage: AppLanguage,
    /** Saints of the world kept today; listed under the saint of the day, which stays the General Roman Calendar's. */
    alsoToday: List<com.example.data.models.WorldSaint> = emptyList(),
    /** Opens a saint's page in Santos. */
    onOpenSaint: (String) -> Unit = {},
    onOpenLanguageSelector: () -> Unit,
    onNavigateToBible: () -> Unit,
    onNavigateToMissal: () -> Unit = onNavigateToBible,
    onNavigateToRosary: () -> Unit,
    onNavigateToPrayers: () -> Unit,
    /** Opens the season's Marian prayer (Angelus, or Regina Caeli in Eastertide) in the prayer reader. */
    onNavigateToAngelus: () -> Unit = onNavigateToPrayers,
    /** The «O» antiphon of the day, December 17 to 23; null the rest of the year. */
    adventAntiphon: com.example.data.liturgy.AdventAntiphon? = null,
    /** Opens the seven antiphons in the prayer reader. */
    onOpenAdventAntiphons: () -> Unit = onNavigateToPrayers,
    onOpenMartyrology: () -> Unit = {},
    /** Opens Orar › Mañana on the morning ritual. */
    onNavigateToMorningPrayers: () -> Unit = {},
    onNavigateToChaplet: () -> Unit = {},
    /** Resumes the chaplet of «Otras coronillas» that was in progress. */
    onNavigateToOtherChaplet: () -> Unit = {},
    /** Opens Orar › Noche on the traditional night ritual. */
    onNavigateToNightPrayers: () -> Unit = {},
    onNavigateToDoctrine: () -> Unit,
    onNavigateToSpiritualLife: () -> Unit,
    onNavigateToQuiz: () -> Unit = onNavigateToSpiritualLife,
    onNavigateToPilgrimage: () -> Unit = {},
    onNavigateToHabits: () -> Unit = {},
    onOpenTemptations: () -> Unit = onNavigateToHabits,
    /** Receives the canonical daily rotation target, never the localized display citation. */
    onOpenDailyVerse: (String, Int, Int) -> Unit = { _, _, _ -> onNavigateToBible() },
    /** Supplied with the same date as [verseOfTheDay] by MainApp. */
    dailyVerseCanonicalReference: String? = null,
    onNavigateToMore: () -> Unit = {},
    onOpenAppearance: () -> Unit = {},
    onOpenFontPicker: () -> Unit = {},
    // Pregunta del día data + entry point: "Leer respuesta" opens the Questions
    // tab at the SPECIFIC question's answer (DoctrineAndHistoryScreen
    // initialQuestionIndex). The card renders only when the list is non-empty.
    catholicQuestions: List<ApologeticsQuestion> = emptyList(),
    onOpenQuestions: (Int) -> Unit = {},
    // Nullable so previews/screenshot callers that pass no database keep
    // compiling; the fidelity card is the only thing gated on it.
    dao: SanctaFidesDao? = null,
    fridayPenance: FridayPenance = FridayPenance.OFF,
    obligationDays: Set<String> = emptySet(),
    obligationFollowTransfer: Boolean = false,
    liturgicalDay: LiturgicalCalendarDay = PilgrimageAndHabitsData.upcomingLiturgicalDays.first(),
    onOpenReminders: () -> Unit = {},
    /** The magnifier in the header: opens the global search. */
    onOpenSearch: () -> Unit = {},
    onNavigateToChurches: () -> Unit = onNavigateToDoctrine,
    ttsManager: com.example.data.audio.LiturgicalTtsManager? = null,
    /** "Santuarios" tile; defaults to the calendar destination (MainApp opens the shrines tab). */
    onNavigateToShrines: () -> Unit = onNavigateToPilgrimage,
    onOpenBeginner: () -> Unit = {},
    /**
     * «Para ti hoy»: opens a welcome suggestion, which keeps its id and target until the destination is resolved
     * (never one that points at [AppDestination.HOME]; Home handles that itself).
     */
    onOpenSuggestion: (OnboardingSuggestion) -> Unit = {},
    modifier: Modifier = Modifier,
    onOpenCatechismParagraph: ((Int) -> Unit)? = null,
    calendarRules: CalendarRules = CalendarRules()
) {
    val context = LocalContext.current
    val design = LocalAppDesign.current
    val palette = design.palette
    val styles = LocalAppTextStyles.current
    val now = rememberLifecycleClock()
    val journeyStore = remember { BeginnerJourneyStore(context) }
    // The stored welcome choice, live: a change in Settings or in the welcome reaches this screen at once.
    val journey by rememberJourney()
    val welcomed = journey.welcomed
    var showWelcome by rememberSaveable { mutableStateOf(false) }
    if (showWelcome) WelcomeChoices(currentLanguage, onChooseLanguage = onOpenLanguageSelector) { showWelcome = false }
    val onboardingProfiles = rememberOnboardingProfiles()
    val forYouAll = remember(onboardingProfiles, journey) {
        if (journey.welcomed) forYouItems(onboardingProfiles?.firstOrNull { it.index == journey.profile }, journey.minutes) else emptyList()
    }
    val forYouHome = remember(forYouAll) { forYouOnHome(forYouAll) }
    var showForYou by rememberSaveable { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val homeScope = rememberCoroutineScope()
    // A pointer to Home itself (for a returning reader) simply brings the top of the screen back.
    val openSuggestion: (ForYouItem) -> Unit = { item ->
        if (item.destination == AppDestination.HOME) homeScope.launch { listState.scrollToItem(0) } else onOpenSuggestion(item.suggestion)
    }
    if (showForYou) ForYouSheet(currentLanguage, forYouAll, onOpen = { showForYou = false; openSuggestion(it) }, onDismiss = { showForYou = false })

    fun strings(es: String, en: String, pt: String) = when (currentLanguage) {
        AppLanguage.ES -> es
        AppLanguage.EN -> en
        AppLanguage.PT -> pt
    }

    var showMoreToday by rememberSaveable { mutableStateOf(false) }
    val gospelRef = scriptureRef(dailyReading.gospelRef, currentLanguage)

    // Pregunta del día: deterministic by date, so every reader sees the same
    // question on the same day; its index deep-links to THIS answer.
    val dayOfYear = now.dayOfYear
    val dailyQuestionIndex = remember(catholicQuestions, dayOfYear) {
        if (catholicQuestions.isEmpty()) -1 else dayOfYear % catholicQuestions.size
    }
    val dailyQuestion = remember(catholicQuestions, dailyQuestionIndex) {
        if (dailyQuestionIndex < 0) null else catholicQuestions[dailyQuestionIndex]
    }
    val dailyAnswerFirstLine = remember(dailyQuestion, currentLanguage) {
        dailyQuestion?.answer?.get(currentLanguage)?.let { firstLineOf(it) }?.takeIf { it.isNotBlank() }
    }
    val shareDailyQuestion: () -> Unit = {
        val q = dailyQuestion
        if (q != null && dailyAnswerFirstLine != null) {
            val text = "${q.question.get(currentLanguage)}\n\n$dailyAnswerFirstLine\n\nCatholic Hermes"
            runCatching {
                context.startActivity(
                    Intent.createChooser(
                        Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, text)
                        },
                        null
                    )
                )
            }
        }
        Unit
    }

    // Display and reader use the same bundled edition. An online replacement
    // could silently change translations between the card and its deep link.
    val verseToday = now.toLocalDate()
    val verseReferenceId = remember(verseToday, dailyVerseCanonicalReference) {
        dailyVerseCanonicalReference ?: DailyVerseRotation.referenceFor(verseToday)
    }
    val dailyVerseTarget = remember(verseReferenceId, currentLanguage) {
        ReadingPlanLinks.bibleTarget(verseReferenceId, BibleEditionCatalog.initialDefault(currentLanguage))
    }
    val openDailyVerse: () -> Unit = {
        dailyVerseTarget?.let { onOpenDailyVerse(it.bookId, it.chapter, it.verse ?: 1) }
    }

    // «Oración del momento»: the hour (and whether the morning ritual was opened today) decides which
    // prayer is now and which is next; the lifecycle clock recomputes it each minute.
    val ritualVersion by MorningRitualLog.version
    val todayDate = now.toLocalDate()
    val morningRitualOpened = remember(todayDate, ritualVersion) { MorningRitualLog.openedOn(context, todayDate) }
    val prayerMoment = homePrayerMoment(now.hour, morningRitualOpened)
    val prayerDate = remember(todayDate) { com.example.data.liturgy.CalendarDate(now.year, now.monthValue, now.dayOfMonth) }

    val is24Hour = com.example.ui.components.rememberClock24Hour()
    @Composable
    fun DailyPrayerRow(slot: HomePrayerSlot, caption: String, testTag: String, pendingToday: Boolean = false) {
        val icon = when (slot) {
            HomePrayerSlot.MORNING_RITUAL -> Icons.Outlined.LightMode
            HomePrayerSlot.ANGELUS_MORNING, HomePrayerSlot.ANGELUS_NOON, HomePrayerSlot.ANGELUS_EVENING -> DevotionalGlyphs.sunriseOutlined
            HomePrayerSlot.CHAPLET -> DevotionalGlyphs.rosaryOutlined
            HomePrayerSlot.NIGHT_RITUAL -> Icons.Outlined.NightsStay
        }
        val onClick = when (slot) {
            HomePrayerSlot.MORNING_RITUAL -> onNavigateToMorningPrayers
            HomePrayerSlot.ANGELUS_MORNING, HomePrayerSlot.ANGELUS_NOON, HomePrayerSlot.ANGELUS_EVENING -> onNavigateToAngelus
            HomePrayerSlot.CHAPLET -> onNavigateToChaplet
            HomePrayerSlot.NIGHT_RITUAL -> onNavigateToNightPrayers
        }
        AppListRow(
            title = homePrayerTitle(slot, prayerDate, currentLanguage),
            // The morning ritual still due after the 06:00 Angelus shows no (past) hour.
            subtitle = if (pendingToday) strings("Pendiente hoy", "Still today", "Pendente hoje")
            else "$caption · ${TextFormat.clock(slot.clockHour, 0, currentLanguage, is24Hour)}",
            leadingIcon = icon,
            onClick = onClick,
            modifier = Modifier.testTag(testTag)
        )
    }

    val insets = AppEdgeToEdge()
    val heroAsset = rememberFirstAsset("heroes/lumen/home.jpg", "heroes/church_window_light.jpg", "heroes/cathedral_dome.jpg")
    val saintAsset = rememberFirstAsset("heroes/church_window_light.jpg", "heroes/cathedral_dome.jpg")
    val ttsPlaying by (ttsManager?.isPlaying ?: kotlinx.coroutines.flow.MutableStateFlow(false)).collectAsState()
    // Leaving Home ends the Gospel it started (and its notification).
    val dateEyebrow = remember(currentLanguage, now.toLocalDate()) {
        val locale = when (currentLanguage) {
            AppLanguage.ES -> Locale("es", "ES")
            AppLanguage.EN -> Locale.US
            AppLanguage.PT -> Locale("pt", "BR")
        }
        val pattern = when (currentLanguage) {
            AppLanguage.EN -> "EEEE, MMMM d"
            else -> "EEEE, d 'de' MMMM"
        }
        SimpleDateFormat(pattern, locale).format(Date.from(now.toInstant())).replaceFirstChar { it.titlecase(locale) }
    }
    val gutter = design.spacing.gutter

    // C03: a penance line opens what it means for the Latin Church (cc. 1246–1253), without asking anything.
    var showDiscipline by rememberSaveable { mutableStateOf(false) }
    if (showDiscipline) ChurchDisciplineSheet(currentLanguage) { showDiscipline = false }
    val observances = remember(prayerDate, calendarRules, obligationDays, obligationFollowTransfer, fridayPenance, currentLanguage) {
        todayObservances(
            prayerDate,
            NoticeContext(rules = calendarRules, obligationDays = obligationDays,
                obligationFollowTransfer = obligationFollowTransfer, fridayPenance = fridayPenance),
            currentLanguage
        )
    }

    val homeLandscape = appIsLandscapePhone() && design.isCatholic1
    val SeasonCard: @Composable () -> Unit = {
        val seasonName = liturgicalDay.seasonName.get(currentLanguage)
            val celebration = liturgicalDay.celebrationTitle.get(currentLanguage).trim()
            val rankText = liturgicalDay.rank.get(currentLanguage).trim()
            val ferial = rankText.equals("Feria", true) || rankText.equals("Weekday", true) ||
                rankText.equals("Féria", true) || rankText.equals("Domingo", true) || rankText.equals("Sunday", true)
            val weekLabel = liturgicalWeek(celebration, currentLanguage)
            val detail = (if (ferial && weekLabel != null) weekLabel else celebration).trim().ifBlank { seasonName }
            AppSeasonCard(
                season = seasonName,
                detail = detail,
                seasonColor = lumenLiturgicalColor(seasonName, liturgicalDay.liturgicalColorHex),
                onClick = onNavigateToPilgrimage,
                tag = "liturgical_calendar_widget",
                modifier = Modifier.padding(horizontal = gutter)
            )
    }
    val homeHero: LazyListScope.() -> Unit = {
        // Hero: misted art from the top of the display; the season card rides
        // 24dp up over its fade.
        item {
            AppHeroHeader(
                assetPath = heroAsset,
                title = strings("¡Bienvenido!", "Welcome!", "Bem-vindo!"),
                eyebrow = dateEyebrow,
                meta = strings("Tu día con Dios", "Your day with God", "Seu dia com Deus"),
                modifier = Modifier.testTag("screen_header_illustration")
            ) {
                AppGlassIconButton(
                    icon = Icons.Outlined.Search,
                    contentDescription = strings("Buscar", "Search", "Buscar"),
                    onClick = onOpenSearch,
                    onImage = true,
                    tag = "global_search_button"
                )
                AppGlassIconButton(
                    icon = Icons.Outlined.NotificationsNone,
                    contentDescription = strings("Recordatorios", "Reminders", "Lembretes"),
                    onClick = onOpenReminders,
                    onImage = true,
                    tag = "home_reminders_button"
                )
            }
        }

    }
    val homeObs: LazyListScope.() -> Unit = {
        if (observances.isNotEmpty()) item(key = "today_observances") {
            Column(Modifier.testTag("home_today_observances"),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                observances.forEach { notice ->
                    if (homeLandscape) {
                        // Landscape phone: one-line title and note, so the first screen of the column keeps its first step in view.
                        AppGlassSurface(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = gutter),
                            onClick = when (notice.destination) {
                                "BIBLE" -> onNavigateToMissal
                                "REMINDERS" -> onOpenReminders
                                "HOME" -> ({ showDiscipline = true })
                                else -> null
                            },
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Column {
                                Text(notice.title, style = styles.headline, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                listOfNotNull(notice.occasion, notice.guidance).joinToString(" · ").takeIf { it.isNotBlank() }?.let {
                                    Text(it, style = styles.footnote, color = palette.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    } else
                    com.example.ui.design.AppBanner(
                        title = notice.title,
                        body = listOfNotNull(notice.occasion, notice.guidance).joinToString("\n").ifBlank { null },
                        onClick = when (notice.destination) {
                            "BIBLE" -> onNavigateToMissal
                            "REMINDERS" -> onOpenReminders
                            "HOME" -> ({ showDiscipline = true })
                            else -> null
                        }
                    )
                }
            }
            Spacer(Modifier.height(ClusterGap))
        }

    }
    val homePrac: LazyListScope.() -> Unit = {
        // Owner, 30-nov: «Mis prácticas» first, with a counter that invites the day's practice.
        if (dao != null) item(key = "my_practices") {
            FidelityCard(dao = dao, currentLanguage = currentLanguage, onOpenHabits = onNavigateToHabits,
                onOpenTemptations = onOpenTemptations, onOpenCatechism = onOpenCatechismParagraph)
            Spacer(Modifier.height(ClusterGap))
        }

    }
    val homePm: LazyListScope.() -> Unit = {
        // Owner, 4-dic: the prayer of the hour takes the place of the four shortcuts, right after «Mis prácticas».
        item(key = "prayer_of_the_moment") {
            AppSectionHeader(title = strings("Oración del momento", "Pray now", "Oração do momento"), modifier = Modifier.testTag("home_prayer_moment_heading"))
            AppListGroup {
                DailyPrayerRow(prayerMoment.now, strings("Ahora", "Now", "Agora"), prayerMoment.now.testTag)
                DailyPrayerRow(prayerMoment.next, strings("Después", "Next", "Depois"), prayerMoment.nextTag, prayerMoment.nextPendingToday)
            }
            Spacer(Modifier.height(ClusterGap))
        }

    }
    val homeInv: LazyListScope.() -> Unit = {
        if (!journey.completed) item(key = "today_invitation") {
            val invBody: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit = {
                Text(strings("Comienza aquí", "Start here", "Comece aqui"), style = if (homeLandscape) styles.headline else styles.title2, color = palette.textPrimary, modifier = Modifier.semantics { heading() })
                Spacer(Modifier.height(if (homeLandscape) 4.dp else 6.dp))
                Text(strings("${journey.minutes} min · Un paso sencillo, a tu ritmo", "${journey.minutes} min · One simple step, at your pace", "${journey.minutes} min · Um passo simples, no seu ritmo"), style = if (homeLandscape) styles.footnote else styles.callout, color = palette.textSecondary, maxLines = if (homeLandscape) 1 else Int.MAX_VALUE, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(if (homeLandscape) 10.dp else 16.dp))
                AppPrimaryCapsule(strings("Dar un primer paso", "Take a first step", "Dar um primeiro passo"), onClick = onOpenBeginner, tag = "today_begin")
                if (!welcomed) {
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        androidx.compose.material3.TextButton(onClick = { showWelcome = true }, colors = androidx.compose.material3.ButtonDefaults.textButtonColors(contentColor = palette.textSecondary), modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("welcome_personalize")) { Text(strings("Elige tu ritmo", "Choose your pace", "Escolha seu ritmo"), style = styles.footnote) }
                        androidx.compose.material3.TextButton(onClick = { journeyStore.welcome(0, 5) }, colors = androidx.compose.material3.ButtonDefaults.textButtonColors(contentColor = palette.textSecondary), modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("welcome_skip")) { Text(strings("Ahora no", "Not now", "Agora não"), style = styles.footnote) }
                    }
                }
            }
            if (homeLandscape) AppGlassSurface(Modifier.fillMaxWidth().padding(horizontal = gutter).testTag("today_next_action"),
                contentPadding = PaddingValues(16.dp)) { Column { invBody() } }
            else AppCard(Modifier.padding(horizontal = gutter).testTag("today_next_action")) { invBody() }
            Spacer(Modifier.height(ClusterGap))
        }
    }
    val passion = remember(prayerDate) { com.example.data.liturgy.LiturgicalServiceGuidance.isGoodFriday(prayerDate) }
    val liturgyTitle = if (passion) strings("Pasión del Señor", "Passion of the Lord", "Paixão do Senhor")
        else strings("Liturgia del día", "Today’s liturgy", "Liturgia de hoje")
    val martyrologyRow: @Composable () -> Unit = {
        AppListRow(
            title = strings("Martirologio romano", "Roman Martyrology", "Martirológio Romano"),
            subtitle = strings("Los santos de hoy, texto tradicional", "Today’s saints, traditional text", "Os santos de hoje, texto tradicional"),
            leadingIcon = AppIcons.pair(AppIconSlot.SAINTS).first,
            onClick = onOpenMartyrology,
            modifier = Modifier.testTag("home_martyrology")
        )
    }
    val homeChurch: LazyListScope.() -> Unit = {
        // The liturgical day once: season card opens the calendar, liturgy row opens the Missal.
        item {
            AppSectionHeader(title = strings("Hoy en la Iglesia", "Today in the Church", "Hoje na Igreja"), modifier = Modifier.testTag("home_church_today_heading"))
            if (adventAntiphon != null) {
                AdventAntiphonCard(adventAntiphon, currentLanguage, onOpenAdventAntiphons)
                Spacer(Modifier.height(if (homeLandscape) ClusterGap else 8.dp))
            }
            if (!homeLandscape) { SeasonCard()
            Spacer(Modifier.height(8.dp)) }
            if (homeLandscape) {
                // Landscape phone: the Gospel's real first line under its reference; Parroquias has its own card below.
                val gospelLine = remember(dailyReading, currentLanguage) {
                    firstLineOf(cleanScripture(dailyReading.gospelText.get(currentLanguage), currentLanguage)).takeIf { it.isNotBlank() }
                }
                AppGlassSurface(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = gutter).testTag("daily_mass_card"),
                    onClick = onNavigateToMissal,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Column {
                        CardHeader(liturgyTitle, gospelRef)
                        if (gospelLine != null) {
                            Spacer(Modifier.height(6.dp))
                            WholeWordExcerpt(gospelLine, styles.reading, palette.textPrimary, 2)
                        }
                    }
                }
                Spacer(Modifier.height(ClusterGap))
                AppListGroup { martyrologyRow() }
            } else
            AppListGroup(Modifier.testTag("daily_mass_card")) {
                AppListRow(
                    title = liturgyTitle,
                    subtitle = gospelRef.takeIf { it.isNotBlank() },
                    leadingIcon = AppIcons.pair(if (passion) AppIconSlot.BIBLE else AppIconSlot.MASS).first,
                    onClick = onNavigateToMissal
                )
                martyrologyRow()
                AppListRow(
                    title = strings("Parroquias cerca de ti", "Parishes near you", "Paróquias perto de você"),
                    leadingIcon = AppIcons.pair(AppIconSlot.PARISH).first,
                    onClick = onNavigateToChurches,
                    modifier = Modifier.testTag("home_nearby_parishes")
                )
            }
            Spacer(Modifier.height(ClusterGap))
        }

    }
    val homeFy: LazyListScope.() -> Unit = {
        // «Para ti hoy»: the welcome profile's suggestions, after the primary daily content and before the collapsed extras.
        if (forYouHome.isNotEmpty()) item(key = "for_you_today") {
            ForYouToday(currentLanguage, forYouHome, onOpen = openSuggestion, onSeeAll = { showForYou = true })
            Spacer(Modifier.height(ClusterGap))
        }

    }
    val homeToggle: LazyListScope.() -> Unit = {
        item(key = "today_more_toggle") {
            AppListGroup {
                AppListRow(strings("Más para hoy", "More for today", "Mais para hoje"), subtitle = if (alsoToday.isEmpty() && saintOfTheDay.isOmitted) strings("Otras lecturas y oraciones", "More Scripture and prayers", "Mais leituras e orações") else if (alsoToday.isEmpty()) strings("Santo, otras lecturas y oraciones", "Saint, more Scripture and prayers", "Santo, mais leituras e orações") else strings("Santos, otras lecturas y oraciones", "Saints, more Scripture and prayers", "Santos, mais leituras e orações"), onClick = { showMoreToday = !showMoreToday }, modifier = Modifier.testTag("today_more_toggle").semantics { stateDescription = if (showMoreToday) strings("Expandido", "Expanded", "Expandido") else strings("Contraído", "Collapsed", "Recolhido") })
            }
        }
    }
    val homeVerse: LazyListScope.() -> Unit = {
        // Verse of the day: a quiet pull quote in the reader face.
        item {
            val verseText = remember(verseOfTheDay, currentLanguage) {
                cleanScripture(verseOfTheDay.text.get(currentLanguage), currentLanguage)
            }
            AppGlassSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = gutter)
                    .testTag("verse_of_the_day_card"),
                onClick = openDailyVerse,
                contentPadding = PaddingValues(design.spacing.cardPadding)
            ) {
                Column {
                    CardHeader(
                        strings("Versículo del día", "Verse of the day", "Versículo do dia"),
                        TextFormat.ranges(scriptureRef(verseOfTheDay.reference, currentLanguage))
                    )
                    Spacer(Modifier.height(10.dp))
                    ExcerptText(
                        text = verseText,
                        style = styles.reading,
                        color = palette.textPrimary,
                        maxLines = com.example.ui.design.appMaxLines(4),
                        modifier = Modifier.widthIn(max = design.spacing.readingMaxWidth)
                    )
                    val challenge = verseOfTheDay.spiritualChallenge.get(currentLanguage)
                    if (challenge.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = hintClause(challenge),
                            style = styles.footnote,
                            color = palette.textSecondary,
                            maxLines = com.example.ui.design.appMaxLines(1),
                            overflow = TextOverflow.Clip
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    AppSecondaryCapsule(
                        label = strings("Leer este pasaje", "Read this passage", "Ler esta passagem"),
                        onClick = openDailyVerse,
                        fillWidth = true,
                        tag = "home_read_daily_verse"
                    )
                }
            }
        }

        item(key = "today_continue_rosary") {
            val session = remember(now) { RosarySessionStore.load(context) }
            if (session != null && (session.rosaryStep > 0 || session.mercyStep > 0 || (session.devotion == Devotion.OTHER && session.chapletStep > 0))) {
                AppListGroup {
                    AppListRow(strings("Continuar mi oración", "Continue my prayer", "Continuar minha oração"), strings("Tu lugar en el Rosario o la Coronilla está guardado", "Your place in the Rosary or Chaplet is saved", "Seu lugar no Terço ou na Coroa está salvo"), onClick = when (session.devotion) { Devotion.MERCY -> onNavigateToChaplet; Devotion.OTHER -> onNavigateToOtherChaplet; else -> onNavigateToRosary }, modifier = Modifier.testTag("today_continue_prayer"))
                }
                Spacer(Modifier.height(ClusterGap))
            }
        }

    }
    val homeSaint: LazyListScope.() -> Unit = {
        // Saint of the day; omitted when the resolved day has no saint of the General Roman Calendar (C02).
        if (!saintOfTheDay.isOmitted) item {
            val rawSaintName = saintOfTheDay.name.get(currentLanguage).trim()
            val saintName = stripInlineFeastDate(rawSaintName, saintOfTheDay.feastDate)
            val feastDateLocalized = localizedFeastDateLabel(saintOfTheDay.feastDate, currentLanguage)
            val saintTitle = saintOfTheDay.title.get(currentLanguage).trim()
            val saintBiography = saintOfTheDay.biography.get(currentLanguage).trim()
            val saintQuote = saintOfTheDay.iconicQuote.get(currentLanguage).trim()
            // "San León Magno" as the title; "Papa y doctor de la Iglesia · 10 de noviembre" under it.
            val heading = saintHeading(saintName, currentLanguage)
            val saintMeta = listOfNotNull(
                heading.role,
                feastDateLocalized?.takeIf { it.isNotBlank() && !saintName.contains(it, ignoreCase = true) }
            ).joinToString(" · ").takeIf { it.isNotBlank() }
            val showTitle = saintTitle.isNotBlank() &&
                !saintTitle.equals(saintName, ignoreCase = true) &&
                !saintTitle.equals(heading.title, ignoreCase = true) &&
                !saintTitle.equals(heading.role, ignoreCase = true)
            val showQuote = !saintOfTheDay.quoteSource.isNullOrBlank() && saintQuote.isNotBlank() &&
                !saintQuote.equals(saintBiography, ignoreCase = true) &&
                !saintQuote.equals(saintName, ignoreCase = true) &&
                !saintQuote.equals(saintTitle, ignoreCase = true)
            if (!homeLandscape) Spacer(Modifier.height(SectionLead))
            AppSectionHeader(title = strings("Santo del día", "Saint of the day", "Santo do dia"))
            AppGlassSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = gutter)
                    .testTag("saint_of_the_day_card")
            ) {
                Column {
                    // Minimum height, not fixed: at 130 % a two-line title plus the meta line must not be clipped.
                    Box(Modifier.fillMaxWidth().heightIn(min = 150.dp)) {
                        AppHeroImage(saintAsset, Modifier.matchParentSize(), fadeStart = 0.15f, topVeil = false, maxWidthPx = 900)
                        // Architecture is a generic sacred setting, never a portrait of this saint.
                        Column(Modifier.align(Alignment.BottomStart).padding(horizontal = 20.dp, vertical = 4.dp)) {
                            Text(
                                heading.title,
                                style = styles.title2,
                                color = palette.textPrimary,
                                maxLines = com.example.ui.design.appMaxLines(2),
                                overflow = TextOverflow.Ellipsis
                            )
                            if (saintMeta != null) {
                                Spacer(Modifier.height(2.dp))
                                Text(saintMeta, style = styles.footnote, color = palette.textSecondary, maxLines = com.example.ui.design.appMaxLines(2), overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                    Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 20.dp)) {
                        if (showTitle) {
                            Text(saintTitle, style = styles.subhead, color = palette.textSecondary, maxLines = com.example.ui.design.appMaxLines(2), overflow = TextOverflow.Ellipsis)
                            Spacer(Modifier.height(10.dp))
                        }
                        ExcerptText(
                            text = saintBiography,
                            style = styles.callout,
                            color = palette.textPrimary,
                            maxLines = com.example.ui.design.appMaxLines(5),
                            modifier = Modifier.widthIn(max = design.spacing.readingMaxWidth)
                        )
                        if (showQuote) {
                            Spacer(Modifier.height(16.dp))
                            MarginalQuote(text = saintQuote)
                            Text(saintOfTheDay.quoteSource.orEmpty(), style = styles.footnote, color = palette.textSecondary)
                        }
                    }
                }
            }
        }

        // «También hoy»: saints of the world on this date. Nothing at all when there are none.
        if (alsoToday.isNotEmpty()) item(key = "home_also_today") {
            Column(Modifier.fillMaxWidth().padding(top = ClusterGap).testTag("home_also_today")) {
                Text(
                    strings("También hoy", "Also today", "Também hoje"),
                    style = styles.eyebrow,
                    color = palette.textSecondary,
                    // Aligned with the row titles below it.
                    modifier = Modifier.padding(horizontal = gutter + 16.dp).padding(bottom = 6.dp).semantics { heading() }
                )
                AppListGroup {
                    alsoToday.forEach { w ->
                        AppListRow(
                            title = w.name.get(currentLanguage),
                            subtitle = w.country.get(currentLanguage).takeIf { it.isNotBlank() },
                            onClick = { onOpenSaint(w.key) },
                            modifier = Modifier.testTag("home_also_today_${w.key}")
                        )
                    }
                }
            }
        }

    }
    val homeQuestion: LazyListScope.() -> Unit = {
        // Question of the day.
        if (dailyQuestion != null && dailyAnswerFirstLine != null) item {
            Spacer(Modifier.height(SectionLead))
            AppSectionHeader(title = strings("Pregunta del día", "Question of the day", "Pergunta do dia"))
            AppCard(modifier = Modifier.padding(horizontal = gutter).testTag("home_daily_question")) {
                Text(dailyQuestion.question.get(currentLanguage), style = styles.title2, color = palette.textPrimary)
                Spacer(Modifier.height(10.dp))
                ExcerptText(
                    text = dailyAnswerFirstLine,
                    style = styles.callout,
                    color = palette.textSecondary,
                    maxLines = com.example.ui.design.appMaxLines(3),
                    modifier = Modifier.widthIn(max = design.spacing.readingMaxWidth)
                )
                Spacer(Modifier.height(18.dp))
                // FlowRow: with large text the share button wraps under the capsule instead of being squeezed below 44 dp.
                @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
                androidx.compose.foundation.layout.FlowRow(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(4.dp)
                ) {
                    AppSecondaryCapsule(
                        label = strings("Leer respuesta", "Read answer", "Ler resposta"),
                        onClick = { onOpenQuestions(dailyQuestionIndex) },
                        fillWidth = false,
                        tag = "home_daily_question_read"
                    )
                    AppGlassIconButton(
                        icon = Icons.Outlined.Share,
                        contentDescription = strings("Compartir", "Share", "Partilhar"),
                        onClick = shareDailyQuestion,
                        tag = "home_daily_question_share"
                    )
                }
            }
        }

    }
    val homeMore: LazyListScope.() -> Unit = { homeVerse(); homeSaint(); homeQuestion() }
    val homeParish: LazyListScope.() -> Unit = {
        // Landscape phone only: Parroquias as its own card, after «Mis prácticas».
        item(key = "home_parishes_card") {
            AppListGroup {
                AppListRow(
                    title = strings("Parroquias cerca de ti", "Parishes near you", "Paróquias perto de você"),
                    leadingIcon = AppIcons.pair(AppIconSlot.PARISH).first,
                    onClick = onNavigateToChurches,
                    modifier = Modifier.testTag("home_nearby_parishes")
                )
            }
            Spacer(Modifier.height(ClusterGap))
        }
    }
    val homeSeason: LazyListScope.() -> Unit = {
        item(key = "home_season_line") { SeasonCard(); Spacer(Modifier.height(ClusterGap)) }
    }
    if (homeLandscape) {
        // Landscape phone: two weighted columns, each scrolling on its own; every section of the portrait Home is kept.
        Row(
            modifier = modifier.fillMaxSize().padding(bottom = insets.calculateBottomPadding()).testTag("home_screen"),
            horizontalArrangement = Arrangement.spacedBy(HomeColumnOverlap)
        ) {
            LazyColumn(state = listState, modifier = Modifier.weight(0.46f).fillMaxHeight().testTag("home_column_start"),
                contentPadding = PaddingValues(bottom = 24.dp)) {
                homeHero(); homeObs(); homeInv(); homeSeason(); homePm(); homeFy(); homeVerse()
            }
            LazyColumn(modifier = Modifier.weight(0.54f).fillMaxHeight().testTag("home_column_end"),
                contentPadding = PaddingValues(top = 14.dp, bottom = 24.dp)) {
                homeChurch(); homeSaint(); if (dao != null) homePrac(); homeParish(); homeQuestion()
            }
        }
    } else
    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            // The hero still reaches the top edge; scroll-to and keyboard
            // focus stop above the floating dock, where actions can be tapped.
            .padding(bottom = insets.calculateBottomPadding())
            .testTag("home_screen"),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        homeHero(); homeObs(); homePrac(); homePm(); homeInv(); homeChurch(); homeFy(); homeToggle()
        if (showMoreToday) homeMore()
    }
}

// ============================================================ small pieces

/** The antiphon of the day at the head of «Hoy en la Iglesia». Navy capsules: the gold action belongs to the first step above. */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun AdventAntiphonCard(antiphon: com.example.data.liturgy.AdventAntiphon, language: AppLanguage, onOpen: () -> Unit) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val palette = design.palette
    fun pick(es: String, en: String, pt: String) = when (language) { AppLanguage.ES -> es; AppLanguage.EN -> en; AppLanguage.PT -> pt }
    var showLatin by rememberSaveable(antiphon.day) { mutableStateOf(false) }
    val compact = com.example.ui.design.appIsLandscapePhone()
    val latinLocale = androidx.compose.ui.text.SpanStyle(localeList = androidx.compose.ui.text.intl.LocaleList("la"))
    fun latin(text: String) = androidx.compose.ui.text.AnnotatedString(text, latinLocale)
    val body: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit = {
        // The antiphon opens with its own name, so the card is titled by the day and carries the Latin name under it.
        Text(
            pick("Antífona del ${antiphon.day} de diciembre", "Antiphon for December ${antiphon.day}", "Antífona de ${antiphon.day} de dezembro"),
            style = styles.headline, color = palette.textPrimary, modifier = Modifier.semantics { heading() }
        )
        Spacer(Modifier.height(4.dp))
        Text(latin(antiphon.latinTitle), style = styles.footnote, color = palette.textSecondary)
        Spacer(Modifier.height(10.dp))
        Text(antiphon.text.get(language), style = styles.reading, color = palette.textPrimary,
            modifier = Modifier.widthIn(max = design.spacing.readingMaxWidth))
        if (showLatin) {
            Spacer(Modifier.height(10.dp))
            // The «la» span tells screen readers the language; without «locl» off, EB Garamond would print every u as v.
            Text(latin(antiphon.latin), style = styles.reading.copy(fontFeatureSettings = "'locl' 0"),
                color = palette.textSecondary,
                modifier = Modifier.widthIn(max = design.spacing.readingMaxWidth).testTag("home_advent_antiphon_latin"))
        }
        Spacer(Modifier.height(if (compact) 10.dp else 14.dp))
        androidx.compose.foundation.layout.FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AppSecondaryCapsule(
                label = if (showLatin) pick("Ocultar latín", "Hide Latin", "Ocultar latim") else pick("Ver latín", "Show Latin", "Ver latim"),
                onClick = { showLatin = !showLatin }, tag = "home_advent_antiphon_toggle"
            )
            AppSecondaryCapsule(label = pick("Ver las siete", "See all seven", "Ver as sete"), onClick = onOpen, tag = "home_advent_antiphon_open")
        }
    }
    val modifier = Modifier.padding(horizontal = design.spacing.gutter).testTag("home_advent_antiphon")
    // Landscape phone: the same 16 dp surface as its neighbours.
    if (compact) AppGlassSurface(Modifier.fillMaxWidth().then(modifier), contentPadding = PaddingValues(16.dp)) { Column { body() } }
    else AppCard(modifier) { body() }
}

/**
 * The one card-header pattern: the title (headline) on the left, its reference
 * (footnote, secondary ink) on the right, on one baseline. No icon.
 */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun CardHeader(title: String, reference: String) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    if (com.example.ui.design.appLargeText() && reference.isNotBlank()) {
        // Large text: title and reference would share a line with a sliver each, so the reference goes under the title.
        Column(Modifier.fillMaxWidth()) {
            Text(title, style = styles.headline, color = design.palette.textPrimary, modifier = Modifier.semantics { heading() })
            Text(reference, style = styles.footnote, color = design.palette.textSecondary)
        }
        return
    }
    // A reference that does not fit beside the title goes under it, whole.
    androidx.compose.foundation.layout.FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
            title,
            style = styles.headline,
            color = design.palette.textPrimary,
            modifier = Modifier.align(Alignment.Bottom).padding(end = 12.dp).semantics { heading() }
        )
        if (reference.isNotBlank()) Text(
            reference,
            style = styles.footnote,
            color = design.palette.textSecondary,
            modifier = Modifier.align(Alignment.Bottom).padding(bottom = 1.dp)
        )
    }
}

/** A hairline inside a glass card (the card's own padding supplies the inset). */
@Composable
private fun CardHairline() {
    Box(
        Modifier
            .fillMaxWidth()
            .height(0.5.dp)
            .background(LocalAppDesign.current.palette.separator)
    )
}

/** A tappable row inside a card that shows a rotating chevron. */
@Composable
private fun DisclosureRow(
    label: String,
    expanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAppDesign.current.palette
    val styles = LocalAppTextStyles.current
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onClick
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = styles.callout, color = palette.textPrimary, modifier = Modifier.weight(1f))
        Icon(
            Icons.Outlined.ExpandMore,
            contentDescription = null,
            tint = palette.inkQuiet,
            modifier = Modifier
                .size(22.dp)
                .graphicsLayer { rotationZ = if (expanded) 180f else 0f }
        )
    }
}

/**
 * Text that never ends in the middle of a word: when it would not fit in
 * [maxLines] it is cut back to the last clause boundary (comma, semicolon,
 * colon) or word, and closed with an ellipsis. Open guillemets are re-closed.
 */
@Composable
private fun ExcerptText(
    text: String,
    style: TextStyle,
    color: Color,
    maxLines: Int,
    modifier: Modifier = Modifier
) {
    var budget by remember(text) { mutableIntStateOf((maxLines * 46).coerceAtLeast(60)) }
    val shown = remember(text, budget) { balanceQuotes(clauseCut(text, budget)) }
    val uiFace = LocalAppTextStyles.current.footnote.fontFamily
    val annotated = remember(shown, uiFace) {
        buildAnnotatedString {
            val i = shown.indexOf('…')
            if (i < 0) append(shown) else {
                append(shown.substring(0, i))
                // U+2026, set open in the UI face so it never reads as "...".
                withStyle(SpanStyle(fontFamily = uiFace, letterSpacing = 1.sp)) { append("…") }
                append(shown.substring(i + 1))
            }
        }
    }
    Text(
        text = annotated,
        style = style,
        color = color,
        maxLines = maxLines,
        overflow = TextOverflow.Clip,
        modifier = modifier,
        onTextLayout = { layout ->
            if (layout.hasVisualOverflow && budget > 24) {
                budget = (minOf(budget, shown.length) * 0.88f).toInt()
            }
        }
    )
}

/** A quote hung off a hairline rule in the margin. One ink: no accent colour. */
@Composable
private fun MarginalQuote(text: String) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
    ) {
        Box(
            Modifier
                .width(2.dp)
                .fillMaxHeight()
                .background(design.palette.inkQuiet)
        )
        Column(
            Modifier
                .weight(1f)
                .padding(start = 14.dp)
                .widthIn(max = design.spacing.readingMaxWidth)
        ) {
            Text(text = text, style = styles.quote, color = design.palette.textPrimary)
        }
    }
}

// ============================================================== fidelity

/**
 * Today's spiritual fidelity from the fixed rule of twelve ([DailyRule], the
 * same ids and goal as the Habits screen), first on Home (owner, 30-nov): a
 * large ring "N de 12" with a word of encouragement; the whole counter opens
 * Habits. Below it, one row to Temptations and victories in Mi camino.
 */
@Composable
private fun FidelityCard(
    dao: SanctaFidesDao,
    currentLanguage: AppLanguage,
    onOpenHabits: () -> Unit,
    onOpenTemptations: () -> Unit,
    onOpenCatechism: ((Int) -> Unit)?
) {
    val design = LocalAppDesign.current
    val palette = design.palette
    val styles = LocalAppTextStyles.current
    val systemFontScale = LocalDensity.current.fontScale
    val largeLabels = styles.body.fontSize.value * systemFontScale > 22f
    val extraLargeLabels = LocalAppFontScale.current * systemFontScale >= 2f
    val countStyle = when {
        extraLargeLabels -> styles.title2
        largeLabels -> styles.title1
        else -> styles.largeTitle
    }

    fun strings(es: String, en: String, pt: String) = when (currentLanguage) {
        AppLanguage.ES -> es
        AppLanguage.EN -> en
        AppLanguage.PT -> pt
    }

    val today = rememberLifecycleClock().toLocalDate()
    val todayKey = FidelityStore.dateKey(today)
    val completions by dao.getAllCompletions().collectAsState(initial = null)
    val points = remember(completions, todayKey) { completions?.let { DailyRule.countsFrom(it)[todayKey] ?: 0 } }
    val total = DailyRule.habits.size
    AppSectionHeader(title = strings("Mis prácticas", "My practices", "Minhas práticas"), modifier = Modifier.testTag("home_practices_heading"))
    val done = points ?: 0
    // A word of encouragement that grows with the day; never a reproach.
    val cheer = when {
        points == null -> ""
        done == 0 -> strings("Empieza con una práctica", "Begin with one practice", "Comece com uma prática")
        done >= total -> strings("¡Día completo! Gracias a Dios", "A full day! Thanks be to God", "Dia completo! Graças a Deus")
        done * 2 >= total -> strings("¡Vas muy bien!", "You're doing well!", "Você vai muito bem!")
        else -> strings("Buen comienzo", "A good start", "Bom começo")
    }
    val openLabel = strings("Abrir hábitos", "Open habits", "Abrir hábitos")
    AppCard(Modifier.padding(horizontal = design.spacing.gutter).testTag("home_fidelity_card")) {
        // The whole counter opens Habits (one destination, one target).
        Box(
            Modifier
                .fillMaxWidth()
                .clip(design.shapes.card)
                .clickable(onClickLabel = openLabel, role = Role.Button, onClick = onOpenHabits)
                .testTag("home_fidelity_open_habits")
        ) {
            val ring: @Composable () -> Unit = {
                AppProgressRing(progress = done.toFloat() / total, size = 112.dp, stroke = 9.dp) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(points?.toString() ?: "…", style = countStyle, color = palette.textPrimary, maxLines = 1, modifier = Modifier.testTag("home_fidelity_count"))
                        Text(
                            strings("de $total", "of $total", "de $total"),
                            style = styles.caption,
                            color = palette.textSecondary,
                            modifier = Modifier.testTag("home_fidelity_total")
                        )
                    }
                }
            }
            val message: @Composable () -> Unit = {
                if (cheer.isNotEmpty()) Text(cheer, style = styles.title3, color = palette.textPrimary, modifier = Modifier.testTag("home_fidelity_cheer"))
                Spacer(Modifier.height(4.dp))
                Text(strings("Oración y caridad, a tu ritmo", "Prayer and charity, at your pace", "Oração e caridade, no seu ritmo"), style = styles.callout, color = palette.textSecondary)
                Spacer(Modifier.height(10.dp))
                // The link repeats the block's own action: silent for TalkBack.
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clearAndSetSemantics {}) {
                    Text(strings("Ver mis hábitos", "See my habits", "Ver meus hábitos"), style = styles.subhead.copy(fontWeight = FontWeight.SemiBold), color = palette.textPrimary)
                    Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null, tint = palette.textSecondary, modifier = Modifier.size(20.dp))
                }
            }
            val layout = Modifier.padding(vertical = 4.dp).testTag("home_habit_tracker_card")
            if (extraLargeLabels) {
                Column(layout.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    ring()
                    Spacer(Modifier.height(18.dp))
                    Column(Modifier.fillMaxWidth()) { message() }
                }
            } else {
                Row(layout, verticalAlignment = Alignment.CenterVertically) {
                    ring()
                    Spacer(Modifier.width(18.dp))
                    Column(Modifier.weight(1f)) { message() }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        AppListRow(
            title = strings("Tentaciones y victorias", "Temptations and victories", "Tentações e vitórias"),
            subtitle = if (largeLabels) strings("Ayuda y oración", "Help and prayer", "Ajuda e oração") else strings("Registra una caída o una victoria", "Record a fall or a victory", "Registre uma queda ou uma vitória"),
            leadingIcon = if (extraLargeLabels) null else AppIcons.pair(AppIconSlot.TEMPTATIONS).first,
            onClick = onOpenTemptations,
            modifier = Modifier.testTag("home_open_temptations")
        )
        AppDivider()
        WeeklyMercy(currentLanguage, today, onOpenCatechism)
    }
}

// ============================================================ text helpers

/**
 * Cleans scripture text for display: one pair of guillemets at most (no
 * doubled «, no outer wrap), no space before punctuation or inside quotes.
 */
internal fun cleanScripture(raw: String, language: AppLanguage): String {
    var t = normalizeExcerptQuotes(raw, language).replace("...", "…").replace(" …", "…")
    t = t.replace(Regex("\\s+"), " ").trim()
    // The outer wrap of the passage is not part of the text.
    t = t.trimStart('«', '"', '“', ' ')
    t = t.replace(Regex("«\\s*«+"), "«")
    t = t.replace(Regex("«\\s+"), "«").replace(Regex("\\s+»"), "»")
    t = t.replace(Regex("\\s+([.,;:!?…])"), "$1")
    // A closer left without its opener (the stripped wrap) goes with it.
    val opens = t.count { it == '«' }
    var closes = t.count { it == '»' }
    while (closes > opens && t.endsWith("»")) {
        t = t.dropLast(1).trimEnd()
        closes--
    }
    return t
}

/**
 * A hint cut to its first clause so it fits one line with no ellipsis:
 * "Hoy relee este versículo despacio tres veces, deteniéndote…" becomes
 * "Hoy relee este versículo despacio tres veces."
 */
internal fun hintClause(text: String): String {
    val t = text.trim()
    val end = t.indexOfFirst { it == ',' || it == ';' || it == ':' || it == '.' || it == '!' || it == '?' }
    val clause = (if (end > 8) t.take(end) else t).trimEnd(',', ';', ':', ' ')
    return if (clause.endsWith(".") || clause.endsWith("!") || clause.endsWith("?")) clause else "$clause."
}

/** Appends the closers an excerpt left open. */
internal fun balanceQuotes(text: String): String {
    val missing = text.count { it == '«' } - text.count { it == '»' }
    return if (missing > 0) text + "»".repeat(missing) else text
}

/**
 * [text] cut back to [budget] characters at the last clause boundary in its
 * second half, else at a word, plus an ellipsis; unchanged when it fits.
 */
internal fun clauseCut(text: String, budget: Int): String {
    if (text.length <= budget) return text
    val head = text.take(budget)
    val clause = head.indexOfLast { it == ',' || it == ';' || it == ':' || it == '—' }
    val end = when {
        clause >= budget / 2 -> clause
        else -> head.lastIndexOf(' ').takeIf { it > 0 } ?: head.length
    }
    return head.take(end).trimEnd(',', ';', ':', ' ', '—', '-', '«') + "…"
}

/** First sentence of [text], keeping a closing guillemet that follows its full stop. */
internal fun firstSentenceOf(text: String): String {
    val trimmed = text.trim()
    val end = Regex("""[.!?]+[»”"’]*(?=\s|$)""").find(trimmed)?.range?.last
    return if (end != null) trimmed.take(end + 1) else trimmed
}

/** First line of a multi-paragraph answer: its first physical line, cut at the first sentence end. */
internal fun firstLineOf(text: String): String {
    val line = text.trim().substringBefore('\n').trim()
    val end = Regex("""[.!?](?=\s|$)""").find(line)?.range?.last
    return if (end != null) line.take(end + 1) else line
}

/**
 * Scripture reference polish: "Salmos 51, 10-12" names one psalm, so it reads
 * "Salmo 51, 10–12". Ranges take an en dash.
 */
internal fun scriptureRef(reference: String, language: AppLanguage): String {
    var ref = TextFormat.ranges(reference.trim())
    ref = if (language == AppLanguage.EN) ref.replace(Regex("^Psalms\\s+(\\d+)(?=:)"), "Psalm $1")
    else ref.replace(Regex("^Salmos\\s+(\\d+)(?=\\s*,)"), "Salmo $1")
    return ref
}

/** Week label taken from the calendar's own celebration title, never from the season name. */
private fun liturgicalWeek(title: String, language: AppLanguage): String? {
    val pt = Regex("""(\d{1,2})\.?[ªa]?\s+Semana""", RegexOption.IGNORE_CASE).find(title)?.groupValues?.get(1)
    if (pt != null) return "$pt.ª Semana"
    val es = Regex("""semana\s+([IVXLCDM]+)""", RegexOption.IGNORE_CASE).find(title)?.groupValues?.get(1)
    if (es != null) {
        val n = romanToWeek(es)
        return if (n > 0) "Semana $n" else null
    }
    val en = Regex("""of the ([A-Za-z-]+) Week""", RegexOption.IGNORE_CASE).find(title)?.groupValues?.get(1)
    if (en != null) {
        val n = ordinalWeek(en.lowercase())
        return if (n > 0) "Week $n" else null
    }
    return null
}

private fun romanToWeek(s: String): Int {
    val values = mapOf('I' to 1, 'V' to 5, 'X' to 10, 'L' to 50, 'C' to 100, 'D' to 500, 'M' to 1000)
    var total = 0
    var prev = 0
    for (ch in s.uppercase().reversed()) {
        val v = values[ch] ?: return 0
        if (v < prev) total -= v else { total += v; prev = v }
    }
    return total
}

private fun ordinalWeek(word: String): Int {
    val small = listOf("first", "second", "third", "fourth", "fifth", "sixth", "seventh", "eighth", "ninth", "tenth",
        "eleventh", "twelfth", "thirteenth", "fourteenth", "fifteenth", "sixteenth", "seventeenth", "eighteenth", "nineteenth", "twentieth")
    small.indexOf(word).takeIf { it >= 0 }?.let { return it + 1 }
    val tens = mapOf("twenty" to 20, "thirty" to 30, "thirtieth" to 30, "forty" to 40, "fifty" to 50)
    val units = mapOf("first" to 1, "second" to 2, "third" to 3, "fourth" to 4, "fifth" to 5, "sixth" to 6, "seventh" to 7, "eighth" to 8, "ninth" to 9)
    for ((t, base) in tens) if (word.startsWith(t)) {
        val rest = word.removePrefix(t).trimStart('-')
        return base + (units[rest] ?: 0)
    }
    return 0
}

/**
 * Normalizes quote marks inside a scripture excerpt for display. Spanish and
 * Portuguese use « » exclusively, so straight (" ") and curly (“ ”) quotes
 * are folded to « », alternating open/close for straight quotes. Other
 * languages keep the source marks.
 */
private fun normalizeExcerptQuotes(text: String, language: AppLanguage): String {
    if (language != AppLanguage.ES && language != AppLanguage.PT) return text
    val out = StringBuilder(text.length)
    var openNext = true
    for (ch in text) {
        when (ch) {
            '“' -> out.append('«')
            '”' -> out.append('»')
            '"' -> {
                out.append(if (openNext) '«' else '»')
                openNext = !openNext
            }
            else -> out.append(ch)
        }
    }
    return out.toString()
}

/** Month names as (ES, EN, PT), indexed by [Calendar.MONTH]. */
private val SAINT_MONTH_NAMES = listOf(
    Triple("Enero", "January", "Janeiro"),
    Triple("Febrero", "February", "Fevereiro"),
    Triple("Marzo", "March", "Março"),
    Triple("Abril", "April", "Abril"),
    Triple("Mayo", "May", "Maio"),
    Triple("Junio", "June", "Junho"),
    Triple("Julio", "July", "Julho"),
    Triple("Agosto", "August", "Agosto"),
    Triple("Septiembre", "September", "Setembro"),
    Triple("Octubre", "October", "Outubro"),
    Triple("Noviembre", "November", "Novembro"),
    Triple("Diciembre", "December", "Dezembro")
)

/**
 * Re-renders a stored feast-date string ("5 de Noviembre" / "November 5" /
 * "5 de Novembro") in [language]; returns null when the string carries no
 * day+month — the caller drops the meta instead of showing a mixed-locale
 * date inside a non-Spanish UI.
 */
private fun localizedFeastDateLabel(raw: String, language: AppLanguage): String? {
    val trimmed = raw.trim()
    if (trimmed.isBlank()) return null
    val day = Regex("""\d{1,2}""").find(trimmed)?.value?.toIntOrNull() ?: return null
    val monthIndex = SAINT_MONTH_NAMES.indexOfFirst { (es, en, pt) ->
        trimmed.contains(es, ignoreCase = true) ||
            trimmed.contains(en, ignoreCase = true) ||
            trimmed.contains(pt, ignoreCase = true)
    }
    if (monthIndex < 0) return null
    val (es, en, pt) = SAINT_MONTH_NAMES[monthIndex]
    return when (language) {
        AppLanguage.ES -> "$day de ${es.lowercase()}"
        AppLanguage.EN -> "$en $day"
        AppLanguage.PT -> "$day de ${pt.lowercase()}"
    }
}

/**
 * Removes a trailing parenthetical feast date from a saint name when it
 * embeds [feastDate] ("Saint of Today (5 de Noviembre)") or any digit-bearing
 * parenthetical; parentheticals without a date (roles, titles) are kept.
 */
private fun stripInlineFeastDate(name: String, feastDate: String): String {
    val trimmed = name.trim()
    if (trimmed.isBlank()) return trimmed
    if (feastDate.isNotBlank() && trimmed.contains(feastDate)) {
        val without = trimmed.replace(
            Regex("""\s*\([^)]*${Regex.escape(feastDate)}[^)]*\)"""),
            ""
        ).trim()
        if (without.isNotBlank()) return without
    }
    val dateParenthetical = Regex("""\s*\([^)]*\d[^)]*\)\s*$""")
    if (dateParenthetical.containsMatchIn(trimmed)) {
        val without = dateParenthetical.replace(trimmed, "").trim()
        if (without.isNotBlank()) return without
    }
    return trimmed
}


/** Landscape Home: an excerpt of at most [maxLines] lines that ends on a whole word, with the ellipsis right after it. */
@Composable
private fun WholeWordExcerpt(text: String, style: androidx.compose.ui.text.TextStyle, color: androidx.compose.ui.graphics.Color, maxLines: Int) {
    var shown by remember(text) { mutableStateOf(text) }
    Text(shown, style = style, color = color, maxLines = maxLines, overflow = TextOverflow.Clip,
        onTextLayout = { r ->
            if (shown == text && r.hasVisualOverflow) {
                val end = r.getLineEnd(maxLines - 1, visibleEnd = true)
                // Leave room for the ellipsis, then back up to the last whole word.
                val cut = text.substring(0, (end - 1).coerceAtLeast(1))
                val word = cut.lastIndexOf(' ').takeIf { it > 0 } ?: cut.length
                shown = text.substring(0, word).trimEnd(' ', ',', ';', ':', '.', '-', '—') + "…"
            }
        })
}
