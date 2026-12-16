package com.example.ui.screens

import coil.compose.AsyncImage
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.example.data.models.AppLanguage
import com.example.data.models.ChristManifestation
import com.example.data.models.LocalizedText
import com.example.data.models.MarianApparition
import com.example.data.repository.CatholicDataRepository
import com.example.data.repository.DevotionImageCredit
import com.example.data.repository.DevotionImageCredits
import com.example.ui.design.AppEmptyState
import com.example.ui.design.appIsTwoPane
import com.example.ui.design.appIsLandscapePhone
import com.example.R
import com.example.ui.design.AppFilterChips
import com.example.ui.design.AppFilterMenu
import com.example.ui.design.AppInlineTitle
import com.example.ui.design.AppListGroup
import com.example.ui.design.AppListRow
import com.example.ui.design.AppSearchBar
import com.example.ui.design.AppSecondaryCapsule
import com.example.ui.design.AppSegmentedTabs
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles

// -----------------------------------------------------------------------------
// Mary & Jesus: Marian advocations and devotions to Christ, a searchable list
// grouped by region, and a reading page for each devotion.
// -----------------------------------------------------------------------------

/** Sentinel for "every region". */
internal const val EVERY_REGION = "ALL"

/** Regions in the order they appear; any other value in the data follows. */
internal val REGION_ORDER = listOf("Americas", "Europe", "Asia_Africa", "Universal")

internal fun regionLabel(region: String, language: AppLanguage): String = when (region) {
    EVERY_REGION -> language.tr("Todas", "All", "Todas")
    "Americas" -> language.tr("Américas", "Americas", "Américas")
    "Europe" -> language.tr("Europa", "Europe", "Europa")
    "Asia_Africa" -> language.tr("Asia y África", "Asia & Africa", "Ásia e África")
    "Universal" -> language.tr("Universales", "Universal", "Universais")
    else -> region.replace('_', ' ')
}

/** One row of the list, whichever category it comes from. */
private data class DevotionRowData(
    val id: String,
    val region: String,
    val title: String,
    val subtitle: String,
    val year: String?
)

@Composable
internal fun DevotionsExplorerScreen(
    repository: CatholicDataRepository,
    language: AppLanguage,
    nav: DoctrineNav,
    spec: RootSpec,
    searchQuery: String? = null,
    categoryIndex: Int? = null,
    regionFilter: String? = null,
    headerItem: (@Composable () -> Unit)? = null,
    onSelect: ((String) -> Unit)? = null
) {
    val state = rememberLazyListState()
    var localCategory by rememberSaveable { mutableStateOf(0) }
    var localQuery by rememberSaveable { mutableStateOf("") }
    var localRegion by rememberSaveable { mutableStateOf(EVERY_REGION) }
    val category = categoryIndex ?: localCategory
    val query = searchQuery ?: localQuery
    val region = regionFilter ?: localRegion

    val marian = repository.marianApparitions
    val christ = repository.christManifestations
    val q = query.trim().lowercase()

    fun hit(vararg fields: String) = q.isEmpty() || fields.any { it.lowercase().contains(q) }

    val rows: List<DevotionRowData> = remember(category, q, language, marian, christ) {
        if (category == 0) {
            marian.filter {
                hit(
                    it.title.get(language), it.country.get(language), it.location.get(language),
                    it.patronageOf.get(language), it.primarySanctuary.get(language), it.recordedMiracles.get(language)
                )
            }.map {
                DevotionRowData(
                    it.id, it.region, splitAlias(it.title.get(language)).title,
                    it.location.get(language), devotionYear(it.year, language)
                )
            }
        } else {
            christ.filter {
                hit(
                    it.title.get(language), it.country.get(language), it.primarySanctuary.get(language),
                    it.originHistory.get(language), it.recordedMiracles.get(language)
                )
            }.map {
                DevotionRowData(
                    it.id, it.region, splitAlias(it.title.get(language)).title, it.country.get(language),
                    it.year.takeIf { y -> y.isNotBlank() }?.let { y -> devotionYear(y, language) }
                )
            }
        }
    }
    val inRegion = if (region == EVERY_REGION) rows else rows.filter { it.region == region }

    val regionKeys = listOf(EVERY_REGION) + REGION_ORDER
    val regionIndex = regionKeys.indexOf(region).coerceAtLeast(0)
    val grouped: List<Pair<String, List<DevotionRowData>>> =
        if (region == EVERY_REGION) {
            val known = REGION_ORDER.map { r -> r to rows.filter { it.region == r } }
            val others = rows.filter { it.region !in REGION_ORDER }.groupBy { it.region }.toList()
            (known + others).filter { it.second.isNotEmpty() }
        } else {
            listOf(region to inRegion).filter { it.second.isNotEmpty() }
        }

    LazyColumn(
        state = state,
        modifier = Modifier.fillMaxSize().testTag("devotions_explorer_screen"),
        contentPadding = PaddingValues(bottom = LocalBottomPad.current)
    ) {
        item(key = "hero", contentType = "hero") { if (headerItem != null) headerItem() else RootHeader(spec) }
        item(key = "controls") {
            if (categoryIndex == null && searchQuery == null && regionFilter == null) {
            Spacer(Modifier.height(4.dp))
            AppSegmentedTabs(
                options = listOf(
                    language.tr("Nuestra Señora", "Our Lady", "Nossa Senhora"),
                    language.tr("Cristo", "Christ", "Cristo")
                ),
                selectedIndex = category,
                onSelect = { localCategory = it },
                modifier = Modifier.testTag("devotions_category_picker")
            )
            Spacer(Modifier.height(14.dp))
            AppSearchBar(
                value = query,
                onValueChange = { localQuery = it },
                placeholder = language.tr("Nombre, país o santuario", "Name, country or shrine", "Nome, país ou santuário"),
                tag = "devotions_search_input"
            )
            Spacer(Modifier.height(12.dp))
            AppFilterMenu(
                prefix = language.tr("Región", "Region", "Região"),
                options = regionKeys.map { regionLabel(it, language) },
                selectedIndex = regionIndex,
                onSelect = { localRegion = regionKeys[it] },
                tag = "devotions_region_picker"
            )
            }
        }

        if (inRegion.isEmpty()) {
            item(key = "empty") {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    AppEmptyState(
                        title = language.tr("Nada coincide", "Nothing matches", "Nada corresponde"),
                        body = language.tr(
                            "Prueba con otra búsqueda o quita los filtros.",
                            "Try another search or clear the filters.",
                            "Tente outra busca ou limpe os filtros."
                        ),
                        icon = Icons.Outlined.Search,
                        modifier = Modifier.testTag("list_empty"),
                        illustration = R.drawable.ill_empty_search
                    )
                    AppSecondaryCapsule(
                        label = language.tr("Quitar filtros", "Clear filters", "Limpar filtros"),
                        onClick = { localQuery = ""; localRegion = EVERY_REGION },
                        tag = "devotions_clear_filters"
                    )
                }
            }
        } else {
            grouped.forEach { (key, members) ->
                item(key = "h_$key", contentType = "header") {
                    SectionHeader(
                        if (region == EVERY_REGION) regionLabel(key, language)
                        else if (category == 0) language.tr("Advocaciones marianas", "Marian titles", "Advocações marianas")
                        else language.tr("Devociones a Cristo", "Devotions to Christ", "Devoções a Cristo"),
                        trailing = "${members.size}",
                        topGap = 24.dp
                    )
                }
                itemsIndexed(members, key = { _, m -> "d_${m.id}" }, contentType = { _, _ -> "devotion" }) { i, m ->
                    LeadRow(
                        title = m.title,
                        subtitle = m.subtitle,
                        trailingText = m.year,
                        position = groupPosition(i, members.size),
                        onClick = { val key = "devotion:${m.id}"; nav.open(key); onSelect?.invoke(key) },
                        tag = "devotion_card_${m.id}",
                        selected = LocalOpenEntry.current == "devotion:${m.id}"
                    )
                }
            }
        }
    }
}

// ------------------------------------------------------------------ detail

@Composable
internal fun DevotionDetail(
    id: String,
    repository: CatholicDataRepository,
    language: AppLanguage,
    nav: DoctrineNav
) {
    val marian = repository.marianApparitions.firstOrNull { it.id == id }
    val christ = repository.christManifestations.firstOrNull { it.id == id }
    val context = LocalContext.current
    val credits = remember(context) { DevotionImageCredits.install(context); DevotionImageCredits.default }
    val credit = remember(credits, id) { credits.imagePath(id)?.let { credits.credit(id) } }
    // The devotion's own picture heads its page; without one, the section's art stays.
    CompositionLocalProvider(LocalReaderArt provides (credit?.let { credits.imagePath(id) } ?: LocalReaderArt.current)) {
        when {
            marian != null -> MarianPage(marian, language, nav, credit)
            christ != null -> ChristPage(christ, language, nav, credit)
        }
    }
}

@Composable
private fun MarianPage(item: MarianApparition, language: AppLanguage, nav: DoctrineNav, credit: DevotionImageCredit?) {
    val ta = splitAlias(item.title.get(language))
    AppInlineTitle(ta.title)
    val year = devotionYear(item.year, language)
    DevotionPage(
        language = language,
        nav = nav,
        id = item.id,
        title = ta.title,
        eyebrow = language.tr("Advocación mariana", "Marian title", "Advocação mariana") + if (year.isNotBlank()) " · $year" else "",
        alias = ta.alias,
        facts = listOf(
            language.tr("Fiesta", "Feast day", "Festa") to item.feastDay.get(language),
            language.tr("País", "Country", "País") to item.country.get(language),
            language.tr("Lugar", "Place", "Lugar") to item.location.get(language),
            language.tr("Santuario", "Shrine", "Santuário") to item.primarySanctuary.get(language),
            language.tr("Patronazgo", "Patronage", "Padroado") to item.patronageOf.get(language)
        ),
        historyLabel = language.tr("Historia", "History", "História"),
        history = item.historyAndApparition.get(language),
        meaningLabel = null,
        meaning = null,
        promises = item.promises.get(language),
        miraclesLabel = language.tr("Milagros destacados", "Recorded miracles", "Milagres registados"),
        miracles = item.recordedMiracles.get(language),
        prayerTitle = language.tr(
            "Oración de veneración e intercesión",
            "Prayer of veneration and intercession",
            "Oração de veneração e intercessão"
        ),
        prayer = item.venerationPrayer.get(language),
        extras = item.extras(language),
        credit = credit
    )
}

@Composable
private fun ChristPage(item: ChristManifestation, language: AppLanguage, nav: DoctrineNav, credit: DevotionImageCredit?) {
    val ta = splitAlias(item.title.get(language))
    AppInlineTitle(ta.title)
    DevotionPage(
        language = language,
        nav = nav,
        id = item.id,
        title = ta.title,
        eyebrow = language.tr("Devoción a Cristo", "Devotion to Christ", "Devoção a Cristo") +
            devotionYear(item.year, language).let { if (it.isNotBlank()) " · $it" else "" },
        alias = ta.alias,
        facts = listOf(
            language.tr("Fiesta", "Feast day", "Festa") to item.feastDay.get(language),
            language.tr("País", "Country", "País") to item.country.get(language),
            language.tr("Santuario principal", "Principal shrine", "Santuário principal") to item.primarySanctuary.get(language)
        ),
        historyLabel = language.tr("Historia", "History", "História"),
        history = item.originHistory.get(language),
        meaningLabel = language.tr("Sentido teológico", "Theological meaning", "Sentido teológico"),
        meaning = item.theologicalMeaning.get(language),
        promises = item.promises.get(language),
        miraclesLabel = language.tr("Milagros", "Miracles", "Milagres"),
        miracles = item.recordedMiracles.get(language),
        prayerTitle = language.tr("Oración devocional", "Devotional prayer", "Oração devocional"),
        prayer = item.officialPrayer.get(language),
        extras = item.extras(language),
        credit = credit
    )
}

/** «Imagen: autor · licencia · fuente», with the author left out when unknown. */
internal fun imageCreditLine(c: DevotionImageCredit, language: AppLanguage): String {
    if (c.referential) {
        val prefix = language.tr("Imagen referencial: ", "Reference image: ", "Imagem de referência: ")
        return prefix + c.license.removePrefix("Derechos: ").trim()
    }
    if (c.userSupplied) return language.tr("Foto aportada por el usuario", "Photo supplied by the user", "Foto enviada pelo usuário")
    val license = if (c.license.equals("Public domain", ignoreCase = true))
        language.tr("Dominio público", "Public domain", "Domínio público") else c.license
    val parts = listOf(c.author, license, c.source).map { it.trim() }.filter { it.isNotEmpty() }
    return language.tr("Imagen: ", "Image: ", "Imagem: ") + parts.joinToString(" · ")
}

/** Optional editorial material for a devotion; blank pieces are not shown. */
private data class DevotionExtras(
    val recognition: String = "",
    val practice: String = "",
    val promiseSource: String = "",
    val prayerSource: String = "",
    val sources: List<String> = emptyList()
)

private fun promiseCredit(attribution: LocalizedText?, source: String?, language: AppLanguage) =
    listOfNotNull(attribution?.get(language)?.trim(), source?.trim()).filter { it.isNotEmpty() }.joinToString(" — ")

private fun MarianApparition.extras(language: AppLanguage) = DevotionExtras(
    recognition?.get(language).orEmpty(), practice?.get(language).orEmpty(),
    promiseCredit(promiseAttribution, promiseSource, language), prayerSource.orEmpty(), sources
)

private fun ChristManifestation.extras(language: AppLanguage) = DevotionExtras(
    recognition?.get(language).orEmpty(), practice?.get(language).orEmpty(),
    promiseCredit(promiseAttribution, promiseSource, language), prayerSource.orEmpty(), sources
)

@Composable
private fun DevotionPage(
    language: AppLanguage,
    nav: DoctrineNav,
    id: String,
    title: String,
    eyebrow: String,
    alias: String?,
    facts: List<Pair<String, String>>,
    historyLabel: String,
    history: String,
    meaningLabel: String?,
    meaning: String?,
    promises: String,
    miraclesLabel: String,
    miracles: String,
    prayerTitle: String,
    prayer: String,
    extras: DevotionExtras = DevotionExtras(),
    credit: DevotionImageCredit? = null
) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    LaunchedEffect(Unit) { nav.voice.prepare() }
    val artPath = LocalReaderArt.current
    val hideContentImageInWide = appIsTwoPane() || appIsLandscapePhone()
    ReaderPage(
        title = title,
        eyebrow = eyebrow,
        meta = alias,
        pageTag = "devotion_detail_$id"
    ) {
        if (artPath != null && !hideContentImageInWide) item(key = "content_image") {
            androidx.compose.foundation.layout.Box(
                Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter)
                    .clip(design.shapes.card).testTag("devotion_content_image_card")
            ) {
                AsyncImage(
                    model = "file:///android_asset/$artPath",
                    contentDescription = title,
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    alignment = androidx.compose.ui.Alignment.TopCenter,
                    modifier = Modifier.fillMaxWidth().aspectRatio(4f / 5f)
                )
            }
            if (credit != null) {
                Spacer(Modifier.height(6.dp))
                val uriHandler = LocalUriHandler.current
                val url = credit.safeUrl
                Text(imageCreditLine(credit, language), style = styles.footnote, color = p.textSecondary,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter)
                        .then(if (url != null) Modifier.clickable(role = Role.Button) { runCatching { uriHandler.openUri(url) } } else Modifier)
                        .testTag("devotion_image_credit"))
            }
            BlockGap(20.dp)
        }
        // The devotion's story, read aloud; the prayer below keeps its own button.
        val storyText = listOfNotNull(title, history, meaning?.takeIf { it.isNotBlank() }).joinToString("\n\n")
        item(key = "listen") {
            ReaderActionRow(language, nav.voice, storyText, null, "devotion_listen_button", null, title = title)
            BlockGap(20.dp)
        }
        item(key = "facts") {
            FactsGroup(facts)
            BlockGap(28.dp)
        }
        if (id in setOf("sacred_heart_jesus", "fatima") && nav.openFirstFridays != null) item(key = "first_fridays") {
            AppListGroup {
                AppListRow(
                    title = firstFridaysTitle(language),
                    subtitle = language.tr("Seguimiento mensual", "Monthly tracking", "Acompanhamento mensal"),
                    leadingIcon = com.example.ui.design.AppIcons.pair(com.example.ui.design.AppIconSlot.PILGRIMAGE).first,
                    onClick = nav.openFirstFridays,
                    modifier = Modifier.testTag("devotion_first_fridays")
                )
            }
            BlockGap(24.dp)
        }
        item(key = "history") {
            SectionHeader(historyLabel, topGap = 0.dp)
            ReadingParagraphs(history)
            if (meaningLabel != null && !meaning.isNullOrBlank()) {
                SectionHeader(meaningLabel, topGap = 28.dp)
                ReadingParagraphs(meaning)
            }
            BlockGap(28.dp)
        }
        if (extras.practice.isNotBlank()) item(key = "practice") {
            NoteCard(
                language.tr("Cómo se vive", "How it is lived", "Como se vive"),
                extras.practice, Modifier.testTag("devotion_practice")
            )
            BlockGap(28.dp)
        }
        if (prayer.isNotBlank()) item(key = "prayer") {
            GlassCard {
                Text(prayerTitle, style = styles.headline, color = p.textPrimary, modifier = Modifier.semantics { heading() })
                Spacer(Modifier.height(12.dp))
                Text(
                    prayer,
                    style = styles.reading.copy(fontStyle = FontStyle.Italic),
                    color = p.textPrimary
                )
                if (extras.prayerSource.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        extras.prayerSource, style = styles.footnote, color = p.textSecondary,
                        modifier = Modifier.testTag("devotion_prayer_source")
                    )
                }
                Spacer(Modifier.height(16.dp))
                val playing = nav.voice.isReading(prayer)
                AppSecondaryCapsule(
                    label = if (playing) language.tr("Detener", "Stop", "Parar") else language.tr("Escuchar", "Listen", "Ouvir"),
                    icon = if (playing) Icons.Outlined.Stop else Icons.Outlined.VolumeUp,
                    onClick = { if (playing) nav.voice.stop() else nav.voice.speak(prayer, title = prayerTitle) },
                    tag = "devotion_prayer_listen"
                )
            }
        }
        // Promises, miracles and Church recognition are footnotes: they follow the prayer.
        if (promises.isNotBlank()) item(key = "promises") {
            BlockGap(28.dp)
            GlassCard {
                Text(
                    language.tr("Promesas", "Promises", "Promessas"), style = styles.headline,
                    color = p.textPrimary, modifier = Modifier.semantics { heading() }
                )
                Spacer(Modifier.height(8.dp))
                Text(promises, style = styles.reading.copy(fontStyle = FontStyle.Italic), color = p.textPrimary)
                if (extras.promiseSource.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        extras.promiseSource, style = styles.footnote, color = p.textSecondary,
                        modifier = Modifier.testTag("devotion_promise_source")
                    )
                }
            }
        }
        if (miracles.isNotBlank()) item(key = "miracles") {
            BlockGap(28.dp)
            NoteCard(miraclesLabel, miracles)
        }
        if (extras.recognition.isNotBlank()) item(key = "recognition") {
            BlockGap(28.dp)
            NoteCard(
                language.tr("Reconocimiento eclesial", "Church recognition", "Reconhecimento eclesial"),
                extras.recognition, Modifier.testTag("devotion_recognition")
            )
        }
        if (extras.sources.isNotEmpty()) item(key = "sources") {
            BlockGap(28.dp)
            NoteCard(
                language.tr("Fuentes", "Sources", "Fontes"),
                extras.sources.joinToString("\n") { "• $it" }, Modifier.testTag("devotion_sources")
            )
        }
    }
}
