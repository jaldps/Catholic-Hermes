package com.example.data.reminders

import com.example.data.diagnostics.LogEvent
import com.example.data.diagnostics.AppLog
import com.example.data.diagnostics.StartupTrace
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.CancellationException
import java.util.Calendar
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

const val REMINDER_CHANNEL_ID = "devotion_reminders"

object ReminderScheduler {
    private val schedulerScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    /** One reconciliation at a time; internal so a test can hold a pass inside [scheduleEnabled]. */
    internal val reconciliation = Mutex()
    private val _schedulingError = MutableStateFlow(false)
    val schedulingError = _schedulingError.asStateFlow()

    const val ACTION_OPEN_REMINDER = "com.example.action.OPEN_REMINDER"
    const val ACTION_FIRE = "com.example.action.REMINDER_FIRE"
    const val EXTRA_ID = "reminder_id"
    const val EXTRA_TITLE = "reminder_title"
    const val EXTRA_BODY = "reminder_body"
    const val EXTRA_LANG = "reminder_lang"

    /**
     * The explicit MainActivity intent a reminder opens; the ID is resolved against ReminderCatalog in the UI. The
     * full-screen prayer alert starts this same intent from its «Ir a la oración» button.
     */
    fun openIntent(context: Context, reminderId: String? = null): Intent =
        Intent(context, com.example.MainActivity::class.java).apply {
            action = ACTION_OPEN_REMINDER
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            reminderId?.let { putExtra(EXTRA_ID, it) }
        }

    /** Explicit immutable activity intent around [openIntent]. */
    fun contentIntent(context: Context, reminderId: String? = null): PendingIntent = PendingIntent.getActivity(
        context,
        reminderId?.hashCode() ?: 0,
        openIntent(context, reminderId),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    /**
     * The ordinary reminder notification, exactly as reminders have always looked (the discreet style). Also posted
     * by [com.example.ui.alerts.PrayerAlerts] beside a full-screen window that already opened.
     */
    fun discreetNotification(context: Context, reminderId: String, title: String, body: String): android.app.Notification {
        ensureChannel(context)
        return NotificationCompat.Builder(context, REMINDER_CHANNEL_ID)
            .setSmallIcon(com.example.R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(contentIntent(context, reminderId))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
    }

    /**
     * A daily reminder's alarm went off: chain the next occurrence first, so a refused notification cannot interrupt
     * it, then deliver it in the person's chosen style. Returns false when nothing was due (unknown or switched off).
     */
    internal suspend fun deliver(app: Context, id: String, language: String, store: ReminderStore = ReminderStore(app)): Boolean {
        val reminder = ReminderCatalog.byId(id) ?: return false
        val pref = store.reminders.first()[id] ?: return false
        if (!pref.enabled) return false
        schedule(app, reminder, pref.hour, pref.minute, language)
        val title = reminder.title(language)
        val body = reminder.body(language)
        val style = runCatching { store.styles.first()[id] }.getOrNull() ?: ReminderStyle.DISCREET
        if (style == ReminderStyle.INTRUSIVE) {
            val timeLabel = com.example.ui.alerts.PrayerAlerts.timeLabel(app, pref.hour, pref.minute, language)
            com.example.ui.alerts.PrayerAlerts.present(app, id, title, timeLabel, body, language)
            return true
        }
        try {
            NotificationManagerCompat.from(app).notify(id.hashCode(), discreetNotification(app, id, title, body))
        } catch (_: SecurityException) {
            // Notification permission can be declined independently of reminders.
        }
        return true
    }

    private fun intentFor(context: Context, reminder: DevotionReminder, language: String): Intent =
        Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_FIRE
            putExtra(EXTRA_ID, reminder.id)
            putExtra(EXTRA_TITLE, reminder.title(language))
            putExtra(EXTRA_BODY, reminder.body(language))
            putExtra(EXTRA_LANG, language)
        }

    private fun pendingFor(context: Context, reminder: DevotionReminder, language: String): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            reminder.id.hashCode(),
            intentFor(context, reminder, language),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

    /** Next local trigger strictly after [now] for [hour]:[minute]. */
    fun nextTriggerMillis(hour: Int, minute: Int, now: Calendar = Calendar.getInstance()): Long {
        require(hour in 0..23 && minute in 0..59) { "Invalid reminder time" }
        val c = (now.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= now.timeInMillis) add(Calendar.DAY_OF_YEAR, 1)
        }
        return c.timeInMillis
    }

    fun schedule(context: Context, reminder: DevotionReminder, hour: Int, minute: Int, language: String) {
        setAlarm(context, nextTriggerMillis(hour, minute), pendingFor(context, reminder, language))
    }

    /** Exact while-idle alarm when the system allows it, otherwise the inexact fallback (shared with notices). */
    fun setAlarm(context: Context, trigger: Long, pi: PendingIntent) {
        val alarms = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarms.canScheduleExactAlarms()) {
                alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pi)
            } else {
                alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pi)
            }
        } catch (e: SecurityException) {
            AppLog.failure(LogEvent.REMINDER_EXACT,e)
            alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pi)
        }
    }

    fun cancel(context: Context, reminder: DevotionReminder, language: String) {
        val alarms = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarms.cancel(pendingFor(context, reminder, language))
    }

    /**
     * Reschedules every enabled reminder from the store (app start, boot,
     * language change…). Called at app start too, so the reminders that are
     * ON by default (midday Angelus, Chaplet) really ring on a fresh install
     * instead of only after a reboot or a manual toggle. Idempotent: each
     * reminder owns one PendingIntent, which FLAG_UPDATE_CURRENT replaces.
     */
    fun rescheduleAll(context: Context, language: String) {
        val app = context.applicationContext
        StartupTrace.count(StartupTrace.Count.RESCHEDULE_REQUESTS)
        if (!coalesceRequests) {
            schedulerScope.launch { reconcile(app, language) }
            return
        }
        pendingLanguage.set(language)
        val run = Runnable {
            schedulerScope.launch {
                requestRuns.withLock {
                    // Taken only once the previous pass has finished: a pass that starts after a request
                    // reads the stores after it, so it satisfies that request and any made before it.
                    val latest = pendingLanguage.getAndSet(null)
                    if (latest == null) StartupTrace.count(StartupTrace.Count.RESCHEDULE_COALESCED)
                    else reconcile(app, latest)
                }
            }
        }
        // On the main thread the pass starts once the current message ends: one resume asks twice (the
        // activity, then the Reminders screen's lifecycle observer) within the same message.
        if (Looper.myLooper() == Looper.getMainLooper()) mainHandler.post(run) else run.run()
    }

    /**
     * Requests made in the same main-thread message (one resume: the activity and the Reminders screen's
     * own resume observer), or while a pass runs, share the next full pass instead of repeating it. Every
     * request is still followed by a pass that starts after it, in the latest language. False restores one
     * pass per request, started at once (in-memory switch, performance plan F2A).
     */
    @Volatile var coalesceRequests: Boolean = true
    internal val requestRuns = Mutex()
    private val pendingLanguage = java.util.concurrent.atomic.AtomicReference<String?>(null)
    private val mainHandler by lazy { Handler(Looper.getMainLooper()) }

    private suspend fun reconcile(app: Context, language: String) {
        try { withTimeout(15_000) { StartupTrace.span(StartupTrace.Span.RESCHEDULE) {
            scheduleEnabled(app, language); com.example.data.notices.NoticeScheduler.scheduleEnabled(app)
            com.example.data.notices.MercyNovenaInvitation.reconcileQuietly(app)
        } } }
        catch (cancelled: kotlinx.coroutines.TimeoutCancellationException) { _schedulingError.value = true }
        catch (cancelled: CancellationException) { throw cancelled }
        catch (e: Exception) { AppLog.failure(LogEvent.REMINDER_SCHEDULE,e);_schedulingError.value = true }
    }

    /** Schedules every enabled reminder now; returns how many were scheduled. */
    suspend fun scheduleEnabled(context: Context, language: String, store: ReminderStore = ReminderStore(context.applicationContext)): Int = reconciliation.withLock {
        val app = context.applicationContext
        var scheduled = 0
        val snapshot = store.reminderSnapshot.first()
        val preferences = snapshot.reminders
        if (!snapshot.available) {
            _schedulingError.value = true
            throw java.io.IOException("Reminder preferences unavailable")
        }
        for ((id, pref) in preferences) {
            val reminder = ReminderCatalog.byId(id) ?: continue
            if (pref.enabled) {
                schedule(app, reminder, pref.hour, pref.minute, language)
                scheduled++
            } else {
                cancel(app, reminder, language)
            }
        }
        _schedulingError.value = false
        scheduled
    }

    fun notificationsAvailable(context: Context): Boolean {
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (manager.getNotificationChannel(REMINDER_CHANNEL_ID)?.importance == NotificationManager.IMPORTANCE_NONE) return false
        }
        return true
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (manager.getNotificationChannel(REMINDER_CHANNEL_ID) == null) {
                manager.createNotificationChannel(
                    NotificationChannel(
                        REMINDER_CHANNEL_ID,
                        "Recordatorios de oración",
                        NotificationManager.IMPORTANCE_DEFAULT,
                    ).apply { description = "Ángelus, coronilla, oraciones y lecturas" },
                )
            }
        }
    }

    /**
     * Fires an immediate notification on the reminder channel so the user can
     * verify the channel and POST_NOTIFICATIONS on device without waiting for
     * the next exact alarm. Returns false when the system refuses the post
     * (permission not granted on Android 13+).
     */
    fun sendTestNotification(context: Context, title: String, body: String): Boolean {
        ensureChannel(context)
        if (!notificationsAvailable(context)) return false
        val notification = NotificationCompat.Builder(context, REMINDER_CHANNEL_ID)
            .setSmallIcon(com.example.R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(contentIntent(context))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        return try {
            NotificationManagerCompat.from(context).notify("test".hashCode(), notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }
}

/** Broadcast work stays within Android's receiver window, including DataStore reads. */
private fun BroadcastReceiver.finishAsync(work: suspend () -> Unit) {
    val pending = goAsync()
    CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
        try {
            withTimeout(8_000) { work() }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            // A failed alarm is retried by the next app start/system reschedule.
        } finally {
            pending.finish()
        }
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == com.example.data.notices.NoticeScheduler.ACTION_NOTICE_FIRE) {
            val app = context.applicationContext
            val type = intent.getStringExtra(com.example.data.notices.NoticeScheduler.EXTRA_NOTICE_TYPE)
            val day = intent.getLongExtra(com.example.data.notices.NoticeScheduler.EXTRA_NOTICE_DAY, Long.MIN_VALUE)
            finishAsync { com.example.data.notices.NoticeScheduler.onFire(app, type, day) }
            return
        }
        if (intent?.action == com.example.data.notices.MercyNovenaInvitation.ACTION_FIRE) {
            val app = context.applicationContext
            val day = intent.getLongExtra(com.example.data.notices.MercyNovenaInvitation.EXTRA_DAY, Long.MIN_VALUE)
            finishAsync { com.example.data.notices.MercyNovenaInvitation.onFire(app, day) }
            return
        }
        if (intent?.action != ReminderScheduler.ACTION_FIRE) return
        val id = intent.getStringExtra(ReminderScheduler.EXTRA_ID) ?: return
        if (ReminderCatalog.byId(id) == null) return
        val app = context.applicationContext
        val language = intent.getStringExtra(ReminderScheduler.EXTRA_LANG) ?: "es"
        finishAsync { ReminderScheduler.deliver(app, id, language) }
    }
}

class ReminderBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action !in setOf(Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_TIME_CHANGED,
                Intent.ACTION_TIMEZONE_CHANGED, Intent.ACTION_MY_PACKAGE_REPLACED, Intent.ACTION_LOCALE_CHANGED,
                "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED")) return
        val app = context.applicationContext
        // Widgets show the day: a new clock, zone or locale redraws them at once (no-op when none is placed).
        com.example.widget.AppWidgets.refreshAll(app)
        finishAsync {
            val language = com.example.data.prefs.UserPreferencesStore(app).preferences.first().language.code
            // Await the actual scheduling; a nested fire-and-forget job would outlive goAsync.
            try { ReminderScheduler.scheduleEnabled(app, language) }
            finally {
                try { com.example.data.notices.NoticeScheduler.scheduleEnabled(app) }
                finally { com.example.data.notices.MercyNovenaInvitation.reconcileQuietly(app) }
            }
        }
    }
}
