package com.jetbrains.task.helpers

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import com.jetbrains.task.constants.Constants

private const val ERROR_LOCATION_TAG = "ERROR_LOCATION"

fun isErrorOrWarningLine(line: String): Boolean {
    return line.contains("error:", ignoreCase = true) ||
            line.contains("warning:", ignoreCase = true)
}

fun buildAnnotatedOutputString(
        outputContent: String,
        errorColor: androidx.compose.ui.graphics.Color,
        linkColor: androidx.compose.ui.graphics.Color,
        enableClickableLocations: Boolean
): AnnotatedString {
    return buildAnnotatedString {
        outputContent.lines().forEach { line ->
            val isErrorLine = isErrorOrWarningLine(line)
            val matcher = Constants.ERROR_LOCATION_PATTERN.matcher(line)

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

                    if (matchStart > lastIndex) {
                        append(line.substring(lastIndex, matchStart))
                    }

                    if (enableClickableLocations && lineNum > 0) {
                        pushStringAnnotation(
                                tag = ERROR_LOCATION_TAG,
                                annotation = "${lineNum - 1}:${colNum - 1}"
                        )
                        pushStyle(
                                SpanStyle(
                                        color = linkColor,
                                        textDecoration = TextDecoration.Underline,
                                        fontWeight = FontWeight.Medium
                                )
                        )
                        append(matcher.group(0))
                        pop()
                        pop()
                    } else {
                        append(matcher.group(0))
                    }

                    lastIndex = matchEnd
                } while (matcher.find())
            }

            if (lastIndex < line.length) {
                append(line.substring(lastIndex))
            }

            if (errorStylePushed) {
                pop()
            }

            append("\n")
        }
    }
}

fun hasErrorAnnotations(annotatedString: AnnotatedString): Boolean {
    return annotatedString
            .getStringAnnotations(tag = ERROR_LOCATION_TAG, start = 0, end = annotatedString.length)
            .isNotEmpty()
}

fun parseErrorLocationFromAnnotation(annotation: String): Pair<Int, Int>? {
    val parts = annotation.split(":")
    val line = parts.getOrNull(0)?.toIntOrNull() ?: return null
    val column = parts.getOrNull(1)?.toIntOrNull() ?: 0
    return Pair(line, column)
}

fun findErrorLocationAtOffset(annotatedString: AnnotatedString, offset: Int): String? {
    val annotations =
            annotatedString.getStringAnnotations(
                    tag = ERROR_LOCATION_TAG,
                    start = 0,
                    end = annotatedString.length
            )

    return annotations
            .firstOrNull { annotation -> offset in annotation.start..annotation.end }
            ?.item
}
