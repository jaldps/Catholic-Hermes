package com.example.data.notices

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.data.diagnostics.AppLog
import com.example.data.diagnostics.LogEvent
import com.example.data.liturgy.CalendarDate
import com.example.data.liturgy.LiturgicalCalendar
import com.example.data.models.AppLanguage
import com.example.data.models.LocalizedText
import com.example.data.prefs.UserPreferencesStore
import com.example.data.reminders.REMINDER_CHANNEL_ID
import com.example.data.reminders.ReminderReceiver
import com.example.data.reminders.ReminderScheduler
import com.example.data.reminders.ReminderStore
import com.example.data.local.SanctaFidesDatabase
import kotlinx.coroutines.flow.first
import java.util.Calendar

/**
 * A05 pilot: the private invitation to prepare for Divine Mercy Sunday with the Diary novena (St Faustina, Diary
 * 1209–1229, «It begins on Good Friday»). Only this novena; there is no generic rule for other novenas and no 54-day
 * cycle. The invitation is never a feast or a precept and never sounds by itself: it is shown on the Divine Mercy
 * celebration's page, and only the person's explicit choice stores a one-time reminder for that year's Good Friday,
 * which the same person can cancel. Nothing here marks, starts or changes novena progress.
 *
 * Window, from the Diary's own heading: day 1 is Good Friday (Easter − 2) and day 9 the Saturday of the Easter octave
 * (Easter + 6), the eve of the Second Sunday of Easter (Easter + 7). On Good Friday the Lord's Passion comes first.
 */
object MercyNovenaInvitation {
    const val NOVENA_ID = "novena-a-la-divina-misericordia"
    /** The prayer occasion whose page carries the invitation (C02 identity `divine_mercy`). */
    const val OCCASION_KEY = "divine_mercy"
    /** The general celebration it prepares for ([LiturgicalCalendar] key). */
    const val CELEBRATION_ID = "divine_mercy"
    const val REMIND_HOUR = 9
    const val REMIND_MINUTE = 0
    /** The novena's own length: progress older than this is a past cycle. */
    internal const val RECENT_DAYS = 9L

    const val ACTION_FIRE = "com.example.action.PREPARATION_FIRE"
    const val EXTRA_DAY = "preparation_epoch_day"
    /** Source part of the id a tap hands to MainActivity: `notice:preparation:novena/<id>/0:PRAYERS` (the overview). */
    const val OPEN_SOURCE = "preparation"

    data class Window(val start: CalendarDate, val lastDay: CalendarDate, val feast: CalendarDate)

    /** Where [today] stands in relation to the [Window] shown. */
    enum class Phase { BEFORE, GOOD_FRIDAY, UNDERWAY }

    fun windowOf(year: Int): Window {
        val easter = LiturgicalCalendar.easter(year)
        return Window(LiturgicalCalendar.goodFriday(year), easter.plusDays(6), easter.plusDays(7))
    }

    /** This year's window until its last day has passed, then next year's. */
    fun windowFor(today: CalendarDate): Window =
        windowOf(today.year).takeIf { today <= it.lastDay } ?: windowOf(today.year + 1)

    fun phase(today: CalendarDate, window: Window): Phase = when {
        today < window.start -> Phase.BEFORE
        today == window.start -> Phase.GOOD_FRIDAY
        else -> Phase.UNDERWAY
    }

    /** A reminder can only be chosen while its Good Friday is still ahead; a late start is free and never reminded. */
    fun canRemind(today: CalendarDate, window: Window): Boolean = today < window.start

    /** The stored reminder is for this [window] (an older year's choice is spent and shows nothing). */
    fun isChosenFor(storedStartEpochDay: Long?, window: Window): Boolean = storedStartEpochDay == window.start.toEpochDay()

    /**
     * Whether an alarm for [alarmDay] may post: the person still has that reminder ([storedStartEpochDay], so a
     * cancelled one says nothing), it is that very day (a late delivery is stale), and the novena is not already
     * in progress (existing progress is left as it is and nobody is asked to start again).
     */
    fun shouldPost(storedStartEpochDay: Long?, alarmDay: Long, todayEpochDay: Long, novenaInProgress: Boolean): Boolean =
        storedStartEpochDay != null && storedStartEpochDay == alarmDay && alarmDay == todayEpochDay && !novenaInProgress

    val notificationTitle = LocalizedText("Novena a la Divina Misericordia", "Divine Mercy Novena", "Novena à Divina Misericórdia")
    val notificationBody = LocalizedText(
        "Hoy es Viernes Santo: lo primero es la Pasión del Señor. Si quieres, hoy puedes empezar la novena.",
        "Today is Good Friday: the Lord's Passion comes first. If you wish, you can begin the novena today.",
        "Hoje é Sexta-feira Santa: em primeiro lugar, a Paixão do Senhor. Se quiser, hoje você pode começar a novena."
    )

    fun openId(): String = NoticeScheduler.novenaOpenId(OPEN_SOURCE, NovenaTarget(NOVENA_ID, 0))

    private fun requestCode() = "preparation_$NOVENA_ID".hashCode()

    private fun pendingFor(context: Context, epochDay: Long?): PendingIntent = PendingIntent.getBroadcast(
        context, requestCode(),
        Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_FIRE
            epochDay?.let { putExtra(EXTRA_DAY, it) }
        },
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    fun triggerMillis(startEpochDay: Long, zone: java.util.TimeZone = java.util.TimeZone.getDefault()): Long =
        NoticeScheduler.triggerMillis(CalendarDate.fromEpochDay(startEpochDay), REMIND_HOUR, REMIND_MINUTE, zone)

    /** The person chose the reminder for [window]: store it and set its one alarm. */
    suspend fun choose(context: Context, window: Window, store: ReminderStore = ReminderStore(context.applicationContext)) {
        val app = context.applicationContext
        store.setPreparationReminder(NOVENA_ID, window.start.toEpochDay())
        reconcile(app, store)
    }

    /** The person cancelled it: forget the choice and the alarm. */
    suspend fun cancel(context: Context, store: ReminderStore = ReminderStore(context.applicationContext)) {
        store.setPreparationReminder(NOVENA_ID, null)
        cancelAlarm(context.applicationContext)
    }

    fun cancelAlarm(context: Context) {
        val alarms = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pending = pendingFor(context, null)
        alarms.cancel(pending)
        pending.cancel()
    }

    /**
     * Brings the alarm in line with the stored choice (app start, boot, clock or zone change). A choice whose moment
     * has passed without ringing is spent: it is removed and never rings late. Returns whether an alarm is pending.
     */
    suspend fun reconcile(
        context: Context,
        store: ReminderStore = ReminderStore(context.applicationContext),
        now: Calendar = Calendar.getInstance()
    ): Boolean {
        val app = context.applicationContext
        val snapshot = store.preparationSnapshot.first()
        if (!snapshot.available) return false
        val start = snapshot.reminders[NOVENA_ID]
        if (start == null) { cancelAlarm(app); return false }
        val trigger = triggerMillis(start, now.timeZone)
        val today = java.time.LocalDate.of(now.get(Calendar.YEAR), now.get(Calendar.MONTH) + 1, now.get(Calendar.DAY_OF_MONTH)).toEpochDay()
        // V01: only a day already past spends the choice. On Good Friday itself an alarm that is late (Doze, a reboot
        // after 9:00) still rings that day: a time already passed makes it go off at once, and [onFire] posts once.
        if (today > start) {
            store.setPreparationReminder(NOVENA_ID, null)
            cancelAlarm(app)
            return false
        }
        ReminderScheduler.setAlarm(app, maxOf(trigger, now.timeInMillis), pendingFor(app, start))
        return true
    }

    /** The Good Friday alarm went off: post once if [shouldPost], then the choice is spent. */
    suspend fun onFire(
        context: Context,
        alarmDay: Long,
        now: Calendar = Calendar.getInstance(),
        store: ReminderStore = ReminderStore(context.applicationContext),
        inProgress: suspend (Context) -> Boolean = ::novenaInProgress
    ): Boolean {
        val app = context.applicationContext
        val snapshot = store.preparationSnapshot.first()
        if (!snapshot.available) return false
        val stored = snapshot.reminders[NOVENA_ID]
        val today = NoticeScheduler.dateOf(now).toEpochDay()
        val running = stored == alarmDay && runCatching { inProgress(app) }.getOrDefault(false)
        val post = shouldPost(stored, alarmDay, today, running)
        if (stored == alarmDay && alarmDay <= today) store.setPreparationReminder(NOVENA_ID, null)
        if (!post) return false
        val language = runCatching { UserPreferencesStore(app).preferences.first().language }.getOrNull() ?: AppLanguage.fromCode("")
        ReminderScheduler.ensureChannel(app)
        val title = notificationTitle.get(language)
        val body = notificationBody.get(language)
        val notification = NotificationCompat.Builder(app, REMINDER_CHANNEL_ID)
            .setSmallIcon(com.example.R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(ReminderScheduler.contentIntent(app, openId()))
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setPublicVersion(NotificationCompat.Builder(app, REMINDER_CHANNEL_ID)
                .setSmallIcon(com.example.R.drawable.ic_notification)
                .setContentTitle(title)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .build())
            .build()
        return try {
            NotificationManagerCompat.from(app).notify(requestCode(), notification)
            true
        } catch (_: SecurityException) { false }
    }

    /**
     * Whether the novena is really being prayed now. A cycle left unfinished months ago stays «in progress» in Mi camino,
     * but it must not silence this year's reminder: only one begun or prayed within the last [RECENT_DAYS] days counts.
     */
    private suspend fun novenaInProgress(app: Context): Boolean {
        if (NoticeProgress.load(app).novenas.none { it.id == NOVENA_ID }) return false
        val dao = SanctaFidesDatabase.getInstance(app).dao()
        return isRecent(
            dao.novenaProgressOnce().firstOrNull { it.novenaId == NOVENA_ID }?.startDate,
            dao.novenaDaySnapshot().first().filter { it.novenaId == NOVENA_ID }.mapNotNull { it.completedAt }.maxOrNull(),
            System.currentTimeMillis())
    }

    /** [startedAt] or [lastPrayedAt] (epoch millis, null or 0 when unknown) falls within [RECENT_DAYS] days before [now]. */
    internal fun isRecent(startedAt: Long?, lastPrayedAt: Long?, now: Long): Boolean =
        listOfNotNull(startedAt, lastPrayedAt).any { it > 0L && now - it <= RECENT_DAYS * 86_400_000L }

    /** Never lets a failure here stop the other reminders. */
    suspend fun reconcileQuietly(context: Context) {
        try { reconcile(context) }
        catch (e: kotlinx.coroutines.CancellationException) { throw e }
        catch (e: Exception) { AppLog.failure(LogEvent.REMINDER_SCHEDULE, e) }
    }
}
