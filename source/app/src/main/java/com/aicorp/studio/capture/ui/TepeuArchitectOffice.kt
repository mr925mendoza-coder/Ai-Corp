package com.aicorp.studio.capture.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.TextButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.aicorp.studio.autopilot.AutopilotControlPanel
import com.aicorp.studio.core.CredentialStore
import com.aicorp.studio.core.GeminiNativeAgentClient
import com.aicorp.studio.core.TepeuIdentity
import com.aicorp.studio.core.TepeuMemoryStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

@Composable
fun TepeuArchitectOffice(
    credentials: CredentialStore,
    memoryStore: TepeuMemoryStore,
    onDispatch: (String, List<File>, String) -> Unit,
    onOpenCamera: () -> Unit,
    onImportFiles: () -> Unit = {},
    importedFileCount: Int = 0,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val memory by memoryStore.state.collectAsState()
    val messages = memory.turns
    var draft by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var listening by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Tepeu · Architect · Camera Vision · Courier") }
    var selectedSuperVizPhoto by remember(memory.selectedPhotoPath) {
        mutableStateOf(memory.selectedPhotoPath?.let { File(it) }?.takeIf { it.isFile })
    }
    var showSuperVizGallery by remember { mutableStateOf(false) }
    var showUnifiedTools by remember { mutableStateOf(false) }
    val tts = remember { TextToSpeech(context) {} }
    val recognizer = remember(context) {
        if (SpeechRecognizer.isRecognitionAvailable(context)) SpeechRecognizer.createSpeechRecognizer(context) else null
    }
    DisposableEffect(tts) { onDispose { tts.stop(); tts.shutdown() } }

    fun stopListening() {
        recognizer?.stopListening()
        listening = false
        if (!busy) status = "Tepeu · Architect · Camera Vision · Courier"
    }

    DisposableEffect(recognizer) {
        if (recognizer == null) {
            status = "Speech recognition is unavailable on this device"
        } else {
            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) { status = "Listening — Tepeu context remains available" }
                override fun onBeginningOfSpeech() { listening = true }
                override fun onEndOfSpeech() { listening = false; if (!busy) status = "Processing speech…" }
                override fun onRmsChanged(rmsdB: Float) = Unit
                override fun onBufferReceived(buffer: ByteArray?) = Unit
                override fun onPartialResults(results: Bundle?) {
                    results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()?.let { draft = it }
                }
                override fun onResults(results: Bundle?) {
                    results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()?.let { draft = it }
                    listening = false
                    if (!busy) status = "Tepeu · Architect · Camera Vision · Courier"
                }
                override fun onError(error: Int) {
                    listening = false
                    if (!busy) status = if (error == SpeechRecognizer.ERROR_NO_MATCH) "No speech detected" else "Speech input error — try again"
                }
                override fun onEvent(eventType: Int, params: Bundle?) = Unit
            })
        }
        onDispose { recognizer?.destroy() }
    }

    fun startListening() {
        if (recognizer == null || listening) return
        listening = true
        status = "Starting microphone…"
        recognizer.startListening(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        })
    }

    val requestAudioPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startListening() else status = "Microphone permission is required for voice input"
    }

    fun send() {
        val text = draft.trim()
        if (text.isBlank() || busy) return
        val attachedPhoto = selectedSuperVizPhoto?.takeIf { it.isFile }
        val userMessage = if (attachedPhoto != null) "$text\n[SuperViz photo attached: ${attachedPhoto.name}]" else text
        val history = memoryStore.historyForRequest()
        val systemPrompt = TepeuIdentity.systemPrompt(memory.currentTaskContext)
        stopListening()
        draft = ""
        busy = true
        status = "Tepeu is thinking…"
        scope.launch {
            memoryStore.appendTurn("user", userMessage, listOfNotNull(attachedPhoto?.absolutePath))
            val photoBytes = attachedPhoto?.let { file -> withContext(Dispatchers.IO) { runCatching { file.readBytes() }.getOrNull() } }
            val result = if (attachedPhoto != null && photoBytes == null) {
                Result.failure(IllegalStateException("Could not read the selected SuperViz photo"))
            } else GeminiNativeAgentClient(credentials).sendVision(
                persona = TepeuIdentity.PERSONA_NAME,
                systemPrompt = systemPrompt,
                history = history,
                userText = text,
                imageBytes = photoBytes,
            )
            val reply = result.getOrElse { "Tepeu could not complete the request: ${it.message ?: "unknown error"}" }
            memoryStore.appendTurn("assistant", reply)
            status = if (result.isSuccess) "Tepeu · Architect · Camera Vision · Courier" else "Tepeu request failed"
            busy = false
            tts.speak(reply, TextToSpeech.QUEUE_FLUSH, null, "tepeu-unified-reply")
        }
    }

    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .6f))) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("TEPEU · AI CORP UNIFIED AGENT", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Text("Architect · SuperViz camera vision · PonyX courier and verified returns", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(status, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            memory.latestTask?.let { task ->
                Text("Shared mission ${task.missionId.takeLast(12)} · ${task.status} · task ${task.taskId.takeLast(10)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }
            memory.persistenceError?.let { Text("Memory storage warning: $it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error) }
            SelectionContainer {
                LazyColumn(modifier = Modifier.fillMaxWidth().height(190.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (messages.isEmpty()) {
                        item { Text("TEPEU: I’m your unified Ai Corp agent. I can plan, inspect a camera view, route work, and track verified returns in this shared mission.", style = MaterialTheme.typography.bodySmall) }
                    }
                    items(messages) { message ->
                        Text(if (message.role == "user") "YOU: ${message.text}" else "TEPEU: ${message.text}", style = MaterialTheme.typography.bodySmall, color = if (message.role == "user") MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
            TextButton(
                onClick = {
                    val transcript = messages.joinToString("\n\n") { message ->
                        "${if (message.role == "user") "YOU" else "TEPEU"}: ${message.text}"
                    }
                    clipboard.setText(AnnotatedString(transcript))
                },
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Copy all Tepeu memory") }
            OutlinedTextField(value = draft, onValueChange = { draft = it }, modifier = Modifier.fillMaxWidth(), label = { Text(if (listening) "Listening — shared Tepeu conversation" else "Message Tepeu") }, minLines = 2)
            OutlinedButton(onClick = { showSuperVizGallery = true }, modifier = Modifier.fillMaxWidth()) { Text("Choose a SuperViz photo for Tepeu") }
            selectedSuperVizPhoto?.takeIf { it.isFile }?.let { photo ->
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Attached to next Tepeu message and dispatch: ${photo.name}", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    TextButton(onClick = {
                        selectedSuperVizPhoto = null
                        scope.launch { memoryStore.setSelectedPhoto(null) }
                    }) { Text("Remove") }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                IconButton(onClick = {
                    if (listening) stopListening()
                    else if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) startListening()
                    else requestAudioPermission.launch(Manifest.permission.RECORD_AUDIO)
                }) {
                    Icon(if (listening) Icons.Default.Stop else Icons.Default.Mic, contentDescription = if (listening) "Stop speaking" else "Speak to Tepeu")
                }
                Button(onClick = ::send, enabled = draft.isNotBlank() && !busy, modifier = Modifier.weight(1f)) { Icon(Icons.Default.Send, contentDescription = null); Text("Send") }
            }
            if (importedFileCount > 0) {
                Text("$importedFileCount imported file(s) ready to attach to the next assignment.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            OutlinedButton(onClick = onImportFiles, modifier = Modifier.fillMaxWidth()) { Text("Import files from phone") }
            OutlinedButton(onClick = { stopListening(); onOpenCamera() }, modifier = Modifier.fillMaxWidth()) { Text("Open Tepeu live camera / SuperViz vision") }
            OutlinedButton(onClick = { showUnifiedTools = !showUnifiedTools }, modifier = Modifier.fillMaxWidth()) {
                Text(if (showUnifiedTools) "Hide Tepeu courier and screen tools" else "Open Tepeu courier and screen tools")
            }
            if (showUnifiedTools) {
                Text("These capabilities share Tepeu's mission context. Accessibility and notification access remain optional Android permissions.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                AutopilotControlPanel(sharedContext = memoryStore.contextForTransfer())
                PonyXMailroom()
            }
            OutlinedButton(
                onClick = {
                    val lastUser = messages.lastOrNull { it.role == "user" }?.text
                    val lastReply = messages.lastOrNull { it.role == "assistant" }?.text
                    val sharedContext = memoryStore.contextForTransfer()
                    val decision = buildString {
                        if (sharedContext.isNotBlank()) append("TEPEU SHARED MISSION CONTEXT:\n").append(sharedContext)
                        if (!lastUser.isNullOrBlank()) {
                            if (isNotEmpty()) append("\n\n")
                            append("USER REQUEST:\n").append(lastUser.trim())
                        }
                        if (!lastReply.isNullOrBlank()) {
                            if (isNotEmpty()) append("\n\n")
                            append("TEPEU PLAN / AGREED DECISION:\n").append(lastReply.trim())
                        }
                    }
                    onDispatch(decision, listOfNotNull(selectedSuperVizPhoto?.takeIf { it.isFile }), memory.sessionId)
                },
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Dispatch assignment from Tepeu’s office") }
        }
    }
    if (showSuperVizGallery) {
        SuperVizGalleryPicker(
            onPhotosSelected = { selected ->
                val photo = selected.firstOrNull()
                selectedSuperVizPhoto = photo
                scope.launch { memoryStore.setSelectedPhoto(photo?.absolutePath) }
            },
            onDismiss = { showSuperVizGallery = false },
        )
    }
}
