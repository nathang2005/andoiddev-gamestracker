package com.example.gametracker.data

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL

@Database(
    entities = [GameEntity::class],
    version = 3,
    exportSchema = true,
)
abstract class GameDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao

    companion object {
        private const val DATABASE_NAME = "game_tracker.db"

        @Volatile
        private var instance: GameDatabase? = null

        fun getInstance(context: Context): GameDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder<GameDatabase>(
                    context.applicationContext,
                    DATABASE_NAME,
                )
                    .setDriver(BundledSQLiteDriver())
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { instance = it }
            }

        private object MIGRATION_1_2 : Migration(1, 2) { // fixing spelling mistakes
            override suspend fun migrate(connection: SQLiteConnection) {
                connection.execSQL(
                    "ALTER TABLE games RENAME COLUMN trophie_count TO trophy_count",
                )
                connection.execSQL(
                    "ALTER TABLE games RENAME COLUMN trophie_max TO trophy_max",
                )
            }
        }

        private object MIGRATION_2_3 : Migration(2, 3) { // Adding a new column to the games table to track hours played (not in the original schema)
            override suspend fun migrate(connection: SQLiteConnection) {
                connection.execSQL(
                    "ALTER TABLE games ADD COLUMN hours_played INTEGER NOT NULL DEFAULT 0",
                )
            }
        }
    }
}
