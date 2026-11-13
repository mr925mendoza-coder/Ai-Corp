package com.aicorp.studio.workspace

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MissionTaskStatesTest {
    @Test
    fun exposesTheRequiredTenStates() {
        assertEquals(
            setOf("CREATED", "READY", "DISPATCHED", "SUBMITTED", "PROCESSING", "COMPLETED", "RETRIEVED", "INTEGRATED", "FAILED", "REQUIRES_ATTENTION"),
            MissionTaskStates.all,
        )
    }

    @Test
    fun allowsForwardLifecycleAndExplicitRecoveryOnly() {
        assertTrue(MissionTaskStates.canTransition("DISPATCHED", "SUBMITTED"))
        assertTrue(MissionTaskStates.canTransition("SUBMITTED", "PROCESSING"))
        assertTrue(MissionTaskStates.canTransition("COMPLETED", "RETRIEVED"))
        assertTrue(MissionTaskStates.canTransition("RETRIEVED", "INTEGRATED"))
        assertTrue(MissionTaskStates.canTransition("FAILED", "READY"))
        assertFalse(MissionTaskStates.canTransition("DISPATCHED", "INTEGRATED"))
        assertFalse(MissionTaskStates.canTransition("INTEGRATED", "PROCESSING"))
    }
}
