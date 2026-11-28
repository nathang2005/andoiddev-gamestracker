package com.example.gametracker.data

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    @Query("SELECT * FROM games ORDER BY title COLLATE NOCASE ASC")
    fun observeAllGames(): Flow<List<GameEntity>>

    @Query("SELECT * FROM games ORDER BY title COLLATE NOCASE ASC")
    suspend fun getAllGames(): List<GameEntity>

    @Query("SELECT * FROM games WHERE favourite = 1 ORDER BY title COLLATE NOCASE ASC")
    fun observeFavouriteGames(): Flow<List<GameEntity>>

    @Query("SELECT * FROM games WHERE game_id = :gameId LIMIT 1")
    suspend fun getGameById(gameId: Long): GameEntity?

    @Insert
    suspend fun insertGame(game: GameEntity): Long

    @Update
    suspend fun updateGame(game: GameEntity)

    @Delete
    suspend fun deleteGame(game: GameEntity)

    @Query("DELETE FROM games WHERE game_id = :gameId")
    suspend fun deleteGameById(gameId: Long)
}
