package com.example.widget

import android.Manifest
import android.appwidget.AppWidgetManager
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Intent
import android.location.Geocoder
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.location.DeviceLocationProvider
import com.example.data.models.AppLanguage
import com.example.ui.design.AppDetailHeader
import com.example.ui.design.AppListRow
import com.example.ui.design.AppPrimaryButton
import com.example.ui.design.AppSearchField
import com.example.ui.design.AppSecondaryButton
import com.example.ui.design.AppTextButton
import com.example.ui.design.AppToggleRow
import com.example.ui.theme.DesignLanguage
import com.example.ui.theme.SanctaFidesTheme
import kotlinx.coroutines.launch

class ClockWidgetSetupActivity : ComponentActivity() {
    private val id get() = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)

    private fun resultIntent() = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)

    private fun clockProvider(): ComponentName? =
        AppWidgetManager.getInstance(this).getAppWidgetInfo(id)?.provider
            ?.takeIf { provider -> AppWidgets.clockProviders.any { ComponentName(this, it) == provider } }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setResult(RESULT_CANCELED, resultIntent())
        if (clockProvider() == null) {
            finish()
            return
        }

        val weather = ClockWeather(this)
        enableEdgeToEdge()
        setContent {
            val language by produceState(AppLanguage.fromCode("")) { value = AppWidgets.settings(this@ClockWidgetSetupActivity).language }
            SanctaFidesTheme(designLanguage = DesignLanguage.CATHOLIC1.id) {
                WeatherSetup(language, weather) { city, transparent ->
                    clockProvider()?.let { provider ->
                        weather.saveConfiguration(id, city, transparent)
                        sendBroadcast(Intent().setComponent(provider).apply {
                            action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                            putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, intArrayOf(id))
                        })
                        setResult(RESULT_OK, resultIntent())
                    }
                    finish()
                }
            }
        }
    }

    @Composable
    private fun WeatherSetup(language: AppLanguage, weather: ClockWeather, save: (ClockCity?, Boolean) -> Unit) {
        val strings = remember(language) { clockWidgetLanguage(language) }
        val current = remember { weather.city(id) }
        val currentBackground = remember { weather.hasTransparentBackground(id) }
        var transparent by rememberSaveable { mutableStateOf(currentBackground) }
        var query by rememberSaveable { mutableStateOf(current?.name.orEmpty()) }
        var results by remember { mutableStateOf<List<ClockCity>>(emptyList()) }
        var message by remember { mutableStateOf<Int?>(null) }
        var searching by remember { mutableStateOf(false) }
        var locating by remember { mutableStateOf(false) }
        val focus = LocalFocusManager.current
        val scope = rememberCoroutineScope()
        val locationProvider = remember { DeviceLocationProvider(this@ClockWidgetSetupActivity) }

        fun locateCity() {
            val queryBeforeLookup = query
            locating = true
            scope.launch {
                val detected = detectClockCity(this@ClockWidgetSetupActivity, language)
                if (query == queryBeforeLookup) {
                    results = listOfNotNull(detected)
                    message = if (detected == null) R.string.widget_clock_location_unavailable
                        else R.string.widget_clock_location_confirm
                }
                locating = false
            }
        }

        val requestLocation = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) locateCity()
            else message = R.string.widget_clock_location_denied
        }

        Surface(Modifier.fillMaxSize()) {
            Column(Modifier.safeDrawingPadding().verticalScroll(rememberScrollState())) {
                AppDetailHeader(strings.getString(R.string.widget_clock_setup_title))
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AppToggleRow(
                        title = strings.getString(R.string.widget_clock_transparent),
                        checked = transparent,
                        onCheckedChange = { transparent = it }
                    )
                    if (transparent != currentBackground) {
                        AppTextButton(strings.getString(R.string.widget_clock_save_background), onClick = { save(current, transparent) })
                    }
                    Text(strings.getString(R.string.widget_clock_setup_help))
                    if (current != null) Text(strings.getString(R.string.widget_clock_current_city, current.name))
                    AppSearchField(
                        value = query,
                        onValueChange = {
                            query = it
                            results = emptyList()
                            message = null
                        },
                        placeholder = strings.getString(R.string.widget_clock_city_query),
                        modifier = Modifier.fillMaxWidth()
                    )
                    AppPrimaryButton(
                        strings.getString(if (searching) R.string.widget_clock_searching else R.string.widget_clock_search),
                        enabled = query.trim().length >= 2 && !searching && !locating,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            focus.clearFocus()
                            val request = query
                            searching = true
                            results = emptyList()
                            message = null
                            scope.launch {
                                val found = weather.search(request, language)
                                if (query == request) {
                                    results = found.orEmpty()
                                    message = when {
                                        found == null -> R.string.widget_clock_search_error
                                        found.isEmpty() -> R.string.widget_clock_no_cities
                                        else -> null
                                    }
                                }
                                searching = false
                            }
                        }
                    )
                    AppSecondaryButton(
                        strings.getString(if (locating) R.string.widget_clock_locating else R.string.widget_clock_use_location),
                        enabled = !searching && !locating,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            focus.clearFocus()
                            results = emptyList()
                            message = null
                            when {
                                !Geocoder.isPresent() -> message = R.string.widget_clock_location_unavailable
                                locationProvider.hasApproximatePermission() -> locateCity()
                                else -> requestLocation.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                            }
                        }
                    )
                    if (message != null || results.isNotEmpty()) {
                        Column(Modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
                            message?.let { Text(strings.getString(it)) }
                            results.forEach { city ->
                                AppListRow(city.name, subtitle = city.region.ifBlank { null }, onClick = { save(city, transparent) })
                            }
                        }
                    }
                    AppTextButton(
                        strings.getString(if (current == null) R.string.widget_clock_skip_weather else R.string.widget_clock_remove_weather),
                        onClick = { save(null, transparent) }
                    )
                    AppTextButton(strings.getString(R.string.widget_clock_attribution), onClick = {
                        val link = Intent(Intent.ACTION_VIEW, Uri.parse("https://open-meteo.com/"))
                        try {
                            startActivity(link)
                        } catch (_: ActivityNotFoundException) {
                            // No web browser on this device.
                        }
                    })
                }
            }
        }
    }
}
