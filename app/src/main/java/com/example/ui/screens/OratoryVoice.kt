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
    /** The phone's own microphone with headphones that have none. Only ever set by the person's switch. */
    @Volatile var phoneMic = false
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
        if (phoneMic) {
            val mic = inputs.firstOrNull { it.type == AudioDeviceInfo.TYPE_BUILTIN_MIC } ?: return "unavailable"
            val phones = outputs.filter { phonesRank(it.type) != null }.minByOrNull { phonesRank(it.type)!! } ?: return "phones"
            return stream(token, phones, mic, false)
        }
        val wired = outputs.firstOrNull { wired(it.type) && inputs.any { mic -> mic.type == it.type } }
        if (wired != null) return stream(token, wired, micOf(wired) ?: return "headset", false)
        if (Build.VERSION.SDK_INT < 31) return "headset"
        val bt = audio.availableCommunicationDevices.firstOrNull {
            it.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO || it.type == AudioDeviceInfo.TYPE_BLE_HEADSET
        } ?: return "headset"
        // Android owns the communication profile. Never switch to the phone mic (that is its own switch) or speaker.
        audio.mode = AudioManager.MODE_IN_COMMUNICATION
        try {
            if (!audio.setCommunicationDevice(bt)) return "headset"
            try {
                repeat(60) {
                    if (token != generation) return "off"
                    if (audio.communicationDevice?.id == bt.id &&
                        audio.getDevices(AudioManager.GET_DEVICES_INPUTS).any { it.type == bt.type }
                    ) return stream(token, bt, micOf(bt) ?: return "headset", true)
                    Thread.sleep(50)
                }
            } finally {
                audio.clearCommunicationDevice()
            }
        } finally {
            audio.mode = AudioManager.MODE_NORMAL
        }
        return "headset"
    }

    private fun micOf(headset: AudioDeviceInfo) =
        audio.getDevices(AudioManager.GET_DEVICES_INPUTS).filter { it.type == headset.type }.singleOrNull()

    @SuppressLint("MissingPermission") // OratoryActivity requests RECORD_AUDIO on explicit opt-in.
    private fun stream(token: Int, output: AudioDeviceInfo, input: AudioDeviceInfo, bluetooth: Boolean): String {
        val builtIn = input.type == AudioDeviceInfo.TYPE_BUILTIN_MIC
        val lost = if (builtIn) "phones" else "headset"
        // A phone may list several built-in microphones and route to any of them.
        fun fromInput(device: AudioDeviceInfo?) = device != null && (device.id == input.id || (builtIn && device.type == input.type))
        if (token != generation) return "off"
        val rate = if (bluetooth) 16000 else 48000
        val block = ShortArray(rate / 100)
        val pcm = AudioFormat.ENCODING_PCM_16BIT
        val monoIn = AudioFormat.CHANNEL_IN_MONO
        val monoOut = AudioFormat.CHANNEL_OUT_MONO
        fun format(mask: Int) = AudioFormat.Builder().setEncoding(pcm).setSampleRate(rate).setChannelMask(mask).build()
        if (token != generation) return "off"
        val recorder = AudioRecord.Builder().setAudioSource(MediaRecorder.AudioSource.VOICE_RECOGNITION)
            .setAudioFormat(format(monoIn))
            .setBufferSizeInBytes(maxOf(block.size * 8, AudioRecord.getMinBufferSize(rate, monoIn, pcm))).build()
        try {
            val player = AudioTrack.Builder().setAudioFormat(format(monoOut))
                .setAudioAttributes(AudioAttributes.Builder().setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .setUsage(if (bluetooth) AudioAttributes.USAGE_VOICE_COMMUNICATION else AudioAttributes.USAGE_MEDIA).build())
                .setBufferSizeInBytes(maxOf(block.size * 4, AudioTrack.getMinBufferSize(rate, monoOut, pcm)))
                .apply { if (Build.VERSION.SDK_INT >= 26) setPerformanceMode(AudioTrack.PERFORMANCE_MODE_LOW_LATENCY) }
                .build()
            val disconnect = object : AudioDeviceCallback() {
                override fun onAudioDevicesRemoved(removed: Array<out AudioDeviceInfo>) {
                    if (generation == token && removed.any { it.id == input.id || it.id == output.id }) {
                        stop()
                        report(lost)
                    }
                }
            }
            // Android sends this before it moves the sound to the speaker; the device callback can come after.
            val noisy = object : BroadcastReceiver() {
                override fun onReceive(c: Context?, intent: Intent?) {
                    if (generation == token && intent?.action == AudioManager.ACTION_AUDIO_BECOMING_NOISY) {
                        stop()
                        report(lost)
                    }
                }
            }
            try {
                audio.registerAudioDeviceCallback(disconnect, main)
                ContextCompat.registerReceiver(context, noisy, IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY),
                    ContextCompat.RECEIVER_NOT_EXPORTED)
                if (!recorder.setPreferredDevice(input) || !player.setPreferredDevice(output)) return lost
                synchronized(lock) {
                    if (token != generation) return "off"
                    playing = player
                    player.play()
                }
                // Establish the actual playback route using silence before sending any microphone samples.
                player.write(block, 0, block.size)
                if (token != generation) return "off"
                recorder.startRecording()
                if (recorder.recordingState != AudioRecord.RECORDSTATE_RECORDING) return "busy"
                var ready = false
                var attempts = 0
                while (token == generation) {
                    val count = recorder.read(block, 0, block.size)
                    if (count <= 0) return "unavailable"
                    if (token != generation) break
                    if (!fromInput(recorder.routedDevice) || player.routedDevice?.id != output.id) {
                        if (ready || ++attempts > 100) return lost
                        block.fill(0)
                    } else {
                        if (!ready) {
                            ready = true
                            main.post { if (token == generation) report(when { bluetooth -> "bluetooth"; output.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP -> "delay"; else -> "active" }) }
                        }
                        val level = gain
                        for (i in 0 until count) block[i] = amplify(block[i], level)
                    }
                    if (token != generation) break
                    if (player.write(block, 0, count) != count) return "unavailable"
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

        /** Outputs worn on the ears, best first; null for speakers. Bluetooth audio comes last: it always lags. */
        internal fun phonesRank(type: Int): Int? = when (type) {
            AudioDeviceInfo.TYPE_WIRED_HEADPHONES -> 0
            AudioDeviceInfo.TYPE_WIRED_HEADSET -> 1
            22 -> 2 // TYPE_USB_HEADSET (API 26)
            AudioDeviceInfo.TYPE_USB_DEVICE -> 3
            23 -> 4 // TYPE_HEARING_AID (API 28)
            26 -> 5 // TYPE_BLE_HEADSET (API 31)
            AudioDeviceInfo.TYPE_BLUETOOTH_A2DP -> 6
            else -> null
        }

        // Linear at whisper levels, smooth compression towards half scale for sudden loud sounds.
        internal fun amplify(sample: Short, gain: Int): Short {
            val x = sample.toInt() * gain.coerceIn(1, 8)
            return (x * 16384L / (16384 + abs(x))).toShort()
        }
    }
}
