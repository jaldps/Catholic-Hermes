package com.example

import com.example.ui.screens.OratoryVoice
import com.example.ui.screens.VoiceLimiter
import java.io.File
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import org.junit.Assert.assertTrue
import org.junit.Test

/** Candidate VOZA-07: linear gain + peak limiter compared with 2.7.2's memoryless curve (synthetic sines). */
class VoiceLimiterTest {
    private fun thd(y: DoubleArray, f: Int, rate: Int): Double {
        fun mag(h: Int): Double {
            var re = 0.0; var im = 0.0; val w = 2 * PI * f * h / rate
            for (i in y.indices) { re += y[i] * Math.cos(w * i); im -= y[i] * Math.sin(w * i) }
            return sqrt(re * re + im * im)
        }
        return 100 * sqrt((2..9).sumOf { val m = mag(it); m * m }) / mag(1)
    }

    @Test fun whispersStayLinearAndPeaksStayBelowTheCeiling() {
        val rate = 48_000; val f = 440; val n = rate
        val out = StringBuilder("input_dbfs,gain,thd_2_7_2,thd_limiter,peak_limiter,effective_gain_limiter\n")
        var worstCeiling = 0
        for (g in listOf(2, 4, 8)) for (db in listOf(-40, -30, -20, -12, -6, 0)) {
            val a = 32767 * Math.pow(10.0, db / 20.0)
            val x = ShortArray(n) { (a * sin(2 * PI * f * it / rate)).roundToInt().toShort() }
            val old = DoubleArray(n) { OratoryVoice.amplify(x[it], g).toDouble() }
            val blocks = x.copyOf()
            val limiter = VoiceLimiter(rate)
            var i = 0
            while (i < n) { val c = minOf(240, n - i); val b = blocks.copyOfRange(i, i + c); limiter.process(b, c, g); b.copyInto(blocks, i); i += c }
            // Measure the last half second (after the limiter settles).
            val tail = DoubleArray(n / 2) { blocks[n / 2 + it].toDouble() }
            val oldTail = DoubleArray(n / 2) { old[n / 2 + it] }
            val peak = blocks.maxOf { abs(it.toInt()) }
            worstCeiling = maxOf(worstCeiling, peak)
            out.append("$db,$g,${"%.3f".format(thd(oldTail, f, rate))},${"%.3f".format(thd(tail, f, rate))},$peak,${"%.3f".format(tail.maxOf { abs(it) } / a)}\n")
            if (db <= -30) assertTrue("limiter must be linear for whispers at $db dBFS × $g", thd(tail, f, rate) < 0.5)
        }
        File("build/critico/voice").mkdirs()
        File("build/critico/voice/limiter_vs_2_7_2.csv").writeText(out.toString())
        assertTrue(worstCeiling <= VoiceLimiter.CEILING.toInt())
    }

    @Test fun fullScaleImpulsesNeverExceedTheCeiling() {
        val limiter = VoiceLimiter(16_000)
        val block = ShortArray(80) { if (it % 7 == 0) Short.MAX_VALUE else if (it % 5 == 0) Short.MIN_VALUE else 0 }
        limiter.process(block, block.size, 8)
        assertTrue(block.all { abs(it.toInt()) <= VoiceLimiter.CEILING.toInt() })
    }
}
