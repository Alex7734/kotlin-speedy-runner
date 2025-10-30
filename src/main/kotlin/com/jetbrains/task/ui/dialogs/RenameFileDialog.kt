package com.jetbrains.task.ui.dialogs

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.jetbrains.task.resources.Strings

@Composable
fun RenameFileDialog(currentName: String, onConfirm: (String) -> Unit, onDismiss: () -> Unit) {
    var newName by remember { mutableStateOf(currentName) }

    AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(Strings.Dialogs.Rename.TITLE) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(Strings.Dialogs.Rename.MESSAGE)
                    OutlinedTextField(
                            value = newName,
                            onValueChange = { newName = it },
                            label = { Text(Strings.Dialogs.Rename.LABEL) },
                            placeholder = { Text(Strings.Dialogs.Rename.PLACEHOLDER) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(
                        onClick = {
                            if (newName.isNotBlank()) {
                                onConfirm(newName)
                            }
                        },
                        enabled = newName.isNotBlank() && newName != currentName
                ) { Text(Strings.Dialogs.Rename.CONFIRM) }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) { Text(Strings.Dialogs.Rename.CANCEL) }
            }
    )
}
