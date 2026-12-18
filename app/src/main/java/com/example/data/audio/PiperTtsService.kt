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
import kotlinx.coroutines.Job
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

/** A native abort must only disconnect the speech service, never close the UI. */
internal class PiperTtsService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val messenger by lazy { Messenger(Handler(Looper.getMainLooper(), ::handleRequest)) }

    override fun onBind(intent: Intent) = messenger.binder

    /** Work in progress by request id, so the app can cancel what it no longer waits for. */
    private val jobs = ConcurrentHashMap<Int, Job>()

    private fun handleRequest(message: Message): Boolean {
        if (message.what == CANCEL) {
            jobs.remove(message.arg1)?.cancel()
            return true
        }
        if (message.what == PREPARE) {
            prepare(message)
            return true
        }
        if (message.what != SYNTHESIZE) return false
        val id = message.arg1
        val data = message.data
        val output = BundleCompat.getParcelable(data, "output", ParcelFileDescriptor::class.java)
        val reply = message.replyTo
        if (output == null || reply == null) {
            output?.close()
            reply?.sendResult(FAILED, id)
            return true
        }
        val pack = PiperVoicePack.entries.firstOrNull { it.name == data.getString("pack") }
        val speaker = pack?.speakers?.getOrNull(data.getInt("speaker", -1))
        val text = data.getString("text").orEmpty()
        val speed = data.getFloat("speed")
        // Own the descriptor before the coroutine first suspends.
        val job = scope.launch(start = CoroutineStart.UNDISPATCHED) {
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
            reply.sendResult(if (succeeded) READY else FAILED, id)
        }
        track(id, job)
        return true
    }

    /** Loads a pack's model ahead of its first synthesis; nothing is written or played. */
    private fun prepare(message: Message) {
        val id = message.arg1
        val reply = message.replyTo
        val pack = PiperVoicePack.entries.firstOrNull { it.name == message.data.getString("pack") }
        val job = scope.launch(start = CoroutineStart.UNDISPATCHED) {
            val ready = try {
                checkNotNull(pack)
                withContext(Dispatchers.Default) { PiperNativeSynthesis.prepare(applicationContext, pack) }
                true
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                false
            } catch (_: LinkageError) {
                false
            }
            reply?.sendResult(if (ready) READY else FAILED, id)
        }
        track(id, job)
    }

    /** Id 0 comes from a client that sends one request per binding and never cancels. */
    private fun track(id: Int, job: Job) {
        if (id == 0 || job.isCompleted) return
        jobs[id] = job
        job.invokeOnCompletion { jobs.remove(id, job) }
    }

    /** The answer carries the request id, so a late answer is never taken for another one's. */
    private fun Messenger.sendResult(result: Int, id: Int) {
        runCatching { send(Message.obtain(null, result).apply { arg1 = id }) }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        const val PROCESS_SUFFIX = ":piper"
        const val MAX_TEXT = 260
        /** Requests carry their id in arg1 and the answer echoes it (0: no id, 2.6.15 client). */
        const val SYNTHESIZE = 1
        const val READY = 2
        private const val FAILED = 3
        /** Drop the work of the request whose id is in arg1; no answer follows. */
        const val CANCEL = 4
        /** Load the model of the pack named in the data; answered like a synthesis. */
        const val PREPARE = 5
    }
}
