package com.atelier.sudoku

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.atelier.sudoku.data.preferences.EditorialTheme
import com.atelier.sudoku.data.preferences.ThemeDarkConfig
import com.atelier.sudoku.data.preferences.UserPreferences
import com.atelier.sudoku.ui.navigation.SudokuNavHost
import com.atelier.sudoku.ui.theme.KansoSudokuTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val container = (application as SudokuApplication).container

        // Read stored prefs once before the first frame so the very first composition already
        // uses the user's real theme (no light-theme flash for dark / OLED users).
        val initialPrefs: UserPreferences = runBlocking {
            container.preferencesRepository.preferencesFlow.first()
        }

        setContent {
            val prefs by container.preferencesRepository.preferencesFlow
                .collectAsStateWithLifecycle(initialValue = initialPrefs)

            val systemDark = isSystemInDarkTheme()
            val isDarkActive = when {
                prefs.theme == EditorialTheme.OLED_NIGHT -> true
                prefs.darkConfig == ThemeDarkConfig.DARK -> true
                prefs.darkConfig == ThemeDarkConfig.LIGHT -> false
                else -> systemDark
            }

            // Keep edge-to-edge status & navigation bar icon contrast crisp across live theme changes
            LaunchedEffect(isDarkActive) {
                val barStyle = if (isDarkActive) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
            }

            KansoSudokuTheme(
                editorialTheme = prefs.theme,
                darkConfig = prefs.darkConfig
            ) {
                SudokuNavHost(container = container)
            }
        }
    }
}
