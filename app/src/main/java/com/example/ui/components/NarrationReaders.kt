package com.example.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.stateDescription
import com.example.data.audio.LiturgicalTtsManager
import com.example.data.audio.NarrationPhase
import com.example.data.models.AppLanguage
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.transformLatest

/**
 * The readers' part of the performance plan (F1D), each behind a switch kept in memory only.
 * Every switch off gives the readers of 2.6.15 back at once, with nothing stored or migrated.
 */
internal object NarrationReaderSwitches {
    /**
     * Rosary and chaplets: while praying aloud, each step tells the voice what the next step will
     * say, so its offline audio can be made while the current one is heard. Nothing moves ahead:
     * the next step is still spoken only when the person goes to it.
     */
    @Volatile var rosaryUpcoming = true

    /** Bible chapters and Mass readings: each passage of the listening queue announces the next one. */
    @Volatile var readingUpcoming = true

    /** «Preparing voice…» on the listen control when a voice is awaited for [PREPARING_VISIBLE_AFTER_MS] or more. */
    @Volatile var preparingIndicator = true

    /**
     * «Preparing voice…» is the listen control's state, read by TalkBack when the control is
     * focused, and never announced on its own: a cold voice would otherwise interrupt almost every
     * step of a prayer with it. Off: the state is also a polite live region, as first delivered.
     */
    @Volatile var quietPreparingState = true

    /** Settings › Reading voice: the size of the generated audio and the action that clears it. */
    @Volatile var generatedAudioControl = true

    /**
     * The outcome line under «Delete generated audio» says when deleting failed, and goes away once
     * the size read afterwards changes. Off: a failure shows nothing and the line stays, as first delivered.
     */
    @Volatile var generatedAudioOutcome = true

    /** The offline voices card checks the installed files once per install state, not at every download percent. */
    @Volatile var installedOncePerState = true
}

/** A wait shorter than this is not shown: the chime, the breath and quick audio never flash a message. */
internal const val PREPARING_VISIBLE_AFTER_MS = 250L

/**
 * True once the narration has been [NarrationPhase.PREPARING] (a voice should be heard and its
 * audio is still being made) for [afterMs] without interruption; false again as soon as it is not.
 * The chime and the breath are [NarrationPhase.ACCEPTED], so they never show anything.
 */
@OptIn(ExperimentalCoroutinesApi::class)
internal fun Flow<NarrationPhase>.preparingVisible(afterMs: Long = PREPARING_VISIBLE_AFTER_MS): Flow<Boolean> =
    transformLatest { phase ->
        emit(false)
        if (phase == NarrationPhase.PREPARING) {
            delay(afterMs)
            emit(true)
        }
    }.distinctUntilChanged()

/**
 * Whether a listen control that is [active] (it is the one narrating) should say «Preparing voice…».
 * Always false with [NarrationReaderSwitches.preparingIndicator] off or without a narrator.
 */
@Composable
internal fun rememberVoicePreparing(audio: LiturgicalTtsManager?, active: Boolean): Boolean {
    val flow = remember(audio) { audio?.phase?.preparingVisible() ?: flowOf(false) }
    val visible by flow.collectAsState(initial = false)
    return NarrationReaderSwitches.preparingIndicator && active && visible
}

/** The words of the indicator, for the screen and for TalkBack. */
internal fun preparingVoiceLabel(language: AppLanguage): String = when (language) {
    AppLanguage.ES -> "Preparando voz…"
    AppLanguage.EN -> "Preparing voice…"
    AppLanguage.PT -> "Preparando voz…"
}

/**
 * The spoken side of the indicator on a listen control: its state says [label] (read when the
 * control is focused). With [NarrationReaderSwitches.quietPreparingState] off it is also a polite
 * live region, announced as soon as it appears.
 */
internal fun SemanticsPropertyReceiver.preparingVoiceState(label: String) {
    stateDescription = label
    if (!NarrationReaderSwitches.quietPreparingState) liveRegion = LiveRegionMode.Polite
}
