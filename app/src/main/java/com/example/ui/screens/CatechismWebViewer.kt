package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.net.http.SslError
import android.os.Build
import android.view.ContextThemeWrapper
import android.webkit.CookieManager
import android.webkit.SslErrorHandler
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.webkit.WebSettingsCompat
import androidx.webkit.WebViewFeature
import com.example.R
import com.example.data.bookmarks.ReadingReference
import com.example.data.diagnostics.AppLog
import com.example.data.diagnostics.CatechismStyleFailure
import com.example.data.models.AppLanguage
import com.example.data.repository.CatechismSourceCatalog
import com.example.data.repository.CatechismStructure
import com.example.data.repository.CatechismWebPolicy
import com.example.ui.design.AppActionBarItem
import com.example.ui.design.AppDetailHeader
import com.example.ui.design.AppEmptyState
import com.example.ui.design.AppHideTabBar
import com.example.ui.design.AppInlineTitle
import com.example.ui.design.AppPrimaryCapsule
import com.example.ui.design.AppReadingBar
import com.example.ui.design.AppSecondaryCapsule
import com.example.ui.design.appDockInset
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles
import java.io.ByteArrayInputStream
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import org.json.JSONObject

private fun AppLanguage.viewerText(es: String, en: String, pt: String) = when (this) {
    AppLanguage.ES -> es
    AppLanguage.EN -> en
    AppLanguage.PT -> pt
}

internal fun openCatechismBrowser(context: Context, url: String) {
    if (!CatechismWebPolicy.isBrowserLink(url)) return
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
}

private enum class ViewerFailure { OFFLINE, PAGE }
private const val STYLE_EVAL_TIMEOUT_MS = 2_500L

private fun darkeningSupported(): Boolean = runCatching {
    WebViewFeature.isFeatureSupported(WebViewFeature.ALGORITHMIC_DARKENING)
}.getOrDefault(false)

@Suppress("DEPRECATION")
private fun setCatechismBaseDarkening(settings: WebSettings, night: Boolean) {
    runCatching {
        if (darkeningSupported()) {
            WebSettingsCompat.setAlgorithmicDarkeningAllowed(settings, night)
        } else if (Build.VERSION.SDK_INT < 33 && WebViewFeature.isFeatureSupported(WebViewFeature.FORCE_DARK)) {
            // FORCE_DARK may be ignored at targetSdk 36: retain the fallback warning.
            WebSettingsCompat.setForceDark(settings, if (night) WebSettingsCompat.FORCE_DARK_ON else WebSettingsCompat.FORCE_DARK_OFF)
        }
    }
}

private fun cssHex(argb: Int) = String.format(Locale.ROOT, "#%06X", argb and 0xFFFFFF)

private data class ViewerStyleAssets(val js: String, val css: String) {
    fun script(language: String, canvas: String, text: String, link: String, from: Int, to: Int, paragraph: Int): String {
        val colors = JSONObject().put("canvas", canvas).put("text", text).put("link", link)
        // No untrusted page text is ever returned. The same checked asset runs in the browser harness.
        return """
            (function() {
                var result;
                try {
                    result = ($js)(${JSONObject.quote(language)}, ${JSONObject.quote(css)}, $colors, $from, $to);
                } catch (_) { result = {ok:false,reason:'SCRIPT_ERROR'}; }
                if (!result || result.ok !== true) {
                    var style = document.getElementById('c1-style');
                    if (style) style.remove();
                }
                try { ${paragraphScrollScript(paragraph)} } catch (_) {}
                return JSON.stringify(result || {ok:false,reason:'SCRIPT_ERROR'});
            })();
        """.trimIndent()
    }
}

/** A failed HTTP request alone does not establish that the device is offline. */
private fun missingNetwork(context: Context): Boolean = runCatching {
    val manager = context.getSystemService(ConnectivityManager::class.java) ?: return@runCatching false
    val network = manager.activeNetwork ?: return@runCatching true
    manager.getNetworkCapabilities(network)?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == false
}.getOrDefault(false)

/** Only pause this WebView, not the process-wide WebView timers. */
private class LifecycleCatechismWebView(context: Context, private val lifecycle: Lifecycle) : WebView(context) {
    var styleApplied = false
    var released = false
        private set
    private val observer = LifecycleEventObserver { _, event ->
        when (event) {
            Lifecycle.Event.ON_RESUME -> onResume()
            Lifecycle.Event.ON_PAUSE -> onPause()
            else -> Unit
        }
    }

    init {
        if (!lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) onPause()
        lifecycle.addObserver(observer)
    }

    fun release() {
        released = true
        lifecycle.removeObserver(observer)
        stopLoading()
        settings.javaScriptEnabled = false
        destroy()
    }
}

/**
 * Only the official page is rendered, with no local copy of the text. The target remains the
 * explicit paragraph number, even if the source page contains many paragraphs.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
internal fun CatechismWebViewer(
    paragraph: Int,
    language: AppLanguage,
    structure: CatechismStructure,
    catalog: CatechismSourceCatalog,
    onParagraphChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val page = remember(catalog, language, paragraph) { catalog.pageFor(language, paragraph) }
    val previous = remember(catalog, language, paragraph) { catalog.adjacent(language, paragraph, false) }
    val next = remember(catalog, language, paragraph) { catalog.adjacent(language, paragraph, true) }
    val title = structure.articleTitle(paragraph, language).orEmpty()
    val numberLabel = language.viewerText("Párrafo $paragraph", "Paragraph $paragraph", "Parágrafo $paragraph")
    val heading = listOf(numberLabel, title).filter { it.isNotBlank() }.joinToString(" · ")
    val inspection = LocalInspectionMode.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val styleAssets = remember(context, inspection) {
        if (inspection) null else runCatching {
            ViewerStyleAssets(
                context.assets.open("catechism/c1-style.js").bufferedReader().use { it.readText().trim().removeSuffix(";") },
                context.assets.open("catechism/c1-style.css").bufferedReader().use { it.readText() }
            )
        }.getOrNull()
    }
    val darkeningAvailable = remember(inspection) { !inspection && darkeningSupported() }
    var attempt by rememberSaveable(paragraph, language) { mutableIntStateOf(0) }
    var retryChecking by remember(paragraph, language) { mutableStateOf(false) }
    var failure by remember(paragraph, language, attempt, inspection) {
        mutableStateOf(when {
            page == null -> ViewerFailure.PAGE
            inspection || missingNetwork(context) -> ViewerFailure.OFFLINE
            else -> null
        })
    }
    var loading by remember(paragraph, language, attempt, inspection) { mutableStateOf(failure == null) }
    var styled by remember(paragraph, language, attempt, design.isDark) { mutableStateOf(false) }
    LaunchedEffect(attempt) {
        if (retryChecking) {
            delay(350)
            retryChecking = false
        }
    }
    val change by rememberUpdatedState(onParagraphChange)
    // App scale × system scale: a fixed textZoom replaces the WebView default that follows the system.
    val readerTextZoom = (com.example.ui.design.appTextScale() * 100).roundToInt().coerceAtLeast(100)
    AppHideTabBar()
    AppInlineTitle(numberLabel)

    Column(modifier.fillMaxSize().testTag("catechism_viewer").padding(bottom = appDockInset())) {
        // Separate title and subtitle so the long article name can wrap, including at large text.
        AppDetailHeader(title = numberLabel, meta = title.takeIf { it.isNotBlank() }, titleTag = "catechism_viewer_title")
        Box(Modifier.fillMaxWidth().weight(1f).background(design.palette.canvas), contentAlignment = Alignment.Center) {
            if (failure != null || page == null) {
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                        .testTag(if (failure == ViewerFailure.OFFLINE) "catechism_viewer_offline" else "catechism_viewer_error"),
                    verticalArrangement = Arrangement.Center
                ) {
                    AppEmptyState(
                        title = if (failure == ViewerFailure.OFFLINE) language.viewerText("Para leer el texto oficial necesitas conexión", "You need a connection to read the official text", "Para ler o texto oficial, você precisa de conexão")
                        else language.viewerText("No se pudo cargar la página oficial", "The official page could not be loaded", "Não foi possível carregar a página oficial"),
                        icon = if (failure == ViewerFailure.OFFLINE) Icons.Outlined.CloudOff else Icons.Outlined.ErrorOutline,
                        illustration = if (failure == ViewerFailure.OFFLINE) R.drawable.ill_error_offline else null,
                        action = if (page == null) null else ({
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                AppPrimaryCapsule(
                                    label = language.viewerText("Reintentar", "Retry", "Tentar novamente"),
                                    onClick = { retryChecking = true; attempt++ },
                                    fillWidth = false,
                                    tag = "catechism_viewer_retry"
                                )
                                if (attempt > 0 && failure == ViewerFailure.OFFLINE) Text(
                                    if (retryChecking) language.viewerText("Comprobando conexión…", "Checking connection…", "Verificando conexão…")
                                    else language.viewerText("Sigues sin conexión", "Still offline", "Você continua sem conexão"),
                                    style = styles.footnote, color = design.palette.textSecondary,
                                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }.testTag("catechism_viewer_retry_status")
                                )
                                if (failure == ViewerFailure.PAGE && page != null) AppSecondaryCapsule(
                                    label = language.viewerText("Abrir en el navegador", "Open in browser", "Abrir no navegador"),
                                    onClick = { openCatechismBrowser(context, page.url) },
                                    tag = "catechism_viewer_error_browser"
                                )
                            }
                        })
                    )
                }
            } else {
                key(language, paragraph, attempt, lifecycle, design.isDark, design.palette.canvas, design.palette.textPrimary, design.palette.accent) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { ctx ->
                            // WebView's algorithmic darkening depends on the context's native
                            // light/dark theme, not Compose's own colors or system dark mode.
                            val themed = ContextThemeWrapper(ctx, if (design.isDark) android.R.style.Theme_Material else android.R.style.Theme_Material_Light)
                            LifecycleCatechismWebView(themed, lifecycle).apply {
                                setBackgroundColor(design.palette.canvas.toArgb())
                                visibility = android.view.View.INVISIBLE
                                settings.apply {
                                    javaScriptEnabled = false
                                    allowFileAccess = false
                                    allowContentAccess = false
                                    domStorageEnabled = false
                                    javaScriptCanOpenWindowsAutomatically = false
                                    setSupportMultipleWindows(false)
                                    mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                                    cacheMode = WebSettings.LOAD_NO_CACHE
                                    textZoom = readerTextZoom
                                    setCatechismBaseDarkening(this, design.isDark)
                                }
                                CookieManager.getInstance().setAcceptThirdPartyCookies(this, false)
                                webViewClient = object : WebViewClient() {
                                    private var generation = 0
                                    private var finished = false
                                    private var skipStyle = false
                                    private fun fail(view: WebView?, reason: ViewerFailure = ViewerFailure.PAGE) {
                                        generation++
                                        failure = reason
                                        loading = false
                                        view?.stopLoading()
                                        view?.settings?.javaScriptEnabled = false
                                        view?.visibility = android.view.View.INVISIBLE
                                    }
                                    override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest): Boolean {
                                        val target = request.url.toString()
                                        if (!request.isForMainFrame) return !CatechismWebPolicy.isOfficial(target)
                                        if (CatechismWebPolicy.isOfficial(target)) {
                                            if (CatechismWebPolicy.pageKey(target) == page.url) return false
                                            val targetPage = catalog.pageForUrl(language, target)
                                            if (targetPage != null) {
                                                change(targetPage.from)
                                                return true
                                            }
                                        }
                                        // Keep the header/marker tied to its mapped page. Non-mapped pages
                                        // (including other Vatican documents) open in the browser on user tap.
                                        if (request.hasGesture()) openCatechismBrowser(ctx, target)
                                        else fail(view)
                                        return true
                                    }
                                    override fun shouldInterceptRequest(view: WebView?, request: WebResourceRequest): WebResourceResponse? {
                                        // No cleartext, local files, or external subresources.
                                        if (CatechismWebPolicy.isOfficial(request.url.toString())) return null
                                        return WebResourceResponse("text/plain", "UTF-8", ByteArrayInputStream(ByteArray(0)))
                                    }
                                    override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                        if (url == null || !CatechismWebPolicy.isOfficial(url) || CatechismWebPolicy.pageKey(url) != page.url) {
                                            fail(view)
                                            return
                                        }
                                        generation++
                                        finished = false
                                        (view as? LifecycleCatechismWebView)?.styleApplied = false
                                        styled = false
                                        view?.settings?.let { setCatechismBaseDarkening(it, design.isDark) }
                                        view?.settings?.javaScriptEnabled = false
                                        view?.visibility = android.view.View.INVISIBLE
                                        loading = true
                                    }
                                    override fun onReceivedError(view: WebView?, request: WebResourceRequest?, error: WebResourceError?) {
                                        if (request?.isForMainFrame == true) fail(view, if (missingNetwork(ctx)) ViewerFailure.OFFLINE else ViewerFailure.PAGE)
                                    }
                                    override fun onReceivedHttpError(view: WebView?, request: WebResourceRequest?, response: WebResourceResponse?) {
                                        if (request?.isForMainFrame == true) fail(view)
                                    }
                                    override fun onReceivedSslError(view: WebView?, handler: SslErrorHandler?, error: SslError?) {
                                        handler?.cancel()
                                        fail(view)
                                    }
                                    override fun onPageFinished(view: WebView?, url: String?) {
                                        if (failure != null || url == null || !CatechismWebPolicy.isOfficial(url) ||
                                            CatechismWebPolicy.pageKey(url) != page.url) return
                                        val reader = view as? LifecycleCatechismWebView ?: return
                                        if (reader.released || finished) return
                                        finished = true
                                        val ticket = ++generation
                                        val withStyle = !skipStyle && styleAssets != null
                                        if (!skipStyle && styleAssets == null) {
                                            AppLog.catechismViewerStyle(page.url, CatechismStyleFailure.SCRIPT_ERROR)
                                        }
                                        fun active() = !reader.released && generation == ticket && failure == null
                                        fun reveal() {
                                            if (!active()) return
                                            generation++
                                            reader.settings.javaScriptEnabled = false
                                            reader.visibility = android.view.View.VISIBLE
                                            loading = false
                                        }
                                        fun fallbackReload() {
                                            if (!active()) return
                                            generation++
                                            skipStyle = true
                                            finished = false
                                            reader.styleApplied = false
                                            styled = false
                                            reader.settings.javaScriptEnabled = false
                                            setCatechismBaseDarkening(reader.settings, design.isDark)
                                            reader.loadUrl(page.url)
                                        }
                                        // A timed-out style operation may have injected CSS without returning.
                                        // Reload once with JS disabled and base darkening, guaranteeing rollback.
                                        val timeout = Runnable {
                                            if (!active()) return@Runnable
                                            if (withStyle) {
                                                AppLog.catechismViewerStyle(page.url, CatechismStyleFailure.TIMEOUT)
                                                fallbackReload()
                                            } else reveal()
                                        }
                                        reader.postDelayed(timeout, STYLE_EVAL_TIMEOUT_MS)
                                        val script = if (withStyle) requireNotNull(styleAssets).script(
                                            language.code, cssHex(design.palette.canvas.toArgb()),
                                            cssHex(design.palette.textPrimary.toArgb()), cssHex((if (design.isDark) design.palette.accent else design.palette.textPrimary).toArgb()),
                                            page.from, page.to, paragraph
                                        ) else paragraphScrollScript(paragraph)
                                        reader.settings.javaScriptEnabled = true
                                        try {
                                            reader.evaluateJavascript(script) { result ->
                                                reader.removeCallbacks(timeout)
                                                if (!active()) return@evaluateJavascript
                                                val applied = withStyle && applyCatechismStyleResult(result, design.isDark,
                                                        { setCatechismBaseDarkening(reader.settings, it) },
                                                        { AppLog.catechismViewerStyle(page.url, it) })
                                                reader.styleApplied = applied
                                                styled = applied
                                                if (withStyle && !applied) {
                                                    // Also handle malformed callbacks, for which we cannot
                                                    // prove the asset completed its own rollback.
                                                    fallbackReload()
                                                } else reveal()
                                            }
                                        } catch (_: Exception) {
                                            reader.removeCallbacks(timeout)
                                            if (active() && withStyle) {
                                                AppLog.catechismViewerStyle(page.url, CatechismStyleFailure.SCRIPT_ERROR)
                                                fallbackReload()
                                            } else reveal()
                                        }
                                    }
                                }
                                loadUrl(page.url)
                            }
                        },
                        update = { view ->
                            view.setBackgroundColor(design.palette.canvas.toArgb())
                            view.settings.textZoom = readerTextZoom
                            setCatechismBaseDarkening(view.settings, design.isDark && !view.styleApplied)
                        },
                        onRelease = { view -> view.release() }
                    )
                }
                if (loading) Text(
                    if (design.isDark && !darkeningAvailable)
                        language.viewerText("Cargando página oficial… Puede tener fondo claro.", "Loading official page… It may have a light background.", "Carregando a página oficial… Ela pode ter fundo claro.")
                    else language.viewerText("Cargando página oficial…", "Loading official page…", "Carregando a página oficial…"),
                    color = design.palette.textSecondary, style = styles.footnote,
                    modifier = Modifier.align(Alignment.TopCenter).padding(8.dp), textAlign = TextAlign.Center
                )
            }
        }
        // Provider support alone cannot prove the page really darkened (especially on old
        // devices). Keep the warning whenever the original page is shown in Night mode.
        if (design.isDark && !loading && failure == null && !styled) Text(
            language.viewerText("La página oficial puede tener fondo claro.", "The official page may have a light background.", "A página oficial pode ter fundo claro."),
            style = styles.footnote, color = design.palette.textSecondary, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter).testTag("catechism_viewer_dark_fallback_notice")
        )
        // Use the full-width footer rather than crowding the four controls at large text sizes.
        Text(
            language.viewerText("Texto: Libreria Editrice Vaticana\u00A0· vatican.va", "Text: Libreria Editrice Vaticana\u00A0· vatican.va", "Texto: Libreria Editrice Vaticana\u00A0· vatican.va"),
            style = styles.footnote, color = design.palette.textSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter)
                .padding(top = 4.dp, bottom = 8.dp).testTag("catechism_viewer_attribution")
        )
        AppReadingBar(
            textLabel = "", onText = null,
            fadeAbove = false,
            start = {
                AppActionBarItem(
                    Icons.AutoMirrored.Outlined.ArrowBack,
                    language.viewerText("Página anterior", "Previous page", "Página anterior"),
                    onClick = { previous?.let { change(it.from) } },
                    tag = "catechism_viewer_prev", enabled = previous != null, targetSize = 48.dp
                )
                AppActionBarItem(
                    Icons.AutoMirrored.Outlined.ArrowForward,
                    language.viewerText("Página siguiente", "Next page", "Próxima página"),
                    onClick = { next?.let { change(it.from) } },
                    tag = "catechism_viewer_next", enabled = next != null, targetSize = 48.dp
                )
            },
            end = {
                ReadingBookmarkButton(ReadingReference.Catechism(paragraph), "§$paragraph", heading, language)
                AppActionBarItem(
                    Icons.AutoMirrored.Outlined.OpenInNew,
                    language.viewerText("Abrir en el navegador", "Open in browser", "Abrir no navegador"),
                    onClick = { page?.let { openCatechismBrowser(context, it.url) } },
                    tag = "catechism_viewer_open_browser", enabled = page != null, targetSize = 48.dp
                )
            }
        )
    }
}

/** Match a block starting with the exact number, not a prefix of a longer number. */
internal fun paragraphScrollScript(paragraph: Int): String {
    require(paragraph in 1..CatechismStructure.TOTAL_PARAGRAPHS)
    return """
        (function() {
            var blocks = document.querySelectorAll('p, div, li, td, h1, h2, h3, h4');
            var pattern = /^\s*§?\s*$paragraph(?!\d)(?:[\s.\u00a0:]|$)/;
            for (var i = 0; i < blocks.length; i++) {
                var block = blocks[i];
                if (pattern.test(block.textContent || '') &&
                    !Array.prototype.some.call(block.children, function(child) {
                        return /^(P|DIV|LI|TD|H[1-4])$/.test(child.tagName) && pattern.test(child.textContent || '');
                    })) {
                    block.scrollIntoView({block: 'start'}); return;
                }
            }
        })();
    """.trimIndent()
}
