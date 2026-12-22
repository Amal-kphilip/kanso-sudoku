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

/**
 * Adaptive Liquid Glass material tokens with 4 harmonized drifting ambient orbs:
 * - Ultra-translucent fills (White 0.07–0.12 in Dark Mode; 0.58–0.74 in Light Mode)
 * - Rich obsidian (#0B0D12) / clean off-white (#F5F7FA) canvases
 * - Crisp 1dp vertical specular rim light (bright white top -> near-transparent bottom)
 */
@Immutable
data class GlassPalette(
    val isDark: Boolean,
    val backdropBase: Color,
    val backdropOrbPrimary: Color,
    val backdropOrbSecondary: Color,
    val backdropOrbTertiary: Color,
    val backdropOrbQuaternary: Color,
    /** Standard translucent card / board / dock tint */
    val surfaceFill: Color,
    /** Airy uniform glass tint for interactive pills, buttons & 1–9 number keys */
    val interactiveFill: Color,
    /** Frosted glass tint for floating sibling dialogs & sheets over blurred gameplay */
    val modalFill: Color,
    /** Recessed track for segmented controls & switches */
    val controlTrack: Color,
    /** Vertical specular rim: bright top edge catching overhead light */
    val specularRimTop: Color,
    /** Vertical specular rim: smooth mid falloff */
    val specularRimMid: Color,
    /** Vertical specular rim: near-transparent bottom edge */
    val specularRimBottom: Color,
    /** Subtle top-lip specular catch-light */
    val topSheen: Color,
    /** Hairline divider inside grouped glass containers */
    val divider: Color,
    /** Soft scrim behind sibling overlays */
    val overlayScrim: Color,
    val accentGlow: Color
)

val LocalSudokuBoardColors = staticCompositionLocalOf {
    WarmPaperLightBoardColors
}

val LocalGlassPalette = staticCompositionLocalOf {
    WarmPaperLightGlass
}

// ---------------- 1. WARM PAPER (Luminous Alabaster Light / Obsidian Emerald-Amber Dark) ----------------

val WarmPaperLightScheme: ColorScheme = lightColorScheme(
    primary = Color(0xFF0C6B52),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD0EFE4),
    onPrimaryContainer = Color(0xFF052E23),
    secondary = Color(0xFF2B2825),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFEBE5DC),
    onSecondaryContainer = Color(0xFF1A1715),
    tertiary = Color(0xFFC4552D),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF9DDD2),
    onTertiaryContainer = Color(0xFF3E1608),
    background = Color(0xFFF5F6F8),
    onBackground = Color(0xFF141311),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF141311),
    surfaceVariant = Color(0xFFEAE6DF),
    onSurfaceVariant = Color(0xFF4F4942),
    outline = Color(0xFF8C847A),
    outlineVariant = Color(0xFFD5CEC3),
    error = Color(0xFFD63224),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFCE0DC),
    onErrorContainer = Color(0xFF52110B)
)

val WarmPaperLightGlass = GlassPalette(
    isDark = false,
    backdropBase = Color(0xFFF5F7FA),
    backdropOrbPrimary = Color(0xFF8CE2C8),    // soft mint-sage wash
    backdropOrbSecondary = Color(0xFFF9C8A2),  // warm soft peach
    backdropOrbTertiary = Color(0xFFA6CEFA),   // pale sky blue
    backdropOrbQuaternary = Color(0xFFE7D7C2), // warm alabaster glow
    surfaceFill = Color.White.copy(alpha = 0.58f),
    interactiveFill = Color.White.copy(alpha = 0.72f),
    modalFill = Color.White.copy(alpha = 0.80f),
    controlTrack = Color.Black.copy(alpha = 0.075f),
    specularRimTop = Color.White.copy(alpha = 0.92f),
    specularRimMid = Color.White.copy(alpha = 0.42f),
    specularRimBottom = Color.White.copy(alpha = 0.14f),
    topSheen = Color.White.copy(alpha = 0.28f),
    divider = Color.Black.copy(alpha = 0.09f),
    overlayScrim = Color(0x2E12100E),
    accentGlow = Color(0x380C6B52)
)

val WarmPaperLightBoardColors = SudokuBoardColors(
    boardSurface = Color.White.copy(alpha = 0.62f),
    gridHairline = Color.Black.copy(alpha = 0.12f),
    subgridBorder = Color.Black.copy(alpha = 0.44f),
    outerBorder = Color.White.copy(alpha = 0.70f),
    givenText = Color(0xFF141210),
    playerText = Color(0xFF0A664E),
    noteText = Color(0xFF524B43),
    selectedCellFill = Color(0x360C6B52),
    selectedCellStroke = Color(0xFF0C6B52),
    peerZoneFill = Color.Black.copy(alpha = 0.045f),
    matchingDigitFill = Color(0xFF0C6B52),
    matchingDigitText = Color(0xFFFFFFFF),
    conflictFill = Color(0x3BE03E2D),
    conflictText = Color(0xFFC1271A),
    hintTargetFill = Color(0x52F2C94C),
    hintEvidenceFill = Color(0x2E0C6B52),
    waveHighlightFill = Color(0x5936A888)
)

val WarmPaperDarkScheme: ColorScheme = darkColorScheme(
    primary = Color(0xFF6CE8C1),
    onPrimary = Color(0xFF042B1F),
    primaryContainer = Color(0xFF144234),
    onPrimaryContainer = Color(0xFFD4F6EA),
    secondary = Color(0xFFD9D0C5),
    onSecondary = Color(0xFF231F1B),
    secondaryContainer = Color(0xFF2B2622),
    onSecondaryContainer = Color(0xFFEDE6DD),
    tertiary = Color(0xFFF6A989),
    onTertiary = Color(0xFF471A0A),
    tertiaryContainer = Color(0xFF5C2B1A),
    onTertiaryContainer = Color(0xFFFFDDD2),
    background = Color(0xFF0B0D12),
    onBackground = Color(0xFFF6F2EC),
    surface = Color(0xFF15171F),
    onSurface = Color(0xFFF6F2EC),
    surfaceVariant = Color(0xFF222530),
    onSurfaceVariant = Color(0xFFB3ABA2),
    outline = Color(0xFF726A61),
    outlineVariant = Color(0xFF342F2B),
    error = Color(0xFFFF7B70),
    errorContainer = Color(0xFF5A1F1A)
)

val WarmPaperDarkGlass = GlassPalette(
    isDark = true,
    backdropBase = Color(0xFF0B0D12),
    backdropOrbPrimary = Color(0xFF0D7E62),    // deep emerald glow
    backdropOrbSecondary = Color(0xFFA64B26),  // warm amber-terracotta
    backdropOrbTertiary = Color(0xFF1D408C),   // midnight sapphire
    backdropOrbQuaternary = Color(0xFF632B6C), // muted plum accent
    surfaceFill = Color.White.copy(alpha = 0.075f),
    interactiveFill = Color.White.copy(alpha = 0.12f),
    modalFill = Color(0xB8111520),
    controlTrack = Color.White.copy(alpha = 0.065f),
    specularRimTop = Color.White.copy(alpha = 0.45f),
    specularRimMid = Color.White.copy(alpha = 0.14f),
    specularRimBottom = Color.White.copy(alpha = 0.05f),
    topSheen = Color.White.copy(alpha = 0.10f),
    divider = Color.White.copy(alpha = 0.10f),
    overlayScrim = Color(0x6B000000),
    accentGlow = Color(0x526CE8C1)
)

val WarmPaperDarkBoardColors = SudokuBoardColors(
    boardSurface = Color.White.copy(alpha = 0.07f),
    gridHairline = Color.White.copy(alpha = 0.12f),
    subgridBorder = Color.White.copy(alpha = 0.36f),
    outerBorder = Color.White.copy(alpha = 0.32f),
    givenText = Color(0xFFF8F4EE),
    playerText = Color(0xFF72ECC5),
    noteText = Color(0xFFB4ACA2),
    selectedCellFill = Color(0x3D6CE8C1),
    selectedCellStroke = Color(0xFF72ECC5),
    peerZoneFill = Color.White.copy(alpha = 0.055f),
    matchingDigitFill = Color(0xFF6CE8C1),
    matchingDigitText = Color(0xFF05291D),
    conflictFill = Color(0x52FF4D3F),
    conflictText = Color(0xFFFFB2A8),
    hintTargetFill = Color(0x4D9E7A1E),
    hintEvidenceFill = Color(0x33276B58),
    waveHighlightFill = Color(0x5949C9A2)
)

// ---------------- 2. SLATE INK (iOS Glacier Light / Midnight Sapphire-Indigo-Plum Dark) ----------------

val SlateInkLightScheme: ColorScheme = lightColorScheme(
    primary = Color(0xFF007AFF),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD6E9FF),
    onPrimaryContainer = Color(0xFF002B5C),
    secondary = Color(0xFF1C2536),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE3EAF4),
    onSecondaryContainer = Color(0xFF0F172A),
    tertiary = Color(0xFF5E5CE6),
    background = Color(0xFFF5F7FA),
    onBackground = Color(0xFF0C1320),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0C1320),
    surfaceVariant = Color(0xFFE1E8F3),
    onSurfaceVariant = Color(0xFF47556B),
    outline = Color(0xFF6B7B93),
    outlineVariant = Color(0xFFCBD5E4),
    error = Color(0xFFFF3B30),
    errorContainer = Color(0xFFFFE2E0)
)

val SlateInkLightGlass = GlassPalette(
    isDark = false,
    backdropBase = Color(0xFFF5F7FA),
    backdropOrbPrimary = Color(0xFF94C9FF),    // pale sky blue
    backdropOrbSecondary = Color(0xFFC7B8FF),  // soft lavender
    backdropOrbTertiary = Color(0xFFFBCBB0),   // soft peach
    backdropOrbQuaternary = Color(0xFF99E8F2), // crisp aqua mist
    surfaceFill = Color.White.copy(alpha = 0.58f),
    interactiveFill = Color.White.copy(alpha = 0.74f),
    modalFill = Color.White.copy(alpha = 0.82f),
    controlTrack = Color(0x160F2342),
    specularRimTop = Color.White.copy(alpha = 0.94f),
    specularRimMid = Color.White.copy(alpha = 0.44f),
    specularRimBottom = Color.White.copy(alpha = 0.15f),
    topSheen = Color.White.copy(alpha = 0.32f),
    divider = Color(0x160F1D33),
    overlayScrim = Color(0x2E091324),
    accentGlow = Color(0x3D007AFF)
)

val SlateInkLightBoardColors = SudokuBoardColors(
    boardSurface = Color.White.copy(alpha = 0.64f),
    gridHairline = Color(0xFF0F172A).copy(alpha = 0.12f),
    subgridBorder = Color(0xFF0F172A).copy(alpha = 0.44f),
    outerBorder = Color.White.copy(alpha = 0.72f),
    givenText = Color(0xFF0C1320),
    playerText = Color(0xFF0066E6),
    noteText = Color(0xFF4A5A72),
    selectedCellFill = Color(0x33007AFF),
    selectedCellStroke = Color(0xFF007AFF),
    peerZoneFill = Color(0xFF0F2952).copy(alpha = 0.05f),
    matchingDigitFill = Color(0xFF007AFF),
    matchingDigitText = Color(0xFFFFFFFF),
    conflictFill = Color(0x3BFF3B30),
    conflictText = Color(0xFFD6251A),
    hintTargetFill = Color(0x52FFD60A),
    hintEvidenceFill = Color(0x2E007AFF),
    waveHighlightFill = Color(0x595AC8FA)
)

val SlateInkDarkScheme: ColorScheme = darkColorScheme(
    primary = Color(0xFF5CB8FF),
    onPrimary = Color(0xFF00244A),
    primaryContainer = Color(0xFF143A70),
    onPrimaryContainer = Color(0xFFD8ECFF),
    secondary = Color(0xFFCFD8E6),
    onSecondary = Color(0xFF0F172A),
    secondaryContainer = Color(0xFF1A2438),
    onSecondaryContainer = Color(0xFFE2E8F0),
    tertiary = Color(0xFFA79CFF),
    background = Color(0xFF0B0D12),
    onBackground = Color(0xFFF4F7FD),
    surface = Color(0xFF121622),
    onSurface = Color(0xFFF4F7FD),
    surfaceVariant = Color(0xFF1D2436),
    onSurfaceVariant = Color(0xFF9EB0C9),
    outline = Color(0xFF63748F),
    outlineVariant = Color(0xFF26334A),
    error = Color(0xFFFF6961),
    errorContainer = Color(0xFF5C1D1D)
)

val SlateInkDarkGlass = GlassPalette(
    isDark = true,
    backdropBase = Color(0xFF0B0D12),
    backdropOrbPrimary = Color(0xFF1B52D6),    // midnight sapphire
    backdropOrbSecondary = Color(0xFF5429B8),  // muted indigo
    backdropOrbTertiary = Color(0xFF8C3E6B),   // warm plum accent
    backdropOrbQuaternary = Color(0xFF0F6E8C), // deep glacial cyan
    surfaceFill = Color.White.copy(alpha = 0.075f),
    interactiveFill = Color.White.copy(alpha = 0.12f),
    modalFill = Color(0xBA0F1422),
    controlTrack = Color.White.copy(alpha = 0.065f),
    specularRimTop = Color.White.copy(alpha = 0.45f),
    specularRimMid = Color.White.copy(alpha = 0.15f),
    specularRimBottom = Color.White.copy(alpha = 0.05f),
    topSheen = Color.White.copy(alpha = 0.10f),
    divider = Color.White.copy(alpha = 0.11f),
    overlayScrim = Color(0x6E000000),
    accentGlow = Color(0x525CB8FF)
)

val SlateInkDarkBoardColors = SudokuBoardColors(
    boardSurface = Color.White.copy(alpha = 0.07f),
    gridHairline = Color.White.copy(alpha = 0.12f),
    subgridBorder = Color.White.copy(alpha = 0.36f),
    outerBorder = Color.White.copy(alpha = 0.34f),
    givenText = Color(0xFFF8FAFF),
    playerText = Color(0xFF66C2FF),
    noteText = Color(0xFFA0B1C9),
    selectedCellFill = Color(0x3D5CB8FF),
    selectedCellStroke = Color(0xFF66C2FF),
    peerZoneFill = Color.White.copy(alpha = 0.055f),
    matchingDigitFill = Color(0xFF5CB8FF),
    matchingDigitText = Color(0xFF031F40),
    conflictFill = Color(0x52FF453A),
    conflictText = Color(0xFFFFABA6),
    hintTargetFill = Color(0x4D947118),
    hintEvidenceFill = Color(0x331E5091),
    waveHighlightFill = Color(0x593B82F6)
)

// ---------------- 3. OLED NIGHT (Pure Black + Slow-Drifting Deep Jewel Orbs) ----------------

val OledNightScheme: ColorScheme = darkColorScheme(
    primary = Color(0xFFF4CF82),
    onPrimary = Color(0xFF241803),
    primaryContainer = Color(0xFF3C2E12),
    onPrimaryContainer = Color(0xFFFFECC4),
    secondary = Color(0xFFD6D6DC),
    onSecondary = Color(0xFF151518),
    secondaryContainer = Color(0xFF17171B),
    onSecondaryContainer = Color(0xFFE7E7EC),
    tertiary = Color(0xFF7BE6BB),
    background = Color(0xFF000000),
    onBackground = Color(0xFFF7F4EE),
    surface = Color(0xFF0A0B0D),
    onSurface = Color(0xFFF7F4EE),
    surfaceVariant = Color(0xFF15161B),
    onSurfaceVariant = Color(0xFFA6A39B),
    outline = Color(0xFF56565F),
    outlineVariant = Color(0xFF24252B),
    error = Color(0xFFFF7B72),
    errorContainer = Color(0xFF4F1A16)
)

val OledNightGlass = GlassPalette(
    isDark = true,
    backdropBase = Color(0xFF000000),
    backdropOrbPrimary = Color(0xFF7A5212),    // warm amber gold
    backdropOrbSecondary = Color(0xFF1B3475),  // midnight sapphire
    backdropOrbTertiary = Color(0xFF4E1D5C),   // muted plum
    backdropOrbQuaternary = Color(0xFF0E5442), // deep jade
    surfaceFill = Color.White.copy(alpha = 0.07f),
    interactiveFill = Color.White.copy(alpha = 0.11f),
    modalFill = Color(0xBF0B0C10),
    controlTrack = Color.White.copy(alpha = 0.06f),
    specularRimTop = Color.White.copy(alpha = 0.45f),
    specularRimMid = Color.White.copy(alpha = 0.14f),
    specularRimBottom = Color.White.copy(alpha = 0.05f),
    topSheen = Color.White.copy(alpha = 0.09f),
    divider = Color.White.copy(alpha = 0.10f),
    overlayScrim = Color(0x75000000),
    accentGlow = Color(0x47F4CF82)
)

val OledNightBoardColors = SudokuBoardColors(
    boardSurface = Color.White.copy(alpha = 0.065f),
    gridHairline = Color.White.copy(alpha = 0.12f),
    subgridBorder = Color.White.copy(alpha = 0.34f),
    outerBorder = Color.White.copy(alpha = 0.30f),
    givenText = Color(0xFFF9F6F0),
    playerText = Color(0xFFF4CF82),
    noteText = Color(0xFFA8A49C),
    selectedCellFill = Color(0x3BF4CF82),
    selectedCellStroke = Color(0xFFF4CF82),
    peerZoneFill = Color.White.copy(alpha = 0.05f),
    matchingDigitFill = Color(0xFFF4CF82),
    matchingDigitText = Color(0xFF1C1302),
    conflictFill = Color(0x52E5483D),
    conflictText = Color(0xFFFFACA3),
    hintTargetFill = Color(0x4A7A5E1A),
    hintEvidenceFill = Color(0x30215241),
    waveHighlightFill = Color(0x52B8933C)
)

fun dynamicBoardColorsFromScheme(scheme: ColorScheme, isDark: Boolean): SudokuBoardColors {
    return SudokuBoardColors(
        boardSurface = Color.White.copy(alpha = if (isDark) 0.07f else 0.64f),
        gridHairline = (if (isDark) Color.White else Color.Black).copy(alpha = 0.12f),
        subgridBorder = (if (isDark) Color.White else Color.Black).copy(alpha = if (isDark) 0.36f else 0.44f),
        outerBorder = Color.White.copy(alpha = if (isDark) 0.32f else 0.72f),
        givenText = scheme.onSurface,
        playerText = scheme.primary,
        noteText = scheme.onSurfaceVariant,
        selectedCellFill = scheme.primary.copy(alpha = if (isDark) 0.25f else 0.22f),
        selectedCellStroke = scheme.primary,
        peerZoneFill = (if (isDark) Color.White else Color.Black).copy(alpha = 0.05f),
        matchingDigitFill = scheme.primary,
        matchingDigitText = scheme.onPrimary,
        conflictFill = scheme.error.copy(alpha = if (isDark) 0.32f else 0.24f),
        conflictText = scheme.error,
        hintTargetFill = scheme.tertiaryContainer.copy(alpha = 0.65f),
        hintEvidenceFill = scheme.primary.copy(alpha = 0.20f),
        waveHighlightFill = scheme.primary.copy(alpha = 0.34f)
    )
}

fun dynamicGlassPaletteFromScheme(scheme: ColorScheme, isDark: Boolean): GlassPalette {
    return if (isDark) {
        GlassPalette(
            isDark = true,
            backdropBase = Color(0xFF0B0D12),
            backdropOrbPrimary = scheme.primary,
            backdropOrbSecondary = scheme.tertiary,
            backdropOrbTertiary = scheme.secondary,
            backdropOrbQuaternary = scheme.primaryContainer,
            surfaceFill = Color.White.copy(alpha = 0.075f),
            interactiveFill = Color.White.copy(alpha = 0.12f),
            modalFill = scheme.surface.copy(alpha = 0.74f),
            controlTrack = Color.White.copy(alpha = 0.065f),
            specularRimTop = Color.White.copy(alpha = 0.45f),
            specularRimMid = Color.White.copy(alpha = 0.14f),
            specularRimBottom = Color.White.copy(alpha = 0.05f),
            topSheen = Color.White.copy(alpha = 0.10f),
            divider = Color.White.copy(alpha = 0.10f),
            overlayScrim = Color(0x6E000000),
            accentGlow = scheme.primary.copy(alpha = 0.32f)
        )
    } else {
        GlassPalette(
            isDark = false,
            backdropBase = Color(0xFFF5F7FA),
            backdropOrbPrimary = scheme.primary.copy(alpha = 0.55f),
            backdropOrbSecondary = scheme.tertiary.copy(alpha = 0.52f),
            backdropOrbTertiary = scheme.secondary.copy(alpha = 0.45f),
            backdropOrbQuaternary = scheme.primaryContainer,
            surfaceFill = Color.White.copy(alpha = 0.58f),
            interactiveFill = Color.White.copy(alpha = 0.74f),
            modalFill = Color.White.copy(alpha = 0.80f),
            controlTrack = Color.Black.copy(alpha = 0.075f),
            specularRimTop = Color.White.copy(alpha = 0.94f),
            specularRimMid = Color.White.copy(alpha = 0.42f),
            specularRimBottom = Color.White.copy(alpha = 0.14f),
            topSheen = Color.White.copy(alpha = 0.32f),
            divider = Color.Black.copy(alpha = 0.09f),
            overlayScrim = Color(0x2E000000),
            accentGlow = scheme.primary.copy(alpha = 0.25f)
        )
    }
}
