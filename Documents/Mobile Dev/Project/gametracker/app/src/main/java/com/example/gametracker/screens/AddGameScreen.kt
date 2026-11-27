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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun AddGameScreen(
    onSaveGame: (title: String, trophyCount: Int, isCompleted: Boolean, isFavourite: Boolean) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    GameEditorForm(
        screenTitle = "Add a game",
        saveLabel = "Add game",
        onSaveGame = onSaveGame,
        onCancel = onCancel,
        modifier = modifier,
    )
}

@Composable
internal fun GameEditorForm(
    screenTitle: String,
    saveLabel: String,
    onSaveGame: (title: String, trophyCount: Int, isCompleted: Boolean, isFavourite: Boolean) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    initialGame: HomeGame? = null,
) {
    var title by rememberSaveable(initialGame?.id) {
        mutableStateOf(initialGame?.title.orEmpty())
    }
    var trophyText by rememberSaveable(initialGame?.id) {
        mutableStateOf(initialGame?.trophyCount?.toString() ?: "0")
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

    val trophyCount = trophyText.toIntOrNull()?.takeIf { it >= 0 }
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
            label = { Text("Game title") },
            singleLine = true,
            isError = hasAttemptedSave && !titleIsValid,
            supportingText = {
                if (hasAttemptedSave && !titleIsValid) {
                    Text("Enter a game title.")
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = trophyText,
            onValueChange = { trophyText = it },
            label = { Text("Trophy count") },
            singleLine = true,
            isError = hasAttemptedSave && trophyCount == null,
            supportingText = {
                if (hasAttemptedSave && trophyCount == null) {
                    Text("Enter a whole number of zero or more.")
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
            Text("Completed")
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
            Text("Add to favourites")
        }
        Spacer(Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Button(
                onClick = {
                    hasAttemptedSave = true
                    if (titleIsValid && trophyCount != null) {
                        onSaveGame(title.trim(), trophyCount, isCompleted, isFavourite)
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
                Text("Cancel")
            }
        }
    }
}