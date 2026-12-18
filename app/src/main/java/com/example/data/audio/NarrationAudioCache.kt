package com.example.data.audio

import android.content.Context
import com.example.data.diagnostics.NarrationTrace
import com.example.data.models.AppLanguage
import com.example.ui.screens.NarrationFormulaCatalog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.Closeable
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean

/** Piper produced audio that failed validation twice: the caller keeps its Android fallback. */
internal class NarrationAudioException(message: String) : IOException(message)

/**
 * A ready WAV file on loan, independent of playback. Close it (`use { }`) when playback
 * ends, fails or is cancelled: a stored file is protected from eviction and clearing
 * while on loan, and an ephemeral one is deleted on close. [close] is idempotent and
 * may be called from any thread.
 */
internal class NarrationAudio internal constructor(
    val file: File,
    val origin: Origin,
    private val release: () -> Unit
) : Closeable {
    enum class Origin {
        /** Found in the cache: no synthesis was needed. */
        REUSED,
        /** Synthesised now and kept for next time. */
        STORED,
        /** Synthesised now and deleted on close (text not admitted, cache off or no room). */
        EPHEMERAL
    }

    private val closed = AtomicBoolean(false)
    val isClosed: Boolean get() = closed.get()
    override fun close() { if (closed.compareAndSet(false, true)) release() }
}

/**
 * The generated-audio cache of the app process (performance plan, F1B).
 *
 * What it keeps: only the halves of the public formulas listed in [NarrationFormula], said
 * by a Piper voice, after checking that the text is exactly the catalogue's text for that
 * formula, half and language ([admittedText]). Everything else (intentions, names, journal,
 * examination, confession, edited text, any composition, Android voices) only ever goes
 * through [ephemeral], whose file is deleted when its loan is closed and, at the latest,
 * at the next start.
 *
 * Where: one private directory under `cacheDir` ([DIRECTORY]). `cacheDir` is never part of
 * Android backup or device transfer (and the manifest disables both), the `.chbackup` file
 * only carries database rows and preferences, and the error-report FileProvider only exposes
 * `cache/error-reports/`. Files are Piper's own PCM16 WAV, byte for byte.
 *
 * Limits: [maxBytes] (50 MiB) for stored files, least recently used first out, counting the
 * bytes reserved by preparations in progress. With less than [MIN_FREE_BYTES] free on the
 * volume the cache is skipped and the audio is ephemeral, as before.
 *
 * Concurrency: one preparation per key; later callers wait for it and reuse the file. The
 * producer writes to a unique temporary file in the same directory; it is validated
 * (header, PCM size, sample rate, plausible length) and published by an atomic rename. A
 * corrupt result is discarded and produced once more; a second failure throws
 * [NarrationAudioException]. Partial audio is never served.
 *
 * Lifecycle: [invalidate], [forget] and [clear] raise a generation, so a preparation that
 * started earlier never publishes (its audio is handed back as ephemeral). Files on loan
 * are never deleted until their loan is closed.
 *
 * Locks: [lock] is a plain monitor held only for in-memory bookkeeping and for deleting or
 * renaming files of this directory, never while producing, waiting, playing or talking to
 * `:piper`. The producer runs in the caller's coroutine with no cache lock held. Order:
 * `PiperNarrator.requests` (the Piper mutex, also taken by `PiperNarrator.remove`) may be held
 * when calling into the cache ([invalidate] is safe inside `PiperNarrator.remove`'s
 * `deleteFiles`), but the cache never takes it, so the reverse order cannot happen.
 *
 * Owner: a single instance per app process, [get]. The `:piper` process never uses it.
 * Turning it off ([enabled] = false) sends every request through [ephemeral] at once,
 * without reinstalling or deleting anything.
 */
internal class NarrationAudioCache(
    private val root: File,
    private val admittedText: (NarrationFormula, NarrationRole, AppLanguage) -> String?,
    private val clock: () -> Long = System::currentTimeMillis,
    private val maxBytes: Long = DEFAULT_MAX_BYTES,
    private val usableSpace: (File) -> Long = { it.usableSpace },
    private val io: CoroutineDispatcher = Dispatchers.IO,
    /** Bytes reserved for one preparation until its real size is known. */
    private val estimate: (NarrationAudioIdentity) -> Long = { estimateBytes(it) },
    /**
     * Runs the deletion of a file whose loan was closed. A loan is usually closed on the main
     * thread when playback ends, so by default the file is deleted on [io], never by the caller.
     * Tests pass a direct runner to observe the deletion at once.
     */
    disposer: ((() -> Unit) -> Unit)? = null
) {
    private val background = CoroutineScope(SupervisorJob() + io)
    private val dispose: (() -> Unit) -> Unit = disposer ?: { work -> background.launch { work() } }
    /** Off: nothing is reused or stored; existing files stay until cleared or evicted. */
    @Volatile var enabled: Boolean = true

    /** Bytes of the stored files, how many, how many are on loan, and bytes waiting for a loan to close. */
    data class Usage(val storedBytes: Long, val storedFiles: Int, val filesInUse: Int, val pendingDeletionBytes: Long)

    /** What [clear] removed now, and how many files on loan it will remove when their loan closes. */
    data class Cleared(val deletedBytes: Long, val deferredFiles: Int)

    private class Entry(val key: String, val pack: String, val file: File, val bytes: Long, var lastUsed: Long) {
        var borrows = 0
        var doomed = false
    }

    /** One preparation per key: waiters learn its failure (null: stored or cancelled, look again). */
    private class Claim(val done: CompletableDeferred<Throwable?>, val mine: Boolean)

    private val lock = Any()
    private val entries = HashMap<String, Entry>()
    private val doomed = HashSet<Entry>()
    private val preparing = HashMap<String, CompletableDeferred<Throwable?>>()
    private var usedBytes = 0L
    private var reservedBytes = 0L
    private var generation = 0L
    private val loadLock = Mutex()
    @Volatile private var loaded = false
    @Volatile private var usable = false
    private val maxEntryBytes = maxBytes / 8

    /** Test hook: runs on the IO dispatcher right after a file is published and loaned. */
    @Volatile internal var afterPublish: (() -> Unit)? = null

    /** Cleans up what an earlier process left (temporary and ephemeral files) and indexes the rest. */
    suspend fun warmUp() = ensureLoaded()

    /**
     * Get or prepare: the stored audio of [identity], or a new one written by [produce] to the
     * file it is given (which exists and is empty). [produce] must synthesise exactly
     * [identity]'s text, speaker and speed, and return only once the file is complete and its
     * descriptor closed; an exception from it propagates unchanged (no second attempt, so a dead
     * speech service is not waited for twice). Not admitted, cache off or no room: same as
     * [ephemeral]. Cancellation leaves nothing behind and closes any loan.
     */
    suspend fun obtain(identity: NarrationAudioIdentity, produce: suspend (File) -> Unit): NarrationAudio {
        ensureLoaded()
        if (!enabled || !usable || !isAdmitted(identity)) return ephemeral(produce)
        while (true) {
            currentCoroutineContext().ensureActive()
            reuse(identity)?.let { return it }
            val claim = synchronized(lock) {
                preparing[identity.key]?.let { Claim(it, mine = false) }
                    ?: CompletableDeferred<Throwable?>().also { preparing[identity.key] = it }.let { Claim(it, mine = true) }
            }
            if (!claim.mine) {
                // The producer failed (dead speech service, timeout, corrupt twice): the same
                // failure reaches this caller at once, which keeps its Android fallback, instead
                // of producing again against a service that just failed. Cancelled or stored:
                // look again (reuse, or produce for this caller).
                claim.done.await()?.let { throw it }
                continue
            }
            var failure: Throwable? = null
            try {
                NarrationTrace.count(NarrationTrace.Count.CACHE_MISSES)
                return prepare(identity, produce)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Throwable) {
                failure = error
                throw error
            } finally {
                synchronized(lock) { if (preparing[identity.key] === claim.done) preparing.remove(identity.key) }
                claim.done.complete(failure)
            }
        }
    }

    /**
     * For text that is not admitted (or with no identity): [produce] writes to a fresh file that
     * is deleted when the loan closes, and at the latest at the next start. The same validation
     * applies (a corrupt result is produced once more). Never counted as a cache miss.
     */
    suspend fun ephemeral(produce: suspend (File) -> Unit): NarrationAudio {
        ensureLoaded()
        for (attempt in 1..2) {
            val file = File(root, "$EPHEMERAL_PREFIX${nonce()}.wav")
            var handedOver = false
            try {
                withContext(io) { createEmpty(file) }
                produce(file)
                val valid = withContext(io) { inspectWav(file, 0, MIN_DATA_BYTES, Long.MAX_VALUE) }
                if (!valid) continue
                handedOver = true
                return NarrationAudio(file, NarrationAudio.Origin.EPHEMERAL) { dispose { file.delete() } }
            } finally {
                if (!handedOver) withContext(NonCancellable + io) { file.delete() }
            }
        }
        throw NarrationAudioException("Generated audio failed validation twice")
    }

    /**
     * After installing, removing, repairing or reinstalling a voice pack: preparations already
     * running will not publish. Cheap, non-suspending, safe under `PiperNarrator.remove`.
     */
    fun invalidate() {
        synchronized(lock) { generation++ }
        PiperSynthesisProfile.forget()
    }

    /** A removed pack: invalidates and deletes its stored audio (files on loan go when released). */
    suspend fun forget(pack: PiperVoicePack) {
        val tag = pack.name.lowercase()
        invalidate()
        ensureLoaded()
        withContext(io) {
            synchronized(lock) { entries.values.filter { it.pack == tag }.forEach(::retireLocked) }
        }
    }

    /** For Settings: how much generated audio there is. Never counts voice packs or other files. */
    suspend fun usage(): Usage {
        ensureLoaded()
        return synchronized(lock) {
            Usage(
                usedBytes, entries.size,
                entries.values.count { it.borrows > 0 } + doomed.size,
                doomed.sumOf { it.bytes }
            )
        }
    }

    /**
     * «Delete generated audio»: removes every stored file now, except those on loan (being played),
     * which leave the index at once and are deleted as soon as their loan is closed. Preparations in
     * progress do not publish. Voice packs, progress, settings and other files are never touched.
     */
    suspend fun clear(): Cleared {
        ensureLoaded()
        return withContext(io) {
            synchronized(lock) {
                generation++
                var deleted = 0L
                var deferred = 0
                entries.values.toList().forEach {
                    if (it.borrows == 0) deleted += it.bytes else deferred++
                    retireLocked(it)
                }
                Cleared(deleted, deferred)
            }
        }
    }

    /**
     * True when [identity] would be served from storage right now (admitted, cache on, an entry
     * indexed). A hint only, for deciding whether to warm the speech model: [obtain] still validates.
     */
    fun has(identity: NarrationAudioIdentity): Boolean =
        loaded && usable && enabled && synchronized(lock) { entries.containsKey(identity.key) } && isAdmitted(identity)

    /** Bytes reserved by preparations in progress (tests). */
    internal fun reservedBytes(): Long = synchronized(lock) { reservedBytes }

    // ---- internals ----------------------------------------------------------

    private fun isAdmitted(identity: NarrationAudioIdentity): Boolean =
        runCatching { admittedText(identity.formula, identity.role, identity.language) }.getOrNull() == identity.text

    private suspend fun ensureLoaded() {
        if (loaded) return
        loadLock.withLock {
            if (loaded) return
            withContext(io) {
                scan()
                // Derive the catalogue here, off the caller's thread (it reads the guides once per language).
                AppLanguage.entries.forEach { language ->
                    runCatching { admittedText(NarrationFormula.HAIL_MARY, NarrationRole.LEADER, language) }
                }
            }
            loaded = true
        }
    }

    /** Own directory only: anything that is not a stored entry is a leftover of this cache. */
    private fun scan() {
        usable = root.isDirectory || root.mkdirs()
        if (!usable) return
        val found = HashMap<String, Entry>()
        // Files cleared while on loan by a process that did not live to release them.
        root.listFiles()?.filter { it.isFile && it.name.endsWith(DELETION_SUFFIX) }?.forEach { marker ->
            File(root, marker.name.removeSuffix(DELETION_SUFFIX)).delete()
            marker.delete()
        }
        root.listFiles()?.forEach { file ->
            if (!file.isFile) return@forEach
            val match = ENTRY_NAME.matchEntire(file.name)
            val bytes = file.length()
            if (match == null || bytes < HEADER_BYTES + MIN_DATA_BYTES) {
                file.delete()
                return@forEach
            }
            val entry = Entry(match.groupValues[2], match.groupValues[1], file, bytes, file.lastModified())
            val previous = found[entry.key]
            if (previous == null || previous.lastUsed < entry.lastUsed) {
                previous?.file?.delete()
                found[entry.key] = entry
            } else {
                file.delete()
            }
        }
        synchronized(lock) {
            entries.clear()
            entries.putAll(found)
            usedBytes = found.values.sumOf { it.bytes }
            evictLocked(maxBytes)
        }
    }

    /** A loan on the stored file of [identity] if it is valid; a corrupt one is discarded. */
    private suspend fun reuse(identity: NarrationAudioIdentity): NarrationAudio? {
        val traced = NarrationTrace.begin(NarrationTrace.Span.CACHE)
        try {
            return reuseTraced(identity)
        } finally {
            traced.end()
        }
    }

    private suspend fun reuseTraced(identity: NarrationAudioIdentity): NarrationAudio? {
        val lease = borrow(identity.key) ?: return null
        val now = clock()
        val valid = try {
            withContext(io) {
                inspectWav(lease.file, identity.profile.sampleRate, MIN_DATA_BYTES, maxDataBytes(identity)).also { ok ->
                    if (ok) lease.file.setLastModified(now)
                }
            }
        } catch (error: Throwable) {
            lease.close()
            throw error
        }
        if (valid) {
            NarrationTrace.count(NarrationTrace.Count.CACHE_HITS)
            return lease
        }
        lease.close()
        withContext(NonCancellable + io) {
            synchronized(lock) { entries[identity.key]?.takeIf { it.file == lease.file }?.let(::retireLocked) }
        }
        return null
    }

    private fun borrow(key: String): NarrationAudio? {
        synchronized(lock) {
            val entry = entries[key] ?: return null
            entry.borrows++
            entry.lastUsed = clock()
            return NarrationAudio(entry.file, NarrationAudio.Origin.REUSED) { release(entry) }
        }
    }

    /** A loan closed, often on the main thread: the bookkeeping is immediate, a deletion goes to [dispose]. */
    private fun release(entry: Entry) {
        val delete = synchronized(lock) {
            entry.borrows--
            (entry.doomed && entry.borrows == 0).also { if (it) doomed.remove(entry) }
        }
        // The marker goes last, so a process killed in between still deletes the file at the next start.
        if (delete) dispose {
            entry.file.delete()
            deletionMarker(entry.file).delete()
        }
    }

    /** Left beside a file on loan that must go, so a process killed meanwhile still deletes it at the next start. */
    private fun deletionMarker(file: File) = File(root, file.name + DELETION_SUFFIX)

    /** Removes [entry] from the index; deletes its file now, or when its last loan closes. */
    private fun retireLocked(entry: Entry) {
        if (entries[entry.key] === entry) {
            entries.remove(entry.key)
            usedBytes -= entry.bytes
        }
        if (entry.borrows == 0) entry.file.delete()
        else if (!entry.doomed) {
            entry.doomed = true
            doomed += entry
            runCatching { deletionMarker(entry.file).createNewFile() }
        }
    }

    /** Least recently used first, never a file on loan, until stored + reserved fit in [limit]. */
    private fun evictLocked(limit: Long): Boolean {
        if (usedBytes + reservedBytes <= limit) return true
        val candidates = entries.values.filter { it.borrows == 0 }.sortedBy { it.lastUsed }
        for (entry in candidates) {
            if (usedBytes + reservedBytes <= limit) break
            retireLocked(entry)
        }
        return usedBytes + reservedBytes <= limit
    }

    /** The generation to publish under, or null to skip the cache (no room or no free space). */
    private fun reserve(bytes: Long): Long? {
        synchronized(lock) {
            if (!enabled || bytes > maxEntryBytes) return null
            val free = runCatching { usableSpace(root) }.getOrDefault(0L)
            if (free - reservedBytes - bytes < MIN_FREE_BYTES) return null
            if (!evictLocked(maxBytes - bytes)) return null
            reservedBytes += bytes
            return generation
        }
    }

    private suspend fun prepare(identity: NarrationAudioIdentity, produce: suspend (File) -> Unit): NarrationAudio {
        val reservation = estimate(identity)
        // Captured, so a cancellation right after the reservation still gives it back.
        var reserved: Long? = null
        try {
            withContext(io) { reserved = reserve(reservation) }
        } catch (error: Throwable) {
            if (reserved != null) synchronized(lock) { reservedBytes -= reservation }
            throw error
        }
        val generationAtStart = reserved ?: return ephemeral(produce)
        try {
            for (attempt in 1..2) {
                val temporary = File(root, "${identity.packTag}-${identity.key}-${nonce()}.tmp")
                var handedOver = false
                try {
                    withContext(io) { createEmpty(temporary) }
                    produce(temporary)
                    val valid = withContext(io) {
                        inspectWav(temporary, identity.profile.sampleRate, MIN_DATA_BYTES, maxDataBytes(identity))
                    }
                    if (!valid) continue
                    handedOver = true
                    return publish(identity, temporary, generationAtStart, reservation)
                } finally {
                    if (!handedOver) withContext(NonCancellable + io) { temporary.delete() }
                }
            }
            throw NarrationAudioException("Generated audio failed validation twice")
        } finally {
            synchronized(lock) { reservedBytes -= reservation }
        }
    }

    /**
     * Atomic rename into place and a loan on it, or an ephemeral loan on the temporary file when
     * the generation moved, the cache was turned off or there is no room. If the caller is
     * cancelled after this ran, the loan is closed and the file stays (or is deleted if ephemeral).
     */
    private suspend fun publish(identity: NarrationAudioIdentity, temporary: File, generationAtStart: Long, reserved: Long): NarrationAudio {
        var lease: NarrationAudio? = null
        try {
            withContext(io) {
                // The producer closed its descriptor; make the bytes durable before the rename makes
                // them visible, so a power loss never leaves a stored file with a torn body.
                val synced = runCatching { FileOutputStream(temporary, true).use { it.fd.sync() } }.isSuccess
                lease = NarrationTrace.span(NarrationTrace.Span.CACHE) { publishLocked(identity, temporary, generationAtStart, reserved, synced) }
                afterPublish?.invoke()
            }
        } catch (error: Throwable) {
            lease?.close() ?: temporary.delete()
            throw error
        }
        return checkNotNull(lease)
    }

    private fun publishLocked(identity: NarrationAudioIdentity, temporary: File, generationAtStart: Long, reserved: Long, synced: Boolean): NarrationAudio {
        val ephemeralLoan = NarrationAudio(temporary, NarrationAudio.Origin.EPHEMERAL) { dispose { temporary.delete() } }
        synchronized(lock) {
            val bytes = temporary.length()
            if (!synced || generationAtStart != generation || !enabled || bytes > maxEntryBytes) return ephemeralLoan
            // The own reservation is still counted in reservedBytes: replace it by the real size.
            if (!evictLocked(maxBytes - bytes + reserved)) return ephemeralLoan
            val file = File(root, "${identity.packTag}-${identity.key}-${nonce()}.wav")
            if (!temporary.renameTo(file)) return ephemeralLoan
            entries[identity.key]?.let(::retireLocked)
            val entry = Entry(identity.key, identity.packTag, file, bytes, clock())
            entry.borrows = 1
            entries[identity.key] = entry
            usedBytes += bytes
            file.setLastModified(entry.lastUsed)
            return NarrationAudio(file, NarrationAudio.Origin.STORED) { release(entry) }
        }
    }

    private fun createEmpty(file: File) {
        if (!root.isDirectory && !root.mkdirs()) throw IOException("No audio directory")
        if (!file.createNewFile()) throw IOException("Audio file exists")
    }

    companion object {
        const val DIRECTORY = "narration-audio-v1"
        const val DEFAULT_MAX_BYTES = 50L * 1024 * 1024
        /** Below this free space on the volume the cache is skipped. */
        const val MIN_FREE_BYTES = 32L * 1024 * 1024
        internal const val HEADER_BYTES = 44
        /** 50 ms of 8 kHz audio: anything shorter is not a spoken half. */
        internal const val MIN_DATA_BYTES = 800L
        internal const val EPHEMERAL_PREFIX = "eph-"
        private const val DELETION_SUFFIX = ".del"
        private val ENTRY_NAME = Regex("([a-z0-9_]{1,32})-([0-9a-f]{64})-([0-9a-f]{16})\\.wav")

        @Volatile private var instance: NarrationAudioCache? = null

        /** The one cache of the app process. Starts the cleanup of leftovers on IO. */
        fun get(context: Context): NarrationAudioCache = instance ?: synchronized(this) {
            instance ?: NarrationAudioCache(
                File(context.applicationContext.cacheDir, DIRECTORY), NarrationFormulaCatalog::text
            ).also { cache ->
                instance = cache
                CoroutineScope(SupervisorJob() + Dispatchers.IO).launch { runCatching { cache.warmUp() } }
            }
        }

        private fun nonce(): String = UUID.randomUUID().toString().replace("-", "").take(16)

        /** Reservation for one half: about 80 ms per character at the given speed, plus a second. */
        internal fun estimateBytes(identity: NarrationAudioIdentity): Long {
            val seconds = 1.0 + identity.text.length * 0.08 / identity.speed
            return (identity.profile.sampleRate * 2.0 * seconds).toLong() + HEADER_BYTES
        }

        /** A generous ceiling (400 ms per character plus 10 s) that only catches runaway output. */
        internal fun maxDataBytes(identity: NarrationAudioIdentity): Long {
            val seconds = 10.0 + identity.text.length * 0.4 / identity.speed
            return (identity.profile.sampleRate * 2.0 * seconds).toLong()
        }

        /**
         * True when [file] is exactly the mono PCM16 WAV that [writeSpeechWave] writes: RIFF/WAVE,
         * a 16-byte fmt chunk, the expected sample rate (any 8-96 kHz when [expectedRate] is 0),
         * consistent byte rate and block, and a data chunk whose size is the rest of the file.
         */
        internal fun inspectWav(file: File, expectedRate: Int, minData: Long, maxData: Long): Boolean = runCatching {
            val length = file.length()
            if (length < HEADER_BYTES + minData) return@runCatching false
            val header = ByteArray(HEADER_BYTES)
            RandomAccessFile(file, "r").use { it.readFully(header) }
            val b = ByteBuffer.wrap(header).order(ByteOrder.LITTLE_ENDIAN)
            fun tag(at: Int, value: String) = String(header, at, 4, Charsets.US_ASCII) == value
            val rate = b.getInt(24)
            val data = b.getInt(40).toLong() and 0xffffffffL
            tag(0, "RIFF") && tag(8, "WAVE") && tag(12, "fmt ") && tag(36, "data") &&
                (b.getInt(4).toLong() and 0xffffffffL) == 36 + data &&
                b.getInt(16) == 16 && b.getShort(20).toInt() == 1 && b.getShort(22).toInt() == 1 &&
                rate in 8_000..96_000 && (expectedRate <= 0 || rate == expectedRate) &&
                b.getInt(28) == rate * 2 && b.getShort(32).toInt() == 2 && b.getShort(34).toInt() == 16 &&
                data == length - HEADER_BYTES && data % 2 == 0L && data in minData..maxData
        }.getOrDefault(false)
    }
}
