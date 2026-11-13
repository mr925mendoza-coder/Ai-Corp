package com.aicorp.studio.capture.handoff

import kotlinx.serialization.Serializable
import java.util.UUID

/**
 * Claude exists only for the conditional Sift handoff. It is never a normal
 * persona/settings lane.
 */
enum class ExternalAgent(val displayName: String) {
    CHATGPT("ChatGPT"),
    GEMINI("Gemini"),
    MUSE("Muse"),
    MANUS("Manus"),
    CLAUDE("Claude"),
    PONYX("PonyX Mailman"),
}

@Serializable
data class HandoffTask(
    val id: String = "task_${UUID.randomUUID()}",
    val missionId: String = "mission_${UUID.randomUUID()}",
    val targetAgent: ExternalAgent,
    val title: String,
    val description: String,
    val timestamp: Long = System.currentTimeMillis(),
    val contextReferences: List<String> = emptyList(),
    val visualInputReferences: List<String> = emptyList(),
    val returnFile: String = "",
    val dispatchEpoch: Long = 0L,
    val expiresAt: Long = 0L,
    val returnAddress: ReturnAddress? = null,
    val carrier: ExternalAgent = ExternalAgent.PONYX,
)

/* ---------- Handoff envelope (the machine-readable return format) ---------- */

/*
 * IMPORT FIX (Merlin, against the round-2 tree): agents in the wild return
 * near-miss envelopes — a missing optional field must not nuke the whole
 * decode. Optional envelope fields now carry defaults; the parser's tolerant
 * pass (HandoffIntentParser.normalize) handles structural differences
 * (targetId alias, top-level filesModified, missing payload wrapper).
 * The canonical outbound shape is unchanged.
 */

@Serializable
data class HandoffEnvelope(
    val handoffVersion: String = "1.0.0",
    val sessionId: String,
    val task: HandoffTaskMeta,
    val source: String = "",
    val target: String = "Ai Corp Studio",
    val timestamp: Long = System.currentTimeMillis(),
    val payload: HandoffPayload,
    val returnAddress: ReturnAddress? = null,
    val carrier: String = "PonyX Mailman",
)

@Serializable
data class ReturnAddress(
    val taskId: String,
    val fromStation: String,
    val toStation: String,
    val returnFile: String,
    val dispatchedAt: Long,
    val expiresAt: Long,
    val epoch: Long,
)

@Serializable
data class HandoffTaskMeta(
    val id: String,
    val title: String = "",
    val status: String = "completed",
)

@Serializable
data class HandoffPayload(
    val contextSummary: String = "",
    val filesModified: List<ModifiedFile> = emptyList(),
    val nextPromptHint: String? = null,
    /** path -> SHA-256 of the file as dispatched, for concurrent-edit detection. */
    val sourceFileHashes: Map<String, String> = emptyMap(),
)

@Serializable
data class ModifiedFile(
    val path: String,
    val language: String = "",
    val content: String = "",
)

/* ---------- Capture UI state ---------- */

sealed interface CaptureState {
    data object Idle : CaptureState
    data class AwaitingResponse(val activeTask: HandoffTask) : CaptureState
    data class ProcessingInput(val activeTask: HandoffTask) : CaptureState

    /**
     * A captured return held for the commander's judgment.
     * [validationNote] is non-null when the return did not arrive as a clean
     * canonical envelope: either it was normalized from a different shape on
     * import, or no envelope was found at all and the raw reply was filed
     * unvalidated. Judgment lives here, at review — never as a dead-end
     * rejection at the import door.
     */
    data class ReadyForReview(
        val activeTask: HandoffTask,
        val envelope: HandoffEnvelope,
        val validationNote: String? = null,
    ) : CaptureState

    /** A captured payload that could not be used. Always explicit, never silent. */
    data class CaptureError(val activeTask: HandoffTask?, val message: String) : CaptureState
}
