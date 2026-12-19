package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.models.AppLanguage
import com.example.data.models.BibleBook
import com.example.data.models.BibleVerse
import com.example.data.repository.BibleData
import com.example.data.repository.CatholicDataRepository
import com.example.data.xref.BibleLine
import com.example.data.xref.CrossReference
import com.example.data.xref.CrossReferenceTuning
import com.example.data.xref.VerseRef
import com.example.ui.components.BibleArcsPanel
import com.example.ui.components.CrossReferenceArcStrip
import com.example.ui.components.crossReferenceInks
import com.example.ui.components.ContentLoadNotice
import com.example.ui.components.IoContent
import com.example.ui.components.rememberIoContent
import com.example.ui.design.AppCard
import com.example.ui.design.AppChip
import com.example.ui.design.AppEmptyState
import com.example.ui.design.AppGlassIconButton
import com.example.ui.design.AppGlassSurface
import com.example.ui.design.AppListGroup
import com.example.ui.design.AppListRow
import com.example.ui.design.AppSecondaryCapsule
import com.example.ui.design.appScreenInsets
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val SheetPreviewCount = 12
private const val PassageVersesAtFirst = 8

private fun AppLanguage.say(es: String, en: String, pt: String) = when (this) {
    AppLanguage.ES -> es
    AppLanguage.EN -> en
    AppLanguage.PT -> pt
}

private fun citation(book: BibleBook, chapter: Int, verse: Int, language: AppLanguage): String =
    citationOf(book.name.get(language), chapter, verse, language)

/** A value that may itself be null (no line for this edition), so "not read yet" stays distinct. */
private class Held<T>(val value: T)

/**
 * A cross-reference read that belongs to [key] (edition, language, book, chapter, verse…), off the main
 * thread, so the verse and the chapter never wait for it, and a read started for an earlier selection never
 * publishes into a later one. Only for [CrossReferenceTuning.asyncViews]: with the switch off, each view
 * reads as 2.6.15 did, during composition and with its old keys. With [retainOnReload], a new [revision]
 * under the same [key] keeps the previous answer up until the new one arrives.
 */
@Composable
private fun <T> rememberReferenceRead(
    key: List<Any?>,
    revision: Any? = Unit,
    retainOnReload: Boolean = false,
    read: () -> T
): IoContent<T> = rememberIoContent(key, revision, retainOnReload) {
    CrossReferenceTuning.readHook?.invoke(if (revision == Unit) key else key + listOf(revision))
    read()
}

/** Short book names for the arc baseline, in the reader's language. */
private fun shortBookName(id: String, language: AppLanguage): String =
    BibleData.catholicCanonBooks.firstOrNull { it.id == id }?.name?.get(language)
        ?.substringBefore(" (")?.split(' ')?.lastOrNull() ?: id

/**
 * What a tap on a verse opens: the verse, actions to copy, share or hear it,
 * its reach over the whole Bible as arcs, the places it is cross-referenced
 * (strongest first, each one tap from being read in place), and the
 * patristic gloss where the edition carries one.
 *
 * The caller provides the scroll container (a sheet); [onFollow] stays last
 * so a trailing lambda still binds to it.
 */
@Composable
fun VerseSheet(
    repository: CatholicDataRepository,
    book: BibleBook,
    chapterNumber: Int,
    verse: BibleVerse,
    currentLanguage: AppLanguage,
    onListen: (() -> Unit)? = null,
    onFollow: (VerseRef) -> Unit
) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val source = VerseRef(book.id, chapterNumber, verse.number)
    val edition by repository.activeBibleEditionId.collectAsState()
    val head: IoContent<Pair<Held<BibleLine?>, List<CrossReference>>>
    val resolved: IoContent<List<CatholicDataRepository.ResolvedCrossReference>>
    if (CrossReferenceTuning.asyncViews) {
        val selection = listOf(repository, source, currentLanguage, edition)
        // The bare targets and the line first (count, arcs, empty state, together so the header does not
        // jump), the quoted places after; the verse and its actions never wait for either.
        head = rememberReferenceRead(selection) {
            Held(repository.bibleLine(currentLanguage, edition)) to
                repository.crossReferenceTargets(book.id, chapterNumber, verse.number, currentLanguage, editionId = edition)
        }
        resolved = rememberReferenceRead(selection + "places") {
            repository.crossReferences(book.id, chapterNumber, verse.number, currentLanguage, editionId = edition)
        }
    } else {
        // 2.6.15: one read of the references and the line, during composition, with its own keys.
        val references = remember(source, currentLanguage, edition) {
            repository.crossReferences(book.id, chapterNumber, verse.number, currentLanguage, editionId = edition)
        }
        val line = remember(currentLanguage, edition) { repository.bibleLine(currentLanguage, edition) }
        head = IoContent(Held(line) to references.map { it.reference }, loading = false, failed = false, retry = {})
        resolved = IoContent(references, loading = false, failed = false, retry = {})
    }
    val line = head.data?.first?.value
    var copied by remember(source) { mutableStateOf(false) }
    val cite = citation(book, chapterNumber, verse.number, currentLanguage)
    val text = verse.text.get(currentLanguage)
    val inset = design.spacing.gutter + 4.dp

    Column(Modifier.fillMaxWidth().testTag("verse_sheet")) {
        Text(
            cite, style = styles.title2, color = p.textPrimary,
            modifier = Modifier.padding(horizontal = inset).padding(top = 6.dp).semantics { heading() }
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = text,
            style = styles.reading,
            color = p.textPrimary,
            // The reading measure of §3, not a fixed 640 dp.
            modifier = Modifier.widthIn(max = com.example.ui.design.appReadingMeasure() + inset * 2).fillMaxWidth().padding(horizontal = inset)
        )

        // Copy · share · listen, the reference's own action row.
        Spacer(Modifier.height(18.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SheetAction(
                icon = Icons.Outlined.ContentCopy,
                label = if (copied) currentLanguage.say("Copiado", "Copied", "Copiado") else currentLanguage.say("Copiar", "Copy", "Copiar"),
                tag = "verse_copy"
            ) {
                clipboard.setText(AnnotatedString("«$text» — $cite"))
                copied = true
            }
            SheetAction(Icons.Outlined.Share, currentLanguage.say("Compartir", "Share", "Partilhar"), "verse_share") {
                runCatching {
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "«$text» — $cite")
                    }
                    context.startActivity(Intent.createChooser(send, cite).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
            }
            if (onListen != null) {
                SheetAction(Icons.Outlined.Headphones, currentLanguage.say("Escuchar", "Listen", "Ouvir"), "verse_listen", onListen)
            }
        }

        Spacer(Modifier.height(24.dp))
        val references = head.data?.second ?: resolved.data?.map { it.reference }
        if (references == null) {
            ContentLoadNotice(currentLanguage, head.failed, head.retry, Modifier.testTag("cross_reference_loading"))
        } else if (references.isEmpty()) {
            AppEmptyState(
                title = currentLanguage.say("Sin referencias cruzadas", "No cross-references", "Sem referências cruzadas"),
                body = if (book.isDeuterocanonical) currentLanguage.say(
                    "La fuente abierta de referencias (OpenBible.info) no incluye los libros deuterocanónicos.",
                    "The open reference source (OpenBible.info) does not cover the deuterocanonical books.",
                    "A fonte aberta de referências (OpenBible.info) não inclui os livros deuterocanônicos."
                ) else currentLanguage.say(
                    "Este versículo no tiene referencias en la fuente incluida.",
                    "This verse has no references in the bundled source.",
                    "Este versículo não tem referências na fonte incluída."
                ),
                icon = Icons.Outlined.Hub
            )
        } else {
            Text(
                currentLanguage.say("Referencias cruzadas", "Cross-references", "Referências cruzadas"),
                style = styles.title3, color = p.textPrimary,
                modifier = Modifier.padding(horizontal = inset).semantics { heading() }
            )
            Spacer(Modifier.height(2.dp))
            Text(
                currentLanguage.say(
                    "${references.size} lugares · gira el teléfono para el estudio completo",
                    "${references.size} places · turn your phone for the full study",
                    "${references.size} lugares · gire o telefone para o estudo completo"
                ),
                style = styles.footnote, color = p.textSecondary,
                modifier = Modifier.padding(horizontal = inset)
            )
            Spacer(Modifier.height(12.dp))
            line?.let {
                AppCard(Modifier.padding(horizontal = design.spacing.gutter)) {
                    CrossReferenceArcStrip(
                        line = it,
                        source = source,
                        targets = references.map { r -> r.target },
                        modifier = Modifier.testTag("verse_arc_strip")
                    )
                    Spacer(Modifier.height(10.dp))
                    ArcLegend(currentLanguage)
                }
                Spacer(Modifier.height(14.dp))
            }
            val places = resolved.data
            if (places == null) ContentLoadNotice(currentLanguage, resolved.failed, resolved.retry, Modifier.testTag("cross_reference_loading"))
            else CrossReferenceList(places, currentLanguage, onFollow, Modifier.testTag("cross_reference_list"))
        }

        verse.commentary?.let { commentary ->
            Spacer(Modifier.height(28.dp))
            Text(
                currentLanguage.say("Comentario patrístico", "Patristic commentary", "Comentário patrístico"),
                style = styles.title3, color = p.textPrimary,
                modifier = Modifier.padding(horizontal = inset).semantics { heading() }
            )
            Spacer(Modifier.height(10.dp))
            AppCard(Modifier.padding(horizontal = design.spacing.gutter)) {
                Text(
                    verse.commentaryAuthor ?: currentLanguage.say("Padres de la Iglesia", "Church Fathers", "Padres da Igreja"),
                    style = styles.footnote, color = p.textSecondary
                )
                Spacer(Modifier.height(6.dp))
                Text(commentary.get(currentLanguage), style = styles.callout, color = p.textPrimary)
            }
        }

        Spacer(Modifier.height(24.dp))
        Text(
            text = currentLanguage.say(
                "Referencias: OpenBible.info (CC BY 4.0), del Treasury of Scripture Knowledge, adaptadas a la numeración de esta Biblia.",
                "References: OpenBible.info (CC BY 4.0), from the Treasury of Scripture Knowledge, renumbered to this Bible.",
                "Referências: OpenBible.info (CC BY 4.0), do Treasury of Scripture Knowledge, adaptadas à numeração desta Bíblia."
            ),
            style = styles.footnote,
            color = p.textSecondary,
            modifier = Modifier.padding(horizontal = inset)
        )
        Spacer(Modifier.height(8.dp))
    }
}

/**
 * The places a verse is cross-referenced, strongest first and each one tap from being read in place;
 * only the first [initial] are listed until the reader asks for all of them. Shared by the verse sheet
 * and the passage sheet of the courses and plans.
 */
@Composable
private fun CrossReferenceList(
    references: List<CatholicDataRepository.ResolvedCrossReference>,
    currentLanguage: AppLanguage,
    onFollow: (VerseRef) -> Unit,
    modifier: Modifier = Modifier,
    initial: Int = SheetPreviewCount,
    showAllTag: String = "cross_reference_show_all",
    rowTag: ((Int) -> String)? = null,
    /** Asks for more than [references] holds (the passage sheet lists only a few per verse). */
    onShowAll: (() -> Unit)? = null,
    total: Int = references.size
) {
    var shown by remember(references) { mutableIntStateOf(initial) }
    AppListGroup(modifier) {
        references.take(shown).forEachIndexed { index, ref ->
            AppListRow(
                title = ref.label,
                subtitle = ref.preview.ifBlank { null },
                onClick = { onFollow(ref.reference.target) },
                modifier = if (rowTag != null) Modifier.testTag(rowTag(index)) else Modifier
            )
        }
    }
    if (total > shown.coerceAtMost(references.size)) {
        Spacer(Modifier.height(12.dp))
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            AppSecondaryCapsule(
                label = currentLanguage.say("Ver las $total", "Show all $total", "Ver as $total"),
                onClick = { if (references.size > shown) shown = references.size else onShowAll?.invoke() },
                tag = showAllTag
            )
        }
    }
}

private class PassageSheetData(
    val passage: CatholicDataRepository.PassageCrossReferences,
    /** The one verse of a single-verse citation, to open it as the Bible reader does. */
    val single: Triple<BibleBook, Int, BibleVerse>?
)

/**
 * A scripture citation of a course or a reading plan (Hebrew psalm numbering, as written there) opened
 * as cross-references, for the edition the Bible reader is using. A single verse opens exactly the
 * reader's [VerseSheet]; a longer passage or a whole chapter lists the related passages verse by verse,
 * the strongest few of each, with the rest one tap away. The caller provides the sheet around it.
 */
@Composable
fun PassageCrossReferences(
    repository: CatholicDataRepository,
    raw: String,
    currentLanguage: AppLanguage,
    onFollow: (VerseRef) -> Unit
) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    val active by repository.activeBibleEditionId.collectAsState()
    val edition = repository.resolvedEditionId(active, currentLanguage)
    val loaded = rememberIoContent(listOf(repository, raw, edition, currentLanguage)) {
        val passage = repository.passageCrossReferences(raw, currentLanguage, edition)
        val only = repository.citedVerses(raw, edition, currentLanguage, maxVerses = 2).singleOrNull()
        val single = only?.let { ref ->
            val book = BibleData.catholicCanonBooks.firstOrNull { it.id == ref.bookId }
            val verse = book?.let { repository.getChapter(it.id, ref.chapter, currentLanguage, edition).verses.firstOrNull { v -> v.number == ref.verse } }
            if (book != null && verse != null) Triple(book, ref.chapter, verse) else null
        }
        PassageSheetData(passage, single)
    }
    val data = loaded.data
    if (data == null) {
        ContentLoadNotice(currentLanguage, loaded.failed, loaded.retry)
        return
    }
    data.single?.let { (book, chapter, verse) ->
        VerseSheet(repository, book, chapter, verse, currentLanguage, onFollow = onFollow)
        return
    }
    val passage = data.passage
    val inset = design.spacing.gutter + 4.dp
    val async = CrossReferenceTuning.asyncViews
    // Everything shown below belongs to this citation in this edition and language. With the switch off,
    // the state is kept per citation, as in 2.6.15.
    val selection = listOf(raw, edition, currentLanguage)
    val stateKey: Any = if (async) selection else raw
    val currentSelection by rememberUpdatedState(selection)
    val scope = rememberCoroutineScope()
    var shownVerses by remember(stateKey) { mutableIntStateOf(PassageVersesAtFirst) }
    // Verses whose full list was asked for, loaded when first needed.
    var expanded by remember(stateKey) { mutableStateOf(emptyMap<VerseRef, List<CatholicDataRepository.ResolvedCrossReference>>()) }
    // Verses whose full list is being read, and those whose read failed (shown with a retry).
    var asked by remember(stateKey) { mutableStateOf(emptySet<VerseRef>()) }
    var failedAll by remember(stateKey) { mutableStateOf(emptySet<VerseRef>()) }
    val showAll: (VerseRef) -> Unit = { source ->
        if (async) {
            if (source !in asked) {
                asked = asked + source
                failedAll = failedAll - source
                scope.launch {
                    val all = try {
                        withContext(Dispatchers.IO) {
                            CrossReferenceTuning.readHook?.invoke(selection + source)
                            repository.crossReferences(source.bookId, source.chapter, source.verse, currentLanguage, editionId = edition)
                        }
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (_: Exception) {
                        null
                    }
                    // An answer for an earlier citation, edition or language is dropped, never shown.
                    if (currentSelection == selection) {
                        if (all != null) expanded = expanded + (source to all) else failedAll = failedAll + source
                        asked = asked - source
                    }
                }
            }
        } else {
            expanded = expanded + (source to repository.crossReferences(
                source.bookId, source.chapter, source.verse, currentLanguage, editionId = edition))
        }
    }

    Column(Modifier.fillMaxWidth().testTag("passage_xref_sheet")) {
        Text(
            passage.label, style = styles.title2, color = p.textPrimary,
            modifier = Modifier.padding(horizontal = inset).padding(top = 6.dp).semantics { heading() }
        )
        Spacer(Modifier.height(4.dp))
        Text(
            currentLanguage.say("Referencias cruzadas", "Cross-references", "Referências cruzadas") +
                if (passage.verses.isEmpty()) "" else " · " + currentLanguage.say(
                    "${passage.totalReferences} lugares en ${passage.versesWithReferences} versículos",
                    "${passage.totalReferences} places in ${passage.versesWithReferences} verses",
                    "${passage.totalReferences} lugares em ${passage.versesWithReferences} versículos"
                ),
            style = styles.footnote, color = p.textSecondary,
            modifier = Modifier.padding(horizontal = inset)
        )
        Spacer(Modifier.height(18.dp))
        if (passage.verses.isEmpty()) {
            val deutero = passage.verseCount > 0 && BibleData.catholicCanonBooks
                .firstOrNull { it.id == com.example.data.liturgy.ScriptureReference.parse(raw)?.bookId }?.isDeuterocanonical == true
            AppEmptyState(
                title = currentLanguage.say("Sin referencias cruzadas", "No cross-references", "Sem referências cruzadas"),
                body = if (deutero) currentLanguage.say(
                    "La fuente abierta de referencias (OpenBible.info) no incluye los libros deuterocanónicos.",
                    "The open reference source (OpenBible.info) does not cover the deuterocanonical books.",
                    "A fonte aberta de referências (OpenBible.info) não inclui os livros deuterocanônicos."
                ) else currentLanguage.say(
                    "Este pasaje no tiene referencias en la fuente incluida.",
                    "This passage has no references in the bundled source.",
                    "Esta passagem não tem referências na fonte incluída."
                ),
                icon = Icons.Outlined.Hub
            )
        } else {
            passage.verses.take(shownVerses).forEachIndexed { group, verse ->
                Text(
                    verse.citation, style = styles.headline, color = p.textPrimary,
                    modifier = Modifier.padding(horizontal = inset).padding(top = if (group == 0) 0.dp else 20.dp, bottom = 8.dp)
                        .semantics { heading() }
                )
                val listed = expanded[verse.source] ?: verse.references
                val reading = verse.source in asked
                val failed = verse.source in failedAll
                CrossReferenceList(
                    references = listed,
                    currentLanguage = currentLanguage,
                    onFollow = onFollow,
                    initial = listed.size,
                    showAllTag = "passage_xref_more_$group",
                    rowTag = { "passage_xref_${group}_$it" },
                    onShowAll = { showAll(verse.source) },
                    // While the full list loads, or after it failed, the notice below stands in for "show all".
                    total = if (reading || failed) listed.size else verse.total.coerceAtMost(60),
                    modifier = Modifier.testTag("passage_xref_list_$group")
                )
                if (reading || failed) ContentLoadNotice(
                    currentLanguage, failed, { showAll(verse.source) }, Modifier.testTag("passage_xref_loading_$group")
                )
            }
            if (passage.verses.size > shownVerses) {
                Spacer(Modifier.height(16.dp))
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    AppSecondaryCapsule(
                        label = currentLanguage.say("Más versículos", "More verses", "Mais versículos"),
                        onClick = { shownVerses = passage.verses.size },
                        tag = "passage_xref_more_verses"
                    )
                }
            }
            if (passage.truncated) {
                Spacer(Modifier.height(12.dp))
                Text(
                    currentLanguage.say(
                        "Se muestran los ${passage.verses.size} primeros versículos con referencias de ${passage.versesWithReferences}. Abre el capítulo en la Biblia para ver el resto.",
                        "Showing the first ${passage.verses.size} of ${passage.versesWithReferences} verses with references. Open the chapter in the Bible for the rest.",
                        "Mostrando os ${passage.verses.size} primeiros versículos com referências de ${passage.versesWithReferences}. Abra o capítulo na Bíblia para ver o resto."
                    ),
                    style = styles.footnote, color = p.textSecondary,
                    modifier = Modifier.padding(horizontal = inset).testTag("passage_xref_truncated")
                )
            }
        }
        Spacer(Modifier.height(24.dp))
        Text(
            text = currentLanguage.say(
                "Referencias: OpenBible.info (CC BY 4.0), del Treasury of Scripture Knowledge, adaptadas a la numeración de esta Biblia.",
                "References: OpenBible.info (CC BY 4.0), from the Treasury of Scripture Knowledge, renumbered to this Bible.",
                "Referências: OpenBible.info (CC BY 4.0), do Treasury of Scripture Knowledge, adaptadas à numeração desta Bíblia."
            ),
            style = styles.footnote, color = p.textSecondary,
            modifier = Modifier.padding(horizontal = inset)
        )
        Spacer(Modifier.height(8.dp))
    }
}

/**
 * The quiet entry point to [PassageCrossReferences]: the citation on the left and a «Referencias» chip
 * on the right, for a course's reading or a plan's chapter. [tag] goes on the chip.
 */
@Composable
fun CrossReferenceAction(
    label: String,
    currentLanguage: AppLanguage,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalAppDesign.current.palette
    val action = currentLanguage.say("Referencias", "Cross-references", "Referências")
    // Side by side when they fit; at a narrow width or a large text size the chip drops under the citation
    // instead of squeezing it.
    @OptIn(ExperimentalLayoutApi::class)
    FlowRow(
        modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        // The chip's own description already says which citation it opens, so a screen reader hears it once.
        Text(
            label, style = LocalAppTextStyles.current.subhead, color = p.textSecondary,
            modifier = Modifier.align(Alignment.CenterVertically).clearAndSetSemantics {}
        )
        AppChip(
            label = action, selected = false, onClick = onClick,
            modifier = Modifier.align(Alignment.CenterVertically).testTag(tag).semantics { contentDescription = "$action · $label" }
        )
    }
}

/** A glass circle with its label under it, as in the reference's action rows. */
@Composable
private fun SheetAction(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, tag: String, onClick: () -> Unit) {
    val p = LocalAppDesign.current.palette
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(76.dp)) {
        AppGlassIconButton(icon = icon, contentDescription = label, onClick = onClick, tag = tag)
        Spacer(Modifier.height(4.dp))
        Text(label, style = LocalAppTextStyles.current.caption, color = p.textSecondary, maxLines = com.example.ui.design.appMaxLines(1), overflow = TextOverflow.Ellipsis)
    }
}

/** What the two inks of the arcs mean. */
@Composable
private fun ArcLegend(currentLanguage: AppLanguage) {
    val p = LocalAppDesign.current.palette
    val styles = LocalAppTextStyles.current
    val inks = crossReferenceInks()
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
        LegendItem(inks.first, currentLanguage.say("Antiguo Testamento", "Old Testament", "Antigo Testamento"))
        LegendItem(inks.second, currentLanguage.say("Nuevo Testamento", "New Testament", "Novo Testamento"))
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(6.dp))
        Text(label, style = LocalAppTextStyles.current.caption, color = LocalAppDesign.current.palette.textSecondary)
    }
}

/**
 * The landscape study beside the text: every connection in the Bible, faint,
 * with the studied verse's (or, before one is chosen, the whole chapter's)
 * inked over it, and the list of where they lead.
 */
@Composable
fun CrossReferenceStudy(
    repository: CatholicDataRepository,
    book: BibleBook,
    chapterNumber: Int,
    verse: Int?,
    currentLanguage: AppLanguage,
    onFollow: (VerseRef) -> Unit,
    modifier: Modifier = Modifier,
    /** Landscape phone: the narrow 286 dp panel gives the list more of the height. */
    compact: Boolean = false,
    /** Landscape phone: what the book is (chapter 1), which no longer sits above the reading column. */
    summary: String? = null
) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    val insets = appScreenInsets()
    val edition by repository.activeBibleEditionId.collectAsState()
    val lineRead: IoContent<Held<BibleLine?>>
    val referencesRead: IoContent<List<CatholicDataRepository.ResolvedCrossReference>>
    val focus: List<Pair<VerseRef, VerseRef>>
    if (CrossReferenceTuning.asyncViews) {
        lineRead = rememberReferenceRead(listOf(repository, currentLanguage, edition)) { Held(repository.bibleLine(currentLanguage, edition)) }
        val selection = listOf(repository, book.id, chapterNumber, verse, currentLanguage, edition)
        referencesRead = rememberReferenceRead(selection) {
            if (verse == null) emptyList()
            else repository.crossReferences(book.id, chapterNumber, verse, currentLanguage, editionId = edition)
        }
        // Before a verse is chosen, the chapter's own web: each verse's three
        // strongest links, so the panel is never empty on arrival. The arcs need
        // only where each link lands, so drawing them quotes no text. Within the
        // chapter, the arcs on screen stay up until the next verse's arrive.
        val focusRead = rememberReferenceRead(
            listOf(repository, book.id, chapterNumber, currentLanguage, edition, "focus"), revision = verse, retainOnReload = true
        ) {
            if (verse != null) repository.crossReferenceTargets(book.id, chapterNumber, verse, currentLanguage, editionId = edition)
                .map { VerseRef(book.id, chapterNumber, verse) to it.target }
            else repository.chapterCrossReferenceFocus(book.id, chapterNumber, currentLanguage, edition)
        }
        focus = focusRead.data ?: emptyList()
    } else {
        // 2.6.15: read during composition, with its own keys.
        val line = remember(currentLanguage, edition) { repository.bibleLine(currentLanguage, edition) }
        val counts = remember(book.id, chapterNumber, currentLanguage, edition) {
            repository.crossReferenceCounts(book.id, chapterNumber, currentLanguage, edition)
        }
        val references = remember(book.id, chapterNumber, verse, currentLanguage, edition) {
            if (verse == null) emptyList()
            else repository.crossReferences(book.id, chapterNumber, verse, currentLanguage, editionId = edition)
        }
        focus = remember(book.id, chapterNumber, verse, currentLanguage, edition) {
            if (verse != null) references.map { VerseRef(book.id, chapterNumber, verse) to it.reference.target }
            else if (CrossReferenceTuning.lightFocus) repository.chapterCrossReferenceFocus(book.id, chapterNumber, currentLanguage, edition)
            else counts.keys.sorted().flatMap { v ->
                repository.crossReferences(book.id, chapterNumber, v, currentLanguage, limit = 3, editionId = edition)
                    .map { VerseRef(book.id, chapterNumber, v) to it.reference.target }
            }
        }
        lineRead = IoContent(Held(line), loading = false, failed = false, retry = {})
        referencesRead = IoContent(references, loading = false, failed = false, retry = {})
    }
    CrossReferenceTuning.focusDrawn?.let { observe -> SideEffect { observe(focus) } }

    Column(
        modifier
            .padding(top = if (compact) (insets.calculateTopPadding() - 6.dp).coerceAtLeast(0.dp) else insets.calculateTopPadding(), end = design.spacing.gutter, bottom = 12.dp)
            .testTag("cross_reference_study")
    ) {
        val held = lineRead.data
        if (held == null) {
            ContentLoadNotice(currentLanguage, lineRead.failed, lineRead.retry, Modifier.testTag("cross_reference_loading"))
            return@Column
        }
        val line = held.value
        if (line == null) {
            AppEmptyState(
                title = currentLanguage.say("Estudio no disponible", "Study unavailable", "Estudo indisponível"),
                icon = Icons.Outlined.Hub
            )
            return@Column
        }
        val label = if (verse != null) citation(book, chapterNumber, verse, currentLanguage)
        else "${book.name.get(currentLanguage)} $chapterNumber · " + currentLanguage.say(
            "toca un versículo", "tap a verse", "toque um versículo"
        )
        AppGlassSurface(Modifier.fillMaxWidth().then(if (compact) Modifier else Modifier.weight(0.56f)), lifted = false) {
            if (compact) Column(Modifier.fillMaxWidth()) {
                // Landscape phone: the title sits above the arcs, never over them; the book's summary under them.
                Text(label, style = styles.subhead.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold), color = p.textPrimary,
                    maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = 4.dp))
                BibleArcsPanel(
                    line = line,
                    allConnections = { repository.allCrossReferences(currentLanguage, minVotes = 15, editionId = edition) },
                    focus = focus,
                    focusLabel = null,
                    bookLabel = { shortBookName(it, currentLanguage) },
                    modifier = Modifier.fillMaxWidth().height(102.dp).padding(start = 4.dp, end = 4.dp, top = 6.dp, bottom = 8.dp)
                )
                if (verse == null && !summary.isNullOrBlank()) Text(
                    summary, style = styles.footnote, color = p.textSecondary,
                    modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = 2.dp, bottom = 10.dp).testTag("bible_book_summary")
                )
            } else BibleArcsPanel(
                line = line,
                allConnections = { repository.allCrossReferences(currentLanguage, minVotes = 15, editionId = edition) },
                focus = focus,
                focusLabel = label,
                bookLabel = { shortBookName(it, currentLanguage) },
                modifier = Modifier.fillMaxSize().padding(4.dp)
            )
        }
        Spacer(Modifier.height(if (compact) 8.dp else 12.dp))
        val places = referencesRead.data
        Box(Modifier.weight(if (compact) 1f else 0.44f).fillMaxWidth()) {
            if (verse == null) {
              Column(Modifier.fillMaxSize().then(if (compact) Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()) else Modifier)) {
                Text(
                    text = currentLanguage.say(
                        "Cada arco une dos pasajes que se iluminan entre sí: en oro y tinta el Antiguo y el Nuevo Testamento. Toca un versículo a la izquierda para seguir sus conexiones.",
                        "Each arc joins two passages that shed light on each other, the Old and New Testaments in their own inks. Tap a verse on the left to follow its connections.",
                        "Cada arco une duas passagens que se iluminam mutuamente, o Antigo e o Novo Testamento em suas tintas. Toque um versículo à esquerda para seguir suas conexões."
                    ),
                    style = if (compact) styles.footnote else styles.callout,
                    color = p.textSecondary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
                )
              }
            } else if (places == null) {
                ContentLoadNotice(currentLanguage, referencesRead.failed, referencesRead.retry, Modifier.testTag("cross_reference_loading"))
            } else if (places.isEmpty()) {
                AppEmptyState(
                    title = currentLanguage.say("Sin referencias", "No references", "Sem referências"),
                    icon = Icons.Outlined.Hub
                )
            } else {
                LazyColumn(Modifier.fillMaxSize()) {
                    item {
                        // Landscape phone: the list's card runs edge to edge with the arcs panel (the group's own gutter is taken back).
                        AppListGroup(if (compact) Modifier.layout { measurable, constraints ->
                            val gutter = design.spacing.gutter.roundToPx()
                            val placeable = measurable.measure(constraints.copy(minWidth = constraints.maxWidth + 2 * gutter, maxWidth = constraints.maxWidth + 2 * gutter))
                            layout(constraints.maxWidth, placeable.height) { placeable.place(-gutter, 0) }
                        } else Modifier.padding(start = 0.dp)) {
                            places.forEach { ref ->
                                AppListRow(
                                    title = ref.label,
                                    subtitle = ref.preview.ifBlank { null },
                                    onClick = { onFollow(ref.reference.target) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
