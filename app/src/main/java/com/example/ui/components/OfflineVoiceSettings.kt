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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.data.audio.NarrationAudioCache
import com.example.data.audio.PiperInstallState
import com.example.data.audio.PiperInstallFailure
import com.example.data.audio.PiperVoicePack
import com.example.data.audio.PiperVoiceStore
import com.example.data.models.AppLanguage
import com.example.ui.design.AppDialog
import com.example.ui.design.AppCard
import com.example.ui.design.AppMenuChip
import com.example.ui.design.AppMenuItem
import com.example.ui.design.AppProgressBar
import com.example.ui.design.AppSecondaryButton
import com.example.ui.design.AppTextButton
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
@OptIn(ExperimentalLayoutApi::class)
internal fun OfflineVoiceSettings(store: PiperVoiceStore, language: AppLanguage) {
    var catalogLanguage by rememberSaveable(language) { mutableStateOf(language) }
    // Supertonic, the automatic voice, is offered first; a voice already downloaded is shown before it.
    val packs = remember(catalogLanguage) { PiperVoicePack.forLanguage(catalogLanguage).sortedByDescending { it.supertonic } }
    var selected by rememberSaveable(catalogLanguage) { mutableStateOf(packs.firstOrNull { store.isInstalled(it) } ?: packs.first()) }
    val pack = selected
    val operations by store.operations.collectAsState()
    // The files are checked once per install state, not at every download percent (each percent
    // is a new state object and recomposes this card). [NarrationReaderSwitches.installedOncePerState]
    // off restores the check at every recomposition.
    val stateKinds = packs.map { operations[it]?.let { state -> state::class } }
    val installedPacks = if (NarrationReaderSwitches.installedOncePerState) {
        remember(store, packs, stateKinds) { packs.filter { store.isInstalled(it) }.toSet() }
    } else packs.filter { store.isInstalled(it) }.toSet()
    val installed = pack in installedPacks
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
        if (voice.supertonic) return t(
            "Voz sintética · 5 femeninas y 5 masculinas · ES, EN y PT",
            "Synthetic voice · 5 female and 5 male · ES, EN and PT",
            "Voz sintética · 5 femininas e 5 masculinas · ES, EN e PT"
        )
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
                        else -> ready.takeIf { voice in installedPacks }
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
        if (!pack.supertonic && catalogLanguage != language) {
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
        var licenseOpen by rememberSaveable(pack) { mutableStateOf(false) }
        if (pack.supertonic) {
            val context = LocalContext.current
            Text(
                if (installed) t(
                    "Eliminar esta descarga quita las diez voces de los tres idiomas.",
                    "Removing this download removes all ten voices in all three languages.",
                    "Remover este download exclui as dez vozes dos três idiomas."
                ) else t(
                    "Voces sintéticas, generadas por un modelo de IA. Una descarga para los tres idiomas. Sin regalías, con restricciones de uso.",
                    "Synthetic voices, generated by an AI model. One download for all three languages. Royalty-free with use restrictions.",
                    "Vozes sintéticas, geradas por um modelo de IA. Um download para os três idiomas. Sem royalties, com restrições de uso."
                ), style = styles.footnote, color = palette.textSecondary, modifier = Modifier.padding(top = 4.dp)
            )
            AppTextButton(label = t("Leer licencia", "Read license", "Ler licença"), onClick = { licenseOpen = true })
            if (licenseOpen) {
                AppDialog(
                    title = "Supertonic 3 · OpenRAIL-M",
                    onDismiss = { licenseOpen = false },
                    footer = {
                        AppTextButton(label = t("Cerrar", "Close", "Fechar"), onClick = { licenseOpen = false })
                        if (!installed && (state == PiperInstallState.Missing || state is PiperInstallState.Failed)) {
                            AppTextButton(
                                label = t("Acepto y descargo", "Agree and download", "Aceitar e baixar"),
                                onClick = { licenseOpen = false; store.download(pack) },
                                modifier = Modifier.testTag("supertonic_accept")
                            )
                        }
                    }
                ) {
                    Text(t(
                        "El uso del modelo está sujeto a la sección 5 y al anexo A de esta licencia.",
                        "Use of this model is subject to section 5 and Attachment A of this license.",
                        "O uso do modelo está sujeito à seção 5 e ao anexo A desta licença."
                    ), style = styles.subhead, color = palette.textPrimary)
                    // OpenRAIL-M §4(d) and Attachment A(e): keep the copyright notice and say the voice is machine generated.
                    Text(t(
                        "Supertonic 3 · © 2026 Supertone Inc. · BigScience OpenRAIL-M. Las voces son sintéticas, generadas por un modelo de IA: si compartes audio creado con ellas, indica que es una voz generada por máquina y no la uses para hacerte pasar por nadie. Pesos INT8 convertidos para sherpa-onnx por csukuangfj; la licencia MIT de ese repositorio cubre solo el código, no el modelo.",
                        "Supertonic 3 · © 2026 Supertone Inc. · BigScience OpenRAIL-M. These are synthetic voices generated by an AI model: if you share audio made with them, say it is machine generated, and never use them to impersonate anyone. INT8 weights converted for sherpa-onnx by csukuangfj; that repository's MIT license covers its code only, not the model.",
                        "Supertonic 3 · © 2026 Supertone Inc. · BigScience OpenRAIL-M. As vozes são sintéticas, geradas por um modelo de IA: se compartilhar áudio criado com elas, indique que é uma voz gerada por máquina e não as use para se passar por ninguém. Pesos INT8 convertidos para sherpa-onnx por csukuangfj; a licença MIT desse repositório cobre só o código, não o modelo."
                    ), style = styles.footnote, color = palette.textSecondary, modifier = Modifier.padding(top = 8.dp).testTag("supertonic_notice"))
                    Text(remember { context.assets.open("supertonic-license.txt").bufferedReader().use { it.readText() } },
                        style = styles.footnote, color = palette.textPrimary, modifier = Modifier.padding(top = 10.dp))
                }
            }
        }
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
                        onClick = { if (pack.supertonic) licenseOpen = true else store.download(pack) },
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
        if (NarrationReaderSwitches.generatedAudioControl) {
            val context = LocalContext.current
            // Read again when a voice operation starts or ends (a removed voice takes its audio with it).
            val operationKinds = operations.mapValues { it.value::class }
            GeneratedAudioSettings(remember(context) { NarrationAudioCache.get(context) }, language, refreshKey = operationKinds)
        }
    }
}

/**
 * Settings › Reading voice: how much space the prayers' generated audio takes and a way to delete
 * it. It is not the voices: deleting it keeps every downloaded voice, and the audio is made again
 * the next time a prayer is heard. A file being heard is deleted as soon as it ends.
 */
@Composable
internal fun GeneratedAudioSettings(
    cache: NarrationAudioCache, language: AppLanguage, refreshKey: Any? = null,
    /** How the action deletes; tests pass one that fails. */
    clearAudio: suspend () -> NarrationAudioCache.Cleared = { cache.clear() }
) {
    val palette = LocalAppDesign.current.palette
    val styles = LocalAppTextStyles.current
    val scope = rememberCoroutineScope()
    fun t(es: String, en: String, pt: String) = when (language) {
        AppLanguage.ES -> es
        AppLanguage.EN -> en
        AppLanguage.PT -> pt
    }
    var refresh by remember { mutableIntStateOf(0) }
    var clearing by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<NarrationAudioCache.Cleared?>(null) }
    var failed by remember { mutableStateOf(false) }
    // The usage read just after the last deletion: once it differs, the outcome line is stale.
    var outcomeUsage by remember { mutableStateOf<NarrationAudioCache.Usage?>(null) }
    val usage by produceState<NarrationAudioCache.Usage?>(null, cache, refresh, refreshKey) {
        value = runCatching { cache.usage() }.getOrNull()
    }
    val readUsage = usage
    LaunchedEffect(readUsage) {
        if (NarrationReaderSwitches.generatedAudioOutcome && (result != null || failed) &&
            readUsage != null && outcomeUsage != null && readUsage != outcomeUsage) {
            result = null
            failed = false
            outcomeUsage = null
        }
    }
    val occupied = usage?.let { it.storedBytes + it.pendingDeletionBytes } ?: 0L
    Text(
        t("Audio generado", "Generated audio", "Áudio gerado"),
        style = styles.subhead, color = palette.textPrimary,
        modifier = Modifier.padding(top = 10.dp)
    )
    Text(
        t(
            "Permite que las oraciones repetidas suenen enseguida. Borrarlo libera espacio y no elimina las voces descargadas.",
            "Lets repeated prayers start right away. Deleting it frees up space and keeps your downloaded voices.",
            "Permite que as orações repetidas comecem logo. Apagá-lo libera espaço e mantém as vozes baixadas."
        ),
        style = styles.footnote, color = palette.textSecondary,
        modifier = Modifier.padding(top = 4.dp)
    )
    val size = when {
        usage == null -> null
        occupied <= 0L -> t("No hay audio generado.", "No generated audio.", "Não há áudio gerado.")
        else -> t("Ocupa ", "Uses ", "Ocupa ") + megabytes(occupied, language)
    }
    if (size != null) {
        Text(size, style = styles.footnote, color = palette.textSecondary,
            modifier = Modifier.padding(top = 4.dp).testTag("generated_audio_size"))
    }
    val done = result
    if (done != null) {
        Text(
            if (done.deferredFiles > 0) t(
                "Audio generado borrado. Lo que está sonando ahora se borrará al terminar.",
                "Generated audio deleted. What is playing now will be deleted when it ends.",
                "Áudio gerado apagado. O que está tocando agora será apagado quando terminar."
            ) else t("Audio generado borrado.", "Generated audio deleted.", "Áudio gerado apagado."),
            style = styles.footnote, color = palette.textSecondary,
            modifier = Modifier.padding(top = 4.dp).testTag("generated_audio_cleared")
                .semantics { liveRegion = LiveRegionMode.Polite }
        )
    }
    if (failed) {
        Text(
            t(
                "No se pudo borrar el audio generado. Inténtalo de nuevo.",
                "Could not delete the generated audio. Try again.",
                "Não foi possível apagar o áudio gerado. Tente novamente."
            ),
            style = styles.footnote, color = palette.textSecondary,
            modifier = Modifier.padding(top = 4.dp).testTag("generated_audio_clear_failed")
                .semantics { liveRegion = LiveRegionMode.Polite }
        )
    }
    AppTextButton(
        label = t("Borrar audio generado", "Delete generated audio", "Apagar áudio gerado"),
        enabled = !clearing && (usage?.storedFiles ?: 0) > 0,
        onClick = {
            clearing = true
            scope.launch {
                try {
                    if (NarrationReaderSwitches.generatedAudioOutcome) {
                        result = null
                        failed = false
                        val cleared = try {
                            Result.success(clearAudio())
                        } catch (cancelled: kotlinx.coroutines.CancellationException) {
                            throw cancelled
                        } catch (error: Throwable) {
                            Result.failure(error)
                        }
                        result = cleared.getOrNull()
                        failed = cleared.isFailure
                        outcomeUsage = runCatching { cache.usage() }.getOrNull()
                    } else {
                        result = runCatching { clearAudio() }.getOrNull()
                    }
                } finally {
                    clearing = false
                    refresh++
                }
            }
        },
        modifier = Modifier.padding(top = 2.dp).testTag("generated_audio_clear")
    )
}

/** «3,2 MB» / «3.2 MB»: one decimal, the language's own separator, never «0,0 MB» for a few bytes. */
internal fun megabytes(bytes: Long, language: AppLanguage): String {
    val mb = (bytes / 1_000_000.0).coerceAtLeast(0.1)
    val locale = when (language) {
        AppLanguage.ES -> java.util.Locale("es", "ES")
        AppLanguage.EN -> java.util.Locale.US
        AppLanguage.PT -> java.util.Locale("pt", "BR")
    }
    return String.format(locale, "%.1f MB", mb)
}
