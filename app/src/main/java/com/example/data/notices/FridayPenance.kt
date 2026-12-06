package com.example.data.notices

import com.example.data.liturgy.CalendarDate
import com.example.data.liturgy.CalendarRules
import com.example.data.liturgy.CelebrationRank
import com.example.data.liturgy.LiturgicalCalendar
import com.example.data.liturgy.LiturgicalSeason
import com.example.data.models.LocalizedText

/** The reader's local practice outside Lent. No national rule is assumed. */
enum class FridayPenance(val id: String) {
    MEAT("meat"), OTHER("other"), OFF("off");

    companion object {
        fun fromId(id: String?): FridayPenance = entries.firstOrNull { it.id == id } ?: OFF
    }
}

internal enum class PenanceDay(val today: LocalizedText, val tomorrow: LocalizedText, val requirements: LocalizedText) {
    FAST_AND_ABSTINENCE(
        LocalizedText("Hoy · Ayuno y abstinencia", "Today · Fasting and abstinence", "Hoje · Jejum e abstinência"),
        LocalizedText("Mañana es día de ayuno y abstinencia", "Tomorrow is a day of fasting and abstinence", "Amanhã é dia de jejum e abstinência"),
        LocalizedText("Ayuno desde los 18 años cumplidos hasta cumplir 59. Abstinencia desde los 14. Una razón de salud o necesidad puede excusar o justificar una dispensa. (CIC 1245, 1252)",
            "Fasting from your 18th birthday until your 59th. Abstinence from age 14. Health or necessity may excuse you or justify a dispensation. (Cann. 1245, 1252)",
            "Jejum dos 18 anos completos até completar 59. Abstinência a partir dos 14. Motivos de saúde ou necessidade podem isentar ou justificar uma dispensa. (Cân. 1245, 1252)")),
    ABSTINENCE(
        LocalizedText("Hoy · Abstinencia", "Today · Abstinence", "Hoje · Abstinência"),
        LocalizedText("Mañana es viernes: abstinencia de carne", "Tomorrow is Friday: abstinence from meat", "Amanhã é sexta-feira: abstinência de carne"),
        LocalizedText("Abstinencia desde los 14 años. (CIC 1251–1252)", "Abstinence from age 14. (Cann. 1251–1252)",
            "Abstinência a partir dos 14 anos. (Cân. 1251–1252)")),
    LOCAL_PENANCE(
        LocalizedText("Hoy · Penitencia del viernes", "Today · Friday penance", "Hoje · Penitência de sexta-feira"),
        LocalizedText("Mañana es viernes: la penitencia de tu país", "Tomorrow is Friday: observe your local penance", "Amanhã é sexta-feira: observe a penitência do seu país"),
        LocalizedText("Sigue la forma de penitencia que indique tu conferencia episcopal. (CIC 1253)",
            "Follow the form of penance set by your bishops’ conference. (Can. 1253)",
            "Siga a forma de penitência indicada pela sua conferência episcopal. (Cân. 1253)"))
}

internal fun penanceOn(date: CalendarDate, rules: CalendarRules, friday: FridayPenance): PenanceDay? {
    val day = LiturgicalCalendar.dayInfo(date, rules)
    if (day.isFastDay) return PenanceDay.FAST_AND_ABSTINENCE
    if (!date.isFriday || day.rank == CelebrationRank.SOLEMNITY) return null
    if (day.season == LiturgicalSeason.LENT) return PenanceDay.ABSTINENCE
    return when (friday) {
        FridayPenance.MEAT -> PenanceDay.ABSTINENCE
        FridayPenance.OTHER -> PenanceDay.LOCAL_PENANCE
        FridayPenance.OFF -> null
    }
}
