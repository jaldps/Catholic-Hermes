package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.models.AppLanguage
import com.example.data.repository.CatholicDataRepository
import com.example.ui.design.AppIconSlot
import com.example.ui.design.AppIcons
import com.example.ui.design.AppGroupedRow
import com.example.ui.design.AppDetailHeader
import com.example.ui.design.AppEdgeToEdge
import com.example.ui.design.AppPrimaryCapsule
import com.example.ui.design.AppSearchBar
import com.example.ui.design.appDockInset
import com.example.ui.design.rememberFirstAsset
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles

/** Hand parish searches to a maps app with a web fallback. */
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

    var placeQuery by rememberSaveable { mutableStateOf("") }
    var failed by remember { mutableStateOf(false) }

    fun strings(es: String, en: String, pt: String) = when (currentLanguage) {
        AppLanguage.ES -> es
        AppLanguage.EN -> en
        AppLanguage.PT -> pt
    }

    val openMapsLabel = strings("Abrir en una app de mapas", "Open in a maps app", "Abrir em um app de mapas")
    fun openMaps(what: String, place: String) {
        val text = if (place.isBlank()) what else "$what $place"
        val q = Uri.encode(text)
        val geo = Uri.parse("geo:0,0?q=$q")
        val attempts = listOf(
            Intent(Intent.ACTION_VIEW, geo).setPackage("com.google.android.apps.maps"),
            Intent(Intent.ACTION_VIEW, geo),
            Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/$q"))
        )
        failed = attempts.none { intent -> runCatching { context.startActivity(intent) }.isSuccess }
    }

    val parishQuery = strings("parroquia católica", "catholic church", "igreja católica")
    val quick = listOf(
        Triple(
            strings("Misa hoy", "Mass today", "Missa hoje"), AppIconSlot.MASS,
            strings("misa católica hoy", "catholic mass today", "missa católica hoje")
        ),
        Triple(
            strings("Confesiones", "Confessions", "Confissões"), AppIconSlot.CONFESSION,
            strings("confesiones iglesia católica", "catholic church confession", "confissões igreja católica")
        ),
        Triple(
            strings("Adoración", "Adoration", "Adoração"), AppIconSlot.PRAYERS,
            strings("adoración eucarística", "eucharistic adoration", "adoração eucarística")
        )
    )

    LazyColumn(
        Modifier.fillMaxSize().testTag("parish_finder_screen"),
        contentPadding = PaddingValues(bottom = dock + 24.dp)
    ) {
        item(key = "parish_header") {
            AppDetailHeader(
                title = strings("Parroquias", "Parishes", "Paróquias"),
                assetPath = hero,
                meta = strings(
                    "Confirma los horarios actuales de misa y confesión con la parroquia.",
                    "Confirm current Mass and Confession times with the parish.",
                    "Confirme os horários atuais de missa e confissão com a paróquia."
                ),
                root = true
            )
            Spacer(Modifier.height(12.dp))
        }
        item(key = "parish_search") {
            Column {
                AppSearchBar(
                    value = placeQuery,
                    onValueChange = { placeQuery = it; failed = false },
                    placeholder = strings(
                        "Ciudad, barrio o dirección",
                        "City, neighbourhood or address",
                        "Cidade, bairro ou endereço"
                    ),
                    onSubmit = { focus.clearFocus(); openMaps(parishQuery, placeQuery.trim()) },
                    tag = "parish_place_field"
                )
                Spacer(Modifier.height(12.dp))
                AppPrimaryCapsule(
                    label = strings("Parroquias cerca de mí", "Parishes near me", "Paróquias perto de mim"),
                    onClick = { focus.clearFocus(); openMaps(parishQuery, "") },
                    modifier = Modifier.padding(horizontal = design.spacing.gutter),
                    icon = AppIcons.pair(AppIconSlot.PARISH).first,
                    tag = "gps_nearby_maps_button"
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    Modifier.padding(horizontal = design.spacing.gutter + 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.AutoMirrored.Outlined.OpenInNew, null, tint = p.textSecondary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        strings("Se abre en una app de mapas", "Opens in a maps app", "Abre em um app de mapas"),
                        style = styles.footnote,
                        color = p.textSecondary
                    )
                }
                if (failed) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        strings("No se pudo abrir el mapa.", "Could not open the map.", "Não foi possível abrir o mapa."),
                        style = styles.footnote,
                        color = p.textSecondary,
                        modifier = Modifier.padding(horizontal = design.spacing.gutter + 4.dp).testTag("parish_maps_error")
                    )
                }
                Spacer(Modifier.height(design.spacing.sectionGap))
                Column(Modifier.testTag("parish_quick_chips")) {
                    quick.forEachIndexed { index, (label, slot, query) ->
                        AppGroupedRow(
                            title = label,
                            position = groupPosition(index, quick.size),
                            leadingIcon = AppIcons.pair(slot).first,
                            onClick = { focus.clearFocus(); openMaps(query, placeQuery.trim()) },
                            clickLabel = openMapsLabel,
                            trailing = {
                                Icon(
                                    Icons.AutoMirrored.Outlined.OpenInNew,
                                    contentDescription = null,
                                    tint = p.textSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}
