package com.example.data.prefs

import com.example.data.diagnostics.LogEvent
import com.example.data.news.MassReadingPreference
import com.example.data.diagnostics.AppLog
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import com.example.data.repository.PlanProgress
import com.example.data.repository.PlanProgressMath
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.models.AppLanguage
import com.example.data.liturgy.CalendarRules
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.onEach
import com.example.data.bookmarks.ReadingBookmark
import com.example.data.bookmarks.ReadingBookmarkCodec
import com.example.data.bookmarks.ReadingBookmarksSnapshot
import com.example.data.bookmarks.ReadingReference
import com.example.data.bouquet.BouquetCodec
import com.example.data.bouquet.SpiritualBouquet
import com.example.data.persistence.PersonalDataCommands
import com.example.data.practices.FirstMonthPractice
import com.example.data.practices.FirstMonthSeries
import com.example.data.practices.FirstMonthSeriesCodec
import com.example.data.practices.FirstMonthSeriesSnapshot
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import java.io.IOException
import java.time.LocalDate

private val Context.preferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "sancta_fides_preferences"
)

internal enum class RosaryLargeBeadFeedback { LONG, COUNTED;
    companion object {
        val Default = COUNTED
        fun fromStored(value: String?): RosaryLargeBeadFeedback =
            entries.firstOrNull { it.name == value } ?: Default
    }
}

/**
 * Every user-facing preference, persisted with DataStore so it survives process
 * death, independently of Room schema upgrades.
 */
data class UserPreferences(
    val language: AppLanguage,
    val designLanguage: String,
    val themePreset: String,
    val darkModeSetting: String,
    val fontFamilyChoice: String,
    val fontSizeScale: Float,
    val audioNarrationSpeed: Float,
    val activeBibleTranslationId: String,
    val isFullCccDownloaded: Boolean,
    /** False until the user has picked a language themselves. */
    val hasChosenLanguage: Boolean,
    val reduceMotion: Boolean = false,
    val reduceTransparency: Boolean = false,
    val highContrast: Boolean = false,
    /** Catholic1 dock icons: "LITURGICAL" (today's colour, default) or "THEME". */
    val dockIconTint: String = DEFAULT_DOCK_ICON_TINT,
    val calendarRules: CalendarRules = CalendarRules(),
    /** False means preferences could not be read, not that the user reset them. */
    val storageAvailable: Boolean = true,
    /** Default Bible edition per app language code (es/en/pt); a missing entry means that language's bundled Bible. */
    val bibleDefaultEditions: Map<String, String> = emptyMap(),
    /** Chosen narration voice names, keyed "es.leader" / "es.response"; a missing key means automatic. */
    val narrationVoices: Map<String, String> = emptyMap(),
    /** Narration sleep timer in minutes (0 = off, otherwise 15/30/60). */
    val narrationSleepMinutes: Int = 0,
    /** Only the public examination profile; private confession lists never enter preferences. */
    val confessionProfileId: String = "single"
) {
    companion object {
        /** Public profile identifiers; confession drafts are never preference values. */
        val CONFESSION_PROFILES = setOf("children", "youth", "married", "single", "consecrated")
        /** Allowed sleep-timer lengths in minutes; 0 means off. */
        val SLEEP_TIMER_OPTIONS = listOf(0, 15, 30, 60)
        /** Catholic1 is the only identity since 3.0; every stored id reads as it. */
        const val DEFAULT_DESIGN_LANGUAGE = "CATHOLIC1"
        const val DEFAULT_DOCK_ICON_TINT = "LITURGICAL"
        const val DEFAULT_THEME_PRESET = "LITURGICAL_DYNAMIC"
        const val DEFAULT_DARK_MODE = "SYSTEM"
        const val DEFAULT_FONT_FAMILY = "IDENTITY_DEFAULT"
    }
}

private const val MAX_ORATORY_PREFS = 64_000

class UserPreferencesStore(
    private val context: Context,
    private val dataStore: DataStore<Preferences> = context.preferencesDataStore
) {

    internal val backupDataStore: DataStore<Preferences> get() = dataStore

    private data class ReadSnapshot(val available: Boolean, val data: Preferences)
    private val readRevision = MutableStateFlow(0)
    @Volatile private var lastGood: Preferences? = null

    @OptIn(ExperimentalCoroutinesApi::class)
    private val snapshots: Flow<ReadSnapshot> = readRevision.flatMapLatest {
        dataStore.data.map { ReadSnapshot(true, it) }.catch { error ->
            if (error is IOException) {AppLog.failure(LogEvent.PREFERENCES_READ,error);emit(ReadSnapshot(false, lastGood ?: emptyPreferences()))}
            else throw error
        }
    }.onEach { if (it.available) lastGood = it.data }

    fun retryRead() { readRevision.value++ }

    private suspend fun editPreference(key: String, transform: suspend (MutablePreferences) -> Unit) {
        PersonalDataCommands.execute("preferences:$key") { dataStore.edit(transform); retryRead() }
    }

    internal val readingBookmarks: Flow<ReadingBookmarksSnapshot> = snapshots.map { snapshot ->
        val entries = snapshot.data.asMap().mapNotNull { (key, value) ->
            if (key.name.startsWith(ReadingBookmarkCodec.PREFIX) && value is String) {
                ReadingBookmarkCodec.decode(key.name, value)
            } else null
        }.sortedWith(compareByDescending<ReadingBookmark> { it.createdAtMillis }.thenBy { it.reference.key })
        ReadingBookmarksSnapshot(snapshot.available, entries)
    }

    internal suspend fun saveReadingBookmark(bookmark: ReadingBookmark, onlyIfMissing: Boolean = false) {
        val key = ReadingBookmarkCodec.preferenceKey(bookmark.reference)
        val preference = stringPreferencesKey(key)
        val serialized = ReadingBookmarkCodec.encode(bookmark)
        require(ReadingBookmarkCodec.isPortableShape(serialized) && ReadingBookmarkCodec.decode(key, serialized) != null)
        editPreference(key) { if (!onlyIfMissing || it[preference] == null) it[preference] = serialized }
    }

    internal suspend fun removeReadingBookmark(reference: ReadingReference): ReadingBookmark? {
        val key = ReadingBookmarkCodec.preferenceKey(reference)
        var removed: ReadingBookmark? = null
        editPreference(key) { removed = it.remove(stringPreferencesKey(key))?.let { raw -> ReadingBookmarkCodec.decode(key, raw) } }
        return removed
    }

    internal val bouquets: Flow<List<SpiritualBouquet>> = snapshots.map { snapshot ->
        snapshot.data.asMap().mapNotNull { (key, value) ->
            if (key.name.startsWith(BouquetCodec.PREFIX)) BouquetCodec.decode(key.name, value as? String) else null
        }.sortedWith(compareByDescending<SpiritualBouquet> { it.createdAt }.thenBy { it.id })
    }

    internal suspend fun saveBouquet(bouquet: SpiritualBouquet) {
        val key = BouquetCodec.key(bouquet.id)
        val raw = BouquetCodec.encode(bouquet.copy(updatedAt = System.currentTimeMillis()))
        requireNotNull(BouquetCodec.decode(key, raw))
        editPreference(key) { it[stringPreferencesKey(key)] = raw }
    }

    /** Edits what is stored, not what the screen last saw, so two quick taps both count. */
    internal suspend fun updateBouquet(id: String, edit: (SpiritualBouquet) -> SpiritualBouquet) {
        val key = BouquetCodec.key(id)
        val preference = stringPreferencesKey(key)
        editPreference(key) { prefs ->
            BouquetCodec.decode(key, prefs[preference])?.let {
                val raw = BouquetCodec.encode(edit(it).copy(updatedAt = System.currentTimeMillis()))
                requireNotNull(BouquetCodec.decode(key, raw))
                prefs[preference] = raw
            }
        }
    }

    internal suspend fun deleteBouquet(id: String) {
        val key = BouquetCodec.key(id)
        editPreference(key) { it.remove(stringPreferencesKey(key)) }
    }

    private val VOICE_KEYS = listOf("es", "en", "pt").flatMap { l ->
        listOf("leader", "response").map { r -> "$l.$r" to stringPreferencesKey("narration_voice_${l}_$r") }
    }.toMap()

    private object Keys {
        val ORATORY_PREFS = stringPreferencesKey(com.example.data.backup.OratoryBackup.KEY)
        val MASS_READING_SOURCE = stringPreferencesKey("mass_reading_source")
        val ROSARY_LARGE_BEAD_FEEDBACK = stringPreferencesKey("rosary_large_bead_feedback")
        val ROSARY_LOOK = stringPreferencesKey("rosary_look")
        val EPIPHANY_SUNDAY = booleanPreferencesKey("calendar_epiphany_sunday")
        val ASCENSION_SUNDAY = booleanPreferencesKey("calendar_ascension_sunday")
        val CORPUS_SUNDAY = booleanPreferencesKey("calendar_corpus_sunday")
        val LANGUAGE = stringPreferencesKey("language")
        val HAS_CHOSEN_LANGUAGE = booleanPreferencesKey("has_chosen_language")
        val DESIGN_LANGUAGE = stringPreferencesKey("design_language")
        val THEME_PRESET = stringPreferencesKey("theme_preset")
        val REDUCE_MOTION = booleanPreferencesKey("reduce_motion")
        val REDUCE_TRANSPARENCY = booleanPreferencesKey("reduce_transparency")
        val HIGH_CONTRAST = booleanPreferencesKey("high_contrast")
        val DOCK_ICON_TINT = stringPreferencesKey("dock_icon_tint")
        val DARK_MODE = stringPreferencesKey("dark_mode_setting")
        val FONT_FAMILY = stringPreferencesKey("font_family_choice")
        val FONT_SCALE = floatPreferencesKey("font_size_scale")
        val NARRATION_SPEED = floatPreferencesKey("audio_narration_speed")
        val CONFESSION_PROFILE = stringPreferencesKey("confession_profile")
        val NARRATION_SLEEP_MINUTES = intPreferencesKey("narration_sleep_minutes")
        val BIBLE_TRANSLATION = stringPreferencesKey("active_bible_translation_id")
        val BIBLE_DEFAULTS = stringPreferencesKey("bible_default_editions")
        val FULL_CCC_DOWNLOADED = booleanPreferencesKey("is_full_ccc_downloaded")
        /** Guided learning tracks: highest reached question number per track,
         *  encoded "trackIndex:questionNumber,trackIndex:questionNumber". */
        val TRACK_PROGRESS = stringPreferencesKey("track_progress")
        val READ_QUESTIONS = stringSetPreferencesKey("read_questions_v2")
        val LAST_QUESTION = intPreferencesKey("last_read_question")
    }

    internal val massReadingPreference: Flow<MassReadingPreference> = snapshots.map { snapshot ->
        MassReadingPreference.entries.firstOrNull { it.name == snapshot.data[Keys.MASS_READING_SOURCE] }
            ?: MassReadingPreference.VATICAN
    }

    /** PRIV-07: Mi oratorio's settings and «Mis ambientes», as its page writes them, so the backup carries them. */
    internal suspend fun oratoryPrefs(): String? {
        PersonalDataCommands.awaitIdle()
        return runCatching { dataStore.data.map { it[Keys.ORATORY_PREFS] }.firstOrNull() }.getOrNull()
    }

    /** The candle chosen in Mi oratorio and its two habits, for the rest of the app. */
    internal val oratoryCandle: Flow<OratoryCandleChoice> = snapshots.map { it.data[Keys.ORATORY_PREFS] }
        .distinctUntilChanged().map(OratoryCandleChoice::of)

    /** Runs to its end even if the oratory closes meanwhile. */
    internal fun submitOratoryPrefs(json: String?) {
        if ((json?.length ?: 0) > MAX_ORATORY_PREFS) return
        PersonalDataCommands.submit("preferences:oratory") { dataStore.edit { if (json == null) it.remove(Keys.ORATORY_PREFS) else it[Keys.ORATORY_PREFS] = json } }
    }

    internal suspend fun setMassReadingPreference(source: MassReadingPreference) {
        editPreference("setMassReadingPreference") { it[Keys.MASS_READING_SOURCE] = source.name }
    }

    internal val rosaryLargeBeadFeedback: Flow<RosaryLargeBeadFeedback> = snapshots.map { snapshot ->
        RosaryLargeBeadFeedback.fromStored(snapshot.data[Keys.ROSARY_LARGE_BEAD_FEEDBACK])
    }

    internal suspend fun setRosaryLargeBeadFeedback(mode: RosaryLargeBeadFeedback) {
        editPreference("setRosaryLargeBeadFeedback") { it[Keys.ROSARY_LARGE_BEAD_FEEDBACK] = mode.name }
    }

    /** What the person's rosary is made of, as `RosaryLook.stored`; null until they choose. */
    internal val rosaryLook: Flow<String?> = snapshots.map { it.data[Keys.ROSARY_LOOK] }

    internal suspend fun setRosaryLook(stored: String) {
        editPreference("setRosaryLook") { it[Keys.ROSARY_LOOK] = stored }
    }

    // ---- Reading plans: per plan id, the start epoch day (LONG) and completed days (compact STRING).
    // Plain preference keys, so the settings backup group carries them without a schema change.
    private fun planStartKey(id: String) = longPreferencesKey("plan_start_$id")
    private fun planDoneKey(id: String) = stringPreferencesKey("plan_done_$id")
    private fun requirePlanId(id: String) = require(id.matches(Regex("[a-z0-9_]{1,40}")))

    private fun readPlan(prefs: Preferences, id: String) = PlanProgress(
        startEpochDay = prefs[planStartKey(id)],
        done = PlanProgressMath.decode(prefs[planDoneKey(id)])
    )

    /** Progress of every plan that has a start date or any completed day, by plan id. */
    val planProgress: Flow<Map<String, PlanProgress>> = snapshots.map { snapshot ->
        val ids = snapshot.data.asMap().keys.mapNotNull { key ->
            when {
                key.name.startsWith("plan_start_") -> key.name.removePrefix("plan_start_")
                key.name.startsWith("plan_done_") -> key.name.removePrefix("plan_done_")
                else -> null
            }
        }.toSet()
        ids.associateWith { readPlan(snapshot.data, it) }
    }

    /** Starts (or re-dates) a plan; completed days are kept. */
    suspend fun setPlanStart(id: String, epochDay: Long) {
        requirePlanId(id)
        editPreference("setPlanStart") { it[planStartKey(id)] = epochDay }
    }

    suspend fun setPlanDayDone(id: String, day: Int, done: Boolean) {
        requirePlanId(id)
        require(day in 1..3660)
        editPreference("setPlanDayDone") { prefs ->
            val current = PlanProgressMath.decode(prefs[planDoneKey(id)])
            val next = if (done) current + day else current - day
            if (next.isEmpty()) prefs.remove(planDoneKey(id)) else prefs[planDoneKey(id)] = PlanProgressMath.encode(next)
        }
    }

    /** Moves the start so the first uncompleted day is [todayEpochDay]'s day; completed days are kept. */
    suspend fun rebasePlan(id: String, todayEpochDay: Long, totalDays: Int) {
        requirePlanId(id)
        editPreference("rebasePlan") { prefs ->
            PlanProgressMath.rebasedStart(todayEpochDay, PlanProgressMath.decode(prefs[planDoneKey(id)]), totalDays)
                ?.let { prefs[planStartKey(id)] = it }
        }
    }

    /** Forgets the start date and every completed day of the plan. */
    suspend fun restartPlan(id: String) {
        requirePlanId(id)
        editPreference("restartPlan") { it.remove(planStartKey(id)); it.remove(planDoneKey(id)) }
    }

    // ---- First Fridays / Saturdays: one atomic preference for each independent run.
    private fun readFirstMonthSeries(prefs: Preferences, practice: FirstMonthPractice): FirstMonthSeries? {
        val key = FirstMonthSeriesCodec.key(practice)
        val raw = prefs.asMap().entries.firstOrNull { it.key.name == key }?.value
            ?: return FirstMonthSeries()
        return (raw as? String)?.let { FirstMonthSeriesCodec.decode(practice, it) }
    }

    internal val firstMonthSeries: Flow<FirstMonthSeriesSnapshot> = snapshots.map { snapshot ->
        val decoded = FirstMonthPractice.entries.associateWith { readFirstMonthSeries(snapshot.data, it) }
        FirstMonthSeriesSnapshot(
            storageAvailable = snapshot.available,
            series = decoded.mapNotNull { (practice, series) -> series?.let { practice to it } }.toMap(),
            invalidPractices = decoded.filterValues { it == null }.keys,
        )
    }

    private suspend fun updateFirstMonthSeries(
        practice: FirstMonthPractice,
        recoverInvalid: Boolean = false,
        transform: (FirstMonthSeries) -> FirstMonthSeries,
    ) {
        val key = FirstMonthSeriesCodec.key(practice)
        // A retry must not perform an old date-sensitive command on a different civil day.
        val requestedOn = LocalDate.now()
        editPreference(key) { prefs ->
            if (LocalDate.now() != requestedOn) throw IOException("First-month command expired")
            val current = readFirstMonthSeries(prefs, practice)
            if (current == null && !recoverInvalid) throw IOException("Invalid first-month series")
            val next = transform(current ?: FirstMonthSeries())
            if (next != current) {
                // Remove a corrupt value even if its stored DataStore type is wrong.
                prefs.asMap().keys.filter { it.name == key }.forEach { prefs.remove(it) }
                prefs[stringPreferencesKey(key)] = FirstMonthSeriesCodec.encode(practice, next)
            }
        }
    }

    internal suspend fun startFirstMonthSeries(practice: FirstMonthPractice, today: LocalDate = LocalDate.now(), doneThisMonth: Boolean = false) =
        updateFirstMonthSeries(practice) { if (it.startedOn == null) FirstMonthSeries.start(practice, today, doneThisMonth) else it }

    internal suspend fun markFirstMonthSeries(practice: FirstMonthPractice, today: LocalDate = LocalDate.now()) =
        updateFirstMonthSeries(practice) { it.mark(practice, today) }

    /** Only call after explicit user confirmation when a series already exists. */
    internal suspend fun restartFirstMonthSeries(practice: FirstMonthPractice, today: LocalDate = LocalDate.now(), doneThisMonth: Boolean = false) =
        updateFirstMonthSeries(practice, recoverInvalid = true) { it.restart(practice, today, doneThisMonth) }

    /** Track index for a 1-based question number in the three guided tracks
     *  (Fundamentos Q1-40, Iglesia y sacramentos Q41-60, Vida y moral Q61-101);
     *  null when the question is outside every track. */
    fun trackIndexForQuestion(questionNumber: Int): Int? = when (questionNumber) {
        in 1..40 -> 0
        in 41..60 -> 1
        in 61..101 -> 2
        else -> null
    }

    fun parseTrackProgress(raw: String?): Map<Int, Int> =
        raw.orEmpty().split(',').mapNotNull { entry ->
            val parts = entry.split(':')
            if (parts.size != 2) return@mapNotNull null
            val track = parts[0].trim().toIntOrNull() ?: return@mapNotNull null
            val reached = parts[1].trim().toIntOrNull() ?: return@mapNotNull null
            track to reached
        }.toMap()

    /** Highest reached question number per guided track (1-based; 0/absent = not started). */
    val trackProgress: Flow<Map<Int, Int>> = snapshots.map { parseTrackProgress(it.data[Keys.TRACK_PROGRESS]) }

    /** Legacy high-water marks prove their endpoint was opened, not all earlier questions. */
    private fun readQuestions(prefs: Preferences): Set<Int> =
        prefs[Keys.READ_QUESTIONS]?.mapNotNull { it.toIntOrNull()?.takeIf { n -> n in 1..101 } }?.toSet()
            ?: parseTrackProgress(prefs[Keys.TRACK_PROGRESS]).values.filter { it in 1..101 }.toSet()

    val visitedQuestions: Flow<Set<Int>> = snapshots.map { readQuestions(it.data) }
    val lastReadQuestion: Flow<Int?> = snapshots.map {
        it.data[Keys.LAST_QUESTION] ?: parseTrackProgress(it.data[Keys.TRACK_PROGRESS]).values.maxOrNull()
    }

    /** Records [questionNumber] (1-based) as reached for its track, never lowering it. */
    suspend fun recordTrackProgress(questionNumber: Int) {
        val track = trackIndexForQuestion(questionNumber) ?: return
        editPreference("recordTrackProgress") { prefs ->
            prefs[Keys.READ_QUESTIONS] = (readQuestions(prefs) + questionNumber).map { it.toString() }.toSet()
            prefs[Keys.LAST_QUESTION] = questionNumber
            val current = parseTrackProgress(prefs[Keys.TRACK_PROGRESS])
            val merged = current.toMutableMap()
            merged[track] = maxOf(merged[track] ?: 0, questionNumber)
            prefs[Keys.TRACK_PROGRESS] = merged.entries
                .sortedBy { it.key }
                .joinToString(",") { "${it.key}:${it.value}" }
        }
    }

    /** Direct setter for one track's reached question number (never lowers it). */
    suspend fun setTrackProgress(trackIndex: Int, questionNumber: Int) {
        require(trackIndexForQuestion(questionNumber) == trackIndex)
        editPreference("setTrackProgress") { prefs ->
            prefs[Keys.READ_QUESTIONS] = (readQuestions(prefs) + questionNumber).map { it.toString() }.toSet()
            prefs[Keys.LAST_QUESTION] = questionNumber
            val current = parseTrackProgress(prefs[Keys.TRACK_PROGRESS])
            val merged = current.toMutableMap()
            merged[trackIndex] = maxOf(merged[trackIndex] ?: 0, questionNumber)
            prefs[Keys.TRACK_PROGRESS] = merged.entries
                .sortedBy { it.key }
                .joinToString(",") { "${it.key}:${it.value}" }
        }
    }

    /**
     * Emits the stored preferences, falling back to defaults for anything unset.
     * A failed read keeps the last known values (or temporary defaults) and
     * explicitly marks storage unavailable. Reading never resets the file.
     */
    val preferences: Flow<UserPreferences> = snapshots
        .map { snapshot ->
            val stored = snapshot.data
            val code = stored[Keys.LANGUAGE]
            UserPreferences(
                // AppLanguage.fromCode falls back to the device locale when unset.
                language = AppLanguage.fromCode(code ?: ""),
                storageAvailable = snapshot.available,
                hasChosenLanguage = stored[Keys.HAS_CHOSEN_LANGUAGE] ?: (code != null),
                calendarRules = CalendarRules(stored[Keys.EPIPHANY_SUNDAY] ?: false,
                    stored[Keys.ASCENSION_SUNDAY] ?: false, stored[Keys.CORPUS_SUNDAY] ?: false),
                designLanguage = canonicalDesign(stored[Keys.DESIGN_LANGUAGE]),
                reduceMotion = stored[Keys.REDUCE_MOTION] ?: false,
                reduceTransparency = stored[Keys.REDUCE_TRANSPARENCY] ?: false,
                highContrast = stored[Keys.HIGH_CONTRAST] ?: false,
                dockIconTint = if (stored[Keys.DOCK_ICON_TINT] == "THEME") "THEME" else UserPreferences.DEFAULT_DOCK_ICON_TINT,
                themePreset = stored[Keys.THEME_PRESET]
                    ?: UserPreferences.DEFAULT_THEME_PRESET,
                darkModeSetting = stored[Keys.DARK_MODE]
                    ?: UserPreferences.DEFAULT_DARK_MODE,
                fontFamilyChoice = stored[Keys.FONT_FAMILY]
                    ?: UserPreferences.DEFAULT_FONT_FAMILY,
                fontSizeScale = stored[Keys.FONT_SCALE] ?: 1.0f,
                audioNarrationSpeed = stored[Keys.NARRATION_SPEED] ?: 1.0f,
                confessionProfileId = stored[Keys.CONFESSION_PROFILE]?.takeIf { it in UserPreferences.CONFESSION_PROFILES } ?: "single",
                narrationSleepMinutes = (stored[Keys.NARRATION_SLEEP_MINUTES] ?: 0).takeIf { it in UserPreferences.SLEEP_TIMER_OPTIONS } ?: 0,
                activeBibleTranslationId = stored[Keys.BIBLE_TRANSLATION] ?: "jerusalem",
                isFullCccDownloaded = stored[Keys.FULL_CCC_DOWNLOADED] ?: false,
                bibleDefaultEditions = parseBibleDefaults(stored[Keys.BIBLE_DEFAULTS]),
                narrationVoices = VOICE_KEYS.mapNotNull { (id, key) -> stored[key]?.takeIf { it.isNotBlank() }?.let { id to it } }.toMap(),
            )
        }

    suspend fun setConfessionProfile(id: String) {
        require(id in UserPreferences.CONFESSION_PROFILES)
        editPreference("setConfessionProfile") { it[Keys.CONFESSION_PROFILE] = id }
    }

    suspend fun setCalendarRules(rules: CalendarRules) {
        editPreference("setCalendarRules") {
            it[Keys.EPIPHANY_SUNDAY] = rules.epiphanyOnSunday
            it[Keys.ASCENSION_SUNDAY] = rules.ascensionOnSunday
            it[Keys.CORPUS_SUNDAY] = rules.corpusChristiOnSunday
        }
    }

    suspend fun setCalendarTransfer(celebration: String, onSunday: Boolean) {
        val key = when (celebration) {
            "epiphany" -> Keys.EPIPHANY_SUNDAY
            "ascension" -> Keys.ASCENSION_SUNDAY
            "corpus" -> Keys.CORPUS_SUNDAY
            else -> error("Unknown calendar transfer")
        }
        editPreference("setCalendarTransfer") { it[key] = onSunday }
    }

    suspend fun setLanguage(language: AppLanguage) {
        editPreference("setLanguage") {
            it[Keys.LANGUAGE] = language.code
            it[Keys.HAS_CHOSEN_LANGUAGE] = true
        }
    }

    suspend fun setDesignLanguage(id: String) {
        editPreference("setDesignLanguage") { it[Keys.DESIGN_LANGUAGE] = canonicalDesign(id) }
    }

    /** Catholic1 is the single identity: Lumen, Classic, Glass, Sanctuary and any old id read as it. */
    @Suppress("UNUSED_PARAMETER")
    private fun canonicalDesign(id: String?): String = UserPreferences.DEFAULT_DESIGN_LANGUAGE

    suspend fun setDockIconTint(value: String) {
        editPreference("setDockIconTint") { it[Keys.DOCK_ICON_TINT] = if (value == "THEME") "THEME" else UserPreferences.DEFAULT_DOCK_ICON_TINT }
    }

    suspend fun setReduceMotion(value: Boolean) {
        editPreference("setReduceMotion") { it[Keys.REDUCE_MOTION] = value }
    }

    suspend fun setReduceTransparency(value: Boolean) {
        editPreference("setReduceTransparency") { it[Keys.REDUCE_TRANSPARENCY] = value }
    }

    suspend fun setHighContrast(value: Boolean) {
        editPreference("setHighContrast") { it[Keys.HIGH_CONTRAST] = value }
    }

    suspend fun setThemePreset(id: String) {
        editPreference("setThemePreset") { it[Keys.THEME_PRESET] = id }
    }

    suspend fun setDarkModeSetting(setting: String) {
        editPreference("setDarkModeSetting") { it[Keys.DARK_MODE] = setting }
    }

    suspend fun setFontFamilyChoice(choice: String) {
        editPreference("setFontFamilyChoice") { it[Keys.FONT_FAMILY] = com.example.data.models.FontChoice.fromId(choice).id }
    }

    suspend fun setFontSizeScale(scale: Float) {
        editPreference("setFontSizeScale") { it[Keys.FONT_SCALE] = scale }
    }

    /** [name] null restores automatic selection. [language] is es/en/pt, [role] leader/response. */
    suspend fun setNarrationVoice(language: String, role: String, name: String?) {
        val key = VOICE_KEYS["$language.$role"] ?: return
        editPreference("setNarrationVoice") { if (name.isNullOrBlank()) it.remove(key) else it[key] = name }
    }

    suspend fun setNarrationSleepMinutes(minutes: Int) {
        val value = minutes.takeIf { it in UserPreferences.SLEEP_TIMER_OPTIONS } ?: 0
        editPreference("setNarrationSleepMinutes") { it[Keys.NARRATION_SLEEP_MINUTES] = value }
    }

    suspend fun setAudioNarrationSpeed(speed: Float) {
        editPreference("setAudioNarrationSpeed") { it[Keys.NARRATION_SPEED] = speed }
    }

    /** Stored as "es=id,en=id,pt=id". */
    private fun parseBibleDefaults(raw: String?): Map<String, String> =
        raw.orEmpty().split(',').mapNotNull { part ->
            part.split('=').takeIf { it.size == 2 && it[0].isNotBlank() && it[1].isNotBlank() }?.let { it[0].trim() to it[1].trim() }
        }.toMap()

    suspend fun setBibleDefaultEdition(languageCode: String, editionId: String) {
        editPreference("setBibleDefaultEdition") { prefs ->
            val merged = parseBibleDefaults(prefs[Keys.BIBLE_DEFAULTS]) + (languageCode to editionId)
            prefs[Keys.BIBLE_DEFAULTS] = merged.entries.joinToString(",") { "${it.key}=${it.value}" }
        }
    }

    suspend fun setActiveBibleTranslationId(id: String) {
        editPreference("setActiveBibleTranslationId") { it[Keys.BIBLE_TRANSLATION] = id }
    }

    suspend fun setFullCccDownloaded(downloaded: Boolean) {
        editPreference("setFullCccDownloaded") { it[Keys.FULL_CCC_DOWNLOADED] = downloaded }
    }

    /** Writes an entire appearance selection in one transaction. */
    suspend fun saveAppearance(
        designLanguage: String,
        themePreset: String,
        darkModeSetting: String,
        fontFamilyChoice: String,
        fontSizeScale: Float,
        audioNarrationSpeed: Float,
        updateFontFamily: Boolean = true
    ) {
        editPreference("saveAppearance") {
            it[Keys.DESIGN_LANGUAGE] = canonicalDesign(designLanguage)
            it[Keys.THEME_PRESET] = themePreset
            it[Keys.DARK_MODE] = darkModeSetting
            if (updateFontFamily) it[Keys.FONT_FAMILY] = com.example.data.models.FontChoice.fromId(fontFamilyChoice).id
            it[Keys.FONT_SCALE] = fontSizeScale
            it[Keys.NARRATION_SPEED] = audioNarrationSpeed
        }
    }
}

/** What the other screens need of Mi oratorio's settings: which of its ten candles, and whether it is still. */
internal data class OratoryCandleChoice(
    val kind: Int = 0,
    /** How its flame burns; see FlameStyle. */
    val flame: Int = 0,
    val still: Boolean = false,
    val keepOn: Boolean = false,
    /** The last sounds chosen there, to start from when the person raises a volume from silence. */
    val candleTrack: String = "candle",
    val musicTrack: String = "vidi"
) {
    companion object {
        fun of(json: String?): OratoryCandleChoice = runCatching {
            val p = org.json.JSONObject(json ?: return OratoryCandleChoice())
            fun track(name: String, fallback: String) =
                p.optJSONObject(name)?.optString("track")?.takeIf { it.isNotEmpty() && it != "none" } ?: fallback
            OratoryCandleChoice(p.optInt("kind").coerceIn(0, 9), p.optInt("flame").coerceIn(0, 5), p.optBoolean("still"), p.optBoolean("keepOn"),
                track("candle", "candle"), track("music", "vidi"))
        }.getOrDefault(OratoryCandleChoice())
    }
}
