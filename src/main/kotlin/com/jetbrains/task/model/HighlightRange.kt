package com.jetbrains.task.model

import androidx.compose.ui.graphics.Color

/**
 * Represents a text range with highlighting color for syntax highlighting.
 *
 * @param start The start index (inclusive) of the text range
 * @param end The end index (exclusive) of the text range
 * @param color The color to apply to this text range
 */
data class HighlightRange(val start: Int, val end: Int, val color: Color)
