package com.jetbrains.task.helpers

import java.io.File

fun isKotlinScriptFile(file: File): Boolean {
    return file.isFile &&
            (file.name.endsWith(".kt", ignoreCase = true) ||
                    file.name.endsWith(".kts", ignoreCase = true))
}
