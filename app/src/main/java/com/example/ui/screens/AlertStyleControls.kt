package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.models.AppLanguage
import com.example.data.reminders.ReminderStyle
import com.example.ui.alerts.PrayerAlerts
import com.example.ui.design.AppDivider
import com.example.ui.design.AppListGroup
import com.example.ui.design.AppPrimaryCapsule
import com.example.ui.design.AppSecondaryCapsule
import com.example.ui.design.AppSheet
import com.example.ui.design.AppTextButton
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles

/**
 * What happens without «Mostrar sobre otras apps», as the phone is set now; null when the window can open. Said wherever
 * the person turns a full-screen notice on or tries one.
 */
internal fun withoutWindowNote(context: android.content.Context, lang: AppLanguage): String? = when {
    PrayerAlerts.canDrawOverlays(context) -> null
    !PrayerAlerts.canNotify(context) -> lang.pick3(
        "Sin ese permiso y con las notificaciones desactivadas, no puede llegar ningún aviso.",
        "Without that permission and with notifications off, no notice can arrive.",
        "Sem essa permissão e com as notificações desativadas, nenhum aviso pode chegar.")
    !PrayerAlerts.canUseFullScreenIntent(context) -> lang.pick3(
        "Sin él, el aviso llega como una notificación normal.",
        "Without it, the notice arrives as an ordinary notification.",
        "Sem ela, o aviso chega como uma notificação comum.")
    else -> lang.pick3(
        "Sin él, el aviso ocupa la pantalla solo cuando el teléfono está bloqueado; si no, llega como notificación.",
        "Without it, the notice fills the screen only when the phone is locked; otherwise it arrives as a notification.",
        "Sem ela, o aviso ocupa a tela só quando o celular está bloqueado; caso contrário, chega como notificação.")
}

/** The answer to a try that opened no window; null when it did. */
internal fun tryAnswer(context: android.content.Context, lang: AppLanguage, shown: PrayerAlerts.Shown?): String? =
    if (shown == PrayerAlerts.Shown.WINDOW) null
    else if (PrayerAlerts.canDrawOverlays(context)) {
        if (shown == PrayerAlerts.Shown.FULL_SCREEN_NOTIFICATION) lang.pick3("La ventana no se abrió. El aviso está entre las notificaciones.",
            "The window did not open. The notice is among the notifications.", "A janela não abriu. O aviso está entre as notificações.")
        else lang.pick3("No se pudo mostrar el aviso.", "The notice could not be shown.", "Não foi possível mostrar o aviso.")
    } else lang.pick3("Falta el permiso «Mostrar sobre otras apps». ", "The “Display over other apps” permission is missing. ",
        "Falta a permissão “Sobrepor a outros apps”. ") + withoutWindowNote(context, lang).orEmpty()

/** [tryAnswer] under the button that was touched: a message on the page would stay hidden behind the open sheet. */
@Composable
internal fun TryAnswer(answer: String?) {
    if (answer != null) Text(answer, style = LocalAppTextStyles.current.footnote, color = LocalAppDesign.current.palette.textPrimary,
        modifier = Modifier.padding(top = 10.dp).semantics { liveRegion = LiveRegionMode.Polite }.testTag("try_answer"))
}

/** The word a reminder row adds to its subtitle when it arrives as a full-screen window. */
internal fun intrusiveStyleLabel(lang: AppLanguage): String =
    lang.pick3("Pantalla completa", "Full screen", "Tela cheia")

/**
 * «Estilo del aviso»: discreet (the ordinary notification) or intrusive (a full-screen window), as radio rows in a
 * list group, the same pattern as the Friday penance choice. Laid out at full width with the group's own gutter, so
 * callers place it outside their padded column. [onSelect] saves at once.
 */
@Composable
internal fun AlertStyleChoice(
    lang: AppLanguage,
    style: ReminderStyle,
    onSelect: (ReminderStyle) -> Unit,
    modifier: Modifier = Modifier,
) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    Column(modifier.fillMaxWidth().testTag("alert_style_choice")) {
        Text(
            lang.pick3("Estilo del aviso", "Alert style", "Estilo do aviso"),
            style = styles.footnote, color = p.textSecondary,
            modifier = Modifier.padding(horizontal = design.spacing.gutter).padding(bottom = 8.dp)
        )
        val options = listOf(
            ReminderStyle.DISCREET to lang.pick3("Discreto · notificación", "Discreet · notification", "Discreto · notificação"),
            ReminderStyle.INTRUSIVE to lang.pick3("Pantalla completa · ventana", "Full screen · window", "Tela cheia · janela")
        )
        AppListGroup(Modifier.selectableGroup()) {
            options.forEachIndexed { index, (option, label) ->
                if (index > 0) AppDivider()
                val chosen = style == option
                Row(
                    Modifier.fillMaxWidth()
                        .selectable(selected = chosen, role = Role.RadioButton, onClick = { if (!chosen) onSelect(option) })
                        .testTag("alert_style_${option.id}")
                        .heightIn(min = 48.dp).padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(label, style = styles.body, color = p.textPrimary, modifier = Modifier.weight(1f))
                    RadioButton(chosen, onClick = null, colors = RadioButtonDefaults.colors(
                        selectedColor = p.accent, unselectedColor = p.textSecondary
                    ))
                }
            }
        }
        Text(
            lang.pick3(
                "A pantalla completa, una ventana con la oración tapa todo hasta que la cierras.",
                "Full screen shows a window with the prayer over everything until you close it.",
                "Em tela cheia, uma janela com a oração cobre tudo até você fechá-la."
            ),
            style = styles.footnote, color = p.textSecondary,
            modifier = Modifier.padding(horizontal = design.spacing.gutter + 18.dp).padding(top = 8.dp)
        )
    }
}

/**
 * Explains why the full-screen window needs «Mostrar sobre otras apps» and opens that setting. It says what
 * happens without it, as the phone is set ([withoutWindowNote]). Closes by itself when the person
 * comes back with the permission granted. On Android 14+, when full-screen notifications are also denied, a second
 * button opens that setting.
 */
@Composable
internal fun OverlayPermissionSheet(lang: AppLanguage, onDismiss: () -> Unit) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    val context = LocalContext.current
    var resumes by remember { mutableIntStateOf(0) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_RESUME) resumes++ }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    var sentToSettings by remember { mutableStateOf(false) }
    val overlayGranted = remember(resumes) { PrayerAlerts.canDrawOverlays(context) }
    val fullScreenGranted = remember(resumes) { PrayerAlerts.canUseFullScreenIntent(context) }
    LaunchedEffect(overlayGranted, sentToSettings) { if (sentToSettings && overlayGranted) onDismiss() }
    AppSheet(onDismiss = onDismiss, tag = "overlay_permission_sheet",
        title = lang.pick3("Mostrar sobre otras apps", "Display over other apps", "Sobrepor a outros apps")) {
        Column(Modifier.padding(horizontal = design.spacing.gutter)) {
            Text(
                lang.pick3(
                    "Para que la ventana de oración aparezca encima de todo, Android necesita el permiso «Mostrar sobre otras apps». ",
                    "For the prayer window to appear over everything, Android needs the “Display over other apps” permission. ",
                    "Para que a janela de oração apareça por cima de tudo, o Android precisa da permissão “Sobrepor a outros apps”. "
                ) + remember(resumes, lang) { withoutWindowNote(context, lang) }.orEmpty(),
                style = styles.subhead, color = p.textSecondary,
                modifier = Modifier.testTag("overlay_permission_note")
            )
            Spacer(Modifier.height(18.dp))
            AppPrimaryCapsule(
                label = lang.pick3("Abrir ajustes", "Open settings", "Abrir configurações"),
                onClick = {
                    sentToSettings = true
                    runCatching {
                        context.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:" + context.packageName)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    }
                },
                tag = "overlay_permission_open"
            )
            if (!fullScreenGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                Spacer(Modifier.height(10.dp))
                AppSecondaryCapsule(
                    label = lang.pick3("Permitir pantalla completa", "Allow full screen", "Permitir tela cheia"),
                    onClick = {
                        runCatching {
                            context.startActivity(Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT,
                                Uri.parse("package:" + context.packageName)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                        }
                    },
                    fillWidth = true,
                    tag = "full_screen_permission_open"
                )
            }
            AppTextButton(
                label = lang.pick3("Ahora no", "Not now", "Agora não"),
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth().testTag("overlay_permission_later")
            )
            Spacer(Modifier.height(4.dp))
        }
    }
}
