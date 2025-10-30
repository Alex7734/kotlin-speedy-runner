package com.jetbrains.task.helpers

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp

@Composable
fun calculateVisualLinesPerLogicalLine(
        scriptContent: String,
        availableTextWidthPx: Int,
        editorTextStyle: TextStyle
): List<Int> {
    val textMeasurer = rememberTextMeasurer()

    return remember(scriptContent, availableTextWidthPx, editorTextStyle) {
        scriptContent.lines().map { line ->
            if (line.isEmpty()) {
                1
            } else {
                val textLayoutResult =
                        textMeasurer.measure(
                                text = line,
                                style = editorTextStyle,
                                constraints =
                                        Constraints(
                                                maxWidth = availableTextWidthPx,
                                                maxHeight = Int.MAX_VALUE
                                        )
                        )
                textLayoutResult.lineCount.coerceAtLeast(1)
            }
        }
    }
}

fun calculateScrollPosition(
    line: Int,
    lineHeight: androidx.compose.ui.unit.TextUnit,
    density: Density
): Int {
    return with(density) { (line * lineHeight.toPx() * 1.2f).toInt() }
}

fun calculateAvailableTextWidth(
        maxWidth: androidx.compose.ui.unit.Dp
): androidx.compose.ui.unit.Dp {
    return (maxWidth - 48.dp - 16.dp).coerceAtLeast(1.dp)
}
