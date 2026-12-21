package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.text.format.DateFormat
import android.view.View
import android.widget.RemoteViews
import com.example.R
import com.example.data.liturgy.CalendarDate
import com.example.data.liturgy.CalendarRules
import com.example.data.models.AppLanguage
import com.example.data.notices.FridayPenance
import com.example.data.notices.NoticeContext
import com.example.data.notices.NoticeProgress
import com.example.data.notices.todayObservances
import com.example.data.reminders.ReminderScheduler
import com.example.ui.screens.DailyRule
import com.example.ui.screens.HomePrayerSlot
import com.example.ui.screens.homePrayerMoment
import com.example.ui.screens.homePrayerTitle
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import kotlin.math.roundToInt

/**
 * «Reloj y preceptos». Kept so the widgets already placed with it keep working: it now draws exactly what «Reloj»
 * draws, since both show today's observances and the novena in progress.
 */
class ObservancesClockWidget : ClockWidget()

open class ClockWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        val app = context.applicationContext
        AppWidgets.runAsync(this) {
            val provider = ComponentName(app, javaClass)
            val ids = appWidgetIds.filter { manager.getAppWidgetInfo(it)?.provider == provider }
            if (ids.isEmpty()) return@runAsync
            val settings = AppWidgets.settings(app)
            val today = LocalDate.now()
            val done = PracticesWidget.keptToday(app, today)
            val weather = ClockWeather(app)
            // Read once per update, as «Mi camino» reads it; a failure only hides the novena line.
            val progress = runCatching { NoticeProgress.load(app) }.getOrNull()
            fun draw(id: Int, date: LocalDate, kept: Int, settings: AppWidgets.Settings) {
                manager.updateAppWidget(
                    id, AppWidgets.sizedViews(manager, id, ::clockSize) { size ->
                        views(app, id, settings.language, date, kept, weather.city(id), weather.conditions(id),
                            transparent = weather.hasTransparentBackground(id), size = size,
                            rules = settings.rules, obligationDays = settings.obligationDays,
                            followTransfer = settings.followTransfer, fridayPenance = settings.fridayPenance,
                            novenaLine = progress?.let { WidgetContent.novenaLine(it, settings.language) },
                            novenaTarget = progress?.novenaTarget)
                    }
                )
            }
            ids.forEach { draw(it, today, done, settings) }
            AppWidgets.scheduleMidnight(app)
            AppWidgets.scheduleClockPrayer(app)
            coroutineScope {
                for (id in ids) {
                    val city = weather.city(id) ?: continue
                    launch {
                        if (weather.refresh(id, city) != null && manager.getAppWidgetInfo(id)?.provider == provider) {
                            val date = LocalDate.now()
                            val kept = PracticesWidget.keptToday(app, date)
                            draw(id, date, kept, AppWidgets.settings(app))
                        }
                    }
                }
            }
        }
    }

    override fun onAppWidgetOptionsChanged(context: Context, manager: AppWidgetManager, appWidgetId: Int, newOptions: Bundle?) =
        onUpdate(context, manager, intArrayOf(appWidgetId))

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        val weather = ClockWeather(context)
        appWidgetIds.forEach(weather::removeConfiguration)
    }

    override fun onDisabled(context: Context) {
        AppWidgets.scheduleClockPrayer(context)
        if (!AppWidgets.hasAny(context)) AppWidgets.cancelMidnight(context)
    }

    internal enum class Size { COMPACT, STANDARD, TALL }

    companion object {
        internal const val PRAYER_HEIGHT_DP = 148
        private const val OBSERVANCES_HEIGHT_DP = 186

        /** How many «today» lines (observances first, then the novena) each size has room for. */
        internal fun todayLineLimit(size: Size): Int = when (size) {
            Size.COMPACT, Size.STANDARD -> 2
            Size.TALL -> 3
        }

        internal fun clockSize(heightDp: Int): Size = when (heightDp) {
            in 1 until PRAYER_HEIGHT_DP -> Size.COMPACT
            in OBSERVANCES_HEIGHT_DP..Int.MAX_VALUE -> Size.TALL
            else -> Size.STANDARD
        }

        // The same current slot and destinations as Home. The morning ritual's log only affects the next slot.
        internal fun prayerReminderId(slot: HomePrayerSlot): String = when (slot) {
            HomePrayerSlot.MORNING_RITUAL -> "morning_prayer"
            HomePrayerSlot.ANGELUS_MORNING -> "angelus_morning"
            HomePrayerSlot.ANGELUS_NOON -> "angelus_noon"
            HomePrayerSlot.ANGELUS_EVENING -> "angelus_evening"
            HomePrayerSlot.CHAPLET -> "coronilla"
            HomePrayerSlot.NIGHT_RITUAL -> "night_prayer"
        }

        internal fun views(
            context: Context,
            id: Int,
            language: AppLanguage,
            date: LocalDate,
            done: Int,
            city: ClockCity?,
            conditions: ClockConditions?,
            transparent: Boolean = false,
            size: Size = Size.TALL,
            hour: Int = LocalTime.now().hour,
            rules: CalendarRules = CalendarRules(),
            obligationDays: Set<String> = emptySet(),
            followTransfer: Boolean = false,
            fridayPenance: FridayPenance = FridayPenance.OFF,
            /** «Novena · San José · día 3 de 9» ([WidgetContent.novenaLine]), or null with no novena in progress. */
            novenaLine: String? = null,
            /** The novena day the novena line opens when it is the first line; null opens «Mi camino». */
            novenaTarget: com.example.data.notices.NovenaTarget? = null
        ): RemoteViews {
            val strings = context.clockWidgetLanguage(language)
            val locale = strings.resources.configuration.locales[0]
            val datePattern = DateFormat.getBestDateTimePattern(locale, "EEEMMMd")
            val dateLabel = date.format(DateTimeFormatter.ofPattern(datePattern, locale))
                .replaceFirstChar { it.titlecase(locale) }
            val spokenDate = date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(locale))
            val total = DailyRule.habits.size
            val slot = homePrayerMoment(hour, morningRitualOpenedToday = false).now
            val liturgicalDate = CalendarDate(date.year, date.monthValue, date.dayOfMonth)
            val prayerTitle = homePrayerTitle(slot, liturgicalDate, language)
            // Sunday Mass and Mass of precept are observances here, so the clock needs no separate Mass pill.
            val observances = todayObservances(liturgicalDate, NoticeContext(
                rules = rules, obligationDays = obligationDays, obligationFollowTransfer = followTransfer,
                fridayPenance = fridayPenance
            ), language)
            val todayLines = (observances.map { it.compactLabel } + listOfNotNull(novenaLine?.takeIf { it.isNotBlank() }))
                .take(todayLineLimit(size))
            val inlineNotice = size == Size.COMPACT
            val showPrayer = size == Size.TALL || (size == Size.STANDARD && todayLines.isEmpty())
            val (weatherLabel, weatherDescription) = when {
                city == null -> strings.getString(R.string.widget_clock_weather_setup).let { it to it }
                conditions == null -> {
                    val label = strings.getString(R.string.widget_clock_weather_unavailable)
                    label to strings.getString(R.string.widget_clock_weather_unavailable_desc, city.name)
                }
                else -> {
                    val fahrenheit = context.resources.configuration.locales[0].country == "US"
                    val temp = if (fahrenheit) (conditions.celsius * 1.8 + 32).roundToInt()
                        else conditions.celsius.roundToInt()
                    val unit = if (fahrenheit) "°F" else "°C"
                    val (symbol, description) = weatherIcon(conditions.code)
                    strings.getString(R.string.widget_clock_temperature, symbol, temp, unit) to
                        strings.getString(
                            R.string.widget_clock_weather_desc, city.name, strings.getString(description), temp, unit
                        )
                }
            }
            val setup = Intent(context, ClockWidgetSetupActivity::class.java)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
            return RemoteViews(context.packageName, R.layout.widget_clock).apply {
                setInt(R.id.widget_clock_root, "setBackgroundResource",
                    if (transparent) android.R.color.transparent else R.drawable.widget_clock_veil)
                setTextViewText(R.id.widget_clock_date, dateLabel)
                setContentDescription(R.id.widget_clock_date, spokenDate)
                val hasWeather = city != null && conditions != null
                setTextViewText(R.id.widget_clock_weather, if (hasWeather) weatherLabel else "")
                setTextViewText(R.id.widget_clock_weather_status, if (hasWeather) "" else weatherLabel)
                setViewVisibility(R.id.widget_clock_weather, if (hasWeather) View.VISIBLE else View.GONE)
                setViewVisibility(R.id.widget_clock_weather_status, if (hasWeather) View.GONE else View.VISIBLE)
                setTextViewText(R.id.widget_clock_city, city?.name)
                setViewVisibility(R.id.widget_clock_city, if (city == null) View.GONE else View.VISIBLE)
                setContentDescription(R.id.widget_clock_weather_action, weatherDescription)
                setOnClickPendingIntent(R.id.widget_clock_weather_action, PendingIntent.getActivity(
                    context, id, setup, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                ))
                setTextViewText(R.id.widget_clock_habits, strings.getString(R.string.widget_clock_habits, done, total))
                setTextViewText(R.id.widget_clock_habit_face, WidgetContent.habitFace(done, total))
                setContentDescription(R.id.widget_clock_habits, strings.getString(R.string.widget_clock_habits_desc, done, total))
                setOnClickPendingIntent(R.id.widget_clock_habits, AppWidgets.openIntent(context, "widget_clock_habits", "HABITS_VIRTUES"))
                setOnClickPendingIntent(R.id.widget_clock_habit_face, AppWidgets.openIntent(context, "widget_clock_habits", "HABITS_VIRTUES"))
                setViewVisibility(R.id.widget_clock_prayer, if (showPrayer) View.VISIBLE else View.GONE)
                setTextViewText(R.id.widget_clock_prayer, strings.getString(R.string.widget_clock_prayer_now, prayerTitle))
                setOnClickPendingIntent(R.id.widget_clock_prayer, ReminderScheduler.contentIntent(context, prayerReminderId(slot)))
                val observanceLabel = todayLines.joinToString("\n")
                // The first line decides the tap: an observance opens its place, the novena alone opens its day (or «Mi camino»).
                val openToday = when {
                    todayLines.isEmpty() -> null
                    observances.isNotEmpty() ->
                        AppWidgets.openIntent(context, "widget_clock_observance", observances.first().destination)
                    novenaTarget != null -> AppWidgets.novenaIntent(context, "widget_clock_novena", novenaTarget)
                    else -> AppWidgets.openIntent(context, "widget_clock_novena", "MY_PATH")
                }
                for (noticeView in listOf(R.id.widget_clock_observance, R.id.widget_clock_observance_inline)) {
                    val show = todayLines.isNotEmpty() && (noticeView == R.id.widget_clock_observance_inline) == inlineNotice
                    setTextViewText(noticeView, observanceLabel)
                    setContentDescription(noticeView, todayLines.joinToString(". ").ifEmpty { null })
                    setViewVisibility(noticeView, if (show) View.VISIBLE else View.GONE)
                    setOnClickPendingIntent(noticeView, openToday)
                }
                // At the small size the inline notice needs the brand mark's width so the time and date stay whole.
                setViewVisibility(R.id.widget_clock_brand_column,
                    if (inlineNotice && todayLines.isNotEmpty()) View.GONE else View.VISIBLE)
            }
        }

        private fun weatherIcon(code: Int): Pair<String, Int> = when (code) {
            0 -> "☀" to R.string.widget_clock_clear
            1, 2 -> "⛅" to R.string.widget_clock_partly_cloudy
            3 -> "☁" to R.string.widget_clock_cloudy
            45, 48 -> "≋" to R.string.widget_clock_fog
            in 51..67, in 80..82 -> "☂" to R.string.widget_clock_rain
            in 71..77, 85, 86 -> "❄" to R.string.widget_clock_snow
            in 95..99 -> "⚡" to R.string.widget_clock_storm
            else -> "·" to R.string.widget_clock_conditions
        }
    }
}

internal fun Context.clockWidgetLanguage(language: AppLanguage): Context =
    createConfigurationContext(Configuration(resources.configuration).apply { setLocale(Locale.forLanguageTag(language.code)) })
