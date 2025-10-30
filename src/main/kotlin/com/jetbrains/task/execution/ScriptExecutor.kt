package com.jetbrains.task.execution

import com.jetbrains.task.helpers.*
import com.jetbrains.task.model.ExecutionResult
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.withContext

object ScriptExecutor {
    val KOTLINC_PATH = "kotlinc"
    val TEMP_FILE_PREFIX = "kotlin_script_"
    val KOTLIN_SCRIPT_EXTENSION = ".kts"

    suspend fun executeScript(
            scriptContent: String,
            onOutput: (String, Boolean) -> Unit,
            inputChannel: Channel<String>? = null
    ): ExecutionResult =
            withContext(Dispatchers.IO) {
                val tempFile = File.createTempFile(TEMP_FILE_PREFIX, KOTLIN_SCRIPT_EXTENSION)
                tempFile.writeText(scriptContent)

                try {
                    val process = createKotlinScriptProcess(KOTLINC_PATH, tempFile.absolutePath)

                    val stdoutJob =
                            async(Dispatchers.IO) {
                                streamOutput(
                                        process.inputStream,
                                        onOutput = { line -> onOutput(line, false) },
                                )
                            }

                    val stderrJob =
                            async(Dispatchers.IO) {
                                streamOutput(
                                        process.errorStream,
                                        onOutput = { line ->
                                            val cleaned = cleanErrorLine(line)
                                            onOutput(cleaned, true)
                                        }
                                )
                            }

                    val stdinJob =
                            if (inputChannel != null) {
                                async(Dispatchers.IO) { handleStdin(process, inputChannel) }
                            } else {
                                async(Dispatchers.IO) { Unit }
                            }

                    awaitAll(stdoutJob, stderrJob)
                    inputChannel?.close()
                    stdinJob.await()

                    val exitCode = process.waitFor()
                    val statusMessage = createStatusMessage(exitCode)

                    ExecutionResult(exitCode, statusMessage)
                } catch (e: Exception) {
                    createErrorResult(e.message, onOutput)
                } finally {
                    if (tempFile.exists()) {
                        tempFile.delete()
                    }
                }
            }
}
