package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.data.location.DeviceLocationProvider
import com.example.data.location.GeocodedPlace
import com.example.data.location.ParishFinder
import com.example.data.models.AppLanguage
import com.example.ui.components.InAppBrowser
import com.example.ui.components.massTimesMapUrl
import com.example.ui.components.massTimesNearestFirst
import com.example.ui.components.openMassTimesParishDirections
import com.example.ui.design.AppTextButton
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
internal fun ParishMapDialog(
    city: String,
    initialUrl: String?,
    finder: ParishFinder,
    language: AppLanguage,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val scope = rememberCoroutineScope()
    val device = remember(context) { DeviceLocationProvider(context) }
    val fallbackUrl = initialUrl ?: massTimesMapUrl()
    var cityNotFound by remember(city, initialUrl) { mutableStateOf(false) }
    val cityUrl by produceState(fallbackUrl, city, initialUrl) {
        value = fallbackUrl
        if (initialUrl == null && city.isNotBlank()) {
            val place = finder.geocode(city)
            if (place == null) cityNotFound = true
            else value = massTimesMapUrl(place)
        }
    }

    var locationUrl by remember { mutableStateOf<String?>(null) }
    var locating by remember { mutableStateOf(false) }
    var locationMessage by remember { mutableStateOf<String?>(null) }
    val approximateLocation = language.pick3("Mi ubicación aproximada", "My approximate location", "Minha localização aproximada")

    fun centerOnDevice() {
        if (locating) return
        locating = true
        locationMessage = null
        scope.launch {
            val fix = device.currentApproximateLocation()
            if (fix == null) {
                locationMessage = language.pick3(
                    "No pudimos ubicarte. Activa la ubicación o busca una ciudad.",
                    "We couldn’t locate you. Turn on location or search for a city.",
                    "Não conseguimos localizar você. Ative a localização ou busque uma cidade."
                )
            } else {
                // The app may already hold fine permission for another feature.
                val latitude = (fix.latitude * 100).roundToInt() / 100.0
                val longitude = (fix.longitude * 100).roundToInt() / 100.0
                locationUrl = massTimesMapUrl(GeocodedPlace(approximateLocation, latitude, longitude))
            }
            locating = false
        }
    }

    val requestLocation = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) centerOnDevice()
        else locationMessage = language.pick3(
            "Puedes seguir buscando por ciudad.",
            "You can still search by city.",
            "Você pode continuar buscando por cidade."
        )
    }

    val url = massTimesNearestFirst(locationUrl ?: cityUrl)
    val help = when {
        locationMessage != null -> locationMessage.orEmpty()
        cityNotFound && locationUrl == null -> language.pick3(
            "No encontramos esa ciudad. Busca en el mapa o usa tu ubicación.",
            "We couldn’t find that city. Search on the map or use your location.",
            "Não encontramos essa cidade. Busque no mapa ou use sua localização."
        )
        else -> language.pick3(
            "Abre una parroquia y toca su dirección para ver cómo llegar.",
            "Open a parish and tap its address for directions.",
            "Abra uma paróquia e toque no endereço para ver como chegar."
        )
    }
    InAppBrowser(
        url = url,
        onDismiss = onDismiss,
        currentLanguage = language,
        modifier = Modifier.fillMaxSize().testTag("parish_map_dialog"),
        modal = true,
        title = language.pick3("Mapa de parroquias", "Parish map", "Mapa de paróquias"),
        onUserNavigate = { source, link -> openMassTimesParishDirections(context, source, link) },
        headerContent = {
            Column(Modifier.padding(horizontal = design.spacing.gutter, vertical = 4.dp)) {
                AppTextButton(
                    label = if (locating) language.pick3("Buscando tu ubicación…", "Finding your location…", "Buscando sua localização…")
                        else language.pick3("Usar mi ubicación", "Use my location", "Usar minha localização"),
                    onClick = {
                        if (device.hasApproximatePermission()) centerOnDevice()
                        else requestLocation.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                    },
                    enabled = !locating,
                    modifier = Modifier.testTag("parish_map_location"),
                    trailingIcon = Icons.Outlined.MyLocation
                )
                Text(
                    help,
                    style = styles.footnote,
                    color = design.palette.textSecondary,
                    modifier = Modifier.padding(bottom = 6.dp).semantics { liveRegion = LiveRegionMode.Polite }
                )
            }
        }
    )
}
