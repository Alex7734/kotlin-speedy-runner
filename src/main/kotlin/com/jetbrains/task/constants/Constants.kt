package com.jetbrains.task.constants

import java.util.regex.Pattern

object Constants {
        /** Kotlin keywords for syntax highlighting */
        val KOTLIN_KEYWORDS =
                listOf(
                        "fun",
                        "val",
                        "var",
                        "class",
                        "if",
                        "else",
                        "when",
                        "for",
                        "foreach",
                        "while",
                        "package",
                        "import",
                        "return",
                        "object",
                        "interface",
                        "abstract",
                        "data",
                        "enum",
                        "sealed",
                        "typealias",
                        "const",
                        "inline",
                        "noinline",
                        "crossinline",
                        "suspend",
                        "override",
                        "open",
                        "final",
                        "private",
                        "protected",
                        "public",
                        "internal",
                        "companion",
                        "init",
                        "constructor",
                        "this",
                        "super",
                        "null",
                        "true",
                        "false",
                        "is",
                        "as",
                        "throw",
                        "try",
                        "catch",
                        "finally",
                        "break",
                        "continue"
                )

        /** Regex pattern for matching error locations in compiler output */
        val ERROR_LOCATION_PATTERN: Pattern = Pattern.compile("(\\d+):(\\d+):\\s*(error|warning):")

        /** Regex pattern for matching numbers (integers and decimals) */
        val NUMBER_REGEX = "\\b\\d+(\\.\\d+)?\\b".toRegex()

        /** Regex pattern for matching strings (double quoted, including escaped quotes) */
        val STRING_REGEX = """"([^"\\]|\\.)*"""".toRegex(RegexOption.DOT_MATCHES_ALL)
}
