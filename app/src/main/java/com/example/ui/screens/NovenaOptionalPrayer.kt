package com.example.ui.screens

import com.example.data.models.AppLanguage

/**
 * 238 ES already prints these three prayers as optional. Preserve the stored
 * body and full narration. Only offer an explicit alternative on this witness.
 */
internal fun reviewedOptionalNovenaNarration(id: String, language: AppLanguage, text: String): String? {
    if (id != "novena-del-cardenal-burke-a-nuestra-senora-de-guadalupe" || language != AppLanguage.ES) return null
    val separator = Regex("\\n\\s*\\n")
    val paragraphs = text.split(separator).map(String::trim)
    if (paragraphs.size != 32 ||
        paragraphs[6] != "(Estas oraciones finales son opcionales pero tradicionales en las novenas.)" ||
        reviewedBodyFingerprint(paragraphs) != "75d29959e5c7ca91bf5f869afa11fbeef0ee42d12d8507a1c812cf326e023ce7"
    ) return null

    val boundaries = separator.findAll(text).toList()
    return text.substring(0, boundaries[5].range.first) + text.substring(boundaries[27].range.first)
}
