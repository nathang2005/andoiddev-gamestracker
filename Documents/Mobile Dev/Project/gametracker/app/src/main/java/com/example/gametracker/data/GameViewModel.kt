package com.example.gametracker.data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.gametracker.model.Game
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GameViewModel(
    private val gameRepository: GameRepository,
    private val onGamesChanged: () -> Unit,
) : ViewModel() {
    private val _errors = MutableSharedFlow<GameOperationError>(extraBufferCapacity = 1)
    val errors = _errors.asSharedFlow()

    val games: StateFlow<List<Game>> = gameRepository
        .observeAllGames()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    val favouriteGames: StateFlow<List<Game>> = gameRepository
        .observeFavouriteGames()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    fun addGame(
        title: String,
        trophyCount: Int,
        trophyMax: Int,
        hoursPlayed: Int,
        isCompleted: Boolean,
        isFavourite: Boolean,
    ) {
        launchDatabaseOperation(GameOperation.SAVE) {
            gameRepository.insertGame(
                Game(
                    title = title,
                    trophyCount = trophyCount,
                    trophyMax = trophyMax,
                    hoursPlayed = hoursPlayed,
                    isCompleted = isCompleted,
                    isFavourite = isFavourite,
                ),
            )
        }
    }

    fun updateGame(game: Game) {
        launchDatabaseOperation(GameOperation.UPDATE) {
            gameRepository.updateGame(game)
        }
    }

    fun deleteGame(game: Game) {
        launchDatabaseOperation(GameOperation.DELETE) {
            gameRepository.deleteGame(game)
        }
    }

    private fun launchDatabaseOperation(
        operationType: GameOperation,
        operation: suspend () -> Unit,
    ) {
        viewModelScope.launch {
            try {
                operation()
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Exception) {
                _errors.emit(GameOperationError(operationType, error.message))
                return@launch
            }
            onGamesChanged()
        }
    }
}

enum class GameOperation {
    SAVE,
    UPDATE,
    DELETE,
}

data class GameOperationError(
    val operation: GameOperation,
    val detail: String?,
)

class GameViewModelFactory(
    private val gameRepository: GameRepository,
    private val onGamesChanged: () -> Unit,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (!modelClass.isAssignableFrom(GameViewModel::class.java)) {
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
        @Suppress("UNCHECKED_CAST")
        return GameViewModel(gameRepository, onGamesChanged) as T
    }
}
