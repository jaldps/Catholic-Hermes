package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.data.models.AppLanguage
import com.example.data.models.LocalizedText
import com.example.data.repository.CatholicDataRepository
import com.example.ui.components.rememberIoContent
import com.example.ui.design.AppIconSlot
import com.example.ui.design.AppIcons
import com.example.ui.design.AppListGroup
import com.example.ui.design.AppListRow
import com.example.ui.design.AppSecondaryButton
import com.example.ui.design.AppSheet
import com.example.ui.design.AppTextButton
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles
import java.time.LocalDate

private enum class PrayerHour(val slug: String, val brazilSlug: String, val title: LocalizedText, val part: LocalizedText) {
    LAUDS("lodi", "laudes", LocalizedText("Laudes", "Lauds", "Laudes"), LocalizedText("Al comenzar el día", "At the start of the day", "Ao começar o dia")),
    VESPERS("vespri", "vesperas", LocalizedText("Vísperas", "Vespers", "Vésperas"), LocalizedText("Al atardecer", "In the evening", "Ao entardecer")),
    COMPLINE("compieta", "completas", LocalizedText("Completas", "Compline", "Completas"), LocalizedText("Antes de descansar", "Before going to sleep", "Antes de dormir"));

    fun url(language: AppLanguage, date: LocalDate) = "https://www.ibreviary.com/m2/breviario.php?lang=${language.code}&s=$slug&date=$date"
}

/** Today's Lauds on iBreviary, the same link as the Liturgy of the Hours sheet. */
internal fun laudsUrl(language: AppLanguage, date: LocalDate): String = PrayerHour.LAUDS.url(language, date)

private enum class PrayerSituation(val title: LocalizedText, val subtitle: LocalizedText, val prayerId: String? = null) {
    SHORT(
        LocalizedText("Tengo cinco minutos", "I have five minutes", "Tenho cinco minutos"),
        LocalizedText("Reza despacio el Padre Nuestro", "Pray the Lord’s Prayer slowly", "Reze o Pai-Nosso com calma"), "our_father"
    ),
    THANKS(
        LocalizedText("Quiero dar gracias", "I want to give thanks", "Quero agradecer"),
        LocalizedText("Alaba a Dios con el Magníficat", "Praise God with the Magnificat", "Louve a Deus com o Magnificat"), "magnificat"
    ),
    GRIEF(
        LocalizedText("Estoy de duelo", "I’m grieving", "Estou de luto"),
        LocalizedText("Encomienda a Dios a quien ha fallecido", "Entrust someone who has died to God", "Confie a Deus quem faleceu"), "eternal_rest"
    ),
    GOSPEL(
        LocalizedText("Quiero rezar con el Evangelio", "I want to pray with the Gospel", "Quero rezar com o Evangelho"),
        LocalizedText("Lee, medita, ora y guarda silencio", "Read, reflect, pray and rest in silence", "Leia, medite, reze e fique em silêncio")
    )
}

private enum class PrayerGuideSheet { HOURS, SITUATIONS }

@Composable
internal fun PrayerGuideEntries(
    repository: CatholicDataRepository,
    language: AppLanguage,
    onOpenPrayer: (String) -> Unit
) {
    val spacing = LocalAppDesign.current.spacing
    var guide by rememberSaveable { mutableStateOf<PrayerGuideSheet?>(null) }
    var gospel by rememberSaveable { mutableStateOf(false) }
    val hoursTitle = LocalizedText("Liturgia de las Horas", "Liturgy of the Hours", "Liturgia das Horas").get(language)
    val situationsTitle = LocalizedText("¿Qué puedo rezar hoy?", "What can I pray today?", "O que posso rezar hoje?").get(language)
    AppListGroup(Modifier.padding(horizontal = spacing.gutter).padding(top = spacing.sectionGap)) {
        AppListRow(
            hoursTitle,
            subtitle = LocalizedText("Laudes, Vísperas y Completas del día", "Today’s Lauds, Vespers and Compline", "Laudes, Vésperas e Completas do dia").get(language),
            leadingIcon = AppIcons.pair(AppIconSlot.PILGRIMAGE).first,
            modifier = Modifier.testTag("prayer_hours_entry"),
            onClick = { guide = PrayerGuideSheet.HOURS }
        )
        AppListRow(
            situationsTitle,
            leadingIcon = AppIcons.pair(AppIconSlot.BEGINNER).first,
            modifier = Modifier.testTag("prayer_situations_entry"),
            onClick = { guide = PrayerGuideSheet.SITUATIONS }
        )
    }
    when (guide) {
        PrayerGuideSheet.HOURS -> HoursSheet(language, hoursTitle) { guide = null }
        PrayerGuideSheet.SITUATIONS -> AppSheet(
            onDismiss = { guide = null; gospel = false },
            title = if (gospel) PrayerSituation.GOSPEL.title.get(language) else situationsTitle,
            tag = "prayer_situations_sheet",
            wide = gospel
        ) {
            Column(Modifier.padding(horizontal = spacing.gutter), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (gospel) {
                    GospelPrayerGuide(repository, language)
                    AppTextButton(
                        label = LocalizedText("Ver otras formas de rezar", "See other ways to pray", "Ver outras formas de rezar").get(language),
                        onClick = { gospel = false }
                    )
                } else {
                    AppListGroup {
                        PrayerSituation.entries.forEach { situation ->
                            AppListRow(
                                situation.title.get(language), subtitle = situation.subtitle.get(language),
                                modifier = Modifier.testTag("prayer_situation_${situation.name.lowercase()}"),
                                onClick = {
                                    val id = situation.prayerId
                                    if (id == null) gospel = true
                                    else {
                                        guide = null
                                        onOpenPrayer(id)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
        null -> Unit
    }
}

@Composable
private fun HoursSheet(language: AppLanguage, title: String, onDismiss: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    val today = rememberToday()
    var failed by rememberSaveable { mutableStateOf(false) }
    fun open(url: String) {
        failed = runCatching { uriHandler.openUri(url) }.isFailure
    }
    val spacing = LocalAppDesign.current.spacing
    AppSheet(onDismiss = onDismiss, title = title, tag = "prayer_hours_sheet") {
        Column(Modifier.padding(horizontal = spacing.gutter), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            GuideText(LocalizedText(
                "Reza con la Iglesia al comenzar el día, al atardecer y antes de dormir. Cada hora abre el texto de hoy en iBreviary, en el navegador.",
                "Pray with the Church in the morning, in the evening and before sleep. Each hour opens today’s text on iBreviary in your browser.",
                "Reze com a Igreja pela manhã, ao entardecer e antes de dormir. Cada hora abre o texto de hoje no iBreviary, no navegador."
            ).get(language))
            AppListGroup {
                PrayerHour.entries.forEach { hour ->
                    AppListRow(
                        hour.title.get(language), subtitle = hour.part.get(language),
                        leadingIcon = Icons.Outlined.OpenInNew,
                        showsNavigationAffordance = false,
                        modifier = Modifier.testTag("prayer_hour_${hour.name.lowercase()}"),
                        onClick = { open(hour.url(language, today)) }
                    )
                }
            }
            if (language == AppLanguage.PT) {
                GuideText("Edição brasileira em Vigília da Fé, disponível no Brasil.")
                PrayerHour.entries.forEach { hour ->
                    AppTextButton(
                        label = "${hour.title.pt} · edição brasileira",
                        onClick = { open("https://www.vigiliadafe.com.br/liturgia-das-horas?hora=${hour.brazilSlug}") }
                    )
                }
            }
            if (failed) GuideText(LocalizedText(
                "No se pudo abrir el navegador. Comprueba si tienes uno disponible.",
                "The browser could not open. Check that one is available.",
                "Não foi possível abrir o navegador. Confira se há um disponível."
            ).get(language), modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
        }
    }
}

private val gospelSteps = listOf(
    LocalizedText("Lee el pasaje con calma. Fíjate en qué pide Jesús a sus discípulos.", "Read the passage slowly. Notice what Jesus asks of his disciples.", "Leia a passagem com calma. Observe o que Jesus pede aos discípulos."),
    LocalizedText("Vuelve a la palabra que más te llamó la atención. ¿Qué ilumina de tu día?", "Return to the word that caught your attention. What does it shed light on in your day?", "Volte à palavra que mais chamou sua atenção. O que ela ilumina no seu dia?"),
    LocalizedText("Habla con Jesús sobre lo que has leído. Dale gracias, pide ayuda o preséntale a alguien.", "Speak to Jesus about what you read. Thank him, ask for help or bring someone before him.", "Converse com Jesus sobre o que leu. Agradeça, peça ajuda ou apresente alguém a ele."),
    LocalizedText("Quédate un momento en silencio. Al terminar, piensa a quién puedes amar con un gesto concreto hoy.", "Stay silent for a moment. When you finish, consider one concrete way to love someone today.", "Fique um momento em silêncio. Ao terminar, pense em um gesto concreto de amor que você pode fazer hoje.")
)

@Composable
private fun GospelPrayerGuide(repository: CatholicDataRepository, language: AppLanguage) {
    GuidePassage(repository, language, "joh 15:9-12")
    gospelSteps.forEach { GuideText(it.get(language)) }
}

@Composable
internal fun GuidePassage(repository: CatholicDataRepository, language: AppLanguage, reference: String) {
    val content = rememberIoContent(listOf(repository, language, reference)) {
        repository.studyScripturePassage(reference, language)
    }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        GuideHeading(repository.studyScriptureLabel(reference, language))
        val passage = content.data
        when {
            content.loading -> GuideText(LocalizedText("Cargando lectura…", "Loading passage…", "Carregando leitura…").get(language))
            !passage.isNullOrBlank() -> {
                PrayerReadingParagraphs(passage)
                GuideText(repository.studyBibleEdition(language), secondary = true)
            }
            else -> AppSecondaryButton(
                label = LocalizedText("Reintentar la lectura", "Retry passage", "Tentar carregar a leitura").get(language),
                onClick = content.retry
            )
        }
    }
}

@Composable
internal fun GuideHeading(text: String) {
    Text(text, style = LocalAppTextStyles.current.headline, color = LocalAppDesign.current.palette.textPrimary,
        modifier = Modifier.semantics { heading() })
}

@Composable
internal fun GuideText(text: String, secondary: Boolean = false, modifier: Modifier = Modifier) {
    val palette = LocalAppDesign.current.palette
    val styles = LocalAppTextStyles.current
    Text(
        text,
        style = if (secondary) styles.footnote else styles.body,
        color = if (secondary) palette.textSecondary else palette.textPrimary,
        modifier = modifier
    )
}
