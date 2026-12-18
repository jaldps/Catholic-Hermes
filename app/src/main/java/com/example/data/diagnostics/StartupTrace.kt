package com.example.data.diagnostics

import android.os.Build
import android.os.Looper
import android.os.SystemClock
import android.os.Trace
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLongArray

/**
 * Local, optional measurement of app startup and its background work (performance plan, F2A),
 * built like [NarrationTrace]: async trace sections and counter tracks with stable `c1.*` names
 * for Perfetto, in-memory counters readable from tests and an optional in-memory timeline.
 *
 * Nothing here records prayer text, names, dates, places, languages, reminders or anything
 * personal, writes to disk or logcat, or uses the network. It never changes what the app does.
 */
internal object StartupTrace {
    /** Stages with a duration. Names are stable: Perfetto queries and reports depend on them. */
    enum class Span(val label: String) {
        CREATE("c1.start.create"),              // MainActivity.onCreate until setContent returns
        REPOSITORY("c1.start.repository"),      // CatholicDataRepository constructor
        VOICE_ENGINE("c1.start.voice"),         // LiturgicalTtsManager constructor (TextToSpeech, chime)
        DATABASE("c1.start.database"),          // Room instance and DAO handle (the file opens on first query)
        BACKUP_SERVICE("c1.start.backupservice"), // BackupService.create
        RECOVERY("c1.start.recovery"),          // recovery of a pending restore (barrier before any data)
        PREFERENCES("c1.start.preferences"),    // first read of the stored preferences in finishStartup
        READY("c1.start.ready"),                // finishStartup start until the app may show its content
        CONTENT("c1.start.content"),            // onCreate start until MainApp is first composed
        DAILY_LOAD("c1.day.load"),              // one computation of the day's readings, verse and liturgical day
        NOVENA_CATALOG("c1.catalog.novenas"),   // novena index and provenance read for the catalog
        WIDGET_REFRESH("c1.widget.refresh"),    // AppWidgets.refreshAll: provider queries, broadcasts, alarm
        RESCHEDULE("c1.alarm.reschedule"),      // one reconciliation of reminders and notices
    }

    /** Events without a duration. */
    enum class Count(val label: String) {
        FIRST_CONTENT("c1.n.start.content"),    // MainApp composed for the first time by an activity
        DAILY_DISCARDED("c1.n.day.discard"),    // a computed day not published (language, rules or date changed)
        SAINT_FETCHES("c1.n.day.saint"),        // network request for the saint of the day started
        WIDGET_REFRESH_MAIN("c1.n.widget.main"), // refreshAll called on the main thread
        WIDGET_OBSERVED("c1.n.widget.observed"), // refresh triggered by the observed data (debounced)
        RESCHEDULE_REQUESTS("c1.n.alarm.reschedule"), // ReminderScheduler.rescheduleAll calls
        RESCHEDULE_COALESCED("c1.n.alarm.coalesced"), // a request served by a pass that started after it
    }

    data class Event(val atNanos: Long, val phase: Char, val name: String, val value: Long)

    /** Off by default. When on, keeps the last [TIMELINE_CAPACITY] events in memory only. */
    @Volatile var timelineEnabled: Boolean = false
    const val TIMELINE_CAPACITY = 512

    private val spanCalls = AtomicLongArray(Span.entries.size)
    private val spanNanos = AtomicLongArray(Span.entries.size)
    private val counts = AtomicLongArray(Count.entries.size)
    private val cookies = AtomicInteger(1 shl 24) // apart from NarrationTrace's cookies
    private val events = ArrayDeque<Event>()

    private val onAndroid: Boolean = runCatching { SystemClock.elapsedRealtimeNanos(); true }.getOrDefault(false)
    private fun tracing() = onAndroid && Build.VERSION.SDK_INT >= 29 && Trace.isEnabled()

    @PublishedApi internal fun now(): Long = if (onAndroid) SystemClock.elapsedRealtimeNanos() else System.nanoTime()

    /** True on the main thread; false off it and in plain JVM tests. */
    fun onMainThread(): Boolean = runCatching { Looper.myLooper() == Looper.getMainLooper() }.getOrDefault(false)

    inline fun <T> span(span: Span, block: () -> T): T {
        val open = begin(span)
        try { return block() } finally { open.end() }
    }

    fun begin(span: Span): Open {
        val startedAt = now()
        spanCalls.incrementAndGet(span.ordinal)
        val cookie = cookies.incrementAndGet()
        if (tracing()) Trace.beginAsyncSection(span.label, cookie)
        record('B', span.label, 0, startedAt)
        return Open(span, cookie, startedAt)
    }

    class Open internal constructor(private val span: Span, private val cookie: Int, private val startedAt: Long) {
        private val ended = AtomicBoolean(false)
        fun end() {
            if (!ended.compareAndSet(false, true)) return
            val endedAt = now()
            spanNanos.addAndGet(span.ordinal, endedAt - startedAt)
            if (tracing()) Trace.endAsyncSection(span.label, cookie)
            record('E', span.label, endedAt - startedAt, endedAt)
        }
    }

    fun count(counter: Count, by: Long = 1) {
        val total = counts.addAndGet(counter.ordinal, by)
        if (tracing()) Trace.setCounter(counter.label, total)
        record('C', counter.label, by)
    }

    private fun record(phase: Char, name: String, value: Long, at: Long = -1) {
        if (!timelineEnabled) return
        val event = Event(if (at >= 0) at else now(), phase, name, value)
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
