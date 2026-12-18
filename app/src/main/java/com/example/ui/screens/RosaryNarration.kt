package com.example.ui.screens

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.data.audio.RecitationVoiceMode
import com.example.data.models.AppLanguage
import com.example.data.models.RosaryMysteryType

// ---------------------------------------------------------------------------
// Pray-aloud mode as an explicit state machine.
//
//   Idle --Toggle--> Speaking(target) --Toggle--> Idle
//   Speaking(t) --TargetChanged(t2)--> Speaking(t2)   (speaks t2)
//   Speaking(t) --EngineReady-------->  Speaking(t)   (speaks t again)
//   Speaking(t) --ScreenLeft--------->  Idle          (stops the voice)
//
// "Speaking" is a mode, not a moment: it stays on from the play press to the
// pause press and every step change is spoken, exactly like before. What the
// engine is saying right now stays in LiturgicalTtsManager.currentlySpeaking.
// Nothing can be speaking from this screen unless the state is Speaking, and
// leaving the screen always returns to Idle: the old pair "narrationActive
// flag + whatever the engine happens to be doing" can no longer disagree.
// ---------------------------------------------------------------------------

/**
 * Everything that, if it changes while praying aloud, must re-read the
 * screen. Equality is the restart rule: a new target is spoken, an equal one
 * is not spoken twice.
 */
internal data class NarrationTarget(
    val devotion: Devotion,
    /** Null for the chaplet, which has no mysteries to choose. */
    val mysterySet: RosaryMysteryType?,
    val step: Int,
    val lang: AppLanguage,
    val voice: RecitationVoiceMode,
    /** Which chaplet of the catalogue, for [Devotion.OTHER]. */
    val chapletId: String? = null
)

internal sealed interface NarrationState {
    /** Silent: the person has not pressed play, or has paused. */
    object Idle : NarrationState {
        override fun toString() = "Idle"
    }

    /** Pray-aloud mode is on; [target] is what is being (or was last) read. */
    data class Speaking(val target: NarrationTarget) : NarrationState
}

internal sealed interface NarrationEvent {
    /** The play / pause button, pressed while [target] is on screen. */
    data class Toggle(val target: NarrationTarget) : NarrationEvent
    /** The step, devotion, set, language or voice mode changed. */
    data class TargetChanged(val target: NarrationTarget) : NarrationEvent
    /** The speech engine finished starting up. */
    object EngineReady : NarrationEvent
    /** The screen is being left or disposed. */
    object ScreenLeft : NarrationEvent
}

internal sealed interface NarrationCommand {
    data class Speak(val target: NarrationTarget) : NarrationCommand
    object Stop : NarrationCommand
}

internal data class NarrationStep(val state: NarrationState, val command: NarrationCommand? = null)

internal fun reduceNarration(state: NarrationState, event: NarrationEvent): NarrationStep = when (state) {
    NarrationState.Idle -> when (event) {
        is NarrationEvent.Toggle -> NarrationStep(NarrationState.Speaking(event.target), NarrationCommand.Speak(event.target))
        is NarrationEvent.TargetChanged, NarrationEvent.EngineReady, NarrationEvent.ScreenLeft -> NarrationStep(state)
    }
    is NarrationState.Speaking -> when (event) {
        is NarrationEvent.Toggle -> NarrationStep(NarrationState.Idle, NarrationCommand.Stop)
        is NarrationEvent.TargetChanged ->
            if (event.target == state.target) NarrationStep(state)
            else NarrationStep(NarrationState.Speaking(event.target), NarrationCommand.Speak(event.target))
        NarrationEvent.EngineReady -> NarrationStep(state, NarrationCommand.Speak(state.target))
        NarrationEvent.ScreenLeft -> NarrationStep(NarrationState.Idle, NarrationCommand.Stop)
    }
}

/** Where commands go: the screen resolves the target to a prayer and speaks it. */
internal interface NarrationSink {
    fun speak(target: NarrationTarget)
    fun stop()
}

/** Holds the [NarrationState] (observable by Compose) and runs its commands. */
internal class NarrationController(private val sink: NarrationSink) {
    var state: NarrationState by mutableStateOf(NarrationState.Idle)
        private set

    val isSpeaking: Boolean get() = state is NarrationState.Speaking

    fun dispatch(event: NarrationEvent) {
        val step = reduceNarration(state, event)
        state = step.state
        when (val c = step.command) {
            is NarrationCommand.Speak -> sink.speak(c.target)
            NarrationCommand.Stop -> sink.stop()
            null -> Unit
        }
    }
}

/** Keeps both the state machine and its engine across Activity recreation. No Activity is retained. */
internal class RosaryNarrationHolder : androidx.lifecycle.ViewModel() {
    private var engine: com.example.data.audio.LiturgicalTtsManager? = null
    private var lease: AutoCloseable? = null
    private var sink: NarrationSink? = null
    private var readyAnnounced = false
    val controller = NarrationController(object : NarrationSink {
        override fun speak(target: NarrationTarget) { sink?.speak(target) }
        override fun stop() { engine?.stop() }
    })
    fun bind(candidate: com.example.data.audio.LiturgicalTtsManager): com.example.data.audio.LiturgicalTtsManager {
        if (engine == null) {
            engine = candidate
            lease = candidate.retainForRosaryHolder()
            readyAnnounced = false
        }
        return engine!!
    }
    fun connect(current: NarrationSink) { sink = current }
    fun engineReady(ready: Boolean) {
        if (ready && !readyAnnounced) controller.dispatch(NarrationEvent.EngineReady)
        readyAnnounced = ready
    }
    fun detach(changingConfiguration: Boolean) {
        sink = null
        if (changingConfiguration) return
        controller.dispatch(NarrationEvent.ScreenLeft)
        lease?.close(); lease = null; engine = null; readyAnnounced = false
    }
    override fun onCleared() { detach(false) }
}

// ---------------------------------------------------------------------------
// What a step says aloud (performance plan, F1D). One description serves the step being spoken
// and, while praying aloud, the hint of the next one, so the hint is exactly the request the next
// step will make if the person goes to it. The hint is only audio made ahead: the step, the
// counter, the highlight, the haptics and the notification still change only when they did.
// ---------------------------------------------------------------------------

/** What one step asks the narrator to say: one voice, or leader and response. */
internal sealed interface StepSpeech {
    data class Single(val text: String) : StepSpeech
    data class Dialogue(val leader: String, val response: String) : StepSpeech

    /** The same words as the hint of a next request (see [com.example.data.audio.UpcomingSpeech]). */
    fun asUpcoming(): com.example.data.audio.UpcomingSpeech = when (this) {
        is Single -> com.example.data.audio.UpcomingSpeech.single(text)
        is Dialogue -> com.example.data.audio.UpcomingSpeech.dialogue(leader, response)
    }
}

/**
 * What [step] says aloud, as 2.6.15 read it: a prayer with a response is a dialogue; any other is
 * read in one voice, an announced mystery followed by its reflection (author and quote) and its
 * meditation.
 */
internal fun stepSpeech(step: GuideStep, lang: AppLanguage): StepSpeech =
    if (step.response.isBlank()) {
        val announcement = step.mysteryReflection?.let { reflection ->
            listOfNotNull(step.leader, reflection.author.get(lang) + ". " + reflection.quote.get(lang), step.meditation)
                .joinToString("\n\n")
        }
        StepSpeech.Single(announcement ?: step.narration)
    } else StepSpeech.Dialogue(step.leader, step.response)

/**
 * The hint for [next], the step after the one being spoken, given only while praying aloud
 * ([speaking]) and with [com.example.ui.components.NarrationReaderSwitches.rosaryUpcoming] on;
 * null after the last step. It never moves the step.
 */
internal fun upcomingStepSpeech(
    next: GuideStep?, lang: AppLanguage, speaking: Boolean,
    enabled: Boolean = com.example.ui.components.NarrationReaderSwitches.rosaryUpcoming
): com.example.data.audio.UpcomingSpeech? {
    if (!enabled || !speaking || next == null) return null
    return stepSpeech(next, lang).asUpcoming()
}

/**
 * Speaks [step] exactly as 2.6.15 did (same words, voices and [title]) and, while praying aloud
 * ([speaking]), tells the narrator what [next] will say. Only audio is made ahead: nothing here
 * changes the step, and the next step is spoken only when the person goes to it.
 */
internal fun com.example.data.audio.LiturgicalTtsManager.speakStep(
    step: GuideStep, next: GuideStep?, lang: AppLanguage, title: String, speaking: Boolean
) {
    val upcoming = upcomingStepSpeech(next, lang, speaking)
    when (val speech = stepSpeech(step, lang)) {
        is StepSpeech.Single -> speakSingle(speech.text, title = title, upcoming = upcoming)
        is StepSpeech.Dialogue -> speakDialogue(speech.leader, speech.response, title, upcoming = upcoming)
    }
}
