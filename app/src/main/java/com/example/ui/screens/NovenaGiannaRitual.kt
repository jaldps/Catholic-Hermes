package com.example.ui.screens

import com.example.data.models.AppLanguage

// The first doxology is already written (three paragraphs in ES, one in EN/PT).
// Only the two explicitly abbreviated doxologies and the existing triple Ave
// are expanded. A changed body cannot fall back to the old triple-Ave rule.
internal const val GIANNA_NOVENA_ID = "novena-a-santa-gianna-beretta-molla"

internal data class GiannaRitual(
    val writtenGlory: IntRange,
    val gloryAnchors: List<Int>,
    val hailAnchor: Int
)

internal fun reviewedGiannaRitual(language: AppLanguage, paragraphs: List<String>): GiannaRitual? {
    val (hash, rule) = when (language) {
        AppLanguage.ES -> "52df2666ce4ffab6c304efeba4080b0d1c3a76f349ae9ffe6eb25ce96fad66bd" to GiannaRitual(4..6, listOf(10, 13), 18)
        AppLanguage.EN -> "ffdcb02181e54bcbfab72427c789ade96891c366189fd39c75135f303899e063" to GiannaRitual(4..4, listOf(8, 11), 16)
        AppLanguage.PT -> "1c0e743c63def5f7187c5815377da8eb1745c1cacf23c4a6d2501e4ab651208c" to GiannaRitual(4..4, listOf(8, 11), 16)
    }
    if (reviewedBodyFingerprint(paragraphs) != hash) return null
    val (glory, hail) = when (language) {
        AppLanguage.ES -> "Gloria al Padre…" to "Dios te salve, María (3 veces)… Amén."
        AppLanguage.EN -> "Glory be…" to "3 Hail Marys… Amen."
        AppLanguage.PT -> "Glória ao Pai…" to "Ave-Maria (3 vezes)… Amém."
    }
    return rule.takeIf {
        it.gloryAnchors.all { at -> paragraphs.getOrNull(at) == glory } &&
            paragraphs.getOrNull(it.hailAnchor) == hail
    }
}
