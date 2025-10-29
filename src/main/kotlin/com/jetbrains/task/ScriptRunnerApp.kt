package com.jetbrains.task

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.*
import androidx.compose.ui.unit.dp
import java.io.File
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScriptRunnerApp() {
    var scriptContent by remember { mutableStateOf("") }
    var savedContent by remember { mutableStateOf("") }
    var outputContent by remember { mutableStateOf("") }
    var statusText by remember { mutableStateOf("Ready") }
    var isRunning by remember { mutableStateOf(false) }
    var cursorPosition by remember { mutableStateOf<Int?>(null) }
    var highlightedLine by remember { mutableStateOf<Int?>(null) }
    var currentFile by remember { mutableStateOf<File?>(null) }

    LaunchedEffect(highlightedLine) {
        if (highlightedLine != null) {
            kotlinx.coroutines.delay(3000)
            highlightedLine = null
        }
    }
    val scriptsDirectory = remember {
        val projectDir = File(System.getProperty("user.dir"))
        File(projectDir, "scripts").also { it.mkdirs() }
    }
    var selectedFileInBrowser by remember { mutableStateOf<File?>(null) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf<File?>(null) }
    var showDeleteDialog by remember { mutableStateOf<File?>(null) }
    var fileListRefreshKey by remember { mutableStateOf(0) }
    var waitingForInput by remember { mutableStateOf(false) }
    var inputChannel by remember { mutableStateOf<Channel<String>?>(null) }
    val coroutineScope = rememberCoroutineScope()

    val isUnsaved = remember(scriptContent, savedContent) { scriptContent != savedContent }

    fun calculateCursorPosition(line: Int, column: Int): Int {
        val lines = scriptContent.lines()
        if (line < 0 || line >= lines.size) return 0

        var position = 0
        for (i in 0 until line) {
            position += lines[i].length + 1
        }
        position += column.coerceIn(0, lines[line].length)
        return position
    }

    fun loadFile(file: File) {
        if (!file.canonicalPath.startsWith(scriptsDirectory.canonicalPath)) {
            return
        }

        if (file.isFile && (file.name.endsWith(".kt") || file.name.endsWith(".kts"))) {
            try {
                val content = file.readText()
                scriptContent = content
                savedContent = content
                currentFile = file
                selectedFileInBrowser = file
            } catch (e: Exception) {
                statusText = "Error: ${e.message}"
            }
        }
    }

    fun saveFileWithName(fileName: String) {
        try {
            // Always add .kts extension if not present
            val finalFileName =
                    if (fileName.endsWith(".kts") || fileName.endsWith(".kt")) {
                        // If it has .kt, change to .kts
                        if (fileName.endsWith(".kt")) {
                            fileName.substring(0, fileName.length - 3) + ".kts"
                        } else {
                            fileName
                        }
                    } else {
                        "$fileName.kts"
                    }

            val fileToSave = File(scriptsDirectory, finalFileName)
            fileToSave.writeText(scriptContent)
            savedContent = scriptContent
            currentFile = fileToSave
            selectedFileInBrowser = fileToSave
            statusText = "Saved: ${fileToSave.name}"
            fileListRefreshKey++ // Trigger file list refresh
            showSaveDialog = false
        } catch (e: Exception) {
            statusText = "Error saving: ${e.message}"
        }
    }

    fun handleSaveClick() {
        if (currentFile != null) {
            // If file already exists, save directly
            saveFileWithName(currentFile!!.name)
        } else {
            // Show dialog to enter filename
            showSaveDialog = true
        }
    }

    fun renameFile(oldFile: File, newName: String) {
        try {
            // Always add .kts extension if not present
            val finalFileName =
                    if (newName.endsWith(".kts") || newName.endsWith(".kt")) {
                        // If it has .kt, change to .kts
                        if (newName.endsWith(".kt")) {
                            newName.substring(0, newName.length - 3) + ".kts"
                        } else {
                            newName
                        }
                    } else {
                        "$newName.kts"
                    }

            val newFile = File(scriptsDirectory, finalFileName)

            // Check if new name already exists
            if (newFile.exists() && newFile != oldFile) {
                statusText = "Error: File '$finalFileName' already exists"
                return
            }

            oldFile.renameTo(newFile)

            // Update current file if it was renamed
            if (currentFile == oldFile) {
                currentFile = newFile
                scriptContent = newFile.readText()
                savedContent = scriptContent
            }

            // Update selection
            if (selectedFileInBrowser == oldFile) {
                selectedFileInBrowser = newFile
            }

            statusText = "Renamed: ${oldFile.name} → ${newFile.name}"
            fileListRefreshKey++ // Trigger file list refresh
            showRenameDialog = null
        } catch (e: Exception) {
            statusText = "Error renaming: ${e.message}"
        }
    }

    fun deleteFile(file: File) {
        try {
            // Check if file is currently open
            if (currentFile == file) {
                // Clear editor if deleting current file
                scriptContent = ""
                savedContent = ""
                currentFile = null
                selectedFileInBrowser = null
            }

            // Delete the file
            file.delete()

            // Update selection if needed
            if (selectedFileInBrowser == file) {
                selectedFileInBrowser = null
            }

            fileListRefreshKey++ // Trigger file list refresh
            showDeleteDialog = null
            statusText = "Deleted: ${file.name}"
        } catch (e: Exception) {
            statusText = "Error deleting: ${e.message}"
        }
    }

    MaterialTheme(
            colorScheme =
                    lightColorScheme(
                            primary = Color(0xFF0969DA),
                            onPrimary = Color(0xFFFFFFFF),
                            primaryContainer = Color(0xFFE8F4FD),
                            onPrimaryContainer = Color(0xFF24292F),
                            secondary = Color(0xFF656D76),
                            onSecondary = Color(0xFFFFFFFF),
                            secondaryContainer = Color(0xFFF6F8FA),
                            onSecondaryContainer = Color(0xFF24292F),
                            tertiary = Color(0xFF0969DA),
                            onTertiary = Color(0xFFFFFFFF),
                            tertiaryContainer = Color(0xFFF6F8FA),
                            onTertiaryContainer = Color(0xFF24292F),
                            error = Color(0xFFCF222E),
                            onError = Color(0xFFFFFFFF),
                            errorContainer = Color(0xFFFFEBE9),
                            onErrorContainer = Color(0xFFCF222E),
                            background = Color(0xFFFFFFFF),
                            onBackground = Color(0xFF24292F),
                            surface = Color(0xFFFFFFFF),
                            onSurface = Color(0xFF24292F),
                            surfaceVariant = Color(0xFFF6F8FA),
                            onSurfaceVariant = Color(0xFF656D76)
                    )
    ) {
        Column(
                modifier =
                        Modifier.fillMaxSize().padding(16.dp).focusable().onKeyEvent { event ->
                            if (event.type == KeyEventType.KeyDown &&
                                            event.key == Key.S &&
                                            (event.isCtrlPressed || event.isMetaPressed)
                            ) {
                                handleSaveClick()
                                true
                            } else {
                                false
                            }
                        },
                verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Control Panel with Status
            ControlPanel(
                    isRunning = isRunning,
                    statusText = statusText,
                    onRunClick = {
                        isRunning = true
                        statusText = "RUNNING..."
                        outputContent = ""
                        waitingForInput = false

                        // Create input channel for interactive scripts
                        val channel = Channel<String>(Channel.UNLIMITED)
                        inputChannel = channel

                        coroutineScope.launch {
                            try {
                                val result =
                                        ScriptExecutor.executeScript(
                                                scriptContent,
                                                onOutput = { line, _ ->
                                                    outputContent += "$line\n"
                                                    // Detect if script is waiting for input (output
                                                    // ends with prompt)
                                                    if (line.contains("Enter", ignoreCase = true) ||
                                                                    line.contains(
                                                                            "Input",
                                                                            ignoreCase = true
                                                                    ) ||
                                                                    line.endsWith(":") ||
                                                                    line.endsWith(": ")
                                                    ) {
                                                        waitingForInput = true
                                                    }
                                                },
                                                inputChannel = channel
                                        )
                                statusText = result.statusMessage
                            } catch (e: Exception) {
                                statusText = "Error: ${e.message ?: "Execution failed"}"
                                outputContent += "Execution error: ${e.message}\n"
                            } finally {
                                isRunning = false
                                waitingForInput = false
                                try {
                                    channel.close()
                                } catch (e: Exception) {
                                    // Channel might already be closed
                                }
                                inputChannel = null
                            }
                        }

                        // Monitor output for input prompts
                        coroutineScope.launch {
                            var lastOutputSize = 0
                            while (isRunning) {
                                kotlinx.coroutines.delay(100)
                                if (outputContent.length > lastOutputSize) {
                                    lastOutputSize = outputContent.length
                                } else if (lastOutputSize > 0 && !waitingForInput) {
                                    // Output hasn't changed, might be waiting for input
                                    val lastLine = outputContent.lines().lastOrNull() ?: ""
                                    if (lastLine.isNotEmpty() &&
                                                    !lastLine.contains("error", ignoreCase = true)
                                    ) {
                                        waitingForInput = true
                                    }
                                }
                            }
                        }
                    }
            )

            // Three Pane Layout
            Row(
                    modifier = Modifier.fillMaxSize().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // File Browser
                FileBrowser(
                        scriptsDirectory = scriptsDirectory,
                        selectedFile = selectedFileInBrowser,
                        fileListRefreshKey = fileListRefreshKey,
                        onFileSelected = { file -> loadFile(file) },
                        onFileRename = { file -> showRenameDialog = file },
                        onFileDelete = { file -> showDeleteDialog = file },
                        onNewFile = { showSaveDialog = true },
                        modifier = Modifier.width(200.dp)
                )

                // Editor Pane (takes more space)
                EditorPane(
                        scriptContent = scriptContent,
                        onScriptChange = { scriptContent = it },
                        modifier = Modifier.weight(2f),
                        cursorPosition = cursorPosition,
                        fileName = currentFile?.name,
                        isUnsaved = isUnsaved,
                        onSaveClick = { handleSaveClick() },
                        highlightedLine = highlightedLine
                )

                OutputPane(
                        outputContent = outputContent,
                        modifier = Modifier.weight(1.2f),
                        onErrorLocationClick = { location ->
                            val newCursorPos =
                                    calculateCursorPosition(location.line, location.column)
                            cursorPosition = newCursorPos
                            highlightedLine = location.line
                        },
                        waitingForInput = waitingForInput && isRunning && inputChannel != null,
                        onInputSubmit = { input ->
                            inputChannel?.let { channel ->
                                coroutineScope.launch {
                                    channel.send(input)
                                    outputContent += "$input\n"
                                    waitingForInput = false
                                }
                            }
                        }
                )
            }

            // Save Dialog
            if (showSaveDialog) {
                SaveFileDialog(
                        onConfirm = { fileName -> saveFileWithName(fileName) },
                        onDismiss = { showSaveDialog = false }
                )
            }

            // Rename Dialog
            showRenameDialog?.let { file ->
                RenameFileDialog(
                        currentName = file.nameWithoutExtension,
                        onConfirm = { newName -> renameFile(file, newName) },
                        onDismiss = { showRenameDialog = null }
                )
            }

            // Delete Dialog
            showDeleteDialog?.let { file ->
                DeleteFileDialog(
                        fileName = file.name,
                        onConfirm = { deleteFile(file) },
                        onDismiss = { showDeleteDialog = null }
                )
            }
        }
    }
}

@Composable
fun SaveFileDialog(onConfirm: (String) -> Unit, onDismiss: () -> Unit) {
    var fileName by remember { mutableStateOf("") }

    AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Save File") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Enter file name (extension will be added automatically):")
                    OutlinedTextField(
                            value = fileName,
                            onValueChange = { fileName = it },
                            label = { Text("File name") },
                            placeholder = { Text("myscript") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                    )
                    Text(
                            text =
                                    "File will be saved as: ${fileName.takeIf { it.isNotBlank() }?.let { "$it.kts" } ?: "name.kts"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(
                        onClick = {
                            if (fileName.isNotBlank()) {
                                onConfirm(fileName)
                            }
                        },
                        enabled = fileName.isNotBlank()
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun RenameFileDialog(currentName: String, onConfirm: (String) -> Unit, onDismiss: () -> Unit) {
    var newName by remember { mutableStateOf(currentName) }

    AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Rename File") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Enter new file name:")
                    OutlinedTextField(
                            value = newName,
                            onValueChange = { newName = it },
                            label = { Text("File name") },
                            placeholder = { Text("newscript") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(
                        onClick = {
                            if (newName.isNotBlank()) {
                                onConfirm(newName)
                            }
                        },
                        enabled = newName.isNotBlank() && newName != currentName
                ) { Text("Rename") }
            },
            dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun DeleteFileDialog(fileName: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Delete File") },
            text = {
                Text("Are you sure you want to delete '$fileName'? This action cannot be undone.")
            },
            confirmButton = {
                TextButton(
                        onClick = onConfirm,
                        colors =
                                ButtonDefaults.textButtonColors(
                                        contentColor = MaterialTheme.colorScheme.error
                                )
                ) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
