package com.example.data.audio

import android.content.Context
import com.example.data.diagnostics.NarrationTrace
import com.k2fsa.sherpa.onnx.GenerationConfig
import com.k2fsa.sherpa.onnx.OfflineTts
import com.k2fsa.sherpa.onnx.OfflineTtsConfig
import com.k2fsa.sherpa.onnx.OfflineTtsModelConfig
import com.k2fsa.sherpa.onnx.OfflineTtsSupertonicModelConfig
import com.k2fsa.sherpa.onnx.OfflineTtsVitsModelConfig
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File
import java.io.OutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

/** Only called in the speech process. Keep one model warm across service bindings. */
internal object PiperNativeSynthesis {
    private val lock = Mutex()
    private data class Engine(val pack: PiperVoicePack, val tts: OfflineTts, val definition: PiperModelDefinition?)
    private var engine: Engine? = null

    suspend fun writeSpeech(context: Context, speaker: PiperSpeaker, text: String, speed: Float, wav: OutputStream) {
        lock.withLock {
            val files = PiperVoiceStore.directory(context, speaker.pack)
            check(PiperVoiceStore.isInstalled(speaker.pack, files))
            val model = engineFor(speaker.pack, files)
            val config = GenerationConfig(sid = speaker.id, speed = speed, silenceScale = PiperSynthesisProfile.SILENCE_SCALE)
            val input = if (speaker.pack.supertonic) {
                config.numSteps = Supertonic.STEPS
                config.extra = mapOf("lang" to speaker.pack.language.code)
                text
            } else {
                val definition = checkNotNull(model.definition)
                config.phonemeCodepoints = NarrationTrace.span(NarrationTrace.Span.PHONEMES) {
                    PiperPhonemes.convert(context, definition.voice, text)
                }.map(definition::phonemeCodepoints).toTypedArray()
                ""
            }
            // Sherpa 2.0.3's JNI callback looks for a specialized invoke(FloatArray)
            // method that is absent from Kotlin's invokedynamic lambdas on Android.
            val audio = NarrationTrace.span(NarrationTrace.Span.INFERENCE) { model.tts.generateWithConfig(input, config) }
            currentCoroutineContext().ensureActive()
            NarrationTrace.span(NarrationTrace.Span.WAV) { writeSpeechWave(wav, audio.samples, audio.sampleRate) }
        }
    }

    /** Loads [pack]'s model if another one (or none) is loaded; the same single-model rule. */
    suspend fun prepare(context: Context, pack: PiperVoicePack) {
        lock.withLock {
            if (engine?.pack?.storageName == pack.storageName) return
            val files = PiperVoiceStore.directory(context, pack)
            check(PiperVoiceStore.isInstalled(pack, files))
            engineFor(pack, files)
        }
    }

    private fun engineFor(pack: PiperVoicePack, files: File): Engine {
        engine?.let { current ->
            if (current.pack.storageName == pack.storageName) { NarrationTrace.count(NarrationTrace.Count.MODEL_REUSED); return current }
            engine = null
            NarrationTrace.count(NarrationTrace.Count.MODEL_RELEASED)
            current.tts.release()
        }
        val definition = if (pack.supertonic) null else PiperModelDefinition.read(pack, File(files, "model.json"))
        fun path(name: String) = File(files, name).path
        val model = OfflineTtsModelConfig(numThreads = 2)
        if (definition == null) {
            model.supertonic = OfflineTtsSupertonicModelConfig(
                durationPredictor = path("duration_predictor.int8.onnx"),
                textEncoder = path("text_encoder.int8.onnx"),
                vectorEstimator = path("vector_estimator.int8.onnx"),
                vocoder = path("vocoder.int8.onnx"),
                ttsJson = path("tts.json"),
                unicodeIndexer = path("unicode_indexer.bin"),
                voiceStyle = path("voice.bin")
            )
        } else {
            model.vits = OfflineTtsVitsModelConfig(
                model = path("model.onnx"), tokens = path("tokens.txt"),
                noiseScale = definition.noiseScale, noiseScaleW = definition.noiseScaleW,
                lengthScale = definition.lengthScale
            )
        }
        val tts = NarrationTrace.span(NarrationTrace.Span.MODEL_LOAD) {
            OfflineTts(config = OfflineTtsConfig(model = model))
        }
        if (tts.numSpeakers() != pack.genders.size) {
            tts.release()
            error("Unexpected Piper speaker count")
        }
        return Engine(pack, tts, definition).also { engine = it }
    }
}

/** A mono, little-endian PCM16 WAV written directly to the descriptor from the UI. */
internal fun writeSpeechWave(output: OutputStream, samples: FloatArray, sampleRate: Int) {
    check(samples.isNotEmpty() && sampleRate in 8_000..96_000)
    val dataBytes = samples.size * Short.SIZE_BYTES
    val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN)
    header.put("RIFF".toByteArray()).putInt(36 + dataBytes).put("WAVEfmt ".toByteArray())
    header.putInt(16).putShort(1).putShort(1).putInt(sampleRate).putInt(sampleRate * 2)
    header.putShort(2).putShort(16).put("data".toByteArray()).putInt(dataBytes)
    output.write(header.array())

    val pcm = ByteBuffer.allocate(8192).order(ByteOrder.LITTLE_ENDIAN)
    samples.forEach { sample ->
        pcm.putShort((sample.coerceIn(-1f, 1f) * 32767).toInt().toShort())
        if (!pcm.hasRemaining()) {
            output.write(pcm.array())
            pcm.clear()
        }
    }
    output.write(pcm.array(), 0, pcm.position())
}
