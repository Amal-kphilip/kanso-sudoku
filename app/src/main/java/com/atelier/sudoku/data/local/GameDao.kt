package com.atelier.sudoku.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {

    @Query("SELECT * FROM active_games WHERE slotId = :slotId LIMIT 1")
    fun observeActiveGame(slotId: String = ActiveGameEntity.PRIMARY_SLOT): Flow<ActiveGameEntity?>

    @Query("SELECT * FROM active_games WHERE slotId = :slotId LIMIT 1")
    suspend fun getActiveGame(slotId: String = ActiveGameEntity.PRIMARY_SLOT): ActiveGameEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertActiveGame(entity: ActiveGameEntity)

    @Query("DELETE FROM active_games WHERE slotId = :slotId")
    suspend fun clearActiveGame(slotId: String = ActiveGameEntity.PRIMARY_SLOT)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistoryRecord(record: GameHistoryEntity)

    @Query("SELECT * FROM game_history ORDER BY completedAtEpochMs DESC")
    fun observeAllHistory(): Flow<List<GameHistoryEntity>>

    @Query("SELECT DISTINCT dailyDateIso FROM game_history WHERE isDailyChallenge = 1 AND won = 1 AND dailyDateIso IS NOT NULL")
    fun observeCompletedDailyDates(): Flow<List<String>>
}
