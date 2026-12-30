package com.example

import com.example.data.audio.ANDROID_AUTOMATIC
import com.example.data.audio.PiperVoiceGender
import com.example.data.audio.PiperVoicePack
import com.example.data.audio.choosePiperSpeakers
import com.example.data.models.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Test

class PiperVoiceSelectionTest {
    @Test fun sharvardAlternatesTheTwoSpeakersByDefault() {
        val pack = PiperVoicePack.SHARVARD
        assertEquals(pack.speakers[0] to pack.speakers[1], choosePiperSpeakers(listOf(pack, PiperVoicePack.ALD), null, null, true))
        val female = pack.speakers[1]
        assertEquals(female to pack.speakers[0], choosePiperSpeakers(listOf(pack), female.key, null, true))
    }

    @Test fun aSinglePiperVoiceCanBePairedWithAndroidInEitherOrder() {
        for (pack in listOf(PiperVoicePack.LJ_SPEECH, PiperVoicePack.MIRO)) {
            val speaker = pack.speakers.single()
            assertEquals(speaker to null, choosePiperSpeakers(listOf(pack), null, null, true))
            assertEquals(null to speaker, choosePiperSpeakers(listOf(pack), ANDROID_AUTOMATIC, null, true))
            assertEquals(speaker to speaker, choosePiperSpeakers(listOf(pack), null, "installed-android", false))
        }
    }

    @Test fun explicitSelectionsAndRemovalKeepAndroidAvailable() {
        val piper = PiperVoicePack.SHARVARD.speakers[0]
        assertEquals(piper to null, choosePiperSpeakers(listOf(piper.pack), piper.key, "installed-android", true))
        assertEquals(null to null, choosePiperSpeakers(listOf(piper.pack), ANDROID_AUTOMATIC, ANDROID_AUTOMATIC, true))
        assertEquals(null to null, choosePiperSpeakers(emptyList(), piper.key, null, true))
    }

    @Test fun installedPacksCanAlternateAndKeepExplicitChoices() {
        val first = PiperVoicePack.LJ_SPEECH.speakers.single()
        val second = PiperVoicePack.NORMAN.speakers.single()
        val installed = listOf(first.pack, second.pack)
        assertEquals(first to second, choosePiperSpeakers(installed, null, null, true))
        assertEquals(second to first, choosePiperSpeakers(installed, second.key, first.key, true))
        assertEquals(first to null, choosePiperSpeakers(listOf(first.pack), second.key, null, true))
    }

    @Test fun eachLanguageOffersTwoVoicesOfEachGenderWithUniqueKeys() {
        for (language in AppLanguage.entries) {
            val packs = PiperVoicePack.forLanguage(language).filterNot { it.supertonic }
            assertEquals(mapOf(PiperVoiceGender.MALE to 2, PiperVoiceGender.FEMALE to 2),
                packs.flatMap { it.genders }.groupingBy { it }.eachCount())
            assertEquals(4, packs.flatMap { it.speakers }.map { it.key }.toSet().size)
        }
    }

    @Test fun automaticIsTheOwnersSupertonicPairWheneverItIsInstalled() {
        for (language in AppLanguage.entries) {
            val all = PiperVoicePack.forLanguage(language)
            val supertonic = all.single { it.supertonic }.speakers
            val first = if (language == AppLanguage.ES) 0 else 3
            val (leader, response) = choosePiperSpeakers(all, null, null, true)
            assertEquals(supertonic[first] to supertonic[9], leader to response)
            assertEquals(listOf(true, true), listOf(leader!!.label.startsWith("Supertonic F${first + 1}"), response!!.label.startsWith("Supertonic M5")))
            assertEquals(null to supertonic[9], choosePiperSpeakers(all, ANDROID_AUTOMATIC, null, true))
            assertEquals("never one voice for both unless asked", supertonic[9] to supertonic[first], choosePiperSpeakers(all, null, supertonic[first].key, true))
            // A voice chosen by hand stays, and M5 answers it.
            val mine = all.first { !it.supertonic }.speakers.first()
            assertEquals(mine to supertonic[9], choosePiperSpeakers(all, mine.key, null, true))
            assertEquals(supertonic[first] to mine, choosePiperSpeakers(all, null, mine.key, true))
        }
    }

    @Test fun multilingualVoicesShareOneDownloadButNotKeysOrLabels() {
        val packs = PiperVoicePack.entries.filter { it.supertonic }
        assertEquals(AppLanguage.entries.toSet(), packs.map { it.language }.toSet())
        assertEquals(1, packs.map { it.storageName }.distinct().size)
        assertEquals(30, packs.flatMap { it.speakers }.map { it.key }.distinct().size)
        for (pack in packs) {
            assertEquals(145295768L, pack.downloadBytes)
            assertEquals(packs, pack.sharedPacks)
            assertEquals(10, pack.speakers.map { it.label }.distinct().size)
            for (speaker in pack.speakers) {
                val other = pack.speakers[if (speaker.id < 5) 9 else if (pack.language == AppLanguage.ES) 0 else 3]
                assertEquals(speaker to other, choosePiperSpeakers(listOf(pack), speaker.key, null, true))
                assertEquals(speaker to speaker, choosePiperSpeakers(listOf(pack), speaker.key, speaker.key, true))
            }
        }
    }
}
