package com.example.ui.screens

import com.example.ui.design.AppDivider
import androidx.compose.ui.layout.layout
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.data.liturgy.CalendarRules
import com.example.data.liturgy.LiturgicalCalendar
import com.example.data.models.AppLanguage
import com.example.data.notices.FridayPenance
import com.example.data.notices.MassDays
import com.example.data.notices.NoticeContext
import com.example.data.notices.NoticeGroup
import com.example.data.notices.NoticeMessage
import com.example.data.notices.NoticeScheduler
import com.example.data.notices.NoticeSelector
import com.example.data.notices.NoticeSettings
import com.example.data.notices.NoticeStore
import com.example.data.notices.NoticeType
import com.example.data.notices.NoticesCatalog
import com.example.data.notices.NovenaNoticeData
import com.example.data.notices.ObligationDays
import com.example.data.notices.PlanNoticeData
import com.example.data.persistence.PersonalDataCommands
import com.example.data.reminders.ReminderStyle
import com.example.ui.alerts.PrayerAlerts
import com.example.ui.design.AppSecondaryCapsule
import com.example.ui.design.AppIconSlot
import com.example.ui.design.AppIcons
import com.example.ui.design.AppGroupedRow
import com.example.ui.design.AppListGroup
import com.example.ui.design.AppSectionHeader
import com.example.ui.design.GroupPosition
import com.example.ui.design.AppPrimaryCapsule
import com.example.ui.design.AppSheet
import com.example.ui.design.AppSwitch
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

/** Name and cadence of each notice, as the Reminders screen lists them. */
internal fun noticeTitle(type: NoticeType, lang: AppLanguage): String = when (type) {
    NoticeType.SEASON_START -> lang.pick3("Comienzo de cada tiempo", "Start of each season", "Início de cada tempo")
    NoticeType.SEASON_WEEKLY -> lang.pick3("Propuesta de la semana", "This week's practice", "Proposta da semana")
    NoticeType.FEAST_EVE -> lang.pick3("Víspera de la fiesta", "Eve of the feast", "Véspera da festa")
    NoticeType.FEAST_DAY -> lang.pick3("Día de la fiesta", "Day of the feast", "Dia da festa")
    NoticeType.MASS_TODAY -> lang.pick3("Misa de hoy", "Today’s Mass", "Missa de hoje")
    NoticeType.SUNDAY_MASS -> lang.pick3("Misa del domingo", "Sunday Mass", "Missa do domingo")
    NoticeType.HOLY_DAY_OF_OBLIGATION -> lang.pick3("Días de precepto", "Holy days of obligation", "Dias de preceito")
    NoticeType.FAST_ABSTINENCE -> lang.pick3("Ayuno y abstinencia", "Fasting and abstinence", "Jejum e abstinência")
    NoticeType.NOVENA_DAY -> lang.pick3("Día de la novena", "Novena day", "Dia da novena")
    NoticeType.PLAN_DAY -> lang.pick3("Día del plan de lectura", "Reading plan day", "Dia do plano de leitura")
    NoticeType.ROSARY_EVENING -> lang.pick3("Rosario de la tarde", "Evening Rosary", "Terço da noite")
    NoticeType.EXAMEN_NIGHT -> lang.pick3("Examen de la noche", "Night examination", "Exame da noite")
    NoticeType.CONFESSION_GENTLE -> lang.pick3("Un gesto de vuelta", "A gesture of return", "Um gesto de volta")
    NoticeType.FIRST_FRIDAY_SATURDAY -> lang.pick3("Primeros viernes y sábados", "First Fridays and Saturdays", "Primeiras sextas-feiras e primeiros sábados")
}

internal fun noticeCadence(type: NoticeType, lang: AppLanguage): String = when (type) {
    NoticeType.SEASON_START -> lang.pick3("El primer día", "On the first day", "No primeiro dia")
    NoticeType.SEASON_WEEKLY -> lang.pick3("Los domingos", "On Sundays", "Aos domingos")
    NoticeType.FEAST_EVE -> lang.pick3("La tarde anterior", "The evening before", "Na tarde anterior")
    NoticeType.FEAST_DAY -> lang.pick3("Ese mismo día", "On the day", "No próprio dia")
    NoticeType.SUNDAY_MASS -> lang.pick3("Los sábados", "On Saturdays", "Aos sábados")
    NoticeType.HOLY_DAY_OF_OBLIGATION -> lang.pick3("La víspera de los días que elijas", "The eve of the days you choose", "Na véspera dos dias que escolher")
    NoticeType.FAST_ABSTINENCE -> lang.pick3("La víspera", "The evening before", "Na véspera")
    NoticeType.NOVENA_DAY -> lang.pick3("Cada día, si hay una novena en curso", "Daily, while a novena is in progress", "Cada dia, se houver uma novena em curso")
    NoticeType.PLAN_DAY -> lang.pick3("Cada día, si hay un plan en curso", "Daily, while a plan is in progress", "Cada dia, se houver um plano em curso")
    NoticeType.MASS_TODAY, NoticeType.ROSARY_EVENING, NoticeType.EXAMEN_NIGHT -> lang.pick3("Cada día", "Every day", "Todos os dias")
    NoticeType.CONFESSION_GENTLE -> lang.pick3("Una vez al mes, el primer sábado", "Once a month, on the first Saturday", "Uma vez por mês, no primeiro sábado")
    NoticeType.FIRST_FRIDAY_SATURDAY -> lang.pick3("La víspera, si tienes una serie en curso", "The evening before, while a series is in progress", "Na véspera, se houver uma série em andamento")
}

internal fun massDaysLabel(days: MassDays, lang: AppLanguage): String = when (days) {
    MassDays.DAILY -> lang.pick3("Cada día", "Every day", "Todos os dias")
    MassDays.OBLIGATION -> lang.pick3("Domingos y días de precepto", "Sundays and holy days", "Domingos e dias de preceito")
}

private fun groupTitle(group: NoticeGroup, lang: AppLanguage) = when (group) {
    NoticeGroup.SEASON -> lang.pick3("Tiempo litúrgico", "Liturgical season", "Tempo litúrgico")
    NoticeGroup.FEASTS -> lang.pick3("Fiestas", "Feasts", "Festas")
    NoticeGroup.REMINDERS -> lang.pick3("Recordatorios", "Reminders", "Lembretes")
}

private fun groupNote(group: NoticeGroup, lang: AppLanguage) = when (group) {
    NoticeGroup.SEASON -> lang.pick3(
        "Adviento, Navidad, Cuaresma, Semana Santa, Triduo, Pascua y Tiempo Ordinario, con una práctica sencilla.",
        "Advent, Christmas, Lent, Holy Week, the Triduum, Easter and Ordinary Time, each with a simple practice.",
        "Advento, Natal, Quaresma, Semana Santa, Tríduo, Páscoa e Tempo Comum, com uma prática simples.")
    NoticeGroup.FEASTS -> lang.pick3(
        "Solemnidades y fiestas del Calendario Romano General, con tus traslados. Si la liturgia impide una fiesta, no hay aviso.",
        "Solemnities and feasts of the General Roman Calendar, with your transfers. If the liturgy impedes a feast, there is no notice.",
        "Solenidades e festas do Calendário Romano Geral, com as suas transferências. Se a liturgia impede uma festa, não há aviso.")
    NoticeGroup.REMINDERS -> lang.pick3(
        "Los avisos no muestran tus intenciones ni datos personales.",
        "Notices never show your intentions or personal details.",
        "Os avisos não mostram as suas intenções nem dados pessoais.")
}

/** An example of what [type] says, for the sheet's preview: its next occurrence from today. */
private fun example(type: NoticeType, settings: NoticeSettings, lang: AppLanguage): NoticeMessage? {
    val notices = NoticesCatalog.default.load() ?: return null
    val sample = NoticeContext(CalendarRules(), settings.obligationDays.ifEmpty { ObligationDays.KEYS },
        NovenaNoticeData(com.example.data.models.LocalizedText("San José", "Saint Joseph", "São José"), 3),
        PlanNoticeData(com.example.data.models.LocalizedText("La Biblia en un año", "The Bible in a year", "A Bíblia em um ano"), 12),
        settings.obligationFollowTransfer, settings.fridayPenance, massDays = settings.massDays)
    val from = LiturgicalCalendar.today()
    val date = NoticeSelector.nextOccurrence(type, from, notices, sample) ?: return null
    return NoticeSelector.select(type, date, notices, sample, lang)
}

/** The same example outside the notice's own sheet, with nothing personal chosen. */
internal fun noticeExample(type: NoticeType, lang: AppLanguage): NoticeMessage? =
    runCatching { example(type, NoticeSettings(true, emptyMap(), emptySet()), lang) }.getOrNull()

/**
 * The liturgical notices of the Reminders screen, in three groups (Tiempo litúrgico · Fiestas · Recordatorios). Each
 * type has its switch and its time; all start OFF. Turning one on asks for the notification permission through
 * [onFirstEnable] (Android 13+) and schedules its single alarm. The holy-days row asks which days apply, because the
 * app never decides them.
 */
@Composable
internal fun NoticeSettingsSection(
    lang: AppLanguage,
    onFirstEnable: () -> Unit,
    onSaved: (String) -> Unit,
    focusType: NoticeType? = null
) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    val context = LocalContext.current
    val app = context.applicationContext
    val store = remember(app) { NoticeStore(app) }
    val settings by store.settings.collectAsState(initial = null)
    // Devotion notices may also arrive as a full-screen window; the choice lives beside the daily reminders' styles.
    val styleStore = remember(app) { com.example.data.reminders.ReminderStore(app) }
    val noticeStyles by styleStore.noticeStyles.collectAsState(initial = emptyMap())
    var overlayExplainer by remember { mutableStateOf(false) }
    val is24h = com.example.ui.components.rememberClock24Hour()
    var sheetFor by remember { mutableStateOf<NoticeType?>(null) }
    var obligationSheet by rememberSaveable { mutableStateOf(false) }
    var enableFastingWhenSaved by remember { mutableStateOf(false) }

    fun reschedule(write: suspend () -> Unit, message: String) {
        PersonalDataCommands.submit("reminders") {
            write()
            withTimeout(10_000) { NoticeScheduler.scheduleEnabled(app, store) }
            withContext(Dispatchers.Main) { onSaved(message) }
        }
    }

    fun toggle(type: NoticeType, enabled: Boolean) {
        val current = settings ?: return
        if (!current.available) return
        if (enabled && type == NoticeType.FAST_ABSTINENCE) {
            enableFastingWhenSaved = true
            sheetFor = type
            return
        }
        if (enabled) onFirstEnable()
        if (enabled && type == NoticeType.HOLY_DAY_OF_OBLIGATION && current.obligationDays.isEmpty()) obligationSheet = true
        reschedule({ store.setEnabled(type, enabled) }, lang.pick3("Aviso actualizado.", "Notice updated.", "Aviso atualizado."))
    }

    Column(Modifier.fillMaxWidth().testTag("notice_settings")) {
        val groups = NoticeGroup.entries.sortedBy { if (it == focusType?.group) 0 else 1 }
        groups.forEach { group ->
            AppSectionHeader(groupTitle(group, lang))
            val types = NoticeType.entries.filter { it.group == group }.sortedBy { if (it == focusType) 0 else 1 }
            Column(Modifier.testTag("notice_group_${group.name.lowercase()}")) {
                types.forEachIndexed { i, type ->
                    val pref = settings?.pref(type)
                    val time = clock(pref?.hour ?: type.defaultHour, pref?.minute ?: type.defaultMinute, is24h, lang)
                    val cadence = if (type == NoticeType.HOLY_DAY_OF_OBLIGATION) {
                        val chosen = settings?.obligationDays.orEmpty().size
                        if (chosen == 0) lang.pick3("Elige los días de tu país", "Choose local holy days", "Escolha os dias do seu país")
                        else lang.pick3("$chosen ${if (chosen == 1) "día elegido" else "días elegidos"}", "$chosen ${if (chosen == 1) "day" else "days"} chosen",
                            "$chosen ${if (chosen == 1) "dia escolhido" else "dias escolhidos"}")
                    } else if (type == NoticeType.MASS_TODAY && settings?.massDays == MassDays.OBLIGATION) massDaysLabel(MassDays.OBLIGATION, lang)
                    else noticeCadence(type, lang)
                    val fullScreen = noticeStyles[type.id] == ReminderStyle.INTRUSIVE
                    NoticeRow(
                        title = noticeTitle(type, lang),
                        subtitle = if (fullScreen) "$time · ${intrusiveStyleLabel(lang)} · $cadence" else "$time · $cadence",
                        enabled = pref?.enabled == true,
                        loaded = settings?.available == true,
                        tag = type.id,
                        icon = AppIconSlot.REMINDERS,
                        clickLabel = lang.pick3("Configurar aviso", "Configure notice", "Configurar aviso"),
                        onOpen = {
                            if (settings?.available != true) return@NoticeRow
                            if (type == NoticeType.HOLY_DAY_OF_OBLIGATION) {
                                obligationSheet = true
                            } else {
                                enableFastingWhenSaved = false
                                sheetFor = type
                            }
                        },
                        onToggle = { toggle(type, it) },
                        position = groupPosition(i, types.size)
                    )
                }
            }
            Text(groupNote(group, lang), style = styles.footnote, color = p.textSecondary,
                modifier = Modifier.padding(start = design.spacing.gutter + 18.dp, end = design.spacing.gutter + 8.dp, top = 8.dp,
                    bottom = design.spacing.sectionGap - 8.dp))
        }
    }

    val open = sheetFor
    val current = settings
    if (open != null && current != null) {
        val pref = current.pref(open)
        var hour by remember(open) { mutableIntStateOf(pref.hour) }
        var minute by remember(open) { mutableIntStateOf(pref.minute) }
        // The catalog is parsed once and cached (normally already by the scheduler at start), so this is cheap.
        var fridayPenance by remember(open) { mutableStateOf(current.fridayPenance) }
        var massDays by remember(open) { mutableStateOf(current.massDays) }
        val preview = remember(open, lang, current, fridayPenance, massDays) {
            runCatching { example(open, current.copy(fridayPenance = fridayPenance, massDays = massDays), lang) }.getOrNull()
        }
        AppSheet(onDismiss = {
            sheetFor = null
            enableFastingWhenSaved = false
        }, tag = "notice_sheet") {
            Column(Modifier.padding(horizontal = design.spacing.gutter)) {
                Text(noticeTitle(open, lang), style = styles.title2, color = p.textPrimary)
                Spacer(Modifier.height(2.dp))
                Text(noticeCadence(open, lang), style = styles.footnote, color = p.textSecondary)
                Spacer(Modifier.height(14.dp))
                if (open == NoticeType.FAST_ABSTINENCE) {
                    Text(lang.pick3("En mi país, los viernes fuera de Cuaresma…", "In my country, on Fridays outside Lent…",
                        "No meu país, às sextas-feiras fora da Quaresma…"), style = styles.subhead, color = p.textPrimary)
                    Spacer(Modifier.height(8.dp))
                    val options = listOf(
                        FridayPenance.MEAT to lang.pick3("Abstinencia de carne", "Abstinence from meat", "Abstinência de carne"),
                        FridayPenance.OTHER to lang.pick3("Otra penitencia u obra de caridad", "Another penance or work of charity", "Outra penitência ou obra de caridade"),
                        FridayPenance.OFF to lang.pick3("Sin aviso los viernes", "No Friday reminder", "Sem aviso às sextas-feiras")
                    )
                    ChoiceGroup(options.map { (option, label) -> Triple(option, label, "notice_friday_${option.id}") }, fridayPenance) { fridayPenance = it }
                    Spacer(Modifier.height(8.dp))
                    Text(lang.pick3("Los viernes de Cuaresma conservan el aviso de abstinencia.",
                        "Fridays in Lent still have an abstinence reminder.",
                        "As sextas-feiras da Quaresma continuam com aviso de abstinência."),
                        style = styles.footnote, color = p.textSecondary)
                    Spacer(Modifier.height(14.dp))
                }
                if (open == NoticeType.MASS_TODAY) {
                    ChoiceGroup(MassDays.entries.map { Triple(it, massDaysLabel(it, lang), "notice_mass_${it.id}") }, massDays) { massDays = it }
                    if (massDays == MassDays.OBLIGATION) {
                        Spacer(Modifier.height(8.dp))
                        Text(lang.pick3("Los días de precepto son los que marcas en «Días de precepto».",
                            "Holy days are the ones you tick in “Holy days of obligation”.",
                            "Os dias de preceito são os que você marca em «Dias de preceito»."),
                            style = styles.footnote, color = p.textSecondary)
                    }
                    Spacer(Modifier.height(14.dp))
                }
                TimeWheel(hour = pref.hour, minute = pref.minute, is24h = is24h, lang = lang,
                    onChange = { h, m -> hour = h; minute = m }, modifier = Modifier.testTag("notice_time_wheel"))
                preview?.let { message ->
                    Spacer(Modifier.height(18.dp))
                    Text(lang.pick3("Así se verá", "Preview", "Pré-visualização"), style = styles.footnote, color = p.textSecondary)
                    Spacer(Modifier.height(8.dp))
                    Box(Modifier.testTag("notice_preview")) { NotificationPreview(message.title, message.body, clock(hour, minute, is24h, lang)) }
                }
                Spacer(Modifier.height(18.dp))
            }
            if (open.offersFullScreen) {
                val style = noticeStyles[open.id] ?: ReminderStyle.DISCREET
                AlertStyleChoice(lang = lang, style = style, onSelect = { chosen ->
                    // Saved at once, whether or not Android's permission is granted yet.
                    PersonalDataCommands.submit("reminders") { styleStore.setNoticeStyle(open.id, chosen) }
                    if (chosen == ReminderStyle.INTRUSIVE && !PrayerAlerts.canDrawOverlays(context)) overlayExplainer = true
                })
                if (style == ReminderStyle.INTRUSIVE) {
                    Column(Modifier.padding(horizontal = design.spacing.gutter)) {
                        Spacer(Modifier.height(12.dp))
                        var answer by remember(open.id) { mutableStateOf<String?>(null) }
                        AppSecondaryCapsule(
                            label = lang.pick3("Probar a pantalla completa", "Try full screen", "Testar em tela cheia"),
                            onClick = {
                                val shown = runCatching {
                                    PrayerAlerts.present(
                                        app, open.id, preview?.title ?: noticeTitle(open, lang), clock(hour, minute, is24h, lang),
                                        preview?.body ?: noticeCadence(open, lang), lang.code,
                                        openId = NoticeScheduler.openId(open.id, preview?.action ?: "HOME"),
                                        notificationId = "notice_${open.id}".hashCode()
                                    )
                                }.getOrNull()
                                answer = tryAnswer(app, lang, shown)
                            },
                            fillWidth = true,
                            tag = "notice_try_intrusive"
                        )
                        TryAnswer(answer)
                    }
                }
                Spacer(Modifier.height(18.dp))
            }
            Column(Modifier.padding(horizontal = design.spacing.gutter)) {
                AppPrimaryCapsule(
                    label = lang.pick3("Guardar", "Save", "Salvar"),
                    onClick = {
                        val (h, m) = hour to minute
                        sheetFor = null
                        if (open == NoticeType.FAST_ABSTINENCE) {
                            val choice = fridayPenance
                            val enable = enableFastingWhenSaved
                            enableFastingWhenSaved = false
                            if (enable) onFirstEnable()
                            reschedule({ store.setFridayPenance(choice, h, m, enable) },
                                lang.pick3("Aviso actualizado.", "Notice updated.", "Aviso atualizado."))
                        } else {
                            val mass = massDays
                            reschedule({
                                store.setTime(open, h, m)
                                if (open == NoticeType.MASS_TODAY) store.setMassDays(mass)
                            }, lang.pick3("Horario actualizado.", "Time updated.", "Horário atualizado."))
                        }
                    },
                    tag = "notice_save"
                )
                Spacer(Modifier.height(4.dp))
            }
        }
    }

    if (overlayExplainer) OverlayPermissionSheet(lang) { overlayExplainer = false }

    if (obligationSheet && current != null) {
        var chosen by remember { mutableStateOf(current.obligationDays) }
        var followTransfer by remember { mutableStateOf(current.obligationFollowTransfer) }
        AppSheet(onDismiss = { obligationSheet = false }, tag = "obligation_sheet",
            title = noticeTitle(NoticeType.HOLY_DAY_OF_OBLIGATION, lang)) {
            Text(
                lang.pick3(
                    "Qué días son de precepto lo decide la conferencia episcopal de cada país, y puede trasladarlos al domingo. " +
                        "Marca solo los que se guardan donde vives. Si activas el aviso, llegará la víspera. Los domingos tienen su propio aviso.",
                    "Each bishops' conference decides which days are of obligation, and may move them to Sunday. " +
                        "Select the days kept where you live. If enabled, the reminder arrives the evening before. Sundays have their own reminder.",
                    "Cada conferência episcopal decide quais dias são de preceito, e pode transferi-los para o domingo. " +
                        "Marque só os dias observados onde você vive. Se ativado, o lembrete chega na véspera. Os domingos têm o próprio lembrete."
                ),
                style = styles.subhead, color = p.textSecondary,
                modifier = Modifier.padding(horizontal = design.spacing.gutter).padding(bottom = 14.dp).testTag("obligation_note")
            )
            Column {
                ObligationDays.ALL.forEachIndexed { i, day ->
                    val checked = day.key in chosen
                    AppGroupedRow(
                        title = day.title.get(lang),
                        position = groupPosition(i, ObligationDays.ALL.size),
                        modifier = Modifier.testTag("notice_row_obligation_${day.key}"),
                        leadingIcon = AppIcons.pair(AppIconSlot.PILGRIMAGE).first,
                        onClick = { chosen = if (checked) chosen - day.key else chosen + day.key },
                        tag = "notice_switch_obligation_${day.key}",
                        checked = checked,
                        trailing = { AppSwitch(checked, onCheckedChange = null) }
                    )
                }
            }
            Column(Modifier.padding(horizontal = design.spacing.gutter)) {
                Spacer(Modifier.height(12.dp))
                AppGroupedRow(
                    title = lang.pick3("Si la solemnidad se traslada, mi país mantiene el precepto en el día trasladado",
                        "My country keeps the obligation on the day to which a solemnity is moved",
                        "Se a solenidade mudar de data, meu país mantém o preceito na nova data"),
                    position = GroupPosition.Single,
                    checked = followTransfer,
                    onClick = { followTransfer = !followTransfer },
                    tag = "obligation_follow_transfer",
                    trailing = { AppSwitch(followTransfer, onCheckedChange = null) }
                )
                Spacer(Modifier.height(18.dp))
                AppPrimaryCapsule(
                    label = lang.pick3("Guardar", "Save", "Salvar"),
                    onClick = {
                        val days = chosen
                        val follow = followTransfer
                        obligationSheet = false
                        reschedule({ store.setObligationDays(days, follow) }, lang.pick3("Días de precepto guardados.", "Holy days saved.", "Dias de preceito guardados."))
                    },
                    tag = "obligation_save"
                )
                com.example.ui.design.AppTextButton(
                    label = lang.pick3("Hora del aviso", "Reminder time", "Hora do lembrete"),
                    onClick = {
                        obligationSheet = false
                        sheetFor = NoticeType.HOLY_DAY_OF_OBLIGATION
                    }
                )
                Spacer(Modifier.height(4.dp))
            }
        }
    }
}

/** Radio rows in a list group, inside a sheet's padded column. */
@Composable
private fun <T> ChoiceGroup(options: List<Triple<T, String, String>>, selected: T, onSelect: (T) -> Unit) {
    val design = LocalAppDesign.current
    val p = design.palette
    // The sheet already insets its content; cancel the group's own gutter so the
    // options line up with the title above.
    val gutter = design.spacing.gutter
    AppListGroup(Modifier.layout { measurable, constraints ->
        val g = gutter.roundToPx()
        val placeable = measurable.measure(constraints.copy(
            minWidth = constraints.maxWidth + 2 * g, maxWidth = constraints.maxWidth + 2 * g))
        layout(constraints.maxWidth, placeable.height) { placeable.place(-g, 0) }
    }.selectableGroup()) {
        options.forEachIndexed { index, (option, label, tag) ->
            if (index > 0) AppDivider()
            val chosen = selected == option
            Row(
                Modifier.fillMaxWidth()
                    .selectable(selected = chosen, role = Role.RadioButton, onClick = { onSelect(option) })
                    .testTag(tag)
                    .heightIn(min = 48.dp).padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(label, style = LocalAppTextStyles.current.body, color = p.textPrimary, modifier = Modifier.weight(1f))
                RadioButton(chosen, onClick = null, colors = RadioButtonDefaults.colors(
                    selectedColor = p.accent, unselectedColor = p.textSecondary
                ))
            }
        }
    }
}

@Composable
private fun NoticeRow(
    title: String,
    subtitle: String?,
    enabled: Boolean,
    loaded: Boolean,
    tag: String,
    icon: AppIconSlot,
    clickLabel: String,
    onOpen: () -> Unit,
    onToggle: (Boolean) -> Unit,
    position: GroupPosition
) {
    AppGroupedRow(
        title = title,
        subtitle = subtitle,
        leadingIcon = AppIcons.pair(icon).first,
        onClick = if (loaded) onOpen else null,
        clickLabel = clickLabel,
        position = position,
        tag = "notice_row_$tag",
        trailing = {
            Box(Modifier.size(width = 52.dp, height = 48.dp), contentAlignment = Alignment.Center) {
                if (loaded) AppSwitch(
                    checked = enabled,
                    onCheckedChange = onToggle,
                    modifier = Modifier.semantics { contentDescription = title },
                    tag = "notice_switch_$tag"
                )
            }
        }
    )
}
