package com.aicorp.studio.capture.pipeline

import com.aicorp.studio.workspace.FloodgateState
import com.aicorp.studio.workspace.StateAuditRecord
import kotlinx.serialization.Serializable

@Serializable
data class PipelineState(
    val stage: String = "idle",
    val currentLane: String? = null,
    val siftAttempt: String = "not_started",
    val floodgates: List<FloodgateState> = (1..4).map { FloodgateState(it) },
    val audit: List<StateAuditRecord> = emptyList(),
)

/** Deterministic orchestration policy: returns advance; failed checks create automatic rework. */
class AutomationEngine(private var state: PipelineState = PipelineState()) {
    fun snapshot(): PipelineState = state

    fun startSift(claudeReturned: Boolean): PipelineState {
        val route = if (claudeReturned) "Claude" else "Gemini → Muse"
        state = state.copy(stage = "sift", currentLane = if (claudeReturned) "Claude" else "Gemini", siftAttempt = if (claudeReturned) "claude_passed" else "claude_no_return_fallback", audit = state.audit + StateAuditRecord("sift_route", detail = route))
        return state
    }

    fun passFloodgate(id: Int, note: String = ""): PipelineState {
        state = state.copy(floodgates = state.floodgates.map { if (it.id == id) it.copy(status = "passed", note = note) else it }, audit = state.audit + StateAuditRecord("floodgate_$id", detail = "passed"))
        return state
    }

    fun reworkFloodgate(id: Int, note: String = "automatic rework queued"): PipelineState {
        state = state.copy(floodgates = state.floodgates.map { if (it.id == id) it.copy(status = "rework", note = note) else it }, audit = state.audit + StateAuditRecord("floodgate_$id", detail = "rework"))
        return state
    }
}
