package com.aicorp.studio.capture.pipeline

import com.aicorp.studio.capture.validation.HandoffValidationGate
import java.io.File

/**
 * The ordered Executive Autopilot protocol. Camera work is intentionally not a
 * stage in this workflow; the camera lane remains an independent native feature.
 */
enum class WorkflowStage {
    INITIATE,
    GPT_ARCHITECT,
    TEPEU_REVIEW_1,
    GEMINI_MILL_1,
    TEPEU_REVIEW_2,
    MUSE_REFINE_1,
    TEPEU_REVIEW_3,
    GEMINI_MILL_2,
    TEPEU_REVIEW_4,
    MUSE_REFINE_2,
    TEPEU_REVIEW_5,
    GPT_SECONDARY,
    TEPEU_REVIEW_6,
    GEMINI_MILL_3,
    TEPEU_REVIEW_7,
    MUSE_REFINE_3,
    TEPEU_REVIEW_8,
    MANUS_BUILD,
    FINISHED_SHELF,
}

data class WorkflowSession(
    val sessionId: String,
    val currentStage: WorkflowStage = WorkflowStage.INITIATE,
    val artifactPath: String? = null,
    val history: List<String> = emptyList(),
)

data class WorkflowEvaluation(
    val session: WorkflowSession,
    val validation: String,
    val advanced: Boolean,
)

/** Pure, deterministic stage transitions used by Tepeu and the PonyX courier. */
class WorkflowOrchestrator {
    fun getNextStage(current: WorkflowStage): WorkflowStage = when (current) {
        WorkflowStage.INITIATE -> WorkflowStage.GPT_ARCHITECT
        WorkflowStage.GPT_ARCHITECT -> WorkflowStage.TEPEU_REVIEW_1
        WorkflowStage.TEPEU_REVIEW_1 -> WorkflowStage.GEMINI_MILL_1
        WorkflowStage.GEMINI_MILL_1 -> WorkflowStage.TEPEU_REVIEW_2
        WorkflowStage.TEPEU_REVIEW_2 -> WorkflowStage.MUSE_REFINE_1
        WorkflowStage.MUSE_REFINE_1 -> WorkflowStage.TEPEU_REVIEW_3
        WorkflowStage.TEPEU_REVIEW_3 -> WorkflowStage.GEMINI_MILL_2
        WorkflowStage.GEMINI_MILL_2 -> WorkflowStage.TEPEU_REVIEW_4
        WorkflowStage.TEPEU_REVIEW_4 -> WorkflowStage.MUSE_REFINE_2
        WorkflowStage.MUSE_REFINE_2 -> WorkflowStage.TEPEU_REVIEW_5
        WorkflowStage.TEPEU_REVIEW_5 -> WorkflowStage.GPT_SECONDARY
        WorkflowStage.GPT_SECONDARY -> WorkflowStage.TEPEU_REVIEW_6
        WorkflowStage.TEPEU_REVIEW_6 -> WorkflowStage.GEMINI_MILL_3
        WorkflowStage.GEMINI_MILL_3 -> WorkflowStage.TEPEU_REVIEW_7
        WorkflowStage.TEPEU_REVIEW_7 -> WorkflowStage.MUSE_REFINE_3
        WorkflowStage.MUSE_REFINE_3 -> WorkflowStage.TEPEU_REVIEW_8
        WorkflowStage.TEPEU_REVIEW_8 -> WorkflowStage.MANUS_BUILD
        WorkflowStage.MANUS_BUILD -> WorkflowStage.FINISHED_SHELF
        WorkflowStage.FINISHED_SHELF -> WorkflowStage.FINISHED_SHELF
    }

    /** Route failed review findings back to the agent that produced the artifact. */
    fun getReworkStage(review: WorkflowStage): WorkflowStage? = when (review) {
        WorkflowStage.TEPEU_REVIEW_1 -> WorkflowStage.GPT_ARCHITECT
        WorkflowStage.TEPEU_REVIEW_2 -> WorkflowStage.GEMINI_MILL_1
        WorkflowStage.TEPEU_REVIEW_3 -> WorkflowStage.MUSE_REFINE_1
        WorkflowStage.TEPEU_REVIEW_4 -> WorkflowStage.GEMINI_MILL_2
        WorkflowStage.TEPEU_REVIEW_5 -> WorkflowStage.MUSE_REFINE_2
        WorkflowStage.TEPEU_REVIEW_6 -> WorkflowStage.GPT_SECONDARY
        WorkflowStage.TEPEU_REVIEW_7 -> WorkflowStage.GEMINI_MILL_3
        WorkflowStage.TEPEU_REVIEW_8 -> WorkflowStage.MUSE_REFINE_3
        else -> null
    }

    fun evaluatePayload(session: WorkflowSession, payloadFile: File): WorkflowEvaluation {
        val results = HandoffValidationGate.validateFiles(listOf(payloadFile))
        val result = results.singleOrNull()
        val issueText = result?.let { (it.errors + it.warnings).joinToString("; ") }.orEmpty()
        val hasIssues = result?.hasIssues == true
        val reviewStage = session.currentStage.name.startsWith("TEPEU_REVIEW")
        return if (hasIssues && reviewStage) {
            WorkflowEvaluation(
                session = session.copy(history = (session.history + "Tepeu held ${session.currentStage}: $issueText").takeLast(100)),
                validation = "Held for Tepeu review: ${issueText.ifBlank { "validation issue" }}",
                advanced = false,
            )
        } else {
            val next = getNextStage(session.currentStage)
            WorkflowEvaluation(
                session = session.copy(
                    currentStage = next,
                    artifactPath = payloadFile.absolutePath,
                    history = (session.history + "Passed ${session.currentStage} -> $next").takeLast(100),
                ),
                validation = if (hasIssues) "Advanced with smoke-check notes: $issueText" else "Smoke check passed",
                advanced = true,
            )
        }
    }
}
