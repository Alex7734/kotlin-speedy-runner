package com.jetbrains.task.helpers

import androidx.compose.ui.text.*
import com.jetbrains.task.constants.Constants
import com.jetbrains.task.model.HighlightRange
import com.jetbrains.task.ui.theme.AppTheme

fun buildHighlightedText(text: String): AnnotatedString {
    return buildAnnotatedString {
        if (text.isEmpty()) {
            append(text)
            return@buildAnnotatedString
        }

        val keywordColor = AppTheme.Syntax.Keyword
        val numberColor = AppTheme.Syntax.Number
        val stringColor = AppTheme.Syntax.String
        val matches = mutableListOf<HighlightRange>()

        Constants.KOTLIN_KEYWORDS.forEach { keyword ->
            val regex = "\\b$keyword\\b".toRegex()
            regex.findAll(text).forEach { matchResult ->
                matches.add(
                        HighlightRange(
                                matchResult.range.first,
                                matchResult.range.last + 1,
                                keywordColor
                        )
                )
            }
        }

        Constants.NUMBER_REGEX.findAll(text).forEach { matchResult ->
            matches.add(
                    HighlightRange(matchResult.range.first, matchResult.range.last + 1, numberColor)
            )
        }

        Constants.STRING_REGEX.findAll(text).forEach { matchResult ->
            matches.add(
                    HighlightRange(matchResult.range.first, matchResult.range.last + 1, stringColor)
            )
        }

        val keywordMatches = matches.filter { it.color == keywordColor }
        val otherMatches = matches.filter { it.color != keywordColor }
        val sortedKeywords = keywordMatches.sortedBy { it.start }
        val sortedOthers = otherMatches.sortedBy { it.start }
        val mergedMatches = mergeHighlightRanges(sortedKeywords + sortedOthers)

        var lastIndex = 0
        mergedMatches.forEach { (start, end, color) ->
            if (start > lastIndex) {
                append(text.substring(lastIndex, start))
            }

            pushStyle(SpanStyle(color = color))
            append(text.substring(start, end))
            pop()

            lastIndex = end
        }

        if (lastIndex < text.length) {
            append(text.substring(lastIndex))
        }
    }
}

private fun mergeHighlightRanges(ranges: List<HighlightRange>): List<HighlightRange> {
    if (ranges.isEmpty()) return emptyList()

    val sorted = ranges.sortedBy { it.start }
    val merged = mutableListOf<HighlightRange>()
    var current = sorted[0]

    for (i in 1 until sorted.size) {
        val next = sorted[i]
        if (next.start < current.end) {
            if (next.end > current.end) {
                current = HighlightRange(current.start, next.end, current.color)
            }
        } else {
            merged.add(current)
            current = next
        }
    }
    merged.add(current)

    return merged
}

fun handleTabKey(text: String, cursorPos: Int): Pair<String, Int>? {
    if (cursorPos > 0 && cursorPos <= text.length) {
        val charBeforeCursor = text.getOrNull(cursorPos - 1) ?: ' '
        if (charBeforeCursor == '\t') {
            val beforeCursor = text.substring(0, cursorPos - 1)
            val afterCursor = text.substring(cursorPos)
            val modifiedText = beforeCursor + "    " + afterCursor
            val newCursorPos = cursorPos + 3
            return Pair(modifiedText, newCursorPos)
        }
    }
    return null
}
