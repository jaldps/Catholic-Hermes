package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.*
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.Process
import androidx.core.content.ContextCompat
import java.util.concurrent.Executors
import kotlin.math.abs

/** Live sidetone only. No files, background service, network or change to system volume. */
internal class OratoryVoice(private val context: Context, private val report: (String) -> Unit) {
    private val audio = requireNotNull(context.getSystemService(AudioManager::class.java))
    private val main = Handler(Looper.getMainLooper())
    private val worker = Executors.newSingleThreadExecutor()
    @Volatile private var generation = 0
    @Volatile var gain = 2
    private val lock = Any()
    private var playing: AudioTrack? = null

    // Commands and callbacks run on the main thread. A stale worker cannot re-enable the switch.
    fun stop() {
        generation++
        synchronized(lock) {
            playing?.let { track ->
                runCatching { track.setVolume(0f); track.pause(); track.flush() }
            }
        }
    }

    fun close() {
        stop()
        worker.shutdown()
    }

    fun start() {
        stop()
        val token = generation
        worker.execute {
            Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO)
            val result = try {
                monitor(token)
            } catch (_: SecurityException) {
                "permission"
            } catch (_: Exception) {
                "unavailable"
            }
            main.post { if (generation == token) report(result) }
        }
    }

    private fun monitor(token: Int): String {
        if (token != generation) return "off"
        if (audio.mode != AudioManager.MODE_NORMAL) return "busy"
        val outputs = audio.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        val inputs = audio.getDevices(AudioManager.GET_DEVICES_INPUTS)
        val wired = outputs.firstOrNull { wired(it.type) && inputs.any { mic -> mic.type == it.type } }
        if (wired != null) return stream(token, wired, false)
        if (Build.VERSION.SDK_INT < 31) return "headset"
        val bt = audio.availableCommunicationDevices.firstOrNull {
            it.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO || it.type == AudioDeviceInfo.TYPE_BLE_HEADSET
        } ?: return "headset"
        // Android owns the communication profile. Never switch to the phone mic or speaker.
        audio.mode = AudioManager.MODE_IN_COMMUNICATION
        try {
            if (!audio.setCommunicationDevice(bt)) return "headset"
            try {
                repeat(150) {
                    if (token != generation) return "off"
                    if (audio.communicationDevice?.id == bt.id &&
                        audio.getDevices(AudioManager.GET_DEVICES_INPUTS).any { it.type == bt.type }
                    ) return stream(token, bt, true)
                    Thread.sleep(20) // Same 3 s budget, shorter wait once the route is ready.
                }
            } finally {
                audio.clearCommunicationDevice()
            }
        } finally {
            audio.mode = AudioManager.MODE_NORMAL
        }
        return "headset"
    }

    @SuppressLint("MissingPermission") // OratoryActivity requests RECORD_AUDIO on explicit opt-in.
    private fun stream(token: Int, output: AudioDeviceInfo, bluetooth: Boolean): String {
        val input = audio.getDevices(AudioManager.GET_DEVICES_INPUTS).filter { it.type == output.type }
            .singleOrNull() ?: return "headset"
        if (token != generation) return "off"
        val rate = if (bluetooth) VoiceBuffer.BT_RATE else 48000
        val block = ShortArray(VoiceBuffer.block(bluetooth))
        val pcm = AudioFormat.ENCODING_PCM_16BIT
        val monoIn = AudioFormat.CHANNEL_IN_MONO
        val monoOut = AudioFormat.CHANNEL_OUT_MONO
        fun format(mask: Int) = AudioFormat.Builder().setEncoding(pcm).setSampleRate(rate).setChannelMask(mask).build()
        if (token != generation) return "off"
        val recorder = AudioRecord.Builder().setAudioSource(MediaRecorder.AudioSource.VOICE_RECOGNITION)
            .setAudioFormat(format(monoIn))
            .setBufferSizeInBytes(VoiceBuffer.recordBytes(rate, AudioRecord.getMinBufferSize(rate, monoIn, pcm))).build()
        try {
            val player = AudioTrack.Builder().setAudioFormat(format(monoOut))
                .setAudioAttributes(AudioAttributes.Builder().setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .setUsage(if (bluetooth) AudioAttributes.USAGE_VOICE_COMMUNICATION else AudioAttributes.USAGE_MEDIA).build())
                .setBufferSizeInBytes(VoiceBuffer.playbackBytes(rate, AudioTrack.getMinBufferSize(rate, monoOut, pcm)))
                .apply { if (Build.VERSION.SDK_INT >= 26) setPerformanceMode(AudioTrack.PERFORMANCE_MODE_LOW_LATENCY) }
                .build()
            val disconnect = object : AudioDeviceCallback() {
                override fun onAudioDevicesRemoved(removed: Array<out AudioDeviceInfo>) {
                    if (generation == token && removed.any { it.id == input.id || it.id == output.id }) {
                        stop()
                        report("headset")
                    }
                }
            }
            // Android sends this before it moves the sound to the speaker; the device callback can come after.
            val noisy = object : BroadcastReceiver() {
                override fun onReceive(c: Context?, intent: Intent?) {
                    if (generation == token && intent?.action == AudioManager.ACTION_AUDIO_BECOMING_NOISY) {
                        stop()
                        report("headset")
                    }
                }
            }
            try {
                audio.registerAudioDeviceCallback(disconnect, main)
                ContextCompat.registerReceiver(context, noisy, IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY),
                    ContextCompat.RECEIVER_NOT_EXPORTED)
                if (!recorder.setPreferredDevice(input) || !player.setPreferredDevice(output)) return "headset"
                // Only the Android 12+ communication path is tuned. Keep the old
                // allocation available for devices that need extra scheduling slack.
                val queue = if (bluetooth && Build.VERSION.SDK_INT >= 31)
                    BluetoothQueue(player.bufferSizeInFrames) else null
                val resize: (Int) -> Int = { requested ->
                    try {
                        player.setBufferSizeInFrames(requested)
                    } catch (_: UnsupportedOperationException) {
                        AudioTrack.ERROR_INVALID_OPERATION
                    }
                }
                queue?.start(resize)
                synchronized(lock) {
                    if (token != generation) return "off"
                    playing = player
                    player.play()
                }
                // Establish the actual playback route using silence before sending any microphone samples.
                if (player.write(block, 0, block.size) != block.size) return "unavailable"
                if (token != generation) return "off"
                recorder.startRecording()
                if (recorder.recordingState != AudioRecord.RECORDSTATE_RECORDING) return "busy"
                var ready = false
                var unverifiedFrames = 0
                while (token == generation) {
                    val count = recorder.read(block, 0, block.size)
                    if (count <= 0) return "unavailable"
                    if (token != generation) break
                    if (recorder.routedDevice?.id != input.id || player.routedDevice?.id != output.id) {
                        unverifiedFrames += count
                        if (ready || unverifiedFrames > rate) return "headset"
                        block.fill(0)
                    } else {
                        if (!ready) {
                            ready = true
                            queue?.observe(player.underrunCount, resize)
                            main.post { if (token == generation) report(if (bluetooth) "bluetooth" else "active") }
                        }
                        val level = gain
                        for (i in 0 until count) block[i] = amplify(block[i], level)
                    }
                    if (token != generation) break
                    if (player.write(block, 0, count) != count) return "unavailable"
                    if (ready && queue != null && queue.due(count)) {
                        queue.observe(player.underrunCount, resize)
                    }
                }
                return "off"
            } finally {
                synchronized(lock) { playing = null }
                player.release()
                audio.unregisterAudioDeviceCallback(disconnect)
                runCatching { context.unregisterReceiver(noisy) }
            }
        } finally {
            recorder.release()
            block.fill(0)
        }
    }

    companion object {
        internal fun wired(type: Int) = type == AudioDeviceInfo.TYPE_WIRED_HEADSET ||
            (Build.VERSION.SDK_INT >= 26 && type == AudioDeviceInfo.TYPE_USB_HEADSET)

        // Linear at whisper levels, smooth compression towards half scale for sudden loud sounds.
        internal fun amplify(sample: Short, gain: Int): Short {
            val x = sample.toInt() * gain.coerceIn(1, 8)
            return (x * 16384L / (16384 + abs(x))).toShort()
        }
    }
}
