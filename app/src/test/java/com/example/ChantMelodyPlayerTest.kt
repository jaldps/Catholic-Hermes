package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.audio.ChantMelodyPlayer
import com.example.data.repository.ChantBook
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import android.os.Looper
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ChantMelodyPlayerTest {
    /** Changing the pitch replaces the melody: the first one, on its way out, must not say that nothing plays. */
    @Test fun changingThePitchKeepsTheNewMelodyInCharge() {
        val chant = ChantBook.read { File("src/main/assets/$it").inputStream() }.chants.first()
        val scope = MainScope()
        val player = ChantMelodyPlayer(ApplicationProvider.getApplicationContext<Context>(), scope)
        fun idle() = shadowOf(Looper.getMainLooper()).idle()
        player.play(chant, high = false); idle()
        assertEquals(chant.id, player.playing.value)
        player.play(chant, high = true); idle()
        assertEquals(chant.id, player.playing.value)
        player.stop(); idle()
        assertEquals(null, player.playing.value)
        scope.cancel()
    }
}
