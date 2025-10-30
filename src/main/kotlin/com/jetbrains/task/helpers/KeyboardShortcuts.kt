package com.jetbrains.task.helpers

import androidx.compose.ui.input.key.*
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue

fun handleSaveKeyboardShortcut(event: KeyEvent, onSave: () -> Unit): Boolean {
    return if (event.type == KeyEventType.KeyDown &&
                    event.key == Key.S &&
                    (event.isCtrlPressed || event.isMetaPressed)
    ) {
        onSave()
        true
    } else {
        false
    }
}

fun handleTabKeyShortcut(
        event: KeyEvent,
        currentText: String,
        cursorPos: Int,
        onTextChange: (TextFieldValue) -> Unit
): Boolean {
    return if (event.type == KeyEventType.KeyDown && event.key == Key.Tab && !event.isShiftPressed
    ) {
        val beforeCursor = currentText.substring(0, cursorPos)
        val afterCursor = currentText.substring(cursorPos, currentText.length)
        val newText = beforeCursor + "    " + afterCursor
        val newCursorPos = cursorPos + 4
        val newValue = TextFieldValue(newText, TextRange(newCursorPos, newCursorPos))
        onTextChange(newValue)
        true
    } else {
        false
    }
}
