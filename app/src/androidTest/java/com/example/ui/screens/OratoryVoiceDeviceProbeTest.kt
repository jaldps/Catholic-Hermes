package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioDeviceInfo
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import android.os.Build
import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Critic's probe on an Android emulator (docs/review/catholic1-2.7.2/AUDIO-LATENCY.md). It records the
 * audio parameters Android offers OratoryVoice's configuration and checks that, with no headset,
 * the monitor refuses without opening the microphone. Emulator values are not phone values.
 * Output goes to logcat with the tag CRITICO.
 */
@RunWith(AndroidJUnit4::class)
class OratoryVoiceDeviceProbeTest {
    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private val audio = context.getSystemService(AudioManager::class.java)

    private fun out(line: String) { Log.i("CRITICO", line) }

    private fun typeName(t: Int) = when (t) {
        AudioDeviceInfo.TYPE_BUILTIN_SPEAKER -> "builtin_speaker"
        AudioDeviceInfo.TYPE_BUILTIN_EARPIECE -> "builtin_earpiece"
        AudioDeviceInfo.TYPE_BUILTIN_MIC -> "builtin_mic"
        AudioDeviceInfo.TYPE_TELEPHONY -> "telephony"
        AudioDeviceInfo.TYPE_WIRED_HEADSET -> "wired_headset"
        AudioDeviceInfo.TYPE_BLUETOOTH_SCO -> "bt_sco"
        AudioDeviceInfo.TYPE_BLUETOOTH_A2DP -> "bt_a2dp"
        else -> "type$t"
    }

    @Test fun audioParametersOfferedToTheMonitor() {
        val pm = context.packageManager
        out("device=${Build.MANUFACTURER} ${Build.MODEL} sdk=${Build.VERSION.SDK_INT} (emulator values, not a phone)")
        out("PROPERTY_OUTPUT_SAMPLE_RATE=${audio.getProperty(AudioManager.PROPERTY_OUTPUT_SAMPLE_RATE)}")
        out("PROPERTY_OUTPUT_FRAMES_PER_BUFFER=${audio.getProperty(AudioManager.PROPERTY_OUTPUT_FRAMES_PER_BUFFER)}")
        out("PROPERTY_SUPPORT_AUDIO_SOURCE_UNPROCESSED=${audio.getProperty(AudioManager.PROPERTY_SUPPORT_AUDIO_SOURCE_UNPROCESSED)}")
        out("FEATURE_AUDIO_LOW_LATENCY=${pm.hasSystemFeature(PackageManager.FEATURE_AUDIO_LOW_LATENCY)} FEATURE_AUDIO_PRO=${pm.hasSystemFeature(PackageManager.FEATURE_AUDIO_PRO)}")
        out("outputs=${audio.getDevices(AudioManager.GET_DEVICES_OUTPUTS).joinToString { typeName(it.type) + ":" + it.sampleRates.joinToString("/") }}")
        out("inputs=${audio.getDevices(AudioManager.GET_DEVICES_INPUTS).joinToString { typeName(it.type) + ":" + it.sampleRates.joinToString("/") }}")
        for (rate in listOf(16000, 48000)) {
            val pcm = AudioFormat.ENCODING_PCM_16BIT
            val minTrack = AudioTrack.getMinBufferSize(rate, AudioFormat.CHANNEL_OUT_MONO, pcm)
            val minRecord = AudioRecord.getMinBufferSize(rate, AudioFormat.CHANNEL_IN_MONO, pcm)
            val block = rate / 100
            val requested = maxOf(block * 4, minTrack)
            val track = AudioTrack.Builder()
                .setAudioFormat(AudioFormat.Builder().setEncoding(pcm).setSampleRate(rate).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
                .setAudioAttributes(AudioAttributes.Builder().setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).setUsage(AudioAttributes.USAGE_MEDIA).build())
                .setBufferSizeInBytes(requested)
                .setPerformanceMode(AudioTrack.PERFORMANCE_MODE_LOW_LATENCY)
                .build()
            out("rate=$rate minTrackBytes=$minTrack minRecordBytes=$minRecord requestedTrackBytes=$requested " +
                "trackBufferFrames=${track.bufferSizeInFrames} trackCapacityFrames=${track.bufferCapacityInFrames} " +
                "performanceMode=${track.performanceMode} (1=LOW_LATENCY) nativeOutputRate=${AudioTrack.getNativeOutputSampleRate(AudioManager.STREAM_MUSIC)}")
            out("rate=$rate theoreticalTrackMs=${"%.1f".format(track.bufferSizeInFrames * 1000.0 / rate)} recordBufferMs=${"%.1f".format(maxOf(block * 8, minRecord) / 2 * 1000.0 / rate)} blockMs=10.0")
            track.release()
        }
        out("VOICE_PERFORMANCE source available from API 29: ${Build.VERSION.SDK_INT >= 29} value=${MediaRecorder.AudioSource.VOICE_PERFORMANCE}")
        assertTrue(true)
    }

    @Test fun withoutAHeadsetTheMonitorRefusesAndLeavesNoRecordingOpen() {
        InstrumentationRegistry.getInstrumentation().uiAutomation
            .grantRuntimePermission(context.packageName, Manifest.permission.RECORD_AUDIO)
        val result = arrayOfNulls<String>(1)
        val done = CountDownLatch(1)
        lateinit var voice: OratoryVoice
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            voice = OratoryVoice(context) { status -> result[0] = status; done.countDown() }
            voice.gain = 2
            voice.start()
        }
        val answered = done.await(5, TimeUnit.SECONDS)
        Thread.sleep(300)
        val active = audio.activeRecordingConfigurations.size
        out("noHeadset status=${result[0]} answered=$answered activeRecordingsAfter=$active mode=${audio.mode}")
        InstrumentationRegistry.getInstrumentation().runOnMainSync { voice.close() }
        assertTrue(answered)
        assertEquals("headset", result[0])
        assertEquals(0, active)
    }
}
