package com.jetbrains.task

import java.io.*
import java.nio.charset.StandardCharsets
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.withContext

data class ExecutionResult(val exitCode: Int, val statusMessage: String)

object ScriptExecutor {
    private fun cleanErrorLine(line: String): String {
        // Remove temporary file path but preserve line:column: error: message format
        // Pattern: /path/to/temp/file.kts:line:column: error: message
        // Output: line:column: error: message (keeping line/column for navigation)

        // Match patterns like: /any/path/to/file.kts:line:column: error/warning: message
        val pathPattern = Regex("^.*?\\.kts?:(\\d+):(\\d+):\\s*(error|warning):\\s*(.+)$")
        val match = pathPattern.find(line)

        return if (match != null) {
            val lineNum = match.groupValues[1]
            val colNum = match.groupValues[2]
            val errorType = match.groupValues[3]
            val message = match.groupValues[4]
            "$lineNum:$colNum: $errorType: $message"
        } else {
            // Fallback: try to remove path but keep line:column if present
            val tempNamePattern = Regex("^.*kotlin_script_[^:]+:(.+)$")
            tempNamePattern.replace(line) { it.groupValues[1] }.takeIf { it != line } ?: line
        }
    }

    private fun findKotlinc(): String? {
        // Try to find kotlinc in PATH
        try {
            val process = ProcessBuilder("which", "kotlinc").start()
            val reader = BufferedReader(InputStreamReader(process.inputStream))
            val path = reader.readLine()
            reader.close()
            process.waitFor()
            if (process.exitValue() == 0 && path != null && path.isNotEmpty()) {
                return path.trim()
            }
        } catch (e: Exception) {}

        val commonPaths =
                listOf(
                        "/usr/local/bin/kotlinc",
                        "/opt/homebrew/bin/kotlinc",
                        "${System.getProperty("user.home")}/.sdkman/candidates/kotlin/current/bin/kotlinc",
                        "/usr/bin/kotlinc"
                )

        for (path in commonPaths) {
            val file = File(path)
            if (file.exists() && file.canExecute()) {
                return path
            }
        }

        return null
    }

    suspend fun executeScript(
            scriptContent: String,
            onOutput: (String, Boolean) -> Unit,
            inputChannel: Channel<String>? = null
    ): ExecutionResult =
            withContext(Dispatchers.IO) {
                // Find kotlinc executable
                val kotlincPath = findKotlinc()
                if (kotlincPath == null) {
                    onOutput("kotlinc not found. Install Kotlin via: brew install kotlin", true)
                    return@withContext ExecutionResult(-1, "Error: kotlinc not found")
                }

                // Create temporary script file
                val tempFile = File.createTempFile("kotlin_script_", ".kts")
                tempFile.writeText(scriptContent)

                try {
                    // Build the command: kotlinc -script <file>
                    // Set up for real-time streaming and interactive input
                    val process =
                            ProcessBuilder()
                                    .command(kotlincPath, "-script", tempFile.absolutePath)
                                    .redirectErrorStream(false)
                                    .redirectInput(ProcessBuilder.Redirect.PIPE)
                                    .start()

                    // Character-by-character streaming for live output
                    val stdoutJob =
                            async(Dispatchers.IO) {
                                streamOutput(
                                        process.inputStream,
                                        onOutput = { line -> onOutput(line, false) },
                                        isError = false
                                )
                            }

                    val stderrJob =
                            async(Dispatchers.IO) {
                                streamOutput(
                                        process.errorStream,
                                        onOutput = { line ->
                                            val cleaned = cleanErrorLine(line)
                                            onOutput(cleaned, true)
                                        },
                                        isError = true
                                )
                            }

                    // Handle stdin for interactive input (readLine())
                    val stdinJob =
                            if (inputChannel != null) {
                                async(Dispatchers.IO) {
                                    try {
                                        val writer =
                                                BufferedWriter(
                                                        OutputStreamWriter(
                                                                process.outputStream,
                                                                StandardCharsets.UTF_8
                                                        )
                                                )
                                        while (process.isAlive) {
                                            try {
                                                val input = inputChannel.receive()
                                                writer.write(input)
                                                writer.newLine()
                                                writer.flush()
                                            } catch (
                                                    e:
                                                            kotlinx.coroutines.channels.ClosedReceiveChannelException) {
                                                // Channel closed, exit
                                                break
                                            } catch (e: Exception) {
                                                // Other error, check if process is alive
                                                if (!process.isAlive) break
                                            }
                                        }
                                        writer.close()
                                    } catch (e: Exception) {
                                        // Stream closed or process ended - this is expected
                                    }
                                }
                            } else {
                                async(Dispatchers.IO) { Unit }
                            }

                    // Wait for stdout/stderr to finish (they will close when process exits)
                    awaitAll(stdoutJob, stderrJob)

                    // Close input channel to signal stdinJob to finish
                    inputChannel?.close()

                    // Wait for stdin job to finish (it should exit quickly after channel close)
                    stdinJob.await()

                    val exitCode = process.waitFor()

                    val statusMessage =
                            when (exitCode) {
                                0 -> "Success"
                                else -> "Error (Exit Code: $exitCode)"
                            }

                    ExecutionResult(exitCode, statusMessage)
                } catch (e: Exception) {
                    onOutput("Error: ${e.message ?: "Unknown error"}", true)
                    ExecutionResult(-1, "Error: ${e.message ?: "Execution failed"}")
                } finally {
                    if (tempFile.exists()) {
                        tempFile.delete()
                    }
                }
            }

    private suspend fun streamOutput(
            inputStream: InputStream,
            onOutput: (String) -> Unit,
            isError: Boolean
    ) {
        try {
            // Use unbuffered reader for real-time character-by-character streaming
            val reader = InputStreamReader(inputStream, StandardCharsets.UTF_8)
            val buffer = CharArray(1024)
            var lineBuffer = StringBuilder()

            while (true) {
                val bytesRead =
                        withContext(Dispatchers.IO) {
                            try {
                                reader.read(buffer)
                            } catch (e: IOException) {
                                -1
                            }
                        }

                if (bytesRead == -1) break

                for (i in 0 until bytesRead) {
                    val char = buffer[i].toChar()
                    lineBuffer.append(char)

                    // Output immediately when newline is encountered for live streaming
                    if (char == '\n') {
                        val line = lineBuffer.toString().trimEnd('\r', '\n')
                        if (line.isNotEmpty()) {
                            onOutput(line)
                        }
                        lineBuffer.clear()
                    }
                }

                // For partial lines without newline, output after a short delay or buffer limit
                if (lineBuffer.length > 0 && bytesRead < buffer.size) {
                    // Small delay to allow more characters to accumulate
                    kotlinx.coroutines.delay(50)
                    if (lineBuffer.isNotEmpty()) {
                        val remaining = lineBuffer.toString()
                        if (remaining.isNotEmpty()) {
                            onOutput(remaining)
                        }
                        lineBuffer.clear()
                    }
                }
            }

            // Flush any remaining buffer
            if (lineBuffer.isNotEmpty()) {
                onOutput(lineBuffer.toString())
            }
        } catch (e: Exception) {
            // Stream closed or error
        }
    }
}
