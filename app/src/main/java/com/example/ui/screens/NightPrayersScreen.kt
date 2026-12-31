package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.audio.LiturgicalTtsManager
import com.example.data.liturgy.LiturgicalCalendar
import com.example.data.liturgy.LiturgicalSeason
import com.example.data.liturgy.ScriptureReference
import com.example.data.models.AppLanguage
import com.example.data.models.ComplineOffice
import com.example.data.models.VaticanPrayer
import com.example.data.repository.CatholicDataRepository
import com.example.ui.components.CandlePart
import com.example.ui.components.CandlelightButton
import com.example.ui.components.CandlelightPage
import com.example.ui.components.CandlelightPrayer
import com.example.ui.components.CandlelightState
import com.example.ui.components.CandlelightTheme
import com.example.ui.components.rememberCandlelight
import com.example.ui.design.AppBackHandler
import com.example.ui.design.rememberFirstAsset
import com.example.ui.design.AppCard
import com.example.ui.design.AppReadingBar
import com.example.ui.design.appIsLandscapePhone
import com.example.ui.design.appReadingMeasure
import com.example.ui.design.appWindowSize
import com.example.ui.design.appDockInset
import com.example.ui.design.AppGlassIconButton
import com.example.ui.design.AppGlassSurface
import com.example.ui.design.AppKitChip
import com.example.ui.design.AppMenuChip
import com.example.ui.design.AppMenuItem
import com.example.ui.design.AppPrimaryCapsule
import com.example.ui.design.AppProgressBar
import com.example.ui.design.AppSecondaryCapsule
import com.example.ui.design.AppTransportBar
import com.example.ui.design.appScreenInsets
import com.example.ui.design.lumenGlass
import com.example.ui.design.lumenPress
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private fun AppLanguage.pick(es: String, en: String, pt: String): String = when (this) {
    AppLanguage.ES -> es
    AppLanguage.EN -> en
    AppLanguage.PT -> pt
}

/** The sigla the office prints before the two voices of a versicle. */
private const val VersicleSigil = "V/."
private const val ResponseSigil = "R/."
private val Sigla = listOf(VersicleSigil, ResponseSigil)

/** The Nunc Dimittis is Luke 2, 29-32, so its stichs carry the Gospel's figures. */
private const val NuncDimittisFirstVerse = 29

/**
 * Latin the office prints but the bundled office does not carry as data: the
 * Confiteor, the opening of Psalm 91 and the final blessing.
 */
private const val ConfiteorLatin =
    "Confíteor Deo omnipoténti, et vobis, fratres, quia peccávi nimis cogitatióne, " +
        "verbo, ópere et omissióne: mea culpa, mea culpa, mea máxima culpa..."
private const val PsalmLatin =
    "Qui hábitat in protectióne Altíssimi, in umbra Omnipoténtis commorábitur. " +
        "Dicet Dómino: Refúgium meum et fortitúdo mea, Deus meus, in quo confídam..."
private const val ConcludingLatin =
    "Noctem quiétam et finem perféctum concédat nobis Dóminus omnípotens. Amen."

/**
 * Compline, the Ignatian examen and the traditional night prayer.
 *
 * [openOffice] is the office whose reader is open (0 = Compline, 1 = Examen,
 * 2 = Traditional, -1 = the default ritual). The host preserves deep links.
 */
@Composable
fun NightPrayersScreen(
    repository: CatholicDataRepository,
    ttsManager: LiturgicalTtsManager,
    currentLanguage: AppLanguage,
    modifier: Modifier = Modifier,
    /** The host screen's title and view switcher, set as the first rows. */
    header: LazyListScope.() -> Unit = {},
    openOffice: Int = -1,
    onOpenOffice: (Int) -> Unit = {}
) {
    val compline = repository.complineOffice
    val examenSteps = repository.ignatianExamenSteps
    val prayers = repository.vaticanPrayers
    val isPlayingAudio by ttsManager.isPlaying.collectAsState()
    val selectedOffice = if (openOffice in 0..2) openOffice else 2
    // Changing office or leaving the screen ends the narration (and its notification).
    DisposableEffect(selectedOffice) { onDispose { ttsManager.leaveScreen() } }

    // Keep progress when switching between the three panels.
    var examenDone by rememberSaveable { mutableStateOf(listOf<Int>()) }
    var examenIndex by rememberSaveable { mutableIntStateOf(0) }
    var traditionalDone by rememberSaveable { mutableStateOf(listOf<Int>()) }
    var traditionalIndex by rememberSaveable { mutableIntStateOf(0) }

    val traditionalSteps = remember(prayers, currentLanguage) { ritualSteps(prayers, currentLanguage, morning = false) }
    val listState = rememberLazyListState()
    val nightHeader: LazyListScope.() -> Unit = {
        header()
        item(key = "night_offices") {
            NightOfficePicker(currentLanguage, selectedOffice, onOpenOffice)
        }
    }
    if (selectedOffice != 2) AppBackHandler { onOpenOffice(-1) }
    val seasonalAntiphon = remember(compline) { seasonalAntiphonIndex(compline) }

    Box(
        modifier
            .fillMaxSize()
            .testTag("night_prayers_screen")
    ) {
        when (selectedOffice) {
            0 -> {
                val psalmVerses by key(repository, currentLanguage) {
                    produceState<List<String>?>(null) {
                        value = withContext(Dispatchers.IO) {
                            repository.referenceVerses(ScriptureReference("psa", 90, 1, 16), currentLanguage)
                                .map { it.text.get(currentLanguage) }
                                .takeIf { it.size == 16 && it.none(String::isBlank) }
                        }
                    }
                }
                ComplineView(compline, ttsManager, isPlayingAudio, currentLanguage, seasonalAntiphon, nightHeader, listState, psalmVerses)
            }
            1 -> {
                GuidedOfficeView(
                    title = currentLanguage.pick("Examen Ignaciano", "Ignatian Examen", "Exame Inaciano"),
                    intro = currentLanguage.pick(
                        "Cinco pasos de San Ignacio para revisar el día ante Dios.",
                        "St. Ignatius's five steps to review the day before God.",
                        "Cinco passos de Santo Inácio para rever o dia diante de Deus."
                    ),
                    steps = examenSteps.map {
                        GuidedStep(
                            title = stripStepNumber(it.title.get(currentLanguage)),
                            description = it.description.get(currentLanguage),
                            prayer = it.guidedPrayer.get(currentLanguage),
                            guidance = null,
                            number = it.stepNumber
                        )
                    },
                    done = examenDone.toSet(),
                    onDone = { examenDone = it.toList() },
                    selectedIndex = examenIndex,
                    onSelect = { examenIndex = it },
                    progressLabel = currentLanguage.pick("Progreso del examen", "Examen progress", "Progresso do exame"),
                    completionTitle = currentLanguage.pick("Examen completado", "Examen complete", "Exame concluído"),
                    completionText = currentLanguage.pick(
                        "Descansa en la paz y el perdón de Nuestro Señor Jesucristo. Que la Virgen María y los santos Ángeles custodien tu sueño.",
                        "Rest in the peace and the forgiveness of Our Lord Jesus Christ. May the Virgin Mary and the holy Angels keep watch over your sleep.",
                        "Descansa na paz e no perdão de Nosso Senhor Jesus Cristo. Que a Virgem Maria e os santos Anjos guardem o teu sono."
                    ),
                    ttsTag = "examen_tts_button",
                    rootTag = "night_examen_reader",
                    ttsManager = ttsManager,
                    isNarrating = isPlayingAudio,
                    currentLanguage = currentLanguage,
                    header = nightHeader,
                    listState = listState
                )
            }
            else -> {
                GuidedOfficeView(
                    title = nightRitualTitle.get(currentLanguage),
                    intro = currentLanguage.pick(
                        "Nueve oraciones sencillas antes de dormir, de la señal de la cruz a la acción de gracias por el día.",
                        "Nine simple prayers before sleep, from the sign of the cross to thanks for the day.",
                        "Nove orações simples antes de dormir, do sinal da cruz à ação de graças pelo dia."
                    ),
                    steps = traditionalSteps,
                    done = traditionalDone.toSet(),
                    onDone = { traditionalDone = it.toList() },
                    selectedIndex = traditionalIndex,
                    onSelect = { traditionalIndex = it },
                    progressLabel = currentLanguage.pick("Progreso de la oración", "Prayer progress", "Progresso da oração"),
                    completionTitle = currentLanguage.pick("Oración completada", "Prayer complete", "Oração concluída"),
                    completionText = currentLanguage.pick(
                        "Descansa en la paz del Señor. Que la Virgen María y los santos Ángeles custodien tu sueño.",
                        "Rest in the peace of the Lord. May the Virgin Mary and the holy Angels keep watch over your sleep.",
                        "Descansa na paz do Senhor. Que a Virgem Maria e os santos Anjos guardem o teu sono."
                    ),
                    ttsTag = "tradicional_tts_button",
                    rootTag = "night_traditional_reader",
                    ttsManager = ttsManager,
                    isNarrating = isPlayingAudio,
                    currentLanguage = currentLanguage,
                    header = nightHeader,
                    listState = listState
                )
            }
        }
    }
}

/** Regina Cæli in Eastertide, Salve Regina otherwise. */
private fun seasonalAntiphonIndex(compline: ComplineOffice): Int {
    val season = runCatching { LiturgicalCalendar.dayInfo(LiturgicalCalendar.today()).season }.getOrNull()
    val antiphons = compline.marianAntiphons
    val index = if (season == LiturgicalSeason.EASTER) {
        antiphons.indexOfFirst { it.titleLatin.startsWith("Regina", ignoreCase = true) }
    } else {
        antiphons.indexOfFirst { it.titleLatin.startsWith("Salve", ignoreCase = true) }
    }
    return index.coerceAtLeast(0)
}

private fun stripStepNumber(title: String): String = title.replace(Regex("^\\s*\\d+\\s*[.)]\\s*"), "")

@Composable
private fun NightOfficePicker(language: AppLanguage, selectedOffice: Int, onOpen: (Int) -> Unit) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val tiles = listOf(
        Triple(2, nightRitualTitle.get(language), Icons.Outlined.Bedtime),
        Triple(0, language.pick("Devocional", "Devotional", "Devocional"), Icons.Outlined.AutoStories),
        Triple(1, language.pick("Examen Ignaciano", "Ignatian Examen", "Exame Inaciano"), Icons.Outlined.NightsStay)
    )
    Row(
        Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter, vertical = 8.dp)
            .height(IntrinsicSize.Min).testTag("night_office_picker"),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        tiles.forEach { (office, label, icon) ->
            val active = office == selectedOffice
            val tag = when (office) {
                0 -> "night_office_compline"
                1 -> "night_office_examen"
                else -> "night_office_traditional"
            }
            AppGlassSurface(
                modifier = Modifier.weight(1f).fillMaxHeight().heightIn(min = 84.dp)
                    .then(if (active) Modifier.border(1.5.dp, design.palette.accent, design.shapes.listGroup) else Modifier)
                    .lumenPress({ onOpen(office) }, role = Role.Tab, shape = design.shapes.listGroup)
                    .testTag(tag).semantics { selected = active },
                shape = design.shapes.listGroup,
                lifted = false,
                contentPadding = PaddingValues(horizontal = 5.dp, vertical = 10.dp)
            ) {
                Column(
                    Modifier.fillMaxWidth().align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val ink = if (active) design.palette.accent else design.palette.textPrimary
                    Icon(icon, contentDescription = null, tint = ink, modifier = Modifier.size(22.dp))
                    Text(label, style = styles.footnote, color = ink, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

internal fun LazyListScope.morningRitual(
    prayers: List<VaticanPrayer>,
    language: AppLanguage,
    expanded: Boolean,
    onToggle: () -> Unit
) {
    item(key = "morning_ritual") {
        val design = LocalAppDesign.current
        val styles = LocalAppTextStyles.current
        AppGlassSurface(
            Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter, vertical = 12.dp)
                .testTag("morning_ritual").semantics {
                    stateDescription = if (expanded) language.pick("Expandido", "Expanded", "Expandido")
                    else language.pick("Contraído", "Collapsed", "Recolhido")
                },
            onClick = onToggle,
            contentPadding = PaddingValues(design.spacing.cardPadding)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(Icons.Outlined.WbTwilight, null, tint = design.palette.accent, modifier = Modifier.size(24.dp))
                Text(language.pick("Ritual de la mañana", "Morning ritual", "Ritual da manhã"),
                    style = styles.headline, color = design.palette.textPrimary, modifier = Modifier.weight(1f))
                Icon(Icons.Outlined.KeyboardArrowDown, null, tint = design.palette.textSecondary,
                    modifier = Modifier.size(24.dp).graphicsLayer { rotationZ = if (expanded) 180f else 0f })
            }
        }
    }
    if (expanded) {
        itemsIndexed(ritualSteps(prayers, language, morning = true), key = { _, step -> "morning_ritual_${step.number}" }) { _, step ->
            val design = LocalAppDesign.current
            AppCard(Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter).padding(bottom = 10.dp)
                .testTag("morning_ritual_${step.number}")) {
                Text(step.title, style = LocalAppTextStyles.current.title3, color = design.palette.textPrimary,
                    modifier = Modifier.semantics { heading() })
                Spacer(Modifier.height(8.dp))
                SelectionContainer { LiturgicalText(step.prayer) }
                if (!step.guidance.isNullOrBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(step.guidance, style = LocalAppTextStyles.current.footnote, color = design.palette.textSecondary)
                }
            }
        }
    }
}

// -------------------------------------------------------------------- compline

@Composable
private fun ComplineView(
    compline: ComplineOffice,
    ttsManager: LiturgicalTtsManager,
    isNarrating: Boolean,
    currentLanguage: AppLanguage,
    seasonalAntiphon: Int,
    header: LazyListScope.() -> Unit,
    listState: LazyListState,
    psalmVerses: List<String>?
) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    val title = currentLanguage.pick("Devocional", "Devotional", "Devocional")
    var showReading by rememberSaveable { mutableStateOf(false) }

    var selectedMarianAntiphonIndex by rememberSaveable { mutableIntStateOf(seasonalAntiphon) }
    // Held per part, so scrolling a part out of the lazy window keeps its Latin open.
    var latinParts by rememberSaveable { mutableStateOf(listOf<Int>()) }
    fun toggleLatin(part: Int) {
        latinParts = if (part in latinParts) latinParts - part else latinParts + part
    }
    val currentAntiphon = compline.marianAntiphons.getOrNull(selectedMarianAntiphonIndex)
        ?: compline.marianAntiphons.firstOrNull()

    val sections = remember(compline, currentLanguage, psalmVerses) { complineSections(compline, currentLanguage, psalmVerses) }
    // The whole office, in order, for the voice, which takes its V/. and R/. as turns.
    val officeText = (sections.map { it.spoken } + currentAntiphon?.translatedText?.get(currentLanguage).orEmpty())
        .filter { it.isNotBlank() }.joinToString("\n\n").trim()

    val candle = rememberCandlelight(auto = false)
    var candlePart by rememberSaveable { mutableIntStateOf(0) }
    val partCount = sections.size + if (currentAntiphon != null) 1 else 0
    val at = candlePart.coerceIn(0, partCount - 1)
    val section = sections.getOrNull(at)
    fun showPart(part: Int) { if (isNarrating) ttsManager.stop(); candlePart = part }
    CandlelightPrayer(candle, currentLanguage, CandlelightPage(
        key = at,
        artAsset = rememberFirstAsset(NightArt, "heroes/night_sky.jpg"),
        place = currentLanguage.pick("Parte ${at + 1} de $partCount", "Part ${at + 1} of $partCount", "Parte ${at + 1} de $partCount"),
        kicker = section?.caption ?: currentLanguage.pick("Antífona mariana final", "Final Marian antiphon", "Antífona mariana final"),
        title = section?.reference ?: currentAntiphon?.titleTranslation?.get(currentLanguage),
        parts = listOf(CandlePart("office") {
            Column {
                if (section != null) {
                    if (section.number in latinParts) { LiturgicalText(section.latin, muted = true, latin = true); Spacer(Modifier.height(16.dp)) }
                    section.body(this)
                } else if (currentAntiphon != null) {
                    LiturgicalText(currentAntiphon.latinText, muted = true, latin = true)
                    Spacer(Modifier.height(14.dp))
                    LiturgicalText(currentAntiphon.translatedText.get(currentLanguage))
                }
            }
        }),
        onPrevious = if (at > 0) ({ showPart(at - 1) }) else null,
        onNext = if (at < partCount - 1) ({ showPart(at + 1) }) else null,
        onRestart = { showPart(0) },
        listening = isNarrating,
        // Here the voice reads the part in view, not the whole office.
        onListen = {
            if (isNarrating) ttsManager.stop()
            else ttsManager.speakSingle(section?.spoken ?: currentAntiphon?.translatedText?.get(currentLanguage).orEmpty(), title = title)
        },
        onText = { showReading = true },
        onFinish = { showPart(0) }
    ))

    val window = appWindowSize()
    val portrait = window.height >= window.width
    val dockInset = appDockInset()
    val sheetWidth = appReadingMeasure(currentLanguage) + design.spacing.cardPadding * 2
    Box(Modifier.fillMaxSize()) {
    LazyColumn(
        Modifier
            .fillMaxSize()
            .testTag("night_compline_reader"),
        state = listState,
        contentPadding = PaddingValues(bottom = if (portrait) dockInset + 104.dp else appScreenInsets().calculateBottomPadding() + 48.dp)
    ) {
        header()
        item(key = "devotional_heading") {
            PrayerSectionHeader(title)
            if (!portrait) AppGlassIconButton(
                icon = Icons.Outlined.TextFields,
                contentDescription = currentLanguage.pick("Tamaño del texto", "Text size", "Tamanho do texto"),
                onClick = { showReading = true },
                modifier = Modifier.padding(horizontal = design.spacing.gutter),
                tag = "compline_text_settings"
            )
        }
        item(key = "listen") {
            Box(Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter), contentAlignment = Alignment.TopCenter) {
            Column(Modifier.then(if (portrait || appIsLandscapePhone()) Modifier.widthIn(max = sheetWidth) else Modifier).fillMaxWidth()) {
                Text(
                    text = compline.selectionNote.get(currentLanguage),
                    style = styles.footnote,
                    color = p.textSecondary
                )
                if (!portrait) Spacer(Modifier.height(16.dp))
                if (!portrait) AppSecondaryCapsule(
                    label = if (isNarrating) currentLanguage.pick("Detener", "Stop", "Parar")
                    else currentLanguage.pick("Escuchar la oración", "Listen to the prayer", "Ouvir a oração"),
                    onClick = { if (isNarrating) ttsManager.stop() else ttsManager.speakSingle(officeText, title = title) },
                    icon = if (isNarrating) Icons.Filled.Stop else Icons.Outlined.Headphones,
                    tag = "compline_tts_button",
                    modifier = Modifier.semantics {
                        stateDescription = if (isNarrating) currentLanguage.pick("Narrando", "Narrating", "Narrando")
                        else currentLanguage.pick("Detenido", "Stopped", "Parado")
                    }
                )
                if (!portrait && isNarrating) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        currentLanguage.pick("Narrando la oración…", "Reading the prayer aloud…", "Narrando a oração…"),
                        style = styles.footnote,
                        color = p.textSecondary
                    )
                }
                Spacer(Modifier.height(12.dp))
                CandlelightButton(currentLanguage, candle)
            }
            }
            Spacer(Modifier.height(if (portrait) 8.dp else 12.dp))
        }

        sections.forEach { section ->
            item(key = "part${section.number}") {
                OfficePart(
                    number = section.number,
                    caption = section.caption,
                    reference = section.reference,
                    latinText = section.latin,
                    latinShown = section.number in latinParts,
                    onToggleLatin = { toggleLatin(section.number) },
                    currentLanguage = currentLanguage, sheetWidth = sheetWidth,
                    body = section.body
                )
            }
        }

        if (currentAntiphon != null) {
            item(key = "part8") {
                PartHeading(
                    number = 8,
                    caption = currentLanguage.pick("Antífona mariana final", "Final Marian antiphon", "Antífona mariana final"),
                    reference = currentAntiphon.seasonTag.get(currentLanguage),
                    sheetWidth = if (portrait || appIsLandscapePhone()) sheetWidth else null,
                    trailing = null
                )
                Box(Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter), contentAlignment = Alignment.TopCenter) {
                Box(Modifier.then(if (portrait || appIsLandscapePhone()) Modifier.widthIn(max = sheetWidth) else Modifier).fillMaxWidth()) {
                    AppMenuChip(
                        label = currentAntiphon.titleLatin,
                        icon = Icons.Outlined.NightsStay,
                        tag = "marian_antiphon_picker",
                        items = compline.marianAntiphons.mapIndexed { index, antiphon ->
                            AppMenuItem(
                                label = antiphon.titleLatin,
                                selected = index == selectedMarianAntiphonIndex,
                                tag = "marian_antiphon_$index",
                                onClick = { selectedMarianAntiphonIndex = index }
                            )
                        }
                    )
                }
                }
                Spacer(Modifier.height(16.dp))
                val antiphonBody: @Composable () -> Unit = {
                    Column {
                        Text(currentAntiphon.titleTranslation.get(currentLanguage), style = styles.title2, color = p.textPrimary)
                        Spacer(Modifier.height(14.dp))
                        LiturgicalText(currentAntiphon.latinText, muted = true, latin = true)
                        Spacer(Modifier.height(14.dp))
                        LiturgicalText(currentAntiphon.translatedText.get(currentLanguage))
                        Spacer(Modifier.height(20.dp))
                        AppSecondaryCapsule(
                            label = if (isNarrating) currentLanguage.pick("Detener", "Stop", "Parar")
                            else currentLanguage.pick(
                                "Escuchar ${currentAntiphon.titleLatin}",
                                "Listen to ${currentAntiphon.titleLatin}",
                                "Ouvir ${currentAntiphon.titleLatin}"
                            ),
                            onClick = {
                                if (isNarrating) ttsManager.stop()
                                else ttsManager.speakSingle(
                                    currentAntiphon.translatedText.get(currentLanguage),
                                    title = currentAntiphon.titleTranslation.get(currentLanguage)
                                )
                            },
                            icon = if (isNarrating) Icons.Filled.Stop else Icons.Outlined.Headphones,
                            tag = "marian_antiphon_tts"
                        )
                    }
                }
                if (portrait) Box(Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter), contentAlignment = Alignment.TopCenter) {
                    AppCard(Modifier.widthIn(max = sheetWidth).testTag("night_antiphon_card")) {
                        SelectionContainer { antiphonBody() }
                    }
                } else AppGlassSurface(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = design.spacing.gutter)
                        .testTag("night_antiphon_card"),
                    contentPadding = PaddingValues(design.spacing.cardPadding)
                ) {
                    antiphonBody()
                }
            }
        }
    }
    if (portrait) AppReadingBar(
        textLabel = currentLanguage.pick("Texto: tamaño y tipo de letra", "Text: size and typeface", "Texto: tamanho e tipo de letra"),
        onText = { showReading = true }, textTag = "compline_text_settings",
        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = dockInset + 12.dp),
        onListen = { if (isNarrating) ttsManager.stop() else ttsManager.speakSingle(officeText, title = title) },
        listening = isNarrating,
        listenLabel = currentLanguage.pick("Escuchar la oración", "Listen to the prayer", "Ouvir a oração"),
        pauseLabel = currentLanguage.pick("Detener", "Stop", "Parar"),
        listeningStops = true,
        listenTag = "compline_tts_button"
    )
    }

    if (showReading) CandlelightTheme(candle) { PrayerReadingSheet(currentLanguage) { showReading = false } }
}

/** One part of the office: its text on the page and by candlelight, and what the voice says of it. */
private class OfficeSection(
    val number: Int, val caption: String, val reference: String?, val latin: String, val spoken: String,
    val body: @Composable ColumnScope.() -> Unit
)

private fun complineSections(compline: ComplineOffice, language: AppLanguage, psalmVerses: List<String>?): List<OfficeSection> {
    fun spoken(vararg texts: String) = texts.filter { it.isNotBlank() }.joinToString("\n\n")
    return listOf(
        OfficeSection(1, language.pick("Invocación inicial", "Opening versicle", "Invocação inicial"), "Deus in adiutórium",
            compline.openingVerseLatin, compline.openingVerseTranslation.get(language)
        ) { LiturgicalText(compline.openingVerseTranslation.get(language)) },
        OfficeSection(2, language.pick("Acto penitencial", "Penitential act", "Ato penitencial"), "Confiteor Deo omnipotenti",
            ConfiteorLatin, compline.confiteorText.get(language)
        ) { LiturgicalText(compline.confiteorText.get(language)) },
        OfficeSection(3, language.pick("Himno de Completas", "Hymn at Compline", "Hino de Completas"), compline.hymnLatinTitle,
            compline.hymnLatin, compline.hymnTranslation.get(language)
        ) { LiturgicalText(compline.hymnTranslation.get(language)) },
        OfficeSection(4,
            if (psalmVerses != null) language.pick("Salmo completo", "Full psalm", "Salmo completo")
            else language.pick("Extracto del salmo", "Psalm excerpt", "Trecho do salmo"), compline.psalmReference, PsalmLatin,
            spoken(compline.psalmAntiphon.get(language), psalmVerses?.joinToString("\n") ?: compline.psalmText.get(language))
        ) {
            AntiphonLine(compline.psalmAntiphon.get(language))
            Spacer(Modifier.height(16.dp))
            (psalmVerses ?: stichs(compline.psalmText.get(language))).forEachIndexed { index, stich -> VerseLine(index + 1, stich) }
        },
        OfficeSection(5, language.pick("Lectura breve y responsorio", "Short reading and responsory", "Leitura breve e responsório"),
            compline.readingReference.get(language), compline.responsoryLatin,
            spoken(compline.readingText.get(language), compline.responsoryTranslation.get(language))
        ) {
            LiturgicalText(compline.readingText.get(language))
            Spacer(Modifier.height(22.dp))
            Text(language.pick("Responsorio breve", "Short responsory", "Responsório breve"),
                style = LocalAppTextStyles.current.footnote, color = LocalAppDesign.current.palette.textSecondary)
            Spacer(Modifier.height(8.dp))
            LiturgicalText(compline.responsoryTranslation.get(language))
        },
        OfficeSection(6, language.pick("Cántico evangélico (Nunc Dimittis)", "Gospel canticle (Nunc Dimittis)", "Cântico evangélico (Nunc Dimittis)"),
            "Canticum Simeonis (Lc 2, 29-32)", "${compline.canticleAntiphon.get(language)}\n\n" + compline.canticleOfSimeonLatin,
            spoken(compline.canticleAntiphon.get(language), compline.canticleOfSimeonTranslation.get(language))
        ) {
            AntiphonLine(compline.canticleAntiphon.get(language))
            Spacer(Modifier.height(16.dp))
            val canticle = compline.canticleOfSimeonTranslation.get(language).split("\n\n")
            canticle.first().split("\n").map { it.trim() }.filter { it.isNotEmpty() }
                .forEachIndexed { index, stich -> VerseLine(NuncDimittisFirstVerse + index, stich) }
            val doxology = canticle.drop(1).joinToString("\n\n").trim()
            if (doxology.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                LiturgicalText(doxology)
            }
        },
        OfficeSection(7, language.pick("Oración conclusiva y bendición", "Concluding prayer and blessing", "Oração conclusiva e bênção"),
            "Oratio et Benedictio", ConcludingLatin, spoken(compline.concludingPrayer.get(language), compline.blessing.get(language))
        ) {
            LiturgicalText(compline.concludingPrayer.get(language))
            Spacer(Modifier.height(16.dp))
            LiturgicalText(compline.blessing.get(language), muted = true)
        }
    )
}

/** A part's heading: numbered glass circle, caption, reference, optional trailing toggle. */
@Composable
private fun PartHeading(number: Int, caption: String, reference: String?, sheetWidth: Dp? = null, trailing: (@Composable () -> Unit)?) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    Box(Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter), contentAlignment = Alignment.TopCenter) {
    Row(
        Modifier
            .then(if (sheetWidth != null) Modifier.widthIn(max = sheetWidth) else Modifier)
            .fillMaxWidth()
            .padding(top = 36.dp, bottom = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(32.dp).lumenGlass(CircleShape, lifted = false), contentAlignment = Alignment.Center) {
            Text("$number", style = styles.footnote, color = p.textPrimary)
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(caption, style = styles.headline, color = p.textPrimary, modifier = Modifier.semantics { heading() })
            if (!reference.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(reference, style = styles.footnote.copy(fontStyle = FontStyle.Italic), color = p.textSecondary)
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
    }
    }
}

/** One part of the office: heading, its Latin on demand, the vernacular text. */
@Composable
private fun OfficePart(
    number: Int,
    caption: String,
    reference: String?,
    latinText: String,
    latinShown: Boolean,
    onToggleLatin: () -> Unit,
    currentLanguage: AppLanguage,
    sheetWidth: Dp,
    body: @Composable ColumnScope.() -> Unit
) {
    val design = LocalAppDesign.current
    val window = appWindowSize()
    val portrait = window.height >= window.width
    PartHeading(number, caption, reference, sheetWidth = if (portrait || appIsLandscapePhone()) sheetWidth else null) {
        LatinToggle(showing = latinShown, currentLanguage = currentLanguage, onToggle = onToggleLatin)
    }
    val readingBody: @Composable ColumnScope.() -> Unit = {
        AnimatedVisibility(
            visible = latinShown,
            enter = expandVertically(tween(if (design.reduceMotion) 0 else 260)) + fadeIn(tween(if (design.reduceMotion) 0 else 260)),
            exit = shrinkVertically(tween(if (design.reduceMotion) 0 else 220)) + fadeOut(tween(if (design.reduceMotion) 0 else 160))
        ) {
            Column {
                LiturgicalText(text = latinText, muted = true, latin = true)
                Spacer(Modifier.height(16.dp))
            }
        }
        body()
    }
    if (portrait) Box(Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter), contentAlignment = Alignment.TopCenter) {
        AppCard(Modifier.widthIn(max = sheetWidth)) {
            SelectionContainer { Column(content = readingBody) }
        }
    } else if (appIsLandscapePhone()) {
        // Landscape phone: the prayer keeps the same reading measure as in portrait instead of running the whole width.
        Box(Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter), contentAlignment = Alignment.TopCenter) {
            Column(Modifier.widthIn(max = sheetWidth).fillMaxWidth(), content = readingBody)
        }
    } else Column(Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter), content = readingBody)
}

/** The quiet capsule that opens the Latin of one part. */
@Composable
private fun LatinToggle(showing: Boolean, currentLanguage: AppLanguage, onToggle: () -> Unit) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    val label = if (showing) currentLanguage.pick("Ocultar Latín", "Hide Latin", "Ocultar Latim")
    else currentLanguage.pick("Ver Latín", "Show Latin", "Ver Latim")
    val shape = RoundedCornerShape(percent = 50)
    val window = appWindowSize()
    val portrait = window.height >= window.width
    Box(
        Modifier
            .heightIn(min = if (portrait) 48.dp else 44.dp)
            .lumenPress(onToggle, 0.95f, Role.Button)
            .semantics {
                contentDescription = label
                stateDescription = if (showing) currentLanguage.pick("Expandido", "Expanded", "Expandido")
                else currentLanguage.pick("Contraído", "Collapsed", "Recolhido")
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .then(if (showing) Modifier.background(if (portrait) p.brand else p.action, shape) else Modifier.lumenGlass(shape, lifted = false))
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(currentLanguage.pick("Latín", "Latin", "Latim"),
                style = styles.caption, color = if (showing) {
                    if (portrait) p.onBrand else p.onAction
                } else p.textSecondary)
        }
    }
}

/** A psalm or canticle stich with its verse figure in the margin. */
@Composable
private fun VerseLine(number: Int, text: String) {
    val styles = LocalAppTextStyles.current
    val p = LocalAppDesign.current.palette
    val window = appWindowSize()
    val portrait = window.height >= window.width
    Row(Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
        Text(
            "$number",
            style = styles.caption,
            color = if (portrait) p.accent else p.textSecondary,
            textAlign = TextAlign.End,
            modifier = Modifier.width(24.dp).padding(top = 7.dp)
        )
        Spacer(Modifier.width(12.dp))
        Text(withLiturgicalSigla(text, if (portrait) rubricSigil() else prayerQuietSigil()), style = styles.reading, color = p.textPrimary, modifier = Modifier.weight(1f))
    }
}

/** An antiphon: italic, secondary, set off from the psalm it frames. */
@Composable
private fun AntiphonLine(text: String) {
    val styles = LocalAppTextStyles.current
    val p = LocalAppDesign.current.palette
    Text(
        withLiturgicalSigla(text, prayerQuietSigil()),
        style = styles.reading.copy(fontStyle = FontStyle.Italic),
        color = p.textSecondary
    )
}

/**
 * Liturgical text as the office prints it: a line opening with a versicle or
 * response siglum is one voice of a dialogue (siglum in quiet ink, the
 * response set in), everything else a line of the reading face; blank lines
 * are stanza breaks.
 */
@Composable
private fun LiturgicalText(text: String, muted: Boolean = false, latin: Boolean = false) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val body = if (latin) styles.reading.copy(fontStyle = FontStyle.Italic) else styles.reading
    val ink = if (muted) design.palette.textSecondary else design.palette.textPrimary
    val window = appWindowSize()
    val portrait = window.height >= window.width
    val sigil = if (portrait) rubricSigil() else prayerQuietSigil()
    Column(if (portrait) Modifier.fillMaxWidth()
        else Modifier.fillMaxWidth().widthIn(max = design.spacing.readingMaxWidth)) {
        text.split("\n").forEach { rawLine ->
            val line = rawLine.trim()
            if (line.isEmpty()) {
                Spacer(Modifier.height(14.dp))
                return@forEach
            }
            val siglum = Sigla.firstOrNull { line.startsWith(it) }
            Text(
                text = if (siglum == null) withLiturgicalSigla(line, sigil) else buildAnnotatedString {
                    withStyle(sigil) { append(if (siglum == VersicleSigil) VersicleSign else ResponseSign) }
                    append(" ")
                    append(withLiturgicalSigla(line.removePrefix(siglum).trim(), sigil))
                },
                style = body,
                color = ink,
                modifier = Modifier.padding(start = if (siglum == ResponseSigil) 20.dp else 0.dp)
            )
        }
    }
}

/** Continuous prose divided into the stichs a psalter sets one to a line. */
private val StichBreak = Regex("(?<=[.!?»”’'])\\s+")

private fun stichs(text: String): List<String> =
    text.split(StichBreak).map { it.trim() }.filter { it.isNotEmpty() }

// ------------------------------------------------------- guided offices

/** One step of a guided office. */
private data class GuidedStep(
    val title: String,
    val description: String?,
    val prayer: String,
    val guidance: String?,
    val number: Int
)

/**
 * Steps 1-8 are existing Vatican prayer entries by id; step 9, the good-night
 * thanksgiving, has no bundled entry and is carried inline.
 */
private fun ritualSteps(prayers: List<VaticanPrayer>, language: AppLanguage, morning: Boolean): List<GuidedStep> {
    fun prayerById(id: String) = prayers.find { it.id == id }
    fun body(prayer: VaticanPrayer): String {
        val leader = prayer.leaderText.get(language)
        val response = prayer.responseText?.get(language)
        // The guardian angel entry's response is a stray fragment; its leader text is complete.
        return if (prayer.id == "guardian_angel" || response.isNullOrBlank()) leader else "$leader\n\n$response"
    }
    val ids = listOf(
        "persignarse" to true, "our_father" to false, "hail_mary" to false, "glory_be" to false,
        "guardian_angel" to false, "bendita_sea_tu_pureza" to false, "signarse" to true, "immaculate_conception" to false
    )
    val steps = ids.mapNotNull { (id, withGuidance) ->
        prayerById(id)?.let {
            GuidedStep(
                title = it.title.get(language),
                description = null,
                prayer = body(it),
                guidance = if (withGuidance) it.whenToPray.get(language) else null,
                number = 0
            )
        }
    } + GuidedStep(
        title = language.pick("Gracias por el día", "Thanks for the day", "Obrigado pelo dia"),
        description = null,
        prayer = language.pick(
            "Gracias te doy buen Señor y alabo tu gran poder, pues con el alma en el cuerpo me has dejado ${if (morning) "amanecer" else "anochecer"}. Así te pido Señor por tu santísima madre y por el Eterno Padre me dejes ${if (morning) "anochecer" else "amanecer"}, para poder alabar a Jesús, María y José, por los siglos de los siglos. Amén.",
            "I thank you, good Lord, and I praise your great power, for with my soul in my body you have allowed me to see the ${if (morning) "dawn" else "nightfall"}. So I ask you, Lord, through your most holy Mother and through the eternal Father, to let me see the ${if (morning) "nightfall" else "dawn"}, so that I may praise Jesus, Mary and Joseph, for ever and ever. Amen.",
            "Dou-vos graças, bom Senhor, e louvo o vosso grande poder, pois com a alma no corpo me deixastes chegar ao ${if (morning) "amanhecer" else "anoitecer"}. Assim vos peço, Senhor, por vossa santíssima Mãe e pelo Pai eterno, que me deixeis ${if (morning) "anoitecer" else "amanhecer"}, para poder louvar Jesus, Maria e José, pelos séculos dos séculos. Amém."
        ),
        guidance = null,
        number = 0
    )
    return steps.mapIndexed { i, s -> s.copy(number = i + 1) }
}

private const val NightArt = "heroes/lumen/night.jpg"

/** The steps of a ritual, one by one, by candlelight. */
@Composable
private fun RitualCandlelight(
    state: CandlelightState, language: AppLanguage, name: String, steps: List<GuidedStep>, index: Int, art: String,
    onPrayed: () -> Unit, onSelect: (Int) -> Unit, listening: Boolean = false, onListen: (() -> Unit)? = null, onText: (() -> Unit)? = null
) {
    val step = steps.getOrNull(index) ?: return
    CandlelightPrayer(state, language, CandlelightPage(
        key = index,
        artAsset = rememberFirstAsset(art),
        place = language.pick("Paso ${index + 1} de ${steps.size}", "Step ${index + 1} of ${steps.size}", "Passo ${index + 1} de ${steps.size}"),
        kicker = name,
        title = step.title,
        parts = listOfNotNull(
            step.description?.takeIf { it.isNotBlank() }?.let { text -> CandlePart("description") {
                Text(text, style = LocalAppTextStyles.current.callout, color = LocalAppDesign.current.palette.textSecondary)
            } },
            CandlePart("prayer") { LiturgicalText(step.prayer) },
            step.guidance?.takeIf { it.isNotBlank() }?.let { text -> CandlePart("guidance") {
                Text(text, style = LocalAppTextStyles.current.footnote, color = LocalAppDesign.current.palette.textSecondary)
            } }
        ),
        onPrevious = if (index > 0) ({ onSelect(index - 1) }) else null,
        onNext = if (index < steps.lastIndex) ({ onPrayed(); onSelect(index + 1) }) else null,
        onRestart = { onSelect(0) },
        listening = listening, onListen = onListen, onText = onText,
        onFinish = onPrayed
    ))
}

/** Orar › Mañana by candlelight. */
@Composable
internal fun MorningCandlelight(state: CandlelightState, prayers: List<VaticanPrayer>, language: AppLanguage) {
    val steps = remember(prayers, language) { ritualSteps(prayers, language, morning = true) }
    var index by rememberSaveable { mutableIntStateOf(0) }
    var showReading by rememberSaveable { mutableStateOf(false) }
    RitualCandlelight(state, language, language.pick("Ritual de la mañana", "Morning ritual", "Ritual da manhã"), steps,
        index.coerceIn(0, steps.lastIndex), "heroes/lumen/habits.jpg", onPrayed = { if (index == steps.lastIndex) index = 0 }, onSelect = { index = it },
        onText = { showReading = true })
    if (showReading) CandlelightTheme(state) { PrayerReadingSheet(language) { showReading = false } }
}

/**
 * A guided office (the examen, the traditional prayer): one step on stage at
 * a time with the Rosary's transport, a check to mark it, and the steps below.
 */
@Composable
private fun GuidedOfficeView(
    title: String,
    intro: String,
    steps: List<GuidedStep>,
    done: Set<Int>,
    onDone: (Set<Int>) -> Unit,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    progressLabel: String,
    completionTitle: String,
    completionText: String,
    ttsTag: String,
    rootTag: String,
    ttsManager: LiturgicalTtsManager,
    isNarrating: Boolean,
    currentLanguage: AppLanguage,
    header: LazyListScope.() -> Unit,
    listState: LazyListState
) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    var showReading by rememberSaveable { mutableStateOf(false) }
    val index = selectedIndex.coerceIn(0, (steps.size - 1).coerceAtLeast(0))
    val step = steps.getOrNull(index)
    val total = steps.size
    val stepsDoneText = currentLanguage.pick(
        "${done.size} de $total pasos completados",
        "${done.size} of $total steps completed",
        "${done.size} de $total passos concluídos"
    )
    val doneLabel = currentLanguage.pick("Hecho", "Done", "Feito")
    val pendingLabel = currentLanguage.pick("Pendiente", "Pending", "Pendente")
    val window = appWindowSize()
    val portrait = window.height >= window.width
    val dockInset = appDockInset()
    val sheetWidth = appReadingMeasure(currentLanguage) + design.spacing.cardPadding * 2
    // Reserve the measured bar (including its bottom inset) and its 24dp veil,
    // plus a little reading space. No duplicate width/font threshold.
    val density = LocalDensity.current
    var readingBarHeight by remember { mutableStateOf(0.dp) }
    val listRowWidth = sheetWidth + design.spacing.gutter * 2
    fun selectStep(next: Int) {
        if (portrait && next != index && isNarrating) ttsManager.stop()
        onSelect(next)
    }
    val candle = rememberCandlelight(auto = false)
    if (step != null) RitualCandlelight(
        candle, currentLanguage, title, steps, index, NightArt,
        // By candlelight a step is done when the person goes on to the next.
        onPrayed = { onDone(done + step.number) },
        onSelect = { if (isNarrating) ttsManager.stop(); onSelect(it) },
        listening = isNarrating,
        onListen = { if (isNarrating) ttsManager.stop() else ttsManager.speakSingle(step.prayer, title = "$title · ${step.title}") },
        onText = { showReading = true }
    )

    Box(Modifier.fillMaxSize()) {
    LazyColumn(
        Modifier
            .fillMaxSize()
            .testTag(rootTag),
        state = listState,
        contentPadding = PaddingValues(bottom = if (portrait) maxOf(dockInset + 104.dp, readingBarHeight + 28.dp) else appScreenInsets().calculateBottomPadding() + 48.dp)
    ) {
        header()
        item(key = "guided_heading") {
            PrayerSectionHeader(title)
            if (!portrait) AppGlassIconButton(
                icon = Icons.Outlined.TextFields,
                contentDescription = currentLanguage.pick("Tamaño del texto", "Text size", "Tamanho do texto"),
                onClick = { showReading = true },
                modifier = Modifier.padding(horizontal = design.spacing.gutter)
            )
            Box(Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter), contentAlignment = Alignment.TopCenter) {
            Column(Modifier.then(if (portrait || appIsLandscapePhone()) Modifier.widthIn(max = sheetWidth) else Modifier).fillMaxWidth()) {
                Text(intro, style = styles.subhead, color = p.textSecondary)
                Spacer(Modifier.height(20.dp))
                AppProgressBar(
                    if (total == 0) 0f else done.size.toFloat() / total,
                    color = if (total > 0 && done.size == total) p.success else null,
                    modifier = Modifier.semantics {
                        contentDescription = progressLabel
                        stateDescription = stepsDoneText
                    }
                )
                Spacer(Modifier.height(8.dp))
                Text(stepsDoneText, style = styles.footnote, color = p.textSecondary)
                Spacer(Modifier.height(12.dp))
                CandlelightButton(currentLanguage, candle)
            }
            }
        }

        if (step != null) {
            item(key = "stage") {
                val isDone = step.number in done
                Spacer(Modifier.height(24.dp))
                val stageBody: @Composable () -> Unit = {
                    Column {
                        Text(
                            currentLanguage.pick("Paso ${step.number} de $total", "Step ${step.number} of $total", "Passo ${step.number} de $total"),
                            style = styles.footnote,
                            color = p.textSecondary
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(step.title, style = styles.title2, color = p.textPrimary, modifier = Modifier.semantics { heading() })
                        if (!step.description.isNullOrBlank()) {
                            Spacer(Modifier.height(10.dp))
                            Text(step.description, style = styles.callout, color = p.textSecondary)
                            Spacer(Modifier.height(18.dp))
                            Text(currentLanguage.pick("Oración sugerida", "Suggested prayer", "Oração sugerida"), style = styles.footnote, color = p.textSecondary)
                        }
                        Spacer(Modifier.height(10.dp))
                        if (portrait) SelectionContainer { LiturgicalText(step.prayer) }
                        else LiturgicalText(step.prayer)
                        if (!step.guidance.isNullOrBlank()) {
                            Spacer(Modifier.height(14.dp))
                            Text(step.guidance, style = styles.footnote, color = p.textSecondary)
                        }
                    }
                }
                if (portrait) Box(Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter), contentAlignment = Alignment.TopCenter) {
                    AppCard(Modifier.widthIn(max = sheetWidth)) { stageBody() }
                } else Box(Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter), contentAlignment = Alignment.TopCenter) {
                    AppGlassSurface(
                        Modifier.then(if (appIsLandscapePhone()) Modifier.widthIn(max = sheetWidth) else Modifier).fillMaxWidth(),
                        contentPadding = PaddingValues(design.spacing.cardPadding)
                    ) { stageBody() }
                }
                if (!portrait) {
                    Spacer(Modifier.height(22.dp))
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    AppTransportBar(
                        isPlaying = isNarrating,
                        onPlayPause = { if (isNarrating) ttsManager.stop() else ttsManager.speakSingle(step.prayer, title = "$title · ${step.title}") },
                        onPrevious = if (index > 0) ({ onSelect(index - 1) }) else null,
                        onNext = if (index < total - 1) ({ onSelect(index + 1) }) else null,
                        previousLabel = currentLanguage.pick("Anterior", "Previous", "Anterior"),
                        nextLabel = currentLanguage.pick("Siguiente", "Next", "Seguinte"),
                        playLabel = currentLanguage.pick("Escuchar", "Listen", "Ouvir"),
                        pauseLabel = currentLanguage.pick("Detener", "Stop", "Parar"),
                        tagPrefix = "${ttsTag}_transport",
                        modifier = Modifier
                            .testTag(ttsTag)
                            .semantics {
                                stateDescription = if (isNarrating) currentLanguage.pick("Narrando", "Narrating", "Narrando")
                                else currentLanguage.pick("Detenido", "Stopped", "Parado")
                            }
                    )
                }
                }
                Spacer(Modifier.height(16.dp))
                Box(Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter), contentAlignment = Alignment.TopCenter) {
                    val toggle: () -> Unit = {
                        if (isDone) {
                            onDone(done - step.number)
                        } else {
                            val now = done + step.number
                            onDone(now)
                            // Move on to the next step still to pray.
                            val nextIndex = steps.indexOfFirst { it.number !in now && it.number > step.number }
                                .takeIf { it >= 0 } ?: steps.indexOfFirst { it.number !in now }
                            if (nextIndex >= 0) selectStep(nextIndex)
                        }
                    }
                    if (isDone) {
                        AppSecondaryCapsule(
                            label = currentLanguage.pick("Hecho · Deshacer", "Done · Undo", "Feito · Desfazer"),
                            onClick = toggle,
                            icon = Icons.Filled.Check,
                            fillWidth = true,
                            tag = "${rootTag}_done",
                            modifier = Modifier.then(if (portrait || appIsLandscapePhone()) Modifier.widthIn(max = sheetWidth) else Modifier)
                                .semantics { stateDescription = doneLabel }
                        )
                    } else if (portrait) {
                        AppSecondaryCapsule(
                            label = currentLanguage.pick("Hecho", "Done", "Feito"),
                            onClick = toggle, icon = Icons.Filled.Check, fillWidth = true,
                            tag = "${rootTag}_done",
                            modifier = Modifier.widthIn(max = sheetWidth).semantics { stateDescription = pendingLabel }
                        )
                    } else {
                        AppPrimaryCapsule(
                            label = currentLanguage.pick("Marcar como hecho", "Mark as done", "Marcar como feito"),
                            onClick = toggle,
                            icon = Icons.Filled.Check,
                            tag = "${rootTag}_done",
                            modifier = Modifier.semantics { stateDescription = pendingLabel }
                        )
                    }
                }
            }
        }

        if (total > 0 && done.size == total) {
            item(key = "complete") {
                Spacer(Modifier.height(28.dp))
                Box(Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter), contentAlignment = Alignment.TopCenter) {
                AppGlassSurface(
                    Modifier
                        .then(if (portrait || appIsLandscapePhone()) Modifier.widthIn(max = sheetWidth) else Modifier)
                        .fillMaxWidth()
                        .testTag("${rootTag}_complete"),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 28.dp)
                ) {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.size(40.dp).background(if (portrait) p.brand else p.action, CircleShape), contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Check, null, tint = if (portrait) p.onBrand else p.onAction, modifier = Modifier.size(22.dp))
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(completionTitle, style = styles.title2, color = p.textPrimary, textAlign = TextAlign.Center,
                            modifier = Modifier.semantics { heading() })
                        Spacer(Modifier.height(10.dp))
                        Text(
                            completionText,
                            style = styles.reading.copy(fontStyle = FontStyle.Italic),
                            color = p.textSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                }
            }
        }

        item(key = "steps_header") {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            PrayerSectionHeader(
                currentLanguage.pick("Los pasos", "The steps", "Os passos"),
                trailing = "${done.size}/$total",
                modifier = if (portrait) Modifier.widthIn(max = listRowWidth) else Modifier
            )
            }
        }
        itemsIndexed(steps, key = { _, s -> "step_${s.number}" }) { i, s ->
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            PrayerNumberedStep(
                number = s.number,
                title = s.title,
                body = null,
                done = s.number in done,
                current = i == index,
                onClick = { selectStep(i) },
                quietSelection = portrait,
                modifier = Modifier
                    .then(if (portrait) Modifier.widthIn(max = listRowWidth) else Modifier)
                    .testTag("${rootTag}_step_${s.number}")
                    .semantics { stateDescription = if (s.number in done) doneLabel else pendingLabel }
            )
            }
        }
    }
    if (portrait) AppReadingBar(
        textLabel = currentLanguage.pick("Texto: tamaño y tipo de letra", "Text: size and typeface", "Texto: tamanho e tipo de letra"),
        onText = { showReading = true }, textTag = "${rootTag}_text_settings",
        modifier = Modifier.align(Alignment.BottomCenter)
            .onSizeChanged { readingBarHeight = with(density) { it.height.toDp() } }
            .padding(bottom = dockInset + 12.dp)
            .testTag(ttsTag),
        onListen = step?.let { active -> {
            if (isNarrating) ttsManager.stop() else ttsManager.speakSingle(active.prayer, title = "$title · ${active.title}")
        } },
        listening = isNarrating,
        listenLabel = currentLanguage.pick("Escuchar", "Listen", "Ouvir"),
        pauseLabel = currentLanguage.pick("Detener", "Stop", "Parar"),
        listeningStops = true,
        listenTag = "${ttsTag}_transport_play",
        start = {
            NightBarStep(Icons.Filled.SkipPrevious, currentLanguage.pick("Anterior", "Previous", "Anterior"),
                "${ttsTag}_transport_previous", index > 0) { selectStep(index - 1) }
        },
        center = {
            if (step != null) Text(
                currentLanguage.pick("Paso ${step.number} de $total", "Step ${step.number} of $total", "Passo ${step.number} de $total"),
                style = styles.footnote, color = p.textPrimary, textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f).padding(horizontal = 4.dp).testTag("${rootTag}_bar_step")
            ) else Spacer(Modifier.weight(1f))
        },
        end = {
            NightBarStep(Icons.Filled.SkipNext, currentLanguage.pick("Siguiente", "Next", "Seguinte"),
                "${ttsTag}_transport_next", index < total - 1) { selectStep(index + 1) }
        }
    )
    }

    if (showReading) CandlelightTheme(candle) { PrayerReadingSheet(currentLanguage) { showReading = false } }
}

@Composable
private fun NightBarStep(icon: ImageVector, label: String, tag: String, enabled: Boolean, onClick: () -> Unit) {
    val p = LocalAppDesign.current.palette
    Box(Modifier.size(48.dp).lumenPress(onClick, enabled = enabled, shape = CircleShape)
        .semantics { contentDescription = label }.testTag(tag), contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = if (enabled) p.textPrimary else p.inkQuiet, modifier = Modifier.size(24.dp))
    }
}
