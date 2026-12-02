package com.example.data.audio

import org.json.JSONObject
import java.io.File
import java.io.OutputStream

/** Adapts the downloaded Piper configuration to Sherpa on this device. */
internal class PiperModelDefinition private constructor(
    val voice: String,
    val noiseScale: Float,
    val noiseScaleW: Float,
    val lengthScale: Float,
    private val metadata: Map<String, String>,
    private val tokenIds: Map<String, Int>
) {
    // Sherpa maps one Unicode codepoint per token. Preserve Piper's vowel
    // clusters as distinct tokens using unused private-use codepoints.
    private val aliases = tokenIds.keys
        .filter { it.codePointCount(0, it.length) > 1 }
        .sortedWith(compareByDescending<String> { it.length }.thenBy { it })
        .mapIndexed { index, token ->
            val alias = (0xe000 + index).toChar().toString()
            check(alias !in tokenIds && index < 0x1900)
            token to alias
        }

    fun phonemeCodepoints(sentence: IntArray): IntArray {
        if (aliases.isEmpty()) return sentence
        var phonemes = String(sentence, 0, sentence.size)
        for ((cluster, alias) in aliases) phonemes = phonemes.replace(cluster, alias)
        return phonemes.codePoints().toArray()
    }

    fun prepareSherpaFiles(weights: File, tokens: File) {
        val symbols = aliases.toMap()
        tokens.bufferedWriter().use { output ->
            tokenIds.forEach { (token, id) -> output.appendLine("${symbols[token] ?: token} $id") }
        }
        // ModelProto metadata_props is repeated field 14. Append Sherpa's
        // StringStringEntryProto values without changing ONNX graph weights.
        weights.appendBytes(buildMetadata(metadata))
    }

    companion object {
        fun read(pack: PiperVoicePack, config: File): PiperModelDefinition {
            val root = JSONObject(config.readText())
            val sampleRate = root.getJSONObject("audio").getInt("sample_rate")
            val voice = root.optString("lang_code").ifBlank { root.getJSONObject("espeak").getString("voice") }
            val speakers = root.getInt("num_speakers")
            check(speakers == pack.speakerNames.size)
            val ids = root.getJSONObject("phoneme_id_map")
            val tokenIds = ids.keys().asSequence()
                .filter { '\n' !in it && '\r' !in it }
                .associateWith { ids.getJSONArray(it).getInt(0) }
            val inference = root.getJSONObject("inference")
            val metadata = mapOf(
                "model_type" to "vits",
                "comment" to "piper",
                "language" to pack.language.code,
                "voice" to voice,
                "version" to "1",
                "n_speakers" to speakers.toString(),
                "sample_rate" to sampleRate.toString()
            )
            return PiperModelDefinition(
                voice, inference.getDouble("noise_scale").toFloat(), inference.getDouble("noise_w").toFloat(),
                inference.getDouble("length_scale").toFloat(), metadata, tokenIds
            )
        }

        private fun buildMetadata(values: Map<String, String>): ByteArray =
            java.io.ByteArrayOutputStream().apply {
                values.forEach { (key, value) ->
                    val entry = java.io.ByteArrayOutputStream().apply {
                        writeField(1, key.toByteArray())
                        writeField(2, value.toByteArray())
                    }
                    writeField(14, entry.toByteArray())
                }
            }.toByteArray()

        private fun OutputStream.writeField(field: Int, data: ByteArray) {
            // All metadata is fixed, short catalog/configuration text.
            require(data.size < 128)
            write(field shl 3 or 2)
            write(data.size)
            write(data)
        }
    }
}
