package com.jetbrains.task.ui.components

import androidx.compose.foundation.ContextMenuArea
import androidx.compose.foundation.ContextMenuItem
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.jetbrains.task.helpers.isKotlinScriptFile
import com.jetbrains.task.resources.Strings
import java.io.File

@Composable
fun FileBrowserHeader(onNewFile: () -> Unit, modifier: Modifier = Modifier) {
        Surface(
                modifier = modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.tertiaryContainer
        ) {
                Row(
                        modifier = Modifier.padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                        Text(
                                text = Strings.FileBrowser.TITLE,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        TextButton(onClick = onNewFile) {
                                Text(
                                        Strings.FileBrowser.NEW_FILE,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                        }
                }
        }
}

@Composable
fun FileBrowserItem(
        file: File,
        isSelected: Boolean,
        onFileSelected: (File) -> Unit,
        modifier: Modifier = Modifier
) {
        Surface(
                modifier = modifier.fillMaxWidth().clickable { onFileSelected(file) },
                color =
                        if (isSelected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surface
        ) {
                Row(
                        modifier = Modifier.padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                        Text(
                                text = "📄 ",
                                color =
                                        if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                                        else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                                text = file.name,
                                color =
                                        if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                                        else MaterialTheme.colorScheme.onSurface
                        )
                }
        }
}

@Composable
fun FileBrowser(
        scriptsDirectory: File,
        selectedFile: File?,
        fileListRefreshKey: Int,
        onFileSelected: (File) -> Unit,
        onFileRename: (File) -> Unit,
        onFileDelete: (File) -> Unit,
        onNewFile: () -> Unit,
        modifier: Modifier = Modifier
) {
        val files =
                remember(scriptsDirectory, fileListRefreshKey) {
                        scriptsDirectory.listFiles()?.filter { isKotlinScriptFile(it) }?.sortedBy {
                                it.name.lowercase()
                        }
                                ?: emptyList()
                }

        Card(
                modifier = modifier.fillMaxSize(),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
                Column(modifier = Modifier.fillMaxSize()) {
                        FileBrowserHeader(onNewFile = onNewFile)

                        Column(
                                modifier =
                                        Modifier.fillMaxSize()
                                                .verticalScroll(rememberScrollState())
                                                .padding(4.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                                files.forEach { file ->
                                        ContextMenuArea(
                                                items = {
                                                        listOf(
                                                                ContextMenuItem(
                                                                        Strings.FileBrowser.RENAME
                                                                ) { onFileRename(file) },
                                                                ContextMenuItem(
                                                                        Strings.FileBrowser.DELETE
                                                                ) { onFileDelete(file) }
                                                        )
                                                }
                                        ) {
                                                FileBrowserItem(
                                                        file = file,
                                                        isSelected = selectedFile == file,
                                                        onFileSelected = onFileSelected
                                                )
                                        }
                                }
                        }
                }
        }
}
