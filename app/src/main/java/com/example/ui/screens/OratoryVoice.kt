package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.*
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.os.Looper
import android.os.Process
import androidx.core.content.ContextCompat
import java.util.concurrent.Executor
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.abs

/** Live sidetone only. No files, background service, network or change to system volume. */
internal class OratoryVoice(private val context: Context, private val report: (String) -> Unit) {
    private val audio = requireNotNull(context.getSystemService(AudioManager::class.java))
    private val main = Handler(Looper.getMainLooper())
    private val worker = Executors.newSingleThreadExecutor()
    /** Routing, mode and capture-silencing callbacks: never queued behind the UI thread. */
    private val watcher = HandlerThread("oratory-voice-route").apply { start() }
    private val watch = Handler(watcher.looper)
    private val watchExecutor = Executor { watch.post(it) }
    private val generation = AtomicInteger()
    @Volatile var gain = 2
    /** The phone's own microphone with headphones that have none. Only ever set by the person's switch (2.7.4). */
    @Volatile var phoneMic = false
    private val lock = Any()
    private var playing: AudioTrack? = null

    // Any thread may stop. A stale worker cannot re-enable the switch.
    fun stop() {
        generation.incrementAndGet()
        synchronized(lock) {
            playing?.let { track ->
                runCatching { track.setVolume(0f); track.pause(); track.flush() }
            }
        }
    }

    fun close() {
        stop()
        worker.shutdown()
        watcher.quitSafely()
    }

    /** Stops from a watcher thread and tells the scene why, on the UI thread. */
    private fun abort(token: Int, status: String) {
        if (generation.get() != token) return
        stop()
        main.post { report(status) }
    }

    fun start() {
        stop()
        val token = generation.get()
        worker.execute {
            Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO)
            val result = try {
                monitor(token)
            } catch (_: SecurityException) {
                "permission"
            } catch (_: Exception) {
                "unavailable"
            }
            main.post { if (generation.get() == token) report(result) }
        }
    }

    private fun monitor(token: Int): String {
        if (token != generation.get()) return "off"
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
                // Android documents up to 30 s for a communication device; wait 10 s, still cancellable every 20 ms.
                repeat(500) {
                    if (token != generation.get()) return "off"
                    if (audio.communicationDevice?.id == bt.id &&
                        audio.getDevices(AudioManager.GET_DEVICES_INPUTS).any { it.type == bt.type }
                    ) return stream(token, bt, micOf(bt) ?: return "headset", true)
                    Thread.sleep(20)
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
        if (token != generation.get()) return "off"
        val plan = plan(input, output, bluetooth)
        val rate = plan.rate
        val block = ShortArray(plan.block)
        val pcm = AudioFormat.ENCODING_PCM_16BIT
        val monoIn = AudioFormat.CHANNEL_IN_MONO
        val monoOut = AudioFormat.CHANNEL_OUT_MONO
        fun format(mask: Int) = AudioFormat.Builder().setEncoding(pcm).setSampleRate(rate).setChannelMask(mask).build()
        if (token != generation.get()) return "off"
        val recorder = openRecorder(format(monoIn), VoiceBuffer.recordBytes(rate, AudioRecord.getMinBufferSize(rate, monoIn, pcm)), bluetooth)
        try {
            val player = AudioTrack.Builder().setAudioFormat(format(monoOut))
                .setAudioAttributes(AudioAttributes.Builder().setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .setUsage(if (bluetooth) AudioAttributes.USAGE_VOICE_COMMUNICATION else AudioAttributes.USAGE_MEDIA).build())
                .setBufferSizeInBytes(VoiceBuffer.playbackBytes(rate, AudioTrack.getMinBufferSize(rate, monoOut, pcm)))
                .apply { if (Build.VERSION.SDK_INT >= 26) setPerformanceMode(AudioTrack.PERFORMANCE_MODE_LOW_LATENCY) }
                .build()
            val verified = AtomicBoolean(false)
            val expectedMode = if (bluetooth) AudioManager.MODE_IN_COMMUNICATION else AudioManager.MODE_NORMAL
            val disconnect = object : AudioDeviceCallback() {
                override fun onAudioDevicesRemoved(removed: Array<out AudioDeviceInfo>) {
                    if (removed.any { it.id == input.id || it.id == output.id }) abort(token, lost)
                }
            }
            // The broadcast and the reroute have no documented order: routing listeners below act first.
            val noisy = object : BroadcastReceiver() {
                override fun onReceive(c: Context?, intent: Intent?) {
                    if (intent?.action == AudioManager.ACTION_AUDIO_BECOMING_NOISY) abort(token, lost)
                }
            }
            // Once the route is verified, any move of either end silences at once, on the watcher thread,
            // without waiting for the next block. Samples already queued are flushed by stop().
            val playerRoute = AudioRouting.OnRoutingChangedListener { router ->
                if (verified.get() && router.routedDevice?.id != output.id) abort(token, lost)
            }
            val recorderRoute = AudioRouting.OnRoutingChangedListener { router ->
                if (verified.get() && !fromInput(router.routedDevice)) abort(token, lost)
            }
            val modeWatch: Any? = if (Build.VERSION.SDK_INT >= 31) AudioManager.OnModeChangedListener { mode ->
                if (mode != expectedMode) abort(token, "busy")
            } else null
            val silenced: AudioManager.AudioRecordingCallback? = if (Build.VERSION.SDK_INT >= 29) object : AudioManager.AudioRecordingCallback() {
                override fun onRecordingConfigChanged(configs: MutableList<AudioRecordingConfiguration>) {
                    if (configs.any { it.clientAudioSessionId == recorder.audioSessionId && it.isClientSilenced }) abort(token, "busy")
                }
            } else null
            try {
                audio.registerAudioDeviceCallback(disconnect, watch)
                ContextCompat.registerReceiver(context, noisy, IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY),
                    null, watch, ContextCompat.RECEIVER_NOT_EXPORTED)
                // Best effort: the per-block route check and the mode poll below remain the guarantee.
                runCatching { player.addOnRoutingChangedListener(playerRoute, watch) }
                runCatching { recorder.addOnRoutingChangedListener(recorderRoute, watch) }
                if (Build.VERSION.SDK_INT >= 31) runCatching { audio.addOnModeChangedListener(watchExecutor, modeWatch as AudioManager.OnModeChangedListener) }
                if (Build.VERSION.SDK_INT >= 29) runCatching { audio.registerAudioRecordingCallback(silenced!!, watch) }
                if (!recorder.setPreferredDevice(input) || !player.setPreferredDevice(output)) return lost
                // Codex's tuning, now on both paths: start the playback queue at two blocks and grow it by a
                // block per underrun up to the device's own allocation. Never shrinks, never drops samples.
                val queue = if (bluetooth && plan.rate == VoiceBuffer.BT_RATE) BluetoothQueue(player.bufferSizeInFrames)
                    else plan.queue(player.bufferSizeInFrames)
                val resize: (Int) -> Int = { requested ->
                    try {
                        player.setBufferSizeInFrames(requested)
                    } catch (_: UnsupportedOperationException) {
                        AudioTrack.ERROR_INVALID_OPERATION
                    }
                }
                queue.start(resize)
                synchronized(lock) {
                    if (token != generation.get()) return "off"
                    playing = player
                    player.play()
                }
                // Establish the actual playback route using silence before sending any microphone samples.
                if (player.write(block, 0, block.size) != block.size) return "unavailable"
                if (token != generation.get()) return "off"
                recorder.startRecording()
                if (recorder.recordingState != AudioRecord.RECORDSTATE_RECORDING) return "busy"
                var unverifiedFrames = 0
                var framesUntilModeCheck = rate / 4
                val limiter = VoiceLimiter(rate)
                while (token == generation.get()) {
                    val count = recorder.read(block, 0, block.size)
                    if (count <= 0) return "unavailable"
                    if (token != generation.get()) break
                    if (!fromInput(recorder.routedDevice) || player.routedDevice?.id != output.id) {
                        unverifiedFrames += count
                        if (verified.get() || unverifiedFrames > rate) return lost
                        block.fill(0)
                    } else {
                        if (!verified.get()) {
                            verified.set(true)
                            queue.observe(player.underrunCount, resize)
                            main.post { if (token == generation.get()) report(when { bluetooth -> "bluetooth"; output.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP -> "delay"; else -> "active" }) }
                        }
                        limiter.process(block, count, gain)
                    }
                    // A call or another app taking over the audio mode ends the session (also before API 31).
                    framesUntilModeCheck -= count
                    if (framesUntilModeCheck <= 0) {
                        framesUntilModeCheck = rate / 4
                        if (audio.mode != expectedMode) return "busy"
                    }
                    if (token != generation.get()) break
                    if (player.write(block, 0, count) != count) return "unavailable"
                    if (verified.get() && queue.due(count)) queue.observe(player.underrunCount, resize)
                }
                return "off"
            } finally {
                synchronized(lock) { playing = null }
                runCatching { player.removeOnRoutingChangedListener(playerRoute) }
                runCatching { recorder.removeOnRoutingChangedListener(recorderRoute) }
                if (Build.VERSION.SDK_INT >= 31) runCatching { audio.removeOnModeChangedListener(modeWatch as AudioManager.OnModeChangedListener) }
                if (Build.VERSION.SDK_INT >= 29) runCatching { audio.unregisterAudioRecordingCallback(silenced!!) }
                player.release()
                audio.unregisterAudioDeviceCallback(disconnect)
                runCatching { context.unregisterReceiver(noisy) }
            }
        } finally {
            recorder.release()
            block.fill(0)
        }
    }

    private fun plan(input: AudioDeviceInfo, output: AudioDeviceInfo, bluetooth: Boolean): MonitorPlan =
        if (bluetooth) {
            val le = Build.VERSION.SDK_INT >= 31 && output.type == AudioDeviceInfo.TYPE_BLE_HEADSET
            fun rates(d: AudioDeviceInfo) = if (le) runCatching { d.sampleRates }.getOrNull() ?: IntArray(0) else IntArray(0)
            VoiceBuffer.bluetooth(le, rates(input), rates(output))
        } else VoiceBuffer.wired(
            audio.getProperty(AudioManager.PROPERTY_OUTPUT_SAMPLE_RATE)?.toIntOrNull(),
            audio.getProperty(AudioManager.PROPERTY_OUTPUT_FRAMES_PER_BUFFER)?.toIntOrNull(),
        )

    /**
     * Wired and USB on Android 10+: VOICE_PERFORMANCE, Android's source for live monitoring ("the capture
     * path will minimize latency"), falling back to VOICE_RECOGNITION (no AGC or noise suppression) where a
     * device refuses it. Bluetooth keeps VOICE_RECOGNITION on the communication route. Android 11+ marks
     * the capture privacy sensitive so no other client (including the Assistant) can listen at the same time.
     */
    @SuppressLint("MissingPermission")
    private fun openRecorder(format: AudioFormat, bytes: Int, bluetooth: Boolean): AudioRecord {
        fun build(source: Int) = AudioRecord.Builder().setAudioSource(source).setAudioFormat(format)
            .setBufferSizeInBytes(bytes)
            .apply { if (Build.VERSION.SDK_INT >= 30) setPrivacySensitive(true) }
            .build()
        if (!bluetooth && Build.VERSION.SDK_INT >= 29) {
            val performance = runCatching { build(MediaRecorder.AudioSource.VOICE_PERFORMANCE) }.getOrNull()
            if (performance != null && performance.state == AudioRecord.STATE_INITIALIZED) return performance
            performance?.release()
        }
        return build(MediaRecorder.AudioSource.VOICE_RECOGNITION)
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
