package com.jetbrains.task

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.*
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.*
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.regex.Pattern

private val ERROR_LOCATION_PATTERN = Pattern.compile("(\\d+):(\\d+):\\s*(error|warning):")

data class ErrorLocation(val line: Int, val column: Int)

@Composable
fun OutputPane(
        outputContent: String,
        modifier: Modifier = Modifier,
        onErrorLocationClick: ((ErrorLocation) -> Unit)? = null,
        waitingForInput: Boolean = false,
        onInputSubmit: ((String) -> Unit)? = null
) {
    var inputText by remember { mutableStateOf("") }
    val scrollState = rememberScrollState()
    val focusRequester = remember { FocusRequester() }

    // Auto-scroll to bottom when content changes or input is submitted
    LaunchedEffect(outputContent, waitingForInput) {
        kotlinx.coroutines.delay(50)
        scrollState.animateScrollTo(scrollState.maxValue)
        // Request focus when waiting for input
        if (waitingForInput) {
            kotlinx.coroutines.delay(100)
            focusRequester.requestFocus()
        }
    }
    Card(
            modifier = modifier.fillMaxSize(),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Text(
                        text = "Output",
                        modifier = Modifier.padding(8.dp),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }

            // Output Content with Error Highlighting and Clickable Locations
            val errorColor = MaterialTheme.colorScheme.error
            val linkColor = MaterialTheme.colorScheme.primary
            val annotatedOutput =
                    remember(outputContent, errorColor, linkColor, onErrorLocationClick) {
                        buildAnnotatedString {
                            outputContent.lines().forEach { line ->
                                val isErrorLine =
                                        line.contains("error:", ignoreCase = true) ||
                                                line.contains("warning:", ignoreCase = true)
                                val matcher = ERROR_LOCATION_PATTERN.matcher(line)

                                var errorStylePushed = false
                                if (isErrorLine) {
                                    pushStyle(SpanStyle(color = errorColor))
                                    errorStylePushed = true
                                }

                                var lastIndex = 0
                                if (matcher.find()) {
                                    do {
                                        val lineNum = matcher.group(1).toIntOrNull() ?: 0
                                        val colNum = matcher.group(2).toIntOrNull() ?: 1
                                        val matchStart = matcher.start()
                                        val matchEnd = matcher.end()

                                        // Append text before the match
                                        if (matchStart > lastIndex) {
                                            append(line.substring(lastIndex, matchStart))
                                        }

                                        // Add clickable location (the line:column: error/warning:
                                        // part)
                                        if (onErrorLocationClick != null && lineNum > 0) {
                                            pushStringAnnotation(
                                                    tag = "ERROR_LOCATION",
                                                    annotation =
                                                            "${lineNum - 1}:${colNum - 1}" // Convert to 0-based
                                            )
                                            pushStyle(
                                                    SpanStyle(
                                                            color = linkColor,
                                                            textDecoration =
                                                                    TextDecoration.Underline,
                                                            fontWeight =
                                                                    androidx.compose.ui.text.font
                                                                            .FontWeight.Medium
                                                    )
                                            )
                                            append(matcher.group(0))
                                            pop() // Pop link style
                                            pop() // Pop annotation
                                        } else {
                                            append(matcher.group(0))
                                        }

                                        lastIndex = matchEnd
                                    } while (matcher.find())
                                }

                                // Append remaining text
                                if (lastIndex < line.length) {
                                    append(line.substring(lastIndex))
                                }

                                // Pop error style if we applied it
                                if (errorStylePushed) {
                                    pop()
                                }

                                append("\n")
                            }
                        }
                    }

            Column(modifier = Modifier.fillMaxSize().padding(8.dp).verticalScroll(scrollState)) {
                // Check if there are any error annotations
                val hasErrorAnnotations =
                        remember(annotatedOutput) {
                            annotatedOutput
                                    .getStringAnnotations(
                                            tag = "ERROR_LOCATION",
                                            start = 0,
                                            end = annotatedOutput.length
                                    )
                                    .isNotEmpty()
                        }

                if (hasErrorAnnotations && onErrorLocationClick != null) {
                    // Only make clickable if there are error annotations
                    ClickableText(
                            text = annotatedOutput,
                            modifier = Modifier.fillMaxWidth(),
                            style =
                                    MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 12.sp
                                    ),
                            onClick = { offset: Int ->
                                // Check all annotations to see what we have
                                val allAnnotations =
                                        annotatedOutput.getStringAnnotations(
                                                tag = "ERROR_LOCATION",
                                                start = 0,
                                                end = annotatedOutput.length
                                        )

                                // Find annotation that contains this offset
                                val annotation =
                                        allAnnotations.firstOrNull { annotation ->
                                            val annotationStart = annotation.start
                                            val annotationEnd = annotation.end
                                            offset in annotationStart..annotationEnd
                                        }

                                annotation?.let { ann ->
                                    val parts = ann.item.split(":")
                                    // Annotation is already stored as 0-based, so use directly
                                    val line = parts.getOrNull(0)?.toIntOrNull() ?: return@let
                                    val column = parts.getOrNull(1)?.toIntOrNull() ?: 0

                                    onErrorLocationClick(ErrorLocation(line, column))
                                }
                            }
                    )
                } else {
                    // Regular non-clickable text when no errors
                    SelectionContainer {
                        Text(
                                text = annotatedOutput,
                                modifier = Modifier.fillMaxWidth(),
                                style =
                                        MaterialTheme.typography.bodyMedium.copy(
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 12.sp
                                        )
                        )
                    }
                }

                if (waitingForInput && onInputSubmit != null) {
                    Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Start,
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        Text(
                                text = "> ",
                                style =
                                        MaterialTheme.typography.bodyMedium.copy(
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.primary
                                        )
                        )
                        OutlinedTextField(
                                value = inputText,
                                onValueChange = { inputText = it },
                                modifier = Modifier.weight(1f).focusRequester(focusRequester),
                                textStyle =
                                        MaterialTheme.typography.bodyMedium.copy(
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 12.sp
                                        ),
                                singleLine = true,
                                keyboardOptions =
                                        KeyboardOptions(
                                                imeAction =
                                                        androidx.compose.ui.text.input.ImeAction
                                                                .Send
                                        ),
                                keyboardActions =
                                        KeyboardActions(
                                                onSend = {
                                                    if (inputText.isNotEmpty()) {
                                                        onInputSubmit(inputText)
                                                        inputText = ""
                                                    }
                                                },
                                                onDone = {
                                                    if (inputText.isNotEmpty()) {
                                                        onInputSubmit(inputText)
                                                        inputText = ""
                                                    }
                                                }
                                        ),
                                colors =
                                        OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor =
                                                        MaterialTheme.colorScheme.primary.copy(
                                                                alpha = 0.5f
                                                        ),
                                                unfocusedBorderColor =
                                                        MaterialTheme.colorScheme.outline.copy(
                                                                alpha = 0.3f
                                                        )
                                        )
                        )
                    }
                }
            }
        }
    }
}
