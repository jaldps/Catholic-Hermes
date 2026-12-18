package com.example

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.ServiceConnection
import android.os.Handler
import android.os.Looper
import android.os.Message
import android.os.Messenger
import android.os.ParcelFileDescriptor
import androidx.core.os.BundleCompat
import android.speech.tts.TextToSpeech
import androidx.test.core.app.ApplicationProvider
import com.example.data.audio.LiturgicalTtsManager
import com.example.data.audio.PiperTtsService
import com.example.data.audio.PiperVoicePack
import com.example.data.audio.RecitationVoiceMode
import com.example.data.diagnostics.NarrationTrace
import com.example.data.diagnostics.NarrationTrace.Count
import com.example.data.diagnostics.NarrationTrace.Span
import com.example.data.models.AppLanguage
import com.example.data.repository.PrayerAndNovenaData
import com.example.ui.screens.GuideStep
import com.example.ui.screens.Said
import com.example.ui.screens.buildRosaryGuide
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowMediaPlayer
import org.robolectric.shadows.ShadowTextToSpeech
import org.robolectric.shadows.ShadowTrace
import java.io.File
import java.io.RandomAccessFile
import java.time.Duration
import java.util.Locale

/**
 * Baseline of the performance plan (F4a): a decade of the Rosary said aloud in
 * dialogue, through the manager's real API and the screen's own narrate rule.
 *
 * Assertions are invariants every candidate must keep: V before R, the full text,
 * the 350 / 900 ms pauses, no breath shorter than 900 ms. The cost figures of the
 * base (language applications, inventory reads, install checks, connections) are
 * printed with the prefix «BASE|» and only bounded by the base from above, so a
 * candidate may lower them but never raise them.
 *
 * The Piper engine is simulated (no ONNX, no phonemizer): its timings are virtual
 * and are never a phone latency.
 *
 * Figures of the base 2.6.15 (CI, see docs/projects/rendimiento/informes/F4a.md):
 * Android voice, per step: 1 language application, 1 inventory read, 1 options rebuild,
 * 6 install checks; on opening 1/1/1/3 (F1A: 0/0/0/0 on opening and per step). Simulated Piper (synthesis 400 ms, preparation
 * 40 ms, 2 s per WAV): 27 requests and 27 connections per decade (F1A: 1 connection), V at 790 ms from the
 * request (350 + 400 + 40) and R 1 340 ms after V ends (900 + 400 + 40).
 */
/** True only in the probe commit that reads the figures from CI (failure messages are shown there). */
internal const val BASELINE_PROBE = false

/** Prints a baseline line; in the probe, fails with it so CI shows the figures. */
internal fun reportBaseline(line: String) {
    println("BASE|$line")
    if (BASELINE_PROBE) throw AssertionError("F4A $line")
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class NarrationBaselineTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val looper get() = shadowOf(Looper.getMainLooper())
    private val engines = mutableListOf<LiturgicalTtsManager>()
    private val installed = mutableListOf<File>()

    @Before fun setUp() {
        NarrationTrace.reset()
        NarrationTrace.timelineEnabled = true
    }

    @After fun tearDown() {
        engines.forEach { it.release() }
        installed.forEach { it.deleteRecursively() }
        NarrationTrace.timelineEnabled = false
        NarrationTrace.reset()
    }

    /** The first decade (announcement, Our Father, ten Hail Marys, Glory Be, Fatima prayer). */
    private fun decade(lang: AppLanguage): List<GuideStep> =
        buildRosaryGuide(PrayerAndNovenaData.joyfulMysteries, Said("Creo", "Amén."), lang).steps.filter { it.section == 1 }

    /** What RosaryScreen.narrate says for a step, with the same language call before it. */
    private fun announcement(s: GuideStep, lang: AppLanguage): String =
        s.mysteryReflection?.let { r ->
            listOfNotNull(s.leader, r.author.get(lang) + ". " + r.quote.get(lang), s.meditation).joinToString("\n\n")
        } ?: s.narration

    private fun narrate(audio: LiturgicalTtsManager, s: GuideStep, lang: AppLanguage) {
        audio.setLanguage(lang)
        val title = "Rosario · Década 1"
        if (s.response.isBlank()) audio.speakSingle(announcement(s, lang), title = title)
        else audio.speakDialogue(s.leader, s.response, title)
    }

    private fun androidNarrator(lang: AppLanguage): LiturgicalTtsManager {
        ShadowTextToSpeech.addLanguageAvailability(Locale("es", "ES"))
        val audio = LiturgicalTtsManager(app).also { engines += it }
        audio.setLanguage(lang)
        audio.onInit(TextToSpeech.SUCCESS)
        audio.setVoiceMode(RecitationVoiceMode.DUAL_DIALOGUE)
        looper.idle()
        return audio
    }

    private fun pausesScheduled(): List<Long> =
        NarrationTrace.timeline().filter { it.phase == 'C' && it.name == Count.PAUSE_MS.label }.map { it.value }

    /** Per step cost, as printed in the baseline table. */
    private data class Cost(
        val language: Long, val inventory: Long, val options: Long, val installChecks: Long,
        val requests: Long, val androidQueued: Long, val pauses: List<Long>
    )

    private fun cost() = Cost(
        NarrationTrace.calls(Span.LANGUAGE), NarrationTrace.calls(Span.INVENTORY), NarrationTrace.calls(Span.VOICE_OPTIONS),
        NarrationTrace.calls(Span.INSTALL_CHECK), NarrationTrace.value(Count.REQUESTS), NarrationTrace.value(Count.ANDROID_QUEUED),
        pausesScheduled()
    )

    // ------------------------------------------------------------ Android voice

    @Test fun androidDialogueDecadeKeepsOrderTextAndPausesAndRecordsItsCost() {
        val lang = AppLanguage.ES
        val audio = androidNarrator(lang)
        val tts = shadowOf(ShadowTextToSpeech.getLastTextToSpeechInstance())
        val steps = decade(lang)
        assertEquals(14, steps.size)

        // The screen applies the language once when it opens (LaunchedEffect(lang)).
        NarrationTrace.reset()
        audio.setLanguage(lang)
        val opening = cost()
        println("BASE|android|apertura|idioma=${opening.language}|inventario=${opening.inventory}|opciones=${opening.options}|comprobaciones=${opening.installChecks}")

        val costs = mutableListOf<Cost>()
        steps.forEachIndexed { n, s ->
            NarrationTrace.reset()
            val spokenBefore = tts.spokenTextList.size
            narrate(audio, s, lang)
            val spoken = tts.spokenTextList.drop(spokenBefore)
            val c = cost()
            costs += c
            if (s.response.isBlank()) {
                // Read whole in one voice, with no chime and no breath.
                assertEquals(LiturgicalTtsManager.chunk(announcement(s, lang), 3900), spoken)
                assertEquals(emptyList<Long>(), c.pauses)
            } else {
                // V then R, each complete; the chime's 350 ms first and the 900 ms breath between them.
                assertEquals(listOf(s.leader, s.response), spoken)
                assertEquals(listOf(350L, 900L), c.pauses)
            }
            assertEquals(1L, c.requests)
            looper.idle()
            assertFalse("step $n must finish", audio.isPlaying.value)
            println("BASE|android|paso=$n|${s.name}|idioma=${c.language}|inventario=${c.inventory}|opciones=${c.options}|comprobaciones=${c.installChecks}|utterances=${c.androidQueued}|pausas=${c.pauses}")
        }
        println("BASE|android|decena|idioma=${costs.sumOf { it.language } + opening.language}|inventario=${costs.sumOf { it.inventory } + opening.inventory}" +
            "|opciones=${costs.sumOf { it.options } + opening.options}|comprobaciones=${costs.sumOf { it.installChecks } + opening.installChecks}" +
            "|utterances=${costs.sumOf { it.androidQueued }}|pausas=${costs.sumOf { it.pauses.size }}")

        // Base 2.6.15: one language application, one inventory read and one rebuild of the options
        // per step, and two passes over the three Spanish packs (1/1/1/6; 1/1/1/3 on opening).
        // F1A: a language already applied is not applied again and the offline voices are read
        // once per inventory, so neither the opening nor any step repeats any of that work.
        assertEquals(listOf(0L, 0L, 0L, 0L), listOf(opening.language, opening.inventory, opening.options, opening.installChecks))
        costs.forEach {
            assertEquals(0L, it.language); assertEquals(0L, it.inventory); assertEquals(0L, it.options)
            assertEquals(0L, it.installChecks)
        }
        assertEquals(0L, NarrationTrace.value(Count.ERRORS))
        val groups = costs.groupingBy { "${it.language},${it.inventory},${it.options},${it.installChecks},${it.androidQueued},${it.pauses}" }.eachCount()
        reportBaseline("android L,I,O,C,U,P open=${opening.language},${opening.inventory},${opening.options},${opening.installChecks} steps=$groups")
    }

    @Test fun rapidNextPressesSpeakOnlyTheLastStepAndDiscardOlderCallbacks() {
        val lang = AppLanguage.ES
        val audio = androidNarrator(lang)
        val tts = shadowOf(ShadowTextToSpeech.getLastTextToSpeechInstance())
        val hailMarys = decade(lang).filter { it.response.isNotBlank() }.take(5)
        NarrationTrace.reset()
        hailMarys.forEach { narrate(audio, it, lang) }
        looper.idle()
        val last = hailMarys.last()
        assertEquals(listOf(last.leader, last.response), tts.spokenTextList.takeLast(2))
        assertFalse(audio.isPlaying.value)
        assertEquals(0L, NarrationTrace.value(Count.ERRORS))
        println("BASE|saltos|5 pasos seguidos|cancelaciones=${NarrationTrace.value(Count.CANCELS)}|descartes=${NarrationTrace.value(Count.DISCARDED)}" +
            "|idioma=${NarrationTrace.calls(Span.LANGUAGE)}|inventario=${NarrationTrace.calls(Span.INVENTORY)}")
        assertTrue(NarrationTrace.value(Count.CANCELS) >= 1)
        reportBaseline("skips c=${NarrationTrace.value(Count.CANCELS)} d=${NarrationTrace.value(Count.DISCARDED)} L=${NarrationTrace.calls(Span.LANGUAGE)} I=${NarrationTrace.calls(Span.INVENTORY)} U=${NarrationTrace.value(Count.ANDROID_QUEUED)}")
    }

    // ------------------------------------------------------------ Piper, simulated engine

    /**
     * Stands in for the :piper process: each request answers READY after [synthMs] of
     * virtual time. The MediaPlayer shadow sets preparation and duration of each WAV.
     */
    private inner class SimulatedPiper(val synthMs: Long) : ContextWrapper(app) {
        val requests = mutableListOf<Pair<Int, String>>()
        var binds = 0
        var unbinds = 0
        private val main = Handler(Looper.getMainLooper())
        private val service = Messenger(Handler(Looper.getMainLooper()) { message ->
            // Only synthesis is answered, echoing the request id like the service (F1A).
            if (message.what == PiperTtsService.SYNTHESIZE) {
                val reply = message.replyTo
                val id = message.arg1
                requests += message.data.getInt("speaker") to message.data.getString("text").orEmpty()
                // Its WAV is written when it answers, like the service (the generated-audio cache checks it).
                val output = BundleCompat.getParcelable(message.data, "output", ParcelFileDescriptor::class.java)?.dup()
                main.postDelayed({
                    output?.let { writeFixtureWave(it) }
                    reply.send(Message.obtain(null, PiperTtsService.READY).apply { arg1 = id })
                }, synthMs)
            }
            true
        })

        override fun getApplicationContext(): Context = this

        override fun bindService(intent: Intent, connection: ServiceConnection, flags: Int): Boolean {
            binds++
            connection.onServiceConnected(ComponentName(app, PiperTtsService::class.java), service.binder)
            return true
        }

        override fun unbindService(connection: ServiceConnection) { unbinds++ }
    }

    private fun installSharvard(audio: LiturgicalTtsManager) {
        val pack = PiperVoicePack.SHARVARD
        val dir = audio.piperVoices.directory(pack)
        dir.mkdirs()
        installed += dir
        RandomAccessFile(File(dir, "model.onnx"), "rw").use { it.setLength(pack.modelBytes + 1) }
        RandomAccessFile(File(dir, "model.json"), "rw").use { it.setLength(pack.configBytes) }
        File(dir, "tokens.txt").writeText("fixture")
        File(dir, pack.verificationMarker).createNewFile()
    }

    /** Runs the virtual clock until silence; returns the parts the narrator showed as being read, in order. */
    private fun runUntilSilent(audio: LiturgicalTtsManager): List<String> {
        val shown = mutableListOf<String>()
        fun look() { audio.currentlySpeaking.value?.let { if (shown.lastOrNull() != it) shown += it } }
        look()
        var waited = 0L
        while (audio.isPlaying.value && waited < 120_000) { looper.idleFor(Duration.ofMillis(5)); waited += 5; look() }
        assertFalse("narration must end", audio.isPlaying.value)
        return shown
    }

    private fun spans(name: String) = NarrationTrace.timeline().filter { it.name == name && it.phase != 'C' }

    @Test fun piperDialogueDecadeWithSimulatedEngineKeepsTheBreathAndMeasuresTheGap() {
        val synthMs = 400L; val playMs = 2_000; val prepareMs = 40
        ShadowMediaPlayer.setMediaInfoProvider { ShadowMediaPlayer.MediaInfo(playMs, prepareMs) }
        val piper = SimulatedPiper(synthMs)
        val lang = AppLanguage.ES
        ShadowTextToSpeech.addLanguageAvailability(Locale("es", "ES"))
        val audio = LiturgicalTtsManager(piper).also { engines += it }
        audio.useInlineAudio(File(app.cacheDir, "baseline-audio").also { installed += it })
        installSharvard(audio)
        audio.setLanguage(lang)
        audio.onInit(TextToSpeech.SUCCESS)
        audio.setVoiceMode(RecitationVoiceMode.DUAL_DIALOGUE)
        looper.idle()
        val sharvard = PiperVoicePack.SHARVARD.speakers
        val rows = mutableListOf<String>()

        decade(lang).forEachIndexed { n, s ->
            NarrationTrace.reset()
            val requestsBefore = piper.requests.size
            val bindsBefore = piper.binds
            narrate(audio, s, lang)
            val accepted = NarrationTrace.timeline().first { it.name == Count.REQUESTS.label }.atNanos
            val shown = runUntilSilent(audio)
            val sent = piper.requests.drop(requestsBefore)
            val play = spans(Span.PLAYBACK.label)
            val starts = play.filter { it.phase == 'B' }.map { it.atNanos }
            val ends = play.filter { it.phase == 'E' }.map { it.atNanos }
            val binds = piper.binds - bindsBefore
            assertEquals(0L, NarrationTrace.value(Count.ANDROID_FALLBACKS))
            if (s.response.isBlank()) {
                // One voice, cut at the Piper limit, nothing lost or reordered.
                val whole = announcement(s, lang).replace(Regex("\\s+"), " ").trim()
                assertTrue(sent.all { it.first == sharvard[0].id && it.second.length <= PiperTtsService.MAX_TEXT })
                assertEquals(whole, sent.joinToString(" ") { it.second }.replace(Regex("\\s+"), " ").trim())
                assertEquals(sent.size, starts.size)
                assertEquals(listOf(announcement(s, lang)), shown)
                val firstMs = (starts.first() - accepted) / 1_000_000
                val gaps = starts.drop(1).zip(ends).map { (b, e) -> (b - e) / 1_000_000 }
                // Never worse than the base: no chime here, synthesis and preparation before each chunk.
                assertTrue(firstMs <= synthMs + prepareMs + 5)
                assertTrue(gaps.all { it <= synthMs + prepareMs + 5 })
                println("BASE|piper|paso=$n|${s.name}|fragmentos=${sent.size}|conexiones=$binds|primer_sonido_ms=$firstMs" +
                    "|huecos_entre_fragmentos_ms=${starts.drop(1).zip(ends).map { (b, e) -> (b - e) / 1_000_000 }}")
                rows += "s${sent.size}/$binds/$firstMs/${starts.drop(1).zip(ends).map { (b, e) -> (b - e) / 1_000_000 }}"

            } else {
                // Each half heard once, V before R. A cached half may skip its request (F1B), never its playback.
                assertEquals(listOf(s.leader, s.response), shown)
                assertEquals(2, starts.size)
                assertTrue(sent.size <= 2)
                assertEquals(listOf(sharvard[0].id to s.leader, sharvard[1].id to s.response).filter { it in sent }, sent)
                val toVoiceMs = (starts[0] - accepted) / 1_000_000
                val breathMs = (starts[1] - ends[0]) / 1_000_000
                // The chime's 350 ms are kept, and the response never invades the 900 ms breath.
                assertTrue("V at $toVoiceMs ms", toVoiceMs >= 350)
                assertTrue("breath of $breathMs ms", breathMs >= 900)
                // Never worse than the base, where both waits are added to synthesis and preparation.
                assertTrue(toVoiceMs <= 350 + synthMs + prepareMs + 5)
                assertTrue(breathMs <= 900 + synthMs + prepareMs + 5)
                println("BASE|piper|paso=$n|${s.name}|conexiones=$binds|toque_a_V_ms=$toVoiceMs|fin_V_a_inicio_R_ms=$breathMs" +
                    "|adicional_V_ms=${toVoiceMs - 350}|adicional_R_ms=${breathMs - 900}")
                rows += "d$binds/$toVoiceMs/$breathMs"

            }
            // Base: one connection per request. A shared connection (F1A) may lower it.
            assertTrue(binds <= sent.size)
        }
        assertTrue(piper.unbinds <= piper.binds)
        // Base: 27 connections for 27 requests. F1A: one connection serves the whole decade.
        assertEquals(1, piper.binds)
        val traced = ShadowTrace.getPreviousAsyncSections().map { it.sectionName }.toSet()
        for (name in listOf(Span.PIPER_REQUEST, Span.CONNECT, Span.PLAYER_PREPARE, Span.PLAYBACK, Span.CHIME_WAIT, Span.BREATH_WAIT, Span.PART))
            assertTrue("Perfetto section ${name.label}", name.label in traced)
        println("BASE|piper|motor simulado|sintesis_ms=$synthMs|preparacion_ms=$prepareMs|reproduccion_ms=$playMs|peticiones=${piper.requests.size}|conexiones=${piper.binds}")
        reportBaseline("piper req=${piper.requests.size} binds=${piper.binds} rows=${rows.groupingBy { it }.eachCount()}")
    }
}
