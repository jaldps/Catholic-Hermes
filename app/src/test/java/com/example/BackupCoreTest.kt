package com.example

import android.content.Context
import android.content.ContextWrapper
import androidx.datastore.preferences.core.*
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.backup.*
import com.example.data.local.*
import com.example.data.persistence.PersonalDataCommands
import com.example.data.prefs.UserPreferencesStore
import com.example.data.practices.FirstMonthPractice
import com.example.data.practices.FirstMonthSeries
import com.example.data.practices.FirstMonthSeriesCodec
import com.example.data.models.AppLanguage
import com.example.data.reminders.ReminderStore
import com.example.data.repository.NovenaCatalog
import com.example.data.temptation.TemptationStore
import com.example.data.models.RosaryMysteryType
import com.example.ui.screens.RosarySessionStore
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.After
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.io.IOException
import java.nio.ByteBuffer
import java.time.LocalDate
import java.time.YearMonth

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BackupCoreTest {
    @get:Rule val folder = TemporaryFolder()
    private val fixtures = mutableListOf<Device>()
    private val password = "Una contraseña única 42"
    private class DeviceContext(base: Context, private val prefix: String): ContextWrapper(base) {
        override fun getApplicationContext(): Context = this
        override fun getSharedPreferences(name: String, mode: Int) = super.getSharedPreferences("$prefix.$name",mode)
    }
    private inner class Device(name: String, today: () -> LocalDate) {
        val context = DeviceContext(ApplicationProvider.getApplicationContext(),name)
        val directory = folder.newFolder(name)
        val job = SupervisorJob()
        private fun data(name: String) = PreferenceDataStoreFactory.create(scope=CoroutineScope(Dispatchers.IO+job)) { File(directory,"$name.preferences_pb") }
        val settingsData = data("settings")
        val store = UserPreferencesStore(context,settingsData)
        val temptation = TemptationStore(context,data("temptation"))
        val reminders = ReminderStore(context,data("reminders"))
        val prefs = BackupPreferences(context,store,temptation,reminders)
        val db = Room.inMemoryDatabaseBuilder(context,SanctaFidesDatabase::class.java).allowMainThreadQueries().build()
        val dao get() = db.backupDao()
        val journal = File(directory,"restore.json")
        val service = BackupService(context,db,prefs,journal,today=today)
        suspend fun seed(label: String) {
            dao.putJournalEntries(listOf(JournalEntryEntity(7,"Private title","Intention","Private diary $label",100,false,"Answer $label")))
            dao.putNovenaProgress(listOf(NovenaProgressEntity("mercy",3,"Intention $label",100,200,false)))
            dao.putNovenaDays(listOf(NovenaDayCompletionEntity("mercy",1,100),NovenaDayCompletionEntity("mercy",2,200),NovenaDayCompletionEntity("mercy",54,300)))
            dao.putMemorizedVerses(listOf(MemorizedVerseEntity("joh-3-16","John 3:16","Sample personal memorized text",true,300)))
            dao.putPrayerStats(listOf(UserPrayerStatsEntity(1,if(label=="source") 4 else 9,3,2,5,1)))
            dao.putHabits(listOf(SpiritualHabitEntity("habit","Prayer","Prayer","Oração","A daily practice","PRAYER","Morning","Favorite",false,1,2,"2026-11-17",3)))
            dao.putHabitLogs(listOf(HabitCompletionLogEntity(5,"habit","2026-11-17",300)))
            dao.putSinLogs(listOf(SinOvercomeLogEntity(4,"ANGER","PATIENCE","HAIL_MARY",300,"Private note $label")))
            dao.putStudyProgress(listOf(ScriptureStudyProgressEntity("lesson","track",true,123,"Study notes $label")))
            store.setLanguage(AppLanguage.PT);store.setDesignLanguage("SANCTUARY");store.setFontFamilyChoice("EB_GARAMOND")
            store.setFontSizeScale(1.3f);store.setReduceTransparency(true);store.setNarrationVoice("pt","leader","chosen-voice")
            store.recordTrackProgress(12)
            store.setPlanStart("bible_year",20_000);store.setPlanDayDone("bible_year",1,true);store.setPlanDayDone("bible_year",2,true);store.setPlanDayDone("bible_year",9,true)
            temptation.recordFall(LocalDate.of(2026,11,17));temptation.recordVictory(LocalDate.of(2026,11,17))
            reminders.setEnabled("coronilla",false);reminders.setTime("coronilla",16,30);reminders.setCalendarEvent("coronilla",77)
            context.getSharedPreferences("reading_position",0).edit().putString("book_id","joh").putInt("chapter",3).commit()
        }
    }
    private fun device(name: String, today: () -> LocalDate = LocalDate::now) = Device(name,today).also { fixtures+=it }
    @After fun release() = runBlocking {
        PersonalDataCommands.awaitIdle()
        fixtures.forEach { it.job.cancelAndJoin();it.db.close() }
    }
    private fun stable(data: BackupData) = data.copy(createdAt=0)
    private suspend fun expect(reason: BackupError, block: suspend () -> Unit) {
        try { block();fail("Expected ${reason.name}") } catch (e: BackupException) { assertEquals(reason,e.reason) }
    }

    @Test fun everyTableAndPortablePreferenceRoundTripsWithoutCachesOrSecrets() = runBlocking {
        val source=device("source");val target=device("target");source.seed("source")
        target.db.dao().insertLiturgicalDay(LiturgicalDayEntity("2026-11-17","Keep cache","Ordinary","Ferial",0,"A","II"))
        target.dao.mark(PersonalDataMigrationEntity("keep-local-marker"))
        target.reminders.setCalendarEvent("coronilla",99)
        val chars=password.toCharArray();val bytes=source.service.export(chars)
        assertTrue(chars.all { it=='\u0000' })
        assertFalse(String(bytes,Charsets.ISO_8859_1).contains("Private diary"))
        val opened=target.service.preview(bytes,password.toCharArray())
        assertEquals(1,opened.summary.journalEntries);assertEquals(1,opened.summary.studyNotes)
        assertEquals(3,opened.summary.novenaDays)
        assertTrue(target.dao.journalEntries().isEmpty()) // Preview is read-only.
        target.service.apply(opened,RestoreMode.REPLACE)
        val expected=source.service.snapshot();val actual=target.service.snapshot()
        assertEquals(stable(expected),stable(actual))
        assertEquals(5,target.db.openHelper.readableDatabase.version)
        assertEquals("Keep cache",target.db.dao().getLiturgicalDay("2026-11-17").first()!!.celebrationTitle)
        assertTrue(target.dao.committed("keep-local-marker"))
        assertEquals(99L,target.reminders.calendarEvents.first()["coronilla"])
        val prefs=target.store.preferences.first()
        assertEquals(AppLanguage.PT,prefs.language);assertEquals("CATHOLIC1",prefs.designLanguage)
        assertEquals("EB_GARAMOND",prefs.fontFamilyChoice);assertEquals(1.3f,prefs.fontSizeScale,0f)
        assertEquals("chosen-voice",prefs.narrationVoices["pt.leader"])
        assertTrue(prefs.reduceTransparency);assertEquals(setOf(12),target.store.visitedQuestions.first())
        assertEquals(1,target.temptation.fellCounts.first()["2026-11-17"])
        assertEquals(com.example.data.repository.PlanProgress(20_000,setOf(1,2,9)),target.store.planProgress.first()["bible_year"])
        assertFalse(target.journal.exists())
    }

    @Test fun theWelcomeProfileAndTimeTravelInTheBackupAndMergeKeepsTheFurthestStep() = runBlocking {
        val source=device("source");val target=device("target")
        val welcomed = { d: Device -> d.context.getSharedPreferences("beginner_journey",0) }
        welcomed(source).edit().putBoolean("welcomed",true).putInt("profile",1).putInt("minutes",10).putInt("step",4).commit()
        val exported=source.service.export(password.toCharArray())
        target.service.apply(target.service.preview(exported,password.toCharArray()),RestoreMode.REPLACE)
        val restored=welcomed(target)
        assertTrue(restored.getBoolean("welcomed",false));assertEquals(1,restored.getInt("profile",-1))
        assertEquals(10,restored.getInt("minutes",-1));assertEquals(4,restored.getInt("step",-1))
        // The restored choice is what the app reads.
        com.example.ui.screens.BeginnerJourneyStore(target.context).let { assertEquals(com.example.ui.screens.JourneyChoice(true,1,10),it.choice()) }
        // Combining keeps the furthest first-steps page and takes the file's profile and time.
        welcomed(target).edit().putInt("profile",0).putInt("minutes",2).putInt("step",6).commit()
        target.service.apply(target.service.preview(exported,password.toCharArray()),RestoreMode.MERGE)
        assertEquals(6,welcomed(target).getInt("step",-1));assertEquals(1,welcomed(target).getInt("profile",-1));assertEquals(10,welcomed(target).getInt("minutes",-1))
    }

    @Test fun wrongPasswordAndDamagedFileNeverChangeData() = runBlocking {
        val source=device("source");val target=device("target");source.seed("source");target.seed("target")
        val original=stable(target.service.snapshot());val file=source.service.export(password.toCharArray())
        expect(BackupError.WRONG_PASSWORD_OR_DAMAGED) { target.service.preview(file,"wrong password".toCharArray()) }
        expect(BackupError.WRONG_PASSWORD_OR_DAMAGED) { target.service.preview(file.copyOf().also { it[it.lastIndex]=(it.last().toInt() xor 1).toByte() },password.toCharArray()) }
        expect(BackupError.INVALID_FILE) { target.service.preview(file.copyOf(12),password.toCharArray()) }
        assertEquals(original,stable(target.service.snapshot()));assertFalse(target.journal.exists())
    }

    @Test fun replacingRemovesOldRowsAndRestoresNotesAndPreferences() = runBlocking {
        val source=device("source");val target=device("target");source.seed("source");target.seed("target")
        target.dao.putJournalEntries(listOf(JournalEntryEntity(99,"Old","Grace","Remove me",999)))
        target.store.setLanguage(AppLanguage.EN);target.store.setFontFamilyChoice("ROBOTO")
        val prepared=target.service.preview(source.service.export(password.toCharArray()),password.toCharArray())
        target.service.apply(prepared,RestoreMode.REPLACE)
        assertEquals(stable(source.service.snapshot()),stable(target.service.snapshot()))
        assertTrue(target.dao.committed("novena-days-v1"))
    }

    @Test fun firstMonthSeriesRoundTripAndMergeNeverCombineDifferentRuns() = runBlocking {
        val source = device("source")
        val target = device("target")
        val friday = FirstMonthPractice.FIRST_FRIDAYS
        val saturday = FirstMonthPractice.FIRST_SATURDAYS
        val january = LocalDate.of(2026, 1, 2)
        source.store.startFirstMonthSeries(friday, january)
        source.store.markFirstMonthSeries(friday, january)
        source.store.markFirstMonthSeries(friday, LocalDate.of(2026, 2, 6))
        source.store.startFirstMonthSeries(saturday, january)
        source.store.markFirstMonthSeries(saturday, LocalDate.of(2026, 1, 3))
        val original = source.store.firstMonthSeries.first()
        assertTrue(original.storageAvailable)
        assertEquals(FirstMonthSeries(january, setOf(YearMonth.of(2026, 1), YearMonth.of(2026, 2))), original[friday])
        assertEquals(FirstMonthSeries(january, setOf(YearMonth.of(2026, 1))), original[saturday])
        val prepared = target.service.preview(source.service.export(password.toCharArray()), password.toCharArray())
        target.service.apply(prepared, RestoreMode.REPLACE)
        assertEquals(original, target.store.firstMonthSeries.first())
        val restart = LocalDate.of(2026, 3, 6)
        target.store.restartFirstMonthSeries(friday, restart)
        target.store.markFirstMonthSeries(friday, restart)
        target.service.apply(prepared, RestoreMode.MERGE)
        val merged = target.store.firstMonthSeries.first()
        assertEquals(FirstMonthSeries(restart, setOf(YearMonth.of(2026, 3)), previousStart = january), merged[friday])
        assertEquals(original[saturday], merged[saturday])
        target.service.apply(prepared, RestoreMode.MERGE)
        assertEquals(merged, target.store.firstMonthSeries.first())
    }

    @Test fun firstMonthSeriesRejectsMalformedBackupAndOldBackupsHaveNoSeries() = runBlocking {
        val source = device("source")
        val target = device("target")
        val practice = FirstMonthPractice.FIRST_FRIDAYS
        val key = FirstMonthSeriesCodec.key(practice)
        val old = source.service.snapshot()
        target.store.startFirstMonthSeries(practice, LocalDate.of(2026, 1, 2))
        val current = target.store.firstMonthSeries.first()
        val prepared = target.service.preview(BackupCodec().encrypt(old, password.toCharArray()), password.toCharArray())
        target.service.apply(prepared, RestoreMode.MERGE)
        assertEquals(current, target.store.firstMonthSeries.first())
        target.service.apply(prepared, RestoreMode.REPLACE)
        assertEquals(FirstMonthSeries(), target.store.firstMonthSeries.first()[practice])
        val bad = old.copy(preferences = old.preferences.map { group ->
            if (group.name == "settings") group.copy(entries = group.entries +
                BackupPreference(key, "STRING", "1|2026-01-02|2026-01|2026-01,2026-03|prev="))
            else group
        })
        expect(BackupError.INVALID_FILE) { BackupValidation.validate(bad) }
    }

    @Test fun firstMonthSeriesCanRestartOrRestoreCorruptLocalValueIndependently() = runBlocking {
        val source = device("source")
        val target = device("target")
        val friday = FirstMonthPractice.FIRST_FRIDAYS
        val saturday = FirstMonthPractice.FIRST_SATURDAYS
        val key = stringPreferencesKey(FirstMonthSeriesCodec.key(friday))
        val start = LocalDate.of(2026, 1, 2)
        source.store.startFirstMonthSeries(friday, start, doneThisMonth = true)
        target.store.startFirstMonthSeries(saturday, start)
        target.settingsData.edit { it[key] = "basura" }
        val damaged = target.store.firstMonthSeries.first()
        assertTrue(damaged.storageAvailable)
        assertFalse(damaged.available(friday))
        assertTrue(damaged.available(saturday))
        expect(BackupError.FIRST_FRIDAYS_DAMAGED) { target.service.export(password.toCharArray()) }
        assertEquals(damaged, target.store.firstMonthSeries.first())
        target.store.restartFirstMonthSeries(friday, start)
        assertTrue(target.store.firstMonthSeries.first().available(friday))
        target.settingsData.edit { it[key] = "basura" }
        val prepared = target.service.preview(source.service.export(password.toCharArray()), password.toCharArray())
        target.service.apply(prepared, RestoreMode.MERGE)
        val restored = target.store.firstMonthSeries.first()
        assertEquals(source.store.firstMonthSeries.first()[friday], restored[friday])
        assertEquals(damaged[saturday], restored[saturday])
        assertTrue(restored.available(friday))
        assertTrue(restored.available(saturday))
        assertNotNull(target.service.export(password.toCharArray()))
    }

    @Test fun firstMonthSeriesIndependentDevicesKeepLongerUnbrokenProgress() = runBlocking {
        val today = LocalDate.of(2026, 5, 15)
        val a = device("source") { today }
        val b = device("target") { today }
        val practice = FirstMonthPractice.FIRST_FRIDAYS
        // Both runs end in May, relative to the injected date.
        val last = YearMonth.from(today)
        val first = last.minusMonths(4)
        a.store.startFirstMonthSeries(practice, practice.dateIn(first))
        for (i in 0L..4L) a.store.markFirstMonthSeries(practice, practice.dateIn(first.plusMonths(i)))
        val later = last.minusMonths(1)
        b.store.startFirstMonthSeries(practice, practice.dateIn(later))
        for (i in 0L..1L) b.store.markFirstMonthSeries(practice, practice.dateIn(later.plusMonths(i)))
        val longer = a.store.firstMonthSeries.first()[practice]
        val prepared = b.service.preview(a.service.export(password.toCharArray()), password.toCharArray())
        b.service.apply(prepared, RestoreMode.MERGE)
        assertEquals(longer, b.store.firstMonthSeries.first()[practice])
    }

    @Test fun damagedSaturdayWithWrongTypeHasItsOwnExportErrorAndCanBeReplaced() = runBlocking {
        val target = device("target")
        val practice = FirstMonthPractice.FIRST_SATURDAYS
        target.settingsData.edit { it[intPreferencesKey(FirstMonthSeriesCodec.key(practice))] = 5 }
        expect(BackupError.FIRST_SATURDAYS_DAMAGED) { target.service.export(password.toCharArray()) }
        assertFalse(target.store.firstMonthSeries.first().available(practice))
        target.store.restartFirstMonthSeries(practice, LocalDate.of(2026, 5, 1))
        assertTrue(target.store.firstMonthSeries.first().available(practice))
        assertNotNull(target.service.export(password.toCharArray()))
    }

    @Test fun unknownFirstMonthPracticeIsOpaqueInBackup() = runBlocking {
        val source = device("source")
        val key = stringPreferencesKey("first_month_series_future")
        source.settingsData.edit { it[key] = "future format" }
        val prepared = source.service.preview(source.service.export(password.toCharArray()), password.toCharArray())
        assertTrue(prepared.data.preferences.any { group -> group.entries.any { it.key == key.name && it.value == "future format" } })
    }

    @Test fun replaceClearsPortablePreferenceGroupsAbsentFromTheFile() = runBlocking {
        val source=device("source");val target=device("target");source.seed("source");target.seed("target")
        val data=source.service.snapshot().let { d -> d.copy(preferences=d.preferences.filter { it.name=="settings" }) }
        val prepared=target.service.preview(BackupCodec().encrypt(data,password.toCharArray()),password.toCharArray())
        target.service.apply(prepared,RestoreMode.REPLACE)
        assertTrue(target.temptation.fellCounts.first().isEmpty())
        assertFalse(target.context.getSharedPreferences("reading_position",0).contains("book_id"))
        assertEquals(AppLanguage.PT,target.store.preferences.first().language)
        assertEquals(77L,target.reminders.calendarEvents.first()["coronilla"]) // This phone's calendar ids remain local.
    }

    @Test fun combiningCollidingIdsKeepsBothNotesAndIsIdempotent() = runBlocking {
        val source=device("source");val target=device("target");source.seed("source");target.seed("target")
        target.store.recordTrackProgress(54)
        target.dao.putStudyProgress(listOf(ScriptureStudyProgressEntity("lesson","track",true,99,"Existing note")))
        val prepared=target.service.preview(source.service.export(password.toCharArray()),password.toCharArray())
        target.service.apply(prepared,RestoreMode.MERGE)
        val once=stable(target.service.snapshot())
        target.service.apply(prepared,RestoreMode.MERGE)
        val twice=stable(target.service.snapshot())
        assertEquals(once,twice)
        assertEquals(2,twice.journalEntries.size);assertEquals(2,twice.sinLogs.size)
        assertEquals(1,twice.habitLogs.size);assertEquals(3,twice.novenaDays.size)
        assertEquals(9,twice.prayerStats.single().rosariesPrayed)
        val notes=twice.studyProgress.single();assertEquals(99,notes.completedTimestamp)
        assertTrue(notes.personalNotes.contains("Existing note"));assertTrue(notes.personalNotes.contains("Study notes source"))
        assertEquals(setOf(12,54),target.store.visitedQuestions.first())
        assertTrue(twice.novenaProgress.single().personalIntention.contains("Intention target"))
        assertTrue(twice.novenaProgress.single().personalIntention.contains("Intention source"))
    }

    @Test fun collidingCustomHabitsAreRemappedTogetherWithTheirLogsOnlyOnce() = runBlocking {
        val source=device("source");val target=device("target");source.seed("source");target.seed("target")
        source.dao.putHabits(source.dao.habits().map { it.copy(isCustom=true,titleEs="Source custom") })
        target.dao.putHabits(target.dao.habits().map { it.copy(isCustom=true,titleEs="Target custom") })
        val prepared=target.service.preview(source.service.export(password.toCharArray()),password.toCharArray())
        repeat(2) { target.service.apply(prepared,RestoreMode.MERGE) }
        assertEquals(2,target.dao.habits().size);assertEquals(2,target.dao.habitLogs().size)
        assertTrue(target.dao.habitLogs().all { log -> target.dao.habits().any { it.id==log.habitId } })
    }

    @Test fun preferenceFailureRollsBackRoomAndAllPreviouslyWrittenPreferences() = runBlocking {
        val source=device("source");val target=device("target");source.seed("source");target.seed("target")
        target.store.setLanguage(AppLanguage.EN)
        val before=stable(target.service.snapshot())
        var failOnce=true
        val failing=object: BackupPreferenceStorage {
            override suspend fun snapshot()=target.prefs.snapshot()
            override suspend fun write(groups: List<BackupPreferenceGroup>) {
                target.prefs.write(groups)
                if(failOnce) { failOnce=false;throw IOException("Simulated storage failure after preference write") }
            }
        }
        val service=BackupService(target.context,target.db,failing,target.journal)
        val prepared=service.preview(source.service.export(password.toCharArray()),password.toCharArray())
        expect(BackupError.STORAGE) { service.apply(prepared,RestoreMode.REPLACE) }
        assertEquals(before,stable(target.service.snapshot()));assertFalse(target.journal.exists())
    }

    @Test fun interruptedCrossStoreCommitRecoversOldPreferencesUnlessRoomCommitted() = runBlocking {
        val target=device("target");target.seed("target")
        val old=target.prefs.snapshot()
        val adapter=Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build().adapter(RestoreJournal::class.java)
        val marker="backup-restore:fixture"
        target.store.setLanguage(AppLanguage.EN)
        target.journal.writeText(adapter.toJson(RestoreJournal(marker,old)))
        target.service.recoverPendingRestore()
        assertEquals(AppLanguage.PT,target.store.preferences.first().language)
        assertFalse(target.journal.exists())
        target.store.setLanguage(AppLanguage.EN)
        target.dao.mark(PersonalDataMigrationEntity(marker))
        target.journal.writeText(adapter.toJson(RestoreJournal(marker,old)))
        target.service.recoverPendingRestore()
        assertEquals(AppLanguage.EN,target.store.preferences.first().language)
        assertFalse(target.journal.exists())
    }

    @Test fun legacyBitmaskAndDaysBeyond31RemainPortableWithoutExportingMigrationTables() = runBlocking {
        val source=device("source");val target=device("target")
        source.dao.putNovenaProgress(listOf(NovenaProgressEntity("54-day",1,"",0,0,false)))
        source.context.getSharedPreferences("novena_extra_days",0).edit().putString("54-day","32,54").commit()
        val prepared=target.service.preview(source.service.export(password.toCharArray()),password.toCharArray())
        assertEquals(1,prepared.summary.activeNovenas)
        target.service.apply(prepared,RestoreMode.REPLACE)
        assertEquals(setOf(1,32,54),target.dao.novenaDays().map { it.dayNumber }.toSet())
        assertTrue(target.dao.novenaDays().all { it.completedAt==0L })
    }

    @Test fun orphanNovenaDaysAcquireParentsWithoutInventingDatesInPreviewAndRestore() = runBlocking {
        val source = device("source"); val target = device("target")
        val known = "novena-del-rosario-de-54-dias"
        val unknown = "future-novena"
        val completions = listOf(
            NovenaDayCompletionEntity(known,54,123L),
            NovenaDayCompletionEntity(unknown,275,456L),
            NovenaDayCompletionEntity(unknown,2,0L)
        )
        // A valid historical file can contain completions without a parent.
        val raw = source.service.snapshot().copy(novenaProgress=emptyList(),novenaDays=completions)
        val prepared = target.service.preview(BackupCodec().encrypt(raw,password.toCharArray()),password.toCharArray())
        assertEquals(2,prepared.summary.activeNovenas)
        assertEquals(2,prepared.summary.novenas)
        assertEquals(completions.toSet(),prepared.data.novenaDays.toSet())
        val parents = prepared.data.novenaProgress.associateBy { it.novenaId }
        assertEquals(NovenaProgressEntity(known,0,"",0L,0L,false),parents[known])
        assertEquals(NovenaProgressEntity(unknown,2,"",0L,0L,false),parents[unknown])
        target.service.apply(prepared,RestoreMode.REPLACE)
        assertEquals(parents,target.dao.novenaProgress().associateBy { it.novenaId })
        assertEquals(completions.toSet(),target.dao.novenaDays().toSet())
        target.service.apply(prepared,RestoreMode.MERGE)
        assertEquals(parents,target.dao.novenaProgress().associateBy { it.novenaId })
        assertEquals(completions.toSet(),target.dao.novenaDays().toSet())
    }

    @Test fun complementaryNovenaBackupsRecalculateCompletionWithoutLosingHistory() = runBlocking {
        val source = device("source"); val target = device("target")
        val id = "novena-del-rosario-de-54-dias"
        source.dao.putNovenaProgress(listOf(NovenaProgressEntity(id,0,"Incoming intention",200L,600L,false)))
        target.dao.putNovenaProgress(listOf(NovenaProgressEntity(id,0,"Local intention",100L,500L,false)))
        source.dao.putNovenaDays((27..54).map { NovenaDayCompletionEntity(id,it,2000L+it) })
        target.dao.putNovenaDays((1..27).map { NovenaDayCompletionEntity(id,it,1000L+it) })
        assertFalse(source.service.snapshot().novenaProgress.single().isCompleted)
        assertFalse(target.service.snapshot().novenaProgress.single().isCompleted)
        val prepared = target.service.preview(source.service.export(password.toCharArray()),password.toCharArray())
        target.service.apply(prepared,RestoreMode.MERGE)
        val once = stable(target.service.snapshot())
        val parent = target.dao.novenaProgress().single()
        assertTrue(parent.isCompleted)
        assertEquals(Int.MAX_VALUE,parent.currentDay)
        assertEquals(100L,parent.startDate)
        assertEquals(600L,parent.lastUpdated)
        assertEquals("Local intention\n\nIncoming intention",parent.personalIntention)
        assertEquals((1..54).toSet(),once.novenaDays.map { it.dayNumber }.toSet())
        assertEquals(1027L,once.novenaDays.single { it.dayNumber==27 }.completedAt)
        assertEquals(0,PreparedBackup(once).summary.activeNovenas)
        target.service.apply(prepared,RestoreMode.MERGE)
        assertEquals(once,stable(target.service.snapshot()))
    }

    @Test fun canonicalCompletionUsesOnlyIndexDayNumbersIncludingSuspendedHistory() = runBlocking {
        val source = device("source")
        val opened = mutableListOf<String>()
        val catalog = NovenaCatalog { file ->
            opened += file
            check(file=="index.json") { "Backup must never open prayer or provenance files" }
            source.context.assets.open("novenas/index.json")
        }
        val triduum = "triduo-a-san-expedito"
        val long = "novena-de-9-meses-de-la-anunciacion"
        val suspended = "novena-de-liberacion-de-maldiciones-ancestrales"
        val incomplete = "novena-a-cristo-rey"
        val unknown = "future-novena"
        val parents = listOf(
            NovenaProgressEntity(triduum,7,"Legacy",0L,0L,false),
            NovenaProgressEntity(long,0,"Long",123L,456L,false),
            NovenaProgressEntity(suspended,0,"Historical",0L,789L,false),
            NovenaProgressEntity(incomplete,0,"Incomplete",10L,20L,true),
            NovenaProgressEntity(unknown,1,"Unknown",0L,0L,true)
        )
        val days = (1..275).map { NovenaDayCompletionEntity(long,it,it.toLong()) } +
            (1..144).map { NovenaDayCompletionEntity(suspended,it,0L) } +
            ((1..8).toList()+54).map { NovenaDayCompletionEntity(incomplete,it,0L) } +
            NovenaDayCompletionEntity(unknown,999,12L)
        val raw = source.service.snapshot().copy(novenaProgress=parents,novenaDays=days)
        val result = BackupMerge.canonicalDays(raw,catalog)
        val byId = result.novenaProgress.associateBy { it.novenaId }
        assertEquals(listOf("index.json"),opened)
        assertEquals(0,catalog.cachedBodyCount())
        assertTrue(byId.getValue(triduum).isCompleted)
        assertTrue(byId.getValue(long).isCompleted)
        assertTrue(byId.getValue(suspended).isCompleted)
        // Having nine rows is not sufficient if required day 9 is absent.
        assertFalse(byId.getValue(incomplete).isCompleted)
        assertTrue(byId.getValue(unknown).isCompleted)
        assertEquals(parents.last(),byId.getValue(unknown))
        assertEquals(parents[2].copy(currentDay=Int.MAX_VALUE,isCompleted=true),byId.getValue(suspended))
        assertTrue(result.novenaDays.containsAll(days))
        assertEquals(setOf(1,2,3),result.novenaDays.filter { it.novenaId==triduum }.map { it.dayNumber }.toSet())
        assertTrue(result.novenaDays.filter { it.novenaId==triduum }.all { it.completedAt==0L })
        assertEquals(result,BackupMerge.canonicalDays(result,catalog))
        assertEquals(listOf("index.json"),opened)
    }

    @Test fun canonicalDaysPreservesHistoricalFlagWhenIndexIsUnavailable() = runBlocking {
        val source = device("source")
        val opened = mutableListOf<String>()
        val unavailable = NovenaCatalog { file ->
            opened += file
            error("fixture missing index")
        }
        val id = "novena-a-cristo-rey"
        val parent = NovenaProgressEntity(id, 1, "Intention", 0L, 10L, true)
        val raw = source.service.snapshot().copy(novenaProgress = listOf(parent), novenaDays = emptyList())
        val result = BackupMerge.canonicalDays(raw, unavailable)
        assertEquals(listOf("index.json"), opened)
        assertEquals(0, unavailable.cachedBodyCount())
        assertEquals(parent, result.novenaProgress.single())
        assertEquals(NovenaDayCompletionEntity(id, 1, 0L), result.novenaDays.single())
    }

    @Test fun legacyLongCompletionSurvivesPreviewReplaceMergeAndExportWithoutInventingDays() = runBlocking {
        val source = device("source"); val target = device("target")
        val id = "novena-del-rosario-de-54-dias"
        val parent = NovenaProgressEntity(id, Int.MAX_VALUE, "Historical intention", 123L, 456L, true)
        val raw = source.service.snapshot().copy(databaseVersion=3,
            novenaProgress=listOf(parent),novenaDays=emptyList())
        val prepared = target.service.preview(BackupCodec().encrypt(raw,password.toCharArray()),password.toCharArray())
        assertEquals(parent,prepared.data.novenaProgress.single())
        assertEquals((1..31).toSet(),prepared.data.novenaDays.map { it.dayNumber }.toSet())
        assertTrue(prepared.data.novenaDays.all { it.completedAt == 0L })
        target.service.apply(prepared,RestoreMode.REPLACE)
        assertEquals(parent,target.dao.novenaProgress().single())
        assertEquals(prepared.data.novenaDays.toSet(),target.dao.novenaDays().toSet())
        val once = stable(target.service.snapshot())
        assertEquals(parent,once.novenaProgress.single())
        target.service.apply(prepared,RestoreMode.MERGE)
        assertEquals(once,stable(target.service.snapshot()))
        val reexported = source.service.preview(target.service.export(password.toCharArray()),password.toCharArray())
        assertEquals(parent,reexported.data.novenaProgress.single())
        assertEquals(prepared.data.novenaDays.toSet(),reexported.data.novenaDays.toSet())
    }

    @Test fun incompleteLegacyMaskAndExplicitIncompleteLongRowsDoNotCertifyCompletion() = runBlocking {
        val source=device("source")
        val id="novena-del-rosario-de-54-dias"
        val parent=NovenaProgressEntity(id,Int.MAX_VALUE,"",123L,456L,true)
        val raw=source.service.snapshot().copy(novenaProgress=listOf(parent),novenaDays=emptyList())
        val partialMask=raw.copy(novenaProgress=listOf(parent.copy(currentDay=1)))
        assertFalse(BackupMerge.canonicalDays(partialMask).novenaProgress.single().isCompleted)
        val explicit=raw.copy(novenaDays=listOf(NovenaDayCompletionEntity(id,54,1000L)))
        val normalized=BackupMerge.canonicalDays(explicit)
        assertFalse(normalized.novenaProgress.single().isCompleted)
        assertEquals((1..31).toSet()+54,normalized.novenaDays.map { it.dayNumber }.toSet())
        assertEquals(1000L,normalized.novenaDays.single { it.dayNumber==54 }.completedAt)
    }

    @Test fun canonicalDaysRejectsOverflowAfterExpandingMasksOrCreatingParents() = runBlocking {
        val source = device("source")
        val raw = source.service.snapshot()
        val unavailable = NovenaCatalog { error("catalog should not be reached") }
        val manyDays = (1..100_000).map { NovenaDayCompletionEntity("legacy-$it", 1, 0L) }
        expect(BackupError.INVALID_FILE) {
            BackupMerge.canonicalDays(raw.copy(novenaDays = manyDays,
                novenaProgress = listOf(NovenaProgressEntity("overflow", 1, "", 0L, 0L, false))), unavailable)
        }
        expect(BackupError.INVALID_FILE) {
            BackupMerge.canonicalDays(raw.copy(novenaDays = manyDays,
                novenaProgress = listOf(NovenaProgressEntity("overflow", 0, "", 0L, 0L, false))), unavailable)
        }
    }

    @Test fun canonicalizationRejectsInvalidDaysAndDuplicateKeysBeforeNormalization() = runBlocking {
        val source = device("source")
        val raw = source.service.snapshot()
        val id = "future-novena"
        for (invalidDay in listOf(0,-1,10_001)) {
            expect(BackupError.INVALID_FILE) {
                BackupMerge.canonicalDays(raw.copy(novenaDays=listOf(NovenaDayCompletionEntity(id,invalidDay,0L))))
            }
        }
        val day = NovenaDayCompletionEntity(id,54,0L)
        expect(BackupError.INVALID_FILE) {
            BackupMerge.canonicalDays(raw.copy(novenaDays=listOf(day,day.copy(completedAt=123L))))
        }
        val parent = NovenaProgressEntity(id,0,"",0L,0L,false)
        expect(BackupError.INVALID_FILE) {
            BackupMerge.canonicalDays(raw.copy(novenaProgress=listOf(parent,parent.copy(personalIntention="Other"))))
        }
    }

    @Test fun formatAndWorkFactorAreBoundedBeforeKeyDerivationAndMetadataIsAuthenticated() = runBlocking {
        val source=device("source");source.seed("source")
        val file=source.service.export(password.toCharArray())
        val version=file.copyOf();ByteBuffer.wrap(version).putInt(8,2)
        expect(BackupError.UNSUPPORTED_VERSION) { source.service.preview(version,password.toCharArray()) }
        val abusive=file.copyOf();ByteBuffer.wrap(abusive).putInt(12,Int.MAX_VALUE)
        expect(BackupError.INVALID_FILE) { source.service.preview(abusive,password.toCharArray()) }
        val changed=file.copyOf();ByteBuffer.wrap(changed).putInt(12,310_001)
        expect(BackupError.WRONG_PASSWORD_OR_DAMAGED) { source.service.preview(changed,password.toCharArray()) }
        val data=source.service.snapshot();val codec=BackupCodec()
        val a=codec.encrypt(data,password.toCharArray());val b=codec.encrypt(data,password.toCharArray())
        assertFalse(a.copyOfRange(16,44).contentEquals(b.copyOfRange(16,44)))
    }

    @Test fun portablePbkdf2MatchesPublishedVectorAndJcaWithUnicodePasswords() {
        fun hex(a:ByteArray)=a.joinToString("") { "%02x".format(it) }
        assertEquals("120fb6cffcf8b32c43e7225256c4f837a86548c92ccc35480805987cb70be17b",hex(BackupCodec.derive("password".toCharArray(),"salt".toByteArray(),1,true)))
        val chars="niño · oração · שלום".toCharArray();val salt=ByteArray(16) { it.toByte() }
        assertArrayEquals(BackupCodec.derive(chars,salt,1000),BackupCodec.derive(chars,salt,1000,true))
    }

    @Test fun migratedChapletPositionSurvivesAnEncryptedBackup() = runBlocking {
        val source = device("source")
        val target = device("target")
        source.context.getSharedPreferences("unfinished_prayer_session", Context.MODE_PRIVATE).edit()
            .putInt("rosary_step", 0)
            .putString("chaplet_id", "corona-san-miguel-raccolta")
            .putInt("chaplet_step", 2)
            .commit()
        val session = requireNotNull(RosarySessionStore.load(source.context))
        assertEquals(3, session.chapletStep)
        RosarySessionStore.save(source.context, session, RosaryMysteryType.JOYFUL)
        val saved = source.service.export(password.toCharArray())
        target.service.apply(target.service.preview(saved, password.toCharArray()), RestoreMode.REPLACE)
        val restored = requireNotNull(RosarySessionStore.load(target.context))
        assertEquals(session.chapletId, restored.chapletId)
        assertEquals(session.chapletStep, restored.chapletStep)
    }

    @Test fun answeredJournalUpdatesMergeIntoTheSameNaturalEntryAndMalformedPreferenceTypesAreRejected() = runBlocking {
        val source=device("source");val target=device("target");source.seed("source")
        val original=source.dao.journalEntries().single()
        target.dao.putJournalEntries(listOf(original.copy(id=42,isAnswered=true,answeredNotes="A received answer")))
        val opened=target.service.preview(source.service.export(password.toCharArray()),password.toCharArray())
        target.service.apply(opened,RestoreMode.MERGE)
        target.service.apply(opened,RestoreMode.MERGE)
        val kept=target.dao.journalEntries().single()
        assertEquals(42L,kept.id);assertTrue(kept.isAnswered);assertTrue(kept.answeredNotes.contains("A received answer"));assertTrue(kept.answeredNotes.contains(original.answeredNotes))
        val invalid=source.service.snapshot().let { data -> data.copy(preferences=data.preferences.map { group ->
            if(group.name!="settings")group else group.copy(entries=group.entries.filter { it.key!="language" }+BackupPreference("language","INT","42"))
        }) }
        expect(BackupError.INVALID_FILE) { BackupCodec().encrypt(invalid,password.toCharArray()) }
        assertEquals(kept,target.dao.journalEntries().single())
    }

}
