package com.example.gametracker.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.gametracker.R
import com.example.gametracker.model.Game

@Composable
fun EditGameScreen(
    game: Game,
    onSaveGame: (Game) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    GameEditorForm(
        screenTitle = stringResource(R.string.edit_game_title),
        saveLabel = stringResource(R.string.save_changes),
        initialGame = game,
        onSaveGame = { title, trophyCount, trophyMax, hoursPlayed, isCompleted, isFavourite ->
            onSaveGame(
                game.copy(
                    title = title,
                    trophyCount = trophyCount,
                    trophyMax = trophyMax,
                    hoursPlayed = hoursPlayed,
                    isCompleted = isCompleted,
                    isFavourite = isFavourite,
                ),
            )
        },
        onCancel = onCancel,
        modifier = modifier,
    )
}