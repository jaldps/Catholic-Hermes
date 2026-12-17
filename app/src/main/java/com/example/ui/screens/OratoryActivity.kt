package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.webkit.WebViewAssetLoader

/** Isolated, offline canvas. No JS bridge, file access, or remote documents. */
class OratoryActivity : ComponentActivity() {
    private lateinit var view: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val language = intent.getStringExtra("language")?.takeIf { it in setOf("en", "pt") } ?: "es"
        val still = Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
        val loader = WebViewAssetLoader.Builder()
            .setDomain("oratory.invalid")
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(this))
            .build()
        view = WebView(this).apply {
            setBackgroundColor(Color.BLACK)
            settings.apply {
                allowFileAccess = false
                allowContentAccess = false
                blockNetworkLoads = true
                domStorageEnabled = true
                javaScriptEnabled = true
                // Follow the system text size, so «texto grande» also reaches the oratory's panels.
                textZoom = (resources.configuration.fontScale * 100).toInt().coerceIn(85, 200)
            }
            webViewClient = object : WebViewClient() {
                override fun shouldInterceptRequest(v: WebView, request: WebResourceRequest): WebResourceResponse =
                    loader.shouldInterceptRequest(request.url)
                        ?: WebResourceResponse("text/plain", "utf-8", 403, "Forbidden", emptyMap(), null)

                override fun shouldOverrideUrlLoading(v: WebView, request: WebResourceRequest): Boolean {
                    val uri = request.url
                    if (request.isForMainFrame && uri.scheme == "oratory" && uri.host == "awake") {
                        view.keepScreenOn = uri.getQueryParameter("on") == "1"
                        return true
                    }
                    if (request.isForMainFrame && request.hasGesture()) {
                        if (uri.toString() == "https://oratory.invalid/exit") finish()
                        else if (uri.scheme == "https" && uri.host in setOf("commons.wikimedia.org", "creativecommons.org", "pixabay.com", "data.mendeley.com")) {
                            runCatching { startActivity(Intent(Intent.ACTION_VIEW, uri)) }
                        }
                    }
                    return true
                }
            }
        }
        val frame = android.widget.FrameLayout(this).apply { addView(view) }
        ViewCompat.setOnApplyWindowInsetsListener(frame) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        setContentView(frame)
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                view.evaluateJavascript("window.oratoryBack ? oratoryBack() : false") { if (it != "true") finish() }
            }
        })
        val scene = android.net.Uri.parse("https://oratory.invalid/assets/oratory/index.html").buildUpon()
            .appendQueryParameter("lang", language)
            .appendQueryParameter("still", still.toString())
        view.loadUrl(scene.build().toString())
    }

    override fun onPause() {
        view.evaluateJavascript("window.pauseOratory && window.pauseOratory()", null)
        view.keepScreenOn = false
        view.onPause()
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        view.onResume()
        view.evaluateJavascript("if(window.refresh){refresh();wake()}", null)
    }

    override fun onDestroy() {
        (view.parent as? android.view.ViewGroup)?.removeView(view)
        view.destroy()
        super.onDestroy()
    }
}
