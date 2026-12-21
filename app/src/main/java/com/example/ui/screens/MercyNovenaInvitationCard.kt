package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.data.liturgy.CalendarDate
import com.example.data.models.AppLanguage
import com.example.data.models.LocalizedText
import com.example.data.notices.MercyNovenaInvitation
import com.example.data.notices.MercyNovenaInvitation.Phase
import com.example.data.reminders.ReminderScheduler
import com.example.data.reminders.ReminderStore
import com.example.ui.design.AppCard
import com.example.ui.design.AppPrimaryCapsule
import com.example.ui.design.AppSecondaryCapsule
import com.example.ui.design.AppTextButton
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles
import kotlinx.coroutines.launch

private fun AppLanguage.mercyTr(es: String, en: String, pt: String) = LocalizedText(es, en, pt).get(this)

/**
 * A05: the Divine Mercy page's private invitation, read from the person's own reminder choice. It never stores
 * anything by being shown; «Recordármelo» and «Cancelar recordatorio» are the only writes.
 */
@Composable
internal fun MercyNovenaInvitationSection(
    today: CalendarDate,
    language: AppLanguage,
    novenaTitle: String,
    onOpenNovena: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenChaplet: (() -> Unit)? = null,
    onPrayBoth: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val app = context.applicationContext
    val store = remember(app) { ReminderStore(app) }
    val snapshot by remember(store) { store.preparationSnapshot }.collectAsState(initial = null)
    val scope = rememberCoroutineScope()
    val window = remember(today) { MercyNovenaInvitation.windowFor(today) }
    val chosen = MercyNovenaInvitation.isChosenFor(snapshot?.reminders?.get(MercyNovenaInvitation.NOVENA_ID), window)
    val time = remember(language) {
        com.example.ui.alerts.PrayerAlerts.timeLabel(app, MercyNovenaInvitation.REMIND_HOUR, MercyNovenaInvitation.REMIND_MINUTE, language.code)
    }
    MercyNovenaInvitationCard(
        language = language,
        today = today,
        window = window,
        chosen = chosen,
        novenaTitle = novenaTitle,
        timeLabel = time,
        choiceAvailable = snapshot?.available == true,
        notificationsOff = chosen && !ReminderScheduler.notificationsAvailable(app),
        onRemind = { scope.launch { MercyNovenaInvitation.choose(app, window, store) } },
        onCancel = { scope.launch { MercyNovenaInvitation.cancel(app, store) } },
        onOpenNovena = onOpenNovena,
        onOpenChaplet = onOpenChaplet,
        onPrayBoth = onPrayBoth,
        modifier = modifier
    )
}

@Composable
internal fun MercyNovenaInvitationCard(
    language: AppLanguage,
    today: CalendarDate,
    window: MercyNovenaInvitation.Window,
    chosen: Boolean,
    novenaTitle: String,
    timeLabel: String,
    choiceAvailable: Boolean,
    notificationsOff: Boolean,
    onRemind: () -> Unit,
    onCancel: () -> Unit,
    onOpenNovena: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenChaplet: (() -> Unit)? = null,
    onPrayBoth: (() -> Unit)? = null
) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    val start = feastLabel(window.start.month, window.start.day, language)
    val last = feastLabel(window.lastDay.month, window.lastDay.day, language)
    val phase = MercyNovenaInvitation.phase(today, window)
    Column(modifier.testTag("mercy_invitation")) {
        PrayerSectionHeader(language.mercyTr("Preparación opcional", "Optional preparation", "Preparação opcional"))
        AppCard(Modifier.padding(horizontal = design.spacing.gutter)) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(novenaTitle, style = styles.headline, color = p.textPrimary, modifier = Modifier.semantics { heading() })
                Text(language.mercyTr(
                    "Del Viernes Santo ($start) al sábado ($last), víspera del Domingo de la Divina Misericordia, puedes rezar la Coronilla cada día (Diario de santa Faustina, 796).",
                    "From Good Friday ($start) through Saturday ($last), the eve of Divine Mercy Sunday, you can pray the Chaplet each day (St Faustina’s Diary, 796).",
                    "Da Sexta-feira Santa ($start) até sábado ($last), véspera do Domingo da Divina Misericórdia, você pode rezar o Terço da Divina Misericórdia todos os dias (Diário de Santa Faustina, 796)."
                ), style = styles.body, color = p.textPrimary, modifier = Modifier.testTag("mercy_invitation_window"))
                Text(when (phase) {
                    Phase.BEFORE -> language.mercyTr(
                        "El Viernes Santo, lo primero es la celebración de la Pasión del Señor.",
                        "On Good Friday, the celebration of the Lord's Passion comes first.",
                        "Na Sexta-feira Santa, em primeiro lugar está a celebração da Paixão do Senhor.")
                    Phase.GOOD_FRIDAY -> language.mercyTr(
                        "Hoy es Viernes Santo: lo primero es la celebración de la Pasión del Señor. Si quieres, puedes empezar hoy la novena.",
                        "Today is Good Friday: the celebration of the Lord's Passion comes first. If you wish, you can begin the novena today.",
                        "Hoje é Sexta-feira Santa: em primeiro lugar está a celebração da Paixão do Senhor. Se quiser, pode começar hoje a novena.")
                    Phase.UNDERWAY -> language.mercyTr(
                        "Puedes empezar hoy aunque ya haya pasado el Viernes Santo. Ningún día se marca solo.",
                        "You can still start today even though Good Friday has passed. No day is marked for you.",
                        "Você pode começar hoje mesmo depois da Sexta-feira Santa. Nenhum dia é marcado automaticamente.")
                }, style = styles.body, color = p.textPrimary, modifier = Modifier.testTag("mercy_invitation_phase_${phase.name.lowercase()}"))
                Text(language.mercyTr(
                    "También puedes seguir la novena con una intención distinta cada día (Diario, 1209–1229). Ambas devociones son voluntarias y puedes rezarlas en cualquier momento.",
                    "You can also follow the novena with a different intention each day (Diary, 1209–1229). Both devotions are optional and you can pray them at any time.",
                    "Você também pode acompanhar a novena com uma intenção diferente a cada dia (Diário, 1209–1229). As duas devoções são livres e você pode rezá-las a qualquer momento."
                ), style = styles.footnote, color = p.textSecondary, modifier = Modifier.testTag("mercy_invitation_intentions"))
                // V01: a chosen reminder can be cancelled until it rings, Good Friday morning included.
                if (MercyNovenaInvitation.canRemind(today, window) || (chosen && today == window.start)) {
                    if (chosen) {
                        Text(language.mercyTr(
                            "Te lo recordaremos el Viernes Santo, $start, a las $timeLabel.",
                            "We'll remind you on Good Friday, $start, at $timeLabel.",
                            "Vamos lembrar você na Sexta-feira Santa, $start, às $timeLabel."
                        ), style = styles.callout, color = p.textPrimary, modifier = Modifier.testTag("mercy_invitation_reminder_on"))
                        if (notificationsOff) Text(language.mercyTr(
                            "Las notificaciones de la app están desactivadas: actívalas para recibirlo.",
                            "The app's notifications are off: turn them on to receive it.",
                            "As notificações do app estão desativadas: ative-as para recebê-lo."
                        ), style = styles.footnote, color = p.textSecondary, modifier = Modifier.testTag("mercy_invitation_notifications_off"))
                        AppSecondaryCapsule(
                            label = language.mercyTr("Cancelar recordatorio", "Cancel reminder", "Cancelar lembrete"),
                            onClick = onCancel, enabled = choiceAvailable, fillWidth = true, tag = "mercy_invitation_cancel"
                        )
                    } else {
                        AppSecondaryCapsule(
                            label = language.mercyTr("Recordármelo el Viernes Santo", "Remind me on Good Friday", "Lembrar-me na Sexta-feira Santa"),
                            onClick = onRemind, enabled = choiceAvailable, fillWidth = true, tag = "mercy_invitation_remind"
                        )
                    }
                }
                if (onPrayBoth != null) {
                    AppPrimaryCapsule(
                        label = language.mercyTr("Rezar ambas", "Pray both", "Rezar as duas"),
                        onClick = onPrayBoth,
                        tag = "mercy_invitation_both"
                    )
                }
                if (onOpenChaplet != null) {
                    AppTextButton(
                        language.mercyTr("Rezar la Coronilla", "Pray the Chaplet", "Rezar o Terço"),
                        onOpenChaplet, Modifier.testTag("mercy_invitation_chaplet")
                    )
                }
                AppTextButton(
                    language.mercyTr("Novena con intenciones", "Novena with intentions", "Novena com intenções"),
                    onOpenNovena, Modifier.testTag("mercy_invitation_open")
                )
            }
        }
    }
}

// Resume a personal cycle before suggesting the calendar day. Never fill gaps or reset progress.
internal fun mercyIntentionDay(today: CalendarDate, prayed: Set<Int>): Int {
    val days = 1..9
    if (days.any { it in prayed }) days.firstOrNull { it !in prayed }?.let { return it }
    val start = MercyNovenaInvitation.windowFor(today).start
    return (today.toEpochDay() - start.toEpochDay() + 1).coerceIn(1L, 9L).toInt()
}

// The three local editions already include the written Chaplet. Day seven has an
// extra paragraph in EN/PT, so identify the heading rather than counting lines.
internal fun mercyIntentionText(text: String, language: AppLanguage): String? {
    val heading = language.mercyTr("Coronilla de la Divina Misericordia", "Chaplet of Divine Mercy", "Terço da Divina Misericórdia")
    val marker = "\n\n$heading\n\n"
    return text.substringBefore(marker, "").trimEnd().takeIf { it.isNotBlank() }
}
