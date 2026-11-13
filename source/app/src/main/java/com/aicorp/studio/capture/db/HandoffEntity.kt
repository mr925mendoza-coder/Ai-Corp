package com.aicorp.studio.capture.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * One audit record of a handoff.
 *
 * FIX (defect 2): the draft defined this entity twice. It is defined exactly once.
 *
 * This table is AUDIT / HISTORY ONLY (Master Spec §3): it is never the authority
 * on live state. Live state lives in `current_state.json` (see PendingHandoffStore).
 */
@Entity(tableName = "handoff_history")
data class HandoffEntity(
    @PrimaryKey val sessionId: String,
    val taskId: String,
    val targetAgent: String,
    val status: String,
    val rawPayloadJson: String,
    val timestamp: Long,
)
