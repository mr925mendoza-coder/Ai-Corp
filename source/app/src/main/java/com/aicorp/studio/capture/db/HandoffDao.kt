package com.aicorp.studio.capture.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HandoffDao {
    @Query("SELECT * FROM handoff_history ORDER BY timestamp DESC")
    fun getAllHandoffs(): Flow<List<HandoffEntity>>

    @Query("SELECT * FROM handoff_history WHERE sessionId = :sessionId")
    suspend fun getHandoffBySessionId(sessionId: String): HandoffEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHandoff(handoff: HandoffEntity)

    @Query("UPDATE handoff_history SET status = :status WHERE sessionId = :sessionId")
    suspend fun updateStatus(sessionId: String, status: String)

    @Query("DELETE FROM handoff_history WHERE timestamp < :cutoffTime")
    suspend fun purgeOldLogs(cutoffTime: Long)
}
