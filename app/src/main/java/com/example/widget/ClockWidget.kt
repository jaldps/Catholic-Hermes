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
import com.example.data.models.AppLanguage
import com.example.ui.screens.DailyRule
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import kotlin.math.roundToInt

class ClockWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        val app = context.applicationContext
        AppWidgets.runAsync(this) {
            val provider = ComponentName(app, ClockWidget::class.java)
            val ids = appWidgetIds.filter { manager.getAppWidgetInfo(it)?.provider == provider }
            if (ids.isEmpty()) return@runAsync
            val language = AppWidgets.settings(app).language
            val today = LocalDate.now()
            val done = PracticesWidget.keptToday(app, today)
            val weather = ClockWeather(app)
            fun draw(id: Int, date: LocalDate, kept: Int, language: AppLanguage) {
                manager.updateAppWidget(
                    id, views(app, id, language, date, kept, weather.city(id), weather.conditions(id),
                        transparent = weather.hasTransparentBackground(id))
                )
            }
            ids.forEach { draw(it, today, done, language) }
            AppWidgets.scheduleMidnight(app)
            coroutineScope {
                for (id in ids) {
                    val city = weather.city(id) ?: continue
                    launch {
                        if (weather.refresh(id, city) != null && manager.getAppWidgetInfo(id)?.provider == provider) {
                            val date = LocalDate.now()
                            val kept = PracticesWidget.keptToday(app, date)
                            draw(id, date, kept, AppWidgets.settings(app).language)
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
        if (!AppWidgets.hasAny(context)) AppWidgets.cancelMidnight(context)
    }

    companion object {
        internal fun views(
            context: Context,
            id: Int,
            language: AppLanguage,
            date: LocalDate,
            done: Int,
            city: ClockCity?,
            conditions: ClockConditions?,
            transparent: Boolean = false
        ): RemoteViews {
            val strings = context.clockWidgetLanguage(language)
            val locale = strings.resources.configuration.locales[0]
            val datePattern = DateFormat.getBestDateTimePattern(locale, "EEEMMMd")
            val dateLabel = date.format(DateTimeFormatter.ofPattern(datePattern, locale))
                .replaceFirstChar { it.titlecase(locale) }
            val spokenDate = date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(locale))
            val total = DailyRule.habits.size
            val sunday = date.dayOfWeek == DayOfWeek.SUNDAY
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
                setTextViewText(R.id.widget_clock_weather, weatherLabel)
                setTextViewText(R.id.widget_clock_city, city?.name)
                setViewVisibility(R.id.widget_clock_city, if (city == null) View.GONE else View.VISIBLE)
                setContentDescription(R.id.widget_clock_weather_action, weatherDescription)
                setOnClickPendingIntent(R.id.widget_clock_weather_action, PendingIntent.getActivity(
                    context, id, setup, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                ))
                setTextViewText(R.id.widget_clock_habits, strings.getString(R.string.widget_clock_habits, done, total))
                setContentDescription(R.id.widget_clock_habits, strings.getString(R.string.widget_clock_habits_desc, done, total))
                setOnClickPendingIntent(R.id.widget_clock_habits, AppWidgets.openIntent(context, "widget_clock_habits", "HABITS_VIRTUES"))
                setViewVisibility(R.id.widget_clock_mass, if (sunday) View.VISIBLE else View.GONE)
                setTextViewText(R.id.widget_clock_mass_label, strings.getString(R.string.widget_clock_mass))
                setContentDescription(R.id.widget_clock_sunday_action, if (sunday) strings.getString(R.string.widget_clock_mass) else null)
                setOnClickPendingIntent(R.id.widget_clock_sunday_action,
                    if (sunday) AppWidgets.openIntent(context, "widget_clock_mass", "BIBLE") else null)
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
