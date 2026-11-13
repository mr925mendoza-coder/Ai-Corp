package com.aicorp.studio.capture.pipeline

import com.aicorp.studio.capture.handoff.ExternalAgent

enum class PipelineTaskStatus { PENDING, IN_PROGRESS, AWAITING_REVIEW, COMPLETED, FAILED }

enum class TaskKind {
    /** Normal task dispatched to an agent. */
    DISPATCH,

    /**
     * The conditional Sift route begins with a Claude handoff. A closed/no-return
     * OS boundary opens Gemini then Muse. The route is a pipeline step; Claude is
     * not a normal executor persona.
     */
    SIFT,
}

data class PipelineTask(
    val id: String,
    val title: String,
    val assignedAgent: ExternalAgent?,
    val description: String,
    val status: PipelineTaskStatus = PipelineTaskStatus.PENDING,
    val targetFiles: List<String> = emptyList(),
    val kind: TaskKind = TaskKind.DISPATCH,
)

/**
 * Ordered task chain with guarded transitions.
 *
 * FIX (defect 8): the draft's advanceToNextTask marked the current task
 * COMPLETED unconditionally — including FAILED tasks — and indexed past the
 * end unsafely. Here:
 *  - advance is only legal from IN_PROGRESS; anything else is a no-op null.
 *  - FAILED is terminal for advance; a failed task must be retried or replaced
 *    explicitly, never silently completed.
 *  - advancing past the last task returns null safely.
 */
class MultiAgentPipeline(
    val pipelineId: String,
    val projectName: String,
    initialTasks: List<PipelineTask>,
) {
    private val _tasks = initialTasks.toMutableList()

    /** Snapshot of the real task list — UIs render this, never sample data. */
    val tasks: List<PipelineTask> get() = _tasks.toList()

    var currentIndex: Int = 0
        private set

    val currentTask: PipelineTask? get() = _tasks.getOrNull(currentIndex)

    /** Activates the first PENDING task. Returns it, or null if none can start. */
    fun start(): PipelineTask? {
        if (currentTask?.status == PipelineTaskStatus.IN_PROGRESS) return currentTask
        val idx = _tasks.indexOfFirst { it.status == PipelineTaskStatus.PENDING }
        if (idx == -1) return null
        currentIndex = idx
        _tasks[idx] = _tasks[idx].copy(status = PipelineTaskStatus.IN_PROGRESS)
        return _tasks[idx]
    }

    /**
     * Marks the current IN_PROGRESS task COMPLETED and activates the next
     * PENDING task. Returns the newly active task, or null when the pipeline
     * is finished or the current task is not IN_PROGRESS.
     */
    fun advanceToNextTask(): PipelineTask? {
        val current = currentTask ?: return null
        if (current.status != PipelineTaskStatus.IN_PROGRESS) return null
        _tasks[currentIndex] = current.copy(status = PipelineTaskStatus.COMPLETED)
        val nextIdx = _tasks.indexOfFirst { it.status == PipelineTaskStatus.PENDING }
        if (nextIdx == -1) {
            currentIndex = _tasks.size // parked past the end; currentTask reads null safely
            return null
        }
        currentIndex = nextIdx
        _tasks[nextIdx] = _tasks[nextIdx].copy(status = PipelineTaskStatus.IN_PROGRESS)
        return _tasks[nextIdx]
    }

    /** Marks the current IN_PROGRESS task FAILED. FAILED never advances to COMPLETED. */
    fun failCurrentTask(): PipelineTask? {
        val current = currentTask ?: return null
        if (current.status != PipelineTaskStatus.IN_PROGRESS) return null
        _tasks[currentIndex] = current.copy(status = PipelineTaskStatus.FAILED)
        return _tasks[currentIndex]
    }

    fun getProgressPercentage(): Float {
        if (_tasks.isEmpty()) return 0f
        val completed = _tasks.count { it.status == PipelineTaskStatus.COMPLETED }
        return completed.toFloat() / _tasks.size.toFloat()
    }
}

/** The v1.8 river: one Gemini intake precedes architecture and milling. */
fun correctedPipelineTasks(): List<PipelineTask> = listOf(
    PipelineTask("intake", "Gemini — Intake", ExternalAgent.GEMINI, "Frame the raw idea into a structured brief: goal, components, references, constraints, and open questions with proposed defaults."),
    PipelineTask("architect", "ChatGPT — Architect", ExternalAgent.CHATGPT, "Turn the raw idea into an executable architecture."),
    PipelineTask("mill-gemini", "Gemini — Mill", ExternalAgent.GEMINI, "Mill the architecture into a concrete implementation."),
    PipelineTask("mill-muse", "Muse — Mill", ExternalAgent.MUSE, "Refine the milled implementation before sift."),
    PipelineTask("sift", "Sift Floodgate 2", null, "Run the conditional Claude attempt or Gemini then Muse route.", kind = TaskKind.SIFT),
    PipelineTask("check", "Muse — Check", ExternalAgent.MUSE, "Check the sifted implementation before build."),
    PipelineTask("builder", "Manus — Builder", ExternalAgent.MANUS, "Build, package, and report exact evidence."),
    PipelineTask("finished", "Finished Product Floodgate 4 / shelf", null, "Validate and place the finished product on the shelf."),
)
