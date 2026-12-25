package com.example.data.search

import com.example.data.liturgy.GeneralCelebration
import com.example.data.liturgy.saintDateLabel
import com.example.data.liturgy.worldSaintSubtitle
import com.example.data.models.AppLanguage
import com.example.data.models.SaintProfile
import com.example.data.models.WorldSaint

/**
 * F03: what a saint is found by, shared by the search in Santos and the global search, so the same words
 * find the same person in both. Title is the name; subtitle what the list row shows under it (date and
 * rank, or the country of a saint of the world); body the editorial text (biography, observance of a saint
 * of the world, patronages). Optional fields may be empty: the name alone is still searchable.
 * Matching is [SearchIndex]'s: every word of the query must start a word of one of the three, ignoring
 * accents and case. «Santa Rita» also finds the name written without the form of address.
 */
internal object SaintSearch {
    class Fields(val title: String, val subtitle: String, val body: String) {
        private val titleFolded by lazy { SearchText.fold(title) }
        private val subtitleFolded by lazy { SearchText.fold(subtitle) }
        private val bodyFolded by lazy { SearchText.fold(body) }

        fun matches(tokens: List<String>): Boolean = tokens.isNotEmpty() && (tokens.all { t ->
            SearchText.containsWord(titleFolded, t) || SearchText.containsWord(subtitleFolded, t) || SearchText.containsWord(bodyFolded, t)
        } || SearchText.withoutHonorifics(tokens)?.all { SearchText.containsWord(titleFolded, it) } == true)
    }

    private fun join(vararg parts: String?): String = parts.filterNot { it.isNullOrBlank() }.joinToString("\n")

    /** A General Roman Calendar celebration; [profile] is null when it has no editorial profile. */
    fun general(c: GeneralCelebration, profile: SaintProfile?, language: AppLanguage): Fields = Fields(
        c.title.get(language),
        saintDateLabel(c.month, c.day, language) + " · " + c.rank.displayName.get(language),
        join(profile?.bio?.get(language), profile?.patronages?.get(language)?.joinToString(", "))
    )

    fun world(w: WorldSaint, language: AppLanguage): Fields = Fields(
        w.name.get(language),
        worldSaintSubtitle(w, language),
        join(w.profile.bio.get(language), w.observance.get(language), w.profile.patronages.get(language).joinToString(", "))
    )

    /** The query's words, folded as the global search folds them; empty for a blank query. */
    fun tokens(rawQuery: String): List<String> =
        SearchText.tokens(SearchText.fold(rawQuery.trim()).replace(Regex("\\s+"), " "))
}
