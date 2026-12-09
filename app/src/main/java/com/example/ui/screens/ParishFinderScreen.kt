package com.example.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.location.CityLookupResult
import com.example.data.location.DeviceLocationProvider
import com.example.data.location.DirectoryParish
import com.example.data.location.DirectoryService
import com.example.data.location.GeocodedPlace
import com.example.data.location.ParishDirectory
import com.example.data.location.ParishAvailability
import com.example.data.location.ParishPoint
import com.example.data.location.ParishVisit
import com.example.data.location.parishNameKey
import com.example.data.location.ParishLookupResult
import com.example.data.location.ParishServiceKind
import com.example.data.location.ParishSource
import com.example.data.models.AppLanguage
import com.example.data.repository.CatholicDataRepository
import com.example.ui.components.TextFormat
import com.example.ui.components.rememberClock24Hour
import com.example.ui.design.AppCard
import com.example.ui.design.AppDetailHeader
import com.example.ui.design.AppEdgeToEdge
import com.example.ui.design.AppIconSlot
import com.example.ui.design.AppIcons
import com.example.ui.design.AppListGroup
import com.example.ui.design.AppListRow
import com.example.ui.design.AppPrimaryButton
import com.example.ui.design.AppSearchBar
import com.example.ui.design.AppSecondaryButton
import com.example.ui.design.AppSectionHeader
import com.example.ui.design.AppTextButton
import com.example.ui.design.appDockInset
import com.example.ui.design.rememberFirstAsset
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import kotlin.math.round
import kotlin.math.roundToInt

internal val LocalParishDirectory = staticCompositionLocalOf<ParishDirectory?> { null }

private enum class ParishFilter(val service: ParishServiceKind?, val icon: AppIconSlot) {
    ALL(null, AppIconSlot.PARISH),
    MASS(ParishServiceKind.MASS, AppIconSlot.MASS),
    CONFESSION(ParishServiceKind.CONFESSION, AppIconSlot.CONFESSION),
    ADORATION(ParishServiceKind.ADORATION, AppIconSlot.PRAYERS)
}

private sealed interface ParishSearchState {
    data object Idle : ParishSearchState
    data class Loading(val place: String) : ParishSearchState
    data class ChooseCity(val cities: List<GeocodedPlace>) : ParishSearchState
    data class Located(
        val place: GeocodedPlace,
        val result: ParishLookupResult,
        val osmOnly: Boolean,
        val officialVisits: List<ParishVisit> = emptyList()
    ) : ParishSearchState
    data class CityError(val network: Boolean) : ParishSearchState
    data object LocationUnavailable : ParishSearchState
}

private fun AppLanguage.parishText(es: String, en: String, pt: String): String = when (this) {
    AppLanguage.ES -> es
    AppLanguage.EN -> en
    AppLanguage.PT -> pt
}

private fun ParishFilter.label(language: AppLanguage): String = with(language) {
    when (this@label) {
        ParishFilter.ALL -> parishText("Todas las parroquias", "All parishes", "Todas as paróquias")
        ParishFilter.MASS -> parishText("Misa hoy", "Mass today", "Missa hoje")
        ParishFilter.CONFESSION -> parishText("Confesiones", "Confessions", "Confissões")
        ParishFilter.ADORATION -> parishText("Adoración", "Adoration", "Adoração")
    }
}

/** Native, explicitly initiated search. External apps are used only for individual directions/links. */
@Composable
fun ParishFinderScreen(
    @Suppress("UNUSED_PARAMETER") repository: CatholicDataRepository,
    currentLanguage: AppLanguage
) = ParishFinderContent(currentLanguage)

@Composable
internal fun ParishFinderContent(currentLanguage: AppLanguage) {
    AppEdgeToEdge()
    val context = LocalContext.current
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    val focus = LocalFocusManager.current
    val dock = appDockInset()
    val hero = rememberFirstAsset("heroes/lumen/parishes.jpg", "heroes/church_window_light.jpg")
    val scope = rememberCoroutineScope()
    val injected = LocalParishDirectory.current
    val directory = remember(injected) { injected ?: ParishDirectory() }
    val location = remember(context) { DeviceLocationProvider(context) }
    val now = rememberLifecycleClock().toInstant()
    val is24Hour = rememberClock24Hour()
    var placeQuery by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf(ParishFilter.ALL) }
    var state by remember { mutableStateOf<ParishSearchState>(ParishSearchState.Idle) }
    var request by remember { mutableStateOf<Job?>(null) }
    var waitingPermission by remember { mutableStateOf(false) }
    var showMap by remember { mutableStateOf(false) }
    var selectedOfficial by remember { mutableStateOf<ParishVisit?>(null) }
    val gutter = Modifier.padding(horizontal = design.spacing.gutter)

    fun tr(es: String, en: String, pt: String) = currentLanguage.parishText(es, en, pt)

    suspend fun lookup(place: GeocodedPlace, osmOnly: Boolean = false) {
        state = ParishSearchState.Loading(place.displayName)
        val (result, official) = coroutineScope {
            val official = async { directory.officialCanoas(place, now) }
            directory.find(place, osmOnly = osmOnly) to official.await()
        }
        currentCoroutineContext().ensureActive()
        val global = (result as? ParishLookupResult.Success)?.parishes.orEmpty()
        val visits = official.map { visit ->
            val match = global.singleOrNull { parishNameKey(it.name) == parishNameKey(visit.name) }
            visit.copy(position = visit.position ?: match?.let { ParishPoint(it.latitude, it.longitude) })
        }
        state = ParishSearchState.Located(place, result, osmOnly, visits)
    }

    fun startPlace(place: GeocodedPlace, osmOnly: Boolean = false) {
        focus.clearFocus()
        request?.cancel()
        waitingPermission = false
        request = scope.launch { lookup(place, osmOnly) }
    }

    fun startCity() {
        focus.clearFocus()
        request?.cancel()
        waitingPermission = false
        val query = placeQuery.trim()
        if (query.length < 2) {
            state = ParishSearchState.Idle
            return
        }
        request = scope.launch {
            state = ParishSearchState.Loading(query)
            val result = directory.searchCities(query, currentLanguage)
            currentCoroutineContext().ensureActive()
            when (result) {
                is CityLookupResult.Success -> {
                    if (result.cities.size == 1) lookup(result.cities.single())
                    else state = ParishSearchState.ChooseCity(result.cities)
                }
                CityLookupResult.Empty -> state = ParishSearchState.CityError(false)
                CityLookupResult.Failure -> state = ParishSearchState.CityError(true)
            }
        }
    }

    fun startNear() {
        request?.cancel()
        waitingPermission = false
        request = scope.launch {
            val label = tr("Tu zona aproximada", "Your approximate area", "Sua região aproximada")
            state = ParishSearchState.Loading(label)
            val fix = location.currentApproximateLocation()
            currentCoroutineContext().ensureActive()
            if (fix == null) state = ParishSearchState.LocationUnavailable
            else lookup(GeocodedPlace(label, round(fix.latitude * 100) / 100, round(fix.longitude * 100) / 100, approximate = true))
        }
    }

    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (waitingPermission) {
            waitingPermission = false
            if (granted) startNear() else state = ParishSearchState.LocationUnavailable
        }
    }
    fun requestNear() {
        focus.clearFocus()
        if (location.hasApproximatePermission()) startNear()
        else {
            waitingPermission = true
            permission.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
    }
    val busy = state is ParishSearchState.Loading
    val listState = rememberLazyListState()
    LaunchedEffect(state, filter) {
        if (state !is ParishSearchState.Idle && state !is ParishSearchState.Loading) {
            listState.scrollToItem(3)
        }
    }

    if (showMap) {
        val located = state as? ParishSearchState.Located
        val global = (located?.result as? ParishLookupResult.Success)?.parishes.orEmpty()
        val local = located?.officialVisits.orEmpty()
        val officialNames = local.filter { it.position != null }.map { parishNameKey(it.name) }.toSet()
        val visits = local + global.filter { parishNameKey(it.name) !in officialNames }
            .map { it.toMapVisit(now) }
        ParishMapDialog(
            center = located?.place,
            visits = visits,
            language = currentLanguage,
            fromDevice = located?.place?.approximate == true,
            locating = busy,
            status = if (busy) tr("Buscando parroquias…", "Finding parishes…", "Buscando paróquias…") else null,
            onLocate = { showMap = false; requestNear() },
            initialQuery = placeQuery,
            onSearch = { showMap = false; placeQuery = it; startCity() },
            onDismiss = { showMap = false }
        )
    }
    selectedOfficial?.let { ParishVisitDialog(it, currentLanguage) { selectedOfficial = null } }

    LazyColumn(
        Modifier.fillMaxSize().testTag("parish_finder_screen"),
        state = listState,
        contentPadding = PaddingValues(bottom = dock + 24.dp)
    ) {
        item(key = "parish_header") {
            AppDetailHeader(
                title = tr("Parroquias", "Parishes", "Paróquias"),
                assetPath = hero,
                meta = tr("Encuentra una iglesia católica y consulta sus horarios.", "Find a Catholic church and its published times.", "Encontre uma igreja católica e consulte os horários."),
                root = true
            )
            Spacer(Modifier.height(12.dp))
        }
        item(key = "parish_search") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                AppSearchBar(
                    value = placeQuery,
                    onValueChange = {
                        placeQuery = it
                        waitingPermission = false
                        request?.cancel()
                        state = ParishSearchState.Idle
                    },
                    placeholder = tr("Ciudad", "City", "Cidade"),
                    onSubmit = { startCity() },
                    tag = "parish_place_field"
                )
                AppPrimaryButton(
                    label = tr("Buscar parroquias", "Find parishes", "Buscar paróquias"),
                    onClick = { startCity() },
                    enabled = placeQuery.trim().length >= 2 && !busy,
                    modifier = gutter.fillMaxWidth().testTag("parish_search_button")
                )
                AppSecondaryButton(
                    label = tr("Parroquias cerca de mí", "Parishes near me", "Paróquias perto de mim"),
                    onClick = { requestNear() },
                    enabled = !busy && !waitingPermission,
                    leadingIcon = AppIcons.pair(AppIconSlot.PARISH).first,
                    modifier = gutter.fillMaxWidth().testTag("gps_nearby_maps_button")
                )
                AppTextButton(tr("Ver mapa de parroquias", "See parish map", "Ver mapa de paróquias"),
                    onClick = { focus.clearFocus(); showMap = true },
                    modifier = gutter.testTag("parish_open_map"),
                    trailingIcon = Icons.Outlined.Map)
                Text(tr("Escribe la ciudad; puedes añadir región y país completos separados por comas. La búsqueda comparte la ciudad o ubicación aproximada con los proveedores de datos.", "Enter a city; you can add the full region and country separated by commas. The search shares the city or approximate location with data providers.", "Digite a cidade; pode incluir região e país por extenso, separados por vírgulas. A busca compartilha a cidade ou localização aproximada com os provedores de dados."),
                    color = p.textSecondary, style = styles.footnote, modifier = gutter)
            }
        }
        item(key = "parish_filters") {
            Spacer(Modifier.height(design.spacing.sectionGap))
            AppListGroup(Modifier.testTag("parish_quick_chips")) {
                ParishFilter.entries.forEach { option ->
                    AppListRow(
                        title = option.label(currentLanguage),
                        leadingIcon = AppIcons.pair(option.icon).first,
                        selected = option == filter,
                        showsNavigationAffordance = false,
                        onClick = {
                            filter = option
                            if (state is ParishSearchState.Idle && placeQuery.trim().length >= 2) startCity()
                        },
                        modifier = Modifier.testTag("parish_filter_" + option.name.lowercase(Locale.ROOT))
                    )
                }
            }
        }
        when (val current = state) {
            ParishSearchState.Idle -> item("search_hint") {
                Spacer(Modifier.height(16.dp))
                Text(tr("Escribe una ciudad para ver resultados aquí, sin abrir el navegador.", "Enter a city to see results here, without opening the browser.", "Digite uma cidade para ver os resultados aqui, sem abrir o navegador."),
                    style = styles.footnote, color = p.textSecondary, modifier = gutter)
            }
            is ParishSearchState.Loading -> item("search_loading") {
                Column(gutter.fillMaxWidth().padding(vertical = 16.dp).testTag("parish_loading")) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (!design.reduceMotion && !androidx.compose.ui.platform.LocalInspectionMode.current)
                            CircularProgressIndicator(Modifier.size(24.dp), color = p.accent, strokeWidth = 2.dp)
                        Text(tr("Buscando", "Searching", "Buscando") + " · " + current.place, style = styles.body, color = p.textPrimary)
                    }
                    AppTextButton(tr("Cancelar búsqueda", "Cancel search", "Cancelar busca"), {
                        request?.cancel()
                        state = ParishSearchState.Idle
                    }, Modifier.testTag("parish_cancel_search"))
                }
            }
            is ParishSearchState.ChooseCity -> {
                item("choose_city") {
                    AppSectionHeader(tr("Elige la ciudad", "Choose the city", "Escolha a cidade"),
                        tr("Hay varios lugares con ese nombre.", "Several places match that name.", "Há vários lugares com esse nome."))
                }
                items(current.cities, key = { "${it.latitude},${it.longitude},${it.displayName}" }) { city ->
                    AppListGroup {
                        AppListRow(city.displayName, onClick = { startPlace(city) },
                            modifier = Modifier.testTag("parish_city_" + current.cities.indexOf(city)))
                    }
                }
            }
            is ParishSearchState.CityError -> item("city_error") {
                ParishMessage(
                    if (current.network) tr("No se pudo buscar la ciudad.", "City search is unavailable.", "Não foi possível buscar a cidade.")
                    else tr("No encontramos esa ciudad. Prueba el nombre de la ciudad sin abreviaturas.", "City not found. Try its name without abbreviations.", "Cidade não encontrada. Tente o nome sem abreviações."),
                    "parish_city_error"
                )
            }
            ParishSearchState.LocationUnavailable -> item("location_error") {
                ParishMessage(tr("No hay ubicación disponible. Escribe una ciudad para continuar.", "Location is unavailable. Enter a city to continue.", "Localização indisponível. Digite uma cidade para continuar."), "parish_location_error")
            }
            is ParishSearchState.Located -> {
                item("results_header") {
                    Spacer(Modifier.height(design.spacing.sectionGap))
                    AppSectionHeader(filter.label(currentLanguage), current.place.displayName,
                        Modifier.testTag("parish_results_header"))
                    Text(tr("Radio de 10 km. Hasta 60 resultados de Ember o 120 de OpenStreetMap. Horarios locales, sujetos a cambios; confirma con la parroquia.", "10 km radius. Up to 60 Ember or 120 OpenStreetMap results. Local times may change; confirm with the parish.", "Raio de 10 km. Até 60 resultados do Ember ou 120 do OpenStreetMap. Horários locais podem mudar; confirme com a paróquia."),
                        style = styles.footnote, color = p.textSecondary, modifier = gutter)
                    AppTextButton(tr("Cambiar ciudad o filtro", "Change city or filter", "Alterar cidade ou filtro"),
                        { scope.launch { listState.scrollToItem(1) } }, gutter)
                    AppTextButton(tr("Ver mapa", "See map", "Ver mapa"), { showMap = true },
                        gutter.testTag("parish_results_map"), trailingIcon = Icons.Outlined.Map)
                }
                if (current.officialVisits.isNotEmpty() && filter in setOf(ParishFilter.ALL, ParishFilter.MASS)) {
                    item("official_canoas_header") {
                        AppSectionHeader("Arquidiocese de Porto Alegre",
                            tr("Horarios de su directorio oficial", "Schedules from its official directory", "Horários de seu diretório oficial"))
                    }
                    items(current.officialVisits, key = { "official_" + it.id }) { visit ->
                        AppListGroup {
                            AppListRow(title = visit.name,
                                subtitle = listOf(parishTimeLabel(visit, currentLanguage), visit.address)
                                    .filter(String::isNotBlank).joinToString("\n"),
                                leadingIcon = AppIcons.pair(AppIconSlot.PARISH).first,
                                onClick = { selectedOfficial = visit })
                        }
                    }
                }
                when (val result = current.result) {
                    is ParishLookupResult.Success -> {
                        val kind = filter.service
                        val rows = result.parishes.sortedBy { it.distanceKm }
                        item("results_count") {
                            Text("${rows.size} " + tr("iglesias encontradas", "churches found", "igrejas encontradas"), style = styles.footnote,
                                color = p.textSecondary, modifier = gutter.padding(vertical = 8.dp).testTag("parish_result_count"))
                            if (rows.firstOrNull()?.source == ParishSource.OSM)
                                Text(tr("OpenStreetMap: los horarios pueden faltar.", "OpenStreetMap: schedules may be missing.", "OpenStreetMap: alguns horários podem faltar."),
                                    style = styles.footnote, color = p.textSecondary, modifier = gutter)
                        }
                        if (kind == null) {
                            items(rows, key = { it.id }) { parish ->
                                ParishDirectoryCard(parish, filter, currentLanguage, now, is24Hour)
                            }
                        } else {
                            ParishAvailability.entries.forEach { availability ->
                                val group = rows.filter { it.availability(kind, now) == availability }
                                if (group.isNotEmpty()) {
                                    item("availability_" + availability.name) {
                                        val title = when (availability) {
                                            ParishAvailability.USUAL_TODAY -> tr("Horario habitual hoy", "Usual schedule today", "Horário habitual hoje")
                                            ParishAvailability.OTHER_CELEBRATION -> tr("Celebración distinta o por confirmar", "Other or unconfirmed celebration", "Outra celebração ou a confirmar")
                                            ParishAvailability.UNCONFIRMED -> tr("Otras iglesias · sin horario de hoy confirmado", "Other churches · no confirmed time today", "Outras igrejas · sem horário confirmado hoje")
                                        }
                                        AppSectionHeader(title, "${group.size}")
                                    }
                                    items(group, key = { it.id }) { parish ->
                                        ParishDirectoryCard(parish, filter, currentLanguage, now, is24Hour)
                                    }
                                }
                            }
                        }
                        item("alternative_source") {
                            val fromOsm = rows.firstOrNull()?.source == ParishSource.OSM
                            AppSecondaryButton(
                                label = if (fromOsm) tr("Reintentar horarios en Ember", "Retry Ember schedules", "Tentar horários no Ember novamente")
                                else tr("Consultar OpenStreetMap", "Search OpenStreetMap", "Consultar OpenStreetMap"),
                                onClick = { startPlace(current.place, osmOnly = !fromOsm) },
                                modifier = gutter.fillMaxWidth().padding(top = 12.dp).testTag("parish_alternative_source")
                            )
                        }
                    }
                    is ParishLookupResult.Empty -> item("empty_results") {
                        ParishMessage(tr("No encontramos iglesias en esta fuente y zona. Prueba una ciudad cercana.", "No churches found in this source and area. Try a nearby city.", "Não encontramos igrejas nesta fonte e região. Tente uma cidade próxima."), "parish_empty")
                        if (current.osmOnly) AppTextButton(tr("Buscar en Ember", "Search Ember", "Buscar no Ember"),
                            { startPlace(current.place) }, gutter)
                    }
                    is ParishLookupResult.Failure -> item("lookup_error") {
                        ParishMessage(tr("El servicio de búsqueda no responde. Comprueba tu conexión e inténtalo de nuevo.", "The search service is unavailable. Check your connection and try again.", "O serviço de busca não respondeu. Verifique a conexão e tente novamente."), "parish_lookup_error")
                        AppSecondaryButton(tr("Reintentar", "Retry", "Tentar novamente"),
                            { startPlace(current.place, current.osmOnly) }, modifier = gutter.fillMaxWidth().testTag("parish_retry"))
                    }
                }
            }
        }
        item("parish_sources") {
            Spacer(Modifier.height(16.dp))
            Text(tr("Datos de horarios: Ember. Iglesias: © colaboradores de OpenStreetMap. Ciudades: GeoNames vía Open-Meteo.",
                "Schedule data: Ember. Churches: © OpenStreetMap contributors. Cities: GeoNames via Open-Meteo.",
                "Horários: Ember. Igrejas: © colaboradores do OpenStreetMap. Cidades: GeoNames via Open-Meteo."),
                style = styles.footnote, color = p.textSecondary, modifier = gutter)
            AppTextButton("Ember", { context.openExternalParishLink("https://ember.dpgu.me/app/") }, gutter,
                trailingIcon = Icons.AutoMirrored.Outlined.OpenInNew)
            AppTextButton("OpenStreetMap · ODbL", { context.openExternalParishLink("https://www.openstreetmap.org/copyright") }, gutter,
                trailingIcon = Icons.AutoMirrored.Outlined.OpenInNew)
            AppTextButton("GeoNames / Open-Meteo", { context.openExternalParishLink("https://open-meteo.com/en/docs/geocoding-api") }, gutter,
                trailingIcon = Icons.AutoMirrored.Outlined.OpenInNew)
        }
    }
}

@Composable
private fun ParishMessage(message: String, tag: String) {
    val design = LocalAppDesign.current
    AppCard(Modifier.padding(horizontal = design.spacing.gutter, vertical = 12.dp).fillMaxWidth().testTag(tag)) {
        Text(message, color = design.palette.textPrimary, style = LocalAppTextStyles.current.body)
    }
}

@Composable
private fun ParishDirectoryCard(
    parish: DirectoryParish,
    filter: ParishFilter,
    language: AppLanguage,
    now: Instant,
    is24Hour: Boolean
) {
    val context = LocalContext.current
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    var mapUnavailable by remember(parish.id) { mutableStateOf(false) }
    fun tr(es: String, en: String, pt: String) = language.parishText(es, en, pt)
    val address = listOf(parish.address, parish.city, parish.region, parish.country)
        .filter(String::isNotBlank).distinct().joinToString(", ")
    val distance = if (parish.distanceKm < 1) "${(parish.distanceKm * 1000).roundToInt()} m"
    else String.format(Locale.forLanguageTag(language.code), "%.1f km", parish.distanceKm)
    val serviceKinds = filter.service?.let { listOf(it) } ?: listOf(ParishServiceKind.MASS,
        ParishServiceKind.CONFESSION, ParishServiceKind.ADORATION)
    AppCard(Modifier.padding(horizontal = design.spacing.gutter, vertical = 6.dp)
        .fillMaxWidth().testTag("parish_result_" + parish.id)) {
        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(parish.name, style = styles.headline, color = p.textPrimary)
            Text(distance + " · " + tr("desde el punto buscado", "from the search point", "do ponto de busca"), style = styles.footnote, color = p.textSecondary)
            if (address.isNotBlank()) Text(address, style = styles.body, color = p.textSecondary)
            serviceKinds.forEach { kind ->
                val known = parish.today(kind, now)
                val raw = parish.publishedTimes(kind)
                val hasRules = parish.services.any { it.kind == kind }
                val show = filter.service != null || kind == ParishServiceKind.MASS || raw.isNotBlank() || hasRules
                if (show) {
                    val title = when (kind) {
                        ParishServiceKind.MASS -> tr("Misa", "Mass", "Missa")
                        ParishServiceKind.CONFESSION -> tr("Confesiones", "Confessions", "Confissões")
                        ParishServiceKind.ADORATION -> tr("Adoración", "Adoration", "Adoração")
                    }
                    Text(title, style = styles.subhead, color = p.textPrimary)
                    if (known.isNotEmpty()) {
                        val date = parish.localDate(now)?.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
                            .withLocale(Locale.forLanguageTag(language.code))).orEmpty()
                        Text(tr("Horario habitual de hoy", "Usual times today", "Horário habitual de hoje") + " · " + date,
                            style = styles.footnote, color = p.textSecondary)
                        known.forEach { service ->
                            Text(serviceLine(service, language, is24Hour), style = styles.body, color = p.textPrimary,
                                modifier = Modifier.testTag("parish_today_time"))
                        }
                    } else {
                        Text(tr("Sin horario confirmado para hoy.", "No confirmed time for today.", "Sem horário confirmado para hoje."),
                            style = styles.footnote, color = p.textSecondary)
                    }
                    if (raw.isNotBlank()) {
                        Text(tr("Horario publicado", "Published schedule", "Horário publicado"), style = styles.footnote, color = p.textSecondary)
                        Text(raw, style = styles.body, color = p.textPrimary)
                    }
                    if (hasRules && parish.localDate(now)?.let { date ->
                            parish.services.any { it.kind == kind && it.occursOn(date) == null }
                        } == true) {
                        Text(tr("Hay horarios especiales; consulta la fuente.", "Special schedules apply; check the source.", "Há horários especiais; consulte a fonte."),
                            style = styles.footnote, color = p.textSecondary)
                    }
                }
            }
            if (parish.seasonalTimes.isNotBlank()) {
                Text(tr("Horarios especiales", "Special schedules", "Horários especiais"), style = styles.subhead, color = p.textPrimary)
                Text(parish.seasonalTimes, style = styles.body, color = p.textPrimary)
            }
            if (parish.generalServices.isNotBlank()) {
                Text(tr("Celebraciones (tipo no especificado)", "Services (type not specified)", "Celebrações (tipo não especificado)"),
                    style = styles.footnote, color = p.textSecondary)
                Text(parish.generalServices, style = styles.body, color = p.textPrimary)
            }
            if (parish.note.isNotBlank()) Text(parish.note, style = styles.footnote, color = p.textSecondary)
            if (parish.lastVerified.isNotBlank())
                Text(tr("Última comprobación registrada", "Last recorded verification", "Última verificação registrada") + ": " + parish.lastVerified,
                    style = styles.footnote, color = p.textSecondary)
            else Text(tr("Fecha de verificación no disponible.", "Verification date unavailable.", "Data de verificação indisponível."),
                style = styles.footnote, color = p.textSecondary)
            AppTextButton(
                tr("Cómo llegar · mapa externo", "Directions · external map", "Como chegar · mapa externo"),
                onClick = {
                    val target = "${parish.latitude},${parish.longitude}"
                    mapUnavailable = !runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("geo:$target?q=$target(${Uri.encode(parish.name)})")))
                    }.isSuccess
                },
                modifier = Modifier.testTag("parish_directions"),
                trailingIcon = Icons.AutoMirrored.Outlined.OpenInNew
            )
            if (mapUnavailable) {
                Text(tr("No hay una app de mapas disponible. Puedes copiar la dirección.", "No maps app is available. You can copy the address.", "Nenhum app de mapas disponível. Você pode copiar o endereço."),
                    style = styles.footnote, color = p.textSecondary, modifier = Modifier.testTag("parish_maps_error"))
                AppTextButton(tr("Copiar dirección", "Copy address", "Copiar endereço"), {
                    val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    manager?.setPrimaryClip(ClipData.newPlainText(parish.name,
                        listOf(parish.name, address, "${parish.latitude}, ${parish.longitude}").filter(String::isNotBlank).joinToString("\n")))
                })
            }
            if (parish.phone.isNotBlank()) AppTextButton(
                tr("Llamar", "Call", "Ligar") + " · " + parish.phone, {
                    runCatching { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", parish.phone, null))) }
                        .onFailure { Toast.makeText(context, parish.phone, Toast.LENGTH_LONG).show() }
                })
            if (parish.website.startsWith("https://") || parish.website.startsWith("http://")) AppTextButton(
                tr("Sitio de la parroquia", "Parish website", "Site da paróquia"), { context.openExternalParishLink(parish.website) },
                trailingIcon = Icons.AutoMirrored.Outlined.OpenInNew)
            AppTextButton(
                if (parish.source == ParishSource.EMBER) tr("Fuente y correcciones · Ember", "Source and corrections · Ember", "Fonte e correções · Ember")
                else "© OpenStreetMap",
                { context.openExternalParishLink(parish.sourceUrl) },
                trailingIcon = Icons.AutoMirrored.Outlined.OpenInNew,
                modifier = Modifier.testTag("parish_source_link")
            )
        }
    }
}

private fun serviceLine(service: DirectoryService, language: AppLanguage, is24Hour: Boolean): String {
    fun clock(time: java.time.LocalTime) = TextFormat.clock(time.hour, time.minute, language, is24Hour)
    val warning = when (service.wordCelebration) {
        "" -> ""
        "always" -> language.parishText("Celebración de la Palabra (no Misa)", "Celebration of the Word (not Mass)", "Celebração da Palavra (não é Missa)")
        "sometimes" -> language.parishText("Misa o Celebración de la Palabra; confirma", "Mass or Celebration of the Word; confirm", "Missa ou Celebração da Palavra; confirme")
        else -> language.parishText("Tipo de celebración por confirmar", "Celebration type unconfirmed", "Tipo de celebração a confirmar")
    }
    val time = clock(service.start) + (service.end?.let { "–" + clock(it) } ?: "")
    return listOf(time, warning, service.note).filter(String::isNotBlank).joinToString(" · ")
}

private fun Context.openExternalParishLink(url: String) {
    val uri = Uri.parse(url)
    if (uri.scheme !in setOf("https", "http") || uri.host.isNullOrBlank()) return
    runCatching { startActivity(Intent(Intent.ACTION_VIEW, uri).addCategory(Intent.CATEGORY_BROWSABLE)) }
        .onFailure { Toast.makeText(this, url, Toast.LENGTH_LONG).show() }
}

private fun DirectoryParish.toMapVisit(now: Instant): ParishVisit = ParishVisit(
    id = id,
    name = name,
    address = listOf(address, city, region, country).filter(String::isNotBlank).distinct().joinToString(", "),
    phone = phone,
    position = ParishPoint(latitude, longitude),
    masses = today(ParishServiceKind.MASS, now).filter { it.wordCelebration.isBlank() }.map { it.start },
    publishedServices = generalServices.ifBlank { null },
    sourceUrl = sourceUrl,
    massSchedule = massTimes.ifBlank { null }
)

internal fun parishTimeLabel(visit: ParishVisit, language: AppLanguage): String = when {
    visit.masses.isNotEmpty() -> language.parishText("Horario habitual de Misa hoy", "Usual Mass times today", "Horário habitual de Missa hoje") +
        " · " + visit.masses.joinToString(" · ") { it.format(DateTimeFormatter.ofPattern("HH:mm")) }
    visit.massSchedule != null -> language.parishText("Horario de Misa publicado", "Published Mass schedule", "Horário de Missa publicado") + " · " + visit.massSchedule
    visit.publishedServices != null -> language.parishText("Horario de culto", "Worship times", "Horários de culto") + " · " + visit.publishedServices
    else -> language.parishText("Sin horario de Misa confirmado para hoy", "No confirmed Mass time today", "Sem horário de Missa confirmado para hoje")
}

internal fun openParishLink(context: Context, url: String): Boolean = runCatching {
    val uri = Uri.parse(url)
    if (uri.scheme == "tel") context.startActivity(Intent(Intent.ACTION_DIAL, uri))
    else {
        require(uri.scheme in setOf("https", "http") && !uri.host.isNullOrBlank())
        context.startActivity(Intent(Intent.ACTION_VIEW, uri).addCategory(Intent.CATEGORY_BROWSABLE))
    }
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
