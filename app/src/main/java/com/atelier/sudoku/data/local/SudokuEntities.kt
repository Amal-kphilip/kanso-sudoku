package com.atelier.sudoku.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "active_games")
data class ActiveGameEntity(
    @PrimaryKey
    val slotId: String = PRIMARY_SLOT,
    val difficultyName: String,
    val isDailyChallenge: Boolean,
    val dailyDateIso: String?,
    val givensString: String,
    val valuesString: String,
    val solutionString: String,
    val notesJson: String,
    val undoStackJson: String,
    val elapsedSeconds: Long,
    val mistakes: Int,
    val hintsUsed: Int,
    val progress: Float,
    val updatedAtEpochMs: Long
) {
    companion object {
        const val PRIMARY_SLOT = "ACTIVE_PRIMARY"
    }
}

@Entity(tableName = "game_history")
data class GameHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val difficultyName: String,
    val isDailyChallenge: Boolean,
    val dailyDateIso: String?,
    val won: Boolean,
    val elapsedSeconds: Long,
    val mistakes: Int,
    val hintsUsed: Int,
    val completedAtEpochMs: Long
)
