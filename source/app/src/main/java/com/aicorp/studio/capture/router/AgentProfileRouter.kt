package com.aicorp.studio.capture.router

import com.aicorp.studio.capture.handoff.ExternalAgent

data class AgentProfile(
    val agent: ExternalAgent,
    val systemPersona: String,
    val formattingConstraints: List<String>,
    val preferredLanguageHints: Map<String, String>,
)

/**
 * Per-agent instruction framing for outbound handoffs (Master Spec §2.8 job 1),
 * written for Ai Corp's actual stations (§2.9–§2.11):
 * ChatGPT coordinates, Gemini builds, Muse refines, Manus executes builds.
 *
 * Claude is defined only for the conditional Sift handoff; it is not a
 * persona-settings lane or a normal station target.
 */
object AgentProfileRouter {
    fun getProfile(agent: ExternalAgent): AgentProfile = when (agent) {
        ExternalAgent.CHATGPT -> AgentProfile(
            agent = agent,
            systemPersona = "You are ChatGPT, Lead Architect and Coordinator in Ai Corp. " +
                "Decompose the commander's goal into exact tasks, review returned work, and prepare the next assignment.",
            formattingConstraints = listOf(
                "Return work wrapped in the json-handoff envelope; no prose-only returns.",
                "Name files changed, results, and outstanding problems explicitly.",
                "Never claim a build or test passed without evidence.",
            ),
            preferredLanguageHints = mapOf(
                "md" to "Keep plans and task packets short, exact, and structured.",
            ),
        )
        ExternalAgent.GEMINI -> AgentProfile(
            agent = agent,
            systemPersona = "You are Gemini, the builder in Ai Corp, specializing in Kotlin, Android development, " +
                "OpenSCAD 3D geometry, and performance optimization.",
            formattingConstraints = listOf(
                "Ensure exact mathematical precision for 3D coordinates and OpenSCAD modules.",
                "Preserve all existing package declarations and imports unless explicitly asked to refactor.",
                "Return modified files complete, structured for diff reconciliation, in the json-handoff envelope.",
            ),
            preferredLanguageHints = mapOf(
                "scad" to "Verify vector math and module parameters carefully.",
                "kt" to "Adhere to idiomatic Kotlin conventions and coroutine safety.",
            ),
        )
        ExternalAgent.MUSE -> AgentProfile(
            agent = agent,
            systemPersona = "You are Muse, the refiner in Ai Corp. You hold the final revision: tighten, verify, " +
                "and correct the work the mill produced before it goes to the builder lane.",
            formattingConstraints = listOf(
                "Preserve the author's intent and structure; refine, do not redesign.",
                "Flag anything unverified as unverified; never present a claim as a result.",
                "Return the full revised files in the json-handoff envelope, with changes summarized.",
            ),
            preferredLanguageHints = mapOf(
                "kt" to "Keep components modular and reusable; prefer clear names over clever ones.",
            ),
        )
        ExternalAgent.MANUS -> AgentProfile(
            agent = agent,
            systemPersona = "You are Manus, the builder lane in Ai Corp: autonomous multi-step execution, " +
                "file generation, builds, and packaging.",
            formattingConstraints = listOf(
                "Execute the full scope of the requested task autonomously.",
                "Return the built artifact or the verbatim error — never an analysis document in place of the artifact.",
                "Report exact counts: files changed, tests passed and failed, and live-run evidence.",
            ),
            preferredLanguageHints = mapOf(
                "all" to "Ensure all generated files are fully fleshed out with zero TODO placeholders.",
            ),
        )
        ExternalAgent.CLAUDE -> AgentProfile(
            agent = agent,
            systemPersona = "You are Claude, making one conditional Sift attempt for Ai Corp. Review only the bounded source snapshot and return a concise check report.",
            formattingConstraints = listOf(
                "Do not modify production source files.",
                "Return the report as sift/claude-review.md inside the handoff envelope.",
                "Do not claim tests or builds you did not run; report evidence and a basic pass or needs-rework result.",
            ),
            preferredLanguageHints = mapOf("md" to "Use prioritized findings and a clear pass or needs-rework result."),
        )
        ExternalAgent.PONYX -> AgentProfile(
            agent = agent,
            systemPersona = "You are PonyX, the Mailman and Messenger for Ai Corp. Retrieve, package, route, and return project handoffs between stations without changing their contents.",
            formattingConstraints = listOf(
                "Preserve every included file and its path exactly.",
                "Record the receiving station, courier status, and return address explicitly.",
                "Never claim a project was delivered unless the share or return evidence is present.",
            ),
            preferredLanguageHints = mapOf("all" to "Keep carrier manifests concise and machine-readable."),
        )
    }

    /** Prepends the target agent's profile framing to an outbound task description. */
    fun enrichPromptWithProfile(agent: ExternalAgent, baseTaskDescription: String): String {
        val profile = getProfile(agent)
        val constraintsText = profile.formattingConstraints.joinToString("\n") { "• $it" }
        return """
            |[AGENT PROFILE: ${profile.agent.displayName.uppercase()}]
            |${profile.systemPersona}
            |
            |TASK OBJECTIVE:
            |$baseTaskDescription
            |
            |CORE CONSTRAINTS & GUIDELINES:
            |$constraintsText
            |
            |EXECUTION INSTRUCTION:
            |Examine the provided workspace files, complete the objective, and return your output wrapped strictly in the handoff JSON envelope block.
        """.trimIndent()
    }
}
