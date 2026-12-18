package com.example

import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.ui.design.UiPerf
import com.example.ui.design.rememberAssetBitmap
import com.example.ui.design.resetAssetImageCachesForTest
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * F2C, point 3. Two components that ask at the same moment for the same bundled image at the same width
 * (a list whose rows share a fallback painting, or the Rosary's prepared painting reached while it is still
 * decoding) decoded it twice. With shared decodes the second waits for the first, and a component that
 * leaves during the decode does not stop the other from getting its picture. Counts only.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34])
class AssetDecodeSharingTest {
    @get:Rule val compose = createComposeRule()
    private val decodes = ConcurrentHashMap<String, AtomicInteger>()
    private val first = AtomicReference<ImageBitmap?>()
    private val second = AtomicReference<ImageBitmap?>()
    private var firstShown by mutableStateOf(true)

    @Before fun start() {
        resetAssetImageCachesForTest()
        UiPerf.resetCounters()
    }

    @After fun close() {
        UiPerf.onDecode = null
        UiPerf.shareDecodes = true
    }

    @Composable private fun Consumer(into: AtomicReference<ImageBitmap?>) {
        val image = rememberAssetBitmap(Path, maxWidthPx = 120)
        SideEffect { into.set(image) }
    }

    private fun render() {
        compose.setContent {
            Row {
                if (firstShown) Consumer(first)
                Consumer(second)
            }
        }
    }

    /** Each decode waits up to 1.5 s for a second decode of the same image to start, so overlap is certain. */
    private fun countDecodesWaitingForOverlap() {
        val both = CountDownLatch(2)
        UiPerf.onDecode = { key ->
            decodes.getOrPut(key) { AtomicInteger() }.incrementAndGet()
            both.countDown()
            both.await(1_500, TimeUnit.MILLISECONDS)
        }
    }

    private fun decodesOfPath() = decodes["$Path@120"]?.get() ?: 0

    @Test fun simultaneousRequestsDecodedTwiceWithoutSharing() {
        UiPerf.shareDecodes = false
        countDecodesWaitingForOverlap()
        render()
        compose.waitUntil(10_000) { first.get() != null && second.get() != null }
        println("F2C-MEDIDA decodificaciones-simultaneas sin-compartir=${decodesOfPath()}")
        assertEquals(2, decodesOfPath())
    }

    @Test fun simultaneousRequestsShareOneDecode() {
        countDecodesWaitingForOverlap()
        render()
        compose.waitUntil(10_000) { first.get() != null && second.get() != null }
        println("F2C-MEDIDA decodificaciones-simultaneas compartidas=${decodesOfPath()}")
        assertEquals(1, decodesOfPath())
        assertSame(first.get(), second.get())
    }

    @Test fun aRequestThatLeavesDoesNotStopTheOther() {
        val started = CountDownLatch(1)
        val release = CountDownLatch(1)
        UiPerf.onDecode = { key ->
            decodes.getOrPut(key) { AtomicInteger() }.incrementAndGet()
            started.countDown()
            release.await(5, TimeUnit.SECONDS)
        }
        render()
        assertTrue("a decode started", started.await(5, TimeUnit.SECONDS))
        compose.runOnIdle { firstShown = false }
        compose.waitForIdle()
        release.countDown()
        compose.waitUntil(10_000) { second.get() != null }
        assertNotNull(second.get())
        assertEquals(1, decodesOfPath())
    }

    private companion object { const val Path = "heroes/lumen/home.jpg" }
}
