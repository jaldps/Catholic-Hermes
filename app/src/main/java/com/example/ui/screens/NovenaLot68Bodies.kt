package com.example.ui.screens

import com.example.data.models.AppLanguage

internal const val IMMACULATE_WRITTEN_ID = "novena-a-la-inmaculada-concepcion"

internal fun acceptsImmaculateWrittenBody(id: String, language: AppLanguage, paragraphs: List<String>): Boolean =
    id == IMMACULATE_WRITTEN_ID && language == AppLanguage.ES && paragraphs.size == 9 &&
        reviewedBodyFingerprint(paragraphs) == "af7c0183a8435db293b4d6becdf2a6939f6267e1c872aa2f33c26871f131c184"
