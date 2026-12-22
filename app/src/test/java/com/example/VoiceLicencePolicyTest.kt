// Critic 2.7.2 (docs/review/catholic1-2.7.2): proposed by the audit to reproduce a finding; expected to fail on bb112e6.
package com.example

import com.example.data.audio.PiperVoicePack
import org.junit.Assert.assertTrue
import org.junit.Test

/** Offline voices must be redistributable without non-commercial or no-derivatives terms. */
class VoiceLicencePolicyTest {
    @Test
    fun noPackIsNonCommercialOrNoDerivatives() {
        val restricted = PiperVoicePack.entries.filter { pack ->
            Regex("""\bNC\b|\bND\b|non-?commercial""", RegexOption.IGNORE_CASE).containsMatchIn(pack.credit)
        }
        assertTrue("Restricted voice licences: ${restricted.map { it.model }}", restricted.isEmpty())
    }
}
