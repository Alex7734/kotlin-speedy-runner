package com.jetbrains.task.helpers

import com.jetbrains.task.model.ExecutionResult
import com.jetbrains.task.resources.Strings
import java.io.*
import java.nio.charset.StandardCharsets
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.withContext

val regexPathPattern = Regex("^.*?\\.kts?:(\\d+):(\\d+):\\s*(error|warning):\\s*(.+)$")
val regexTempNamePattern = Regex("^.*kotlin_script_[^:]+:(.+)$")

fun cleanErrorLine(line: String): String {
    val match = regexPathPattern.find(line)

    return if (match != null) {
        val lineNum = match.groupValues[1]
        val colNum = match.groupValues[2]
        val errorType = match.groupValues[3]
        val message = match.groupValues[4]
        "$lineNum:$colNum: $errorType: $message"
    } else {
        regexTempNamePattern.replace(line) { it.groupValues[1] }.takeIf { it != line } ?: line
    }
}

suspend fun streamOutput(inputStream: InputStream, onOutput: (String) -> Unit) {
    try {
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

                if (char == '\n') {
                    val line = lineBuffer.toString().trimEnd('\r', '\n')
                    if (line.isNotEmpty()) {
                        onOutput(line)
                    }
                    lineBuffer.clear()
                }
            }

            if (lineBuffer.length > 0 && bytesRead < buffer.size) {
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

        if (lineBuffer.isNotEmpty()) {
            onOutput(lineBuffer.toString())
        }
    } catch (e: Exception) {
        println(e.message)
    }
}

suspend fun handleStdin(process: Process, inputChannel: Channel<String>) {
    try {
        val writer =
                BufferedWriter(OutputStreamWriter(process.outputStream, StandardCharsets.UTF_8))
        while (process.isAlive) {
            try {
                val input = inputChannel.receive()
                writer.write(input)
                writer.newLine()
                writer.flush()
            } catch (e: kotlinx.coroutines.channels.ClosedReceiveChannelException) {
                break
            } catch (e: Exception) {
                if (!process.isAlive) break
            }
        }
        writer.close()
    } catch (e: Exception) {
        // stream closed or process ended
    }
}

fun createKotlinScriptProcess(kotlincPath: String, scriptPath: String): Process {
    return ProcessBuilder()
            .command(kotlincPath, "-script", scriptPath)
            .redirectErrorStream(false)
            .redirectInput(ProcessBuilder.Redirect.PIPE)
            .start()
}

fun createStatusMessage(exitCode: Int): String {
    return when (exitCode) {
        0 -> Strings.Status.SUCCESS
        else -> Strings.Status.ERROR_FORMAT.format(exitCode)
    }
}

fun createErrorResult(errorMessage: String?, onOutput: (String, Boolean) -> Unit): ExecutionResult {
    val errorMsg = errorMessage ?: Strings.Status.UNKNOWN_ERROR
    onOutput("${Strings.Status.ERROR}: $errorMsg", true)
    return ExecutionResult(-1, Strings.Status.EXECUTION_ERROR.format(errorMsg))
}

fun isWaitingForInputLine(line: String): Boolean {
    return line.contains("Enter", ignoreCase = true) ||
            line.contains("Input", ignoreCase = true) ||
            line.endsWith(":") ||
            line.endsWith(": ")
}

fun shouldDetectWaitingFromOutput(outputContent: String): Boolean {
    val lastLine = outputContent.lines().lastOrNull() ?: ""
    return lastLine.isNotEmpty() && !lastLine.contains("error", ignoreCase = true)
}
