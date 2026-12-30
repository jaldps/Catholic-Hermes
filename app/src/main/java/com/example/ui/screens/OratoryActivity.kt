package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.webkit.PermissionRequest
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.flow.filterNotNull
import androidx.webkit.WebViewAssetLoader
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import com.example.data.audio.AmbienceChannel
import com.example.data.audio.OratoryAmbience
import com.example.data.audio.OratoryCompany
import com.example.data.prefs.UserPreferencesStore
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Isolated, offline canvas. No JS bridge, file access, or remote documents.
 * The scene asks for native help only by navigating to oratory:// addresses: keep the screen on,
 * pick or remove «Mi imagen» (Android's photo picker, no storage permission). The microphone, for
 * «Apagar soplando», is granted only to the scene's own origin and only for audio capture.
 */
class OratoryActivity : ComponentActivity() {
    private lateinit var view: WebView
    private val backdropDir by lazy { File(filesDir, "oratory") }
    private var picking = false
    private var pendingMic: PermissionRequest? = null
    /** Refused once in this visit: later requests are denied without showing Android's dialog again. */
    private var micRefused = false
    private var pageReady = false
    private val queuedScripts = mutableListOf<String>()

    private var foreground = false
    private var wasPaused = false
    private var voice: OratoryVoice? = null
    private fun voiceStatus(status: String) {
        toScene("window.voiceStatus && window.voiceStatus('$status')")
    }

    // The permission dialog pauses the activity. Never reactivate a microphone on resume.
    private val askVoice = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        micRefused = !granted
        voiceStatus(if (granted) "granted" else "permission")
    }

    private fun voiceCommand(command: String) {
        when {
            command == "stop" -> voice?.stop()
            !foreground -> voiceStatus("off")
            command.startsWith("gain:") -> command.substringAfter(':').toIntOrNull()?.let {
                voice?.gain = it.coerceIn(1, 8)
            }
            command.startsWith("start:") -> {
                // «start:2», or «start:2:phone» for the phone's own microphone.
                val parts = command.split(':')
                val level = parts[1].toIntOrNull() ?: return
                when {
                    pendingMic != null -> voiceStatus("busy")
                    ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED -> {
                        val monitor = voice ?: OratoryVoice(this, ::voiceStatus).also { voice = it }
                        monitor.gain = level.coerceIn(1, 8)
                        monitor.phoneMic = parts.getOrNull(2) == "phone"
                        monitor.start()
                    }
                    micRefused -> voiceStatus("permission")
                    else -> askVoice.launch(Manifest.permission.RECORD_AUDIO)
                }
            }
        }
    }

    /** «candle:embers:60:1» sets a channel; «until:300000» ends the sound after that many milliseconds; «mini:0» hides the candle of the other screens; «company:candlelight» prays by its light. */
    private fun soundCommand(command: String) {
        val parts = command.split(':')
        if (parts[0] == "mini") return OratoryAmbience.showMiniCandle(parts.getOrNull(1) == "1")
        if (parts[0] == "company") return OratoryAmbience.chooseCompany(
            if (parts.getOrNull(1) == "candlelight") OratoryCompany.CANDLELIGHT else OratoryCompany.HEADER)
        when (parts[0]) {
            "resume" -> return OratoryAmbience.resume()
            "until" -> return OratoryAmbience.stopIn(parts.getOrNull(1)?.toLongOrNull()?.takeIf { it > 0 }?.plus(1000) ?: 0)
        }
        if (parts.size == 4) OratoryAmbience.set(parts[0], AmbienceChannel(parts[1], parts[2].toIntOrNull() ?: return, parts[3] == "1"))
    }

    /** The app can pause or end the sound by itself; the page shows what is really heard. */
    private fun followSound() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    OratoryAmbience.state.collect {
                        toScene("window.appSound && window.appSound(${it.candle.active},${it.music.active},${it.active && !it.sounding})")
                    }
                }
                OratoryAmbience.failed.filterNotNull().collect {
                    toScene("window.soundFailed && window.soundFailed('$it')")
                    OratoryAmbience.failureTold()
                }
            }
        }
    }

    private val pickImage = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        picking = false
        if (uri != null) importBackdrop(uri)
    }

    private val askMic = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val request = pendingMic ?: return@registerForActivityResult
        pendingMic = null
        if (!granted) micRefused = true
        if (granted) request.grant(arrayOf(PermissionRequest.RESOURCE_AUDIO_CAPTURE)) else request.deny()
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val language = intent.getStringExtra("language")?.takeIf { it in setOf("en", "pt") } ?: "es"
        val still = Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
        val loader = WebViewAssetLoader.Builder()
            .setDomain("oratory.invalid")
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(this))
            // «Mi imagen», saved by importBackdrop; same origin as the scene, so its CSP needs no change.
            .addPathHandler("/custom/", WebViewAssetLoader.InternalStoragePathHandler(this, backdropDir.apply { mkdirs() }))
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

                override fun onPageFinished(v: WebView, url: String?) {
                    pageReady = true
                    queuedScripts.forEach { v.evaluateJavascript(it, null) }; queuedScripts.clear()
                }

                override fun shouldOverrideUrlLoading(v: WebView, request: WebResourceRequest): Boolean {
                    val uri = request.url
                    if (request.isForMainFrame && uri.scheme == "oratory") {
                        when (uri.host) {
                            "awake" -> view.keepScreenOn = uri.getQueryParameter("on") == "1"
                            "pick-image" -> pickBackdrop()
                            "remove-image" -> removeBackdrop()
                        }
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
            webChromeClient = object : WebChromeClient() {
                override fun onPermissionRequest(request: PermissionRequest) {
                    val origin = request.origin
                    if (!OratoryMedia.allowsCapture(origin?.scheme, origin?.host, request.resources, PermissionRequest.RESOURCE_AUDIO_CAPTURE)) {
                        request.deny()
                        return
                    }
                    if (ContextCompat.checkSelfPermission(this@OratoryActivity, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                        request.grant(arrayOf(PermissionRequest.RESOURCE_AUDIO_CAPTURE))
                    } else if (micRefused || pendingMic != null) {
                        // One dialog at a time, and none again after a refusal in this visit.
                        request.deny()
                    } else {
                        pendingMic = request
                        askMic.launch(Manifest.permission.RECORD_AUDIO)
                    }
                }

                override fun onPermissionRequestCanceled(request: PermissionRequest) {
                    if (pendingMic === request) pendingMic = null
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
            .apply {
                // The sound that is already on goes on; its page shows it as it is.
                val sound = OratoryAmbience.state.value
                if (sound.candle.active) appendQueryParameter("candle", "${sound.candle.track}:${sound.candle.volume}")
                if (sound.music.active) appendQueryParameter("music", "${sound.music.track}:${sound.music.volume}")
                if (sound.active && !sound.sounding) appendQueryParameter("paused", "1")
                // One second is the margin added below, so the page ends first.
                (OratoryAmbience.timeLeft - 1000).takeIf { it > 0 }?.let { appendQueryParameter("until", it.toString()) }
                appendQueryParameter("mini", if (OratoryAmbience.miniCandle.value) "1" else "0")
                appendQueryParameter("company", OratoryAmbience.company.value.name.lowercase())
            }
        if (WebViewFeature.isFeatureSupported(WebViewFeature.WEB_MESSAGE_LISTENER)) {
            WebViewCompat.addWebMessageListener(view, "OratoryVoice", setOf("https://oratory.invalid")) {
                    _, message, _, mainFrame, _ ->
                if (mainFrame) message.data?.let(::voiceCommand)
            }
            WebViewCompat.addWebMessageListener(view, "OratorySound", setOf("https://oratory.invalid")) {
                    _, message, _, mainFrame, _ ->
                if (mainFrame) message.data?.let(::soundCommand)
            }
            // PRIV-07: the page hands over its settings on every change, so the backup carries them.
            WebViewCompat.addWebMessageListener(view, "OratoryStore", setOf("https://oratory.invalid")) {
                    _, message, _, mainFrame, _ ->
                if (mainFrame) message.data?.let { UserPreferencesStore(applicationContext).submitOratoryPrefs(it) }
            }
            followSound()
        }
        lifecycleScope.launch {
            // The app's copy, which a restored backup may have just written, is the one that counts.
            val store = UserPreferencesStore(applicationContext)
            val photo = withContext(Dispatchers.IO) {
                store.oratoryPrefs()?.let { scene.appendQueryParameter("saved", it) }
                File(backdropDir, CUSTOM_FILE).lastModified()
            }
            scene.appendQueryParameter("photo", photo.toString())
            view.loadUrl(scene.build().toString())
            // An old WebView cannot hand its changes back: a restored copy is given once and then its own storage rules.
            if (!WebViewFeature.isFeatureSupported(WebViewFeature.WEB_MESSAGE_LISTENER)) store.submitOratoryPrefs(null)
        }
    }

    override fun onPause() {
        foreground = false
        wasPaused = true
        voice?.stop()
        view.evaluateJavascript("window.pauseOratory && window.pauseOratory()", null)
        view.keepScreenOn = false
        view.onPause()
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        foreground = true
        // The page paused its time for silence with the screen; from here on it is in charge again.
        if (wasPaused) OratoryAmbience.stopIn(0)
        view.onResume()
        view.evaluateJavascript("if(window.refresh){refresh();wake()}", null)
    }

    /** Scripts sent before the scene has loaded (e.g. a photo picked while the activity was recreated) wait for it. */
    private fun toScene(script: String) {
        if (isDestroyed) return
        if (pageReady) view.evaluateJavascript(script, null) else queuedScripts += script
    }

    private fun pickBackdrop() {
        if (picking) return
        picking = true
        runCatching { pickImage.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
            .onFailure {
                picking = false
                toScene("window.onCustomBackdropError&&onCustomBackdropError()")
            }
    }

    private fun removeBackdrop() {
        lifecycleScope.launch {
            withContext(Dispatchers.IO) { File(backdropDir, CUSTOM_FILE).delete() }
            toScene("window.onCustomBackdrop&&onCustomBackdrop(0)")
        }
    }

    /** Decodes off the main thread, scales the long side to 2048 px and saves a JPEG atomically. */
    private fun importBackdrop(uri: Uri) {
        lifecycleScope.launch {
            val saved = withContext(Dispatchers.IO) { runCatching { saveBackdrop(uri) }.getOrNull() }
            toScene(
                if (saved != null) "window.onCustomBackdrop&&onCustomBackdrop($saved)"
                else "window.onCustomBackdropError&&onCustomBackdropError()"
            )
        }
    }

    private fun saveBackdrop(uri: Uri): Long {
        val bitmap = (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) decodeModern(uri) else decodeLegacy(uri))
            ?: error("unreadable image")
        val dir = backdropDir.apply { mkdirs() }
        val tmp = File(dir, "$CUSTOM_FILE.tmp")
        try {
            FileOutputStream(tmp).use { out ->
                check(bitmap.compress(Bitmap.CompressFormat.JPEG, 88, out)) { "JPEG encoding failed" }
                out.fd.sync()
            }
        } catch (e: Throwable) {
            tmp.delete()
            throw e
        } finally {
            bitmap.recycle()
        }
        if (!tmp.renameTo(File(dir, CUSTOM_FILE))) {
            tmp.delete()
            error("could not replace the saved image")
        }
        return System.currentTimeMillis()
    }

    /** ImageDecoder applies the EXIF orientation and scales while decoding. */
    @RequiresApi(Build.VERSION_CODES.P)
    private fun decodeModern(uri: Uri): Bitmap =
        ImageDecoder.decodeBitmap(ImageDecoder.createSource(contentResolver, uri)) { decoder, info, _ ->
            val (w, h) = OratoryMedia.targetSize(info.size.width, info.size.height)
            if (w != info.size.width || h != info.size.height) decoder.setTargetSize(w, h)
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
        }

    /** Android 7–8: subsample while decoding, then scale and turn by the EXIF orientation. */
    private fun decodeLegacy(uri: Uri): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        val opened = contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds); true } ?: false
        if (!opened || bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        val options = BitmapFactory.Options().apply { inSampleSize = OratoryMedia.sampleSize(bounds.outWidth, bounds.outHeight) }
        val decoded = contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) } ?: return null
        val orientation = runCatching {
            contentResolver.openInputStream(uri)?.use {
                ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
            }
        }.getOrNull() ?: ExifInterface.ORIENTATION_NORMAL
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.setScale(-1f, 1f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.setRotate(180f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> { matrix.setRotate(180f); matrix.postScale(-1f, 1f) }
            ExifInterface.ORIENTATION_TRANSPOSE -> { matrix.setRotate(90f); matrix.postScale(-1f, 1f) }
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.setRotate(90f)
            ExifInterface.ORIENTATION_TRANSVERSE -> { matrix.setRotate(-90f); matrix.postScale(-1f, 1f) }
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.setRotate(-90f)
        }
        val (w, h) = OratoryMedia.targetSize(decoded.width, decoded.height)
        if (w != decoded.width || h != decoded.height) matrix.postScale(w.toFloat() / decoded.width, h.toFloat() / decoded.height)
        if (matrix.isIdentity) return decoded
        val out = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
        if (out !== decoded) decoded.recycle()
        return out
    }

    override fun onDestroy() {
        voice?.close()
        pendingMic?.deny()
        pendingMic = null
        (view.parent as? android.view.ViewGroup)?.removeView(view)
        view.destroy()
        super.onDestroy()
    }

    private companion object {
        const val CUSTOM_FILE = "custom.jpg"
    }
}
