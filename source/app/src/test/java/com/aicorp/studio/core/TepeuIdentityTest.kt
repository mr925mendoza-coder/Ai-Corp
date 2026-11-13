package com.aicorp.studio.core

import java.nio.file.Files
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TepeuIdentityTest {
    @Test
    fun conversationPhotoAndMissionSurviveStoreReload() = runBlocking {
        val folder = Files.createTempDirectory("tepeu-memory-test").toFile()
        try {
            val file = folder.resolve("memory.json")
            val first = TepeuMemoryStore(file)
            val sessionId = first.state.value.sessionId

            first.appendExchange("What is in this picture?", "A sketch is visible.", listOf("/private/superviz-gallery/sketch.jpg"))
            first.setSelectedPhoto("/private/superviz-gallery/sketch.jpg")
            first.recordDispatch("task-42", sessionId, "Build the pictured feature")

            val restored = TepeuMemoryStore(file)
            assertEquals(sessionId, restored.state.value.sessionId)
            assertEquals("/private/superviz-gallery/sketch.jpg", restored.state.value.selectedPhotoPath)
            assertEquals("task-42", restored.state.value.latestTask?.taskId)
            assertEquals("awaiting_return", restored.state.value.latestTask?.status)
            assertEquals("user", restored.historyForRequest().first().first)
            assertTrue(restored.contextForTransfer().contains("What is in this picture?"))

            restored.recordReturn("task-42", "files_committed_and_reviewed", "Return reviewed and committed")
            val afterReturn = TepeuMemoryStore(file)
            assertEquals("files_committed_and_reviewed", afterReturn.state.value.latestTask?.status)
            assertEquals(sessionId, afterReturn.state.value.latestTask?.missionId)
        } finally {
            folder.deleteRecursively()
        }
    }

    @Test
    fun oneIdentityRetainsArchitectVisionAndCourierResponsibilities() {
        assertTrue(TepeuIdentity.PERSONA_NAME.contains("Tepeu"))
        val prompt = TepeuIdentity.systemPrompt()
        assertTrue(prompt.contains("Architect"))
        assertTrue(prompt.contains("camera/vision"))
        assertTrue(prompt.contains("courier"))
        assertTrue(prompt.contains("verify"))
    }
}
