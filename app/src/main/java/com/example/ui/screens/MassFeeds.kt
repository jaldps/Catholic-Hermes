package com.example.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import com.example.data.news.*

internal data class MassFeeds(
    val vaticanResult: ReadingsResult?,
    val api: ApiMassReadings?,
    val resolution: MassResolution,
    val waiting: Boolean,
    val apiMissing: Boolean
)

/** Keep the Vatican commentary independent of the selected provider. Load the second
 * source in parallel when it is already known that the weekday needs corroboration. */
@Composable
internal fun rememberMassFeeds(
    selection: MassSelectionKey, calendarMatches: Boolean, requiresSecond: Boolean,
    included: List<MassSection>, store: MassGospelStore?, attempt: Int,
    resolvePassage: ((String) -> String?)?
): MassFeeds = key(selection, attempt) {
    val context = LocalContext.current
    val preview = LocalInspectionMode.current
    val cache = remember(context) { VaticanReadingsCache.forContext(context) }
    val injected = LocalReadingsLoader.current
    val apiLoader = LocalMassApiLoader.current
    val language = selection.language
    val date = selection.isoDate
    val vaticanFeed = remember { store?.vatican ?: RecentMassFeed<ReadingsResult>() }
    val apiFeed = remember { store?.api ?: RecentMassFeed<ApiMassReadings?>() }
    val result by produceState<ReadingsResult?>(null) {
        value = vaticanFeed.load(selection, attempt > 0, {
            it is ReadingsResult.Success && it.readings.isFor(selection) && !it.readings.fromCache
        }) {
            when {
                injected != null -> injected(language, date)
                preview -> ReadingsResult.Failure("preview")
                else -> VaticanGospelFetcher(cache = cache).today(language, date)
            }
        }
    }
    val response = (result as? ReadingsResult.Success)?.readings
    val vatican = response?.takeIf { it.isFor(selection) }
    val primary = remember(response, included, calendarMatches) {
        resolveMass(selection, response, null, included, calendarMatches)
    }
    val canLoad = apiLoader != null || (resolvePassage != null && injected == null && !preview)
    val needApi = canLoad && (selection.preference != MassReadingPreference.VATICAN ||
        (selection.compareWeekday && calendarMatches) ||
        (result != null && (!hasCoreMassReadings(vatican?.sections.orEmpty(), requiresSecond) ||
            vatican?.fromCache == true || primary.rejectedSource)))
    // A completed null distinguishes a failed request from a pending one.
    val apiResult by produceState<Result<ApiMassReadings?>?>(null, needApi) {
        if (needApi && value == null) {
            val loaded = apiFeed.load(selection, attempt > 0, { it != null && it.isFor(selection) && !it.fromCache }) {
                if (apiLoader != null) apiLoader(language, date)
                else MassReadingsApi(cache = cache).load(language, date) { resolvePassage?.invoke(it) }
            }
            value = Result.success(loaded)
        }
    }
    val api = apiResult?.getOrNull()
    val resolution = remember(primary, response, api, included, calendarMatches) {
        if (api == null) primary else resolveMass(selection, response, api, included, calendarMatches)
    }
    val waiting = result == null || (needApi && apiResult == null)
    if (!waiting) SideEffect {
        val resolved = resolution.gospel?.takeUnless { it.origin == MassReadingOrigin.INCLUDED }
        if (resolved != null || store?.read(selection) != null) store?.publish(resolved)
    }
    val validApi = api?.takeIf { it.isFor(selection) }
    MassFeeds(result, validApi, resolution, waiting, needApi && validApi == null)
}
