package com.example.data.news

import com.example.data.diagnostics.LogEvent
import com.example.data.diagnostics.AppLog
import android.content.Context
import android.util.AtomicFile
import com.example.data.models.AppLanguage
import java.io.File
import java.time.LocalDate

/**
 * Keeps the raw readings per source, language and civil date for offline use.
 */
class VaticanReadingsCache(private val dir: File, private val keepDays: Int = 7) {

    companion object {
        fun forContext(context: Context): VaticanReadingsCache = VaticanReadingsCache(context.cacheDir)
        private val NAME = Regex("^(?:vatican|api)-readings-([a-z]{2})-(\\d{4}-\\d{2}-\\d{2})\\.(?:xml|txt)$")
        private val fileLock = Any()
    }

    fun file(language: AppLanguage, isoDate: String): File =
        File(dir, "vatican-readings-${language.name.lowercase()}-$isoDate.xml")

    internal fun apiFile(language: AppLanguage, isoDate: String): File =
        File(dir, "api-readings-${language.code}-$isoDate.txt")

    fun write(language: AppLanguage, isoDate: String, xml: String) = write(file(language, isoDate), isoDate, xml)

    internal fun writeApi(language: AppLanguage, isoDate: String, text: String) = write(apiFile(language, isoDate), isoDate, text)

    private fun write(target: File, isoDate: String, text: String) = synchronized(fileLock) {
        runCatching {
            dir.mkdirs()
            val file = AtomicFile(target)
            val output = file.startWrite()
            try {
                output.write(text.toByteArray(Charsets.UTF_8))
                file.finishWrite(output)
            } catch (failure: Exception) {
                file.failWrite(output)
                throw failure
            }
            prune(isoDate)
        }.onFailure { AppLog.failure(LogEvent.READINGS_CACHE_WRITE, it) }
        Unit
    }

    fun read(language: AppLanguage, isoDate: String): String? = read(file(language, isoDate))

    internal fun readApi(language: AppLanguage, isoDate: String): String? = read(apiFile(language, isoDate))

    private fun read(target: File): String? = synchronized(fileLock) {
        runCatching {
            target.takeIf { it.isFile }?.let { AtomicFile(it).readFully().toString(Charsets.UTF_8) }?.takeIf { it.isNotBlank() }
        }.onFailure { AppLog.failure(LogEvent.READINGS_CACHE_READ, it) }.getOrNull()
    }

    /** Deletes cached feeds older than [keepDays] days before [isoDate]. */
    fun prune(isoDate: String) {
        val today = runCatching { LocalDate.parse(isoDate) }.getOrNull() ?: return
        val oldest = today.minusDays(keepDays.toLong() - 1)
        dir.listFiles()?.forEach { f ->
            val date = NAME.matchEntire(f.name)?.groupValues?.get(2)
                ?.let { runCatching { LocalDate.parse(it) }.getOrNull() } ?: return@forEach
            if (date.isBefore(oldest)) f.delete()
        }
    }
}

/** Which readings the Mass tab and Home show, decided from the feed outcome. */
enum class ReadingsSource { LOADING, VATICAN, BUNDLED }

data class ReadingsChoice(val source: ReadingsSource, val showLocalNote: Boolean)

/**
 * Vatican readings are always primary; the bundled lectionary is used only
 * when neither the network nor the cache produced them. The local note shows
 * when the user's transfer rules celebrate something else that day.
 */
fun chooseReadingsSource(feed: ReadingsResult?, calendarMatches: Boolean): ReadingsChoice = when (feed) {
    null -> ReadingsChoice(ReadingsSource.LOADING, false)
    is ReadingsResult.Success -> ReadingsChoice(ReadingsSource.VATICAN, !calendarMatches)
    is ReadingsResult.Failure -> ReadingsChoice(ReadingsSource.BUNDLED, false)
}

/** Test seam: how a screen obtains the day's readings. */
typealias ReadingsLoader = suspend (AppLanguage, String) -> ReadingsResult

val LocalReadingsLoader = androidx.compose.runtime.compositionLocalOf<ReadingsLoader?> { null }
