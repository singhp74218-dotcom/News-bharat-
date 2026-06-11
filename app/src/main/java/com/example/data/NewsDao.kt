package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface NewsDao {
    // News Scripts Queries
    @Query("SELECT * FROM news_scripts ORDER BY dateCreated DESC")
    fun getAllScripts(): Flow<List<NewsScript>>

    @Query("SELECT * FROM news_scripts WHERE id = :id LIMIT 1")
    suspend fun getScriptById(id: Int): NewsScript?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScript(script: NewsScript)

    @Query("DELETE FROM news_scripts WHERE id = :id")
    suspend fun deleteScriptById(id: Int)

    // Live Session Logs Queries
    @Query("SELECT * FROM live_session_logs ORDER BY timestamp DESC")
    fun getAllSessionLogs(): Flow<List<LiveSessionLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSessionLog(log: LiveSessionLog)

    @Query("DELETE FROM live_session_logs WHERE id = :id")
    suspend fun deleteSessionLogById(id: Int)
}
