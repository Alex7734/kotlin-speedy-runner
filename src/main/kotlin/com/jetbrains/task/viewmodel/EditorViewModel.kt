package com.jetbrains.task.viewmodel

import androidx.compose.runtime.*
import com.jetbrains.task.model.ErrorLocation
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class EditorViewModel(private val coroutineScope: CoroutineScope) {
    val scriptContent = mutableStateOf("")
    val savedContent = mutableStateOf("")
    val cursorPosition = mutableStateOf<Int?>(null)
    val highlightedLine = mutableStateOf<Int?>(null)
    val currentFile = mutableStateOf<File?>(null)

    val isUnsaved: Boolean
        get() = scriptContent.value != savedContent.value

    fun updateScriptContent(content: String) {
        scriptContent.value = content
    }

    fun calculateCursorPosition(line: Int, column: Int): Int {
        val lines = scriptContent.value.lines()
        if (line < 0 || line >= lines.size) return 0

        var position = 0
        for (i in 0 until line) {
            position += lines[i].length + 1
        }
        position += column.coerceIn(0, lines[line].length)
        return position
    }

    fun onErrorLocationClick(location: ErrorLocation) {
        val newCursorPos = calculateCursorPosition(location.line, location.column)
        cursorPosition.value = null
        highlightedLine.value = null
        coroutineScope.launch {
            delay(10)
            cursorPosition.value = newCursorPos
            highlightedLine.value = location.line
        }
    }

    fun loadFileContent(content: String, file: File) {
        scriptContent.value = content
        savedContent.value = content
        currentFile.value = file
    }

    fun saveFileContent(content: String, file: File) {
        scriptContent.value = content
        savedContent.value = content
        currentFile.value = file
    }

    fun clearEditor() {
        scriptContent.value = ""
        savedContent.value = ""
        currentFile.value = null
    }

    fun clearErrorHighlight() {
        highlightedLine.value = null
        cursorPosition.value = null
    }
}
