package com.jetbrains.task

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState

fun main() = application {
    val windowState = rememberWindowState(width = 1280.dp, height = 800.dp)

    Window(
            onCloseRequest = ::exitApplication,
            title = "Kotlin Speedy Runner",
            state = windowState
    ) { ScriptRunnerApp() }
}
