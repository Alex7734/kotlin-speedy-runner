package com.jetbrains.task.model

/** Represents the result of script execution */
data class ExecutionResult(val exitCode: Int, val statusMessage: String)
