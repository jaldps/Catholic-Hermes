package com.example

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.audio.LiturgicalTtsManager
import com.example.data.local.SanctaFidesDatabase
import com.example.data.models.AppLanguage
import com.example.data.persistence.PersonalDataCommands
import com.example.data.prefs.UserPreferences
import com.example.data.prefs.UserPreferencesStore
import com.example.data.repository.CatholicDataRepository
import com.example.ui.MainApp
import com.example.ui.components.ImageCredits
import com.example.ui.design.UiPerf
import com.example.ui.design.resetAssetImageCachesForTest
import com.example.ui.theme.SanctaFidesTheme
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.runBlocking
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
 * F2C measurement: the journey Home → Pray → Rosary → back → Read → More → Home, four times, through the real
 * app shell. It counts, per lap, the bundled files opened only to learn whether they exist, the
 * `manifest.json` files opened, and the images decoded, plus every image decoded more than once.
 * Counts are deterministic (no timing is asserted); a short pause before each decode stands in for a
 * phone's decode time so that two simultaneous requests for one image would both be caught.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class UiJourneyMeasureTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private var database: SanctaFidesDatabase? = null
    private var narration: LiturgicalTtsManager? = null
    private var contentRepository: CatholicDataRepository? = null
    private val cleanup = mutableListOf<File>()
    private val decodesPerImage = ConcurrentHashMap<String, AtomicInteger>()

    private data class Lap(val existenceOpens: Int, val manifestOpens: Int, val decodes: Int, val decoded: List<String> = emptyList())
    /** Images decoded, in order, as "file@width" (no folder). */
    private val decodedKeys = java.util.Collections.synchronizedList(mutableListOf<String>())

    @Before fun start() {
        UiPerf.cacheAssetExistence = false
        UiPerf.cacheImageCredits = false
        // Measured apart (AssetDecodeSharingTest, RosaryArtPrefetchTest): the journey shows the app's own requests.
        UiPerf.shareDecodes = false
        UiPerf.prefetchNextArt = false
        resetAssetImageCachesForTest()
        ImageCredits.resetForTest()
        UiPerf.resetCounters()
        UiPerf.onDecode = { key ->
            decodesPerImage.getOrPut(key) { AtomicInteger() }.incrementAndGet()
            decodedKeys += key.substringAfterLast('/')
            Thread.sleep(20)
        }
    }

    @After fun close() {
        compose.runOnUiThread { compose.activity.setContent {} }
        compose.waitForIdle()
        runBlocking { PersonalDataCommands.awaitIdle() }
        UiPerf.onDecode = null
        UiPerf.cacheAssetExistence = true
        UiPerf.cacheImageCredits = true
        UiPerf.shareDecodes = true
        UiPerf.prefetchNextArt = true
        narration?.release()
        contentRepository?.close()
        database?.close()
        cleanup.forEach { it.deleteRecursively() }
    }

    private fun launch() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        val repository = CatholicDataRepository(context).apply { setLanguage(AppLanguage.EN) }.also { contentRepository = it }
        val db = Room.inMemoryDatabaseBuilder(context, SanctaFidesDatabase::class.java).allowMainThreadQueries().build().also { database = it }
        val tts = LiturgicalTtsManager(context).also { narration = it }
        tts.useInlineAudio(File(context.cacheDir, "f2c-journey").also { cleanup += it })
        val store = UserPreferencesStore(context)
        val prefs = UserPreferences(AppLanguage.EN, "APPLE", "LITURGICAL_DYNAMIC", "LIGHT", "IDENTITY_DEFAULT", 1f, 1f, "bundled", false, true)
        compose.setContent {
            SanctaFidesTheme(designLanguage = "APPLE", darkModeSetting = "LIGHT") {
                CompositionLocalProvider(LocalInspectionMode provides true) {
                    MainApp(repository, db.dao(), tts, store, prefs)
                }
            }
        }
        compose.onNodeWithTag("home_screen").assertIsDisplayed()
        settle()
    }

    /** Waits until no decode has started for a while, so a lap's images are all counted in that lap. */
    private fun settle() {
        var last = -1
        var still = 0
        while (still < 3) {
            compose.waitForIdle()
            Thread.sleep(120)
            val now = UiPerf.assetDecodes.get()
            if (now == last) still++ else { still = 0; last = now }
        }
    }

    private fun lap(): Lap {
        val existence = UiPerf.assetExistenceOpens.get()
        val manifests = UiPerf.manifestOpens.get()
        val decodes = UiPerf.assetDecodes.get()
        val keysBefore = decodedKeys.size
        compose.onNodeWithTag("nav_prayers").performClick()
        compose.onNodeWithTag("nav_rosary").performScrollTo().performClick()
        compose.waitUntil(10_000) { compose.onAllNodesWithTag("current_prayer_title").fetchSemanticsNodes().isNotEmpty() }
        settle()
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.onNodeWithTag("nav_bible").performClick()
        compose.onNodeWithTag("bible_screen").assertIsDisplayed()
        settle()
        compose.onNodeWithTag("nav_more").performClick()
        compose.onNodeWithTag("more_screen").assertIsDisplayed()
        settle()
        compose.onNodeWithTag("nav_home").performClick()
        compose.onNodeWithTag("home_screen").assertIsDisplayed()
        settle()
        return Lap(
            UiPerf.assetExistenceOpens.get() - existence,
            UiPerf.manifestOpens.get() - manifests,
            UiPerf.assetDecodes.get() - decodes,
            synchronized(decodedKeys) { decodedKeys.drop(keysBefore) }
        )
    }

    @Test fun repeatedJourneyReopensNoBundledFileAndDecodesEachImageOnce() {
        launch()
        val coldStart = Lap(UiPerf.assetExistenceOpens.get(), UiPerf.manifestOpens.get(), UiPerf.assetDecodes.get())
        // Before: no existence or credit memory.
        val firstOff = lap()
        val secondOff = lap()
        // After: the same journey with both caches on (the first lap fills them).
        UiPerf.cacheAssetExistence = true
        UiPerf.cacheImageCredits = true
        val firstOn = lap()
        val secondOn = lap()
        val duplicates = decodesPerImage.filterValues { it.get() > 1 }.mapValues { it.value.get() }
        println("F2C-MEDIDA recorrido arranque=$coldStart antes1=$firstOff antes2=$secondOff despues1=$firstOn despues2=$secondOn " +
            "imagenes=${decodesPerImage.size} decodificaciones=${decodesPerImage.values.sumOf { it.get() }} duplicadas=$duplicates")

        fun Lap.c() = "e$existenceOpens m$manifestOpens d$decodes"
        org.junit.Assert.fail("F2C-DIAG arr ${coldStart.c()} a1 ${firstOff.c()} a2 ${secondOff.c()} d1 ${firstOn.c()} d2 ${secondOn.c()} k2=${secondOff.decoded} k4=${secondOn.decoded} dup=${duplicates.size}".take(300))
        // The cause, with the memory off: every return to a screen reopens files whose answer cannot change.
        assertTrue("existence checks repeat on a second lap without memory: $secondOff", secondOff.existenceOpens > 0)
        assertTrue("image credits reopen their manifests on a second lap without memory: $secondOff", secondOff.manifestOpens >= ImageCredits.folders.size)
        // The change: nothing is reopened once known.
        assertEquals("existence checks on a second lap with memory", 0, secondOn.existenceOpens)
        assertEquals("manifests opened on a second lap with memory", 0, secondOn.manifestOpens)
        // Decoded images stay in the bounded cache: no lap after the first decodes again, with or without the change.
        assertEquals("decodes on a second lap", 0, secondOff.decodes)
        assertEquals("decodes on a later lap", 0, secondOn.decodes)
    }
}
