package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.location.GeocodedPlace
import com.example.data.location.ParishVisit
import com.example.data.models.AppLanguage
import com.example.ui.design.AppDialog
import com.example.ui.design.AppGlassIconButton
import com.example.ui.design.AppPrimaryButton
import com.example.ui.design.AppSearchBar
import com.example.ui.design.AppTextButton
import com.example.ui.design.lumenCanvas
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles

@Composable
internal fun ParishMapDialog(
    center: GeocodedPlace?,
    visits: List<ParishVisit>,
    language: AppLanguage,
    fromDevice: Boolean,
    locating: Boolean,
    status: String?,
    onLocate: () -> Unit,
    initialQuery: String,
    onSearch: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    var selected by remember(center) { mutableStateOf<ParishVisit?>(null) }
    var mapQuery by rememberSaveable { mutableStateOf(initialQuery) }
    fun str(es: String, en: String, pt: String) = language.pick3(es, en, pt)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Column(
            Modifier.fillMaxSize().lumenCanvas().statusBarsPadding().navigationBarsPadding()
                .padding(horizontal = design.spacing.gutter, vertical = 10.dp).testTag("parish_map_dialog"),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AppGlassIconButton(Icons.Rounded.Close, str("Cerrar mapa", "Close map", "Fechar mapa"), onDismiss)
                Text(
                    str("Mapa de parroquias", "Parish map", "Mapa de paróquias"), style = styles.title2,
                    color = p.textPrimary, modifier = Modifier.weight(1f).semantics { heading() }
                )
            }
            AppTextButton(
                label = if (locating) str("Buscando tu ubicación…", "Finding your location…", "Buscando sua localização…")
                    else str("Usar mi ubicación", "Use my location", "Usar minha localização"),
                onClick = onLocate, enabled = !locating, trailingIcon = Icons.Outlined.MyLocation,
                modifier = Modifier.testTag("parish_map_location")
            )
            if (center == null) {
                AppSearchBar(
                    value = mapQuery,
                    onValueChange = { mapQuery = it },
                    placeholder = str("Ciudad o dirección", "City or address", "Cidade ou endereço"),
                    onSubmit = onSearch,
                    tag = "parish_map_city"
                )
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        status ?: str("Busca una ciudad o usa tu ubicación.", "Search for a city or use your location.", "Busque uma cidade ou use sua localização."),
                        style = styles.body, color = p.textSecondary
                    )
                }
            } else {
                Text(center.displayName, style = styles.footnote, color = p.textSecondary)
                ParishRasterMap(
                    center, visits, fromDevice, selected?.id, language,
                    onSelect = { selected = it },
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
                val message = status ?: str(
                    "Toca una parroquia para ver la ficha y cómo llegar.",
                    "Tap a parish for details and directions.",
                    "Toque em uma paróquia para ver os detalhes e como chegar."
                )
                Text(message, style = styles.footnote, color = p.textSecondary,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
            }
        }
    }
    selected?.let { ParishVisitDialog(it, language) { selected = null } }
}

@Composable
internal fun ParishVisitDialog(visit: ParishVisit, language: AppLanguage, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    var error by remember(visit.id) { mutableStateOf(false) }
    fun str(es: String, en: String, pt: String) = language.pick3(es, en, pt)

    AppDialog(
        onDismiss = onDismiss, title = visit.name, tag = "parish_visit_details",
        footer = {
            AppPrimaryButton(str("Cómo llegar", "Directions", "Como chegar"), { error = !openParishDirections(context, visit) })
        }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(parishTimeLabel(visit, language), style = styles.headline, color = design.palette.textPrimary)
            if (visit.address.isNotBlank()) Text(visit.address, style = styles.body, color = design.palette.textSecondary)
            if (visit.phone.isNotBlank()) {
                val number = visit.phone.filter { it.isDigit() || it == '+' }
                AppTextButton(str("Llamar a la parroquia", "Call the parish", "Ligar para a paróquia"),
                    { error = !openParishLink(context, "tel:$number") })
            }
            val source = visit.sourceUrl?.takeIf { it.startsWith("https://") || it.startsWith("http://") }
            if (source != null) {
                AppTextButton(
                    str("Consultar fuente", "See source", "Consultar fonte"),
                    { error = !openParishLink(context, source) }, trailingIcon = Icons.AutoMirrored.Outlined.OpenInNew
                )
            }
            if (error) Text(str("No se pudo abrir el enlace.", "Could not open the link.", "Não foi possível abrir o link."),
                style = styles.footnote, color = design.palette.textSecondary)
        }
    }
}
