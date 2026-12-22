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
 * Adaptive Liquid Glass material tokens crafted distinctly for Light (airy frosted crystal)
 * and Dark (smoked translucent layers with luminous specular edges) modes.
 */
@Immutable
data class GlassPalette(
    val isDark: Boolean,
    val backdropBase: Color,
    val backdropOrbPrimary: Color,
    val backdropOrbSecondary: Color,
    val backdropOrbTertiary: Color,
    val surfaceTop: Color,
    val surfaceBottom: Color,
    val elevatedTop: Color,
    val elevatedBottom: Color,
    val controlTrack: Color,
    val specularRimStart: Color,
    val specularRimMid: Color,
    val specularRimEnd: Color,
    val outerHairline: Color,
    val innerTopHighlight: Color,
    val divider: Color,
    val sheetScrim: Color,
    val accentGlow: Color
)

val LocalSudokuBoardColors = staticCompositionLocalOf {
    WarmPaperLightBoardColors
}

val LocalGlassPalette = staticCompositionLocalOf {
    WarmPaperLightGlass
}

// ---------------- 1. WARM PAPER (Sunlit Alabaster Glass / Smoked Espresso Glass) ----------------

val WarmPaperLightScheme: ColorScheme = lightColorScheme(
    primary = Color(0xFF0E6B53),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD6EFE6),
    onPrimaryContainer = Color(0xFF063126),
    secondary = Color(0xFF2B2825),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFEBE5DC),
    onSecondaryContainer = Color(0xFF1A1715),
    tertiary = Color(0xFFB5502D),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF8E0D6),
    onTertiaryContainer = Color(0xFF3E1608),
    background = Color(0xFFF2EFE9),
    onBackground = Color(0xFF141311),
    surface = Color(0xFFFCFBF8),
    onSurface = Color(0xFF141311),
    surfaceVariant = Color(0xFFEAE4DA),
    onSurfaceVariant = Color(0xFF565049),
    outline = Color(0xFF8C847A),
    outlineVariant = Color(0xFFD5CEC3),
    error = Color(0xFFD13426),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFCE0DC),
    onErrorContainer = Color(0xFF52110B)
)

val WarmPaperLightGlass = GlassPalette(
    isDark = false,
    backdropBase = Color(0xFFF2EFE9),
    backdropOrbPrimary = Color(0xFFC9E9DD),
    backdropOrbSecondary = Color(0xFFF6DFC6),
    backdropOrbTertiary = Color(0xFFDCE7F2),
    surfaceTop = Color(0xCCFFFFFF),
    surfaceBottom = Color(0x96FAF7F2),
    elevatedTop = Color(0xE8FFFFFF),
    elevatedBottom = Color(0xB8F9F6F0),
    controlTrack = Color(0x52C8C0B4),
    specularRimStart = Color(0xF5FFFFFF),
    specularRimMid = Color(0x52FFFFFF),
    specularRimEnd = Color(0x88E4DCD0),
    outerHairline = Color(0x14000000),
    innerTopHighlight = Color(0xB8FFFFFF),
    divider = Color(0x1C201B16),
    sheetScrim = Color(0x36141210),
    accentGlow = Color(0x330E6B53)
)

val WarmPaperLightBoardColors = SudokuBoardColors(
    boardSurface = Color(0xD9FFFFFF),
    gridHairline = Color(0x301E1B18),
    subgridBorder = Color(0xB81E1B18),
    outerBorder = Color(0x2E161412),
    givenText = Color(0xFF151311),
    playerText = Color(0xFF0C6850),
    noteText = Color(0xFF5D564E),
    selectedCellFill = Color(0x52128064),
    selectedCellStroke = Color(0xFF0E6B53),
    peerZoneFill = Color(0x1F8F8578),
    matchingDigitFill = Color(0xFF0E6B53),
    matchingDigitText = Color(0xFFFFFFFF),
    conflictFill = Color(0x47E03E2D),
    conflictText = Color(0xFFC1271A),
    hintTargetFill = Color(0x66F2C94C),
    hintEvidenceFill = Color(0x3D0E6B53),
    waveHighlightFill = Color(0x6636A888)
)

val WarmPaperDarkScheme: ColorScheme = darkColorScheme(
    primary = Color(0xFF7AE0BE),
    onPrimary = Color(0xFF052E21),
    primaryContainer = Color(0xFF184436),
    onPrimaryContainer = Color(0xFFD4F6EA),
    secondary = Color(0xFFD9D0C5),
    onSecondary = Color(0xFF231F1B),
    secondaryContainer = Color(0xFF2B2622),
    onSecondaryContainer = Color(0xFFEDE6DD),
    tertiary = Color(0xFFF2AA8E),
    onTertiary = Color(0xFF471A0A),
    tertiaryContainer = Color(0xFF5C2B1A),
    onTertiaryContainer = Color(0xFFFFDDD2),
    background = Color(0xFF0E0D0C),
    onBackground = Color(0xFFF4EFE8),
    surface = Color(0xFF181614),
    onSurface = Color(0xFFF4EFE8),
    surfaceVariant = Color(0xFF25211E),
    onSurfaceVariant = Color(0xFFABA297),
    outline = Color(0xFF726A61),
    outlineVariant = Color(0xFF342F2B),
    error = Color(0xFFFF857A),
    errorContainer = Color(0xFF5A1F1A)
)

val WarmPaperDarkGlass = GlassPalette(
    isDark = true,
    backdropBase = Color(0xFF0D0C0B),
    backdropOrbPrimary = Color(0xFF134435),
    backdropOrbSecondary = Color(0xFF472716),
    backdropOrbTertiary = Color(0xFF1B2B38),
    surfaceTop = Color(0x9E272320),
    surfaceBottom = Color(0x78171513),
    elevatedTop = Color(0xBF332E29),
    elevatedBottom = Color(0x99201D1A),
    controlTrack = Color(0x70090807),
    specularRimStart = Color(0x52FFFFFF),
    specularRimMid = Color(0x16FFFFFF),
    specularRimEnd = Color(0x2E7AE0BE),
    outerHairline = Color(0x4D000000),
    innerTopHighlight = Color(0x29FFFFFF),
    divider = Color(0x1FFFFFFF),
    sheetScrim = Color(0x66000000),
    accentGlow = Color(0x477AE0BE)
)

val WarmPaperDarkBoardColors = SudokuBoardColors(
    boardSurface = Color(0xBA1A1715),
    gridHairline = Color(0x26FFFFFF),
    subgridBorder = Color(0x75EDE4D8),
    outerBorder = Color(0x3DFFFFFF),
    givenText = Color(0xFFF6F1EA),
    playerText = Color(0xFF7EE4C2),
    noteText = Color(0xFFA89F95),
    selectedCellFill = Color(0x4D7AE0BE),
    selectedCellStroke = Color(0xFF7AE0BE),
    peerZoneFill = Color(0x18FFFFFF),
    matchingDigitFill = Color(0xFF7AE0BE),
    matchingDigitText = Color(0xFF06291D),
    conflictFill = Color(0x59E0483B),
    conflictText = Color(0xFFFFB2A8),
    hintTargetFill = Color(0x5C85651A),
    hintEvidenceFill = Color(0x4027594A),
    waveHighlightFill = Color(0x6649B896)
)

// ---------------- 2. SLATE INK (iOS Glacier Glass / Midnight Sapphire Glass) ----------------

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
    background = Color(0xFFECF2FA),
    onBackground = Color(0xFF0D1421),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0D1421),
    surfaceVariant = Color(0xFFE1E8F3),
    onSurfaceVariant = Color(0xFF4F5D73),
    outline = Color(0xFF6B7B93),
    outlineVariant = Color(0xFFCBD5E4),
    error = Color(0xFFFF3B30),
    errorContainer = Color(0xFFFFE2E0)
)

val SlateInkLightGlass = GlassPalette(
    isDark = false,
    backdropBase = Color(0xFFECF2FA),
    backdropOrbPrimary = Color(0xFFBBD8FF),
    backdropOrbSecondary = Color(0xFFD8D0FF),
    backdropOrbTertiary = Color(0xFFC2F0F4),
    surfaceTop = Color(0xD1FFFFFF),
    surfaceBottom = Color(0x99F5F9FF),
    elevatedTop = Color(0xEBFFFFFF),
    elevatedBottom = Color(0xBDF2F7FF),
    controlTrack = Color(0x47B4C4DA),
    specularRimStart = Color(0xFAFFFFFF),
    specularRimMid = Color(0x57FFFFFF),
    specularRimEnd = Color(0x94C7DCFA),
    outerHairline = Color(0x14081B38),
    innerTopHighlight = Color(0xC2FFFFFF),
    divider = Color(0x1A0F1D33),
    sheetScrim = Color(0x330B1424),
    accentGlow = Color(0x36007AFF)
)

val SlateInkLightBoardColors = SudokuBoardColors(
    boardSurface = Color(0xDEFFFFFF),
    gridHairline = Color(0x2B0F172A),
    subgridBorder = Color(0xB30F172A),
    outerBorder = Color(0x2E0F172A),
    givenText = Color(0xFF0D1421),
    playerText = Color(0xFF0066E6),
    noteText = Color(0xFF526178),
    selectedCellFill = Color(0x42007AFF),
    selectedCellStroke = Color(0xFF007AFF),
    peerZoneFill = Color(0x1A4F6D9A),
    matchingDigitFill = Color(0xFF007AFF),
    matchingDigitText = Color(0xFFFFFFFF),
    conflictFill = Color(0x40FF3B30),
    conflictText = Color(0xFFD6251A),
    hintTargetFill = Color(0x66FFD60A),
    hintEvidenceFill = Color(0x38007AFF),
    waveHighlightFill = Color(0x665AC8FA)
)

val SlateInkDarkScheme: ColorScheme = darkColorScheme(
    primary = Color(0xFF64B5FF),
    onPrimary = Color(0xFF00254D),
    primaryContainer = Color(0xFF143A70),
    onPrimaryContainer = Color(0xFFD8ECFF),
    secondary = Color(0xFFCFD8E6),
    onSecondary = Color(0xFF0F172A),
    secondaryContainer = Color(0xFF1A2438),
    onSecondaryContainer = Color(0xFFE2E8F0),
    tertiary = Color(0xFFA7A5FF),
    background = Color(0xFF080C16),
    onBackground = Color(0xFFF3F6FC),
    surface = Color(0xFF111827),
    onSurface = Color(0xFFF3F6FC),
    surfaceVariant = Color(0xFF1D273B),
    onSurfaceVariant = Color(0xFF96A5BC),
    outline = Color(0xFF63748F),
    outlineVariant = Color(0xFF26334A),
    error = Color(0xFFFF6961),
    errorContainer = Color(0xFF5C1D1D)
)

val SlateInkDarkGlass = GlassPalette(
    isDark = true,
    backdropBase = Color(0xFF070B14),
    backdropOrbPrimary = Color(0xFF10336E),
    backdropOrbSecondary = Color(0xFF2C1E5C),
    backdropOrbTertiary = Color(0xFF0A3A4F),
    surfaceTop = Color(0x9E1E293D),
    surfaceBottom = Color(0x78101726),
    elevatedTop = Color(0xC2283650),
    elevatedBottom = Color(0x99172033),
    controlTrack = Color(0x7A060A12),
    specularRimStart = Color(0x57FFFFFF),
    specularRimMid = Color(0x18FFFFFF),
    specularRimEnd = Color(0x3364B5FF),
    outerHairline = Color(0x52000000),
    innerTopHighlight = Color(0x2EFFFFFF),
    divider = Color(0x21FFFFFF),
    sheetScrim = Color(0x6B000000),
    accentGlow = Color(0x4D64B5FF)
)

val SlateInkDarkBoardColors = SudokuBoardColors(
    boardSurface = Color(0xB8111929),
    gridHairline = Color(0x26FFFFFF),
    subgridBorder = Color(0x78DCE8FA),
    outerBorder = Color(0x3DFFFFFF),
    givenText = Color(0xFFF7FAFF),
    playerText = Color(0xFF6BC0FF),
    noteText = Color(0xFF94A5BE),
    selectedCellFill = Color(0x4D64B5FF),
    selectedCellStroke = Color(0xFF64B5FF),
    peerZoneFill = Color(0x17FFFFFF),
    matchingDigitFill = Color(0xFF64B5FF),
    matchingDigitText = Color(0xFF042042),
    conflictFill = Color(0x59FF453A),
    conflictText = Color(0xFFFFABA6),
    hintTargetFill = Color(0x59806214),
    hintEvidenceFill = Color(0x401C447A),
    waveHighlightFill = Color(0x663B82F6)
)

// ---------------- 3. OLED NIGHT (Pure Black Obsidian & Warm Luminous Glass) ----------------

val OledNightScheme: ColorScheme = darkColorScheme(
    primary = Color(0xFFF0CA7E),
    onPrimary = Color(0xFF261A04),
    primaryContainer = Color(0xFF3C2E12),
    onPrimaryContainer = Color(0xFFFFECC4),
    secondary = Color(0xFFD6D6DC),
    onSecondary = Color(0xFF151518),
    secondaryContainer = Color(0xFF17171B),
    onSecondaryContainer = Color(0xFFE7E7EC),
    tertiary = Color(0xFF7BE6BB),
    background = Color(0xFF000000),
    onBackground = Color(0xFFF6F3EC),
    surface = Color(0xFF0B0C0E),
    onSurface = Color(0xFFF6F3EC),
    surfaceVariant = Color(0xFF15161B),
    onSurfaceVariant = Color(0xFFA19E96),
    outline = Color(0xFF56565F),
    outlineVariant = Color(0xFF24252B),
    error = Color(0xFFFF7B72),
    errorContainer = Color(0xFF4F1A16)
)

val OledNightGlass = GlassPalette(
    isDark = true,
    backdropBase = Color(0xFF000000),
    backdropOrbPrimary = Color(0xFF241A08),
    backdropOrbSecondary = Color(0xFF0C1F1A),
    backdropOrbTertiary = Color(0xFF12141E),
    surfaceTop = Color(0x941A1B20),
    surfaceBottom = Color(0x730B0C0F),
    elevatedTop = Color(0xB825262E),
    elevatedBottom = Color(0x94131419),
    controlTrack = Color(0x8F050507),
    specularRimStart = Color(0x47FFFFFF),
    specularRimMid = Color(0x14FFFFFF),
    specularRimEnd = Color(0x2BF0CA7E),
    outerHairline = Color(0x66000000),
    innerTopHighlight = Color(0x24FFFFFF),
    divider = Color(0x1CFFFFFF),
    sheetScrim = Color(0x78000000),
    accentGlow = Color(0x40F0CA7E)
)

val OledNightBoardColors = SudokuBoardColors(
    boardSurface = Color(0xB3090A0D),
    gridHairline = Color(0x22FFFFFF),
    subgridBorder = Color(0x6EE4E4EC),
    outerBorder = Color(0x38FFFFFF),
    givenText = Color(0xFFF8F5EE),
    playerText = Color(0xFFF0CA7E),
    noteText = Color(0xFFA09C94),
    selectedCellFill = Color(0x47F0CA7E),
    selectedCellStroke = Color(0xFFF0CA7E),
    peerZoneFill = Color(0x14FFFFFF),
    matchingDigitFill = Color(0xFFF0CA7E),
    matchingDigitText = Color(0xFF1E1403),
    conflictFill = Color(0x54E5483D),
    conflictText = Color(0xFFFFACA3),
    hintTargetFill = Color(0x526E5518),
    hintEvidenceFill = Color(0x381D4235),
    waveHighlightFill = Color(0x59A38338)
)

fun dynamicBoardColorsFromScheme(scheme: ColorScheme, isDark: Boolean): SudokuBoardColors {
    return SudokuBoardColors(
        boardSurface = if (isDark) scheme.surface.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.84f),
        gridHairline = scheme.onSurface.copy(alpha = if (isDark) 0.16f else 0.18f),
        subgridBorder = scheme.onSurface.copy(alpha = if (isDark) 0.48f else 0.68f),
        outerBorder = scheme.onSurface.copy(alpha = if (isDark) 0.24f else 0.18f),
        givenText = scheme.onSurface,
        playerText = scheme.primary,
        noteText = scheme.onSurfaceVariant,
        selectedCellFill = scheme.primary.copy(alpha = if (isDark) 0.30f else 0.24f),
        selectedCellStroke = scheme.primary,
        peerZoneFill = scheme.onSurface.copy(alpha = if (isDark) 0.09f else 0.08f),
        matchingDigitFill = scheme.primary,
        matchingDigitText = scheme.onPrimary,
        conflictFill = scheme.error.copy(alpha = if (isDark) 0.34f else 0.25f),
        conflictText = scheme.error,
        hintTargetFill = scheme.tertiaryContainer.copy(alpha = 0.75f),
        hintEvidenceFill = scheme.primary.copy(alpha = 0.22f),
        waveHighlightFill = scheme.primary.copy(alpha = 0.35f)
    )
}

fun dynamicGlassPaletteFromScheme(scheme: ColorScheme, isDark: Boolean): GlassPalette {
    return if (isDark) {
        GlassPalette(
            isDark = true,
            backdropBase = scheme.background,
            backdropOrbPrimary = scheme.primaryContainer,
            backdropOrbSecondary = scheme.tertiaryContainer,
            backdropOrbTertiary = scheme.secondaryContainer,
            surfaceTop = scheme.surfaceVariant.copy(alpha = 0.62f),
            surfaceBottom = scheme.surface.copy(alpha = 0.46f),
            elevatedTop = scheme.surfaceVariant.copy(alpha = 0.78f),
            elevatedBottom = scheme.surface.copy(alpha = 0.62f),
            controlTrack = Color.Black.copy(alpha = 0.45f),
            specularRimStart = Color.White.copy(alpha = 0.32f),
            specularRimMid = Color.White.copy(alpha = 0.09f),
            specularRimEnd = scheme.primary.copy(alpha = 0.22f),
            outerHairline = Color.Black.copy(alpha = 0.32f),
            innerTopHighlight = Color.White.copy(alpha = 0.17f),
            divider = Color.White.copy(alpha = 0.12f),
            sheetScrim = Color.Black.copy(alpha = 0.44f),
            accentGlow = scheme.primary.copy(alpha = 0.30f)
        )
    } else {
        GlassPalette(
            isDark = false,
            backdropBase = scheme.background,
            backdropOrbPrimary = scheme.primaryContainer,
            backdropOrbSecondary = scheme.tertiaryContainer,
            backdropOrbTertiary = scheme.secondaryContainer,
            surfaceTop = Color.White.copy(alpha = 0.82f),
            surfaceBottom = scheme.surface.copy(alpha = 0.58f),
            elevatedTop = Color.White.copy(alpha = 0.92f),
            elevatedBottom = scheme.surface.copy(alpha = 0.74f),
            controlTrack = scheme.outlineVariant.copy(alpha = 0.45f),
            specularRimStart = Color.White.copy(alpha = 0.96f),
            specularRimMid = Color.White.copy(alpha = 0.35f),
            specularRimEnd = scheme.primaryContainer.copy(alpha = 0.65f),
            outerHairline = Color.Black.copy(alpha = 0.08f),
            innerTopHighlight = Color.White.copy(alpha = 0.75f),
            divider = scheme.onSurface.copy(alpha = 0.10f),
            sheetScrim = Color.Black.copy(alpha = 0.22f),
            accentGlow = scheme.primary.copy(alpha = 0.22f)
        )
    }
}
