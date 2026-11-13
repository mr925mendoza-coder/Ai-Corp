package com.aicorp.studio.autopilot

import android.content.Context
import com.aicorp.studio.capture.pipeline.WorkflowOrchestrator
import com.aicorp.studio.capture.pipeline.WorkflowSession
import com.aicorp.studio.capture.pipeline.WorkflowStage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Runs your 19 WorkflowStages through the accessibility drivers.
 * Reuses your WorkflowOrchestrator for stage order and Tepeu review holds.
 * Does not modify any existing file. Runs live in filesDir/autopilot/<session>/,
 * outside filesDir/project, so PonyX's file-picking is not affected.
 */
data class AutopilotConfig(
    val maxSteps: Int = 25,              // cumulative hard cap across start/resume for one session
    val retries: Int = 1,                // extra attempts per agent stage before pausing
    val minReplyChars: Int = 40,         // shorter replies are treated as failed
)

data class AutopilotStatus(
    val running: Boolean = false,
    val stage: WorkflowStage = WorkflowStage.INITIATE,
    val message: String = "Idle",
    val pausedReason: String? = null,    // non-null = waiting for you
    val sessionId: String = "—",
    val stepsUsed: Int = 0,
)

class AutopilotRunner private constructor(context: Context, private val config: AutopilotConfig) {

    companion object {
        @Volatile private var instance: AutopilotRunner? = null
        fun get(context: Context, config: AutopilotConfig = AutopilotConfig()): AutopilotRunner =
            instance ?: synchronized(this) {
                instance ?: AutopilotRunner(context.applicationContext, config).also { instance = it }
            }
    }

    private val orchestrator = WorkflowOrchestrator()
    private val root = File(context.filesDir, "autopilot").apply { mkdirs() }
    private val stateFile = File(root, "current.json")
    private val busy = Mutex()
    private val _status = MutableStateFlow(AutopilotStatus())
    val status: StateFlow<AutopilotStatus> = _status.asStateFlow()

    // ---------- public API ----------

    fun hasUnfinishedSession(): Boolean = load()?.finished == false

    /** Big Stop button. The current agent step aborts and the run pauses, resumable. */
    fun stop() = AgentBridge.stop()

    suspend fun start(idea: String) {
        if (!busy.tryLock()) return
        try {
            AgentBridge.resetStop()
            val id = "run_${System.currentTimeMillis()}"
            val dir = File(root, id).apply { mkdirs() }
            val seed = File(dir, "00_INITIATE.md").apply { writeText(idea) }
            val state = RunState(id, idea, WorkflowStage.INITIATE, seed.path, emptyList())
            save(state)
            loop(state)
        } finally { busy.unlock() }
    }

    /** Continue a paused or Android-blocked stage; no commander approval is requested. */
    suspend fun resume() {
        if (!busy.tryLock()) return
        try {
            AgentBridge.resetStop()
            val state = load()?.takeIf { !it.finished } ?: return
            loop(state)
        } finally { busy.unlock() }
    }

    // ---------- the loop ----------

    private suspend fun loop(state: RunState) {
        while (state.stage != WorkflowStage.FINISHED_SHELF) {
            if (AgentBridge.isStopRequested()) return pause(state, "Stopped by you")
            if (state.stepsUsed >= config.maxSteps) return pause(state, "Step cap (${config.maxSteps}) reached")
            state.stepsUsed++
            val stage = state.stage
            report(state, running = true, message = "Stage ${stage.ordinal + 1} of ${WorkflowStage.entries.size}: ${stage.name}", steps = state.stepsUsed)

            when {
                stage == WorkflowStage.INITIATE -> advance(state, "Started")
                stage.name.startsWith("TEPEU_REVIEW") -> if (!reviewStage(state)) return
                else -> if (!agentStage(state)) return
            }
        }
        // Finished: put the end product somewhere obvious for your existing Export step.
        val final = File(File(root, state.sessionId), "FINAL_OUTPUT.md")
        File(state.payloadPath).copyTo(final, overwrite = true)
        state.finished = true
        save(state)
        _status.value = AutopilotStatus(false, WorkflowStage.FINISHED_SHELF,
            "Finished. Text output saved to ${final.path}; agent-generated binary files still require export/share.", null, state.sessionId, state.stepsUsed)
    }

    /** Tepeu review = a smoke check. Findings automatically route work back for correction. */
    private fun reviewStage(state: RunState): Boolean {
        val file = File(state.payloadPath)
        val eval = orchestrator.evaluatePayload(
            WorkflowSession(state.sessionId, state.stage, state.payloadPath, state.history), file)
        state.history = eval.session.history
        if (!eval.advanced) {
            val reworkStage = orchestrator.getReworkStage(state.stage)
                ?: run { pause(state, "Unroutable fleet finding: ${eval.validation}"); return false }
            state.history = (state.history + "Automatic rework routed to $reworkStage: ${eval.validation}").takeLast(100)
            state.stage = reworkStage
            save(state)
            return true
        }
        state.stage = eval.session.currentStage
        save(state)
        return true
    }

    private suspend fun agentStage(state: RunState): Boolean {
        val stage = state.stage
        val agent = agentFor(stage) ?: run { advance(state, "No agent for $stage"); return true }

        val prompt = buildPrompt(state, File(state.payloadPath).readText())
        var reply: AgentReply? = null
        var lastError = ""
        var attempt = 0
        while (attempt <= config.retries && reply == null) {
            report(state, true, "${agent.name} working (attempt ${attempt + 1})…")
            val result = AgentBridge.run(agent, prompt)
            val err = result.exceptionOrNull()
            if (err is AgentStopped) { pause(state, "Stopped by you"); return false }
            val r = result.getOrNull()
            when {
                err != null -> lastError = err.message ?: "failed"
                r == null -> lastError = "no reply"
                r.text.length < config.minReplyChars -> lastError = "Reply was empty or too short"
                !r.anchorFound -> lastError = "Could not isolate the reply from the chat"
                else -> reply = r
            }
            attempt++
        }
        val good = reply ?: run { pause(state, "${agent.name} failed: $lastError"); return false }

        val out = File(File(root, state.sessionId), "%02d_%s.md".format(stage.ordinal, stage.name))
        out.writeText(good.text)
        state.payloadPath = out.path
        advance(state, "${agent.name} done at $stage")
        return true
    }

    // ---------- stage plan ----------

    private fun agentFor(stage: WorkflowStage): AgentId? = when (stage) {
        WorkflowStage.GPT_ARCHITECT, WorkflowStage.GPT_SECONDARY -> AgentId.CHATGPT
        WorkflowStage.GEMINI_MILL_1, WorkflowStage.GEMINI_MILL_2, WorkflowStage.GEMINI_MILL_3 -> AgentId.GEMINI
        WorkflowStage.MUSE_REFINE_1, WorkflowStage.MUSE_REFINE_2, WorkflowStage.MUSE_REFINE_3 -> AgentId.MUSE
        WorkflowStage.MANUS_BUILD -> AgentId.MANUS
        else -> null
    }

    private fun instructionFor(stage: WorkflowStage): String = when (stage) {
        WorkflowStage.GPT_ARCHITECT ->
            "You are the Architect. Turn the raw idea below into an executable architecture: goal, components, module/file layout, data flow, constraints, and open questions with proposed defaults."
        WorkflowStage.GPT_SECONDARY ->
            "You are the Secondary Architect. Review the current work for structural problems, missing pieces, and risks. Return a corrected, complete version."
        WorkflowStage.GEMINI_MILL_1, WorkflowStage.GEMINI_MILL_2, WorkflowStage.GEMINI_MILL_3 ->
            "You are the Mill. Turn the current work into a concrete, complete implementation. Output the full result, not a summary."
        WorkflowStage.MUSE_REFINE_1, WorkflowStage.MUSE_REFINE_2, WorkflowStage.MUSE_REFINE_3 ->
            "You are the Refiner. Improve and tighten the current work: fix gaps and inconsistencies, keep what works. Return the full updated version."
        WorkflowStage.MANUS_BUILD ->
            "You are the Builder. Build and package the current work. Report exact evidence of what was built and any errors."
        else -> ""
    }

    private fun buildPrompt(state: RunState, payload: String): String = buildString {
        appendLine("[AI Corp Autopilot - ${state.stage.name} - stage ${state.stage.ordinal + 1} of ${WorkflowStage.entries.size}]")
        appendLine(instructionFor(state.stage))
        appendLine()
        if (state.stage == WorkflowStage.GPT_ARCHITECT) {
            appendLine("--- RAW IDEA ---")
        } else {
            appendLine("--- ORIGINAL IDEA ---"); appendLine(state.idea); appendLine()
            appendLine("--- RECENT FLEET FINDINGS ---")
            state.history.takeLast(8).forEach { appendLine(it) }
            appendLine()
            appendLine("--- CURRENT WORK ---")
        }
        append(payload)
    }

    // ---------- state ----------

    private fun advance(state: RunState, note: String) {
        val next = orchestrator.getNextStage(state.stage)
        state.history = (state.history + "$note -> $next").takeLast(100)
        state.stage = next
        save(state)
    }

    private fun pause(state: RunState, reason: String) {
        save(state)
        _status.value = AutopilotStatus(false, state.stage, "Paused", reason, state.sessionId, state.stepsUsed)
    }

    private fun report(state: RunState, running: Boolean, message: String, steps: Int = _status.value.stepsUsed) {
        _status.value = AutopilotStatus(running, state.stage, message, null, state.sessionId, steps)
    }

    private class RunState(
        val sessionId: String,
        val idea: String,
        var stage: WorkflowStage,
        var payloadPath: String,
        var history: List<String>,
        var stepsUsed: Int = 0,
        var finished: Boolean = false,
    )

    private fun save(s: RunState) {
        val tmp = File(root, "current.json.tmp")
        tmp.writeText(JSONObject()
            .put("sessionId", s.sessionId).put("idea", s.idea).put("stage", s.stage.name)
            .put("payloadPath", s.payloadPath).put("history", JSONArray(s.history))
            .put("stepsUsed", s.stepsUsed)
            .put("finished", s.finished).toString())
        tmp.renameTo(stateFile)
    }

    private fun load(): RunState? = runCatching {
        val j = JSONObject(stateFile.readText())
        RunState(
            j.getString("sessionId"), j.getString("idea"),
            WorkflowStage.valueOf(j.getString("stage")), j.getString("payloadPath"),
            j.getJSONArray("history").let { a -> List(a.length()) { a.getString(it) } },
            stepsUsed = j.optInt("stepsUsed", 0),
            finished = j.optBoolean("finished", false),
        )
    }.getOrNull()
}
