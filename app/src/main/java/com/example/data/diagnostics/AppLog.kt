package com.example.data.diagnostics

import android.content.Context
import com.example.data.repository.CatechismWebPolicy
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.URI
import java.time.Instant
import java.util.UUID
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.Callable
import java.util.concurrent.ExecutionException
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit

/** Fixed events; the only URL detail is a sanitized official Catechism archive page. */
enum class LogEvent(val tag: String, val description: String) {
    BIBLE_EDITIONS("Bible", "Edition catalog could not be read"),
    BIBLE_BOOK_LIST("Bible", "Edition book list could not be read"),
    BIBLE_BOOK("Bible", "Edition book could not be read"),
    BIBLE_BUNDLED("Bible", "Bundled Bible could not be read"),
    PRAYER_CATALOG("Assets", "Prayer catalog could not be read"),
    QUESTION_CATALOG("Assets", "Question catalog could not be read"),
    SAINT_CATALOG("Assets", "Saint catalog could not be read"),
    CHAPLET_CATALOG("Assets", "Chaplet catalog could not be read"),
    ORDER_CATALOG("Assets", "Order catalog could not be read"),
    DEVOTION_CATALOG("Assets", "Devotion catalog could not be read"),
    CONFESSION_CATALOG("Assets", "Confession catalog could not be read"),
    COURSE_CATALOG("Assets", "Study course catalog could not be read"),
    PLAN_CATALOG("Assets", "Reading plan catalog could not be read"),
    CATECHISM_STRUCTURE("Assets", "Catechism structure could not be read; using the outline"),
    CATECHISM_VIEWER_STYLE("Catechism", "Official page did not match the expected layout"),
    NOTICE_CATALOG("Assets", "Liturgical notice catalog could not be read"),
    ONBOARDING_CATALOG("Assets", "Onboarding catalog could not be read"),
    ONBOARDING_TARGET("Assets", "Onboarding suggestion target is not in its catalog; opened its screen"),
    NOVENA_PROVENANCE("Assets", "Novena provenance could not be read"),
    NOVENA_CATALOG("Assets", "Novena catalog could not be loaded"),
    HTTP_REQUEST("Network", "HTTP request failed"),
    HTTP_BODY("Network", "HTTP response could not be read"),
    NEWS_FEED("Network", "News feed could not be loaded"),
    READINGS_FEED("Network", "Readings feed could not be loaded"),
    READINGS_PARSE("Network", "Readings feed could not be parsed"),
    READINGS_CACHE_WRITE("Cache", "Readings cache could not be written"),
    READINGS_CACHE_READ("Cache", "Readings cache could not be read"),
    VERSE_FETCH("Network", "Daily verse could not be loaded"),
    VERSE_PARSE("Network", "Daily verse response could not be parsed"),
    PERSONAL_WRITE("Database", "Personal data write failed"),
    PREFERENCES_READ("Preferences", "Stored preferences could not be read"),
    BACKUP_RECOVERY("Backup", "Pending restore could not be recovered"),
    BACKUP_WRITE("Backup", "Restore could not be completed"),
    BACKUP_ROLLBACK("Backup", "Restore preferences could not be rolled back"),
    REMINDER_EXACT("Reminders", "Exact alarm permission unavailable; using fallback"),
    REMINDER_SCHEDULE("Reminders", "Reminders could not be scheduled"),
    TTS_RECEIVER("Audio", "Audio interruption receiver could not be registered"),
    TTS_SERVICE("Audio", "Narration service operation failed"),
    TTS_TONE("Audio", "Narration tone could not be initialized"),
    TTS_PREFERENCES("Audio", "Narration preferences could not be read"),
    TTS_LANGUAGE("Audio", "Narration language could not be applied"),
    TTS_ENGINE("Audio", "Speech engine initialization failed"),
    TTS_PLAYBACK("Audio", "Speech engine refused or failed an utterance"),
    TTS_VOICE_DOWNLOAD("Audio", "Offline voice installation or removal failed"),
    REPORT_SHARE("Diagnostics", "Error report could not be shared"),
    UPDATE_CHECK("Update", "Release list could not be read"),
    UPDATE_DOWNLOAD("Update", "Update download failed"),
    UPDATE_INSTALL("Update", "Update could not be installed"),
    CRASH("Crash", "The app closed because of an unexpected error")
}

enum class LogLevel { WARN, ERROR }

enum class CatechismStyleFailure { NO_PARAGRAPHS, SELECTOR_EMPTY, TEXT_HIDDEN, SCRIPT_ERROR, TIMEOUT }

internal object SafeLogFormat {
    private val identifier=Regex("[A-Za-z0-9_.$<>-]{1,180}")
    private val source=Regex("[A-Za-z0-9_$-]{1,100}\\.(kt|java)")
    private fun symbol(value:String)=value.takeIf(identifier::matches) ?: "redacted"

    private val catechismPath = Regex("/archive/(?:catechism_sp|ENG0015|cathechism_po)/[A-Za-z0-9_./%\\-]{1,220}\\.html?", RegexOption.IGNORE_CASE)

    /** No arbitrary detail channel: just a known archive path and an enum. */
    fun catechismStyle(url: String, reason: CatechismStyleFailure, time: Instant): String {
        val safeUrl = runCatching {
            require(CatechismWebPolicy.isOfficial(url))
            val path = URI(url).rawPath
            require(catechismPath.matches(path) && ".." !in path && '%' !in path.replace("%20", ""))
            "https://www.vatican.va$path"
        }.getOrDefault("redacted")
        val event = LogEvent.CATECHISM_VIEWER_STYLE
        return "$time WARN [${event.tag}] ${event.description}; reason=${reason.name}; url=$safeUrl\n"
    }

    /** Never uses message, localizedMessage, toString, cause or suppressed exceptions. */
    fun render(event:LogEvent, error:Throwable?, time:Instant, level:LogLevel, frames:Int=4):String = buildString {
        val prefix="$time ${level.name} [${event.tag}] "
        append(prefix).append(event.description)
        error?.let {append("; ").append(symbol(it.javaClass.name))}
        append('\n')
        // A crash also names its causes (class names only) so the failing line can be found.
        if(frames>4) generateSequence(error?.cause) {it.cause}.take(4).forEach {append(prefix).append("caused by ").append(symbol(it.javaClass.name)).append('\n')}
        val trace=if(frames>4) (generateSequence(error) {it.cause}.lastOrNull() ?: error)?.stackTrace else error?.stackTrace
        trace?.take(frames)?.forEach { frame ->
            val file=frame.fileName?.takeIf(source::matches) ?: "source"
            append(prefix).append("at ").append(symbol(frame.className)).append('.')
                .append(symbol(frame.methodName)).append('(').append(file).append(':')
                .append(frame.lineNumber.coerceAtLeast(0)).append(")\n")
        }
    }
}

/** Two private files, each bounded to 256 KiB. The same lock protects appends and report snapshots. */
internal class RollingAppLog(private val dir:File, private val limit:Int=256*1024) {
    val current get()=File(dir,"current.log")
    val previous get()=File(dir,"previous.log")

    @Synchronized fun append(entry:String) {
        val bytes=entry.toByteArray(Charsets.UTF_8)
        require(bytes.size<=limit) {"Diagnostic entry exceeds file limit"}
        if(!dir.isDirectory&&!dir.mkdirs())throw IOException("Diagnostic directory unavailable")
        if(current.length()+bytes.size>limit) {
            if(previous.exists()&&!previous.delete())throw IOException("Diagnostic rotation failed")
            if(current.exists()&&!current.renameTo(previous))throw IOException("Diagnostic rotation failed")
        }
        FileOutputStream(current,true).use {it.write(bytes)}
    }

    @Synchronized fun snapshot(reports:File):File {
        if(!reports.isDirectory&&!reports.mkdirs())throw IOException("Report directory unavailable")
        val file=File(reports,"error-report-${UUID.randomUUID()}.txt")
        try {
            file.outputStream().use { output ->
                output.write("Catholic Hermes — local technical error report\nNo exception messages, personal text or backup content. Only sanitized official Catechism page URLs.\n\n".toByteArray(Charsets.UTF_8))
                listOf(previous,current).filter {it.isFile}.forEach {log -> log.inputStream().use {it.copyTo(output)}}
            }
        } catch(e:Exception) {file.delete();throw e}
        // Retain a few stable snapshots for the recipient; never expose the live log files.
        reports.listFiles()?.filter {it.name.startsWith("error-report-")&&it.extension=="txt"&&it!=file}
            ?.sortedByDescending {it.lastModified()}?.drop(2)?.forEach {it.delete()}
        return file
    }
}

object AppLog {
    @Volatile private var destination:RollingAppLog?=null
    @Volatile private var directory:File?=null
    private val worker=ThreadPoolExecutor(1,1,0,TimeUnit.MILLISECONDS,ArrayBlockingQueue<Runnable>(128),
        {work -> Thread(work,"hermes-diagnostics").apply {isDaemon=true}},ThreadPoolExecutor.AbortPolicy())

    @Synchronized fun initialize(context:Context) {
        try {
            val dir=File(context.applicationContext.filesDir,"diagnostics")
            if(directory!=dir) {directory=dir;destination=RollingAppLog(dir)}
        } catch(_:Exception) {destination=null;directory=null}
        installCrashRecorder()
    }

    /** Best effort, off the caller thread; a failed log must never change the operation's behavior. */
    fun failure(event:LogEvent, error:Throwable?=null, level:LogLevel=LogLevel.ERROR) {
        if(error is CancellationException)return
        val log=destination ?: return
        try {
            val entry=SafeLogFormat.render(event,error,Instant.now(),level)
            worker.execute {try {log.append(entry)} catch(_:Exception) { /* No recursion or logcat payloads. */ }}
        } catch(_:Exception) { /* Queue full or diagnostic unavailable: leave app behavior unchanged. */ }
    }

    fun catechismViewerStyle(url: String, reason: CatechismStyleFailure) {
        val log = destination ?: return
        try {
            val entry = SafeLogFormat.catechismStyle(url, reason, Instant.now())
            worker.execute { try { log.append(entry) } catch (_: Exception) {} }
        } catch (_: Exception) { /* Diagnostics must not affect the viewer. */ }
    }

    /**
     * Records an uncaught crash synchronously (the process is about to die), then lets the system handler
     * close the app as before. Class and method names only: no messages, like every other entry.
     */
    @Synchronized fun installCrashRecorder() {
        val previous=Thread.getDefaultUncaughtExceptionHandler()
        if(previous is CrashRecorder)return
        Thread.setDefaultUncaughtExceptionHandler(CrashRecorder(previous))
    }

    private class CrashRecorder(private val next:Thread.UncaughtExceptionHandler?):Thread.UncaughtExceptionHandler {
        override fun uncaughtException(thread:Thread, error:Throwable) {
            try {destination?.append(SafeLogFormat.render(LogEvent.CRASH,error,Instant.now(),LogLevel.ERROR,frames=40))} catch(_:Throwable) {}
            next?.uncaughtException(thread,error)
        }
    }

    /** Queued behind earlier events so the shared snapshot contains all accepted writes. */
    suspend fun createReport(context:Context):File=withContext(Dispatchers.IO) {
        initialize(context)
        val log=checkNotNull(destination)
        val reports=File(context.applicationContext.cacheDir,"error-reports")
        val future=worker.submit(Callable {log.snapshot(reports)})
        try {future.get()} catch(e:ExecutionException) {throw(e.cause ?: e)}
    }
}
