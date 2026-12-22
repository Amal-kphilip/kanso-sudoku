package com.atelier.sudoku.ui.preview

import com.atelier.sudoku.data.preferences.UserPreferences
import com.atelier.sudoku.data.repository.DifficultyStats
import com.atelier.sudoku.data.repository.SavedGameSession
import com.atelier.sudoku.data.repository.StatsOverview
import com.atelier.sudoku.domain.engine.HintAction
import com.atelier.sudoku.domain.engine.HintTechnique
import com.atelier.sudoku.domain.engine.SudokuHint
import com.atelier.sudoku.domain.model.CellPosition
import com.atelier.sudoku.domain.model.Difficulty
import com.atelier.sudoku.domain.model.SudokuBoard
import com.atelier.sudoku.ui.viewmodel.GameUiState
import com.atelier.sudoku.ui.viewmodel.HomeUiState
import com.atelier.sudoku.ui.viewmodel.InputMode
import java.time.LocalDate
import java.time.YearMonth

object PreviewSampleData {

    private val sampleGivens = intArrayOf(
        5, 3, 0, 0, 7, 0, 0, 0, 0,
        6, 0, 0, 1, 9, 5, 0, 0, 0,
        0, 9, 8, 0, 0, 0, 0, 6, 0,
        8, 0, 0, 0, 6, 0, 0, 0, 3,
        4, 0, 0, 8, 0, 3, 0, 0, 1,
        7, 0, 0, 0, 2, 0, 0, 0, 6,
        0, 6, 0, 0, 0, 0, 2, 8, 0,
        0, 0, 0, 4, 1, 9, 0, 0, 5,
        0, 0, 0, 0, 8, 0, 0, 7, 9
    )

    private val sampleSolution = intArrayOf(
        5, 3, 4, 6, 7, 8, 9, 1, 2,
        6, 7, 2, 1, 9, 5, 3, 4, 8,
        1, 9, 8, 3, 4, 2, 5, 6, 7,
        8, 5, 9, 7, 6, 1, 4, 2, 3,
        4, 2, 6, 8, 5, 3, 7, 9, 1,
        7, 1, 3, 9, 2, 4, 8, 5, 6,
        9, 6, 1, 5, 3, 7, 2, 8, 4,
        2, 8, 7, 4, 1, 9, 6, 3, 5,
        3, 4, 5, 2, 8, 6, 1, 7, 9
    )

    val sampleBoard: SudokuBoard by lazy {
        SudokuBoard.fromPuzzleArrays(sampleGivens, sampleSolution)
            .placeDigit(CellPosition(0, 2), 4, autoPruneNotes = true).board
            .placeDigit(CellPosition(1, 1), 7, autoPruneNotes = true).board
            .toggleNote(CellPosition(0, 3), 2)
            .toggleNote(CellPosition(0, 3), 6)
            .toggleNote(CellPosition(0, 5), 6)
            .toggleNote(CellPosition(0, 5), 8)
            .toggleNote(CellPosition(2, 0), 1)
            .toggleNote(CellPosition(2, 0), 2)
    }

    val sampleHint = SudokuHint(
        technique = HintTechnique.HIDDEN_SINGLE_BOX,
        title = "Hidden Single in Box 1 • Place 1",
        explanation = "Within 3×3 Box 1, intersecting rows and columns block 1 from every other open cell, leaving R3C1 as its only valid spot.",
        primaryCell = CellPosition(2, 0),
        evidenceCells = setOf(CellPosition(1, 3)),
        zoneCells = setOf(
            CellPosition(0, 0), CellPosition(0, 1), CellPosition(0, 2),
            CellPosition(1, 0), CellPosition(1, 1), CellPosition(1, 2),
            CellPosition(2, 0), CellPosition(2, 1), CellPosition(2, 2)
        ),
        action = HintAction.PlaceDigit(CellPosition(2, 0), 1)
    )

    val sampleStatsOverview = StatsOverview(
        totalPlayed = 42,
        totalWon = 38,
        overallWinRatePercent = 90,
        currentWinStreak = 7,
        bestWinStreak = 14,
        currentDailyStreak = 5,
        bestDailyStreak = 11,
        completedDailyDates = setOf(
            "2026-12-03", "2026-12-05", "2026-12-08", "2026-12-12",
            "2026-12-17", "2026-12-18", "2026-12-19", "2026-12-20", "2026-12-21"
        ),
        perDifficulty = listOf(
            DifficultyStats(Difficulty.EASY, 12, 12, 100, 148L, 195L, 10),
            DifficultyStats(Difficulty.MEDIUM, 15, 14, 93, 264L, 330L, 9),
            DifficultyStats(Difficulty.HARD, 9, 8, 89, 412L, 510L, 4),
            DifficultyStats(Difficulty.EXPERT, 4, 3, 75, 645L, 740L, 1),
            DifficultyStats(Difficulty.MASTER, 2, 1, 50, 920L, 920L, 0)
        ),
        recentWinTimesSeconds = listOf(410L, 365L, 340L, 385L, 312L, 298L, 264L)
    )

    val sampleSavedSession = SavedGameSession(
        difficulty = Difficulty.HARD,
        isDailyChallenge = false,
        dailyDateIso = null,
        board = sampleBoard,
        undoStack = emptyList(),
        elapsedSeconds = 318L,
        mistakes = 1,
        hintsUsed = 0,
        progress = 0.58f,
        updatedAtEpochMs = System.currentTimeMillis()
    )

    val sampleHomeState = HomeUiState(
        selectedDifficulty = Difficulty.MEDIUM,
        activeSession = sampleSavedSession,
        stats = sampleStatsOverview,
        preferences = UserPreferences(),
        todayIso = "2026-12-21",
        isTodayDailyCompleted = true,
        displayedCalendarMonth = YearMonth.of(2026, 12)
    )

    val sampleGameState = GameUiState(
        isLoading = false,
        difficulty = Difficulty.HARD,
        isDailyChallenge = false,
        board = sampleBoard,
        selectedCell = CellPosition(0, 3),
        inputMode = InputMode.CELL_FIRST,
        isNotesMode = true,
        isPaused = false,
        elapsedSeconds = 318L,
        mistakes = 1,
        hintsUsed = 0,
        undoDepth = 4,
        activeHint = null,
        preferences = UserPreferences(mistakeLimitEnabled = true)
    )

    val sampleToday: LocalDate = LocalDate.of(2026, 12, 21)
}
