package com.example.data.audio

import com.example.data.models.AppLanguage
import com.example.data.models.LocalizedText

/** Original weights and configuration, pinned to immutable author revisions. */
internal enum class PiperVoicePack(
    val language: AppLanguage,
    val model: String,
    val title: String,
    val speakerNames: List<LocalizedText>,
    private val upstream: String,
    val modelBytes: Long,
    val modelSha256: String,
    val configBytes: Long,
    val configSha256: String,
    val credit: String,
    val sourceUrl: String
) {
    SHARVARD(
        AppLanguage.ES, "es_ES-sharvard-medium", "Sharvard",
        listOf(
            LocalizedText("Masculina", "Male", "Masculina"),
            LocalizedText("Femenina", "Female", "Feminina")
        ),
        "rhasspy/piper-voices/resolve/670c4b326e8dfbdbbe6c14a9c5f56d4bb93dcd05/es/es_ES/sharvard/medium/es_ES-sharvard-medium.onnx",
        76_753_841, "234dc4cf0fdb53ccb76b9b2c4d7ef1330364762674c1b78c1b62d8608c528a54",
        6_160, "c3d92a576c2fb5ac5120c9feeb6dd09e6577a564e20c75b91981ee1ceb441a90",
        "Corpus Sharvard · CC BY 3.0. Base Hi-Fi TTS, locutora Cori Samuel · CC BY 4.0.",
        "https://huggingface.co/rhasspy/piper-voices/blob/670c4b326e8dfbdbbe6c14a9c5f56d4bb93dcd05/es/es_ES/sharvard/medium/MODEL_CARD"
    ),
    LJ_SPEECH(
        AppLanguage.EN, "en_US-ljspeech-medium", "LJ Speech",
        listOf(LocalizedText("Femenina", "Female", "Feminina")),
        "rhasspy/piper-voices/resolve/670c4b326e8dfbdbbe6c14a9c5f56d4bb93dcd05/en/en_US/ljspeech/medium/en_US-ljspeech-medium.onnx",
        63_531_379, "6f52a751e2349abe7a76735eb09dc1875298c77ea2342ffd2fef79ff81b87f22",
        4_972, "141d612cc0a95ed7efc1ca936b845c2364967f2e9217c5dbfcf69fc4d6c65860",
        "LJ Speech public-domain recordings · Piper model trained by Bryce Beattie.",
        "https://huggingface.co/rhasspy/piper-voices/blob/670c4b326e8dfbdbbe6c14a9c5f56d4bb93dcd05/en/en_US/ljspeech/medium/MODEL_CARD"
    ),
    MIRO(
        AppLanguage.PT, "pt_BR-miro-high", "Miro",
        listOf(LocalizedText("Masculina", "Male", "Masculina")),
        "Phoonnx/pipertts_pt-BR_miro/resolve/bb3c79a323d3538b528df60508343cfdf37f3def/miro_pt-BR.onnx",
        63_511_038, "93855939fec66c91342f6461b398a0975969824cdefb28378df6bfd92652c5a1",
        4_942, "2317602bd1cb6889d371cfd340a41170932887d392ddd665022618b51db954a3",
        "TigreGotico Lda · CC BY-NC-ND 4.0 · uso não comercial.",
        "https://huggingface.co/Phoonnx/pipertts_pt-BR_miro/blob/bb3c79a323d3538b528df60508343cfdf37f3def/README.md"
    );

    val downloadBytes get() = modelBytes + configBytes
    val modelUrl get() = "https://huggingface.co/$upstream"
    val configUrl get() = "$modelUrl.json"
    val verificationMarker get() = "verified-$modelSha256.$configSha256"
    val speakers get() = speakerNames.indices.map { PiperSpeaker(this, it) }

    companion object {
        fun forLanguage(language: AppLanguage) = entries.first { it.language == language }
    }
}

internal data class PiperSpeaker(val pack: PiperVoicePack, val id: Int) {
    val key get() = "piper:${pack.model}:$id"
    val label get() = "${pack.title} · ${pack.speakerNames[id].get(pack.language)}"
}

internal const val ANDROID_AUTOMATIC = "android:automatic"

/** Auto uses the installed pack for V. and a distinct voice for R. when possible. */
internal fun choosePiperSpeakers(
    pack: PiperVoicePack?,
    savedLeader: String?,
    savedResponse: String?,
    androidAvailable: Boolean
): Pair<PiperSpeaker?, PiperSpeaker?> {
    if (pack == null) return null to null
    val speakers = pack.speakers
    fun explicit(name: String?) = speakers.firstOrNull { it.key == name }
    fun canUseAndroid(name: String?) = androidAvailable && name != null && !name.startsWith("piper:")
    val leader = explicit(savedLeader) ?: speakers.first().takeUnless { canUseAndroid(savedLeader) }
    val response = explicit(savedResponse) ?: if (canUseAndroid(savedResponse)) null else {
        speakers.firstOrNull { it != leader } ?: speakers.firstOrNull { !androidAvailable }
    }
    return leader to response
}
