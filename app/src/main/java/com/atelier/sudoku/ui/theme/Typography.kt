package com.atelier.sudoku.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import com.atelier.sudoku.R

@OptIn(ExperimentalTextApi::class)
private fun instrument(weight: FontWeight) = Font(
    resId = R.font.instrument_sans,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight))
)

/** Clean iOS-style geometric sans-serif (bundled Instrument Sans variable font). */
val KansoFontFamily = FontFamily(
    instrument(FontWeight.Normal),
    instrument(FontWeight.Medium),
    instrument(FontWeight.SemiBold),
    instrument(FontWeight.Bold)
)

private val TightOpticalPlatformStyle = PlatformTextStyle(
    includeFontPadding = false
)

private val CenteredLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.Both
)

/**
 * Refined iOS-inspired sans-serif typographic scale with tight letter tracking, clear hierarchy,
 * and tabular numerals (`tnum`) for timers, stats, and numeric alignment.
 */
val KansoTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = KansoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.8).sp,
        platformStyle = TightOpticalPlatformStyle
    ),
    headlineMedium = TextStyle(
        fontFamily = KansoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 31.sp,
        letterSpacing = (-0.5).sp,
        fontFeatureSettings = "tnum",
        platformStyle = TightOpticalPlatformStyle
    ),
    headlineSmall = TextStyle(
        fontFamily = KansoFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 21.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.35).sp,
        fontFeatureSettings = "tnum",
        platformStyle = TightOpticalPlatformStyle
    ),
    titleLarge = TextStyle(
        fontFamily = KansoFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 23.sp,
        letterSpacing = (-0.25).sp,
        fontFeatureSettings = "tnum",
        platformStyle = TightOpticalPlatformStyle
    ),
    titleMedium = TextStyle(
        fontFamily = KansoFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 21.sp,
        letterSpacing = (-0.18).sp,
        fontFeatureSettings = "tnum",
        platformStyle = TightOpticalPlatformStyle
    ),
    titleSmall = TextStyle(
        fontFamily = KansoFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 19.sp,
        letterSpacing = (-0.12).sp,
        fontFeatureSettings = "tnum",
        platformStyle = TightOpticalPlatformStyle
    ),
    bodyLarge = TextStyle(
        fontFamily = KansoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 21.sp,
        letterSpacing = (-0.12).sp,
        fontFeatureSettings = "tnum",
        platformStyle = TightOpticalPlatformStyle
    ),
    bodyMedium = TextStyle(
        fontFamily = KansoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = (-0.1).sp,
        fontFeatureSettings = "tnum",
        platformStyle = TightOpticalPlatformStyle
    ),
    bodySmall = TextStyle(
        fontFamily = KansoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = (-0.06).sp,
        fontFeatureSettings = "tnum",
        platformStyle = TightOpticalPlatformStyle
    ),
    labelLarge = TextStyle(
        fontFamily = KansoFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        letterSpacing = (-0.1).sp,
        fontFeatureSettings = "tnum",
        platformStyle = TightOpticalPlatformStyle,
        lineHeightStyle = CenteredLineHeightStyle
    ),
    labelMedium = TextStyle(
        fontFamily = KansoFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 15.sp,
        letterSpacing = (-0.05).sp,
        fontFeatureSettings = "tnum",
        platformStyle = TightOpticalPlatformStyle,
        lineHeightStyle = CenteredLineHeightStyle
    ),
    labelSmall = TextStyle(
        fontFamily = KansoFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.sp,
        fontFeatureSettings = "tnum",
        platformStyle = TightOpticalPlatformStyle,
        lineHeightStyle = CenteredLineHeightStyle
    )
)
