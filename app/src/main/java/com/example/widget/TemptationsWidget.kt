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

/** Displays today's victories only. No fall counts or journal details reach RemoteViews. Taps never write. */
class TemptationsWidget : AppWidgetProvider() {
    companion object {
        internal fun views(context: Context, victories: Int, language: AppLanguage, compact: Boolean = false): RemoteViews {
            val locale = Locale.forLanguageTag(language.code)
            val strings = context.createConfigurationContext(Configuration(context.resources.configuration).apply {
                setLocale(locale)
            })
            val numbers = NumberFormat.getIntegerInstance(locale)
            val victoriesText = numbers.format(victories)
            return RemoteViews(context.packageName, R.layout.widget_temptations).apply {
                setTextViewText(R.id.widget_temptation_title, strings.getString(R.string.widget_temptations_label))
                setTextViewText(R.id.widget_temptation_today, strings.getString(R.string.widget_temptations_today))
                setTextViewText(R.id.widget_victories_label, strings.getString(R.string.widget_temptations_victories))
                setTextViewText(R.id.widget_victories_count, victoriesText)
                val density = context.resources.displayMetrics.density
                val x = ((if (compact) 12 else 20) * density).toInt()
                val y = ((if (compact) 6 else 16) * density).toInt()
                setViewPadding(R.id.widget_temptation_root, x, y, x, y)

                setContentDescription(R.id.widget_temptation_overview, strings.getString(R.string.widget_temptations_overview))
                setContentDescription(R.id.widget_victory_action, strings.getString(R.string.widget_temptations_record_victory, victoriesText))
                setOnClickPendingIntent(R.id.widget_temptation_overview, AppWidgets.openIntent(context, "widget_temptations", TemptationEntry.OVERVIEW.action))
                setOnClickPendingIntent(R.id.widget_victory_action, AppWidgets.openIntent(context, "widget_temptations", TemptationEntry.VICTORY.action))
            }
        }
    }

    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        val app = context.applicationContext
        AppWidgets.runAsync(this) {
            val victories = TemptationStore(app).victoriesFor(LocalDate.now())
            val language = AppWidgets.settings(app).language
            appWidgetIds.forEach { id ->
                manager.updateAppWidget(id, AppWidgets.sizedViews(manager, id, 140) { views(app, victories, language, it) })
            }
            AppWidgets.scheduleMidnight(app)
        }
    }

    override fun onAppWidgetOptionsChanged(context: Context, manager: AppWidgetManager, appWidgetId: Int, newOptions: Bundle?) =
        onUpdate(context, manager, intArrayOf(appWidgetId))

    override fun onDisabled(context: Context) {
        if (!AppWidgets.hasAny(context)) AppWidgets.cancelMidnight(context)
    }
}
