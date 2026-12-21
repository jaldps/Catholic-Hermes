package com.example.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.os.Bundle
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import com.example.R
import com.example.data.fidelity.FidelityStore
import com.example.data.liturgy.CalendarRules
import com.example.data.local.SanctaFidesDao
import com.example.data.local.SanctaFidesDatabase
import com.example.data.models.AppLanguage
import com.example.data.diagnostics.StartupTrace
import com.example.data.notices.NoticeProgress
import com.example.data.notices.NoticeScheduler
import com.example.data.notices.NoticeStore
import com.example.data.notices.PathProgress
import com.example.data.prefs.UserPreferencesStore
import com.example.data.reminders.ReminderScheduler
import com.example.data.reminders.ReminderStore
import com.example.data.temptation.TemptationStore
import com.example.ui.screens.DailyRule
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import java.time.LocalDate
import java.util.Calendar

/**
 * Home-screen widgets with classic [RemoteViews] (no extra dependency). They read the same engine and records as the
 * app, work offline, use the app's language and draw with day/night resources, so they follow the system theme.
 * They are redrawn just after midnight (an inexact alarm, held only while a widget is placed), on clock, zone and
 * locale changes, and whenever the app sees the underlying data change ([observe]).
 */
object AppWidgets {
    const val ACTION_MIDNIGHT = "com.example.action.WIDGETS_MIDNIGHT"
    const val ACTION_CLOCK_PRAYER = "com.example.action.WIDGET_CLOCK_PRAYER"

    internal val clockProviders = listOf(ClockWidget::class.java, ObservancesClockWidget::class.java)

    private val providers = listOf(
        LiturgicalDayWidget::class.java, MyPathWidget::class.java, PracticesWidget::class.java,
        TemptationsWidget::class.java
    ) + clockProviders

    private fun ids(context: Context, provider: Class<*>): IntArray = runCatching {
        AppWidgetManager.getInstance(context).getAppWidgetIds(ComponentName(context, provider))
    }.getOrNull() ?: IntArray(0)

    fun hasAny(context: Context): Boolean = providers.any { ids(context, it).isNotEmpty() }

    /** Launchers report a shorter landscape height and a taller portrait height for the same tile. */
    internal fun sizedViews(
        manager: AppWidgetManager,
        id: Int,
        fullHeightDp: Int,
        render: (compact: Boolean) -> RemoteViews
    ): RemoteViews = sizedViews(manager, id, { it in 1 until fullHeightDp }, render)

    internal fun <Size> sizedViews(
        manager: AppWidgetManager,
        id: Int,
        classify: (heightDp: Int) -> Size,
        render: (Size) -> RemoteViews
    ): RemoteViews {
        val sizes = manager.getAppWidgetOptions(id)
        val portrait = classify(sizes.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT))
        val landscape = classify(sizes.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT))
        val views = render(portrait)
        return if (portrait == landscape) views else RemoteViews(render(landscape), views)
    }

    /** Asks every placed widget to redraw; schedules (or drops) the midnight refresh accordingly. */
    fun refreshAll(context: Context): Unit = StartupTrace.span(StartupTrace.Span.WIDGET_REFRESH) {
        if (StartupTrace.onMainThread()) StartupTrace.count(StartupTrace.Count.WIDGET_REFRESH_MAIN)
        val app = context.applicationContext
        var any = false
        for (provider in providers) {
            val ids = ids(app, provider)
            if (ids.isEmpty()) continue
            any = true
            app.sendBroadcast(Intent(app, provider).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
            })
        }
        if (any) scheduleMidnight(app) else cancelMidnight(app)
    }

    /**
     * The app's own redraw when it starts. Off the main thread by default: the provider lookups, broadcasts and
     * the midnight alarm are Binder calls that otherwise run just before the first content frame. Same work,
     * same result; it does not depend on the activity, so a quick rotation cannot drop it. Returns the job,
     * or null when it ran inline because [startupRefreshInBackground] is off (in-memory switch, plan F2A).
     */
    fun refreshAtStartup(context: Context): Job? {
        val app = context.applicationContext
        if (!startupRefreshInBackground) { refreshAll(app); return null }
        return backgroundRefreshes.launch { refreshAll(app) }
    }

    @Volatile var startupRefreshInBackground: Boolean = true
    private val backgroundRefreshes = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private fun midnightIntent(context: Context) = PendingIntent.getBroadcast(context, ACTION_MIDNIGHT.hashCode(),
        Intent(context, WidgetRefreshReceiver::class.java).setAction(ACTION_MIDNIGHT),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

    fun nextMidnight(now: Calendar = Calendar.getInstance()): Long = (now.clone() as Calendar).apply {
        add(Calendar.DAY_OF_YEAR, 1)
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 30); set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    /** Inexact on purpose: a widget redraw does not need to wake the phone; it lands when the phone next wakes. */
    fun scheduleMidnight(context: Context) {
        val alarms = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarms.set(AlarmManager.RTC, nextMidnight(), midnightIntent(context))
    }

    fun cancelMidnight(context: Context) {
        val alarms = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarms.cancel(midnightIntent(context))
    }

    private fun clockPrayerIntent(context: Context) = PendingIntent.getBroadcast(
        context, ACTION_CLOCK_PRAYER.hashCode(),
        Intent(context, WidgetRefreshReceiver::class.java).setAction(ACTION_CLOCK_PRAYER),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    internal fun nextClockPrayer(now: Calendar = Calendar.getInstance()): Long = (now.clone() as Calendar).apply {
        val hours = com.example.ui.screens.HomePrayerSlot.entries.map { it.clockHour }.sorted()
        val next = hours.firstOrNull { it > get(Calendar.HOUR_OF_DAY) }
        if (next == null) add(Calendar.DAY_OF_YEAR, 1)
        set(Calendar.HOUR_OF_DAY, next ?: hours.first())
        set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    // No exact-alarm permission or wakeup: refresh at the next prayer boundary when Android permits.
    fun scheduleClockPrayer(context: Context) {
        if (clockProviders.all { ids(context, it).isEmpty() }) {
            cancelClockPrayer(context)
            return
        }
        val alarms = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarms.set(AlarmManager.RTC, nextClockPrayer(), clockPrayerIntent(context))
    }

    fun cancelClockPrayer(context: Context) {
        val alarms = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarms.cancel(clockPrayerIntent(context))
    }

    fun refreshClockPrayer(context: Context) {
        for (provider in clockProviders) {
            val clockIds = ids(context, provider)
            if (clockIds.isEmpty()) continue
            context.sendBroadcast(Intent(context, provider).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, clockIds)
            })
        }
    }

    /** A tap opens the app on [destination] through MainActivity's reminder intent, like a notice. */
    fun openIntent(context: Context, source: String, destination: String): PendingIntent =
        ReminderScheduler.contentIntent(context, NoticeScheduler.openId(source, destination))

    /** A tap opens [target]'s novena on its real day, without marking it. */
    fun novenaIntent(context: Context, source: String, target: com.example.data.notices.NovenaTarget): PendingIntent =
        ReminderScheduler.contentIntent(context, NoticeScheduler.novenaOpenId(source, target))

    data class Settings(
        val language: AppLanguage,
        val rules: CalendarRules,
        val obligationDays: Set<String> = emptySet(),
        val followTransfer: Boolean = false,
        val fridayPenance: com.example.data.notices.FridayPenance = com.example.data.notices.FridayPenance.OFF
    )

    suspend fun settings(context: Context): Settings = runCatching {
        val prefs = UserPreferencesStore(context.applicationContext).preferences.first()
        val notices = runCatching { NoticeStore(context.applicationContext).settings.first() }.getOrNull()
        Settings(prefs.language, prefs.calendarRules, notices?.obligationDays.orEmpty(),
            notices?.obligationFollowTransfer == true,
            notices?.fridayPenance ?: com.example.data.notices.FridayPenance.OFF)
    }.getOrElse { Settings(AppLanguage.fromCode(""), CalendarRules()) }

    /**
     * While the app runs, redraws the widgets when what they show changes: habits kept, novena days, plan progress,
     * the free-text novena, temptation counts, the language or the transfer rules.
     * Nothing happens when no widget is placed.
     */
    @OptIn(FlowPreview::class)
    fun observe(scope: CoroutineScope, context: Context, dao: SanctaFidesDao, store: UserPreferencesStore): Job {
        val app = context.applicationContext
        val temptations = TemptationStore(app)
        val signals = combine(
            dao.getAllCompletions().map { it.size to it.maxOfOrNull { c -> c.id } },
            dao.getAllNovenaProgress(),
            dao.novenaDaySnapshot(),
            store.planProgress,
            combine(
                store.preferences.map { it.language to it.calendarRules },
                ReminderStore(app).novena,
                temptations.counts,
                NoticeStore(app).settings.map { Triple(it.obligationDays, it.obligationFollowTransfer, it.fridayPenance) }
            ) { preferences, novena, victories, days -> listOf(preferences, novena, victories, days) }
        ) { a, b, c, d, e -> listOf(a, b, c, d, e) }
        return scope.launch(Dispatchers.IO) {
            signals.distinctUntilChanged().drop(1).debounce(1_000).collect {
                if (hasAny(app)) { StartupTrace.count(StartupTrace.Count.WIDGET_OBSERVED); refreshAll(app) }
            }
        }
    }

    internal fun runAsync(receiver: BroadcastReceiver, work: suspend () -> Unit) {
        val pending = receiver.goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try { withTimeout(8_000) { work() } }
            catch (cancelled: CancellationException) { throw cancelled }
            catch (_: Exception) { /* The next refresh redraws. */ }
            finally { pending?.finish() }
        }
    }
}

/** «Día litúrgico»: celebration, season with its colour, and the day's Gospel reference. Tap opens Today. */
class LiturgicalDayWidget : AppWidgetProvider() {
    companion object {
        fun views(context: Context, state: LiturgicalWidgetState, compact: Boolean = false): RemoteViews =
            RemoteViews(context.packageName, R.layout.widget_liturgical_day).apply {
                setTextViewText(R.id.widget_date, if (compact) state.compactGospelReference ?: state.dateLabel else state.dateLabel)
                setTextViewText(R.id.widget_celebration, state.celebration)
                setTextViewText(R.id.widget_season, state.season)
                setInt(R.id.widget_color_bar, "setColorFilter", state.colorArgb)
                setInt(R.id.widget_color_dot, "setColorFilter", state.colorArgb)
                setContentDescription(R.id.widget_color_dot, state.colorName)
                if (state.gospel != null && !compact) {
                    setTextViewText(R.id.widget_gospel, state.gospel)
                    setViewVisibility(R.id.widget_gospel, View.VISIBLE)
                } else setViewVisibility(R.id.widget_gospel, View.GONE)
                setViewVisibility(R.id.widget_season_row, if (compact) View.GONE else View.VISIBLE)
                setViewVisibility(R.id.widget_brand, if (compact) View.GONE else View.VISIBLE)
                setViewVisibility(R.id.widget_compact_brand, if (compact) View.VISIBLE else View.GONE)
                val density = context.resources.displayMetrics.density
                val horizontal = ((if (compact) 10 else 18) * density).toInt()
                val vertical = ((if (compact) 5 else 16) * density).toInt()
                setViewPadding(R.id.widget_root, horizontal, vertical, horizontal, vertical)
                setInt(R.id.widget_celebration, "setMaxLines", if (compact) 1 else 2)
                setTextViewTextSize(R.id.widget_date, TypedValue.COMPLEX_UNIT_SP, if (compact) 11f else 13f)
                setTextViewTextSize(R.id.widget_celebration, TypedValue.COMPLEX_UNIT_SP, if (compact) 15f else 18f)
                setContentDescription(R.id.widget_root, state.description)
                setOnClickPendingIntent(R.id.widget_root, AppWidgets.openIntent(context, "widget_day", "HOME"))
            }
    }

    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        val app = context.applicationContext
        AppWidgets.runAsync(this) {
            val settings = AppWidgets.settings(app)
            val today = NoticeScheduler.dateOf(Calendar.getInstance())
            val state = WidgetContent.liturgical(today, settings.rules, settings.language)
            appWidgetIds.forEach { id ->
                manager.updateAppWidget(id, AppWidgets.sizedViews(manager, id, 130) { views(app, state, it) })
            }
            AppWidgets.scheduleMidnight(app)
        }
    }

    override fun onAppWidgetOptionsChanged(context: Context, manager: AppWidgetManager, appWidgetId: Int, newOptions: Bundle?) =
        onUpdate(context, manager, intArrayOf(appWidgetId))

    override fun onDisabled(context: Context) { if (!AppWidgets.hasAny(context)) AppWidgets.cancelMidnight(context) }
}

/** «Mi camino»: today's habits and the novena or plan in progress. Tap opens «Mi camino». */
class MyPathWidget : AppWidgetProvider() {
    companion object {
        fun views(context: Context, state: PathWidgetState, compact: Boolean = false): RemoteViews =
            RemoteViews(context.packageName, R.layout.widget_my_path).apply {
                setTextViewText(R.id.widget_path_title, if (compact) state.novena ?: state.plan ?: state.title else state.title)
                setTextViewText(R.id.widget_habits, if (compact) state.compactHabits else state.habits)
                setTextViewText(R.id.widget_path_habit_face, state.habitFace.orEmpty())
                setViewVisibility(R.id.widget_path_habit_face, if (state.habitFace == null) View.GONE else View.VISIBLE)
                fun line(id: Int, text: String?) {
                    if (text != null && !compact) { setTextViewText(id, text); setViewVisibility(id, View.VISIBLE) }
                    else setViewVisibility(id, View.GONE)
                }
                line(R.id.widget_novena, state.novena)
                line(R.id.widget_plan, state.plan)
                line(R.id.widget_path_empty, state.empty)
                setProgressBar(R.id.widget_path_divider, 100, state.habitProgress, false)
                setViewVisibility(R.id.widget_path_divider, if (compact) View.GONE else View.VISIBLE)
                setViewVisibility(R.id.widget_brand, if (compact) View.GONE else View.VISIBLE)
                setViewVisibility(R.id.widget_compact_brand, if (compact) View.VISIBLE else View.GONE)
                val density = context.resources.displayMetrics.density
                val horizontal = ((if (compact) 12 else 18) * density).toInt()
                val vertical = ((if (compact) 5 else 16) * density).toInt()
                setViewPadding(R.id.widget_root, horizontal, vertical, horizontal, vertical)
                setTextViewTextSize(R.id.widget_habits, TypedValue.COMPLEX_UNIT_SP, if (compact) 15f else 18f)
                setContentDescription(R.id.widget_root, state.description)
                setOnClickPendingIntent(R.id.widget_root, AppWidgets.openIntent(context, "widget_path", "MY_PATH"))
                // The novena line opens that novena's day; the rest of the widget still opens «Mi camino».
                state.novenaTarget?.takeIf { state.novena != null && !compact }?.let {
                    setOnClickPendingIntent(R.id.widget_novena, AppWidgets.novenaIntent(context, "widget_path", it))
                }
            }
    }

    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        val app = context.applicationContext
        AppWidgets.runAsync(this) {
            val settings = AppWidgets.settings(app)
            val progress: PathProgress = NoticeProgress.load(app)
            val state = WidgetContent.path(progress, settings.language)
            appWidgetIds.forEach { id ->
                manager.updateAppWidget(id, AppWidgets.sizedViews(manager, id, 144) { views(app, state, it) })
            }
            AppWidgets.scheduleMidnight(app)
        }
    }

    override fun onAppWidgetOptionsChanged(context: Context, manager: AppWidgetManager, appWidgetId: Int, newOptions: Bundle?) =
        onUpdate(context, manager, intArrayOf(appWidgetId))

    override fun onDisabled(context: Context) { if (!AppWidgets.hasAny(context)) AppWidgets.cancelMidnight(context) }
}

/**
 * «Mis prácticas»: today's count of the rule's twelve practices in the §5.9 ring, with Home's encouragement.
 * Reads the same records as Home's counter (DailyRule.countsFrom on today's completions). Tap opens Habits.
 */
class PracticesWidget : AppWidgetProvider() {
    companion object {
        /** The layout tints these alpha masks, so the track and arc follow day and night. */
        fun ring(context: Context, done: Int, total: Int): Pair<Bitmap, Bitmap> {
            val size = (96 * context.resources.displayMetrics.density).toInt().coerceIn(96, 288)
            val stroke = size * 7f / 112f
            val inset = stroke / 2f
            val bounds = RectF(inset, inset, size - inset, size - inset)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE; strokeWidth = stroke; color = Color.WHITE; strokeCap = Paint.Cap.ROUND
            }
            val track = Bitmap.createBitmap(size, size, Bitmap.Config.ALPHA_8)
            Canvas(track).drawOval(bounds, paint)
            val arc = Bitmap.createBitmap(size, size, Bitmap.Config.ALPHA_8)
            val fraction = if (total <= 0) 0f else done.coerceIn(0, total).toFloat() / total
            if (fraction >= 1f) Canvas(arc).drawOval(bounds, paint)
            else if (fraction > 0f) Canvas(arc).drawArc(bounds, -90f, 360f * fraction, false, paint)
            return track to arc
        }

        /** Below this height (a short 2×2 cell) the title gives its line to the ring; TalkBack still hears it. */
        const val COMPACT_HEIGHT_DP = 150

        fun views(context: Context, state: PracticesWidgetState, compact: Boolean = false): RemoteViews =
            RemoteViews(context.packageName, R.layout.widget_practices).apply {
                setTextViewText(R.id.widget_practices_title, state.title)
                setViewVisibility(R.id.widget_practices_header, if (compact) View.GONE else View.VISIBLE)
                setViewVisibility(R.id.widget_practices_compact_brand, if (compact) View.VISIBLE else View.GONE)
                val density = context.resources.displayMetrics.density
                val x = ((if (compact) 6 else 12) * density).toInt()
                val top = ((if (compact) 3 else 14) * density).toInt()
                val bottom = ((if (compact) 4 else 12) * density).toInt()
                setViewPadding(R.id.widget_root, x, top, x, bottom)
                setTextViewTextSize(R.id.widget_practices_count, TypedValue.COMPLEX_UNIT_SP, if (compact) 18f else 26f)
                setTextViewTextSize(R.id.widget_practices_total, TypedValue.COMPLEX_UNIT_SP, if (compact) 10f else 11f)
                setTextViewTextSize(R.id.widget_practices_cheer, TypedValue.COMPLEX_UNIT_SP, if (compact) 11f else 12f)
                setInt(R.id.widget_practices_cheer, "setMinLines", if (compact) 1 else 2)
                setInt(R.id.widget_practices_cheer, "setMaxLines", if (compact) 1 else 2)
                setTextViewText(R.id.widget_practices_count, state.count)
                setTextViewText(R.id.widget_practices_total, state.ofTotal)
                setTextViewText(R.id.widget_practices_face, WidgetContent.habitFace(state.done, state.total))
                setTextViewText(R.id.widget_practices_cheer, if (compact) state.compactCheer else state.cheer)
                val (track, arc) = ring(context, state.done, state.total)
                setImageViewBitmap(R.id.widget_ring_track, track)
                setImageViewBitmap(R.id.widget_ring_arc, arc)
                setContentDescription(R.id.widget_root, state.description)
                setOnClickPendingIntent(R.id.widget_root, AppWidgets.openIntent(context, "widget_practices", "HABITS_VIRTUES"))
            }

        /** Today's practices kept, exactly as Home counts them. */
        suspend fun keptToday(context: Context, today: LocalDate = LocalDate.now()): Int {
            val key = FidelityStore.dateKey(today)
            val rows = SanctaFidesDatabase.getInstance(context.applicationContext).dao().getCompletionsForDate(key).first()
            return DailyRule.countsFrom(rows)[key] ?: 0
        }
    }

    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        val app = context.applicationContext
        AppWidgets.runAsync(this) {
            val settings = AppWidgets.settings(app)
            val state = WidgetContent.practices(keptToday(app), DailyRule.habits.size, settings.language)
            appWidgetIds.forEach { id ->
                manager.updateAppWidget(id, AppWidgets.sizedViews(manager, id, COMPACT_HEIGHT_DP) { views(app, state, it) })
            }
            AppWidgets.scheduleMidnight(app)
        }
    }

    override fun onAppWidgetOptionsChanged(context: Context, manager: AppWidgetManager, appWidgetId: Int, newOptions: Bundle?) =
        onUpdate(context, manager, intArrayOf(appWidgetId))

    override fun onDisabled(context: Context) { if (!AppWidgets.hasAny(context)) AppWidgets.cancelMidnight(context) }
}

/** The midnight alarm (and any explicit refresh request) lands here. */
class WidgetRefreshReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        when (intent?.action) {
            AppWidgets.ACTION_MIDNIGHT -> AppWidgets.refreshAll(context)
            AppWidgets.ACTION_CLOCK_PRAYER -> AppWidgets.refreshClockPrayer(context)
        }
    }
}
