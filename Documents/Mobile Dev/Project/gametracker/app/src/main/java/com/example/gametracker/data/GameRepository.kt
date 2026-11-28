package com.example.gametracker.data

import com.example.gametracker.model.Game
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GameRepository(
    private val gameDao: GameDao,
) {
    fun observeAllGames(): Flow<List<Game>> =
        gameDao.observeAllGames().map { games ->
            games.map { it.toGame() }
        }

    fun observeFavouriteGames(): Flow<List<Game>> =
        gameDao.observeFavouriteGames().map { games ->
            games.map { it.toGame() }
        }

    suspend fun insertGame(game: Game): Long =
        gameDao.insertGame(game.toEntity())

    suspend fun updateGame(game: Game) {
        gameDao.updateGame(game.toEntity())
    }

    suspend fun deleteGame(game: Game) {
        gameDao.deleteGameById(game.id)
    }

    private fun GameEntity.toGame() = Game(
        id = gameId,
        title = title,
        trophyCount = trophyCount,
        trophyMax = trophyMax,
        hoursPlayed = hoursPlayed,
        isCompleted = completed,
        isFavourite = favourite,
    )

    private fun Game.toEntity() = GameEntity(
        gameId = id,
        title = title,
        trophyCount = trophyCount,
        trophyMax = trophyMax,
        hoursPlayed = hoursPlayed,
        completed = isCompleted,
        favourite = isFavourite,
    )
}
