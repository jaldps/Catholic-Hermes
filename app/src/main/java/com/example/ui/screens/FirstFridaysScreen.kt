package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.data.models.AppLanguage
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
import java.util.Locale

internal fun firstFridaysTitle(language: AppLanguage) =
    language.firstMonthText("Primeros viernes y sábados", "First Fridays and Saturdays", "Primeiras sextas-feiras e primeiros sábados")

private fun AppLanguage.firstMonthText(es: String, en: String, pt: String) = when (this) {
    AppLanguage.ES -> es
    AppLanguage.EN -> en
    AppLanguage.PT -> pt
}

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
            t("La Gran Promesa, transmitida en los escritos de santa Margarita María de Alacoque (carta a la madre de Saumaise, mayo de 1688), se refiere a la gracia del arrepentimiento final y al auxilio de Cristo al morir. Es revelación privada, no una garantía automática de salvación.",
                "The Great Promise, handed down in Saint Margaret Mary Alacoque's writings (letter to Mother de Saumaise, May 1688), concerns the grace of final repentance and Christ's help at death. It is private revelation, not an automatic guarantee of salvation.",
                "A Grande Promessa, transmitida nos escritos de santa Margarida Maria Alacoque (carta à madre de Saumaise, maio de 1688), refere-se à graça do arrependimento final e ao auxílio de Cristo na morte. É revelação privada, não uma garantia automática de salvação."),
            listOf(
                t("Directorio sobre la piedad popular, 171", "Directory on Popular Piety, 171", "Diretório sobre a Piedade Popular, 171 (em inglês)") to directory,
                t("Gran Promesa · Fuente parroquial (EN)", "Great Promise · Parish source", "Grande Promessa · Fonte paroquial (EN)") to "https://www.holycrossvt.org/nine-first-fridays-devotion-of-reparation-to-the-sacred-heart-of-our-lord",
                t("CEC 1385 · Preparación para comulgar", "CCC 1385 · Preparation for Communion", "CIC 1385 · Preparação para comungar") to
                    t("https://www.vatican.va/archive/catechism_sp/p2s2c1a3_sp.html", "https://www.vatican.va/content/catechism/en/part_two/section_two/chapter_one/article_3/vi_the_paschal_banquet.index.html", "https://www.vatican.va/archive/cathechism_po/index_new/p2s2cap1_1210-1419_po.html"),
                privateRevelation
            )
        )
        FirstMonthPractice.FIRST_SATURDAYS -> FirstMonthContent(
            t("Inmaculado Corazón de María", "Immaculate Heart of Mary", "Imaculado Coração de Maria"),
            t("Cinco primeros sábados consecutivos de reparación al Inmaculado Corazón, según el relato de sor Lucía en Pontevedra (1925). La Iglesia recomienda esta devoción vinculada a Fátima; no es una obligación.",
                "Five consecutive first Saturdays of reparation to the Immaculate Heart, according to Sister Lucia's account at Pontevedra (1925). The Church recommends this devotion linked to Fatima; it is not an obligation.",
                "Cinco primeiros sábados consecutivos de reparação ao Imaculado Coração, segundo o relato de irmã Lúcia em Pontevedra (1925). A Igreja recomenda essa devoção ligada a Fátima; não é uma obrigação."),
            listOf(
                t("Confesión sacramental y Comunión en estado de gracia el primer sábado; la confesión puede hacerse otro día.", "Sacramental confession and Communion in a state of grace on the first Saturday; confession may take place on another day.", "Confissão sacramental e Comunhão em estado de graça no primeiro sábado; a confissão pode ser feita em outro dia."),
                t("Rezar cinco decenas del Rosario.", "Pray five decades of the Rosary.", "Rezar um terço."),
                t("Dedicar otros quince minutos a meditar los misterios del Rosario.", "Spend an additional fifteen minutes meditating on the mysteries of the Rosary.", "Dedicar mais quinze minutos à meditação dos mistérios do Rosário."),
                t("Vivirlo todo con intención de reparación al Inmaculado Corazón de María.", "Do all of this with the intention of reparation to the Immaculate Heart of Mary.", "Viver tudo isso com a intenção de reparação ao Imaculado Coração de Maria.")
            ),
            t("Según el relato de sor Lucía, María prometió su asistencia a la hora de la muerte con las gracias necesarias para la salvación. Es revelación privada, no una garantía automática de salvación.",
                "According to Sister Lucia's account, Mary promised her assistance at death with the graces needed for salvation. It is private revelation, not an automatic guarantee of salvation.",
                "Segundo o relato de irmã Lúcia, Maria prometeu sua assistência na hora da morte com as graças necessárias à salvação. É revelação privada, não uma garantia automática de salvação."),
            listOf(
                t("Directorio sobre la piedad popular, 174", "Directory on Popular Piety, 174", "Diretório sobre a Piedade Popular, 174 (em inglês)") to directory,
                t("Santuario de Fátima · Primeros sábados", "Shrine of Fatima · First Saturdays", "Santuário de Fátima · Primeiros sábados") to
                    t("https://www.fatima.pt/es/pages/primeros-sabados", "https://www.fatima.pt/en/pages/first-saturdays", "https://www.fatima.pt/pt/pages/primeiros-sabados"),
                t("Santuario de Fátima · Relato de sor Lucía (EN)", "Shrine of Fatima · Sister Lucia's account", "Santuário de Fátima · Relato de irmã Lúcia (EN)") to "https://www.fatima.pt/en/pages/narrative-of-the-apparitions-",
                privateRevelation
            )
        )
    }
}

@Composable
internal fun FirstFridaysScreen(store: UserPreferencesStore, language: AppLanguage, onOpenReminders: () -> Unit) {
    val observed by store.firstMonthSeries.collectAsState<FirstMonthSeriesSnapshot, FirstMonthSeriesSnapshot?>(initial = null)
    val snapshot = observed ?: FirstMonthSeriesSnapshot(false, emptyMap())
    val commands by PersonalDataCommands.states.collectAsState()
    val scope = rememberCoroutineScope()
    var today by remember { mutableStateOf(LocalDate.now()) }
    LaunchedEffect(Unit) { while (true) { today = LocalDate.now(); delay(30_000) } }
    val styles = LocalAppTextStyles.current
    val design = LocalAppDesign.current
    val palette = design.palette
    val uri = LocalUriHandler.current
    fun t(es: String, en: String, pt: String) = language.firstMonthText(es, en, pt)
    val dateFormat = remember(language) { DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG).withLocale(
        Locale.forLanguageTag(if (language == AppLanguage.PT) "pt-BR" else language.code)) }
    var confirmation by rememberSaveable { mutableStateOf<String?>(null) }
    var includeCurrent by rememberSaveable { mutableStateOf(false) }
    var confirmationDate by rememberSaveable { mutableStateOf<String?>(null) }
    val dock = appDockInset()
    AppPageLayout(
        modifier = Modifier.testTag("first_fridays_screen"),
        kind = AppPageKind.Reader,
        header = { AppDetailHeader(title = firstFridaysTitle(language), assetPath = "heroes/lumen/spiritual.jpg", titleTag = "first_fridays_title") }
    ) { header ->
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = dock + 32.dp)) {
            item("header") { header() }
            item("intro") {
                Column(Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(t("El seguimiento es personal. No registra confesiones ni certifica el cumplimiento espiritual; la Misa dominical conserva su primacía.",
                        "This is a personal record. It does not record confessions or certify spiritual fulfilment; Sunday Mass retains its primacy.",
                        "O acompanhamento é pessoal. Não registra confissões nem certifica o cumprimento espiritual; a Missa dominical mantém sua primazia."),
                        style = styles.body, color = palette.textPrimary)
                    AppListRow(title = t("Avisos opcionales", "Optional reminders", "Avisos opcionais"),
                        subtitle = t("La víspera, a las 19:00 por defecto", "The evening before, at 7 pm by default", "Na véspera, às 19h por padrão"),
                        onClick = onOpenReminders, modifier = Modifier.testTag("first_fridays_reminders"))
                }
            }
            FirstMonthPractice.entries.forEach { practice ->
                item(practice.name) {
                    val series = snapshot[practice]
                    val content = firstMonthContent(practice, language)
                    val status = series.status(practice, today)
                    val corrupt = practice in snapshot.invalidPractices
                    val key = "preferences:" + FirstMonthSeriesCodec.key(practice)
                    val saving = commands[key]?.status == PersonalDataCommands.Status.SAVING
                    val failed = commands[key]?.status == PersonalDataCommands.Status.ERROR
                    val currentDate = practice.dateIn(YearMonth.from(today))
                    val canStartWithMark = today >= currentDate
                    fun update(done: Boolean, restart: Boolean) {
                        val actual = LocalDate.now()
                        if (actual != today) { today = actual; return }
                        scope.launch {
                            if (restart) store.restartFirstMonthSeries(practice, actual, done)
                            else store.startFirstMonthSeries(practice, actual, done)
                        }
                    }
                    fun ask(done: Boolean) { includeCurrent = done; confirmation = practice.name; confirmationDate = today.toString() }
                    Column(Modifier.padding(horizontal = design.spacing.gutter, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        AppSectionHeader(content.title)
                        AppCard(Modifier.fillMaxWidth().testTag("first_month_${practice.name}")) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                if (observed == null) {
                                    Text(t("Cargando seguimiento…", "Loading progress…", "Carregando acompanhamento…"), style = styles.body, color = palette.textSecondary)
                                } else if (!snapshot.storageAvailable) {
                                    Text(t("No se pudo leer el seguimiento.", "Could not read progress.", "Não foi possível ler o acompanhamento."), style = styles.body, color = palette.textPrimary)
                                    AppSecondaryButton(t("Reintentar lectura", "Retry reading", "Tentar ler novamente"), { store.retryRead() })
                                } else if (corrupt) {
                                    Text(t("El registro de esta serie no se puede leer. Puedes reiniciarlo o restaurar una copia.", "This series cannot be read. You can restart it or restore a backup.", "Não foi possível ler esta série. Você pode reiniciá-la ou restaurar uma cópia."), style = styles.body, color = palette.textPrimary)
                                    AppSecondaryButton(t("Empezar de nuevo", "Start again", "Recomeçar"), { ask(false) }, enabled = !saving, destructive = true)
                                } else {
                                    val count = series.completedCount(practice, today)
                                    Text(t("$count de ${practice.requiredMonths}", "$count of ${practice.requiredMonths}", "$count de ${practice.requiredMonths}"),
                                        style = styles.title2, color = palette.textPrimary,
                                        modifier = Modifier.testTag("first_month_progress_${practice.name}").semantics { liveRegion = LiveRegionMode.Polite })
                                    val stateText = when (status) {
                                        FirstMonthSeriesStatus.NOT_STARTED -> t("Todavía no has iniciado el seguimiento.", "You have not started tracking yet.", "Você ainda não iniciou o acompanhamento.")
                                        FirstMonthSeriesStatus.ACTIVE -> t("Serie en curso.", "Series in progress.", "Série em andamento.")
                                        FirstMonthSeriesStatus.BROKEN -> t("Ha quedado un mes sin registrar. Si lo deseas, puedes comenzar otra serie.", "A month was left unrecorded. You can begin another series whenever you wish.", "Um mês ficou sem registro. Se desejar, você pode começar outra série.")
                                        FirstMonthSeriesStatus.COMPLETE -> t("Has registrado todos los meses de la serie.", "You have recorded every month in the series.", "Você registrou todos os meses da série.")
                                        FirstMonthSeriesStatus.CLOCK_BEFORE_START -> t("La fecha del dispositivo es anterior al inicio guardado. Comprueba el reloj.", "The device date is before the saved start. Check the clock.", "A data do dispositivo é anterior ao início salvo. Confira o relógio.")
                                    }
                                    Text(stateText, style = styles.body, color = palette.textPrimary)
                                    val pending = series.nextDate(practice, today)
                                    if (pending != null) Text(
                                        t("Fecha pendiente: ", "Pending date: ", "Data pendente: ") + pending.format(dateFormat),
                                        style = styles.body, color = palette.textPrimary, modifier = Modifier.testTag("first_month_date_${practice.name}"))
                                    if (status == FirstMonthSeriesStatus.NOT_STARTED) {
                                        val firstDate = FirstMonthSeries.start(practice, today).nextDate(practice, today)
                                        AppPrimaryButton(if (today > currentDate) t("Empezar el próximo mes", "Start next month", "Começar no próximo mês") else t("Empezar", "Start", "Começar"), { update(false, false) }, enabled = !saving,
                                            modifier = Modifier.fillMaxWidth().testTag("first_month_start_${practice.name}"))
                                        firstDate?.let { Text(t("Inicio previsto: ", "Planned start: ", "Início previsto: ") + it.format(dateFormat), style = styles.footnote, color = palette.textSecondary) }
                                        if (canStartWithMark) AppSecondaryButton(t("Ya hice la práctica de este mes", "I already made this month's devotion", "Já fiz a prática deste mês"),
                                            { update(true, false) }, enabled = !saving, modifier = Modifier.fillMaxWidth().testTag("first_month_start_done_${practice.name}"))
                                    } else {
                                        AppPrimaryButton(t("Marcar este mes", "Mark this month", "Marcar este mês"), {
                                            val actual = LocalDate.now()
                                            if (actual == today) scope.launch {
                                                store.markFirstMonthSeries(practice, actual)
                                            } else today = actual
                                        }, enabled = !saving && series.canMark(practice, today), modifier = Modifier.fillMaxWidth().testTag("first_month_mark_${practice.name}"))
                                        AppSecondaryButton(t("Empezar de nuevo", "Start again", "Recomeçar"), { ask(false) }, enabled = !saving, destructive = true,
                                            modifier = Modifier.fillMaxWidth().testTag("first_month_restart_${practice.name}"))
                                        if (canStartWithMark) AppSecondaryButton(t("Reiniciar contando este mes ya realizado", "Restart counting this month already completed", "Recomeçar contando este mês já realizado"),
                                            { ask(true) }, enabled = !saving, destructive = true, modifier = Modifier.fillMaxWidth())
                                    }
                                }
                                if (failed) Text(t("No se guardó el cambio. Vuelve a elegir la acción.", "The change was not saved. Choose the action again.", "A alteração não foi salva. Escolha a ação novamente."),
                                    style = styles.body, color = palette.textPrimary, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                            }
                        }
                        Text(content.definition, style = styles.body, color = palette.textPrimary)
                        AppSectionHeader(t("Cómo vivirla", "Living the devotion", "Como viver a devoção"))
                        content.conditions.forEach { Text("• " + it, style = styles.body, color = palette.textPrimary) }
                        AppSectionHeader(t("Promesa y alcance", "Promise and meaning", "Promessa e alcance"))
                        Text(content.promise, style = styles.body, color = palette.textPrimary)
                        AppListGroup {
                            content.sources.forEach { (label, url) ->
                                AppListRow(title = label, onClick = { runCatching { uri.openUri(url) } })
                            }
                        }
                    }
                }
            }
        }
    }
    confirmation?.let { name ->
        val practice = FirstMonthPractice.valueOf(name)
        AppConfirmDialog(title = t("¿Empezar de nuevo?", "Start again?", "Recomeçar?"),
            message = if (includeCurrent) t("Se borrará el registro anterior y se iniciará una serie contando la práctica de este mes que ya has realizado.", "The previous record will be cleared and a new series will count this month's devotion you have already completed.", "O registro anterior será apagado e uma nova série contará a prática deste mês que você já realizou.")
                else t("Se borrará el registro anterior y comenzarás una nueva serie en la próxima fecha que corresponda.", "The previous record will be cleared and a new series will begin on the next eligible date.", "O registro anterior será apagado e uma nova série começará na próxima data correspondente."),
            confirmLabel = t("Empezar de nuevo", "Start again", "Recomeçar"), dismissLabel = t("Cancelar", "Cancel", "Cancelar"),
            destructive = true, tag = "first_month_restart_dialog",
            onConfirm = {
                val actual = LocalDate.now()
                val done = includeCurrent
                confirmation = null
                if (actual.toString() == confirmationDate) scope.launch {
                    store.restartFirstMonthSeries(practice, actual, done)
                } else today = actual
            }, onDismiss = { confirmation = null })
    }
}
