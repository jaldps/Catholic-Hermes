package com.example.data.diagnostics

import android.os.Build
import android.os.SystemClock
import android.os.Trace
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLongArray

/**
 * Local, optional measurement of spoken narration (performance plan, F4a).
 *
 * - Every stage is an async trace section with a stable name (`c1.*`), visible in
 *   Perfetto for the app and the `:piper` process alike (API 29+), and every counter
 *   is a trace counter track. Both cost one cheap check when nobody is tracing.
 * - In-memory counters per process, readable and resettable from tests. The `:piper`
 *   process has its own copy: its values are only visible there and in Perfetto.
 * - An optional timeline (off by default) of monotonic timestamps with an ephemeral
 *   session number and part index.
 *
 * Nothing here ever records prayer text, names, paths, voices or anything personal,
 * writes to disk or logcat, or uses the network. It never changes what is said or when.
 */
internal object NarrationTrace {
    /** No session or part. */
    const val NONE = -1

    /** Stages with a duration. Names are stable: Perfetto queries and reports depend on them. */
    enum class Span(val label: String) {
        // App process: manager and voice inventory.
        LANGUAGE("c1.voice.language"),          // TextToSpeech.setLanguage applied by the manager
        INVENTORY("c1.voice.inventory"),        // TextToSpeech.getVoices read by the manager
        VOICE_OPTIONS("c1.voice.options"),      // voice options rebuilt (install checks + ranking)
        INSTALL_CHECK("c1.voice.installed"),    // one Piper pack checked on disk (both processes)
        CACHE("c1.voice.cache"),                // reserved for the generated-audio cache (F1B)
        CHIME_WAIT("c1.voice.chime"),           // the 350 ms after the chime, Piper queue
        PART("c1.voice.part"),                  // one chunk of one part, Piper queue: synth + play or Android
        BREATH_WAIT("c1.voice.breath"),         // the 900 ms between leader and response, Piper queue
        ANDROID_UTTERANCE("c1.android.utterance"), // Android voice inside the Piper queue: queued to done
        QUEUE_GAP("c1.queue.gap"),              // the 260 ms between passages of a reading queue
        PREPARE("c1.voice.prepare"),            // one Piper chunk made ready ahead (cache or synthesis), F1C
        AUDIO_WAIT("c1.voice.wait"),            // waiting for a chunk's audio after its scheduled moment, F1C
        // App process: Piper client and player.
        PIPER_REQUEST("c1.piper.request"),      // one synthesis request: lock, bind, wait, unbind
        CONNECT("c1.piper.connect"),            // bindService until connected (or failed)
        PLAYER_PREPARE("c1.player.prepare"),    // new MediaPlayer until prepared
        PLAYBACK("c1.player.play"),             // MediaPlayer.start until completion or stop
        // :piper process.
        SERVICE("c1.piper.service"),            // request received until the reply is sent
        MODEL_LOAD("c1.piper.model"),           // a real ONNX model load (OfflineTts created)
        PHONEME_DATA("c1.piper.phonemedata"),   // pronunciation data checked or extracted
        PHONEMES("c1.piper.phonemes"),          // phonemizer run for one chunk (includes the data check)
        INFERENCE("c1.piper.inference"),        // Sherpa generation for one chunk
        WAV("c1.piper.wav"),                    // PCM16 written to the descriptor
    }

    /** Events without a duration. */
    enum class Count(val label: String) {
        REQUESTS("c1.n.request"),               // speakSingle / speakDialogue / preview accepted
        LANGUAGE_REQUESTS("c1.n.setlanguage"),  // public setLanguage calls, applied or not
        ANDROID_QUEUED("c1.n.android.queued"),  // utterances handed to the Android engine
        ANDROID_STARTED("c1.n.android.start"),  // Android engine onStart
        ANDROID_DONE("c1.n.android.done"),      // Android engine onDone / onError
        ANDROID_FALLBACKS("c1.n.android.fallback"), // a part with a Piper voice read by Android
        PAUSES("c1.n.pause"),                   // liturgical pauses scheduled (any engine)
        PAUSE_MS("c1.n.pause.ms"),              // their total in milliseconds
        CANCELS("c1.n.cancel"),                 // narration halted while something was playing
        DISCARDED("c1.n.discard"),              // late callback of an older recitation ignored
        ERRORS("c1.n.error"),                   // playback failure reported to the person
        MODEL_REUSED("c1.n.model.reuse"),       // :piper kept the loaded model for a request
        MODEL_RELEASED("c1.n.model.release"),   // :piper released a model to load another
        CACHE_HITS("c1.n.cache.hit"),           // reserved (F1B)
        CACHE_MISSES("c1.n.cache.miss"),        // reserved (F1B)
        PREPARE_DISCARDED("c1.n.prepare.discard"), // audio made ready ahead and not used (skip, stop, change), F1C
    }

    /** One timeline entry: B(egin) / E(nd) of a span, or C(ount) with the increment. */
    data class Event(val atNanos: Long, val phase: Char, val name: String, val session: Int, val part: Int, val value: Long)

    /** Off by default. When on, keeps the last [TIMELINE_CAPACITY] events in memory only. */
    @Volatile var timelineEnabled: Boolean = false
    const val TIMELINE_CAPACITY = 512

    private val spanCalls = AtomicLongArray(Span.entries.size)
    private val spanNanos = AtomicLongArray(Span.entries.size)
    private val counts = AtomicLongArray(Count.entries.size)
    private val cookies = AtomicInteger()
    private val events = ArrayDeque<Event>()

    /** False in plain JVM tests, where android.os is a stub: use System.nanoTime and no trace. */
    private val onAndroid: Boolean = runCatching { SystemClock.elapsedRealtimeNanos(); true }.getOrDefault(false)

    @PublishedApi internal fun now(): Long = if (onAndroid) SystemClock.elapsedRealtimeNanos() else System.nanoTime()

    /** Measures [block], which may suspend and resume on another thread. */
    inline fun <T> span(span: Span, session: Int = NONE, part: Int = NONE, block: () -> T): T {
        val startedAt = now()
        val cookie = opened(span, session, part, startedAt)
        try {
            return block()
        } finally {
            closed(span, cookie, session, part, startedAt)
        }
    }

    /** For stages that end in a callback. [Open.end] may be called more than once. */
    fun begin(span: Span, session: Int = NONE, part: Int = NONE): Open {
        val startedAt = now()
        return Open(span, opened(span, session, part, startedAt), session, part, startedAt)
    }

    class Open internal constructor(
        private val span: Span, private val cookie: Int, private val session: Int, private val part: Int, private val startedAt: Long
    ) {
        private val ended = AtomicBoolean(false)
        fun end() { if (ended.compareAndSet(false, true)) closed(span, cookie, session, part, startedAt) }
    }

    fun count(counter: Count, session: Int = NONE, part: Int = NONE, by: Long = 1) {
        val total = counts.addAndGet(counter.ordinal, by)
        if (onAndroid && Build.VERSION.SDK_INT >= 29 && Trace.isEnabled()) Trace.setCounter(counter.label, total)
        record('C', counter.label, session, part, by)
    }

    /** A liturgical pause of [millis] was scheduled. */
    fun pause(millis: Long, session: Int = NONE) {
        count(Count.PAUSES, session)
        count(Count.PAUSE_MS, session, by = millis)
    }

    @PublishedApi internal fun opened(span: Span, session: Int, part: Int, startedAt: Long): Int {
        spanCalls.incrementAndGet(span.ordinal)
        val cookie = cookies.incrementAndGet()
        if (onAndroid && Build.VERSION.SDK_INT >= 29 && Trace.isEnabled()) Trace.beginAsyncSection(span.label, cookie)
        record('B', span.label, session, part, 0, startedAt)
        return cookie
    }

    @PublishedApi internal fun closed(span: Span, cookie: Int, session: Int, part: Int, startedAt: Long) {
        val endedAt = now()
        spanNanos.addAndGet(span.ordinal, endedAt - startedAt)
        if (onAndroid && Build.VERSION.SDK_INT >= 29 && Trace.isEnabled()) Trace.endAsyncSection(span.label, cookie)
        record('E', span.label, session, part, endedAt - startedAt, endedAt)
    }

    private fun record(phase: Char, name: String, session: Int, part: Int, value: Long, at: Long = -1) {
        if (!timelineEnabled) return
        val event = Event(if (at >= 0) at else now(), phase, name, session, part, value)
        synchronized(events) {
            if (events.size == TIMELINE_CAPACITY) events.removeFirst()
            events.addLast(event)
        }
    }

    // ---- reading (tests, debugging) ----------------------------------------

    fun calls(span: Span): Long = spanCalls.get(span.ordinal)
    fun totalNanos(span: Span): Long = spanNanos.get(span.ordinal)
    fun value(counter: Count): Long = counts.get(counter.ordinal)
    fun timeline(): List<Event> = synchronized(events) { events.toList() }

    /** Every counter and span call count of this process, by stable name. */
    fun snapshot(): Map<String, Long> = buildMap {
        Span.entries.forEach { put(it.label, calls(it)) }
        Count.entries.forEach { put(it.label, value(it)) }
    }

    fun reset() {
        for (i in 0 until spanCalls.length()) { spanCalls.set(i, 0); spanNanos.set(i, 0) }
        for (i in 0 until counts.length()) counts.set(i, 0)
        synchronized(events) { events.clear() }
    }
}
