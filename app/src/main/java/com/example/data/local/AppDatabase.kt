package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
  entities = [CardProgressEntity::class, UserStatsEntity::class],
  version = 3,
  exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
  abstract fun studyDao(): StudyDao

  companion object {
    @Volatile private var INSTANCE: AppDatabase? = null

    val MIGRATION_1_2 =
      object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL("ALTER TABLE user_stats ADD COLUMN dailyStreak INTEGER NOT NULL DEFAULT 0")
          db.execSQL("ALTER TABLE user_stats ADD COLUMN lastDailyQuizDate TEXT NOT NULL DEFAULT ''")
          db.execSQL("ALTER TABLE user_stats ADD COLUMN lastDailyQuizScore INTEGER NOT NULL DEFAULT 0")
          db.execSQL("ALTER TABLE user_stats ADD COLUMN themeMode TEXT NOT NULL DEFAULT 'SYSTEM'")
        }
      }

    val MIGRATION_2_3 =
      object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL("ALTER TABLE card_progress ADD COLUMN hafalanWeight REAL NOT NULL DEFAULT 100")
        }
      }

    fun getInstance(context: Context): AppDatabase {
      return INSTANCE
        ?: synchronized(this) {
          INSTANCE
            ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "nihongo_ceria.db",
              )
              .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
              .build()
              .also { INSTANCE = it }
        }
    }
  }
}
