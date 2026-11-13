package com.aicorp.studio.capture.pipeline

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AutomationEngineTest {
    @Test fun claudeNoReturnFallsBackWithoutApprovalGate() {
        val state = AutomationEngine().startSift(claudeReturned = false)
        assertEquals("Gemini", state.currentLane)
        assertEquals("claude_no_return_fallback", state.siftAttempt)
        assertTrue(state.audit.any { it.event == "sift_route" && it.detail == "Gemini → Muse" })
    }

    @Test fun correctedRiverStartsWithRawIntakeAndPlacesCheckBeforeBuilder() {
        assertEquals(
            listOf("Gemini — Intake", "ChatGPT — Architect", "Gemini — Mill", "Muse — Mill", "Sift Floodgate 2", "Muse — Check", "Manus — Builder", "Finished Product Floodgate 4 / shelf"),
            correctedPipelineTasks().map { it.title },
        )
        assertEquals("architect", correctedPipelineTasks()[1].id)
    }

    @Test fun floodgateSupportsPassAndRework() {
        val engine = AutomationEngine()
        assertEquals("passed", engine.passFloodgate(1).floodgates.first { it.id == 1 }.status)
        assertEquals("rework", engine.reworkFloodgate(1).floodgates.first { it.id == 1 }.status)
    }
}
