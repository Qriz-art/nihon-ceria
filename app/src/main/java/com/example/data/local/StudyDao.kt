package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyDao {
  @Query("SELECT * FROM card_progress")
  fun getAllProgress(): Flow<List<CardProgressEntity>>

  @Query("SELECT * FROM card_progress WHERE cardId = :cardId LIMIT 1")
  suspend fun getProgressById(cardId: String): CardProgressEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertProgress(progress: CardProgressEntity)

  @Query("UPDATE card_progress SET hafalanWeight = :weight WHERE cardId = :cardId")
  suspend fun updateHafalanWeight(cardId: String, weight: Float)

  @Query("SELECT * FROM user_stats WHERE id = 1 LIMIT 1")
  fun getStats(): Flow<UserStatsEntity?>

  @Query("SELECT * FROM user_stats WHERE id = 1 LIMIT 1")
  suspend fun getStatsOnce(): UserStatsEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertStats(stats: UserStatsEntity)

  @Query("DELETE FROM card_progress")
  suspend fun clearProgress()

  @Query("DELETE FROM user_stats")
  suspend fun clearStats()
}
