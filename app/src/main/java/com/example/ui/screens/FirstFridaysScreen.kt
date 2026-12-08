package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material3.Text
import androidx.compose.material3.RadioButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.data.models.AppLanguage
import com.example.data.notices.NoticeSettings
import com.example.data.notices.NoticeType
import com.example.data.persistence.PersonalDataCommands
import com.example.data.practices.*
import com.example.data.prefs.UserPreferencesStore
import com.example.ui.design.*
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.util.Locale

internal fun firstFridaysTitle(language: AppLanguage) =
    language.firstMonthText("Primeros viernes y sábados", "First Fridays and Saturdays", "Primeiras sextas-feiras e primeiros sábados")

private fun AppLanguage.firstMonthText(es: String, en: String, pt: String) = when (this) {
    AppLanguage.ES -> es
    AppLanguage.EN -> en
    AppLanguage.PT -> pt
}

internal fun firstMonthCaution(practice: FirstMonthPractice, language: AppLanguage): String =
    if (practice == FirstMonthPractice.FIRST_FRIDAYS) language.firstMonthText(
        "El Directorio 171 advierte contra la vana credulidad: esta práctica no sustituye la fe vivida según el Evangelio ni la participación en la Misa dominical, que tiene primacía. El n. 174 recuerda que no debe darse un valor excesivo al signo temporal.",
        "Directory 171 warns against vain credulity: this practice does not replace faith lived according to the Gospel or participation in Sunday Mass, which takes precedence. No. 174 reminds us not to overvalue the temporal sign.",
        "O Diretório 171 alerta contra a vã credulidade: esta prática não substitui a fé vivida segundo o Evangelho nem a participação na Missa dominical, que tem primazia. O n. 174 recorda que não se deve dar valor excessivo ao sinal temporal."
    ) else language.firstMonthText(
        "El Directorio 174 advierte contra dar un valor excesivo al signo temporal. La Comunión se vive en el contexto de la celebración eucarística; esta devoción es una ocasión para vivir el misterio pascual con María.",
        "Directory 174 warns against overvaluing the temporal sign. Communion belongs within the context of the Eucharistic celebration; this devotion is an opportunity to live the Paschal Mystery with Mary.",
        "O Diretório 174 adverte contra dar valor excessivo ao sinal temporal. A Comunhão é vivida no contexto da celebração eucarística; esta devoção é uma ocasião para viver o mistério pascal com Maria."
    )

internal data class FirstMonthContent(
    val title: String, val definition: String, val conditions: List<String>,
    val promise: String, val sources: List<Pair<String, String>>,
)

internal fun firstMonthContent(practice: FirstMonthPractice, lang: AppLanguage): FirstMonthContent {
    fun t(es: String, en: String, pt: String) = lang.firstMonthText(es, en, pt)
    val directory = "https://www.vatican.va/roman_curia/congregations/ccdds/documents/rc_con_ccdds_doc_20020513_vers-direttorio_" +
        (if (lang == AppLanguage.ES) "sp" else "en") + ".html"
    val catechism67 = t("https://www.vatican.va/archive/catechism_sp/p1s1c2a1_sp.html",
        "https://www.vatican.va/content/catechism/en/part_one/section_one/chapter_two/article_1/iii_christ_jesus_mediator_and_fullness_of_all_revelation.index.html",
        "https://www.vatican.va/archive/cathechism_po/index_new/p1s1c2_50-141_po.html")
    val privateRevelation = t("CEC 67 · Revelaciones privadas", "CCC 67 · Private revelations", "CIC 67 · Revelações privadas") to catechism67
    return when (practice) {
        FirstMonthPractice.FIRST_FRIDAYS -> FirstMonthContent(
            t("Sagrado Corazón de Jesús", "Sacred Heart of Jesus", "Sagrado Coração de Jesus"),
            t("Nueve primeros viernes consecutivos dedicados al amor de Cristo y a la reparación. Es una devoción recomendada por la Iglesia, no una obligación.",
                "Nine consecutive first Fridays devoted to Christ's love and reparation. The Church recommends this devotion; it is not an obligation.",
                "Nove primeiras sextas-feiras consecutivas dedicadas ao amor de Cristo e à reparação. É uma devoção recomendada pela Igreja, não uma obrigação."),
            listOf(
                t("Recibir dignamente la Comunión el primer viernes de cada mes.", "Receive Communion worthily on the first Friday of each month.", "Comungar dignamente na primeira sexta-feira de cada mês."),
                t("Vivir la práctica con intención de reparación al Corazón de Jesús.", "Make the devotion with the intention of reparation to the Heart of Jesus.", "Viver a devoção com a intenção de reparação ao Coração de Jesus."),
                t("Si tienes conciencia de pecado grave, acude antes al sacramento de la Reconciliación (CEC 1385).", "If conscious of grave sin, seek the sacrament of Reconciliation before Communion (CCC 1385).", "Se tiver consciência de pecado grave, procure antes o sacramento da Reconciliação (CIC 1385).")
            ),
            t("El Directorio 171 recuerda la Gran Promesa comunicada a santa Margarita María de Alacoque. La carta LXXXVII a la madre de Saumaise (mayo de 1688, datación editorial) habla de la gracia del arrepentimiento final y del auxilio de Cristo al morir. Es revelación privada, no una garantía automática de salvación.",
                "Directory 171 recalls the Great Promise communicated to Saint Margaret Mary Alacoque. Letter LXXXVII to Mother de Saumaise (May 1688, editorial dating) speaks of the grace of final repentance and Christ's help at death. It is private revelation, not an automatic guarantee of salvation.",
                "O Diretório 171 recorda a Grande Promessa comunicada a santa Margarida Maria Alacoque. A carta LXXXVII à madre de Saumaise (maio de 1688, datação editorial) fala da graça do arrependimento final e do auxílio de Cristo na morte. É revelação privada, não uma garantia automática de salvação."),
            listOf(
                t("Directorio sobre la piedad popular, 171 y 174", "Directory on Popular Piety, 171 and 174", "Diretório sobre a Piedade Popular, 171 e 174 (em inglês)") to directory,
                t("Carta LXXXVII · Gauthey, 1915, t. II, pp. 397–398 (FR)", "Letter LXXXVII · Gauthey, 1915, vol. II, pp. 397–398 (FR)", "Carta LXXXVII · Gauthey, 1915, t. II, pp. 397–398 (FR)") to "https://archive.org/details/vieetoeuvre02alac",
                t("Miserentissimus Redemptor (EN)", "Miserentissimus Redemptor", "Miserentissimus Redemptor (EN)") to "https://www.vatican.va/content/pius-xi/en/encyclicals/documents/hf_p-xi_enc_19280508_miserentissimus-redemptor.html",
                t("Haurietis Aquas (EN)", "Haurietis Aquas", "Haurietis Aquas (EN)") to "https://www.vatican.va/content/pius-xii/en/encyclicals/documents/hf_p-xii_enc_15051956_haurietis-aquas.html",
                t("CEC 1385 · Preparación para comulgar", "CCC 1385 · Preparation for Communion", "CIC 1385 · Preparação para comungar") to
                    t("https://www.vatican.va/archive/catechism_sp/p2s2c1a3_sp.html", "https://www.vatican.va/content/catechism/en/part_two/section_two/chapter_one/article_3/vi_the_paschal_banquet.index.html", "https://www.vatican.va/archive/cathechism_po/index_new/p2s2cap1_1210-1419_po.html"),
                privateRevelation
            )
        )
        FirstMonthPractice.FIRST_SATURDAYS -> FirstMonthContent(
            t("Inmaculado Corazón de María", "Immaculate Heart of Mary", "Imaculado Coração de Maria"),
            t("Cinco primeros sábados consecutivos de reparación al Inmaculado Corazón, según el relato de sor Lucía en Pontevedra (1925), devoción aprobada por el obispo de Leiria el 13 de septiembre de 1939. La Iglesia la reconoce entre las expresiones de piedad popular (Directorio 174); no es una obligación.",
                "Five consecutive first Saturdays of reparation to the Immaculate Heart, according to Sister Lucia's account at Pontevedra (1925), a devotion approved by the Bishop of Leiria on September 13, 1939. The Church recognizes it as an expression of popular piety (Directory 174); it is not an obligation.",
                "Cinco primeiros sábados consecutivos de reparação ao Imaculado Coração, segundo o relato de irmã Lúcia em Pontevedra (1925), devoção aprovada pelo bispo de Leiria em 13 de setembro de 1939. A Igreja a reconhece entre as expressões da piedade popular (Diretório 174); não é uma obrigação."),
            listOf(
                t("Confesión sacramental y Comunión el primer sábado. La confesión puede hacerse en los días anteriores o posteriores, siempre que se comulgue en gracia.", "Sacramental confession and Communion on the first Saturday. Confession may take place on preceding or following days, provided Communion is received in a state of grace.", "Confissão sacramental e Comunhão no primeiro sábado. A confissão pode ser feita nos dias anteriores ou posteriores, desde que se comungue em estado de graça."),
                t("Rezar cinco decenas del Rosario.", "Pray five decades of the Rosary.", "Rezar um terço."),
                t("Hacer compañía a la Virgen otros quince minutos meditando los misterios del Rosario.", "Spend another fifteen minutes keeping Mary company while meditating on the mysteries of the Rosary.", "Fazer companhia à Virgem por mais quinze minutos, meditando os mistérios do Rosário."),
                t("Vivirlo todo con intención de reparación al Inmaculado Corazón de María.", "Do all of this with the intention of reparation to the Immaculate Heart of Mary.", "Viver tudo isso com a intenção de reparação ao Imaculado Coração de Maria.")
            ),
            t("Según el relato de sor Lucía, María prometió su asistencia a la hora de la muerte con las gracias necesarias para la salvación. Es revelación privada, no una garantía automática de salvación.",
                "According to Sister Lucia's account, Mary promised her assistance at death with the graces needed for salvation. It is private revelation, not an automatic guarantee of salvation.",
                "Segundo o relato de irmã Lúcia, Maria prometeu sua assistência na hora da morte com as graças necessárias à salvação. É revelação privada, não uma garantia automática de salvação."),
            listOf(
                t("Directorio sobre la piedad popular, 174", "Directory on Popular Piety, 174", "Diretório sobre a Piedade Popular, 174 (em inglês)") to directory,
                t("Santuario de Fátima · Primeros sábados (PT)", "Shrine of Fatima · First Saturdays (PT)", "Santuário de Fátima · Primeiros sábados") to
                    "https://www.fatima.pt/pt/news/devocao-cinco-primeiros-sabados",
                t("Santuario de Fátima · Relato de sor Lucía (EN)", "Shrine of Fatima · Sister Lucia's account", "Santuário de Fátima · Relato de irmã Lúcia (EN)") to "https://www.fatima.pt/en/pages/narrative-of-the-apparitions-",
                privateRevelation
            )
        )
    }
}

/** Civil clock, injectable for deterministic screen fixtures. */
internal val LocalFirstMonthDateProvider = staticCompositionLocalOf<() -> LocalDate> { LocalDate::now }

@Composable
internal fun FirstFridaysScreen(
    store: UserPreferencesStore,
    language: AppLanguage,
    noticeSettings: NoticeSettings? = null,
    todayProvider: () -> LocalDate = LocalFirstMonthDateProvider.current,
    onOpenReminders: () -> Unit,
) {
    val observed by store.firstMonthSeries.collectAsState<FirstMonthSeriesSnapshot, FirstMonthSeriesSnapshot?>(initial = null)
    val snapshot = observed ?: FirstMonthSeriesSnapshot(false, emptyMap())
    val commands by PersonalDataCommands.states.collectAsState()
    val scope = rememberCoroutineScope()
    var today by remember { mutableStateOf(todayProvider()) }
    var dateChanged by remember { mutableStateOf(false) }
    val currentDateProvider by rememberUpdatedState(todayProvider)
    LaunchedEffect(Unit) {
        while (true) {
            val actual = currentDateProvider()
            if (actual != today) { today = actual; dateChanged = true }
            delay(30_000)
        }
    }
    val styles = LocalAppTextStyles.current
    val design = LocalAppDesign.current
    val palette = design.palette
    val uri = LocalUriHandler.current
    val is24Hour = com.example.ui.components.rememberClock24Hour()
    fun t(es: String, en: String, pt: String) = language.firstMonthText(es, en, pt)
    val locale = remember(language) { Locale.forLanguageTag(t("es-ES", "en-US", "pt-BR")) }
    val dateFormat = remember(locale) { DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG).withLocale(locale) }
    val shortDateFormat = remember(locale) { DateTimeFormatter.ofPattern(t("d 'de' MMMM", "MMMM d", "d 'de' MMMM"), locale) }
    fun month(date: LocalDate) = date.month.getDisplayName(TextStyle.FULL, locale)
    var segment by rememberSaveable { mutableIntStateOf(0) }
    val practice = FirstMonthPractice.entries[segment]
    val series = snapshot[practice]
    val content = firstMonthContent(practice, language)
    val status = series.status(practice, today)
    val corrupt = practice in snapshot.invalidPractices
    val key = "preferences:" + FirstMonthSeriesCodec.key(practice)
    val saving = commands[key]?.status == PersonalDataCommands.Status.SAVING
    val failed = commands[key]?.status == PersonalDataCommands.Status.ERROR
    val currentDate = practice.dateIn(YearMonth.from(today))
    val canStartWithMark = today >= currentDate
    val isFriday = practice == FirstMonthPractice.FIRST_FRIDAYS
    val weekday = if (isFriday) t("Primer viernes", "First Friday", "Primeira sexta-feira")
        else t("Primer sábado", "First Saturday", "Primeiro sábado")
    val nextStart = requireNotNull(FirstMonthSeries.start(practice, today).nextDate(practice, today))
    val pending = series.nextDate(practice, today)
    val canMark = series.canMark(practice, today)
    val startDoneLabel = if (isFriday)
        t("Ya comulgué el ${currentDate.format(shortDateFormat)} · Registrar ${month(currentDate)}",
            "I received Communion on ${currentDate.format(shortDateFormat)} · Record ${month(currentDate)}",
            "Já comunguei em ${currentDate.format(shortDateFormat)} · Registrar ${month(currentDate)}")
    else t("Ya realicé la práctica del ${currentDate.format(shortDateFormat)} · Registrar ${month(currentDate)}",
        "I completed the devotion on ${currentDate.format(shortDateFormat)} · Record ${month(currentDate)}",
        "Já fiz a prática de ${currentDate.format(shortDateFormat)} · Registrar ${month(currentDate)}")
    var confirmation by rememberSaveable { mutableStateOf<String?>(null) }
    var includeCurrent by rememberSaveable { mutableStateOf(false) }
    var confirmationDate by rememberSaveable { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()
    val dock = appDockInset()
    fun checkedDate(): LocalDate? {
        val actual = currentDateProvider()
        if (actual != today) { today = actual; dateChanged = true; return null }
        dateChanged = false
        return actual
    }
    fun start(done: Boolean) {
        val actual = checkedDate() ?: return
        scope.launch { store.startFirstMonthSeries(practice, actual, done) }
    }
    fun askRestart() {
        includeCurrent = false
        confirmation = practice.name
        confirmationDate = today.toString()
    }
    AppPageLayout(
        modifier = Modifier.testTag("first_fridays_screen"),
        kind = AppPageKind.Reader,
        header = { AppDetailHeader(title = firstFridaysTitle(language), assetPath = "heroes/lumen/spiritual.jpg", titleTag = "first_fridays_title") }
    ) { header ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("first_month_list"), state = listState,
            contentPadding = PaddingValues(bottom = dock + 32.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item("header") { header() }
            item("segments") {
                AppSegmentedTabs(
                    listOf(t("Viernes", "Fridays", "Sextas"), t("Sábados", "Saturdays", "Sábados")),
                    selectedIndex = segment, onSelect = { segment = it },
                    modifier = Modifier.testTag("first_month_segments"),
                    optionTags = listOf("first_month_friday_tab", "first_month_saturday_tab"),
                    optionDescriptions = listOf(
                        t("Primeros viernes", "First Fridays", "Primeiras sextas-feiras"),
                        t("Primeros sábados", "First Saturdays", "Primeiros sábados")
                    )
                )
            }
            item("practice_title") { AppSectionHeader(content.title) }
            item("progress") {
                Column(Modifier.padding(horizontal = design.spacing.gutter)) {
                    AppCard(Modifier.fillMaxWidth().testTag("first_month_${practice.name}")) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (observed == null) {
                                Text(t("Cargando seguimiento…", "Loading progress…", "Carregando acompanhamento…"), style = styles.body, color = palette.textSecondary)
                            } else if (!snapshot.storageAvailable) {
                                Text(t("No se pudo leer el seguimiento.", "Could not read progress.", "Não foi possível ler o acompanhamento."), style = styles.body, color = palette.textPrimary)
                                AppSecondaryButton(t("Reintentar lectura", "Retry reading", "Tentar ler novamente"), { store.retryRead() })
                            } else if (corrupt) {
                                Text(t("El registro de esta serie no se puede leer. Puedes reiniciarlo o restaurar una copia.", "This series cannot be read. You can restart it or restore a backup.", "Não foi possível ler esta série. Você pode reiniciá-la ou restaurar uma cópia."),
                                    style = styles.body, color = palette.textPrimary, modifier = Modifier.testTag("first_month_corrupt"))
                                AppSecondaryButton(t("Empezar de nuevo", "Start again", "Recomeçar"), { askRestart() },
                                    enabled = !saving, destructive = true, modifier = Modifier.fillMaxWidth().testTag("first_month_restart_${practice.name}"))
                            } else {
                                val count = series.completedCount(practice, today)
                                Text(t("$count de ${practice.requiredMonths}", "$count of ${practice.requiredMonths}", "$count de ${practice.requiredMonths}"),
                                    style = styles.title2, color = palette.textPrimary,
                                    modifier = Modifier.testTag("first_month_progress_${practice.name}").semantics {
                                        liveRegion = LiveRegionMode.Polite
                                        contentDescription = t("$count de ${practice.requiredMonths} meses registrados",
                                            "$count of ${practice.requiredMonths} months recorded", "$count de ${practice.requiredMonths} meses registrados")
                                    })
                                val waitingForFirst = status == FirstMonthSeriesStatus.ACTIVE && count == 0 && pending != null && pending > today
                                val stateText = when (status) {
                                    FirstMonthSeriesStatus.NOT_STARTED -> t("Todavía no has empezado.", "You haven't started yet.", "Você ainda não começou.")
                                    FirstMonthSeriesStatus.ACTIVE -> if (waitingForFirst)
                                        t("Inicio programado.", "Start scheduled.", "Início programado.")
                                    else t("Serie en curso.", "Series in progress.", "Série em andamento.")
                                    FirstMonthSeriesStatus.BROKEN -> t("Ha quedado un mes sin registrar. Si lo deseas, puedes empezar otra serie.", "A month was left unrecorded. You can start another series if you wish.", "Um mês ficou sem registro. Se desejar, você pode começar outra série.")
                                    FirstMonthSeriesStatus.COMPLETE -> t("Has registrado todos los meses de la serie.", "You have recorded every month in the series.", "Você registrou todos os meses da série.")
                                    FirstMonthSeriesStatus.CLOCK_BEFORE_START -> t("La fecha del dispositivo es anterior al inicio guardado. Comprueba el reloj.", "The device date is before the saved start. Check the clock.", "A data do dispositivo é anterior ao início salvo. Confira o relógio.")
                                }
                                Text(stateText, style = styles.body, color = palette.textPrimary, modifier = Modifier.testTag("first_month_state_${practice.name}"))
                                when (status) {
                                    FirstMonthSeriesStatus.NOT_STARTED -> {
                                        AppPrimaryButton(t("Empezar en ${month(nextStart)}", "Start in ${month(nextStart)}", "Começar em ${month(nextStart)}"),
                                            { start(false) }, enabled = !saving, modifier = Modifier.fillMaxWidth().testTag("first_month_start_${practice.name}"))
                                        Text("$weekday: ${nextStart.format(dateFormat)}", style = styles.footnote, color = palette.textSecondary,
                                            modifier = Modifier.testTag("first_month_date_${practice.name}"))
                                        if (canStartWithMark) AppSecondaryButton(startDoneLabel, { start(true) }, enabled = !saving,
                                            modifier = Modifier.fillMaxWidth().testTag("first_month_start_done_${practice.name}"))
                                    }
                                    FirstMonthSeriesStatus.ACTIVE -> {
                                        if (pending != null) {
                                            Text((if (canMark) "$weekday: " else t("Próximo: ", "Next: ", "Próximo: ")) + pending.format(dateFormat),
                                                style = styles.body, color = palette.textPrimary, modifier = Modifier.testTag("first_month_date_${practice.name}"))
                                            if (canMark) {
                                                val label = if (isFriday) t("Registrar el primer viernes de ${month(pending)}", "Record the first Friday of ${month(pending)}", "Registrar a primeira sexta-feira de ${month(pending)}")
                                                    else t("Registrar el primer sábado de ${month(pending)}", "Record the first Saturday of ${month(pending)}", "Registrar o primeiro sábado de ${month(pending)}")
                                                AppPrimaryButton(label, {
                                                    checkedDate()?.let { actual -> scope.launch { store.markFirstMonthSeries(practice, actual) } }
                                                }, enabled = !saving, modifier = Modifier.fillMaxWidth().testTag("first_month_mark_${practice.name}"))
                                            }
                                        }
                                        AppSecondaryButton(t("Empezar de nuevo", "Start again", "Recomeçar"), { askRestart() },
                                            enabled = !saving, destructive = true, modifier = Modifier.fillMaxWidth().testTag("first_month_restart_${practice.name}"))
                                    }
                                    FirstMonthSeriesStatus.BROKEN, FirstMonthSeriesStatus.COMPLETE -> {
                                        AppSecondaryButton(t("Empezar otra serie", "Start another series", "Começar outra série"), { askRestart() },
                                            enabled = !saving, modifier = Modifier.fillMaxWidth().testTag("first_month_restart_${practice.name}"))
                                    }
                                    FirstMonthSeriesStatus.CLOCK_BEFORE_START -> {
                                        AppSecondaryButton(t("Empezar de nuevo", "Start again", "Recomeçar"), { askRestart() },
                                            enabled = !saving, destructive = true, modifier = Modifier.fillMaxWidth().testTag("first_month_restart_${practice.name}"))
                                    }
                                }
                            }
                            if (dateChanged) Text(t("Ha cambiado el día; las fechas se han actualizado.", "The day has changed; the dates have been updated.", "O dia mudou; as datas foram atualizadas."),
                                style = styles.footnote, color = palette.textSecondary, modifier = Modifier.testTag("first_month_date_changed").semantics { liveRegion = LiveRegionMode.Polite })
                            if (failed) Text(t("No se guardó el cambio. Vuelve a elegir la acción.", "The change was not saved. Choose the action again.", "A alteração não foi salva. Escolha a ação novamente."),
                                style = styles.body, color = palette.textPrimary, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                        }
                    }
                }
            }
            item("definition") {
                Column(Modifier.padding(horizontal = design.spacing.gutter), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(content.definition, style = styles.body, color = palette.textPrimary)
                    Text(t("Lleva aquí tu propio registro. No guarda confesiones ni certifica el cumplimiento espiritual; la Misa del domingo sigue siendo lo principal.",
                        "Keep your own record here. It does not store confessions or certify spiritual fulfillment; Sunday Mass remains central.",
                        "Mantenha aqui seu próprio registro. Ele não guarda confissões nem certifica o cumprimento espiritual; a Missa de domingo continua sendo o principal."),
                        style = styles.footnote, color = palette.textSecondary)
                }
            }
            item("notice") {
                val pref = noticeSettings?.takeIf { it.available }?.pref(NoticeType.FIRST_FRIDAY_SATURDAY)
                val label = when (pref?.enabled) {
                    true -> t("Activado", "On", "Ativado")
                    false -> t("Desactivado", "Off", "Desativado")
                    null -> t("Estado no disponible", "Status unavailable", "Estado indisponível")
                }
                val time = clock(pref?.hour ?: NoticeType.FIRST_FRIDAY_SATURDAY.defaultHour,
                    pref?.minute ?: NoticeType.FIRST_FRIDAY_SATURDAY.defaultMinute, is24Hour, language)
                AppListGroup {
                    AppListRow(title = t("Avisos opcionales", "Optional reminders", "Avisos opcionais"),
                        subtitle = "$label · " + t("Víspera, $time", "Eve, $time", "Véspera, $time"),
                        leadingIcon = AppIcons.pair(AppIconSlot.REMINDERS).first,
                        onClick = onOpenReminders, modifier = Modifier.testTag("first_fridays_reminders"))
                }
            }
            item("conditions_header") { AppSectionHeader(t("Cómo vivirla", "Living the devotion", "Como viver a devoção")) }
            item("conditions") {
                Column(Modifier.padding(horizontal = design.spacing.gutter), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    content.conditions.forEach { condition ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("•", style = styles.body, color = palette.textPrimary)
                            Text(condition, style = styles.body, color = palette.textPrimary, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
            item("promise_header") { AppSectionHeader(t("Promesa y alcance", "Promise and meaning", "Promessa e alcance")) }
            item("promise") {
                Column(Modifier.padding(horizontal = design.spacing.gutter), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(content.promise, style = styles.body, color = palette.textPrimary)
                    Text(firstMonthCaution(practice, language),
                        style = styles.body, color = palette.textPrimary)
                }
            }
            item("sources_header") { AppSectionHeader(t("Fuentes", "Sources", "Fontes")) }
            item("sources") {
                AppListGroup {
                    content.sources.distinctBy { it.second }.forEachIndexed { index, (label, url) ->
                        AppTextButton(label, onClick = { runCatching { uri.openUri(url) } },
                            modifier = Modifier.testTag("first_month_source_$index"),
                            trailingIcon = Icons.AutoMirrored.Outlined.OpenInNew,
                            externalDestinationDescription = t("Se abre en el navegador", "Opens in the browser", "Abre no navegador"))
                    }
                }
            }
        }
    }
    confirmation?.let { name ->
        val target = FirstMonthPractice.valueOf(name)
        val targetStatus = snapshot[target].status(target, today)
        val destructive = target in snapshot.invalidPractices || targetStatus == FirstMonthSeriesStatus.ACTIVE ||
            targetStatus == FirstMonthSeriesStatus.CLOCK_BEFORE_START
        AppDialog(onDismiss = { confirmation = null },
            title = t("¿Empezar otra serie?", "Start another series?", "Começar outra série?"),
            tag = "first_month_restart_dialog") {
            Column(Modifier.padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(t("El registro anterior se sustituirá por una nueva serie.", "The previous record will be replaced with a new series.", "O registro anterior será substituído por uma nova série."),
                    style = styles.body, color = palette.textPrimary)
                if (canStartWithMark) {
                    val options = listOf(false to t("Empezar en ${month(nextStart)}", "Start in ${month(nextStart)}", "Começar em ${month(nextStart)}"),
                        true to t("Registrar ${month(currentDate)}: ya realicé la práctica", "Record ${month(currentDate)}: I completed the devotion", "Registrar ${month(currentDate)}: já fiz a prática"))
                    Column(Modifier.selectableGroup()) {
                        options.forEach { (value, label) ->
                            Row(Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                .selectable(selected = includeCurrent == value, role = Role.RadioButton, onClick = { includeCurrent = value })
                                .testTag(if (value) "first_month_restart_count_current" else "first_month_restart_next"),
                                verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = includeCurrent == value, onClick = null)
                                Text(label, style = styles.body, color = palette.textPrimary, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                } else Text("$weekday: ${nextStart.format(dateFormat)}", style = styles.footnote, color = palette.textSecondary)
                AppSecondaryButton(t("Confirmar nueva serie", "Confirm new series", "Confirmar nova série"), {
                    val actual = checkedDate()
                    val done = includeCurrent && canStartWithMark
                    confirmation = null
                    if (actual != null && actual.toString() == confirmationDate) {
                        scope.launch { store.restartFirstMonthSeries(target, actual, done) }
                    } else dateChanged = true
                }, destructive = destructive, modifier = Modifier.fillMaxWidth().testTag("first_month_restart_dialog_confirm"))
                AppSecondaryButton(t("Cancelar", "Cancel", "Cancelar"), { confirmation = null },
                    modifier = Modifier.fillMaxWidth().testTag("first_month_restart_dialog_dismiss"))
            }
        }
    }
}
