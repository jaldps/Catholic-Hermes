package com.example.data.audio

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
import com.example.data.repository.Chant
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

/** A note of the guide melody: which syllable it belongs to, its MIDI pitch, and its start and length in pulses. */
data class GuideNote(val stanza: Int, val unit: Int, val midi: Int, val start: Float, val pulses: Float)

/**
 * The plain melody of a chant as a guide to learn it: every note lasts the same, the one before a bar twice as long, and
 * the bar itself is a breath. The rhythm of the singer is not written in the notes, so none is invented here.
 */
fun guideMelody(chant: Chant, high: Boolean): List<GuideNote> {
    val pitches = chant.stanzas.flatten().flatMap { u -> u.notes.map { it[0] } }
    val shift = (if (high) 65 else 55) - (pitches.min() + pitches.max()) / 2
    val result = ArrayList<GuideNote>()
    var at = 0f
    chant.stanzas.forEachIndexed { s, stanza ->
        stanza.forEachIndexed { i, unit ->
            if (unit.bar > 0) at += when (unit.bar) { 1 -> 0.3f; 2 -> 0.5f; 3 -> 1f; 4 -> 1.4f; else -> 2f }
            else {
                val beforeBar = (stanza.getOrNull(i + 1)?.bar ?: 5) >= 2
                unit.notes.forEachIndexed { n, note ->
                    val pulses = if (beforeBar && n == unit.notes.lastIndex) 2f else 1f
                    result += GuideNote(s, i, note[0] + shift, at, pulses); at += pulses
                }
            }
        }
    }
    return result
}

/** Plays a [guideMelody] with a soft tone made by the app. Call every method from the main thread. */
class ChantMelodyPlayer(private val context: Context, private val scope: CoroutineScope) {
    private val _active = MutableStateFlow<Pair<Int, Int>?>(null)
    /** Stanza and unit that sound now; null when silent. */
    val active: StateFlow<Pair<Int, Int>?> = _active
    private val _playing = MutableStateFlow<String?>(null)
    /** Id of the chant that plays. */
    val playing: StateFlow<String?> = _playing
    private var job: Job? = null
    private val manager get() = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val attributes = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()
    private val focusListener = AudioManager.OnAudioFocusChangeListener {
        if (it < 0) scope.launch { OratoryAmbience.taken(AmbienceGuest.MELODY, briefly = it != AudioManager.AUDIOFOCUS_LOSS); stop() }
    }
    private val focus = if (Build.VERSION.SDK_INT >= 26) AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT).setAudioAttributes(attributes).setOnAudioFocusChangeListener(focusListener).build() else null
    private val noisy = object : BroadcastReceiver() { override fun onReceive(c: Context?, intent: Intent?) = stop() }
    private var held = false

    fun play(chant: Chant, high: Boolean) {
        stop()
        val audio = manager ?: return
        OratoryAmbience.enter(AmbienceGuest.MELODY)
        @Suppress("DEPRECATION")
        val granted = if (Build.VERSION.SDK_INT >= 26) audio.requestAudioFocus(focus!!) else audio.requestAudioFocus(focusListener, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
        if (granted != AudioManager.AUDIOFOCUS_REQUEST_GRANTED) { OratoryAmbience.leave(AmbienceGuest.MELODY); return }
        context.registerReceiver(noisy, IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY))
        held = true
        _playing.value = chant.id
        val notes = guideMelody(chant, high)
        // Lazy, so that [job] already names this melody when it starts.
        val started = scope.launch(start = CoroutineStart.LAZY) {
            val self = coroutineContext[Job]
            var track: AudioTrack? = null
            try {
                val player = AudioTrack.Builder().setAudioAttributes(attributes)
                    .setAudioFormat(AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT).setSampleRate(RATE).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
                    .setBufferSizeInBytes(maxOf(RATE, AudioTrack.getMinBufferSize(RATE, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT))).build()
                track = player
                player.play()
                val writer = launch(Dispatchers.Default) {
                    val tone = GuideTone(notes)
                    val block = ShortArray(RATE / 20)
                    while (isActive && tone.fill(block)) {
                        var done = 0
                        // Never blocks, so a stop is obeyed at once.
                        while (isActive && done < block.size) {
                            val wrote = player.write(block, done, block.size - done, AudioTrack.WRITE_NON_BLOCKING)
                            if (wrote < 0) return@launch
                            done += wrote
                            if (done < block.size) delay(20)
                        }
                    }
                }
                val end = notes.last().let { it.start + it.pulses }
                var index = 0
                while (isActive) {
                    val pulse = (player.playbackHeadPosition.toLong() and 0xffffffffL) / (RATE * PULSE)
                    while (index < notes.lastIndex && notes[index + 1].start <= pulse) index++
                    _active.value = notes[index].stanza to notes[index].unit
                    if (pulse >= end - 0.1f || (writer.isCompleted && player.playState != AudioTrack.PLAYSTATE_PLAYING)) break
                    delay(30)
                }
                writer.cancel()
            } catch (_: IllegalStateException) {
            } catch (_: UnsupportedOperationException) {
            } finally {
                track?.let { runCatching { it.pause(); it.flush() }; it.release() }
                // A melody replaced by another leaves the new one's state alone.
                if (job === self) { job = null; silence() }
            }
        }
        job = started
        started.start()
    }

    fun stop() {
        job?.cancel()
        job = null
        silence()
    }

    private fun silence() {
        _active.value = null
        _playing.value = null
        if (!held) return
        held = false
        OratoryAmbience.leave(AmbienceGuest.MELODY)
        runCatching { context.unregisterReceiver(noisy) }
        @Suppress("DEPRECATION")
        if (Build.VERSION.SDK_INT >= 26) manager?.abandonAudioFocusRequest(focus!!) else manager?.abandonAudioFocus(focusListener)
        OratoryAmbience.released()
    }

    companion object {
        const val RATE = 22050
        /** Seconds a single note lasts. */
        const val PULSE = 0.42f
    }
}

/** A soft, voice-like tone. Notes of a phrase are joined, with a small dip so that repeated ones can be told apart. */
internal class GuideTone(private val notes: List<GuideNote>) {
    private var sample = 0L
    private var index = 0
    private var phase = 0.0
    private val total = ((notes.last().let { it.start + it.pulses } + 0.5f) * ChantMelodyPlayer.PULSE * ChantMelodyPlayer.RATE).toLong()

    /** False when the melody is over. */
    fun fill(block: ShortArray): Boolean {
        if (sample >= total) return false
        for (i in block.indices) {
            val pulse = sample / (ChantMelodyPlayer.RATE * ChantMelodyPlayer.PULSE)
            while (index < notes.lastIndex && notes[index + 1].start <= pulse) index++
            val note = notes[index]
            val since = (pulse - note.start) * ChantMelodyPlayer.PULSE
            val left = (note.start + note.pulses - pulse) * ChantMelodyPlayer.PULSE
            val level = if (since < 0 || left <= 0) 0f else min(1f, min(since / 0.035f, left / 0.06f))
            phase = (phase + 2 * PI * 440.0 * 2.0.pow((note.midi - 69) / 12.0) / ChantMelodyPlayer.RATE) % (2 * PI)
            val wave = sin(phase) + 0.45 * sin(2 * phase) + 0.22 * sin(3 * phase) + 0.10 * sin(4 * phase) + 0.05 * sin(5 * phase)
            block[i] = (wave * level * 9000).toInt().toShort()
            sample++
        }
        return true
    }
}
