package com.atelier.sudoku.data.preferences

enum class EditorialTheme(val displayName: String, val description: String) {
    WARM_PAPER("Warm Paper", "Archival cream & espresso ink"),
    SLATE_INK("Slate Ink", "Architectural mineral & indigo"),
    OLED_NIGHT("OLED Night", "True black & soft ivory"),
    DYNAMIC_COLOR("Material You", "Wallpaper-derived dynamic palette")
}

enum class ThemeDarkConfig(val label: String) {
    FOLLOW_SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

data class UserPreferences(
    val theme: EditorialTheme = EditorialTheme.WARM_PAPER,
    val darkConfig: ThemeDarkConfig = ThemeDarkConfig.FOLLOW_SYSTEM,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val showTimer: Boolean = true,
    val mistakeLimitEnabled: Boolean = false,
    val autoPruneNotes: Boolean = true,
    val highlightSelected: Boolean = true,
    val highlightPeerZones: Boolean = true,
    val highlightMatchingDigits: Boolean = true,
    val highlightConflicts: Boolean = true,
    val dimCompletedDigits: Boolean = true
) {
    val maxMistakes: Int get() = 3
}
