package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.example.data.location.ParishFinder
import com.example.data.models.AppLanguage
import com.example.data.repository.CatholicDataRepository
import com.example.ui.components.InAppBrowser
import com.example.ui.components.MassTimesHome
import com.example.ui.components.massTimesMapUrl
import com.example.ui.components.openMassTimesParishDirections
import com.example.ui.design.AppBackHandler
import com.example.ui.design.AppDetailHeader
import com.example.ui.design.AppEdgeToEdge
import com.example.ui.design.AppGroupedRow
import com.example.ui.design.AppIconSlot
import com.example.ui.design.AppIcons
import com.example.ui.design.AppPrimaryCapsule
import com.example.ui.design.AppSearchBar
import com.example.ui.design.AppSecondaryCapsule
import com.example.ui.design.AppTextButton
import com.example.ui.design.GroupPosition
import com.example.ui.design.appDockInset
import com.example.ui.design.rememberFirstAsset
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles

@Composable
fun ParishFinderScreen(
    @Suppress("UNUSED_PARAMETER") repository: CatholicDataRepository,
    currentLanguage: AppLanguage
) {
    AppEdgeToEdge()
    val context = LocalContext.current
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    val focus = LocalFocusManager.current
    val dock = appDockInset()
    val hero = rememberFirstAsset("heroes/lumen/parishes.jpg", "heroes/church_window_light.jpg")
    val finder = remember { ParishFinder() }
    val resultHeight = (LocalConfiguration.current.screenHeightDp * 0.72f).coerceIn(244f, 560f).dp

    var placeQuery by rememberSaveable { mutableStateOf("") }
    var expanded by rememberSaveable { mutableStateOf(false) }
    var pendingQuery by rememberSaveable { mutableStateOf<String?>(null) }
    var resultUrl by rememberSaveable { mutableStateOf<String?>(null) }
    var lookupFailed by rememberSaveable { mutableStateOf(false) }
    var mapsFailed by remember { mutableStateOf(false) }
    var showParishMap by rememberSaveable { mutableStateOf(false) }

    fun strings(es: String, en: String, pt: String) = currentLanguage.pick3(es, en, pt)

    fun findMass() {
        focus.clearFocus()
        expanded = true
        val query = placeQuery.trim()
        if (resultUrl == null && query.isNotEmpty()) {
            lookupFailed = false
            pendingQuery = query
        }
    }

    fun closeMass() {
        expanded = false
        pendingQuery = null
    }

    AppBackHandler(enabled = expanded, onBack = ::closeMass)

    LaunchedEffect(pendingQuery) {
        val query = pendingQuery ?: return@LaunchedEffect
        val place = finder.geocode(query)
        if (pendingQuery != query || placeQuery.trim() != query) return@LaunchedEffect
        pendingQuery = null
        if (place == null) {
            lookupFailed = true
        } else {
            resultUrl = massTimesMapUrl(place)
        }
    }

    fun openMaps() {
        focus.clearFocus()
        val q = Uri.encode(strings("parroquia católica", "catholic church", "igreja católica"))
        val googleApp = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=$q"))
            .setPackage("com.google.android.apps.maps")
        val googleWeb = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=$q"))
        mapsFailed = listOf(googleApp, googleWeb).none { intent ->
            runCatching { context.startActivity(intent) }.isSuccess
        }
    }

    if (showParishMap) {
        ParishMapDialog(
            city = placeQuery.trim(),
            initialUrl = resultUrl?.takeUnless { it == MassTimesHome },
            finder = finder,
            language = currentLanguage,
            onDismiss = { showParishMap = false }
        )
    }

    LazyColumn(
        Modifier.fillMaxSize().testTag("parish_finder_screen"),
        contentPadding = PaddingValues(bottom = dock + 24.dp)
    ) {
        item(key = "parish_header") {
            AppDetailHeader(
                title = strings("Parroquias", "Parishes", "Paróquias"),
                assetPath = hero,
                meta = strings(
                    "Confirma el horario de misa con la parroquia.",
                    "Confirm Mass times with the parish.",
                    "Confirme o horário da missa com a paróquia."
                ),
                root = true
            )
            Spacer(Modifier.height(12.dp))
        }
        item(key = "parish_search") {
            Column {
                AppSearchBar(
                    value = placeQuery,
                    onValueChange = {
                        if (it.trim() != placeQuery.trim()) {
                            pendingQuery = null
                            resultUrl = null
                            lookupFailed = false
                        }
                        placeQuery = it
                    },
                    placeholder = strings(
                        "Ciudad, barrio o dirección",
                        "City, neighbourhood or address",
                        "Cidade, bairro ou endereço"
                    ),
                    onSubmit = { findMass() },
                    tag = "parish_place_field"
                )
                Spacer(Modifier.height(12.dp))
                AppPrimaryCapsule(
                    label = strings("Misa hoy", "Mass today", "Missa hoje"),
                    onClick = {
                        if (expanded) {
                            closeMass()
                        } else if (resultUrl == null) {
                            findMass()
                        } else {
                            expanded = true
                        }
                    },
                    modifier = Modifier.padding(horizontal = design.spacing.gutter).semantics {
                        stateDescription = if (expanded) strings("Desplegado", "Expanded", "Expandido")
                            else strings("Plegado", "Collapsed", "Recolhido")
                    },
                    icon = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    tag = "parish_mass_today"
                )
                if (expanded) {
                    Column(
                        Modifier.padding(horizontal = design.spacing.gutter).padding(top = 10.dp)
                            .testTag("parish_mass_dropdown")
                    ) {
                        val loading = pendingQuery != null
                        val message = when {
                            loading -> strings("Buscando la ciudad…", "Finding the city…", "Buscando a cidade…")
                            lookupFailed -> strings(
                                "No pudimos localizar ese lugar. Prueba con la ciudad y el país.",
                                "We couldn’t find that place. Try the city and country.",
                                "Não encontramos esse local. Tente usar a cidade e o país."
                            )
                            placeQuery.isBlank() -> strings(
                                "Escribe tu ciudad para consultar los horarios de hoy en MassTimes.",
                                "Enter your city to see today’s Mass times on MassTimes.",
                                "Digite sua cidade para consultar os horários de hoje no MassTimes."
                            )
                            else -> null
                        }
                        if (message != null) {
                            Text(
                                message, style = styles.footnote, color = p.textSecondary,
                                modifier = Modifier.padding(bottom = 6.dp).semantics { liveRegion = LiveRegionMode.Polite }
                            )
                        }
                        val url = resultUrl
                        if (url == null && placeQuery.isNotBlank() && !loading) {
                            AppSecondaryCapsule(
                                label = strings("Ver horarios en MassTimes", "See times on MassTimes", "Ver horários no MassTimes"),
                                onClick = ::findMass,
                                tag = "parish_mass_search"
                            )
                        }
                        if (url == null && lookupFailed) {
                            AppTextButton(
                                strings("Buscar en el sitio de MassTimes", "Search on the MassTimes site", "Buscar no site do MassTimes"),
                                {
                                    lookupFailed = false
                                    resultUrl = MassTimesHome
                                },
                                Modifier.testTag("parish_mass_open_site")
                            )
                        }
                        if (url != null) {
                            key(url) {
                                InAppBrowser(
                                    url = url,
                                    onDismiss = ::closeMass,
                                    currentLanguage = currentLanguage,
                                    modifier = Modifier.fillMaxWidth().height(resultHeight),
                                    onUserNavigate = { source, link -> openMassTimesParishDirections(context, source, link) }
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(design.spacing.sectionGap))
                AppGroupedRow(
                    title = strings("Ver mapa de parroquias", "See parish map", "Ver mapa de paróquias"),
                    subtitle = strings("Explorar en MassTimes", "Explore on MassTimes", "Explorar no MassTimes"),
                    position = GroupPosition.First,
                    modifier = Modifier.padding(horizontal = design.spacing.gutter),
                    leadingIcon = Icons.Outlined.Map,
                    onClick = {
                        focus.clearFocus()
                        showParishMap = true
                    },
                    tag = "parish_open_map"
                )
                AppGroupedRow(
                    title = strings("Parroquias cerca de mí", "Parishes near me", "Paróquias perto de mim"),
                    subtitle = strings("Abrir Google Maps", "Open Google Maps", "Abrir o Google Maps"),
                    position = GroupPosition.Last,
                    modifier = Modifier.padding(horizontal = design.spacing.gutter),
                    leadingIcon = AppIcons.pair(AppIconSlot.PARISH).first,
                    onClick = ::openMaps,
                    tag = "gps_nearby_maps_button",
                    trailing = {
                        Icon(
                            Icons.AutoMirrored.Outlined.OpenInNew,
                            contentDescription = null,
                            tint = p.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
                if (mapsFailed) {
                    Text(
                        strings("No se pudo abrir el mapa.", "Could not open the map.", "Não foi possível abrir o mapa."),
                        style = styles.footnote,
                        color = p.textSecondary,
                        modifier = Modifier.padding(horizontal = design.spacing.gutter + 4.dp, vertical = 8.dp)
                            .testTag("parish_maps_error")
                    )
                }
            }
        }
    }
}
