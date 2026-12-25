package com.example.ui.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Map
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.models.AppLanguage
import com.example.data.models.LocalizedText
import com.example.data.repository.CatholicDataRepository
import com.example.data.repository.CatechismStructureCatalog
import com.example.data.repository.FaithPillar
import com.example.data.repository.faithTopics
import com.example.ui.design.AppIconSlot
import com.example.ui.design.AppIcons
import com.example.ui.design.AppListGroup
import com.example.ui.design.AppListRow
import com.example.ui.design.AppSheet
import com.example.ui.design.AppTextButton
import com.example.ui.theme.LocalAppDesign

@Composable
internal fun FaithPathsEntry(
    repository: CatholicDataRepository,
    language: AppLanguage,
    onOpenCatechism: ((Int) -> Unit)?,
    onOpenLesson: (String) -> Unit,
    /** Opens one of the study tools listed under the paths (see [StudyTool]). */
    onOpenTool: (String) -> Unit
) {
    val spacing = LocalAppDesign.current.spacing
    val title = LocalizedText("Itinerarios de fe", "Paths of faith", "Caminhos da fé").get(language)
    var expanded by rememberSaveable { mutableStateOf(false) }
    var pillar by rememberSaveable { mutableStateOf<FaithPillar?>(null) }
    var topicId by rememberSaveable { mutableStateOf<String?>(null) }
    fun close() {
        expanded = false
        pillar = null
        topicId = null
    }
    AppListGroup(Modifier.padding(horizontal = if (com.example.ui.design.appIsLandscapePhone()) 0.dp else spacing.gutter).padding(top = spacing.cardGap)) {
        AppListRow(
            title,
            subtitle = LocalizedText("Credo, sacramentos, vida en Cristo y oración", "Creed, sacraments, life in Christ and prayer", "Credo, sacramentos, vida em Cristo e oração").get(language),
            leadingIcon = AppIcons.pair(AppIconSlot.CATECHISM).first,
            modifier = Modifier.testTag("study_faith_paths"),
            onClick = { expanded = true }
        )
        AppListRow(
            LocalizedText("Temas de la Biblia", "Bible topics", "Temas da Bíblia").get(language),
            subtitle = LocalizedText("Pasajes elegidos para leer y rezar", "Chosen passages to read and pray", "Passagens escolhidas para ler e rezar").get(language),
            leadingIcon = AppIcons.pair(AppIconSlot.BIBLE).first,
            modifier = Modifier.testTag("study_bible_topics"),
            onClick = { onOpenTool(StudyTool.TOPICS) }
        )
        AppListRow(
            LocalizedText("Mirar para rezar", "Look and pray", "Olhar para rezar").get(language),
            subtitle = LocalizedText("Los misterios del Rosario en veinte cuadros", "The mysteries of the Rosary in twenty paintings", "Os mistérios do Rosário em vinte quadros").get(language),
            leadingIcon = Icons.Outlined.Image,
            modifier = Modifier.testTag("study_paintings"),
            onClick = { onOpenTool(StudyTool.ART) }
        )
        AppListRow(
            LocalizedText("Atlas bíblico", "Bible atlas", "Atlas bíblico").get(language),
            subtitle = LocalizedText("Los lugares de la Biblia en el mapa", "The places of the Bible on the map", "Os lugares da Bíblia no mapa").get(language),
            leadingIcon = Icons.Outlined.Map,
            modifier = Modifier.testTag("study_atlas"),
            onClick = { onOpenTool(StudyTool.ATLAS) }
        )
    }
    if (!expanded) return
    val currentPillar = pillar
    val topic = faithTopics.firstOrNull { it.id == topicId && it.pillar == currentPillar }
    val heading = topic?.title?.get(language) ?: currentPillar?.title?.get(language) ?: title

    // Reset the sheet's scroll when entering a different level.
    key(topic?.id ?: currentPillar?.name ?: "paths") {
        AppSheet(
            onDismiss = ::close, title = heading, tag = "study_faith_paths_sheet",
            wide = topic != null
        ) {
            Column(Modifier.padding(horizontal = spacing.gutter).padding(bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                when {
                    topic != null -> {
                        AppTextButton(
                            label = LocalizedText("Volver a los temas", "Back to the topics", "Voltar aos temas").get(language),
                            onClick = { topicId = null }
                        )
                        GuideText(topic.explanation.get(language))
                        GuidePassage(repository, language, topic.scripture)
                        GuideHeading(LocalizedText("Para vivirlo", "Put it into practice", "Para viver na prática").get(language))
                        GuideText(topic.practice.get(language))
                        val catechism = language.catechismAbbreviation
                        val reference = listOfNotNull(
                            "$catechism ${topic.catechism}",
                            CatechismStructureCatalog.default.structure.articleTitle(topic.catechism, language)
                        ).joinToString(" · ")
                        if (onOpenCatechism != null) {
                            AppTextButton(reference, onClick = { close(); onOpenCatechism(topic.catechism) })
                        } else GuideText(reference, secondary = true)
                        val lesson = repository.scriptureStudyTracks.asSequence().flatMap { it.lessons.asSequence() }
                            .firstOrNull { it.id == topic.lessonId }
                        if (lesson != null) AppListGroup {
                            AppListRow(
                                title = lesson.title.get(language),
                                subtitle = LocalizedText("Lección relacionada", "Related lesson", "Lição relacionada").get(language),
                                onClick = { close(); onOpenLesson(lesson.id) }
                            )
                        }
                    }
                    currentPillar != null -> {
                        AppListGroup {
                            faithTopics.filter { it.pillar == currentPillar }.forEach { option ->
                                AppListRow(option.title.get(language), modifier = Modifier.testTag("faith_topic_${option.id}"),
                                    onClick = { topicId = option.id })
                            }
                        }
                        AppTextButton(
                            label = LocalizedText("Ver los cuatro itinerarios", "See all four paths", "Ver os quatro caminhos").get(language),
                            onClick = { pillar = null }
                        )
                    }
                    else -> AppListGroup {
                        FaithPillar.entries.forEach { option ->
                            AppListRow(
                                option.title.get(language), subtitle = option.subtitle.get(language),
                                modifier = Modifier.testTag("faith_pillar_${option.name.lowercase()}"),
                                onClick = { pillar = option }
                            )
                        }
                    }
                }
            }
        }
    }
}
