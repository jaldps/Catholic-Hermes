package com.example.ui.screens

import com.example.data.models.AppLanguage

/** A contextual link, not a new recitation or automatic completion of the novena. */
internal fun novenaRosaryGuideAnchor(id: String, language: AppLanguage, paragraphs: List<String>): Int? {
    if (id != "novena-a-la-virgen-del-rosario" || paragraphs.size != 31) return null
    if (!acceptsLot65RosaryBody(id, language, paragraphs)) return null
    val (rubric, heading, repeat) = when (language) {
        AppLanguage.ES -> return null
        AppLanguage.EN -> Triple("(Now pray the Rosary.)", "The Holy Rosary", "Repeat for decades 2 through 5.")
        AppLanguage.PT -> Triple("(Agora reze o Rosário.)", "O Santo Rosário", "Repita para as dezenas da segunda à quinta.")
    }
    val en = language == AppLanguage.EN
    val opening = if (en) "The Apostles’ Creed" else "O Credo dos Apóstolos"
    val decade = if (en) "Then begin the first decade of the set of mysteries you are praying today." else "Depois comece a primeira dezena do conjunto de mistérios que reza hoje."
    val closing = if (en) "End the Rosary with the Hail, Holy Queen:" else "Termine o Rosário com a Salve Rainha:"
    val response = if (en) "V. Pray for us, O holy Mother of God." else "V. Rogai por nós, santa Mãe de Deus."
    val collect = if (en) "Let us Pray. O God," else "Oremos. Ó Deus,"
    return 12.takeIf {
        paragraphs[it] == rubric && paragraphs[it + 1] == heading &&
            paragraphs[17].startsWith(opening) && paragraphs[24].startsWith(decade) &&
            paragraphs[25] == repeat && paragraphs[26].startsWith(closing) &&
            paragraphs[27].startsWith(response) && paragraphs[28].startsWith(collect)
    }
}
