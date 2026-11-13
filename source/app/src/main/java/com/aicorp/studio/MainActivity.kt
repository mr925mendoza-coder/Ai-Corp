package com.aicorp.studio

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.FileObserver
import android.os.Bundle
import android.provider.OpenableColumns
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.aicorp.studio.capture.db.HandoffDatabase
import com.aicorp.studio.capture.db.HandoffRepository
import com.aicorp.studio.capture.handoff.WorkspacePendingHandoffStore
import com.aicorp.studio.capture.handoff.HandoffIntentUtils
import com.aicorp.studio.capture.handoff.HandoffLifecycleObserver
import com.aicorp.studio.capture.handoff.HandoffViewModel
import com.aicorp.studio.capture.handoff.CaptureState
import com.aicorp.studio.capture.handoff.ExternalAgent
import com.aicorp.studio.capture.ui.AiCorpDashboard
import com.aicorp.studio.capture.ui.CaptureResponseBottomSheet
import com.aicorp.studio.capture.ui.OutboundDispatchCard
import com.aicorp.studio.capture.ui.SiftRouteDialog
import com.aicorp.studio.capture.ui.SchematicCameraDialog
import com.aicorp.studio.core.AdapterRegistry
import com.aicorp.studio.core.CredentialResolver
import com.aicorp.studio.core.KeystoreCredentialStore
import com.aicorp.studio.core.PersonaSwitcher
import com.aicorp.studio.core.TepeuIdentity
import com.aicorp.studio.core.TepeuMemoryStore
import com.aicorp.studio.pony.PonyXCourier
import com.aicorp.studio.settings.InMemoryCredentialCatalog
import com.aicorp.studio.settings.InMemoryPersonaRepository
import com.aicorp.studio.settings.FilePersonaRepository
import com.aicorp.studio.settings.PersonaSettingsScreen
import java.io.File
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.aicorp.studio.workspace.WorkspaceManager

private val AiCorpColors = darkColorScheme(
    primary = androidx.compose.ui.graphics.Color(0xFF00D9F5), onPrimary = androidx.compose.ui.graphics.Color.White,
    secondary = androidx.compose.ui.graphics.Color(0xFF238EFF), background = androidx.compose.ui.graphics.Color(0xFF061226),
    surface = androidx.compose.ui.graphics.Color(0xFF0B1D38), onSurface = androidx.compose.ui.graphics.Color(0xFFF4F8FF),
    surfaceVariant = androidx.compose.ui.graphics.Color(0xFF132743), onSurfaceVariant = androidx.compose.ui.graphics.Color(0xFFB7C8E1),
)

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
    private val returnTts by lazy { TextToSpeech(this) {} }
    private val workspaceManager by lazy { WorkspaceManager(this) }
    private var returnBoardObserver: FileObserver? = null
    private val handoffViewModel: HandoffViewModel by viewModels {
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val repository = HandoffRepository(HandoffDatabase.getDatabase(this@MainActivity).handoffDao())
                val store = WorkspacePendingHandoffStore(workspaceManager)
                return HandoffViewModel(store, repository) as T
            }
        }
    }

    private var showDispatch by mutableStateOf(false)
    private var showSettings by mutableStateOf(false)
    private var openCameraOnStart by mutableStateOf(false)
    private var selectedDispatchAgent by mutableStateOf(ExternalAgent.GEMINI)
    private var showSiftRoute by mutableStateOf(false)
    private var selectedDispatchTitle by mutableStateOf("")
    private var selectedDispatchDescription by mutableStateOf("")
    private var selectedDispatchMissionId by mutableStateOf<String?>(null)
    private var selectedDispatchFiles by mutableStateOf<List<File>>(emptyList())
    private var siftSourceFiles by mutableStateOf<List<File>>(emptyList())
    private var showVisionCamera by mutableStateOf(false)
    private var releaseRefreshToken by mutableStateOf(0)
    private var tepeuImportedFiles by mutableStateOf<List<File>>(emptyList())
    private val credentialStore by lazy { KeystoreCredentialStore(this) }
    private val tepeuMemoryStore by lazy { TepeuMemoryStore(File(noBackupFilesDir, "tepeu-memory.json")) }
    private val credentialCatalog by lazy { InMemoryCredentialCatalog() }
    private val personaRepository by lazy { FilePersonaRepository(File(filesDir, "personas.json")) }
    private val personaSwitcher by lazy { PersonaSwitcher(CredentialResolver(credentialStore), AdapterRegistry(emptyList())) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val workspacePicker = registerForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
            if (uri != null) workspaceManager.selectWorkspace(uri)
        }
        val tepeuFilesPicker = registerForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
            lifecycleScope.launch {
                val imported = withContext(Dispatchers.IO) {
                    val folder = File(filesDir, "tepeu-imports").apply { mkdirs() }
                    uris.mapNotNull { uri -> copyTepeuImport(uri, folder) }
                }
                tepeuImportedFiles = imported
            }
        }
        window.statusBarColor = AndroidColor.rgb(6, 18, 38)
        window.navigationBarColor = AndroidColor.rgb(2, 10, 24)
        tepeuImportedFiles = File(filesDir, "tepeu-imports").listFiles()?.filter { it.isFile }.orEmpty()
        lifecycle.addObserver(HandoffLifecycleObserver { handoffViewModel.checkPendingHandoffOnResume() })
        handleIncomingShareIntent(intent)
        returnBoardObserver = workspaceManager.startReturnWatch { runOnUiThread { sweepReturnBoard() } }
        sweepReturnBoard()

        setContent {
            MaterialTheme(colorScheme = AiCorpColors) {
                val workspaceState by workspaceManager.state.collectAsState()
                val tepeuMemory by tepeuMemoryStore.state.collectAsState()
                if (showSettings) {
                    PersonaSettingsScreen(
                        credentialStore = credentialStore, credentialCatalog = credentialCatalog,
                        personaRepository = personaRepository, personaSwitcher = personaSwitcher,
                        onBackClick = { showSettings = false },
                    )
                    } else {
                    val captureState by handoffViewModel.uiState.collectAsState()
                    LaunchedEffect(captureState) {
                        val returnUpdate = when (val state = captureState) {
                            is CaptureState.AwaitingResponse -> Triple(state.activeTask, "awaiting_return", "Task ${state.activeTask.id} was dispatched and is awaiting its task-matched return.")
                            is CaptureState.ProcessingInput -> Triple(state.activeTask, "return_being_checked", "A return for task ${state.activeTask.id} is being checked against its handoff.")
                            is CaptureState.ReadyForReview -> Triple(state.activeTask, "return_ready_for_review", "A return for task ${state.activeTask.id} was captured and is waiting for the existing file-safety review.")
                            is CaptureState.CaptureError -> state.activeTask?.let { Triple(it, "return_needs_attention", "Return for task ${it.id} needs attention: ${state.message}") }
                            CaptureState.Idle -> null
                        }
                        returnUpdate?.let { (task, status, summary) ->
                            if (task.missionId == tepeuMemoryStore.state.value.sessionId) {
                                tepeuMemoryStore.recordReturn(task.id, status, summary)
                            }
                        }
                    }
                    val outstanding = when (val state = captureState) {
                        is CaptureState.AwaitingResponse -> "${state.activeTask.id} · ${state.activeTask.targetAgent.displayName}: ${state.activeTask.title}"
                        is CaptureState.ProcessingInput -> "${state.activeTask.id} · processing returned handoff"
                        is CaptureState.ReadyForReview -> "${state.activeTask.id} · returned work ready for review"
                        is CaptureState.CaptureError -> state.activeTask?.let { "${it.id} · return needs attention" }
                        CaptureState.Idle -> null
                    }
                    Box(Modifier.fillMaxSize()) {
                        AiCorpDashboard(
                            onPrepareNext = {
                                selectedDispatchMissionId = null
                                selectedDispatchTitle = ""
                                selectedDispatchDescription = ""
                                selectedDispatchFiles = emptyList()
                                openCameraOnStart = false
                                showDispatch = true
                            },
                            onDispatchTepeu = { tepeuDecision, superVizPhotos, missionId ->
                                selectedDispatchMissionId = missionId
                                selectedDispatchTitle = "Tepeu assignment"
                                selectedDispatchDescription = tepeuDecision
                                selectedDispatchFiles = tepeuImportedFiles + superVizPhotos
                                openCameraOnStart = false
                                showDispatch = true
                            },
                            onOpenSettings = { showSettings = true },
                            workspaceLocation = workspaceManager.locationLabel(),
                            liveStage = workspaceState.stage,
                            floodgates = workspaceState.floodgates.map { "${it.id}:${it.status}" },
                            onChooseWorkspace = { workspacePicker.launch(workspaceManager.selectedTreeUri()) },
                            onImportPrivateContent = { workspaceManager.importPrivateContent() },
                            nativeCredentials = credentialStore,
                            outstandingHandoff = outstanding,
                            onOpenCapture = { handoffViewModel.requestCaptureSheet() },
                            onOpenCamera = { showVisionCamera = true },
                            onSelectAgent = { agent ->
                                selectedDispatchMissionId = null
                                selectedDispatchAgent = agent
                                selectedDispatchTitle = when (agent) {
                                    ExternalAgent.GEMINI -> "Gemini — Intake / Mill"
                                    ExternalAgent.CHATGPT -> "ChatGPT — Architect"
                                    ExternalAgent.MUSE -> "Muse — Mill / Check"
                                    ExternalAgent.MANUS -> "Manus — Builder"
                                    ExternalAgent.CLAUDE -> "Sift — Claude attempt"
                                    ExternalAgent.PONYX -> "PonyX — Mailman / Messenger"
                                }
                                selectedDispatchDescription = "Describe the station assignment and expected files, or start from the raw idea."
                                selectedDispatchFiles = emptyList()
                                openCameraOnStart = false
                                showDispatch = true
                            },
                            onStartSift = {
                                    selectedDispatchMissionId = null
                                    val root = File(filesDir, "project")
                                    siftSourceFiles = collectSiftFiles(root)
                                    showSiftRoute = true
                            },
                            releasesDirectory = File(filesDir, "finished-products"),
                            releaseRefreshToken = releaseRefreshToken,
                            onImportTepeuFiles = { tepeuFilesPicker.launch(arrayOf("*/*")) },
                            tepeuImportedFileCount = tepeuImportedFiles.size,
                            tepeuMemoryStore = tepeuMemoryStore,
                        )
                        if (showVisionCamera) {
                            SchematicCameraDialog(
                                visionMode = true,
                                credentials = credentialStore,
                                systemPromptProvider = { TepeuIdentity.systemPrompt(tepeuMemoryStore.state.value.currentTaskContext) },
                                historyProvider = { tepeuMemoryStore.historyForRequest() },
                                onVisionExchange = { question, answer, photo ->
                                    val cameraQuestion = if (photo != null) "$question\n[SuperViz photo attached: ${photo.name}]" else "$question\n[Recent live camera frame provided]"
                                    lifecycleScope.launch {
                                        tepeuMemoryStore.appendExchange(cameraQuestion, answer, listOfNotNull(photo?.absolutePath))
                                    }
                                },
                                onCaptured = { photo ->
                                    lifecycleScope.launch { tepeuMemoryStore.setSelectedPhoto(photo.absolutePath) }
                                    returnTts.speak("Tepeu saved the picture to AI Corp's private camera gallery.", TextToSpeech.QUEUE_FLUSH, null, "tepeu-camera-saved")
                                },
                                onDismiss = { showVisionCamera = false },
                            )
                        }
                        if (showSiftRoute) {
                            val projectRoot = File(filesDir, "project")
                            val geminiReport = File(projectRoot, "sift/gemini-review.md").isFile
                            val museReport = File(projectRoot, "sift/muse-review.md").isFile
                            SiftRouteDialog(
                                hasSourceFiles = siftSourceFiles.isNotEmpty(),
                                handoffPending = captureState != CaptureState.Idle,
                                hasClaudeReport = File(projectRoot, "sift/claude-review.md").isFile,
                                hasGeminiReport = geminiReport,
                                hasMuseReport = museReport,
                                routeState = workspaceState.siftRoute,
                                onStartPass = { agent ->
                                    workspaceManager.recordSiftRoute(if (agent == ExternalAgent.CLAUDE) "claude_attempted" else if (agent == ExternalAgent.GEMINI) "gemini_dispatched" else "muse_dispatched")
                                    selectedDispatchAgent = agent
                                    selectedDispatchFiles = siftSourceFiles + listOfNotNull(if (agent == ExternalAgent.MUSE) File(projectRoot, "sift/gemini-review.md").takeIf { it.isFile } else null)
                                    selectedDispatchTitle = when (agent) {
                                        ExternalAgent.CLAUDE -> "SIFT — Claude attempt"
                                        ExternalAgent.GEMINI -> "SIFT — Gemini action"
                                        ExternalAgent.MUSE -> "SIFT — Muse action"
                                        else -> "SIFT"
                                    }
                                    selectedDispatchDescription = when (agent) {
                                        ExternalAgent.CLAUDE -> "Dispatch the bounded Claude Sift action. Review the attached source snapshot only and return sift/claude-review.md with prioritized findings and a basic pass or needs-rework check. ${if (siftSourceFiles.isEmpty()) "The source snapshot is absent; proceed with no files and state that absence clearly in the report. " else ""}Do not modify production files."
                                        ExternalAgent.GEMINI -> "Dispatch the Gemini Sift action. Review the bounded source snapshot and return sift/gemini-review.md with prioritized findings and a basic pass or needs-rework check. ${if (siftSourceFiles.isEmpty()) "The source snapshot is absent; proceed with no files and state that absence clearly in the report. " else ""}Do not modify production files."
                                        else -> "Dispatch the Muse Sift action. Review the bounded source snapshot${if (File(projectRoot, "sift/gemini-review.md").isFile) " and sift/gemini-review.md" else ""}, then return sift/muse-review.md with confirmed findings and a basic pass or needs-rework check. ${if (siftSourceFiles.isEmpty()) "The source snapshot is absent; proceed with no files and state that absence clearly in the report. " else ""}Do not modify production files."
                                    }
                                    showSiftRoute = false; openCameraOnStart = false; showDispatch = true
                                },
                                onClaudeClosed = { handoffViewModel.abandonPendingHandoff(); workspaceManager.recordSiftRoute("claude_closed"); showSiftRoute = true },
                                onDismiss = { showSiftRoute = false },
                            )
                        }
                        if (showDispatch) {
                            ModalBottomSheet(onDismissRequest = { showDispatch = false }, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = AiCorpColors.surface) {
                                OutboundDispatchCard(
                                    projectRoot = File(filesDir, "project"), selectedFiles = selectedDispatchFiles,
                                    taskTitle = selectedDispatchTitle,
                                    taskDescription = selectedDispatchDescription,
                                    initialTargetAgent = selectedDispatchAgent,
                                    missionId = selectedDispatchMissionId,
                                    openCameraOnStart = openCameraOnStart,
                                    onDispatched = { task, envelope ->
                                        handoffViewModel.registerPendingHandoff(task, envelope)
                                        if (task.missionId == selectedDispatchMissionId) {
                                            lifecycleScope.launch { tepeuMemoryStore.recordDispatch(task.id, task.missionId, task.description) }
                                        }
                                        showDispatch = false
                                        openCameraOnStart = false
                                    },
                                )
                            }
                        }
                        CaptureResponseBottomSheet(
                            viewModel = handoffViewModel,
                            projectRoot = File(filesDir, "project"),
                            onCommitted = { task, committedFiles ->
                                if (task.missionId == tepeuMemoryStore.state.value.sessionId) {
                                    val names = committedFiles.joinToString { it.name }.ifBlank { "No files" }
                                    lifecycleScope.launch {
                                        tepeuMemoryStore.recordReturn(task.id, "files_committed_and_reviewed", "Return for ${task.id} was accepted at the file-safety review. Committed: $names")
                                        tepeuMemoryStore.appendTurn("assistant", "Courier update: return ${task.id} passed file-safety review and the listed changes were committed: $names")
                                    }
                                }
                                val releases = File(filesDir, "finished-products").apply { mkdirs() }
                                val artifacts = committedFiles.filter { it.isFile && it.extension.lowercase() in setOf("apk", "zip") }
                                artifacts.forEach { file -> runCatching { file.copyTo(File(releases, file.name), overwrite = true) } }
                                artifacts.lastOrNull()?.let { artifact ->
                                    PonyXCourier.markCollected(artifact.name)
                                    PonyXCourier.markDelivered()
                                }
                                if (task.title.startsWith("SIFT")) {
                                    val report = committedFiles.firstOrNull { it.path.contains("sift/") && it.name.endsWith("-review.md") }
                                    if (report != null && report.length() > 0L) {
                                        when (report.name) {
                                            "claude-review.md" -> workspaceManager.completeSiftOnce("claude_complete")
                                            "muse-review.md" -> workspaceManager.completeSiftOnce("muse_complete")
                                            else -> workspaceManager.recordSiftRoute("gemini_returned")
                                        }
                                        showSiftRoute = true
                                    }
                                }
                                releaseRefreshToken++
                            },
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent); setIntent(intent); handleIncomingShareIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        workspaceManager.expireZombieIfNeeded()
        sweepReturnBoard()
    }

    private fun handleIncomingShareIntent(intent: Intent?) {
        if (intent?.action != Intent.ACTION_SEND && intent?.action != Intent.ACTION_SEND_MULTIPLE && intent?.action != Intent.ACTION_VIEW) return
        if (intent.action == Intent.ACTION_SEND && intent.type?.startsWith("image/") == true) {
            returnTts.language = Locale.getDefault()
            returnTts.speak("Image return received. The image is attached for review.", TextToSpeech.QUEUE_FLUSH, null, "image-return")
        }
        val textParts = mutableListOf<String>()
        intent.getStringExtra(HandoffIntentUtils.EXTRA_HANDOFF_JSON)?.let(textParts::add)
        intent.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString()?.takeIf { it.isNotBlank() }?.let(textParts::add)
        intent.data?.let(::readSharedText)?.let(textParts::add)
        val streamUris = buildList {
            intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM)?.let(::add)
            intent.clipData?.let { clip -> for (i in 0 until clip.itemCount) clip.getItemAt(i).uri?.let(::add) }
        }.distinct()
        streamUris.mapNotNull(::readSharedText).forEach(textParts::add)
        val payload = textParts.joinToString("\n\n--- SHARED RETURN ITEM ---\n\n").takeIf { it.isNotBlank() }
            ?: if (streamUris.isNotEmpty()) "Shared return attachment received: ${streamUris.size} file(s). Open the attachment in a text editor or share its contents back for review." else null
            ?: return
        handoffViewModel.processCapturedPayload(payload)
    }

    private fun readSharedText(uri: Uri): String? = runCatching {
        contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
    }.getOrNull()?.takeIf { it.isNotBlank() }

    override fun onDestroy() {
        returnBoardObserver?.stopWatching()
        returnTts.shutdown()
        super.onDestroy()
    }

    private fun copyTepeuImport(uri: Uri, folder: File): File? = runCatching {
        val sourceName = contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
            ?: uri.lastPathSegment?.substringAfterLast('/')
            ?: "imported-file"
        val safeName = sourceName.substringAfterLast('/').replace(Regex("[^A-Za-z0-9._-]"), "_").ifBlank { "imported-file" }
        val destination = File(folder, "${System.currentTimeMillis()}-$safeName")
        contentResolver.openInputStream(uri)?.use { input -> destination.outputStream().use(input::copyTo) }
            ?: error("Could not read selected file")
        destination
    }.getOrNull()

    private fun sweepReturnBoard() {
        val returnFile = workspaceManager.findNamedReturnFile() ?: return
        val payload = runCatching { returnFile.readText(Charsets.UTF_8) }.getOrNull() ?: return
        if (payload.isBlank()) return
        val archived = File(workspaceManager.localGovernanceDirectory(), "audit/returned/${returnFile.name}")
        archived.parentFile?.mkdirs()
        if (!returnFile.renameTo(archived)) return
        handoffViewModel.processCapturedPayload(payload)
    }

    private fun collectSiftFiles(projectRoot: File): List<File> {
        if (!projectRoot.isDirectory) return emptyList()
        val allowed = setOf("kt", "kts", "java", "py", "js", "ts", "json", "xml", "md", "txt", "html", "css", "gradle", "yaml", "yml", "scad")
        val candidates = projectRoot.walkTopDown()
            .filter { it.isFile && it.extension.lowercase() in allowed && it.length() in 1L..262144L }
            .sortedBy { it.relativeTo(projectRoot).path }
        val selected = mutableListOf<File>()
        var totalBytes = 0L
        for (file in candidates) {
            if (selected.size >= 20 || totalBytes + file.length() > 524288L) break
            selected += file
            totalBytes += file.length()
        }
        return selected
    }
}
