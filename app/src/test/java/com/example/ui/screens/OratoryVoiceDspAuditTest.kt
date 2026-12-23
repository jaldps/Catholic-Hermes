package com.example.ui.screens

import java.io.File
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.log10
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Plain JVM measurement of OratoryVoice.amplify, the only processing between microphone and headset.
 * Writes build/critico/voice/dsp_transfer.csv and dsp_thd.csv. Synthetic signals only.
 */
class OratoryVoiceDspAuditTest {
    private val gains = listOf(1, 2, 4, 6, 8)
    private val levelsDb = listOf(-60, -50, -40, -36, -30, -24, -20, -18, -12, -6, -3, 0)

    private fun amplitude(db: Int) = (32767 * Math.pow(10.0, db / 20.0)).roundToInt().coerceIn(1, 32767)

    @Test fun transferCurveAndCeiling() {
        val out = StringBuilder("input_dbfs,input_peak,gain,output_peak,effective_gain,output_dbfs\n")
        var ceiling = 0
        for (g in gains) for (db in levelsDb) {
            val a = amplitude(db)
            val y = abs(OratoryVoice.amplify(a.toShort(), g).toInt())
            ceiling = maxOf(ceiling, y)
            out.append("$db,$a,$g,$y,${"%.3f".format(y.toDouble() / a)},${"%.2f".format(20 * log10(maxOf(y, 1) / 32767.0))}\n")
        }
        // Full negative scale must not overflow or flip sign.
        for (g in 1..8) {
            val neg = OratoryVoice.amplify(Short.MIN_VALUE, g).toInt()
            assertTrue("negative full scale stays negative at $g×", neg < 0)
            ceiling = maxOf(ceiling, abs(neg))
        }
        out.append("# ceiling over all inputs and gains: $ceiling (${"%.2f".format(20 * log10(ceiling / 32767.0))} dBFS)\n")
        File("build/critico/voice").mkdirs()
        File("build/critico/voice/dsp_transfer.csv").writeText(out.toString())
        assertTrue(ceiling <= 16384)
    }

    /** Total harmonic distortion of a 440 Hz sine through the memoryless limiter, via a DFT of 1 s at 48 kHz. */
    @Test fun harmonicDistortionOfTheLimiter() {
        val rate = 48000
        val f = 440
        val n = rate
        val out = StringBuilder("input_dbfs,gain,thd_percent\n")
        for (g in gains) for (db in listOf(-40, -30, -20, -12, -6, 0)) {
            val a = amplitude(db)
            val y = DoubleArray(n) { OratoryVoice.amplify((a * sin(2 * PI * f * it / rate)).roundToInt().toShort(), g).toDouble() }
            fun mag(h: Int): Double {
                var re = 0.0; var im = 0.0
                val w = 2 * PI * f * h / rate
                for (i in 0 until n) { re += y[i] * Math.cos(w * i); im -= y[i] * Math.sin(w * i) }
                return sqrt(re * re + im * im)
            }
            val fundamental = mag(1)
            val harmonics = sqrt((2..9).sumOf { val m = mag(it); m * m })
            out.append("$db,$g,${"%.3f".format(100 * harmonics / fundamental)}\n")
        }
        File("build/critico/voice").mkdirs()
        File("build/critico/voice/dsp_thd.csv").writeText(out.toString())
    }

    @Test fun processingCostPerBlock() {
        val block = ShortArray(480) { (3000 * sin(2 * PI * 440 * it / 48000)).roundToInt().toShort() }
        repeat(20000) { for (i in block.indices) block[i] = OratoryVoice.amplify(block[i], 4) } // warm-up
        val runs = 200000
        val t0 = System.nanoTime()
        for (r in 0 until runs) for (i in block.indices) block[i] = OratoryVoice.amplify(block[i], 4)
        val perBlockUs = (System.nanoTime() - t0) / 1e3 / runs
        File("build/critico/voice").mkdirs()
        File("build/critico/voice/dsp_cost.txt").writeText(
            "JVM on the CI runner (not ART on a phone): ${"%.3f".format(perBlockUs)} µs per 480-sample block (10 ms of audio)\n")
        assertTrue(perBlockUs < 1000)
    }
}
