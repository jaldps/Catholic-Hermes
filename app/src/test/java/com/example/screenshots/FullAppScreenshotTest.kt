package com.example.screenshots

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToKey
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.performTextClearance
import kotlinx.coroutines.flow.first
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.data.audio.LiturgicalTtsManager
import com.example.data.bookmarks.ReadingBookmark
import com.example.data.bookmarks.ReadingReference
import com.example.data.local.SanctaFidesDatabase
import com.example.data.models.AppLanguage
import com.example.data.prefs.UserPreferences
import com.example.data.prefs.UserPreferencesStore
import com.example.data.persistence.PersonalDataCommands
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.data.practices.FirstMonthPractice
import com.example.data.practices.FirstMonthSeries
import com.example.data.practices.FirstMonthSeriesCodec
import com.example.ui.screens.LocalFirstMonthDateProvider
import java.time.YearMonth
import com.example.data.repository.CatholicDataRepository
import com.example.ui.AppDestination
import com.example.ui.MainApp
import com.example.ui.theme.DesignLanguage
import com.example.ui.theme.SanctaFidesTheme
import org.junit.Before
import org.junit.After
import org.junit.Rule
import java.util.TimeZone
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.LocalDate
import java.time.ZoneId

private const val DEFAULT_CAPTURE_DATE = "2026-10-25"
private const val CAPTURE_HOUR = 8
private val profileDockClearance = 120.dp

/**
 * Renders the whole app — chrome, tab bar and every destination — exactly as
 * MainActivity composes it, at a phone's real viewport, in each identity and
 * in light and dark. This is what the design reviews judge.
 *
 * Output: build/screenshots/app/<destination>_<identity>_<light|dark>.png
 * Narrow a run with -Pshots.only=home,bible (destination names, lower case).
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class FullAppScreenshotTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val previousTimeZone = TimeZone.getDefault()

    private val landscape = System.getProperty("shots.landscape") == "true"
    private var widthDp = System.getProperty("shots.width")?.toIntOrNull()?.coerceIn(320, 1280) ?: if (landscape) 891 else 411
    private var heightDp = System.getProperty("shots.height")?.toIntOrNull()?.coerceIn(320, 1600) ?: if (landscape) 411 else 891
    private val ime = System.getProperty("shots.ime")?.let { it != "false" } ?: false
    private val cutout = System.getProperty("shots.cutout")
    private val navbar = System.getProperty("shots.navbar")
    private val scrollDp = System.getProperty("shots.scroll")?.toIntOrNull()?.coerceIn(0, 500) ?: 0
    private val dockTint = System.getProperty("shots.dockTint") ?: "LITURGICAL"

    private fun qualifiers() = "w${widthDp}dp-h${heightDp}dp-${if (landscape) "land-" else ""}xhdpi"


    @Before fun useReviewTimeZone() {
        if (widthDp != 411 || heightDp != 891) {
            org.robolectric.RuntimeEnvironment.setQualifiers(qualifiers())
        }
        // Keep date-sensitive UI aligned with this review's client timezone,
        // rather than letting the UTC build host advance the liturgical day.
        val requestedZone = System.getProperty("shots.zone", "America/Sao_Paulo")
        val zone = TimeZone.getTimeZone(requestedZone)
        require(zone.id != "GMT" || requestedZone in setOf("GMT", "UTC")) {
            "Unsupported screenshot timezone: $requestedZone (Java silently fell back to GMT)"
        }
        TimeZone.setDefault(zone)
    }

    @After fun restoreTimeZone() {
        TimeZone.setDefault(previousTimeZone)
        com.example.ui.screens.saintsStartDateForTests = null
        com.example.ui.screens.saintsStartMonthForTests = null
    }


    private val outputDir = File(System.getProperty("fixOne.shotsOutput", "build/screenshots/app")).also { it.mkdirs() }
    private val context get() = ApplicationProvider.getApplicationContext<android.app.Application>()

    private val detailsMode = System.getProperty("shots.details")
    private val fixReview = detailsMode == "fix-one" ||
        System.getProperty("fixOne.shots") == "true"
    private val only: Set<String>? = System.getProperty("shots.only")
        ?.split(',')?.map { it.trim().lowercase() }?.filter { it.isNotEmpty() }?.toSet()

    /** -Pshots.lang=es|pt renders the app in that language; English by default. */
    private val language: AppLanguage = System.getProperty("shots.lang")
        ?.let { AppLanguage.fromCode(it.trim().lowercase()) } ?: AppLanguage.EN

    private fun appComposeView(): ComposeView =
        compose.activity.findViewById<ViewGroup>(android.R.id.content).getChildAt(0) as ComposeView

    /**
     * Both stored identities render Lumen, so by default only APPLE renders.
     * -Pshots.identity=all|apple|ive and -Pshots.mode=light|dark narrow or
     * widen a run (renders are slow on the review PC).
     */
    private val identityFilter = System.getProperty("shots.identity")?.trim()?.lowercase() ?: "all"
    private val modeFilter = System.getProperty("shots.mode")?.trim()?.lowercase()

    private fun render(identity: DesignLanguage, dark: Boolean) {
        val viewports = if (landscape && System.getProperty("shots.width") == null) listOf(891 to 411, 800 to 360) else listOf(widthDp to heightDp)
        for ((width, height) in viewports) {
            widthDp = width; heightDp = height
            if (landscape) {
                org.robolectric.RuntimeEnvironment.setQualifiers(qualifiers())
                compose.runOnUiThread { compose.activity.onConfigurationChanged(compose.activity.resources.configuration) }
            }
            renderViewport(identity, dark)
        }
    }

    private fun renderViewport(identity: DesignLanguage, dark: Boolean) {
        if (identityFilter != "all" && identity.id.lowercase() != identityFilter &&
            !(identityFilter == "apple" && identity == DesignLanguage.APPLE)) return
        if (modeFilter != null && modeFilter != (if (dark) "dark" else "light")) return
        val destinations = AppDestination.entries.filter { only == null || it.name.lowercase() in only }
        if (destinations.isEmpty()) return

        var renderApp by mutableStateOf(false)
        var currentDestination by mutableStateOf(destinations.first())
        // -Pshots.date pins the repository’s liturgical day for the calendar, Home readings and dock tint.
        val shotDate = LocalDate.parse(
            System.getProperty("shots.date")?.takeIf { it.isNotBlank() } ?: DEFAULT_CAPTURE_DATE
        )
        val shotTime = shotDate.atTime(CAPTURE_HOUR, 0).atZone(ZoneId.systemDefault())
        com.example.ui.screens.saintsStartMonthForTests = shotDate.monthValue
        com.example.ui.screens.saintsStartDateForTests = shotDate
        val date = com.example.data.liturgy.CalendarDate(shotDate.year, shotDate.monthValue, shotDate.dayOfMonth)
        val repository = CatholicDataRepository(context, dateProvider = { date }).apply { setLanguage(language) }
        val liturgicalColorHex = runCatching {
            repository.getLiturgicalDay(repository.currentDate.value, includeText = false).liturgicalColorHex
        }.getOrNull()
        val db = Room.inMemoryDatabaseBuilder(context, SanctaFidesDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val tts = LiturgicalTtsManager(context)
        val store = UserPreferencesStore(context)
        // Each method starts from the same state (T-074 M8): no reading place, no plan begun, so Day and
        // Night captures compare like with like.
        listOf("bible_reader", "reading_position", "catechism_reader").forEach {
            context.getSharedPreferences(it, android.content.Context.MODE_PRIVATE).edit().clear().commit()
        }
        kotlinx.coroutines.runBlocking {
            store.planProgress.first().keys.forEach { store.restartPlan(it) }
            if (fixReview) {
                val reminders = com.example.data.reminders.ReminderStore(context)
                reminders.setEnabled("morning_prayer", true)
                reminders.setEnabled("night_prayer", true)
            }
        }
        // Optional: open the Rosary at a given step (env SHOTS_ROSARY_STEP=10 or -Dshots.rosaryStep; 10 is the first decade's announcement).
        (System.getProperty("shots.rosaryStep") ?: System.getenv("SHOTS_ROSARY_STEP"))?.toIntOrNull()?.let { rosaryStep ->
            com.example.ui.screens.RosarySessionStore.save(context, com.example.ui.screens.RosarySession(
                mysterySelection = com.example.ui.screens.MysterySelection.Picked(com.example.data.models.RosaryMysteryType.JOYFUL),
                rosaryStep = rosaryStep, instructionsOn = true
            ), com.example.data.models.RosaryMysteryType.JOYFUL)
        }
        val prefs = UserPreferences(
            language = language,
            designLanguage = identity.id,
            themePreset = UserPreferences.DEFAULT_THEME_PRESET,
            darkModeSetting = if (dark) "DARK" else "LIGHT",
            fontFamilyChoice = System.getProperty("shots.font") ?: UserPreferences.DEFAULT_FONT_FAMILY,
            fontSizeScale = System.getProperty("shots.scale")?.toFloatOrNull()?.coerceIn(0.8f, 2.0f) ?: 1f,
            audioNarrationSpeed = 1f,
            activeBibleTranslationId = "",
            isFullCccDownloaded = false,
            reduceTransparency = System.getProperty("shots.opaque") == "true",
            hasChosenLanguage = true
        )

        try {
            // One composition per test lets the Compose rule track recomposition,
            // effects, and header registration before the native Canvas capture.
            val appContent: @Composable () -> Unit = {
                if (renderApp) {
                    SanctaFidesTheme(
                        designLanguage = prefs.designLanguage,
                        themePreset = prefs.themePreset,
                        darkModeSetting = prefs.darkModeSetting,
                        fontFamilyChoice = prefs.fontFamilyChoice,
                        fontScale = prefs.fontSizeScale,
                        reduceTransparency = prefs.reduceTransparency,
                        dockIconTint = dockTint,
                        liturgicalColorHex = liturgicalColorHex
                    ) {
                        // Holds looping ornament still so Compose can become idle.
                        CompositionLocalProvider(
                            LocalInspectionMode provides true,
                            com.example.ui.screens.LocalLifecycleClockNowForTests provides shotTime,
                            LocalFirstMonthDateProvider provides { shotDate }
                        ) {
                            key(currentDestination) {
                                MainApp(
                                    repository = repository,
                                    dao = db.dao(),
                                    ttsManager = tts,
                                    preferencesStore = store,
                                    preferences = prefs,
                                    initialDestination = currentDestination
                                )
                            }
                        }
                    }
                }
            }
            // A landscape method captures two viewports. Activity.setContent
            // supports remounting; the Compose rule allows setContent only once.
            if (landscape) compose.runOnUiThread { compose.activity.setContent(content = appContent) }
            else compose.setContent(appContent)
            val w = widthDp * 2
            val h = heightDp * 2
            for (destination in destinations) {
                // Finish disposing the previous screen, including its effects
                // and collectors, before mounting the next destination.
                compose.runOnUiThread { renderApp = false }
                compose.waitForIdle()
                compose.runOnUiThread {
                    currentDestination = if (!landscape && destination == AppDestination.BOOKMARKS &&
                        detailsMode == "true")
                        AppDestination.BIBLE else destination
                    renderApp = true
                }
                compose.waitForIdle()
                if (landscape || scrollDp > 0) {
                    compose.runOnUiThread { com.example.LandscapeInsetsHarness.dispatch(compose.activity, heightDp, ime, cutout, navbar) }
                    compose.waitForIdle()
                }
                // Bundled art decodes on Dispatchers.IO: give it time to land so a
                // cold cache never captures the canvas without its hero.
                Thread.sleep(2500)
                compose.waitForIdle()
                compose.runOnIdle {
                    val view = appComposeView()
                    // Keep custom viewport dimensions through any subsequent
                    // traversal while capturing the actual activity composition.
                    view.layoutParams = view.layoutParams.apply {
                        width = w
                        height = h
                    }
                    view.measure(
                        View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY)
                    )
                    view.layout(0, 0, w, h)
                }
                compose.waitForIdle()
                if (landscape || scrollDp > 0) {
                    compose.runOnUiThread { com.example.LandscapeInsetsHarness.dispatch(compose.activity, heightDp, ime, cutout, navbar) }
                    compose.waitForIdle()
                }
                fun capture() = compose.runOnIdle {
                    val view = appComposeView()
                    check(view.width == w && view.height == h) {
                        "Unexpected capture viewport: ${view.width}x${view.height}, expected ${w}x$h"
                    }
                    Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).also {
                        // PixelCopy's redraw callback is not driven by Robolectric.
                        view.draw(Canvas(it))
                        if (landscape) {
                            androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications()
                            view.draw(Canvas(it)) // Warm recorded decorative layers before the final native frame.
                        }
                    }
                }
                if (destination == AppDestination.SAINTS && !landscape) {
                    val celebrations = com.example.ui.screens.saintCelebrations()
                    val anchor = com.example.ui.screens.saintsDayAnchor(celebrations, shotDate)
                    val entry = celebrations.firstOrNull { it.month == shotDate.monthValue && it.day == anchor }
                    if (entry != null) {
                        val row = compose.onNodeWithTag("saint_row_${entry.key}", useUnmergedTree = true)
                        row.assertIsDisplayed()
                        val back = compose.onNodeWithTag("nav_back", useUnmergedTree = true)
                        check(row.getUnclippedBoundsInRoot().top >= back.getUnclippedBoundsInRoot().bottom + 8.dp) {
                            "Today's saint is obscured by the floating back control"
                        }
                    }
                }
                val bitmap = capture()
                val name = destination.name.lowercase()
                val suffix = (if (language == AppLanguage.EN) "" else "_${language.code}") +
                    (if (prefs.fontFamilyChoice == UserPreferences.DEFAULT_FONT_FAMILY) "" else "_font_${prefs.fontFamilyChoice.lowercase()}") +
                    (if (prefs.fontSizeScale == 1f) "" else "_scale_${(prefs.fontSizeScale * 100).toInt()}") +
                    (if (widthDp == 411 && heightDp == 891) "" else "_w${widthDp}_h${heightDp}") +
                    (if (ime) "_ime" else "") + (cutout?.let { "_cut${it.first().uppercase()}" } ?: "") +
                    (navbar?.let { "_nav${it.first().uppercase()}" } ?: "") + (if (prefs.reduceTransparency) "_opaque" else "") +
                    (if (dockTint == "THEME") "_theme" else "")
                val file = File(outputDir, "${name}_${identity.id.lowercase()}_${if (dark) "dark" else "light"}$suffix.png")
                file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
                println("WROTE ${file.absolutePath}")
                bitmap.recycle()
                // Synthetic monthly series only, never the owner's records.
                if (destination == AppDestination.FIRST_FRIDAYS && only?.contains("first_fridays") == true &&
                    System.getProperty("shots.details") == "true") {
                    val date = shotDate
                    val month = YearMonth.from(date)
                    val list = compose.onNodeWithTag("first_month_list")
                    fun click(tag: String) {
                        // The tabs and progress actions are in the leading items.
                        // Direct indexing avoids the unbounded native Robolectric
                        // idle/scroll loop observed with performScrollToNode.
                        list.performScrollToIndex(0)
                        compose.onNodeWithTag(tag, useUnmergedTree = true).performSemanticsAction(SemanticsActions.OnClick)
                        compose.waitForIdle()
                    }
                    fun shot(label: String, dialog: Boolean = false) {
                        val image = capture()
                        if (dialog) compose.runOnIdle {
                            val activeDialog = checkNotNull(org.robolectric.shadows.ShadowDialog.getLatestDialog())
                            check(activeDialog.isShowing)
                            val window = checkNotNull(activeDialog.window)
                            val decor = window.decorView
                            check(decor.width > 0 && decor.height > 0)
                            Canvas(image).apply {
                                drawColor(android.graphics.Color.argb(96, 0, 0, 0))
                                translate((image.width - decor.width) / 2f, (image.height - decor.height) / 2f)
                                decor.draw(this)
                            }
                        }
                        val target = File(outputDir, file.nameWithoutExtension + "_" + label + ".png")
                        target.outputStream().use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }
                        image.recycle()
                        println("WROTE ${target.absolutePath}")
                    }
                    for (practice in FirstMonthPractice.entries) {
                        val isFriday = practice == FirstMonthPractice.FIRST_FRIDAYS
                        click(if (isFriday) "first_month_friday_tab" else "first_month_saturday_tab")
                        for (state in listOf("initial", "active", "broken", "complete", "corrupt")) {
                            val first = when (state) {
                                "active" -> month.minusMonths(1)
                                "complete" -> month.minusMonths(practice.requiredMonths.toLong() - 1)
                                else -> month.minusMonths(2)
                            }
                            val count = when (state) {
                                "active" -> 1
                                "complete" -> practice.requiredMonths
                                else -> 0
                            }
                            val raw = when (state) {
                                "initial" -> null
                                "corrupt" -> "invalid_fixture"
                                else -> FirstMonthSeriesCodec.encode(practice,
                                    FirstMonthSeries(practice.dateIn(first), (0 until count).map { first.plusMonths(it.toLong()) }.toSet()))
                            }
                            val prefKey = stringPreferencesKey(FirstMonthSeriesCodec.key(practice))
                            kotlinx.coroutines.runBlocking {
                                store.backupDataStore.edit { prefs -> if (raw == null) prefs.remove(prefKey) else prefs[prefKey] = raw }
                            }
                            val expectedTag = when (state) {
                                "initial" -> "first_month_start_${practice.name}"
                                "active" -> "first_month_mark_${practice.name}"
                                "corrupt" -> "first_month_corrupt"
                                else -> "first_month_restart_${practice.name}"
                            }
                            compose.waitUntil(30_000) {
                                compose.onAllNodesWithTag(expectedTag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
                            }
                            list.performScrollToIndex(0)
                            compose.waitForIdle()
                            // Wait for the precise state rather than capturing a previous series with the same action.
                            if (state != "corrupt") {
                                val expectedCount = if (state == "initial") 0 else count
                                compose.waitUntil(30_000) {
                                    val nodes = compose.onAllNodesWithTag("first_month_progress_${practice.name}", useUnmergedTree = true).fetchSemanticsNodes()
                                    nodes.any { it.config[SemanticsProperties.Text].any { text -> text.text.startsWith("$expectedCount ") } }
                                }
                            }
                            shot("${practice.name.lowercase()}_$state")
                            if (state == "initial") {
                                list.performScrollToKey("promise")
                                compose.waitForIdle()
                                compose.onNodeWithText(com.example.ui.screens.firstMonthCaution(practice, language))
                                    .assertIsDisplayed()
                                shot("${practice.name.lowercase()}_caution")
                                // Items 10 and 11 are the sources header and group.
                                // Keep a semantic assertion so a future layout change
                                // cannot silently capture the wrong section.
                                list.performScrollToIndex(10)
                                compose.waitForIdle()
                                compose.onNodeWithTag("first_month_source_0", useUnmergedTree = true).assertIsDisplayed()
                                shot("${practice.name.lowercase()}_sources")
                                list.performScrollToIndex(0)
                            }
                            if (state == "active") {
                                click("first_month_restart_${practice.name}")
                                shot("${practice.name.lowercase()}_dialog", dialog = true)
                                compose.onNodeWithTag("first_month_restart_dialog_dismiss", useUnmergedTree = true)
                                    .performSemanticsAction(SemanticsActions.OnClick)
                                compose.waitForIdle()
                            }
                        }
                        list.performScrollToIndex(0)
                    }
                }
                if (scrollDp > 0 && destination in listOf(AppDestination.HOME, AppDestination.PRAYERS, AppDestination.BIBLE, AppDestination.CATECHISM, AppDestination.PLANS)) {
                    compose.onRoot().performTouchInput {
                        val start = Offset(centerX, height * 0.72f)
                        swipe(start, Offset(start.x, start.y - scrollDp * 2f), durationMillis = 1000)
                    }
                    compose.waitForIdle()
                    val scrolled = capture()
                    val scrollFile = File(outputDir, file.nameWithoutExtension + "_scroll${scrollDp}.png")
                    scrollFile.outputStream().use { scrolled.compress(Bitmap.CompressFormat.PNG, 100, it) }
                    scrolled.recycle()
                    val lightGlyphs = !androidx.core.view.WindowCompat.getInsetsController(
                        compose.activity.window, compose.activity.window.decorView).isAppearanceLightStatusBars
                    println("WROTE ${scrollFile.absolutePath}; light status glyphs = $lightGlyphs")
                }
                if (fixReview || detailsMode == "true" || detailsMode == "remates" || detailsMode == "piezas" || detailsMode == "velo" || detailsMode == "velita" || detailsMode == "mirosario" || detailsMode == "c278") {
                    fun detail(name: String, includeDialog: Boolean = false, navigate: () -> Unit) {
                        navigate()
                        compose.waitForIdle()
                        val image = capture()
                        if (includeDialog) compose.runOnIdle {
                            val dialog = checkNotNull(org.robolectric.shadows.ShadowDialog.getLatestDialog())
                            check(dialog.isShowing) { "The captured confirmation dialog must be showing" }
                            val decor = checkNotNull(dialog.window).decorView
                            check(decor.width > 0 && decor.height > 0) { "The confirmation dialog has no layout" }
                            val canvas = Canvas(image)
                            canvas.drawColor(android.graphics.Color.argb(96, 0, 0, 0))
                            canvas.translate((image.width - decor.width) / 2f, (image.height - decor.height) / 2f)
                            decor.draw(canvas)
                        }
                        val detailFile = File(outputDir, file.nameWithoutExtension + "_$name.png")
                        detailFile.outputStream().use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }
                        image.recycle()
                        println("WROTE ${detailFile.absolutePath}")
                    }
                    if (detailsMode == "velo") {
                        val ambience = com.example.data.audio.OratoryAmbience
                        fun settle() { compose.waitForIdle(); Thread.sleep(900); compose.waitForIdle() }
                        fun act(tag: String) { compose.onAllNodesWithTag(tag)[0].performSemanticsAction(SemanticsActions.OnClick); settle() }
                        compose.runOnUiThread {
                            ambience.audible = false; ambience.chooseCompany(com.example.data.audio.OratoryCompany.CANDLELIGHT)
                            ambience.set("candle", com.example.data.audio.AmbienceChannel("candle", 60, true)); ambience.setLight(100); ambience.resume() }
                        fun both(name: String) { detail(name) { settle(); settle() } }
                        try {
                            if (destination == AppDestination.ROSARY) {
                                settle()
                                if (compose.onAllNodesWithTag("rosary_options_button").fetchSemanticsNodes().isNotEmpty()) { act("rosary_options_button"); act("rosary_candlelight") }; repeat(3) { settle() }
                                compose.mainClock.advanceTimeBy(7_000); both("velo_1")
                                repeat(3) { act("candlelight_step_next") }; both("velo_2")
                                repeat(9) { act("candlelight_step_next") }; both("velo_3")
                            } else {
                            act("prayers_segment_novenas"); settle()
                            for (id in listOf("novena-a-la-virgen-de-guadalupe", "novena-a-los-martires-de-norteamerica", "novena-a-santa-isabel-ana-seton")) {
                                compose.onNodeWithTag("novena_index").performScrollToNode(hasTestTag("novena_card_$id")); settle()
                                compose.onNode(hasClickAction() and (hasTestTag("novena_card_$id") or hasAnyAncestor(hasTestTag("novena_card_$id")))).performSemanticsAction(SemanticsActions.OnClick); settle()
                                act("novena_start_button"); compose.waitUntil(20_000) { compose.onAllNodesWithTag("candlelight").fetchSemanticsNodes().isNotEmpty() }
                                compose.mainClock.advanceTimeBy(7_000)
                                both(id + "_1")
                                repeat(3) { compose.onNodeWithTag("candlelight").performTouchInput { down(Offset(centerX, height * 0.5f)); up() }; settle() }
                                both(id + "_2")
                                repeat(3) { compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }; settle(); if (compose.onAllNodesWithTag("novena_index").fetchSemanticsNodes().isNotEmpty()) return@repeat }
                                if (compose.onAllNodesWithTag("novena_index").fetchSemanticsNodes().isEmpty()) act("prayers_segment_novenas")
                            } }
                        } catch (e: Throwable) { println("VELO FAILED: ${e.stackTraceToString().take(1500)}") }
                    } else if (detailsMode == "velita") {
                        val ambience = com.example.data.audio.OratoryAmbience
                        fun settle() { compose.waitForIdle(); Thread.sleep(900); compose.waitForIdle() }
                        // The pictures of a candle are read apart: every capture gives them time to arrive.
                        val store = com.example.data.prefs.UserPreferencesStore(compose.activity.applicationContext)
                        fun candle(look: String?) { store.submitOratoryPrefs(look); repeat(3) { settle() } }
                        fun act(tag: String) { compose.onAllNodesWithTag(tag)[0].performSemanticsAction(SemanticsActions.OnClick); settle() }
                        fun back() { compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }; settle() }
                        fun await(tag: String) = compose.waitUntil(20_000) { compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty() }
                        compose.runOnUiThread {
                            ambience.audible = false
                            ambience.chooseCompany(com.example.data.audio.OratoryCompany.HEADER)
                            ambience.set("candle", com.example.data.audio.AmbienceChannel("candle", 60, true))
                            ambience.set("music", com.example.data.audio.AmbienceChannel("vidi", 45, true))
                            ambience.resume()
                        }
                        val dialog = { org.robolectric.shadows.ShadowDialog.getLatestDialog()?.isShowing == true }
                        try {
                            detail("candle") { settle() }
                            if (destination == AppDestination.ROSARY) {
                                act("mini_candle")
                                detail("candle_card", includeDialog = dialog()) {}
                                act("oratory_company_candlelight")
                                detail("light") {}
                                act("candlelight_candle")
                                detail("light_controls") {}
                                repeat(7) { act("candlelight_next") }
                                detail("light_decade") { Thread.sleep(100); compose.mainClock.advanceTimeBy(7_000) }
                                // The hint has gone and the beads have moved on; then a finger resting on «Siguiente».
                                repeat(5) { act("candlelight_step_next") }
                                detail("light_beads") {}
                                compose.onNodeWithTag("candlelight_step_next").performTouchInput { down(center) }
                                detail("light_pressed") { compose.mainClock.advanceTimeBy(300) }
                                compose.onNodeWithTag("candlelight_step_next").performTouchInput { cancel() }
                                for (kind in listOf(0, 3, 8)) detail("light_tall$kind") { candle("{\"kind\":$kind,\"flame\":4}") }
                                candle(null)
                            }
                            if (destination == AppDestination.PRAYERS) {
                                act("mini_candle"); detail("candle_card", includeDialog = dialog()) {}
                                if (dialog()) compose.runOnUiThread { (org.robolectric.shadows.ShadowDialog.getLatestDialog() as androidx.activity.ComponentDialog).onBackPressedDispatcher.onBackPressed() } else back()
                                settle()
                                if (!landscape) detail("candle_bar") {
                                    compose.onNodeWithTag("prayers_landing").performTouchInput { swipe(Offset(centerX, height * 0.8f), Offset(centerX, height * 0.2f), durationMillis = 600) }; settle()
                                }
                                compose.runOnUiThread { ambience.chooseCompany(com.example.data.audio.OratoryCompany.CANDLELIGHT) }
                                compose.onNodeWithTag("prayers_landing").performScrollToIndex(0); settle()
                                act("prayers_segment_night"); await("candlelight_enter"); detail("night_page") {}
                                act("candlelight_enter"); detail("light_night") {}
                                for (kind in 1..9) detail("light_wax$kind") { candle("{\"kind\":$kind}") }
                                back()
                                compose.onAllNodesWithTag("night_traditional_reader")[0].performScrollToIndex(0)
                                for (kind in 9 downTo 1) detail("wax$kind") { candle("{\"kind\":$kind}") }
                                candle(null)
                                act("prayers_segment_novenas"); settle()
                                compose.onNodeWithTag("novena_index").performScrollToNode(hasTestTag("novena_card_novena-a-san-jose")); settle()
                                compose.onNode(hasClickAction() and (hasTestTag("novena_card_novena-a-san-jose") or hasAnyAncestor(hasTestTag("novena_card_novena-a-san-jose")))).performSemanticsAction(SemanticsActions.OnClick); settle()
                                act("novena_start_button"); await("candlelight"); detail("light_novena") { settle() }
                                detail("light_novena_on") { repeat(3) { compose.onNodeWithTag("candlelight").performTouchInput { down(Offset(centerX, height * 0.5f)); up() }; settle() } }
                            }
                        } catch (e: Throwable) { println("CANDLE FAILED in $destination: ${e.stackTraceToString().take(1200)}") }
                        compose.runOnUiThread { ambience.off(); ambience.chooseCompany(com.example.data.audio.OratoryCompany.HEADER) }
                    } else if (detailsMode == "mirosario") {
                        // «Mi rosario»: the olive strand, the chooser, the jewelled one on the page, in the map and by candlelight.
                        fun settle() { compose.waitForIdle(); Thread.sleep(500); compose.waitForIdle() }
                        // A list row keeps its tag outside the part that answers.
                        fun act(tag: String) {
                            val node = compose.onAllNodesWithTag(tag)[0]
                            if (node.fetchSemanticsNode().config.contains(SemanticsActions.OnClick)) node.performSemanticsAction(SemanticsActions.OnClick)
                            else compose.onAllNodes(hasClickAction() and hasAnyAncestor(hasTestTag(tag)), true)[0].performSemanticsAction(SemanticsActions.OnClick)
                            settle()
                        }
                        val dialog = { org.robolectric.shadows.ShadowDialog.getLatestDialog()?.isShowing == true }
                        fun close() {
                            compose.runOnUiThread {
                                if (dialog()) (org.robolectric.shadows.ShadowDialog.getLatestDialog() as androidx.activity.ComponentDialog).onBackPressedDispatcher.onBackPressed()
                                else compose.activity.onBackPressedDispatcher.onBackPressed()
                            }; settle()
                        }
                        val ambience = com.example.data.audio.OratoryAmbience
                        try {
                            if (destination == AppDestination.REMINDERS) {
                                compose.onNodeWithTag("full_screen_notices").performScrollTo(); detail("full_row") { settle() }
                                act("full_screen_notices"); detail("full_sheet", includeDialog = dialog()) { settle() }
                                act("full_screen_mass_today"); detail("full_permission", includeDialog = dialog()) { settle() }
                            }
                            if (destination == AppDestination.ROSARY) {
                                detail("olive_start") { settle() }
                                repeat(12) { act("next_bead_button") }
                                detail("olive_bead") {}
                                act("rosary_options_button"); detail("olive_options", includeDialog = dialog()) {}
                                act("rosary_look"); detail("look", includeDialog = dialog()) { settle() }
                                act("rosary_preset_jewels"); detail("look_jewels", includeDialog = dialog()) { settle() }
                                compose.onNode(hasText("Metal ", substring = true) and androidx.compose.ui.test.SemanticsMatcher.keyIsDefined(androidx.compose.ui.semantics.SemanticsProperties.Heading)).performScrollTo(); detail("look_parts", includeDialog = dialog()) { settle() }
                                close()
                                detail("jewels_bead") { settle() }
                                act("rosary_options_button"); detail("jewels_map", includeDialog = dialog()) { compose.onNodeWithTag("rosary_loop_map").performScrollTo(); settle() }
                                close()
                                compose.runOnUiThread { ambience.audible = false; ambience.chooseCompany(com.example.data.audio.OratoryCompany.CANDLELIGHT)
                                    ambience.set("candle", com.example.data.audio.AmbienceChannel("candle", 60, true)); ambience.resume() }
                                settle()
                                // It may already have come up on its own.
                                if (compose.onAllNodesWithTag("rosary_options_button").fetchSemanticsNodes().isNotEmpty()) { act("rosary_options_button"); act("rosary_candlelight") }; repeat(3) { settle() }
                                detail("jewels_light") { compose.mainClock.advanceTimeBy(7_000) }
                            }
                        } catch (e: Throwable) { println("ROSARY LOOK FAILED: ${e.stackTraceToString().take(1200)}") }
                        compose.runOnUiThread { ambience.off(); ambience.chooseCompany(com.example.data.audio.OratoryCompany.HEADER) }
                    } else if (detailsMode == "c278") {
                        // The corrections of 2.7.8: the Mass of today and tomorrow, the chaplet's promises, a sheet over the keyboard.
                        fun settle() { compose.waitForIdle(); Thread.sleep(1500); compose.waitForIdle() }
                        when (destination) {
                            AppDestination.BIBLE -> {
                                val mass = when (language) { AppLanguage.ES -> "Misa"; AppLanguage.PT -> "Missa"; else -> "Mass" }
                                detail("mass") { compose.onNodeWithText(mass).performClick(); settle() }
                                val list = if (landscape) "missal_side" else "daily_missal_screen"
                                detail("mass_note") { compose.onNodeWithTag(list).performTouchInput { swipe(Offset(centerX, height * 0.6f), Offset(centerX, height * 0.6f - 200.dp.toPx()), durationMillis = 800) }; settle() }
                                detail("mass_tomorrow") {
                                    compose.onNodeWithTag(list).performScrollToNode(hasTestTag("mass_show_tomorrow"))
                                    compose.onNodeWithTag(list).performTouchInput { swipe(Offset(centerX, height * 0.6f), Offset(centerX, height * 0.6f - 200.dp.toPx()), durationMillis = 800) }; settle()
                                    compose.onNodeWithTag("mass_show_tomorrow").performClick(); settle()
                                }
                                detail("mass_back") { compose.onNodeWithTag(list).performScrollToNode(hasTestTag("mass_show_today")); settle() }
                            }
                            AppDestination.PRAYERS -> detail("promises") {
                                compose.onNodeWithTag("open_chaplet_row").performScrollTo().performClick(); settle()
                                compose.onNodeWithTag("prayer_content_scroll").performScrollToNode(hasTestTag("mercy_chaplet_promise_source")); settle()
                            }
                            else -> Unit
                        }
                    } else if (detailsMode == "piezas") {
                        // One section that fails does not leave the others without pictures.
                        try {
                            newPieces(destination, language, landscape) { name, navigate ->
                                navigate(); compose.waitForIdle()
                                detail(name, includeDialog = org.robolectric.shadows.ShadowDialog.getLatestDialog()?.isShowing == true) {}
                            }
                        } catch (e: Throwable) { println("PIECES FAILED in $destination: ${e.stackTraceToString().take(900)}") }
                    } else if (detailsMode == "remates") {
                        when (destination) {
                            AppDestination.HOME -> {
                                val list = compose.onNodeWithTag("home_screen")
                                detail("practices") {
                                    list.performScrollToNode(hasTestTag("home_fidelity_card"))
                                    compose.onNodeWithTag("home_fidelity_count", useUnmergedTree = true).assertIsDisplayed()
                                    compose.onNodeWithTag("home_fidelity_total", useUnmergedTree = true).assertIsDisplayed()
                                }
                                if (prefs.fontSizeScale == 1f) {
                                    detail("liturgical_today") {
                                        list.performScrollToNode(hasTestTag("daily_mass_card"))
                                        compose.onNodeWithTag("daily_mass_card").performScrollTo().assertIsDisplayed()
                                    }
                                    detail("saint_today") {
                                        list.performScrollToNode(hasTestTag("today_more_toggle"))
                                        compose.onNodeWithTag("today_more_toggle").performScrollTo().performClick()
                                        list.performScrollToNode(hasTestTag("saint_of_the_day_card"))
                                        compose.onNodeWithTag("saint_of_the_day_card").performScrollTo().assertIsDisplayed()
                                    }
                                }
                            }
                            AppDestination.HABITS_VIRTUES -> detail("fidelity_date") {
                                compose.onNodeWithTag("tab_habits_rule").performScrollToNode(hasTestTag("fidelity_calendar"))
                                compose.onNodeWithTag("fidelity_calendar").performScrollTo().assertIsDisplayed()
                            }
                            AppDestination.MORE -> detail("profile") {
                                val tag = "settings_welcome_profile"
                                val list = compose.onNodeWithTag("more_screen")
                                list.performScrollToNode(hasTestTag(tag))
                                compose.onNodeWithTag(tag).performScrollTo()
                                if (prefs.fontSizeScale > 1f) {
                                    list.performSemanticsAction(SemanticsActions.ScrollBy) { scroll ->
                                        scroll(0f, with(compose.density) { profileDockClearance.toPx() })
                                    }
                                }
                                compose.onNodeWithTag(tag).assertIsDisplayed()
                            }
                            AppDestination.SEARCH -> detail("world_result") {
                                val tag = "search_result_saint_w_pedro_calungsod"
                                compose.onNodeWithTag("search_field").performTextInput("Calungsod")
                                compose.waitUntil(30_000) {
                                    compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
                                }
                                compose.onNodeWithTag(tag).performScrollTo().assertIsDisplayed()
                            }
                            else -> Unit
                        }
                    } else if (fixReview) {
                        when (destination) {
                            AppDestination.MORE -> {
                                val list = compose.onNodeWithTag("more_screen")
                                val saints = runCatching { list.performScrollToNode(hasTestTag("nav_saints")) }.isSuccess
                                if (saints) detail("discover_saints") {
                                    compose.onNodeWithTag("nav_saints").assertIsDisplayed()
                                } else detail("discover_without_saints") {
                                    list.performScrollToNode(hasTestTag("nav_study_orders"))
                                }
                            }
                            AppDestination.PRAYERS -> detail("mercy_and_other_chaplets") {
                                compose.onNodeWithTag("open_chaplet_row").performScrollTo()
                            }
                            AppDestination.BEGINNER -> detail("sources") {
                                compose.onNodeWithTag("journey_action").performScrollTo()
                            }
                            AppDestination.CONFESSION -> {
                                val list = compose.onNodeWithTag("confession_screen")
                                val labels = when (language) {
                                    AppLanguage.ES -> listOf("Prepararme", "Mi lista", "Sacramento")
                                    AppLanguage.PT -> listOf("Preparar-me", "Minha lista", "Sacramento")
                                    AppLanguage.EN -> listOf("Prepare", "My list", "Sacrament")
                                }
                                fun tab(index: Int) {
                                    list.performScrollToNode(hasTestTag("confession_tabs"))
                                    compose.onNode(
                                        androidx.compose.ui.test.hasText(labels[index]) and
                                            androidx.compose.ui.test.hasAnyAncestor(hasTestTag("confession_tabs")),
                                        useUnmergedTree = true
                                    ).performScrollTo().performClick()
                                }
                                detail("tabs") { list.performScrollToNode(hasTestTag("confession_tabs")) }
                                detail("empty_list") {
                                    tab(1)
                                    list.performScrollToNode(hasTestTag("confession_empty_list"))
                                }
                                tab(0)
                                list.performScrollToNode(hasTestTag("confession_section_c1"))
                                compose.onNodeWithTag("confession_section_c1").performClick()
                                list.performScrollToNode(hasTestTag("confession_question_single:c1:0"))
                                compose.onNodeWithTag("confession_question_single:c1:0").performClick()
                                tab(1)
                                if (compose.onAllNodesWithTag("confession_finish_erase").fetchSemanticsNodes().isNotEmpty()) {
                                    detail("erase_dialog", includeDialog = true) {
                                        compose.onNodeWithTag("confession_finish_erase").performClick()
                                    }
                                } else println("SHOT-NOTE confession_finish_erase not present after marking a question")
                            }
                            AppDestination.MY_PATH -> detail("temptation_privacy") {
                                compose.onNodeWithTag("my_path_screen").performScrollToNode(hasTestTag("my_path_section_temptations"))
                                compose.onNodeWithTag("my_path_section_temptations").performClick()
                                compose.onNodeWithTag("temptation_context").performScrollTo()
                            }
                            else -> Unit
                        }
                    } else when (destination) {
                        AppDestination.MARTYROLOGY -> {
                            detail("latin") { compose.onNodeWithTag("martyrology_latin").performClick() }
                            detail("end") { compose.onNodeWithTag("martyrology_screen").performScrollToNode(hasTestTag("martyrology_next_end")) }
                        }
                        AppDestination.TUTORIAL_TEXT -> {
                            detail("page") { compose.onNodeWithTag("tutorial_topic_tabs").performClick() }
                            detail("page_end") { compose.onNodeWithTag("tutorial_page_tabs").performScrollToNode(hasTestTag("tutorial_next")) }
                        }
                        AppDestination.TUTORIAL_GUIDED -> {
                            detail("lesson", includeDialog = true) { compose.onNodeWithTag("tutorial_continue").performClick() }
                            detail("miss", includeDialog = true) { compose.onNodeWithTag("tutorial_picture").performClick() }
                            detail("ending", includeDialog = true) { repeat(5) { if (compose.onAllNodesWithTag("tutorial_step_next").fetchSemanticsNodes().isNotEmpty()) { compose.onNodeWithTag("tutorial_step_next").performClick(); compose.waitForIdle() } } }
                        }
                        AppDestination.TUTORIAL_VIDEO -> if (compose.onAllNodesWithTag("tutorial_video_play").fetchSemanticsNodes().isNotEmpty()) {
                            detail("player", includeDialog = true) { compose.onNodeWithTag("tutorial_video_play").performClick() }
                        }
                        AppDestination.LICENSES -> detail("reader") {
                            compose.onNodeWithTag("license_plus_jakarta").performClick()
                        }
                        AppDestination.MORE -> {
                            detail("licenses_entry") {
                                // Landscape: the right column is a plain scroll container (no lazy index), so scroll the row itself.
                                if (landscape) compose.onNodeWithTag("settings_licenses").performScrollTo()
                                else compose.onNodeWithTag("more_screen").performScrollToNode(hasTestTag("settings_licenses"))
                            }
                            // The closing dedication under the version line.
                            detail("footer") {
                                if (landscape) compose.onNodeWithTag("more_invocation").performScrollTo()
                                else compose.onNodeWithTag("more_screen").performScrollToNode(hasTestTag("more_version"))
                            }
                        }
                        AppDestination.HABITS_VIRTUES -> if (landscape) detail("checklist") {
                            compose.onNodeWithTag("app_page_panel").performSemanticsAction(SemanticsActions.ScrollBy) { scroll ->
                                scroll(0f, with(compose.density) { 120.dp.toPx() })
                            }
                            compose.waitForIdle()
                            val title = com.example.ui.screens.DailyRule.habits.first { it.id == "daily_offering" }.title(language)
                            compose.onNodeWithText(title, useUnmergedTree = true).assertIsDisplayed()
                        }
                        AppDestination.MY_PATH -> {
                            if (!landscape) detail("bookmark_section") {
                                val list = compose.onNodeWithTag("my_path_screen")
                                list.performScrollToNode(hasTestTag("my_path_confession_entry"))
                                val row = compose.onNodeWithTag("my_path_bookmarks").getUnclippedBoundsInRoot()
                                val dock = compose.onNodeWithTag("nav_my_path").getUnclippedBoundsInRoot()
                                check(row.bottom < dock.top)
                            }
                            detail("diary_empty") {
                                compose.onNodeWithTag("my_path_screen").performScrollToNode(hasTestTag("my_path_section_diary"))
                                compose.onNodeWithTag("my_path_section_diary").performClick()
                                compose.waitForIdle()
                            }
                            // Owner, 30-nov: the victory kind is a dropdown. Sheets are dialogs: capture the dialog window.
                            if (!landscape) {
                                compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
                                compose.waitForIdle()
                                compose.onNodeWithTag("my_path_screen").performScrollToNode(hasTestTag("my_path_section_temptations"))
                                compose.onNodeWithTag("my_path_section_temptations").performClick()
                                compose.waitForIdle()
                                compose.onNodeWithTag("emergency_overcome_button").performClick()
                                compose.waitForIdle()
                                fun dialogShot(suffix: String) = compose.runOnIdle {
                                    val window = requireNotNull(org.robolectric.shadows.ShadowDialog.getLatestDialog()).window!!.decorView
                                    val image = Bitmap.createBitmap(window.width, window.height, Bitmap.Config.ARGB_8888)
                                    window.draw(Canvas(image))
                                    File(outputDir, file.nameWithoutExtension + "_$suffix.png").outputStream().use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }
                                    image.recycle()
                                }
                                dialogShot("victory_sheet")
                            }
                        }
                        AppDestination.BOOKMARKS -> if (!landscape) bookmarkDetails(store, prefs.fontSizeScale) { label, navigate -> detail(label, navigate = navigate) }
                        // T-074: the Leer root and its readers (chapter, Mass, study, lesson), the Catechism reader, a plan.
                        AppDestination.BIBLE -> {
                            fun tr(es: String, en: String, pt: String) = when (language) { AppLanguage.ES -> es; AppLanguage.PT -> pt; else -> en }
                            fun settle() { compose.waitForIdle(); Thread.sleep(1500); compose.waitForIdle() }
                            fun back() { compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }; settle() }
                            fun swipeUp(dp: Int) {
                                compose.onRoot().performTouchInput {
                                    val start = Offset(centerX, height * 0.72f)
                                    swipe(start, Offset(start.x, start.y - dp * 2f), durationMillis = 1000)
                                }
                                settle()
                            }
                            detail("root_end") { swipeUp(500); swipeUp(500); swipeUp(500); swipeUp(500); swipeUp(500); swipeUp(500) }
                            detail("formation_links") { compose.onNodeWithTag(if (landscape) "bible_directory_side" else "bible_book_directory").performScrollToNode(hasTestTag("bible_plans_entry")); settle() }
                            detail("catechism_entry") { compose.onNodeWithTag("bible_catechism_entry").performClick(); settle() }
                            back()
                            compose.onNodeWithTag("bible_book_directory").performScrollToIndex(0); settle()
                            detail("chapter") { compose.onNodeWithTag("bible_continue_reading").performClick(); settle() }
                            detail("chapter_scroll") { swipeUp(300) }
                            back()
                            // The root after a reading: «Continuar la lectura» with the chapter's progress in accent.
                            detail("root_resume") { compose.onNodeWithTag("bible_book_directory").performScrollToIndex(0); settle() }
                            // A jump to a verse (Jn 1,14) through the verse search: the verse clears the compact bar.
                            detail("jump") {
                                compose.onNodeWithTag("bible_search_input").performTextInput(tr("se hizo carne", "made flesh", "se fez carne"))
                                compose.waitUntil(30_000) { compose.onAllNodesWithTag("bible_verse_result_0").fetchSemanticsNodes().isNotEmpty() }
                                compose.onNodeWithTag("bible_book_directory").performScrollToNode(hasTestTag("bible_verse_result_0")); settle()
                                compose.onNodeWithTag("bible_verse_result_0").performClick(); settle()
                            }
                            back()
                            compose.onNodeWithTag("bible_search_input").performTextClearance(); settle()
                            compose.onNodeWithTag("bible_book_directory").performScrollToIndex(0); settle()
                            detail("mass") { compose.onNodeWithText(tr("Misa", "Mass", "Missa")).performClick(); settle() }
                            detail("mass_scroll") { swipeUp(500) }
                            detail("study") { compose.onNodeWithTag("daily_missal_screen").performScrollToIndex(0); settle(); compose.onNodeWithText(tr("Estudio", "Study", "Estudo")).performClick(); settle() }
                            detail("lesson") {
                                compose.onNodeWithTag("study_overview_page").performScrollToNode(hasTestTag("study_continue_button")); settle()
                                compose.onNodeWithTag("study_continue_button").performClick(); settle()
                            }
                            detail("lesson_scroll") { swipeUp(500) }
                            // F02: the earlier series (sacraments, parables) with localized references.
                            back()
                            fun pickTrack(id: String) {
                                compose.onNodeWithTag("study_overview_page").performScrollToIndex(0); settle()
                                compose.onNodeWithTag("study_track_picker").performClick(); settle()
                                compose.onNodeWithTag("track_row_$id").performClick(); settle()
                            }
                            fun openLesson(id: String) {
                                compose.onNodeWithTag("study_overview_page").performScrollToNode(hasTestTag("lesson_row_$id")); settle()
                                compose.onNodeWithTag("lesson_row_$id").performClick(); settle()
                            }
                            detail("study_sacraments") { pickTrack("track_sacraments"); compose.onNodeWithTag("study_overview_page").performScrollToNode(hasTestTag("lesson_row_sac_6_vocation")); settle() }
                            detail("lesson_eucharist") { openLesson("sac_3_eucharist") }
                            detail("lesson_eucharist_scroll") { swipeUp(500) }
                            detail("lesson_eucharist_sources") { compose.onNodeWithTag("study_lesson_page").performScrollToNode(androidx.compose.ui.test.hasText("Lumen gentium, 11", substring = true)); settle(); swipeUp(200) }
                            back()
                            detail("study_parables") { pickTrack("track_parables"); compose.onNodeWithTag("study_overview_page").performScrollToNode(hasTestTag("lesson_row_par_6_pharisee_tax_collector")); settle() }
                            detail("lesson_wheat") { openLesson("par_4_wheat_tares") }
                            detail("lesson_wheat_scroll") { swipeUp(500) }
                            back()
                            detail("study_apostolic") { pickTrack("track_apostolic"); compose.onNodeWithTag("study_overview_page").performScrollToNode(hasTestTag("lesson_row_apo_3_spiritual_armor")); settle() }
                            detail("lesson_romans") { openLesson("apo_1_justification") }
                        }
                        AppDestination.STUDY_MARY_JESUS -> if (!landscape) {
                            val list = compose.onNodeWithTag("devotions_explorer_screen")
                            fun openMonthly(id: String) {
                                list.performScrollToKey("d_$id")
                                compose.waitForIdle()
                                compose.onNode(hasAnyAncestor(hasTestTag("devotion_card_$id")) and hasClickAction(), useUnmergedTree = true)
                                    .performSemanticsAction(SemanticsActions.OnClick)
                                compose.waitUntil(30_000) {
                                    compose.onAllNodesWithTag("devotion_detail_$id").fetchSemanticsNodes().isNotEmpty()
                                }
                                compose.onNodeWithTag("devotion_detail_$id").performScrollToKey("first_fridays")
                                compose.waitForIdle()
                                compose.onNodeWithTag("devotion_first_fridays", useUnmergedTree = true).assertIsDisplayed()
                            }
                            detail("fatima_monthly") { openMonthly("fatima") }
                            compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
                            compose.waitForIdle()
                            list.performScrollToKey("controls")
                            compose.onNodeWithText(if (language == AppLanguage.EN) "Christ" else "Cristo").performClick()
                            compose.waitForIdle()
                            detail("sacred_heart_monthly") { openMonthly("sacred_heart_jesus") }
                        }
                        AppDestination.CATECHISM -> {
                            detail("viewer_offline") {
                                compose.onNode(hasScrollToNodeAction() and hasAnyAncestor(hasTestTag("catechism_screen")))
                                    .performScrollToNode(hasTestTag("catechism_part_0"))
                                compose.onNodeWithTag("catechism_part_0").performClick()
                                compose.waitUntil(15_000) {
                                    compose.onAllNodesWithTag("catechism_viewer_offline", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
                                }
                            }
                            // Back on the index: «Continuar la lectura», the one featured card.
                            detail("continue") {
                                compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
                                compose.waitForIdle(); Thread.sleep(1500); compose.waitForIdle()
                            }
                        }
                        AppDestination.PLANS -> {
                            val firstPlan = androidx.compose.ui.test.SemanticsMatcher("first plan card") {
                                it.config.getOrElseNullable(androidx.compose.ui.semantics.SemanticsProperties.TestTag) { null }?.startsWith("plan_card_") == true
                            }
                            detail("plan") { compose.onAllNodes(firstPlan)[0].performClick(); compose.waitForIdle() }
                            detail("plan_started") {
                                if (compose.onAllNodesWithTag("plan_start").fetchSemanticsNodes().isNotEmpty()) compose.onNodeWithTag("plan_start").performClick(); compose.waitForIdle(); Thread.sleep(1500); compose.waitForIdle() }
                            // A day marked as read: the rows say «Leído» with a check, not by colour alone.
                            detail("plan_read") {
                                compose.onNodeWithTag("plan_detail_screen").performScrollToNode(hasTestTag("plan_mark_done"))
                                compose.onNodeWithTag("plan_mark_done").performClick(); compose.waitForIdle(); Thread.sleep(1500)
                                compose.onNodeWithTag("plan_detail_screen").performScrollToNode(hasTestTag("plan_day_title")); compose.waitForIdle()
                            }
                        }
                        // Saints opens on the current month, so take the first saint row shown.
                        AppDestination.SAINTS -> {
                            detail("saint_detail") {
                                val firstSaint = androidx.compose.ui.test.SemanticsMatcher("first saint row") {
                                    it.config.getOrElseNullable(androidx.compose.ui.semantics.SemanticsProperties.TestTag) { null }?.startsWith("saint_row_") == true
                                }
                                compose.onNodeWithTag("saints_screen").performScrollToNode(firstSaint)
                                compose.onAllNodes(firstSaint)[0].performClick()
                                compose.waitForIdle()
                            }
                            // «Santos del mundo», one region chosen, then one of its saints.
                            if (compose.onAllNodesWithTag("nav_back").fetchSemanticsNodes().isNotEmpty()) { compose.onNodeWithTag("nav_back").performClick(); compose.waitForIdle() }
                            if (compose.onAllNodesWithTag("saints_scope_world").fetchSemanticsNodes().isNotEmpty()) {
                                detail("world") { compose.onNodeWithTag("saints_scope_world").performClick(); compose.waitForIdle() }
                                detail("world_region") {
                                    compose.onNodeWithTag("saints_screen").performScrollToNode(hasTestTag("saints_region_americas"))
                                    compose.onNodeWithTag("saints_region_americas").performClick(); compose.waitForIdle()
                                }
                                detail("world_detail") {
                                    val worldSaint = androidx.compose.ui.test.SemanticsMatcher("first world saint row") {
                                        it.config.getOrElseNullable(androidx.compose.ui.semantics.SemanticsProperties.TestTag) { null }?.startsWith("saint_row_w_") == true
                                    }
                                    compose.onNodeWithTag("saints_screen").performScrollToNode(worldSaint)
                                    compose.onAllNodes(worldSaint)[0].performClick()
                                    compose.waitForIdle()
                                }
                            }
                        }
                        // «Más para hoy» open on the saint of the day and «También hoy» (pass -Pshots.date for a day with world saints).
                        AppDestination.HOME -> if (!landscape) {
                            detail("martyrology_row") {
                                compose.onNodeWithTag("home_screen").performScrollToNode(hasTestTag("daily_mass_card"))
                            }
                            // The «O» antiphon of the day (December 17 to 23), with its Latin open.
                            if (com.example.data.liturgy.AdventAntiphons.isAntiphonDay(date)) detail("antiphon") {
                                compose.onNodeWithTag("home_screen").performScrollToNode(hasTestTag("home_advent_antiphon_toggle"))
                                compose.onNodeWithTag("home_advent_antiphon_toggle").performClick(); compose.waitForIdle()
                                compose.onNodeWithTag("home_screen").performScrollToNode(hasTestTag("home_church_today_heading"))
                                compose.waitForIdle()
                            }
                            detail("saint_today") {
                                compose.onNodeWithTag("home_screen").performScrollToNode(hasTestTag("today_more_toggle"))
                                compose.onNodeWithTag("today_more_toggle").performClick(); compose.waitForIdle()
                                val target = if (compose.onAllNodesWithTag("home_also_today", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() ||
                                    runCatching { compose.onNodeWithTag("home_screen").performScrollToNode(hasTestTag("home_also_today")) }.isSuccess) "home_also_today"
                                    else if (runCatching { compose.onNodeWithTag("home_screen").performScrollToNode(hasTestTag("saint_of_the_day_card")) }.isSuccess) "saint_of_the_day_card"
                                    else "verse_of_the_day_card" // A weekday without a saint of the General Roman Calendar.
                                compose.onNodeWithTag("home_screen").performScrollToNode(hasTestTag(target))
                                compose.waitForIdle()
                            }
                            // «Más para hoy» is still open here.
                            detail("daily_verse") {
                                compose.onNodeWithTag("home_screen").performScrollToNode(hasTestTag("verse_of_the_day_card"))
                                // Clear of the collapsed header, so the card's title shows.
                                compose.onNodeWithTag("home_screen").performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.ScrollBy) { it(0f, -150f) }
                            }
                        }
                        AppDestination.CONFESSION -> {
                            // The erase dialog needs a marked question; the details pass above captures it.
                            detail("list") { compose.onNodeWithText(when (language) { AppLanguage.ES -> "Mi lista"; AppLanguage.PT -> "Minha lista"; AppLanguage.EN -> "My list" }).performClick(); compose.waitForIdle() }
                        }
                        AppDestination.SEARCH -> detail("empty") {
                            compose.onNodeWithTag("search_field").performTextInput("zzzzqxt073")
                            compose.waitUntil(30_000) {
                                compose.onAllNodesWithTag("search_empty").fetchSemanticsNodes().isNotEmpty()
                            }
                        }
                        else -> Unit
                    }
                }
            }
        } finally {
            try {
                // Dispose screen collectors and effects before their resources.
                // Keep the host's composition alive and empty until rule teardown.
                compose.runOnUiThread { renderApp = false }
                compose.waitForIdle()
            } finally {
                try {
                    tts.release()
                } finally {
                    db.close()
                    repository.close()
                }
            }
        }
    }

    /** Capture only: Latin beside the prayers, Bible topics and praying with the paintings. */
    private fun newPieces(destination: AppDestination, language: AppLanguage, landscape: Boolean, detail: (String, () -> Unit) -> Unit) {
        fun settle() { compose.waitForIdle(); Thread.sleep(700); compose.waitForIdle() }
        fun tap(tag: String) { 
            val node = compose.onAllNodesWithTag(tag)[0]
            // Rows carry their tag outside the pressable part.
            val inner = compose.onAllNodes(hasClickAction() and hasAnyAncestor(hasTestTag(tag)))
            if (SemanticsActions.OnClick in node.fetchSemanticsNode().config) node.performSemanticsAction(SemanticsActions.OnClick)
            else if (inner.fetchSemanticsNodes().isNotEmpty()) inner[0].performSemanticsAction(SemanticsActions.OnClick)
            else node.performClick()
            settle()
        }
        fun reach(list: String, tag: String) { compose.onNodeWithTag(list).performScrollToNode(hasTestTag(tag)); settle() }
        fun back() { compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }; settle() }
        fun await(tag: String) = compose.waitUntil(15_000) { compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty() }
        when (destination) {
            AppDestination.PRAYERS -> detail("latin_prayer") { reach("prayers_landing", "prayer_row_our_father"); tap("prayer_row_our_father"); await("prayer_latin"); if (!com.example.ui.components.LatinChoice.of(compose.activity).shown) tap("prayer_latin") }
            AppDestination.ROSARY -> {
                detail("latin_option") { tap("rosary_options_button"); tap("rosary_latin_toggle") }
                compose.runOnUiThread { (org.robolectric.shadows.ShadowDialog.getLatestDialog() as androidx.activity.ComponentDialog).onBackPressedDispatcher.onBackPressed() }
                detail("latin_rosary") { settle() }
            }
            AppDestination.BIBLE -> {
                val study = when (language) { AppLanguage.ES -> "Estudio"; AppLanguage.EN -> "Study"; AppLanguage.PT -> "Estudo" }
                detail("study") { compose.onNodeWithText(study).performClick(); settle() }
                detail("topics") { reach("study_overview_page", "study_bible_topics"); tap("study_bible_topics"); await("bible_topics") }
                detail("topic") { tap("bible_topic_prayer"); await("topic_passage_0"); settle() }
                back(); back()
                detail("paintings") { tap("study_paintings"); await("painting_index"); settle() }
                detail("painting") { reach("painting_index", "painting_joyful_2_visitation"); tap("painting_joyful_2_visitation"); await("painting_card"); settle() }
                detail("painting_detail") { tap("painting_step_2") }
                detail("painting_last") { tap("painting_step_3") }
                back(); back()
                detail("atlas") { reach("study_overview_page", "study_atlas"); tap("study_atlas"); await("atlas_read"); settle() }
                detail("atlas_near") { repeat(2) { tap("atlas_zoom_in") } }
                if (!landscape) detail("atlas_card") { reach("atlas_page", "atlas_search") }
                detail("atlas_paul") {
                    if (!landscape) compose.onNodeWithTag("atlas_page").performScrollToIndex(0)
                    settle(); tap("atlas_filter_1"); tap("atlas_journey_1"); settle()
                }
                if (!landscape) detail("atlas_paul_card") { reach("atlas_page", "atlas_search") }
                if (!landscape) compose.onNodeWithTag("atlas_page").performScrollToIndex(0)
                detail("atlas_all") { settle(); tap("atlas_filter_2"); repeat(3) { tap("atlas_zoom_out") } }
                detail("atlas_list") { reach("atlas_page", "atlas_search"); tap("atlas_search"); await("atlas_index"); settle() }
                detail("atlas_open") {
                    compose.onNode(androidx.compose.ui.test.hasSetTextAction() and hasAnyAncestor(hasTestTag("atlas_query"))).performTextInput(if (compose.onAllNodesWithText("Places in the Bible").fetchSemanticsNodes().isNotEmpty()) "bethlehem" else "betlehem"); settle()
                    tap("atlas_row_a112427"); await("atlas_read"); settle()
                }
                detail("atlas_passages") { reach("atlas_page", "atlas_place"); tap("atlas_more"); settle() }
            }
            AppDestination.MY_PATH -> {
                fun type(tag: String, text: String) { compose.onNodeWithTag(tag).performTextInput(text); compose.waitForIdle() }
                fun gift(kind: String, more: Int = 0) {
                    tap("bouquet_add"); await("bouquet_gift_sheet"); tap("gift_kind_$kind")
                    repeat(more) { tap("gift_more") }
                }
                detail("path_sections") { reach("my_path_screen", "my_path_section_bouquet") }
                detail("bouquet_empty") { tap("my_path_section_bouquet"); await("bouquet_new"); settle() }
                detail("bouquet_words") {
                    tap("bouquet_new"); await("bouquet_person")
                    type("bouquet_person", "mamá"); type("bouquet_occasion", "en su cumpleaños"); type("bouquet_from", "Ana"); settle()
                }
                detail("bouquet_none") { tap("bouquet_save"); await("bouquet_page"); settle() }
                detail("bouquet_gift") { gift("rosary", 2) }
                tap("bouquet_gift_save")
                listOf("mass", "sacrifice", "adoration").forEach { gift(it); tap("bouquet_gift_save") }
                detail("bouquet_page") {
                    if (!landscape) reach("bouquet_page", "bouquet_gifts")
                    tap("bouquet_check_0"); tap("bouquet_check_1")
                    if (!landscape) { compose.onNodeWithTag("bouquet_page").performScrollToIndex(0); settle() }
                }
                detail("bouquet_card") { if (!landscape) reach("bouquet_page", "bouquet_card"); tap("bouquet_card"); await("bouquet_card_picture"); settle() }
                back(); back()
                detail("chant_list") {
                    await("my_path_screen"); reach("my_path_screen", "my_path_section_practices"); tap("my_path_section_practices"); settle()
                    compose.onAllNodes(hasText("Canto gregoriano") or hasText("Gregorian chant"), useUnmergedTree = true)[0].performClick(); await("chant_salve_regina"); settle()
                }
                detail("chant_salve") { tap("chant_salve_regina"); await("chant_melody"); settle() }
                detail("chant_score") { reach("chant_page", "chant_stanza_0") }
                back()
                detail("chant_veni") { reach("chant_list", "chant_veni_creator"); tap("chant_veni_creator"); await("chant_melody"); settle(); reach("chant_page", "chant_stanza_1") }
            }
            else -> Unit
        }
    }

    /** Capture only: the actual shared dock at the required widths, scales and languages. */
    private fun bookmarkDetails(
        store: UserPreferencesStore,
        fontScale: Float,
        detail: (String, () -> Unit) -> Unit
    ) {
        fun node(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = true)
        fun await(tag: String) = compose.waitUntil(12_000) {
            compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
        }
        fun marks() = kotlinx.coroutines.runBlocking { store.readingBookmarks.first().entries }
        fun back() {
            compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
            compose.waitForIdle()
        }
        fun assertLeer() {
            check(node("nav_bible").fetchSemanticsNode().config[SemanticsProperties.Selected])
        }
        fun scrollBy(listTag: String, offset: androidx.compose.ui.unit.Dp) {
            val offsetPx = with(compose.density) { offset.toPx() }
            node(listTag).performSemanticsAction(SemanticsActions.ScrollBy) { scroll -> scroll(0f, offsetPx) }
            compose.waitForIdle()
        }
        fun revealBibleRow(tag: String) {
            val list = node("bible_book_directory")
            list.performScrollToNode(hasTestTag(tag))
            val viewport = list.getUnclippedBoundsInRoot()
            val row = node(tag).getUnclippedBoundsInRoot()
            val offset = (row.top + row.bottom - viewport.top - viewport.bottom) / 2f
            scrollBy("bible_book_directory", offset)
            node(tag).assertIsDisplayed()
        }
        fun keepAboveDock(tag: String) {
            val dockTop = node("nav_bible").getUnclippedBoundsInRoot().top
            val overlap = node(tag).getUnclippedBoundsInRoot().bottom + 8.dp - dockTop
            if (overlap > 0.dp) scrollBy("reading_bookmarks_screen", overlap)
            check(node(tag).getUnclippedBoundsInRoot().bottom < dockTop)
        }
        val toggle = "reader_bookmark_toggle"
        val empty = "bookmarks_open_bible"
        kotlinx.coroutines.runBlocking {
            store.readingBookmarks.first().entries.forEach { store.removeReadingBookmark(it.reference) }
        }
        detail("t076b_vacio") {
            revealBibleRow("nav_bookmarks")
            node("nav_bookmarks").performClick()
            await("reading_bookmarks_screen")
            await("reading_bookmarks_empty")
            node("reading_bookmarks_screen").performScrollToNode(hasTestTag(empty))
            keepAboveDock(empty)
            assertLeer()
        }
        node(empty).performSemanticsAction(SemanticsActions.OnClick)
        await("bible_book_directory")
        revealBibleRow("bible_continue_reading")
        node("bible_continue_reading").performClick()
        await(toggle)
        detail("t076b_barra") {
            val mark = node(toggle)
            val bounds = mark.getUnclippedBoundsInRoot()
            val chapter = node("choose_chapter_header_button").getUnclippedBoundsInRoot()
            check(bounds.right - bounds.left >= 48.dp && bounds.bottom - bounds.top >= 48.dp)
            check(mark.fetchSemanticsNode().config[SemanticsProperties.Role] == Role.Switch)
            check(mark.fetchSemanticsNode().config[SemanticsProperties.ToggleableState] == ToggleableState.Off)
            if (widthDp == 360 && fontScale == 1f) {
                val centerDelta = (chapter.top + chapter.bottom - bounds.top - bounds.bottom).value / 2f
                check(kotlin.math.abs(centerDelta) < 4f)
            }
            if (widthDp == 320 && fontScale >= 1.3f) check(chapter.bottom <= bounds.top)
        }
        // In a chapter LazyColumn, item zero is the opening and item 13 is verse 13.
        node("bible_reader").performScrollToIndex(13)
        await(toggle)
        val originalName = node(toggle).fetchSemanticsNode().config[SemanticsProperties.ContentDescription]
        detail("t076b_marcado") {
            node(toggle).performClick()
            await("bookmark_notice")
            compose.waitUntil(12_000) { marks().any { it.reference is ReadingReference.Bible } }
            check(node(toggle).fetchSemanticsNode().config[SemanticsProperties.ToggleableState] == ToggleableState.On)
            check(node(toggle).fetchSemanticsNode().config[SemanticsProperties.ContentDescription] == originalName)
        }
        val bible = marks().single { it.reference is ReadingReference.Bible }
        check((bible.reference as ReadingReference.Bible).verse == 13)
        val (view, undo) = when (language) {
            AppLanguage.ES -> "Ver" to "Deshacer"
            AppLanguage.EN -> "View" to "Undo"
            AppLanguage.PT -> "Ver" to "Desfazer"
        }
        // Keep a known, deliberately Spanish fallback to show the list resolves its own language.
        kotlinx.coroutines.runBlocking {
            store.saveReadingBookmark(ReadingBookmark(ReadingReference.Catechism(27), "Catecismo §27", bible.createdAtMillis))
        }
        detail("t076b_agrupados") {
            compose.onNodeWithText(view).performClick()
            await("open_bookmark_${bible.reference.key}")
            await("open_bookmark_catechism/27")
            keepAboveDock("open_bookmark_catechism/27")
            assertLeer()
        }
        detail("t076b_reabierto") {
            node("open_bookmark_${bible.reference.key}").performClick()
            await(toggle)
            node("verse_13").assertIsDisplayed()
            check(node(toggle).fetchSemanticsNode().config[SemanticsProperties.ContentDescription] == originalName)
        }
        back()
        detail("t076b_quitado") {
            node("remove_bookmark_${bible.reference.key}").performClick()
            await("bookmark_notice")
            compose.waitUntil(12_000) { bible !in marks() }
            assertLeer()
        }
        detail("t076b_restaurado") {
            compose.onNodeWithText(undo).performClick()
            compose.waitUntil(12_000) { bible in marks() }
            await("open_bookmark_${bible.reference.key}")
        }
        // Exercise deletion in the reader as well, and verify Undo preserves the original object.
        node("open_bookmark_${bible.reference.key}").performClick()
        await(toggle)
        node(toggle).performClick()
        await("bookmark_notice")
        compose.onNodeWithText(undo).performClick()
        compose.waitUntil(12_000) { bible in marks() }
        kotlinx.coroutines.runBlocking { PersonalDataCommands.awaitIdle() }
    }

    @Test fun catholic1DockMatrix() {
        if (only?.contains("dock_matrix") != true) return
        data class Case(val width: Int, val scale: Float, val lang: AppLanguage, val dark: Boolean, val tint: String, val active: Int)
        val cases = buildList {
            for (width in listOf(360, 411)) for (scale in listOf(1f, 1.3f)) for (lang in AppLanguage.entries) {
                add(Case(width, scale, lang, false, "THEME", 0))
            }
            for (dark in listOf(false, true)) for (tint in listOf("THEME", "LITURGICAL")) {
                add(Case(411, 1f, AppLanguage.ES, dark, tint, 1))
            }
            add(Case(360, 1.3f, AppLanguage.ES, false, "THEME", 4))
            add(Case(360, 1.3f, AppLanguage.PT, true, "THEME", 4))
        }
        cases.forEachIndexed { index, case ->
            widthDp = case.width
            heightDp = if (case.width == 360) 780 else 891
            org.robolectric.RuntimeEnvironment.setQualifiers(qualifiers())
            compose.runOnUiThread {
                compose.activity.onConfigurationChanged(compose.activity.resources.configuration)
                if (index > 0) compose.activity.setContent {}
            }
            compose.waitForIdle()
            val body: @Composable () -> Unit = {
                SanctaFidesTheme(darkModeSetting = if (case.dark) "DARK" else "LIGHT",
                    fontScale = case.scale, reduceMotion = true, dockIconTint = case.tint) {
                    CompositionLocalProvider(LocalInspectionMode provides true) {
                        val items = AppDestination.tabs.map { destination ->
                            val (outline, solid) = com.example.ui.design.AppIcons.pair(destination.iconSlot)
                            com.example.ui.design.AppNavItem(destination.dockTitle(case.lang), outline, solid,
                                destination.tag)
                        }
                        com.example.ui.design.AppScaffold("", items, case.active, {}) {}
                    }
                }
            }
            if (index == 0) compose.setContent(body)
            else compose.runOnUiThread { compose.activity.setContent(content = body) }
            compose.waitForIdle()
            compose.runOnUiThread { com.example.LandscapeInsetsHarness.dispatch(compose.activity, heightDp) }
            compose.waitForIdle()
            val w = widthDp * 2
            val h = heightDp * 2
            compose.runOnIdle {
                val view = appComposeView()
                view.layoutParams = view.layoutParams.apply { width = w; height = h }
                view.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY))
                view.layout(0, 0, w, h)
            }
            compose.waitForIdle()
            val expected = when (case.lang) {
                AppLanguage.ES -> listOf("Inicio", "Orar", "Leer", "Mi camino", "Explorar")
                AppLanguage.EN -> listOf("Home", "Pray", "Read", "Path", "Explore")
                AppLanguage.PT -> listOf("Início", "Orar", "Ler", "Rota", "Explorar")
            }
            val measuredSizes = mutableSetOf<Float>()
            AppDestination.tabs.zip(expected).forEach { (destination, label) ->
                val tab = compose.onNodeWithTag(destination.tag).assertTextEquals(label).assertIsDisplayed()
                val textNode = compose.onNode(hasText(label) and hasAnyAncestor(hasTestTag(destination.tag)), useUnmergedTree = true)
                val tabBounds = tab.fetchSemanticsNode().boundsInRoot
                val textBounds = textNode.fetchSemanticsNode().boundsInRoot
                val minimumInset = with(compose.density) { 7.dp.toPx() }
                check(textBounds.left - tabBounds.left >= minimumInset && tabBounds.right - textBounds.right >= minimumInset) {
                    "$case · $label · tab $tabBounds · text $textBounds"
                }
                textNode.performSemanticsAction(SemanticsActions.GetTextLayoutResult) { layout ->
                        val results = mutableListOf<androidx.compose.ui.text.TextLayoutResult>()
                        layout(results)
                        val text = results.single()
                        measuredSizes += text.layoutInput.style.fontSize.value
                        check(text.lineCount == 1 && !text.isLineEllipsized(0) && !text.didOverflowHeight &&
                            text.getLineLeft(0) >= -1f && text.getLineRight(0) <= text.size.width + 1f) {
                            "$case · $label · ${text.size} · ${text.lineCount} lines · " +
                                "width overflow=${text.didOverflowWidth} height overflow=${text.didOverflowHeight}"
                        }
                    }
            }
            check(measuredSizes.singleOrNull()?.let { it >= 11f } == true) {
                "$case · font sizes $measuredSizes"
            }
            val crop = 128 * 2
            val bitmap = compose.runOnIdle {
                val view = appComposeView()
                view.layoutParams = view.layoutParams.apply { width = w; height = h }
                view.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY))
                view.layout(0, 0, w, h)
                Bitmap.createBitmap(w, crop, Bitmap.Config.ARGB_8888).also {
                    val canvas = Canvas(it)
                    canvas.translate(0f, (crop - h).toFloat())
                    view.draw(canvas)
                    androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications()
                    view.draw(canvas)
                }
            }
            val name = "dock_${case.lang.code}_${case.width}_${(case.scale * 100).toInt()}_${if (case.dark) "night" else "day"}_${case.tint.lowercase()}_${case.active}.png"
            File(outputDir, name).outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
            bitmap.recycle()
            println("WROTE $name")
        }
    }

    /** Capture the actual custom ImageVectors at 24 and 48 dp. */
    @Test fun catholic1GlyphSheet() {
        if (only?.contains("glyph_sheet") != true) return
        compose.setContent {
            SanctaFidesTheme(darkModeSetting = "LIGHT", reduceMotion = true) {
                val p = com.example.ui.theme.LocalAppDesign.current.palette
                androidx.compose.foundation.layout.Column(
                    Modifier.fillMaxWidth().height(420.dp).background(p.canvas).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    listOf(com.example.ui.design.AppIconSlot.PRAYERS to "folded_hands",
                        com.example.ui.design.AppIconSlot.ROSARY to "rosary",
                        com.example.ui.design.AppIconSlot.SAINTS to "halo",
                        com.example.ui.design.AppIconSlot.MASS to "chalice").forEach { (slot, name) ->
                        val (outline, filled) = com.example.ui.design.AppIcons.pair(slot)
                        androidx.compose.material3.Text(name, color = p.textPrimary)
                        androidx.compose.foundation.layout.Row(horizontalArrangement = Arrangement.spacedBy(24.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            for (size in listOf(24.dp, 48.dp)) for (glyph in listOf(outline, filled)) {
                                androidx.compose.material3.Icon(glyph, null, tint = p.textPrimary, modifier = Modifier.size(size))
                            }
                        }
                    }
                }
            }
        }
        compose.waitForIdle()
        val bitmap = compose.runOnIdle {
            val view = appComposeView()
            Bitmap.createBitmap(view.width, 840, Bitmap.Config.ARGB_8888).also { view.draw(Canvas(it)) }
        }
        File(outputDir, "catholic1_glyphs.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
    }

    @Test fun appleLight() = render(DesignLanguage.APPLE, false)
    @Test fun appleDark() = render(DesignLanguage.APPLE, true)
    @Test fun classicLight() = render(DesignLanguage.CLASSIC, false)
    @Test fun classicDark() = render(DesignLanguage.CLASSIC, true)
    @Test fun glassLight() = render(DesignLanguage.GLASS, false)
    @Test fun glassDark() = render(DesignLanguage.GLASS, true)
    @Test fun sanctuaryLight() = render(DesignLanguage.SANCTUARY, false)
    @Test fun sanctuaryDark() = render(DesignLanguage.SANCTUARY, true)
}
