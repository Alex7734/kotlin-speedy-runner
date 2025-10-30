package com.jetbrains.task.ui.components

import androidx.compose.runtime.*
import com.jetbrains.task.ui.dialogs.*
import com.jetbrains.task.viewmodel.FileManagementViewModel

@Composable
fun DialogsContainer(fileManagementViewModel: FileManagementViewModel) {
    val showSaveDialog by fileManagementViewModel.showSaveDialog
    val showRenameDialog by fileManagementViewModel.showRenameDialog
    val showDeleteDialog by fileManagementViewModel.showDeleteDialog

    if (showSaveDialog) {
        SaveFileDialog(
                onConfirm = { fileName -> fileManagementViewModel.saveFileWithName(fileName) },
                onDismiss = { fileManagementViewModel.dismissSaveDialog() }
        )
    }

    showRenameDialog?.let { file ->
        RenameFileDialog(
                currentName = file.nameWithoutExtension,
                onConfirm = { newName -> fileManagementViewModel.renameFile(file, newName) },
                onDismiss = { fileManagementViewModel.dismissRenameDialog() }
        )
    }

    showDeleteDialog?.let { file ->
        DeleteFileDialog(
                fileName = file.name,
                onConfirm = { fileManagementViewModel.deleteFile(file) },
                onDismiss = { fileManagementViewModel.dismissDeleteDialog() }
        )
    }
}
