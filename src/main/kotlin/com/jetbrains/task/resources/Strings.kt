package com.jetbrains.task.resources

object Strings {
    object App {
        const val TITLE = "Kotlin Speedy Runner"
    }

    // Control Panel
    object ControlPanel {
        const val RUN_SCRIPT = "Run Script"
        const val READY = "Ready"
        const val RUNNING = "RUNNING..."
    }

    // Editor
    object Editor {
        const val TITLE = "Editor"
        const val PLACEHOLDER = "Enter your Kotlin script here..."
        const val SAVE = "💾 Save"
    }

    // File Browser
    object FileBrowser {
        const val TITLE = "📁 Files"
        const val NEW_FILE = "+ New"
        const val DELETE = "Delete"
        const val RENAME = "Rename"
    }

    // Output
    object Output {
        const val TITLE = "Output"
        const val INPUT_PROMPT = "> "
        const val INPUT_LABEL = "Input:"
        const val SEND = "Send"
        const val SUCCESS = "Success"
        const val ERROR = "Error"
    }

    // Dialogs
    object Dialogs {
        object Save {
            const val TITLE = "Save File"
            const val MESSAGE = "Enter file name (extension will be added automatically):"
            const val LABEL = "File name"
            const val PLACEHOLDER = "myscript"
            const val PREVIEW_FORMAT = "File will be saved as: %s"
            const val DEFAULT_NAME = "name.kts"
            const val CONFIRM = "Save"
            const val CANCEL = "Cancel"
        }

        object Rename {
            const val TITLE = "Rename File"
            const val MESSAGE = "Enter new file name:"
            const val LABEL = "File name"
            const val PLACEHOLDER = "newscript"
            const val CONFIRM = "Rename"
            const val CANCEL = "Cancel"
        }

        object Delete {
            const val TITLE = "Delete File"
            const val MESSAGE =
                    "Are you sure you want to delete '%s'? This action cannot be undone."
            const val CONFIRM = "Delete"
            const val CANCEL = "Cancel"
        }
    }

    // Status Messages
    object Status {
        const val READY = "Ready"
        const val RUNNING = "RUNNING..."
        const val SUCCESS = "Success"
        const val ERROR = "Error"
        const val ERROR_FORMAT = "Error (Exit Code: %d)"
        const val SAVED_FORMAT = "Saved: %s"
        const val RENAMED_FORMAT = "Renamed: %s → %s"
        const val RENAMED_FORMAT_TEMPLATE = "%s → %s"
        const val DELETED_FORMAT = "Deleted: %s"
        const val ERROR_SAVING = "Error saving: %s"
        const val ERROR_RENAMING = "Error renaming: %s"
        const val ERROR_DELETING = "Error deleting: %s"
        const val ERROR_FILE_EXISTS = "Error: File '%s' already exists"
        const val EXECUTION_ERROR = "Error: %s"
        const val EXECUTION_FAILED = "Execution failed"
        const val UNKNOWN_ERROR = "Unknown error"
    }
}
