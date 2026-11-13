package com.aicorp.studio.capture.handoff

import android.content.Context
import android.content.Intent
import android.util.Log
import com.aicorp.studio.capture.router.AgentProfileRouter
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.security.MessageDigest
import java.util.UUID

/**
 * Packages project files + agent-framed instructions into a [HandoffEnvelope]
 * and launches the share sheet. The [onDispatched] callback is how the caller
 * records the pending handoff (HandoffViewModel.registerPendingHandoff) —
 * the dispatcher itself holds no state.
 */
object HandoffOutboundDispatcher {
    private const val TAG = "OutboundDispatcher"
    private val json = Json { ignoreUnknownKeys = true; prettyPrint = false }

    fun dispatchTask(
        context: Context,
        projectRoot: File,
        targetAgent: ExternalAgent,
        taskTitle: String,
        taskDescription: String,
        selectedFiles: List<File>,
        customInstructions: String? = null,
        missionId: String? = null,
        onDispatched: (HandoffTask, HandoffEnvelope) -> Unit = { _, _ -> },
    ) {
        val sessionId = missionId?.takeIf { it.isNotBlank() } ?: "sess_${UUID.randomUUID().toString().take(8)}"
        val taskId = "task_${UUID.randomUUID()}"
        val dispatchedAt = System.currentTimeMillis()
        val expiresAt = dispatchedAt + RETURN_TTL_MS
        val dispatchEpoch = dispatchedAt
        val station = targetAgent.displayName.lowercase().replace(" ", "_")
        val returnFile = ".ai-governance/inbox/$station/${taskId.replace(Regex("[^A-Za-z0-9_-]"), "_")}.return.json"
        val returnAddress = ReturnAddress(taskId, "Ai Corp Studio", targetAgent.displayName, returnFile, dispatchedAt, expiresAt, dispatchEpoch)

        val packagedFiles = mutableListOf<ModifiedFile>()
        val hashes = mutableMapOf<String, String>()
        for (file in selectedFiles) {
            try {
                val relativePath = runCatching { file.relativeTo(projectRoot).path }
                    .getOrElse { "attachments/${file.name}" }
                val isImage = file.extension.lowercase() in setOf("jpg", "jpeg", "png")
                val content = if (isImage) {
                    val mime = if (file.extension.lowercase() == "png") "image/png" else "image/jpeg"
                    "data:$mime;base64,${android.util.Base64.encodeToString(file.readBytes(), android.util.Base64.NO_WRAP)}"
                } else {
                    file.readText(Charsets.UTF_8)
                }
                packagedFiles += ModifiedFile(
                    path = relativePath,
                    language = mapExtensionToLanguage(file.extension.lowercase()),
                    content = content,
                )
                hashes[relativePath] = sha256(content)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to package file: ${file.absolutePath}", e)
            }
        }

        val enriched = AgentProfileRouter.enrichPromptWithProfile(targetAgent, taskDescription)
        val envelope = HandoffEnvelope(
            sessionId = sessionId,
            task = HandoffTaskMeta(id = taskId, title = taskTitle, status = "in_progress"),
            source = "Ai Corp Studio via Tepeu / PonyX Courier",
            target = targetAgent.displayName,
            returnAddress = returnAddress,
            carrier = ExternalAgent.PONYX.displayName,
            payload = HandoffPayload(
                contextSummary = enriched,
                filesModified = packagedFiles,
                nextPromptHint = customInstructions
                    ?: "Complete the task and return the modified files wrapped in the json-handoff envelope.",
                sourceFileHashes = hashes,
            ),
        )
        val task = HandoffTask(
            id = taskId,
            missionId = sessionId,
            targetAgent = targetAgent,
            title = taskTitle,
            description = taskDescription,
            timestamp = dispatchedAt,
            contextReferences = listOfNotNull(missionId?.let { "tepeu-session:$it" }) + packagedFiles.map { it.path },
            visualInputReferences = packagedFiles.filter { it.content.startsWith("data:image/") }.map { it.path },
            returnFile = returnFile,
            dispatchEpoch = dispatchEpoch,
            expiresAt = expiresAt,
            returnAddress = returnAddress,
            carrier = ExternalAgent.PONYX,
        )
        onDispatched(task, envelope)

        val shareIntent = buildShareIntent(targetAgent, envelope)
        val routed = knownLaneIntent(targetAgent, shareIntent)
        val launch = if (routed.resolveActivity(context.packageManager) != null) routed else Intent.createChooser(shareIntent, "Send Handoff to ${targetAgent.displayName}")
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(launch)
    }

    private fun knownLaneIntent(target: ExternalAgent, share: Intent): Intent {
        val packageName = when (target) {
            ExternalAgent.CHATGPT -> "com.openai.chatgpt"
            ExternalAgent.GEMINI -> "com.google.android.apps.bard"
            ExternalAgent.MUSE, ExternalAgent.MANUS, ExternalAgent.CLAUDE, ExternalAgent.PONYX -> null
        }
        return share.apply { if (packageName != null) setPackage(packageName) }
    }

    private fun buildShareIntent(targetAgent: ExternalAgent, envelope: HandoffEnvelope): Intent {
        val serializedJson = json.encodeToString(envelope)
        val formattedBody = buildHumanAndMachineText(targetAgent, envelope, serializedJson)
        return Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "[${envelope.task.id}] ${envelope.task.title}")
            putExtra(HandoffIntentUtils.EXTRA_HANDOFF_JSON, serializedJson)
            putExtra(Intent.EXTRA_TEXT, formattedBody)
        }
    }

    private fun buildHumanAndMachineText(
        targetAgent: ExternalAgent,
        envelope: HandoffEnvelope,
        jsonPayload: String,
    ): String {
        val fileTree = envelope.payload.filesModified.joinToString("\n") { file ->
            "--- START FILE: ${file.path} ---\n${file.content}\n--- END FILE ---"
        }
        return """
            |[@${targetAgent.displayName.uppercase()}] ASSIGNMENT
            |CARRIER: Tepeu courier capability (${envelope.carrier}) — this is Tepeu's courier role, not a separate agent identity.
            |Task: ${envelope.task.id} - ${envelope.task.title}
            |Description: ${envelope.payload.contextSummary}
            |
            |INCLUDED SOURCE FILES:
            |$fileTree
            |
            |DIRECTIVE:
            |${envelope.payload.nextPromptHint}
            |
            |RETURN STEP (required): When finished, write the return to `${envelope.returnAddress?.returnFile}` with task ID `${envelope.task.id}`, then use the other app's Share action to share that response/file back to **AI CORP**. Do not leave the result only in your chat; the studio cannot read another app's private conversation automatically.
            |
            |IMPORTANT: Return updated files wrapped strictly inside this metadata block:
            |
            |```json-handoff
            |$jsonPayload
            |```
        """.trimMargin()
    }

    private fun sha256(text: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(text.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    private fun mapExtensionToLanguage(extension: String): String = when (extension) {
        "kt", "kts" -> "kotlin"
        "java" -> "java"
        "scad" -> "openscad"
        "js", "ts" -> "javascript"
        "json" -> "json"
        "xml" -> "xml"
        "py" -> "python"
        "md" -> "markdown"
        else -> "text"
    }

    private const val RETURN_TTL_MS = 24L * 60L * 60L * 1000L
}
