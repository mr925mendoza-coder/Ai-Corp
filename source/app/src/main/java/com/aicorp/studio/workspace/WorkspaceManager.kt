package com.aicorp.studio.workspace

import android.content.Context
import android.net.Uri
import android.os.FileObserver
import androidx.documentfile.provider.DocumentFile
import com.aicorp.studio.capture.handoff.HandoffTask
import com.aicorp.studio.capture.handoff.ReturnAddress
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.io.IOException

@Serializable
data class FloodgateState(val id: Int, val status: String = "open", val note: String = "")

@Serializable
data class StateAuditRecord(val event: String, val timestamp: Long = System.currentTimeMillis(), val detail: String = "")

@Serializable
data class MissionTaskRecord(
    val missionId: String,
    val taskId: String,
    val parentMissionId: String? = null,
    val assignedAgent: String,
    val assignmentInstructions: String,
    val requiredContext: List<String> = emptyList(),
    val visualInputReferences: List<String> = emptyList(),
    val state: String = "CREATED",
    val submissionStatus: String = "not_submitted",
    val submittedAt: Long? = null,
    val completionStatus: String = "not_completed",
    val completedAt: Long? = null,
    val retrievalStatus: String = "not_retrieved",
    val retrievedAt: Long? = null,
    val returnedArtifactReference: String? = null,
    val errorState: String? = null,
    val retryHistory: List<String> = emptyList(),
    val integrationStatus: String = "not_integrated",
    val updatedAt: Long = System.currentTimeMillis(),
)

object MissionTaskStates {
    val all = setOf("CREATED", "READY", "DISPATCHED", "SUBMITTED", "PROCESSING", "COMPLETED", "RETRIEVED", "INTEGRATED", "FAILED", "REQUIRES_ATTENTION")
    private val transitions = mapOf(
        "CREATED" to setOf("READY", "FAILED", "REQUIRES_ATTENTION"),
        "READY" to setOf("DISPATCHED", "FAILED", "REQUIRES_ATTENTION"),
        "DISPATCHED" to setOf("SUBMITTED", "FAILED", "REQUIRES_ATTENTION"),
        "SUBMITTED" to setOf("PROCESSING", "COMPLETED", "FAILED", "REQUIRES_ATTENTION"),
        "PROCESSING" to setOf("COMPLETED", "FAILED", "REQUIRES_ATTENTION"),
        "COMPLETED" to setOf("RETRIEVED", "FAILED", "REQUIRES_ATTENTION"),
        "RETRIEVED" to setOf("INTEGRATED", "FAILED", "REQUIRES_ATTENTION"),
        "FAILED" to setOf("READY", "REQUIRES_ATTENTION"),
        "REQUIRES_ATTENTION" to setOf("PROCESSING", "FAILED", "INTEGRATED"),
        "INTEGRATED" to emptySet(),
    )

    fun canTransition(from: String, to: String): Boolean = from == to || to in transitions[from].orEmpty()
}

@Serializable
data class WorkspaceState(
    val workspaceVersion: Int = 1,
    val stage: String = "idle",
    val currentTaskId: String? = null,
    val pendingHandoff: HandoffTask? = null,
    val tasks: List<MissionTaskRecord> = emptyList(),
    val floodgates: List<FloodgateState> = (1..4).map { FloodgateState(it) },
    val laneStatuses: Map<String, String> = mapOf("ChatGPT" to "app lane", "Gemini" to "app lane", "Muse" to "app lane", "Manus" to "share chooser"),
    val audit: List<StateAuditRecord> = emptyList(),
    val siftRoute: String = "not_started",
    val siftCompleted: Boolean = false,
    val siftCompletionCount: Int = 0,
    val boardEpoch: Long = 0L,
    val openReturn: ReturnAddress? = null,
    val auditInbox: List<String> = emptyList(),
)

/** Single authority for live pipeline state. Room is intentionally not involved. */
class WorkspaceManager(private val context: Context) {
    private val prefs = context.getSharedPreferences("workspace", Context.MODE_PRIVATE)
    private val json = Json { prettyPrint = true; ignoreUnknownKeys = true }
    private var stateLoadError: String? = null
    private val _state = MutableStateFlow(loadInitialState())
    val state: StateFlow<WorkspaceState> = _state.asStateFlow()

    fun selectedTreeUri(): Uri? = prefs.getString(KEY_TREE_URI, null)?.let(Uri::parse)

    @Synchronized
    fun selectWorkspace(uri: Uri): WorkspaceState {
        context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        prefs.edit().putString(KEY_TREE_URI, uri.toString()).apply()
        val root = DocumentFile.fromTreeUri(context, uri) ?: throw IOException("Selected workspace is unavailable")
        val governance = root.findFile(".ai-governance") ?: root.createDirectory(".ai-governance")
            ?: throw IOException("Could not create .ai-governance in the selected workspace")
        GOVERNANCE_DIRS.forEach { name -> governance.findFile(name) ?: governance.createDirectory(name) ?: throw IOException("Could not create governance folder $name") }
        listOf("chatgpt", "gemini", "muse", "manus").forEach { station ->
            listOf("inbox", "outbox").forEach { side ->
                val parent = governance.findFile(side) ?: throw IOException("Missing governance folder $side")
                parent.findFile(station) ?: parent.createDirectory(station) ?: throw IOException("Could not create $side/$station")
            }
        }
        listOf("src", "packs", "dist", "releases").forEach { name -> root.findFile(name) ?: root.createDirectory(name) ?: throw IOException("Could not create workspace folder $name") }
        stateLoadError = null
        val current = readState()
        val next = current.copy(audit = (current.audit + StateAuditRecord("workspace_selected", detail = uri.toString())).takeLast(200))
        saveState(next)
        return next
    }

    fun locationLabel(): String = selectedTreeUri()?.toString() ?: "Private app workspace (until a folder is selected)"

    /** Local mirror of the portable board used when no SAF folder is selected. */
    fun localGovernanceDirectory(): File = File(context.filesDir, "project/.ai-governance").also { root ->
        root.mkdirs()
        GOVERNANCE_DIRS.forEach { File(root, it).mkdirs() }
        listOf("chatgpt", "gemini", "muse", "manus").forEach { station ->
            File(root, "inbox/$station").mkdirs()
            File(root, "outbox/$station").mkdirs()
        }
    }

    /** Watch the governance directory as a return-leg mechanism, never as a UI dashboard. */
    fun startReturnWatch(onBoardChanged: () -> Unit): FileObserver {
        val observer = object : FileObserver(localGovernanceDirectory().path, CREATE or MOVED_TO or CLOSE_WRITE) {
            override fun onEvent(event: Int, path: String?) {
                if (path != null && (path.endsWith(".return.json") || path == "inbox")) onBoardChanged()
            }
        }
        observer.startWatching()
        return observer
    }

    /** Resume sweep: return only the named file for the currently open handoff. */
    fun findNamedReturnFile(): File? {
        val address = state.value.openReturn ?: return null
        val file = File(context.filesDir, "project/${address.returnFile}")
        return file.takeIf { it.isFile }
    }

    /** Record a zombie return record and clear it without creating a commander recovery gate. */
    @Synchronized
    fun expireZombieIfNeeded(now: Long = System.currentTimeMillis()): Boolean {
        val current = readState()
        val address = current.openReturn ?: return false
        if (address.expiresAt > now || findNamedReturnFile() != null) return false
        val note = "expired:${address.taskId}:${address.returnFile}"
        val task = current.tasks.firstOrNull { it.taskId == address.taskId }
        if (task != null && MissionTaskStates.canTransition(task.state, "REQUIRES_ATTENTION")) {
            updateTaskStatus(address.taskId, "REQUIRES_ATTENTION", "return expired; re-entry required")
        }
        saveState(readState().copy(stage = "rework_required", pendingHandoff = null, currentTaskId = null, openReturn = null, auditInbox = (current.auditInbox + note).takeLast(100)))
        return true
    }

    @Synchronized
    fun saveState(next: WorkspaceState) {
        writeState(next.copy(audit = (next.audit + StateAuditRecord("state_saved")).takeLast(200)))
    }

    @Synchronized
    fun updatePending(task: HandoffTask?) {
        val current = readState()
        if (task != null && current.pendingHandoff != null && current.pendingHandoff.id != task.id) {
            throw IllegalStateException("Task ${current.pendingHandoff.id} is still open; refusing to overwrite it with ${task.id}")
        }
        val records = if (task == null) current.tasks else {
            val existing = current.tasks.firstOrNull { it.taskId == task.id }
            if (existing != null && existing.state !in setOf("FAILED", "INTEGRATED")) {
                throw IllegalStateException("Duplicate live task ID: ${task.id}")
            }
            val record = MissionTaskRecord(
                missionId = task.missionId,
                taskId = task.id,
                assignedAgent = task.targetAgent.displayName,
                assignmentInstructions = task.description,
                requiredContext = task.contextReferences,
                visualInputReferences = task.visualInputReferences,
                state = "DISPATCHED",
                submissionStatus = "dispatched",
            )
            (current.tasks.filterNot { it.taskId == task.id } + record).takeLast(500)
        }
        val nextEpoch = if (task == null) current.boardEpoch else maxOf(current.boardEpoch + 1L, task.dispatchEpoch)
        val next = current.copy(
            pendingHandoff = task,
            currentTaskId = task?.id,
            stage = if (task == null) "idle" else "awaiting_return",
            boardEpoch = nextEpoch,
            openReturn = task?.returnAddress,
            tasks = records,
        )
        if (task != null) writeTaskRecord(records.last())
        saveState(next)
    }

    @Synchronized
    fun updateTaskStatus(taskId: String, nextStatus: String, error: String? = null, artifactReference: String? = null) {
        require(nextStatus in MissionTaskStates.all) { "Unknown task state: $nextStatus" }
        val current = readState()
        val record = current.tasks.firstOrNull { it.taskId == taskId }
            ?: throw IllegalStateException("No persisted task record for $taskId")
        require(MissionTaskStates.canTransition(record.state, nextStatus)) {
            "Invalid task transition ${record.state} -> $nextStatus for $taskId"
        }
        val now = System.currentTimeMillis()
        val updated = record.copy(
            state = nextStatus,
            submissionStatus = if (nextStatus == "SUBMITTED") "submitted" else record.submissionStatus,
            submittedAt = if (nextStatus == "SUBMITTED") now else record.submittedAt,
            completionStatus = when (nextStatus) {
                "PROCESSING" -> "processing"
                "COMPLETED" -> "completed"
                "FAILED" -> "failed"
                else -> record.completionStatus
            },
            completedAt = if (nextStatus == "COMPLETED") now else record.completedAt,
            retrievalStatus = if (nextStatus == "RETRIEVED") "retrieved" else record.retrievalStatus,
            retrievedAt = if (nextStatus == "RETRIEVED") now else record.retrievedAt,
            returnedArtifactReference = artifactReference ?: record.returnedArtifactReference,
            errorState = error,
            retryHistory = if (nextStatus == "READY" && record.state == "FAILED") (record.retryHistory + "retry:$now").takeLast(50) else record.retryHistory,
            integrationStatus = if (nextStatus == "INTEGRATED") "integrated" else record.integrationStatus,
            updatedAt = now,
        )
        val next = current.copy(
            tasks = current.tasks.map { if (it.taskId == taskId) updated else it },
            audit = (current.audit + StateAuditRecord("task_state", detail = "$taskId:$nextStatus")).takeLast(200),
        )
        writeTaskRecord(updated)
        writeState(next)
    }

    @Synchronized
    fun completeTaskIntegration(taskId: String, artifactReference: String?) {
        val current = readState()
        val record = current.tasks.firstOrNull { it.taskId == taskId }
            ?: throw IllegalStateException("No persisted task record for $taskId")
        require(MissionTaskStates.canTransition(record.state, "INTEGRATED")) {
            "Invalid task transition ${record.state} -> INTEGRATED for $taskId"
        }
        val now = System.currentTimeMillis()
        val updated = record.copy(
            state = "INTEGRATED",
            returnedArtifactReference = artifactReference ?: record.returnedArtifactReference,
            integrationStatus = "integrated",
            errorState = null,
            updatedAt = now,
        )
        val next = current.copy(
            pendingHandoff = null,
            currentTaskId = null,
            stage = "idle",
            openReturn = null,
            tasks = current.tasks.map { if (it.taskId == taskId) updated else it },
            audit = (current.audit + StateAuditRecord("task_state", detail = "$taskId:INTEGRATED")).takeLast(200),
        )
        writeTaskRecord(updated)
        writeState(next)
    }

    /** Record an unmatched or stale return without integrating its contents. */
    @Synchronized
    fun recordReturnAudit(label: String) {
        val current = readState()
        saveState(current.copy(auditInbox = (current.auditInbox + label).takeLast(100)))
    }

    @Synchronized
    fun recordSiftRoute(route: String) {
        val current = readState()
        if (current.siftCompleted) return
        saveState(current.copy(stage = "sift", siftRoute = route, audit = current.audit + StateAuditRecord("sift_route", detail = route)))
    }

    @Synchronized
    fun completeSiftOnce(route: String) {
        val current = readState()
        if (current.siftCompleted) return
        saveState(current.copy(stage = "sift_complete", siftRoute = route, siftCompleted = true, siftCompletionCount = current.siftCompletionCount + 1, audit = current.audit + StateAuditRecord("sift_completed", detail = route)))
    }

    fun importPrivateContent(): Int {
        val selected = selectedTreeUri() ?: return 0
        val root = DocumentFile.fromTreeUri(context, selected) ?: return 0
        var copied = 0
        listOf("project", "finished-products").forEach { name ->
            val source = File(context.filesDir, name)
            if (!source.exists()) return@forEach
            val target = root.findFile(if (name == "project") "src" else "releases") ?: root.createDirectory(if (name == "project") "src" else "releases") ?: return@forEach
            source.walkTopDown().filter { it.isFile }.forEach { file ->
                val relative = file.relativeTo(source).path.split(File.separatorChar)
                var dir = target
                relative.dropLast(1).forEach { part -> dir = dir.findFile(part) ?: dir.createDirectory(part) ?: return@forEach }
                val out = dir.createFile("application/octet-stream", relative.last()) ?: return@forEach
                context.contentResolver.openOutputStream(out.uri)?.use { it.write(file.readBytes()) }
                copied++
            }
        }
        val current = readState()
        saveState(current.copy(audit = current.audit + StateAuditRecord("private_content_imported", detail = "$copied files")))
        return copied
    }

    private fun loadInitialState(): WorkspaceState = try {
        val text = readText()
        if (text.isBlank()) WorkspaceState() else json.decodeFromString(text)
    } catch (e: Exception) {
        stateLoadError = e.message ?: "unknown state read error"
        WorkspaceState()
    }

    private fun readState(): WorkspaceState {
        val text = readText()
        if (text.isBlank()) return WorkspaceState()
        return try {
            json.decodeFromString(text)
        } catch (e: Exception) {
            throw IOException("current_state.json is unreadable; original state was preserved", e)
        }
    }

    private fun readText(): String {
        val uri = selectedTreeUri()
        if (uri != null) {
            val root = DocumentFile.fromTreeUri(context, uri) ?: throw IOException("Selected workspace is unavailable")
            val file = root.findFile(".ai-governance")?.findFile("current_state.json")
            return if (file != null) context.contentResolver.openInputStream(file.uri)?.bufferedReader()?.use { it.readText() }
                ?: throw IOException("Could not read current_state.json from the selected workspace") else ""
        }
        val local = File(localGovernanceDirectory(), "current_state.json")
        return if (local.isFile) local.readText() else ""
    }

    @Synchronized
    private fun writeState(state: WorkspaceState) {
        stateLoadError?.let { throw IOException("Refusing to overwrite unreadable current_state.json: $it") }
        val content = json.encodeToString(state).toByteArray(Charsets.UTF_8)
        val uri = selectedTreeUri()
        if (uri != null) {
            val root = DocumentFile.fromTreeUri(context, uri) ?: throw IOException("Selected workspace is unavailable")
            val governance = root.findFile(".ai-governance") ?: root.createDirectory(".ai-governance")
                ?: throw IOException("Could not access .ai-governance in the selected workspace")
            governance.findFile("current_state.json.tmp")?.delete()
            val temp = governance.createFile("application/json", "current_state.json.tmp")
                ?: throw IOException("Could not create temporary workspace state")
            context.contentResolver.openOutputStream(temp.uri, "wt")?.use { it.write(content) }
                ?: throw IOException("Could not write temporary workspace state")
            val check = context.contentResolver.openInputStream(temp.uri)?.use { it.readBytes() }
                ?: throw IOException("Could not verify temporary workspace state")
            if (!check.contentEquals(content)) throw IOException("Temporary workspace state verification failed")
            val old = governance.findFile("current_state.json")
            val backup = old?.let { context.contentResolver.openInputStream(it.uri)?.use { stream -> stream.readBytes() } }
            if (old != null && !old.delete()) throw IOException("Could not safely replace current_state.json")
            if (!temp.renameTo("current_state.json")) {
                temp.delete()
                if (backup != null) {
                    val restored = governance.createFile("application/json", "current_state.json")
                    restored?.let { context.contentResolver.openOutputStream(it.uri, "wt")?.use { stream -> stream.write(backup) } }
                }
                throw IOException("Could not promote verified workspace state; prior state restoration was attempted")
            }
            _state.value = state
            return
        }
        val local = File(localGovernanceDirectory(), "current_state.json")
        val temp = File(local.parentFile, "current_state.json.tmp")
        temp.writeBytes(content)
        if (!temp.renameTo(local)) throw IOException("Could not atomically replace current_state.json")
        _state.value = state
    }

    private fun writeTaskRecord(record: MissionTaskRecord) {
        val name = "task_${record.taskId.replace(Regex("[^A-Za-z0-9_-]"), "_")}.json"
        val content = json.encodeToString(record).toByteArray(Charsets.UTF_8)
        val tree = selectedTreeUri()
        if (tree != null) {
            val root = DocumentFile.fromTreeUri(context, tree) ?: throw IOException("Selected workspace is unavailable")
            val governance = root.findFile(".ai-governance") ?: root.createDirectory(".ai-governance")
                ?: throw IOException("Could not access the governance folder")
            val tasks = governance.findFile("tasks") ?: governance.createDirectory("tasks")
                ?: throw IOException("Could not access the task records folder")
            val file = tasks.findFile(name) ?: tasks.createFile("application/json", name)
                ?: throw IOException("Could not create task record $name")
            context.contentResolver.openOutputStream(file.uri, "wt")?.use { it.write(content) }
                ?: throw IOException("Could not write task record $name")
        } else {
            val file = File(localGovernanceDirectory(), "tasks/$name")
            file.parentFile?.mkdirs()
            file.writeBytes(content)
        }
    }

    companion object {
        private const val KEY_TREE_URI = "tree_uri"
        val GOVERNANCE_DIRS = listOf("tasks", "inbox", "outbox", "handoffs", "approvals", "audit", "releases")
    }
}
