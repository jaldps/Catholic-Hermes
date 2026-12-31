package com.example.screenshots

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.datastore.preferences.core.edit
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.audio.LiturgicalTtsManager
import com.example.data.liturgy.CalendarDate
import com.example.data.local.SanctaFidesDatabase
import com.example.data.models.AppLanguage
import com.example.data.prefs.UserPreferences
import com.example.data.prefs.UserPreferencesStore
import com.example.data.repository.CatholicDataRepository
import com.example.ui.AppDestination
import com.example.ui.MainApp
import com.example.ui.screens.LocalFirstMonthDateProvider
import com.example.ui.screens.LocalLifecycleClockNowForTests
import com.example.ui.theme.DesignLanguage
import com.example.ui.theme.SanctaFidesTheme
import org.junit.After
import org.junit.Assume
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.LocalDate
import java.time.ZoneId
import java.util.TimeZone

/**
 * Draws the tutorial's pictures: every step of `tools/tutorial/scenes.txt`, on the real app, with the place to touch.
 * The same pictures serve the practice inside the app and the video.
 *
 * Opt in with `-Pshots.only=tutorial` (or `tutorial:rosary+novenas` for some topics) and `-Pshots.lang=es|en|pt`.
 * Output: build/screenshots/tutorial/<lang>/<topic>_<n>.png and <topic>.txt (x y w h per picture, 0..1; «-» when nothing is
 * touched). Each class takes one share of the topics, so the runs go side by side.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
abstract class TutorialShots(private val share: Int) {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val previousZone = TimeZone.getDefault()
    private val language = AppLanguage.fromCode(System.getProperty("shots.lang") ?: "es")
    private var day = LocalDate.now()
    private val context get() = ApplicationProvider.getApplicationContext<android.app.Application>()
    private val w = 822
    private val h = 1782

    private data class Scene(val id: String, val start: AppDestination, val date: LocalDate?, val commands: List<String>)

    private fun scenes(): List<Scene> {
        val file = generateSequence(File("").absoluteFile) { it.parentFile }.map { File(it, "tools/tutorial/scenes.txt") }.first { it.isFile }
        val out = mutableListOf<Scene>()
        var id: String? = null; var start = AppDestination.HOME; var date: LocalDate? = null; var commands = mutableListOf<String>()
        fun flush() { id?.let { out += Scene(it, start, date, commands) } }
        file.readLines().map { it.substringBefore(" #").trim() }.filter { it.isNotEmpty() && !it.startsWith("#") }.forEach { line ->
            if (line.startsWith("@")) {
                flush()
                val (name, destination) = line.drop(1).split(' ')
                date = line.split(' ').getOrNull(2)?.let { if (it == "today") LocalDate.now() else LocalDate.parse(it) }
                id = name; start = AppDestination.valueOf(destination); commands = mutableListOf()
            } else commands += line
        }
        flush()
        return out
    }

    @Before fun zone() { TimeZone.setDefault(TimeZone.getTimeZone("America/Sao_Paulo")) }
    @After fun restore() {
        TimeZone.setDefault(previousZone)
        com.example.ui.screens.saintsStartDateForTests = null
        com.example.ui.screens.saintsStartMonthForTests = null
    }

    private fun settle(ms: Long = 450) {
        // Real time for work on other threads, and the test clock for the app's own short delays.
        repeat((ms / 250).toInt().coerceAtLeast(1)) { compose.waitForIdle(); Thread.sleep(250); compose.mainClock.advanceTimeBy(250) }
        compose.waitForIdle()
    }

    /** «text:part», «text:=whole», or a test tag where {lang} is the app's language. */
    private fun matcher(tag: String) = when {
        tag.startsWith("text:=") -> hasText(spoken(tag.removePrefix("text:=")))
        tag.startsWith("text:") -> hasText(spoken(tag.removePrefix("text:")), substring = true)
        else -> hasTestTag(spoken(tag).replace("{lang}", language.code))
    }

    /** Back goes to the topmost dialog, as on a phone, or to the activity. */
    private fun goBack() = compose.runOnUiThread {
        val top = windows().lastOrNull { it.second.type != WindowManager.LayoutParams.TYPE_APPLICATION_PANEL }?.first
        if (top == null) compose.activity.onBackPressedDispatcher.onBackPressed()
        else listOf(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.ACTION_UP).forEach { top.dispatchKeyEvent(android.view.KeyEvent(it, android.view.KeyEvent.KEYCODE_BACK)) }
    }

    private fun write(tag: String, text: String) {
        val node = bringIntoView(tag)
        if (node.fetchSemanticsNode().config.contains(SemanticsActions.SetText)) node.performTextInput(text)
        else compose.onAllNodes(androidx.compose.ui.test.hasSetTextAction() and androidx.compose.ui.test.hasAnyAncestor(matcher(tag)), true)[0].performTextInput(text)
    }

    private fun find(tag: String): SemanticsNodeInteraction? {
        val matcher = matcher(tag)
        for (unmerged in listOf(false, true)) {
            val all = compose.onAllNodes(matcher, unmerged)
            if (all.fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty()) return all[0]
        }
        return null
    }

    /** es|en|pt, or one text for the three. */
    private fun spoken(text: String): String = text.split('|').let { if (it.size == 3) it[when (language) { AppLanguage.ES -> 0; AppLanguage.EN -> 1; AppLanguage.PT -> 2 }] else text }

    private fun bringIntoView(tag: String): SemanticsNodeInteraction {
        val matcher = matcher(tag)
        var node = find(tag)
        repeat(8) { if (node == null) { settle(500); node = find(tag) } }
        if (node == null) {
            val lists = compose.onAllNodes(hasScrollToNodeAction()).fetchSemanticsNodes().size
            for (i in lists - 1 downTo 0) {
                if (runCatching { compose.onAllNodes(hasScrollToNodeAction())[i].performScrollToNode(matcher) }.isSuccess) { settle(); node = find(tag); if (node != null) break }
            }
        }
        val found = checkNotNull(node) { "$tag not found; on screen: ${tags().joinToString(" ")}" }
        runCatching { found.performScrollTo() }; settle(200)
        // Clear of the floating dock and of the collapsed title.
        repeat(3) {
            val rect = rectOf(found.fetchSemanticsNode())
            val shift = when {
                rect[1] + rect[3] > 0.84f && rect[3] < 0.6f -> 260f
                rect[1] < 0.10f && rect[3] < 0.6f -> -220f
                else -> 0f
            }
            if (shift != 0f) {
                var p: SemanticsNode? = found.fetchSemanticsNode().parent
                while (p != null && !p.config.contains(SemanticsActions.ScrollBy)) p = p.parent
                p?.let { scroller -> compose.runOnUiThread { scroller.config[SemanticsActions.ScrollBy].action?.invoke(0f, shift) }; settle(250) }
            }
        }
        return checkNotNull(find(tag)) { "$tag left the screen while scrolling" }
    }

    private fun tags(): List<String> = compose.onAllNodes(androidx.compose.ui.test.SemanticsMatcher("tag") { it.config.contains(androidx.compose.ui.semantics.SemanticsProperties.TestTag) }, true)
        .fetchSemanticsNodes().map { it.config[androidx.compose.ui.semantics.SemanticsProperties.TestTag] }.distinct()

    /** Every window over the app, in the order Android stacks them: sheets, dialogs and menus. */
    private fun windows(): List<Pair<View, WindowManager.LayoutParams>> {
        val type = Class.forName("android.view.WindowManagerGlobal")
        val global = type.getMethod("getInstance").invoke(null)
        fun list(name: String) = type.getDeclaredField(name).run { isAccessible = true; get(global) as List<*> }
        val main = compose.activity.window.decorView
        return list("mViews").zip(list("mParams")).map { (it.first as View) to (it.second as WindowManager.LayoutParams) }.filter { it.first !== main && it.first.isShown }
    }

    private fun origin(root: View): FloatArray {
        val params = windows().firstOrNull { it.first === root }?.second ?: return floatArrayOf(0f, 0f)
        if (root.width >= w - 2) return floatArrayOf(0f, (h - root.height) / 2f)
        return if (params.type == WindowManager.LayoutParams.TYPE_APPLICATION) floatArrayOf((w - root.width) / 2f, (h - root.height) / 2f)
        else floatArrayOf(params.x.toFloat(), params.y.toFloat())
    }

    private fun rectOf(node: SemanticsNode): FloatArray {
        val b = node.boundsInWindow
        val o = origin((node.root as ViewRootForTest).view.rootView)
        val main = (node.root as ViewRootForTest).view.rootView === compose.activity.window.decorView
        // The activity's own content is laid out at the capture size and its bounds are already relative to it.
        val x = b.left + if (main) 0f else o[0]; val y = b.top + if (main) 0f else o[1]
        return floatArrayOf(x / w, y / h, b.width / w, b.height / h)
    }

    private fun capture(file: File) = compose.runOnIdle {
        val view = compose.activity.findViewById<ViewGroup>(android.R.id.content).getChildAt(0)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        repeat(2) {
            view.draw(canvas)
            windows().forEach { (root, params) ->
                val o = origin(root)
                if (params.flags and WindowManager.LayoutParams.FLAG_DIM_BEHIND != 0 && root.width < w - 2) canvas.drawColor(android.graphics.Color.argb(96, 0, 0, 0))
                canvas.save(); canvas.translate(o[0], o[1]); root.draw(canvas); canvas.restore()
            }
            androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications()
        }
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
    }

    private fun draw(scene: Scene, dir: File): String? {
        day = scene.date ?: LocalDate.parse(System.getProperty("shots.date") ?: "2026-10-25")
        val repository = CatholicDataRepository(context, dateProvider = { CalendarDate(day.year, day.monthValue, day.dayOfMonth) }).apply { setLanguage(language) }
        val db = Room.inMemoryDatabaseBuilder(context, SanctaFidesDatabase::class.java).allowMainThreadQueries().build()
        val tts = LiturgicalTtsManager(context)
        val store = UserPreferencesStore(context)
        // Every topic starts from a new install: nothing kept, nothing begun, nothing switched on.
        File(context.applicationInfo.dataDir, "shared_prefs").listFiles().orEmpty().forEach {
            context.getSharedPreferences(it.nameWithoutExtension, 0).edit().clear().commit()
        }
        kotlinx.coroutines.runBlocking { store.backupDataStore.edit { it.clear() }; store.setLanguage(language) }
        com.example.ui.screens.ChapletVariablesMemory.clear()
        com.example.ui.screens.ChapletLaunch.isoTodayOverride = day.dayOfWeek.value
        com.example.ui.screens.saintsStartMonthForTests = day.monthValue
        com.example.ui.screens.saintsStartDateForTests = day
        val initial = UserPreferences(
            language = language, designLanguage = DesignLanguage.CATHOLIC1.id, themePreset = UserPreferences.DEFAULT_THEME_PRESET,
            darkModeSetting = "LIGHT", fontFamilyChoice = UserPreferences.DEFAULT_FONT_FAMILY, fontSizeScale = 1f, audioNarrationSpeed = 1f,
            activeBibleTranslationId = "", isFullCccDownloaded = false, hasChosenLanguage = true, reduceMotion = true
        )
        val color = runCatching { repository.getLiturgicalDay(repository.currentDate.value, includeText = false).liturgicalColorHex }.getOrNull()
        val lines = mutableListOf<String>()
        var failure: String? = null
        var last = ""
        dir.listFiles()?.filter { it.name.matches(Regex(Regex.escape(scene.id) + "(_\\d+\\.png|_FAILED\\.png|\\.txt)")) }?.forEach { it.delete() }
        try {
            compose.runOnUiThread { compose.activity.setContent {
                SanctaFidesTheme(designLanguage = initial.designLanguage, darkModeSetting = "LIGHT", reduceMotion = true, liturgicalColorHex = color) {
                    CompositionLocalProvider(
                        // Asset and web pictures only load outside inspection mode.
                        LocalInspectionMode provides (scene.id !in setOf("mary_jesus", "novenas", "novena_day")),
                        LocalLifecycleClockNowForTests provides day.atTime(8, 0).atZone(ZoneId.systemDefault()),
                        LocalFirstMonthDateProvider provides { day }
                    ) { key(scene.id) { MainApp(repository, db.dao(), tts, store, initial, initialDestination = scene.start) } }
                }
            } }
            compose.waitForIdle()
            compose.runOnIdle {
                val view = compose.activity.findViewById<ViewGroup>(android.R.id.content).getChildAt(0)
                view.layoutParams = view.layoutParams.apply { width = w; height = h }
                view.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY))
                view.layout(0, 0, w, h)
            }
            settle(1200)
            for (command in scene.commands) {
                last = command
                val name = command.substringBefore(' '); val rest = command.substringAfter(' ', "").trim()
                fun frame(rect: FloatArray?) {
                    settle(500)
                    capture(File(dir, "${scene.id}_${lines.size + 1}.png"))
                    lines += rect?.joinToString(" ") { "%.4f".format(java.util.Locale.ROOT, it) } ?: "-"
                }
                when (name) {
                    // A picture with the place to touch, then the touch itself.
                    "tap" -> { val node = bringIntoView(rest); frame(rectOf(node.fetchSemanticsNode())); node.press(); settle(700) }
                    // A picture that points at something without touching it.
                    "point" -> { val node = bringIntoView(rest); frame(rectOf(node.fetchSemanticsNode())) }
                    "look" -> { if (rest.isNotEmpty()) bringIntoView(rest); frame(null) }
                    "do" -> { bringIntoView(rest).press(); settle(600) }
                    "try" -> find(rest)?.let { it.press(); settle(600) }
                    "type" -> { write(rest.substringBefore(' '), spoken(rest.substringAfter(' '))); settle(900) }
                    "enter" -> { bringIntoView(rest).performImeAction(); settle(600) }
                    "back" -> { goBack(); settle(700) }
                    // The full-screen window of a reminder, which the app opens as its own activity.
                    "alert" -> {
                        val id = rest.substringBefore(' ')
                        val reminder = checkNotNull(com.example.data.reminders.ReminderCatalog.byId(id))
                        val alert = com.example.ui.alerts.PrayerAlertModel(id, reminder.title(language.code), rest.substringAfter(' '), reminder.body(language.code), language, id, 0)
                        while (windows().isNotEmpty()) { goBack(); settle(700) }
                        compose.runOnUiThread { compose.activity.setContent {
                            SanctaFidesTheme(designLanguage = initial.designLanguage, darkModeSetting = "DARK", reduceMotion = true) {
                                com.example.ui.alerts.PrayerAlertScreen(alert, {}, {})
                            }
                        } }
                        settle(1500); frame(null)
                    }
                    "wait" -> settle(rest.toLong())
                    "tags" -> println("TAGS ${scene.id}: ${tags().joinToString(" ")}")
                    else -> error("Unknown command: $command")
                }
            }
        } catch (e: Throwable) {
            failure = "${scene.id}: «$last» — ${e.message?.lineSequence()?.first()?.take(1500)}"
            runCatching { capture(File(dir, "${scene.id}_FAILED.png")) }
        } finally {
            File(dir, "${scene.id}.txt").writeText(lines.joinToString("\n"))
            compose.runOnUiThread { compose.activity.setContent { } }
            compose.waitForIdle()
            kotlinx.coroutines.runBlocking { com.example.data.persistence.PersonalDataCommands.awaitIdle() }
            tts.release(); repository.close(); db.close(); com.example.data.search.SearchIndexHolder.reset()
        }
        return failure
    }

    private fun SemanticsNodeInteraction.press() {
        if (fetchSemanticsNode().config.contains(SemanticsActions.OnClick)) performSemanticsAction(SemanticsActions.OnClick) else performClick()
    }

    @Test fun draw() {
        val only = System.getProperty("shots.only").orEmpty()
        Assume.assumeTrue(only == "tutorial" || only.startsWith("tutorial:"))
        val wanted = only.substringAfter(':', "").split('+').filter { it.isNotEmpty() }.toSet()
        val dir = File("build/screenshots/tutorial/${language.code}").apply { mkdirs() }
        val problems = scenes().filter { wanted.isEmpty() || it.id in wanted }.filterIndexed { i, _ -> i % SHARES == share }.mapNotNull { draw(it, dir) }
        File(dir, "problems_$share.log").writeText(problems.joinToString("\n"))
        check(problems.isEmpty()) { problems.joinToString("\n") }
    }

    private companion object { const val SHARES = 3 }
}

class TutorialShotsATest : TutorialShots(0)
class TutorialShotsBTest : TutorialShots(1)
class TutorialShotsCTest : TutorialShots(2)
