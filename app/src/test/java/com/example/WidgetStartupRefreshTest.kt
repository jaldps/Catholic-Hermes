package com.example

import android.app.AlarmManager
import android.app.Application
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.diagnostics.StartupTrace
import com.example.data.local.HabitCompletionLogEntity
import com.example.data.local.SanctaFidesDatabase
import com.example.data.prefs.UserPreferencesStore
import com.example.data.repository.PilgrimageAndHabitsData
import com.example.widget.AppWidgets
import com.example.widget.ClockWidget
import com.example.widget.LiturgicalDayWidget
import com.example.widget.PracticesWidget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * Performance plan F2A, point 5. The app's own widget redraw at startup ran on the main thread, just before the
 * first content frame (MainActivity.finishStartup runs on the main dispatcher). It now runs in the background with
 * exactly the same broadcasts and midnight alarm, with no widget and with several. The observed redraw does not
 * repeat it: the startup seeds change nothing a widget shows, and a kept habit still redraws once.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class WidgetStartupRefreshTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val manager get() = AppWidgetManager.getInstance(app)
    private val alarms get() = shadowOf(app.getSystemService(Context.ALARM_SERVICE) as AlarmManager)

    @Before fun reset() { StartupTrace.reset(); AppWidgets.startupRefreshInBackground = true }
    @After fun restore() { AppWidgets.startupRefreshInBackground = true; StartupTrace.reset() }

    private fun place(id: Int, provider: Class<*>) {
        shadowOf(manager).setAllowedToBindAppWidgets(true)
        assertTrue(manager.bindAppWidgetIdIfAllowed(id, ComponentName(app, provider)))
    }

    /** What a startup refresh leaves behind: redraw requests per provider and whether the midnight redraw is set. */
    private data class Outcome(val redraws: List<Pair<String, List<Int>>>, val midnightAlarms: Int, val onMain: Long, val passes: Long)

    private fun startupRefresh(background: Boolean): Outcome {
        AppWidgets.startupRefreshInBackground = background
        StartupTrace.reset()
        shadowOf(app).clearBroadcastIntents()
        val job = AppWidgets.refreshAtStartup(app) // the test thread is the main thread, like finishStartup
        if (background) assertNotNull(job) else assertNull(job)
        runBlocking { withTimeout(10_000) { job?.join() } }
        val redraws = shadowOf(app).broadcastIntents
            .filter { it.action == AppWidgetManager.ACTION_APPWIDGET_UPDATE }
            .map { it.component!!.className to it.getIntArrayExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS)!!.sorted() }
            .sortedBy { it.first }
        val midnight = alarms.scheduledAlarms.count { shadowOf(it.operation).savedIntent.action == AppWidgets.ACTION_MIDNIGHT }
        return Outcome(redraws, midnight, StartupTrace.value(StartupTrace.Count.WIDGET_REFRESH_MAIN), StartupTrace.calls(StartupTrace.Span.WIDGET_REFRESH))
    }

    @Test fun startupRefreshLeavesTheMainThreadWithTheSameRedrawsAndAlarm() {
        place(11, LiturgicalDayWidget::class.java)
        place(12, LiturgicalDayWidget::class.java)
        place(21, PracticesWidget::class.java)
        place(31, ClockWidget::class.java)

        val before = startupRefresh(background = false)
        assertEquals("the startup redraw used to run on the main thread", 1L, before.onMain)
        assertEquals(1L, before.passes)
        assertEquals(3, before.redraws.size)
        assertEquals(listOf(11, 12), before.redraws.first { it.first == LiturgicalDayWidget::class.java.name }.second)
        assertEquals(1, before.midnightAlarms)

        val after = startupRefresh(background = true)
        assertEquals(0L, after.onMain)
        assertEquals(1L, after.passes)
        assertEquals(before.redraws, after.redraws)
        assertEquals(before.midnightAlarms, after.midnightAlarms)
    }

    @Test fun withoutWidgetsNothingIsRedrawnAndNoMidnightAlarmIsKept() {
        val before = startupRefresh(background = false)
        val after = startupRefresh(background = true)
        assertEquals(emptyList<Pair<String, List<Int>>>(), after.redraws)
        assertEquals(0, after.midnightAlarms)
        assertEquals(before.copy(onMain = 0), after)
    }

    @Test fun startupSeedsDoNotRepeatTheRedrawAndAKeptHabitRedrawsOnce() = runBlocking {
        place(41, PracticesWidget::class.java)
        val db = Room.inMemoryDatabaseBuilder(app, SanctaFidesDatabase::class.java).build()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val dao = db.dao()
            AppWidgets.observe(scope, app, dao, UserPreferencesStore(app))
            // finishStartup: the seeds after the recovery barrier, then the app's own redraw.
            dao.insertDefaultHabits(PilgrimageAndHabitsData.defaultHabitsToSeed)
            dao.insertLiturgicalDays(PilgrimageAndHabitsData.defaultLiturgicalDaysToSeed)
            AppWidgets.refreshAtStartup(app)?.join()
            delay(2_500) // well past the observer's one-second grouping
            assertEquals("no second redraw for the startup values", 0L, StartupTrace.value(StartupTrace.Count.WIDGET_OBSERVED))
            assertEquals(1L, StartupTrace.calls(StartupTrace.Span.WIDGET_REFRESH))

            dao.insertCompletion(HabitCompletionLogEntity(habitId = "habit_morning_offering", completionDate = "2026-12-18"))
            withTimeout(10_000) { while (StartupTrace.value(StartupTrace.Count.WIDGET_OBSERVED) < 1) delay(50) }
            delay(1_500)
            assertEquals("a kept habit redraws exactly once", 1L, StartupTrace.value(StartupTrace.Count.WIDGET_OBSERVED))
            assertEquals(2L, StartupTrace.calls(StartupTrace.Span.WIDGET_REFRESH))
            assertEquals(0L, StartupTrace.value(StartupTrace.Count.WIDGET_REFRESH_MAIN))
        } finally {
            scope.cancel()
            db.close()
        }
    }
}
