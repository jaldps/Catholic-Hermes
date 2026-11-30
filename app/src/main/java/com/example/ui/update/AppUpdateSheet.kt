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
import androidx.compose.ui.semantics.liveRegion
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
import java.util.Locale

/**
 * Settings › Updates: checks GitHub Releases, updates in place when Android
 * allows it, and always offers the APK download in the browser as a fallback.
 */
@Composable
fun AppUpdateSheet(language: AppLanguage, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val state by AppUpdater.state.collectAsState()
    val p = LocalAppDesign.current.palette
    val styles = LocalAppTextStyles.current
    fun pick(es: String, en: String, pt: String) = when (language) { AppLanguage.ES -> es; AppLanguage.EN -> en; AppLanguage.PT -> pt }
    fun mb(bytes: Long) = String.format(Locale.ROOT, "%.0f MB", bytes / 1_048_576.0)
    val installedName = remember { AppUpdater.installed(context).second }
    var auto by remember { mutableStateOf(AppUpdater.autoCheck(context)) }

    LaunchedEffect(Unit) {
        val s = AppUpdater.state.value
        if (s is UpdateState.Idle || s is UpdateState.UpToDate || (s is UpdateState.Failed && s.release == null)) {
            AppUpdater.check(context)
        }
    }
    // Back from Android's "install unknown apps" page: carry on if it is now allowed.
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) AppUpdater.resumeAfterPermission(context)
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }

    val busy = state is UpdateState.Downloading || state is UpdateState.Installing
    val browserLabel = pick("Descargar la APK", "Download the APK", "Baixar o APK")
    val retryLabel = pick("Reintentar", "Try again", "Tentar novamente")
    fun browser(release: AppRelease?) {
        AppUpdater.openInBrowser(context, release?.apkUrl ?: AppUpdater.RELEASES_PAGE)
    }

    AppSheet(
        onDismiss = { AppUpdater.dismissResult(); onDismiss() },
        title = pick("Actualizaciones", "Updates", "Atualizações"),
        tag = "app_update_sheet"
    ) {
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(
                pick("Versión instalada: ", "Installed version: ", "Versão instalada: ") + installedName,
                style = styles.footnote, color = p.textSecondary,
                modifier = Modifier.testTag("app_update_installed")
            )
            val status = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite }
            when (val s = state) {
                UpdateState.Idle, UpdateState.Checking -> {
                    Text(pick("Buscando actualizaciones…", "Checking for updates…", "Procurando atualizações…"),
                        style = styles.body, color = p.textPrimary, modifier = status.testTag("app_update_checking"))
                }
                is UpdateState.UpToDate -> {
                    Text(pick("Tienes la versión más reciente.", "You have the latest version.", "Você tem a versão mais recente."),
                        style = styles.body, color = p.textPrimary, modifier = status.testTag("app_update_current"))
                    AppSecondaryButton(pick("Buscar de nuevo", "Check again", "Procurar de novo"),
                        { AppUpdater.check(context) }, modifier = Modifier.fillMaxWidth().testTag("app_update_check"))
                }
                is UpdateState.Available -> {
                    val r = s.release
                    if (s.cancelled) AppBanner(pick("Instalación cancelada", "Installation cancelled", "Instalação cancelada"),
                        pick("Puedes intentarlo cuando quieras.", "You can try again whenever you like.", "Você pode tentar quando quiser."))
                    Text(pick("Catholic1 ${r.versionName} está disponible.", "Catholic1 ${r.versionName} is available.", "Catholic1 ${r.versionName} está disponível."),
                        style = styles.headline, color = p.textPrimary, modifier = status.testTag("app_update_available"))
                    Text(pick("Descarga de ${mb(r.apkBytes)}; mejor con wifi. Conservas tu progreso.",
                        "A ${mb(r.apkBytes)} download; Wi‑Fi is best. Your progress is kept.",
                        "Download de ${mb(r.apkBytes)}; melhor com Wi‑Fi. Seu progresso é mantido."),
                        style = styles.footnote, color = p.textSecondary)
                    if (AppUpdater.canInstallInApp(context, r)) {
                        AppPrimaryButton(pick("Actualizar", "Update", "Atualizar"), { AppUpdater.update(context, r) },
                            modifier = Modifier.fillMaxWidth().testTag("app_update_install"))
                        AppSecondaryButton(browserLabel, { browser(r) }, modifier = Modifier.fillMaxWidth().testTag("app_update_browser"))
                    } else {
                        AppPrimaryButton(browserLabel, { browser(r) }, modifier = Modifier.fillMaxWidth().testTag("app_update_browser"))
                    }
                    AppTextButton(pick("Ver novedades en GitHub", "See what's new on GitHub", "Ver novidades no GitHub"),
                        { AppUpdater.openInBrowser(context, r.pageUrl) }, modifier = Modifier.testTag("app_update_notes"))
                }
                is UpdateState.Downloading -> {
                    val r = s.release
                    val percent = (s.progress * 100).toInt().coerceIn(0, 100)
                    Text(pick("Descargando Catholic1 ${r.versionName}…", "Downloading Catholic1 ${r.versionName}…", "Baixando Catholic1 ${r.versionName}…"),
                        style = styles.body, color = p.textPrimary, modifier = Modifier.fillMaxWidth())
                    AppProgressBar(s.progress, modifier = Modifier.testTag("app_update_progress"), height = 6.dp)
                    Text("$percent % · ${mb((s.progress * r.apkBytes).toLong())} / ${mb(r.apkBytes)}",
                        style = styles.footnote, color = p.textSecondary)
                    Text(pick("Puedes cerrar esta hoja; la descarga sigue.", "You can close this sheet; the download continues.", "Você pode fechar esta folha; o download continua."),
                        style = styles.footnote, color = p.textSecondary)
                    AppSecondaryButton(pick("Cancelar descarga", "Cancel download", "Cancelar download"),
                        { AppUpdater.cancel() }, modifier = Modifier.fillMaxWidth().testTag("app_update_cancel"))
                }
                is UpdateState.NeedsPermission -> {
                    Text(pick("Para instalarla, permite que Catholic1 instale aplicaciones. Android solo lo usa para actualizar esta app y te pedirá confirmación.",
                        "To install it, allow Catholic1 to install apps. Android only uses this to update this app and will ask you to confirm.",
                        "Para instalá-la, permita que o Catholic1 instale aplicativos. O Android só usa isso para atualizar este app e pedirá sua confirmação."),
                        style = styles.body, color = p.textPrimary, modifier = status.testTag("app_update_permission"))
                    AppPrimaryButton(pick("Abrir ajustes de Android", "Open Android settings", "Abrir ajustes do Android"),
                        { AppUpdater.openInstallPermission(context) }, modifier = Modifier.fillMaxWidth().testTag("app_update_permission_button"))
                    AppSecondaryButton(browserLabel, { browser(s.release) }, modifier = Modifier.fillMaxWidth().testTag("app_update_browser"))
                }
                is UpdateState.Installing -> {
                    Text(pick("Confirma la instalación en el aviso de Android. Catholic1 se cerrará al actualizarse; ábrela de nuevo.",
                        "Confirm the installation in Android's prompt. Catholic1 will close when it updates; open it again.",
                        "Confirme a instalação no aviso do Android. O Catholic1 será fechado ao atualizar; abra-o de novo."),
                        style = styles.body, color = p.textPrimary, modifier = status.testTag("app_update_installing"))
                }
                is UpdateState.Confirm -> {
                    Text(pick("Android necesita tu confirmación para instalar la actualización.",
                        "Android needs your confirmation to install the update.",
                        "O Android precisa da sua confirmação para instalar a atualização."),
                        style = styles.body, color = p.textPrimary, modifier = status)
                    AppPrimaryButton(pick("Continuar", "Continue", "Continuar"), { AppUpdater.openConfirmation(context, s.intent) },
                        modifier = Modifier.fillMaxWidth().testTag("app_update_confirm"))
                }
                is UpdateState.Failed -> {
                    val (title, body) = when (s.reason) {
                        UpdateFailure.CHECK -> pick("No se pudo comprobar", "Couldn't check", "Não foi possível verificar") to
                            pick("Revisa la conexión e inténtalo de nuevo.", "Check your connection and try again.", "Verifique a conexão e tente novamente.")
                        UpdateFailure.DOWNLOAD -> pick("La descarga se interrumpió", "The download stopped", "O download foi interrompido") to
                            pick("Revisa la conexión o descarga la APK desde el navegador.", "Check your connection or download the APK in the browser.", "Verifique a conexão ou baixe o APK pelo navegador.")
                        UpdateFailure.VERIFY -> pick("La descarga no coincide con la publicada", "The download doesn't match the release", "O download não corresponde ao publicado") to
                            pick("Por seguridad no se instaló. Vuelve a intentarlo o descarga la APK desde el navegador.", "For safety it was not installed. Try again or download the APK in the browser.", "Por segurança não foi instalado. Tente de novo ou baixe o APK pelo navegador.")
                        UpdateFailure.STORAGE -> pick("No hay espacio suficiente", "Not enough space", "Espaço insuficiente") to
                            pick("Libera unos ${mb((s.release?.apkBytes ?: 0L) * 2)} e inténtalo de nuevo.", "Free about ${mb((s.release?.apkBytes ?: 0L) * 2)} and try again.", "Libere cerca de ${mb((s.release?.apkBytes ?: 0L) * 2)} e tente novamente.")
                        UpdateFailure.INCOMPATIBLE -> pick("No se puede instalar encima de tu versión", "It can't install over your version", "Não é possível instalar sobre sua versão") to
                            pick("Descarga la APK desde el navegador e instálala a mano.", "Download the APK in the browser and install it by hand.", "Baixe o APK pelo navegador e instale manualmente.")
                        UpdateFailure.INSTALL -> pick("No se pudo instalar", "Couldn't install", "Não foi possível instalar") to
                            pick("Descarga la APK desde el navegador e instálala a mano.", "Download the APK in the browser and install it by hand.", "Baixe o APK pelo navegador e instale manualmente.")
                    }
                    AppBanner(title, body, modifier = status.testTag("app_update_error"))
                    val release = s.release
                    if (release == null) {
                        AppPrimaryButton(retryLabel, { AppUpdater.check(context) }, modifier = Modifier.fillMaxWidth().testTag("app_update_retry"))
                        AppSecondaryButton(pick("Ver versiones en GitHub", "See releases on GitHub", "Ver versões no GitHub"),
                            { browser(null) }, modifier = Modifier.fillMaxWidth().testTag("app_update_browser"))
                    } else {
                        AppPrimaryButton(browserLabel, { browser(release) }, modifier = Modifier.fillMaxWidth().testTag("app_update_browser"))
                        if (s.reason != UpdateFailure.INCOMPATIBLE && AppUpdater.canInstallInApp(context, release)) {
                            AppSecondaryButton(retryLabel, { AppUpdater.update(context, release) },
                                modifier = Modifier.fillMaxWidth().testTag("app_update_retry"))
                        }
                    }
                }
            }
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
