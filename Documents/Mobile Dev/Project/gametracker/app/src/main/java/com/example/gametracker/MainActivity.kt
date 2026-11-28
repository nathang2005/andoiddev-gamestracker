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
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gametracker.R
import com.example.gametracker.screens.AddGameScreen
import com.example.gametracker.screens.DeleteGameScreen
import com.example.gametracker.screens.EditGameScreen
import com.example.gametracker.screens.FavouritesScreen
import com.example.gametracker.screens.GamesListScreen
import com.example.gametracker.screens.HomeScreen
import com.example.gametracker.data.GameDatabase
import com.example.gametracker.data.GameOperation
import com.example.gametracker.data.GameRepository
import com.example.gametracker.data.GameViewModel
import com.example.gametracker.data.GameViewModelFactory
import com.example.gametracker.model.Game
import com.example.gametracker.ui.theme.GametrackerTheme
import com.example.gametracker.widget.GameStatsWidgetProvider
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val appContext = applicationContext
        val gameRepository = GameRepository(
            GameDatabase.getInstance(appContext).gameDao(),
        )
        val gameViewModel = ViewModelProvider(
            this,
            GameViewModelFactory(gameRepository) {
                GameStatsWidgetProvider.requestUpdate(appContext)
            },
        )[GameViewModel::class.java]

        setContent {
            GametrackerTheme {
                GameTrackerApp(gameViewModel)
            }
        }
    }
}

private enum class AppDestination(
    val label: Int,
    val icon: Int,
) {
    HOME(R.string.nav_home, R.drawable.ic_home),
    GAMES(R.string.nav_games, R.drawable.ic_trophy),
    FAVOURITES(R.string.nav_favourites, R.drawable.ic_favorite),
}

private enum class AppScreen {
    BROWSING,
    ADD_GAME,
    EDIT_GAME,
    DELETE_GAME,
}

@Composable
fun GameTrackerApp(viewModel: GameViewModel) {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestination.HOME) }
    var currentScreen by rememberSaveable { mutableStateOf(AppScreen.BROWSING) }
    var deleteReturnDestination by rememberSaveable { mutableStateOf(AppDestination.GAMES) }
    var selectedGameId by rememberSaveable { mutableStateOf<Long?>(null) }
    var gameForDetails by remember { mutableStateOf<Game?>(null) }
    var gamePickedByShake by rememberSaveable { mutableStateOf(false) }
    val games by viewModel.games.collectAsStateWithLifecycle()
    val favouriteGames by viewModel.favouriteGames.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    fun openDeleteScreen(game: Game) {
        selectedGameId = game.id
        deleteReturnDestination = currentDestination
        currentScreen = AppScreen.DELETE_GAME
    }

    LaunchedEffect(viewModel) {
        viewModel.errors.collect { error ->
            val action = when (error.operation) {
                GameOperation.SAVE -> context.getString(R.string.error_save_game)
                GameOperation.UPDATE -> context.getString(R.string.error_update_game)
                GameOperation.DELETE -> context.getString(R.string.error_delete_game)
            }
            val detail = error.detail?.let {
                context.getString(R.string.error_detail, it)
            }.orEmpty()
            val message = context.getString(R.string.database_error, action, detail)
            snackbarHostState.showSnackbar(message)
        }
    }

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            AppDestination.entries.forEach { destination ->
                item(
                    icon = {
                        Icon(
                            painter = painterResource(destination.icon),
                            contentDescription = stringResource(destination.label),
                        )
                    },
                    label = { Text(stringResource(destination.label)) },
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
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            snackbarHost = { SnackbarHost(snackbarHostState) },
        ) { contentPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(contentPadding),
            ) {
                when (currentScreen) {
                    AppScreen.ADD_GAME -> AddGameScreen(
                        onSaveGame = {
                                title,
                                trophyCount,
                                trophyMax,
                                hoursPlayed,
                                isCompleted,
                                isFavourite,
                            ->
                            viewModel.addGame(
                                title = title,
                                trophyCount = trophyCount,
                                trophyMax = trophyMax,
                                hoursPlayed = hoursPlayed,
                                isCompleted = isCompleted,
                                isFavourite = isFavourite,
                            )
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
                                    viewModel.updateGame(updatedGame)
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
                            Text(stringResource(R.string.game_unavailable))
                        }
                    }

                    AppScreen.DELETE_GAME -> DeleteGameScreen(
                        games = games,
                        initialSelectedGameId = selectedGameId,
                        onDeleteGame = { game ->
                            viewModel.deleteGame(game)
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
                            onPickGame = {
                                val nextGame = games
                                    .filterNot(Game::isCompleted)
                                    .randomOrNull()
                                if (nextGame == null) {
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar(
                                            context.getString(R.string.picker_no_games),
                                        )
                                    }
                                } else {
                                    gamePickedByShake = true
                                    gameForDetails = nextGame
                                }
                            },
                            modifier = Modifier.fillMaxSize(),
                        )

                        AppDestination.GAMES -> GamesListScreen(
                            games = games,
                            onAddGame = { currentScreen = AppScreen.ADD_GAME },
                            onGameSelected = {
                                gamePickedByShake = false
                                gameForDetails = it
                            },
                            onEditGame = { game ->
                                selectedGameId = game.id
                                currentScreen = AppScreen.EDIT_GAME
                            },
                            onDeleteGame = ::openDeleteScreen,
                            onToggleFavourite = { game ->
                                viewModel.updateGame(game.copy(isFavourite = !game.isFavourite))
                            },
                            modifier = Modifier.fillMaxSize(),
                        )

                        AppDestination.FAVOURITES -> FavouritesScreen(
                            favouriteGames = favouriteGames,
                            onBrowseGames = { currentDestination = AppDestination.GAMES },
                            onGameSelected = {
                                gamePickedByShake = false
                                gameForDetails = it
                            },
                            onEditGame = { game ->
                                selectedGameId = game.id
                                currentScreen = AppScreen.EDIT_GAME
                            },
                            onDeleteGame = ::openDeleteScreen,
                            onToggleFavourite = { game ->
                                viewModel.updateGame(game.copy(isFavourite = !game.isFavourite))
                            },
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }
        }
    }

    gameForDetails?.let { game ->
        val progress = stringResource(
            R.string.game_progress,
            game.trophyCount,
            game.trophyMax,
            stringResource(
                if (game.isCompleted) R.string.status_completed else R.string.status_in_progress,
            ),
        )
        val hoursPlayed = pluralStringResource(
            R.plurals.hours_played,
            game.hoursPlayed,
            game.hoursPlayed,
        )
        val status = stringResource(
            if (game.isCompleted) R.string.status_completed else R.string.status_in_progress,
        )
        val favourite = stringResource(
            if (game.isFavourite) R.string.favourite_yes else R.string.favourite_no,
        )
        AlertDialog(
            onDismissRequest = {
                gameForDetails = null
                gamePickedByShake = false
            },
            title = {
                Text(
                    if (gamePickedByShake) {
                        stringResource(R.string.picker_try_playing, game.title)
                    } else {
                        game.title
                    },
                )
            },
            text = {
                Text(
                    stringResource(
                        R.string.game_details,
                        progress,
                        hoursPlayed,
                        status,
                        favourite,
                    ),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (!gamePickedByShake) {
                            selectedGameId = game.id
                        }
                        gameForDetails = null
                        if (!gamePickedByShake) {
                            currentScreen = AppScreen.EDIT_GAME
                        } else {
                            gamePickedByShake = false
                        }
                    },
                ) {
                    Text(stringResource(if (gamePickedByShake) R.string.close else R.string.edit))
                }
            },
            dismissButton = {
                if (!gamePickedByShake) {
                    TextButton(
                        onClick = {
                            gameForDetails = null
                            gamePickedByShake = false
                        },
                    ) {
                        Text(stringResource(R.string.close))
                    }
                }
            },
        )
    }
}