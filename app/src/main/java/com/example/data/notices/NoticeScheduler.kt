package com.example.data.notices

import android.app.AlarmManager
import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.data.diagnostics.AppLog
import com.example.data.diagnostics.LogEvent
import com.example.data.liturgy.CalendarDate
import com.example.data.models.AppLanguage
import com.example.data.prefs.UserPreferencesStore
import com.example.data.practices.FirstMonthPractice
import com.example.data.practices.FirstMonthSeries
import com.example.data.reminders.REMINDER_CHANNEL_ID
import com.example.data.reminders.ReminderReceiver
import com.example.data.reminders.ReminderScheduler
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.Calendar

/**
 * Liturgical notices on top of the reminder machinery: the same receiver, channel, exact-alarm fallback and activity
 * intent as the daily reminders. Each [NoticeType] owns exactly one PendingIntent, so there is never more than one
 * pending alarm per type; scheduling again replaces it. The alarm carries only the type and the day it was meant for:
 * the text is chosen when it fires, from the current language, transfer rules and progress.
 */
object NoticeScheduler {
    const val ACTION_NOTICE_FIRE = "com.example.action.NOTICE_FIRE"
    const val EXTRA_NOTICE_TYPE = "notice_type"
    const val EXTRA_NOTICE_DAY = "notice_epoch_day"
    /** Prefix of the reminder id a notice tap hands to MainActivity: `notice:<type>:<AppDestination>`. */
    const val OPEN_PREFIX = "notice:"

    private val reconciliation = Mutex()

    /** Read only the valid, local progress needed to decide whether an eve notice is due. */
    private suspend fun monthlySeries(app: Context): Map<FirstMonthPractice, FirstMonthSeries> {
        val snapshot = UserPreferencesStore(app).firstMonthSeries.first()
        if (!snapshot.storageAvailable) throw java.io.IOException("Monthly devotion progress unavailable")
        return snapshot.series.filterKeys(snapshot::available)
    }

    fun openId(source: String, action: String) = "$OPEN_PREFIX$source:$action"

    private const val NOVENA_LINK = "novena/"

    /**
     * `notice:<source>:novena/<id>/<day>:PRAYERS`: opens that novena on that real day, without marking it. The last part
     * stays a destination, so anything that does not know the novena part still opens Prayers.
     */
    fun novenaOpenId(source: String, target: NovenaTarget) = openId("$source:$NOVENA_LINK${target.id}/${target.day}", "PRAYERS")

    /** The novena and real day named by a [novenaOpenId], or null for any other id. */
    fun novenaTargetOf(reminderId: String?): NovenaTarget? {
        if (reminderId == null || !reminderId.startsWith(OPEN_PREFIX)) return null
        val part = reminderId.split(':').firstOrNull { it.startsWith(NOVENA_LINK) } ?: return null
        val pieces = part.removePrefix(NOVENA_LINK).split('/')
        if (pieces.size != 2 || pieces[0].isBlank()) return null
        return pieces[1].toIntOrNull()?.let { NovenaTarget(pieces[0], it) }
    }

    /** What tapping [message] opens: the novena's real day when it names one, else its destination. */
    fun openIdOf(message: NoticeMessage): String =
        message.novena?.let { novenaOpenId(message.type.id, it) } ?: openId(message.type.id, message.action)

    /**
     * What the lock screen may show of a notice's notification. The novena notice names the one a novena is prayed to
     * (never an intention, see [NovenaRecipient]); locked, its notification shows only the title («Novena: día 3»).
     */
    internal fun lockScreenTitle(message: NoticeMessage): String? =
        message.title.takeIf { message.type == NoticeType.NOVENA_DAY }

    /** The destination named by an [openId], or null for any other reminder id. */
    fun actionOf(reminderId: String?): String? =
        reminderId?.takeIf { it.startsWith(OPEN_PREFIX) }?.substringAfterLast(':')?.takeIf { it.isNotBlank() }

    private fun requestCode(type: NoticeType) = "notice_${type.id}".hashCode()

    internal fun pendingFor(context: Context, type: NoticeType, epochDay: Long?): PendingIntent = PendingIntent.getBroadcast(
        context, requestCode(type),
        Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_NOTICE_FIRE
            putExtra(EXTRA_NOTICE_TYPE, type.id)
            epochDay?.let { putExtra(EXTRA_NOTICE_DAY, it) }
        },
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    fun dateOf(calendar: Calendar) = CalendarDate(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH) + 1, calendar.get(Calendar.DAY_OF_MONTH))

    fun triggerMillis(date: CalendarDate, hour: Int, minute: Int, zone: java.util.TimeZone = java.util.TimeZone.getDefault()): Long =
        Calendar.getInstance(zone).apply {
            clear()
            set(date.year, date.month - 1, date.day, hour, minute, 0)
        }.timeInMillis

    /** The next moment strictly after [now] at which [type] has something to say, or null within the horizon. */
    fun nextTrigger(type: NoticeType, pref: NoticePref, notices: Notices, context: NoticeContext, now: Calendar): Pair<CalendarDate, Long>? {
        var from = dateOf(now)
        repeat(3) {
            val date = NoticeSelector.nextOccurrence(type, from, notices, context) ?: return null
            val millis = triggerMillis(date, pref.hour, pref.minute, now.timeZone)
            if (millis > now.timeInMillis) return date to millis
            from = date.plusDays(1)
        }
        return null
    }

    fun cancel(context: Context, type: NoticeType) {
        val alarms = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pending = pendingFor(context, type, null)
        alarms.cancel(pending)
        pending.cancel()
    }

    /**
     * Brings the alarms in line with the stored choices: one alarm per enabled type at its next occurrence, none for
     * the rest. Returns how many are pending. Unreadable choices leave existing alarms untouched.
     */
    suspend fun scheduleEnabled(
        context: Context,
        store: NoticeStore = NoticeStore(context.applicationContext),
        now: Calendar = Calendar.getInstance(),
        catalog: NoticesCatalog = NoticesCatalog.default
    ): Int = scheduleEnabled(context, store, now, catalog, ::monthlySeries)

    internal suspend fun scheduleEnabled(
        context: Context,
        store: NoticeStore,
        now: Calendar,
        catalog: NoticesCatalog,
        readMonthlySeries: suspend (Context) -> Map<FirstMonthPractice, FirstMonthSeries>
    ): Int = reconciliation.withLock {
        val app = context.applicationContext
        val settings = store.settings.first()
        if (!settings.available) throw java.io.IOException("Notice preferences unavailable")
        val notices = catalog.load()
        val rules = if (settings.anyEnabled) runCatching { UserPreferencesStore(app).preferences.first().calendarRules }
            .getOrDefault(com.example.data.liturgy.CalendarRules()) else com.example.data.liturgy.CalendarRules()
        val noticeContext = NoticeContext(rules, settings.obligationDays, obligationFollowTransfer = settings.obligationFollowTransfer,
            fridayPenance = settings.fridayPenance,
            firstMonthSeries = if (settings.pref(NoticeType.FIRST_FRIDAY_SATURDAY).enabled) {
                runCatching { readMonthlySeries(app) }.getOrElse { error ->
                    if (error is kotlinx.coroutines.CancellationException) throw error
                    AppLog.failure(LogEvent.REMINDER_SCHEDULE, error)
                    emptyMap()
                }
            } else emptyMap(), massDays = settings.massDays)
        var scheduled = 0
        for (type in NoticeType.entries) {
            val pref = settings.pref(type)
            val next = if (pref.enabled && notices != null) nextTrigger(type, pref, notices, noticeContext, now) else null
            if (next == null) cancel(app, type)
            else {
                ReminderScheduler.setAlarm(app, next.second, pendingFor(app, type, next.first.toEpochDay()))
                scheduled++
            }
        }
        scheduled
    }

    fun buildNotification(context: Context, message: NoticeMessage, onlyAlertOnce: Boolean = false): Notification {
        ReminderScheduler.ensureChannel(context)
        return NotificationCompat.Builder(context, REMINDER_CHANNEL_ID)
            .setOnlyAlertOnce(onlyAlertOnce)
            .setSmallIcon(com.example.R.drawable.ic_notification)
            .setContentTitle(message.title)
            .setContentText(message.body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message.body))
            .setContentIntent(ReminderScheduler.contentIntent(context, openIdOf(message)))
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .apply { lockScreenTitle(message)?.let { privateOnLockScreen(context, REMINDER_CHANNEL_ID, it) } }
            .build()
    }

    /** Locked, the notification shows [title] alone; unlocked, everything. */
    internal fun NotificationCompat.Builder.privateOnLockScreen(context: Context, channel: String, title: String): NotificationCompat.Builder =
        setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setPublicVersion(NotificationCompat.Builder(context, channel)
                .setSmallIcon(com.example.R.drawable.ic_notification)
                .setContentTitle(title)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .build())

    /**
     * A notice alarm went off: chain the next one first, then post today's text if there is one. An alarm delivered on
     * another day than it was meant for (a long doze, a clock change) is stale and only reschedules.
     */
    suspend fun onFire(context: Context, typeId: String?, epochDay: Long, now: Calendar = Calendar.getInstance()) {
        val app = context.applicationContext
        val type = NoticeType.byId(typeId) ?: return
        val settings = NoticeStore(app).settings.first()
        if (!settings.available || !settings.pref(type).enabled) return
        try { scheduleEnabled(app, now = (now.clone() as Calendar).apply { add(Calendar.MINUTE, 1) }) }
        catch (e: Exception) { AppLog.failure(LogEvent.REMINDER_SCHEDULE, e) }
        val today = dateOf(now)
        if (epochDay != today.toEpochDay()) return
        val notices = NoticesCatalog.default.load() ?: return
        val prefs = runCatching { UserPreferencesStore(app).preferences.first() }.getOrNull()
        val language = prefs?.language ?: AppLanguage.fromCode("")
        val noticeContext = noticeContextFor(app, type, today, settings, prefs)
        val message = NoticeSelector.select(type, today, notices, noticeContext, language) ?: return
        if (type.offersFullScreen && styleOf(app, type) == com.example.data.reminders.ReminderStyle.INTRUSIVE) {
            val pref = settings.pref(type)
            com.example.ui.alerts.PrayerAlerts.present(
                app, type.id, message.title,
                com.example.ui.alerts.PrayerAlerts.timeLabel(app, pref.hour, pref.minute, language.code),
                message.body, language.code,
                openId = openIdOf(message),
                notificationId = requestCode(type),
                lockScreenTitle = lockScreenTitle(message)
            )
            return
        }
        try { NotificationManagerCompat.from(app).notify(requestCode(type), buildNotification(app, message)) }
        catch (_: SecurityException) { /* Notifications can be declined independently. */ }
    }

    private suspend fun noticeContextFor(
        app: Context, type: NoticeType, today: CalendarDate, settings: NoticeSettings, prefs: com.example.data.prefs.UserPreferences?
    ): NoticeContext {
        val progress = if (type == NoticeType.NOVENA_DAY || type == NoticeType.PLAN_DAY)
            NoticeProgress.load(app, today = java.time.LocalDate.ofEpochDay(today.toEpochDay())) else null
        return NoticeContext(prefs?.calendarRules ?: com.example.data.liturgy.CalendarRules(), settings.obligationDays,
            progress?.novenaNotice, progress?.planNotice, settings.obligationFollowTransfer, settings.fridayPenance,
            if (type == NoticeType.FIRST_FRIDAY_SATURDAY) monthlySeries(app) else emptyMap(), settings.massDays)
    }

    /**
     * A02: a novena day was marked or unmarked. If today's novena notice is still in the shade, it is chosen again from
     * the new progress: it disappears when no novena still needs today's day, or names the next one that does, without
     * sounding again and without the full-screen window. A notice that was already dismissed stays dismissed.
     */
    suspend fun refreshPostedNovenaNotice(context: Context, now: Calendar = Calendar.getInstance()) {
        val app = context.applicationContext
        val id = requestCode(NoticeType.NOVENA_DAY)
        val manager = app.getSystemService(android.app.NotificationManager::class.java) ?: return
        val posted = runCatching { manager.activeNotifications.any { it.id == id } }.getOrDefault(false)
        if (!posted) return
        val today = dateOf(now)
        val settings = NoticeStore(app).settings.first()
        val prefs = runCatching { UserPreferencesStore(app).preferences.first() }.getOrNull()
        val language = prefs?.language ?: AppLanguage.fromCode("")
        val message = NoticesCatalog.default.load()?.let { notices ->
            NoticeSelector.select(NoticeType.NOVENA_DAY, today, notices, noticeContextFor(app, NoticeType.NOVENA_DAY, today, settings, prefs), language)
        }
        try {
            if (message == null) NotificationManagerCompat.from(app).cancel(id)
            else NotificationManagerCompat.from(app).notify(id, buildNotification(app, message, onlyAlertOnce = true))
        } catch (_: SecurityException) { /* Notifications can be declined independently. */ }
    }

    /** The chosen style of a devotion notice; an unreadable choice is the discreet notification. */
    private suspend fun styleOf(app: Context, type: NoticeType): com.example.data.reminders.ReminderStyle =
        runCatching { com.example.data.reminders.ReminderStore(app).noticeStyles.first()[type.id] }.getOrNull()
            ?: com.example.data.reminders.ReminderStyle.DISCREET
}
