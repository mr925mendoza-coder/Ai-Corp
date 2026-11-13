package com.aicorp.studio.capture.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aicorp.studio.capture.handoff.ExternalAgent

@Composable
fun SiftRouteDialog(
    hasSourceFiles: Boolean,
    handoffPending: Boolean,
    hasClaudeReport: Boolean,
    hasGeminiReport: Boolean,
    hasMuseReport: Boolean,
    routeState: String,
    onStartPass: (ExternalAgent) -> Unit,
    onClaudeClosed: () -> Unit,
    onDismiss: () -> Unit,
) {
    val completed = routeState == "claude_complete" || routeState == "muse_complete" || hasMuseReport
    val choicesEnabled = !handoffPending && !completed
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Sift Floodgate 2") },
        text = {
            Column {
                Text("Choose the Sift specialist that fits this review: Claude, Gemini, or Muse. Each is a real dispatch choice; none is a placeholder or forced fallback.", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
                Text("Route state: $routeState", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                if (!hasSourceFiles) {
                    Spacer(Modifier.height(8.dp)); Text("No source snapshot is available. The selected Sift action will still dispatch with no files and explicit source-absence instructions.", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
                }
                if (handoffPending) {
                    Spacer(Modifier.height(8.dp)); Text("A handoff is already open. Return it or record the Claude attempt closed before another Sift dispatch.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                if (completed) {
                    Spacer(Modifier.height(8.dp)); Text("Sift is complete. Fallback routes are locked out; the river continues automatically to Muse — Check.", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.height(14.dp))
                Button(enabled = choicesEnabled, onClick = { onStartPass(ExternalAgent.CLAUDE) }, modifier = Modifier.fillMaxWidth()) { Text("Dispatch Claude Sift") }
                Spacer(Modifier.height(8.dp))
                Button(enabled = choicesEnabled, onClick = { onStartPass(ExternalAgent.GEMINI) }, modifier = Modifier.fillMaxWidth()) { Text("Dispatch Gemini Sift") }
                Spacer(Modifier.height(8.dp))
                Button(enabled = choicesEnabled, onClick = { onStartPass(ExternalAgent.MUSE) }, modifier = Modifier.fillMaxWidth()) { Text("Dispatch Muse Sift") }
                if ((routeState == "claude_attempted" || routeState == "claude_dispatched") && !hasClaudeReport && !handoffPending) {
                    Spacer(Modifier.height(8.dp)); TextButton(onClick = onClaudeClosed, modifier = Modifier.fillMaxWidth()) { Text("Record Claude closed — enable Gemini dispatch") }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
    )
}
