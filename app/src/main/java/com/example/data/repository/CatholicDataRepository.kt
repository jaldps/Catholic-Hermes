package com.example.data.repository

import com.example.data.diagnostics.LogEvent
import com.example.data.diagnostics.AppLog
import com.example.data.diagnostics.StartupTrace
import android.content.Context

import com.example.data.models.AppLanguage
import com.example.data.persistence.PersonalDataCommands
import com.example.data.models.BibleBook
import com.example.data.models.BibleChapter
import com.example.data.models.BibleVersionInfo
import com.example.data.models.CapitalSinVsVirtue
import com.example.data.models.CatholicNewsArticle
import com.example.data.models.ChristManifestation
import com.example.data.models.ChurchHistoryEpoch
import com.example.data.models.ChurchPrecept
import com.example.data.models.ChurchSchismHistory
import com.example.data.models.CommandmentExploration
import com.example.data.models.DailyMassReading
import com.example.data.models.DivineMercyStep
import com.example.data.models.MarianApparition
import com.example.data.models.NearbyParish
import com.example.data.models.Novena
import com.example.data.models.PrayerCategory
import com.example.data.models.RosaryMystery
import com.example.data.models.RosaryMysteryType
import com.example.data.models.SaintOfTheDay
import com.example.data.models.SaintOfTheDayNone
import com.example.data.models.SinTheologyExplanation
import com.example.data.models.TriviaQuestion
import com.example.data.models.VaticanPrayer
import com.example.data.models.VerseOfTheDay
import com.example.data.verse.DailyVerseMeditation
import com.example.data.verse.DailyVerseRotation
import com.example.data.models.ViaCrucisStation
import com.example.data.liturgy.CalendarDate
import com.example.data.liturgy.CalendarRules
import com.example.data.liturgy.GeneralCelebration
import com.example.data.liturgy.GeneralRomanSanctoral
import com.example.data.xref.BibleLine
import com.example.data.xref.CrossReference
import com.example.data.xref.CrossReferenceIndex
import com.example.data.xref.CrossReferenceTuning
import com.example.data.xref.VerseRef
import com.example.data.liturgy.LectionaryData
import com.example.data.liturgy.CelebrationRank
import com.example.data.liturgy.LiturgicalCalendar
import com.example.data.liturgy.PsalmNumberingMap
import com.example.data.liturgy.ScriptureResolver
import com.example.data.models.LocalizedText
import com.example.data.news.DailySaint
import com.example.data.news.DailySaintsDay
import com.example.data.news.DailySaintsFetcher
import com.example.data.news.VaticanSaint
import com.example.data.prefs.UserPreferencesStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Calendar
import java.util.Locale

class CatholicDataRepository(
    private val context: Context? = null,
    private val preferencesStore: UserPreferencesStore? = null,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
    private val dateProvider: () -> CalendarDate = LiturgicalCalendar::today,
    private val dateChanges: kotlinx.coroutines.flow.Flow<CalendarDate>? = null,
    private val saintFetcher: DailySaintsFetcher = DailySaintsFetcher(),
    private val saintsCatalog: SaintsCatalog = SaintsCatalog.default,
    private val ordersCatalog: OrdersCatalog = OrdersCatalog.default,
    private val devotionsCatalog: DevotionsCatalog = DevotionsCatalog.default,
    private val studyCoursesCatalog: StudyCoursesCatalog = StudyCoursesCatalog.default
) {

    /** Every Bible edition ships inside the app; there is nothing to download. */
    val bibleEditions: BibleEditionCatalog? = context?.let { BibleEditionCatalog(it) }
    private val bibleProvider: BibleTextProvider? = context?.let { BibleTextProvider(it, bibleEditions!!) }

    /** Resolves lectionary citations against the bundled Bible. */
    private val scriptureResolver by lazy { bundledScriptureResolver(fallbackToEnglish = true) }
    private val massScriptureResolver by lazy { bundledScriptureResolver(fallbackToEnglish = false) }

    private fun bundledScriptureResolver(fallbackToEnglish: Boolean) = ScriptureResolver(
        bookName = { bookId, language ->
            BibleData.catholicCanonBooks.firstOrNull { it.id == bookId }?.name?.get(language)
        },
        versesOf = { bookId, chapter, language ->
            bibleProvider?.getVerses(bookId, chapter, language, fallbackToEnglish = fallbackToEnglish).orEmpty()
        },
        editionId = null,
        // The included Bible of each language; EN and PT divide John 6 one verse later than the lectionary.
        divisionEditionOf = { language -> BibleEditionCatalog.initialDefault(language) }
    )

    private val canonIds: List<String> by lazy { BibleData.catholicCanonBooks.map { it.id } }
    private val crossReferenceIndex: CrossReferenceIndex? by lazy {
        context?.let { CrossReferenceIndex(it, canonIds, editionAsset = { id -> bibleEditions?.xrefAsset(id) }) }
    }
    /** Lines laid per edition and language; a handful at most, shared by IO readers of the sheets and the study. */
    private val bibleLines = object : LinkedHashMap<String, BibleLine>(8, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, BibleLine>?): Boolean = size > 4
    }

    private val _currentDate = MutableStateFlow(dateProvider())
    val currentDate: StateFlow<CalendarDate> = _currentDate.asStateFlow()
    private val _calendarRules = MutableStateFlow(CalendarRules())
    val calendarRules: StateFlow<CalendarRules> = _calendarRules.asStateFlow()
    fun applyCalendarRules(rules: CalendarRules) { _calendarRules.value = rules }
    fun vaticanCalendarMatches(date: CalendarDate, rules: CalendarRules = _calendarRules.value): Boolean =
        LiturgicalCalendar.dayInfo(date, rules).lectionaryKey == LiturgicalCalendar.dayInfo(date).lectionaryKey

    private val _currentLanguage = MutableStateFlow(detectInitialLanguage())
    val currentLanguage: StateFlow<AppLanguage> = _currentLanguage.asStateFlow()

    private val editionSelection = BibleEditionSelection(
        validate = { id -> id.takeIf { bibleEditions?.isValid(it) == true } ?: BibleEditionCatalog.LEGACY_BUNDLED },
        persist = { preferencesStore?.setActiveBibleTranslationId(it) }
    )
    private val _activeBibleEditionId = editionSelection.selected

    /** The edition being read. The legacy value "bundled" means the app language's original Bible; see [resolvedEditionId]. */
    val activeBibleEditionId: StateFlow<String> = editionSelection.selected

    private val _bibleDefaults = MutableStateFlow(BibleEditionCatalog.INITIAL_DEFAULTS)
    private val pendingDefaultWrites = java.util.concurrent.atomic.AtomicInteger(0)

    /** Default edition per app language code (es/en/pt). */
    val bibleDefaultEditions: StateFlow<Map<String, String>> = _bibleDefaults.asStateFlow()

    fun defaultBibleEditionFor(language: AppLanguage): String =
        _bibleDefaults.value[language.code]?.takeIf { bibleEditions?.isValid(it) != false } ?: BibleEditionCatalog.initialDefault(language)

    /** The id the UI highlights: the legacy "bundled" is shown as the bundled Bible of [language]. */
    fun resolvedEditionId(id: String = _activeBibleEditionId.value, language: AppLanguage = _currentLanguage.value): String =
        if (id == BibleEditionCatalog.LEGACY_BUNDLED) BibleEditionCatalog.initialDefault(language) else id

    /** Blocking compatibility API for workers; UI uses the application-owned request. */
    fun selectBibleEdition(id: String) = editionSelection.selectBlocking(id)

    fun requestBibleEdition(id: String) = editionSelection.request(id)

    /**
     * Makes [editionId] the default Bible for [language] (any edition, Latin included). When [language] is the current
     * one it also becomes the edition being read.
     */
    fun setDefaultBibleEdition(language: AppLanguage, editionId: String) {
        if (bibleEditions?.edition(editionId) == null) return
        _bibleDefaults.value = _bibleDefaults.value + (language.code to editionId)
        pendingDefaultWrites.incrementAndGet()
        PersonalDataCommands.submit("bible-default") {
            try { preferencesStore?.setBibleDefaultEdition(language.code, editionId) } finally { pendingDefaultWrites.decrementAndGet() }
        }
        if (language == _currentLanguage.value) requestBibleEdition(editionId)
    }

    data class DailyContent(
        val date: CalendarDate,
        val reading: DailyMassReading,
        val verse: VerseOfTheDay,
        val liturgicalDay: com.example.data.models.LiturgicalCalendarDay,
        val language: AppLanguage,
        val rules: CalendarRules
    )

    private val _dailyContent = MutableStateFlow<DailyContent?>(null)
    val dailyContent: StateFlow<DailyContent?> = _dailyContent.asStateFlow()
    internal val massGospels = com.example.data.news.MassGospelStore()
    private val readingCache = java.util.concurrent.ConcurrentHashMap<Triple<CalendarDate, AppLanguage, CalendarRules>, DailyMassReading>()
    private val verseCache = java.util.concurrent.ConcurrentHashMap<Pair<CalendarDate, AppLanguage>, VerseOfTheDay>()

    fun emptyVerseOfTheDay(): VerseOfTheDay = DevotionsAndHistoryData.verseOfTheDay.copy(
        reference = "", text = LocalizedText("", "", "")
    )

    /** Loading state contains no other day's text or invented reflection. */
    fun emptyMassReading(date: CalendarDate): DailyMassReading {
        val info = LiturgicalCalendar.dayInfo(date, _calendarRules.value)
        val empty = LocalizedText("", "", "")
        return BibleData.todayMassReading.copy(
            dateDisplay = java.text.SimpleDateFormat("EEEE, d MMMM yyyy", java.util.Locale(_currentLanguage.value.code))
                .format(java.util.GregorianCalendar(date.year, date.month - 1, date.day).time),
            liturgicalSeason = info.season.displayName,
            liturgicalColorHex = info.color.hex, feastTitle = info.title,
            firstReadingRef = "", firstReadingText = empty, responsorialPsalmRef = "", responsorialPsalmText = empty,
            secondReadingRef = null, secondReadingText = null, gospelRef = "", gospelText = empty,
            homilyReflection = empty, saintOfFeast = info.title, sourceName = "", sourceUrl = ""
        )
    }

    private fun detectInitialLanguage(): AppLanguage {
        val lang = Locale.getDefault().language.lowercase()
        return when {
            lang.startsWith("es") -> AppLanguage.ES
            lang.startsWith("pt") -> AppLanguage.PT
            else -> AppLanguage.EN
        }
    }

    /**
     * Sets the active language and persists it, so the choice survives process
     * death. Call [applyPersistedLanguage] on startup to restore it.
     */
    fun setLanguage(language: AppLanguage) {
        val changed = _currentLanguage.value != language
        _currentLanguage.value = language
        // Changing the app language returns to that language's default Bible.
        if (changed) {
            val target = defaultBibleEditionFor(language)
            if (resolvedEditionId(_activeBibleEditionId.value, language) != target) requestBibleEdition(target)
        }
        preferencesStore?.let { store ->
            scope.launch { store.setLanguage(language) }
        }
        // The saint page is language-specific: refetch in the new language.
        // The shared date/language flow owns saint refreshes.
    }

    /** Applies a language restored from storage without writing it back. */
    fun applyPersistedLanguage(language: AppLanguage) {
        val changed = _currentLanguage.value != language
        _currentLanguage.value = language
        // The shared date/language flow owns saint refreshes.
    }

    // Bible & Liturgical Mass
    val catholicBooks: List<BibleBook> get() = BibleData.catholicCanonBooks
    val bibleVersions: List<BibleVersionInfo> get() = BibleData.bibleVersions
    val dailyMassReading: DailyMassReading get() = getMassReading(dateProvider())

    /**
     * The passage in the bundled edition that shares the lectionary's verse division. A verse that edition omits inside
     * the passage (Acts 8:37) is passed over; a missing first or last verse means the citation does not fit: no passage.
     */
    private fun modernSpanishVerses(reference: com.example.data.liturgy.ScriptureReference): List<com.example.data.models.BibleVerse> {
        val result = LinkedHashMap<Pair<Int, Int>, com.example.data.models.BibleVerse>()
        for (range in reference.ranges) for (chapter in range.chapter..range.endChapter) {
            val verses = bibleProvider?.getVerses(reference.bookId, chapter, AppLanguage.ES,
                com.example.data.liturgy.PlatenseVersification.MODERN_EDITION_ID, fallbackToEnglish = false).orEmpty()
            val start = if (chapter == range.chapter) range.verseStart else null
            val end = if (chapter == range.endChapter) range.verseEnd ?: range.verseStart else null
            if (verses.isEmpty() || listOfNotNull(start, end).any { v -> verses.none { it.number == v } }) return emptyList()
            verses.filter { it.number in (start ?: 0)..(end ?: Int.MAX_VALUE) }.forEach { result.putIfAbsent(chapter to it.number, it) }
        }
        return result.values.toList()
    }

    internal fun massPassage(citation: String, language: AppLanguage): String? {
        val reference = com.example.data.news.massCitationReference(citation, wholeVerses = language == AppLanguage.ES) ?: return null
        fun read(ref: com.example.data.liturgy.ScriptureReference) =
            (if (language == AppLanguage.ES && com.example.data.liturgy.PlatenseVersification.differs(ref)) modernSpanishVerses(ref)
            else massScriptureResolver.verses(ref, language, deduplicate = true)).map { it.text.get(language).trim() }
                .takeIf { it.isNotEmpty() && it.none(String::isBlank) }
        val verses = read(reference) ?: return null
        val response = com.example.data.news.massPsalmResponseReference(citation, reference)
            ?.let(::read)?.joinToString(" ")
        if (reference.bookId != "psa" && response == null) return verses.joinToString(" ")
        val body = verses.joinToString("\n")
        // When the response is the verse the psalm opens with, whole verses would print it twice in a row.
        if (response != null && response == verses.first()) return "℟. $body"
        return response?.let { "℟. $it\n\n$body" } ?: body
    }

    /**
     * The Mass of [date], assembled from the computed liturgical day and the
     * lectionary, with the readings' text drawn from the bundled Bible in the
     * active language.
     *
     * Where the lectionary has no entry for the day — most ferial weekdays,
     * whose readings are not in the bundled table — the citation and text are
     * left empty rather than filled with another day's readings. The screen
     * shows the liturgical day without pretending to readings it does not have.
     */
    fun getMassReading(date: CalendarDate): DailyMassReading {
        val language = _currentLanguage.value
        val rules = _calendarRules.value
        val key = Triple(date, language, rules)
        readingCache[key]?.let { return it }
        val info = LiturgicalCalendar.dayInfo(date, rules)
        val entry = LectionaryData.entryFor(info.lectionaryKey, info.sundayCycle)
        val fallback = BibleData.todayMassReading

        val dateDisplay = java.text.SimpleDateFormat(
            "EEEE, d MMMM yyyy",
            java.util.Locale(language.code)
        ).format(
            java.util.GregorianCalendar(info.date.year, info.date.month - 1, info.date.day).time
        )

        fun citation(raw: String?): String =
            raw?.let { scriptureResolver.display(it, language) }.orEmpty()

        fun passage(raw: String?): LocalizedText? =
            raw?.let { scriptureResolver.passage(it, language) }?.let { LocalizedText(it, it, it) }

        val empty = LocalizedText("", "", "")

        return DailyMassReading(
            dateDisplay = dateDisplay,
            liturgicalSeason = info.season.displayName,
            liturgicalColorHex = info.color.hex,
            feastTitle = info.title,
            firstReadingRef = citation(entry?.firstReading),
            firstReadingText = passage(entry?.firstReading) ?: empty,
            responsorialPsalmRef = citation(entry?.psalmFor(language)),
            responsorialPsalmText = passage(entry?.psalmFor(language)) ?: empty,
            secondReadingRef = entry?.secondReading?.let { citation(it) },
            secondReadingText = passage(entry?.secondReading),
            gospelRef = citation(entry?.gospel),
            gospelText = passage(entry?.gospel) ?: empty,
            homilyReflection = empty,
            saintOfFeast = info.title,
            sourceName = when (language) {
                AppLanguage.ES -> "Selecciones bíblicas · edición de lectura, no leccionario litúrgico"
                AppLanguage.EN -> "Scripture selections · reading edition, not a liturgical lectionary"
                AppLanguage.PT -> "Seleções bíblicas · edição de leitura, não lecionário litúrgico"
            },
            sourceUrl = entry?.sourceUrl ?: fallback.sourceUrl
        ).also {
            if (readingCache.size > 6) readingCache.clear()
            readingCache[key] = it
        }
    }

    fun getChapter(
        bookId: String,
        chapterNumber: Int,
        language: AppLanguage = _currentLanguage.value,
        editionId: String = _activeBibleEditionId.value
    ): BibleChapter {
        val verses = bibleProvider?.getVerses(bookId, chapterNumber, language, editionId)
            ?: BibleData.getVersesForBookAndChapter(bookId, chapterNumber)
        return BibleChapter(
            bookId = bookId,
            chapterNumber = chapterNumber,
            verses = verses
        )
    }

    /** Chapters actually available for [bookId], falling back to the declared count. */
    fun getChapterCount(bookId: String, language: AppLanguage = _currentLanguage.value, editionId: String = _activeBibleEditionId.value): Int {
        val fromAssets = bibleProvider?.chapterCount(bookId, language, editionId) ?: 0
        if (bibleEditions?.separate(editionId) != null) return fromAssets
        if (fromAssets > 0) return fromAssets
        return BibleData.catholicCanonBooks.firstOrNull { it.id == bookId }?.chaptersCount ?: 0
    }

    fun searchBible(
        query: String,
        limit: Int = 50,
        language: AppLanguage = _currentLanguage.value,
        editionId: String = _activeBibleEditionId.value
    ): List<Triple<String, Int, com.example.data.models.BibleVerse>> {
        return bibleProvider?.search(query, language, limit, editionId) ?: emptyList()
    }

    /** Global search: verses of the edition being read containing every folded token (see [BibleTextProvider.searchFolded]). */
    fun searchBibleText(
        foldedTokens: List<String>,
        limit: Int = 50,
        language: AppLanguage = _currentLanguage.value,
        editionId: String = _activeBibleEditionId.value
    ): List<Triple<String, Int, com.example.data.models.BibleVerse>> =
        bibleProvider?.searchFolded(foldedTokens, language, limit, editionId) ?: emptyList()

    // Rosary & Divine Mercy
    fun getTodayRosaryMystery(): RosaryMystery =
        getRosaryMystery(RosaryMysterySchedule.typeFor(calendarFor(dateProvider()).get(Calendar.DAY_OF_WEEK)))

    fun getRosaryMystery(type: RosaryMysteryType): RosaryMystery {
        return when (type) {
            RosaryMysteryType.JOYFUL -> PrayerAndNovenaData.joyfulMysteries
            RosaryMysteryType.SORROWFUL -> PrayerAndNovenaData.sorrowfulMysteries
            RosaryMysteryType.GLORIOUS -> PrayerAndNovenaData.gloriousMysteries
            RosaryMysteryType.LUMINOUS -> PrayerAndNovenaData.luminousMysteries
        }
    }

    val divineMercySteps: List<DivineMercyStep> get() = PrayerAndNovenaData.divineMercySequence

    // Novenas & Vatican Prayers
    private val _novenaCatalog = MutableStateFlow<List<Novena>?>(null)
    val novenaCatalog: StateFlow<List<Novena>?> = _novenaCatalog.asStateFlow()
    private val _novenaCatalogError = MutableStateFlow(false)
    val novenaCatalogError: StateFlow<Boolean> = _novenaCatalogError.asStateFlow()
    val officialNovenas: List<Novena> get() = NovenaCatalog.default.allNovenas
    fun reloadNovenas() {
        scope.launch {
            _novenaCatalogError.value=false
            try { _novenaCatalog.value=StartupTrace.span(StartupTrace.Span.NOVENA_CATALOG) { NovenaCatalog.default.allNovenas } }
            catch (cancelled: kotlinx.coroutines.CancellationException) { throw cancelled }
            catch (e: Exception) { AppLog.failure(LogEvent.NOVENA_CATALOG,e);_novenaCatalogError.value=true }
        }
    }
    suspend fun loadNovena(id: String): Novena = withContext(Dispatchers.IO) { NovenaCatalog.default.preload(id) }

    val vaticanPrayers: List<VaticanPrayer> by lazy {
        PrayerDetailsCatalog.default.mergeInto(PrayerAndNovenaData.vaticanOfficialPrayers)
    }

    fun searchPrayers(query: String, category: PrayerCategory? = null, tag: String? = null): List<VaticanPrayer> {
        val currentLang = _currentLanguage.value
        return vaticanPrayers.filter { prayer ->
            val matchesCategory = category == null || prayer.category == category
            val matchesTag = tag == null || prayer.thematicTags.contains(tag)
            val titleText = prayer.title.get(currentLang)
            val bodyText = prayer.leaderText.get(currentLang)
            val matchesQuery = query.isBlank() || titleText.contains(query, ignoreCase = true) || bodyText.contains(query, ignoreCase = true)
            matchesCategory && matchesTag && matchesQuery
        }
    }

    // Saints & Devotions
    val saintOfTheDay: SaintOfTheDay get() = DevotionsAndHistoryData.saintOfTheDay

    /**
     * Saint of the day as a flow: starts with the bundled entry (instant,
     * offline) and replaces it with today's entry once the network
     * answers. Fallback order:
     * 1. Vatican News saint page in the current app language
     *    ([DailySaintsFetcher.fetchVaticanSaint]) — trilingual, primary.
     * 2. Daily-saints API ([DailySaintsFetcher.fetchToday]) — English only.
     * 3. The bundled entry stays.
     * Refetched on every language change, so the flow always shows the
     * saint in the active language. [saintOfTheDay] above is kept for
     * sync callers.
     */
    private val _saintOfTheDay = MutableStateFlow(DevotionsAndHistoryData.getTodaySaint(calendarFor(dateProvider())))
    val saintOfTheDayFlow: StateFlow<SaintOfTheDay> = _saintOfTheDay.asStateFlow()

    private var saintFetchJob: kotlinx.coroutines.Job? = null

    init {
        // Bibles used to be downloaded into filesDir/bibles; every edition now ships in the APK.
        context?.let { c -> scope.launch { runCatching { java.io.File(c.filesDir, "bibles").takeIf { it.exists() }?.deleteRecursively() } } }
        reloadNovenas()
        preferencesStore?.let { store ->
            scope.launch {
                store.preferences.collectLatest { preferences ->
                    _calendarRules.value = preferences.calendarRules
                    if (pendingDefaultWrites.get() == 0) {
                        _bibleDefaults.value = BibleEditionCatalog.INITIAL_DEFAULTS + preferences.bibleDefaultEditions
                    }
                    val id = preferences.activeBibleTranslationId
                    editionSelection.acceptStored(id)
                }
            }
        }
        scope.launch {
            val dates = dateChanges ?: flow {
                while (true) {
                    emit(dateProvider())
                    delay(30_000)
                }
            }.distinctUntilChanged()
            combine(currentLanguage, dates, calendarRules) { language, date, rules -> Triple(language, date, rules) }
                .collectLatest { (language, date, rules) ->
                    _currentDate.value = date
                    refreshSaintOfTheDay(language, date)
                    _dailyContent.value = null
                    val loaded = withContext(Dispatchers.IO) {
                        StartupTrace.span(StartupTrace.Span.DAILY_LOAD) {
                            DailyContent(date, getMassReading(date), dailyVerseFor(date), getLiturgicalDay(date), language, rules)
                        }
                    }
                    if (_currentLanguage.value == language && _calendarRules.value == rules && _currentDate.value == date) _dailyContent.value = loaded
                    else StartupTrace.count(StartupTrace.Count.DAILY_DISCARDED)
                }
        }
    }

    fun close() { scope.cancel() }

    /**
     * (Re)fetches today's saint in [language] and pushes it into
     * [_saintOfTheDay]. A still-running fetch is cancelled so an older
     * language cannot overwrite a newer one.
     */
    private fun calendarFor(date: CalendarDate): Calendar = java.util.GregorianCalendar(date.year, date.month - 1, date.day)

    /**
     * C02: the saints of the General Roman Calendar that [date] celebrates or admits under the user's rules, by identity
     * (the celebration's sanctoral key and the optional-memorial ids), never by a translated title. Feasts of the Lord
     * are not saints. Empty on a feria, a Sunday or a celebration of the Proper of Time.
     */
    internal fun generalSaintsFor(date: CalendarDate): List<GeneralCelebration> {
        val info = LiturgicalCalendar.dayInfo(date, _calendarRules.value)
        val keys = listOfNotNull(info.celebration.sanctoralKey) + info.optionalCelebrationIds
        return keys.distinct().mapNotNull { k -> GeneralRomanSanctoral.fixed.firstOrNull { it.key == k } }
            .filter { !it.isLordFeast }.sortedBy { it.rank.ordinal }
    }

    /**
     * Today's General Roman Calendar saint (non-Lord celebration actually
     * kept on [date], so rank, transfers and the calendar rules apply) when
     * the editorial catalog holds a profile for it; null otherwise.
     */
    internal fun profileSaintFor(date: CalendarDate): SaintOfTheDay? {
        val profiles = saintsCatalog.byKey
        if (profiles.isEmpty()) return null
        val celebration = generalSaintsFor(date).firstOrNull { it.key in profiles } ?: return null
        val profile = profiles.getValue(celebration.key)
        val calendar = calendarFor(date)
        return SaintOfTheDay(
            id = "saint_profile_${celebration.key}_${"%04d-%02d-%02d".format(java.util.Locale.ROOT, date.year, date.month, date.day)}",
            name = celebration.title,
            feastDate = feastDateForToday(calendar),
            title = celebration.rank.displayName,
            patronages = LocalizedText(
                profile.patronages.es.joinToString(", "), profile.patronages.en.joinToString(", "), profile.patronages.pt.joinToString(", ")
            ),
            biography = profile.bio,
            iconicQuote = profile.quote?.text ?: LocalizedText("", "", ""),
            intercessionPrayer = LocalizedText("", "", ""),
            quoteSource = profile.quote?.source
        )
    }

    private fun refreshSaintOfTheDay(language: AppLanguage, date: CalendarDate) {
        saintFetchJob?.cancel()
        profileSaintFor(date)?.let { _saintOfTheDay.value = it; return }
        // C02: without a general saint for the resolved day the row is omitted; nothing from the network replaces it.
        val general = generalSaintsFor(date).firstOrNull()
        val stamp = "%04d-%02d-%02d".format(java.util.Locale.ROOT, date.year, date.month, date.day)
        if (general == null) { _saintOfTheDay.value = SaintOfTheDayNone.on(stamp); return }
        val bundled = SaintOfTheDay(
            id = "saint_general_${general.key}_$stamp",
            name = general.title,
            feastDate = feastDateForToday(calendarFor(date)),
            title = general.rank.displayName,
            patronages = LocalizedText("", "", ""),
            biography = LocalizedText("", "", ""),
            iconicQuote = LocalizedText("", "", ""),
            intercessionPrayer = LocalizedText("", "", "")
        )
        _saintOfTheDay.value = bundled
        StartupTrace.count(StartupTrace.Count.SAINT_FETCHES)
        saintFetchJob = scope.launch {
            val monthDay = "%02d-%02d".format(java.util.Locale.ROOT, date.month, date.day)
            // Enrich only with an entry whose name matches the celebration the calendar resolved.
            fun sameSaint(name: String) = namesMatch(name, general.title.en.substringBefore(',')) ||
                namesMatch(name, general.title.get(language).substringBefore(','))
            val vatican = saintFetcher.fetchVaticanSaint(language, monthDay)?.takeIf { sameSaint(it.name) }
            val saint = if (vatican != null) mapVaticanSaint(vatican, bundled, language, date)
                else saintFetcher.fetchToday(monthDay)?.let { day -> day.copy(saints = day.saints.filter { sameSaint(it.name) }) }
                    ?.takeIf { it.saints.isNotEmpty() }?.let { mapDailySaints(it, bundled) } ?: bundled
            if (_currentLanguage.value == language && _currentDate.value == date && dateProvider() == date) {
                _saintOfTheDay.value = saint
            }
        }
    }

    /**
     * Maps the Vatican News entry (name + biography in [language]) to
     * [SaintOfTheDay]. The fetched slot holds the fresh page text; the
     * other slots keep the bundled text on a curated match, otherwise
     * they fall back to the fetched text verbatim (no machine translation
     * is invented here). [SaintOfTheDay.feastDate] is today's date
     * rendered for the active language.
     */
    internal fun mapVaticanSaint(vatican: VaticanSaint, bundled: SaintOfTheDay, language: AppLanguage, date: CalendarDate = dateProvider()): SaintOfTheDay {
        val curated = !bundled.id.startsWith("saint_day_")
        val bundledMatch = curated && (namesMatch(vatican.name, bundled.name.get(language)) || namesMatch(vatican.name, bundled.name.en))

        fun localized(current: String, bundledText: LocalizedText): LocalizedText {
            val base = if (bundledMatch) bundledText else LocalizedText(current, current, current)
            return when (language) {
                AppLanguage.ES -> base.copy(es = current)
                AppLanguage.EN -> base.copy(en = current)
                AppLanguage.PT -> base.copy(pt = current)
            }
        }

        val prayerEn = "Saint ${vatican.name}, pray for us."
        val today = calendarFor(date)
        return SaintOfTheDay(
            id = "vatican_${language.code}_${"%04d-%02d-%02d".format(today.get(Calendar.YEAR), today.get(Calendar.MONTH) + 1, today.get(Calendar.DAY_OF_MONTH))}_" +
                vatican.name.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_'),
            name = localized(vatican.name, bundled.name),
            feastDate = feastDateForToday(today),
            title = if (bundledMatch) bundled.title else localized(vatican.name, LocalizedText("", "", "")),
            patronages = if (bundledMatch) bundled.patronages else LocalizedText("", "", ""),
            biography = localized(vatican.biography, bundled.biography),
            iconicQuote = if (bundledMatch) bundled.iconicQuote else LocalizedText("", "", ""),
            quoteSource = if (bundledMatch) bundled.quoteSource else null,
            intercessionPrayer = if (bundledMatch) bundled.intercessionPrayer else localized(prayerEn, LocalizedText("", "", ""))
        )
    }

    /**
     * Maps the feed's English-only entry to [SaintOfTheDay].
     *
     * Which saint: the feed lists every commemoration of the day, so the
     * bundled entry's English name is matched against the list (significant
     * name tokens) — the first entry is used when nothing matches. A
     * "bundled match" is a curated bundled entry (not the generic
     * martyrology fallback, id `saint_day_*`) whose name matches the
     * selected saint.
     *
     * English text comes from the feed: name -> name, era -> title
     * (legacy when era is null), patronage -> patronages (legacy/era
     * when available), summary ->
     * biography. The feed has no prayer, so the EN intercession is the
     * short invocation "Saint <name>, pray for us." — never presented as
     * a sourced text.
     *
     * Spanish/Portuguese: taken from the bundled entry on a bundled
     * match, otherwise they fall back to the English text verbatim (no
     * machine translation is invented here). [SaintOfTheDay.feastDate]
     * is the feed's feast_day rendered for the active language.
     */
    internal fun mapDailySaints(day: DailySaintsDay, bundled: SaintOfTheDay): SaintOfTheDay {
        val curated = !bundled.id.startsWith("saint_day_")
        val selected = day.saints.firstOrNull { saint ->
            curated && namesMatch(saint.name, bundled.name.en)
        } ?: day.saints.first()
        val bundledMatch = curated && namesMatch(selected.name, bundled.name.en)

        // ES/PT text: bundled on a match, EN verbatim otherwise.
        // An empty bundled slot (a general-calendar saint has no curated text) takes the EN text verbatim.
        fun localized(en: String, bundledText: LocalizedText) =
            if (bundledMatch) LocalizedText(bundledText.es.ifBlank { en }, en, bundledText.pt.ifBlank { en })
            else LocalizedText(en, en, en)

        val titleEn = selected.era ?: selected.legacy ?: selected.feastDay
        val patronagesEn = selected.patronage.joinToString(", ")
        val prayerEn = "Saint ${selected.name}, pray for us."

        return SaintOfTheDay(
            id = "api_${day.date}_${selected.name.lowercase()
                .replace(Regex("[^a-z0-9]+"), "_").trim('_')}",
            name = localized(selected.name, bundled.name),
            feastDate = localizedFeastDate(day.feastDay),
            title = localized(titleEn, bundled.title),
            patronages = localized(patronagesEn, bundled.patronages),
            biography = localized(selected.summary, bundled.biography),
            iconicQuote = if (bundledMatch) bundled.iconicQuote else LocalizedText("", "", ""),
            quoteSource = if (bundledMatch) bundled.quoteSource else null,
            intercessionPrayer = localized(prayerEn, bundled.intercessionPrayer)
        )
    }

    /** Month names as (ES, EN, PT), indexed by [Calendar.MONTH]. */
    // A getter, not a stored field: init {} launches saint-of-the-day work that
    // can call renderFeastDate before fields declared below it are assigned.
    private val MONTH_NAMES: List<Triple<String, String, String>> get() = FEAST_MONTH_NAMES

    /** Renders one month/day in the active language ("5 de Noviembre" / "November 5" / "5 de Novembro"). */
    private fun renderFeastDate(dayNum: Int, monthIndex: Int): String {
        val names = MONTH_NAMES.getOrNull(monthIndex) ?: return "$dayNum"
        return when (_currentLanguage.value) {
            AppLanguage.ES -> "$dayNum de ${names.first}"
            AppLanguage.EN -> "${names.second} $dayNum"
            AppLanguage.PT -> "$dayNum de ${names.third}"
        }
    }

    /**
     * Today's date rendered for the active language, for entries whose
     * source (Vatican News) carries no feast-day string of its own.
     */
    private fun feastDateForToday(cal: Calendar = Calendar.getInstance()): String =
        renderFeastDate(cal.get(Calendar.DAY_OF_MONTH), cal.get(Calendar.MONTH))

    /**
     * The feed's feast_day ("November 5") rendered for the active
     * language ("5 de Noviembre" / "November 5" / "5 de Novembro"), so
     * the Home card's trailing date reads natively. Falls back to the
     * raw English string when it cannot be parsed.
     */
    private fun localizedFeastDate(feastDay: String): String {
        val match = Regex("""^([A-Za-z]+)\s+(\d{1,2})$""").matchEntire(feastDay.trim())
            ?: return feastDay
        val monthIndex = MONTH_NAMES.indexOfFirst { it.second.equals(match.groupValues[1], ignoreCase = true) }
        if (monthIndex < 0) return feastDay
        val dayNum = match.groupValues[2].toIntOrNull() ?: return feastDay
        return renderFeastDate(dayNum, monthIndex)
    }

    /**
     * True when two English saint names share a significant token
     * (honorifics, "feast of", parentheticals and the like ignored) —
     * e.g. feed "Simon" matches bundled "Saints Simon and Jude".
     */
    private fun namesMatch(feedName: String, bundledName: String): Boolean {
        val ignored = setOf(
            "saint", "saints", "st", "the", "of", "and", "feast", "solemnity",
            "commemoration", "day", "blessed", "venerable"
        )
        fun tokens(text: String): Set<String> =
            java.text.Normalizer.normalize(text.lowercase(), java.text.Normalizer.Form.NFD)
                .replace(Regex("\\p{M}+"), "")
                .replace(Regex("""\([^)]*\)"""), " ")
                .split(Regex("[^a-z0-9]+"))
                .filter { it.isNotEmpty() && it !in ignored }
                .toSet()
        val feedTokens = tokens(feedName)
        val bundledTokens = tokens(bundledName)
        if (feedTokens.isEmpty() || bundledTokens.isEmpty()) return false
        val shared = feedTokens.intersect(bundledTokens).size
        return shared * 2 >= minOf(feedTokens.size, bundledTokens.size)
    }
    /**
     * Today's verse: rotates by day-of-year over
     * [DailyVerseRotation.REFERENCES] so it *changes* daily without stored
     * state. Text is resolved from the bundled Bible (the same source as the
     * lectionary passages) in all three languages; a verse that cannot be
     * resolved falls back to the curated trilingual text so the card never
     * renders blank. Home displays this bundled text unchanged so the exact
     * verse link opens the same passage and edition in the reader.
     */
    val verseOfTheDay: VerseOfTheDay
        get() = dailyVerseFor(dateProvider())

    fun dailyVerseFor(date: CalendarDate): VerseOfTheDay {
        val key = date to _currentLanguage.value
        verseCache[key]?.let { return it }
        val referenceId = DailyVerseRotation.referenceFor(
            java.time.LocalDate.of(date.year, date.month, date.day)
        )
        val bundled = DevotionsAndHistoryData.verseOfTheDay
        val texts = AppLanguage.entries.associateWith { language ->
            studyScripturePassage(referenceId, language) ?: bundled.text.get(language)
        }
        val text = com.example.data.models.LocalizedText(
            texts.getValue(AppLanguage.ES),
            texts.getValue(AppLanguage.EN),
            texts.getValue(AppLanguage.PT)
        )
        return VerseOfTheDay(
            reference = studyScriptureLabel(referenceId, _currentLanguage.value, BibleEditionCatalog.initialDefault(_currentLanguage.value)),
            text = text,
            meditation = DailyVerseMeditation.meditation,
            spiritualChallenge = DailyVerseMeditation.challenge
        ).also {
            if (verseCache.size > 6) verseCache.clear()
            verseCache[key] = it
        }
    }
    val marianApparitions: List<MarianApparition> get() = devotionsCatalog.marian
    val christManifestations: List<ChristManifestation> get() = devotionsCatalog.christ

    // Doctrine & Church History
    val churchHistoryEpochs: List<ChurchHistoryEpoch> get() = DevotionsAndHistoryData.churchHistoryEpochs
    val churchSchisms: List<ChurchSchismHistory> get() = DevotionsAndHistoryData.churchSchisms
    val theTenCommandments: List<CommandmentExploration> get() = DoctrineAndSpiritualData.theTenCommandments
    val churchPrecepts: List<ChurchPrecept> get() = DoctrineAndSpiritualData.churchPrecepts
    val capitalSinsVsVirtues: List<CapitalSinVsVirtue> get() = DoctrineAndSpiritualData.capitalSinsVsVirtues
    val sinTheology: SinTheologyExplanation get() = DoctrineAndSpiritualData.sinTheology

    // Spiritual Life & Additions
    val viaCrucisStations: List<ViaCrucisStation> get() = DoctrineAndSpiritualData.viaCrucisStations
    val triviaQuestions: List<TriviaQuestion> get() = DoctrineAndSpiritualData.triviaQuestions
    val nearbyParishes: List<NearbyParish> get() = DoctrineAndSpiritualData.nearbyParishes
    val catholicNews: List<CatholicNewsArticle> get() = DoctrineAndSpiritualData.catholicNews

    /** The Didache (Doctrine of the Twelve Apostles), 16 chapters in ES/EN/PT. */
    val didacheChapters: List<com.example.data.models.DidacheChapter> get() = DidacheData.chapters
    val didacheIntro: com.example.data.models.LocalizedText get() = DidacheData.intro
    /** 101 Catholic Questions (apologetics Q&A) in ES/EN/PT. */
    val catholicQuestions: List<com.example.data.models.ApologeticsQuestion> get() = CatholicQuestionsData.questions
    /** Religious orders compendium + Church offices guide in ES/EN/PT. */
    val religiousOrders: List<com.example.data.models.ReligiousOrder> get() = ordersCatalog.orders
    val churchOffices: List<com.example.data.models.ChurchOffice> get() = ordersCatalog.offices
    /** Numeric and heading metadata only; the official Catechism is read at vatican.va. */
    val catechismOutline: List<CatechismOutlineSection> get() = CatechismOutline.sections
    val catechismParagraphCount: Int get() = CatechismOutline.totalParagraphs
    fun catechismSectionFor(number: Int) = CatechismOutline.sectionFor(number)

    // Flagship Additions: Pilgrimages, Habits, Calendar
    val globalPilgrimages: List<com.example.data.models.CatholicPilgrimageSanctuary> get() = PilgrimageAndHabitsData.globalPilgrimages
    val spiritualHabitsList: List<com.example.data.models.SpiritualHabitItem> get() = PilgrimageAndHabitsData.spiritualHabitsList
    /**
     * Today, then the next four weeks' Sundays, feasts, solemnities and days
     * of fast or abstinence, computed from the calendar rather than seeded.
     */
    val liturgicalCalendarDays: List<com.example.data.models.LiturgicalCalendarDay>
        get() = calendarAgenda()

    /**
     * C03: [today] and, over the next four weeks, Sundays, solemnities, feasts, commemorations, fast days and the
     * Fridays whose penance applies under [fridayPenance] (every Friday of Lent; others only by the reader's choice),
     * with the same [penanceOn] the reminders use. Each row carries its date. Passage texts are not resolved here.
     */
    fun calendarAgenda(
        today: CalendarDate = dateProvider(),
        rules: CalendarRules = _calendarRules.value,
        fridayPenance: com.example.data.notices.FridayPenance = com.example.data.notices.FridayPenance.OFF
    ): List<com.example.data.models.LiturgicalCalendarDay> =
        (0 until 28).map { today.plusDays(it) }.filter { date ->
            val info = LiturgicalCalendar.dayInfo(date, rules)
            date == today || date.isSunday || info.isFastDay ||
                com.example.data.notices.penanceOn(date, rules, fridayPenance) != null ||
                info.rank == CelebrationRank.SOLEMNITY || info.rank == CelebrationRank.FEAST ||
                info.rank == CelebrationRank.COMMEMORATION
        }.map { getLiturgicalDay(it, includeText = false, rules = rules, fridayPenance = fridayPenance) }
    val defaultHabitsToSeed: List<com.example.data.local.SpiritualHabitEntity> get() = PilgrimageAndHabitsData.defaultHabitsToSeed
    val defaultLiturgicalDaysToSeed: List<com.example.data.local.LiturgicalDayEntity> get() = PilgrimageAndHabitsData.defaultLiturgicalDaysToSeed
    val sinAvoiderCatalog: List<com.example.data.models.SinAvoiderOption> get() = PilgrimageAndHabitsData.sinAvoiderCatalog

    /**
     * Today's liturgical day, computed from the date rather than read from a
     * seeded list, so it stays correct in any year.
     */
    fun getCurrentLiturgicalDay(): com.example.data.models.LiturgicalCalendarDay =
        getLiturgicalDay(dateProvider())

    fun getLiturgicalDay(
        date: CalendarDate,
        includeText: Boolean = true,
        rules: CalendarRules = _calendarRules.value,
        /** C03: when given, the discipline shown is the one [penanceOn] applies (as the reminders and the clock do). */
        fridayPenance: com.example.data.notices.FridayPenance? = null
    ): com.example.data.models.LiturgicalCalendarDay {
        val info = LiturgicalCalendar.dayInfo(date, rules)
        val penance = fridayPenance?.let { com.example.data.notices.penanceOn(date, rules, it) }
        val monthNames = listOf(
            Triple("Enero", "January", "Janeiro"), Triple("Febrero", "February", "Fevereiro"),
            Triple("Marzo", "March", "Março"), Triple("Abril", "April", "Abril"),
            Triple("Mayo", "May", "Maio"), Triple("Junio", "June", "Junho"),
            Triple("Julio", "July", "Julho"), Triple("Agosto", "August", "Agosto"),
            Triple("Septiembre", "September", "Setembro"), Triple("Octubre", "October", "Outubro"),
            Triple("Noviembre", "November", "Novembro"), Triple("Diciembre", "December", "Dezembro")
        )
        val month = monthNames[info.date.month - 1]
        val reading = LectionaryData.entryFor(info.lectionaryKey, info.sundayCycle)

        val fasting = if (fridayPenance != null) when (penance) {
            // C03: celebration, discipline and private preference stay apart. No obligation is inferred from a rank.
            com.example.data.notices.PenanceDay.FAST_AND_ABSTINENCE -> LocalizedText(
                "Disciplina romana de ayuno y abstinencia: edad y normas locales aplicables", "Roman fasting and abstinence discipline: age and local rules apply", "Disciplina romana de jejum e abstinência: aplicam-se idade e normas locais"
            )
            com.example.data.notices.PenanceDay.ABSTINENCE -> LocalizedText(
                "Abstinencia: consulta las normas locales", "Abstinence: check local norms", "Abstinência: consulte as normas locais"
            )
            com.example.data.notices.PenanceDay.LOCAL_PENANCE -> com.example.data.notices.PenanceDay.LOCAL_PENANCE.requirements
            null -> if (date.isSunday) LocalizedText(
                "Domingo: día de la Eucaristía", "Sunday: the day of the Eucharist", "Domingo: dia da Eucaristia"
            ) else null
        } else when {
            info.isFastDay && info.isAbstinenceDay -> LocalizedText(
                "Disciplina romana de ayuno y abstinencia: edad y normas locales aplicables", "Roman fasting and abstinence discipline: age and local rules apply", "Disciplina romana de jejum e abstinência: aplicam-se idade e normas locais"
            )
            info.isAbstinenceDay -> LocalizedText(
                "Abstinencia: consulta las normas locales", "Abstinence: check local norms", "Abstinência: consulte as normas locais"
            )
            info.isHolyDayOfObligation -> LocalizedText(
                "Domingo: día de la Eucaristía", "Sunday: the day of the Eucharist", "Domingo: dia da Eucaristia"
            )
            else -> null
        }

        return com.example.data.models.LiturgicalCalendarDay(
            dayOfMonth = info.date.day,
            monthName = when (_currentLanguage.value) {
                AppLanguage.ES -> month.first
                AppLanguage.EN -> month.second
                AppLanguage.PT -> month.third
            },
            liturgicalColorHex = info.color.hex,
            seasonName = info.season.displayName,
            celebrationTitle = info.title,
            rank = info.rank.displayName,
            fastingRule = fasting,
            gospelVerseRef = reading?.gospel?.let { scriptureResolver.display(it, _currentLanguage.value) } ?: "",
            sundayCycle = LocalizedText(
                "Ciclo ${info.sundayCycle.name}", "Year ${info.sundayCycle.name}", "Ano ${info.sundayCycle.name}"
            ),
            weekdayCycle = info.weekdayCycle.displayName,
            isFastOrAbstinence = if (fridayPenance != null) penance != null else info.isFastDay || info.isAbstinenceDay,
            missalMeditation = if (!includeText) null else reading?.gospel?.let { scriptureResolver.passage(it, _currentLanguage.value) }
                ?.let { LocalizedText(it, it, it) },
            date = date
        )
    }



    // Vatican Scripture Study Course
    val scriptureStudyTracks: List<com.example.data.models.ScriptureCourseTrack>
        get() = studyTracks

    // Built-in tracks first, so saved selection indices keep their meaning; JSON courses follow.
    private val studyTracks: List<com.example.data.models.ScriptureCourseTrack> by lazy {
        val builtIn = listOf(CatholicBibleCourseData.track) + ScriptureStudyData.tracks
        builtIn + studyCoursesCatalog.tracks(builtIn)
    }

    /**
     * Study citations are Hebrew-numbered (Catechism) and resolve, by default, against the included edition
     * (never an optional one). [editionId] selects another edition; the psalm numbers are converted to its
     * numbering and the label shows both, e.g. "Sal 22 (21)". Mass readings and the verse of the day do not use this.
     */
    private fun studyResolver(editionId: String) = ScriptureResolver(
        bookName = { bookId, language -> BibleData.catholicCanonBooks.firstOrNull { it.id == bookId }?.name?.get(language) },
        versesOf = { bookId, chapter, language -> bibleProvider?.getVerses(bookId, chapter, language, editionId) ?: emptyList() },
        editionId = editionId
    )

    fun studyScriptureText(
        lesson: com.example.data.models.ScriptureLesson,
        language: AppLanguage,
        editionId: String = BibleEditionCatalog.initialDefault(language)
    ): String {
        if (lesson.scriptureReferences.isEmpty()) return lesson.biblicalPassageText.get(language)
        val resolver = studyResolver(editionId)
        val numbering = PsalmNumberingMap.numberingOf(editionId)
        // A reference with separate fragments (Mt 13,24-30.36-43) shows each fragment under its own heading,
        // so the omitted verses are visible as a gap rather than read as one continuous text.
        val passages = lesson.scriptureReferences.flatMap { studyFragments(it) }.map { raw ->
            val text = resolver.passage(raw, language, numbering) ?: return ""
            "${resolver.display(raw, language, numbering).replace(Regex("""(\d)-(\d)"""), "$1–$2")}\n$text"
        }
        return passages.joinToString("\n\n")
    }

    private fun studyFragments(raw: String): List<String> {
        val reference = com.example.data.liturgy.ScriptureReference.parse(raw) ?: return listOf(raw)
        if (reference.additionalRanges.isEmpty()) return listOf(raw)
        return reference.ranges.map { r ->
            val verses = when {
                r.verseStart == null -> if (r.endChapter != r.chapter) "-${r.endChapter}" else ""
                r.endChapter != r.chapter -> ":${r.verseStart}-${r.endChapter}:${r.verseEnd}"
                r.verseEnd == null || r.verseEnd == r.verseStart -> ":${r.verseStart}"
                else -> ":${r.verseStart}-${r.verseEnd}"
            }
            "${reference.bookId} ${r.chapter}$verses"
        }
    }

    fun studyScriptureLabel(raw: String, language: AppLanguage, editionId: String = BibleEditionCatalog.initialDefault(language)): String =
        studyResolver(editionId).display(raw, language, PsalmNumberingMap.numberingOf(editionId))

    /**
     * The lesson's citation as a list or header shows it: each structured reference with the book name of
     * [language] and [editionId]'s psalm numbering, joined by " · ". Builds labels only, never loads verses.
     * A lesson without structured references keeps its legacy label.
     */
    fun studyLessonReferenceLabel(
        lesson: com.example.data.models.ScriptureLesson,
        language: AppLanguage,
        editionId: String = BibleEditionCatalog.initialDefault(language)
    ): String {
        val references = lesson.scriptureReferences.map { com.example.data.liturgy.ScriptureReference.parse(it) }
        if (references.isEmpty() || references.any { it == null }) return lesson.biblicalReference
        val resolver = studyResolver(editionId)
        val numbering = PsalmNumberingMap.numberingOf(editionId)
        // Consecutive references to one book share its name: "Acts 2:1–4; 8:14–17", "Romans 5:1–11; 8:35–39".
        val groups = mutableListOf<MutableList<String>>()
        var previousBook: String? = null
        references.forEach { reference ->
            val ranges = resolver.displayRanges(reference!!, language, numbering, compact = true)
            if (reference.bookId == previousBook) groups.last() += ranges
            else groups += mutableListOf("${resolver.bookLabel(reference, language)} $ranges")
            previousBook = reference.bookId
        }
        return groups.joinToString(" · ") { it.joinToString("; ") }
    }

    internal fun studyScripturePassage(raw: String, language: AppLanguage): String? {
        val edition = BibleEditionCatalog.initialDefault(language)
        return studyResolver(edition).passage(raw, language, PsalmNumberingMap.numberingOf(edition))
    }

    /** A Hebrew-numbered citation of the doctrine answers, in the included Bible's own numbering. */
    fun foundationLabel(reference: com.example.data.liturgy.ScriptureReference, language: AppLanguage): String {
        val edition = BibleEditionCatalog.initialDefault(language)
        return studyResolver(edition).display(reference, language, PsalmNumberingMap.numberingOf(edition))
    }

    fun foundationVerses(reference: com.example.data.liturgy.ScriptureReference, language: AppLanguage): List<com.example.data.models.BibleVerse> {
        val edition = BibleEditionCatalog.initialDefault(language)
        val resolver = studyResolver(edition)
        return resolver.verses(resolver.convert(reference, PsalmNumberingMap.numberingOf(edition)), language)
    }

    /** Where the reader opens such a citation, in the Bible being read. */
    fun foundationTarget(reference: com.example.data.liturgy.ScriptureReference, language: AppLanguage): PlanBibleTarget =
        ReadingPlanLinks.bibleTarget(reference, resolvedEditionId(language = language))

    fun referenceLabel(reference: com.example.data.liturgy.ScriptureReference, language: AppLanguage): String =
        scriptureResolver.display(reference, language)

    fun referenceVerses(reference: com.example.data.liturgy.ScriptureReference, language: AppLanguage) =
        scriptureResolver.verses(reference, language)


    fun studyBibleEdition(language: AppLanguage): String = when (language) {
        AppLanguage.ES -> "Biblia Platense · edición incluida"
        AppLanguage.EN -> "Douay-Rheims-Challoner · included edition"
        AppLanguage.PT -> "Matos Soares · edição incluída"
    }

    // Official Vatican Night Prayer (Compline & Examen)
    val complineOffice: com.example.data.models.ComplineOffice get() = NightPrayerData.complineOffice
    val ignatianExamenSteps: List<com.example.data.models.IgnatianExamenStep> get() = NightPrayerData.ignatianExamenSteps

    // ------------------------------------------------------- cross-references

    /** A cross-reference as the reader shows it: label and opening words. */
    data class ResolvedCrossReference(
        val reference: CrossReference,
        val label: String,
        val preview: String
    )

    /** References from one verse, strongest first, with their text in [language]. */
    fun crossReferences(
        bookId: String,
        chapter: Int,
        verse: Int,
        language: AppLanguage = _currentLanguage.value,
        limit: Int = 60,
        editionId: String = _activeBibleEditionId.value
    ): List<ResolvedCrossReference> = resolveCrossReferences(
        crossReferenceTargets(bookId, chapter, verse, language, limit, editionId), language, editionId, chapterMemo()
    )

    /**
     * References from one verse, strongest first, without their text: what the arcs and the count need.
     * Same order and limit as [crossReferences]; opens no chapter.
     */
    fun crossReferenceTargets(
        bookId: String,
        chapter: Int,
        verse: Int,
        language: AppLanguage = _currentLanguage.value,
        limit: Int = 60,
        editionId: String = _activeBibleEditionId.value
    ): List<CrossReference> =
        crossReferenceIndex?.referencesFrom(VerseRef(bookId, chapter, verse), language, limit, editionId) ?: emptyList()

    /**
     * The chapter's own web before a verse is chosen: each verse's [perVerse] strongest links, in verse
     * order, as (source, target) pairs for the arcs. With [CrossReferenceTuning.lightFocus] off it is built
     * as before, from the resolved references (which quote every target).
     */
    fun chapterCrossReferenceFocus(
        bookId: String,
        chapter: Int,
        language: AppLanguage = _currentLanguage.value,
        editionId: String = _activeBibleEditionId.value,
        perVerse: Int = 3
    ): List<Pair<VerseRef, VerseRef>> =
        crossReferenceCounts(bookId, chapter, language, editionId).keys.sorted().flatMap { v ->
            val source = VerseRef(bookId, chapter, v)
            if (CrossReferenceTuning.lightFocus) crossReferenceTargets(bookId, chapter, v, language, perVerse, editionId).map { source to it.target }
            else crossReferences(bookId, chapter, v, language, perVerse, editionId).map { source to it.reference.target }
        }

    private fun chapterMemo(): HashMap<String, List<com.example.data.models.BibleVerse>>? =
        if (CrossReferenceTuning.reuseChapters) HashMap() else null

    private fun resolveCrossReferences(
        references: List<CrossReference>,
        language: AppLanguage,
        editionId: String,
        memo: HashMap<String, List<com.example.data.models.BibleVerse>>?
    ): List<ResolvedCrossReference> = references.map { ref ->
        ResolvedCrossReference(ref, referenceLabel(ref, language), referenceText(ref, language, editionId, memo))
    }

    /** How many references leave each verse of a chapter. */
    fun crossReferenceCounts(bookId: String, chapter: Int, language: AppLanguage = _currentLanguage.value, editionId: String = _activeBibleEditionId.value): Map<Int, Int> =
        crossReferenceIndex?.countsForChapter(bookId, chapter, language, editionId) ?: emptyMap()

    /** Every connection in the Bible, for the whole-Bible arc view. */
    fun allCrossReferences(language: AppLanguage = _currentLanguage.value, minVotes: Int = 0, editionId: String = _activeBibleEditionId.value): Sequence<Pair<VerseRef, VerseRef>> {
        CrossReferenceTuning.atlasReads.incrementAndGet()
        return crossReferenceIndex?.allConnections(language, minVotes, editionId) ?: emptySequence()
    }

    /** The whole canon laid on one line, in [language]'s own numbering. Safe to call from several IO readers. */
    fun bibleLine(language: AppLanguage = _currentLanguage.value, editionId: String = _activeBibleEditionId.value): BibleLine? {
        val key = "$editionId:${language.code}"
        synchronized(bibleLines) { bibleLines[key]?.let { return it } }
        val counts = bibleProvider?.verseCounts(language, editionId)?.takeIf { it.isNotEmpty() } ?: return null
        val line = BibleLine(counts, canonIds)
        return synchronized(bibleLines) { bibleLines.getOrPut(key) { line } }
    }

    /** A verse of a cited passage with the places it is cross-referenced (the strongest few). */
    data class PassageVerseReferences(
        val source: VerseRef,
        /** "Juan 3,16" in the numbering of the edition being read. */
        val citation: String,
        /** All the references the verse has; [references] holds the strongest ones. */
        val total: Int,
        val references: List<ResolvedCrossReference>
    )

    /**
     * What a course or plan citation offers as cross-references: the verses it covers that have
     * any, each with its strongest links, ready to be listed in a sheet.
     */
    data class PassageCrossReferences(
        /** The citation as the course or plan writes it, with the edition's psalm number when it differs. */
        val label: String,
        /** Verses the citation covers, with or without references. */
        val verseCount: Int,
        /** Verses with references, in reading order, capped at the requested maximum. */
        val verses: List<PassageVerseReferences>,
        /** Verses with references there were before the cap. */
        val versesWithReferences: Int,
        val totalReferences: Int
    ) {
        val truncated: Boolean get() = versesWithReferences > verses.size
    }

    /**
     * The verses a course or plan citation covers, in [editionId]'s own numbering. Citations are
     * Hebrew-numbered, so a psalm is first converted to the edition's psalter (Ps 23 is chapter 22 in
     * the Vulgate-numbered Bibles); the cross-reference tables are keyed to that numbering. A whole
     * chapter yields all its verses; unreadable citations or books the edition lacks yield none.
     */
    fun citedVerses(
        raw: String,
        editionId: String = resolvedEditionId(),
        language: AppLanguage = _currentLanguage.value,
        maxVerses: Int = 400
    ): List<VerseRef> {
        val parsed = com.example.data.liturgy.ScriptureReference.parse(raw) ?: return emptyList()
        val provider = bibleProvider ?: return emptyList()
        val converted = studyResolver(editionId).convert(parsed, PsalmNumberingMap.numberingOf(editionId))
        val out = LinkedHashSet<VerseRef>()
        for (range in converted.ranges) {
            if (range.chapter <= 0 || range.endChapter < range.chapter || range.endChapter - range.chapter > 150) continue
            for (chapter in range.chapter..range.endChapter) {
                val numbers = provider.getVerses(converted.bookId, chapter, language, editionId).map { it.number }
                if (numbers.isEmpty()) continue
                val first = if (chapter == range.chapter) range.verseStart ?: numbers.first() else numbers.first()
                val last = if (chapter == range.endChapter) range.verseEnd ?: range.verseStart ?: numbers.last() else numbers.last()
                for (n in numbers) if (n in first..last) {
                    out += VerseRef(converted.bookId, chapter, n)
                    if (out.size >= maxVerses) return out.toList()
                }
            }
        }
        return out.toList()
    }

    /** A citation in the Bible being read (its own words, numbering and book names), or null when that Bible lacks it. */
    fun chosenPassage(raw: String, language: AppLanguage, edition: String = _activeBibleEditionId.value): ChosenPassage? {
        val editionId = resolvedEditionId(edition, language)
        val provider = bibleProvider ?: return null
        val verses = citedVerses(raw, editionId, language)
        val first = verses.firstOrNull() ?: return null
        val text = verses.groupBy { it.chapter }.flatMap { (chapter, cited) ->
            val byNumber = provider.getVerses(first.bookId, chapter, language, editionId).associateBy { it.number }
            cited.mapNotNull { byNumber[it.verse]?.text?.get(language)?.trim()?.takeIf(String::isNotEmpty) }
        }.joinToString(" ")
        return ChosenPassage(studyScriptureLabel(raw, language, editionId), text, first.bookId, first.chapter,
            first.verse.takeIf { ':' in raw })
    }

    fun bookChapterLabel(passage: ChosenPassage, language: AppLanguage): String =
        "${BibleData.catholicCanonBooks.firstOrNull { it.id == passage.bookId }?.name?.get(language).orEmpty()} ${passage.chapter}".trim()

    fun bibleEditionName(edition: String, language: AppLanguage): String =
        bibleEditions?.edition(resolvedEditionId(edition, language))?.name.orEmpty()

    /**
     * Cross-references of a course or plan citation ([raw], e.g. `joh 3:16` or `psa 23`), grouped by
     * verse: the [perVerse] strongest links of each of the first [maxVerses] verses that have any.
     */
    fun passageCrossReferences(
        raw: String,
        language: AppLanguage = _currentLanguage.value,
        editionId: String = resolvedEditionId(),
        perVerse: Int = 3,
        maxVerses: Int = 40
    ): PassageCrossReferences {
        val cited = citedVerses(raw, editionId, language)
        val counts = HashMap<Pair<String, Int>, Map<Int, Int>>()
        val withReferences = cited.filter { v ->
            (counts.getOrPut(v.bookId to v.chapter) { crossReferenceCounts(v.bookId, v.chapter, language, editionId) }[v.verse] ?: 0) > 0
        }
        val total = withReferences.sumOf { v -> counts.getValue(v.bookId to v.chapter)[v.verse] ?: 0 }
        // One memo for the whole citation: neighbouring verses often quote the same chapters.
        val memo = chapterMemo()
        val groups = withReferences.take(maxVerses).map { v ->
            PassageVerseReferences(
                source = v,
                citation = referenceLabel(CrossReference(v, null, 0), language),
                total = counts.getValue(v.bookId to v.chapter)[v.verse] ?: 0,
                references = resolveCrossReferences(crossReferenceTargets(v.bookId, v.chapter, v.verse, language, perVerse, editionId), language, editionId, memo)
            )
        }
        return PassageCrossReferences(
            label = studyScriptureLabel(raw, language, editionId),
            verseCount = cited.size,
            verses = groups,
            versesWithReferences = withReferences.size,
            totalReferences = total
        )
    }

    private fun referenceLabel(ref: CrossReference, language: AppLanguage): String {
        val book = BibleData.catholicCanonBooks.firstOrNull { it.id == ref.target.bookId }
            ?.name?.get(language) ?: ref.target.bookId
        val sep = if (language == AppLanguage.EN) ":" else ","
        val start = "${ref.target.chapter}$sep${ref.target.verse}"
        val end = ref.end?.let { e ->
            if (e.chapter == ref.target.chapter) "-${e.verse}" else "\u2013${e.chapter}$sep${e.verse}"
        } ?: ""
        return "$book $start$end"
    }

    private fun referenceText(
        ref: CrossReference,
        language: AppLanguage,
        editionId: String,
        memo: HashMap<String, List<com.example.data.models.BibleVerse>>? = null
    ): String {
        val t = ref.target
        val provider = bibleProvider ?: return ""
        val read = {
            CrossReferenceTuning.chapterReads.incrementAndGet()
            provider.getVerses(t.bookId, t.chapter, language, editionId)
        }
        val verses = memo?.getOrPut("${t.bookId}:${t.chapter}") { read() } ?: read()
        val last = ref.end?.takeIf { it.chapter == t.chapter }?.verse ?: t.verse
        return verses.filter { it.number in t.verse..last }
            .joinToString(" ") { it.text.get(language) }
    }
}

private val FEAST_MONTH_NAMES = listOf(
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
