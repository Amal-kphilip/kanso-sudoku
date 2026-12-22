package com.atelier.sudoku.ui.theme

import android.app.Activity
import android.graphics.drawable.ColorDrawable
import android.os.Build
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
    val (colorScheme, boardColors) = when (editorialTheme) {
        EditorialTheme.WARM_PAPER -> {
            if (useDark) WarmPaperDarkScheme to WarmPaperDarkBoardColors
            else WarmPaperLightScheme to WarmPaperLightBoardColors
        }
        EditorialTheme.SLATE_INK -> {
            if (useDark) SlateInkDarkScheme to SlateInkDarkBoardColors
            else SlateInkLightScheme to SlateInkLightBoardColors
        }
        EditorialTheme.OLED_NIGHT -> {
            OledNightScheme to OledNightBoardColors
        }
        EditorialTheme.DYNAMIC_COLOR -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val dynamicScheme = if (useDark) {
                    dynamicDarkColorScheme(context)
                } else {
                    dynamicLightColorScheme(context)
                }
                dynamicScheme to dynamicBoardColorsFromScheme(dynamicScheme, useDark)
            } else {
                if (useDark) SlateInkDarkScheme to SlateInkDarkBoardColors
                else SlateInkLightScheme to SlateInkLightBoardColors
            }
        }
    }

    // Keep the native window background identical to the active palette so nothing white can
    // ever show through during transitions, rotations or system-bar changes.
    SideEffect {
        (context as? Activity)?.window?.setBackgroundDrawable(
            ColorDrawable(colorScheme.background.toArgb())
        )
    }

    CompositionLocalProvider(LocalSudokuBoardColors provides boardColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = KansoTypography,
            content = content
        )
    }
}
