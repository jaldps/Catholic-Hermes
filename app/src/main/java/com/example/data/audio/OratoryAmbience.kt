package com.example.data.audio

import android.annotation.SuppressLint
import android.app.Activity
import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.SharedPreferences
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class AmbienceChannel(val track: String = "none", val volume: Int = 0, val on: Boolean = false) {
    val active get() = on && track in AmbienceTrack.ALL
}

data class AmbienceState(
    val candle: AmbienceChannel = AmbienceChannel(),
    val music: AmbienceChannel = AmbienceChannel(),
    val paused: Boolean = false,
    /** Another app holds the sound for a moment (a call, a navigation voice). */
    val waiting: Boolean = false
) {
    val active get() = candle.active || music.active
    val sounding get() = active && !paused && !waiting
}

/** How the oratory accompanies a prayer: its candle in the header, or the whole screen lit only by it. */
enum class OratoryCompany { HEADER, CANDLELIGHT }

/** Something in the app that also sounds: narration lowers the ambience, a guide melody silences it. */
enum class AmbienceGuest(val level: Float) { NARRATION(0.3f), MELODY(0f) }

/**
 * The sounds of «Mi oratorio», kept by the app so they go on while the person moves between screens. The scene
 * only chooses them. They pause when the app leaves the foreground (no service, no notification), when another
 * app takes the sound and when headphones are unplugged. Every start of the app begins in silence.
 * Main thread only, except for the guests' calls.
 */
@SuppressLint("StaticFieldLeak") // Only the application context.
object OratoryAmbience {
    private val _state = MutableStateFlow(AmbienceState())
    val state: StateFlow<AmbienceState> = _state
    private val _miniCandle = MutableStateFlow(true)
    /** Whether the candle accompanies the other screens. */
    val miniCandle: StateFlow<Boolean> = _miniCandle
    private val _company = MutableStateFlow(OratoryCompany.HEADER)
    /** What the person chose for their prayers. */
    val company: StateFlow<OratoryCompany> = _company
    private val _light = MutableStateFlow(LIGHT)
    /** How far the candle lights the screen when praying by it, from 0 to 100. */
    val light: StateFlow<Int> = _light
    private val _failed = MutableStateFlow<String?>(null)
    /** «candle» or «music» when that sound could not be played, until someone has told the person. */
    val failed: StateFlow<String?> = _failed

    /** Off only in captures, where there is no decoder to play with. */
    internal var audible = true

    private var context: Context? = null
    private var prefs: SharedPreferences? = null
    private val main = Handler(Looper.getMainLooper())
    private val guests = mutableSetOf<AmbienceGuest>()
    private val loops = mutableMapOf<String, AmbienceLoop>()
    private var startedActivities = 0
    private var foreground = false
    private var hasFocus = false
    /** Android holds our request, even if another app has the sound for the moment. */
    private var registered = false
    private var lowered = false
    /** The chant each channel was playing when it was paused, and where. */
    private val left = mutableMapOf<String, Pair<AmbienceTrack, Long>>()
    private var stopAt = 0L
    private var waiting
        get() = _state.value.waiting
        set(value) { _state.value = _state.value.copy(waiting = value && _state.value.active) }

    fun install(app: Application) {
        context = app
        prefs = app.getSharedPreferences("oratory_ambience", Context.MODE_PRIVATE)
            .also {
                _miniCandle.value = it.getBoolean(MINI, true)
                _company.value = OratoryCompany.entries.firstOrNull { c -> c.name == it.getString(COMPANY, null) } ?: OratoryCompany.HEADER
                _light.value = it.getInt(LIGHT_KEY, LIGHT).coerceIn(0, 100)
            }
        app.registerActivityLifecycleCallbacks(object : Application.ActivityLifecycleCallbacks {
            override fun onActivityStarted(activity: Activity) {
                startedActivities++
                main.removeCallbacks(leave)
                if (foreground) return
                // Music the person started elsewhere meanwhile is not interrupted; the candle waits, paused.
                val other = guests.isEmpty() && !AmbienceLoop.anyHeard && app.getSystemService(AudioManager::class.java)?.isMusicActive == true
                if (other && _state.value.active) _state.value = _state.value.copy(paused = true)
                foreground = true
                sync()
            }
            override fun onActivityStopped(activity: Activity) {
                startedActivities = (startedActivities - 1).coerceAtLeast(0)
                // A rotation stops one activity just before it starts the next.
                if (startedActivities == 0) main.postDelayed(leave, 700)
            }
            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit
            override fun onActivityResumed(activity: Activity) = Unit
            override fun onActivityPaused(activity: Activity) = Unit
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
            override fun onActivityDestroyed(activity: Activity) = Unit
        })
    }

    private val leave = Runnable { if (startedActivities == 0) { foreground = false; sync() } }

    /** The scene's choice for one channel, «candle» or «music». */
    fun set(name: String, channel: AmbienceChannel) {
        val clean = channel.copy(volume = channel.volume.coerceIn(0, 100))
        val now = _state.value
        val next = when (name) { "candle" -> now.copy(candle = clean); "music" -> now.copy(music = clean); else -> return }
        // Turning a sound on is an explicit wish to hear it.
        val turnedOn = clean.active && !(if (name == "candle") now.candle else now.music).active
        _state.value = next.copy(paused = next.active && now.paused && !turnedOn, waiting = next.active && now.waiting && !turnedOn)
        sync()
    }

    fun pause() { if (_state.value.active) { _state.value = _state.value.copy(paused = true); sync() } }

    fun resume() { _state.value = _state.value.copy(paused = false, waiting = false); sync() }

    fun off() { _state.value = AmbienceState(); sync(); stopIn(0) }

    /** The scene's time for silence goes on when its page is left: the sound ends with it. 0 forgets it. */
    fun stopIn(millis: Long) {
        main.removeCallbacks(timeUp)
        stopAt = if (millis > 0) SystemClock.elapsedRealtime() + millis else 0
        if (millis > 0) main.postDelayed(timeUp, millis)
    }

    /** What is left of that time, 0 when there is none. */
    val timeLeft get() = if (stopAt == 0L) 0 else (stopAt - SystemClock.elapsedRealtime()).coerceAtLeast(0)

    private val timeUp = Runnable { off() }

    fun failureTold() { _failed.value = null }

    fun showMiniCandle(show: Boolean) {
        _miniCandle.value = show
        prefs?.edit()?.putBoolean(MINI, show)?.apply()
    }

    fun chooseCompany(company: OratoryCompany) {
        _company.value = company
        prefs?.edit()?.putString(COMPANY, company.name)?.apply()
    }

    fun setLight(level: Int) {
        _light.value = level.coerceIn(0, 100)
        prefs?.edit()?.putInt(LIGHT_KEY, _light.value)?.apply()
    }

    /** The channel's volume from a slider in the app: moving it from silence turns the sound on, at 0 it is off. */
    fun setVolume(name: String, volume: Int, fallbackTrack: String) {
        val now = if (name == "candle") _state.value.candle else _state.value.music
        val track = now.track.takeIf { it in AmbienceTrack.ALL } ?: fallbackTrack
        set(name, AmbienceChannel(track, volume, volume > 0))
    }

    /** Call before the guest asks Android for the audio focus, so the loss is recognised as our own. */
    fun enter(guest: AmbienceGuest) = onMain { main.removeCallbacks(restore); guests += guest; sync() }

    /** The guest has finished; short gaps between two readings do not bring the ambience up. */
    fun leave(guest: AmbienceGuest) = onMain {
        if (guests.remove(guest)) {
            main.removeCallbacks(restore)
            main.postDelayed(restore, 1200)
        }
    }

    /** Another app took the sound from a [guest]: the ambience must not take it back. */
    fun taken(guest: AmbienceGuest, briefly: Boolean) = onMain {
        if (guests.size == 1 && guests.remove(guest)) lost(briefly)
    }

    /** The guest that lost the sound for a moment has it back. */
    fun returned() = onMain { if (waiting) { waiting = false; sync() } }

    /** The guest gave its request back, so Android will not tell it when the sound is free: ask for ourselves. */
    fun released() = onMain { if (waiting && !registered) { main.removeCallbacks(askAgain); main.postDelayed(askAgain, 1200) } }

    private val askAgain = Runnable { if (waiting && !registered) { waiting = false; sync() } }

    private fun onMain(work: () -> Unit) { if (Looper.myLooper() == Looper.getMainLooper()) work() else main.post(work) }

    private val restore = Runnable { sync() }

    private fun lost(briefly: Boolean) {
        if (briefly) { waiting = true; sync() } else pause()
    }

    internal val focusListener = AudioManager.OnAudioFocusChangeListener { change ->
        lowered = change == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK
        when (change) {
            AudioManager.AUDIOFOCUS_GAIN -> { hasFocus = true; waiting = false; sync() }
            AudioManager.AUDIOFOCUS_LOSS -> { hasFocus = false; registered = false; if (guests.isEmpty()) lost(false) }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> { hasFocus = false; if (guests.isEmpty()) lost(true) }
            // From Android 8 the system lowers the sound by itself.
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> sync()
        }
    }
    private val attributes = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()
    private val focusRequest by lazy {
        if (Build.VERSION.SDK_INT >= 26) AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
            .setAudioAttributes(attributes).setOnAudioFocusChangeListener(focusListener, main)
            .setAcceptsDelayedFocusGain(true).build() else null
    }
    private val noisy = object : BroadcastReceiver() { override fun onReceive(c: Context?, intent: Intent?) = pause() }
    private var noisyOn = false

    private fun giveFocusBack() {
        val had = registered
        hasFocus = false; registered = false; lowered = false; waiting = false
        val audio = context?.getSystemService(AudioManager::class.java) ?: return
        @Suppress("DEPRECATION")
        if (had) { if (Build.VERSION.SDK_INT >= 26) audio.abandonAudioFocusRequest(focusRequest!!) else audio.abandonAudioFocus(focusListener) }
    }

    /** False when Android refuses. During a call it answers «later», and the ambience waits. */
    private fun askForFocus(): Boolean {
        if (hasFocus) return true
        val audio = context?.getSystemService(AudioManager::class.java) ?: return false
        @Suppress("DEPRECATION")
        val answer = if (Build.VERSION.SDK_INT >= 26) audio.requestAudioFocus(focusRequest!!)
        else audio.requestAudioFocus(focusListener, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN)
        hasFocus = answer == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        registered = answer != AudioManager.AUDIOFOCUS_REQUEST_FAILED
        lowered = false
        waiting = registered && !hasFocus
        return registered
    }

    /** Brings the players in line with everything above. */
    private fun sync() {
        val app = context ?: return
        if (stopAt in 1..SystemClock.elapsedRealtime()) { stopAt = 0; _state.value = AmbienceState() }
        val wanted = foreground && _state.value.run { active && !paused }
        // In the background nothing is asked for; on return it is asked again, whatever happened meanwhile.
        if (!wanted) giveFocusBack()
        else if (!waiting && guests.isEmpty() && !askForFocus()) { pause(); return }
        val now = _state.value
        val play = wanted && !waiting && audible
        // Also during a call or in the background: it must not come back through the speaker.
        val listen = now.active && !now.paused
        if (listen != noisyOn) {
            noisyOn = listen
            runCatching {
                if (listen) ContextCompat.registerReceiver(app, noisy, IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY), ContextCompat.RECEIVER_NOT_EXPORTED)
                else app.unregisterReceiver(noisy)
            }
        }
        val duck = minOf(guests.minOfOrNull { it.level } ?: 1f, if (lowered) 0.3f else 1f)
        for ((name, channel) in listOf("candle" to now.candle, "music" to now.music)) {
            val track = AmbienceTrack.ALL[channel.track]?.takeIf { play && channel.on }
            val current = loops[name]
            if (current != null && current.track != track) {
                current.finish(); loops -= name
                // A pause keeps the place in a chant; turning it off or choosing another does not.
                if (channel.active && AmbienceTrack.ALL[channel.track] == current.track) left[name] = current.track to current.position else left -= name
            } else if (!channel.active) left -= name
            if (track == null) continue
            val level = track.level(channel.volume) * duck
            loops[name]?.let { it.level = level } ?: run {
                loops[name] = AmbienceLoop(app, track, attributes, level, left.remove(name)?.takeIf { it.first == track }?.second ?: 0) { failed ->
                    main.post {
                        if (loops[name] !== failed) return@post
                        loops -= name
                        set(name, channel.copy(on = false))
                        _failed.value = name
                    }
                }.also { it.start() }
            }
        }
    }

    private const val MINI = "mini_candle"
    private const val COMPANY = "company"
    private const val LIGHT_KEY = "light"
    private const val LIGHT = 70
}
