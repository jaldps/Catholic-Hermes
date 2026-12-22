package com.example.data.audio

/** One immutable multilingual download. Speaker IDs follow voice.bin, F1–F5 then M1–M5. */
internal object Supertonic {
    const val REVISION = "cca5a0e6c96e1d2c720986bf7e75fcc81dee3ae4"
    const val BASE = "csukuangfj2/sherpa-onnx-supertonic-3-tts-int8-2026-05-11/resolve/$REVISION"
    const val SOURCE = "https://huggingface.co/Supertone/supertonic-3/tree/3cadd1ee6394adea1bd021217a0e650ede09a323"
    const val STEPS = 5
    data class Part(val name: String, val bytes: Long, val sha: String)
    val parts = listOf(
        Part("duration_predictor.int8.onnx", 3_700_147, "c3eb91414d5ff8a7a239b7fe9e34e7e2bf8a8140d8375ffb14718b1c639325db"),
        Part("text_encoder.int8.onnx", 36_416_150, "c7befd5ea8c3119769e8a6c1486c4edc6a3bc8365c67621c881bbb774b9902ff"),
        Part("tts.json", 8_253, "42078d3aef1cd43ab43021f3c54f47d2d75ceb4e75f627f118890128b06a0d09"),
        Part("unicode_indexer.bin", 262_144, "8402ca48e5189a8950138580b0fff64db6f072f24ac07cd54ba8b2fbb9883b30"),
        Part("vector_estimator.int8.onnx", 78_400_833, "20cd86fa5c6effedfda0e7cffe5b0569ca401c440a0c3a1d72bf39286c0db3fd"),
        Part("vocoder.int8.onnx", 25_991_073, "e923d60f53f95eb1ce235f1dc33ec56d9c057823c96fa6f8acf98f32b0da6152"),
        Part("voice.bin", 517_168, "67d5209b0ee8ce6c74105ffbe12fe6a7628aea3b4ba2fcb308a4a67938a93ce8"),
    )
    val config = parts.single { it.name == "tts.json" }
    val bytes = parts.sumOf { it.bytes }
    val digest = PiperSynthesisProfile.sha256(parts.joinToString("|") { it.sha }.toByteArray())
}
