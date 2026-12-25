package com.example.data.backup

import java.text.Normalizer
import org.json.JSONArray
import org.json.JSONObject

/**
 * Mi oratorio's settings in a backup. They travel as one text of the «settings» group, so an older version of the app
 * still opens the file. The photo of the person's own is not included; the page falls back to black without it.
 */
internal object OratoryBackup {
    const val KEY = "oratory_prefs"
    private const val MAX_AMBIENCES = 24

    private fun fold(name: String) = Normalizer.normalize(name.trim(), Normalizer.Form.NFD).replace(Regex("\\p{M}+"), "").lowercase()
    private fun JSONArray?.objects() = if (this == null) emptyList() else (0 until length()).mapNotNull { optJSONObject(it) }
    private fun JSONArray?.strings() = if (this == null) emptyList() else (0 until length()).map { optString(it) }

    /**
     * This phone's oratory was never handed to the app (updated from 2.7.7 and not opened since): its settings may still be
     * only in the page. Marked so that the page adds the backup's ambiences to its own instead of being replaced.
     */
    fun markToJoin(incoming: String): String =
        runCatching { JSONObject(incoming).put("join", true).toString() }.getOrDefault(incoming)

    /** Combining keeps this phone's oratory as it is and adds the backup's ambiences and favourites it does not have. */
    fun merge(local: String, incoming: String): String {
        val mine = runCatching { JSONObject(local) }.getOrNull() ?: return incoming
        val theirs = runCatching { JSONObject(incoming) }.getOrNull() ?: return local
        val ambiences = (mine.optJSONArray("ambiences").objects() + theirs.optJSONArray("ambiences").objects())
            .distinctBy { fold(it.optString("name")) }.take(MAX_AMBIENCES)
        val favourites = (mine.optJSONArray("favs").strings() + theirs.optJSONArray("favs").strings()).distinct()
        return mine.put("ambiences", JSONArray(ambiences)).put("favs", JSONArray(favourites)).toString()
    }
}
