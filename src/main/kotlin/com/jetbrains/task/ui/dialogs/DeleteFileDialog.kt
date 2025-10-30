package com.jetbrains.task.ui.dialogs

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import com.jetbrains.task.resources.Strings

@Composable
fun DeleteFileDialog(fileName: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(Strings.Dialogs.Delete.TITLE) },
            text = { Text(Strings.Dialogs.Delete.MESSAGE.format(fileName)) },
            confirmButton = {
                TextButton(
                        onClick = onConfirm,
                        colors =
                                ButtonDefaults.textButtonColors(
                                        contentColor = MaterialTheme.colorScheme.error
                                )
                ) { Text(Strings.Dialogs.Delete.CONFIRM) }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) { Text(Strings.Dialogs.Delete.CANCEL) }
            }
    )
}
