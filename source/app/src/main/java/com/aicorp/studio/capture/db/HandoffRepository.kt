package com.aicorp.studio.capture.db

import kotlinx.coroutines.flow.Flow

/**
 * Writes and reads the handoff AUDIT trail. Deliberately has no concept of
 * "the pending handoff" — that state belongs to PendingHandoffStore /
 * `current_state.json`, not to Room (Master Spec §3, §5; defect 6 fix).
 */
class HandoffRepository(private val handoffDao: HandoffDao) {
    val allHandoffs: Flow<List<HandoffEntity>> = handoffDao.getAllHandoffs()

    suspend fun recordHandoff(
        sessionId: String,
        taskId: String,
        targetAgent: String,
        status: String,
        payloadJson: String,
    ) {
        handoffDao.insertHandoff(
            HandoffEntity(
                sessionId = sessionId,
                taskId = taskId,
                targetAgent = targetAgent,
                status = status,
                rawPayloadJson = payloadJson,
                timestamp = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun updateHandoffStatus(sessionId: String, newStatus: String) {
        handoffDao.updateStatus(sessionId, newStatus)
    }

    suspend fun clearHistoryOlderThan(days: Int) {
        val cutoffTime = System.currentTimeMillis() - (days * 24 * 60 * 60 * 1000L)
        handoffDao.purgeOldLogs(cutoffTime)
    }
}
