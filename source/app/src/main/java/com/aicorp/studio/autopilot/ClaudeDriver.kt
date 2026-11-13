package com.aicorp.studio.autopilot

/** Claude app. Labels are English-UI best guesses; confirm with AgentBridge.dump(). */
object ClaudeDriver : ProfileDriver(AgentProfile(
    name = "Claude",
    packageName = "com.anthropic.claude",
    sendLabels = listOf("Send message", "Send"),
    stopLabels = listOf("Stop response", "Stop"),
    newChatLabels = listOf("New chat"),
    ignoreLabels = listOf("Copy", "Retry", "Share", "Give positive feedback", "Give negative feedback", "Claude"),
    finishTimeoutMs = 10 * 60_000,
))
