package com.example.ui.components

import android.media.AudioAttributes
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import android.view.HapticFeedbackConstants
import android.view.View
import com.example.data.prefs.RosaryLargeBeadFeedback

/** Tactile feedback when the reader takes a physical bead in hand. */
internal object RosaryBeadHaptics {
    private const val LONG_MS = 145L
    private const val GAP_MS = 180L
    private const val SHORT_MS = 24L

    /** A second prayer on a shared bead still acknowledges the advance, without
     * replaying a large bead's entire numbered pattern. */
    internal fun feedbackFor(previousStep: Int, previousBead: Int, step: Int, bead: Int, kind: BeadKind?): Boolean? {
        if (previousStep == step && previousBead == bead) return null
        return kind == BeadKind.LARGE && previousBead != bead
    }

    fun play(view: View, isLargeBead: Boolean, groupNumber: Int, mode: RosaryLargeBeadFeedback) {
        if (!view.isHapticFeedbackEnabled) return
        val context = view.context
        if (Settings.System.getInt(context.contentResolver, Settings.System.HAPTIC_FEEDBACK_ENABLED, 1) == 0) return
        // Some devices do not implement the keyboard-tap effect. Fall back to
        // a short touch vibration rather than losing feedback on those beads.
        if (!isLargeBead && view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)) return

        @Suppress("DEPRECATION")
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            context.getSystemService(Vibrator::class.java)
        }
        if (vibrator == null || !vibrator.hasVibrator()) return

        val timings = if (isLargeBead) pattern(mode, groupNumber) else longArrayOf(0L, SHORT_MS)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            vibrator.vibrate(
                VibrationEffect.createWaveform(timings, -1),
                VibrationAttributes.createForUsage(VibrationAttributes.USAGE_TOUCH)
            )
        } else {
            val attributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .build()
            @Suppress("DEPRECATION")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createWaveform(timings, -1), attributes)
            } else {
                vibrator.vibrate(timings, -1, attributes)
            }
        }
    }

    internal fun pattern(mode: RosaryLargeBeadFeedback, groupNumber: Int): LongArray = when (mode) {
        RosaryLargeBeadFeedback.LONG -> longArrayOf(0L, LONG_MS)
        RosaryLargeBeadFeedback.COUNTED -> {
            val pulses = groupNumber.coerceAtLeast(1)
            LongArray(pulses * 2) { i ->
                when {
                    i == 0 -> 0L
                    i % 2 == 0 -> GAP_MS
                    else -> LONG_MS
                }
            }
        }
    }
}
