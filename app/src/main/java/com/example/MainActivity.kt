package com.example

import com.example.data.diagnostics.LogEvent
import com.example.data.diagnostics.AppLog
import com.example.data.diagnostics.StartupTrace
import android.os.Bundle
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.example.data.audio.LiturgicalTtsManager
import com.example.data.local.SanctaFidesDatabase
import com.example.data.prefs.UserPreferences
import com.example.data.prefs.UserPreferencesStore
import com.example.data.repository.CatholicDataRepository
import com.example.ui.MainApp
import com.example.ui.theme.SanctaFidesTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private companion object {
        const val STATE_PENDING_REMINDER = "pending_reminder"
    }

    private var pendingReminderId by mutableStateOf<String?>(null)
    private var appReady by mutableStateOf(false)

    private lateinit var session: AppSession
    private var restored = false
    private lateinit var preferencesStore: UserPreferencesStore
    private lateinit var repository: CatholicDataRepository
    private lateinit var ttsManager: LiturgicalTtsManager
    private lateinit var backupService: com.example.data.backup.BackupService
    private var backupRecoveryFailed by mutableStateOf(false)
    private var widgetSync: kotlinx.coroutines.Job? = null
    private var contentTrace: StartupTrace.Open? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        contentTrace = StartupTrace.begin(StartupTrace.Span.CONTENT)
        val createTrace = StartupTrace.begin(StartupTrace.Span.CREATE)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // A saved null means the tap was already consumed before the activity was recreated.
        if (savedInstanceState?.containsKey(STATE_PENDING_REMINDER) == true) {
            pendingReminderId = savedInstanceState.getString(STATE_PENDING_REMINDER)
        } else {
            acceptReminderIntent(intent)
        }

        session = androidx.lifecycle.ViewModelProvider(this, AppSession.factory(applicationContext))[AppSession::class.java]
        preferencesStore = session.preferencesStore
        repository = session.repository
        ttsManager = session.ttsManager
        ttsManager.recreating = false
        val dao = StartupTrace.span(StartupTrace.Span.DATABASE) { SanctaFidesDatabase.getInstance(this).dao() }

        backupService = StartupTrace.span(StartupTrace.Span.BACKUP_SERVICE) {
            com.example.data.backup.BackupService.create(applicationContext, preferencesStore)
        }
        finishStartup()

        setContent {
            val storedPreferences by preferencesStore.preferences.collectAsState<UserPreferences, UserPreferences?>(initial = null)
            val preferences = storedPreferences
            if (!appReady || preferences == null) {
                if (backupRecoveryFailed) SanctaFidesTheme(reduceMotion = com.example.ui.design.appReduceMotion(false)) {
                    com.example.ui.backup.BackupRecoverySheet(
                        com.example.data.models.AppLanguage.fromCode(""),
                        onRetry = { finishStartup() }, onExit = { finish() })
                }
                return@setContent
            }

            // The day's liturgical colour lights the whole app (Liturgical Dynamic tint).
            val today by repository.currentDate.collectAsState()
            val liturgicalColorHex = remember(today) {
                runCatching { repository.getLiturgicalDay(today, includeText = false).liturgicalColorHex }.getOrNull()
            }

            androidx.compose.runtime.SideEffect {
                if (contentTrace != null) { contentTrace?.end(); contentTrace = null; StartupTrace.count(StartupTrace.Count.FIRST_CONTENT) }
            }

            SanctaFidesTheme(
                liturgicalColorHex = liturgicalColorHex,
                designLanguage = preferences.designLanguage,
                themePreset = preferences.themePreset,
                darkModeSetting = preferences.darkModeSetting,
                isSerif = preferences.fontFamilyChoice == "SERIF",
                fontScale = preferences.fontSizeScale,
                fontFamilyChoice = preferences.fontFamilyChoice,
                reduceMotion = com.example.ui.design.appReduceMotion(preferences.reduceMotion),
                reduceTransparency = preferences.reduceTransparency,
                highContrast = preferences.highContrast,
                dockIconTint = preferences.dockIconTint
            ) {
                MainApp(
                    repository = repository,
                    dao = dao,
                    ttsManager = ttsManager,
                    preferencesStore = preferencesStore,
                    preferences = preferences,
                    initialReminderId = pendingReminderId,
                    onReminderConsumed = { pendingReminderId = null },
                    backupService = backupService,
                    onBackupRestored = { restored = true; recreate() }
                )
            }
        }
        createTrace.end()
    }

    private fun finishStartup() {
        backupRecoveryFailed = false
        lifecycleScope.launch {
            val readyTrace = StartupTrace.begin(StartupTrace.Span.READY)
            try { StartupTrace.span(StartupTrace.Span.RECOVERY) { backupService.recoverPendingRestore() } }
            catch (e: kotlinx.coroutines.CancellationException) { throw e }
            catch (e: Exception) { AppLog.failure(LogEvent.BACKUP_RECOVERY,e);backupRecoveryFailed = true; readyTrace.end(); return@launch }
            val dao = SanctaFidesDatabase.getInstance(applicationContext).dao()
            com.example.data.persistence.PersonalDataCommands.submit("initial-content") {
                dao.insertDefaultHabits(com.example.data.repository.PilgrimageAndHabitsData.defaultHabitsToSeed)
                dao.insertLiturgicalDays(com.example.data.repository.PilgrimageAndHabitsData.defaultLiturgicalDaysToSeed)
            }
            val stored = StartupTrace.span(StartupTrace.Span.PREFERENCES) { preferencesStore.preferences.first() }
            repository.applyCalendarRules(stored.calendarRules)
            if (stored.hasChosenLanguage) repository.applyPersistedLanguage(stored.language)
            ttsManager.setLanguage(repository.currentLanguage.value)
            appReady = true
            readyTrace.end()
            com.example.data.reminders.ReminderScheduler.rescheduleAll(applicationContext, repository.currentLanguage.value.code)
            // Home-screen widgets follow the data while the app runs (no-op when none is placed).
            if (widgetSync == null) widgetSync = com.example.widget.AppWidgets.observe(lifecycleScope, applicationContext, dao, preferencesStore)
            com.example.widget.AppWidgets.refreshAtStartup(applicationContext)
        }
    }

    override fun onResume() {
        super.onResume()
        if (::ttsManager.isInitialized) ttsManager.refreshAvailability()
        if (appReady) com.example.data.reminders.ReminderScheduler.rescheduleAll(applicationContext, repository.currentLanguage.value.code)
    }

    override fun onPause() {
        super.onPause()
        // Known before any screen is torn down: a recreation is not the person leaving what is being read.
        if (::ttsManager.isInitialized) ttsManager.recreating = isChangingConfigurations && !restored
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        acceptReminderIntent(intent)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(STATE_PENDING_REMINDER, pendingReminderId)
    }

    private fun acceptReminderIntent(intent: Intent?) {
        if (intent != null && (intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY) != 0) return
        if (intent?.action == com.example.data.reminders.ReminderScheduler.ACTION_OPEN_REMINDER) {
            pendingReminderId = intent.getStringExtra(com.example.data.reminders.ReminderScheduler.EXTRA_ID)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // Otherwise AppSession releases the voice and the repository when the activity is really finished.
        if (restored) session.renew()
    }
}
