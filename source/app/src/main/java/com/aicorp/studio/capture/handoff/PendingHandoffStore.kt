package com.aicorp.studio.capture.handoff

import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import com.aicorp.studio.workspace.WorkspaceState
import com.aicorp.studio.workspace.WorkspaceManager

/**
 * Where the outstanding (dispatched, not yet returned) handoff lives.
 *
 * FIX (defect 6): the draft kept the pending task only in a ViewModel field, so
 * an OS process kill lost it. All pending-handoff state now goes through this
 * interface. In the shipped app this is backed by the project's
 * `current_state.json` — the single state authority (Master Spec §5). Room is
 * used only for audit history, never for this state.
 */
interface PendingHandoffStore {
    suspend fun savePending(task: HandoffTask)
    suspend fun pending(): HandoffTask?
    suspend fun clearPending()
    suspend fun recordUnmatchedReturn(label: String) {}
    suspend fun updateTaskStatus(taskId: String, status: String, error: String? = null, artifactReference: String? = null) {}
    suspend fun completeTaskIntegration(taskId: String, artifactReference: String?) {
        updateTaskStatus(taskId, "INTEGRATED", artifactReference = artifactReference)
        clearPending()
    }
}

class WorkspacePendingHandoffStore(private val workspace: WorkspaceManager) : PendingHandoffStore {
    override suspend fun savePending(task: HandoffTask) = workspace.updatePending(task)
    override suspend fun pending(): HandoffTask? = workspace.state.value.pendingHandoff
    override suspend fun clearPending() = workspace.updatePending(null)
    override suspend fun recordUnmatchedReturn(label: String) = workspace.recordReturnAudit(label)
    override suspend fun updateTaskStatus(taskId: String, status: String, error: String?, artifactReference: String?) =
        workspace.updateTaskStatus(taskId, status, error, artifactReference)
    override suspend fun completeTaskIntegration(taskId: String, artifactReference: String?) =
        workspace.completeTaskIntegration(taskId, artifactReference)
}

/**
 * Reference implementation: one JSON file in the app's files directory.
 * The builder wires the same interface to `current_state.json` in production.
 */
class FilePendingHandoffStore(filesDir: File) : PendingHandoffStore {
    private val file: File = File(filesDir, "current_state.json").also {
        filesDir.mkdirs()
    }
    private val json = Json { ignoreUnknownKeys = true; prettyPrint = true }

    override suspend fun savePending(task: HandoffTask) {
        val current = readState()
        atomicWrite(json.encodeToString(current.copy(pendingHandoff = task, currentTaskId = task.id, stage = "awaiting_return")))
    }

    override suspend fun pending(): HandoffTask? {
        if (!file.exists()) return null
        return runCatching { readState().pendingHandoff }.getOrNull()
    }

    override suspend fun clearPending() {
        if (file.exists()) {
            val current = readState()
            atomicWrite(json.encodeToString(current.copy(pendingHandoff = null, currentTaskId = null, stage = "idle")))
        }
    }

    private fun readState(): WorkspaceState = runCatching {
        if (!file.exists()) WorkspaceState() else json.decodeFromString(file.readText(Charsets.UTF_8))
    }.getOrDefault(WorkspaceState())

    private fun atomicWrite(text: String) {
        file.parentFile?.mkdirs()
        val temp = File(file.parentFile, "current_state.json.tmp")
        temp.writeText(text, Charsets.UTF_8)
        check(temp.renameTo(file)) { "Could not atomically replace current_state.json" }
    }
}
