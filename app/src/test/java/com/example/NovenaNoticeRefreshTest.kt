package com.example

import android.app.Application
import android.app.NotificationManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.test.core.app.ApplicationProvider
import com.example.data.notices.NoticeScheduler
import com.example.data.reminders.REMINDER_CHANNEL_ID
import com.example.data.reminders.ReminderScheduler
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * A02 (V01 review): after a novena day is marked, a novena notice already in the shade is chosen again. With no novena
 * still needing today's day it is withdrawn; a notice the reader already dismissed is not posted again.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class NovenaNoticeRefreshTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val id = "notice_novena_day".hashCode()
    private fun posted() = app.getSystemService(NotificationManager::class.java).activeNotifications.any { it.id == id }

    @Test fun aPostedNoticeWithNothingLeftToPrayTodayIsWithdrawn() {
        ReminderScheduler.ensureChannel(app)
        NotificationManagerCompat.from(app).notify(id, NotificationCompat.Builder(app, REMINDER_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("Novena").build())
        assertTrue(posted())
        runBlocking { NoticeScheduler.refreshPostedNovenaNotice(app) }
        assertFalse(posted())
    }

    @Test fun aDismissedNoticeIsNotPostedAgain() {
        assertFalse(posted())
        runBlocking { NoticeScheduler.refreshPostedNovenaNotice(app) }
        assertFalse(posted())
    }
}
