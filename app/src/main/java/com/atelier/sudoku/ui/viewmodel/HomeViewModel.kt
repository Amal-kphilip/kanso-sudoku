package com.atelier.sudoku.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.atelier.sudoku.data.preferences.UserPreferences
import com.atelier.sudoku.data.preferences.UserPreferencesRepository
import com.atelier.sudoku.data.repository.SavedGameSession
import com.atelier.sudoku.data.repository.StatsOverview
import com.atelier.sudoku.data.repository.SudokuRepository
import com.atelier.sudoku.domain.model.Difficulty
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.YearMonth

data class HomeUiState(
    val selectedDifficulty: Difficulty = Difficulty.MEDIUM,
    val activeSession: SavedGameSession? = null,
    val stats: StatsOverview = StatsOverview(),
    val preferences: UserPreferences = UserPreferences(),
    val todayIso: String = LocalDate.now().toString(),
    val isTodayDailyCompleted: Boolean = false,
    val displayedCalendarMonth: YearMonth = YearMonth.now(),
    val showDailyCalendarSheet: Boolean = false
)

class HomeViewModel(
    private val sudokuRepository: SudokuRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val selectedDifficulty = MutableStateFlow(Difficulty.MEDIUM)
    private val displayedMonth = MutableStateFlow(YearMonth.now())
    private val showDailySheet = MutableStateFlow(false)

    val uiState: StateFlow<HomeUiState> = combine(
        selectedDifficulty,
        sudokuRepository.activeGameFlow,
        sudokuRepository.statsOverviewFlow,
        preferencesRepository.preferencesFlow,
        combine(displayedMonth, showDailySheet) { m, show -> m to show }
    ) { difficulty, activeSession, stats, prefs, (month, showSheet) ->
        val todayStr = LocalDate.now().toString()
        HomeUiState(
            selectedDifficulty = difficulty,
            activeSession = activeSession,
            stats = stats,
            preferences = prefs,
            todayIso = todayStr,
            isTodayDailyCompleted = todayStr in stats.completedDailyDates,
            displayedCalendarMonth = month,
            showDailyCalendarSheet = showSheet
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )

    fun selectDifficulty(difficulty: Difficulty) {
        selectedDifficulty.value = difficulty
    }

    fun toggleDailyCalendarSheet(visible: Boolean) {
        showDailySheet.value = visible
    }

    fun shiftCalendarMonth(deltaMonths: Long) {
        displayedMonth.value = displayedMonth.value.plusMonths(deltaMonths)
    }

    companion object {
        fun factory(
            sudokuRepository: SudokuRepository,
            preferencesRepository: UserPreferencesRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return HomeViewModel(sudokuRepository, preferencesRepository) as T
            }
        }
    }
}
