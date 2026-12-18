package com.example

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.ui.design.UiPerf
import com.example.ui.design.rememberAssetBitmap
import com.example.ui.design.resetAssetImageCachesForTest
import java.util.Collections
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * F2C. A component that keeps its place and asks for another image (the Rosary's painting when a decade
 * begins) kept the previous request's state for one frame and drew nothing, even when the new image was
 * already decoded. With the switch, that frame draws the new image from the cache. The previous image is
 * never drawn for the new request. Counts compositions; no timing is asserted.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34])
class AssetImageFirstFrameTest {
    @get:Rule val compose = createComposeRule()
    /** Each composition of the component under test: the path it asked for and the image's identity, or 0 for none. */
    private val frames = Collections.synchronizedList(mutableListOf<Pair<String, Int>>())
    private var path by mutableStateOf(First)
    private var warmSecond by mutableStateOf(true)
    private var firstIdentity = 0

    @Before fun start() = resetAssetImageCachesForTest()
    @After fun close() { UiPerf.cachedOnRequestChange = true }

    private fun frames() = synchronized(frames) { frames.toList() }

    /** Shows [First], decodes [Second] in another component, then asks the first component for [Second]. */
    private fun changeToCachedImage(): List<Pair<String, Int>> {
        compose.setContent {
            Row {
                val requested = path
                val image = rememberAssetBitmap(requested, maxWidthPx = 120)
                SideEffect { frames += requested to (image?.let { System.identityHashCode(it) } ?: 0) }
                if (warmSecond) {
                    val other = rememberAssetBitmap(Second, maxWidthPx = 120)
                    SideEffect { if (other != null) warmSecond = false }
                }
                Box {}
            }
        }
        compose.waitUntil(10_000) { !warmSecond && frames().lastOrNull()?.let { it.first == First && it.second != 0 } == true }
        firstIdentity = frames().last().second
        val mark = frames().size
        compose.runOnIdle { path = Second }
        compose.waitUntil(10_000) { frames().lastOrNull()?.let { it.first == Second && it.second != 0 } == true }
        return frames().drop(mark)
    }

    @Test fun withoutTheSwitchACachedImageStillMissesItsFirstFrame() {
        UiPerf.cachedOnRequestChange = false
        val after = changeToCachedImage()
        assertTrue("the first frame of the new request draws nothing: $after", after.first() == (Second to 0))
    }

    @Test fun aCachedImageIsDrawnFromTheFirstFrameAndNeverThePreviousOne() {
        val after = changeToCachedImage()
        assertEquals("no frame of the new request without its image: $after", 0, after.count { it.first == Second && it.second == 0 })
        assertTrue("no frame of the new request shows the previous image: $after", after.none { it.second == firstIdentity })
    }

    private companion object {
        const val First = "heroes/lumen/home.jpg"
        const val Second = "heroes/lumen/bible.jpg"
    }
}
