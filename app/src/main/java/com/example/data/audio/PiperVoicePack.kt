package com.example.data.audio

import com.example.data.models.AppLanguage
import com.example.data.models.LocalizedText

/** Original weights and configuration, pinned to immutable author revisions. */
internal enum class PiperVoicePack(
    val language: AppLanguage,
    val model: String,
    val title: String,
    val accent: LocalizedText,
    val genders: List<PiperVoiceGender>,
    private val upstream: String,
    val modelBytes: Long,
    val modelSha256: String,
    val configBytes: Long,
    val configSha256: String,
    val credit: String,
    val sourceUrl: String,
    val supertonic: Boolean = false
) {
    SHARVARD(
        AppLanguage.ES, "es_ES-sharvard-medium", "Sharvard",
        LocalizedText("España", "Spain", "Espanha"), listOf(PiperVoiceGender.MALE, PiperVoiceGender.FEMALE),
        "rhasspy/piper-voices/resolve/670c4b326e8dfbdbbe6c14a9c5f56d4bb93dcd05/es/es_ES/sharvard/medium/es_ES-sharvard-medium.onnx",
        76_753_841, "234dc4cf0fdb53ccb76b9b2c4d7ef1330364762674c1b78c1b62d8608c528a54",
        6_160, "c3d92a576c2fb5ac5120c9feeb6dd09e6577a564e20c75b91981ee1ceb441a90",
        "Sharvard · CC BY 3.0  /  Hi-Fi TTS · CC BY 4.0",
        "https://huggingface.co/rhasspy/piper-voices/blob/670c4b326e8dfbdbbe6c14a9c5f56d4bb93dcd05/es/es_ES/sharvard/medium/MODEL_CARD"
    ),
    LJ_SPEECH(
        AppLanguage.EN, "en_US-ljspeech-medium", "LJ Speech",
        LocalizedText("EE. UU.", "United States", "Estados Unidos"), listOf(PiperVoiceGender.FEMALE),
        "rhasspy/piper-voices/resolve/670c4b326e8dfbdbbe6c14a9c5f56d4bb93dcd05/en/en_US/ljspeech/medium/en_US-ljspeech-medium.onnx",
        63_531_379, "6f52a751e2349abe7a76735eb09dc1875298c77ea2342ffd2fef79ff81b87f22",
        4_972, "141d612cc0a95ed7efc1ca936b845c2364967f2e9217c5dbfcf69fc4d6c65860",
        "LJ Speech · Bryce Beattie",
        "https://huggingface.co/rhasspy/piper-voices/blob/670c4b326e8dfbdbbe6c14a9c5f56d4bb93dcd05/en/en_US/ljspeech/medium/MODEL_CARD"
    ),
    MIRO(
        AppLanguage.PT, "pt_BR-miro-high", "Miro",
        LocalizedText("Brasil", "Brazil", "Brasil"), listOf(PiperVoiceGender.MALE),
        "Phoonnx/pipertts_pt-BR_miro/resolve/bb3c79a323d3538b528df60508343cfdf37f3def/miro_pt-BR.onnx",
        63_511_038, "93855939fec66c91342f6461b398a0975969824cdefb28378df6bfd92652c5a1",
        4_942, "2317602bd1cb6889d371cfd340a41170932887d392ddd665022618b51db954a3",
        "TigreGotico Lda · CC BY-NC-ND 4.0",
        "https://huggingface.co/Phoonnx/pipertts_pt-BR_miro/blob/bb3c79a323d3538b528df60508343cfdf37f3def/README.md"
    ),
    ALD(
        AppLanguage.ES, "es_MX-ald-medium", "Ald",
        LocalizedText("México", "Mexico", "México"), listOf(PiperVoiceGender.MALE),
        "rhasspy/piper-voices/resolve/670c4b326e8dfbdbbe6c14a9c5f56d4bb93dcd05/es/es_MX/ald/medium/es_MX-ald-medium.onnx",
        63_221_984, "6ca4b9bc22b3fa19792c212822186fa0f34cb73c1bdced6be83e4038aa946e10",
        6_173, "94bd0137c7736b2b13ec5c04943e4a0a121b2793ad4bf20c64d625365839edc9",
        "rmcpantoja · Unlicense  /  rdh · CC0",
        "https://huggingface.co/rhasspy/piper-voices/blob/670c4b326e8dfbdbbe6c14a9c5f56d4bb93dcd05/es/es_MX/ald/medium/MODEL_CARD"
    ),
    LAURA(
        AppLanguage.ES, "es_MX-laura-high", "Laura",
        LocalizedText("México", "Mexico", "México"), listOf(PiperVoiceGender.FEMALE),
        "HirCoir/Piper-TTS-Laura/resolve/e0c134a42e8c945cf7bfa2044cf97f8ae2ca92ae/es_MX-laura-high.onnx",
        63_122_309, "c1415da8e5409734e9be7623d34914461674eb1efc83873d5e6332cb61ed1068",
        7_095, "36ae0277a0684f0cb0c4be4acc55904f5fa4ff28fd461453fe1d2f9a5655466f",
        "HirCoir · CC BY-NC 4.0",
        "https://huggingface.co/HirCoir/Piper-TTS-Laura/blob/e0c134a42e8c945cf7bfa2044cf97f8ae2ca92ae/README.md"
    ),
    CORI(
        AppLanguage.EN, "en_GB-cori-high", "Cori",
        LocalizedText("Reino Unido", "United Kingdom", "Reino Unido"), listOf(PiperVoiceGender.FEMALE),
        "rhasspy/piper-voices/resolve/670c4b326e8dfbdbbe6c14a9c5f56d4bb93dcd05/en/en_GB/cori/high/en_GB-cori-high.onnx",
        114_219_352, "470b4dd634c98f8a4850d7626ffc3dfc90774628eeef6605a6dd8f88f30a5903",
        4_963, "9e7fb5b5671612c22f3c81cbe46c1ae87b031a4632bcb509e499dad6f1e2adec",
        "Bryce Beattie · LibriVox",
        "https://huggingface.co/rhasspy/piper-voices/blob/670c4b326e8dfbdbbe6c14a9c5f56d4bb93dcd05/en/en_GB/cori/high/MODEL_CARD"
    ),
    NORMAN(
        AppLanguage.EN, "en_US-norman-medium", "Norman",
        LocalizedText("EE. UU.", "United States", "Estados Unidos"), listOf(PiperVoiceGender.MALE),
        "rhasspy/piper-voices/resolve/670c4b326e8dfbdbbe6c14a9c5f56d4bb93dcd05/en/en_US/norman/medium/en_US-norman-medium.onnx",
        63_531_379, "b9739443232a80a59c7d18810dd856899bf16a7964725f5ab81ea49b1351cb71",
        4_968, "6c2db7f558a4a8deb9fe822583c1c5105f6c4e834dd0f9de8ad17a888ee9fe1d",
        "Bryce Beattie · LibriVox",
        "https://huggingface.co/rhasspy/piper-voices/blob/670c4b326e8dfbdbbe6c14a9c5f56d4bb93dcd05/en/en_US/norman/medium/MODEL_CARD"
    ),
    JOHN(
        AppLanguage.EN, "en_US-john-medium", "John",
        LocalizedText("EE. UU.", "United States", "Estados Unidos"), listOf(PiperVoiceGender.MALE),
        "rhasspy/piper-voices/resolve/670c4b326e8dfbdbbe6c14a9c5f56d4bb93dcd05/en/en_US/john/medium/en_US-john-medium.onnx",
        63_531_379, "789c6c875726e627ddee93d51d8727859abe9c091c3d141591f4b83c2072e988",
        4_965, "af60f177b6b550f3d7a302720c0fb89e7f94a82b5dca464775ef63b1c69ba09a",
        "Bryce Beattie · LibriVox",
        "https://huggingface.co/rhasspy/piper-voices/blob/670c4b326e8dfbdbbe6c14a9c5f56d4bb93dcd05/en/en_US/john/medium/MODEL_CARD"
    ),
    CADU(
        AppLanguage.PT, "pt_BR-cadu-medium", "Cadu",
        LocalizedText("Brasil", "Brazil", "Brasil"), listOf(PiperVoiceGender.MALE),
        "rhasspy/piper-voices/resolve/670c4b326e8dfbdbbe6c14a9c5f56d4bb93dcd05/pt/pt_BR/cadu/medium/pt_BR-cadu-medium.onnx",
        63_221_984, "d5a662e3f606d5a49dd29ba9ce90c304ae45dd9543f8b0c773bcb0de282499de",
        6_256, "28c27ae86debf5e304176c5be533bbb3a483e456f42272eeb7dbfede48dae741",
        "OHF-Voice / rdh · CC0",
        "https://huggingface.co/rhasspy/piper-voices/blob/670c4b326e8dfbdbbe6c14a9c5f56d4bb93dcd05/pt/pt_BR/cadu/medium/MODEL_CARD"
    ),
    DII(
        AppLanguage.PT, "pt_BR-dii", "Dii",
        LocalizedText("Brasil", "Brazil", "Brasil"), listOf(PiperVoiceGender.FEMALE),
        "Phoonnx/pipertts_pt-BR_dii/resolve/9f1313d683527c93db8541f2f54d40c6ff5ad309/dii_pt-BR.onnx",
        63_511_038, "fb15a447ba7482b922e1d2fefea71c1031f760e72be24cce7794e26fe11d086b",
        4_942, "2317602bd1cb6889d371cfd340a41170932887d392ddd665022618b51db954a3",
        "TigreGotico Lda · CC BY-NC-ND 4.0",
        "https://huggingface.co/Phoonnx/pipertts_pt-BR_dii/blob/9f1313d683527c93db8541f2f54d40c6ff5ad309/README.md"
    ),
    TUGAO(
        AppLanguage.PT, "pt_PT-tugão-medium", "Tugão",
        LocalizedText("Portugal", "Portugal", "Portugal"), listOf(PiperVoiceGender.FEMALE),
        "rhasspy/piper-voices/resolve/670c4b326e8dfbdbbe6c14a9c5f56d4bb93dcd05/pt/pt_PT/tug%C3%A3o/medium/pt_PT-tug%C3%A3o-medium.onnx",
        63_221_984, "f90d87efaa88ba0d24018f7e74a0ea3feeddeb407bf46332322a3824e9451219",
        6_280, "511b014b3baeeb7dabc0c96b35ebdc1a039e9436f6912ec94cd85e6a7a6a533e",
        "OHF-Voice · CC0  /  Hi-Fi TTS · CC BY 4.0",
        "https://huggingface.co/rhasspy/piper-voices/blob/670c4b326e8dfbdbbe6c14a9c5f56d4bb93dcd05/pt/pt_PT/tug%C3%A3o/medium/MODEL_CARD"
    ),
    SUPERTONIC_ES(AppLanguage.ES),
    SUPERTONIC_EN(AppLanguage.EN),
    SUPERTONIC_PT(AppLanguage.PT);

    private constructor(language: AppLanguage) : this(
        language, "${language.code}-supertonic-3", "Supertonic 3",
        LocalizedText("Multilingüe", "Multilingual", "Multilíngue"),
        List(10) { if (it < 5) PiperVoiceGender.FEMALE else PiperVoiceGender.MALE },
        Supertonic.BASE, Supertonic.bytes - Supertonic.config.bytes, Supertonic.digest,
        Supertonic.config.bytes, Supertonic.config.sha,
        "Supertone · INT8 · OpenRAIL-M", Supertonic.SOURCE, true
    )

    val storageName get() = if (supertonic) "supertonic-3" else model
    val sharedPacks get() = if (supertonic) entries.filter { it.supertonic } else listOf(this)
    val downloadBytes get() = modelBytes + configBytes
    val modelUrl get() = "https://huggingface.co/$upstream"
    val configUrl get() = "$modelUrl.json"
    val verificationMarker get() = "verified-$modelSha256.$configSha256"
    val speakers get() = genders.indices.map { PiperSpeaker(this, it) }

    companion object {
        fun forLanguage(language: AppLanguage) = entries.filter { it.language == language }
    }
}

internal enum class PiperVoiceGender(val label: LocalizedText) {
    MALE(LocalizedText("Masculina", "Male", "Masculina")),
    FEMALE(LocalizedText("Femenina", "Female", "Feminina"))
}

internal data class PiperSpeaker(val pack: PiperVoicePack, val id: Int) {
    val key get() = "piper:${pack.model}:$id"
    val label get() = if (pack.supertonic) {
        "Supertonic ${if (id < 5) "F" else "M"}${id % 5 + 1} · ${pack.genders[id].label.get(pack.language)}"
    } else "${pack.title} · ${pack.genders[id].label.get(pack.language)}"
}

internal const val ANDROID_AUTOMATIC = "android:automatic"

/** The owner's voices for "Automatic" once Supertonic is downloaded: F1 leads in Spanish, F4 in English and Portuguese. */
private val PiperVoicePack.defaultLeader get() = speakers[if (language == AppLanguage.ES) 0 else 3]

/** M5 responds in the three languages. */
private val PiperVoicePack.defaultResponse get() = speakers[9]

/**
 * Auto is the Supertonic pair above when it is installed (its woman responds to a Supertonic man chosen by
 * hand to lead, and never both parts in one voice unless chosen so);
 * otherwise a distinct speaker from the same pack, then another installed pack.
 */
internal fun choosePiperSpeakers(
    packs: List<PiperVoicePack>,
    savedLeader: String?,
    savedResponse: String?,
    androidAvailable: Boolean
): Pair<PiperSpeaker?, PiperSpeaker?> {
    if (packs.isEmpty()) return null to null
    val speakers = packs.sortedByDescending { it.supertonic }.flatMap { it.speakers }
    val preferred = packs.firstOrNull { it.supertonic }
    fun explicit(name: String?) = speakers.firstOrNull { it.key == name }
    fun canUseAndroid(name: String?) = androidAvailable && name != null && !name.startsWith("piper:")
    val automatic = preferred?.run { if (explicit(savedResponse) == defaultLeader) defaultResponse else defaultLeader }
    val leader = explicit(savedLeader) ?: (automatic ?: speakers.first()).takeUnless { canUseAndroid(savedLeader) }
    val response = explicit(savedResponse) ?: if (canUseAndroid(savedResponse)) null else {
        if (leader != null && leader.pack.supertonic) leader.pack.run { if (leader.id < 5) defaultResponse else defaultLeader }
        else if (preferred != null) preferred.defaultResponse
        else leader?.pack?.speakers?.firstOrNull { it != leader }
            ?: speakers.firstOrNull { it != leader }
            ?: speakers.firstOrNull { !androidAvailable }
    }
    return leader to response
}
