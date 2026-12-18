package com.example

import android.content.Context
import android.os.Process
import androidx.compose.ui.graphics.ImageBitmap
import androidx.test.core.app.ApplicationProvider
import com.example.ui.design.UiPerf
import com.example.ui.design.assetDecodeLocksForTest
import com.example.ui.design.decodeAssetForTest
import com.example.ui.design.prefetchAssetForTest
import com.example.ui.design.resetAssetImageCachesForTest
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference
import kotlin.concurrent.thread
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Critique of phase 2 (F2C). The Rosary's quiet preparation of the next painting decodes at background
 * priority while holding the per-image lock, so a component asking for the same image waited behind a
 * deprioritized thread. Now that request raises the preparation back to its own priority, a preparation
 * skips an image that a request is already decoding, and the per-image locks do not outlive their decodes.
 * Robolectric records thread priorities without applying them: these are orderings and counts, not timings.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34])
class AssetDecodePriorityTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Before fun start() {
        resetAssetImageCachesForTest()
        UiPerf.resetCounters()
    }

    @After fun close() {
        UiPerf.onDecode = null
        UiPerf.quietDecodeYields = true
        UiPerf.shareDecodes = true
        resetAssetImageCachesForTest()
    }

    /** Holds the first decode inside BitmapFactory's call until [release]; records its thread. */
    private class FirstDecodeHeld {
        val started = CountDownLatch(1)
        val release = CountDownLatch(1)
        val tid = AtomicInteger()
        val priorityAtDecode = AtomicInteger(Int.MIN_VALUE)
        fun install() {
            UiPerf.onDecode = {
                val me = Process.myTid()
                if (tid.compareAndSet(0, me)) {
                    priorityAtDecode.set(Process.getThreadPriority(me))
                    started.countDown()
                    release.await(10, TimeUnit.SECONDS)
                }
            }
        }
    }

    private fun awaitParked(worker: Thread) {
        val until = System.currentTimeMillis() + 5_000
        while (worker.state != Thread.State.WAITING && worker.state != Thread.State.TIMED_WAITING && System.currentTimeMillis() < until) Thread.sleep(5)
        assertTrue("the request waits for the decode in flight", worker.state == Thread.State.WAITING || worker.state == Thread.State.TIMED_WAITING)
    }

    /** Returns the preparation thread's priority while the request was waiting for it. */
    private fun priorityWhileARequestWaits(): Int {
        val held = FirstDecodeHeld().also { it.install() }
        val preparation = thread(name = "quiet-preparation") { prefetchAssetForTest(context, Path, 120) }
        assertTrue("the preparation started decoding", held.started.await(5, TimeUnit.SECONDS))
        assertEquals("it decodes at background priority", Process.THREAD_PRIORITY_BACKGROUND, held.priorityAtDecode.get())
        val shown = AtomicReference<ImageBitmap?>()
        val request = thread(name = "request") { shown.set(decodeAssetForTest(context, Path, 120)) }
        awaitParked(request)
        val during = Process.getThreadPriority(held.tid.get())
        held.release.countDown()
        preparation.join(10_000)
        request.join(10_000)
        assertNotNull("the request gets the prepared picture", shown.get())
        assertEquals("one decode in all", 1, UiPerf.assetDecodes.get())
        assertEquals(1, UiPerf.prefetchDecodes.get())
        assertEquals("the preparation thread is back to its own priority", Process.THREAD_PRIORITY_DEFAULT, Process.getThreadPriority(held.tid.get()))
        return during
    }

    @Test fun beforeARequestWaitedBehindABackgroundThread() {
        UiPerf.quietDecodeYields = false
        val during = priorityWhileARequestWaits()
        println("CRITICA-F2C prioridad-durante-la-espera antes=$during")
        assertEquals(Process.THREAD_PRIORITY_BACKGROUND, during)
    }

    @Test fun aRequestRaisesTheQuietPreparationItWaitsFor() {
        val during = priorityWhileARequestWaits()
        println("CRITICA-F2C prioridad-durante-la-espera despues=$during")
        assertEquals(Process.THREAD_PRIORITY_DEFAULT, during)
    }

    @Test fun aQuietPreparationSkipsAnImageARequestIsDecoding() {
        val held = FirstDecodeHeld().also { it.install() }
        val shown = AtomicReference<ImageBitmap?>()
        val request = thread(name = "request") { shown.set(decodeAssetForTest(context, Path, 120)) }
        assertTrue(held.started.await(5, TimeUnit.SECONDS))
        val begun = System.nanoTime()
        prefetchAssetForTest(context, Path, 120) // returns at once instead of waiting for the lock
        val waitedMs = (System.nanoTime() - begun) / 1_000_000
        assertTrue("the preparation did not wait for the request's decode ($waitedMs ms)", held.release.count == 1L)
        held.release.countDown()
        request.join(10_000)
        assertNotNull(shown.get())
        assertEquals(1, UiPerf.assetDecodes.get())
        assertEquals("nothing decoded by the preparation", 0, UiPerf.prefetchDecodes.get())
    }

    @Test fun decodeLocksLastOnlyWhileARequestUsesThem() {
        assertEquals(0, assetDecodeLocksForTest())
        listOf(100, 110, 130).forEach { decodeAssetForTest(context, Path, it) }
        prefetchAssetForTest(context, Path, 140)
        assertEquals("nothing left behind after four decodes", 0, assetDecodeLocksForTest())

        val held = FirstDecodeHeld().also { it.install() }
        val request = thread(name = "request") { decodeAssetForTest(context, Path, 150) }
        assertTrue(held.started.await(5, TimeUnit.SECONDS))
        assertEquals("one lock while its decode runs", 1, assetDecodeLocksForTest())
        held.release.countDown()
        request.join(10_000)
        assertEquals(0, assetDecodeLocksForTest())

        // Switched off: the locks stay for the life of the process, as before.
        UiPerf.onDecode = null
        UiPerf.quietDecodeYields = false
        decodeAssetForTest(context, Path, 160)
        decodeAssetForTest(context, Path, 170)
        assertEquals(2, assetDecodeLocksForTest())
    }

    private companion object { const val Path = "heroes/lumen/home.jpg" }
}
