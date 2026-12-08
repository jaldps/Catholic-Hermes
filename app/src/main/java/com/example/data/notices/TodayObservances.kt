package com.example.data.notices

import com.example.data.liturgy.CalendarDate
import com.example.data.liturgy.LiturgicalCalendar
import com.example.data.models.AppLanguage
import com.example.data.models.LocalizedText

internal data class TodayObservance(
    val title: String,
    val occasion: String? = null,
    val guidance: String? = null,
    val destination: String
) {
    val compactLabel: String get() = listOfNotNull(title, occasion).joinToString(" · ")
}

/** The same local calendar and penitential choices as the reminders, even with notifications off. */
internal fun todayObservances(date: CalendarDate, context: NoticeContext, language: AppLanguage): List<TodayObservance> {
    val rules = context.rules
    val day by lazy { LiturgicalCalendar.dayInfo(date, rules) }
    val localHolyDay = ObligationDays.on(date, rules, context.obligationDays, context.obligationFollowTransfer)
    val candidate = context.obligationDays.isEmpty() &&
        ObligationDays.on(date, rules, ObligationDays.KEYS, followTransfer = true) != null
    return buildList {
        when {
            date.isSunday -> add(TodayObservance(
                LocalizedText("Hoy · Misa dominical", "Today · Sunday Mass", "Hoje · Missa dominical").get(language),
                day.title.get(language), destination = "BIBLE"
            ))
            localHolyDay != null -> add(TodayObservance(
                LocalizedText("Hoy · Misa de precepto", "Today · Mass obligation", "Hoje · Missa de preceito").get(language),
                day.title.get(language), destination = "BIBLE"
            ))
            candidate -> add(TodayObservance(
                LocalizedText("Consulta el precepto local", "Check local Mass obligation", "Consulte o preceito local").get(language),
                day.title.get(language),
                LocalizedText("Configura los días de precepto de tu localidad en Recordatorios.",
                    "Set the holy days of obligation for your area in Reminders.",
                    "Configure os dias de preceito da sua região em Lembretes.").get(language),
                destination = "REMINDERS"
            ))
        }
        penanceOn(date, rules, context.fridayPenance)?.let { penance ->
            val title = when (penance) {
                PenanceDay.FAST_AND_ABSTINENCE -> LocalizedText(
                    "Hoy · Ayuno y abstinencia de carne", "Today · Fast and abstain from meat", "Hoje · Jejum e abstinência de carne"
                ).get(language)
                PenanceDay.ABSTINENCE -> LocalizedText(
                    "Hoy · Abstinencia de carne", "Today · Abstinence from meat", "Hoje · Abstinência de carne"
                ).get(language)
                PenanceDay.LOCAL_PENANCE -> penance.today.get(language)
            }
            add(TodayObservance(title, occasion = day.title.get(language).takeIf { day.isFastDay },
                guidance = penance.requirements.get(language), destination = "HOME"))
        }
    }
}
