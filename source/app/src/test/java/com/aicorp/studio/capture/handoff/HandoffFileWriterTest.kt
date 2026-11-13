package com.aicorp.studio.capture.handoff

import java.io.File
import java.security.MessageDigest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class HandoffFileWriterTest {
    @get:Rule val temporary = TemporaryFolder()

    @Test
    fun writesValidFileWithinProject() {
        val root = temporary.newFolder("project")
        val written = HandoffFileWriter.commitHandoffFiles(root, envelope(ModifiedFile("src/hello.kt", content = "package demo")))
        assertEquals(1, written.size)
        assertEquals("package demo", File(root, "src/hello.kt").readText())
    }

    @Test
    fun rejectsTraversalBeforeChangingAnyTarget() {
        val root = temporary.newFolder("project")
        val existing = File(root, "safe.txt").apply { writeText("original") }
        val e = runCatching {
            HandoffFileWriter.commitHandoffFiles(root, envelope(
                ModifiedFile("safe.txt", content = "changed"),
                ModifiedFile("../outside.txt", content = "escape"),
            ))
        }.exceptionOrNull()
        assertTrue(e is java.io.IOException)
        assertEquals("original", existing.readText())
        assertFalse(File(temporary.root, "outside.txt").exists())
    }

    @Test
    fun refusesGovernanceMetadataWrites() {
        val root = temporary.newFolder("project")
        val e = runCatching {
            HandoffFileWriter.commitHandoffFiles(root, envelope(ModifiedFile(".ai-governance/current_state.json", content = "{}")))
        }.exceptionOrNull()
        assertTrue(e is java.io.IOException)
        assertFalse(File(root, ".ai-governance/current_state.json").exists())
    }

    @Test
    fun refusesToOverwriteSourceChangedSinceDispatch() {
        val root = temporary.newFolder("project")
        val source = File(root, "src/hello.kt").apply { parentFile.mkdirs(); writeText("local edit") }
        val expected = sha256("original source")
        val e = runCatching {
            HandoffFileWriter.commitHandoffFiles(
                root,
                envelope(ModifiedFile("src/hello.kt", content = "agent result"), hashes = mapOf("src/hello.kt" to expected)),
            )
        }.exceptionOrNull()
        assertTrue(e is java.io.IOException)
        assertEquals("local edit", source.readText())
    }

    @Test
    fun rollsBackEarlierReplacementWhenLaterTargetIsNotAFile() {
        val root = temporary.newFolder("project")
        val first = File(root, "first.txt").apply { writeText("before") }
        File(root, "blocked").mkdir()
        val e = runCatching {
            HandoffFileWriter.commitHandoffFiles(root, envelope(
                ModifiedFile("first.txt", content = "after"),
                ModifiedFile("blocked", content = "cannot replace a directory"),
            ))
        }.exceptionOrNull()
        assertTrue(e is java.io.IOException)
        assertEquals("before", first.readText())
        assertTrue(File(root, "blocked").isDirectory)
    }

    private fun envelope(vararg files: ModifiedFile, hashes: Map<String, String> = emptyMap()) = HandoffEnvelope(
        sessionId = "test-session",
        task = HandoffTaskMeta(id = "test-task"),
        payload = HandoffPayload(filesModified = files.toList(), sourceFileHashes = hashes),
    )

    private fun sha256(value: String): String = MessageDigest.getInstance("SHA-256")
        .digest(value.toByteArray(Charsets.UTF_8))
        .joinToString("") { "%02x".format(it) }
}
