package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.models.AppLanguage
import com.example.data.models.LocalizedText
import com.example.data.repository.Tutorial
import com.example.data.repository.TutorialPlace
import com.example.data.repository.TutorialProgress
import com.example.data.repository.TutorialTopic
import com.example.ui.AppDestination
import com.example.ui.design.appWindowEdges
import com.example.ui.design.rememberAppWindowHost
import com.example.ui.design.AppBackHandler
import com.example.ui.design.AppCard
import com.example.ui.design.AppDetailHeader
import com.example.ui.design.AppEdgeToEdge
import com.example.ui.design.AppEmptyState
import com.example.ui.design.AppGlassIconButton
import com.example.ui.design.AppListGroup
import com.example.ui.design.AppListRow
import com.example.ui.design.AppPrimaryCapsule
import com.example.ui.design.AppProgressBar
import com.example.ui.design.AppSearchField
import com.example.ui.design.AppSecondaryCapsule
import com.example.ui.design.AppSectionHeader
import com.example.ui.design.appIsLandscapePhone
import com.example.ui.design.lumenCanvas
import com.example.ui.design.rememberAssetBitmap
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal fun AppLanguage.tutorial(es: String, en: String, pt: String) = LocalizedText(es, en, pt).get(this)

@Composable
internal fun rememberTutorial(): Tutorial? {
    val context = LocalContext.current.applicationContext
    val loaded by produceState(Tutorial.peek()) { if (value == null) value = withContext(Dispatchers.IO) { Tutorial.load(context) } }
    return loaded
}

private fun String.plain() = java.text.Normalizer.normalize(lowercase(), java.text.Normalizer.Form.NFD).replace(Regex("\\p{M}+"), "")

/** The topics by chapter, with a search field: the same index opens the text pages and the interactive lessons. */
internal fun LazyListScope.tutorialIndex(
    tutorial: Tutorial, language: AppLanguage, query: String,
    trailing: (TutorialTopic) -> String? = { null }, subtitle: (TutorialTopic) -> String? = { null }, onOpen: (TutorialTopic) -> Unit
) {
    val words = query.plain().split(' ').filter { it.isNotBlank() }
    var found = 0
    tutorial.chapters.forEach { chapter ->
        val topics = chapter.topics.filter { t ->
            val text = (listOf(t.title, t.what, t.why, t.example) + t.steps.map { it.text }).joinToString(" ") { it.get(language) }.plain()
            words.all { it in text }
        }
        if (topics.isEmpty()) return@forEach
        found += topics.size
        item(key = "chapter_${chapter.id}") {
            Spacer(Modifier.height(LocalAppDesign.current.spacing.sectionGap - 8.dp))
            AppSectionHeader(chapter.title.get(language))
        }
        item(key = "topics_${chapter.id}") {
            AppListGroup {
                topics.forEach { topic ->
                    AppListRow(topic.title.get(language), subtitle = subtitle(topic), trailingText = trailing(topic),
                        onClick = { onOpen(topic) }, modifier = Modifier.testTag("tutorial_topic_${topic.id}"))
                }
            }
        }
    }
    if (found == 0) item(key = "tutorial_empty") {
        AppEmptyState(
            title = language.tutorial("Sin resultados", "No results", "Sem resultados"),
            body = language.tutorial("Prueba con otra palabra, como «Rosario» o «voz».", "Try another word, such as “Rosary” or “voice”.", "Tente outra palavra, como «terço» ou «voz»."),
            modifier = Modifier.padding(top = 24.dp)
        )
    }
}

@Composable
private fun TutorialSearch(language: AppLanguage, query: String, onQuery: (String) -> Unit) {
    AppSearchField(query, onQuery, language.tutorial("Buscar en el tutorial", "Search the tutorial", "Buscar no tutorial"),
        Modifier.padding(top = 12.dp).testTag("tutorial_search"))
}

// ------------------------------------------------------------------ text

/** «Tutorial en texto»: what each thing does, what it is for, its steps and an example. */
@Composable
internal fun TutorialTextScreen(language: AppLanguage, onOpen: (String) -> Unit) {
    val insets = AppEdgeToEdge()
    val tutorial = rememberTutorial()
    var topicId by rememberSaveable { mutableStateOf<String?>(null) }
    var query by rememberSaveable { mutableStateOf("") }
    var practising by rememberSaveable { mutableStateOf(false) }
    val topic = tutorial?.topic(topicId)
    val index = rememberLazyListState()
    AppBackHandler(enabled = topic != null) { topicId = null }
    val bottom = PaddingValues(bottom = insets.calculateBottomPadding() + 32.dp)

    Box(Modifier.fillMaxSize().testTag("tutorial_text_screen")) {
        if (topic == null) LazyColumn(Modifier.fillMaxSize(), index, bottom) {
            item(key = "header") {
                AppDetailHeader(AppDestination.TUTORIAL_TEXT.title(language), root = true,
                    meta = tutorial?.let { language.tutorial("${it.topics.size} temas · qué es, para qué sirve y cómo se usa", "${it.topics.size} topics · what it is, what it is for and how to use it", "${it.topics.size} temas · o que é, para que serve e como se usa") })
            }
            item(key = "search") { TutorialSearch(language, query) { query = it } }
            if (tutorial != null) tutorialIndex(tutorial, language, query) { topicId = it.id }
        } else key(topic.id) {
            LazyColumn(Modifier.fillMaxSize().testTag("tutorial_page_${topic.id}"), contentPadding = bottom) {
                item(key = "header") { AppDetailHeader(topic.title.get(language), eyebrow = tutorial.chapterOf(topic).title.get(language)) }
                item(key = "body") { TutorialPage(topic, language, onOpen, onPractise = { practising = true }) }
                tutorial.after(topic)?.let { next ->
                    item(key = "next") {
                        AppSectionHeader(language.tutorial("Siguiente tema", "Next topic", "Próximo tema"), modifier = Modifier.padding(top = LocalAppDesign.current.spacing.sectionGap - 8.dp))
                        AppListGroup { AppListRow(next.title.get(language), onClick = { topicId = next.id }, modifier = Modifier.testTag("tutorial_next")) }
                    }
                }
            }
        }
        if (practising && topic != null) TutorialLesson(tutorial, topic, language, onTopic = { topicId = it.id },
            onOpen = { practising = false; onOpen(it) }, onClose = { practising = false })
    }
}

@Composable
private fun TutorialPage(topic: TutorialTopic, language: AppLanguage, onOpen: (String) -> Unit, onPractise: () -> Unit) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    val gutter = Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter)
    @Composable fun block(title: String, text: String) {
        AppSectionHeader(title)
        Text(text, style = styles.body, color = p.textPrimary, modifier = gutter)
        Spacer(Modifier.height(design.spacing.sectionGap - 8.dp))
    }
    Column(Modifier.fillMaxWidth()) {
        Spacer(Modifier.height(12.dp))
        block(language.tutorial("Qué hace", "What it does", "O que faz"), topic.what.get(language))
        block(language.tutorial("Para qué sirve", "What it is for", "Para que serve"), topic.why.get(language))
        AppSectionHeader(language.tutorial("Cómo se usa", "How to use it", "Como se usa"))
        AppCard(gutter) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                topic.steps.forEachIndexed { i, step ->
                    Row(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("${i + 1}", style = styles.headline, color = p.accent, modifier = Modifier.widthIn(min = 20.dp))
                        Text(step.text.get(language), style = styles.body, color = p.textPrimary, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
        Spacer(Modifier.height(design.spacing.sectionGap - 8.dp))
        AppSectionHeader(language.tutorial("Por ejemplo", "For example", "Por exemplo"))
        AppCard(gutter, featured = true) { Text(topic.example.get(language), style = styles.body, color = p.textPrimary) }
        Spacer(Modifier.height(20.dp))
        Column(gutter, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            topic.open?.let { target ->
                AppPrimaryCapsule(language.tutorial("Abrir en la app", "Open in the app", "Abrir no app"), onClick = { onOpen(target) }, tag = "tutorial_open")
            }
            AppSecondaryCapsule(language.tutorial("Practicar paso a paso", "Practise step by step", "Praticar passo a passo"), onClick = onPractise,
                icon = Icons.Outlined.TouchApp, fillWidth = true, tag = "tutorial_practise")
        }
    }
}

// ------------------------------------------------------------------ interactive

/** «Tutorial interactivo»: the same topics, practised on pictures of the app, so nothing the person keeps is touched. */
@Composable
internal fun TutorialGuidedScreen(language: AppLanguage, onOpen: (String) -> Unit) {
    val insets = AppEdgeToEdge()
    val context = LocalContext.current
    val tutorial = rememberTutorial()
    var topicId by rememberSaveable { mutableStateOf<String?>(null) }
    var query by rememberSaveable { mutableStateOf("") }
    var done by remember { mutableStateOf(TutorialProgress.done(context)) }
    val topic = tutorial?.topic(topicId)
    val ticked = language.tutorial("Hecho", "Done", "Feito")
    Box(Modifier.fillMaxSize().testTag("tutorial_guided_screen")) {
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = insets.calculateBottomPadding() + 32.dp)) {
            item(key = "header") {
                AppDetailHeader(AppDestination.TUTORIAL_GUIDED.title(language), root = true,
                    meta = language.tutorial("Toca lo que se ilumina y aprende practicando", "Tap what lights up and learn by doing", "Toque no que se ilumina e aprenda praticando"))
            }
            if (tutorial != null) {
                item(key = "progress") {
                    val design = LocalAppDesign.current
                    val finished = tutorial.topics.count { it.id in done }
                    val next = tutorial.topics.firstOrNull { it.id !in done }
                    AppCard(Modifier.padding(horizontal = design.spacing.gutter).padding(top = 16.dp), featured = true) {
                        Text(language.tutorial("$finished de ${tutorial.topics.size} temas", "$finished of ${tutorial.topics.size} topics", "$finished de ${tutorial.topics.size} temas"),
                            style = LocalAppTextStyles.current.headline, color = design.palette.textPrimary)
                        Spacer(Modifier.height(10.dp))
                        AppProgressBar(finished / tutorial.topics.size.toFloat())
                        if (next != null) {
                            Spacer(Modifier.height(16.dp))
                            AppPrimaryCapsule(if (finished == 0) language.tutorial("Empezar", "Begin", "Começar") else language.tutorial("Continuar", "Continue", "Continuar"),
                                onClick = { topicId = next.id }, tag = "tutorial_continue")
                        }
                    }
                }
                item(key = "search") { TutorialSearch(language, query) { query = it } }
                tutorialIndex(tutorial, language, query, trailing = { if (it.id in done) ticked else null }) { topicId = it.id }
            }
        }
        if (tutorial != null && topic != null) TutorialLesson(tutorial, topic, language, onTopic = { topicId = it.id },
            onOpen = { topicId = null; onOpen(it) }, onClose = { topicId = null; done = TutorialProgress.done(context) })
    }
}

/**
 * One lesson, over everything: the instruction, a picture of the app with the place to touch lit in gold, and the way on.
 * Touching elsewhere says where to look; «Siguiente» always works, so nobody is stuck.
 */
@Composable
internal fun TutorialLesson(tutorial: Tutorial, topic: TutorialTopic, language: AppLanguage, onTopic: (TutorialTopic) -> Unit, onOpen: (String) -> Unit, onClose: () -> Unit) {
    val context = LocalContext.current
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    var step by rememberSaveable(topic.id) { mutableIntStateOf(0) }
    var missed by remember(topic.id, step) { mutableStateOf(false) }
    val finished = step >= topic.steps.size
    val next = tutorial.after(topic)
    fun advance() { step++; if (step >= topic.steps.size) TutorialProgress.finish(context, topic.id) }
    fun back() { if (step > 0) step-- else onClose() }

    val edges = rememberAppWindowHost()
    Dialog(onDismissRequest = ::back, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false, dismissOnClickOutside = false)) {
        val wide = appIsLandscapePhone()
        @Composable fun top() {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                AppGlassIconButton(Icons.Rounded.Close, language.tutorial("Cerrar", "Close", "Fechar"), onClose, tag = "tutorial_lesson_close")
                Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                    Text(topic.title.get(language), style = styles.headline, color = p.textPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.semantics { heading() })
                    Text(if (finished) language.tutorial("Terminado", "Finished", "Concluído")
                        else language.tutorial("Paso ${step + 1} de ${topic.steps.size}", "Step ${step + 1} of ${topic.steps.size}", "Passo ${step + 1} de ${topic.steps.size}"),
                        style = styles.footnote, color = p.textSecondary)
                }
            }
            Spacer(Modifier.height(10.dp))
            AppProgressBar(step / topic.steps.size.toFloat())
        }
        @Composable fun words(modifier: Modifier) {
            val place = topic.steps.getOrNull(step)?.place(language)
            Column(modifier) {
                Text(topic.steps[step].text.get(language), style = styles.body, color = p.textPrimary, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }.testTag("tutorial_instruction"))
                if (missed && place != null) Text(language.tutorial("Toca dentro del recuadro marcado.", "Tap inside the marked frame.", "Toque dentro da moldura marcada."),
                    style = styles.footnote, color = p.accent, modifier = Modifier.padding(top = 4.dp).semantics { liveRegion = LiveRegionMode.Polite }.testTag("tutorial_hint"))
            }
        }
        @Composable fun picture(modifier: Modifier) = TutorialPicture(topic, step, language, onHit = ::advance, onMiss = { missed = true }, modifier = modifier)
        @Composable fun actions() {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (step > 0) AppSecondaryCapsule(language.tutorial("Anterior", "Previous", "Anterior"), onClick = { step-- }, modifier = Modifier.weight(1f), fillWidth = true, tag = "tutorial_previous")
                AppPrimaryCapsule(language.tutorial("Siguiente", "Next", "Próximo"), onClick = ::advance, modifier = Modifier.weight(1f), tag = "tutorial_step_next")
            }
        }
        @Composable fun ColumnScope.ending() {
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.Center) {
                androidx.compose.material3.Icon(Icons.Outlined.CheckCircle, null, tint = p.accent, modifier = Modifier.size(44.dp))
                Spacer(Modifier.height(12.dp))
                Text(language.tutorial("Ya sabes usarlo", "Now you know how to use it", "Agora você já sabe usar"), style = styles.title1, color = p.textPrimary, modifier = Modifier.semantics { heading(); liveRegion = LiveRegionMode.Polite })
                Spacer(Modifier.height(20.dp))
                AppCard(featured = true) {
                    Text(language.tutorial("Por ejemplo", "For example", "Por exemplo"), style = styles.headline, color = p.textPrimary)
                    Spacer(Modifier.height(6.dp))
                    Text(topic.example.get(language), style = styles.body, color = p.textPrimary)
                }
            }
            // Side by side when the screen is low, so the example keeps its room.
            if (wide) Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                topic.open?.let { AppSecondaryCapsule(language.tutorial("Abrir en la app", "Open in the app", "Abrir no app"), onClick = { onOpen(it) }, modifier = Modifier.weight(1f), fillWidth = true, tag = "tutorial_lesson_open") }
                if (next != null) AppPrimaryCapsule(language.tutorial("Siguiente: ", "Next: ", "Próximo: ") + next.title.get(language), onClick = { onTopic(next) }, modifier = Modifier.weight(1f), tag = "tutorial_next_topic")
                else AppPrimaryCapsule(language.tutorial("Terminar", "Finish", "Concluir"), onClick = onClose, modifier = Modifier.weight(1f), tag = "tutorial_finish")
            } else Column(Modifier.fillMaxWidth().widthIn(max = 520.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Spacer(Modifier.height(4.dp))
                if (next != null) AppPrimaryCapsule(language.tutorial("Siguiente: ", "Next: ", "Próximo: ") + next.title.get(language), onClick = { onTopic(next) }, tag = "tutorial_next_topic")
                topic.open?.let { AppSecondaryCapsule(language.tutorial("Abrir en la app", "Open in the app", "Abrir no app"), onClick = { onOpen(it) }, fillWidth = true, tag = "tutorial_lesson_open") }
                if (next == null) AppPrimaryCapsule(language.tutorial("Terminar", "Finish", "Concluir"), onClick = onClose, tag = "tutorial_finish")
            }
        }
        Box(Modifier.fillMaxSize().lumenCanvas().testTag("tutorial_lesson")) {
            val page = Modifier.fillMaxSize().appWindowEdges(edges).padding(horizontal = design.spacing.gutter).padding(top = 8.dp)
            when {
                finished -> Column(page) { top(); ending() }
                wide -> Row(page, horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    // As wide as the hand needs, scrolled to the place: the whole page would be too small to read.
                    val scroll = rememberScrollState()
                    val place = topic.steps[step].place(language)
                    BoxWithConstraints(Modifier.weight(0.8f).fillMaxHeight().clip(RoundedCornerShape(20.dp))) {
                        val seen = constraints.maxHeight
                        val page = constraints.maxWidth / TutorialPictureRatio
                        LaunchedEffect(topic.id, step, seen) {
                            val centre = if (place == null) 0f else (place.y + place.height / 2) * page
                            scroll.scrollTo((centre - seen / 2).toInt().coerceIn(0, (page - seen).toInt().coerceAtLeast(0)))
                        }
                        Box(Modifier.fillMaxSize().verticalScroll(scroll)) { picture(Modifier.fillMaxWidth()) }
                    }
                    Column(Modifier.weight(1f).fillMaxHeight()) {
                        top()
                        words(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(vertical = 16.dp))
                        actions()
                    }
                }
                else -> Column(page, horizontalAlignment = Alignment.CenterHorizontally) {
                    top()
                    // Room for three lines, so the picture stays put from one step to the next.
                    Column(Modifier.fillMaxWidth().heightIn(min = 112.dp, max = 220.dp).verticalScroll(rememberScrollState()).padding(vertical = 12.dp)) { words(Modifier.fillMaxWidth()) }
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) { picture(Modifier) }
                    Spacer(Modifier.height(12.dp))
                    actions()
                }
            }
        }
    }
}

internal const val TutorialPictureRatio = 822f / 1782f
private val MarkNavy = androidx.compose.ui.graphics.Color(0xFF0C2C52)
private val MarkIvory = androidx.compose.ui.graphics.Color(0xFFFFFCF4)
private val MarkGold = androidx.compose.ui.graphics.Color(0xFFDDAA3A)

@Composable
private fun TutorialPicture(topic: TutorialTopic, step: Int, language: AppLanguage, onHit: () -> Unit, onMiss: () -> Unit, modifier: Modifier = Modifier) {
    val design = LocalAppDesign.current
    val p = design.palette
    val shape = RoundedCornerShape(20.dp)
    val place: TutorialPlace? = topic.steps[step].place(language)
    val bitmap = rememberAssetBitmap(topic.picture(step, language), 480)
    BoxWithConstraints(modifier.aspectRatio(TutorialPictureRatio, matchHeightConstraintsFirst = !appIsLandscapePhone())) {
    Box(
        Modifier.fillMaxSize().clip(shape).background(p.groupedSurface)
            .border(1.dp, p.hairline, shape).testTag("tutorial_picture")
            .clickable(remember { MutableInteractionSource() }, null, onClick = { if (place == null) onHit() else onMiss() })
            .clearAndSetSemantics { }
    ) {
        if (bitmap != null) Image(bitmap, null, Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds)
    }
    if (place != null) {
        val pulse = if (design.reduceMotion || androidx.compose.ui.platform.LocalInspectionMode.current) 1f else {
            val beat by rememberInfiniteTransition(label = "tutorial").animateFloat(0.2f, 1f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "place")
            beat
        }
        // At least a fingertip wide, and never past the picture's edge.
        val w = maxOf(maxWidth * place.width, 48.dp).coerceAtMost(maxWidth)
        val h = maxOf(maxHeight * place.height, 48.dp).coerceAtMost(maxHeight)
        val x = (maxWidth * (place.x + place.width / 2) - w / 2).coerceIn(0.dp, maxWidth - w)
        val y = (maxHeight * (place.y + place.height / 2) - h / 2).coerceIn(0.dp, maxHeight - h)
        // The pictures are of the light theme and the frame may fall on ivory, gold or navy: a navy ring lined in ivory shows on all three.
        val ring = RoundedCornerShape(12.dp)
        Box(Modifier.offset(x, y).size(w, h).clip(ring).background(MarkGold.copy(alpha = 0.30f * pulse))
            // The first border is painted last: navy at the edge, ivory just inside it.
            .border(3.dp, MarkNavy, ring).border(5.dp, MarkIvory, ring)
            .clickable(role = Role.Button, onClick = onHit)
            .semantics { contentDescription = language.tutorial("Lugar marcado", "Marked place", "Lugar marcado") }.testTag("tutorial_place"))
    }
    }
}
