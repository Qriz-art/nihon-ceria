package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

enum class AppThemeMode(val label: String) {
  SYSTEM("Otomatis"),
  LIGHT("Terang"),
  DARK("Gelap"),
}

@Entity(tableName = "card_progress")
data class CardProgressEntity(
  @PrimaryKey val cardId: String,
  val category: String,
  val isMastered: Boolean,
  val reviewCount: Int,
  val lastReviewedAt: Long = System.currentTimeMillis(),
  @ColumnInfo(defaultValue = "100") val hafalanWeight: Float = 100f,
)

@Entity(tableName = "user_stats")
data class UserStatsEntity(
  @PrimaryKey val id: Int = 1,
  val totalStars: Int = 0,
  val quizzesCompleted: Int = 0,
  val bestQuizScore: Int = 0,
  val currentStreak: Int = 0,
  val dailyStreak: Int = 0,
  val lastDailyQuizDate: String = "",
  val lastDailyQuizScore: Int = 0,
  val themeMode: String = AppThemeMode.SYSTEM.name,
)
