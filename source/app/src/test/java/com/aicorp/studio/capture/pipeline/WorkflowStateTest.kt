package com.aicorp.studio.capture.pipeline

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkflowStateTest {
    private val orchestrator = WorkflowOrchestrator()

    @Test
    fun stageSequenceEndsOnFinishedShelf() {
        var stage = WorkflowStage.INITIATE
        repeat(WorkflowStage.values().size) { stage = orchestrator.getNextStage(stage) }
        assertEquals(WorkflowStage.FINISHED_SHELF, stage)
    }

    @Test
    fun validPayloadAdvancesAndRecordsArtifact() {
        val payload = File.createTempFile("autopilot", ".md").apply { writeText("handoff report") }
        try {
            val result = orchestrator.evaluatePayload(WorkflowSession("test"), payload)
            assertTrue(result.advanced)
            assertEquals(WorkflowStage.GPT_ARCHITECT, result.session.currentStage)
            assertEquals(payload.absolutePath, result.session.artifactPath)
        } finally {
            payload.delete()
        }
    }

    @Test
    fun malformedKotlinIsHeldDuringTepeuReview() {
        val payload = File.createTempFile("autopilot", ".kt").apply { writeText("package broken { ") }
        try {
            val session = WorkflowSession("test", WorkflowStage.TEPEU_REVIEW_1)
            val result = orchestrator.evaluatePayload(session, payload)
            assertFalse(result.advanced)
            assertEquals(WorkflowStage.TEPEU_REVIEW_1, result.session.currentStage)
            assertTrue(result.validation.startsWith("Held for Tepeu review"))
        } finally {
            payload.delete()
        }
    }
}
