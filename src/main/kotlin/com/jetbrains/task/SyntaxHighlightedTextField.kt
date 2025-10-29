package com.jetbrains.task

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.*
import androidx.compose.ui.text.*
import androidx.compose.ui.text.input.TextFieldValue

/** Kotlin keywords for syntax highlighting */
private val KOTLIN_KEYWORDS =
        listOf("fun", "val", "var", "class", "if", "else", "when", "for", "while", "package")

/** Creates an AnnotatedString with syntax highlighting for Kotlin keywords, numbers, and strings */
fun buildHighlightedText(text: String): AnnotatedString {
    return buildAnnotatedString {
        if (text.isEmpty()) {
            append(text)
            return@buildAnnotatedString
        }

        val keywordColor = Color(0xFF0969DA) // Blue for keywords
        val numberColor = Color(0xFF0550AE) // Darker blue for numbers
        val stringColor = Color(0xFF0A3069) // Dark blue for strings

        // Find all matches: keywords, numbers, and strings
        val matches = mutableListOf<Triple<Int, Int, Color>>() // (start, end, color)

        // Keywords
        KOTLIN_KEYWORDS.forEach { keyword ->
            val regex = "\\b$keyword\\b".toRegex()
            regex.findAll(text).forEach { matchResult ->
                matches.add(
                        Triple(matchResult.range.first, matchResult.range.last + 1, keywordColor)
                )
            }
        }

        // Numbers (integers and decimals)
        val numberRegex = "\\b\\d+(\\.\\d+)?\\b".toRegex()
        numberRegex.findAll(text).forEach { matchResult ->
            matches.add(Triple(matchResult.range.first, matchResult.range.last + 1, numberColor))
        }

        // Strings (double quoted, including escaped quotes)
        val stringRegex = """"([^"\\]|\\.)*"""".toRegex(RegexOption.DOT_MATCHES_ALL)
        stringRegex.findAll(text).forEach { matchResult ->
            matches.add(Triple(matchResult.range.first, matchResult.range.last + 1, stringColor))
        }

        // Sort matches by position, but prioritize keywords
        // Keywords should be processed first so they override numbers/strings
        val keywordMatches = matches.filter { it.third == keywordColor }
        val otherMatches = matches.filter { it.third != keywordColor }

        // Sort each group by position
        val sortedKeywords = keywordMatches.sortedBy { it.first }
        val sortedOthers = otherMatches.sortedBy { it.first }

        // Merge overlapping ranges (keywords take priority)
        val mergedMatches = mergeHighlightRanges(sortedKeywords + sortedOthers)

        // Build annotated string with highlighting
        var lastIndex = 0
        mergedMatches.forEach { (start, end, color) ->
            // Append text before the match
            if (start > lastIndex) {
                append(text.substring(lastIndex, start))
            }

            // Append highlighted text
            pushStyle(SpanStyle(color = color))
            append(text.substring(start, end))
            pop()

            lastIndex = end
        }

        // Append remaining text
        if (lastIndex < text.length) {
            append(text.substring(lastIndex))
        }
    }
}

/** Merges overlapping ranges, keeping the first match's color */
private fun mergeHighlightRanges(
        ranges: List<Triple<Int, Int, Color>>
): List<Triple<Int, Int, Color>> {
    if (ranges.isEmpty()) return emptyList()

    val sorted = ranges.sortedBy { it.first }
    val merged = mutableListOf<Triple<Int, Int, Color>>()
    var current = sorted[0]

    for (i in 1 until sorted.size) {
        val next = sorted[i]
        if (next.first < current.second) {
            // Overlapping, don't add next (keep current)
            if (next.second > current.second) {
                // Extend current if next is longer
                current = Triple(current.first, next.second, current.third)
            }
        } else {
            // Not overlapping, add current and move to next
            merged.add(current)
            current = next
        }
    }
    merged.add(current)

    return merged
}

/** A text field with syntax highlighting for Kotlin keywords */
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

    // Only update cursor position when explicitly set from outside (e.g., error location click)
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

    // Only sync text from parent when it's a "real" external change (e.g., file load)
    // Don't sync when user is typing (value will match textFieldValue.text anyway)
    LaunchedEffect(value) {
        // Only update if:
        // 1. The value is truly different from what we have
        // 2. AND it's different from what we last synced (not just a round-trip from user typing)
        // 3. AND cursor position isn't being set externally
        if (value != textFieldValue.text && value != lastExternalValue && cursorPosition == null) {
            // External change (e.g., file loaded) - preserve cursor if possible
            val currentCursor = textFieldValue.selection.start.coerceIn(0, value.length)
            textFieldValue = TextFieldValue(value, TextRange(currentCursor))
            lastExternalValue = value
        }
    }

    val highlightedText =
            remember(textFieldValue.text) { buildHighlightedText(textFieldValue.text) }

    BasicTextField(
            value = textFieldValue.copy(annotatedString = highlightedText),
            onValueChange = { newValue ->
                // Handle Tab key: replace with 4 spaces
                val text = newValue.text
                val selection = newValue.selection
                var modifiedText = text
                var modifiedSelection = selection

                // Check if Tab was inserted (character at cursor position)
                if (text.length > textFieldValue.text.length) {
                    val cursorPos = selection.start
                    // Check if a tab character was inserted
                    if (cursorPos > 0 && cursorPos <= text.length) {
                        val charBeforeCursor = text.getOrNull(cursorPos - 1) ?: ' '
                        // If tab character detected, replace with 4 spaces
                        if (charBeforeCursor == '\t') {
                            val beforeCursor = text.substring(0, cursorPos - 1)
                            val afterCursor = text.substring(cursorPos)
                            modifiedText = beforeCursor + "    " + afterCursor
                            modifiedSelection =
                                    TextRange(
                                            cursorPos + 3,
                                            cursorPos + 3
                                    ) // Move cursor after 4 spaces
                            val modifiedValue = TextFieldValue(modifiedText, modifiedSelection)
                            textFieldValue =
                                    modifiedValue.copy(
                                            annotatedString = buildHighlightedText(modifiedText)
                                    )
                            onValueChange(modifiedText)
                            return@BasicTextField
                        }
                    }
                }

                // User is typing - preserve their cursor/selection
                textFieldValue =
                        newValue.copy(annotatedString = buildHighlightedText(newValue.text))
                onValueChange(newValue.text)
            },
            modifier =
                    modifier.onKeyEvent { event ->
                        // Intercept Tab key and insert 4 spaces
                        if (event.type == KeyEventType.KeyDown &&
                                        event.key == Key.Tab &&
                                        !event.isShiftPressed
                        ) {
                            val currentText = textFieldValue.text
                            val cursorPos = textFieldValue.selection.start
                            val beforeCursor = currentText.substring(0, cursorPos)
                            val afterCursor = currentText.substring(cursorPos, currentText.length)
                            val newText = beforeCursor + "    " + afterCursor
                            val newCursorPos = cursorPos + 4
                            val newValue =
                                    TextFieldValue(newText, TextRange(newCursorPos, newCursorPos))
                            textFieldValue =
                                    newValue.copy(annotatedString = buildHighlightedText(newText))
                            onValueChange(newText)
                            true // Consume the event
                        } else {
                            false
                        }
                    },
            textStyle =
                    MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onSurface
                    ),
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
