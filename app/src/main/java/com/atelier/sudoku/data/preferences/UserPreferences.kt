package com.atelier.sudoku.data.preferences

enum class EditorialTheme(val displayName: String, val description: String) {
    WARM_PAPER("Warm Paper", "Cream paper, dark brown ink"),
    SLATE_INK("Slate Ink", "Cool grey with indigo"),
    OLED_NIGHT("OLED Night", "Pure black for OLED screens"),
    DYNAMIC_COLOR("Material You", "Colors taken from your wallpaper")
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
