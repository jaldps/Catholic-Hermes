package com.example.ui

import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.SaveAlt
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.sharp.Palette
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.structuralEqualityPolicy
import androidx.compose.ui.layout.layout
import com.example.ui.design.LocalScreenFrame
import com.example.ui.design.ScreenFrame
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.data.audio.LiturgicalTtsManager
import com.example.data.local.SanctaFidesDao
import com.example.data.bookmarks.ReadingReference
import com.example.data.models.AppLanguage
import com.example.data.prefs.UserPreferences
import com.example.data.prefs.UserPreferencesStore
import com.example.data.temptation.TemptationEntry
import com.example.data.repository.CatholicDataRepository
import com.example.ui.components.GuiCustomizerModal
import com.example.ui.components.FontPickerDialog
import com.example.data.models.FontChoice
import com.example.ui.components.LanguageSelectorDialog
import androidx.compose.material.icons.outlined.DateRange
import com.example.ui.components.CalendarRulesSheet
import com.example.data.liturgy.SeasonalMarianPrayer
import com.example.data.search.GlobalSearch
import com.example.data.search.SearchSection
import com.example.data.search.SearchTarget
import com.example.ui.design.AppBackHandler
import com.example.ui.design.AppIconSlot
import com.example.ui.design.AppIcons
import com.example.ui.design.AppNavItem
import com.example.ui.design.AppScaffold
import com.example.ui.screens.BibleScreen
import com.example.ui.screens.BookmarkNotice
import com.example.ui.screens.BookmarkNoticeHost
import com.example.ui.screens.LocalBookmarkNotice
import com.example.ui.screens.CatechismScreen
import com.example.ui.screens.DoctrineAndHistoryScreen
import com.example.ui.screens.HabitsAndVirtuesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MoreEntry
import com.example.ui.screens.MyPathHub
import com.example.ui.screens.MyPathSection
import com.example.ui.screens.MyPathSwitcher
import com.example.ui.screens.SpiritualFocus
import com.example.ui.screens.MoreScreen
import com.example.ui.screens.MoreSection
import com.example.ui.screens.ParishFinderScreen
import com.example.ui.screens.PilgrimageAndHabitsScreen
import com.example.ui.screens.PrayersAndNovenasScreen
import com.example.ui.screens.ReadingBookmarksScreen
import com.example.ui.screens.RemindersScreen
import com.example.ui.screens.RosaryScreen
import com.example.ui.screens.SpiritualLifeScreen
import com.example.ui.theme.DesignLanguage
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles
import com.example.ui.design.appDockInset
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first

enum class AppDestination(
    val titleEs: String,
    val titleEn: String,
    val titlePt: String,
    val iconSlot: AppIconSlot,
    val tag: String
) {
    HOME("Inicio", "Home", "Início", AppIconSlot.HOME, "nav_home"),
    HABITS_VIRTUES("Hábitos y Virtudes", "Habits & Virtues", "Hábitos e Virtudes", AppIconSlot.HABITS, "nav_habits"),
    MY_PATH("Mi camino", "My path", "Meu caminho", AppIconSlot.PATH, "nav_my_path"),
    BIBLE("Leer", "Read", "Ler", AppIconSlot.BIBLE, "nav_bible"),
    CATECHISM("Catecismo", "Catechism", "Catecismo", AppIconSlot.CATECHISM, "nav_catechism"),
    ROSARY("Rosario", "Rosary", "Terço", AppIconSlot.ROSARY, "nav_rosary"),
    PRAYERS("Orar", "Pray", "Orar", AppIconSlot.PRAYERS, "nav_prayers"),
    PILGRIMAGE_HABITS("Calendario y Santuarios", "Calendar & Shrines", "Calendário e Santuários", AppIconSlot.PILGRIMAGE, "nav_pilgrimage"),
    DOCTRINE("Doctrina e Historia", "Doctrine & History", "Doutrina e História", AppIconSlot.DOCTRINE, "nav_doctrine"),
    PARISHES("Parroquias", "Parishes", "Paróquias", AppIconSlot.PARISH, "nav_parishes"),
    CHURCHES_NEWS("Noticias", "News", "Notícias", AppIconSlot.NEWS, "nav_churches_news"),
    QUESTIONS("101 preguntas sobre la fe católica", "101 Questions on the Catholic Faith", "101 Perguntas sobre a fé católica", AppIconSlot.QUESTIONS, "nav_questions"),
    STUDY_DOCTRINE("Doctrina", "Doctrine", "Doutrina", AppIconSlot.STUDY_DOCTRINE, "nav_study_doctrine"),
    STUDY_MARY_JESUS("María y Jesús", "Mary & Jesus", "Maria e Jesus", AppIconSlot.MARY_JESUS, "nav_study_mary_jesus"),
    STUDY_HISTORY("Historia", "History", "História", AppIconSlot.HISTORY, "nav_study_history"),
    SAINTS("Santos", "Saints", "Santos", AppIconSlot.SAINTS, "nav_saints"),
    STUDY_ORDERS("Órdenes y oficios", "Orders & Offices", "Ordens e ofícios", AppIconSlot.ORDERS, "nav_study_orders"),
    SPIRITUAL_LIFE("Vida espiritual", "Spiritual Life", "Vida espiritual", AppIconSlot.JOURNAL, "nav_spiritual"),
    FIRST_FRIDAYS("Primeros viernes y sábados", "First Fridays and Saturdays", "Primeiras sextas-feiras e primeiros sábados", AppIconSlot.PATH, "nav_first_fridays"),
    MARTYROLOGY("Martirologio romano", "Roman Martyrology", "Martirológio Romano", AppIconSlot.SAINTS, "nav_martyrology"),
    CONFESSION("Confesión", "Confession", "Confissão", AppIconSlot.CONFESSION, "nav_confession"),
    PLANS("Planes de lectura", "Reading plans", "Planos de leitura", AppIconSlot.PLANS, "nav_plans"),
    SEARCH("Buscar", "Search", "Buscar", AppIconSlot.SEARCH, "nav_search"),
    REMINDERS("Recordatorios", "Reminders", "Lembretes", AppIconSlot.REMINDERS, "nav_reminders"),
    BEGINNER("Primeros pasos", "Start here", "Primeiros passos", AppIconSlot.BEGINNER, "nav_beginner"),
    LICENSES("Licencias", "Licenses", "Licenças", AppIconSlot.LICENSES, "settings_licenses"),
    BIBLE_VERSIONS("Versiones", "Versions", "Versões", AppIconSlot.BIBLE_VERSIONS, "nav_bible_versions"),
    BOOKMARKS("Mis marcadores", "My bookmarks", "Meus marcadores", AppIconSlot.BOOKMARKS, "nav_bookmarks"),
    TUTORIAL_TEXT("Tutorial en texto", "Written tutorial", "Tutorial em texto", AppIconSlot.BEGINNER, "nav_tutorial_text"),
    TUTORIAL_GUIDED("Tutorial interactivo", "Interactive tutorial", "Tutorial interativo", AppIconSlot.BEGINNER, "nav_tutorial_guided"),
    TUTORIAL_VIDEO("Tutorial en video", "Video tutorial", "Tutorial em vídeo", AppIconSlot.BEGINNER, "nav_tutorial_video"),
    MORE("Explorar", "Explore", "Explorar", AppIconSlot.MORE, "nav_more");

    companion object {
        /**
         * The destinations «Mi camino» absorbed, and the section each one opens. They keep existing as names for deep
         * links, the global search, welcome suggestions and notices, but never as a screen of their own.
         */
        fun myPathSectionFor(destination: AppDestination): MyPathSection? = when (destination) {
            MY_PATH -> MyPathSection.HUB
            HABITS_VIRTUES -> MyPathSection.HABITS
            SPIRITUAL_LIFE -> MyPathSection.DIARY
            else -> null
        }

        /**
         * What the tab bar carries: five destinations, with [MY_PATH] between
         * [BIBLE] and [MORE]. Everything else is reached by pushing from a tab.
         */
        val tabs = listOf(HOME, PRAYERS, BIBLE, MY_PATH, MORE)
    }

    fun title(language: AppLanguage): String = when (language) {
        AppLanguage.ES -> titleEs
        AppLanguage.EN -> titleEn
        AppLanguage.PT -> titlePt
    }

    fun dockTitle(language: AppLanguage): String = if (this == MY_PATH) {
        when (language) {
            AppLanguage.ES -> title(language)
            AppLanguage.EN -> "Path"
            AppLanguage.PT -> "Rota"
        }
    } else title(language)

}

@Composable
fun MainApp(
    repository: CatholicDataRepository,
    dao: SanctaFidesDao,
    ttsManager: LiturgicalTtsManager,
    preferencesStore: UserPreferencesStore,
    preferences: UserPreferences,
    initialDestination: AppDestination = AppDestination.HOME,
    initialReminderId: String? = null,
    onReminderConsumed: () -> Unit = {},
    backupService: com.example.data.backup.BackupService? = null,
    onBackupRestored: () -> Unit = {}
) {
    val currentLanguage by repository.currentLanguage.collectAsState()
    val today by repository.currentDate.collectAsState()
    val activeCalendarRules by repository.calendarRules.collectAsState()
    val todayContent by repository.dailyContent.collectAsState()
    val todayReading = todayContent?.takeIf { it.date == today && it.language == currentLanguage && it.rules == activeCalendarRules }?.reading ?: repository.emptyMassReading(today)
    val todayLiturgy = todayContent?.takeIf { it.date == today && it.language == currentLanguage && it.rules == activeCalendarRules }?.liturgicalDay ?: repository.getLiturgicalDay(today, includeText = false)
    // Bundled saint while the feed loads, then the feed's saint for today.
    val saintOfTheDay by repository.saintOfTheDayFlow.collectAsState()
    // A real back stack, saved across rotation and process death: pushing
    // from a pushed screen (101 Questions → Catechism) pops back to it, and
    // the tab bar highlights the tab at the bottom of the stack.
    var currentName by rememberSaveable {
        mutableStateOf(if (AppDestination.myPathSectionFor(initialDestination) != null) AppDestination.MY_PATH.name else initialDestination.name)
    }
    var myPathSection by rememberSaveable {
        mutableStateOf((AppDestination.myPathSectionFor(initialDestination) ?: MyPathSection.HUB).name)
    }
    var stackNames by rememberSaveable {
        mutableStateOf(if (initialDestination in AppDestination.tabs) ""
            else if (AppDestination.myPathSectionFor(initialDestination) != null) AppDestination.MY_PATH.name
            else AppDestination.MORE.name)
    }
    // A stored name of an absorbed destination is the hub: «Mi camino» is the only screen they have.
    fun screenOf(name: String) = AppDestination.valueOf(name).let { if (AppDestination.myPathSectionFor(it) != null) AppDestination.MY_PATH else it }
    val current = screenOf(currentName)
    val screenStateHolder = rememberSaveableStateHolder()
    val stack = stackNames.split(',').filter { it.isNotEmpty() }.map { screenOf(it) }
    val origin = stack.firstOrNull { it in AppDestination.tabs }
        ?: if (current in AppDestination.tabs) current else AppDestination.MORE
    // Deep links that only the global search sets. Every other way into a screen must start from none, so
    // they are cleared by each navigation helper before it (optionally) sets one.
    var searchEntryId by rememberSaveable { mutableIntStateOf(0) }
    var saintsInitialKey by rememberSaveable { mutableStateOf<String?>(null) }
    var studyInitialEntry by rememberSaveable { mutableStateOf<String?>(null) }
    var prayersInitialNovenaId by rememberSaveable { mutableStateOf<String?>(null) }
    var prayersInitialNovenaDay by rememberSaveable { mutableStateOf<Int?>(null) }
    var bookmarkReaderEntryId by rememberSaveable { mutableIntStateOf(0) }
    var bibleInitialLesson by rememberSaveable { mutableStateOf<String?>(null) }
    var plansInitialId by rememberSaveable { mutableStateOf<String?>(null) }
    // A welcome suggestion's «Evangelio de hoy»: a fresh request number per tap (0 = none), consumed once by the Mass page.
    var bibleGospelRequest by rememberSaveable { mutableIntStateOf(0) }
    var bibleGospelRequests by rememberSaveable { mutableIntStateOf(0) }
    fun clearSearchLinks() {
        saintsInitialKey = null; studyInitialEntry = null; prayersInitialNovenaId = null; prayersInitialNovenaDay = null
        bibleInitialLesson = null; plansInitialId = null; bibleGospelRequest = 0
    }
    // «Mi camino»: the section on show, the Practices page a deep link opens (0 = the list, 1 quiz, 2 Stations, 3 chant),
    // whether the reader came down from the hub (back returns to it) or arrived by a link (back leaves to the caller),
    // and ids that give every arrival (entryId) and every hub choice (sectionId) a fresh first page.
    var spiritualLifeInitialTab by rememberSaveable { mutableIntStateOf(0) }
    var myPathFromHub by rememberSaveable { mutableStateOf(AppDestination.myPathSectionFor(initialDestination) != null) }
    var myPathEntryId by rememberSaveable { mutableIntStateOf(0) }
    var myPathSectionId by rememberSaveable { mutableIntStateOf(0) }
    var myPathTemptationEntry by rememberSaveable { mutableStateOf(TemptationEntry.OVERVIEW) }
    fun enterMyPath(
        section: MyPathSection,
        practicesTab: Int = 0,
        backToHub: Boolean = false,
        temptationEntry: TemptationEntry = TemptationEntry.OVERVIEW
    ) {
        if (current != AppDestination.MY_PATH) screenStateHolder.removeState("${AppDestination.MY_PATH.name}:$myPathEntryId")
        myPathSection = section.name
        myPathTemptationEntry = temptationEntry
        spiritualLifeInitialTab = practicesTab
        // Deep links, search, notifications and onboarding land on the tab and
        // go back to the hub; Home's own shortcuts keep their old back target.
        myPathFromHub = backToHub
        myPathEntryId++
        myPathSectionId++
    }
    fun go(destination: AppDestination) {
        // Hábitos y Virtudes and Vida espiritual are sections of «Mi camino» now; opening either by name lands there.
        val absorbed = AppDestination.myPathSectionFor(destination)
        if (absorbed != null && destination != AppDestination.MY_PATH) enterMyPath(absorbed, backToHub = true)
        val target = if (absorbed != null) AppDestination.MY_PATH else destination
        if (target == current) return
        clearSearchLinks()
        stackNames = if (target in AppDestination.tabs) "" else (stack + current).joinToString(",") { it.name }
        currentName = target.name
    }
    fun openHabits(temptations: Boolean = false) {
        enterMyPath(if (temptations) MyPathSection.TEMPTATIONS else MyPathSection.HABITS)
        go(AppDestination.MY_PATH)
    }
    /** Home's shortcuts: 0 the journal, 1 the faith quiz, 2 the Way of the Cross, 3 Gregorian chant. */
    fun openSpiritual(tab: Int) {
        enterMyPath(if (tab == 0) MyPathSection.DIARY else MyPathSection.PRACTICES, practicesTab = tab)
        go(AppDestination.MY_PATH)
    }
    var doctrineInitialEntry by rememberSaveable { mutableStateOf<String?>(null) }
    var bibleInitialTab by rememberSaveable { mutableIntStateOf(0) }
    // Deep-link state: set by onOpenBible/onOpenCatechism (Doctrine screen
    // calls these once it exposes them), consumed as the initial params of
    // BibleScreen/CatechismScreen.
    var bibleInitialBook by rememberSaveable { mutableStateOf<String?>(null) }
    var bibleInitialChapter by rememberSaveable { mutableStateOf<Int?>(null) }
    var bibleInitialVerse by rememberSaveable { mutableStateOf<Int?>(null) }
    var bibleBeforeBookmarks by rememberSaveable { mutableStateOf(arrayListOf<String?>()) }
    var catechismInitialParagraph by rememberSaveable { mutableStateOf<Int?>(null) }
    var catechismBeforeBookmarks by rememberSaveable { mutableStateOf<Int?>(null) }
    var catechismEntryId by rememberSaveable { mutableIntStateOf(0) }
    fun resetCatechismEntry() {
        screenStateHolder.removeState("${AppDestination.CATECHISM.name}:$catechismEntryId")
        catechismEntryId++
    }
    fun openCatechismIndex() {
        resetCatechismEntry()
        catechismInitialParagraph = null
        go(AppDestination.CATECHISM)
    }
    val onOpenBible: (bookId: String, chapter: Int, verseStart: Int?) -> Unit =
        { bookId, chapter, verseStart ->
            clearSearchLinks()
            bibleInitialBook = bookId
            bibleInitialChapter = chapter
            bibleInitialVerse = verseStart
            bibleInitialTab = 0
            // References are contextual pushes, even though Read is also a tab.
            stackNames = (stack + current).joinToString(",") { it.name }
            currentName = AppDestination.BIBLE.name
        }
    val onOpenCatechism: (paragraph: Int) -> Unit = { paragraph ->
        // A fresh numbered reference must open that paragraph, not restore the
        // page reached on a previous visit. A bookmark reader already has its own key.
        if (current != AppDestination.BOOKMARKS && current != AppDestination.CATECHISM) {
            resetCatechismEntry()
        }
        catechismInitialParagraph = paragraph
        // Preserve the calling question, lesson or plan's deep-link state.
        if (current != AppDestination.CATECHISM) {
            stackNames = (stack + current).joinToString(",") { it.name }
            currentName = AppDestination.CATECHISM.name
        }
    }
    var prayersInitialPrayerId by rememberSaveable { mutableStateOf<String?>(null) }
    var prayersBeforeBookmarks by rememberSaveable { mutableStateOf<Bundle?>(null) }
    var prayersInitialTab by rememberSaveable { mutableIntStateOf(0) }
    var prayersInitialNightTab by rememberSaveable { mutableIntStateOf(0) }
    // Deep link from Home's "Pregunta del día": the 0-based index of the
    // question whose answer opens directly (DoctrineAndHistoryScreen
    // initialQuestionIndex). Cleared on the next direct nav.
    var questionsInitialIndex by rememberSaveable { mutableStateOf<Int?>(null) }
    var rosaryInitialTab by rememberSaveable { mutableIntStateOf(0) }
    var rosaryEntryId by rememberSaveable { mutableIntStateOf(0) }
    fun openRosary(tab: Int, preserveNovenaContext: Boolean = false) {
        if (current != AppDestination.ROSARY) screenStateHolder.removeState("${AppDestination.ROSARY.name}:$rosaryEntryId")
        rosaryInitialTab = tab
        // A new entry loads both latest prayer positions from the shared
        // durable session, rather than restoring an older per-devotion copy.
        rosaryEntryId++
        if (preserveNovenaContext && current == AppDestination.PRAYERS) {
            // Do not clear deep-link fields: they are part of the reader's saved-state key.
            stackNames = (stack + current).joinToString(",") { it.name }
            currentName = AppDestination.ROSARY.name
        } else go(AppDestination.ROSARY)
    }
    // Home's "Santuarios" tile opens Calendar & Shrines on its shrines tab
    // (PilgrimageAndHabitsScreen initialTab); every other entry opens the calendar.
    var pilgrimageInitialTab by rememberSaveable { mutableIntStateOf(0) }
    fun prayersStateKey() =
        "${AppDestination.PRAYERS.name}:$prayersInitialTab:$prayersInitialPrayerId:$prayersInitialNightTab:$prayersInitialNovenaId:$prayersInitialNovenaDay"
    /**
     * A link into Orar (a prayer, the Morning segment or a night office) arrives on a fresh page: the state
     * saved by an earlier visit to the same link (a prayer already consumed, a night office closed) must not
     * turn the second tap into the list.
     */
    fun openPrayersLink(segment: Int, prayerId: String? = null, nightOffice: Int = 0) {
        prayersInitialPrayerId = prayerId
        prayersInitialTab = segment
        prayersInitialNightTab = nightOffice
        if (current != AppDestination.PRAYERS) {
            clearSearchLinks()
            screenStateHolder.removeState(prayersStateKey())
        }
        go(AppDestination.PRAYERS)
    }
    val onOpenPrayer: (prayerId: String) -> Unit = { prayerId ->
        openPrayersLink(com.example.ui.screens.PrayersSegment.PRAYERS, prayerId = prayerId)
    }
    val openMorningPrayers: () -> Unit = { openPrayersLink(com.example.ui.screens.PrayersSegment.MORNING) }
    /** Orar › Noche on [office] (0 Compline, 1 Examen, 2 the traditional night ritual). */
    val openNightPrayers: (office: Int) -> Unit = { office ->
        openPrayersLink(com.example.ui.screens.PrayersSegment.NIGHT, nightOffice = office)
    }
    // Global search. It opens with an empty field every time (a new entry id drops the saved state of the last
    // visit); coming back from a result keeps the query. Results open the app's own screens; a screen that is
    // also a tab is pushed on top of the search, so back returns to the results.
    fun openSearch() {
        if (current != AppDestination.SEARCH) screenStateHolder.removeState("${AppDestination.SEARCH.name}:$searchEntryId")
        searchEntryId++
        go(AppDestination.SEARCH)
    }
    fun pushOnSearch(destination: AppDestination) {
        clearSearchLinks()
        AppDestination.myPathSectionFor(destination)?.let {
            myPathSection = it.name
            myPathTemptationEntry = TemptationEntry.OVERVIEW
            myPathFromHub = true
            myPathSectionId++
        }
        stackNames = (stack + current).joinToString(",") { it.name }
        currentName = destination.name
    }
    fun openBookmark(reference: ReadingReference) {
        screenStateHolder.removeState("bookmark-reader:$bookmarkReaderEntryId")
        bookmarkReaderEntryId++
        when (reference) {
            is ReadingReference.Bible -> onOpenBible(reference.bookId, reference.chapter, reference.verse)
            is ReadingReference.Catechism -> onOpenCatechism(reference.paragraph)
            is ReadingReference.Prayer -> {
                pushOnSearch(AppDestination.PRAYERS)
                prayersInitialTab = 0
                prayersInitialNightTab = 0
                prayersInitialPrayerId = reference.prayerId
            }
            is ReadingReference.Novena -> {
                pushOnSearch(AppDestination.PRAYERS)
                prayersInitialTab = 1
                prayersInitialNightTab = 0
                prayersInitialPrayerId = null
                prayersInitialNovenaId = reference.novenaId
                prayersInitialNovenaDay = reference.day
            }
        }
    }

    fun openSection(destination: AppDestination) {
        when (destination) {
            AppDestination.ROSARY -> openRosary(0)
            AppDestination.CATECHISM -> openCatechismIndex()
            // Search results arrive here: the section is on the tab and back returns to its hub.
            AppDestination.HABITS_VIRTUES -> { enterMyPath(MyPathSection.HABITS, backToHub = true); go(AppDestination.MY_PATH) }
            AppDestination.SPIRITUAL_LIFE -> { enterMyPath(MyPathSection.DIARY, backToHub = true); go(AppDestination.MY_PATH) }
            AppDestination.MY_PATH -> { enterMyPath(MyPathSection.HUB); go(AppDestination.MY_PATH) }
            AppDestination.BIBLE -> {
                bibleInitialBook = null; bibleInitialChapter = null; bibleInitialVerse = null; bibleInitialTab = 0
                pushOnSearch(destination)
            }
            AppDestination.PRAYERS -> {
                prayersInitialPrayerId = null; prayersInitialTab = 0; prayersInitialNightTab = 0
                pushOnSearch(destination)
            }
            else -> {
                if (destination == AppDestination.QUESTIONS) questionsInitialIndex = null
                if (destination == AppDestination.PILGRIMAGE_HABITS) pilgrimageInitialTab = 0
                if (destination == AppDestination.DOCTRINE) doctrineInitialEntry = null
                go(destination)
            }
        }
    }
    /**
     * «Para ti hoy» and its «Ver todo» sheet, on Home. The suggestion's typed target decides where it lands: one prayer, the
     * Gospel of the day's Mass, or its whole screen as the search opens it. A screen that is also a tab is pushed on Home and
     * «Mi camino» sections are entered as Home's own shortcuts enter them, so Back returns to Home.
     */
    fun openSuggestion(suggestion: com.example.data.repository.OnboardingSuggestion) {
        val item = com.example.ui.screens.destinationOf(suggestion)?.let { com.example.ui.screens.ForYouItem(suggestion, it) } ?: return
        when (val route = com.example.ui.screens.suggestionRoute(item) { id -> repository.vaticanPrayers.any { it.id == id } }) {
            is com.example.ui.screens.SuggestionRoute.Prayer -> {
                pushOnSearch(AppDestination.PRAYERS)
                prayersInitialTab = 0; prayersInitialNightTab = 0
                prayersInitialPrayerId = route.id
                // A fresh page: the state an earlier visit left under this link must not turn the tap into the list.
                screenStateHolder.removeState(prayersStateKey())
            }
            com.example.ui.screens.SuggestionRoute.DailyGospel -> {
                pushOnSearch(AppDestination.BIBLE)
                bibleInitialBook = null; bibleInitialChapter = null; bibleInitialVerse = null; bibleInitialTab = 1
                bibleGospelRequests++
                bibleGospelRequest = bibleGospelRequests
            }
            is com.example.ui.screens.SuggestionRoute.Section -> when (route.destination) {
                AppDestination.HABITS_VIRTUES -> openHabits()
                AppDestination.SPIRITUAL_LIFE -> openSpiritual(0)
                else -> openSection(route.destination)
            }
        }
    }
    fun openFromSearch(target: SearchTarget) {
        when (target) {
            is SearchTarget.Prayer -> {
                prayersInitialTab = 0; prayersInitialNightTab = 0
                pushOnSearch(AppDestination.PRAYERS)
                prayersInitialPrayerId = target.id
            }
            is SearchTarget.Novena -> {
                prayersInitialPrayerId = null; prayersInitialTab = 1; prayersInitialNightTab = 0
                pushOnSearch(AppDestination.PRAYERS)
                prayersInitialNovenaId = target.id
            }
            is SearchTarget.Saint -> { go(AppDestination.SAINTS); saintsInitialKey = target.key }
            is SearchTarget.Devotion -> { go(AppDestination.STUDY_MARY_JESUS); studyInitialEntry = "devotion:${target.id}" }
            is SearchTarget.Order -> { go(AppDestination.STUDY_ORDERS); studyInitialEntry = "order:${target.index}" }
            is SearchTarget.Office -> { go(AppDestination.STUDY_ORDERS); studyInitialEntry = "office:${target.index}" }
            is SearchTarget.Question -> {
                questionsInitialIndex = null
                go(AppDestination.QUESTIONS)
                studyInitialEntry = "qa:${target.index}"
            }
            is SearchTarget.Lesson -> {
                bibleInitialBook = null; bibleInitialChapter = null; bibleInitialVerse = null; bibleInitialTab = 3
                pushOnSearch(AppDestination.BIBLE)
                bibleInitialLesson = target.lessonId
            }
            is SearchTarget.Catechism -> onOpenCatechism(target.paragraph)
            is SearchTarget.Bible -> onOpenBible(target.bookId, target.chapter, target.verse)
            is SearchTarget.Plan -> { go(AppDestination.PLANS); plansInitialId = target.planId }
            is SearchTarget.Section -> openSection(AppDestination.valueOf(target.destination))
        }
    }
    var showLanguageSelector by remember { mutableStateOf(false) }
    var showCalendarRules by remember { mutableStateOf(false) }
    var showBackup by rememberSaveable { mutableStateOf(false) }
    var showErrorReport by rememberSaveable { mutableStateOf(false) }
    var showAppUpdate by rememberSaveable { mutableStateOf(false) }
    val updateContext = androidx.compose.ui.platform.LocalContext.current
    val noticeStore = remember(updateContext.applicationContext) {
        com.example.data.notices.NoticeStore(updateContext.applicationContext)
    }
    val noticeSettings by noticeStore.settings.collectAsState(initial = null)
    // Reconcile after any progress write, including backup restore and commands
    // that finish after the person leaves the tracking screen.
    LaunchedEffect(preferencesStore, noticeStore) {
        preferencesStore.firstMonthSeries.distinctUntilChanged().collect {
            try {
                if (noticeStore.settings.first().pref(com.example.data.notices.NoticeType.FIRST_FRIDAY_SATURDAY).enabled)
                    kotlinx.coroutines.withTimeout(10_000) {
                        com.example.data.notices.NoticeScheduler.scheduleEnabled(updateContext.applicationContext, noticeStore)
                    }
            } catch (e: kotlinx.coroutines.CancellationException) {
                if (e !is kotlinx.coroutines.TimeoutCancellationException) throw e
                com.example.data.diagnostics.AppLog.failure(com.example.data.diagnostics.LogEvent.REMINDER_SCHEDULE, e)
            } catch (e: Exception) {
                com.example.data.diagnostics.AppLog.failure(com.example.data.diagnostics.LogEvent.REMINDER_SCHEDULE, e)
            }
        }
    }
    val updateSupported = remember { com.example.data.update.AppUpdater.isSupported(updateContext) }
    val updateAvailable by com.example.data.update.AppUpdater.available.collectAsState()
    LaunchedEffect(Unit) { com.example.data.update.AppUpdater.onLaunch(updateContext) }
    var showPreferenceRecovery by remember { mutableStateOf(false) }
    val preferenceWrites = com.example.data.persistence.PersonalDataCommands.states.collectAsState()
    // The shell shows only failures. Read through a derived value, an ordinary save (saving, then
    // saved) leaves the shell alone; with the switch off the whole map is read here, as before.
    val writeFailures = remember { derivedStateOf(structuralEqualityPolicy()) { writeFailuresOf(preferenceWrites.value) } }
    val (failedPreferenceKeys, preferenceFailureRevision) =
        if (com.example.ui.design.UiPerf.narrowWriteStatusReads) writeFailures.value else writeFailuresOf(preferenceWrites.value)
    LaunchedEffect(preferences.storageAvailable, preferenceFailureRevision) {
        if (!preferences.storageAvailable || failedPreferenceKeys.isNotEmpty()) showPreferenceRecovery = true
    }
    // Local counter only (F2C): how often the shell itself recomposes.
    SideEffect { com.example.ui.design.UiPerf.shellCompositions.incrementAndGet() }
    var showCustomizerModal by remember { mutableStateOf(false) }
    var showFontPicker by remember { mutableStateOf(false) }
    var showJourneyChoice by rememberSaveable { mutableStateOf(false) }
    val journey by com.example.ui.screens.rememberJourney()
    val tutorialContext = androidx.compose.ui.platform.LocalContext.current
    /** The tutorial's «Abrir en la app»: the screen named by the topic, pushed so that Back returns to the lesson. */
    fun openFromTutorial(target: String) {
        val name = target.substringBefore(':')
        val part = target.substringAfter(':', "")
        when (name) {
            "ORATORY" -> com.example.ui.screens.openOratory(tutorialContext, currentLanguage)
            "ROSARY" -> openRosary(0)
            "CATECHISM" -> openCatechismIndex()
            "SEARCH" -> openSearch()
            "PRAYERS" -> {
                pushOnSearch(AppDestination.PRAYERS)
                prayersInitialPrayerId = null; prayersInitialNightTab = 0; prayersInitialTab = part.toIntOrNull() ?: 0
                screenStateHolder.removeState(prayersStateKey())
            }
            "BIBLE" -> {
                pushOnSearch(AppDestination.BIBLE)
                bibleInitialBook = null; bibleInitialChapter = null; bibleInitialVerse = null
                bibleInitialTab = when (part) { "1" -> 1; "2" -> 3; else -> 0 }
                screenStateHolder.removeState("${AppDestination.BIBLE.name}:$bibleInitialTab:$bibleInitialBook:$bibleInitialChapter:$bibleInitialVerse:$bibleInitialLesson")
            }
            "MY_PATH" -> {
                enterMyPath(MyPathSection.entries.firstOrNull { it.name == part } ?: MyPathSection.HUB)
                clearSearchLinks()
                stackNames = (stack + current).joinToString(",") { it.name }
                currentName = AppDestination.MY_PATH.name
            }
            "PILGRIMAGE_HABITS" -> {
                screenStateHolder.removeState(name)
                pilgrimageInitialTab = part.toIntOrNull() ?: 0; go(AppDestination.PILGRIMAGE_HABITS)
            }
            // A setting opens its own sheet over the lesson.
            "SETTINGS" -> when (part) {
                "APPEARANCE" -> showCustomizerModal = true
                "FONT" -> showFontPicker = true
                "PROFILE" -> showJourneyChoice = true
                "LANGUAGE" -> showLanguageSelector = true
                "CALENDAR" -> showCalendarRules = true
                "BACKUP" -> showBackup = true
                "UPDATES" -> showAppUpdate = true
                else -> showErrorReport = true
            }
            "HOME", "MORE" -> pushOnSearch(AppDestination.valueOf(name))
            else -> openSection(AppDestination.valueOf(name))
        }
    }

    // Screens the search can open by name; the titles are the destinations' own.
    val searchSections = remember(currentLanguage) {
        listOf(
            AppDestination.PRAYERS, AppDestination.ROSARY, AppDestination.BIBLE, AppDestination.PLANS, AppDestination.CATECHISM,
            AppDestination.QUESTIONS, AppDestination.SAINTS, AppDestination.STUDY_DOCTRINE, AppDestination.STUDY_MARY_JESUS,
            AppDestination.STUDY_HISTORY, AppDestination.STUDY_ORDERS, AppDestination.MY_PATH, AppDestination.HABITS_VIRTUES, AppDestination.SPIRITUAL_LIFE,
            AppDestination.CONFESSION, AppDestination.PARISHES, AppDestination.PILGRIMAGE_HABITS, AppDestination.REMINDERS,
            AppDestination.BEGINNER, AppDestination.TUTORIAL_TEXT, AppDestination.TUTORIAL_GUIDED, AppDestination.TUTORIAL_VIDEO
        ).map { SearchSection(it.name, it.title(currentLanguage)) }
    }
    val design = LocalAppDesign.current
    val wide = com.example.ui.design.appUsesNavigationRail()
    val columnMax = with(androidx.compose.ui.platform.LocalDensity.current) {
        (if (com.example.ui.design.appIsLandscapePhone() && design.isCatholic1) 4000.dp else if (com.example.ui.design.appIsLandscapePhone()) 680.dp else com.example.ui.design.appContentMaxWidth()).roundToPx()
    }
    val tabs = AppDestination.tabs
    val isPushed = stack.isNotEmpty() || current !in tabs
    val bookmarkNotices = remember(current, bookmarkReaderEntryId) { Channel<BookmarkNotice>(Channel.CONFLATED) }

    val navItems = tabs.map { destination ->
        val (resting, active) = AppIcons.pair(destination.iconSlot)
        AppNavItem(
            label = destination.dockTitle(currentLanguage),
            icon = resting,
            selectedIcon = active,
            tag = destination.tag
        )
    }

    // Popping a pushed screen returns to the tab it was opened from; popping
    // a non-Home tab returns to Home. System back and the top-bar back share
    // this so the two can never drift apart.
    fun pop() {
        val previous = stack.lastOrNull()
        if (previous != null) {
            if (previous == AppDestination.BOOKMARKS) screenStateHolder.removeState("bookmark-reader:$bookmarkReaderEntryId")
            if (current == AppDestination.BOOKMARKS && previous == AppDestination.BIBLE) {
                bibleInitialBook = bibleBeforeBookmarks.getOrNull(0)
                bibleInitialChapter = bibleBeforeBookmarks.getOrNull(1)?.toIntOrNull()
                bibleInitialVerse = bibleBeforeBookmarks.getOrNull(2)?.toIntOrNull()
                bibleInitialLesson = bibleBeforeBookmarks.getOrNull(3)
                bibleInitialTab = bibleBeforeBookmarks.getOrNull(4)?.toIntOrNull() ?: 0
                bibleBeforeBookmarks = arrayListOf()
            }
            if (current == AppDestination.BOOKMARKS && previous == AppDestination.CATECHISM) {
                catechismInitialParagraph = catechismBeforeBookmarks
                catechismBeforeBookmarks = null
            }
            if (current == AppDestination.BOOKMARKS && previous == AppDestination.PRAYERS) {
                prayersBeforeBookmarks?.let { entry ->
                    prayersInitialPrayerId = entry.getString("prayer")
                    prayersInitialNovenaId = entry.getString("novena")
                    prayersInitialNovenaDay = entry.getInt("day").takeIf { it > 0 }
                    prayersInitialTab = entry.getInt("tab")
                    prayersInitialNightTab = entry.getInt("night")
                }
                prayersBeforeBookmarks = null
            }
            stackNames = stack.dropLast(1).joinToString(",") { it.name }
            currentName = previous.name
        } else if (current != AppDestination.HOME) {
            go(AppDestination.HOME)
        }
    }

    fun openBookmarkList() {
        if (stack.lastOrNull() == AppDestination.BOOKMARKS) pop()
        else {
            if (current == AppDestination.BIBLE) {
                bibleBeforeBookmarks = arrayListOf(bibleInitialBook, bibleInitialChapter?.toString(),
                    bibleInitialVerse?.toString(), bibleInitialLesson, bibleInitialTab.toString())
            }
            if (current == AppDestination.CATECHISM) {
                catechismBeforeBookmarks = catechismInitialParagraph
                // Keep the question or lesson beneath the Catechism in the stack.
                stackNames = (stack + current).joinToString(",") { it.name }
                currentName = AppDestination.BOOKMARKS.name
                return
            }
            if (current == AppDestination.PRAYERS) {
                prayersBeforeBookmarks = Bundle().apply {
                    putString("prayer", prayersInitialPrayerId)
                    putString("novena", prayersInitialNovenaId)
                    putInt("day", prayersInitialNovenaDay ?: 0)
                    putInt("tab", prayersInitialTab)
                    putInt("night", prayersInitialNightTab)
                }
            }
            go(AppDestination.BOOKMARKS)
        }
    }

    fun openBibleDirectory() {
        if (stack.lastOrNull() == AppDestination.BIBLE && bibleBeforeBookmarks.getOrNull(0) == null &&
            bibleBeforeBookmarks.getOrNull(3) == null) pop()
        else {
            bibleInitialBook = null
            bibleInitialChapter = null
            bibleInitialVerse = null
            bibleInitialTab = 0
            go(AppDestination.BIBLE)
        }
    }

    // Hoisted above the scaffold so system back is honoured regardless of
    // which identity is in force or whether the scaffold content is composed.
    BackHandler(enabled = current != AppDestination.HOME) { pop() }

    val oratoryCompanion = com.example.ui.components.rememberOratoryCompanion()
    CompositionLocalProvider(
        com.example.ui.design.LocalPreferencesStore provides preferencesStore,
        com.example.ui.design.LocalHeaderGuest provides com.example.ui.components.rememberHeaderCandle(currentLanguage, oratoryCompanion),
        LocalBookmarkNotice provides { bookmarkNotices.trySend(it) }
    ) {
    AppScaffold(
        title = current.title(currentLanguage),
        navItems = navItems,
        selectedNavIndex = tabs.indexOf(if (isPushed) origin else current),
        onNavSelected = {
            val dest = tabs[it]
            // A reader opened from «Mis marcadores» must not survive a tab tap (critic, T-076 round 2, M8).
            if (stack.lastOrNull() == AppDestination.BOOKMARKS) {
                screenStateHolder.removeState("bookmark-reader:$bookmarkReaderEntryId")
                bookmarkReaderEntryId++
            }
            if (dest == AppDestination.BIBLE) {
                bibleInitialBook = null; bibleInitialChapter = null; bibleInitialVerse = null; bibleInitialTab = 0
            }
            if (dest == AppDestination.PRAYERS) {
                prayersInitialPrayerId = null; prayersInitialTab = 0; prayersInitialNightTab = 0
            }
            if (dest == AppDestination.MY_PATH) {
                // Tapping the tab again from inside a section returns to the hub.
                enterMyPath(MyPathSection.HUB)
            }
            clearSearchLinks()
            stackNames = ""
            currentName = dest.name
        },
        onBack = if (isPushed) ({ pop() }) else null,
        backLabel = if (isPushed) (stack.lastOrNull() ?: origin).title(currentLanguage) else null
        // Appearance and language are settings, listed under More, not two
        // glyphs floating over every screen.
    ) { innerPadding ->
        // Edge-to-edge: the scaffold draws the canvas, the floating dock and
        // an overlaid top bar; innerPadding is what clears the status bar
        // (plus the back row on a pushed screen) and the dock. Each screen
        // gets its own frame: a screen that calls AppEdgeToEdge() draws
        // from the top of the display to the bottom and pads itself with
        // those insets; any other screen is padded here.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clipToBounds()
        ) {
            AnimatedContent(
                targetState = current,
                transitionSpec = {
                    val motion = design.motion
                    // Enters are emphasised, exits are standard: M3's
                    // direction-aware pattern. Slides use a fraction of the
                    // width rather than full width so heavy scrollable
                    // screens animate without jank on low-end devices.
                    val enterSlide = tween<IntOffset>(motion.mediumMillis, easing = motion.emphasizedEasing)
                    val exitFade = tween<Float>(motion.fastMillis, easing = motion.standardEasing)
                    when {
                        initialState !in tabs && targetState in tabs -> {
                            // Pop: pushed screen leaves to the right, the
                            // origin tab returns from the left.
                            (slideInHorizontally(
                                initialOffsetX = { -it / 3 },
                                animationSpec = enterSlide
                            ) + fadeIn(exitFade)) togetherWith
                                (slideOutHorizontally(
                                    targetOffsetX = { it / 3 },
                                    animationSpec = enterSlide
                                ) + fadeOut(exitFade))
                        }
                        targetState !in tabs -> {
                            // Push: new screen arrives from the right over a
                            // screen that recedes to the left.
                            (slideInHorizontally(
                                initialOffsetX = { it / 3 },
                                animationSpec = enterSlide
                            ) + fadeIn(exitFade)) togetherWith
                                (slideOutHorizontally(
                                    targetOffsetX = { -it / 3 },
                                    animationSpec = enterSlide
                                ) + fadeOut(exitFade))
                        }
                        else -> {
                            // Tab switch: short directional glide in the
                            // direction of travel, never a full push, so
                            // sibling tabs read as peers rather than a stack.
                            val direction = (
                                tabs.indexOf(targetState) - tabs.indexOf(initialState)
                                ).coerceIn(-1, 1)
                            (slideInHorizontally(
                                initialOffsetX = { direction * it / 8 },
                                animationSpec = tween(motion.fastMillis, easing = motion.standardEasing)
                            ) + fadeIn(exitFade)) togetherWith
                                (slideOutHorizontally(
                                    targetOffsetX = { -direction * it / 8 },
                                    animationSpec = tween(motion.fastMillis, easing = motion.standardEasing)
                                ) + fadeOut(exitFade))
                        }
                    }
                },
                label = "screen_transition"
            ) { target ->
              SideEffect { if (target == current) com.example.ui.design.UiPerf.screenSlotCompositions.incrementAndGet() }
              val bookmarkState = remember(target, bookmarkReaderEntryId) {
                  if (target == current && stack.lastOrNull() == AppDestination.BOOKMARKS) "bookmark-reader:$bookmarkReaderEntryId"
                  else null
              }
              screenStateHolder.SaveableStateProvider(bookmarkState ?: when (target) {
                  AppDestination.BIBLE -> "${target.name}:$bibleInitialTab:$bibleInitialBook:$bibleInitialChapter:$bibleInitialVerse:$bibleInitialLesson"
                  AppDestination.PRAYERS -> prayersStateKey()
                  AppDestination.SEARCH -> "${target.name}:$searchEntryId"
                  AppDestination.SAINTS -> "${target.name}:$saintsInitialKey"
                  AppDestination.STUDY_MARY_JESUS, AppDestination.STUDY_ORDERS -> "${target.name}:$studyInitialEntry"
                  AppDestination.QUESTIONS -> "${target.name}:$questionsInitialIndex:$studyInitialEntry"
                  AppDestination.PLANS -> "${target.name}:$plansInitialId"
                  AppDestination.ROSARY -> "${target.name}:$rosaryEntryId"
                  AppDestination.MY_PATH -> "${target.name}:$myPathEntryId"
                  AppDestination.DOCTRINE -> "${target.name}:$doctrineInitialEntry"
                  AppDestination.CATECHISM -> "${target.name}:$catechismEntryId"
                  else -> target.name
              }) {
              val frame = remember(target) { ScreenFrame() }
              if (frame.insets != innerPadding) frame.insets = innerPadding
              CompositionLocalProvider(LocalScreenFrame provides frame) {
              Box(
                  Modifier
                      .fillMaxSize()
                      .layout { measurable, constraints ->
                          // Read in layout, so a screen that declares itself
                          // edge-to-edge while composing is right on its
                          // first frame.
                          val top = if (frame.edgeToEdge) 0 else innerPadding.calculateTopPadding().roundToPx()
                          val bottom = if (frame.edgeToEdge) 0 else innerPadding.calculateBottomPadding().roundToPx()
                          // On a wide window a page is a centred reading column,
                          // never stretched edge to edge; a screen that lays out
                          // its own panes opts out with AppFullWidth().
                          val width = if (wide && !frame.fullWidth) minOf(constraints.maxWidth, columnMax) else constraints.maxWidth
                          val inner = constraints.copy(
                              minWidth = width, maxWidth = width,
                              minHeight = (constraints.minHeight - top - bottom).coerceAtLeast(0),
                              maxHeight = (constraints.maxHeight - top - bottom).coerceAtLeast(0)
                          )
                          val placeable = measurable.measure(inner)
                          layout(constraints.maxWidth, constraints.maxHeight) { placeable.place((constraints.maxWidth - width) / 2, top) }
                      }
              ) {
                when (target) {
                    AppDestination.HOME -> HomeScreen(
                        calendarRules = activeCalendarRules,
                        dailyReading = todayReading,
                        verseOfTheDay = todayContent?.takeIf { it.date == today && it.language == currentLanguage && it.rules == activeCalendarRules }?.verse ?: repository.emptyVerseOfTheDay(),
                        saintOfTheDay = saintOfTheDay,
                        currentLanguage = currentLanguage,
                        alsoToday = remember(today, activeCalendarRules) {
                            com.example.data.repository.SaintsCatalog.default.alsoToday(
                                com.example.data.liturgy.LiturgicalCalendar.celebrationIdsOf(
                                    com.example.data.liturgy.LiturgicalCalendar.dayInfo(today, activeCalendarRules)))
                        },
                        onOpenSaint = { key -> go(AppDestination.SAINTS); saintsInitialKey = key },
                        liturgicalDay = todayLiturgy,
                        fridayPenance = noticeSettings?.fridayPenance ?: com.example.data.notices.FridayPenance.OFF,
                        obligationDays = noticeSettings?.obligationDays.orEmpty(),
                        obligationFollowTransfer = noticeSettings?.obligationFollowTransfer == true,
                        dao = dao,
                        catholicQuestions = repository.catholicQuestions,
                        onOpenQuestions = { index ->
                            questionsInitialIndex = index
                            go(AppDestination.QUESTIONS)
                        },
                        onOpenLanguageSelector = { showLanguageSelector = true },
                        onOpenAppearance = { showCustomizerModal = true },
                        onOpenFontPicker = { showFontPicker = true },
                        onNavigateToMore = { go(AppDestination.MORE) },
                        onOpenBeginner = { go(AppDestination.BEGINNER) },
                        onOpenSuggestion = { openSuggestion(it) },
                        onNavigateToHabits = { openHabits() },
                        onOpenTemptations = { openHabits(temptations = true) },
                        onOpenDailyVerse = { bookId, chapter, verseStart ->
                            repository.requestBibleEdition("bundled")
                            onOpenBible(bookId, chapter, verseStart)
                        },
                        dailyVerseCanonicalReference = com.example.data.verse.DailyVerseRotation.referenceFor(java.time.LocalDate.of(today.year, today.month, today.day)),
                        onNavigateToBible = {
                            bibleInitialBook = null
                            bibleInitialChapter = null
                            bibleInitialVerse = null
                            bibleInitialTab = 0
                            go(AppDestination.BIBLE)
                        },
                        onNavigateToMissal = {
                            bibleInitialBook = null
                            bibleInitialChapter = null
                            bibleInitialVerse = null
                            bibleInitialTab = 1
                            go(AppDestination.BIBLE)
                        },
                        onOpenCatechismParagraph = onOpenCatechism,
                        onNavigateToRosary = { openRosary(0) },
                        onNavigateToPrayers = {
                            // Orar's list, never the prayer a suggestion or a search opened last.
                            prayersInitialPrayerId = null; prayersInitialTab = 0; prayersInitialNightTab = 0
                            go(AppDestination.PRAYERS)
                        },
                        onNavigateToAngelus = { onOpenPrayer(SeasonalMarianPrayer.forDate(today).id) },
                        adventAntiphon = remember(today) { com.example.data.liturgy.AdventAntiphons.forDate(today, repository.vaticanPrayers) },
                        onOpenAdventAntiphons = { onOpenPrayer(com.example.data.liturgy.AdventAntiphons.PRAYER_ID) },
                        onOpenMartyrology = {
                            // Home names today's saints, so the reader never reopens on a day left from an earlier visit.
                            screenStateHolder.removeState(AppDestination.MARTYROLOGY.name)
                            go(AppDestination.MARTYROLOGY)
                        },
                        onNavigateToMorningPrayers = openMorningPrayers,
                        onNavigateToChaplet = {
                            openRosary(1)
                        },
                        onNavigateToOtherChaplet = { openRosary(2) },
                        onNavigateToNightPrayers = { openNightPrayers(2) },
                        onNavigateToPilgrimage = {
                            pilgrimageInitialTab = 0
                            go(AppDestination.PILGRIMAGE_HABITS)
                        },
                        onNavigateToShrines = {
                            pilgrimageInitialTab = 1
                            go(AppDestination.PILGRIMAGE_HABITS)
                        },
                        onNavigateToDoctrine = { doctrineInitialEntry = null; go(AppDestination.DOCTRINE) },
                        onNavigateToSpiritualLife = { openSpiritual(0) },
                        onNavigateToQuiz = { openSpiritual(1) },
                        onOpenReminders = { go(AppDestination.REMINDERS) },
                        onOpenSearch = { openSearch() },
                        onNavigateToChurches = { go(AppDestination.PARISHES) },
                        ttsManager = ttsManager
                    )

                    // «Mi camino» is the only screen of the three destinations; the sections reuse the screens
                    // Hábitos y Virtudes and Vida espiritual always had.
                    AppDestination.MY_PATH, AppDestination.HABITS_VIRTUES, AppDestination.SPIRITUAL_LIFE -> {
                        val section = MyPathSection.valueOf(myPathSection)
                        // Down from the hub, or arriving by link/search/onboarding, back
                        // returns to the hub; Home's shortcuts leave to Home.
                        AppBackHandler(enabled = myPathFromHub && section != MyPathSection.HUB) {
                            myPathSection = MyPathSection.HUB.name
                            myPathSectionId++
                        }
                        MyPathSwitcher(section, myPathSectionId) { shown ->
                            when (shown) {
                                MyPathSection.HUB -> MyPathHub(
                                    repository = repository,
                                    dao = dao,
                                    store = preferencesStore,
                                    language = currentLanguage,
                                    onOpenSection = { next ->
                                        myPathSection = next.name
                                        myPathTemptationEntry = TemptationEntry.OVERVIEW
                                        spiritualLifeInitialTab = 0
                                        myPathFromHub = true
                                        myPathSectionId++
                                    },
                                    onOpenConfession = { go(AppDestination.CONFESSION) },
                                    onOpenPlan = { id -> go(AppDestination.PLANS); plansInitialId = id },
                                    onOpenNovena = { id, day ->
                                        prayersInitialPrayerId = null; prayersInitialTab = 1; prayersInitialNightTab = 0
                                        pushOnSearch(AppDestination.PRAYERS)
                                        prayersInitialNovenaId = id
                                        prayersInitialNovenaDay = day
                                    },
                                    onOpenBookmarks = { go(AppDestination.BOOKMARKS) }
                                )

                                MyPathSection.HABITS, MyPathSection.TEMPTATIONS -> HabitsAndVirtuesScreen(
                                    repository = repository,
                                    dao = dao,
                                    ttsManager = ttsManager,
                                    onOpenPrayer = onOpenPrayer,
                                    initialOpenTemptations = shown == MyPathSection.TEMPTATIONS,
                                    initialTemptationEntry = myPathTemptationEntry,
                                    onTemptationEntryConsumed = { myPathTemptationEntry = TemptationEntry.OVERVIEW },
                                    onExitTemptations = if (shown == MyPathSection.TEMPTATIONS && myPathFromHub) ({
                                        myPathSection = MyPathSection.HUB.name
                                        myPathSectionId++
                                    }) else null,
                                    onOpenSinAndConfession = {
                                        doctrineInitialEntry = "grav:0"
                                        go(AppDestination.DOCTRINE)
                                    },
                                    onOpenPrayers = {
                                        prayersInitialPrayerId = null
                                        prayersInitialTab = 0
                                        go(AppDestination.PRAYERS)
                                    },
                                    onOpenRosary = { tab ->
                                        openRosary(tab)
                                    },
                                    onOpenMissal = {
                                        bibleInitialBook = null
                                        bibleInitialChapter = null
                                        bibleInitialVerse = null
                                        bibleInitialTab = 1
                                        go(AppDestination.BIBLE)
                                    },
                                    onOpenNight = openNightPrayers,
                                    onOpenReminders = { go(AppDestination.REMINDERS) }
                                )

                                MyPathSection.DIARY, MyPathSection.PRACTICES -> SpiritualLifeScreen(
                                    repository = repository,
                                    dao = dao,
                                    ttsManager = ttsManager,
                                    currentLanguage = currentLanguage,
                                    initialTab = if (shown == MyPathSection.PRACTICES) spiritualLifeInitialTab else 0,
                                    focus = if (shown == MyPathSection.PRACTICES) SpiritualFocus.PRACTICES else SpiritualFocus.JOURNAL,
                                    onOpenConfession = { go(AppDestination.CONFESSION) },
                                    onOpenFirstFridays = { go(AppDestination.FIRST_FRIDAYS) }
                                )

                                MyPathSection.BOUQUET -> com.example.ui.screens.SpiritualBouquetScreen(
                                    preferencesStore, currentLanguage, com.example.ui.screens.rememberToday(),
                                    listFrame = { LandscapeListColumn(it) }
                                )
                            }
                        }
                    }

                    AppDestination.FIRST_FRIDAYS -> LandscapeListColumn {
                        com.example.ui.screens.FirstFridaysScreen(
                            preferencesStore, currentLanguage, noticeSettings, onOpenReminders = { go(AppDestination.REMINDERS) }
                        )
                    }

                    AppDestination.BIBLE -> BibleScreen(
                        repository = repository,
                        currentLanguage = currentLanguage,
                        dao = dao,
                        ttsManager = ttsManager,
                        onExitContext = if (stack.isNotEmpty() && (bibleInitialBook != null || bibleInitialLesson != null)) ({ pop() }) else null,
                        initialMainTab = bibleInitialTab,
                        initialBookId = bibleInitialBook,
                        initialChapter = bibleInitialChapter,
                        initialVerseStart = bibleInitialVerse,
                        onOpenCatechism = onOpenCatechism,
                        initialLessonId = bibleInitialLesson,
                        gospelRequest = bibleGospelRequest,
                        onOpenBookmarks = ::openBookmarkList
                    )

                    AppDestination.BOOKMARKS -> ReadingBookmarksScreen(
                        preferencesStore, repository, currentLanguage, ::openBookmark, ::openBibleDirectory
                    )

                    AppDestination.BIBLE_VERSIONS -> BibleScreen(
                        repository = repository,
                        currentLanguage = currentLanguage,
                        dao = dao,
                        ttsManager = ttsManager,
                        initialMainTab = 2,
                        onExitContext = { pop() }
                    )

                    AppDestination.CATECHISM -> CatechismScreen(
                        repository = repository,
                        currentLanguage = currentLanguage,
                        initialParagraph = catechismInitialParagraph,
                        onExitContext = if (stack.isNotEmpty() && catechismInitialParagraph != null) ({ pop() }) else null,
                        onOpenBible = onOpenBible
                    )

                    AppDestination.ROSARY -> RosaryScreen(
                        repository = repository,
                        ttsManager = ttsManager,
                        currentLanguage = currentLanguage,
                        initialTab = rosaryInitialTab,
                        onOpenChaplets = {
                            // Pushed, so Back returns to the prayer in progress.
                            pushOnSearch(AppDestination.PRAYERS)
                            prayersInitialPrayerId = null; prayersInitialNightTab = 0
                            prayersInitialTab = com.example.ui.screens.PrayersSegment.CHAPLETS
                            screenStateHolder.removeState(prayersStateKey())
                        }
                    )

                    AppDestination.PRAYERS -> PrayersAndNovenasScreen(
                        repository = repository,
                        ttsManager = ttsManager,
                        currentLanguage = currentLanguage,
                        dao = dao,
                        initialPrayerId = prayersInitialPrayerId,
                        initialNovenaId = prayersInitialNovenaId,
                        initialNovenaDay = prayersInitialNovenaDay,
                        initialTab = prayersInitialTab,
                        initialNightOfficeTab = prayersInitialNightTab,
                        onOpenRosary = { openRosary(0) },
                        onOpenNovenaRosary = { openRosary(0, preserveNovenaContext = true) },
                        onOpenNovenaChaplet = { openRosary(1, preserveNovenaContext = true) },
                        onOpenGuidedChaplet = { openRosary(1) },
                        onOpenChapletById = { id -> com.example.ui.screens.ChapletLaunch.request(id); openRosary(2) },
                        onExitContext = if (stack.lastOrNull() in setOf(AppDestination.SEARCH, AppDestination.MY_PATH, AppDestination.BOOKMARKS, AppDestination.HOME, AppDestination.SAINTS)) ({ pop() }) else null,
                        onOpenConfession = { go(AppDestination.CONFESSION) },
                        onOpenTemptationGuides = {
                            // A03 (V01): Back from Tentaciones returns to Orar, where the person came from, not to a hub never opened.
                            enterMyPath(MyPathSection.TEMPTATIONS, backToHub = false)
                            go(AppDestination.MY_PATH)
                        }
                    )

                    AppDestination.PILGRIMAGE_HABITS -> LandscapeListColumn {
                        PilgrimageAndHabitsScreen(
                            repository = repository,
                            currentLanguage = currentLanguage,
                            initialTab = pilgrimageInitialTab,
                            fridayPenance = noticeSettings?.fridayPenance ?: com.example.data.notices.FridayPenance.OFF
                        )
                    }

                    AppDestination.DOCTRINE -> DoctrineAndHistoryScreen(
                        repository = repository,
                        ttsManager = ttsManager,
                        currentLanguage = currentLanguage,
                        initialTopTab = 0,
                        initialEntry = doctrineInitialEntry,
                        showTabs = false,
                        onOpenBible = onOpenBible,
                        onOpenCatechism = onOpenCatechism,
                        onOpenPrayer = onOpenPrayer
                    )

                    AppDestination.STUDY_DOCTRINE -> DoctrineAndHistoryScreen(
                        repository = repository,
                        ttsManager = ttsManager,
                        currentLanguage = currentLanguage,
                        initialTopTab = 0,
                        showTabs = false,
                        onOpenBible = onOpenBible,
                        onOpenCatechism = onOpenCatechism,
                        onOpenPrayer = onOpenPrayer
                    )

                    AppDestination.STUDY_MARY_JESUS -> DoctrineAndHistoryScreen(
                        repository = repository,
                        ttsManager = ttsManager,
                        currentLanguage = currentLanguage,
                        initialTopTab = 1,
                        initialEntry = studyInitialEntry,
                        showTabs = false,
                        onOpenBible = onOpenBible,
                        onOpenCatechism = onOpenCatechism,
                        onOpenPrayer = onOpenPrayer,
                        onOpenFirstFridays = { go(AppDestination.FIRST_FRIDAYS) }
                    )

                    AppDestination.STUDY_HISTORY -> DoctrineAndHistoryScreen(
                        repository = repository,
                        ttsManager = ttsManager,
                        currentLanguage = currentLanguage,
                        initialTopTab = 2,
                        showTabs = false,
                        onOpenBible = onOpenBible,
                        onOpenCatechism = onOpenCatechism,
                        onOpenPrayer = onOpenPrayer
                    )

                    AppDestination.STUDY_ORDERS -> DoctrineAndHistoryScreen(
                        repository = repository,
                        ttsManager = ttsManager,
                        currentLanguage = currentLanguage,
                        initialTopTab = 4,
                        initialEntry = studyInitialEntry,
                        showTabs = false,
                        onOpenBible = onOpenBible,
                        onOpenCatechism = onOpenCatechism,
                        onOpenPrayer = onOpenPrayer
                    )

                    AppDestination.SAINTS -> com.example.ui.screens.SaintsScreen(
                        currentLanguage, ttsManager = ttsManager, initialKey = saintsInitialKey,
                        prayers = repository.vaticanPrayers,
                        onOpenPrayer = { id ->
                            // Push even though Orar is a tab. Preserve the origin key for the
                            // Saints SaveableStateProvider and discard only the consumed prayer.
                            prayersInitialPrayerId = id
                            prayersInitialTab = com.example.ui.screens.PrayersSegment.PRAYERS
                            prayersInitialNightTab = 0
                            prayersInitialNovenaId = null
                            prayersInitialNovenaDay = null
                            screenStateHolder.removeState(prayersStateKey())
                            stackNames = (stack + current).joinToString(",") { it.name }
                            currentName = AppDestination.PRAYERS.name
                        },
                        onExitContext = if (stack.lastOrNull() in setOf(AppDestination.SEARCH, AppDestination.HOME) && saintsInitialKey != null) ({ pop() }) else null
                    )

                    AppDestination.PARISHES -> LandscapeListColumn {
                        ParishFinderScreen(
                            repository = repository,
                            currentLanguage = currentLanguage
                        )
                    }

                    AppDestination.CHURCHES_NEWS -> DoctrineAndHistoryScreen(
                        repository = repository,
                        ttsManager = ttsManager,
                        currentLanguage = currentLanguage,
                        initialTopTab = 5,
                        showTabs = false,
                        onOpenBible = onOpenBible,
                        onOpenCatechism = onOpenCatechism,
                        onOpenPrayer = onOpenPrayer
                    )

                    AppDestination.QUESTIONS -> DoctrineAndHistoryScreen(
                        repository = repository,
                        ttsManager = ttsManager,
                        currentLanguage = currentLanguage,
                        initialTopTab = 3,
                        showTabs = false,
                        initialQuestionIndex = questionsInitialIndex,
                        initialEntry = studyInitialEntry,
                        onOpenBible = onOpenBible,
                        onOpenCatechism = onOpenCatechism,
                        onOpenPrayer = onOpenPrayer
                    )

                    AppDestination.CONFESSION -> com.example.ui.confession.ConfessionRoute(
                        preferencesStore, currentLanguage, active = current == AppDestination.CONFESSION
                    )

                    AppDestination.PLANS -> com.example.ui.screens.ReadingPlansRoute(
                        store = preferencesStore,
                        repository = repository,
                        language = currentLanguage,
                        onOpenBible = onOpenBible,
                        onOpenCatechism = onOpenCatechism,
                        initialPlanId = plansInitialId,
                        onExitContext = if ((stack.lastOrNull() == AppDestination.SEARCH || stack.lastOrNull() == AppDestination.MY_PATH) && plansInitialId != null) ({ pop() }) else null
                    )

                    AppDestination.SEARCH -> {
                        val search = remember(repository, searchSections) { GlobalSearch(repository, searchSections) }
                        com.example.ui.screens.SearchScreen(currentLanguage, search, onOpen = { openFromSearch(it) })
                    }

                    AppDestination.REMINDERS -> RemindersScreen(
                        repository = repository,
                        onBack = { pop() },
                        focusNotice = if (stack.lastOrNull() == AppDestination.FIRST_FRIDAYS)
                            com.example.data.notices.NoticeType.FIRST_FRIDAY_SATURDAY else null
                    )

                    AppDestination.BEGINNER -> LandscapeListColumn {
                        com.example.ui.screens.BeginnerJourneyScreen(
                            currentLanguage = currentLanguage,
                            onOpenBible = { onOpenBible("joh", 1, 35) },
                            onOpenPrayer = { onOpenPrayer("our_father") },
                            onOpenParishes = { go(AppDestination.PARISHES) }
                        )
                    }

                    AppDestination.MORE -> MoreScreen(
                        currentLanguage = currentLanguage,
                        onOpenBeginner = { go(AppDestination.BEGINNER) },
                        onOpenLicenses = { go(AppDestination.LICENSES) },
                        onOpenTutorial = { go(it) },
                        showBeginner = journey.completed,
                        sections = moreSections(currentLanguage) { destination ->
                            if (destination == AppDestination.SEARCH) { openSearch(); return@moreSections }
                            if (destination == AppDestination.CATECHISM) { openCatechismIndex(); return@moreSections }
                            if (destination == AppDestination.MY_PATH) enterMyPath(MyPathSection.HUB)
                            if (destination == AppDestination.QUESTIONS) questionsInitialIndex = null
                            if (destination == AppDestination.PILGRIMAGE_HABITS) pilgrimageInitialTab = 0
                            if (destination == AppDestination.BIBLE) {
                                bibleInitialBook = null
                                bibleInitialChapter = null
                                bibleInitialVerse = null
                                bibleInitialTab = 3
                            }
                            go(destination)
                        } + MoreSection(
                            when (currentLanguage) {
                                AppLanguage.ES -> "Ajustes"
                                AppLanguage.EN -> "Settings"
                                AppLanguage.PT -> "Ajustes"
                            },
                            listOfNotNull(
                                if (!preferences.storageAvailable || failedPreferenceKeys.isNotEmpty()) MoreEntry(
                                    title = when (currentLanguage) { AppLanguage.ES -> "Revisar cambios no guardados"; AppLanguage.EN -> "Review unsaved changes"; AppLanguage.PT -> "Revisar alterações não salvas" },
                                    iconSlot = AppIconSlot.MORE, tag = "preferences_recovery_settings",
                                    onOpen = { showPreferenceRecovery = true }
                                ) else null,
                                MoreEntry(
                                    title = when (currentLanguage) {
                                        AppLanguage.ES -> "Apariencia"
                                        AppLanguage.EN -> "Appearance"
                                        AppLanguage.PT -> "Aparência"
                                    },
                                    iconSlot = AppIconSlot.MORE,
                                    value = when (preferences.darkModeSetting) {
                                        "LIGHT" -> when (currentLanguage) { AppLanguage.ES -> "Claro"; AppLanguage.EN -> "Light"; AppLanguage.PT -> "Claro" }
                                        "DARK" -> when (currentLanguage) { AppLanguage.ES -> "Oscuro"; AppLanguage.EN -> "Dark"; AppLanguage.PT -> "Escuro" }
                                        else -> when (currentLanguage) { AppLanguage.ES -> "Automático"; AppLanguage.EN -> "Automatic"; AppLanguage.PT -> "Automático" }
                                    },
                                    tag = "app_bar_theme_button",
                                    onOpen = { showCustomizerModal = true },
                                    icon = Icons.Outlined.Palette
                                ),
                                MoreEntry(
                                    title = when (currentLanguage) {
                                        AppLanguage.ES -> "Fuente"
                                        AppLanguage.EN -> "Font"
                                        AppLanguage.PT -> "Fonte"
                                    },
                                    value = FontChoice.fromId(preferences.fontFamilyChoice).label(currentLanguage),
                                    iconSlot = AppIconSlot.MORE,
                                    tag = "font_settings_button",
                                    onOpen = { showFontPicker = true },
                                    icon = Icons.Outlined.TextFields
                                ),
                                MoreEntry(
                                    title = when (currentLanguage) { AppLanguage.ES -> "Tu perfil"; AppLanguage.EN -> "Your profile"; AppLanguage.PT -> "Seu perfil" },
                                    subtitle = when (currentLanguage) { AppLanguage.ES -> "Tu camino de fe y tu tiempo para hoy"; AppLanguage.EN -> "Your faith journey and time today"; AppLanguage.PT -> "Seu caminho de fé e seu tempo para hoje" },
                                    value = if (journey.welcomed) com.example.ui.screens.journeyProfileShort(currentLanguage, journey.profile) else null,
                                    iconSlot = AppIconSlot.MORE, tag = "settings_welcome_profile",
                                    onOpen = { showJourneyChoice = true }, icon = Icons.Outlined.Tune
                                ),
                                MoreEntry(
                                    title = when (currentLanguage) { AppLanguage.ES -> "Actualizaciones"; AppLanguage.EN -> "Updates"; AppLanguage.PT -> "Atualizações" },
                                    value = updateAvailable?.let { v -> when (currentLanguage) { AppLanguage.ES -> "$v disponible"; AppLanguage.EN -> "$v available"; AppLanguage.PT -> "$v disponível" } },
                                    iconSlot = AppIconSlot.MORE, tag = "app_update_entry",
                                    onOpen = { showAppUpdate = true }, icon = Icons.Outlined.SystemUpdate
                                ).takeIf { updateSupported },
                                MoreEntry(
                                    title = when (currentLanguage) { AppLanguage.ES -> "Enviar informe de errores"; AppLanguage.EN -> "Send error report"; AppLanguage.PT -> "Enviar relatório de erros" },
                                    iconSlot = AppIconSlot.MORE, tag = "error_report_entry", onOpen = { showErrorReport = true }, icon = Icons.Outlined.BugReport
                                ),
                                MoreEntry(
                                    title = when (currentLanguage) { AppLanguage.ES -> "Copia de seguridad"; AppLanguage.EN -> "Backup"; AppLanguage.PT -> "Cópia de segurança" },
                                    iconSlot = AppIconSlot.MORE, tag = "backup_entry", onOpen = { showBackup = true }, icon = Icons.Outlined.SaveAlt
                                ),
                                MoreEntry(
                                    title = when (currentLanguage) { AppLanguage.ES -> "Calendario litúrgico"; AppLanguage.EN -> "Liturgical calendar"; AppLanguage.PT -> "Calendário litúrgico" },
                                    value = when (currentLanguage) { AppLanguage.ES -> "Traslados"; AppLanguage.EN -> "Transfers"; AppLanguage.PT -> "Transferências" },
                                    iconSlot = AppIconSlot.MORE, tag = "calendar_rules_settings",
                                    onOpen = { showCalendarRules = true }, icon = Icons.Outlined.DateRange
                                ),
                                MoreEntry(
                                    title = when (currentLanguage) {
                                        AppLanguage.ES -> "Idioma"
                                        AppLanguage.EN -> "Language"
                                        AppLanguage.PT -> "Idioma"
                                    },
                                    value = currentLanguage.displayName,
                                    iconSlot = AppIconSlot.MORE,
                                    tag = "app_bar_lang_button",
                                    onOpen = { showLanguageSelector = true },
                                    icon = Icons.Outlined.Language
                                )
                            )
                        )
                    )

                    AppDestination.MARTYROLOGY -> LandscapeListColumn {
                        com.example.ui.screens.MartyrologyScreen(currentLanguage, today)
                    }

                    AppDestination.LICENSES -> com.example.ui.screens.LicensesScreen(
                        currentLanguage = currentLanguage,
                        onOpenBibleCredits = { go(AppDestination.BIBLE_VERSIONS) }
                    )

                    AppDestination.TUTORIAL_TEXT -> LandscapeListColumn {
                        com.example.ui.screens.TutorialTextScreen(currentLanguage, ::openFromTutorial)
                    }

                    AppDestination.TUTORIAL_GUIDED -> LandscapeListColumn {
                        com.example.ui.screens.TutorialGuidedScreen(currentLanguage, ::openFromTutorial)
                    }

                    AppDestination.TUTORIAL_VIDEO -> LandscapeListColumn {
                        com.example.ui.screens.TutorialVideoScreen(currentLanguage)
                    }
                }
              }
              }
              }
            }
            com.example.ui.components.OratoryCompanionLayer(currentLanguage, oratoryCompanion)
            if (current == AppDestination.BIBLE || current == AppDestination.CATECHISM ||
                current == AppDestination.PRAYERS || current == AppDestination.BOOKMARKS) {
                val readerClearance = when (current) {
                    AppDestination.BIBLE -> {
                        val stacked = LocalConfiguration.current.screenWidthDp.dp - design.spacing.gutter * 2 < 320.dp ||
                            LocalAppTextStyles.current.subhead.fontSize.value * LocalDensity.current.fontScale > 22f
                        if (stacked) 132.dp else 80.dp
                    }
                    AppDestination.CATECHISM, AppDestination.PRAYERS -> 80.dp
                    else -> 12.dp
                }
                BookmarkNoticeHost(
                    bookmarkNotices, currentLanguage, preferencesStore, ::openBookmarkList,
                    Modifier.align(Alignment.BottomCenter)
                        .padding(start = design.spacing.gutter, end = design.spacing.gutter,
                            bottom = appDockInset() + readerClearance)
                )
            }
        }
    }

    }

    LaunchedEffect(initialReminderId) {
        val id = initialReminderId ?: return@LaunchedEffect
        val action = com.example.data.notices.NoticeScheduler.actionOf(id)
        val temptationEntry = TemptationEntry.fromAction(action)
        when {
            id.startsWith("angelus_") -> onOpenPrayer(SeasonalMarianPrayer.forDate(today).id)
            id == "morning_prayer" -> openMorningPrayers()
            id == "coronilla" -> openRosary(1)
            id == "night_prayer" -> openNightPrayers(2)
            id.startsWith(com.example.data.notices.NoticeScheduler.openId(
                com.example.data.notices.NoticeType.EXAMEN_NIGHT.id, ""
            )) -> openNightPrayers(1)
            id == "daily_reading" -> { bibleInitialTab = 1; go(AppDestination.BIBLE) }
            // A novena notice or widget line: that novena's real day, opened and never marked.
            com.example.data.notices.NoticeScheduler.novenaTargetOf(id) != null -> {
                val target = com.example.data.notices.NoticeScheduler.novenaTargetOf(id)!!
                prayersInitialPrayerId = null; prayersInitialTab = 1; prayersInitialNightTab = 0
                pushOnSearch(AppDestination.PRAYERS)
                prayersInitialNovenaId = target.id
                prayersInitialNovenaDay = target.day
            }
            temptationEntry != null -> {
                enterMyPath(MyPathSection.TEMPTATIONS, backToHub = true, temptationEntry = temptationEntry)
                go(AppDestination.MY_PATH)
            }
            // Liturgical notices and widgets: `notice:<source>:<destination>` (T-032).
            id.startsWith(com.example.data.notices.NoticeScheduler.OPEN_PREFIX) -> {
                when (val target = AppDestination.entries.firstOrNull { it.name == action } ?: AppDestination.HOME) {
                    AppDestination.HOME -> go(AppDestination.HOME)
                    // A notice's Gospel or reading opens the day's Mass readings.
                    AppDestination.BIBLE -> {
                        bibleInitialBook = null; bibleInitialChapter = null; bibleInitialVerse = null; bibleInitialTab = 1
                        go(AppDestination.BIBLE)
                    }
                    else -> openSection(target)
                }
            }
        }
        onReminderConsumed()
    }

    val narrationIssue by ttsManager.playbackIssue.collectAsState()
    narrationIssue?.let { issue ->
        com.example.ui.components.NarrationRecoverySheet(ttsManager, issue, currentLanguage)
    }

    if (showPreferenceRecovery) {
        com.example.ui.components.PreferencesRecoverySheet(preferencesStore, preferences.storageAvailable, failedPreferenceKeys, currentLanguage,
            onDismiss = { showPreferenceRecovery = false },
            saving = preferenceWrites.value.values.any { it.status == com.example.data.persistence.PersonalDataCommands.Status.SAVING })
    }

    if (showAppUpdate) {
        com.example.ui.update.AppUpdateSheet(currentLanguage) { showAppUpdate = false }
    }
    if (showErrorReport) {
        com.example.ui.diagnostics.ErrorReportSheet(currentLanguage) { showErrorReport = false }
    }
    if (showBackup) {
        com.example.ui.backup.BackupSheet(preferencesStore, currentLanguage, backupService,
            onDismiss = { showBackup = false }, onRestored = onBackupRestored)
    }
    if (showCalendarRules) {
        CalendarRulesSheet(currentLanguage, activeCalendarRules, preferencesStore) { showCalendarRules = false }
    }

    if (showLanguageSelector) {
        LanguageSelectorDialog(
            currentLanguage = currentLanguage,
            onLanguageSelected = { newLang ->
                repository.setLanguage(newLang)
                ttsManager.setLanguage(newLang)
            },
            onDismissRequest = { showLanguageSelector = false }
        )
    }

    if (showJourneyChoice) {
        com.example.ui.screens.JourneyChoiceSheet(currentLanguage) { showJourneyChoice = false }
    }

    if (showFontPicker) {
        FontPickerDialog(preferencesStore, preferences, currentLanguage) { showFontPicker = false }
    }

    if (showCustomizerModal) {
        GuiCustomizerModal(
            preferencesStore = preferencesStore,
            preferences = preferences,
            currentLanguage = currentLanguage,
            ttsManager = ttsManager,
            onDismiss = { showCustomizerModal = false }
        )
    }
}

/** The More tab's contents, grouped by what the reader has come to do. */
internal fun moreSections(
    language: AppLanguage,
    open: (AppDestination) -> Unit
): List<MoreSection> {
    fun pick(es: String, en: String, pt: String) = when (language) {
        AppLanguage.ES -> es
        AppLanguage.EN -> en
        AppLanguage.PT -> pt
    }
    fun entry(d: AppDestination) =
        MoreEntry(d.title(language), d.iconSlot, d.tag) { open(d) }
    return listOf(
        MoreSection(
            pick("Buscar", "Search", "Buscar"),
            listOf(entry(AppDestination.SEARCH).copy(
                icon = Icons.Outlined.Search,
                subtitle = pick("Oraciones, santos, Catecismo, Biblia…", "Prayers, saints, Catechism, Bible…", "Orações, santos, Catecismo, Bíblia…")
            ))
        ),
        MoreSection(
            pick("Estudio", "Study", "Estudo"),
            listOf(
                MoreEntry(pick("Cursos bíblicos", "Scripture courses", "Cursos bíblicos"), AppIconSlot.SCRIPTURE_STUDY, "nav_scripture_study") { open(AppDestination.BIBLE) },
                entry(AppDestination.PLANS),
                entry(AppDestination.CATECHISM),
                entry(AppDestination.STUDY_DOCTRINE),
                entry(AppDestination.STUDY_MARY_JESUS),
                entry(AppDestination.STUDY_HISTORY),
                entry(AppDestination.QUESTIONS),
                entry(AppDestination.STUDY_ORDERS),
                entry(AppDestination.SAINTS),
                entry(AppDestination.CHURCHES_NEWS)
            )
        ),
        MoreSection(
            pick("Lugares", "Places", "Lugares"),
            listOf(
                entry(AppDestination.PARISHES),
                entry(AppDestination.PILGRIMAGE_HABITS)
            )
        )
    )
}

/** The keys whose last save failed, and the newest of those failures (0 when none). */
private fun writeFailuresOf(
    states: Map<String, com.example.data.persistence.PersonalDataCommands.State>
): Pair<List<String>, Long> {
    val failed = states.filter { (_, state) -> state.status == com.example.data.persistence.PersonalDataCommands.Status.ERROR }
    return failed.keys.toList() to (failed.values.maxOfOrNull { it.revision } ?: 0L)
}

/**
 * Landscape phone: a list screen with no two-column layout of its own stays in a centred column instead of
 * stretching its rows across the whole width. Portrait and tablets are unchanged.
 */
@Composable
private fun LandscapeListColumn(content: @Composable () -> Unit) {
    if (!com.example.ui.design.appIsLandscapePhone()) {
        content()
        return
    }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Box(Modifier.widthIn(max = LandscapeListMaxWidth).fillMaxSize()) { content() }
    }
}

private val LandscapeListMaxWidth = 600.dp
