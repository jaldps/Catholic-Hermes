package com.example.ui.screens

import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.models.AppLanguage
import com.example.data.models.LocalizedText
import com.example.data.models.VaticanPrayer
import com.example.data.repository.PrayerOccasionsCatalog
import com.example.ui.design.AppIconSlot
import com.example.ui.design.AppIcons
import com.example.ui.design.AppListGroup
import com.example.ui.design.AppListRow
import com.example.ui.design.AppTextButton

/**
 * A03 · «Acompañar una necesidad». Where one choice in «¿Qué puedo rezar hoy?» leads: a prayer of the catalogue
 * (only ids that exist, with the formula and authorship the catalogue keeps) or one of the app's own places.
 */
internal sealed interface NeedStep {
    data class Prayer(val id: String) : NeedStep
    /** Confesión (examination of conscience and guide), with the user's own examination profile. */
    data object Confession : NeedStep
    /** Mi camino › Tentaciones y victorias: the guides and the private record, unchanged. */
    data object TemptationGuides : NeedStep
}

/**
 * The situations of A03's table. Each has one main step and one alternative, «Ver todas» on its occasion of the
 * catalogue and, where the table asks for it, editorial guidance kept apart from the prayers. Nothing typed is asked
 * for or kept. [DEAD] has no row of its own: the existing «Estoy de duelo» opens it, so no entry is duplicated.
 */
internal enum class AccompanimentNeed(
    val title: LocalizedText,
    val subtitle: LocalizedText,
    val main: NeedStep,
    val alternative: NeedStep,
    val occasionKey: String,
    val guidance: LocalizedText? = null,
    /** Offers Orar › Noche's existing ritual too, if the family wishes. */
    val offersNightRitual: Boolean = false,
    val listed: Boolean = true
) {
    SICK(
        LocalizedText("Acompaño a un enfermo", "I’m caring for someone who is ill", "Acompanho um doente"),
        LocalizedText("Orar por quien está enfermo y cuándo llamar al sacerdote", "Praying for them and when to call a priest", "Orar por quem está doente e quando chamar o padre"),
        main = NeedStep.Prayer("salus_infirmorum_francis"),
        alternative = NeedStep.Prayer("lourdes_jpii"),
        occasionKey = "health",
        guidance = LocalizedText(
            "La Unción de los enfermos se pide a la parroquia cuando alguien empieza a estar en peligro por enfermedad o vejez. No hace falta esperar al último momento. El Viático es la Comunión de quien está en peligro de muerte, y no conviene retrasarlo. La oración por los difuntos es para quien ya ha fallecido. La Unción la celebra un sacerdote, y el Viático lo lleva un ministro de la Comunión, siempre en persona; esta aplicación no los sustituye. (Código de Derecho Canónico, cc. 998–1007, 910–911 y 921–922.)",
            "Ask your parish for the Anointing of the Sick when someone begins to be in danger because of illness or old age. There is no need to wait for the last moment. Viaticum is Holy Communion for someone in danger of death, and it should not be put off. Prayer for the dead is for those who have already died. A priest celebrates the Anointing, and a minister of Holy Communion brings Viaticum, always in person; this app does not replace them. (Code of Canon Law, cc. 998–1007, 910–911 and 921–922.)",
            "Peça à paróquia a Unção dos Enfermos quando alguém começa a estar em perigo por doença ou velhice. Não é preciso esperar o último momento. O Viático é a Comunhão de quem está em perigo de morte e não deve ser adiado. A oração pelos defuntos é para quem já faleceu. A Unção é celebrada por um sacerdote, e o Viático é levado por um ministro da Comunhão, sempre pessoalmente; este aplicativo não os substitui. (Código de Direito Canônico, cân. 998–1007, 910–911 e 921–922.)"
        )
    ),
    DEAD(
        LocalizedText("Estoy de duelo", "I’m grieving", "Estou de luto"),
        LocalizedText("Encomienda a Dios a quien ha fallecido", "Entrust someone who has died to God", "Confie a Deus quem faleceu"),
        main = NeedStep.Prayer("eternal_rest"),
        alternative = NeedStep.Prayer("prayer_for_the_dead"),
        occasionKey = "dead",
        listed = false
    ),
    FAMILY(
        LocalizedText("Oramos en familia", "We pray as a family", "Rezamos em família"),
        LocalizedText("Antes de comer o al terminar el día", "Before meals or at the end of the day", "Antes das refeições ou ao terminar o dia"),
        main = NeedStep.Prayer("grace_before_meals"),
        alternative = NeedStep.Prayer("evening_prayer"),
        occasionKey = "family",
        offersNightRitual = true
    ),
    RETURNING(
        LocalizedText("Vuelvo a la fe o me cuesta una tentación", "I’m coming back to the faith or struggling with temptation", "Estou voltando à fé ou luto contra uma tentação"),
        LocalizedText("Preparar la confesión o abrir una guía", "Prepare for confession or open a guide", "Preparar a confissão ou abrir um guia"),
        main = NeedStep.Confession,
        alternative = NeedStep.TemptationGuides,
        occasionKey = "forgiveness",
        guidance = LocalizedText(
            "Sentir una tentación no es consentir en ella (Catecismo 2847). Tú decides cuándo prepararte para confesar; la aplicación no lo decide por ti.",
            "Being tempted is not the same as consenting to temptation (Catechism 2847). You decide when to prepare for confession; the app does not decide for you.",
            "Sentir uma tentação não é consentir nela (Catecismo 2847). Você decide quando se preparar para a confissão; o aplicativo não decide por você."
        )
    ),
    DIFFICULT(
        LocalizedText("Una causa difícil", "A difficult cause", "Uma causa difícil"),
        LocalizedText("Oraciones clasificadas por intención", "Prayers sorted by intention", "Orações classificadas por intenção"),
        main = NeedStep.Prayer("st_jude_thaddeus"),
        alternative = NeedStep.Prayer("memorare"),
        occasionKey = "difficult",
        guidance = LocalizedText(
            "Estas oraciones piden con confianza. La aplicación no promete concesiones, plazos ni milagros, y no guarda lo que pidas.",
            "These prayers ask with trust. The app promises no favours, deadlines or miracles, and keeps nothing of what you ask.",
            "Estas orações pedem com confiança. O aplicativo não promete graças, prazos nem milagres, e não guarda o que você pede."
        )
    );

    val tag: String get() = name.lowercase()
    val prayerIds: List<String> get() = listOf(main, alternative).filterIsInstance<NeedStep.Prayer>().map { it.id }
}

/** The callbacks of a need's steps; a place the host does not offer is left out rather than faked. */
internal class NeedActions(
    val onOpenPrayer: (String) -> Unit,
    val onOpenOccasion: ((String) -> Unit)?,
    val onOpenConfession: (() -> Unit)?,
    val onOpenTemptationGuides: (() -> Unit)?,
    val onOpenNightRitual: (() -> Unit)?
)

@Composable
internal fun AccompanimentNeedsGroup(language: AppLanguage, onSelect: (AccompanimentNeed) -> Unit) {
    Column(Modifier.fillMaxWidth().testTag("prayer_needs"), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        GuideText(LocalizedText("Acompañar una necesidad", "Accompanying a need", "Acompanhar uma necessidade").get(language), secondary = true,
            modifier = Modifier.semantics { heading() })
        AppListGroup {
            AccompanimentNeed.entries.filter { it.listed }.forEach { need ->
                AppListRow(
                    need.title.get(language), subtitle = need.subtitle.get(language),
                    modifier = Modifier.testTag("prayer_need_${need.tag}"),
                    onClick = { onSelect(need) }
                )
            }
        }
    }
}

/** One need: its main step and its alternative (the second and last decision), «Ver todas» and the guidance. */
@Composable
internal fun AccompanimentNeedPanel(
    need: AccompanimentNeed,
    prayers: List<VaticanPrayer>,
    language: AppLanguage,
    actions: NeedActions,
    onBack: () -> Unit
) {
    Column(Modifier.fillMaxWidth().testTag("prayer_need_panel_${need.tag}"), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AppListGroup {
            NeedStepRow(need.main, "prayer_need_main", prayers, language, actions)
            NeedStepRow(need.alternative, "prayer_need_alternative", prayers, language, actions)
        }
        if (need.offersNightRitual) actions.onOpenNightRitual?.let { open ->
            AppTextButton(
                label = LocalizedText("Al terminar el día, con el ritual de la noche", "At the end of the day, with the night ritual", "Ao terminar o dia, com o ritual da noite").get(language),
                onClick = open,
                modifier = Modifier.testTag("prayer_need_night_ritual")
            )
        }
        val occasion = PrayerOccasionsCatalog.default.byKey(need.occasionKey)
        if (occasion != null) actions.onOpenOccasion?.let { open ->
            AppTextButton(
                label = LocalizedText("Ver todas · ", "See all · ", "Ver todas · ").get(language) + occasion.title.get(language),
                onClick = { open(occasion.key) },
                modifier = Modifier.testTag("prayer_need_all")
            )
        }
        need.guidance?.let { text ->
            Column(Modifier.fillMaxWidth().testTag("prayer_need_guidance"), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                GuideHeading(LocalizedText("Orientación", "Guidance", "Orientação").get(language))
                GuideText(text.get(language), secondary = true)
            }
        }
        AppTextButton(
            label = LocalizedText("Ver otras formas de rezar", "See other ways to pray", "Ver outras formas de rezar").get(language),
            onClick = onBack
        )
    }
}

@Composable
private fun NeedStepRow(step: NeedStep, tag: String, prayers: List<VaticanPrayer>, language: AppLanguage, actions: NeedActions) {
    when (step) {
        is NeedStep.Prayer -> prayers.firstOrNull { it.id == step.id }?.let { prayer ->
            AppListRow(prayer.title.get(language), modifier = Modifier.testTag(tag), onClick = { actions.onOpenPrayer(prayer.id) })
        }
        NeedStep.Confession -> actions.onOpenConfession?.let { open ->
            AppListRow(
                LocalizedText("Confesión", "Confession", "Confissão").get(language),
                subtitle = LocalizedText("Examen de conciencia y guía del sacramento", "Examination of conscience and guide to the sacrament", "Exame de consciência e guia do sacramento").get(language),
                leadingIcon = AppIcons.pair(AppIconSlot.CONFESSION).first,
                modifier = Modifier.testTag(tag), onClick = open
            )
        }
        NeedStep.TemptationGuides -> actions.onOpenTemptationGuides?.let { open ->
            AppListRow(
                LocalizedText("Tentaciones y victorias", "Temptations and victories", "Tentações e vitórias").get(language),
                subtitle = LocalizedText("Ayuda en el momento y tu registro privado", "Help in the moment and your private record", "Ajuda na hora e seu registro privado").get(language),
                leadingIcon = AppIcons.pair(AppIconSlot.TEMPTATIONS).first,
                modifier = Modifier.testTag(tag), onClick = open
            )
        }
    }
}
