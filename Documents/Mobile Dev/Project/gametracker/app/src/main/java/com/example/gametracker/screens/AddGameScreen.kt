package com.example.gametracker.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.gametracker.R
import com.example.gametracker.model.Game

@Composable
fun AddGameScreen(
    onSaveGame: (
        title: String,
        trophyCount: Int,
        trophyMax: Int,
        hoursPlayed: Int,
        isCompleted: Boolean,
        isFavourite: Boolean,
    ) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    GameEditorForm(
        screenTitle = stringResource(R.string.add_game_title),
        saveLabel = stringResource(R.string.add_game),
        onSaveGame = onSaveGame,
        onCancel = onCancel,
        modifier = modifier,
    )
}

@Composable
internal fun GameEditorForm(
    screenTitle: String,
    saveLabel: String,
    onSaveGame: (
        title: String,
        trophyCount: Int,
        trophyMax: Int,
        hoursPlayed: Int,
        isCompleted: Boolean,
        isFavourite: Boolean,
    ) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    initialGame: Game? = null,
) {
    var title by rememberSaveable(initialGame?.id) {
        mutableStateOf(initialGame?.title.orEmpty())
    }
    var trophyCountText by rememberSaveable(initialGame?.id) {
        mutableStateOf(initialGame?.trophyCount?.toString() ?: "0")
    }
    var trophyMaxText by rememberSaveable(initialGame?.id) {
        mutableStateOf(initialGame?.trophyMax?.toString() ?: "0")
    }
    var hoursPlayedText by rememberSaveable(initialGame?.id) {
        mutableStateOf(initialGame?.hoursPlayed?.toString() ?: "0")
    }
    var isCompleted by rememberSaveable(initialGame?.id) {
        mutableStateOf(initialGame?.isCompleted ?: false)
    }
    var isFavourite by rememberSaveable(initialGame?.id) {
        mutableStateOf(initialGame?.isFavourite ?: false)
    }
    var hasAttemptedSave by rememberSaveable(initialGame?.id) {
        mutableStateOf(false)
    }

    val trophyCount = trophyCountText.toIntOrNull()?.takeIf { it >= 0 }
    val trophyMax = trophyMaxText.toIntOrNull()?.takeIf { it >= 0 }
    val hoursPlayed = hoursPlayedText.toIntOrNull()?.takeIf { it >= 0 }
    val trophyCountExceedsMax =
        trophyCount != null && trophyMax != null && trophyCount > trophyMax
    val titleIsValid = title.isNotBlank()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
    ) {
        Text(
            text = screenTitle,
            style = MaterialTheme.typography.headlineMedium,
        )
        Spacer(Modifier.height(20.dp))

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text(stringResource(R.string.game_title_label)) },
            singleLine = true,
            isError = hasAttemptedSave && !titleIsValid,
            supportingText = {
                if (hasAttemptedSave && !titleIsValid) {
                    Text(stringResource(R.string.game_title_required))
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))

        Text(
            text = stringResource(R.string.trophy_progress),
            style = MaterialTheme.typography.titleSmall,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.trophy_progress_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = trophyCountText,
                onValueChange = { trophyCountText = it },
                label = { Text(stringResource(R.string.earned)) },
                singleLine = true,
                isError = hasAttemptedSave && (trophyCount == null || trophyCountExceedsMax),
                supportingText = {
                    if (hasAttemptedSave && trophyCount == null) {
                        Text(stringResource(R.string.whole_number_required))
                    } else if (hasAttemptedSave && trophyCountExceedsMax) {
                        Text(stringResource(R.string.trophy_count_exceeds_total))
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "/",
                style = MaterialTheme.typography.titleLarge,
            )
            OutlinedTextField(
                value = trophyMaxText,
                onValueChange = { trophyMaxText = it },
                label = { Text(stringResource(R.string.total)) },
                singleLine = true,
                isError = hasAttemptedSave && trophyMax == null,
                supportingText = {
                    if (hasAttemptedSave && trophyMax == null) {
                        Text(stringResource(R.string.whole_number_required))
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = hoursPlayedText,
            onValueChange = { input ->
                if (input.isEmpty() || input.all { it in '0'..'9' }) {
                    hoursPlayedText = input
                }
            },
            label = { Text(stringResource(R.string.hours_played_label)) },
            singleLine = true,
            isError = hasAttemptedSave && hoursPlayed == null,
            supportingText = {
                if (hasAttemptedSave && hoursPlayed == null) {
                    Text(stringResource(R.string.hours_played_validation))
                } else {
                    Text(stringResource(R.string.whole_hours_hint))
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(
                    value = isCompleted,
                    role = Role.Checkbox,
                    onValueChange = { isCompleted = it },
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(
                checked = isCompleted,
                onCheckedChange = null,
            )
            Text(stringResource(R.string.completed))
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(
                    value = isFavourite,
                    role = Role.Checkbox,
                    onValueChange = { isFavourite = it },
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(
                checked = isFavourite,
                onCheckedChange = null,
            )
            Text(stringResource(R.string.add_to_favourites))
        }
        Spacer(Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Button(
                onClick = {
                    hasAttemptedSave = true
                    if (
                        titleIsValid &&
                        trophyCount != null &&
                        trophyMax != null &&
                        hoursPlayed != null &&
                        trophyCount <= trophyMax
                    ) {
                        onSaveGame(
                            title.trim(),
                            trophyCount,
                            trophyMax,
                            hoursPlayed,
                            isCompleted,
                            isFavourite,
                        )
                    }
                },
                modifier = Modifier.weight(1f),
            ) {
                Text(saveLabel)
            }
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.weight(1f),
            ) {
                Text(stringResource(R.string.cancel))
            }
        }
    }
}