package com.example.data.audio

import android.content.Context
import com.example.data.diagnostics.AppLog
import com.example.data.diagnostics.LogEvent
import com.example.data.diagnostics.NarrationTrace
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.io.IOException
import java.net.URL
import java.security.MessageDigest
import javax.net.ssl.HttpsURLConnection

internal sealed interface PiperInstallState {
    data object Missing : PiperInstallState
    data class Downloading(val progress: Int) : PiperInstallState
    data object Installing : PiperInstallState
    data object Installed : PiperInstallState
    data object Removing : PiperInstallState
    data class Failed(val reason: PiperInstallFailure) : PiperInstallState
}

internal enum class PiperInstallFailure { DOWNLOAD, STORAGE, REMOVE }

/** Downloads are owned by the app so they survive closing the settings sheet and rotation. */
internal class PiperVoiceStore private constructor(context: Context) {
    private val appContext = context.applicationContext ?: context
    private val root = File(context.noBackupFilesDir, DIRECTORY)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _operations = MutableStateFlow<Map<PiperVoicePack, PiperInstallState>>(emptyMap())
    val operations = _operations.asStateFlow()
    private val cleanInterruptedDownloads = scope.launch {
        PiperVoicePack.entries.forEach { File(root, "${it.storageName}.partial").deleteRecursively() }
    }

    fun directory(pack: PiperVoicePack) = File(root, pack.storageName)

    fun isInstalled(pack: PiperVoicePack): Boolean = isInstalled(pack, directory(pack))

    fun state(pack: PiperVoicePack): PiperInstallState =
        operations.value[pack] ?: if (isInstalled(pack)) PiperInstallState.Installed else PiperInstallState.Missing

    fun download(pack: PiperVoicePack) {
        if (!begin(pack, PiperInstallState.Downloading(0))) return
        scope.launch {
            cleanInterruptedDownloads.join()
            perform(pack, PiperInstallFailure.DOWNLOAD) {
                val stage = File(root, "${pack.storageName}.partial")
                stage.deleteRecursively()
                try {
                    check(stage.mkdirs())
                    if (stage.usableSpace <= pack.downloadBytes + 64 * 1024) throw VoiceStorageException()
                    if (pack.supertonic) {
                        var completed = 0L
                        for (part in Supertonic.parts) {
                            fetchPart(pack, part, stage) { percent ->
                                val overall = ((completed * 100 + part.bytes * percent) / pack.downloadBytes).toInt()
                                update(pack, PiperInstallState.Downloading(overall))
                            }
                            completed += part.bytes
                        }
                        update(pack, PiperInstallState.Installing)
                    } else {
                        val config = File(stage, "model.json")
                        val weights = File(stage, "model.onnx")
                        fetch(pack.configUrl, pack.configBytes, pack.configSha256, config) {}
                        fetch(pack.modelUrl, pack.modelBytes, pack.modelSha256, weights) { progress ->
                            update(pack, PiperInstallState.Downloading(progress))
                        }
                        update(pack, PiperInstallState.Installing)
                        PiperModelDefinition.read(pack, config).prepareSherpaFiles(weights, File(stage, "tokens.txt"))
                    }
                    check(File(stage, pack.verificationMarker).createNewFile())
                    val destination = directory(pack)
                    check(destination.deleteRecursively())
                    check(stage.renameTo(destination))
                } finally {
                    stage.deleteRecursively()
                    // Installed, repaired or left half replaced: generated audio being prepared now is
                    // not kept, and the pack's configuration is read again before anything is stored.
                    generatedAudio().invalidate()
                }
            }
        }
    }

    fun remove(pack: PiperVoicePack) {
        if (!begin(pack, PiperInstallState.Removing)) return
        scope.launch {
            perform(pack, PiperInstallFailure.REMOVE) {
                PiperNarrator.remove {
                    val deleted = directory(pack).deleteRecursively()
                    generatedAudio().invalidate()
                    check(deleted)
                }
                // Outside the speech lock: the removed pack's generated audio goes too.
                pack.sharedPacks.forEach { generatedAudio().forget(it) }
            }
        }
    }

    @Synchronized
    private fun begin(pack: PiperVoicePack, operation: PiperInstallState): Boolean {
        when (state(pack)) {
            is PiperInstallState.Downloading, PiperInstallState.Installing, PiperInstallState.Removing -> return false
            else -> Unit
        }
        if (operation is PiperInstallState.Downloading && isInstalled(pack)) return false
        update(pack, operation)
        return true
    }

    private suspend fun perform(pack: PiperVoicePack, failure: PiperInstallFailure, operation: suspend () -> Unit) {
        try {
            operation()
            _operations.update { it - pack.sharedPacks.toSet() }
        } catch (error: CancellationException) {
            _operations.update { it - pack.sharedPacks.toSet() }
            throw error
        } catch (error: Exception) {
            AppLog.failure(LogEvent.TTS_VOICE_DOWNLOAD, error)
            val reason = if (error is VoiceStorageException) PiperInstallFailure.STORAGE else failure
            update(pack, PiperInstallState.Failed(reason))
        }
    }

    /** Tests only: publishes the states a download or removal would, without network or files. */
    internal fun publishForTest(pack: PiperVoicePack, operation: PiperInstallState?) {
        if (operation == null) _operations.update { it - pack.sharedPacks.toSet() } else update(pack, operation)
    }

    /** The app's generated-audio cache, which must never outlive the files it was made from. */
    private fun generatedAudio() = NarrationAudioCache.get(appContext)

    private fun update(pack: PiperVoicePack, operation: PiperInstallState) {
        _operations.update { it + pack.sharedPacks.associateWith { operation } }
    }

    // Retry a transient CDN failure on just this part, keeping verified siblings.
    private suspend fun fetchPart(
        pack: PiperVoicePack, part: Supertonic.Part, stage: File, onProgress: (Int) -> Unit
    ) {
        for (attempt in 0..2) {
            try {
                fetch("${pack.modelUrl}/${part.name}", part.bytes, part.sha, File(stage, part.name), onProgress)
                return
            } catch (error: TransientResponse) {
                if (attempt == 2) throw error
                delay(1000L shl attempt)
            }
        }
    }

    private class TransientResponse : IOException()

    private suspend fun fetch(
        url: String, expectedBytes: Long, sha256: String, file: File, onProgress: (Int) -> Unit
    ) {
        val connection = URL(url).openConnection() as HttpsURLConnection
        try {
            connection.connectTimeout = 15_000
            connection.readTimeout = 30_000
            val status = connection.responseCode
            if (status in 502..504) throw TransientResponse()
            check(status == HttpsURLConnection.HTTP_OK)
            val digest = MessageDigest.getInstance("SHA-256")
            var total = 0L
            var progress = 0
            val coroutine = currentCoroutineContext()
            connection.inputStream.use { input ->
                file.outputStream().buffered().use { output ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        coroutine.ensureActive()
                        val count = input.read(buffer)
                        if (count == -1) break
                        total += count
                        check(total <= expectedBytes)
                        output.write(buffer, 0, count)
                        digest.update(buffer, 0, count)
                        val next = (100 * total / expectedBytes).toInt()
                        if (next != progress) {
                            progress = next
                            onProgress(progress)
                        }
                    }
                }
            }
            check(total == expectedBytes)
            check(digest.digest().joinToString("") { "%02x".format(it) } == sha256)
        } finally {
            connection.disconnect()
        }
    }

    private class VoiceStorageException : IOException()

    companion object {
        private const val DIRECTORY = "piper-v1"
        private var instance: PiperVoiceStore? = null

        // Pure checks used by the service without starting cleanup in its process.
        fun directory(context: Context, pack: PiperVoicePack) = File(File(context.noBackupFilesDir, DIRECTORY), pack.storageName)

        fun isInstalled(pack: PiperVoicePack, dir: File): Boolean = NarrationTrace.span(NarrationTrace.Span.INSTALL_CHECK) {
            if (!File(dir, pack.verificationMarker).isFile) return@span false
            if (pack.supertonic) return@span Supertonic.parts.all { File(dir, it.name).length() == it.bytes }
            File(dir, "model.onnx").length() > pack.modelBytes &&
                File(dir, "model.json").length() == pack.configBytes &&
                File(dir, "tokens.txt").length() > 0
        }

        @Synchronized
        fun get(context: Context) = instance ?: PiperVoiceStore(context.applicationContext).also { instance = it }
    }
}
