package com.example.ui.update

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.models.AppLanguage
import com.example.data.update.AppRelease
import com.example.data.update.AppUpdater
import com.example.data.update.UpdateFailure
import com.example.data.update.UpdateState
import com.example.ui.design.AppBanner
import com.example.ui.design.AppListGroup
import com.example.ui.design.AppPrimaryButton
import com.example.ui.design.AppProgressBar
import com.example.ui.design.AppSecondaryButton
import com.example.ui.design.AppSheet
import com.example.ui.design.AppTextButton
import com.example.ui.design.AppToggleRow
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles
import java.text.NumberFormat
import java.util.Locale

/** Church red for errors (CATHOLIC1.md §5.6); the lighter night tone matches the destructive buttons. */
private const val ErrorRedDay = 0xFF9B2C2CL
private const val ErrorRedNight = 0xFFE59A8EL

/**
 * Settings › Updates: checks GitHub Releases, updates in place when Android
 * allows it, and always offers the APK download in the browser as a fallback.
 */
@Composable
fun AppUpdateSheet(language: AppLanguage, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val state by AppUpdater.state.collectAsState()
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    fun pick(es: String, en: String, pt: String) = when (language) { AppLanguage.ES -> es; AppLanguage.EN -> en; AppLanguage.PT -> pt }
    val locale = when (language) { AppLanguage.ES -> Locale.forLanguageTag("es"); AppLanguage.EN -> Locale.ENGLISH; AppLanguage.PT -> Locale.forLanguageTag("pt-BR") }
    fun mb(bytes: Long) = String.format(locale, "%.0f MB", bytes / 1_048_576.0)
    val percent = remember(locale) { NumberFormat.getPercentInstance(locale) }
    val installedName = remember { AppUpdater.installed(context).second }
    var auto by remember { mutableStateOf(AppUpdater.autoCheck(context)) }
    var browserMissing by remember { mutableStateOf(false) }
    val errorRed = if (design.isDark) ErrorRedNight else ErrorRedDay

    LaunchedEffect(Unit) {
        val s = AppUpdater.state.value
        if (s is UpdateState.UpToDate || (s is UpdateState.Failed && s.release == null)) AppUpdater.check(context)
    }
    // Idle while the sheet is open always means "go and look".
    LaunchedEffect(state) {
        browserMissing = false
        if (state is UpdateState.Idle) AppUpdater.check(context)
    }
    // Back from Android's settings or its install prompt: carry on, or notice a closed session.
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) AppUpdater.onResume(context)
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }

    val busy = state is UpdateState.Downloading || state is UpdateState.Installing || state is UpdateState.Confirm
    val browserLabel = pick("Descargar la APK", "Download the APK", "Baixar o APK")
    val retryLabel = pick("Reintentar", "Retry", "Tentar de novo")
    fun browser(release: AppRelease?) {
        browserMissing = !AppUpdater.openInBrowser(context, release?.apkUrl ?: AppUpdater.RELEASES_PAGE)
    }
    // Lists and banners bring their own gutter; text and buttons get it here.
    val inset = Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter)
    val status = inset.semantics { liveRegion = LiveRegionMode.Polite }

    AppSheet(
        onDismiss = { AppUpdater.dismissResult(); onDismiss() },
        title = pick("Actualizaciones", "Updates", "Atualizações"),
        tag = "app_update_sheet"
    ) {
        Column(Modifier.fillMaxWidth().padding(vertical = 20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(
                pick("Versión instalada: $installedName", "Installed version: $installedName", "Versão instalada: $installedName"),
                style = styles.footnote, color = p.textSecondary,
                modifier = inset.testTag("app_update_installed")
            )
            when (val s = state) {
                UpdateState.Idle, UpdateState.Checking -> {
                    Text(pick("Buscando actualizaciones…", "Checking for updates…", "Procurando atualizações…"),
                        style = styles.body, color = p.textPrimary, modifier = status.testTag("app_update_checking"))
                }
                is UpdateState.UpToDate -> {
                    Text(pick("Tienes la versión más reciente.", "You have the latest version.", "Você tem a versão mais recente."),
                        style = styles.body, color = p.textPrimary, modifier = status.testTag("app_update_current"))
                    AppSecondaryButton(pick("Buscar de nuevo", "Check again", "Procurar de novo"),
                        { AppUpdater.check(context) }, modifier = inset.testTag("app_update_check"))
                }
                is UpdateState.Available -> {
                    val r = s.release
                    if (s.cancelled) AppBanner(pick("Instalación cancelada", "Installation cancelled", "Instalação cancelada"),
                        pick("Puedes intentarlo cuando quieras.", "You can try again whenever you like.", "Você pode tentar quando quiser."))
                    Text(pick("Catholic1 ${r.versionName} está disponible.", "Catholic1 ${r.versionName} is available.", "Catholic1 ${r.versionName} está disponível."),
                        style = styles.headline, color = p.textPrimary, modifier = status.testTag("app_update_available"))
                    Text(pick("Descarga de ${mb(r.apkBytes)}; mejor con wifi. Tus datos se conservan.",
                        "A ${mb(r.apkBytes)} download; Wi‑Fi is best. Your data is kept.",
                        "Download de ${mb(r.apkBytes)}; melhor com Wi‑Fi. Seus dados são mantidos."),
                        style = styles.footnote, color = p.textSecondary, modifier = inset)
                    if (AppUpdater.canInstallInApp(context, r)) {
                        AppPrimaryButton(pick("Actualizar", "Update", "Atualizar"), { AppUpdater.update(context, r) },
                            modifier = inset.testTag("app_update_install"))
                        AppSecondaryButton(browserLabel, { browser(r) }, modifier = inset.testTag("app_update_browser"))
                    } else {
                        AppPrimaryButton(browserLabel, { browser(r) }, modifier = inset.testTag("app_update_browser"))
                    }
                    AppTextButton(pick("Ver novedades en GitHub", "See what's new on GitHub", "Ver novidades no GitHub"),
                        { browserMissing = !AppUpdater.openInBrowser(context, r.pageUrl) },
                        modifier = Modifier.padding(horizontal = design.spacing.gutter - 12.dp).testTag("app_update_notes"))
                }
                is UpdateState.Downloading -> {
                    val r = s.release
                    val progress = s.progress
                    Text(
                        if (progress == null) pick("Comprobando la descarga…", "Checking the download…", "Verificando o download…")
                        else pick("Descargando Catholic1 ${r.versionName}…", "Downloading Catholic1 ${r.versionName}…", "Baixando Catholic1 ${r.versionName}…"),
                        style = styles.body, color = p.textPrimary, modifier = status.testTag("app_update_downloading"))
                    if (progress != null) {
                        AppProgressBar(progress, height = 6.dp, modifier = inset.testTag("app_update_progress")
                            .semantics { progressBarRangeInfo = ProgressBarRangeInfo(progress, 0f..1f) })
                        Text("${percent.format(progress.toDouble())} · ${mb((progress * r.apkBytes).toLong())} / ${mb(r.apkBytes)}",
                            style = styles.footnote, color = p.textSecondary, modifier = inset)
                        Text(pick("Puedes seguir usando la app; la descarga continúa.", "You can keep using the app; the download continues.", "Você pode continuar usando o app; o download continua."),
                            style = styles.footnote, color = p.textSecondary, modifier = inset)
                        AppSecondaryButton(pick("Cancelar descarga", "Cancel download", "Cancelar download"),
                            { AppUpdater.cancel() }, modifier = inset.testTag("app_update_cancel"))
                    }
                }
                is UpdateState.NeedsPermission -> {
                    Text(pick("Para instalar la actualización, permite que Catholic1 instale apps. Solo lo usa para actualizarse, y Android te pedirá confirmación.",
                        "To install the update, allow Catholic1 to install apps. It only uses this to update itself, and Android will ask you to confirm.",
                        "Para instalar a atualização, permita que o Catholic1 instale apps. Ele só usa isso para se atualizar, e o Android pedirá sua confirmação."),
                        style = styles.body, color = p.textPrimary, modifier = status.testTag("app_update_permission"))
                    AppPrimaryButton(pick("Permitir en Ajustes", "Allow in Settings", "Permitir nos Ajustes"),
                        { if (!AppUpdater.openInstallPermission(context)) browser(s.release) },
                        modifier = inset.testTag("app_update_permission_button"))
                    AppSecondaryButton(browserLabel, { browser(s.release) }, modifier = inset.testTag("app_update_browser"))
                }
                is UpdateState.Installing -> {
                    Text(pick("Preparando la instalación… Después, confirma en el aviso de Android. Catholic1 se cerrará al actualizarse; ábrela de nuevo.",
                        "Preparing the installation… Then confirm in Android's prompt. Catholic1 will close when it updates; open it again.",
                        "Preparando a instalação… Depois, confirme no aviso do Android. O Catholic1 será fechado ao atualizar; abra-o de novo."),
                        style = styles.body, color = p.textPrimary, modifier = status.testTag("app_update_installing"))
                    AppSecondaryButton(pick("Cancelar", "Cancel", "Cancelar"), { AppUpdater.abandonInstall(context) },
                        modifier = inset.testTag("app_update_abandon"))
                }
                is UpdateState.Confirm -> {
                    Text(pick("Android espera tu confirmación. Catholic1 se cerrará al actualizarse; ábrela de nuevo.",
                        "Android is waiting for your confirmation. Catholic1 will close when it updates; open it again.",
                        "O Android aguarda sua confirmação. O Catholic1 será fechado ao atualizar; abra-o de novo."),
                        style = styles.body, color = p.textPrimary, modifier = status.testTag("app_update_confirm_text"))
                    AppPrimaryButton(pick("Confirmar instalación", "Confirm installation", "Confirmar instalação"),
                        { if (!AppUpdater.openConfirmation(context, s.intent)) browser(s.release) },
                        modifier = inset.testTag("app_update_confirm"))
                    AppSecondaryButton(pick("Cancelar", "Cancel", "Cancelar"), { AppUpdater.abandonInstall(context) },
                        modifier = inset.testTag("app_update_abandon"))
                }
                is UpdateState.Failed -> {
                    val release = s.release
                    val manual = pick("Descarga la APK desde el navegador e instálala a mano.", "Download the APK in the browser and install it yourself.", "Baixe o APK pelo navegador e instale manualmente.")
                    val (title, body) = when (s.reason) {
                        UpdateFailure.CHECK -> pick("No se pudo comprobar", "Couldn't check", "Não foi possível verificar") to
                            pick("Revisa la conexión e inténtalo de nuevo.", "Check your connection and try again.", "Verifique a conexão e tente novamente.")
                        UpdateFailure.RATE_LIMIT -> pick("GitHub pide esperar", "GitHub asks to wait", "O GitHub pede para esperar") to
                            pick("Hubo demasiadas consultas desde tu red. Inténtalo dentro de una hora.", "Too many requests came from your network. Try again in an hour.", "Houve consultas demais da sua rede. Tente novamente em uma hora.")
                        UpdateFailure.DOWNLOAD -> pick("La descarga se interrumpió", "The download stopped", "O download foi interrompido") to
                            pick("Revisa la conexión y vuelve a intentarlo.", "Check your connection and try again.", "Verifique a conexão e tente novamente.")
                        UpdateFailure.VERIFY -> pick("La descarga no coincide con la publicada", "The download doesn't match the release", "O download não corresponde ao publicado") to
                            pick("Por seguridad no se instaló. Vuelve a intentarlo.", "For safety it was not installed. Try again.", "Por segurança não foi instalado. Tente novamente.")
                        UpdateFailure.STORAGE -> pick("No hay espacio suficiente", "Not enough space", "Espaço insuficiente") to
                            pick("Libera unos ${mb((release?.apkBytes ?: 0L) * 5 / 2)} y vuelve a intentarlo.", "Free about ${mb((release?.apkBytes ?: 0L) * 5 / 2)} and try again.", "Libere cerca de ${mb((release?.apkBytes ?: 0L) * 5 / 2)} e tente novamente.")
                        UpdateFailure.SIGNATURE -> pick("Firmada con otra clave", "Signed with another key", "Assinada com outra chave") to
                            pick("Esta versión no puede instalarse encima de la tuya. Haz una copia de seguridad, desinstala Catholic1 e instala la nueva.",
                                "This version can't install over yours. Make a backup, uninstall Catholic1 and install the new one.",
                                "Esta versão não pode ser instalada sobre a sua. Faça uma cópia de segurança, desinstale o Catholic1 e instale a nova.")
                        UpdateFailure.INCOMPATIBLE -> pick("No se puede instalar encima de esta versión", "Can't install over this version", "Não é possível instalar sobre esta versão") to manual
                        UpdateFailure.INSTALL -> pick("No se pudo instalar", "Couldn't install", "Não foi possível instalar") to manual
                    }
                    AppBanner(title, body, accentColorHex = errorRed, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }.testTag("app_update_error"))
                    val transient = s.reason in setOf(UpdateFailure.DOWNLOAD, UpdateFailure.VERIFY, UpdateFailure.STORAGE)
                    when {
                        release == null -> {
                            AppPrimaryButton(retryLabel, { AppUpdater.check(context) }, modifier = inset.testTag("app_update_retry"))
                            AppSecondaryButton(pick("Ver versiones en GitHub", "See releases on GitHub", "Ver versões no GitHub"),
                                { browser(null) }, modifier = inset.testTag("app_update_browser"))
                        }
                        transient && AppUpdater.canInstallInApp(context, release) -> {
                            AppPrimaryButton(retryLabel, { AppUpdater.update(context, release) }, modifier = inset.testTag("app_update_retry"))
                            AppSecondaryButton(browserLabel, { browser(release) }, modifier = inset.testTag("app_update_browser"))
                        }
                        else -> AppPrimaryButton(browserLabel, { browser(release) }, modifier = inset.testTag("app_update_browser"))
                    }
                }
            }
            if (browserMissing) AppBanner(
                pick("No hay navegador", "No browser found", "Nenhum navegador"),
                pick("Abre ${AppUpdater.RELEASES_PAGE} en otro dispositivo o instala un navegador.",
                    "Open ${AppUpdater.RELEASES_PAGE} on another device or install a browser.",
                    "Abra ${AppUpdater.RELEASES_PAGE} em outro dispositivo ou instale um navegador."),
                accentColorHex = errorRed, modifier = Modifier.testTag("app_update_no_browser"))
            if (!busy) AppListGroup {
                AppToggleRow(
                    title = pick("Buscar automáticamente", "Check automatically", "Procurar automaticamente"),
                    subtitle = pick("Una vez al día, al abrir la app", "Once a day, when the app opens", "Uma vez por dia, ao abrir o app"),
                    checked = auto,
                    onCheckedChange = { auto = it; AppUpdater.setAutoCheck(context, it) },
                    showDivider = false,
                    tag = "app_update_auto"
                )
            }
        }
    }
}
