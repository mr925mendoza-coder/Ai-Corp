package com.aicorp.studio.capture.handoff

/**
 * Builds the pipeline-update prompt handed to the coordinator (ChatGPT, the
 * front seat — Master Spec §2.8, §2.11) after a return is accepted, so the
 * next assignment is prepared from what actually happened.
 */
object OrchestratorDispatcher {
    fun buildNextOrchestratorPrompt(envelope: HandoffEnvelope): String {
        val completedTask = envelope.task
        val hint = envelope.payload.nextPromptHint ?: "Proceed to next task in pipeline."
        val modifiedFileList = envelope.payload.filesModified.joinToString("\n") { "- ${it.path} (${it.language})" }
        return """
            |[SYSTEM: AI CORP PIPELINE UPDATE]
            |Task Completed: ${completedTask.id} - ${completedTask.title}
            |Handled By: ${envelope.source}
            |Session ID: ${envelope.sessionId}
            |
            |Modified Files:
            |$modifiedFileList
            |
            |Summary:
            |${envelope.payload.contextSummary}
            |
            |Next Step Directive:
            |$hint
        """.trimIndent()
    }
}
