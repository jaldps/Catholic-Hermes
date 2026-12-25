package com.example

import android.app.Application
import android.app.ActivityManager
import android.os.Build
import android.os.Process
import com.example.data.audio.PiperTtsService
import com.example.data.repository.NovenaCatalog
import com.example.data.repository.PrayerDetailsCatalog

class SanctaFidesApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        val process = if (Build.VERSION.SDK_INT >= 28) getProcessName() else {
            getSystemService(ActivityManager::class.java)?.runningAppProcesses
                ?.firstOrNull { it.pid == Process.myPid() }?.processName
        }
        // The speech process does not own the main process's catalogs or log files.
        if (process == packageName + PiperTtsService.PROCESS_SUFFIX) return
        com.example.data.diagnostics.AppLog.initialize(this)
        com.example.data.audio.OratoryAmbience.install(this)
        com.example.data.repository.ConfessionCatalog.install(this)
        NovenaCatalog.install(this)
        PrayerDetailsCatalog.install(this)
        com.example.data.repository.PrayerOccasionsCatalog.install(this)
        com.example.data.repository.QuestionDeeperCatalog.install(this)
        com.example.data.repository.SaintsCatalog.install(this)
        com.example.data.repository.ChapletCatalog.install(this)
        com.example.data.repository.OrdersCatalog.install(this)
        com.example.data.repository.DevotionsCatalog.install(this)
        com.example.data.repository.StudyCoursesCatalog.install(this)
        com.example.data.repository.ReadingPlansCatalog.install(this)
        com.example.data.repository.CatechismStructureCatalog.install(this)
        com.example.data.notices.NoticesCatalog.install(this)
        com.example.data.repository.OnboardingCatalog.install(this)
    }
}
