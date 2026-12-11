package com.example.ui.screens

import com.example.data.models.AppLanguage
import com.example.data.models.Novena

internal data class NovenaCompleteEdition(val url: String, val language: AppLanguage)

internal fun NovenaCompleteEdition.label(readerLanguage: AppLanguage): String = when (language) {
    AppLanguage.ES -> readerLanguage.pick3("Leer edición completa (en español)", "Read the complete edition (Spanish)", "Ler edição completa (em espanhol)")
    AppLanguage.EN -> readerLanguage.pick3("Leer edición completa (en inglés)", "Read the complete edition (English)", "Ler edição completa (em inglês)")
    AppLanguage.PT -> readerLanguage.pick3("Leer edición completa (en portugués)", "Read the complete edition (Portuguese)", "Ler edição completa (em português)")
}

/** A complete-edition link must match the specific abridged witness, not just any source note. */
internal fun novenaCompleteEdition(novena: Novena, language: AppLanguage, day: Int): NovenaCompleteEdition? {
    val (url, sourceLanguage) = when (novena.id) {
        "novena-a-san-pedro-calungsod" -> {
            if ("external_complete_edition_en" !in novena.tags) return null
            "https://santoninodecebubasilica.org/pray/9-days-novena-to-st-pedro-calungsod/" to AppLanguage.EN
        }
        "novena-a-maria-reina-de-los-apostoles" ->
            "https://catholicnovenaapp.com/novenas/mary-queen-of-the-apostles-novena/" to AppLanguage.EN
        "novena-a-santa-cristina-la-admirable" ->
            "https://catholicnovenaapp.com/es/novenas/novena-a-santa-cristina-la-admirable/" to AppLanguage.ES
        "novena-a-san-judas-tadeo" -> {
            if (language != AppLanguage.ES) return null
            "https://www.ewtn.com/es/oracion/novena-a-san-judas-tadeo" to AppLanguage.ES
        }
        "novena-a-san-juan-bosco" -> {
            if (language != AppLanguage.ES) return null
            "https://www.ewtn.com/es/oracion/novena-a-san-juan-bosco" to AppLanguage.ES
        }
        "novena-a-san-sebastian" -> {
            if (language != AppLanguage.PT) return null
            "https://www.paroquiasaosebastiao.org.br/site/novena-de-sao-sebastiao/" to AppLanguage.PT
        }
        "novena-al-corazon-sagrado-de-jesus" -> {
            if (language != AppLanguage.PT) return null
            "https://padrepauloricardo.org/blog/novena-em-honra-ao-sagrado-coracao-de-jesus" to AppLanguage.PT
        }
        "novena-a-santa-rita" -> when (language) {
            AppLanguage.EN -> {
                if (day !in setOf(4, 8, 9)) return null
                "https://catholicnovenaapp.com/novenas/st-rita-novena/" to AppLanguage.EN
            }
            AppLanguage.PT -> {
                if (day != 5) return null
                "https://catholicnovenaapp.com/pt/novenas/novena-a-santa-rita/" to AppLanguage.PT
            }
            AppLanguage.ES -> return null
        }
        else -> return null
    }
    val current = novena.days.firstOrNull { it.dayNumber == day } ?: return null
    if (current.prayer.get(language).isBlank()) return null
    val hasMatchingNote = novena.days.any {
        it.dayNumber == 1 && it.editorialSourceFor(language) == url
    }
    if (!hasMatchingNote) return null
    return NovenaCompleteEdition(url, sourceLanguage)
}
