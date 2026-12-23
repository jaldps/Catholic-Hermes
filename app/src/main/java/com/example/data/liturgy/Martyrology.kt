package com.example.data.liturgy

import com.example.data.models.AppLanguage
import com.example.data.models.LocalizedText
import org.json.JSONObject
import java.io.InputStream

/**
 * One entry of the traditional Roman Martyrology. [text] is what the app shows by default: our own Spanish from the
 * Latin, and the English and Portuguese of Divinum Officium. [spanishAlternative] is the Spanish of Divinum Officium,
 * null where it lacks the entry. [ownEnglish]: Divinum Officium lacks it in English, so it was translated here.
 */
data class MartyrologyEntry(
    val latin: String, val text: LocalizedText, val spanishAlternative: String?, val ownEnglish: Boolean
)

/** The martyrology of the 1960 edition, from `assets/martyrology/MM.json` (built by `tools/martyrology/build.py`). */
class Martyrology(private val open: (String) -> InputStream) {
    /** Blocking: reads one month of assets. */
    fun forDate(date: CalendarDate): List<MartyrologyEntry> = read(date).also { last = date to it }

    private fun read(date: CalendarDate): List<MartyrologyEntry> {
        val (month, day) = page(date) ?: return listOf(LeapDay)
        val entries = JSONObject(open("martyrology/%02d.json".format(java.util.Locale.ROOT, month)).bufferedReader().use { it.readText() })
            .getJSONArray("%02d".format(java.util.Locale.ROOT, day))
        return List(entries.length()) { i ->
            val e = entries.getJSONObject(i)
            MartyrologyEntry(
                latin = e.getString("la"),
                text = LocalizedText(e.getString("es"), e.getString("en"), e.getString("pt")),
                spanishAlternative = e.optString("do").ifEmpty { null },
                ownEnglish = e.optBoolean("own")
            )
        }
    }

    companion object {
        @Volatile private var last: Pair<CalendarDate, List<MartyrologyEntry>>? = null

        /** The last day read, if it is [date]: rotation shows it at once and keeps the reading position. */
        fun cached(date: CalendarDate): List<MartyrologyEntry>? = last?.takeIf { it.first == date }?.second

        /**
         * The month and day whose text is read on [date]. In a leap year the Roman calendar repeats the sixth day before
         * the Kalends of March: February 24 has only a general commemoration (null) and 25 to 29 read the day before.
         */
        fun page(date: CalendarDate): Pair<Int, Int>? {
            val leap = date.year % 4 == 0 && (date.year % 100 != 0 || date.year % 400 == 0)
            return when {
                !leap || date.month != 2 || date.day < 24 -> date.month to date.day
                date.day == 24 -> null
                else -> 2 to date.day - 1
            }
        }

        private val LeapDay = MartyrologyEntry(
            "Commemorátio plurimórum sanctórum Mártyrum et Confessórum, atque sanctárum Vírginum.",
            LocalizedText(
                "La conmemoración de muchísimos santos mártires y confesores, y de santas vírgenes.",
                "The commemoration of very many holy martyrs and confessors, and of holy virgins.",
                "A comemoração de muitíssimos santos mártires e confessores, e de santas virgens."
            ), null, true
        )

        /** How the reading ends every day. */
        const val CLOSING_LATIN = "Et álibi aliórum plurimórum sanctórum Mártyrum et Confessórum, atque sanctárum Vírginum. ℟. Deo grátias."
        val Closing = LocalizedText(
            "Y en otros lugares, otros muchísimos santos mártires y confesores, y santas vírgenes. ℟. Demos gracias a Dios.",
            "And elsewhere, very many other holy martyrs and confessors, and holy virgins. ℟. Thanks be to God.",
            "E noutros lugares, muitíssimos outros santos mártires e confessores, e santas virgens. ℟. Graças a Deus."
        )
    }
}

/** What one paragraph reads in [language]; [alternative] asks for the Spanish of Divinum Officium where there is one. */
fun MartyrologyEntry.shown(language: AppLanguage, alternative: Boolean): String =
    if (language == AppLanguage.ES && alternative) spanishAlternative ?: text.es else text.get(language)
