package com.aicorp.studio.capture.ui

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

@Composable
fun FinishedProductShelf(releasesDirectory: File, refreshToken: Int = 0) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val files = remember { mutableStateListOf<File>() }
    var pendingExport by remember { mutableStateOf<File?>(null) }
    var showExportChooser by remember { mutableStateOf(false) }

    LaunchedEffect(releasesDirectory.absolutePath, refreshToken) {
        val existing = withContext(Dispatchers.IO) {
            releasesDirectory.mkdirs()
            releasesDirectory.listFiles()?.filter { it.isFile && it.extension.lowercase() in setOf("apk", "zip") }
                ?.sortedByDescending { it.lastModified() }.orEmpty()
        }
        files.clear()
        files.addAll(existing)
    }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("*/*")) { uri: Uri? ->
        val source = pendingExport
        if (uri != null && source != null) scope.launch {
            val saved = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { output ->
                        source.inputStream().use { input -> input.copyTo(output) }
                    } ?: error("Could not open the selected save location")
                    true
                }.getOrDefault(false)
            }
            Toast.makeText(context, if (saved) "Exported ${source.name}." else "Could not export ${source.name}.", Toast.LENGTH_SHORT).show()
        }
    }

    fun exportFile(file: File) {
        pendingExport = file
        exportLauncher.launch(file.name)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .52f)),
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(
                    "FINISHED PRODUCT",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.weight(1f),
                )
                Icon(Icons.Default.Archive, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            }
            Text(
                "${files.size} APK / ZIP file(s)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
            )
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = {
                    when (files.size) {
                        0 -> Toast.makeText(context, "No finished product is on the shelf to export yet.", Toast.LENGTH_SHORT).show()
                        1 -> exportFile(files.first())
                        else -> showExportChooser = true
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Export")
            }
            if (files.isEmpty()) {
                Text(
                    "No finished products are on the shelf yet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                )
            } else {
                files.take(8).forEach { file ->
                    Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                        Text(file.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 2)
                        Text(
                            "${file.extension.uppercase(Locale.ROOT)} · ${formatSize(file.length())}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (files.size > 8) Text("Showing newest 8 of ${files.size} files", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 6.dp))
            }
        }
    }

    if (showExportChooser) {
        AlertDialog(
            onDismissRequest = { showExportChooser = false },
            title = { Text("Choose a file to export") },
            text = {
                Column {
                    files.forEach { file ->
                        TextButton(
                            onClick = {
                                showExportChooser = false
                                exportFile(file)
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("${file.name} · ${formatSize(file.length())}", maxLines = 2)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showExportChooser = false }) { Text("Cancel") } },
        )
    }
}

private fun formatSize(bytes: Long): String = when {
    bytes >= 1024L * 1024L -> String.format(Locale.ROOT, "%.1f MB", bytes / (1024.0 * 1024.0))
    bytes >= 1024L -> String.format(Locale.ROOT, "%.0f KB", bytes / 1024.0)
    else -> "$bytes B"
}
