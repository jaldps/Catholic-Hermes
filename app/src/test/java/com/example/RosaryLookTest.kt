package com.example

import androidx.compose.ui.graphics.Color
import com.example.ui.components.*
import com.example.ui.components.BeadKind.*
import org.junit.Assert.*
import org.junit.Test
import java.io.File

/** What the person's rosary is made of: it is stored whole, every piece has its picture, and the jewels go where they belong. */
class RosaryLookTest {
    private val rosary = listOf(CRUCIFIX, LARGE, SMALL, SMALL, SMALL) + List(5) { listOf(LARGE) + List(10) { SMALL } }.flatten() + MEDAL
    private val looks = RosarySmall.entries.flatMap { s -> RosaryLarge.entries.flatMap { l -> RosaryCross.entries.flatMap { c -> RosaryMedal.entries.flatMap { m -> RosaryMetal.entries.map { RosaryLook(s, l, c, m, it) } } } } }

    @Test fun everyLookIsStoredAndComesBack() {
        for (look in looks + RosaryLook.Drawn) assertEquals(look, RosaryLook.fromStored(look.stored))
        for (odd in listOf(null, "", "nonsense", "PEARL")) assertFalse(RosaryLook.fromStored(odd).drawn)
        assertEquals(RosaryLook.Default, RosaryLook.fromStored(null))
        assertEquals(RosarySmall.PEARL, RosaryLook.fromStored("PEARL,WHAT").small)
        assertEquals(RosaryPreset.entries.size, RosaryPreset.entries.map { it.look }.distinct().size)
    }

    @Test fun everyPieceHasItsPicture() {
        val kinds = rosary + SEPARATOR + KNOT
        val names = (looks.flatMap { rosaryPieces(rosary, emptyList(), it) + rosaryPieces(kinds, emptyList(), it) + rosaryPieces(kinds, kinds.map { Color.Red }, it) }).flatMap { it.pictures + it.before?.pictures.orEmpty() }.toSet()
        for (name in names) assertTrue(name, File("src/main/assets/beads/$name.webp").isFile)
        val unused = File("src/main/assets/beads").list()!!.map { it.removeSuffix(".webp") } - names
        assertEquals(emptyList<String>(), unused)
    }

    @Test fun theJewelledRosary() {
        val pieces = rosaryPieces(rosary, emptyList(), RosaryPreset.JEWELS.look)
        assertEquals("crossruby", pieces.first().body)
        assertEquals("the medal's front joins the crucifix to the first three", "medalblue", pieces[1].body)
        assertEquals("and its back joins them to the decades", "medalblueback", pieces[5].before!!.body)
        assertEquals(1, pieces.count { it.before != null })
        assertEquals("medalblueback", pieces.last().body)
        assertEquals(listOf("diamond", "ruby", "emerald", "topaz", "amethyst"), pieces.drop(2).filter { it.kind == LARGE }.map { it.body })
        val small = pieces.filter { it.kind == SMALL }.map { it.body }
        assertEquals(5, small.distinct().size)
        for (decade in small.drop(3).chunked(10)) assertTrue(decade.zipWithNext().none { (a, b) -> a == b })
        assertEquals(small, rosaryPieces(rosary, emptyList(), RosaryPreset.JEWELS.look).filter { it.kind == SMALL }.map { it.body })
    }

    /** At a glance and with the finger: a rosary offered whole never has large beads of the stuff of its small ones. */
    @Test fun theLargeBeadsAreOfAnotherKind() {
        for (preset in RosaryPreset.entries) {
            val pieces = rosaryPieces(rosary, emptyList(), preset.look)
            val large = pieces.drop(2).filter { it.kind == LARGE }; val small = pieces.filter { it.kind == SMALL }
            assertTrue(preset.name, large.none { l -> small.any { l.body == "big" + it.body || l.body.startsWith("bigpearl") && it.body.startsWith("pearl") } })
            assertTrue(preset.name, large.all { it.reach > 1.3f * it.radius && it.reach > 1.5f * small.first().reach })
        }
    }

    @Test fun theMedalHangsClearOfItsNeighbours() {
        for (look in looks) {
            val pieces = rosaryPieces(rosary, emptyList(), look); val thread = BeadThread(pieces)
            assertTrue(thread.along.toList().zipWithNext().all { (a, b) -> b > a })
            val join = thread.joinAt(5)!!
            assertTrue(join - thread.along[4] > pieces[4].radius + 8 && thread.along[5] - join > pieces[5].radius + 8)
            assertTrue("no gap without its chain", thread.links.size >= pieces.size)
        }
    }
}
