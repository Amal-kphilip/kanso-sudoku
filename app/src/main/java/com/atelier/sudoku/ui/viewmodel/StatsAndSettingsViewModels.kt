package com.atelier.sudoku.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.atelier.sudoku.data.preferences.EditorialTheme
import com.atelier.sudoku.data.preferences.ThemeDarkConfig
import com.atelier.sudoku.data.preferences.UserPreferences
import com.atelier.sudoku.data.preferences.UserPreferencesRepository
import com.atelier.sudoku.data.repository.StatsOverview
import com.atelier.sudoku.data.repository.SudokuRepository
import com.atelier.sudoku.domain.model.Difficulty
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.YearMonth

data class StatsUiState(
    val overview: StatsOverview = StatsOverview(),
    val selectedDifficulty: Difficulty = Difficulty.MEDIUM,
    val displayedMonth: YearMonth = YearMonth.now()
)

class StatsViewModel(
    sudokuRepository: SudokuRepository
) : ViewModel() {

    private val selectedDifficulty = MutableStateFlow(Difficulty.MEDIUM)
    private val displayedMonth = MutableStateFlow(YearMonth.now())

    val uiState: StateFlow<StatsUiState> = combine(
        sudokuRepository.statsOverviewFlow,
        selectedDifficulty,
        displayedMonth
    ) { overview, diff, month ->
        StatsUiState(
            overview = overview,
            selectedDifficulty = diff,
            displayedMonth = month
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StatsUiState()
    )

    fun selectDifficulty(difficulty: Difficulty) {
        selectedDifficulty.value = difficulty
    }

    fun shiftMonth(deltaMonths: Long) {
        displayedMonth.value = displayedMonth.value.plusMonths(deltaMonths)
    }

    companion object {
        fun factory(sudokuRepository: SudokuRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return StatsViewModel(sudokuRepository) as T
                }
            }
    }
}

class SettingsViewModel(
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = preferencesRepository.preferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UserPreferences()
        )

    fun setTheme(theme: EditorialTheme) {
        viewModelScope.launch { preferencesRepository.setTheme(theme) }
    }

    fun setDarkConfig(config: ThemeDarkConfig) {
        viewModelScope.launch { preferencesRepository.setDarkConfig(config) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setSoundEnabled(enabled) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setHapticsEnabled(enabled) }
    }

    fun setShowTimer(show: Boolean) {
        viewModelScope.launch { preferencesRepository.setShowTimer(show) }
    }

    fun setMistakeLimitEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setMistakeLimitEnabled(enabled) }
    }

    fun setAutoPruneNotes(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setAutoPruneNotes(enabled) }
    }

    fun setHighlightSelected(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setHighlightSelected(enabled) }
    }

    fun setHighlightPeerZones(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setHighlightPeerZones(enabled) }
    }

    fun setHighlightMatchingDigits(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setHighlightMatchingDigits(enabled) }
    }

    fun setHighlightConflicts(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setHighlightConflicts(enabled) }
    }

    fun setDimCompletedDigits(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setDimCompletedDigits(enabled) }
    }

    companion object {
        fun factory(preferencesRepository: UserPreferencesRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return SettingsViewModel(preferencesRepository) as T
                }
            }
    }
}
