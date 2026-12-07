package com.example.data.liturgy

import com.example.data.models.AppLanguage
import com.example.data.models.WorldSaint

private val monthsEs = listOf("enero", "febrero", "marzo", "abril", "mayo", "junio", "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre")
private val monthsEn = listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December")
private val monthsPt = listOf("janeiro", "fevereiro", "março", "abril", "maio", "junho", "julho", "agosto", "setembro", "outubro", "novembro", "dezembro")

internal fun saintMonthName(month: Int, language: AppLanguage): String {
    val name = when (language) { AppLanguage.ES -> monthsEs; AppLanguage.EN -> monthsEn; AppLanguage.PT -> monthsPt }[month - 1]
    return name.replaceFirstChar { it.uppercase() }
}

internal fun saintDateLabel(month: Int, day: Int, language: AppLanguage): String = when (language) {
    AppLanguage.ES -> "$day\u00A0de\u00A0${monthsEs[month - 1]}"
    AppLanguage.EN -> "${monthsEn[month - 1]}\u00A0$day"
    AppLanguage.PT -> "$day\u00A0de\u00A0${monthsPt[month - 1]}"
}

/** «Venezuela · 26 de octubre», the subtitle of a world saint in lists and search. */
internal fun worldSaintSubtitle(saint: WorldSaint, language: AppLanguage): String =
    listOf(saint.country.get(language).trim(), saintDateLabel(saint.month, saint.day, language))
        .filter { it.isNotEmpty() }.joinToString(" · ")
