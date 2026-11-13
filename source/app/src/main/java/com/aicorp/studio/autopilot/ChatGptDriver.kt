package com.aicorp.studio.autopilot

/** ChatGPT. Labels are English-UI best guesses; confirm with AgentBridge.dump(). */
object ChatGptDriver : ProfileDriver(AgentProfile(
    name = "ChatGPT",
    packageName = "com.openai.chatgpt",
    sendLabels = listOf("Send message", "Send prompt", "Send"),
    stopLabels = listOf("Stop streaming", "Stop generating", "Stop"),
    newChatLabels = listOf("New chat"),
    ignoreLabels = listOf("Copy", "Share", "Good response", "Bad response", "Read aloud", "Regenerate", "ChatGPT", "Thinking"),
    finishTimeoutMs = 10 * 60_000,   // allows long reasoning replies
))
