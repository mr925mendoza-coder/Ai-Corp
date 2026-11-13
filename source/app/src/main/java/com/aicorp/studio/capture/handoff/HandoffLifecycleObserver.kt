package com.aicorp.studio.capture.handoff

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner

/**
 * Return detection without spying: when the studio comes back to the
 * foreground, check whether a handoff is outstanding. No background polling,
 * no clipboard snooping — clipboard intake is always an explicit paste tap.
 */
class HandoffLifecycleObserver(
    private val onResumeCheck: () -> Unit,
) : DefaultLifecycleObserver {
    override fun onResume(owner: LifecycleOwner) {
        super.onResume(owner)
        onResumeCheck()
    }
}
