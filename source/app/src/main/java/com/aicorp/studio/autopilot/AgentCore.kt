package com.aicorp.studio.autopilot

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.graphics.Rect
import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import android.util.Log
import android.view.accessibility.AccessibilityNodeInfo
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Everything that differs between agent apps lives here. One profile per agent. */
data class AgentProfile(
    val name: String,
    val packageName: String,
    val sendLabels: List<String>,          // content-descriptions / text of the Send button
    val stopLabels: List<String>,          // visible only while the agent is generating
    val newChatLabels: List<String> = emptyList(),
    val ignoreLabels: List<String> = emptyList(), // UI words to strip out of the reply text
    val startTimeoutMs: Long = 20_000,
    val finishTimeoutMs: Long = 5 * 60_000,
    val stableSeconds: Int = 3,            // screen must stop changing this long
    val maxScrollPages: Int = 12,
)

data class AgentReply(val agent: String, val text: String, val anchorFound: Boolean)

class AgentStopped : RuntimeException("Autopilot stopped by user")

/** Shared accessibility driver. Per-agent objects only supply an AgentProfile. */
open class ProfileDriver(val profile: AgentProfile) {

    suspend fun run(service: AccessibilityService, prompt: String): Result<AgentReply> = runCatching {
        AgentBridge.checkStop()
        launch(service)
        var root = frontRoot(service, profile.startTimeoutMs)
            ?: error("${profile.name} did not come to the front. Check packageName '${profile.packageName}'.")

        // Best effort: start a fresh chat so the reply is easy to isolate.
        (findNode(root, profile.newChatLabels, clickableOnly = true)
            ?: findNode(root, profile.newChatLabels, clickableOnly = false))?.let {
            clickOrGesture(service, it); delay(1200)
            root = frontRoot(service, 5_000) ?: root
        }

        val input = findInput(root) ?: error("No text box found in ${profile.name}. Run AgentBridge.dump().")
        if (!enterText(input, prompt)) error("Could not verify text in ${profile.name}'s input field; nothing was sent.")
        delay(700)

        root = frontRoot(service, 5_000) ?: error("Lost ${profile.name} after typing.")
        val before = signature(root)
        val send = findNode(root, profile.sendLabels, clickableOnly = true)
            ?: findNode(root, profile.sendLabels, clickableOnly = false)
            ?: error("Send button not found in ${profile.name}. Run AgentBridge.dump().")
        if (!clickOrGesture(service, send)) error("Could not click Send in ${profile.name}.")

        waitUntilFinished(service, before)
        readReply(service, prompt)
    }

    // ---- launching ----
    private fun launch(service: AccessibilityService) {
        val liveService = AgentAccessibilityService.current() ?: service
        val intent = liveService.packageManager.getLaunchIntentForPackage(profile.packageName)
            ?: error("${profile.name} is not installed (or missing from <queries> in the manifest).")
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        liveService.startActivity(intent)
    }

    private suspend fun frontRoot(service: AccessibilityService, timeoutMs: Long): AccessibilityNodeInfo? {
        val end = SystemClock.elapsedRealtime() + timeoutMs
        while (SystemClock.elapsedRealtime() < end) {
            AgentBridge.checkStop()
            val r = (AgentAccessibilityService.current() ?: service).rootInActiveWindow
            if (r != null && r.packageName?.toString() == profile.packageName) return r
            delay(300)
        }
        return null
    }

    // ---- finish detection: Stop button gone AND screen stable ----
    private suspend fun waitUntilFinished(service: AccessibilityService, before: Int) {
        val start = SystemClock.elapsedRealtime()
        var changed = false
        var lastSig = before
        var stableSince = start
        while (SystemClock.elapsedRealtime() - start < profile.finishTimeoutMs) {
            AgentBridge.checkStop()
            delay(500)
            val r = frontRoot(service, 2_000) ?: continue
            val generating = findNode(r, profile.stopLabels, clickableOnly = false) != null
            val sig = signature(r)
            if (sig != before || generating) changed = true
            if (sig != lastSig) { lastSig = sig; stableSince = SystemClock.elapsedRealtime() }
            val stable = SystemClock.elapsedRealtime() - stableSince >= profile.stableSeconds * 1000L
            if (changed && !generating && stable) return
        }
        error("${profile.name} did not finish within ${profile.finishTimeoutMs / 1000}s.")
    }

    // ---- reading the reply: text after our own prompt, scrolling up if needed ----
    private suspend fun readReply(service: AccessibilityService, prompt: String): AgentReply {
        val anchor = prompt.trim().take(40)
        var root = frontRoot(service, 5_000) ?: error("Lost ${profile.name} before reading.")
        var acc = pageTexts(root)
        var found = acc.any { it.contains(anchor) }
        var pages = 0
        while (!found && pages < profile.maxScrollPages) {
            val scroller = findScrollable(root) ?: break
            if (!scroller.performAction(AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD)) break
            delay(500)
            root = frontRoot(service, 3_000) ?: break
            acc = merge(pageTexts(root), acc)
            found = acc.any { it.contains(anchor) }
            pages++
        }
        // Put the chat back at the bottom (best effort).
        repeat(pages) {
            findScrollable(root)?.performAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD); delay(250)
        }
        val idx = acc.indexOfLast { it.contains(anchor) }
        val reply = if (idx >= 0) acc.drop(idx + 1) else acc
        return AgentReply(profile.name, reply.joinToString("\n\n").trim(), found)
    }

    private fun pageTexts(root: AccessibilityNodeInfo): List<String> {
        val out = mutableListOf<String>()
        root.walk { n ->
            val t = n.text?.toString()?.trim().orEmpty()
            if (t.isNotEmpty() && !n.isEditable && profile.ignoreLabels.none { it.equals(t, true) }) out += t
        }
        return out
    }

    /** Stitch an older (scrolled-up) page in front of what we already have. */
    private fun merge(older: List<String>, newer: List<String>): List<String> {
        for (k in minOf(older.size, newer.size) downTo 1) {
            if (older.takeLast(k) == newer.take(k)) return older.dropLast(k) + newer
        }
        return older + newer
    }

    private fun signature(root: AccessibilityNodeInfo): Int = pageTexts(root).hashCode()

    // ---- node helpers ----
    private fun label(n: AccessibilityNodeInfo): String =
        (n.contentDescription?.toString() ?: n.text?.toString() ?: "").trim()

    /** Exact match first, then "contains". Skips long text so chat bodies never match. */
    private fun findNode(root: AccessibilityNodeInfo, labels: List<String>, clickableOnly: Boolean): AccessibilityNodeInfo? {
        if (labels.isEmpty()) return null
        val nodes = mutableListOf<AccessibilityNodeInfo>()
        root.walk { n -> if (label(n).let { it.isNotEmpty() && it.length <= 40 } && n.isEnabled) nodes += n }
        for (exact in listOf(true, false)) {
            for (l in labels) {
                nodes.firstOrNull { n ->
                    val t = label(n)
                    (if (exact) t.equals(l, true) else t.contains(l, true)) && (!clickableOnly || hasClickableSelfOrParent(n))
                }?.let { return it }
            }
        }
        return null
    }

    private fun hasClickableSelfOrParent(n: AccessibilityNodeInfo): Boolean {
        var c: AccessibilityNodeInfo? = n
        while (c != null) { if (c.isClickable) return true; c = c.parent }
        return false
    }

    private fun click(n: AccessibilityNodeInfo): Boolean {
        var c: AccessibilityNodeInfo? = n
        while (c != null) {
            if (c.isClickable && c.isEnabled) return c.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            c = c.parent
        }
        return false
    }

    /** Use a labeled node's own action first; gesture only at its reported bounds as a fallback. */
    private fun clickOrGesture(service: AccessibilityService, n: AccessibilityNodeInfo): Boolean {
        if (click(n)) return true
        val liveService = AgentAccessibilityService.current() ?: service
        if (liveService.rootInActiveWindow?.packageName?.toString() != profile.packageName || !n.isVisibleToUser) return false
        val bounds = Rect()
        n.getBoundsInScreen(bounds)
        if (bounds.isEmpty || bounds.width() <= 0 || bounds.height() <= 0) return false
        // A successful dispatch is not a completed action. run() verifies the resulting screen below.
        return if (liveService is AgentAccessibilityService) {
            liveService.tapAt((bounds.left + bounds.right) / 2f, (bounds.top + bounds.bottom) / 2f)
        } else {
            val path = Path().apply { moveTo((bounds.left + bounds.right) / 2f, (bounds.top + bounds.bottom) / 2f) }
            val tap = GestureDescription.Builder()
                .addStroke(GestureDescription.StrokeDescription(path, 0L, 80L))
                .build()
            liveService.dispatchGesture(tap, null, null)
        }
    }

    private fun findInput(root: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        val inputs = mutableListOf<AccessibilityNodeInfo>()
        root.walk { n -> if (n.isEditable) inputs += n }
        return inputs.lastOrNull() // the chat box is the lowest editable field
    }

    private fun findScrollable(root: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        var best: AccessibilityNodeInfo? = null
        root.walk { n -> if (n.isScrollable) best = n }
        return best
    }

    private fun enterText(input: AccessibilityNodeInfo, prompt: String): Boolean {
        input.performAction(AccessibilityNodeInfo.ACTION_FOCUS)
        val args = Bundle().apply {
            putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, prompt)
        }
        val accepted = input.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)
        input.refresh()
        return accepted && input.text?.toString()?.contains(prompt.take(20)) == true
    }
}

internal fun AccessibilityNodeInfo.walk(visit: (AccessibilityNodeInfo) -> Unit) {
    visit(this)
    for (i in 0 until childCount) getChild(i)?.walk(visit)
}

/** The one door your app uses. */
enum class AgentId { CHATGPT, CLAUDE, GEMINI, MUSE, MANUS }

object AgentBridge {
    private val mutex = Mutex() // one agent on screen at a time
    @Volatile private var stopFlag = false

    private val drivers: Map<AgentId, ProfileDriver> = mapOf(
        AgentId.CHATGPT to ChatGptDriver,
        AgentId.CLAUDE to ClaudeDriver,
        AgentId.GEMINI to GeminiDriver,
        AgentId.MUSE to MuseDriver,
        AgentId.MANUS to ManusDriver,
    )

    /** Wire your big Stop button to this. */
    fun stop() { stopFlag = true }
    fun resetStop() { stopFlag = false }
    fun isStopRequested(): Boolean = stopFlag
    internal fun checkStop() { if (stopFlag) throw AgentStopped() }

    suspend fun run(agent: AgentId, prompt: String): Result<AgentReply> = mutex.withLock {
        if (stopFlag) return Result.failure(AgentStopped())
        val service = AgentAccessibilityService.instance
            ?: return Result.failure(IllegalStateException("Turn on 'AI Corp Autopilot' in Settings > Accessibility."))
        drivers.getValue(agent).run(service, prompt)
    }

    /** Logs every node on the front screen to Logcat (tag AgentDump). Use it to tune labels. */
    fun dump() {
        val root = AgentAccessibilityService.instance?.rootInActiveWindow ?: return
        Log.d("AgentDump", "package=${root.packageName}")
        root.walk { n ->
            Log.d("AgentDump", "cls=${n.className} text='${n.text}' desc='${n.contentDescription}' " +
                "click=${n.isClickable} edit=${n.isEditable} scroll=${n.isScrollable}")
        }
    }
}
