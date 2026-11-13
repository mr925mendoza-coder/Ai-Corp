package com.aicorp.studio.capture.handoff

import android.content.Intent
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

object HandoffIntentUtils {
    private val json = Json { ignoreUnknownKeys = true; prettyPrint = false }

    const val EXTRA_HANDOFF_JSON = "com.aicorp.studio.EXTRA_HANDOFF_JSON"

    /** Serializes the envelope into an outgoing share intent. */
    fun createShareIntent(envelope: HandoffEnvelope): Intent {
        val jsonString = json.encodeToString(envelope)
        return Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Handoff: ${envelope.task.id} - ${envelope.task.title}")
            putExtra(EXTRA_HANDOFF_JSON, jsonString)
            // Human-readable summary first, full JSON payload in a fenced block for parsers.
            putExtra(Intent.EXTRA_TEXT, buildShareBody(envelope, jsonString))
        }
    }

    // FIX (defect 1): the draft declared this `: Int` while returning a String,
    // which cannot compile. It returns the share body text.
    fun buildShareBody(envelope: HandoffEnvelope, jsonString: String): String {
        return """
            |--- AI CORP HANDOFF ---
            |Task: ${envelope.task.id} (${envelope.task.title})
            |Target: ${envelope.target}
            |
            |${envelope.payload.contextSummary}
            |
            |```json-handoff
            |$jsonString
            |```
        """.trimMargin()
    }
}
