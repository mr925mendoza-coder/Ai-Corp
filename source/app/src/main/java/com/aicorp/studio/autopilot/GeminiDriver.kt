package com.aicorp.studio.autopilot

/**
 * Gemini app. Its mic button turns into Send once text is typed, which the shared
 * driver handles by re-reading the screen after typing. Confirm labels with dump().
 */
object GeminiDriver : ProfileDriver(AgentProfile(
    name = "Gemini",
    packageName = "com.google.android.apps.bard",
    sendLabels = listOf("Send message", "Send"),
    stopLabels = listOf("Stop response", "Stop"),
    newChatLabels = listOf("New chat"),
    ignoreLabels = listOf("Copy", "Share", "Good response", "Bad response", "Show drafts", "Listen", "Gemini"),
    finishTimeoutMs = 10 * 60_000,
))
