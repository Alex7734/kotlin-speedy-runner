package com.jetbrains.task.viewmodel

import androidx.compose.runtime.*
import com.jetbrains.task.resources.Strings
import java.io.File

class FileManagementViewModel(
        private val editorViewModel: EditorViewModel,
        private val onStatusUpdate: (String) -> Unit
) {
    val scriptsDirectory: File = run {
        val projectDir = File(System.getProperty("user.dir"))
        File(projectDir, "scripts").also { it.mkdirs() }
    }

    val selectedFileInBrowser = mutableStateOf<File?>(null)
    val fileListRefreshKey = mutableStateOf(0)

    val showSaveDialog = mutableStateOf(false)
    val showRenameDialog = mutableStateOf<File?>(null)
    val showDeleteDialog = mutableStateOf<File?>(null)

    private var isCreatingNewFile = false

    fun loadFile(file: File) {
        if (!file.canonicalPath.startsWith(scriptsDirectory.canonicalPath)) {
            return
        }

        if (file.isFile && (file.name.endsWith(".kt") || file.name.endsWith(".kts"))) {
            try {
                val content = file.readText()
                editorViewModel.loadFileContent(content, file)
                selectedFileInBrowser.value = file
                onStatusUpdate(Strings.Status.READY)
            } catch (e: Exception) {
                onStatusUpdate(
                        "${Strings.Status.EXECUTION_ERROR.format(e.message ?: Strings.Status.UNKNOWN_ERROR)}"
                )
            }
        }
    }

    fun saveFileWithName(fileName: String) {
        try {
            val finalFileName =
                    when {
                        fileName.endsWith(".kts") -> fileName
                        fileName.endsWith(".kt") ->
                                fileName.substring(0, fileName.length - 3) + ".kts"
                        else -> "$fileName.kts"
                    }

            val fileToSave = File(scriptsDirectory, finalFileName)
            val content = editorViewModel.scriptContent.value
            fileToSave.writeText(content)
            editorViewModel.saveFileContent(content, fileToSave)
            selectedFileInBrowser.value = fileToSave
            onStatusUpdate(Strings.Status.SAVED_FORMAT.format(fileToSave.name))
            fileListRefreshKey.value++
            showSaveDialog.value = false

            if (isCreatingNewFile) {
                val savedContent = fileToSave.readText()
                editorViewModel.loadFileContent(savedContent, fileToSave)
                isCreatingNewFile = false
            }
        } catch (e: Exception) {
            onStatusUpdate(
                    Strings.Status.ERROR_SAVING.format(e.message ?: Strings.Status.UNKNOWN_ERROR)
            )
            isCreatingNewFile = false
        }
    }

    fun handleSaveClick() {
        if (editorViewModel.currentFile.value != null) {
            saveFileWithName(editorViewModel.currentFile.value!!.name)
        } else {
            showSaveDialog.value = true
        }
    }

    fun renameFile(oldFile: File, newName: String) {
        try {
            val finalFileName =
                    when {
                        newName.endsWith(".kts") -> newName
                        newName.endsWith(".kt") -> newName.substring(0, newName.length - 3) + ".kts"
                        else -> "$newName.kts"
                    }

            val newFile = File(scriptsDirectory, finalFileName)

            if (newFile.exists() && newFile != oldFile) {
                onStatusUpdate(Strings.Status.ERROR_FILE_EXISTS.format(finalFileName))
                return
            }

            oldFile.renameTo(newFile)

            if (editorViewModel.currentFile.value == oldFile) {
                editorViewModel.currentFile.value = newFile
                val content = newFile.readText()
                editorViewModel.loadFileContent(content, newFile)
            }

            if (selectedFileInBrowser.value == oldFile) {
                selectedFileInBrowser.value = newFile
            }

            onStatusUpdate(
                    "Renamed: ${Strings.Status.RENAMED_FORMAT_TEMPLATE.format(oldFile.name, newFile.name)}"
            )
            fileListRefreshKey.value++
            showRenameDialog.value = null
        } catch (e: Exception) {
            onStatusUpdate(
                    Strings.Status.ERROR_RENAMING.format(e.message ?: Strings.Status.UNKNOWN_ERROR)
            )
        }
    }

    fun deleteFile(file: File) {
        try {
            if (editorViewModel.currentFile.value == file) {
                editorViewModel.clearEditor()
                selectedFileInBrowser.value = null
            }

            file.delete()

            if (selectedFileInBrowser.value == file) {
                selectedFileInBrowser.value = null
            }

            fileListRefreshKey.value++
            showDeleteDialog.value = null
            onStatusUpdate(Strings.Status.DELETED_FORMAT.format(file.name))
        } catch (e: Exception) {
            onStatusUpdate(
                    Strings.Status.ERROR_DELETING.format(e.message ?: Strings.Status.UNKNOWN_ERROR)
            )
        }
    }

    fun selectFile(file: File) {
        selectedFileInBrowser.value = file
    }

    fun showNewFileDialog() {
        editorViewModel.clearEditor()
        selectedFileInBrowser.value = null
        isCreatingNewFile = true
        showSaveDialog.value = true
    }

    fun showRenameDialog(file: File) {
        showRenameDialog.value = file
    }

    fun showDeleteDialog(file: File) {
        showDeleteDialog.value = file
    }

    fun dismissSaveDialog() {
        showSaveDialog.value = false
        isCreatingNewFile = false
    }

    fun dismissRenameDialog() {
        showRenameDialog.value = null
    }

    fun dismissDeleteDialog() {
        showDeleteDialog.value = null
    }
}
