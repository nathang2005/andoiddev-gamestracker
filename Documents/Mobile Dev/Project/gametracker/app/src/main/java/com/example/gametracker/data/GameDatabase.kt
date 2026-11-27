package com.example.gametracker.data

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import androidx.sqlite.driver.bundled.BundledSQLiteDriver

@Database(
    entities = [GameEntity::class],
    version = 2,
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
                        .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { instance = it }
            }

        private object MIGRATION_1_2 : Migration(1, 2) {
            override suspend fun migrate(connection: SQLiteConnection) {
                connection.execSQL(
                    "ALTER TABLE games RENAME COLUMN trophie_count TO trophy_count",
                )
                connection.execSQL(
                    "ALTER TABLE games RENAME COLUMN trophie_max TO trophy_max",
                )
            }
        }
    }
}
