package com.example.screenshots

import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.data.models.AppLanguage
import com.example.data.reminders.ReminderCatalog
import com.example.ui.alerts.PrayerAlertModel
import com.example.ui.alerts.PrayerAlertScreen
import com.example.ui.screens.noticeExample
import com.example.ui.theme.SanctaFidesTheme
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The full-screen window of the four devotions, one picture each, on three shapes of phone. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34])
class PrayerAlertShotTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private fun shoot(shape: String, language: AppLanguage) {
        com.example.data.notices.NoticesCatalog.install(compose.activity)
        val chaplet = ReminderCatalog.byId("coronilla")!!
        val said = com.example.data.notices.NoticeType.entries.filter { it.id in setOf("mass_today", "novena_day", "rosary_evening") }
            .map { checkNotNull(noticeExample(it, language)) }
        val alerts = listOf(PrayerAlertModel("coronilla", chaplet.title(language.code), "15:00", chaplet.body(language.code), language, "coronilla", 0)) +
            said.map { PrayerAlertModel(it.type.id, it.title, "%02d:%02d".format(it.type.defaultHour, it.type.defaultMinute), it.body, language, it.type.id, 0) }
        var shown by mutableStateOf(alerts.first())
        compose.setContent {
            SanctaFidesTheme(designLanguage = "CATHOLIC1", darkModeSetting = "DARK", reduceMotion = true) { PrayerAlertScreen(shown, {}, {}) }
        }
        for (alert in alerts) {
            shown = alert
            compose.waitForIdle(); Thread.sleep(900); compose.waitForIdle()
            compose.runOnUiThread {
                val root = compose.activity.window.decorView
                Bitmap.createBitmap(root.width, root.height, Bitmap.Config.ARGB_8888).also { root.draw(android.graphics.Canvas(it)) }
            }.let { picture -> File("build/screenshots/alert_${shape}_${language.code}_${alert.id}.png").apply { parentFile!!.mkdirs() }.outputStream().use { picture.compress(Bitmap.CompressFormat.PNG, 100, it) } }
        }
    }

    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi") fun phone() = shoot("phone", AppLanguage.ES)
    @Test @Config(qualifiers = "w360dp-h640dp-xhdpi") fun small() = shoot("small", AppLanguage.PT)
    @Test @Config(qualifiers = "w891dp-h411dp-land-xhdpi") fun lying() = shoot("lying", AppLanguage.EN)
}
