package com.example.ui.design

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.Dp

/**
 * Something that keeps the person company in the header without belonging to any screen: the lit candle of «Mi
 * oratorio». It stands in the banner's empty sky, moves to the compact bar when the banner scrolls away, and to the
 * rail where a landscape phone has neither. Null when there is nothing to show.
 */
@Stable
class HeaderGuest(
    val banner: @Composable BoxScope.(sky: BannerSky) -> Unit,
    val bar: @Composable () -> Unit,
    val rail: @Composable () -> Unit
)

/** The free part of the banner: from the logo or the back button to the Virgin. [wave] is the foot of the banner at a given x. */
class BannerSky(val start: Dp, val end: Dp, val height: Dp, val wave: (Dp) -> Dp)

val LocalHeaderGuest = compositionLocalOf<HeaderGuest?> { null }

/** One full-screen layer drawn above the header, the dock and the page. [id] outlives a turn of the phone, and with it what the layer had saved: its page, its scroll. */
@Stable
internal class AppLayerEntry(val id: String) { var content by mutableStateOf<@Composable () -> Unit>({}) }

/**
 * Draws [content] above the whole app while composed, in the same window. The page below stays composed, with its
 * voice and its progress, but assistive technology only finds the layer.
 */
@Composable
fun AppLayer(content: @Composable () -> Unit) {
    val chrome = LocalChrome.current ?: return
    val latest by rememberUpdatedState(content)
    val id = rememberSaveable { java.util.UUID.randomUUID().toString() }
    DisposableEffect(chrome) {
        val entry = AppLayerEntry(id).apply { this.content = { latest() } }
        chrome.layers.add(entry)
        onDispose { chrome.layers.remove(entry) }
    }
}

/** What a prayer screen offers to whoever wants to open it by candlelight from outside (the candle's own card). */
val ChromeState.candlelightPrayer: (() -> Unit)? get() = candlelightPrayers.lastOrNull()

@Composable
internal fun AppCandlelightEntry(open: () -> Unit) {
    val chrome = LocalChrome.current ?: return
    val latest by rememberUpdatedState(open)
    DisposableEffect(chrome) {
        val entry: () -> Unit = { latest() }
        chrome.candlelightPrayers.add(entry)
        onDispose { chrome.candlelightPrayers.remove(entry) }
    }
}
