package com.example.widget

import com.example.data.liturgy.CalendarDate
import com.example.data.liturgy.CalendarRules
import com.example.data.liturgy.LectionaryData
import com.example.data.liturgy.LiturgicalCalendar
import com.example.data.liturgy.ScriptureResolver
import com.example.data.models.AppLanguage
import com.example.data.notices.NovenaRecipient
import com.example.data.notices.NovenaTarget
import com.example.data.notices.PathProgress
import com.example.data.repository.BibleData
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** What the «Día litúrgico» widget shows; built offline from the engine and the bundled lectionary. */
data class LiturgicalWidgetState(
    val dateLabel: String,
    val celebration: String,
    val season: String,
    val colorName: String,
    val colorArgb: Int,
    val gospel: String?,
    val compactGospelReference: String?,
    val description: String
)

/** What the «Mi camino» widget shows. Novena names follow the same privacy rule as the notices. */
data class PathWidgetState(
    val title: String,
    val habits: String,
    val compactHabits: String,
    val novena: String?,
    val plan: String?,
    val empty: String?,
    val description: String,
    val habitProgress: Int,
    val habitFace: String? = null,
    /** The novena and real day a tap on [novena] opens, or null to open «Mi camino». */
    val novenaTarget: NovenaTarget? = null
)

/** What the «Mis prácticas» widget shows: today's count of the rule's practices, as Home's counter. */
data class PracticesWidgetState(
    val title: String,
    val done: Int,
    val total: Int,
    val count: String,
    val ofTotal: String,
    val cheer: String,
    val compactCheer: String,
    val description: String
)

object WidgetContent {
    /** Small, decorative progress cue; the accessible count and encouraging text remain the primary status. */
    internal fun habitFace(done: Int, total: Int): String = when {
        total <= 0 -> ""
        done >= total -> "🥳"
        done <= 0 -> "😔"
        done * 4L >= total * 3L -> "🥰"
        done * 2L >= total -> "😊"
        else -> "🙂"
    }

    private fun pick(language: AppLanguage, es: String, en: String, pt: String) = when (language) {
        AppLanguage.ES -> es; AppLanguage.EN -> en; AppLanguage.PT -> pt
    }

    // Labels in the numbering of the included Bible the app opens (John 6 in EN and PT): "John 6:51-58 (6:51-59)".
    private val citations = ScriptureResolver(
        bookName = { id, language -> BibleData.catholicCanonBooks.firstOrNull { it.id == id }?.name?.get(language) },
        versesOf = { _, _, _ -> emptyList() },
        editionId = null,
        divisionEditionOf = { language -> "bundled-${language.code}" }
    )

    private val compactCitations = ScriptureResolver(
        bookName = { id, language ->
            when (language) {
                AppLanguage.EN -> when (id) {
                    "mar" -> "Mk"
                    "luk" -> "Lk"
                    else -> null
                }
                AppLanguage.PT -> if (id == "joh") "Jo" else null
                AppLanguage.ES -> null
            } ?: BibleData.catholicCanonBooks.firstOrNull { it.id == id }?.abbreviation
        },
        versesOf = { _, _, _ -> emptyList() }
    )

    fun dateLabel(date: CalendarDate, language: AppLanguage): String {
        val locale = Locale.forLanguageTag(language.code)
        val pattern = pick(language, "EEEE, d 'de' MMMM", "EEEE, MMMM d", "EEEE, d 'de' MMMM")
        return LocalDate.of(date.year, date.month, date.day).format(DateTimeFormatter.ofPattern(pattern, locale))
            .replaceFirstChar { it.titlecase(locale) }
    }

    fun liturgical(date: CalendarDate, rules: CalendarRules, language: AppLanguage): LiturgicalWidgetState {
        val info = LiturgicalCalendar.dayInfo(date, rules)
        val gospelReference = LectionaryData.entryFor(info.lectionaryKey, info.sundayCycle)?.gospel
        val gospel = gospelReference?.let { citations.display(it, language) }
        val compactGospel = gospelReference?.let { compactCitations.display(it, language) }
        val celebration = info.title.get(language)
        val season = info.season.displayName.get(language)
        val color = info.color.displayName.get(language)
        val gospelLabel = gospel?.let { pick(language, "Evangelio: ", "Gospel: ", "Evangelho: ") + it }
        val description = listOfNotNull(
            pick(language, "Día litúrgico", "Liturgical day", "Dia litúrgico") + ". " + dateLabel(date, language),
            celebration,
            season + ", " + pick(language, "color ", "colour ", "cor ") + color.lowercase(Locale.forLanguageTag(language.code)),
            gospelLabel
        ).joinToString(". ")
        return LiturgicalWidgetState(dateLabel(date, language), celebration, "$season · $color", color, info.color.hex.toInt(), gospelLabel, compactGospel, description)
    }

    /**
     * «Novena · San José · día 3 de 9», shared by «Mi camino» and the clock: the novena that still asks for a day today,
     * or «… día 3 de 9 rezado hoy» when every novena in progress was prayed today. The name follows the notices'
     * privacy rule ([NovenaRecipient]); a novena started by free text in Reminders never shows its name.
     */
    fun novenaLine(progress: PathProgress, language: AppLanguage): String? =
        progress.novena?.let { n ->
            val name = NovenaRecipient.of(n.title)?.get(language)
            val day = progress.novenaDay; val total = progress.novenaTotal
            val text = if (progress.novenaPrayedToday)
                pick(language, "día $day de $total rezado hoy", "day $day of $total prayed today", "dia $day de $total rezado hoje")
            else pick(language, "día $day de $total", "day $day of $total", "dia $day de $total")
            "Novena" + (name?.let { " · $it" } ?: "") + " · " + text
        } ?: progress.namelessNovenaDay?.let { pick(language, "Novena · día $it de 9", "Novena · day $it of 9", "Novena · dia $it de 9") }

    fun path(progress: PathProgress, language: AppLanguage): PathWidgetState {
        val title = pick(language, "Mi camino", "My path", "Meu caminho")
        val habits = progress.habits?.let { h ->
            pick(language, "Hábitos de hoy: ${h.done} de ${h.total}", "Today's habits: ${h.done} of ${h.total}", "Hábitos de hoje: ${h.done} de ${h.total}")
        } ?: pick(language, "Hábitos de hoy", "Today's habits", "Hábitos de hoje")
        val compactHabits = progress.habits?.let { h ->
            pick(language, "${h.done} de ${h.total} hábitos", "${h.done} of ${h.total} habits", "${h.done} de ${h.total} hábitos")
        } ?: habits
        val novena = novenaLine(progress, language)
        val plan = progress.plan?.let { p ->
            pick(language, "Plan", "Plan", "Plano") + " · " + p.title.get(language) + " · " +
                pick(language, "día ${progress.planDay}", "day ${progress.planDay}", "dia ${progress.planDay}")
        }
        val empty = if (novena == null && plan == null) pick(language, "Sin novena ni plan en curso", "No novena or plan in progress",
            "Sem novena nem plano em curso") else null
        val habitProgress = progress.habits?.takeIf { it.total > 0 }
            ?.let { (it.done.coerceIn(0, it.total) * 100L / it.total).toInt() } ?: 0
        return PathWidgetState(title, habits, compactHabits, novena, plan, empty,
            listOfNotNull(title, habits, novena, plan, empty).joinToString(". "), habitProgress,
            progress.habits?.takeIf { it.total > 0 }?.let { habitFace(it.done, it.total) }, progress.novenaTarget)
    }

    /** Home's counter in words (HomeScreen FidelityCard): the same goal, the same encouragement, never a reproach. */
    fun practices(done: Int, total: Int, language: AppLanguage): PracticesWidgetState {
        val kept = done.coerceIn(0, total)
        val title = pick(language, "Mis prácticas", "My practices", "Minhas práticas")
        val (cheer, compactCheer) = when {
            kept == 0 -> pick(language, "Empieza con una práctica", "Begin with one practice", "Comece com uma prática") to
                pick(language, "Empieza hoy", "Begin today", "Comece hoje")
            kept >= total -> pick(language, "¡Día completo! Gracias a Dios", "A full day! Thanks be to God", "Dia completo! Graças a Deus") to
                pick(language, "¡Completo!", "Complete!", "Completo!")
            kept * 2 >= total -> pick(language, "¡Vas muy bien!", "You're doing well!", "Você vai muito bem!") to
                pick(language, "¡Muy bien!", "Well done!", "Muito bem!")
            else -> pick(language, "Buen comienzo", "A good start", "Bom começo") to
                pick(language, "Buen inicio", "Good start", "Bom começo")
        }
        val today = pick(language, "$kept de $total hoy", "$kept of $total today", "$kept de $total hoje")
        return PracticesWidgetState(title, kept, total, kept.toString(), pick(language, "de $total", "of $total", "de $total"), cheer, compactCheer,
            "$title: $today. $cheer")
    }
}
