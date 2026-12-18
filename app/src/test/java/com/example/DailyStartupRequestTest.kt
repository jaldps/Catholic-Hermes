package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.data.diagnostics.StartupTrace
import com.example.data.liturgy.CalendarDate
import com.example.data.models.AppLanguage
import com.example.data.news.DailySaintsFetcher
import com.example.data.repository.CatholicDataRepository
import com.example.data.repository.SaintsCatalog
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Collections
import java.util.Locale

/**
 * Performance plan F2A, point 3 (measured, deliberately left unchanged). The repository starts the day's work as
 * soon as it is built, in the phone's language and the default calendar rules; MainActivity applies the stored
 * language only after the recovery barrier. When both languages agree there is exactly one load and one saint
 * request. When they differ, the first load and one network request are spent on a language the person never sees:
 * the result is never shown, because both the repository and the screens check date, language and rules.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DailyStartupRequestTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val day = CalendarDate(2026, 3, 20)
    private val saintPaths: MutableList<String> = Collections.synchronizedList(mutableListOf())
    private lateinit var deviceLocale: Locale

    private val client = OkHttpClient.Builder().addInterceptor { chain ->
        val request = chain.request()
        saintPaths += request.url.encodedPath
        Response.Builder().request(request).protocol(Protocol.HTTP_1_1).code(404).message("Not found")
            .body("".toResponseBody()).build()
    }.build()

    @Before fun reset() { deviceLocale = Locale.getDefault(); StartupTrace.reset() }
    @After fun restore() { Locale.setDefault(deviceLocale); StartupTrace.reset() }

    private fun repository() = CatholicDataRepository(app, dateProvider = { day }, dateChanges = MutableStateFlow(day),
        saintFetcher = DailySaintsFetcher(client), saintsCatalog = SaintsCatalog { throw java.io.FileNotFoundException(it) })

    private fun loads() = StartupTrace.calls(StartupTrace.Span.DAILY_LOAD)
    private fun saintRequests() = StartupTrace.value(StartupTrace.Count.SAINT_FETCHES)

    @Test fun sameLanguageAsThePhoneLoadsTheDayOnce() = runBlocking {
        Locale.setDefault(Locale.forLanguageTag("es-ES"))
        val repo = repository()
        try {
            repo.applyPersistedLanguage(AppLanguage.ES) // finishStartup, after the recovery barrier
            withTimeout(10_000) { repo.dailyContent.first { it?.language == AppLanguage.ES } }
            delay(500)
            assertEquals(1L, loads())
            assertEquals(1L, saintRequests())
            assertEquals(0L, StartupTrace.value(StartupTrace.Count.DAILY_DISCARDED))
        } finally { repo.close() }
    }

    @Test fun aStoredLanguageOtherThanThePhonesSpendsOneProvisionalLoadAndRequest() = runBlocking {
        Locale.setDefault(Locale.forLanguageTag("pt-BR"))
        val repo = repository()
        try {
            // While MainActivity waits for the recovery barrier and reads the stored preferences:
            val provisional = withTimeout(10_000) { repo.dailyContent.first { it?.language == AppLanguage.PT } }
            withTimeout(10_000) { while (saintPaths.none { it.startsWith("/pt/") }) delay(20) }
            assertEquals(AppLanguage.PT, provisional!!.language)

            repo.applyPersistedLanguage(AppLanguage.ES)
            val shown = withTimeout(10_000) { repo.dailyContent.first { it?.language == AppLanguage.ES } }
            withTimeout(10_000) { while (saintPaths.none { it.startsWith("/es/") }) delay(20) }
            assertEquals(day, shown!!.date)
            assertEquals("one load in the phone's language, one in the stored one", 2L, loads())
            assertEquals(2L, saintRequests())
            assertTrue(saintPaths.any { it.startsWith("/pt/") })
        } finally { repo.close() }
    }
}
