package com.aicorp.studio.capture.handoff

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aicorp.studio.capture.db.HandoffRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

/** Captures returned work, matches it to its persisted task, and integrates only after a verified safe write. */
class HandoffViewModel(
    private val pendingStore: PendingHandoffStore,
    private val audit: HandoffRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow<CaptureState>(CaptureState.Idle)
    val uiState: StateFlow<CaptureState> = _uiState.asStateFlow()

    private val _captureSheetRequested = MutableStateFlow(false)
    val captureSheetRequested: StateFlow<Boolean> = _captureSheetRequested.asStateFlow()

    private val json = Json { ignoreUnknownKeys = true }

    /** Called once the task packet has been handed to Android's outbound lane. */
    fun registerPendingHandoff(task: HandoffTask, envelope: HandoffEnvelope) {
        viewModelScope.launch {
            pendingStore.savePending(task)
            pendingStore.updateTaskStatus(task.id, "SUBMITTED", error = "Submitted to Android share lane; target-app delivery is not independently observable")
            audit.recordHandoff(
                sessionId = envelope.sessionId,
                taskId = task.id,
                targetAgent = task.targetAgent.displayName,
                status = "submitted_to_share_lane",
                payloadJson = json.encodeToString(envelope),
            )
            _captureSheetRequested.value = false
            _uiState.value = CaptureState.AwaitingResponse(task)
        }
    }

    /** Triggered by the onResume lifecycle hook when returning to the studio. */
    fun checkPendingHandoffOnResume() {
        if (_uiState.value is CaptureState.ReadyForReview ||
            _uiState.value is CaptureState.ProcessingInput
        ) return
        viewModelScope.launch {
            val pending = pendingStore.pending()
            _uiState.value = if (pending != null) CaptureState.AwaitingResponse(pending) else CaptureState.Idle
        }
    }

    /** The commander taps only for the permitted file-safety capture surface. */
    fun requestCaptureSheet() {
        _captureSheetRequested.value = true
    }

    /** A payload arrived via clipboard paste, file import, or share intent. */
    fun processCapturedPayload(payload: String) {
        viewModelScope.launch {
            val pending = pendingStore.pending()
            if (pending == null) {
                pendingStore.recordUnmatchedReturn("unmatched-return:${System.currentTimeMillis()}:${payload.hashCode()}")
                _uiState.value = CaptureState.CaptureError(
                    activeTask = null,
                    message = "This return has no matching open task. It was recorded in the audit inbox and was not integrated.",
                )
                _captureSheetRequested.value = true
                return@launch
            }
            pendingStore.updateTaskStatus(pending.id, "PROCESSING")
            _uiState.value = CaptureState.ProcessingInput(pending)

            when (val outcome = HandoffIntentParser.parseWithOutcome(payload)) {
                else -> {
                    val parsed = outcome.envelope
                    if (parsed == null) {
                        val filed = HandoffEnvelope(
                            sessionId = "raw-${pending.id}",
                            task = HandoffTaskMeta(id = pending.id, title = pending.title, status = "returned-unvalidated"),
                            source = pending.targetAgent.displayName,
                            target = "Ai Corp Studio",
                            payload = HandoffPayload(contextSummary = payload.trim().take(6000), filesModified = emptyList()),
                        )
                        pendingStore.updateTaskStatus(pending.id, "COMPLETED", error = "Return arrived without a json-handoff envelope")
                        pendingStore.updateTaskStatus(pending.id, "RETRIEVED")
                        _uiState.value = CaptureState.ReadyForReview(
                            activeTask = pending,
                            envelope = filed,
                            validationNote = "UNVALIDATED RETURN — no handoff envelope was found. The raw reply is preserved; applying writes no files and only closes this task. Discard removes the return from the active flow.",
                        )
                        return@launch
                    }
                    val envelope = if (parsed.task.id.isBlank()) parsed.copy(task = parsed.task.copy(id = pending.id)) else parsed
                    if (envelope.task.id != pending.id) {
                        pendingStore.recordUnmatchedReturn("task-mismatch:${envelope.task.id}:expected:${pending.id}")
                        pendingStore.updateTaskStatus(pending.id, "REQUIRES_ATTENTION", "Return task ID ${envelope.task.id} did not match ${pending.id}")
                        _uiState.value = CaptureState.CaptureError(
                            activeTask = pending,
                            message = "This return is for ${envelope.task.id}, but the open task is ${pending.id}. Nothing was imported; the mismatch was recorded.",
                        )
                        _captureSheetRequested.value = true
                        return@launch
                    }
                    val returnedEpoch = envelope.returnAddress?.epoch
                    if (returnedEpoch != null && pending.dispatchEpoch > 0L && returnedEpoch < pending.dispatchEpoch) {
                        pendingStore.recordUnmatchedReturn("stale-return:${envelope.task.id}:epoch:$returnedEpoch:current:${pending.dispatchEpoch}")
                        pendingStore.updateTaskStatus(pending.id, "REQUIRES_ATTENTION", "Stale return epoch $returnedEpoch; current is ${pending.dispatchEpoch}")
                        _uiState.value = CaptureState.CaptureError(
                            activeTask = pending,
                            message = "This return is stale for epoch $returnedEpoch; the open task is epoch ${pending.dispatchEpoch}. It was recorded and not integrated.",
                        )
                        _captureSheetRequested.value = true
                        return@launch
                    }
                    pendingStore.updateTaskStatus(pending.id, "COMPLETED")
                    pendingStore.updateTaskStatus(pending.id, "RETRIEVED", artifactReference = "share-return:${envelope.sessionId}")
                    _uiState.value = CaptureState.ReadyForReview(
                        activeTask = pending,
                        envelope = envelope,
                        validationNote = if (outcome.quality == HandoffIntentParser.ParseQuality.NORMALIZED) {
                            "This return was normalized from a different envelope shape. Review the file-safety diff before applying."
                        } else null,
                    )
                }
            }
        }
    }

    /** Apply the return's file-safety action; integration is recorded only after all files commit. */
    fun acceptAndCommit(projectRoot: File, onSuccess: (HandoffTask, List<File>) -> Unit) {
        val ready = _uiState.value as? CaptureState.ReadyForReview ?: return
        _uiState.value = CaptureState.ProcessingInput(ready.activeTask)
        viewModelScope.launch {
            val written = try {
                withContext(Dispatchers.IO) { HandoffFileWriter.commitHandoffFiles(projectRoot, ready.envelope) }
            } catch (e: Exception) {
                val message = e.message ?: "Return integration failed"
                runCatching { pendingStore.updateTaskStatus(ready.activeTask.id, "REQUIRES_ATTENTION", message) }
                _uiState.value = ready.copy(validationNote = listOfNotNull(ready.validationNote, "Integration blocked: $message. No completion was recorded; resolve the issue and retry this same return.").joinToString("\n\n"))
                _captureSheetRequested.value = true
                return@launch
            }
            try {
                val reference = written.joinToString(",") { it.relativeTo(projectRoot).path }.ifBlank { "response-only:${ready.envelope.sessionId}" }
                pendingStore.completeTaskIntegration(ready.activeTask.id, reference)
                runCatching { audit.updateHandoffStatus(ready.envelope.sessionId, "integrated") }
                _captureSheetRequested.value = false
                _uiState.value = CaptureState.Idle
                runCatching { onSuccess(ready.activeTask, written) }
            } catch (e: Exception) {
                val message = e.message ?: "Integration state could not be saved"
                _uiState.value = ready.copy(validationNote = listOfNotNull(ready.validationNote, "Files were written, but the task state could not be closed: $message. Keep this return and reconcile the workspace state before retrying.").joinToString("\n\n"))
                _captureSheetRequested.value = true
            }
        }
    }

    /** Discard is the explicitly permitted file-safety action; it is not a pipeline approval. */
    fun rejectReturn() {
        val state = _uiState.value as? CaptureState.ReadyForReview ?: return
        viewModelScope.launch {
            runCatching { pendingStore.updateTaskStatus(state.activeTask.id, "FAILED", "Returned work discarded at the file-safety door") }
            audit.updateHandoffStatus(state.envelope.sessionId, "discarded_at_file_safety")
            pendingStore.clearPending()
            _captureSheetRequested.value = false
            _uiState.value = CaptureState.Idle
        }
    }

    /** Explicitly close a stale/blocked handoff; this is not an approval gate. */
    fun abandonPendingHandoff() {
        viewModelScope.launch {
            val pending = pendingStore.pending()
                ?: (_uiState.value as? CaptureState.CaptureError)?.activeTask
                ?: (_uiState.value as? CaptureState.AwaitingResponse)?.activeTask
                ?: (_uiState.value as? CaptureState.ReadyForReview)?.activeTask
            if (pending != null) {
                runCatching { pendingStore.updateTaskStatus(pending.id, "FAILED", "Task abandoned from the capture flow") }
                audit.recordHandoff(
                    sessionId = "abandoned-${pending.id}",
                    taskId = pending.id,
                    targetAgent = pending.targetAgent.displayName,
                    status = "abandoned",
                    payloadJson = "",
                )
            }
            pendingStore.clearPending()
            _captureSheetRequested.value = false
            _uiState.value = CaptureState.Idle
        }
    }

    /** Close the sheet. Pending task state survives in the store for the next resume. */
    fun dismissHandoff() {
        _captureSheetRequested.value = false
        viewModelScope.launch {
            val pending = pendingStore.pending()
            _uiState.value = if (pending != null) CaptureState.AwaitingResponse(pending) else CaptureState.Idle
        }
    }
}
