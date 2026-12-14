package com.platform.app425.domain.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.platform.app425.data.local.MessageEntity
import com.platform.app425.data.local.WhatsAppDatabase
import com.platform.app425.data.remote.MetaApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class WhatsAppSyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val database = WhatsAppDatabase.getDatabase(applicationContext)
            val messageDao = database.messageDao()
            val apiService = MetaApiService()

            val remoteMessages = apiService.fetchMessages()
            
            val entities = remoteMessages.map { remote ->
                MessageEntity(
                    id = remote.id,
                    sender = remote.sender,
                    content = remote.content,
                    timestamp = remote.timestamp,
                    isOutgoing = remote.isOutgoing
                )
            }

            messageDao.insertAll(entities)
            Result.success()
        } catch (e: Exception) {
            if (runAttemptCount < 3) {
                Result.retry()
            } else {
                Result.failure()
            }
        }
    }
}