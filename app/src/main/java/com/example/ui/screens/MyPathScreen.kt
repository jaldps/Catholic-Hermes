package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Text
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.SanctaFidesDao
import com.example.data.models.AppLanguage
import com.example.data.prefs.UserPreferencesStore
import com.example.data.repository.CatholicDataRepository
import com.example.data.repository.ReadingPlan
import com.example.data.repository.ReadingPlansCatalog
import com.example.ui.design.AppCard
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
import com.example.ui.design.AppProgressRing
import com.example.ui.design.AppSectionHeader
import com.example.ui.design.rememberFirstAsset
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * The places inside «Mi camino». [HUB] is its own start page; the other four are the screens that used to be two
 * Explore destinations (Hábitos y Virtudes, Vida espiritual), shown unchanged. The old destinations still exist and
 * open the matching section.
 */
enum class MyPathSection { HUB, HABITS, DIARY, TEMPTATIONS, PRACTICES }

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
    onOpenNovena: (novenaId: String) -> Unit,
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
    val novenasNow = remember(novenaCatalog, novenaProgress, novenaSnapshot, legacyExtras) {
        MyPathSummaryMath.novenasInProgress(
            novenaCatalog.orEmpty(),
            novenaDaysPrayed(novenaProgress, novenaSnapshot, legacyExtras),
            novenaProgress.filter { it.startDate > 0L }.associate { it.novenaId to it.startDate }
        )
    }

    val art = rememberFirstAsset("heroes/lumen/habits.jpg", "heroes/lumen/spiritual.jpg")
    val title = tr("Mi camino", "My path", "Meu caminho")

    val landscape = appIsLandscapePhone()
    AppPageLayout(
        kind = AppPageKind.Today,
        header = {
            androidx.compose.runtime.CompositionLocalProvider(LocalHeaderPoster provides true) {
                AppHeroHeader(assetPath = art, title = title, titleTag = "my_path_title")
            }
        },
        supporting = if (landscape) {
            {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(Modifier.weight(1f)) {
                        AppSectionHeader(tr("Hoy en mi camino", "Today on my path", "Hoje no meu caminho"), modifier = Modifier.testTag("my_path_today_header"))
                        AppCard(Modifier.padding(horizontal = design.spacing.gutter).testTag("my_path_today"), featured = true) {
                            AppListRow(
                                title = tr("Hábitos", "Habits", "Hábitos"),
                                subtitle = if (habits != null) tr("${habits.done} hechos · ${habits.pending} pendientes", "${habits.done} done · ${habits.pending} to go", "${habits.done} feitos · ${habits.pending} pendentes") else streak.toString(),
                                leadingIcon = AppIcons.pair(AppIconSlot.HABITS).first,
                                onClick = { onOpenSection(MyPathSection.HABITS) },
                                modifier = Modifier.testTag("my_path_today_habits")
                            )
                            plansNow.take(1).forEach { now ->
                                AppListRow(title = now.plan.title.get(language),
                                    subtitle = tr("Día ${now.day} de ${now.plan.totalDays}", "Day ${now.day} of ${now.plan.totalDays}", "Dia ${now.day} de ${now.plan.totalDays}"),
                                    leadingIcon = AppIcons.pair(AppIconSlot.PLANS).first,
                                    onClick = { onOpenPlan(now.plan.id) },
                                    modifier = Modifier.testTag("my_path_today_plan_${now.plan.id}"))
                            }
                            novenasNow.take(1).forEach { now ->
                                AppListRow(title = now.novena.title.get(language),
                                    subtitle = tr("Novena · día ${now.nextDay} de ${now.total}", "Novena · day ${now.nextDay} of ${now.total}", "Novena · dia ${now.nextDay} de ${now.total}"),
                                    leadingIcon = AppIcons.pair(AppIconSlot.ROSARY).first,
                                    onClick = { onOpenNovena(now.novena.id) },
                                    modifier = Modifier.testTag("my_path_today_novena_${now.novena.id}"))
                            }
                        }
                    }
                    Column(Modifier.weight(1f)) {
                        AppSectionHeader(tr("Secciones", "Sections", "Seções"))
                        AppListGroup(Modifier.testTag("my_path_sections")) {
                            listOf(
                                MyPathSection.DIARY to AppIcons.pair(AppIconSlot.JOURNAL).first,
                                MyPathSection.TEMPTATIONS to AppIcons.pair(AppIconSlot.TEMPTATIONS).first,
                                MyPathSection.PRACTICES to AppIcons.pair(AppIconSlot.PRACTICES).first
                            ).forEach { (section, icon) ->
                                AppListRow(title = when (section) {
                                    MyPathSection.DIARY -> tr("Diario", "Journal", "Diário")
                                    MyPathSection.TEMPTATIONS -> tr("Tentaciones y victorias", "Temptations and victories", "Tentações e vitórias")
                                    else -> tr("Prácticas", "Practices", "Práticas")
                                }, leadingIcon = icon, onClick = { onOpenSection(section) },
                                    modifier = Modifier.testTag("my_path_section_${section.name.lowercase()}"))
                            }
                            if (onOpenBookmarks != null) ReadingBookmarksEntry(language, onOpenBookmarks, "my_path_bookmarks", bookmarkSubtitle)
                        }
                        Spacer(Modifier.height(12.dp))
                        AppListGroup {
                            AppListRow(title = tr("Confesión", "Confession", "Confissão"),
                                subtitle = tr("Examen de conciencia y guía del sacramento", "Examination and guide", "Exame e guia"),
                                leadingIcon = AppIcons.pair(AppIconSlot.CONFESSION).first, onClick = onOpenConfession,
                                modifier = Modifier.testTag("my_path_confession_entry"))
                        }
                    }
                }
            }
        } else null,
        content = { _ ->
            if (landscape) Box(Modifier.fillMaxSize()) else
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
                    novenasNow.take(2).forEach { now ->
                        val pct = if (now.total == 0) 0 else now.prayed * 100 / now.total
                        AppListRow(
                            title = now.novena.title.get(language),
                            subtitle = tr("Novena · día ${now.nextDay} de ${now.total}", "Novena · day ${now.nextDay} of ${now.total}", "Novena · dia ${now.nextDay} de ${now.total}"),
                            leadingIcon = AppIcons.pair(AppIconSlot.ROSARY).first,
                            onClick = { onOpenNovena(now.novena.id) },
                            modifier = Modifier.testTag("my_path_today_novena_${now.novena.id}")
                        )
                    }
                }
            }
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
                    subtitle = tr("Vía Crucis, preguntas de fe y canto gregoriano", "Stations of the Cross, faith quiz and Gregorian chant", "Via-Sacra, quiz da fé e canto gregoriano"),
                    leadingIcon = AppIcons.pair(AppIconSlot.PRACTICES).first,
                    onClick = { onOpenSection(MyPathSection.PRACTICES) },
                    modifier = Modifier.testTag("my_path_section_practices")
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
