package com.example

import com.example.data.audio.NarrationAudio
import com.example.data.audio.NarrationAudioCache
import com.example.data.audio.NarrationAudioIdentity
import com.example.data.audio.NarrationRole
import com.example.data.audio.PiperVoicePack
import com.example.data.audio.choosePiperSpeakers
import com.example.data.diagnostics.NarrationTrace
import com.example.data.models.AppLanguage
import com.example.data.models.RosaryMysteryType
import com.example.data.repository.PrayerAndNovenaData
import com.example.ui.screens.GuideStep
import com.example.ui.screens.NarrationFormulaCatalog
import com.example.ui.screens.Said
import com.example.ui.screens.buildMercyGuide
import com.example.ui.screens.buildRosaryGuide
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * The quantitative case of the plan (01-voces.md, F1B), simulated on the cache with a
 * fictitious producer: a five-mystery Rosary with the three opening Hail Marys, a full
 * pass with no skips, dual Piper dialogue in both halves, same language, speed and voices.
 * Only the halves of the Our Father, Hail Mary and Glory Be are counted (130 requests,
 * 6 keys). Expected with an empty cache: 6 syntheses and 124 reuses; second pass and after
 * a restart: none. Counts, not latencies: no engine runs here. Pure JVM.
 */
class NarrationAudioCacheRosaryTest {
    @get:Rule val folder = TemporaryFolder()
    private val creed = Said("Creo", "Amén.")

    private class Pass(val requests: Int, val syntheses: Int, val reused: Int, val keys: Int)

    private fun speakers(language: AppLanguage) =
        choosePiperSpeakers(PiperVoicePack.forLanguage(language), null, null, androidAvailable = false)
            .let { (leader, response) -> checkNotNull(leader) to checkNotNull(response) }

    private fun pass(cache: NarrationAudioCache, steps: List<GuideStep>, language: AppLanguage): Pass = runBlocking {
        val (leader, response) = speakers(language)
        val producer = CacheFixtures.Producer()
        var requests = 0
        var reused = 0
        val keys = mutableSetOf<String>()
        for (step in steps) {
            val formula = NarrationFormulaCatalog.match(step.leader, step.response, language) ?: continue
            for ((role, text) in listOf(NarrationRole.LEADER to step.leader, NarrationRole.RESPONSE to step.response)) {
                val speaker = if (role == NarrationRole.LEADER) leader else response
                val id = NarrationAudioIdentity.piper(formula, role, language, text, speaker, 1f, CacheFixtures.profileFor(language), CacheFixtures.BUILD)
                keys += id.key
                requests++
                cache.obtain(id, producer.produce).use { if (it.origin == NarrationAudio.Origin.REUSED) reused++ }
            }
        }
        Pass(requests, producer.calls.get(), reused, keys.size)
    }

    private fun newCache(name: String) = NarrationAudioCache(File(folder.root, name), NarrationFormulaCatalog::text, usableSpace = { 8L shl 30 }, disposer = { it() })

    @Test fun aRosaryNeedsSixSynthesesThenNone() {
        val lines = mutableListOf<String>()
        for (language in AppLanguage.entries) for (type in RosaryMysteryType.entries) {
            val mysteries = PrayerAndNovenaData.run {
                when (type) {
                    RosaryMysteryType.JOYFUL -> joyfulMysteries
                    RosaryMysteryType.SORROWFUL -> sorrowfulMysteries
                    RosaryMysteryType.GLORIOUS -> gloriousMysteries
                    RosaryMysteryType.LUMINOUS -> luminousMysteries
                }
            }
            val steps = buildRosaryGuide(mysteries, creed, language).steps
            val name = "$language-$type"
            NarrationTrace.reset()
            val cache = newCache(name)
            val first = pass(cache, steps, language)
            assertEquals("$name requests", 130, first.requests)
            assertEquals("$name keys", 6, first.keys)
            assertEquals("$name syntheses", 6, first.syntheses)
            assertEquals("$name reuses", 124, first.reused)
            assertEquals(6L, NarrationTrace.value(NarrationTrace.Count.CACHE_MISSES))
            assertEquals(124L, NarrationTrace.value(NarrationTrace.Count.CACHE_HITS))

            val second = pass(cache, steps, language)
            assertEquals("$name second pass", 0, second.syntheses)
            assertEquals(130, second.reused)

            val restarted = pass(newCache(name), steps, language)
            assertEquals("$name after a restart", 0, restarted.syntheses)
            assertEquals(130, restarted.reused)

            val stored = runBlocking { cache.usage() }
            assertEquals(6, stored.storedFiles)
            if (type == RosaryMysteryType.JOYFUL) {
                lines += "$language peticiones=${first.requests} claves=${first.keys} sintesis=${first.syntheses} " +
                    "reutilizadas=${first.reused} segunda=${second.syntheses} reinicio=${restarted.syntheses} bytes=${stored.storedBytes}"
            }
        }
        lines.forEach { println("F1B|rosario|$it") }
    }

    @Test fun theDivineMercyChapletNeedsTenSynthesesThenNone() {
        for (language in AppLanguage.entries) {
            val steps = buildMercyGuide(creed, null, language).steps
            val cache = newCache("mercy-$language")
            val first = pass(cache, steps, language)
            // Our Father 1, Hail Mary 1, Eternal Father 5, Passion 50, Holy God 3: 60 sayings, 120 halves.
            assertEquals("$language", 120, first.requests)
            assertEquals(10, first.keys)
            assertEquals(10, first.syntheses)
            assertEquals(110, first.reused)
            assertEquals(0, pass(cache, steps, language).syntheses)
            println("F1B|coronilla|$language peticiones=${first.requests} claves=${first.keys} sintesis=${first.syntheses} reutilizadas=${first.reused}")
        }
    }
}
