package com.example.ui.screens

import android.app.Application
import android.content.Context
import android.content.Intent
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.io.File
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.AudioDeviceInfoBuilder
import org.robolectric.util.ReflectionHelpers

/**
 * Critic's simulation of «Mi oratorio → Amplificador de voz» (OratoryVoice) with synthetic devices,
 * a synthetic microphone and a recording loudspeaker. Every test writes what it observed to
 * build/critico/voice/<test>.txt. It proves code paths, not acoustics: physical latency, Bluetooth
 * codecs, vendor routing and real unplugging still need a phone (HARDWARE-PENDING.md).
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], shadows = [CriticoShadowAudioRecord::class, CriticoShadowAudioTrack::class])
class OratoryVoiceSimulationTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val audio = app.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val statuses = CopyOnWriteArrayList<String>()
    private val log = StringBuilder()
    private lateinit var voice: OratoryVoice

    private val speaker = device(AudioDeviceInfo.TYPE_BUILTIN_SPEAKER, 1)
    private val earpiece = device(AudioDeviceInfo.TYPE_BUILTIN_EARPIECE, 2)
    private val builtInMic = device(AudioDeviceInfo.TYPE_BUILTIN_MIC, 3, source = true)
    private val wiredOut = device(AudioDeviceInfo.TYPE_WIRED_HEADSET, 10)
    private val wiredIn = device(AudioDeviceInfo.TYPE_WIRED_HEADSET, 11, source = true)
    private val headphones = device(AudioDeviceInfo.TYPE_WIRED_HEADPHONES, 12)
    private val usbOut = device(AudioDeviceInfo.TYPE_USB_HEADSET, 20)
    private val usbIn = device(AudioDeviceInfo.TYPE_USB_HEADSET, 21, source = true)
    private val scoOut = device(AudioDeviceInfo.TYPE_BLUETOOTH_SCO, 30)
    private val scoIn = device(AudioDeviceInfo.TYPE_BLUETOOTH_SCO, 31, source = true)
    private val a2dp = device(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP, 32)

    /** [source] = microphone side (AudioPort.ROLE_SOURCE), otherwise an output (ROLE_SINK). */
    private fun device(type: Int, id: Int, source: Boolean = false): AudioDeviceInfo {
        val info = AudioDeviceInfoBuilder.newBuilder().setType(type).build()
        val port = ReflectionHelpers.getField<Any>(info, "mPort")
        val handle = ReflectionHelpers.getField<Any>(port, "mHandle")
        ReflectionHelpers.setField(handle, "mId", id)
        // setPreferredDevice() refuses a device whose role is not SOURCE (AudioRecord) or SINK (AudioTrack).
        ReflectionHelpers.setField(port, "mRole", if (source) 1 else 2)
        // AudioDeviceInfoBuilder maps types through the output table, so an input-only type such as the built-in
        // microphone would read back as TYPE_UNKNOWN. Give it Android's internal input code (DEVICE_IN_BUILTIN_MIC).
        if (source && type == AudioDeviceInfo.TYPE_BUILTIN_MIC) ReflectionHelpers.setField(port, "mType", 0x80000004.toInt())
        return info
    }

    @Before fun setUp() {
        CriticoShadowAudioRecord.reset()
        CriticoShadowAudioTrack.reset()
        audio.mode = AudioManager.MODE_NORMAL
        voice = OratoryVoice(app) { statuses.add(it) }
    }

    @After fun tearDown() {
        voice.close()
        waitFor(1500) { CriticoShadowAudioRecord.released.get() >= CriticoShadowAudioRecord.started.get() }
        CriticoShadowAudioRecord.reset()
        CriticoShadowAudioTrack.reset()
    }

    private fun idle() = shadowOf(Looper.getMainLooper()).idle()

    private fun waitFor(timeoutMs: Long = 4000, condition: () -> Boolean): Boolean {
        val end = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < end) {
            idle()
            if (condition()) return true
            Thread.sleep(5)
        }
        idle()
        return condition()
    }

    private fun devices(outputs: List<AudioDeviceInfo>, inputs: List<AudioDeviceInfo>) {
        shadowOf(audio).setOutputDevices(outputs)
        shadowOf(audio).setInputDevices(inputs)
    }

    /** Continuous sine at [amplitude] (PCM16) and [hz], paced like a real capture. */
    private fun sine(amplitude: Int, hz: Double = 440.0, rate: () -> Int = { CriticoShadowAudioRecord.lastSampleRate.takeIf { it > 0 } ?: 48000 }) {
        val phase = AtomicLong()
        CriticoShadowAudioRecord.source = { data, offset, size ->
            val r = rate()
            for (i in 0 until size) {
                val n = phase.getAndIncrement()
                data[offset + i] = (amplitude * sin(2 * PI * hz * n / r)).roundToInt().toShort()
            }
            Thread.sleep(maxOf(1L, size * 1000L / r))
            size
        }
    }

    private fun writes() = synchronized(CriticoShadowAudioTrack.writes) { CriticoShadowAudioTrack.writes.toList() }

    private fun note(line: String) { log.appendLine(line) }

    private fun save(name: String) {
        val dir = File("build/critico/voice").apply { mkdirs() }
        File(dir, "$name.txt").writeText(log.toString())
    }

    private fun startActive(expected: String = "active"): Boolean {
        voice.start()
        return waitFor { expected in statuses }
    }

    @Test fun wiredHeadsetPlaysOnlyAfterASilentRouteCheckAndReleasesEverything() {
        devices(listOf(speaker, wiredOut), listOf(builtInMic, wiredIn))
        CriticoShadowAudioRecord.routed = wiredIn
        CriticoShadowAudioTrack.route(wiredOut)
        sine(1000)
        voice.gain = 2
        val receiversBefore = shadowOf(app).registeredReceivers.size
        assertTrue("active reported", startActive())
        waitFor(600) { writes().size > 30 }
        val stopAt = System.nanoTime()
        voice.stop()
        assertTrue("microphone released", waitFor { CriticoShadowAudioRecord.released.get() == 1 })
        idle()
        val all = writes()
        val first = all.first()
        val afterStop = all.count { it.atNanos > stopAt && it.peak > 0 && it.playState == AudioTrack.PLAYSTATE_PLAYING }
        val beforeRoute = all.takeWhile { it.peak == 0 }.size
        note("statuses=$statuses")
        note("writes=${all.size} firstWritePeak=${first.peak} silentWritesBeforeVoice=$beforeRoute blockSamples=${first.samples.size} trackRate=${CriticoShadowAudioTrack.lastSampleRate} recordRate=${CriticoShadowAudioRecord.lastSampleRate}")
        note("audibleWritesAfterStop=$afterStop recorderStarted=${CriticoShadowAudioRecord.started.get()} released=${CriticoShadowAudioRecord.released.get()}")
        note("routesOfAudibleWrites=${all.filter { it.peak > 0 }.map { it.routedId }.distinct()}")
        note("receivers before=$receiversBefore after=${shadowOf(app).registeredReceivers.size}")
        val peakOut = all.maxOf { it.peak }
        note("input peak=1000 gain=2 output peak=$peakOut effective gain=${"%.3f".format(peakOut / 1000.0)}")
        save("wired_happy_path")
        assertEquals(0, first.peak)
        assertTrue(all.filter { it.peak > 0 }.all { it.routedId == wiredOut.id })
        assertEquals(0, afterStop)
        assertEquals(receiversBefore, shadowOf(app).registeredReceivers.size)
    }

    @Test fun noHeadsetNeverOpensTheMicrophoneOrTheLoudspeaker() {
        devices(listOf(speaker, earpiece), listOf(builtInMic))
        sine(3000)
        voice.start()
        assertTrue(waitFor { statuses.isNotEmpty() })
        note("statuses=$statuses recorderStarted=${CriticoShadowAudioRecord.started.get()} writes=${writes().size}")
        save("no_headset")
        assertEquals(listOf("headset"), statuses.toList())
        assertEquals(0, CriticoShadowAudioRecord.started.get())
        assertEquals(0, writes().size)
    }

    @Test fun headphonesWithoutMicrophoneAreRefused() {
        devices(listOf(speaker, headphones), listOf(builtInMic))
        voice.start()
        assertTrue(waitFor { statuses.isNotEmpty() })
        note("statuses=$statuses recorderStarted=${CriticoShadowAudioRecord.started.get()} writes=${writes().size}")
        save("headphones_without_mic")
        assertEquals(listOf("headset"), statuses.toList())
        assertEquals(0, writes().size)
    }

    @Test fun bluetoothMusicOnlyHeadphonesAreRefusedWithoutUsingThePhoneMicrophone() {
        devices(listOf(speaker, a2dp), listOf(builtInMic))
        shadowOf(audio).setAvailableCommunicationDevices(listOf(earpiece, speaker))
        voice.start()
        assertTrue(waitFor { statuses.isNotEmpty() })
        note("statuses=$statuses recorderStarted=${CriticoShadowAudioRecord.started.get()} writes=${writes().size} mode=${audio.mode}")
        save("a2dp_only")
        assertEquals(listOf("headset"), statuses.toList())
        assertEquals(0, CriticoShadowAudioRecord.started.get())
        assertEquals(AudioManager.MODE_NORMAL, audio.mode)
    }

    @Test fun routeMovingToTheLoudspeakerStopsBeforeAnyVoiceReachesIt() {
        devices(listOf(speaker, wiredOut), listOf(builtInMic, wiredIn))
        CriticoShadowAudioRecord.routed = wiredIn
        CriticoShadowAudioTrack.route(wiredOut)
        sine(2000)
        assertTrue(startActive())
        waitFor(400) { writes().size > 20 }
        val switchAt = System.nanoTime()
        CriticoShadowAudioTrack.route(speaker)
        assertTrue("stopped", waitFor { "headset" in statuses })
        assertTrue(waitFor { CriticoShadowAudioRecord.released.get() == 1 })
        val leaked = writes().filter { it.atNanos >= switchAt && it.routedId == speaker.id && it.peak > 0 }
        val detectMs = (writes().last().atNanos - switchAt) / 1e6
        note("statuses=$statuses voiceWritesWhileRoutedToSpeaker=${leaked.size} lastWriteAfterSwitchMs=${"%.1f".format(detectMs)}")
        save("route_to_speaker")
        assertEquals(0, leaked.size)
    }

    @Test fun headsetRemovalCallbackStopsAndSilencesTheTrack() {
        devices(listOf(speaker, wiredOut), listOf(builtInMic, wiredIn))
        CriticoShadowAudioRecord.routed = wiredIn
        CriticoShadowAudioTrack.route(wiredOut)
        sine(2000)
        assertTrue(startActive())
        waitFor(300) { writes().size > 15 }
        val removedAt = System.nanoTime()
        shadowOf(audio).removeOutputDevice(wiredOut, true)
        idle()
        assertTrue(waitFor { "headset" in statuses })
        assertTrue(waitFor { CriticoShadowAudioRecord.released.get() == 1 })
        val audibleAfter = writes().count { it.atNanos > removedAt && it.peak > 0 && it.playState == AudioTrack.PLAYSTATE_PLAYING }
        note("statuses=$statuses audiblePlayingWritesAfterRemoval=$audibleAfter")
        save("device_removed")
        assertTrue("at most the block already in flight", audibleAfter <= 1)
    }

    @Test fun becomingNoisyBroadcastStops() {
        devices(listOf(speaker, wiredOut), listOf(builtInMic, wiredIn))
        CriticoShadowAudioRecord.routed = wiredIn
        CriticoShadowAudioTrack.route(wiredOut)
        sine(2000)
        assertTrue(startActive())
        waitFor(300) { writes().size > 15 }
        val at = System.nanoTime()
        app.sendBroadcast(Intent(AudioManager.ACTION_AUDIO_BECOMING_NOISY).setPackage(app.packageName))
        idle()
        assertTrue(waitFor { "headset" in statuses })
        assertTrue(waitFor { CriticoShadowAudioRecord.released.get() == 1 })
        val audible = writes().filter { it.atNanos > at && it.peak > 0 && it.playState == AudioTrack.PLAYSTATE_PLAYING }
        // Measured in time, not in blocks: the candidate writes 5 ms blocks where 2.7.2 wrote 10 ms ones.
        // The allowance stays what it was for 2.7.2: one 10 ms block at 48 kHz.
        val audibleMs = audible.sumOf { it.samples.size } / 48.0
        note("statuses=$statuses audiblePlayingWritesAfterNoisy=${audible.size} audibleMsAfterNoisy=$audibleMs")
        save("becoming_noisy")
        assertTrue(audibleMs <= 10.0)
    }

    @Test fun twentyStartStopCyclesLeaveNoMicrophoneReceiverOrTrackOpen() {
        devices(listOf(speaker, usbOut), listOf(builtInMic, usbIn))
        CriticoShadowAudioRecord.routed = usbIn
        CriticoShadowAudioTrack.route(usbOut)
        sine(800)
        val receiversBefore = shadowOf(app).registeredReceivers.size
        var activeCycles = 0
        repeat(20) { cycle ->
            statuses.clear()
            voice.start()
            if (waitFor(2000) { "active" in statuses }) activeCycles++
            voice.stop()
            waitFor(1500) { CriticoShadowAudioRecord.released.get() == cycle + 1 }
        }
        note("activeCycles=$activeCycles started=${CriticoShadowAudioRecord.started.get()} released=${CriticoShadowAudioRecord.released.get()}")
        note("receivers before=$receiversBefore after=${shadowOf(app).registeredReceivers.size}")
        save("start_stop_cycles")
        assertEquals(20, activeCycles)
        assertEquals(CriticoShadowAudioRecord.started.get(), CriticoShadowAudioRecord.released.get())
        assertEquals(receiversBefore, shadowOf(app).registeredReceivers.size)
    }

    @Test fun startingDuringACallIsRefused() {
        devices(listOf(speaker, wiredOut), listOf(builtInMic, wiredIn))
        audio.mode = AudioManager.MODE_IN_CALL
        voice.start()
        assertTrue(waitFor { statuses.isNotEmpty() })
        note("statuses=$statuses recorderStarted=${CriticoShadowAudioRecord.started.get()}")
        save("start_in_call")
        assertEquals(listOf("busy"), statuses.toList())
        assertEquals(0, CriticoShadowAudioRecord.started.get())
    }

    /** Expected by the brief: a call or another app taking the audio stops the monitor. */
    @Test fun aCallThatStartsWhileListeningStopsTheMonitor() {
        devices(listOf(speaker, wiredOut), listOf(builtInMic, wiredIn))
        CriticoShadowAudioRecord.routed = wiredIn
        CriticoShadowAudioTrack.route(wiredOut)
        sine(2000)
        assertTrue(startActive())
        waitFor(300) { writes().size > 15 }
        audio.mode = AudioManager.MODE_IN_CALL
        val stopped = waitFor(1500) { CriticoShadowAudioRecord.released.get() == 1 }
        note("statuses=$statuses recorderReleasedWithin1500ms=$stopped focusRequest=${shadowOf(audio).lastAudioFocusRequest}")
        save("call_while_listening")
        assertTrue("monitor should stop when the audio mode leaves MODE_NORMAL", stopped)
    }

    /**
     * Owner's decision (22 Dec 2026): the voice is mixed over the scene's music and effects, like cupping a hand to the
     * ear, so the monitor must not take audio focus and silence them. Calls still stop it (mode checks above).
     */
    @Test fun monitorLeavesMusicAndEffectsPlaying() {
        devices(listOf(speaker, wiredOut), listOf(builtInMic, wiredIn))
        CriticoShadowAudioRecord.routed = wiredIn
        CriticoShadowAudioTrack.route(wiredOut)
        sine(1000)
        assertTrue(startActive())
        val request = shadowOf(audio).lastAudioFocusRequest
        note("lastAudioFocusRequest=$request (none expected: music and effects keep playing)")
        save("audio_focus")
        assertTrue("the monitor requested audio focus and would pause the music", request == null)
    }

    @Test fun bluetoothHeadsetUsesTheCommunicationRouteAndRestoresIt() {
        devices(listOf(speaker, earpiece, scoOut), listOf(builtInMic, scoIn))
        shadowOf(audio).setAvailableCommunicationDevices(listOf(earpiece, speaker, scoOut))
        CriticoShadowAudioRecord.routed = scoIn
        CriticoShadowAudioTrack.route(scoOut)
        sine(1500, 300.0)
        voice.start()
        val ok = waitFor(5000) { "bluetooth" in statuses }
        val modeDuring = audio.mode
        val deviceDuring = audio.communicationDevice?.type
        waitFor(300) { writes().size > 20 }
        val all = writes()
        voice.stop()
        waitFor { CriticoShadowAudioRecord.released.get() == 1 }
        waitFor(1000) { audio.mode == AudioManager.MODE_NORMAL }
        note("statuses=$statuses reachedBluetooth=$ok modeDuring=$modeDuring communicationDeviceDuring=$deviceDuring")
        note("trackRate=${CriticoShadowAudioTrack.lastSampleRate} recordRate=${CriticoShadowAudioRecord.lastSampleRate} blockSamples=${all.drop(1).firstOrNull()?.samples?.size}")
        note("modeAfter=${audio.mode} communicationDeviceAfter=${audio.communicationDevice?.type} resizeRequests=${CriticoShadowAudioTrack.resizeRequests}")
        save("bluetooth_sco")
        assertTrue(ok)
        assertEquals(AudioManager.MODE_IN_COMMUNICATION, modeDuring)
        assertEquals(AudioManager.MODE_NORMAL, audio.mode)
    }

    @Test fun bluetoothRouteFallingBackToTheEarpieceStopsWithoutVoiceThere() {
        devices(listOf(speaker, earpiece, scoOut), listOf(builtInMic, scoIn))
        shadowOf(audio).setAvailableCommunicationDevices(listOf(earpiece, speaker, scoOut))
        CriticoShadowAudioRecord.routed = scoIn
        CriticoShadowAudioTrack.route(scoOut)
        sine(1500, 300.0)
        voice.start()
        assertTrue(waitFor(5000) { "bluetooth" in statuses })
        waitFor(300) { writes().size > 20 }
        val at = System.nanoTime()
        CriticoShadowAudioTrack.route(earpiece)
        assertTrue(waitFor { "headset" in statuses })
        waitFor { CriticoShadowAudioRecord.released.get() == 1 }
        val leaked = writes().count { it.atNanos >= at && it.routedId == earpiece.id && it.peak > 0 }
        note("statuses=$statuses voiceWritesOnEarpiece=$leaked modeAfter=${audio.mode}")
        save("bluetooth_to_earpiece")
        assertEquals(0, leaked)
    }

    /** 2.7.4 «Usar el micrófono del teléfono»: built-in mic into music-only Bluetooth headphones. */
    @Test fun phoneMicrophoneIntoBluetoothMusicHeadphonesReportsTheDelayAndNeverUsesTheSpeaker() {
        devices(listOf(speaker, a2dp), listOf(builtInMic))
        CriticoShadowAudioRecord.routed = builtInMic
        CriticoShadowAudioTrack.route(a2dp)
        sine(1500)
        voice.phoneMic = true
        assertTrue("delay reported", startActive("delay"))
        waitFor(300) { writes().size > 15 }
        val switchAt = System.nanoTime()
        CriticoShadowAudioTrack.route(speaker)
        assertTrue("stopped", waitFor { "phones" in statuses })
        assertTrue(waitFor { CriticoShadowAudioRecord.released.get() == 1 })
        val leaked = writes().filter { it.atNanos >= switchAt && it.routedId == speaker.id && it.peak > 0 }
        note("statuses=$statuses voiceWritesWhileRoutedToSpeaker=${leaked.size} audibleRoutes=${writes().filter { it.peak > 0 }.map { it.routedId }.distinct()}")
        save("phone_mic_a2dp")
        assertEquals(0, leaked.size)
    }

    @Test fun phoneMicrophoneStopsWhenACallStarts() {
        devices(listOf(speaker, headphones), listOf(builtInMic))
        CriticoShadowAudioRecord.routed = builtInMic
        CriticoShadowAudioTrack.route(headphones)
        sine(1500)
        voice.phoneMic = true
        assertTrue(startActive())
        waitFor(300) { writes().size > 15 }
        audio.mode = AudioManager.MODE_IN_CALL
        val stopped = waitFor(1500) { CriticoShadowAudioRecord.released.get() == 1 }
        note("statuses=$statuses recorderReleasedWithin1500ms=$stopped")
        save("phone_mic_call")
        assertTrue(stopped)
    }

    @Test fun harnessBuiltInMicrophoneReadsBackAsBuiltInMic() {
        assertEquals(AudioDeviceInfo.TYPE_BUILTIN_MIC, builtInMic.type)
    }

    @Test fun phoneMicrophoneWithoutHeadphonesNeverUsesTheSpeaker() {
        devices(listOf(speaker, earpiece), listOf(builtInMic))
        sine(3000)
        voice.phoneMic = true
        voice.start()
        assertTrue(waitFor { statuses.isNotEmpty() })
        note("statuses=$statuses recorderStarted=${CriticoShadowAudioRecord.started.get()} writes=${writes().size}")
        save("phone_mic_no_headphones")
        assertEquals(listOf("phones"), statuses.toList())
        assertEquals(0, CriticoShadowAudioRecord.started.get())
    }

    @Test fun stopReleasesTheMicrophoneQuickly() {
        devices(listOf(speaker, wiredOut), listOf(builtInMic, wiredIn))
        CriticoShadowAudioRecord.routed = wiredIn
        CriticoShadowAudioTrack.route(wiredOut)
        sine(1000)
        val samples = mutableListOf<Double>()
        repeat(10) { cycle ->
            statuses.clear()
            assertTrue(startActive())
            waitFor(150) { false }
            val t0 = System.nanoTime()
            voice.stop()
            waitFor(1000) { CriticoShadowAudioRecord.released.get() == cycle + 1 }
            samples += (System.nanoTime() - t0) / 1e6
        }
        note("stop->release ms (simulation, includes polling granularity of 5 ms): ${samples.map { "%.1f".format(it) }}")
        note("max=${"%.1f".format(samples.max())} median=${"%.1f".format(samples.sorted()[samples.size / 2])}")
        save("stop_latency")
        assertTrue(samples.max() < 200)
    }
}
