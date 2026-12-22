package com.atelier.sudoku.ui.theme

import android.app.Activity
import android.graphics.drawable.ColorDrawable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import com.atelier.sudoku.data.preferences.EditorialTheme
import com.atelier.sudoku.data.preferences.ThemeDarkConfig

@Composable
fun KansoSudokuTheme(
    editorialTheme: EditorialTheme = EditorialTheme.WARM_PAPER,
    darkConfig: ThemeDarkConfig = ThemeDarkConfig.FOLLOW_SYSTEM,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when {
        editorialTheme == EditorialTheme.OLED_NIGHT -> true
        darkConfig == ThemeDarkConfig.DARK -> true
        darkConfig == ThemeDarkConfig.LIGHT -> false
        else -> systemDark
    }

    val context = LocalContext.current
    val (colorScheme, boardColors, glassPalette) = when (editorialTheme) {
        EditorialTheme.WARM_PAPER -> {
            if (useDark) Triple(WarmPaperDarkScheme, WarmPaperDarkBoardColors, WarmPaperDarkGlass)
            else Triple(WarmPaperLightScheme, WarmPaperLightBoardColors, WarmPaperLightGlass)
        }
        EditorialTheme.SLATE_INK -> {
            if (useDark) Triple(SlateInkDarkScheme, SlateInkDarkBoardColors, SlateInkDarkGlass)
            else Triple(SlateInkLightScheme, SlateInkLightBoardColors, SlateInkLightGlass)
        }
        EditorialTheme.OLED_NIGHT -> {
            Triple(OledNightScheme, OledNightBoardColors, OledNightGlass)
        }
        EditorialTheme.DYNAMIC_COLOR -> {
            val dynamicScheme = if (useDark) {
                dynamicDarkColorScheme(context)
            } else {
                dynamicLightColorScheme(context)
            }
            Triple(
                dynamicScheme,
                dynamicBoardColorsFromScheme(dynamicScheme, useDark),
                dynamicGlassPaletteFromScheme(dynamicScheme, useDark)
            )
        }
    }

    // Keep native window background synced with the active backdrop base so transitions never flash.
    SideEffect {
        (context as? Activity)?.window?.setBackgroundDrawable(
            ColorDrawable(glassPalette.backdropBase.toArgb())
        )
    }

    CompositionLocalProvider(
        LocalSudokuBoardColors provides boardColors,
        LocalGlassPalette provides glassPalette
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = KansoTypography,
            content = content
        )
    }
}
