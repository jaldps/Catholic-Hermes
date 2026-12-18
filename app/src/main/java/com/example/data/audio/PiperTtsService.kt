package com.example.data.audio

import android.app.Service
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.os.Message
import android.os.Messenger
import android.os.ParcelFileDescriptor
import androidx.core.os.BundleCompat
import com.example.data.diagnostics.NarrationTrace
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** A native abort must only disconnect the speech service, never close the UI. */
internal class PiperTtsService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val messenger by lazy { Messenger(Handler(Looper.getMainLooper(), ::handleRequest)) }

    override fun onBind(intent: Intent) = messenger.binder

    private fun handleRequest(message: Message): Boolean {
        if (message.what != SYNTHESIZE) return false
        val data = message.data
        val output = BundleCompat.getParcelable(data, "output", ParcelFileDescriptor::class.java)
        val reply = message.replyTo
        if (output == null || reply == null) {
            output?.close()
            reply?.sendResult(FAILED)
            return true
        }
        val pack = PiperVoicePack.entries.firstOrNull { it.name == data.getString("pack") }
        val speaker = pack?.speakers?.getOrNull(data.getInt("speaker", -1))
        val text = data.getString("text").orEmpty()
        val speed = data.getFloat("speed")
        // Own the descriptor before the coroutine first suspends.
        scope.launch(start = CoroutineStart.UNDISPATCHED) {
            val succeeded = NarrationTrace.span(NarrationTrace.Span.SERVICE) { try {
                ParcelFileDescriptor.AutoCloseOutputStream(output).use { stream ->
                    check(speaker != null && text.isNotBlank() && text.length <= MAX_TEXT && speed in 0.5f..2f)
                    withContext(Dispatchers.Default) {
                        PiperNativeSynthesis.writeSpeech(applicationContext, speaker, text, speed, stream)
                    }
                }
                true
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                false
            } catch (_: LinkageError) {
                false
            } }
            reply.sendResult(if (succeeded) READY else FAILED)
        }
        return true
    }

    private fun Messenger.sendResult(result: Int) {
        runCatching { send(Message.obtain(null, result)) }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        const val PROCESS_SUFFIX = ":piper"
        const val MAX_TEXT = 260
        const val SYNTHESIZE = 1
        const val READY = 2
        private const val FAILED = 3
    }
}
