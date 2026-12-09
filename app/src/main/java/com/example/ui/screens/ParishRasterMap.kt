package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.location.GeocodedPlace
import com.example.data.location.ParishPoint
import com.example.data.location.ParishUserAgent
import com.example.data.location.ParishVisit
import com.example.data.models.AppLanguage
import com.example.ui.design.AppGlassIconButton
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles
import kotlin.math.PI
import kotlin.math.asinh
import kotlin.math.floor
import kotlin.math.tan

// Normalized Web Mercator; keep the viewport location stable while changing zoom.
private fun project(point: ParishPoint): Offset {
    val latitude = Math.toRadians(point.latitude.coerceIn(-85.0511, 85.0511))
    return Offset(
        ((point.longitude + 180.0) / 360.0).toFloat(),
        ((1.0 - asinh(tan(latitude)) / PI) / 2.0).toFloat()
    )
}

@Composable
internal fun ParishRasterMap(
    center: GeocodedPlace,
    parishes: List<ParishVisit>,
    showDevice: Boolean,
    selected: String?,
    language: AppLanguage,
    onSelect: (ParishVisit) -> Unit,
    modifier: Modifier = Modifier
) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val density = LocalDensity.current.density
    val origin = remember(center) { project(ParishPoint(center.latitude, center.longitude)) }
    var camera by remember(center) { mutableStateOf(origin) }
    var zoom by remember(center) { mutableIntStateOf(13) }
    var pinch by remember(center) { mutableFloatStateOf(1f) }
    val world = (256 * (1 shl zoom)).toFloat()
    val transform = rememberTransformableState { zoomChange, pan, _ ->
        val newCenter = camera - pan / (world * density)
        camera = Offset(newCenter.x.coerceIn(0f, 1f), newCenter.y.coerceIn(0f, 1f))
        pinch *= zoomChange
        if (pinch > 1.6f || pinch < 0.625f) {
            zoom = (zoom + if (pinch > 1f) 1 else -1).coerceIn(9, 18)
            pinch = 1f
        }
    }

    BoxWithConstraints(
        modifier.clip(RoundedCornerShape(18.dp)).background(Color(0xFFE9E6D8))
            .transformable(transform).testTag("parish_native_map")
    ) {
        val width = maxWidth.value
        val height = maxHeight.value
        val left = camera.x * world - width / 2
        val top = camera.y * world - height / 2
        val side = 1 shl zoom
        val xTiles = floor(left / 256).toInt().coerceAtLeast(0)..floor((left + width) / 256).toInt().coerceAtMost(side - 1)
        val yTiles = floor(top / 256).toInt().coerceAtLeast(0)..floor((top + height) / 256).toInt().coerceAtMost(side - 1)
        val failures = remember(zoom) { mutableStateMapOf<Pair<Int, Int>, Boolean>() }
        Canvas(Modifier.fillMaxSize()) {
            val step = 42.dp.toPx()
            for (line in 0..(size.width / step).toInt()) {
                val x = line * step
                drawLine(Color(0xFFD4D2C2), Offset(x, 0f), Offset(x, size.height))
            }
            for (line in 0..(size.height / step).toInt()) {
                val y = line * step
                drawLine(Color(0xFFD4D2C2), Offset(0f, y), Offset(size.width, y))
            }
        }
        for (x in xTiles) for (y in yTiles) {
            val request = remember(zoom, x, y, context) {
                ImageRequest.Builder(context)
                    .data("https://tile.openstreetmap.org/$zoom/$x/$y.png")
                    .addHeader("User-Agent", ParishUserAgent)
                    .build()
            }
            AsyncImage(
                model = request,
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                onError = { failures[x to y] = true },
                onSuccess = { failures.remove(x to y) },
                modifier = Modifier.offset((x * 256 - left).dp, (y * 256 - top).dp).size(256.dp)
            )
        }

        val deviceX = origin.x * world - left
        val deviceY = origin.y * world - top
        if (showDevice && deviceX in 0f..width && deviceY in 0f..height) {
            Icon(
                Icons.Outlined.MyLocation,
                language.pick3("Tu ubicación aproximada", "Your approximate location", "Sua localização aproximada"),
                tint = Color(0xFF135FAD),
                modifier = Modifier.offset((deviceX - 12).dp, (deviceY - 12).dp).size(24.dp)
            )
        }

        for (parish in parishes) {
            val point = parish.position?.let(::project) ?: continue
            val x = point.x * world - left
            val y = point.y * world - top
            if (x !in 0f..width || y !in 0f..height) continue
            AppGlassIconButton(
                icon = Icons.Outlined.LocationOn,
                contentDescription = parish.name,
                onClick = { onSelect(parish) },
                modifier = Modifier.offset((x - 22).dp, (y - 34).dp),
                tint = if (selected == parish.id) p.accent else p.textPrimary,
                tag = "parish_marker_${parish.id}"
            )
        }

        if (xTiles.any() && yTiles.any() && xTiles.all { x -> yTiles.all { y -> failures[x to y] == true } }) {
            Text(
                language.pick3("Mapa base no disponible", "Basemap unavailable", "Mapa base indisponível"),
                style = styles.footnote, color = p.textPrimary,
                modifier = Modifier.align(Alignment.TopStart).padding(8.dp)
                    .background(p.canvasTop, RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 5.dp)
            )
        }
        Column(
            Modifier.align(Alignment.CenterEnd).padding(end = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AppGlassIconButton(Icons.Outlined.Add, language.pick3("Acercar", "Zoom in", "Ampliar"), { zoom = (zoom + 1).coerceAtMost(18) })
            AppGlassIconButton(Icons.Outlined.Remove, language.pick3("Alejar", "Zoom out", "Reduzir"), { zoom = (zoom - 1).coerceAtLeast(9) })
            AppGlassIconButton(Icons.Outlined.MyLocation, language.pick3("Centrar mapa", "Center map", "Centralizar mapa"), { camera = origin })
        }

        Text(
            "© OpenStreetMap contributors",
            style = styles.footnote,
            color = p.textPrimary,
            modifier = Modifier.align(Alignment.BottomEnd).background(p.canvasTop, RoundedCornerShape(topStart = 8.dp))
                .clickable { runCatching { uriHandler.openUri("https://www.openstreetmap.org/copyright") } }
                .padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
