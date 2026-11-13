package com.aicorp.studio.autopilot

/**
 * Muse (Meta's app).
 * !! VERIFY packageName on your phone before using (Settings > Apps > Muse > App info,
 * or `adb shell pm list packages | grep -i -E "meta|muse|stella"`).
 * Also add the real package to accessibility_service_config.xml and <queries>.
 */
object MuseDriver : ProfileDriver(AgentProfile(
    name = "Muse",
    packageName = "com.facebook.stella", // UNVERIFIED GUESS - replace if different
    sendLabels = listOf("Send", "Send message"),
    stopLabels = listOf("Stop", "Stop generating"),
    newChatLabels = listOf("New chat"),
    ignoreLabels = listOf("Copy", "Share", "Like", "Dislike", "Muse"),
    finishTimeoutMs = 10 * 60_000,
))
