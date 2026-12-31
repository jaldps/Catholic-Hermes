package com.example.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.data.models.AppLanguage
import com.example.data.notices.NoticeScheduler
import com.example.data.notices.NoticeStore
import com.example.data.notices.NoticeType
import com.example.data.persistence.PersonalDataCommands
import com.example.data.reminders.ReminderCatalog
import com.example.data.reminders.ReminderScheduler
import com.example.data.reminders.ReminderStore
import com.example.data.reminders.ReminderStyle
import com.example.ui.alerts.PrayerAlerts
import com.example.ui.design.AppGroupedRow
import com.example.ui.design.AppIconSlot
import com.example.ui.design.AppIcons
import com.example.ui.design.AppSecondaryCapsule
import com.example.ui.design.AppSheet
import com.example.ui.design.AppSwitch
import com.example.ui.design.GroupPosition
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles
import kotlinx.coroutines.withTimeout

/**
 * One devotion that may take the whole screen: the daily chaplet reminder or a notice. Both keep their switch, their
 * time and their style in the same store; this only reads them side by side.
 */
private data class FullScreenItem(
    val id: String,
    val title: String,
    val icon: AppIconSlot,
    val notice: NoticeType?,
    val enabled: Boolean,
    val style: ReminderStyle,
    val time: String,
    val cadence: String?,
) {
    /** On here means both things: the notice is on, and it comes as a window. */
    val on: Boolean get() = enabled && style == ReminderStyle.INTRUSIVE
}

@Composable
private fun rememberFullScreenItems(lang: AppLanguage, reminders: ReminderStore, notices: NoticeStore): List<FullScreenItem>? {
    val is24h = com.example.ui.components.rememberClock24Hour()
    val prefs by reminders.reminders.collectAsState(initial = null)
    val styles by reminders.styles.collectAsState(initial = null)
    val noticeStyles by reminders.noticeStyles.collectAsState(initial = null)
    val settings by notices.settings.collectAsState(initial = null)
    val failed by reminders.readFailure.collectAsState()
    val chosen = settings?.takeIf { it.available && !failed } ?: return null
    val chaplet = prefs?.get(CHAPLET) ?: return null
    val chapletStyle = styles?.get(CHAPLET) ?: return null
    val byNotice = noticeStyles ?: return null
    fun notice(type: NoticeType, title: String, icon: AppIconSlot, cadence: String?) = chosen.pref(type).let { pref ->
        FullScreenItem(type.id, title, icon, type, pref.enabled, byNotice[type.id] ?: ReminderStyle.DISCREET,
            clock(pref.hour, pref.minute, is24h, lang), cadence)
    }
    return listOf(
        FullScreenItem(CHAPLET, lang.pick3("Coronilla de la Misericordia", "Divine Mercy Chaplet", "Terço da Misericórdia"),
            AppIconSlot.PRAYERS, null, chaplet.enabled, chapletStyle, clock(chaplet.hour, chaplet.minute, is24h, lang), null),
        notice(NoticeType.MASS_TODAY, noticeTitle(NoticeType.MASS_TODAY, lang), AppIconSlot.BIBLE, massDaysLabel(chosen.massDays, lang)),
        notice(NoticeType.NOVENA_DAY, lang.pick3("Tu novena", "Your novena", "Sua novena"), AppIconSlot.PRAYERS,
            lang.pick3("Si hay una en curso", "While one is in progress", "Se houver uma em curso")),
        notice(NoticeType.ROSARY_EVENING, lang.pick3("Santo Rosario", "Holy Rosary", "Santo Terço"), AppIconSlot.ROSARY, null),
    )
}

private const val CHAPLET = "coronilla"

/** «Avisos a pantalla completa»: one row that says how many are on and opens the sheet that chooses them. */
@Composable
internal fun FullScreenNoticesRow(
    lang: AppLanguage,
    onFirstEnable: () -> Unit,
    onSaved: (String) -> Unit,
) {
    val app = LocalContext.current.applicationContext
    val reminders = remember(app) { ReminderStore(app) }
    val notices = remember(app) { NoticeStore(app) }
    val items = rememberFullScreenItems(lang, reminders, notices)
    var open by rememberSaveable { mutableStateOf(false) }
    var overlayExplainer by rememberSaveable { mutableStateOf(false) }
    val on = items?.filter { it.on }.orEmpty()
    AppGroupedRow(
        title = lang.pick3("Avisos a pantalla completa", "Full-screen notices", "Avisos em tela cheia"),
        subtitle = when {
            items == null -> null
            on.isEmpty() -> lang.pick3("Coronilla, Misa, novena y Rosario", "Chaplet, Mass, novena and Rosary", "Terço da Misericórdia, Missa, novena e Terço")
            else -> on.joinToString(" · ") { it.title }
        },
        leadingIcon = AppIcons.pair(AppIconSlot.REMINDERS).first,
        onClick = { open = true },
        clickLabel = lang.pick3("Elegir avisos", "Choose notices", "Escolher avisos"),
        position = GroupPosition.Single,
        tag = "full_screen_notices",
    )

    if (open && items != null) FullScreenNoticesSheet(lang, items, onDismiss = { open = false }, onToggle = { item, enabled ->
        if (enabled) onFirstEnable()
        if (enabled && !PrayerAlerts.canDrawOverlays(app)) overlayExplainer = true
        PersonalDataCommands.submit("reminders") {
            // Off keeps the notice as an ordinary notification: only the window goes away.
            val style = if (enabled) ReminderStyle.INTRUSIVE else ReminderStyle.DISCREET
            if (item.notice == null) {
                reminders.setStyle(item.id, style)
                if (enabled) reminders.setEnabled(item.id, true)
                withTimeout(10_000) { ReminderScheduler.scheduleEnabled(app, lang.code, reminders) }
            } else {
                reminders.setNoticeStyle(item.id, style)
                if (enabled) notices.setEnabled(item.notice, true)
                withTimeout(10_000) { NoticeScheduler.scheduleEnabled(app, notices) }
            }
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                onSaved(lang.pick3("Aviso actualizado.", "Notice updated.", "Aviso atualizado."))
            }
        }
    })
    if (overlayExplainer) OverlayPermissionSheet(lang) { overlayExplainer = false }
}

@Composable
private fun FullScreenNoticesSheet(
    lang: AppLanguage,
    items: List<FullScreenItem>,
    onDismiss: () -> Unit,
    onToggle: (FullScreenItem, Boolean) -> Unit,
) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    val app = LocalContext.current.applicationContext
    AppSheet(onDismiss = onDismiss, tag = "full_screen_sheet",
        title = lang.pick3("Avisos a pantalla completa", "Full-screen notices", "Avisos em tela cheia")) {
        Text(
            lang.pick3(
                "A su hora, la oración ocupa toda la pantalla hasta que la cierras, también con el teléfono bloqueado. Elige cuáles.",
                "At its time, the prayer fills the screen until you close it, even when the phone is locked. Choose which ones.",
                "Na hora certa, a oração ocupa toda a tela até você fechá-la, também com o celular bloqueado. Escolha quais."
            ),
            style = styles.subhead, color = p.textSecondary,
            modifier = Modifier.padding(horizontal = design.spacing.gutter).padding(bottom = 14.dp)
        )
        Column {
            items.forEachIndexed { i, item ->
                AppGroupedRow(
                    title = item.title,
                    subtitle = listOfNotNull(
                        item.time, item.cadence,
                        if (item.enabled && !item.on) lang.pick3("ahora, notificación", "now a notification", "agora, notificação") else null
                    ).joinToString(" · "),
                    position = groupPosition(i, items.size),
                    leadingIcon = AppIcons.pair(item.icon).first,
                    onClick = { onToggle(item, !item.on) },
                    tag = "full_screen_${item.id}",
                    checked = item.on,
                    trailing = { AppSwitch(item.on, onCheckedChange = null) }
                )
            }
        }
        Column(Modifier.padding(horizontal = design.spacing.gutter)) {
            Spacer(Modifier.height(8.dp))
            Text(
                lang.pick3(
                    "Si apagas uno, sigue llegando como notificación. La hora se cambia tocando su nombre en Recordatorios.",
                    "If you turn one off, it still arrives as a notification. Change its time by tapping its name in Reminders.",
                    "Se você desligar um, ele continua chegando como notificação. Para mudar a hora, toque no nome em Lembretes."
                ),
                style = styles.footnote, color = p.textSecondary
            )
            Spacer(Modifier.height(18.dp))
            // The first one that is on, or the chaplet, so the person sees what they are choosing.
            val sample = items.firstOrNull { it.on } ?: items.first()
            AppSecondaryCapsule(
                label = lang.pick3("Ver un ejemplo", "See an example", "Ver um exemplo"),
                onClick = {
                    runCatching {
                        if (sample.notice == null) {
                            val reminder = requireNotNull(ReminderCatalog.byId(sample.id))
                            PrayerAlerts.present(app, sample.id, reminder.title(lang.code), sample.time, reminder.body(lang.code), lang.code)
                        } else {
                            val message = noticeExample(sample.notice, lang)
                            PrayerAlerts.present(app, sample.id, message?.title ?: sample.title, sample.time,
                                message?.body.orEmpty(), lang.code,
                                openId = NoticeScheduler.openId(sample.id, message?.action ?: "HOME"),
                                notificationId = "notice_${sample.id}".hashCode())
                        }
                    }
                },
                fillWidth = true,
                tag = "full_screen_try"
            )
            Spacer(Modifier.height(12.dp))
        }
    }
}
