package com.example

import android.app.ActivityManager
import android.app.Application
import android.content.Context
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.data.audio.LiturgicalTtsManager
import com.example.data.models.AppLanguage
import com.example.data.repository.CatholicDataRepository
import com.example.ui.design.UiPerf
import com.example.ui.design.resetAssetImageCachesForTest
import com.example.ui.screens.RosaryScreen
import com.example.ui.theme.SanctaFidesTheme
import java.io.File
import java.util.Collections
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * F2C, Rosary paintings. Each composition of a bundled image reports whether its picture is drawn. The cause:
 * when a decade begins, its painting is not decoded yet, so the thumbnail is drawn empty until the decode
 * lands. The change: once the current painting is on screen, the next mystery's painting is prepared quietly,
 * and the new decade draws it from its first frame. It is not prepared under memory pressure or after the
 * guide is left. Counts only; no timing is asserted.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class RosaryArtPrefetchTest {
    @get:Rule val compose = createComposeRule()
    private var narration: LiturgicalTtsManager? = null
    private val cleanup = mutableListOf<File>()
    /** Every composition of a mystery painting: its path and whether its picture was drawn. */
    private val composed = Collections.synchronizedList(mutableListOf<Pair<String, Boolean>>())
    private var shown by mutableStateOf(true)

    @Before fun start() {
        resetAssetImageCachesForTest()
        UiPerf.resetCounters()
        UiPerf.onAssetComposed = { path, _, drawn -> if (path.startsWith("heroes/mysteries/")) composed += path to drawn }
    }

    @After fun close() {
        UiPerf.onAssetComposed = null
        UiPerf.prefetchNextArt = true
        UiPerf.prefetchQuietMillis = 1_500L
        narration?.release()
        cleanup.forEach { it.deleteRecursively() }
    }

    private fun launch() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        val repository = CatholicDataRepository(context).apply { setLanguage(AppLanguage.EN) }
        val tts = LiturgicalTtsManager(context).also { narration = it }
        tts.useInlineAudio(File(context.cacheDir, "f2c-rosary-art").also { cleanup += it })
        compose.setContent {
            SanctaFidesTheme(designLanguage = "APPLE", darkModeSetting = "LIGHT") {
                CompositionLocalProvider(LocalInspectionMode provides true) {
                    Surface { if (shown) RosaryScreen(repository, tts, AppLanguage.EN) }
                }
            }
        }
        // The first mystery's painting is decoded and drawn.
        compose.waitUntil(10_000) { snapshot().any { it.first.contains("_1_") && it.second } }
    }

    private fun snapshot(): List<Pair<String, Boolean>> = synchronized(composed) { composed.toList() }

    /** Steps forward until the second mystery's painting is composed; returns its first composition. */
    private fun advanceToSecondMystery(): Pair<String, Boolean> {
        repeat(60) {
            snapshot().firstOrNull { it.first.contains("_2_") }?.let { return it }
            compose.onNodeWithTag("next_bead_button").performClick()
            compose.waitForIdle()
        }
        error("the second mystery was not reached: ${snapshot().map { it.first }.distinct()}")
    }

    /** Lets the quiet wait and any preparation run on real time, then lets composition settle. */
    private fun idleFor(millis: Long) {
        Thread.sleep(millis)
        compose.waitForIdle()
    }

    @Test fun withoutPreparationTheNextMysteryStartsWithAnEmptyThumbnail() {
        UiPerf.prefetchNextArt = false
        launch()
        idleFor(300)
        val first = advanceToSecondMystery()
        println("F2C-MEDIDA rosario sin-preparar primera=$first preparadas=${UiPerf.prefetchDecodes.get()}")
        assertFalse("the second mystery's first frame has no picture without preparation: $first", first.second)
        assertEquals(0, UiPerf.prefetchDecodes.get())
    }

    @Test fun preparedNextMysteryIsDrawnFromItsFirstFrame() {
        UiPerf.prefetchQuietMillis = 100L
        launch()
        compose.waitUntil(10_000) { UiPerf.prefetchDecodes.get() == 1 }
        val decodesBefore = UiPerf.assetDecodes.get()
        val first = advanceToSecondMystery()
        compose.waitForIdle()
        println("F2C-MEDIDA rosario preparar primera=$first preparadas=${UiPerf.prefetchDecodes.get()} decodificaciones-al-llegar=${UiPerf.assetDecodes.get() - decodesBefore}")
        assertTrue("the second mystery's first frame shows its picture: $first", first.second)
        // Only the next different painting was prepared, never one further ahead.
        assertTrue("at most the third painting, after the second is on screen: ${UiPerf.prefetchDecodes.get()}", UiPerf.prefetchDecodes.get() <= 2)
        // The painting reached was not decoded a second time on arrival.
        assertFalse(snapshot().filter { it.first == first.first }.any { !it.second })
    }

    @Test fun nothingIsPreparedUnderMemoryPressure() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        val manager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        shadowOf(manager).setMemoryInfo(ActivityManager.MemoryInfo().apply { lowMemory = true; availMem = 1L; threshold = 1L })
        UiPerf.prefetchQuietMillis = 100L
        launch()
        idleFor(1_000)
        val first = advanceToSecondMystery()
        println("F2C-MEDIDA rosario memoria-baja primera=$first preparadas=${UiPerf.prefetchDecodes.get()}")
        assertEquals(0, UiPerf.prefetchDecodes.get())
        assertFalse(first.second)
    }

    @Test fun leavingTheGuideCancelsThePreparation() {
        UiPerf.prefetchQuietMillis = 2_000L
        launch()
        compose.runOnIdle { shown = false }
        compose.waitForIdle()
        idleFor(3_000)
        println("F2C-MEDIDA rosario salir preparadas=${UiPerf.prefetchDecodes.get()}")
        assertEquals(0, UiPerf.prefetchDecodes.get())
    }
}
