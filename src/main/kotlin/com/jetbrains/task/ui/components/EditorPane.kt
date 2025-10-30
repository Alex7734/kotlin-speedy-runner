package com.jetbrains.task.ui.components

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.jetbrains.task.helpers.*
import com.jetbrains.task.resources.Strings

@Composable
fun EditorPaneHeader(
        fileName: String?,
        isUnsaved: Boolean,
        onSaveClick: () -> Unit,
        modifier: Modifier = Modifier
) {
        Surface(
                modifier = modifier.fillMaxWidth().height(56.dp),
                color = MaterialTheme.colorScheme.primaryContainer
        ) {
                Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                        Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                        ) {
                                Text(
                                        text = fileName ?: Strings.Editor.TITLE,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        maxLines = 1,
                                        overflow =
                                                androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                )
                                if (isUnsaved) {
                                        Text(
                                                text = "●",
                                                color = MaterialTheme.colorScheme.error,
                                                style = MaterialTheme.typography.titleMedium
                                        )
                                }
                        }
                        Box(
                                modifier = Modifier.widthIn(min = 80.dp),
                                contentAlignment = androidx.compose.ui.Alignment.Center
                        ) {
                                if (fileName != null || isUnsaved) {
                                        TextButton(onClick = onSaveClick) {
                                                Text(
                                                        Strings.Editor.SAVE,
                                                        color =
                                                                MaterialTheme.colorScheme
                                                                        .onPrimaryContainer
                                                )
                                        }
                                }
                        }
                }
        }
}

@Composable
fun LineNumbersColumn(
        visualLinesPerLogicalLine: List<Int>,
        highlightedLineNum: Int?,
        scrollState: androidx.compose.foundation.ScrollState,
        modifier: Modifier = Modifier
) {
        Column(
                modifier =
                        modifier.width(48.dp).padding(horizontal = 4.dp).verticalScroll(scrollState)
        ) {
                Spacer(modifier = Modifier.height(8.dp))
                visualLinesPerLogicalLine.forEachIndexed { logicalIndex, visualLineCount ->
                        val lineNum = logicalIndex + 1
                        val isHighlighted =
                                highlightedLineNum != null && lineNum == highlightedLineNum + 1

                        repeat(visualLineCount) { visualIndex ->
                                if (visualIndex == 0) {
                                        Text(
                                                text = lineNum.toString(),
                                                style =
                                                        MaterialTheme.typography.bodyLarge.copy(
                                                                fontFamily = FontFamily.Monospace,
                                                                lineHeight =
                                                                        MaterialTheme.typography
                                                                                .bodyLarge
                                                                                .lineHeight,
                                                                color =
                                                                        if (isHighlighted)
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
                                                modifier = Modifier.fillMaxWidth(),
                                                textAlign =
                                                        androidx.compose.ui.text.style.TextAlign
                                                                .Center
                                        )
                                } else {
                                        Text(
                                                text = "·",
                                                style =
                                                        MaterialTheme.typography.bodyLarge.copy(
                                                                fontFamily = FontFamily.Monospace,
                                                                lineHeight =
                                                                        MaterialTheme.typography
                                                                                .bodyLarge
                                                                                .lineHeight,
                                                                color =
                                                                        if (isHighlighted)
                                                                                MaterialTheme
                                                                                        .colorScheme
                                                                                        .error.copy(
                                                                                        alpha = 0.5f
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
                                                modifier = Modifier.fillMaxWidth(),
                                                textAlign =
                                                        androidx.compose.ui.text.style.TextAlign
                                                                .Center
                                        )
                                }
                        }
                }
        }
}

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
        highlightedLine: Int? = null,
        scrollToLine: Int? = null
) {
        val scriptLines = scriptContent.lines()
        val totalLines = if (scriptContent.isEmpty()) 1 else scriptLines.size
        val highlightedLineNum = highlightedLine?.coerceIn(0, totalLines - 1)

        Card(
                modifier = modifier.fillMaxSize(),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
                Column(modifier = Modifier.fillMaxSize()) {
                        EditorPaneHeader(
                                fileName = fileName,
                                isUnsaved = isUnsaved,
                                onSaveClick = onSaveClick
                        )

                        val editorFocusRequester = remember { FocusRequester() }

                        LaunchedEffect(cursorPosition) {
                                if (cursorPosition != null) {
                                        kotlinx.coroutines.delay(100)
                                        editorFocusRequester.requestFocus()
                                }
                        }

                        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                                val density = LocalDensity.current
                                val editorTextStyle =
                                        MaterialTheme.typography.bodyLarge.copy(
                                                fontFamily = FontFamily.Monospace
                                        )
                                val lineHeight = editorTextStyle.lineHeight

                                val availableTextWidth = calculateAvailableTextWidth(maxWidth)
                                val availableTextWidthPx =
                                        with(density) {
                                                availableTextWidth.toPx().toInt().coerceAtLeast(1)
                                        }

                                val visualLinesPerLogicalLine =
                                        calculateVisualLinesPerLogicalLine(
                                                scriptContent,
                                                availableTextWidthPx,
                                                editorTextStyle
                                        )

                                val lineNumbersScrollState = rememberScrollState()
                                val editorScrollState = rememberScrollState()

                                LaunchedEffect(editorScrollState.value) {
                                        lineNumbersScrollState.scrollTo(editorScrollState.value)
                                }

                                LaunchedEffect(scrollToLine) {
                                        scrollToLine?.let { line ->
                                                val scriptLines = scriptContent.lines()
                                                if (line >= 0 && line < scriptLines.size) {
                                                        val scrollPosition =
                                                                calculateScrollPosition(
                                                                        line,
                                                                        lineHeight,
                                                                        density
                                                                )
                                                        editorScrollState.animateScrollTo(
                                                                scrollPosition
                                                        )
                                                        lineNumbersScrollState.animateScrollTo(
                                                                scrollPosition
                                                        )
                                                }
                                        }
                                }

                                Row(modifier = Modifier.fillMaxSize()) {
                                        LineNumbersColumn(
                                                visualLinesPerLogicalLine =
                                                        visualLinesPerLogicalLine,
                                                highlightedLineNum = highlightedLineNum,
                                                scrollState = lineNumbersScrollState
                                        )

                                        Box(
                                                modifier =
                                                        Modifier.weight(1f)
                                                                .fillMaxHeight()
                                                                .verticalScroll(editorScrollState)
                                        ) {
                                                SyntaxHighlightedTextField(
                                                        value = scriptContent,
                                                        onValueChange = onScriptChange,
                                                        modifier =
                                                                Modifier.fillMaxWidth()
                                                                        .padding(8.dp)
                                                                        .focusRequester(
                                                                                editorFocusRequester
                                                                        )
                                                                        .focusable(),
                                                        placeholder = Strings.Editor.PLACEHOLDER,
                                                        cursorPosition = cursorPosition
                                                )
                                        }
                                }
                        }
                }
        }
}
