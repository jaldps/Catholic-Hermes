package com.example

import com.example.CacheFixtures.filesIn
import com.example.CacheFixtures.identity
import com.example.data.audio.NarrationAudio
import com.example.data.audio.NarrationAudioCache
import com.example.data.audio.NarrationAudioException
import com.example.data.audio.NarrationFormula
import com.example.data.audio.NarrationRole
import com.example.data.audio.PiperSpeaker
import com.example.data.audio.PiperVoicePack
import com.example.data.diagnostics.NarrationTrace
import com.example.data.models.AppLanguage
import com.example.ui.screens.NarrationFormulaCatalog
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.util.Collections
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import kotlin.random.Random

/**
 * The generated-audio cache on its own (performance plan, F1B): a temporary directory, a
 * virtual clock and fictitious producers. No engine, no Android. Pure JVM.
 */
class NarrationAudioCacheTest {
    @get:Rule val folder = TemporaryFolder()
    private var now = 1_700_000_000_000L
    private val clock = { now }
    private val root get() = File(folder.root, "narration-audio-v1")
    private val plenty = 8L * 1024 * 1024 * 1024

    private fun cache(
        maxBytes: Long = NarrationAudioCache.DEFAULT_MAX_BYTES,
        free: Long = plenty,
        estimate: ((com.example.data.audio.NarrationAudioIdentity) -> Long)? = null
    ) = if (estimate == null) {
        NarrationAudioCache(root, NarrationFormulaCatalog::text, clock = clock, maxBytes = maxBytes, usableSpace = { free }, disposer = direct)
    } else {
        NarrationAudioCache(root, NarrationFormulaCatalog::text, clock = clock, maxBytes = maxBytes, usableSpace = { free }, estimate = estimate, disposer = direct)
    }

    /** Deletes at once, so a test sees the file gone right after closing its loan (the app deletes on IO). */
    private val direct: (() -> Unit) -> Unit = { it() }

    private fun tick() { now += 1_000 }

    @Before fun reset() = NarrationTrace.reset()

    @Test fun storesOnceThenReusesTheSameFile() = runBlocking<Unit> {
        val cache = cache()
        val producer = CacheFixtures.Producer()
        val id = identity()
        val first = cache.obtain(id, producer.produce)
        assertEquals(NarrationAudio.Origin.STORED, first.origin)
        assertTrue(first.file.isFile)
        val bytes = first.file.readBytes()
        first.close()
        tick()
        val second = cache.obtain(id, producer.produce)
        assertEquals(NarrationAudio.Origin.REUSED, second.origin)
        assertEquals(first.file, second.file)
        assertArrayEquals(bytes, second.file.readBytes())
        second.close()
        assertEquals(1, producer.calls.get())
        assertEquals(1L, NarrationTrace.value(NarrationTrace.Count.CACHE_MISSES))
        assertEquals(1L, NarrationTrace.value(NarrationTrace.Count.CACHE_HITS))
        assertTrue(NarrationTrace.calls(NarrationTrace.Span.CACHE) >= 2)
        assertEquals(listOf(first.file.name), filesIn(root))
        assertEquals(NarrationAudioCache.Usage(bytes.size.toLong(), 1, 0, 0), cache.usage())
    }

    @Test fun onlyOnePreparationPerKeyForConcurrentRequests() = runBlocking<Unit>(Dispatchers.Default) {
        val cache = cache()
        val calls = AtomicInteger()
        val slow: suspend (File) -> Unit = { file ->
            calls.incrementAndGet()
            delay(200)
            CacheFixtures.writeWav(file)
        }
        val id = identity()
        val loans = (1..8).map { async(Dispatchers.IO) { cache.obtain(id, slow) } }.awaitAll()
        assertEquals(1, calls.get())
        assertEquals(1, loans.count { it.origin == NarrationAudio.Origin.STORED })
        assertEquals(7, loans.count { it.origin == NarrationAudio.Origin.REUSED })
        assertEquals(1, loans.map { it.file }.toSet().size)
        assertEquals(1, cache.usage().filesInUse)
        loans.forEach { it.close() }
        assertEquals(0, cache.usage().filesInUse)
    }

    @Test fun waitersShareTheProducersFailureAndNeverProduceAgain() = runBlocking<Unit>(Dispatchers.Default) {
        val cache = cache()
        val calls = AtomicInteger()
        val dying: suspend (File) -> Unit = { file ->
            calls.incrementAndGet()
            delay(200)
            file.writeBytes(ByteArray(3_000))
            error("Piper service unavailable")
        }
        val id = identity()
        val results = (1..5).map { async(Dispatchers.IO) { runCatching { cache.obtain(id, dying) } } }.awaitAll()
        // One synthesis against the dead service, and every caller learns its failure at once
        // (each keeps its Android fallback); nobody waits for a second attempt.
        assertEquals(1, calls.get())
        assertTrue(results.all { it.exceptionOrNull()?.message == "Piper service unavailable" })
        assertEquals(emptyList<String>(), filesIn(root))
        assertEquals(0L, cache.reservedBytes())
        // A cancelled producer is not a failure: whoever waited produces for itself.
        val started = CompletableDeferred<Unit>()
        val first = launch(Dispatchers.IO) { cache.obtain(id) { started.complete(Unit); awaitCancellation() } }
        started.await()
        val waiter = async(Dispatchers.IO) { cache.obtain(id, CacheFixtures.Producer().produce) }
        delay(50)
        first.cancel()
        waiter.await().use { assertEquals(NarrationAudio.Origin.STORED, it.origin) }
    }

    @Test fun byDefaultALoanClosedOnTheCallersThreadIsDeletedOnIo() = runBlocking<Unit> {
        val cache = NarrationAudioCache(root, NarrationFormulaCatalog::text, clock = clock, usableSpace = { plenty })
        val loan = cache.ephemeral(CacheFixtures.Producer().produce)
        loan.close()
        var waited = 0
        while (loan.file.exists() && waited < 5_000) { delay(10); waited += 10 }
        assertFalse(loan.file.exists())
        // A cleared file on loan: its deletion also leaves the closing thread.
        val stored = cache.obtain(identity(), CacheFixtures.Producer().produce)
        assertEquals(1, cache.clear().deferredFiles)
        stored.close()
        waited = 0
        while (stored.file.exists() && waited < 5_000) { delay(10); waited += 10 }
        assertFalse(stored.file.exists())
        assertEquals(emptyList<String>(), filesIn(root))
    }

    @Test fun differentSettingsAreDifferentFiles() = runBlocking<Unit> {
        val cache = cache()
        val producer = CacheFixtures.Producer()
        listOf(
            identity(),
            identity(role = NarrationRole.RESPONSE, speaker = CacheFixtures.sharvardFemale),
            identity(speed = 1.25f),
            identity(speaker = CacheFixtures.sharvardFemale)
        ).forEach { cache.obtain(it, producer.produce).close() }
        assertEquals(4, producer.calls.get())
        assertEquals(4, cache.usage().storedFiles)
    }

    @Test fun privateOrEditedTextNeverCreatesAPersistentFile() = runBlocking<Unit> {
        val cache = cache()
        val producer = CacheFixtures.Producer()
        val ave = NarrationFormulaCatalog.halves(NarrationFormula.HAIL_MARY, AppLanguage.ES)!!
        val fictitious = listOf(
            identity(text = ave.leader + " Por Juan Pérez, enfermo."),           // composition with a name
            identity(text = "Señor, te pido por mi intención: aprobar el examen."), // an intention under a formula id
            identity(text = ave.leader.replace("gracia", "gracia,")),             // edited text
            identity(role = NarrationRole.RESPONSE, text = ave.leader)            // right text, wrong half
        )
        fictitious.forEach { id ->
            val loan = cache.obtain(id, producer.produce)
            assertEquals(NarrationAudio.Origin.EPHEMERAL, loan.origin)
            assertTrue(loan.file.isFile)
            assertTrue(loan.file.name.startsWith(NarrationAudioCache.EPHEMERAL_PREFIX))
            loan.close()
            assertFalse(loan.file.exists())
        }
        val reading = cache.ephemeral(producer.produce)
        assertEquals(NarrationAudio.Origin.EPHEMERAL, reading.origin)
        reading.close()
        assertEquals(emptyList<String>(), filesIn(root))
        assertEquals(0, cache.usage().storedFiles)
        assertEquals(5, producer.calls.get())
        assertEquals(0L, NarrationTrace.value(NarrationTrace.Count.CACHE_MISSES))
        // Nothing of the text anywhere on disk, not even in a name.
        folder.root.walkTopDown().filter { it.isFile }.forEach { f ->
            assertFalse(String(f.readBytes(), Charsets.ISO_8859_1).contains("Juan"))
            assertFalse(f.name.contains("Juan"))
        }
    }

    @Test fun turnedOffEverythingIsEphemeral() = runBlocking<Unit> {
        val cache = cache()
        cache.enabled = false
        val loan = cache.obtain(identity(), CacheFixtures.Producer().produce)
        assertEquals(NarrationAudio.Origin.EPHEMERAL, loan.origin)
        loan.close()
        assertEquals(emptyList<String>(), filesIn(root))
    }

    @Test fun aTruncatedWavIsProducedOnceMoreAndNeverServed() = runBlocking<Unit> {
        val cache = cache()
        var calls = 0
        val truncatedFirst: suspend (File) -> Unit = { file ->
            calls++
            CacheFixtures.writeWav(file)
            if (calls == 1) CacheFixtures.truncate(file)
        }
        val loan = cache.obtain(identity(), truncatedFirst)
        assertEquals(2, calls)
        assertEquals(NarrationAudio.Origin.STORED, loan.origin)
        assertTrue(NarrationAudioCache.inspectWav(loan.file, 22_050, NarrationAudioCache.MIN_DATA_BYTES, Long.MAX_VALUE))
        loan.close()

        var always = 0
        val alwaysTruncated: suspend (File) -> Unit = { file -> always++; CacheFixtures.writeWav(file); CacheFixtures.truncate(file) }
        try {
            cache.obtain(identity(formula = NarrationFormula.GLORY_BE), alwaysTruncated)
            fail("a corrupt result must not be served")
        } catch (_: NarrationAudioException) {
        }
        assertEquals(2, always)
        assertEquals(listOf(loan.file.name), filesIn(root))
        assertEquals(0L, cache.reservedBytes())
        // The same request works again once the producer is healthy.
        cache.obtain(identity(formula = NarrationFormula.GLORY_BE), CacheFixtures.Producer().produce).use {
            assertEquals(NarrationAudio.Origin.STORED, it.origin)
        }
    }

    @Test fun aCorruptStoredFileIsDiscardedAndRegenerated() = runBlocking<Unit> {
        val cache = cache()
        val producer = CacheFixtures.Producer()
        val first = cache.obtain(identity(), producer.produce).also { it.close() }
        CacheFixtures.truncate(first.file)
        val second = cache.obtain(identity(), producer.produce)
        assertEquals(NarrationAudio.Origin.STORED, second.origin)
        assertNotEquals(first.file, second.file)
        assertFalse(first.file.exists())
        assertEquals(2, producer.calls.get())
        second.close()
        assertEquals(1, cache.usage().storedFiles)
    }

    @Test fun withLittleFreeSpaceTheCacheIsSkipped() = runBlocking<Unit> {
        val cache = cache(free = 10L * 1024 * 1024)
        val producer = CacheFixtures.Producer()
        val loan = cache.obtain(identity(), producer.produce)
        assertEquals(NarrationAudio.Origin.EPHEMERAL, loan.origin)
        assertTrue(loan.file.isFile)
        loan.close()
        assertEquals(emptyList<String>(), filesIn(root))
        assertEquals(0L, cache.reservedBytes())
        assertEquals(1, producer.calls.get())
    }

    @Test fun aProducerThatDiesLeavesNothingAndTheNextRequestWorks() = runBlocking<Unit> {
        val cache = cache()
        val dying: suspend (File) -> Unit = { file ->
            file.writeBytes(ByteArray(3_000))
            error("Piper service unavailable")
        }
        try {
            cache.obtain(identity(), dying)
            fail("the producer's failure must reach the caller, which keeps the Android fallback")
        } catch (expected: IllegalStateException) {
            assertEquals("Piper service unavailable", expected.message)
        }
        assertEquals(emptyList<String>(), filesIn(root))
        assertEquals(0L, cache.reservedBytes())
        cache.obtain(identity(), CacheFixtures.Producer().produce).use { assertEquals(NarrationAudio.Origin.STORED, it.origin) }
    }

    @Test fun cancellingWhileProducingLeavesNothing() = runBlocking<Unit> {
        val cache = cache()
        val started = CompletableDeferred<Unit>()
        val job = launch(Dispatchers.IO) {
            cache.obtain(identity()) { file ->
                file.writeBytes(ByteArray(5_000))
                started.complete(Unit)
                awaitCancellation()
            }
        }
        started.await()
        job.cancel()
        job.join()
        assertEquals(emptyList<String>(), filesIn(root))
        assertEquals(0L, cache.reservedBytes())
        cache.obtain(identity(), CacheFixtures.Producer().produce).use { assertEquals(NarrationAudio.Origin.STORED, it.origin) }
    }

    @Test fun cancellingRightAtPublishingClosesTheLoan() = runBlocking<Unit> {
        val cache = cache()
        val producer = CacheFixtures.Producer()
        lateinit var job: Job
        val armed = AtomicBoolean(true)
        cache.afterPublish = { if (armed.getAndSet(false)) job.cancel() }
        job = launch(Dispatchers.IO) { cache.obtain(identity(), producer.produce).close() }
        job.join()
        assertTrue(job.isCancelled)
        // Stored, but no loan is left open: clearing deletes it at once.
        assertEquals(1, cache.usage().storedFiles)
        assertEquals(0, cache.usage().filesInUse)
        assertEquals(0L, cache.reservedBytes())
        cache.obtain(identity(), producer.produce).use { assertEquals(NarrationAudio.Origin.REUSED, it.origin) }
        assertEquals(1, producer.calls.get())
        assertEquals(0, cache.clear().deferredFiles)
        assertEquals(emptyList<String>(), filesIn(root))
    }

    @Test fun invalidationDuringPreparationDoesNotRepopulate() = runBlocking<Unit> {
        for (invalidation in listOf("invalidate", "clear", "forget")) {
            val cache = cache()
            val gate = CompletableDeferred<Unit>()
            val written = CompletableDeferred<Unit>()
            val pending = async(Dispatchers.IO) {
                cache.obtain(identity()) { file ->
                    CacheFixtures.writeWav(file)
                    written.complete(Unit)
                    gate.await()
                }
            }
            written.await()
            when (invalidation) {
                "invalidate" -> cache.invalidate()
                "clear" -> cache.clear()
                else -> cache.forget(PiperVoicePack.SHARVARD)
            }
            gate.complete(Unit)
            val late = pending.await()
            assertEquals(invalidation, NarrationAudio.Origin.EPHEMERAL, late.origin)
            late.close()
            assertEquals(invalidation, emptyList<String>(), filesIn(root))
            val producer = CacheFixtures.Producer()
            cache.obtain(identity(), producer.produce).use { assertEquals(invalidation, NarrationAudio.Origin.STORED, it.origin) }
            assertEquals(1, producer.calls.get())
            cache.clear()
        }
    }

    @Test fun forgettingAPackDeletesOnlyItsAudio() = runBlocking<Unit> {
        val cache = cache()
        val producer = CacheFixtures.Producer()
        val spanish = cache.obtain(identity(), producer.produce).also { it.close() }
        val english = cache.obtain(identity(language = AppLanguage.EN, speaker = PiperSpeaker(PiperVoicePack.LJ_SPEECH, 0)), producer.produce)
            .also { it.close() }
        cache.forget(PiperVoicePack.SHARVARD)
        assertFalse(spanish.file.exists())
        assertTrue(english.file.exists())
        assertEquals(1, cache.usage().storedFiles)
    }

    @Test fun readersKeepTheirFileWhileItIsCleared() = runBlocking<Unit>(Dispatchers.Default) {
        val cache = cache()
        val original = cache.obtain(identity(), CacheFixtures.Producer().produce).also { it.close() }
        val bytes = original.file.readBytes()
        val loans = (1..4).map { cache.obtain(identity(), CacheFixtures.Producer().produce) }
        assertTrue(loans.all { it.origin == NarrationAudio.Origin.REUSED })
        val stop = AtomicBoolean(false)
        val readers = loans.map { loan ->
            async(Dispatchers.IO) {
                var reads = 0
                while (!stop.get() || reads < 20) {
                    assertArrayEquals(bytes, loan.file.readBytes())
                    reads++
                    yield()
                }
                reads
            }
        }
        delay(50)
        val cleared = cache.clear()
        assertEquals(NarrationAudioCache.Cleared(0, 1), cleared)
        val usage = cache.usage()
        assertEquals(0, usage.storedFiles)
        assertEquals(1, usage.filesInUse)
        assertEquals(bytes.size.toLong(), usage.pendingDeletionBytes)
        // A new request does not reuse the cleared file: it gets a fresh one.
        val fresh = cache.obtain(identity(), CacheFixtures.Producer().produce)
        assertEquals(NarrationAudio.Origin.STORED, fresh.origin)
        assertNotEquals(original.file, fresh.file)
        delay(50)
        stop.set(true)
        readers.awaitAll()
        assertTrue(original.file.exists())
        loans.forEach { it.close() }
        assertFalse(original.file.exists())
        fresh.close()
        assertEquals(listOf(fresh.file.name), filesIn(root))
        assertEquals(NarrationAudioCache.Usage(bytes.size.toLong(), 1, 0, 0), cache.usage())
    }

    @Test fun concurrentRequestsLoansAndClearingStayConsistent() = runBlocking<Unit>(Dispatchers.Default) {
        val cache = cache()
        val ids = NarrationFormula.entries.flatMap { f -> NarrationRole.entries.map { r -> identity(formula = f, role = r) } }
        val errors = Collections.synchronizedList(mutableListOf<Throwable>())
        (1..6).map { worker ->
            launch(Dispatchers.IO) {
                val random = Random(worker)
                repeat(60) {
                    try {
                        if (random.nextInt(20) == 0) cache.clear()
                        else cache.obtain(ids[random.nextInt(ids.size)], CacheFixtures.Producer().produce).use { loan ->
                            assertTrue(NarrationAudioCache.inspectWav(loan.file, 22_050, NarrationAudioCache.MIN_DATA_BYTES, Long.MAX_VALUE))
                        }
                    } catch (error: Throwable) {
                        errors += error
                    }
                }
            }
        }.forEach { it.join() }
        assertEquals(emptyList<Throwable>(), errors.toList())
        val usage = cache.usage()
        assertEquals(0, usage.filesInUse)
        assertEquals(0L, cache.reservedBytes())
        val onDisk = root.listFiles()!!.toList()
        assertTrue(onDisk.all { it.name.endsWith(".wav") && !it.name.startsWith(NarrationAudioCache.EPHEMERAL_PREFIX) })
        assertEquals(usage.storedFiles, onDisk.size)
        assertEquals(usage.storedBytes, onDisk.sumOf { it.length() })
    }

    @Test fun evictsTheLeastRecentlyUsedAndSurvivesARestartWithLeftovers() = runBlocking<Unit> {
        // One second of audio is 44 144 bytes. With a 50 000-byte reservation and 400 000 bytes,
        // eight files fit; the ninth evicts the least recently used one.
        val estimate = { _: com.example.data.audio.NarrationAudioIdentity -> 50_000L }
        val speeds = (0 until 10).map { 1f + it * 0.05f }
        val ids = speeds.map { identity(speed = it) }
        var cache = cache(maxBytes = 400_000, estimate = estimate)
        val producer = CacheFixtures.Producer()
        val files = ids.take(8).map { id -> tick(); cache.obtain(id, producer.produce).also { it.close() }.file }
        assertEquals(8, cache.usage().storedFiles)
        tick()
        cache.obtain(ids[0], producer.produce).use { assertEquals(NarrationAudio.Origin.REUSED, it.origin) }
        tick()
        cache.obtain(ids[8], producer.produce).close()
        assertEquals(8, cache.usage().storedFiles)
        assertTrue("touched survives", files[0].exists())
        assertFalse("least recently used goes", files[1].exists())
        assertTrue(cache.usage().storedBytes <= 400_000)

        // Leftovers of a process that died: temporary, ephemeral, unknown, too short, cleared on loan, duplicate.
        val key = ids[2].key
        File(root, "sharvard-$key-0123456789abcdef.tmp").writeBytes(ByteArray(10))
        File(root, "${NarrationAudioCache.EPHEMERAL_PREFIX}0123456789abcdef.wav").writeBytes(ByteArray(5_000))
        File(root, "notes.txt").writeText("x")
        File(root, "sharvard-${"a".repeat(64)}-0123456789abcdef.wav").writeBytes(ByteArray(10))
        val cleared = File(root, "sharvard-${"b".repeat(64)}-0123456789abcdef.wav").also { CacheFixtures.writeWav(it) }
        File(root, cleared.name + ".del").createNewFile()
        val olderDuplicate = File(root, "sharvard-$key-fedcba9876543210.wav").also {
            CacheFixtures.writeWav(it)
            it.setLastModified(now - 1_000_000)
        }

        cache = cache(maxBytes = 400_000, estimate = estimate)
        cache.warmUp()
        assertEquals(
            (files.filterIndexed { i, _ -> i != 1 }.map { it.name } + listOf(cache.usageFileName(ids[8]))).sorted(),
            filesIn(root)
        )
        assertFalse(olderDuplicate.exists())
        // The order of use survived: the next file evicts ids[2], not ids[0].
        tick()
        cache.obtain(ids[9], producer.produce).close()
        assertFalse(files[2].exists())
        assertTrue(files[0].exists())
        // Still reusable after the restart, with no new synthesis.
        val before = producer.calls.get()
        cache.obtain(ids[0], producer.produce).use { assertEquals(NarrationAudio.Origin.REUSED, it.origin) }
        assertEquals(before, producer.calls.get())
    }

    /** The name the stored file of [id] has on disk (the test reads it back from the directory). */
    private suspend fun NarrationAudioCache.usageFileName(id: com.example.data.audio.NarrationAudioIdentity): String =
        withContext(Dispatchers.IO) { root.listFiles()!!.map { it.name }.single { it.contains(id.key) && it.endsWith(".wav") } }
}
