package com.aicorp.studio.capture.pipeline

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class AutopilotReworkRoutingTest {
    private val orchestrator = WorkflowOrchestrator()

    @Test
    fun everyTepeuReviewReturnsToItsProducingAgent() {
        val expected = mapOf(
            WorkflowStage.TEPEU_REVIEW_1 to WorkflowStage.GPT_ARCHITECT,
            WorkflowStage.TEPEU_REVIEW_2 to WorkflowStage.GEMINI_MILL_1,
            WorkflowStage.TEPEU_REVIEW_3 to WorkflowStage.MUSE_REFINE_1,
            WorkflowStage.TEPEU_REVIEW_4 to WorkflowStage.GEMINI_MILL_2,
            WorkflowStage.TEPEU_REVIEW_5 to WorkflowStage.MUSE_REFINE_2,
            WorkflowStage.TEPEU_REVIEW_6 to WorkflowStage.GPT_SECONDARY,
            WorkflowStage.TEPEU_REVIEW_7 to WorkflowStage.GEMINI_MILL_3,
            WorkflowStage.TEPEU_REVIEW_8 to WorkflowStage.MUSE_REFINE_3,
        )
        expected.forEach { (review, stage) -> assertEquals(stage, orchestrator.getReworkStage(review)) }
        assertEquals(8, WorkflowStage.entries.count { it.name.startsWith("TEPEU_REVIEW") })
        assertNull(orchestrator.getReworkStage(WorkflowStage.MANUS_BUILD))
        assertNotNull(orchestrator.getReworkStage(WorkflowStage.TEPEU_REVIEW_1))
    }
}
