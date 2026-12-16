package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
import com.example.ui.design.rememberAssetBitmap
import com.example.data.models.AppLanguage
import com.example.data.repository.CatholicDataRepository
import com.example.data.repository.DevotionImageCredits
import com.example.ui.design.AppBackHandler
import com.example.ui.design.AppDetailHeader
import com.example.ui.design.AppEmptyState
import com.example.ui.design.AppFullWidth
import com.example.ui.design.AppListGroup
import com.example.ui.design.AppListRow
import com.example.ui.design.AppEdgeToEdge
import com.example.ui.design.AppSearchField
import com.example.ui.design.AppSegmentedTabs
import com.example.ui.design.appSafeInsets
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles

/** One devotion as the image grid shows it. */
private data class DevotionTile(val id: String, val region: String, val title: String)

/**
 * Landscape phone (LANDSCAPE-B L1) for «María y Jesús»: a 280 dp column on the left (title, María | Jesús, search and
 * the region list) and, on the right, a 4-column grid of the devotions' pictures. Choosing a tile opens its reading
 * page in the right pane; back returns to the grid.
 */
@Composable
internal fun MaryJesusLandscape(
    repository: CatholicDataRepository,
    language: AppLanguage,
    spec: RootSpec,
    shown: String?,
    onOpen: (String) -> Unit,
    onBackToGrid: () -> Unit,
    detail: @Composable (String) -> Unit
) {
    AppFullWidth()
    AppEdgeToEdge()
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    val context = LocalContext.current
    val safeBottom = appSafeInsets().bottom
    var category by rememberSaveable(key = "devotions_category") { mutableStateOf(0) }
    var query by rememberSaveable(key = "devotions_query") { mutableStateOf("") }
    var region by rememberSaveable(key = "devotions_region") { mutableStateOf(EVERY_REGION) }
    val credits = remember(context) { DevotionImageCredits.install(context); DevotionImageCredits.default }
    val q = query.trim().lowercase()
    fun hit(vararg fields: String) = q.isEmpty() || fields.any { it.lowercase().contains(q) }

    val tiles: List<DevotionTile> = remember(category, q, language) {
        if (category == 0) repository.marianApparitions.filter {
            hit(it.title.get(language), it.country.get(language), it.location.get(language),
                it.patronageOf.get(language), it.primarySanctuary.get(language), it.recordedMiracles.get(language))
        }.map { DevotionTile(it.id, it.region, splitAlias(it.title.get(language)).title) }
        else repository.christManifestations.filter {
            hit(it.title.get(language), it.country.get(language), it.primarySanctuary.get(language),
                it.originHistory.get(language), it.recordedMiracles.get(language))
        }.map { DevotionTile(it.id, it.region, splitAlias(it.title.get(language)).title) }
    }
    val regionKeys = listOf(EVERY_REGION) + REGION_ORDER
    val visible = if (region == EVERY_REGION) tiles else tiles.filter { it.region == region }

    AppBackHandler(enabled = shown != null) { onBackToGrid() }

    val statusTop = com.example.ui.design.statusBarHeight()
    Row(Modifier.fillMaxSize().testTag("devotions_explorer_screen")) {
        Column(Modifier.width(296.dp).fillMaxHeight().verticalScroll(rememberScrollState())
            .padding(bottom = safeBottom + 16.dp)) {
            // A detail screen: title2, left edge shared with the segment, search and list below it.
            Box(Modifier.testTag("doctrine_hero_photo")) {
                AppDetailHeader(title = spec.title, eyebrow = spec.eyebrow, root = false, titleTag = "doctrine_title")
            }
            LandscapeGutter(Modifier.padding(start = 8.dp)) {
                AppSegmentedTabs(
                    options = listOf(
                        language.tr("María", "Mary", "Maria"),
                        language.tr("Jesús", "Jesus", "Jesus")
                    ),
                    selectedIndex = category,
                    onSelect = { category = it },
                    modifier = Modifier.testTag("devotions_category_picker")
                )
                Spacer(Modifier.height(10.dp))
                AppSearchField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = language.tr("Buscar", "Search", "Buscar"),
                    modifier = Modifier.fillMaxWidth().testTag("devotions_search")
                )
                Spacer(Modifier.height(10.dp))
                AppListGroup(Modifier.testTag("devotions_region_picker")) {
                    regionKeys.forEach { key ->
                        val n = if (key == EVERY_REGION) tiles.size else tiles.count { it.region == key }
                        if (key == EVERY_REGION || n > 0) AppListRow(
                            title = regionLabel(key, language),
                            trailingText = n.toString(),
                            showsNavigationAffordance = false,
                            selected = region == key,
                            onClick = { region = key; if (shown != null) onBackToGrid() },
                            modifier = Modifier.testTag("devotions_region_$key")
                        )
                    }
                }
            }
        }
        Box(Modifier.width(0.5.dp).fillMaxHeight().background(p.separator))
        Box(Modifier.weight(1f).fillMaxHeight()) {
            if (shown != null) {
                detail(shown)
            } else if (visible.isEmpty()) {
                AppEmptyState(
                    title = language.tr("Nada coincide", "Nothing matches", "Nada corresponde"),
                    body = language.tr("Prueba con otra búsqueda o quita los filtros.",
                        "Try another search or clear the filters.", "Tente outra busca ou limpe os filtros."),
                    icon = Icons.Outlined.Search,
                    modifier = Modifier.testTag("list_empty")
                )
            } else LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.fillMaxSize().testTag("devotions_image_grid"),
                contentPadding = PaddingValues(start = 12.dp, end = design.spacing.gutter, top = statusTop + 4.dp, bottom = safeBottom + 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(visible, key = { it.id }) { t ->
                    val path = credits.imagePath(t.id)
                    Column(Modifier
                        .clickable(role = Role.Button) { onOpen("devotion:${t.id}") }
                        .testTag("devotion_card_${t.id}")) {
                        Box(Modifier.fillMaxWidth().aspectRatio(1f).clip(design.shapes.card).background(p.separator)) {
                            val bitmap = rememberAssetBitmap(path, 360)
                            if (bitmap != null) Image(
                                bitmap = bitmap,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                alignment = Alignment.TopCenter,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        // Ellipsis is added by hand so no space ever precedes it.
                        var caption by remember(t.title) { mutableStateOf(t.title) }
                        Text(caption, style = styles.caption, color = p.textPrimary, maxLines = 3,
                            overflow = TextOverflow.Clip, textAlign = TextAlign.Start,
                            onTextLayout = { r ->
                                if (r.hasVisualOverflow && caption == t.title && r.lineCount >= 3) {
                                    caption = t.title.substring(0, r.getLineEnd(2, visibleEnd = true)).trimEnd(' ', ',', ';', '.', '-') + "\u2026"
                                }
                            },
                            modifier = Modifier.padding(top = 4.dp, bottom = 2.dp))
                    }
                }
            }
        }
    }
}

/**
 * Landscape phone: the shared 24 dp visual gap between two columns. Inside, the gutter is 12 dp, so a column's inner
 * edge sits 12 dp from the divider (12 + 12 = 24); [modifier] adds the outer 8 dp that keeps the outer edge at 20 dp.
 */
@Composable
internal fun LandscapeGutter(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val design = LocalAppDesign.current
    androidx.compose.runtime.CompositionLocalProvider(
        LocalAppDesign provides design.copy(spacing = design.spacing.copy(gutter = 12.dp))
    ) { Column(modifier) { content() } }
}

/**
 * Landscape phone: closes the seam between two side-by-side panes to the shared 24 dp. Each pane keeps its own 20 dp
 * gutters (40 dp between the two contents); this measures the pane 8 dp wider and lets the extra overlap the neighbour's
 * empty gutter, so the contents end up 24 dp apart while the outer edges stay put.
 */
internal fun Modifier.landscapeSeam(trailing: Boolean): Modifier = this.layout { measurable, c ->
    val extra = 8.dp.roundToPx()
    val placeable = measurable.measure(c.copy(
        minWidth = if (c.hasBoundedWidth) c.minWidth + extra else c.minWidth,
        maxWidth = if (c.hasBoundedWidth) c.maxWidth + extra else c.maxWidth))
    val w = (placeable.width - extra).coerceAtLeast(0)
    layout(w, placeable.height) { placeable.place(if (trailing) -extra else 0, 0) }
}
