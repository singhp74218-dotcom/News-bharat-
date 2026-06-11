package com.example.data

import kotlinx.coroutines.flow.Flow

class NewsRepository(private val newsDao: NewsDao) {
    val allScripts: Flow<List<NewsScript>> = newsDao.getAllScripts()
    val allSessionLogs: Flow<List<LiveSessionLog>> = newsDao.getAllSessionLogs()

    suspend fun getScriptById(id: Int): NewsScript? = newsDao.getScriptById(id)

    suspend fun insertScript(script: NewsScript) = newsDao.insertScript(script)

    suspend fun deleteScript(id: Int) = newsDao.deleteScriptById(id)

    suspend fun insertSessionLog(log: LiveSessionLog) = newsDao.insertSessionLog(log)

    suspend fun deleteSessionLog(id: Int) = newsDao.deleteSessionLogById(id)
}
