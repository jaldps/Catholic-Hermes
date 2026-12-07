package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.models.AppLanguage
import com.example.data.models.LocalizedText
import com.example.data.repository.WorksOfMercy
import com.example.data.repository.CatechismStructureCatalog
import com.example.ui.design.AppIconSlot
import com.example.ui.design.AppIcons
import com.example.ui.design.AppListRow
import com.example.ui.design.AppSheet
import com.example.ui.design.AppTextButton
import com.example.ui.design.appTextScale
import com.example.ui.theme.LocalAppDesign
import java.time.LocalDate

@Composable
internal fun WeeklyMercy(language: AppLanguage, today: LocalDate, onOpenCatechism: ((Int) -> Unit)? = null) {
    var show by rememberSaveable { mutableStateOf(false) }
    val work = WorksOfMercy.forWeek(today)
    val heading = LocalizedText("Obra de misericordia de la semana", "This week’s work of mercy", "Obra de misericórdia da semana").get(language)
    val title = work.title.get(language)
    AppListRow(
        heading, subtitle = title,
        leadingIcon = if (appTextScale() >= 2f) null else AppIcons.pair(AppIconSlot.PRACTICES).first,
        modifier = Modifier.testTag("home_weekly_mercy"),
        onClick = { show = true }
    )
    if (show) {
        val source = listOfNotNull(
            "${language.catechismAbbreviation} 2447",
            CatechismStructureCatalog.default.structure.articleTitle(2447, language)
        ).joinToString(" · ")
        AppSheet(onDismiss = { show = false }, title = title, tag = "weekly_mercy_sheet") {
            Column(Modifier.padding(horizontal = LocalAppDesign.current.spacing.gutter), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                GuideText(work.invitation.get(language))
                if (onOpenCatechism == null) GuideText(source, secondary = true)
                else AppTextButton(label = source, onClick = { show = false; onOpenCatechism(2447) })
            }
        }
    }
}
