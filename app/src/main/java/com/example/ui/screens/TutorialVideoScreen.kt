package com.example.ui.screens

import android.graphics.SurfaceTexture
import android.media.AudioManager
import android.media.MediaPlayer
import android.view.Surface
import android.view.TextureView
import android.view.WindowManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.data.models.AppLanguage
import com.example.data.repository.Tutorial
import com.example.data.repository.TutorialVideo
import com.example.ui.AppDestination
import com.example.ui.design.appWindowEdges
import com.example.ui.design.rememberAppWindowHost
import com.example.ui.design.AppCard
import com.example.ui.design.AppDetailHeader
import com.example.ui.design.AppEdgeToEdge
import com.example.ui.design.AppEmptyState
import com.example.ui.design.AppGlassIconButton
import com.example.ui.design.AppPrimaryCapsule
import com.example.ui.design.appIsLandscapePhone
import com.example.ui.design.rememberAssetBitmap
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles
import kotlinx.coroutines.delay

private tailrec fun android.content.Context.findActivity(): android.app.Activity? =
    this as? android.app.Activity ?: (this as? android.content.ContextWrapper)?.baseContext?.findActivity()

private const val VideoRatio = 9f / 16f

internal fun videoClock(ms: Int): String = (ms / 1000).let { "%d:%02d".format(java.util.Locale.ROOT, it / 60, it % 60) }

/** «Tutorial en video»: one film with a chapter for every topic, bundled, so it plays without a connection. */
@Composable
internal fun TutorialVideoScreen(language: AppLanguage) {
    val insets = AppEdgeToEdge()
    val context = LocalContext.current
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val p = design.palette
    val tutorial = rememberTutorial()
    val video = remember(language) { Tutorial.video(context, language) }
    var from by rememberSaveable { mutableStateOf<Int?>(null) }
    var kept by rememberSaveable { mutableIntStateOf(context.getSharedPreferences("tutorial", 0).getInt("video_${video?.language?.code}", 0)) }
    val minutes = (video?.duration ?: 0) / 60000

    Box(Modifier.fillMaxSize().testTag("tutorial_video_screen")) {
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = insets.calculateBottomPadding() + 32.dp)) {
            item(key = "header") {
                AppDetailHeader(AppDestination.TUTORIAL_VIDEO.title(language), root = true,
                    meta = if (video == null || tutorial == null) null else language.tutorial("$minutes min · ${tutorial.topics.size} temas · sin conexión", "$minutes min · ${tutorial.topics.size} topics · offline", "$minutes min · ${tutorial.topics.size} temas · sem conexão"))
            }
            if (video == null) item(key = "none") {
                AppEmptyState(language.tutorial("El video no está en esta versión", "The video is not in this version", "O vídeo não está nesta versão"), modifier = Modifier.padding(top = 24.dp))
            } else if (tutorial != null) {
                item(key = "play") {
                    val resume = kept in 10_000 until video.duration - 10_000
                    AppCard(Modifier.padding(horizontal = design.spacing.gutter).padding(top = 16.dp), featured = true) {
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            val poster = rememberAssetBitmap(tutorial.topics.first().picture(0, language), 320)
                            Box(Modifier.width(84.dp).aspectRatio(TutorialPictureRatio).clip(RoundedCornerShape(12.dp)).background(p.groupedSurface)) {
                                if (poster != null) Image(poster, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                            }
                            Column(Modifier.weight(1f)) {
                                Text(language.tutorial("Toda la app, paso a paso", "The whole app, step by step", "Todo o app, passo a passo"), style = styles.title3, color = p.textPrimary)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    if (video.language != language) language.tutorial("", "The video is in Spanish.", "O vídeo está em espanhol.")
                                    else language.tutorial("Con ejemplos, voz sintética y subtítulos.", "With examples, a synthetic voice and captions.", "Com exemplos, voz sintética e legendas."),
                                    style = styles.subhead, color = p.textSecondary
                                )
                                Spacer(Modifier.height(14.dp))
                                AppPrimaryCapsule(
                                    if (resume) language.tutorial("Seguir en ", "Resume at ", "Continuar em ") + videoClock(kept) else language.tutorial("Reproducir", "Play", "Reproduzir"),
                                    onClick = { from = if (resume) kept else 0 }, icon = Icons.Filled.PlayArrow, tag = "tutorial_video_play"
                                )
                            }
                        }
                    }
                }
                tutorialIndex(tutorial, language, "", trailing = { t -> video.starts[t.id]?.let(::videoClock) }) { t -> from = video.starts[t.id] ?: 0 }
            }
        }
        val start = from
        if (start != null && video != null && tutorial != null) TutorialPlayer(video, tutorial, language, start) { position ->
            kept = position; from = null
            context.getSharedPreferences("tutorial", 0).edit().putInt("video_${video.language.code}", position).apply()
        }
    }
}

/** The film, full screen: play and pause, previous and next topic, and the timeline. */
@Composable
private fun TutorialPlayer(video: TutorialVideo, tutorial: Tutorial, language: AppLanguage, start: Int, onClose: (Int) -> Unit) {
    val context = LocalContext.current
    val styles = LocalAppTextStyles.current
    val p = LocalAppDesign.current.palette
    var player by remember { mutableStateOf<MediaPlayer?>(null) }
    var ready by remember { mutableStateOf(false) }
    var surface by remember { mutableStateOf<Surface?>(null) }
    var failed by remember { mutableStateOf(false) }
    var playing by rememberSaveable { mutableStateOf(true) }
    var position by rememberSaveable { mutableIntStateOf(start) }
    var dragging by remember { mutableStateOf<Float?>(null) }
    val order = remember(video) { tutorial.topics.mapNotNull { t -> video.starts[t.id]?.let { t to it } } }
    val at = order.indexOfLast { it.second <= position }.coerceAtLeast(0)
    val ink = Color.White

    fun seek(ms: Int) {
        position = ms.coerceIn(0, video.duration)
        player?.takeIf { ready }?.let { if (android.os.Build.VERSION.SDK_INT >= 26) it.seekTo(position.toLong(), MediaPlayer.SEEK_CLOSEST) else it.seekTo(position) }
    }
    fun play(on: Boolean) { playing = on; player?.takeIf { ready }?.let { if (on) it.start() else if (it.isPlaying) it.pause() } }

    LaunchedEffect(ready, playing) { while (ready && playing) { delay(250); if (dragging == null) position = player?.currentPosition ?: position } }
    fun keep() = context.getSharedPreferences("tutorial", 0).edit().putInt("video_${video.language.code}", position).apply()
    val turning = context.findActivity()
    // A turn of the phone recreates the screen and the film goes on; leaving the app pauses it.
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) { keep(); if (turning?.isChangingConfigurations != true) play(false) }
    DisposableEffect(playing) {
        val audio = context.getSystemService(AudioManager::class.java)
        val listener = AudioManager.OnAudioFocusChangeListener { change ->
            if (change == AudioManager.AUDIOFOCUS_LOSS || change == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) play(false)
        }
        // Transient: the oratory's sound, or another app's music, comes back when the film stops.
        @Suppress("DEPRECATION")
        if (playing && audio?.requestAudioFocus(listener, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT) == AudioManager.AUDIOFOCUS_REQUEST_FAILED) play(false)
        @Suppress("DEPRECATION")
        onDispose { audio?.abandonAudioFocus(listener) }
    }

    val edges = rememberAppWindowHost()
    Dialog(onDismissRequest = { onClose(position) }, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false, dismissOnClickOutside = false)) {
        val view = LocalView.current
        DisposableEffect(view) {
            val window = (view.parent as? DialogWindowProvider)?.window
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            onDispose { window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
        }
        DisposableEffect(Unit) { onDispose { player?.release(); player = null; ready = false; surface?.release(); surface = null } }

        @Composable fun film(modifier: Modifier) = Box(modifier.aspectRatio(VideoRatio, matchHeightConstraintsFirst = true).background(Color.Black)
            .semantics { contentDescription = language.tutorial("Video del tutorial", "Tutorial video", "Vídeo do tutorial") }
            .clickable(onClickLabel = if (playing) language.tutorial("Pausar", "Pause", "Pausar") else language.tutorial("Reproducir", "Play", "Reproduzir")) { play(!playing) }) {
            AndroidView(factory = { c ->
                TextureView(c).apply {
                    surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                        override fun onSurfaceTextureAvailable(texture: SurfaceTexture, w: Int, h: Int) {
                            val screen = Surface(texture).also { surface = it }
                            val current = player
                            if (current != null) { current.setSurface(screen); return }
                            player = runCatching {
                                MediaPlayer().apply {
                                    context.assets.openFd(video.asset).use { setDataSource(it.fileDescriptor, it.startOffset, it.length) }
                                    setSurface(screen)
                                    setOnPreparedListener { ready = true; seek(position); if (playing) it.start() }
                                    setOnCompletionListener { playing = false; position = video.duration }
                                    setOnErrorListener { _, _, _ -> failed = true; ready = false; true }
                                    prepareAsync()
                                }
                            }.onFailure { failed = true }.getOrNull()
                        }
                        override fun onSurfaceTextureSizeChanged(texture: SurfaceTexture, w: Int, h: Int) = Unit
                        override fun onSurfaceTextureUpdated(texture: SurfaceTexture) = Unit
                        override fun onSurfaceTextureDestroyed(texture: SurfaceTexture): Boolean { player?.setSurface(null); surface?.release(); surface = null; return true }
                    }
                }
            }, modifier = Modifier.fillMaxSize().testTag("tutorial_video_film"))
            if (failed) Text(language.tutorial("No se pudo reproducir el video.", "The video could not play.", "Não foi possível reproduzir o vídeo."),
                style = styles.body, color = ink, modifier = Modifier.align(Alignment.Center).padding(24.dp))
        }
        @Composable fun top() = Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            AppGlassIconButton(Icons.Rounded.Close, language.tutorial("Cerrar", "Close", "Fechar"), { onClose(position) }, onImage = true, tag = "tutorial_video_close")
            Text(order.getOrNull(at)?.first?.title?.get(language).orEmpty(), style = styles.headline, color = ink, maxLines = 2, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(horizontal = 12.dp))
            Text("${at + 1}/${order.size}", style = styles.footnote, color = ink.copy(alpha = 0.8f))
        }
        @Composable fun button(icon: ImageVector, label: String, tag: String, gold: Boolean = false, onClick: () -> Unit) = Box(
            Modifier.size(56.dp).clip(RoundedCornerShape(28.dp)).then(if (gold) Modifier.background(p.action) else Modifier).clickable(onClick = onClick)
                .semantics { contentDescription = label }.testTag(tag), contentAlignment = Alignment.Center
        ) { Icon(icon, null, tint = if (gold) p.onAction else ink, modifier = Modifier.size(28.dp)) }
        @Composable fun controls() = Column(Modifier.fillMaxWidth()) {
            val shown = dragging ?: position.toFloat()
            Slider(
                shown.coerceIn(0f, video.duration.toFloat()), onValueChange = { dragging = it }, onValueChangeFinished = { dragging?.let { seek(it.toInt()) }; dragging = null },
                valueRange = 0f..video.duration.toFloat(),
                colors = SliderDefaults.colors(thumbColor = p.action, activeTrackColor = p.action, inactiveTrackColor = ink.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth().semantics {
                    contentDescription = language.tutorial("Posición del video", "Video position", "Posição do vídeo"); stateDescription = videoClock(shown.toInt())
                }.testTag("tutorial_video_position")
            )
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(videoClock(shown.toInt()), style = styles.footnote, color = ink.copy(alpha = 0.8f), modifier = Modifier.weight(1f))
                button(Icons.Filled.SkipPrevious, language.tutorial("Tema anterior", "Previous topic", "Tema anterior"), "tutorial_video_previous") {
                    // Back to this topic's start first, then to the one before.
                    val here = order.getOrNull(at)?.second ?: 0
                    seek(if (position - here > 4000) here else order.getOrNull(at - 1)?.second ?: 0)
                }
                button(if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow, if (playing) language.tutorial("Pausar", "Pause", "Pausar") else language.tutorial("Reproducir", "Play", "Reproduzir"),
                    "tutorial_video_toggle", gold = true) { if (position >= video.duration) seek(0); play(!playing) }
                button(Icons.Filled.SkipNext, language.tutorial("Tema siguiente", "Next topic", "Próximo tema"), "tutorial_video_next") { order.getOrNull(at + 1)?.let { seek(it.second) } }
                Text(videoClock(video.duration), style = styles.footnote, color = ink.copy(alpha = 0.8f), modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.End)
            }
        }
        Box(Modifier.fillMaxSize().background(Color(0xFF070D18)).testTag("tutorial_video_player")) {
            val page = Modifier.fillMaxSize().appWindowEdges(edges).padding(horizontal = 16.dp).padding(top = 8.dp)
            if (appIsLandscapePhone()) Row(page, horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                film(Modifier.fillMaxHeight())
                Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.SpaceBetween) { top(); controls() }
            } else Column(page, horizontalAlignment = Alignment.CenterHorizontally) {
                top()
                Box(Modifier.weight(1f).fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) { film(Modifier) }
                controls()
            }
        }
    }
}
