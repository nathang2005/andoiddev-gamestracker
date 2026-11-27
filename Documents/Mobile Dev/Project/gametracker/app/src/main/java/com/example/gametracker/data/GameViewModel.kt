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
) : ViewModel() {
    private val _errors = MutableSharedFlow<String>(extraBufferCapacity = 1)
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
        isCompleted: Boolean,
        isFavourite: Boolean,
    ) {
        launchDatabaseOperation("save the game") {
            gameRepository.insertGame(
                Game(
                    title = title,
                    trophyCount = trophyCount,
                    trophyMax = trophyMax,
                    isCompleted = isCompleted,
                    isFavourite = isFavourite,
                ),
            )
        }
    }

    fun updateGame(game: Game) {
        launchDatabaseOperation("update the game") {
            gameRepository.updateGame(game)
        }
    }

    fun deleteGame(game: Game) {
        launchDatabaseOperation("delete the game") {
            gameRepository.deleteGame(game)
        }
    }

    private fun launchDatabaseOperation(
        action: String,
        operation: suspend () -> Unit,
    ) {
        viewModelScope.launch {
            try {
                operation()
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Exception) {
                val detail = error.message?.let { ": $it" }.orEmpty()
                _errors.emit("Could not $action$detail")
            }
        }
    }
}

class GameViewModelFactory(
    private val gameRepository: GameRepository,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (!modelClass.isAssignableFrom(GameViewModel::class.java)) {
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
        @Suppress("UNCHECKED_CAST")
        return GameViewModel(gameRepository) as T
    }
}
