package com.atelier.sudoku

import com.atelier.sudoku.data.local.GameHistoryEntity
import com.atelier.sudoku.data.repository.SudokuRepository
import com.atelier.sudoku.domain.model.Difficulty
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class StatsAggregationTest {

    @Test
    fun `computeStatsOverview calculates win rates, best times, and daily streaks accurately`() {
        val today = LocalDate.of(2026, 12, 21)
        val records = listOf(
            GameHistoryEntity(
                id = 1,
                difficultyName = Difficulty.MEDIUM.name,
                isDailyChallenge = true,
                dailyDateIso = "2026-12-19",
                won = true,
                elapsedSeconds = 300L,
                mistakes = 0,
                hintsUsed = 0,
                completedAtEpochMs = 1_000L
            ),
            GameHistoryEntity(
                id = 2,
                difficultyName = Difficulty.HARD.name,
                isDailyChallenge = false,
                dailyDateIso = null,
                won = false,
                elapsedSeconds = 400L,
                mistakes = 3,
                hintsUsed = 1,
                completedAtEpochMs = 2_000L
            ),
            GameHistoryEntity(
                id = 3,
                difficultyName = Difficulty.MEDIUM.name,
                isDailyChallenge = true,
                dailyDateIso = "2026-12-20",
                won = true,
                elapsedSeconds = 240L,
                mistakes = 1,
                hintsUsed = 0,
                completedAtEpochMs = 3_000L
            ),
            GameHistoryEntity(
                id = 4,
                difficultyName = Difficulty.MEDIUM.name,
                isDailyChallenge = true,
                dailyDateIso = "2026-12-21",
                won = true,
                elapsedSeconds = 210L,
                mistakes = 0,
                hintsUsed = 0,
                completedAtEpochMs = 4_000L
            )
        )

        val stats = SudokuRepository.computeStatsOverview(
            recordsDesc = records.reversed(),
            today = today
        )

        assertEquals(4, stats.totalPlayed)
        assertEquals(3, stats.totalWon)
        assertEquals(75, stats.overallWinRatePercent)
        assertEquals(2, stats.currentWinStreak)
        assertEquals(2, stats.bestWinStreak)
        assertEquals(3, stats.currentDailyStreak)
        assertEquals(3, stats.bestDailyStreak)

        val mediumStats = stats.perDifficulty.first { it.difficulty == Difficulty.MEDIUM }
        assertEquals(3, mediumStats.gamesPlayed)
        assertEquals(3, mediumStats.gamesWon)
        assertEquals(210L, mediumStats.bestTimeSeconds)
        assertEquals(250L, mediumStats.averageTimeSeconds)
        assertEquals(2, mediumStats.flawlessWins)
    }
}
