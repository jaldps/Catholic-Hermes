package com.example.data.audio

import com.example.data.diagnostics.LogEvent
import com.example.data.diagnostics.AppLog
import com.example.data.diagnostics.NarrationTrace
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.data.models.AppLanguage
import com.example.data.prefs.UserPreferencesStore
import com.example.ui.screens.NarrationFormulaCatalog
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

/**
 * Who the narrator voices in a prayer said as leader and response.
 * [MALE] voices only the leader's half (you answer), [FEMALE] only the
 * response (you lead), [DUAL_DIALOGUE] both, in two voices.
 */
enum class RecitationVoiceMode {
    MALE,
    FEMALE,
    DUAL_DIALOGUE // Leader in male, response in female (or vice versa)
}

/**
 * Spoken recitation for the whole app.
 *
 * - The app language is applied as soon as the engine is ready (a language
 *   requested before initialisation is remembered, not dropped).
 * - The saved narration speed preference scales the speech rate.
 * - [speakDialogue] honours [voiceMode].
 * - Text longer than the engine's input limit (4000 chars) is split at
 *   sentence boundaries and queued, so long novenas are read whole.
 * - [stop] cancels everything pending, including the queued response half
 *   of a dialogue, so a quick Next never overlaps two voices.
 *
 * [currentlySpeaking] always carries the full text of the part being read
 * (never a chunk), so callers can compare it with what they display.
 */
enum class VoiceAvailability { INITIALIZING, READY, MISSING_DATA, UNSUPPORTED, ENGINE_ERROR, PLAYBACK_ERROR }

/**
 * Where a recitation stands, for the screens (performance plan, F1C). [LiturgicalTtsManager.isPlaying]
 * keeps its meaning (true from the accepted request to the real end of the last audio); this only
 * says more about that time.
 *
 * - [IDLE]: nothing accepted, finished or stopped.
 * - [ACCEPTED]: accepted and on time: the chime, the breath between leader and response, the
 *   short wait before a voice starts, or the moment between two chunks. Never shown as a wait.
 * - [PREPARING]: a voice should already be heard and its audio is still being made (no prayer
 *   pause is pending). A screen shows «Preparing voice…» only when this lasts (F1D: 250 ms).
 * - [AUDIBLE]: a voice is being heard.
 * - [PAUSED]: interrupted (pause, call, headphones, focus); [LiturgicalTtsManager.resume] continues.
 */
enum class NarrationPhase { IDLE, ACCEPTED, PREPARING, AUDIBLE, PAUSED }

/**
 * What the next request will say first, given with the current one so its offline audio can be
 * made while the current one is heard (performance plan, F1C; wired by the readers in F1D). It is
 * a hint: nothing is said until that next request comes, and it is used only if that request
 * starts exactly so, with the same voice, speed and language. Prepared only after the last chunk
 * of the current request has started, so there is still one synthesis at a time and at most one
 * chunk ready ahead; discarded on stop, pause, a change or a different request.
 */
class UpcomingSpeech private constructor(
    internal val leader: String,
    internal val response: String,
    internal val dialogue: Boolean,
    internal val female: Boolean
) {
    companion object {
        /** The next request will be `speakSingle(text, isFemaleVoice)`. */
        fun single(text: String, isFemaleVoice: Boolean = false) = UpcomingSpeech(text, "", dialogue = false, female = isFemaleVoice)
        /** The next request will be `speakDialogue(leaderText, responseText)`. */
        fun dialogue(leaderText: String, responseText: String) = UpcomingSpeech(leaderText, responseText, dialogue = true, female = false)
    }
}

class LiturgicalTtsManager(context: Context) : TextToSpeech.OnInitListener {
    // A retained Rosary holder must never keep the destroyed Activity alive.
    private val context = context.applicationContext

    private var tts: TextToSpeech? = null
    private var isInitialized = false
    private var androidAvailability = VoiceAvailability.INITIALIZING
    internal val piperVoices = PiperVoiceStore.get(this.context)

    /** Ready only when the requested app language is supported by the engine. */
    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()
    private val _availability = MutableStateFlow(VoiceAvailability.INITIALIZING)
    val availability = _availability.asStateFlow()
    private val _playbackIssue = MutableStateFlow<VoiceAvailability?>(null)
    val playbackIssue = _playbackIssue.asStateFlow()

    fun dismissPlaybackIssue() { _playbackIssue.value = null }

    fun requestPlayback(): Boolean {
        if (_isReady.value) return true
        _playbackIssue.value = _availability.value
        return false
    }

    fun refreshAvailability() {
        if (isInitialized) applyLanguage(requestedLanguage ?: deviceLanguage())
        else if (androidAvailability == VoiceAvailability.ENGINE_ERROR) {
            androidAvailability = VoiceAvailability.INITIALIZING
            updateVoiceOptions(requestedLanguage ?: deviceLanguage())
            tts?.shutdown()
            tts = TextToSpeech(context.applicationContext, this)
        }
        // Back from Settings, voices may have been installed or removed outside the app's own
        // store: read the offline voices again away from the main thread and publish any change.
        // The current picture stays in use meanwhile, so nothing reads the disk on the main thread
        // and an unchanged inventory publishes nothing.
        recheckInventoryInBackground()
    }

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    /** See [NarrationPhase]. Main thread. */
    private val _phase = MutableStateFlow(NarrationPhase.IDLE)
    val phase: StateFlow<NarrationPhase> = _phase.asStateFlow()
    /** A voice of the current generation is being heard / its audio is awaited past its moment. */
    private var audible = false
    private var awaitingAudio = false

    private val _currentlySpeaking = MutableStateFlow<String?>(null)
    val currentlySpeaking: StateFlow<String?> = _currentlySpeaking.asStateFlow()

    private val _voiceMode = MutableStateFlow(RecitationVoiceMode.DUAL_DIALOGUE)
    val voiceMode: StateFlow<RecitationVoiceMode> = _voiceMode.asStateFlow()

    /** Offline voices of the current language, best first (labels are display-ready). */
    data class VoiceOption(val name: String, val label: String)
    private val _voiceOptions = MutableStateFlow<List<VoiceOption>>(emptyList())
    val voiceOptions: StateFlow<List<VoiceOption>> = _voiceOptions.asStateFlow()
    private var candidates: List<VoiceCandidate> = emptyList()
    /** [candidates] of one language, ranked once per inventory read instead of at every step. */
    private var rankedKey: Pair<List<VoiceCandidate>, String>? = null
    private var rankedCandidates: List<VoiceCandidate> = emptyList()

    /**
     * Immutable picture of the offline voices installed for one language. It is replaced whole,
     * never edited, and only the current [generation] is used: installing, removing or repairing
     * a voice and changing the language start a new one. The service still checks the files
     * before every synthesis, so this only saves the app from checking them at every step.
     */
    private class VoiceInventory(val language: AppLanguage, val generation: Int, val piper: List<PiperVoicePack>)
    @Volatile private var inventory: VoiceInventory? = null
    /** Main thread only. */
    private var inventoryGeneration = 0
    /** Last install states seen by the manager. */
    private var lastOperations: Map<PiperVoicePack, PiperInstallState>? = null
    /** Inventory generation the published voice options were built from. Main thread only. */
    private var optionsGeneration = -1
    private var voiceByName: Map<String, android.speech.tts.Voice> = emptyMap()
    /** Saved picks, keyed "es.leader" / "es.response"; absent means automatic. */
    @Volatile internal var savedVoices: Map<String, String> = emptyMap()
        private set

    private val mainHandler = Handler(Looper.getMainLooper())
    private var toneGenerator: ToneGenerator? = null

    /** Language the app asked for; applied on init if it arrives early. */
    @Volatile private var requestedLanguage: AppLanguage? = null
    /** Language last handed to the Android engine, and the engine instance it was handed to. */
    private var appliedLanguage: AppLanguage? = null
    private var appliedTo: TextToSpeech? = null
    /** Language the published voice options were built for. */
    private var optionsLanguage: AppLanguage? = null
    /** User narration speed multiplier (Settings › Narración). */
    @Volatile private var speedMultiplier: Float = 1.0f

    /** Bumped by [stop] so utterance ids are never reused across recitations. */
    private var generation = 0
    /**
     * What is being read, as one state machine; callbacks from an older
     * recitation find nothing registered and are ignored.
     */
    private val tracker = SpeechTracker()
    private var mixedPlayback: Job? = null
    /** An Android utterance inside the mixed queue: its id, its end, and what to do once it is heard. */
    private class PendingAndroid(val id: String, val done: CompletableDeferred<Boolean>, val started: (() -> Unit)?)
    private var pendingAndroid: PendingAndroid? = null

    /**
     * Offline audio made for the first chunk of the request announced with [UpcomingSpeech],
     * kept across the next request's halt and used only if that request starts exactly with it.
     */
    private var carried: Ahead? = null

    /** Where generated audio is kept (tests pass one that does its disk work inline). */
    internal var generatedAudio: () -> NarrationAudioCache = { NarrationAudioCache.get(this.context) }
    /** Thread for the manager's own file reads around offline audio (tests: inline). */
    internal var io: CoroutineDispatcher = Dispatchers.IO
    /** The verified synthesis setup of an installed pack (tests pass a fixture). Called on [io]. */
    internal var synthesisProfile: (PiperVoicePack) -> PiperSynthesisProfile? =
        { pack -> PiperSynthesisProfile.load(pack, PiperVoiceStore.directory(this.context, pack)) }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    // ---- audio focus, foreground service and sleep timer -------------------

    /** True while narration was paused by the system or the user and can be continued with [resume]. */
    private val _interrupted = MutableStateFlow(false)
    val interrupted: StateFlow<Boolean> = _interrupted.asStateFlow()

    /** Bumped by every explicit [stop] (user, notification, sleep timer), never by starting the next part. */
    private val _stopCount = MutableStateFlow(0)
    val stopCount: StateFlow<Int> = _stopCount.asStateFlow()

    /**
     * Title of the notification and lock screen (the prayer being recited).
     * Set by every [speakSingle] / [speakDialogue] call from its `title`
     * argument and cleared when narration stops, so a title never outlives
     * the content it names.
     */
    @Volatile var narrationTitle: String? = null

    /** Sleep timer minutes (0 = off), followed from the saved preference. */
    @Volatile internal var sleepTimerMinutes: Int = 0

    private val audioManager = context.applicationContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val sessionHandler = Handler(Looper.getMainLooper())
    private var sessionActive = false
    private var serviceRunning = false
    private var focusRequest: AudioFocusRequest? = null
    private var noisyReceiver: BroadcastReceiver? = null
    private var lastRequest: (() -> Unit)? = null
    private var resumeRequest: (() -> Unit)? = null
    private var lastText: String = ""
    private var lastServiceSignature: NarrationState? = null

    /**
     * Narration is spoken content the user chose to play, so it is media
     * ([AudioAttributes.USAGE_MEDIA], speech content type): it pauses music
     * like a podcast and is controlled by the media notification.
     * USAGE_ASSISTANCE_ACCESSIBILITY is meant for screen readers and would
     * wrongly bypass the user's media volume and muting.
     */
    private val focusAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()
    private val piperPlayer = PiperAudioPlayer(focusAttributes)

    /** Focus changes from the system. Exposed internally so tests can drive it. */
    internal val focusListener = AudioManager.OnAudioFocusChangeListener { change -> handleFocusChange(change) }

    internal fun handleFocusChange(change: Int) {
        when (change) {
            AudioManager.AUDIOFOCUS_GAIN -> OratoryAmbience.returned()
            AudioManager.AUDIOFOCUS_LOSS -> OratoryAmbience.taken(AmbienceGuest.NARRATION, briefly = false)
            else -> OratoryAmbience.taken(AmbienceGuest.NARRATION, briefly = true)
        }
        when (change) {
            AudioManager.AUDIOFOCUS_LOSS -> interrupt(giveUpFocus = true)
            // TTS cannot pause mid-utterance (or duck): stop now, continue on request.
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT,
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> interrupt(giveUpFocus = false)
        }
    }

    @Suppress("DEPRECATION")
    private fun requestFocus(): Boolean {
        val am = audioManager ?: return true
        OratoryAmbience.enter(AmbienceGuest.NARRATION)
        val granted = if (Build.VERSION.SDK_INT >= 26) {
            val request = focusRequest ?: AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setAudioAttributes(focusAttributes)
                .setWillPauseWhenDucked(true)
                .setOnAudioFocusChangeListener(focusListener, sessionHandler)
                .build().also { focusRequest = it }
            am.requestAudioFocus(request)
        } else {
            am.requestAudioFocus(focusListener, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN)
        }
        return (granted == AudioManager.AUDIOFOCUS_REQUEST_GRANTED).also { if (!it) OratoryAmbience.leave(AmbienceGuest.NARRATION) }
    }

    @Suppress("DEPRECATION")
    private fun abandonFocus() {
        OratoryAmbience.leave(AmbienceGuest.NARRATION)
        val am = audioManager ?: return
        if (Build.VERSION.SDK_INT >= 26) {
            focusRequest?.let { am.abandonAudioFocusRequest(it) }
            focusRequest = null
        } else am.abandonAudioFocus(focusListener)
        OratoryAmbience.released()
    }

    private fun registerNoisy() {
        if (noisyReceiver != null) return
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, intent: Intent?) {
                if (intent?.action == AudioManager.ACTION_AUDIO_BECOMING_NOISY) interrupt(giveUpFocus = false)
            }
        }
        runCatching {
            ContextCompat.registerReceiver(
                context.applicationContext, receiver, IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY),
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
            noisyReceiver = receiver
        }.onFailure {AppLog.failure(LogEvent.TTS_RECEIVER,it)}
    }

    private fun unregisterNoisy() {
        noisyReceiver?.let { runCatching { context.applicationContext.unregisterReceiver(it) } }
        noisyReceiver = null
    }

    /**
     * Gets focus, listens for headphone unplugging, starts the foreground
     * service (unless [withService] is false, as for short voice previews)
     * and arms the sleep timer. False when the system refuses focus.
     */
    private fun beginSession(withService: Boolean): Boolean {
        // The notification buttons talk to whichever manager is narrating.
        active = this
        sessionHandler.removeCallbacks(idleEnd)
        sleepHandler.removeCallbacks(sleepStale)
        if (!requestFocus()) { if (!sessionActive) abandonFocus(); return false }
        if (!sessionActive) {
            sessionActive = true
            registerNoisy()
        }
        // The timer counts from the first narration and survives the short
        // gaps between parts; a long silence (stale) disarms it.
        val minutes = sleepTimerMinutes
        if (!sleepArmed && minutes > 0) {
            sleepArmed = true
            sleepHandler.postDelayed(sleepStop, minutes * 60_000L)
        }
        if (withService && !serviceRunning) {
            serviceRunning = true
            lastServiceSignature = null
        }
        syncService()
        return true
    }

    private fun endSession() {
        sessionHandler.removeCallbacksAndMessages(null)
        discardCarried()
        // The shared connection to the offline voice lives no longer than the session.
        PiperNarrator.sessionEnded()
        if (sleepArmed) sleepHandler.postDelayed(sleepStale, SLEEP_STALE_MS)
        if (sessionActive) { sessionActive = false; abandonFocus(); unregisterNoisy() }
        if (serviceRunning) {
            serviceRunning = false
            lastServiceSignature = null
            runCatching { context.applicationContext.stopService(NarrationService.intent(context.applicationContext)) }.onFailure {AppLog.failure(LogEvent.TTS_SERVICE,it)}
        }
    }

    private val idleEnd = Runnable { if (!tracker.playing && !_interrupted.value) endSession() }
    private val sleepHandler = Handler(Looper.getMainLooper())
    private var sleepArmed = false
    private val sleepStop = Runnable { stop() }
    private val sleepStale = Runnable { sleepArmed = false; sleepHandler.removeCallbacksAndMessages(null) }

    internal fun narrationState(): NarrationState? {
        if (!sessionActive) return null
        val text = (_currentlySpeaking.value ?: lastText).replace(Regex("\\s+"), " ").trim()
        return NarrationState(
            narrationTitle.orEmpty(), if (text.length > 90) text.take(89) + "…" else text,
            paused = _interrupted.value, language = requestedLanguage ?: deviceLanguage()
        )
    }

    private fun syncService() {
        if (!serviceRunning) return
        val state = narrationState() ?: return
        if (state == lastServiceSignature) return
        lastServiceSignature = state
        runCatching {
            ContextCompat.startForegroundService(context.applicationContext, NarrationService.intent(context.applicationContext))
        }.onFailure {AppLog.failure(LogEvent.TTS_SERVICE,it)}
    }

    /** Stops speech now and remembers what was being said so [resume] can say it again. */
    private fun interrupt(giveUpFocus: Boolean) {
        if (!sessionActive || !tracker.playing) return
        resumeRequest = lastRequest
        _interrupted.value = true
        halt()
        OratoryAmbience.leave(AmbienceGuest.NARRATION)
        if (giveUpFocus) abandonFocus()
        // A forgotten pause must not keep a notification forever.
        sessionHandler.removeCallbacks(idleEnd)
        sessionHandler.postDelayed({ if (_interrupted.value) stop() }, 10 * 60_000L)
        syncService()
    }

    /** Pause from the notification or lock screen. */
    fun pauseNarration() = interrupt(giveUpFocus = false)

    /** «Continuar»: says the interrupted part again from its start. No-op unless interrupted. */
    fun resume() {
        if (!_interrupted.value) return
        val again = resumeRequest
        _interrupted.value = false
        resumeRequest = null
        if (again != null) again() else { endSession(); updatePhase() }
    }

    init {
        if (active?.sessionActive != true) active = this
        tts = TextToSpeech(context.applicationContext, this)
        try {
            toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 70)
        } catch (e: Exception) {
            AppLog.failure(LogEvent.TTS_TONE,e)
            toneGenerator = null
        }
        // Follow the saved narration speed (and the saved language, so the
        // voice is right even before any screen calls setLanguage).
        scope.launch {
            runCatching {
                UserPreferencesStore(context.applicationContext).preferences.collect { prefs ->
                    speedMultiplier = prefs.audioNarrationSpeed.coerceIn(0.5f, 2.0f)
                    sleepTimerMinutes = prefs.narrationSleepMinutes
                    if (savedVoices != prefs.narrationVoices) {
                        savedVoices = prefs.narrationVoices
                    }
                    if (prefs.hasChosenLanguage && requestedLanguage == null) {
                        mainHandler.post { setLanguage(prefs.language) }
                    }
                }
            }.onFailure {AppLog.failure(LogEvent.TTS_PREFERENCES,it)}
        }
        scope.launch(Dispatchers.Main.immediate) {
            piperVoices.operations.collect { operations ->
                if (!inventorySnapshot) { updateVoiceOptions(requestedLanguage ?: deviceLanguage()); return@collect }
                val previous = lastOperations
                lastOperations = operations
                // The first value only says what was going on before this manager existed: the
                // inventory is read when a language is set or the engine starts, not at startup.
                // A StateFlow hands over only the latest map, so states in between can be skipped
                // (a removal that ended and a new download that began look like one change): any
                // change of the kind of state of a pack starts a new inventory, read in the
                // background; only download progress (Downloading to Downloading) changes nothing.
                if (previous != null && (previous.keys + operations.keys).any { pack ->
                        val before = previous[pack]
                        val now = operations[pack]
                        !(before is PiperInstallState.Downloading && now is PiperInstallState.Downloading) &&
                            before?.javaClass != now?.javaClass
                    }
                ) invalidateInventory(background = true)
            }
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isInitialized = true
            applyLanguage(requestedLanguage ?: deviceLanguage())
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    NarrationTrace.count(NarrationTrace.Count.ANDROID_STARTED)
                    val id = utteranceId ?: return
                    mainHandler.post { tracker.onStart(id); androidStarted(id); publish() }
                }

                override fun onDone(utteranceId: String?) {
                    NarrationTrace.count(NarrationTrace.Count.ANDROID_DONE)
                    val id = utteranceId ?: return
                    mainHandler.post { finishAndroid(id, succeeded = true) }
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    NarrationTrace.count(NarrationTrace.Count.ANDROID_DONE)
                    val id = utteranceId ?: return
                    mainHandler.post { finishAndroid(id, succeeded = false) }
                }
            })
        } else {
            AppLog.failure(LogEvent.TTS_ENGINE)
            isInitialized = false
            androidAvailability = VoiceAvailability.ENGINE_ERROR
            updateVoiceOptions(requestedLanguage ?: deviceLanguage())
        }
    }

    /** An Android utterance of the current recitation is heard (pauses and older ones are not). */
    private fun androidStarted(id: String) {
        if (!id.startsWith("g$generation:") || !tracker.knows(id)) return
        audible = true
        pendingAndroid?.takeIf { it.id == id }?.started?.invoke()
    }

    private fun finishAndroid(id: String, succeeded: Boolean) {
        if (!id.startsWith("g$generation:")) { NarrationTrace.count(NarrationTrace.Count.DISCARDED); return }
        if (tracker.knows(id)) { audible = false; updatePhase() }
        val pending = pendingAndroid
        if (pending?.id == id) {
            pending.done.complete(succeeded)
        } else {
            if (succeeded) tracker.onDone(id) else reportPlaybackFailure(id)
            publish()
        }
    }

    private fun reportPlaybackFailure(id: String) {
        if (!tracker.onError(id)) return
        NarrationTrace.count(NarrationTrace.Count.ERRORS)
        AppLog.failure(LogEvent.TTS_PLAYBACK)
        _playbackIssue.value = VoiceAvailability.PLAYBACK_ERROR
    }

    /** Mirrors the tracker into the public flows. */
    private fun publish() {
        _isPlaying.value = tracker.playing
        _currentlySpeaking.value = tracker.speaking
        updatePhase()
        if (sessionActive) {
            if (tracker.playing || _interrupted.value) sessionHandler.removeCallbacks(idleEnd)
            else { sessionHandler.removeCallbacks(idleEnd); sessionHandler.postDelayed(idleEnd, IDLE_GRACE_MS) }
            syncService()
        }
    }

    private fun updatePhase() {
        _phase.value = when {
            _interrupted.value -> NarrationPhase.PAUSED
            !tracker.playing -> NarrationPhase.IDLE
            audible -> NarrationPhase.AUDIBLE
            awaitingAudio -> NarrationPhase.PREPARING
            else -> NarrationPhase.ACCEPTED
        }
    }

    /**
     * Asks for the app language. Cheap when nothing changed: screens call it before every
     * step, and the engine is only told again when the language differs, the engine is new,
     * or the last application did not leave the voice ready (a request that arrives before
     * [onInit] is applied there). [refreshAvailability] always applies it again.
     */
    fun setLanguage(lang: AppLanguage) {
        NarrationTrace.count(NarrationTrace.Count.LANGUAGE_REQUESTS)
        val changed = requestedLanguage != lang
        if (changed && (_isPlaying.value || _interrupted.value)) stop()
        requestedLanguage = lang
        if (changed) invalidateInventory(background = false)
        when {
            isInitialized -> if (changed || !idempotentLanguage || !languageApplied(lang)) applyLanguage(lang)
            changed || !idempotentLanguage || optionsLanguage != lang -> updateVoiceOptions(lang)
        }
    }

    /** True when [lang] is the language the current engine instance was told last and it answered ready. */
    private fun languageApplied(lang: AppLanguage): Boolean {
        val engine = tts
        return engine != null && appliedTo === engine && appliedLanguage == lang &&
            androidAvailability == VoiceAvailability.READY
    }

    private fun applyLanguage(lang: AppLanguage) {
        val targetLocale = when (lang) {
            AppLanguage.ES -> Locale("es", "ES")
            AppLanguage.EN -> Locale("en", "US")
            AppLanguage.PT -> Locale("pt", "BR")
        }
        val engine = tts
        val result = NarrationTrace.span(NarrationTrace.Span.LANGUAGE) { runCatching { engine?.setLanguage(targetLocale) } }.onFailure {AppLog.failure(LogEvent.TTS_LANGUAGE,it)}.getOrNull()
        appliedLanguage = lang
        appliedTo = engine
        androidAvailability = when {
            result == null -> VoiceAvailability.ENGINE_ERROR
            result >= TextToSpeech.LANG_AVAILABLE -> VoiceAvailability.READY
            result == TextToSpeech.LANG_MISSING_DATA -> VoiceAvailability.MISSING_DATA
            result == TextToSpeech.LANG_NOT_SUPPORTED -> VoiceAvailability.UNSUPPORTED
            else -> VoiceAvailability.ENGINE_ERROR
        }
        refreshVoices(lang)
    }

    private fun langCode(lang: AppLanguage) = when (lang) { AppLanguage.ES -> "es"; AppLanguage.EN -> "en"; AppLanguage.PT -> "pt" }

    private fun currentLangCode() = langCode(requestedLanguage ?: deviceLanguage())

    /** Reads the engine's voices; failures just mean "no choice of voice". */
    private fun refreshVoices(lang: AppLanguage) {
        val raw = NarrationTrace.span(NarrationTrace.Span.INVENTORY) { runCatching { tts?.voices }.getOrNull().orEmpty() }
        val map = LinkedHashMap<String, android.speech.tts.Voice>()
        val list = raw.mapNotNull { v ->
            runCatching {
                map[v.name] = v
                VoiceCandidate(
                    name = v.name, language = v.locale.language, country = v.locale.country,
                    quality = v.quality, latency = v.latency,
                    networkRequired = v.isNetworkConnectionRequired,
                    notInstalled = v.features?.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED) == true
                )
            }.getOrNull()
        }
        voiceByName = map
        candidates = list
        updateVoiceOptions(lang)
    }

    private fun scanInstalled(lang: AppLanguage) = PiperVoicePack.forLanguage(lang).filter(piperVoices::isInstalled)

    /**
     * Offline voices usable now in [lang]: the current inventory, read from disk only when there
     * is none (on the main thread then, so a voice is never missed or wrongly offered), without
     * a pack that is being removed.
     */
    private fun installedPacks(lang: AppLanguage): List<PiperVoicePack> {
        if (!inventorySnapshot) return scanInstalled(lang)
        val snapshot = inventory?.takeIf { it.language == lang && it.generation == inventoryGeneration }
            ?: VoiceInventory(lang, inventoryGeneration, scanInstalled(lang)).also { inventory = it }
        val operations = piperVoices.operations.value
        return if (operations.isEmpty()) snapshot.piper
        else snapshot.piper.filter { operations[it] != PiperInstallState.Removing }
    }

    /** Starts a new inventory; with [background], reads it away from the main thread and publishes it. */
    private fun invalidateInventory(background: Boolean) {
        inventoryGeneration++
        inventory = null
        if (background) refreshInventoryInBackground(inventoryGeneration)
    }

    /**
     * Reads the installed voices on an IO thread and publishes them only if [generation] is still
     * current and the language has not changed meanwhile, and only when they differ from what is
     * already published.
     */
    private fun refreshInventoryInBackground(generation: Int) {
        if (!inventorySnapshot) return
        val lang = requestedLanguage ?: deviceLanguage()
        scope.launch(Dispatchers.IO) {
            val packs = scanInstalled(lang)
            withContext(Dispatchers.Main.immediate) {
                if (generation != inventoryGeneration || lang != (requestedLanguage ?: deviceLanguage())) return@withContext
                val current = inventory
                if (current != null && current.language == lang && current.piper == packs) {
                    // Already read on the main thread meanwhile (a voice was chosen): the snapshot
                    // is right, but the options may still be those of an older inventory.
                    if (optionsGeneration != generation || optionsLanguage != lang) updateVoiceOptions(lang)
                    return@withContext
                }
                inventory = VoiceInventory(lang, generation, packs)
                updateVoiceOptions(lang)
            }
        }
    }

    /**
     * Reads the installed voices again on an IO thread without dropping the current inventory
     * (on resume: voices may have changed outside the app). The new picture replaces it, and the
     * options are published, only when the voices differ; an inventory started meanwhile, or a
     * new language, reads its own and this one is dropped. Main thread.
     */
    private fun recheckInventoryInBackground() {
        if (!inventorySnapshot) return
        val lang = requestedLanguage ?: deviceLanguage()
        val generation = inventoryGeneration
        scope.launch(Dispatchers.IO) {
            val packs = scanInstalled(lang)
            withContext(Dispatchers.Main.immediate) {
                if (generation != inventoryGeneration || lang != (requestedLanguage ?: deviceLanguage())) return@withContext
                val current = inventory?.takeIf { it.generation == generation && it.language == lang }
                if (current != null && current.piper == packs) return@withContext
                inventoryGeneration++
                inventory = VoiceInventory(lang, inventoryGeneration, packs)
                updateVoiceOptions(lang)
            }
        }
    }

    private fun rankedAndroid(code: String): List<VoiceCandidate> {
        val key = rankedKey
        if (key != null && key.first === candidates && key.second == code) return rankedCandidates
        return VoiceSelector.ranked(candidates, code, VoiceSelector.appCountry(code)).also {
            rankedCandidates = it
            rankedKey = candidates to code
        }
    }

    private fun updateVoiceOptions(lang: AppLanguage): Unit = NarrationTrace.span(NarrationTrace.Span.VOICE_OPTIONS) {
        optionsLanguage = lang
        val code = langCode(lang)
        val piper = installedPacks(lang)
        optionsGeneration = inventoryGeneration
        val androidReady = androidAvailability == VoiceAvailability.READY
        _availability.value = if (piper.isNotEmpty()) VoiceAvailability.READY else androidAvailability
        _isReady.value = _availability.value == VoiceAvailability.READY
        _voiceOptions.value = buildList {
            piper.flatMap { it.speakers }.forEach { add(VoiceOption(it.key, it.label)) }
            if (piper.isNotEmpty() && androidReady) add(VoiceOption(ANDROID_AUTOMATIC, "Android"))
            rankedAndroid(code).forEachIndexed { i, voice ->
                add(VoiceOption(voice.name, "Android · ${VoiceSelector.label(i, voice, code)}"))
            }
        }
    }

    private data class NarrationChoice(
        val android: VoiceChoice,
        val leader: PiperSpeaker?,
        val response: PiperSpeaker?
    )

    private fun currentChoice(): NarrationChoice {
        val code = currentLangCode()
        return chooseVoices(savedVoices["$code.leader"], savedVoices["$code.response"])
    }

    private fun chooseVoices(leader: String?, response: String?): NarrationChoice {
        val lang = requestedLanguage ?: deviceLanguage()
        val ranked = rankedAndroid(lang.code)
        fun valid(name: String?) = name?.takeIf { it == ANDROID_AUTOMATIC || it.startsWith("piper:") || ranked.any { v -> v.name == it } }
        val android = VoiceSelector.chooseRanked(ranked, leader, response)
        val (piperLeader, piperResponse) = choosePiperSpeakers(
            installedPacks(lang), valid(leader), valid(response), androidAvailability == VoiceAvailability.READY
        )
        return NarrationChoice(android, piperLeader, piperResponse)
    }

    /** Speaks a short sample with [voiceName] (null = automatic) in the given role. */
    fun preview(response: Boolean, voiceName: String?, sample: String) {
        if (sample.isBlank() || !requestPlayback()) return
        halt()
        _interrupted.value = false
        narrationTitle = null
        if (!beginSession(withService = false)) return
        lastRequest = { preview(response, voiceName, sample) }
        lastText = sample
        val gen = generation
        NarrationTrace.count(NarrationTrace.Count.REQUESTS, gen)
        tracker.begin(sample)
        publish()
        val code = currentLangCode()
        // Auto must preview the automatic pick, not the saved one.
        val choice = chooseVoices(
            if (response) savedVoices["$code.leader"] else voiceName,
            if (response) voiceName else null
        )
        queueSingle(gen, "preview", sample, response, choice, upcoming = null)
    }

    fun setVoiceMode(mode: RecitationVoiceMode) {
        _voiceMode.value = mode
    }

    fun playSacredChime() {
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 300)
        } catch (_: Exception) {}
    }

    /**
     * The one way every screen narrates: reads [text] in one voice with audio
     * focus, the foreground notification (play/pause/stop, lock screen), the
     * sleep timer and interruption handling. [title] names the content in the
     * notification and lock screen (a prayer, a saint, a chapter). [upcoming], when the
     * caller knows it, is what its next request will say first (see [UpcomingSpeech]).
     */
    fun speakSingle(text: String, isFemaleVoice: Boolean = false, title: String? = null, upcoming: UpcomingSpeech? = null) {
        if (text.isBlank() || !requestPlayback()) return
        halt(keepCarried = true)
        _interrupted.value = false
        narrationTitle = title?.trim()?.takeIf { it.isNotEmpty() }
        if (!beginSession(withService = true)) { discardCarried(); return }
        lastRequest = { speakSingle(text, isFemaleVoice, title, upcoming) }
        lastText = text
        val gen = generation
        NarrationTrace.count(NarrationTrace.Count.REQUESTS, gen)
        tracker.begin(text)
        publish()
        val choice = currentChoice()
        // A text printed as versicle and response is said in turns, and its marks are never read out.
        val turns = if (isFemaleVoice) null else writtenParts(text, "", choice, RecitationVoiceMode.DUAL_DIALOGUE)
        if (turns != null) queueParts(gen, turns, choice, chime = false, halves = null, upcoming = upcoming)
        else queueSingle(gen, "single", text, isFemaleVoice, choice, upcoming)
    }

    /**
     * A prayer said as leader and response. In [RecitationVoiceMode.DUAL_DIALOGUE]
     * the leader is read in one voice, then, after a breath, the response
     * in another when two voices are available. The other modes read only their half (a prayer with no
     * response is always read in full). A prayer printed as versicles and responses (the Angelus, a
     * litany) alternates line by line instead: see [WrittenDialogue]. [upcoming]: see [speakSingle].
     */
    fun speakDialogue(leaderText: String, responseText: String, title: String? = null, upcoming: UpcomingSpeech? = null) {
        if (leaderText.isBlank() && responseText.isBlank()) return
        if (!requestPlayback()) return
        halt(keepCarried = true)
        _interrupted.value = false
        narrationTitle = title?.trim()?.takeIf { it.isNotEmpty() }
        if (!beginSession(withService = true)) { discardCarried(); return }
        lastRequest = { speakDialogue(leaderText, responseText, title, upcoming) }
        lastText = leaderText.ifBlank { responseText }
        val gen = generation
        NarrationTrace.count(NarrationTrace.Count.REQUESTS, gen)
        val mode = _voiceMode.value
        val hasResponse = responseText.isNotBlank()

        val readLeader = !hasResponse || mode != RecitationVoiceMode.FEMALE
        val readResponse = hasResponse && mode != RecitationVoiceMode.MALE

        playSacredChime()
        tracker.begin(if (readLeader) leaderText else responseText)
        publish()

        val choice = currentChoice()
        val parts = writtenParts(leaderText, responseText, choice, mode) ?: buildList {
            if (readLeader && leaderText.isNotBlank()) add(VoicePart("leader", leaderText, response = false, choice.leader))
            if (readResponse) add(VoicePart("response", responseText, response = true, choice.response))
        }
        queueParts(gen, parts, choice, chime = true, halves = halvesOf(leaderText, responseText), upcoming = upcoming)
    }

    /**
     * One thing said by one voice. [shown]: the text of the page it belongs to, highlighted while it is
     * said. [breath]: the silence before it, unless it is the first; [lead]: the silence before it when it
     * is, for what you say before the voice. [halves]: the common prayer it is
     * half of, when it is not the whole request that is one.
     */
    private data class VoicePart(
        val name: String, val text: String, val response: Boolean, val speaker: PiperSpeaker?,
        val shown: String = text, val breath: Long = 900, val lead: Long = 0, val halves: Pair<String, String>? = null
    )

    /**
     * The turns of a prayer printed as versicle and response, or null when it is not. In a mode that
     * voices only one side, the other side's turns become silence long enough to say them.
     */
    private fun writtenParts(leaderText: String, responseText: String, choice: NarrationChoice, mode: RecitationVoiceMode): List<VoicePart>? {
        val turns = WrittenDialogue.turns(leaderText, responseText, requestedLanguage ?: deviceLanguage()) ?: return null
        val both = mode == RecitationVoiceMode.DUAL_DIALOGUE || turns.none { it.response } || turns.all { it.response }
        var yours = 0L
        return buildList {
            turns.forEachIndexed { i, turn ->
                if (!both && turn.response != (mode == RecitationVoiceMode.FEMALE)) {
                    yours += 700 + (turn.text.length * 65 / speedMultiplier).toLong()
                } else {
                    add(VoicePart("turn$i", turn.text, turn.response, if (turn.response) choice.response else choice.leader,
                        shown = turn.shown, breath = TURN_BREATH_MS + yours, lead = if (isEmpty()) yours else 0, halves = turn.halves))
                    yours = 0
                }
            }
        }
    }

    /** Says [parts] in order with whichever engine their voices need. */
    private fun queueParts(
        gen: Int, parts: List<VoicePart>, choice: NarrationChoice, chime: Boolean,
        halves: Pair<String, String>?, upcoming: UpcomingSpeech?
    ) {
        if (parts.any { it.speaker != null }) {
            queueMixed(gen, parts, choice.android, chime = chime, halves = halves, upcoming = upcoming)
            return
        }
        discardCarried()
        // A short silence lets the chime ring before the first word.
        if (chime) silence(gen, "pre", 350, flush = true)
        parts.firstOrNull()?.lead?.takeIf { it > 0 }?.let { silence(gen, "lead", it, flush = !chime) }
        parts.forEachIndexed { i, part ->
            if (i > 0) silence(gen, "breath$i", part.breath, flush = false)
            queuePart(gen, part.name, part.text, female = part.response, flush = i == 0 && !chime, choice.android, shown = part.shown)
            // The engine is gone: the problem is already on screen.
            if (!tracker.playing) return
        }
    }

    /** Both halves of a dialogue, which the generated-audio cache may recognise as a public formula. */
    private fun halvesOf(leaderText: String, responseText: String): Pair<String, String>? =
        if (leaderText.isNotBlank() && responseText.isNotBlank()) leaderText to responseText else null

    private fun queueSingle(gen: Int, name: String, text: String, response: Boolean, choice: NarrationChoice, upcoming: UpcomingSpeech?) {
        val speaker = if (response) choice.response else choice.leader
        if (speaker == null) { discardCarried(); queuePart(gen, name, text, response, flush = true, choice.android) }
        else queueMixed(gen, listOf(VoicePart(name, text, response, speaker)), choice.android, halves = null, upcoming = upcoming)
    }

    /** One queue for both engines, so V. always finishes before R. starts. */
    private fun queueMixed(
        gen: Int, parts: List<VoicePart>, android: VoiceChoice, chime: Boolean = false,
        halves: Pair<String, String>?, upcoming: UpcomingSpeech?
    ) {
        if (prepareAhead) queueAhead(gen, parts, android, chime, halves, upcoming)
        else { discardCarried(); queueInTurn(gen, parts, android, chime, halves) }
    }

    /**
     * 2.6.15 order ([prepareAhead] off): wait, make the audio of a chunk, play it, then the next.
     * With [audioCache] off as well this is exactly the 2.6.15 queue.
     */
    private fun queueInTurn(gen: Int, parts: List<VoicePart>, android: VoiceChoice, chime: Boolean, halves: Pair<String, String>?) {
        mixedPlayback = scope.launch(Dispatchers.Main.immediate) {
            try {
                if (chime) {
                    // Off by default (PiperNarrator.prepareOnIntent): the first offline voice's
                    // model loads while the chime rings; nothing plays and the wait stays 350 ms.
                    val firstPart = parts.firstOrNull { it.speaker != null }
                    val first = firstPart?.speaker
                    if (firstPart != null && first != null && PiperNarrator.prepareOnIntent) launch {
                        try {
                            // Pointless when the first half will come from stored audio.
                            if (audioCache && storedAlready(firstPart, halves)) return@launch
                            PiperNarrator.prepare(context, first.pack)
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (_: Exception) {
                            // The synthesis itself reports any failure and falls back to Android.
                        }
                    }
                    NarrationTrace.span(NarrationTrace.Span.CHIME_WAIT, gen) { NarrationTrace.pause(350, gen); delay(350) }
                }
                if (parts[0].lead > 0) { NarrationTrace.pause(parts[0].lead, gen); delay(parts[0].lead) }
                var usePiper = true
                parts.forEachIndexed { index, part ->
                    if (index > 0) NarrationTrace.span(NarrationTrace.Span.BREATH_WAIT, gen, index) { NarrationTrace.pause(part.breath, gen); delay(part.breath) }
                    val limit = if (part.speaker != null && usePiper) minOf(maxInput(), PiperTtsService.MAX_TEXT) else maxInput()
                    chunk(part.text, limit).forEachIndexed { i, text -> NarrationTrace.span(NarrationTrace.Span.PART, gen, index) {
                        val id = "g$gen:${part.name}:$i"
                        tracker.register(id, part.shown)
                        tracker.onStart(id)
                        publish()
                        val piperPlayed = part.speaker != null && usePiper && playPiper(gen, part, text, halves)
                        if (part.speaker != null && !piperPlayed) { usePiper = false; NarrationTrace.count(NarrationTrace.Count.ANDROID_FALLBACKS, gen, index) }
                        if (!piperPlayed && !awaitAndroid(id, text, part.response, android)) {
                            reportPlaybackFailure(id)
                            return@launch
                        }
                        tracker.retirePart(id)
                    } }
                }
            } finally {
                if (gen == generation) {
                    tracker.stop()
                    publish()
                }
            }
        }
    }

    private suspend fun playPiper(gen: Int, part: VoicePart, text: String, halves: Pair<String, String>?): Boolean {
        val speaker = part.speaker ?: return false
        if (!audioCache) return playPiperTemporary(speaker, text)
        val audio = try {
            setAwaiting(gen, true)
            produceAudio(keyOf(text, part, halves))
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            AppLog.failure(LogEvent.TTS_PLAYBACK, error)
            return false
        } catch (error: LinkageError) {
            AppLog.failure(LogEvent.TTS_ENGINE, error)
            return false
        } finally {
            setAwaiting(gen, false)
        }
        return playLoan(gen, audio) {}
    }

    /** 2.6.15: a temporary WAV in cacheDir, deleted as soon as it was heard. */
    private suspend fun playPiperTemporary(speaker: PiperSpeaker, text: String): Boolean {
        val wav = try {
            File.createTempFile("piper-", ".wav", context.cacheDir)
        } catch (error: Exception) {
            AppLog.failure(LogEvent.TTS_PLAYBACK, error)
            return false
        }
        try {
            PiperNarrator.synthesize(context, speaker, text, speedMultiplier, wav)
            piperPlayer.play(wav)
            return true
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            AppLog.failure(LogEvent.TTS_PLAYBACK, error)
            return false
        } catch (error: LinkageError) {
            AppLog.failure(LogEvent.TTS_ENGINE, error)
            return false
        } finally {
            wav.delete()
        }
    }

    // ---- preparing ahead (performance plan, F1C) -----------------------------------------

    /**
     * Everything that decides the sound of one chunk of offline voice: the exact text Piper
     * receives (after [chunk]), the speaker, the speed, the language and the half it belongs to.
     * Audio made ahead is used only for a chunk with exactly this key; any change (speed, voice,
     * cut) makes it be discarded and made again.
     */
    private data class AudioKey(
        val text: String, val speaker: PiperSpeaker, val speed: Float, val language: AppLanguage,
        val role: NarrationRole, val halves: Pair<String, String>?
    )

    /** Audio being made, or made, for one chunk. [taken]: its loan belongs to whoever plays it. */
    private class Ahead(val key: AudioKey, val audio: Deferred<NarrationAudio?>) {
        var taken = false

        /** Already over with no audio (failed or cancelled): nothing to wait for or adopt. */
        @OptIn(ExperimentalCoroutinesApi::class)
        fun failedAlready(): Boolean =
            audio.isCompleted && (audio.isCancelled || runCatching { audio.getCompleted() }.getOrNull() == null)
    }

    /** One chunk of the plan of a request, as the engine receives it. */
    private class Segment(val part: Int, val id: String, val text: String, val response: Boolean, val speaker: PiperSpeaker?)

    /** The chunks of part [index], cut at Piper's limit while the offline voice is in use, as 2.6.15 does. */
    private fun segmentsOf(gen: Int, parts: List<VoicePart>, index: Int, usePiper: Boolean): List<Segment> {
        val part = parts[index]
        val limit = if (part.speaker != null && usePiper) minOf(maxInput(), PiperTtsService.MAX_TEXT) else maxInput()
        return chunk(part.text, limit).mapIndexed { i, text -> Segment(index, "g$gen:${part.name}:$i", text, part.response, part.speaker) }
    }

    private fun keyOf(text: String, part: VoicePart, halves: Pair<String, String>?) = AudioKey(
        text, checkNotNull(part.speaker), speedMultiplier, requestedLanguage ?: deviceLanguage(),
        if (part.response) NarrationRole.RESPONSE else NarrationRole.LEADER, part.halves ?: halves
    )

    /**
     * The queue with one chunk made ahead ([prepareAhead]). The plan of the request (parts, text,
     * voices, generation) was fixed when it was accepted. The first chunk's audio is made during
     * the chime: it starts at 350 ms when ready by then, else as soon as it is ready (the 350 ms are
     * not added again); with no chime it starts when ready, as before. Once a chunk is heard, the
     * next one is made, one synthesis at a time and never more than one chunk ahead. The breath of
     * 900 ms is counted from the real end of the leader's audio and is the only wait unless the
     * response is still being made, in which case it starts as soon as it is ready. Highlight,
     * counters, notification and timer move exactly when they did: never because audio is ready.
     * A chunk whose audio could not be made is read by Android, as before, without repeating what
     * was heard or skipping anything; a failure made ahead never stops what is being heard.
     */
    private fun queueAhead(
        gen: Int, parts: List<VoicePart>, android: VoiceChoice, chime: Boolean,
        halves: Pair<String, String>?, upcoming: UpcomingSpeech?
    ) {
        val firstSegment = segmentsOf(gen, parts, 0, usePiper = true).first()
        val firstKey = firstSegment.speaker?.let { keyOf(firstSegment.text, parts[0], halves) }
        val held = carried
        carried = null
        // The chunk announced by the previous request is used only if it is exactly this one and
        // has not already failed: a failed guess must not decide this request's voice.
        val adopted = held?.takeIf { firstKey != null && it.key == firstKey && !it.failedAlready() }
        // Anything else is dropped now, before this request asks for its own audio, so that it
        // never waits behind work that will not be played.
        if (held != null && held !== adopted) discard(held)
        mixedPlayback = scope.launch(Dispatchers.Main.immediate) {
            var usePiper = true
            // The one chunk made ahead (or the one about to be played, until it is taken).
            var ahead: Ahead? = null
            fun start(key: AudioKey, part: Int) = Ahead(key, async { produceSafely(key, gen, part) })
            fun prepareNext(next: Segment?) {
                if (gen != generation || ahead != null) return
                if (next == null) prepareUpcoming(gen, upcoming)
                else if (next.speaker != null && usePiper) ahead = start(keyOf(next.text, parts[next.part], halves), next.part)
            }
            try {
                var segments = segmentsOf(gen, parts, 0, usePiper)
                if (firstKey != null) ahead = adopted ?: start(firstKey, 0)
                if (chime) NarrationTrace.span(NarrationTrace.Span.CHIME_WAIT, gen) { NarrationTrace.pause(350, gen); delay(350) }
                if (parts[0].lead > 0) { NarrationTrace.pause(parts[0].lead, gen); delay(parts[0].lead) }
                parts.forEachIndexed { index, part ->
                    if (index > 0) {
                        NarrationTrace.span(NarrationTrace.Span.BREATH_WAIT, gen, index) { NarrationTrace.pause(part.breath, gen); delay(part.breath) }
                        segments = segmentsOf(gen, parts, index, usePiper)
                    }
                    val current = segments
                    current.forEachIndexed { i, segment -> NarrationTrace.span(NarrationTrace.Span.PART, gen, index) {
                        tracker.register(segment.id, part.shown)
                        tracker.onStart(segment.id)
                        publish()
                        val next = current.getOrNull(i + 1)
                            ?: if (index + 1 < parts.size) segmentsOf(gen, parts, index + 1, usePiper).first() else null
                        var piperPlayed = false
                        if (segment.speaker != null && usePiper) {
                            val key = keyOf(segment.text, part, halves)
                            val mine = ahead?.takeIf { it.key == key } ?: run { discard(ahead); start(key, index) }
                            ahead = mine
                            var audio = awaitAudio(gen, index, mine)
                            if (audio == null && mine === adopted) {
                                // Made during the previous request, and it failed there (the
                                // service died, refused or ran out of time). As in 2.6.15, where
                                // every request tried the offline voice, this one tries once itself
                                // before Android reads it.
                                val own = start(key, index)
                                ahead = own
                                audio = awaitAudio(gen, index, own)
                            }
                            ahead = null
                            piperPlayed = audio != null && playLoan(gen, audio) { prepareNext(next) }
                        }
                        if (segment.speaker != null && !piperPlayed) {
                            usePiper = false
                            discard(ahead)
                            ahead = null
                            NarrationTrace.count(NarrationTrace.Count.ANDROID_FALLBACKS, gen, index)
                        }
                        if (!piperPlayed && !awaitAndroid(segment.id, segment.text, segment.response, android) { prepareNext(next) }) {
                            reportPlaybackFailure(segment.id)
                            return@launch
                        }
                        tracker.retirePart(segment.id)
                    } }
                }
            } finally {
                discard(ahead)
                if (gen == generation) {
                    audible = false
                    awaitingAudio = false
                    tracker.stop()
                    publish()
                }
            }
        }
        // A queue cancelled before it ran still gives back what it adopted (a no-op once taken).
        if (adopted != null) mixedPlayback?.invokeOnCompletion { discard(adopted) }
    }

    /** The audio of [ahead], waiting for it only if it is not ready yet (shown as [NarrationPhase.PREPARING]). */
    private suspend fun awaitAudio(gen: Int, part: Int, ahead: Ahead): NarrationAudio? {
        val audio = if (ahead.audio.isCompleted) ahead.audio.getCompleted() else {
            setAwaiting(gen, true)
            try {
                NarrationTrace.span(NarrationTrace.Span.AUDIO_WAIT, gen, part) { ahead.audio.await() }
            } finally {
                setAwaiting(gen, false)
            }
        }
        ahead.taken = true
        return audio
    }

    /** Plays a ready audio to its end and gives its loan back, also when stopped. */
    private suspend fun playLoan(gen: Int, audio: NarrationAudio, onStart: () -> Unit): Boolean {
        try {
            piperPlayer.play(audio.file) {
                if (gen == generation) {
                    audible = true
                    updatePhase()
                    onStart()
                }
            }
            return true
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            AppLog.failure(LogEvent.TTS_PLAYBACK, error)
            return false
        } finally {
            audio.close()
            if (gen == generation) {
                audible = false
                updatePhase()
            }
        }
    }

    private fun setAwaiting(gen: Int, waiting: Boolean) {
        if (gen != generation) return
        awaitingAudio = waiting
        updatePhase()
    }

    /** Never throws but for cancellation: a failure is null, and the chunk is read by Android when its turn comes. */
    private suspend fun produceSafely(key: AudioKey, gen: Int, part: Int): NarrationAudio? =
        NarrationTrace.span(NarrationTrace.Span.PREPARE, gen, part) {
            try {
                produceAudio(key)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                AppLog.failure(LogEvent.TTS_PLAYBACK, error)
                null
            } catch (error: LinkageError) {
                AppLog.failure(LogEvent.TTS_ENGINE, error)
                null
            }
        }

    /**
     * The audio of one chunk on loan. With [audioCache], the halves of the public formulas the
     * cache admits come from it ([NarrationAudioCache.obtain], identity built from the exact chunk
     * Piper receives) and everything else is ephemeral; without it, a temporary file as in 2.6.15.
     */
    private suspend fun produceAudio(key: AudioKey): NarrationAudio {
        if (!audioCache) {
            val wav = withContext(io) { File.createTempFile("piper-", ".wav", context.cacheDir) }
            try {
                PiperNarrator.synthesize(context, key.speaker, key.text, key.speed, wav)
            } catch (error: Throwable) {
                wav.delete()
                throw error
            }
            return NarrationAudio(wav, NarrationAudio.Origin.EPHEMERAL) { wav.delete() }
        }
        val cache = generatedAudio()
        val identity = identityOf(key)
        return if (identity != null) {
            cache.obtain(identity) { file -> PiperNarrator.synthesize(context, identity.speaker, identity.text, identity.speed, file) }
        } else {
            cache.ephemeral { file -> PiperNarrator.synthesize(context, key.speaker, key.text, key.speed, file) }
        }
    }

    /** The cache identity of [key] if it may be a public formula's half; the cache checks the text again. */
    private suspend fun identityOf(key: AudioKey): NarrationAudioIdentity? {
        val (leader, response) = key.halves ?: return null
        return withContext(io) {
            runCatching {
                val formula = NarrationFormulaCatalog.match(leader, response, key.language) ?: return@runCatching null
                val profile = synthesisProfile(key.speaker.pack) ?: return@runCatching null
                NarrationAudioIdentity.piper(
                    formula, key.role, key.language, key.text, key.speaker, key.speed, profile, NarrationAppBuild.stamp(context)
                )
            }.getOrNull()
        }
    }

    /** True when the first chunk of [part] would come from stored audio (no model needed for it). */
    private suspend fun storedAlready(part: VoicePart, halves: Pair<String, String>?): Boolean {
        val text = chunk(part.text, minOf(maxInput(), PiperTtsService.MAX_TEXT)).first()
        val identity = identityOf(keyOf(text, part, halves)) ?: return false
        return generatedAudio().has(identity)
    }

    /** After the last chunk of a request has started: makes the first chunk the caller said comes next. */
    private fun prepareUpcoming(gen: Int, upcoming: UpcomingSpeech?) {
        if (upcoming == null || gen != generation) return
        discardCarried()
        val choice = currentChoice()
        val part: VoicePart
        val halves: Pair<String, String>?
        val written = if (upcoming.female) null else writtenParts(
            upcoming.leader, upcoming.response, choice, if (upcoming.dialogue) _voiceMode.value else RecitationVoiceMode.DUAL_DIALOGUE
        )
        if (written != null) {
            part = written.firstOrNull() ?: return
            halves = if (upcoming.dialogue) halvesOf(upcoming.leader, upcoming.response) else null
        } else if (upcoming.dialogue) {
            val mode = _voiceMode.value
            val hasResponse = upcoming.response.isNotBlank()
            val readLeader = !hasResponse || mode != RecitationVoiceMode.FEMALE
            val readResponse = hasResponse && mode != RecitationVoiceMode.MALE
            part = when {
                readLeader && upcoming.leader.isNotBlank() -> VoicePart("leader", upcoming.leader, response = false, choice.leader)
                readResponse -> VoicePart("response", upcoming.response, response = true, choice.response)
                else -> return
            }
            halves = halvesOf(upcoming.leader, upcoming.response)
        } else {
            if (upcoming.leader.isBlank()) return
            part = VoicePart("single", upcoming.leader, upcoming.female, if (upcoming.female) choice.response else choice.leader)
            halves = null
        }
        if (part.speaker == null) return
        val key = keyOf(chunk(part.text, minOf(maxInput(), PiperTtsService.MAX_TEXT)).first(), part, halves)
        carried = Ahead(key, scope.async(Dispatchers.Main.immediate) { produceSafely(key, gen, 0) })
    }

    private fun discardCarried() {
        val held = carried ?: return
        carried = null
        discard(held)
    }

    /** Audio made ahead that will not be played: stopped if still being made, its loan given back if made. */
    private fun discard(ahead: Ahead?) {
        if (ahead == null || ahead.taken) return
        ahead.taken = true
        NarrationTrace.count(NarrationTrace.Count.PREPARE_DISCARDED)
        val audio = ahead.audio
        if (audio.isCompleted) {
            if (!audio.isCancelled) runCatching { audio.getCompleted()?.close() }
        } else {
            audio.invokeOnCompletion { cause -> if (cause == null) runCatching { audio.getCompleted()?.close() } }
            audio.cancel()
        }
    }

    private suspend fun awaitAndroid(
        id: String, text: String, response: Boolean, choice: VoiceChoice, started: (() -> Unit)? = null
    ): Boolean {
        if (androidAvailability != VoiceAvailability.READY) return false
        val engine = tts ?: return false
        val signal = CompletableDeferred<Boolean>()
        pendingAndroid = PendingAndroid(id, signal, started)
        try {
            NarrationTrace.count(NarrationTrace.Count.ANDROID_QUEUED)
            val queued = runCatching {
                applyAndroidVoice(engine, response, choice)
                engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, id) != TextToSpeech.ERROR
            }.getOrDefault(false)
            return queued && NarrationTrace.span(NarrationTrace.Span.ANDROID_UTTERANCE) { signal.await() }
        } finally {
            if (pendingAndroid?.id == id) pendingAndroid = null
        }
    }

    private fun applyAndroidVoice(engine: TextToSpeech, response: Boolean, choice: VoiceChoice) {
        val name = if (response) choice.response else choice.leader
        voiceByName[name]?.let { v -> runCatching { engine.setVoice(v) } }
        engine.setPitch(if (response) choice.responsePitch else choice.leaderPitch)
        engine.setSpeechRate((0.92f * speedMultiplier).coerceIn(0.4f, 2.0f))
    }

    /** Queues [text] in engine-sized chunks under one logical part. */
    private fun queuePart(
        gen: Int, part: String, text: String, female: Boolean, flush: Boolean,
        choice: VoiceChoice, shown: String = text
    ) {
        val engine = tts
        if (engine == null || androidAvailability != VoiceAvailability.READY) {
            tracker.stop()
            publish()
            _playbackIssue.value = androidAvailability
            return
        }
        applyAndroidVoice(engine, female, choice)
        val chunks = chunk(text, maxInput())
        chunks.forEachIndexed { i, piece ->
            val id = "g$gen:$part:$i"
            tracker.register(id, shown)
            NarrationTrace.count(NarrationTrace.Count.ANDROID_QUEUED)
            val result = engine.speak(piece, if (flush && i == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD, null, id)
            // A refused request never reports back; without this the narrator
            // would look busy forever.
            if (result == TextToSpeech.ERROR) {
                AppLog.failure(LogEvent.TTS_PLAYBACK)
                tracker.onError(id)
                publish()
                _playbackIssue.value = VoiceAvailability.PLAYBACK_ERROR
            }
        }
    }

    private fun silence(gen: Int, part: String, millis: Long, flush: Boolean) {
        val engine = tts ?: return
        val id = "g$gen:$part"
        NarrationTrace.pause(millis, gen)
        runCatching {
            engine.playSilentUtterance(millis, if (flush) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD, id)
        }
    }

    private fun maxInput(): Int =
        runCatching { TextToSpeech.getMaxSpeechInputLength() }.getOrDefault(4000).coerceAtLeast(500) - 100

    /**
     * Cancels speech only; the session (focus, service) is left for the caller to keep or end.
     * Every audio being made or made ahead is dropped, its late result ignored and its file given
     * back; only a new request ([keepCarried]) keeps the chunk announced for it, to check it.
     */
    private fun halt(keepCarried: Boolean = false) {
        generation++
        mixedPlayback?.cancel()
        mixedPlayback = null
        pendingAndroid = null
        if (!keepCarried) discardCarried()
        piperPlayer.stop()
        mainHandler.removeCallbacksAndMessages(null)
        if (tracker.playing) NarrationTrace.count(NarrationTrace.Count.CANCELS)
        tracker.stop()
        audible = false
        awaitingAudio = false
        tts?.stop()
        publish()
    }

    /** Stops narration for good: releases audio focus and the foreground service. */
    fun stop() {
        _interrupted.value = false
        resumeRequest = null
        sleepArmed = false
        sleepHandler.removeCallbacksAndMessages(null)
        _stopCount.value++
        halt()
        endSession()
        narrationTitle = null
    }

    /**
     * PRIV-02: whether the activity on screen is only being recreated (rotation, night mode, text size). Asked when a
     * screen is torn down, also while the app is in the background. The person has not left it, so the reading goes on.
     */
    internal var recreating: () -> Boolean = { false }
    /** The reading list that was playing when the screen was recreated; the new screen takes it once. */
    private var carriedQueue: Any? = null
    internal fun carryQueue(queue: Any) { carriedQueue = queue }
    internal fun takeCarriedQueue(): Any? = carriedQueue.also { carriedQueue = null }

    /** A screen that was reading goes away: stop, unless it is only being recreated. */
    fun leaveScreen() { if (!recreating()) stop() }

    private var rosaryHolders = 0
    private var releaseRequested = false

    /** Ownership bridge for the activity-scoped Rosary narration holder. Main-thread only. */
    internal fun retainForRosaryHolder(): AutoCloseable {
        rosaryHolders++
        var closed = false
        return AutoCloseable {
            if (!closed) {
                closed = true
                rosaryHolders--
                if (rosaryHolders == 0 && releaseRequested) release()
            }
        }
    }

    fun release() {
        if (rosaryHolders > 0) { releaseRequested = true; return }
        releaseRequested = false
        stop()
        if (active === this) active = null
        scope.cancel()
        tts?.shutdown()
        tts = null
        appliedTo = null
        isInitialized = false
        _isReady.value = false
        toneGenerator?.release()
        toneGenerator = null
    }

    companion object {
        /** The manager the notification buttons talk to (the app has one). */
        @Volatile internal var active: LiturgicalTtsManager? = null
        /** Pause between parts that does not yet count as «narration ended». */
        internal const val IDLE_GRACE_MS = 4_000L

        /**
         * Performance plan, F1A step 1. True: [setLanguage] tells the engine again only when
         * the language, the engine or its last answer call for it. False restores 2.6.15,
         * where every call (one per Rosary step) applied the language, read the engine's
         * voices and rebuilt the options. Nothing is stored: flipping it needs no data change.
         */
        @Volatile internal var idempotentLanguage = true

        /**
         * Performance plan, F1A step 2. True: the offline voices of the language are read from
         * disk once per inventory (see [VoiceInventory]) and download progress rebuilds nothing.
         * False restores 2.6.15: every voice choice checks the files and every progress percent
         * rebuilds the options. Nothing is stored.
         */
        @Volatile internal var inventorySnapshot = true

        /**
         * Performance plan, F1C step A. True: the offline voice makes a chunk's audio during the
         * chime and the next chunk while the current one is heard (one synthesis at a time, at most
         * one chunk ahead), so the chime, the 900 ms breath and the reader's 260 ms are no longer
         * followed by the synthesis. False restores the 2.6.15 order: wait, synthesise, play.
         * Nothing is stored: flipping it needs no data change and takes effect at the next request.
         */
        @Volatile internal var prepareAhead = true

        /**
         * Performance plan, F1C step B. True: offline audio goes through [NarrationAudioCache]: the
         * halves of the public formulas it admits are kept and reused, everything else is an
         * ephemeral file of its own directory. False restores the 2.6.15 temporary file in cacheDir.
         * [NarrationAudioCache.enabled] turns only reuse and storage off. Nothing is migrated.
         */
        @Volatile internal var audioCache = true
        /** Silence after which a running sleep timer is forgotten. */
        internal const val SLEEP_STALE_MS = 2 * 60_000L

        private fun deviceLanguage(): AppLanguage = when (Locale.getDefault().language) {
            "es" -> AppLanguage.ES
            "pt" -> AppLanguage.PT
            else -> AppLanguage.EN
        }
        /** The silence between a versicle and its response, and before the next versicle. */
        private const val TURN_BREATH_MS = 450L

        /**
         * Splits [text] into pieces no longer than [limit], preferring
         * paragraph, then sentence, then word boundaries.
         */
        internal fun chunk(text: String, limit: Int): List<String> {
            if (text.length <= limit) return listOf(text)
            val out = mutableListOf<String>()
            var rest = text.trim()
            while (rest.length > limit) {
                val window = rest.substring(0, limit)
                val cut = listOf("\n\n", ". ", "; ", ", ", " ")
                    .map { sep -> window.lastIndexOf(sep).let { if (it > limit / 3) it + sep.length else -1 } }
                    .firstOrNull { it > 0 } ?: limit
                out += rest.substring(0, cut).trim()
                rest = rest.substring(cut).trim()
            }
            if (rest.isNotEmpty()) out += rest
            return out
        }
    }
}
