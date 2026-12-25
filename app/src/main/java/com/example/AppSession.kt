package com.example

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.audio.LiturgicalTtsManager
import com.example.data.diagnostics.StartupTrace
import com.example.data.prefs.UserPreferencesStore
import com.example.data.repository.CatholicDataRepository

/**
 * PRIV-02: what must outlive a recreation of [MainActivity] (rotation, night mode, text size). Before, each one built a new
 * voice and a new repository and released the old ones, which silenced whatever was being read outside the Rosary.
 * It only holds the application context, never an activity, and is released when the activity is really finished.
 */
internal class AppSession(private val app: Context) : ViewModel() {
    private class Parts(app: Context) {
        val preferencesStore = UserPreferencesStore(app)
        val repository = StartupTrace.span(StartupTrace.Span.REPOSITORY) { CatholicDataRepository(app, preferencesStore) }
        val ttsManager = StartupTrace.span(StartupTrace.Span.VOICE_ENGINE) { LiturgicalTtsManager(app) }
        fun close() { ttsManager.release(); repository.close() }
    }

    private var parts: Parts? = null
    private fun current() = parts ?: Parts(app).also { parts = it }
    val preferencesStore get() = current().preferencesStore
    val repository get() = current().repository
    val ttsManager get() = current().ttsManager

    /** After restoring a backup everything is read again: the next activity gets new parts. */
    fun renew() { parts?.close(); parts = null }

    override fun onCleared() = renew()

    companion object {
        fun factory(app: Context) = viewModelFactory { initializer { AppSession(app.applicationContext) } }
    }
}
