package com.example

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.liturgy.CalendarDate
import com.example.data.models.AppLanguage
import com.example.data.notices.MercyNovenaInvitation
import com.example.data.persistence.PersonalDataCommands
import com.example.data.reminders.ReminderStore
import com.example.ui.screens.MercyNovenaInvitationCard
import com.example.ui.screens.MercyNovenaInvitationSection
import com.example.ui.theme.SanctaFidesTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** A05: the invitation on the Divine Mercy page. Only the person's own press stores or cancels the reminder. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class MercyNovenaInvitationUiTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val app get() = ApplicationProvider.getApplicationContext<Application>()
    private val store by lazy { ReminderStore(app) }
    private val id = MercyNovenaInvitation.NOVENA_ID

    @Before fun reset() = runBlocking {
        store.setPreparationReminder(id, null)
        MercyNovenaInvitation.cancelAlarm(app)
    }

    @After fun close() {
        compose.runOnUiThread { compose.activity.setContent {} }
        compose.waitForIdle()
        runBlocking { PersonalDataCommands.awaitIdle() }
        runBlocking { store.setPreparationReminder(id, null) }
        MercyNovenaInvitation.cancelAlarm(app)
    }

    private fun show(content: @Composable () -> Unit) {
        compose.activity.setContent {
            SanctaFidesTheme(reduceMotion = true) {
                CompositionLocalProvider(LocalInspectionMode provides true) {
                    Column(Modifier.verticalScroll(rememberScrollState())) { content() }
                }
            }
        }
        compose.waitForIdle()
    }

    private val calls = mutableListOf<String>()

    private fun card(today: CalendarDate, chosen: Boolean, language: AppLanguage = AppLanguage.ES) = show {
        MercyNovenaInvitationCard(
            language = language, today = today, window = MercyNovenaInvitation.windowFor(today), chosen = chosen,
            novenaTitle = "Novena a la Divina Misericordia", timeLabel = "9:00", choiceAvailable = true,
            notificationsOff = false, onRemind = { calls += "remind" }, onCancel = { calls += "cancel" },
            onOpenNovena = { calls += "open" }
        )
    }

    private fun exists(tag: String) = compose.onAllNodes(androidx.compose.ui.test.hasTestTag(tag)).fetchSemanticsNodes().isNotEmpty()

    @Test fun beforeGoodFridayTheChoiceIsOfferedAndNothingIsChosenByShowingIt() {
        card(CalendarDate(2026, 3, 1), chosen = false)
        compose.onNodeWithTag("mercy_invitation_window").assertIsDisplayed()
        assertTrue(exists("mercy_invitation_phase_before"))
        assertTrue(!exists("mercy_invitation_cancel") && !exists("mercy_invitation_reminder_on"))
        assertTrue(calls.isEmpty())
        compose.onNodeWithTag("mercy_invitation_remind").performScrollTo().performClick()
        assertEquals(listOf("remind"), calls)
    }

    @Test fun aChosenReminderShowsItsDayAndHourAndCanBeCancelled() {
        card(CalendarDate(2026, 12, 21), chosen = true)
        compose.onNodeWithTag("mercy_invitation_reminder_on").assertIsDisplayed()
        assertTrue(!exists("mercy_invitation_remind"))
        compose.onNodeWithTag("mercy_invitation_cancel").performScrollTo().performClick()
        assertEquals(listOf("cancel"), calls)
    }

    @Test fun onGoodFridayThePassionComesFirstAndNoReminderIsOffered() {
        card(CalendarDate(2026, 4, 3), chosen = false)
        assertTrue(exists("mercy_invitation_phase_good_friday"))
        assertTrue(!exists("mercy_invitation_remind") && !exists("mercy_invitation_cancel"))
    }

    @Test fun aLateVoluntaryStartOnlyOpensTheNovenaWithoutMarkingAnything() {
        card(CalendarDate(2026, 4, 6), chosen = false, language = AppLanguage.PT)
        assertTrue(exists("mercy_invitation_phase_underway"))
        assertTrue(!exists("mercy_invitation_remind") && !exists("mercy_invitation_cancel"))
        compose.onNodeWithTag("mercy_invitation_open").performScrollTo().performClick()
        assertEquals(listOf("open"), calls)
    }

    @Test fun thePersonsPressStoresTheReminderAndTheirCancelRemovesIt() {
        val today = CalendarDate(2026, 12, 21)
        val start = MercyNovenaInvitation.windowFor(today).start.toEpochDay()
        show { MercyNovenaInvitationSection(today, AppLanguage.EN, "Divine Mercy Novena", onOpenNovena = {}) }
        compose.waitUntil(10_000) { exists("mercy_invitation_remind") }
        assertNull(runBlocking { store.preparationSnapshot.first().reminders[id] })
        compose.onNodeWithTag("mercy_invitation_remind").performScrollTo().performClick()
        compose.waitUntil(10_000) { exists("mercy_invitation_cancel") }
        assertEquals(start, runBlocking { store.preparationSnapshot.first().reminders[id] })
        compose.onNodeWithTag("mercy_invitation_cancel").performScrollTo().performClick()
        compose.waitUntil(10_000) { exists("mercy_invitation_remind") }
        assertNull(runBlocking { store.preparationSnapshot.first().reminders[id] })
    }
}
