package com.example.data.audio

import android.content.Context
import com.example.data.diagnostics.NarrationTrace
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.runInterruptible
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import java.util.zip.ZipInputStream

/** Uses the standalone phonemizer over stdin/stdout, without a native link. */
internal object PiperPhonemes {
    suspend fun convert(context: Context, voice: String, text: String): List<IntArray> =
        withContext(Dispatchers.IO) {
            val data = NarrationTrace.span(NarrationTrace.Span.PHONEME_DATA) { pronunciationData(context) }
            val executable = File(context.applicationInfo.nativeLibraryDir, "libcatholic_phonemize.so")
            val process = ProcessBuilder(executable.path, data.path, voice).redirectErrorStream(true).start()
            coroutineScope {
                try {
                    val output = async { process.inputStream.bufferedReader().use { it.readText() } }
                    process.outputStream.bufferedWriter().use { it.write(text) }
                    val ipa = withTimeoutOrNull(10_000) {
                        val result = output.await()
                        check(runInterruptible { process.waitFor() } == 0)
                        result
                    } ?: error("Phonemizer timed out")
                    ipa.lineSequence().filter { it.isNotBlank() }.map { line ->
                        line.split(' ').map(String::toInt).toIntArray()
                    }.toList().also { check(it.isNotEmpty()) }
                } finally {
                    process.destroy()
                }
            }
        }

    /** Called under the narrator lock. Keep an interrupted extraction out of the live path. */
    private fun pronunciationData(context: Context): File {
        val installed = File(context.noBackupFilesDir, "piper-phonemizer-1.6.1")
        // Earlier versions did not extract the Latin American Spanish variant.
        if (File(installed, "phondata").isFile && File(installed, "lang/roa/es-419").isFile) return installed
        val stage = File(context.noBackupFilesDir, "piper-phonemizer.partial")
        stage.deleteRecursively()
        try {
            check(stage.mkdir())
            ZipInputStream(context.assets.open("piper/espeak-ng-data.zip")).use { zip ->
                while (true) {
                    val entry = zip.nextEntry ?: break
                    val file = File(stage, entry.name)
                    file.parentFile?.mkdirs()
                    file.outputStream().buffered().use { zip.copyTo(it) }
                }
            }
            check(File(stage, "phondata").isFile && File(stage, "lang/roa/es-419").isFile)
            check(installed.deleteRecursively())
            check(stage.renameTo(installed))
            return installed
        } finally {
            stage.deleteRecursively()
        }
    }
}
