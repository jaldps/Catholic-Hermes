package com.example.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import android.widget.RemoteViews
import com.example.R
import com.example.data.models.AppLanguage
import com.example.data.temptation.TemptationEntry
import com.example.data.temptation.TemptationStore
import java.text.NumberFormat
import java.time.LocalDate
import java.util.Locale

/** Displays today's totals from the same store as Mi camino. Taps never write records. */
class TemptationsWidget : AppWidgetProvider() {
    companion object {
        internal fun views(context: Context, victories: Int, falls: Int, language: AppLanguage): RemoteViews {
            val locale = Locale.forLanguageTag(language.code)
            val strings = context.createConfigurationContext(Configuration(context.resources.configuration).apply {
                setLocale(locale)
            })
            val numbers = NumberFormat.getIntegerInstance(locale)
            val victoriesText = numbers.format(victories)
            val fallsText = numbers.format(falls)
            return RemoteViews(context.packageName, R.layout.widget_temptations).apply {
                setTextViewText(R.id.widget_temptation_title, strings.getString(R.string.widget_temptations_label))
                setTextViewText(R.id.widget_temptation_today, strings.getString(R.string.widget_temptations_today))
                setTextViewText(R.id.widget_victories_label, strings.getString(R.string.widget_temptations_victories))
                setTextViewText(R.id.widget_falls_label, strings.getString(R.string.widget_temptations_falls))
                setTextViewText(R.id.widget_victories_count, victoriesText)
                setTextViewText(R.id.widget_falls_count, fallsText)

                setContentDescription(R.id.widget_temptation_overview, strings.getString(R.string.widget_temptations_overview))
                setContentDescription(R.id.widget_victory_action, strings.getString(R.string.widget_temptations_record_victory, victoriesText))
                setContentDescription(R.id.widget_fall_action, strings.getString(R.string.widget_temptations_record_fall, fallsText))
                setOnClickPendingIntent(R.id.widget_temptation_overview, AppWidgets.openIntent(context, "widget_temptations", TemptationEntry.OVERVIEW.action))
                setOnClickPendingIntent(R.id.widget_victory_action, AppWidgets.openIntent(context, "widget_temptations", TemptationEntry.VICTORY.action))
                setOnClickPendingIntent(R.id.widget_fall_action, AppWidgets.openIntent(context, "widget_temptations", TemptationEntry.FALL.action))
            }
        }
    }

    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        val app = context.applicationContext
        AppWidgets.runAsync(this) {
            val (victories, falls) = TemptationStore(app).totalsFor(LocalDate.now())
            val language = AppWidgets.settings(app).language
            val views = views(app, victories, falls, language)
            appWidgetIds.forEach { manager.updateAppWidget(it, views) }
            AppWidgets.scheduleMidnight(app)
        }
    }

    override fun onAppWidgetOptionsChanged(context: Context, manager: AppWidgetManager, appWidgetId: Int, newOptions: Bundle?) =
        onUpdate(context, manager, intArrayOf(appWidgetId))

    override fun onDisabled(context: Context) {
        if (!AppWidgets.hasAny(context)) AppWidgets.cancelMidnight(context)
    }
}
