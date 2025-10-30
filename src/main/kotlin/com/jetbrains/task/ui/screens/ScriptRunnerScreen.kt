package com.jetbrains.task.ui.screens

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.*
import androidx.compose.ui.unit.dp
import com.jetbrains.task.helpers.handleSaveKeyboardShortcut
import com.jetbrains.task.ui.components.*
import com.jetbrains.task.viewmodel.EditorViewModel
import com.jetbrains.task.viewmodel.ExecutionViewModel
import com.jetbrains.task.viewmodel.FileManagementViewModel

@Composable
fun ScriptRunnerScreen(
        editorViewModel: EditorViewModel,
        fileManagementViewModel: FileManagementViewModel,
        executionViewModel: ExecutionViewModel,
        modifier: Modifier = Modifier
) {
    val scriptContent by editorViewModel.scriptContent
    val outputContent by executionViewModel.outputContent
    val cursorPosition by editorViewModel.cursorPosition
    val highlightedLine by editorViewModel.highlightedLine
    val currentFile by editorViewModel.currentFile
    val isUnsaved = editorViewModel.isUnsaved
    val selectedFileInBrowser by fileManagementViewModel.selectedFileInBrowser
    val fileListRefreshKey by fileManagementViewModel.fileListRefreshKey

    Column(
            modifier =
                    modifier.fillMaxSize().padding(16.dp).focusable().onKeyEvent { event ->
                        handleSaveKeyboardShortcut(event) {
                            fileManagementViewModel.handleSaveClick()
                        }
                    },
            verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
                modifier = Modifier.fillMaxSize().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FileBrowser(
                    scriptsDirectory = fileManagementViewModel.scriptsDirectory,
                    selectedFile = selectedFileInBrowser,
                    fileListRefreshKey = fileListRefreshKey,
                    onFileSelected = { file -> fileManagementViewModel.loadFile(file) },
                    onFileRename = { file -> fileManagementViewModel.showRenameDialog(file) },
                    onFileDelete = { file -> fileManagementViewModel.showDeleteDialog(file) },
                    onNewFile = { fileManagementViewModel.showNewFileDialog() },
                    modifier = Modifier.width(200.dp)
            )

            EditorPane(
                    scriptContent = scriptContent,
                    onScriptChange = { editorViewModel.updateScriptContent(it) },
                    modifier = Modifier.weight(2f),
                    cursorPosition = cursorPosition,
                    fileName = currentFile?.name,
                    isUnsaved = isUnsaved,
                    onSaveClick = { fileManagementViewModel.handleSaveClick() },
                    highlightedLine = highlightedLine,
                    scrollToLine = highlightedLine
            )

            OutputPane(
                    outputContent = outputContent,
                    modifier = Modifier.weight(1.2f),
                    onErrorLocationClick = { location ->
                        editorViewModel.onErrorLocationClick(location)
                    },
                    waitingForInput = executionViewModel.isWaitingForInput,
                    onInputSubmit = { input -> executionViewModel.submitInput(input) }
            )
        }
    }
}
