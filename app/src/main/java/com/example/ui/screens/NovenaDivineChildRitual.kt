package com.example.ui.screens

import com.example.data.models.AppLanguage

// Generated from the corrected local witness; exact body and terminal rubric only.
internal const val divineChildRitualId = "novena-al-divino-nino-jesus-del-20-de-julio"
private val divineChildHashes = mapOf(
    "es" to setOf("5f9547979e5001b16afbc09ceb7d7c45d17b907c94afbc42fd18e8773d741cdd", "6ee201a673f1df35ae21918a1264dd5b42cd6c706a412e76d17c78b73f38df66", "94aa3214a62a103b83871e77fd20fef0970b248c3fc8bafa3510369876e71ca4", "afafc7a7cdcadc5b71b00da3f986f81fd2376a1386e6f24db0444e87ec0ac67c", "cb02bc425748fe67af8d7724af5f77018e85bece7599b0afcf08161f04206050", "d2de613383193ce4693671bc6501f73503f2af1e02c20641601b5c2e24b168ff", "df48b8158f747b476f0e12b047b74feefd61b199f476acbc8f3ed422f8a1dbb2", "fc96b3a39ce587e6f1cea848b103e2a852bd82c779c44c7731e190952880eb29", "fd7db0ad4d1384c3579cd69892a934506b6c4b8f0a2109770d22d679e9ac253c"),
    "en" to setOf("06c8b80ab815ffd4a796fa59db34642bb0cff05ecdbb8005dd04080103bd449f", "3b3964b860cf979903aa448d6caaf6242424f196f8c655dacc82145559ee78c8", "63e997ac84ffbf6bb08c3df0133a0c6913a8c4d6c386c046a865abecc699dad9", "6b6f3bc0349fe7fc3fcde97f0ba81f34b2748c45625007eab7b23093147bb7bf", "77f31c2c8a4a50cd309afbc9ff58f7590429f82cab5a4d9ae9e1d625b5ccf6df", "aa4520c8aeb05405061637417ea5f4c7a9e67571b6040cfd5eac608c06829dc4", "bc9872376df7ebdc50e57447a2fbd2828f44c6393d774b454f3e565ceba10a6a", "f04d5090bded7581984d6cdbf2696c20f9a13cc70644830163ca00153ab317dc", "ff168d6db77cbea2e598afdcab91c47e6cfb3ea7d5747ab79a29d80c87ae1079"),
    "pt" to setOf("34f651b4b2623faadcc7c110624ff6a505d098f392a48d999e88afb6caeeb4f5", "40fcdb97e058dbb3f1a7506ef9d92215995436ff3ebd3afb6cbfb8a8e1b573f7", "4eba10c3b9c182574fe277a3e45bf86433de0a509c49e84084fef62faf85567c", "594c0c4e9fa8e1c82517219e6482e24648b6243ac4cd8fe56dc39efc707ad1a8", "91c2c4447c0675641157bd074ecf4c2f9d868526ce4beb67cd48edc2c33bba84", "a3d760305312ca402f7fe5026b6d8b7e7c22242e311037f985a1719a65225aed", "abc7a39c3ac94f0c2afcb104ea5ac9e9a0d89531d21752bbdda71500975268af", "b21a0d1486ea90f8cf30a52de212fca0b356c2af0f5c08a186e88d4640e2b7d6", "b54448fcb2c203f266b151677cfbb46bc3e35c9a9274f798eaad3dd74d2adb8d"),
)

internal fun reviewedDivineChildCycle(id: String, language: AppLanguage, paragraphs: List<String>): Int? {
    if (id != divineChildRitualId || reviewedBodyFingerprint(paragraphs) !in (divineChildHashes[language.code] ?: emptySet())) return null
    val rubric = when (language.code) {
        "es" -> "Padrenuestro, Avemaría y Gloria.\nAmén."
        "en" -> "Our Father, Hail Mary and Glory Be.\nAmen."
        "pt" -> "Pai Nosso, Ave-Maria e Glória.\nAmém."
        else -> return null
    }
    return paragraphs.lastIndex.takeIf { paragraphs.lastOrNull() == rubric && paragraphs.count { p -> p == rubric } == 1 }
}
