package com.example.ui.design

import java.util.concurrent.atomic.AtomicInteger

/**
 * Switches and counters for the interface performance work (docs/projects/rendimiento, F2C).
 *
 * Every switch lives in memory only: setting one back to `false` restores the earlier behaviour on
 * the next composition or request, without reinstalling or clearing data. The counters hold numbers
 * only (no paths, texts or names), never leave the device and are read by the tests that prove each
 * cause before and after its change.
 */
object UiPerf {
    /** rememberFirstAsset remembers, for the life of the process, whether a bundled file exists. */
    @Volatile @JvmField var cacheAssetExistence: Boolean = true

    /** The image credits are read from the bundled manifests once per process. */
    @Volatile @JvmField var cacheImageCredits: Boolean = true

    /** The app shell reads save status through derived values, so an ordinary save does not recompose it. */
    @Volatile @JvmField var narrowWriteStatusReads: Boolean = true

    /** When a component asks for another image that is already decoded, it draws it from the first frame. */
    @Volatile @JvmField var cachedOnRequestChange: Boolean = true

    /** Requests for the same bundled image and width share one decode instead of decoding it twice. */
    @Volatile @JvmField var shareDecodes: Boolean = true

    /**
     * The Rosary's quiet preparation never keeps a request for the same image waiting behind a background-priority
     * thread: it skips an image already being decoded, and a request that arrives during its decode raises it back
     * to normal priority. Each per-image lock is dropped once no request holds or awaits it. False: the preparation
     * lowers its priority and waits for the lock like any request, and the locks stay for the process, as first delivered.
     */
    @Volatile @JvmField var quietDecodeYields: Boolean = true

    /** The Rosary prepares the next different painting quietly once the current one is on screen. */
    @Volatile @JvmField var prefetchNextArt: Boolean = true

    /** Wait after the current painting is on screen before preparing the next one, so the step's voice starts first. */
    @Volatile @JvmField var prefetchQuietMillis: Long = 1_500L

    /** Bundled images actually decoded (cache misses that reached BitmapFactory). */
    val assetDecodes = AtomicInteger()

    /** Of those, decodes made by the Rosary's quiet preparation of the next painting. */
    val prefetchDecodes = AtomicInteger()

    /** Bundled files opened only to learn whether they exist. */
    val assetExistenceOpens = AtomicInteger()

    /** `manifest.json` files opened by the image helpers and the image credits. */
    val manifestOpens = AtomicInteger()

    /** Compositions of the app shell (MainApp's own scope). */
    val shellCompositions = AtomicInteger()

    /** Compositions of the slot that hosts the current screen. */
    val screenSlotCompositions = AtomicInteger()

    /** Test hook: called with "path@width" on the decoding thread right before a bundled image is decoded. Null in the app. */
    @Volatile internal var onDecode: ((String) -> Unit)? = null

    /** Test hook: called while composing with the requested path, width and whether its image is shown. Null in the app. */
    @Volatile internal var onAssetComposed: ((String, Int, Boolean) -> Unit)? = null

    internal fun resetCounters() {
        listOf(assetDecodes, prefetchDecodes, assetExistenceOpens, manifestOpens, shellCompositions, screenSlotCompositions)
            .forEach { it.set(0) }
    }
}
