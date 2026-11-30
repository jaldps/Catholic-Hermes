package com.example.data.update

import android.app.ActivityManager
import android.app.PendingIntent
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageInstaller
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.pm.PackageInfoCompat
import com.example.data.diagnostics.AppLog
import com.example.data.diagnostics.LogEvent
import com.example.data.diagnostics.LogLevel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import okhttp3.Call
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.IOException
import java.net.UnknownHostException
import java.security.MessageDigest
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.coroutineContext

/** Where an update stands. The sheet renders exactly one of these. */
sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data class UpToDate(val installedName: String) : UpdateState
    data class Available(val release: AppRelease, val cancelled: Boolean = false) : UpdateState
    /** [progress] is null while an already downloaded file is being re-verified. */
    data class Downloading(val release: AppRelease, val progress: Float?) : UpdateState
    data class NeedsPermission(val release: AppRelease) : UpdateState
    data class Installing(val release: AppRelease, val sessionId: Int = -1) : UpdateState
    /** Android is waiting for the person to confirm; the sheet can always reopen the prompt. */
    data class Confirm(val release: AppRelease, val intent: Intent, val sessionId: Int = -1) : UpdateState
    data class Failed(val release: AppRelease?, val reason: UpdateFailure) : UpdateState
}

enum class UpdateFailure { CHECK, RATE_LIMIT, DOWNLOAD, VERIFY, STORAGE, SIGNATURE, INCOMPATIBLE, INSTALL }

/**
 * Checks GitHub Releases for a newer Catholic1 build and installs it in place.
 *
 * - Only the sideloaded preview package (`.hermespreview`) updates itself; other
 *   builds never see this.
 * - In-app install downloads the APK, checks its size and SHA-256 against the
 *   release (integrity), checks package, version and signing certificate, then
 *   hands it to Android's PackageInstaller, which always asks the person to
 *   confirm. Android itself refuses an APK signed with another key.
 * - When that is not possible (no permission, no checksum, a failed install),
 *   the person can download the APK in the browser and install it by hand.
 * - Nothing is sent but a plain request to the public GitHub API.
 */
object AppUpdater {
    const val REPO = "jaldps/Catholic-Hermes"
    private const val API = "https://api.github.com/repos/$REPO/releases?per_page=15"
    const val RELEASES_PAGE = "https://github.com/$REPO/releases"
    private const val USER_AGENT = "Catholic1-Android"
    private const val PREFS = "app_update"
    private const val AUTO_INTERVAL_MS = 20L * 60 * 60 * 1000
    private const val RETRY_INTERVAL_MS = 2L * 60 * 60 * 1000

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val client by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build()
    }
    private var work: Job? = null
    private var cleanJob: Job? = null
    @Volatile private var activeCall: Call? = null
    private val cleaned = AtomicBoolean(false)
    @Volatile private var installPermissionDeclared: Boolean? = null

    private val _state = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val state: StateFlow<UpdateState> = _state.asStateFlow()

    /** The newest release found by any check, if it is newer than this build (for the Settings row). */
    private val _available = MutableStateFlow<String?>(null)
    val available: StateFlow<String?> = _available.asStateFlow()

    fun isSupported(context: Context): Boolean = context.packageName.endsWith(".hermespreview")

    fun installed(context: Context): Pair<Long, String> = try {
        val info = context.packageManager.getPackageInfo(context.packageName, 0)
        PackageInfoCompat.getLongVersionCode(info) to (info.versionName ?: "")
    } catch (e: PackageManager.NameNotFoundException) { 0L to "" }

    fun autoCheck(context: Context): Boolean = prefs(context).getBoolean("auto", true)
    fun setAutoCheck(context: Context, on: Boolean) { prefs(context).edit().putBoolean("auto", on).apply() }

    /**
     * On launch (and on every activity recreation): restore the badge and check
     * at most once a day. Old downloads are tidied once per process, never while
     * a download or install is running.
     */
    fun onLaunch(context: Context) {
        if (!isSupported(context)) return
        val app = context.applicationContext
        val (code, name) = installed(app)
        prefs(app).getString("latest_name", null)?.let { latest ->
            val latestCode = prefs(app).getLong("latest_code", -1L).takeIf { it >= 0 }
            val newer = latestCode?.let { it > code } ?: (AppReleaseParser.compareVersions(latest, name) > 0)
            _available.value = latest.takeIf { newer }
        }
        if (work?.isActive != true && cleaned.compareAndSet(false, true)) {
            cleanJob = scope.launch { cleanDownloads(app, keep = null, installedName = name) }
        }
        val now = System.currentTimeMillis()
        val due = now - prefs(app).getLong("last_check", 0L) > AUTO_INTERVAL_MS &&
            now - prefs(app).getLong("last_attempt", 0L) > RETRY_INTERVAL_MS
        if (autoCheck(app) && due) check(app, quiet = true)
    }

    /**
     * Looks for a newer release. A quiet check (on launch) only shows its
     * result when the sheet is waiting for one.
     */
    fun check(context: Context, quiet: Boolean = false) {
        val app = context.applicationContext
        if (!quiet && !isBusy()) _state.value = UpdateState.Checking
        if (work?.isActive == true) return
        work = scope.launch {
            prefs(app).edit().putLong("last_attempt", System.currentTimeMillis()).apply()
            val result = fetchReleases()
            fun publish(state: UpdateState) {
                val current = _state.value
                if (!quiet || current is UpdateState.Idle || current is UpdateState.Checking || current is UpdateState.UpToDate) {
                    _state.value = state
                }
            }
            val releases = result.getOrElse { failure ->
                publish(UpdateState.Failed(null, (failure as? UpdateFailureException)?.reason ?: UpdateFailure.CHECK))
                return@launch
            }
            val (code, name) = installed(app)
            val newest = releases.firstOrNull()
            prefs(app).edit().putLong("last_check", System.currentTimeMillis()).apply {
                if (newest != null) putString("latest_name", newest.versionName).putLong("latest_code", newest.versionCode ?: -1L)
            }.apply()
            val update = newest?.takeIf { AppReleaseParser.isNewer(it, code, name) }
            _available.value = update?.versionName
            publish(if (update != null) UpdateState.Available(update) else UpdateState.UpToDate(name))
        }
    }

    private class UpdateFailureException(val reason: UpdateFailure) : Exception(reason.name)

    private suspend fun fetchReleases(): Result<List<AppRelease>> {
        val call = client.newCall(
            Request.Builder().url(API)
                .header("Accept", "application/vnd.github+json")
                .header("X-GitHub-Api-Version", "2022-11-28")
                .header("User-Agent", USER_AGENT)
                .build()
        )
        activeCall = call
        return try {
            call.execute().use { response ->
                when {
                    response.code == 403 || response.code == 429 -> Result.failure(UpdateFailureException(UpdateFailure.RATE_LIMIT))
                    !response.isSuccessful -> {
                        AppLog.failure(LogEvent.UPDATE_CHECK, level = LogLevel.WARN)
                        Result.failure(UpdateFailureException(UpdateFailure.CHECK))
                    }
                    else -> {
                        val body = response.body?.let { b ->
                            val limit = 2L * 1024 * 1024
                            val source = b.source()
                            // request() returns false at end of stream; true means more than the limit is waiting.
                            if (b.contentLength() > limit || source.request(limit + 1)) null else source.buffer.readUtf8()
                        }
                        val parsed = body?.let(AppReleaseParser::parseOrNull)
                        if (parsed == null) {
                            AppLog.failure(LogEvent.UPDATE_CHECK, level = LogLevel.WARN)
                            Result.failure(UpdateFailureException(UpdateFailure.CHECK))
                        } else Result.success(parsed)
                    }
                }
            }
        } catch (e: IOException) {
            coroutineContext.ensureActive()
            // Being offline is not an app error; keep the error log quiet.
            if (e !is UnknownHostException) AppLog.failure(LogEvent.UPDATE_CHECK, e, LogLevel.WARN)
            Result.failure(UpdateFailureException(UpdateFailure.CHECK))
        } finally {
            activeCall = null
        }
    }

    /** True when this build can install the release itself; otherwise only the browser download is offered. */
    fun canInstallInApp(context: Context, release: AppRelease): Boolean =
        release.sha256 != null && declaresInstallPermission(context)

    /** Downloads (or reuses) the verified APK, then installs it. */
    fun update(context: Context, release: AppRelease) {
        val app = context.applicationContext
        if (work?.isActive == true) return
        work = scope.launch {
            try {
                cleanJob?.join()
                val file = verifiedDownload(app, release) ?: return@launch
                install(app, release, file)
            } catch (e: CancellationException) {
                // cancel() and abandonInstall() already chose what to show (with or without the notice).
                if (_state.value !is UpdateState.Available) _state.value = UpdateState.Available(release)
                throw e
            }
        }
    }

    /** Stops a running download at once (the blocked read is cancelled too). */
    fun cancel() {
        val release = (_state.value as? UpdateState.Downloading)?.release
        work?.cancel()
        activeCall?.cancel()
        if (release != null) _state.value = UpdateState.Available(release)
    }

    /** Abandons an install that is waiting for Android's prompt. */
    fun abandonInstall(context: Context) {
        val (release, id) = when (val s = _state.value) {
            is UpdateState.Installing -> s.release to s.sessionId
            is UpdateState.Confirm -> s.release to s.sessionId
            else -> return
        }
        work?.cancel()
        if (id >= 0) runCatching { context.packageManager.packageInstaller.abandonSession(id) }
        _state.value = UpdateState.Available(release, cancelled = true)
    }

    /** Screenshot tests only: render a state without touching the network. */
    @androidx.annotation.VisibleForTesting
    internal fun showForCapture(state: UpdateState) { _state.value = state }

    /**
     * The sheet is visible again: carry on after the "install unknown apps"
     * setting, and drop an install whose session Android has already closed
     * without telling us (some devices send nothing when the prompt is dismissed).
     */
    fun onResume(context: Context) {
        when (val s = _state.value) {
            is UpdateState.NeedsPermission -> if (installAllowed(context)) update(context, s.release)
            is UpdateState.Installing -> if (s.sessionId >= 0 && !sessionAlive(context, s.sessionId)) {
                _state.value = UpdateState.Available(s.release, cancelled = true)
            }
            is UpdateState.Confirm -> if (s.sessionId >= 0 && !sessionAlive(context, s.sessionId)) {
                _state.value = UpdateState.Available(s.release, cancelled = true)
            }
            else -> Unit
        }
    }

    private fun sessionAlive(context: Context, id: Int): Boolean =
        runCatching { context.packageManager.packageInstaller.getSessionInfo(id) != null }.getOrDefault(false)

    fun openInstallPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}"))
        return openActivity(context, intent)
    }

    /** The fallback: the browser downloads the APK; the person installs it from Downloads. */
    fun openInBrowser(context: Context, url: String): Boolean =
        openActivity(context, Intent(Intent.ACTION_VIEW, Uri.parse(url)).addCategory(Intent.CATEGORY_BROWSABLE))

    fun openConfirmation(context: Context, intent: Intent): Boolean = openActivity(context, intent)

    fun dismissResult() {
        when (_state.value) {
            is UpdateState.Downloading, is UpdateState.Installing, is UpdateState.Confirm,
            is UpdateState.NeedsPermission, UpdateState.Checking -> Unit
            else -> _state.value = UpdateState.Idle
        }
    }

    private fun isBusy() = when (_state.value) {
        is UpdateState.Downloading, is UpdateState.Installing, is UpdateState.Confirm -> true
        else -> false
    }

    // ------------------------------------------------------------------ install

    internal fun onInstallStatus(context: Context, sessionId: Int, status: Int, confirm: Intent?) {
        val (release, id) = when (val s = _state.value) {
            is UpdateState.Installing -> s.release to s.sessionId
            is UpdateState.Confirm -> s.release to s.sessionId
            // A late answer (for example after "Cancel") must not overwrite what the person sees now.
            else -> return
        }
        if (sessionId >= 0 && id >= 0 && sessionId != id) return
        when (status) {
            PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                if (confirm == null) {
                    _state.value = UpdateState.Failed(release, UpdateFailure.INSTALL)
                    return
                }
                // Always keep the prompt reachable from the sheet; open it now only
                // when the app is in front (Android blocks background starts silently).
                _state.value = UpdateState.Confirm(release, confirm, id)
                if (inForeground(context)) openActivity(context, confirm)
            }
            PackageInstaller.STATUS_SUCCESS -> _state.value = UpdateState.Idle
            PackageInstaller.STATUS_FAILURE_ABORTED -> _state.value = UpdateState.Available(release, cancelled = true)
            PackageInstaller.STATUS_FAILURE_CONFLICT -> {
                AppLog.failure(LogEvent.UPDATE_INSTALL)
                // From Android 9 the signer was already compared before asking; a conflict then is something else.
                _state.value = UpdateState.Failed(release,
                    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) UpdateFailure.SIGNATURE else UpdateFailure.INSTALL)
            }
            PackageInstaller.STATUS_FAILURE_INCOMPATIBLE -> {
                AppLog.failure(LogEvent.UPDATE_INSTALL)
                _state.value = UpdateState.Failed(release, UpdateFailure.INCOMPATIBLE)
            }
            PackageInstaller.STATUS_FAILURE_STORAGE -> {
                AppLog.failure(LogEvent.UPDATE_INSTALL)
                _state.value = UpdateState.Failed(release, UpdateFailure.STORAGE)
            }
            else -> {
                AppLog.failure(LogEvent.UPDATE_INSTALL)
                _state.value = UpdateState.Failed(release, UpdateFailure.INSTALL)
            }
        }
    }

    private fun inForeground(context: Context): Boolean {
        val info = ActivityManager.RunningAppProcessInfo()
        ActivityManager.getMyMemoryState(info)
        return info.importance <= ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND
    }

    private suspend fun install(context: Context, release: AppRelease, file: File) {
        coroutineContext.ensureActive()
        if (!installAllowed(context)) {
            _state.value = UpdateState.NeedsPermission(release)
            return
        }
        val pm = context.packageManager
        val (code, _) = installed(context)
        val archive = archiveInfo(pm, file)
        if (archive == null || archive.packageName != context.packageName ||
            PackageInfoCompat.getLongVersionCode(archive) <= code) {
            file.delete()
            _state.value = UpdateState.Failed(release, UpdateFailure.INCOMPATIBLE)
            return
        }
        if (!sameSigner(pm, context.packageName, archive)) {
            file.delete()
            _state.value = UpdateState.Failed(release, UpdateFailure.SIGNATURE)
            return
        }
        coroutineContext.ensureActive()
        _state.value = UpdateState.Installing(release)
        val installer = pm.packageInstaller
        // A session left open by a process that died half way would block nothing, but tidy it.
        installer.mySessions.forEach { runCatching { installer.abandonSession(it.sessionId) } }
        var sessionId = -1
        try {
            val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL)
            params.setAppPackageName(context.packageName)
            params.setSize(file.length())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                params.setPackageSource(PackageInstaller.PACKAGE_SOURCE_DOWNLOADED_FILE)
            }
            coroutineContext.ensureActive()
            sessionId = installer.createSession(params)
            coroutineContext.ensureActive()
            _state.value = UpdateState.Installing(release, sessionId)
            installer.openSession(sessionId).use { session ->
                session.openWrite("base.apk", 0, file.length()).use { out ->
                    file.inputStream().use { input ->
                        val buffer = ByteArray(1 shl 16)
                        while (true) {
                            coroutineContext.ensureActive()
                            val n = input.read(buffer)
                            if (n < 0) break
                            out.write(buffer, 0, n)
                        }
                    }
                    session.fsync(out)
                }
                coroutineContext.ensureActive()
                val flags = PendingIntent.FLAG_UPDATE_CURRENT or
                    (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0)
                val callback = PendingIntent.getBroadcast(
                    context, sessionId,
                    Intent(context, UpdateInstallReceiver::class.java).setPackage(context.packageName),
                    flags
                )
                session.commit(callback.intentSender)
            }
        } catch (e: Exception) {
            if (sessionId >= 0) runCatching { installer.abandonSession(sessionId) }
            // Cancelled by the person (or the session abandoned under us): abandonInstall already set the state.
            if (e is CancellationException) throw e
            if (!coroutineContext.isActive) return
            AppLog.failure(LogEvent.UPDATE_INSTALL, e)
            _state.value = UpdateState.Failed(release, if (e is IOException) UpdateFailure.STORAGE else UpdateFailure.INSTALL)
        }
    }

    @Suppress("DEPRECATION")
    private fun archiveInfo(pm: PackageManager, file: File): PackageInfo? = try {
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) PackageManager.GET_SIGNING_CERTIFICATES
            else PackageManager.GET_SIGNATURES
        pm.getPackageArchiveInfo(file.path, flags)
    } catch (e: Exception) { null }

    /** The downloaded APK is signed by the same key as this app (API 28+; older Android checks at install). */
    @Suppress("DEPRECATION")
    private fun sameSigner(pm: PackageManager, packageName: String, archive: PackageInfo): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return true
        return try {
            val mine = pm.getPackageInfo(packageName, PackageManager.GET_SIGNING_CERTIFICATES).signingInfo
                ?.apkContentsSigners?.map { it.toCharsString() }?.toSet().orEmpty()
            val theirs = archive.signingInfo?.apkContentsSigners?.map { it.toCharsString() }?.toSet().orEmpty()
            // Unknown on either side: let Android decide at install time.
            mine.isEmpty() || theirs.isEmpty() || mine == theirs
        } catch (e: Exception) { true }
    }

    private fun installAllowed(context: Context): Boolean =
        declaresInstallPermission(context) &&
            (Build.VERSION.SDK_INT < Build.VERSION_CODES.O || context.packageManager.canRequestPackageInstalls())

    private fun declaresInstallPermission(context: Context): Boolean = installPermissionDeclared ?: try {
        @Suppress("DEPRECATION")
        val info = context.packageManager.getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
        info.requestedPermissions?.contains("android.permission.REQUEST_INSTALL_PACKAGES") == true
    } catch (e: Exception) { false }.also { installPermissionDeclared = it }

    // ----------------------------------------------------------------- download

    private fun downloads(context: Context) = File(context.noBackupFilesDir, "updates")

    /** Keeps only [keep] (the release being downloaded); with none, keeps APKs newer than this build. */
    private fun cleanDownloads(context: Context, keep: String?, installedName: String) {
        downloads(context).listFiles()?.forEach { f ->
            if (keep != null) {
                if (f.name != keep && f.name != "$keep.part") f.delete()
                return@forEach
            }
            val name = Regex("^Catholic1-(.+)\\.apk$").matchEntire(f.name)?.groupValues?.get(1)
            if (name == null || AppReleaseParser.compareVersions(name, installedName) <= 0) f.delete()
        }
    }

    private suspend fun verifiedDownload(context: Context, release: AppRelease): File? {
        val expected = release.sha256 ?: run {
            _state.value = UpdateState.Failed(release, UpdateFailure.VERIFY)
            return null
        }
        val dir = downloads(context).apply { mkdirs() }
        cleanDownloads(context, keep = release.apkName, installedName = "")
        val target = File(dir, release.apkName)
        if (target.length() == release.apkBytes) {
            _state.value = UpdateState.Downloading(release, null)
            if (sha256(target) == expected) return target
        }
        target.delete()
        // The download, PackageInstaller's own copy and the optimised app.
        if (dir.usableSpace < release.apkBytes * 5 / 2) {
            _state.value = UpdateState.Failed(release, UpdateFailure.STORAGE)
            return null
        }
        val part = File(dir, release.apkName + ".part")
        _state.value = UpdateState.Downloading(release, 0f)
        val digest = MessageDigest.getInstance("SHA-256")
        var written = 0L
        val call = client.newCall(Request.Builder().url(release.apkUrl).header("User-Agent", USER_AGENT).build())
        activeCall = call
        try {
            call.execute().use { response ->
                val body = response.body
                if (!response.isSuccessful || body == null) throw IOException("HTTP ${response.code}")
                body.byteStream().use { input ->
                    part.outputStream().use { out ->
                        val buffer = ByteArray(1 shl 16)
                        var lastShown = 0L
                        while (true) {
                            coroutineContext.ensureActive()
                            val read = input.read(buffer)
                            if (read < 0) break
                            written += read
                            if (written > release.apkBytes) throw IOException("Longer than the release says")
                            out.write(buffer, 0, read)
                            digest.update(buffer, 0, read)
                            if (written - lastShown > 512 * 1024) {
                                lastShown = written
                                _state.value = UpdateState.Downloading(release, written.toFloat() / release.apkBytes)
                            }
                        }
                    }
                }
            }
        } catch (e: CancellationException) {
            part.delete()
            throw e
        } catch (e: IOException) {
            part.delete()
            // A cancelled call surfaces as an IOException: that is the person's choice, not a failure.
            coroutineContext.ensureActive()
            AppLog.failure(LogEvent.UPDATE_DOWNLOAD, e)
            _state.value = UpdateState.Failed(release, UpdateFailure.DOWNLOAD)
            return null
        } finally {
            activeCall = null
        }
        coroutineContext.ensureActive()
        // From here the download can no longer be cancelled: show "Checking the download…" without a Cancel button.
        _state.value = UpdateState.Downloading(release, null)
        val actual = digest.digest().joinToString("") { "%02x".format(it) }
        if (written != release.apkBytes || actual != expected) {
            part.delete()
            AppLog.failure(LogEvent.UPDATE_DOWNLOAD)
            _state.value = UpdateState.Failed(release, UpdateFailure.VERIFY)
            return null
        }
        if (!part.renameTo(target)) {
            part.delete()
            AppLog.failure(LogEvent.UPDATE_DOWNLOAD)
            _state.value = UpdateState.Failed(release, UpdateFailure.STORAGE)
            return null
        }
        return target
    }

    private fun sha256(file: File): String? = try {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(1 shl 16)
            while (true) { val n = input.read(buffer); if (n < 0) break; digest.update(buffer, 0, n) }
        }
        digest.digest().joinToString("") { "%02x".format(it) }
    } catch (e: IOException) { null }

    private fun openActivity(context: Context, intent: Intent): Boolean = try {
        context.startActivity(if (context is android.app.Activity) intent else intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    } catch (e: ActivityNotFoundException) { false } catch (e: SecurityException) { false }

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
