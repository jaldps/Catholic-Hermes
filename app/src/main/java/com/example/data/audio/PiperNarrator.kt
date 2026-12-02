package com.example.data.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import com.k2fsa.sherpa.onnx.GenerationConfig
import com.k2fsa.sherpa.onnx.OfflineTts
import com.k2fsa.sherpa.onnx.OfflineTtsConfig
import com.k2fsa.sherpa.onnx.OfflineTtsModelConfig
import com.k2fsa.sherpa.onnx.OfflineTtsVitsModelConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.isActive
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** Keeps just one native model in memory and never frees it during inference. */
internal object PiperNarrator {
    private val lock = Mutex()
    private var loadedPack: PiperVoicePack? = null
    private data class VoiceEngine(val tts: OfflineTts, val definition: PiperModelDefinition)
    private var engine: VoiceEngine? = null

    suspend fun synthesize(context: Context, speaker: PiperSpeaker, text: String, speed: Float, wav: File) {
        withContext(Dispatchers.Default) {
            lock.withLock {
                val store = PiperVoiceStore.get(context)
                check(store.isInstalled(speaker.pack))
                val model = engineFor(store, speaker.pack)
                val ipa = PiperPhonemes.convert(context, model.definition.voice, text)
                    .map(model.definition::phonemeCodepoints).toTypedArray()
                val coroutine = currentCoroutineContext()
                val config = GenerationConfig(sid = speaker.id, speed = speed, silenceScale = 0.65f, phonemeCodepoints = ipa)
                val audio = model.tts.generateWithConfigAndCallback("", config) {
                    if (coroutine.isActive) 1 else 0
                }
                coroutine.ensureActive()
                check(audio.samples.isNotEmpty() && audio.save(wav.path))
            }
        }
    }

    suspend fun remove(pack: PiperVoicePack, deleteFiles: () -> Unit) = lock.withLock {
        if (pack == loadedPack) unload()
        deleteFiles()
    }

    private fun engineFor(store: PiperVoiceStore, pack: PiperVoicePack): VoiceEngine {
        if (pack != loadedPack) {
            unload()
            val files = store.directory(pack)
            val definition = PiperModelDefinition.read(pack, File(files, "model.json"))
            val model = OfflineTts(
                config = OfflineTtsConfig(
                    model = OfflineTtsModelConfig(
                        vits = OfflineTtsVitsModelConfig(
                            model = File(files, "model.onnx").path,
                            tokens = File(files, "tokens.txt").path,
                            noiseScale = definition.noiseScale,
                            noiseScaleW = definition.noiseScaleW,
                            lengthScale = definition.lengthScale
                        ),
                        numThreads = 2
                    ),
                    silenceScale = 0.65f
                )
            )
            if (model.numSpeakers() != pack.speakerNames.size) {
                model.release()
                error("Unexpected Piper speaker count")
            }
            engine = VoiceEngine(model, definition)
            loadedPack = pack
        }
        return checkNotNull(engine)
    }

    private fun unload() {
        engine?.tts?.release()
        engine = null
        loadedPack = null
    }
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
