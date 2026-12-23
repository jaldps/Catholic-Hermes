package com.example.data.liturgy

import com.example.data.models.AppLanguage
import com.example.data.models.LocalizedText
import com.example.data.models.VaticanPrayer

/** The «O» antiphon of one day, December 17 to 23. */
data class AdventAntiphon(val day: Int, val title: LocalizedText, val latinTitle: String, val latin: String, val text: LocalizedText)

/**
 * The seven «O» antiphons, one per day. The vernacular text is read from the prayer [PRAYER_ID] itself, so Home and Orar
 * can never differ. Latin: Divinum Officium (MIT), Psalterium/Special/Major Special;
 * see assets/licenses/divinum-officium-MIT.txt. The chant asterisk is left out, with a comma in its place on the 19th and 21st.
 */
object AdventAntiphons {
    const val PRAYER_ID = "advent_antiphons"
    private val Days = 17..23

    fun isAntiphonDay(date: CalendarDate) = date.month == 12 && date.day in Days

    fun forDate(date: CalendarDate, prayers: List<VaticanPrayer>): AdventAntiphon? {
        if (!isAntiphonDay(date)) return null
        val prayer = prayers.firstOrNull { it.id == PRAYER_ID } ?: return null
        val (title, latinTitle, latin) = Fixed.getValue(date.day)
        fun body(language: AppLanguage) = bodyOf(
            prayer.leaderText.get(language) + "\n\n" + prayer.responseText?.get(language).orEmpty(), date.day
        )
        val text = LocalizedText(
            body(AppLanguage.ES) ?: return null, body(AppLanguage.EN) ?: return null, body(AppLanguage.PT) ?: return null
        )
        return AdventAntiphon(date.day, title, latinTitle, latin, text)
    }

    /** The paragraph under the heading that names [day] («22 de diciembre · O Rex gentium»). */
    private fun bodyOf(text: String, day: Int): String? = text.split("\n\n").firstNotNullOfOrNull { block ->
        val heading = block.trim().substringBefore('\n')
        block.trim().substringAfter('\n', "").trim()
            .takeIf { it.isNotEmpty() && Regex("\\d+").find(heading)?.value?.toInt() == day }
    }

    private val Fixed = mapOf(
        17 to Triple(LocalizedText("Oh Sabiduría", "O Wisdom", "Ó Sabedoria"), "O Sapientia",
            "O Sapiéntia, quæ ex ore Altíssimi prodiísti, attíngens a fine usque ad finem, fórtiter suavitérque dispónens ómnia: veni ad docéndum nos viam prudéntiæ."),
        18 to Triple(LocalizedText("Oh Adonai", "O Adonai", "Ó Adonai"), "O Adonai",
            "O Adonái et Dux domus Israël, qui Móysi in igne flammæ rubi apparuísti, et ei in Sina legem dedísti: veni ad rediméndum nos in brácchio exténto."),
        19 to Triple(LocalizedText("Oh Raíz de Jesé", "O Root of Jesse", "Ó Raiz de Jessé"), "O Radix Jesse",
            "O radix Jesse, qui stas in signum populórum, super quem continébunt reges os suum, quem gentes deprecabúntur: veni ad liberándum nos, jam noli tardáre."),
        20 to Triple(LocalizedText("Oh Llave de David", "O Key of David", "Ó Chave de Davi"), "O Clavis David",
            "O clavis David et sceptrum domus Israël; qui áperis, et nemo claudit; claudis, et nemo áperit: veni, et educ vinctum de domo cárceris, sedéntem in ténebris, et umbra mortis."),
        21 to Triple(LocalizedText("Oh Oriente", "O Rising Sun", "Ó Oriente"), "O Oriens",
            "O Óriens, splendor lucis ætérnæ, et sol justítiæ: veni, et illúmina sedéntes in ténebris, et umbra mortis."),
        22 to Triple(LocalizedText("Oh Rey de las naciones", "O King of the nations", "Ó Rei das nações"), "O Rex gentium",
            "O Rex géntium, et desiderátus eárum, lapísque anguláris, qui facis útraque unum: veni, et salva hóminem, quem de limo formásti."),
        23 to Triple(LocalizedText("Oh Emmanuel", "O Emmanuel", "Ó Emmanuel"), "O Emmanuel",
            "O Emmánuel, Rex et légifer noster, exspectátio géntium, et Salvátor eárum: veni ad salvándum nos, Dómine, Deus noster.")
    )
}
