package com.aicorp.studio.autopilot

/**
 * Manus. Tasks run for many minutes and go quiet while working, so this profile uses a
 * long timeout and a longer "screen must be still" window.
 * !! VERIFY packageName on your phone (same method as MuseDriver) and add it to the
 * accessibility config and <queries>.
 * Note: this returns Manus's on-screen text only. Files it builds still leave through
 * your existing Export / share step, same as today.
 */
object ManusDriver : ProfileDriver(AgentProfile(
    name = "Manus",
    packageName = "im.manus.app", // UNVERIFIED GUESS - replace if different
    sendLabels = listOf("Send", "Send message", "Submit"),
    stopLabels = listOf("Stop", "Pause", "Stop task"),
    newChatLabels = listOf("New task"),
    ignoreLabels = listOf("Copy", "Share", "Manus"),
    startTimeoutMs = 30_000,
    finishTimeoutMs = 45 * 60_000,
    stableSeconds = 10,
    maxScrollPages = 20,
))
