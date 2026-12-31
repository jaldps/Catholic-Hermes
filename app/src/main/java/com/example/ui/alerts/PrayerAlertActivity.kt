package com.example.ui.alerts

import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import com.example.data.models.AppLanguage
import com.example.data.prefs.UserPreferences
import com.example.data.prefs.UserPreferencesStore
import com.example.data.reminders.ReminderScheduler
import com.example.ui.design.AppCard
import com.example.ui.design.alphaMask
import com.example.ui.design.AppPrimaryCapsule
import com.example.ui.design.AppSecondaryCapsule
import com.example.ui.design.rememberAssetBitmap
import com.example.ui.screens.pick3
import com.example.ui.theme.DesignLanguage
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles
import com.example.ui.theme.SanctaFidesTheme

/** What one full-screen prayer alert shows, read from its intent ([PrayerAlerts.alertIntent]). */
data class PrayerAlertModel(
    val id: String,
    val title: String,
    val timeLabel: String,
    val body: String,
    val language: AppLanguage,
    val openId: String,
    val notificationId: Int,
) {
    companion object {
        fun from(intent: Intent?): PrayerAlertModel? {
            val id = intent?.getStringExtra(ReminderScheduler.EXTRA_ID) ?: return null
            val title = intent.getStringExtra(ReminderScheduler.EXTRA_TITLE) ?: return null
            return PrayerAlertModel(
                id = id,
                title = title,
                timeLabel = intent.getStringExtra(PrayerAlerts.EXTRA_TIME).orEmpty(),
                body = intent.getStringExtra(ReminderScheduler.EXTRA_BODY).orEmpty(),
                language = AppLanguage.fromCode(intent.getStringExtra(ReminderScheduler.EXTRA_LANG).orEmpty()),
                openId = intent.getStringExtra(PrayerAlerts.EXTRA_OPEN_ID) ?: id,
                notificationId = intent.getIntExtra(PrayerAlerts.EXTRA_NOTIFICATION_ID, id.hashCode()),
            )
        }
    }
}

/**
 * The intrusive reminder: a window over everything, shown on the lock screen too, with a bundled painting behind a
 * dark veil, the prayer's name and time, a supporting line from the app's own texts and two buttons. «Cerrar» (and
 * Back) closes it; «Ir a la oración» opens the app on that prayer through the same intent as the notification.
 * Either button takes the reminder's notification away.
 */
class PrayerAlertActivity : ComponentActivity() {
    private var alert by mutableStateOf<PrayerAlertModel?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON)
        }
        val model = PrayerAlertModel.from(intent)
        if (model == null) {
            finish()
            return
        }
        alert = model
        enableEdgeToEdge()
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() = close()
        })
        val preferencesStore = UserPreferencesStore(applicationContext)
        setContent {
            val preferences by preferencesStore.preferences.collectAsState<UserPreferences, UserPreferences?>(initial = null)
            val shown = alert ?: return@setContent
            // The painting is dark under its veil, so the window always uses Catholic1's night palette; the person's
            // text size, font and contrast choices still apply.
            SanctaFidesTheme(
                designLanguage = DesignLanguage.CATHOLIC1.id,
                darkModeSetting = "DARK",
                isSerif = preferences?.fontFamilyChoice == "SERIF",
                fontScale = preferences?.fontSizeScale ?: 1f,
                fontFamilyChoice = preferences?.fontFamilyChoice,
                reduceMotion = com.example.ui.design.appReduceMotion(preferences?.reduceMotion ?: false),
                reduceTransparency = preferences?.reduceTransparency ?: false,
                highContrast = preferences?.highContrast ?: false,
            ) {
                PrayerAlertScreen(shown, onClose = ::close, onOpenPrayer = ::openPrayer)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        PrayerAlertModel.from(intent)?.let { next ->
            // A second alert takes the window; the first one, not answered yet, stays among the notifications.
            alert = next
        }
    }

    private fun cancelNotification(model: PrayerAlertModel) {
        runCatching { NotificationManagerCompat.from(this).cancel(model.notificationId) }
    }

    private fun close() {
        alert?.let { cancelNotification(it) }
        finish()
    }

    /** Tests only: the «Ir a la oración» action, without drawing the window. */
    @androidx.annotation.VisibleForTesting
    internal fun openPrayerForTest() = openPrayer()

    private fun openPrayer() {
        val model = alert ?: return finish()
        cancelNotification(model)
        // On the lock screen, ask for the unlock first; the app opens on the prayer right after it.
        val open = {
            runCatching { startActivity(ReminderScheduler.openIntent(this, model.openId)) }
            finish()
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val keyguard = getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
            if (keyguard?.isKeyguardLocked == true) {
                // Finishing before the unlock answer would cancel the unlock prompt.
                val asked = runCatching {
                    keyguard.requestDismissKeyguard(this, object : KeyguardManager.KeyguardDismissCallback() {
                        override fun onDismissSucceeded() { open() }
                        override fun onDismissCancelled() { finish() }
                        override fun onDismissError() { open() }
                    })
                }.isSuccess
                if (asked) return
            }
        }
        open()
    }
}

/** How much of a phone lying down the painting takes. */
private const val BESIDE = 0.36f

/** The window's content; separate from the activity so it can be checked on its own. */
@Composable
fun PrayerAlertScreen(model: PrayerAlertModel, onClose: () -> Unit, onOpenPrayer: () -> Unit) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    val lang = model.language
    // Mass is not a prayer to open in the app: its window invites to it and leads to the readings.
    val mass = model.id == com.example.data.notices.NoticeType.MASS_TODAY.id
    val line = remember(model.id, lang, model.timeLabel) { PrayerAlertContent.lineFor(model.id, lang.code, model.timeLabel) }
    val background = rememberAssetBitmap(PrayerAlertContent.backgroundFor(model.id))
    val spoken = if (model.timeLabel.isBlank()) model.title else "${model.title} · ${model.timeLabel}"
    // Lying down, the painting stands at the side: under the words there would be no room to see it.
    val lying = com.example.ui.design.appIsLandscapePhone()
    val night = Color(0xFF0A1B33)
    Box(
        Modifier
            .fillMaxSize()
            .background(night)
            .testTag("prayer_alert")
    ) {
        if (background != null) {
            // Decorative: the words below carry everything the painting suggests.
            Image(background, contentDescription = null, contentScale = ContentScale.Crop,
                alignment = PrayerAlertContent.focusOf(model.id), modifier = if (lying) Modifier.fillMaxHeight().fillMaxWidth(BESIDE) else Modifier.fillMaxSize())
        }
        if (lying) Box(Modifier.fillMaxHeight().fillMaxWidth(BESIDE).background(Brush.horizontalGradient(0f to night.copy(alpha = 0.10f), 0.6f to night.copy(alpha = 0.25f), 1f to night)))
        else Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = 0.28f),
                        0.18f to Color.Black.copy(alpha = 0.44f),
                        0.42f to Color.Black.copy(alpha = 0.68f),
                        // Behind the answers, no lettering of the painting shows through.
                        0.9f to Color.Black.copy(alpha = 0.94f),
                        1f to Color.Black.copy(alpha = 0.97f)
                    )
                )
        )
        // The two answers stay in place; only the words scroll when they do not fit.
        val scroll = rememberScrollState()
        Column((if (lying) Modifier.align(Alignment.CenterEnd).fillMaxHeight().fillMaxWidth(1f - BESIDE) else Modifier.fillMaxSize()).safeDrawingPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
        BoxWithConstraints(Modifier.fillMaxWidth().weight(1f)) {
            val viewport = maxHeight
            Column(
                Modifier
                    .fillMaxSize()
                    .alphaMask {
                        val fade = if (scroll.canScrollForward) (36.dp.toPx() / size.height).coerceIn(0f, 1f) else 0f
                        Brush.verticalGradient(0f to Color.Black, 1f - fade to Color.Black, 1f to if (fade > 0f) Color.Transparent else Color.Black)
                    }
                    .verticalScroll(scroll)
            ) {
                // At least the screen's height, so the words sit low over the painting and scroll when they don't fit
                // (large text, landscape).
                Column(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = viewport)
                        // The words begin below the Lord's face, however long they are.
                        .padding(start = if (lying) 12.dp else 28.dp, end = 28.dp, top = if (model.id == "coronilla" && !lying) maxOf(24.dp, viewport * 0.26f) else if (lying) 16.dp else 24.dp),
                    verticalArrangement = Arrangement.Bottom,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(Modifier.widthIn(max = 560.dp).fillMaxWidth()) {
                        Text(
                            if (mass) lang.pick3("Para hoy", "For today", "Para hoje")
                            else lang.pick3("Es hora de rezar", "Time to pray", "Hora de rezar"),
                            style = styles.eyebrow,
                            color = Color.White.copy(alpha = 0.94f)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            model.title,
                            style = styles.largeTitle,
                            color = Color.White,
                            modifier = Modifier
                                .testTag("prayer_alert_title")
                                .semantics {
                                    heading()
                                    contentDescription = spoken
                                }
                        )
                        if (model.timeLabel.isNotBlank()) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                model.timeLabel,
                                style = styles.title2,
                                color = Color.White.copy(alpha = 0.9f),
                                modifier = Modifier.testTag("prayer_alert_time")
                            )
                        }
                        // The chaplet's line only says its name again, and the quotation says why.
                        if (model.body.isNotBlank() && model.body != model.title && model.id != "coronilla") {
                            Spacer(Modifier.height(8.dp))
                            Text(model.body, style = styles.subhead, color = Color.White.copy(alpha = 0.86f),
                                modifier = Modifier.testTag("prayer_alert_body"))
                        }
                        if (line != null) {
                            Spacer(Modifier.height(18.dp))
                            // The quoted words on an opaque reading surface, in the reading face, with their source.
                            AppCard(Modifier.fillMaxWidth().testTag("prayer_alert_line")) {
                                Text(line.text, style = styles.reading, color = p.textPrimary)
                                Spacer(Modifier.height(8.dp))
                                Text(line.source, style = styles.caption, color = p.textSecondary,
                                    modifier = Modifier.testTag("prayer_alert_source"))
                            }
                        }
                    }
                }
            }
        }
        val openLabel = if (mass) lang.pick3("Ver las lecturas", "See the readings", "Ver as leituras")
            else lang.pick3("Ir a la oración", "Go to the prayer", "Ir para a oração")
        val closeLabel = lang.pick3("Cerrar", "Close", "Fechar")
        val open: @Composable (Modifier) -> Unit = {
            AppPrimaryCapsule(label = openLabel, onClick = onOpenPrayer,
                modifier = it.heightIn(min = 48.dp).semantics { contentDescription = "$openLabel: ${model.title}" }, tag = "prayer_alert_open")
        }
        val close: @Composable (Modifier) -> Unit = {
            AppSecondaryCapsule(label = closeLabel, onClick = onClose,
                modifier = it.heightIn(min = 48.dp).semantics { contentDescription = closeLabel }, fillWidth = true, tag = "prayer_alert_close")
        }
        val answers = Modifier.padding(start = if (lying) 12.dp else 28.dp, end = 28.dp).padding(top = if (lying) 12.dp else 20.dp, bottom = if (lying) 12.dp else 24.dp).widthIn(max = 560.dp).fillMaxWidth()
        if (lying) Row(answers, horizontalArrangement = Arrangement.spacedBy(12.dp)) { open(Modifier.weight(1f)); close(Modifier.weight(1f)) }
        else Column(answers, verticalArrangement = Arrangement.spacedBy(10.dp)) { open(Modifier); close(Modifier) }
        }
    }
}
