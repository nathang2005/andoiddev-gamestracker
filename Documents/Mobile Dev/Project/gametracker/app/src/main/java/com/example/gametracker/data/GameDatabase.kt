package com.example.gametracker.data

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver

@Database(
    entities = [GameEntity::class],
    version = 1,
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
                    .build()
                    .also { instance = it }
            }
    }
}
