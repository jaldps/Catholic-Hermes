package com.example

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.data.backup.BackupData
import com.example.data.backup.BackupException
import com.example.data.backup.BackupPreference
import com.example.data.backup.BackupPreferenceGroup
import com.example.data.backup.BackupPreferences
import com.example.data.backup.BackupValidation
import com.example.data.bookmarks.ReadingBookmark
import com.example.data.bookmarks.ReadingBookmarkCodec
import com.example.data.bookmarks.ReadingReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class ReadingBookmarkCodecTest {
    private val key = "reading_bookmark/bible/JHN/1"

    @Test fun stableKeysAndRoundTrip() {
        listOf(
            ReadingReference.Bible("JHN", 1),
            ReadingReference.Bible("JHN", 1, 13),
            ReadingReference.Catechism(27),
            ReadingReference.Prayer("morning_offering"),
            ReadingReference.Novena("holy_spirit", 3)
        ).forEach { reference ->
            val bookmark = ReadingBookmark(reference, "Saved title", 123L)
            val raw = ReadingBookmarkCodec.encode(bookmark)
            assertEquals(bookmark, ReadingBookmarkCodec.decode(ReadingBookmarkCodec.preferenceKey(reference), raw))
            assertNull(ReadingBookmarkCodec.decode("reading_bookmark/wrong", raw))
        }
        assertEquals(key, ReadingBookmarkCodec.preferenceKey(ReadingReference.Bible("JHN", 1, 13)))
    }

    @Test fun backupAcceptsLegacyAndKeepsFutureBookmarksOpaque() {
        BackupValidation.validate(backup())
        val p = BackupPreference("reading_bookmark/mass/example", "STRING", """{"kind":"mass","target":"example"}""")
        BackupValidation.validate(backup(p))
        assertEquals(listOf(settings(p)), BackupPreferences.merge(listOf(settings()), listOf(settings(p))))
        assertNull(ReadingBookmarkCodec.decode(p.key, p.value!!))
    }

    @Test fun badShapesAreRejected() {
        listOf("[]", """{"kind":""}""", """{"kind":2}""", """{"kind":null}""",
            """{"kind":"mass","extra":"${"é".repeat(2049)}"}"""
        ).forEach { raw ->
            assertThrows(BackupException::class.java) { BackupValidation.validate(backup(BackupPreference(key, "STRING", raw))) }
        }
        assertThrows(BackupException::class.java) { BackupValidation.validate(backup(BackupPreference(key, "BOOLEAN", "true"))) }
    }

    @Test fun mergeKeepsNewestTimestampInEitherDirection() {
        fun mark(verse: Int, date: Long) = BackupPreference(key, "STRING",
            ReadingBookmarkCodec.encode(ReadingBookmark(ReadingReference.Bible("JHN", 1, verse), "John", date)))
        val older = settings(mark(3, 2L))
        val newer = settings(mark(13, 4L))
        assertEquals(listOf(newer), BackupPreferences.merge(listOf(older), listOf(newer)))
        assertEquals(listOf(newer), BackupPreferences.merge(listOf(newer), listOf(older)))
    }

    private fun settings(vararg preferences: BackupPreference) = BackupPreferenceGroup("settings", preferences.toList())

    private fun backup(vararg preferences: BackupPreference) = BackupData(
        1, 5, 123L, emptyList(), emptyList(), emptyList(), emptyList(), emptyList(),
        emptyList(), emptyList(), emptyList(), emptyList(), listOf(settings(*preferences))
    )
}
