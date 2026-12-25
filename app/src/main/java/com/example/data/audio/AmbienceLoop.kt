package com.example.data.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.os.Process
import java.util.concurrent.Callable
import java.util.concurrent.FutureTask
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

/**
 * Where each loop sits in its file, in seconds; the same table as `oratory/audio.js`. The loop runs from [offset]
 * for [period], and its last [fade] is blended with what comes before [offset]. A null [period] is a file already
 * prepared as a whole loop.
 */
class AmbienceTrack private constructor(
    val file: String, val gain: Float, val period: Double? = null, val offset: Double = 0.0,
    val fade: Double = 0.0, val equalPower: Boolean = false
) {
    /** Loudness for a volume of 0 to 100. */
    fun level(volume: Int): Float = gain * (volume / 100f).pow(1.5f)

    companion object {
        val ALL: Map<String, AmbienceTrack> = mapOf(
            "candle" to AmbienceTrack("candle.mp3", 4f, 44.0, 1.06, 1.0, true),
            "embers" to AmbienceTrack("sound/embers.mp3", 2f, 24.0, 2.0, .04),
            "vidi" to AmbienceTrack("sound/vidi.ogg", 1.45f),
            "sicut" to AmbienceTrack("sound/sicut.ogg", 1.45f),
            "organ" to AmbienceTrack("sound/organ.mp3", 2f, 64.0, 2.0, .04),
            "drone" to AmbienceTrack("sound/drone.mp3", 2f, 48.0, 2.0, .04),
            "psalm" to AmbienceTrack("sound/psalm.mp3", 2f, 36.98, 2.0, .04)
        )
    }
}

/** Cuts one pass over a file into its loop. Feed it the file's samples in order; it keeps only the blend in memory. */
internal class LoopSeam(track: AmbienceTrack, rate: Int, private val channels: Int) {
    private val from = (track.offset * rate).toLong()
    private val length = track.period?.let { (it * rate).toLong() } ?: Long.MAX_VALUE
    private val blend = if (track.period == null) 0 else (track.fade * rate).toInt().coerceAtLeast(2)
    private val equalPower = track.equalPower
    private val before = ShortArray(blend * channels)
    private var at = 0L
    val finished get() = length != Long.MAX_VALUE && at >= from + length
    /** Frames left in this pass, or a very large number when the file itself is the loop. */
    val left get() = if (length == Long.MAX_VALUE) Long.MAX_VALUE else from + length - at

    /** Rewrites [samples] in place and returns how many of its values belong to the loop. */
    fun take(samples: ShortArray, count: Int): Int {
        var out = 0
        for (frame in 0 until count / channels) {
            val position = at++ - from
            if (position < 0) {
                val i = (position + blend).toInt()
                if (i >= 0) for (c in 0 until channels) before[i * channels + c] = samples[frame * channels + c]
                continue
            }
            if (position >= length) break
            val i = (position - (length - blend)).toInt()
            val mixing = blend > 0 && position >= length - blend
            val w = if (mixing) i / (blend - 1.0) else 0.0
            val a = if (!mixing) 1.0 else if (equalPower) cos(w * PI / 2) else 1 - w
            val b = if (!mixing) 0.0 else if (equalPower) sin(w * PI / 2) else w
            for (c in 0 until channels) {
                val value = samples[frame * channels + c]
                samples[out++] = if (!mixing) value else
                    (value * a + before[i * channels + c] * b).toInt().coerceIn(-32768, 32767).toShort()
            }
        }
        return out
    }
}

/** Plays one [track] over and over, decoding as it goes, so a long chant needs no more memory than a short one. */
internal class AmbienceLoop(
    private val context: Context, val track: AmbienceTrack, private val attributes: AudioAttributes,
    @Volatile var level: Float, private val onFailure: (AmbienceLoop) -> Unit
) {
    @Volatile private var ending = false
    private val thread = Thread({ play() }, "oratory-ambience").apply { isDaemon = true }

    fun start() = thread.start()

    /** Fades out in half a second and frees everything. */
    fun finish() { ending = true }

    private inner class Pass {
        val extractor = MediaExtractor()
        val codec: MediaCodec
        init {
            try {
                context.assets.openFd("oratory/${track.file}").use { extractor.setDataSource(it.fileDescriptor, it.startOffset, it.length) }
                val index = (0 until extractor.trackCount).first {
                    extractor.getTrackFormat(it).getString(MediaFormat.KEY_MIME)!!.startsWith("audio/")
                }
                extractor.selectTrack(index)
                val format = extractor.getTrackFormat(index)
                codec = MediaCodec.createDecoderByType(format.getString(MediaFormat.KEY_MIME)!!)
                try { codec.configure(format, null, null, 0); codec.start() } catch (e: Exception) { codec.release(); throw e }
            } catch (e: Exception) { extractor.release(); throw e }
        }
        fun close() { runCatching { codec.stop() }; codec.release(); extractor.release() }
    }

    private fun play() {
        Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO)
        var pass: Pass? = null
        var next: FutureTask<Pass>? = null
        var output: AudioTrack? = null
        try {
            pass = Pass()
            var gain = 0f
            val info = MediaCodec.BufferInfo()
            var samples = ShortArray(0)
            while (true) {
                var fed = false
                var rate = 0
                var channels = 0
                var seam: LoopSeam? = null
                val codec = pass!!.codec
                var over = false
                while (!over) {
                    if (!fed) {
                        val i = codec.dequeueInputBuffer(5_000)
                        if (i >= 0) {
                            val size = pass.extractor.readSampleData(codec.getInputBuffer(i)!!, 0)
                            if (size < 0) { fed = true; codec.queueInputBuffer(i, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM) }
                            else { codec.queueInputBuffer(i, 0, size, pass.extractor.sampleTime, 0); pass.extractor.advance() }
                        }
                    }
                    val o = codec.dequeueOutputBuffer(info, 5_000)
                    if (o < 0) { if (ending && gain == 0f) return; continue }
                    if (info.size > 0) {
                        if (seam == null) {
                            val format = codec.outputFormat
                            rate = format.getInteger(MediaFormat.KEY_SAMPLE_RATE)
                            channels = format.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
                            seam = LoopSeam(track, rate, channels)
                            if (output == null) output = open(rate, channels)
                        }
                        val count = info.size / 2
                        if (samples.size < count) samples = ShortArray(count)
                        codec.getOutputBuffer(o)!!.apply { position(info.offset); limit(info.offset + info.size) }
                            .order(java.nio.ByteOrder.nativeOrder()).asShortBuffer().get(samples, 0, count)
                        val kept = seam.take(samples, count)
                        // A full sweep takes half a second, whether it is a start, a volume change or the end.
                        val target = if (ending) 0f else level
                        val step = track.gain / (rate * 0.5f)
                        for (f in 0 until kept / channels) {
                            gain = if (gain < target) minOf(target, gain + step) else maxOf(target, gain - step)
                            for (c in 0 until channels) {
                                val i = f * channels + c
                                samples[i] = (samples[i] * gain).toInt().coerceIn(-32768, 32767).toShort()
                            }
                        }
                        var done = 0
                        while (done < kept) {
                            val wrote = output!!.write(samples, done, kept - done)
                            check(wrote >= 0) { "AudioTrack $wrote" }
                            done += wrote
                        }
                        if (ending && gain == 0f) return
                    }
                    over = info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0 || seam?.finished == true
                    codec.releaseOutputBuffer(o, false)
                    // The next pass is opened aside while this one still sounds, so the seam has no gap.
                    val nearEnd = seam != null && if (seam.left == Long.MAX_VALUE) fed else seam.left < rate * 2L
                    if (next == null && nearEnd) next = FutureTask(Callable { Pass() }).also { Thread(it, "oratory-ambience-next").start() }
                }
                check(seam != null) { "no sound in ${track.file}" }
                pass.close(); pass = null
                pass = (next ?: FutureTask(Callable { Pass() }).also { it.run() }).get()
                next = null
            }
        } catch (_: InterruptedException) {
        } catch (e: Exception) {
            if (!ending) onFailure(this)
        } finally {
            runCatching { pass?.close() }
            next?.let { task -> runCatching { task.get().close() } }
            output?.let {
                // The end of the fade is still in the buffer.
                if (ending) runCatching { it.stop(); Thread.sleep(BUFFER_MS) }
                it.release()
            }
        }
    }

    private fun open(rate: Int, channels: Int): AudioTrack {
        val mask = if (channels == 1) AudioFormat.CHANNEL_OUT_MONO else AudioFormat.CHANNEL_OUT_STEREO
        val bytes = maxOf((rate * channels * 2 * BUFFER_MS / 1000).toInt(), AudioTrack.getMinBufferSize(rate, mask, AudioFormat.ENCODING_PCM_16BIT))
        return AudioTrack.Builder().setAudioAttributes(attributes)
            .setAudioFormat(AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT).setSampleRate(rate).setChannelMask(mask).build())
            .setBufferSizeInBytes(bytes).build().also { it.play() }
    }

    private companion object { const val BUFFER_MS = 300L }
}
