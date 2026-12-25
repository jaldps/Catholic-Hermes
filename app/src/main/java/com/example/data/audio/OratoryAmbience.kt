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
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class AmbienceChannel(val track: String = "none", val volume: Int = 0, val on: Boolean = false) {
    val active get() = on && track in AmbienceTrack.ALL
}

data class AmbienceState(
    val candle: AmbienceChannel = AmbienceChannel(),
    val music: AmbienceChannel = AmbienceChannel(),
    val paused: Boolean = false
) {
    val active get() = candle.active || music.active
    val sounding get() = active && !paused
}

/** The edge the small candle rests on, and how far down the free height, from 0 to 1. */
data class CandlePlace(val start: Boolean = false, val height: Float = 0.7f)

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
    /** Whether the small candle accompanies the other screens. */
    val miniCandle: StateFlow<Boolean> = _miniCandle
    private val _candlePlace = MutableStateFlow(CandlePlace())
    /** Where the person left the small candle. */
    val candlePlace: StateFlow<CandlePlace> = _candlePlace
    /** Told «candle» or «music» when a sound cannot be played. */
    var onError: ((String) -> Unit)? = null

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
    /** Another app holds the sound for a moment (a call, a navigation voice). */
    private var waiting = false

    fun install(app: Application) {
        context = app
        prefs = app.getSharedPreferences("oratory_ambience", Context.MODE_PRIVATE)
            .also {
                _miniCandle.value = it.getBoolean(MINI, true)
                _candlePlace.value = CandlePlace(it.getBoolean(START, false), it.getFloat(HEIGHT, CandlePlace().height).coerceIn(0f, 1f))
            }
        app.registerActivityLifecycleCallbacks(object : Application.ActivityLifecycleCallbacks {
            override fun onActivityStarted(activity: Activity) {
                startedActivities++
                main.removeCallbacks(leave)
                if (foreground) return
                // Music the person started elsewhere meanwhile is not interrupted; the candle waits, paused.
                val other = guests.isEmpty() && app.getSystemService(AudioManager::class.java)?.isMusicActive == true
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
        if (turnedOn) waiting = false
        _state.value = next.copy(paused = next.active && now.paused && !turnedOn)
        sync()
    }

    fun pause() { if (_state.value.active) { _state.value = _state.value.copy(paused = true); sync() } }

    fun resume() { waiting = false; _state.value = _state.value.copy(paused = false); sync() }

    fun off() { _state.value = AmbienceState(); sync() }

    fun showMiniCandle(show: Boolean) {
        _miniCandle.value = show
        prefs?.edit()?.putBoolean(MINI, show)?.apply()
    }

    fun placeCandle(place: CandlePlace) {
        _candlePlace.value = place
        prefs?.edit()?.putBoolean(START, place.start)?.putFloat(HEIGHT, place.height)?.apply()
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

    /** The sound a guest had lost for a moment is back. */
    fun returned() = onMain { if (waiting) { waiting = false; sync() } }

    private fun onMain(work: () -> Unit) { if (Looper.myLooper() == Looper.getMainLooper()) work() else main.post(work) }

    private val restore = Runnable { sync() }

    private fun lost(briefly: Boolean) {
        if (briefly) { waiting = true; sync() } else pause()
    }

    private val focusListener = AudioManager.OnAudioFocusChangeListener { change ->
        when (change) {
            AudioManager.AUDIOFOCUS_GAIN -> { hasFocus = true; waiting = false; sync() }
            AudioManager.AUDIOFOCUS_LOSS -> { hasFocus = false; if (guests.isEmpty()) lost(false) }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> if (guests.isEmpty()) lost(true)
        }
    }
    private val attributes = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()
    private val focusRequest by lazy {
        if (Build.VERSION.SDK_INT >= 26) AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
            .setAudioAttributes(attributes).setOnAudioFocusChangeListener(focusListener, main).build() else null
    }
    private val noisy = object : BroadcastReceiver() { override fun onReceive(c: Context?, intent: Intent?) = pause() }
    private var noisyOn = false

    @Suppress("DEPRECATION")
    private fun focus(wanted: Boolean): Boolean {
        val audio = context?.getSystemService(AudioManager::class.java) ?: return false
        if (wanted == hasFocus) return hasFocus
        if (!wanted) {
            hasFocus = false
            if (Build.VERSION.SDK_INT >= 26) audio.abandonAudioFocusRequest(focusRequest!!) else audio.abandonAudioFocus(focusListener)
            return false
        }
        val answer = if (Build.VERSION.SDK_INT >= 26) audio.requestAudioFocus(focusRequest!!)
        else audio.requestAudioFocus(focusListener, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN)
        hasFocus = answer == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        return hasFocus
    }

    /** Brings the players in line with everything above. */
    private fun sync() {
        val app = context ?: return
        val now = _state.value
        val wanted = foreground && now.sounding
        // While waiting for a call to end the request stays, so Android says when the sound is free again.
        if (!wanted) focus(false)
        else if (!waiting && guests.isEmpty() && !focus(true)) { pause(); return }
        val play = wanted && !waiting && audible
        if (play != noisyOn) {
            noisyOn = play
            runCatching {
                if (play) ContextCompat.registerReceiver(app, noisy, IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY), ContextCompat.RECEIVER_NOT_EXPORTED)
                else app.unregisterReceiver(noisy)
            }
        }
        val duck = guests.minOfOrNull { it.level } ?: 1f
        for ((name, channel) in listOf("candle" to now.candle, "music" to now.music)) {
            val track = AmbienceTrack.ALL[channel.track]?.takeIf { play && channel.on }
            val current = loops[name]
            if (current != null && current.track != track) { current.finish(); loops -= name }
            if (track == null) continue
            val level = track.level(channel.volume) * duck
            loops[name]?.let { it.level = level } ?: run {
                loops[name] = AmbienceLoop(app, track, attributes, level) { failed ->
                    main.post {
                        if (loops[name] !== failed) return@post
                        loops -= name
                        set(name, channel.copy(on = false))
                        onError?.invoke(name)
                    }
                }.also { it.start() }
            }
        }
    }

    private const val MINI = "mini_candle"
    private const val START = "candle_start"
    private const val HEIGHT = "candle_height"
}
