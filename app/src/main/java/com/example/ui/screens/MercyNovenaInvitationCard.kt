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
    modifier: Modifier = Modifier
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
    modifier: Modifier = Modifier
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
                    "Según el Diario de santa Faustina (n. 1209), va del Viernes Santo, $start, al sábado, $last, víspera del Domingo de la Divina Misericordia.",
                    "According to St Faustina's Diary (no. 1209), it runs from Good Friday, $start, to Saturday, $last, the eve of Divine Mercy Sunday.",
                    "Segundo o Diário de santa Faustina (n. 1209), vai da Sexta-feira Santa, $start, ao sábado, $last, véspera do Domingo da Divina Misericórdia."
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
                        "Comenzó el Viernes Santo. Si quieres, puedes empezarla hoy: ningún día se marca solo.",
                        "It began on Good Friday. If you wish, you can begin it today: no day is marked for you.",
                        "Começou na Sexta-feira Santa. Se quiser, pode começá-la hoje: nenhum dia é marcado sozinho.")
                }, style = styles.body, color = p.textPrimary, modifier = Modifier.testTag("mercy_invitation_phase_${phase.name.lowercase()}"))
                Text(language.mercyTr(
                    "Es una devoción privada y voluntaria, no una fiesta ni un precepto, y puedes rezarla en cualquier otro momento.",
                    "It is a private, voluntary devotion, not a feast or a precept, and you may pray it at any other time.",
                    "É uma devoção particular e voluntária, não uma festa nem um preceito, e você pode rezá-la em qualquer outro momento."
                ), style = styles.footnote, color = p.textSecondary)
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
                AppTextButton(
                    language.mercyTr("Abrir la novena", "Open the novena", "Abrir a novena"),
                    onOpenNovena, Modifier.testTag("mercy_invitation_open")
                )
            }
        }
    }
}
