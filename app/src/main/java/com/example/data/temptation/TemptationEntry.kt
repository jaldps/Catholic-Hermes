package com.example.data.temptation

/** Destinations for the three widget taps. The app opens a form and waits for confirmation. */
enum class TemptationEntry(val action: String) {
    OVERVIEW("TEMPTATION_OVERVIEW"),
    VICTORY("TEMPTATION_VICTORY"),
    FALL("TEMPTATION_FALL");

    companion object {
        fun fromAction(action: String?): TemptationEntry? = entries.firstOrNull { it.action == action }
    }
}
