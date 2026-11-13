package com.aicorp.studio.capture.handoff

import android.content.Intent
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import java.util.UUID

/**
 * Extracts a [HandoffEnvelope] from returned text (share intent, clipboard paste,
 * or imported file).
 *
 * IMPORT FIX (Merlin, against the round-2 tree): the round-2 parser ran one
 * strict decode and returned null on ANY deviation, so a real agent return in
 * a slightly different envelope shape (flat layout, `targetId` instead of
 * `target`, no `payload` wrapper — Gemini's Task #547 return was exactly
 * this) produced the same dead-end error as no return at all. An app built to
 * herd mavericks cannot demand perfect paperwork from mavericks.
 *
 * Now: strict decode first (canonical shape). If that fails, a tolerant
 * normalize pass reads the JSON tree and rebuilds the envelope, forgiving the
 * known shape differences. [parseWithOutcome] reports WHICH path succeeded so
 * the UI can flag normalized returns at review. Plain prose with no JSON
 * still yields [ParseQuality.NONE] — the ViewModel files it raw and flagged
 * rather than rejecting it (the commander's ruling: judgment at review,
 * never a dead end at the door).
 */
object HandoffIntentParser {
    private val json = Json { ignoreUnknownKeys = true }

    enum class ParseQuality { STRICT, NORMALIZED, NONE }

    data class ParseOutcome(val envelope: HandoffEnvelope?, val quality: ParseQuality)

    fun parseIncomingIntent(intent: Intent): HandoffEnvelope? {
        intent.getStringExtra(HandoffIntentUtils.EXTRA_HANDOFF_JSON)?.let { raw ->
            parseWithOutcome(raw).envelope?.let { return it }
        }
        val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT) ?: return null
        return extractEnvelopeFromText(sharedText)
    }

    /** Back-compatible entry point (existing tests call this). */
    fun extractEnvelopeFromText(text: String): HandoffEnvelope? =
        parseWithOutcome(text).envelope

    fun parseWithOutcome(text: String): ParseOutcome {
        val candidates = candidatePayloads(text)
        for (candidate in candidates) {
            decodeStrict(candidate)?.let { return ParseOutcome(it, ParseQuality.STRICT) }
        }
        for (candidate in candidates) {
            normalize(candidate)?.let { return ParseOutcome(it, ParseQuality.NORMALIZED) }
        }
        return ParseOutcome(null, ParseQuality.NONE)
    }

    /** The places an envelope can hide, most explicit first. */
    private fun candidatePayloads(text: String): List<String> {
        val out = mutableListOf<String>()
        extractBlock(text, "```json-handoff", "```")?.let { out += it }
        extractBlock(text, "/* [MULTI_AGENT_HANDOFF_START] */", "/* [MULTI_AGENT_HANDOFF_END] */")
            ?.let { out += it }
        val trimmed = text.trim()
        if (trimmed.startsWith("{")) out += trimmed
        // Widest JSON-looking span embedded in prose.
        val first = text.indexOf('{')
        val last = text.lastIndexOf('}')
        if (first != -1 && last > first) {
            val span = text.substring(first, last + 1)
            if (span !in out) out += span
        }
        return out
    }

    private fun extractBlock(text: String, startMarker: String, endMarker: String): String? {
        val start = text.indexOf(startMarker)
        if (start == -1) return null
        val jsonStart = start + startMarker.length
        val end = text.indexOf(endMarker, jsonStart)
        if (end == -1) return null
        return text.substring(jsonStart, end).trim()
    }

    private fun decodeStrict(raw: String): HandoffEnvelope? =
        try {
            json.decodeFromString<HandoffEnvelope>(raw)
        } catch (e: Exception) {
            null
        }

    /* ---------------- Tolerant normalize pass ---------------- */

    /**
     * Rebuilds an envelope from a JSON tree that deviates from the canonical
     * shape. Returns null when the tree is not JSON, or carries neither a
     * task nor any files (nothing worth calling a return).
     */
    private fun normalize(raw: String): HandoffEnvelope? {
        val root = try {
            json.parseToJsonElement(raw) as? JsonObject
        } catch (e: Exception) {
            null
        } ?: return null

        val taskObj = root["task"] as? JsonObject
        val payloadObj = root["payload"] as? JsonObject

        val filesArray = (payloadObj?.get("filesModified") as? JsonArray)
            ?: (root["filesModified"] as? JsonArray)
        val files = filesArray?.mapNotNull { el ->
            val f = el as? JsonObject ?: return@mapNotNull null
            val path = f.str("path") ?: return@mapNotNull null
            ModifiedFile(
                path = path,
                language = f.str("language") ?: languageForExtension(path),
                content = f.str("content") ?: "",
            )
        } ?: emptyList()

        val taskId = taskObj?.str("id") ?: root.str("taskId") ?: ""
        if (taskId.isBlank() && files.isEmpty()) return null

        return HandoffEnvelope(
            handoffVersion = root.str("handoffVersion") ?: "1.0.0",
            sessionId = root.str("sessionId") ?: "sess-${UUID.randomUUID().toString().take(8)}",
            task = HandoffTaskMeta(
                id = taskId,
                title = taskObj?.str("title") ?: "",
                status = taskObj?.str("status") ?: "completed",
            ),
            source = root.str("source") ?: "",
            target = root.str("target") ?: root.str("targetId") ?: "Ai Corp Studio",
            payload = HandoffPayload(
                contextSummary = payloadObj?.str("contextSummary")
                    ?: root.str("contextSummary")
                    ?: root.str("summary")
                    ?: "",
                filesModified = files,
                nextPromptHint = payloadObj?.str("nextPromptHint") ?: root.str("nextPromptHint"),
            ),
        )
    }

    private fun JsonObject.str(key: String): String? =
        (this[key] as? JsonPrimitive)?.content?.takeIf { it.isNotBlank() }

    private fun languageForExtension(path: String): String =
        when (path.substringAfterLast('.', "").lowercase()) {
            "kt", "kts" -> "kotlin"
            "java" -> "java"
            "scad" -> "openscad"
            "py" -> "python"
            "js" -> "javascript"
            "ts" -> "typescript"
            "json" -> "json"
            "md" -> "markdown"
            "xml" -> "xml"
            "html" -> "html"
            "css" -> "css"
            "sh" -> "shell"
            "txt" -> "text"
            else -> "text"
        }
}
