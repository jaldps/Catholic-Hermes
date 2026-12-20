package com.example

import android.Manifest
import android.app.Application
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.core.app.ApplicationProvider
import com.example.data.models.AppLanguage
import com.example.data.reminders.REMINDER_CHANNEL_ID
import com.example.data.reminders.ReminderCatalog
import com.example.data.reminders.ReminderScheduler
import com.example.data.reminders.ReminderStore
import com.example.data.reminders.ReminderStyle
import com.example.ui.alerts.PRAYER_ALERT_CHANNEL_ID
import com.example.ui.alerts.PrayerAlertActivity
import com.example.ui.alerts.PrayerAlertContent
import com.example.ui.alerts.PrayerAlertModel
import com.example.ui.alerts.PrayerAlertScreen
import com.example.ui.alerts.PrayerAlerts
import com.example.ui.theme.DesignLanguage
import com.example.ui.theme.SanctaFidesTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowSettings
import java.io.File

/** Discreet or intrusive prayer reminders (mejora 1): the stored style, the presenter's choices and the window. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class PrayerAlertTest {
    @get:Rule val folder = TemporaryFolder()
    @get:Rule val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var store: ReminderStore
    private val notifications get() = shadowOf(app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)

    @Before fun setUp() {
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        store = ReminderStore(app, PreferenceDataStoreFactory.create(scope = scope) { File(folder.root, "reminders.preferences_pb") })
    }

    @After fun tearDown() {
        ShadowSettings.setCanDrawOverlays(false)
        scope.cancel()
    }

    private fun drainStartedActivities(): List<android.content.Intent> =
        generateSequence { shadowOf(app).nextStartedActivity }.toList()

    private fun only(): Notification {
        val all = notifications.allNotifications
        assertEquals(1, all.size)
        return all.single()
    }

    @Test fun styleIsDiscreetByDefaultAndPersists() = runBlocking {
        val styles = store.styles.first()
        assertEquals(ReminderCatalog.DEFAULTS.map { it.id }.toSet(), styles.keys)
        assertTrue(styles.values.all { it == ReminderStyle.DISCREET })
        assertTrue(store.noticeStyles.first().values.all { it == ReminderStyle.DISCREET })
        assertEquals(setOf("novena_day", "rosary_evening", "examen_night", "plan_day"), store.noticeStyles.first().keys)

        store.setStyle("coronilla", ReminderStyle.INTRUSIVE)
        store.setNoticeStyle("novena_day", ReminderStyle.INTRUSIVE)
        assertEquals(ReminderStyle.INTRUSIVE, store.styles.first()["coronilla"])
        assertEquals(ReminderStyle.DISCREET, store.styles.first()["angelus_midday"])
        assertEquals(ReminderStyle.INTRUSIVE, store.noticeStyles.first()["novena_day"])
        store.setStyle("coronilla", ReminderStyle.DISCREET)
        assertEquals(ReminderStyle.DISCREET, store.styles.first()["coronilla"])
        assertEquals(ReminderStyle.DISCREET, ReminderStyle.fromId("unknown"))
    }

    @Test fun discreetFirePostsTheUsualNotificationAndOpensNoWindow() = runBlocking {
        ShadowSettings.setCanDrawOverlays(true) // Even with the permission, discreet never opens the window.
        assertTrue(ReminderScheduler.deliver(app, "coronilla", "es", store))
        assertTrue(drainStartedActivities().none { it.component?.className == PrayerAlertActivity::class.java.name })
        val posted = only()
        assertEquals(REMINDER_CHANNEL_ID, posted.channelId)
        assertNull(posted.fullScreenIntent)
        assertEquals("Coronilla de la Divina Misericordia", posted.extras.getString(Notification.EXTRA_TITLE))
        assertEquals("Es hora de la Coronilla.", posted.extras.getCharSequence(Notification.EXTRA_TEXT).toString())
        val open = shadowOf(posted.contentIntent).savedIntent
        assertEquals(ReminderScheduler.ACTION_OPEN_REMINDER, open.action)
        assertEquals("coronilla", open.getStringExtra(ReminderScheduler.EXTRA_ID))
        assertNotNull(notifications.getNotification("coronilla".hashCode()))
    }

    @Test fun intrusiveWithOverlayPermissionOpensTheWindowAndKeepsANotification() = runBlocking {
        ShadowSettings.setCanDrawOverlays(true)
        store.setStyle("coronilla", ReminderStyle.INTRUSIVE)
        assertTrue(ReminderScheduler.deliver(app, "coronilla", "en", store))
        val window = drainStartedActivities().single { it.component?.className == PrayerAlertActivity::class.java.name }
        assertEquals("coronilla", window.getStringExtra(ReminderScheduler.EXTRA_ID))
        assertEquals("Divine Mercy Chaplet", window.getStringExtra(ReminderScheduler.EXTRA_TITLE))
        assertEquals("en", window.getStringExtra(ReminderScheduler.EXTRA_LANG))
        assertFalse(window.getStringExtra(PrayerAlerts.EXTRA_TIME).isNullOrBlank())
        assertEquals("coronilla", window.getStringExtra(PrayerAlerts.EXTRA_OPEN_ID))
        val posted = only()
        // The window is up: the ordinary notification beside it, with no second full-screen request.
        assertEquals(REMINDER_CHANNEL_ID, posted.channelId)
        assertNull(posted.fullScreenIntent)
    }

    @Test fun intrusiveWithoutOverlayPermissionPostsAFullScreenNotification() = runBlocking {
        ShadowSettings.setCanDrawOverlays(false)
        store.setStyle("angelus_morning", ReminderStyle.INTRUSIVE)
        store.setEnabled("angelus_morning", true)
        assertTrue(ReminderScheduler.deliver(app, "angelus_morning", "pt", store))
        assertTrue(drainStartedActivities().none { it.component?.className == PrayerAlertActivity::class.java.name })
        val posted = only()
        assertEquals(PRAYER_ALERT_CHANNEL_ID, posted.channelId)
        assertNotNull(posted.fullScreenIntent)
        val window = shadowOf(posted.fullScreenIntent).savedIntent
        assertEquals(PrayerAlertActivity::class.java.name, window.component?.className)
        assertEquals("angelus_morning", window.getStringExtra(ReminderScheduler.EXTRA_ID))
        val open = shadowOf(posted.contentIntent).savedIntent
        assertEquals(ReminderScheduler.ACTION_OPEN_REMINDER, open.action)
        assertEquals("angelus_morning", open.getStringExtra(ReminderScheduler.EXTRA_ID))
        val manager = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        assertEquals(NotificationManager.IMPORTANCE_HIGH, manager.getNotificationChannel(PRAYER_ALERT_CHANNEL_ID).importance)
    }

    @Test fun switchedOffReminderDeliversNothing() = runBlocking {
        store.setStyle("rosary", ReminderStyle.INTRUSIVE) // The Rosary is off by default.
        assertFalse(ReminderScheduler.deliver(app, "rosary", "es", store))
        assertTrue(notifications.allNotifications.isEmpty())
    }

    @Test fun noticeAlertOpensItsOwnDestination() {
        val openId = com.example.data.notices.NoticeScheduler.openId("rosary_evening", "ROSARY")
        val shown = PrayerAlerts.present(app, "rosary_evening", "Rosario de la tarde", "20:00", "Reza el Rosario.", "es",
            openId = openId, notificationId = "notice_rosary_evening".hashCode())
        assertEquals(PrayerAlerts.Shown.FULL_SCREEN_NOTIFICATION, shown)
        val posted = notifications.getNotification("notice_rosary_evening".hashCode())
        assertEquals(openId, shadowOf(posted.contentIntent).savedIntent.getStringExtra(ReminderScheduler.EXTRA_ID))
        assertEquals(openId, shadowOf(posted.fullScreenIntent).savedIntent.getStringExtra(PrayerAlerts.EXTRA_OPEN_ID))
    }

    @Test fun rosaryReminderIsInTheCatalogOffAtEightInTheEvening() = runBlocking {
        val rosary = ReminderCatalog.byId("rosary")!!
        assertEquals(20, rosary.defaultHour)
        assertEquals(0, rosary.defaultMinute)
        assertEquals("Santo Rosario", rosary.title("es"))
        assertEquals("Holy Rosary", rosary.title("en"))
        assertEquals("Santo Rosário", rosary.title("pt"))
        assertFalse(store.reminders.first().getValue("rosary").enabled)
    }

    @Test fun everySupportingLineHasASourceAndTheVersesMatchTheBundledBibles() {
        for (lang in listOf("es", "en", "pt")) {
            for (id in ReminderCatalog.DEFAULTS.map { it.id } + listOf("novena_day", "rosary_evening", "examen_night", "plan_day")) {
                val line = PrayerAlertContent.lineFor(id, lang)
                assertNotNull("$id/$lang", line)
                assertTrue(line!!.text.isNotBlank() && line.source.isNotBlank())
                assertTrue(app.assets.list("heroes")!!.contains(PrayerAlertContent.backgroundFor(id).removePrefix("heroes/")))
            }
            assertNull(PrayerAlertContent.lineFor("sunday_mass", lang))
            val raw = app.assets.open("bible/bible_$lang.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
            for (verse in PrayerAlertContent.VERSES) {
                val text = verse.text(AppLanguage.fromCode(lang))
                val escaped = text.replace("\\", "\\\\").replace("\"", "\\\"")
                assertTrue("${verse.book} ${verse.chapter}:${verse.verse} ($lang) must be the bundled text", raw.contains("\"$escaped\""))
            }
        }
        assertTrue(PrayerAlertContent.lineFor("coronilla", "es")!!.source.contains("687"))
    }

    @Test fun windowShowsTitleTimeLineAndBothButtonsInEachLanguage() {
        var language by androidx.compose.runtime.mutableStateOf(AppLanguage.ES)
        var opened = 0
        var closed = 0
        compose.setContent {
            SanctaFidesTheme(designLanguage = DesignLanguage.CATHOLIC1.id, darkModeSetting = "DARK") {
                val model = PrayerAlertModel("coronilla", ReminderCatalog.byId("coronilla")!!.title(language.code), "3:00 PM",
                    ReminderCatalog.byId("coronilla")!!.body(language.code), language, "coronilla", "coronilla".hashCode())
                PrayerAlertScreen(model, onClose = { closed++ }, onOpenPrayer = { opened++ })
            }
        }
        val expected = mapOf(
            AppLanguage.ES to Triple("Coronilla de la Divina Misericordia", "Ir a la oración", "Cerrar"),
            AppLanguage.EN to Triple("Divine Mercy Chaplet", "Go to the prayer", "Close"),
            AppLanguage.PT to Triple("Terço da Divina Misericórdia", "Ir para a oração", "Fechar"),
        )
        for ((lang, words) in expected) {
            language = lang
            compose.waitForIdle()
            compose.onNodeWithText(words.first).assertIsDisplayed()
            compose.onNodeWithTag("prayer_alert_time").assertIsDisplayed()
            compose.onNodeWithTag("prayer_alert_source").performScrollTo()
            compose.onNodeWithText(words.second).performScrollTo().assertIsDisplayed()
            compose.onNodeWithText(words.third).performScrollTo().assertIsDisplayed()
        }
        compose.onNodeWithTag("prayer_alert_open").performScrollTo().performClick()
        compose.onNodeWithTag("prayer_alert_close").performScrollTo().performClick()
        assertEquals(1, opened)
        assertEquals(1, closed)
    }

    @Test fun goToThePrayerOpensTheAppOnThatPrayerAndTakesTheNotificationAway() {
        val notificationId = "coronilla".hashCode()
        val shown = PrayerAlerts.present(app, "coronilla", "Coronilla de la Divina Misericordia", "15:00", "Es hora de la Coronilla.", "es")
        assertEquals(PrayerAlerts.Shown.FULL_SCREEN_NOTIFICATION, shown)
        assertNotNull(notifications.getNotification(notificationId))
        val intent = PrayerAlerts.alertIntent(app, "coronilla", "Coronilla de la Divina Misericordia", "15:00", "Es hora de la Coronilla.", "es")
        val controller = Robolectric.buildActivity(PrayerAlertActivity::class.java, intent).setup()
        shadowOf(Looper.getMainLooper()).idle()
        val activity = controller.get()
        drainStartedActivities()
        activity.openPrayerForTest()
        val started = shadowOf(activity).nextStartedActivity
        assertEquals(MainActivity::class.java.name, started.component?.className)
        assertEquals(ReminderScheduler.ACTION_OPEN_REMINDER, started.action)
        assertEquals("coronilla", started.getStringExtra(ReminderScheduler.EXTRA_ID))
        assertTrue(activity.isFinishing)
        assertNull(notifications.getNotification(notificationId))
        controller.pause().stop().destroy()
    }

    @Test fun windowWithoutItsExtrasClosesAtOnce() {
        val controller = Robolectric.buildActivity(PrayerAlertActivity::class.java,
            android.content.Intent(app, PrayerAlertActivity::class.java)).create()
        assertTrue(controller.get().isFinishing)
    }
}
