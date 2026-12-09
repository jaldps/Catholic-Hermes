package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.data.location.Canoas
import com.example.data.location.DeviceLocationProvider
import com.example.data.location.GeocodedPlace
import com.example.data.location.ParishFinder
import com.example.data.location.ParishLookupResult
import com.example.data.location.ParishPoint
import com.example.data.location.ParishVisit
import com.example.data.location.foldParishText
import com.example.data.location.isCanoas
import com.example.data.location.parishNameKey
import com.example.data.models.AppLanguage
import com.example.data.repository.CatholicDataRepository
import com.example.ui.components.massTimesMapUrl
import com.example.ui.design.AppBackHandler
import com.example.ui.design.AppDetailHeader
import com.example.ui.design.AppEdgeToEdge
import com.example.ui.design.AppGroupedRow
import com.example.ui.design.AppIconSlot
import com.example.ui.design.AppIcons
import com.example.ui.design.AppPrimaryCapsule
import com.example.ui.design.AppSearchBar
import com.example.ui.design.AppTextButton
import com.example.ui.design.GroupPosition
import com.example.ui.design.appDockInset
import com.example.ui.design.rememberFirstAsset
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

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
    val scope = rememberCoroutineScope()
    val dock = appDockInset()
    val hero = rememberFirstAsset("heroes/lumen/parishes.jpg", "heroes/church_window_light.jpg")
    val finder = remember { ParishFinder() }
    val device = remember(context) { DeviceLocationProvider(context) }

    var query by rememberSaveable { mutableStateOf("") }
    var expanded by rememberSaveable { mutableStateOf(false) }
    var showMap by rememberSaveable { mutableStateOf(false) }
    var pending by rememberSaveable { mutableStateOf<String?>(null) }
    var center by remember { mutableStateOf<GeocodedPlace?>(null) }
    var centeredQuery by remember { mutableStateOf<String?>(null) }
    var fromDevice by remember { mutableStateOf(false) }
    var locating by remember { mutableStateOf(false) }
    var locationError by remember { mutableStateOf<String?>(null) }
    var cityError by remember { mutableStateOf(false) }
    var mapsFailed by remember { mutableStateOf(false) }
    var osm by remember { mutableStateOf<ParishLookupResult?>(null) }
    var diocese by remember { mutableStateOf<List<ParishVisit>?>(null) }
    var dioceseLoading by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<ParishVisit?>(null) }

    fun str(es: String, en: String, pt: String) = currentLanguage.pick3(es, en, pt)

    fun findCity() {
        focus.clearFocus()
        val value = query.trim()
        if (value.isNotBlank() && (value != centeredQuery || cityError)) {
            cityError = false
            pending = value
        }
    }

    fun centerOnDevice() {
        if (locating) return
        locating = true
        locationError = null
        scope.launch {
            val fix = device.currentApproximateLocation()
            locating = false
            if (fix == null) {
                locationError = str("Ubicación no disponible. Busca por ciudad.", "Location unavailable. Search by city.", "Localização indisponível. Busque por cidade.")
                return@launch
            }
            val lat = (fix.latitude * 100).roundToInt() / 100.0
            val lon = (fix.longitude * 100).roundToInt() / 100.0
            pending = null
            cityError = false
            fromDevice = true
            centeredQuery = null
            val location = GeocodedPlace(str("Tu ubicación aproximada", "Your approximate location", "Sua localização aproximada"), lat, lon)
            if (center != location) {
                osm = null
                diocese = null
                center = location
            }
        }
    }

    val locationRequest = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) centerOnDevice()
        else locationError = str("Puedes buscar por ciudad.", "You can search by city.", "Você pode buscar por cidade.")
    }
    fun locate() {
        if (device.hasApproximatePermission()) centerOnDevice()
        else locationRequest.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
    }

    fun closeMass() {
        expanded = false
    }

    AppBackHandler(enabled = expanded && !showMap, onBack = ::closeMass)

    LaunchedEffect(pending) {
        val target = pending ?: return@LaunchedEffect
        val place = finder.geocode(target) ?: Canoas.takeIf {
            foldParishText(target.substringBefore(',')) == "canoas" &&
                (',' !in target || foldParishText(target).contains("rio grande do sul"))
        }
        if (pending != target) return@LaunchedEffect
        pending = null
        cityError = place == null
        if (place != null) {
            centeredQuery = target
            fromDevice = false
            locationError = null
            osm = null
            diocese = null
            center = place
        }
    }

    LaunchedEffect(center) {
        val place = center ?: return@LaunchedEffect
        // For an approximate fix near the city centre, the Canoas directory also
        // provides useful results if the community map directory is unavailable.
        val coversCanoas = place.isCanoas() || (fromDevice &&
            abs(place.latitude - Canoas.latitude) <= 0.026 && abs(place.longitude - Canoas.longitude) <= 0.030)
        dioceseLoading = coversCanoas
        coroutineScope {
            if (coversCanoas) launch {
                diocese = finder.canoasParishes()
                dioceseLoading = false
            }
            launch { osm = finder.findNearby(place.latitude, place.longitude) }
        }
    }

    val visits = remember(diocese, osm) {
        val openParishes = (osm as? ParishLookupResult.Success)?.parishes.orEmpty().map { parish ->
            ParishVisit(
                id = parish.id, name = parish.name, address = parish.address, phone = parish.contactPhone,
                position = ParishPoint(parish.latitude, parish.longitude),
                publishedServices = parish.publishedServices.ifBlank { null },
                sourceUrl = parish.website.ifBlank { null },
                massSchedule = parish.publishedMassTimes.ifBlank { null }
            )
        }
        val official = diocese.orEmpty().map { parish ->
            val match = openParishes.singleOrNull { parishNameKey(it.name) == parishNameKey(parish.name) }
            parish.copy(position = parish.position ?: match?.position)
        }
        val officialNames = official.mapTo(mutableSetOf()) { parishNameKey(it.name) }
        (official + openParishes.filter { parishNameKey(it.name) !in officialNames })
            .sortedWith(compareBy<ParishVisit> { it.masses.firstOrNull()?.toSecondOfDay() ?: Int.MAX_VALUE }
                .thenBy { it.name })
    }
    val loading = pending != null || dioceseLoading || (center != null && osm == null && visits.isEmpty())
    val message = when {
        pending != null -> str("Buscando la ciudad…", "Finding the city…", "Buscando a cidade…")
        cityError -> str("No pudimos ubicar ese lugar. Prueba con la ciudad y el país.", "We couldn’t find that place. Try the city and country.", "Não encontramos esse local. Tente usar a cidade e o país.")
        center == null -> str("Escribe tu ciudad para consultar los horarios.", "Enter your city to find Mass times.", "Digite sua cidade para consultar os horários.")
        loading -> str("Consultando parroquias…", "Looking up parishes…", "Consultando paróquias…")
        visits.isEmpty() && osm is ParishLookupResult.Failure -> str("El directorio no respondió. Puedes consultar MassTimes en el navegador.", "The directory didn’t respond. You can check MassTimes in your browser.", "O diretório não respondeu. Você pode consultar o MassTimes no navegador.")
        visits.isEmpty() -> str("No hay parroquias católicas identificadas en esta búsqueda.", "No Catholic parishes were identified in this search.", "Nenhuma paróquia católica foi identificada nesta busca.")
        visits.none { it.masses.isNotEmpty() } -> str("Las fuentes consultadas no indican misas para hoy.", "The available sources don’t list Mass times for today.", "As fontes consultadas não indicam missas para hoje.")
        else -> null
    }

    if (showMap) {
        ParishMapDialog(
            center = center, visits = visits, language = currentLanguage, fromDevice = fromDevice,
            locating = locating, status = locationError ?: message, onLocate = ::locate,
            initialQuery = query,
            onSearch = {
                query = it
                findCity()
            },
            onDismiss = { showMap = false }
        )
    }
    selected?.let { ParishVisitDialog(it, currentLanguage) { selected = null } }

    LazyColumn(
        Modifier.fillMaxSize().testTag("parish_finder_screen"),
        contentPadding = PaddingValues(bottom = dock + 24.dp)
    ) {
        item(key = "parish_header") {
            AppDetailHeader(
                title = str("Parroquias", "Parishes", "Paróquias"), assetPath = hero, root = true,
                meta = str(
                    "Confirma el horario de misa con la parroquia.",
                    "Confirm Mass times with the parish.",
                    "Confirme o horário da missa com a paróquia."
                )
            )
            Spacer(Modifier.height(12.dp))
        }
        item(key = "parish_search") {
            AppSearchBar(
                value = query,
                onValueChange = {
                    if (it.trim() != query.trim()) {
                        pending = null
                        cityError = false
                        if (!fromDevice) {
                            center = null
                            centeredQuery = null
                            diocese = null
                            osm = null
                            dioceseLoading = false
                        }
                    }
                    query = it
                },
                placeholder = str("Ciudad, barrio o dirección", "City, neighbourhood or address", "Cidade, bairro ou endereço"),
                onSubmit = { expanded = true; findCity() },
                tag = "parish_place_field"
            )
            Spacer(Modifier.height(12.dp))
            AppPrimaryCapsule(
                label = str("Misa hoy", "Mass today", "Missa hoje"),
                onClick = {
                    if (expanded) closeMass()
                    else {
                        expanded = true
                        findCity()
                    }
                },
                modifier = Modifier.padding(horizontal = design.spacing.gutter),
                icon = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                tag = "parish_mass_today"
            )
        }

        if (expanded) {
            item(key = "parish_results_header") {
                Column(
                    Modifier.padding(horizontal = design.spacing.gutter, vertical = 12.dp)
                        .testTag("parish_mass_dropdown").semantics { liveRegion = LiveRegionMode.Polite }
                ) {
                    val place = center
                    if (place != null) Text(place.displayName, color = p.textPrimary, style = styles.title3)
                    if (diocese != null) {
                        Text("Arquidiocese de Porto Alegre", color = p.textSecondary, style = styles.footnote)
                    }
                    if (visits.any { it.id.startsWith("osm_") }) {
                        Text("© OpenStreetMap contributors", color = p.textSecondary, style = styles.footnote)
                    }
                    val notice = message
                    if (notice != null) Text(notice, color = p.textSecondary, style = styles.footnote)
                    if (place != null) {
                        AppTextButton(
                            str("Ver mapa", "See map", "Ver mapa"),
                            { showMap = true },
                            Modifier.testTag("parish_results_map"),
                            trailingIcon = Icons.Outlined.Map
                        )
                    }
                }
            }
            items(visits.indices.toList(), key = { visits[it].id }) { index ->
                val visit = visits[index]
                AppGroupedRow(
                    title = visit.name,
                    subtitle = visit.address.ifBlank { null },
                    supportingText = parishTimeLabel(visit, currentLanguage),
                    position = groupPosition(index, visits.size),
                    modifier = Modifier.padding(horizontal = design.spacing.gutter),
                    leadingIcon = AppIcons.pair(AppIconSlot.PARISH).first,
                    onClick = { selected = visit }
                )
            }
            if (center != null || cityError) item(key = "parish_sources") {
                AppTextButton(
                    str("Consultar en MassTimes", "Check on MassTimes", "Consultar no MassTimes"),
                    { openParishLink(context, massTimesMapUrl(center)) },
                    Modifier.padding(horizontal = design.spacing.gutter),
                    trailingIcon = Icons.AutoMirrored.Outlined.OpenInNew
                )
            }
        }

        item(key = "parish_map_actions") {
            Column(Modifier.padding(horizontal = design.spacing.gutter)) {
                Spacer(Modifier.height(design.spacing.sectionGap))
                AppGroupedRow(
                    title = str("Ver mapa de parroquias", "See parish map", "Ver mapa de paróquias"),
                    position = GroupPosition.First,
                    leadingIcon = Icons.Outlined.Map,
                    onClick = { showMap = true; findCity() },
                    tag = "parish_open_map"
                )
                AppGroupedRow(
                    title = str("Parroquias cerca de mí", "Parishes near me", "Paróquias perto de mim"),
                    subtitle = "Google Maps",
                    position = GroupPosition.Last,
                    leadingIcon = AppIcons.pair(AppIconSlot.PARISH).first,
                    onClick = {
                        val church = str("parroquia católica", "catholic church", "igreja católica")
                        val q = Uri.encode(church)
                        val app = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=$q")).setPackage("com.google.android.apps.maps")
                        mapsFailed = runCatching { context.startActivity(app) }.isFailure &&
                            !openParishLink(context, "https://www.google.com/maps/search/?api=1&query=$q")
                    },
                    tag = "gps_nearby_maps_button"
                )
                if (mapsFailed) {
                    Text(str("No se pudo abrir el mapa.", "Could not open the map.", "Não foi possível abrir o mapa."),
                        style = styles.footnote, color = p.textSecondary, modifier = Modifier.testTag("parish_maps_error"))
                }
            }
        }
    }
}

private val hourMinute = DateTimeFormatter.ofPattern("HH:mm")

internal fun parishTimeLabel(visit: ParishVisit, language: AppLanguage): String = when {
    visit.masses.isNotEmpty() -> language.pick3("Misa hoy", "Mass today", "Missa hoje") +
        " · " + visit.masses.joinToString(" · ") { it.format(hourMinute) }
    visit.massSchedule != null -> language.pick3("Horario de misa publicado", "Published Mass schedule", "Horário de missa publicado") + " · " + visit.massSchedule
    visit.publishedServices != null -> language.pick3("Horario de culto", "Worship times", "Horários de culto") + " · " + visit.publishedServices
    else -> language.pick3("Sin horario de misa para hoy", "No Mass time listed for today", "Sem horário de missa para hoje")
}

internal fun openParishLink(context: Context, url: String): Boolean = runCatching {
    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
}.isSuccess

internal fun openParishDirections(context: Context, visit: ParishVisit): Boolean {
    val place = visit.position
    val destination = if (place == null) listOf(visit.name, visit.address).filter(String::isNotBlank).joinToString(", ")
        else "${place.latitude},${place.longitude}"
    val uri = Uri.parse("https://www.google.com/maps/dir/").buildUpon()
        .appendQueryParameter("api", "1").appendQueryParameter("destination", destination).build()
    val browser = Intent(Intent.ACTION_VIEW, uri)
    return listOf(Intent(browser).setPackage("com.google.android.apps.maps"), browser).any { intent ->
        runCatching { context.startActivity(intent) }.isSuccess
    }
}
