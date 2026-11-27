package com.example.gametracker.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.gametracker.model.Game

@Composable
fun EditGameScreen(
    game: Game,
    onSaveGame: (Game) -> Unit,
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