package com.example

import android.app.AlarmManager
import android.content.Context
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.example.data.diagnostics.StartupTrace
import com.example.data.reminders.ReminderScheduler
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * Performance plan F2A, point 6. Returning from Settings to the Reminders screen asks for the same reconciliation
 * twice in one resume, within one main-thread message: MainActivity.onResume and the screen's own ON_RESUME
 * observer both call rescheduleAll. Each request used to run a full pass (reminders and notices: stores, catalog,
 * triggers and one alarm call per item). Requests made in the same message, or while a pass runs, now share the
 * next pass; a request made after a pass has started still gets a pass of its own, in the latest language, and the
 * alarms left behind are the same.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ReminderRescheduleCoalescingTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val alarms get() = shadowOf(context.getSystemService(Context.ALARM_SERVICE) as AlarmManager)
    private val pass = StartupTrace.Span.RESCHEDULE.label

    @Before fun reset() { StartupTrace.reset(); StartupTrace.timelineEnabled = true; ReminderScheduler.coalesceRequests = true }
    @After fun restore() { StartupTrace.timelineEnabled = false; StartupTrace.reset(); ReminderScheduler.coalesceRequests = true }

    private fun passesStarted() = StartupTrace.timeline().count { it.phase == 'B' && it.name == pass }
    private fun passesEnded() = StartupTrace.timeline().count { it.phase == 'E' && it.name == pass }
    private fun coalesced() = StartupTrace.value(StartupTrace.Count.RESCHEDULE_COALESCED)

    /** Reminder alarms left behind: language carried by each, by reminder. */
    private fun reminderAlarms(): Map<String, String> = alarms.scheduledAlarms
        .map { shadowOf(it.operation).savedIntent }
        .filter { it.action == ReminderScheduler.ACTION_FIRE }
        .associate { it.getStringExtra(ReminderScheduler.EXTRA_ID)!! to it.getStringExtra(ReminderScheduler.EXTRA_LANG)!! }

    private fun allAlarmActions(): List<String> = alarms.scheduledAlarms.map { shadowOf(it.operation).savedIntent.action.orEmpty() }.sorted()

    /** Waits until [requests] requests made since [ended]/[shared] were read are served and no pass is running. */
    private fun awaitServed(requests: Int, ended: Int, shared: Long) = runBlocking {
        withTimeout(20_000) {
            while (passesEnded() - ended + coalesced() - shared < requests || passesEnded() < passesStarted()) delay(20)
        }
    }

    /** [languages] requested in one main-thread message, as in one resume (the test thread is the main thread). */
    private fun requestInOneMessage(vararg languages: String) {
        val ended = passesEnded()
        val shared = coalesced()
        languages.forEach { ReminderScheduler.rescheduleAll(context, it) }
        shadowOf(Looper.getMainLooper()).idle() // the message ends
        awaitServed(languages.size, ended, shared)
    }

    @Test fun oneResumeFromSettingsRunsOnePassInsteadOfTwo() {
        ReminderScheduler.coalesceRequests = false
        requestInOneMessage("es", "es")
        assertEquals("each request used to run its own full pass", 2, passesStarted())
        val separately = reminderAlarms() to allAlarmActions()

        StartupTrace.reset()
        ReminderScheduler.coalesceRequests = true
        requestInOneMessage("es", "es")
        assertEquals(1, passesStarted())
        assertEquals(1L, coalesced())
        assertEquals(2L, StartupTrace.value(StartupTrace.Count.RESCHEDULE_REQUESTS))
        assertEquals(separately, reminderAlarms() to allAlarmActions())
        assertEquals(2, reminderAlarms().size) // the two reminders that are on by default
        assertFalse(ReminderScheduler.schedulingError.value)
    }

    @Test fun theSharedPassUsesTheLatestLanguage() {
        // One pass per request, one after the other: the last language is what stays.
        ReminderScheduler.coalesceRequests = false
        requestInOneMessage("es")
        requestInOneMessage("pt")
        val oneByOne = reminderAlarms()
        assertEquals(setOf("pt"), oneByOne.values.toSet())

        ReminderScheduler.coalesceRequests = true
        requestInOneMessage("en") // a different state in between
        StartupTrace.reset()
        requestInOneMessage("es", "pt")
        assertEquals(1, passesStarted())
        assertEquals(oneByOne, reminderAlarms())
    }

    @Test fun requestsMadeWhileAPassRunsShareTheNextOne() {
        val ended = passesEnded()
        val shared = coalesced()
        runBlocking { ReminderScheduler.requestRuns.lock() } // a pass is running
        ReminderScheduler.rescheduleAll(context, "es")
        shadowOf(Looper.getMainLooper()).idle()
        ReminderScheduler.rescheduleAll(context, "pt") // a later message, still during that pass
        shadowOf(Looper.getMainLooper()).idle()
        ReminderScheduler.requestRuns.unlock()
        awaitServed(2, ended, shared)
        assertEquals("both start after the running pass: one pass serves them", 1, passesStarted())
        assertEquals(1L, coalesced())
        assertEquals(setOf("pt"), reminderAlarms().values.toSet())
    }

    @Test fun aRequestAfterAPassHasStartedGetsItsOwnPass() {
        requestInOneMessage("es")
        assertEquals(1, passesStarted())
        // The pass has read the stores; a later change (a permission granted, a clock change) asks again.
        requestInOneMessage("es")
        assertEquals(2, passesStarted())
        assertEquals(0L, coalesced())
    }

    /**
     * A request that arrives after a pass has taken its language, but before that pass ends, gets a pass of its
     * own in its language: the running pass has already read "es" and cannot carry "pt".
     */
    @Test fun aRequestWhileAPassHoldsItsLanguageGetsASecondPassInThatLanguage() {
        val ended = passesEnded()
        val shared = coalesced()
        runBlocking { ReminderScheduler.reconciliation.lock() } // the next pass stops inside scheduleEnabled
        try {
            ReminderScheduler.rescheduleAll(context, "es")
            shadowOf(Looper.getMainLooper()).idle()
            runBlocking { withTimeout(20_000) { while (passesStarted() < 1) delay(10) } } // it has read "es"
            ReminderScheduler.rescheduleAll(context, "pt")
            shadowOf(Looper.getMainLooper()).idle()
            assertEquals("the first pass is still held", 0, passesEnded() - ended)
        } finally {
            ReminderScheduler.reconciliation.unlock()
        }
        awaitServed(2, ended, shared)
        assertEquals("the later request is not folded into the pass that had already read its language", 2, passesStarted())
        assertEquals(0L, coalesced() - shared)
        assertEquals(setOf("pt"), reminderAlarms().values.toSet())
        assertFalse(ReminderScheduler.schedulingError.value)
    }
}
