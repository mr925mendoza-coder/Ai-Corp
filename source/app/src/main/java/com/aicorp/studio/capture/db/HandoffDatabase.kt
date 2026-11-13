package com.aicorp.studio.capture.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/** Audit-history database only. Never a state authority (Master Spec §3, §5). */
@Database(entities = [HandoffEntity::class], version = 1, exportSchema = false)
abstract class HandoffDatabase : RoomDatabase() {
    abstract fun handoffDao(): HandoffDao

    companion object {
        @Volatile
        private var INSTANCE: HandoffDatabase? = null

        fun getDatabase(context: Context): HandoffDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    HandoffDatabase::class.java,
                    "studio_handoff_database",
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
