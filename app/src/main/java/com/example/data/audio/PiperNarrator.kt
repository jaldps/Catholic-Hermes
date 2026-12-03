package com.example.data.audio

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.Message
import android.os.Messenger
import android.os.ParcelFileDescriptor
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
    private val requests = Mutex()

    suspend fun synthesize(context: Context, speaker: PiperSpeaker, text: String, speed: Float, wav: File) {
        requests.withLock {
            withContext(Dispatchers.Main.immediate) {
                val result = CompletableDeferred<Boolean>()
                val reply = Messenger(Handler(Looper.getMainLooper()) { message ->
                    result.complete(message.what == PiperTtsService.READY)
                    true
                })
                val connection = object : ServiceConnection {
                    override fun onServiceConnected(name: ComponentName, service: IBinder) {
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
                    check(bound && withTimeoutOrNull(30_000) { result.await() } == true) {
                        "Piper service unavailable"
                    }
                } finally {
                    result.cancel()
                    // Android requires unbinding even when bindService returned false.
                    runCatching { context.unbindService(connection) }
                }
            }
        }
    }

    /** Wait until the current request has finished before changing its installed files. */
    suspend fun remove(deleteFiles: () -> Unit) = requests.withLock { deleteFiles() }
}

/** Owned by the existing narration session. All player actions run on the main thread. */
internal class PiperAudioPlayer(private val attributes: AudioAttributes) {
    private var active: MediaPlayer? = null

    suspend fun play(wav: File) {
        val player = MediaPlayer()
        active = player
        try {
            suspendCancellableCoroutine<Unit> { result ->
                player.setAudioAttributes(attributes)
                player.setDataSource(wav.path)
                player.setOnPreparedListener {
                    if (result.isActive && active === player) {
                        try {
                            it.start()
                        } catch (error: IllegalStateException) {
                            result.resumeWithException(error)
                        }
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
            if (active === player) stop()
        }
    }

    fun stop() {
        active?.release()
        active = null
    }
}
