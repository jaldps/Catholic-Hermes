package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Church
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.HistoryEdu
import androidx.compose.material.icons.outlined.LibraryBooks
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.data.models.AppLanguage
import com.example.data.repository.CatechismOutline
import com.example.ui.components.ImageCredits
import com.example.ui.components.ImageCreditsSheet
import com.example.ui.design.AppChevron
import com.example.ui.design.AppEdgeToEdge
import com.example.ui.design.appWindowSize
import com.example.ui.design.appIsLandscapePhone
import com.example.ui.design.AppPageLayout
import com.example.ui.design.AppPageKind
import com.example.ui.design.AppHeroHeader
import com.example.ui.design.AppIconSlot
import com.example.ui.design.AppCategoryTile
import com.example.ui.design.AppGrid
import com.example.ui.design.AppIcons
import com.example.ui.design.AppListGroup
import com.example.ui.design.AppListRow
import com.example.ui.design.AppSectionHeader
import com.example.ui.design.lumenGlass
import com.example.ui.design.lumenPress
import com.example.ui.design.rememberAssetBitmap
import com.example.ui.design.rememberFirstAsset
import com.example.ui.design.rememberHeroMeta
import com.example.ui.design.AppIconWell
import com.example.ui.design.softShadow
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles
import java.text.NumberFormat
import java.util.Locale

/** One secondary destination as the More screen lists it. */
data class MoreEntry(
    val title: String,
    val iconSlot: AppIconSlot,
    val tag: String,
    val value: String? = null,
    /** Overrides the slot's glyph, for rows that are settings, not places. */
    val icon: ImageVector? = null,
    /** Optional one-line description; known destinations carry their own. */
    val subtitle: String? = null,
    val onOpen: () -> Unit
)

/** A titled run of [MoreEntry]s. */
data class MoreSection(val title: String, val entries: List<MoreEntry>)

// Destinations by role. The screen lays itself out from these tags, so it is
// right whatever grouping the caller sends; anything it does not know keeps
// its caller's section and still renders (nothing is ever dropped).
private val StudyTags = listOf(
    "nav_catechism", "nav_study_doctrine", "nav_study_mary_jesus",
    "nav_study_history", "nav_questions", "nav_study_orders"
)
private val InnerLifeTags = listOf("nav_my_path")
private val ChurchTodayTags = listOf("nav_parishes", "nav_pilgrimage", "nav_churches_news")
private val SettingsTags = listOf("app_bar_theme_button", "font_settings_button", "settings_welcome_profile", "backup_entry", "error_report_entry", "calendar_rules_settings", "app_bar_lang_button", "preferences_recovery_settings")

/**
 * Explore — the sixth tab: everything that does not earn a place in the tab
 * bar, one tap away, with a clear order of weight:
 *
 * 1. a quiet hero (Friedrich's meadows) with the "Explorar" title;
 * 2. **Study** as six art-led cards — the reference's misty card: the
 *    painting on the trailing side dissolving into glass, the title and a
 *    one-line promise of what is inside on the leading side, in ink;
 * 3. **Inner life** and **The Church today** as quiet grouped lists with
 *    outline glyphs and a footnote of what each holds;
 * 4. **Settings** (appearance, font, language, image credits) with their
 *    current values, and the version.
 *
 * Every entry keeps its testTag on its clickable node, including destinations
 * that are not part of Descubre; the scroll container keeps `more_screen`.
 */
@Composable
fun MoreScreen(
    currentLanguage: AppLanguage,
    sections: List<MoreSection>,
    onOpenBeginner: () -> Unit = {},
    onOpenLicenses: (() -> Unit)? = null,
    showBeginner: Boolean = false
) {
    val insets = AppEdgeToEdge()
    val context = LocalContext.current
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    fun pick(es: String, en: String, pt: String) = when (currentLanguage) {
        AppLanguage.ES -> es
        AppLanguage.EN -> en
        AppLanguage.PT -> pt
    }

    val all = sections.flatMap { it.entries }
    val byTag = all.associateBy { it.tag }
    val search = byTag["nav_search"]
    val known = (StudyTags + InnerLifeTags + ChurchTodayTags + SettingsTags + "nav_search").toSet()
    val study = StudyTags.mapNotNull { byTag[it] }
    val innerLife = InnerLifeTags.mapNotNull { byTag[it] }
    val churchToday = ChurchTodayTags.mapNotNull { byTag[it] }.map { e ->
        when (e.tag) {
            "nav_parishes" -> e.copy(icon = Icons.Outlined.Place)
            "nav_pilgrimage" -> e.copy(icon = Icons.Outlined.Event)
            else -> e
        }
    }
    val settings = SettingsTags.mapNotNull { byTag[it] }
    val leftovers = sections
        .map { s -> s.copy(entries = s.entries.filter { it.tag !in known }) }
        .filter { it.entries.isNotEmpty() }

    var showCredits by remember { mutableStateOf(false) }
    val creditCount = remember { ImageCredits.count(context) }
    val beginnerEntry = MoreEntry(
        title = pick("Primeros pasos", "First steps", "Primeiros passos"),
        subtitle = pick("Una guía corta, a tu ritmo", "A short guide, at your pace", "Um guia curto, no seu ritmo"),
        iconSlot = AppIconSlot.MORE,
        tag = "nav_beginner",
        icon = AppIcons.pair(AppIconSlot.ROSARY).first,
        onOpen = onOpenBeginner
    )
    val information = listOfNotNull(
        MoreEntry(
            title = pick("Créditos de las imágenes", "Image credits", "Créditos das imagens"),
            iconSlot = AppIconSlot.MORE,
            tag = "image_credits_button",
            value = creditCount.takeIf { it > 0 }?.toString(),
            icon = Icons.Outlined.Collections,
            onOpen = { showCredits = true }
        ),
        onOpenLicenses?.let { open ->
            MoreEntry(
                title = pick("Licencias", "Licenses", "Licenças"),
                iconSlot = AppIconSlot.MORE,
                tag = "settings_licenses",
                icon = Icons.Outlined.Description,
                onOpen = open
            )
        }
    )
    val heroAsset = rememberFirstAsset("heroes/lumen/explore.jpg", "heroes/sunrise_mountains.jpg")

    // Appearance value when the caller sends none: the mode in force.
    val modeFallback = if (design.isDark) pick("Oscuro", "Dark", "Escuro") else pick("Claro", "Light", "Claro")

    if (appIsLandscapePhone()) {
        val groups = listOf(
            pick("Estudio", "Study", "Estudo") to study,
            pick("Vida interior", "Inner life", "Vida interior") to innerLife,
            pick("Misa y comunidad", "Mass & community", "Missa e comunidade") to churchToday,
            pick("Ajustes", "Settings", "Ajustes") to (settings + information)
        ).filter { it.second.isNotEmpty() }.map { it.first to it.second } + leftovers.map { it.title to it.entries }
        val twoColumns = appWindowSize().width >= 891.dp
        AppPageLayout(
            kind = AppPageKind.Hub,
            header = {
                AppHeroHeader(heroAsset, pick("Explorar", "Explore", "Explorar"), height = 120.dp,
                    titleTag = "more_title", modifier = Modifier.testTag("more_hero_photo"))
            },
            supporting = {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (search != null) Box(Modifier.weight(1f).testTag("more_search_landscape")) {
                        EntryGroup(listOf(search), currentLanguage, modeFallback)
                    }
                    if (showBeginner) Box(Modifier.weight(1f).testTag("explore_start_here")) {
                        EntryGroup(listOf(beginnerEntry), currentLanguage, modeFallback)
                    }
                }
            },
            content = {
                LazyVerticalGrid(
                    columns = if (twoColumns) GridCells.Fixed(2) else GridCells.Fixed(1),
                    modifier = Modifier.fillMaxSize().testTag("more_sections_grid"),
                    contentPadding = PaddingValues(horizontal = design.spacing.gutter, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    groups.forEachIndexed { i, (title, entries) ->
                        item(key = "group_$i") {
                            Column {
                                AppSectionHeader(title)
                                EntryGroup(entries, currentLanguage, modeFallback)
                            }
                        }
                    }
                }
            }
        )
        if (showCredits) {
            ImageCreditsSheet(currentLanguage = currentLanguage, onDismiss = { showCredits = false })
        }
        return
    }

    LazyColumn(
        Modifier
            .fillMaxSize()
            .testTag("more_screen"),
        contentPadding = PaddingValues(bottom = insets.calculateBottomPadding() + 24.dp)
    ) {
        item(key = "more_hero") {
            AppHeroHeader(
                assetPath = heroAsset,
                title = pick("Explorar", "Explore", "Explorar"),
                height = 232.dp,
                titleTag = "more_title",
                modifier = Modifier.testTag("more_hero_photo")
            )
        }

        var sectionIndex = 0
        fun header(key: String, title: String) {
            val index = sectionIndex++
            item(key = "more_header_$key") {
                if (index > 0) Spacer(Modifier.height(design.spacing.sectionGap - 8.dp))
                AppSectionHeader(title = title, modifier = Modifier.testTag("more_section_$index"))
            }
        }

        if (search != null) item(key = "more_search") {
            Column {
                Spacer(Modifier.height(design.spacing.cardGap))
                EntryGroup(listOf(search), currentLanguage, modeFallback)
                Spacer(Modifier.height(design.spacing.cardGap))
            }
        }

        if (showBeginner) item(key = "more_beginner") {
            Box(Modifier.padding(horizontal = design.spacing.gutter).testTag("explore_start_here")) {
                AppListGroup {
                    AppListRow(
                        title = beginnerEntry.title,
                        subtitle = beginnerEntry.subtitle.orEmpty(),
                        leadingIcon = beginnerEntry.icon,
                        onClick = onOpenBeginner,
                        modifier = Modifier.testTag("nav_beginner")
                    )
                }
            }
            Spacer(Modifier.height(design.spacing.cardGap))
        }
        header("discover", pick("Descubre", "Discover", "Descubra"))
        item(key = "more_discover_grid") {
            val discover = study.take(6)
            AppGrid(discover, columns = 2, spacing = 12.dp) { entry, m ->
                val info = studyCardInfo(entry.tag, currentLanguage)
                val icon = when (entry.tag) {
                    "nav_catechism" -> Icons.Outlined.MenuBook
                    "nav_study_doctrine" -> Icons.Outlined.LibraryBooks
                    "nav_study_mary_jesus" -> Icons.Outlined.FavoriteBorder
                    "nav_study_history" -> Icons.Outlined.HistoryEdu
                    "nav_questions" -> Icons.Outlined.Quiz
                    "nav_study_orders" -> Icons.Outlined.Groups
                    else -> AppIcons.pair(entry.iconSlot).first
                }
                AppCategoryTile(
                    label = info?.title ?: entry.title,
                    icon = entry.icon ?: icon,
                    onClick = entry.onOpen,
                    modifier = m,
                    tag = entry.tag
                )
            }
        }
        if (churchToday.isNotEmpty()) {
            header("church_near", pick("Iglesia cerca de ti", "Church near you", "Igreja perto de você"))
            item(key = "more_church_near") { EntryGroup(churchToday, currentLanguage, modeFallback) }
        }
        header("settings_first", pick("Ajustes", "Settings", "Ajustes"))
        item(key = "more_settings_first") { EntryGroup(settings, currentLanguage, modeFallback) }
        val readMoreTags = setOf("nav_plans", "nav_scripture_study")
        val readMore = leftovers.flatMap { it.entries }.filter { it.tag in readMoreTags }.map { e ->
            when (e.tag) {
                "nav_plans" -> e.copy(icon = Icons.Outlined.CalendarMonth)
                "nav_scripture_study" -> e.copy(icon = Icons.Outlined.LibraryBooks)
                else -> e
            }
        }
        if (readMore.isNotEmpty()) {
            header("read_more", pick("Leer más", "Read more", "Ler mais"))
            item(key = "more_read_more") { EntryGroup(readMore, currentLanguage, modeFallback) }
        }
        header("settings", pick("Ajustes", "Settings", "Ajustes"))
        item(key = "more_settings") {
            EntryGroup(information, currentLanguage, modeFallback)
        }
        item(key = "more_footer") {
            Text(
                text = "Catholic1 · ${pick("Versión", "Version", "Versão")} ${BuildConfig.VERSION_NAME}",
                style = styles.footnote,
                color = p.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = design.spacing.gutter, vertical = 20.dp)
                    .testTag("more_version")
            )
        }
    }

    if (showCredits) {
        ImageCreditsSheet(currentLanguage = currentLanguage, onDismiss = { showCredits = false })
    }
}

// ---------------------------------------------------------------- study cards

private data class StudyCardInfo(val art: String, val title: String, val meta: String)

private fun studyCardInfo(tag: String, language: AppLanguage): StudyCardInfo? {
    fun pick(es: String, en: String, pt: String) = when (language) {
        AppLanguage.ES -> es
        AppLanguage.EN -> en
        AppLanguage.PT -> pt
    }
    return when (tag) {
        "nav_catechism" -> {
            val n = CatechismOutline.totalParagraphs
            // Spanish and Portuguese leave four-digit numbers unseparated.
            val count = if (language == AppLanguage.EN) NumberFormat.getIntegerInstance(Locale.US).format(n) else n.toString()
            StudyCardInfo(
                "heroes/lumen/catechism.jpg",
                pick("Catecismo", "Catechism", "Catecismo"),
                pick("El texto completo: $count puntos", "The full text: $count paragraphs", "O texto completo: $count parágrafos")
            )
        }
        "nav_study_doctrine" -> StudyCardInfo(
            "heroes/lumen/doctrine.jpg",
            pick("Doctrina", "Doctrine", "Doutrina"),
            pick("Mandamientos, virtudes y la Didaché", "Commandments, virtues and the Didache", "Mandamentos, virtudes e a Didaché")
        )
        "nav_study_mary_jesus" -> StudyCardInfo(
            "heroes/lumen/mary_jesus.jpg",
            pick("María y Jesús", "Mary & Jesus", "Maria e Jesus"),
            pick("Devociones a Nuestra Señora y a Cristo", "Devotions to Our Lady and to Christ", "Devoções a Nossa Senhora e a Cristo")
        )
        "nav_study_history" -> StudyCardInfo(
            "heroes/lumen/history.jpg",
            pick("Historia", "History", "História"),
            pick("Concilios, papas y los grandes cismas", "Councils, popes and the great schisms", "Concílios, papas e os grandes cismas")
        )
        "nav_questions" -> StudyCardInfo(
            "heroes/lumen/questions.jpg",
            pick("101 preguntas", "101 Questions", "101 perguntas"),
            pick("Sobre la fe católica, con sus fuentes", "On the Catholic faith, with sources", "Sobre a fé católica, com as fontes")
        )
        "nav_study_orders" -> StudyCardInfo(
            "heroes/lumen/orders.jpg",
            pick("Órdenes y oficios", "Orders & Offices", "Ordens e ofícios"),
            pick("Órdenes religiosas y oficios de la Iglesia", "Religious orders and Church offices", "Ordens religiosas e ofícios da Igreja")
        )
        else -> null
    }
}

/**
 * The reference's misty art card: the painting fills the trailing ~70%,
 * dissolving into opaque glass on the leading side where the title and its
 * promise sit in ink — legible on any painting, in light and dark.
 */
@Composable
private fun StudyCard(
    title: String,
    meta: String?,
    spokenTitle: String,
    assetPath: String?,
    onClick: () -> Unit,
    tag: String
) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    val shape = if (design.isSanctuary) design.shapes.card else RoundedCornerShape(24.dp)
    val bitmap = rememberAssetBitmap(assetPath, 900)
    val focus = rememberHeroMeta(assetPath)
    // Opaque glass (the translucent glass composited over the canvas), so the
    // text never depends on what the painting does underneath.
    val mist = p.groupedSurface

    Box(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 118.dp)
            .lumenPress(onClick, 0.97f)
            .softShadow(shape, p.shadow, blur = if (design.isDark) 20.dp else 26.dp, offsetY = if (design.isDark) 4.dp else 8.dp)
            .clip(shape)
            .background(mist)
            .semantics { contentDescription = listOfNotNull(spokenTitle, meta).joinToString(". ") }
            .testTag(tag)
    ) {
        if (com.example.ui.design.appLargeText()) {
            // Large text: the words take the whole card width and the painting becomes a strip beneath them,
            // instead of a 58 % column that would break a title like «Catecismo» letter by letter.
            Column(Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(horizontal = design.spacing.cardPadding, vertical = 18.dp)) {
                    Text(title, style = styles.title2, color = p.textPrimary)
                    if (meta != null) {
                        Spacer(Modifier.height(4.dp))
                        Text(meta, style = styles.subhead, color = p.textSecondary)
                    }
                }
                if (bitmap != null) {
                    Box(Modifier.fillMaxWidth().height(72.dp)) {
                        Image(
                            bitmap = bitmap,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            alignment = focus.alignment,
                            colorFilter = ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.86f) }),
                            modifier = Modifier.matchParentSize()
                        )
                        Box(Modifier.matchParentSize().background(Brush.verticalGradient(0f to mist, 0.5f to mist.copy(alpha = 0.3f), 1f to Color.Transparent)))
                        if (design.isDark) Box(Modifier.matchParentSize().background(Color.Black.copy(alpha = 0.16f)))
                    }
                }
            }
        } else {
            Box(Modifier.matchParentSize()) {
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        alignment = focus.alignment,
                        colorFilter = ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.86f) }),
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(0.70f)
                            .align(Alignment.CenterEnd)
                    )
                    // Night: settle the painting so it never glows on the dark canvas.
                    if (design.isDark) {
                        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.16f)))
                    } else {
                        Box(Modifier.fillMaxSize().background(p.canvasTop.copy(alpha = 0.08f)))
                    }
                }
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.horizontalGradient(
                            0f to mist,
                            0.42f to mist,
                            0.56f to mist.copy(alpha = 0.82f),
                            0.70f to mist.copy(alpha = 0.32f),
                            0.86f to mist.copy(alpha = 0f)
                        )
                    )
                )
            }
            Column(
                Modifier
                    .fillMaxWidth(0.58f)
                    .align(Alignment.CenterStart)
                    .padding(start = design.spacing.cardPadding, end = 4.dp, top = 18.dp, bottom = 18.dp)
            ) {
                Text(title, style = styles.title2, color = p.textPrimary, maxLines = com.example.ui.design.appMaxLines(2))
                if (meta != null) {
                    Spacer(Modifier.height(4.dp))
                    Text(meta, style = styles.subhead, color = p.textSecondary, maxLines = com.example.ui.design.appMaxLines(3))
                }
            }
        }
        // The lit glass edge, drawn over the art.
        Box(
            Modifier
                .matchParentSize()
                .border(1.dp, Brush.linearGradient(listOf(p.glassEdgeTop, p.glassEdgeBottom, p.glassEdgeTop.copy(alpha = p.glassEdgeTop.alpha * 0.5f))), shape)
        )
    }
}

// ----------------------------------------------------------------- list rows

private data class RowInfo(val title: String, val subtitle: String?)

private fun rowInfo(tag: String, language: AppLanguage): RowInfo? {
    fun pick(es: String, en: String, pt: String) = when (language) {
        AppLanguage.ES -> es
        AppLanguage.EN -> en
        AppLanguage.PT -> pt
    }
    return when (tag) {
        "nav_my_path" -> RowInfo(
            pick("Mi camino", "My path", "Meu caminho"),
            pick("Hábitos, diario, tentaciones y prácticas", "Habits, journal, temptations and practices", "Hábitos, diário, tentações e práticas")
        )
        "nav_parishes" -> RowInfo(
            pick("Parroquias", "Parishes", "Paróquias"),
            pick("Misas y confesiones cerca de ti", "Masses and confession near you", "Missas e confissões perto de você")
        )
        "nav_pilgrimage" -> RowInfo(
            pick("Calendario y santuarios", "Calendar & Shrines", "Calendário e santuários"),
            pick("Días santos y peregrinaciones", "Feast days and pilgrimages", "Dias santos e peregrinações")
        )
        "nav_churches_news" -> RowInfo(
            pick("Noticias", "News", "Notícias"),
            pick("Lo último de Vatican News", "The latest from Vatican News", "O mais recente do Vatican News")
        )
        else -> null
    }
}

@Composable
private fun glyphFor(entry: MoreEntry): ImageVector = entry.icon ?: AppIcons.pair(entry.iconSlot).first

/** A glass group of [entries]: outline glyph, title, footnote, value, chevron. */
@Composable
private fun EntryGroup(entries: List<MoreEntry>, language: AppLanguage, modeFallback: String) {
    val design = LocalAppDesign.current
    val shape = design.shapes.listGroup
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = design.spacing.gutter)
            .lumenGlass(shape)
            .clip(shape)
    ) {
        entries.forEachIndexed { i, entry ->
            val info = rowInfo(entry.tag, language)
            EntryRow(
                icon = glyphFor(entry),
                title = info?.title ?: entry.title,
                subtitle = info?.subtitle ?: entry.subtitle,
                value = entry.value ?: if (entry.tag == "app_bar_theme_button") modeFallback else null,
                onClick = entry.onOpen,
                tag = entry.tag,
                showDivider = i < entries.lastIndex,
                focusShape = if (entries.size == 1) shape else androidx.compose.ui.graphics.RectangleShape
            )
        }
    }
}

private val RowInset: Dp = 18.dp
private val GlyphSize: Dp = 22.dp
private val GlyphGap: Dp = 16.dp

@Composable
private fun EntryRow(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    value: String?,
    onClick: () -> Unit,
    tag: String,
    showDivider: Boolean,
    focusShape: androidx.compose.ui.graphics.Shape = androidx.compose.ui.graphics.RectangleShape
) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val fill by animateColorAsState(
        if (pressed) p.textPrimary.copy(alpha = 0.06f) else Color.Transparent,
        if (pressed) tween(0) else tween(design.motion.mediumMillis),
        label = "exploreRowFill"
    )
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = if (subtitle != null) 64.dp else design.spacing.rowMinHeight)
                .background(fill)
                .clickable(source, indication = com.example.ui.design.appFocusRing(source, focusShape), role = Role.Button, onClick = onClick)
                .testTag(tag)
                .padding(horizontal = RowInset, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (design.isSanctuary) Icon(icon, contentDescription = null, tint = p.textPrimary, modifier = Modifier.size(GlyphSize))
            else AppIconWell(icon)
            Spacer(Modifier.width(if (design.isSanctuary) GlyphGap else 14.dp))
            // With very large text a trailing value leaves the title a few letters of width: the value joins the second line.
            val stacked = !value.isNullOrBlank() && styles.body.fontSize.value * LocalDensity.current.fontScale > 22f
            Column(Modifier.weight(1f)) {
                Text(title, style = styles.body, color = p.textPrimary)
                val second = if (stacked) listOfNotNull(subtitle, value).joinToString(" · ") else subtitle
                if (second != null) {
                    Spacer(Modifier.height(2.dp))
                    Text(second, style = styles.footnote, color = p.textSecondary)
                }
            }
            if (!value.isNullOrBlank() && !stacked) {
                Spacer(Modifier.width(12.dp))
                Text(value, style = styles.body, color = p.textSecondary, maxLines = com.example.ui.design.appMaxLines(1))
            }
            Spacer(Modifier.width(10.dp))
            AppChevron()
        }
        if (showDivider) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(start = RowInset + if (design.isSanctuary) GlyphSize + GlyphGap else 50.dp)
                    .height(0.5.dp)
                    .background(p.separator)
            )
        }
    }
}
