package com.jetbrains.task

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorPane(
        scriptContent: String,
        onScriptChange: (String) -> Unit,
        modifier: Modifier = Modifier,
        cursorPosition: Int? = null,
        fileName: String? = null,
        isUnsaved: Boolean = false,
        onSaveClick: () -> Unit = {},
        highlightedLine: Int? = null
) {
        val lines = scriptContent.lines()
        val totalLines = if (lines.isEmpty()) 1 else lines.size
        val highlightedLineNum = highlightedLine?.coerceIn(0, totalLines - 1)
        Card(
                modifier = modifier.fillMaxSize(),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
                Column(modifier = Modifier.fillMaxSize()) {
                        Surface(
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                                Row(
                                        modifier =
                                                Modifier.fillMaxSize().padding(horizontal = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment =
                                                androidx.compose.ui.Alignment.CenterVertically
                                ) {
                                        Row(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment =
                                                        androidx.compose.ui.Alignment
                                                                .CenterVertically,
                                                modifier = Modifier.weight(1f)
                                        ) {
                                                Text(
                                                        text = fileName ?: "Editor",
                                                        style =
                                                                MaterialTheme.typography
                                                                        .titleMedium,
                                                        color =
                                                                MaterialTheme.colorScheme
                                                                        .onPrimaryContainer,
                                                        maxLines = 1,
                                                        overflow =
                                                                androidx.compose.ui.text.style
                                                                        .TextOverflow.Ellipsis
                                                )
                                                if (isUnsaved) {
                                                        Text(
                                                                text = "●",
                                                                color =
                                                                        MaterialTheme.colorScheme
                                                                                .error,
                                                                style =
                                                                        MaterialTheme.typography
                                                                                .titleMedium
                                                        )
                                                }
                                        }
                                        // Always reserve space for save button, show/hide based on
                                        // condition
                                        Box(
                                                modifier = Modifier.widthIn(min = 80.dp),
                                                contentAlignment =
                                                        androidx.compose.ui.Alignment.Center
                                        ) {
                                                if (fileName != null || isUnsaved) {
                                                        TextButton(onClick = onSaveClick) {
                                                                Text(
                                                                        "💾 Save",
                                                                        color =
                                                                                MaterialTheme
                                                                                        .colorScheme
                                                                                        .onPrimaryContainer
                                                                )
                                                        }
                                                }
                                        }
                                }
                        }

                        // Editor with Syntax Highlighting and Line Numbers
                        val editorFocusRequester = remember { FocusRequester() }

                        // Focus editor when cursor position changes (error clicked)
                        LaunchedEffect(cursorPosition) {
                                if (cursorPosition != null) {
                                        kotlinx.coroutines.delay(100)
                                        editorFocusRequester.requestFocus()
                                }
                        }

                        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                                val density = LocalDensity.current
                                val textMeasurer = rememberTextMeasurer()
                                val editorTextStyle =
                                        MaterialTheme.typography.bodyLarge.copy(
                                                fontFamily = FontFamily.Monospace
                                        )
                                // Available width for text (editor width minus padding)
                                val availableTextWidthPx =
                                        with(density) {
                                                (maxWidth - 48.dp - 16.dp)
                                                        .toPx()
                                                        .toInt()
                                                        .coerceAtLeast(1)
                                        }

                                // Calculate visual lines for each logical line
                                val visualLinesPerLogicalLine =
                                        remember(lines, availableTextWidthPx, editorTextStyle) {
                                                lines.map { line ->
                                                        if (line.isEmpty()) {
                                                                1
                                                        } else {
                                                                val textLayoutResult =
                                                                        textMeasurer.measure(
                                                                                text = line,
                                                                                style =
                                                                                        editorTextStyle,
                                                                                constraints =
                                                                                        Constraints(
                                                                                                maxWidth =
                                                                                                        availableTextWidthPx,
                                                                                                maxHeight =
                                                                                                        Int.MAX_VALUE
                                                                                        )
                                                                        )
                                                                textLayoutResult.lineCount
                                                                        .coerceAtLeast(1)
                                                        }
                                                }
                                        }

                                Row(modifier = Modifier.fillMaxSize()) {
                                        // Line numbers column (like VSCode)
                                        Column(
                                                modifier =
                                                        Modifier.width(48.dp)
                                                                .padding(
                                                                        horizontal = 4.dp,
                                                                        vertical = 8.dp
                                                                )
                                        ) {
                                                visualLinesPerLogicalLine.forEachIndexed {
                                                        logicalIndex,
                                                        visualLineCount ->
                                                        val lineNum = logicalIndex + 1
                                                        val isHighlighted =
                                                                highlightedLineNum != null &&
                                                                        lineNum ==
                                                                                highlightedLineNum +
                                                                                        1

                                                        // Show line number for first visual line
                                                        repeat(visualLineCount) { visualIndex ->
                                                                if (visualIndex == 0) {
                                                                        // First visual line - show
                                                                        // line number
                                                                        Text(
                                                                                text =
                                                                                        lineNum.toString(),
                                                                                style =
                                                                                        MaterialTheme
                                                                                                .typography
                                                                                                .bodyLarge
                                                                                                .copy(
                                                                                                        fontFamily =
                                                                                                                FontFamily
                                                                                                                        .Monospace,
                                                                                                        lineHeight =
                                                                                                                MaterialTheme
                                                                                                                        .typography
                                                                                                                        .bodyLarge
                                                                                                                        .lineHeight,
                                                                                                        color =
                                                                                                                if (isHighlighted
                                                                                                                )
                                                                                                                        MaterialTheme
                                                                                                                                .colorScheme
                                                                                                                                .error
                                                                                                                else
                                                                                                                        MaterialTheme
                                                                                                                                .colorScheme
                                                                                                                                .onSurface
                                                                                                                                .copy(
                                                                                                                                        alpha =
                                                                                                                                                0.6f
                                                                                                                                )
                                                                                                ),
                                                                                modifier =
                                                                                        Modifier.fillMaxWidth(),
                                                                                textAlign =
                                                                                        androidx.compose
                                                                                                .ui
                                                                                                .text
                                                                                                .style
                                                                                                .TextAlign
                                                                                                .Center
                                                                        )
                                                                } else {
                                                                        // Wrapped visual lines -
                                                                        // show continuation marker
                                                                        Text(
                                                                                text = "·",
                                                                                style =
                                                                                        MaterialTheme
                                                                                                .typography
                                                                                                .bodyLarge
                                                                                                .copy(
                                                                                                        fontFamily =
                                                                                                                FontFamily
                                                                                                                        .Monospace,
                                                                                                        lineHeight =
                                                                                                                MaterialTheme
                                                                                                                        .typography
                                                                                                                        .bodyLarge
                                                                                                                        .lineHeight,
                                                                                                        color =
                                                                                                                if (isHighlighted
                                                                                                                )
                                                                                                                        MaterialTheme
                                                                                                                                .colorScheme
                                                                                                                                .error
                                                                                                                                .copy(
                                                                                                                                        alpha =
                                                                                                                                                0.5f
                                                                                                                                )
                                                                                                                else
                                                                                                                        MaterialTheme
                                                                                                                                .colorScheme
                                                                                                                                .onSurface
                                                                                                                                .copy(
                                                                                                                                        alpha =
                                                                                                                                                0.3f
                                                                                                                                )
                                                                                                ),
                                                                                modifier =
                                                                                        Modifier.fillMaxWidth(),
                                                                                textAlign =
                                                                                        androidx.compose
                                                                                                .ui
                                                                                                .text
                                                                                                .style
                                                                                                .TextAlign
                                                                                                .Center
                                                                        )
                                                                }
                                                        }
                                                }
                                        }

                                        // Editor text field
                                        SyntaxHighlightedTextField(
                                                value = scriptContent,
                                                onValueChange = onScriptChange,
                                                modifier =
                                                        Modifier.weight(1f)
                                                                .padding(8.dp)
                                                                .focusRequester(
                                                                        editorFocusRequester
                                                                )
                                                                .focusable(),
                                                placeholder = "Enter your Kotlin script here...",
                                                cursorPosition = cursorPosition
                                        )
                                }
                        }
                }
        }
}
