package com.example.gametracker.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun EditGameScreen(
    game: HomeGame,
    onSaveGame: (HomeGame) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    GameEditorForm(
        screenTitle = "Edit game",
        saveLabel = "Save changes",
        initialGame = game,
        onSaveGame = { title, trophyCount, trophyMax, isCompleted, isFavourite ->
            onSaveGame(
                game.copy(
                    title = title,
                    trophyCount = trophyCount,
                    trophyMax = trophyMax,
                    isCompleted = isCompleted,
                    isFavourite = isFavourite,
                ),
            )
        },
        onCancel = onCancel,
        modifier = modifier,
    )
}