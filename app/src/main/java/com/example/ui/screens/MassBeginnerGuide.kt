package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBackIos
import androidx.compose.material.icons.automirrored.outlined.ArrowForwardIos
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.example.data.models.AppLanguage
import com.example.data.models.LocalizedText
import com.example.data.models.VaticanPrayer
import com.example.ui.design.AppCard
import com.example.ui.design.AppDivider
import com.example.ui.design.AppGlassIconButton
import com.example.ui.design.AppListGroup
import com.example.ui.design.AppListRow
import com.example.ui.design.AppPrimaryCapsule
import com.example.ui.design.AppSecondaryCapsule
import com.example.ui.design.AppSheet
import com.example.ui.design.AppTextButton
import com.example.ui.design.appHasCompactHeight
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal fun massBeginnerGuideTitle(language: AppLanguage): String =
    LocalizedText("Cómo seguir la Misa", "How to follow Mass", "Como acompanhar a Missa").get(language)

internal enum class MassGuideStep { SUMMARY, PREPARE, OPENING, WORD, EUCHARIST, CLOSING }

/** The guide has no attendance record and never persists a prayer choice. */
internal class MassGuideSession {
    var step by mutableStateOf(MassGuideStep.SUMMARY)
    var inReading by mutableStateOf(false)
    var visible by mutableStateOf(false)

    fun open() {
        inReading = false
        visible = true
    }

    fun read() {
        visible = false
        inReading = true
    }
}

private fun AppLanguage.label(es: String, en: String, pt: String) = LocalizedText(es, en, pt).get(this)
private val moments = listOf(MassGuideStep.OPENING, MassGuideStep.WORD, MassGuideStep.EUCHARIST, MassGuideStep.CLOSING)

@Composable
internal fun MassBeginnerGuide(
    language: AppLanguage,
    session: MassGuideSession,
    ordinary: Boolean,
    guidance: String?,
    passages: List<Pair<String, String>>?,
    prayers: () -> List<VaticanPrayer>,
    onRead: (Int) -> Unit
) {
    val step = session.step
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    val gutter = Modifier.padding(horizontal = design.spacing.gutter)
    var index by remember { mutableStateOf(false) }
    var prayer by remember { mutableStateOf<VaticanPrayer?>(null) }
    var expanded by remember(step) { mutableStateOf(false) }
    val catalog by produceState<List<VaticanPrayer>>(emptyList(), step) {
        if (step == MassGuideStep.PREPARE || step == MassGuideStep.EUCHARIST || step == MassGuideStep.CLOSING) {
            value = withContext(Dispatchers.IO) { prayers() }
        }
    }
    val currentPrayer = prayer
    val summary = step == MassGuideStep.SUMMARY
    val title = when {
        summary -> massBeginnerGuideTitle(language)
        currentPrayer != null -> language.label("Oración", "Prayer", "Oração")
        index -> language.label("Índice", "Contents", "Índice")
        step == MassGuideStep.PREPARE -> beforeMass.title.get(language)
        else -> language.label("Paso", "Step", "Etapa") + " ${moments.indexOf(step) + 1} / 4"
    }
    fun close() { session.visible = false }
    fun go(target: MassGuideStep) {
        index = false
        session.step = target
    }
    val backLabel = language.label("Volver", "Back", "Voltar")
    val footer: (@Composable RowScope.() -> Unit)? = if (summary) null else {
        {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween) {
                if (currentPrayer != null || index) {
                    AppSecondaryCapsule(backLabel, { prayer = null; index = false },
                        icon = Icons.AutoMirrored.Outlined.ArrowBackIos, tag = "mass_guide_back")
                } else {
                    AppGlassIconButton(Icons.AutoMirrored.Outlined.ArrowBackIos, language.label("Anterior", "Previous", "Anterior"),
                        { go(MassGuideStep.entries[step.ordinal - 1]) }, tag = "mass_guide_previous")
                    AppTextButton(language.label("Índice", "Contents", "Índice"), { index = true },
                        Modifier.weight(1f).testTag("mass_guide_index"))
                    if (step == MassGuideStep.CLOSING) {
                        AppGlassIconButton(Icons.Outlined.Check, language.label("Terminar", "Finish", "Concluir"),
                            { go(MassGuideStep.SUMMARY); close() }, tag = "mass_guide_finish")
                    } else {
                        AppGlassIconButton(Icons.AutoMirrored.Outlined.ArrowForwardIos, language.label("Siguiente", "Next", "Próximo"),
                            { go(MassGuideStep.entries[step.ordinal + 1]) }, tag = "mass_guide_next")
                    }
                }
            }
        }
    }

    // Give each page its own scroll origin, including after a long prayer or the index.
    key(step, index, currentPrayer?.id) {
        val splitWord = step == MassGuideStep.WORD && !passages.isNullOrEmpty() &&
            com.example.ui.design.appIsLandscapePhone() && com.example.ui.design.appWindowSize().width >= 700.dp
        AppSheet(onDismiss = ::close, title = title, tag = "mass_beginner_guide", footer = footer, wide = true) {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(design.spacing.cardGap)) {
                when {
                    summary -> MassSummary(language, ordinary, guidance) { go(MassGuideStep.PREPARE) }
                    currentPrayer != null -> AppCard(gutter.testTag("mass_prayer_${currentPrayer.id}")) {
                        Text(currentPrayer.title.get(language), style = styles.headline, color = p.textPrimary,
                            modifier = Modifier.semantics { heading() }.padding(bottom = 12.dp))
                        PrayerReadingParagraphs(currentPrayer.leaderText.get(language))
                        currentPrayer.responseText?.get(language)?.takeIf(String::isNotBlank)?.let { PrayerReadingParagraphs(it) }
                    }
                    index -> {
                        AppListGroup {
                            moments.forEachIndexed { i, moment ->
                                if (i > 0) AppDivider()
                                AppListRow(massParts[i].title.get(language), selected = moment == step,
                                    onClick = { go(moment) }, modifier = Modifier.testTag("mass_index_$i"))
                            }
                        }
                        AppListGroup {
                            AppListRow(beforeMass.title.get(language), onClick = { go(MassGuideStep.PREPARE) })
                            AppDivider()
                            AppListRow(language.label("Resumen", "Overview", "Resumo"), onClick = { go(MassGuideStep.SUMMARY) })
                        }
                    }
                    else -> {
                        val (cue, body) = with(MassGuideCopy) {
                            when (step) {
                                MassGuideStep.PREPARE -> preparationCue to preparationBody
                                MassGuideStep.OPENING -> openingCue to openingBody
                                MassGuideStep.WORD -> wordCue to wordBody
                                MassGuideStep.EUCHARIST -> eucharistCue to eucharistBody
                                MassGuideStep.CLOSING -> closingCue to closingBody
                                MassGuideStep.SUMMARY -> error("Summary is shown separately")
                            }
                        }
                        val readingsFirst = !splitWord && step == MassGuideStep.WORD &&
                            !passages.isNullOrEmpty() && appHasCompactHeight()
                        val explanation: @Composable () -> Unit = {
                            AppCard(gutter.testTag("mass_step_${step.name}")) {
                                if (step != MassGuideStep.PREPARE) {
                                    Text(massParts[moments.indexOf(step)].title.get(language), style = styles.title3,
                                        color = p.textPrimary, modifier = Modifier.semantics { heading() }.padding(bottom = 8.dp))
                                }
                                Text(cue.get(language), style = styles.headline, color = p.textPrimary)
                                if (!readingsFirst) Text(body.get(language), style = styles.subhead, color = p.textSecondary, modifier = Modifier.padding(top = 8.dp))
                            }
                        }
                        val links: @Composable () -> Unit = {
                            AppListGroup {
                                passages.orEmpty().forEachIndexed { i, (label, citation) ->
                                    if (i > 0) AppDivider()
                                    AppListRow(label, subtitle = citation.takeIf(String::isNotBlank),
                                        onClick = { onRead(i) }, modifier = Modifier.testTag("mass_passage_$i"))
                                }
                            }
                        }
                        if (splitWord) Row(Modifier.fillMaxWidth()) {
                            Column(Modifier.weight(1f)) { explanation() }
                            Column(Modifier.weight(1f)) { links() }
                        } else {
                            explanation()
                            if (step == MassGuideStep.WORD && !passages.isNullOrEmpty()) links()
                        }
                        if (step == MassGuideStep.WORD && passages.isNullOrEmpty()) {
                            val note = if (passages == null) language.label(
                                "Comprobando las lecturas de hoy…", "Checking today’s readings…", "Verificando as leituras de hoje…")
                            else language.label(
                                "No hay lecturas disponibles aquí. Puedes seguir la hoja de tu parroquia.",
                                "No readings are available here. You can follow your parish leaflet.",
                                "As leituras não estão disponíveis aqui. Você pode acompanhar pelo folheto da paróquia.")
                            Text(note, style = styles.subhead, color = p.textSecondary, modifier = gutter.testTag("mass_guide_reading_note"))
                        }
                        if (readingsFirst) Text(body.get(language), style = styles.subhead, color = p.textSecondary, modifier = gutter)
                        if (step == MassGuideStep.OPENING) {
                            Text(language.label("En el silencio antes de la colecta, presenta a Dios tu intención.",
                                "In the silence before the Collect, bring your intention to God.",
                                "No silêncio antes da coleta, apresente a Deus sua intenção."),
                                style = styles.subhead, color = p.textSecondary, modifier = gutter)
                        }
                        if (step == MassGuideStep.EUCHARIST) {
                            AppListGroup {
                                AppListRow(language.label("Si no voy a comulgar", "If I’m not receiving Communion", "Se eu não for comungar"),
                                    showsNavigationAffordance = false, trailingText = if (expanded) "−" else "+",
                                    onClick = { expanded = !expanded }, modifier = Modifier.testTag("mass_guide_communion")
                                        .semantics { stateDescription = if (expanded) language.label("Abierto", "Expanded", "Aberto")
                                            else language.label("Cerrado", "Collapsed", "Fechado") })
                                if (expanded) {
                                    Text(MassGuideCopy.notReceiving.get(language), style = styles.subhead, color = p.textSecondary,
                                        modifier = Modifier.padding(horizontal = design.spacing.cardPadding))
                                    PrayerLink(catalog, "act_of_spiritual_communion", language) { prayer = it }
                                    AppDivider()
                                    Text(MassGuideCopy.communionDiscipline.get(language), style = styles.subhead, color = p.textSecondary,
                                        modifier = Modifier.padding(design.spacing.cardPadding))
                                }
                            }
                        }
                        if (step == MassGuideStep.PREPARE) {
                            Text(language.label("Si te preparas para comulgar", "If you plan to receive Communion", "Se você se prepara para comungar"),
                                style = styles.footnote, color = p.textSecondary, modifier = gutter)
                            AppListGroup { PrayerLink(catalog, "ambrose_before_mass", language) { prayer = it } }
                            AppTextButton(language.label("Ya empezó · Elegir momento", "Already started? Choose a part", "Já começou? Escolha o momento"),
                                { index = true }, gutter.testTag("mass_guide_already_started"))
                        }
                        if (step == MassGuideStep.CLOSING) {
                            Text(language.label("Después de comulgar", "After Communion", "Depois da Comunhão"),
                                style = styles.footnote, color = p.textSecondary, modifier = gutter)
                            AppListGroup {
                                PrayerLink(catalog, "thomas_after_communion", language) { prayer = it }
                                PrayerLink(catalog, "anima_christi", language) { prayer = it }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PrayerLink(catalog: List<VaticanPrayer>, id: String, language: AppLanguage, open: (VaticanPrayer) -> Unit) {
    val prayer = catalog.firstOrNull { it.id == id && it.leaderText.get(language).isNotBlank() } ?: return
    AppListRow(prayer.title.get(language), onClick = { open(prayer) }, modifier = Modifier.testTag("mass_open_$id"))
}

@Composable
private fun MassSummary(language: AppLanguage, ordinary: Boolean, guidance: String?, start: () -> Unit) {
    val design = LocalAppDesign.current
    val uriHandler = LocalUriHandler.current

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(design.spacing.cardGap)
    ) {
        if (ordinary) {
            AppPrimaryCapsule(language.label("Seguir paso a paso", "Follow step by step", "Acompanhar passo a passo"),
                start, Modifier.padding(horizontal = design.spacing.gutter), tag = "mass_guide_start")
        } else {
            Text(guidance ?: MassGuideCopy.specialNotice.get(language), style = LocalAppTextStyles.current.subhead,
                color = design.palette.textPrimary, modifier = Modifier.padding(horizontal = design.spacing.gutter).testTag("mass_guide_special"))
        }
        if (!ordinary) Text(language.label("Resumen del orden habitual", "Usual order of Mass", "Resumo da ordem habitual"),
            style = LocalAppTextStyles.current.headline, color = design.palette.textPrimary, modifier = Modifier.padding(horizontal = design.spacing.gutter))
        MassGuideBlock(beforeMass, language, Modifier.padding(horizontal = design.spacing.gutter, vertical = 4.dp))

        Text(orderSource.title.get(language), style = LocalAppTextStyles.current.title3,
            color = design.palette.textPrimary,
            modifier = Modifier.padding(horizontal = design.spacing.gutter).semantics { heading() })
        AppListGroup {
            massParts.forEachIndexed { index, part ->
                if (index > 0) AppDivider()
                MassGuideBlock(
                    part,
                    language,
                    Modifier.fillMaxWidth().padding(horizontal = design.spacing.cardPadding, vertical = 16.dp)
                )
            }
        }

        MassGuideBlock(communion, language, Modifier.padding(horizontal = design.spacing.gutter, vertical = 4.dp))

        AppListGroup {
            AppListRow(
                title = language.label("Consultar el documento original", "Open the source document", "Consultar o documento original"),
                subtitle = android.net.Uri.parse(orderSource.url.get(language)).host,
                trailingText = "↗",
                showsNavigationAffordance = false,
                onClick = { runCatching { uriHandler.openUri(orderSource.url.get(language)) } },
                modifier = Modifier.testTag("mass_guide_order_source")
            )
            AppDivider()
            AppListRow(
                title = communionSource.title.get(language),
                trailingText = "↗",
                showsNavigationAffordance = false,
                onClick = { runCatching { uriHandler.openUri(communionSource.url.get(language)) } },
                modifier = Modifier.testTag("mass_guide_communion_source")
            )
        }
    }
}

@Composable
private fun MassGuideBlock(block: MassGuideText, language: AppLanguage, modifier: Modifier = Modifier) {
    val palette = LocalAppDesign.current.palette
    val styles = LocalAppTextStyles.current
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(block.title.get(language), style = styles.headline, color = palette.textPrimary,
            modifier = Modifier.semantics { heading() })
        Text(block.body.get(language), style = styles.subhead, color = palette.textSecondary)
    }
}

private data class MassGuideText(val title: LocalizedText, val body: LocalizedText)

private val beforeMass = MassGuideText(
    LocalizedText("Antes de la Misa", "Before Mass", "Antes da Missa"),
    LocalizedText(
        "Esta guía breve acompaña la Misa del rito romano. Si la parroquia ofrece una hoja para seguir la celebración (en algunos lugares, «Hojita Domingo»), suele estar cerca de la entrada. Los textos y las posturas pueden variar según el lugar y la celebración. Acompaña a la asamblea según tus posibilidades.",
        "Use this short guide alongside Mass in the Roman Rite. Look near the entrance for a Sunday missalette or worship leaflet if the parish provides one. Texts and postures can vary by place and celebration. Follow the congregation as you are able.",
        "Este guia breve ajuda a acompanhar a Missa do rito romano. Se a paróquia oferecer um folheto da Missa, procure perto da entrada. Os textos e as posturas podem variar conforme o lugar e a celebração. Acompanhe a assembleia conforme suas possibilidades."
    )
)

private val massParts = listOf(
    MassGuideText(
        LocalizedText("Ritos iniciales", "Introductory Rites", "Ritos iniciais"),
        LocalizedText(
            "La Misa comienza con la entrada y el saludo. Solemos ponernos de pie para el canto de entrada. Las primeras oraciones nos preparan para escuchar la Palabra de Dios.",
            "Mass starts with the entrance and greeting. We usually stand for the entrance song. The opening prayers prepare us to hear God’s word.",
            "A Missa começa com a entrada e a saudação. Em geral, ficamos de pé para o canto de entrada. As primeiras orações nos preparam para ouvir a Palavra de Deus."
        )
    ),
    MassGuideText(
        LocalizedText("Liturgia de la Palabra", "Liturgy of the Word", "Liturgia da Palavra"),
        LocalizedText(
            "Escuchamos las lecturas de la Biblia y respondemos al salmo. Nos ponemos de pie para el Evangelio y nos sentamos para la homilía, que nos ayuda a vivir lo que acabamos de escuchar. Los domingos y solemnidades se suele rezar el Credo.",
            "We listen to readings from the Bible and join in the psalm response. We stand for the Gospel and sit for the homily, which helps us live what we have heard. On Sundays and solemnities we usually say the Creed.",
            "Ouvimos as leituras da Bíblia e respondemos ao salmo. Ficamos de pé para o Evangelho e nos sentamos para a homilia, que nos ajuda a viver o que ouvimos. Nos domingos e nas solenidades, costuma-se rezar o Credo."
        )
    ),
    MassGuideText(
        LocalizedText("Liturgia eucarística", "Liturgy of the Eucharist", "Liturgia eucarística"),
        LocalizedText(
            "Se llevan el pan y el vino al altar. En la plegaria eucarística damos gracias a Dios y, en la consagración, el pan y el vino se convierten en el Cuerpo y la Sangre de Cristo. Después rezamos el Padrenuestro y llega el momento de la Comunión.",
            "Bread and wine are brought to the altar. In the Eucharistic Prayer we give thanks to God, and at the consecration the bread and wine become Christ’s Body and Blood. Then we pray the Lord’s Prayer before Communion.",
            "O pão e o vinho são levados ao altar. Na Oração Eucarística, damos graças a Deus e, na consagração, o pão e o vinho se tornam o Corpo e o Sangue de Cristo. Depois rezamos o Pai-Nosso antes da Comunhão."
        )
    ),
    MassGuideText(
        LocalizedText("Ritos de conclusión", "Concluding Rites", "Ritos finais"),
        LocalizedText(
            "Recibimos la bendición final. La despedida nos envía a vivir lo que hemos celebrado.",
            "We receive the final blessing. The dismissal sends us out to live what we have celebrated.",
            "Recebemos a bênção final. A despedida nos envia a viver o que celebramos."
        )
    )
)

private val communion = MassGuideText(
    LocalizedText("Quién puede comulgar", "Who can receive Communion", "Quem pode comungar"),
    LocalizedText(
        "Por regla general, comulgan los católicos debidamente preparados, en estado de gracia y observando el ayuno eucarístico. Si sabes que has cometido un pecado grave, normalmente debes confesarte antes de comulgar. Si no vas a comulgar o tienes dudas, puedes permanecer en tu lugar y rezar. Un sacerdote puede orientarte.",
        "As a general rule, Communion is for Catholics who are properly prepared, in a state of grace and observing the Eucharistic fast. If you are aware of a grave sin, you ordinarily need to go to Confession before receiving. If you are unsure or are not receiving, you are welcome to stay in your place and pray. A priest can help you decide.",
        "Em geral, comungam os católicos devidamente preparados, em estado de graça e observando o jejum eucarístico. Quem tem consciência de um pecado grave normalmente deve se confessar antes de comungar. Se tiver dúvidas ou se não for comungar, você pode ficar no seu lugar e rezar. Um sacerdote pode orientar você."
    )
)

private data class MassGuideSource(val title: LocalizedText, val url: LocalizedText)

// General Instruction of the Roman Missal, chapter II, §§ 27–90.
private val orderSource = MassGuideSource(
    LocalizedText("Estructura de la Misa", "Order of Mass", "Estrutura da Missa"),
    LocalizedText(
        "https://www.vatican.va/content/dam/wss/roman_curia/congregations/ccdds/documents/rc_con_ccdds_doc_20030317_ordinamento-messale_sp.html",
        "https://www.usccb.org/prayer-and-worship/the-mass/order-of-mass",
        "https://liturgia.pt/docs/igmr_21.php"
    )
)

// Compendium of the Catechism of the Catholic Church, §§ 291 and 293.
private val communionSource = MassGuideSource(
    LocalizedText("Comunión en el Catecismo", "Communion in the Catechism", "Comunhão no Catecismo"),
    LocalizedText(
        "https://www.vatican.va/content/dam/wss/archive/compendium_ccc/documents/archive_2005_compendium-ccc_sp.html",
        "https://www.vatican.va/content/dam/wss/archive/compendium_ccc/documents/archive_2005_compendium-ccc_en.html",
        "https://www.vatican.va/content/dam/wss/archive/compendium_ccc/documents/archive_2005_compendium-ccc_po.html"
    )
)
