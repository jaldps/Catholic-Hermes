package com.example.ui.screens

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.AlarmOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.models.AppLanguage
import com.example.data.reminders.DevotionReminder
import com.example.data.reminders.GoogleCalendarSync
import com.example.data.reminders.NovenaState
import com.example.data.reminders.ReminderCatalog
import com.example.data.reminders.ReminderPref
import com.example.data.reminders.ReminderScheduler
import com.example.data.reminders.ReminderStore
import com.example.data.reminders.ReminderStyle
import com.example.ui.alerts.PrayerAlerts
import com.example.data.repository.CatholicDataRepository
import com.example.ui.design.AppBackHandler
import com.example.ui.design.appWindowSize
import com.example.ui.design.appIsLandscapePhone
import com.example.ui.design.AppPageLayout
import com.example.ui.design.AppPageKind
import com.example.ui.design.AppBanner
import com.example.ui.design.AppConfirmDialog
import com.example.ui.design.AppDetailHeader
import com.example.ui.design.AppEdgeToEdge
import com.example.ui.design.AppEmptyState
import com.example.ui.design.AppInlineTitle
import com.example.ui.design.AppIconSlot
import com.example.ui.design.AppIcons
import com.example.ui.design.AppGroupedRow
import com.example.ui.design.AppSectionHeader
import com.example.ui.design.GroupPosition
import com.example.ui.design.AppListGroup
import com.example.ui.design.AppListRow
import com.example.ui.design.AppPrimaryCapsule
import com.example.ui.design.AppSecondaryCapsule
import com.example.ui.design.AppSheet
import com.example.ui.design.AppSwitch
import com.example.ui.design.lumenGlass
import com.example.ui.design.lumenPress
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalTime

/**
 * Prayer reminders, iOS Settings grade: the Angelus art at the top, one
 * glass group of daily reminders sorted by time (large time, title, green
 * switch), a sheet per reminder (time wheel, notification preview, Google
 * Calendar), the active 9-day novena, and a test notification.
 *
 * Persistence is [ReminderStore] (DataStore, on device only). Toggling flips
 * the stored preference and (re)schedules or cancels the exact daily alarm
 * through [ReminderScheduler]; the first ON asks for POST_NOTIFICATIONS on
 * Android 13+. "Choose calendar" writes one daily recurring event via
 * CalendarContract ([GoogleCalendarSync]) after READ/WRITE_CALENDAR, and a
 * second tap updates that event instead of adding a duplicate.
 */
@Composable
fun RemindersScreen(
    repository: CatholicDataRepository,
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier,
    focusNotice: com.example.data.notices.NoticeType? = null,
) {
    val insets = AppEdgeToEdge()
    AppBackHandler { onBack() }
    val lang by repository.currentLanguage.collectAsState()
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    val context = LocalContext.current
    val app = context.applicationContext
    val scope = rememberCoroutineScope()
    val languageCode = lang.code
    val is24h = com.example.ui.components.rememberClock24Hour()

    val store = remember(app) { ReminderStore(app) }
    val prefs by store.reminders.collectAsState(initial = null)
    val readFailure by store.readFailure.collectAsState()
    val schedulingError by ReminderScheduler.schedulingError.collectAsState()
    val novenaState by produceState<Pair<Boolean, NovenaState?>>(false to null, store) {
        store.novena.collect { value = true to it }
    }
    val calendarEvents by store.calendarEvents.collectAsState(initial = emptyMap())
    val reminderStyles by store.styles.collectAsState(initial = emptyMap())
    var overlayExplainer by rememberSaveable { mutableStateOf(false) }

    val title = lang.pick3("Recordatorios", "Reminders", "Lembretes")
    val fullTitle = lang.pick3("Recordatorios de oración", "Prayer reminders", "Lembretes de oração")
    AppInlineTitle(title)

    var toast by remember { mutableStateOf<String?>(null) }
    // Kept by id so the open reminder sheet survives turning the phone.
    var sheetForId by rememberSaveable { mutableStateOf<String?>(null) }
    val sheetFor = remember(sheetForId) { sheetForId?.let { id -> ReminderCatalog.DEFAULTS.firstOrNull { it.id == id } } }
    var gcalPending by remember { mutableStateOf<DevotionReminder?>(null) }
    var calendarRequest by remember {mutableStateOf<Triple<DevotionReminder,Int,Int>?>(null)}
    var gcalError by remember { mutableStateOf<Pair<DevotionReminder, String>?>(null) }
    var novenaName by rememberSaveable { mutableStateOf("") }

    // Reminders that are ON by default must really be scheduled; idempotent.
    LaunchedEffect(languageCode) {
        withContext(Dispatchers.IO) { runCatching { ReminderScheduler.scheduleEnabled(app, languageCode, store) } }
    }

    // ---- permissions, re-checked on every resume (returning from Settings).
    var permissionTick by remember { mutableIntStateOf(0) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle, languageCode) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                permissionTick++
                ReminderScheduler.rescheduleAll(app,languageCode)
            }
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    fun hasNotificationPermission(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    fun hasExactAlarmPermission(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val alarms = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return alarms.canScheduleExactAlarms()
    }
    fun hasCalendarPermissions(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALENDAR) == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_CALENDAR) == PackageManager.PERMISSION_GRANTED
    val notificationGranted = remember(permissionTick) { reminderNotificationsAllowed(context) }
    val exactAlarmGranted = remember(permissionTick) { hasExactAlarmPermission() }

    fun timeOf(r: DevotionReminder): Pair<Int, Int> {
        val pref = prefs?.get(r.id)
        return (pref?.hour ?: r.defaultHour) to (pref?.minute ?: r.defaultMinute)
    }

    fun syncToCalendar(reminder: DevotionReminder, hour: Int, minute: Int) {
        calendarRequest=Triple(reminder,hour,minute)
        gcalPending=null
    }

    val notificationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { permissionTick++ }
    val calendarLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { granted ->
        val pending = gcalPending
        if (pending != null && granted[Manifest.permission.READ_CALENDAR] == true && granted[Manifest.permission.WRITE_CALENDAR] == true) {
            val (h, m) = timeOf(pending)
            syncToCalendar(pending, h, m)
        } else if (pending != null) {
            gcalError = pending to lang.pick3(
                "Se necesita permiso de calendario para añadir «${pending.title(languageCode)}».",
                "Calendar permission is needed to add “${pending.title(languageCode)}”.",
                "É necessária a permissão de calendário para adicionar “${pending.title(languageCode)}”."
            )
        }
    }

    fun onAddToCalendar(reminder: DevotionReminder, hour: Int, minute: Int) {
        if (readFailure) return
        if (hasCalendarPermissions()) {
            syncToCalendar(reminder, hour, minute)
        } else {
            gcalPending = reminder
            calendarLauncher.launch(arrayOf(Manifest.permission.READ_CALENDAR, Manifest.permission.WRITE_CALENDAR))
        }
    }

    fun onToggle(reminder: DevotionReminder, enabled: Boolean) {
        if (readFailure) return
        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission()) {
            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        com.example.data.persistence.PersonalDataCommands.submit("reminders") {
            store.setEnabled(reminder.id,enabled)
            withTimeout(10_000) { ReminderScheduler.scheduleEnabled(app,languageCode,store) }
            withContext(Dispatchers.Main) {
                toast = lang.pick3("Recordatorio actualizado.","Reminder updated.","Lembrete atualizado.")
            }
        }
    }

    fun saveTime(reminder: DevotionReminder, hour: Int, minute: Int) {
        if (readFailure) return
        com.example.data.persistence.PersonalDataCommands.submit("reminders") {
            store.setTime(reminder.id,hour,minute)
            withTimeout(10_000) { ReminderScheduler.scheduleEnabled(app,languageCode,store) }
            withContext(Dispatchers.Main) {
                toast = lang.pick3("Horario actualizado.","Time updated.","Horário atualizado.")
            }
        }
    }

    val sorted = remember(prefs) {
        ReminderCatalog.DEFAULTS.sortedBy { r ->
            val pref = prefs?.get(r.id)
            (pref?.hour ?: r.defaultHour) * 60 + (pref?.minute ?: r.defaultMinute)
        }
    }
    val enabledCount = prefs?.values?.count { it.enabled }
    val noRemindersEnabled = prefs != null && !readFailure && prefs!!.values.none { it.enabled }
    val next = remember(prefs) { prefs?.let { nextReminder(it) } }
    val summary = when {
        readFailure -> lang.pick3("Recordatorios no disponibles", "Reminders unavailable", "Lembretes indisponíveis")
        enabledCount == null -> null
        enabledCount == 0 -> lang.pick3("Ningún recordatorio programado", "No reminders scheduled", "Nenhum lembrete agendado")
        !notificationGranted -> reminderCountLabel(enabledCount, false, lang) + " · " + reminderPermissionHint(lang)
        else -> {
            val active = reminderCountLabel(enabledCount, true, lang)
            if (next != null) {
                val (r, t) = next
                "$active · " + lang.pick3("Próximo: ", "Next: ", "Próximo: ") +
                    shortTitle(r, languageCode) + ", " + clock(t.hour, t.minute, is24h, lang)
            } else active
        }
    }

    val fullScreenNotices: @Composable () -> Unit = {
        FullScreenNoticesRow(
            lang = lang,
            onFirstEnable = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission()) {
                    notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            },
            onSaved = { toast = it }
        )
    }
    // Entering from a tracked devotion places its own notice first, without
    // creating another setting or losing access to the remaining notices.
    val noticeContent: @Composable () -> Unit = {
        NoticeSettingsSection(
            lang = lang,
            onFirstEnable = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission()) {
                    notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            },
            onSaved = { toast = it },
            focusType = focusNotice
        )
    }
    if (appIsLandscapePhone() && focusNotice != null) {
        AppPageLayout(kind = AppPageKind.Hub, header = {
            AppDetailHeader(title = title, assetPath = "heroes/lumen/angelus.jpg", titleTag = "reminders_title")
        }) { header ->
            LazyColumn(Modifier.fillMaxSize().testTag("reminders_screen"),
                contentPadding = PaddingValues(bottom = insets.calculateBottomPadding() + 24.dp)) {
                item("reminders_header") { header() }
                item("notices") { noticeContent() }
                item("notice_feedback") {
                    com.example.ui.components.SaveFailureNotice("reminders", lang)
                    toast?.let { Text(it, style = styles.footnote, color = p.textSecondary) }
                }
            }
        }
        LaunchedEffect(toast) { if (toast != null) { delay(2600); toast = null } }
        return
    }
    if (appIsLandscapePhone()) {
        val twoColumns = appWindowSize().width >= 891.dp
        AppPageLayout(
            kind = AppPageKind.Hub,
            header = {
                AppDetailHeader(title = title, assetPath = "heroes/lumen/angelus.jpg", meta = summary,
                    titleTag = "reminders_title")
            },
            supporting = {
                Column(Modifier.fillMaxWidth().padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    com.example.ui.components.SaveFailureNotice("reminders", lang)
                    com.example.ui.components.SaveFailureNotice("calendar-sync", lang)
                    fullScreenNotices()
                    if (!notificationGranted || !exactAlarmGranted) {
                        AppBanner(lang.pick3("Permisos pendientes", "Permissions pending", "Permissões pendentes"),
                            lang.pick3("Activa notificaciones y alarmas exactas.", "Turn on notifications and exact alarms.", "Ative notificações e alarmes exatos."),
                            modifier = Modifier.testTag("permissions_status"))
                    }
                }
            },
            content = {
                LazyVerticalGrid(
                    columns = if (twoColumns) GridCells.Fixed(2) else GridCells.Fixed(1),
                    modifier = Modifier.fillMaxSize().testTag("reminders_list"),
                    contentPadding = PaddingValues(horizontal = design.spacing.gutter, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    sorted.forEach { reminder ->
                        val pref = prefs?.get(reminder.id)
                        val (hour, minute) = timeOf(reminder)
                        item(key = reminder.id) {
                            LandscapeReminderRow(
                                reminder = reminder, languageCode = languageCode,
                                time = clock(hour, minute, is24h, lang),
                                enabled = pref?.enabled ?: false,
                                loaded = prefs != null && !readFailure,
                                inCalendar = reminder.id in calendarEvents,
                                intrusive = reminderStyles[reminder.id] == ReminderStyle.INTRUSIVE,
                                lang = lang,
                                onOpen = { if (!readFailure) sheetForId = reminder.id },
                                onToggle = { onToggle(reminder, it) },
                                showDivider = false
                            )
                        }
                    }
                }
            }
        )
        return
    }

    Box(modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().testTag("reminders_screen"),
            contentPadding = PaddingValues(bottom = insets.calculateBottomPadding() + 24.dp)
        ) {
            item(key = "reminders_header") {
                Box(Modifier.semantics { contentDescription = fullTitle }) {
                    AppDetailHeader(
                        title = title,
                        assetPath = "heroes/lumen/angelus.jpg",
                        meta = summary,
                        titleTag = "reminders_title"
                    )
                }
            }
            if (focusNotice != null) item(key = "notices") { noticeContent() }

            item(key = "reminder_write_status") {
                com.example.ui.components.SaveFailureNotice("reminders",lang)
                com.example.ui.components.SaveFailureNotice("calendar-sync",lang)
            }
            if (readFailure || schedulingError) item(key = "reminder_read_error") {
                Column(Modifier.padding(horizontal = design.spacing.gutter, vertical = 12.dp)) {
                    Text(lang.pick3("No se pudieron aplicar los recordatorios. Reintenta antes de confiar en su programación.",
                        "Could not apply reminders. Retry before relying on the schedule.",
                        "Não foi possível aplicar os lembretes. Tente novamente antes de confiar na programação."),style=styles.body,color=p.textPrimary)
                    AppSecondaryCapsule(lang.pick3("Reintentar","Retry","Tentar novamente"),{
                        store.retryRead()
                        ReminderScheduler.rescheduleAll(app,languageCode)
                    })
                }
            }

            if (!notificationGranted || !exactAlarmGranted) {
                item(key = "permissions_status") {
                    Column(
                        Modifier
                            .padding(horizontal = design.spacing.gutter)
                            .padding(bottom = design.spacing.sectionGap - 8.dp)
                            .lumenGlass(design.shapes.listGroup)
                            .testTag("reminders_status")
                    ) {
                        if (!notificationGranted) {
                            PermissionRow(
                                icon = Icons.Outlined.NotificationsOff,
                                title = lang.pick3("Notificaciones desactivadas", "Notifications are off", "Notificações desativadas"),
                                body = lang.pick3(
                                    "Los recordatorios no se verán hasta que las actives.",
                                    "Reminders won't be visible until you allow them.",
                                    "Os lembretes não serão visíveis até você permitir."
                                ),
                                action = lang.pick3("Activar", "Allow", "Ativar"),
                                actionDescription = lang.pick3("Abrir ajustes de notificaciones", "Open notification settings", "Abrir configurações de notificações"),
                                tag = "reminders_open_notification_settings",
                                onAction = {
                                    runCatching {
                                        context.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                        })
                                    }
                                }
                            )
                        }
                        if (!notificationGranted && !exactAlarmGranted) {
                            Box(Modifier.fillMaxWidth().padding(start = 56.dp).height(0.5.dp).background(p.separator))
                        }
                        if (!exactAlarmGranted) {
                            PermissionRow(
                                icon = Icons.Outlined.AlarmOff,
                                title = lang.pick3("Alarmas exactas desactivadas", "Exact alarms are off", "Alarmes exatos desativados"),
                                body = lang.pick3(
                                    "El sistema no permite alarmas exactas: la hora puede retrasarse.",
                                    "Exact alarms aren't allowed: the time may drift.",
                                    "Alarmes exatos não são permitidos: o horário pode atrasar."
                                ),
                                action = lang.pick3("Permitir", "Allow", "Permitir"),
                                actionDescription = lang.pick3("Permitir alarmas exactas", "Allow exact alarms", "Permitir alarmes exatos"),
                                tag = "reminders_allow_exact_alarms",
                                primary = notificationGranted,
                                onAction = {
                                    runCatching {
                                        context.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                            data = Uri.parse("package:" + context.packageName)
                                        })
                                    }
                                }
                            )
                        }
                    }
                }
            }

            item(key = "full_screen_notices") {
                Column {
                    fullScreenNotices()
                    Spacer(Modifier.height(design.spacing.sectionGap - 8.dp))
                }
            }

            item(key = "reminders_list_header") {
                SectionTitle(lang.pick3("Recordatorios diarios", "Daily reminders", "Lembretes diários"))
            }
            if (noRemindersEnabled) item(key = "reminders_empty") {
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AppEmptyState(
                        title = lang.pick3("Aún no tienes recordatorios", "No reminders yet", "Ainda não há lembretes"),
                        body = lang.pick3(
                            "Elige una hora para rezar y te avisaremos.",
                            "Pick a time to pray and we'll remind you.",
                            "Escolha uma hora para rezar e avisaremos você."
                        ),
                        modifier = Modifier.testTag("reminders_empty")
                    )
                }
            }
            item(key = "reminders_list") {
                Column(Modifier.testTag("reminders_list")) {
                    sorted.forEachIndexed { i, reminder ->
                        val pref = prefs?.get(reminder.id)
                        val (hour, minute) = timeOf(reminder)
                        ReminderRow(
                            reminder = reminder,
                            languageCode = languageCode,
                            time = clock(hour, minute, is24h, lang),
                            enabled = pref?.enabled ?: false,
                            loaded = prefs != null && !readFailure,
                            inCalendar = reminder.id in calendarEvents,
                            intrusive = reminderStyles[reminder.id] == ReminderStyle.INTRUSIVE,
                            lang = lang,
                            onOpen = { if (!readFailure) sheetForId = reminder.id },
                            onToggle = { onToggle(reminder, it) },
                            position = groupPosition(i, sorted.size)
                        )
                    }
                }
                Footnote(lang.pick3(
                    "Toca un recordatorio para cambiar la hora o añadirlo a tu calendario.",
                    "Tap a reminder to change its time or add it to your calendar.",
                    "Toque num lembrete para mudar o horário ou adicioná-lo ao seu calendário."
                ))
            }

            // Liturgical notices (T-032): Tiempo litúrgico · Fiestas · Recordatorios, all OFF until turned on.
            if (focusNotice == null) item(key = "notices") { noticeContent() }

            item(key = "novena") {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "Novena" }
                        .testTag("novena_section")
                ) {
                    SectionTitle("Novena")
                    val (loaded, active) = novenaState
                    if (loaded && active != null) {
                        ActiveNovena(active, lang, onFinish = { com.example.data.persistence.PersonalDataCommands.submit("reminders") { store.clearNovena() } })
                    } else if (loaded) {
                        Column(Modifier.padding(horizontal = design.spacing.gutter)) {
                            GlassField(
                                value = novenaName,
                                onValueChange = { novenaName = it },
                                placeholder = lang.pick3("Nombre de la novena", "Novena name", "Nome da novena"),
                                tag = "novena_name",
                                singleLine = true
                            )
                            Spacer(Modifier.height(12.dp))
                            AppPrimaryCapsule(
                                label = lang.pick3("Iniciar novena", "Start novena", "Iniciar novena"),
                                onClick = {
                                    val name = novenaName.trim()
                                    if (name.isNotEmpty() && !readFailure) com.example.data.persistence.PersonalDataCommands.submit("reminders") { store.startNovena(name); withContext(Dispatchers.Main) { novenaName = "" } }
                                },
                                enabled = novenaName.isNotBlank(),
                                tag = "novena_start"
                            )
                        }
                        Footnote(lang.pick3(
                            "Lleva la cuenta de los nueve días desde hoy.",
                            "Keeps count of the nine days from today.",
                            "Conta os nove dias a partir de hoje."
                        ))
                    }
                }
            }

            item(key = "test") {
                SectionTitle(lang.pick3("Comprobar", "Check", "Verificar"))
                AppListGroup {
                    AppListRow(
                        title = lang.pick3("Enviar notificación de prueba", "Send test notification", "Enviar notificação de teste"),
                        leadingIcon = Icons.Outlined.Notifications,
                        onClick = {
                            val ok = runCatching {
                                ReminderScheduler.sendTestNotification(
                                    app,
                                    lang.pick3("Notificación de prueba", "Test notification", "Notificação de teste"),
                                    lang.pick3(
                                        "Así se verán tus recordatorios de oración.",
                                        "This is what your prayer reminders look like.",
                                        "É assim que seus lembretes de oração aparecerão."
                                    )
                                )
                            }.getOrDefault(false)
                            toast = if (ok) lang.pick3(
                                "Notificación de prueba enviada: revisa tu panel de notificaciones.",
                                "Test notification sent: check your notification panel.",
                                "Notificação de teste enviada: verifique o painel de notificações."
                            ) else lang.pick3(
                                "No se pudo enviar la notificación de prueba; revisa los permisos.",
                                "Could not send the test notification; check the permissions.",
                                "Não foi possível enviar a notificação de teste; verifique as permissões."
                            )
                        },
                        showsNavigationAffordance = false,
                        modifier = Modifier.testTag("test_notification")
                    )
                }
                Footnote(lang.pick3(
                    "Los avisos de la app son locales. Los eventos que exportes se guardan en el calendario que elijas.",
                    "App alerts are local. Events you export are stored in the calendar you choose.",
                    "Os avisos do app são locais. Os eventos exportados ficam no calendário escolhido."
                ))
            }
        }

        AnimatedVisibility(
            visible = toast != null,
            enter = fadeIn(tween(200)) + slideInVertically(tween(260)) { it / 2 },
            exit = fadeOut(tween(200)) + slideOutVertically(tween(260)) { it / 2 },
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = insets.calculateBottomPadding() + 16.dp)
        ) { GlassToast(toast.orEmpty()) }
        LaunchedEffect(toast) {
            if (toast != null) { delay(2600); toast = null }
        }
    }

    calendarRequest?.let { request ->
        com.example.ui.components.CalendarPickerSheet(lang,calendarEvents[request.first.id],onChoose={calendarId ->
            calendarRequest=null
            com.example.data.persistence.PersonalDataCommands.submit("calendar-sync") {
                val links=store.calendarEventSnapshot.first()
                if(!links.available)throw java.io.IOException("Calendar links unavailable")
                val event=GoogleCalendarSync.syncReminder(app,request.first,request.second,request.third,languageCode,
                    calendarId=calendarId,existingEventId=links.events[request.first.id])
                    ?: throw java.io.IOException("Calendar update failed")
                store.setCalendarEvent(request.first.id,event)
                withContext(Dispatchers.Main) {toast=lang.pick3("Recordatorio guardado en el calendario elegido.","Reminder saved in your chosen calendar.","Lembrete guardado no calendário escolhido.")}
            }
        },onDismiss={calendarRequest=null;gcalPending=null},
            summary=request.first.calendarTitle(languageCode)+" · "+clock(request.second,request.third,is24h,lang))
    }

    // ---- reminder sheet: time wheel, preview, calendar.
    val open = sheetFor
    if (open != null) {
        val (h0, m0) = timeOf(open)
        var hour by remember(open) { mutableIntStateOf(h0) }
        var minute by remember(open) { mutableIntStateOf(m0) }
        AppSheet(onDismiss = { sheetForId = null }, tag = "reminder_sheet") {
            Column(Modifier.padding(horizontal = design.spacing.gutter)) {
                Text(open.title(languageCode), style = styles.title2, color = p.textPrimary)
                Spacer(Modifier.height(2.dp))
                Text(lang.pick3("Cada día", "Every day", "Todos os dias"), style = styles.footnote, color = p.textSecondary)
                Spacer(Modifier.height(14.dp))
                TimeWheel(
                    hour = h0,
                    minute = m0,
                    is24h = is24h,
                    lang = lang,
                    onChange = { h, m -> hour = h; minute = m },
                    modifier = Modifier.testTag("reminder_time_wheel")
                )
                Spacer(Modifier.height(18.dp))
                Text(lang.pick3("Así se verá", "Preview", "Pré-visualização"), style = styles.footnote, color = p.textSecondary)
                Spacer(Modifier.height(8.dp))
                NotificationPreview(open.title(languageCode), open.body(languageCode), clock(hour, minute, is24h, lang))
                Spacer(Modifier.height(18.dp))
            }
            val style = reminderStyles[open.id] ?: ReminderStyle.DISCREET
            AlertStyleChoice(lang = lang, style = style, onSelect = { chosen ->
                if (readFailure) return@AlertStyleChoice
                // Saved at once, whether or not Android's permission is granted yet.
                com.example.data.persistence.PersonalDataCommands.submit("reminders") { store.setStyle(open.id, chosen) }
                if (chosen == ReminderStyle.INTRUSIVE && !PrayerAlerts.canDrawOverlays(context)) overlayExplainer = true
            })
            if (style == ReminderStyle.INTRUSIVE) {
                Column(Modifier.padding(horizontal = design.spacing.gutter)) {
                    Spacer(Modifier.height(12.dp))
                    AppSecondaryCapsule(
                        label = lang.pick3("Probar aviso intrusivo", "Try full-screen alert", "Testar aviso em tela cheia"),
                        onClick = {
                            val shown = runCatching {
                                PrayerAlerts.present(app, open.id, open.title(languageCode), clock(hour, minute, is24h, lang),
                                    open.body(languageCode), languageCode)
                            }.getOrNull()
                            if (shown != PrayerAlerts.Shown.WINDOW) toast = lang.pick3(
                                "Sin «Mostrar sobre otras apps», el aviso llega como notificación a pantalla completa con el teléfono bloqueado.",
                                "Without “Display over other apps”, the alert arrives as a full-screen notification when the phone is locked.",
                                "Sem “Sobrepor a outros apps”, o aviso chega como notificação em tela cheia com o celular bloqueado."
                            )
                        },
                        fillWidth = true,
                        tag = "reminder_try_intrusive"
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
            AppListGroup {
                AppListRow(
                    title = if (open.id in calendarEvents) lang.pick3("Actualizar en Google Calendar", "Update in Google Calendar", "Atualizar no Google Calendar")
                    else lang.pick3("Elegir calendario", "Choose calendar", "Escolher calendário"),
                    subtitle = if (open.id in calendarEvents) lang.pick3("Ya está en tu calendario", "Already in your calendar", "Já está no seu calendário") else null,
                    leadingIcon = Icons.Outlined.CalendarMonth,
                    onClick = {
                        saveTime(open, hour, minute)
                        onAddToCalendar(open, hour, minute)
                    },
                    showsNavigationAffordance = false,
                    modifier = Modifier.testTag("gcal_${open.id}")
                )
            }
            Column(Modifier.padding(horizontal = design.spacing.gutter)) {
                Spacer(Modifier.height(18.dp))
                AppPrimaryCapsule(
                    label = lang.pick3("Guardar", "Save", "Salvar"),
                    onClick = {
                        saveTime(open, hour, minute)
                        sheetForId = null
                    },
                    tag = "reminder_save"
                )
                Spacer(Modifier.height(4.dp))
            }
        }
    }

    if (overlayExplainer) OverlayPermissionSheet(lang) { overlayExplainer = false }

    // ---- calendar failure / permission denied.
    val error = gcalError
    if (error != null) {
        AppConfirmDialog(
            title = "Google Calendar",
            message = error.second,
            confirmLabel = lang.pick3("Reintentar", "Try again", "Tentar de novo"),
            dismissLabel = lang.pick3("Cerrar", "Close", "Fechar"),
            onConfirm = {
                gcalError = null
                val (h, m) = timeOf(error.first)
                onAddToCalendar(error.first, h, m)
            },
            onDismiss = { gcalError = null },
            tag = "gcal_result"
        )
    }
}

// ------------------------------------------------------------------ rows

@Composable
private fun ReminderRow(
    reminder: DevotionReminder,
    languageCode: String,
    time: String,
    enabled: Boolean,
    loaded: Boolean,
    inCalendar: Boolean,
    intrusive: Boolean,
    lang: AppLanguage,
    onOpen: () -> Unit,
    onToggle: (Boolean) -> Unit,
    position: GroupPosition
) {
    val title = reminder.title(languageCode)
    val subtitle = listOfNotNull(
        time,
        if (intrusive) intrusiveStyleLabel(lang) else null,
        if (inCalendar) lang.pick3("En tu calendario", "In your calendar", "No seu calendário") else null
    ).joinToString(" · ")
    AppGroupedRow(
        title = title,
        subtitle = subtitle,
        leadingIcon = AppIcons.pair(if (inCalendar) AppIconSlot.PILGRIMAGE else AppIconSlot.REMINDERS).first,
        onClick = onOpen,
        clickLabel = lang.pick3(
            "Cambiar la hora del recordatorio", "Change the reminder time", "Alterar o horário do lembrete"
        ),
        position = position,
        tag = "reminder_time_${reminder.id}",
        trailing = {
            Box(Modifier.size(width = 52.dp, height = 48.dp), contentAlignment = Alignment.Center) {
                if (loaded) {
                    AppSwitch(
                        checked = enabled,
                        onCheckedChange = onToggle,
                        modifier = Modifier.semantics { contentDescription = title },
                        tag = "reminder_switch_${reminder.id}"
                    )
                }
            }
        }
    )
}

@Composable
private fun LandscapeReminderRow(
    reminder: DevotionReminder,
    languageCode: String,
    time: String,
    enabled: Boolean,
    loaded: Boolean,
    inCalendar: Boolean,
    intrusive: Boolean,
    lang: AppLanguage,
    onOpen: () -> Unit,
    onToggle: (Boolean) -> Unit,
    showDivider: Boolean
) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    val ink = if (enabled) p.textPrimary else p.textSecondary
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .lumenPress(onOpen, 0.985f)
                .heightIn(min = 76.dp)
                .padding(start = 18.dp, end = 14.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = time,
                    style = styles.title1.copy(fontWeight = FontWeight.Light, fontFeatureSettings = "tnum"),
                    color = ink,
                    modifier = Modifier
                        .lumenPress(onOpen, 0.96f)
                        .semantics {
                            contentDescription = lang.pick3(
                                "Cambiar la hora del recordatorio", "Change the reminder time", "Alterar o horário do lembrete"
                            ) + ", $time"
                        }
                        .testTag("reminder_time_${reminder.id}")
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (intrusive) reminder.title(languageCode) + " · " + intrusiveStyleLabel(lang) else reminder.title(languageCode),
                        style = styles.subhead,
                        color = p.textSecondary,
                        maxLines = com.example.ui.design.appMaxLines(2),
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (inCalendar) {
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            Icons.Outlined.CalendarMonth,
                            contentDescription = lang.pick3("En tu calendario", "In your calendar", "No seu calendário"),
                            tint = p.textSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.width(12.dp))
            Box(Modifier.size(width = 56.dp, height = 48.dp), contentAlignment = Alignment.Center) {
                if (loaded) {
                    AppSwitch(
                        checked = enabled,
                        onCheckedChange = onToggle,
                        modifier = Modifier.semantics {
                            contentDescription = if (enabled) lang.pick3("Desactivar recordatorio", "Disable reminder", "Desativar lembrete")
                            else lang.pick3("Activar recordatorio", "Enable reminder", "Ativar lembrete")
                        },
                        tag = "reminder_switch_${reminder.id}"
                    )
                }
            }
        }
        if (showDivider) Box(Modifier.fillMaxWidth().padding(start = 18.dp).height(0.5.dp).background(p.separator))
    }
}

@Composable
private fun PermissionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    body: String,
    action: String,
    actionDescription: String,
    tag: String,
    primary: Boolean = true,
    onAction: () -> Unit
) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    val shape = RoundedCornerShape(percent = 50)
    val actionSurface = if (primary) Modifier.background(p.action, shape)
        else Modifier.border(1.dp, p.textSecondary, shape)
    val actionButton: @Composable (Modifier) -> Unit = { modifier ->
        Box(
            modifier
                .heightIn(min = 44.dp)
                .lumenPress(onAction, 0.95f)
                .semantics { contentDescription = actionDescription }
                .testTag(tag),
            contentAlignment = Alignment.Center
        ) {
            Text(
                action,
                style = styles.subhead.copy(fontWeight = FontWeight.SemiBold),
                color = if (primary) p.onAction else p.textPrimary,
                modifier = actionSurface.padding(horizontal = 14.dp, vertical = 7.dp)
            )
        }
    }
    val stacked = com.example.ui.design.appLargeText()
    Row(
        Modifier.fillMaxWidth().padding(start = 18.dp, end = 14.dp, top = 14.dp, bottom = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = p.textPrimary, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = styles.headline, color = p.textPrimary)
            Spacer(Modifier.height(2.dp))
            Text(body, style = styles.footnote, color = p.textSecondary)
            // Large text: the action drops under the words instead of squeezing them into a narrow column.
            if (stacked) actionButton(Modifier.padding(top = 6.dp))
        }
        if (!stacked) {
            Spacer(Modifier.width(10.dp))
            actionButton(Modifier)
        }
    }
}

@Composable
internal fun ActiveNovena(novena: NovenaState, lang: AppLanguage, onFinish: () -> Unit) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    val todayEpoch = rememberToday().toEpochDay()
    val day = novena.dayNumber(todayEpoch)
    val complete = novena.isComplete(todayEpoch)
    val dayLabel = lang.pick3("Día $day de 9", "Day $day of 9", "Dia $day de 9")
    val periodEnded = lang.pick3("Período concluido", "Period ended", "Período concluído")
    val notStarted = todayEpoch < novena.startEpochDay
    val elapsed = novena.elapsedDays(todayEpoch)
    val status = when {
        complete -> periodEnded
        notStarted -> lang.pick3("Aún no iniciado", "Not started yet", "Ainda não iniciado")
        else -> dayLabel
    }
    Column(
        Modifier
            .padding(horizontal = design.spacing.gutter)
            .lumenGlass(design.shapes.card)
            .padding(20.dp)
    ) {
        Text(lang.pick3("Novena en curso", "Novena in progress", "Novena em curso"), style = styles.eyebrow, color = p.textSecondary)
        Spacer(Modifier.height(2.dp))
        Text(novena.name, style = styles.title2, color = p.textPrimary)
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (complete) {
                Icon(Icons.Outlined.CalendarMonth, null, tint = p.textSecondary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
            }
            Text(
                text = status,
                style = styles.subhead,
                color = p.textSecondary,
                modifier = Modifier.semantics { stateDescription = status }
            )
        }
        Spacer(Modifier.height(14.dp))
        val elapsedLabel = lang.pick3(
            "$elapsed de 9 días transcurridos",
            "$elapsed of 9 days elapsed",
            "$elapsed de 9 dias decorridos"
        )
        Row(Modifier.fillMaxWidth().testTag("novena_elapsed_days").semantics {
            contentDescription = elapsedLabel
        }, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(9) { i ->
                val elapsedDate = i < elapsed
                val isToday = !complete && !notStarted && i == day - 1
                Box(
                    Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(percent = 50))
                        .background(
                            when {
                                elapsedDate -> p.textSecondary.copy(alpha = 0.65f)
                                isToday -> p.action
                                else -> p.textPrimary.copy(alpha = if (design.isDark) 0.12f else 0.08f)
                            }
                        )
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            lang.pick3("El calendario no registra si has rezado.",
                "The calendar does not record whether you prayed.",
                "O calendário não registra se você rezou."),
            style = styles.footnote, color = p.textSecondary
        )
        Spacer(Modifier.height(18.dp))
        AppSecondaryCapsule(
            label = lang.pick3("Terminar novena", "Finish novena", "Encerrar novena"),
            onClick = onFinish,
            fillWidth = true,
            tag = "novena_finish"
        )
    }
}

@Composable
internal fun NotificationPreview(title: String, body: String, time: String) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    Row(
        Modifier
            .fillMaxWidth()
            .lumenGlass(RoundedCornerShape(20.dp), strong = true)
            .padding(14.dp)
            .semantics(mergeDescendants = true) { },
        verticalAlignment = Alignment.Top
    ) {
        Box(
            Modifier.size(34.dp).clip(RoundedCornerShape(9.dp)).background(p.action),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Outlined.Notifications, null, tint = p.onAction, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row {
                Text(title, style = styles.subhead.copy(fontWeight = FontWeight.SemiBold), color = p.textPrimary, modifier = Modifier.weight(1f), maxLines = com.example.ui.design.appMaxLines(1))
                Text(time, style = styles.caption, color = p.textSecondary)
            }
            Spacer(Modifier.height(2.dp))
            Text(body, style = styles.subhead, color = p.textSecondary)
        }
    }
}

@Composable
private fun SectionTitle(text: String) = AppSectionHeader(text)

@Composable
private fun Footnote(text: String) {
    val design = LocalAppDesign.current
    Text(
        text,
        style = LocalAppTextStyles.current.footnote,
        color = design.palette.textSecondary,
        modifier = Modifier.padding(start = design.spacing.gutter + 18.dp, end = design.spacing.gutter + 8.dp, top = 8.dp, bottom = design.spacing.sectionGap - 8.dp)
    )
}

// ------------------------------------------------------------------ wheel

private val WheelItem = 44.dp
private const val WheelRepeat = 200

/**
 * iOS-style time wheel: hour and minute columns (plus AM/PM in 12 h) that
 * snap, over a glass selection band, fading at the edges. Each column is an
 * adjustable value for TalkBack (custom increase / decrease actions).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun TimeWheel(
    hour: Int,
    minute: Int,
    is24h: Boolean,
    lang: AppLanguage,
    onChange: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val design = LocalAppDesign.current
    val p = design.palette
    var h by remember { mutableIntStateOf(hour) }
    var m by remember { mutableIntStateOf(minute) }
    Box(modifier.fillMaxWidth().height(WheelItem * 5), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(WheelItem)
                .lumenGlass(RoundedCornerShape(12.dp), strong = true, lifted = false)
        )
        Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            if (is24h) {
                WheelColumn(
                    values = (0..23).toList(),
                    initial = hour,
                    label = { "%02d".format(it) },
                    description = lang.pick3("Hora", "Hour", "Hora"),
                    unit = lang.pick3("horas", "hours", "horas"),
                    onSelect = { h = it; onChange(h, m) },
                    lang = lang
                )
            } else {
                val h12 = if (hour % 12 == 0) 12 else hour % 12
                WheelColumn(
                    values = (1..12).toList(),
                    initial = h12,
                    label = { it.toString() },
                    description = lang.pick3("Hora", "Hour", "Hora"),
                    unit = lang.pick3("horas", "hours", "horas"),
                    onSelect = { v ->
                        val pm = h >= 12
                        h = (v % 12) + if (pm) 12 else 0
                        onChange(h, m)
                    },
                    lang = lang
                )
            }
            Text(":", style = LocalAppTextStyles.current.title2, color = p.textPrimary, modifier = Modifier.padding(horizontal = 2.dp))
            WheelColumn(
                values = (0..59).toList(),
                initial = minute,
                label = { "%02d".format(it) },
                description = lang.pick3("Minutos", "Minutes", "Minutos"),
                unit = lang.pick3("minutos", "minutes", "minutos"),
                onSelect = { m = it; onChange(h, m) },
                lang = lang
            )
            if (!is24h) {
                Spacer(Modifier.width(8.dp))
                WheelColumn(
                    values = listOf(0, 1),
                    initial = if (hour >= 12) 1 else 0,
                    label = { if (it == 0) "AM" else "PM" },
                    description = "AM/PM",
                    unit = "",
                    wrap = false,
                    onSelect = { v ->
                        val base = h % 12
                        h = base + if (v == 1) 12 else 0
                        onChange(h, m)
                    },
                    lang = lang
                )
            }
        }
        // Fade the outer rows into the sheet.
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    0f to p.canvasTop,
                    0.3f to p.canvasTop.copy(alpha = 0f),
                    0.7f to p.canvasBottom.copy(alpha = 0f),
                    1f to p.canvasBottom
                )
            )
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun WheelColumn(
    values: List<Int>,
    initial: Int,
    label: (Int) -> String,
    description: String,
    unit: String,
    onSelect: (Int) -> Unit,
    lang: AppLanguage,
    wrap: Boolean = true,
    width: Dp = 76.dp
) {
    val styles = LocalAppTextStyles.current
    val p = LocalAppDesign.current.palette
    val n = values.size
    val count = if (wrap) n * WheelRepeat else n
    val startIndex = (if (wrap) n * (WheelRepeat / 2) else 0) + values.indexOf(initial).coerceAtLeast(0)
    val state = rememberLazyListState(initialFirstVisibleItemIndex = startIndex)
    val fling = rememberSnapFlingBehavior(lazyListState = state)
    val scope = rememberCoroutineScope()
    val itemPx = with(LocalDensity.current) { WheelItem.toPx() }
    fun centered(): Int = state.firstVisibleItemIndex + if (state.firstVisibleItemScrollOffset > itemPx / 2) 1 else 0
    var current by remember { mutableIntStateOf(values[startIndex % n]) }
    LaunchedEffect(state) {
        snapshotFlow { centered() }.distinctUntilChanged().collect { idx ->
            val v = values[idx.coerceIn(0, count - 1) % n]
            current = v
            onSelect(v)
        }
    }
    LazyColumn(
        state = state,
        flingBehavior = fling,
        contentPadding = PaddingValues(vertical = WheelItem * 2),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(width)
            .height(WheelItem * 5)
            .semantics {
                contentDescription = description
                stateDescription = "${label(current)} $unit".trim()
                customActions = listOf(
                    CustomAccessibilityAction(lang.pick3("Aumentar", "Increase", "Aumentar")) {
                        scope.launch { state.animateScrollToItem((centered() + 1).coerceAtMost(count - 1)) }; true
                    },
                    CustomAccessibilityAction(lang.pick3("Disminuir", "Decrease", "Diminuir")) {
                        scope.launch { state.animateScrollToItem((centered() - 1).coerceAtLeast(0)) }; true
                    }
                )
            }
    ) {
        items(count) { i ->
            Box(Modifier.height(WheelItem).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(
                    text = label(values[i % n]),
                    style = styles.title2.copy(fontFeatureSettings = "tnum"),
                    color = p.textPrimary,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

// ------------------------------------------------------------------ helpers

/** Same runtime permission and app/channel checks for every reminder summary. */
internal fun reminderNotificationsAllowed(context: Context): Boolean =
    (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) &&
        ReminderScheduler.notificationsAvailable(context)

internal fun reminderCountLabel(count: Int, notificationGranted: Boolean, language: AppLanguage): String =
    if (notificationGranted) language.pick3(
        if (count == 1) "1 activo" else "$count activos", "$count on",
        if (count == 1) "1 ativo" else "$count ativos"
    ) else language.pick3(
        if (count == 1) "1 programado" else "$count programados", "$count scheduled",
        if (count == 1) "1 agendado" else "$count agendados"
    )

internal fun reminderPermissionHint(language: AppLanguage): String =
    language.pick3("Activa las notificaciones", "Turn on notifications", "Ative as notificações")

/** The shared device-aware clock formatter, including notice settings and time pickers. */
internal fun clock(hour: Int, minute: Int, is24h: Boolean, lang: AppLanguage): String =
    com.example.ui.components.TextFormat.clock(hour, minute, lang, is24h)

/** The next enabled reminder to ring from now, with its time. */
private fun nextReminder(prefs: Map<String, ReminderPref>): Pair<DevotionReminder, LocalTime>? {
    val now = LocalTime.now()
    val enabled = ReminderCatalog.DEFAULTS.mapNotNull { r ->
        val pref = prefs[r.id] ?: return@mapNotNull null
        if (!pref.enabled) null else r to LocalTime.of(pref.hour, pref.minute)
    }
    if (enabled.isEmpty()) return null
    return enabled.filter { it.second.isAfter(now) }.minByOrNull { it.second }
        ?: enabled.minByOrNull { it.second }
}

/** Short form for the header line ("Coronilla" instead of the full title). */
private fun shortTitle(r: DevotionReminder, languageCode: String): String =
    if (r.id == "coronilla") when (languageCode) {
        "en" -> "Chaplet"
        "pt" -> "Terço da Divina Misericórdia"
        else -> "Coronilla"
    } else r.title(languageCode)
