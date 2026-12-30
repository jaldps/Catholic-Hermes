package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.LocalFlorist
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.models.AppLanguage
import com.example.data.repository.CatholicDataRepository
import com.example.data.repository.Chaplet
import com.example.data.repository.ChapletCatalog
import com.example.data.repository.ChapletGroup
import com.example.data.repository.ChapletNote
import com.example.data.repository.ChapletPrayers
import com.example.data.repository.ChapletPurpose
import com.example.data.repository.forPurpose
import com.example.ui.design.AppCategoryTile
import com.example.ui.design.AppEmptyState
import com.example.ui.design.AppGlassIconButton
import com.example.ui.design.AppGrid
import com.example.ui.design.AppGroupedRow
import com.example.ui.design.AppInlineTitle
import com.example.ui.design.AppMenuChip
import com.example.ui.design.AppMenuItem
import com.example.ui.design.AppPrimaryCapsule
import com.example.ui.design.AppSecondaryCapsule
import com.example.ui.design.GroupPosition
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles

/*
 * Orar › Coronillas: every chaplet as an art card, like the novenas. The landing leads with what is in
 * progress, what suits the day and what one may be praying for; then the whole collection, by whom each
 * chaplet is addressed to. Every card opens the chaplet's information page, and «Rezar» its guided reader.
 */

private fun AppLanguage.pick(es: String, en: String, pt: String): String = when (this) {
    AppLanguage.ES -> es
    AppLanguage.EN -> en
    AppLanguage.PT -> pt
}

private const val DivineMercyArt = "heroes/mysteries/divine_mercy.jpg"

private fun purposeIcon(purpose: ChapletPurpose): ImageVector = when (purpose) {
    ChapletPurpose.PROTECTION -> Icons.Outlined.Shield
    ChapletPurpose.HEALING -> Icons.Outlined.Spa
    ChapletPurpose.FAMILY -> Icons.Outlined.People
    ChapletPurpose.FAVOUR -> Icons.Outlined.StarOutline
    ChapletPurpose.CONVERSION -> Icons.Outlined.VolunteerActivism
    ChapletPurpose.REPARATION -> Icons.Outlined.FavoriteBorder
    ChapletPurpose.EUCHARIST -> Icons.Outlined.WbSunny
    ChapletPurpose.FAITH -> Icons.Outlined.LocalFireDepartment
    ChapletPurpose.DEPARTED -> Icons.Outlined.WbTwilight
}

private fun groupIcon(group: ChapletGroup): ImageVector = when (group) {
    ChapletGroup.GOD_CHRIST -> Icons.Outlined.Favorite
    ChapletGroup.MARY -> Icons.Outlined.LocalFlorist
    ChapletGroup.SAINTS -> Icons.Outlined.Groups
    ChapletGroup.ANGELS -> Icons.Outlined.Shield
    ChapletGroup.DEPARTED -> Icons.Outlined.WbTwilight
    ChapletGroup.INTENTION -> Icons.Outlined.StarOutline
}

private fun prayersLabel(count: Int, language: AppLanguage) =
    language.pick("$count oraciones", "$count prayers", "$count orações")

/** One card of the section: a chaplet of the catalogue, or the Divine Mercy chaplet, which has its own reader. */
private sealed interface ChapletCard {
    val key: String

    data object DivineMercy : ChapletCard { override val key = "divine-mercy" }
    data class Of(val chaplet: Chaplet) : ChapletCard { override val key get() = chaplet.id }
}

@Composable
private fun ChapletArtCard(
    card: ChapletCard,
    language: AppLanguage,
    inProgress: Pair<String, Int>?,
    aspectRatio: Float,
    tagPrefix: String,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (card) {
        ChapletCard.DivineMercy -> {
            val title = language.pick("Coronilla de la Divina Misericordia", "Chaplet of Divine Mercy", "Terço da Divina Misericórdia")
            RemoteArtCard(
                title = title, eyebrow = null, meta = language.pick("Oración guiada", "Guided prayer", "Oração guiada"),
                imageUrl = null, fallbackAsset = DivineMercyArt, aspectRatio = aspectRatio, onClick = onOpen,
                tag = "$tagPrefix${card.key}", description = title, modifier = modifier
            )
        }
        is ChapletCard.Of -> {
            val chaplet = card.chaplet
            val total = remember(chaplet.id) { ChapletPlan(chaplet).stepCount }
            val step = inProgress?.takeIf { it.first == chaplet.id }?.second
            val meta = if (step != null) language.pick("Paso ${step + 1} de $total", "Step ${step + 1} of $total", "Passo ${step + 1} de $total")
                else prayersLabel(total, language)
            RemoteArtCard(
                title = chaplet.title.get(language), eyebrow = null, meta = meta,
                imageUrl = null, fallbackAsset = chaplet.imagePath, aspectRatio = aspectRatio, onClick = onOpen,
                tag = "$tagPrefix${chaplet.id}", description = "${chaplet.title.get(language)}, $meta",
                progress = step?.let { (it + 1f) / total.coerceAtLeast(1) }, modifier = modifier
            )
        }
    }
}

@Composable
internal fun ChapletIndexView(
    header: LazyListScope.() -> Unit,
    currentLanguage: AppLanguage,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    group: ChapletGroup?,
    onGroup: (ChapletGroup?) -> Unit,
    purpose: ChapletPurpose?,
    onPurpose: (ChapletPurpose?) -> Unit,
    onOpenChaplet: (Chaplet) -> Unit,
    onOpenDivineMercy: () -> Unit,
    bottomPadding: Dp
) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    val context = LocalContext.current
    val catalog = remember { ChapletCatalog.default }
    val grid = novenaGridSpec()
    val today = remember { catalog.forWeekday(ChapletLaunch.isoToday()) }
    // The reader keeps one unfinished chaplet; its first prayer and its last «Amén» are not «in progress».
    val inProgress = remember {
        RosarySessionStore.load(context)?.let { s ->
            catalog.get(s.chapletId)?.takeIf { s.chapletStep in 1 until ChapletPlan(it).stepCount - 1 }?.let { it.id to s.chapletStep }
        }
    }
    val filtering = searchQuery.isNotBlank() || group != null || purpose != null

    fun open(card: ChapletCard) = when (card) {
        ChapletCard.DivineMercy -> onOpenDivineMercy()
        is ChapletCard.Of -> onOpenChaplet(card.chaplet)
    }
    fun LazyListScope.cards(section: String, cards: List<ChapletCard>, tagPrefix: String = "chaplet_card_") {
        items(cards.chunked(grid.perRow), key = { row -> "${section}_${row.first().key}" }) { row ->
            Row(
                Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter).padding(bottom = 12.dp).height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                row.forEach { card ->
                    ChapletArtCard(card, currentLanguage, inProgress, grid.aspectRatio, tagPrefix, { open(card) }, Modifier.weight(1f).fillMaxHeight())
                }
                repeat((grid.perRow - row.size).coerceAtLeast(0)) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
    fun LazyListScope.title(key: String, text: String, trailing: String? = null) {
        item(key = "chaplet_header_$key") { PrayerSectionHeader(text, trailing, Modifier.testTag("chaplet_group_$key")) }
    }

    LazyColumn(Modifier.fillMaxSize().testTag("chaplet_index"), contentPadding = PaddingValues(bottom = bottomPadding)) {
        header()

        item(key = "chaplet_filters") {
            Spacer(Modifier.height(16.dp))
            Row(
                Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter, vertical = 4.dp).testTag("chaplet_filter_chips"),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val whom = currentLanguage.pick("A quién", "To whom", "A quem")
                val why = currentLanguage.pick("Para qué", "What for", "Para quê")
                val all = currentLanguage.pick("Todas", "All", "Todos")
                AppMenuChip(
                    label = group?.let { groupTitle(it, currentLanguage) } ?: whom,
                    spokenLabel = "$whom: ${group?.let { groupTitle(it, currentLanguage) } ?: all}",
                    modifier = Modifier.weight(1f), compact = true, selected = group != null, tag = "chaplet_group_picker",
                    items = listOf(
                        AppMenuItem(all, icon = if (group == null) Icons.Filled.Check else null, selected = group == null, tag = "chaplet_filter_all") { onGroup(null) }
                    ) + ChapletGroup.entries.map { g ->
                        AppMenuItem(
                            groupTitle(g, currentLanguage), icon = if (group == g) Icons.Filled.Check else groupIcon(g),
                            selected = group == g, tag = "chaplet_filter_${g.key}"
                        ) { onGroup(g) }
                    }
                )
                AppMenuChip(
                    label = purpose?.title?.get(currentLanguage) ?: why,
                    spokenLabel = "$why: ${purpose?.title?.get(currentLanguage) ?: all}",
                    modifier = Modifier.weight(1f), compact = true, selected = purpose != null, tag = "chaplet_purpose_picker",
                    items = listOf(
                        AppMenuItem(all, icon = if (purpose == null) Icons.Filled.Check else null, selected = purpose == null, tag = "chaplet_purpose_filter_all") { onPurpose(null) }
                    ) + ChapletPurpose.entries.map { t ->
                        AppMenuItem(
                            t.title.get(currentLanguage), icon = if (purpose == t) Icons.Filled.Check else purposeIcon(t),
                            selected = purpose == t, tag = "chaplet_purpose_filter_${t.key}"
                        ) { onPurpose(t) }
                    }
                )
            }
        }

        if (filtering) {
            val base = purpose?.let { catalog.forPurpose(it) } ?: catalog.all
            val found = searchChaplets(base.filter { group == null || it.group == group }, searchQuery, currentLanguage)
            val mercyTitle = searchKey("Coronilla de la Divina Misericordia Chaplet of Divine Mercy Terço da Divina Misericórdia")
            val showsMercy = (purpose == null || purpose.includesDivineMercy) && (group == null || group == ChapletGroup.GOD_CHRIST) &&
                searchKey(searchQuery).split(' ').filter { it.isNotBlank() }.all { it in mercyTitle }
            val cards = (if (showsMercy) listOf(ChapletCard.DivineMercy) else emptyList()) + found.map { ChapletCard.Of(it) }
            title(
                "results",
                purpose?.title?.get(currentLanguage) ?: group?.let { groupTitle(it, currentLanguage) } ?: currentLanguage.pick("Resultados", "Results", "Resultados"),
                "${cards.size}"
            )
            if (purpose != null) item(key = "chaplet_purpose_summary") {
                Text(
                    purpose.summary.get(currentLanguage), style = styles.subhead, color = p.textSecondary,
                    modifier = Modifier.padding(horizontal = design.spacing.gutter).padding(bottom = 12.dp)
                )
            }
            if (cards.isEmpty()) item(key = "chaplet_empty") {
                AppEmptyState(
                    title = currentLanguage.pick("Ninguna coronilla coincide", "No chaplet matches", "Nenhum terço corresponde"),
                    body = currentLanguage.pick("Prueba con otro filtro.", "Try another filter.", "Tente outro filtro."),
                    modifier = Modifier.testTag("chaplet_filter_empty"),
                    illustration = R.drawable.ill_empty_search
                )
            } else cards("results", cards)
            item(key = "chaplet_clear") {
                Column(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    AppSecondaryCapsule(
                        label = currentLanguage.pick("Ver todas las coronillas", "Show all chaplets", "Ver todos os terços"),
                        onClick = { onSearchQueryChange(""); onGroup(null); onPurpose(null) },
                        tag = "chaplet_clear_filters"
                    )
                }
            }
            return@LazyColumn
        }

        val current = inProgress?.first?.let(catalog::get)
        if (current != null) {
            title("in_progress", currentLanguage.pick("En curso", "In progress", "Em andamento"))
            cards("in_progress", listOf(ChapletCard.Of(current)), "chaplet_current_card_")
        }

        title("purposes", currentLanguage.pick("¿Para qué quieres rezar?", "What are you praying for?", "Para que você quer rezar?"))
        item(key = "chaplet_purposes") {
            AppGrid(ChapletPurpose.entries.toList(), columns = if (grid.perRow > 2) 5 else 3, spacing = design.spacing.cardGap, modifier = Modifier.testTag("chaplet_purposes")) { t, m ->
                AppCategoryTile(
                    label = t.title.get(currentLanguage), icon = purposeIcon(t), onClick = { onPurpose(t) },
                    modifier = m, tag = "chaplet_purpose_${t.key}"
                )
            }
        }

        if (today.isNotEmpty()) {
            title("today", currentLanguage.pick("Para hoy", "For today", "Para hoje"))
            cards("today", today.map { ChapletCard.Of(it) }, "chaplet_today_card_")
        }

        ChapletGroup.entries.forEach { g ->
            val items = catalog.inGroup(g).map { ChapletCard.Of(it) }
            val cards = if (g == ChapletGroup.GOD_CHRIST) listOf(ChapletCard.DivineMercy) + items else items
            if (cards.isNotEmpty()) {
                title(g.key, groupTitle(g, currentLanguage), "${cards.size}")
                cards(g.key, cards)
            }
        }
    }
}

/** What one chaplet is, how its string is made, when and what for it is prayed, and its parts; «Rezar» opens the guided reader. */
@Composable
internal fun ChapletOverviewView(
    chaplet: Chaplet,
    repository: CatholicDataRepository,
    currentLanguage: AppLanguage,
    onPray: () -> Unit,
    onOpenPurpose: (ChapletPurpose) -> Unit,
    bottomPadding: Dp
) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    val context = LocalContext.current
    val title = chaplet.title.get(currentLanguage)
    val guide = remember(chaplet.id, currentLanguage) {
        runCatching { buildChapletGuide(chaplet, currentLanguage, ChapletPrayers.of(repository.vaticanPrayers)).guide }.getOrNull()
    }
    val total = remember(chaplet.id) { ChapletPlan(chaplet).stepCount }
    val step = remember(chaplet.id) {
        RosarySessionStore.load(context)?.takeIf { it.chapletId == chaplet.id }?.chapletStep?.takeIf { it in 1 until total - 1 }
    }
    val purposes = remember(chaplet.id) { ChapletPurpose.of(chaplet.id) }
    AppInlineTitle(title)

    LazyColumn(Modifier.fillMaxSize().testTag("chaplet_detail_${chaplet.id}"), contentPadding = PaddingValues(bottom = bottomPadding)) {
        item(key = "hero") {
            RemoteArtHeader(
                title = title, imageUrl = null, fallbackAsset = chaplet.imagePath,
                meta = listOf(groupTitle(chaplet.group, currentLanguage), prayersLabel(total, currentLanguage)).joinToString(" · "),
                titleTag = "chaplet_title"
            ) {
                AppGlassIconButton(
                    icon = Icons.Outlined.Share,
                    contentDescription = currentLanguage.pick("Compartir", "Share", "Compartilhar"),
                    onClick = { sharePrayerText(context, title, chaplet.summary.get(currentLanguage)) },
                    onImage = true, tag = "share_chaplet"
                )
            }
        }
        item(key = "intro") {
            Column(Modifier.padding(horizontal = design.spacing.gutter).padding(top = 6.dp)) {
                Text(chaplet.summary.get(currentLanguage), style = styles.callout, color = p.textPrimary)
                Spacer(Modifier.height(22.dp))
                AppPrimaryCapsule(
                    label = if (step == null) currentLanguage.pick("Rezar", "Pray", "Rezar")
                        else currentLanguage.pick("Continuar · Paso ${step + 1}", "Continue · Step ${step + 1}", "Continuar · Passo ${step + 1}"),
                    onClick = onPray, icon = Icons.Filled.PlayArrow, tag = "chaplet_start_button"
                )
            }
        }
        // «Uso libre» is how the files note that a chaplet has no day of its own.
        val whenText = if (chaplet.whenToPray.es.trim() == "Uso libre.") currentLanguage.pick("En cualquier momento.", "At any time.", "A qualquer momento.")
            else chaplet.whenToPray.get(currentLanguage)
        if (whenText.isNotBlank()) item(key = "when") {
            ChapletFact(currentLanguage.pick("Cuándo se reza", "When it is prayed", "Quando se reza"), whenText)
        }
        item(key = "how") {
            ChapletFact(
                currentLanguage.pick("Cómo se reza", "How it is prayed", "Como se reza"),
                if (chaplet.hasBeads) chaplet.instrument.get(currentLanguage)
                else currentLanguage.pick("Sin cuentas: la guía cuenta las oraciones por ti.", "No beads: the guide counts the prayers for you.", "Sem contas: o guia conta as orações por você."),
                tag = "chaplet_how"
            )
        }
        if (purposes.isNotEmpty()) {
            item(key = "purposes_header") { PrayerSectionHeader(currentLanguage.pick("Para qué se reza", "What it is prayed for", "Para que se reza")) }
            item(key = "purposes") {
                Column {
                    purposes.forEachIndexed { i, t ->
                        AppGroupedRow(
                            title = t.title.get(currentLanguage), subtitle = t.summary.get(currentLanguage), leadingIcon = purposeIcon(t),
                            position = rowPosition(i, purposes.size), onClick = { onOpenPurpose(t) }, tag = "chaplet_detail_purpose_${t.key}"
                        )
                    }
                }
            }
        }
        val sections = guide?.sections.orEmpty()
        if (sections.size > 1) {
            item(key = "parts_header") { PrayerSectionHeader(currentLanguage.pick("Partes", "Parts", "Partes"), "${sections.size}") }
            item(key = "parts") {
                Column(Modifier.padding(horizontal = design.spacing.gutter), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    sections.forEach { s ->
                        Column {
                            Text(s.title, style = styles.headline, color = p.textPrimary)
                            s.subtitle?.takeIf { it.isNotBlank() }?.let { Text(it, style = styles.subhead, color = p.textSecondary) }
                        }
                    }
                }
            }
        }
        chaplet.historicalNote?.let { note ->
            item(key = "history") {
                ChapletNoteSection(note.label?.get(currentLanguage)?.takeIf { it.isNotBlank() } ?: currentLanguage.pick("Nota histórica", "Historical note", "Nota histórica"), note, currentLanguage)
            }
        }
        chaplet.promise?.let { note ->
            item(key = "promise") {
                ChapletNoteSection(currentLanguage.pick("Promesa que refiere la fuente", "Promise the source reports", "Promessa que a fonte refere"), note, currentLanguage)
            }
        }
        item(key = "sources") {
            PrayerSectionHeader(currentLanguage.pick("Fuentes", "Sources", "Fontes"))
            Column(Modifier.padding(horizontal = design.spacing.gutter), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                chaplet.sources.forEach { Text(it.title.ifBlank { it.url }, style = styles.footnote, color = p.textSecondary) }
                chapletCreditLine(chaplet, currentLanguage).takeIf { it.isNotBlank() }?.let { Text(it, style = styles.caption, color = p.textSecondary) }
                chaplet.rights?.takeIf { it.isNotBlank() }?.let { Text(it, style = styles.caption, color = p.textSecondary) }
            }
        }
    }
}

private fun rowPosition(index: Int, size: Int): GroupPosition = when {
    size == 1 -> GroupPosition.Single
    index == 0 -> GroupPosition.First
    index == size - 1 -> GroupPosition.Last
    else -> GroupPosition.Middle
}

@Composable
private fun ChapletFact(title: String, text: String, tag: String? = null) {
    val design = LocalAppDesign.current
    PrayerSectionHeader(title)
    Text(
        text, style = LocalAppTextStyles.current.callout, color = design.palette.textPrimary,
        modifier = Modifier.padding(horizontal = design.spacing.gutter).then(if (tag != null) Modifier.testTag(tag) else Modifier)
    )
}

@Composable
private fun ChapletNoteSection(title: String, note: ChapletNote, language: AppLanguage) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    PrayerSectionHeader(title)
    Column(Modifier.padding(horizontal = design.spacing.gutter), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(note.text.get(language), style = styles.callout, color = design.palette.textPrimary)
        if (note.source.isNotBlank()) Text(note.source, style = styles.caption, color = design.palette.textSecondary)
    }
}
