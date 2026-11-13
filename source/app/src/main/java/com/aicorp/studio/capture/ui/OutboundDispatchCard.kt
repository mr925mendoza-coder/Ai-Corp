package com.aicorp.studio.capture.ui

import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aicorp.studio.capture.handoff.ExternalAgent
import com.aicorp.studio.capture.handoff.HandoffEnvelope
import com.aicorp.studio.capture.handoff.HandoffOutboundDispatcher
import com.aicorp.studio.capture.handoff.HandoffTask
import java.io.File
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OutboundDispatchCard(
    projectRoot: File,
    selectedFiles: List<File>,
    taskTitle: String = "",
    taskDescription: String = "",
    initialTargetAgent: ExternalAgent = ExternalAgent.GEMINI,
    openCameraOnStart: Boolean = false,
    missionId: String? = null,
    onDispatched: (HandoffTask, HandoffEnvelope) -> Unit = { _, _ -> },
) {
    val context = LocalContext.current
    var selectedAgent by remember { mutableStateOf(initialTargetAgent) }
    var title by remember { mutableStateOf(taskTitle) }
    var description by remember { mutableStateOf(taskDescription) }
    var showCamera by remember { mutableStateOf(false) }
    var showSuperVizGallery by remember { mutableStateOf(false) }
    var schematicFile by remember { mutableStateOf<File?>(null) }
    var superVizPhotos by remember { mutableStateOf<List<File>>(emptyList()) }
    val attachments = (selectedFiles + listOfNotNull(schematicFile) + superVizPhotos).distinctBy { it.absolutePath }
    LaunchedEffect(taskTitle, taskDescription, initialTargetAgent) {
        title = taskTitle
        description = taskDescription
        selectedAgent = initialTargetAgent
    }
    LaunchedEffect(openCameraOnStart) { if (openCameraOnStart) showCamera = true }
    var speechReady by remember { mutableStateOf(false) }
    val tts = remember {
        TextToSpeech(context) { status -> speechReady = status == TextToSpeech.SUCCESS }
    }
    DisposableEffect(tts) { onDispose { tts.stop(); tts.shutdown() } }
    val speechInput = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
        if (!spoken.isNullOrBlank()) description = listOf(description, spoken).filter { it.isNotBlank() }.joinToString(" ")
    }
    fun startSpeechInput() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak your assignment")
        }
        runCatching { speechInput.launch(intent) }
    }

    val sheetHeight = LocalConfiguration.current.screenHeightDp.dp * 0.78f
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).heightIn(max = sheetHeight).fillMaxHeight(0.78f).imePadding(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                Text("DISPATCH ASSIGNMENT", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                Text("Write or speak the order", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(value = title, onValueChange = { title = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Assignment title") }, singleLine = true)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = description, onValueChange = { description = it }, modifier = Modifier.fillMaxWidth(), label = { Text("What should the agent do?") }, minLines = 2, maxLines = 4)
                Spacer(Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = ::startSpeechInput, modifier = Modifier.weight(1f)) { Icon(Icons.Default.Mic, contentDescription = null); Spacer(Modifier.width(6.dp)); Text("Speak") }
                    Spacer(Modifier.width(8.dp))
                    OutlinedButton(onClick = { if (speechReady && description.isNotBlank()) tts.speak(description, TextToSpeech.QUEUE_FLUSH, null, "ai-corp-order") }, enabled = speechReady && description.isNotBlank(), modifier = Modifier.weight(1f)) { Icon(Icons.Default.VolumeUp, contentDescription = null); Spacer(Modifier.width(6.dp)); Text("Read back") }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = { showCamera = true }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.PhotoCamera, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (schematicFile == null) "Take schematic photo" else "Retake schematic photo")
                }
                OutlinedButton(onClick = { showSuperVizGallery = true }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.PhotoCamera, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Add from SuperViz photo gallery")
                }
                if (superVizPhotos.isNotEmpty()) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Text("${superVizPhotos.size} SuperViz gallery photo(s) selected", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                        androidx.compose.material3.TextButton(onClick = { superVizPhotos = emptyList() }) { Text("Remove") }
                    }
                }
                Text(
                    text = if (schematicFile == null) "${attachments.size} file(s) attached" else "Schematic photo attached · ${attachments.size} file(s) total",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(8.dp))
            Text("Tepeu courier capability (PonyX role) · choose receiving station", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            androidx.compose.foundation.layout.FlowRow(modifier = Modifier.fillMaxWidth()) {
                listOf(ExternalAgent.CHATGPT, ExternalAgent.GEMINI, ExternalAgent.MUSE).forEach { agent ->
                    FilterChip(selected = selectedAgent == agent, onClick = { selectedAgent = agent }, label = { Text(agent.displayName) })
                    Spacer(Modifier.width(5.dp))
                }
            }
            Spacer(Modifier.height(8.dp))
            Button(
                enabled = title.isNotBlank() && description.isNotBlank(),
                onClick = {
                    HandoffOutboundDispatcher.dispatchTask(
                        context = context, projectRoot = projectRoot, targetAgent = selectedAgent,
                        taskTitle = title.trim(), taskDescription = description.trim(), selectedFiles = attachments,
                        missionId = missionId,
                        onDispatched = onDispatched,
                    )
                },
                modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(12.dp),
            ) {
                Icon(Icons.Default.Send, contentDescription = null); Spacer(Modifier.width(8.dp)); Text("Dispatch to ${selectedAgent.displayName}")
            }
        }
    }
    if (showCamera) {
        SchematicCameraDialog(
            onCaptured = { file -> schematicFile = file; showCamera = false },
            onDismiss = { showCamera = false },
        )
    }
    if (showSuperVizGallery) {
        SuperVizGalleryPicker(
            onPhotosSelected = { selected -> superVizPhotos = (superVizPhotos + selected).distinctBy { it.absolutePath } },
            onDismiss = { showSuperVizGallery = false },
            allowMultiple = true,
        )
    }
}
