package com.aicorp.studio.capture.ui

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aicorp.studio.pony.PonyXCourier

@Composable
fun PonyXMailroom() {
    val context = LocalContext.current
    val state by PonyXCourier.state.collectAsState()
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .6f))) {
        Column(Modifier.padding(14.dp)) {
            Text("TEPEU · COURIER / MAILROOM", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Text("PonyX courier capability · notification monitor · no API key used", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Notifications are signals only: they do not retrieve private files, prove pickup, or advance a task. Verify and import the task-matched return.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            Text("Status: ${state.status}", style = MaterialTheme.typography.bodyMedium)
            Text("Source: ${state.sourceApp}", style = MaterialTheme.typography.bodySmall)
            Text("Event: ${state.event}", style = MaterialTheme.typography.bodySmall)
            Text("Artifact: ${state.artifact}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Validation: ${state.validation}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Package: ${state.packageState}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Button(onClick = { context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }, modifier = Modifier.weight(1f)) { Text("Enable notification access") }
                Spacer(Modifier.padding(4.dp))
                OutlinedButton(onClick = { PonyXCourier.markCollected("Manual export/share pending") }, modifier = Modifier.weight(1f)) { Text("Record share pending") }
            }
        }
    }
}
