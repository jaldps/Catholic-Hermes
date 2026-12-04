package com.example

import androidx.compose.runtime.saveable.SaverScope
import com.example.data.models.AppLanguage
import com.example.data.models.RosaryMysteryType
import com.example.data.repository.ChapletContent
import com.example.data.repository.ChapletPrayers
import com.example.data.repository.PrayerAndNovenaData
import com.example.data.repository.PrayerDetailsCatalog
import com.example.ui.screens.ChapletPlan
import com.example.ui.screens.Devotion
import com.example.ui.screens.PrayerGuide
import com.example.ui.screens.RosaryEvent
import com.example.ui.screens.RosarySession
import com.example.ui.screens.RosarySessionStore
import com.example.ui.screens.Said
import com.example.ui.screens.buildChapletGuide
import com.example.ui.screens.buildMercyGuide
import com.example.ui.screens.buildRosaryGuide
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Owner's report (30-nov-2026): «revisa las coronillas, no fluyen bien: cuando voy controlando se
 * devuelven en la figura, comienzan la cuenta no en el inicio». Every devotion of the screen — the
 * Rosary, the Divine Mercy chaplet and the 55 chaplets — is walked from its first prayer to its last
 * and back through the same reducer the screen uses, and the bead reel must follow without ever
 * going back.
 */
class ChapletWalkInvariantsTest {
    private val catalog = chapletFileCatalog
    private val prayers = ChapletPrayers.of(PrayerDetailsCatalog.default.mergeInto(PrayerAndNovenaData.vaticanOfficialPrayers))
    private val today = RosaryMysteryType.JOYFUL
    private val creed = Said("I believe in God", "Amen.")

    private fun guides(): List<Pair<String, Pair<Devotion, PrayerGuide>>> =
        listOf(
            "rosary" to (Devotion.ROSARY to buildRosaryGuide(PrayerAndNovenaData.joyfulMysteries, creed, AppLanguage.ES)),
            "mercy" to (Devotion.MERCY to buildMercyGuide(creed, Said("Opening", "Resp"), AppLanguage.ES))
        ) + catalog.all.map { it.id to (Devotion.OTHER to buildChapletGuide(it, AppLanguage.ES, prayers).guide) }

    private fun opened(devotion: Devotion, id: String): RosarySession = when (devotion) {
        Devotion.OTHER -> RosarySession().reduce(RosaryEvent.PickChaplet(id), StubSteps, today)
        else -> RosarySession(devotion = devotion)
    }

    private object StubSteps : com.example.ui.screens.StepMap {
        override val stepCount = 1
        override fun isOptional(index: Int) = false
    }

    @Test fun everyDevotionWalksForwardOneStepAtATimeAndTheReelNeverGoesBack() {
        val problems = mutableListOf<String>()
        guides().forEach { (id, pair) ->
            val (devotion, guide) = pair
            var session = opened(devotion, id)
            assertEquals("$id opens on its first prayer", 0, session.step)
            val seen = mutableListOf(session.step)
            while (true) {
                val next = session.reduce(RosaryEvent.Next, guide, today)
                if (next.step == session.step) break
                if (next.step != session.step + 1) problems += "$id: Next went ${session.step} → ${next.step}"
                val from = guide.steps[session.step].bead
                val to = guide.steps[next.step].bead
                if (to < from) problems += "$id: the reel went back from bead $from to $to at step ${next.step}"
                session = next
                seen += session.step
            }
            assertEquals("$id visits every step once", (0 until guide.stepCount).toList(), seen)
            // Back to the start, one step at a time.
            while (session.step > 0) {
                val back = session.reduce(RosaryEvent.Previous, guide, today)
                assertEquals("$id: Previous moves one step", session.step - 1, back.step)
                session = back
            }
            assertEquals(session, session.reduce(RosaryEvent.Previous, guide, today))
        }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }

    @Test fun theFirstBeadOfEveryChapletIsWhereTheFirstPrayerIsSaid() {
        catalog.all.forEach { c ->
            val plan = ChapletPlan(c)
            if (!c.hasBeads) return@forEach
            val first = plan.steps.first().bead
            // Nothing before the first prayer's bead is ever prayed on: the count starts there.
            assertTrue("${c.id}: a later step rests before the first one", plan.steps.all { it.bead >= first })
            assertEquals("${c.id}: the first bead is the first one prayed on", first, plan.beads.indices.first { it !in plan.dimmed })
        }
    }

    @Test fun groupsCountFromOneToTheirTotalInOrder() {
        val problems = mutableListOf<String>()
        guides().forEach { (id, pair) ->
            val steps = pair.second.steps
            steps.forEachIndexed { i, s ->
                if (s.repetition !in 1..s.count) problems += "$id step $i: ${s.repetition} of ${s.count}"
            }
            // A run of the same prayer counts 1, 2, … n with nothing skipped or repeated.
            steps.indices.filter { steps[it].count > 1 && steps[it].repetition == 1 }.forEach { start ->
                val same = steps.drop(start).filter { it.name == steps[start].name && it.leader == steps[start].leader }.take(steps[start].count)
                if (same.map { it.repetition } != (1..steps[start].count).toList()) problems += "$id step $start: ${same.map { it.repetition }}"
            }
        }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }

    @Test fun prayersSaidTogetherOnEachBeadAlternateBeadByBead() {
        // «On each of the 14 beads: O Mary conceived without sin … + St Maximilian, pray for us».
        val max = ChapletPlan(catalog.get("maximiliano-coronilla")!!)
        val onBeads = max.steps.drop(1)
        assertEquals(28, onBeads.size)
        onBeads.chunked(2).forEachIndexed { i, (a, b) ->
            assertEquals(1, a.def); assertEquals(2, b.def)
            assertEquals(i + 1, a.repetition); assertEquals(i + 1, b.repetition)
            assertEquals(a.bead, b.bead)
        }
        assertEquals((0 until 14).map { onBeads[0].bead + it }, onBeads.chunked(2).map { it[0].bead })
        // Star of the Sea: Hail Mary and its two invocations on each of the twelve beads, once round.
        val star = ChapletPlan(catalog.get("estrella-mar-coronilla")!!)
        val crown = star.steps.filter { it.def >= 5 }
        assertEquals(36, crown.size)
        assertEquals(12, crown.map { it.bead }.distinct().size)
        assertTrue(crown.chunked(3).all { t -> t.map { it.def } == listOf(5, 6, 7) && t.map { it.bead }.distinct().size == 1 })
        // Saint Raphael: «Holy, holy, holy» and the Glory Be on each of the nine beads.
        val raphael = ChapletPlan(catalog.get("san-rafael-coronilla")!!)
        val nine = raphael.steps.filter { it.def in 2..3 }
        assertTrue(nine.chunked(2).all { (a, b) -> a.def == 2 && b.def == 3 && a.bead == b.bead })
        assertEquals(9, nine.map { it.bead }.distinct().size)
    }

    @Test fun aGloryBeOnAPassedBeadGuidesTheReaderToTheBeadInHand() {
        val c = catalog.get("lourdes-rosario")!!
        val glory = c.steps.indexOfFirst { (it.content as? ChapletContent.PrayerRef)?.id == "glory_be" && it.bead == 5 }
        for ((language, hint) in listOf(
            AppLanguage.ES to "En la cuenta actual.",
            AppLanguage.EN to "On the current bead.",
            AppLanguage.PT to "Na conta atual."
        )) {
            val g = buildChapletGuide(c, language, prayers)
            val at = g.plan.steps.indexOfFirst { it.def == glory }
            assertEquals("rests on the tenth Hail Mary's bead", g.plan.steps[at - 1].bead, g.plan.steps[at].bead)
            assertEquals("records the bead from the source", g.plan.beads.indexOfFirst { it.group == 5 }, g.plan.steps[at].home)
            assertEquals(hint, g.guide.steps[at].rubric)
            assertNull(g.guide.steps[at].chapletRubric)
        }
    }

    @Test fun offStrandPrayersKeepTheirOriginalInstructionsInEveryLanguage() {
        for ((id, rubric) in listOf(
            "pasiones-cristo-rosario" to "En las tres últimas cuentas",
            "san-antonio-padua-coronilla" to "Tomando la medalla del Santo en la mano",
            "san-charbel" to "En la medalla de S. Charbel",
            "santa-rita-coronilla" to "Haz tu petición"
        )) {
            val chaplet = catalog.get(id)!!
            val source = chaplet.steps.single { it.bead == null && it.rubric?.es == rubric }.rubric!!
            for (language in AppLanguage.entries) {
                val guide = buildChapletGuide(chaplet, language, prayers)
                val at = guide.plan.steps.indexOfFirst { chaplet.steps[it.def].rubric == source }
                val step = guide.guide.steps[at]
                assertEquals("$id ($language)", source.get(language), step.rubric)
                assertEquals(source.get(language), step.chapletRubric)
            }
        }
    }

    @Test fun theOpeningHintNamesTheLargeBeadAfterTheMedalOnlyWhenTheFirstPrayerIsAssignedThere() {
        val dimpna = buildChapletGuide(catalog.get("santa-dimpna-coronilla")!!, AppLanguage.ES, prayers)
        val message = "Empieza en la primera cuenta grande, después de la medalla."
        val first = dimpna.guide.steps.first()
        assertEquals(message, first.rubric.lineSequence().first())
        assertEquals(dimpna.plan.chaplet.steps.first().rubric?.es, first.rubric.lineSequence().last())
        assertEquals(first.rubric, first.chapletRubric)
        assertTrue(dimpna.guide.steps.drop(1).none { it.rubric.contains(message) })
    }

    @Test fun offStrandOpeningAndClosingWithoutInstructionsDoNotGetABeadHint() {
        for (language in AppLanguage.entries) {
            val spirit = buildChapletGuide(catalog.get("rosario-espiritu-santo")!!, language, prayers)
            val rita = buildChapletGuide(catalog.get("santa-rita-coronilla")!!, language, prayers)
            for (step in listOf(spirit.guide.steps.first(), rita.guide.steps.last())) {
                assertEquals("", step.rubric)
                assertNull(step.chapletRubric)
            }
        }
    }

    @Test fun tappingTheBeadInHandKeepsThePlaceAndOtherBeadsGoToTheirFirstPrayer() {
        val g = buildRosaryGuide(PrayerAndNovenaData.joyfulMysteries, creed, AppLanguage.EN)
        val medal = g.steps.last().bead
        val onMedal = g.steps.indices.filter { g.steps[it].bead == medal }
        assertNull(g.stepForBead(medal, onMedal[3]))
        assertEquals(onMedal.first(), g.stepForBead(medal, 0))
        assertEquals(g.firstStepOn(1), g.stepForBead(1, onMedal[3]))
    }

    @Test fun aFinishedChapletStartsOverWhenPickedAgainAndAnotherStartsAtItsFirstPrayer() {
        val id = "san-charbel"
        val plan = ChapletPlan(catalog.get(id)!!)
        val start = RosarySession().reduce(RosaryEvent.PickChaplet(id, plan.stepCount), plan, today)
        assertEquals(0, start.step)
        val midway = start.reduce(RosaryEvent.GoTo(5), plan, today)
        assertEquals(5, midway.reduce(RosaryEvent.PickChaplet(id, plan.stepCount), plan, today).chapletStep)
        val finished = start.reduce(RosaryEvent.GoTo(plan.stepCount - 1), plan, today)
        assertEquals(0, finished.reduce(RosaryEvent.PickChaplet(id, plan.stepCount), plan, today).chapletStep)
        // Another chaplet never inherits the index of the one before.
        val other = ChapletPlan(catalog.get("santa-faz-coronilla")!!)
        val switched = midway.reduce(RosaryEvent.PickChaplet("santa-faz-coronilla", other.stepCount), other, today)
        assertEquals(0, switched.step)
        assertEquals("santa-faz-coronilla", switched.chapletId)
    }

    @Test fun aRestoredSessionResumesOnTheSameStepOfEveryDevotion() {
        val scope = SaverScope { true }
        guides().forEach { (id, pair) ->
            val (devotion, guide) = pair
            val mid = opened(devotion, id).reduce(RosaryEvent.GoTo(guide.stepCount / 2), guide, today)
            val saved = with(RosarySession.Saver) { scope.save(mid) }!!
            val restored = RosarySession.Saver.restore(saved)!!
            assertEquals(id, mid, restored)
            assertEquals(id, guide.stepCount / 2, restored.step)
        }
    }

    @Test fun originalSavedPositionsFollowThePrayerInTheCorrectedOrder() {
        fun migrated(id: String, step: Int) = RosarySessionStore.fromOriginalChapletOrder(id, step)
        assertEquals(3, migrated("corona-san-miguel-raccolta", 2)) // first Our Father
        assertEquals(2, migrated("corona-san-miguel-raccolta", 6)) // first salutation
        assertEquals(5, migrated("conversion-coronilla", 16)) // first large-bead Hail Mary
        assertEquals(6, migrated("conversion-coronilla", 15)) // first large-bead invocation
        assertEquals(18, migrated("madre-eucaristia-coronilla", 23)) // restart the corrected decade
        assertEquals(69, migrated("madre-eucaristia-coronilla", 65)) // final prayer
        assertEquals(6, migrated("estrella-mar-coronilla", 17)) // first invocation
        assertEquals(2, migrated("maximiliano-coronilla", 15)) // first St Maximilian response
        assertEquals(5, migrated("san-rafael-coronilla", 13)) // first Glory Be
        assertEquals(5, migrated("san-charbel", 5))
    }
}
