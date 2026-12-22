package com.atelier.sudoku.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.ExperimentalTextApi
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

/** Instrument Sans (variable, bundled) in the weights the UI actually uses. */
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
 * Clean geometric/neo-grotesque Swiss print typographic scale with `includeFontPadding = false`
 * and tabular numerals (`tnum`) for crisp alignment across grids, timers, and ledgers.
 */
val KansoTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = KansoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.5).sp,
        platformStyle = TightOpticalPlatformStyle
    ),
    headlineMedium = TextStyle(
        fontFamily = KansoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.4).sp,
        fontFeatureSettings = "tnum",
        platformStyle = TightOpticalPlatformStyle
    ),
    headlineSmall = TextStyle(
        fontFamily = KansoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 25.sp,
        letterSpacing = (-0.2).sp,
        fontFeatureSettings = "tnum",
        platformStyle = TightOpticalPlatformStyle
    ),
    titleLarge = TextStyle(
        fontFamily = KansoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 23.sp,
        fontFeatureSettings = "tnum",
        platformStyle = TightOpticalPlatformStyle
    ),
    titleMedium = TextStyle(
        fontFamily = KansoFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        fontFeatureSettings = "tnum",
        platformStyle = TightOpticalPlatformStyle
    ),
    titleSmall = TextStyle(
        fontFamily = KansoFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        fontFeatureSettings = "tnum",
        platformStyle = TightOpticalPlatformStyle
    ),
    bodyLarge = TextStyle(
        fontFamily = KansoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 21.sp,
        fontFeatureSettings = "tnum",
        platformStyle = TightOpticalPlatformStyle
    ),
    bodyMedium = TextStyle(
        fontFamily = KansoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 19.sp,
        fontFeatureSettings = "tnum",
        platformStyle = TightOpticalPlatformStyle
    ),
    bodySmall = TextStyle(
        fontFamily = KansoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontFeatureSettings = "tnum",
        platformStyle = TightOpticalPlatformStyle
    ),
    labelLarge = TextStyle(
        fontFamily = KansoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp,
        fontFeatureSettings = "tnum",
        platformStyle = TightOpticalPlatformStyle,
        lineHeightStyle = CenteredLineHeightStyle
    ),
    labelMedium = TextStyle(
        fontFamily = KansoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.2.sp,
        fontFeatureSettings = "tnum",
        platformStyle = TightOpticalPlatformStyle,
        lineHeightStyle = CenteredLineHeightStyle
    ),
    labelSmall = TextStyle(
        fontFamily = KansoFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 10.sp,
        lineHeight = 12.sp,
        letterSpacing = 0.2.sp,
        fontFeatureSettings = "tnum",
        platformStyle = TightOpticalPlatformStyle,
        lineHeightStyle = CenteredLineHeightStyle
    )
)
