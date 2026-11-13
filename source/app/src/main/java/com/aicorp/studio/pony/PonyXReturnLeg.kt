package com.aicorp.studio.pony

import android.accessibilityservice.AccessibilityService
import android.graphics.Bitmap
import android.graphics.PointF
import android.graphics.Rect
import android.os.FileObserver
import android.view.accessibility.AccessibilityNodeInfo
import com.aicorp.studio.autopilot.AgentAccessibilityService
import com.aicorp.studio.autopilot.walk
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

/** The exact return leg PonyX is allowed to carry out. No request means no clicking. */
data class ReturnPickupRequest(
    val returnName: String,
    val expectedFileName: String,
    val watchDirectory: File,
    val allowedPackages: Set<String>,
    val clickLabels: List<String>,
    /** Optional visual resolver supplied by the caller; it must return a target found in the screenshot. */
    val screenshotResolver: ((Bitmap) -> PointF?)? = null,
)

enum class ReturnPickupState { IDLE, WATCHING, ACTION_SENT, VERIFIED, NEEDS_USER }

data class ReturnPickupStatus(
    val state: ReturnPickupState = ReturnPickupState.IDLE,
    val returnName: String = "—",
    val message: String = "No return pickup requested",
    val landedFile: String? = null,
)

/**
 * PonyX's transport-only return leg. The caller supplies the routing slip and
 * allowed click labels; this object never chooses a destination from a notification.
 */
object PonyXReturnLeg {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _status = MutableStateFlow(ReturnPickupStatus())
    val status = _status.asStateFlow()
    private var request: ReturnPickupRequest? = null
    private var observer: FileObserver? = null

    @Synchronized
    fun start(request: ReturnPickupRequest) {
        stop()
        require(request.returnName.isNotBlank())
        require(request.expectedFileName.isNotBlank())
        require(request.clickLabels.any { it.isNotBlank() })
        request.watchDirectory.mkdirs()
        this.request = request
        observer = object : FileObserver(request.watchDirectory.path, CREATE or MOVED_TO or CLOSE_WRITE) {
            override fun onEvent(event: Int, path: String?) {
                verifyLandedFile()
            }
        }.also { it.startWatching() }
        _status.value = ReturnPickupStatus(ReturnPickupState.WATCHING, request.returnName, "Watching for ${request.expectedFileName}")
        verifyLandedFile()
    }

    @Synchronized
    fun stop() {
        observer?.stopWatching()
        observer = null
        request = null
        if (_status.value.state != ReturnPickupState.VERIFIED) {
            _status.value = ReturnPickupStatus()
        }
    }

    fun onAccessibilityEvent(service: AccessibilityService) {
        val active = request ?: return
        if (_status.value.state == ReturnPickupState.VERIFIED) return
        val root = service.rootInActiveWindow ?: return
        if (active.allowedPackages.isNotEmpty() && root.packageName?.toString() !in active.allowedPackages) return
        val node = findLabelledNode(root, active.clickLabels) ?: run {
            val resolver = active.screenshotResolver ?: return
            if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.R) return
            val aiService = service as? AgentAccessibilityService ?: return
            aiService.captureScreenshot { bitmap ->
                val point = bitmap?.let(resolver) ?: return@captureScreenshot
                if (tapAt(aiService, point.x, point.y)) {
                    _status.value = ReturnPickupStatus(ReturnPickupState.ACTION_SENT, active.returnName, "Return control tapped; verifying file", null)
                    verifyAfterAction()
                }
            }
            return
        }
        if (clickNode(service, node)) {
            _status.value = ReturnPickupStatus(ReturnPickupState.ACTION_SENT, active.returnName, "Return control acted on; verifying file", null)
            verifyAfterAction()
        }
    }

    private fun verifyAfterAction() {
        val active = request ?: return
        scope.launch {
            repeat(12) {
                delay(250)
                val landed = findExpectedFile(active)
                if (landed != null) {
                    _status.value = ReturnPickupStatus(ReturnPickupState.VERIFIED, active.returnName, "Picked up and verified on disk", landed.absolutePath)
                    return@launch
                }
            }
            if (_status.value.state == ReturnPickupState.ACTION_SENT) {
                _status.value = ReturnPickupStatus(ReturnPickupState.NEEDS_USER, active.returnName, "Action sent, but the named return file was not verified", null)
            }
        }
    }

    private fun verifyLandedFile() {
        val active = request ?: return
        val landed = findExpectedFile(active) ?: return
        _status.value = ReturnPickupStatus(ReturnPickupState.VERIFIED, active.returnName, "Picked up and verified on disk", landed.absolutePath)
    }

    private fun findExpectedFile(active: ReturnPickupRequest): File? {
        if (!active.watchDirectory.isDirectory) return null
        return active.watchDirectory.walkTopDown()
            .firstOrNull { it.isFile && it.name == active.expectedFileName && it.length() > 0L }
    }

    private fun findLabelledNode(root: AccessibilityNodeInfo, labels: List<String>): AccessibilityNodeInfo? {
        val candidates = mutableListOf<AccessibilityNodeInfo>()
        root.walk { node ->
            val label = (node.contentDescription ?: node.text)?.toString()?.trim().orEmpty()
            if (node.isEnabled && node.isVisibleToUser && label.isNotEmpty() && label.length <= 80) candidates += node
        }
        return labels.asSequence().flatMap { wanted -> sequenceOf(true, false).flatMap { exact -> candidates.asSequence().filter { node ->
            val label = (node.contentDescription ?: node.text)?.toString()?.trim().orEmpty()
            if (exact) label.equals(wanted, ignoreCase = true) else label.contains(wanted, ignoreCase = true)
        } } }.firstOrNull()
    }

    private fun clickNode(service: AccessibilityService, node: AccessibilityNodeInfo): Boolean {
        var current: AccessibilityNodeInfo? = node
        while (current != null) {
            if (current.isClickable && current.isEnabled && current.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return true
            current = current.parent
        }
        val bounds = Rect()
        node.getBoundsInScreen(bounds)
        return if (!bounds.isEmpty) tapAt(service, (bounds.left + bounds.right) / 2f, (bounds.top + bounds.bottom) / 2f) else false
    }

    private fun tapAt(service: AccessibilityService, x: Float, y: Float): Boolean =
        (service as? AgentAccessibilityService)?.tapAt(x, y) ?: false
}
