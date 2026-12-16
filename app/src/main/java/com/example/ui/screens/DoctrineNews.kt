package com.example.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Church
import androidx.compose.material.icons.outlined.Directions
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.models.AppLanguage
import com.example.data.models.NearbyParish
import com.example.data.news.NewsResult
import com.example.data.news.VaticanNewsItem
import com.example.data.repository.CatholicDataRepository
import com.example.data.repository.ParishScheduleText
import com.example.ui.components.MenuPickerRow
import com.example.ui.components.TextFormat
import com.example.ui.design.AppEmptyState
import com.example.R
import com.example.ui.design.AppFilterChips
import com.example.ui.design.AppGlassSurface
import com.example.ui.design.AppImageCard
import com.example.ui.design.AppInlineTitle
import com.example.ui.design.AppListGroup
import com.example.ui.design.AppSearchBar
import com.example.ui.design.AppSecondaryCapsule
import com.example.ui.design.AppSegmentedTabs
import com.example.ui.design.AppSeasonDot
import com.example.ui.design.groupedItem
import com.example.ui.design.lumenGlass
import com.example.ui.design.lumenPress
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

// -----------------------------------------------------------------------------
// Churches & News: the Vatican feed with photos, and the parish directory.
// -----------------------------------------------------------------------------

/** Sentinel for "do not narrow at this level". */
private const val ANY_PLACE = "__any__"

private enum class NewsIssue { Offline, Unavailable, Empty }

private data class NewsFeed(
    val items: List<VaticanNewsItem>,
    val issue: NewsIssue? = null,
    val refreshing: Boolean = false
)

/** Keep the last non-empty feed for each language across app restarts. */
private class SavedNews(context: android.content.Context) {
    private val preferences = context.getSharedPreferences("vatican_news_cache", android.content.Context.MODE_PRIVATE)

    fun read(language: AppLanguage): List<VaticanNewsItem> = runCatching {
        val array = JSONArray(preferences.getString(language.name, "[]") ?: "[]")
        List(array.length()) { index ->
            val article = array.getJSONObject(index)
            VaticanNewsItem(
                title = article.getString("title"),
                summary = article.getString("summary"),
                link = article.getString("link"),
                publishedAt = article.getString("publishedAt"),
                imageUrl = article.optString("imageUrl").ifBlank { null }
            )
        }
    }.getOrDefault(emptyList())

    fun write(language: AppLanguage, articles: List<VaticanNewsItem>) {
        val array = JSONArray()
        articles.forEach { article ->
            array.put(JSONObject()
                .put("title", article.title)
                .put("summary", article.summary)
                .put("link", article.link)
                .put("publishedAt", article.publishedAt)
                .put("imageUrl", article.imageUrl))
        }
        preferences.edit().putString(language.name, array.toString()).apply()
    }
}

@Composable
internal fun ChurchesNewsRoot(
    language: AppLanguage,
    spec: RootSpec,
    newsLoader: suspend (AppLanguage) -> NewsResult
) {
    val state = rememberLazyListState()
    val context = LocalContext.current
    var retry by rememberSaveable { mutableStateOf(0) }

    val savedNews = remember(context) { SavedNews(context.applicationContext) }
    val news by key(language) {
        produceState<NewsFeed?>(initialValue = null, savedNews, retry) {
            val cached = value?.items?.takeIf { it.isNotEmpty() }
                ?: withContext(Dispatchers.IO) { savedNews.read(language) }
            value = if (cached.isNotEmpty()) NewsFeed(cached, refreshing = true) else null
            value = when (val result = newsLoader(language)) {
                is NewsResult.Success -> if (result.items.isEmpty()) NewsFeed(cached, NewsIssue.Empty) else {
                    withContext(Dispatchers.IO) { savedNews.write(language, result.items) }
                    NewsFeed(result.items)
                }
                is NewsResult.Failure -> NewsFeed(
                    cached, if (result.connectionUnavailable) NewsIssue.Offline else NewsIssue.Unavailable
                )
            }
        }
    }

    val loaded = news?.takeIf { it.items.isNotEmpty() }
    if (com.example.ui.design.appIsLandscapePhone() && loaded != null) {
        // Landscape phone: the featured story on the left and the rest of the news on the right, each scrolling on its
        // own. Across the whole width the 16:9 featured card came out taller than the screen.
        Row(Modifier.fillMaxSize().testTag("news_landscape")) {
            Column(
                Modifier.weight(0.46f).fillMaxHeight().verticalScroll(rememberScrollState())
                    .padding(bottom = LocalBottomPad.current)
            ) {
                RootHeader(spec)
                Spacer(Modifier.height(16.dp))
                NewsFeature(loaded.items.first(), language) { context.openUri(loaded.items.first().link) }
            }
            LazyColumn(
                state = state,
                modifier = Modifier.weight(0.54f).fillMaxHeight(),
                contentPadding = PaddingValues(top = 16.dp, bottom = LocalBottomPad.current)
            ) {
                newsItems(loaded, language, onRetry = { retry++ },
                    onOpenSite = { context.openUri("https://www.vaticannews.va") }, showFeatured = false) { link ->
                    context.openUri(link)
                }
            }
        }
        return
    }

    LazyColumn(
        state = state,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = LocalBottomPad.current)
    ) {
        item(key = "hero", contentType = "hero") { RootHeader(spec) }
        item(key = "news_top") { Spacer(Modifier.height(16.dp)) }
        newsItems(news, language, onRetry = { retry++ }, onOpenSite = { context.openUri("https://www.vaticannews.va") }) { link ->
            context.openUri(link)
        }
    }
}

// -------------------------------------------------------------------- news

private fun androidx.compose.foundation.lazy.LazyListScope.newsItems(
    feed: NewsFeed?,
    language: AppLanguage,
    onRetry: () -> Unit,
    onOpenSite: () -> Unit,
    showFeatured: Boolean = true,
    onOpenLink: (String) -> Unit
) {
    when {
        feed == null -> {
            item(key = "news_loading") {
                Column(Modifier.testTag("news_loading")) {
                    SkeletonBlock(220.dp)
                    Spacer(Modifier.height(16.dp))
                    SkeletonBlock(88.dp)
                    Spacer(Modifier.height(8.dp))
                    SkeletonBlock(88.dp)
                    Spacer(Modifier.height(16.dp))
                    FootnoteText(
                        language.tr(
                            "Cargando noticias del Vaticano…",
                            "Loading news from the Vatican…",
                            "A carregar notícias do Vaticano…"
                        )
                    )
                }
            }
        }

        feed.items.isEmpty() -> item(key = "news_failed") {
            val empty = feed.issue == NewsIssue.Empty
            Column(Modifier.fillMaxWidth().testTag("news_failed"), horizontalAlignment = Alignment.CenterHorizontally) {
                AppEmptyState(
                    title = if (empty) language.tr("Aún no hay noticias", "No news yet", "Ainda não há notícias")
                        else language.tr("Noticias no disponibles", "News unavailable", "Notícias indisponíveis"),
                    body = when (feed.issue) {
                        NewsIssue.Offline -> language.tr(
                            "Comprueba tu conexión y vuelve a intentarlo.",
                            "Check your connection and try again.",
                            "Verifique sua conexão e tente novamente."
                        )
                        NewsIssue.Empty -> language.tr(
                            "Vatican News no ha enviado artículos por ahora.",
                            "Vatican News hasn't sent any articles yet.",
                            "O Vatican News ainda não enviou artigos."
                        )
                        else -> language.tr(
                            "Vuelve a intentarlo en unos momentos.",
                            "Try again in a moment.",
                            "Tente novamente em alguns instantes."
                        )
                    },
                    icon = Icons.Outlined.Newspaper,
                    illustration = if (empty) R.drawable.ill_empty_book else R.drawable.ill_error_offline
                )
                AppSecondaryCapsule(
                    label = language.tr("Reintentar", "Try again", "Tentar de novo"),
                    icon = Icons.Outlined.Refresh,
                    onClick = onRetry,
                    tag = "news_retry"
                )
                Spacer(Modifier.height(10.dp))
                AppSecondaryCapsule(
                    label = language.tr("Abrir Vatican News", "Open Vatican News", "Abrir o Vatican News"),
                    icon = Icons.Outlined.OpenInNew,
                    onClick = onOpenSite,
                    tag = "news_open_site"
                )
            }
        }

        else -> {
            val items = feed.items
            if (feed.issue != null || feed.refreshing) {
                item(key = "news_saved") {
                    val caption = when {
                        feed.refreshing -> language.tr("Actualizando noticias…", "Refreshing news…", "Atualizando notícias…")
                        feed.issue == NewsIssue.Offline -> language.tr(
                            "Sin conexión · mostrando lo guardado",
                            "Offline · showing saved news",
                            "Sem conexão · mostrando o que foi guardado"
                        )
                        else -> language.tr(
                            "Mostrando las noticias guardadas",
                            "Showing saved news",
                            "Mostrando as notícias guardadas"
                        )
                    }
                    val design = LocalAppDesign.current
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter).padding(bottom = 12.dp)
                            .heightIn(min = 50.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(caption, Modifier.weight(1f).testTag("news_saved"),
                            style = LocalAppTextStyles.current.footnote, color = design.palette.textSecondary)
                        if (!feed.refreshing) {
                            AppSecondaryCapsule(
                                label = language.tr("Reintentar", "Try again", "Tentar de novo"),
                                onClick = onRetry,
                                tag = "news_retry"
                            )
                        }
                    }
                }
            }
            if (items.isNotEmpty()) {
                if (showFeatured) item(key = "news_featured") {
                    NewsFeature(items.first(), language) { onOpenLink(items.first().link) }
                    Spacer(Modifier.height(20.dp))
                }
                val rest = items.drop(1)
                itemsIndexed(rest, key = { _, a -> "n_" + a.link }, contentType = { _, _ -> "news" }) { i, article ->
                    NewsRow(article, language, groupPosition(i, rest.size)) { onOpenLink(article.link) }
                }
            }
        }
    }
}

@Composable
private fun SkeletonBlock(height: androidx.compose.ui.unit.Dp) {
    val design = LocalAppDesign.current
    val shape = design.shapes.card
    Box(
        Modifier
            .padding(horizontal = design.spacing.gutter)
            .fillMaxWidth()
            .height(height)
            .alpha(0.55f)
            .lumenGlass(shape, lifted = false)
    )
}

private fun metaLine(article: VaticanNewsItem, language: AppLanguage): String {
    val date = newsDate(article.publishedAt, language)
    return if (date.isNotEmpty()) "Vatican News · $date" else "Vatican News"
}

@Composable
private fun NewsFeature(article: VaticanNewsItem, language: AppLanguage, onClick: () -> Unit) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    val meta = metaLine(article, language)
    if (article.imageUrl != null) {
        AppImageCard(
            title = article.title,
            onClick = onClick,
            modifier = Modifier
                .padding(horizontal = design.spacing.gutter)
                .fillMaxWidth()
                .semantics { contentDescription = article.title }
                .testTag("news_featured"),
            imageUrl = article.imageUrl,
            meta = meta,
            aspectRatio = 16f / 9f
        )
    } else {
        GlassCard(
            onClick = onClick,
            modifier = Modifier.semantics { contentDescription = article.title }.testTag("news_featured")
        ) {
            Text(meta, style = styles.eyebrow, color = p.textSecondary)
            Spacer(Modifier.height(8.dp))
            Text(article.title, style = styles.title2, color = p.textPrimary, modifier = Modifier.semantics { heading() })
            if (article.summary.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    article.summary,
                    style = styles.callout,
                    color = p.textSecondary,
                    maxLines = com.example.ui.design.appMaxLines(3),
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun NewsRow(
    article: VaticanNewsItem,
    language: AppLanguage,
    position: com.example.ui.design.GroupPosition,
    onClick: () -> Unit
) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    val thumb = RoundedCornerShape(16.dp)
    Column(
        Modifier
            .groupedItem(position)
            .semantics { contentDescription = article.title }
    ) {
        val large = com.example.ui.design.appLargeText()
        val picture: @Composable (Modifier) -> Unit = { m ->
            Box(m.clip(thumb).background(p.glassStrong)) {
                AsyncImage(
                    model = article.imageUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                if (design.isDark) Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.06f)))
            }
        }
        val headline: @Composable (Modifier) -> Unit = { m ->
            Column(m) {
                Text(
                    article.title,
                    style = styles.headline,
                    color = p.textPrimary,
                    maxLines = com.example.ui.design.appMaxLines(3),
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.semantics { heading() }
                )
                Spacer(Modifier.height(4.dp))
                Text(metaLine(article, language), style = styles.footnote, color = p.textSecondary, maxLines = com.example.ui.design.appMaxLines(1))
            }
        }
        if (large) {
            // Large text: the headline takes the whole row width and the picture becomes a strip beneath it,
            // so a long word of a headline is not broken in a narrow column beside a thumbnail.
            Column(
                Modifier.fillMaxWidth().lumenPress(onClick, 0.99f).heightIn(min = 88.dp).padding(horizontal = 18.dp, vertical = 12.dp)
            ) {
                headline(Modifier.fillMaxWidth())
                if (article.imageUrl != null) {
                    Spacer(Modifier.height(10.dp))
                    picture(Modifier.fillMaxWidth().height(96.dp))
                }
            }
        } else Row(
            Modifier
                .fillMaxWidth()
                .lumenPress(onClick, 0.99f)
                .heightIn(min = 88.dp)
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            headline(Modifier.weight(1f))
            if (article.imageUrl != null) {
                Spacer(Modifier.width(14.dp))
                picture(Modifier.size(72.dp))
            }
        }
        if (position == com.example.ui.design.GroupPosition.First || position == com.example.ui.design.GroupPosition.Middle) {
            Box(Modifier.fillMaxWidth().padding(start = 18.dp).height(0.5.dp).background(p.separator))
        }
    }
}

// ------------------------------------------------------------ parish detail

@Composable
internal fun ParishDetail(
    id: String,
    repository: CatholicDataRepository,
    language: AppLanguage
) {
    val parish: NearbyParish = repository.nearbyParishes.firstOrNull { it.id == id } ?: return
    val context = LocalContext.current
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    AppInlineTitle(parish.name)
    val is24Hour = com.example.ui.components.rememberClock24Hour()
    fun hours(text: String) = TextFormat.times(text, language, is24Hour)

    ReaderPage(
        title = parish.name,
        eyebrow = "${parish.city} · ${ParishScheduleText.country(parish.country, language)}",
        pageTag = "parish_detail_${parish.id}"
    ) {
        if (parish.isPerpetualAdoration) item(key = "adoration") {
            Row(
                Modifier
                    .padding(horizontal = design.spacing.gutter)
                    .lumenGlass(RoundedCornerShape(percent = 50), lifted = false)
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppSeasonDot(p.accent, size = 8.dp)
                Spacer(Modifier.width(8.dp))
                Text(
                    language.tr("Adoración perpetua", "Perpetual adoration", "Adoração perpétua"),
                    style = styles.footnote.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Medium),
                    color = p.textPrimary
                )
            }
            Spacer(Modifier.height(16.dp))
        }
        item(key = "schedule") {
            FactsGroup(
                listOf(
                    language.tr("Misas del domingo", "Sunday Mass", "Missas de domingo") to
                        hours(ParishScheduleText.masses(parish.sundayMasses, language)),
                    language.tr("Misas entre semana", "Weekday Mass", "Missas durante a semana") to
                        if (parish.weekdayMasses.isNotBlank()) hours(ParishScheduleText.masses(parish.weekdayMasses, language)) else "",
                    language.tr("Confesiones", "Confessions", "Confissões") to
                        hours(ParishScheduleText.note(parish.confessionTimes, language)),
                    language.tr("Adoración", "Adoration", "Adoração") to
                        hours(ParishScheduleText.note(parish.adorationTimes, language)),
                    language.tr("Diócesis", "Diocese", "Diocese") to parish.diocese
                )
            )
            BlockGap(24.dp)
        }
        item(key = "actions") {
            AppListGroup {
                LeadRow(
                    title = language.tr("Cómo llegar", "Directions", "Como chegar"),
                    subtitle = parish.address.ifBlank { null },
                    leading = { Icon(Icons.Outlined.Directions, null, tint = p.textPrimary, modifier = Modifier.size(22.dp)) },
                    leadingWidth = 24.dp,
                    onClick = {
                        val target = Uri.encode("${parish.name}, ${parish.address}")
                        if (!context.openUri("geo:0,0?q=$target")) {
                            Toast.makeText(context, parish.address, Toast.LENGTH_LONG).show()
                        }
                    },
                    tag = "map_parish_${parish.id}"
                )
                if (parish.contactPhone.isNotBlank()) {
                    LeadRow(
                        title = language.tr("Llamar", "Call", "Ligar"),
                        subtitle = parish.contactPhone,
                        leading = { Icon(Icons.Outlined.Call, null, tint = p.textPrimary, modifier = Modifier.size(22.dp)) },
                        leadingWidth = 24.dp,
                        onClick = {
                            val phone = parish.contactPhone.replace(" ", "")
                            val dialled = runCatching {
                                context.startActivity(
                                    android.content.Intent(android.content.Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
                                )
                            }.isSuccess
                            if (!dialled) Toast.makeText(context, parish.contactPhone, Toast.LENGTH_SHORT).show()
                        },
                        tag = "call_parish_${parish.id}"
                    )
                }
            }
        }
    }
}
