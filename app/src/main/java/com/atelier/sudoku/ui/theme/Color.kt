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
    val selectedCellStroke: Color,
    val peerZoneFill: Color,
    val matchingDigitFill: Color,
    val matchingDigitText: Color,
    val conflictFill: Color,
    val conflictText: Color,
    val hintTargetFill: Color,
    val hintEvidenceFill: Color,
    val waveHighlightFill: Color
)

val LocalSudokuBoardColors = staticCompositionLocalOf {
    WarmPaperLightBoardColors
}

// ---------------- 1. WARM PAPER (Print Newsprint & Deep Ink) ----------------

val WarmPaperLightScheme: ColorScheme = lightColorScheme(
    primary = Color(0xFF1B4D3E),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDCEBE5),
    onPrimaryContainer = Color(0xFF0B2920),
    secondary = Color(0xFF2C2825),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFEAE4DA),
    onSecondaryContainer = Color(0xFF1A1715),
    tertiary = Color(0xFF9E472A),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF6DFD6),
    onTertiaryContainer = Color(0xFF3B1508),
    background = Color(0xFFF6F2EA),
    onBackground = Color(0xFF161412),
    surface = Color(0xFFFCF9F4),
    onSurface = Color(0xFF161412),
    surfaceVariant = Color(0xFFEDE7DD),
    onSurfaceVariant = Color(0xFF575049),
    outline = Color(0xFF8A8177),
    outlineVariant = Color(0xFFD4CCC0),
    error = Color(0xFFC23B2B),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFADCD8),
    onErrorContainer = Color(0xFF4A1009)
)

val WarmPaperLightBoardColors = SudokuBoardColors(
    boardSurface = Color(0xFFFFFEFC),
    gridHairline = Color(0xFFD6CEC2),
    subgridBorder = Color(0xFF1E1B18),
    outerBorder = Color(0xFF161412),
    givenText = Color(0xFF141210),
    playerText = Color(0xFF165B46),
    noteText = Color(0xFF5C544C),
    selectedCellFill = Color(0xFFC9E4D9),
    selectedCellStroke = Color(0xFF1B4D3E),
    peerZoneFill = Color(0xFFF0EBE1),
    matchingDigitFill = Color(0xFF1B4D3E),
    matchingDigitText = Color(0xFFFFFFFF),
    conflictFill = Color(0xFFF9D4CE),
    conflictText = Color(0xFFB8291B),
    hintTargetFill = Color(0xFFF7E2A9),
    hintEvidenceFill = Color(0xFFD9EBE3),
    waveHighlightFill = Color(0xFFA8D5C4)
)

val WarmPaperDarkScheme: ColorScheme = darkColorScheme(
    primary = Color(0xFF8BD4BC),
    onPrimary = Color(0xFF082E22),
    primaryContainer = Color(0xFF1E4438),
    onPrimaryContainer = Color(0xFFD4F2E7),
    secondary = Color(0xFFD8CFC4),
    onSecondary = Color(0xFF26211D),
    secondaryContainer = Color(0xFF2D2824),
    onSecondaryContainer = Color(0xFFEDE5DC),
    tertiary = Color(0xFFEFA88E),
    onTertiary = Color(0xFF471B0B),
    tertiaryContainer = Color(0xFF5E2B19),
    onTertiaryContainer = Color(0xFFFFDBD0),
    background = Color(0xFF141210),
    onBackground = Color(0xFFF2ECE4),
    surface = Color(0xFF1C1917),
    onSurface = Color(0xFFF2ECE4),
    surfaceVariant = Color(0xFF26221F),
    onSurfaceVariant = Color(0xFFA89F95),
    outline = Color(0xFF6E665E),
    outlineVariant = Color(0xFF332E2A),
    error = Color(0xFFF28477),
    errorContainer = Color(0xFF591F19)
)

val WarmPaperDarkBoardColors = SudokuBoardColors(
    boardSurface = Color(0xFF1B1816),
    gridHairline = Color(0xFF332E2A),
    subgridBorder = Color(0xFFC7BEB3),
    outerBorder = Color(0xFFE6DDD2),
    givenText = Color(0xFFF4EFE8),
    playerText = Color(0xFF82D9BC),
    noteText = Color(0xFFA39A90),
    selectedCellFill = Color(0xFF23473B),
    selectedCellStroke = Color(0xFF8BD4BC),
    peerZoneFill = Color(0xFF24201D),
    matchingDigitFill = Color(0xFF8BD4BC),
    matchingDigitText = Color(0xFF0A291F),
    conflictFill = Color(0xFF59231E),
    conflictText = Color(0xFFFFADA3),
    hintTargetFill = Color(0xFF59471E),
    hintEvidenceFill = Color(0xFF233D34),
    waveHighlightFill = Color(0xFF336352)
)

// ---------------- 2. SLATE INK (Swiss Mineral & Cobalt) ----------------

val SlateInkLightScheme: ColorScheme = lightColorScheme(
    primary = Color(0xFF1D4ED8),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDBE6FE),
    onPrimaryContainer = Color(0xFF0B2161),
    secondary = Color(0xFF1E293B),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE2E8F0),
    onSecondaryContainer = Color(0xFF0F172A),
    tertiary = Color(0xFF6D28D9),
    background = Color(0xFFF1F5F9),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE2E8F0),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFF64748B),
    outlineVariant = Color(0xFFCBD5E1),
    error = Color(0xFFDC2626),
    errorContainer = Color(0xFFFEE2E2)
)

val SlateInkLightBoardColors = SudokuBoardColors(
    boardSurface = Color(0xFFFFFFFF),
    gridHairline = Color(0xFFCBD5E1),
    subgridBorder = Color(0xFF0F172A),
    outerBorder = Color(0xFF0F172A),
    givenText = Color(0xFF0F172A),
    playerText = Color(0xFF1D4ED8),
    noteText = Color(0xFF475569),
    selectedCellFill = Color(0xFFD3E2FD),
    selectedCellStroke = Color(0xFF1D4ED8),
    peerZoneFill = Color(0xFFF1F5F9),
    matchingDigitFill = Color(0xFF1D4ED8),
    matchingDigitText = Color(0xFFFFFFFF),
    conflictFill = Color(0xFFFEE2E2),
    conflictText = Color(0xFFB91C1C),
    hintTargetFill = Color(0xFFFEF08A),
    hintEvidenceFill = Color(0xFFDBEAFE),
    waveHighlightFill = Color(0xFF93C5FD)
)

val SlateInkDarkScheme: ColorScheme = darkColorScheme(
    primary = Color(0xFF93C5FD),
    onPrimary = Color(0xFF082257),
    primaryContainer = Color(0xFF1E3A8A),
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = Color(0xFFCBD5E1),
    onSecondary = Color(0xFF0F172A),
    secondaryContainer = Color(0xFF1E293B),
    onSecondaryContainer = Color(0xFFE2E8F0),
    tertiary = Color(0xFFC4B5FD),
    background = Color(0xFF0B0F19),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF111827),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF1E293B),
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0xFF64748B),
    outlineVariant = Color(0xFF263248),
    error = Color(0xFFF87171),
    errorContainer = Color(0xFF5C1D1D)
)

val SlateInkDarkBoardColors = SudokuBoardColors(
    boardSurface = Color(0xFF111827),
    gridHairline = Color(0xFF263248),
    subgridBorder = Color(0xFFCBD5E1),
    outerBorder = Color(0xFFE2E8F0),
    givenText = Color(0xFFF8FAFC),
    playerText = Color(0xFF93C5FD),
    noteText = Color(0xFF94A3B8),
    selectedCellFill = Color(0xFF1E3A6D),
    selectedCellStroke = Color(0xFF93C5FD),
    peerZoneFill = Color(0xFF172033),
    matchingDigitFill = Color(0xFF93C5FD),
    matchingDigitText = Color(0xFF0A1F4D),
    conflictFill = Color(0xFF581C20),
    conflictText = Color(0xFFFCA5A5),
    hintTargetFill = Color(0xFF544316),
    hintEvidenceFill = Color(0xFF1D355E),
    waveHighlightFill = Color(0xFF2563EB)
)

// ---------------- 3. OLED NIGHT (True Black & Crisp Amber Ivory) ----------------

val OledNightScheme: ColorScheme = darkColorScheme(
    primary = Color(0xFFE5C07B),
    onPrimary = Color(0xFF241A06),
    primaryContainer = Color(0xFF3B2E14),
    onPrimaryContainer = Color(0xFFFCE9C2),
    secondary = Color(0xFFD4D4D8),
    onSecondary = Color(0xFF18181B),
    secondaryContainer = Color(0xFF18181B),
    onSecondaryContainer = Color(0xFFE4E4E7),
    tertiary = Color(0xFF7EE2B8),
    background = Color(0xFF000000),
    onBackground = Color(0xFFF4F1EA),
    surface = Color(0xFF090A0C),
    onSurface = Color(0xFFF4F1EA),
    surfaceVariant = Color(0xFF141519),
    onSurfaceVariant = Color(0xFF9E9B93),
    outline = Color(0xFF52525B),
    outlineVariant = Color(0xFF222328),
    error = Color(0xFFF28379),
    errorContainer = Color(0xFF4D1915)
)

val OledNightBoardColors = SudokuBoardColors(
    boardSurface = Color(0xFF000000),
    gridHairline = Color(0xFF22242A),
    subgridBorder = Color(0xFFA1A1AA),
    outerBorder = Color(0xFFD4D4D8),
    givenText = Color(0xFFF5F3EE),
    playerText = Color(0xFFE5C07B),
    noteText = Color(0xFF9E9B93),
    selectedCellFill = Color(0xFF2E2410),
    selectedCellStroke = Color(0xFFE5C07B),
    peerZoneFill = Color(0xFF0D0E12),
    matchingDigitFill = Color(0xFFE5C07B),
    matchingDigitText = Color(0xFF1C1404),
    conflictFill = Color(0xFF471815),
    conflictText = Color(0xFFFFA59C),
    hintTargetFill = Color(0xFF3E3412),
    hintEvidenceFill = Color(0xFF162B22),
    waveHighlightFill = Color(0xFF57451D)
)

fun dynamicBoardColorsFromScheme(scheme: ColorScheme, isDark: Boolean): SudokuBoardColors {
    return SudokuBoardColors(
        boardSurface = scheme.surface,
        gridHairline = scheme.outlineVariant,
        subgridBorder = scheme.onSurface.copy(alpha = 0.85f),
        outerBorder = scheme.onSurface,
        givenText = scheme.onSurface,
        playerText = scheme.primary,
        noteText = scheme.onSurfaceVariant,
        selectedCellFill = scheme.primaryContainer,
        selectedCellStroke = scheme.primary,
        peerZoneFill = scheme.surfaceVariant.copy(alpha = if (isDark) 0.55f else 0.65f),
        matchingDigitFill = scheme.primary,
        matchingDigitText = scheme.onPrimary,
        conflictFill = scheme.errorContainer,
        conflictText = scheme.error,
        hintTargetFill = scheme.tertiaryContainer,
        hintEvidenceFill = scheme.primaryContainer.copy(alpha = 0.65f),
        waveHighlightFill = scheme.primary.copy(alpha = 0.32f)
    )
}
