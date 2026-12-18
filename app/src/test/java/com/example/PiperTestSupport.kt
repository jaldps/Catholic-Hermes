package com.example

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.ServiceConnection
import android.os.Binder
import android.os.DeadObjectException
import android.os.Handler
import android.os.IBinder
import android.os.IInterface
import android.os.Looper
import android.os.Message
import android.os.Messenger
import android.os.ParcelFileDescriptor
import androidx.core.os.BundleCompat
import com.example.data.audio.LiturgicalTtsManager
import com.example.data.audio.NarrationAudioCache
import com.example.data.audio.PiperTtsService
import com.example.data.audio.PiperVoicePack
import com.example.data.audio.PiperVoiceStore
import com.example.data.audio.writeSpeechWave
import com.example.ui.screens.NarrationFormulaCatalog
import kotlinx.coroutines.Dispatchers
import java.io.File
import java.io.RandomAccessFile
import java.lang.reflect.InvocationHandler
import java.lang.reflect.Proxy

/**
 * Stands in for the `:piper` process in tests: records what it receives and answers each
 * request after [synthMs] of virtual time, echoing the request id. Connections are made at
 * once, or after [connectMs] when it is not negative, or never with [neverConnect]. Nothing here
 * runs ONNX: its timings are virtual and never a phone latency.
 */
internal class FakePiper(app: Application) : ContextWrapper(app) {
    data class Received(val what: Int, val id: Int, val pack: String?, val speaker: Int, val text: String, val replyTo: Messenger?) {
        /** Where a synthesis writes its WAV (a duplicate: the caller closes its own after sending). */
        internal var output: ParcelFileDescriptor? = null
    }

    var synthMs = 0L
    var connectMs = -1L
    /** False: requests are recorded and only answered by [reply]. */
    var autoReply = true
    /** True: bindService answers false, as when the service cannot be bound. */
    var refuseBind = false
    /** True: bindService answers true but the connection never comes (the process fails to start). */
    var neverConnect = false
    /**
     * True: each binding gets its own binder, so that [dieQuietly] can kill the ones handed out
     * without the system reporting it yet. Off by default: the other tests use the plain binder.
     */
    var gateway = false
    /** With [gateway]: every binder, even a new one, fails to send (the process keeps dying). */
    var everyBinderDead = false
    private val handedOut = mutableListOf<IBinder>()
    private val deadBinders = mutableSetOf<IBinder>()
    val received = mutableListOf<Received>()
    val synthesized get() = received.filter { it.what == PiperTtsService.SYNTHESIZE }
    var binds = 0
    var unbinds = 0
    val connections = mutableListOf<ServiceConnection>()
    private val main = Handler(Looper.getMainLooper())
    val component = ComponentName(app, PiperTtsService::class.java)
    private val service = Messenger(Handler(Looper.getMainLooper()) { message ->
        val data = message.data
        val request = Received(
            message.what, message.arg1, data?.getString("pack"), data?.getInt("speaker", -1) ?: -1,
            data?.getString("text").orEmpty(), message.replyTo
        )
        request.output = data?.let { BundleCompat.getParcelable(it, "output", ParcelFileDescriptor::class.java) }
            ?.let { runCatching { it.dup() }.getOrNull() }
        received += request
        if (autoReply && request.replyTo != null) {
            main.postDelayed({ reply(request, true) }, if (request.what == PiperTtsService.SYNTHESIZE) synthMs else 0L)
        }
        true
    })

    fun reply(request: Received, ok: Boolean) {
        // Like the service: a successful synthesis leaves a valid WAV (the cache checks it).
        request.output?.let { output ->
            request.output = null
            if (ok) runCatching { writeFixtureWave(output) } else runCatching { output.close() }
        }
        runCatching { request.replyTo?.send(Message.obtain(null, if (ok) PiperTtsService.READY else 3).apply { arg1 = request.id }) }
    }

    /** The `:piper` process dies: the system disconnects every live binding. */
    fun die() { connections.toList().forEach { it.onServiceDisconnected(component) } }

    /**
     * The `:piper` process dies between requests and the system has not told the app yet: sends on
     * the binders handed out so far fail with DeadObjectException; a new binding works.
     */
    fun dieQuietly() { deadBinders += handedOut }

    /** A binder whose Messenger forwards to the fake service until it is dead. */
    private fun gatewayBinder(): IBinder {
        val binder = Binder()
        val messengerInterface = Class.forName("android.os.IMessenger", true, Messenger::class.java.classLoader)
        val forward = InvocationHandler { proxy, method, args ->
            when (method.name) {
                "send" -> {
                    if (everyBinderDead || binder in deadBinders) throw DeadObjectException()
                    service.send(args!![0] as Message)
                    null
                }
                "asBinder" -> binder
                "hashCode" -> System.identityHashCode(proxy)
                "equals" -> proxy === args?.get(0)
                "toString" -> "FakePiperBinder"
                else -> null
            }
        }
        val stub = Proxy.newProxyInstance(messengerInterface.classLoader, arrayOf(messengerInterface), forward) as IInterface
        binder.attachInterface(stub, "android.os.IMessenger")
        handedOut += binder
        return binder
    }

    override fun getApplicationContext(): Context = this

    override fun bindService(intent: Intent, connection: ServiceConnection, flags: Int): Boolean {
        binds++
        if (refuseBind) return false
        connections += connection
        if (neverConnect) return true
        val binder = if (gateway) gatewayBinder() else service.binder
        if (connectMs < 0) connection.onServiceConnected(component, binder)
        else main.postDelayed({ if (connection in connections) connection.onServiceConnected(component, binder) }, connectMs)
        return true
    }

    override fun unbindService(connection: ServiceConnection) {
        unbinds++
        connections.remove(connection)
    }
}

/** Writes the files that make [pack] count as installed (a fixture, no real model). */
internal fun installFixture(store: PiperVoiceStore, pack: PiperVoicePack): File {
    val dir = store.directory(pack)
    dir.mkdirs()
    RandomAccessFile(File(dir, "model.onnx"), "rw").use { it.setLength(pack.modelBytes + 1) }
    RandomAccessFile(File(dir, "model.json"), "rw").use { it.setLength(pack.configBytes) }
    File(dir, "tokens.txt").writeText("fixture")
    File(dir, pack.verificationMarker).createNewFile()
    return dir
}

/** A short valid mono PCM16 WAV at 22 050 Hz, as Piper writes (content irrelevant, no model runs). */
internal fun writeFixtureWave(output: ParcelFileDescriptor, millis: Int = 100) {
    val samples = FloatArray(22_050 * millis / 1_000) { i -> (kotlin.math.sin(i / 8.0) * 0.2).toFloat() }
    ParcelFileDescriptor.AutoCloseOutputStream(output).use { writeSpeechWave(it, samples, 22_050) }
}

/**
 * Generated audio kept in [root] with its disk work done on the calling thread, so the virtual
 * clock of a test measures only the simulated engine and player (production uses IO threads).
 */
internal fun LiturgicalTtsManager.useInlineAudio(root: File): NarrationAudioCache {
    val cache = NarrationAudioCache(root, NarrationFormulaCatalog::text, io = Dispatchers.Unconfined, disposer = { it() })
    generatedAudio = { cache }
    io = Dispatchers.Unconfined
    return cache
}
