package com.example.data.audio

import android.content.ComponentCallbacks2
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.res.Configuration
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Bundle
import android.os.DeadObjectException
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.Message
import android.os.Messenger
import android.os.ParcelFileDescriptor
import android.os.RemoteException
import com.example.data.diagnostics.AppLog
import com.example.data.diagnostics.LogEvent
import com.example.data.diagnostics.NarrationTrace
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** The app process only handles requests and WAV files. Sherpa runs in :piper. */
internal object PiperNarrator {
    /**
     * Performance plan, F1A step 3. True: one connection to `:piper` serves the requests of a
     * narration session, one at a time and each with its own id, and is let go when the session
     * ends (after the manager's own 4 s grace), after [CONNECTION_IDLE_MS] without requests,
     * under memory pressure, or as soon as anything goes wrong. False restores 2.6.15: bind,
     * send, wait and unbind for every request. Nothing is stored: flipping it needs no data change.
     */
    @Volatile var sharedConnection = true

    /**
     * Performance plan, F1A step 4, off until measured on a phone. True: when a dialogue starts
     * with the chime, the model of its first offline voice is prepared in `:piper` during the
     * chime's 350 ms, nothing is played. Leave it off where the audio would come from a cache.
     */
    @Volatile var prepareOnIntent = false

    /** Longest wait for an answer, as in 2.6.15. */
    const val REQUEST_TIMEOUT_MS = 30_000L
    /** A shared connection unused this long is let go even while a session is open. */
    const val CONNECTION_IDLE_MS = 30_000L

    private val requests = Mutex()
    private val link = PiperLink()

    suspend fun synthesize(context: Context, speaker: PiperSpeaker, text: String, speed: Float, wav: File): Unit = NarrationTrace.span(NarrationTrace.Span.PIPER_REQUEST) {
        requests.withLock {
            withContext(Dispatchers.Main.immediate) {
                if (!sharedConnection) synthesizeAlone(context, speaker, text, speed, wav)
                else link.request(context, PiperTtsService.SYNTHESIZE, wav) {
                    putString("pack", speaker.pack.name)
                    putInt("speaker", speaker.id)
                    putString("text", text)
                    putFloat("speed", speed)
                }
            }
        }
    }

    /** Loads [pack]'s model in `:piper` without saying anything (see [prepareOnIntent]). */
    suspend fun prepare(context: Context, pack: PiperVoicePack) {
        if (!sharedConnection) return
        requests.withLock {
            withContext(Dispatchers.Main.immediate) {
                link.request(context, PiperTtsService.PREPARE, wav = null) { putString("pack", pack.name) }
            }
        }
    }

    /** The narration session ended: the shared connection goes once no request waits on it. */
    fun sessionEnded() = link.releaseWhenIdle()

    /** Wait until the current request has finished before changing its installed files. */
    suspend fun remove(deleteFiles: () -> Unit) = requests.withLock { deleteFiles() }

    /** 2.6.15: one binding per request. */
    private suspend fun synthesizeAlone(context: Context, speaker: PiperSpeaker, text: String, speed: Float, wav: File) {
        val result = CompletableDeferred<Boolean>()
        val reply = Messenger(Handler(Looper.getMainLooper()) { message ->
            result.complete(message.what == PiperTtsService.READY)
            true
        })
        val connecting = NarrationTrace.begin(NarrationTrace.Span.CONNECT)
        val connection = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName, service: IBinder) {
                connecting.end()
                if (result.isCompleted) return
                try {
                    ParcelFileDescriptor.open(
                        wav, ParcelFileDescriptor.MODE_WRITE_ONLY or ParcelFileDescriptor.MODE_TRUNCATE
                    ).use { output ->
                        val request = Message.obtain(null, PiperTtsService.SYNTHESIZE).apply {
                            replyTo = reply
                            data = Bundle().apply {
                                putString("pack", speaker.pack.name)
                                putInt("speaker", speaker.id)
                                putString("text", text)
                                putFloat("speed", speed)
                                putParcelable("output", output)
                            }
                        }
                        Messenger(service).send(request)
                    }
                } catch (_: Exception) {
                    result.complete(false)
                }
            }

            override fun onServiceDisconnected(name: ComponentName) { result.complete(false) }
            override fun onBindingDied(name: ComponentName) { result.complete(false) }
            override fun onNullBinding(name: ComponentName) { result.complete(false) }
        }
        val bound = context.bindService(
            Intent(context, PiperTtsService::class.java), connection, Context.BIND_AUTO_CREATE
        )
        try {
            check(bound && withTimeoutOrNull(REQUEST_TIMEOUT_MS) { result.await() } == true) {
                "Piper service unavailable"
            }
        } finally {
            connecting.end()
            result.cancel()
            // Android requires unbinding even when bindService returned false.
            runCatching { context.unbindService(connection) }
        }
    }
}

/**
 * One binding to the speech service, shared by the requests of a session. Main thread only.
 *
 * Every request carries an id that the service echoes; an answer whose id is not waited for
 * (a request that timed out, was cancelled or belongs to a connection already let go) is
 * dropped. Concurrent callers wait for the same connection. One deadline,
 * [PiperNarrator.REQUEST_TIMEOUT_MS], covers binding and answering, as the single wait of
 * 2.6.15 did. The binding is undone when the service dies or refuses it, on a timeout, a failed
 * send, and, once no request is in flight (waiting for the connection included), at the end of
 * the session, after [PiperNarrator.CONNECTION_IDLE_MS] without requests and under memory
 * pressure; the next request simply binds again.
 */
private class PiperLink {
    private val main = Handler(Looper.getMainLooper())
    private var context: Context? = null
    private var connection: ServiceConnection? = null
    private var service: Messenger? = null
    private var connecting: CompletableDeferred<Messenger?>? = null
    /** The CONNECT span of the binding being made, closed however it ends. */
    private var opening: NarrationTrace.Open? = null
    private val pending = HashMap<Int, CompletableDeferred<Boolean>>()
    /** Requests between entering [request] and leaving it, including those still connecting. */
    private var inFlight = 0
    private var lastId = 0
    private var memoryWatch: Pair<Context, ComponentCallbacks2>? = null
    private val replies = Messenger(Handler(Looper.getMainLooper()) { message ->
        val waiting = pending.remove(message.arg1)
        if (waiting == null) NarrationTrace.count(NarrationTrace.Count.DISCARDED)
        else waiting.complete(message.what == PiperTtsService.READY)
        true
    })
    private val idle = Runnable { releaseIfIdle() }

    /** Sends one request ([wav] receives the audio, if any) and waits for its own answer. */
    suspend fun request(context: Context, what: Int, wav: File?, fill: Bundle.() -> Unit) {
        main.removeCallbacks(idle)
        inFlight++
        try {
            // One deadline for connecting and answering: whatever binding takes is not given again.
            val succeeded = withTimeoutOrNull(PiperNarrator.REQUEST_TIMEOUT_MS) {
                try {
                    exchange(context, what, wav, fill)
                } catch (_: DeadObjectException) {
                    // The send failed, so nothing reached the service: its process died before
                    // the system told us. Bind again, once, within the same deadline. Any other
                    // failed send (a request too large, for one) would fail again: no retry.
                    exchange(context, what, wav, fill)
                }
            }
            if (succeeded == null) release()
            check(succeeded == true) { "Piper service unavailable" }
        } finally {
            inFlight--
            if (connection != null && inFlight == 0 && pending.isEmpty()) main.postDelayed(idle, PiperNarrator.CONNECTION_IDLE_MS)
        }
    }

    /** Connects if needed, sends once and waits for the answer (true: the service is done). */
    private suspend fun exchange(context: Context, what: Int, wav: File?, fill: Bundle.() -> Unit): Boolean {
        val target = connect(context) ?: error("Piper service unavailable")
        val id = nextId()
        val answer = CompletableDeferred<Boolean>()
        pending[id] = answer
        try {
            val data = Bundle().apply(fill)
            val message = Message.obtain(null, what).apply {
                arg1 = id
                replyTo = replies
                this.data = data
            }
            try {
                if (wav == null) target.send(message)
                else ParcelFileDescriptor.open(
                    wav, ParcelFileDescriptor.MODE_WRITE_ONLY or ParcelFileDescriptor.MODE_TRUNCATE
                ).use { output ->
                    data.putParcelable("output", output)
                    target.send(message)
                }
            } catch (error: RemoteException) {
                // The process is gone: the next attempt binds again.
                pending.remove(id)
                release()
                throw error
            }
            return answer.await()
        } catch (cancelled: CancellationException) {
            // Stopped, skipped or out of time: tell the service to drop the work.
            if (pending.remove(id) != null) cancelRemote(target, id)
            throw cancelled
        } finally {
            pending.remove(id)
        }
    }

    /** Lets the binding go only when nothing uses it, not even a request still connecting. */
    private fun releaseIfIdle() {
        if (inFlight == 0 && pending.isEmpty()) release()
    }

    fun releaseWhenIdle() {
        // Posted so that requests cancelled by the same stop have let go first.
        main.post { releaseIfIdle() }
    }

    private suspend fun connect(context: Context): Messenger? {
        if (this.context !== context) release()
        service?.let { return it }
        return (connecting ?: bind(context)).await()
    }

    private fun bind(context: Context): CompletableDeferred<Messenger?> {
        val result = CompletableDeferred<Messenger?>()
        val span = NarrationTrace.begin(NarrationTrace.Span.CONNECT)
        val binding = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName, binder: IBinder) {
                if (connection !== this) return
                span.end()
                opening = null
                val messenger = Messenger(binder)
                service = messenger
                connecting = null
                result.complete(messenger)
            }

            override fun onServiceDisconnected(name: ComponentName) = lost()
            override fun onBindingDied(name: ComponentName) = lost()
            override fun onNullBinding(name: ComponentName) = lost()

            private fun lost() {
                span.end()
                if (connection === this) release()
            }
        }
        this.context = context
        connection = binding
        connecting = result
        opening = span
        watchMemory(context)
        val bound = runCatching {
            context.bindService(Intent(context, PiperTtsService::class.java), binding, Context.BIND_AUTO_CREATE)
        }.getOrDefault(false)
        if (!bound && connection === binding) release()
        return result
    }

    /** Undoes the binding and fails whatever still waits on it. */
    fun release() {
        main.removeCallbacks(idle)
        val binding = connection
        val bound = context
        val target = service
        connection = null
        service = null
        context = null
        connecting?.complete(null)
        connecting = null
        // A binding let go before it connected still closes its CONNECT span.
        opening?.end()
        opening = null
        if (pending.isNotEmpty()) {
            if (target != null) pending.keys.forEach { cancelRemote(target, it) }
            val waiting = pending.values.toList()
            pending.clear()
            waiting.forEach { it.complete(false) }
        }
        memoryWatch?.let { (owner, callbacks) -> runCatching { owner.unregisterComponentCallbacks(callbacks) } }
        memoryWatch = null
        // Android requires unbinding even when bindService returned false.
        if (binding != null && bound != null) runCatching { bound.unbindService(binding) }
    }

    private fun cancelRemote(target: Messenger, id: Int) {
        runCatching { target.send(Message.obtain(null, PiperTtsService.CANCEL).apply { arg1 = id }) }
    }

    private fun nextId(): Int {
        lastId = if (lastId == Int.MAX_VALUE) 1 else lastId + 1
        return lastId
    }

    private fun watchMemory(context: Context) {
        if (memoryWatch != null) return
        val owner = context.applicationContext ?: context
        val callbacks = object : ComponentCallbacks2 {
            @Suppress("DEPRECATION")
            override fun onTrimMemory(level: Int) {
                // The app's own UI going away is no pressure: narration goes on in the background.
                if (level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW && level != ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN) releaseWhenIdle()
            }

            override fun onConfigurationChanged(newConfig: Configuration) = Unit

            @Deprecated("Deprecated in Java")
            override fun onLowMemory() = releaseWhenIdle()
        }
        runCatching { owner.registerComponentCallbacks(callbacks) }.onSuccess { memoryWatch = owner to callbacks }
    }
}

/** Owned by the existing narration session. All player actions run on the main thread. */
internal class PiperAudioPlayer(private val attributes: AudioAttributes) {
    private var active: MediaPlayer? = null

    /** Plays [wav] to its end. [onStart] runs on the main thread once the audio has really started. */
    suspend fun play(wav: File, onStart: () -> Unit = {}) {
        val player = MediaPlayer()
        active = player
        val preparing = NarrationTrace.begin(NarrationTrace.Span.PLAYER_PREPARE)
        var playing: NarrationTrace.Open? = null
        try {
            suspendCancellableCoroutine<Unit> { result ->
                player.setAudioAttributes(attributes)
                player.setDataSource(wav.path)
                player.setOnPreparedListener {
                    preparing.end()
                    if (result.isActive && active === player) {
                        try {
                            playing = NarrationTrace.begin(NarrationTrace.Span.PLAYBACK)
                            it.start()
                        } catch (error: IllegalStateException) {
                            result.resumeWithException(error)
                            return@setOnPreparedListener
                        }
                        // The audio is playing: a failure of the caller's callback must neither cut
                        // it (and have Android say it again) nor escape from MediaPlayer's callback.
                        runCatching(onStart).onFailure { error -> AppLog.failure(LogEvent.TTS_PLAYBACK, error) }
                    }
                }
                player.setOnCompletionListener { if (result.isActive) result.resume(Unit) }
                player.setOnErrorListener { _, _, _ ->
                    if (result.isActive) result.resumeWithException(IllegalStateException("Piper audio playback failed"))
                    true
                }
                player.prepareAsync()
            }
        } finally {
            preparing.end()
            playing?.end()
            if (active === player) stop()
        }
    }

    fun stop() {
        active?.release()
        active = null
    }
}
