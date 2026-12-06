package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.net.http.SslError
import android.os.Build
import android.webkit.CookieManager
import android.webkit.SslErrorHandler
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.data.bookmarks.ReadingReference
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
import com.example.ui.design.appDockInset
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles
import java.io.ByteArrayInputStream

private fun AppLanguage.viewerText(es: String, en: String, pt: String) = when (this) {
    AppLanguage.ES -> es
    AppLanguage.EN -> en
    AppLanguage.PT -> pt
}

internal fun openCatechismBrowser(context: Context, url: String) {
    if (!CatechismWebPolicy.isBrowserLink(url)) return
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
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
    var attempt by rememberSaveable(paragraph, language) { mutableIntStateOf(0) }
    var failed by remember(paragraph, language, attempt, inspection) { mutableStateOf(inspection || page == null) }
    var loading by remember(paragraph, language, attempt, inspection) { mutableStateOf(!failed) }
    val change by rememberUpdatedState(onParagraphChange)
    val fontScale = LocalDensity.current.fontScale
    AppHideTabBar()
    AppInlineTitle(numberLabel)

    Column(modifier.fillMaxSize().testTag("catechism_viewer").padding(bottom = appDockInset())) {
        // Separate title and subtitle so the long article name can wrap, including at large text.
        AppDetailHeader(title = numberLabel, meta = title.takeIf { it.isNotBlank() }, titleTag = "catechism_viewer_title")
        Text(
            language.viewerText(
                "Texto: Libreria Editrice Vaticana · vatican.va",
                "Text: Libreria Editrice Vaticana · vatican.va",
                "Texto: Libreria Editrice Vaticana · vatican.va"
            ),
            style = styles.footnote, color = design.palette.textSecondary,
            modifier = Modifier.padding(horizontal = design.spacing.gutter, vertical = 6.dp)
        )
        Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
            if (failed || page == null) {
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                        .testTag("catechism_viewer_offline"),
                    verticalArrangement = Arrangement.Center
                ) {
                    AppEmptyState(
                        title = if (page == null) language.viewerText("No se pudo abrir la página oficial", "The official page could not be opened", "Não foi possível abrir a página oficial")
                        else language.viewerText("Para leer el texto oficial necesitas conexión", "You need a connection to read the official text", "Para ler o texto oficial, você precisa de conexão"),
                        body = heading,
                        icon = Icons.Outlined.CloudOff,
                        illustration = R.drawable.ill_error_offline,
                        action = {
                            AppPrimaryCapsule(
                                label = language.viewerText("Reintentar", "Retry", "Tentar novamente"),
                                onClick = { attempt++ },
                                fillWidth = false,
                                tag = "catechism_viewer_retry"
                            )
                        }
                    )
                }
            } else {
                key(language, paragraph, attempt) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { ctx ->
                            WebView(ctx).apply {
                                setBackgroundColor(design.palette.canvas.toArgb())
                                settings.apply {
                                    javaScriptEnabled = false
                                    allowFileAccess = false
                                    allowContentAccess = false
                                    domStorageEnabled = false
                                    javaScriptCanOpenWindowsAutomatically = false
                                    setSupportMultipleWindows(false)
                                    mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                                    cacheMode = WebSettings.LOAD_NO_CACHE
                                    textZoom = (fontScale * 100).toInt().coerceAtLeast(100)
                                    if (Build.VERSION.SDK_INT >= 33) isAlgorithmicDarkeningAllowed = design.isDark
                                }
                                CookieManager.getInstance().setAcceptThirdPartyCookies(this, false)
                                webViewClient = object : WebViewClient() {
                                    private fun fail(view: WebView?) {
                                        view?.stopLoading()
                                        view?.visibility = android.view.View.INVISIBLE
                                        failed = true
                                        loading = false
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
                                        view?.settings?.javaScriptEnabled = false
                                        loading = true
                                    }
                                    override fun onReceivedError(view: WebView?, request: WebResourceRequest?, error: WebResourceError?) {
                                        if (request?.isForMainFrame == true) fail(view)
                                    }
                                    override fun onReceivedHttpError(view: WebView?, request: WebResourceRequest?, response: WebResourceResponse?) {
                                        if (request?.isForMainFrame == true) fail(view)
                                    }
                                    override fun onReceivedSslError(view: WebView?, handler: SslErrorHandler?, error: SslError?) {
                                        handler?.cancel()
                                        fail(view)
                                    }
                                    override fun onPageFinished(view: WebView?, url: String?) {
                                        if (failed || url == null || !CatechismWebPolicy.isOfficial(url) ||
                                            CatechismWebPolicy.pageKey(url) != page.url) return
                                        loading = false
                                        // Page scripts are disabled during load. Enable only for the one
                                        // local, numeric DOM lookup; do not extract or store the page text.
                                        view?.settings?.javaScriptEnabled = true
                                        view?.evaluateJavascript(paragraphScrollScript(paragraph)) {
                                            view.settings.javaScriptEnabled = false
                                        }
                                    }
                                }
                                loadUrl(page.url)
                            }
                        },
                        update = { view ->
                            view.settings.textZoom = (fontScale * 100).toInt().coerceAtLeast(100)
                            if (Build.VERSION.SDK_INT >= 33) view.settings.isAlgorithmicDarkeningAllowed = design.isDark
                        },
                        onRelease = { view -> view.stopLoading(); view.settings.javaScriptEnabled = false; view.destroy() }
                    )
                }
                if (loading) Text(
                    language.viewerText("Cargando página oficial…", "Loading official page…", "Carregando a página oficial…"),
                    color = design.palette.textSecondary, style = styles.footnote,
                    modifier = Modifier.align(Alignment.TopCenter).padding(8.dp), textAlign = TextAlign.Center
                )
            }
        }
        AppReadingBar(
            textLabel = "", onText = null,
            start = {
                AppActionBarItem(
                    Icons.AutoMirrored.Outlined.ArrowBack,
                    language.viewerText("Anterior", "Previous", "Anterior"),
                    onClick = { previous?.let { change(it.from) } },
                    tag = "catechism_viewer_prev", enabled = previous != null, targetSize = 48.dp
                )
            },
            third = { ReadingBookmarkButton(ReadingReference.Catechism(paragraph), "§$paragraph", heading, language) },
            end = {
                AppActionBarItem(
                    Icons.AutoMirrored.Outlined.ArrowForward,
                    language.viewerText("Siguiente", "Next", "Seguinte"),
                    onClick = { next?.let { change(it.from) } },
                    tag = "catechism_viewer_next", enabled = next != null, targetSize = 48.dp
                )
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
