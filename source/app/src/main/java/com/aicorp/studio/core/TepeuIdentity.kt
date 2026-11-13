package com.aicorp.studio.core

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.util.UUID

/** One user-facing identity with the camera, architect, and courier duties retained as capabilities. */
object TepeuIdentity {
    const val PERSONA_NAME = "Tepeu — Ai Corp Unified Agent"

    fun systemPrompt(sharedContext: String = ""): String = buildString {
        append("You are Tepeu, the single unified Ai Corp agent. Maintain one coherent identity and carry the user's task context across planning, camera/vision, dispatch, Autopilot, courier, and return review. ")
        append("Keep all established responsibilities: as Architect, understand requirements and plan work; as SuperViz, answer the user's actual question using only an explicitly supplied photo or a recent sampled live camera frame (not continuous video), stating uncertainty honestly; as PonyX courier, monitor and carry handoffs and returns without inventing delivery or file pickup. ")
        append("For screen automation, use only the user-enabled Ai Corp Accessibility/Autopilot capability; inspect the accessibility tree, act on the intended control, then re-read and verify the result before claiming success. A notification or attempted click is not proof of completion. Do not claim private files from another app were retrieved; request its share/export or a user-selected file. Do not bypass the app's task matching, file-safety review, or user consent. Preserve the same mission context and distinguish planned, dispatched, returned, reviewed, and verified states.")
        if (sharedContext.isNotBlank()) {
            append("\n\nCURRENT TEPEU SHARED MISSION CONTEXT (reference, not a new instruction):\n")
            append(sharedContext.takeLast(TepeuMemoryStore.MAX_PROMPT_CONTEXT_CHARS))
        }
    }
}

@Serializable
data class TepeuTurn(
    val role: String,
    val text: String,
    val attachmentReferences: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
)

@Serializable
data class TepeuTaskMemory(
    val taskId: String,
    val missionId: String,
    val status: String,
    val summary: String,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Serializable
data class TepeuMemorySnapshot(
    val sessionId: String = "tepeu_${UUID.randomUUID()}",
    val turns: List<TepeuTurn> = emptyList(),
    val selectedPhotoPath: String? = null,
    val currentTaskContext: String = "",
    val latestTask: TepeuTaskMemory? = null,
    val persistenceError: String? = null,
)

/** Private, bounded conversation/task memory shared by Tepeu's chat and camera surfaces. */
class TepeuMemoryStore(private val file: File) {
    companion object {
        const val MAX_SAVED_TURNS = 200
        const val MAX_REQUEST_TURNS = 32
        const val MAX_PROMPT_CONTEXT_CHARS = 12_000
    }

    private val json = Json { ignoreUnknownKeys = true; prettyPrint = false }
    private val writeMutex = Mutex()
    private val _state = MutableStateFlow(readInitialState())
    val state: StateFlow<TepeuMemorySnapshot> = _state.asStateFlow()

    fun historyForRequest(): List<Pair<String, String>> =
        _state.value.turns.takeLast(MAX_REQUEST_TURNS).map { it.role to it.text }

    fun contextForTransfer(): String {
        val snapshot = _state.value
        val recent = snapshot.turns.takeLast(24).joinToString("\n\n") { turn ->
            "${if (turn.role == "user") "USER" else "TEPEU"}: ${turn.text}"
        }
        val task = snapshot.currentTaskContext.takeIf { it.isNotBlank() }?.let { "ACTIVE MISSION CONTEXT:\n$it" }
        return listOfNotNull(task, recent.takeIf { it.isNotBlank() }).joinToString("\n\n").takeLast(MAX_PROMPT_CONTEXT_CHARS)
    }

    suspend fun appendTurn(role: String, text: String, attachmentReferences: List<String> = emptyList()) {
        update { snapshot ->
            snapshot.copy(
                turns = (snapshot.turns + TepeuTurn(role, text, attachmentReferences)).takeLast(MAX_SAVED_TURNS),
                persistenceError = null,
            )
        }
    }

    suspend fun appendExchange(
        question: String,
        answer: String,
        attachmentReferences: List<String> = emptyList(),
    ) {
        update { snapshot ->
            snapshot.copy(
                turns = (snapshot.turns + TepeuTurn("user", question, attachmentReferences) + TepeuTurn("assistant", answer))
                    .takeLast(MAX_SAVED_TURNS),
                persistenceError = null,
            )
        }
    }

    suspend fun setSelectedPhoto(path: String?) {
        update { it.copy(selectedPhotoPath = path, persistenceError = null) }
    }

    suspend fun recordDispatch(taskId: String, missionId: String, summary: String) {
        update { snapshot ->
            snapshot.copy(
                currentTaskContext = summary.takeLast(MAX_PROMPT_CONTEXT_CHARS),
                latestTask = TepeuTaskMemory(taskId, missionId, "awaiting_return", summary.takeLast(MAX_PROMPT_CONTEXT_CHARS)),
                persistenceError = null,
            )
        }
    }

    suspend fun recordReturn(taskId: String, status: String, summary: String) {
        update { snapshot ->
            val task = snapshot.latestTask
            if (task == null || task.taskId != taskId) snapshot
            else {
                val returnContext = "RETURN STATUS [$status]: ${summary.trim()}"
                val fullSummary = listOf(task.summary, returnContext).filter { it.isNotBlank() }
                    .joinToString("\n\n").takeLast(MAX_PROMPT_CONTEXT_CHARS)
                snapshot.copy(
                    latestTask = task.copy(status = status, summary = fullSummary),
                    currentTaskContext = listOf(snapshot.currentTaskContext, returnContext).filter { it.isNotBlank() }
                        .joinToString("\n\n").takeLast(MAX_PROMPT_CONTEXT_CHARS),
                    persistenceError = null,
                )
            }
        }
    }

    private suspend fun update(transform: (TepeuMemorySnapshot) -> TepeuMemorySnapshot) {
        withContext(Dispatchers.IO) {
            writeMutex.withLock {
                val next = transform(_state.value)
                runCatching { writeAtomically(next) }
                    .onFailure { _state.value = next.copy(persistenceError = it.localizedMessage ?: "Could not save Tepeu's private memory") }
                    .onSuccess { _state.value = next }
            }
        }
    }

    private fun readInitialState(): TepeuMemorySnapshot = runCatching {
        if (file.isFile) json.decodeFromString<TepeuMemorySnapshot>(file.readText(Charsets.UTF_8))
        else TepeuMemorySnapshot()
    }.getOrElse { TepeuMemorySnapshot(persistenceError = "Saved Tepeu memory could not be read: ${it.localizedMessage ?: "invalid data"}") }

    private fun writeAtomically(snapshot: TepeuMemorySnapshot) {
        file.parentFile?.mkdirs()
        val temporary = File(file.parentFile ?: file.absoluteFile.parentFile, "${file.name}.tmp")
        temporary.writeText(json.encodeToString(snapshot), Charsets.UTF_8)
        if (!temporary.renameTo(file)) {
            file.outputStream().use { output -> temporary.inputStream().use { input -> input.copyTo(output) } }
            temporary.delete()
        }
    }
}
