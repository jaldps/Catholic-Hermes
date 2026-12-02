package com.example.ui.components

import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.data.audio.PiperInstallState
import com.example.data.audio.PiperInstallFailure
import com.example.data.audio.PiperVoicePack
import com.example.data.audio.PiperVoiceStore
import com.example.data.models.AppLanguage
import com.example.ui.design.AppCard
import com.example.ui.design.AppProgressBar
import com.example.ui.design.AppSecondaryButton
import com.example.ui.design.AppTextButton
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles
import kotlin.math.roundToInt

@Composable
internal fun OfflineVoiceSettings(store: PiperVoiceStore, language: AppLanguage) {
    val pack = PiperVoicePack.forLanguage(language)
    val operation = store.operations.collectAsState().value[pack]
    val installed = store.isInstalled(pack)
    val state = operation ?: if (installed) PiperInstallState.Installed else PiperInstallState.Missing
    OfflineVoiceCard(pack, state, installed, onDownload = { store.download(pack) }, onRemove = { store.remove(pack) })
}

@Composable
internal fun OfflineVoiceCard(
    pack: PiperVoicePack,
    state: PiperInstallState,
    installed: Boolean,
    onDownload: () -> Unit,
    onRemove: () -> Unit
) {
    val design = LocalAppDesign.current
    val palette = design.palette
    val styles = LocalAppTextStyles.current
    val uriHandler = LocalUriHandler.current
    fun t(es: String, en: String, pt: String) = when (pack.language) {
        AppLanguage.ES -> es
        AppLanguage.EN -> en
        AppLanguage.PT -> pt
    }

    AppCard(
        modifier = Modifier.padding(horizontal = design.spacing.gutter).padding(bottom = 12.dp)
            .testTag("offline_voice_pack")
    ) {
        Text(
            t("Voz natural sin conexión", "Offline voice", "Voz natural offline"),
            style = styles.headline,
            color = palette.textPrimary
        )
        Spacer(Modifier.height(6.dp))
        val voices = when (pack) {
            PiperVoicePack.SHARVARD -> "Sharvard · dos voces para guiar y responder"
            PiperVoicePack.LJ_SPEECH -> "LJ Speech · US English"
            PiperVoicePack.MIRO -> "Miro · Português do Brasil"
        }
        Text(voices, style = styles.subhead, color = palette.textPrimary)
        Text(
            pack.credit,
            style = styles.footnote,
            color = palette.textSecondary,
            modifier = Modifier.padding(top = 4.dp)
        )
        Spacer(Modifier.height(10.dp))
        val status = when (state) {
            PiperInstallState.Missing -> null
            is PiperInstallState.Downloading -> t("Descargando", "Downloading", "Baixando")
            PiperInstallState.Installing -> t("Instalando voces…", "Installing voices…", "Instalando vozes…")
            PiperInstallState.Removing -> t("Eliminando voces…", "Removing voices…", "Removendo vozes…")
            PiperInstallState.Installed -> t("Disponible sin conexión", "Ready offline", "Disponível offline")
            is PiperInstallState.Failed -> when (state.reason) {
                PiperInstallFailure.DOWNLOAD -> t("Falló la descarga. Comprueba tu conexión.", "Download failed. Check your connection.", "Falha no download. Verifique a conexão.")
                PiperInstallFailure.STORAGE -> t("Libera espacio para instalar la voz.", "Free up space to install the voice.", "Libere espaço para instalar a voz.")
                PiperInstallFailure.REMOVE -> t("No se pudo eliminar la descarga.", "Could not remove the download.", "Não foi possível remover o download.")
            }
        }
        if (status != null) {
            Row(Modifier.fillMaxWidth()) {
                Text(
                    status, style = styles.footnote, color = palette.textSecondary,
                    modifier = Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite }
                )
                if (state is PiperInstallState.Downloading) {
                    Text(
                        "${state.progress}%",
                        style = styles.footnote, color = palette.textSecondary,
                        modifier = Modifier.clearAndSetSemantics {}
                    )
                }
            }
        }
        when (state) {
            is PiperInstallState.Downloading -> AppProgressBar(
                progress = state.progress / 100f,
                modifier = Modifier.padding(top = 8.dp).progressSemantics(state.progress / 100f)
            )
            PiperInstallState.Installing, PiperInstallState.Removing -> Unit
            else -> {
                if (installed) {
                    AppSecondaryButton(
                        label = t("Eliminar descarga", "Remove download", "Remover download"),
                        onClick = onRemove,
                        modifier = Modifier.padding(top = 6.dp).testTag("offline_voice_remove")
                    )
                } else {
                    val size = (pack.downloadBytes / 1_000_000.0).roundToInt()
                    val action = if (state is PiperInstallState.Failed) t("Reintentar", "Retry download", "Tentar novamente")
                    else t("Descargar", "Download", "Baixar")
                    AppSecondaryButton(
                        label = "$action · $size MB",
                        onClick = onDownload,
                        leadingIcon = Icons.Outlined.Download,
                        modifier = Modifier.padding(top = if (status == null) 0.dp else 6.dp)
                            .testTag("offline_voice_download")
                    )
                }
            }
        }
        AppTextButton(
            label = t("Créditos de la voz", "Voice credits", "Créditos da voz"),
            onClick = { uriHandler.openUri(pack.sourceUrl) },
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}
