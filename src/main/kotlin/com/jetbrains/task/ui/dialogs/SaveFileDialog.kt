package com.jetbrains.task.ui.dialogs

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.jetbrains.task.resources.Strings

@Composable
fun SaveFileDialog(onConfirm: (String) -> Unit, onDismiss: () -> Unit) {
    var fileName by remember { mutableStateOf("") }

    AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(Strings.Dialogs.Save.TITLE) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(Strings.Dialogs.Save.MESSAGE)
                    OutlinedTextField(
                            value = fileName,
                            onValueChange = { fileName = it },
                            label = { Text(Strings.Dialogs.Save.LABEL) },
                            placeholder = { Text(Strings.Dialogs.Save.PLACEHOLDER) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                    )
                    Text(
                            text =
                                    Strings.Dialogs.Save.PREVIEW_FORMAT.format(
                                            fileName.takeIf { it.isNotBlank() }?.let { "$it.kts" }
                                                    ?: Strings.Dialogs.Save.DEFAULT_NAME
                                    ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(
                        onClick = {
                            if (fileName.isNotBlank()) {
                                onConfirm(fileName)
                            }
                        },
                        enabled = fileName.isNotBlank()
                ) { Text(Strings.Dialogs.Save.CONFIRM) }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) { Text(Strings.Dialogs.Save.CANCEL) }
            }
    )
}
