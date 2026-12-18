package com.example

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.ServiceConnection
import android.os.Handler
import android.os.Looper
import android.os.Message
import android.os.Messenger
import com.example.data.audio.PiperTtsService
import com.example.data.audio.PiperVoicePack
import com.example.data.audio.PiperVoiceStore
import java.io.File
import java.io.RandomAccessFile

/**
 * Stands in for the `:piper` process in tests: records what it receives and answers each
 * request after [synthMs] of virtual time, echoing the request id. Connections are made at
 * once, or after [connectMs] when it is not negative. Nothing here runs ONNX: its timings are
 * virtual and never a phone latency.
 */
internal class FakePiper(app: Application) : ContextWrapper(app) {
    data class Received(val what: Int, val id: Int, val pack: String?, val speaker: Int, val text: String, val replyTo: Messenger?)

    var synthMs = 0L
    var connectMs = -1L
    /** False: requests are recorded and only answered by [reply]. */
    var autoReply = true
    /** True: bindService answers false, as when the service cannot be bound. */
    var refuseBind = false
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
        received += request
        if (autoReply && request.replyTo != null) {
            main.postDelayed({ reply(request, true) }, if (request.what == PiperTtsService.SYNTHESIZE) synthMs else 0L)
        }
        true
    })

    fun reply(request: Received, ok: Boolean) {
        runCatching { request.replyTo?.send(Message.obtain(null, if (ok) PiperTtsService.READY else 3).apply { arg1 = request.id }) }
    }

    /** The `:piper` process dies: the system disconnects every live binding. */
    fun die() { connections.toList().forEach { it.onServiceDisconnected(component) } }

    override fun getApplicationContext(): Context = this

    override fun bindService(intent: Intent, connection: ServiceConnection, flags: Int): Boolean {
        binds++
        if (refuseBind) return false
        connections += connection
        if (connectMs < 0) connection.onServiceConnected(component, service.binder)
        else main.postDelayed({ if (connection in connections) connection.onServiceConnected(component, service.binder) }, connectMs)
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
