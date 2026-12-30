package com.example

import com.example.data.repository.ChapletGroup
import com.example.data.repository.ChapletPurpose
import com.example.data.repository.forPurpose
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Every purpose lists real chaplets once, in three languages, and the departed are never left out of theirs. */
class ChapletPurposesTest {
    @Test fun everyIdExistsOnceAndEveryPurposeHasSomethingToPray() {
        ChapletPurpose.entries.forEach { t ->
            assertEquals("${t.key} repeats a chaplet", t.chapletIds.size, t.chapletIds.toSet().size)
            assertEquals("${t.key} names a missing chaplet", t.chapletIds, chapletFileCatalog.forPurpose(t).map { it.id })
            assertTrue("${t.key} is too short to be a group", t.chapletIds.size >= 3)
            listOf(t.title, t.summary).forEach { assertTrue(t.key, it.es.isNotBlank() && it.en.isNotBlank() && it.pt.isNotBlank()) }
            assertEquals(t, ChapletPurpose.parse(t.key))
        }
        assertEquals(ChapletPurpose.entries.size, ChapletPurpose.entries.map { it.key }.toSet().size)
    }

    @Test fun theDepartedGroupIsWhollyUnderItsPurpose() {
        val group = chapletFileCatalog.inGroup(ChapletGroup.DEPARTED).map { it.id }
        assertTrue(ChapletPurpose.DEPARTED.chapletIds.containsAll(group))
    }
}
