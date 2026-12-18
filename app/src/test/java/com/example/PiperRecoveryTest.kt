package com.example

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.ServiceConnection
import android.speech.tts.TextToSpeech
import androidx.test.core.app.ApplicationProvider
import com.example.data.audio.LiturgicalTtsManager
import com.example.data.audio.PiperTtsService
import com.example.data.audio.PiperVoicePack
import com.example.data.audio.writeSpeechWave
import com.example.data.models.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowTextToSpeech
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PiperRecoveryTest {
    @Test fun workerDisconnectFallsBackToAndroidAndUnbinds() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val component = ComponentName(app, PiperTtsService::class.java)
        val service = app.packageManager.getServiceInfo(component, 0)
        assertFalse(service.exported)
        assertEquals(app.packageName + ":piper", service.processName)

        var bindings = 0
        var unbound = 0
        val context = object : ContextWrapper(app) {
            override fun getApplicationContext(): Context = this

            override fun bindService(intent: Intent, connection: ServiceConnection, flags: Int): Boolean {
                assertEquals(component, intent.component)
                bindings++
                connection.onServiceDisconnected(component)
                return true
            }

            override fun unbindService(connection: ServiceConnection) { unbound++ }
        }
        ShadowTextToSpeech.addLanguageAvailability(Locale.forLanguageTag("es-ES"))
        val narrator = LiturgicalTtsManager(context)
        // Generated audio with its disk work inline (F1C), so the fallback is still seen at once.
        narrator.useInlineAudio(File(app.cacheDir, "recovery-audio"))
        val pack = PiperVoicePack.SHARVARD
        val install = narrator.piperVoices.directory(pack)
        try {
            install.mkdirs()
            RandomAccessFile(File(install, "model.onnx"), "rw").use { it.setLength(pack.modelBytes + 1) }
            RandomAccessFile(File(install, "model.json"), "rw").use { it.setLength(pack.configBytes) }
            File(install, "tokens.txt").writeText("fixture")
            File(install, pack.verificationMarker).createNewFile()
            narrator.setLanguage(AppLanguage.ES)
            narrator.onInit(TextToSpeech.SUCCESS)

            narrator.preview(false, pack.speakers.first().key, "Dios te salve, María.")

            assertEquals(1, bindings)
            assertEquals(1, unbound)
            assertEquals("Dios te salve, María.", shadowOf(ShadowTextToSpeech.getLastTextToSpeechInstance()).lastSpokenText)
        } finally {
            narrator.release()
            install.deleteRecursively()
        }
    }

    @Test fun writesMonoPcm16AcrossBufferBoundaries() {
        val count = 4097
        val samples = FloatArray(count) { if (it % 2 == 0) 2f else -2f }
        val out = ByteArrayOutputStream()
        writeSpeechWave(out, samples, 22_050)
        val wav = out.toByteArray()
        val header = ByteBuffer.wrap(wav).order(ByteOrder.LITTLE_ENDIAN)
        assertEquals("RIFF", String(wav, 0, 4, Charsets.US_ASCII))
        assertEquals("WAVEfmt ", String(wav, 8, 8, Charsets.US_ASCII))
        assertEquals(44 + count * 2, wav.size)
        assertEquals(wav.size - 8, header.getInt(4))
        assertEquals(1.toShort(), header.getShort(22))
        assertEquals(22_050, header.getInt(24))
        assertEquals(16.toShort(), header.getShort(34))
        assertEquals(count * 2, header.getInt(40))
        assertEquals(32_767.toShort(), header.getShort(44))
        assertEquals((-32_767).toShort(), header.getShort(46))
        assertTrue(header.getShort(wav.size - 2) > 0)
    }
}
