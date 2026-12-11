package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.data.reminders.GoogleCalendarSync
import com.example.data.reminders.ReminderCatalog
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[34])
class CalendarSelectionSafetyTest {
    private val app=ApplicationProvider.getApplicationContext<Application>()
    private val provider=FakeCalendarProvider.install(app)
    @After fun close(){provider.database.close()}
    @Test fun listsWritableAccountsIncludingContributorWithoutChoosingOne() {
        val options=GoogleCalendarSync.writableCalendars(app)
        assertEquals(setOf(1L,2L),options.map{it.id}.toSet())
        assertEquals(0,provider.count("events"))
    }
    @Test fun chosenCalendarReceivesEventAndLostLocalLinkDoesNotDuplicateIt() {
        val reminder=ReminderCatalog.byId("coronilla")!!
        val first=GoogleCalendarSync.syncReminder(app,reminder,15,0,"es",calendarId=2L)!!
        assertEquals(2L,GoogleCalendarSync.calendarForEvent(app,first))
        val retry=GoogleCalendarSync.syncReminder(app,reminder,15,30,"es",calendarId=2L,existingEventId=null)
        assertEquals(first,retry)
        assertEquals(1,provider.count("events"))
        assertEquals(1,provider.count("reminders"))
    }
    @Test fun legacyEventInAnotherAccountIsNeverOverwritten() {
        provider.database.execSQL("INSERT INTO events (_id,calendar_id,title) VALUES (90,1,'Keep my work event')")
        val event=GoogleCalendarSync.syncReminder(app,ReminderCatalog.byId("coronilla")!!,15,0,"es",calendarId=2L,existingEventId=90L)
        assertNotNull(event);assertNotEquals(90L,event)
        provider.database.rawQuery("SELECT title FROM events WHERE _id=90",null).use {it.moveToFirst();assertEquals("Keep my work event",it.getString(0))}
    }
    @Test fun cachedIdInChosenCalendarMustMatchBothPackageAndReminderMarker() {
        val reminder=ReminderCatalog.byId("coronilla")!!
        val managed=GoogleCalendarSync.syncReminder(app,reminder,15,0,"es",calendarId=2L)!!
        provider.database.execSQL("INSERT INTO events (_id,calendar_id,title,customAppPackage,customAppUri) VALUES (90,2,'Different reminder',?,?)",
            arrayOf(app.packageName,"catholic-hermes://reminder/angelus_midday"))
        provider.database.execSQL("INSERT INTO events (_id,calendar_id,title,customAppPackage,customAppUri) VALUES (91,2,'Different app',?,?)",
            arrayOf("another.app","catholic-hermes://reminder/coronilla"))
        provider.database.execSQL("INSERT INTO events (_id,calendar_id,title) VALUES (92,2,'Unmanaged event')")
        for (wrongId in listOf(90L,91L,92L)) {
            assertEquals(managed,GoogleCalendarSync.syncReminder(app,reminder,15,30,"es",calendarId=2L,existingEventId=wrongId))
        }
        provider.database.rawQuery("SELECT title FROM events WHERE _id IN (90,91,92) ORDER BY _id",null).use {
            val titles=buildList { while(it.moveToNext()) add(it.getString(0)) }
            assertEquals(listOf("Different reminder","Different app","Unmanaged event"),titles)
        }
        assertEquals(4,provider.count("events"))
        assertEquals(1,provider.count("reminders"))
    }
    @Test fun updateRechecksOwnershipIfMarkerChangesAfterLookup() {
        val reminder=ReminderCatalog.byId("coronilla")!!
        val managed=GoogleCalendarSync.syncReminder(app,reminder,15,0,"es",calendarId=2L)!!
        provider.beforeEventUpdate = {
            provider.database.execSQL("UPDATE events SET title='Reassigned event',customAppPackage='another.app' WHERE _id=?",
                arrayOf(managed))
        }
        assertNull(GoogleCalendarSync.syncReminder(app,reminder,15,30,"es",calendarId=2L,existingEventId=managed))
        provider.database.rawQuery("SELECT title,customAppPackage FROM events WHERE _id=?",arrayOf(managed.toString())).use {
            assertTrue(it.moveToFirst())
            assertEquals("Reassigned event",it.getString(0))
            assertEquals("another.app",it.getString(1))
        }
        assertEquals(1,provider.count("events"))
        assertEquals(1,provider.count("reminders"))
    }
    @Test fun readOnlyCalendarCannotReceiveWrites() {
        assertNull(GoogleCalendarSync.syncReminder(app,ReminderCatalog.byId("coronilla")!!,15,0,"es",calendarId=3L))
        assertEquals(0,provider.count("events"))
    }
}
