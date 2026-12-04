package com.example.screenshots

import android.app.Application
import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.isPopup
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.ui.MainApp
import com.example.data.prefs.UserPreferences
import com.example.data.audio.LiturgicalTtsManager
import com.example.data.local.SanctaFidesDatabase
import com.example.data.models.AppLanguage
import com.example.data.prefs.UserPreferencesStore
import com.example.data.repository.CatholicDataRepository
import com.example.ui.theme.SanctaFidesTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Images only: Leer › Estudio with the course dropdown open (owner, 30-nov). */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class CoursePickerMenuShotTest(private val dark: Boolean) {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun captureOpenCourseMenu() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val repo = CatholicDataRepository(app).apply { setLanguage(AppLanguage.ES) }
        val db = Room.inMemoryDatabaseBuilder(app, SanctaFidesDatabase::class.java).allowMainThreadQueries().build()
        val tts = LiturgicalTtsManager(app)
        val store = UserPreferencesStore(app)
        val prefs = UserPreferences(AppLanguage.ES, "CATHOLIC1", "LITURGICAL_DYNAMIC", if (dark) "DARK" else "LIGHT", "IDENTITY_DEFAULT", 1f, 1f, "bundled", false, true)
        compose.setContent {
            SanctaFidesTheme(designLanguage = "CATHOLIC1", darkModeSetting = if (dark) "DARK" else "LIGHT", reduceMotion = true) {
                CompositionLocalProvider(LocalInspectionMode provides true) { MainApp(repo, db.dao(), tts, store, prefs) }
            }
        }
        compose.onNodeWithTag("nav_bible").performClick()
        compose.onNodeWithText("Estudio", useUnmergedTree = true).performClick()
        compose.waitUntil(20_000) { runCatching { compose.onNodeWithTag("study_track_picker").fetchSemanticsNode(); true }.getOrDefault(false) }
        compose.onNodeWithTag("study_track_picker").performClick()
        compose.waitForIdle()
        compose.onNode(isPopup()).fetchSemanticsNode()
        // Robolectric cannot PixelCopy a popup: draw the app window, then the popup window over it at its position.
        val image = compose.runOnIdle {
            val global = Class.forName("android.view.WindowManagerGlobal").getMethod("getInstance").invoke(null)
            val views = (global.javaClass.getDeclaredField("mViews").apply { isAccessible = true }.get(global) as List<*>).filterIsInstance<android.view.View>()
            val root = compose.activity.window.decorView
            val bitmap = Bitmap.createBitmap(root.width, root.height, Bitmap.Config.ARGB_8888)
            val canvas = android.graphics.Canvas(bitmap)
            root.draw(canvas)
            views.filter { it !== root && it.isShown }.forEach { v ->
                val at = IntArray(2); v.getLocationOnScreen(at)
                val lp = v.layoutParams as? android.view.WindowManager.LayoutParams
                canvas.save(); canvas.translate((lp?.x ?: at[0]).toFloat(), (lp?.y ?: at[1]).toFloat()); v.draw(canvas); canvas.restore()
            }
            bitmap
        }
        val file = File("build/screenshots/study/course_menu_${if (dark) "dark" else "light"}.png")
        file.parentFile!!.mkdirs()
        file.outputStream().use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }
        tts.release(); db.close(); repo.close()
    }

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "dark={0}")
        fun modes(): List<Array<Any>> = listOf(arrayOf<Any>(false), arrayOf<Any>(true))
    }
}
