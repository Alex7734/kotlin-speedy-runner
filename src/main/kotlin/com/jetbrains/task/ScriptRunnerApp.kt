package com.jetbrains.task

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.jetbrains.task.resources.Strings
import com.jetbrains.task.ui.components.*
import com.jetbrains.task.ui.screens.ScriptRunnerScreen
import com.jetbrains.task.viewmodel.EditorViewModel
import com.jetbrains.task.viewmodel.ExecutionViewModel
import com.jetbrains.task.viewmodel.FileManagementViewModel

@Composable
fun ScriptRunnerApp(modifier: Modifier = Modifier) {
    val coroutineScope = rememberCoroutineScope()
    val editorViewModel = remember { EditorViewModel(coroutineScope) }
    val statusText = remember { mutableStateOf(Strings.Status.READY) }

    val fileManagementViewModel = remember {
        FileManagementViewModel(
                editorViewModel = editorViewModel,
                onStatusUpdate = { statusText.value = it }
        )
    }

    val executionViewModel = remember {
        ExecutionViewModel(
                coroutineScope = coroutineScope,
                editorViewModel = editorViewModel,
                onStatusUpdate = { statusText.value = it }
        )
    }
    val isRunning by executionViewModel.isRunning

    LaunchedEffect(editorViewModel.highlightedLine.value) {
        if (editorViewModel.highlightedLine.value != null) {
            kotlinx.coroutines.delay(3000)
            editorViewModel.clearErrorHighlight()
        }
    }

    DisposableEffect(Unit) { onDispose { executionViewModel.cleanup() } }

    Column(modifier = modifier.fillMaxSize()) {
        ControlPanel(
                isRunning = isRunning,
                statusText = statusText.value,
                onRunClick = { executionViewModel.executeScript() }
        )

        ScriptRunnerScreen(
                editorViewModel = editorViewModel,
                fileManagementViewModel = fileManagementViewModel,
                executionViewModel = executionViewModel
        )

        DialogsContainer(fileManagementViewModel = fileManagementViewModel)
    }
}
