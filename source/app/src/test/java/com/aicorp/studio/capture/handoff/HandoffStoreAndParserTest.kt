package com.aicorp.studio.capture.handoff

import kotlinx.coroutines.runBlocking
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotNull
import org.junit.Test
import java.nio.file.Files

class HandoffStoreAndParserTest {
    @Test
    fun pendingStateSurvivesStoreRecreationAndClears() = runBlocking {
        val directory = Files.createTempDirectory("aicorp-state-test").toFile()
        try {
            val task = HandoffTask(id = "task_test_1", targetAgent = ExternalAgent.GEMINI, title = "Test", description = "Persist me")
            FilePendingHandoffStore(directory).savePending(task)
            assertEquals(task, FilePendingHandoffStore(directory).pending())
            FilePendingHandoffStore(directory).clearPending()
            assertNull(FilePendingHandoffStore(directory).pending())
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun parserReadsValidJsonHandoffBlock() {
        val envelope = sampleEnvelope()
        val encoded = Json.encodeToString(envelope)
        val parsed = HandoffIntentParser.extractEnvelopeFromText("agent response\n```json-handoff\n$encoded\n```")
        assertEquals(envelope, parsed)
    }

    @Test
    fun parserRejectsMalformedOrMissingEnvelope() {
        assertNull(HandoffIntentParser.extractEnvelopeFromText("ordinary response with no contract"))
        assertNull(HandoffIntentParser.extractEnvelopeFromText("```json-handoff\n{broken}\n```"))
    }

    @Test
    fun parserNormalizesFlatGeminiReturnShape() {
        val raw = """{"taskId":"Task #547","targetId":"AI CORP","source":"Gemini","filesModified":[{"path":"src/Main.kt","content":"fun main() = Unit"}]}"""
        val outcome = HandoffIntentParser.parseWithOutcome("```json-handoff\n$raw\n```")
        assertEquals(HandoffIntentParser.ParseQuality.NORMALIZED, outcome.quality)
        assertNotNull(outcome.envelope)
        assertEquals("Task #547", outcome.envelope?.task?.id)
        assertEquals("AI CORP", outcome.envelope?.target)
        assertEquals("kotlin", outcome.envelope?.payload?.filesModified?.firstOrNull()?.language)
    }

    @Test
    fun approvedImageDataUriIsWrittenAsBinaryAttachment() {
        val directory = Files.createTempDirectory("aicorp-image-test").toFile()
        val bytes = byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0x01, 0x02, 0xFF.toByte())
        try {
            val file = ModifiedFile(
                path = "attachments/schematic.jpg",
                language = "image/jpeg",
                content = "data:image/jpeg;base64,${java.util.Base64.getEncoder().encodeToString(bytes)}",
            )
            val envelope = sampleEnvelope().copy(payload = HandoffPayload(filesModified = listOf(file)))
            val written = HandoffFileWriter.commitHandoffFiles(directory, envelope)
            assertEquals(1, written.size)
            assertArrayEquals(bytes, written.single().readBytes())
        } finally {
            directory.deleteRecursively()
        }
    }

    private fun sampleEnvelope() = HandoffEnvelope(
        sessionId = "session_test",
        task = HandoffTaskMeta(id = "task_test_1", title = "test", status = "returned"),
        source = "Gemini",
        target = "AI CORP",
        payload = HandoffPayload(contextSummary = "result", filesModified = emptyList()),
    )
}
