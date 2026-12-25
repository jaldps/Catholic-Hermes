package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.data.models.AppLanguage
import com.example.ui.components.ImageCreditsSheet
import com.example.ui.design.AppBackHandler
import com.example.ui.design.AppCard
import com.example.ui.design.AppDetailHeader
import com.example.ui.design.AppDivider
import com.example.ui.design.AppEdgeToEdge
import com.example.ui.design.AppIconSlot
import com.example.ui.design.AppIcons
import com.example.ui.design.AppListGroup
import com.example.ui.design.AppListRow
import com.example.ui.design.AppSectionHeader
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles

private enum class FontLicense(val title: String, val asset: String, val license: String = "SIL Open Font License 1.1") {
    PLUS_JAKARTA("Plus Jakarta Sans", "OFL-PlusJakartaSans.txt"),
    INTER("Inter", "OFL-Inter.txt"),
    EB_GARAMOND("EB Garamond", "OFL-EBGaramond.txt"),
    CINZEL("Cinzel", "OFL-Cinzel.txt"),
    ROBOTO("Roboto", "OFL-Roboto.txt"),
    /** Not a font: the martyrology and the Latin of the «O» antiphons. Listed under «Otros créditos». */
    DIVINUM_OFFICIUM("Divinum Officium", "divinum-officium-MIT.txt", "MIT License"),
    /** The square notes of the chant pages. */
    EXSURGE("exsurge", "exsurge-MIT.txt", "MIT License")
}

/** A licence text as shown: rule lines become dividers and hard-wrapped lines rejoin (presentation only). */
private sealed interface LicenseBlock {
    data object Rule : LicenseBlock
    data class Heading(val text: String) : LicenseBlock
    data class Paragraph(val text: String) : LicenseBlock
}

private fun licenseBlocks(text: String): List<LicenseBlock> {
    val blocks = mutableListOf<LicenseBlock>()
    val lines = mutableListOf<String>()
    fun flush() {
        if (lines.isNotEmpty()) blocks += LicenseBlock.Paragraph(lines.joinToString(" "))
        lines.clear()
    }
    text.lines().map { it.trim() }.forEach { line ->
        when {
            line.isEmpty() -> flush()
            line.length >= 5 && line.all { it == '-' } -> { flush(); blocks += LicenseBlock.Rule }
            // A short all-capitals line opening a block («DEFINITIONS») is its heading.
            lines.isEmpty() && line.length <= 32 && line.any { it.isLetter() } && line.none { it.isLowerCase() } ->
                blocks += LicenseBlock.Heading(line)
            else -> lines += line
        }
    }
    flush()
    return blocks
}

@Composable
fun LicensesScreen(currentLanguage: AppLanguage, onOpenBibleCredits: () -> Unit) {
    val insets = AppEdgeToEdge()
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    fun pick(es: String, en: String, pt: String) = when (currentLanguage) {
        AppLanguage.ES -> es
        AppLanguage.EN -> en
        AppLanguage.PT -> pt
    }

    var selected by rememberSaveable { mutableStateOf<String?>(null) }
    val license = FontLicense.entries.firstOrNull { it.name == selected }
    var showCredits by rememberSaveable { mutableStateOf(false) }
    AppBackHandler(enabled = license != null) { selected = null }

    key(license) {
        Box(Modifier.fillMaxSize().testTag("licenses_screen")) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().then(if (license != null) Modifier.testTag("license_reader") else Modifier),
                contentPadding = PaddingValues(bottom = insets.calculateBottomPadding() + 32.dp)
            ) {
                item(key = "licenses_header") {
                    AppDetailHeader(
                        title = license?.title ?: pick("Licencias", "Licenses", "Licenças"),
                        meta = license?.license
                    )
                }
                if (license == null) {
                    item(key = "font_heading") {
                        AppSectionHeader(pick("Fuentes tipográficas", "Fonts", "Fontes tipográficas"))
                    }
                    item(key = "fonts") {
                        AppListGroup {
                            FontLicense.entries.filter { it != FontLicense.DIVINUM_OFFICIUM && it != FontLicense.EXSURGE }.forEach { font ->
                                AppListRow(
                                    title = font.title,
                                    subtitle = "SIL Open Font License 1.1",
                                    leadingIcon = Icons.Outlined.TextFields,
                                    onClick = { selected = font.name },
                                    modifier = Modifier.testTag("license_${font.name.lowercase()}")
                                )
                            }
                        }
                    }
                    item(key = "credits_heading") {
                        AppSectionHeader(pick("Otros créditos", "Other credits", "Outros créditos"), modifier = Modifier.padding(top = design.spacing.sectionGap))
                    }
                    item(key = "credits") {
                        AppListGroup {
                            AppListRow(
                                title = pick("Versiones de la Biblia", "Bible versions", "Versões da Bíblia"),
                                leadingIcon = AppIcons.pair(AppIconSlot.BIBLE_VERSIONS).first,
                                onClick = onOpenBibleCredits,
                                modifier = Modifier.testTag("licenses_bible_credits")
                            )
                            AppListRow(
                                title = pick("Créditos de las imágenes", "Image credits", "Créditos das imagens"),
                                leadingIcon = Icons.Outlined.Collections,
                                onClick = { showCredits = true },
                                modifier = Modifier.testTag("licenses_image_credits")
                            )
                            AppListRow(
                                title = pick("Catecismo de la Iglesia Católica", "Catechism of the Catholic Church", "Catecismo da Igreja Católica"),
                                subtitle = pick(
                                    "Enlaces a vatican.va · © Libreria Editrice Vaticana. La app no incluye el texto.",
                                    "Links to vatican.va · © Libreria Editrice Vaticana. The app does not include the text.",
                                    "Links para vatican.va · © Libreria Editrice Vaticana. O app não inclui o texto."
                                ),
                                onClick = {
                                    runCatching {
                                        uriHandler.openUri(pick(
                                            "https://www.vatican.va/archive/catechism_sp/index_sp.html",
                                            "https://www.vatican.va/archive/ENG0015/_INDEX.HTM",
                                            "https://www.vatican.va/archive/cathechism_po/index_new/prima-pagina-cic_po.html"
                                        ))
                                    }
                                },
                                modifier = Modifier.testTag("licenses_catechism_links")
                            )
                            AppListRow(
                                title = FontLicense.DIVINUM_OFFICIUM.title,
                                subtitle = pick("Martirologio, latín de oraciones y antífonas, y cantos · MIT", "Martyrology, Latin of prayers and antiphons, and chants · MIT", "Martirológio, latim de orações e antífonas, e cantos · MIT"),
                                leadingIcon = AppIcons.pair(AppIconSlot.PRAYERS).first,
                                onClick = { selected = FontLicense.DIVINUM_OFFICIUM.name },
                                modifier = Modifier.testTag("license_divinum_officium")
                            )
                            AppListRow(
                                title = "exsurge",
                                subtitle = pick("Notas cuadradas del canto gregoriano · MIT", "Square notes of the Gregorian chant · MIT", "Notas quadradas do canto gregoriano · MIT"),
                                leadingIcon = Icons.Outlined.MusicNote,
                                onClick = { selected = FontLicense.EXSURGE.name },
                                modifier = Modifier.testTag("license_exsurge")
                            )
                            AppListRow(
                                title = "Christian Pure · OpenBible.info",
                                subtitle = pick(
                                    "Lugares del Atlas bíblico · CC BY 4.0 · Adaptados; quince lugares añadidos por la app",
                                    "Places of the Bible atlas · CC BY 4.0 · Adapted; fifteen places added by the app",
                                    "Lugares do Atlas bíblico · CC BY 4.0 · Adaptados; quinze lugares acrescentados pelo app"
                                ),
                                leadingIcon = Icons.Outlined.Map,
                                onClick = { runCatching { uriHandler.openUri("https://www.openbible.info/geo/") } },
                                modifier = Modifier.testTag("licenses_atlas_places")
                            )
                            AppListRow(
                                title = "Itiner-e",
                                subtitle = pick(
                                    "Vías romanas de los viajes de Pablo · Brughmans, Pažout, de Soto y Bjerregaard Vahlstrup · CC BY 4.0 · Adaptadas",
                                    "Roman roads of Paul's journeys · Brughmans, Pažout, de Soto and Bjerregaard Vahlstrup · CC BY 4.0 · Adapted",
                                    "Vias romanas das viagens de Paulo · Brughmans, Pažout, de Soto e Bjerregaard Vahlstrup · CC BY 4.0 · Adaptadas"
                                ),
                                leadingIcon = Icons.Outlined.Map,
                                onClick = { runCatching { uriHandler.openUri("https://doi.org/10.5281/zenodo.17122148") } },
                                modifier = Modifier.testTag("licenses_atlas_roads")
                            )
                            AppListRow(
                                title = "Natural Earth",
                                subtitle = pick(
                                    "Costas, ríos y lagos del Atlas · Dominio público",
                                    "Coasts, rivers and lakes of the atlas · Public domain",
                                    "Costas, rios e lagos do Atlas · Domínio público"
                                ),
                                leadingIcon = Icons.Outlined.Map,
                                onClick = { runCatching { uriHandler.openUri("https://www.naturalearthdata.com/") } },
                                modifier = Modifier.testTag("licenses_atlas_map")
                            )
                            AppListRow(
                                title = "Open-Meteo · GeoNames",
                                subtitle = pick(
                                    "Datos del clima y de ciudades · CC BY 4.0 · Adaptados",
                                    "Weather and city data · CC BY 4.0 License · Adapted",
                                    "Dados do clima e de cidades · CC BY 4.0 · Adaptados"
                                ),
                                leadingIcon = Icons.Outlined.Cloud,
                                onClick = { runCatching { uriHandler.openUri("https://open-meteo.com/en/license") } },
                                modifier = Modifier.testTag("licenses_weather_credits")
                            )
                        }
                    }
                } else {
                    item(key = "license_text") {
                        val text = remember(context, license) {
                            runCatching {
                                context.assets.open("licenses/${license.asset}").bufferedReader().use { it.readText() }
                            }.getOrNull()
                        }
                        val blocks = remember(text) { text?.let(::licenseBlocks) }
                        AppCard(Modifier.padding(horizontal = design.spacing.gutter)) {
                            SelectionContainer {
                                if (blocks == null) Text(
                                    text = pick("No se pudo cargar la licencia.", "Could not load the license.", "Não foi possível carregar a licença."),
                                    style = styles.body,
                                    color = design.palette.textPrimary,
                                    modifier = Modifier.testTag("license_text")
                                ) else Column(Modifier.testTag("license_text"), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    blocks.forEach { block ->
                                        when (block) {
                                            LicenseBlock.Rule -> AppDivider()
                                            is LicenseBlock.Heading -> Text(block.text, style = styles.headline,
                                                color = design.palette.textPrimary, modifier = Modifier.semantics { heading() })
                                            is LicenseBlock.Paragraph -> Text(block.text, style = styles.body,
                                                color = design.palette.textPrimary)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCredits) {
        ImageCreditsSheet(currentLanguage = currentLanguage, onDismiss = { showCredits = false })
    }
}
