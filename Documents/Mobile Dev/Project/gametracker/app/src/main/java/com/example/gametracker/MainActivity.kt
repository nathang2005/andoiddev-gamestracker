package com.example.gametracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import com.example.gametracker.screens.AddGameScreen
import com.example.gametracker.screens.DeleteGameScreen
import com.example.gametracker.screens.EditGameScreen
import com.example.gametracker.screens.FavouritesScreen
import com.example.gametracker.screens.GamesListScreen
import com.example.gametracker.screens.HomeGame
import com.example.gametracker.screens.HomeScreen
import com.example.gametracker.ui.theme.GametrackerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GametrackerTheme {
                GameTrackerApp()
            }
        }
    }
}

private enum class AppDestination(
    val label: String,
    val icon: Int,
) {
    HOME("Home", R.drawable.ic_home),
    GAMES("Games", R.drawable.ic_account_box),
    FAVOURITES("Favourites", R.drawable.ic_favorite),
}

private enum class AppScreen {
    BROWSING,
    ADD_GAME,
    EDIT_GAME,
    DELETE_GAME,
}

@PreviewScreenSizes
@Composable
fun GameTrackerApp() {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestination.HOME) }
    var currentScreen by rememberSaveable { mutableStateOf(AppScreen.BROWSING) }
    var deleteReturnDestination by rememberSaveable { mutableStateOf(AppDestination.GAMES) }
    var selectedGameId by rememberSaveable { mutableStateOf<Long?>(null) }
    var nextGameId by rememberSaveable { mutableStateOf(1L) }
    var games by remember { mutableStateOf(emptyList<HomeGame>()) }
    var gameForDetails by remember { mutableStateOf<HomeGame?>(null) }

    fun updateGame(updatedGame: HomeGame) {
        games = games.map { game ->
            if (game.id == updatedGame.id) updatedGame else game
        }
    }

    fun openDeleteScreen(game: HomeGame) {
        selectedGameId = game.id
        deleteReturnDestination = currentDestination
        currentScreen = AppScreen.DELETE_GAME
    }

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            AppDestination.entries.forEach { destination ->
                item(
                    icon = {
                        Icon(
                            painter = painterResource(destination.icon),
                            contentDescription = destination.label,
                        )
                    },
                    label = { Text(destination.label) },
                    selected = destination == currentDestination,
                    onClick = {
                        currentDestination = destination
                        currentScreen = AppScreen.BROWSING
                        selectedGameId = null
                    },
                )
            }
        },
    ) {
        Scaffold(modifier = Modifier.fillMaxSize()) { contentPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(contentPadding),
            ) {
                when (currentScreen) {
                    AppScreen.ADD_GAME -> AddGameScreen(
                        onSaveGame = { title, trophyCount, trophyMax, isCompleted, isFavourite ->
                            games = games + HomeGame(
                                id = nextGameId,
                                title = title,
                                trophyCount = trophyCount,
                                trophyMax = trophyMax,
                                isCompleted = isCompleted,
                                isFavourite = isFavourite,
                            )
                            nextGameId += 1
                            currentScreen = AppScreen.BROWSING
                        },
                        onCancel = { currentScreen = AppScreen.BROWSING },
                        modifier = Modifier.fillMaxSize(),
                    )

                    AppScreen.EDIT_GAME -> {
                        val game = games.firstOrNull { it.id == selectedGameId }
                        if (game != null) {
                            EditGameScreen(
                                game = game,
                                onSaveGame = { updatedGame ->
                                    updateGame(updatedGame)
                                    selectedGameId = null
                                    currentScreen = AppScreen.BROWSING
                                },
                                onCancel = {
                                    selectedGameId = null
                                    currentScreen = AppScreen.BROWSING
                                },
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            Text("This game is no longer available.")
                        }
                    }

                    AppScreen.DELETE_GAME -> DeleteGameScreen(
                        games = games,
                        initialSelectedGameId = selectedGameId,
                        onDeleteGame = { game ->
                            games = games.filterNot { it.id == game.id }
                            selectedGameId = null
                            currentDestination = deleteReturnDestination
                            currentScreen = AppScreen.BROWSING
                        },
                        onCancel = {
                            selectedGameId = null
                            currentDestination = deleteReturnDestination
                            currentScreen = AppScreen.BROWSING
                        },
                        modifier = Modifier.fillMaxSize(),
                    )

                    AppScreen.BROWSING -> when (currentDestination) {
                        AppDestination.HOME -> HomeScreen(
                            games = games,
                            onAddGame = { currentScreen = AppScreen.ADD_GAME },
                            onEditGame = { game ->
                                selectedGameId = game.id
                                currentScreen = AppScreen.EDIT_GAME
                            },
                            onDeleteGame = ::openDeleteScreen,
                            onToggleFavourite = { game ->
                                updateGame(game.copy(isFavourite = !game.isFavourite))
                            },
                            modifier = Modifier.fillMaxSize(),
                        )

                        AppDestination.GAMES -> GamesListScreen(
                            games = games,
                            onAddGame = { currentScreen = AppScreen.ADD_GAME },
                            onGameSelected = { gameForDetails = it },
                            onEditGame = { game ->
                                selectedGameId = game.id
                                currentScreen = AppScreen.EDIT_GAME
                            },
                            onDeleteGame = ::openDeleteScreen,
                            onToggleFavourite = { game ->
                                updateGame(game.copy(isFavourite = !game.isFavourite))
                            },
                            modifier = Modifier.fillMaxSize(),
                        )

                        AppDestination.FAVOURITES -> FavouritesScreen(
                            games = games,
                            onBrowseGames = { currentDestination = AppDestination.GAMES },
                            onGameSelected = { gameForDetails = it },
                            onEditGame = { game ->
                                selectedGameId = game.id
                                currentScreen = AppScreen.EDIT_GAME
                            },
                            onDeleteGame = ::openDeleteScreen,
                            onToggleFavourite = { game ->
                                updateGame(game.copy(isFavourite = !game.isFavourite))
                            },
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }
        }
    }

    gameForDetails?.let { game ->
        AlertDialog(
            onDismissRequest = { gameForDetails = null },
            title = { Text(game.title) },
            text = {
                Text(
                    text = "${game.trophyCount} / ${game.trophyMax} trophies\n" +
                        "Status: ${if (game.isCompleted) "Completed" else "In progress"}\n" +
                        "Favourite: ${if (game.isFavourite) "Yes" else "No"}",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedGameId = game.id
                        gameForDetails = null
                        currentScreen = AppScreen.EDIT_GAME
                    },
                ) {
                    Text("Edit")
                }
            },
            dismissButton = {
                TextButton(onClick = { gameForDetails = null }) {
                    Text("Close")
                }
            },
        )
    }
}