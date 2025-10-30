package com.jetbrains.task.viewmodel

import androidx.compose.runtime.*
import com.jetbrains.task.execution.ScriptExecutor
import com.jetbrains.task.helpers.*
import com.jetbrains.task.resources.Strings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch

class ExecutionViewModel(
        private val coroutineScope: CoroutineScope,
        private val editorViewModel: EditorViewModel,
        private val onStatusUpdate: (String) -> Unit
) {
    val isRunning = mutableStateOf(false)
    val outputContent = mutableStateOf("")
    val waitingForInput = mutableStateOf(false)

    private var inputChannel: Channel<String>? = null
    private var executionJob: Job? = null

    val isWaitingForInput: Boolean
        get() = waitingForInput.value && isRunning.value && inputChannel != null

    fun executeScript() {
        if (isRunning.value) return

        isRunning.value = true
        onStatusUpdate(Strings.Status.RUNNING)
        outputContent.value = ""
        waitingForInput.value = false
        executionJob?.cancel()

        val channel = Channel<String>(Channel.UNLIMITED)
        inputChannel = channel

        executionJob =
                coroutineScope.launch {
                    try {
                        val result =
                                ScriptExecutor.executeScript(
                                        editorViewModel.scriptContent.value,
                                        onOutput = { line, _ ->
                                            outputContent.value += "$line\n"
                                            if (isWaitingForInputLine(line)) {
                                                waitingForInput.value = true
                                            }
                                        },
                                        inputChannel = channel
                                )
                        onStatusUpdate(result.statusMessage)
                    } catch (e: Exception) {
                        onStatusUpdate(
                                Strings.Status.EXECUTION_ERROR.format(
                                        e.message ?: Strings.Status.EXECUTION_FAILED
                                )
                        )
                        outputContent.value +=
                                "${Strings.Status.EXECUTION_ERROR.format(e.message ?: Strings.Status.UNKNOWN_ERROR)}\n"
                    } finally {
                        isRunning.value = false
                        waitingForInput.value = false
                        try {
                            channel.close()
                        } catch (e: Exception) {
                            // channel closed
                        }
                        inputChannel = null
                    }
                }

        coroutineScope.launch {
            var lastOutputSize = 0
            while (isRunning.value) {
                kotlinx.coroutines.delay(100)
                if (outputContent.value.length > lastOutputSize) {
                    lastOutputSize = outputContent.value.length
                } else if (lastOutputSize > 0 && !waitingForInput.value) {
                    if (shouldDetectWaitingFromOutput(outputContent.value)) {
                        waitingForInput.value = true
                    }
                }
            }
        }
    }

    fun submitInput(input: String) {
        inputChannel?.let { channel ->
            coroutineScope.launch {
                channel.send(input)
                outputContent.value += "$input\n"
                waitingForInput.value = false
            }
        }
    }

    fun cleanup() {
        executionJob?.cancel()
        inputChannel?.close()
    }
}
