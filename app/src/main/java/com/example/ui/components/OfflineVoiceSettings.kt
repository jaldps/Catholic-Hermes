package com.example.ui.components

import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import com.example.ui.design.AppMenuChip
import com.example.ui.design.AppMenuItem
import com.example.ui.design.AppProgressBar
import com.example.ui.design.AppSecondaryButton
import com.example.ui.design.AppTextButton
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles
import kotlin.math.roundToInt

@Composable
@OptIn(ExperimentalLayoutApi::class)
internal fun OfflineVoiceSettings(store: PiperVoiceStore, language: AppLanguage) {
    var catalogLanguage by rememberSaveable(language) { mutableStateOf(language) }
    val packs = PiperVoicePack.forLanguage(catalogLanguage)
    var selected by rememberSaveable(catalogLanguage) { mutableStateOf(packs.first()) }
    val pack = selected
    val operations by store.operations.collectAsState()
    val installed = store.isInstalled(pack)
    val state = operations[pack] ?: if (installed) PiperInstallState.Installed else PiperInstallState.Missing

    val design = LocalAppDesign.current
    val palette = design.palette
    val styles = LocalAppTextStyles.current
    val uriHandler = LocalUriHandler.current
    fun t(es: String, en: String, pt: String) = when (language) {
        AppLanguage.ES -> es
        AppLanguage.EN -> en
        AppLanguage.PT -> pt
    }
    fun description(voice: PiperVoicePack): String {
        val genders = voice.genders.joinToString(" / ") { it.label.get(language) }
        return "${voice.accent.get(language)} · $genders"
    }
    val ready = t("Disponible sin conexión", "Ready offline", "Disponível offline")

    AppCard(
        modifier = Modifier.padding(horizontal = design.spacing.gutter).padding(bottom = 12.dp)
            .testTag("offline_voice_pack")
    ) {
        Text(
            t("Voces sin conexión", "Offline voices", "Vozes offline"),
            style = styles.headline,
            color = palette.textPrimary
        )
        Spacer(Modifier.height(10.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AppMenuChip(
                label = catalogLanguage.displayName,
                items = AppLanguage.entries.map { option ->
                    AppMenuItem(
                        option.displayName,
                        icon = Icons.Outlined.Check.takeIf { option == catalogLanguage },
                        selected = option == catalogLanguage
                    ) {
                        catalogLanguage = option
                    }
                },
                tag = "offline_voice_language",
                spokenLabel = t("Idioma de descarga", "Download language", "Idioma do download") + " · " + catalogLanguage.displayName
            )
            AppMenuChip(
                label = pack.title,
                items = packs.map { voice ->
                    val detail = description(voice)
                    val status = when (val operation = operations[voice]) {
                        is PiperInstallState.Downloading -> t("Descargando", "Downloading", "Baixando") + " ${operation.progress}%"
                        PiperInstallState.Installing -> t("Instalando…", "Installing…", "Instalando…")
                        PiperInstallState.Removing -> t("Eliminando…", "Removing…", "Removendo…")
                        else -> ready.takeIf { store.isInstalled(voice) }
                    }
                    AppMenuItem(
                        label = voice.title,
                        icon = Icons.Outlined.Check.takeIf { voice == pack },
                        selected = voice == pack,
                        supporting = listOfNotNull(detail, status).joinToString("\n"),
                        tag = "offline_voice_${voice.name.lowercase()}"
                    ) { selected = voice }
                },
                tag = "offline_voice_picker",
                spokenLabel = t("Voz para descargar", "Voice to download", "Voz para baixar") + " · " + pack.title
            )
        }
        if (catalogLanguage != language) {
            Text(
                t(
                    "Cambia el idioma de la app para usar estas voces.",
                    "Change the app language to use these voices.",
                    "Mude o idioma do app para usar estas vozes."
                ),
                style = styles.footnote,
                color = palette.textSecondary,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        Text(description(pack), style = styles.subhead, color = palette.textPrimary, modifier = Modifier.padding(top = 8.dp))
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
            PiperInstallState.Installed -> ready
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
                        onClick = { store.remove(pack) },
                        modifier = Modifier.padding(top = 6.dp).testTag("offline_voice_remove")
                    )
                } else {
                    val size = (pack.downloadBytes / 1_000_000.0).roundToInt()
                    val action = if (state is PiperInstallState.Failed) t("Reintentar", "Retry download", "Tentar novamente")
                    else t("Descargar", "Download", "Baixar")
                    AppSecondaryButton(
                        label = "$action · $size MB",
                        onClick = { store.download(pack) },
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
