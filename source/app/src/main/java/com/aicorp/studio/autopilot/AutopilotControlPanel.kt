package com.aicorp.studio.autopilot

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

@Composable
fun AutopilotControlPanel(modifier: Modifier = Modifier, sharedContext: String = "") {
    val context = LocalContext.current
    val runner = remember(context) { AutopilotRunner.get(context.applicationContext) }
    val status by runner.status.collectAsState()
    val accessibilityConnected by AgentAccessibilityService.connected.collectAsState()
    var idea by remember { mutableStateOf("") }
    var queuedIdea by remember { mutableStateOf<String?>(null) }
    val hasUnfinished = remember(status.sessionId, status.stage, status.running, status.message) {
        runner.hasUnfinishedSession()
    }

    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val requestedIdea = queuedIdea
        queuedIdea = null
        if (granted && !requestedIdea.isNullOrBlank()) {
            AutopilotForegroundService.start(context, requestedIdea)
            idea = ""
        } else if (!granted) {
            Toast.makeText(context, "Allow notifications so Autopilot can show its foreground run status.", Toast.LENGTH_LONG).show()
        }
    }

    fun startRun(task: String) {
        val clean = task.trim()
        if (!accessibilityConnected) {
            Toast.makeText(context, "Enable AI CORP Autopilot in Android Accessibility settings first.", Toast.LENGTH_LONG).show()
            return
        }
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            queuedIdea = clean
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            return
        }
        AutopilotForegroundService.start(context, clean)
        idea = ""
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .68f)),
    ) {
        Column(Modifier.padding(14.dp)) {
            Text("TEPEU · NATIVE AUTOPILOT / SCREEN CONTROL", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Text(
                "Optional on-device UI automation · no model API key used by this runner",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "When you start a run, Tepeu's Accessibility role opens allowlisted agent apps, inspects their accessibility tree, enters and sends prompts, and reads replies. It uses labeled control actions first; if a labeled control is not clickable, it may tap only the bounds Android reports for that control, then re-reads the screen to verify progress. It runs one app at a time. Enable it only if you want this behavior; Stop is available during a run.",
                style = MaterialTheme.typography.bodySmall,
            )
            Text(
                "Prompts and captured replies are kept in app-private local run files. The agent apps send your prompts using their own accounts and services.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
            Text(
                "No screenshot-based coordinate fallback is enabled. Unlabeled controls, secure screens, and some file/share pickers still need manual handling.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Accessibility: ${if (accessibilityConnected) "Enabled and connected" else "Not enabled"}",
                color = if (accessibilityConnected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
            )
            OutlinedButton(
                onClick = { context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) },
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Open Android Accessibility settings") }

            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = idea,
                onValueChange = { idea = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Autopilot task") },
                placeholder = { Text("Describe the goal for the agent sequence") },
                minLines = 3,
                enabled = !status.running && !hasUnfinished,
            )
            if (sharedContext.isNotBlank()) {
                OutlinedButton(
                    onClick = {
                        val contextBlock = "TEPEU SHARED MISSION CONTEXT:\n$sharedContext"
                        if (!idea.contains(contextBlock)) {
                            idea = listOf(idea.trim(), contextBlock).filter { it.isNotBlank() }.joinToString("\n\n")
                        }
                    },
                    enabled = !status.running && !hasUnfinished,
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Add current Tepeu memory to task") }
            }
            Spacer(Modifier.height(6.dp))
            Button(
                onClick = { startRun(idea) },
                enabled = accessibilityConnected && idea.isNotBlank() && !status.running && !hasUnfinished,
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Start Autopilot") }

            if (status.running) {
                OutlinedButton(
                    onClick = { AutopilotForegroundService.stop(context) },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Stop Autopilot") }
            }
            if (hasUnfinished && !status.running) {
                OutlinedButton(
                    onClick = { AutopilotForegroundService.resume(context) },
                    enabled = accessibilityConnected,
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Resume / retry") }
            }

            Spacer(Modifier.height(8.dp))
            Text("Status: ${status.message}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Text("Stage: ${status.stage.name} · ${status.stepsUsed} steps · session ${status.sessionId}", style = MaterialTheme.typography.bodySmall)
            status.pausedReason?.let { Text("Paused: $it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error) }
            if (hasUnfinished && !status.running && status.message == "Idle") {
                Text("A saved run can be resumed. Android system interactions may still be required for accessibility or app switching.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "Agent app package IDs and screen controls can change; this build uses the supplied profiles and must be tested on your phone. The runner captures on-screen replies as Markdown. It cannot silently retrieve an agent app's private APK/ZIP download; use the existing share/import and Export workflow for binary artifacts.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
