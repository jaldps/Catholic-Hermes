package com.example.ui.alerts

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.data.diagnostics.AppLog
import com.example.data.diagnostics.LogEvent
import com.example.data.models.AppLanguage
import com.example.data.reminders.ReminderScheduler

const val PRAYER_ALERT_CHANNEL_ID = "prayer_alerts"

/**
 * Delivers a reminder in the intrusive style: a full-screen window ([PrayerAlertActivity]) over everything until the
 * person closes it. Only used for reminders and devotion notices whose style the person set to intrusive; the
 * discreet style never reaches this object.
 *
 * 1. With «Mostrar sobre otras apps» (SYSTEM_ALERT_WINDOW) granted, the window opens at once, even over another app:
 *    that permission exempts the app from Android's limits on starting activities from the background. The ordinary
 *    reminder notification is posted beside it, so nothing is lost if the window is closed by accident.
 * 2. Otherwise a high-importance notification on its own channel carries a full-screen intent: with the screen off
 *    or locked Android opens the window; with the phone in use it shows as a heads-up that opens the window on a tap.
 *    Tapping the notification body still opens the prayer, as every reminder does.
 */
object PrayerAlerts {
    const val EXTRA_TIME = "prayer_alert_time"
    const val EXTRA_OPEN_ID = "prayer_alert_open_id"
    const val EXTRA_NOTIFICATION_ID = "prayer_alert_notification_id"

    /** How the alert reached the person, for tests and the «Probar» button. */
    enum class Shown { WINDOW, FULL_SCREEN_NOTIFICATION, NOTHING }

    /** Whether the person granted «Mostrar sobre otras apps». */
    fun canDrawOverlays(context: Context): Boolean = runCatching { Settings.canDrawOverlays(context) }.getOrDefault(false)

    /** Whether these notices reach the person as notifications: the app's own permission, and this channel not silenced in Android. */
    fun canNotify(context: Context): Boolean = runCatching {
        val manager = NotificationManagerCompat.from(context)
        manager.areNotificationsEnabled() && manager.getNotificationChannelCompat(PRAYER_ALERT_CHANNEL_ID)?.importance != NotificationManagerCompat.IMPORTANCE_NONE
    }.getOrDefault(false)

    /**
     * Whether Android lets the app's notifications open a full-screen window (Android 14+ may deny it to apps that are
     * neither calls nor alarms). Always true before Android 14.
     */
    fun canUseFullScreenIntent(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) return true
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        return runCatching { manager.canUseFullScreenIntent() }.getOrDefault(true)
    }

    /** «6:00» or «6:00 AM», following the phone's 12/24-hour setting as the Reminders screen does. */
    fun timeLabel(context: Context, hour: Int, minute: Int, language: String): String =
        com.example.ui.components.TextFormat.clock(hour, minute, AppLanguage.fromCode(language),
            android.text.format.DateFormat.is24HourFormat(context))

    fun ensureChannel(context: Context, language: String = "es") {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            // Creating it again only renames it: the person's own choices for the channel stay.
            val lang = AppLanguage.fromCode(language)
            manager.createNotificationChannel(
                NotificationChannel(
                    PRAYER_ALERT_CHANNEL_ID,
                    when (lang) { AppLanguage.EN -> "Full-screen notices"; AppLanguage.PT -> "Avisos em tela cheia"; else -> "Avisos a pantalla completa" },
                    NotificationManager.IMPORTANCE_HIGH,
                ).apply {
                    description = when (lang) {
                        AppLanguage.EN -> "The prayer fills the screen, for the reminders you choose"
                        AppLanguage.PT -> "A oração ocupa a tela, para os lembretes que você escolher"
                        else -> "La oración ocupa la pantalla, para los recordatorios que elijas"
                    }
                },
            )
        }
    }

    /** The explicit intent of the window, with everything it shows. */
    fun alertIntent(
        context: Context,
        id: String,
        title: String,
        timeLabel: String,
        body: String,
        language: String,
        openId: String = id,
        notificationId: Int = id.hashCode(),
    ): Intent = Intent(context, PrayerAlertActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK
        putExtra(ReminderScheduler.EXTRA_ID, id)
        putExtra(ReminderScheduler.EXTRA_TITLE, title)
        putExtra(ReminderScheduler.EXTRA_BODY, body)
        putExtra(ReminderScheduler.EXTRA_LANG, language)
        putExtra(EXTRA_TIME, timeLabel)
        putExtra(EXTRA_OPEN_ID, openId)
        putExtra(EXTRA_NOTIFICATION_ID, notificationId)
    }

    /**
     * Shows the alert for [id] (a reminder id or a devotion notice id, which picks the background and the line).
     * [openId] is what «Ir a la oración» and the notification open ([ReminderScheduler.contentIntent]); for a notice
     * it is its `notice:<type>:<destination>` id. [notificationId] is the id the posted notification uses, so the
     * window can take it away when it is answered.
     */
    fun present(
        context: Context,
        id: String,
        title: String,
        timeLabel: String,
        body: String,
        language: String,
        openId: String = id,
        notificationId: Int = id.hashCode(),
        /** When set, the lock screen shows only this title of the notification (the novena notice). */
        lockScreenTitle: String? = null,
    ): Shown {
        val app = context.applicationContext
        val intent = alertIntent(app, id, title, timeLabel, body, language, openId, notificationId)
        val opened = canDrawOverlays(app) && try {
            app.startActivity(intent)
            true
        } catch (e: Exception) {
            AppLog.failure(LogEvent.REMINDER_SCHEDULE, e)
            false
        }
        // Always the high-priority notification with its full-screen intent: some systems (MIUI's «pop-up windows
        // while in background», for one) drop the direct start silently, and a repeat launch only reaches
        // onNewIntent of the singleTop window.
        val notification = run {
            ensureChannel(app, language)
            val fullScreen = PendingIntent.getActivity(
                app, notificationId, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            NotificationCompat.Builder(app, PRAYER_ALERT_CHANNEL_ID)
                .setSmallIcon(com.example.R.drawable.ic_notification)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setContentIntent(ReminderScheduler.contentIntent(app, openId))
                .setFullScreenIntent(fullScreen, true)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .apply {
                    if (lockScreenTitle != null) with(com.example.data.notices.NoticeScheduler) {
                        privateOnLockScreen(app, PRAYER_ALERT_CHANNEL_ID, lockScreenTitle)
                    }
                }
                .build()
        }
        try {
            NotificationManagerCompat.from(app).notify(notificationId, notification)
        } catch (_: SecurityException) {
            // Notifications can be declined independently; the window, when it opened, still stands.
        }
        return if (opened) Shown.WINDOW else if (canNotify(app)) Shown.FULL_SCREEN_NOTIFICATION else Shown.NOTHING
    }
}
