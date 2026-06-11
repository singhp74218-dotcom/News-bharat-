package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "news_scripts")
data class NewsScript(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val body: String,
    val category: String, // e.g. "BREAKING", "POLITICS", "BUSINESS", "SPORTS", "ENTERTAINMENT"
    val language: String, // e.g. "Hindi", "English", "Hinglish"
    val dateCreated: Long = System.currentTimeMillis(),
    val geminiPrompt: String? = null
)

@Entity(tableName = "live_session_logs")
data class LiveSessionLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val timestamp: Long = System.currentTimeMillis(),
    val durationSeconds: Int = 0,
    val peakViewers: Int = 0,
    val avgRetention: Float = 0f,
    val subscribersGained: Int = 0,
    val likesCount: Int = 0,
    val commentsCount: Int = 0
)
