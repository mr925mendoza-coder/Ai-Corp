package com.aicorp.studio.pony

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

object PonyXCourier {
    data class State(
        val status: String = "Notification access required",
        val sourceApp: String = "—",
        val event: String = "No pickup request",
        val lastSeen: Long = 0L,
        val artifact: String = "Awaiting agent export/share",
        val validation: String = "Not validated",
        val packageState: String = "No package",
        val autopilotStage: String = "INITIATE",
        val autopilotSessionId: String = "—",
    )
    private val _state = MutableStateFlow(State())
    val state = _state.asStateFlow()
    private val supported = mapOf(
        "com.google.android.apps.bard" to "Gemini",
        "com.openai.chatgpt" to "ChatGPT",
        "com.anthropic.claude" to "Claude",
        "com.google.android.apps.gemini" to "Gemini",
    )
    fun recordNotification(sbn: StatusBarNotification) {
        val source = supported[sbn.packageName] ?: return
        val text = listOfNotNull(sbn.notification.extras.getString(Notification.EXTRA_TITLE), sbn.notification.extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()).joinToString(" — ")
        val lower = text.lowercase()
        val possibleCompletion = listOf("complete", "finished", "ready", "generated", "done", "export").any { lower.contains(it) }
        _state.value = State(
            status = if (possibleCompletion) "Possible completion notification — verify manually" else "Listening",
            sourceApp = source,
            event = text.ifBlank { "Notification received" },
            lastSeen = sbn.postTime,
            artifact = if (possibleCompletion) "No file extracted; use the agent's export/share or the phone file picker" else "No completion signal detected",
            validation = "Notification text is not artifact validation",
            packageState = "No package inferred from notification",
            autopilotStage = "Notification monitor only",
            autopilotSessionId = "—",
        )
    }
    fun markCollected(name: String) {
        val valid = name.isNotBlank() && !name.contains("pending", ignoreCase = true)
        _state.value = _state.value.copy(
            status = if (valid) "Artifact collected" else "User export required",
            artifact = name,
            validation = if (valid) "Validated: artifact present" else "Needs review: artifact not present",
            packageState = if (valid) "Package prepared for delivery" else "No package",
        )
    }
    fun markDelivered() { _state.value = _state.value.copy(status = "Delivered to next station", packageState = "Delivered") }
}

class PonyXNotificationListenerService : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        PonyXCourier.recordNotification(sbn)
    }
}
