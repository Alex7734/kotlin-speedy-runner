package com.jetbrains.task.ui.components

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.*
import androidx.compose.ui.text.*
import androidx.compose.ui.text.input.TextFieldValue
import com.jetbrains.task.helpers.*

@Composable
fun SyntaxHighlightedTextField(
        value: String,
        onValueChange: (String) -> Unit,
        modifier: Modifier = Modifier,
        placeholder: String = "",
        cursorPosition: Int? = null
) {
    var textFieldValue by remember {
        mutableStateOf(TextFieldValue(value, TextRange(value.length)))
    }
    var lastExternalValue by remember { mutableStateOf(value) }
    var lastCursorPosition by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(value) {
        if (value == textFieldValue.text) {
            lastExternalValue = value
            return@LaunchedEffect
        }

        if (value != lastExternalValue && cursorPosition == null) {
            val currentCursor = textFieldValue.selection.start.coerceIn(0, value.length)
            textFieldValue = TextFieldValue(value, TextRange(currentCursor))
            lastExternalValue = value
        }
    }

    LaunchedEffect(cursorPosition) {
        if (cursorPosition != null && cursorPosition != lastCursorPosition) {
            val newCursorPos = cursorPosition.coerceIn(0, value.length)
            textFieldValue = TextFieldValue(value, TextRange(newCursorPos))
            lastCursorPosition = cursorPosition
            lastExternalValue = value
        } else if (cursorPosition == null) {
            lastCursorPosition = null
        }
    }

    val highlightedText =
            remember(textFieldValue.text) { buildHighlightedText(textFieldValue.text) }

    BasicTextField(
            value = textFieldValue.copy(annotatedString = highlightedText),
            onValueChange = { newValue ->
                val text = newValue.text
                val selection = newValue.selection

                if (text.length > textFieldValue.text.length) {
                    val cursorPos = selection.start
                    handleTabKey(text, cursorPos)?.let { (modifiedText, newCursorPos) ->
                        val modifiedSelection = TextRange(newCursorPos, newCursorPos)
                        val modifiedValue = TextFieldValue(modifiedText, modifiedSelection)
                        textFieldValue =
                                modifiedValue.copy(
                                        annotatedString = buildHighlightedText(modifiedText)
                                )
                        onValueChange(modifiedText)
                        lastExternalValue = modifiedText
                        return@BasicTextField
                    }
                }

                textFieldValue =
                        newValue.copy(annotatedString = buildHighlightedText(newValue.text))
                onValueChange(newValue.text)
                lastExternalValue = newValue.text
            },
            modifier =
                    modifier.onKeyEvent { event ->
                        handleTabKeyShortcut(
                                event = event,
                                currentText = textFieldValue.text,
                                cursorPos = textFieldValue.selection.start,
                                onTextChange = { newValue ->
                                    textFieldValue =
                                            newValue.copy(
                                                    annotatedString =
                                                            buildHighlightedText(newValue.text)
                                            )
                                    onValueChange(newValue.text)
                                }
                        )
                    },
            textStyle =
                    MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onSurface
                    ),
            singleLine = false,
            decorationBox = { innerTextField ->
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    if (textFieldValue.text.isEmpty()) {
                        androidx.compose.material3.Text(
                                text = placeholder,
                                style =
                                        MaterialTheme.typography.bodyLarge.copy(
                                                fontFamily =
                                                        androidx.compose.ui.text.font.FontFamily
                                                                .Monospace,
                                                color =
                                                        MaterialTheme.colorScheme.onSurface.copy(
                                                                alpha = 0.5f
                                                        )
                                        )
                        )
                    }
                    innerTextField()
                }
            }
    )
}
