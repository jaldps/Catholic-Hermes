package com.example.ui.screens

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.unit.dp
import com.example.data.liturgy.CalendarDate
import com.example.data.liturgy.Martyrology
import com.example.data.liturgy.MartyrologyEntry
import com.example.data.liturgy.saintDateLabel
import com.example.data.liturgy.shown
import com.example.data.models.AppLanguage
import com.example.ui.design.AppCard
import com.example.ui.design.AppDetailHeader
import com.example.ui.design.AppEdgeToEdge
import com.example.ui.design.AppSecondaryCapsule
import com.example.ui.design.AppSegmentedTabs
import com.example.ui.design.appIsLandscapePhone
import com.example.ui.design.appLargeText
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val PREFS = "martyrology"
private const val ALTERNATIVE = "divinum_officium_es"
private const val LATIN = "latin"

/** The traditional Roman Martyrology, one day at a time. Spanish offers two versions; Latin goes under each entry on request. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MartyrologyScreen(currentLanguage: AppLanguage, today: CalendarDate) {
    val insets = AppEdgeToEdge()
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val palette = design.palette
    val context = LocalContext.current
    val gutter = Modifier.padding(horizontal = design.spacing.gutter)
    fun pick(es: String, en: String, pt: String) = when (currentLanguage) {
        AppLanguage.ES -> es
        AppLanguage.EN -> en
        AppLanguage.PT -> pt
    }

    val prefs = remember(context) { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE) }
    var alternative by remember { mutableStateOf(prefs.getBoolean(ALTERNATIVE, false)) }
    var latin by remember { mutableStateOf(prefs.getBoolean(LATIN, false)) }
    // The chosen day itself, not a distance from today: midnight must not change the text under the reader.
    var epochDay by rememberSaveable { mutableLongStateOf(today.toEpochDay()) }
    val date = CalendarDate.fromEpochDay(epochDay)
    val martyrology = remember(context) { Martyrology { context.assets.open(it) } }
    // The day travels with its text, so a change of day never shows the old entries under the new date.
    val loaded by produceState(Martyrology.cached(date)?.let { date to Result.success(it) }, date) {
        if (value?.first != date) value = date to withContext(Dispatchers.IO) { runCatching { martyrology.forDate(date) } }
    }
    val result = loaded?.takeIf { it.first == date }?.second
    val list = rememberLazyListState()
    val scope = rememberCoroutineScope()
    fun open(day: Long) { epochDay = day; scope.launch { list.scrollToItem(0) } }

    val dateLabel = saintDateLabel(date.month, date.day, currentLanguage)
    val title = pick("Martirologio romano", "Roman Martyrology", "Martirológio Romano")
    // Landscape phone: the controls share rows, so the reading starts on the first screen.
    val wide = appIsLandscapePhone() && !appLargeText()
    val about: @Composable (Modifier) -> Unit = { modifier ->
        Text(
            pick(
                "Texto tradicional, anterior a 1970. Algunos santos tienen hoy otra fecha o ya no figuran en el calendario.",
                "Traditional text, from before 1970. Some saints now have another date or are no longer in the calendar.",
                "Texto tradicional, anterior a 1970. Alguns santos têm hoje outra data ou já não figuram no calendário."
            ),
            style = styles.footnote, color = palette.textSecondary, modifier = modifier
        )
    }
    val days: @Composable (String) -> Unit = { suffix ->
        AppSecondaryCapsule(pick("Anterior", "Previous", "Anterior"), onClick = { open(epochDay - 1) }, tag = "martyrology_previous$suffix")
        AppSecondaryCapsule(pick("Siguiente", "Next", "Seguinte"), onClick = { open(epochDay + 1) }, tag = "martyrology_next$suffix")
    }
    val latinToggle: @Composable () -> Unit = {
        AppSecondaryCapsule(
            if (latin) pick("Ocultar latín", "Hide Latin", "Ocultar latim") else pick("Ver latín", "Show Latin", "Ver latim"),
            onClick = { latin = !latin; prefs.edit().putBoolean(LATIN, latin).apply() }, tag = "martyrology_latin"
        )
    }
    val versions: @Composable (Modifier) -> Unit = { modifier ->
        // The tabs bring their own gutter.
        AppSegmentedTabs(
            options = listOf("Traducción propia", "Divinum Officium"),
            compactOptions = listOf("Propia", "Divinum Off."),
            selectedIndex = if (alternative) 1 else 0,
            onSelect = { alternative = it == 1; prefs.edit().putBoolean(ALTERNATIVE, alternative).apply() },
            modifier = modifier,
            optionTags = listOf("martyrology_version_own", "martyrology_version_do")
        )
    }

    LazyColumn(
        state = list,
        modifier = Modifier.fillMaxSize().semantics { paneTitle = "$title, $dateLabel" }.testTag("martyrology_screen"),
        contentPadding = PaddingValues(bottom = insets.calculateBottomPadding() + 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "header") {
            AppDetailHeader(title = title, meta = dateLabel)
        }
        if (wide) {
            item(key = "about") {
                Row(gutter, horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    about(Modifier.weight(1f))
                    days("")
                    if (currentLanguage != AppLanguage.ES) latinToggle()
                }
            }
            if (currentLanguage == AppLanguage.ES) item(key = "controls") {
                Row(Modifier.padding(end = design.spacing.gutter), verticalAlignment = Alignment.CenterVertically) {
                    versions(Modifier.weight(1f))
                    latinToggle()
                }
            }
        } else {
            item(key = "about") { about(gutter) }
            if (currentLanguage == AppLanguage.ES) item(key = "version") { versions(Modifier) }
            item(key = "controls") {
                FlowRow(gutter, horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    days("")
                    latinToggle()
                }
            }
        }
        if (result == null) item(key = "text") { AppCard(gutter) { Spacer(Modifier.fillMaxWidth().height(320.dp)) } }
        else {
            val entries = result.getOrNull()
            item(key = "text") {
                AppCard(gutter.testTag("martyrology_text")) {
                    if (entries == null) Text(
                        pick("No se pudo abrir el texto de este día.", "Could not open this day’s text.", "Não foi possível abrir o texto deste dia."),
                        style = styles.body, color = palette.textPrimary
                    ) else SelectionContainer {
                        Column(Modifier.widthIn(max = design.spacing.readingMaxWidth), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            entries.forEach { Entry(it.shown(currentLanguage, alternative), it.latin.takeIf { latin }) }
                            Entry(Martyrology.Closing.get(currentLanguage), Martyrology.CLOSING_LATIN.takeIf { latin })
                        }
                    }
                }
            }
            if (entries != null) item(key = "credit") {
                val gaps = when (currentLanguage) {
                    AppLanguage.ES -> alternative && entries.any { it.spanishAlternative == null }
                    AppLanguage.EN -> entries.any { it.ownEnglish }
                    AppLanguage.PT -> false
                }
                val source = when {
                    currentLanguage == AppLanguage.ES && !alternative ->
                        "Traducción propia de esta app, a partir del latín. Latín: Divinum Officium (MIT)."
                    gaps -> pick(
                        "Texto: Divinum Officium (MIT). Las entradas que le faltan en este día van en la traducción propia de esta app.",
                        "Text: Divinum Officium (MIT). Entries it lacks for this day were translated from the Latin for this app.",
                        ""
                    )
                    else -> pick("Texto: Divinum Officium (MIT).", "Text: Divinum Officium (MIT).", "Texto: Divinum Officium (MIT).")
                }
                Text(source, style = styles.footnote, color = palette.textSecondary, modifier = gutter.testTag("martyrology_credit"))
            }
        }
        item(key = "days") {
            FlowRow(
                gutter.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                days("_end")
                if (epochDay != today.toEpochDay()) AppSecondaryCapsule(pick("Hoy", "Today", "Hoje"), onClick = { open(today.toEpochDay()) }, tag = "martyrology_today")
            }
        }
    }
}

@Composable
private fun Entry(text: String, latin: String?) {
    val styles = LocalAppTextStyles.current
    val palette = LocalAppDesign.current.palette
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(text, style = styles.reading, color = palette.textPrimary)
        // The «la» span tells screen readers the language; without «locl» off, EB Garamond would print every u as v.
        if (latin != null) Text(
            AnnotatedString(latin, SpanStyle(localeList = LocaleList("la"))),
            style = styles.reading.copy(fontFeatureSettings = "'locl' 0"), color = palette.textSecondary
        )
    }
}
