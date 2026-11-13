package com.aicorp.studio.capture.ui

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AssignmentReturned
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aicorp.studio.capture.handoff.CaptureState
import com.aicorp.studio.capture.handoff.HandoffTask
import com.aicorp.studio.capture.handoff.HandoffViewModel
import java.io.File

/**
 * The return-trip sheet.
 *
 * IMPORT FIX (Merlin, against the round-2 tree): in round 2 this sheet
 * presented itself whenever the state was not Idle — and a pending handoff
 * is re-raised on every resume — so the sheet hijacked every launch, covered
 * the dashboard, and a return that failed validation looped it forever (the
 * commander's only escape was uninstalling the app). Now the sheet presents
 * only when there is something to DO: a return being processed or reviewed,
 * an error needing a decision, or the commander explicitly opening capture
 * from the dashboard queue card. The awaiting state itself lives on the
 * dashboard. Every state that shows this sheet also carries an exit:
 * dismiss, approve, discard the return, or discard the handoff itself.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CaptureResponseBottomSheet(
    viewModel: HandoffViewModel,
    projectRoot: File,
    onCommitted: (com.aicorp.studio.capture.handoff.HandoffTask, List<File>) -> Unit = { _, _ -> },
) {
    val uiState by viewModel.uiState.collectAsState()
    val sheetRequested by viewModel.captureSheetRequested.collectAsState()
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        uri?.let {
            val content = readTextFromUri(context, it)
            viewModel.processCapturedPayload(content)
        }
    }

    val visible = when (uiState) {
        is CaptureState.ProcessingInput,
        is CaptureState.ReadyForReview,
        is CaptureState.CaptureError -> true
        is CaptureState.AwaitingResponse -> sheetRequested
        CaptureState.Idle -> false
    }
    AnimatedVisibility(visible = visible, enter = fadeIn(), exit = fadeOut()) {
        ModalBottomSheet(
            onDismissRequest = { viewModel.dismissHandoff() },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            when (val state = uiState) {
                is CaptureState.AwaitingResponse -> HandoffCaptureContent(
                    task = state.activeTask,
                    onPasteFromClipboard = {
                        clipboardManager.getText()?.text?.let { text ->
                            viewModel.processCapturedPayload(text)
                        }
                    },
                    onImportFile = {
                        filePickerLauncher.launch(arrayOf("text/*", "application/zip", "application/json"))
                    },
                    onAbandonHandoff = { viewModel.abandonPendingHandoff() },
                )

                is CaptureState.ProcessingInput -> Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Reading the returned handoff…",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }

                is CaptureState.ReadyForReview -> ReturnReviewContent(
                    task = state.activeTask,
                    fileCount = state.envelope.payload.filesModified.size,
                    summary = state.envelope.payload.contextSummary,
                    validationNote = state.validationNote,
                    onApply = { viewModel.acceptAndCommit(projectRoot, onCommitted) },
                    onDiscard = { viewModel.rejectReturn() },
                )

                is CaptureState.CaptureError -> Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                ) {
                    Text(
                        text = "That return could not be used",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.error,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = { viewModel.dismissHandoff() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                    ) {
                        Text("Back")
                    }
                    if (state.activeTask != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { viewModel.abandonPendingHandoff() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                        ) {
                            Text(
                                "Discard this handoff",
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                        Text(
                            text = "Discarding clears the outstanding handoff and gives you the dashboard back. Nothing is applied.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                }

                CaptureState.Idle -> Unit
            }
        }
    }
}

@Composable
private fun HandoffCaptureContent(
    task: HandoffTask,
    onPasteFromClipboard: () -> Unit,
    onImportFile: () -> Unit,
    onAbandonHandoff: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp),
    ) {
        Text(
            text = "ASSISTED SNEAKER-NET",
            style = MaterialTheme.typography.labelMedium.copy(
                letterSpacing = 1.5.sp,
                color = MaterialTheme.colorScheme.primary,
            ),
        )
        Text(
            text = "Awaiting response",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(top = 2.dp, bottom = 16.dp),
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            ),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "CURRENT HANDOFF",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${task.targetAgent.displayName} → Ai Corp Studio",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                )
                Text(
                    text = "${task.id} · ${task.title}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Text(
            text = "Capture Agent Response",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        )
        Text(
            text = "Bring the completed work back into your shared workspace.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 16.dp),
        )

        Button(
            onClick = onPasteFromClipboard,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(12.dp),
        ) {
            Icon(Icons.Default.ContentPaste, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Import from Clipboard", fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onImportFile,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(12.dp),
        ) {
            Icon(Icons.Default.FolderOpen, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Import Files / ZIP")
        }
        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    shape = RoundedCornerShape(12.dp),
                ),
            color = MaterialTheme.colorScheme.surface,
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    Icons.Default.Share,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Receive Shared Response",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    )
                    Text(
                        text = "Use Android Share Sheet directly from the agent's app",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = onAbandonHandoff,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp),
        ) {
            Text("Discard this handoff", color = MaterialTheme.colorScheme.error)
        }
        Text(
            text = "Stuck? Discarding clears the outstanding handoff and gives you the dashboard back. Nothing is applied.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp),
        )
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun ReturnReviewContent(
    task: HandoffTask,
    fileCount: Int,
    summary: String,
    validationNote: String?,
    onApply: () -> Unit,
    onDiscard: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
    ) {
        Icon(
            Icons.Default.AssignmentReturned,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Review Handoff Return",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
        )
        Text(
            text = "${task.id} (${task.targetAgent.displayName}) · $fileCount file(s) returned",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (validationNote != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.error,
                        shape = RoundedCornerShape(12.dp),
                    ),
                color = MaterialTheme.colorScheme.surface,
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "IMPORT NOTE",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                        color = MaterialTheme.colorScheme.error,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = validationNote,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = summary,
            style = MaterialTheme.typography.bodyMedium,
        )
        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = onApply,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
        ) {
            Text("Apply Files & Continue")
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(
            onClick = onDiscard,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
        ) {
            Text("Discard Return")
        }
    }
}

private fun readTextFromUri(context: Context, uri: Uri): String {
    return context.contentResolver.openInputStream(uri)?.use { stream ->
        stream.bufferedReader().readText()
    } ?: ""
}
