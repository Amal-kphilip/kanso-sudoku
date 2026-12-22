package com.atelier.sudoku.data.repository

import com.atelier.sudoku.data.local.ActiveGameEntity
import com.atelier.sudoku.data.local.GameDao
import com.atelier.sudoku.data.local.GameHistoryEntity
import com.atelier.sudoku.domain.model.BoardSnapshot
import com.atelier.sudoku.domain.model.Difficulty
import com.atelier.sudoku.domain.model.SudokuBoard
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDate

data class SavedGameSession(
    val difficulty: Difficulty,
    val isDailyChallenge: Boolean,
    val dailyDateIso: String?,
    val board: SudokuBoard,
    val undoStack: List<BoardSnapshot>,
    val elapsedSeconds: Long,
    val mistakes: Int,
    val hintsUsed: Int,
    val progress: Float,
    val updatedAtEpochMs: Long
)

data class DifficultyStats(
    val difficulty: Difficulty,
    val gamesPlayed: Int,
    val gamesWon: Int,
    val winRatePercent: Int,
    val bestTimeSeconds: Long?,
    val averageTimeSeconds: Long?,
    val flawlessWins: Int
)

data class StatsOverview(
    val totalPlayed: Int = 0,
    val totalWon: Int = 0,
    val overallWinRatePercent: Int = 0,
    val currentWinStreak: Int = 0,
    val bestWinStreak: Int = 0,
    val currentDailyStreak: Int = 0,
    val bestDailyStreak: Int = 0,
    val completedDailyDates: Set<String> = emptySet(),
    val perDifficulty: List<DifficultyStats> = Difficulty.entries.map {
        DifficultyStats(it, 0, 0, 0, null, null, 0)
    },
    val recentWinTimesSeconds: List<Long> = emptyList()
)

class SudokuRepository(
    private val gameDao: GameDao
) {
    private val json = Json { ignoreUnknownKeys = true }

    val activeGameFlow: Flow<SavedGameSession?> = gameDao.observeActiveGame().map { entity ->
        entity?.toDomainSession()
    }

    val completedDailyDatesFlow: Flow<Set<String>> =
        gameDao.observeCompletedDailyDates().map { it.toSet() }

    val statsOverviewFlow: Flow<StatsOverview> = gameDao.observeAllHistory().map { records ->
        computeStatsOverview(records)
    }

    suspend fun getSavedSession(): SavedGameSession? =
        gameDao.getActiveGame()?.toDomainSession()

    suspend fun saveActiveSession(
        difficulty: Difficulty,
        isDailyChallenge: Boolean,
        dailyDateIso: String?,
        board: SudokuBoard,
        undoStack: List<BoardSnapshot>,
        elapsedSeconds: Long,
        mistakes: Int,
        hintsUsed: Int
    ) {
        // Cap persisted undo stack at 150 steps so DB writes remain compact
        val trimmedUndo = if (undoStack.size > 150) undoStack.takeLast(150) else undoStack
        val entity = ActiveGameEntity(
            difficultyName = difficulty.name,
            isDailyChallenge = isDailyChallenge,
            dailyDateIso = dailyDateIso,
            givensString = board.toGivensString(),
            valuesString = board.toValuesString(),
            solutionString = board.toSolutionString(),
            notesJson = json.encodeToString(board.toNotesMasks()),
            undoStackJson = json.encodeToString(trimmedUndo),
            elapsedSeconds = elapsedSeconds,
            mistakes = mistakes,
            hintsUsed = hintsUsed,
            progress = board.progress,
            updatedAtEpochMs = System.currentTimeMillis()
        )
        gameDao.upsertActiveGame(entity)
    }

    suspend fun clearActiveSession() {
        gameDao.clearActiveGame()
    }

    /**
     * Records a completed or failed game into Room history and clears the active auto-save slot.
     * Returns true if this win set a new personal best time for [difficulty].
     */
    suspend fun recordCompletedGame(
        difficulty: Difficulty,
        isDailyChallenge: Boolean,
        dailyDateIso: String?,
        won: Boolean,
        elapsedSeconds: Long,
        mistakes: Int,
        hintsUsed: Int,
        previousBestSeconds: Long?
    ): Boolean {
        gameDao.insertHistoryRecord(
            GameHistoryEntity(
                difficultyName = difficulty.name,
                isDailyChallenge = isDailyChallenge,
                dailyDateIso = dailyDateIso,
                won = won,
                elapsedSeconds = elapsedSeconds,
                mistakes = mistakes,
                hintsUsed = hintsUsed,
                completedAtEpochMs = System.currentTimeMillis()
            )
        )
        gameDao.clearActiveGame()
        return won && (previousBestSeconds == null || elapsedSeconds < previousBestSeconds)
    }

    private fun ActiveGameEntity.toDomainSession(): SavedGameSession? {
        return runCatching {
            val difficulty = Difficulty.valueOf(difficultyName)
            val notesMasks = json.decodeFromString<List<Int>>(notesJson)
            val undoStack = json.decodeFromString<List<BoardSnapshot>>(undoStackJson)
            val board = SudokuBoard.fromSerialized(
                givensString = givensString,
                valuesString = valuesString,
                solutionString = solutionString,
                notesMasks = notesMasks
            )
            SavedGameSession(
                difficulty = difficulty,
                isDailyChallenge = isDailyChallenge,
                dailyDateIso = dailyDateIso,
                board = board,
                undoStack = undoStack,
                elapsedSeconds = elapsedSeconds,
                mistakes = mistakes,
                hintsUsed = hintsUsed,
                progress = progress,
                updatedAtEpochMs = updatedAtEpochMs
            )
        }.getOrNull()
    }

    companion object {
        fun computeStatsOverview(
            recordsDesc: List<GameHistoryEntity>,
            today: LocalDate = LocalDate.now()
        ): StatsOverview {
            if (recordsDesc.isEmpty()) return StatsOverview()

            val chronological = recordsDesc.sortedBy { it.completedAtEpochMs }
            val totalPlayed = chronological.size
            val totalWon = chronological.count { it.won }
            val overallRate = ((totalWon * 100f) / totalPlayed.toFloat()).toInt()

            var runningStreak = 0
            var bestWinStreak = 0
            for (rec in chronological) {
                if (rec.won) {
                    runningStreak++
                    if (runningStreak > bestWinStreak) bestWinStreak = runningStreak
                } else {
                    runningStreak = 0
                }
            }
            val currentWinStreak = runningStreak

            val dailyDatesStrings = chronological
                .filter { it.isDailyChallenge && it.won && !it.dailyDateIso.isNullOrBlank() }
                .mapNotNull { it.dailyDateIso }
                .toSet()

            val parsedDates = dailyDatesStrings.mapNotNull {
                runCatching { LocalDate.parse(it) }.getOrNull()
            }.sorted()

            var bestDailyStreak = 0
            var curDailyRun = 0
            var prevDate: LocalDate? = null
            for (d in parsedDates) {
                if (prevDate == null || prevDate.plusDays(1) == d) {
                    curDailyRun++
                } else {
                    curDailyRun = 1
                }
                if (curDailyRun > bestDailyStreak) bestDailyStreak = curDailyRun
                prevDate = d
            }

            // Current daily streak is active if today or yesterday was completed
            var currentDailyStreak = 0
            var cursor = if (today in parsedDates) today else today.minusDays(1)
            val dateSet = parsedDates.toHashSet()
            while (cursor in dateSet) {
                currentDailyStreak++
                cursor = cursor.minusDays(1)
            }

            val perDifficulty = Difficulty.entries.map { diff ->
                val matching = chronological.filter { it.difficultyName == diff.name }
                val wins = matching.filter { it.won }
                val played = matching.size
                val wonCount = wins.size
                DifficultyStats(
                    difficulty = diff,
                    gamesPlayed = played,
                    gamesWon = wonCount,
                    winRatePercent = if (played == 0) 0 else ((wonCount * 100f) / played).toInt(),
                    bestTimeSeconds = wins.minOfOrNull { it.elapsedSeconds },
                    averageTimeSeconds = if (wins.isEmpty()) null else wins.sumOf { it.elapsedSeconds } / wins.size,
                    flawlessWins = wins.count { it.mistakes == 0 }
                )
            }

            val recentWinTimes = recordsDesc
                .filter { it.won }
                .take(10)
                .map { it.elapsedSeconds }
                .reversed()

            return StatsOverview(
                totalPlayed = totalPlayed,
                totalWon = totalWon,
                overallWinRatePercent = overallRate,
                currentWinStreak = currentWinStreak,
                bestWinStreak = bestWinStreak,
                currentDailyStreak = currentDailyStreak,
                bestDailyStreak = bestDailyStreak,
                completedDailyDates = dailyDatesStrings,
                perDifficulty = perDifficulty,
                recentWinTimesSeconds = recentWinTimes
            )
        }
    }
}
