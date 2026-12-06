package com.example.data.models

import java.util.Locale

enum class AppLanguage(val code: String, val displayName: String, val flag: String) {
    ES("es", "Español", "🇪🇸"),
    EN("en", "English", "🇺🇸"),
    PT("pt", "Português", "🇧🇷");

    val catechismAbbreviation: String
        get() = when (this) {
            ES -> "CEC"
            EN -> "CCC"
            PT -> "CIC"
        }

    /** The shared source records write Catechism references as CEC. */
    internal fun catechismReference(text: String): String =
        text.replace(catechismReferencePattern, catechismAbbreviation)

    /**
     * Whether [label] ("CEC", "CCC", "CIC", "Catecismo", "§"…) names the Catechism for a reader of this language.
     * "CIC" is the Catechism only in Portuguese; in Spanish and English it is the Code of Canon Law.
     */
    fun isCatechismLabel(label: String): Boolean = when (label.lowercase()) {
        "cic" -> this == PT
        else -> true
    }

    companion object {
        private val catechismReferencePattern = Regex("\\bCEC\\b")
        fun fromCode(code: String): AppLanguage {
            return when (code.lowercase()) {
                "es" -> ES
                "pt" -> PT
                "en" -> EN
                else -> {
                    val defaultLang = Locale.getDefault().language
                    when (defaultLang) {
                        "es" -> ES
                        "pt" -> PT
                        else -> EN
                    }
                }
            }
        }
    }
}

data class LocalizedText(
    val es: String,
    val en: String,
    val pt: String
) {
    fun get(lang: AppLanguage): String = when (lang) {
        AppLanguage.ES -> es
        AppLanguage.EN -> en
        AppLanguage.PT -> pt
    }
}
