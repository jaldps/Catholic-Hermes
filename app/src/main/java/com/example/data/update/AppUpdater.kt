package com.example.data.update

import android.app.PendingIntent
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.pm.PackageInfoCompat
import com.example.data.diagnostics.AppLog
import com.example.data.diagnostics.LogEvent
import com.example.data.network.awaitText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.IOException
import java.security.MessageDigest
import java.util.concurrent.TimeUnit
import kotlin.coroutines.coroutineContext

/** Where an update stands. The sheet renders exactly one of these. */
sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data class UpToDate(val installedName: String) : UpdateState
    data class Available(val release: AppRelease, val cancelled: Boolean = false) : UpdateState
    data class Downloading(val release: AppRelease, val progress: Float) : UpdateState
    data class NeedsPermission(val release: AppRelease) : UpdateState
    data class Installing(val release: AppRelease) : UpdateState
    /** Android asked for confirmation but the dialog could not be opened from the background. */
    data class Confirm(val release: AppRelease, val intent: Intent) : UpdateState
    data class Failed(val release: AppRelease?, val reason: UpdateFailure) : UpdateState
}

enum class UpdateFailure { CHECK, DOWNLOAD, VERIFY, STORAGE, INCOMPATIBLE, INSTALL }

/**
 * Checks GitHub Releases for a newer Catholic1 build and installs it in place.
 *
 * - Only the sideloaded preview package (`.hermespreview`) updates itself; other
 *   builds never see this.
 * - In-app install downloads the APK, checks its size and SHA-256 against the
 *   release, checks the package and version, then hands it to Android's
 *   PackageInstaller, which always asks the person to confirm. Android itself
 *   refuses an APK signed with another key.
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

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val client by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build()
    }
    private var work: Job? = null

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

    /** On launch: tidy old downloads, restore the badge, and check at most once a day. */
    fun onLaunch(context: Context) {
        if (!isSupported(context)) return
        val app = context.applicationContext
        val (code, name) = installed(app)
        prefs(app).getString("latest_name", null)?.let { latest ->
            val latestCode = prefs(app).getLong("latest_code", -1L).takeIf { it >= 0 }
            val newer = latestCode?.let { it > code } ?: (AppReleaseParser.compareVersions(latest, name) > 0)
            _available.value = latest.takeIf { newer }
        }
        scope.launch { cleanDownloads(app, name) }
        val due = System.currentTimeMillis() - prefs(app).getLong("last_check", 0L) > AUTO_INTERVAL_MS
        if (autoCheck(app) && due) check(app, quiet = true)
    }

    /** Looks for a newer release. A quiet check never shows a failure. */
    fun check(context: Context, quiet: Boolean = false) {
        val app = context.applicationContext
        if (work?.isActive == true) return
        if (!quiet) _state.value = UpdateState.Checking
        work = scope.launch {
            val json = client.awaitText(
                Request.Builder().url(API)
                    .header("Accept", "application/vnd.github+json")
                    .header("User-Agent", USER_AGENT)
                    .build()
            )
            val releases = json?.let(AppReleaseParser::parse)
            if (releases == null) {
                AppLog.failure(LogEvent.UPDATE_CHECK, level = com.example.data.diagnostics.LogLevel.WARN)
                if (!quiet) _state.value = UpdateState.Failed(null, UpdateFailure.CHECK)
                return@launch
            }
            val (code, name) = installed(app)
            val newest = releases.firstOrNull()
            prefs(app).edit().putLong("last_check", System.currentTimeMillis()).apply {
                if (newest != null) putString("latest_name", newest.versionName).putLong("latest_code", newest.versionCode ?: -1L)
            }.apply()
            val update = newest?.takeIf { AppReleaseParser.isNewer(it, code, name) }
            _available.value = update?.versionName
            val current = _state.value
            if (!quiet || current is UpdateState.Idle || current is UpdateState.UpToDate) {
                _state.value = if (update != null) UpdateState.Available(update) else UpdateState.UpToDate(name)
            }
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
                val file = verifiedDownload(app, release) ?: return@launch
                install(app, release, file)
            } catch (e: CancellationException) {
                _state.value = UpdateState.Available(release)
                throw e
            }
        }
    }

    fun cancel() { work?.cancel() }

    /** Screenshot tests only: render a state without touching the network. */
    @androidx.annotation.VisibleForTesting
    internal fun showForCapture(state: UpdateState) { _state.value = state }

    /** Called when the person comes back from the "install unknown apps" setting. */
    fun resumeAfterPermission(context: Context) {
        val waiting = _state.value as? UpdateState.NeedsPermission ?: return
        if (installAllowed(context)) update(context, waiting.release)
    }

    fun openInstallPermission(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}"))
        openActivity(context, intent)
    }

    /** The fallback: the browser downloads the APK; the person installs it from Downloads. */
    fun openInBrowser(context: Context, url: String): Boolean =
        openActivity(context, Intent(Intent.ACTION_VIEW, Uri.parse(url)).addCategory(Intent.CATEGORY_BROWSABLE))

    fun openConfirmation(context: Context, intent: Intent) {
        if (!openActivity(context, intent)) {
            val release = (_state.value as? UpdateState.Confirm)?.release
            _state.value = UpdateState.Failed(release, UpdateFailure.INSTALL)
        }
    }

    fun dismissResult() {
        when (_state.value) {
            is UpdateState.Downloading, is UpdateState.Installing, UpdateState.Checking -> Unit
            else -> _state.value = UpdateState.Idle
        }
    }

    // ------------------------------------------------------------------ install

    internal fun onInstallStatus(context: Context, status: Int, confirm: Intent?) {
        val release = when (val s = _state.value) {
            is UpdateState.Installing -> s.release
            is UpdateState.Confirm -> s.release
            else -> null
        }
        when (status) {
            PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                if (confirm == null) {
                    _state.value = UpdateState.Failed(release, UpdateFailure.INSTALL)
                } else if (!openActivity(context, confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) && release != null) {
                    _state.value = UpdateState.Confirm(release, confirm)
                }
            }
            PackageInstaller.STATUS_SUCCESS -> _state.value = UpdateState.Idle
            PackageInstaller.STATUS_FAILURE_ABORTED ->
                _state.value = release?.let { UpdateState.Available(it, cancelled = true) } ?: UpdateState.Idle
            PackageInstaller.STATUS_FAILURE_CONFLICT, PackageInstaller.STATUS_FAILURE_INCOMPATIBLE -> {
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

    private fun install(context: Context, release: AppRelease, file: File) {
        if (!installAllowed(context)) {
            _state.value = UpdateState.NeedsPermission(release)
            return
        }
        val (code, _) = installed(context)
        val archive = try { context.packageManager.getPackageArchiveInfo(file.path, 0) } catch (e: Exception) { null }
        if (archive == null || archive.packageName != context.packageName ||
            PackageInfoCompat.getLongVersionCode(archive) <= code) {
            file.delete()
            _state.value = UpdateState.Failed(release, UpdateFailure.INCOMPATIBLE)
            return
        }
        _state.value = UpdateState.Installing(release)
        val installer = context.packageManager.packageInstaller
        var sessionId = -1
        try {
            val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL)
            params.setAppPackageName(context.packageName)
            params.setSize(file.length())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                params.setPackageSource(PackageInstaller.PACKAGE_SOURCE_DOWNLOADED_FILE)
            }
            sessionId = installer.createSession(params)
            installer.openSession(sessionId).use { session ->
                session.openWrite("base.apk", 0, file.length()).use { out ->
                    file.inputStream().use { it.copyTo(out, 1 shl 16) }
                    session.fsync(out)
                }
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
            if (e is CancellationException) throw e
            AppLog.failure(LogEvent.UPDATE_INSTALL, e)
            if (sessionId >= 0) runCatching { installer.abandonSession(sessionId) }
            _state.value = UpdateState.Failed(release, if (e is IOException) UpdateFailure.STORAGE else UpdateFailure.INSTALL)
        }
    }

    private fun installAllowed(context: Context): Boolean =
        declaresInstallPermission(context) &&
            (Build.VERSION.SDK_INT < Build.VERSION_CODES.O || context.packageManager.canRequestPackageInstalls())

    private fun declaresInstallPermission(context: Context): Boolean = try {
        @Suppress("DEPRECATION")
        val info = context.packageManager.getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
        info.requestedPermissions?.contains("android.permission.REQUEST_INSTALL_PACKAGES") == true
    } catch (e: Exception) { false }

    // ----------------------------------------------------------------- download

    private fun downloads(context: Context) = File(context.noBackupFilesDir, "updates")

    private fun cleanDownloads(context: Context, installedName: String) {
        downloads(context).listFiles()?.forEach { f ->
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
        val target = File(dir, release.apkName)
        if (target.length() == release.apkBytes && sha256(target) == expected) return target
        target.delete()
        if (dir.usableSpace < release.apkBytes + release.apkBytes / 4) {
            _state.value = UpdateState.Failed(release, UpdateFailure.STORAGE)
            return null
        }
        val part = File(dir, release.apkName + ".part")
        _state.value = UpdateState.Downloading(release, 0f)
        val digest = MessageDigest.getInstance("SHA-256")
        var written = 0L
        try {
            val call = client.newCall(Request.Builder().url(release.apkUrl).header("User-Agent", USER_AGENT).build())
            coroutineContext[Job]?.invokeOnCompletion { if (it != null) call.cancel() }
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
            AppLog.failure(LogEvent.UPDATE_DOWNLOAD, e)
            _state.value = UpdateState.Failed(release, UpdateFailure.DOWNLOAD)
            return null
        }
        val actual = digest.digest().joinToString("") { "%02x".format(it) }
        if (written != release.apkBytes || actual != expected || !part.renameTo(target)) {
            part.delete()
            AppLog.failure(LogEvent.UPDATE_DOWNLOAD)
            _state.value = UpdateState.Failed(release, UpdateFailure.VERIFY)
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
