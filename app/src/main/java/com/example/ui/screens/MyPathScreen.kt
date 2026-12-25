package com.example.ui.screens

import com.example.ui.AppDestination
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material3.Text
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.SanctaFidesDao
import com.example.data.models.AppLanguage
import com.example.data.prefs.UserPreferencesStore
import com.example.data.repository.CatholicDataRepository
import com.example.data.repository.ReadingPlan
import com.example.data.repository.ReadingPlansCatalog
import com.example.ui.design.AppEdgeToEdge
import com.example.ui.design.AppPageKind
import com.example.ui.design.AppPageLayout
import com.example.ui.design.LocalHeaderPoster
import com.example.ui.design.appIsLandscapePhone
import com.example.ui.design.AppHeroHeader
import com.example.ui.design.AppIconSlot
import com.example.ui.design.AppIcons
import com.example.ui.design.AppCard
import com.example.ui.design.AppListGroup
import com.example.ui.design.AppListRow
import com.example.ui.design.AppSectionHeader
import com.example.ui.design.rememberFirstAsset
import com.example.ui.theme.LocalAppDesign
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * The places inside «Mi camino». [HUB] is its own start page; the other four are the screens that used to be two
 * Explore destinations (Hábitos y Virtudes, Vida espiritual), shown unchanged. The old destinations still exist and
 * open the matching section.
 */
enum class MyPathSection { HUB, HABITS, DIARY, TEMPTATIONS, PRACTICES, BOUQUET }

/**
 * Start page of «Mi camino»: the shared header, «Hoy en mi camino» (today's habits, the fidelity run, the reading plan
 * and the novena in progress, each opening its own place) and the four sections plus Confession.
 *
 * Everything shown is read from the records the sections already keep; opening a row never writes anything.
 */
@Composable
fun MyPathHub(
    repository: CatholicDataRepository,
    dao: SanctaFidesDao,
    store: UserPreferencesStore,
    language: AppLanguage,
    onOpenSection: (MyPathSection) -> Unit,
    onOpenConfession: () -> Unit,
    onOpenPlan: (planId: String) -> Unit,
    /** Opens the novena on [day], its real day number, without marking it. */
    onOpenNovena: (novenaId: String, day: Int) -> Unit,
    onOpenBookmarks: (() -> Unit)? = null
) {
    val insets = AppEdgeToEdge()
    val design = LocalAppDesign.current
    val context = LocalContext.current
    fun tr(es: String, en: String, pt: String) = language.pick3(es, en, pt)
    val bookmarkSubtitle = tr(
        "Lecturas guardadas de la Biblia, el Catecismo y la oración",
        "Saved readings from the Bible, Catechism and prayer",
        "Leituras salvas da Bíblia, do Catecismo e da oração"
    )

    val today = rememberToday()
    val todayKey = today.toString()
    val todayCompletions by remember(dao, todayKey) { dao.getCompletionsForDate(todayKey) }
        .collectAsState(initial = null)
    val allCompletions by remember(dao) { dao.getAllCompletions() }.collectAsState(initial = emptyList())
    val planProgress by store.planProgress.collectAsState(initial = emptyMap())
    val date by repository.currentDate.collectAsState()
    val plans by produceState<List<ReadingPlan>?>(null, ReadingPlansCatalog.default) {
        value = withContext(Dispatchers.IO) { ReadingPlansCatalog.default.load() }
    }
    val novenaCatalog by repository.novenaCatalog.collectAsState()
    val novenaProgress by remember(dao) { dao.getAllNovenaProgress() }.collectAsState(initial = emptyList())
    val novenaSnapshot by remember(dao) { dao.novenaDaySnapshot() }.collectAsState(initial = emptyList())
    val legacyExtras = remember(context) { NovenaExtraDaysStore(context.applicationContext).all() }

    val habits = todayCompletions?.let { rows ->
        MyPathSummaryMath.habitsToday(DailyRule.habits.map { it.id }, rows.map { it.habitId }.toSet())
    }
    val streak = MyPathSummaryMath.fidelityStreak(DailyRule.countsFrom(allCompletions), today)
    val plansNow = plans?.let { MyPathSummaryMath.plansInProgress(it, planProgress, date.toEpochDay()) }.orEmpty()
    // The same calculation as the novena notice and the widgets: a day marked today is «rezado hoy».
    val novenasNow = remember(novenaCatalog, novenaProgress, novenaSnapshot, legacyExtras, today) {
        MyPathSummaryMath.novenasInProgress(
            novenaCatalog.orEmpty(),
            novenaDaysPrayed(novenaProgress, novenaSnapshot, legacyExtras),
            novenaProgress.filter { it.startDate > 0L }.associate { it.novenaId to it.startDate },
            MyPathSummaryMath.completionTimes(novenaSnapshot),
            today
        )
    }
    var showAllNovenas by rememberSaveable { mutableStateOf(false) }

    val art = rememberFirstAsset("heroes/lumen/habits.jpg", "heroes/lumen/spiritual.jpg")
    val title = AppDestination.MY_PATH.title(language)

    val landscape = appIsLandscapePhone()
    if (landscape) {
        // Landscape phone (LANDSCAPE-B L1): Hábitos on the left, the sections on the right, each scrolling on its own.
        com.example.ui.design.AppFullWidth()
        AppEdgeToEdge()
        val styles = com.example.ui.theme.LocalAppTextStyles.current
        val pal = design.palette
        val counts = remember(allCompletions) { DailyRule.countsFrom(allCompletions) }
        val locale = remember(language) { java.util.Locale.forLanguageTag(tr("es", "en", "pt")) }
        val safeBottom = com.example.ui.design.appSafeInsets().bottom
        Column(Modifier.fillMaxSize().testTag("my_path_screen_landscape")) {
            AppHeroHeader(assetPath = art, title = title, titleTag = "my_path_title")
            Row(
                Modifier.weight(1f).fillMaxWidth()
            ) {
                Column(Modifier.weight(0.46f).fillMaxHeight().verticalScroll(rememberScrollState()).padding(start = 8.dp, bottom = safeBottom + 16.dp)) {
                    LandscapeGutter {
                    AppSectionHeader(tr("Hoy en mi camino", "Today on my path", "Hoje no meu caminho"), modifier = Modifier.testTag("my_path_today_header"))
                    Box(Modifier.fillMaxWidth().padding(horizontal = com.example.ui.theme.LocalAppDesign.current.spacing.gutter).testTag("my_path_today")) {
                        AppCard(Modifier.fillMaxWidth(), featured = true) {
                            AppListRow(
                                title = tr("Hábitos", "Habits", "Hábitos"),
                                subtitle = buildList {
                                    if (habits != null) {
                                        add(if (habits.pending == 0)
                                            tr("Todo hecho. Gracias a Dios.", "All done. Thanks be to God.", "Tudo feito. Graças a Deus.")
                                        else tr(
                                            "${habits.done}\u00A0${if (habits.done == 1) "hecho" else "hechos"}\n${habits.pending}\u00A0${if (habits.pending == 1) "pendiente" else "pendientes"}",
                                            "${habits.done}\u00A0done\n${habits.pending}\u00A0to\u00A0go",
                                            "${habits.done}\u00A0${if (habits.done == 1) "feito" else "feitos"}\n${habits.pending}\u00A0${if (habits.pending == 1) "pendente" else "pendentes"}"))
                                    }
                                    add(if (streak > 0) tr(
                                        if (streak == 1) "1 día seguido" else "$streak días seguidos",
                                        if (streak == 1) "1 day in a row" else "$streak days in a row",
                                        if (streak == 1) "1 dia seguido" else "$streak dias seguidos")
                                    else tr("Empieza hoy, a tu ritmo.", "Begin today, at your own pace.", "Comece hoje, no seu ritmo."))
                                }.joinToString("\n"),
                                leadingIcon = AppIcons.pair(AppIconSlot.HABITS).first,
                                onClick = { onOpenSection(MyPathSection.HABITS) },
                                modifier = Modifier.testTag("my_path_today_habits")
                            )
                            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp).testTag("my_path_week"),
                                horizontalArrangement = Arrangement.SpaceBetween) {
                                (6 downTo 0).map { today.minusDays(it.toLong()) }.forEach { day ->
                                    val kept = (counts[com.example.data.fidelity.FidelityStore.dateKey(day)] ?: 0) > 0
                                    val label = day.dayOfWeek.getDisplayName(java.time.format.TextStyle.NARROW, locale)
                                    val full = day.dayOfWeek.getDisplayName(java.time.format.TextStyle.FULL, locale)
                                    Column(Modifier.weight(1f).semantics(mergeDescendants = true) {
                                        contentDescription = full + ", " + if (kept) tr("practicado", "kept", "praticado") else tr("sin registro", "not kept", "sem registro")
                                    }, horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(label.uppercase(locale), style = styles.caption, color = if (day == today) pal.textPrimary else pal.textSecondary)
                                        Spacer(Modifier.height(4.dp))
                                        Box(Modifier.size(14.dp).clip(CircleShape)
                                            .then(if (kept) Modifier.background(pal.accent) else Modifier.border(1.5.dp, pal.textSecondary.copy(alpha = 0.6f), CircleShape)))
                                    }
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            val pending = habits?.pendingIds.orEmpty()
                            DailyRule.habits.filter { it.id in pending }.take(4).forEach { habit ->
                                AppListRow(
                                    title = habit.title(language),
                                    leadingIcon = Icons.Outlined.RadioButtonUnchecked,
                                    onClick = { onOpenSection(MyPathSection.HABITS) },
                                    modifier = Modifier.testTag("my_path_habit_${habit.id}")
                                )
                            }
                            plansNow.forEach { now ->
                                AppListRow(
                                    title = now.plan.title.get(language),
                                    subtitle = tr("Día ${now.day} de ${now.plan.totalDays} · ${now.percent} %", "Day ${now.day} of ${now.plan.totalDays} · ${now.percent}%", "Dia ${now.day} de ${now.plan.totalDays} · ${now.percent} %"),
                                    leadingIcon = AppIcons.pair(AppIconSlot.PLANS).first,
                                    onClick = { onOpenPlan(now.plan.id) },
                                    modifier = Modifier.testTag("my_path_today_plan_${now.plan.id}")
                                )
                            }
                            MyPathNovenaRows(novenasNow, showAllNovenas, { showAllNovenas = !showAllNovenas }, language, onOpenNovena)
                        }
                    }
                    Spacer(Modifier.height(design.spacing.cardGap))
                    OratoryCard(language)
                    }
                }
                Column(Modifier.weight(0.54f).fillMaxHeight().testTag("my_path_screen").verticalScroll(rememberScrollState()).padding(end = 8.dp, bottom = safeBottom + 16.dp)) {
                    LandscapeGutter {
                    AppSectionHeader(tr("Secciones", "Sections", "Seções"))
                    AppListGroup(Modifier.testTag("my_path_sections")) {
                        AppListRow(
                            title = tr("Diario", "Journal", "Diário"),
                            subtitle = tr("Intenciones, gratitud y gracias recibidas", "Intentions, gratitude and graces received", "Intenções, gratidão e graças recebidas"),
                            leadingIcon = AppIcons.pair(AppIconSlot.JOURNAL).first,
                            onClick = { onOpenSection(MyPathSection.DIARY) },
                            modifier = Modifier.testTag("my_path_section_diary")
                        )
                        AppListRow(
                            title = tr("Tentaciones y victorias", "Temptations and victories", "Tentações e vitórias"),
                            subtitle = tr("Ayuda en el momento y tu registro privado", "Help in the moment and your private record", "Ajuda na hora e seu registro privado"),
                            leadingIcon = AppIcons.pair(AppIconSlot.TEMPTATIONS).first,
                            onClick = { onOpenSection(MyPathSection.TEMPTATIONS) },
                            modifier = Modifier.testTag("my_path_section_temptations")
                        )
                        AppListRow(
                            title = tr("Prácticas", "Practices", "Práticas"),
                            subtitle = tr("Vía Crucis, preguntas de fe y canto gregoriano", "Stations of the Cross, faith quiz and Gregorian chant", "Via-Sacra, perguntas de fé e canto gregoriano"),
                            leadingIcon = AppIcons.pair(AppIconSlot.PRACTICES).first,
                            onClick = { onOpenSection(MyPathSection.PRACTICES) },
                            modifier = Modifier.testTag("my_path_section_practices")
                        )
                        AppListRow(
                            title = tr("Ramillete espiritual", "Spiritual bouquet", "Ramalhete espiritual"),
                            subtitle = tr("Oraciones y obras por alguien", "Prayers and works for someone", "Orações e obras por alguém"),
                            leadingIcon = Icons.Outlined.VolunteerActivism,
                            onClick = { onOpenSection(MyPathSection.BOUQUET) },
                            modifier = Modifier.testTag("my_path_section_bouquet")
                        )
                        if (onOpenBookmarks != null) ReadingBookmarksEntry(language, onOpenBookmarks, "my_path_bookmarks", bookmarkSubtitle)
                    }
                    Spacer(Modifier.height(12.dp))
                    AppListGroup {
                        AppListRow(
                            title = tr("Confesión", "Confession", "Confissão"),
                            subtitle = tr("Examen de conciencia y guía del sacramento", "Examination of conscience and guide to the sacrament", "Exame de consciência e guia do sacramento"),
                            leadingIcon = AppIcons.pair(AppIconSlot.CONFESSION).first,
                            onClick = onOpenConfession,
                            modifier = Modifier.testTag("my_path_confession_entry")
                        )
                    }
                    }
                }
            }
        }
        return
    }
    AppPageLayout(
        kind = AppPageKind.Today,
        header = {
            androidx.compose.runtime.CompositionLocalProvider(LocalHeaderPoster provides true) {
                AppHeroHeader(assetPath = art, title = title, titleTag = "my_path_title")
            }
        },
        content = { _ ->
            LazyColumn(
        Modifier.fillMaxSize().testTag("my_path_screen"),
        contentPadding = PaddingValues(bottom = insets.calculateBottomPadding() + 24.dp)
    ) {
        item(key = "header") { AppHeroHeader(assetPath = art, title = title, titleTag = "my_path_title") }

        item(key = "today_header") {
            AppSectionHeader(tr("Hoy en mi camino", "Today on my path", "Hoje no meu caminho"), modifier = Modifier.testTag("my_path_today_header"))
        }
        item(key = "today") {
            Box(Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter).testTag("my_path_today")) {
                AppCard(Modifier.fillMaxWidth(), featured = true) {
                    AppListRow(
                        title = tr("Hábitos", "Habits", "Hábitos"),
                        subtitle = buildList {
                            if (habits != null) {
                                add(if (habits.pending == 0)
                                    tr("Todo hecho. Gracias a Dios.", "All done. Thanks be to God.", "Tudo feito. Graças a Deus.")
                                else tr(
                                    "${habits.done} ${if (habits.done == 1) "hecho" else "hechos"} · ${habits.pending} ${if (habits.pending == 1) "pendiente" else "pendientes"}",
                                    "${habits.done} done · ${habits.pending} to go",
                                    "${habits.done} ${if (habits.done == 1) "feito" else "feitos"} · ${habits.pending} ${if (habits.pending == 1) "pendente" else "pendentes"}"
                                ))
                            }
                            add(if (streak > 0) tr(
                                if (streak == 1) "1 día seguido" else "$streak días seguidos",
                                if (streak == 1) "1 day in a row" else "$streak days in a row",
                                if (streak == 1) "1 dia seguido" else "$streak dias seguidos"
                            ) else tr("Empieza hoy, a tu ritmo.", "Begin today, at your own pace.", "Comece hoje, no seu ritmo."))
                        }.joinToString(" · "),
                        leadingIcon = AppIcons.pair(AppIconSlot.HABITS).first,
                        onClick = { onOpenSection(MyPathSection.HABITS) },
                        modifier = Modifier.testTag("my_path_today_habits")
                    )
                    plansNow.forEach { now ->
                        AppListRow(
                            title = now.plan.title.get(language),
                            subtitle = tr("Día ${now.day} de ${now.plan.totalDays} · ${now.percent} %", "Day ${now.day} of ${now.plan.totalDays} · ${now.percent}%", "Dia ${now.day} de ${now.plan.totalDays} · ${now.percent} %"),
                            leadingIcon = AppIcons.pair(AppIconSlot.PLANS).first,
                            onClick = { onOpenPlan(now.plan.id) },
                            modifier = Modifier.testTag("my_path_today_plan_${now.plan.id}")
                        )
                    }
                    MyPathNovenaRows(novenasNow, showAllNovenas, { showAllNovenas = !showAllNovenas }, language, onOpenNovena)
                }
            }
        }

        item(key = "my_path_oratory") {
            Spacer(Modifier.height(design.spacing.cardGap))
            OratoryCard(language)
        }
        item(key = "sections_header") {
            AppSectionHeader(tr("Secciones", "Sections", "Seções"), modifier = Modifier.padding(top = design.spacing.sectionGap - 8.dp))
        }
        item(key = "sections") {
            AppListGroup(Modifier.testTag("my_path_sections")) {
                AppListRow(
                    title = tr("Diario", "Journal", "Diário"),
                    subtitle = tr("Intenciones, gratitud y gracias recibidas", "Intentions, gratitude and graces received", "Intenções, gratidão e graças recebidas"),
                    leadingIcon = AppIcons.pair(AppIconSlot.JOURNAL).first,
                    onClick = { onOpenSection(MyPathSection.DIARY) },
                    modifier = Modifier.testTag("my_path_section_diary")
                )
                AppListRow(
                    title = tr("Tentaciones y victorias", "Temptations and victories", "Tentações e vitórias"),
                    subtitle = tr("Ayuda en el momento y tu registro privado", "Help in the moment and your private record", "Ajuda na hora e seu registro privado"),
                    leadingIcon = AppIcons.pair(AppIconSlot.TEMPTATIONS).first,
                    onClick = { onOpenSection(MyPathSection.TEMPTATIONS) },
                    modifier = Modifier.testTag("my_path_section_temptations")
                )
                AppListRow(
                    title = tr("Prácticas", "Practices", "Práticas"),
                    subtitle = tr("Vía Crucis, preguntas de fe y canto gregoriano", "Stations of the Cross, faith quiz and Gregorian chant", "Via-Sacra, perguntas de fé e canto gregoriano"),
                    leadingIcon = AppIcons.pair(AppIconSlot.PRACTICES).first,
                    onClick = { onOpenSection(MyPathSection.PRACTICES) },
                    modifier = Modifier.testTag("my_path_section_practices")
                )
                AppListRow(
                    title = tr("Ramillete espiritual", "Spiritual bouquet", "Ramalhete espiritual"),
                    subtitle = tr("Oraciones y obras por alguien", "Prayers and works for someone", "Orações e obras por alguém"),
                    leadingIcon = Icons.Outlined.VolunteerActivism,
                    onClick = { onOpenSection(MyPathSection.BOUQUET) },
                    modifier = Modifier.testTag("my_path_section_bouquet")
                )
                if (onOpenBookmarks != null) ReadingBookmarksEntry(language, onOpenBookmarks, "my_path_bookmarks", bookmarkSubtitle)
            }
        }
        item(key = "confession") {
            Column {
                Spacer(Modifier.height(design.spacing.sectionGap - 8.dp))
                AppListGroup {
                    AppListRow(
                        title = tr("Confesión", "Confession", "Confissão"),
                        subtitle = tr("Examen de conciencia y guía del sacramento", "Examination of conscience and guide to the sacrament", "Exame de consciência e guia do sacramento"),
                        leadingIcon = AppIcons.pair(AppIconSlot.CONFESSION).first,
                        onClick = onOpenConfession,
                        modifier = Modifier.testTag("my_path_confession_entry")
                    )
                }
            }
        }
    }
        }
    )
}

/** How many novenas «Hoy en mi camino» lists before «Ver todas». */
internal const val MY_PATH_NOVENA_ROWS = 2

/**
 * The novenas in progress inside «Hoy en mi camino», in the shared stable order: two rows, then «Ver todas» when there
 * are more, so every active novena stays one tap away. A novena with a day marked today says so; its row still opens the
 * next day, so the reader may go on, but nothing asks for it until tomorrow. A row opens the novena on its real day
 * number and never marks it.
 */
@Composable
internal fun MyPathNovenaRows(
    novenas: List<NovenaInProgress>,
    showAll: Boolean,
    onToggleAll: () -> Unit,
    language: AppLanguage,
    onOpenNovena: (novenaId: String, day: Int) -> Unit
) {
    fun tr(es: String, en: String, pt: String) = language.pick3(es, en, pt)
    val shown = if (showAll) novenas else novenas.take(MY_PATH_NOVENA_ROWS)
    shown.forEach { now ->
        val done = now.prayedTodayPosition
        AppListRow(
            title = now.novena.title.get(language),
            subtitle = if (done != null) tr(
                "Novena · día $done de ${now.total} rezado hoy · puedes continuar",
                "Novena · day $done of ${now.total} prayed today · you may go on",
                "Novena · dia $done de ${now.total} rezado hoje · pode continuar"
            ) else tr("Novena · día ${now.position} de ${now.total}", "Novena · day ${now.position} of ${now.total}", "Novena · dia ${now.position} de ${now.total}"),
            leadingIcon = AppIcons.pair(AppIconSlot.ROSARY).first,
            onClick = { onOpenNovena(now.novena.id, now.nextDay) },
            modifier = Modifier.testTag("my_path_today_novena_${now.novena.id}")
        )
    }
    if (novenas.size > MY_PATH_NOVENA_ROWS) AppListRow(
        title = if (showAll) tr("Ver menos", "Show fewer", "Ver menos") else tr("Ver todas", "See all", "Ver todas"),
        subtitle = tr("${novenas.size} novenas en curso", "${novenas.size} novenas in progress", "${novenas.size} novenas em curso"),
        leadingIcon = AppIcons.pair(AppIconSlot.ROSARY).first,
        showsNavigationAffordance = false,
        onClick = onToggleAll,
        modifier = Modifier.testTag("my_path_novenas_all")
    )
}

/**
 * Shows one section of «Mi camino» at a time. [sectionId] changes every time the reader opens a section from the start
 * page, so a section always opens on its own first page and never on whatever it showed last time.
 */
@Composable
fun MyPathSwitcher(
    section: MyPathSection,
    sectionId: Int,
    content: @Composable (MyPathSection) -> Unit
) {
    val reduceMotion = LocalAppDesign.current.reduceMotion
    AnimatedContent(
        targetState = section to sectionId,
        transitionSpec = {
            val forward = targetState.first != MyPathSection.HUB
            val dir = if (forward) 1 else -1
            val ms = if (reduceMotion) 0 else 260
            (slideInHorizontally(tween(ms)) { dir * it / 4 } + fadeIn(tween(ms))) togetherWith
                (slideOutHorizontally(tween(ms)) { -dir * it / 6 } + fadeOut(tween(if (reduceMotion) 0 else 160)))
        },
        label = "myPathSection"
    ) { (shown, _) -> content(shown) }
}
