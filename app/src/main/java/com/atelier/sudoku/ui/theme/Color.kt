package com.atelier.sudoku.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class SudokuBoardColors(
    val boardSurface: Color,
    val gridHairline: Color,
    val subgridBorder: Color,
    val outerBorder: Color,
    val givenText: Color,
    val playerText: Color,
    val noteText: Color,
    val selectedCellFill: Color,
    val peerZoneFill: Color,
    val matchingDigitFill: Color,
    val conflictFill: Color,
    val conflictText: Color,
    val hintTargetFill: Color,
    val hintEvidenceFill: Color,
    val waveHighlightFill: Color
)

val LocalSudokuBoardColors = staticCompositionLocalOf {
    WarmPaperLightBoardColors
}

// ---------------- 1. WARM PAPER (Kinfolk Archival Cream & Espresso Ink) ----------------

val WarmPaperLightScheme: ColorScheme = lightColorScheme(
    primary = Color(0xFF3E5F52),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD6E6DE),
    onPrimaryContainer = Color(0xFF152A22),
    secondary = Color(0xFF6E5D4F),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFEDE3D7),
    onSecondaryContainer = Color(0xFF281F18),
    tertiary = Color(0xFF9C6348),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF5DDD1),
    onTertiaryContainer = Color(0xFF381D10),
    background = Color(0xFFFAF6F0),
    onBackground = Color(0xFF221E1B),
    surface = Color(0xFFFAF6F0),
    onSurface = Color(0xFF221E1B),
    surfaceVariant = Color(0xFFEFE9DF),
    onSurfaceVariant = Color(0xFF5C534B),
    outline = Color(0xFF948A7F),
    outlineVariant = Color(0xFFD8CFC3),
    error = Color(0xFFC45144),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9DFDC),
    onErrorContainer = Color(0xFF4A140F)
)

val WarmPaperLightBoardColors = SudokuBoardColors(
    boardSurface = Color(0xFFFFFDF9),
    gridHairline = Color(0xFFE2D9CC),
    subgridBorder = Color(0xFF463E38),
    outerBorder = Color(0xFF2E2824),
    givenText = Color(0xFF1F1B18),
    playerText = Color(0xFF2F5849),
    noteText = Color(0xFF6E645B),
    selectedCellFill = Color(0xFFC6DED3),
    peerZoneFill = Color(0xFFF2ECE2),
    matchingDigitFill = Color(0xFFDDEAE3),
    conflictFill = Color(0xFFF7D6D1),
    conflictText = Color(0xFFB53E31),
    hintTargetFill = Color(0xFFF5E3B8),
    hintEvidenceFill = Color(0xFFE5EFEA),
    waveHighlightFill = Color(0xFFB7D9C9)
)

val WarmPaperDarkScheme: ColorScheme = darkColorScheme(
    primary = Color(0xFF9AC5B3),
    onPrimary = Color(0xFF103327),
    primaryContainer = Color(0xFF274A3D),
    onPrimaryContainer = Color(0xFFD6ECE2),
    secondary = Color(0xFFD5C4B4),
    onSecondary = Color(0xFF392E24),
    secondaryContainer = Color(0xFF463B31),
    onSecondaryContainer = Color(0xFFF1E0D0),
    tertiary = Color(0xFFE6B096),
    onTertiary = Color(0xFF472312),
    tertiaryContainer = Color(0xFF623823),
    onTertiaryContainer = Color(0xFFFFDBCB),
    background = Color(0xFF1C1917),
    onBackground = Color(0xFFECE5DC),
    surface = Color(0xFF1C1917),
    onSurface = Color(0xFFECE5DC),
    surfaceVariant = Color(0xFF2A2522),
    onSurfaceVariant = Color(0xFFB8AEA3),
    outline = Color(0xFF7D746B),
    outlineVariant = Color(0xFF3D3631),
    error = Color(0xFFE8877B),
    errorContainer = Color(0xFF5D231D)
)

val WarmPaperDarkBoardColors = SudokuBoardColors(
    boardSurface = Color(0xFF24201D),
    gridHairline = Color(0xFF3A342F),
    subgridBorder = Color(0xFFA3988C),
    outerBorder = Color(0xFFD1C6B9),
    givenText = Color(0xFFEDE6DD),
    playerText = Color(0xFF9FD1BC),
    noteText = Color(0xFFA89E93),
    selectedCellFill = Color(0xFF2F4D41),
    peerZoneFill = Color(0xFF2D2824),
    matchingDigitFill = Color(0xFF36453E),
    conflictFill = Color(0xFF592924),
    conflictText = Color(0xFFFFA59B),
    hintTargetFill = Color(0xFF594924),
    hintEvidenceFill = Color(0xFF2B3F37),
    waveHighlightFill = Color(0xFF3C6857)
)

// ---------------- 2. SLATE INK (Architectural Mineral & Indigo) ----------------

val SlateInkLightScheme: ColorScheme = lightColorScheme(
    primary = Color(0xFF33558B),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD8E3F8),
    onPrimaryContainer = Color(0xFF0E2447),
    secondary = Color(0xFF515F73),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDDE3EE),
    onSecondaryContainer = Color(0xFF192330),
    tertiary = Color(0xFF6B5380),
    background = Color(0xFFF3F6FA),
    onBackground = Color(0xFF151B24),
    surface = Color(0xFFF3F6FA),
    onSurface = Color(0xFF151B24),
    surfaceVariant = Color(0xFFE4E9F1),
    onSurfaceVariant = Color(0xFF4C5665),
    outline = Color(0xFF7F8A9A),
    outlineVariant = Color(0xFFCBD3DF),
    error = Color(0xFFC44949),
    errorContainer = Color(0xFFFADCDC)
)

val SlateInkLightBoardColors = SudokuBoardColors(
    boardSurface = Color(0xFFFFFFFF),
    gridHairline = Color(0xFFDCE2EC),
    subgridBorder = Color(0xFF334155),
    outerBorder = Color(0xFF1E293B),
    givenText = Color(0xFF0F172A),
    playerText = Color(0xFF2A5298),
    noteText = Color(0xFF64748B),
    selectedCellFill = Color(0xFFC7D9F8),
    peerZoneFill = Color(0xFFEEF3FA),
    matchingDigitFill = Color(0xFFDCE7FA),
    conflictFill = Color(0xFFFAD7D7),
    conflictText = Color(0xFFB83333),
    hintTargetFill = Color(0xFFF8E5B8),
    hintEvidenceFill = Color(0xFFDDE9FC),
    waveHighlightFill = Color(0xFFB3CCF7)
)

val SlateInkDarkScheme: ColorScheme = darkColorScheme(
    primary = Color(0xFF9ABAF5),
    onPrimary = Color(0xFF0A2854),
    primaryContainer = Color(0xFF213F70),
    onPrimaryContainer = Color(0xFFD8E5FF),
    secondary = Color(0xFFB7C4D8),
    onSecondary = Color(0xFF232E3E),
    secondaryContainer = Color(0xFF2E3A4C),
    onSecondaryContainer = Color(0xFFD8E2F2),
    tertiary = Color(0xFFD3B8EB),
    background = Color(0xFF11161F),
    onBackground = Color(0xFFE2E8F0),
    surface = Color(0xFF11161F),
    onSurface = Color(0xFFE2E8F0),
    surfaceVariant = Color(0xFF1D2533),
    onSurfaceVariant = Color(0xFF9BA8BC),
    outline = Color(0xFF637085),
    outlineVariant = Color(0xFF2B3648),
    error = Color(0xFFF28B82),
    errorContainer = Color(0xFF5C2323)
)

val SlateInkDarkBoardColors = SudokuBoardColors(
    boardSurface = Color(0xFF171E2B),
    gridHairline = Color(0xFF283346),
    subgridBorder = Color(0xFF8896AB),
    outerBorder = Color(0xFFCBD5E1),
    givenText = Color(0xFFE2E8F0),
    playerText = Color(0xFF93BCFF),
    noteText = Color(0xFF8E9DB3),
    selectedCellFill = Color(0xFF243D69),
    peerZoneFill = Color(0xFF1E2737),
    matchingDigitFill = Color(0xFF263652),
    conflictFill = Color(0xFF542327),
    conflictText = Color(0xFFFFA3A3),
    hintTargetFill = Color(0xFF524420),
    hintEvidenceFill = Color(0xFF223759),
    waveHighlightFill = Color(0xFF2F538F)
)

// ---------------- 3. OLED NIGHT (True Black & Soft Ivory) ----------------

val OledNightScheme: ColorScheme = darkColorScheme(
    primary = Color(0xFFD9C39E),
    onPrimary = Color(0xFF2E2311),
    primaryContainer = Color(0xFF473921),
    onPrimaryContainer = Color(0xFFF7E4C3),
    secondary = Color(0xFFB5B9C2),
    onSecondary = Color(0xFF202329),
    secondaryContainer = Color(0xFF20232A),
    onSecondaryContainer = Color(0xFFDEE2EC),
    tertiary = Color(0xFF95C4B2),
    background = Color(0xFF000000),
    onBackground = Color(0xFFEAE5DC),
    surface = Color(0xFF000000),
    onSurface = Color(0xFFEAE5DC),
    surfaceVariant = Color(0xFF121417),
    onSurfaceVariant = Color(0xFF9A978F),
    outline = Color(0xFF5C5952),
    outlineVariant = Color(0xFF222428),
    error = Color(0xFFE88379),
    errorContainer = Color(0xFF4D1D19)
)

val OledNightBoardColors = SudokuBoardColors(
    boardSurface = Color(0xFF050607),
    gridHairline = Color(0xFF1E2024),
    subgridBorder = Color(0xFF72706A),
    outerBorder = Color(0xFFA9A59B),
    givenText = Color(0xFFEAE5DC),
    playerText = Color(0xFFE6C896),
    noteText = Color(0xFF8C8980),
    selectedCellFill = Color(0xFF362C1B),
    peerZoneFill = Color(0xFF101215),
    matchingDigitFill = Color(0xFF242018),
    conflictFill = Color(0xFF421A17),
    conflictText = Color(0xFFFF9E94),
    hintTargetFill = Color(0xFF3E3517),
    hintEvidenceFill = Color(0xFF1A2D26),
    waveHighlightFill = Color(0xFF4F3F24)
)

fun dynamicBoardColorsFromScheme(scheme: ColorScheme, isDark: Boolean): SudokuBoardColors {
    return SudokuBoardColors(
        boardSurface = if (isDark) scheme.surfaceVariant.copy(alpha = 0.45f) else scheme.surface,
        gridHairline = scheme.outlineVariant.copy(alpha = if (isDark) 0.65f else 0.85f),
        subgridBorder = scheme.onSurface.copy(alpha = 0.68f),
        outerBorder = scheme.onSurface.copy(alpha = 0.85f),
        givenText = scheme.onSurface,
        playerText = scheme.primary,
        noteText = scheme.onSurfaceVariant,
        selectedCellFill = scheme.primaryContainer,
        peerZoneFill = scheme.surfaceVariant.copy(alpha = if (isDark) 0.65f else 0.72f),
        matchingDigitFill = scheme.secondaryContainer,
        conflictFill = scheme.errorContainer,
        conflictText = scheme.error,
        hintTargetFill = scheme.tertiaryContainer,
        hintEvidenceFill = scheme.primaryContainer.copy(alpha = 0.6f),
        waveHighlightFill = scheme.primary.copy(alpha = 0.28f)
    )
}
