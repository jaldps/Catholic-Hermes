package com.example

import com.example.ui.theme.DesignLanguage
import org.junit.Assert.assertEquals
import org.junit.Test

class Catholic1IdentityContractTest {
    @Test fun allStoredIdentitiesResolveToTheOnlySelectableIdentity() {
        assertEquals(listOf(DesignLanguage.CATHOLIC1), DesignLanguage.selectable)
        val legacy = listOf(null, "", "APPLE", "LUMEN", "IVE", "CLASSIC", "TRADICIONAL",
            "GLASS", "CRISTAL", "SANCTUARY", "CATHOLIC1", "unrecognized")
        (legacy + DesignLanguage.entries.map { it.id }).forEach {
            assertEquals(it, DesignLanguage.CATHOLIC1, DesignLanguage.fromId(it))
        }
    }
}
