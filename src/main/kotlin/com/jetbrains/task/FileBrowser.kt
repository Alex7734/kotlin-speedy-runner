package com.jetbrains.task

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
import java.io.File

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
                scriptsDirectory
                        .listFiles()
                        ?.filter {
                            it.isFile &&
                                    (it.name.endsWith(".kt", ignoreCase = true) ||
                                            it.name.endsWith(".kts", ignoreCase = true))
                        }
                        ?.sortedBy { it.name.lowercase() }
                        ?: emptyList()
            }

    Card(
            modifier = modifier.fillMaxSize(),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.tertiaryContainer
            ) {
                Row(
                        modifier = Modifier.padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    Text(
                            text = "📁 Files",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    TextButton(onClick = onNewFile) {
                        Text("+ New", color = MaterialTheme.colorScheme.onTertiaryContainer)
                    }
                }
            }

            // File List
            Column(
                    modifier =
                            Modifier.fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(4.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                // Files only (no directories, no navigation up)
                files.forEach { file ->
                    ContextMenuArea(
                            items = {
                                listOf(
                                        ContextMenuItem("Rename") { onFileRename(file) },
                                        ContextMenuItem("Delete") { onFileDelete(file) }
                                )
                            }
                    ) {
                        Surface(
                                modifier =
                                        Modifier.fillMaxWidth().clickable { onFileSelected(file) },
                                color =
                                        if (selectedFile == file)
                                                MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.surface
                        ) {
                            Row(
                                    modifier = Modifier.padding(8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                        text = "📄 ",
                                        color =
                                                if (selectedFile == file)
                                                        MaterialTheme.colorScheme.onPrimaryContainer
                                                else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                        text = file.name,
                                        color =
                                                if (selectedFile == file)
                                                        MaterialTheme.colorScheme.onPrimaryContainer
                                                else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
