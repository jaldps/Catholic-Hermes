package com.example

import android.app.Application
import android.app.Notification
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.liturgy.CalendarDate
import com.example.data.local.NovenaDayCompletionEntity
import com.example.data.local.NovenaProgressEntity
import com.example.data.local.SanctaFidesDatabase
import com.example.data.models.AppLanguage
import com.example.data.models.LocalizedText
import com.example.data.models.Novena
import com.example.data.models.NovenaDay
import com.example.data.notices.NoticeContext
import com.example.data.notices.NoticeMessage
import com.example.data.notices.NoticeProgress
import com.example.data.notices.NoticeScheduler
import com.example.data.notices.NoticeSelector
import com.example.data.notices.NoticeType
import com.example.data.notices.NoticesCatalog
import com.example.data.notices.NovenaTarget
import com.example.data.notices.PathProgress
import com.example.data.prefs.UserPreferencesStore
import com.example.data.reminders.ReminderScheduler
import com.example.widget.AppWidgets
import com.example.widget.ClockWidget
import com.example.widget.MyPathWidget
import com.example.widget.WidgetContent
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

/**
 * A02 · the novena notice, the «Mi camino» widget and the clock read the same calculation as «Mi camino»: a day marked
 * today is recognised, nothing asks for the next one until tomorrow, a novena prayed today never hides another one,
 * and a tap opens the real day without marking it. No test prints an intention or a note.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class NovenaTodayConsumersTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val db = Room.inMemoryDatabaseBuilder(app, SanctaFidesDatabase::class.java).allowMainThreadQueries().build()
    private val dao = db.dao()
    private val zone = ZoneId.of("America/Sao_Paulo")
    private val today = LocalDate.of(2026, 12, 21)
    private val notices = requireNotNull(NoticesCatalog { File("src/main/assets/notices/notices.json").inputStream() }.load())
    private val blank = LocalizedText("", "", "")
    private val preferences = UserPreferencesStore(app)
    private val nine = (1..9).toSet()

    private fun novena(id: String, title: LocalizedText) =
        Novena(id, title, blank, blank, blank, blank, blank, (1..9).map { NovenaDay(it, blank, "", blank, blank, blank) })
    private val joseph = novena("jose", LocalizedText("Novena a San José", "St. Joseph Novena", "Novena a São José"))
    private val heart = novena("heart", LocalizedText("Novena al Sagrado Corazón de Jesús", "Sacred Heart Novena", "Novena ao Sagrado Coração de Jesus"))

    @After fun close() = db.close()

    private fun at(day: LocalDate, time: LocalTime = LocalTime.of(9, 0), zone: ZoneId = this.zone) =
        LocalDateTime.of(day, time).atZone(zone).toInstant().toEpochMilli()

    /** As the Prayers screen leaves it: the import marker, then dated days. */
    private fun mark(id: String, vararg days: Pair<Int, Long>, startedAt: Long = 1L, intention: String = "") = runBlocking {
        dao.importLegacyNovenaDays(emptyMap())
        dao.insertNovenaDays(days.map { NovenaDayCompletionEntity(id, it.first, it.second) })
        dao.saveNovenaProgress(NovenaProgressEntity(id, 0, intention, startedAt, startedAt, false))
    }

    private fun load(on: LocalDate = today, zone: ZoneId = this.zone, novenas: List<Novena> = listOf(joseph, heart)): PathProgress =
        runBlocking { NoticeProgress.load(app, dao, preferences, on, zone, { novenas }, { emptyList() }) }

    private fun notice(progress: PathProgress, on: LocalDate = today, language: AppLanguage = AppLanguage.ES): NoticeMessage? =
        NoticeSelector.select(NoticeType.NOVENA_DAY, CalendarDate(on.year, on.monthValue, on.dayOfMonth), notices,
            NoticeContext(novena = progress.novenaNotice), language)

    @Test fun dayThreeMarkedTodayAsksNothingMoreUntilTomorrow() {
        mark("jose", 1 to at(today.minusDays(2)), 2 to at(today.minusDays(1)), 3 to at(today))
        val now = load()
        assertEquals("jose", now.novena?.id)
        assertTrue(now.novenaPrayedToday); assertEquals(3, now.novenaDay); assertEquals(4, now.novenaOpenDay)
        // The notice that is still pending today does not claim day 4.
        assertNull(now.novenaNotice); assertNull(notice(now))
        assertEquals("Novena · San José · día 3 de 9 rezado hoy", WidgetContent.novenaLine(now, AppLanguage.ES))
        assertEquals("Novena · St. Joseph · day 3 of 9 prayed today", WidgetContent.novenaLine(now, AppLanguage.EN))
        assertEquals("Novena · São José · dia 3 de 9 rezado hoje", WidgetContent.novenaLine(now, AppLanguage.PT))
        // The widget's novena line still opens day 4, to continue by choice.
        assertEquals(NovenaTarget("jose", 4), now.novenaTarget)
        // A new day: day 4 is asked for, and the notice opens it.
        val tomorrow = load(today.plusDays(1))
        assertFalse(tomorrow.novenaPrayedToday)
        val message = notice(tomorrow, today.plusDays(1))!!
        assertEquals("Hoy es el día 4 de la novena de San José. Reza hoy con confianza.", message.body)
        assertEquals(NovenaTarget("jose", 4), message.novena)
        assertEquals(NovenaTarget("jose", 4), NoticeScheduler.novenaTargetOf(NoticeScheduler.openIdOf(message)))
        // Older readers of the id still land on Prayers.
        assertEquals("PRAYERS", NoticeScheduler.actionOf(NoticeScheduler.openIdOf(message)))
    }

    @Test fun twoNovenasOnePrayedTodayTheNoticeNamesTheOther() {
        // The Sacred Heart was started last and prayed today; St Joseph still waits for today's day.
        mark("jose", 1 to at(today.minusDays(1)), startedAt = 100L)
        mark("heart", 1 to at(today.minusDays(1)), 2 to at(today), startedAt = 200L)
        val progress = load()
        assertEquals(listOf("heart", "jose"), progress.novenas.map { it.id })
        assertEquals("jose", progress.novena?.id); assertFalse(progress.novenaPrayedToday)
        assertTrue(notice(progress)!!.body.contains("San José"))
        assertEquals("Novena · San José · día 2 de 9", WidgetContent.novenaLine(progress, AppLanguage.ES))
        // Both prayed today: no notice; the widget says today is done.
        runBlocking { dao.insertNovenaDays(listOf(NovenaDayCompletionEntity("jose", 2, at(today)))) }
        val done = load()
        assertNull(notice(done))
        assertTrue(WidgetContent.novenaLine(done, AppLanguage.ES)!!.endsWith("rezado hoy"))
    }

    @Test fun unmarkingFinishingAndReopeningRecalculateWithoutTouchingTheIntention() {
        val intention = "intención privada de prueba"
        mark("jose", 1 to at(today.minusDays(2)), 2 to at(today.minusDays(1)), 3 to at(today), intention = intention)
        // Unmark today's day: today asks for day 3 again, once.
        runBlocking { dao.setNovenaDay("jose", 3, false, nine) }
        val unmarked = load()
        assertFalse(unmarked.novenaPrayedToday); assertEquals(3, unmarked.novenaDay); assertEquals(3, unmarked.novenaOpenDay)
        assertEquals("Hoy es el día 3 de la novena de San José. Reza hoy con confianza.", notice(unmarked)!!.body)
        // «Terminar novena»: nothing in progress, nothing to announce, and the intention is kept.
        runBlocking { dao.finishNovena("jose", nine) }
        val finished = load()
        assertNull(finished.novena); assertNull(notice(finished)); assertNull(WidgetContent.novenaLine(finished, AppLanguage.ES))
        assertEquals(intention, runBlocking { dao.getNovenaProgress("jose")!!.personalIntention })
        // Reopened by marking day 1 today: recognised at once.
        runBlocking { dao.setNovenaDay("jose", 1, true, nine) }
        val reopened = load(LocalDate.now(zone), zone)
        assertTrue(reopened.novenaPrayedToday); assertEquals(2, reopened.novenaOpenDay)
        assertEquals(intention, runBlocking { dao.getNovenaProgress("jose")!!.personalIntention })
        // The intention reaches no line a person or a lock screen can read.
        for (state in listOf(unmarked, reopened)) {
            val texts = listOfNotNull(WidgetContent.novenaLine(state, AppLanguage.ES), notice(state)?.body, notice(state)?.title,
                WidgetContent.path(state, AppLanguage.ES).description)
            assertFalse(texts.any { it.contains(intention) })
        }
    }

    @Test fun undatedDaysAreNeverTodayAndTheLinkUsesTheRealNumber() {
        // Imported days carry completedAt = 0: prayed, date unknown.
        mark("jose", 1 to 0L, 2 to 0L, 4 to 0L)
        val progress = load()
        assertFalse(progress.novenaPrayedToday)
        assertEquals(3, progress.novenaDay); assertEquals(3, progress.novenaOpenDay)
        assertEquals("Hoy es el día 3 de la novena de San José. Reza hoy con confianza.", notice(progress)!!.body)
    }

    @Test fun aTripMovesOnlyTodayNeverTheProgress() {
        // Marked at 22:30 in São Paulo: in Lisbon it is already the next day.
        mark("jose", 1 to at(today, LocalTime.of(22, 30)))
        val lisbon = ZoneId.of("Europe/Lisbon")
        assertTrue(load().novenaPrayedToday)
        val abroad = load(today, lisbon)
        assertFalse(abroad.novenaPrayedToday); assertEquals(2, abroad.novenaOpenDay)
        assertTrue(load(today.plusDays(1), lisbon).novenaPrayedToday)
        assertEquals(listOf(1), runBlocking { dao.novenaDaysOnce("jose").map { it.dayNumber } })
    }

    @Test fun theLockScreenShowsOnlyTheNovenaNoticeTitleAndNeedsNoFullScreen() {
        mark("jose", 1 to at(today.minusDays(1)))
        val message = notice(load())!!
        val notification = NoticeScheduler.buildNotification(app, message)
        assertEquals(Notification.VISIBILITY_PRIVATE, notification.visibility)
        assertNotNull(notification.publicVersion)
        val locked = notification.publicVersion!!
        assertEquals("Novena: día 2", locked.extras.getCharSequence(Notification.EXTRA_TITLE).toString())
        assertNull(locked.extras.getCharSequence(Notification.EXTRA_TEXT))
        assertNull(notification.fullScreenIntent)
        // The tap opens the novena's day 2.
        val tap = shadowOf(notification.contentIntent).savedIntent
        assertEquals(NovenaTarget("jose", 2), NoticeScheduler.novenaTargetOf(tap.getStringExtra(ReminderScheduler.EXTRA_ID)))
        // Other notices keep their usual look.
        val sunday = NoticeSelector.select(NoticeType.SUNDAY_MASS, CalendarDate(2026, 12, 19), notices, NoticeContext(), AppLanguage.ES)!!
        assertNull(NoticeScheduler.buildNotification(app, sunday).publicVersion)
    }

    @Test fun smallAndLargeClockShowThePreceptAndTheNovenaTogether() {
        mark("jose", 1 to at(today.minusDays(1)), 2 to at(today))
        val progress = load()
        val line = WidgetContent.novenaLine(progress, AppLanguage.ES)!!
        // Sunday Mass, and a holy day of obligation the reader keeps (8 December 2026, a Tuesday).
        val days = listOf(LocalDate.of(2026, 12, 6) to emptySet(), LocalDate.of(2026, 12, 8) to setOf("immaculate_conception"))
        for ((date, obligations) in days) for (size in listOf(ClockWidget.Size.COMPACT, ClockWidget.Size.TALL)) {
            val view = ClockWidget.views(app, 1, AppLanguage.ES, date, 0, null, null, size = size, hour = 10,
                obligationDays = obligations, novenaLine = line, novenaTarget = progress.novenaTarget).apply(app, FrameLayout(app))
            val id = if (size == ClockWidget.Size.COMPACT) R.id.widget_clock_observance_inline else R.id.widget_clock_observance
            val shown = view.findViewById<TextView>(id)
            assertEquals(View.VISIBLE, shown.visibility)
            val lines = shown.text.toString().split("\n")
            assertEquals("$date $size: «${lines}»", 2, lines.size)
            assertTrue(lines[0].startsWith("Hoy · ")); assertEquals(line, lines[1])
        }
        // The «Mi camino» widget's novena line opens the next day; the rest still opens «Mi camino».
        val path = MyPathWidget.views(app, WidgetContent.path(progress, AppLanguage.ES)).apply(app, FrameLayout(app))
        assertEquals(line, path.findViewById<TextView>(R.id.widget_novena).text.toString())
        val open = shadowOf(AppWidgets.novenaIntent(app, "widget_path", progress.novenaTarget!!)).savedIntent
        assertEquals(NovenaTarget("jose", 3), NoticeScheduler.novenaTargetOf(open.getStringExtra(ReminderScheduler.EXTRA_ID)))
    }
}
