package com.example

import android.Manifest
import android.app.AlarmManager
import android.app.Application
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.liturgy.CalendarDate
import com.example.data.liturgy.CalendarRules
import com.example.data.liturgy.LiturgicalCalendar
import com.example.data.local.SanctaFidesDatabase
import com.example.data.notices.MercyNovenaInvitation
import com.example.data.notices.MercyNovenaInvitation.Phase
import com.example.data.notices.NoticeCelebrations
import com.example.data.notices.NoticeProgress
import com.example.data.notices.NoticeScheduler
import com.example.data.persistence.PersonalDataCommands
import com.example.data.reminders.ReminderStore
import com.example.data.repository.NovenaCatalog
import com.example.data.repository.dayNumbers
import com.example.ui.screens.mercyIntentionDay
import com.example.ui.screens.mercyIntentionText
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.LocalDate
import java.util.Calendar

/**
 * A05 pilot: the Divine Mercy novena's private invitation. Two years with different Easter dates, a late voluntary
 * start, existing progress and cancellation. The invitation never adds a feast or precept, never sounds unless the
 * person chose it, and never touches novena progress.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MercyNovenaInvitationTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val store = ReminderStore(app)
    private val alarms get() = shadowOf(app.getSystemService(Context.ALARM_SERVICE) as AlarmManager)
    private val notifications get() = app.getSystemService(NotificationManager::class.java)
    private val id = MercyNovenaInvitation.NOVENA_ID
    private val notificationId = "preparation_$id".hashCode()

    private fun d(y: Int, m: Int, day: Int) = CalendarDate(y, m, day)
    private fun at(date: CalendarDate, hour: Int = 8) = Calendar.getInstance().apply { clear(); set(date.year, date.month - 1, date.day, hour, 0, 0) }
    private fun invitationAlarms() = alarms.scheduledAlarms.filter { shadowOf(it.operation).savedIntent.action == MercyNovenaInvitation.ACTION_FIRE }
    private fun stored(): Long? = runBlocking { store.preparationSnapshot.first().reminders[id] }
    private fun posted() = notifications.activeNotifications.any { it.id == notificationId }

    @Before fun reset() = runBlocking {
        store.setPreparationReminder(id, null)
        MercyNovenaInvitation.cancelAlarm(app)
        notifications.cancelAll()
    }

    @After fun idle() = runBlocking { PersonalDataCommands.awaitIdle() }

    @Test fun twoYearsWithDifferentEasterDatesFollowGoodFridayToTheEveOfDivineMercySunday() {
        val rules = CalendarRules()
        // 2026: Easter 5 April. 2027: Easter 28 March.
        val expected = mapOf(
            2026 to Triple(d(2026, 4, 3), d(2026, 4, 11), d(2026, 4, 12)),
            2027 to Triple(d(2027, 3, 26), d(2027, 4, 3), d(2027, 4, 4))
        )
        for ((year, dates) in expected) {
            val w = MercyNovenaInvitation.windowOf(year)
            assertEquals(dates.first, w.start)
            assertEquals(dates.second, w.lastDay)
            assertEquals(dates.third, w.feast)
            assertEquals(LiturgicalCalendar.goodFriday(year), w.start)
            assertEquals(8L, w.lastDay.toEpochDay() - w.start.toEpochDay()) // nine days, both ends included
            assertTrue(w.lastDay.isoDayOfWeek == 6 && w.feast.isSunday)
            // The general calendar is read, never changed: Good Friday stays Good Friday, the Sunday stays Divine Mercy.
            assertEquals("good_friday", NoticeCelebrations.on(w.start, rules))
            assertEquals(MercyNovenaInvitation.CELEBRATION_ID, LiturgicalCalendar.dayInfo(w.feast, rules).lectionaryKey)
        }
        assertTrue(MercyNovenaInvitation.windowOf(2026).start != MercyNovenaInvitation.windowOf(2027).start)
    }

    @Test fun theWindowShownMovesOnOnlyAfterItsLastDay() {
        assertEquals(d(2026, 4, 3), MercyNovenaInvitation.windowFor(d(2026, 1, 10)).start)
        assertEquals(d(2026, 4, 3), MercyNovenaInvitation.windowFor(d(2026, 4, 11)).start)
        assertEquals(d(2027, 3, 26), MercyNovenaInvitation.windowFor(d(2026, 4, 12)).start)
        assertEquals(d(2027, 3, 26), MercyNovenaInvitation.windowFor(d(2026, 12, 21)).start)
    }

    @Test fun lateVoluntaryStartIsFreeAndNeverReminded() {
        val w = MercyNovenaInvitation.windowOf(2026)
        assertEquals(Phase.BEFORE, MercyNovenaInvitation.phase(d(2026, 4, 2), w))
        assertTrue(MercyNovenaInvitation.canRemind(d(2026, 4, 2), w))
        assertEquals(Phase.GOOD_FRIDAY, MercyNovenaInvitation.phase(d(2026, 4, 3), w))
        assertFalse(MercyNovenaInvitation.canRemind(d(2026, 4, 3), w))
        // Easter Monday: the person may still begin, but nothing is offered to ring.
        assertEquals(Phase.UNDERWAY, MercyNovenaInvitation.phase(d(2026, 4, 6), w))
        assertFalse(MercyNovenaInvitation.canRemind(d(2026, 4, 6), w))
        // An alarm delivered late (stale) never posts, even with the choice stored.
        val start = w.start.toEpochDay()
        assertFalse(MercyNovenaInvitation.shouldPost(start, start, start + 3, novenaInProgress = false))
        assertTrue(MercyNovenaInvitation.shouldPost(start, start, start, novenaInProgress = false))
    }

    @Test fun nothingIsStoredOrScheduledWithoutTheExplicitChoice() = runBlocking {
        assertNull(stored())
        assertFalse(MercyNovenaInvitation.reconcile(app, store, at(d(2026, 3, 1))))
        assertTrue(invitationAlarms().isEmpty())
        // Even an alarm that somehow fired without a choice says nothing.
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        val start = d(2026, 4, 3).toEpochDay()
        assertFalse(MercyNovenaInvitation.onFire(app, start, at(d(2026, 4, 3), 9), store) { false })
        assertFalse(posted())
    }

    @Test fun choosingSetsOneAlarmOnGoodFridayAndCancellingRemovesIt() = runBlocking {
        val w = MercyNovenaInvitation.windowOf(2027)
        store.setPreparationReminder(id, w.start.toEpochDay())
        assertTrue(MercyNovenaInvitation.reconcile(app, store, at(d(2026, 12, 21))))
        repeat(2) { MercyNovenaInvitation.reconcile(app, store, at(d(2026, 12, 22))) }
        val pending = invitationAlarms()
        assertEquals(1, pending.size)
        assertEquals(MercyNovenaInvitation.triggerMillis(w.start.toEpochDay()), pending.single().triggerAtTime)
        assertEquals(w.start.toEpochDay(), shadowOf(pending.single().operation).savedIntent.getLongExtra(MercyNovenaInvitation.EXTRA_DAY, -1))

        MercyNovenaInvitation.cancel(app, store)
        assertNull(stored())
        assertTrue(invitationAlarms().isEmpty())
        // A cancelled reminder that was already in flight posts nothing.
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        assertFalse(MercyNovenaInvitation.onFire(app, w.start.toEpochDay(), at(w.start, 9), store) { false })
        assertFalse(posted())
    }

    @Test fun aChoiceWhoseMomentPassedIsSpentAndNeverRingsLate() = runBlocking {
        val w = MercyNovenaInvitation.windowOf(2026)
        store.setPreparationReminder(id, w.start.toEpochDay())
        assertFalse(MercyNovenaInvitation.reconcile(app, store, at(d(2026, 4, 6))))
        assertNull(stored())
        assertTrue(invitationAlarms().isEmpty())
    }

    @Test fun aLateAlarmOnGoodFridayItselfStillRingsThatDay() = runBlocking {
        // V01: Doze or a reboot after 9:00 on Good Friday must not drop the chosen reminder before it rings.
        val w = MercyNovenaInvitation.windowOf(2026)
        store.setPreparationReminder(id, w.start.toEpochDay())
        assertTrue(MercyNovenaInvitation.reconcile(app, store, at(w.start, 11)))
        assertEquals(w.start.toEpochDay(), stored())
        assertEquals(1, invitationAlarms().size)
    }

    @Test fun onGoodFridayTheReminderPutsThePassionFirstOpensTheOverviewAndIsSpent() = runBlocking {
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        val w = MercyNovenaInvitation.windowOf(2026)
        val day = w.start.toEpochDay()
        store.setPreparationReminder(id, day)
        assertTrue(MercyNovenaInvitation.onFire(app, day, at(w.start, 9), store) { false })
        val posted = notifications.activeNotifications.single { it.id == notificationId }.notification
        assertEquals(NotificationCompat.VISIBILITY_PRIVATE, posted.visibility)
        val body = posted.extras.getCharSequence(NotificationCompat.EXTRA_TEXT).toString()
        assertTrue(body, body.contains("Pasión") || body.contains("Passion") || body.contains("Paixão"))
        assertEquals(MercyNovenaInvitation.NOVENA_ID, NoticeScheduler.novenaTargetOf(MercyNovenaInvitation.openId())?.id)
        assertEquals(0, NoticeScheduler.novenaTargetOf(MercyNovenaInvitation.openId())?.day)
        assertEquals("PRAYERS", NoticeScheduler.actionOf(MercyNovenaInvitation.openId()))
        // One time only: the choice is spent and a second delivery says nothing new.
        assertNull(stored())
        notifications.cancelAll()
        assertFalse(MercyNovenaInvitation.onFire(app, day, at(w.start, 9), store) { false })
        assertFalse(posted())
    }

    @Test fun existingProgressIsLeftAsItIsAndNobodyIsAskedToStartAgain() = runBlocking {
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        val db = Room.inMemoryDatabaseBuilder(app, SanctaFidesDatabase::class.java).allowMainThreadQueries().build()
        try {
            val dao = db.dao()
            val required = NovenaCatalog.default.allNovenas.first { it.id == id }.dayNumbers().toSet()
            required.take(3).forEach { dao.setNovenaDay(id, it, true, required) }
            val progressBefore = dao.novenaProgressOnce()
            val daysBefore = dao.novenaDaySnapshot().first()
            val w = MercyNovenaInvitation.windowOf(2026)
            val inProgress: suspend (Context) -> Boolean = { ctx ->
                NoticeProgress.load(ctx, dao = dao, today = LocalDate.of(2026, 4, 3)).novenas.any { it.id == id }
            }
            assertTrue(inProgress(app))
            MercyNovenaInvitation.choose(app, w, store)
            MercyNovenaInvitation.cancel(app, store)
            store.setPreparationReminder(id, w.start.toEpochDay())
            assertFalse(MercyNovenaInvitation.onFire(app, w.start.toEpochDay(), at(w.start, 9), store, inProgress))
            assertFalse(posted())
            assertNull(stored())
            assertEquals(progressBefore, dao.novenaProgressOnce())
            assertEquals(daysBefore, dao.novenaDaySnapshot().first())
        } finally { db.close() }
    }

    @Test fun combinedDayFollowsCalendarUnlessThereIsAnUnfinishedCycle() {
        assertEquals(1, mercyIntentionDay(d(2027, 3, 25), emptySet()))
        assertEquals(1, mercyIntentionDay(d(2026, 4, 3), emptySet()))
        assertEquals(4, mercyIntentionDay(d(2026, 4, 6), emptySet()))
        assertEquals(9, mercyIntentionDay(d(2027, 4, 3), emptySet()))
        assertEquals(1, mercyIntentionDay(d(2027, 4, 4), emptySet()))
        assertEquals(3, mercyIntentionDay(d(2026, 4, 6), setOf(1, 2, 4)))
        assertEquals(4, mercyIntentionDay(d(2026, 4, 6), (1..9).toSet()))
    }

    @Test fun allIntentionTextsEndBeforeTheWrittenChaplet() {
        val novena = NovenaCatalog { app.assets.open("novenas/$it") }.preload(id)
        assertEquals(9, novena.days.size)
        for (language in com.example.data.models.AppLanguage.entries) {
            val heading = mapOf("en" to "Chaplet of Divine Mercy", "es" to "Coronilla de la Divina Misericordia",
                "pt" to "Terço da Divina Misericórdia").getValue(language.code)
            for (day in novena.days) {
                val full = day.prayer.get(language)
                val intention = requireNotNull(mercyIntentionText(full, language))
                assertTrue(intention.length > 200 && full.startsWith(intention + "\n\n" + heading))
            }
            assertNull(mercyIntentionText("Unknown edition", language))
        }
    }
}
